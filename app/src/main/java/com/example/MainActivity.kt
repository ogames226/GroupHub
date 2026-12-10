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
import com.example.model.PlatformFilter
import com.example.ui.GroupHubViewModel
import com.example.ui.components.BottomNavTab
import com.example.ui.components.CosmicBackground
import com.example.ui.components.GroupHubBottomBar
import com.example.ui.navigation.CategoriesRoute
import com.example.ui.navigation.FavoritesRoute
import com.example.ui.navigation.GroupDetailsRoute
import com.example.ui.navigation.HomeRoute
import com.example.ui.navigation.NotificationsRoute
import com.example.ui.navigation.PublishGroupRoute
import com.example.ui.navigation.SettingsRoute
import com.example.ui.screens.CategoriesScreen
import com.example.ui.screens.FavoritesScreen
import com.example.ui.screens.GroupDetailsScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.NotificationsScreen
import com.example.ui.screens.PublishGroupScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.GroupHubTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      val viewModel: GroupHubViewModel = viewModel()
      val preferences by viewModel.preferences.collectAsStateWithLifecycle()

      LaunchedEffect(preferences.darkMode) {
        val barStyle =
          if (preferences.darkMode) {
            SystemBarStyle.dark(AndroidColor.TRANSPARENT)
          } else {
            SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT)
          }
        enableEdgeToEdge(statusBarStyle = barStyle, navigationBarStyle = barStyle)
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
  val filteredGroups by viewModel.filteredGroups.collectAsStateWithLifecycle()
  val favoriteGroups by viewModel.favoriteGroups.collectAsStateWithLifecycle()
  val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
  val platformFilter by viewModel.platformFilter.collectAsStateWithLifecycle()
  val selectedCategory by viewModel.selectedCategory.collectAsStateWithLifecycle()
  val isRefreshing by viewModel.isRefreshing.collectAsStateWithLifecycle()
  val alerts by viewModel.alerts.collectAsStateWithLifecycle()
  val unreadAlertCount by viewModel.unreadAlertCount.collectAsStateWithLifecycle()

  val strings = remember(preferences.language) { stringsFor(preferences.language) }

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
            onPublishClick = { navController.navigate(PublishGroupRoute) },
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
              groups = filteredGroups,
              searchQuery = searchQuery,
              platformFilter = platformFilter,
              selectedCategory = selectedCategory,
              unreadAlertCount = unreadAlertCount,
              isRefreshing = isRefreshing,
              language = preferences.language,
              strings = strings,
              onSearchQueryChanged = viewModel::onSearchQueryChanged,
              onPlatformFilterSelected = viewModel::onPlatformFilterSelected,
              onClearCategoryFilter = { viewModel.onCategorySelected(null) },
              onRefresh = viewModel::refreshGroups,
              onOpenCategories = { navController.navigate(CategoriesRoute) },
              onOpenNotifications = { navigateTab(NotificationsRoute) },
              onGroupClick = { group -> navController.navigate(GroupDetailsRoute(group.id)) },
              onToggleFavorite = viewModel::toggleFavorite,
            )
          }

          composable<CategoriesRoute> {
            CategoriesScreen(
              strings = strings,
              onBack = { navController.popBackStack() },
              onCategorySelected = { category ->
                viewModel.onCategorySelected(category)
                navController.popBackStack()
              },
              onBrowseAll = {
                viewModel.onCategorySelected(null)
                viewModel.onPlatformFilterSelected(PlatformFilter.ALL)
                navController.popBackStack()
              },
            )
          }

          composable<FavoritesRoute> {
            FavoritesScreen(
              favorites = favoriteGroups,
              language = preferences.language,
              strings = strings,
              onGroupClick = { group -> navController.navigate(GroupDetailsRoute(group.id)) },
              onToggleFavorite = viewModel::toggleFavorite,
            )
          }

          composable<NotificationsRoute> {
            NotificationsScreen(
              preferences = preferences,
              alerts = alerts,
              strings = strings,
              onToggleGroupNotifications = viewModel::setGroupNotifications,
              onToggleFeaturedOnly = viewModel::setFeaturedNotificationsOnly,
              onSelectMode = viewModel::setNotificationMode,
              onSelectTone = viewModel::setNotificationTone,
              onMarkAllRead = viewModel::markAllAlertsRead,
              onAlertClick = { alert ->
                viewModel.markAlertRead(alert.id)
                navController.navigate(GroupDetailsRoute(alert.groupId))
              },
            )
          }

          composable<SettingsRoute> {
            SettingsScreen(
              preferences = preferences,
              strings = strings,
              onSelectLanguage = viewModel::setLanguage,
              onToggleDarkMode = viewModel::setDarkMode,
              onToggleSafeLinks = viewModel::setSafeLinkCheck,
              onToggleHideBadge = viewModel::setHideModeratorBadge,
              onClearSearchHistory = {
                viewModel.clearSearchHistory()
                scope.launch { snackbarHostState.showSnackbar(strings.privacyClearedToast) }
              },
            )
          }

          composable<PublishGroupRoute> {
            PublishGroupScreen(
              language = preferences.language,
              strings = strings,
              onBack = { navController.popBackStack() },
              onPublish = { name, desc, platform, category, inviteUrl, imageUri, groupLang ->
                viewModel.publishGroup(
                  name = name,
                  description = desc,
                  platform = platform,
                  category = category,
                  inviteUrl = inviteUrl,
                  customImageUri = imageUri,
                  groupLanguage = groupLang,
                ) { created ->
                  scope.launch { snackbarHostState.showSnackbar(strings.publishSuccessToast) }
                  navController.popBackStack()
                  navController.navigate(GroupDetailsRoute(created.id))
                }
              },
            )
          }

          composable<GroupDetailsRoute> { backStack ->
            val route = backStack.toRoute<GroupDetailsRoute>()
            val group by viewModel.observeGroup(route.groupId).collectAsStateWithLifecycle(initialValue = null)
            GroupDetailsScreen(
              group = group,
              language = preferences.language,
              strings = strings,
              onBack = { navController.popBackStack() },
              onToggleFavorite = viewModel::toggleFavorite,
              onShowMessage = { msg -> scope.launch { snackbarHostState.showSnackbar(msg) } },
            )
          }
        }
      }
    }
  }
}
