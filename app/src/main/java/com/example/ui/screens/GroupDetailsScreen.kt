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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.Flag
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.Link
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.remote.DuplicateReportException
import com.example.i18n.AppLanguage
import com.example.i18n.AppStrings
import com.example.model.CategoryItem
import com.example.model.CountryOptions
import com.example.model.GroupItem
import com.example.model.GroupPlatform
import com.example.model.ReportReason
import com.example.model.formatMemberCount
import com.example.ui.components.CategoryIcon3D
import com.example.ui.components.GlassCard
import com.example.ui.components.GroupAvatarArt
import com.example.ui.components.LoadingSkeletonList
import com.example.ui.components.NeonGradientButton
import com.example.ui.components.QrCodeImage
import com.example.ui.components.TelegramBadgeIcon
import com.example.ui.components.VerifiedBadgeIcon
import com.example.ui.components.WhatsAppBadgeIcon
import com.example.ui.theme.BadgeRed
import com.example.ui.theme.CrownGold
import com.example.ui.theme.LocalGroupHubColors
import com.example.ui.theme.NeonBlueEnd
import com.example.ui.theme.NeonBlueStart
import com.example.ui.theme.PurpleAccentEnd
import com.example.ui.theme.WhatsAppGreen
import kotlinx.coroutines.launch

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun GroupDetailsScreen(
  group: GroupItem?,
  categories: List<CategoryItem>,
  similarGroups: List<GroupItem>,
  language: AppLanguage,
  strings: AppStrings,
  onBack: () -> Unit,
  onRecordRecentlyViewed: (GroupItem) -> Unit,
  onJoinGroup: (String) -> Unit,
  onToggleFavorite: (GroupItem) -> Unit,
  onSubmitReport: suspend (groupId: String, groupName: String, reason: ReportReason, note: String) -> Result<Unit>,
  onSimilarGroupClick: (GroupItem) -> Unit,
  onShowMessage: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  val colors = LocalGroupHubColors.current
  val context = LocalContext.current
  val scope = rememberCoroutineScope()

  var menuExpanded by remember { mutableStateOf(false) }
  var showQrDialog by remember { mutableStateOf(false) }
  var showReportSheet by remember { mutableStateOf(false) }
  var selectedReason by remember { mutableStateOf(ReportReason.BROKEN_LINK) }
  var reportNote by remember { mutableStateOf("") }
  var isSubmittingReport by remember { mutableStateOf(false) }

  LaunchedEffect(group?.id) {
    if (group != null) onRecordRecentlyViewed(group)
  }

  if (group == null) {
    Box(modifier = modifier.fillMaxSize().statusBarsPadding().padding(16.dp)) {
      LoadingSkeletonList(count = 3)
    }
    return
  }

  val category = remember(categories, group.categoryId) { categories.firstOrNull { it.id == group.categoryId } }
  val iconKey = category?.iconKey ?: group.categoryId
  val categoryLabel = category?.localizedName(language) ?: group.categoryId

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
    onJoinGroup(group.id)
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
      // Hero Cover
      Box(
        modifier =
          Modifier
            .fillMaxWidth()
            .height(255.dp)
            .background(Brush.verticalGradient(listOf(Color(0xFF0A143A), Color(0xFF281A6B), Color(0xFF134DA8)))),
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
              icon = Icons.Rounded.QrCode2,
              contentDescription = strings.qrCodeLabel,
              testTag = "details_qr_button",
              onClick = { showQrDialog = true },
            )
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
              DropdownMenu(expanded = menuExpanded, onDismissRequest = { menuExpanded = false }) {
                DropdownMenuItem(
                  text = { Text(strings.favoriteToggleDesc) },
                  leadingIcon = {
                    Icon(
                      if (group.isFavorite) Icons.Rounded.Star else Icons.Outlined.StarOutline,
                      null,
                      tint = CrownGold,
                    )
                  },
                  onClick = {
                    menuExpanded = false
                    onToggleFavorite(group)
                  },
                )
                DropdownMenuItem(
                  text = { Text(strings.copyLinkLabel) },
                  leadingIcon = { Icon(Icons.Rounded.ContentCopy, null) },
                  onClick = {
                    menuExpanded = false
                    copyInviteLink()
                  },
                )
                DropdownMenuItem(
                  text = { Text(strings.reportButtonLabel, color = BadgeRed) },
                  leadingIcon = { Icon(Icons.Rounded.Flag, null, tint = BadgeRed) },
                  onClick = {
                    menuExpanded = false
                    showReportSheet = true
                  },
                )
              }
            }
          }
        }

        Column(
          modifier = Modifier.align(Alignment.Center).padding(top = 26.dp, start = 20.dp, end = 20.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
        ) {
          CategoryIcon3D(iconKey = iconKey, size = 64.dp)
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
              text = "$categoryLabel · ${if (group.platform == GroupPlatform.WHATSAPP) strings.filterWhatsApp else strings.filterTelegram}",
              color = Color(0xFFE0F2FE),
              style = MaterialTheme.typography.labelMedium,
              fontWeight = FontWeight.SemiBold,
            )
          }
        }
      }

      Column(modifier = Modifier.padding(horizontal = 16.dp)) {
        Spacer(modifier = Modifier.height(14.dp))

        // Floating Info Card
        GlassCard(modifier = Modifier.fillMaxWidth()) {
          Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
              GroupAvatarArt(iconKey = iconKey, imageUrl = group.imageUrl, size = 64.dp)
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
                  Icon(Icons.Outlined.Language, null, tint = colors.textSecondary, modifier = Modifier.size(16.dp))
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
                    Text(tag, color = colors.textPrimary, style = MaterialTheme.typography.labelMedium)
                  }
                }
              }
            }
          }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Join Group Button (increments joinCount)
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
            if (group.platform == GroupPlatform.WHATSAPP) WhatsAppBadgeIcon(size = 24.dp) else TelegramBadgeIcon(size = 24.dp)
          },
        )

        Spacer(modifier = Modifier.height(10.dp))

        // Quick Action Row: Copy Link | QR Code | Report
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          DetailQuickAction(
            icon = Icons.Rounded.ContentCopy,
            label = strings.copyLinkLabel,
            tint = NeonBlueEnd,
            onClick = ::copyInviteLink,
            modifier = Modifier.weight(1f),
          )
          DetailQuickAction(
            icon = Icons.Rounded.QrCode2,
            label = strings.qrCodeLabel,
            tint = PurpleAccentEnd,
            onClick = { showQrDialog = true },
            modifier = Modifier.weight(1f),
          )
          DetailQuickAction(
            icon = Icons.Outlined.Flag,
            label = strings.reportButtonLabel,
            tint = BadgeRed,
            onClick = { showReportSheet = true },
            modifier = Modifier.weight(1f).testTag("details_report_button"),
          )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Additional Info Card
        GlassCard(modifier = Modifier.fillMaxWidth()) {
          Column(modifier = Modifier.fillMaxWidth()) {
            Row(
              modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Icon(Icons.Outlined.Info, null, tint = NeonBlueEnd, modifier = Modifier.size(20.dp))
              Spacer(modifier = Modifier.width(10.dp))
              Text(strings.additionalInfoTitle, color = colors.textPrimary, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            }
            HorizontalDivider(color = colors.subtleDivider)
            InfoDetailRow(Icons.Outlined.CalendarToday, strings.createdAtLabel, group.createdAtLabel)
            HorizontalDivider(color = colors.subtleDivider)
            InfoDetailRow(Icons.Outlined.Language, strings.languageLabel, group.groupLanguage.uppercase())
            HorizontalDivider(color = colors.subtleDivider)
            InfoDetailRow(Icons.Outlined.Public, strings.countryLabel, CountryOptions.label(group.country, strings))
            HorizontalDivider(color = colors.subtleDivider)
            Row(
              modifier =
                Modifier
                  .fillMaxWidth()
                  .clickable(onClick = ::copyInviteLink)
                  .padding(horizontal = 16.dp, vertical = 14.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Icon(Icons.Outlined.Link, null, tint = PurpleAccentEnd, modifier = Modifier.size(20.dp))
              Spacer(modifier = Modifier.width(12.dp))
              Column(modifier = Modifier.weight(1f)) {
                Text(strings.inviteLinkLabel, color = colors.textSecondary, style = MaterialTheme.typography.labelMedium)
                Text(group.inviteUrl, color = NeonBlueEnd, style = MaterialTheme.typography.bodyMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
              }
              Icon(Icons.Rounded.ContentCopy, strings.copyLinkLabel, tint = colors.textSecondary, modifier = Modifier.size(18.dp))
            }
          }
        }

        // Similar Groups Section
        if (similarGroups.isNotEmpty()) {
          Spacer(modifier = Modifier.height(18.dp))
          Text(
            text = strings.similarGroupsTitle,
            color = colors.textPrimary,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
          )
          Spacer(modifier = Modifier.height(10.dp))
          LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            items(items = similarGroups, key = { "sim_${it.id}" }) { sim ->
              val simIconKey = categories.firstOrNull { it.id == sim.categoryId }?.iconKey ?: sim.categoryId
              GlassCard(
                cornerRadius = 16.dp,
                modifier = Modifier.width(190.dp).clickable { onSimilarGroupClick(sim) },
              ) {
                Row(
                  modifier = Modifier.fillMaxWidth().padding(10.dp),
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  GroupAvatarArt(iconKey = simIconKey, imageUrl = sim.imageUrl, size = 44.dp)
                  Spacer(modifier = Modifier.width(8.dp))
                  Column(modifier = Modifier.weight(1f)) {
                    Text(
                      text = sim.name,
                      color = colors.textPrimary,
                      style = MaterialTheme.typography.labelLarge,
                      fontWeight = FontWeight.Bold,
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                      text = formatMemberCount(sim.memberCount, language, strings.memberUnit),
                      color = colors.textSecondary,
                      style = MaterialTheme.typography.labelSmall,
                    )
                  }
                }
              }
            }
          }
        }

        Spacer(modifier = Modifier.height(28.dp))
      }
    }
  }

  // QR Code Dialog
  if (showQrDialog) {
    AlertDialog(
      onDismissRequest = { showQrDialog = false },
      containerColor = colors.surfaceElevated,
      titleContentColor = colors.textPrimary,
      textContentColor = colors.textPrimary,
      title = { Text(group.name, fontWeight = FontWeight.Bold) },
      text = {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
          QrCodeImage(content = group.inviteUrl, size = 210.dp)
          Spacer(modifier = Modifier.height(12.dp))
          Text(
            text = strings.qrDialogSubtitle,
            color = colors.textSecondary,
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center,
          )
        }
      },
      confirmButton = {
        Button(
          onClick = {
            copyInviteLink()
            showQrDialog = false
          },
          colors = ButtonDefaults.buttonColors(containerColor = NeonBlueStart),
        ) {
          Text(strings.copyLinkLabel, color = Color.White, fontWeight = FontWeight.Bold)
        }
      },
      dismissButton = {
        TextButton(onClick = { showQrDialog = false }) { Text(strings.closeLabel) }
      },
    )
  }

  // Report Bottom Sheet
  if (showReportSheet) {
    ModalBottomSheet(
      onDismissRequest = { showReportSheet = false },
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
        Text(strings.reportSheetTitle, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(10.dp))

        ReportReason.entries.forEach { reason ->
          Row(
            modifier =
              Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .clickable { selectedReason = reason }
                .padding(vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            RadioButton(
              selected = selectedReason == reason,
              onClick = { selectedReason = reason },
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
            onValueChange = { reportNote = it },
            textStyle = MaterialTheme.typography.bodyMedium.copy(color = colors.textPrimary),
            cursorBrush = SolidColor(NeonBlueEnd),
            modifier = Modifier.fillMaxSize().testTag("report_note_input"),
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
              val res = onSubmitReport(group.id, group.name, selectedReason, reportNote)
              isSubmittingReport = false
              showReportSheet = false
              res.onSuccess {
                reportNote = ""
                onShowMessage(strings.reportSubmittedToast)
              }.onFailure { err ->
                val msg = if (err is DuplicateReportException) strings.reportDuplicateError else (err.localizedMessage ?: strings.errorTitle)
                onShowMessage(msg)
              }
            }
          },
          modifier = Modifier.testTag("submit_report_button"),
        )
        Spacer(modifier = Modifier.height(22.dp))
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
    Icon(icon, contentDescription, tint = Color.White, modifier = Modifier.size(22.dp))
  }
}

@Composable
private fun DetailQuickAction(
  icon: ImageVector,
  label: String,
  tint: Color,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val colors = LocalGroupHubColors.current
  GlassCard(
    cornerRadius = 14.dp,
    modifier = modifier.height(48.dp).clickable(onClick = onClick),
  ) {
    Row(
      modifier = Modifier.fillMaxSize().padding(horizontal = 8.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.Center,
    ) {
      Icon(icon, null, tint = tint, modifier = Modifier.size(18.dp))
      Spacer(modifier = Modifier.width(5.dp))
      Text(
        text = label,
        color = colors.textPrimary,
        style = MaterialTheme.typography.labelMedium,
        fontWeight = FontWeight.SemiBold,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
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
    Icon(icon, null, tint = NeonBlueEnd, modifier = Modifier.size(20.dp))
    Spacer(modifier = Modifier.width(12.dp))
    Column {
      Text(label, color = colors.textSecondary, style = MaterialTheme.typography.labelMedium)
      Spacer(modifier = Modifier.height(2.dp))
      Text(value, color = colors.textPrimary, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
    }
  }
}
