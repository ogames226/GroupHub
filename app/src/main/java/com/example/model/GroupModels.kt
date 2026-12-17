package com.example.model

import androidx.compose.runtime.Immutable
import com.example.i18n.AppLanguage
import com.example.i18n.AppStrings

enum class PostType(val id: String) {
  GROUP("group"),
  CHANNEL("channel");

  fun localizedLabel(strings: AppStrings): String =
    when (this) {
      GROUP -> strings.postTypeGroup
      CHANNEL -> strings.postTypeChannel
    }

  companion object {
    fun fromId(id: String?): PostType =
      entries.firstOrNull { it.id.equals(id, ignoreCase = true) } ?: GROUP
  }
}

enum class PostTypeFilter {
  ALL,
  GROUPS,
  CHANNELS,
}

enum class GroupPlatform(val id: String) {
  WHATSAPP("whatsapp"),
  TELEGRAM("telegram");

  companion object {
    fun fromId(id: String?): GroupPlatform =
      entries.firstOrNull { it.id.equals(id, ignoreCase = true) } ?: TELEGRAM
  }
}

enum class PlatformFilter {
  ALL,
  WHATSAPP,
  TELEGRAM,
}

enum class GroupStatus(val id: String) {
  PENDING("pending"),
  APPROVED("approved"),
  REJECTED("rejected");

  companion object {
    fun fromId(id: String?): GroupStatus =
      entries.firstOrNull { it.id.equals(id, ignoreCase = true) } ?: APPROVED
  }
}

enum class SortOption(val id: String) {
  NEWEST("newest"),
  MOST_JOINED("most_joined"),
  MOST_MEMBERS("most_members"),
  TOP_RATED("top_rated");

  fun localizedLabel(strings: AppStrings): String =
    when (this) {
      NEWEST -> strings.sortNewest
      MOST_JOINED -> strings.sortMostJoined
      MOST_MEMBERS -> strings.sortMostMembers
      TOP_RATED -> strings.sortTopRated
    }
}

enum class ReportReason(val id: String) {
  BROKEN_LINK("broken_link"),
  SPAM("spam"),
  SCAM("scam"),
  INAPPROPRIATE_CONTENT("inappropriate_content"),
  WRONG_CATEGORY("wrong_category"),
  WRONG_TYPE("wrong_type"),
  OTHER("other");

  fun localizedLabel(strings: AppStrings): String =
    when (this) {
      BROKEN_LINK -> strings.reportReasonBrokenLink
      SPAM -> strings.reportReasonSpam
      SCAM -> strings.reportReasonScam
      INAPPROPRIATE_CONTENT -> strings.reportReasonInappropriate
      WRONG_CATEGORY -> strings.reportReasonWrongCategory
      WRONG_TYPE -> strings.reportReasonWrongType
      OTHER -> strings.reportReasonOther
    }

  companion object {
    fun fromId(id: String?): ReportReason =
      entries.firstOrNull { it.id == id } ?: OTHER
  }
}

enum class NotificationMode(val id: String) {
  ALL("all"),
  FEATURED("featured"),
  SILENT("silent");

  companion object {
    fun fromId(id: String): NotificationMode =
      entries.firstOrNull { it.id == id } ?: ALL
  }
}

enum class NotificationTone(val id: String) {
  PULSE("pulse"),
  AURORA("aurora"),
  CHIME("chime");

  fun localizedLabel(strings: AppStrings): String =
    when (this) {
      PULSE -> strings.tonePulse
      AURORA -> strings.toneAurora
      CHIME -> strings.toneChime
    }

  companion object {
    fun fromId(id: String): NotificationTone =
      entries.firstOrNull { it.id == id } ?: PULSE
  }
}

@Immutable
data class CategoryItem(
  val id: String,
  val nameAr: String,
  val nameEn: String,
  val nameFr: String,
  val iconKey: String,
  val order: Int,
  val isVisible: Boolean = true,
  val colorHex: String = "#3B82F6",
  val parentId: String = "",
) {
  fun localizedName(language: AppLanguage): String =
    when (language) {
      AppLanguage.ARABIC -> nameAr.ifBlank { nameEn }
      AppLanguage.ENGLISH -> nameEn.ifBlank { nameAr }
      AppLanguage.FRENCH -> nameFr.ifBlank { nameEn.ifBlank { nameAr } }
    }
}

@Immutable
data class CategorySuggestion(
  val id: String,
  val nameAr: String,
  val nameEn: String,
  val nameFr: String,
  val parentId: String = "",
  val iconKey: String = "general",
  val colorHex: String = "#3B82F6",
  val suggestedBy: String = "",
  val status: String = "pending",
  val createdAtLabel: String = "",
)

@Immutable
data class GroupItem(
  val id: String,
  val name: String,
  val shortDescription: String,
  val fullDescription: String,
  val memberCount: Int,
  val joinCount: Int,
  val type: PostType = PostType.GROUP,
  val typeMissing: Boolean = false,
  val platform: GroupPlatform,
  val categoryId: String,
  val inviteUrl: String,
  val inviteUrlNormalized: String = "",
  val imageUrl: String? = null,
  val coverData: String? = null,
  val coverUrl: String? = null,
  val rejectionReason: String? = null,
  val ownerNote: String? = null,
  val status: GroupStatus = GroupStatus.APPROVED,
  val isVisible: Boolean = true,
  val isVerified: Boolean = false,
  val isFeatured: Boolean = false,
  val isNew: Boolean = false,
  val isFavorite: Boolean = false,
  val createdAtMillis: Long = 0L,
  val createdAtLabel: String = "",
  val groupLanguage: String = "ar",
  val country: String = "INTL",
  val tags: List<String> = emptyList(),
  val createdBy: String = "",
  val customIconKey: String = "",
  val aiSafetyScore: Int = 100,
  val aiSummary: String = "",
  val ratingSum: Int = 0,
  val ratingCount: Int = 0,
  val folderName: String = "DEFAULT",
) {
  val ratingAverage: Double
    get() = if (ratingCount > 0) ratingSum.toDouble() / ratingCount else 0.0

  val effectiveIconKey: String
    get() = customIconKey.takeIf { it.isNotBlank() } ?: categoryId

  val effectiveCoverUrl: String?
    get() =
      coverData?.takeIf { it.isNotBlank() }
        ?: coverUrl?.takeIf { it.isNotBlank() && it.startsWith("https://", ignoreCase = true) }
        ?: imageUrl?.takeIf { it.isNotBlank() }

  val activityPulse: ActivityPulseType?
    get() =
      when {
        joinCount >= 15 || isFeatured -> ActivityPulseType.TRENDING_TODAY
        ratingCount >= 2 && ratingAverage >= 4.0 -> ActivityPulseType.HIGH_ENGAGEMENT
        isVerified || aiSafetyScore >= 85 -> ActivityPulseType.LINK_CHECKED
        else -> null
      }
}

enum class ActivityPulseType {
  TRENDING_TODAY,
  HIGH_ENGAGEMENT,
  LINK_CHECKED,
}

enum class ReviewSortOption {
  NEWEST,
  HIGHEST;

  fun localizedLabel(strings: AppStrings): String =
    when (this) {
      NEWEST -> strings.sortReviewsNewest
      HIGHEST -> strings.sortReviewsHighest
    }
}

@Immutable
data class GroupReview(
  val id: String,
  val groupId: String,
  val reviewerUid: String,
  val rating: Int,
  val feedbackChips: List<String>,
  val comment: String,
  val createdAtLabel: String,
  val createdAtMillis: Long = 0L,
  val groupName: String = "",
)

@Immutable
data class GroupReviewReport(
  val id: String,
  val reviewId: String,
  val groupId: String,
  val groupName: String = "",
  val reviewerUid: String = "",
  val reviewComment: String = "",
  val reviewRating: Int = 0,
  val reporterUid: String = "",
  val reason: String = "",
  val status: String = "open",
  val createdAtLabel: String = "",
)

@Immutable
data class AiAutofillResult(
  val type: PostType = PostType.GROUP,
  val platform: GroupPlatform,
  val categoryId: String,
  val iconKey: String,
  val shortDescription: String,
  val fullDescription: String,
  val tags: List<String>,
  val detectedLanguage: String,
  val usedCloudAi: Boolean = false,
)

@Immutable
data class AiToneOption(
  val toneId: String, // formal, friendly, engaging
  val shortDescription: String,
  val fullDescription: String,
  val usedCloudAi: Boolean = false,
)

@Immutable
data class AiSmartSearchResult(
  val cleanQuery: String,
  val typeFilter: PostTypeFilter = PostTypeFilter.ALL,
  val platformFilter: PlatformFilter = PlatformFilter.ALL,
  val categoryId: String? = null,
  val languageFilter: String = "ALL",
  val summary: String = "",
  val usedCloudAi: Boolean = false,
)

@Immutable
data class LinkImportResult(
  val title: String,
  val description: String,
  val imageUrl: String?,
  val coverData: String?,
  val detectedType: PostType?,
  val detectedPlatform: GroupPlatform?,
)

@Immutable
data class AiDiscoveryMatch(
  val group: GroupItem,
  val reason: String,
  val matchScore: Int,
)

@Immutable
data class AiSafetyResult(
  val safetyScore: Int,
  val summary: String,
  val warnings: List<String>,
  val isLikelySafe: Boolean,
  val usedCloudAi: Boolean = false,
)

@Immutable
data class SharedLinkPayload(
  val inviteUrl: String,
  val suggestedTitle: String = "",
)

@Immutable
data class SubmitGroupResult(
  val groupId: String,
  val autoApproved: Boolean,
  val safetyScore: Int,
)

sealed interface AutoPublishOutcome {
  data class PublishedImmediately(
    val groupId: String,
    val name: String,
    val postType: PostType,
    val platform: GroupPlatform,
    val safetyScore: Int,
    val categoryId: String,
    val shortDescription: String,
  ) : AutoPublishOutcome

  data class QueuedForReview(
    val groupId: String,
    val name: String,
    val safetyScore: Int,
    val warnings: List<String>,
  ) : AutoPublishOutcome

  data class AlreadyExists(
    val existingGroup: GroupItem,
  ) : AutoPublishOutcome

  data class InvalidOrFailed(
    val message: String,
  ) : AutoPublishOutcome
}

enum class ContributorLevel(val minPoints: Int) {
  BEGINNER(0),
  EXPLORER(3),
  AMBASSADOR(10);

  companion object {
    fun fromStats(submissions: Int, reviews: Int, reports: Int): Pair<ContributorLevel, Int> {
      val points = submissions * 3 + reviews * 2 + reports
      val level =
        when {
          points >= AMBASSADOR.minPoints -> AMBASSADOR
          points >= EXPLORER.minPoints -> EXPLORER
          else -> BEGINNER
        }
      return level to points
    }
  }
}

@Immutable
data class AnnouncementItem(
  val id: String,
  val title: String,
  val body: String,
  val targetGroupId: String? = null,
  val isVisible: Boolean = true,
  val createdAtMillis: Long = 0L,
  val timeLabel: String = "",
  val isUnread: Boolean = true,
)

@Immutable
data class GroupReport(
  val id: String,
  val groupId: String,
  val groupName: String,
  val reporterUid: String,
  val reason: ReportReason,
  val note: String,
  val status: String, // open, dismissed, resolved
  val createdAtLabel: String,
)

@Immutable
data class GroupedPostReports(
  val groupId: String,
  val groupName: String,
  val reports: List<GroupReport>,
) {
  val openCount: Int
    get() = reports.count { it.status == "open" }
  val totalCount: Int
    get() = reports.size
}

@Immutable
data class AuthState(
  val uid: String? = null,
  val email: String? = null,
  val isAnonymous: Boolean = true,
  val isAdmin: Boolean = false,
  val isAuthLoading: Boolean = true,
  val authError: String? = null,
)

@Immutable
data class AdminDashboardStats(
  val totalGroups: Int = 0,
  val pendingSubmissions: Int = 0,
  val openReports: Int = 0,
  val openReviewReports: Int = 0,
  val pendingCategorySuggestions: Int = 0,
  val totalJoinClicks: Long = 0L,
)

@Immutable
data class PublishDraft(
  val typeId: String = PostType.GROUP.id,
  val inviteUrl: String = "",
  val name: String = "",
  val shortDescription: String = "",
  val fullDescription: String = "",
  val platformId: String = GroupPlatform.TELEGRAM.id,
  val categoryId: String = "",
  val groupLanguage: String = "ar",
  val country: String = "INTL",
  val tags: String = "",
  val memberCount: String = "",
  val coverUrl: String = "",
  val coverData: String = "",
  val customIconKey: String = "",
) {
  val hasContent: Boolean
    get() =
      inviteUrl.isNotBlank() ||
        name.isNotBlank() ||
        shortDescription.isNotBlank() ||
        fullDescription.isNotBlank() ||
        tags.isNotBlank() ||
        coverUrl.isNotBlank() ||
        coverData.isNotBlank()
}

@Immutable
data class RemindLaterEntry(
  val groupId: String,
  val name: String,
  val typeId: String = PostType.GROUP.id,
  val platformId: String = GroupPlatform.TELEGRAM.id,
  val categoryId: String = "general",
  val coverUrl: String? = null,
  val inviteUrl: String = "",
  val savedAtMillis: Long = 0L,
)

@Immutable
data class UserPreferences(
  val darkMode: Boolean = true,
  val language: AppLanguage = AppLanguage.ARABIC,
  val groupNotificationsEnabled: Boolean = true,
  val featuredNotificationsOnly: Boolean = false,
  val notificationMode: NotificationMode = NotificationMode.ALL,
  val notificationTone: NotificationTone = NotificationTone.PULSE,
  val safeLinkCheckEnabled: Boolean = true,
  val hideModeratorBadge: Boolean = false,
  val readAnnouncementIds: Set<String> = emptySet(),
  val favoriteFolders: Set<String> = emptySet(),
  val searchHistory: List<String> = emptyList(),
  val isGridView: Boolean = false,
  val publishDraft: PublishDraft = PublishDraft(),
  val remindLaterItems: List<RemindLaterEntry> = emptyList(),
  val aiQuotaDate: String = "",
  val aiCallsUsedToday: Int = 0,
  val submittedGroupsCount: Int = 0,
  val reviewsPostedCount: Int = 0,
  val validReportsCount: Int = 0,
  val manualOfflineMode: Boolean = false,
  val lastSuccessfulSyncMillis: Long = 0L,
  val localDisplayName: String = "",
) {
  companion object {
    const val DAILY_AI_LIMIT = 15
  }
}

sealed interface AsyncState<out T> {
  data object Loading : AsyncState<Nothing>
  data class Success<T>(val data: T) : AsyncState<T>
  data class Error(val message: String) : AsyncState<Nothing>
}

object CountryOptions {
  val codes: List<String> = listOf("ALL", "SA", "EG", "MA", "DZ", "AE", "IQ", "JO", "KW", "INTL")

  fun label(code: String, strings: AppStrings): String =
    when (code) {
      "ALL" -> strings.filterAll
      "SA" -> strings.countrySa
      "EG" -> strings.countryEg
      "MA" -> strings.countryMa
      "DZ" -> strings.countryDz
      "AE" -> strings.countryAe
      "IQ" -> strings.countryIq
      "JO" -> strings.countryJo
      "KW" -> strings.countryKw
      "INTL" -> strings.countryIntl
      else -> code
    }
}

object LanguageFilterOptions {
  val codes: List<String> = listOf("ALL", "ar", "en", "fr")

  fun label(code: String, strings: AppStrings): String =
    when (code) {
      "ALL" -> strings.filterAll
      "ar" -> "العربية"
      "en" -> "English"
      "fr" -> "Français"
      else -> code
    }
}

fun formatMemberCount(count: Int, language: AppLanguage, memberUnit: String): String {
  val compact =
    when {
      count >= 1_000_000 -> {
        val m = count / 100_000 / 10.0
        if (m % 1.0 == 0.0) "${m.toInt()}M" else "${m}M"
      }
      count >= 1_000 -> "${count / 1_000}K"
      else -> "$count"
    }
  return "$compact $memberUnit"
}

fun formatPostCount(
  count: Int,
  type: PostType,
  language: AppLanguage,
  strings: AppStrings,
): String {
  val unit = if (type == PostType.CHANNEL) strings.subscribersUnit else strings.memberUnit
  return formatMemberCount(count, language, unit)
}
