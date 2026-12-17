package com.example.data.remote

import android.content.Context
import android.net.Uri
import android.util.Log
import com.example.model.AnnouncementItem
import com.example.model.AuthState
import com.example.model.CategoryItem
import com.example.model.CategorySuggestion
import com.example.model.GroupItem
import com.example.model.GroupPlatform
import com.example.model.GroupReport
import com.example.model.GroupReview
import com.example.model.GroupReviewReport
import com.example.model.GroupStatus
import com.example.model.PostType
import com.example.model.ReportReason
import com.example.model.SortOption
import com.example.model.SubmitGroupResult
import com.example.util.MediaAndQrUtils
import com.google.android.gms.tasks.Task
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.AggregateSource
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.FirebaseFirestoreSettings
import com.google.firebase.firestore.MetadataChanges
import com.google.firebase.firestore.PersistentCacheSettings
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.firestore
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.suspendCancellableCoroutine

data class PagedGroupsSnapshot(
  val groups: List<GroupItem>,
  val isFromCache: Boolean,
  val hasMore: Boolean,
)

class DuplicateInviteException : Exception("Duplicate invite URL")
class DuplicateReportException : Exception("Already reported")
class MaxPendingSubmissionsException : Exception("Maximum 5 pending submissions reached")
class NotAdminException : Exception("Not an authorized admin")

class FirebaseGroupRepository {
  private val auth: FirebaseAuth by lazy { Firebase.auth }
  private val db: FirebaseFirestore by lazy {
    Firebase.firestore.apply {
      try {
        firestoreSettings =
          FirebaseFirestoreSettings.Builder()
            .setLocalCacheSettings(
              PersistentCacheSettings.newBuilder()
                .setSizeBytes(40L * 1024L * 1024L)
                .build()
            )
            .build()
      } catch (_: Throwable) {
        // Firestore settings already initialized or unsupported on current environment
      }
    }
  }

  private val groupsCol by lazy { db.collection("groups") }
  private val categoriesCol by lazy { db.collection("categories") }
  private val categorySuggestionsCol by lazy { db.collection("category_suggestions") }
  private val reportsCol by lazy { db.collection("reports") }
  private val announcementsCol by lazy { db.collection("announcements") }
  private val adminsCol by lazy { db.collection("admins") }
  private val reviewsCol by lazy { db.collection("group_reviews") }
  private val reviewReportsCol by lazy { db.collection("review_reports") }

  private val categoryCountCache = mutableMapOf<String, Pair<Int, Long>>()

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
        SortOption.TOP_RATED -> "ratingSum"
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

  fun observeMyGroups(uid: String): Flow<List<GroupItem>> = callbackFlow {
    val reg =
      groupsCol
        .whereEqualTo("createdBy", uid)
        .orderBy("createdAt", Query.Direction.DESCENDING)
        .limit(50)
        .addSnapshotListener(MetadataChanges.INCLUDE) { snapshot, error ->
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

  /**
   * Compresses a user-selected device image to a 16:9 WebP cover (max 640x360, <= 60 KB)
   * encoded as a Base64 data URI for storage in Firestore `coverData`. Never uses Firebase Storage.
   */
  suspend fun compressCoverFromUri(context: Context, uri: Uri): Result<String> =
    MediaAndQrUtils.compressCoverImageToBase64(context, uri)

  suspend fun findApprovedGroupByInviteUrl(inviteUrl: String): GroupItem? =
    try {
      val normalized = normalizeInviteUrl(inviteUrl).lowercase()
      val snap =
        groupsCol
          .whereEqualTo("status", "approved")
          .whereEqualTo("isVisible", true)
          .whereEqualTo("inviteUrlNormalized", normalized)
          .limit(1)
          .get()
          .awaitResult()
      snap.documents.firstOrNull()?.toGroupItem()
    } catch (_: Exception) {
      null
    }

  suspend fun checkDuplicateInviteUrl(inviteUrl: String, excludeGroupId: String? = null): Boolean =
    try {
      val normalized = normalizeInviteUrl(inviteUrl).lowercase()
      val approvedDup =
        groupsCol
          .whereEqualTo("status", "approved")
          .whereEqualTo("isVisible", true)
          .whereEqualTo("inviteUrlNormalized", normalized)
          .limit(2)
          .get()
          .awaitResult()
      if (approvedDup.documents.any { it.id != excludeGroupId }) {
        true
      } else {
        val uid = auth.currentUser?.uid
        if (uid != null) {
          val ownDup =
            groupsCol
              .whereEqualTo("createdBy", uid)
              .whereEqualTo("inviteUrlNormalized", normalized)
              .limit(2)
              .get()
              .awaitResult()
          ownDup.documents.any { it.id != excludeGroupId }
        } else {
          false
        }
      }
    } catch (_: Exception) {
      false
    }

  suspend fun getCategoryPostCounts(
    categoryIds: List<String>,
    forceRefresh: Boolean = false,
  ): Map<String, Int> {
    val now = System.currentTimeMillis()
    val ttlMs = 10L * 60L * 1000L
    val result = mutableMapOf<String, Int>()
    for (catId in categoryIds.distinct().take(40)) {
      val cached = categoryCountCache[catId]
      if (!forceRefresh && cached != null && (now - cached.second) < ttlMs) {
        result[catId] = cached.first
        continue
      }
      val count =
        runCatching {
          groupsCol
            .whereEqualTo("status", "approved")
            .whereEqualTo("isVisible", true)
            .whereEqualTo("categoryId", catId)
            .count()
            .get(AggregateSource.SERVER)
            .awaitResult()
            .count
            .toInt()
        }.getOrElse { cached?.first ?: 0 }
      categoryCountCache[catId] = count to now
      result[catId] = count
    }
    return result
  }

  suspend fun submitCategorySuggestion(
    nameAr: String,
    nameEn: String,
    nameFr: String,
    parentId: String,
    iconKey: String,
    colorHex: String,
  ): Result<Unit> =
    try {
      val uid = ensureSignedInAnonymously().getOrThrow()
      val payload =
        hashMapOf<String, Any>(
          "nameAr" to nameAr.trim().take(60),
          "nameEn" to nameEn.trim().ifBlank { nameAr.trim() }.take(60),
          "nameFr" to nameFr.trim().ifBlank { nameEn.trim().ifBlank { nameAr.trim() } }.take(60),
          "parentId" to parentId.trim(),
          "iconKey" to iconKey.trim().ifBlank { "general" },
          "colorHex" to colorHex.trim().ifBlank { "#3B82F6" },
          "suggestedBy" to uid,
          "status" to "pending",
          "createdAt" to FieldValue.serverTimestamp(),
        )
      categorySuggestionsCol.document().set(payload).awaitResult()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      Result.failure(e)
    }

  suspend fun submitUserGroup(
    name: String,
    shortDescription: String,
    fullDescription: String,
    postType: PostType = PostType.GROUP,
    platform: GroupPlatform,
    categoryId: String,
    inviteUrl: String,
    coverData: String?,
    coverUrl: String?,
    groupLanguage: String,
    country: String,
    tags: List<String>,
    memberCount: Int,
    customIconKey: String = "",
    aiSafetyScore: Int = 100,
    aiSummary: String = "",
    autoApprove: Boolean = false,
  ): Result<SubmitGroupResult> =
    try {
      val uid = ensureSignedInAnonymously().getOrThrow()
      val clampedSafety = aiSafetyScore.coerceIn(0, 100)
      val shouldAutoApprove = autoApprove && clampedSafety >= 70
      val finalStatus = if (shouldAutoApprove) "approved" else "pending"

      // Enforce 5 pending submissions per user when post needs moderation review
      if (!shouldAutoApprove) {
        val pendingSnap =
          groupsCol
            .whereEqualTo("createdBy", uid)
            .whereEqualTo("status", "pending")
            .limit(6)
            .get()
            .awaitResult()
        if (pendingSnap.size() >= 5) {
          return Result.failure(MaxPendingSubmissionsException())
        }
      }

      val normalizedUrl = normalizeInviteUrl(inviteUrl)
      if (checkDuplicateInviteUrl(normalizedUrl)) {
        return Result.failure(DuplicateInviteException())
      }

      val cleanCoverData = coverData?.trim()?.takeIf { it.isNotEmpty() && it.length <= 85_000 }
      val cleanCoverUrl = coverUrl?.trim()?.takeIf { it.startsWith("https://", ignoreCase = true) }

      val docRef = groupsCol.document()
      val payload =
        hashMapOf<String, Any>(
          "name" to name.trim().take(100),
          "shortDescription" to shortDescription.trim().take(240),
          "fullDescription" to fullDescription.trim().ifEmpty { shortDescription.trim() }.take(2000),
          "type" to postType.id,
          "platform" to platform.id,
          "categoryId" to categoryId,
          "inviteUrl" to normalizedUrl,
          "inviteUrlNormalized" to normalizedUrl.lowercase(),
          "imageUrl" to (cleanCoverUrl ?: ""),
          "language" to groupLanguage,
          "country" to country,
          "tags" to tags.map { it.trim() }.filter { it.isNotEmpty() }.distinct().take(3),
          "memberCount" to memberCount.coerceAtLeast(0),
          "joinCount" to 0,
          "status" to finalStatus,
          "isVisible" to true,
          "isVerified" to false,
          "isFeatured" to false,
          "createdBy" to uid,
          "customIconKey" to customIconKey.trim(),
          "aiSafetyScore" to clampedSafety,
          "aiSummary" to aiSummary.trim().take(240),
          "ratingSum" to 0,
          "ratingCount" to 0,
          "createdAt" to FieldValue.serverTimestamp(),
          "updatedAt" to FieldValue.serverTimestamp(),
        )
      if (cleanCoverData != null) payload["coverData"] = cleanCoverData
      if (cleanCoverUrl != null) payload["coverUrl"] = cleanCoverUrl

      docRef.set(payload).awaitResult()
      if (shouldAutoApprove) {
        categoryCountCache.clear()
      }
      Result.success(
        SubmitGroupResult(
          groupId = docRef.id,
          autoApproved = shouldAutoApprove,
          safetyScore = clampedSafety,
        )
      )
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      Result.failure(e)
    }

  /**
   * Owner edit flow:
   * - Editing inviteUrl OR resubmitting a rejected post sends it back to "pending".
   * - Other edits on an approved post apply IMMEDIATELY while keeping all protected fields intact.
   * Returns Boolean: true if applied immediately (stayed approved), false if sent to pending review.
   */
  suspend fun updateMyPost(
    groupId: String,
    name: String,
    shortDescription: String,
    fullDescription: String,
    postType: PostType = PostType.GROUP,
    platform: GroupPlatform,
    categoryId: String,
    inviteUrl: String,
    coverData: String?,
    coverUrl: String?,
    groupLanguage: String,
    country: String,
    tags: List<String>,
    memberCount: Int,
    customIconKey: String = "",
  ): Result<Boolean> =
    try {
      ensureSignedInAnonymously().getOrThrow()
      val normalizedUrl = normalizeInviteUrl(inviteUrl)
      val normalizedLower = normalizedUrl.lowercase()

      val docRef = groupsCol.document(groupId)
      val snap = docRef.get().awaitResult()
      val existingUrlLower = (snap.safeString("inviteUrlNormalized") ?: normalizeInviteUrl(snap.safeString("inviteUrl") ?: "").lowercase()).lowercase()
      val existingStatus = GroupStatus.fromId(snap.safeString("status"))
      val urlChanged = normalizedLower != existingUrlLower

      if (urlChanged && checkDuplicateInviteUrl(normalizedUrl, excludeGroupId = groupId)) {
        return Result.failure(DuplicateInviteException())
      }

      val cleanCoverData = coverData?.trim()?.takeIf { it.isNotEmpty() && it.length <= 85_000 }
      val cleanCoverUrl = coverUrl?.trim()?.takeIf { it.startsWith("https://", ignoreCase = true) }

      val staysApproved = existingStatus == GroupStatus.APPROVED && !urlChanged
      val nextStatus = if (staysApproved) "approved" else "pending"

      // Use update() so protected fields (createdBy, createdAt, isVerified, isFeatured, isVisible, joinCount, ratingSum, ratingCount) remain untouched.
      val updates =
        hashMapOf<String, Any>(
          "name" to name.trim().take(100),
          "shortDescription" to shortDescription.trim().take(240),
          "fullDescription" to fullDescription.trim().ifEmpty { shortDescription.trim() }.take(2000),
          "type" to postType.id,
          "platform" to platform.id,
          "categoryId" to categoryId,
          "inviteUrl" to normalizedUrl,
          "inviteUrlNormalized" to normalizedLower,
          "imageUrl" to (cleanCoverUrl ?: ""),
          "coverData" to (cleanCoverData ?: FieldValue.delete()),
          "coverUrl" to (cleanCoverUrl ?: FieldValue.delete()),
          "language" to groupLanguage,
          "country" to country,
          "tags" to tags.map { it.trim() }.filter { it.isNotEmpty() }.distinct().take(3),
          "memberCount" to memberCount.coerceAtLeast(0),
          "status" to nextStatus,
          "customIconKey" to customIconKey.trim(),
          "updatedAt" to FieldValue.serverTimestamp(),
        )
      if (!staysApproved) {
        updates["rejectionReason"] = FieldValue.delete()
      }

      docRef.update(updates).awaitResult()
      categoryCountCache.clear()
      Result.success(staysApproved)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      Result.failure(e)
    }

  suspend fun deleteMyGroup(groupId: String): Result<Unit> =
    try {
      ensureSignedInAnonymously().getOrThrow()
      groupsCol.document(groupId).delete().awaitResult()
      Result.success(Unit)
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
        .orderBy("createdAt", Query.Direction.DESCENDING)
        .limit(50)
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
    groupName: String,
    rating: Int,
    feedbackChips: List<String>,
    comment: String,
  ): Result<Unit> =
    try {
      val uid = ensureSignedInAnonymously().getOrThrow()
      val clampedRating = rating.coerceIn(1, 5)
      val reviewId = "${groupId}_${uid}"
      val reviewRef = reviewsCol.document(reviewId)
      val groupRef = groupsCol.document(groupId)

      db.runTransaction { tx ->
        val existingSnap = tx.get(reviewRef)
        val groupSnap = tx.get(groupRef)
        val previousRating = (existingSnap.get("rating") as? Number)?.toInt()

        val oldSum = (groupSnap.get("ratingSum") as? Number)?.toInt() ?: 0
        val oldCount = (groupSnap.get("ratingCount") as? Number)?.toInt() ?: 0
        val newSum =
          if (previousRating != null) {
            (oldSum - previousRating + clampedRating).coerceAtLeast(0)
          } else {
            oldSum + clampedRating
          }
        val newCount =
          if (previousRating != null) {
            oldCount.coerceAtLeast(1)
          } else {
            oldCount + 1
          }

        val createdAtValue =
          if (existingSnap.exists()) {
            existingSnap.get("createdAt") ?: FieldValue.serverTimestamp()
          } else {
            FieldValue.serverTimestamp()
          }

        val payload =
          hashMapOf<String, Any>(
            "groupId" to groupId,
            "groupName" to groupName.trim().take(100),
            "reviewerUid" to uid,
            "rating" to clampedRating,
            "feedbackChips" to feedbackChips.take(6),
            "comment" to comment.trim().take(300),
            "createdAt" to createdAtValue,
            "updatedAt" to FieldValue.serverTimestamp(),
          )
        tx.set(reviewRef, payload)
        tx.update(groupRef, mapOf("ratingSum" to newSum, "ratingCount" to newCount))
      }.awaitResult()

      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      Result.failure(e)
    }

  suspend fun deleteGroupReview(groupId: String): Result<Unit> =
    try {
      val uid = ensureSignedInAnonymously().getOrThrow()
      val reviewRef = reviewsCol.document("${groupId}_${uid}")
      val groupRef = groupsCol.document(groupId)

      db.runTransaction { tx ->
        val revSnap = tx.get(reviewRef)
        if (!revSnap.exists()) return@runTransaction
        val groupSnap = tx.get(groupRef)
        val oldRating = (revSnap.get("rating") as? Number)?.toInt() ?: 0
        val oldSum = (groupSnap.get("ratingSum") as? Number)?.toInt() ?: 0
        val oldCount = (groupSnap.get("ratingCount") as? Number)?.toInt() ?: 0
        val newSum = (oldSum - oldRating).coerceAtLeast(0)
        val newCount = (oldCount - 1).coerceAtLeast(0)

        tx.delete(reviewRef)
        if (groupSnap.exists()) {
          tx.update(groupRef, mapOf("ratingSum" to newSum, "ratingCount" to newCount))
        }
      }.awaitResult()

      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      Result.failure(e)
    }

  suspend fun reportReview(
    review: GroupReview,
    groupName: String,
    reason: String,
  ): Result<Unit> =
    try {
      val uid = ensureSignedInAnonymously().getOrThrow()
      val reportId = "${review.id}_${uid}"
      val payload =
        hashMapOf<String, Any>(
          "reviewId" to review.id,
          "groupId" to review.groupId,
          "groupName" to groupName.ifBlank { review.groupName }.take(100),
          "reviewerUid" to review.reviewerUid,
          "reviewComment" to review.comment.take(300),
          "reviewRating" to review.rating,
          "reporterUid" to uid,
          "reason" to reason.trim().ifEmpty { "inappropriate" }.take(300),
          "status" to "open",
          "createdAt" to FieldValue.serverTimestamp(),
        )
      reviewReportsCol.document(reportId).set(payload).awaitResult()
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
      groupsCol.orderBy("createdAt", Query.Direction.DESCENDING).limit(150).addSnapshotListener { snap, err ->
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

  fun observeCategorySuggestionsAdmin(): Flow<List<CategorySuggestion>> = callbackFlow {
    val reg =
      categorySuggestionsCol
        .orderBy("createdAt", Query.Direction.DESCENDING)
        .limit(50)
        .addSnapshotListener { snap, err ->
          if (err != null) {
            trySend(emptyList())
            return@addSnapshotListener
          }
          if (snap != null) {
            trySend(snap.documents.mapNotNull { it.toCategorySuggestion() })
          }
        }
    awaitClose { reg.remove() }
  }

  fun observeAllReportsAdmin(): Flow<List<GroupReport>> = callbackFlow {
    val reg =
      reportsCol.orderBy("createdAt", Query.Direction.DESCENDING).limit(100).addSnapshotListener { snap, err ->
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

  fun observeAllReviewsAdmin(): Flow<List<GroupReview>> = callbackFlow {
    val reg =
      reviewsCol.orderBy("createdAt", Query.Direction.DESCENDING).limit(100).addSnapshotListener { snap, err ->
        if (err != null) {
          close(err)
          return@addSnapshotListener
        }
        if (snap != null) {
          trySend(snap.documents.mapNotNull { it.toGroupReview() })
        }
      }
    awaitClose { reg.remove() }
  }

  fun observeReviewReportsAdmin(): Flow<List<GroupReviewReport>> = callbackFlow {
    val reg =
      reviewReportsCol.orderBy("createdAt", Query.Direction.DESCENDING).limit(100).addSnapshotListener { snap, err ->
        if (err != null) {
          close(err)
          return@addSnapshotListener
        }
        if (snap != null) {
          trySend(snap.documents.mapNotNull { it.toGroupReviewReport() })
        }
      }
    awaitClose { reg.remove() }
  }

  fun observeAllAnnouncementsAdmin(): Flow<List<AnnouncementItem>> = callbackFlow {
    val reg =
      announcementsCol.orderBy("createdAt", Query.Direction.DESCENDING).limit(50).addSnapshotListener { snap, err ->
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
    postType: PostType = PostType.GROUP,
    platform: GroupPlatform,
    categoryId: String,
    inviteUrl: String,
    coverData: String?,
    coverUrl: String?,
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

      val cleanCoverData = coverData?.trim()?.takeIf { it.isNotEmpty() && it.length <= 85_000 }
      val cleanCoverUrl = coverUrl?.trim()?.takeIf { it.startsWith("https://", ignoreCase = true) }

      val docRef = if (existingId != null) groupsCol.document(existingId) else groupsCol.document()
      val payload =
        mutableMapOf<String, Any>(
          "name" to name.trim().take(100),
          "shortDescription" to shortDescription.trim().take(240),
          "fullDescription" to fullDescription.trim().ifEmpty { shortDescription.trim() }.take(2000),
          "type" to postType.id,
          "platform" to platform.id,
          "categoryId" to categoryId,
          "inviteUrl" to normalizedUrl,
          "inviteUrlNormalized" to normalizedUrl.lowercase(),
          "imageUrl" to (cleanCoverUrl ?: ""),
          "language" to language,
          "country" to country,
          "tags" to tags.map { it.trim() }.filter { it.isNotEmpty() }.distinct().take(3),
          "memberCount" to memberCount.coerceAtLeast(0),
          "status" to status.id,
          "isVisible" to isVisible,
          "isVerified" to isVerified,
          "isFeatured" to isFeatured,
          "updatedAt" to FieldValue.serverTimestamp(),
        )

      if (existingId == null) {
        if (cleanCoverData != null) payload["coverData"] = cleanCoverData
        if (cleanCoverUrl != null) payload["coverUrl"] = cleanCoverUrl
        payload["joinCount"] = 0
        payload["ratingSum"] = 0
        payload["ratingCount"] = 0
        payload["createdBy"] = uid
        payload["createdAt"] = FieldValue.serverTimestamp()
        docRef.set(payload).awaitResult()
      } else {
        payload["coverData"] = cleanCoverData ?: FieldValue.delete()
        payload["coverUrl"] = cleanCoverUrl ?: FieldValue.delete()
        docRef.update(payload).awaitResult()
      }
      categoryCountCache.clear()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      Result.failure(e)
    }

  suspend fun adminFixOldPostsType(): Result<Int> =
    try {
      var updated = 0
      val snap = groupsCol.limit(400).get().awaitResult()
      val batch = db.batch()
      for (doc in snap.documents) {
        val existingType = doc.safeString("type")
        if (existingType.isNullOrBlank()) {
          batch.update(doc.reference, "type", PostType.GROUP.id)
          updated++
        }
      }
      if (updated > 0) batch.commit().awaitResult()
      Result.success(updated)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      Result.failure(e)
    }

  suspend fun adminSetOwnerNote(groupId: String, note: String): Result<Unit> =
    try {
      val trimmed = note.trim().take(400)
      groupsCol
        .document(groupId)
        .update(
          mapOf(
            "ownerNote" to (if (trimmed.isEmpty()) FieldValue.delete() else trimmed),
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

  suspend fun adminDeleteGroup(groupId: String): Result<Unit> =
    try {
      groupsCol.document(groupId).delete().awaitResult()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      Result.failure(e)
    }

  suspend fun adminSetGroupStatus(
    groupId: String,
    status: GroupStatus,
    isVisible: Boolean,
    rejectionReason: String? = null,
  ): Result<Unit> =
    try {
      val updates =
        mutableMapOf<String, Any>(
          "status" to status.id,
          "isVisible" to isVisible,
          "updatedAt" to FieldValue.serverTimestamp(),
        )
      if (status == GroupStatus.REJECTED) {
        updates["rejectionReason"] = (rejectionReason ?: "").trim().take(300)
      } else if (status == GroupStatus.APPROVED) {
        updates["rejectionReason"] = FieldValue.delete()
      }
      groupsCol.document(groupId).update(updates).awaitResult()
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

  suspend fun adminDeleteReview(review: GroupReview): Result<Unit> =
    try {
      val reviewRef = reviewsCol.document(review.id)
      val groupRef = groupsCol.document(review.groupId)
      db.runTransaction { tx ->
        val revSnap = tx.get(reviewRef)
        val groupSnap = tx.get(groupRef)
        tx.delete(reviewRef)
        if (groupSnap.exists() && revSnap.exists()) {
          val oldRating = (revSnap.get("rating") as? Number)?.toInt() ?: review.rating
          val oldSum = (groupSnap.get("ratingSum") as? Number)?.toInt() ?: 0
          val oldCount = (groupSnap.get("ratingCount") as? Number)?.toInt() ?: 0
          tx.update(
            groupRef,
            mapOf(
              "ratingSum" to (oldSum - oldRating).coerceAtLeast(0),
              "ratingCount" to (oldCount - 1).coerceAtLeast(0),
            ),
          )
        }
      }.awaitResult()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      Result.failure(e)
    }

  suspend fun adminDismissReviewReport(reportId: String): Result<Unit> =
    try {
      reviewReportsCol.document(reportId).update("status", "dismissed").awaitResult()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      Result.failure(e)
    }

  suspend fun adminDeleteReportedReview(report: GroupReviewReport): Result<Unit> =
    try {
      val reviewRef = reviewsCol.document(report.reviewId)
      val reportRef = reviewReportsCol.document(report.id)
      val groupRef = groupsCol.document(report.groupId)
      db.runTransaction { tx ->
        val revSnap = tx.get(reviewRef)
        val groupSnap = tx.get(groupRef)
        if (revSnap.exists()) {
          tx.delete(reviewRef)
          if (groupSnap.exists()) {
            val oldRating = (revSnap.get("rating") as? Number)?.toInt() ?: report.reviewRating
            val oldSum = (groupSnap.get("ratingSum") as? Number)?.toInt() ?: 0
            val oldCount = (groupSnap.get("ratingCount") as? Number)?.toInt() ?: 0
            tx.update(
              groupRef,
              mapOf(
                "ratingSum" to (oldSum - oldRating).coerceAtLeast(0),
                "ratingCount" to (oldCount - 1).coerceAtLeast(0),
              ),
            )
          }
        }
        tx.update(reportRef, "status", "resolved")
      }.awaitResult()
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

  suspend fun adminDismissReportsForGroup(reportIds: List<String>): Result<Unit> =
    try {
      val batch = db.batch()
      reportIds.forEach { batch.update(reportsCol.document(it), "status", "dismissed") }
      batch.commit().awaitResult()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      Result.failure(e)
    }

  suspend fun adminHideGroupAndResolveReports(groupId: String, reportIds: List<String>): Result<Unit> =
    try {
      val batch = db.batch()
      batch.update(groupsCol.document(groupId), mapOf("isVisible" to false, "updatedAt" to FieldValue.serverTimestamp()))
      reportIds.forEach { batch.update(reportsCol.document(it), "status", "resolved") }
      batch.commit().awaitResult()
      categoryCountCache.clear()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      Result.failure(e)
    }

  suspend fun adminDeleteGroupAndResolveReports(groupId: String, reportIds: List<String>): Result<Unit> =
    try {
      val batch = db.batch()
      batch.delete(groupsCol.document(groupId))
      reportIds.forEach { batch.update(reportsCol.document(it), "status", "resolved") }
      batch.commit().awaitResult()
      categoryCountCache.clear()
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
    colorHex: String = "#3B82F6",
    parentId: String = "",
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
          "colorHex" to colorHex.trim().ifBlank { "#3B82F6" },
          "parentId" to parentId.trim(),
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

  suspend fun adminMergeCategories(sourceId: String, targetId: String): Result<Int> =
    try {
      if (sourceId == targetId) return Result.success(0)
      val affectedGroups = groupsCol.whereEqualTo("categoryId", sourceId).limit(300).get().awaitResult()
      val affectedSubs = categoriesCol.whereEqualTo("parentId", sourceId).limit(100).get().awaitResult()
      val batch = db.batch()
      affectedGroups.documents.forEach { doc ->
        batch.update(doc.reference, "categoryId", targetId)
      }
      affectedSubs.documents.forEach { doc ->
        if (doc.id != targetId) {
          batch.update(doc.reference, "parentId", targetId)
        }
      }
      batch.update(categoriesCol.document(sourceId), "isVisible", false)
      batch.commit().awaitResult()
      categoryCountCache.clear()
      Result.success(affectedGroups.size())
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      Result.failure(e)
    }

  suspend fun adminApproveCategorySuggestion(suggestion: CategorySuggestion, nextOrder: Int): Result<Unit> =
    try {
      val slug = suggestion.iconKey.lowercase().replace(Regex("[^a-z0-9_]"), "_").ifBlank { "cat" }
      val newId = "${slug}_${System.currentTimeMillis().toString().takeLast(5)}"
      val batch = db.batch()
      batch.set(
        categoriesCol.document(newId),
        mapOf(
          "nameAr" to suggestion.nameAr,
          "nameEn" to suggestion.nameEn,
          "nameFr" to suggestion.nameFr,
          "iconKey" to suggestion.iconKey.ifBlank { "general" },
          "colorHex" to suggestion.colorHex.ifBlank { "#3B82F6" },
          "parentId" to suggestion.parentId,
          "order" to nextOrder,
          "isVisible" to true,
        ),
      )
      batch.update(categorySuggestionsCol.document(suggestion.id), "status", "approved")
      batch.commit().awaitResult()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      Result.failure(e)
    }

  suspend fun adminRejectCategorySuggestion(suggestionId: String): Result<Unit> =
    try {
      categorySuggestionsCol.document(suggestionId).update("status", "rejected").awaitResult()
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
            "colorHex" to cat.colorHex,
            "parentId" to cat.parentId,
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

    fun detectPostTypeAndPlatform(rawUrl: String): Pair<PostType, GroupPlatform>? {
      val lower = rawUrl.trim().lowercase()
      return when {
        lower.contains("whatsapp.com/channel/") -> PostType.CHANNEL to GroupPlatform.WHATSAPP
        lower.contains("chat.whatsapp.com/") || lower.contains("wa.me/") -> PostType.GROUP to GroupPlatform.WHATSAPP
        lower.contains("t.me/+") || lower.contains("t.me/joinchat") -> PostType.GROUP to GroupPlatform.TELEGRAM
        lower.contains("t.me/") -> PostType.GROUP to GroupPlatform.TELEGRAM
        else -> null
      }
    }

    val DEFAULT_ADMIN_CATEGORIES: List<CategoryItem> =
      listOf(
        CategoryItem("tech", "التقنية والذكاء الاصطناعي", "Technology & AI", "Technologie & IA", "tech", 1, colorHex = "#3B82F6"),
        CategoryItem("programming", "البرمجة والتطوير", "Programming & Dev", "Programmation & Dev", "programming", 2, colorHex = "#6366F1"),
        CategoryItem("games", "الألعاب والرياضات الإلكترونية", "Gaming & Esports", "Jeux & Esports", "games", 3, colorHex = "#8B5CF6"),
        CategoryItem("education", "التعليم والدورات", "Education & Courses", "Éducation & Cours", "education", 4, colorHex = "#0EA5E9"),
        CategoryItem("jobs", "الوظائف والعمل الحر", "Jobs & Freelancing", "Emplois & Freelance", "jobs", 5, colorHex = "#10B981"),
        CategoryItem("crypto", "التداول والعملات الرقمية", "Crypto & Finance", "Crypto & Finance", "crypto", 6, colorHex = "#F59E0B"),
        CategoryItem("ecommerce", "التجارة الإلكترونية", "E-Commerce & Dropshipping", "E-Commerce", "ecommerce", 7, colorHex = "#EC4899"),
        CategoryItem("news", "الأخبار العاجلة", "News & Breaking", "Actualités", "news", 8, colorHex = "#EF4444"),
        CategoryItem("sports", "الرياضة وكرة القدم", "Sports & Football", "Sport & Football", "sports", 9, colorHex = "#22C55E"),
        CategoryItem("anime_movies", "الأنمي والأفلام والمسلسلات", "Anime, Movies & Series", "Anime, Films & Séries", "anime_movies", 10, colorHex = "#A855F7"),
        CategoryItem("design", "التصميم والتصوير", "Design, Photo & Art", "Design & Photo", "design", 11, colorHex = "#F43F5E"),
        CategoryItem("books", "الكتب والروايات", "Books & Novels", "Livres & Romans", "books", 12, colorHex = "#D97706"),
        CategoryItem("health", "الصحة واللياقة", "Health & Fitness", "Santé & Fitness", "health", 13, colorHex = "#14B8A6"),
        CategoryItem("cooking", "الطبخ والوصفات", "Cooking & Recipes", "Cuisine & Recettes", "cooking", 14, colorHex = "#FB923C"),
        CategoryItem("travel", "السفر والسياحة", "Travel & Tourism", "Voyage & Tourisme", "travel", 15, colorHex = "#06B6D4"),
        CategoryItem("cars", "السيارات والمحركات", "Cars & Motors", "Voitures & Moteurs", "cars", 16, colorHex = "#64748B"),
        CategoryItem("realestate", "العقارات", "Real Estate", "Immobilier", "realestate", 17, colorHex = "#84CC16"),
        CategoryItem("religion", "الإسلاميات والقرآن", "Islam & Quran", "Islam & Coran", "religion", 18, colorHex = "#059669"),
        CategoryItem("stickers", "ملصقات وميمز", "Stickers & Memes", "Stickers & Mèmes", "stickers", 19, colorHex = "#E879F9"),
        CategoryItem("marketing", "التسويق الرقمي", "Digital Marketing & SEO", "Marketing Digital", "marketing", 20, colorHex = "#F97316"),
        CategoryItem("languages", "تعلم اللغات", "Language Learning", "Langues", "languages", 21, colorHex = "#0284C7"),
        CategoryItem("startups", "ريادة الأعمال", "Startups & Business", "Startups & Business", "startups", 22, colorHex = "#4F46E5"),
        CategoryItem("science", "العلوم والفضاء", "Science & Space", "Sciences & Espace", "science", 23, colorHex = "#7C3AED"),
        CategoryItem("apps", "التطبيقات والروابط", "Apps & Tools", "Applications & Outils", "apps", 24, colorHex = "#2563EB"),
        CategoryItem("entertainment", "الترفيه والموسيقى", "Entertainment & Music", "Divertissement", "entertainment", 25, colorHex = "#DB2777"),
        CategoryItem("general", "مجتمعات عامة", "General Communities", "Communautés Générales", "general", 26, colorHex = "#475569"),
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

    val rawType = safeString("type")
    GroupItem(
      id = id,
      name = name,
      shortDescription = safeString("shortDescription") ?: "",
      fullDescription = safeString("fullDescription") ?: safeString("shortDescription") ?: "",
      memberCount = safeInt("memberCount", 0),
      joinCount = safeInt("joinCount", 0),
      type = PostType.fromId(rawType),
      typeMissing = rawType.isNullOrBlank(),
      platform = GroupPlatform.fromId(safeString("platform")),
      categoryId = safeString("categoryId") ?: "general",
      inviteUrl = safeString("inviteUrl") ?: "",
      inviteUrlNormalized = safeString("inviteUrlNormalized") ?: "",
      imageUrl = safeString("imageUrl")?.takeIf { it.isNotBlank() },
      coverData = safeString("coverData")?.takeIf { it.isNotBlank() },
      coverUrl = safeString("coverUrl")?.takeIf { it.isNotBlank() },
      rejectionReason = safeString("rejectionReason")?.takeIf { it.isNotBlank() },
      ownerNote = safeString("ownerNote")?.takeIf { it.isNotBlank() },
      status = GroupStatus.fromId(safeString("status")),
      isVisible = safeBoolean("isVisible", true),
      isVerified = safeBoolean("isVerified", false),
      isFeatured = safeBoolean("isFeatured", false),
      isNew = isRecent,
      createdAtMillis = millis,
      createdAtLabel = formattedDate,
      groupLanguage = safeString("language") ?: "ar",
      country = safeString("country") ?: "INTL",
      tags = rawTags.take(3),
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
      createdAtMillis = millis,
      groupName = safeString("groupName") ?: "",
    )
  }.getOrNull()

private fun DocumentSnapshot.toGroupReviewReport(): GroupReviewReport? =
  runCatching {
    val reviewId = safeString("reviewId")?.takeIf { it.isNotBlank() } ?: return@runCatching null
    val millis = safeTimestampMillis("createdAt")
    val formattedDate = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date(millis))
    GroupReviewReport(
      id = id,
      reviewId = reviewId,
      groupId = safeString("groupId") ?: "",
      groupName = safeString("groupName") ?: "",
      reviewerUid = safeString("reviewerUid") ?: "",
      reviewComment = safeString("reviewComment") ?: "",
      reviewRating = safeInt("reviewRating", 0),
      reporterUid = safeString("reporterUid") ?: "",
      reason = safeString("reason") ?: "",
      status = safeString("status") ?: "open",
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
      colorHex = safeString("colorHex")?.takeIf { it.startsWith("#") } ?: "#3B82F6",
      parentId = safeString("parentId") ?: "",
    )
  }.getOrNull()

private fun DocumentSnapshot.toCategorySuggestion(): CategorySuggestion? =
  runCatching {
    val nameAr = safeString("nameAr") ?: ""
    val nameEn = safeString("nameEn") ?: ""
    if (nameAr.isBlank() && nameEn.isBlank()) return@runCatching null
    val millis = safeTimestampMillis("createdAt")
    val formattedDate = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date(millis))
    CategorySuggestion(
      id = id,
      nameAr = nameAr.ifBlank { nameEn },
      nameEn = nameEn.ifBlank { nameAr },
      nameFr = safeString("nameFr") ?: nameEn.ifBlank { nameAr },
      parentId = safeString("parentId") ?: "",
      iconKey = safeString("iconKey") ?: "general",
      colorHex = safeString("colorHex")?.takeIf { it.startsWith("#") } ?: "#3B82F6",
      suggestedBy = safeString("suggestedBy") ?: "",
      status = safeString("status") ?: "pending",
      createdAtLabel = formattedDate,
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
