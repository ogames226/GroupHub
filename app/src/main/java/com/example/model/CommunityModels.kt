package com.example.model

import androidx.compose.runtime.Immutable
import com.example.i18n.CommunityStrings
import java.util.UUID

enum class SpaceKind(val id: String) {
  CHANNEL("channel"),
  GROUP("group");

  fun localizedLabel(strings: CommunityStrings): String =
    when (this) {
      CHANNEL -> strings.spaceKindChannel
      GROUP -> strings.spaceKindGroup
    }

  companion object {
    fun fromId(id: String?): SpaceKind =
      entries.firstOrNull { it.id.equals(id, ignoreCase = true) } ?: GROUP
  }
}

enum class SpaceVisibility(val id: String) {
  PUBLIC("public"),
  PRIVATE("private");

  fun localizedLabel(strings: CommunityStrings): String =
    when (this) {
      PUBLIC -> strings.visibilityPublic
      PRIVATE -> strings.visibilityPrivate
    }

  companion object {
    fun fromId(id: String?): SpaceVisibility =
      entries.firstOrNull { it.id.equals(id, ignoreCase = true) } ?: PUBLIC
  }
}

enum class SyncState(val id: String) {
  LOCAL_ONLY("local_only"),
  SYNCED("synced"),
  PENDING_UPLOAD("pending_upload"),
  PENDING_UPDATE("pending_update"),
  CONFLICT("conflict");

  fun localizedLabel(strings: CommunityStrings): String =
    when (this) {
      LOCAL_ONLY -> strings.localOnlyLabel
      SYNCED -> strings.syncedLabel
      PENDING_UPLOAD -> strings.pendingSyncLabel
      PENDING_UPDATE -> strings.pendingSyncLabel
      CONFLICT -> strings.conflictLabel
    }

  companion object {
    fun fromId(id: String?): SyncState =
      entries.firstOrNull { it.id.equals(id, ignoreCase = true) } ?: LOCAL_ONLY
  }
}

enum class MemberRole(val id: String, val rank: Int) {
  OWNER("owner", 4),
  ADMIN("admin", 3),
  MODERATOR("moderator", 2),
  MEMBER("member", 1);

  fun localizedLabel(strings: CommunityStrings): String =
    when (this) {
      OWNER -> strings.roleOwner
      ADMIN -> strings.roleAdmin
      MODERATOR -> strings.roleModerator
      MEMBER -> strings.roleMember
    }

  companion object {
    fun fromId(id: String?): MemberRole =
      entries.firstOrNull { it.id.equals(id, ignoreCase = true) } ?: MEMBER
  }
}

enum class PostMediaType(val id: String) {
  TEXT("text"),
  IMAGE("image"),
  VIDEO("video"),
  LINK("link"),
  FILE("file");

  fun localizedLabel(strings: CommunityStrings): String =
    when (this) {
      TEXT -> strings.postContentLabel
      IMAGE, VIDEO -> strings.attachImageVideo
      LINK -> strings.postLinkLabel
      FILE -> strings.attachFile
    }

  companion object {
    fun fromId(id: String?): PostMediaType =
      entries.firstOrNull { it.id.equals(id, ignoreCase = true) } ?: TEXT
  }
}

enum class MessageType(val id: String) {
  TEXT("text"),
  IMAGE("image"),
  VIDEO("video"),
  FILE("file"),
  SYSTEM("system");

  companion object {
    fun fromId(id: String?): MessageType =
      entries.firstOrNull { it.id.equals(id, ignoreCase = true) } ?: TEXT
  }
}

@Immutable
data class CommunitySpace(
  val id: String = UUID.randomUUID().toString(),
  val name: String,
  val description: String = "",
  val kind: SpaceKind = SpaceKind.GROUP,
  val visibility: SpaceVisibility = SpaceVisibility.PUBLIC,
  val categoryId: String = "general",
  val avatarPath: String? = null,
  val coverPath: String? = null,
  val isLocalOnly: Boolean = false,
  val isSubscribedOrJoined: Boolean = true,
  val isFavorite: Boolean = false,
  val isMuted: Boolean = false,
  val isPinned: Boolean = false,
  val inviteCode: String = "",
  val memberCount: Int = 1,
  val ownerId: String = "",
  val ownerName: String = "",
  val currentUserRole: MemberRole = MemberRole.MEMBER,
  val version: Long = 1L,
  val createdAtMillis: Long = System.currentTimeMillis(),
  val updatedAtMillis: Long = System.currentTimeMillis(),
  val deleted: Boolean = false,
  val syncState: SyncState = SyncState.LOCAL_ONLY,
  val encryptedSecretNote: String = "",
)

@Immutable
data class ChannelPost(
  val id: String = UUID.randomUUID().toString(),
  val spaceId: String,
  val authorId: String,
  val authorName: String,
  val title: String = "",
  val content: String,
  val mediaType: PostMediaType = PostMediaType.TEXT,
  val linkUrl: String = "",
  val attachmentId: String? = null,
  val attachmentName: String? = null,
  val attachmentMime: String? = null,
  val attachmentSizeBytes: Long = 0L,
  val attachmentLocalPath: String? = null,
  val attachmentRemoteUrl: String? = null,
  val isPinned: Boolean = false,
  val isSavedOffline: Boolean = false,
  val version: Long = 1L,
  val createdAtMillis: Long = System.currentTimeMillis(),
  val updatedAtMillis: Long = System.currentTimeMillis(),
  val deleted: Boolean = false,
  val syncState: SyncState = SyncState.LOCAL_ONLY,
)

@Immutable
data class GroupChatMessage(
  val id: String = UUID.randomUUID().toString(),
  val spaceId: String,
  val senderId: String,
  val senderName: String,
  val text: String,
  val messageType: MessageType = MessageType.TEXT,
  val attachmentId: String? = null,
  val attachmentName: String? = null,
  val attachmentMime: String? = null,
  val attachmentSizeBytes: Long = 0L,
  val attachmentLocalPath: String? = null,
  val attachmentRemoteUrl: String? = null,
  val replyToMessageId: String? = null,
  val replyPreviewText: String? = null,
  val isPinned: Boolean = false,
  val isEdited: Boolean = false,
  val viaNearby: Boolean = false,
  val version: Long = 1L,
  val createdAtMillis: Long = System.currentTimeMillis(),
  val updatedAtMillis: Long = System.currentTimeMillis(),
  val deleted: Boolean = false,
  val syncState: SyncState = SyncState.LOCAL_ONLY,
)

@Immutable
data class SpaceMember(
  val id: String,
  val spaceId: String,
  val userId: String,
  val displayName: String,
  val role: MemberRole = MemberRole.MEMBER,
  val isMuted: Boolean = false,
  val joinedAtMillis: Long = System.currentTimeMillis(),
  val updatedAtMillis: Long = System.currentTimeMillis(),
  val deleted: Boolean = false,
  val syncState: SyncState = SyncState.LOCAL_ONLY,
) {
  companion object {
    fun buildId(spaceId: String, userId: String): String = "${spaceId}_${userId}"
  }
}

@Immutable
data class LocalAttachment(
  val id: String = UUID.randomUUID().toString(),
  val spaceId: String,
  val ownerRecordId: String,
  val fileName: String,
  val mimeType: String,
  val sizeBytes: Long,
  val localPath: String,
  val remoteUrl: String? = null,
  val thumbnailPath: String? = null,
  val isDownloaded: Boolean = true,
  val createdAtMillis: Long = System.currentTimeMillis(),
)

@Immutable
data class ActivityLogItem(
  val id: String = UUID.randomUUID().toString(),
  val spaceId: String,
  val spaceName: String,
  val spaceKind: SpaceKind,
  val title: String,
  val subtitle: String,
  val timestampMillis: Long = System.currentTimeMillis(),
  val isLocalOnly: Boolean = true,
)

@Immutable
data class SyncStatusState(
  val isSyncing: Boolean = false,
  val progress: Float = 0f,
  val currentLabel: String = "",
  val pendingCount: Int = 0,
  val conflictCount: Int = 0,
  val lastSyncMillis: Long = 0L,
  val lastError: String? = null,
)

enum class HubFilterSection {
  DISCOVER_CHANNELS,
  DISCOVER_GROUPS,
  LOCAL_CHANNELS,
  LOCAL_GROUPS,
  SUBSCRIBED_CHANNELS,
  JOINED_GROUPS,
  SAVED_OFFLINE,
  RECENT_ACTIVITY,
}

enum class NearbyTransportType(val id: String) {
  WIFI_NSD("wifi_nsd"),
  WIFI_DIRECT("wifi_direct"),
  BLUETOOTH_RFCOMM("bluetooth_rfcomm");

  fun localizedLabel(strings: CommunityStrings): String =
    when (this) {
      WIFI_NSD -> strings.nearbyLanReady
      WIFI_DIRECT -> strings.nearbyWifiReady
      BLUETOOTH_RFCOMM -> strings.nearbyBtReady
    }
}

enum class NearbyConnectionState {
  DISCONNECTED,
  DISCOVERING,
  PAIRING,
  CONNECTED,
  RECONNECTING,
}

@Immutable
data class NearbyPeerDevice(
  val id: String,
  val name: String,
  val transport: NearbyTransportType,
  val address: String,
  val port: Int = 0,
  val deviceUuid: String = "",
)

@Immutable
data class NearbySessionState(
  val connectionState: NearbyConnectionState = NearbyConnectionState.DISCONNECTED,
  val isHosting: Boolean = false,
  val connectedPeer: NearbyPeerDevice? = null,
  val pairingCode: String = "",
  val isEncryptedSessionReady: Boolean = false,
  val activeTransport: NearbyTransportType? = null,
  val statusMessage: String = "",
  val packetsSent: Int = 0,
  val packetsReceived: Int = 0,
)

data class NearbyPacket(
  val packetId: String = UUID.randomUUID().toString(),
  val senderId: String,
  val senderName: String,
  val targetSpaceId: String,
  val targetSpaceName: String,
  val targetSpaceKind: SpaceKind = SpaceKind.GROUP,
  val payloadType: MessageType = MessageType.TEXT,
  val text: String = "",
  val replyToMessageId: String? = null,
  val replyPreviewText: String? = null,
  val fileName: String? = null,
  val mimeType: String? = null,
  val fileBase64: String? = null,
  val timestampMillis: Long = System.currentTimeMillis(),
)

object SpacePermissions {
  fun canManageSpace(role: MemberRole): Boolean = role == MemberRole.OWNER || role == MemberRole.ADMIN

  fun canManageMembers(role: MemberRole): Boolean = role == MemberRole.OWNER || role == MemberRole.ADMIN

  fun canPostInChannel(role: MemberRole): Boolean =
    role == MemberRole.OWNER || role == MemberRole.ADMIN || role == MemberRole.MODERATOR

  fun canPinContent(role: MemberRole): Boolean =
    role == MemberRole.OWNER || role == MemberRole.ADMIN || role == MemberRole.MODERATOR

  fun canEditOrDeletePost(role: MemberRole, authorId: String, currentUserId: String): Boolean =
    canManageSpace(role) ||
      (role == MemberRole.MODERATOR && authorId == currentUserId) ||
      authorId == currentUserId && role >= MemberRole.MODERATOR

  fun canDeleteMessage(role: MemberRole, senderId: String, currentUserId: String): Boolean =
    senderId == currentUserId ||
      role == MemberRole.OWNER ||
      role == MemberRole.ADMIN ||
      role == MemberRole.MODERATOR

  fun canEditMessage(senderId: String, currentUserId: String): Boolean = senderId == currentUserId
}

object MediaValidationPolicy {
  const val MAX_IMAGE_BYTES: Long = 10L * 1024L * 1024L
  const val MAX_VIDEO_BYTES: Long = 35L * 1024L * 1024L
  const val MAX_FILE_BYTES: Long = 20L * 1024L * 1024L
  const val MAX_NEARBY_FILE_BYTES: Long = 4L * 1024L * 1024L

  private val blockedExtensions =
    setOf("apk", "dex", "jar", "so", "exe", "bat", "sh", "cmd", "msi", "js", "vbs")

  private val allowedMimePrefixes =
    listOf("image/", "video/", "audio/", "text/", "application/pdf", "application/zip")

  private val allowedDocMimes =
    setOf(
      "application/msword",
      "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
      "application/vnd.ms-excel",
      "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
      "application/vnd.ms-powerpoint",
      "application/vnd.openxmlformats-officedocument.presentationml.presentation",
      "application/json",
    )

  sealed interface ValidationResult {
    data object Valid : ValidationResult
    data class Invalid(val reasonCode: String) : ValidationResult
  }

  fun validateAttachment(
    fileName: String,
    mimeType: String,
    sizeBytes: Long,
    maxLimitOverride: Long? = null,
  ): ValidationResult {
    val cleanName = fileName.trim()
    if (cleanName.isEmpty()) return ValidationResult.Invalid("EMPTY_FILE_NAME")
    val ext = cleanName.substringAfterLast('.', "").lowercase()
    if (ext in blockedExtensions) return ValidationResult.Invalid("BLOCKED_EXECUTABLE_TYPE")

    val lowerMime = mimeType.lowercase().trim()
    val mimeAllowed =
      lowerMime.isNotEmpty() &&
        (allowedMimePrefixes.any { lowerMime.startsWith(it) } || lowerMime in allowedDocMimes)
    if (!mimeAllowed && lowerMime != "application/octet-stream") {
      return ValidationResult.Invalid("UNSUPPORTED_MIME_TYPE")
    }
    if (lowerMime == "application/octet-stream" && ext.isEmpty()) {
      return ValidationResult.Invalid("UNSUPPORTED_MIME_TYPE")
    }

    val limit =
      maxLimitOverride
        ?: when {
          lowerMime.startsWith("image/") -> MAX_IMAGE_BYTES
          lowerMime.startsWith("video/") -> MAX_VIDEO_BYTES
          else -> MAX_FILE_BYTES
        }
    if (sizeBytes <= 0L) return ValidationResult.Invalid("EMPTY_FILE")
    if (sizeBytes > limit) return ValidationResult.Invalid("FILE_TOO_LARGE")
    return ValidationResult.Valid
  }

  fun sanitizeFileName(raw: String): String {
    val cleaned = raw.replace(Regex("[^A-Za-z0-9._-]"), "_").trim('_')
    return cleaned.ifBlank { "attachment_${System.currentTimeMillis()}" }.take(80)
  }
}
