package com.example.i18n

import androidx.compose.runtime.Immutable

@Immutable
interface CommunityStrings {
  val hubsTitle: String
  val hubsSubtitle: String
  val onlineModeLabel: String
  val offlineModeLabel: String
  val manualOfflineToggle: String
  val manualOfflineHint: String
  val syncNowButton: String
  val syncingLabel: String
  val syncedLabel: String
  val pendingSyncLabel: String
  val localOnlyLabel: String
  val conflictLabel: String
  val lastSyncLabel: String
  val neverSyncedLabel: String
  val offlineReadyNoErrorTitle: String
  val offlineReadyNoErrorHint: String

  val sectionDiscoverChannels: String
  val sectionDiscoverGroups: String
  val sectionLocalChannels: String
  val sectionLocalGroups: String
  val sectionSubscribedChannels: String
  val sectionJoinedGroups: String
  val sectionSavedOffline: String
  val sectionRecentActivity: String

  val createSpaceButton: String
  val createChannelTitle: String
  val createGroupTitle: String
  val editSpaceTitle: String
  val spaceNameLabel: String
  val spaceDescriptionLabel: String
  val spaceKindChannel: String
  val spaceKindGroup: String
  val visibilityPublic: String
  val visibilityPrivate: String
  val storageModeLocal: String
  val storageModeHybrid: String
  val pickAvatarLabel: String
  val pickCoverLabel: String
  val joinByCodeButton: String
  val joinByCodeTitle: String
  val inviteCodeLabel: String
  val inviteCodeCopiedToast: String
  val invalidInviteCodeToast: String
  val joinedSuccessToast: String

  val subscribeButton: String
  val subscribedLabel: String
  val joinButton: String
  val joinedLabel: String
  val muteNotifications: String
  val unmuteNotifications: String
  val pinAction: String
  val unpinAction: String
  val saveOfflineAction: String
  val savedOfflineLabel: String
  val pinnedBannerLabel: String
  val searchInsidePlaceholder: String
  val loadOlderButton: String

  val newPostButton: String
  val editPostTitle: String
  val postTitleLabel: String
  val postContentLabel: String
  val postLinkLabel: String
  val attachImageVideo: String
  val attachFile: String
  val publishPostButton: String
  val saveChangesButton: String
  val noPostsYet: String
  val noSavedPostsYet: String
  val noActivityYet: String
  val noSpacesInSection: String
  val membersAndRolesTitle: String
  val addMemberTitle: String
  val memberNameLabel: String
  val memberIdLabel: String
  val roleOwner: String
  val roleAdmin: String
  val roleModerator: String
  val roleMember: String
  val removeMember: String
  val permissionDeniedToast: String

  val chatPlaceholder: String
  val replyToPrefix: String
  val editedLabel: String
  val viaNearbyBadge: String
  val editMessageTitle: String
  val replyAction: String
  val editAction: String
  val deleteAction: String
  val openAttachment: String
  val emptyChatHint: String

  val nearbyTitle: String
  val nearbySubtitle: String
  val nearbyRangeNotice: String
  val nearbyHostButton: String
  val nearbyScanButton: String
  val nearbyDisconnectButton: String
  val nearbyGrantBtPerm: String
  val nearbyGrantWifiPerm: String
  val nearbyBtReady: String
  val nearbyWifiReady: String
  val nearbyLanReady: String
  val nearbyStateDisconnected: String
  val nearbyStateDiscovering: String
  val nearbyStatePairing: String
  val nearbyStateConnected: String
  val nearbyStateReconnecting: String
  val nearbyPairingCodeLabel: String
  val nearbyEncryptedBadge: String
  val nearbyPeersTitle: String
  val nearbyNoPeersYet: String
  val nearbyConnectButton: String
  val nearbyTargetGroupLabel: String
  val nearbySendTestHint: String
  val nearbyFileSentToast: String
  val nearbyFileTooLargeToast: String
  val fileValidationErrorToast: String
  val searchSavedPlaceholder: String
  val clearOfflineSearch: String
  val deleteSpaceConfirm: String
  val createAction: String
  val sendAction: String
}

fun communityStringsFor(language: AppLanguage): CommunityStrings =
  when (language) {
    AppLanguage.ARABIC -> ArabicCommunityStrings
    AppLanguage.ENGLISH -> EnglishCommunityStrings
    AppLanguage.FRENCH -> FrenchCommunityStrings
  }

@Immutable
private object ArabicCommunityStrings : CommunityStrings {
  override val hubsTitle = "القنوات والقروبات"
  override val hubsSubtitle = "نظام متكامل بالإنترنت ودونه"
  override val onlineModeLabel = "متصل"
  override val offlineModeLabel = "أوفلاين"
  override val manualOfflineToggle = "وضع عدم الاتصال اليدوي"
  override val manualOfflineHint = "العمل محلياً دون استهلاك الإنترنت أو انتظار الشبكة"
  override val syncNowButton = "مزامنة الآن"
  override val syncingLabel = "جاري المزامنة..."
  override val syncedLabel = "متزامن"
  override val pendingSyncLabel = "بانتظار المزامنة"
  override val localOnlyLabel = "محلي"
  override val conflictLabel = "تعارض"
  override val lastSyncLabel = "آخر مزامنة:"
  override val neverSyncedLabel = "لم تتم المزامنة بعد"
  override val offlineReadyNoErrorTitle = "أنت في وضع عدم الاتصال"
  override val offlineReadyNoErrorHint = "يمكنك متابعة القنوات والقروبات المحلية والمحفوظة أو فتح الاتصال القريب"

  override val sectionDiscoverChannels = "اكتشف القنوات"
  override val sectionDiscoverGroups = "اكتشف القروبات"
  override val sectionLocalChannels = "القنوات المحلية"
  override val sectionLocalGroups = "القروبات المحلية"
  override val sectionSubscribedChannels = "القنوات المشترك بها"
  override val sectionJoinedGroups = "القروبات المنضم إليها"
  override val sectionSavedOffline = "المحتوى المحفوظ"
  override val sectionRecentActivity = "النشاط الأخير"

  override val createSpaceButton = "إنشاء جديد"
  override val createChannelTitle = "إنشاء قناة جديدة"
  override val createGroupTitle = "إنشاء قروب جديد"
  override val editSpaceTitle = "تعديل الإعدادات"
  override val spaceNameLabel = "الاسم"
  override val spaceDescriptionLabel = "الوصف"
  override val spaceKindChannel = "قناة"
  override val spaceKindGroup = "قروب"
  override val visibilityPublic = "عام"
  override val visibilityPrivate = "خاص (بكود دعوة)"
  override val storageModeLocal = "محلي على الهاتف فقط"
  override val storageModeHybrid = "سحابي + حفظ أوفلاين"
  override val pickAvatarLabel = "صورة رمزية"
  override val pickCoverLabel = "صورة غلاف"
  override val joinByCodeButton = "دخول بكود"
  override val joinByCodeTitle = "الانضمام بكود دعوة خاص"
  override val inviteCodeLabel = "كود الدعوة"
  override val inviteCodeCopiedToast = "تم نسخ كود الدعوة"
  override val invalidInviteCodeToast = "كود الدعوة غير صحيح أو غير موجود"
  override val joinedSuccessToast = "تم الانضمام بنجاح"

  override val subscribeButton = "اشتراك"
  override val subscribedLabel = "مشترك"
  override val joinButton = "انضمام"
  override val joinedLabel = "منضم"
  override val muteNotifications = "كتم التنبيهات"
  override val unmuteNotifications = "تفعيل التنبيهات"
  override val pinAction = "تثبيت"
  override val unpinAction = "إلغاء التثبيت"
  override val saveOfflineAction = "حفظ للأوفلاين"
  override val savedOfflineLabel = "محفوظ أوفلاين"
  override val pinnedBannerLabel = "مثبّت"
  override val searchInsidePlaceholder = "ابحث بالداخل..."
  override val loadOlderButton = "تحميل الأقدم"

  override val newPostButton = "منشور جديد"
  override val editPostTitle = "تعديل المنشور"
  override val postTitleLabel = "عنوان المنشور (اختياري)"
  override val postContentLabel = "محتوى المنشور"
  override val postLinkLabel = "رابط مرفق (https://...)"
  override val attachImageVideo = "صورة أو فيديو"
  override val attachFile = "ملف / مستند"
  override val publishPostButton = "نشر في القناة"
  override val saveChangesButton = "حفظ التعديلات"
  override val noPostsYet = "لا توجد منشورات بعد"
  override val noSavedPostsYet = "لا يوجد محتوى محفوظ للأوفلاين بعد"
  override val noActivityYet = "لا يوجد نشاط مسجل بعد"
  override val noSpacesInSection = "لا توجد عناصر في هذا القسم بعد"
  override val membersAndRolesTitle = "الأعضاء والصلاحيات"
  override val addMemberTitle = "إضافة أو ترقية عضو"
  override val memberNameLabel = "اسم العضو"
  override val memberIdLabel = "معرّف العضو"
  override val roleOwner = "مالك"
  override val roleAdmin = "مدير"
  override val roleModerator = "مشرف"
  override val roleMember = "عضو"
  override val removeMember = "إزالة"
  override val permissionDeniedToast = "لا تملك صلاحية تنفيذ هذا الإجراء"

  override val chatPlaceholder = "اكتب رسالة..."
  override val replyToPrefix = "رد على:"
  override val editedLabel = "معدّلة"
  override val viaNearbyBadge = "عبر الاتصال القريب"
  override val editMessageTitle = "تعديل الرسالة"
  override val replyAction = "رد"
  override val editAction = "تعديل"
  override val deleteAction = "حذف"
  override val openAttachment = "فتح المرفق"
  override val emptyChatHint = "ابدأ المحادثة الآن — تُحفظ الرسائل محلياً وتعمل دون إنترنت"

  override val nearbyTitle = "التواصل القريب دون إنترنت"
  override val nearbySubtitle = "Bluetooth · Wi-Fi Direct · شبكة Wi-Fi محلية"
  override val nearbyRangeNotice =
    "تنبيه النطاق: يعمل التواصل القريب ضمن نطاق البلوتوث أو Wi-Fi Direct أو نفس شبكة Wi-Fi / نقطة الاتصال فقط."
  override val nearbyHostButton = "بدء استضافة"
  override val nearbyScanButton = "بحث عن أجهزة"
  override val nearbyDisconnectButton = "قطع الاتصال"
  override val nearbyGrantBtPerm = "منح إذن البلوتوث"
  override val nearbyGrantWifiPerm = "منح إذن Wi-Fi Direct"
  override val nearbyBtReady = "البلوتوث جاهز"
  override val nearbyWifiReady = "Wi-Fi Direct جاهز"
  override val nearbyLanReady = "الشبكة المحلية جاهزة"
  override val nearbyStateDisconnected = "غير متصل"
  override val nearbyStateDiscovering = "جاري البحث..."
  override val nearbyStatePairing = "جاري الاقتران..."
  override val nearbyStateConnected = "متصل ومشفّر AES-256"
  override val nearbyStateReconnecting = "إعادة الاتصال..."
  override val nearbyPairingCodeLabel = "رمز التحقق المشترك"
  override val nearbyEncryptedBadge = "اتصال مشفر"
  override val nearbyPeersTitle = "الأجهزة القريبة المكتشفة"
  override val nearbyNoPeersYet = "لم يتم العثور على أجهزة بعد — اضغط بحث أو فعّل الاستضافة على الجهاز الآخر"
  override val nearbyConnectButton = "اتصال"
  override val nearbyTargetGroupLabel = "القروب المحلي المستلم"
  override val nearbySendTestHint = "أرسل رسالة أو ملفاً عبر الجلسة المشفرة..."
  override val nearbyFileSentToast = "تم إرسال الملف المشفر"
  override val nearbyFileTooLargeToast = "الملف كبير جداً للنقل القريب (الحد 4 ميجابايت)"
  override val fileValidationErrorToast = "نوع الملف غير مدعوم أو حجمه يتجاوز الحد المسموح"
  override val searchSavedPlaceholder = "ابحث في القنوات، القروبات، المنشورات والرسائل..."
  override val clearOfflineSearch = "مسح"
  override val deleteSpaceConfirm = "حذف نهائياً؟"
  override val createAction = "إنشاء"
  override val sendAction = "إرسال"
}

@Immutable
private object EnglishCommunityStrings : CommunityStrings {
  override val hubsTitle = "Channels & Groups"
  override val hubsSubtitle = "Unified Online & Offline Workspace"
  override val onlineModeLabel = "Online"
  override val offlineModeLabel = "Offline"
  override val manualOfflineToggle = "Manual Offline Mode"
  override val manualOfflineHint = "Work strictly locally without waiting for network calls"
  override val syncNowButton = "Sync Now"
  override val syncingLabel = "Syncing..."
  override val syncedLabel = "Synced"
  override val pendingSyncLabel = "Pending sync"
  override val localOnlyLabel = "Local only"
  override val conflictLabel = "Conflict"
  override val lastSyncLabel = "Last sync:"
  override val neverSyncedLabel = "Not synced yet"
  override val offlineReadyNoErrorTitle = "You are browsing Offline"
  override val offlineReadyNoErrorHint = "Your local channels, groups, saved posts, and Nearby mode stay fully active"

  override val sectionDiscoverChannels = "Discover Channels"
  override val sectionDiscoverGroups = "Discover Groups"
  override val sectionLocalChannels = "Local Channels"
  override val sectionLocalGroups = "Local Groups"
  override val sectionSubscribedChannels = "Subscribed"
  override val sectionJoinedGroups = "Joined Groups"
  override val sectionSavedOffline = "Saved Offline"
  override val sectionRecentActivity = "Recent Activity"

  override val createSpaceButton = "Create"
  override val createChannelTitle = "Create Channel"
  override val createGroupTitle = "Create Group"
  override val editSpaceTitle = "Edit Space"
  override val spaceNameLabel = "Name"
  override val spaceDescriptionLabel = "Description"
  override val spaceKindChannel = "Channel"
  override val spaceKindGroup = "Group"
  override val visibilityPublic = "Public"
  override val visibilityPrivate = "Private (Invite Code)"
  override val storageModeLocal = "Local on Device Only"
  override val storageModeHybrid = "Cloud + Offline Cache"
  override val pickAvatarLabel = "Avatar"
  override val pickCoverLabel = "Cover Image"
  override val joinByCodeButton = "Join Code"
  override val joinByCodeTitle = "Join Private Space by Code"
  override val inviteCodeLabel = "Invite Code"
  override val inviteCodeCopiedToast = "Invite code copied"
  override val invalidInviteCodeToast = "Invite code not found"
  override val joinedSuccessToast = "Joined successfully"

  override val subscribeButton = "Subscribe"
  override val subscribedLabel = "Subscribed"
  override val joinButton = "Join"
  override val joinedLabel = "Joined"
  override val muteNotifications = "Mute Alerts"
  override val unmuteNotifications = "Unmute Alerts"
  override val pinAction = "Pin"
  override val unpinAction = "Unpin"
  override val saveOfflineAction = "Save Offline"
  override val savedOfflineLabel = "Saved Offline"
  override val pinnedBannerLabel = "Pinned"
  override val searchInsidePlaceholder = "Search inside..."
  override val loadOlderButton = "Load older"

  override val newPostButton = "New Post"
  override val editPostTitle = "Edit Post"
  override val postTitleLabel = "Title (optional)"
  override val postContentLabel = "Post content"
  override val postLinkLabel = "Link (https://...)"
  override val attachImageVideo = "Photo or Video"
  override val attachFile = "File / Document"
  override val publishPostButton = "Publish Post"
  override val saveChangesButton = "Save Changes"
  override val noPostsYet = "No posts yet"
  override val noSavedPostsYet = "No offline saved posts yet"
  override val noActivityYet = "No recorded activity yet"
  override val noSpacesInSection = "Nothing here yet"
  override val membersAndRolesTitle = "Members & Roles"
  override val addMemberTitle = "Add or Update Member"
  override val memberNameLabel = "Member Name"
  override val memberIdLabel = "Member ID"
  override val roleOwner = "Owner"
  override val roleAdmin = "Admin"
  override val roleModerator = "Moderator"
  override val roleMember = "Member"
  override val removeMember = "Remove"
  override val permissionDeniedToast = "You do not have permission for this action"

  override val chatPlaceholder = "Type a message..."
  override val replyToPrefix = "Reply to:"
  override val editedLabel = "edited"
  override val viaNearbyBadge = "Nearby P2P"
  override val editMessageTitle = "Edit Message"
  override val replyAction = "Reply"
  override val editAction = "Edit"
  override val deleteAction = "Delete"
  override val openAttachment = "Open Attachment"
  override val emptyChatHint = "Start chatting — messages are saved locally and work offline"

  override val nearbyTitle = "Nearby Offline Communication"
  override val nearbySubtitle = "Bluetooth · Wi-Fi Direct · Local Wi-Fi LAN"
  override val nearbyRangeNotice =
    "Range notice: Nearby mode operates strictly over short-range Bluetooth, Wi-Fi Direct, or shared local Wi-Fi/Hotspot."
  override val nearbyHostButton = "Host Session"
  override val nearbyScanButton = "Scan Peers"
  override val nearbyDisconnectButton = "Disconnect"
  override val nearbyGrantBtPerm = "Enable Bluetooth"
  override val nearbyGrantWifiPerm = "Enable Wi-Fi Direct"
  override val nearbyBtReady = "Bluetooth Ready"
  override val nearbyWifiReady = "Wi-Fi Direct Ready"
  override val nearbyLanReady = "Local Wi-Fi Ready"
  override val nearbyStateDisconnected = "Disconnected"
  override val nearbyStateDiscovering = "Discovering..."
  override val nearbyStatePairing = "Pairing..."
  override val nearbyStateConnected = "Connected (AES-256)"
  override val nearbyStateReconnecting = "Reconnecting..."
  override val nearbyPairingCodeLabel = "Verification Code"
  override val nearbyEncryptedBadge = "Encrypted"
  override val nearbyPeersTitle = "Discovered Nearby Devices"
  override val nearbyNoPeersYet = "No devices found yet — tap Scan or start Host on the other device"
  override val nearbyConnectButton = "Connect"
  override val nearbyTargetGroupLabel = "Target Local Group"
  override val nearbySendTestHint = "Send an encrypted message or file..."
  override val nearbyFileSentToast = "Encrypted file sent"
  override val nearbyFileTooLargeToast = "File exceeds 4 MB Nearby limit"
  override val fileValidationErrorToast = "Unsupported file type or exceeds size limit"
  override val searchSavedPlaceholder = "Search local channels, groups, posts & chats..."
  override val clearOfflineSearch = "Clear"
  override val deleteSpaceConfirm = "Delete permanently?"
  override val createAction = "Create"
  override val sendAction = "Send"
}

@Immutable
private object FrenchCommunityStrings : CommunityStrings {
  override val hubsTitle = "Chaînes & Groupes"
  override val hubsSubtitle = "Espace en ligne et hors ligne unifié"
  override val onlineModeLabel = "En ligne"
  override val offlineModeLabel = "Hors ligne"
  override val manualOfflineToggle = "Mode hors ligne manuel"
  override val manualOfflineHint = "Travailler localement sans dépendre du réseau"
  override val syncNowButton = "Synchroniser"
  override val syncingLabel = "Synchronisation..."
  override val syncedLabel = "Synchronisé"
  override val pendingSyncLabel = "En attente"
  override val localOnlyLabel = "Local"
  override val conflictLabel = "Conflit"
  override val lastSyncLabel = "Dernière synchro :"
  override val neverSyncedLabel = "Pas encore synchronisé"
  override val offlineReadyNoErrorTitle = "Navigation hors ligne active"
  override val offlineReadyNoErrorHint = "Vos chaînes, groupes locaux, contenus enregistrés et le mode Proche restent disponibles"

  override val sectionDiscoverChannels = "Découvrir chaînes"
  override val sectionDiscoverGroups = "Découvrir groupes"
  override val sectionLocalChannels = "Chaînes locales"
  override val sectionLocalGroups = "Groupes locaux"
  override val sectionSubscribedChannels = "Abonnements"
  override val sectionJoinedGroups = "Groupes rejoints"
  override val sectionSavedOffline = "Enregistrés"
  override val sectionRecentActivity = "Activité récente"

  override val createSpaceButton = "Créer"
  override val createChannelTitle = "Créer une chaîne"
  override val createGroupTitle = "Créer un groupe"
  override val editSpaceTitle = "Modifier"
  override val spaceNameLabel = "Nom"
  override val spaceDescriptionLabel = "Description"
  override val spaceKindChannel = "Chaîne"
  override val spaceKindGroup = "Groupe"
  override val visibilityPublic = "Public"
  override val visibilityPrivate = "Privé (Code)"
  override val storageModeLocal = "Local uniquement"
  override val storageModeHybrid = "Cloud + Hors ligne"
  override val pickAvatarLabel = "Avatar"
  override val pickCoverLabel = "Couverture"
  override val joinByCodeButton = "Code privé"
  override val joinByCodeTitle = "Rejoindre avec un code"
  override val inviteCodeLabel = "Code d'invitation"
  override val inviteCodeCopiedToast = "Code copié"
  override val invalidInviteCodeToast = "Code invalide ou introuvable"
  override val joinedSuccessToast = "Rejoint avec succès"

  override val subscribeButton = "S'abonner"
  override val subscribedLabel = "Abonné"
  override val joinButton = "Rejoindre"
  override val joinedLabel = "Membre"
  override val muteNotifications = "Couper le son"
  override val unmuteNotifications = "Activer le son"
  override val pinAction = "Épingler"
  override val unpinAction = "Désépingler"
  override val saveOfflineAction = "Sauver hors ligne"
  override val savedOfflineLabel = "Sauvé hors ligne"
  override val pinnedBannerLabel = "Épinglé"
  override val searchInsidePlaceholder = "Rechercher..."
  override val loadOlderButton = "Charger plus"

  override val newPostButton = "Nouveau post"
  override val editPostTitle = "Modifier le post"
  override val postTitleLabel = "Titre (optionnel)"
  override val postContentLabel = "Contenu"
  override val postLinkLabel = "Lien (https://...)"
  override val attachImageVideo = "Image ou vidéo"
  override val attachFile = "Fichier / Document"
  override val publishPostButton = "Publier"
  override val saveChangesButton = "Enregistrer"
  override val noPostsYet = "Aucun post pour le moment"
  override val noSavedPostsYet = "Aucun post enregistré hors ligne"
  override val noActivityYet = "Aucune activité récente"
  override val noSpacesInSection = "Aucun élément ici"
  override val membersAndRolesTitle = "Membres & Rôles"
  override val addMemberTitle = "Ajouter ou modifier un membre"
  override val memberNameLabel = "Nom"
  override val memberIdLabel = "ID membre"
  override val roleOwner = "Propriétaire"
  override val roleAdmin = "Admin"
  override val roleModerator = "Modérateur"
  override val roleMember = "Membre"
  override val removeMember = "Retirer"
  override val permissionDeniedToast = "Permission refusée"

  override val chatPlaceholder = "Votre message..."
  override val replyToPrefix = "Réponse à :"
  override val editedLabel = "modifié"
  override val viaNearbyBadge = "Proche P2P"
  override val editMessageTitle = "Modifier le message"
  override val replyAction = "Répondre"
  override val editAction = "Modifier"
  override val deleteAction = "Supprimer"
  override val openAttachment = "Ouvrir"
  override val emptyChatHint = "Commencez la discussion — tout est stocké localement"

  override val nearbyTitle = "Communication locale Proche"
  override val nearbySubtitle = "Bluetooth · Wi-Fi Direct · Wi-Fi local"
  override val nearbyRangeNotice =
    "Portée locale : fonctionne uniquement via Bluetooth, Wi-Fi Direct ou un réseau Wi-Fi partagé."
  override val nearbyHostButton = "Héberger"
  override val nearbyScanButton = "Scanner"
  override val nearbyDisconnectButton = "Déconnecter"
  override val nearbyGrantBtPerm = "Activer Bluetooth"
  override val nearbyGrantWifiPerm = "Activer Wi-Fi Direct"
  override val nearbyBtReady = "Bluetooth prêt"
  override val nearbyWifiReady = "Wi-Fi Direct prêt"
  override val nearbyLanReady = "Wi-Fi local prêt"
  override val nearbyStateDisconnected = "Déconnecté"
  override val nearbyStateDiscovering = "Recherche..."
  override val nearbyStatePairing = "Appairage..."
  override val nearbyStateConnected = "Connecté (AES-256)"
  override val nearbyStateReconnecting = "Reconnexion..."
  override val nearbyPairingCodeLabel = "Code de vérification"
  override val nearbyEncryptedBadge = "Chiffré"
  override val nearbyPeersTitle = "Appareils détectés"
  override val nearbyNoPeersYet = "Aucun appareil détecté pour l'instant"
  override val nearbyConnectButton = "Connecter"
  override val nearbyTargetGroupLabel = "Groupe cible"
  override val nearbySendTestHint = "Envoyer un message ou fichier chiffré..."
  override val nearbyFileSentToast = "Fichier chiffré envoyé"
  override val nearbyFileTooLargeToast = "Fichier trop volumineux (max 4 Mo)"
  override val fileValidationErrorToast = "Type ou taille de fichier non pris en charge"
  override val searchSavedPlaceholder = "Rechercher chaînes, groupes, posts et messages..."
  override val clearOfflineSearch = "Effacer"
  override val deleteSpaceConfirm = "Supprimer définitivement ?"
  override val createAction = "Créer"
  override val sendAction = "Envoyer"
}
