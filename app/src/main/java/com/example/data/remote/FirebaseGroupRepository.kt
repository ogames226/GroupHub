package com.example.data.remote

import android.util.Log
import com.example.model.AnnouncementItem
import com.example.model.AuthState
import com.example.model.CategoryItem
import com.example.model.GroupItem
import com.example.model.GroupPlatform
import com.example.model.GroupReport
import com.example.model.GroupStatus
import com.example.model.ReportReason
import com.example.model.SortOption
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
class NotAdminException : Exception("Not an authorized admin")

class FirebaseGroupRepository {
  private val auth: FirebaseAuth = Firebase.auth
  private val db: FirebaseFirestore = Firebase.firestore.apply {
    try {
      firestoreSettings =
        FirebaseFirestoreSettings.Builder()
          .setLocalCacheSettings(
            PersistentCacheSettings.newBuilder().build()
          )
          .build()
    } catch (_: IllegalStateException) {
      // Firestore settings already initialized
    }
  }

  private val groupsCol = db.collection("groups")
  private val categoriesCol = db.collection("categories")
  private val reportsCol = db.collection("reports")
  private val announcementsCol = db.collection("announcements")
  private val adminsCol = db.collection("admins")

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
      }
    auth.addAuthStateListener(listener)
    awaitClose { auth.removeAuthStateListener(listener) }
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
            close(error)
            return@addSnapshotListener
          }
          if (snapshot != null) {
            trySend(snapshot.documents.mapNotNull { it.toCategoryItem() })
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
        CategoryItem("games", "ألعاب", "Games", "Jeux", "games", 1),
        CategoryItem("apps", "تطبيقات", "Apps", "Applications", "apps", 2),
        CategoryItem("movies", "أفلام", "Movies", "Films", "movies", 3),
        CategoryItem("series", "مسلسلات", "Series", "Séries", "series", 4),
        CategoryItem("anime", "أنمي", "Anime", "Anime", "anime", 5),
        CategoryItem("tech", "تقنية", "Tech", "Tech", "tech", 6),
        CategoryItem("programming", "برمجة", "Programming", "Programmation", "programming", 7),
        CategoryItem("education", "تعليم", "Education", "Éducation", "education", 8),
        CategoryItem("jobs", "وظائف", "Jobs", "Emplois", "jobs", 9),
        CategoryItem("sports", "رياضة", "Sports", "Sport", "sports", 10),
        CategoryItem("news", "أخبار", "News", "Actualités", "news", 11),
        CategoryItem("business", "أعمال", "Business", "Business", "business", 12),
        CategoryItem("shopping", "تسوق", "Shopping", "Shopping", "shopping", 13),
        CategoryItem("cars", "سيارات", "Cars", "Voitures", "cars", 14),
        CategoryItem("travel", "سفر", "Travel", "Voyage", "travel", 15),
        CategoryItem("cooking", "طبخ", "Cooking", "Cuisine", "cooking", 16),
        CategoryItem("health", "صحة", "Health", "Santé", "health", 17),
        CategoryItem("design", "تصميم", "Design", "Design", "design", 18),
        CategoryItem("religion", "دين", "Religion", "Religion", "religion", 19),
        CategoryItem("general", "عام", "General", "Général", "general", 20),
        CategoryItem("entertainment", "ترفيه", "Entertainment", "Divertissement", "entertainment", 21),
      )
  }
}

private fun DocumentSnapshot.toGroupItem(): GroupItem? {
  val name = getString("name") ?: return null
  val ts = getTimestamp("createdAt")
  val millis = ts?.toDate()?.time ?: System.currentTimeMillis()
  val formattedDate =
    SimpleDateFormat("yyyy-MM-dd", Locale.US).format(ts?.toDate() ?: Date(millis))
  val isRecent = (System.currentTimeMillis() - millis) < 7L * 24 * 60 * 60 * 1000
  val rawTags = (get("tags") as? List<*>)?.mapNotNull { it as? String } ?: emptyList()

  return GroupItem(
    id = id,
    name = name,
    shortDescription = getString("shortDescription") ?: "",
    fullDescription = getString("fullDescription") ?: getString("shortDescription") ?: "",
    memberCount = (get("memberCount") as? Number)?.toInt() ?: 0,
    joinCount = (get("joinCount") as? Number)?.toInt() ?: 0,
    platform = GroupPlatform.fromId(getString("platform")),
    categoryId = getString("categoryId") ?: "general",
    inviteUrl = getString("inviteUrl") ?: "",
    inviteUrlNormalized = getString("inviteUrlNormalized") ?: "",
    imageUrl = getString("imageUrl")?.takeIf { it.isNotBlank() },
    status = GroupStatus.fromId(getString("status")),
    isVisible = getBoolean("isVisible") ?: true,
    isVerified = getBoolean("isVerified") ?: false,
    isFeatured = getBoolean("isFeatured") ?: false,
    isNew = isRecent,
    createdAtMillis = millis,
    createdAtLabel = formattedDate,
    groupLanguage = getString("language") ?: "ar",
    country = getString("country") ?: "INTL",
    tags = rawTags,
    createdBy = getString("createdBy") ?: "",
  )
}

private fun DocumentSnapshot.toCategoryItem(): CategoryItem? {
  val nameEn = getString("nameEn") ?: return null
  return CategoryItem(
    id = id,
    nameAr = getString("nameAr") ?: nameEn,
    nameEn = nameEn,
    nameFr = getString("nameFr") ?: nameEn,
    iconKey = getString("iconKey") ?: "general",
    order = (get("order") as? Number)?.toInt() ?: 0,
    isVisible = getBoolean("isVisible") ?: true,
  )
}

private fun DocumentSnapshot.toAnnouncementItem(readIds: Set<String>): AnnouncementItem? {
  val title = getString("title") ?: return null
  val ts: Timestamp? = getTimestamp("createdAt")
  val millis = ts?.toDate()?.time ?: System.currentTimeMillis()
  val formattedDate =
    SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).format(ts?.toDate() ?: Date(millis))
  return AnnouncementItem(
    id = id,
    title = title,
    body = getString("body") ?: "",
    targetGroupId = getString("targetGroupId")?.takeIf { it.isNotBlank() },
    isVisible = getBoolean("isVisible") ?: true,
    createdAtMillis = millis,
    timeLabel = formattedDate,
    isUnread = id !in readIds,
  )
}

private fun DocumentSnapshot.toGroupReport(): GroupReport? {
  val groupId = getString("groupId") ?: return null
  val ts = getTimestamp("createdAt")
  val formattedDate =
    SimpleDateFormat("yyyy-MM-dd", Locale.US).format(ts?.toDate() ?: Date())
  return GroupReport(
    id = id,
    groupId = groupId,
    groupName = getString("groupName") ?: groupId,
    reporterUid = getString("reporterUid") ?: "",
    reason = ReportReason.fromId(getString("reason")),
    note = getString("note") ?: "",
    status = getString("status") ?: "open",
    createdAtLabel = formattedDate,
  )
}

suspend fun <T> Task<T>.awaitResult(): T =
  suspendCancellableCoroutine { cont ->
    addOnSuccessListener { res ->
      if (cont.isActive) cont.resume(res)
    }
    addOnFailureListener { err ->
      if (cont.isActive) cont.resumeWithException(err)
    }
  }
