package com.example.ui.components

import android.content.ClipboardManager
import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ContentPaste
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.i18n.AppLanguage
import com.example.i18n.AppStrings
import com.example.model.AutoPublishOutcome
import com.example.model.CategoryItem
import com.example.model.GroupPlatform
import com.example.model.PostType
import com.example.model.SharedLinkPayload
import com.example.ui.theme.BadgeRed
import com.example.ui.theme.CrownGold
import com.example.ui.theme.LocalGroupHubColors
import com.example.ui.theme.NeonBlueEnd
import com.example.ui.theme.NeonBlueStart
import com.example.ui.theme.PurpleAccentEnd
import com.example.ui.theme.PurpleAccentStart
import com.example.ui.theme.WhatsAppGreen
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AiInstantPublishSheet(
  initialPayload: SharedLinkPayload?,
  autoTriggerOnOpen: Boolean = false,
  autoPublishStep: Int,
  categories: List<CategoryItem>,
  language: AppLanguage,
  strings: AppStrings,
  onDismiss: () -> Unit,
  onAutoPublish: suspend (rawInput: String, preferredTitle: String, preferredType: PostType?) -> AutoPublishOutcome,
  onOpenGroupDetails: (groupId: String) -> Unit,
  onOpenFullEditor: (inviteUrl: String) -> Unit,
  onOpenMyPosts: () -> Unit,
) {
  val colors = LocalGroupHubColors.current
  val context = LocalContext.current
  val haptics = LocalHapticFeedback.current
  val scope = rememberCoroutineScope()

  var rawUrlInput by remember(initialPayload) { mutableStateOf(initialPayload?.inviteUrl.orEmpty()) }
  var titleInput by remember(initialPayload) { mutableStateOf(initialPayload?.suggestedTitle.orEmpty()) }
  var preferredType by remember(initialPayload) { mutableStateOf<PostType?>(null) }
  var isRunning by remember { mutableStateOf(false) }
  var outcome by remember(initialPayload) { mutableStateOf<AutoPublishOutcome?>(null) }

  fun launchPipeline() {
    if (isRunning || rawUrlInput.isBlank()) return
    isRunning = true
    outcome = null
    scope.launch {
      val result = onAutoPublish(rawUrlInput.trim(), titleInput.trim(), preferredType)
      isRunning = false
      outcome = result
      if (result is AutoPublishOutcome.PublishedImmediately) {
        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
      }
    }
  }

  LaunchedEffect(initialPayload, autoTriggerOnOpen) {
    if (autoTriggerOnOpen && initialPayload != null && initialPayload.inviteUrl.isNotBlank()) {
      launchPipeline()
    }
  }

  ModalBottomSheet(
    onDismissRequest = { if (!isRunning) onDismiss() },
    containerColor = colors.surfaceElevated,
    contentColor = colors.textPrimary,
  ) {
    Column(
      modifier =
        Modifier
          .fillMaxWidth()
          .verticalScroll(rememberScrollState())
          .padding(horizontal = 20.dp, vertical = 8.dp),
    ) {
      // Header
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Box(
          modifier =
            Modifier
              .size(42.dp)
              .clip(RoundedCornerShape(13.dp))
              .background(Brush.linearGradient(listOf(NeonBlueStart, PurpleAccentEnd))),
          contentAlignment = Alignment.Center,
        ) {
          Icon(Icons.Rounded.Bolt, null, tint = Color.White, modifier = Modifier.size(24.dp))
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = strings.instantShareTitle,
            color = colors.textPrimary,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.ExtraBold,
          )
          Text(
            text = strings.instantShareSubtitle,
            color = colors.textSecondary,
            style = MaterialTheme.typography.bodySmall,
          )
        }
      }

      Spacer(modifier = Modifier.height(14.dp))

      // Link Input + Clipboard Paste Button
      Text(
        text = strings.inviteUrlLabel,
        color = colors.textPrimary,
        style = MaterialTheme.typography.labelLarge,
        fontWeight = FontWeight.SemiBold,
      )
      Spacer(modifier = Modifier.height(6.dp))
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Box(
          modifier =
            Modifier
              .weight(1f)
              .height(50.dp)
              .clip(RoundedCornerShape(14.dp))
              .background(colors.inputBg)
              .border(1.dp, colors.cardBorder, RoundedCornerShape(14.dp))
              .padding(horizontal = 12.dp),
          contentAlignment = Alignment.CenterStart,
        ) {
          if (rawUrlInput.isEmpty()) {
            Text(
              text = strings.inviteUrlPlaceholder,
              color = colors.textMuted,
              style = MaterialTheme.typography.bodyMedium,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
          BasicTextField(
            value = rawUrlInput,
            onValueChange = {
              rawUrlInput = it
              outcome = null
            },
            enabled = !isRunning,
            singleLine = true,
            textStyle = MaterialTheme.typography.bodyMedium.copy(color = colors.textPrimary),
            cursorBrush = SolidColor(NeonBlueEnd),
            modifier = Modifier.fillMaxWidth().testTag("instant_share_url_input"),
          )
        }
        Button(
          onClick = {
            val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
            val clipText = cm?.primaryClip?.getItemAt(0)?.coerceToText(context)?.toString()?.trim().orEmpty()
            if (clipText.isNotEmpty()) {
              rawUrlInput = clipText
              outcome = null
              haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            }
          },
          enabled = !isRunning,
          colors = ButtonDefaults.buttonColors(containerColor = NeonBlueStart),
          shape = RoundedCornerShape(14.dp),
          contentPadding = PaddingValues(horizontal = 12.dp),
          modifier = Modifier.height(50.dp).testTag("instant_share_paste_button"),
        ) {
          Icon(Icons.Rounded.ContentPaste, strings.pasteFromClipboard, tint = Color.White, modifier = Modifier.size(18.dp))
        }
      }

      Spacer(modifier = Modifier.height(10.dp))

      // Optional Title Input
      Box(
        modifier =
          Modifier
            .fillMaxWidth()
            .height(48.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(colors.inputBg)
            .border(1.dp, colors.cardBorder, RoundedCornerShape(14.dp))
            .padding(horizontal = 12.dp),
        contentAlignment = Alignment.CenterStart,
      ) {
        if (titleInput.isEmpty()) {
          Text(
            text = "${strings.groupNamePlaceholder}",
            color = colors.textMuted,
            style = MaterialTheme.typography.bodyMedium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
        BasicTextField(
          value = titleInput,
          onValueChange = { if (it.length <= 100) titleInput = it },
          enabled = !isRunning,
          singleLine = true,
          textStyle = MaterialTheme.typography.bodyMedium.copy(color = colors.textPrimary),
          cursorBrush = SolidColor(NeonBlueEnd),
          modifier = Modifier.fillMaxWidth().testTag("instant_share_title_input"),
        )
      }

      Spacer(modifier = Modifier.height(10.dp))

      // Optional Post Type Selector (Auto / Group / Channel)
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        TypeOverrideChip(
          label = strings.filterAll,
          selected = preferredType == null,
          enabled = !isRunning,
          onClick = { preferredType = null },
          modifier = Modifier.weight(1f),
        )
        TypeOverrideChip(
          label = strings.postTypeGroup,
          selected = preferredType == PostType.GROUP,
          enabled = !isRunning,
          onClick = { preferredType = PostType.GROUP },
          modifier = Modifier.weight(1f),
        )
        TypeOverrideChip(
          label = strings.postTypeChannel,
          selected = preferredType == PostType.CHANNEL,
          enabled = !isRunning,
          onClick = { preferredType = PostType.CHANNEL },
          modifier = Modifier.weight(1f),
        )
      }

      Spacer(modifier = Modifier.height(14.dp))

      // 4-Step Live Pipeline Progress
      if (isRunning || autoPublishStep > 0) {
        GlassCard(cornerRadius = 16.dp, modifier = Modifier.fillMaxWidth()) {
          Column(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            val steps =
              listOf(
                1 to strings.aiStepValidatingLink,
                2 to strings.aiStepImportingMeta,
                3 to strings.aiStepSafetyAudit,
                4 to strings.aiStepPublishing,
              )
            steps.forEach { (stepNumber, label) ->
              val isDone = autoPublishStep > stepNumber
              val isActive = autoPublishStep == stepNumber
              Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                  modifier = Modifier.size(22.dp),
                  contentAlignment = Alignment.Center,
                ) {
                  when {
                    isDone -> Icon(Icons.Rounded.CheckCircle, null, tint = WhatsAppGreen, modifier = Modifier.size(20.dp))
                    isActive -> CircularProgressIndicator(color = NeonBlueEnd, modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                    else ->
                      Box(
                        modifier =
                          Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(colors.cardBorder),
                      )
                  }
                }
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                  text = label,
                  color =
                    when {
                      isDone -> WhatsAppGreen
                      isActive -> colors.textPrimary
                      else -> colors.textMuted
                    },
                  style = MaterialTheme.typography.bodyMedium,
                  fontWeight = if (isActive || isDone) FontWeight.Bold else FontWeight.Normal,
                )
              }
            }
          }
        }
        Spacer(modifier = Modifier.height(12.dp))
      }

      // Outcome Card
      val currentOutcome = outcome
      if (currentOutcome != null && !isRunning) {
        when (currentOutcome) {
          is AutoPublishOutcome.PublishedImmediately -> {
            val catLabel = categories.firstOrNull { it.id == currentOutcome.categoryId }?.localizedName(language) ?: currentOutcome.categoryId
            Box(
              modifier =
                Modifier
                  .fillMaxWidth()
                  .clip(RoundedCornerShape(18.dp))
                  .background(WhatsAppGreen.copy(alpha = 0.14f))
                  .border(1.dp, WhatsAppGreen.copy(alpha = 0.5f), RoundedCornerShape(18.dp))
                  .padding(14.dp)
                  .testTag("instant_share_success_card"),
            ) {
              Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Icon(Icons.Rounded.VerifiedUser, null, tint = WhatsAppGreen, modifier = Modifier.size(22.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                      text = strings.autoPublishedSuccessTitle,
                      color = WhatsAppGreen,
                      style = MaterialTheme.typography.titleSmall,
                      fontWeight = FontWeight.ExtraBold,
                    )
                  }
                  Text(
                    text = "${currentOutcome.safetyScore}%",
                    color = WhatsAppGreen,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.ExtraBold,
                  )
                }

                Spacer(modifier = Modifier.height(10.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                  CategoryIcon3D(iconKey = currentOutcome.categoryId, size = 34.dp)
                  Spacer(modifier = Modifier.width(10.dp))
                  Column(modifier = Modifier.weight(1f)) {
                    Text(
                      text = currentOutcome.name,
                      color = colors.textPrimary,
                      style = MaterialTheme.typography.titleMedium,
                      fontWeight = FontWeight.Bold,
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis,
                    )
                    Row(
                      verticalAlignment = Alignment.CenterVertically,
                      horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                      PostTypeBadgePill(type = currentOutcome.postType, strings = strings)
                      if (currentOutcome.platform == GroupPlatform.WHATSAPP) {
                        WhatsAppBadgeIcon(size = 16.dp)
                      } else {
                        TelegramBadgeIcon(size = 16.dp)
                      }
                      Text(
                        text = catLabel,
                        color = colors.textSecondary,
                        style = MaterialTheme.typography.labelSmall,
                      )
                    }
                  }
                }
                if (currentOutcome.shortDescription.isNotBlank()) {
                  Spacer(modifier = Modifier.height(8.dp))
                  Text(
                    text = currentOutcome.shortDescription,
                    color = colors.textSecondary,
                    style = MaterialTheme.typography.bodySmall,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                  )
                }

                Spacer(modifier = Modifier.height(12.dp))
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                  Button(
                    onClick = { onOpenGroupDetails(currentOutcome.groupId) },
                    colors = ButtonDefaults.buttonColors(containerColor = WhatsAppGreen),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f).height(48.dp).testTag("instant_share_view_post_button"),
                  ) {
                    Icon(Icons.AutoMirrored.Rounded.OpenInNew, null, tint = Color.White, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(strings.autoPublishedOpenPost, color = Color.White, fontWeight = FontWeight.Bold, maxLines = 1)
                  }
                  OutlinedButton(
                    onClick = { onOpenFullEditor(rawUrlInput.trim()) },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.height(48.dp),
                  ) {
                    Icon(Icons.Rounded.Edit, null, tint = NeonBlueEnd, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(strings.autoPublishedEditFull, color = NeonBlueEnd, fontWeight = FontWeight.SemiBold, maxLines = 1)
                  }
                }
              }
            }
          }

          is AutoPublishOutcome.AlreadyExists -> {
            Box(
              modifier =
                Modifier
                  .fillMaxWidth()
                  .clip(RoundedCornerShape(16.dp))
                  .background(NeonBlueStart.copy(alpha = 0.14f))
                  .border(1.dp, NeonBlueEnd.copy(alpha = 0.45f), RoundedCornerShape(16.dp))
                  .padding(14.dp),
            ) {
              Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                  text = strings.duplicateFoundNotice,
                  color = NeonBlueEnd,
                  style = MaterialTheme.typography.titleSmall,
                  fontWeight = FontWeight.Bold,
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                  text = currentOutcome.existingGroup.name,
                  color = colors.textPrimary,
                  style = MaterialTheme.typography.bodyLarge,
                  fontWeight = FontWeight.SemiBold,
                )
                Spacer(modifier = Modifier.height(10.dp))
                Button(
                  onClick = { onOpenGroupDetails(currentOutcome.existingGroup.id) },
                  colors = ButtonDefaults.buttonColors(containerColor = NeonBlueStart),
                  shape = RoundedCornerShape(12.dp),
                  modifier = Modifier.fillMaxWidth().height(48.dp).testTag("instant_share_open_existing_button"),
                ) {
                  Text(strings.openExistingPost, color = Color.White, fontWeight = FontWeight.Bold)
                }
              }
            }
          }

          is AutoPublishOutcome.QueuedForReview -> {
            Box(
              modifier =
                Modifier
                  .fillMaxWidth()
                  .clip(RoundedCornerShape(16.dp))
                  .background(CrownGold.copy(alpha = 0.14f))
                  .border(1.dp, CrownGold.copy(alpha = 0.5f), RoundedCornerShape(16.dp))
                  .padding(14.dp),
            ) {
              Column(modifier = Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                  Icon(Icons.Rounded.WarningAmber, null, tint = CrownGold, modifier = Modifier.size(20.dp))
                  Spacer(modifier = Modifier.width(8.dp))
                  Text(
                    text = "${strings.queuedForReviewNotice} (${currentOutcome.safetyScore}%)",
                    color = CrownGold,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                  )
                }
                if (currentOutcome.warnings.isNotEmpty()) {
                  Spacer(modifier = Modifier.height(6.dp))
                  currentOutcome.warnings.forEach { warning ->
                    Text("• $warning", color = colors.textSecondary, style = MaterialTheme.typography.bodySmall)
                  }
                }
                Spacer(modifier = Modifier.height(10.dp))
                Button(
                  onClick = onOpenMyPosts,
                  colors = ButtonDefaults.buttonColors(containerColor = NeonBlueStart),
                  shape = RoundedCornerShape(12.dp),
                  modifier = Modifier.fillMaxWidth().height(48.dp),
                ) {
                  Text(strings.myPostsTitle, color = Color.White, fontWeight = FontWeight.Bold)
                }
              }
            }
          }

          is AutoPublishOutcome.InvalidOrFailed -> {
            Box(
              modifier =
                Modifier
                  .fillMaxWidth()
                  .clip(RoundedCornerShape(16.dp))
                  .background(BadgeRed.copy(alpha = 0.14f))
                  .border(1.dp, BadgeRed.copy(alpha = 0.45f), RoundedCornerShape(16.dp))
                  .padding(14.dp),
            ) {
              Column(modifier = Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                  Icon(Icons.Rounded.ErrorOutline, null, tint = BadgeRed, modifier = Modifier.size(20.dp))
                  Spacer(modifier = Modifier.width(8.dp))
                  Text(
                    text = currentOutcome.message,
                    color = BadgeRed,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                  )
                }
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedButton(
                  onClick = { onOpenFullEditor(rawUrlInput.trim()) },
                  shape = RoundedCornerShape(12.dp),
                  modifier = Modifier.fillMaxWidth().height(48.dp),
                ) {
                  Text(strings.autoPublishedEditFull, color = NeonBlueEnd, fontWeight = FontWeight.Bold)
                }
              }
            }
          }
        }
        Spacer(modifier = Modifier.height(14.dp))
      }

      // Action Buttons (hide main submit once published or found duplicate, allow retry otherwise)
      if (currentOutcome !is AutoPublishOutcome.PublishedImmediately && currentOutcome !is AutoPublishOutcome.AlreadyExists) {
        NeonGradientButton(
          text = if (isRunning) strings.loadingLabel else strings.instantShareButton,
          enabled = !isRunning && rawUrlInput.isNotBlank(),
          gradientColors = listOf(NeonBlueEnd, NeonBlueStart, PurpleAccentStart, PurpleAccentEnd),
          onClick = ::launchPipeline,
          modifier = Modifier.testTag("instant_share_submit_button"),
          leadingContent = {
            Icon(Icons.Rounded.AutoAwesome, null, tint = Color.White, modifier = Modifier.size(20.dp))
          },
        )
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedButton(
          onClick = { onOpenFullEditor(rawUrlInput.trim()) },
          enabled = !isRunning,
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier.fillMaxWidth().height(48.dp).testTag("instant_share_full_editor_button"),
        ) {
          Text(strings.autoPublishedEditFull, color = colors.textPrimary, fontWeight = FontWeight.SemiBold)
        }
      }
      Spacer(modifier = Modifier.height(20.dp))
    }
  }
}

@Composable
private fun TypeOverrideChip(
  label: String,
  selected: Boolean,
  enabled: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val colors = LocalGroupHubColors.current
  Box(
    modifier =
      modifier
        .height(48.dp)
        .clip(RoundedCornerShape(12.dp))
        .background(if (selected) NeonBlueStart else colors.chipInactiveBg)
        .border(1.dp, if (selected) Color.Transparent else colors.cardBorder, RoundedCornerShape(12.dp))
        .clickable(enabled = enabled, onClick = onClick)
        .padding(horizontal = 8.dp),
    contentAlignment = Alignment.Center,
  ) {
    Text(
      text = label,
      color = if (selected) Color.White else colors.textPrimary,
      style = MaterialTheme.typography.labelMedium,
      fontWeight = FontWeight.Bold,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
    )
  }
}
