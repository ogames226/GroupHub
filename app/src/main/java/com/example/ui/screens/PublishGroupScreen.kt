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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.remote.DuplicateInviteException
import com.example.i18n.AppLanguage
import com.example.i18n.AppStrings
import com.example.model.CategoryItem
import com.example.model.CountryOptions
import com.example.model.GroupPlatform
import com.example.ui.GroupHubViewModel
import com.example.ui.components.NeonGradientButton
import com.example.ui.components.TelegramBadgeIcon
import com.example.ui.components.WhatsAppBadgeIcon
import com.example.ui.theme.BadgeRed
import com.example.ui.theme.LocalGroupHubColors
import com.example.ui.theme.NeonBlueEnd
import com.example.ui.theme.NeonBlueStart
import com.example.ui.theme.PurpleAccentEnd
import com.example.ui.theme.PurpleAccentStart
import kotlinx.coroutines.launch

@Composable
fun PublishGroupScreen(
  categories: List<CategoryItem>,
  language: AppLanguage,
  strings: AppStrings,
  onBack: () -> Unit,
  onSubmitGroup: suspend (
    name: String,
    shortDescription: String,
    fullDescription: String,
    platform: GroupPlatform,
    categoryId: String,
    inviteUrl: String,
    imageUrl: String?,
    groupLanguage: String,
    country: String,
    tags: List<String>,
    memberCount: Int,
  ) -> Result<String>,
  onSuccess: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val colors = LocalGroupHubColors.current
  val scope = rememberCoroutineScope()

  var groupName by remember { mutableStateOf("") }
  var shortDescription by remember { mutableStateOf("") }
  var fullDescription by remember { mutableStateOf("") }
  var inviteUrl by remember { mutableStateOf("") }
  var imageUrl by remember { mutableStateOf("") }
  var tagsText by remember { mutableStateOf("") }
  var memberCountText by remember { mutableStateOf("") }
  var platform by remember { mutableStateOf(GroupPlatform.TELEGRAM) }
  var selectedCategoryId by remember { mutableStateOf(categories.firstOrNull()?.id ?: "") }
  var groupLanguage by remember { mutableStateOf(language.code) }
  var country by remember { mutableStateOf("INTL") }

  var isSubmitting by remember { mutableStateOf(false) }
  var nameError by remember { mutableStateOf<String?>(null) }
  var categoryError by remember { mutableStateOf<String?>(null) }
  var inviteError by remember { mutableStateOf<String?>(null) }
  var generalError by remember { mutableStateOf<String?>(null) }

  LaunchedEffect(categories) {
    if (selectedCategoryId.isBlank() && categories.isNotEmpty()) {
      selectedCategoryId = categories.first().id
    }
  }

  fun validateAndSubmit() {
    var valid = true
    if (groupName.trim().length < 2) {
      nameError = strings.errorNameRequired
      valid = false
    } else {
      nameError = null
    }

    val resolvedCategory = selectedCategoryId.ifBlank { categories.firstOrNull()?.id ?: "general" }
    if (resolvedCategory.isBlank()) {
      categoryError = strings.errorCategoryRequired
      valid = false
    } else {
      categoryError = null
    }

    if (!GroupHubViewModel.isValidInviteUrl(inviteUrl)) {
      inviteError = strings.errorInviteInvalid
      valid = false
    } else {
      inviteError = null
    }

    if (valid && !isSubmitting) {
      isSubmitting = true
      generalError = null
      val tags = tagsText.split(",").map { it.trim() }.filter { it.isNotEmpty() }
      val members = memberCountText.toIntOrNull() ?: 0
      scope.launch {
        val res =
          onSubmitGroup(
            groupName.trim(),
            shortDescription.trim(),
            fullDescription.trim(),
            platform,
            resolvedCategory,
            inviteUrl.trim(),
            imageUrl.trim().takeIf { it.isNotEmpty() },
            groupLanguage,
            country,
            tags,
            members,
          )
        isSubmitting = false
        res.onSuccess { onSuccess() }.onFailure { err ->
          if (err is DuplicateInviteException) {
            inviteError = strings.errorDuplicateInvite
          } else {
            generalError = err.localizedMessage ?: strings.errorTitle
          }
        }
      }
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

      Box(modifier = Modifier.fillMaxWidth().height(48.dp)) {
        IconButton(
          onClick = onBack,
          modifier = Modifier.align(Alignment.CenterStart).size(48.dp).testTag("publish_back_button"),
        ) {
          Icon(Icons.AutoMirrored.Rounded.ArrowBack, strings.backContentDesc, tint = colors.textPrimary)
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

      // Group Name
      FieldLabel(strings.groupNameLabel)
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
      ErrorLabel(nameError)

      Spacer(modifier = Modifier.height(14.dp))

      // Invite Link
      FieldLabel(strings.inviteUrlLabel)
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
      ErrorLabel(inviteError)

      Spacer(modifier = Modifier.height(14.dp))

      // Short Description
      FieldLabel(strings.descriptionOptionalLabel)
      GlassInputBox(
        value = shortDescription,
        onValueChange = { shortDescription = it },
        placeholder = strings.descriptionPlaceholder,
        singleLine = false,
        minHeightDp = 72,
        showTrailingChevron = false,
        testTag = "publish_description_input",
      )

      Spacer(modifier = Modifier.height(14.dp))

      // Full Description
      FieldLabel(strings.fullDescriptionLabel)
      GlassInputBox(
        value = fullDescription,
        onValueChange = { fullDescription = it },
        placeholder = strings.fullDescriptionPlaceholder,
        singleLine = false,
        minHeightDp = 96,
        showTrailingChevron = false,
        testTag = "publish_full_description_input",
      )

      Spacer(modifier = Modifier.height(14.dp))

      // Platform
      FieldLabel(strings.platformLabel)
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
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

      Spacer(modifier = Modifier.height(14.dp))

      // Dynamic Category Selector
      FieldLabel(strings.categoryLabel)
      if (categories.isEmpty()) {
        Text(
          text = strings.categoriesEmptyHint,
          color = colors.textSecondary,
          style = MaterialTheme.typography.bodyMedium,
        )
      } else {
        LazyRow(
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          contentPadding = PaddingValues(vertical = 2.dp),
        ) {
          items(items = categories, key = { it.id }) { cat ->
            val selected = selectedCategoryId == cat.id
            val shape = RoundedCornerShape(14.dp)
            Box(
              modifier =
                Modifier
                  .clip(shape)
                  .background(
                    if (selected) Brush.horizontalGradient(listOf(NeonBlueStart, PurpleAccentStart))
                    else Brush.horizontalGradient(listOf(colors.chipInactiveBg, colors.chipInactiveBg))
                  )
                  .border(1.dp, if (selected) Color.Transparent else colors.cardBorder, shape)
                  .clickable { selectedCategoryId = cat.id }
                  .padding(horizontal = 14.dp, vertical = 10.dp)
                  .testTag("publish_cat_${cat.id}"),
            ) {
              Text(
                text = cat.localizedName(language),
                color = if (selected) Color.White else colors.textPrimary,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
              )
            }
          }
        }
      }
      ErrorLabel(categoryError)

      Spacer(modifier = Modifier.height(14.dp))

      // Image URL (optional)
      FieldLabel(strings.imageUrlLabel)
      GlassInputBox(
        value = imageUrl,
        onValueChange = { imageUrl = it },
        placeholder = strings.imageUrlPlaceholder,
        singleLine = true,
        showTrailingChevron = false,
        testTag = "publish_image_url_input",
      )

      Spacer(modifier = Modifier.height(14.dp))

      // Language & Country
      FieldLabel(strings.filterLanguageLabel)
      Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        listOf("ar" to "العربية", "en" to "English", "fr" to "Français").forEach { (code, label) ->
          val selected = groupLanguage == code
          Box(
            modifier =
              Modifier
                .clip(RoundedCornerShape(12.dp))
                .background(if (selected) NeonBlueStart else colors.chipInactiveBg)
                .clickable { groupLanguage = code }
                .padding(horizontal = 14.dp, vertical = 8.dp),
          ) {
            Text(label, color = if (selected) Color.White else colors.textPrimary, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
          }
        }
      }

      Spacer(modifier = Modifier.height(14.dp))

      FieldLabel(strings.filterCountryLabel)
      LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items(CountryOptions.codes.drop(1)) { code ->
          val selected = country == code
          Box(
            modifier =
              Modifier
                .clip(RoundedCornerShape(12.dp))
                .background(if (selected) NeonBlueStart else colors.chipInactiveBg)
                .clickable { country = code }
                .padding(horizontal = 12.dp, vertical = 8.dp),
          ) {
            Text(
              text = CountryOptions.label(code, strings),
              color = if (selected) Color.White else colors.textPrimary,
              style = MaterialTheme.typography.labelMedium,
              fontWeight = FontWeight.SemiBold,
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(14.dp))

      // Tags & Approximate Member Count
      FieldLabel(strings.tagsLabel)
      GlassInputBox(
        value = tagsText,
        onValueChange = { tagsText = it },
        placeholder = strings.tagsPlaceholder,
        singleLine = true,
        showTrailingChevron = false,
        testTag = "publish_tags_input",
      )

      Spacer(modifier = Modifier.height(14.dp))

      FieldLabel(strings.memberCountLabel)
      GlassInputBox(
        value = memberCountText,
        onValueChange = { memberCountText = it.filter { ch -> ch.isDigit() } },
        placeholder = "0",
        singleLine = true,
        showTrailingChevron = false,
        keyboardType = KeyboardType.Number,
        testTag = "publish_members_input",
      )

      ErrorLabel(generalError)

      Spacer(modifier = Modifier.height(22.dp))

      if (isSubmitting) {
        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
          CircularProgressIndicator(color = NeonBlueEnd, modifier = Modifier.size(36.dp))
        }
      } else {
        NeonGradientButton(
          text = strings.createGroupButton,
          gradientColors = listOf(NeonBlueEnd, NeonBlueStart, PurpleAccentStart, PurpleAccentEnd),
          onClick = ::validateAndSubmit,
          modifier = Modifier.testTag("publish_submit_button"),
        )
      }

      Spacer(modifier = Modifier.height(28.dp))
    }
  }
}

@Composable
private fun FieldLabel(text: String) {
  val colors = LocalGroupHubColors.current
  Text(
    text = text,
    color = colors.textPrimary,
    style = MaterialTheme.typography.titleMedium,
    fontWeight = FontWeight.SemiBold,
  )
  Spacer(modifier = Modifier.height(6.dp))
}

@Composable
private fun ErrorLabel(text: String?) {
  if (text != null) {
    Spacer(modifier = Modifier.height(4.dp))
    Text(text = text, color = BadgeRed, style = MaterialTheme.typography.labelMedium)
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
  minHeightDp: Int = 52,
  keyboardType: KeyboardType = KeyboardType.Text,
) {
  val colors = LocalGroupHubColors.current
  val shape = RoundedCornerShape(16.dp)
  Box(
    modifier =
      Modifier
        .fillMaxWidth()
        .height(minHeightDp.dp)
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
          Text(placeholder, color = colors.textMuted, style = MaterialTheme.typography.bodyLarge)
        }
        BasicTextField(
          value = value,
          onValueChange = onValueChange,
          singleLine = singleLine,
          keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
          textStyle = MaterialTheme.typography.bodyLarge.copy(color = colors.textPrimary),
          cursorBrush = SolidColor(NeonBlueEnd),
          modifier = Modifier.fillMaxWidth().testTag(testTag),
        )
      }
      if (showTrailingChevron) {
        Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, null, tint = colors.textMuted, modifier = Modifier.size(20.dp))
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
          if (selected) Brush.horizontalGradient(listOf(NeonBlueStart, NeonBlueEnd))
          else Brush.horizontalGradient(listOf(colors.chipInactiveBg, colors.chipInactiveBg))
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
