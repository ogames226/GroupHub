package com.example.i18n

import androidx.compose.runtime.Immutable

enum class AppLanguage(val code: String, val nativeLabel: String) {
  ARABIC("ar", "العربية"),
  ENGLISH("en", "English"),
  FRENCH("fr", "Français");

  companion object {
    fun fromCode(code: String?): AppLanguage =
      entries.firstOrNull { it.code == code } ?: ARABIC
  }
}

@Immutable
interface AppStrings {
  val appName: String
  val tagline: String
  val promoTitle: String
  val promoSubtitle: String
  val searchPlaceholder: String
  val filterAll: String
  val filterWhatsApp: String
  val filterTelegram: String
  val clearCategoryFilter: String
  val memberUnit: String
  val joinsUnit: String
  val emptyGroupsTitle: String
  val emptyGroupsHint: String
  val loadingLabel: String
  val errorTitle: String
  val retryButton: String
  val offlineBannerText: String
  val loadMoreButton: String
  val tabGroups: String
  val tabNotifications: String
  val tabFavorites: String
  val tabSettings: String
  val publishActionLabel: String
  val categoriesTitle: String
  val categoriesEmptyTitle: String
  val categoriesEmptyHint: String
  val browseAllCategories: String
  val featuredSectionTitle: String
  val newSectionTitle: String
  val trendingSectionTitle: String
  val recentlyViewedTitle: String
  val similarGroupsTitle: String
  val filtersAndSortTitle: String
  val sortLabel: String
  val sortNewest: String
  val sortMostJoined: String
  val sortMostMembers: String
  val filterLanguageLabel: String
  val filterCountryLabel: String
  val resetFilters: String
  val applyFilters: String
  val countrySa: String
  val countryEg: String
  val countryMa: String
  val countryDz: String
  val countryAe: String
  val countryIq: String
  val countryJo: String
  val countryKw: String
  val countryIntl: String
  val visibilityPublic: String
  val joinGroupButton: String
  val additionalInfoTitle: String
  val createdAtLabel: String
  val languageLabel: String
  val countryLabel: String
  val inviteLinkLabel: String
  val qrCodeLabel: String
  val qrDialogSubtitle: String
  val copyLinkLabel: String
  val reportButtonLabel: String
  val reportSheetTitle: String
  val reportNotePlaceholder: String
  val submitReportButton: String
  val reportSubmittedToast: String
  val reportDuplicateError: String
  val reportReasonBrokenLink: String
  val reportReasonSpam: String
  val reportReasonScam: String
  val reportReasonInappropriate: String
  val reportReasonWrongCategory: String
  val reportReasonOther: String
  val copiedLinkToast: String
  val couldNotOpenLink: String
  val shareGroupText: String
  val publishTitle: String
  val addGroupPhotoTitle: String
  val addGroupPhotoSubtitle: String
  val photoSelectedLabel: String
  val imageUrlLabel: String
  val imageUrlPlaceholder: String
  val groupNameLabel: String
  val groupNamePlaceholder: String
  val descriptionOptionalLabel: String
  val descriptionPlaceholder: String
  val fullDescriptionLabel: String
  val fullDescriptionPlaceholder: String
  val platformLabel: String
  val categoryLabel: String
  val tagsLabel: String
  val tagsPlaceholder: String
  val memberCountLabel: String
  val inviteUrlLabel: String
  val inviteUrlPlaceholder: String
  val createGroupButton: String
  val errorNameRequired: String
  val errorCategoryRequired: String
  val errorInviteInvalid: String
  val errorDuplicateInvite: String
  val publishPendingSuccessToast: String
  val publishApprovedSuccessToast: String
  val notificationsTitle: String
  val groupNotificationsTitle: String
  val groupNotificationsSub: String
  val notificationSoundTitle: String
  val notificationSoundSub: String
  val featuredNotificationsTitle: String
  val featuredNotificationsSub: String
  val notificationModesTitle: String
  val modeAll: String
  val modeFeatured: String
  val modeSilent: String
  val recentAlertsTitle: String
  val emptyAlertsTitle: String
  val markAllRead: String
  val tonePickerTitle: String
  val tonePulse: String
  val toneAurora: String
  val toneChime: String
  val favoritesTitle: String
  val favoritesEmptyTitle: String
  val favoritesEmptySubtitle: String
  val settingsTitle: String
  val profileName: String
  val profileGuestRole: String
  val profileAdminRole: String
  val settingsAdmin: String
  val settingsAdminLoginHint: String
  val settingsAdminPanelHint: String
  val settingsLanguage: String
  val settingsAppearance: String
  val darkModeLabel: String
  val lightModeLabel: String
  val settingsPrivacy: String
  val settingsAbout: String
  val selectLanguageTitle: String
  val privacySafeLinks: String
  val privacySafeLinksSub: String
  val privacyHideBadge: String
  val privacyHideBadgeSub: String
  val privacyClearSearches: String
  val privacyClearedToast: String
  val aboutDescription: String
  val aboutVersionLabel: String
  val adminLoginTitle: String
  val adminLoginSubtitle: String
  val emailLabel: String
  val emailPlaceholder: String
  val passwordLabel: String
  val passwordPlaceholder: String
  val signInButton: String
  val resetPasswordButton: String
  val resetPasswordSentToast: String
  val errorEmailRequired: String
  val errorPasswordRequired: String
  val errorNotAdmin: String
  val adminPanelTitle: String
  val adminLogoutButton: String
  val adminTabDashboard: String
  val adminTabGroups: String
  val adminTabSubmissions: String
  val adminTabReports: String
  val adminTabCategories: String
  val adminTabAnnouncements: String
  val statTotalGroups: String
  val statPendingSubmissions: String
  val statOpenReports: String
  val statJoinClicks: String
  val addDefaultCategoriesButton: String
  val defaultCategoriesAddedToast: String
  val adminAddGroup: String
  val adminEditGroup: String
  val adminSaveButton: String
  val adminApproveButton: String
  val adminRejectButton: String
  val adminVerifyLabel: String
  val adminFeatureLabel: String
  val adminVisibleLabel: String
  val adminDeleteLabel: String
  val adminDismissReport: String
  val adminHideGroup: String
  val adminDeleteGroup: String
  val adminAddCategory: String
  val adminEditCategory: String
  val categoryNameArLabel: String
  val categoryNameEnLabel: String
  val categoryNameFrLabel: String
  val categoryIconLabel: String
  val adminPublishAnnouncement: String
  val announcementTitleLabel: String
  val announcementBodyLabel: String
  val announcementPublishedToast: String
  val statusAll: String
  val statusApproved: String
  val statusPending: String
  val statusRejected: String
  val noPendingSubmissions: String
  val noOpenReports: String
  val backContentDesc: String
  val shareContentDesc: String
  val moreContentDesc: String
  val favoriteToggleDesc: String
  val closeLabel: String
  val searchCategoriesPlaceholder: String
  val groupsCountSuffix: String
  val pickPhotoFromDevice: String
  val chooseBadgeIcon: String
  val aiAutoSelectIcon: String
  val badgePickerTitle: String
  val aiAutoFillButton: String
  val aiAutoFillSubtitle: String
  val aiGeneratingLabel: String
  val aiAutoFillSuccess: String
  val aiNeedInputHint: String
  val aiAssistantTitle: String
  val aiAssistantSubtitle: String
  val aiAssistantPlaceholder: String
  val aiAssistantAskButton: String
  val aiAssistantEmptyHint: String
  val aiVerifiedSafeBadge: String
  val aiSafetyReviewWarning: String
  val aiSafetyScoreLabel: String
  val aiToolsTitle: String
  val aiSummarizeBulletsButton: String
  val aiTranslateArButton: String
  val aiTranslateEnButton: String
  val aiTranslateFrButton: String
  val weeklyTopTenTitle: String
  val randomDiscoveryButton: String
  val pulseTrendingToday: String
  val pulseHighEngagement: String
  val pulseLinkChecked: String
  val scanQrTooltip: String
  val scanQrTitle: String
  val scanQrSubtitle: String
  val scanQrCameraPermissionHint: String
  val scanQrGrantPermission: String
  val scanQrPickImage: String
  val scanQrNotFoundError: String
  val scanQrInvalidInvite: String
  val saveQrButton: String
  val shareQrButton: String
  val qrSavedToast: String
  val ratingsAndReviewsTitle: String
  val noReviewsYet: String
  val addReviewTitle: String
  val submitReviewButton: String
  val reviewSubmittedToast: String
  val reviewCommentPlaceholder: String
  val chipVeryActive: String
  val chipHelpful: String
  val chipGreatAdmins: String
  val chipLinkWorks: String
  val quickBrokenLinkReport: String
  val myListsTitle: String
  val folderAll: String
  val folderGeneral: String
  val folderStudy: String
  val folderWork: String
  val folderEntertainment: String
  val newFolderButton: String
  val newFolderTitle: String
  val newFolderPlaceholder: String
  val moveToFolderTitle: String
  val exportListsButton: String
  val safetyChecklistTitle: String
  val safetyChecklistRule1: String
  val safetyChecklistRule2: String
  val safetyChecklistRule3: String
  val proceedToJoinButton: String
  val contributorCardTitle: String
  val levelBeginner: String
  val levelExplorer: String
  val levelAmbassador: String
  val statSubmissionsLabel: String
  val statReviewsLabel: String
  val statReportsLabel: String
  val uploadingImageLabel: String
  val pickFromDeviceFiles: String
  val coverImageLabel: String
  val pickCoverFromDevice: String
  val pasteCoverUrl: String
  val removeCover: String
  val coverDataTooLarge: String
  val starLabelPoor: String
  val starLabelFair: String
  val starLabelGood: String
  val starLabelVeryGood: String
  val starLabelExcellent: String
  val sortReviewsNewest: String
  val sortReviewsHighest: String
  val editReview: String
  val deleteReview: String
  val reportReview: String
  val ratingDistributionTitle: String
  val myReviewTitle: String
  val updateReviewButton: String
  val myGroupsTitle: String
  val statusPendingLabel: String
  val statusApprovedLabel: String
  val statusRejectedLabel: String
  val rejectionReasonLabel: String
  val maxPendingLimitReached: String
  val draftSavedToast: String
  val stepLinkTitle: String
  val stepDetailsTitle: String
  val stepCoverTitle: String
  val stepReviewTitle: String
  val nextButton: String
  val previousButton: String
  val searchHistoryTitle: String
  val listViewLabel: String
  val gridViewLabel: String
  val openInWhatsApp: String
  val openInTelegram: String
  val openInBrowserConfirm: String
  val cancelLabel: String
  val languageSwitchedToast: String
  val rejectReasonPrompt: String
  val adminTabReviewReports: String
  val starPromptSelect: String
  val reviewUpdatedToast: String
  val reviewDeletedToast: String
  val reviewReportedToast: String
  val reportReviewConfirmPrompt: String
  val pasteFromClipboard: String
  val linkValidLabel: String
  val linkCheckingDuplicate: String
  val linkUniqueLabel: String
  val coverUrlHttpsError: String
  val editPendingGroupTitle: String
  val resubmitGroupButton: String
  val deleteGroupConfirmTitle: String
  val deleteGroupConfirmBody: String
  val myGroupsEmptyTitle: String
  val myGroupsEmptyHint: String
  val pendingCountNotice: String
  val discardDraftButton: String
  val draftRestoredLabel: String
  val adminTabReviews: String
  val noReviewsToModerate: String
  val noReviewReports: String
  val adminDeleteReview: String
  val brokenLinkQuickTooltip: String
  val confirmJoinMessage: String
  val clearSearchHistory: String

  // Channels & Post Types
  val postTypeLabel: String
  val postTypeGroup: String
  val postTypeChannel: String
  val filterGroupsOnly: String
  val filterChannelsOnly: String
  val subscribersUnit: String
  val followChannelButton: String
  val openChannelInWhatsApp: String
  val openChannelInTelegram: String
  val reportReasonWrongType: String

  // Import from link
  val importFromLinkButton: String
  val importingLinkLabel: String
  val importLinkSuccessToast: String
  val importLinkFailedToast: String

  // AI Enhancements & Quota
  val aiQuotaRemainingFormat: String
  val aiQuotaExceededToast: String
  val aiGenerateThreeTonesButton: String
  val aiToneFormalLabel: String
  val aiToneFriendlyLabel: String
  val aiToneEngagingLabel: String
  val aiChooseToneTitle: String
  val aiRewriteTextButton: String
  val aiSuggestCatTagsButton: String
  val aiDetectLanguageButton: String
  val aiDetectedLanguageToast: String
  val aiSmartSearchButton: String
  val aiSmartSearchHint: String
  val aiSmartSearchAppliedToast: String
  val aiRunSafetyCheckButton: String

  // My Posts & Immediate Edits
  val myPostsTitle: String
  val ownerNoteLabel: String
  val immediateEditSuccessToast: String
  val inviteChangePendingHint: String
  val editPostTitle: String
  val tagsMaxThreeHint: String

  // Categories Enhancements
  val suggestCategoryButton: String
  val suggestCategoryTitle: String
  val suggestCategorySuccessToast: String
  val categoryColorLabel: String
  val parentCategoryLabel: String
  val noParentCategoryLabel: String
  val subcategoriesCountLabel: String
  val mergeCategoriesTitle: String
  val mergeSourceLabel: String
  val mergeTargetLabel: String
  val mergeCategoriesButton: String
  val mergeCategoriesSuccessToast: String
  val categorySuggestionsTitle: String
  val noCategorySuggestions: String

  // Admin Additions & Grouped Reports
  val fixOldPostsButton: String
  val fixedOldPostsToast: String
  val sendOwnerNoteButton: String
  val ownerNotePrompt: String
  val ownerNoteSentToast: String
  val reportsCountBadge: String
  val statCategorySuggestions: String

  // Extra Features (Share Card & Remind Me Later)
  val shareCardButton: String
  val shareCardTitle: String
  val remindLaterButton: String
  val remindLaterSavedLabel: String
  val remindLaterSavedToast: String
  val remindLaterRemovedToast: String
  val remindLaterTabTitle: String
  val remindLaterEmptyTitle: String
  val remindLaterEmptyHint: String

  // AI Auto-Publish & Expanded Features
  val publishAutoApprovedToast: String
  val instantShareTitle: String
  val instantShareSubtitle: String
  val instantShareButton: String
  val aiStepValidatingLink: String
  val aiStepImportingMeta: String
  val aiStepSafetyAudit: String
  val aiStepPublishing: String
  val autoPublishedSuccessTitle: String
  val autoPublishedOpenPost: String
  val autoPublishedEditFull: String
  val duplicateFoundNotice: String
  val openExistingPost: String
  val queuedForReviewNotice: String
  val sortTopRated: String
  val verifiedOnlyFilter: String
  val dailySpotlightTitle: String
  val quickStatsGroups: String
  val quickStatsChannels: String
  val quickStatsVerified: String
  val copyFormattedInvite: String
  val formattedInviteCopiedToast: String
  val achievementsTitle: String
  val badgeFirstPost: String
  val badgeReviewer: String
  val badgeGuardian: String
  val badgeExplorer: String
}

fun stringsFor(language: AppLanguage): AppStrings =
  when (language) {
    AppLanguage.ARABIC -> ArabicStrings
    AppLanguage.ENGLISH -> EnglishStrings
    AppLanguage.FRENCH -> FrenchStrings
  }

@Immutable
private object ArabicStrings : AppStrings {
  override val appName = "GroupHub"
  override val tagline = "Find · Join · Connect"
  override val promoTitle = "اكتشف أفضل المجموعات الآن!"
  override val promoSubtitle = "انضم إلى مجتمعك المفضل بسهولة"
  override val searchPlaceholder = "البحث عن مجموعات..."
  override val filterAll = "الكل"
  override val filterWhatsApp = "واتساب"
  override val filterTelegram = "تلغرام"
  override val clearCategoryFilter = "إزالة الفلتر"
  override val memberUnit = "عضو"
  override val joinsUnit = "انضمام"
  override val emptyGroupsTitle = "لا توجد مجموعات حالياً"
  override val emptyGroupsHint = "جرّب تغيير البحث أو الفلاتر، أو اقترح مجموعة جديدة"
  override val loadingLabel = "جاري التحميل..."
  override val errorTitle = "تعذر تحميل البيانات"
  override val retryButton = "إعادة المحاولة"
  override val offlineBannerText = "أنت غير متصل بالإنترنت — يتم عرض البيانات المحفوظة مؤقتاً"
  override val loadMoreButton = "تحميل المزيد"
  override val tabGroups = "المجموعات"
  override val tabNotifications = "الإشعارات"
  override val tabFavorites = "المفضلة"
  override val tabSettings = "الإعدادات"
  override val publishActionLabel = "نشر مجموعة جديدة"
  override val categoriesTitle = "الفئات"
  override val categoriesEmptyTitle = "لا توجد فئات متاحة حالياً"
  override val categoriesEmptyHint = "سيتم عرض الفئات فور إضافتها من لوحة الإدارة"
  override val browseAllCategories = "أو تصفح جميع الفئات"
  override val featuredSectionTitle = "مجموعات مميزة"
  override val newSectionTitle = "أضيف حديثاً"
  override val trendingSectionTitle = "الأكثر انضماماً"
  override val recentlyViewedTitle = "شوهدت مؤخراً"
  override val similarGroupsTitle = "مجموعات مشابهة"
  override val filtersAndSortTitle = "التصفية والترتيب"
  override val sortLabel = "ترتيب حسب"
  override val sortNewest = "الأحدث"
  override val sortMostJoined = "الأكثر انضماماً"
  override val sortMostMembers = "الأكثر أعضاءً"
  override val filterLanguageLabel = "لغة المجموعة"
  override val filterCountryLabel = "الدولة"
  override val resetFilters = "إعادة ضبط"
  override val applyFilters = "تطبيق"
  override val countrySa = "السعودية"
  override val countryEg = "مصر"
  override val countryMa = "المغرب"
  override val countryDz = "الجزائر"
  override val countryAe = "الإمارات"
  override val countryIq = "العراق"
  override val countryJo = "الأردن"
  override val countryKw = "الكويت"
  override val countryIntl = "عالمي"
  override val visibilityPublic = "عامة"
  override val joinGroupButton = "انضم إلى المجموعة"
  override val additionalInfoTitle = "معلومات إضافية"
  override val createdAtLabel = "تم الإنشاء في"
  override val languageLabel = "اللغة"
  override val countryLabel = "الدولة"
  override val inviteLinkLabel = "رابط الدعوة"
  override val qrCodeLabel = "رمز QR"
  override val qrDialogSubtitle = "امسح الرمز للانضمام أو مشاركة الرابط"
  override val copyLinkLabel = "نسخ الرابط"
  override val reportButtonLabel = "إبلاغ"
  override val reportSheetTitle = "الإبلاغ عن المجموعة"
  override val reportNotePlaceholder = "أضف ملاحظة اختيارية توضح سبب البلاغ..."
  override val submitReportButton = "إرسال البلاغ"
  override val reportSubmittedToast = "تم استلام بلاغك بنجاح"
  override val reportDuplicateError = "لقد أبلغت عن هذه المجموعة مسبقاً"
  override val reportReasonBrokenLink = "رابط معطل أو منتهي"
  override val reportReasonSpam = "رسائل مزعجة (سبام)"
  override val reportReasonScam = "احتيال أو روابط مشبوهة"
  override val reportReasonInappropriate = "محتوى غير لائق"
  override val reportReasonWrongCategory = "فئة غير مناسبة"
  override val reportReasonOther = "سبب آخر"
  override val copiedLinkToast = "تم نسخ رابط الدعوة"
  override val couldNotOpenLink = "تعذّر فتح الرابط"
  override val shareGroupText = "انضم إلى مجموعة"
  override val publishTitle = "نشر مجموعة جديدة"
  override val addGroupPhotoTitle = "أضف صورة المجموعة"
  override val addGroupPhotoSubtitle = "يفضل صورة واضحة ومميزة"
  override val photoSelectedLabel = "تم اختيار صورة للمجموعة (اضغط للتغيير)"
  override val imageUrlLabel = "رابط صورة المجموعة (اختياري)"
  override val imageUrlPlaceholder = "https://..."
  override val groupNameLabel = "اسم المجموعة"
  override val groupNamePlaceholder = "أدخل اسم المجموعة..."
  override val descriptionOptionalLabel = "الوصف المختصر"
  override val descriptionPlaceholder = "اكتب وصفاً مختصراً عن مجموعتك..."
  override val fullDescriptionLabel = "الوصف التفصيلي"
  override val fullDescriptionPlaceholder = "اشرح محتوى المجموعة وقواعدها..."
  override val platformLabel = "المنصة"
  override val categoryLabel = "الفئة"
  override val tagsLabel = "الوسوم (مفصولة بفاصلة)"
  override val tagsPlaceholder = "تقنية, تطبيقات, شروحات"
  override val memberCountLabel = "عدد الأعضاء التقريبي"
  override val inviteUrlLabel = "رابط الدعوة"
  override val inviteUrlPlaceholder = "https://chat.whatsapp.com/... أو https://t.me/..."
  override val createGroupButton = "إنشاء المجموعة"
  override val errorNameRequired = "اسم المجموعة مطلوب"
  override val errorCategoryRequired = "يرجى اختيار فئة"
  override val errorInviteInvalid = "الرابط يجب أن يكون من chat.whatsapp.com أو whatsapp.com/channel أو t.me"
  override val errorDuplicateInvite = "رابط الدعوة هذا مضاف مسبقاً في الدليل"
  override val publishPendingSuccessToast = "تم إرسال مجموعتك للمراجعة بنجاح!"
  override val publishApprovedSuccessToast = "تم نشر المجموعة مباشرة في الدليل!"
  override val notificationsTitle = "الإشعارات"
  override val groupNotificationsTitle = "إشعارات المجموعات"
  override val groupNotificationsSub = "تلقي إشعارات عند وجود إعلانات جديدة"
  override val notificationSoundTitle = "صوت الإشعار"
  override val notificationSoundSub = "اختر نغمة الإشعار"
  override val featuredNotificationsTitle = "إشعارات المميز"
  override val featuredNotificationsSub = "إشعارات المجموعات المفضلة فقط"
  override val notificationModesTitle = "أوضاع الإشعارات"
  override val modeAll = "الكل"
  override val modeFeatured = "المميز"
  override val modeSilent = "الصامت"
  override val recentAlertsTitle = "الإعلانات والتنبيهات"
  override val emptyAlertsTitle = "لا توجد تنبيهات جديدة"
  override val markAllRead = "تحديد الكل كمقروء"
  override val tonePickerTitle = "نغمة الإشعار"
  override val tonePulse = "نبضة نيون"
  override val toneAurora = "شفق سماوي"
  override val toneChime = "رنين هادئ"
  override val favoritesTitle = "المفضلة"
  override val favoritesEmptyTitle = "لا توجد مجموعات مفضلة بعد"
  override val favoritesEmptySubtitle = "اضغط على النجمة بجانب أي مجموعة لحفظها محلياً هنا"
  override val settingsTitle = "الإعدادات"
  override val profileName = "GroupHub"
  override val profileGuestRole = "حساب مستخدم"
  override val profileAdminRole = "مشرف النظام"
  override val settingsAdmin = "الإدارة"
  override val settingsAdminLoginHint = "تسجيل دخول المشرف"
  override val settingsAdminPanelHint = "فتح لوحة التحكم"
  override val settingsLanguage = "اللغة"
  override val settingsAppearance = "المظهر"
  override val darkModeLabel = "الوضع الداكن"
  override val lightModeLabel = "الوضع الفاتح"
  override val settingsPrivacy = "الخصوصية والأمان"
  override val settingsAbout = "حول التطبيق"
  override val selectLanguageTitle = "اختر اللغة"
  override val privacySafeLinks = "فحص روابط الدعوة الآمنة"
  override val privacySafeLinksSub = "التحقق من روابط WhatsApp و Telegram قبل الفتح"
  override val privacyHideBadge = "إخفاء شارة المشرف"
  override val privacyHideBadgeSub = "عدم عرض شارة المشرف في الواجهة"
  override val privacyClearSearches = "مسح سجل البحث والمشاهدة"
  override val privacyClearedToast = "تم مسح السجل بنجاح"
  override val aboutDescription = "دليل متكامل لاكتشاف والانضمام إلى أفضل مجتمعات ومجموعات واتساب وتلغرام."
  override val aboutVersionLabel = "الإصدار 2.0.0"
  override val adminLoginTitle = "دخول الإدارة"
  override val adminLoginSubtitle = "سجّل الدخول بحساب المشرف المسجل في Firebase"
  override val emailLabel = "البريد الإلكتروني"
  override val emailPlaceholder = "admin@example.com"
  override val passwordLabel = "كلمة المرور"
  override val passwordPlaceholder = "••••••••"
  override val signInButton = "تسجيل الدخول"
  override val resetPasswordButton = "نسيت كلمة المرور؟"
  override val resetPasswordSentToast = "تم إرسال رابط استعادة كلمة المرور إلى بريدك"
  override val errorEmailRequired = "يرجى إدخال البريد الإلكتروني"
  override val errorPasswordRequired = "يرجى إدخال كلمة المرور"
  override val errorNotAdmin = "هذا الحساب غير مخوّل بصلاحيات الإدارة"
  override val adminPanelTitle = "لوحة الإدارة"
  override val adminLogoutButton = "تسجيل الخروج"
  override val adminTabDashboard = "الرئيسية"
  override val adminTabGroups = "المجموعات"
  override val adminTabSubmissions = "الطلبات"
  override val adminTabReports = "البلاغات"
  override val adminTabCategories = "الفئات"
  override val adminTabAnnouncements = "الإعلانات"
  override val statTotalGroups = "إجمالي المجموعات"
  override val statPendingSubmissions = "طلبات قيد المراجعة"
  override val statOpenReports = "بلاغات مفتوحة"
  override val statJoinClicks = "نقرات الانضمام"
  override val addDefaultCategoriesButton = "إضافة الفئات الافتراضية (21 فئة)"
  override val defaultCategoriesAddedToast = "تمت إضافة الفئات الافتراضية بنجاح"
  override val adminAddGroup = "إضافة مجموعة"
  override val adminEditGroup = "تعديل المجموعة"
  override val adminSaveButton = "حفظ التغييرات"
  override val adminApproveButton = "قبول"
  override val adminRejectButton = "رفض"
  override val adminVerifyLabel = "موثّقة"
  override val adminFeatureLabel = "مميزة / مثبتة"
  override val adminVisibleLabel = "مرئية"
  override val adminDeleteLabel = "حذف"
  override val adminDismissReport = "تجاهل البلاغ"
  override val adminHideGroup = "إخفاء المجموعة"
  override val adminDeleteGroup = "حذف المجموعة"
  override val adminAddCategory = "إضافة فئة"
  override val adminEditCategory = "تعديل الفئة"
  override val categoryNameArLabel = "الاسم بالعربية"
  override val categoryNameEnLabel = "الاسم بالإنجليزية"
  override val categoryNameFrLabel = "الاسم بالفرنسية"
  override val categoryIconLabel = "الأيقونة"
  override val adminPublishAnnouncement = "نشر إعلان داخل التطبيق"
  override val announcementTitleLabel = "عنوان الإعلان"
  override val announcementBodyLabel = "نص الإعلان"
  override val announcementPublishedToast = "تم نشر الإعلان بنجاح"
  override val statusAll = "الكل"
  override val statusApproved = "مقبولة"
  override val statusPending = "معلقة"
  override val statusRejected = "مرفوضة"
  override val noPendingSubmissions = "لا توجد طلبات مراجعة حالياً"
  override val noOpenReports = "لا توجد بلاغات مفتوحة حالياً"
  override val backContentDesc = "رجوع"
  override val shareContentDesc = "مشاركة"
  override val moreContentDesc = "المزيد"
  override val favoriteToggleDesc = "تبديل المفضلة"
  override val closeLabel = "إغلاق"
  override val searchCategoriesPlaceholder = "البحث عن فئة..."
  override val groupsCountSuffix = "مجموعات"
  override val pickPhotoFromDevice = "اختيار صورة من الجهاز"
  override val chooseBadgeIcon = "اختيار شعار ثلاثي الأبعاد"
  override val aiAutoSelectIcon = "أيقونة بالذكاء الاصطناعي"
  override val badgePickerTitle = "اختر أيقونة أو شعاراً (30+)"
  override val aiAutoFillButton = "✨ تعبئة ذكية بالذكاء الاصطناعي"
  override val aiAutoFillSubtitle = "أدخل اسم المجموعة أو الرابط لتوليد الفئة والوصف والوسوم تلقائياً"
  override val aiGeneratingLabel = "جاري التحليل بالذكاء الاصطناعي..."
  override val aiAutoFillSuccess = "تمت التعبئة الذكية بنجاح!"
  override val aiNeedInputHint = "أدخل اسم المجموعة أو رابط الدعوة أولاً"
  override val aiAssistantTitle = "مساعد GroupHub الذكي"
  override val aiAssistantSubtitle = "صف المجتمع أو الاهتمام الذي تبحث عنه"
  override val aiAssistantPlaceholder = "مثال: برمجة تطبيقات أو وظائف عمل حر..."
  override val aiAssistantAskButton = "اقتراح مجموعات"
  override val aiAssistantEmptyHint = "اكتب اهتماماتك وسيقوم الذكاء الاصطناعي بترشيح وترتيب أفضل المجموعات لك"
  override val aiVerifiedSafeBadge = "تم التحقق من أمانه بالذكاء الاصطناعي"
  override val aiSafetyReviewWarning = "تنبيه جودة / أمان الذكاء الاصطناعي"
  override val aiSafetyScoreLabel = "تقييم أمان الذكاء الاصطناعي"
  override val aiToolsTitle = "أدوات الذكاء الاصطناعي"
  override val aiSummarizeBulletsButton = "تلخيص في 3 نقاط"
  override val aiTranslateArButton = "العربية"
  override val aiTranslateEnButton = "English"
  override val aiTranslateFrButton = "Français"
  override val weeklyTopTenTitle = "🔥 الأكثر انضماماً هذا الأسبوع"
  override val randomDiscoveryButton = "🎲 اكتشف قروب عشوائي"
  override val pulseTrendingToday = "🔥 رائج اليوم"
  override val pulseHighEngagement = "⚡ تفاعل عالي"
  override val pulseLinkChecked = "✅ تم فحص الرابط"
  override val scanQrTooltip = "مسح رمز QR"
  override val scanQrTitle = "مسح رمز QR للمجموعة"
  override val scanQrSubtitle = "وجّه الكاميرا نحو الرمز أو اختر صورة من جهازك"
  override val scanQrCameraPermissionHint = "فعّل الكاميرا للمسح المباشر أو امسح من صورة بالمعرض"
  override val scanQrGrantPermission = "تفعيل الكاميرا"
  override val scanQrPickImage = "مسح من صورة"
  override val scanQrNotFoundError = "لم يتم العثور على رمز QR في الصورة"
  override val scanQrInvalidInvite = "الرمز لا يحتوي على رابط واتساب أو تلغرام صالح"
  override val saveQrButton = "حفظ الصورة"
  override val shareQrButton = "مشاركة QR"
  override val qrSavedToast = "تم حفظ صورة QR في المعرض"
  override val ratingsAndReviewsTitle = "التقييمات والآراء"
  override val noReviewsYet = "لا توجد تقييمات بعد — كن أول من يقيّم!"
  override val addReviewTitle = "أضف تقييمك للمجموعة"
  override val submitReviewButton = "إرسال التقييم"
  override val reviewSubmittedToast = "شكراً لك! تم حفظ تقييمك"
  override val reviewCommentPlaceholder = "اكتب رأيك باختصار (اختياري)..."
  override val chipVeryActive = "نشيط جداً"
  override val chipHelpful = "مفيد"
  override val chipGreatAdmins = "إدارة ممتازة"
  override val chipLinkWorks = "الرابط يعمل"
  override val quickBrokenLinkReport = "تبليغ سريع: رابط معطل"
  override val myListsTitle = "مجموعاتي"
  override val folderAll = "الكل"
  override val folderGeneral = "عام"
  override val folderStudy = "دراسة"
  override val folderWork = "عمل"
  override val folderEntertainment = "ترفيه"
  override val newFolderButton = "مجلد جديد"
  override val newFolderTitle = "إنشاء مجلد مخصص"
  override val newFolderPlaceholder = "اسم المجلد (مثل: برمجة)..."
  override val moveToFolderTitle = "نقل إلى مجلد"
  override val exportListsButton = "تصدير / نسخ احتياطي"
  override val safetyChecklistTitle = "إرشادات الأمان وقوانين الانضمام"
  override val safetyChecklistRule1 = "لا تشارك أبداً رموز التحقق OTP أو كلمات المرور أو البيانات البنكية."
  override val safetyChecklistRule2 = "التزم بقوانين المجموعة واحترم المشرفين والأعضاء."
  override val safetyChecklistRule3 = "تأكد من صحة رابط واتساب أو تلغرام الرسمي قبل التفاعل."
  override val proceedToJoinButton = "متابعة والانضمام للمجموعة"
  override val contributorCardTitle = "مستوى المساهمة"
  override val levelBeginner = "مبتدئ"
  override val levelExplorer = "مستكشف"
  override val levelAmbassador = "سفير المجتمع"
  override val statSubmissionsLabel = "المقترحة"
  override val statReviewsLabel = "التقييمات"
  override val statReportsLabel = "البلاغات"
  override val uploadingImageLabel = "جاري ضغط ورفع الصورة..."
  override val pickFromDeviceFiles = "رفع من ملفات الجهاز"
  override val coverImageLabel = "صورة الغلاف"
  override val pickCoverFromDevice = "اختيار غلاف من الجهاز"
  override val pasteCoverUrl = "أو لصق رابط الغلاف (https)"
  override val removeCover = "إزالة الغلاف"
  override val coverDataTooLarge = "حجم الغلاف كبير جداً، يجدر تصغيره"
  override val starLabelPoor = "سيء جداً"
  override val starLabelFair = "مقبول"
  override val starLabelGood = "جيد"
  override val starLabelVeryGood = "جيد جداً"
  override val starLabelExcellent = "ممتاز"
  override val sortReviewsNewest = "الأحدث"
  override val sortReviewsHighest = "الأعلى تقييماً"
  override val editReview = "تعديل التقييم"
  override val deleteReview = "حذف التقييم"
  override val reportReview = "إبلاغ عن التقييم"
  override val ratingDistributionTitle = "توزيع التقييمات"
  override val myReviewTitle = "تقييمك"
  override val updateReviewButton = "تحديث التقييم"
  override val myGroupsTitle = "مجموعاتي المنشورة"
  override val statusPendingLabel = "قيد المراجعة"
  override val statusApprovedLabel = "مقبولة ومنشورة"
  override val statusRejectedLabel = "مرفوضة"
  override val rejectionReasonLabel = "سبب الرفض"
  override val maxPendingLimitReached = "لقد وصلت الحد الأقصى (5) للطلبات المعلقة"
  override val draftSavedToast = "تم حفظ المسودة محلياً"
  override val stepLinkTitle = "الخطوة 1: رابط المجموعة"
  override val stepDetailsTitle = "الخطوة 2: التفاصيل والفئة"
  override val stepCoverTitle = "الخطوة 3: صورة الغلاف"
  override val stepReviewTitle = "الخطوة 4: المراجعة والنشر"
  override val nextButton = "التالي"
  override val previousButton = "السابق"
  override val searchHistoryTitle = "عمليات البحث السابقة"
  override val listViewLabel = "عرض كقائمة"
  override val gridViewLabel = "عرض كشبكة"
  override val openInWhatsApp = "فتح في واتساب"
  override val openInTelegram = "فتح في تلغرام"
  override val openInBrowserConfirm = "هل تريد فتح الرابط في المتصفح الخارجي؟"
  override val cancelLabel = "إلغاء"
  override val languageSwitchedToast = "تم تغيير لغة التطبيق"
  override val rejectReasonPrompt = "أدخل سبب رفض المجموعة:"
  override val adminTabReviewReports = "بلاغات التقييمات"
  override val starPromptSelect = "اختر عدد النجوم لتقييم المجموعة"
  override val reviewUpdatedToast = "تم تحديث تقييمك بنجاح"
  override val reviewDeletedToast = "تم حذف تقييمك"
  override val reviewReportedToast = "تم إرسال بلاغ التقييم للمراجعة"
  override val reportReviewConfirmPrompt = "اكتب سبب الإبلاغ عن هذا التقييم:"
  override val pasteFromClipboard = "لصق"
  override val linkValidLabel = "رابط الدعوة صالح"
  override val linkCheckingDuplicate = "جاري التحقق من عدم التكرار..."
  override val linkUniqueLabel = "رابط جديد متاح للنشر"
  override val coverUrlHttpsError = "رابط الغلاف يجب أن يبدأ بـ https://"
  override val editPendingGroupTitle = "تعديل المجموعة المعلقة"
  override val resubmitGroupButton = "تعديل وإعادة إرسال"
  override val deleteGroupConfirmTitle = "حذف المجموعة؟"
  override val deleteGroupConfirmBody = "سيتم حذف هذا الطلب نهائياً ولا يمكن التراجع."
  override val myGroupsEmptyTitle = "لم تنشر أي مجموعات بعد"
  override val myGroupsEmptyHint = "اضغط على زر + لنشر أول مجموعة لك"
  override val pendingCountNotice = "الطلبات المعلقة الحالية"
  override val discardDraftButton = "مسح المسودة"
  override val draftRestoredLabel = "تمت استعادة المسودة المحفوظة"
  override val adminTabReviews = "التقييمات"
  override val noReviewsToModerate = "لا توجد تقييمات للمراجعة"
  override val noReviewReports = "لا توجد بلاغات على التقييمات"
  override val adminDeleteReview = "حذف التقييم"
  override val brokenLinkQuickTooltip = "تبليغ عن رابط معطل"
  override val confirmJoinMessage = "سيتم فتح رابط الدعوة الخارجي التالي:"
  override val clearSearchHistory = "مسح السجل"

  override val postTypeLabel = "نوع المنشور"
  override val postTypeGroup = "مجموعة"
  override val postTypeChannel = "قناة"
  override val filterGroupsOnly = "المجموعات"
  override val filterChannelsOnly = "القنوات"
  override val subscribersUnit = "مشترك"
  override val followChannelButton = "متابعة القناة"
  override val openChannelInWhatsApp = "فتح القناة في واتساب"
  override val openChannelInTelegram = "فتح القناة في تلغرام"
  override val reportReasonWrongType = "نوع غير صحيح (مجموعة أم قناة)"

  override val importFromLinkButton = "استيراد من الرابط"
  override val importingLinkLabel = "جاري جلب بيانات الرابط..."
  override val importLinkSuccessToast = "تم استيراد الاسم والوصف والغلاف تلقائياً!"
  override val importLinkFailedToast = "تعذر جلب المعاينة تلقائياً، يمكنك الإدخال يدوياً"

  override val aiQuotaRemainingFormat = "الرصيد اليومي للذكاء الاصطناعي: %d / %d"
  override val aiQuotaExceededToast = "انتهى الحد اليومي لاستخدام الذكاء الاصطناعي، جرب غداً"
  override val aiGenerateThreeTonesButton = "توليد 3 أساليب للوصف"
  override val aiToneFormalLabel = "رسمي واحترافي"
  override val aiToneFriendlyLabel = "ودّي وترحيبي"
  override val aiToneEngagingLabel = "جذاب وتفاعلي"
  override val aiChooseToneTitle = "اختر أسلوب الوصف المناسب"
  override val aiRewriteTextButton = "تحسين وصياغة النص"
  override val aiSuggestCatTagsButton = "اقتراح الفئة والوسوم"
  override val aiDetectLanguageButton = "كشف اللغة"
  override val aiDetectedLanguageToast = "اللغة المكتشفة:"
  override val aiSmartSearchButton = "بحث ذكي"
  override val aiSmartSearchHint = "مثال: قنوات تليجرام عربية لتعلم البرمجة"
  override val aiSmartSearchAppliedToast = "تم تطبيق فلاتر البحث الذكي"
  override val aiRunSafetyCheckButton = "فحص الأمان بالذكاء الاصطناعي"

  override val myPostsTitle = "منشوراتي (المجموعات والقنوات)"
  override val ownerNoteLabel = "ملاحظة الإدارة"
  override val immediateEditSuccessToast = "تم حفظ التعديلات ونشرها فوراً!"
  override val inviteChangePendingHint = "ملاحظة: تعديل رابط الدعوة يعيد المنشور إلى المراجعة"
  override val editPostTitle = "تعديل المنشور"
  override val tagsMaxThreeHint = "الحد الأقصى 3 وسوم (مفصولة بفاصلة)"

  override val suggestCategoryButton = "اقترح تصنيفاً"
  override val suggestCategoryTitle = "اقتراح تصنيف جديد"
  override val suggestCategorySuccessToast = "تم إرسال اقتراح التصنيف للإدارة للموافقة"
  override val categoryColorLabel = "لون التصنيف"
  override val parentCategoryLabel = "التصنيف الأب (اختياري)"
  override val noParentCategoryLabel = "تصنيف رئيسي (بدون أب)"
  override val subcategoriesCountLabel = "تصنيفات فرعية"
  override val mergeCategoriesTitle = "دمج تصنيفين"
  override val mergeSourceLabel = "التصنيف المراد نقله وإخفاؤه"
  override val mergeTargetLabel = "التصنيف الهدف"
  override val mergeCategoriesButton = "دمج التصنيفات"
  override val mergeCategoriesSuccessToast = "تم دمج التصنيفين بنجاح"
  override val categorySuggestionsTitle = "اقتراحات التصنيفات من المستخدمين"
  override val noCategorySuggestions = "لا توجد اقتراحات تصنيف معلقة"

  override val fixOldPostsButton = "إصلاح المنشورات القديمة (تعيين type=group)"
  override val fixedOldPostsToast = "تم تحديث المنشورات القديمة بنجاح:"
  override val sendOwnerNoteButton = "مراسلة المالك"
  override val ownerNotePrompt = "أدخل ملاحظة تظهر لصاحب المنشور:"
  override val ownerNoteSentToast = "تم إرسال الملاحظة لصاحب المنشور"
  override val reportsCountBadge = "بلاغات"
  override val statCategorySuggestions = "اقتراحات الفئات"

  override val shareCardButton = "بطاقة مشاركة"
  override val shareCardTitle = "مشاركة البطاقة مع الغلاف"
  override val remindLaterButton = "ذكرني لاحقاً"
  override val remindLaterSavedLabel = "محفوظ لاحقاً"
  override val remindLaterSavedToast = "تمت الإضافة إلى قائمة ذكرني لاحقاً"
  override val remindLaterRemovedToast = "تمت الإزالة من قائمة ذكرني لاحقاً"
  override val remindLaterTabTitle = "ذكرني لاحقاً"
  override val remindLaterEmptyTitle = "قائمة ذكرني لاحقاً فارغة"
  override val remindLaterEmptyHint = "احفظ أي مجموعة أو قناة لتصفحها أو الانضمام إليها لاحقاً"

  override val publishAutoApprovedToast = "تم فحص المحتوى بالذكاء الاصطناعي ونشره مباشرة في التطبيق!"
  override val instantShareTitle = "مشاركة ونشر تلقائي بالذكاء الاصطناعي"
  override val instantShareSubtitle = "شارك رابط مجموعتك أو قناتك ليتم فحصه ونشره تلقائياً خلال ثوانٍ"
  override val instantShareButton = "نشر سريع بالذكاء الاصطناعي"
  override val aiStepValidatingLink = "التحقق من صحة الرابط وعدم التكرار..."
  override val aiStepImportingMeta = "جلب الاسم والوصف والغلاف تلقائياً..."
  override val aiStepSafetyAudit = "فحص المحتوى والأمان بالذكاء الاصطناعي..."
  override val aiStepPublishing = "جاري النشر المباشر في التطبيق..."
  override val autoPublishedSuccessTitle = "تم الفحص والنشر المباشر بنجاح!"
  override val autoPublishedOpenPost = "عرض المنشور الآن"
  override val autoPublishedEditFull = "تعديل في المحرر الكامل"
  override val duplicateFoundNotice = "هذا الرابط منشور بالفعل في التطبيق"
  override val openExistingPost = "فتح المنشور الموجود"
  override val queuedForReviewNotice = "تم رصد ملاحظات أثناء فحص الذكاء الاصطناعي، لذلك أُرسل للمراجعة:"
  override val sortTopRated = "الأعلى تقييماً"
  override val verifiedOnlyFilter = "موثق فقط"
  override val dailySpotlightTitle = "اختيار اليوم الذكي"
  override val quickStatsGroups = "مجموعات"
  override val quickStatsChannels = "قنوات"
  override val quickStatsVerified = "موثقة"
  override val copyFormattedInvite = "نسخ دعوة منسقة"
  override val formattedInviteCopiedToast = "تم نسخ بطاقة الدعوة المنسقة!"
  override val achievementsTitle = "الإنجازات والأوسمة"
  override val badgeFirstPost = "أول مساهمة"
  override val badgeReviewer = "ناقد نشط"
  override val badgeGuardian = "حارس المجتمع"
  override val badgeExplorer = "سفير GroupHub"
}

@Immutable
private object EnglishStrings : AppStrings {
  override val appName = "GroupHub"
  override val tagline = "Find · Join · Connect"
  override val promoTitle = "Discover the Best Groups Now!"
  override val promoSubtitle = "Join your favorite community with ease"
  override val searchPlaceholder = "Search groups..."
  override val filterAll = "All"
  override val filterWhatsApp = "WhatsApp"
  override val filterTelegram = "Telegram"
  override val clearCategoryFilter = "Clear filter"
  override val memberUnit = "members"
  override val joinsUnit = "joins"
  override val emptyGroupsTitle = "No groups available yet"
  override val emptyGroupsHint = "Try adjusting filters or submit a new group"
  override val loadingLabel = "Loading..."
  override val errorTitle = "Unable to load data"
  override val retryButton = "Retry"
  override val offlineBannerText = "You are offline — showing cached Firestore data"
  override val loadMoreButton = "Load more"
  override val tabGroups = "Groups"
  override val tabNotifications = "Alerts"
  override val tabFavorites = "Favorites"
  override val tabSettings = "Settings"
  override val publishActionLabel = "Publish New Group"
  override val categoriesTitle = "Categories"
  override val categoriesEmptyTitle = "No categories yet"
  override val categoriesEmptyHint = "Categories will appear here once added by an admin"
  override val browseAllCategories = "Or browse all categories"
  override val featuredSectionTitle = "Featured Groups"
  override val newSectionTitle = "New"
  override val trendingSectionTitle = "Trending"
  override val recentlyViewedTitle = "Recently Viewed"
  override val similarGroupsTitle = "Similar Groups"
  override val filtersAndSortTitle = "Filters & Sort"
  override val sortLabel = "Sort by"
  override val sortNewest = "Newest"
  override val sortMostJoined = "Most Joined"
  override val sortMostMembers = "Most Members"
  override val filterLanguageLabel = "Group Language"
  override val filterCountryLabel = "Country"
  override val resetFilters = "Reset"
  override val applyFilters = "Apply"
  override val countrySa = "Saudi Arabia"
  override val countryEg = "Egypt"
  override val countryMa = "Morocco"
  override val countryDz = "Algeria"
  override val countryAe = "UAE"
  override val countryIq = "Iraq"
  override val countryJo = "Jordan"
  override val countryKw = "Kuwait"
  override val countryIntl = "International"
  override val visibilityPublic = "Public"
  override val joinGroupButton = "Join Group"
  override val additionalInfoTitle = "Additional Info"
  override val createdAtLabel = "Created on"
  override val languageLabel = "Language"
  override val countryLabel = "Country"
  override val inviteLinkLabel = "Invite Link"
  override val qrCodeLabel = "QR Code"
  override val qrDialogSubtitle = "Scan to join or share this group"
  override val copyLinkLabel = "Copy Link"
  override val reportButtonLabel = "Report"
  override val reportSheetTitle = "Report Group"
  override val reportNotePlaceholder = "Optional details about this report..."
  override val submitReportButton = "Submit Report"
  override val reportSubmittedToast = "Your report has been submitted"
  override val reportDuplicateError = "You have already reported this group"
  override val reportReasonBrokenLink = "Broken or expired link"
  override val reportReasonSpam = "Spam"
  override val reportReasonScam = "Scam or phishing"
  override val reportReasonInappropriate = "Inappropriate content"
  override val reportReasonWrongCategory = "Wrong category"
  override val reportReasonOther = "Other"
  override val copiedLinkToast = "Invite link copied"
  override val couldNotOpenLink = "Could not open invite link"
  override val shareGroupText = "Join group"
  override val publishTitle = "Publish New Group"
  override val addGroupPhotoTitle = "Add Group Photo"
  override val addGroupPhotoSubtitle = "A clear, distinctive image works best"
  override val photoSelectedLabel = "Photo selected (tap to change)"
  override val imageUrlLabel = "Image URL (optional)"
  override val imageUrlPlaceholder = "https://..."
  override val groupNameLabel = "Group Name"
  override val groupNamePlaceholder = "Enter group name..."
  override val descriptionOptionalLabel = "Short Description"
  override val descriptionPlaceholder = "Write a short summary of your group..."
  override val fullDescriptionLabel = "Full Description"
  override val fullDescriptionPlaceholder = "Describe the community and rules..."
  override val platformLabel = "Platform"
  override val categoryLabel = "Category"
  override val tagsLabel = "Tags (comma-separated)"
  override val tagsPlaceholder = "tech, apps, guides"
  override val memberCountLabel = "Approximate Members"
  override val inviteUrlLabel = "Invite Link"
  override val inviteUrlPlaceholder = "https://chat.whatsapp.com/... or https://t.me/..."
  override val createGroupButton = "Create Group"
  override val errorNameRequired = "Group name is required"
  override val errorCategoryRequired = "Please select a category"
  override val errorInviteInvalid = "Link must use chat.whatsapp.com, whatsapp.com/channel, or t.me"
  override val errorDuplicateInvite = "This invite link already exists in the directory"
  override val publishPendingSuccessToast = "Group submitted for admin review!"
  override val publishApprovedSuccessToast = "Group published directly!"
  override val notificationsTitle = "Notifications"
  override val groupNotificationsTitle = "Group Notifications"
  override val groupNotificationsSub = "Receive alerts for new announcements"
  override val notificationSoundTitle = "Notification Sound"
  override val notificationSoundSub = "Choose notification tone"
  override val featuredNotificationsTitle = "Featured Alerts"
  override val featuredNotificationsSub = "Alerts for favorited groups only"
  override val notificationModesTitle = "Notification Modes"
  override val modeAll = "All"
  override val modeFeatured = "Featured"
  override val modeSilent = "Silent"
  override val recentAlertsTitle = "Announcements"
  override val emptyAlertsTitle = "No announcements yet"
  override val markAllRead = "Mark all read"
  override val tonePickerTitle = "Notification Tone"
  override val tonePulse = "Neon Pulse"
  override val toneAurora = "Sky Aurora"
  override val toneChime = "Soft Chime"
  override val favoritesTitle = "Favorites"
  override val favoritesEmptyTitle = "No favorite groups yet"
  override val favoritesEmptySubtitle = "Tap the star on any group to save it locally here"
  override val settingsTitle = "Settings"
  override val profileName = "GroupHub"
  override val profileGuestRole = "Member Session"
  override val profileAdminRole = "System Admin"
  override val settingsAdmin = "Admin"
  override val settingsAdminLoginHint = "Admin sign in"
  override val settingsAdminPanelHint = "Open Admin Panel"
  override val settingsLanguage = "Language"
  override val settingsAppearance = "Appearance"
  override val darkModeLabel = "Dark Mode"
  override val lightModeLabel = "Light Mode"
  override val settingsPrivacy = "Privacy & Security"
  override val settingsAbout = "About App"
  override val selectLanguageTitle = "Choose Language"
  override val privacySafeLinks = "Safe Invite Link Check"
  override val privacySafeLinksSub = "Verify WhatsApp & Telegram URLs before opening"
  override val privacyHideBadge = "Hide Admin Badge"
  override val privacyHideBadgeSub = "Hide admin badge from profile card"
  override val privacyClearSearches = "Clear Search & View History"
  override val privacyClearedToast = "History cleared"
  override val aboutDescription = "A curated directory to discover and join the best WhatsApp and Telegram communities."
  override val aboutVersionLabel = "Version 2.0.0"
  override val adminLoginTitle = "Admin Login"
  override val adminLoginSubtitle = "Sign in with your authorized Firebase admin account"
  override val emailLabel = "Email"
  override val emailPlaceholder = "admin@example.com"
  override val passwordLabel = "Password"
  override val passwordPlaceholder = "••••••••"
  override val signInButton = "Sign In"
  override val resetPasswordButton = "Forgot password?"
  override val resetPasswordSentToast = "Password reset email sent"
  override val errorEmailRequired = "Email is required"
  override val errorPasswordRequired = "Password is required"
  override val errorNotAdmin = "This account does not have admin privileges"
  override val adminPanelTitle = "Admin Panel"
  override val adminLogoutButton = "Log Out"
  override val adminTabDashboard = "Dashboard"
  override val adminTabGroups = "Groups"
  override val adminTabSubmissions = "Submissions"
  override val adminTabReports = "Reports"
  override val adminTabCategories = "Categories"
  override val adminTabAnnouncements = "Announcements"
  override val statTotalGroups = "Total Groups"
  override val statPendingSubmissions = "Pending Review"
  override val statOpenReports = "Open Reports"
  override val statJoinClicks = "Join Clicks"
  override val addDefaultCategoriesButton = "Add default categories (26)"
  override val defaultCategoriesAddedToast = "Default categories added"
  override val adminAddGroup = "Add Group"
  override val adminEditGroup = "Edit Group"
  override val adminSaveButton = "Save Changes"
  override val adminApproveButton = "Approve"
  override val adminRejectButton = "Reject"
  override val adminVerifyLabel = "Verified"
  override val adminFeatureLabel = "Pinned / Featured"
  override val adminVisibleLabel = "Visible"
  override val adminDeleteLabel = "Delete"
  override val adminDismissReport = "Dismiss"
  override val adminHideGroup = "Hide Group"
  override val adminDeleteGroup = "Delete Group"
  override val adminAddCategory = "Add Category"
  override val adminEditCategory = "Edit Category"
  override val categoryNameArLabel = "Arabic Name"
  override val categoryNameEnLabel = "English Name"
  override val categoryNameFrLabel = "French Name"
  override val categoryIconLabel = "Icon"
  override val adminPublishAnnouncement = "Publish Announcement"
  override val announcementTitleLabel = "Announcement Title"
  override val announcementBodyLabel = "Announcement Message"
  override val announcementPublishedToast = "Announcement published"
  override val statusAll = "All"
  override val statusApproved = "Approved"
  override val statusPending = "Pending"
  override val statusRejected = "Rejected"
  override val noPendingSubmissions = "No pending submissions"
  override val noOpenReports = "No open reports"
  override val backContentDesc = "Back"
  override val shareContentDesc = "Share"
  override val moreContentDesc = "More"
  override val favoriteToggleDesc = "Toggle favorite"
  override val closeLabel = "Close"
  override val searchCategoriesPlaceholder = "Search categories..."
  override val groupsCountSuffix = "groups"
  override val pickPhotoFromDevice = "Pick Photo from Device"
  override val chooseBadgeIcon = "Choose 3D Badge"
  override val aiAutoSelectIcon = "AI Smart Icon"
  override val badgePickerTitle = "Select 3D Badge or Icon (30+)"
  override val aiAutoFillButton = "✨ AI Auto-Complete & Detect"
  override val aiAutoFillSubtitle = "Enter group name or invite link to auto-generate category, descriptions & tags"
  override val aiGeneratingLabel = "AI analyzing..."
  override val aiAutoFillSuccess = "AI auto-fill complete!"
  override val aiNeedInputHint = "Enter a group name or invite link first"
  override val aiAssistantTitle = "GroupHub AI Assistant"
  override val aiAssistantSubtitle = "Describe what community you are looking for"
  override val aiAssistantPlaceholder = "e.g., AI programming or remote freelance jobs..."
  override val aiAssistantAskButton = "Find Matches"
  override val aiAssistantEmptyHint = "Enter your interests and AI will recommend and rank the top matching groups"
  override val aiVerifiedSafeBadge = "Verified Safe by AI"
  override val aiSafetyReviewWarning = "AI Safety / Quality Alert"
  override val aiSafetyScoreLabel = "AI Safety Score"
  override val aiToolsTitle = "AI Tools"
  override val aiSummarizeBulletsButton = "Summarize (3 bullets)"
  override val aiTranslateArButton = "العربية"
  override val aiTranslateEnButton = "English"
  override val aiTranslateFrButton = "Français"
  override val weeklyTopTenTitle = "🔥 Weekly Top 10"
  override val randomDiscoveryButton = "🎲 Feeling Lucky"
  override val pulseTrendingToday = "🔥 Trending"
  override val pulseHighEngagement = "⚡ High Activity"
  override val pulseLinkChecked = "✅ Link Checked"
  override val scanQrTooltip = "Scan QR"
  override val scanQrTitle = "Scan Group QR Code"
  override val scanQrSubtitle = "Point camera at a QR code or pick an image"
  override val scanQrCameraPermissionHint = "Grant camera access to scan live, or scan from gallery image"
  override val scanQrGrantPermission = "Enable Camera"
  override val scanQrPickImage = "Scan from Image"
  override val scanQrNotFoundError = "No QR code detected in image"
  override val scanQrInvalidInvite = "QR code does not contain a valid WhatsApp or Telegram link"
  override val saveQrButton = "Save Image"
  override val shareQrButton = "Share QR"
  override val qrSavedToast = "QR image saved to gallery"
  override val ratingsAndReviewsTitle = "Ratings & Reviews"
  override val noReviewsYet = "No reviews yet — be the first to rate!"
  override val addReviewTitle = "Rate this group"
  override val submitReviewButton = "Post Review"
  override val reviewSubmittedToast = "Thanks! Your review was saved"
  override val reviewCommentPlaceholder = "Share a quick review (optional)..."
  override val chipVeryActive = "Very Active"
  override val chipHelpful = "Helpful"
  override val chipGreatAdmins = "Great Admins"
  override val chipLinkWorks = "Link Works"
  override val quickBrokenLinkReport = "Quick Report: Broken Link"
  override val myListsTitle = "My Lists"
  override val folderAll = "All"
  override val folderGeneral = "General"
  override val folderStudy = "Study"
  override val folderWork = "Work"
  override val folderEntertainment = "Entertainment"
  override val newFolderButton = "New Folder"
  override val newFolderTitle = "Create Custom Folder"
  override val newFolderPlaceholder = "Folder name (e.g. Coding)..."
  override val moveToFolderTitle = "Move to Folder"
  override val exportListsButton = "Export / Backup"
  override val safetyChecklistTitle = "Safety & Rules Checklist"
  override val safetyChecklistRule1 = "Never share OTP codes, passwords, or payment info."
  override val safetyChecklistRule2 = "Follow the group rules and respect admins and members."
  override val safetyChecklistRule3 = "Confirm the official WhatsApp or Telegram link before engaging."
  override val proceedToJoinButton = "Continue & Join Group"
  override val contributorCardTitle = "Contributor Level"
  override val levelBeginner = "Beginner"
  override val levelExplorer = "Explorer"
  override val levelAmbassador = "Community Ambassador"
  override val statSubmissionsLabel = "Submitted"
  override val statReviewsLabel = "Reviews"
  override val statReportsLabel = "Reports"
  override val uploadingImageLabel = "Compressing & uploading photo..."
  override val pickFromDeviceFiles = "Upload from Files"
  override val coverImageLabel = "Cover Image"
  override val pickCoverFromDevice = "Pick Cover from Device"
  override val pasteCoverUrl = "Or paste cover URL (https)"
  override val removeCover = "Remove Cover"
  override val coverDataTooLarge = "Cover image is too large, please pick a smaller image"
  override val starLabelPoor = "Poor"
  override val starLabelFair = "Fair"
  override val starLabelGood = "Good"
  override val starLabelVeryGood = "Very Good"
  override val starLabelExcellent = "Excellent"
  override val sortReviewsNewest = "Newest"
  override val sortReviewsHighest = "Highest Rating"
  override val editReview = "Edit Review"
  override val deleteReview = "Delete Review"
  override val reportReview = "Report Review"
  override val ratingDistributionTitle = "Rating Distribution"
  override val myReviewTitle = "Your Review"
  override val updateReviewButton = "Update Review"
  override val myGroupsTitle = "My Submitted Groups"
  override val statusPendingLabel = "Pending Review"
  override val statusApprovedLabel = "Approved"
  override val statusRejectedLabel = "Rejected"
  override val rejectionReasonLabel = "Rejection Reason"
  override val maxPendingLimitReached = "You have reached the limit of 5 pending submissions"
  override val draftSavedToast = "Draft saved locally"
  override val stepLinkTitle = "Step 1: Group Link"
  override val stepDetailsTitle = "Step 2: Details & Category"
  override val stepCoverTitle = "Step 3: Cover Image"
  override val stepReviewTitle = "Step 4: Review & Submit"
  override val nextButton = "Next"
  override val previousButton = "Previous"
  override val searchHistoryTitle = "Recent Searches"
  override val listViewLabel = "List View"
  override val gridViewLabel = "Grid View"
  override val openInWhatsApp = "Open in WhatsApp"
  override val openInTelegram = "Open in Telegram"
  override val openInBrowserConfirm = "Open link in external browser?"
  override val cancelLabel = "Cancel"
  override val languageSwitchedToast = "App language updated"
  override val rejectReasonPrompt = "Enter rejection reason:"
  override val adminTabReviewReports = "Review Reports"
  override val starPromptSelect = "Tap stars to rate this group"
  override val reviewUpdatedToast = "Your review has been updated"
  override val reviewDeletedToast = "Your review has been deleted"
  override val reviewReportedToast = "Review reported to moderators"
  override val reportReviewConfirmPrompt = "Reason for reporting this review:"
  override val pasteFromClipboard = "Paste"
  override val linkValidLabel = "Valid invite link"
  override val linkCheckingDuplicate = "Checking for duplicates..."
  override val linkUniqueLabel = "Link is available to publish"
  override val coverUrlHttpsError = "Cover URL must start with https://"
  override val editPendingGroupTitle = "Edit Pending Group"
  override val resubmitGroupButton = "Edit & Resubmit"
  override val deleteGroupConfirmTitle = "Delete Group?"
  override val deleteGroupConfirmBody = "This submission will be permanently deleted."
  override val myGroupsEmptyTitle = "No submitted groups yet"
  override val myGroupsEmptyHint = "Tap + to submit your first WhatsApp or Telegram group"
  override val pendingCountNotice = "Current pending submissions"
  override val discardDraftButton = "Clear Draft"
  override val draftRestoredLabel = "Saved draft restored"
  override val adminTabReviews = "Reviews"
  override val noReviewsToModerate = "No reviews to moderate"
  override val noReviewReports = "No review reports"
  override val adminDeleteReview = "Delete Review"
  override val brokenLinkQuickTooltip = "Report broken link"
  override val confirmJoinMessage = "You are about to open this external invite link:"
  override val clearSearchHistory = "Clear"

  override val postTypeLabel = "Post Type"
  override val postTypeGroup = "Group"
  override val postTypeChannel = "Channel"
  override val filterGroupsOnly = "Groups"
  override val filterChannelsOnly = "Channels"
  override val subscribersUnit = "subscribers"
  override val followChannelButton = "Follow Channel"
  override val openChannelInWhatsApp = "Open Channel in WhatsApp"
  override val openChannelInTelegram = "Open Channel in Telegram"
  override val reportReasonWrongType = "Wrong type (Group vs Channel)"

  override val importFromLinkButton = "Import from link"
  override val importingLinkLabel = "Fetching link preview..."
  override val importLinkSuccessToast = "Imported title, description, and cover!"
  override val importLinkFailedToast = "Could not fetch preview automatically; enter details manually"

  override val aiQuotaRemainingFormat = "Daily AI uses left: %d / %d"
  override val aiQuotaExceededToast = "Daily AI limit reached, try again tomorrow"
  override val aiGenerateThreeTonesButton = "Generate 3 Tones"
  override val aiToneFormalLabel = "Formal & Pro"
  override val aiToneFriendlyLabel = "Warm & Friendly"
  override val aiToneEngagingLabel = "Bold & Engaging"
  override val aiChooseToneTitle = "Choose Description Tone"
  override val aiRewriteTextButton = "Improve & Rewrite"
  override val aiSuggestCatTagsButton = "Suggest Category & Tags"
  override val aiDetectLanguageButton = "Detect Language"
  override val aiDetectedLanguageToast = "Detected language:"
  override val aiSmartSearchButton = "Smart Search"
  override val aiSmartSearchHint = "e.g. Arabic Telegram coding channels"
  override val aiSmartSearchAppliedToast = "Smart filters applied"
  override val aiRunSafetyCheckButton = "AI Safety Check"

  override val myPostsTitle = "My Posts (Groups & Channels)"
  override val ownerNoteLabel = "Moderator Note"
  override val immediateEditSuccessToast = "Changes saved and live immediately!"
  override val inviteChangePendingHint = "Note: changing invite link sends post back to review"
  override val editPostTitle = "Edit Post"
  override val tagsMaxThreeHint = "Up to 3 tags (comma-separated)"

  override val suggestCategoryButton = "Suggest Category"
  override val suggestCategoryTitle = "Suggest a New Category"
  override val suggestCategorySuccessToast = "Category suggestion sent for admin approval"
  override val categoryColorLabel = "Category Color"
  override val parentCategoryLabel = "Parent Category (optional)"
  override val noParentCategoryLabel = "Top-level category"
  override val subcategoriesCountLabel = "subcategories"
  override val mergeCategoriesTitle = "Merge Two Categories"
  override val mergeSourceLabel = "Source category (moved & hidden)"
  override val mergeTargetLabel = "Target category"
  override val mergeCategoriesButton = "Merge Categories"
  override val mergeCategoriesSuccessToast = "Categories merged successfully"
  override val categorySuggestionsTitle = "User Category Suggestions"
  override val noCategorySuggestions = "No pending category suggestions"

  override val fixOldPostsButton = "Fix old posts (set type=group)"
  override val fixedOldPostsToast = "Updated legacy posts:"
  override val sendOwnerNoteButton = "Note Owner"
  override val ownerNotePrompt = "Enter note visible to post owner:"
  override val ownerNoteSentToast = "Note sent to post owner"
  override val reportsCountBadge = "reports"
  override val statCategorySuggestions = "Category Suggestions"

  override val shareCardButton = "Share Card"
  override val shareCardTitle = "Share Card with Cover"
  override val remindLaterButton = "Remind me later"
  override val remindLaterSavedLabel = "Saved for later"
  override val remindLaterSavedToast = "Added to Remind me later"
  override val remindLaterRemovedToast = "Removed from Remind me later"
  override val remindLaterTabTitle = "Remind Later"
  override val remindLaterEmptyTitle = "Nothing saved for later"
  override val remindLaterEmptyHint = "Save any group or channel to revisit or join later"

  override val publishAutoApprovedToast = "AI checked your post and published it live immediately!"
  override val instantShareTitle = "AI Instant Check & Publish"
  override val instantShareSubtitle = "Share any group or channel link to verify with AI and publish live in seconds"
  override val instantShareButton = "AI Quick Share"
  override val aiStepValidatingLink = "Validating link & checking duplicates..."
  override val aiStepImportingMeta = "Importing name, description & cover..."
  override val aiStepSafetyAudit = "Running AI content & safety check..."
  override val aiStepPublishing = "Publishing live to GroupHub..."
  override val autoPublishedSuccessTitle = "AI Checked & Published Live!"
  override val autoPublishedOpenPost = "View Post Now"
  override val autoPublishedEditFull = "Open Full Editor"
  override val duplicateFoundNotice = "This invite link is already published in GroupHub"
  override val openExistingPost = "Open Existing Post"
  override val queuedForReviewNotice = "AI flagged minor checks, so it was queued for moderator review:"
  override val sortTopRated = "Top Rated"
  override val verifiedOnlyFilter = "Verified only"
  override val dailySpotlightTitle = "AI Daily Spotlight"
  override val quickStatsGroups = "Groups"
  override val quickStatsChannels = "Channels"
  override val quickStatsVerified = "Verified"
  override val copyFormattedInvite = "Copy Invite Card"
  override val formattedInviteCopiedToast = "Formatted invite copied to clipboard!"
  override val achievementsTitle = "Achievements & Badges"
  override val badgeFirstPost = "First Post"
  override val badgeReviewer = "Active Reviewer"
  override val badgeGuardian = "Safety Guardian"
  override val badgeExplorer = "Ambassador"
}

@Immutable
private object FrenchStrings : AppStrings {
  override val appName = "GroupHub"
  override val tagline = "Find · Join · Connect"
  override val promoTitle = "Découvrez les meilleurs groupes !"
  override val promoSubtitle = "Rejoignez votre communauté facilement"
  override val searchPlaceholder = "Rechercher des groupes..."
  override val filterAll = "Tous"
  override val filterWhatsApp = "WhatsApp"
  override val filterTelegram = "Telegram"
  override val clearCategoryFilter = "Effacer le filtre"
  override val memberUnit = "membres"
  override val joinsUnit = "clics"
  override val emptyGroupsTitle = "Aucun groupe disponible"
  override val emptyGroupsHint = "Modifiez vos filtres ou publiez un nouveau groupe"
  override val loadingLabel = "Chargement..."
  override val errorTitle = "Impossible de charger les données"
  override val retryButton = "Réessayer"
  override val offlineBannerText = "Hors ligne — affichage des données en cache"
  override val loadMoreButton = "Charger plus"
  override val tabGroups = "Groupes"
  override val tabNotifications = "Alertes"
  override val tabFavorites = "Favoris"
  override val tabSettings = "Paramètres"
  override val publishActionLabel = "Publier un groupe"
  override val categoriesTitle = "Catégories"
  override val categoriesEmptyTitle = "Aucune catégorie"
  override val categoriesEmptyHint = "Les catégories apparaîtront ici dès leur ajout"
  override val browseAllCategories = "Ou parcourir toutes les catégories"
  override val featuredSectionTitle = "Groupes en vedette"
  override val newSectionTitle = "Nouveautés"
  override val trendingSectionTitle = "Tendances"
  override val recentlyViewedTitle = "Vus récemment"
  override val similarGroupsTitle = "Groupes similaires"
  override val filtersAndSortTitle = "Filtres et tri"
  override val sortLabel = "Trier par"
  override val sortNewest = "Plus récents"
  override val sortMostJoined = "Plus rejoints"
  override val sortMostMembers = "Plus de membres"
  override val filterLanguageLabel = "Langue du groupe"
  override val filterCountryLabel = "Pays"
  override val resetFilters = "Réinitialiser"
  override val applyFilters = "Appliquer"
  override val countrySa = "Arabie saoudite"
  override val countryEg = "Égypte"
  override val countryMa = "Maroc"
  override val countryDz = "Algérie"
  override val countryAe = "Émirats"
  override val countryIq = "Irak"
  override val countryJo = "Jordanie"
  override val countryKw = "Koweït"
  override val countryIntl = "International"
  override val visibilityPublic = "Public"
  override val joinGroupButton = "Rejoindre le groupe"
  override val additionalInfoTitle = "Infos complémentaires"
  override val createdAtLabel = "Créé le"
  override val languageLabel = "Langue"
  override val countryLabel = "Pays"
  override val inviteLinkLabel = "Lien d'invitation"
  override val qrCodeLabel = "Code QR"
  override val qrDialogSubtitle = "Scannez pour rejoindre ou partager"
  override val copyLinkLabel = "Copier le lien"
  override val reportButtonLabel = "Signaler"
  override val reportSheetTitle = "Signaler le groupe"
  override val reportNotePlaceholder = "Note facultative..."
  override val submitReportButton = "Envoyer le signalement"
  override val reportSubmittedToast = "Signalement envoyé"
  override val reportDuplicateError = "Vous avez déjà signalé ce groupe"
  override val reportReasonBrokenLink = "Lien cassé ou expiré"
  override val reportReasonSpam = "Spam"
  override val reportReasonScam = "Arnaque ou fraude"
  override val reportReasonInappropriate = "Contenu inapproprié"
  override val reportReasonWrongCategory = "Mauvaise catégorie"
  override val reportReasonOther = "Autre"
  override val copiedLinkToast = "Lien copié"
  override val couldNotOpenLink = "Impossible d'ouvrir le lien"
  override val shareGroupText = "Rejoindre le groupe"
  override val publishTitle = "Publier un groupe"
  override val addGroupPhotoTitle = "Ajouter une photo"
  override val addGroupPhotoSubtitle = "Une image nette et distinctive est idéale"
  override val photoSelectedLabel = "Photo sélectionnée (toucher pour changer)"
  override val imageUrlLabel = "URL de l'image (optionnel)"
  override val imageUrlPlaceholder = "https://..."
  override val groupNameLabel = "Nom du groupe"
  override val groupNamePlaceholder = "Entrez le nom du groupe..."
  override val descriptionOptionalLabel = "Description courte"
  override val descriptionPlaceholder = "Décrivez brièvement votre groupe..."
  override val fullDescriptionLabel = "Description complète"
  override val fullDescriptionPlaceholder = "Décrivez la communauté et les règles..."
  override val platformLabel = "Plateforme"
  override val categoryLabel = "Catégorie"
  override val tagsLabel = "Tags (séparés par des virgules)"
  override val tagsPlaceholder = "tech, apps, guides"
  override val memberCountLabel = "Nombre de membres"
  override val inviteUrlLabel = "Lien d'invitation"
  override val inviteUrlPlaceholder = "https://chat.whatsapp.com/... ou https://t.me/..."
  override val createGroupButton = "Créer le groupe"
  override val errorNameRequired = "Le nom du groupe est requis"
  override val errorCategoryRequired = "Veuillez choisir une catégorie"
  override val errorInviteInvalid = "Le lien doit correspondre à chat.whatsapp.com, whatsapp.com/channel ou t.me"
  override val errorDuplicateInvite = "Ce lien d'invitation existe déjà"
  override val publishPendingSuccessToast = "Groupe soumis pour validation !"
  override val publishApprovedSuccessToast = "Groupe publié directement !"
  override val notificationsTitle = "Notifications"
  override val groupNotificationsTitle = "Notifications de groupes"
  override val groupNotificationsSub = "Recevoir une alerte pour les annonces"
  override val notificationSoundTitle = "Son de notification"
  override val notificationSoundSub = "Choisir la sonnerie"
  override val featuredNotificationsTitle = "Alertes favoris"
  override val featuredNotificationsSub = "Uniquement pour vos groupes favoris"
  override val notificationModesTitle = "Modes de notification"
  override val modeAll = "Tous"
  override val modeFeatured = "Favoris"
  override val modeSilent = "Silencieux"
  override val recentAlertsTitle = "Annonces"
  override val emptyAlertsTitle = "Aucune annonce pour le moment"
  override val markAllRead = "Tout marquer comme lu"
  override val tonePickerTitle = "Sonnerie"
  override val tonePulse = "Impulsion Néon"
  override val toneAurora = "Aurore Céleste"
  override val toneChime = "Carillon Doux"
  override val favoritesTitle = "Favoris"
  override val favoritesEmptyTitle = "Aucun groupe favori"
  override val favoritesEmptySubtitle = "Touchez l'étoile d'un groupe pour le sauvegarder ici"
  override val settingsTitle = "Paramètres"
  override val profileName = "GroupHub"
  override val profileGuestRole = "Session utilisateur"
  override val profileAdminRole = "Administrateur"
  override val settingsAdmin = "Admin"
  override val settingsAdminLoginHint = "Connexion administrateur"
  override val settingsAdminPanelHint = "Ouvrir le panneau Admin"
  override val settingsLanguage = "Langue"
  override val settingsAppearance = "Apparence"
  override val darkModeLabel = "Mode sombre"
  override val lightModeLabel = "Mode clair"
  override val settingsPrivacy = "Confidentialité & Sécurité"
  override val settingsAbout = "À propos"
  override val selectLanguageTitle = "Choisir la langue"
  override val privacySafeLinks = "Vérification des liens sûrs"
  override val privacySafeLinksSub = "Vérifier WhatsApp et Telegram avant ouverture"
  override val privacyHideBadge = "Masquer le badge admin"
  override val privacyHideBadgeSub = "Masquer le badge sur le profil"
  override val privacyClearSearches = "Effacer l'historique"
  override val privacyClearedToast = "Historique effacé"
  override val aboutDescription = "Un annuaire complet pour découvrir et rejoindre les meilleures communautés WhatsApp et Telegram."
  override val aboutVersionLabel = "Version 2.0.0"
  override val adminLoginTitle = "Connexion Admin"
  override val adminLoginSubtitle = "Connectez-vous avec votre compte administrateur Firebase"
  override val emailLabel = "E-mail"
  override val emailPlaceholder = "admin@example.com"
  override val passwordLabel = "Mot de passe"
  override val passwordPlaceholder = "••••••••"
  override val signInButton = "Se connecter"
  override val resetPasswordButton = "Mot de passe oublié ?"
  override val resetPasswordSentToast = "E-mail de réinitialisation envoyé"
  override val errorEmailRequired = "L'e-mail est requis"
  override val errorPasswordRequired = "Le mot de passe est requis"
  override val errorNotAdmin = "Ce compte n'a pas les droits administrateur"
  override val adminPanelTitle = "Panneau Admin"
  override val adminLogoutButton = "Déconnexion"
  override val adminTabDashboard = "Tableau"
  override val adminTabGroups = "Groupes"
  override val adminTabSubmissions = "Demandes"
  override val adminTabReports = "Signalements"
  override val adminTabCategories = "Catégories"
  override val adminTabAnnouncements = "Annonces"
  override val statTotalGroups = "Total groupes"
  override val statPendingSubmissions = "En attente"
  override val statOpenReports = "Signalements"
  override val statJoinClicks = "Clics d'adhésion"
  override val addDefaultCategoriesButton = "Ajouter 26 catégories par défaut"
  override val defaultCategoriesAddedToast = "Catégories par défaut ajoutées"
  override val adminAddGroup = "Ajouter un groupe"
  override val adminEditGroup = "Modifier le groupe"
  override val adminSaveButton = "Enregistrer"
  override val adminApproveButton = "Approuver"
  override val adminRejectButton = "Rejeter"
  override val adminVerifyLabel = "Vérifié"
  override val adminFeatureLabel = "Épinglé / Vedette"
  override val adminVisibleLabel = "Visible"
  override val adminDeleteLabel = "Supprimer"
  override val adminDismissReport = "Ignorer"
  override val adminHideGroup = "Masquer le groupe"
  override val adminDeleteGroup = "Supprimer le groupe"
  override val adminAddCategory = "Ajouter catégorie"
  override val adminEditCategory = "Modifier catégorie"
  override val categoryNameArLabel = "Nom arabe"
  override val categoryNameEnLabel = "Nom anglais"
  override val categoryNameFrLabel = "Nom français"
  override val categoryIconLabel = "Icône"
  override val adminPublishAnnouncement = "Publier une annonce"
  override val announcementTitleLabel = "Titre de l'annonce"
  override val announcementBodyLabel = "Message"
  override val announcementPublishedToast = "Annonce publiée"
  override val statusAll = "Tous"
  override val statusApproved = "Approuvés"
  override val statusPending = "En attente"
  override val statusRejected = "Rejetés"
  override val noPendingSubmissions = "Aucune demande en attente"
  override val noOpenReports = "Aucun signalement ouvert"
  override val backContentDesc = "Retour"
  override val shareContentDesc = "Partager"
  override val moreContentDesc = "Plus"
  override val favoriteToggleDesc = "Basculer favori"
  override val closeLabel = "Fermer"
  override val searchCategoriesPlaceholder = "Rechercher une catégorie..."
  override val groupsCountSuffix = "groupes"
  override val pickPhotoFromDevice = "Choisir une photo"
  override val chooseBadgeIcon = "Choisir badge 3D"
  override val aiAutoSelectIcon = "Icône IA"
  override val badgePickerTitle = "Choisir un badge ou icône 3D (30+)"
  override val aiAutoFillButton = "✨ Auto-complétion IA"
  override val aiAutoFillSubtitle = "Saisissez le nom ou le lien pour détecter catégorie, tags et descriptions"
  override val aiGeneratingLabel = "Analyse IA en cours..."
  override val aiAutoFillSuccess = "Remplissage IA terminé !"
  override val aiNeedInputHint = "Entrez d'abord un nom ou un lien d'invitation"
  override val aiAssistantTitle = "Assistant IA GroupHub"
  override val aiAssistantSubtitle = "Décrivez la communauté que vous recherchez"
  override val aiAssistantPlaceholder = "ex. programmation IA ou freelance..."
  override val aiAssistantAskButton = "Trouver des groupes"
  override val aiAssistantEmptyHint = "Décrivez vos centres d'intérêt pour recevoir les meilleures recommandations"
  override val aiVerifiedSafeBadge = "Vérifié sûr par l'IA"
  override val aiSafetyReviewWarning = "Alerte sécurité / qualité IA"
  override val aiSafetyScoreLabel = "Score de sécurité IA"
  override val aiToolsTitle = "Outils IA"
  override val aiSummarizeBulletsButton = "Résumer (3 points)"
  override val aiTranslateArButton = "العربية"
  override val aiTranslateEnButton = "English"
  override val aiTranslateFrButton = "Français"
  override val weeklyTopTenTitle = "🔥 Top 10 de la semaine"
  override val randomDiscoveryButton = "🎲 Découverte aléatoire"
  override val pulseTrendingToday = "🔥 Tendance"
  override val pulseHighEngagement = "⚡ Très actif"
  override val pulseLinkChecked = "✅ Lien vérifié"
  override val scanQrTooltip = "Scanner QR"
  override val scanQrTitle = "Scanner le code QR"
  override val scanQrSubtitle = "Pointez la caméra ou importez une image"
  override val scanQrCameraPermissionHint = "Autorisez la caméra pour scanner ou choisissez une image"
  override val scanQrGrantPermission = "Activer la caméra"
  override val scanQrPickImage = "Scanner une image"
  override val scanQrNotFoundError = "Aucun code QR trouvé dans l'image"
  override val scanQrInvalidInvite = "Le QR ne contient pas de lien WhatsApp ou Telegram valide"
  override val saveQrButton = "Enregistrer"
  override val shareQrButton = "Partager QR"
  override val qrSavedToast = "Code QR enregistré dans la galerie"
  override val ratingsAndReviewsTitle = "Notes et avis"
  override val noReviewsYet = "Aucun avis — soyez le premier !"
  override val addReviewTitle = "Noter ce groupe"
  override val submitReviewButton = "Publier l'avis"
  override val reviewSubmittedToast = "Merci ! Avis enregistré"
  override val reviewCommentPlaceholder = "Votre avis (optionnel)..."
  override val chipVeryActive = "Très actif"
  override val chipHelpful = "Utile"
  override val chipGreatAdmins = "Bons admins"
  override val chipLinkWorks = "Lien valide"
  override val quickBrokenLinkReport = "Signalement rapide : lien cassé"
  override val myListsTitle = "Mes listes"
  override val folderAll = "Tous"
  override val folderGeneral = "Général"
  override val folderStudy = "Études"
  override val folderWork = "Travail"
  override val folderEntertainment = "Divertissement"
  override val newFolderButton = "Nouveau dossier"
  override val newFolderTitle = "Créer un dossier"
  override val newFolderPlaceholder = "Nom du dossier..."
  override val moveToFolderTitle = "Déplacer vers un dossier"
  override val exportListsButton = "Exporter / Sauvegarder"
  override val safetyChecklistTitle = "Règles de sécurité avant de rejoindre"
  override val safetyChecklistRule1 = "Ne partagez jamais de codes OTP ou d'infos bancaires."
  override val safetyChecklistRule2 = "Respectez les règles du groupe et ses membres."
  override val safetyChecklistRule3 = "Vérifiez le lien officiel WhatsApp ou Telegram."
  override val proceedToJoinButton = "Continuer et rejoindre"
  override val contributorCardTitle = "Niveau de contribution"
  override val levelBeginner = "Débutant"
  override val levelExplorer = "Explorateur"
  override val levelAmbassador = "Ambassadeur"
  override val statSubmissionsLabel = "Soumis"
  override val statReviewsLabel = "Avis"
  override val statReportsLabel = "Signalements"
  override val uploadingImageLabel = "Compression et envoi de l'image..."
  override val pickFromDeviceFiles = "Importer depuis fichiers"
  override val coverImageLabel = "Image de couverture"
  override val pickCoverFromDevice = "Choisir une couverture"
  override val pasteCoverUrl = "Ou coller l'URL (https)"
  override val removeCover = "Supprimer la couverture"
  override val coverDataTooLarge = "Image trop volumineuse"
  override val starLabelPoor = "Médiocre"
  override val starLabelFair = "Passable"
  override val starLabelGood = "Bien"
  override val starLabelVeryGood = "Très bien"
  override val starLabelExcellent = "Excellent"
  override val sortReviewsNewest = "Plus récents"
  override val sortReviewsHighest = "Meilleure note"
  override val editReview = "Modifier l'avis"
  override val deleteReview = "Supprimer l'avis"
  override val reportReview = "Signaler l'avis"
  override val ratingDistributionTitle = "Distribution des notes"
  override val myReviewTitle = "Votre avis"
  override val updateReviewButton = "Mettre à jour"
  override val myGroupsTitle = "Mes groupes soumis"
  override val statusPendingLabel = "En attente"
  override val statusApprovedLabel = "Approuvé"
  override val statusRejectedLabel = "Rejeté"
  override val rejectionReasonLabel = "Motif du rejet"
  override val maxPendingLimitReached = "Limite de 5 soumissions en attente atteinte"
  override val draftSavedToast = "Brouillon sauvegardé"
  override val stepLinkTitle = "Étape 1 : Lien"
  override val stepDetailsTitle = "Étape 2 : Détails"
  override val stepCoverTitle = "Étape 3 : Couverture"
  override val stepReviewTitle = "Étape 4 : Validation"
  override val nextButton = "Suivant"
  override val previousButton = "Précédent"
  override val searchHistoryTitle = "Recherches récentes"
  override val listViewLabel = "Vue liste"
  override val gridViewLabel = "Vue grille"
  override val openInWhatsApp = "Ouvrir dans WhatsApp"
  override val openInTelegram = "Ouvrir dans Telegram"
  override val openInBrowserConfirm = "Ouvrir le lien dans le navigateur ?"
  override val cancelLabel = "Annuler"
  override val languageSwitchedToast = "Langue mise à jour"
  override val rejectReasonPrompt = "Entrez le motif du rejet :"
  override val adminTabReviewReports = "Signalements d'avis"
  override val starPromptSelect = "Touchez les étoiles pour noter"
  override val reviewUpdatedToast = "Votre avis a été mis à jour"
  override val reviewDeletedToast = "Votre avis a été supprimé"
  override val reviewReportedToast = "Avis signalé aux modérateurs"
  override val reportReviewConfirmPrompt = "Motif du signalement de cet avis :"
  override val pasteFromClipboard = "Coller"
  override val linkValidLabel = "Lien d'invitation valide"
  override val linkCheckingDuplicate = "Vérification des doublons..."
  override val linkUniqueLabel = "Lien disponible pour publication"
  override val coverUrlHttpsError = "L'URL de couverture doit commencer par https://"
  override val editPendingGroupTitle = "Modifier le groupe en attente"
  override val resubmitGroupButton = "Modifier et renvoyer"
  override val deleteGroupConfirmTitle = "Supprimer le groupe ?"
  override val deleteGroupConfirmBody = "Cette soumission sera définitivement supprimée."
  override val myGroupsEmptyTitle = "Aucun groupe soumis"
  override val myGroupsEmptyHint = "Appuyez sur + pour publier votre premier groupe"
  override val pendingCountNotice = "Soumissions en attente"
  override val discardDraftButton = "Effacer brouillon"
  override val draftRestoredLabel = "Brouillon sauvegardé restauré"
  override val adminTabReviews = "Avis"
  override val noReviewsToModerate = "Aucun avis à modérer"
  override val noReviewReports = "Aucun signalement d'avis"
  override val adminDeleteReview = "Supprimer l'avis"
  override val brokenLinkQuickTooltip = "Signaler un lien cassé"
  override val confirmJoinMessage = "Vous allez ouvrir ce lien d'invitation externe :"
  override val clearSearchHistory = "Effacer"

  override val postTypeLabel = "Type de publication"
  override val postTypeGroup = "Groupe"
  override val postTypeChannel = "Chaîne"
  override val filterGroupsOnly = "Groupes"
  override val filterChannelsOnly = "Chaînes"
  override val subscribersUnit = "abonnés"
  override val followChannelButton = "Suivre la chaîne"
  override val openChannelInWhatsApp = "Ouvrir la chaîne dans WhatsApp"
  override val openChannelInTelegram = "Ouvrir la chaîne dans Telegram"
  override val reportReasonWrongType = "Mauvais type (Groupe vs Chaîne)"

  override val importFromLinkButton = "Importer depuis le lien"
  override val importingLinkLabel = "Récupération de l'aperçu..."
  override val importLinkSuccessToast = "Titre, description et couverture importés !"
  override val importLinkFailedToast = "Import automatique indisponible, saisissez manuellement"

  override val aiQuotaRemainingFormat = "Crédits IA quotidiens : %d / %d"
  override val aiQuotaExceededToast = "Limite IA quotidienne atteinte, réessayez demain"
  override val aiGenerateThreeTonesButton = "Générer 3 styles"
  override val aiToneFormalLabel = "Formel et pro"
  override val aiToneFriendlyLabel = "Chaleureux"
  override val aiToneEngagingLabel = "Dynamique"
  override val aiChooseToneTitle = "Choisir le style"
  override val aiRewriteTextButton = "Améliorer le texte"
  override val aiSuggestCatTagsButton = "Suggérer catégorie et tags"
  override val aiDetectLanguageButton = "Détecter la langue"
  override val aiDetectedLanguageToast = "Langue détectée :"
  override val aiSmartSearchButton = "Recherche IA"
  override val aiSmartSearchHint = "ex. chaînes Telegram arabes de programmation"
  override val aiSmartSearchAppliedToast = "Filtres intelligents appliqués"
  override val aiRunSafetyCheckButton = "Contrôle sécurité IA"

  override val myPostsTitle = "Mes publications"
  override val ownerNoteLabel = "Note de l'administrateur"
  override val immediateEditSuccessToast = "Modifications enregistrées et en ligne !"
  override val inviteChangePendingHint = "Note : modifier le lien renvoie la publication en attente"
  override val editPostTitle = "Modifier la publication"
  override val tagsMaxThreeHint = "Maximum 3 tags (séparés par des virgules)"

  override val suggestCategoryButton = "Suggérer une catégorie"
  override val suggestCategoryTitle = "Suggérer une nouvelle catégorie"
  override val suggestCategorySuccessToast = "Suggestion envoyée aux modérateurs"
  override val categoryColorLabel = "Couleur"
  override val parentCategoryLabel = "Catégorie parente (optionnel)"
  override val noParentCategoryLabel = "Catégorie principale"
  override val subcategoriesCountLabel = "sous-catégories"
  override val mergeCategoriesTitle = "Fusionner deux catégories"
  override val mergeSourceLabel = "Catégorie source (masquée)"
  override val mergeTargetLabel = "Catégorie cible"
  override val mergeCategoriesButton = "Fusionner"
  override val mergeCategoriesSuccessToast = "Catégories fusionnées"
  override val categorySuggestionsTitle = "Suggestions des utilisateurs"
  override val noCategorySuggestions = "Aucune suggestion en attente"

  override val fixOldPostsButton = "Corriger anciens posts (type=group)"
  override val fixedOldPostsToast = "Anciennes publications mises à jour :"
  override val sendOwnerNoteButton = "Contacter auteur"
  override val ownerNotePrompt = "Message visible par l'auteur :"
  override val ownerNoteSentToast = "Note envoyée à l'auteur"
  override val reportsCountBadge = "signalements"
  override val statCategorySuggestions = "Suggestions catégories"

  override val shareCardButton = "Carte de partage"
  override val shareCardTitle = "Partager la carte avec couverture"
  override val remindLaterButton = "Rappeler plus tard"
  override val remindLaterSavedLabel = "Sauvegardé"
  override val remindLaterSavedToast = "Ajouté à Rappeler plus tard"
  override val remindLaterRemovedToast = "Retiré de Rappeler plus tard"
  override val remindLaterTabTitle = "Plus tard"
  override val remindLaterEmptyTitle = "Rien de sauvegardé pour plus tard"
  override val remindLaterEmptyHint = "Sauvegardez un groupe ou une chaîne pour y revenir plus tard"

  override val publishAutoApprovedToast = "Vérifié par l'IA et publié en direct immédiatement !"
  override val instantShareTitle = "Partage & Publication IA instantanée"
  override val instantShareSubtitle = "Partagez un lien pour le vérifier par l'IA et le publier en quelques secondes"
  override val instantShareButton = "Partage rapide IA"
  override val aiStepValidatingLink = "Vérification du lien et des doublons..."
  override val aiStepImportingMeta = "Import du titre, description et couverture..."
  override val aiStepSafetyAudit = "Analyse de sécurité IA..."
  override val aiStepPublishing = "Publication en direct..."
  override val autoPublishedSuccessTitle = "Vérifié et publié en direct !"
  override val autoPublishedOpenPost = "Voir la publication"
  override val autoPublishedEditFull = "Ouvrir l'éditeur complet"
  override val duplicateFoundNotice = "Ce lien est déjà publié dans l'application"
  override val openExistingPost = "Ouvrir l'existant"
  override val queuedForReviewNotice = "L'IA a envoyé cette publication en attente de modération :"
  override val sortTopRated = "Mieux notés"
  override val verifiedOnlyFilter = "Vérifiés"
  override val dailySpotlightTitle = "Sélection IA du jour"
  override val quickStatsGroups = "Groupes"
  override val quickStatsChannels = "Chaînes"
  override val quickStatsVerified = "Vérifiés"
  override val copyFormattedInvite = "Copier l'invitation"
  override val formattedInviteCopiedToast = "Carte d'invitation copiée !"
  override val achievementsTitle = "Badges et succès"
  override val badgeFirstPost = "1re publication"
  override val badgeReviewer = "Critique actif"
  override val badgeGuardian = "Gardien"
  override val badgeExplorer = "Ambassadeur"
}
