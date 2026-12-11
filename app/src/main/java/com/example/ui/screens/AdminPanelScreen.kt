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
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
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
import com.example.model.CountryOptions
import com.example.model.GroupItem
import com.example.model.GroupPlatform
import com.example.model.GroupReport
import com.example.model.GroupStatus
import com.example.model.PlatformFilter
import com.example.ui.components.ALL_CURATED_ICON_KEYS
import com.example.ui.components.CategoryIcon3D
import com.example.ui.components.GlassCard
import com.example.ui.components.GroupAvatarArt
import com.example.ui.components.NeonGradientButton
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
  reports: List<GroupReport>,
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
  ) -> Result<Unit>,
  onDeleteGroup: (String) -> Unit,
  onApproveGroup: (String) -> Unit,
  onRejectGroup: (String) -> Unit,
  onToggleVerified: (GroupItem) -> Unit,
  onToggleFeatured: (GroupItem) -> Unit,
  onToggleVisible: (GroupItem) -> Unit,
  onDismissReport: (String) -> Unit,
  onHideReportedGroup: (GroupReport) -> Unit,
  onDeleteReportedGroup: (GroupReport) -> Unit,
  onSaveCategory: suspend (
    existingId: String?,
    nameAr: String,
    nameEn: String,
    nameFr: String,
    iconKey: String,
    order: Int,
    isVisible: Boolean,
  ) -> Result<Unit>,
  onMoveCategoryUp: (Int, List<CategoryItem>) -> Unit,
  onMoveCategoryDown: (Int, List<CategoryItem>) -> Unit,
  onToggleCategoryVisibility: (CategoryItem) -> Unit,
  onAddDefaultCategories: suspend () -> Result<Unit>,
  onPublishAnnouncement: suspend (title: String, body: String, targetGroupId: String?) -> Result<Unit>,
  onDeleteAnnouncement: (String) -> Unit,
  onUploadImage: suspend (Uri) -> Result<String> = { Result.failure(UnsupportedOperationException()) },
  onShowMessage: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  val colors = LocalGroupHubColors.current
  val scope = rememberCoroutineScope()
  var selectedTab by remember { mutableIntStateOf(0) }

  var editingGroup by remember { mutableStateOf<GroupItem?>(null) }
  var showAddGroupDialog by remember { mutableStateOf(false) }

  var editingCategory by remember { mutableStateOf<CategoryItem?>(null) }
  var showAddCategoryDialog by remember { mutableStateOf(false) }

  val tabs =
    listOf(
      strings.adminTabDashboard,
      strings.adminTabGroups,
      strings.adminTabSubmissions,
      strings.adminTabReports,
      strings.adminTabCategories,
      strings.adminTabAnnouncements,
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
                  if (active) {
                    Brush.horizontalGradient(listOf(NeonBlueStart, PurpleAccentStart))
                  } else {
                    Brush.horizontalGradient(listOf(colors.chipInactiveBg, colors.chipInactiveBg))
                  }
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
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
              ) {
                StatCard(
                  label = strings.statTotalGroups,
                  value = stats.totalGroups.toString(),
                  accent = NeonBlueEnd,
                  modifier = Modifier.weight(1f),
                )
                StatCard(
                  label = strings.statPendingSubmissions,
                  value = stats.pendingSubmissions.toString(),
                  accent = CrownGold,
                  modifier = Modifier.weight(1f).clickable { selectedTab = 2 },
                )
              }
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
              ) {
                StatCard(
                  label = strings.statOpenReports,
                  value = stats.openReports.toString(),
                  accent = BadgeRed,
                  modifier = Modifier.weight(1f).clickable { selectedTab = 3 },
                )
                StatCard(
                  label = strings.statJoinClicks,
                  value = stats.totalJoinClicks.toString(),
                  accent = WhatsAppGreen,
                  modifier = Modifier.weight(1f),
                )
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

          // 1: GROUPS MANAGEMENT
          1 -> {
            var search by remember { mutableStateOf("") }
            var statusFilter by remember { mutableStateOf<GroupStatus?>(null) }
            var platformFilter by remember { mutableStateOf(PlatformFilter.ALL) }
            val filtered =
              remember(groups, search, statusFilter, platformFilter) {
                val q = search.trim().lowercase()
                groups.filter { g ->
                  (statusFilter == null || g.status == statusFilter) &&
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
                item {
                  FilterMiniChip(strings.statusAll, statusFilter == null) { statusFilter = null }
                }
                item {
                  FilterMiniChip(strings.statusApproved, statusFilter == GroupStatus.APPROVED) { statusFilter = GroupStatus.APPROVED }
                }
                item {
                  FilterMiniChip(strings.statusPending, statusFilter == GroupStatus.PENDING) { statusFilter = GroupStatus.PENDING }
                }
                item {
                  FilterMiniChip(strings.statusRejected, statusFilter == GroupStatus.REJECTED) { statusFilter = GroupStatus.REJECTED }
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
                  val iconKey = categories.firstOrNull { it.id == g.categoryId }?.iconKey ?: g.categoryId
                  GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.fillMaxWidth().padding(12.dp)) {
                      Row(verticalAlignment = Alignment.CenterVertically) {
                        GroupAvatarArt(iconKey = iconKey, imageUrl = g.imageUrl, size = 46.dp)
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                          Text(
                            text = g.name,
                            color = colors.textPrimary,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                          )
                          Text(
                            text = "${g.status.id.uppercase()} · ${g.joinCount} ${strings.joinsUnit}",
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
                      Text(g.name, color = colors.textPrimary, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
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
                          onClick = { onRejectGroup(g.id) },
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

          // 3: REPORTS
          3 -> {
            if (reports.isEmpty()) {
              EmptyAdminCard(strings.noOpenReports)
            } else {
              LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 20.dp),
              ) {
                items(items = reports, key = { it.id }) { r ->
                  GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.fillMaxWidth().padding(14.dp)) {
                      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(r.groupName, color = colors.textPrimary, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text(r.status.uppercase(), color = if (r.status == "open") BadgeRed else colors.textMuted, style = MaterialTheme.typography.labelSmall)
                      }
                      Spacer(modifier = Modifier.height(4.dp))
                      Text(r.reason.localizedLabel(strings), color = CrownGold, style = MaterialTheme.typography.labelLarge)
                      if (r.note.isNotBlank()) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(r.note, color = colors.textSecondary, style = MaterialTheme.typography.bodyMedium)
                      }
                      if (r.status == "open") {
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                          OutlinedButton(
                            onClick = { onDismissReport(r.id) },
                            modifier = Modifier.weight(1f),
                          ) {
                            Text(strings.adminDismissReport, maxLines = 1, overflow = TextOverflow.Ellipsis)
                          }
                          Button(
                            onClick = { onHideReportedGroup(r) },
                            colors = ButtonDefaults.buttonColors(containerColor = CrownGold),
                            modifier = Modifier.weight(1f),
                          ) {
                            Text(strings.adminHideGroup, color = Color.Black, maxLines = 1, overflow = TextOverflow.Ellipsis)
                          }
                          Button(
                            onClick = { onDeleteReportedGroup(r) },
                            colors = ButtonDefaults.buttonColors(containerColor = BadgeRed),
                            modifier = Modifier.weight(1f),
                          ) {
                            Text(strings.adminDeleteGroup, color = Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis)
                          }
                        }
                      }
                    }
                  }
                }
              }
            }
          }

          // 4: CATEGORIES MANAGEMENT
          4 -> {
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
                  Text(strings.addDefaultCategoriesButton, color = Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis)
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
                itemsIndexed(items = categories, key = { _, cat -> cat.id }) { idx, cat ->
                  GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                      modifier = Modifier.fillMaxWidth().padding(12.dp),
                      verticalAlignment = Alignment.CenterVertically,
                    ) {
                      CategoryIcon3D(iconKey = cat.iconKey, size = 40.dp)
                      Spacer(modifier = Modifier.width(10.dp))
                      Column(modifier = Modifier.weight(1f)) {
                        Text(
                          text = cat.localizedName(language),
                          color = colors.textPrimary,
                          style = MaterialTheme.typography.titleMedium,
                          fontWeight = FontWeight.Bold,
                        )
                        Text(
                          text = "#${cat.order} · ${cat.iconKey}",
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
        }
      }
    }
  }

  if (showAddGroupDialog) {
    AdminGroupEditorDialog(
      existing = editingGroup,
      categories = categories,
      language = language,
      strings = strings,
      onUploadImage = onUploadImage,
      onDismiss = { showAddGroupDialog = false },
      onSave = { name, shortDesc, fullDesc, platform, catId, invite, img, lang, country, tags, members, status, visible, verified, featured ->
        scope.launch {
          val res =
            onSaveGroup(
              editingGroup?.id,
              name,
              shortDesc,
              fullDesc,
              platform,
              catId,
              invite,
              img,
              lang,
              country,
              tags,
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
      nextOrder = (categories.maxOfOrNull { it.order } ?: 0) + 1,
      strings = strings,
      onDismiss = { showAddCategoryDialog = false },
      onSave = { nameAr, nameEn, nameFr, iconKey, order, visible ->
        scope.launch {
          onSaveCategory(editingCategory?.id, nameAr, nameEn, nameFr, iconKey, order, visible)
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
  onUploadImage: suspend (Uri) -> Result<String>,
  onDismiss: () -> Unit,
  onSave: (
    name: String,
    shortDesc: String,
    fullDesc: String,
    platform: GroupPlatform,
    catId: String,
    inviteUrl: String,
    imageUrl: String?,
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
  var platform by remember { mutableStateOf(existing?.platform ?: GroupPlatform.TELEGRAM) }
  var categoryId by remember { mutableStateOf(existing?.categoryId ?: categories.firstOrNull()?.id ?: "general") }
  var inviteUrl by remember { mutableStateOf(existing?.inviteUrl ?: "") }
  var imageUrl by remember { mutableStateOf(existing?.imageUrl ?: "") }
  var groupLang by remember { mutableStateOf(existing?.groupLanguage ?: "ar") }
  var country by remember { mutableStateOf(existing?.country ?: "INTL") }
  var tagsText by remember { mutableStateOf(existing?.tags?.joinToString(", ") ?: "") }
  var memberCountText by remember { mutableStateOf((existing?.memberCount ?: 0).toString()) }
  var status by remember { mutableStateOf(existing?.status ?: GroupStatus.APPROVED) }
  var isVisible by remember { mutableStateOf(existing?.isVisible ?: true) }
  var isVerified by remember { mutableStateOf(existing?.isVerified ?: false) }
  var isFeatured by remember { mutableStateOf(existing?.isFeatured ?: false) }
  var validationError by remember { mutableStateOf<String?>(null) }
  var isUploadingImage by remember { mutableStateOf(false) }
  var imageUploadError by remember { mutableStateOf<String?>(null) }

  fun handlePickedUri(uri: Uri?) {
    if (uri == null) return
    isUploadingImage = true
    imageUploadError = null
    scope.launch {
      val result = onUploadImage(uri)
      isUploadingImage = false
      result
        .onSuccess { uploaded -> imageUrl = uploaded }
        .onFailure { err -> imageUploadError = err.localizedMessage ?: strings.errorTitle }
    }
  }

  val filePickerLauncher =
    rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
      handlePickedUri(uri)
    }

  val photoPickerLauncher =
    rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
      handlePickedUri(uri)
    }

  val legacyImageLauncher =
    rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
      handlePickedUri(uri)
    }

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
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Box(contentAlignment = Alignment.TopEnd) {
            GroupAvatarArt(
              iconKey = categoryId.ifBlank { "general" },
              imageUrl = imageUrl.ifBlank { null },
              size = 56.dp,
            )
            if (isUploadingImage) {
              Box(
                modifier =
                  Modifier
                    .size(56.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color.Black.copy(alpha = 0.55f)),
                contentAlignment = Alignment.Center,
              ) {
                CircularProgressIndicator(color = NeonBlueEnd, modifier = Modifier.size(22.dp), strokeWidth = 2.dp)
              }
            } else if (imageUrl.isNotBlank()) {
              Box(
                modifier =
                  Modifier
                    .size(22.dp)
                    .clip(CircleShape)
                    .background(BadgeRed)
                    .clickable { imageUrl = "" },
                contentAlignment = Alignment.Center,
              ) {
                Icon(Icons.Rounded.Close, strings.closeLabel, tint = Color.White, modifier = Modifier.size(14.dp))
              }
            }
          }
          Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Button(
              onClick = {
                runCatching { filePickerLauncher.launch(arrayOf("image/*")) }
                  .onFailure {
                    runCatching { legacyImageLauncher.launch("image/*") }
                      .onFailure { imageUploadError = strings.errorTitle }
                  }
              },
              enabled = !isUploadingImage,
              colors = ButtonDefaults.buttonColors(containerColor = NeonBlueStart),
              shape = RoundedCornerShape(12.dp),
              contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
              modifier = Modifier.fillMaxWidth().height(48.dp).testTag("admin_pick_file_button"),
            ) {
              Icon(Icons.Rounded.FolderOpen, null, tint = Color.White, modifier = Modifier.size(16.dp))
              Spacer(modifier = Modifier.width(6.dp))
              Text(strings.pickFromDeviceFiles, color = Color.White, style = MaterialTheme.typography.labelMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            OutlinedButton(
              onClick = {
                runCatching {
                  photoPickerLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                }.onFailure {
                  runCatching { legacyImageLauncher.launch("image/*") }
                    .onFailure { imageUploadError = strings.errorTitle }
                }
              },
              enabled = !isUploadingImage,
              shape = RoundedCornerShape(12.dp),
              contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
              modifier = Modifier.fillMaxWidth().height(48.dp).testTag("admin_pick_photo_button"),
            ) {
              Icon(Icons.Rounded.PhotoLibrary, null, tint = PurpleAccentEnd, modifier = Modifier.size(16.dp))
              Spacer(modifier = Modifier.width(6.dp))
              Text(strings.pickPhotoFromDevice, color = colors.textPrimary, style = MaterialTheme.typography.labelMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
          }
        }
        if (imageUploadError != null) {
          Text(imageUploadError!!, color = BadgeRed, style = MaterialTheme.typography.labelSmall)
        }
        AdminTextField(name, { name = it }, strings.groupNamePlaceholder)
        AdminTextField(shortDesc, { shortDesc = it }, strings.descriptionPlaceholder)
        AdminTextField(fullDesc, { fullDesc = it }, strings.fullDescriptionPlaceholder, singleLine = false)
        AdminTextField(inviteUrl, { inviteUrl = it }, strings.inviteUrlPlaceholder)
        AdminTextField(imageUrl, { imageUrl = it }, strings.imageUrlPlaceholder)
        AdminTextField(tagsText, { tagsText = it }, strings.tagsPlaceholder)
        AdminTextField(memberCountText, { memberCountText = it }, strings.memberCountLabel, keyboardType = KeyboardType.Number)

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
          val tags = tagsText.split(",").map { it.trim() }.filter { it.isNotEmpty() }
          val members = memberCountText.toIntOrNull() ?: 0
          onSave(
            name,
            shortDesc,
            fullDesc,
            platform,
            categoryId,
            inviteUrl,
            imageUrl.ifBlank { null },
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
  nextOrder: Int,
  strings: AppStrings,
  onDismiss: () -> Unit,
  onSave: (nameAr: String, nameEn: String, nameFr: String, iconKey: String, order: Int, isVisible: Boolean) -> Unit,
) {
  val colors = LocalGroupHubColors.current
  var nameAr by remember { mutableStateOf(existing?.nameAr ?: "") }
  var nameEn by remember { mutableStateOf(existing?.nameEn ?: "") }
  var nameFr by remember { mutableStateOf(existing?.nameFr ?: "") }
  var iconKey by remember { mutableStateOf(existing?.iconKey ?: "general") }
  var orderText by remember { mutableStateOf((existing?.order ?: nextOrder).toString()) }
  var isVisible by remember { mutableStateOf(existing?.isVisible ?: true) }

  val iconKeys = remember { ALL_CURATED_ICON_KEYS }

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
