package com.example.ui

import android.app.Application
import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ai.GroupHubAiEngine
import com.example.data.CommunityRepository
import com.example.data.GroupRepository
import com.example.data.local.AppDatabase
import com.example.data.local.LocalMediaStorage
import com.example.data.preferences.UserPreferencesRepository
import com.example.data.remote.FirebaseGroupRepository
import com.example.data.remote.FirebaseSpaceSyncDataSource
import com.example.data.remote.PagedGroupsSnapshot
import com.example.data.sync.SmartSyncEngine
import com.example.i18n.AppLanguage
import com.example.model.ActivityLogItem
import com.example.model.AdminDashboardStats
import com.example.model.AiAutofillResult
import com.example.model.AiDiscoveryMatch
import com.example.model.AiSafetyResult
import com.example.model.AiSmartSearchResult
import com.example.model.AiToneOption
import com.example.model.AnnouncementItem
import com.example.model.AsyncState
import com.example.model.AuthState
import com.example.model.AutoPublishOutcome
import com.example.model.CategoryItem
import com.example.model.CategorySuggestion
import com.example.model.ChannelPost
import com.example.model.CommunitySpace
import com.example.model.GroupChatMessage
import com.example.model.GroupItem
import com.example.model.GroupPlatform
import com.example.model.GroupReport
import com.example.model.GroupReview
import com.example.model.GroupReviewReport
import com.example.model.GroupStatus
import com.example.model.GroupedPostReports
import com.example.model.LinkImportResult
import com.example.model.MediaValidationPolicy
import com.example.model.MemberRole
import com.example.model.MessageType
import com.example.model.NearbyPacket
import com.example.model.NearbyPeerDevice
import com.example.model.NearbySessionState
import com.example.model.NotificationMode
import com.example.model.NotificationTone
import com.example.model.PlatformFilter
import com.example.model.PostMediaType
import com.example.model.PostType
import com.example.model.PostTypeFilter
import com.example.model.PublishDraft
import com.example.model.ReportReason
import com.example.model.SortOption
import com.example.model.SpaceKind
import com.example.model.SpaceMember
import com.example.model.SpaceVisibility
import com.example.model.SubmitGroupResult
import com.example.model.SyncStatusState
import com.example.model.UserPreferences
import com.example.nearby.NearbyCommManager
import com.example.util.MediaAndQrUtils
import java.util.UUID
import kotlinx.coroutines.Dispatchers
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
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject

@OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
class GroupHubViewModel(application: Application) : AndroidViewModel(application) {
  private val database = AppDatabase.getInstance(application)
  private val localRepository = GroupRepository(database.groupDao())
  private val localMediaStorage = LocalMediaStorage(application)
  private val communityRepository = CommunityRepository(database.communityDao(), localMediaStorage)
  private val prefsRepository = UserPreferencesRepository(application)
  private val firebaseRepository = FirebaseGroupRepository()
  private val spaceSyncRemote = FirebaseSpaceSyncDataSource()
  private val syncEngine =
    SmartSyncEngine(
      context = application,
      dao = database.communityDao(),
      remote = spaceSyncRemote,
      prefsRepository = prefsRepository,
      scope = viewModelScope,
    )
  private val nearbyManager = NearbyCommManager(application, viewModelScope)
  private val aiEngine = GroupHubAiEngine()

  private val _searchQuery = MutableStateFlow("")
  val searchQuery: StateFlow<String> = _searchQuery
  private val debouncedQuery = _searchQuery.debounce(300L)

  private val _postTypeFilter = MutableStateFlow(PostTypeFilter.ALL)
  val postTypeFilter: StateFlow<PostTypeFilter> = _postTypeFilter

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

  private val _verifiedOnlyFilter = MutableStateFlow(false)
  val verifiedOnlyFilter: StateFlow<Boolean> = _verifiedOnlyFilter

  private val _autoPublishStep = MutableStateFlow(0)
  val autoPublishStep: StateFlow<Int> = _autoPublishStep

  private val _pageLimit = MutableStateFlow(20)
  private val _retryTrigger = MutableStateFlow(0)

  private val _isRefreshing = MutableStateFlow(false)
  val isRefreshing: StateFlow<Boolean> = _isRefreshing

  private val _categoryAggregateCounts = MutableStateFlow<Map<String, Int>>(emptyMap())

  val preferences: StateFlow<UserPreferences> =
    prefsRepository.preferencesFlow.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = UserPreferences(),
    )

  val aiRemainingUses: StateFlow<Int> =
    preferences
      .map { (UserPreferences.DAILY_AI_LIMIT - it.aiCallsUsedToday).coerceAtLeast(0) }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = UserPreferences.DAILY_AI_LIMIT,
      )

  val remindLaterIds: StateFlow<Set<String>> =
    preferences
      .map { prefs -> prefs.remindLaterItems.map { it.groupId }.toSet() }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptySet(),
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

  val remindLaterGroups: StateFlow<List<GroupItem>> =
    combine(preferences, publicGroupsPagedState, favoriteIds) { prefs, pagedState, favIds ->
      val liveById = (pagedState as? AsyncState.Success)?.data?.groups?.associateBy { it.id }.orEmpty()
      prefs.remindLaterItems.map { entry ->
        val live = liveById[entry.groupId]
        if (live != null) {
          live.copy(isFavorite = live.id in favIds)
        } else {
          GroupItem(
            id = entry.groupId,
            name = entry.name,
            shortDescription = "",
            fullDescription = "",
            memberCount = 0,
            joinCount = 0,
            type = PostType.fromId(entry.typeId),
            platform = GroupPlatform.fromId(entry.platformId),
            categoryId = entry.categoryId,
            inviteUrl = entry.inviteUrl,
            coverUrl = entry.coverUrl,
            imageUrl = entry.coverUrl,
            isFavorite = entry.groupId in favIds,
            createdAtMillis = entry.savedAtMillis,
          )
        }
      }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  val isOfflineMode: StateFlow<Boolean> =
    combine(preferences, syncEngine.isDeviceConnected, publicGroupsPagedState) { prefs, connected, state ->
      val cached = (state as? AsyncState.Success)?.data?.isFromCache == true
      prefs.manualOfflineMode || !connected || (cached && !connected)
    }.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = false,
    )

  val communitySpaces: StateFlow<List<CommunitySpace>> =
    communityRepository.allSpaces.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = emptyList(),
    )

  val savedOfflinePosts: StateFlow<List<ChannelPost>> =
    communityRepository.savedOfflinePosts.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = emptyList(),
    )

  val recentCommunityActivity: StateFlow<List<ActivityLogItem>> =
    communityRepository.recentActivity.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = emptyList(),
    )

  val syncStatus: StateFlow<SyncStatusState> = syncEngine.syncStatus

  private val _communitySearchQuery = MutableStateFlow("")
  val communitySearchQuery: StateFlow<String> = _communitySearchQuery

  val matchedCommunityPosts: StateFlow<List<ChannelPost>> =
    _communitySearchQuery
      .debounce(220L)
      .flatMapLatest { q ->
        if (q.isBlank()) flowOf(emptyList()) else communityRepository.searchAllPosts(q)
      }
      .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  val matchedCommunityMessages: StateFlow<List<GroupChatMessage>> =
    _communitySearchQuery
      .debounce(220L)
      .flatMapLatest { q ->
        if (q.isBlank()) flowOf(emptyList()) else communityRepository.searchAllMessages(q)
      }
      .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  val nearbySessionState: StateFlow<NearbySessionState> = nearbyManager.sessionState
  val discoveredNearbyPeers: StateFlow<List<NearbyPeerDevice>> = nearbyManager.discoveredPeers

  private val _hasNearbyBluetoothPerm = MutableStateFlow(nearbyManager.hasBluetoothPermission())
  val hasNearbyBluetoothPerm: StateFlow<Boolean> = _hasNearbyBluetoothPerm

  private val _hasNearbyWifiPerm = MutableStateFlow(nearbyManager.hasWifiDirectPermission())
  val hasNearbyWifiPerm: StateFlow<Boolean> = _hasNearbyWifiPerm

  init {
    viewModelScope.launch(Dispatchers.IO) {
      nearbyManager.incomingPackets.collect { packet ->
        val attachment =
          if (!packet.fileBase64.isNullOrBlank() && !packet.fileName.isNullOrBlank()) {
            val decoded = runCatching {
              android.util.Base64.decode(packet.fileBase64, android.util.Base64.DEFAULT)
            }.getOrNull()
            if (decoded != null && decoded.size <= MediaValidationPolicy.MAX_NEARBY_FILE_BYTES) {
              localMediaStorage.saveRawBytes(
                bytes = decoded,
                fileName = packet.fileName,
                mimeType = packet.mimeType ?: "application/octet-stream",
                spaceId = packet.targetSpaceId,
                ownerRecordId = packet.packetId,
              ).getOrNull()
            } else {
              null
            }
          } else {
            null
          }
        communityRepository.ingestNearbyPacket(packet, attachment)
      }
    }
  }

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
    combine(_categoryAggregateCounts, publicGroupsPagedState) { aggCounts, pagedState ->
      if (aggCounts.isNotEmpty()) {
        aggCounts
      } else {
        val groups = (pagedState as? AsyncState.Success)?.data?.groups ?: return@combine emptyMap()
        groups.groupingBy { it.categoryId }.eachCount()
      }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyMap())

  val weeklyTrendingGroups: StateFlow<List<GroupItem>> =
    combine(trendingGroups, publicGroupsPagedState, favoriteIds) { trending, paged, favIds ->
      val publicList = (paged as? AsyncState.Success)?.data?.groups.orEmpty()
      val merged = (trending + publicList).distinctBy { it.id }
      merged
        .sortedWith(compareByDescending<GroupItem> { it.joinCount }.thenByDescending { it.memberCount })
        .take(10)
        .map { it.copy(isFavorite = it.id in favIds) }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  val homeQuickStats: StateFlow<Triple<Int, Int, Int>> =
    publicGroupsPagedState
      .map { state ->
        val items = (state as? AsyncState.Success)?.data?.groups.orEmpty()
        Triple(
          items.count { it.type == PostType.GROUP },
          items.count { it.type == PostType.CHANNEL },
          items.count { it.isVerified },
        )
      }
      .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), Triple(0, 0, 0))

  val dailySpotlightGroup: StateFlow<GroupItem?> =
    combine(featuredGroups, publicGroupsPagedState, favoriteIds) { featured, paged, favIds ->
      val publicList = (paged as? AsyncState.Success)?.data?.groups.orEmpty()
      val pool =
        (featured + publicList.filter { it.isVerified || it.ratingAverage >= 4.0 })
          .distinctBy { it.id }
          .ifEmpty { publicList }
      if (pool.isEmpty()) {
        null
      } else {
        val daySeed = (System.currentTimeMillis() / (24L * 60L * 60L * 1000L)).toInt()
        val chosen = pool[kotlin.math.abs(daySeed) % pool.size]
        chosen.copy(isFavorite = chosen.id in favIds)
      }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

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
        combine(
          _selectedLanguageFilter,
          _selectedCountryFilter,
          _selectedTagFilter,
          _postTypeFilter,
          _verifiedOnlyFilter,
        ) { l, c, t, typeF, verOnly ->
          listOf(l, c, t ?: "", typeF.name, verOnly.toString())
        }
      ) { (pagedState, favIds, filters), extra ->
        val langFilter = extra[0]
        val countryFilter = extra[1]
        val tagFilter = extra[2].ifEmpty { null }
        val typeFilter = PostTypeFilter.valueOf(extra[3])
        val verifiedOnly = extra[4] == "true"
        val childIds =
          if (filters.third != null) {
            publicCategories.value.filter { it.parentId == filters.third }.map { it.id }.toSet()
          } else {
            emptySet()
          }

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
                  val matchType =
                    when (typeFilter) {
                      PostTypeFilter.ALL -> true
                      PostTypeFilter.GROUPS -> group.type == PostType.GROUP
                      PostTypeFilter.CHANNELS -> group.type == PostType.CHANNEL
                    }
                  val matchPlatform =
                    when (platform) {
                      PlatformFilter.ALL -> true
                      PlatformFilter.WHATSAPP -> group.platform == GroupPlatform.WHATSAPP
                      PlatformFilter.TELEGRAM -> group.platform == GroupPlatform.TELEGRAM
                    }
                  val matchCat =
                    catId == null || group.categoryId == catId || group.categoryId in childIds
                  val matchLang = langFilter == "ALL" || group.groupLanguage.equals(langFilter, ignoreCase = true)
                  val matchCountry = countryFilter == "ALL" || group.country.equals(countryFilter, ignoreCase = true)
                  val matchTag = tagFilter == null || group.tags.any { it.equals(tagFilter, ignoreCase = true) }
                  val matchVerified = !verifiedOnly || group.isVerified
                  val matchQuery =
                    q.isEmpty() ||
                      group.name.lowercase().contains(q) ||
                      group.shortDescription.lowercase().contains(q) ||
                      group.tags.any { it.lowercase().contains(q) }
                  matchType && matchPlatform && matchCat && matchLang && matchCountry && matchTag && matchVerified && matchQuery
                }
            AsyncState.Success(items)
          }
        }
      }
      .flowOn(Dispatchers.Default)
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

  val myGroups: StateFlow<List<GroupItem>> =
    authState
      .flatMapLatest { auth ->
        val uid = auth.uid
        if (!uid.isNullOrBlank()) {
          firebaseRepository.observeMyGroups(uid).catch { emit(emptyList()) }
        } else {
          flowOf(emptyList())
        }
      }
      .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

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

  val adminCategorySuggestions: StateFlow<List<CategorySuggestion>> =
    authState
      .flatMapLatest { auth ->
        if (auth.isAdmin) {
          firebaseRepository.observeCategorySuggestionsAdmin().catch { emit(emptyList()) }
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

  val adminGroupedReports: StateFlow<List<GroupedPostReports>> =
    adminReports
      .map { list ->
        list
          .groupBy { it.groupId }
          .map { (groupId, groupReports) ->
            GroupedPostReports(
              groupId = groupId,
              groupName = groupReports.firstOrNull { it.groupName.isNotBlank() }?.groupName ?: groupId,
              reports = groupReports,
            )
          }
          .sortedWith(compareByDescending<GroupedPostReports> { it.openCount }.thenByDescending { it.totalCount })
      }
      .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  val adminReviews: StateFlow<List<GroupReview>> =
    authState
      .flatMapLatest { auth ->
        if (auth.isAdmin) {
          firebaseRepository.observeAllReviewsAdmin().catch { emit(emptyList()) }
        } else {
          flowOf(emptyList())
        }
      }
      .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  val adminReviewReports: StateFlow<List<GroupReviewReport>> =
    authState
      .flatMapLatest { auth ->
        if (auth.isAdmin) {
          firebaseRepository.observeReviewReportsAdmin().catch { emit(emptyList()) }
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
    combine(adminGroups, adminReports, adminReviewReports, adminCategorySuggestions) { groups, reports, reviewReports, catSuggestions ->
      AdminDashboardStats(
        totalGroups = groups.size,
        pendingSubmissions = groups.count { it.status == GroupStatus.PENDING },
        openReports = reports.count { it.status == "open" },
        openReviewReports = reviewReports.count { it.status == "open" },
        pendingCategorySuggestions = catSuggestions.count { it.status == "pending" },
        totalJoinClicks = groups.sumOf { it.joinCount.toLong() },
      )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AdminDashboardStats())

  init {
    viewModelScope.launch {
      firebaseRepository.ensureSignedInAnonymously()
    }
    viewModelScope.launch {
      publicCategories.collect { cats ->
        if (cats.isNotEmpty()) {
          refreshCategoryCounts(force = false)
        }
      }
    }
  }

  fun refreshCategoryCounts(force: Boolean = false) {
    val ids = publicCategories.value.map { it.id }
    if (ids.isEmpty()) return
    viewModelScope.launch {
      val counts = firebaseRepository.getCategoryPostCounts(ids, forceRefresh = force)
      if (counts.isNotEmpty()) {
        _categoryAggregateCounts.value = counts
      }
    }
  }

  fun retryConnections() {
    viewModelScope.launch {
      firebaseRepository.ensureSignedInAnonymously()
      _retryTrigger.value += 1
      refreshCategoryCounts(force = true)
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
      refreshCategoryCounts(force = true)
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

  fun onPostTypeFilterSelected(filter: PostTypeFilter) {
    _postTypeFilter.value = filter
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

  fun setVerifiedOnlyFilter(enabled: Boolean) {
    _verifiedOnlyFilter.value = enabled
  }

  fun resetAllFilters() {
    _postTypeFilter.value = PostTypeFilter.ALL
    _platformFilter.value = PlatformFilter.ALL
    _selectedCategoryId.value = null
    _selectedTagFilter.value = null
    _selectedLanguageFilter.value = "ALL"
    _selectedCountryFilter.value = "ALL"
    _verifiedOnlyFilter.value = false
    _sortOption.value = SortOption.NEWEST
  }

  fun clearHistory() {
    _searchQuery.value = ""
    viewModelScope.launch {
      localRepository.clearRecentlyViewed()
      prefsRepository.clearSearchHistory()
    }
  }

  fun addSearchHistory(query: String) {
    viewModelScope.launch { prefsRepository.addSearchHistory(query) }
  }

  fun removeSearchHistoryItem(query: String) {
    viewModelScope.launch { prefsRepository.removeSearchHistoryItem(query) }
  }

  fun clearSearchHistoryOnly() {
    viewModelScope.launch { prefsRepository.clearSearchHistory() }
  }

  fun setGridView(enabled: Boolean) {
    viewModelScope.launch { prefsRepository.setGridView(enabled) }
  }

  fun toggleFavorite(group: GroupItem) {
    viewModelScope.launch { localRepository.toggleFavorite(group) }
  }

  suspend fun toggleRemindLater(group: GroupItem): Boolean =
    prefsRepository.toggleRemindLater(group)

  fun removeRemindLater(groupId: String) {
    viewModelScope.launch { prefsRepository.removeRemindLater(groupId) }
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

  suspend fun compressCoverImage(uri: Uri): Result<String> =
    firebaseRepository.compressCoverFromUri(getApplication(), uri)

  suspend fun importMetadataFromLink(inviteUrl: String): Result<LinkImportResult> =
    MediaAndQrUtils.importMetadataFromUrl(inviteUrl)

  suspend fun checkDuplicateInviteUrl(inviteUrl: String, excludeGroupId: String? = null): Boolean =
    firebaseRepository.checkDuplicateInviteUrl(inviteUrl, excludeGroupId)

  fun savePublishDraft(draft: PublishDraft) {
    viewModelScope.launch { prefsRepository.savePublishDraft(draft) }
  }

  fun clearPublishDraft() {
    viewModelScope.launch { prefsRepository.clearPublishDraft() }
  }

  suspend fun aiAutoFillGroup(
    name: String,
    inviteUrl: String,
    preferredType: PostType? = null,
  ): Result<AiAutofillResult> {
    if (!prefsRepository.tryConsumeAiQuota()) {
      return Result.failure(IllegalStateException("AI_QUOTA_EXCEEDED"))
    }
    return Result.success(
      aiEngine.smartAutoFill(
        name = name,
        inviteUrl = inviteUrl,
        categories = publicCategories.value.ifEmpty { FirebaseGroupRepository.DEFAULT_ADMIN_CATEGORIES },
        appLanguage = preferences.value.language,
        preferredType = preferredType,
      )
    )
  }

  suspend fun generateAiThreeTones(
    name: String,
    postType: PostType,
    categoryId: String,
    languageCode: String,
  ): Result<List<AiToneOption>> {
    if (!prefsRepository.tryConsumeAiQuota()) {
      return Result.failure(IllegalStateException("AI_QUOTA_EXCEEDED"))
    }
    val cats = publicCategories.value.ifEmpty { FirebaseGroupRepository.DEFAULT_ADMIN_CATEGORIES }
    val catLabel = cats.firstOrNull { it.id == categoryId }?.localizedName(preferences.value.language) ?: categoryId
    return Result.success(
      aiEngine.generateThreeTones(name, postType, catLabel, languageCode)
    )
  }

  suspend fun rewriteTextWithAi(
    shortDesc: String,
    fullDesc: String,
    languageCode: String,
  ): Result<Pair<String, String>> {
    if (!prefsRepository.tryConsumeAiQuota()) {
      return Result.failure(IllegalStateException("AI_QUOTA_EXCEEDED"))
    }
    return Result.success(aiEngine.rewriteText(shortDesc, fullDesc, languageCode))
  }

  suspend fun suggestCategoryAndTagsWithAi(
    name: String,
    shortDesc: String,
    fullDesc: String,
  ): Result<Triple<String, List<String>, String>> {
    if (!prefsRepository.tryConsumeAiQuota()) {
      return Result.failure(IllegalStateException("AI_QUOTA_EXCEEDED"))
    }
    return Result.success(
      aiEngine.suggestCategoryAndTags(
        name = name,
        shortDesc = shortDesc,
        fullDesc = fullDesc,
        categories = publicCategories.value.ifEmpty { FirebaseGroupRepository.DEFAULT_ADMIN_CATEGORIES },
        appLanguage = preferences.value.language,
      )
    )
  }

  fun detectLanguageWithAi(text: String): String =
    aiEngine.detectTextLanguage(text, preferences.value.language)

  suspend fun smartSearchWithAi(naturalQuery: String): Result<AiSmartSearchResult> {
    if (!prefsRepository.tryConsumeAiQuota()) {
      return Result.failure(IllegalStateException("AI_QUOTA_EXCEEDED"))
    }
    val result =
      aiEngine.parseSmartSearch(
        naturalQuery = naturalQuery,
        categories = publicCategories.value.ifEmpty { FirebaseGroupRepository.DEFAULT_ADMIN_CATEGORIES },
        appLanguage = preferences.value.language,
      )
    _postTypeFilter.value = result.typeFilter
    _platformFilter.value = result.platformFilter
    _selectedCategoryId.value = result.categoryId
    _selectedLanguageFilter.value = result.languageFilter
    _searchQuery.value = result.cleanQuery
    return Result.success(result)
  }

  suspend fun askAiAssistant(query: String): List<AiDiscoveryMatch> {
    if (!prefsRepository.tryConsumeAiQuota()) return emptyList()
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

  suspend fun summarizeOrTranslateGroup(text: String, targetLanguage: AppLanguage?): String {
    prefsRepository.tryConsumeAiQuota()
    return aiEngine.summarizeOrTranslate(
      text = text,
      targetLanguage = targetLanguage,
      uiLanguage = preferences.value.language,
    )
  }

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
    groupName: String,
    rating: Int,
    chips: List<String>,
    comment: String,
  ): Result<Unit> =
    firebaseRepository
      .submitGroupReview(groupId, groupName, rating, chips, comment)
      .onSuccess { prefsRepository.incrementReviewsCount() }

  suspend fun deleteGroupReview(groupId: String): Result<Unit> =
    firebaseRepository.deleteGroupReview(groupId)

  suspend fun reportReview(
    review: GroupReview,
    groupName: String,
    reason: String,
  ): Result<Unit> =
    firebaseRepository.reportReview(review, groupName, reason)

  suspend fun submitCategorySuggestion(
    nameAr: String,
    nameEn: String,
    nameFr: String,
    parentId: String,
    iconKey: String,
    colorHex: String,
  ): Result<Unit> =
    firebaseRepository.submitCategorySuggestion(nameAr, nameEn, nameFr, parentId, iconKey, colorHex)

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
          put("type", g.type.id)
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
  ): Result<SubmitGroupResult> {
    val safety =
      runCatching {
        aiEngine.analyzeSafety(
          name = name,
          shortDescription = shortDescription,
          fullDescription = fullDescription,
          inviteUrl = inviteUrl,
          appLanguage = preferences.value.language,
        )
      }.getOrElse {
        AiSafetyResult(100, "", emptyList(), isLikelySafe = true)
      }
    val canAutoApprove = safety.isLikelySafe && safety.safetyScore >= 70 && isValidInviteUrl(inviteUrl)
    return firebaseRepository
      .submitUserGroup(
        name = name,
        shortDescription = shortDescription,
        fullDescription = fullDescription,
        postType = postType,
        platform = platform,
        categoryId = categoryId,
        inviteUrl = inviteUrl,
        coverData = coverData,
        coverUrl = coverUrl,
        groupLanguage = groupLanguage,
        country = country,
        tags = tags.take(3),
        memberCount = memberCount,
        customIconKey = customIconKey,
        aiSafetyScore = safety.safetyScore,
        aiSummary = safety.summary,
        autoApprove = canAutoApprove,
      )
      .onSuccess {
        prefsRepository.incrementSubmissionsCount()
        prefsRepository.clearPublishDraft()
      }
  }

  /**
   * 1-Tap AI Auto-Inspect & Publish Pipeline for shared or pasted invite links:
   * 1) Extract & validate link + duplicate lookup
   * 2) Import live OG metadata & compressed cover off main thread
   * 3) AI Autofill + AI Safety audit
   * 4) Publish immediately (`approved`) when safe, or queue as `pending` if flagged
   */
  suspend fun quickAutoPublishLink(
    rawInput: String,
    preferredTitle: String = "",
    preferredType: PostType? = null,
  ): AutoPublishOutcome {
    return try {
      _autoPublishStep.value = 1
      val extracted = MediaAndQrUtils.extractInviteFromSharedText(rawInput, preferredTitle)
      val candidateUrl = (extracted?.inviteUrl ?: rawInput.trim())
      val titleHint = preferredTitle.trim().ifBlank { extracted?.suggestedTitle.orEmpty() }

      if (!isValidInviteUrl(candidateUrl)) {
        _autoPublishStep.value = 0
        return AutoPublishOutcome.InvalidOrFailed("Invalid WhatsApp or Telegram invite link")
      }
      val normalizedUrl = FirebaseGroupRepository.normalizeInviteUrl(candidateUrl)

      // Check existing public or user-owned post
      val existingPublic = firebaseRepository.findApprovedGroupByInviteUrl(normalizedUrl)
      if (existingPublic != null) {
        _autoPublishStep.value = 0
        return AutoPublishOutcome.AlreadyExists(existingPublic)
      }
      if (firebaseRepository.checkDuplicateInviteUrl(normalizedUrl)) {
        val localMatch = findGroupByInviteUrl(normalizedUrl)
        _autoPublishStep.value = 0
        return if (localMatch != null) {
          AutoPublishOutcome.AlreadyExists(localMatch)
        } else {
          AutoPublishOutcome.InvalidOrFailed("This link is already pending or published")
        }
      }

      // Step 2: Import OG metadata + compressed cover
      _autoPublishStep.value = 2
      val imported = MediaAndQrUtils.importMetadataFromUrl(normalizedUrl).getOrNull()
      val urlDetected = FirebaseGroupRepository.detectPostTypeAndPlatform(normalizedUrl)
      val resolvedPlatform = imported?.detectedPlatform ?: urlDetected?.second ?: GroupPlatform.TELEGRAM
      val resolvedType = preferredType ?: imported?.detectedType ?: urlDetected?.first ?: PostType.GROUP

      val rawSlugName =
        normalizedUrl
          .substringAfter("t.me/", "")
          .substringAfter("whatsapp.com/channel/", "")
          .substringAfter("chat.whatsapp.com/", "")
          .trimStart('+')
          .substringBefore('?')
          .replace('_', ' ')
          .take(40)
          .let { slug ->
            if (slug.isBlank() || (resolvedPlatform == GroupPlatform.WHATSAPP && slug.length > 18)) {
              ""
            } else {
              slug.replaceFirstChar { ch -> if (ch.isLowerCase()) ch.uppercase() else ch.toString() }
            }
          }

      val resolvedName =
        listOfNotNull(
          imported?.title?.trim()?.takeIf { it.length >= 2 },
          titleHint.takeIf { it.length >= 2 },
          rawSlugName.takeIf { it.length >= 2 },
        ).firstOrNull()
          ?: if (resolvedType == PostType.CHANNEL) "Telegram / WhatsApp Channel" else "Community Group"

      // Step 3: AI Autofill + AI Safety Audit
      _autoPublishStep.value = 3
      val cats = publicCategories.value.ifEmpty { FirebaseGroupRepository.DEFAULT_ADMIN_CATEGORIES }
      val appLang = preferences.value.language
      val autofill =
        aiEngine.smartAutoFill(
          name = resolvedName,
          inviteUrl = normalizedUrl,
          categories = cats,
          appLanguage = appLang,
          preferredType = resolvedType,
        )
      val shortDesc =
        imported?.description?.trim()?.take(240)?.takeIf { it.length >= 12 }
          ?: autofill.shortDescription
      val fullDesc =
        buildString {
          val importedDesc = imported?.description?.trim().orEmpty()
          if (importedDesc.isNotBlank()) {
            append(importedDesc)
            if (!autofill.fullDescription.contains(importedDesc, ignoreCase = true)) {
              append("\n\n")
              append(autofill.fullDescription)
            }
          } else {
            append(autofill.fullDescription)
          }
        }.take(1900)

      val safety =
        aiEngine.analyzeSafety(
          name = resolvedName,
          shortDescription = shortDesc,
          fullDescription = fullDesc,
          inviteUrl = normalizedUrl,
          appLanguage = appLang,
        )

      // Step 4: Publish immediately if AI approves, otherwise queue for moderation
      _autoPublishStep.value = 4
      val canAutoApprove = safety.isLikelySafe && safety.safetyScore >= 70
      val submitRes =
        firebaseRepository.submitUserGroup(
          name = resolvedName.take(100),
          shortDescription = shortDesc.take(240),
          fullDescription = fullDesc,
          postType = resolvedType,
          platform = resolvedPlatform,
          categoryId = autofill.categoryId,
          inviteUrl = normalizedUrl,
          coverData = imported?.coverData,
          coverUrl = imported?.imageUrl?.takeIf { imported.coverData.isNullOrBlank() },
          groupLanguage = autofill.detectedLanguage,
          country = "INTL",
          tags = autofill.tags.take(3),
          memberCount = 0,
          customIconKey = autofill.iconKey,
          aiSafetyScore = safety.safetyScore,
          aiSummary = safety.summary,
          autoApprove = canAutoApprove,
        )
      _autoPublishStep.value = 0

      submitRes.fold(
        onSuccess = { res ->
          prefsRepository.incrementSubmissionsCount()
          if (res.autoApproved) {
            AutoPublishOutcome.PublishedImmediately(
              groupId = res.groupId,
              name = resolvedName,
              postType = resolvedType,
              platform = resolvedPlatform,
              safetyScore = res.safetyScore,
              categoryId = autofill.categoryId,
              shortDescription = shortDesc,
            )
          } else {
            AutoPublishOutcome.QueuedForReview(
              groupId = res.groupId,
              name = resolvedName,
              safetyScore = res.safetyScore,
              warnings = safety.warnings,
            )
          }
        },
        onFailure = { err ->
          AutoPublishOutcome.InvalidOrFailed(err.localizedMessage ?: "Failed to publish link")
        },
      )
    } catch (e: Exception) {
      _autoPublishStep.value = 0
      AutoPublishOutcome.InvalidOrFailed(e.localizedMessage ?: "Error processing invite link")
    }
  }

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
    firebaseRepository.updateMyPost(
      groupId = groupId,
      name = name,
      shortDescription = shortDescription,
      fullDescription = fullDescription,
      postType = postType,
      platform = platform,
      categoryId = categoryId,
      inviteUrl = inviteUrl,
      coverData = coverData,
      coverUrl = coverUrl,
      groupLanguage = groupLanguage,
      country = country,
      tags = tags.take(3),
      memberCount = memberCount,
      customIconKey = customIconKey,
    )

  suspend fun deleteMyGroup(groupId: String): Result<Unit> =
    firebaseRepository.deleteMyGroup(groupId)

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
    firebaseRepository.adminSaveGroup(
      existingId,
      name,
      shortDescription,
      fullDescription,
      postType,
      platform,
      categoryId,
      inviteUrl,
      coverData,
      coverUrl,
      language,
      country,
      tags,
      memberCount,
      status,
      isVisible,
      isVerified,
      isFeatured,
    )

  suspend fun adminFixOldPostsType(): Result<Int> =
    firebaseRepository.adminFixOldPostsType()

  fun adminSetOwnerNote(groupId: String, note: String) {
    viewModelScope.launch { firebaseRepository.adminSetOwnerNote(groupId, note) }
  }

  fun adminDeleteGroup(groupId: String) {
    viewModelScope.launch { firebaseRepository.adminDeleteGroup(groupId) }
  }

  fun adminApproveGroup(groupId: String) {
    viewModelScope.launch {
      firebaseRepository.adminSetGroupStatus(groupId, GroupStatus.APPROVED, isVisible = true)
    }
  }

  fun adminRejectGroup(groupId: String, reason: String = "") {
    viewModelScope.launch {
      firebaseRepository.adminSetGroupStatus(
        groupId = groupId,
        status = GroupStatus.REJECTED,
        isVisible = false,
        rejectionReason = reason,
      )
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

  fun adminDismissReportsForGroup(groupReports: GroupedPostReports) {
    viewModelScope.launch {
      firebaseRepository.adminDismissReportsForGroup(groupReports.reports.map { it.id })
    }
  }

  fun adminHideGroupAndResolveReports(groupReports: GroupedPostReports) {
    viewModelScope.launch {
      firebaseRepository.adminHideGroupAndResolveReports(
        groupReports.groupId,
        groupReports.reports.map { it.id },
      )
    }
  }

  fun adminDeleteGroupAndResolveReports(groupReports: GroupedPostReports) {
    viewModelScope.launch {
      firebaseRepository.adminDeleteGroupAndResolveReports(
        groupReports.groupId,
        groupReports.reports.map { it.id },
      )
    }
  }

  fun adminDeleteReview(review: GroupReview) {
    viewModelScope.launch { firebaseRepository.adminDeleteReview(review) }
  }

  fun adminDismissReviewReport(reportId: String) {
    viewModelScope.launch { firebaseRepository.adminDismissReviewReport(reportId) }
  }

  fun adminDeleteReportedReview(report: GroupReviewReport) {
    viewModelScope.launch { firebaseRepository.adminDeleteReportedReview(report) }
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
    firebaseRepository.adminSaveCategory(existingId, nameAr, nameEn, nameFr, iconKey, colorHex, parentId, order, isVisible)

  suspend fun adminMergeCategories(sourceId: String, targetId: String): Result<Int> =
    firebaseRepository.adminMergeCategories(sourceId, targetId)

  fun adminApproveCategorySuggestion(suggestion: CategorySuggestion) {
    viewModelScope.launch {
      val nextOrder = (adminCategories.value.maxOfOrNull { it.order } ?: 0) + 1
      firebaseRepository.adminApproveCategorySuggestion(suggestion, nextOrder)
    }
  }

  fun adminRejectCategorySuggestion(suggestionId: String) {
    viewModelScope.launch { firebaseRepository.adminRejectCategorySuggestion(suggestionId) }
  }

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

  fun onCommunitySearchQueryChanged(query: String) {
    _communitySearchQuery.value = query
  }

  fun setManualOfflineMode(enabled: Boolean) {
    viewModelScope.launch {
      prefsRepository.setManualOfflineMode(enabled)
      if (!enabled && isNetworkConnected()) {
        syncEngine.syncNow(force = true)
      }
    }
  }

  fun syncCommunityNow() {
    viewModelScope.launch(Dispatchers.IO) {
      syncEngine.syncNow(force = true)
    }
  }

  fun observeCommunitySpace(spaceId: String): Flow<CommunitySpace?> =
    communityRepository.observeSpace(spaceId)

  fun observeChannelPosts(spaceId: String, query: String, limit: Int): Flow<List<ChannelPost>> =
    communityRepository.observePosts(spaceId, query, limit)

  fun observeGroupMessages(spaceId: String, query: String, limit: Int): Flow<List<GroupChatMessage>> =
    communityRepository.observeMessages(spaceId, query, limit)

  fun observeSpaceMembers(spaceId: String): Flow<List<SpaceMember>> =
    communityRepository.observeMembers(spaceId)

  suspend fun createCommunitySpace(
    name: String,
    description: String,
    kind: SpaceKind,
    visibility: SpaceVisibility,
    categoryId: String,
    isLocalOnly: Boolean,
    avatarUri: Uri?,
    coverUri: Uri?,
  ): Result<CommunitySpace> {
    val uid = currentCommunityUserId()
    val displayName = preferences.value.localDisplayName.ifBlank { authState.value.email ?: "Member" }
    val spaceTempId = UUID.randomUUID().toString()
    val avatarPath =
      avatarUri?.let { localMediaStorage.saveImageUri(it, spaceTempId, "avatar_$spaceTempId", 480).getOrNull()?.localPath }
    val coverPath =
      coverUri?.let { localMediaStorage.saveImageUri(it, spaceTempId, "cover_$spaceTempId", 1080).getOrNull()?.localPath }
    val res =
      communityRepository.createSpace(
        name = name,
        description = description,
        kind = kind,
        visibility = visibility,
        categoryId = categoryId,
        isLocalOnly = isLocalOnly,
        ownerId = uid,
        ownerName = displayName,
        avatarPath = avatarPath,
        coverPath = coverPath,
      )
    if (res.isSuccess && !isLocalOnly && !preferences.value.manualOfflineMode) {
      syncCommunityNow()
    }
    return res
  }

  suspend fun joinSpaceByInviteCode(code: String): Result<CommunitySpace> {
    val uid = spaceSyncRemote.ensureUid()
    val displayName = preferences.value.localDisplayName.ifBlank { authState.value.email ?: "Member" }
    val res = spaceSyncRemote.joinSpaceByInviteCode(code, uid, displayName)
    res.onSuccess { joined ->
      database.communityDao().upsertSpace(com.example.data.local.CommunitySpaceEntity.fromDomain(joined))
      syncCommunityNow()
    }
    return res
  }

  fun toggleSpaceSubscribe(spaceId: String) {
    viewModelScope.launch {
      val uid = currentCommunityUserId()
      val displayName = preferences.value.localDisplayName.ifBlank { "Member" }
      communityRepository.toggleSubscribeOrJoin(spaceId, uid, displayName)
      if (!preferences.value.manualOfflineMode) syncCommunityNow()
    }
  }

  fun toggleSpaceFavorite(spaceId: String) {
    viewModelScope.launch { communityRepository.toggleSpaceFavorite(spaceId) }
  }

  fun toggleSpaceMuted(spaceId: String) {
    viewModelScope.launch { communityRepository.toggleSpaceMuted(spaceId) }
  }

  suspend fun deleteCommunitySpace(spaceId: String): Result<Unit> {
    val res = communityRepository.deleteSpace(spaceId, currentCommunityUserId())
    if (res.isSuccess && !preferences.value.manualOfflineMode) syncCommunityNow()
    return res
  }

  suspend fun publishChannelPost(
    spaceId: String,
    title: String,
    content: String,
    mediaType: PostMediaType,
    linkUrl: String,
    mediaUri: Uri?,
  ): Result<ChannelPost> {
    val postId = UUID.randomUUID().toString()
    val attachment =
      mediaUri?.let { uri ->
        val attRes =
          if (mediaType == PostMediaType.IMAGE) {
            localMediaStorage.saveImageUri(uri, spaceId, postId)
          } else {
            localMediaStorage.saveGenericUri(uri, spaceId, postId)
          }
        if (attRes.isFailure) return Result.failure(attRes.exceptionOrNull()!!)
        attRes.getOrNull()
      }
    val res =
      communityRepository.createChannelPost(
        spaceId = spaceId,
        authorId = currentCommunityUserId(),
        authorName = preferences.value.localDisplayName.ifBlank { authState.value.email ?: "Admin" },
        title = title,
        content = content,
        mediaType = mediaType,
        linkUrl = linkUrl,
        attachment = attachment,
      )
    if (res.isSuccess && !preferences.value.manualOfflineMode) syncCommunityNow()
    return res
  }

  suspend fun editChannelPost(postId: String, title: String, content: String, linkUrl: String): Result<ChannelPost> {
    val res = communityRepository.editChannelPost(postId, currentCommunityUserId(), title, content, linkUrl)
    if (res.isSuccess && !preferences.value.manualOfflineMode) syncCommunityNow()
    return res
  }

  suspend fun deleteChannelPost(postId: String): Result<Unit> {
    val res = communityRepository.deleteChannelPost(postId, currentCommunityUserId())
    if (res.isSuccess && !preferences.value.manualOfflineMode) syncCommunityNow()
    return res
  }

  suspend fun togglePinChannelPost(postId: String): Result<Boolean> {
    val res = communityRepository.togglePinPost(postId, currentCommunityUserId())
    if (res.isSuccess && !preferences.value.manualOfflineMode) syncCommunityNow()
    return res
  }

  fun toggleSaveOfflinePost(postId: String) {
    viewModelScope.launch { communityRepository.toggleSavePostOffline(postId) }
  }

  suspend fun sendGroupChatMessage(
    spaceId: String,
    text: String,
    messageType: MessageType,
    attachmentUri: Uri?,
    replyTo: GroupChatMessage?,
  ): Result<GroupChatMessage> {
    val msgId = UUID.randomUUID().toString()
    val attachment =
      attachmentUri?.let { uri ->
        val attRes =
          if (messageType == MessageType.IMAGE) {
            localMediaStorage.saveImageUri(uri, spaceId, msgId)
          } else {
            localMediaStorage.saveGenericUri(uri, spaceId, msgId)
          }
        if (attRes.isFailure) return Result.failure(attRes.exceptionOrNull()!!)
        attRes.getOrNull()
      }
    val res =
      communityRepository.sendChatMessage(
        spaceId = spaceId,
        senderId = currentCommunityUserId(),
        senderName = preferences.value.localDisplayName.ifBlank { authState.value.email ?: "Member" },
        text = text,
        messageType = messageType,
        attachment = attachment,
        replyToMessageId = replyTo?.id,
        replyPreviewText = replyTo?.text?.take(80),
      )
    if (res.isSuccess && !preferences.value.manualOfflineMode) syncCommunityNow()
    return res
  }

  suspend fun editGroupChatMessage(messageId: String, newText: String): Result<GroupChatMessage> {
    val res = communityRepository.editChatMessage(messageId, currentCommunityUserId(), newText)
    if (res.isSuccess && !preferences.value.manualOfflineMode) syncCommunityNow()
    return res
  }

  suspend fun deleteGroupChatMessage(messageId: String): Result<Unit> {
    val res = communityRepository.deleteChatMessage(messageId, currentCommunityUserId())
    if (res.isSuccess && !preferences.value.manualOfflineMode) syncCommunityNow()
    return res
  }

  suspend fun togglePinGroupChatMessage(messageId: String): Result<Boolean> {
    val res = communityRepository.togglePinMessage(messageId, currentCommunityUserId())
    if (res.isSuccess && !preferences.value.manualOfflineMode) syncCommunityNow()
    return res
  }

  suspend fun addOrUpdateSpaceMember(
    spaceId: String,
    memberUserId: String,
    displayName: String,
    role: MemberRole,
  ): Result<SpaceMember> {
    val res = communityRepository.addOrUpdateMember(spaceId, currentCommunityUserId(), memberUserId, displayName, role)
    if (res.isSuccess && !preferences.value.manualOfflineMode) syncCommunityNow()
    return res
  }

  suspend fun removeSpaceMember(spaceId: String, targetUserId: String): Result<Unit> {
    val res = communityRepository.removeMember(spaceId, currentCommunityUserId(), targetUserId)
    if (res.isSuccess && !preferences.value.manualOfflineMode) syncCommunityNow()
    return res
  }

  // --- Nearby P2P Actions ---
  fun refreshNearbyPermissions() {
    _hasNearbyBluetoothPerm.value = nearbyManager.hasBluetoothPermission()
    _hasNearbyWifiPerm.value = nearbyManager.hasWifiDirectPermission()
  }

  fun startNearbyHosting() {
    val name = preferences.value.localDisplayName.ifBlank { android.os.Build.MODEL ?: "GroupHub" }
    nearbyManager.startHostingSession(name)
  }

  fun startNearbyScan() {
    nearbyManager.startDiscovery()
  }

  fun connectToNearbyPeer(peer: NearbyPeerDevice) {
    nearbyManager.connectToPeer(peer)
  }

  fun disconnectNearby() {
    nearbyManager.disconnect()
  }

  suspend fun sendNearbyText(targetSpace: CommunitySpace?, text: String): Result<Unit> {
    val clean = text.trim()
    if (clean.isEmpty()) return Result.failure(IllegalArgumentException("EMPTY"))
    val spaceId = targetSpace?.id ?: "nearby_default_group"
    val spaceName = targetSpace?.name ?: "Nearby Local Group"
    val packet =
      NearbyPacket(
        senderId = currentCommunityUserId(),
        senderName = preferences.value.localDisplayName.ifBlank { android.os.Build.MODEL ?: "Peer" },
        targetSpaceId = spaceId,
        targetSpaceName = spaceName,
        targetSpaceKind = SpaceKind.GROUP,
        payloadType = MessageType.TEXT,
        text = clean,
      )
    val sendRes = nearbyManager.sendPacket(packet)
    if (sendRes.isSuccess) {
      communityRepository.ingestNearbyPacket(packet, null)
    }
    return sendRes
  }

  suspend fun sendNearbyFile(targetSpace: CommunitySpace?, uri: Uri, isImage: Boolean): Result<Unit> {
    val spaceId = targetSpace?.id ?: "nearby_default_group"
    val spaceName = targetSpace?.name ?: "Nearby Local Group"
    val packetId = UUID.randomUUID().toString()
    val saved =
      if (isImage) {
        localMediaStorage.saveImageUri(uri, spaceId, packetId, 960)
      } else {
        localMediaStorage.saveGenericUri(uri, spaceId, packetId)
      }.getOrElse { return Result.failure(it) }

    val bytes =
      localMediaStorage.readFileBytesBounded(saved.localPath, MediaValidationPolicy.MAX_NEARBY_FILE_BYTES)
        ?: return Result.failure(IllegalArgumentException("FILE_TOO_LARGE"))

    val encoded = android.util.Base64.encodeToString(bytes, android.util.Base64.NO_WRAP)
    val packet =
      NearbyPacket(
        packetId = packetId,
        senderId = currentCommunityUserId(),
        senderName = preferences.value.localDisplayName.ifBlank { android.os.Build.MODEL ?: "Peer" },
        targetSpaceId = spaceId,
        targetSpaceName = spaceName,
        targetSpaceKind = SpaceKind.GROUP,
        payloadType = if (isImage) MessageType.IMAGE else MessageType.FILE,
        text = saved.fileName,
        fileName = saved.fileName,
        mimeType = saved.mimeType,
        fileBase64 = encoded,
      )
    val sendRes = nearbyManager.sendPacket(packet)
    if (sendRes.isSuccess) {
      communityRepository.ingestNearbyPacket(packet, saved)
    }
    return sendRes
  }

  fun currentCommunityUserId(): String = authState.value.uid ?: "local_device_owner"

  override fun onCleared() {
    super.onCleared()
    syncEngine.unregister()
    nearbyManager.disconnect()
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
