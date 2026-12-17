package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Reply
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AttachFile
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Radar
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.i18n.AppStrings
import com.example.i18n.CommunityStrings
import com.example.model.CommunitySpace
import com.example.model.GroupChatMessage
import com.example.model.MemberRole
import com.example.model.MessageType
import com.example.model.SpaceMember
import com.example.model.SpacePermissions
import com.example.model.SyncState
import com.example.ui.components.GlassCard
import com.example.ui.theme.BadgeRed
import com.example.ui.theme.CrownGold
import com.example.ui.theme.LocalGroupHubColors
import com.example.ui.theme.NeonBlueEnd
import com.example.ui.theme.NeonBlueStart
import com.example.ui.theme.PurpleAccentEnd
import com.example.ui.theme.WhatsAppGreen
import com.example.util.LocalAttachmentOpener
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.launch

@Composable
fun GroupChatWorkspaceScreen(
  space: CommunitySpace?,
  messages: List<GroupChatMessage>,
  members: List<SpaceMember>,
  currentUserId: String,
  searchQuery: String,
  hasMoreMessages: Boolean,
  strings: AppStrings,
  cStrings: CommunityStrings,
  onBack: () -> Unit,
  onSearchQueryChange: (String) -> Unit,
  onLoadMoreMessages: () -> Unit,
  onToggleJoin: () -> Unit,
  onToggleMuted: () -> Unit,
  onOpenNearby: () -> Unit,
  onSendMessage: suspend (
    text: String,
    messageType: MessageType,
    attachmentUri: Uri?,
    replyTo: GroupChatMessage?,
  ) -> Result<GroupChatMessage>,
  onEditMessage: suspend (messageId: String, newText: String) -> Result<GroupChatMessage>,
  onDeleteMessage: suspend (messageId: String) -> Result<Unit>,
  onTogglePinMessage: suspend (messageId: String) -> Result<Boolean>,
  onAddOrUpdateMember: suspend (userId: String, displayName: String, role: MemberRole) -> Result<SpaceMember>,
  onRemoveMember: suspend (userId: String) -> Result<Unit>,
  onShowMessage: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  val colors = LocalGroupHubColors.current
  val context = LocalContext.current
  val scope = rememberCoroutineScope()

  var draftText by remember { mutableStateOf("") }
  var showSearch by remember { mutableStateOf(false) }
  var replyTarget by remember { mutableStateOf<GroupChatMessage?>(null) }
  var editingTarget by remember { mutableStateOf<GroupChatMessage?>(null) }
  var editDraft by remember { mutableStateOf("") }
  var showMembersSheet by remember { mutableStateOf(false) }

  val mediaPicker =
    rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
      if (uri != null) {
        scope.launch {
          onSendMessage(draftText, MessageType.IMAGE, uri, replyTarget).onSuccess {
            draftText = ""
            replyTarget = null
          }.onFailure { err ->
            onShowMessage(err.localizedMessage ?: cStrings.fileValidationErrorToast)
          }
        }
      }
    }
  val docPicker =
    rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
      if (uri != null) {
        scope.launch {
          onSendMessage(draftText, MessageType.FILE, uri, replyTarget).onSuccess {
            draftText = ""
            replyTarget = null
          }.onFailure { err ->
            onShowMessage(err.localizedMessage ?: cStrings.fileValidationErrorToast)
          }
        }
      }
    }

  val effectiveRole =
    remember(space, members, currentUserId) {
      when {
        space == null -> MemberRole.MEMBER
        space.ownerId == currentUserId -> MemberRole.OWNER
        else -> members.firstOrNull { it.userId == currentUserId }?.role ?: space.currentUserRole
      }
    }
  val pinnedMessage = remember(messages) { messages.firstOrNull { it.isPinned } }

  Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    Column(
      modifier =
        Modifier
          .fillMaxSize()
          .widthIn(max = 640.dp)
          .statusBarsPadding()
          .navigationBarsPadding()
          .imePadding(),
    ) {
      // Group Chat Top Header
      Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        IconButton(onClick = onBack, modifier = Modifier.testTag("chat_back_button")) {
          Icon(Icons.AutoMirrored.Rounded.ArrowBack, strings.backContentDesc, tint = colors.textPrimary)
        }
        Box(
          modifier =
            Modifier
              .size(38.dp)
              .clip(RoundedCornerShape(11.dp))
              .background(Brush.linearGradient(listOf(NeonBlueStart, WhatsAppGreen))),
          contentAlignment = Alignment.Center,
        ) {
          if (!space?.avatarPath.isNullOrBlank()) {
            AsyncImage(
              model = File(space!!.avatarPath!!),
              contentDescription = space.name,
              contentScale = ContentScale.Crop,
              modifier = Modifier.fillMaxSize(),
            )
          } else {
            Icon(Icons.Rounded.Forum, null, tint = Color.White, modifier = Modifier.size(20.dp))
          }
        }
        Spacer(modifier = Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = space?.name ?: cStrings.spaceKindGroup,
            color = colors.textPrimary,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          Text(
            text =
              "${space?.memberCount ?: 1} ${strings.memberUnit} · " +
                when {
                  space?.isLocalOnly == true -> cStrings.localOnlyLabel
                  space?.syncState == SyncState.SYNCED -> cStrings.syncedLabel
                  else -> cStrings.pendingSyncLabel
                },
            color = colors.textSecondary,
            style = MaterialTheme.typography.labelSmall,
          )
        }
        IconButton(onClick = onOpenNearby, modifier = Modifier.testTag("chat_nearby_shortcut")) {
          Icon(Icons.Rounded.Radar, cStrings.nearbyTitle, tint = NeonBlueEnd)
        }
        IconButton(onClick = { showSearch = !showSearch }) {
          Icon(Icons.Rounded.Search, cStrings.searchInsidePlaceholder, tint = colors.textPrimary)
        }
        IconButton(onClick = onToggleMuted) {
          Icon(
            imageVector = if (space?.isMuted == true) Icons.Rounded.NotificationsOff else Icons.Rounded.Notifications,
            contentDescription = cStrings.muteNotifications,
            tint = if (space?.isMuted == true) colors.textMuted else NeonBlueEnd,
          )
        }
        IconButton(onClick = { showMembersSheet = true }, modifier = Modifier.testTag("chat_members_button")) {
          Icon(Icons.Rounded.Group, cStrings.membersAndRolesTitle, tint = PurpleAccentEnd)
        }
      }

      if (showSearch) {
        OutlinedTextField(
          value = searchQuery,
          onValueChange = onSearchQueryChange,
          singleLine = true,
          placeholder = { Text(cStrings.searchInsidePlaceholder) },
          modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 4.dp),
        )
      }

      if (pinnedMessage != null) {
        Row(
          modifier =
            Modifier
              .fillMaxWidth()
              .padding(horizontal = 14.dp, vertical = 4.dp)
              .clip(RoundedCornerShape(12.dp))
              .background(CrownGold.copy(alpha = 0.14f))
              .padding(horizontal = 10.dp, vertical = 6.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Icon(Icons.Rounded.PushPin, null, tint = CrownGold, modifier = Modifier.size(16.dp))
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            text = "${pinnedMessage.senderName}: ${pinnedMessage.text}",
            color = colors.textPrimary,
            style = MaterialTheme.typography.labelSmall,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
      }

      // Paginated Reverse Messages List
      LazyColumn(
        modifier = Modifier.weight(1f).fillMaxWidth().padding(horizontal = 14.dp),
        reverseLayout = true,
        contentPadding = PaddingValues(vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        if (messages.isEmpty()) {
          item(key = "empty_chat") {
            GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 16.dp) {
              Text(
                text = cStrings.emptyChatHint,
                color = colors.textSecondary,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(18.dp),
              )
            }
          }
        } else {
          items(messages, key = { it.id }) { msg ->
            ChatMessageBubble(
              msg = msg,
              isOwn = msg.senderId == currentUserId,
              effectiveRole = effectiveRole,
              cStrings = cStrings,
              onReply = { replyTarget = msg },
              onEdit = {
                editingTarget = msg
                editDraft = msg.text
              },
              onDelete = {
                scope.launch { onDeleteMessage(msg.id) }
              },
              onPin = {
                scope.launch { onTogglePinMessage(msg.id) }
              },
              onOpenAttachment = {
                LocalAttachmentOpener.openLocalAttachment(context, msg.attachmentLocalPath, msg.attachmentMime)
              },
            )
          }

          if (hasMoreMessages) {
            item(key = "load_older_messages") {
              OutlinedButton(onClick = onLoadMoreMessages, modifier = Modifier.fillMaxWidth()) {
                Text(cStrings.loadOlderButton)
              }
            }
          }
        }
      }

      // Reply Bar
      if (replyTarget != null) {
        Row(
          modifier =
            Modifier
              .fillMaxWidth()
              .background(colors.chipInactiveBg)
              .padding(horizontal = 14.dp, vertical = 6.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Icon(Icons.AutoMirrored.Rounded.Reply, null, tint = NeonBlueEnd, modifier = Modifier.size(16.dp))
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            text = "${cStrings.replyToPrefix} ${replyTarget!!.senderName} — ${replyTarget!!.text}",
            color = colors.textPrimary,
            style = MaterialTheme.typography.labelSmall,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
          )
          IconButton(onClick = { replyTarget = null }) {
            Icon(Icons.Rounded.Close, strings.closeLabel, tint = colors.textMuted)
          }
        }
      }

      // Composer Bar
      Row(
        modifier =
          Modifier
            .fillMaxWidth()
            .background(colors.navDock)
            .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        IconButton(
          onClick = {
            mediaPicker.launch(
              PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageAndVideo)
            )
          },
          modifier = Modifier.testTag("chat_attach_media_button"),
        ) {
          Icon(Icons.Rounded.Image, cStrings.attachImageVideo, tint = NeonBlueEnd)
        }
        IconButton(
          onClick = { docPicker.launch(arrayOf("application/pdf", "text/*", "application/*")) },
          modifier = Modifier.testTag("chat_attach_file_button"),
        ) {
          Icon(Icons.Rounded.AttachFile, cStrings.attachFile, tint = PurpleAccentEnd)
        }
        OutlinedTextField(
          value = draftText,
          onValueChange = { draftText = it.take(2000) },
          placeholder = { Text(cStrings.chatPlaceholder) },
          maxLines = 4,
          shape = RoundedCornerShape(16.dp),
          modifier = Modifier.weight(1f).testTag("chat_composer_input"),
        )
        Spacer(modifier = Modifier.width(6.dp))
        IconButton(
          onClick = {
            val text = draftText.trim()
            if (text.isNotEmpty()) {
              scope.launch {
                onSendMessage(text, MessageType.TEXT, null, replyTarget).onSuccess {
                  draftText = ""
                  replyTarget = null
                }
              }
            }
          },
          enabled = draftText.isNotBlank(),
          modifier = Modifier.testTag("chat_send_button"),
        ) {
          Icon(
            imageVector = Icons.AutoMirrored.Rounded.Send,
            contentDescription = cStrings.sendAction,
            tint = if (draftText.isNotBlank()) NeonBlueEnd else colors.textMuted,
          )
        }
      }
    }
  }

  if (editingTarget != null) {
    AlertDialog(
      onDismissRequest = { editingTarget = null },
      title = { Text(cStrings.editMessageTitle) },
      text = {
        OutlinedTextField(
          value = editDraft,
          onValueChange = { editDraft = it.take(2000) },
          modifier = Modifier.fillMaxWidth(),
        )
      },
      confirmButton = {
        Button(
          enabled = editDraft.isNotBlank(),
          onClick = {
            val target = editingTarget ?: return@Button
            scope.launch {
              onEditMessage(target.id, editDraft).onSuccess { editingTarget = null }
            }
          },
        ) { Text(cStrings.saveChangesButton) }
      },
      dismissButton = {
        TextButton(onClick = { editingTarget = null }) { Text(strings.cancelLabel) }
      },
    )
  }

  if (showMembersSheet) {
    SpaceMembersBottomSheet(
      members = members,
      strings = strings,
      cStrings = cStrings,
      onDismiss = { showMembersSheet = false },
      onAddOrUpdateMember = { uid, name, role ->
        scope.launch {
          onAddOrUpdateMember(uid, name, role).onFailure {
            onShowMessage(cStrings.permissionDeniedToast)
          }
        }
      },
      onRemoveMember = { uid ->
        scope.launch {
          onRemoveMember(uid).onFailure {
            onShowMessage(cStrings.permissionDeniedToast)
          }
        }
      },
    )
  }
}

@Composable
private fun ChatMessageBubble(
  msg: GroupChatMessage,
  isOwn: Boolean,
  effectiveRole: MemberRole,
  cStrings: CommunityStrings,
  onReply: () -> Unit,
  onEdit: () -> Unit,
  onDelete: () -> Unit,
  onPin: () -> Unit,
  onOpenAttachment: () -> Unit,
) {
  val colors = LocalGroupHubColors.current
  var showMenu by remember { mutableStateOf(false) }
  val timeStr = remember(msg.createdAtMillis) {
    SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(msg.createdAtMillis))
  }

  Column(
    modifier = Modifier.fillMaxWidth(),
    horizontalAlignment = if (isOwn) Alignment.End else Alignment.Start,
  ) {
    GlassCard(
      modifier = Modifier.widthIn(max = 310.dp).testTag("chat_msg_${msg.id}"),
      cornerRadius = 16.dp,
      borderColor = if (msg.isPinned) CrownGold.copy(alpha = 0.5f) else null,
    ) {
      Column(modifier = Modifier.padding(11.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
          Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
              text = msg.senderName,
              color = if (isOwn) NeonBlueEnd else PurpleAccentEnd,
              style = MaterialTheme.typography.labelMedium,
              fontWeight = FontWeight.Bold,
            )
            if (msg.viaNearby) {
              Text(cStrings.viaNearbyBadge, color = WhatsAppGreen, style = MaterialTheme.typography.labelSmall)
            }
          }
          Box {
            IconButton(onClick = { showMenu = true }) {
              Icon(Icons.Rounded.MoreVert, cStrings.editAction, tint = colors.textMuted, modifier = Modifier.size(16.dp))
            }
            DropdownMenu(expanded = showMenu, onDismissRequest = { showMenu = false }) {
              DropdownMenuItem(
                text = { Text(cStrings.replyAction) },
                leadingIcon = { Icon(Icons.AutoMirrored.Rounded.Reply, null) },
                onClick = {
                  showMenu = false
                  onReply()
                },
              )
              if (SpacePermissions.canPinContent(effectiveRole)) {
                DropdownMenuItem(
                  text = { Text(if (msg.isPinned) cStrings.unpinAction else cStrings.pinAction) },
                  leadingIcon = { Icon(Icons.Rounded.PushPin, null) },
                  onClick = {
                    showMenu = false
                    onPin()
                  },
                )
              }
              if (isOwn && msg.messageType == MessageType.TEXT) {
                DropdownMenuItem(
                  text = { Text(cStrings.editAction) },
                  leadingIcon = { Icon(Icons.Rounded.Edit, null) },
                  onClick = {
                    showMenu = false
                    onEdit()
                  },
                )
              }
              if (SpacePermissions.canDeleteMessage(effectiveRole, msg.senderId, msg.senderId) || isOwn) {
                DropdownMenuItem(
                  text = { Text(cStrings.deleteAction, color = BadgeRed) },
                  leadingIcon = { Icon(Icons.Rounded.Delete, null, tint = BadgeRed) },
                  onClick = {
                    showMenu = false
                    onDelete()
                  },
                )
              }
            }
          }
        }

        if (!msg.replyPreviewText.isNullOrBlank()) {
          Box(
            modifier =
              Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .background(colors.chipInactiveBg)
                .padding(horizontal = 8.dp, vertical = 4.dp),
          ) {
            Text(
              text = "${cStrings.replyToPrefix} ${msg.replyPreviewText}",
              color = colors.textSecondary,
              style = MaterialTheme.typography.labelSmall,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
        }

        if (msg.messageType == MessageType.IMAGE && !msg.attachmentLocalPath.isNullOrBlank()) {
          AsyncImage(
            model = File(msg.attachmentLocalPath),
            contentDescription = msg.attachmentName,
            contentScale = ContentScale.Crop,
            modifier =
              Modifier
                .fillMaxWidth()
                .height(150.dp)
                .clip(RoundedCornerShape(10.dp))
                .clickable(onClick = onOpenAttachment),
          )
        } else if (!msg.attachmentLocalPath.isNullOrBlank() || !msg.attachmentName.isNullOrBlank()) {
          Row(
            modifier =
              Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(colors.chipInactiveBg)
                .clickable(onClick = onOpenAttachment)
                .padding(8.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Icon(Icons.Rounded.AttachFile, null, tint = NeonBlueEnd, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = msg.attachmentName ?: cStrings.openAttachment,
              color = colors.textPrimary,
              style = MaterialTheme.typography.labelMedium,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
        }

        if (msg.text.isNotBlank()) {
          Text(msg.text, color = colors.textPrimary, style = MaterialTheme.typography.bodyMedium)
        }

        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
          Text(timeStr, color = colors.textMuted, style = MaterialTheme.typography.labelSmall)
          if (msg.isEdited) {
            Text(cStrings.editedLabel, color = colors.textMuted, style = MaterialTheme.typography.labelSmall)
          }
        }
      }
    }
  }
}
