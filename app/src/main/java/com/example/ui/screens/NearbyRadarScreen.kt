package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AttachFile
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Radar
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.i18n.AppStrings
import com.example.i18n.CommunityStrings
import com.example.model.CommunitySpace
import com.example.model.NearbyConnectionState
import com.example.model.NearbyPeerDevice
import com.example.model.NearbySessionState
import com.example.model.NearbyTransportType
import com.example.model.SpaceKind
import com.example.nearby.NearbyCommManager
import com.example.ui.components.GlassCard
import com.example.ui.components.NeonGradientButton
import com.example.ui.theme.BadgeRed
import com.example.ui.theme.CrownGold
import com.example.ui.theme.LocalGroupHubColors
import com.example.ui.theme.NeonBlueEnd
import com.example.ui.theme.PurpleAccentEnd
import com.example.ui.theme.WhatsAppGreen
import kotlinx.coroutines.launch

@Composable
fun NearbyRadarScreen(
  sessionState: NearbySessionState,
  discoveredPeers: List<NearbyPeerDevice>,
  localGroups: List<CommunitySpace>,
  hasBluetoothPerm: Boolean,
  hasWifiDirectPerm: Boolean,
  strings: AppStrings,
  cStrings: CommunityStrings,
  onBack: () -> Unit,
  onRefreshPermissions: () -> Unit,
  onStartHosting: () -> Unit,
  onStartScan: () -> Unit,
  onConnectPeer: (NearbyPeerDevice) -> Unit,
  onDisconnect: () -> Unit,
  onSendNearbyText: suspend (targetSpace: CommunitySpace?, text: String) -> Result<Unit>,
  onSendNearbyFile: suspend (targetSpace: CommunitySpace?, uri: Uri, isImage: Boolean) -> Result<Unit>,
  onOpenGroup: (CommunitySpace) -> Unit,
  onShowMessage: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  val colors = LocalGroupHubColors.current
  val context = LocalContext.current
  val scope = rememberCoroutineScope()

  var selectedTargetGroupId by remember(localGroups) { mutableStateOf(localGroups.firstOrNull()?.id) }
  var messageInput by remember { mutableStateOf("") }

  val btPermissionLauncher =
    rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) {
      onRefreshPermissions()
    }
  val wifiPermissionLauncher =
    rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) {
      onRefreshPermissions()
    }

  val mediaPicker =
    rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
      if (uri != null) {
        val target = localGroups.firstOrNull { it.id == selectedTargetGroupId }
        scope.launch {
          onSendNearbyFile(target, uri, true)
            .onSuccess { onShowMessage(cStrings.nearbyFileSentToast) }
            .onFailure { onShowMessage(cStrings.nearbyFileTooLargeToast) }
        }
      }
    }
  val docPicker =
    rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
      if (uri != null) {
        val target = localGroups.firstOrNull { it.id == selectedTargetGroupId }
        scope.launch {
          onSendNearbyFile(target, uri, false)
            .onSuccess { onShowMessage(cStrings.nearbyFileSentToast) }
            .onFailure { onShowMessage(cStrings.nearbyFileTooLargeToast) }
        }
      }
    }

  val stateLabel =
    when (sessionState.connectionState) {
      NearbyConnectionState.DISCONNECTED -> cStrings.nearbyStateDisconnected
      NearbyConnectionState.DISCOVERING -> cStrings.nearbyStateDiscovering
      NearbyConnectionState.PAIRING -> cStrings.nearbyStatePairing
      NearbyConnectionState.CONNECTED -> cStrings.nearbyStateConnected
      NearbyConnectionState.RECONNECTING -> cStrings.nearbyStateReconnecting
    }
  val stateColor =
    when (sessionState.connectionState) {
      NearbyConnectionState.CONNECTED -> WhatsAppGreen
      NearbyConnectionState.PAIRING,
      NearbyConnectionState.RECONNECTING -> CrownGold
      NearbyConnectionState.DISCOVERING -> NeonBlueEnd
      NearbyConnectionState.DISCONNECTED -> colors.textMuted
    }

  Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    Column(
      modifier =
        Modifier
          .fillMaxSize()
          .widthIn(max = 640.dp)
          .statusBarsPadding()
          .padding(horizontal = 16.dp),
    ) {
      Spacer(modifier = Modifier.height(6.dp))

      Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        IconButton(onClick = onBack, modifier = Modifier.testTag("nearby_back_button")) {
          Icon(Icons.AutoMirrored.Rounded.ArrowBack, strings.backContentDesc, tint = colors.textPrimary)
        }
        Column(modifier = Modifier.weight(1f)) {
          Text(cStrings.nearbyTitle, color = colors.textPrimary, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
          Text(cStrings.nearbySubtitle, color = colors.textSecondary, style = MaterialTheme.typography.labelSmall)
        }
      }

      Spacer(modifier = Modifier.height(8.dp))

      LazyColumn(
        modifier = Modifier.weight(1f).fillMaxWidth(),
        contentPadding = PaddingValues(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        // Explicit Short-Range Notice
        item(key = "range_notice") {
          GlassCard(
            modifier = Modifier.fillMaxWidth(),
            cornerRadius = 14.dp,
            borderColor = CrownGold.copy(alpha = 0.55f),
          ) {
            Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
              Icon(Icons.Rounded.Radar, null, tint = CrownGold, modifier = Modifier.size(22.dp))
              Spacer(modifier = Modifier.width(10.dp))
              Text(cStrings.nearbyRangeNotice, color = colors.textPrimary, style = MaterialTheme.typography.bodySmall)
            }
          }
        }

        // Transport Readiness & Permissions
        item(key = "permissions_card") {
          GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 16.dp) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
              Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.Wifi, null, tint = WhatsAppGreen, modifier = Modifier.size(18.dp))
                Text(cStrings.nearbyLanReady, color = WhatsAppGreen, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
              }
              Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (hasBluetoothPerm) {
                  FilterChip(
                    selected = true,
                    onClick = {},
                    leadingIcon = { Icon(Icons.Rounded.Bluetooth, null, modifier = Modifier.size(16.dp)) },
                    label = { Text(cStrings.nearbyBtReady) },
                  )
                } else {
                  OutlinedButton(
                    onClick = { btPermissionLauncher.launch(NearbyCommManager.requiredBluetoothPermissions()) },
                  ) {
                    Icon(Icons.Rounded.Bluetooth, null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(cStrings.nearbyGrantBtPerm)
                  }
                }
                if (hasWifiDirectPerm) {
                  FilterChip(
                    selected = true,
                    onClick = {},
                    leadingIcon = { Icon(Icons.Rounded.Wifi, null, modifier = Modifier.size(16.dp)) },
                    label = { Text(cStrings.nearbyWifiReady) },
                  )
                } else {
                  OutlinedButton(
                    onClick = { wifiPermissionLauncher.launch(NearbyCommManager.requiredWifiDirectPermissions()) },
                  ) {
                    Icon(Icons.Rounded.Wifi, null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(cStrings.nearbyGrantWifiPerm)
                  }
                }
              }
            }
          }
        }

        // Session Control Card
        item(key = "session_card") {
          GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 18.dp) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
              Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                  Box(modifier = Modifier.size(10.dp).clip(CircleShape).background(stateColor))
                  Spacer(modifier = Modifier.width(8.dp))
                  Text(stateLabel, color = colors.textPrimary, fontWeight = FontWeight.Bold)
                }
                if (sessionState.isEncryptedSessionReady) {
                  Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier =
                      Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(WhatsAppGreen.copy(alpha = 0.16f))
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                  ) {
                    Icon(Icons.Rounded.Lock, null, tint = WhatsAppGreen, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                      text = "${cStrings.nearbyPairingCodeLabel}: ${sessionState.pairingCode}",
                      color = WhatsAppGreen,
                      style = MaterialTheme.typography.labelSmall,
                      fontWeight = FontWeight.Bold,
                    )
                  }
                }
              }

              Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                NeonGradientButton(
                  text = cStrings.nearbyHostButton,
                  onClick = onStartHosting,
                  modifier = Modifier.weight(1f).testTag("nearby_host_button"),
                )
                Button(
                  onClick = onStartScan,
                  modifier = Modifier.weight(1f).testTag("nearby_scan_button"),
                ) {
                  Text(cStrings.nearbyScanButton)
                }
              }

              if (sessionState.connectionState != NearbyConnectionState.DISCONNECTED) {
                OutlinedButton(
                  onClick = onDisconnect,
                  modifier = Modifier.fillMaxWidth(),
                ) {
                  Text(cStrings.nearbyDisconnectButton, color = BadgeRed)
                }
              }
            }
          }
        }

        // Active Encrypted Message / File Exchange Card
        if (sessionState.isEncryptedSessionReady) {
          item(key = "active_exchange") {
            val selectedSpace = localGroups.firstOrNull { it.id == selectedTargetGroupId }
            GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 18.dp) {
              Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                  text = "${cStrings.nearbyTargetGroupLabel}:",
                  color = colors.textSecondary,
                  style = MaterialTheme.typography.labelSmall,
                )
                if (localGroups.isNotEmpty()) {
                  LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(localGroups, key = { it.id }) { grp ->
                      FilterChip(
                        selected = grp.id == selectedTargetGroupId,
                        onClick = { selectedTargetGroupId = grp.id },
                        label = { Text(grp.name, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                      )
                    }
                  }
                }
                OutlinedTextField(
                  value = messageInput,
                  onValueChange = { messageInput = it.take(1500) },
                  label = { Text(cStrings.nearbySendTestHint) },
                  modifier = Modifier.fillMaxWidth().testTag("nearby_message_input"),
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                  OutlinedButton(
                    onClick = {
                      mediaPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageAndVideo))
                    },
                    modifier = Modifier.weight(1f),
                  ) {
                    Icon(Icons.Rounded.Image, null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(cStrings.attachImageVideo, maxLines = 1, overflow = TextOverflow.Ellipsis)
                  }
                  OutlinedButton(
                    onClick = { docPicker.launch(arrayOf("application/pdf", "text/*", "application/*")) },
                    modifier = Modifier.weight(1f),
                  ) {
                    Icon(Icons.Rounded.AttachFile, null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(cStrings.attachFile, maxLines = 1, overflow = TextOverflow.Ellipsis)
                  }
                }
                Button(
                  enabled = messageInput.isNotBlank(),
                  onClick = {
                    scope.launch {
                      onSendNearbyText(selectedSpace, messageInput).onSuccess {
                        messageInput = ""
                      }
                    }
                  },
                  modifier = Modifier.fillMaxWidth().testTag("nearby_send_button"),
                ) {
                  Icon(Icons.AutoMirrored.Rounded.Send, null, modifier = Modifier.size(16.dp))
                  Spacer(modifier = Modifier.width(6.dp))
                  Text(cStrings.sendAction)
                }
                Text(
                  text = "TX: ${sessionState.packetsSent} · RX: ${sessionState.packetsReceived}",
                  color = colors.textMuted,
                  style = MaterialTheme.typography.labelSmall,
                )
                if (selectedSpace != null) {
                  OutlinedButton(onClick = { onOpenGroup(selectedSpace) }, modifier = Modifier.fillMaxWidth()) {
                    Text(selectedSpace.name)
                  }
                }
              }
            }
          }
        }

        // Discovered Peers
        item(key = "peers_header") {
          Text(cStrings.nearbyPeersTitle, color = colors.textPrimary, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        }
        if (discoveredPeers.isEmpty()) {
          item(key = "no_peers") {
            GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 16.dp) {
              Text(cStrings.nearbyNoPeersYet, color = colors.textSecondary, modifier = Modifier.padding(16.dp))
            }
          }
        } else {
          items(discoveredPeers, key = { it.id }) { peer ->
            GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 14.dp) {
              Row(modifier = Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(
                  imageVector =
                    if (peer.transport == NearbyTransportType.BLUETOOTH_RFCOMM) Icons.Rounded.Bluetooth
                    else Icons.Rounded.Wifi,
                  contentDescription = null,
                  tint = NeonBlueEnd,
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                  Text(peer.name, color = colors.textPrimary, fontWeight = FontWeight.Bold)
                  Text(peer.transport.localizedLabel(cStrings), color = colors.textSecondary, style = MaterialTheme.typography.labelSmall)
                }
                Button(onClick = { onConnectPeer(peer) }) {
                  Text(cStrings.nearbyConnectButton)
                }
              }
            }
          }
        }
      }
    }
  }
}
