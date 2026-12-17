package com.example.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.i18n.AppLanguage
import com.example.model.GroupItem
import com.example.model.GroupPlatform
import com.example.model.NotificationMode
import com.example.model.NotificationTone
import com.example.model.PostType
import com.example.model.PublishDraft
import com.example.model.RemindLaterEntry
import com.example.model.UserPreferences
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject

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
    val SEARCH_HISTORY_JSON = stringPreferencesKey("search_history_json")
    val IS_GRID_VIEW = booleanPreferencesKey("is_grid_view")
    val PUBLISH_DRAFT_JSON = stringPreferencesKey("publish_draft_json")
    val REMIND_LATER_JSON = stringPreferencesKey("remind_later_json")
    val AI_QUOTA_DATE = stringPreferencesKey("ai_quota_date")
    val AI_CALLS_USED = intPreferencesKey("ai_calls_used_today")
    val SUBMITTED_COUNT = intPreferencesKey("submitted_groups_count")
    val REVIEWS_COUNT = intPreferencesKey("reviews_posted_count")
    val REPORTS_COUNT = intPreferencesKey("valid_reports_count")
    val MANUAL_OFFLINE_MODE = booleanPreferencesKey("manual_offline_mode")
    val LAST_SYNC_MILLIS = longPreferencesKey("last_successful_sync_millis")
    val LOCAL_DISPLAY_NAME = stringPreferencesKey("local_display_name")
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
        val today = currentDayKey()
        val storedDate = prefs[Keys.AI_QUOTA_DATE] ?: today
        val usedToday = if (storedDate == today) prefs[Keys.AI_CALLS_USED] ?: 0 else 0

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
          searchHistory = decodeSearchHistory(prefs[Keys.SEARCH_HISTORY_JSON]),
          isGridView = prefs[Keys.IS_GRID_VIEW] ?: false,
          publishDraft = decodePublishDraft(prefs[Keys.PUBLISH_DRAFT_JSON]),
          remindLaterItems = decodeRemindLater(prefs[Keys.REMIND_LATER_JSON]),
          aiQuotaDate = today,
          aiCallsUsedToday = usedToday,
          submittedGroupsCount = prefs[Keys.SUBMITTED_COUNT] ?: 0,
          reviewsPostedCount = prefs[Keys.REVIEWS_COUNT] ?: 0,
          validReportsCount = prefs[Keys.REPORTS_COUNT] ?: 0,
          manualOfflineMode = prefs[Keys.MANUAL_OFFLINE_MODE] ?: false,
          lastSuccessfulSyncMillis = prefs[Keys.LAST_SYNC_MILLIS] ?: 0L,
          localDisplayName = prefs[Keys.LOCAL_DISPLAY_NAME] ?: "",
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

  suspend fun setGridView(isGrid: Boolean) {
    context.dataStore.edit { it[Keys.IS_GRID_VIEW] = isGrid }
  }

  suspend fun tryConsumeAiQuota(): Boolean {
    val today = currentDayKey()
    var allowed = false
    context.dataStore.edit { prefs ->
      val storedDate = prefs[Keys.AI_QUOTA_DATE] ?: ""
      val currentUsed = if (storedDate == today) (prefs[Keys.AI_CALLS_USED] ?: 0) else 0
      if (currentUsed < UserPreferences.DAILY_AI_LIMIT) {
        prefs[Keys.AI_QUOTA_DATE] = today
        prefs[Keys.AI_CALLS_USED] = currentUsed + 1
        allowed = true
      } else {
        prefs[Keys.AI_QUOTA_DATE] = today
        allowed = false
      }
    }
    return allowed
  }

  suspend fun toggleRemindLater(group: GroupItem): Boolean {
    var nowSaved = false
    context.dataStore.edit { prefs ->
      val current = decodeRemindLater(prefs[Keys.REMIND_LATER_JSON]).toMutableList()
      val existingIdx = current.indexOfFirst { it.groupId == group.id }
      if (existingIdx >= 0) {
        current.removeAt(existingIdx)
        nowSaved = false
      } else {
        current.add(
          0,
          RemindLaterEntry(
            groupId = group.id,
            name = group.name,
            typeId = group.type.id,
            platformId = group.platform.id,
            categoryId = group.categoryId,
            coverUrl = group.coverUrl ?: group.imageUrl,
            inviteUrl = group.inviteUrl,
            savedAtMillis = System.currentTimeMillis(),
          ),
        )
        nowSaved = true
      }
      prefs[Keys.REMIND_LATER_JSON] = encodeRemindLater(current.take(60))
    }
    return nowSaved
  }

  suspend fun removeRemindLater(groupId: String) {
    context.dataStore.edit { prefs ->
      val current = decodeRemindLater(prefs[Keys.REMIND_LATER_JSON]).filterNot { it.groupId == groupId }
      prefs[Keys.REMIND_LATER_JSON] = encodeRemindLater(current)
    }
  }

  suspend fun addSearchHistory(query: String) {
    val clean = query.trim().take(60)
    if (clean.length < 2) return
    context.dataStore.edit { prefs ->
      val current = decodeSearchHistory(prefs[Keys.SEARCH_HISTORY_JSON]).toMutableList()
      current.removeAll { it.equals(clean, ignoreCase = true) }
      current.add(0, clean)
      prefs[Keys.SEARCH_HISTORY_JSON] = encodeSearchHistory(current.take(8))
    }
  }

  suspend fun removeSearchHistoryItem(query: String) {
    context.dataStore.edit { prefs ->
      val current = decodeSearchHistory(prefs[Keys.SEARCH_HISTORY_JSON]).filterNot { it == query }
      prefs[Keys.SEARCH_HISTORY_JSON] = encodeSearchHistory(current)
    }
  }

  suspend fun clearSearchHistory() {
    context.dataStore.edit { prefs ->
      prefs.remove(Keys.SEARCH_HISTORY_JSON)
    }
  }

  suspend fun savePublishDraft(draft: PublishDraft) {
    context.dataStore.edit { prefs ->
      if (!draft.hasContent) {
        prefs.remove(Keys.PUBLISH_DRAFT_JSON)
      } else {
        prefs[Keys.PUBLISH_DRAFT_JSON] = encodePublishDraft(draft)
      }
    }
  }

  suspend fun clearPublishDraft() {
    context.dataStore.edit { prefs ->
      prefs.remove(Keys.PUBLISH_DRAFT_JSON)
    }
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

  suspend fun setManualOfflineMode(enabled: Boolean) {
    context.dataStore.edit { it[Keys.MANUAL_OFFLINE_MODE] = enabled }
  }

  suspend fun setLastSuccessfulSyncMillis(millis: Long) {
    context.dataStore.edit { it[Keys.LAST_SYNC_MILLIS] = millis }
  }

  suspend fun setLocalDisplayName(name: String) {
    context.dataStore.edit { it[Keys.LOCAL_DISPLAY_NAME] = name.trim().take(40) }
  }

  private fun currentDayKey(): String =
    SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

  private fun decodeSearchHistory(raw: String?): List<String> {
    if (raw.isNullOrBlank()) return emptyList()
    return runCatching {
      val arr = JSONArray(raw)
      buildList {
        for (i in 0 until arr.length()) {
          val v = arr.optString(i).trim()
          if (v.isNotEmpty()) add(v)
        }
      }
    }.getOrDefault(emptyList())
  }

  private fun encodeSearchHistory(items: List<String>): String =
    JSONArray().apply { items.forEach { put(it) } }.toString()

  private fun encodePublishDraft(draft: PublishDraft): String =
    JSONObject()
      .apply {
        put("typeId", draft.typeId)
        put("inviteUrl", draft.inviteUrl)
        put("name", draft.name)
        put("shortDescription", draft.shortDescription)
        put("fullDescription", draft.fullDescription)
        put("platformId", draft.platformId)
        put("categoryId", draft.categoryId)
        put("groupLanguage", draft.groupLanguage)
        put("country", draft.country)
        put("tags", draft.tags)
        put("memberCount", draft.memberCount)
        put("coverUrl", draft.coverUrl)
        put("coverData", draft.coverData)
        put("customIconKey", draft.customIconKey)
      }
      .toString()

  private fun decodePublishDraft(raw: String?): PublishDraft {
    if (raw.isNullOrBlank()) return PublishDraft()
    return runCatching {
      val obj = JSONObject(raw)
      PublishDraft(
        typeId = obj.optString("typeId", PostType.GROUP.id),
        inviteUrl = obj.optString("inviteUrl", ""),
        name = obj.optString("name", ""),
        shortDescription = obj.optString("shortDescription", ""),
        fullDescription = obj.optString("fullDescription", ""),
        platformId = obj.optString("platformId", GroupPlatform.TELEGRAM.id),
        categoryId = obj.optString("categoryId", ""),
        groupLanguage = obj.optString("groupLanguage", "ar"),
        country = obj.optString("country", "INTL"),
        tags = obj.optString("tags", ""),
        memberCount = obj.optString("memberCount", ""),
        coverUrl = obj.optString("coverUrl", ""),
        coverData = obj.optString("coverData", ""),
        customIconKey = obj.optString("customIconKey", ""),
      )
    }.getOrDefault(PublishDraft())
  }

  private fun encodeRemindLater(items: List<RemindLaterEntry>): String =
    JSONArray()
      .apply {
        items.forEach { item ->
          put(
            JSONObject().apply {
              put("groupId", item.groupId)
              put("name", item.name)
              put("typeId", item.typeId)
              put("platformId", item.platformId)
              put("categoryId", item.categoryId)
              put("coverUrl", item.coverUrl ?: "")
              put("inviteUrl", item.inviteUrl)
              put("savedAtMillis", item.savedAtMillis)
            }
          )
        }
      }
      .toString()

  private fun decodeRemindLater(raw: String?): List<RemindLaterEntry> {
    if (raw.isNullOrBlank()) return emptyList()
    return runCatching {
      val arr = JSONArray(raw)
      buildList {
        for (i in 0 until arr.length()) {
          val obj = arr.optJSONObject(i) ?: continue
          val id = obj.optString("groupId").trim()
          if (id.isEmpty()) continue
          add(
            RemindLaterEntry(
              groupId = id,
              name = obj.optString("name"),
              typeId = obj.optString("typeId", PostType.GROUP.id),
              platformId = obj.optString("platformId", GroupPlatform.TELEGRAM.id),
              categoryId = obj.optString("categoryId", "general"),
              coverUrl = obj.optString("coverUrl").takeIf { it.isNotBlank() },
              inviteUrl = obj.optString("inviteUrl"),
              savedAtMillis = obj.optLong("savedAtMillis", 0L),
            )
          )
        }
      }
    }.getOrDefault(emptyList())
  }
}
