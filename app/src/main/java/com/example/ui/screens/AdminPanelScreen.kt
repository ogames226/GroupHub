package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.MergeType
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.remote.DuplicateInviteException
import com.example.data.remote.FirebaseGroupRepository
import com.example.i18n.AppLanguage
import com.example.i18n.AppStrings
import com.example.model.AdminDashboardStats
import com.example.model.AnnouncementItem
import com.example.model.CategoryItem
import com.example.model.CategorySuggestion
import com.example.model.CountryOptions
import com.example.model.GroupItem
import com.example.model.GroupPlatform
import com.example.model.GroupReview
import com.example.model.GroupReviewReport
import com.example.model.GroupStatus
import com.example.model.GroupedPostReports
import com.example.model.PlatformFilter
import com.example.model.PostType
import com.example.model.PostTypeFilter
import com.example.model.formatPostCount
import com.example.ui.components.ALL_CURATED_ICON_KEYS
import com.example.ui.components.CategoryIcon3D
import com.example.ui.components.GlassCard
import com.example.ui.components.GroupAvatarArt
import com.example.ui.components.GroupCoverImage
import com.example.ui.components.NeonGradientButton
import com.example.ui.components.PostTypeBadgePill
import com.example.ui.components.TelegramBadgeIcon
import com.example.ui.components.WhatsAppBadgeIcon
import com.example.ui.theme.BadgeRed
import com.example.ui.theme.CrownGold
import com.example.ui.theme.LocalGroupHubColors
import com.example.ui.theme.NeonBlueEnd
import com.example.ui.theme.NeonBlueStart
import com.example.ui.theme.PurpleAccentEnd
import com.example.ui.theme.PurpleAccentStart
import com.example.ui.theme.VerifiedBlue
import com.example.ui.theme.WhatsAppGreen
import kotlinx.coroutines.launch

@Composable
fun AdminPanelScreen(
  stats: AdminDashboardStats,
  groups: List<GroupItem>,
  categories: List<CategoryItem>,
  categorySuggestions: List<CategorySuggestion>,
  groupedReports: List<GroupedPostReports>,
  reviews: List<GroupReview>,
  reviewReports: List<GroupReviewReport>,
  announcements: List<AnnouncementItem>,
  language: AppLanguage,
  strings: AppStrings,
  onBack: () -> Unit,
  onLogout: () -> Unit,
  onSaveGroup: suspend (
    existingId: String?,
    name: String,
    shortDescription: String,
    fullDescription: String,
    postType: PostType,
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
  ) -> Result<Unit>,
  onFixOldPosts: suspend () -> Result<Int>,
  onSetOwnerNote: (String, String) -> Unit,
  onDeleteGroup: (String) -> Unit,
  onApproveGroup: (String) -> Unit,
  onRejectGroup: (String, String) -> Unit,
  onToggleVerified: (GroupItem) -> Unit,
  onToggleFeatured: (GroupItem) -> Unit,
  onToggleVisible: (GroupItem) -> Unit,
  onDismissReportsForGroup: (GroupedPostReports) -> Unit,
  onHideGroupAndResolveReports: (GroupedPostReports) -> Unit,
  onDeleteGroupAndResolveReports: (GroupedPostReports) -> Unit,
  onDeleteReview: (GroupReview) -> Unit,
  onDismissReviewReport: (String) -> Unit,
  onDeleteReportedReview: (GroupReviewReport) -> Unit,
  onSaveCategory: suspend (
    existingId: String?,
    nameAr: String,
    nameEn: String,
    nameFr: String,
    iconKey: String,
    colorHex: String,
    parentId: String,
    order: Int,
    isVisible: Boolean,
  ) -> Result<Unit>,
  onMergeCategories: suspend (sourceId: String, targetId: String) -> Result<Int>,
  onApproveCategorySuggestion: (CategorySuggestion) -> Unit,
  onRejectCategorySuggestion: (String) -> Unit,
  onMoveCategoryUp: (Int, List<CategoryItem>) -> Unit,
  onMoveCategoryDown: (Int, List<CategoryItem>) -> Unit,
  onToggleCategoryVisibility: (CategoryItem) -> Unit,
  onAddDefaultCategories: suspend () -> Result<Unit>,
  onPublishAnnouncement: suspend (title: String, body: String, targetGroupId: String?) -> Result<Unit>,
  onDeleteAnnouncement: (String) -> Unit,
  onCompressCover: suspend (Uri) -> Result<String>,
  onShowMessage: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  val colors = LocalGroupHubColors.current
  val scope = rememberCoroutineScope()
  var selectedTab by remember { mutableIntStateOf(0) }

  var editingGroup by remember { mutableStateOf<GroupItem?>(null) }
  var showAddGroupDialog by remember { mutableStateOf(false) }
  var rejectingGroupTarget by remember { mutableStateOf<GroupItem?>(null) }
  var rejectionReasonText by remember { mutableStateOf("") }

  var ownerNoteGroupId by remember { mutableStateOf<String?>(null) }
  var ownerNoteText by remember { mutableStateOf("") }

  var editingCategory by remember { mutableStateOf<CategoryItem?>(null) }
  var showAddCategoryDialog by remember { mutableStateOf(false) }
  var showMergeCategoriesDialog by remember { mutableStateOf(false) }

  var isFixingOldPosts by remember { mutableStateOf(false) }

  val tabs =
    listOf(
      strings.adminTabDashboard,
      strings.adminTabGroups,
      strings.adminTabSubmissions,
      strings.adminTabReports,
      strings.adminTabCategories,
      strings.adminTabAnnouncements,
      strings.adminTabReviews,
      strings.adminTabReviewReports,
    )

  Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    Column(
      modifier =
        Modifier
          .fillMaxSize()
          .widthIn(max = 680.dp)
          .statusBarsPadding()
          .navigationBarsPadding()
          .padding(horizontal = 16.dp),
    ) {
      Spacer(modifier = Modifier.height(8.dp))

      // Top Header
      Row(
        modifier = Modifier.fillMaxWidth().height(48.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        IconButton(onClick = onBack, modifier = Modifier.size(48.dp)) {
          Icon(
            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
            contentDescription = strings.backContentDesc,
            tint = colors.textPrimary,
          )
        }
        Text(
          text = strings.adminPanelTitle,
          color = colors.textPrimary,
          style = MaterialTheme.typography.titleLarge,
          fontWeight = FontWeight.Bold,
        )
        TextButton(
          onClick = onLogout,
          modifier = Modifier.testTag("admin_logout_button"),
        ) {
          Icon(
            imageVector = Icons.AutoMirrored.Rounded.Logout,
            contentDescription = strings.adminLogoutButton,
            tint = BadgeRed,
            modifier = Modifier.size(18.dp),
          )
          Spacer(modifier = Modifier.width(4.dp))
          Text(
            text = strings.adminLogoutButton,
            color = BadgeRed,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
          )
        }
      }

      Spacer(modifier = Modifier.height(8.dp))

      // Admin Section Tabs
      LazyRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        contentPadding = PaddingValues(vertical = 4.dp),
      ) {
        itemsIndexed(tabs) { index, label ->
          val active = selectedTab == index
          Box(
            modifier =
              Modifier
                .clip(RoundedCornerShape(14.dp))
                .background(
                  if (active) Brush.horizontalGradient(listOf(NeonBlueStart, PurpleAccentStart))
                  else Brush.horizontalGradient(listOf(colors.chipInactiveBg, colors.chipInactiveBg))
                )
                .border(1.dp, if (active) Color.Transparent else colors.cardBorder, RoundedCornerShape(14.dp))
                .clickable { selectedTab = index }
                .padding(horizontal = 14.dp, vertical = 10.dp)
                .testTag("admin_tab_$index"),
          ) {
            Text(
              text = label,
              color = if (active) Color.White else colors.textPrimary,
              style = MaterialTheme.typography.labelLarge,
              fontWeight = FontWeight.Bold,
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(12.dp))

      Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
        when (selectedTab) {
          // 0: DASHBOARD
          0 -> {
            Column(
              modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
              verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
              Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                StatCard(strings.statTotalGroups, stats.totalGroups.toString(), NeonBlueEnd, Modifier.weight(1f).clickable { selectedTab = 1 })
                StatCard(strings.statPendingSubmissions, stats.pendingSubmissions.toString(), CrownGold, Modifier.weight(1f).clickable { selectedTab = 2 })
              }
              Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                StatCard(strings.statOpenReports, stats.openReports.toString(), BadgeRed, Modifier.weight(1f).clickable { selectedTab = 3 })
                StatCard(strings.statCategorySuggestions, stats.pendingCategorySuggestions.toString(), PurpleAccentEnd, Modifier.weight(1f).clickable { selectedTab = 4 })
              }
              Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                StatCard(strings.adminTabReviewReports, stats.openReviewReports.toString(), CrownGold, Modifier.weight(1f).clickable { selectedTab = 7 })
                StatCard(strings.statJoinClicks, stats.totalJoinClicks.toString(), WhatsAppGreen, Modifier.weight(1f))
              }

              OutlinedButton(
                onClick = {
                  if (!isFixingOldPosts) {
                    isFixingOldPosts = true
                    scope.launch {
                      val res = onFixOldPosts()
                      isFixingOldPosts = false
                      res.onSuccess { count ->
                        onShowMessage("${strings.fixedOldPostsToast} $count")
                      }.onFailure { err ->
                        onShowMessage(err.localizedMessage ?: strings.errorTitle)
                      }
                    }
                  }
                },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().height(50.dp).testTag("admin_fix_old_posts_button"),
              ) {
                if (isFixingOldPosts) {
                  CircularProgressIndicator(color = NeonBlueEnd, modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                } else {
                  Icon(Icons.Rounded.AutoFixHigh, null, tint = NeonBlueEnd, modifier = Modifier.size(19.dp))
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(strings.fixOldPostsButton, color = NeonBlueEnd, fontWeight = FontWeight.Bold)
              }

              NeonGradientButton(
                text = strings.addDefaultCategoriesButton,
                gradientColors = listOf(PurpleAccentStart, PurpleAccentEnd),
                onClick = {
                  scope.launch {
                    onAddDefaultCategories()
                      .onSuccess { onShowMessage(strings.defaultCategoriesAddedToast) }
                      .onFailure { onShowMessage(it.localizedMessage ?: strings.errorTitle) }
                  }
                },
                modifier = Modifier.testTag("admin_dashboard_add_default_cats"),
              )

              NeonGradientButton(
                text = strings.adminAddGroup,
                onClick = {
                  editingGroup = null
                  showAddGroupDialog = true
                },
              )
            }
          }

          // 1: GROUPS & CHANNELS MANAGEMENT
          1 -> {
            var search by remember { mutableStateOf("") }
            var statusFilter by remember { mutableStateOf<GroupStatus?>(null) }
            var typeFilter by remember { mutableStateOf(PostTypeFilter.ALL) }
            var platformFilter by remember { mutableStateOf(PlatformFilter.ALL) }
            val filtered =
              remember(groups, search, statusFilter, typeFilter, platformFilter) {
                val q = search.trim().lowercase()
                groups.filter { g ->
                  (statusFilter == null || g.status == statusFilter) &&
                    (typeFilter == PostTypeFilter.ALL ||
                      (typeFilter == PostTypeFilter.GROUPS && g.type == PostType.GROUP) ||
                      (typeFilter == PostTypeFilter.CHANNELS && g.type == PostType.CHANNEL)) &&
                    (platformFilter == PlatformFilter.ALL ||
                      (platformFilter == PlatformFilter.WHATSAPP && g.platform == GroupPlatform.WHATSAPP) ||
                      (platformFilter == PlatformFilter.TELEGRAM && g.platform == GroupPlatform.TELEGRAM)) &&
                    (q.isEmpty() || g.name.lowercase().contains(q) || g.shortDescription.lowercase().contains(q))
                }
              }

            Column(modifier = Modifier.fillMaxSize()) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Box(
                  modifier =
                    Modifier
                      .weight(1f)
                      .height(46.dp)
                      .clip(RoundedCornerShape(14.dp))
                      .background(colors.inputBg)
                      .border(1.dp, colors.cardBorder, RoundedCornerShape(14.dp))
                      .padding(horizontal = 12.dp),
                  contentAlignment = Alignment.CenterStart,
                ) {
                  Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Search, null, tint = colors.textSecondary, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Box(modifier = Modifier.weight(1f)) {
                      if (search.isEmpty()) {
                        Text(strings.searchPlaceholder, color = colors.textMuted, style = MaterialTheme.typography.bodyMedium)
                      }
                      BasicTextField(
                        value = search,
                        onValueChange = { search = it },
                        singleLine = true,
                        textStyle = MaterialTheme.typography.bodyMedium.copy(color = colors.textPrimary),
                        cursorBrush = SolidColor(NeonBlueEnd),
                        modifier = Modifier.fillMaxWidth(),
                      )
                    }
                  }
                }
                Button(
                  onClick = {
                    editingGroup = null
                    showAddGroupDialog = true
                  },
                  colors = ButtonDefaults.buttonColors(containerColor = NeonBlueStart),
                  modifier = Modifier.height(46.dp),
                ) {
                  Icon(Icons.Rounded.Add, contentDescription = strings.adminAddGroup, tint = Color.White)
                }
              }

              Spacer(modifier = Modifier.height(8.dp))

              LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                item { FilterMiniChip(strings.statusAll, statusFilter == null) { statusFilter = null } }
                item { FilterMiniChip(strings.statusApproved, statusFilter == GroupStatus.APPROVED) { statusFilter = GroupStatus.APPROVED } }
                item { FilterMiniChip(strings.statusPending, statusFilter == GroupStatus.PENDING) { statusFilter = GroupStatus.PENDING } }
                item { FilterMiniChip(strings.statusRejected, statusFilter == GroupStatus.REJECTED) { statusFilter = GroupStatus.REJECTED } }
                item {
                  FilterMiniChip(strings.filterGroupsOnly, typeFilter == PostTypeFilter.GROUPS) {
                    typeFilter = if (typeFilter == PostTypeFilter.GROUPS) PostTypeFilter.ALL else PostTypeFilter.GROUPS
                  }
                }
                item {
                  FilterMiniChip(strings.filterChannelsOnly, typeFilter == PostTypeFilter.CHANNELS) {
                    typeFilter = if (typeFilter == PostTypeFilter.CHANNELS) PostTypeFilter.ALL else PostTypeFilter.CHANNELS
                  }
                }
                item {
                  FilterMiniChip(strings.filterWhatsApp, platformFilter == PlatformFilter.WHATSAPP) {
                    platformFilter = if (platformFilter == PlatformFilter.WHATSAPP) PlatformFilter.ALL else PlatformFilter.WHATSAPP
                  }
                }
                item {
                  FilterMiniChip(strings.filterTelegram, platformFilter == PlatformFilter.TELEGRAM) {
                    platformFilter = if (platformFilter == PlatformFilter.TELEGRAM) PlatformFilter.ALL else PlatformFilter.TELEGRAM
                  }
                }
              }

              Spacer(modifier = Modifier.height(10.dp))

              LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 20.dp),
              ) {
                items(items = filtered, key = { it.id }) { g ->
                  val iconKey = g.customIconKey.ifBlank { categories.firstOrNull { it.id == g.categoryId }?.iconKey ?: g.categoryId }
                  GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.fillMaxWidth().padding(12.dp)) {
                      Row(verticalAlignment = Alignment.CenterVertically) {
                        GroupAvatarArt(iconKey = iconKey, imageUrl = g.effectiveCoverUrl, size = 46.dp)
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                          Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            PostTypeBadgePill(type = g.type, strings = strings)
                            Text(
                              text = g.name,
                              color = colors.textPrimary,
                              style = MaterialTheme.typography.titleMedium,
                              fontWeight = FontWeight.Bold,
                              maxLines = 1,
                              overflow = TextOverflow.Ellipsis,
                              modifier = Modifier.weight(1f, fill = false),
                            )
                          }
                          Text(
                            text = "${g.status.id.uppercase()} · ${formatPostCount(g.memberCount, g.type, language, strings)} · ${g.joinCount} ${strings.joinsUnit}",
                            color = colors.textSecondary,
                            style = MaterialTheme.typography.labelSmall,
                          )
                        }
                        if (g.platform == GroupPlatform.WHATSAPP) WhatsAppBadgeIcon(size = 24.dp) else TelegramBadgeIcon(size = 24.dp)
                      }
                      Spacer(modifier = Modifier.height(8.dp))
                      Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                      ) {
                        IconButton(onClick = { onToggleVerified(g) }) {
                          Icon(
                            Icons.Rounded.Verified,
                            contentDescription = strings.adminVerifyLabel,
                            tint = if (g.isVerified) VerifiedBlue else colors.textMuted,
                          )
                        }
                        IconButton(onClick = { onToggleFeatured(g) }) {
                          Icon(
                            Icons.Rounded.PushPin,
                            contentDescription = strings.adminFeatureLabel,
                            tint = if (g.isFeatured) CrownGold else colors.textMuted,
                          )
                        }
                        IconButton(onClick = { onToggleVisible(g) }) {
                          Icon(
                            if (g.isVisible) Icons.Rounded.Visibility else Icons.Rounded.VisibilityOff,
                            contentDescription = strings.adminVisibleLabel,
                            tint = if (g.isVisible) NeonBlueEnd else BadgeRed,
                          )
                        }
                        IconButton(
                          onClick = {
                            ownerNoteGroupId = g.id
                            ownerNoteText = g.ownerNote.orEmpty()
                          },
                        ) {
                          Icon(Icons.Rounded.EditNote, contentDescription = strings.sendOwnerNoteButton, tint = PurpleAccentEnd)
                        }
                        IconButton(
                          onClick = {
                            editingGroup = g
                            showAddGroupDialog = true
                          },
                        ) {
                          Icon(Icons.Rounded.Edit, contentDescription = strings.adminEditGroup, tint = colors.textPrimary)
                        }
                        IconButton(onClick = { onDeleteGroup(g.id) }) {
                          Icon(Icons.Rounded.Delete, contentDescription = strings.adminDeleteLabel, tint = BadgeRed)
                        }
                      }
                    }
                  }
                }
              }
            }
          }

          // 2: PENDING SUBMISSIONS
          2 -> {
            val pending = remember(groups) { groups.filter { it.status == GroupStatus.PENDING } }
            if (pending.isEmpty()) {
              EmptyAdminCard(strings.noPendingSubmissions)
            } else {
              LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 20.dp),
              ) {
                items(items = pending, key = { it.id }) { g ->
                  GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.fillMaxWidth().padding(14.dp)) {
                      Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        PostTypeBadgePill(type = g.type, strings = strings)
                        Text(g.name, color = colors.textPrimary, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                        if (g.platform == GroupPlatform.WHATSAPP) WhatsAppBadgeIcon(size = 20.dp) else TelegramBadgeIcon(size = 20.dp)
                      }
                      Spacer(modifier = Modifier.height(4.dp))
                      Text(g.shortDescription, color = colors.textSecondary, style = MaterialTheme.typography.bodyMedium)
                      Spacer(modifier = Modifier.height(4.dp))
                      Text(
                        text = "${strings.aiSafetyScoreLabel}: ${g.aiSafetyScore}%" + (if (g.aiSummary.isNotBlank()) " · ${g.aiSummary}" else ""),
                        color = if (g.aiSafetyScore >= 70) WhatsAppGreen else CrownGold,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                      )
                      Spacer(modifier = Modifier.height(4.dp))
                      Text(g.inviteUrl, color = NeonBlueEnd, style = MaterialTheme.typography.labelMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                      Spacer(modifier = Modifier.height(10.dp))
                      Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        Button(
                          onClick = { onApproveGroup(g.id) },
                          colors = ButtonDefaults.buttonColors(containerColor = WhatsAppGreen),
                          modifier = Modifier.weight(1f).height(44.dp),
                        ) {
                          Icon(Icons.Rounded.Check, null, tint = Color.White, modifier = Modifier.size(18.dp))
                          Spacer(modifier = Modifier.width(6.dp))
                          Text(strings.adminApproveButton, color = Color.White, fontWeight = FontWeight.Bold)
                        }
                        OutlinedButton(
                          onClick = {
                            rejectingGroupTarget = g
                            rejectionReasonText = ""
                          },
                          modifier = Modifier.weight(1f).height(44.dp),
                        ) {
                          Icon(Icons.Rounded.Close, null, tint = BadgeRed, modifier = Modifier.size(18.dp))
                          Spacer(modifier = Modifier.width(6.dp))
                          Text(strings.adminRejectButton, color = BadgeRed, fontWeight = FontWeight.Bold)
                        }
                      }
                    }
                  }
                }
              }
            }
          }

          // 3: REPORTS GROUPED BY POST WITH COUNTS & ACTIONS
          3 -> {
            if (groupedReports.isEmpty()) {
              EmptyAdminCard(strings.noOpenReports)
            } else {
              LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 20.dp),
              ) {
                items(items = groupedReports, key = { it.groupId }) { grouped ->
                  GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.fillMaxWidth().padding(14.dp)) {
                      Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                      ) {
                        Text(
                          text = grouped.groupName,
                          color = colors.textPrimary,
                          style = MaterialTheme.typography.titleMedium,
                          fontWeight = FontWeight.Bold,
                          modifier = Modifier.weight(1f),
                          maxLines = 1,
                          overflow = TextOverflow.Ellipsis,
                        )
                        Box(
                          modifier =
                            Modifier
                              .clip(RoundedCornerShape(50))
                              .background(if (grouped.openCount > 0) BadgeRed else colors.chipInactiveBg)
                              .padding(horizontal = 10.dp, vertical = 3.dp),
                        ) {
                          Text(
                            text = "${grouped.openCount}/${grouped.totalCount} ${strings.reportsCountBadge}",
                            color = if (grouped.openCount > 0) Color.White else colors.textSecondary,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                          )
                        }
                      }

                      Spacer(modifier = Modifier.height(8.dp))
                      grouped.reports.take(6).forEach { r ->
                        Row(
                          modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
                          verticalAlignment = Alignment.CenterVertically,
                          horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                          Column(modifier = Modifier.weight(1f)) {
                            Text(r.reason.localizedLabel(strings), color = CrownGold, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                            if (r.note.isNotBlank()) {
                              Text(r.note, color = colors.textSecondary, style = MaterialTheme.typography.bodySmall)
                            }
                          }
                          Text(
                            text = r.status.uppercase(),
                            color = if (r.status == "open") BadgeRed else colors.textMuted,
                            style = MaterialTheme.typography.labelSmall,
                          )
                        }
                        HorizontalDivider(color = colors.subtleDivider)
                      }

                      Spacer(modifier = Modifier.height(10.dp))
                      Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(
                          onClick = { onDismissReportsForGroup(grouped) },
                          modifier = Modifier.weight(1f),
                          contentPadding = PaddingValues(horizontal = 6.dp),
                        ) {
                          Text(strings.adminDismissReport, maxLines = 1, overflow = TextOverflow.Ellipsis, style = MaterialTheme.typography.labelSmall)
                        }
                        Button(
                          onClick = { onHideGroupAndResolveReports(grouped) },
                          colors = ButtonDefaults.buttonColors(containerColor = CrownGold),
                          modifier = Modifier.weight(1f),
                          contentPadding = PaddingValues(horizontal = 6.dp),
                        ) {
                          Text(strings.adminHideGroup, color = Color.Black, maxLines = 1, overflow = TextOverflow.Ellipsis, style = MaterialTheme.typography.labelSmall)
                        }
                        Button(
                          onClick = { onDeleteGroupAndResolveReports(grouped) },
                          colors = ButtonDefaults.buttonColors(containerColor = BadgeRed),
                          modifier = Modifier.weight(1f),
                          contentPadding = PaddingValues(horizontal = 6.dp),
                        ) {
                          Text(strings.adminDeleteGroup, color = Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis, style = MaterialTheme.typography.labelSmall)
                        }
                      }
                      Spacer(modifier = Modifier.height(6.dp))
                      OutlinedButton(
                        onClick = {
                          ownerNoteGroupId = grouped.groupId
                          ownerNoteText = groups.firstOrNull { it.id == grouped.groupId }?.ownerNote.orEmpty()
                        },
                        modifier = Modifier.fillMaxWidth().height(40.dp),
                      ) {
                        Icon(Icons.Rounded.EditNote, null, tint = PurpleAccentEnd, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(strings.sendOwnerNoteButton, color = PurpleAccentEnd, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                      }
                    }
                  }
                }
              }
            }
          }

          // 4: CATEGORIES MANAGEMENT + SUGGESTIONS + MERGE
          4 -> {
            val pendingSuggestions = remember(categorySuggestions) { categorySuggestions.filter { it.status == "pending" } }
            Column(modifier = Modifier.fillMaxSize()) {
              Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                Button(
                  onClick = {
                    scope.launch {
                      onAddDefaultCategories()
                        .onSuccess { onShowMessage(strings.defaultCategoriesAddedToast) }
                        .onFailure { onShowMessage(it.localizedMessage ?: strings.errorTitle) }
                    }
                  },
                  colors = ButtonDefaults.buttonColors(containerColor = PurpleAccentStart),
                  modifier = Modifier.weight(1f).height(46.dp).testTag("admin_add_default_cats_btn"),
                ) {
                  Text(strings.addDefaultCategoriesButton, color = Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis, style = MaterialTheme.typography.labelMedium)
                }
                OutlinedButton(
                  onClick = { showMergeCategoriesDialog = true },
                  enabled = categories.size >= 2,
                  modifier = Modifier.height(46.dp).testTag("admin_merge_categories_btn"),
                ) {
                  Icon(Icons.Rounded.MergeType, contentDescription = strings.mergeCategoriesTitle, tint = NeonBlueEnd, modifier = Modifier.size(18.dp))
                }
                Button(
                  onClick = {
                    editingCategory = null
                    showAddCategoryDialog = true
                  },
                  colors = ButtonDefaults.buttonColors(containerColor = NeonBlueStart),
                  modifier = Modifier.height(46.dp),
                ) {
                  Icon(Icons.Rounded.Add, contentDescription = strings.adminAddCategory, tint = Color.White)
                }
              }

              Spacer(modifier = Modifier.height(10.dp))

              LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(bottom = 20.dp),
              ) {
                if (pendingSuggestions.isNotEmpty()) {
                  item {
                    Text(
                      text = "${strings.categorySuggestionsTitle} (${pendingSuggestions.size})",
                      color = CrownGold,
                      style = MaterialTheme.typography.titleSmall,
                      fontWeight = FontWeight.Bold,
                    )
                  }
                  items(items = pendingSuggestions, key = { "sug_${it.id}" }) { sug ->
                    GlassCard(modifier = Modifier.fillMaxWidth(), borderColor = CrownGold.copy(alpha = 0.45f)) {
                      Row(
                        modifier = Modifier.fillMaxWidth().padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                      ) {
                        CategoryIcon3D(iconKey = sug.iconKey, size = 34.dp)
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                          Text("${sug.nameAr} / ${sug.nameEn}", color = colors.textPrimary, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                          if (sug.parentId.isNotBlank()) {
                            Text("${strings.parentCategoryLabel}: ${sug.parentId}", color = colors.textMuted, style = MaterialTheme.typography.labelSmall)
                          }
                        }
                        IconButton(onClick = { onApproveCategorySuggestion(sug) }) {
                          Icon(Icons.Rounded.Check, strings.adminApproveButton, tint = WhatsAppGreen)
                        }
                        IconButton(onClick = { onRejectCategorySuggestion(sug.id) }) {
                          Icon(Icons.Rounded.Close, strings.adminRejectButton, tint = BadgeRed)
                        }
                      }
                    }
                  }
                }

                itemsIndexed(items = categories, key = { _, cat -> cat.id }) { idx, cat ->
                  val swatch = parseCategoryColor(cat.colorHex, NeonBlueEnd)
                  GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                      modifier = Modifier.fillMaxWidth().padding(12.dp),
                      verticalAlignment = Alignment.CenterVertically,
                    ) {
                      CategoryIcon3D(iconKey = cat.iconKey, size = 38.dp)
                      Spacer(modifier = Modifier.width(10.dp))
                      Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                          Box(modifier = Modifier.size(10.dp).clip(CircleShape).background(swatch))
                          Spacer(modifier = Modifier.width(6.dp))
                          Text(
                            text = cat.localizedName(language),
                            color = colors.textPrimary,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                          )
                        }
                        Text(
                          text = buildString {
                            append("#${cat.order} · ${cat.iconKey}")
                            if (cat.parentId.isNotBlank()) append(" · sub of ${cat.parentId}")
                          },
                          color = colors.textMuted,
                          style = MaterialTheme.typography.labelSmall,
                        )
                      }
                      IconButton(onClick = { onMoveCategoryUp(idx, categories) }, enabled = idx > 0) {
                        Icon(Icons.Rounded.ArrowUpward, null, tint = if (idx > 0) colors.textPrimary else colors.textMuted)
                      }
                      IconButton(onClick = { onMoveCategoryDown(idx, categories) }, enabled = idx < categories.lastIndex) {
                        Icon(Icons.Rounded.ArrowDownward, null, tint = if (idx < categories.lastIndex) colors.textPrimary else colors.textMuted)
                      }
                      IconButton(onClick = { onToggleCategoryVisibility(cat) }) {
                        Icon(
                          if (cat.isVisible) Icons.Rounded.Visibility else Icons.Rounded.VisibilityOff,
                          null,
                          tint = if (cat.isVisible) NeonBlueEnd else BadgeRed,
                        )
                      }
                      IconButton(
                        onClick = {
                          editingCategory = cat
                          showAddCategoryDialog = true
                        },
                      ) {
                        Icon(Icons.Rounded.Edit, null, tint = colors.textPrimary)
                      }
                    }
                  }
                }
              }
            }
          }

          // 5: ANNOUNCEMENTS
          5 -> {
            var annTitle by remember { mutableStateOf("") }
            var annBody by remember { mutableStateOf("") }
            var annGroupId by remember { mutableStateOf("") }

            LazyColumn(
              verticalArrangement = Arrangement.spacedBy(10.dp),
              contentPadding = PaddingValues(bottom = 24.dp),
            ) {
              item {
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                  Column(modifier = Modifier.fillMaxWidth().padding(14.dp)) {
                    Text(strings.adminPublishAnnouncement, color = colors.textPrimary, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(10.dp))
                    AdminTextField(value = annTitle, onValueChange = { annTitle = it }, placeholder = strings.announcementTitleLabel)
                    Spacer(modifier = Modifier.height(8.dp))
                    AdminTextField(value = annBody, onValueChange = { annBody = it }, placeholder = strings.announcementBodyLabel, singleLine = false)
                    Spacer(modifier = Modifier.height(8.dp))
                    AdminTextField(value = annGroupId, onValueChange = { annGroupId = it }, placeholder = "Target Group ID (optional)")
                    Spacer(modifier = Modifier.height(12.dp))
                    NeonGradientButton(
                      text = strings.adminPublishAnnouncement,
                      onClick = {
                        if (annTitle.isNotBlank() && annBody.isNotBlank()) {
                          scope.launch {
                            onPublishAnnouncement(annTitle, annBody, annGroupId.ifBlank { null })
                              .onSuccess {
                                annTitle = ""
                                annBody = ""
                                annGroupId = ""
                                onShowMessage(strings.announcementPublishedToast)
                              }
                              .onFailure { onShowMessage(it.localizedMessage ?: strings.errorTitle) }
                          }
                        }
                      },
                    )
                  }
                }
              }
              items(items = announcements, key = { it.id }) { ann ->
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                  Row(
                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                  ) {
                    Icon(Icons.Rounded.Campaign, null, tint = NeonBlueEnd, modifier = Modifier.size(26.dp))
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                      Text(ann.title, color = colors.textPrimary, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                      Text(ann.body, color = colors.textSecondary, style = MaterialTheme.typography.bodyMedium)
                      Text(ann.timeLabel, color = colors.textMuted, style = MaterialTheme.typography.labelSmall)
                    }
                    IconButton(onClick = { onDeleteAnnouncement(ann.id) }) {
                      Icon(Icons.Rounded.Delete, null, tint = BadgeRed)
                    }
                  }
                }
              }
            }
          }

          // 6: REVIEWS MODERATION
          6 -> {
            if (reviews.isEmpty()) {
              EmptyAdminCard(strings.noReviewsToModerate)
            } else {
              LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 20.dp),
              ) {
                items(items = reviews, key = { it.id }) { rev ->
                  GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.fillMaxWidth().padding(14.dp)) {
                      Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                      ) {
                        Column(modifier = Modifier.weight(1f)) {
                          Text(
                            text = rev.groupName.ifBlank { rev.groupId },
                            color = colors.textPrimary,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                          )
                          Row(verticalAlignment = Alignment.CenterVertically) {
                            repeat(rev.rating.coerceIn(1, 5)) {
                              Icon(Icons.Rounded.Star, null, tint = CrownGold, modifier = Modifier.size(14.dp))
                            }
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(rev.createdAtLabel, color = colors.textMuted, style = MaterialTheme.typography.labelSmall)
                          }
                        }
                        IconButton(onClick = { onDeleteReview(rev) }) {
                          Icon(Icons.Rounded.Delete, strings.adminDeleteReview, tint = BadgeRed)
                        }
                      }
                      if (rev.comment.isNotBlank()) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(rev.comment, color = colors.textSecondary, style = MaterialTheme.typography.bodyMedium)
                      }
                    }
                  }
                }
              }
            }
          }

          // 7: REVIEW REPORTS MODERATION
          else -> {
            if (reviewReports.isEmpty()) {
              EmptyAdminCard(strings.noReviewReports)
            } else {
              LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 20.dp),
              ) {
                items(items = reviewReports, key = { it.id }) { rr ->
                  GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.fillMaxWidth().padding(14.dp)) {
                      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(rr.groupName.ifBlank { rr.groupId }, color = colors.textPrimary, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Text(rr.status.uppercase(), color = if (rr.status == "open") BadgeRed else colors.textMuted, style = MaterialTheme.typography.labelSmall)
                      }
                      if (rr.reviewComment.isNotBlank()) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("\"${rr.reviewComment}\"", color = colors.textSecondary, style = MaterialTheme.typography.bodySmall)
                      }
                      if (rr.reason.isNotBlank()) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(rr.reason, color = CrownGold, style = MaterialTheme.typography.labelMedium)
                      }
                      if (rr.status == "open") {
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                          OutlinedButton(onClick = { onDismissReviewReport(rr.id) }, modifier = Modifier.weight(1f)) {
                            Text(strings.adminDismissReport, maxLines = 1, overflow = TextOverflow.Ellipsis)
                          }
                          Button(
                            onClick = { onDeleteReportedReview(rr) },
                            colors = ButtonDefaults.buttonColors(containerColor = BadgeRed),
                            modifier = Modifier.weight(1f),
                          ) {
                            Text(strings.adminDeleteReview, color = Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis)
                          }
                        }
                      }
                    }
                  }
                }
              }
            }
          }
        }
      }
    }
  }

  // Reject Group With Reason Dialog
  if (rejectingGroupTarget != null) {
    val target = rejectingGroupTarget!!
    AlertDialog(
      onDismissRequest = { rejectingGroupTarget = null },
      containerColor = colors.surfaceElevated,
      titleContentColor = colors.textPrimary,
      textContentColor = colors.textPrimary,
      title = { Text("${strings.adminRejectButton}: ${target.name}", fontWeight = FontWeight.Bold) },
      text = {
        AdminTextField(
          value = rejectionReasonText,
          onValueChange = { if (it.length <= 250) rejectionReasonText = it },
          placeholder = strings.rejectReasonPrompt,
          singleLine = false,
        )
      },
      confirmButton = {
        Button(
          onClick = {
            onRejectGroup(target.id, rejectionReasonText.trim())
            rejectingGroupTarget = null
          },
          colors = ButtonDefaults.buttonColors(containerColor = BadgeRed),
        ) {
          Text(strings.adminRejectButton, color = Color.White, fontWeight = FontWeight.Bold)
        }
      },
      dismissButton = {
        TextButton(onClick = { rejectingGroupTarget = null }) { Text(strings.cancelLabel) }
      },
    )
  }

  // Send Owner Note Dialog
  if (ownerNoteGroupId != null) {
    val targetId = ownerNoteGroupId!!
    AlertDialog(
      onDismissRequest = { ownerNoteGroupId = null },
      containerColor = colors.surfaceElevated,
      titleContentColor = colors.textPrimary,
      textContentColor = colors.textPrimary,
      title = { Text(strings.sendOwnerNoteButton, fontWeight = FontWeight.Bold) },
      text = {
        AdminTextField(
          value = ownerNoteText,
          onValueChange = { if (it.length <= 300) ownerNoteText = it },
          placeholder = strings.ownerNotePrompt,
          singleLine = false,
        )
      },
      confirmButton = {
        Button(
          onClick = {
            onSetOwnerNote(targetId, ownerNoteText.trim())
            ownerNoteGroupId = null
            onShowMessage(strings.ownerNoteSentToast)
          },
          colors = ButtonDefaults.buttonColors(containerColor = NeonBlueStart),
        ) {
          Text(strings.adminSaveButton, color = Color.White, fontWeight = FontWeight.Bold)
        }
      },
      dismissButton = {
        TextButton(onClick = { ownerNoteGroupId = null }) { Text(strings.cancelLabel) }
      },
    )
  }

  // Merge Categories Dialog
  if (showMergeCategoriesDialog && categories.size >= 2) {
    var sourceId by remember { mutableStateOf(categories.last().id) }
    var targetId by remember { mutableStateOf(categories.first().id) }
    AlertDialog(
      onDismissRequest = { showMergeCategoriesDialog = false },
      containerColor = colors.surfaceElevated,
      titleContentColor = colors.textPrimary,
      textContentColor = colors.textPrimary,
      title = { Text(strings.mergeCategoriesTitle, fontWeight = FontWeight.Bold) },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Text(strings.mergeSourceLabel, style = MaterialTheme.typography.labelMedium, color = colors.textSecondary)
          LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            items(categories) { cat ->
              FilterMiniChip(cat.localizedName(language), sourceId == cat.id) { sourceId = cat.id }
            }
          }
          Text(strings.mergeTargetLabel, style = MaterialTheme.typography.labelMedium, color = colors.textSecondary)
          LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            items(categories) { cat ->
              FilterMiniChip(cat.localizedName(language), targetId == cat.id) { targetId = cat.id }
            }
          }
        }
      },
      confirmButton = {
        Button(
          onClick = {
            if (sourceId != targetId) {
              scope.launch {
                onMergeCategories(sourceId, targetId)
                  .onSuccess {
                    showMergeCategoriesDialog = false
                    onShowMessage(strings.mergeCategoriesSuccessToast)
                  }
                  .onFailure { onShowMessage(it.localizedMessage ?: strings.errorTitle) }
              }
            }
          },
          enabled = sourceId != targetId,
          colors = ButtonDefaults.buttonColors(containerColor = PurpleAccentStart),
        ) {
          Text(strings.mergeCategoriesButton, color = Color.White, fontWeight = FontWeight.Bold)
        }
      },
      dismissButton = {
        TextButton(onClick = { showMergeCategoriesDialog = false }) { Text(strings.cancelLabel) }
      },
    )
  }

  if (showAddGroupDialog) {
    AdminGroupEditorDialog(
      existing = editingGroup,
      categories = categories,
      language = language,
      strings = strings,
      onCompressCover = onCompressCover,
      onDismiss = { showAddGroupDialog = false },
      onSave = { name, shortDesc, fullDesc, postType, platform, catId, invite, coverData, coverUrl, lang, country, tags, members, status, visible, verified, featured ->
        scope.launch {
          val res =
            onSaveGroup(
              editingGroup?.id,
              name,
              shortDesc,
              fullDesc,
              postType,
              platform,
              catId,
              invite,
              coverData,
              coverUrl,
              lang,
              country,
              tags.take(3),
              members,
              status,
              visible,
              verified,
              featured,
            )
          res.onSuccess {
            showAddGroupDialog = false
            onShowMessage(strings.adminSaveButton)
          }.onFailure { err ->
            val msg = if (err is DuplicateInviteException) strings.errorDuplicateInvite else (err.localizedMessage ?: strings.errorTitle)
            onShowMessage(msg)
          }
        }
      },
    )
  }

  if (showAddCategoryDialog) {
    AdminCategoryEditorDialog(
      existing = editingCategory,
      allCategories = categories,
      language = language,
      nextOrder = (categories.maxOfOrNull { it.order } ?: 0) + 1,
      strings = strings,
      onDismiss = { showAddCategoryDialog = false },
      onSave = { nameAr, nameEn, nameFr, iconKey, colorHex, parentId, order, visible ->
        scope.launch {
          onSaveCategory(editingCategory?.id, nameAr, nameEn, nameFr, iconKey, colorHex, parentId, order, visible)
            .onSuccess { showAddCategoryDialog = false }
            .onFailure { onShowMessage(it.localizedMessage ?: strings.errorTitle) }
        }
      },
    )
  }
}

@Composable
private fun StatCard(
  label: String,
  value: String,
  accent: Color,
  modifier: Modifier = Modifier,
) {
  val colors = LocalGroupHubColors.current
  GlassCard(modifier = modifier, borderColor = accent.copy(alpha = 0.45f)) {
    Column(modifier = Modifier.fillMaxWidth().padding(14.dp)) {
      Text(text = value, color = accent, fontSize = 26.sp, fontWeight = FontWeight.ExtraBold)
      Spacer(modifier = Modifier.height(4.dp))
      Text(
        text = label,
        color = colors.textSecondary,
        style = MaterialTheme.typography.labelMedium,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}

@Composable
private fun EmptyAdminCard(text: String) {
  val colors = LocalGroupHubColors.current
  GlassCard(modifier = Modifier.fillMaxWidth()) {
    Box(modifier = Modifier.fillMaxWidth().padding(28.dp), contentAlignment = Alignment.Center) {
      Text(text = text, color = colors.textSecondary, style = MaterialTheme.typography.titleMedium)
    }
  }
}

@Composable
private fun FilterMiniChip(
  label: String,
  selected: Boolean,
  onClick: () -> Unit,
) {
  val colors = LocalGroupHubColors.current
  Box(
    modifier =
      Modifier
        .clip(RoundedCornerShape(10.dp))
        .background(if (selected) NeonBlueStart else colors.chipInactiveBg)
        .clickable(onClick = onClick)
        .padding(horizontal = 10.dp, vertical = 6.dp),
  ) {
    Text(
      text = label,
      color = if (selected) Color.White else colors.textPrimary,
      style = MaterialTheme.typography.labelMedium,
      fontWeight = FontWeight.SemiBold,
    )
  }
}

@Composable
private fun AdminTextField(
  value: String,
  onValueChange: (String) -> Unit,
  placeholder: String,
  singleLine: Boolean = true,
  keyboardType: KeyboardType = KeyboardType.Text,
) {
  val colors = LocalGroupHubColors.current
  Box(
    modifier =
      Modifier
        .fillMaxWidth()
        .height(if (singleLine) 46.dp else 80.dp)
        .clip(RoundedCornerShape(12.dp))
        .background(colors.inputBg)
        .border(1.dp, colors.cardBorder, RoundedCornerShape(12.dp))
        .padding(horizontal = 12.dp, vertical = 10.dp),
    contentAlignment = if (singleLine) Alignment.CenterStart else Alignment.TopStart,
  ) {
    if (value.isEmpty()) {
      Text(placeholder, color = colors.textMuted, style = MaterialTheme.typography.bodyMedium)
    }
    BasicTextField(
      value = value,
      onValueChange = onValueChange,
      singleLine = singleLine,
      keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
      textStyle = MaterialTheme.typography.bodyMedium.copy(color = colors.textPrimary),
      cursorBrush = SolidColor(NeonBlueEnd),
      modifier = Modifier.fillMaxWidth(),
    )
  }
}

@Composable
private fun AdminGroupEditorDialog(
  existing: GroupItem?,
  categories: List<CategoryItem>,
  language: AppLanguage,
  strings: AppStrings,
  onCompressCover: suspend (Uri) -> Result<String>,
  onDismiss: () -> Unit,
  onSave: (
    name: String,
    shortDesc: String,
    fullDesc: String,
    postType: PostType,
    platform: GroupPlatform,
    catId: String,
    inviteUrl: String,
    coverData: String?,
    coverUrl: String?,
    lang: String,
    country: String,
    tags: List<String>,
    members: Int,
    status: GroupStatus,
    visible: Boolean,
    verified: Boolean,
    featured: Boolean,
  ) -> Unit,
) {
  val colors = LocalGroupHubColors.current
  val scope = rememberCoroutineScope()
  var name by remember { mutableStateOf(existing?.name ?: "") }
  var shortDesc by remember { mutableStateOf(existing?.shortDescription ?: "") }
  var fullDesc by remember { mutableStateOf(existing?.fullDescription ?: "") }
  var postType by remember { mutableStateOf(existing?.type ?: PostType.GROUP) }
  var platform by remember { mutableStateOf(existing?.platform ?: GroupPlatform.TELEGRAM) }
  var categoryId by remember { mutableStateOf(existing?.categoryId ?: categories.firstOrNull()?.id ?: "general") }
  var inviteUrl by remember { mutableStateOf(existing?.inviteUrl ?: "") }
  var coverData by remember { mutableStateOf(existing?.coverData ?: "") }
  var coverUrl by remember { mutableStateOf(existing?.coverUrl ?: existing?.imageUrl?.takeIf { it.startsWith("https://", ignoreCase = true) } ?: "") }
  var groupLang by remember { mutableStateOf(existing?.groupLanguage ?: "ar") }
  var country by remember { mutableStateOf(existing?.country ?: "INTL") }
  var tagsText by remember { mutableStateOf(existing?.tags?.take(3)?.joinToString(", ") ?: "") }
  var memberCountText by remember { mutableStateOf((existing?.memberCount ?: 0).toString()) }
  var status by remember { mutableStateOf(existing?.status ?: GroupStatus.APPROVED) }
  var isVisible by remember { mutableStateOf(existing?.isVisible ?: true) }
  var isVerified by remember { mutableStateOf(existing?.isVerified ?: false) }
  var isFeatured by remember { mutableStateOf(existing?.isFeatured ?: false) }
  var validationError by remember { mutableStateOf<String?>(null) }
  var isCompressingCover by remember { mutableStateOf(false) }
  var coverError by remember { mutableStateOf<String?>(null) }

  // Google Play Policy: use ONLY zero-permission PickVisualMedia
  val photoPickerLauncher =
    rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
      if (uri != null) {
        isCompressingCover = true
        coverError = null
        scope.launch {
          val result = onCompressCover(uri)
          isCompressingCover = false
          result
            .onSuccess { compressed -> coverData = compressed }
            .onFailure { err -> coverError = err.localizedMessage ?: strings.errorTitle }
        }
      }
    }

  val effectivePreview = coverData.ifBlank { coverUrl.trim().takeIf { it.startsWith("https://", ignoreCase = true) } }

  AlertDialog(
    onDismissRequest = onDismiss,
    containerColor = colors.surfaceElevated,
    titleContentColor = colors.textPrimary,
    textContentColor = colors.textPrimary,
    title = {
      Text(if (existing == null) strings.adminAddGroup else strings.adminEditGroup, fontWeight = FontWeight.Bold)
    },
    text = {
      Column(
        modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        // 16:9 Cover preview + Pick / Remove
        Box(
          modifier =
            Modifier
              .fillMaxWidth()
              .clip(RoundedCornerShape(14.dp))
              .border(1.dp, colors.cardBorder, RoundedCornerShape(14.dp)),
        ) {
          GroupCoverImage(
            coverSource = effectivePreview,
            iconKey = categoryId.ifBlank { "general" },
            contentDescription = name.ifBlank { strings.coverImageLabel },
          )
          if (isCompressingCover) {
            Box(
              modifier = Modifier.matchParentSize().background(Color.Black.copy(alpha = 0.55f)),
              contentAlignment = Alignment.Center,
            ) {
              CircularProgressIndicator(color = NeonBlueEnd, modifier = Modifier.size(28.dp))
            }
          } else if (!effectivePreview.isNullOrBlank()) {
            IconButton(
              onClick = {
                coverData = ""
                coverUrl = ""
              },
              modifier = Modifier.align(Alignment.TopEnd).padding(6.dp).size(34.dp).clip(CircleShape).background(BadgeRed),
            ) {
              Icon(Icons.Rounded.Close, strings.removeCover, tint = Color.White, modifier = Modifier.size(16.dp))
            }
          }
        }

        Button(
          onClick = {
            runCatching {
              photoPickerLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
            }.onFailure {
              coverError = strings.errorTitle
            }
          },
          enabled = !isCompressingCover,
          colors = ButtonDefaults.buttonColors(containerColor = NeonBlueStart),
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier.fillMaxWidth().height(48.dp).testTag("admin_pick_photo_button"),
        ) {
          Icon(Icons.Rounded.PhotoLibrary, null, tint = Color.White, modifier = Modifier.size(18.dp))
          Spacer(modifier = Modifier.width(6.dp))
          Text(strings.pickCoverFromDevice, color = Color.White, style = MaterialTheme.typography.labelMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        if (coverError != null) {
          Text(coverError!!, color = BadgeRed, style = MaterialTheme.typography.labelSmall)
        }

        AdminTextField(name, { name = it }, strings.groupNamePlaceholder)
        AdminTextField(shortDesc, { shortDesc = it }, strings.descriptionPlaceholder)
        AdminTextField(fullDesc, { fullDesc = it }, strings.fullDescriptionPlaceholder, singleLine = false)
        AdminTextField(inviteUrl, { inviteUrl = it }, strings.inviteUrlPlaceholder)
        AdminTextField(coverUrl, { coverUrl = it }, strings.pasteCoverUrl)
        AdminTextField(tagsText, { tagsText = it }, strings.tagsPlaceholder)
        AdminTextField(memberCountText, { memberCountText = it }, strings.memberCountLabel, keyboardType = KeyboardType.Number)

        // Post Type (Group / Channel) above Platform
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          FilterMiniChip(strings.postTypeGroup, postType == PostType.GROUP) { postType = PostType.GROUP }
          FilterMiniChip(strings.postTypeChannel, postType == PostType.CHANNEL) { postType = PostType.CHANNEL }
        }

        // Platform
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          FilterMiniChip(strings.filterWhatsApp, platform == GroupPlatform.WHATSAPP) { platform = GroupPlatform.WHATSAPP }
          FilterMiniChip(strings.filterTelegram, platform == GroupPlatform.TELEGRAM) { platform = GroupPlatform.TELEGRAM }
        }

        // Dynamic Categories
        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          items(categories) { cat ->
            FilterMiniChip(cat.localizedName(language), categoryId == cat.id) { categoryId = cat.id }
          }
        }

        // Language & Country
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          listOf("ar", "en", "fr").forEach { code ->
            FilterMiniChip(code.uppercase(), groupLang == code) { groupLang = code }
          }
        }
        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          items(CountryOptions.codes.drop(1)) { code ->
            FilterMiniChip(CountryOptions.label(code, strings), country == code) { country = code }
          }
        }

        // Status
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          FilterMiniChip(strings.statusApproved, status == GroupStatus.APPROVED) { status = GroupStatus.APPROVED }
          FilterMiniChip(strings.statusPending, status == GroupStatus.PENDING) { status = GroupStatus.PENDING }
          FilterMiniChip(strings.statusRejected, status == GroupStatus.REJECTED) { status = GroupStatus.REJECTED }
        }

        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
          Text(strings.adminVisibleLabel)
          Switch(checked = isVisible, onCheckedChange = { isVisible = it })
        }
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
          Text(strings.adminVerifyLabel)
          Switch(checked = isVerified, onCheckedChange = { isVerified = it })
        }
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
          Text(strings.adminFeatureLabel)
          Switch(checked = isFeatured, onCheckedChange = { isFeatured = it })
        }

        if (validationError != null) {
          Text(validationError!!, color = BadgeRed, style = MaterialTheme.typography.labelMedium)
        }
      }
    },
    confirmButton = {
      Button(
        onClick = {
          if (name.isBlank()) {
            validationError = strings.errorNameRequired
            return@Button
          }
          if (!FirebaseGroupRepository.isValidInviteUrl(inviteUrl)) {
            validationError = strings.errorInviteInvalid
            return@Button
          }
          val trimmedCoverUrl = coverUrl.trim()
          if (trimmedCoverUrl.isNotEmpty() && !trimmedCoverUrl.startsWith("https://", ignoreCase = true)) {
            validationError = strings.coverUrlHttpsError
            return@Button
          }
          val tags = tagsText.split(",").map { it.trim() }.filter { it.isNotEmpty() }.take(3)
          val members = memberCountText.toIntOrNull() ?: 0
          onSave(
            name,
            shortDesc,
            fullDesc,
            postType,
            platform,
            categoryId,
            inviteUrl,
            coverData.ifBlank { null },
            trimmedCoverUrl.ifBlank { null },
            groupLang,
            country,
            tags,
            members,
            status,
            isVisible,
            isVerified,
            isFeatured,
          )
        },
        colors = ButtonDefaults.buttonColors(containerColor = NeonBlueStart),
      ) {
        Text(strings.adminSaveButton, color = Color.White, fontWeight = FontWeight.Bold)
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) { Text(strings.closeLabel) }
    },
  )
}

@Composable
private fun AdminCategoryEditorDialog(
  existing: CategoryItem?,
  allCategories: List<CategoryItem>,
  language: AppLanguage,
  nextOrder: Int,
  strings: AppStrings,
  onDismiss: () -> Unit,
  onSave: (
    nameAr: String,
    nameEn: String,
    nameFr: String,
    iconKey: String,
    colorHex: String,
    parentId: String,
    order: Int,
    isVisible: Boolean,
  ) -> Unit,
) {
  val colors = LocalGroupHubColors.current
  var nameAr by remember { mutableStateOf(existing?.nameAr ?: "") }
  var nameEn by remember { mutableStateOf(existing?.nameEn ?: "") }
  var nameFr by remember { mutableStateOf(existing?.nameFr ?: "") }
  var iconKey by remember { mutableStateOf(existing?.iconKey ?: "general") }
  var colorHex by remember { mutableStateOf(existing?.colorHex ?: "#3B82F6") }
  var parentId by remember { mutableStateOf(existing?.parentId ?: "") }
  var orderText by remember { mutableStateOf((existing?.order ?: nextOrder).toString()) }
  var isVisible by remember { mutableStateOf(existing?.isVisible ?: true) }

  val iconKeys = remember { ALL_CURATED_ICON_KEYS }
  val colorPalette = remember { listOf("#3B82F6", "#8B5CF6", "#10B981", "#F59E0B", "#EF4444", "#06B6D4", "#EC4899") }
  val possibleParents = remember(allCategories, existing?.id) {
    allCategories.filter { it.id != existing?.id && it.parentId.isBlank() }
  }

  AlertDialog(
    onDismissRequest = onDismiss,
    containerColor = colors.surfaceElevated,
    titleContentColor = colors.textPrimary,
    textContentColor = colors.textPrimary,
    title = {
      Text(if (existing == null) strings.adminAddCategory else strings.adminEditCategory, fontWeight = FontWeight.Bold)
    },
    text = {
      Column(
        modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        AdminTextField(nameAr, { nameAr = it }, strings.categoryNameArLabel)
        AdminTextField(nameEn, { nameEn = it }, strings.categoryNameEnLabel)
        AdminTextField(nameFr, { nameFr = it }, strings.categoryNameFrLabel)
        AdminTextField(orderText, { orderText = it }, "Order", keyboardType = KeyboardType.Number)

        Text(strings.categoryColorLabel, style = MaterialTheme.typography.labelLarge)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          colorPalette.forEach { hex ->
            val swatch = parseCategoryColor(hex, NeonBlueStart)
            Box(
              modifier =
                Modifier
                  .size(26.dp)
                  .clip(CircleShape)
                  .background(swatch)
                  .border(
                    width = if (colorHex == hex) 2.5.dp else 1.dp,
                    color = if (colorHex == hex) Color.White else Color.Transparent,
                    shape = CircleShape,
                  )
                  .clickable { colorHex = hex },
            )
          }
        }

        Text(strings.parentCategoryLabel, style = MaterialTheme.typography.labelLarge)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          item {
            FilterMiniChip(strings.noParentCategoryLabel, parentId.isBlank()) { parentId = "" }
          }
          items(possibleParents) { p ->
            FilterMiniChip(p.localizedName(language), parentId == p.id) { parentId = p.id }
          }
        }

        Text(strings.categoryIconLabel, style = MaterialTheme.typography.labelLarge)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          items(iconKeys) { key ->
            FilterMiniChip(key, iconKey == key) { iconKey = key }
          }
        }

        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
          Text(strings.adminVisibleLabel)
          Switch(checked = isVisible, onCheckedChange = { isVisible = it })
        }
      }
    },
    confirmButton = {
      Button(
        onClick = {
          if (nameEn.isNotBlank() || nameAr.isNotBlank()) {
            onSave(
              nameAr.ifBlank { nameEn },
              nameEn.ifBlank { nameAr },
              nameFr.ifBlank { nameEn.ifBlank { nameAr } },
              iconKey,
              colorHex,
              parentId,
              orderText.toIntOrNull() ?: nextOrder,
              isVisible,
            )
          }
        },
        colors = ButtonDefaults.buttonColors(containerColor = NeonBlueStart),
      ) {
        Text(strings.adminSaveButton, color = Color.White, fontWeight = FontWeight.Bold)
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) { Text(strings.closeLabel) }
    },
  )
}
