package com.example.nearby

import android.Manifest
import android.annotation.SuppressLint
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothManager
import android.bluetooth.BluetoothServerSocket
import android.bluetooth.BluetoothSocket
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.net.nsd.NsdManager
import android.net.nsd.NsdServiceInfo
import android.net.wifi.p2p.WifiP2pConfig
import android.net.wifi.p2p.WifiP2pManager
import android.os.Build
import android.os.Looper
import androidx.core.content.ContextCompat
import com.example.model.NearbyConnectionState
import com.example.model.NearbyPacket
import com.example.model.NearbyPeerDevice
import com.example.model.NearbySessionState
import com.example.model.NearbyTransportType
import com.example.security.CryptoCipherCore
import java.io.Closeable
import java.io.DataInputStream
import java.io.DataOutputStream
import java.net.InetSocketAddress
import java.net.ServerSocket
import java.net.Socket
import java.util.UUID
import javax.crypto.SecretKey
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Coordinates real local device-to-device communication over:
 * 1. Local Wi-Fi / Hotspot LAN (NsdManager + TCP Sockets — zero runtime permissions)
 * 2. Wi-Fi Direct (WifiP2pManager + TCP Sockets)
 * 3. Bluetooth Classic RFCOMM (BluetoothAdapter + BluetoothSocket SPP)
 *
 * Every session derives an ephemeral ECDH secp256r1 shared AES-256-GCM key and a
 * 4-digit pairing code before exchanging messages or files.
 */
class NearbyCommManager(
  private val context: Context,
  private val scope: CoroutineScope,
) {
  companion object {
    const val NSD_SERVICE_TYPE = "_grouphub._tcp."
    const val WIFI_DIRECT_PORT = 49172
    val BLUETOOTH_SPP_UUID: UUID = UUID.fromString("8f5e9c10-4b22-4a9b-9c31-6e2b7a11c801")

    fun requiredBluetoothPermissions(): Array<String> =
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        arrayOf(
          Manifest.permission.BLUETOOTH_SCAN,
          Manifest.permission.BLUETOOTH_CONNECT,
          Manifest.permission.BLUETOOTH_ADVERTISE,
        )
      } else {
        arrayOf(Manifest.permission.ACCESS_FINE_LOCATION)
      }

    fun requiredWifiDirectPermissions(): Array<String> =
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        arrayOf(Manifest.permission.NEARBY_WIFI_DEVICES)
      } else {
        arrayOf(Manifest.permission.ACCESS_FINE_LOCATION)
      }

    fun hasPermissions(context: Context, perms: Array<String>): Boolean =
      perms.all {
        ContextCompat.checkSelfPermission(context, it) == PackageManager.PERMISSION_GRANTED
      }
  }

  private val _sessionState = MutableStateFlow(NearbySessionState())
  val sessionState: StateFlow<NearbySessionState> = _sessionState

  private val _discoveredPeers = MutableStateFlow<List<NearbyPeerDevice>>(emptyList())
  val discoveredPeers: StateFlow<List<NearbyPeerDevice>> = _discoveredPeers

  private val _incomingPackets = MutableSharedFlow<NearbyPacket>(extraBufferCapacity = 32)
  val incomingPackets: SharedFlow<NearbyPacket> = _incomingPackets

  private val nsdManager: NsdManager? by lazy {
    context.getSystemService(Context.NSD_SERVICE) as? NsdManager
  }
  private val bluetoothAdapter: BluetoothAdapter? by lazy {
    (context.getSystemService(Context.BLUETOOTH_SERVICE) as? BluetoothManager)?.adapter
  }
  private val wifiP2pManager: WifiP2pManager? by lazy {
    context.getSystemService(Context.WIFI_P2P_SERVICE) as? WifiP2pManager
  }
  private var wifiP2pChannel: WifiP2pManager.Channel? = null

  private var nsdRegListener: NsdManager.RegistrationListener? = null
  private var nsdDiscoveryListener: NsdManager.DiscoveryListener? = null
  private var btDiscoveryReceiver: BroadcastReceiver? = null
  private var wifiDirectReceiver: BroadcastReceiver? = null

  private var tcpServerSocket: ServerSocket? = null
  private var btServerSocket: BluetoothServerSocket? = null
  private var activeCloseable: Closeable? = null
  private var activeOutput: DataOutputStream? = null
  private var activeSessionKey: SecretKey? = null
  private var hostAcceptJob: Job? = null
  private var readerJob: Job? = null
  private var lastConnectedPeer: NearbyPeerDevice? = null
  private var userInitiatedDisconnect = false

  fun isBluetoothAvailable(): Boolean = bluetoothAdapter != null && bluetoothAdapter?.isEnabled == true

  fun hasBluetoothPermission(): Boolean = hasPermissions(context, requiredBluetoothPermissions())

  fun hasWifiDirectPermission(): Boolean = hasPermissions(context, requiredWifiDirectPermissions())

  fun startHostingSession(localDisplayName: String) {
    userInitiatedDisconnect = false
    val hostName = localDisplayName.ifBlank { Build.MODEL.orEmpty().ifBlank { "GroupHub" } }
    stopActiveListenersOnly()
    _sessionState.value =
      _sessionState.value.copy(
        connectionState = NearbyConnectionState.DISCOVERING,
        isHosting = true,
        statusMessage = "HOSTING",
      )

    // 1. Start NSD + TCP Server (always works on shared Wi-Fi / Hotspot)
    hostAcceptJob =
      scope.launch(Dispatchers.IO) {
        runCatching {
          val server = ServerSocket(0)
          tcpServerSocket = server
          val localPort = server.localPort
          registerNsdService(hostName, localPort)
          while (isActive && !server.isClosed) {
            val client = server.accept()
            launch { handleTcpConnection(client, peer = null, isHost = true) }
          }
        }
      }

    // 2. Start Bluetooth RFCOMM server if enabled & permitted
    if (isBluetoothAvailable() && hasBluetoothPermission()) {
      scope.launch(Dispatchers.IO) {
        startBluetoothHost(hostName)
      }
    }

    // 3. Ensure Wi-Fi Direct peer group discovery ready if permitted
    if (wifiP2pManager != null && hasWifiDirectPermission()) {
      initWifiDirect(hostName, discoverAlso = false)
    }
  }

  fun startDiscovery(includeBluetooth: Boolean = true, includeWifiDirect: Boolean = true) {
    userInitiatedDisconnect = false
    _discoveredPeers.value = emptyList()
    _sessionState.value =
      _sessionState.value.copy(
        connectionState = NearbyConnectionState.DISCOVERING,
        statusMessage = "DISCOVERING",
      )

    // 1. NSD Local Wi-Fi discovery (always works on LAN)
    startNsdDiscovery()

    // 2. Bluetooth Classic discovery (when permitted & enabled)
    if (includeBluetooth && isBluetoothAvailable() && hasBluetoothPermission()) {
      startBluetoothDiscovery()
    }

    // 3. Wi-Fi Direct discovery (when permitted)
    if (includeWifiDirect && wifiP2pManager != null && hasWifiDirectPermission()) {
      initWifiDirect(Build.MODEL ?: "GroupHub", discoverAlso = true)
    }
  }

  fun connectToPeer(peer: NearbyPeerDevice) {
    userInitiatedDisconnect = false
    lastConnectedPeer = peer
    _sessionState.value =
      _sessionState.value.copy(
        connectionState = NearbyConnectionState.PAIRING,
        connectedPeer = peer,
        activeTransport = peer.transport,
        isEncryptedSessionReady = false,
        statusMessage = "PAIRING",
      )
    scope.launch(Dispatchers.IO) {
      when (peer.transport) {
        NearbyTransportType.WIFI_NSD -> {
          runCatching {
            val socket = Socket()
            socket.connect(InetSocketAddress(peer.address, peer.port), 7000)
            handleTcpConnection(socket, peer, isHost = false)
          }.onFailure { err ->
            onConnectionLost(peer, err.localizedMessage ?: "LAN_CONNECT_FAILED")
          }
        }
        NearbyTransportType.BLUETOOTH_RFCOMM -> {
          connectBluetoothPeer(peer)
        }
        NearbyTransportType.WIFI_DIRECT -> {
          connectWifiDirectPeer(peer)
        }
      }
    }
  }

  suspend fun sendPacket(packet: NearbyPacket): Result<Unit> =
    withContext(Dispatchers.IO) {
      runCatching {
        val out = activeOutput ?: error("NO_ACTIVE_SESSION")
        val key = activeSessionKey ?: error("SESSION_NOT_ENCRYPTED")
        NearbyPacketCodec.writeEncryptedPacket(out, packet, key)
        _sessionState.value =
          _sessionState.value.copy(packetsSent = _sessionState.value.packetsSent + 1)
      }
    }

  fun disconnect() {
    userInitiatedDisconnect = true
    lastConnectedPeer = null
    stopActiveListenersOnly()
    closeActiveStream()
    _sessionState.value = NearbySessionState()
  }

  private fun stopActiveListenersOnly() {
    hostAcceptJob?.cancel()
    hostAcceptJob = null
    runCatching { tcpServerSocket?.close() }
    tcpServerSocket = null
    runCatching { btServerSocket?.close() }
    btServerSocket = null
    runCatching { nsdRegListener?.let { nsdManager?.unregisterService(it) } }
    nsdRegListener = null
    runCatching { nsdDiscoveryListener?.let { nsdManager?.stopServiceDiscovery(it) } }
    nsdDiscoveryListener = null
    runCatching { btDiscoveryReceiver?.let { context.unregisterReceiver(it) } }
    btDiscoveryReceiver = null
    runCatching { wifiDirectReceiver?.let { context.unregisterReceiver(it) } }
    wifiDirectReceiver = null
  }

  private fun closeActiveStream() {
    readerJob?.cancel()
    readerJob = null
    runCatching { activeCloseable?.close() }
    activeCloseable = null
    activeOutput = null
    activeSessionKey = null
  }

  private fun registerNsdService(hostName: String, port: Int) {
    val info =
      NsdServiceInfo().apply {
        serviceName = "GH_${hostName.take(18)}"
        serviceType = NSD_SERVICE_TYPE
        setPort(port)
      }
    val listener =
      object : NsdManager.RegistrationListener {
        override fun onServiceRegistered(nsdServiceInfo: NsdServiceInfo) {}
        override fun onRegistrationFailed(serviceInfo: NsdServiceInfo, errorCode: Int) {}
        override fun onServiceUnregistered(arg0: NsdServiceInfo) {}
        override fun onUnregistrationFailed(serviceInfo: NsdServiceInfo, errorCode: Int) {}
      }
    nsdRegListener = listener
    runCatching { nsdManager?.registerService(info, NsdManager.PROTOCOL_DNS_SD, listener) }
  }

  private fun startNsdDiscovery() {
    runCatching {
      nsdDiscoveryListener?.let { nsdManager?.stopServiceDiscovery(it) }
    }
    val listener =
      object : NsdManager.DiscoveryListener {
        override fun onDiscoveryStarted(regType: String) {}
        override fun onServiceFound(service: NsdServiceInfo) {
          if (!service.serviceType.contains("_grouphub")) return
          nsdManager?.resolveService(
            service,
            object : NsdManager.ResolveListener {
              override fun onResolveFailed(serviceInfo: NsdServiceInfo, errorCode: Int) {}
              override fun onServiceResolved(resolved: NsdServiceInfo) {
                val hostAddr = resolved.host?.hostAddress ?: return
                val peer =
                  NearbyPeerDevice(
                    id = "nsd_${hostAddr}:${resolved.port}",
                    name = resolved.serviceName.removePrefix("GH_"),
                    transport = NearbyTransportType.WIFI_NSD,
                    address = hostAddr,
                    port = resolved.port,
                  )
                addDiscoveredPeer(peer)
              }
            },
          )
        }

        override fun onServiceLost(service: NsdServiceInfo) {
          val clean = service.serviceName.removePrefix("GH_")
          _discoveredPeers.value = _discoveredPeers.value.filterNot { it.name == clean }
        }

        override fun onDiscoveryStopped(serviceType: String) {}
        override fun onStartDiscoveryFailed(serviceType: String, errorCode: Int) {}
        override fun onStopDiscoveryFailed(serviceType: String, errorCode: Int) {}
      }
    nsdDiscoveryListener = listener
    runCatching { nsdManager?.discoverServices(NSD_SERVICE_TYPE, NsdManager.PROTOCOL_DNS_SD, listener) }
  }

  @SuppressLint("MissingPermission")
  private fun startBluetoothHost(hostName: String) {
    if (!hasBluetoothPermission()) return
    runCatching {
      val server =
        bluetoothAdapter?.listenUsingRfcommWithServiceRecord("GroupHub_${hostName.take(12)}", BLUETOOTH_SPP_UUID)
          ?: return
      btServerSocket = server
      while (!userInitiatedDisconnect) {
        val socket = server.accept() ?: break
        scope.launch(Dispatchers.IO) {
          handleBluetoothConnection(socket, peer = null)
        }
      }
    }
  }

  @SuppressLint("MissingPermission")
  private fun startBluetoothDiscovery() {
    if (!hasBluetoothPermission()) return
    val adapter = bluetoothAdapter ?: return
    // Add already bonded devices immediately
    adapter.bondedDevices.orEmpty().forEach { dev ->
      addDiscoveredPeer(
        NearbyPeerDevice(
          id = "bt_${dev.address}",
          name = dev.name ?: dev.address,
          transport = NearbyTransportType.BLUETOOTH_RFCOMM,
          address = dev.address,
        )
      )
    }

    val receiver =
      object : BroadcastReceiver() {
        override fun onReceive(ctx: Context?, intent: Intent?) {
          if (intent?.action == BluetoothDevice.ACTION_FOUND) {
            val device: BluetoothDevice? =
              if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                intent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE, BluetoothDevice::class.java)
              } else {
                @Suppress("DEPRECATION")
                intent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE)
              }
            if (device != null) {
              addDiscoveredPeer(
                NearbyPeerDevice(
                  id = "bt_${device.address}",
                  name = runCatching { device.name }.getOrNull() ?: device.address,
                  transport = NearbyTransportType.BLUETOOTH_RFCOMM,
                  address = device.address,
                )
              )
            }
          }
        }
      }
    btDiscoveryReceiver = receiver
    runCatching {
      context.registerReceiver(receiver, IntentFilter(BluetoothDevice.ACTION_FOUND))
      adapter.cancelDiscovery()
      adapter.startDiscovery()
    }
  }

  @SuppressLint("MissingPermission")
  private suspend fun connectBluetoothPeer(peer: NearbyPeerDevice) {
    if (!hasBluetoothPermission()) {
      onConnectionLost(peer, "BT_PERMISSION_REQUIRED")
      return
    }
    runCatching {
      val adapter = bluetoothAdapter ?: error("BT_UNAVAILABLE")
      adapter.cancelDiscovery()
      val device = adapter.getRemoteDevice(peer.address)
      val socket: BluetoothSocket = device.createRfcommSocketToServiceRecord(BLUETOOTH_SPP_UUID)
      socket.connect()
      handleBluetoothConnection(socket, peer)
    }.onFailure { err ->
      onConnectionLost(peer, err.localizedMessage ?: "BT_CONNECT_FAILED")
    }
  }

  @SuppressLint("MissingPermission")
  private fun initWifiDirect(hostName: String, discoverAlso: Boolean) {
    val manager = wifiP2pManager ?: return
    if (wifiP2pChannel == null) {
      wifiP2pChannel = manager.initialize(context, Looper.getMainLooper(), null)
    }
    val channel = wifiP2pChannel ?: return
    if (!hasWifiDirectPermission()) return

    val receiver =
      object : BroadcastReceiver() {
        override fun onReceive(ctx: Context?, intent: Intent?) {
          when (intent?.action) {
            WifiP2pManager.WIFI_P2P_PEERS_CHANGED_ACTION -> {
              if (!hasWifiDirectPermission()) return
              manager.requestPeers(channel) { peersList ->
                peersList.deviceList.forEach { dev ->
                  addDiscoveredPeer(
                    NearbyPeerDevice(
                      id = "p2p_${dev.deviceAddress}",
                      name = dev.deviceName.ifBlank { dev.deviceAddress },
                      transport = NearbyTransportType.WIFI_DIRECT,
                      address = dev.deviceAddress,
                      port = WIFI_DIRECT_PORT,
                    )
                  )
                }
              }
            }
            WifiP2pManager.WIFI_P2P_CONNECTION_CHANGED_ACTION -> {
              manager.requestConnectionInfo(channel) { info ->
                if (info.groupFormed) {
                  val ownerIp = info.groupOwnerAddress?.hostAddress
                  if (info.isGroupOwner) {
                    scope.launch(Dispatchers.IO) {
                      runCatching {
                        ServerSocket(WIFI_DIRECT_PORT).use { srv ->
                          val client = srv.accept()
                          handleTcpConnection(client, peer = null, isHost = true)
                        }
                      }
                    }
                  } else if (!ownerIp.isNullOrBlank()) {
                    scope.launch(Dispatchers.IO) {
                      runCatching {
                        val sock = Socket()
                        sock.connect(InetSocketAddress(ownerIp, WIFI_DIRECT_PORT), 7000)
                        handleTcpConnection(
                          sock,
                          NearbyPeerDevice(
                            id = "p2p_$ownerIp",
                            name = hostName,
                            transport = NearbyTransportType.WIFI_DIRECT,
                            address = ownerIp,
                            port = WIFI_DIRECT_PORT,
                          ),
                          isHost = false,
                        )
                      }
                    }
                  }
                }
              }
            }
          }
        }
      }

    wifiDirectReceiver = receiver
    val filter =
      IntentFilter().apply {
        addAction(WifiP2pManager.WIFI_P2P_PEERS_CHANGED_ACTION)
        addAction(WifiP2pManager.WIFI_P2P_CONNECTION_CHANGED_ACTION)
      }
    runCatching {
      context.registerReceiver(receiver, filter)
      if (discoverAlso) {
        manager.discoverPeers(channel, object : WifiP2pManager.ActionListener {
          override fun onSuccess() {}
          override fun onFailure(reason: Int) {}
        })
      }
    }
  }

  @SuppressLint("MissingPermission")
  private fun connectWifiDirectPeer(peer: NearbyPeerDevice) {
    val manager = wifiP2pManager ?: return
    val channel = wifiP2pChannel ?: return
    if (!hasWifiDirectPermission()) {
      onConnectionLost(peer, "WIFI_DIRECT_PERMISSION_REQUIRED")
      return
    }
    val config = WifiP2pConfig().apply { deviceAddress = peer.address }
    manager.connect(
      channel,
      config,
      object : WifiP2pManager.ActionListener {
        override fun onSuccess() {}
        override fun onFailure(reason: Int) {
          onConnectionLost(peer, "WIFI_DIRECT_ERROR_$reason")
        }
      },
    )
  }

  private suspend fun handleTcpConnection(
    socket: Socket,
    peer: NearbyPeerDevice?,
    isHost: Boolean,
  ) {
    val resolvedPeer =
      peer
        ?: NearbyPeerDevice(
          id = "lan_${socket.inetAddress?.hostAddress ?: "peer"}",
          name = socket.inetAddress?.hostAddress ?: "Peer",
          transport = NearbyTransportType.WIFI_NSD,
          address = socket.inetAddress?.hostAddress.orEmpty(),
          port = socket.port,
        )
    runEncryptedStreamLoop(
      closeable = socket,
      input = DataInputStream(socket.getInputStream()),
      output = DataOutputStream(socket.getOutputStream()),
      peer = resolvedPeer,
      isHost = isHost,
    )
  }

  private suspend fun handleBluetoothConnection(
    socket: BluetoothSocket,
    peer: NearbyPeerDevice?,
  ) {
    val resolvedPeer =
      peer
        ?: NearbyPeerDevice(
          id = "bt_${socket.remoteDevice?.address ?: "peer"}",
          name = runCatching { socket.remoteDevice?.name }.getOrNull() ?: "Bluetooth Peer",
          transport = NearbyTransportType.BLUETOOTH_RFCOMM,
          address = socket.remoteDevice?.address.orEmpty(),
        )
    runEncryptedStreamLoop(
      closeable = socket,
      input = DataInputStream(socket.inputStream),
      output = DataOutputStream(socket.outputStream),
      peer = resolvedPeer,
      isHost = peer == null,
    )
  }

  private suspend fun runEncryptedStreamLoop(
    closeable: Closeable,
    input: DataInputStream,
    output: DataOutputStream,
    peer: NearbyPeerDevice,
    isHost: Boolean,
  ) {
    closeActiveStream()
    activeCloseable = closeable
    activeOutput = output
    runCatching {
      val localKeyPair = CryptoCipherCore.generateEcdhKeyPair()
      NearbyPacketCodec.writeFrame(
        output,
        NearbyPacketCodec.FRAME_HANDSHAKE_PUBKEY,
        localKeyPair.public.encoded,
      )
      val (frameType, remotePubBytes) = NearbyPacketCodec.readFrame(input)
      require(frameType == NearbyPacketCodec.FRAME_HANDSHAKE_PUBKEY) { "Expected handshake frame" }
      val (sessionKey, pairingCode) =
        CryptoCipherCore.deriveSharedSession(localKeyPair, remotePubBytes)
      activeSessionKey = sessionKey

      _sessionState.value =
        _sessionState.value.copy(
          connectionState = NearbyConnectionState.CONNECTED,
          isHosting = isHost,
          connectedPeer = peer,
          pairingCode = pairingCode,
          isEncryptedSessionReady = true,
          activeTransport = peer.transport,
          statusMessage = "CONNECTED_ENCRYPTED",
        )

      readerJob =
        scope.launch(Dispatchers.IO) {
          runCatching {
            while (isActive && !userInitiatedDisconnect) {
              val (type, payload) = NearbyPacketCodec.readFrame(input)
              when (type) {
                NearbyPacketCodec.FRAME_ENCRYPTED_PACKET -> {
                  val packet = NearbyPacketCodec.decryptPacket(payload, sessionKey)
                  _incomingPackets.emit(packet)
                  _sessionState.value =
                    _sessionState.value.copy(
                      packetsReceived = _sessionState.value.packetsReceived + 1,
                    )
                }
                NearbyPacketCodec.FRAME_HEARTBEAT -> Unit
              }
            }
          }.onFailure {
            if (!userInitiatedDisconnect) {
              onConnectionLost(peer, "STREAM_CLOSED")
            }
          }
        }
    }.onFailure { err ->
      onConnectionLost(peer, err.localizedMessage ?: "HANDSHAKE_FAILED")
    }
  }

  private fun onConnectionLost(peer: NearbyPeerDevice, reason: String) {
    closeActiveStream()
    if (userInitiatedDisconnect) {
      _sessionState.value = NearbySessionState()
      return
    }
    _sessionState.value =
      _sessionState.value.copy(
        connectionState = NearbyConnectionState.RECONNECTING,
        isEncryptedSessionReady = false,
        statusMessage = reason,
      )
    val savedPeer = lastConnectedPeer ?: return
    if (savedPeer.id != peer.id) return
    scope.launch(Dispatchers.IO) {
      for (attempt in 1..2) {
        delay(2000L * attempt)
        if (userInitiatedDisconnect || _sessionState.value.connectionState == NearbyConnectionState.CONNECTED) {
          return@launch
        }
        if (savedPeer.transport == NearbyTransportType.WIFI_NSD && savedPeer.port > 0) {
          val ok =
            runCatching {
              val sock = Socket()
              sock.connect(InetSocketAddress(savedPeer.address, savedPeer.port), 5000)
              handleTcpConnection(sock, savedPeer, isHost = false)
            }.isSuccess
          if (ok) return@launch
        }
      }
      if (!userInitiatedDisconnect && _sessionState.value.connectionState != NearbyConnectionState.CONNECTED) {
        _sessionState.value =
          NearbySessionState(
            connectionState = NearbyConnectionState.DISCONNECTED,
            statusMessage = reason,
          )
      }
    }
  }

  private fun addDiscoveredPeer(peer: NearbyPeerDevice) {
    val current = _discoveredPeers.value.toMutableList()
    val idx = current.indexOfFirst { it.id == peer.id }
    if (idx >= 0) {
      current[idx] = peer
    } else {
      current.add(0, peer)
    }
    _discoveredPeers.value = current
  }
}
