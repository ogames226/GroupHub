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
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Flag
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.Link
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.LinkOff
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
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
import com.example.model.GroupReview
import com.example.model.PostType
import com.example.model.ReportReason
import com.example.model.ReviewSortOption
import com.example.model.UserPreferences
import com.example.model.formatPostCount
import com.example.ui.components.CategoryIcon3D
import com.example.ui.components.GlassCard
import com.example.ui.components.GroupAvatarArt
import com.example.ui.components.GroupCoverImage
import com.example.ui.components.LoadingSkeletonList
import com.example.ui.components.NeonGradientButton
import com.example.ui.components.PostTypeBadgePill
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
import com.example.util.MediaAndQrUtils
import java.util.Locale
import kotlinx.coroutines.launch

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun GroupDetailsScreen(
  group: GroupItem?,
  currentUid: String?,
  categories: List<CategoryItem>,
  similarGroups: List<GroupItem>,
  reviews: List<GroupReview>,
  safeLinkCheckEnabled: Boolean,
  isSavedForLater: Boolean = false,
  aiRemainingUses: Int = UserPreferences.DAILY_AI_LIMIT,
  language: AppLanguage,
  strings: AppStrings,
  onBack: () -> Unit,
  onRecordRecentlyViewed: (GroupItem) -> Unit,
  onJoinGroup: (String) -> Unit,
  onToggleFavorite: (GroupItem) -> Unit,
  onToggleRemindLater: suspend (GroupItem) -> Boolean = { false },
  onSummarizeOrTranslate: suspend (text: String, targetLang: AppLanguage?) -> String,
  onSubmitReview: suspend (groupId: String, groupName: String, rating: Int, chips: List<String>, comment: String) -> Result<Unit>,
  onDeleteReview: suspend (groupId: String) -> Result<Unit>,
  onReportReview: suspend (review: GroupReview, groupName: String, reason: String) -> Result<Unit>,
  onSubmitReport: suspend (groupId: String, groupName: String, reason: ReportReason, note: String) -> Result<Unit>,
  onSimilarGroupClick: (GroupItem) -> Unit,
  onShowMessage: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  val colors = LocalGroupHubColors.current
  val context = LocalContext.current
  val haptics = LocalHapticFeedback.current
  val scope = rememberCoroutineScope()

  var menuExpanded by remember { mutableStateOf(false) }
  var showQrDialog by remember { mutableStateOf(false) }
  var showJoinConfirmSheet by remember { mutableStateOf(false) }
  var showReportSheet by remember { mutableStateOf(false) }
  var selectedReason by remember { mutableStateOf(ReportReason.BROKEN_LINK) }
  var reportNote by remember { mutableStateOf("") }
  var isSubmittingReport by remember { mutableStateOf(false) }

  var aiResultText by remember { mutableStateOf<String?>(null) }
  var isAiLoading by remember { mutableStateOf(false) }

  var reviewRating by remember { mutableIntStateOf(0) }
  var selectedFeedbackChips by remember { mutableStateOf<Set<String>>(emptySet()) }
  var reviewComment by remember { mutableStateOf("") }
  var isSubmittingReview by remember { mutableStateOf(false) }
  var isEditingMyReview by remember { mutableStateOf(false) }
  var reviewSortOption by remember { mutableStateOf(ReviewSortOption.NEWEST) }
  var reportingReviewTarget by remember { mutableStateOf<GroupReview?>(null) }
  var reportReviewReason by remember { mutableStateOf("") }

  LaunchedEffect(group?.id) {
    if (group != null) {
      onRecordRecentlyViewed(group)
      aiResultText = null
      reviewRating = 0
      selectedFeedbackChips = emptySet()
      reviewComment = ""
      isEditingMyReview = false
    }
  }

  if (group == null) {
    Box(modifier = modifier.fillMaxSize().statusBarsPadding().padding(16.dp)) {
      LoadingSkeletonList(count = 3)
    }
    return
  }

  val category = remember(categories, group.categoryId) { categories.firstOrNull { it.id == group.categoryId } }
  val iconKey = group.customIconKey.ifBlank { category?.iconKey ?: group.categoryId }
  val categoryLabel = category?.localizedName(language) ?: group.categoryId
  val coverSource = group.effectiveCoverUrl

  val myReview =
    remember(reviews, currentUid) {
      if (currentUid.isNullOrBlank()) null
      else reviews.firstOrNull { it.reviewerUid == currentUid }
    }

  val sortedReviews =
    remember(reviews, reviewSortOption) {
      when (reviewSortOption) {
        ReviewSortOption.NEWEST -> reviews.sortedByDescending { it.createdAtMillis }
        ReviewSortOption.HIGHEST -> reviews.sortedWith(compareByDescending<GroupReview> { it.rating }.thenByDescending { it.createdAtMillis })
      }
    }

  val ratingBreakdown =
    remember(reviews) {
      val counts = IntArray(6)
      reviews.forEach { rev ->
        val r = rev.rating.coerceIn(1, 5)
        counts[r]++
      }
      counts
    }
  val distributionTotal = reviews.size.coerceAtLeast(1)
  val effectiveAverage =
    if (group.ratingCount > 0) group.ratingAverage
    else if (reviews.isNotEmpty()) reviews.map { it.rating }.average()
    else 0.0
  val effectiveCount = if (group.ratingCount > 0) group.ratingCount else reviews.size

  val feedbackChipOptions =
    remember(strings) {
      listOf(
        strings.chipVeryActive,
        strings.chipHelpful,
        strings.chipGreatAdmins,
        strings.chipLinkWorks,
      )
    }

  fun starRatingLabel(stars: Int): String =
    when (stars) {
      1 -> strings.starLabelPoor
      2 -> strings.starLabelFair
      3 -> strings.starLabelGood
      4 -> strings.starLabelVeryGood
      5 -> strings.starLabelExcellent
      else -> strings.starPromptSelect
    }

  fun copyInviteLink() {
    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
    runCatching {
      val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
      clipboard?.setPrimaryClip(ClipData.newPlainText("Invite Link", group.inviteUrl))
    }
    onShowMessage(strings.copiedLinkToast)
  }

  fun copyFormattedInvite() {
    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
    val typeBadge = if (group.type == PostType.CHANNEL) "📢 ${strings.postTypeChannel}" else "👥 ${strings.postTypeGroup}"
    val platformName = if (group.platform == GroupPlatform.WHATSAPP) strings.filterWhatsApp else strings.filterTelegram
    val tagLine = group.tags.take(3).joinToString(" ") { "#${it.replace(" ", "_")}" }
    val formatted =
      buildString {
        append("$typeBadge · $platformName\n")
        append("✨ ${group.name}\n")
        append("📂 $categoryLabel\n")
        if (group.shortDescription.isNotBlank()) {
          append("${group.shortDescription}\n")
        }
        if (tagLine.isNotBlank()) {
          append("$tagLine\n")
        }
        append("🔗 ${group.inviteUrl}")
      }
    runCatching {
      val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
      clipboard?.setPrimaryClip(ClipData.newPlainText("GroupHub Invite", formatted))
    }
    onShowMessage(strings.formattedInviteCopiedToast)
  }

  fun shareGroup() {
    scope.launch {
      MediaAndQrUtils.sharePostWithCover(
        context = context,
        group = group,
        categoryLabel = categoryLabel,
        language = language,
        strings = strings,
      )
    }
  }

  fun openInviteLink() {
    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
    onJoinGroup(group.id)
    try {
      val intent = Intent(Intent.ACTION_VIEW, Uri.parse(group.inviteUrl))
      context.startActivity(intent)
    } catch (_: Exception) {
      onShowMessage(strings.couldNotOpenLink)
    }
  }

  fun runAiTool(targetLang: AppLanguage?) {
    val sourceText = group.fullDescription.ifBlank { group.shortDescription }.ifBlank { group.name }
    if (isAiLoading) return
    isAiLoading = true
    scope.launch {
      aiResultText = onSummarizeOrTranslate(sourceText, targetLang)
      isAiLoading = false
    }
  }

  Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    Column(
      modifier =
        Modifier
          .fillMaxSize()
          .widthIn(max = 600.dp)
          .navigationBarsPadding(),
    ) {
      // Pinned Status-Bar-Safe Top Bar so scrolling content never sits behind status bar icons
      Row(
        modifier =
          Modifier
            .fillMaxWidth()
            .background(colors.bgTop.copy(alpha = 0.94f))
            .statusBarsPadding()
            .padding(horizontal = 12.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        HeroCircleButton(
          icon = Icons.AutoMirrored.Rounded.ArrowBack,
          contentDescription = strings.backContentDesc,
          testTag = "details_back_button",
          onClick = onBack,
        )

        Text(
          text = group.name,
          color = colors.textPrimary,
          style = MaterialTheme.typography.titleMedium,
          fontWeight = FontWeight.Bold,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
          modifier = Modifier.weight(1f).padding(horizontal = 10.dp),
          textAlign = TextAlign.Center,
        )

        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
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
                  haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                  onToggleFavorite(group)
                },
              )
              DropdownMenuItem(
                text = { Text(if (isSavedForLater) strings.remindLaterSavedLabel else strings.remindLaterButton) },
                leadingIcon = {
                  Icon(
                    if (isSavedForLater) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                    null,
                    tint = if (isSavedForLater) CrownGold else NeonBlueEnd,
                  )
                },
                onClick = {
                  menuExpanded = false
                  scope.launch {
                    val saved = onToggleRemindLater(group)
                    onShowMessage(if (saved) strings.remindLaterSavedToast else strings.remindLaterRemovedToast)
                  }
                },
              )
              DropdownMenuItem(
                text = { Text(strings.shareCardButton) },
                leadingIcon = { Icon(Icons.Rounded.Share, null, tint = PurpleAccentEnd) },
                onClick = {
                  menuExpanded = false
                  shareGroup()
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
        modifier =
          Modifier
            .weight(1f)
            .fillMaxWidth()
            .verticalScroll(rememberScrollState()),
      ) {
        // Hero 16:9 Cover or Cosmic Gradient Banner
        Box(
          modifier =
            Modifier
              .fillMaxWidth()
              .aspectRatio(16f / 9f)
              .background(Brush.verticalGradient(listOf(Color(0xFF0A143A), Color(0xFF281A6B), Color(0xFF134DA8)))),
        ) {
          if (!coverSource.isNullOrBlank()) {
            GroupCoverImage(
              coverSource = coverSource,
              iconKey = iconKey,
              contentDescription = group.name,
              modifier = Modifier.fillMaxSize(),
            )
            Box(
              modifier =
                Modifier
                  .fillMaxSize()
                  .background(
                    Brush.verticalGradient(
                      listOf(
                        Color.Transparent,
                        Color.Black.copy(alpha = 0.25f),
                        Color.Black.copy(alpha = 0.78f),
                      )
                    )
                  ),
            )
          } else {
            Canvas(modifier = Modifier.fillMaxSize()) {
              if (size.width <= 0f || size.height <= 0f) return@Canvas
              val r1 = (size.width * 0.50f).coerceAtLeast(1f)
              val r2 = (size.width * 0.45f).coerceAtLeast(1f)
              drawCircle(
                brush =
                  Brush.radialGradient(
                    colors = listOf(Color(0x8838D4FF), Color.Transparent),
                    center = Offset(size.width * 0.5f, size.height * 0.42f),
                    radius = r1,
                  ),
                radius = r1,
                center = Offset(size.width * 0.5f, size.height * 0.42f),
              )
              drawCircle(
                brush =
                  Brush.radialGradient(
                    colors = listOf(Color(0x66B24BF3), Color.Transparent),
                    center = Offset(size.width * 0.85f, size.height * 0.72f),
                    radius = r2,
                  ),
                radius = r2,
                center = Offset(size.width * 0.85f, size.height * 0.72f),
              )
            }
          }

          Column(
            modifier =
              Modifier
                .align(if (!coverSource.isNullOrBlank()) Alignment.BottomCenter else Alignment.Center)
                .padding(horizontal = 20.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
          ) {
            if (coverSource.isNullOrBlank()) {
              CategoryIcon3D(iconKey = iconKey, size = 58.dp)
              Spacer(modifier = Modifier.height(6.dp))
            }
            Text(
              text = group.name,
              color = Color.White,
              fontSize = 22.sp,
              fontWeight = FontWeight.ExtraBold,
              textAlign = TextAlign.Center,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
            Spacer(modifier = Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
              PostTypeBadgePill(type = group.type, strings = strings)
              Box(
                modifier =
                  Modifier
                    .clip(RoundedCornerShape(50))
                    .background(Color.Black.copy(alpha = 0.45f))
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
        }

        Column(modifier = Modifier.padding(horizontal = 16.dp)) {
          Spacer(modifier = Modifier.height(14.dp))

          // Info Card + AI Safety Badge
          GlassCard(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
              Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                GroupAvatarArt(iconKey = iconKey, imageUrl = coverSource, size = 60.dp)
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
                      text = "${formatPostCount(group.memberCount, group.type, language, strings)} • ${strings.visibilityPublic}",
                      color = colors.textSecondary,
                      style = MaterialTheme.typography.bodyMedium,
                    )
                  }
                }
                IconButton(
                  onClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onToggleFavorite(group)
                  },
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

              Spacer(modifier = Modifier.height(10.dp))

              val isSafe = group.aiSafetyScore >= 70
              Row(
                modifier =
                  Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background((if (isSafe) WhatsAppGreen else CrownGold).copy(alpha = 0.14f))
                    .border(1.dp, (if (isSafe) WhatsAppGreen else CrownGold).copy(alpha = 0.45f), RoundedCornerShape(12.dp))
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Icon(
                  imageVector = if (isSafe) Icons.Rounded.VerifiedUser else Icons.Rounded.WarningAmber,
                  contentDescription = null,
                  tint = if (isSafe) WhatsAppGreen else CrownGold,
                  modifier = Modifier.size(16.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                  text =
                    if (isSafe) "${strings.aiVerifiedSafeBadge} (${group.aiSafetyScore}%)"
                    else "${strings.aiSafetyReviewWarning} (${group.aiSafetyScore}%)",
                  color = if (isSafe) WhatsAppGreen else CrownGold,
                  style = MaterialTheme.typography.labelMedium,
                  fontWeight = FontWeight.Bold,
                )
              }

              Spacer(modifier = Modifier.height(12.dp))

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

          Spacer(modifier = Modifier.height(14.dp))

          // AI Summarize & Translate Card
          GlassCard(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.fillMaxWidth().padding(14.dp)) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                  Icon(Icons.Rounded.AutoAwesome, null, tint = NeonBlueEnd, modifier = Modifier.size(20.dp))
                  Spacer(modifier = Modifier.width(8.dp))
                  Text(strings.aiToolsTitle, color = colors.textPrimary, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }
                Text(
                  text = String.format(Locale.US, strings.aiQuotaRemainingFormat, aiRemainingUses, UserPreferences.DAILY_AI_LIMIT),
                  color = NeonBlueEnd,
                  style = MaterialTheme.typography.labelSmall,
                  fontWeight = FontWeight.SemiBold,
                )
              }
              Spacer(modifier = Modifier.height(10.dp))
              FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                AiActionPill(strings.aiSummarizeBulletsButton) { runAiTool(null) }
                AiActionPill(strings.aiTranslateArButton) { runAiTool(AppLanguage.ARABIC) }
                AiActionPill(strings.aiTranslateEnButton) { runAiTool(AppLanguage.ENGLISH) }
                AiActionPill(strings.aiTranslateFrButton) { runAiTool(AppLanguage.FRENCH) }
              }
              if (isAiLoading) {
                Spacer(modifier = Modifier.height(10.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                  CircularProgressIndicator(color = NeonBlueEnd, modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                  Spacer(modifier = Modifier.width(8.dp))
                  Text(strings.aiGeneratingLabel, color = colors.textSecondary, style = MaterialTheme.typography.bodySmall)
                }
              } else if (aiResultText != null) {
                Spacer(modifier = Modifier.height(10.dp))
                Box(
                  modifier =
                    Modifier
                      .fillMaxWidth()
                      .clip(RoundedCornerShape(12.dp))
                      .background(colors.inputBg)
                      .border(1.dp, NeonBlueEnd.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
                      .padding(12.dp),
                ) {
                  Text(
                    text = aiResultText!!,
                    color = colors.textPrimary,
                    style = MaterialTheme.typography.bodyMedium,
                    lineHeight = 20.sp,
                  )
                }
              }
            }
          }

          Spacer(modifier = Modifier.height(16.dp))

          // Join Group / Follow Channel Button
          val ctaGradient =
            if (group.platform == GroupPlatform.WHATSAPP) {
              listOf(Color(0xFF16A34A), WhatsAppGreen)
            } else {
              listOf(NeonBlueStart, NeonBlueEnd)
            }
          NeonGradientButton(
            text = if (group.type == PostType.CHANNEL) strings.followChannelButton else strings.joinGroupButton,
            gradientColors = ctaGradient,
            onClick = { showJoinConfirmSheet = true },
            modifier = Modifier.testTag("details_join_button"),
            leadingContent = {
              if (group.platform == GroupPlatform.WHATSAPP) WhatsAppBadgeIcon(size = 24.dp) else TelegramBadgeIcon(size = 24.dp)
            },
          )

          Spacer(modifier = Modifier.height(10.dp))

          // Quick Action Row: Copy | Share Card | Save Later | Report
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            DetailQuickAction(
              icon = Icons.Rounded.ContentCopy,
              label = strings.copyLinkLabel,
              tint = NeonBlueEnd,
              onClick = ::copyInviteLink,
              modifier = Modifier.weight(1f),
            )
            DetailQuickAction(
              icon = Icons.Rounded.Share,
              label = strings.shareCardButton,
              tint = PurpleAccentEnd,
              onClick = ::shareGroup,
              modifier = Modifier.weight(1f),
            )
            DetailQuickAction(
              icon = if (isSavedForLater) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
              label = if (isSavedForLater) strings.remindLaterSavedLabel else strings.remindLaterButton,
              tint = if (isSavedForLater) CrownGold else NeonBlueEnd,
              onClick = {
                scope.launch {
                  val saved = onToggleRemindLater(group)
                  onShowMessage(if (saved) strings.remindLaterSavedToast else strings.remindLaterRemovedToast)
                }
              },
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

          Spacer(modifier = Modifier.height(8.dp))

          DetailQuickAction(
            icon = Icons.Rounded.AutoAwesome,
            label = strings.copyFormattedInvite,
            tint = NeonBlueEnd,
            onClick = ::copyFormattedInvite,
            modifier = Modifier.fillMaxWidth().testTag("details_copy_formatted_button"),
          )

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

          Spacer(modifier = Modifier.height(16.dp))

          // REBUILT Ratings & Community Reviews Card
          GlassCard(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                  Icon(Icons.Rounded.Star, null, tint = CrownGold, modifier = Modifier.size(22.dp))
                  Spacer(modifier = Modifier.width(6.dp))
                  Text(strings.ratingsAndReviewsTitle, color = colors.textPrimary, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }
                if (effectiveCount > 0) {
                  Text(
                    text = String.format(Locale.US, "%.1f (%d)", effectiveAverage, effectiveCount),
                    color = CrownGold,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                  )
                }
              }

              // 5-Bar Rating Distribution Summary
              if (effectiveCount > 0) {
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                  modifier =
                    Modifier
                      .fillMaxWidth()
                      .clip(RoundedCornerShape(14.dp))
                      .background(colors.inputBg)
                      .border(1.dp, colors.cardBorder, RoundedCornerShape(14.dp))
                      .padding(12.dp),
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.width(82.dp),
                  ) {
                    Text(
                      text = String.format(Locale.US, "%.1f", effectiveAverage),
                      color = colors.textPrimary,
                      fontSize = 28.sp,
                      fontWeight = FontWeight.ExtraBold,
                    )
                    Row {
                      (1..5).forEach { idx ->
                        Icon(
                          imageVector = Icons.Rounded.Star,
                          contentDescription = null,
                          tint = if (idx <= kotlin.math.round(effectiveAverage).toInt()) CrownGold else colors.textMuted,
                          modifier = Modifier.size(13.dp),
                        )
                      }
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                      text = "$effectiveCount",
                      color = colors.textSecondary,
                      style = MaterialTheme.typography.labelSmall,
                    )
                  }
                  Spacer(modifier = Modifier.width(12.dp))
                  Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                  ) {
                    for (star in 5 downTo 1) {
                      val barCount = ratingBreakdown[star]
                      val ratio = if (reviews.isNotEmpty()) barCount.toFloat() / distributionTotal.toFloat() else 0f
                      Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                          text = "$star★",
                          color = colors.textSecondary,
                          style = MaterialTheme.typography.labelSmall,
                          modifier = Modifier.width(24.dp),
                        )
                        LinearProgressIndicator(
                          progress = { ratio.coerceIn(0f, 1f) },
                          color = CrownGold,
                          trackColor = colors.chipInactiveBg,
                          modifier = Modifier.weight(1f).height(6.dp).clip(RoundedCornerShape(50)),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                          text = "$barCount",
                          color = colors.textMuted,
                          style = MaterialTheme.typography.labelSmall,
                          modifier = Modifier.width(20.dp),
                          textAlign = TextAlign.End,
                        )
                      }
                    }
                  }
                }
              }

              Spacer(modifier = Modifier.height(14.dp))

              if (myReview != null && !isEditingMyReview) {
                // Existing User Review Summary with Edit & Delete
                Box(
                  modifier =
                    Modifier
                      .fillMaxWidth()
                      .clip(RoundedCornerShape(14.dp))
                      .background(NeonBlueStart.copy(alpha = 0.12f))
                      .border(1.dp, NeonBlueEnd.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
                      .padding(12.dp),
                ) {
                  Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                      modifier = Modifier.fillMaxWidth(),
                      horizontalArrangement = Arrangement.SpaceBetween,
                      verticalAlignment = Alignment.CenterVertically,
                    ) {
                      Text(strings.myReviewTitle, color = NeonBlueEnd, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                      Row {
                        IconButton(
                          onClick = {
                            reviewRating = myReview.rating
                            selectedFeedbackChips = myReview.feedbackChips.toSet()
                            reviewComment = myReview.comment.take(300)
                            isEditingMyReview = true
                          },
                          modifier = Modifier.size(40.dp).testTag("edit_my_review_button"),
                        ) {
                          Icon(Icons.Outlined.Edit, strings.editReview, tint = NeonBlueEnd, modifier = Modifier.size(19.dp))
                        }
                        IconButton(
                          onClick = {
                            scope.launch {
                              onDeleteReview(group.id)
                                .onSuccess {
                                  haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                  reviewRating = 0
                                  selectedFeedbackChips = emptySet()
                                  reviewComment = ""
                                  isEditingMyReview = false
                                  onShowMessage(strings.reviewDeletedToast)
                                }
                                .onFailure { onShowMessage(it.localizedMessage ?: strings.errorTitle) }
                            }
                          },
                          modifier = Modifier.size(40.dp).testTag("delete_my_review_button"),
                        ) {
                          Icon(Icons.Outlined.DeleteOutline, strings.deleteReview, tint = BadgeRed, modifier = Modifier.size(19.dp))
                        }
                      }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                      repeat(myReview.rating.coerceIn(1, 5)) {
                        Icon(Icons.Rounded.Star, null, tint = CrownGold, modifier = Modifier.size(16.dp))
                      }
                      Spacer(modifier = Modifier.width(8.dp))
                      Text(starRatingLabel(myReview.rating), color = colors.textSecondary, style = MaterialTheme.typography.labelMedium)
                    }
                    if (myReview.comment.isNotBlank()) {
                      Spacer(modifier = Modifier.height(6.dp))
                      Text(myReview.comment, color = colors.textPrimary, style = MaterialTheme.typography.bodyMedium)
                    }
                  }
                }
              } else {
                // Rating & Review Composer (0 stars unselected initially, dynamic label, FlowRow chips, counter, full-width button)
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Text(
                    text = if (isEditingMyReview) strings.editReview else strings.addReviewTitle,
                    color = colors.textPrimary,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                  )
                  if (isEditingMyReview) {
                    TextButton(onClick = { isEditingMyReview = false }) {
                      Text(strings.cancelLabel, style = MaterialTheme.typography.labelMedium)
                    }
                  }
                }

                Spacer(modifier = Modifier.height(6.dp))

                Row(
                  modifier = Modifier.fillMaxWidth(),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                  Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                    (1..5).forEach { star ->
                      IconButton(
                        onClick = {
                          haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                          reviewRating = star
                        },
                        modifier = Modifier.size(44.dp).testTag("review_star_$star"),
                      ) {
                        Icon(
                          imageVector = if (star <= reviewRating) Icons.Rounded.Star else Icons.Outlined.StarOutline,
                          contentDescription = "$star",
                          tint = if (star <= reviewRating) CrownGold else colors.textMuted,
                          modifier = Modifier.size(28.dp),
                        )
                      }
                    }
                  }

                  Text(
                    text = starRatingLabel(reviewRating),
                    color = if (reviewRating > 0) CrownGold else colors.textMuted,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                  )
                }

                Spacer(modifier = Modifier.height(8.dp))
                FlowRow(
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                  verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                  feedbackChipOptions.forEach { chip ->
                    val selected = chip in selectedFeedbackChips
                    Box(
                      modifier =
                        Modifier
                          .clip(RoundedCornerShape(12.dp))
                          .background(if (selected) NeonBlueStart else colors.chipInactiveBg)
                          .border(1.dp, if (selected) Color.Transparent else colors.cardBorder, RoundedCornerShape(12.dp))
                          .clickable {
                            selectedFeedbackChips =
                              if (selected) selectedFeedbackChips - chip else selectedFeedbackChips + chip
                          }
                          .padding(horizontal = 12.dp, vertical = 7.dp),
                    ) {
                      Text(
                        text = chip,
                        color = if (selected) Color.White else colors.textPrimary,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                      )
                    }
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
                  if (reviewComment.isEmpty()) {
                    Text(strings.reviewCommentPlaceholder, color = colors.textMuted, style = MaterialTheme.typography.bodyMedium)
                  }
                  BasicTextField(
                    value = reviewComment,
                    onValueChange = { if (it.length <= 300) reviewComment = it },
                    textStyle = MaterialTheme.typography.bodyMedium.copy(color = colors.textPrimary),
                    cursorBrush = SolidColor(NeonBlueEnd),
                    modifier = Modifier.fillMaxSize().testTag("review_comment_input"),
                  )
                }
                Row(
                  modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                  horizontalArrangement = Arrangement.End,
                ) {
                  Text(
                    text = "${reviewComment.length}/300",
                    color = if (reviewComment.length >= 280) CrownGold else colors.textMuted,
                    style = MaterialTheme.typography.labelSmall,
                  )
                }

                Spacer(modifier = Modifier.height(10.dp))
                val canSend = reviewRating in 1..5 && !isSubmittingReview
                Button(
                  onClick = {
                    if (canSend) {
                      isSubmittingReview = true
                      val wasEditing = isEditingMyReview || myReview != null
                      scope.launch {
                        val res = onSubmitReview(group.id, group.name, reviewRating, selectedFeedbackChips.toList(), reviewComment)
                        isSubmittingReview = false
                        res.onSuccess {
                          haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                          isEditingMyReview = false
                          reviewComment = ""
                          selectedFeedbackChips = emptySet()
                          reviewRating = 0
                          onShowMessage(if (wasEditing) strings.reviewUpdatedToast else strings.reviewSubmittedToast)
                        }.onFailure { err ->
                          onShowMessage(err.localizedMessage ?: strings.errorTitle)
                        }
                      }
                    }
                  },
                  enabled = canSend,
                  shape = RoundedCornerShape(14.dp),
                  colors =
                    ButtonDefaults.buttonColors(
                      containerColor = NeonBlueStart,
                      disabledContainerColor = colors.chipInactiveBg,
                    ),
                  modifier = Modifier.fillMaxWidth().height(50.dp).testTag("submit_review_button"),
                ) {
                  if (isSubmittingReview) {
                    CircularProgressIndicator(color = Color.White, modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                  } else {
                    Text(
                      text = if (isEditingMyReview) strings.updateReviewButton else strings.submitReviewButton,
                      color = if (canSend) Color.White else colors.textMuted,
                      style = MaterialTheme.typography.titleSmall,
                      fontWeight = FontWeight.Bold,
                    )
                  }
                }
              }

              Spacer(modifier = Modifier.height(14.dp))
              HorizontalDivider(color = colors.subtleDivider)
              Spacer(modifier = Modifier.height(10.dp))

              // Sort Row + Reviews List
              if (sortedReviews.isEmpty()) {
                Text(
                  text = strings.noReviewsYet,
                  color = colors.textSecondary,
                  style = MaterialTheme.typography.bodySmall,
                  modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                  textAlign = TextAlign.Center,
                )
              } else {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  ReviewSortOption.entries.forEach { opt ->
                    val active = reviewSortOption == opt
                    Box(
                      modifier =
                        Modifier
                          .clip(RoundedCornerShape(10.dp))
                          .background(if (active) NeonBlueStart else colors.chipInactiveBg)
                          .clickable { reviewSortOption = opt }
                          .padding(horizontal = 12.dp, vertical = 6.dp),
                    ) {
                      Text(
                        text = opt.localizedLabel(strings),
                        color = if (active) Color.White else colors.textSecondary,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                      )
                    }
                  }
                }
                Spacer(modifier = Modifier.height(8.dp))

                sortedReviews.take(25).forEach { rev ->
                  val isMine = !currentUid.isNullOrBlank() && rev.reviewerUid == currentUid
                  Column(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
                    Row(
                      modifier = Modifier.fillMaxWidth(),
                      horizontalArrangement = Arrangement.SpaceBetween,
                      verticalAlignment = Alignment.CenterVertically,
                    ) {
                      Row(verticalAlignment = Alignment.CenterVertically) {
                        repeat(rev.rating.coerceIn(1, 5)) {
                          Icon(Icons.Rounded.Star, null, tint = CrownGold, modifier = Modifier.size(15.dp))
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(rev.createdAtLabel, color = colors.textMuted, style = MaterialTheme.typography.labelSmall)
                      }
                      if (!isMine) {
                        IconButton(
                          onClick = {
                            reportingReviewTarget = rev
                            reportReviewReason = ""
                          },
                          modifier = Modifier.size(36.dp),
                        ) {
                          Icon(
                            imageVector = Icons.Outlined.Flag,
                            contentDescription = strings.reportReview,
                            tint = colors.textMuted,
                            modifier = Modifier.size(16.dp),
                          )
                        }
                      }
                    }
                    if (rev.feedbackChips.isNotEmpty()) {
                      Spacer(modifier = Modifier.height(4.dp))
                      FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        rev.feedbackChips.forEach { chip ->
                          Text(
                            text = chip,
                            color = NeonBlueEnd,
                            style = MaterialTheme.typography.labelSmall,
                            modifier =
                              Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(NeonBlueStart.copy(alpha = 0.14f))
                                .padding(horizontal = 8.dp, vertical = 2.dp),
                          )
                        }
                      }
                    }
                    if (rev.comment.isNotBlank()) {
                      Spacer(modifier = Modifier.height(4.dp))
                      Text(rev.comment, color = colors.textPrimary, style = MaterialTheme.typography.bodyMedium)
                    }
                  }
                  HorizontalDivider(color = colors.subtleDivider)
                }
              }
            }
          }

          // Separate small Quick Report: Broken Link action under the Reviews Card
          Row(
            modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
            horizontalArrangement = Arrangement.Center,
          ) {
            TextButton(
              onClick = {
                selectedReason = ReportReason.BROKEN_LINK
                showReportSheet = true
              },
              modifier = Modifier.testTag("quick_broken_link_button"),
            ) {
              Icon(Icons.Rounded.LinkOff, null, tint = BadgeRed, modifier = Modifier.size(16.dp))
              Spacer(modifier = Modifier.width(6.dp))
              Text(
                text = strings.quickBrokenLinkReport,
                color = BadgeRed,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
              )
            }
          }

          // Similar Groups Section
          if (similarGroups.isNotEmpty()) {
            Spacer(modifier = Modifier.height(14.dp))
            Text(
              text = strings.similarGroupsTitle,
              color = colors.textPrimary,
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold,
            )
            Spacer(modifier = Modifier.height(10.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
              items(items = similarGroups, key = { "sim_${it.id}" }) { sim ->
                val simIconKey = sim.customIconKey.ifBlank { categories.firstOrNull { it.id == sim.categoryId }?.iconKey ?: sim.categoryId }
                GlassCard(
                  cornerRadius = 16.dp,
                  modifier = Modifier.width(190.dp).clickable { onSimilarGroupClick(sim) },
                ) {
                  Row(
                    modifier = Modifier.fillMaxWidth().padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                  ) {
                    GroupAvatarArt(iconKey = simIconKey, imageUrl = sim.effectiveCoverUrl, size = 44.dp)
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
                        text = formatPostCount(sim.memberCount, sim.type, language, strings),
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
  }

  // Open in WhatsApp / Telegram Confirmation Bottom Sheet (with Safety Rules)
  if (showJoinConfirmSheet) {
    ModalBottomSheet(
      onDismissRequest = { showJoinConfirmSheet = false },
      containerColor = colors.surfaceElevated,
      contentColor = colors.textPrimary,
    ) {
      Column(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 12.dp),
      ) {
        val sheetOpenLabel =
          if (group.type == PostType.CHANNEL) {
            if (group.platform == GroupPlatform.WHATSAPP) strings.openChannelInWhatsApp else strings.openChannelInTelegram
          } else {
            if (group.platform == GroupPlatform.WHATSAPP) strings.openInWhatsApp else strings.openInTelegram
          }
        Row(verticalAlignment = Alignment.CenterVertically) {
          if (group.platform == GroupPlatform.WHATSAPP) {
            WhatsAppBadgeIcon(size = 30.dp)
          } else {
            TelegramBadgeIcon(size = 30.dp)
          }
          Spacer(modifier = Modifier.width(10.dp))
          Text(
            text = sheetOpenLabel,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
          )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(strings.confirmJoinMessage, color = colors.textSecondary, style = MaterialTheme.typography.bodySmall)
        Spacer(modifier = Modifier.height(6.dp))
        Text(
          text = group.inviteUrl,
          color = NeonBlueEnd,
          style = MaterialTheme.typography.bodyMedium,
          maxLines = 2,
          overflow = TextOverflow.Ellipsis,
          modifier =
            Modifier
              .fillMaxWidth()
              .clip(RoundedCornerShape(12.dp))
              .background(colors.inputBg)
              .padding(10.dp),
        )

        if (safeLinkCheckEnabled) {
          Spacer(modifier = Modifier.height(14.dp))
          Text(strings.safetyChecklistTitle, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
          Spacer(modifier = Modifier.height(8.dp))
          Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            SafetyRuleLine(strings.safetyChecklistRule1)
            SafetyRuleLine(strings.safetyChecklistRule2)
            SafetyRuleLine(strings.safetyChecklistRule3)
          }
        }

        Spacer(modifier = Modifier.height(18.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
          OutlinedButton(
            onClick = {
              copyInviteLink()
              showJoinConfirmSheet = false
            },
            modifier = Modifier.weight(1f).height(48.dp),
          ) {
            Icon(Icons.Rounded.ContentCopy, null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(strings.copyLinkLabel, maxLines = 1, overflow = TextOverflow.Ellipsis)
          }
          Button(
            onClick = {
              showJoinConfirmSheet = false
              openInviteLink()
            },
            colors =
              ButtonDefaults.buttonColors(
                containerColor = if (group.platform == GroupPlatform.WHATSAPP) WhatsAppGreen else NeonBlueStart,
              ),
            modifier = Modifier.weight(1f).height(48.dp),
          ) {
            Text(
              text = sheetOpenLabel,
              color = Color.White,
              fontWeight = FontWeight.Bold,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
        }
        Spacer(modifier = Modifier.height(20.dp))
      }
    }
  }

  // Report Review Dialog
  if (reportingReviewTarget != null) {
    val target = reportingReviewTarget!!
    AlertDialog(
      onDismissRequest = { reportingReviewTarget = null },
      containerColor = colors.surfaceElevated,
      titleContentColor = colors.textPrimary,
      textContentColor = colors.textPrimary,
      title = { Text(strings.reportReview, fontWeight = FontWeight.Bold) },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Text(strings.reportReviewConfirmPrompt, color = colors.textSecondary, style = MaterialTheme.typography.bodyMedium)
          Box(
            modifier =
              Modifier
                .fillMaxWidth()
                .height(80.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(colors.inputBg)
                .border(1.dp, colors.cardBorder, RoundedCornerShape(12.dp))
                .padding(10.dp),
          ) {
            if (reportReviewReason.isEmpty()) {
              Text(strings.reportNotePlaceholder, color = colors.textMuted, style = MaterialTheme.typography.bodySmall)
            }
            BasicTextField(
              value = reportReviewReason,
              onValueChange = { if (it.length <= 300) reportReviewReason = it },
              textStyle = MaterialTheme.typography.bodyMedium.copy(color = colors.textPrimary),
              cursorBrush = SolidColor(NeonBlueEnd),
              modifier = Modifier.fillMaxSize(),
            )
          }
        }
      },
      confirmButton = {
        Button(
          onClick = {
            reportingReviewTarget = null
            scope.launch {
              onReportReview(target, group.name, reportReviewReason)
                .onSuccess { onShowMessage(strings.reviewReportedToast) }
                .onFailure { err ->
                  val msg = if (err is DuplicateReportException) strings.reportDuplicateError else (err.localizedMessage ?: strings.errorTitle)
                  onShowMessage(msg)
                }
            }
          },
          colors = ButtonDefaults.buttonColors(containerColor = BadgeRed),
        ) {
          Text(strings.submitReportButton, color = Color.White, fontWeight = FontWeight.Bold)
        }
      },
      dismissButton = {
        TextButton(onClick = { reportingReviewTarget = null }) { Text(strings.cancelLabel) }
      },
    )
  }

  // QR Code Dialog with Save PNG & Share QR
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
          Spacer(modifier = Modifier.height(12.dp))
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(
              onClick = {
                scope.launch {
                  MediaAndQrUtils.saveQrToGallery(context, group.inviteUrl, group.name)
                    .onSuccess { onShowMessage(strings.qrSavedToast) }
                    .onFailure { onShowMessage(it.localizedMessage ?: strings.errorTitle) }
                }
              },
              modifier = Modifier.weight(1f).height(44.dp),
            ) {
              Icon(Icons.Rounded.Download, null, tint = NeonBlueEnd, modifier = Modifier.size(16.dp))
              Spacer(modifier = Modifier.width(4.dp))
              Text(strings.saveQrButton, color = NeonBlueEnd, style = MaterialTheme.typography.labelSmall, maxLines = 1)
            }
            OutlinedButton(
              onClick = {
                scope.launch {
                  MediaAndQrUtils.shareQrImage(context, group.inviteUrl, group.name, strings.shareQrButton)
                }
              },
              modifier = Modifier.weight(1f).height(44.dp),
            ) {
              Icon(Icons.Rounded.Share, null, tint = PurpleAccentEnd, modifier = Modifier.size(16.dp))
              Spacer(modifier = Modifier.width(4.dp))
              Text(strings.shareQrButton, color = PurpleAccentEnd, style = MaterialTheme.typography.labelSmall, maxLines = 1)
            }
          }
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
            onValueChange = { if (it.length <= 500) reportNote = it },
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
private fun AiActionPill(
  label: String,
  onClick: () -> Unit,
) {
  val colors = LocalGroupHubColors.current
  Box(
    modifier =
      Modifier
        .clip(RoundedCornerShape(12.dp))
        .background(colors.chipInactiveBg)
        .border(1.dp, NeonBlueEnd.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
        .clickable(onClick = onClick)
        .padding(horizontal = 12.dp, vertical = 7.dp),
  ) {
    Text(
      text = label,
      color = NeonBlueEnd,
      style = MaterialTheme.typography.labelMedium,
      fontWeight = FontWeight.SemiBold,
    )
  }
}

@Composable
private fun SafetyRuleLine(text: String) {
  val colors = LocalGroupHubColors.current
  Row(verticalAlignment = Alignment.Top) {
    Icon(Icons.Rounded.CheckCircle, null, tint = WhatsAppGreen, modifier = Modifier.size(18.dp).padding(top = 2.dp))
    Spacer(modifier = Modifier.width(8.dp))
    Text(text, color = colors.textPrimary, style = MaterialTheme.typography.bodyMedium)
  }
}

@Composable
private fun HeroCircleButton(
  icon: ImageVector,
  contentDescription: String,
  testTag: String,
  onClick: () -> Unit,
) {
  val colors = LocalGroupHubColors.current
  Box(
    modifier =
      Modifier
        .size(44.dp)
        .clip(CircleShape)
        .background(colors.chipInactiveBg)
        .border(1.dp, colors.cardBorder, CircleShape)
        .clickable(onClick = onClick)
        .testTag(testTag),
    contentAlignment = Alignment.Center,
  ) {
    Icon(icon, contentDescription, tint = colors.textPrimary, modifier = Modifier.size(20.dp))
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
