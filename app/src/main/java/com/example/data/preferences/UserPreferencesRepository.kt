package com.example.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.i18n.AppLanguage
import com.example.model.NotificationMode
import com.example.model.NotificationTone
import com.example.model.UserPreferences
import java.io.IOException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "grouphub_prefs")

class UserPreferencesRepository(private val context: Context) {
  private object Keys {
    val DARK_MODE = booleanPreferencesKey("dark_mode")
    val LANGUAGE = stringPreferencesKey("language")
    val GROUP_NOTIFICATIONS = booleanPreferencesKey("group_notifications")
    val FEATURED_NOTIFICATIONS_ONLY = booleanPreferencesKey("featured_notifications_only")
    val NOTIFICATION_MODE = stringPreferencesKey("notification_mode")
    val NOTIFICATION_TONE = stringPreferencesKey("notification_tone")
    val SAFE_LINK_CHECK = booleanPreferencesKey("safe_link_check")
    val HIDE_MODERATOR_BADGE = booleanPreferencesKey("hide_moderator_badge")
    val READ_ANNOUNCEMENTS = stringSetPreferencesKey("read_announcement_ids")
    val FAVORITE_FOLDERS = stringSetPreferencesKey("favorite_folders")
    val SUBMITTED_COUNT = intPreferencesKey("submitted_groups_count")
    val REVIEWS_COUNT = intPreferencesKey("reviews_posted_count")
    val REPORTS_COUNT = intPreferencesKey("valid_reports_count")
  }

  val preferencesFlow: Flow<UserPreferences> =
    context.dataStore.data
      .catch { exception ->
        if (exception is IOException) {
          emit(emptyPreferences())
        } else {
          throw exception
        }
      }
      .map { prefs ->
      UserPreferences(
        darkMode = prefs[Keys.DARK_MODE] ?: true,
        language = AppLanguage.fromCode(prefs[Keys.LANGUAGE]),
        groupNotificationsEnabled = prefs[Keys.GROUP_NOTIFICATIONS] ?: true,
        featuredNotificationsOnly = prefs[Keys.FEATURED_NOTIFICATIONS_ONLY] ?: false,
        notificationMode = NotificationMode.fromId(prefs[Keys.NOTIFICATION_MODE] ?: "all"),
        notificationTone = NotificationTone.fromId(prefs[Keys.NOTIFICATION_TONE] ?: "pulse"),
        safeLinkCheckEnabled = prefs[Keys.SAFE_LINK_CHECK] ?: true,
        hideModeratorBadge = prefs[Keys.HIDE_MODERATOR_BADGE] ?: false,
        readAnnouncementIds = prefs[Keys.READ_ANNOUNCEMENTS] ?: emptySet(),
        favoriteFolders = prefs[Keys.FAVORITE_FOLDERS] ?: emptySet(),
        submittedGroupsCount = prefs[Keys.SUBMITTED_COUNT] ?: 0,
        reviewsPostedCount = prefs[Keys.REVIEWS_COUNT] ?: 0,
        validReportsCount = prefs[Keys.REPORTS_COUNT] ?: 0,
      )
    }

  suspend fun setDarkMode(enabled: Boolean) {
    context.dataStore.edit { it[Keys.DARK_MODE] = enabled }
  }

  suspend fun setLanguage(language: AppLanguage) {
    context.dataStore.edit { it[Keys.LANGUAGE] = language.code }
  }

  suspend fun setGroupNotifications(enabled: Boolean) {
    context.dataStore.edit { it[Keys.GROUP_NOTIFICATIONS] = enabled }
  }

  suspend fun setFeaturedNotificationsOnly(enabled: Boolean) {
    context.dataStore.edit { it[Keys.FEATURED_NOTIFICATIONS_ONLY] = enabled }
  }

  suspend fun setNotificationMode(mode: NotificationMode) {
    context.dataStore.edit { it[Keys.NOTIFICATION_MODE] = mode.id }
  }

  suspend fun setNotificationTone(tone: NotificationTone) {
    context.dataStore.edit { it[Keys.NOTIFICATION_TONE] = tone.id }
  }

  suspend fun setSafeLinkCheck(enabled: Boolean) {
    context.dataStore.edit { it[Keys.SAFE_LINK_CHECK] = enabled }
  }

  suspend fun setHideModeratorBadge(enabled: Boolean) {
    context.dataStore.edit { it[Keys.HIDE_MODERATOR_BADGE] = enabled }
  }

  suspend fun markAnnouncementRead(id: String) {
    context.dataStore.edit { prefs ->
      val current = prefs[Keys.READ_ANNOUNCEMENTS] ?: emptySet()
      prefs[Keys.READ_ANNOUNCEMENTS] = current + id
    }
  }

  suspend fun markAllAnnouncementsRead(ids: Collection<String>) {
    context.dataStore.edit { prefs ->
      val current = prefs[Keys.READ_ANNOUNCEMENTS] ?: emptySet()
      prefs[Keys.READ_ANNOUNCEMENTS] = current + ids
    }
  }

  suspend fun addFavoriteFolder(folderName: String) {
    val clean = folderName.trim().take(28)
    if (clean.isEmpty()) return
    context.dataStore.edit { prefs ->
      val current = prefs[Keys.FAVORITE_FOLDERS] ?: emptySet()
      prefs[Keys.FAVORITE_FOLDERS] = current + clean
    }
  }

  suspend fun removeFavoriteFolder(folderName: String) {
    context.dataStore.edit { prefs ->
      val current = prefs[Keys.FAVORITE_FOLDERS] ?: emptySet()
      prefs[Keys.FAVORITE_FOLDERS] = current - folderName
    }
  }

  suspend fun incrementSubmissionsCount() {
    context.dataStore.edit { prefs ->
      prefs[Keys.SUBMITTED_COUNT] = (prefs[Keys.SUBMITTED_COUNT] ?: 0) + 1
    }
  }

  suspend fun incrementReviewsCount() {
    context.dataStore.edit { prefs ->
      prefs[Keys.REVIEWS_COUNT] = (prefs[Keys.REVIEWS_COUNT] ?: 0) + 1
    }
  }

  suspend fun incrementReportsCount() {
    context.dataStore.edit { prefs ->
      prefs[Keys.REPORTS_COUNT] = (prefs[Keys.REPORTS_COUNT] ?: 0) + 1
    }
  }
}
