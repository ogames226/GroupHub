package com.example.nearby

import com.example.model.MessageType
import com.example.model.NearbyPacket
import com.example.model.SpaceKind
import com.example.security.CryptoCipherCore
import java.io.DataInputStream
import java.io.DataOutputStream
import java.io.EOFException
import javax.crypto.SecretKey
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

/**
 * Pure JVM length-prefixed framing & AES-256-GCM encryption codec for Nearby P2P sockets
 * (shared across Wi-Fi LAN NSD, Wi-Fi Direct, and Bluetooth RFCOMM).
 */
object NearbyPacketCodec {
  const val FRAME_HANDSHAKE_PUBKEY: Byte = 0x01
  const val FRAME_ENCRYPTED_PACKET: Byte = 0x02
  const val FRAME_HEARTBEAT: Byte = 0x03
  private const val MAX_FRAME_BYTES = 8 * 1024 * 1024

  private val json = Json {
    ignoreUnknownKeys = true
    encodeDefaults = true
  }

  @Serializable
  private data class WirePacket(
    val packetId: String = "",
    val senderId: String = "",
    val senderName: String = "",
    val targetSpaceId: String = "",
    val targetSpaceName: String = "",
    val targetSpaceKind: String = SpaceKind.GROUP.id,
    val payloadType: String = MessageType.TEXT.id,
    val text: String = "",
    val replyToMessageId: String? = null,
    val replyPreviewText: String? = null,
    val fileName: String? = null,
    val mimeType: String? = null,
    val fileBase64: String? = null,
    val timestampMillis: Long = 0L,
  )

  fun encodeJson(packet: NearbyPacket): String =
    json.encodeToString(
      WirePacket(
        packetId = packet.packetId,
        senderId = packet.senderId,
        senderName = packet.senderName,
        targetSpaceId = packet.targetSpaceId,
        targetSpaceName = packet.targetSpaceName,
        targetSpaceKind = packet.targetSpaceKind.id,
        payloadType = packet.payloadType.id,
        text = packet.text,
        replyToMessageId = packet.replyToMessageId,
        replyPreviewText = packet.replyPreviewText,
        fileName = packet.fileName,
        mimeType = packet.mimeType,
        fileBase64 = packet.fileBase64,
        timestampMillis = packet.timestampMillis,
      )
    )

  fun decodeJson(raw: String): NearbyPacket {
    val wire = json.decodeFromString<WirePacket>(raw)
    return NearbyPacket(
      packetId = wire.packetId,
      senderId = wire.senderId,
      senderName = wire.senderName,
      targetSpaceId = wire.targetSpaceId,
      targetSpaceName = wire.targetSpaceName,
      targetSpaceKind = SpaceKind.fromId(wire.targetSpaceKind),
      payloadType = MessageType.fromId(wire.payloadType),
      text = wire.text,
      replyToMessageId = wire.replyToMessageId?.takeIf { it.isNotBlank() },
      replyPreviewText = wire.replyPreviewText?.takeIf { it.isNotBlank() },
      fileName = wire.fileName?.takeIf { it.isNotBlank() },
      mimeType = wire.mimeType?.takeIf { it.isNotBlank() },
      fileBase64 = wire.fileBase64?.takeIf { it.isNotBlank() },
      timestampMillis = if (wire.timestampMillis > 0L) wire.timestampMillis else System.currentTimeMillis(),
    )
  }

  fun writeFrame(output: DataOutputStream, frameType: Byte, payload: ByteArray) {
    require(payload.size <= MAX_FRAME_BYTES) { "Frame too large" }
    synchronized(output) {
      output.writeByte(frameType.toInt())
      output.writeInt(payload.size)
      output.write(payload)
      output.flush()
    }
  }

  fun readFrame(input: DataInputStream): Pair<Byte, ByteArray> {
    val frameType = input.readByte()
    val len = input.readInt()
    if (len < 0 || len > MAX_FRAME_BYTES) {
      throw IllegalStateException("Invalid frame length: $len")
    }
    val buf = ByteArray(len)
    var readTotal = 0
    while (readTotal < len) {
      val r = input.read(buf, readTotal, len - readTotal)
      if (r < 0) throw EOFException("Stream ended mid-frame")
      readTotal += r
    }
    return frameType to buf
  }

  fun writeEncryptedPacket(
    output: DataOutputStream,
    packet: NearbyPacket,
    sessionKey: SecretKey,
  ) {
    val jsonBytes = encodeJson(packet).toByteArray(Charsets.UTF_8)
    val encrypted = CryptoCipherCore.encryptBytes(jsonBytes, sessionKey)
    writeFrame(output, FRAME_ENCRYPTED_PACKET, encrypted)
  }

  fun decryptPacket(payload: ByteArray, sessionKey: SecretKey): NearbyPacket {
    val decrypted = CryptoCipherCore.decryptBytes(payload, sessionKey)
    return decodeJson(decrypted.toString(Charsets.UTF_8))
  }
}
