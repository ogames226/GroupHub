package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.i18n.AppLanguage
import com.example.i18n.AppStrings
import com.example.i18n.CommunityStrings
import com.example.i18n.communityStringsFor
import com.example.model.AuthState
import com.example.model.ContributorLevel
import com.example.model.SyncStatusState
import com.example.model.UserPreferences
import com.example.ui.components.CrownIcon3D
import com.example.ui.components.GlassCard
import com.example.ui.theme.CrownGold
import com.example.ui.theme.LocalGroupHubColors
import com.example.ui.theme.NeonBlueEnd
import com.example.ui.theme.NeonBlueStart
import com.example.ui.theme.PurpleAccentEnd
import com.example.ui.theme.PurpleAccentStart
import com.example.ui.theme.WhatsAppGreen

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
  preferences: UserPreferences,
  authState: AuthState,
  myPostsCount: Int = 0,
  pendingPostsCount: Int = 0,
  strings: AppStrings,
  onOpenInstantShare: () -> Unit = {},
  onOpenMyGroups: () -> Unit = {},
  onOpenAdmin: () -> Unit,
  onSelectLanguage: (AppLanguage) -> Unit,
  onToggleDarkMode: (Boolean) -> Unit,
  onToggleSafeLinks: (Boolean) -> Unit,
  onToggleHideBadge: (Boolean) -> Unit,
  onClearHistory: () -> Unit,
  cStrings: CommunityStrings = communityStringsFor(preferences.language),
  syncStatus: SyncStatusState = SyncStatusState(),
  onOpenCommunityHubs: () -> Unit = {},
  onOpenNearby: () -> Unit = {},
  onToggleManualOffline: (Boolean) -> Unit = {},
  onSyncNow: () -> Unit = {},
  modifier: Modifier = Modifier,
) {
  val colors = LocalGroupHubColors.current
  var showLanguageSheet by remember { mutableStateOf(false) }
  var showPrivacySheet by remember { mutableStateOf(false) }
  var showAboutSheet by remember { mutableStateOf(false) }

  Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    Column(
      modifier =
        Modifier
          .fillMaxSize()
          .widthIn(max = 600.dp)
          .statusBarsPadding()
          .verticalScroll(rememberScrollState())
          .padding(horizontal = 16.dp),
    ) {
      Spacer(modifier = Modifier.height(10.dp))

      Row(
        modifier = Modifier.fillMaxWidth().height(48.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Spacer(modifier = Modifier.size(32.dp))
        Text(
          text = strings.settingsTitle,
          color = colors.textPrimary,
          style = MaterialTheme.typography.titleLarge,
          fontWeight = FontWeight.Bold,
        )
        Icon(Icons.Outlined.Settings, null, tint = colors.textPrimary, modifier = Modifier.size(28.dp))
      }

      Spacer(modifier = Modifier.height(14.dp))

      // Profile Card (reflects real auth state without hardcoded persona)
      GlassCard(modifier = Modifier.fillMaxWidth()) {
        Row(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
          Box(contentAlignment = Alignment.TopCenter) {
            Box(
              modifier =
                Modifier
                  .padding(top = 8.dp)
                  .size(64.dp)
                  .shadow(12.dp, CircleShape, ambientColor = NeonBlueStart, spotColor = PurpleAccentEnd)
                  .clip(CircleShape)
                  .background(Brush.linearGradient(listOf(Color(0xFF0E1B42), Color(0xFF281959))))
                  .border(2.5.dp, Brush.linearGradient(listOf(NeonBlueEnd, PurpleAccentEnd)), CircleShape),
              contentAlignment = Alignment.Center,
            ) {
              Text(
                text = if (authState.isAdmin) "AD" else "GH",
                color = Color.White,
                fontSize = 20.sp,
                fontWeight = FontWeight.ExtraBold,
              )
            }
            if (authState.isAdmin && !preferences.hideModeratorBadge) {
              CrownIcon3D(size = 24.dp, modifier = Modifier.offset(y = (-4).dp))
            }
          }

          Spacer(modifier = Modifier.width(14.dp))

          Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Text(
                text = authState.email ?: strings.profileName,
                color = colors.textPrimary,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
              )
              if (authState.isAdmin && !preferences.hideModeratorBadge) {
                Spacer(modifier = Modifier.width(6.dp))
                CrownIcon3D(size = 20.dp)
              }
            }
            Spacer(modifier = Modifier.height(3.dp))
            Text(
              text = if (authState.isAdmin) strings.profileAdminRole else strings.profileGuestRole,
              color = colors.textSecondary,
              style = MaterialTheme.typography.bodyMedium,
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(14.dp))

      // Contributor Level & Community Stats Card
      val (level, points) =
        remember(preferences.submittedGroupsCount, preferences.reviewsPostedCount, preferences.validReportsCount) {
          ContributorLevel.fromStats(
            submissions = preferences.submittedGroupsCount,
            reviews = preferences.reviewsPostedCount,
            reports = preferences.validReportsCount,
          )
        }
      val levelLabel =
        when (level) {
          ContributorLevel.BEGINNER -> strings.levelBeginner
          ContributorLevel.EXPLORER -> strings.levelExplorer
          ContributorLevel.AMBASSADOR -> strings.levelAmbassador
        }
      val progressFraction = (points.toFloat() / ContributorLevel.AMBASSADOR.minPoints.toFloat()).coerceIn(0.08f, 1f)

      GlassCard(modifier = Modifier.fillMaxWidth().testTag("settings_contributor_card")) {
        Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(Icons.Rounded.WorkspacePremium, null, tint = CrownGold, modifier = Modifier.size(22.dp))
              Spacer(modifier = Modifier.width(8.dp))
              Text(strings.contributorCardTitle, color = colors.textPrimary, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            }
            Box(
              modifier =
                Modifier
                  .clip(RoundedCornerShape(50))
                  .background(CrownGold.copy(alpha = 0.16f))
                  .border(1.dp, CrownGold.copy(alpha = 0.5f), RoundedCornerShape(50))
                  .padding(horizontal = 10.dp, vertical = 3.dp),
            ) {
              Text(levelLabel, color = CrownGold, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
            }
          }
          Spacer(modifier = Modifier.height(10.dp))
          LinearProgressIndicator(
            progress = { progressFraction },
            color = NeonBlueEnd,
            trackColor = colors.chipInactiveBg,
            modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(50)),
          )
          Spacer(modifier = Modifier.height(12.dp))
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
            ContributorStatCol(preferences.submittedGroupsCount, strings.statSubmissionsLabel)
            ContributorStatCol(preferences.reviewsPostedCount, strings.statReviewsLabel)
            ContributorStatCol(preferences.validReportsCount, strings.statReportsLabel)
          }
          Spacer(modifier = Modifier.height(14.dp))
          HorizontalDivider(color = colors.subtleDivider)
          Spacer(modifier = Modifier.height(12.dp))
          Text(
            text = strings.achievementsTitle,
            color = colors.textPrimary,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
          )
          Spacer(modifier = Modifier.height(8.dp))
          FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            AchievementBadgeChip(
              icon = Icons.Rounded.Bolt,
              label = strings.badgeFirstPost,
              unlocked = preferences.submittedGroupsCount >= 1 || myPostsCount >= 1,
              accent = NeonBlueEnd,
            )
            AchievementBadgeChip(
              icon = Icons.Rounded.Star,
              label = strings.badgeReviewer,
              unlocked = preferences.reviewsPostedCount >= 1,
              accent = CrownGold,
            )
            AchievementBadgeChip(
              icon = Icons.Rounded.VerifiedUser,
              label = strings.badgeGuardian,
              unlocked = preferences.validReportsCount >= 1,
              accent = WhatsAppGreen,
            )
            AchievementBadgeChip(
              icon = Icons.Rounded.WorkspacePremium,
              label = strings.badgeExplorer,
              unlocked = level == ContributorLevel.AMBASSADOR,
              accent = PurpleAccentEnd,
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(14.dp))

      // Settings Menu Rows
      GlassCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.fillMaxWidth()) {
          // Channels & Groups Offline/Online Hub
          SettingsRowItem(
            icon = Icons.Rounded.FolderOpen,
            iconTint = WhatsAppGreen,
            title = cStrings.hubsTitle,
            valueLabel =
              if (syncStatus.pendingCount > 0) "${syncStatus.pendingCount} ${cStrings.pendingSyncLabel}"
              else cStrings.hubsSubtitle,
            testTag = "settings_hubs_row",
            onClick = onOpenCommunityHubs,
          )
          HorizontalDivider(color = colors.subtleDivider)

          // Nearby Communication
          SettingsRowItem(
            icon = Icons.Rounded.Bolt,
            iconTint = NeonBlueEnd,
            title = cStrings.nearbyTitle,
            valueLabel = cStrings.nearbySubtitle,
            testTag = "settings_nearby_row",
            onClick = onOpenNearby,
          )
          HorizontalDivider(color = colors.subtleDivider)

          // Manual Offline Mode Switch + Sync Now
          Row(
            modifier =
              Modifier
                .fillMaxWidth()
                .clickable { onToggleManualOffline(!preferences.manualOfflineMode) }
                .padding(horizontal = 16.dp, vertical = 12.dp)
                .testTag("settings_offline_mode_row"),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Box(
              modifier = Modifier.size(38.dp).clip(RoundedCornerShape(11.dp)).background(CrownGold.copy(alpha = 0.18f)),
              contentAlignment = Alignment.Center,
            ) {
              Icon(Icons.Rounded.Security, null, tint = CrownGold, modifier = Modifier.size(21.dp))
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
              Text(cStrings.manualOfflineToggle, color = colors.textPrimary, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
              Text(cStrings.manualOfflineHint, color = colors.textSecondary, style = MaterialTheme.typography.bodySmall)
            }
            Switch(
              checked = preferences.manualOfflineMode,
              onCheckedChange = onToggleManualOffline,
              modifier = Modifier.testTag("settings_offline_mode_switch"),
            )
          }
          HorizontalDivider(color = colors.subtleDivider)

          SettingsRowItem(
            icon = Icons.Rounded.Bolt,
            iconTint = NeonBlueEnd,
            title = cStrings.syncNowButton,
            valueLabel = if (syncStatus.isSyncing) cStrings.syncingLabel else "${syncStatus.pendingCount} ${cStrings.pendingSyncLabel}",
            testTag = "settings_sync_now_row",
            onClick = onSyncNow,
          )
          HorizontalDivider(color = colors.subtleDivider)

          // AI Quick Share Row
          SettingsRowItem(
            icon = Icons.Rounded.Bolt,
            iconTint = PurpleAccentEnd,
            title = strings.instantShareTitle,
            valueLabel = strings.instantShareButton,
            testTag = "settings_instant_share_row",
            onClick = onOpenInstantShare,
          )
          HorizontalDivider(color = colors.subtleDivider)

          // My Posts Entry Row
          SettingsRowItem(
            icon = Icons.Rounded.FolderOpen,
            iconTint = NeonBlueEnd,
            title = strings.myPostsTitle,
            valueLabel =
              when {
                pendingPostsCount > 0 -> "$myPostsCount ($pendingPostsCount ${strings.statusPendingLabel})"
                myPostsCount > 0 -> myPostsCount.toString()
                else -> null
              },
            testTag = "settings_my_posts_row",
            onClick = onOpenMyGroups,
          )
          HorizontalDivider(color = colors.subtleDivider)

          // Admin Entry Row
          SettingsRowItem(
            icon = Icons.Rounded.AdminPanelSettings,
            iconTint = CrownGold,
            title = strings.settingsAdmin,
            valueLabel = if (authState.isAdmin) strings.settingsAdminPanelHint else strings.settingsAdminLoginHint,
            testTag = "settings_admin_row",
            onClick = onOpenAdmin,
          )
          HorizontalDivider(color = colors.subtleDivider)

          SettingsRowItem(
            icon = Icons.Outlined.Language,
            iconTint = PurpleAccentEnd,
            title = strings.settingsLanguage,
            valueLabel = preferences.language.nativeLabel,
            testTag = "settings_language_row",
            onClick = { showLanguageSheet = true },
          )
          HorizontalDivider(color = colors.subtleDivider)

          Row(
            modifier =
              Modifier
                .fillMaxWidth()
                .clickable { onToggleDarkMode(!preferences.darkMode) }
                .padding(horizontal = 16.dp, vertical = 12.dp)
                .testTag("settings_dark_mode_row"),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Box(
              modifier = Modifier.size(38.dp).clip(RoundedCornerShape(11.dp)).background(PurpleAccentStart.copy(alpha = 0.18f)),
              contentAlignment = Alignment.Center,
            ) {
              Icon(Icons.Rounded.DarkMode, null, tint = PurpleAccentEnd, modifier = Modifier.size(21.dp))
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
              Text(strings.settingsAppearance, color = colors.textPrimary, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
              Text(if (preferences.darkMode) strings.darkModeLabel else strings.lightModeLabel, color = colors.textSecondary, style = MaterialTheme.typography.bodyMedium)
            }
            Switch(
              checked = preferences.darkMode,
              onCheckedChange = onToggleDarkMode,
              modifier = Modifier.testTag("settings_dark_mode_switch"),
              colors =
                SwitchDefaults.colors(
                  checkedThumbColor = Color.White,
                  checkedTrackColor = PurpleAccentStart,
                  uncheckedThumbColor = colors.textSecondary,
                  uncheckedTrackColor = colors.chipInactiveBg,
                ),
            )
          }

          HorizontalDivider(color = colors.subtleDivider)
          SettingsRowItem(
            icon = Icons.Rounded.Security,
            iconTint = NeonBlueEnd,
            title = strings.settingsPrivacy,
            valueLabel = null,
            testTag = "settings_privacy_row",
            onClick = { showPrivacySheet = true },
          )
          HorizontalDivider(color = colors.subtleDivider)
          SettingsRowItem(
            icon = Icons.Outlined.Info,
            iconTint = NeonBlueEnd,
            title = strings.settingsAbout,
            valueLabel = null,
            testTag = "settings_about_row",
            onClick = { showAboutSheet = true },
          )
        }
      }

      Spacer(modifier = Modifier.height(16.dp))

      val bannerShape = RoundedCornerShape(20.dp)
      Box(
        modifier =
          Modifier
            .fillMaxWidth()
            .shadow(14.dp, bannerShape, ambientColor = PurpleAccentStart, spotColor = PurpleAccentEnd)
            .clip(bannerShape)
            .background(Brush.horizontalGradient(listOf(Color(0xFF282068), Color(0xFF6B2ED8), Color(0xFF9C3CF0))))
            .border(1.dp, Color.White.copy(alpha = 0.2f), bannerShape)
            .padding(horizontal = 20.dp, vertical = 18.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.Center,
        ) {
          CrownIcon3D(size = 38.dp)
          Spacer(modifier = Modifier.width(14.dp))
          Column {
            Text(strings.appName, color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)
            Text(strings.tagline, color = Color(0xFFE9D5FF), style = MaterialTheme.typography.bodyMedium)
          }
        }
      }

      Spacer(modifier = Modifier.height(24.dp))
    }
  }

  if (showLanguageSheet) {
    ModalBottomSheet(
      onDismissRequest = { showLanguageSheet = false },
      containerColor = colors.surfaceElevated,
      contentColor = colors.textPrimary,
    ) {
      Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 10.dp)) {
        Text(strings.selectLanguageTitle, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(12.dp))
        AppLanguage.entries.forEach { lang ->
          val selected = preferences.language == lang
          Row(
            modifier =
              Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .clickable {
                  onSelectLanguage(lang)
                  showLanguageSheet = false
                }
                .padding(horizontal = 12.dp, vertical = 14.dp)
                .testTag("language_option_${lang.code}"),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(lang.nativeLabel, color = colors.textPrimary, style = MaterialTheme.typography.titleMedium, fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium, modifier = Modifier.weight(1f))
            if (selected) Icon(Icons.Rounded.Check, null, tint = NeonBlueEnd)
          }
        }
        Spacer(modifier = Modifier.height(20.dp))
      }
    }
  }

  if (showPrivacySheet) {
    ModalBottomSheet(
      onDismissRequest = { showPrivacySheet = false },
      containerColor = colors.surfaceElevated,
      contentColor = colors.textPrimary,
    ) {
      Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 10.dp)) {
        Text(strings.settingsPrivacy, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(12.dp))
        Row(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
          Column(modifier = Modifier.weight(1f)) {
            Text(strings.privacySafeLinks, color = colors.textPrimary, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            Text(strings.privacySafeLinksSub, color = colors.textSecondary, style = MaterialTheme.typography.bodyMedium)
          }
          Switch(checked = preferences.safeLinkCheckEnabled, onCheckedChange = onToggleSafeLinks)
        }
        Row(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
          Column(modifier = Modifier.weight(1f)) {
            Text(strings.privacyHideBadge, color = colors.textPrimary, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            Text(strings.privacyHideBadgeSub, color = colors.textSecondary, style = MaterialTheme.typography.bodyMedium)
          }
          Switch(checked = preferences.hideModeratorBadge, onCheckedChange = onToggleHideBadge)
        }
        Spacer(modifier = Modifier.height(10.dp))
        Button(
          onClick = {
            onClearHistory()
            showPrivacySheet = false
          },
          colors = ButtonDefaults.buttonColors(containerColor = NeonBlueStart),
          modifier = Modifier.fillMaxWidth().height(48.dp),
        ) {
          Icon(Icons.Rounded.DeleteOutline, null)
          Spacer(modifier = Modifier.width(8.dp))
          Text(strings.privacyClearSearches, fontWeight = FontWeight.Bold)
        }
        Spacer(modifier = Modifier.height(20.dp))
      }
    }
  }

  if (showAboutSheet) {
    ModalBottomSheet(
      onDismissRequest = { showAboutSheet = false },
      containerColor = colors.surfaceElevated,
      contentColor = colors.textPrimary,
    ) {
      Column(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
      ) {
        CrownIcon3D(size = 48.dp)
        Spacer(modifier = Modifier.height(10.dp))
        Text(strings.appName, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold)
        Text(strings.tagline, color = NeonBlueEnd, style = MaterialTheme.typography.labelLarge)
        Spacer(modifier = Modifier.height(10.dp))
        Text(strings.aboutDescription, color = colors.textSecondary, style = MaterialTheme.typography.bodyLarge)
        Spacer(modifier = Modifier.height(10.dp))
        Text(strings.aboutVersionLabel, color = colors.textMuted, style = MaterialTheme.typography.labelMedium)
        Spacer(modifier = Modifier.height(20.dp))
      }
    }
  }
}

@Composable
private fun SettingsRowItem(
  icon: ImageVector,
  iconTint: Color,
  title: String,
  valueLabel: String?,
  testTag: String,
  onClick: () -> Unit,
) {
  val colors = LocalGroupHubColors.current
  Row(
    modifier =
      Modifier
        .fillMaxWidth()
        .clickable(onClick = onClick)
        .padding(horizontal = 16.dp, vertical = 14.dp)
        .testTag(testTag),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Box(
      modifier = Modifier.size(38.dp).clip(RoundedCornerShape(11.dp)).background(iconTint.copy(alpha = 0.16f)),
      contentAlignment = Alignment.Center,
    ) {
      Icon(icon, null, tint = iconTint, modifier = Modifier.size(21.dp))
    }
    Spacer(modifier = Modifier.width(12.dp))
    Text(title, color = colors.textPrimary, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
    if (valueLabel != null) {
      Text(valueLabel, color = colors.textSecondary, style = MaterialTheme.typography.bodyMedium)
      Spacer(modifier = Modifier.width(6.dp))
    }
    Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, null, tint = colors.textMuted, modifier = Modifier.size(20.dp))
  }
}

@Composable
private fun ContributorStatCol(
  count: Int,
  label: String,
) {
  val colors = LocalGroupHubColors.current
  Column(horizontalAlignment = Alignment.CenterHorizontally) {
    Text(
      text = count.toString(),
      color = NeonBlueEnd,
      style = MaterialTheme.typography.titleLarge,
      fontWeight = FontWeight.ExtraBold,
    )
    Text(
      text = label,
      color = colors.textSecondary,
      style = MaterialTheme.typography.labelSmall,
    )
  }
}

@Composable
private fun AchievementBadgeChip(
  icon: ImageVector,
  label: String,
  unlocked: Boolean,
  accent: Color,
) {
  val colors = LocalGroupHubColors.current
  val effectiveTint = if (unlocked) accent else colors.textMuted
  Row(
    modifier =
      Modifier
        .clip(RoundedCornerShape(12.dp))
        .background(if (unlocked) accent.copy(alpha = 0.16f) else colors.chipInactiveBg.copy(alpha = 0.6f))
        .border(1.dp, if (unlocked) accent.copy(alpha = 0.55f) else colors.cardBorder, RoundedCornerShape(12.dp))
        .padding(horizontal = 10.dp, vertical = 7.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Icon(icon, null, tint = effectiveTint, modifier = Modifier.size(16.dp))
    Spacer(modifier = Modifier.width(6.dp))
    Text(
      text = label,
      color = if (unlocked) colors.textPrimary else colors.textMuted,
      style = MaterialTheme.typography.labelMedium,
      fontWeight = if (unlocked) FontWeight.Bold else FontWeight.Medium,
    )
  }
}
