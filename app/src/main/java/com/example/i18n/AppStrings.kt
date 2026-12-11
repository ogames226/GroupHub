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
}
