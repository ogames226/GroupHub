package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AttachFile
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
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
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.i18n.AppStrings
import com.example.i18n.CommunityStrings
import com.example.model.ChannelPost
import com.example.model.CommunitySpace
import com.example.model.MemberRole
import com.example.model.PostMediaType
import com.example.model.SpaceMember
import com.example.model.SpacePermissions
import com.example.model.SpaceVisibility
import com.example.model.SyncState
import com.example.ui.components.GlassCard
import com.example.ui.components.NeonGradientButton
import com.example.ui.theme.BadgeRed
import com.example.ui.theme.CrownGold
import com.example.ui.theme.LocalGroupHubColors
import com.example.ui.theme.NeonBlueEnd
import com.example.ui.theme.NeonBlueStart
import com.example.ui.theme.PurpleAccentEnd
import com.example.ui.theme.PurpleAccentStart
import com.example.ui.theme.WhatsAppGreen
import com.example.util.LocalAttachmentOpener
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChannelWorkspaceScreen(
  space: CommunitySpace?,
  posts: List<ChannelPost>,
  members: List<SpaceMember>,
  currentUserId: String,
  searchQuery: String,
  hasMorePosts: Boolean,
  strings: AppStrings,
  cStrings: CommunityStrings,
  onBack: () -> Unit,
  onSearchQueryChange: (String) -> Unit,
  onLoadMorePosts: () -> Unit,
  onToggleSubscribe: () -> Unit,
  onToggleFavorite: () -> Unit,
  onToggleMuted: () -> Unit,
  onPublishPost: suspend (title: String, content: String, mediaType: PostMediaType, linkUrl: String, mediaUri: Uri?) -> Result<ChannelPost>,
  onEditPost: suspend (postId: String, title: String, content: String, linkUrl: String) -> Result<ChannelPost>,
  onDeletePost: suspend (postId: String) -> Result<Unit>,
  onTogglePinPost: suspend (postId: String) -> Result<Boolean>,
  onToggleSaveOfflinePost: (postId: String) -> Unit,
  onAddOrUpdateMember: suspend (userId: String, displayName: String, role: MemberRole) -> Result<SpaceMember>,
  onRemoveMember: suspend (userId: String) -> Result<Unit>,
  onDeleteSpace: suspend () -> Result<Unit>,
  onShowMessage: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  val colors = LocalGroupHubColors.current
  val context = LocalContext.current
  val clipboard = LocalClipboardManager.current
  val uriHandler = LocalUriHandler.current
  val scope = rememberCoroutineScope()

  var showSearch by remember { mutableStateOf(false) }
  var showComposer by remember { mutableStateOf(false) }
  var editingPost by remember { mutableStateOf<ChannelPost?>(null) }
  var showMembersSheet by remember { mutableStateOf(false) }
  var showDeleteChannelConfirm by remember { mutableStateOf(false) }

  val effectiveRole =
    remember(space, members, currentUserId) {
      when {
        space == null -> MemberRole.MEMBER
        space.ownerId == currentUserId -> MemberRole.OWNER
        else -> members.firstOrNull { it.userId == currentUserId }?.role ?: space.currentUserRole
      }
    }
  val canPost = SpacePermissions.canPostInChannel(effectiveRole)
  val canManage = SpacePermissions.canManageSpace(effectiveRole)
  val pinnedPost = remember(posts) { posts.firstOrNull { it.isPinned } }

  Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    Column(
      modifier =
        Modifier
          .fillMaxSize()
          .widthIn(max = 640.dp)
          .statusBarsPadding()
          .padding(horizontal = 16.dp),
    ) {
      Spacer(modifier = Modifier.height(6.dp))

      // Top Toolbar
      Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        IconButton(onClick = onBack, modifier = Modifier.testTag("channel_back_button")) {
          Icon(Icons.AutoMirrored.Rounded.ArrowBack, strings.backContentDesc, tint = colors.textPrimary)
        }
        Text(
          text = space?.name ?: cStrings.spaceKindChannel,
          color = colors.textPrimary,
          style = MaterialTheme.typography.titleMedium,
          fontWeight = FontWeight.Bold,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
          modifier = Modifier.weight(1f),
        )
        IconButton(onClick = { showSearch = !showSearch }) {
          Icon(Icons.Rounded.Search, cStrings.searchInsidePlaceholder, tint = NeonBlueEnd)
        }
        IconButton(onClick = onToggleFavorite) {
          Icon(
            imageVector = if (space?.isFavorite == true) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
            contentDescription = strings.favoriteToggleDesc,
            tint = if (space?.isFavorite == true) BadgeRed else colors.textSecondary,
          )
        }
        IconButton(onClick = onToggleMuted) {
          Icon(
            imageVector = if (space?.isMuted == true) Icons.Rounded.NotificationsOff else Icons.Rounded.Notifications,
            contentDescription = cStrings.muteNotifications,
            tint = if (space?.isMuted == true) colors.textMuted else NeonBlueEnd,
          )
        }
        if (canManage) {
          IconButton(onClick = { showMembersSheet = true }, modifier = Modifier.testTag("channel_members_button")) {
            Icon(Icons.Rounded.Group, cStrings.membersAndRolesTitle, tint = PurpleAccentEnd)
          }
        }
      }

      if (showSearch) {
        OutlinedTextField(
          value = searchQuery,
          onValueChange = onSearchQueryChange,
          singleLine = true,
          placeholder = { Text(cStrings.searchInsidePlaceholder) },
          modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
        )
      }

      LazyColumn(
        modifier = Modifier.weight(1f).fillMaxWidth(),
        contentPadding = PaddingValues(bottom = 88.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        if (space != null) {
          item(key = "channel_header") {
            GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 18.dp) {
              Column(modifier = Modifier.fillMaxWidth()) {
                if (!space.coverPath.isNullOrBlank()) {
                  AsyncImage(
                    model = File(space.coverPath),
                    contentDescription = space.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxWidth().height(130.dp),
                  )
                }
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                  Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                      modifier =
                        Modifier
                          .size(48.dp)
                          .clip(RoundedCornerShape(14.dp))
                          .background(Brush.linearGradient(listOf(PurpleAccentStart, NeonBlueEnd))),
                      contentAlignment = Alignment.Center,
                    ) {
                      if (!space.avatarPath.isNullOrBlank()) {
                        AsyncImage(
                          model = File(space.avatarPath),
                          contentDescription = space.name,
                          contentScale = ContentScale.Crop,
                          modifier = Modifier.fillMaxSize(),
                        )
                      } else {
                        Icon(Icons.Rounded.Campaign, null, tint = Color.White)
                      }
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                      Text(space.name, color = colors.textPrimary, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                      Text(
                        text =
                          "${space.memberCount} ${strings.subscribersUnit} · " +
                            when {
                              space.isLocalOnly -> cStrings.localOnlyLabel
                              space.syncState == SyncState.SYNCED -> cStrings.syncedLabel
                              else -> cStrings.pendingSyncLabel
                            },
                        color = colors.textSecondary,
                        style = MaterialTheme.typography.labelSmall,
                      )
                    }
                    Button(
                      onClick = onToggleSubscribe,
                      modifier = Modifier.testTag("channel_subscribe_button"),
                    ) {
                      Text(if (space.isSubscribedOrJoined) cStrings.subscribedLabel else cStrings.subscribeButton)
                    }
                  }

                  if (space.description.isNotBlank()) {
                    Text(space.description, color = colors.textSecondary, style = MaterialTheme.typography.bodySmall)
                  }

                  if (space.visibility == SpaceVisibility.PRIVATE && space.inviteCode.isNotBlank()) {
                    Row(
                      modifier =
                        Modifier
                          .fillMaxWidth()
                          .clip(RoundedCornerShape(10.dp))
                          .background(colors.chipInactiveBg)
                          .clickable {
                            clipboard.setText(AnnotatedString(space.inviteCode))
                            onShowMessage(cStrings.inviteCodeCopiedToast)
                          }
                          .padding(horizontal = 10.dp, vertical = 8.dp),
                      verticalAlignment = Alignment.CenterVertically,
                      horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                      Text(
                        text = "${cStrings.inviteCodeLabel}: ${space.inviteCode}",
                        color = CrownGold,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.labelMedium,
                      )
                      Icon(Icons.Rounded.ContentCopy, cStrings.inviteCodeLabel, tint = CrownGold, modifier = Modifier.size(16.dp))
                    }
                  }

                  if (canManage) {
                    Row(horizontalArrangement = Arrangement.End, modifier = Modifier.fillMaxWidth()) {
                      TextButton(onClick = { showDeleteChannelConfirm = true }) {
                        Text(cStrings.deleteAction, color = BadgeRed)
                      }
                    }
                  }
                }
              }
            }
          }
        }

        if (pinnedPost != null) {
          item(key = "pinned_banner") {
            GlassCard(
              modifier = Modifier.fillMaxWidth(),
              cornerRadius = 14.dp,
              borderColor = CrownGold.copy(alpha = 0.55f),
            ) {
              Row(
                modifier = Modifier.fillMaxWidth().padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Icon(Icons.Rounded.PushPin, null, tint = CrownGold, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Column(modifier = Modifier.weight(1f)) {
                  Text(cStrings.pinnedBannerLabel, color = CrownGold, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                  Text(
                    text = pinnedPost.title.ifBlank { pinnedPost.content },
                    color = colors.textPrimary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                  )
                }
              }
            }
          }
        }

        if (posts.isEmpty()) {
          item(key = "empty_posts") {
            GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 16.dp) {
              Column(
                modifier = Modifier.fillMaxWidth().padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
              ) {
                Text(cStrings.noPostsYet, color = colors.textPrimary, fontWeight = FontWeight.Bold)
              }
            }
          }
        } else {
          items(posts, key = { it.id }) { post ->
            var showMenu by remember { mutableStateOf(false) }
            val dateStr = remember(post.createdAtMillis) {
              SimpleDateFormat("MM-dd HH:mm", Locale.getDefault()).format(Date(post.createdAtMillis))
            }
            GlassCard(modifier = Modifier.fillMaxWidth().testTag("channel_post_${post.id}"), cornerRadius = 16.dp) {
              Column(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                  Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                      Text(post.authorName, color = NeonBlueEnd, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                      if (post.isPinned) {
                        Icon(Icons.Rounded.PushPin, null, tint = CrownGold, modifier = Modifier.size(14.dp))
                      }
                    }
                    Text(dateStr, color = colors.textMuted, style = MaterialTheme.typography.labelSmall)
                  }
                  IconButton(onClick = { onToggleSaveOfflinePost(post.id) }) {
                    Icon(
                      imageVector = if (post.isSavedOffline) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                      contentDescription = cStrings.saveOfflineAction,
                      tint = if (post.isSavedOffline) CrownGold else colors.textSecondary,
                    )
                  }
                  if (SpacePermissions.canPinContent(effectiveRole) ||
                    SpacePermissions.canEditOrDeletePost(effectiveRole, post.authorId, currentUserId)
                  ) {
                    Box {
                      IconButton(onClick = { showMenu = true }) {
                        Icon(Icons.Rounded.MoreVert, strings.moreContentDesc, tint = colors.textSecondary)
                      }
                      DropdownMenu(expanded = showMenu, onDismissRequest = { showMenu = false }) {
                        if (SpacePermissions.canPinContent(effectiveRole)) {
                          DropdownMenuItem(
                            text = { Text(if (post.isPinned) cStrings.unpinAction else cStrings.pinAction) },
                            leadingIcon = { Icon(Icons.Rounded.PushPin, null) },
                            onClick = {
                              showMenu = false
                              scope.launch { onTogglePinPost(post.id) }
                            },
                          )
                        }
                        if (SpacePermissions.canEditOrDeletePost(effectiveRole, post.authorId, currentUserId)) {
                          DropdownMenuItem(
                            text = { Text(cStrings.editAction) },
                            leadingIcon = { Icon(Icons.Rounded.Edit, null) },
                            onClick = {
                              showMenu = false
                              editingPost = post
                            },
                          )
                          DropdownMenuItem(
                            text = { Text(cStrings.deleteAction, color = BadgeRed) },
                            leadingIcon = { Icon(Icons.Rounded.Delete, null, tint = BadgeRed) },
                            onClick = {
                              showMenu = false
                              scope.launch { onDeletePost(post.id) }
                            },
                          )
                        }
                      }
                    }
                  }
                }

                if (post.title.isNotBlank()) {
                  Text(post.title, color = colors.textPrimary, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }
                if (post.content.isNotBlank()) {
                  Text(post.content, color = colors.textPrimary, style = MaterialTheme.typography.bodyMedium)
                }

                if (post.mediaType == PostMediaType.IMAGE && !post.attachmentLocalPath.isNullOrBlank()) {
                  AsyncImage(
                    model = File(post.attachmentLocalPath),
                    contentDescription = post.attachmentName,
                    contentScale = ContentScale.Crop,
                    modifier =
                      Modifier
                        .fillMaxWidth()
                        .height(190.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable {
                          LocalAttachmentOpener.openLocalAttachment(context, post.attachmentLocalPath, post.attachmentMime)
                        },
                  )
                } else if (!post.attachmentLocalPath.isNullOrBlank() || !post.attachmentName.isNullOrBlank()) {
                  Row(
                    modifier =
                      Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(colors.chipInactiveBg)
                        .clickable {
                          LocalAttachmentOpener.openLocalAttachment(context, post.attachmentLocalPath, post.attachmentMime)
                        }
                        .padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                  ) {
                    Icon(Icons.Rounded.AttachFile, null, tint = NeonBlueEnd)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                      text = post.attachmentName ?: cStrings.openAttachment,
                      color = colors.textPrimary,
                      modifier = Modifier.weight(1f),
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis,
                    )
                    Text(cStrings.openAttachment, color = NeonBlueEnd, style = MaterialTheme.typography.labelSmall)
                  }
                }

                if (post.linkUrl.isNotBlank()) {
                  Row(
                    modifier =
                      Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .border(1.dp, NeonBlueEnd.copy(alpha = 0.45f), RoundedCornerShape(10.dp))
                        .clickable { runCatching { uriHandler.openUri(post.linkUrl) } }
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                  ) {
                    Icon(Icons.Rounded.Link, null, tint = NeonBlueEnd, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(post.linkUrl, color = NeonBlueEnd, maxLines = 1, overflow = TextOverflow.Ellipsis)
                  }
                }
              }
            }
          }

          if (hasMorePosts) {
            item(key = "load_more_posts") {
              OutlinedButton(onClick = onLoadMorePosts, modifier = Modifier.fillMaxWidth()) {
                Text(cStrings.loadOlderButton)
              }
            }
          }
        }
      }
    }

    if (canPost) {
      FloatingActionButton(
        onClick = { showComposer = true },
        containerColor = NeonBlueStart,
        contentColor = Color.White,
        modifier =
          Modifier
            .align(Alignment.BottomEnd)
            .padding(20.dp)
            .testTag("channel_new_post_fab"),
      ) {
        Icon(Icons.Rounded.Add, cStrings.newPostButton)
      }
    }
  }

  if (showComposer || editingPost != null) {
    ChannelPostComposerSheet(
      editing = editingPost,
      strings = strings,
      cStrings = cStrings,
      onDismiss = {
        showComposer = false
        editingPost = null
      },
      onSubmitNew = { title, content, mediaType, linkUrl, uri ->
        scope.launch {
          val res = onPublishPost(title, content, mediaType, linkUrl, uri)
          res.onSuccess {
            showComposer = false
          }.onFailure { err ->
            onShowMessage(err.localizedMessage ?: cStrings.fileValidationErrorToast)
          }
        }
      },
      onSubmitEdit = { postId, title, content, linkUrl ->
        scope.launch {
          val res = onEditPost(postId, title, content, linkUrl)
          res.onSuccess {
            editingPost = null
          }.onFailure { err ->
            onShowMessage(err.localizedMessage ?: cStrings.permissionDeniedToast)
          }
        }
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

  if (showDeleteChannelConfirm) {
    AlertDialog(
      onDismissRequest = { showDeleteChannelConfirm = false },
      title = { Text(cStrings.deleteSpaceConfirm) },
      confirmButton = {
        Button(
          onClick = {
            showDeleteChannelConfirm = false
            scope.launch {
              onDeleteSpace().onSuccess { onBack() }
            }
          },
        ) { Text(cStrings.deleteAction) }
      },
      dismissButton = {
        TextButton(onClick = { showDeleteChannelConfirm = false }) { Text(strings.cancelLabel) }
      },
    )
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ChannelPostComposerSheet(
  editing: ChannelPost?,
  strings: AppStrings,
  cStrings: CommunityStrings,
  onDismiss: () -> Unit,
  onSubmitNew: (String, String, PostMediaType, String, Uri?) -> Unit,
  onSubmitEdit: (String, String, String, String) -> Unit,
) {
  var title by remember(editing) { mutableStateOf(editing?.title.orEmpty()) }
  var content by remember(editing) { mutableStateOf(editing?.content.orEmpty()) }
  var linkUrl by remember(editing) { mutableStateOf(editing?.linkUrl.orEmpty()) }
  var mediaType by remember(editing) { mutableStateOf(editing?.mediaType ?: PostMediaType.TEXT) }
  var selectedUri by remember { mutableStateOf<Uri?>(null) }

  val mediaPicker =
    rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
      if (uri != null) {
        selectedUri = uri
        mediaType = PostMediaType.IMAGE
      }
    }
  val docPicker =
    rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
      if (uri != null) {
        selectedUri = uri
        mediaType = PostMediaType.FILE
      }
    }

  ModalBottomSheet(onDismissRequest = onDismiss) {
    Column(
      modifier =
        Modifier
          .fillMaxWidth()
          .verticalScroll(rememberScrollState())
          .padding(horizontal = 18.dp, vertical = 10.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Text(
        text = if (editing == null) cStrings.newPostButton else cStrings.editPostTitle,
        style = MaterialTheme.typography.titleLarge,
        fontWeight = FontWeight.Bold,
      )

      OutlinedTextField(
        value = title,
        onValueChange = { title = it.take(120) },
        singleLine = true,
        label = { Text(cStrings.postTitleLabel) },
        modifier = Modifier.fillMaxWidth(),
      )

      OutlinedTextField(
        value = content,
        onValueChange = { content = it.take(4000) },
        minLines = 3,
        maxLines = 6,
        label = { Text(cStrings.postContentLabel) },
        modifier = Modifier.fillMaxWidth().testTag("channel_post_content_input"),
      )

      OutlinedTextField(
        value = linkUrl,
        onValueChange = {
          linkUrl = it.take(400)
          if (it.startsWith("https://") && selectedUri == null) {
            mediaType = PostMediaType.LINK
          }
        },
        singleLine = true,
        label = { Text(cStrings.postLinkLabel) },
        modifier = Modifier.fillMaxWidth(),
      )

      if (editing == null) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          OutlinedButton(
            onClick = {
              mediaPicker.launch(
                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageAndVideo)
              )
            },
            modifier = Modifier.weight(1f),
          ) {
            Icon(Icons.Rounded.Image, null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(cStrings.attachImageVideo, maxLines = 1, overflow = TextOverflow.Ellipsis)
          }
          OutlinedButton(
            onClick = { docPicker.launch(arrayOf("application/pdf", "text/*", "application/*")) },
            modifier = Modifier.weight(1f),
          ) {
            Icon(Icons.Rounded.AttachFile, null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(cStrings.attachFile, maxLines = 1, overflow = TextOverflow.Ellipsis)
          }
        }
      }

      NeonGradientButton(
        text = if (editing == null) cStrings.publishPostButton else cStrings.saveChangesButton,
        enabled = content.isNotBlank() || selectedUri != null || linkUrl.isNotBlank(),
        onClick = {
          if (editing == null) {
            onSubmitNew(title, content, mediaType, linkUrl, selectedUri)
          } else {
            onSubmitEdit(editing.id, title, content, linkUrl)
          }
        },
        modifier = Modifier.fillMaxWidth().testTag("channel_post_submit"),
      )

      Spacer(modifier = Modifier.height(16.dp))
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SpaceMembersBottomSheet(
  members: List<SpaceMember>,
  strings: AppStrings,
  cStrings: CommunityStrings,
  onDismiss: () -> Unit,
  onAddOrUpdateMember: (userId: String, displayName: String, role: MemberRole) -> Unit,
  onRemoveMember: (userId: String) -> Unit,
) {
  var userIdInput by remember { mutableStateOf("") }
  var displayNameInput by remember { mutableStateOf("") }
  var selectedRole by remember { mutableStateOf(MemberRole.MODERATOR) }

  ModalBottomSheet(onDismissRequest = onDismiss) {
    Column(
      modifier =
        Modifier
          .fillMaxWidth()
          .verticalScroll(rememberScrollState())
          .padding(horizontal = 18.dp, vertical = 10.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Text(cStrings.membersAndRolesTitle, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)

      OutlinedTextField(
        value = displayNameInput,
        onValueChange = { displayNameInput = it.take(40) },
        singleLine = true,
        label = { Text(cStrings.memberNameLabel) },
        modifier = Modifier.fillMaxWidth(),
      )
      OutlinedTextField(
        value = userIdInput,
        onValueChange = { userIdInput = it.take(48) },
        singleLine = true,
        label = { Text(cStrings.memberIdLabel) },
        modifier = Modifier.fillMaxWidth(),
      )
      Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        listOf(MemberRole.ADMIN, MemberRole.MODERATOR, MemberRole.MEMBER).forEach { role ->
          FilterChip(
            selected = selectedRole == role,
            onClick = { selectedRole = role },
            label = {
              Text(
                when (role) {
                  MemberRole.OWNER -> cStrings.roleOwner
                  MemberRole.ADMIN -> cStrings.roleAdmin
                  MemberRole.MODERATOR -> cStrings.roleModerator
                  MemberRole.MEMBER -> cStrings.roleMember
                }
              )
            },
          )
        }
      }
      Button(
        onClick = {
          val id = userIdInput.trim().ifBlank { displayNameInput.trim().lowercase().replace(" ", "_") }
          if (id.isNotBlank()) {
            onAddOrUpdateMember(id, displayNameInput.ifBlank { id }, selectedRole)
            userIdInput = ""
            displayNameInput = ""
          }
        },
        enabled = displayNameInput.isNotBlank() || userIdInput.isNotBlank(),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Text(cStrings.addMemberTitle)
      }

      members.forEach { member ->
        GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 12.dp) {
          Row(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Text(member.displayName, fontWeight = FontWeight.Bold)
              Text(
                text =
                  when (member.role) {
                    MemberRole.OWNER -> cStrings.roleOwner
                    MemberRole.ADMIN -> cStrings.roleAdmin
                    MemberRole.MODERATOR -> cStrings.roleModerator
                    MemberRole.MEMBER -> cStrings.roleMember
                  },
                color = NeonBlueEnd,
                style = MaterialTheme.typography.labelSmall,
              )
            }
            if (member.role != MemberRole.OWNER) {
              TextButton(onClick = { onRemoveMember(member.userId) }) {
                Text(cStrings.removeMember, color = BadgeRed)
              }
            }
          }
        }
      }
      Spacer(modifier = Modifier.height(16.dp))
    }
  }
}
