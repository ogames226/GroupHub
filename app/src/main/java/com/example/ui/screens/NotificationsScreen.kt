package com.example.ui.screens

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.i18n.AppStrings
import com.example.model.AlertNotification
import com.example.model.NotificationMode
import com.example.model.NotificationTone
import com.example.model.UserPreferences
import com.example.ui.components.GlassCard
import com.example.ui.theme.BadgeRed
import com.example.ui.theme.LocalGroupHubColors
import com.example.ui.theme.NeonBlueEnd
import com.example.ui.theme.NeonBlueStart
import com.example.ui.theme.PurpleAccentEnd

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationsScreen(
  preferences: UserPreferences,
  alerts: List<AlertNotification>,
  strings: AppStrings,
  onToggleGroupNotifications: (Boolean) -> Unit,
  onToggleFeaturedOnly: (Boolean) -> Unit,
  onSelectMode: (NotificationMode) -> Unit,
  onSelectTone: (NotificationTone) -> Unit,
  onMarkAllRead: () -> Unit,
  onAlertClick: (AlertNotification) -> Unit,
  modifier: Modifier = Modifier,
) {
  val colors = LocalGroupHubColors.current
  var showToneSheet by remember { mutableStateOf(false) }

  Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    LazyColumn(
      modifier =
        Modifier
          .fillMaxSize()
          .widthIn(max = 600.dp)
          .statusBarsPadding()
          .padding(horizontal = 16.dp),
      contentPadding = PaddingValues(bottom = 24.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      item {
        Spacer(modifier = Modifier.height(10.dp))
        Row(
          modifier = Modifier.fillMaxWidth().height(48.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Spacer(modifier = Modifier.size(32.dp))
          Text(
            text = strings.notificationsTitle,
            color = colors.textPrimary,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
          )
          Icon(
            imageVector = Icons.Outlined.Notifications,
            contentDescription = null,
            tint = colors.textPrimary,
            modifier = Modifier.size(28.dp),
          )
        }
      }

      // Main Notification Toggles Card
      item {
        GlassCard(modifier = Modifier.fillMaxWidth()) {
          Column(modifier = Modifier.fillMaxWidth()) {
            NotificationToggleRow(
              icon = Icons.Rounded.NotificationsActive,
              iconTint = NeonBlueEnd,
              title = strings.groupNotificationsTitle,
              subtitle = strings.groupNotificationsSub,
              checked = preferences.groupNotificationsEnabled,
              testTag = "switch_group_notifications",
              onCheckedChange = onToggleGroupNotifications,
            )
            HorizontalDivider(color = colors.subtleDivider)
            // Sound row
            Row(
              modifier =
                Modifier
                  .fillMaxWidth()
                  .clickable { showToneSheet = true }
                  .padding(horizontal = 16.dp, vertical = 14.dp)
                  .testTag("notification_sound_row"),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Box(
                modifier =
                  Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(NeonBlueStart.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center,
              ) {
                Icon(
                  imageVector = Icons.Rounded.MusicNote,
                  contentDescription = null,
                  tint = NeonBlueEnd,
                  modifier = Modifier.size(22.dp),
                )
              }
              Spacer(modifier = Modifier.width(12.dp))
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = strings.notificationSoundTitle,
                  color = colors.textPrimary,
                  style = MaterialTheme.typography.titleMedium,
                  fontWeight = FontWeight.SemiBold,
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                  text = "${strings.notificationSoundSub}: ${preferences.notificationTone.localizedLabel(strings)}",
                  color = colors.textSecondary,
                  style = MaterialTheme.typography.bodyMedium,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
              }
            }
            HorizontalDivider(color = colors.subtleDivider)
            NotificationToggleRow(
              icon = Icons.Rounded.Star,
              iconTint = NeonBlueEnd,
              title = strings.featuredNotificationsTitle,
              subtitle = strings.featuredNotificationsSub,
              checked = preferences.featuredNotificationsOnly,
              testTag = "switch_featured_notifications",
              onCheckedChange = onToggleFeaturedOnly,
            )
          }
        }
      }

      // Notification Modes Segmented Selector
      item {
        Column(modifier = Modifier.fillMaxWidth()) {
          Text(
            text = strings.notificationModesTitle,
            color = colors.textPrimary,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 4.dp),
          )
          Spacer(modifier = Modifier.height(10.dp))
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            ModeSegmentPill(
              label = strings.modeAll,
              selected = preferences.notificationMode == NotificationMode.ALL,
              testTag = "mode_pill_all",
              onClick = { onSelectMode(NotificationMode.ALL) },
              modifier = Modifier.weight(1f),
            )
            ModeSegmentPill(
              label = strings.modeFeatured,
              selected = preferences.notificationMode == NotificationMode.FEATURED,
              testTag = "mode_pill_featured",
              onClick = { onSelectMode(NotificationMode.FEATURED) },
              modifier = Modifier.weight(1f),
            )
            ModeSegmentPill(
              label = strings.modeSilent,
              selected = preferences.notificationMode == NotificationMode.SILENT,
              testTag = "mode_pill_silent",
              onClick = { onSelectMode(NotificationMode.SILENT) },
              modifier = Modifier.weight(1f),
            )
          }
        }
      }

      // Recent Alerts Feed
      if (alerts.isNotEmpty()) {
        item {
          Row(
            modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = strings.recentAlertsTitle,
              color = colors.textPrimary,
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold,
            )
            if (alerts.any { it.isUnread }) {
              TextButton(
                onClick = onMarkAllRead,
                modifier = Modifier.testTag("mark_all_alerts_read"),
              ) {
                Text(
                  text = strings.markAllRead,
                  color = NeonBlueEnd,
                  style = MaterialTheme.typography.labelLarge,
                )
              }
            }
          }
        }

        items(items = alerts, key = { it.id }) { alert ->
          GlassCard(
            modifier =
              Modifier
                .fillMaxWidth()
                .clickable { onAlertClick(alert) }
                .testTag("alert_item_${alert.id}"),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth().padding(14.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Box(
                modifier =
                  Modifier
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(if (alert.isUnread) BadgeRed else Color.Transparent),
              )
              Spacer(modifier = Modifier.width(10.dp))
              Column(modifier = Modifier.weight(1f)) {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Text(
                    text = alert.title,
                    color = colors.textPrimary,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                  )
                  Text(
                    text = alert.timeLabel,
                    color = colors.textMuted,
                    style = MaterialTheme.typography.labelSmall,
                  )
                }
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                  text = alert.body,
                  color = colors.textSecondary,
                  style = MaterialTheme.typography.bodyMedium,
                  maxLines = 2,
                  overflow = TextOverflow.Ellipsis,
                )
              }
            }
          }
        }
      }
    }
  }

  if (showToneSheet) {
    ModalBottomSheet(
      onDismissRequest = { showToneSheet = false },
      containerColor = colors.surfaceElevated,
      contentColor = colors.textPrimary,
    ) {
      Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 12.dp)) {
        Text(
          text = strings.tonePickerTitle,
          style = MaterialTheme.typography.titleLarge,
          fontWeight = FontWeight.Bold,
        )
        Spacer(modifier = Modifier.height(12.dp))
        NotificationTone.entries.forEach { tone ->
          val selected = preferences.notificationTone == tone
          Row(
            modifier =
              Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .clickable {
                  onSelectTone(tone)
                  showToneSheet = false
                }
                .padding(horizontal = 12.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Icon(
              imageVector = Icons.Rounded.MusicNote,
              contentDescription = null,
              tint = if (selected) NeonBlueEnd else colors.textSecondary,
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(
              text = tone.localizedLabel(strings),
              color = colors.textPrimary,
              style = MaterialTheme.typography.titleMedium,
              modifier = Modifier.weight(1f),
            )
            if (selected) {
              Icon(
                imageVector = Icons.Rounded.Check,
                contentDescription = null,
                tint = NeonBlueEnd,
              )
            }
          }
        }
        Spacer(modifier = Modifier.height(20.dp))
      }
    }
  }
}

@Composable
private fun NotificationToggleRow(
  icon: ImageVector,
  iconTint: Color,
  title: String,
  subtitle: String,
  checked: Boolean,
  testTag: String,
  onCheckedChange: (Boolean) -> Unit,
) {
  val colors = LocalGroupHubColors.current
  Row(
    modifier =
      Modifier
        .fillMaxWidth()
        .clickable { onCheckedChange(!checked) }
        .padding(horizontal = 16.dp, vertical = 14.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Box(
      modifier =
        Modifier
          .size(40.dp)
          .clip(RoundedCornerShape(12.dp))
          .background(iconTint.copy(alpha = 0.16f)),
      contentAlignment = Alignment.Center,
    ) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint = iconTint,
        modifier = Modifier.size(22.dp),
      )
    }
    Spacer(modifier = Modifier.width(12.dp))
    Column(modifier = Modifier.weight(1f)) {
      Text(
        text = title,
        color = colors.textPrimary,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.SemiBold,
      )
      Spacer(modifier = Modifier.height(2.dp))
      Text(
        text = subtitle,
        color = colors.textSecondary,
        style = MaterialTheme.typography.bodyMedium,
      )
    }
    Spacer(modifier = Modifier.width(8.dp))
    Switch(
      checked = checked,
      onCheckedChange = onCheckedChange,
      modifier = Modifier.testTag(testTag),
      colors =
        SwitchDefaults.colors(
          checkedThumbColor = Color.White,
          checkedTrackColor = NeonBlueStart,
          uncheckedThumbColor = colors.textSecondary,
          uncheckedTrackColor = colors.chipInactiveBg,
          uncheckedBorderColor = colors.cardBorder,
        ),
    )
  }
}

@Composable
private fun ModeSegmentPill(
  label: String,
  selected: Boolean,
  testTag: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val colors = LocalGroupHubColors.current
  val shape = RoundedCornerShape(16.dp)
  val bgModifier =
    if (selected) {
      Modifier
        .shadow(10.dp, shape, ambientColor = NeonBlueStart, spotColor = PurpleAccentEnd)
        .background(Brush.horizontalGradient(listOf(NeonBlueStart, NeonBlueEnd)))
    } else {
      Modifier
        .background(colors.chipInactiveBg)
        .border(1.dp, colors.cardBorder, shape)
    }

  Box(
    modifier =
      modifier
        .height(48.dp)
        .clip(shape)
        .then(bgModifier)
        .clickable(onClick = onClick)
        .testTag(testTag),
    contentAlignment = Alignment.Center,
  ) {
    Text(
      text = label,
      color = if (selected) Color.White else colors.textPrimary,
      style = MaterialTheme.typography.titleMedium,
      fontWeight = FontWeight.Bold,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
    )
  }
}
