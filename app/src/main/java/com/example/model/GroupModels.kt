package com.example.model

import androidx.compose.runtime.Immutable
import com.example.i18n.AppLanguage
import com.example.i18n.AppStrings

enum class GroupPlatform(val id: String) {
  WHATSAPP("whatsapp"),
  TELEGRAM("telegram");

  companion object {
    fun fromId(id: String): GroupPlatform =
      entries.firstOrNull { it.id == id } ?: TELEGRAM
  }
}

enum class PlatformFilter {
  ALL,
  WHATSAPP,
  TELEGRAM,
}

enum class GroupCategory(val id: String) {
  GAMES("games"),
  APPS("apps"),
  MOVIES("movies"),
  ANIME("anime"),
  TECH("tech"),
  GENERAL("general"),
  ENTERTAINMENT("entertainment"),
  SPORTS("sports");

  fun localizedLabel(strings: AppStrings): String =
    when (this) {
      GAMES -> strings.catGames
      APPS -> strings.catApps
      MOVIES -> strings.catMovies
      ANIME -> strings.catAnime
      TECH -> strings.catTech
      GENERAL -> strings.catGeneral
      ENTERTAINMENT -> strings.catEntertainment
      SPORTS -> strings.catSports
    }

  companion object {
    fun fromId(id: String): GroupCategory =
      entries.firstOrNull { it.id == id } ?: GENERAL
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
data class GroupItem(
  val id: String,
  val name: String,
  val shortDescription: String,
  val fullDescription: String,
  val memberCount: Int,
  val platform: GroupPlatform,
  val category: GroupCategory,
  val inviteUrl: String,
  val isVerified: Boolean,
  val isNew: Boolean,
  val isFavorite: Boolean,
  val createdAt: String,
  val groupLanguage: String,
  val tags: List<String>,
  val avatarKey: String,
  val customImageUri: String? = null,
)

@Immutable
data class AlertNotification(
  val id: String,
  val groupId: String,
  val title: String,
  val body: String,
  val timeLabel: String,
  val isUnread: Boolean,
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
)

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
  return when (language) {
    AppLanguage.ARABIC -> "$compact $memberUnit"
    AppLanguage.ENGLISH -> "$compact $memberUnit"
    AppLanguage.FRENCH -> "$compact $memberUnit"
  }
}
