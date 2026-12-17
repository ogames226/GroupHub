package com.example.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.example.model.ActivityLogItem
import com.example.model.ChannelPost
import com.example.model.CommunitySpace
import com.example.model.GroupChatMessage
import com.example.model.LocalAttachment
import com.example.model.MemberRole
import com.example.model.MessageType
import com.example.model.PostMediaType
import com.example.model.SpaceKind
import com.example.model.SpaceMember
import com.example.model.SpaceVisibility
import com.example.model.SyncState
import com.example.security.LocalCryptoManager

@Entity(
  tableName = "local_spaces",
  indices = [
    Index("kindId"),
    Index("isLocalOnly"),
    Index("syncState"),
    Index("updatedAtMillis"),
  ],
)
data class CommunitySpaceEntity(
  @PrimaryKey val id: String,
  val name: String,
  val description: String,
  val kindId: String,
  val visibilityId: String,
  val categoryId: String,
  val avatarPath: String?,
  val coverPath: String?,
  val isLocalOnly: Boolean,
  val isSubscribedOrJoined: Boolean,
  val isFavorite: Boolean,
  val isMuted: Boolean,
  val isPinned: Boolean,
  val inviteCodeEnc: String,
  val memberCount: Int,
  val ownerId: String,
  val ownerName: String,
  val currentUserRoleId: String,
  val version: Long,
  val createdAtMillis: Long,
  val updatedAtMillis: Long,
  val deleted: Boolean,
  val syncState: String,
  val secretNoteEnc: String,
) {
  fun toDomain(): CommunitySpace =
    CommunitySpace(
      id = id,
      name = name,
      description = description,
      kind = SpaceKind.fromId(kindId),
      visibility = SpaceVisibility.fromId(visibilityId),
      categoryId = categoryId,
      avatarPath = avatarPath,
      coverPath = coverPath,
      isLocalOnly = isLocalOnly,
      isSubscribedOrJoined = isSubscribedOrJoined,
      isFavorite = isFavorite,
      isMuted = isMuted,
      isPinned = isPinned,
      inviteCode = LocalCryptoManager.decryptFromLocalStorage(inviteCodeEnc),
      memberCount = memberCount,
      ownerId = ownerId,
      ownerName = ownerName,
      currentUserRole = MemberRole.fromId(currentUserRoleId),
      version = version,
      createdAtMillis = createdAtMillis,
      updatedAtMillis = updatedAtMillis,
      deleted = deleted,
      syncState = SyncState.fromId(syncState),
      encryptedSecretNote = LocalCryptoManager.decryptFromLocalStorage(secretNoteEnc),
    )

  companion object {
    fun fromDomain(space: CommunitySpace): CommunitySpaceEntity =
      CommunitySpaceEntity(
        id = space.id,
        name = space.name,
        description = space.description,
        kindId = space.kind.id,
        visibilityId = space.visibility.id,
        categoryId = space.categoryId,
        avatarPath = space.avatarPath,
        coverPath = space.coverPath,
        isLocalOnly = space.isLocalOnly,
        isSubscribedOrJoined = space.isSubscribedOrJoined,
        isFavorite = space.isFavorite,
        isMuted = space.isMuted,
        isPinned = space.isPinned,
        inviteCodeEnc = LocalCryptoManager.encryptForLocalStorage(space.inviteCode),
        memberCount = space.memberCount,
        ownerId = space.ownerId,
        ownerName = space.ownerName,
        currentUserRoleId = space.currentUserRole.id,
        version = space.version,
        createdAtMillis = space.createdAtMillis,
        updatedAtMillis = space.updatedAtMillis,
        deleted = space.deleted,
        syncState = space.syncState.id,
        secretNoteEnc = LocalCryptoManager.encryptForLocalStorage(space.encryptedSecretNote),
      )
  }
}

@Entity(
  tableName = "space_posts",
  indices = [
    Index("spaceId"),
    Index("isSavedOffline"),
    Index("syncState"),
    Index("createdAtMillis"),
  ],
)
data class ChannelPostEntity(
  @PrimaryKey val id: String,
  val spaceId: String,
  val authorId: String,
  val authorName: String,
  val title: String,
  val content: String,
  val mediaTypeId: String,
  val linkUrl: String,
  val attachmentId: String?,
  val attachmentName: String?,
  val attachmentMime: String?,
  val attachmentSizeBytes: Long,
  val attachmentLocalPath: String?,
  val attachmentRemoteUrl: String?,
  val isPinned: Boolean,
  val isSavedOffline: Boolean,
  val version: Long,
  val createdAtMillis: Long,
  val updatedAtMillis: Long,
  val deleted: Boolean,
  val syncState: String,
) {
  fun toDomain(): ChannelPost =
    ChannelPost(
      id = id,
      spaceId = spaceId,
      authorId = authorId,
      authorName = authorName,
      title = title,
      content = content,
      mediaType = PostMediaType.fromId(mediaTypeId),
      linkUrl = linkUrl,
      attachmentId = attachmentId,
      attachmentName = attachmentName,
      attachmentMime = attachmentMime,
      attachmentSizeBytes = attachmentSizeBytes,
      attachmentLocalPath = attachmentLocalPath,
      attachmentRemoteUrl = attachmentRemoteUrl,
      isPinned = isPinned,
      isSavedOffline = isSavedOffline,
      version = version,
      createdAtMillis = createdAtMillis,
      updatedAtMillis = updatedAtMillis,
      deleted = deleted,
      syncState = SyncState.fromId(syncState),
    )

  companion object {
    fun fromDomain(post: ChannelPost): ChannelPostEntity =
      ChannelPostEntity(
        id = post.id,
        spaceId = post.spaceId,
        authorId = post.authorId,
        authorName = post.authorName,
        title = post.title,
        content = post.content,
        mediaTypeId = post.mediaType.id,
        linkUrl = post.linkUrl,
        attachmentId = post.attachmentId,
        attachmentName = post.attachmentName,
        attachmentMime = post.attachmentMime,
        attachmentSizeBytes = post.attachmentSizeBytes,
        attachmentLocalPath = post.attachmentLocalPath,
        attachmentRemoteUrl = post.attachmentRemoteUrl,
        isPinned = post.isPinned,
        isSavedOffline = post.isSavedOffline,
        version = post.version,
        createdAtMillis = post.createdAtMillis,
        updatedAtMillis = post.updatedAtMillis,
        deleted = post.deleted,
        syncState = post.syncState.id,
      )
  }
}

@Entity(
  tableName = "space_messages",
  indices = [
    Index("spaceId"),
    Index("syncState"),
    Index("createdAtMillis"),
  ],
)
data class GroupChatMessageEntity(
  @PrimaryKey val id: String,
  val spaceId: String,
  val senderId: String,
  val senderName: String,
  val text: String,
  val messageTypeId: String,
  val attachmentId: String?,
  val attachmentName: String?,
  val attachmentMime: String?,
  val attachmentSizeBytes: Long,
  val attachmentLocalPath: String?,
  val attachmentRemoteUrl: String?,
  val replyToMessageId: String?,
  val replyPreviewText: String?,
  val isPinned: Boolean,
  val isEdited: Boolean,
  val viaNearby: Boolean,
  val version: Long,
  val createdAtMillis: Long,
  val updatedAtMillis: Long,
  val deleted: Boolean,
  val syncState: String,
) {
  fun toDomain(): GroupChatMessage =
    GroupChatMessage(
      id = id,
      spaceId = spaceId,
      senderId = senderId,
      senderName = senderName,
      text = text,
      messageType = MessageType.fromId(messageTypeId),
      attachmentId = attachmentId,
      attachmentName = attachmentName,
      attachmentMime = attachmentMime,
      attachmentSizeBytes = attachmentSizeBytes,
      attachmentLocalPath = attachmentLocalPath,
      attachmentRemoteUrl = attachmentRemoteUrl,
      replyToMessageId = replyToMessageId,
      replyPreviewText = replyPreviewText,
      isPinned = isPinned,
      isEdited = isEdited,
      viaNearby = viaNearby,
      version = version,
      createdAtMillis = createdAtMillis,
      updatedAtMillis = updatedAtMillis,
      deleted = deleted,
      syncState = SyncState.fromId(syncState),
    )

  companion object {
    fun fromDomain(msg: GroupChatMessage): GroupChatMessageEntity =
      GroupChatMessageEntity(
        id = msg.id,
        spaceId = msg.spaceId,
        senderId = msg.senderId,
        senderName = msg.senderName,
        text = msg.text,
        messageTypeId = msg.messageType.id,
        attachmentId = msg.attachmentId,
        attachmentName = msg.attachmentName,
        attachmentMime = msg.attachmentMime,
        attachmentSizeBytes = msg.attachmentSizeBytes,
        attachmentLocalPath = msg.attachmentLocalPath,
        attachmentRemoteUrl = msg.attachmentRemoteUrl,
        replyToMessageId = msg.replyToMessageId,
        replyPreviewText = msg.replyPreviewText,
        isPinned = msg.isPinned,
        isEdited = msg.isEdited,
        viaNearby = msg.viaNearby,
        version = msg.version,
        createdAtMillis = msg.createdAtMillis,
        updatedAtMillis = msg.updatedAtMillis,
        deleted = msg.deleted,
        syncState = msg.syncState.id,
      )
  }
}

@Entity(
  tableName = "space_members",
  indices = [Index("spaceId"), Index("syncState")],
)
data class SpaceMemberEntity(
  @PrimaryKey val id: String,
  val spaceId: String,
  val userId: String,
  val displayName: String,
  val roleId: String,
  val isMuted: Boolean,
  val joinedAtMillis: Long,
  val updatedAtMillis: Long,
  val deleted: Boolean,
  val syncState: String,
) {
  fun toDomain(): SpaceMember =
    SpaceMember(
      id = id,
      spaceId = spaceId,
      userId = userId,
      displayName = displayName,
      role = MemberRole.fromId(roleId),
      isMuted = isMuted,
      joinedAtMillis = joinedAtMillis,
      updatedAtMillis = updatedAtMillis,
      deleted = deleted,
      syncState = SyncState.fromId(syncState),
    )

  companion object {
    fun fromDomain(member: SpaceMember): SpaceMemberEntity =
      SpaceMemberEntity(
        id = member.id,
        spaceId = member.spaceId,
        userId = member.userId,
        displayName = member.displayName,
        roleId = member.role.id,
        isMuted = member.isMuted,
        joinedAtMillis = member.joinedAtMillis,
        updatedAtMillis = member.updatedAtMillis,
        deleted = member.deleted,
        syncState = member.syncState.id,
      )
  }
}

@Entity(
  tableName = "local_attachments",
  indices = [Index("spaceId"), Index("ownerRecordId")],
)
data class LocalAttachmentEntity(
  @PrimaryKey val id: String,
  val spaceId: String,
  val ownerRecordId: String,
  val fileName: String,
  val mimeType: String,
  val sizeBytes: Long,
  val localPath: String,
  val remoteUrl: String?,
  val thumbnailPath: String?,
  val isDownloaded: Boolean,
  val createdAtMillis: Long,
) {
  fun toDomain(): LocalAttachment =
    LocalAttachment(
      id = id,
      spaceId = spaceId,
      ownerRecordId = ownerRecordId,
      fileName = fileName,
      mimeType = mimeType,
      sizeBytes = sizeBytes,
      localPath = localPath,
      remoteUrl = remoteUrl,
      thumbnailPath = thumbnailPath,
      isDownloaded = isDownloaded,
      createdAtMillis = createdAtMillis,
    )

  companion object {
    fun fromDomain(att: LocalAttachment): LocalAttachmentEntity =
      LocalAttachmentEntity(
        id = att.id,
        spaceId = att.spaceId,
        ownerRecordId = att.ownerRecordId,
        fileName = att.fileName,
        mimeType = att.mimeType,
        sizeBytes = att.sizeBytes,
        localPath = att.localPath,
        remoteUrl = att.remoteUrl,
        thumbnailPath = att.thumbnailPath,
        isDownloaded = att.isDownloaded,
        createdAtMillis = att.createdAtMillis,
      )
  }
}

@Entity(
  tableName = "activity_logs",
  indices = [Index("timestampMillis"), Index("spaceId")],
)
data class ActivityLogEntity(
  @PrimaryKey val id: String,
  val spaceId: String,
  val spaceName: String,
  val spaceKindId: String,
  val title: String,
  val subtitle: String,
  val timestampMillis: Long,
  val isLocalOnly: Boolean,
) {
  fun toDomain(): ActivityLogItem =
    ActivityLogItem(
      id = id,
      spaceId = spaceId,
      spaceName = spaceName,
      spaceKind = SpaceKind.fromId(spaceKindId),
      title = title,
      subtitle = subtitle,
      timestampMillis = timestampMillis,
      isLocalOnly = isLocalOnly,
    )

  companion object {
    fun fromDomain(item: ActivityLogItem): ActivityLogEntity =
      ActivityLogEntity(
        id = item.id,
        spaceId = item.spaceId,
        spaceName = item.spaceName,
        spaceKindId = item.spaceKind.id,
        title = item.title,
        subtitle = item.subtitle,
        timestampMillis = item.timestampMillis,
        isLocalOnly = item.isLocalOnly,
      )
  }
}
