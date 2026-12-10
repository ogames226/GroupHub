package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.i18n.AppLanguage
import com.example.i18n.AppStrings
import com.example.model.GroupCategory
import com.example.model.GroupPlatform
import com.example.ui.GroupHubViewModel
import com.example.ui.components.NeonGradientButton
import com.example.ui.components.PeoplePlusIcon3D
import com.example.ui.components.TelegramBadgeIcon
import com.example.ui.components.WhatsAppBadgeIcon
import com.example.ui.theme.BadgeRed
import com.example.ui.theme.LocalGroupHubColors
import com.example.ui.theme.NeonBlueEnd
import com.example.ui.theme.NeonBlueStart
import com.example.ui.theme.PurpleAccentEnd
import com.example.ui.theme.PurpleAccentStart

@Composable
fun PublishGroupScreen(
  language: AppLanguage,
  strings: AppStrings,
  onBack: () -> Unit,
  onPublish: (
    name: String,
    description: String,
    platform: GroupPlatform,
    category: GroupCategory,
    inviteUrl: String,
    customImageUri: String?,
    groupLanguage: String,
  ) -> Unit,
  modifier: Modifier = Modifier,
) {
  val colors = LocalGroupHubColors.current
  var groupName by remember { mutableStateOf("") }
  var description by remember { mutableStateOf("") }
  var inviteUrl by remember { mutableStateOf("") }
  var platform by remember { mutableStateOf(GroupPlatform.TELEGRAM) }
  var category by remember { mutableStateOf(GroupCategory.APPS) }
  var selectedImageUri by remember { mutableStateOf<String?>(null) }
  var nameError by remember { mutableStateOf<String?>(null) }
  var inviteError by remember { mutableStateOf<String?>(null) }

  // Zero-permission Android Photo Picker
  val photoPickerLauncher =
    rememberLauncherForActivityResult(
      contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
      if (uri != null) {
        selectedImageUri = uri.toString()
      }
    }

  fun validateAndSubmit() {
    var valid = true
    if (groupName.trim().isEmpty()) {
      nameError = strings.errorNameRequired
      valid = false
    } else {
      nameError = null
    }

    if (!GroupHubViewModel.isValidInviteUrl(inviteUrl)) {
      inviteError = strings.errorInviteInvalid
      valid = false
    } else {
      inviteError = null
    }

    if (valid) {
      onPublish(
        groupName.trim(),
        description.trim(),
        platform,
        category,
        GroupHubViewModel.normalizeInviteUrl(inviteUrl),
        selectedImageUri,
        language.nativeLabel,
      )
    }
  }

  Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    Column(
      modifier =
        Modifier
          .fillMaxSize()
          .widthIn(max = 600.dp)
          .statusBarsPadding()
          .navigationBarsPadding()
          .verticalScroll(rememberScrollState())
          .padding(horizontal = 16.dp),
    ) {
      Spacer(modifier = Modifier.height(8.dp))

      // Top Header with Back Button & Title
      Box(modifier = Modifier.fillMaxWidth().height(48.dp)) {
        IconButton(
          onClick = onBack,
          modifier = Modifier.align(Alignment.CenterStart).size(48.dp).testTag("publish_back_button"),
        ) {
          Icon(
            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
            contentDescription = strings.backContentDesc,
            tint = colors.textPrimary,
          )
        }
        Text(
          text = strings.publishTitle,
          color = colors.textPrimary,
          style = MaterialTheme.typography.titleLarge,
          fontWeight = FontWeight.Bold,
          modifier = Modifier.align(Alignment.Center),
        )
      }

      Spacer(modifier = Modifier.height(14.dp))

      // Dashed Image Upload Card
      val uploadShape = RoundedCornerShape(22.dp)
      Box(
        modifier =
          Modifier
            .fillMaxWidth()
            .height(150.dp)
            .clip(uploadShape)
            .background(colors.surfaceGlass)
            .clickable {
              photoPickerLauncher.launch(
                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
              )
            }
            .testTag("publish_photo_picker"),
        contentAlignment = Alignment.Center,
      ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
          val strokeWidth = 1.6.dp.toPx()
          drawRoundRect(
            color = colors.textMuted.copy(alpha = 0.55f),
            cornerRadius = CornerRadius(22.dp.toPx(), 22.dp.toPx()),
            style =
              Stroke(
                width = strokeWidth,
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(18f, 14f), 0f),
              ),
          )
        }
        if (selectedImageUri != null) {
          AsyncImage(
            model = selectedImageUri,
            contentDescription = strings.addGroupPhotoTitle,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize().clip(uploadShape),
          )
          Box(
            modifier =
              Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .background(Color.Black.copy(alpha = 0.55f))
                .padding(vertical = 8.dp),
            contentAlignment = Alignment.Center,
          ) {
            Text(
              text = strings.photoSelectedLabel,
              color = Color.White,
              style = MaterialTheme.typography.labelMedium,
            )
          }
        } else {
          Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(16.dp),
          ) {
            PeoplePlusIcon3D(size = 48.dp)
            Spacer(modifier = Modifier.height(10.dp))
            Text(
              text = strings.addGroupPhotoTitle,
              color = colors.textPrimary,
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold,
              textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
              text = strings.addGroupPhotoSubtitle,
              color = colors.textSecondary,
              style = MaterialTheme.typography.bodyMedium,
              textAlign = TextAlign.Center,
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(18.dp))

      // Group Name Input
      Text(
        text = strings.groupNameLabel,
        color = colors.textPrimary,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.SemiBold,
      )
      Spacer(modifier = Modifier.height(8.dp))
      GlassInputBox(
        value = groupName,
        onValueChange = {
          groupName = it
          if (nameError != null) nameError = null
        },
        placeholder = strings.groupNamePlaceholder,
        singleLine = true,
        showTrailingChevron = true,
        testTag = "publish_name_input",
      )
      if (nameError != null) {
        Spacer(modifier = Modifier.height(4.dp))
        Text(
          text = nameError!!,
          color = BadgeRed,
          style = MaterialTheme.typography.labelMedium,
        )
      }

      Spacer(modifier = Modifier.height(16.dp))

      // Description Textarea (optional)
      Text(
        text = strings.descriptionOptionalLabel,
        color = colors.textPrimary,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.SemiBold,
      )
      Spacer(modifier = Modifier.height(8.dp))
      GlassInputBox(
        value = description,
        onValueChange = { description = it },
        placeholder = strings.descriptionPlaceholder,
        singleLine = false,
        minHeightDp = 96,
        showTrailingChevron = false,
        testTag = "publish_description_input",
      )

      Spacer(modifier = Modifier.height(16.dp))

      // Platform Selector
      Text(
        text = strings.platformLabel,
        color = colors.textPrimary,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.SemiBold,
      )
      Spacer(modifier = Modifier.height(8.dp))
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        PlatformChoiceChip(
          label = strings.filterWhatsApp,
          selected = platform == GroupPlatform.WHATSAPP,
          icon = { WhatsAppBadgeIcon(size = 20.dp) },
          onClick = { platform = GroupPlatform.WHATSAPP },
          modifier = Modifier.weight(1f).testTag("publish_platform_whatsapp"),
        )
        PlatformChoiceChip(
          label = strings.filterTelegram,
          selected = platform == GroupPlatform.TELEGRAM,
          icon = { TelegramBadgeIcon(size = 20.dp) },
          onClick = { platform = GroupPlatform.TELEGRAM },
          modifier = Modifier.weight(1f).testTag("publish_platform_telegram"),
        )
      }

      Spacer(modifier = Modifier.height(16.dp))

      // Category Selector
      Text(
        text = strings.categoryLabel,
        color = colors.textPrimary,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.SemiBold,
      )
      Spacer(modifier = Modifier.height(8.dp))
      LazyRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        contentPadding = PaddingValues(vertical = 2.dp),
      ) {
        items(GroupCategory.entries) { item ->
          val selected = category == item
          val shape = RoundedCornerShape(14.dp)
          Box(
            modifier =
              Modifier
                .clip(shape)
                .background(
                  if (selected) {
                    Brush.horizontalGradient(listOf(NeonBlueStart, PurpleAccentStart))
                  } else {
                    Brush.horizontalGradient(listOf(colors.chipInactiveBg, colors.chipInactiveBg))
                  }
                )
                .border(1.dp, if (selected) Color.Transparent else colors.cardBorder, shape)
                .clickable { category = item }
                .padding(horizontal = 14.dp, vertical = 10.dp)
                .testTag("publish_cat_${item.id}"),
          ) {
            Text(
              text = item.localizedLabel(strings),
              color = if (selected) Color.White else colors.textPrimary,
              style = MaterialTheme.typography.labelLarge,
              fontWeight = FontWeight.SemiBold,
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(16.dp))

      // Invite Link Input with WhatsApp / Telegram Validation
      Text(
        text = strings.inviteUrlLabel,
        color = colors.textPrimary,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.SemiBold,
      )
      Spacer(modifier = Modifier.height(8.dp))
      GlassInputBox(
        value = inviteUrl,
        onValueChange = {
          inviteUrl = it
          if (inviteError != null) inviteError = null
        },
        placeholder = strings.inviteUrlPlaceholder,
        singleLine = true,
        showTrailingChevron = false,
        testTag = "publish_invite_input",
      )
      if (inviteError != null) {
        Spacer(modifier = Modifier.height(4.dp))
        Text(
          text = inviteError!!,
          color = BadgeRed,
          style = MaterialTheme.typography.labelMedium,
        )
      }

      Spacer(modifier = Modifier.height(22.dp))

      // Full-Width Blue-to-Purple Gradient Submit Button
      NeonGradientButton(
        text = strings.createGroupButton,
        gradientColors = listOf(NeonBlueEnd, NeonBlueStart, PurpleAccentStart, PurpleAccentEnd),
        onClick = ::validateAndSubmit,
        modifier = Modifier.testTag("publish_submit_button"),
      )

      Spacer(modifier = Modifier.height(28.dp))
    }
  }
}

@Composable
private fun GlassInputBox(
  value: String,
  onValueChange: (String) -> Unit,
  placeholder: String,
  singleLine: Boolean,
  showTrailingChevron: Boolean,
  testTag: String,
  minHeightDp: Int = 54,
) {
  val colors = LocalGroupHubColors.current
  val shape = RoundedCornerShape(16.dp)
  Box(
    modifier =
      Modifier
        .fillMaxWidth()
        .height(if (singleLine) minHeightDp.dp else minHeightDp.dp)
        .clip(shape)
        .background(colors.inputBg)
        .border(1.dp, colors.cardBorder, shape)
        .padding(horizontal = 14.dp, vertical = 14.dp),
    contentAlignment = if (singleLine) Alignment.CenterStart else Alignment.TopStart,
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = if (singleLine) Alignment.CenterVertically else Alignment.Top,
    ) {
      Box(modifier = Modifier.weight(1f)) {
        if (value.isEmpty()) {
          Text(
            text = placeholder,
            color = colors.textMuted,
            style = MaterialTheme.typography.bodyLarge,
          )
        }
        BasicTextField(
          value = value,
          onValueChange = onValueChange,
          singleLine = singleLine,
          textStyle = MaterialTheme.typography.bodyLarge.copy(color = colors.textPrimary),
          cursorBrush = SolidColor(NeonBlueEnd),
          modifier = Modifier.fillMaxWidth().testTag(testTag),
        )
      }
      if (showTrailingChevron) {
        Icon(
          imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
          contentDescription = null,
          tint = colors.textMuted,
          modifier = Modifier.size(20.dp),
        )
      }
    }
  }
}

@Composable
private fun PlatformChoiceChip(
  label: String,
  selected: Boolean,
  icon: @Composable () -> Unit,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val colors = LocalGroupHubColors.current
  val shape = RoundedCornerShape(14.dp)
  Row(
    modifier =
      modifier
        .height(48.dp)
        .clip(shape)
        .background(
          if (selected) {
            Brush.horizontalGradient(listOf(NeonBlueStart, NeonBlueEnd))
          } else {
            Brush.horizontalGradient(listOf(colors.chipInactiveBg, colors.chipInactiveBg))
          }
        )
        .border(1.dp, if (selected) Color.Transparent else colors.cardBorder, shape)
        .clickable(onClick = onClick)
        .padding(horizontal = 14.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.Center,
  ) {
    icon()
    Spacer(modifier = Modifier.width(8.dp))
    Text(
      text = label,
      color = if (selected) Color.White else colors.textPrimary,
      style = MaterialTheme.typography.labelLarge,
      fontWeight = FontWeight.Bold,
    )
  }
}
