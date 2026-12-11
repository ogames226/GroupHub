package com.example.data.remote

import android.content.Context
import android.net.Uri
import android.util.Log
import com.example.model.AnnouncementItem
import com.example.model.AuthState
import com.example.model.CategoryItem
import com.example.model.GroupItem
import com.example.model.GroupPlatform
import com.example.model.GroupReport
import com.example.model.GroupReview
import com.example.model.GroupStatus
import com.example.model.ReportReason
import com.example.model.SortOption
import com.example.util.MediaAndQrUtils
import com.google.android.gms.tasks.Task
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.FirebaseFirestoreSettings
import com.google.firebase.firestore.MetadataChanges
import com.google.firebase.firestore.PersistentCacheSettings
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.firestore
import com.google.firebase.storage.storage
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withTimeout

data class PagedGroupsSnapshot(
  val groups: List<GroupItem>,
  val isFromCache: Boolean,
  val hasMore: Boolean,
)

class DuplicateInviteException : Exception("Duplicate invite URL")
class DuplicateReportException : Exception("Already reported")
class NotAdminException : Exception("Not an authorized admin")

class FirebaseGroupRepository {
  private val auth: FirebaseAuth by lazy { Firebase.auth }
  private val db: FirebaseFirestore by lazy {
    Firebase.firestore.apply {
      try {
        firestoreSettings =
          FirebaseFirestoreSettings.Builder()
            .setLocalCacheSettings(
              PersistentCacheSettings.newBuilder().build()
            )
            .build()
      } catch (_: Throwable) {
        // Firestore settings already initialized or unsupported on current environment
      }
    }
  }

  private val groupsCol by lazy { db.collection("groups") }
  private val categoriesCol by lazy { db.collection("categories") }
  private val reportsCol by lazy { db.collection("reports") }
  private val announcementsCol by lazy { db.collection("announcements") }
  private val adminsCol by lazy { db.collection("admins") }
  private val reviewsCol by lazy { db.collection("group_reviews") }

  suspend fun ensureSignedInAnonymously(): Result<String> =
    try {
      val current = auth.currentUser
      if (current != null) {
        Result.success(current.uid)
      } else {
        val result = auth.signInAnonymously().awaitResult()
        val uid = result.user?.uid ?: throw IllegalStateException("Auth returned null user")
        Result.success(uid)
      }
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      Log.e("FirebaseAuth", "Anonymous sign-in failed", e)
      Result.failure(e)
    }

  fun observeAuthState(): Flow<AuthState> = callbackFlow {
    val listener =
      FirebaseAuth.AuthStateListener { firebaseAuth ->
        runCatching {
          val user = firebaseAuth.currentUser
          if (user == null) {
            trySend(AuthState(uid = null, isAnonymous = true, isAdmin = false, isAuthLoading = false))
          } else if (user.isAnonymous) {
            trySend(
              AuthState(
                uid = user.uid,
                email = null,
                isAnonymous = true,
                isAdmin = false,
                isAuthLoading = false,
              )
            )
          } else {
            // Verify admins/{uid} document
            adminsCol.document(user.uid).get()
              .addOnSuccessListener { doc ->
                trySend(
                  AuthState(
                    uid = user.uid,
                    email = user.email,
                    isAnonymous = false,
                    isAdmin = doc.exists(),
                    isAuthLoading = false,
                  )
                )
              }
              .addOnFailureListener {
                trySend(
                  AuthState(
                    uid = user.uid,
                    email = user.email,
                    isAnonymous = false,
                    isAdmin = false,
                    isAuthLoading = false,
                  )
                )
              }
          }
        }.onFailure {
          trySend(AuthState(uid = null, isAnonymous = true, isAdmin = false, isAuthLoading = false))
        }
      }
    val registered = runCatching { auth.addAuthStateListener(listener) }.isSuccess
    if (!registered) {
      trySend(AuthState(uid = null, isAnonymous = true, isAdmin = false, isAuthLoading = false))
    }
    awaitClose {
      if (registered) {
        runCatching { auth.removeAuthStateListener(listener) }
      }
    }
  }

  suspend fun signInAdmin(email: String, password: String): Result<Unit> =
    try {
      val result = auth.signInWithEmailAndPassword(email.trim(), password).awaitResult()
      val uid = result.user?.uid ?: throw NotAdminException()
      val adminDoc = adminsCol.document(uid).get().awaitResult()
      if (!adminDoc.exists()) {
        auth.signOut()
        runCatching { auth.signInAnonymously().awaitResult() }
        Result.failure(NotAdminException())
      } else {
        Result.success(Unit)
      }
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      Result.failure(e)
    }

  suspend fun sendAdminPasswordReset(email: String): Result<Unit> =
    try {
      auth.sendPasswordResetEmail(email.trim()).awaitResult()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      Result.failure(e)
    }

  suspend fun signOutAdmin(): Result<Unit> =
    try {
      auth.signOut()
      auth.signInAnonymously().awaitResult()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      Result.failure(e)
    }

  fun observePublicGroups(sortOption: SortOption, limit: Int): Flow<PagedGroupsSnapshot> = callbackFlow {
    val sortField =
      when (sortOption) {
        SortOption.NEWEST -> "createdAt"
        SortOption.MOST_JOINED -> "joinCount"
        SortOption.MOST_MEMBERS -> "memberCount"
      }
    val query =
      groupsCol
        .whereEqualTo("status", "approved")
        .whereEqualTo("isVisible", true)
        .orderBy(sortField, Query.Direction.DESCENDING)
        .limit(limit.toLong())

    val reg =
      query.addSnapshotListener(MetadataChanges.INCLUDE) { snapshot, error ->
        if (error != null) {
          close(error)
          return@addSnapshotListener
        }
        if (snapshot != null) {
          val items = snapshot.documents.mapNotNull { it.toGroupItem() }
          trySend(
            PagedGroupsSnapshot(
              groups = items,
              isFromCache = snapshot.metadata.isFromCache,
              hasMore = items.size >= limit,
            )
          )
        }
      }
    awaitClose { reg.remove() }
  }

  fun observeFeaturedGroups(): Flow<List<GroupItem>> = callbackFlow {
    val reg =
      groupsCol
        .whereEqualTo("status", "approved")
        .whereEqualTo("isVisible", true)
        .whereEqualTo("isFeatured", true)
        .orderBy("createdAt", Query.Direction.DESCENDING)
        .limit(10)
        .addSnapshotListener { snapshot, error ->
          if (error != null) {
            close(error)
            return@addSnapshotListener
          }
          if (snapshot != null) {
            trySend(snapshot.documents.mapNotNull { it.toGroupItem() })
          }
        }
    awaitClose { reg.remove() }
  }

  fun observeTrendingGroups(): Flow<List<GroupItem>> = callbackFlow {
    val reg =
      groupsCol
        .whereEqualTo("status", "approved")
        .whereEqualTo("isVisible", true)
        .orderBy("joinCount", Query.Direction.DESCENDING)
        .limit(10)
        .addSnapshotListener { snapshot, error ->
          if (error != null) {
            close(error)
            return@addSnapshotListener
          }
          if (snapshot != null) {
            trySend(snapshot.documents.mapNotNull { it.toGroupItem() })
          }
        }
    awaitClose { reg.remove() }
  }

  fun observeGroupById(groupId: String): Flow<GroupItem?> = callbackFlow {
    val reg =
      groupsCol.document(groupId).addSnapshotListener { doc, error ->
        if (error != null) {
          close(error)
          return@addSnapshotListener
        }
        trySend(doc?.toGroupItem())
      }
    awaitClose { reg.remove() }
  }

  fun observePublicCategories(): Flow<List<CategoryItem>> = callbackFlow {
    val reg =
      categoriesCol
        .whereEqualTo("isVisible", true)
        .orderBy("order", Query.Direction.ASCENDING)
        .addSnapshotListener { snapshot, error ->
          if (error != null) {
            trySend(DEFAULT_ADMIN_CATEGORIES)
            return@addSnapshotListener
          }
          if (snapshot != null) {
            val remote = snapshot.documents.mapNotNull { it.toCategoryItem() }
            trySend(remote.ifEmpty { DEFAULT_ADMIN_CATEGORIES })
          }
        }
    awaitClose { reg.remove() }
  }

  fun observePublicAnnouncements(readIds: Set<String>): Flow<List<AnnouncementItem>> = callbackFlow {
    val reg =
      announcementsCol
        .whereEqualTo("isVisible", true)
        .orderBy("createdAt", Query.Direction.DESCENDING)
        .limit(30)
        .addSnapshotListener { snapshot, error ->
          if (error != null) {
            close(error)
            return@addSnapshotListener
          }
          if (snapshot != null) {
            trySend(snapshot.documents.mapNotNull { it.toAnnouncementItem(readIds) })
          }
        }
    awaitClose { reg.remove() }
  }

  suspend fun uploadGroupAvatar(context: Context, uri: Uri): Result<String> {
    val compressedResult = MediaAndQrUtils.compressImageFromUri(context, uri)
    val payload = compressedResult.getOrElse { return Result.failure(it) }
    val uid = runCatching { ensureSignedInAnonymously().getOrNull() }.getOrNull() ?: "anon"
    return try {
      val downloadUrl =
        withTimeout(8_000L) {
          val storage = Firebase.storage.apply {
            maxUploadRetryTimeMillis = 6_000L
          }
          val ref = storage.reference.child("group_avatars/$uid/${UUID.randomUUID()}.webp")
          ref.putBytes(payload.uploadBytes).awaitResult()
          ref.downloadUrl.awaitResult().toString()
        }
      Result.success(downloadUrl)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Throwable) {
      Log.w("FirebaseStorage", "Storage upload failed or timed out, using compressed inline fallback", e)
      Result.success(payload.inlineFallbackDataUri)
    }
  }

  suspend fun submitUserGroup(
    name: String,
    shortDescription: String,
    fullDescription: String,
    platform: GroupPlatform,
    categoryId: String,
    inviteUrl: String,
    imageUrl: String?,
    groupLanguage: String,
    country: String,
    tags: List<String>,
    memberCount: Int,
    customIconKey: String = "",
    aiSafetyScore: Int = 100,
    aiSummary: String = "",
  ): Result<String> =
    try {
      val uid = ensureSignedInAnonymously().getOrThrow()
      val normalizedUrl = normalizeInviteUrl(inviteUrl)
      val duplicateQuery =
        groupsCol
          .whereEqualTo("status", "approved")
          .whereEqualTo("isVisible", true)
          .whereEqualTo("inviteUrlNormalized", normalizedUrl.lowercase())
          .limit(1)
          .get()
          .awaitResult()
      if (!duplicateQuery.isEmpty) {
        Result.failure(DuplicateInviteException())
      } else {
        val docRef = groupsCol.document()
        val payload =
          hashMapOf<String, Any>(
            "name" to name.trim(),
            "shortDescription" to shortDescription.trim(),
            "fullDescription" to fullDescription.trim().ifEmpty { shortDescription.trim() },
            "platform" to platform.id,
            "categoryId" to categoryId,
            "inviteUrl" to normalizedUrl,
            "inviteUrlNormalized" to normalizedUrl.lowercase(),
            "imageUrl" to (imageUrl?.trim()?.takeIf { it.isNotEmpty() } ?: ""),
            "language" to groupLanguage,
            "country" to country,
            "tags" to tags,
            "memberCount" to memberCount.coerceAtLeast(0),
            "joinCount" to 0,
            "status" to "pending",
            "isVisible" to true,
            "isVerified" to false,
            "isFeatured" to false,
            "createdBy" to uid,
            "customIconKey" to customIconKey.trim(),
            "aiSafetyScore" to aiSafetyScore.coerceIn(0, 100),
            "aiSummary" to aiSummary.trim().take(240),
            "ratingSum" to 0,
            "ratingCount" to 0,
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp(),
          )
        docRef.set(payload).awaitResult()
        Result.success(docRef.id)
      }
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      Result.failure(e)
    }

  suspend fun incrementJoinCount(groupId: String): Result<Unit> =
    try {
      ensureSignedInAnonymously().getOrThrow()
      groupsCol.document(groupId).update("joinCount", FieldValue.increment(1L)).awaitResult()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      Result.failure(e)
    }

  fun observeGroupReviews(groupId: String): Flow<List<GroupReview>> = callbackFlow {
    val reg =
      reviewsCol
        .whereEqualTo("groupId", groupId)
        .limit(30)
        .addSnapshotListener { snapshot, error ->
          if (error != null) {
            trySend(emptyList())
            return@addSnapshotListener
          }
          if (snapshot != null) {
            val items = snapshot.documents.mapNotNull { it.toGroupReview() }
            trySend(items)
          }
        }
    awaitClose { reg.remove() }
  }

  suspend fun submitGroupReview(
    groupId: String,
    rating: Int,
    feedbackChips: List<String>,
    comment: String,
  ): Result<Unit> =
    try {
      val uid = ensureSignedInAnonymously().getOrThrow()
      val clampedRating = rating.coerceIn(1, 5)
      val reviewId = "${groupId}_${uid}"
      val reviewRef = reviewsCol.document(reviewId)
      val existingSnap = reviewRef.get().awaitResult()
      val previousRating = (existingSnap.get("rating") as? Number)?.toInt()

      val payload =
        hashMapOf<String, Any>(
          "groupId" to groupId,
          "reviewerUid" to uid,
          "rating" to clampedRating,
          "feedbackChips" to feedbackChips.take(6),
          "comment" to comment.trim().take(400),
          "createdAt" to FieldValue.serverTimestamp(),
        )
      reviewRef.set(payload).awaitResult()

      val groupRef = groupsCol.document(groupId)
      val groupSnap = groupRef.get().awaitResult()
      val oldSum = (groupSnap.get("ratingSum") as? Number)?.toInt() ?: 0
      val oldCount = (groupSnap.get("ratingCount") as? Number)?.toInt() ?: 0
      val newSum = if (previousRating != null) (oldSum - previousRating + clampedRating).coerceAtLeast(0) else oldSum + clampedRating
      val newCount = if (previousRating != null) oldCount.coerceAtLeast(1) else oldCount + 1
      groupRef.update(mapOf("ratingSum" to newSum, "ratingCount" to newCount)).awaitResult()

      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      Result.failure(e)
    }

  suspend fun submitReport(
    groupId: String,
    groupName: String,
    reason: ReportReason,
    note: String,
  ): Result<Unit> =
    try {
      val uid = ensureSignedInAnonymously().getOrThrow()
      val reportId = "${groupId}_${uid}"
      val payload =
        hashMapOf<String, Any>(
          "groupId" to groupId,
          "groupName" to groupName,
          "reporterUid" to uid,
          "reason" to reason.id,
          "note" to note.trim().take(500),
          "status" to "open",
          "createdAt" to FieldValue.serverTimestamp(),
        )
      reportsCol.document(reportId).set(payload).awaitResult()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: FirebaseFirestoreException) {
      if (e.code == FirebaseFirestoreException.Code.PERMISSION_DENIED ||
        e.code == FirebaseFirestoreException.Code.ALREADY_EXISTS
      ) {
        Result.failure(DuplicateReportException())
      } else {
        Result.failure(e)
      }
    } catch (e: Exception) {
      Result.failure(e)
    }

  // ---- ADMIN FLOWS ----

  fun observeAllGroupsAdmin(): Flow<List<GroupItem>> = callbackFlow {
    val reg =
      groupsCol.orderBy("createdAt", Query.Direction.DESCENDING).addSnapshotListener { snap, err ->
        if (err != null) {
          close(err)
          return@addSnapshotListener
        }
        if (snap != null) {
          trySend(snap.documents.mapNotNull { it.toGroupItem() })
        }
      }
    awaitClose { reg.remove() }
  }

  fun observeAllCategoriesAdmin(): Flow<List<CategoryItem>> = callbackFlow {
    val reg =
      categoriesCol.orderBy("order", Query.Direction.ASCENDING).addSnapshotListener { snap, err ->
        if (err != null) {
          close(err)
          return@addSnapshotListener
        }
        if (snap != null) {
          trySend(snap.documents.mapNotNull { it.toCategoryItem() })
        }
      }
    awaitClose { reg.remove() }
  }

  fun observeAllReportsAdmin(): Flow<List<GroupReport>> = callbackFlow {
    val reg =
      reportsCol.orderBy("createdAt", Query.Direction.DESCENDING).addSnapshotListener { snap, err ->
        if (err != null) {
          close(err)
          return@addSnapshotListener
        }
        if (snap != null) {
          trySend(snap.documents.mapNotNull { it.toGroupReport() })
        }
      }
    awaitClose { reg.remove() }
  }

  fun observeAllAnnouncementsAdmin(): Flow<List<AnnouncementItem>> = callbackFlow {
    val reg =
      announcementsCol.orderBy("createdAt", Query.Direction.DESCENDING).addSnapshotListener { snap, err ->
        if (err != null) {
          close(err)
          return@addSnapshotListener
        }
        if (snap != null) {
          trySend(snap.documents.mapNotNull { it.toAnnouncementItem(emptySet()) })
        }
      }
    awaitClose { reg.remove() }
  }

  suspend fun adminSaveGroup(
    existingId: String?,
    name: String,
    shortDescription: String,
    fullDescription: String,
    platform: GroupPlatform,
    categoryId: String,
    inviteUrl: String,
    imageUrl: String?,
    language: String,
    country: String,
    tags: List<String>,
    memberCount: Int,
    status: GroupStatus,
    isVisible: Boolean,
    isVerified: Boolean,
    isFeatured: Boolean,
  ): Result<Unit> =
    try {
      val uid = auth.currentUser?.uid ?: throw NotAdminException()
      val normalizedUrl = normalizeInviteUrl(inviteUrl)
      if (existingId == null) {
        val dup =
          groupsCol
            .whereEqualTo("inviteUrlNormalized", normalizedUrl.lowercase())
            .limit(1)
            .get()
            .awaitResult()
        if (!dup.isEmpty) return Result.failure(DuplicateInviteException())
      }

      val docRef = if (existingId != null) groupsCol.document(existingId) else groupsCol.document()
      val payload =
        mutableMapOf<String, Any>(
          "name" to name.trim(),
          "shortDescription" to shortDescription.trim(),
          "fullDescription" to fullDescription.trim().ifEmpty { shortDescription.trim() },
          "platform" to platform.id,
          "categoryId" to categoryId,
          "inviteUrl" to normalizedUrl,
          "inviteUrlNormalized" to normalizedUrl.lowercase(),
          "imageUrl" to (imageUrl?.trim() ?: ""),
          "language" to language,
          "country" to country,
          "tags" to tags,
          "memberCount" to memberCount.coerceAtLeast(0),
          "status" to status.id,
          "isVisible" to isVisible,
          "isVerified" to isVerified,
          "isFeatured" to isFeatured,
          "updatedAt" to FieldValue.serverTimestamp(),
        )
      if (existingId == null) {
        payload["joinCount"] = 0
        payload["createdBy"] = uid
        payload["createdAt"] = FieldValue.serverTimestamp()
        docRef.set(payload).awaitResult()
      } else {
        docRef.update(payload).awaitResult()
      }
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      Result.failure(e)
    }

  suspend fun adminDeleteGroup(groupId: String): Result<Unit> =
    try {
      groupsCol.document(groupId).delete().awaitResult()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      Result.failure(e)
    }

  suspend fun adminSetGroupStatus(groupId: String, status: GroupStatus, isVisible: Boolean): Result<Unit> =
    try {
      groupsCol
        .document(groupId)
        .update(
          mapOf(
            "status" to status.id,
            "isVisible" to isVisible,
            "updatedAt" to FieldValue.serverTimestamp(),
          )
        )
        .awaitResult()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      Result.failure(e)
    }

  suspend fun adminToggleGroupBoolean(groupId: String, field: String, value: Boolean): Result<Unit> =
    try {
      groupsCol
        .document(groupId)
        .update(mapOf(field to value, "updatedAt" to FieldValue.serverTimestamp()))
        .awaitResult()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      Result.failure(e)
    }

  suspend fun adminDismissReport(reportId: String): Result<Unit> =
    try {
      reportsCol.document(reportId).update("status", "dismissed").awaitResult()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      Result.failure(e)
    }

  suspend fun adminHideReportedGroup(reportId: String, groupId: String): Result<Unit> =
    try {
      val batch = db.batch()
      batch.update(groupsCol.document(groupId), mapOf("isVisible" to false, "updatedAt" to FieldValue.serverTimestamp()))
      batch.update(reportsCol.document(reportId), "status", "resolved")
      batch.commit().awaitResult()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      Result.failure(e)
    }

  suspend fun adminDeleteReportedGroup(reportId: String, groupId: String): Result<Unit> =
    try {
      val batch = db.batch()
      batch.delete(groupsCol.document(groupId))
      batch.update(reportsCol.document(reportId), "status", "resolved")
      batch.commit().awaitResult()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      Result.failure(e)
    }

  suspend fun adminSaveCategory(
    existingId: String?,
    nameAr: String,
    nameEn: String,
    nameFr: String,
    iconKey: String,
    order: Int,
    isVisible: Boolean,
  ): Result<Unit> =
    try {
      val docRef =
        if (existingId != null) {
          categoriesCol.document(existingId)
        } else {
          val slug = iconKey.lowercase().replace(Regex("[^a-z0-9_]"), "_")
          categoriesCol.document("${slug}_${System.currentTimeMillis().toString().takeLast(4)}")
        }
      val payload =
        hashMapOf<String, Any>(
          "nameAr" to nameAr.trim(),
          "nameEn" to nameEn.trim(),
          "nameFr" to nameFr.trim(),
          "iconKey" to iconKey.trim(),
          "order" to order,
          "isVisible" to isVisible,
        )
      docRef.set(payload).awaitResult()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      Result.failure(e)
    }

  suspend fun adminSwapCategoryOrder(first: CategoryItem, second: CategoryItem): Result<Unit> =
    try {
      val batch = db.batch()
      batch.update(categoriesCol.document(first.id), "order", second.order)
      batch.update(categoriesCol.document(second.id), "order", first.order)
      batch.commit().awaitResult()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      Result.failure(e)
    }

  suspend fun adminToggleCategoryVisibility(categoryId: String, isVisible: Boolean): Result<Unit> =
    try {
      categoriesCol.document(categoryId).update("isVisible", isVisible).awaitResult()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      Result.failure(e)
    }

  suspend fun adminAddDefaultCategories(): Result<Unit> =
    try {
      val batch = db.batch()
      DEFAULT_ADMIN_CATEGORIES.forEachIndexed { index, cat ->
        val ref = categoriesCol.document(cat.id)
        batch.set(
          ref,
          mapOf(
            "nameAr" to cat.nameAr,
            "nameEn" to cat.nameEn,
            "nameFr" to cat.nameFr,
            "iconKey" to cat.iconKey,
            "order" to (index + 1),
            "isVisible" to true,
          ),
        )
      }
      batch.commit().awaitResult()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      Result.failure(e)
    }

  suspend fun adminPublishAnnouncement(
    title: String,
    body: String,
    targetGroupId: String?,
  ): Result<Unit> =
    try {
      val payload =
        hashMapOf<String, Any>(
          "title" to title.trim(),
          "body" to body.trim(),
          "targetGroupId" to (targetGroupId?.trim()?.takeIf { it.isNotEmpty() } ?: ""),
          "isVisible" to true,
          "createdAt" to FieldValue.serverTimestamp(),
        )
      announcementsCol.document().set(payload).awaitResult()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      Result.failure(e)
    }

  suspend fun adminDeleteAnnouncement(announcementId: String): Result<Unit> =
    try {
      announcementsCol.document(announcementId).delete().awaitResult()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      Result.failure(e)
    }

  companion object {
    private val INVITE_REGEX =
      Regex(
        """^(https?://)?(chat\.whatsapp\.com|whatsapp\.com/channel|t\.me)/[A-Za-z0-9_+/?=&.%-]+$""",
        RegexOption.IGNORE_CASE,
      )

    fun isValidInviteUrl(url: String): Boolean = INVITE_REGEX.matches(url.trim())

    fun normalizeInviteUrl(url: String): String {
      val trimmed = url.trim().trimEnd('/')
      return when {
        trimmed.startsWith("https://", ignoreCase = true) -> trimmed
        trimmed.startsWith("http://", ignoreCase = true) -> "https://" + trimmed.removePrefix("http://")
        else -> "https://$trimmed"
      }
    }

    val DEFAULT_ADMIN_CATEGORIES: List<CategoryItem> =
      listOf(
        CategoryItem("tech", "التقنية والذكاء الاصطناعي", "Technology & AI", "Technologie & IA", "tech", 1),
        CategoryItem("programming", "البرمجة والتطوير", "Programming & Dev", "Programmation & Dev", "programming", 2),
        CategoryItem("games", "الألعاب والرياضات الإلكترونية", "Gaming & Esports", "Jeux & Esports", "games", 3),
        CategoryItem("education", "التعليم والدورات", "Education & Courses", "Éducation & Cours", "education", 4),
        CategoryItem("jobs", "الوظائف والعمل الحر", "Jobs & Freelancing", "Emplois & Freelance", "jobs", 5),
        CategoryItem("crypto", "التداول والعملات الرقمية", "Crypto & Finance", "Crypto & Finance", "crypto", 6),
        CategoryItem("ecommerce", "التجارة الإلكترونية", "E-Commerce & Dropshipping", "E-Commerce", "ecommerce", 7),
        CategoryItem("news", "الأخبار العاجلة", "News & Breaking", "Actualités", "news", 8),
        CategoryItem("sports", "الرياضة وكرة القدم", "Sports & Football", "Sport & Football", "sports", 9),
        CategoryItem("anime_movies", "الأنمي والأفلام والمسلسلات", "Anime, Movies & Series", "Anime, Films & Séries", "anime_movies", 10),
        CategoryItem("design", "التصميم والتصوير", "Design, Photo & Art", "Design & Photo", "design", 11),
        CategoryItem("books", "الكتب والروايات", "Books & Novels", "Livres & Romans", "books", 12),
        CategoryItem("health", "الصحة واللياقة", "Health & Fitness", "Santé & Fitness", "health", 13),
        CategoryItem("cooking", "الطبخ والوصفات", "Cooking & Recipes", "Cuisine & Recettes", "cooking", 14),
        CategoryItem("travel", "السفر والسياحة", "Travel & Tourism", "Voyage & Tourisme", "travel", 15),
        CategoryItem("cars", "السيارات والمحركات", "Cars & Motors", "Voitures & Moteurs", "cars", 16),
        CategoryItem("realestate", "العقارات", "Real Estate", "Immobilier", "realestate", 17),
        CategoryItem("religion", "الإسلاميات والقرآن", "Islam & Quran", "Islam & Coran", "religion", 18),
        CategoryItem("stickers", "ملصقات وميمز", "Stickers & Memes", "Stickers & Mèmes", "stickers", 19),
        CategoryItem("marketing", "التسويق الرقمي", "Digital Marketing & SEO", "Marketing Digital", "marketing", 20),
        CategoryItem("languages", "تعلم اللغات", "Language Learning", "Langues", "languages", 21),
        CategoryItem("startups", "ريادة الأعمال", "Startups & Business", "Startups & Business", "startups", 22),
        CategoryItem("science", "العلوم والفضاء", "Science & Space", "Sciences & Espace", "science", 23),
        CategoryItem("apps", "التطبيقات والروابط", "Apps & Tools", "Applications & Outils", "apps", 24),
        CategoryItem("entertainment", "الترفيه والموسيقى", "Entertainment & Music", "Divertissement", "entertainment", 25),
        CategoryItem("general", "مجتمعات عامة", "General Communities", "Communautés Générales", "general", 26),
      )
  }
}

private fun DocumentSnapshot.safeString(field: String): String? =
  when (val value = get(field)) {
    is String -> value
    is Number -> value.toString()
    else -> null
  }

private fun DocumentSnapshot.safeBoolean(field: String, default: Boolean): Boolean =
  when (val value = get(field)) {
    is Boolean -> value
    is Number -> value.toInt() != 0
    is String -> value.equals("true", ignoreCase = true)
    else -> default
  }

private fun DocumentSnapshot.safeInt(field: String, default: Int = 0): Int =
  when (val value = get(field)) {
    is Number -> value.toInt()
    is String -> value.toIntOrNull() ?: default
    else -> default
  }

private fun DocumentSnapshot.safeTimestampMillis(field: String): Long =
  when (val value = get(field)) {
    is Timestamp -> value.toDate().time
    is Date -> value.time
    is Number -> value.toLong()
    else -> System.currentTimeMillis()
  }

private fun DocumentSnapshot.toGroupItem(): GroupItem? =
  runCatching {
    val name = safeString("name")?.takeIf { it.isNotBlank() } ?: return@runCatching null
    val millis = safeTimestampMillis("createdAt")
    val formattedDate = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date(millis))
    val isRecent = (System.currentTimeMillis() - millis) < 7L * 24 * 60 * 60 * 1000
    val rawTags = (get("tags") as? List<*>)?.mapNotNull { it as? String } ?: emptyList()

    GroupItem(
      id = id,
      name = name,
      shortDescription = safeString("shortDescription") ?: "",
      fullDescription = safeString("fullDescription") ?: safeString("shortDescription") ?: "",
      memberCount = safeInt("memberCount", 0),
      joinCount = safeInt("joinCount", 0),
      platform = GroupPlatform.fromId(safeString("platform")),
      categoryId = safeString("categoryId") ?: "general",
      inviteUrl = safeString("inviteUrl") ?: "",
      inviteUrlNormalized = safeString("inviteUrlNormalized") ?: "",
      imageUrl = safeString("imageUrl")?.takeIf { it.isNotBlank() },
      status = GroupStatus.fromId(safeString("status")),
      isVisible = safeBoolean("isVisible", true),
      isVerified = safeBoolean("isVerified", false),
      isFeatured = safeBoolean("isFeatured", false),
      isNew = isRecent,
      createdAtMillis = millis,
      createdAtLabel = formattedDate,
      groupLanguage = safeString("language") ?: "ar",
      country = safeString("country") ?: "INTL",
      tags = rawTags,
      createdBy = safeString("createdBy") ?: "",
      customIconKey = safeString("customIconKey") ?: "",
      aiSafetyScore = safeInt("aiSafetyScore", 100),
      aiSummary = safeString("aiSummary") ?: "",
      ratingSum = safeInt("ratingSum", 0),
      ratingCount = safeInt("ratingCount", 0),
    )
  }.getOrNull()

private fun DocumentSnapshot.toGroupReview(): GroupReview? =
  runCatching {
    val groupId = safeString("groupId")?.takeIf { it.isNotBlank() } ?: return@runCatching null
    val rating = safeInt("rating", -1)
    if (rating <= 0) return@runCatching null
    val millis = safeTimestampMillis("createdAt")
    val formattedDate = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date(millis))
    val chips = (get("feedbackChips") as? List<*>)?.mapNotNull { it as? String } ?: emptyList()
    GroupReview(
      id = id,
      groupId = groupId,
      reviewerUid = safeString("reviewerUid") ?: "",
      rating = rating.coerceIn(1, 5),
      feedbackChips = chips,
      comment = safeString("comment") ?: "",
      createdAtLabel = formattedDate,
    )
  }.getOrNull()

private fun DocumentSnapshot.toCategoryItem(): CategoryItem? =
  runCatching {
    val nameEn = safeString("nameEn") ?: safeString("nameAr") ?: return@runCatching null
    CategoryItem(
      id = id,
      nameAr = safeString("nameAr") ?: nameEn,
      nameEn = nameEn,
      nameFr = safeString("nameFr") ?: nameEn,
      iconKey = safeString("iconKey") ?: "general",
      order = safeInt("order", 0),
      isVisible = safeBoolean("isVisible", true),
    )
  }.getOrNull()

private fun DocumentSnapshot.toAnnouncementItem(readIds: Set<String>): AnnouncementItem? =
  runCatching {
    val title = safeString("title")?.takeIf { it.isNotBlank() } ?: return@runCatching null
    val millis = safeTimestampMillis("createdAt")
    val formattedDate = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).format(Date(millis))
    AnnouncementItem(
      id = id,
      title = title,
      body = safeString("body") ?: "",
      targetGroupId = safeString("targetGroupId")?.takeIf { it.isNotBlank() },
      isVisible = safeBoolean("isVisible", true),
      createdAtMillis = millis,
      timeLabel = formattedDate,
      isUnread = id !in readIds,
    )
  }.getOrNull()

private fun DocumentSnapshot.toGroupReport(): GroupReport? =
  runCatching {
    val groupId = safeString("groupId")?.takeIf { it.isNotBlank() } ?: return@runCatching null
    val millis = safeTimestampMillis("createdAt")
    val formattedDate = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date(millis))
    GroupReport(
      id = id,
      groupId = groupId,
      groupName = safeString("groupName") ?: groupId,
      reporterUid = safeString("reporterUid") ?: "",
      reason = ReportReason.fromId(safeString("reason")),
      note = safeString("note") ?: "",
      status = safeString("status") ?: "open",
      createdAtLabel = formattedDate,
    )
  }.getOrNull()

suspend fun <T> Task<T>.awaitResult(): T =
  suspendCancellableCoroutine { cont ->
    addOnSuccessListener { res ->
      if (cont.isActive) cont.resume(res)
    }
    addOnFailureListener { err ->
      if (cont.isActive) cont.resumeWithException(err)
    }
  }
