package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.GroupRepository
import com.example.data.local.AppDatabase
import com.example.data.preferences.UserPreferencesRepository
import com.example.i18n.AppLanguage
import com.example.model.AlertNotification
import com.example.model.GroupCategory
import com.example.model.GroupItem
import com.example.model.GroupPlatform
import com.example.model.NotificationMode
import com.example.model.NotificationTone
import com.example.model.PlatformFilter
import com.example.model.UserPreferences
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(FlowPreview::class)
class GroupHubViewModel(application: Application) : AndroidViewModel(application) {
  private val database = AppDatabase.getInstance(application)
  private val repository = GroupRepository(database.groupDao())
  private val prefsRepository = UserPreferencesRepository(application)

  private val _searchQuery = MutableStateFlow("")
  val searchQuery: StateFlow<String> = _searchQuery

  private val debouncedQuery = _searchQuery.debounce(200L)

  private val _platformFilter = MutableStateFlow(PlatformFilter.ALL)
  val platformFilter: StateFlow<PlatformFilter> = _platformFilter

  private val _selectedCategory = MutableStateFlow<GroupCategory?>(null)
  val selectedCategory: StateFlow<GroupCategory?> = _selectedCategory

  private val _isRefreshing = MutableStateFlow(false)
  val isRefreshing: StateFlow<Boolean> = _isRefreshing

  val preferences: StateFlow<UserPreferences> =
    prefsRepository.preferencesFlow.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = UserPreferences(),
    )

  val allGroups: StateFlow<List<GroupItem>> =
    repository.allGroups.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = emptyList(),
    )

  val filteredGroups: StateFlow<List<GroupItem>> =
    combine(
      repository.allGroups,
      debouncedQuery,
      _platformFilter,
      _selectedCategory,
    ) { groups, query, platform, category ->
      val q = query.trim().lowercase()
      groups.filter { group ->
        val matchesPlatform =
          when (platform) {
            PlatformFilter.ALL -> true
            PlatformFilter.WHATSAPP -> group.platform == GroupPlatform.WHATSAPP
            PlatformFilter.TELEGRAM -> group.platform == GroupPlatform.TELEGRAM
          }
        val matchesCategory = category == null || group.category == category
        val matchesQuery =
          q.isEmpty() ||
            group.name.lowercase().contains(q) ||
            group.shortDescription.lowercase().contains(q) ||
            group.tags.any { it.lowercase().contains(q) }
        matchesPlatform && matchesCategory && matchesQuery
      }
    }.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = emptyList(),
    )

  val favoriteGroups: StateFlow<List<GroupItem>> =
    repository.allGroups
      .combine(MutableStateFlow(Unit)) { groups, _ -> groups.filter { it.isFavorite } }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList(),
      )

  val alerts: StateFlow<List<AlertNotification>> =
    repository.alerts.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = emptyList(),
    )

  val unreadAlertCount: StateFlow<Int> =
    repository.alerts
      .combine(MutableStateFlow(Unit)) { list, _ -> list.count { it.isUnread } }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = 3,
      )

  init {
    viewModelScope.launch { repository.ensureSeeded() }
  }

  fun observeGroup(groupId: String): Flow<GroupItem?> = repository.observeGroup(groupId)

  fun onSearchQueryChanged(query: String) {
    _searchQuery.value = query
  }

  fun onPlatformFilterSelected(filter: PlatformFilter) {
    _platformFilter.value = filter
  }

  fun onCategorySelected(category: GroupCategory?) {
    _selectedCategory.value = category
  }

  fun clearSearchHistory() {
    _searchQuery.value = ""
  }

  fun refreshGroups() {
    viewModelScope.launch {
      _isRefreshing.value = true
      delay(450L)
      repository.ensureSeeded()
      _isRefreshing.value = false
    }
  }

  fun toggleFavorite(group: GroupItem) {
    viewModelScope.launch { repository.toggleFavorite(group.id, group.isFavorite) }
  }

  fun markAllAlertsRead() {
    viewModelScope.launch { repository.markAllAlertsRead() }
  }

  fun markAlertRead(alertId: String) {
    viewModelScope.launch { repository.markAlertRead(alertId) }
  }

  fun setDarkMode(enabled: Boolean) {
    viewModelScope.launch { prefsRepository.setDarkMode(enabled) }
  }

  fun setLanguage(language: AppLanguage) {
    viewModelScope.launch { prefsRepository.setLanguage(language) }
  }

  fun setGroupNotifications(enabled: Boolean) {
    viewModelScope.launch { prefsRepository.setGroupNotifications(enabled) }
  }

  fun setFeaturedNotificationsOnly(enabled: Boolean) {
    viewModelScope.launch { prefsRepository.setFeaturedNotificationsOnly(enabled) }
  }

  fun setNotificationMode(mode: NotificationMode) {
    viewModelScope.launch { prefsRepository.setNotificationMode(mode) }
  }

  fun setNotificationTone(tone: NotificationTone) {
    viewModelScope.launch { prefsRepository.setNotificationTone(tone) }
  }

  fun setSafeLinkCheck(enabled: Boolean) {
    viewModelScope.launch { prefsRepository.setSafeLinkCheck(enabled) }
  }

  fun setHideModeratorBadge(enabled: Boolean) {
    viewModelScope.launch { prefsRepository.setHideModeratorBadge(enabled) }
  }

  fun publishGroup(
    name: String,
    description: String,
    platform: GroupPlatform,
    category: GroupCategory,
    inviteUrl: String,
    customImageUri: String?,
    groupLanguage: String,
    onPublished: (GroupItem) -> Unit,
  ) {
    viewModelScope.launch {
      val created =
        repository.publishGroup(
          name = name,
          description = description,
          platform = platform,
          category = category,
          inviteUrl = inviteUrl,
          customImageUri = customImageUri,
          groupLanguage = groupLanguage,
        )
      onPublished(created)
    }
  }

  companion object {
    private val INVITE_REGEX =
      Regex("""^(https?://)?(chat\.whatsapp\.com|t\.me)/[A-Za-z0-9_+/?=-]{3,}$""", RegexOption.IGNORE_CASE)

    fun isValidInviteUrl(url: String): Boolean = INVITE_REGEX.matches(url.trim())

    fun normalizeInviteUrl(url: String): String {
      val trimmed = url.trim()
      return if (trimmed.startsWith("http://", ignoreCase = true) ||
        trimmed.startsWith("https://", ignoreCase = true)
      ) {
        trimmed
      } else {
        "https://$trimmed"
      }
    }
  }
}
