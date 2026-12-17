package com.example.ui.screens

import android.content.ClipboardManager
import android.content.Context
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AddCircleOutline
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentPaste
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.EmojiSymbols
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.remote.DuplicateInviteException
import com.example.data.remote.FirebaseGroupRepository
import com.example.data.remote.MaxPendingSubmissionsException
import com.example.i18n.AppLanguage
import com.example.i18n.AppStrings
import com.example.model.AiAutofillResult
import com.example.model.AiSafetyResult
import com.example.model.AiToneOption
import com.example.model.CategoryItem
import com.example.model.CountryOptions
import com.example.model.GroupItem
import com.example.model.GroupPlatform
import com.example.model.GroupStatus
import com.example.model.LinkImportResult
import com.example.model.PostType
import com.example.model.PublishDraft
import com.example.model.SubmitGroupResult
import com.example.model.UserPreferences
import com.example.ui.GroupHubViewModel
import com.example.ui.components.ALL_CURATED_ICON_KEYS
import com.example.ui.components.CategoryIcon3D
import com.example.ui.components.GlassCard
import com.example.ui.components.GroupAvatarArt
import com.example.ui.components.GroupCoverImage
import com.example.ui.components.NeonGradientButton
import com.example.ui.components.PostTypeBadgePill
import com.example.ui.components.TelegramBadgeIcon
import com.example.ui.components.WhatsAppBadgeIcon
import com.example.ui.components.categoryVisualTheme
import com.example.ui.theme.BadgeRed
import com.example.ui.theme.CrownGold
import com.example.ui.theme.LocalGroupHubColors
import com.example.ui.theme.NeonBlueEnd
import com.example.ui.theme.NeonBlueStart
import com.example.ui.theme.PurpleAccentEnd
import com.example.ui.theme.PurpleAccentStart
import com.example.ui.theme.WhatsAppGreen
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun PublishGroupScreen(
  categories: List<CategoryItem>,
  savedDraft: PublishDraft,
  editingGroup: GroupItem?,
  pendingCount: Int,
  aiRemainingUses: Int = UserPreferences.DAILY_AI_LIMIT,
  language: AppLanguage,
  strings: AppStrings,
  initialInviteUrl: String = "",
  onBack: () -> Unit,
  onOpenMyGroups: () -> Unit,
  onOpenInstantAutoPublish: (inviteUrl: String) -> Unit = {},
  onSaveDraft: (PublishDraft) -> Unit,
  onClearDraft: () -> Unit,
  onCompressCover: suspend (Uri) -> Result<String>,
  onImportFromLink: suspend (String) -> Result<LinkImportResult>,
  onCheckDuplicateInvite: suspend (url: String, excludeId: String?) -> Boolean,
  onAiAutoFill: suspend (name: String, inviteUrl: String, preferredType: PostType?) -> Result<AiAutofillResult>,
  onGenerateThreeTones: suspend (name: String, postType: PostType, categoryId: String, languageCode: String) -> Result<List<AiToneOption>>,
  onRewriteText: suspend (shortDesc: String, fullDesc: String, languageCode: String) -> Result<Pair<String, String>>,
  onSuggestCategoryAndTags: suspend (name: String, shortDesc: String, fullDesc: String) -> Result<Triple<String, List<String>, String>>,
  onDetectLanguage: (String) -> String,
  onAnalyzeSafety: suspend (name: String, shortDesc: String, fullDesc: String, inviteUrl: String) -> AiSafetyResult,
  onSuggestCategory: suspend (
    nameAr: String,
    nameEn: String,
    nameFr: String,
    parentId: String,
    iconKey: String,
    colorHex: String,
  ) -> Result<Unit>,
  onSubmitGroup: suspend (
    name: String,
    shortDescription: String,
    fullDescription: String,
    postType: PostType,
    platform: GroupPlatform,
    categoryId: String,
    inviteUrl: String,
    coverData: String?,
    coverUrl: String?,
    groupLanguage: String,
    country: String,
    tags: List<String>,
    memberCount: Int,
    customIconKey: String,
  ) -> Result<SubmitGroupResult>,
  onUpdatePost: suspend (
    groupId: String,
    name: String,
    shortDescription: String,
    fullDescription: String,
    postType: PostType,
    platform: GroupPlatform,
    categoryId: String,
    inviteUrl: String,
    coverData: String?,
    coverUrl: String?,
    groupLanguage: String,
    country: String,
    tags: List<String>,
    memberCount: Int,
    customIconKey: String,
  ) -> Result<Boolean>,
  onSuccess: (message: String) -> Unit,
  onShowMessage: (String) -> Unit = {},
  modifier: Modifier = Modifier,
) {
  val colors = LocalGroupHubColors.current
  val context = LocalContext.current
  val haptics = LocalHapticFeedback.current
  val scope = rememberCoroutineScope()

  val isEditing = editingGroup != null
  val isEditingPending = editingGroup != null && editingGroup.status == GroupStatus.PENDING
  val isResubmittingRejected = editingGroup != null && editingGroup.status == GroupStatus.REJECTED
  val isEditingApproved = editingGroup != null && editingGroup.status == GroupStatus.APPROVED
  val useDraft = editingGroup == null && initialInviteUrl.isBlank() && savedDraft.hasContent

  var currentStep by remember { mutableIntStateOf(0) }

  var inviteUrl by remember(editingGroup?.id, initialInviteUrl) {
    mutableStateOf(
      when {
        editingGroup != null -> editingGroup.inviteUrl
        initialInviteUrl.isNotBlank() -> initialInviteUrl
        useDraft -> savedDraft.inviteUrl
        else -> ""
      }
    )
  }
  val initialDetected =
    remember(editingGroup?.id, initialInviteUrl) {
      FirebaseGroupRepository.detectPostTypeAndPlatform(initialInviteUrl)
    }
  var postType by remember(editingGroup?.id, initialInviteUrl) {
    mutableStateOf(
      when {
        editingGroup != null -> editingGroup.type
        initialDetected?.first != null -> initialDetected.first
        useDraft -> PostType.fromId(savedDraft.typeId)
        else -> PostType.GROUP
      }
    )
  }
  var platform by remember(editingGroup?.id, initialInviteUrl) {
    mutableStateOf(
      when {
        editingGroup != null -> editingGroup.platform
        initialDetected?.second != null -> initialDetected.second
        useDraft -> GroupPlatform.fromId(savedDraft.platformId)
        else -> GroupPlatform.TELEGRAM
      }
    )
  }
  var manualTypeOverride by remember(editingGroup?.id) { mutableStateOf(editingGroup != null) }
  var manualPlatformOverride by remember(editingGroup?.id) { mutableStateOf(editingGroup != null) }

  var groupName by remember(editingGroup?.id) {
    mutableStateOf(editingGroup?.name ?: if (useDraft) savedDraft.name else "")
  }
  var shortDescription by remember(editingGroup?.id) {
    mutableStateOf(editingGroup?.shortDescription ?: if (useDraft) savedDraft.shortDescription else "")
  }
  var fullDescription by remember(editingGroup?.id) {
    mutableStateOf(editingGroup?.fullDescription ?: if (useDraft) savedDraft.fullDescription else "")
  }
  var selectedCategoryId by remember(editingGroup?.id) {
    mutableStateOf(
      editingGroup?.categoryId
        ?: (if (useDraft && savedDraft.categoryId.isNotBlank()) savedDraft.categoryId else categories.firstOrNull()?.id ?: "general")
    )
  }
  var groupLanguage by remember(editingGroup?.id) {
    mutableStateOf(editingGroup?.groupLanguage ?: if (useDraft) savedDraft.groupLanguage else language.code)
  }
  var country by remember(editingGroup?.id) {
    mutableStateOf(editingGroup?.country ?: if (useDraft) savedDraft.country else "INTL")
  }
  var tagsText by remember(editingGroup?.id) {
    mutableStateOf(editingGroup?.tags?.take(3)?.joinToString(", ") ?: if (useDraft) savedDraft.tags else "")
  }
  var memberCountText by remember(editingGroup?.id) {
    mutableStateOf(
      editingGroup?.memberCount?.takeIf { it > 0 }?.toString()
        ?: if (useDraft) savedDraft.memberCount else ""
    )
  }
  var coverData by remember(editingGroup?.id) {
    mutableStateOf(editingGroup?.coverData ?: if (useDraft) savedDraft.coverData else "")
  }
  var coverUrl by remember(editingGroup?.id) {
    mutableStateOf(
      editingGroup?.coverUrl
        ?: editingGroup?.imageUrl?.takeIf { it.startsWith("https://", ignoreCase = true) }
        ?: if (useDraft) savedDraft.coverUrl else ""
    )
  }
  var customIconKey by remember(editingGroup?.id) {
    mutableStateOf(editingGroup?.customIconKey ?: if (useDraft) savedDraft.customIconKey else "")
  }

  var isDraftRestoredBanner by remember { mutableStateOf(useDraft) }
  var isCompressingCover by remember { mutableStateOf(false) }
  var isImportingLink by remember { mutableStateOf(false) }
  var linkImportMessage by remember { mutableStateOf<String?>(null) }
  var coverError by remember { mutableStateOf<String?>(null) }

  var isAiGenerating by remember { mutableStateOf(false) }
  var aiBannerMessage by remember { mutableStateOf<String?>(null) }
  var threeTonesOptions by remember { mutableStateOf<List<AiToneOption>>(emptyList()) }
  var showTonesSheet by remember { mutableStateOf(false) }
  var showIconPickerSheet by remember { mutableStateOf(false) }
  var showSuggestCatDialog by remember { mutableStateOf(false) }

  var safetyResult by remember { mutableStateOf<AiSafetyResult?>(null) }
  var isCheckingSafety by remember { mutableStateOf(false) }

  var isCheckingDuplicate by remember { mutableStateOf(false) }
  var isDuplicateInvite by remember { mutableStateOf(false) }
  var isSubmitting by remember { mutableStateOf(false) }
  var stepError by remember { mutableStateOf<String?>(null) }

  BackHandler(enabled = currentStep > 0) {
    currentStep -= 1
    stepError = null
  }

  LaunchedEffect(categories) {
    if (selectedCategoryId.isBlank() && categories.isNotEmpty()) {
      selectedCategoryId = categories.first().id
    }
  }

  // Auto-detect type & platform + live duplicate check
  LaunchedEffect(inviteUrl) {
    val trimmed = inviteUrl.trim()
    val detected = FirebaseGroupRepository.detectPostTypeAndPlatform(trimmed)
    if (!manualTypeOverride && detected != null) {
      postType = detected.first
    }
    if (!manualPlatformOverride && detected != null) {
      platform = detected.second
    }

    if (GroupHubViewModel.isValidInviteUrl(trimmed)) {
      isCheckingDuplicate = true
      delay(350L)
      isDuplicateInvite = onCheckDuplicateInvite(trimmed, editingGroup?.id)
      isCheckingDuplicate = false
    } else {
      isCheckingDuplicate = false
      isDuplicateInvite = false
    }
  }

  // Run safety pre-check automatically when reaching Review step
  LaunchedEffect(currentStep) {
    if (currentStep == 3) {
      isCheckingSafety = true
      safetyResult = onAnalyzeSafety(groupName.trim(), shortDescription.trim(), fullDescription.trim(), inviteUrl.trim())
      isCheckingSafety = false
    }
  }

  // Auto-save local draft when creating a new post
  LaunchedEffect(
    postType,
    inviteUrl,
    groupName,
    shortDescription,
    fullDescription,
    platform,
    selectedCategoryId,
    groupLanguage,
    country,
    tagsText,
    memberCountText,
    coverUrl,
    coverData,
    customIconKey,
  ) {
    if (editingGroup == null) {
      delay(350L)
      onSaveDraft(
        PublishDraft(
          typeId = postType.id,
          inviteUrl = inviteUrl,
          name = groupName,
          shortDescription = shortDescription,
          fullDescription = fullDescription,
          platformId = platform.id,
          categoryId = selectedCategoryId,
          groupLanguage = groupLanguage,
          country = country,
          tags = tagsText,
          memberCount = memberCountText,
          coverUrl = coverUrl,
          coverData = coverData,
          customIconKey = customIconKey,
        )
      )
    }
  }

  // Zero-permission Android Photo Picker
  val photoPickerLauncher =
    rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
      if (uri != null) {
        isCompressingCover = true
        coverError = null
        scope.launch {
          val res = onCompressCover(uri)
          isCompressingCover = false
          res.onSuccess { compressed ->
            coverData = compressed
            coverError = null
            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
          }.onFailure { err ->
            coverError =
              if (err.message?.contains("large", ignoreCase = true) == true) strings.coverDataTooLarge
              else (err.localizedMessage ?: strings.errorTitle)
          }
        }
      }
    }

  fun pasteFromClipboard() {
    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
    val clipText = cm?.primaryClip?.getItemAt(0)?.coerceToText(context)?.toString()?.trim().orEmpty()
    if (clipText.isNotEmpty()) {
      manualTypeOverride = false
      manualPlatformOverride = false
      inviteUrl = clipText
      stepError = null
      haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
    }
  }

  fun importFromLink() {
    val trimmed = inviteUrl.trim()
    if (!GroupHubViewModel.isValidInviteUrl(trimmed)) {
      stepError = strings.errorInviteInvalid
      return
    }
    if (isImportingLink) return
    isImportingLink = true
    linkImportMessage = null
    stepError = null
    scope.launch {
      val res = onImportFromLink(trimmed)
      isImportingLink = false
      res.onSuccess { info ->
        if (info.title.isNotBlank()) groupName = info.title.take(100)
        if (info.description.isNotBlank()) {
          shortDescription = info.description.take(240)
          if (fullDescription.isBlank()) fullDescription = info.description.take(2000)
        }
        if (!info.coverData.isNullOrBlank()) {
          coverData = info.coverData
        } else if (!info.imageUrl.isNullOrBlank() && info.imageUrl.startsWith("https://", ignoreCase = true)) {
          coverUrl = info.imageUrl
        }
        info.detectedType?.let { postType = it }
        info.detectedPlatform?.let { platform = it }
        linkImportMessage = strings.importLinkSuccessToast
        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
      }.onFailure {
        linkImportMessage = strings.importLinkFailedToast
      }
    }
  }

  fun handleAiError(err: Throwable) {
    val msg =
      if (err.message == "AI_QUOTA_EXCEEDED") strings.aiQuotaExceededToast
      else (err.localizedMessage ?: strings.errorTitle)
    onShowMessage(msg)
  }

  fun triggerAiAutoFill() {
    if (groupName.isBlank() && inviteUrl.isBlank()) {
      aiBannerMessage = strings.aiNeedInputHint
      return
    }
    if (isAiGenerating) return
    isAiGenerating = true
    aiBannerMessage = null
    scope.launch {
      val res = onAiAutoFill(groupName, inviteUrl, postType)
      isAiGenerating = false
      res.onSuccess { filled ->
        customIconKey = filled.iconKey
        platform = filled.platform
        if (!manualTypeOverride) postType = filled.type
        if (categories.any { it.id == filled.categoryId }) {
          selectedCategoryId = filled.categoryId
        }
        if (shortDescription.isBlank()) shortDescription = filled.shortDescription.take(240)
        if (fullDescription.isBlank()) fullDescription = filled.fullDescription.take(2000)
        if (tagsText.isBlank()) tagsText = filled.tags.take(3).joinToString(", ")
        groupLanguage = filled.detectedLanguage
        aiBannerMessage = strings.aiAutoFillSuccess
      }.onFailure(::handleAiError)
    }
  }

  val linkIsValid = GroupHubViewModel.isValidInviteUrl(inviteUrl.trim())
  val coverUrlTrimmed = coverUrl.trim()
  val coverUrlInvalid = coverUrlTrimmed.isNotEmpty() && !coverUrlTrimmed.startsWith("https://", ignoreCase = true)
  val effectiveCoverPreview = coverData.ifBlank { coverUrlTrimmed.takeIf { !coverUrlInvalid } }
  val previewIconKey = customIconKey.ifBlank { selectedCategoryId.ifBlank { "general" } }
  val stepTitles = listOf(strings.stepLinkTitle, strings.stepDetailsTitle, strings.stepCoverTitle, strings.stepReviewTitle)
  val parsedTags =
    remember(tagsText) {
      tagsText.split(",").map { it.trim() }.filter { it.isNotEmpty() }.distinct().take(3)
    }

  fun validateCurrentStep(): Boolean {
    stepError = null
    return when (currentStep) {
      0 -> {
        when {
          !linkIsValid -> {
            stepError = strings.errorInviteInvalid
            false
          }
          isDuplicateInvite -> {
            stepError = strings.errorDuplicateInvite
            false
          }
          else -> true
        }
      }
      1 -> {
        val resolvedCat = selectedCategoryId.ifBlank { categories.firstOrNull()?.id ?: "" }
        when {
          groupName.trim().length < 2 -> {
            stepError = strings.errorNameRequired
            false
          }
          resolvedCat.isBlank() -> {
            stepError = strings.errorCategoryRequired
            false
          }
          else -> true
        }
      }
      2 -> {
        if (coverUrlInvalid) {
          coverError = strings.coverUrlHttpsError
          false
        } else {
          coverError = null
          true
        }
      }
      else -> true
    }
  }

  fun submitAll() {
    if (isSubmitting) return
    val resolvedCategory = selectedCategoryId.ifBlank { categories.firstOrNull()?.id ?: "general" }
    val members = memberCountText.toIntOrNull()?.coerceAtLeast(0) ?: 0
    val cleanCoverData = coverData.trim().takeIf { it.isNotEmpty() }
    val cleanCoverUrl = coverUrlTrimmed.takeIf { it.startsWith("https://", ignoreCase = true) }

    isSubmitting = true
    stepError = null
    scope.launch {
      if (isEditing && editingGroup != null) {
        val res =
          onUpdatePost(
            editingGroup.id,
            groupName.trim(),
            shortDescription.trim(),
            fullDescription.trim(),
            postType,
            platform,
            resolvedCategory,
            inviteUrl.trim(),
            cleanCoverData,
            cleanCoverUrl,
            groupLanguage,
            country,
            parsedTags,
            members,
            customIconKey,
          )
        isSubmitting = false
        res.onSuccess { appliedImmediately ->
          haptics.performHapticFeedback(HapticFeedbackType.LongPress)
          onSuccess(if (appliedImmediately) strings.immediateEditSuccessToast else strings.publishPendingSuccessToast)
        }.onFailure { err ->
          stepError = if (err is DuplicateInviteException) strings.errorDuplicateInvite else (err.localizedMessage ?: strings.errorTitle)
        }
      } else {
        val res =
          onSubmitGroup(
            groupName.trim(),
            shortDescription.trim(),
            fullDescription.trim(),
            postType,
            platform,
            resolvedCategory,
            inviteUrl.trim(),
            cleanCoverData,
            cleanCoverUrl,
            groupLanguage,
            country,
            parsedTags,
            members,
            customIconKey,
          )
        isSubmitting = false
        res.onSuccess { submitRes ->
          haptics.performHapticFeedback(HapticFeedbackType.LongPress)
          onSuccess(
            if (submitRes.autoApproved) strings.publishAutoApprovedToast
            else strings.publishPendingSuccessToast
          )
        }.onFailure { err ->
          stepError =
            when (err) {
              is MaxPendingSubmissionsException -> strings.maxPendingLimitReached
              is DuplicateInviteException -> strings.errorDuplicateInvite
              else -> err.localizedMessage ?: strings.errorTitle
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
          .padding(horizontal = 16.dp),
    ) {
      Spacer(modifier = Modifier.height(8.dp))

      // Top Header
      Row(
        modifier = Modifier.fillMaxWidth().height(48.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        IconButton(
          onClick = onBack,
          modifier = Modifier.size(48.dp).testTag("publish_back_button"),
        ) {
          Icon(Icons.AutoMirrored.Rounded.ArrowBack, strings.backContentDesc, tint = colors.textPrimary)
        }
        Text(
          text =
            when {
              isEditingApproved -> strings.editPostTitle
              isEditingPending -> strings.editPendingGroupTitle
              isResubmittingRejected -> strings.resubmitGroupButton
              else -> strings.publishTitle
            },
          color = colors.textPrimary,
          style = MaterialTheme.typography.titleMedium,
          fontWeight = FontWeight.Bold,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
          modifier = Modifier.weight(1f).padding(horizontal = 6.dp),
        )
        IconButton(
          onClick = onOpenMyGroups,
          modifier = Modifier.size(48.dp).testTag("publish_my_groups_button"),
        ) {
          Icon(Icons.Rounded.FolderOpen, strings.myPostsTitle, tint = NeonBlueEnd)
        }
      }

      // Stepper Progress Bar + Step Title
      Spacer(modifier = Modifier.height(6.dp))
      LinearProgressIndicator(
        progress = { (currentStep + 1) / 4f },
        color = NeonBlueEnd,
        trackColor = colors.chipInactiveBg,
        modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(50)),
      )
      Spacer(modifier = Modifier.height(8.dp))
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = stepTitles[currentStep],
          color = NeonBlueEnd,
          style = MaterialTheme.typography.titleSmall,
          fontWeight = FontWeight.Bold,
        )
        Text(
          text = "${currentStep + 1} / 4",
          color = colors.textSecondary,
          style = MaterialTheme.typography.labelMedium,
          fontWeight = FontWeight.SemiBold,
        )
      }

      if (isEditingApproved) {
        Spacer(modifier = Modifier.height(8.dp))
        Row(
          modifier =
            Modifier
              .fillMaxWidth()
              .clip(RoundedCornerShape(12.dp))
              .background(CrownGold.copy(alpha = 0.14f))
              .border(1.dp, CrownGold.copy(alpha = 0.45f), RoundedCornerShape(12.dp))
              .padding(horizontal = 12.dp, vertical = 8.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Icon(Icons.Rounded.WarningAmber, null, tint = CrownGold, modifier = Modifier.size(17.dp))
          Spacer(modifier = Modifier.width(8.dp))
          Text(strings.inviteChangePendingHint, color = colors.textPrimary, style = MaterialTheme.typography.labelSmall)
        }
      }

      if (isDraftRestoredBanner) {
        Spacer(modifier = Modifier.height(8.dp))
        Row(
          modifier =
            Modifier
              .fillMaxWidth()
              .clip(RoundedCornerShape(12.dp))
              .background(NeonBlueStart.copy(alpha = 0.14f))
              .border(1.dp, NeonBlueEnd.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
              .padding(horizontal = 12.dp, vertical = 6.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(strings.draftRestoredLabel, color = NeonBlueEnd, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
          TextButton(
            onClick = {
              onClearDraft()
              postType = PostType.GROUP
              manualTypeOverride = false
              manualPlatformOverride = false
              inviteUrl = ""
              groupName = ""
              shortDescription = ""
              fullDescription = ""
              tagsText = ""
              memberCountText = ""
              coverUrl = ""
              coverData = ""
              customIconKey = ""
              isDraftRestoredBanner = false
            },
          ) {
            Text(strings.discardDraftButton, color = BadgeRed, style = MaterialTheme.typography.labelMedium)
          }
        }
      }

      if (!isEditing && pendingCount >= 5) {
        Spacer(modifier = Modifier.height(8.dp))
        Row(
          modifier =
            Modifier
              .fillMaxWidth()
              .clip(RoundedCornerShape(12.dp))
              .background(BadgeRed.copy(alpha = 0.14f))
              .border(1.dp, BadgeRed.copy(alpha = 0.45f), RoundedCornerShape(12.dp))
              .padding(10.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Icon(Icons.Rounded.WarningAmber, null, tint = BadgeRed, modifier = Modifier.size(18.dp))
          Spacer(modifier = Modifier.width(8.dp))
          Text(strings.maxPendingLimitReached, color = BadgeRed, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
        }
      }

      Spacer(modifier = Modifier.height(10.dp))

      // Scrollable Step Content
      Column(
        modifier =
          Modifier
            .weight(1f)
            .fillMaxWidth()
            .verticalScroll(rememberScrollState()),
      ) {
        when (currentStep) {
          // STEP 1: INVITE LINK, IMPORT FROM LINK, TYPE (GROUP/CHANNEL) ABOVE PLATFORM
          0 -> {
            FieldLabel(strings.inviteUrlLabel)
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              GlassInputBox(
                value = inviteUrl,
                onValueChange = {
                  inviteUrl = it
                  stepError = null
                },
                placeholder = strings.inviteUrlPlaceholder,
                singleLine = true,
                testTag = "publish_invite_input",
                modifier = Modifier.weight(1f),
              )
              Button(
                onClick = ::pasteFromClipboard,
                colors = ButtonDefaults.buttonColors(containerColor = NeonBlueStart),
                shape = RoundedCornerShape(14.dp),
                contentPadding = PaddingValues(horizontal = 12.dp),
                modifier = Modifier.height(52.dp).testTag("publish_paste_button"),
              ) {
                Icon(Icons.Rounded.ContentPaste, null, tint = Color.White, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(strings.pasteFromClipboard, color = Color.White, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
              }
            }

            Spacer(modifier = Modifier.height(10.dp))
            if (inviteUrl.isNotBlank()) {
              when {
                !linkIsValid -> StatusFeedbackRow(Icons.Rounded.ErrorOutline, strings.errorInviteInvalid, BadgeRed)
                isCheckingDuplicate -> StatusFeedbackRow(Icons.Rounded.AutoAwesome, strings.linkCheckingDuplicate, NeonBlueEnd)
                isDuplicateInvite -> StatusFeedbackRow(Icons.Rounded.ErrorOutline, strings.errorDuplicateInvite, BadgeRed)
                else -> StatusFeedbackRow(Icons.Rounded.CheckCircle, "${strings.linkValidLabel} · ${strings.linkUniqueLabel}", WhatsAppGreen)
              }
            }

            Spacer(modifier = Modifier.height(12.dp))
            OutlinedButton(
              onClick = ::importFromLink,
              enabled = linkIsValid && !isImportingLink,
              shape = RoundedCornerShape(14.dp),
              modifier = Modifier.fillMaxWidth().height(48.dp).testTag("publish_import_link_button"),
            ) {
              if (isImportingLink) {
                CircularProgressIndicator(color = NeonBlueEnd, modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                Spacer(modifier = Modifier.width(8.dp))
                Text(strings.importingLinkLabel, color = NeonBlueEnd, fontWeight = FontWeight.Bold)
              } else {
                Icon(Icons.Rounded.Download, null, tint = NeonBlueEnd, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(strings.importFromLinkButton, color = NeonBlueEnd, fontWeight = FontWeight.Bold)
              }
            }
            if (linkImportMessage != null) {
              Spacer(modifier = Modifier.height(6.dp))
              StatusFeedbackRow(
                icon = if (linkImportMessage == strings.importLinkSuccessToast) Icons.Rounded.CheckCircle else Icons.Rounded.WarningAmber,
                text = linkImportMessage!!,
                tint = if (linkImportMessage == strings.importLinkSuccessToast) WhatsAppGreen else CrownGold,
              )
            }

            if (!isEditing && linkIsValid && !isDuplicateInvite) {
              Spacer(modifier = Modifier.height(10.dp))
              NeonGradientButton(
                text = strings.instantShareButton,
                gradientColors = listOf(NeonBlueStart, PurpleAccentEnd),
                onClick = { onOpenInstantAutoPublish(inviteUrl.trim()) },
                modifier = Modifier.testTag("publish_instant_auto_button"),
                leadingContent = {
                  Icon(Icons.Rounded.Bolt, null, tint = Color.White, modifier = Modifier.size(20.dp))
                },
              )
            }

            // Type selector (Group / Channel) ABOVE Platform selector
            Spacer(modifier = Modifier.height(18.dp))
            FieldLabel(strings.postTypeLabel)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
              PlatformChoiceChip(
                label = strings.postTypeGroup,
                selected = postType == PostType.GROUP,
                icon = { Icon(Icons.Rounded.Groups, null, tint = if (postType == PostType.GROUP) Color.White else NeonBlueEnd, modifier = Modifier.size(20.dp)) },
                onClick = {
                  manualTypeOverride = true
                  postType = PostType.GROUP
                },
                modifier = Modifier.weight(1f).testTag("publish_type_group"),
              )
              PlatformChoiceChip(
                label = strings.postTypeChannel,
                selected = postType == PostType.CHANNEL,
                icon = { Icon(Icons.Rounded.Campaign, null, tint = if (postType == PostType.CHANNEL) Color.White else PurpleAccentEnd, modifier = Modifier.size(20.dp)) },
                onClick = {
                  manualTypeOverride = true
                  postType = PostType.CHANNEL
                },
                modifier = Modifier.weight(1f).testTag("publish_type_channel"),
              )
            }

            Spacer(modifier = Modifier.height(16.dp))
            FieldLabel(strings.platformLabel)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
              PlatformChoiceChip(
                label = strings.filterWhatsApp,
                selected = platform == GroupPlatform.WHATSAPP,
                icon = { WhatsAppBadgeIcon(size = 20.dp) },
                onClick = {
                  manualPlatformOverride = true
                  platform = GroupPlatform.WHATSAPP
                },
                modifier = Modifier.weight(1f).testTag("publish_platform_whatsapp"),
              )
              PlatformChoiceChip(
                label = strings.filterTelegram,
                selected = platform == GroupPlatform.TELEGRAM,
                icon = { TelegramBadgeIcon(size = 20.dp) },
                onClick = {
                  manualPlatformOverride = true
                  platform = GroupPlatform.TELEGRAM
                },
                modifier = Modifier.weight(1f).testTag("publish_platform_telegram"),
              )
            }
          }

          // STEP 2: DETAILS, AI TOOLS + QUOTA, CATEGORY + SUGGESTION, MAX 3 TAGS
          1 -> {
            // AI Smart Auto-Fill Card + Daily Quota Counter
            Box(
              modifier =
                Modifier
                  .fillMaxWidth()
                  .clip(RoundedCornerShape(18.dp))
                  .background(Brush.horizontalGradient(listOf(Color(0xFF1A2A68), Color(0xFF421C78))))
                  .border(1.dp, Brush.horizontalGradient(listOf(NeonBlueEnd.copy(alpha = 0.7f), PurpleAccentEnd.copy(alpha = 0.7f))), RoundedCornerShape(18.dp))
                  .clickable(enabled = !isAiGenerating && aiRemainingUses > 0) { triggerAiAutoFill() }
                  .padding(14.dp)
                  .testTag("publish_ai_autofill_button"),
            ) {
              Column(modifier = Modifier.fillMaxWidth()) {
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                  Box(
                    modifier =
                      Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.White.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center,
                  ) {
                    if (isAiGenerating) {
                      CircularProgressIndicator(color = Color.White, modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                    } else {
                      Icon(Icons.Rounded.AutoAwesome, null, tint = NeonBlueEnd, modifier = Modifier.size(22.dp))
                    }
                  }
                  Spacer(modifier = Modifier.width(12.dp))
                  Column(modifier = Modifier.weight(1f)) {
                    Row(
                      modifier = Modifier.fillMaxWidth(),
                      horizontalArrangement = Arrangement.SpaceBetween,
                      verticalAlignment = Alignment.CenterVertically,
                    ) {
                      Text(
                        text = if (isAiGenerating) strings.aiGeneratingLabel else strings.aiAutoFillButton,
                        color = Color.White,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                      )
                      Text(
                        text = String.format(java.util.Locale.US, strings.aiQuotaRemainingFormat, aiRemainingUses, UserPreferences.DAILY_AI_LIMIT),
                        color = if (aiRemainingUses > 0) Color(0xFFBAE6FD) else BadgeRed,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                      )
                    }
                    Text(
                      text = strings.aiAutoFillSubtitle,
                      color = Color(0xFFDCE8FF),
                      style = MaterialTheme.typography.bodySmall,
                      maxLines = 2,
                    )
                  }
                }
              }
            }

            Spacer(modifier = Modifier.height(8.dp))
            // AI Writing & Categorization Pill Toolbar
            FlowRow(
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              PublishAiMiniPill(
                label = strings.aiGenerateThreeTonesButton,
                enabled = !isAiGenerating && aiRemainingUses > 0,
                onClick = {
                  if (groupName.isBlank()) {
                    aiBannerMessage = strings.aiNeedInputHint
                  } else {
                    isAiGenerating = true
                    scope.launch {
                      val res = onGenerateThreeTones(groupName.trim(), postType, selectedCategoryId, groupLanguage)
                      isAiGenerating = false
                      res.onSuccess { opts ->
                        threeTonesOptions = opts
                        showTonesSheet = true
                      }.onFailure(::handleAiError)
                    }
                  }
                },
              )
              PublishAiMiniPill(
                label = strings.aiRewriteTextButton,
                enabled = !isAiGenerating && aiRemainingUses > 0 && (shortDescription.isNotBlank() || fullDescription.isNotBlank()),
                onClick = {
                  isAiGenerating = true
                  scope.launch {
                    val res = onRewriteText(shortDescription, fullDescription, groupLanguage)
                    isAiGenerating = false
                    res.onSuccess { (newShort, newFull) ->
                      if (newShort.isNotBlank()) shortDescription = newShort.take(240)
                      if (newFull.isNotBlank()) fullDescription = newFull.take(2000)
                      aiBannerMessage = strings.aiAutoFillSuccess
                    }.onFailure(::handleAiError)
                  }
                },
              )
              PublishAiMiniPill(
                label = strings.aiSuggestCatTagsButton,
                enabled = !isAiGenerating && aiRemainingUses > 0,
                onClick = {
                  isAiGenerating = true
                  scope.launch {
                    val res = onSuggestCategoryAndTags(groupName, shortDescription, fullDescription)
                    isAiGenerating = false
                    res.onSuccess { (catId, tags, iconKey) ->
                      if (categories.any { it.id == catId }) selectedCategoryId = catId
                      if (tags.isNotEmpty()) tagsText = tags.take(3).joinToString(", ")
                      customIconKey = iconKey
                      aiBannerMessage = strings.aiAutoFillSuccess
                    }.onFailure(::handleAiError)
                  }
                },
              )
              PublishAiMiniPill(
                label = strings.aiDetectLanguageButton,
                icon = Icons.Rounded.Translate,
                enabled = true,
                onClick = {
                  val sample = "$groupName $shortDescription $fullDescription".trim()
                  if (sample.isNotBlank()) {
                    val detected = onDetectLanguage(sample)
                    groupLanguage = detected
                    aiBannerMessage = "${strings.aiDetectedLanguageToast}: ${detected.uppercase()}"
                  }
                },
              )
            }

            if (aiBannerMessage != null) {
              Spacer(modifier = Modifier.height(6.dp))
              StatusFeedbackRow(Icons.Rounded.CheckCircle, aiBannerMessage!!, WhatsAppGreen)
            }

            Spacer(modifier = Modifier.height(14.dp))
            FieldLabelWithCounter(strings.groupNameLabel, groupName.length, 100)
            GlassInputBox(
              value = groupName,
              onValueChange = { if (it.length <= 100) { groupName = it; stepError = null } },
              placeholder = strings.groupNamePlaceholder,
              singleLine = true,
              testTag = "publish_name_input",
            )

            Spacer(modifier = Modifier.height(14.dp))
            FieldLabelWithCounter(strings.descriptionOptionalLabel, shortDescription.length, 240)
            GlassInputBox(
              value = shortDescription,
              onValueChange = { if (it.length <= 240) shortDescription = it },
              placeholder = strings.descriptionPlaceholder,
              singleLine = false,
              minHeightDp = 72,
              testTag = "publish_description_input",
            )

            Spacer(modifier = Modifier.height(14.dp))
            FieldLabelWithCounter(strings.fullDescriptionLabel, fullDescription.length, 2000)
            GlassInputBox(
              value = fullDescription,
              onValueChange = { if (it.length <= 2000) fullDescription = it },
              placeholder = strings.fullDescriptionPlaceholder,
              singleLine = false,
              minHeightDp = 96,
              testTag = "publish_full_description_input",
            )

            Spacer(modifier = Modifier.height(14.dp))
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(text = strings.categoryLabel, color = colors.textPrimary, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
              Row(
                modifier =
                  Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .clickable { showSuggestCatDialog = true }
                    .padding(horizontal = 6.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Icon(Icons.Rounded.AddCircleOutline, null, tint = NeonBlueEnd, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(strings.suggestCategoryButton, color = NeonBlueEnd, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
              }
            }
            Spacer(modifier = Modifier.height(6.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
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

            Spacer(modifier = Modifier.height(14.dp))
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
            FieldLabelWithCounter(strings.tagsMaxThreeHint, parsedTags.size, 3)
            GlassInputBox(
              value = tagsText,
              onValueChange = { tagsText = it },
              placeholder = strings.tagsPlaceholder,
              singleLine = true,
              testTag = "publish_tags_input",
            )

            Spacer(modifier = Modifier.height(14.dp))
            FieldLabel(if (postType == PostType.CHANNEL) strings.subscribersUnit else strings.memberCountLabel)
            GlassInputBox(
              value = memberCountText,
              onValueChange = { memberCountText = it.filter { ch -> ch.isDigit() } },
              placeholder = "0",
              singleLine = true,
              keyboardType = KeyboardType.Number,
              testTag = "publish_members_input",
            )
          }

          // STEP 3: 16:9 COVER IMAGE & ICON (GROUPS & CHANNELS)
          2 -> {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
              Column(modifier = Modifier.fillMaxWidth().padding(14.dp)) {
                Text(strings.coverImageLabel, color = colors.textPrimary, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(10.dp))

                Box(
                  modifier =
                    Modifier
                      .fillMaxWidth()
                      .clip(RoundedCornerShape(16.dp))
                      .border(1.dp, colors.cardBorder, RoundedCornerShape(16.dp)),
                ) {
                  GroupCoverImage(
                    coverSource = effectiveCoverPreview,
                    iconKey = previewIconKey,
                    contentDescription = groupName.ifBlank { strings.coverImageLabel },
                  )
                  if (isCompressingCover) {
                    Box(
                      modifier = Modifier.matchParentSize().background(Color.Black.copy(alpha = 0.55f)),
                      contentAlignment = Alignment.Center,
                    ) {
                      CircularProgressIndicator(color = NeonBlueEnd, modifier = Modifier.size(32.dp))
                    }
                  } else if (!effectiveCoverPreview.isNullOrBlank()) {
                    IconButton(
                      onClick = {
                        coverData = ""
                        coverUrl = ""
                        coverError = null
                      },
                      modifier =
                        Modifier
                          .align(Alignment.TopEnd)
                          .padding(8.dp)
                          .size(40.dp)
                          .clip(CircleShape)
                          .background(BadgeRed),
                    ) {
                      Icon(Icons.Rounded.Close, strings.removeCover, tint = Color.White, modifier = Modifier.size(20.dp))
                    }
                  }
                }

                Spacer(modifier = Modifier.height(12.dp))
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                  Button(
                    onClick = {
                      runCatching {
                        photoPickerLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                      }.onFailure {
                        coverError = strings.errorTitle
                      }
                    },
                    enabled = !isCompressingCover,
                    colors = ButtonDefaults.buttonColors(containerColor = NeonBlueStart),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f).height(48.dp).testTag("publish_pick_cover_button"),
                  ) {
                    Icon(Icons.Rounded.PhotoLibrary, null, tint = Color.White, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                      text = strings.pickCoverFromDevice,
                      color = Color.White,
                      style = MaterialTheme.typography.labelMedium,
                      fontWeight = FontWeight.Bold,
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis,
                    )
                  }

                  if (!effectiveCoverPreview.isNullOrBlank()) {
                    OutlinedButton(
                      onClick = {
                        coverData = ""
                        coverUrl = ""
                        coverError = null
                      },
                      shape = RoundedCornerShape(14.dp),
                      modifier = Modifier.height(48.dp).testTag("publish_remove_cover_button"),
                    ) {
                      Icon(Icons.Rounded.DeleteOutline, null, tint = BadgeRed, modifier = Modifier.size(18.dp))
                      Spacer(modifier = Modifier.width(4.dp))
                      Text(strings.removeCover, color = BadgeRed, style = MaterialTheme.typography.labelMedium)
                    }
                  }
                }

                Spacer(modifier = Modifier.height(14.dp))
                FieldLabel(strings.pasteCoverUrl)
                GlassInputBox(
                  value = coverUrl,
                  onValueChange = {
                    coverUrl = it
                    coverError = null
                  },
                  placeholder = strings.imageUrlPlaceholder,
                  singleLine = true,
                  testTag = "publish_image_url_input",
                )
                if (coverUrlInvalid) {
                  Spacer(modifier = Modifier.height(4.dp))
                  Text(strings.coverUrlHttpsError, color = BadgeRed, style = MaterialTheme.typography.labelSmall)
                }
                if (coverError != null) {
                  Spacer(modifier = Modifier.height(4.dp))
                  Text(coverError!!, color = BadgeRed, style = MaterialTheme.typography.labelSmall)
                }
              }
            }

            Spacer(modifier = Modifier.height(14.dp))
            GlassCard(modifier = Modifier.fillMaxWidth()) {
              Column(modifier = Modifier.fillMaxWidth().padding(14.dp)) {
                Text(strings.chooseBadgeIcon, color = colors.textPrimary, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                  GroupAvatarArt(iconKey = previewIconKey, imageUrl = effectiveCoverPreview, size = 56.dp)
                  OutlinedButton(
                    onClick = { showIconPickerSheet = true },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f).height(48.dp).testTag("publish_choose_badge_button"),
                  ) {
                    Icon(Icons.Rounded.EmojiSymbols, null, tint = PurpleAccentEnd, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(strings.badgePickerTitle, maxLines = 1, overflow = TextOverflow.Ellipsis, style = MaterialTheme.typography.labelMedium)
                  }
                }
              }
            }
          }

          // STEP 4: SAFETY PRE-CHECK + REVIEW & SUBMIT
          else -> {
            val catObj = categories.firstOrNull { it.id == selectedCategoryId }

            GlassCard(modifier = Modifier.fillMaxWidth()) {
              Column(modifier = Modifier.fillMaxWidth()) {
                GroupCoverImage(
                  coverSource = effectiveCoverPreview,
                  iconKey = previewIconKey,
                  contentDescription = groupName,
                  modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)),
                )
                Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
                  Row(verticalAlignment = Alignment.CenterVertically) {
                    GroupAvatarArt(iconKey = previewIconKey, imageUrl = effectiveCoverPreview, size = 54.dp)
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                      Text(groupName.trim(), color = colors.textPrimary, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                      Spacer(modifier = Modifier.height(4.dp))
                      Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                        PostTypeBadgePill(type = postType, strings = strings)
                        Text(
                          text = "${catObj?.localizedName(language) ?: selectedCategoryId} · ${if (platform == GroupPlatform.WHATSAPP) strings.filterWhatsApp else strings.filterTelegram}",
                          color = NeonBlueEnd,
                          style = MaterialTheme.typography.labelMedium,
                        )
                      }
                    }
                    if (platform == GroupPlatform.WHATSAPP) WhatsAppBadgeIcon(size = 26.dp) else TelegramBadgeIcon(size = 26.dp)
                  }
                  if (shortDescription.isNotBlank()) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(shortDescription.trim(), color = colors.textSecondary, style = MaterialTheme.typography.bodyMedium)
                  }
                  if (fullDescription.isNotBlank()) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(fullDescription.trim(), color = colors.textPrimary, style = MaterialTheme.typography.bodySmall)
                  }
                  Spacer(modifier = Modifier.height(10.dp))
                  Text(inviteUrl.trim(), color = NeonBlueEnd, style = MaterialTheme.typography.labelMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                  if (parsedTags.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                      parsedTags.forEach { t ->
                        Text(
                          text = "#$t",
                          color = colors.textPrimary,
                          style = MaterialTheme.typography.labelSmall,
                          modifier = Modifier.clip(RoundedCornerShape(10.dp)).background(colors.chipInactiveBg).padding(horizontal = 8.dp, vertical = 4.dp),
                        )
                      }
                    }
                  }
                }
              }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Safety Pre-Check Card
            GlassCard(
              modifier = Modifier.fillMaxWidth(),
              borderColor =
                if (safetyResult?.isLikelySafe == false) BadgeRed.copy(alpha = 0.6f)
                else WhatsAppGreen.copy(alpha = 0.45f),
            ) {
              Column(modifier = Modifier.fillMaxWidth().padding(14.dp)) {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                      imageVector = if (safetyResult?.isLikelySafe == false) Icons.Rounded.WarningAmber else Icons.Rounded.VerifiedUser,
                      contentDescription = null,
                      tint = if (safetyResult?.isLikelySafe == false) BadgeRed else WhatsAppGreen,
                      modifier = Modifier.size(20.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(strings.aiRunSafetyCheckButton, color = colors.textPrimary, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                  }
                  if (safetyResult != null) {
                    Text(
                      text = "${safetyResult!!.safetyScore}%",
                      color = if (safetyResult!!.isLikelySafe) WhatsAppGreen else BadgeRed,
                      style = MaterialTheme.typography.labelLarge,
                      fontWeight = FontWeight.ExtraBold,
                    )
                  }
                }
                Spacer(modifier = Modifier.height(6.dp))
                if (isCheckingSafety) {
                  LinearProgressIndicator(color = NeonBlueEnd, modifier = Modifier.fillMaxWidth().height(4.dp))
                } else if (safetyResult != null) {
                  val res = safetyResult!!
                  Text(res.summary, color = colors.textSecondary, style = MaterialTheme.typography.bodySmall)
                  if (res.warnings.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(6.dp))
                    res.warnings.forEach { warn ->
                      Text("• $warn", color = CrownGold, style = MaterialTheme.typography.labelSmall)
                    }
                  }
                }
              }
            }

            if (!isEditing) {
              Spacer(modifier = Modifier.height(12.dp))
              GlassCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                  modifier = Modifier.fillMaxWidth().padding(12.dp),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Text(strings.pendingCountNotice, color = colors.textSecondary, style = MaterialTheme.typography.bodyMedium)
                  Text("$pendingCount / 5", color = if (pendingCount >= 5) BadgeRed else NeonBlueEnd, fontWeight = FontWeight.Bold)
                }
              }
            }
          }
        }

        if (stepError != null) {
          Spacer(modifier = Modifier.height(10.dp))
          Text(stepError!!, color = BadgeRed, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
        }
        Spacer(modifier = Modifier.height(16.dp))
      }

      // Bottom Wizard Controls
      Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        if (currentStep > 0) {
          OutlinedButton(
            onClick = {
              currentStep -= 1
              stepError = null
            },
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.weight(1f).height(52.dp).testTag("publish_prev_button"),
          ) {
            Text(strings.previousButton, fontWeight = FontWeight.Bold)
          }
        }

        if (currentStep < 3) {
          Button(
            onClick = {
              if (validateCurrentStep()) {
                currentStep += 1
              }
            },
            colors = ButtonDefaults.buttonColors(containerColor = NeonBlueStart),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.weight(1f).height(52.dp).testTag("publish_next_button"),
          ) {
            Text(strings.nextButton, color = Color.White, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
          }
        } else {
          NeonGradientButton(
            text =
              when {
                isSubmitting -> strings.loadingLabel
                isEditing -> strings.adminSaveButton
                else -> strings.createGroupButton
              },
            enabled = !isSubmitting && (isEditing || pendingCount < 5),
            gradientColors = listOf(NeonBlueEnd, NeonBlueStart, PurpleAccentStart, PurpleAccentEnd),
            onClick = ::submitAll,
            modifier = Modifier.weight(1f).testTag("publish_submit_button"),
          )
        }
      }
    }
  }

  // 3 Tones Modal Bottom Sheet
  if (showTonesSheet && threeTonesOptions.isNotEmpty()) {
    ModalBottomSheet(
      onDismissRequest = { showTonesSheet = false },
      containerColor = colors.surfaceElevated,
      contentColor = colors.textPrimary,
    ) {
      Column(
        modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 18.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Text(strings.aiChooseToneTitle, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        threeTonesOptions.forEach { opt ->
          val toneTitle =
            when (opt.toneId) {
              "formal" -> strings.aiToneFormalLabel
              "friendly" -> strings.aiToneFriendlyLabel
              else -> strings.aiToneEngagingLabel
            }
          GlassCard(
            modifier =
              Modifier
                .fillMaxWidth()
                .clickable {
                  shortDescription = opt.shortDescription.take(240)
                  fullDescription = opt.fullDescription.take(2000)
                  showTonesSheet = false
                  aiBannerMessage = strings.aiAutoFillSuccess
                },
          ) {
            Column(modifier = Modifier.fillMaxWidth().padding(14.dp)) {
              Text(toneTitle, color = NeonBlueEnd, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
              Spacer(modifier = Modifier.height(4.dp))
              Text(opt.shortDescription, color = colors.textPrimary, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
              Spacer(modifier = Modifier.height(4.dp))
              Text(opt.fullDescription, color = colors.textSecondary, style = MaterialTheme.typography.bodySmall)
            }
          }
        }
        Spacer(modifier = Modifier.height(20.dp))
      }
    }
  }

  // Inline Suggest Category Dialog
  if (showSuggestCatDialog) {
    SuggestCategoryDialog(
      parents = categories.filter { it.parentId.isBlank() },
      language = language,
      strings = strings,
      onDismiss = { showSuggestCatDialog = false },
      onSubmit = { nameAr, nameEn, nameFr, parentId, iconKey, colorHex ->
        scope.launch {
          onSuggestCategory(nameAr, nameEn, nameFr, parentId, iconKey, colorHex)
            .onSuccess {
              showSuggestCatDialog = false
              onShowMessage(strings.suggestCategorySuccessToast)
            }
            .onFailure { onShowMessage(it.localizedMessage ?: strings.errorTitle) }
        }
      },
    )
  }

  // 3D Badge Icon Picker Sheet
  if (showIconPickerSheet) {
    ModalBottomSheet(
      onDismissRequest = { showIconPickerSheet = false },
      containerColor = colors.surfaceElevated,
      contentColor = colors.textPrimary,
    ) {
      Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 10.dp)) {
        Text(strings.badgePickerTitle, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(12.dp))
        LazyVerticalGrid(
          columns = GridCells.Fixed(4),
          modifier = Modifier.fillMaxWidth().height(360.dp),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp),
          contentPadding = PaddingValues(bottom = 16.dp),
        ) {
          items(ALL_CURATED_ICON_KEYS) { key ->
            val theme = categoryVisualTheme(key)
            val isSelected = customIconKey == key
            Box(
              modifier =
                Modifier
                  .height(74.dp)
                  .clip(RoundedCornerShape(16.dp))
                  .background(Brush.verticalGradient(if (colors.isDark) theme.darkBg else theme.lightBg))
                  .border(
                    width = if (isSelected) 2.5.dp else 1.dp,
                    color = if (isSelected) NeonBlueEnd else theme.accent.copy(alpha = 0.45f),
                    shape = RoundedCornerShape(16.dp),
                  )
                  .clickable {
                    customIconKey = key
                    showIconPickerSheet = false
                  },
              contentAlignment = Alignment.Center,
            ) {
              CategoryIcon3D(iconKey = key, size = 44.dp)
            }
          }
        }
      }
    }
  }
}

@Composable
private fun PublishAiMiniPill(
  label: String,
  icon: ImageVector = Icons.Rounded.AutoAwesome,
  enabled: Boolean,
  onClick: () -> Unit,
) {
  val colors = LocalGroupHubColors.current
  Row(
    modifier =
      Modifier
        .clip(RoundedCornerShape(12.dp))
        .background(if (enabled) colors.chipInactiveBg else colors.chipInactiveBg.copy(alpha = 0.4f))
        .border(1.dp, NeonBlueEnd.copy(alpha = if (enabled) 0.45f else 0.15f), RoundedCornerShape(12.dp))
        .clickable(enabled = enabled, onClick = onClick)
        .padding(horizontal = 10.dp, vertical = 7.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Icon(icon, null, tint = if (enabled) NeonBlueEnd else colors.textMuted, modifier = Modifier.size(14.dp))
    Spacer(modifier = Modifier.width(5.dp))
    Text(
      text = label,
      color = if (enabled) colors.textPrimary else colors.textMuted,
      style = MaterialTheme.typography.labelSmall,
      fontWeight = FontWeight.SemiBold,
    )
  }
}

@Composable
private fun StatusFeedbackRow(
  icon: ImageVector,
  text: String,
  tint: Color,
) {
  Row(verticalAlignment = Alignment.CenterVertically) {
    Icon(icon, null, tint = tint, modifier = Modifier.size(18.dp))
    Spacer(modifier = Modifier.width(6.dp))
    Text(text = text, color = tint, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
  }
}

@Composable
private fun FieldLabel(text: String) {
  val colors = LocalGroupHubColors.current
  Text(text = text, color = colors.textPrimary, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
  Spacer(modifier = Modifier.height(6.dp))
}

@Composable
private fun FieldLabelWithCounter(
  text: String,
  count: Int,
  max: Int,
) {
  val colors = LocalGroupHubColors.current
  Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
    Text(text = text, color = colors.textPrimary, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
    Text(text = "$count/$max", color = if (count >= max) CrownGold else colors.textMuted, style = MaterialTheme.typography.labelSmall)
  }
  Spacer(modifier = Modifier.height(6.dp))
}

@Composable
private fun GlassInputBox(
  value: String,
  onValueChange: (String) -> Unit,
  placeholder: String,
  singleLine: Boolean,
  testTag: String,
  modifier: Modifier = Modifier,
  minHeightDp: Int = 52,
  keyboardType: KeyboardType = KeyboardType.Text,
) {
  val colors = LocalGroupHubColors.current
  val shape = RoundedCornerShape(16.dp)
  Box(
    modifier =
      modifier
        .fillMaxWidth()
        .height(minHeightDp.dp)
        .clip(shape)
        .background(colors.inputBg)
        .border(1.dp, colors.cardBorder, shape)
        .padding(horizontal = 14.dp, vertical = 14.dp),
    contentAlignment = if (singleLine) Alignment.CenterStart else Alignment.TopStart,
  ) {
    Box(modifier = Modifier.fillMaxWidth()) {
      if (value.isEmpty()) {
        Text(placeholder, color = colors.textMuted, style = MaterialTheme.typography.bodyLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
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
