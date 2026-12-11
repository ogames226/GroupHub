package com.example.ui

import android.app.Application
import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ai.GroupHubAiEngine
import com.example.data.GroupRepository
import com.example.data.local.AppDatabase
import com.example.data.preferences.UserPreferencesRepository
import com.example.data.remote.FirebaseGroupRepository
import com.example.data.remote.PagedGroupsSnapshot
import com.example.i18n.AppLanguage
import com.example.model.AdminDashboardStats
import com.example.model.AiAutofillResult
import com.example.model.AiDiscoveryMatch
import com.example.model.AiSafetyResult
import com.example.model.AnnouncementItem
import com.example.model.AsyncState
import com.example.model.AuthState
import com.example.model.CategoryItem
import com.example.model.GroupItem
import com.example.model.GroupPlatform
import com.example.model.GroupReport
import com.example.model.GroupReview
import com.example.model.GroupStatus
import com.example.model.NotificationMode
import com.example.model.NotificationTone
import com.example.model.PlatformFilter
import com.example.model.ReportReason
import com.example.model.SortOption
import com.example.model.UserPreferences
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject

@OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
class GroupHubViewModel(application: Application) : AndroidViewModel(application) {
  private val database = AppDatabase.getInstance(application)
  private val localRepository = GroupRepository(database.groupDao())
  private val prefsRepository = UserPreferencesRepository(application)
  private val firebaseRepository = FirebaseGroupRepository()
  private val aiEngine = GroupHubAiEngine()

  private val _searchQuery = MutableStateFlow("")
  val searchQuery: StateFlow<String> = _searchQuery
  private val debouncedQuery = _searchQuery.debounce(200L)

  private val _platformFilter = MutableStateFlow(PlatformFilter.ALL)
  val platformFilter: StateFlow<PlatformFilter> = _platformFilter

  private val _selectedCategoryId = MutableStateFlow<String?>(null)
  val selectedCategoryId: StateFlow<String?> = _selectedCategoryId

  private val _selectedTagFilter = MutableStateFlow<String?>(null)
  val selectedTagFilter: StateFlow<String?> = _selectedTagFilter

  private val _selectedLanguageFilter = MutableStateFlow("ALL")
  val selectedLanguageFilter: StateFlow<String> = _selectedLanguageFilter

  private val _selectedCountryFilter = MutableStateFlow("ALL")
  val selectedCountryFilter: StateFlow<String> = _selectedCountryFilter

  private val _sortOption = MutableStateFlow(SortOption.NEWEST)
  val sortOption: StateFlow<SortOption> = _sortOption

  private val _pageLimit = MutableStateFlow(20)
  private val _retryTrigger = MutableStateFlow(0)

  private val _isRefreshing = MutableStateFlow(false)
  val isRefreshing: StateFlow<Boolean> = _isRefreshing

  val preferences: StateFlow<UserPreferences> =
    prefsRepository.preferencesFlow.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = UserPreferences(),
    )

  val authState: StateFlow<AuthState> =
    firebaseRepository.observeAuthState().stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = AuthState(isAuthLoading = true),
    )

  val favoriteGroups: StateFlow<List<GroupItem>> =
    localRepository.favoriteGroups.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = emptyList(),
    )

  val favoriteIds: StateFlow<Set<String>> =
    localRepository.favoriteIds.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = emptySet(),
    )

  val recentlyViewed: StateFlow<List<GroupItem>> =
    localRepository.recentlyViewed.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = emptyList(),
    )

  private val publicGroupsPagedState: StateFlow<AsyncState<PagedGroupsSnapshot>> =
    combine(_sortOption, _pageLimit, _retryTrigger) { sort, limit, _ ->
      sort to limit
    }
      .flatMapLatest { (sort, limit) ->
        firebaseRepository
          .observePublicGroups(sort, limit)
          .map<PagedGroupsSnapshot, AsyncState<PagedGroupsSnapshot>> { AsyncState.Success(it) }
          .catch { err -> emit(AsyncState.Error(err.localizedMessage ?: "Firestore error")) }
      }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = AsyncState.Loading,
      )

  val isOfflineMode: StateFlow<Boolean> =
    publicGroupsPagedState
      .map { state ->
        val cached = (state as? AsyncState.Success)?.data?.isFromCache == true
        cached || !isNetworkConnected()
      }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = false,
      )

  val hasMoreGroups: StateFlow<Boolean> =
    publicGroupsPagedState
      .map { (it as? AsyncState.Success)?.data?.hasMore == true }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = false,
      )

  val categoriesState: StateFlow<AsyncState<List<CategoryItem>>> =
    _retryTrigger
      .flatMapLatest {
        firebaseRepository
          .observePublicCategories()
          .map<List<CategoryItem>, AsyncState<List<CategoryItem>>> { AsyncState.Success(it) }
          .catch { err -> emit(AsyncState.Error(err.localizedMessage ?: "Categories error")) }
      }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = AsyncState.Loading,
      )

  val publicCategories: StateFlow<List<CategoryItem>> =
    categoriesState
      .map { (it as? AsyncState.Success)?.data ?: emptyList() }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList(),
      )

  val featuredGroups: StateFlow<List<GroupItem>> =
    combine(favoriteIds, _retryTrigger) { favIds, _ -> favIds }
      .flatMapLatest { favIds ->
        firebaseRepository
          .observeFeaturedGroups()
          .map { list -> list.map { it.copy(isFavorite = it.id in favIds) } }
          .catch { emit(emptyList()) }
      }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList(),
      )

  val trendingGroups: StateFlow<List<GroupItem>> =
    combine(favoriteIds, _retryTrigger) { favIds, _ -> favIds }
      .flatMapLatest { favIds ->
        firebaseRepository
          .observeTrendingGroups()
          .map { list -> list.map { it.copy(isFavorite = it.id in favIds) } }
          .catch { emit(emptyList()) }
      }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList(),
      )

  val availableTags: StateFlow<List<String>> =
    publicGroupsPagedState
      .map { state ->
        val groups = (state as? AsyncState.Success)?.data?.groups ?: return@map emptyList()
        groups
          .flatMap { it.tags }
          .map { it.trim() }
          .filter { it.isNotEmpty() }
          .groupingBy { it }
          .eachCount()
          .entries
          .sortedByDescending { it.value }
          .take(14)
          .map { it.key }
      }
      .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  val categoryGroupCounts: StateFlow<Map<String, Int>> =
    publicGroupsPagedState
      .map { state ->
        val groups = (state as? AsyncState.Success)?.data?.groups ?: return@map emptyMap()
        groups.groupingBy { it.categoryId }.eachCount()
      }
      .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyMap())

  val weeklyTrendingGroups: StateFlow<List<GroupItem>> =
    combine(trendingGroups, publicGroupsPagedState, favoriteIds) { trending, paged, favIds ->
      val publicList = (paged as? AsyncState.Success)?.data?.groups.orEmpty()
      val merged = (trending + publicList).distinctBy { it.id }
      merged
        .sortedWith(compareByDescending<GroupItem> { it.joinCount }.thenByDescending { it.memberCount })
        .take(10)
        .map { it.copy(isFavorite = it.id in favIds) }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  val filteredGroupsState: StateFlow<AsyncState<List<GroupItem>>> =
    combine(
      publicGroupsPagedState,
      favoriteIds,
      debouncedQuery,
      _platformFilter,
      _selectedCategoryId,
    ) { pagedState, favIds, query, platform, catId ->
      Triple(pagedState, favIds, Triple(query, platform, catId))
    }
      .combine(
        combine(_selectedLanguageFilter, _selectedCountryFilter, _selectedTagFilter) { l, c, t ->
          Triple(l, c, t)
        }
      ) { (pagedState, favIds, filters), (langFilter, countryFilter, tagFilter) ->
        when (pagedState) {
          is AsyncState.Loading -> AsyncState.Loading
          is AsyncState.Error -> AsyncState.Error(pagedState.message)
          is AsyncState.Success -> {
            val (query, platform, catId) = filters
            val q = query.trim().lowercase()
            val items =
              pagedState.data.groups
                .map { it.copy(isFavorite = it.id in favIds) }
                .filter { group ->
                  val matchPlatform =
                    when (platform) {
                      PlatformFilter.ALL -> true
                      PlatformFilter.WHATSAPP -> group.platform == GroupPlatform.WHATSAPP
                      PlatformFilter.TELEGRAM -> group.platform == GroupPlatform.TELEGRAM
                    }
                  val matchCat = catId == null || group.categoryId == catId
                  val matchLang = langFilter == "ALL" || group.groupLanguage.equals(langFilter, ignoreCase = true)
                  val matchCountry = countryFilter == "ALL" || group.country.equals(countryFilter, ignoreCase = true)
                  val matchTag = tagFilter == null || group.tags.any { it.equals(tagFilter, ignoreCase = true) }
                  val matchQuery =
                    q.isEmpty() ||
                      group.name.lowercase().contains(q) ||
                      group.shortDescription.lowercase().contains(q) ||
                      group.tags.any { it.lowercase().contains(q) }
                  matchPlatform && matchCat && matchLang && matchCountry && matchTag && matchQuery
                }
            AsyncState.Success(items)
          }
        }
      }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = AsyncState.Loading,
      )

  val announcementsState: StateFlow<AsyncState<List<AnnouncementItem>>> =
    combine(preferences, _retryTrigger) { prefs, _ ->
      prefs.readAnnouncementIds
    }
      .flatMapLatest { readIds ->
        firebaseRepository
          .observePublicAnnouncements(readIds)
          .map<List<AnnouncementItem>, AsyncState<List<AnnouncementItem>>> { AsyncState.Success(it) }
          .catch { err -> emit(AsyncState.Error(err.localizedMessage ?: "Announcements error")) }
      }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = AsyncState.Loading,
      )

  val unreadAlertCount: StateFlow<Int> =
    announcementsState
      .map { state ->
        (state as? AsyncState.Success)?.data?.count { it.isUnread } ?: 0
      }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = 0,
      )

  // ---- ADMIN STREAMS (scoped strictly to isAdmin == true) ----

  val adminGroups: StateFlow<List<GroupItem>> =
    authState
      .flatMapLatest { auth ->
        if (auth.isAdmin) {
          firebaseRepository.observeAllGroupsAdmin().catch { emit(emptyList()) }
        } else {
          flowOf(emptyList())
        }
      }
      .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  val adminCategories: StateFlow<List<CategoryItem>> =
    authState
      .flatMapLatest { auth ->
        if (auth.isAdmin) {
          firebaseRepository.observeAllCategoriesAdmin().catch { emit(emptyList()) }
        } else {
          flowOf(emptyList())
        }
      }
      .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  val adminReports: StateFlow<List<GroupReport>> =
    authState
      .flatMapLatest { auth ->
        if (auth.isAdmin) {
          firebaseRepository.observeAllReportsAdmin().catch { emit(emptyList()) }
        } else {
          flowOf(emptyList())
        }
      }
      .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  val adminAnnouncements: StateFlow<List<AnnouncementItem>> =
    authState
      .flatMapLatest { auth ->
        if (auth.isAdmin) {
          firebaseRepository.observeAllAnnouncementsAdmin().catch { emit(emptyList()) }
        } else {
          flowOf(emptyList())
        }
      }
      .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  val adminStats: StateFlow<AdminDashboardStats> =
    combine(adminGroups, adminReports) { groups, reports ->
      AdminDashboardStats(
        totalGroups = groups.size,
        pendingSubmissions = groups.count { it.status == GroupStatus.PENDING },
        openReports = reports.count { it.status == "open" },
        totalJoinClicks = groups.sumOf { it.joinCount.toLong() },
      )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AdminDashboardStats())

  init {
    viewModelScope.launch {
      firebaseRepository.ensureSignedInAnonymously()
    }
  }

  fun retryConnections() {
    viewModelScope.launch {
      firebaseRepository.ensureSignedInAnonymously()
      _retryTrigger.value += 1
    }
  }

  fun loadMoreGroups() {
    _pageLimit.value += 20
  }

  fun refreshGroups() {
    viewModelScope.launch {
      _isRefreshing.value = true
      firebaseRepository.ensureSignedInAnonymously()
      _retryTrigger.value += 1
      delay(400L)
      _isRefreshing.value = false
    }
  }

  fun observeGroup(groupId: String): Flow<GroupItem?> =
    combine(firebaseRepository.observeGroupById(groupId), favoriteIds) { item, favIds ->
      item?.copy(isFavorite = item.id in favIds)
    }.catch { emit(null) }

  fun similarGroupsFor(group: GroupItem): List<GroupItem> {
    val all = (filteredGroupsState.value as? AsyncState.Success)?.data ?: emptyList()
    return all.filter { it.categoryId == group.categoryId && it.id != group.id }.take(6)
  }

  fun recordRecentlyViewed(group: GroupItem) {
    viewModelScope.launch { localRepository.recordRecentlyViewed(group) }
  }

  fun onSearchQueryChanged(query: String) {
    _searchQuery.value = query
  }

  fun onPlatformFilterSelected(filter: PlatformFilter) {
    _platformFilter.value = filter
  }

  fun onCategorySelected(categoryId: String?) {
    _selectedCategoryId.value = categoryId
  }

  fun onTagFilterSelected(tag: String?) {
    _selectedTagFilter.value = if (_selectedTagFilter.value == tag) null else tag
  }

  fun onLanguageFilterSelected(lang: String) {
    _selectedLanguageFilter.value = lang
  }

  fun onCountryFilterSelected(country: String) {
    _selectedCountryFilter.value = country
  }

  fun onSortOptionSelected(sort: SortOption) {
    _sortOption.value = sort
  }

  fun resetAllFilters() {
    _platformFilter.value = PlatformFilter.ALL
    _selectedCategoryId.value = null
    _selectedTagFilter.value = null
    _selectedLanguageFilter.value = "ALL"
    _selectedCountryFilter.value = "ALL"
    _sortOption.value = SortOption.NEWEST
  }

  fun clearHistory() {
    _searchQuery.value = ""
    viewModelScope.launch { localRepository.clearRecentlyViewed() }
  }

  fun toggleFavorite(group: GroupItem) {
    viewModelScope.launch { localRepository.toggleFavorite(group) }
  }

  fun trackJoinClick(groupId: String) {
    viewModelScope.launch { firebaseRepository.incrementJoinCount(groupId) }
  }

  fun markAllAlertsRead(ids: List<String>) {
    viewModelScope.launch { prefsRepository.markAllAnnouncementsRead(ids) }
  }

  fun markAlertRead(id: String) {
    viewModelScope.launch { prefsRepository.markAnnouncementRead(id) }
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

  suspend fun uploadGroupAvatar(uri: Uri): Result<String> =
    firebaseRepository.uploadGroupAvatar(getApplication(), uri)

  suspend fun aiAutoFillGroup(name: String, inviteUrl: String): AiAutofillResult =
    aiEngine.smartAutoFill(
      name = name,
      inviteUrl = inviteUrl,
      categories = publicCategories.value.ifEmpty { FirebaseGroupRepository.DEFAULT_ADMIN_CATEGORIES },
      appLanguage = preferences.value.language,
    )

  suspend fun askAiAssistant(query: String): List<AiDiscoveryMatch> {
    val allGroups = (publicGroupsPagedState.value as? AsyncState.Success)?.data?.groups.orEmpty()
    val pool = (allGroups + featuredGroups.value + trendingGroups.value).distinctBy { it.id }
    return aiEngine.discoverGroups(
      query = query,
      groups = pool,
      categories = publicCategories.value,
      appLanguage = preferences.value.language,
    )
  }

  suspend fun analyzeSafety(
    name: String,
    shortDesc: String,
    fullDesc: String,
    inviteUrl: String,
  ): AiSafetyResult =
    aiEngine.analyzeSafety(
      name = name,
      shortDescription = shortDesc,
      fullDescription = fullDesc,
      inviteUrl = inviteUrl,
      appLanguage = preferences.value.language,
    )

  suspend fun summarizeOrTranslateGroup(text: String, targetLanguage: AppLanguage?): String =
    aiEngine.summarizeOrTranslate(
      text = text,
      targetLanguage = targetLanguage,
      uiLanguage = preferences.value.language,
    )

  fun pickRandomGroup(): GroupItem? {
    val filtered = (filteredGroupsState.value as? AsyncState.Success)?.data.orEmpty()
    val pool =
      filtered.ifEmpty {
        (publicGroupsPagedState.value as? AsyncState.Success)?.data?.groups.orEmpty()
      }.ifEmpty { featuredGroups.value }
    return if (pool.isEmpty()) null else pool.random()
  }

  fun findGroupByInviteUrl(rawUrl: String): GroupItem? {
    val normalized = FirebaseGroupRepository.normalizeInviteUrl(rawUrl).lowercase()
    val pool =
      ((publicGroupsPagedState.value as? AsyncState.Success)?.data?.groups.orEmpty() +
        featuredGroups.value +
        trendingGroups.value).distinctBy { it.id }
    return pool.firstOrNull {
      it.inviteUrlNormalized.equals(normalized, ignoreCase = true) ||
        FirebaseGroupRepository.normalizeInviteUrl(it.inviteUrl).equals(normalized, ignoreCase = true)
    }
  }

  fun observeGroupReviews(groupId: String): Flow<List<GroupReview>> =
    firebaseRepository.observeGroupReviews(groupId).catch { emit(emptyList()) }

  suspend fun submitGroupReview(
    groupId: String,
    rating: Int,
    chips: List<String>,
    comment: String,
  ): Result<Unit> =
    firebaseRepository
      .submitGroupReview(groupId, rating, chips, comment)
      .onSuccess { prefsRepository.incrementReviewsCount() }

  fun addFavoriteFolder(folderName: String) {
    viewModelScope.launch { prefsRepository.addFavoriteFolder(folderName) }
  }

  fun deleteFavoriteFolder(folderName: String) {
    viewModelScope.launch {
      prefsRepository.removeFavoriteFolder(folderName)
      localRepository.resetFolder(folderName)
    }
  }

  fun assignFavoriteFolder(groupId: String, folderName: String) {
    viewModelScope.launch { localRepository.assignFavoriteFolder(groupId, folderName) }
  }

  fun exportFavoritesText(): String {
    val arr = JSONArray()
    favoriteGroups.value.forEach { g ->
      arr.put(
        JSONObject().apply {
          put("name", g.name)
          put("platform", g.platform.id)
          put("category", g.categoryId)
          put("folder", g.folderName)
          put("inviteUrl", g.inviteUrl)
        }
      )
    }
    return JSONObject().apply {
      put("app", "GroupHub")
      put("count", favoriteGroups.value.size)
      put("lists", arr)
    }.toString(2)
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
  ): Result<String> {
    val safety =
      aiEngine.analyzeSafety(
        name = name,
        shortDescription = shortDescription,
        fullDescription = fullDescription,
        inviteUrl = inviteUrl,
        appLanguage = preferences.value.language,
      )
    return firebaseRepository
      .submitUserGroup(
        name = name,
        shortDescription = shortDescription,
        fullDescription = fullDescription,
        platform = platform,
        categoryId = categoryId,
        inviteUrl = inviteUrl,
        imageUrl = imageUrl,
        groupLanguage = groupLanguage,
        country = country,
        tags = tags,
        memberCount = memberCount,
        customIconKey = customIconKey,
        aiSafetyScore = safety.safetyScore,
        aiSummary = safety.summary,
      )
      .onSuccess { prefsRepository.incrementSubmissionsCount() }
  }

  suspend fun submitReport(
    groupId: String,
    groupName: String,
    reason: ReportReason,
    note: String,
  ): Result<Unit> =
    firebaseRepository
      .submitReport(groupId, groupName, reason, note)
      .onSuccess { prefsRepository.incrementReportsCount() }

  // ---- ADMIN AUTH & ACTIONS ----

  suspend fun signInAdmin(email: String, password: String): Result<Unit> =
    firebaseRepository.signInAdmin(email, password)

  suspend fun sendAdminPasswordReset(email: String): Result<Unit> =
    firebaseRepository.sendAdminPasswordReset(email)

  fun signOutAdmin() {
    viewModelScope.launch { firebaseRepository.signOutAdmin() }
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
    firebaseRepository.adminSaveGroup(
      existingId,
      name,
      shortDescription,
      fullDescription,
      platform,
      categoryId,
      inviteUrl,
      imageUrl,
      language,
      country,
      tags,
      memberCount,
      status,
      isVisible,
      isVerified,
      isFeatured,
    )

  fun adminDeleteGroup(groupId: String) {
    viewModelScope.launch { firebaseRepository.adminDeleteGroup(groupId) }
  }

  fun adminApproveGroup(groupId: String) {
    viewModelScope.launch {
      firebaseRepository.adminSetGroupStatus(groupId, GroupStatus.APPROVED, isVisible = true)
    }
  }

  fun adminRejectGroup(groupId: String) {
    viewModelScope.launch {
      firebaseRepository.adminSetGroupStatus(groupId, GroupStatus.REJECTED, isVisible = false)
    }
  }

  fun adminToggleVerified(group: GroupItem) {
    viewModelScope.launch {
      firebaseRepository.adminToggleGroupBoolean(group.id, "isVerified", !group.isVerified)
    }
  }

  fun adminToggleFeatured(group: GroupItem) {
    viewModelScope.launch {
      firebaseRepository.adminToggleGroupBoolean(group.id, "isFeatured", !group.isFeatured)
    }
  }

  fun adminToggleVisible(group: GroupItem) {
    viewModelScope.launch {
      firebaseRepository.adminToggleGroupBoolean(group.id, "isVisible", !group.isVisible)
    }
  }

  fun adminDismissReport(reportId: String) {
    viewModelScope.launch { firebaseRepository.adminDismissReport(reportId) }
  }

  fun adminHideReportedGroup(report: GroupReport) {
    viewModelScope.launch { firebaseRepository.adminHideReportedGroup(report.id, report.groupId) }
  }

  fun adminDeleteReportedGroup(report: GroupReport) {
    viewModelScope.launch { firebaseRepository.adminDeleteReportedGroup(report.id, report.groupId) }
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
    firebaseRepository.adminSaveCategory(existingId, nameAr, nameEn, nameFr, iconKey, order, isVisible)

  fun adminMoveCategoryUp(index: Int, list: List<CategoryItem>) {
    if (index <= 0 || index >= list.size) return
    viewModelScope.launch { firebaseRepository.adminSwapCategoryOrder(list[index], list[index - 1]) }
  }

  fun adminMoveCategoryDown(index: Int, list: List<CategoryItem>) {
    if (index < 0 || index >= list.size - 1) return
    viewModelScope.launch { firebaseRepository.adminSwapCategoryOrder(list[index], list[index + 1]) }
  }

  fun adminToggleCategoryVisibility(category: CategoryItem) {
    viewModelScope.launch {
      firebaseRepository.adminToggleCategoryVisibility(category.id, !category.isVisible)
    }
  }

  suspend fun adminAddDefaultCategories(): Result<Unit> =
    firebaseRepository.adminAddDefaultCategories()

  suspend fun adminPublishAnnouncement(title: String, body: String, targetGroupId: String?): Result<Unit> =
    firebaseRepository.adminPublishAnnouncement(title, body, targetGroupId)

  fun adminDeleteAnnouncement(id: String) {
    viewModelScope.launch { firebaseRepository.adminDeleteAnnouncement(id) }
  }

  private fun isNetworkConnected(): Boolean =
    runCatching {
      val cm = getApplication<Application>().getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
        ?: return true
      val network = cm.activeNetwork ?: return false
      val caps = cm.getNetworkCapabilities(network) ?: return false
      caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }.getOrDefault(true)

  companion object {
    fun isValidInviteUrl(url: String): Boolean = FirebaseGroupRepository.isValidInviteUrl(url)
  }
}
