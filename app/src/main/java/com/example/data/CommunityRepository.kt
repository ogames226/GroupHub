package com.example.data

import com.example.data.local.ActivityLogEntity
import com.example.data.local.ChannelPostEntity
import com.example.data.local.CommunityDao
import com.example.data.local.CommunitySpaceEntity
import com.example.data.local.GroupChatMessageEntity
import com.example.data.local.LocalAttachmentEntity
import com.example.data.local.LocalMediaStorage
import com.example.data.local.SpaceMemberEntity
import com.example.model.ActivityLogItem
import com.example.model.ChannelPost
import com.example.model.CommunitySpace
import com.example.model.GroupChatMessage
import com.example.model.LocalAttachment
import com.example.model.MemberRole
import com.example.model.MessageType
import com.example.model.NearbyPacket
import com.example.model.PostMediaType
import com.example.model.SpaceKind
import com.example.model.SpaceMember
import com.example.model.SpacePermissions
import com.example.model.SpaceVisibility
import com.example.model.SyncState
import java.util.UUID
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class CommunityRepository(
  private val dao: CommunityDao,
  private val mediaStorage: LocalMediaStorage? = null,
) {
  val allSpaces: Flow<List<CommunitySpace>> =
    dao.observeAllSpaces().map { list -> list.map { it.toDomain() } }

  val savedOfflinePosts: Flow<List<ChannelPost>> =
    dao.observeSavedOfflinePosts().map { list -> list.map { it.toDomain() } }

  val recentActivity: Flow<List<ActivityLogItem>> =
    dao.observeRecentActivity().map { list -> list.map { it.toDomain() } }

  val pendingSyncCount: Flow<Int> = dao.observePendingSyncCount()

  val conflictCount: Flow<Int> = dao.observeConflictCount()

  fun observeSpace(spaceId: String): Flow<CommunitySpace?> =
    dao.observeSpaceById(spaceId).map { it?.toDomain() }

  fun observePosts(spaceId: String, query: String, limit: Int): Flow<List<ChannelPost>> =
    if (query.isBlank()) {
      dao.observePostsForSpace(spaceId, limit).map { list -> list.map { it.toDomain() } }
    } else {
      dao.searchPostsForSpace(spaceId, query.trim(), limit).map { list -> list.map { it.toDomain() } }
    }

  fun observeMessages(spaceId: String, query: String, limit: Int): Flow<List<GroupChatMessage>> =
    if (query.isBlank()) {
      dao.observeMessagesForSpace(spaceId, limit).map { list -> list.map { it.toDomain() } }
    } else {
      dao.searchMessagesForSpace(spaceId, query.trim(), limit).map { list -> list.map { it.toDomain() } }
    }

  fun observeMembers(spaceId: String): Flow<List<SpaceMember>> =
    dao.observeMembersForSpace(spaceId).map { list -> list.map { it.toDomain() } }

  fun observeAttachments(spaceId: String): Flow<List<LocalAttachment>> =
    dao.observeAttachmentsForSpace(spaceId).map { list -> list.map { it.toDomain() } }

  fun searchAllSpaces(query: String): Flow<List<CommunitySpace>> =
    dao.searchSpaces(query.trim()).map { list -> list.map { it.toDomain() } }

  fun searchAllPosts(query: String): Flow<List<ChannelPost>> =
    dao.searchAllPosts(query.trim()).map { list -> list.map { it.toDomain() } }

  fun searchAllMessages(query: String): Flow<List<GroupChatMessage>> =
    dao.searchAllMessages(query.trim()).map { list -> list.map { it.toDomain() } }

  suspend fun createSpace(
    name: String,
    description: String,
    kind: SpaceKind,
    visibility: SpaceVisibility,
    categoryId: String,
    isLocalOnly: Boolean,
    ownerId: String,
    ownerName: String,
    avatarPath: String? = null,
    coverPath: String? = null,
    inviteCode: String = "",
    secretNote: String = "",
  ): Result<CommunitySpace> =
    runCatching {
      val cleanName = name.trim()
      require(cleanName.length >= 2) { "NAME_TOO_SHORT" }
      val now = System.currentTimeMillis()
      val effectiveInvite =
        if (visibility == SpaceVisibility.PRIVATE && inviteCode.isBlank()) {
          UUID.randomUUID().toString().replace("-", "").take(8).uppercase()
        } else {
          inviteCode.trim()
        }
      val space =
        CommunitySpace(
          id = UUID.randomUUID().toString(),
          name = cleanName,
          description = description.trim(),
          kind = kind,
          visibility = visibility,
          categoryId = categoryId.ifBlank { "general" },
          avatarPath = avatarPath,
          coverPath = coverPath,
          isLocalOnly = isLocalOnly,
          isSubscribedOrJoined = true,
          isFavorite = false,
          isMuted = false,
          isPinned = false,
          inviteCode = effectiveInvite,
          memberCount = 1,
          ownerId = ownerId,
          ownerName = ownerName.ifBlank { "Member" },
          currentUserRole = MemberRole.OWNER,
          version = 1L,
          createdAtMillis = now,
          updatedAtMillis = now,
          deleted = false,
          syncState = if (isLocalOnly) SyncState.LOCAL_ONLY else SyncState.PENDING_UPLOAD,
          encryptedSecretNote = secretNote.trim(),
        )
      dao.upsertSpace(CommunitySpaceEntity.fromDomain(space))
      dao.upsertMember(
        SpaceMemberEntity.fromDomain(
          SpaceMember(
            id = SpaceMember.buildId(space.id, ownerId),
            spaceId = space.id,
            userId = ownerId,
            displayName = space.ownerName,
            role = MemberRole.OWNER,
            joinedAtMillis = now,
            updatedAtMillis = now,
            syncState = if (isLocalOnly) SyncState.LOCAL_ONLY else SyncState.PENDING_UPLOAD,
          )
        )
      )
      logActivity(
        spaceId = space.id,
        spaceName = space.name,
        spaceKind = space.kind,
        title = space.name,
        subtitle = if (isLocalOnly) "Local ${kind.id}" else "Created ${kind.id}",
        isLocalOnly = isLocalOnly,
      )
      space
    }

  suspend fun updateSpace(
    spaceId: String,
    actorId: String,
    name: String,
    description: String,
    visibility: SpaceVisibility,
    categoryId: String,
    avatarPath: String?,
    coverPath: String?,
  ): Result<CommunitySpace> =
    runCatching {
      val existing = dao.getSpaceByIdOnce(spaceId)?.toDomain() ?: error("SPACE_NOT_FOUND")
      val role = resolveActorRole(spaceId, actorId, existing)
      require(SpacePermissions.canManageSpace(role)) { "PERMISSION_DENIED" }
      val cleanName = name.trim()
      require(cleanName.length >= 2) { "NAME_TOO_SHORT" }
      val updated =
        existing.copy(
          name = cleanName,
          description = description.trim(),
          visibility = visibility,
          categoryId = categoryId.ifBlank { existing.categoryId },
          avatarPath = avatarPath,
          coverPath = coverPath,
          version = existing.version + 1L,
          updatedAtMillis = System.currentTimeMillis(),
          syncState = if (existing.isLocalOnly) SyncState.LOCAL_ONLY else SyncState.PENDING_UPDATE,
        )
      dao.upsertSpace(CommunitySpaceEntity.fromDomain(updated))
      updated
    }

  suspend fun deleteSpace(spaceId: String, actorId: String): Result<Unit> =
    runCatching {
      val existing = dao.getSpaceByIdOnce(spaceId)?.toDomain() ?: return@runCatching
      val role = resolveActorRole(spaceId, actorId, existing)
      require(role == MemberRole.OWNER || SpacePermissions.canManageSpace(role)) { "PERMISSION_DENIED" }
      val updated =
        existing.copy(
          deleted = true,
          version = existing.version + 1L,
          updatedAtMillis = System.currentTimeMillis(),
          syncState = if (existing.isLocalOnly) SyncState.LOCAL_ONLY else SyncState.PENDING_UPDATE,
        )
      dao.upsertSpace(CommunitySpaceEntity.fromDomain(updated))
      mediaStorage?.deleteLocalFile(existing.avatarPath)
      mediaStorage?.deleteLocalFile(existing.coverPath)
    }

  suspend fun toggleSubscribeOrJoin(spaceId: String, userId: String, displayName: String): Result<CommunitySpace> =
    runCatching {
      val existing = dao.getSpaceByIdOnce(spaceId)?.toDomain() ?: error("SPACE_NOT_FOUND")
      val nextJoined = !existing.isSubscribedOrJoined
      val now = System.currentTimeMillis()
      val updated =
        existing.copy(
          isSubscribedOrJoined = nextJoined,
          memberCount = (existing.memberCount + if (nextJoined) 1 else -1).coerceAtLeast(0),
          currentUserRole = if (nextJoined && existing.ownerId == userId) MemberRole.OWNER else existing.currentUserRole,
          updatedAtMillis = now,
        )
      dao.upsertSpace(CommunitySpaceEntity.fromDomain(updated))
      if (!existing.isLocalOnly) {
        val member =
          SpaceMember(
            id = SpaceMember.buildId(spaceId, userId),
            spaceId = spaceId,
            userId = userId,
            displayName = displayName.ifBlank { "Member" },
            role = if (existing.ownerId == userId) MemberRole.OWNER else MemberRole.MEMBER,
            joinedAtMillis = now,
            updatedAtMillis = now,
            deleted = !nextJoined,
            syncState = SyncState.PENDING_UPDATE,
          )
        dao.upsertMember(SpaceMemberEntity.fromDomain(member))
      }
      logActivity(
        spaceId = updated.id,
        spaceName = updated.name,
        spaceKind = updated.kind,
        title = updated.name,
        subtitle = if (nextJoined) "Joined" else "Left",
        isLocalOnly = updated.isLocalOnly,
      )
      updated
    }

  suspend fun toggleSpaceFavorite(spaceId: String): Result<Boolean> =
    runCatching {
      val existing = dao.getSpaceByIdOnce(spaceId)?.toDomain() ?: error("SPACE_NOT_FOUND")
      val next = !existing.isFavorite
      dao.upsertSpace(CommunitySpaceEntity.fromDomain(existing.copy(isFavorite = next)))
      next
    }

  suspend fun toggleSpaceMuted(spaceId: String): Result<Boolean> =
    runCatching {
      val existing = dao.getSpaceByIdOnce(spaceId)?.toDomain() ?: error("SPACE_NOT_FOUND")
      val next = !existing.isMuted
      dao.upsertSpace(CommunitySpaceEntity.fromDomain(existing.copy(isMuted = next)))
      next
    }

  suspend fun toggleSpacePinned(spaceId: String): Result<Boolean> =
    runCatching {
      val existing = dao.getSpaceByIdOnce(spaceId)?.toDomain() ?: error("SPACE_NOT_FOUND")
      val next = !existing.isPinned
      dao.upsertSpace(CommunitySpaceEntity.fromDomain(existing.copy(isPinned = next)))
      next
    }

  // --- Channel Posts ---
  suspend fun createChannelPost(
    spaceId: String,
    authorId: String,
    authorName: String,
    title: String,
    content: String,
    mediaType: PostMediaType,
    linkUrl: String = "",
    attachment: LocalAttachment? = null,
  ): Result<ChannelPost> =
    runCatching {
      val space = dao.getSpaceByIdOnce(spaceId)?.toDomain() ?: error("SPACE_NOT_FOUND")
      val role = resolveActorRole(spaceId, authorId, space)
      require(SpacePermissions.canPostInChannel(role)) { "PERMISSION_DENIED" }
      require(content.trim().isNotEmpty() || attachment != null || linkUrl.isNotBlank()) { "EMPTY_POST" }

      val now = System.currentTimeMillis()
      val post =
        ChannelPost(
          id = attachment?.ownerRecordId?.takeIf { it.isNotBlank() } ?: UUID.randomUUID().toString(),
          spaceId = spaceId,
          authorId = authorId,
          authorName = authorName.ifBlank { "Admin" },
          title = title.trim(),
          content = content.trim(),
          mediaType = mediaType,
          linkUrl = linkUrl.trim(),
          attachmentId = attachment?.id,
          attachmentName = attachment?.fileName,
          attachmentMime = attachment?.mimeType,
          attachmentSizeBytes = attachment?.sizeBytes ?: 0L,
          attachmentLocalPath = attachment?.localPath,
          attachmentRemoteUrl = attachment?.remoteUrl,
          isPinned = false,
          isSavedOffline = space.isLocalOnly,
          version = 1L,
          createdAtMillis = now,
          updatedAtMillis = now,
          deleted = false,
          syncState = if (space.isLocalOnly) SyncState.LOCAL_ONLY else SyncState.PENDING_UPLOAD,
        )
      dao.upsertPost(ChannelPostEntity.fromDomain(post))
      if (attachment != null) {
        dao.upsertAttachment(LocalAttachmentEntity.fromDomain(attachment.copy(ownerRecordId = post.id)))
      }
      dao.upsertSpace(CommunitySpaceEntity.fromDomain(space.copy(updatedAtMillis = now)))
      logActivity(
        spaceId = space.id,
        spaceName = space.name,
        spaceKind = space.kind,
        title = post.title.ifBlank { space.name },
        subtitle = post.content.take(90),
        isLocalOnly = space.isLocalOnly,
      )
      post
    }

  suspend fun editChannelPost(
    postId: String,
    actorId: String,
    title: String,
    content: String,
    linkUrl: String,
  ): Result<ChannelPost> =
    runCatching {
      val existing = dao.getPostByIdOnce(postId)?.toDomain() ?: error("POST_NOT_FOUND")
      val space = dao.getSpaceByIdOnce(existing.spaceId)?.toDomain() ?: error("SPACE_NOT_FOUND")
      val role = resolveActorRole(space.id, actorId, space)
      require(SpacePermissions.canEditOrDeletePost(role, existing.authorId, actorId)) { "PERMISSION_DENIED" }
      val updated =
        existing.copy(
          title = title.trim(),
          content = content.trim(),
          linkUrl = linkUrl.trim(),
          version = existing.version + 1L,
          updatedAtMillis = System.currentTimeMillis(),
          syncState = if (space.isLocalOnly) SyncState.LOCAL_ONLY else SyncState.PENDING_UPDATE,
        )
      dao.upsertPost(ChannelPostEntity.fromDomain(updated))
      updated
    }

  suspend fun deleteChannelPost(postId: String, actorId: String): Result<Unit> =
    runCatching {
      val existing = dao.getPostByIdOnce(postId)?.toDomain() ?: return@runCatching
      val space = dao.getSpaceByIdOnce(existing.spaceId)?.toDomain() ?: error("SPACE_NOT_FOUND")
      val role = resolveActorRole(space.id, actorId, space)
      require(SpacePermissions.canEditOrDeletePost(role, existing.authorId, actorId)) { "PERMISSION_DENIED" }
      val updated =
        existing.copy(
          deleted = true,
          version = existing.version + 1L,
          updatedAtMillis = System.currentTimeMillis(),
          syncState = if (space.isLocalOnly) SyncState.LOCAL_ONLY else SyncState.PENDING_UPDATE,
        )
      dao.upsertPost(ChannelPostEntity.fromDomain(updated))
      mediaStorage?.deleteLocalFile(existing.attachmentLocalPath)
      dao.deleteAttachmentsForRecord(existing.id)
    }

  suspend fun togglePinPost(postId: String, actorId: String): Result<Boolean> =
    runCatching {
      val existing = dao.getPostByIdOnce(postId)?.toDomain() ?: error("POST_NOT_FOUND")
      val space = dao.getSpaceByIdOnce(existing.spaceId)?.toDomain() ?: error("SPACE_NOT_FOUND")
      val role = resolveActorRole(space.id, actorId, space)
      require(SpacePermissions.canPinContent(role)) { "PERMISSION_DENIED" }
      val next = !existing.isPinned
      dao.upsertPost(
        ChannelPostEntity.fromDomain(
          existing.copy(
            isPinned = next,
            version = existing.version + 1L,
            updatedAtMillis = System.currentTimeMillis(),
            syncState = if (space.isLocalOnly) SyncState.LOCAL_ONLY else SyncState.PENDING_UPDATE,
          )
        )
      )
      next
    }

  suspend fun toggleSavePostOffline(postId: String): Result<Boolean> =
    runCatching {
      val existing = dao.getPostByIdOnce(postId)?.toDomain() ?: error("POST_NOT_FOUND")
      val next = !existing.isSavedOffline
      dao.upsertPost(ChannelPostEntity.fromDomain(existing.copy(isSavedOffline = next)))
      next
    }

  // --- Group Chat Messages ---
  suspend fun sendChatMessage(
    spaceId: String,
    senderId: String,
    senderName: String,
    text: String,
    messageType: MessageType = MessageType.TEXT,
    attachment: LocalAttachment? = null,
    replyToMessageId: String? = null,
    replyPreviewText: String? = null,
    viaNearby: Boolean = false,
  ): Result<GroupChatMessage> =
    runCatching {
      val space = dao.getSpaceByIdOnce(spaceId)?.toDomain() ?: error("SPACE_NOT_FOUND")
      require(text.trim().isNotEmpty() || attachment != null) { "EMPTY_MESSAGE" }
      val now = System.currentTimeMillis()
      val msg =
        GroupChatMessage(
          id = attachment?.ownerRecordId?.takeIf { it.isNotBlank() } ?: UUID.randomUUID().toString(),
          spaceId = spaceId,
          senderId = senderId,
          senderName = senderName.ifBlank { "Member" },
          text = text.trim(),
          messageType = messageType,
          attachmentId = attachment?.id,
          attachmentName = attachment?.fileName,
          attachmentMime = attachment?.mimeType,
          attachmentSizeBytes = attachment?.sizeBytes ?: 0L,
          attachmentLocalPath = attachment?.localPath,
          attachmentRemoteUrl = attachment?.remoteUrl,
          replyToMessageId = replyToMessageId,
          replyPreviewText = replyPreviewText?.take(80),
          isPinned = false,
          isEdited = false,
          viaNearby = viaNearby,
          version = 1L,
          createdAtMillis = now,
          updatedAtMillis = now,
          deleted = false,
          syncState = if (space.isLocalOnly) SyncState.LOCAL_ONLY else SyncState.PENDING_UPLOAD,
        )
      dao.upsertMessage(GroupChatMessageEntity.fromDomain(msg))
      if (attachment != null) {
        dao.upsertAttachment(LocalAttachmentEntity.fromDomain(attachment.copy(ownerRecordId = msg.id)))
      }
      dao.upsertSpace(CommunitySpaceEntity.fromDomain(space.copy(updatedAtMillis = now)))
      logActivity(
        spaceId = space.id,
        spaceName = space.name,
        spaceKind = space.kind,
        title = space.name,
        subtitle = "${msg.senderName}: ${msg.text.ifBlank { attachment?.fileName.orEmpty() }}".take(90),
        isLocalOnly = space.isLocalOnly,
      )
      msg
    }

  suspend fun editChatMessage(messageId: String, actorId: String, newText: String): Result<GroupChatMessage> =
    runCatching {
      val existing = dao.getMessageByIdOnce(messageId)?.toDomain() ?: error("MESSAGE_NOT_FOUND")
      require(SpacePermissions.canEditMessage(existing.senderId, actorId)) { "PERMISSION_DENIED" }
      val space = dao.getSpaceByIdOnce(existing.spaceId)?.toDomain() ?: error("SPACE_NOT_FOUND")
      val clean = newText.trim()
      require(clean.isNotEmpty()) { "EMPTY_MESSAGE" }
      val updated =
        existing.copy(
          text = clean,
          isEdited = true,
          version = existing.version + 1L,
          updatedAtMillis = System.currentTimeMillis(),
          syncState = if (space.isLocalOnly) SyncState.LOCAL_ONLY else SyncState.PENDING_UPDATE,
        )
      dao.upsertMessage(GroupChatMessageEntity.fromDomain(updated))
      updated
    }

  suspend fun deleteChatMessage(messageId: String, actorId: String): Result<Unit> =
    runCatching {
      val existing = dao.getMessageByIdOnce(messageId)?.toDomain() ?: return@runCatching
      val space = dao.getSpaceByIdOnce(existing.spaceId)?.toDomain() ?: error("SPACE_NOT_FOUND")
      val role = resolveActorRole(space.id, actorId, space)
      require(SpacePermissions.canDeleteMessage(role, existing.senderId, actorId)) { "PERMISSION_DENIED" }
      val updated =
        existing.copy(
          deleted = true,
          version = existing.version + 1L,
          updatedAtMillis = System.currentTimeMillis(),
          syncState = if (space.isLocalOnly) SyncState.LOCAL_ONLY else SyncState.PENDING_UPDATE,
        )
      dao.upsertMessage(GroupChatMessageEntity.fromDomain(updated))
      mediaStorage?.deleteLocalFile(existing.attachmentLocalPath)
      dao.deleteAttachmentsForRecord(existing.id)
    }

  suspend fun togglePinMessage(messageId: String, actorId: String): Result<Boolean> =
    runCatching {
      val existing = dao.getMessageByIdOnce(messageId)?.toDomain() ?: error("MESSAGE_NOT_FOUND")
      val space = dao.getSpaceByIdOnce(existing.spaceId)?.toDomain() ?: error("SPACE_NOT_FOUND")
      val role = resolveActorRole(space.id, actorId, space)
      require(SpacePermissions.canPinContent(role)) { "PERMISSION_DENIED" }
      val next = !existing.isPinned
      dao.upsertMessage(
        GroupChatMessageEntity.fromDomain(
          existing.copy(
            isPinned = next,
            version = existing.version + 1L,
            updatedAtMillis = System.currentTimeMillis(),
            syncState = if (space.isLocalOnly) SyncState.LOCAL_ONLY else SyncState.PENDING_UPDATE,
          )
        )
      )
      next
    }

  // --- Member & Role Management ---
  suspend fun addOrUpdateMember(
    spaceId: String,
    actorId: String,
    memberUserId: String,
    displayName: String,
    role: MemberRole,
  ): Result<SpaceMember> =
    runCatching {
      val space = dao.getSpaceByIdOnce(spaceId)?.toDomain() ?: error("SPACE_NOT_FOUND")
      val actorRole = resolveActorRole(spaceId, actorId, space)
      require(SpacePermissions.canManageMembers(actorRole)) { "PERMISSION_DENIED" }
      val now = System.currentTimeMillis()
      val existingMember = dao.getMemberOnce(spaceId, memberUserId)?.toDomain()
      val member =
        SpaceMember(
          id = SpaceMember.buildId(spaceId, memberUserId),
          spaceId = spaceId,
          userId = memberUserId.trim(),
          displayName = displayName.trim().ifBlank { memberUserId },
          role = role,
          joinedAtMillis = existingMember?.joinedAtMillis ?: now,
          updatedAtMillis = now,
          deleted = false,
          syncState = if (space.isLocalOnly) SyncState.LOCAL_ONLY else SyncState.PENDING_UPLOAD,
        )
      dao.upsertMember(SpaceMemberEntity.fromDomain(member))
      if (existingMember == null) {
        dao.upsertSpace(
          CommunitySpaceEntity.fromDomain(
            space.copy(memberCount = space.memberCount + 1, updatedAtMillis = now)
          )
        )
      }
      member
    }

  suspend fun removeMember(spaceId: String, actorId: String, targetUserId: String): Result<Unit> =
    runCatching {
      val space = dao.getSpaceByIdOnce(spaceId)?.toDomain() ?: error("SPACE_NOT_FOUND")
      val actorRole = resolveActorRole(spaceId, actorId, space)
      require(SpacePermissions.canManageMembers(actorRole)) { "PERMISSION_DENIED" }
      val existing = dao.getMemberOnce(spaceId, targetUserId)?.toDomain() ?: return@runCatching
      require(existing.role != MemberRole.OWNER) { "CANNOT_REMOVE_OWNER" }
      val now = System.currentTimeMillis()
      dao.upsertMember(
        SpaceMemberEntity.fromDomain(
          existing.copy(
            deleted = true,
            updatedAtMillis = now,
            syncState = if (space.isLocalOnly) SyncState.LOCAL_ONLY else SyncState.PENDING_UPDATE,
          )
        )
      )
      dao.upsertSpace(
        CommunitySpaceEntity.fromDomain(
          space.copy(memberCount = (space.memberCount - 1).coerceAtLeast(1), updatedAtMillis = now)
        )
      )
    }

  // --- Nearby P2P Message / File Ingestion (with UUID dedup & auto local-space creation) ---
  suspend fun ingestNearbyPacket(
    packet: NearbyPacket,
    savedAttachment: LocalAttachment? = null,
  ): GroupChatMessage? {
    // Deduplicate by packetId
    if (dao.getMessageByIdOnce(packet.packetId) != null) return null

    val space =
      dao.getSpaceByIdOnce(packet.targetSpaceId)?.toDomain()
        ?: run {
          val created =
            CommunitySpace(
              id = packet.targetSpaceId,
              name = packet.targetSpaceName.ifBlank { "Nearby Group" },
              description = "Synced via Local Nearby P2P",
              kind = packet.targetSpaceKind,
              visibility = SpaceVisibility.PRIVATE,
              categoryId = "general",
              isLocalOnly = true,
              isSubscribedOrJoined = true,
              memberCount = 2,
              ownerId = packet.senderId,
              ownerName = packet.senderName,
              currentUserRole = MemberRole.MEMBER,
              createdAtMillis = packet.timestampMillis,
              updatedAtMillis = packet.timestampMillis,
              syncState = SyncState.LOCAL_ONLY,
            )
          dao.upsertSpace(CommunitySpaceEntity.fromDomain(created))
          created
        }

    val msg =
      GroupChatMessage(
        id = packet.packetId,
        spaceId = space.id,
        senderId = packet.senderId,
        senderName = packet.senderName,
        text = packet.text,
        messageType = packet.payloadType,
        attachmentId = savedAttachment?.id,
        attachmentName = savedAttachment?.fileName ?: packet.fileName,
        attachmentMime = savedAttachment?.mimeType ?: packet.mimeType,
        attachmentSizeBytes = savedAttachment?.sizeBytes ?: 0L,
        attachmentLocalPath = savedAttachment?.localPath,
        replyToMessageId = packet.replyToMessageId,
        replyPreviewText = packet.replyPreviewText,
        viaNearby = true,
        version = 1L,
        createdAtMillis = packet.timestampMillis,
        updatedAtMillis = packet.timestampMillis,
        syncState = if (space.isLocalOnly) SyncState.LOCAL_ONLY else SyncState.PENDING_UPLOAD,
      )
    dao.upsertMessage(GroupChatMessageEntity.fromDomain(msg))
    if (savedAttachment != null) {
      dao.upsertAttachment(LocalAttachmentEntity.fromDomain(savedAttachment.copy(ownerRecordId = msg.id)))
    }
    logActivity(
      spaceId = space.id,
      spaceName = space.name,
      spaceKind = space.kind,
      title = "${space.name} (Nearby)",
      subtitle = "${msg.senderName}: ${msg.text.ifBlank { savedAttachment?.fileName.orEmpty() }}".take(90),
      isLocalOnly = space.isLocalOnly,
    )
    return msg
  }

  private suspend fun resolveActorRole(
    spaceId: String,
    actorId: String,
    space: CommunitySpace,
  ): MemberRole {
    if (space.ownerId == actorId) return MemberRole.OWNER
    return dao.getMemberOnce(spaceId, actorId)?.toDomain()?.role ?: space.currentUserRole
  }

  suspend fun logActivity(
    spaceId: String,
    spaceName: String,
    spaceKind: SpaceKind,
    title: String,
    subtitle: String,
    isLocalOnly: Boolean,
  ) {
    dao.insertActivityLog(
      ActivityLogEntity.fromDomain(
        ActivityLogItem(
          id = UUID.randomUUID().toString(),
          spaceId = spaceId,
          spaceName = spaceName,
          spaceKind = spaceKind,
          title = title,
          subtitle = subtitle,
          timestampMillis = System.currentTimeMillis(),
          isLocalOnly = isLocalOnly,
        )
      )
    )
  }
}
