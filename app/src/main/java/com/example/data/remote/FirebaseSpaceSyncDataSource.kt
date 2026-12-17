package com.example.data.remote

import com.example.model.ChannelPost
import com.example.model.CommunitySpace
import com.example.model.GroupChatMessage
import com.example.model.MemberRole
import com.example.model.MessageType
import com.example.model.PostMediaType
import com.example.model.SpaceKind
import com.example.model.SpaceMember
import com.example.model.SpaceVisibility
import com.example.model.SyncState
import com.google.android.gms.tasks.Task
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.SetOptions
import com.google.firebase.firestore.firestore
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import kotlinx.coroutines.suspendCancellableCoroutine

class FirebaseSpaceSyncDataSource {
  private val auth by lazy { Firebase.auth }
  private val db by lazy { Firebase.firestore }

  private val spacesCol by lazy { db.collection("community_spaces") }
  private val postsCol by lazy { db.collection("space_posts") }
  private val messagesCol by lazy { db.collection("space_messages") }
  private val membersCol by lazy { db.collection("space_members") }

  suspend fun ensureUid(): String {
    val existing = auth.currentUser
    if (existing != null) return existing.uid
    val res = auth.signInAnonymously().awaitTask()
    return res.user?.uid ?: error("Auth unavailable")
  }

  suspend fun pushSpace(space: CommunitySpace, uid: String): Result<Unit> =
    runCatching {
      val payload =
        hashMapOf<String, Any>(
          "id" to space.id,
          "name" to space.name,
          "description" to space.description,
          "kind" to space.kind.id,
          "visibility" to space.visibility.id,
          "categoryId" to space.categoryId,
          "inviteCode" to space.inviteCode,
          "memberCount" to space.memberCount,
          "ownerId" to space.ownerId.ifBlank { uid },
          "ownerName" to space.ownerName,
          "memberUids" to listOf(space.ownerId.ifBlank { uid }, uid).distinct(),
          "version" to space.version,
          "createdAtMillis" to space.createdAtMillis,
          "updatedAtMillis" to space.updatedAtMillis,
          "deleted" to space.deleted,
        )
      spacesCol.document(space.id).set(payload, SetOptions.merge()).awaitTask()
    }

  suspend fun pushPost(post: ChannelPost, uid: String): Result<Unit> =
    runCatching {
      val payload =
        hashMapOf<String, Any>(
          "id" to post.id,
          "spaceId" to post.spaceId,
          "authorId" to post.authorId.ifBlank { uid },
          "authorName" to post.authorName,
          "title" to post.title,
          "content" to post.content,
          "mediaType" to post.mediaType.id,
          "linkUrl" to post.linkUrl,
          "attachmentName" to (post.attachmentName ?: ""),
          "attachmentMime" to (post.attachmentMime ?: ""),
          "attachmentSizeBytes" to post.attachmentSizeBytes,
          "isPinned" to post.isPinned,
          "version" to post.version,
          "createdAtMillis" to post.createdAtMillis,
          "updatedAtMillis" to post.updatedAtMillis,
          "deleted" to post.deleted,
        )
      postsCol.document(post.id).set(payload, SetOptions.merge()).awaitTask()
    }

  suspend fun pushMessage(message: GroupChatMessage, uid: String): Result<Unit> =
    runCatching {
      val payload =
        hashMapOf<String, Any>(
          "id" to message.id,
          "spaceId" to message.spaceId,
          "senderId" to message.senderId.ifBlank { uid },
          "senderName" to message.senderName,
          "text" to message.text,
          "messageType" to message.messageType.id,
          "attachmentName" to (message.attachmentName ?: ""),
          "attachmentMime" to (message.attachmentMime ?: ""),
          "attachmentSizeBytes" to message.attachmentSizeBytes,
          "replyToMessageId" to (message.replyToMessageId ?: ""),
          "replyPreviewText" to (message.replyPreviewText ?: ""),
          "isPinned" to message.isPinned,
          "isEdited" to message.isEdited,
          "viaNearby" to message.viaNearby,
          "version" to message.version,
          "createdAtMillis" to message.createdAtMillis,
          "updatedAtMillis" to message.updatedAtMillis,
          "deleted" to message.deleted,
        )
      messagesCol.document(message.id).set(payload, SetOptions.merge()).awaitTask()
    }

  suspend fun pushMember(member: SpaceMember): Result<Unit> =
    runCatching {
      val payload =
        hashMapOf<String, Any>(
          "id" to member.id,
          "spaceId" to member.spaceId,
          "userId" to member.userId,
          "displayName" to member.displayName,
          "role" to member.role.id,
          "isMuted" to member.isMuted,
          "joinedAtMillis" to member.joinedAtMillis,
          "updatedAtMillis" to member.updatedAtMillis,
          "deleted" to member.deleted,
        )
      membersCol.document(member.id).set(payload, SetOptions.merge()).awaitTask()
      if (!member.deleted) {
        runCatching {
          spacesCol.document(member.spaceId)
            .update("memberUids", FieldValue.arrayUnion(member.userId))
            .awaitTask()
        }
      }
    }

  suspend fun pullAccessibleSpaces(uid: String): Result<List<CommunitySpace>> =
    runCatching {
      val publicSnap =
        spacesCol
          .whereEqualTo("visibility", SpaceVisibility.PUBLIC.id)
          .whereEqualTo("deleted", false)
          .orderBy("updatedAtMillis", Query.Direction.DESCENDING)
          .limit(60)
          .get()
          .awaitTask()
      val memberSnap =
        spacesCol
          .whereArrayContains("memberUids", uid)
          .whereEqualTo("deleted", false)
          .limit(60)
          .get()
          .awaitTask()
      val combined = (publicSnap.documents + memberSnap.documents).distinctBy { it.id }
      combined.mapNotNull { docToSpace(it, uid) }
    }

  suspend fun joinSpaceByInviteCode(inviteCode: String, uid: String, displayName: String): Result<CommunitySpace> =
    runCatching {
      val cleanCode = inviteCode.trim().uppercase()
      require(cleanCode.isNotEmpty()) { "INVITE_CODE_EMPTY" }
      val snap =
        spacesCol
          .whereEqualTo("inviteCode", cleanCode)
          .whereEqualTo("deleted", false)
          .limit(1)
          .get()
          .awaitTask()
      val doc = snap.documents.firstOrNull() ?: error("INVITE_CODE_NOT_FOUND")
      val space = docToSpace(doc, uid) ?: error("INVITE_CODE_NOT_FOUND")
      spacesCol.document(space.id)
        .update("memberUids", FieldValue.arrayUnion(uid))
        .awaitTask()
      val member =
        SpaceMember(
          id = SpaceMember.buildId(space.id, uid),
          spaceId = space.id,
          userId = uid,
          displayName = displayName.ifBlank { "Member" },
          role = if (space.ownerId == uid) MemberRole.OWNER else MemberRole.MEMBER,
          syncState = SyncState.SYNCED,
        )
      pushMember(member)
      space.copy(isSubscribedOrJoined = true, syncState = SyncState.SYNCED)
    }

  suspend fun pullPostsForSpace(spaceId: String, limit: Long = 50L): Result<List<ChannelPost>> =
    runCatching {
      val snap =
        postsCol
          .whereEqualTo("spaceId", spaceId)
          .orderBy("updatedAtMillis", Query.Direction.DESCENDING)
          .limit(limit)
          .get()
          .awaitTask()
      snap.documents.mapNotNull { docToPost(it) }
    }

  suspend fun pullMessagesForSpace(spaceId: String, limit: Long = 60L): Result<List<GroupChatMessage>> =
    runCatching {
      val snap =
        messagesCol
          .whereEqualTo("spaceId", spaceId)
          .orderBy("updatedAtMillis", Query.Direction.DESCENDING)
          .limit(limit)
          .get()
          .awaitTask()
      snap.documents.mapNotNull { docToMessage(it) }
    }

  suspend fun pullMembersForSpace(spaceId: String): Result<List<SpaceMember>> =
    runCatching {
      val snap =
        membersCol
          .whereEqualTo("spaceId", spaceId)
          .limit(100)
          .get()
          .awaitTask()
      snap.documents.mapNotNull { docToMember(it) }
    }

  private fun docToSpace(doc: DocumentSnapshot, currentUid: String): CommunitySpace? {
    val name = doc.getString("name")?.trim().orEmpty()
    if (name.isEmpty()) return null
    val ownerId = doc.getString("ownerId").orEmpty()
    val members = (doc.get("memberUids") as? List<*>)?.mapNotNull { it as? String }.orEmpty()
    return CommunitySpace(
      id = doc.id,
      name = name,
      description = doc.getString("description").orEmpty(),
      kind = SpaceKind.fromId(doc.getString("kind")),
      visibility = SpaceVisibility.fromId(doc.getString("visibility")),
      categoryId = doc.getString("categoryId").orEmpty().ifBlank { "general" },
      isLocalOnly = false,
      isSubscribedOrJoined = currentUid in members || ownerId == currentUid,
      inviteCode = doc.getString("inviteCode").orEmpty(),
      memberCount = (doc.getLong("memberCount") ?: 1L).toInt(),
      ownerId = ownerId,
      ownerName = doc.getString("ownerName").orEmpty(),
      currentUserRole = if (ownerId == currentUid) MemberRole.OWNER else MemberRole.MEMBER,
      version = doc.getLong("version") ?: 1L,
      createdAtMillis = doc.getLong("createdAtMillis") ?: 0L,
      updatedAtMillis = doc.getLong("updatedAtMillis") ?: 0L,
      deleted = doc.getBoolean("deleted") ?: false,
      syncState = SyncState.SYNCED,
    )
  }

  private fun docToPost(doc: DocumentSnapshot): ChannelPost? {
    val spaceId = doc.getString("spaceId").orEmpty()
    if (spaceId.isEmpty()) return null
    return ChannelPost(
      id = doc.id,
      spaceId = spaceId,
      authorId = doc.getString("authorId").orEmpty(),
      authorName = doc.getString("authorName").orEmpty(),
      title = doc.getString("title").orEmpty(),
      content = doc.getString("content").orEmpty(),
      mediaType = PostMediaType.fromId(doc.getString("mediaType")),
      linkUrl = doc.getString("linkUrl").orEmpty(),
      attachmentName = doc.getString("attachmentName")?.takeIf { it.isNotBlank() },
      attachmentMime = doc.getString("attachmentMime")?.takeIf { it.isNotBlank() },
      attachmentSizeBytes = doc.getLong("attachmentSizeBytes") ?: 0L,
      isPinned = doc.getBoolean("isPinned") ?: false,
      version = doc.getLong("version") ?: 1L,
      createdAtMillis = doc.getLong("createdAtMillis") ?: 0L,
      updatedAtMillis = doc.getLong("updatedAtMillis") ?: 0L,
      deleted = doc.getBoolean("deleted") ?: false,
      syncState = SyncState.SYNCED,
    )
  }

  private fun docToMessage(doc: DocumentSnapshot): GroupChatMessage? {
    val spaceId = doc.getString("spaceId").orEmpty()
    if (spaceId.isEmpty()) return null
    return GroupChatMessage(
      id = doc.id,
      spaceId = spaceId,
      senderId = doc.getString("senderId").orEmpty(),
      senderName = doc.getString("senderName").orEmpty(),
      text = doc.getString("text").orEmpty(),
      messageType = MessageType.fromId(doc.getString("messageType")),
      attachmentName = doc.getString("attachmentName")?.takeIf { it.isNotBlank() },
      attachmentMime = doc.getString("attachmentMime")?.takeIf { it.isNotBlank() },
      attachmentSizeBytes = doc.getLong("attachmentSizeBytes") ?: 0L,
      replyToMessageId = doc.getString("replyToMessageId")?.takeIf { it.isNotBlank() },
      replyPreviewText = doc.getString("replyPreviewText")?.takeIf { it.isNotBlank() },
      isPinned = doc.getBoolean("isPinned") ?: false,
      isEdited = doc.getBoolean("isEdited") ?: false,
      viaNearby = doc.getBoolean("viaNearby") ?: false,
      version = doc.getLong("version") ?: 1L,
      createdAtMillis = doc.getLong("createdAtMillis") ?: 0L,
      updatedAtMillis = doc.getLong("updatedAtMillis") ?: 0L,
      deleted = doc.getBoolean("deleted") ?: false,
      syncState = SyncState.SYNCED,
    )
  }

  private fun docToMember(doc: DocumentSnapshot): SpaceMember? {
    val spaceId = doc.getString("spaceId").orEmpty()
    val userId = doc.getString("userId").orEmpty()
    if (spaceId.isEmpty() || userId.isEmpty()) return null
    return SpaceMember(
      id = doc.id,
      spaceId = spaceId,
      userId = userId,
      displayName = doc.getString("displayName").orEmpty(),
      role = MemberRole.fromId(doc.getString("role")),
      isMuted = doc.getBoolean("isMuted") ?: false,
      joinedAtMillis = doc.getLong("joinedAtMillis") ?: 0L,
      updatedAtMillis = doc.getLong("updatedAtMillis") ?: 0L,
      deleted = doc.getBoolean("deleted") ?: false,
      syncState = SyncState.SYNCED,
    )
  }
}

private suspend fun <T> Task<T>.awaitTask(): T =
  suspendCancellableCoroutine { cont ->
    addOnSuccessListener { result -> cont.resume(result) }
    addOnFailureListener { err -> cont.resumeWithException(err) }
  }
