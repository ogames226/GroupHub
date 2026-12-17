package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.ViewList
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.Casino
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.NewReleases
import androidx.compose.material.icons.rounded.QrCodeScanner
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.remote.DuplicateReportException
import com.example.i18n.AppLanguage
import com.example.i18n.AppStrings
import com.example.i18n.CommunityStrings
import com.example.i18n.communityStringsFor
import com.example.model.AiDiscoveryMatch
import com.example.model.AiSmartSearchResult
import com.example.model.AsyncState
import com.example.model.CategoryItem
import com.example.model.CountryOptions
import com.example.model.GroupItem
import com.example.model.GroupPlatform
import com.example.model.LanguageFilterOptions
import com.example.model.PlatformFilter
import com.example.model.PostTypeFilter
import com.example.model.ReportReason
import com.example.model.SortOption
import com.example.model.SyncStatusState
import com.example.model.UserPreferences
import com.example.model.formatPostCount
import com.example.ui.components.CategoryIcon3D
import com.example.ui.components.CrownIcon3D
import com.example.ui.components.ErrorStateCard
import com.example.ui.components.GlassCard
import com.example.ui.components.GroupAvatarArt
import com.example.ui.components.GroupGridCard
import com.example.ui.components.GroupRowCard
import com.example.ui.components.LoadingSkeletonList
import com.example.ui.components.NeonGradientButton
import com.example.ui.components.OfflineBanner
import com.example.ui.components.PostTypeBadgePill
import com.example.ui.components.PressableScaleBox
import com.example.ui.components.QrScannerDialog
import com.example.ui.components.RocketIllustration3D
import com.example.ui.components.TelegramBadgeIcon
import com.example.ui.components.VerifiedBadgeIcon
import com.example.ui.components.WhatsAppBadgeIcon
import com.example.ui.theme.BadgeRed
import com.example.ui.theme.CrownGold
import com.example.ui.theme.LocalGroupHubColors
import com.example.ui.theme.NeonBlueEnd
import com.example.ui.theme.NeonBlueStart
import com.example.ui.theme.PurpleAccentEnd
import com.example.ui.theme.PurpleAccentStart
import com.example.ui.theme.WhatsAppGreen
import com.example.util.MediaAndQrUtils
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
  groupsState: AsyncState<List<GroupItem>>,
  featuredGroups: List<GroupItem>,
  weeklyTrendingGroups: List<GroupItem>,
  recentlyViewed: List<GroupItem>,
  categories: List<CategoryItem>,
  categoryCounts: Map<String, Int> = emptyMap(),
  availableTags: List<String>,
  searchQuery: String,
  searchHistory: List<String> = emptyList(),
  isGridView: Boolean = false,
  postTypeFilter: PostTypeFilter = PostTypeFilter.ALL,
  platformFilter: PlatformFilter,
  selectedCategoryId: String?,
  selectedTagFilter: String?,
  selectedLanguageFilter: String,
  selectedCountryFilter: String,
  sortOption: SortOption,
  verifiedOnly: Boolean = false,
  quickStats: Triple<Int, Int, Int> = Triple(0, 0, 0),
  dailySpotlightGroup: GroupItem? = null,
  hasMoreGroups: Boolean,
  isOffline: Boolean,
  unreadAlertCount: Int,
  isRefreshing: Boolean,
  remindLaterIds: Set<String> = emptySet(),
  aiRemainingUses: Int = UserPreferences.DAILY_AI_LIMIT,
  language: AppLanguage,
  strings: AppStrings,
  onSearchQueryChanged: (String) -> Unit,
  onRecordSearchHistory: (String) -> Unit = {},
  onRemoveSearchHistoryItem: (String) -> Unit = {},
  onClearSearchHistory: () -> Unit = {},
  onToggleGridView: (Boolean) -> Unit = {},
  onSelectLanguage: (AppLanguage) -> Unit = {},
  onPostTypeFilterSelected: (PostTypeFilter) -> Unit = {},
  onPlatformFilterSelected: (PlatformFilter) -> Unit,
  onCategorySelected: (String?) -> Unit = {},
  onClearCategoryFilter: () -> Unit,
  onTagFilterSelected: (String?) -> Unit,
  onLanguageFilterSelected: (String) -> Unit,
  onCountryFilterSelected: (String) -> Unit,
  onSortOptionSelected: (SortOption) -> Unit,
  onToggleVerifiedOnly: (Boolean) -> Unit = {},
  onOpenInstantShare: () -> Unit = {},
  onResetFilters: () -> Unit,
  onLoadMore: () -> Unit,
  onRetry: () -> Unit,
  onRefresh: () -> Unit,
  onOpenCategories: () -> Unit,
  onOpenNotifications: () -> Unit,
  onRandomDiscovery: () -> Unit,
  onQrCodeScanned: (String) -> Unit,
  onAskAiAssistant: suspend (String) -> List<AiDiscoveryMatch>,
  onSmartSearch: suspend (String) -> Result<AiSmartSearchResult> = {
    Result.failure(UnsupportedOperationException())
  },
  onSubmitReport: suspend (groupId: String, groupName: String, reason: ReportReason, note: String) -> Result<Unit> = { _, _, _, _ ->
    Result.success(Unit)
  },
  onToggleRemindLater: suspend (GroupItem) -> Boolean = { false },
  onGroupClick: (GroupItem) -> Unit,
  onToggleFavorite: (GroupItem) -> Unit,
  onShowMessage: (String) -> Unit = {},
  cStrings: CommunityStrings = communityStringsFor(language),
  manualOfflineMode: Boolean = false,
  syncStatus: SyncStatusState = SyncStatusState(),
  localSpacesCount: Int = 0,
  onOpenCommunityHubs: () -> Unit = {},
  onOpenNearby: () -> Unit = {},
  onToggleManualOffline: (Boolean) -> Unit = {},
  onSyncNow: () -> Unit = {},
  modifier: Modifier = Modifier,
) {
  val colors = LocalGroupHubColors.current
  val context = LocalContext.current
  val haptics = LocalHapticFeedback.current
  val scope = rememberCoroutineScope()

  var showFilterSheet by remember { mutableStateOf(false) }
  var showQrScanner by remember { mutableStateOf(false) }
  var showAiSheet by remember { mutableStateOf(false) }
  var showLanguageMenu by remember { mutableStateOf(false) }
  var isSearchFocused by remember { mutableStateOf(false) }

  var aiQuery by remember { mutableStateOf("") }
  var aiResults by remember { mutableStateOf<List<AiDiscoveryMatch>>(emptyList()) }
  var aiHasSearched by remember { mutableStateOf(false) }
  var isAiLoading by remember { mutableStateOf(false) }
  var smartSearchBanner by remember { mutableStateOf<String?>(null) }
  var isSmartSearching by remember { mutableStateOf(false) }

  var reportingTarget by remember { mutableStateOf<GroupItem?>(null) }
  var selectedReportReason by remember { mutableStateOf(ReportReason.BROKEN_LINK) }
  var reportNote by remember { mutableStateOf("") }
  var isSubmittingReport by remember { mutableStateOf(false) }

  val categoryMap = remember(categories) { categories.associateBy { it.id } }
  val topLevelCategories = remember(categories) { categories.filter { it.parentId.isBlank() } }
  val activeCategory = selectedCategoryId?.let { categoryMap[it] }
  val hasActiveAdvancedFilter =
    selectedLanguageFilter != "ALL" || selectedCountryFilter != "ALL" || sortOption != SortOption.NEWEST || verifiedOnly

  fun runSmartSearch(queryText: String) {
    if (queryText.isBlank() || isSmartSearching) return
    isSmartSearching = true
    scope.launch {
      val res = onSmartSearch(queryText.trim())
      isSmartSearching = false
      res.onSuccess { parsed ->
        smartSearchBanner = parsed.summary.ifBlank { strings.aiSmartSearchAppliedToast }
        onShowMessage(strings.aiSmartSearchAppliedToast)
      }.onFailure { err ->
        val msg =
          if (err.message == "AI_QUOTA_EXCEEDED") strings.aiQuotaExceededToast
          else (err.localizedMessage ?: strings.errorTitle)
        onShowMessage(msg)
      }
    }
  }

  Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    Column(
      modifier =
        Modifier
          .fillMaxSize()
          .widthIn(max = 600.dp)
          .statusBarsPadding()
          .padding(horizontal = 16.dp),
    ) {
      Spacer(modifier = Modifier.height(10.dp))

      // Top Header: Brand Logo + Quick Language Switch + QR Scanner + Notifications
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
          Box(
            modifier =
              Modifier
                .size(42.dp)
                .shadow(10.dp, RoundedCornerShape(13.dp), ambientColor = NeonBlueStart, spotColor = PurpleAccentEnd)
                .clip(RoundedCornerShape(13.dp))
                .border(1.dp, Brush.linearGradient(listOf(NeonBlueEnd, PurpleAccentEnd)), RoundedCornerShape(13.dp)),
          ) {
            Image(
              painter = painterResource(id = R.drawable.img_grouphub_logo),
              contentDescription = strings.appName,
              contentScale = ContentScale.Crop,
              modifier = Modifier.fillMaxSize(),
            )
          }
          Spacer(modifier = Modifier.width(10.dp))
          Column {
            Text(
              text =
                buildAnnotatedString {
                  withStyle(SpanStyle(color = colors.textPrimary, fontWeight = FontWeight.ExtraBold)) {
                    append("Group")
                  }
                  withStyle(
                    SpanStyle(
                      brush = Brush.horizontalGradient(listOf(NeonBlueEnd, NeonBlueStart)),
                      fontWeight = FontWeight.ExtraBold,
                    )
                  ) {
                    append("Hub")
                  }
                },
              fontSize = 21.sp,
              lineHeight = 24.sp,
            )
            Text(
              text = strings.tagline,
              color = colors.textSecondary,
              style = MaterialTheme.typography.labelSmall,
              letterSpacing = 0.5.sp,
              maxLines = 1,
            )
          }
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
          // In-app language switch pill (ar/en/fr)
          Box {
            Row(
              modifier =
                Modifier
                  .clip(RoundedCornerShape(12.dp))
                  .background(colors.chipInactiveBg)
                  .border(1.dp, colors.cardBorder, RoundedCornerShape(12.dp))
                  .clickable { showLanguageMenu = true }
                  .padding(horizontal = 8.dp, vertical = 6.dp)
                  .testTag("home_language_switch"),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Icon(Icons.Rounded.Language, strings.settingsLanguage, tint = NeonBlueEnd, modifier = Modifier.size(16.dp))
              Spacer(modifier = Modifier.width(4.dp))
              Text(
                text = language.code.uppercase(),
                color = colors.textPrimary,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
              )
            }
            DropdownMenu(expanded = showLanguageMenu, onDismissRequest = { showLanguageMenu = false }) {
              AppLanguage.entries.forEach { lang ->
                DropdownMenuItem(
                  text = { Text(lang.nativeLabel, fontWeight = if (lang == language) FontWeight.Bold else FontWeight.Normal) },
                  onClick = {
                    showLanguageMenu = false
                    onSelectLanguage(lang)
                    onShowMessage(strings.languageSwitchedToast)
                  },
                )
              }
            }
          }

          IconButton(
            onClick = { showQrScanner = true },
            modifier = Modifier.size(44.dp).testTag("home_scan_qr_button"),
          ) {
            Icon(
              imageVector = Icons.Rounded.QrCodeScanner,
              contentDescription = strings.scanQrTooltip,
              tint = NeonBlueEnd,
              modifier = Modifier.size(24.dp),
            )
          }

          IconButton(
            onClick = onOpenNotifications,
            modifier = Modifier.size(44.dp).testTag("home_notifications_button"),
          ) {
            Box {
              Icon(
                imageVector = Icons.Outlined.Notifications,
                contentDescription = strings.notificationsTitle,
                tint = colors.textPrimary,
                modifier = Modifier.size(25.dp),
              )
              if (unreadAlertCount > 0) {
                Box(
                  modifier =
                    Modifier
                      .align(Alignment.TopEnd)
                      .offset(x = 4.dp, y = (-3).dp)
                      .size(18.dp)
                      .clip(CircleShape)
                      .background(BadgeRed),
                  contentAlignment = Alignment.Center,
                ) {
                  Text(
                    text = if (unreadAlertCount > 9) "9+" else "$unreadAlertCount",
                    color = Color.White,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                  )
                }
              }
            }
          }
        }
      }

      if (isOffline) {
        Spacer(modifier = Modifier.height(8.dp))
        OfflineBanner(
          text =
            if (manualOfflineMode) "${cStrings.offlineModeLabel} · ${cStrings.offlineReadyNoErrorTitle}"
            else strings.offlineBannerText,
        )
      }

      Spacer(modifier = Modifier.height(8.dp))

      // Quick Workspace Bar: Channels & Groups Hub + Nearby + Offline/Sync Control
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(
          modifier =
            Modifier
              .weight(1f)
              .height(48.dp)
              .clip(RoundedCornerShape(14.dp))
              .background(
                Brush.horizontalGradient(
                  listOf(NeonBlueStart.copy(alpha = 0.22f), PurpleAccentStart.copy(alpha = 0.22f))
                )
              )
              .border(1.dp, NeonBlueEnd.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
              .clickable(onClick = onOpenCommunityHubs)
              .padding(horizontal = 12.dp)
              .testTag("home_open_hubs_button"),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Icon(Icons.Rounded.Campaign, null, tint = NeonBlueEnd, modifier = Modifier.size(19.dp))
          Spacer(modifier = Modifier.width(6.dp))
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = cStrings.hubsTitle,
              color = colors.textPrimary,
              style = MaterialTheme.typography.labelMedium,
              fontWeight = FontWeight.Bold,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
            Text(
              text =
                if (syncStatus.pendingCount > 0) "${syncStatus.pendingCount} ${cStrings.pendingSyncLabel}"
                else if (localSpacesCount > 0) "$localSpacesCount · ${cStrings.localOnlyLabel}"
                else cStrings.hubsSubtitle,
              color = colors.textSecondary,
              style = MaterialTheme.typography.labelSmall,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
        }

        Row(
          modifier =
            Modifier
              .height(48.dp)
              .clip(RoundedCornerShape(14.dp))
              .background(colors.chipInactiveBg)
              .border(1.dp, PurpleAccentEnd.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
              .clickable(onClick = onOpenNearby)
              .padding(horizontal = 12.dp)
              .testTag("home_open_nearby_button"),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Icon(Icons.Rounded.Bolt, cStrings.nearbyTitle, tint = PurpleAccentEnd, modifier = Modifier.size(18.dp))
          Spacer(modifier = Modifier.width(5.dp))
          Text(
            text = if (language == AppLanguage.ARABIC) "قريب" else "Nearby",
            color = colors.textPrimary,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
          )
        }

        Box(
          modifier =
            Modifier
              .height(48.dp)
              .clip(RoundedCornerShape(14.dp))
              .background(if (isOffline) CrownGold.copy(alpha = 0.2f) else WhatsAppGreen.copy(alpha = 0.16f))
              .border(
                1.dp,
                if (isOffline) CrownGold.copy(alpha = 0.55f) else WhatsAppGreen.copy(alpha = 0.55f),
                RoundedCornerShape(14.dp),
              )
              .clickable {
                if (isOffline && !manualOfflineMode) onSyncNow()
                else onToggleManualOffline(!manualOfflineMode)
              }
              .padding(horizontal = 10.dp)
              .testTag("home_offline_toggle_pill"),
          contentAlignment = Alignment.Center,
        ) {
          Text(
            text = if (isOffline) cStrings.offlineModeLabel else cStrings.onlineModeLabel,
            color = if (isOffline) CrownGold else WhatsAppGreen,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.ExtraBold,
          )
        }
      }

      Spacer(modifier = Modifier.height(10.dp))

      // Search Input + Smart Search + Filter & Sort + List/Grid Toggle
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        Box(
          modifier =
            Modifier
              .weight(1f)
              .height(48.dp)
              .clip(RoundedCornerShape(15.dp))
              .background(colors.inputBg)
              .border(1.dp, colors.cardBorder, RoundedCornerShape(15.dp))
              .padding(horizontal = 12.dp),
          contentAlignment = Alignment.CenterStart,
        ) {
          Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Rounded.Search, null, tint = colors.textSecondary, modifier = Modifier.size(19.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Box(modifier = Modifier.weight(1f)) {
              if (searchQuery.isEmpty()) {
                Text(
                  text = strings.searchPlaceholder,
                  color = colors.textMuted,
                  style = MaterialTheme.typography.bodyMedium,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
              }
              BasicTextField(
                value = searchQuery,
                onValueChange = {
                  onSearchQueryChanged(it)
                  if (it.isBlank()) smartSearchBanner = null
                },
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(
                  onSearch = {
                    if (searchQuery.isNotBlank()) {
                      onRecordSearchHistory(searchQuery.trim())
                    }
                    isSearchFocused = false
                  },
                ),
                textStyle = MaterialTheme.typography.bodyMedium.copy(color = colors.textPrimary),
                cursorBrush = SolidColor(NeonBlueEnd),
                modifier =
                  Modifier
                    .fillMaxWidth()
                    .onFocusChanged { isSearchFocused = it.isFocused }
                    .testTag("home_search_input"),
              )
            }
            if (searchQuery.isNotEmpty()) {
              IconButton(
                onClick = { runSmartSearch(searchQuery) },
                modifier = Modifier.size(34.dp).testTag("home_smart_search_inline"),
              ) {
                if (isSmartSearching) {
                  CircularProgressIndicator(color = PurpleAccentEnd, modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                } else {
                  Icon(Icons.Rounded.AutoAwesome, strings.aiSmartSearchButton, tint = PurpleAccentEnd, modifier = Modifier.size(18.dp))
                }
              }
              IconButton(
                onClick = {
                  onSearchQueryChanged("")
                  smartSearchBanner = null
                },
                modifier = Modifier.size(34.dp).testTag("home_search_clear"),
              ) {
                Icon(Icons.Rounded.Close, strings.clearCategoryFilter, tint = colors.textSecondary, modifier = Modifier.size(17.dp))
              }
            }
          }
        }

        // Filter & Sort Button
        Box(
          modifier =
            Modifier
              .size(48.dp)
              .clip(RoundedCornerShape(15.dp))
              .background(
                if (hasActiveAdvancedFilter) {
                  Brush.linearGradient(listOf(NeonBlueStart, PurpleAccentStart))
                } else {
                  Brush.linearGradient(listOf(colors.inputBg, colors.inputBg))
                }
              )
              .border(1.dp, colors.cardBorder, RoundedCornerShape(15.dp))
              .clickable { showFilterSheet = true }
              .testTag("home_filter_button"),
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            imageVector = Icons.Rounded.Tune,
            contentDescription = strings.filtersAndSortTitle,
            tint = if (hasActiveAdvancedFilter) Color.White else colors.textPrimary,
            modifier = Modifier.size(21.dp),
          )
        }

        // List / Grid Toggle
        Box(
          modifier =
            Modifier
              .size(48.dp)
              .clip(RoundedCornerShape(15.dp))
              .background(if (isGridView) NeonBlueStart else colors.inputBg)
              .border(1.dp, if (isGridView) Color.Transparent else colors.cardBorder, RoundedCornerShape(15.dp))
              .clickable {
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onToggleGridView(!isGridView)
              }
              .testTag("home_layout_toggle_button"),
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            imageVector = if (isGridView) Icons.AutoMirrored.Rounded.ViewList else Icons.Rounded.GridView,
            contentDescription = if (isGridView) strings.listViewLabel else strings.gridViewLabel,
            tint = if (isGridView) Color.White else colors.textPrimary,
            modifier = Modifier.size(21.dp),
          )
        }
      }

      // Search History Suggestions when search is empty or focused
      if (isSearchFocused && searchQuery.isEmpty() && searchHistory.isNotEmpty()) {
        Spacer(modifier = Modifier.height(6.dp))
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Icon(Icons.Rounded.History, null, tint = colors.textMuted, modifier = Modifier.size(15.dp))
          Spacer(modifier = Modifier.width(6.dp))
          LazyRow(
            modifier = Modifier.weight(1f),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            items(searchHistory.take(8)) { past ->
              Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier =
                  Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(colors.chipInactiveBg)
                    .border(1.dp, colors.cardBorder, RoundedCornerShape(10.dp))
                    .clickable {
                      onSearchQueryChanged(past)
                      isSearchFocused = false
                    }
                    .padding(start = 10.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
              ) {
                Text(past, color = colors.textPrimary, style = MaterialTheme.typography.labelSmall)
                IconButton(
                  onClick = { onRemoveSearchHistoryItem(past) },
                  modifier = Modifier.size(20.dp),
                ) {
                  Icon(Icons.Rounded.Close, null, tint = colors.textMuted, modifier = Modifier.size(12.dp))
                }
              }
            }
          }
          TextButton(
            onClick = onClearSearchHistory,
            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 2.dp),
          ) {
            Text(strings.clearSearchHistory, color = BadgeRed, style = MaterialTheme.typography.labelSmall)
          }
        }
      }

      if (smartSearchBanner != null) {
        Spacer(modifier = Modifier.height(6.dp))
        Row(
          modifier =
            Modifier
              .fillMaxWidth()
              .clip(RoundedCornerShape(10.dp))
              .background(PurpleAccentStart.copy(alpha = 0.16f))
              .border(1.dp, PurpleAccentEnd.copy(alpha = 0.45f), RoundedCornerShape(10.dp))
              .padding(horizontal = 10.dp, vertical = 6.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Icon(Icons.Rounded.AutoAwesome, null, tint = PurpleAccentEnd, modifier = Modifier.size(15.dp))
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            text = smartSearchBanner!!,
            color = colors.textPrimary,
            style = MaterialTheme.typography.labelSmall,
            modifier = Modifier.weight(1f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          Icon(
            Icons.Rounded.Close,
            null,
            tint = colors.textMuted,
            modifier = Modifier.size(15.dp).clickable { smartSearchBanner = null },
          )
        }
      }

      Spacer(modifier = Modifier.height(8.dp))

      // Segmented Post Type Filter: All | Groups | Channels
      Row(
        modifier =
          Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(colors.chipInactiveBg)
            .border(1.dp, colors.cardBorder, RoundedCornerShape(14.dp))
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
      ) {
        SegmentedTypePill(
          label = strings.filterAll,
          selected = postTypeFilter == PostTypeFilter.ALL,
          testTag = "type_filter_all",
          onClick = { onPostTypeFilterSelected(PostTypeFilter.ALL) },
          modifier = Modifier.weight(1f),
        )
        SegmentedTypePill(
          label = strings.filterGroupsOnly,
          selected = postTypeFilter == PostTypeFilter.GROUPS,
          testTag = "type_filter_groups",
          onClick = { onPostTypeFilterSelected(PostTypeFilter.GROUPS) },
          modifier = Modifier.weight(1f),
        )
        SegmentedTypePill(
          label = strings.filterChannelsOnly,
          selected = postTypeFilter == PostTypeFilter.CHANNELS,
          testTag = "type_filter_channels",
          onClick = { onPostTypeFilterSelected(PostTypeFilter.CHANNELS) },
          modifier = Modifier.weight(1f),
        )
      }

      Spacer(modifier = Modifier.height(8.dp))

      // Platform Filter Chips: All | WhatsApp | Telegram
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        PlatformChip(
          label = strings.filterAll,
          selected = platformFilter == PlatformFilter.ALL,
          testTag = "chip_filter_all",
          onClick = { onPlatformFilterSelected(PlatformFilter.ALL) },
          modifier = Modifier.weight(1f),
        )
        PlatformChip(
          label = strings.filterWhatsApp,
          selected = platformFilter == PlatformFilter.WHATSAPP,
          testTag = "chip_filter_whatsapp",
          leadingIcon = { WhatsAppBadgeIcon(size = 18.dp) },
          onClick = { onPlatformFilterSelected(PlatformFilter.WHATSAPP) },
          modifier = Modifier.weight(1f),
        )
        PlatformChip(
          label = strings.filterTelegram,
          selected = platformFilter == PlatformFilter.TELEGRAM,
          testTag = "chip_filter_telegram",
          leadingIcon = { TelegramBadgeIcon(size = 18.dp) },
          onClick = { onPlatformFilterSelected(PlatformFilter.TELEGRAM) },
          modifier = Modifier.weight(1f),
        )
      }

      // Horizontal Category Strip
      if (topLevelCategories.isNotEmpty()) {
        Spacer(modifier = Modifier.height(8.dp))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          items(items = topLevelCategories, key = { "strip_${it.id}" }) { cat ->
            val selected = selectedCategoryId == cat.id
            val accent = remember(cat.colorHex) { parseCategoryColor(cat.colorHex, NeonBlueEnd) }
            val count = categoryCounts[cat.id] ?: 0
            Row(
              verticalAlignment = Alignment.CenterVertically,
              modifier =
                Modifier
                  .clip(RoundedCornerShape(13.dp))
                  .background(if (selected) accent.copy(alpha = 0.25f) else colors.chipInactiveBg)
                  .border(1.dp, if (selected) accent else colors.cardBorder, RoundedCornerShape(13.dp))
                  .clickable {
                    onCategorySelected(if (selected) null else cat.id)
                  }
                  .padding(horizontal = 10.dp, vertical = 6.dp)
                  .testTag("home_cat_strip_${cat.id}"),
            ) {
              CategoryIcon3D(iconKey = cat.iconKey, size = 18.dp)
              Spacer(modifier = Modifier.width(6.dp))
              Text(
                text = cat.localizedName(language),
                color = if (selected) colors.textPrimary else colors.textSecondary,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
              )
              if (count > 0) {
                Spacer(modifier = Modifier.width(5.dp))
                Text(
                  text = "$count",
                  color = accent,
                  style = MaterialTheme.typography.labelSmall,
                  fontWeight = FontWeight.Bold,
                )
              }
            }
          }
          item {
            Box(
              modifier =
                Modifier
                  .clip(RoundedCornerShape(13.dp))
                  .background(colors.surfaceElevated)
                  .border(1.dp, NeonBlueEnd.copy(alpha = 0.4f), RoundedCornerShape(13.dp))
                  .clickable(onClick = onOpenCategories)
                  .padding(horizontal = 12.dp, vertical = 6.dp),
            ) {
              Text(
                text = strings.categoriesTitle,
                color = NeonBlueEnd,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
              )
            }
          }
        }
      }

      // Popular Sub-Tag Filter Chips
      if (availableTags.isNotEmpty()) {
        Spacer(modifier = Modifier.height(6.dp))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          items(availableTags, key = { "tag_$it" }) { tag ->
            val selected = selectedTagFilter.equals(tag, ignoreCase = true)
            Box(
              modifier =
                Modifier
                  .clip(RoundedCornerShape(12.dp))
                  .background(
                    if (selected) Brush.horizontalGradient(listOf(NeonBlueStart, PurpleAccentStart))
                    else Brush.horizontalGradient(listOf(colors.chipInactiveBg, colors.chipInactiveBg))
                  )
                  .border(1.dp, if (selected) Color.Transparent else colors.cardBorder, RoundedCornerShape(12.dp))
                  .clickable { onTagFilterSelected(tag) }
                  .padding(horizontal = 10.dp, vertical = 5.dp),
            ) {
              Text(
                text = "#$tag",
                color = if (selected) Color.White else colors.textSecondary,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
              )
            }
          }
        }
      }

      if (activeCategory != null || selectedTagFilter != null || hasActiveAdvancedFilter || postTypeFilter != PostTypeFilter.ALL) {
        Spacer(modifier = Modifier.height(6.dp))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          if (postTypeFilter != PostTypeFilter.ALL) {
            item {
              RemovableFilterTag(
                text = if (postTypeFilter == PostTypeFilter.CHANNELS) strings.filterChannelsOnly else strings.filterGroupsOnly,
                onClick = { onPostTypeFilterSelected(PostTypeFilter.ALL) },
              )
            }
          }
          if (activeCategory != null) {
            item {
              RemovableFilterTag(
                text = activeCategory.localizedName(language),
                onClick = onClearCategoryFilter,
              )
            }
          }
          if (selectedTagFilter != null) {
            item {
              RemovableFilterTag(
                text = "#$selectedTagFilter",
                onClick = { onTagFilterSelected(null) },
              )
            }
          }
          if (sortOption != SortOption.NEWEST) {
            item {
              RemovableFilterTag(
                text = sortOption.localizedLabel(strings),
                onClick = { onSortOptionSelected(SortOption.NEWEST) },
              )
            }
          }
          if (selectedLanguageFilter != "ALL") {
            item {
              RemovableFilterTag(
                text = LanguageFilterOptions.label(selectedLanguageFilter, strings),
                onClick = { onLanguageFilterSelected("ALL") },
              )
            }
          }
          if (selectedCountryFilter != "ALL") {
            item {
              RemovableFilterTag(
                text = CountryOptions.label(selectedCountryFilter, strings),
                onClick = { onCountryFilterSelected("ALL") },
              )
            }
          }
          if (verifiedOnly) {
            item {
              RemovableFilterTag(
                text = strings.verifiedOnlyFilter,
                onClick = { onToggleVerifiedOnly(false) },
              )
            }
          }
        }
      }

      Spacer(modifier = Modifier.height(8.dp))

      PullToRefreshBox(
        isRefreshing = isRefreshing,
        onRefresh = onRefresh,
        modifier = Modifier.weight(1f).fillMaxWidth(),
      ) {
        when (groupsState) {
          is AsyncState.Loading -> {
            LoadingSkeletonList(count = 5)
          }

          is AsyncState.Error -> {
            if (isOffline) {
              Box(modifier = Modifier.fillMaxSize().padding(top = 18.dp)) {
                GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 20.dp) {
                  Column(
                    modifier = Modifier.fillMaxWidth().padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                  ) {
                    Text(
                      text = cStrings.offlineReadyNoErrorTitle,
                      color = colors.textPrimary,
                      style = MaterialTheme.typography.titleMedium,
                      fontWeight = FontWeight.Bold,
                    )
                    Text(
                      text = cStrings.offlineReadyNoErrorHint,
                      color = colors.textSecondary,
                      style = MaterialTheme.typography.bodySmall,
                      textAlign = TextAlign.Center,
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                      Button(onClick = onOpenCommunityHubs) {
                        Text(cStrings.hubsTitle)
                      }
                      OutlinedButton(onClick = onOpenNearby) {
                        Text(cStrings.nearbyTitle)
                      }
                    }
                  }
                }
              }
            } else {
              Box(modifier = Modifier.fillMaxSize().padding(top = 24.dp)) {
                ErrorStateCard(
                  title = strings.errorTitle,
                  message = groupsState.message,
                  retryLabel = strings.retryButton,
                  onRetry = onRetry,
                )
              }
            }
          }

          is AsyncState.Success -> {
            val groups = groupsState.data
            val isUnfilteredBrowse =
              searchQuery.isBlank() &&
                postTypeFilter == PostTypeFilter.ALL &&
                platformFilter == PlatformFilter.ALL &&
                selectedCategoryId == null &&
                selectedTagFilter == null &&
                selectedLanguageFilter == "ALL" &&
                selectedCountryFilter == "ALL" &&
                !verifiedOnly

            LazyColumn(
              modifier = Modifier.fillMaxSize().testTag("home_groups_list"),
              contentPadding = PaddingValues(bottom = 84.dp),
              verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              // Promo Banner
              if (isUnfilteredBrowse) {
                item {
                  PressableScaleBox(
                    onClick = onOpenCategories,
                    modifier =
                      Modifier
                        .fillMaxWidth()
                        .testTag("home_promo_banner")
                        .shadow(14.dp, RoundedCornerShape(22.dp), ambientColor = NeonBlueStart, spotColor = PurpleAccentStart)
                        .clip(RoundedCornerShape(22.dp))
                        .background(Brush.linearGradient(listOf(Color(0xFF1A296B), Color(0xFF28226E), Color(0xFF1A58C7))))
                        .border(
                          1.dp,
                          Brush.horizontalGradient(listOf(NeonBlueEnd.copy(alpha = 0.55f), PurpleAccentEnd.copy(alpha = 0.55f))),
                          RoundedCornerShape(22.dp),
                        ),
                  ) {
                    Row(
                      modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
                      verticalAlignment = Alignment.CenterVertically,
                    ) {
                      RocketIllustration3D(size = 72.dp)
                      Spacer(modifier = Modifier.width(12.dp))
                      Column(modifier = Modifier.weight(1f)) {
                        Text(
                          text = strings.promoTitle,
                          color = Color.White,
                          style = MaterialTheme.typography.titleLarge,
                          fontWeight = FontWeight.ExtraBold,
                          maxLines = 2,
                          overflow = TextOverflow.Ellipsis,
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                          text = strings.promoSubtitle,
                          color = Color(0xFFDCE8FF),
                          style = MaterialTheme.typography.bodyMedium,
                          maxLines = 1,
                          overflow = TextOverflow.Ellipsis,
                        )
                      }
                      Spacer(modifier = Modifier.width(8.dp))
                      Box(
                        modifier =
                          Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.20f))
                            .border(1.dp, Color.White.copy(alpha = 0.35f), CircleShape),
                        contentAlignment = Alignment.Center,
                      ) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowForward, strings.categoriesTitle, tint = Color.White, modifier = Modifier.size(20.dp))
                      }
                    }
                  }
                }
              }

              // Live Quick Stats & Verified-Only Filter Strip
              if (quickStats.first + quickStats.second > 0) {
                item {
                  Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                  ) {
                    QuickStatPill(
                      icon = Icons.Rounded.Groups,
                      count = quickStats.first,
                      label = strings.quickStatsGroups,
                      accent = NeonBlueEnd,
                      selected = postTypeFilter == PostTypeFilter.GROUPS,
                      onClick = {
                        onPostTypeFilterSelected(
                          if (postTypeFilter == PostTypeFilter.GROUPS) PostTypeFilter.ALL else PostTypeFilter.GROUPS
                        )
                      },
                      modifier = Modifier.weight(1f).testTag("home_stat_groups"),
                    )
                    QuickStatPill(
                      icon = Icons.Rounded.Campaign,
                      count = quickStats.second,
                      label = strings.quickStatsChannels,
                      accent = PurpleAccentEnd,
                      selected = postTypeFilter == PostTypeFilter.CHANNELS,
                      onClick = {
                        onPostTypeFilterSelected(
                          if (postTypeFilter == PostTypeFilter.CHANNELS) PostTypeFilter.ALL else PostTypeFilter.CHANNELS
                        )
                      },
                      modifier = Modifier.weight(1f).testTag("home_stat_channels"),
                    )
                    QuickStatPill(
                      icon = Icons.Rounded.VerifiedUser,
                      count = quickStats.third,
                      label = strings.quickStatsVerified,
                      accent = WhatsAppGreen,
                      selected = verifiedOnly,
                      onClick = { onToggleVerifiedOnly(!verifiedOnly) },
                      modifier = Modifier.weight(1f).testTag("home_stat_verified"),
                    )
                  }
                }
              }

              // Quick Discovery Bar + AI Instant Auto-Share CTA
              item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                  Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                  ) {
                    Box(
                      modifier =
                        Modifier
                          .weight(1f)
                          .height(48.dp)
                          .clip(RoundedCornerShape(14.dp))
                          .background(Brush.horizontalGradient(listOf(Color(0xFF1E293B), Color(0xFF312E81))))
                          .border(1.dp, NeonBlueEnd.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
                          .clickable(onClick = onRandomDiscovery)
                          .padding(horizontal = 10.dp)
                          .testTag("home_random_discovery_button"),
                      contentAlignment = Alignment.Center,
                    ) {
                      Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Casino, null, tint = CrownGold, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                          text = strings.randomDiscoveryButton,
                          color = Color.White,
                          style = MaterialTheme.typography.labelMedium,
                          fontWeight = FontWeight.Bold,
                          maxLines = 1,
                          overflow = TextOverflow.Ellipsis,
                        )
                      }
                    }

                    Box(
                      modifier =
                        Modifier
                          .weight(1f)
                          .height(48.dp)
                          .clip(RoundedCornerShape(14.dp))
                          .background(Brush.horizontalGradient(listOf(NeonBlueStart, PurpleAccentEnd)))
                          .clickable { showAiSheet = true }
                          .padding(horizontal = 10.dp)
                          .testTag("home_ai_assistant_inline_button"),
                      contentAlignment = Alignment.Center,
                    ) {
                      Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.AutoAwesome, null, tint = Color.White, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                          text = strings.aiAssistantTitle,
                          color = Color.White,
                          style = MaterialTheme.typography.labelMedium,
                          fontWeight = FontWeight.Bold,
                          maxLines = 1,
                          overflow = TextOverflow.Ellipsis,
                        )
                      }
                    }
                  }

                  // AI Quick Share CTA Banner
                  Box(
                    modifier =
                      Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Brush.horizontalGradient(listOf(Color(0xFF0E7490), NeonBlueStart, PurpleAccentStart)))
                        .border(1.dp, Color.White.copy(alpha = 0.25f), RoundedCornerShape(14.dp))
                        .clickable {
                          haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                          onOpenInstantShare()
                        }
                        .padding(horizontal = 14.dp)
                        .testTag("home_instant_share_button"),
                    contentAlignment = Alignment.Center,
                  ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                      Icon(Icons.Rounded.Bolt, null, tint = CrownGold, modifier = Modifier.size(20.dp))
                      Spacer(modifier = Modifier.width(8.dp))
                      Text(
                        text = strings.instantShareTitle,
                        color = Color.White,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                      )
                    }
                  }
                }
              }

              // AI Daily Spotlight Card
              if (isUnfilteredBrowse && dailySpotlightGroup != null) {
                item {
                  val spotlightCat = categoryMap[dailySpotlightGroup.categoryId]
                  val spotlightIconKey =
                    dailySpotlightGroup.customIconKey.ifBlank { spotlightCat?.iconKey ?: dailySpotlightGroup.categoryId }
                  PressableScaleBox(
                    onClick = { onGroupClick(dailySpotlightGroup) },
                    modifier =
                      Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(Brush.linearGradient(listOf(Color(0xFF172554), Color(0xFF3B1D73))))
                        .border(
                          1.dp,
                          Brush.horizontalGradient(listOf(CrownGold.copy(alpha = 0.65f), NeonBlueEnd.copy(alpha = 0.65f))),
                          RoundedCornerShape(20.dp),
                        )
                        .testTag("home_daily_spotlight_card"),
                  ) {
                    Column(modifier = Modifier.fillMaxWidth().padding(14.dp)) {
                      Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                      ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                          Icon(Icons.Rounded.AutoAwesome, null, tint = CrownGold, modifier = Modifier.size(18.dp))
                          Spacer(modifier = Modifier.width(6.dp))
                          Text(
                            text = strings.dailySpotlightTitle,
                            color = CrownGold,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.ExtraBold,
                          )
                        }
                        if (dailySpotlightGroup.ratingCount > 0) {
                          Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Star, null, tint = CrownGold, modifier = Modifier.size(15.dp))
                            Spacer(modifier = Modifier.width(3.dp))
                            Text(
                              text = String.format(java.util.Locale.US, "%.1f", dailySpotlightGroup.ratingAverage),
                              color = Color.White,
                              style = MaterialTheme.typography.labelMedium,
                              fontWeight = FontWeight.Bold,
                            )
                          }
                        }
                      }
                      Spacer(modifier = Modifier.height(10.dp))
                      Row(verticalAlignment = Alignment.CenterVertically) {
                        GroupAvatarArt(iconKey = spotlightIconKey, imageUrl = dailySpotlightGroup.effectiveCoverUrl, size = 50.dp)
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                          Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                              text = dailySpotlightGroup.name,
                              color = Color.White,
                              style = MaterialTheme.typography.titleMedium,
                              fontWeight = FontWeight.Bold,
                              maxLines = 1,
                              overflow = TextOverflow.Ellipsis,
                              modifier = Modifier.weight(1f, fill = false),
                            )
                            if (dailySpotlightGroup.isVerified) {
                              Spacer(modifier = Modifier.width(5.dp))
                              VerifiedBadgeIcon(size = 16.dp)
                            }
                          }
                          Spacer(modifier = Modifier.height(3.dp))
                          Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                          ) {
                            PostTypeBadgePill(type = dailySpotlightGroup.type, strings = strings)
                            Text(
                              text = formatPostCount(dailySpotlightGroup.memberCount, dailySpotlightGroup.type, language, strings),
                              color = Color(0xFFCBD5E1),
                              style = MaterialTheme.typography.labelSmall,
                            )
                          }
                        }
                      }
                      if (dailySpotlightGroup.shortDescription.isNotBlank()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                          text = dailySpotlightGroup.shortDescription,
                          color = Color(0xFFE2E8F0),
                          style = MaterialTheme.typography.bodySmall,
                          maxLines = 2,
                          overflow = TextOverflow.Ellipsis,
                        )
                      }
                    }
                  }
                }
              }

              // Featured Carousel
              if (isUnfilteredBrowse && featuredGroups.isNotEmpty()) {
                item {
                  SectionHeaderRow(
                    title = strings.featuredSectionTitle,
                    icon = { CrownIcon3D(size = 20.dp) },
                  )
                  Spacer(modifier = Modifier.height(8.dp))
                  LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(items = featuredGroups, key = { "feat_${it.id}" }) { group ->
                      val iconKey = group.customIconKey.ifBlank { categoryMap[group.categoryId]?.iconKey ?: group.categoryId }
                      FeaturedCarouselCard(
                        group = group,
                        iconKey = iconKey,
                        memberText = formatPostCount(group.memberCount, group.type, language, strings),
                        strings = strings,
                        onClick = { onGroupClick(group) },
                      )
                    }
                  }
                }
              }

              // Weekly Top 10 Trending Strip
              if (isUnfilteredBrowse && weeklyTrendingGroups.isNotEmpty()) {
                item {
                  SectionHeaderRow(
                    title = strings.weeklyTopTenTitle,
                    icon = { Icon(Icons.Rounded.LocalFireDepartment, null, tint = CrownGold, modifier = Modifier.size(20.dp)) },
                  )
                  Spacer(modifier = Modifier.height(8.dp))
                  LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(items = weeklyTrendingGroups, key = { "trend_${it.id}" }) { group ->
                      val iconKey = group.customIconKey.ifBlank { categoryMap[group.categoryId]?.iconKey ?: group.categoryId }
                      CompactGroupPillCard(
                        group = group,
                        iconKey = iconKey,
                        subtitle = "${group.joinCount} ${strings.joinsUnit}",
                        onClick = { onGroupClick(group) },
                      )
                    }
                  }
                }
              }

              // Recently Viewed Strip
              if (isUnfilteredBrowse && recentlyViewed.isNotEmpty()) {
                item {
                  SectionHeaderRow(
                    title = strings.recentlyViewedTitle,
                    icon = { Icon(Icons.Rounded.History, null, tint = NeonBlueEnd, modifier = Modifier.size(20.dp)) },
                  )
                  Spacer(modifier = Modifier.height(8.dp))
                  LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(items = recentlyViewed, key = { "recent_${it.id}" }) { group ->
                      val iconKey = group.customIconKey.ifBlank { categoryMap[group.categoryId]?.iconKey ?: group.categoryId }
                      CompactGroupPillCard(
                        group = group,
                        iconKey = iconKey,
                        subtitle = formatPostCount(group.memberCount, group.type, language, strings),
                        onClick = { onGroupClick(group) },
                      )
                    }
                  }
                }
              }

              // New / Main Directory Header
              item {
                SectionHeaderRow(
                  title = if (sortOption == SortOption.NEWEST) strings.newSectionTitle else sortOption.localizedLabel(strings),
                  icon = { Icon(Icons.Rounded.NewReleases, null, tint = NeonBlueEnd, modifier = Modifier.size(20.dp)) },
                )
              }

              if (groups.isEmpty()) {
                item {
                  GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                      modifier = Modifier.fillMaxWidth().padding(28.dp),
                      horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                      Icon(Icons.Rounded.Search, null, tint = NeonBlueEnd, modifier = Modifier.size(44.dp))
                      Spacer(modifier = Modifier.height(10.dp))
                      Text(
                        text = strings.emptyGroupsTitle,
                        color = colors.textPrimary,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                      )
                      Spacer(modifier = Modifier.height(6.dp))
                      Text(
                        text = strings.emptyGroupsHint,
                        color = colors.textSecondary,
                        style = MaterialTheme.typography.bodyMedium,
                        textAlign = TextAlign.Center,
                      )
                    }
                  }
                }
              } else if (isGridView) {
                val rows = groups.chunked(2)
                items(items = rows, key = { pair -> "grid_${pair.joinToString("_") { it.id }}" }) { rowGroups ->
                  Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                  ) {
                    rowGroups.forEach { group ->
                      GroupGridCard(
                        group = group,
                        categoryIconKey = categoryMap[group.categoryId]?.iconKey ?: group.categoryId,
                        formattedMemberCount = formatPostCount(group.memberCount, group.type, language, strings),
                        strings = strings,
                        onClick = { onGroupClick(group) },
                        onToggleFavorite = { onToggleFavorite(group) },
                        onReportPost = {
                          selectedReportReason = ReportReason.BROKEN_LINK
                          reportingTarget = group
                        },
                        isSavedForLater = group.id in remindLaterIds,
                        onToggleRemindLater = {
                          scope.launch {
                            val saved = onToggleRemindLater(group)
                            onShowMessage(if (saved) strings.remindLaterSavedToast else strings.remindLaterRemovedToast)
                          }
                        },
                        onShareCard = {
                          scope.launch {
                            val catLabel = categoryMap[group.categoryId]?.localizedName(language) ?: group.categoryId
                            MediaAndQrUtils.sharePostWithCover(context, group, catLabel, language, strings)
                          }
                        },
                        modifier = Modifier.weight(1f),
                      )
                    }
                    if (rowGroups.size == 1) {
                      Spacer(modifier = Modifier.weight(1f))
                    }
                  }
                }
              } else {
                items(items = groups, key = { it.id }) { group ->
                  GroupRowCard(
                    group = group,
                    categoryIconKey = categoryMap[group.categoryId]?.iconKey ?: group.categoryId,
                    formattedMemberCount = formatPostCount(group.memberCount, group.type, language, strings),
                    strings = strings,
                    onClick = { onGroupClick(group) },
                    onToggleFavorite = { onToggleFavorite(group) },
                    onReportPost = {
                      selectedReportReason = ReportReason.BROKEN_LINK
                      reportingTarget = group
                    },
                    isSavedForLater = group.id in remindLaterIds,
                    onToggleRemindLater = {
                      scope.launch {
                        val saved = onToggleRemindLater(group)
                        onShowMessage(if (saved) strings.remindLaterSavedToast else strings.remindLaterRemovedToast)
                      }
                    },
                    onShareCard = {
                      scope.launch {
                        val catLabel = categoryMap[group.categoryId]?.localizedName(language) ?: group.categoryId
                        MediaAndQrUtils.sharePostWithCover(context, group, catLabel, language, strings)
                      }
                    },
                  )
                }
              }

              if (groups.isNotEmpty() && hasMoreGroups) {
                item {
                  OutlinedButton(
                    onClick = onLoadMore,
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("home_load_more_button"),
                  ) {
                    Text(text = strings.loadMoreButton, color = NeonBlueEnd, fontWeight = FontWeight.Bold)
                  }
                }
              }
            }
          }
        }
      }
    }

    // Floating AI Discovery & Smart Search FAB
    Box(
      modifier =
        Modifier
          .align(Alignment.BottomEnd)
          .padding(end = 16.dp, bottom = 14.dp)
          .shadow(14.dp, CircleShape, ambientColor = NeonBlueStart, spotColor = PurpleAccentEnd)
          .size(54.dp)
          .clip(CircleShape)
          .background(Brush.linearGradient(listOf(NeonBlueStart, PurpleAccentEnd)))
          .border(1.5.dp, Color.White.copy(alpha = 0.4f), CircleShape)
          .clickable { showAiSheet = true }
          .testTag("home_ai_fab"),
      contentAlignment = Alignment.Center,
    ) {
      Icon(
        imageVector = Icons.Rounded.AutoAwesome,
        contentDescription = strings.aiAssistantTitle,
        tint = Color.White,
        modifier = Modifier.size(26.dp),
      )
    }
  }

  // QR Scanner Dialog
  if (showQrScanner) {
    QrScannerDialog(
      strings = strings,
      onDismiss = { showQrScanner = false },
      onCodeDetected = { raw ->
        showQrScanner = false
        onQrCodeScanned(raw)
      },
    )
  }

  // AI Semantic Discovery & Smart Search Sheet
  if (showAiSheet) {
    ModalBottomSheet(
      onDismissRequest = { showAiSheet = false },
      containerColor = colors.surfaceElevated,
      contentColor = colors.textPrimary,
    ) {
      Column(
        modifier =
          Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 10.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Rounded.AutoAwesome, null, tint = NeonBlueEnd, modifier = Modifier.size(24.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text(strings.aiAssistantTitle, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
          }
          Text(
            text = String.format(java.util.Locale.US, strings.aiQuotaRemainingFormat, aiRemainingUses, UserPreferences.DAILY_AI_LIMIT),
            color = if (aiRemainingUses > 0) NeonBlueEnd else BadgeRed,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
          )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(strings.aiSmartSearchHint, color = colors.textSecondary, style = MaterialTheme.typography.bodySmall)
        Spacer(modifier = Modifier.height(12.dp))

        Box(
          modifier =
            Modifier
              .fillMaxWidth()
              .height(50.dp)
              .clip(RoundedCornerShape(14.dp))
              .background(colors.inputBg)
              .border(1.dp, colors.cardBorder, RoundedCornerShape(14.dp))
              .padding(horizontal = 14.dp),
          contentAlignment = Alignment.CenterStart,
        ) {
          if (aiQuery.isEmpty()) {
            Text(strings.aiAssistantPlaceholder, color = colors.textMuted, style = MaterialTheme.typography.bodyMedium)
          }
          BasicTextField(
            value = aiQuery,
            onValueChange = { aiQuery = it },
            singleLine = true,
            textStyle = MaterialTheme.typography.bodyLarge.copy(color = colors.textPrimary),
            cursorBrush = SolidColor(NeonBlueEnd),
            modifier = Modifier.fillMaxWidth().testTag("ai_assistant_input"),
          )
        }
        Spacer(modifier = Modifier.height(10.dp))

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          OutlinedButton(
            onClick = {
              if (aiQuery.isNotBlank() && !isSmartSearching) {
                showAiSheet = false
                runSmartSearch(aiQuery)
              }
            },
            enabled = aiQuery.isNotBlank() && aiRemainingUses > 0,
            modifier = Modifier.weight(1f).height(48.dp).testTag("ai_smart_search_sheet_button"),
          ) {
            Text(
              text = strings.aiSmartSearchButton,
              color = PurpleAccentEnd,
              fontWeight = FontWeight.Bold,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
          Button(
            onClick = {
              if (aiQuery.isNotBlank() && !isAiLoading) {
                if (aiRemainingUses <= 0) {
                  onShowMessage(strings.aiQuotaExceededToast)
                  return@Button
                }
                isAiLoading = true
                scope.launch {
                  aiResults = onAskAiAssistant(aiQuery.trim())
                  aiHasSearched = true
                  isAiLoading = false
                }
              }
            },
            enabled = aiQuery.isNotBlank() && aiRemainingUses > 0,
            colors = ButtonDefaults.buttonColors(containerColor = NeonBlueStart),
            modifier = Modifier.weight(1f).height(48.dp).testTag("ai_assistant_submit"),
          ) {
            if (isAiLoading) {
              CircularProgressIndicator(color = Color.White, modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
            } else {
              Text(strings.aiAssistantAskButton, color = Color.White, fontWeight = FontWeight.Bold, maxLines = 1)
            }
          }
        }

        Spacer(modifier = Modifier.height(14.dp))
        if (aiHasSearched && aiResults.isEmpty() && !isAiLoading) {
          Text(
            text = strings.aiAssistantEmptyHint,
            color = colors.textSecondary,
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
          )
        } else {
          aiResults.forEach { match ->
            val iconKey = match.group.customIconKey.ifBlank { categoryMap[match.group.categoryId]?.iconKey ?: match.group.categoryId }
            GlassCard(
              cornerRadius = 16.dp,
              modifier =
                Modifier
                  .fillMaxWidth()
                  .padding(vertical = 4.dp)
                  .clickable {
                    showAiSheet = false
                    onGroupClick(match.group)
                  },
            ) {
              Row(
                modifier = Modifier.fillMaxWidth().padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                GroupAvatarArt(iconKey = iconKey, imageUrl = match.group.effectiveCoverUrl, size = 46.dp)
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                  Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                      text = match.group.name,
                      color = colors.textPrimary,
                      style = MaterialTheme.typography.titleSmall,
                      fontWeight = FontWeight.Bold,
                      modifier = Modifier.weight(1f, fill = false),
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                      text = "${match.matchScore}%",
                      color = NeonBlueEnd,
                      style = MaterialTheme.typography.labelSmall,
                      fontWeight = FontWeight.Bold,
                    )
                  }
                  Text(
                    text = match.reason,
                    color = colors.textSecondary,
                    style = MaterialTheme.typography.bodySmall,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                  )
                }
              }
            }
          }
        }
        Spacer(modifier = Modifier.height(20.dp))
      }
    }
  }

  // Filters & Sort Bottom Sheet
  if (showFilterSheet) {
    ModalBottomSheet(
      onDismissRequest = { showFilterSheet = false },
      containerColor = colors.surfaceElevated,
      contentColor = colors.textPrimary,
    ) {
      Column(
        modifier =
          Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 10.dp),
      ) {
        Text(strings.filtersAndSortTitle, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(14.dp))

        Text(strings.sortLabel, style = MaterialTheme.typography.labelLarge, color = colors.textSecondary)
        Spacer(modifier = Modifier.height(8.dp))
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          SortOption.entries.chunked(2).forEach { rowOptions ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
              rowOptions.forEach { option ->
                val selected = sortOption == option
                SheetChoiceChip(
                  label = option.localizedLabel(strings),
                  selected = selected,
                  onClick = { onSortOptionSelected(option) },
                  modifier = Modifier.weight(1f),
                )
              }
            }
          }
        }

        Spacer(modifier = Modifier.height(14.dp))
        Row(
          modifier =
            Modifier
              .fillMaxWidth()
              .clip(RoundedCornerShape(14.dp))
              .background(colors.chipInactiveBg)
              .border(1.dp, if (verifiedOnly) WhatsAppGreen else colors.cardBorder, RoundedCornerShape(14.dp))
              .clickable { onToggleVerifiedOnly(!verifiedOnly) }
              .padding(horizontal = 14.dp, vertical = 10.dp)
              .testTag("filter_verified_only_row"),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Rounded.VerifiedUser, null, tint = WhatsAppGreen, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text(
              text = strings.verifiedOnlyFilter,
              color = colors.textPrimary,
              style = MaterialTheme.typography.titleSmall,
              fontWeight = FontWeight.SemiBold,
            )
          }
          Switch(
            checked = verifiedOnly,
            onCheckedChange = onToggleVerifiedOnly,
            colors =
              SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = WhatsAppGreen,
              ),
          )
        }

        Spacer(modifier = Modifier.height(16.dp))
        Text(strings.filterLanguageLabel, style = MaterialTheme.typography.labelLarge, color = colors.textSecondary)
        Spacer(modifier = Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
          LanguageFilterOptions.codes.forEach { code ->
            SheetChoiceChip(
              label = LanguageFilterOptions.label(code, strings),
              selected = selectedLanguageFilter == code,
              onClick = { onLanguageFilterSelected(code) },
              modifier = Modifier.weight(1f),
            )
          }
        }

        Spacer(modifier = Modifier.height(16.dp))
        Text(strings.filterCountryLabel, style = MaterialTheme.typography.labelLarge, color = colors.textSecondary)
        Spacer(modifier = Modifier.height(8.dp))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          items(CountryOptions.codes) { code ->
            SheetChoiceChip(
              label = CountryOptions.label(code, strings),
              selected = selectedCountryFilter == code,
              onClick = { onCountryFilterSelected(code) },
            )
          }
        }

        Spacer(modifier = Modifier.height(20.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
          OutlinedButton(
            onClick = {
              onResetFilters()
              showFilterSheet = false
            },
            modifier = Modifier.weight(1f).height(48.dp),
          ) {
            Text(strings.resetFilters, fontWeight = FontWeight.Bold)
          }
          Button(
            onClick = { showFilterSheet = false },
            colors = ButtonDefaults.buttonColors(containerColor = NeonBlueStart),
            modifier = Modifier.weight(1f).height(48.dp),
          ) {
            Text(strings.applyFilters, color = Color.White, fontWeight = FontWeight.Bold)
          }
        }
        Spacer(modifier = Modifier.height(20.dp))
      }
    }
  }

  // Report Post Sheet triggered from Card 3-dot Menu
  if (reportingTarget != null) {
    val target = reportingTarget!!
    ModalBottomSheet(
      onDismissRequest = { reportingTarget = null },
      containerColor = colors.surfaceElevated,
      contentColor = colors.textPrimary,
    ) {
      Column(
        modifier =
          Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 10.dp),
      ) {
        Text("${strings.reportSheetTitle}: ${target.name}", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(10.dp))

        ReportReason.entries.forEach { reason ->
          Row(
            modifier =
              Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .clickable { selectedReportReason = reason }
                .padding(vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            RadioButton(
              selected = selectedReportReason == reason,
              onClick = { selectedReportReason = reason },
            )
            Text(
              text = reason.localizedLabel(strings),
              color = colors.textPrimary,
              style = MaterialTheme.typography.bodyLarge,
            )
          }
        }

        Spacer(modifier = Modifier.height(10.dp))
        Box(
          modifier =
            Modifier
              .fillMaxWidth()
              .height(84.dp)
              .clip(RoundedCornerShape(14.dp))
              .background(colors.inputBg)
              .border(1.dp, colors.cardBorder, RoundedCornerShape(14.dp))
              .padding(12.dp),
        ) {
          if (reportNote.isEmpty()) {
            Text(strings.reportNotePlaceholder, color = colors.textMuted, style = MaterialTheme.typography.bodyMedium)
          }
          BasicTextField(
            value = reportNote,
            onValueChange = { if (it.length <= 500) reportNote = it },
            textStyle = MaterialTheme.typography.bodyMedium.copy(color = colors.textPrimary),
            cursorBrush = SolidColor(NeonBlueEnd),
            modifier = Modifier.fillMaxSize(),
          )
        }

        Spacer(modifier = Modifier.height(16.dp))
        NeonGradientButton(
          text = strings.submitReportButton,
          enabled = !isSubmittingReport,
          gradientColors = listOf(BadgeRed, PurpleAccentEnd),
          onClick = {
            isSubmittingReport = true
            scope.launch {
              val res = onSubmitReport(target.id, target.name, selectedReportReason, reportNote)
              isSubmittingReport = false
              reportingTarget = null
              res.onSuccess {
                reportNote = ""
                onShowMessage(strings.reportSubmittedToast)
              }.onFailure { err ->
                val msg =
                  if (err is DuplicateReportException) strings.reportDuplicateError
                  else (err.localizedMessage ?: strings.errorTitle)
                onShowMessage(msg)
              }
            }
          },
        )
        Spacer(modifier = Modifier.height(22.dp))
      }
    }
  }
}

@Composable
private fun SegmentedTypePill(
  label: String,
  selected: Boolean,
  testTag: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val colors = LocalGroupHubColors.current
  Box(
    modifier =
      modifier
        .height(36.dp)
        .clip(RoundedCornerShape(10.dp))
        .background(
          if (selected) Brush.horizontalGradient(listOf(PurpleAccentStart, NeonBlueStart))
          else Brush.horizontalGradient(listOf(Color.Transparent, Color.Transparent))
        )
        .clickable(onClick = onClick)
        .testTag(testTag),
    contentAlignment = Alignment.Center,
  ) {
    Text(
      text = label,
      color = if (selected) Color.White else colors.textSecondary,
      style = MaterialTheme.typography.labelMedium,
      fontWeight = FontWeight.Bold,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
    )
  }
}

@Composable
private fun SectionHeaderRow(
  title: String,
  icon: @Composable () -> Unit,
) {
  val colors = LocalGroupHubColors.current
  Row(
    modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    icon()
    Spacer(modifier = Modifier.width(8.dp))
    Text(
      text = title,
      color = colors.textPrimary,
      style = MaterialTheme.typography.titleMedium,
      fontWeight = FontWeight.Bold,
    )
  }
}

@Composable
private fun FeaturedCarouselCard(
  group: GroupItem,
  iconKey: String,
  memberText: String,
  strings: AppStrings,
  onClick: () -> Unit,
) {
  val shape = RoundedCornerShape(20.dp)
  PressableScaleBox(
    onClick = onClick,
    modifier =
      Modifier
        .width(238.dp)
        .clip(shape)
        .background(Brush.linearGradient(listOf(Color(0xFF1A2254), Color(0xFF2B1B61))))
        .border(1.dp, Brush.horizontalGradient(listOf(NeonBlueEnd.copy(alpha = 0.6f), PurpleAccentEnd.copy(alpha = 0.6f))), shape),
  ) {
    Column(modifier = Modifier.fillMaxWidth().padding(14.dp)) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        GroupAvatarArt(iconKey = iconKey, imageUrl = group.effectiveCoverUrl, size = 46.dp)
        Spacer(modifier = Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
              text = group.name,
              color = Color.White,
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
              modifier = Modifier.weight(1f, fill = false),
            )
            if (group.isVerified) {
              Spacer(modifier = Modifier.width(4.dp))
              VerifiedBadgeIcon(size = 15.dp)
            }
          }
          Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            PostTypeBadgePill(type = group.type, strings = strings)
            Text(text = memberText, color = Color(0xFFCBD5E1), style = MaterialTheme.typography.labelSmall)
          }
        }
      }
      Spacer(modifier = Modifier.height(8.dp))
      Text(
        text = group.shortDescription,
        color = Color(0xFFE2E8F0),
        style = MaterialTheme.typography.bodyMedium,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}

@Composable
private fun CompactGroupPillCard(
  group: GroupItem,
  iconKey: String,
  subtitle: String,
  onClick: () -> Unit,
) {
  val colors = LocalGroupHubColors.current
  GlassCard(
    cornerRadius = 16.dp,
    modifier = Modifier.width(185.dp).clickable(onClick = onClick),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(10.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      GroupAvatarArt(iconKey = iconKey, imageUrl = group.effectiveCoverUrl, size = 42.dp)
      Spacer(modifier = Modifier.width(8.dp))
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = group.name,
          color = colors.textPrimary,
          style = MaterialTheme.typography.labelLarge,
          fontWeight = FontWeight.Bold,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Text(
          text = subtitle,
          color = colors.textSecondary,
          style = MaterialTheme.typography.labelSmall,
          maxLines = 1,
        )
      }
      if (group.platform == GroupPlatform.WHATSAPP) WhatsAppBadgeIcon(size = 20.dp) else TelegramBadgeIcon(size = 20.dp)
    }
  }
}

@Composable
private fun RemovableFilterTag(
  text: String,
  onClick: () -> Unit,
) {
  val colors = LocalGroupHubColors.current
  Row(
    verticalAlignment = Alignment.CenterVertically,
    modifier =
      Modifier
        .clip(RoundedCornerShape(12.dp))
        .background(Brush.horizontalGradient(listOf(PurpleAccentStart.copy(alpha = 0.25f), NeonBlueStart.copy(alpha = 0.25f))))
        .border(1.dp, NeonBlueEnd.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
        .clickable(onClick = onClick)
        .padding(horizontal = 10.dp, vertical = 5.dp),
  ) {
    Text(text = text, color = colors.textPrimary, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
    Spacer(modifier = Modifier.width(5.dp))
    Icon(Icons.Rounded.Close, null, tint = NeonBlueEnd, modifier = Modifier.size(14.dp))
  }
}

@Composable
private fun SheetChoiceChip(
  label: String,
  selected: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val colors = LocalGroupHubColors.current
  Box(
    modifier =
      modifier
        .height(42.dp)
        .clip(RoundedCornerShape(12.dp))
        .background(if (selected) NeonBlueStart else colors.chipInactiveBg)
        .border(1.dp, if (selected) Color.Transparent else colors.cardBorder, RoundedCornerShape(12.dp))
        .clickable(onClick = onClick)
        .padding(horizontal = 12.dp),
    contentAlignment = Alignment.Center,
  ) {
    Text(
      text = label,
      color = if (selected) Color.White else colors.textPrimary,
      style = MaterialTheme.typography.labelMedium,
      fontWeight = FontWeight.Bold,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
    )
  }
}

@Composable
private fun PlatformChip(
  label: String,
  selected: Boolean,
  testTag: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  leadingIcon: (@Composable () -> Unit)? = null,
) {
  val colors = LocalGroupHubColors.current
  val shape = RoundedCornerShape(14.dp)
  val bgModifier =
    if (selected) {
      Modifier
        .shadow(10.dp, shape, ambientColor = NeonBlueStart, spotColor = NeonBlueEnd)
        .background(Brush.horizontalGradient(listOf(NeonBlueStart, NeonBlueEnd)))
    } else {
      Modifier
        .background(colors.chipInactiveBg)
        .border(1.dp, colors.cardBorder, shape)
    }

  Box(
    modifier =
      modifier
        .height(42.dp)
        .clip(shape)
        .then(bgModifier)
        .clickable(onClick = onClick)
        .testTag(testTag),
    contentAlignment = Alignment.Center,
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.Center,
      modifier = Modifier.padding(horizontal = 8.dp),
    ) {
      if (leadingIcon != null) {
        leadingIcon()
        Spacer(modifier = Modifier.width(6.dp))
      }
      Text(
        text = label,
        color = if (selected) Color.White else colors.textPrimary,
        style = MaterialTheme.typography.labelLarge,
        fontWeight = FontWeight.Bold,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}

@Composable
private fun QuickStatPill(
  icon: androidx.compose.ui.graphics.vector.ImageVector,
  count: Int,
  label: String,
  accent: Color,
  selected: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val colors = LocalGroupHubColors.current
  val shape = RoundedCornerShape(14.dp)
  Row(
    modifier =
      modifier
        .height(48.dp)
        .clip(shape)
        .background(if (selected) accent.copy(alpha = 0.22f) else colors.chipInactiveBg)
        .border(1.dp, if (selected) accent else colors.cardBorder, shape)
        .clickable(onClick = onClick)
        .padding(horizontal = 10.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.Center,
  ) {
    Icon(icon, null, tint = accent, modifier = Modifier.size(16.dp))
    Spacer(modifier = Modifier.width(6.dp))
    Text(
      text = "$count $label",
      color = if (selected) colors.textPrimary else colors.textSecondary,
      style = MaterialTheme.typography.labelMedium,
      fontWeight = FontWeight.Bold,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
    )
  }
}
