package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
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
import com.example.model.UserPreferences
import com.example.ui.components.CrownIcon3D
import com.example.ui.components.GlassCard
import com.example.ui.theme.LocalGroupHubColors
import com.example.ui.theme.NeonBlueEnd
import com.example.ui.theme.NeonBlueStart
import com.example.ui.theme.PurpleAccentEnd
import com.example.ui.theme.PurpleAccentStart

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
  preferences: UserPreferences,
  strings: AppStrings,
  onSelectLanguage: (AppLanguage) -> Unit,
  onToggleDarkMode: (Boolean) -> Unit,
  onToggleSafeLinks: (Boolean) -> Unit,
  onToggleHideBadge: (Boolean) -> Unit,
  onClearSearchHistory: () -> Unit,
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

      // Top Title Bar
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
        Icon(
          imageVector = Icons.Outlined.Settings,
          contentDescription = null,
          tint = colors.textPrimary,
          modifier = Modifier.size(28.dp),
        )
      }

      Spacer(modifier = Modifier.height(14.dp))

      // Profile Card: Houssam Prime + HP Neon Avatar Ring + Crown
      GlassCard(modifier = Modifier.fillMaxWidth()) {
        Row(
          modifier = Modifier.fillMaxWidth().padding(16.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Box(contentAlignment = Alignment.TopCenter) {
            Box(
              modifier =
                Modifier
                  .padding(top = 8.dp)
                  .size(64.dp)
                  .shadow(12.dp, CircleShape, ambientColor = NeonBlueStart, spotColor = PurpleAccentEnd)
                  .clip(CircleShape)
                  .background(
                    Brush.linearGradient(listOf(Color(0xFF0E1B42), Color(0xFF281959)))
                  )
                  .border(
                    width = 2.5.dp,
                    brush = Brush.linearGradient(listOf(NeonBlueEnd, PurpleAccentEnd)),
                    shape = CircleShape,
                  ),
              contentAlignment = Alignment.Center,
            ) {
              Text(
                text = "HP",
                color = Color.White,
                fontSize = 22.sp,
                fontWeight = FontWeight.ExtraBold,
              )
            }
            if (!preferences.hideModeratorBadge) {
              CrownIcon3D(
                size = 24.dp,
                modifier = Modifier.offset(y = (-4).dp),
              )
            }
          }

          Spacer(modifier = Modifier.width(14.dp))

          Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Text(
                text = strings.profileName,
                color = colors.textPrimary,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
              )
              if (!preferences.hideModeratorBadge) {
                Spacer(modifier = Modifier.width(6.dp))
                CrownIcon3D(size = 20.dp)
              }
            }
            Spacer(modifier = Modifier.height(3.dp))
            Text(
              text = strings.profileRole,
              color = colors.textSecondary,
              style = MaterialTheme.typography.bodyMedium,
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(14.dp))

      // Settings Menu Rows Card
      GlassCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.fillMaxWidth()) {
          SettingsRowItem(
            icon = Icons.Outlined.Language,
            iconTint = PurpleAccentEnd,
            title = strings.settingsLanguage,
            valueLabel = preferences.language.nativeLabel,
            testTag = "settings_language_row",
            onClick = { showLanguageSheet = true },
          )
          HorizontalDivider(color = colors.subtleDivider)

          // Appearance / Dark Mode Row with live toggle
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
              modifier =
                Modifier
                  .size(38.dp)
                  .clip(RoundedCornerShape(11.dp))
                  .background(PurpleAccentStart.copy(alpha = 0.18f)),
              contentAlignment = Alignment.Center,
            ) {
              Icon(
                imageVector = Icons.Rounded.DarkMode,
                contentDescription = null,
                tint = PurpleAccentEnd,
                modifier = Modifier.size(21.dp),
              )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = strings.settingsAppearance,
                color = colors.textPrimary,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
              )
              Text(
                text = if (preferences.darkMode) strings.darkModeLabel else strings.lightModeLabel,
                color = colors.textSecondary,
                style = MaterialTheme.typography.bodyMedium,
              )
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

      // Purple Gradient GroupHub Footer Banner
      val bannerShape = RoundedCornerShape(20.dp)
      Box(
        modifier =
          Modifier
            .fillMaxWidth()
            .shadow(14.dp, bannerShape, ambientColor = PurpleAccentStart, spotColor = PurpleAccentEnd)
            .clip(bannerShape)
            .background(
              Brush.horizontalGradient(
                listOf(Color(0xFF282068), Color(0xFF6B2ED8), Color(0xFF9C3CF0))
              )
            )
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
            Text(
              text = strings.appName,
              color = Color.White,
              fontSize = 22.sp,
              fontWeight = FontWeight.ExtraBold,
            )
            Text(
              text = strings.tagline,
              color = Color(0xFFE9D5FF),
              style = MaterialTheme.typography.bodyMedium,
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(24.dp))
    }
  }

  // Language Picker Bottom Sheet
  if (showLanguageSheet) {
    ModalBottomSheet(
      onDismissRequest = { showLanguageSheet = false },
      containerColor = colors.surfaceElevated,
      contentColor = colors.textPrimary,
    ) {
      Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 10.dp)) {
        Text(
          text = strings.selectLanguageTitle,
          style = MaterialTheme.typography.titleLarge,
          fontWeight = FontWeight.Bold,
        )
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
            Text(
              text = lang.nativeLabel,
              color = colors.textPrimary,
              style = MaterialTheme.typography.titleMedium,
              fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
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

  // Privacy & Security Bottom Sheet
  if (showPrivacySheet) {
    ModalBottomSheet(
      onDismissRequest = { showPrivacySheet = false },
      containerColor = colors.surfaceElevated,
      contentColor = colors.textPrimary,
    ) {
      Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 10.dp)) {
        Text(
          text = strings.settingsPrivacy,
          style = MaterialTheme.typography.titleLarge,
          fontWeight = FontWeight.Bold,
        )
        Spacer(modifier = Modifier.height(12.dp))
        Row(
          modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = strings.privacySafeLinks,
              color = colors.textPrimary,
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.SemiBold,
            )
            Text(
              text = strings.privacySafeLinksSub,
              color = colors.textSecondary,
              style = MaterialTheme.typography.bodyMedium,
            )
          }
          Switch(
            checked = preferences.safeLinkCheckEnabled,
            onCheckedChange = onToggleSafeLinks,
          )
        }
        Row(
          modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = strings.privacyHideBadge,
              color = colors.textPrimary,
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.SemiBold,
            )
            Text(
              text = strings.privacyHideBadgeSub,
              color = colors.textSecondary,
              style = MaterialTheme.typography.bodyMedium,
            )
          }
          Switch(
            checked = preferences.hideModeratorBadge,
            onCheckedChange = onToggleHideBadge,
          )
        }
        Spacer(modifier = Modifier.height(10.dp))
        Button(
          onClick = {
            onClearSearchHistory()
            showPrivacySheet = false
          },
          colors = ButtonDefaults.buttonColors(containerColor = NeonBlueStart),
          modifier = Modifier.fillMaxWidth().height(48.dp),
        ) {
          Icon(imageVector = Icons.Rounded.DeleteOutline, contentDescription = null)
          Spacer(modifier = Modifier.width(8.dp))
          Text(text = strings.privacyClearSearches, fontWeight = FontWeight.Bold)
        }
        Spacer(modifier = Modifier.height(20.dp))
      }
    }
  }

  // About Bottom Sheet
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
        Text(
          text = strings.appName,
          style = MaterialTheme.typography.titleLarge,
          fontWeight = FontWeight.ExtraBold,
        )
        Text(
          text = strings.tagline,
          color = NeonBlueEnd,
          style = MaterialTheme.typography.labelLarge,
        )
        Spacer(modifier = Modifier.height(10.dp))
        Text(
          text = strings.aboutDescription,
          color = colors.textSecondary,
          style = MaterialTheme.typography.bodyLarge,
        )
        Spacer(modifier = Modifier.height(10.dp))
        Text(
          text = strings.aboutVersionLabel,
          color = colors.textMuted,
          style = MaterialTheme.typography.labelMedium,
        )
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
      modifier =
        Modifier
          .size(38.dp)
          .clip(RoundedCornerShape(11.dp))
          .background(iconTint.copy(alpha = 0.16f)),
      contentAlignment = Alignment.Center,
    ) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint = iconTint,
        modifier = Modifier.size(21.dp),
      )
    }
    Spacer(modifier = Modifier.width(12.dp))
    Text(
      text = title,
      color = colors.textPrimary,
      style = MaterialTheme.typography.titleMedium,
      fontWeight = FontWeight.SemiBold,
      modifier = Modifier.weight(1f),
    )
    if (valueLabel != null) {
      Text(
        text = valueLabel,
        color = colors.textSecondary,
        style = MaterialTheme.typography.bodyMedium,
      )
      Spacer(modifier = Modifier.width(6.dp))
    }
    Icon(
      imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
      contentDescription = null,
      tint = colors.textMuted,
      modifier = Modifier.size(20.dp),
    )
  }
}
