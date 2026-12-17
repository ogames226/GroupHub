package com.example.data.sync

import com.example.model.ChannelPost
import com.example.model.CommunitySpace
import com.example.model.GroupChatMessage
import com.example.model.SpaceMember
import com.example.model.SyncState

/**
 * Pure JVM deterministic conflict resolver using (version, updatedAtMillis) Last-Write-Wins
 * while preserving device-local preferences (favorites, muted, savedOffline) and
 * deduplicating records by UUID.
 */
object SyncConflictResolver {

  data class Resolution<T>(
    val winner: T,
    val hadConflict: Boolean,
  )

  fun resolveSpace(local: CommunitySpace?, remote: CommunitySpace): Resolution<CommunitySpace> {
    if (local == null) {
      return Resolution(remote.copy(syncState = SyncState.SYNCED), hadConflict = false)
    }
    val preservedRemote =
      remote.copy(
        isFavorite = local.isFavorite,
        isMuted = local.isMuted,
        isPinned = local.isPinned,
        isSubscribedOrJoined = local.isSubscribedOrJoined || remote.isSubscribedOrJoined,
        avatarPath = remote.avatarPath ?: local.avatarPath,
        coverPath = remote.coverPath ?: local.coverPath,
        syncState = SyncState.SYNCED,
      )
    if (local.syncState == SyncState.SYNCED || local.syncState == SyncState.LOCAL_ONLY) {
      return Resolution(preservedRemote, hadConflict = false)
    }
    val remoteWins =
      remote.version > local.version ||
        (remote.version == local.version && remote.updatedAtMillis >= local.updatedAtMillis)
    return if (remoteWins) {
      Resolution(preservedRemote, hadConflict = local.updatedAtMillis != remote.updatedAtMillis)
    } else {
      Resolution(
        local.copy(
          version = maxOf(local.version, remote.version) + 1,
          syncState = SyncState.PENDING_UPDATE,
        ),
        hadConflict = true,
      )
    }
  }

  fun resolvePost(local: ChannelPost?, remote: ChannelPost): Resolution<ChannelPost> {
    if (local == null) {
      return Resolution(remote.copy(syncState = SyncState.SYNCED), hadConflict = false)
    }
    val preservedRemote =
      remote.copy(
        isSavedOffline = local.isSavedOffline,
        attachmentLocalPath = local.attachmentLocalPath ?: remote.attachmentLocalPath,
        syncState = SyncState.SYNCED,
      )
    if (local.syncState == SyncState.SYNCED || local.syncState == SyncState.LOCAL_ONLY) {
      return Resolution(preservedRemote, hadConflict = false)
    }
    val remoteWins =
      remote.version > local.version ||
        (remote.version == local.version && remote.updatedAtMillis >= local.updatedAtMillis)
    return if (remoteWins) {
      Resolution(preservedRemote, hadConflict = local.content != remote.content)
    } else {
      Resolution(
        local.copy(
          version = maxOf(local.version, remote.version) + 1,
          syncState = SyncState.PENDING_UPDATE,
        ),
        hadConflict = true,
      )
    }
  }

  fun resolveMessage(local: GroupChatMessage?, remote: GroupChatMessage): Resolution<GroupChatMessage> {
    if (local == null) {
      return Resolution(remote.copy(syncState = SyncState.SYNCED), hadConflict = false)
    }
    val preservedRemote =
      remote.copy(
        attachmentLocalPath = local.attachmentLocalPath ?: remote.attachmentLocalPath,
        viaNearby = local.viaNearby || remote.viaNearby,
        syncState = SyncState.SYNCED,
      )
    if (local.syncState == SyncState.SYNCED || local.syncState == SyncState.LOCAL_ONLY) {
      return Resolution(preservedRemote, hadConflict = false)
    }
    val remoteWins =
      remote.version > local.version ||
        (remote.version == local.version && remote.updatedAtMillis >= local.updatedAtMillis)
    return if (remoteWins) {
      Resolution(preservedRemote, hadConflict = local.text != remote.text)
    } else {
      Resolution(
        local.copy(
          version = maxOf(local.version, remote.version) + 1,
          syncState = SyncState.PENDING_UPDATE,
        ),
        hadConflict = true,
      )
    }
  }

  fun resolveMember(local: SpaceMember?, remote: SpaceMember): Resolution<SpaceMember> {
    if (local == null) {
      return Resolution(remote.copy(syncState = SyncState.SYNCED), hadConflict = false)
    }
    if (local.syncState == SyncState.SYNCED || local.syncState == SyncState.LOCAL_ONLY) {
      return Resolution(remote.copy(syncState = SyncState.SYNCED), hadConflict = false)
    }
    val remoteWins = remote.updatedAtMillis >= local.updatedAtMillis
    return if (remoteWins) {
      Resolution(remote.copy(syncState = SyncState.SYNCED), hadConflict = false)
    } else {
      Resolution(local.copy(syncState = SyncState.PENDING_UPDATE), hadConflict = true)
    }
  }
}
