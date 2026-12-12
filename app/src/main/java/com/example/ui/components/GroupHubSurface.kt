package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Flag
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LinkOff
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.i18n.AppStrings
import com.example.model.ActivityPulseType
import com.example.model.GroupItem
import com.example.model.GroupPlatform
import com.example.ui.theme.BadgeRed
import com.example.ui.theme.CrownGold
import com.example.ui.theme.LocalGroupHubColors
import com.example.ui.theme.NeonBlueEnd
import com.example.ui.theme.NeonBlueStart
import com.example.ui.theme.PurpleAccentEnd
import com.example.ui.theme.PurpleAccentStart

@Composable
fun CosmicBackground(
  modifier: Modifier = Modifier,
  content: @Composable BoxScope.() -> Unit,
) {
  val colors = LocalGroupHubColors.current
  val starOffsets = remember {
    listOf(
      0.12f to 0.08f, 0.34f to 0.05f, 0.72f to 0.10f, 0.88f to 0.18f,
      0.08f to 0.25f, 0.56f to 0.22f, 0.92f to 0.38f, 0.18f to 0.48f,
      0.66f to 0.55f, 0.42f to 0.68f, 0.84f to 0.76f, 0.14f to 0.85f,
      0.55f to 0.90f, 0.76f to 0.93f, 0.29f to 0.36f,
    )
  }

  Box(
    modifier =
      modifier
        .fillMaxSize()
        .background(Brush.verticalGradient(listOf(colors.bgTop, colors.bgMid, colors.bgBottom)))
  ) {
    Canvas(modifier = Modifier.fillMaxSize()) {
      if (size.width <= 0f || size.height <= 0f) return@Canvas
      val topGlowRadius = (size.width * 0.75f).coerceAtLeast(1f)
      val bottomGlowRadius = (size.width * 0.80f).coerceAtLeast(1f)
      drawCircle(
        brush =
          Brush.radialGradient(
            colors = listOf(colors.glowBlue, Color.Transparent),
            center = Offset(size.width * 0.20f, size.height * 0.10f),
            radius = topGlowRadius,
          ),
        radius = topGlowRadius,
        center = Offset(size.width * 0.20f, size.height * 0.10f),
      )
      drawCircle(
        brush =
          Brush.radialGradient(
            colors = listOf(colors.glowPurple, Color.Transparent),
            center = Offset(size.width * 0.85f, size.height * 0.85f),
            radius = bottomGlowRadius,
          ),
        radius = bottomGlowRadius,
        center = Offset(size.width * 0.85f, size.height * 0.85f),
      )
      if (colors.isDark) {
        starOffsets.forEachIndexed { idx, (fx, fy) ->
          val r = if (idx % 3 == 0) 2.6f else 1.6f
          drawCircle(
            color = Color.White.copy(alpha = if (idx % 2 == 0) 0.35f else 0.18f),
            radius = r,
            center = Offset(size.width * fx, size.height * fy),
          )
        }
      }
    }
    content()
  }
}

@Composable
fun GlassCard(
  modifier: Modifier = Modifier,
  cornerRadius: Dp = 20.dp,
  borderColor: Color? = null,
  content: @Composable BoxScope.() -> Unit,
) {
  val colors = LocalGroupHubColors.current
  val shape = RoundedCornerShape(cornerRadius)
  Box(
    modifier =
      modifier
        .clip(shape)
        .background(colors.surfaceGlass)
        .border(1.dp, borderColor ?: colors.cardBorder, shape),
    content = content,
  )
}

@Composable
fun PressableScaleBox(
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  enabled: Boolean = true,
  content: @Composable BoxScope.() -> Unit,
) {
  val interactionSource = remember { MutableInteractionSource() }
  val pressed by interactionSource.collectIsPressedAsState()
  val scale by animateFloatAsState(
    targetValue = if (pressed) 0.96f else 1f,
    animationSpec = tween(durationMillis = 150),
    label = "press_scale",
  )
  Box(
    modifier =
      modifier
        .graphicsLayer {
          scaleX = scale
          scaleY = scale
        }
        .clickable(
          interactionSource = interactionSource,
          indication = null,
          enabled = enabled,
          onClick = onClick,
        ),
    content = content,
  )
}

@Composable
fun NeonGradientButton(
  text: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  enabled: Boolean = true,
  gradientColors: List<Color> = listOf(NeonBlueStart, NeonBlueEnd),
  leadingContent: (@Composable () -> Unit)? = null,
) {
  val interactionSource = remember { MutableInteractionSource() }
  val pressed by interactionSource.collectIsPressedAsState()
  val scale by animateFloatAsState(
    targetValue = if (pressed && enabled) 0.96f else 1f,
    animationSpec = tween(durationMillis = 150),
    label = "btn_scale",
  )
  val shape = RoundedCornerShape(18.dp)
  val alpha = if (enabled) 1f else 0.55f
  Box(
    modifier =
      modifier
        .fillMaxWidth()
        .height(54.dp)
        .graphicsLayer {
          scaleX = scale
          scaleY = scale
          this.alpha = alpha
        }
        .shadow(
          elevation = if (enabled) 14.dp else 0.dp,
          shape = shape,
          ambientColor = gradientColors.first(),
          spotColor = gradientColors.last(),
        )
        .clip(shape)
        .background(Brush.horizontalGradient(gradientColors))
        .clickable(
          interactionSource = interactionSource,
          indication = androidx.compose.material3.ripple(color = Color.White),
          enabled = enabled,
          onClick = onClick,
        ),
    contentAlignment = Alignment.Center,
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.Center,
      modifier = Modifier.padding(horizontal = 20.dp),
    ) {
      if (leadingContent != null) {
        leadingContent()
        Spacer(modifier = Modifier.width(10.dp))
      }
      Text(
        text = text,
        color = Color.White,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}

@Composable
fun OfflineBanner(
  text: String,
  modifier: Modifier = Modifier,
) {
  val shape = RoundedCornerShape(14.dp)
  Row(
    modifier =
      modifier
        .fillMaxWidth()
        .clip(shape)
        .background(Color(0x33F59E0B))
        .border(1.dp, Color(0x88F59E0B), shape)
        .padding(horizontal = 12.dp, vertical = 8.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Icon(
      imageVector = Icons.Rounded.CloudOff,
      contentDescription = null,
      tint = CrownGold,
      modifier = Modifier.size(18.dp),
    )
    Spacer(modifier = Modifier.width(8.dp))
    Text(
      text = text,
      color = CrownGold,
      style = MaterialTheme.typography.labelMedium,
      fontWeight = FontWeight.SemiBold,
    )
  }
}

@Composable
fun LoadingSkeletonList(
  count: Int = 5,
  modifier: Modifier = Modifier,
) {
  val colors = LocalGroupHubColors.current
  Column(
    modifier = modifier.fillMaxWidth(),
    verticalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    repeat(count) {
      GlassCard(modifier = Modifier.fillMaxWidth()) {
        Row(
          modifier = Modifier.fillMaxWidth().padding(12.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Box(
            modifier =
              Modifier
                .size(56.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(colors.chipInactiveBg),
          )
          Spacer(modifier = Modifier.width(12.dp))
          Column(modifier = Modifier.weight(1f)) {
            Box(
              modifier =
                Modifier
                  .fillMaxWidth(0.55f)
                  .height(14.dp)
                  .clip(RoundedCornerShape(6.dp))
                  .background(colors.chipInactiveBg),
            )
            Spacer(modifier = Modifier.height(8.dp))
            Box(
              modifier =
                Modifier
                  .fillMaxWidth(0.85f)
                  .height(11.dp)
                  .clip(RoundedCornerShape(6.dp))
                  .background(colors.chipInactiveBg.copy(alpha = 0.7f)),
            )
            Spacer(modifier = Modifier.height(6.dp))
            Box(
              modifier =
                Modifier
                  .fillMaxWidth(0.30f)
                  .height(10.dp)
                  .clip(RoundedCornerShape(6.dp))
                  .background(colors.chipInactiveBg.copy(alpha = 0.5f)),
            )
          }
        }
      }
    }
  }
}

@Composable
fun ErrorStateCard(
  title: String,
  message: String,
  retryLabel: String,
  onRetry: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val colors = LocalGroupHubColors.current
  GlassCard(modifier = modifier.fillMaxWidth()) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(24.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Icon(
        imageVector = Icons.Rounded.ErrorOutline,
        contentDescription = null,
        tint = BadgeRed,
        modifier = Modifier.size(44.dp),
      )
      Spacer(modifier = Modifier.height(10.dp))
      Text(
        text = title,
        color = colors.textPrimary,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        textAlign = TextAlign.Center,
      )
      Spacer(modifier = Modifier.height(6.dp))
      Text(
        text = message,
        color = colors.textSecondary,
        style = MaterialTheme.typography.bodyMedium,
        textAlign = TextAlign.Center,
      )
      Spacer(modifier = Modifier.height(14.dp))
      Button(
        onClick = onRetry,
        colors = ButtonDefaults.buttonColors(containerColor = NeonBlueStart),
        modifier = Modifier.height(48.dp),
      ) {
        Text(text = retryLabel, fontWeight = FontWeight.Bold, color = Color.White)
      }
    }
  }
}

enum class BottomNavTab {
  GROUPS,
  NOTIFICATIONS,
  FAVORITES,
  SETTINGS,
}

@Composable
fun GroupHubBottomBar(
  selectedTab: BottomNavTab?,
  unreadAlertCount: Int,
  strings: AppStrings,
  onSelectTab: (BottomNavTab) -> Unit,
  onPublishClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val colors = LocalGroupHubColors.current
  Box(
    modifier =
      modifier
        .fillMaxWidth()
        .background(colors.navDock)
        .border(
          width = 1.dp,
          color = colors.cardBorder,
          shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        )
        .windowInsetsPadding(WindowInsets.navigationBars)
        .padding(top = 8.dp, bottom = 8.dp, start = 8.dp, end = 8.dp),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceAround,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      BottomBarItem(
        label = strings.tabGroups,
        icon = if (selectedTab == BottomNavTab.GROUPS) Icons.Rounded.Home else Icons.Outlined.Home,
        selected = selectedTab == BottomNavTab.GROUPS,
        badgeCount = 0,
        testTag = "nav_tab_groups",
        onClick = { onSelectTab(BottomNavTab.GROUPS) },
      )
      BottomBarItem(
        label = strings.tabNotifications,
        icon =
          if (selectedTab == BottomNavTab.NOTIFICATIONS) {
            Icons.Rounded.Notifications
          } else {
            Icons.Outlined.Notifications
          },
        selected = selectedTab == BottomNavTab.NOTIFICATIONS,
        badgeCount = unreadAlertCount,
        testTag = "nav_tab_notifications",
        onClick = { onSelectTab(BottomNavTab.NOTIFICATIONS) },
      )

      PressableScaleBox(
        onClick = onPublishClick,
        modifier =
          Modifier
            .offset(y = (-8).dp)
            .size(58.dp)
            .testTag("nav_publish_fab")
            .shadow(
              elevation = 16.dp,
              shape = CircleShape,
              ambientColor = NeonBlueStart,
              spotColor = NeonBlueEnd,
            )
            .clip(CircleShape)
            .background(Brush.linearGradient(listOf(NeonBlueStart, NeonBlueEnd)))
            .border(2.dp, Color.White.copy(alpha = 0.35f), CircleShape),
      ) {
        Icon(
          imageVector = Icons.Rounded.Add,
          contentDescription = strings.publishActionLabel,
          tint = Color.White,
          modifier = Modifier.align(Alignment.Center).size(30.dp),
        )
      }

      BottomBarItem(
        label = strings.tabFavorites,
        icon =
          if (selectedTab == BottomNavTab.FAVORITES) {
            Icons.Rounded.Star
          } else {
            Icons.Outlined.StarOutline
          },
        selected = selectedTab == BottomNavTab.FAVORITES,
        badgeCount = 0,
        testTag = "nav_tab_favorites",
        onClick = { onSelectTab(BottomNavTab.FAVORITES) },
      )
      BottomBarItem(
        label = strings.tabSettings,
        icon =
          if (selectedTab == BottomNavTab.SETTINGS) {
            Icons.Rounded.Settings
          } else {
            Icons.Outlined.Settings
          },
        selected = selectedTab == BottomNavTab.SETTINGS,
        badgeCount = 0,
        testTag = "nav_tab_settings",
        onClick = { onSelectTab(BottomNavTab.SETTINGS) },
      )
    }
  }
}

@Composable
private fun BottomBarItem(
  label: String,
  icon: ImageVector,
  selected: Boolean,
  badgeCount: Int,
  testTag: String,
  onClick: () -> Unit,
) {
  val colors = LocalGroupHubColors.current
  val tint = if (selected) NeonBlueEnd else colors.textSecondary
  Column(
    modifier =
      Modifier
        .minimumInteractiveComponentSize()
        .clip(RoundedCornerShape(14.dp))
        .clickable(onClick = onClick)
        .padding(horizontal = 8.dp, vertical = 4.dp)
        .testTag(testTag),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    Box {
      Icon(
        imageVector = icon,
        contentDescription = label,
        tint = tint,
        modifier = Modifier.size(24.dp),
      )
      if (badgeCount > 0) {
        Box(
          modifier =
            Modifier
              .align(Alignment.TopEnd)
              .offset(x = 5.dp, y = (-3).dp)
              .size(16.dp)
              .clip(CircleShape)
              .background(BadgeRed),
          contentAlignment = Alignment.Center,
        ) {
          Text(
            text = if (badgeCount > 9) "9+" else "$badgeCount",
            color = Color.White,
            fontSize = 9.sp,
            fontWeight = FontWeight.Bold,
          )
        }
      }
    }
    Spacer(modifier = Modifier.height(2.dp))
    Text(
      text = label,
      color = tint,
      style = MaterialTheme.typography.labelSmall,
      fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
    )
  }
}

@Composable
fun GroupRowCard(
  group: GroupItem,
  categoryIconKey: String,
  formattedMemberCount: String,
  strings: AppStrings,
  onClick: () -> Unit,
  onToggleFavorite: () -> Unit,
  onReportBrokenLink: (() -> Unit)? = null,
  onReportPost: (() -> Unit)? = null,
  isSavedForLater: Boolean = false,
  onToggleRemindLater: (() -> Unit)? = null,
  onShareCard: (() -> Unit)? = null,
  modifier: Modifier = Modifier,
) {
  val colors = LocalGroupHubColors.current
  val haptics = LocalHapticFeedback.current
  val shape = RoundedCornerShape(18.dp)
  val coverSource = group.effectiveCoverUrl
  val iconKey = group.customIconKey.ifBlank { categoryIconKey }
  val hasMenu = onReportPost != null || onToggleRemindLater != null || onShareCard != null
  var menuExpanded by remember { mutableStateOf(false) }

  Column(
    modifier =
      modifier
        .fillMaxWidth()
        .clip(shape)
        .background(colors.surfaceGlass)
        .border(1.dp, colors.cardBorder, shape)
        .clickable(onClick = onClick)
        .testTag("group_row_${group.id}"),
  ) {
    if (!coverSource.isNullOrBlank()) {
      Box(modifier = Modifier.fillMaxWidth()) {
        GroupCoverImage(
          coverSource = coverSource,
          iconKey = iconKey,
          contentDescription = group.name,
          modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp)),
        )
        Box(
          modifier =
            Modifier
              .align(Alignment.TopStart)
              .padding(8.dp),
        ) {
          PostTypeBadgePill(type = group.type, strings = strings)
        }
        Box(
          modifier =
            Modifier
              .align(Alignment.TopEnd)
              .padding(8.dp),
        ) {
          if (group.platform == GroupPlatform.WHATSAPP) {
            WhatsAppBadgeIcon(size = 28.dp)
          } else {
            TelegramBadgeIcon(size = 28.dp)
          }
        }
      }
    }

    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 12.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      GroupAvatarArt(
        iconKey = iconKey,
        imageUrl = coverSource,
        size = 56.dp,
      )

      Spacer(modifier = Modifier.width(12.dp))

      Column(modifier = Modifier.weight(1f)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Text(
            text = group.name,
            color = colors.textPrimary,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f, fill = false),
          )
          if (group.isVerified) {
            Spacer(modifier = Modifier.width(6.dp))
            VerifiedBadgeIcon(size = 16.dp)
          }
        }
        Spacer(modifier = Modifier.height(2.dp))
        Text(
          text = group.shortDescription,
          color = colors.textSecondary,
          style = MaterialTheme.typography.bodyMedium,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Spacer(modifier = Modifier.height(4.dp))
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          if (coverSource.isNullOrBlank()) {
            PostTypeBadgePill(type = group.type, strings = strings)
          }
          Text(
            text = formattedMemberCount,
            color = colors.textMuted,
            style = MaterialTheme.typography.labelMedium,
            maxLines = 1,
          )
          if (group.ratingCount > 0) {
            Text(
              text = "★ ${String.format(java.util.Locale.US, "%.1f", group.ratingAverage)}",
              color = CrownGold,
              style = MaterialTheme.typography.labelSmall,
              fontWeight = FontWeight.Bold,
              maxLines = 1,
            )
          }
          val pulseLabel =
            when (group.activityPulse) {
              ActivityPulseType.TRENDING_TODAY -> strings.pulseTrendingToday
              ActivityPulseType.HIGH_ENGAGEMENT -> strings.pulseHighEngagement
              ActivityPulseType.LINK_CHECKED -> strings.pulseLinkChecked
              null -> null
            }
          if (pulseLabel != null) {
            Box(
              modifier =
                Modifier
                  .clip(RoundedCornerShape(8.dp))
                  .background(NeonBlueStart.copy(alpha = 0.16f))
                  .padding(horizontal = 6.dp, vertical = 2.dp),
            ) {
              Text(
                text = pulseLabel,
                color = NeonBlueEnd,
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
              )
            }
          }
        }
      }

      Spacer(modifier = Modifier.width(4.dp))

      Row(verticalAlignment = Alignment.CenterVertically) {
        if (onReportBrokenLink != null && !hasMenu) {
          IconButton(
            onClick = {
              haptics.performHapticFeedback(HapticFeedbackType.LongPress)
              onReportBrokenLink()
            },
            modifier = Modifier.size(48.dp).testTag("broken_link_${group.id}"),
          ) {
            Icon(
              imageVector = Icons.Rounded.LinkOff,
              contentDescription = strings.brokenLinkQuickTooltip,
              tint = colors.textMuted,
              modifier = Modifier.size(18.dp),
            )
          }
        }
        IconButton(
          onClick = {
            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            onToggleFavorite()
          },
          modifier = Modifier.size(48.dp).testTag("fav_toggle_${group.id}"),
        ) {
          Icon(
            imageVector = if (group.isFavorite) Icons.Rounded.Star else Icons.Outlined.StarOutline,
            contentDescription = strings.favoriteToggleDesc,
            tint = if (group.isFavorite) CrownGold else colors.textMuted,
            modifier = Modifier.size(22.dp),
          )
        }
        if (hasMenu) {
          Box {
            IconButton(
              onClick = { menuExpanded = true },
              modifier = Modifier.size(48.dp).testTag("card_menu_${group.id}"),
            ) {
              Icon(
                imageVector = Icons.Rounded.MoreVert,
                contentDescription = strings.moreContentDesc,
                tint = colors.textSecondary,
                modifier = Modifier.size(20.dp),
              )
            }
            GroupCardOverflowMenu(
              expanded = menuExpanded,
              onDismiss = { menuExpanded = false },
              isSavedForLater = isSavedForLater,
              strings = strings,
              onToggleRemindLater = onToggleRemindLater,
              onShareCard = onShareCard,
              onReportPost = onReportPost,
            )
          }
        } else if (coverSource.isNullOrBlank()) {
          Box {
            if (group.platform == GroupPlatform.WHATSAPP) {
              WhatsAppBadgeIcon(size = 30.dp)
            } else {
              TelegramBadgeIcon(size = 30.dp)
            }
            if (group.isNew) {
              Box(
                modifier =
                  Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = 2.dp, y = (-2).dp)
                    .size(9.dp)
                    .clip(CircleShape)
                    .background(BadgeRed)
                    .border(1.dp, colors.surfaceGlass, CircleShape),
              )
            }
          }
        }
      }
    }
  }
}

@Composable
fun GroupGridCard(
  group: GroupItem,
  categoryIconKey: String,
  formattedMemberCount: String,
  strings: AppStrings,
  onClick: () -> Unit,
  onToggleFavorite: () -> Unit,
  onReportBrokenLink: (() -> Unit)? = null,
  onReportPost: (() -> Unit)? = null,
  isSavedForLater: Boolean = false,
  onToggleRemindLater: (() -> Unit)? = null,
  onShareCard: (() -> Unit)? = null,
  modifier: Modifier = Modifier,
) {
  val colors = LocalGroupHubColors.current
  val haptics = LocalHapticFeedback.current
  val shape = RoundedCornerShape(18.dp)
  val iconKey = group.customIconKey.ifBlank { categoryIconKey }
  val coverSource = group.effectiveCoverUrl
  val hasMenu = onReportPost != null || onToggleRemindLater != null || onShareCard != null
  var menuExpanded by remember { mutableStateOf(false) }

  Column(
    modifier =
      modifier
        .fillMaxWidth()
        .clip(shape)
        .background(colors.surfaceGlass)
        .border(1.dp, colors.cardBorder, shape)
        .clickable(onClick = onClick)
        .testTag("group_grid_${group.id}"),
  ) {
    Box(modifier = Modifier.fillMaxWidth()) {
      GroupCoverImage(
        coverSource = coverSource,
        iconKey = iconKey,
        contentDescription = group.name,
        fallbackIconSize = 40.dp,
        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp)),
      )
      Row(
        modifier = Modifier.align(Alignment.TopStart).padding(6.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        if (group.platform == GroupPlatform.WHATSAPP) {
          WhatsAppBadgeIcon(size = 24.dp)
        } else {
          TelegramBadgeIcon(size = 24.dp)
        }
        PostTypeBadgePill(type = group.type, strings = strings)
      }
      IconButton(
        onClick = {
          haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
          onToggleFavorite()
        },
        modifier = Modifier.align(Alignment.TopEnd).size(48.dp).testTag("grid_fav_${group.id}"),
      ) {
        Icon(
          imageVector = if (group.isFavorite) Icons.Rounded.Star else Icons.Outlined.StarOutline,
          contentDescription = strings.favoriteToggleDesc,
          tint = if (group.isFavorite) CrownGold else Color.White,
          modifier = Modifier.size(20.dp),
        )
      }
    }

    Column(modifier = Modifier.fillMaxWidth().padding(10.dp)) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
          text = group.name,
          color = colors.textPrimary,
          style = MaterialTheme.typography.titleSmall,
          fontWeight = FontWeight.Bold,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
          modifier = Modifier.weight(1f, fill = false),
        )
        if (group.isVerified) {
          Spacer(modifier = Modifier.width(4.dp))
          VerifiedBadgeIcon(size = 14.dp)
        }
      }
      Spacer(modifier = Modifier.height(2.dp))
      Text(
        text = group.shortDescription,
        color = colors.textSecondary,
        style = MaterialTheme.typography.bodySmall,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
        minLines = 2,
      )
      Spacer(modifier = Modifier.height(6.dp))
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = formattedMemberCount,
          color = colors.textMuted,
          style = MaterialTheme.typography.labelSmall,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
          modifier = Modifier.weight(1f),
        )
        if (group.ratingCount > 0) {
          Text(
            text = "★ ${String.format(java.util.Locale.US, "%.1f", group.ratingAverage)}",
            color = CrownGold,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
          )
        }
        if (hasMenu) {
          Box {
            IconButton(
              onClick = { menuExpanded = true },
              modifier = Modifier.size(34.dp),
            ) {
              Icon(
                imageVector = Icons.Rounded.MoreVert,
                contentDescription = strings.moreContentDesc,
                tint = colors.textMuted,
                modifier = Modifier.size(16.dp),
              )
            }
            GroupCardOverflowMenu(
              expanded = menuExpanded,
              onDismiss = { menuExpanded = false },
              isSavedForLater = isSavedForLater,
              strings = strings,
              onToggleRemindLater = onToggleRemindLater,
              onShareCard = onShareCard,
              onReportPost = onReportPost,
            )
          }
        } else if (onReportBrokenLink != null) {
          IconButton(
            onClick = {
              haptics.performHapticFeedback(HapticFeedbackType.LongPress)
              onReportBrokenLink()
            },
            modifier = Modifier.size(32.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.LinkOff,
              contentDescription = strings.brokenLinkQuickTooltip,
              tint = colors.textMuted,
              modifier = Modifier.size(15.dp),
            )
          }
        }
      }
    }
  }
}

@Composable
fun PostTypeBadgePill(
  type: com.example.model.PostType,
  strings: AppStrings,
  modifier: Modifier = Modifier,
) {
  val isChannel = type == com.example.model.PostType.CHANNEL
  val bg = if (isChannel) PurpleAccentStart.copy(alpha = 0.88f) else NeonBlueStart.copy(alpha = 0.85f)
  Box(
    modifier =
      modifier
        .clip(RoundedCornerShape(8.dp))
        .background(bg)
        .padding(horizontal = 6.dp, vertical = 2.dp),
  ) {
    Text(
      text = type.localizedLabel(strings),
      color = Color.White,
      fontSize = 10.sp,
      fontWeight = FontWeight.Bold,
      maxLines = 1,
    )
  }
}

@Composable
private fun GroupCardOverflowMenu(
  expanded: Boolean,
  onDismiss: () -> Unit,
  isSavedForLater: Boolean,
  strings: AppStrings,
  onToggleRemindLater: (() -> Unit)?,
  onShareCard: (() -> Unit)?,
  onReportPost: (() -> Unit)?,
) {
  androidx.compose.material3.DropdownMenu(
    expanded = expanded,
    onDismissRequest = onDismiss,
  ) {
    if (onToggleRemindLater != null) {
      androidx.compose.material3.DropdownMenuItem(
        text = { Text(if (isSavedForLater) strings.remindLaterSavedLabel else strings.remindLaterButton) },
        leadingIcon = {
          Icon(
            imageVector = if (isSavedForLater) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
            contentDescription = null,
            tint = if (isSavedForLater) CrownGold else NeonBlueEnd,
          )
        },
        onClick = {
          onDismiss()
          onToggleRemindLater()
        },
      )
    }
    if (onShareCard != null) {
      androidx.compose.material3.DropdownMenuItem(
        text = { Text(strings.shareCardButton) },
        leadingIcon = { Icon(Icons.Rounded.Share, null, tint = PurpleAccentEnd) },
        onClick = {
          onDismiss()
          onShareCard()
        },
      )
    }
    if (onReportPost != null) {
      androidx.compose.material3.DropdownMenuItem(
        text = { Text(strings.reportButtonLabel, color = BadgeRed) },
        leadingIcon = { Icon(Icons.Outlined.Flag, null, tint = BadgeRed) },
        onClick = {
          onDismiss()
          onReportPost()
        },
      )
    }
  }
}

