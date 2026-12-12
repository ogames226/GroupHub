package com.example

import android.graphics.Color as AndroidColor
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.example.i18n.stringsFor
import com.example.model.GroupStatus
import com.example.model.PlatformFilter
import com.example.ui.GroupHubViewModel
import com.example.ui.components.BottomNavTab
import com.example.ui.components.CosmicBackground
import com.example.ui.components.GroupHubBottomBar
import com.example.ui.navigation.AdminLoginRoute
import com.example.ui.navigation.AdminPanelRoute
import com.example.ui.navigation.CategoriesRoute
import com.example.ui.navigation.FavoritesRoute
import com.example.ui.navigation.GroupDetailsRoute
import com.example.ui.navigation.HomeRoute
import com.example.ui.navigation.MyGroupsRoute
import com.example.ui.navigation.NotificationsRoute
import com.example.ui.navigation.PublishGroupRoute
import com.example.ui.navigation.SettingsRoute
import com.example.ui.screens.AdminLoginScreen
import com.example.ui.screens.AdminPanelScreen
import com.example.ui.screens.CategoriesScreen
import com.example.ui.screens.FavoritesScreen
import com.example.ui.screens.GroupDetailsScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.MyGroupsScreen
import com.example.ui.screens.NotificationsScreen
import com.example.ui.screens.PublishGroupScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.GroupHubTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    runCatching { enableEdgeToEdge() }
    setContent {
      val viewModel: GroupHubViewModel = viewModel()
      val preferences by viewModel.preferences.collectAsStateWithLifecycle()

      LaunchedEffect(preferences.darkMode) {
        runCatching {
          val barStyle =
            if (preferences.darkMode) {
              SystemBarStyle.dark(AndroidColor.TRANSPARENT)
            } else {
              SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT)
            }
          enableEdgeToEdge(statusBarStyle = barStyle, navigationBarStyle = barStyle)
        }
      }

      GroupHubTheme(
        darkTheme = preferences.darkMode,
        language = preferences.language,
      ) {
        GroupHubApp(viewModel = viewModel)
      }
    }
  }
}

@Composable
fun GroupHubApp(viewModel: GroupHubViewModel) {
  val navController = rememberNavController()
  val backStackEntry by navController.currentBackStackEntryAsState()
  val currentDestination = backStackEntry?.destination
  val snackbarHostState = remember { SnackbarHostState() }
  val scope = rememberCoroutineScope()

  val preferences by viewModel.preferences.collectAsStateWithLifecycle()
  val authState by viewModel.authState.collectAsStateWithLifecycle()
  val filteredGroupsState by viewModel.filteredGroupsState.collectAsStateWithLifecycle()
  val featuredGroups by viewModel.featuredGroups.collectAsStateWithLifecycle()
  val weeklyTrendingGroups by viewModel.weeklyTrendingGroups.collectAsStateWithLifecycle()
  val availableTags by viewModel.availableTags.collectAsStateWithLifecycle()
  val categoryGroupCounts by viewModel.categoryGroupCounts.collectAsStateWithLifecycle()
  val recentlyViewed by viewModel.recentlyViewed.collectAsStateWithLifecycle()
  val categoriesState by viewModel.categoriesState.collectAsStateWithLifecycle()
  val publicCategories by viewModel.publicCategories.collectAsStateWithLifecycle()
  val favoriteGroups by viewModel.favoriteGroups.collectAsStateWithLifecycle()
  val remindLaterIds by viewModel.remindLaterIds.collectAsStateWithLifecycle()
  val remindLaterGroups by viewModel.remindLaterGroups.collectAsStateWithLifecycle()
  val aiRemainingUses by viewModel.aiRemainingUses.collectAsStateWithLifecycle()
  val myGroups by viewModel.myGroups.collectAsStateWithLifecycle()
  val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
  val postTypeFilter by viewModel.postTypeFilter.collectAsStateWithLifecycle()
  val platformFilter by viewModel.platformFilter.collectAsStateWithLifecycle()
  val selectedCategoryId by viewModel.selectedCategoryId.collectAsStateWithLifecycle()
  val selectedTagFilter by viewModel.selectedTagFilter.collectAsStateWithLifecycle()
  val selectedLanguageFilter by viewModel.selectedLanguageFilter.collectAsStateWithLifecycle()
  val selectedCountryFilter by viewModel.selectedCountryFilter.collectAsStateWithLifecycle()
  val sortOption by viewModel.sortOption.collectAsStateWithLifecycle()
  val hasMoreGroups by viewModel.hasMoreGroups.collectAsStateWithLifecycle()
  val isOfflineMode by viewModel.isOfflineMode.collectAsStateWithLifecycle()
  val isRefreshing by viewModel.isRefreshing.collectAsStateWithLifecycle()
  val announcementsState by viewModel.announcementsState.collectAsStateWithLifecycle()
  val unreadAlertCount by viewModel.unreadAlertCount.collectAsStateWithLifecycle()

  val adminStats by viewModel.adminStats.collectAsStateWithLifecycle()
  val adminGroups by viewModel.adminGroups.collectAsStateWithLifecycle()
  val adminCategories by viewModel.adminCategories.collectAsStateWithLifecycle()
  val adminCategorySuggestions by viewModel.adminCategorySuggestions.collectAsStateWithLifecycle()
  val adminGroupedReports by viewModel.adminGroupedReports.collectAsStateWithLifecycle()
  val adminReviews by viewModel.adminReviews.collectAsStateWithLifecycle()
  val adminReviewReports by viewModel.adminReviewReports.collectAsStateWithLifecycle()
  val adminAnnouncements by viewModel.adminAnnouncements.collectAsStateWithLifecycle()

  val strings = remember(preferences.language) { stringsFor(preferences.language) }
  val myPendingCount = remember(myGroups) { myGroups.count { it.status == GroupStatus.PENDING } }

  val showBottomBar =
    currentDestination?.let { dest ->
      dest.hasRoute<HomeRoute>() ||
        dest.hasRoute<CategoriesRoute>() ||
        dest.hasRoute<FavoritesRoute>() ||
        dest.hasRoute<NotificationsRoute>() ||
        dest.hasRoute<SettingsRoute>()
    } ?: true

  val selectedTab =
    when {
      currentDestination?.hasRoute<HomeRoute>() == true ||
        currentDestination?.hasRoute<CategoriesRoute>() == true -> BottomNavTab.GROUPS
      currentDestination?.hasRoute<NotificationsRoute>() == true -> BottomNavTab.NOTIFICATIONS
      currentDestination?.hasRoute<FavoritesRoute>() == true -> BottomNavTab.FAVORITES
      currentDestination?.hasRoute<SettingsRoute>() == true -> BottomNavTab.SETTINGS
      else -> null
    }

  fun navigateTab(route: Any) {
    navController.navigate(route) {
      popUpTo(navController.graph.findStartDestination().id) { saveState = true }
      launchSingleTop = true
      restoreState = true
    }
  }

  CosmicBackground {
    Scaffold(
      containerColor = Color.Transparent,
      contentWindowInsets = WindowInsets(0, 0, 0, 0),
      snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
      bottomBar = {
        if (showBottomBar) {
          GroupHubBottomBar(
            selectedTab = selectedTab,
            unreadAlertCount = unreadAlertCount,
            strings = strings,
            onSelectTab = { tab ->
              when (tab) {
                BottomNavTab.GROUPS -> navigateTab(HomeRoute)
                BottomNavTab.NOTIFICATIONS -> navigateTab(NotificationsRoute)
                BottomNavTab.FAVORITES -> navigateTab(FavoritesRoute)
                BottomNavTab.SETTINGS -> navigateTab(SettingsRoute)
              }
            },
            onPublishClick = { navController.navigate(PublishGroupRoute()) },
          )
        }
      },
    ) { innerPadding ->
      Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
        NavHost(
          navController = navController,
          startDestination = HomeRoute,
          enterTransition = {
            fadeIn(animationSpec = tween(200)) +
              slideInHorizontally(animationSpec = tween(220)) { it / 12 }
          },
          exitTransition = { fadeOut(animationSpec = tween(160)) },
          popEnterTransition = { fadeIn(animationSpec = tween(180)) },
          popExitTransition = {
            fadeOut(animationSpec = tween(160)) +
              slideOutHorizontally(animationSpec = tween(200)) { it / 12 }
          },
        ) {
          composable<HomeRoute> {
            HomeScreen(
              groupsState = filteredGroupsState,
              featuredGroups = featuredGroups,
              weeklyTrendingGroups = weeklyTrendingGroups,
              recentlyViewed = recentlyViewed,
              categories = publicCategories,
              categoryCounts = categoryGroupCounts,
              availableTags = availableTags,
              searchQuery = searchQuery,
              searchHistory = preferences.searchHistory,
              isGridView = preferences.isGridView,
              postTypeFilter = postTypeFilter,
              platformFilter = platformFilter,
              selectedCategoryId = selectedCategoryId,
              selectedTagFilter = selectedTagFilter,
              selectedLanguageFilter = selectedLanguageFilter,
              selectedCountryFilter = selectedCountryFilter,
              sortOption = sortOption,
              hasMoreGroups = hasMoreGroups,
              isOffline = isOfflineMode,
              unreadAlertCount = unreadAlertCount,
              isRefreshing = isRefreshing,
              remindLaterIds = remindLaterIds,
              aiRemainingUses = aiRemainingUses,
              language = preferences.language,
              strings = strings,
              onSearchQueryChanged = viewModel::onSearchQueryChanged,
              onRecordSearchHistory = viewModel::addSearchHistory,
              onRemoveSearchHistoryItem = viewModel::removeSearchHistoryItem,
              onClearSearchHistory = viewModel::clearSearchHistoryOnly,
              onToggleGridView = viewModel::setGridView,
              onSelectLanguage = viewModel::setLanguage,
              onPostTypeFilterSelected = viewModel::onPostTypeFilterSelected,
              onPlatformFilterSelected = viewModel::onPlatformFilterSelected,
              onCategorySelected = viewModel::onCategorySelected,
              onClearCategoryFilter = { viewModel.onCategorySelected(null) },
              onTagFilterSelected = viewModel::onTagFilterSelected,
              onLanguageFilterSelected = viewModel::onLanguageFilterSelected,
              onCountryFilterSelected = viewModel::onCountryFilterSelected,
              onSortOptionSelected = viewModel::onSortOptionSelected,
              onResetFilters = viewModel::resetAllFilters,
              onLoadMore = viewModel::loadMoreGroups,
              onRetry = viewModel::retryConnections,
              onRefresh = viewModel::refreshGroups,
              onOpenCategories = { navController.navigate(CategoriesRoute) },
              onOpenNotifications = { navigateTab(NotificationsRoute) },
              onRandomDiscovery = {
                val randomGroup = viewModel.pickRandomGroup()
                if (randomGroup != null) {
                  navController.navigate(GroupDetailsRoute(randomGroup.id))
                } else {
                  scope.launch { snackbarHostState.showSnackbar(strings.emptyGroupsTitle) }
                }
              },
              onQrCodeScanned = { raw ->
                val matched = viewModel.findGroupByInviteUrl(raw)
                when {
                  matched != null -> navController.navigate(GroupDetailsRoute(matched.id))
                  GroupHubViewModel.isValidInviteUrl(raw) ->
                    navController.navigate(PublishGroupRoute(initialInviteUrl = raw))
                  else -> scope.launch { snackbarHostState.showSnackbar(strings.scanQrInvalidInvite) }
                }
              },
              onAskAiAssistant = viewModel::askAiAssistant,
              onSmartSearch = viewModel::smartSearchWithAi,
              onSubmitReport = viewModel::submitReport,
              onToggleRemindLater = viewModel::toggleRemindLater,
              onGroupClick = { group -> navController.navigate(GroupDetailsRoute(group.id)) },
              onToggleFavorite = viewModel::toggleFavorite,
              onShowMessage = { msg -> scope.launch { snackbarHostState.showSnackbar(msg) } },
            )
          }

          composable<CategoriesRoute> {
            CategoriesScreen(
              categoriesState = categoriesState,
              categoryCounts = categoryGroupCounts,
              language = preferences.language,
              strings = strings,
              onBack = { navController.popBackStack() },
              onRetry = viewModel::retryConnections,
              onCategorySelected = { category ->
                viewModel.onCategorySelected(category.id)
                navController.popBackStack()
              },
              onBrowseAll = {
                viewModel.onCategorySelected(null)
                viewModel.onPlatformFilterSelected(PlatformFilter.ALL)
                navController.popBackStack()
              },
              onSuggestCategory = viewModel::submitCategorySuggestion,
              onShowMessage = { msg -> scope.launch { snackbarHostState.showSnackbar(msg) } },
            )
          }

          composable<FavoritesRoute> {
            FavoritesScreen(
              favorites = favoriteGroups,
              remindLaterGroups = remindLaterGroups,
              recentlyViewed = recentlyViewed,
              categories = publicCategories,
              customFolders = preferences.favoriteFolders,
              language = preferences.language,
              strings = strings,
              onAddFolder = viewModel::addFavoriteFolder,
              onAssignFolder = viewModel::assignFavoriteFolder,
              onExportLists = viewModel::exportFavoritesText,
              onGroupClick = { group -> navController.navigate(GroupDetailsRoute(group.id)) },
              onToggleFavorite = viewModel::toggleFavorite,
              onRemoveRemindLater = viewModel::removeRemindLater,
            )
          }

          composable<NotificationsRoute> {
            NotificationsScreen(
              preferences = preferences,
              announcementsState = announcementsState,
              strings = strings,
              onToggleGroupNotifications = viewModel::setGroupNotifications,
              onToggleFeaturedOnly = viewModel::setFeaturedNotificationsOnly,
              onSelectMode = viewModel::setNotificationMode,
              onSelectTone = viewModel::setNotificationTone,
              onRetry = viewModel::retryConnections,
              onMarkAllRead = viewModel::markAllAlertsRead,
              onAnnouncementClick = { announcement ->
                viewModel.markAlertRead(announcement.id)
                announcement.targetGroupId?.let { targetId ->
                  navController.navigate(GroupDetailsRoute(targetId))
                }
              },
            )
          }

          composable<SettingsRoute> {
            SettingsScreen(
              preferences = preferences,
              authState = authState,
              myPostsCount = myGroups.size,
              pendingPostsCount = myPendingCount,
              strings = strings,
              onOpenMyGroups = { navController.navigate(MyGroupsRoute) },
              onOpenAdmin = {
                if (authState.isAdmin) {
                  navController.navigate(AdminPanelRoute)
                } else {
                  navController.navigate(AdminLoginRoute)
                }
              },
              onSelectLanguage = viewModel::setLanguage,
              onToggleDarkMode = viewModel::setDarkMode,
              onToggleSafeLinks = viewModel::setSafeLinkCheck,
              onToggleHideBadge = viewModel::setHideModeratorBadge,
              onClearHistory = {
                viewModel.clearHistory()
                scope.launch { snackbarHostState.showSnackbar(strings.privacyClearedToast) }
              },
            )
          }

          composable<MyGroupsRoute> {
            MyGroupsScreen(
              myGroups = myGroups,
              categories = publicCategories,
              language = preferences.language,
              strings = strings,
              onBack = { navController.popBackStack() },
              onPublishNew = { navController.navigate(PublishGroupRoute()) },
              onOpenGroup = { group -> navController.navigate(GroupDetailsRoute(group.id)) },
              onEditGroup = { group -> navController.navigate(PublishGroupRoute(editGroupId = group.id)) },
              onDeleteGroup = viewModel::deleteMyGroup,
              onShowMessage = { msg -> scope.launch { snackbarHostState.showSnackbar(msg) } },
            )
          }

          composable<PublishGroupRoute> { backStack ->
            val route = backStack.toRoute<PublishGroupRoute>()
            val editingGroup =
              remember(route.editGroupId, myGroups) {
                route.editGroupId?.let { id -> myGroups.firstOrNull { it.id == id } }
              }
            PublishGroupScreen(
              categories = publicCategories,
              savedDraft = preferences.publishDraft,
              editingGroup = editingGroup,
              pendingCount = myPendingCount,
              aiRemainingUses = aiRemainingUses,
              language = preferences.language,
              strings = strings,
              initialInviteUrl = route.initialInviteUrl,
              onBack = { navController.popBackStack() },
              onOpenMyGroups = { navController.navigate(MyGroupsRoute) },
              onSaveDraft = viewModel::savePublishDraft,
              onClearDraft = viewModel::clearPublishDraft,
              onCompressCover = viewModel::compressCoverImage,
              onImportFromLink = viewModel::importMetadataFromLink,
              onCheckDuplicateInvite = viewModel::checkDuplicateInviteUrl,
              onAiAutoFill = viewModel::aiAutoFillGroup,
              onGenerateThreeTones = viewModel::generateAiThreeTones,
              onRewriteText = viewModel::rewriteTextWithAi,
              onSuggestCategoryAndTags = viewModel::suggestCategoryAndTagsWithAi,
              onDetectLanguage = viewModel::detectLanguageWithAi,
              onAnalyzeSafety = viewModel::analyzeSafety,
              onSuggestCategory = viewModel::submitCategorySuggestion,
              onSubmitGroup = viewModel::submitUserGroup,
              onUpdatePost = viewModel::updateMyPost,
              onSuccess = { msg ->
                scope.launch { snackbarHostState.showSnackbar(msg) }
                navController.popBackStack()
              },
              onShowMessage = { msg -> scope.launch { snackbarHostState.showSnackbar(msg) } },
            )
          }

          composable<GroupDetailsRoute> { backStack ->
            val route = backStack.toRoute<GroupDetailsRoute>()
            val group by viewModel.observeGroup(route.groupId).collectAsStateWithLifecycle(initialValue = null)
            val reviews by viewModel.observeGroupReviews(route.groupId).collectAsStateWithLifecycle(initialValue = emptyList())
            val similarGroups =
              remember(group, filteredGroupsState) {
                group?.let { viewModel.similarGroupsFor(it) } ?: emptyList()
              }
            GroupDetailsScreen(
              group = group,
              currentUid = authState.uid,
              categories = publicCategories,
              similarGroups = similarGroups,
              reviews = reviews,
              safeLinkCheckEnabled = preferences.safeLinkCheckEnabled,
              isSavedForLater = route.groupId in remindLaterIds,
              aiRemainingUses = aiRemainingUses,
              language = preferences.language,
              strings = strings,
              onBack = { navController.popBackStack() },
              onRecordRecentlyViewed = viewModel::recordRecentlyViewed,
              onJoinGroup = viewModel::trackJoinClick,
              onToggleFavorite = viewModel::toggleFavorite,
              onToggleRemindLater = viewModel::toggleRemindLater,
              onSummarizeOrTranslate = viewModel::summarizeOrTranslateGroup,
              onSubmitReview = viewModel::submitGroupReview,
              onDeleteReview = viewModel::deleteGroupReview,
              onReportReview = viewModel::reportReview,
              onSubmitReport = viewModel::submitReport,
              onSimilarGroupClick = { sim -> navController.navigate(GroupDetailsRoute(sim.id)) },
              onShowMessage = { msg -> scope.launch { snackbarHostState.showSnackbar(msg) } },
            )
          }

          composable<AdminLoginRoute> {
            LaunchedEffect(authState.isAdmin) {
              if (authState.isAdmin) {
                navController.navigate(AdminPanelRoute) {
                  popUpTo<AdminLoginRoute> { inclusive = true }
                }
              }
            }
            AdminLoginScreen(
              strings = strings,
              onBack = { navController.popBackStack() },
              onSignIn = viewModel::signInAdmin,
              onResetPassword = viewModel::sendAdminPasswordReset,
              onSuccess = {
                navController.navigate(AdminPanelRoute) {
                  popUpTo<AdminLoginRoute> { inclusive = true }
                }
              },
              onShowMessage = { msg -> scope.launch { snackbarHostState.showSnackbar(msg) } },
            )
          }

          composable<AdminPanelRoute> {
            LaunchedEffect(authState.isAdmin) {
              if (!authState.isAdmin) {
                navController.navigate(AdminLoginRoute) {
                  popUpTo<AdminPanelRoute> { inclusive = true }
                }
              }
            }
            if (authState.isAdmin) {
              AdminPanelScreen(
                stats = adminStats,
                groups = adminGroups,
                categories = adminCategories,
                categorySuggestions = adminCategorySuggestions,
                groupedReports = adminGroupedReports,
                reviews = adminReviews,
                reviewReports = adminReviewReports,
                announcements = adminAnnouncements,
                language = preferences.language,
                strings = strings,
                onBack = { navController.popBackStack() },
                onLogout = {
                  viewModel.signOutAdmin()
                  navController.popBackStack()
                },
                onSaveGroup = viewModel::adminSaveGroup,
                onFixOldPosts = viewModel::adminFixOldPostsType,
                onSetOwnerNote = viewModel::adminSetOwnerNote,
                onDeleteGroup = viewModel::adminDeleteGroup,
                onApproveGroup = viewModel::adminApproveGroup,
                onRejectGroup = viewModel::adminRejectGroup,
                onToggleVerified = viewModel::adminToggleVerified,
                onToggleFeatured = viewModel::adminToggleFeatured,
                onToggleVisible = viewModel::adminToggleVisible,
                onDismissReportsForGroup = viewModel::adminDismissReportsForGroup,
                onHideGroupAndResolveReports = viewModel::adminHideGroupAndResolveReports,
                onDeleteGroupAndResolveReports = viewModel::adminDeleteGroupAndResolveReports,
                onDeleteReview = viewModel::adminDeleteReview,
                onDismissReviewReport = viewModel::adminDismissReviewReport,
                onDeleteReportedReview = viewModel::adminDeleteReportedReview,
                onSaveCategory = viewModel::adminSaveCategory,
                onMergeCategories = viewModel::adminMergeCategories,
                onApproveCategorySuggestion = viewModel::adminApproveCategorySuggestion,
                onRejectCategorySuggestion = viewModel::adminRejectCategorySuggestion,
                onMoveCategoryUp = viewModel::adminMoveCategoryUp,
                onMoveCategoryDown = viewModel::adminMoveCategoryDown,
                onToggleCategoryVisibility = viewModel::adminToggleCategoryVisibility,
                onAddDefaultCategories = viewModel::adminAddDefaultCategories,
                onPublishAnnouncement = viewModel::adminPublishAnnouncement,
                onDeleteAnnouncement = viewModel::adminDeleteAnnouncement,
                onCompressCover = viewModel::compressCoverImage,
                onShowMessage = { msg -> scope.launch { snackbarHostState.showSnackbar(msg) } },
              )
            }
          }
        }
      }
    }
  }
}
