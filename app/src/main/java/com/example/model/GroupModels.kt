package com.example.model

import androidx.compose.runtime.Immutable
import com.example.i18n.AppLanguage
import com.example.i18n.AppStrings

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
  MOST_MEMBERS("most_members");

  fun localizedLabel(strings: AppStrings): String =
    when (this) {
      NEWEST -> strings.sortNewest
      MOST_JOINED -> strings.sortMostJoined
      MOST_MEMBERS -> strings.sortMostMembers
    }
}

enum class ReportReason(val id: String) {
  BROKEN_LINK("broken_link"),
  SPAM("spam"),
  SCAM("scam"),
  INAPPROPRIATE_CONTENT("inappropriate_content"),
  WRONG_CATEGORY("wrong_category"),
  OTHER("other");

  fun localizedLabel(strings: AppStrings): String =
    when (this) {
      BROKEN_LINK -> strings.reportReasonBrokenLink
      SPAM -> strings.reportReasonSpam
      SCAM -> strings.reportReasonScam
      INAPPROPRIATE_CONTENT -> strings.reportReasonInappropriate
      WRONG_CATEGORY -> strings.reportReasonWrongCategory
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
) {
  fun localizedName(language: AppLanguage): String =
    when (language) {
      AppLanguage.ARABIC -> nameAr.ifBlank { nameEn }
      AppLanguage.ENGLISH -> nameEn.ifBlank { nameAr }
      AppLanguage.FRENCH -> nameFr.ifBlank { nameEn.ifBlank { nameAr } }
    }
}

@Immutable
data class GroupItem(
  val id: String,
  val name: String,
  val shortDescription: String,
  val fullDescription: String,
  val memberCount: Int,
  val joinCount: Int,
  val platform: GroupPlatform,
  val categoryId: String,
  val inviteUrl: String,
  val inviteUrlNormalized: String = "",
  val imageUrl: String? = null,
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

@Immutable
data class GroupReview(
  val id: String,
  val groupId: String,
  val reviewerUid: String,
  val rating: Int,
  val feedbackChips: List<String>,
  val comment: String,
  val createdAtLabel: String,
)

@Immutable
data class AiAutofillResult(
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
  val totalJoinClicks: Long = 0L,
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
  val submittedGroupsCount: Int = 0,
  val reviewsPostedCount: Int = 0,
  val validReportsCount: Int = 0,
)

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
