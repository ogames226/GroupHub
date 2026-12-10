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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.i18n.AppLanguage
import com.example.i18n.AppStrings
import com.example.model.GroupCategory
import com.example.model.GroupItem
import com.example.model.PlatformFilter
import com.example.model.formatMemberCount
import com.example.ui.components.GlassCard
import com.example.ui.components.GroupRowCard
import com.example.ui.components.PressableScaleBox
import com.example.ui.components.RocketIllustration3D
import com.example.ui.components.TelegramBadgeIcon
import com.example.ui.components.WhatsAppBadgeIcon
import com.example.ui.theme.BadgeRed
import com.example.ui.theme.LocalGroupHubColors
import com.example.ui.theme.NeonBlueEnd
import com.example.ui.theme.NeonBlueStart
import com.example.ui.theme.PurpleAccentEnd
import com.example.ui.theme.PurpleAccentStart

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
  groups: List<GroupItem>,
  searchQuery: String,
  platformFilter: PlatformFilter,
  selectedCategory: GroupCategory?,
  unreadAlertCount: Int,
  isRefreshing: Boolean,
  language: AppLanguage,
  strings: AppStrings,
  onSearchQueryChanged: (String) -> Unit,
  onPlatformFilterSelected: (PlatformFilter) -> Unit,
  onClearCategoryFilter: () -> Unit,
  onRefresh: () -> Unit,
  onOpenCategories: () -> Unit,
  onOpenNotifications: () -> Unit,
  onGroupClick: (GroupItem) -> Unit,
  onToggleFavorite: (GroupItem) -> Unit,
  modifier: Modifier = Modifier,
) {
  val colors = LocalGroupHubColors.current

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

      // Top Header: GroupHub Brand Logo + Notification Bell with Red Badge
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
                .border(
                  1.dp,
                  Brush.linearGradient(listOf(NeonBlueEnd, PurpleAccentEnd)),
                  RoundedCornerShape(13.dp),
                ),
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

      Spacer(modifier = Modifier.height(14.dp))

      // Promo Banner with 3D Rocket & Arrow to Categories
      PressableScaleBox(
        onClick = onOpenCategories,
        modifier =
          Modifier
            .fillMaxWidth()
            .testTag("home_promo_banner")
            .shadow(16.dp, RoundedCornerShape(22.dp), ambientColor = NeonBlueStart, spotColor = PurpleAccentStart)
            .clip(RoundedCornerShape(22.dp))
            .background(
              Brush.linearGradient(
                listOf(
                  Color(0xFF1A296B),
                  Color(0xFF28226E),
                  Color(0xFF1A58C7),
                )
              )
            )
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
          RocketIllustration3D(size = 82.dp)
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
            Icon(
              imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
              contentDescription = strings.categoriesTitle,
              tint = Color.White,
              modifier = Modifier.size(20.dp),
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(14.dp))

      // Rounded Search Field
      Box(
        modifier =
          Modifier
            .fillMaxWidth()
            .height(50.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(colors.inputBg)
            .border(1.dp, colors.cardBorder, RoundedCornerShape(16.dp))
            .padding(horizontal = 14.dp),
        contentAlignment = Alignment.CenterStart,
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Icon(
            imageVector = Icons.Rounded.Search,
            contentDescription = null,
            tint = colors.textSecondary,
            modifier = Modifier.size(20.dp),
          )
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
              Icon(
                imageVector = Icons.Rounded.Close,
                contentDescription = strings.clearCategoryFilter,
                tint = colors.textSecondary,
                modifier = Modifier.size(18.dp),
              )
            }
          }
        }
      }

      Spacer(modifier = Modifier.height(12.dp))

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

      if (selectedCategory != null) {
        Spacer(modifier = Modifier.height(10.dp))
        Row(
          verticalAlignment = Alignment.CenterVertically,
          modifier = Modifier.fillMaxWidth(),
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier =
              Modifier
                .clip(RoundedCornerShape(12.dp))
                .background(Brush.horizontalGradient(listOf(PurpleAccentStart.copy(alpha = 0.25f), NeonBlueStart.copy(alpha = 0.25f))))
                .border(1.dp, NeonBlueEnd.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                .clickable(onClick = onClearCategoryFilter)
                .padding(horizontal = 12.dp, vertical = 6.dp)
                .testTag("active_category_chip"),
          ) {
            Text(
              text = selectedCategory.localizedLabel(strings),
              color = colors.textPrimary,
              style = MaterialTheme.typography.labelMedium,
              fontWeight = FontWeight.SemiBold,
            )
            Spacer(modifier = Modifier.width(6.dp))
            Icon(
              imageVector = Icons.Rounded.Close,
              contentDescription = strings.clearCategoryFilter,
              tint = NeonBlueEnd,
              modifier = Modifier.size(16.dp),
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(12.dp))

      // Pull-to-Refresh + Virtualized Group List
      PullToRefreshBox(
        isRefreshing = isRefreshing,
        onRefresh = onRefresh,
        modifier = Modifier.weight(1f).fillMaxWidth(),
      ) {
        if (groups.isEmpty()) {
          Box(
            modifier = Modifier.fillMaxSize().padding(top = 36.dp),
            contentAlignment = Alignment.TopCenter,
          ) {
            GlassCard(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
              Column(
                modifier = Modifier.fillMaxWidth().padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
              ) {
                Icon(
                  imageVector = Icons.Rounded.Search,
                  contentDescription = null,
                  tint = NeonBlueEnd,
                  modifier = Modifier.size(44.dp),
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                  text = strings.emptyGroupsTitle,
                  color = colors.textPrimary,
                  style = MaterialTheme.typography.titleMedium,
                  fontWeight = FontWeight.Bold,
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                  text = strings.emptyGroupsHint,
                  color = colors.textSecondary,
                  style = MaterialTheme.typography.bodyMedium,
                )
              }
            }
          }
        } else {
          LazyColumn(
            modifier = Modifier.fillMaxSize().testTag("home_groups_list"),
            contentPadding = PaddingValues(bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            items(items = groups, key = { it.id }) { group ->
              GroupRowCard(
                group = group,
                formattedMemberCount = formatMemberCount(group.memberCount, language, strings.memberUnit),
                strings = strings,
                onClick = { onGroupClick(group) },
                onToggleFavorite = { onToggleFavorite(group) },
              )
            }
          }
        }
      }
    }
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
