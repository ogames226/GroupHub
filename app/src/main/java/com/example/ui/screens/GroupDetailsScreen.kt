package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.navigationBarsPadding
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
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.Link
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.i18n.AppLanguage
import com.example.i18n.AppStrings
import com.example.model.GroupItem
import com.example.model.GroupPlatform
import com.example.model.formatMemberCount
import com.example.ui.components.CategoryIcon3D
import com.example.ui.components.CrownIcon3D
import com.example.ui.components.GlassCard
import com.example.ui.components.GroupAvatarArt
import com.example.ui.components.NeonGradientButton
import com.example.ui.components.TelegramBadgeIcon
import com.example.ui.components.VerifiedBadgeIcon
import com.example.ui.components.WhatsAppBadgeIcon
import com.example.ui.theme.CrownGold
import com.example.ui.theme.LocalGroupHubColors
import com.example.ui.theme.NeonBlueEnd
import com.example.ui.theme.NeonBlueStart
import com.example.ui.theme.PurpleAccentEnd
import com.example.ui.theme.PurpleAccentStart
import com.example.ui.theme.WhatsAppGreen

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun GroupDetailsScreen(
  group: GroupItem?,
  language: AppLanguage,
  strings: AppStrings,
  onBack: () -> Unit,
  onToggleFavorite: (GroupItem) -> Unit,
  onShowMessage: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  if (group == null) return
  val colors = LocalGroupHubColors.current
  val context = LocalContext.current
  var menuExpanded by remember { mutableStateOf(false) }

  fun copyInviteLink() {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    clipboard.setPrimaryClip(ClipData.newPlainText("Invite Link", group.inviteUrl))
    onShowMessage(strings.copiedLinkToast)
  }

  fun shareGroup() {
    val intent =
      Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, "${strings.shareGroupText} ${group.name}: ${group.inviteUrl}")
      }
    context.startActivity(Intent.createChooser(intent, group.name))
  }

  fun openInviteLink() {
    try {
      val intent = Intent(Intent.ACTION_VIEW, Uri.parse(group.inviteUrl))
      context.startActivity(intent)
    } catch (_: Exception) {
      onShowMessage(strings.couldNotOpenLink)
    }
  }

  Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    Column(
      modifier =
        Modifier
          .fillMaxSize()
          .widthIn(max = 600.dp)
          .verticalScroll(rememberScrollState())
          .navigationBarsPadding(),
    ) {
      // Large Neon Hero Cover
      Box(
        modifier =
          Modifier
            .fillMaxWidth()
            .height(255.dp)
            .background(
              Brush.verticalGradient(
                listOf(
                  Color(0xFF0A143A),
                  Color(0xFF281A6B),
                  Color(0xFF134DA8),
                )
              )
            ),
      ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
          drawCircle(
            brush = Brush.radialGradient(listOf(Color(0x8838D4FF), Color.Transparent)),
            radius = size.width * 0.50f,
            center = Offset(size.width * 0.5f, size.height * 0.42f),
          )
          drawCircle(
            brush = Brush.radialGradient(listOf(Color(0x66B24BF3), Color.Transparent)),
            radius = size.width * 0.45f,
            center = Offset(size.width * 0.85f, size.height * 0.72f),
          )
        }

        // Top Overlay Buttons: Back, Share, More
        Row(
          modifier =
            Modifier
              .fillMaxWidth()
              .statusBarsPadding()
              .padding(horizontal = 12.dp, vertical = 10.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          HeroCircleButton(
            icon = Icons.AutoMirrored.Rounded.ArrowBack,
            contentDescription = strings.backContentDesc,
            testTag = "details_back_button",
            onClick = onBack,
          )
          Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            HeroCircleButton(
              icon = Icons.Rounded.Share,
              contentDescription = strings.shareContentDesc,
              testTag = "details_share_button",
              onClick = ::shareGroup,
            )
            Box {
              HeroCircleButton(
                icon = Icons.Rounded.MoreVert,
                contentDescription = strings.moreContentDesc,
                testTag = "details_more_button",
                onClick = { menuExpanded = true },
              )
              DropdownMenu(
                expanded = menuExpanded,
                onDismissRequest = { menuExpanded = false },
              ) {
                DropdownMenuItem(
                  text = { Text(strings.favoriteToggleDesc) },
                  leadingIcon = {
                    Icon(
                      imageVector = if (group.isFavorite) Icons.Rounded.Star else Icons.Outlined.StarOutline,
                      contentDescription = null,
                      tint = CrownGold,
                    )
                  },
                  onClick = {
                    menuExpanded = false
                    onToggleFavorite(group)
                  },
                )
                DropdownMenuItem(
                  text = { Text(strings.inviteLinkLabel) },
                  leadingIcon = {
                    Icon(imageVector = Icons.Rounded.ContentCopy, contentDescription = null)
                  },
                  onClick = {
                    menuExpanded = false
                    copyInviteLink()
                  },
                )
              }
            }
          }
        }

        // Center Hero Emblem + Title Art
        Column(
          modifier = Modifier.align(Alignment.Center).padding(top = 26.dp, start = 20.dp, end = 20.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
        ) {
          if (group.avatarKey == "infinity_crown") {
            CrownIcon3D(size = 64.dp)
          } else {
            CategoryIcon3D(category = group.category, size = 64.dp)
          }
          Spacer(modifier = Modifier.height(6.dp))
          Text(
            text = group.name,
            color = Color.White,
            fontSize = 26.sp,
            fontWeight = FontWeight.ExtraBold,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          Spacer(modifier = Modifier.height(6.dp))
          Box(
            modifier =
              Modifier
                .clip(RoundedCornerShape(50))
                .background(Color.Black.copy(alpha = 0.35f))
                .border(1.dp, NeonBlueEnd.copy(alpha = 0.7f), RoundedCornerShape(50))
                .padding(horizontal = 14.dp, vertical = 4.dp),
          ) {
            Text(
              text = "${group.category.localizedLabel(strings)} · ${if (group.platform == GroupPlatform.WHATSAPP) strings.filterWhatsApp else strings.filterTelegram}",
              color = Color(0xFFE0F2FE),
              style = MaterialTheme.typography.labelMedium,
              fontWeight = FontWeight.SemiBold,
            )
          }
        }
      }

      // Main Content Column
      Column(modifier = Modifier.padding(horizontal = 16.dp)) {
        Spacer(modifier = Modifier.height(14.dp))

        // Floating Info Card
        GlassCard(modifier = Modifier.fillMaxWidth()) {
          Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              GroupAvatarArt(
                avatarKey = group.avatarKey,
                category = group.category,
                customImageUri = group.customImageUri,
                size = 64.dp,
              )
              Spacer(modifier = Modifier.width(12.dp))
              Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                  Text(
                    text = group.name,
                    color = colors.textPrimary,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false),
                  )
                  if (group.isVerified) {
                    Spacer(modifier = Modifier.width(6.dp))
                    VerifiedBadgeIcon(size = 18.dp)
                  }
                }
                Spacer(modifier = Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                  Icon(
                    imageVector = Icons.Outlined.Language,
                    contentDescription = null,
                    tint = colors.textSecondary,
                    modifier = Modifier.size(16.dp),
                  )
                  Spacer(modifier = Modifier.width(6.dp))
                  Text(
                    text = "${formatMemberCount(group.memberCount, language, strings.memberUnit)} • ${strings.visibilityPublic}",
                    color = colors.textSecondary,
                    style = MaterialTheme.typography.bodyMedium,
                  )
                }
              }
              IconButton(
                onClick = { onToggleFavorite(group) },
                modifier = Modifier.size(48.dp).testTag("details_favorite_button"),
              ) {
                Icon(
                  imageVector = if (group.isFavorite) Icons.Rounded.Star else Icons.Outlined.StarOutline,
                  contentDescription = strings.favoriteToggleDesc,
                  tint = if (group.isFavorite) CrownGold else colors.textSecondary,
                  modifier = Modifier.size(26.dp),
                )
              }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
              text = group.fullDescription,
              color = colors.textPrimary,
              style = MaterialTheme.typography.bodyLarge,
              lineHeight = 23.sp,
            )

            if (group.tags.isNotEmpty()) {
              Spacer(modifier = Modifier.height(14.dp))
              FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                group.tags.forEach { tag ->
                  Box(
                    modifier =
                      Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(colors.chipInactiveBg)
                        .border(1.dp, colors.cardBorder, RoundedCornerShape(12.dp))
                        .padding(horizontal = 14.dp, vertical = 6.dp),
                  ) {
                    Text(
                      text = tag,
                      color = colors.textPrimary,
                      style = MaterialTheme.typography.labelMedium,
                      fontWeight = FontWeight.Medium,
                    )
                  }
                }
              }
            }
          }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Join Group Gradient CTA Button
        val ctaGradient =
          if (group.platform == GroupPlatform.WHATSAPP) {
            listOf(Color(0xFF16A34A), WhatsAppGreen)
          } else {
            listOf(NeonBlueStart, NeonBlueEnd)
          }
        NeonGradientButton(
          text = strings.joinGroupButton,
          gradientColors = ctaGradient,
          onClick = ::openInviteLink,
          modifier = Modifier.testTag("details_join_button"),
          leadingContent = {
            if (group.platform == GroupPlatform.WHATSAPP) {
              WhatsAppBadgeIcon(size = 24.dp)
            } else {
              TelegramBadgeIcon(size = 24.dp)
            }
          },
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Additional Info Card
        GlassCard(modifier = Modifier.fillMaxWidth()) {
          Column(modifier = Modifier.fillMaxWidth()) {
            Row(
              modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Icon(
                imageVector = Icons.Outlined.Info,
                contentDescription = null,
                tint = NeonBlueEnd,
                modifier = Modifier.size(20.dp),
              )
              Spacer(modifier = Modifier.width(10.dp))
              Text(
                text = strings.additionalInfoTitle,
                color = colors.textPrimary,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
              )
            }
            HorizontalDivider(color = colors.subtleDivider)
            InfoDetailRow(
              icon = Icons.Outlined.CalendarToday,
              label = strings.createdAtLabel,
              value = group.createdAt,
            )
            HorizontalDivider(color = colors.subtleDivider)
            InfoDetailRow(
              icon = Icons.Outlined.Language,
              label = strings.languageLabel,
              value = group.groupLanguage,
            )
            HorizontalDivider(color = colors.subtleDivider)
            Row(
              modifier =
                Modifier
                  .fillMaxWidth()
                  .clickable(onClick = ::copyInviteLink)
                  .padding(horizontal = 16.dp, vertical = 14.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Icon(
                imageVector = Icons.Outlined.Link,
                contentDescription = null,
                tint = PurpleAccentEnd,
                modifier = Modifier.size(20.dp),
              )
              Spacer(modifier = Modifier.width(12.dp))
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = strings.inviteLinkLabel,
                  color = colors.textSecondary,
                  style = MaterialTheme.typography.labelMedium,
                )
                Text(
                  text = group.inviteUrl,
                  color = NeonBlueEnd,
                  style = MaterialTheme.typography.bodyMedium,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
              }
              Icon(
                imageVector = Icons.Rounded.ContentCopy,
                contentDescription = strings.inviteLinkLabel,
                tint = colors.textSecondary,
                modifier = Modifier.size(18.dp),
              )
            }
          }
        }

        Spacer(modifier = Modifier.height(28.dp))
      }
    }
  }
}

@Composable
private fun HeroCircleButton(
  icon: ImageVector,
  contentDescription: String,
  testTag: String,
  onClick: () -> Unit,
) {
  Box(
    modifier =
      Modifier
        .size(48.dp)
        .clip(CircleShape)
        .background(Color.Black.copy(alpha = 0.38f))
        .border(1.dp, Color.White.copy(alpha = 0.22f), CircleShape)
        .clickable(onClick = onClick)
        .testTag(testTag),
    contentAlignment = Alignment.Center,
  ) {
    Icon(
      imageVector = icon,
      contentDescription = contentDescription,
      tint = Color.White,
      modifier = Modifier.size(22.dp),
    )
  }
}

@Composable
private fun InfoDetailRow(
  icon: ImageVector,
  label: String,
  value: String,
) {
  val colors = LocalGroupHubColors.current
  Row(
    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Icon(
      imageVector = icon,
      contentDescription = null,
      tint = NeonBlueEnd,
      modifier = Modifier.size(20.dp),
    )
    Spacer(modifier = Modifier.width(12.dp))
    Column {
      Text(
        text = label,
        color = colors.textSecondary,
        style = MaterialTheme.typography.labelMedium,
      )
      Spacer(modifier = Modifier.height(2.dp))
      Text(
        text = value,
        color = colors.textPrimary,
        style = MaterialTheme.typography.bodyLarge,
        fontWeight = FontWeight.Medium,
      )
    }
  }
}
