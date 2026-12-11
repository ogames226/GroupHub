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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Casino
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.NewReleases
import androidx.compose.material.icons.rounded.QrCodeScanner
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.i18n.AppLanguage
import com.example.i18n.AppStrings
import com.example.model.AiDiscoveryMatch
import com.example.model.AsyncState
import com.example.model.CategoryItem
import com.example.model.CountryOptions
import com.example.model.GroupItem
import com.example.model.GroupPlatform
import com.example.model.LanguageFilterOptions
import com.example.model.PlatformFilter
import com.example.model.SortOption
import com.example.model.formatMemberCount
import com.example.ui.components.CrownIcon3D
import com.example.ui.components.ErrorStateCard
import com.example.ui.components.GlassCard
import com.example.ui.components.GroupAvatarArt
import com.example.ui.components.GroupRowCard
import com.example.ui.components.LoadingSkeletonList
import com.example.ui.components.OfflineBanner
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
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
  groupsState: AsyncState<List<GroupItem>>,
  featuredGroups: List<GroupItem>,
  weeklyTrendingGroups: List<GroupItem>,
  recentlyViewed: List<GroupItem>,
  categories: List<CategoryItem>,
  availableTags: List<String>,
  searchQuery: String,
  platformFilter: PlatformFilter,
  selectedCategoryId: String?,
  selectedTagFilter: String?,
  selectedLanguageFilter: String,
  selectedCountryFilter: String,
  sortOption: SortOption,
  hasMoreGroups: Boolean,
  isOffline: Boolean,
  unreadAlertCount: Int,
  isRefreshing: Boolean,
  language: AppLanguage,
  strings: AppStrings,
  onSearchQueryChanged: (String) -> Unit,
  onPlatformFilterSelected: (PlatformFilter) -> Unit,
  onClearCategoryFilter: () -> Unit,
  onTagFilterSelected: (String?) -> Unit,
  onLanguageFilterSelected: (String) -> Unit,
  onCountryFilterSelected: (String) -> Unit,
  onSortOptionSelected: (SortOption) -> Unit,
  onResetFilters: () -> Unit,
  onLoadMore: () -> Unit,
  onRetry: () -> Unit,
  onRefresh: () -> Unit,
  onOpenCategories: () -> Unit,
  onOpenNotifications: () -> Unit,
  onRandomDiscovery: () -> Unit,
  onQrCodeScanned: (String) -> Unit,
  onAskAiAssistant: suspend (String) -> List<AiDiscoveryMatch>,
  onGroupClick: (GroupItem) -> Unit,
  onToggleFavorite: (GroupItem) -> Unit,
  modifier: Modifier = Modifier,
) {
  val colors = LocalGroupHubColors.current
  val scope = rememberCoroutineScope()
  var showFilterSheet by remember { mutableStateOf(false) }
  var showQrScanner by remember { mutableStateOf(false) }
  var showAiSheet by remember { mutableStateOf(false) }

  var aiQuery by remember { mutableStateOf("") }
  var aiResults by remember { mutableStateOf<List<AiDiscoveryMatch>>(emptyList()) }
  var aiHasSearched by remember { mutableStateOf(false) }
  var isAiLoading by remember { mutableStateOf(false) }

  val categoryMap = remember(categories) { categories.associateBy { it.id } }
  val activeCategory = selectedCategoryId?.let { categoryMap[it] }
  val hasActiveAdvancedFilter =
    selectedLanguageFilter != "ALL" || selectedCountryFilter != "ALL" || sortOption != SortOption.NEWEST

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

      // Top Header: GroupHub Brand Logo + QR Scanner + Notification Bell
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Box(
            modifier =
              Modifier
                .size(44.dp)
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
              fontSize = 22.sp,
              lineHeight = 25.sp,
            )
            Text(
              text = strings.tagline,
              color = colors.textSecondary,
              style = MaterialTheme.typography.labelSmall,
              letterSpacing = 0.5.sp,
            )
          }
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
          IconButton(
            onClick = { showQrScanner = true },
            modifier = Modifier.size(48.dp).testTag("home_scan_qr_button"),
          ) {
            Icon(
              imageVector = Icons.Rounded.QrCodeScanner,
              contentDescription = strings.scanQrTooltip,
              tint = NeonBlueEnd,
              modifier = Modifier.size(26.dp),
            )
          }

          IconButton(
            onClick = onOpenNotifications,
            modifier = Modifier.size(48.dp).testTag("home_notifications_button"),
          ) {
            Box {
              Icon(
                imageVector = Icons.Outlined.Notifications,
                contentDescription = strings.notificationsTitle,
                tint = colors.textPrimary,
                modifier = Modifier.size(28.dp),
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
        OfflineBanner(text = strings.offlineBannerText)
      }

      Spacer(modifier = Modifier.height(10.dp))

      // Search Input + Filter & Sort Button
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Box(
          modifier =
            Modifier
              .weight(1f)
              .height(50.dp)
              .clip(RoundedCornerShape(16.dp))
              .background(colors.inputBg)
              .border(1.dp, colors.cardBorder, RoundedCornerShape(16.dp))
              .padding(horizontal = 14.dp),
          contentAlignment = Alignment.CenterStart,
        ) {
          Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Rounded.Search, null, tint = colors.textSecondary, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.width(10.dp))
            Box(modifier = Modifier.weight(1f)) {
              if (searchQuery.isEmpty()) {
                Text(
                  text = strings.searchPlaceholder,
                  color = colors.textMuted,
                  style = MaterialTheme.typography.bodyLarge,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
              }
              BasicTextField(
                value = searchQuery,
                onValueChange = onSearchQueryChanged,
                singleLine = true,
                textStyle = MaterialTheme.typography.bodyLarge.copy(color = colors.textPrimary),
                cursorBrush = SolidColor(NeonBlueEnd),
                modifier = Modifier.fillMaxWidth().testTag("home_search_input"),
              )
            }
            if (searchQuery.isNotEmpty()) {
              IconButton(
                onClick = { onSearchQueryChanged("") },
                modifier = Modifier.size(36.dp).testTag("home_search_clear"),
              ) {
                Icon(Icons.Rounded.Close, strings.clearCategoryFilter, tint = colors.textSecondary, modifier = Modifier.size(18.dp))
              }
            }
          }
        }

        Box(
          modifier =
            Modifier
              .size(50.dp)
              .clip(RoundedCornerShape(16.dp))
              .background(
                if (hasActiveAdvancedFilter) {
                  Brush.linearGradient(listOf(NeonBlueStart, PurpleAccentStart))
                } else {
                  Brush.linearGradient(listOf(colors.inputBg, colors.inputBg))
                }
              )
              .border(1.dp, colors.cardBorder, RoundedCornerShape(16.dp))
              .clickable { showFilterSheet = true }
              .testTag("home_filter_button"),
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            imageVector = Icons.Rounded.Tune,
            contentDescription = strings.filtersAndSortTitle,
            tint = if (hasActiveAdvancedFilter) Color.White else colors.textPrimary,
            modifier = Modifier.size(22.dp),
          )
        }
      }

      Spacer(modifier = Modifier.height(10.dp))

      // Platform Filter Chips: All | WhatsApp | Telegram
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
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
          leadingIcon = { WhatsAppBadgeIcon(size = 20.dp) },
          onClick = { onPlatformFilterSelected(PlatformFilter.WHATSAPP) },
          modifier = Modifier.weight(1f),
        )
        PlatformChip(
          label = strings.filterTelegram,
          selected = platformFilter == PlatformFilter.TELEGRAM,
          testTag = "chip_filter_telegram",
          leadingIcon = { TelegramBadgeIcon(size = 20.dp) },
          onClick = { onPlatformFilterSelected(PlatformFilter.TELEGRAM) },
          modifier = Modifier.weight(1f),
        )
      }

      // Popular Sub-Tag Filter Chips
      if (availableTags.isNotEmpty()) {
        Spacer(modifier = Modifier.height(8.dp))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          items(availableTags) { tag ->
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

      if (activeCategory != null || selectedTagFilter != null || hasActiveAdvancedFilter) {
        Spacer(modifier = Modifier.height(8.dp))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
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
        }
      }

      Spacer(modifier = Modifier.height(10.dp))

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
            Box(modifier = Modifier.fillMaxSize().padding(top = 24.dp)) {
              ErrorStateCard(
                title = strings.errorTitle,
                message = groupsState.message,
                retryLabel = strings.retryButton,
                onRetry = onRetry,
              )
            }
          }

          is AsyncState.Success -> {
            val groups = groupsState.data
            val isUnfilteredBrowse =
              searchQuery.isBlank() &&
                platformFilter == PlatformFilter.ALL &&
                selectedCategoryId == null &&
                selectedTagFilter == null &&
                selectedLanguageFilter == "ALL" &&
                selectedCountryFilter == "ALL"

            LazyColumn(
              modifier = Modifier.fillMaxSize().testTag("home_groups_list"),
              contentPadding = PaddingValues(bottom = 84.dp),
              verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              // Promo Banner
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
                    RocketIllustration3D(size = 76.dp)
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

              // Quick Discovery Bar: Feeling Lucky + AI Assistant
              item {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                  Box(
                    modifier =
                      Modifier
                        .weight(1f)
                        .height(44.dp)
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
                        .height(44.dp)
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
                        memberText = formatMemberCount(group.memberCount, language, strings.memberUnit),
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
                        subtitle = formatMemberCount(group.memberCount, language, strings.memberUnit),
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
              } else {
                items(items = groups, key = { it.id }) { group ->
                  GroupRowCard(
                    group = group,
                    categoryIconKey = categoryMap[group.categoryId]?.iconKey ?: group.categoryId,
                    formattedMemberCount = formatMemberCount(group.memberCount, language, strings.memberUnit),
                    strings = strings,
                    onClick = { onGroupClick(group) },
                    onToggleFavorite = { onToggleFavorite(group) },
                  )
                }

                if (hasMoreGroups) {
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
    }

    // Floating AI Discovery Assistant FAB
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

  // AI Semantic Discovery Assistant Sheet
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
        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(Icons.Rounded.AutoAwesome, null, tint = NeonBlueEnd, modifier = Modifier.size(24.dp))
          Spacer(modifier = Modifier.width(8.dp))
          Text(strings.aiAssistantTitle, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(strings.aiAssistantSubtitle, color = colors.textSecondary, style = MaterialTheme.typography.bodySmall)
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
        Button(
          onClick = {
            if (aiQuery.isNotBlank() && !isAiLoading) {
              isAiLoading = true
              scope.launch {
                aiResults = onAskAiAssistant(aiQuery.trim())
                aiHasSearched = true
                isAiLoading = false
              }
            }
          },
          colors = ButtonDefaults.buttonColors(containerColor = NeonBlueStart),
          modifier = Modifier.fillMaxWidth().height(48.dp).testTag("ai_assistant_submit"),
        ) {
          if (isAiLoading) {
            CircularProgressIndicator(color = Color.White, modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
          } else {
            Icon(Icons.Rounded.AutoAwesome, null, tint = Color.White, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(strings.aiAssistantAskButton, color = Color.White, fontWeight = FontWeight.Bold)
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
                GroupAvatarArt(iconKey = iconKey, imageUrl = match.group.imageUrl, size = 46.dp)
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
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
          SortOption.entries.forEach { option ->
            val selected = sortOption == option
            SheetChoiceChip(
              label = option.localizedLabel(strings),
              selected = selected,
              onClick = { onSortOptionSelected(option) },
              modifier = Modifier.weight(1f),
            )
          }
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
  onClick: () -> Unit,
) {
  val shape = RoundedCornerShape(20.dp)
  PressableScaleBox(
    onClick = onClick,
    modifier =
      Modifier
        .width(235.dp)
        .clip(shape)
        .background(Brush.linearGradient(listOf(Color(0xFF1A2254), Color(0xFF2B1B61))))
        .border(1.dp, Brush.horizontalGradient(listOf(NeonBlueEnd.copy(alpha = 0.6f), PurpleAccentEnd.copy(alpha = 0.6f))), shape),
  ) {
    Column(modifier = Modifier.fillMaxWidth().padding(14.dp)) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        GroupAvatarArt(iconKey = iconKey, imageUrl = group.imageUrl, size = 46.dp)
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
          Text(text = memberText, color = Color(0xFFCBD5E1), style = MaterialTheme.typography.labelSmall)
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
      GroupAvatarArt(iconKey = iconKey, imageUrl = group.imageUrl, size = 42.dp)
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
        .height(44.dp)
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
