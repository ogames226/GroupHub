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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.CloudUpload
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Radar
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Smartphone
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material.icons.rounded.VpnKey
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.i18n.AppLanguage
import com.example.i18n.AppStrings
import com.example.i18n.CommunityStrings
import com.example.model.ActivityLogItem
import com.example.model.CategoryItem
import com.example.model.ChannelPost
import com.example.model.CommunitySpace
import com.example.model.GroupChatMessage
import com.example.model.HubFilterSection
import com.example.model.SpaceKind
import com.example.model.SpaceVisibility
import com.example.model.SyncState
import com.example.model.SyncStatusState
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
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CommunityHubsScreen(
  spaces: List<CommunitySpace>,
  savedPosts: List<ChannelPost>,
  recentActivity: List<ActivityLogItem>,
  matchedPosts: List<ChannelPost>,
  matchedMessages: List<GroupChatMessage>,
  categories: List<CategoryItem>,
  searchQuery: String,
  isOfflineEffective: Boolean,
  manualOfflineMode: Boolean,
  syncStatus: SyncStatusState,
  language: AppLanguage,
  strings: AppStrings,
  cStrings: CommunityStrings,
  onBack: () -> Unit,
  onSearchQueryChange: (String) -> Unit,
  onToggleManualOffline: (Boolean) -> Unit,
  onSyncNow: () -> Unit,
  onOpenNearby: () -> Unit,
  onOpenSpace: (CommunitySpace) -> Unit,
  onCreateSpace: suspend (
    name: String,
    description: String,
    kind: SpaceKind,
    visibility: SpaceVisibility,
    categoryId: String,
    isLocalOnly: Boolean,
    avatarUri: Uri?,
    coverUri: Uri?,
  ) -> Result<CommunitySpace>,
  onJoinByInviteCode: suspend (String) -> Result<CommunitySpace>,
  onToggleSaveOfflinePost: (String) -> Unit,
  onShowMessage: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  val colors = LocalGroupHubColors.current
  val scope = rememberCoroutineScope()

  var activeSection by remember { mutableStateOf(HubFilterSection.DISCOVER_CHANNELS) }
  var showCreateSheet by remember { mutableStateOf(false) }
  var showJoinCodeDialog by remember { mutableStateOf(false) }
  var inviteCodeInput by remember { mutableStateOf("") }
  var isJoiningByCode by remember { mutableStateOf(false) }

  val filteredSpaces =
    remember(spaces, activeSection, searchQuery) {
      val q = searchQuery.trim().lowercase()
      val queryMatched =
        if (q.isEmpty()) spaces
        else spaces.filter {
          it.name.lowercase().contains(q) || it.description.lowercase().contains(q)
        }
      when (activeSection) {
        HubFilterSection.DISCOVER_CHANNELS ->
          queryMatched.filter { it.kind == SpaceKind.CHANNEL && !it.isLocalOnly && it.visibility == SpaceVisibility.PUBLIC }
        HubFilterSection.DISCOVER_GROUPS ->
          queryMatched.filter { it.kind == SpaceKind.GROUP && !it.isLocalOnly && it.visibility == SpaceVisibility.PUBLIC }
        HubFilterSection.LOCAL_CHANNELS ->
          queryMatched.filter { it.kind == SpaceKind.CHANNEL && it.isLocalOnly }
        HubFilterSection.LOCAL_GROUPS ->
          queryMatched.filter { it.kind == SpaceKind.GROUP && it.isLocalOnly }
        HubFilterSection.SUBSCRIBED_CHANNELS ->
          queryMatched.filter { it.kind == SpaceKind.CHANNEL && it.isSubscribedOrJoined }
        HubFilterSection.JOINED_GROUPS ->
          queryMatched.filter { it.kind == SpaceKind.GROUP && it.isSubscribedOrJoined }
        HubFilterSection.SAVED_OFFLINE,
        HubFilterSection.RECENT_ACTIVITY -> emptyList()
      }
    }

  Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    Column(
      modifier =
        Modifier
          .fillMaxSize()
          .widthIn(max = 640.dp)
          .statusBarsPadding()
          .padding(horizontal = 16.dp),
    ) {
      Spacer(modifier = Modifier.height(8.dp))

      // Top Header
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        IconButton(onClick = onBack, modifier = Modifier.testTag("hubs_back_button")) {
          Icon(Icons.AutoMirrored.Rounded.ArrowBack, strings.backContentDesc, tint = colors.textPrimary)
        }
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = cStrings.hubsTitle,
            color = colors.textPrimary,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
          )
          Text(
            text = cStrings.hubsSubtitle,
            color = colors.textSecondary,
            style = MaterialTheme.typography.labelSmall,
          )
        }
        IconButton(onClick = onOpenNearby, modifier = Modifier.testTag("hubs_nearby_button")) {
          Icon(Icons.Rounded.Radar, cStrings.nearbyTitle, tint = NeonBlueEnd)
        }
        IconButton(onClick = { showJoinCodeDialog = true }, modifier = Modifier.testTag("hubs_join_code_button")) {
          Icon(Icons.Rounded.VpnKey, cStrings.joinByCodeButton, tint = PurpleAccentEnd)
        }
        IconButton(onClick = { showCreateSheet = true }, modifier = Modifier.testTag("hubs_create_button")) {
          Icon(Icons.Rounded.Add, cStrings.createSpaceButton, tint = WhatsAppGreen)
        }
      }

      Spacer(modifier = Modifier.height(8.dp))

      // Online / Offline & Sync Status Control Card
      GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 16.dp) {
        Column(modifier = Modifier.fillMaxWidth().padding(12.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
              Box(
                modifier =
                  Modifier
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(if (isOfflineEffective) CrownGold else WhatsAppGreen),
              )
              Spacer(modifier = Modifier.width(8.dp))
              Column {
                Text(
                  text = if (isOfflineEffective) cStrings.offlineModeLabel else cStrings.onlineModeLabel,
                  color = colors.textPrimary,
                  style = MaterialTheme.typography.labelLarge,
                  fontWeight = FontWeight.Bold,
                )
                val lastSyncStr =
                  if (syncStatus.lastSyncMillis > 0L) {
                    SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(syncStatus.lastSyncMillis))
                  } else {
                    cStrings.neverSyncedLabel
                  }
                Text(
                  text =
                    buildString {
                      append("${cStrings.lastSyncLabel} $lastSyncStr")
                      if (syncStatus.pendingCount > 0) {
                        append(" · ${syncStatus.pendingCount} ${cStrings.pendingSyncLabel}")
                      }
                    },
                  color = colors.textSecondary,
                  style = MaterialTheme.typography.labelSmall,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
              }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
              OutlinedButton(
                onClick = onSyncNow,
                enabled = !syncStatus.isSyncing,
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                modifier = Modifier.testTag("hubs_sync_now_button"),
              ) {
                Icon(Icons.Rounded.Sync, null, tint = NeonBlueEnd, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                  text = if (syncStatus.isSyncing) cStrings.syncingLabel else cStrings.syncNowButton,
                  style = MaterialTheme.typography.labelSmall,
                )
              }
              Spacer(modifier = Modifier.width(6.dp))
              Switch(
                checked = manualOfflineMode,
                onCheckedChange = onToggleManualOffline,
                modifier = Modifier.testTag("hubs_manual_offline_switch"),
              )
            }
          }

          if (syncStatus.isSyncing) {
            Spacer(modifier = Modifier.height(6.dp))
            LinearProgressIndicator(
              progress = { syncStatus.progress.coerceIn(0.05f, 1f) },
              color = NeonBlueEnd,
              trackColor = colors.chipInactiveBg,
              modifier = Modifier.fillMaxWidth().height(4.dp).clip(RoundedCornerShape(50)),
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(8.dp))

      // Global Local/Synced Search Bar
      OutlinedTextField(
        value = searchQuery,
        onValueChange = onSearchQueryChange,
        singleLine = true,
        placeholder = { Text(cStrings.searchSavedPlaceholder, maxLines = 1, overflow = TextOverflow.Ellipsis) },
        leadingIcon = { Icon(Icons.Rounded.Search, null, tint = NeonBlueEnd) },
        trailingIcon = {
          if (searchQuery.isNotEmpty()) {
            IconButton(onClick = { onSearchQueryChange("") }) {
              Icon(Icons.Rounded.Close, cStrings.clearOfflineSearch)
            }
          }
        },
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth().testTag("hubs_search_input"),
      )

      Spacer(modifier = Modifier.height(8.dp))

      // Section Tabs Row
      val sections =
        remember(cStrings) {
          listOf(
            HubFilterSection.DISCOVER_CHANNELS to cStrings.sectionDiscoverChannels,
            HubFilterSection.DISCOVER_GROUPS to cStrings.sectionDiscoverGroups,
            HubFilterSection.LOCAL_CHANNELS to cStrings.sectionLocalChannels,
            HubFilterSection.LOCAL_GROUPS to cStrings.sectionLocalGroups,
            HubFilterSection.SUBSCRIBED_CHANNELS to cStrings.sectionSubscribedChannels,
            HubFilterSection.JOINED_GROUPS to cStrings.sectionJoinedGroups,
            HubFilterSection.SAVED_OFFLINE to cStrings.sectionSavedOffline,
            HubFilterSection.RECENT_ACTIVITY to cStrings.sectionRecentActivity,
          )
        }
      LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        items(sections, key = { it.first.name }) { (section, label) ->
          val selected = activeSection == section
          FilterChip(
            selected = selected,
            onClick = { activeSection = section },
            label = { Text(label, style = MaterialTheme.typography.labelMedium) },
            modifier = Modifier.testTag("hubs_tab_${section.name}"),
          )
        }
      }

      Spacer(modifier = Modifier.height(8.dp))

      LazyColumn(
        modifier = Modifier.weight(1f).fillMaxWidth(),
        contentPadding = PaddingValues(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        if (searchQuery.isNotBlank() && (matchedPosts.isNotEmpty() || matchedMessages.isNotEmpty())) {
          item {
            Text(
              text = "${matchedPosts.size} ${cStrings.sectionSavedOffline} · ${matchedMessages.size} ${cStrings.spaceKindGroup}",
              color = NeonBlueEnd,
              style = MaterialTheme.typography.labelMedium,
              fontWeight = FontWeight.Bold,
            )
          }
          items(matchedPosts.take(6), key = { "search_post_${it.id}" }) { post ->
            GlassCard(
              modifier =
                Modifier.fillMaxWidth().clickable {
                  spaces.firstOrNull { it.id == post.spaceId }?.let(onOpenSpace)
                },
              cornerRadius = 14.dp,
            ) {
              Column(modifier = Modifier.padding(12.dp)) {
                Text(post.title.ifBlank { post.authorName }, color = colors.textPrimary, fontWeight = FontWeight.Bold)
                Text(post.content, color = colors.textSecondary, maxLines = 2, overflow = TextOverflow.Ellipsis)
              }
            }
          }
        }

        when (activeSection) {
          HubFilterSection.SAVED_OFFLINE -> {
            if (savedPosts.isEmpty()) {
              item { EmptyHubStateCard(cStrings.noSavedPostsYet, cStrings.offlineReadyNoErrorHint) }
            } else {
              items(savedPosts, key = { "saved_${it.id}" }) { post ->
                GlassCard(
                  modifier =
                    Modifier.fillMaxWidth().clickable {
                      spaces.firstOrNull { it.id == post.spaceId }?.let(onOpenSpace)
                    },
                  cornerRadius = 16.dp,
                ) {
                  Row(
                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                  ) {
                    Icon(Icons.Rounded.Bookmark, null, tint = CrownGold)
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                      Text(
                        text = post.title.ifBlank { post.authorName },
                        color = colors.textPrimary,
                        fontWeight = FontWeight.Bold,
                      )
                      Text(
                        text = post.content,
                        color = colors.textSecondary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                      )
                    }
                    TextButton(onClick = { onToggleSaveOfflinePost(post.id) }) {
                      Text(cStrings.deleteAction, color = BadgeRed)
                    }
                  }
                }
              }
            }
          }

          HubFilterSection.RECENT_ACTIVITY -> {
            if (recentActivity.isEmpty()) {
              item { EmptyHubStateCard(cStrings.noActivityYet, cStrings.hubsSubtitle) }
            } else {
              items(recentActivity, key = { "act_${it.id}" }) { act ->
                val timeStr = remember(act.timestampMillis) {
                  SimpleDateFormat("MM-dd HH:mm", Locale.getDefault()).format(Date(act.timestampMillis))
                }
                GlassCard(
                  modifier =
                    Modifier.fillMaxWidth().clickable {
                      spaces.firstOrNull { it.id == act.spaceId }?.let(onOpenSpace)
                    },
                  cornerRadius = 14.dp,
                ) {
                  Row(
                    modifier = Modifier.fillMaxWidth().padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                  ) {
                    Icon(Icons.Rounded.History, null, tint = NeonBlueEnd)
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                      Text(act.title, color = colors.textPrimary, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                      Text(act.subtitle, color = colors.textSecondary, style = MaterialTheme.typography.bodySmall, maxLines = 2, overflow = TextOverflow.Ellipsis)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(timeStr, color = colors.textMuted, style = MaterialTheme.typography.labelSmall)
                  }
                }
              }
            }
          }

          else -> {
            if (filteredSpaces.isEmpty()) {
              item {
                val hint = if (isOfflineEffective) cStrings.offlineReadyNoErrorHint else cStrings.hubsSubtitle
                EmptyHubStateCard(cStrings.noSpacesInSection, hint)
              }
            } else {
              items(filteredSpaces, key = { it.id }) { space ->
                SpaceRowCard(
                  space = space,
                  cStrings = cStrings,
                  onClick = { onOpenSpace(space) },
                )
              }
            }
          }
        }
      }
    }
  }

  if (showCreateSheet) {
    CreateSpaceBottomSheet(
      categories = categories,
      language = language,
      strings = strings,
      cStrings = cStrings,
      onDismiss = { showCreateSheet = false },
      onCreate = { name, desc, kind, vis, catId, localOnly, avatarUri, coverUri ->
        scope.launch {
          val res = onCreateSpace(name, desc, kind, vis, catId, localOnly, avatarUri, coverUri)
          res.onSuccess { created ->
            showCreateSheet = false
            onOpenSpace(created)
          }.onFailure { err ->
            onShowMessage(err.localizedMessage ?: strings.errorTitle)
          }
        }
      },
    )
  }

  if (showJoinCodeDialog) {
    AlertDialog(
      onDismissRequest = { showJoinCodeDialog = false },
      title = { Text(cStrings.joinByCodeTitle) },
      text = {
        OutlinedTextField(
          value = inviteCodeInput,
          onValueChange = { inviteCodeInput = it.uppercase() },
          singleLine = true,
          label = { Text(cStrings.inviteCodeLabel) },
          modifier = Modifier.fillMaxWidth(),
        )
      },
      confirmButton = {
        Button(
          enabled = inviteCodeInput.isNotBlank() && !isJoiningByCode,
          onClick = {
            isJoiningByCode = true
            scope.launch {
              val res = onJoinByInviteCode(inviteCodeInput.trim())
              isJoiningByCode = false
              res.onSuccess { joined ->
                showJoinCodeDialog = false
                inviteCodeInput = ""
                onShowMessage(cStrings.joinedSuccessToast)
                onOpenSpace(joined)
              }.onFailure {
                onShowMessage(cStrings.invalidInviteCodeToast)
              }
            }
          },
        ) {
          Text(cStrings.joinButton)
        }
      },
      dismissButton = {
        TextButton(onClick = { showJoinCodeDialog = false }) { Text(strings.cancelLabel) }
      },
    )
  }
}

@Composable
private fun SpaceRowCard(
  space: CommunitySpace,
  cStrings: CommunityStrings,
  onClick: () -> Unit,
) {
  val colors = LocalGroupHubColors.current
  GlassCard(
    modifier =
      Modifier
        .fillMaxWidth()
        .clickable(onClick = onClick)
        .testTag("space_card_${space.id}"),
    cornerRadius = 18.dp,
  ) {
    Column(modifier = Modifier.fillMaxWidth()) {
      if (!space.coverPath.isNullOrBlank()) {
        AsyncImage(
          model = File(space.coverPath),
          contentDescription = space.name,
          contentScale = ContentScale.Crop,
          modifier = Modifier.fillMaxWidth().height(92.dp),
        )
      }
      Row(
        modifier = Modifier.fillMaxWidth().padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Box(
          modifier =
            Modifier
              .size(48.dp)
              .clip(RoundedCornerShape(14.dp))
              .background(
                Brush.linearGradient(
                  if (space.kind == SpaceKind.CHANNEL) listOf(PurpleAccentStart, NeonBlueEnd)
                  else listOf(NeonBlueStart, WhatsAppGreen),
                )
              ),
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
            Icon(
              imageVector = if (space.kind == SpaceKind.CHANNEL) Icons.Rounded.Campaign else Icons.Rounded.Forum,
              contentDescription = null,
              tint = Color.White,
            )
          }
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
          Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
              text = space.name,
              color = colors.textPrimary,
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
              modifier = Modifier.weight(1f, fill = false),
            )
            Icon(
              imageVector = if (space.visibility == SpaceVisibility.PRIVATE) Icons.Rounded.Lock else Icons.Rounded.Public,
              contentDescription = null,
              tint = if (space.visibility == SpaceVisibility.PRIVATE) CrownGold else NeonBlueEnd,
              modifier = Modifier.size(15.dp),
            )
            if (space.isMuted) {
              Icon(Icons.Rounded.NotificationsOff, null, tint = colors.textMuted, modifier = Modifier.size(15.dp))
            }
          }

          if (space.description.isNotBlank()) {
            Text(
              text = space.description,
              color = colors.textSecondary,
              style = MaterialTheme.typography.bodySmall,
              maxLines = 2,
              overflow = TextOverflow.Ellipsis,
            )
          }

          Spacer(modifier = Modifier.height(6.dp))

          Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
            StatusPill(
              text = if (space.kind == SpaceKind.CHANNEL) cStrings.spaceKindChannel else cStrings.spaceKindGroup,
              color = if (space.kind == SpaceKind.CHANNEL) PurpleAccentEnd else NeonBlueEnd,
            )
            val syncText =
              when {
                space.isLocalOnly -> cStrings.localOnlyLabel
                space.syncState == SyncState.SYNCED -> cStrings.syncedLabel
                space.syncState == SyncState.CONFLICT -> cStrings.conflictLabel
                else -> cStrings.pendingSyncLabel
              }
            val syncColor =
              when {
                space.isLocalOnly -> CrownGold
                space.syncState == SyncState.SYNCED -> WhatsAppGreen
                space.syncState == SyncState.CONFLICT -> BadgeRed
                else -> NeonBlueEnd
              }
            val syncIcon =
              when {
                space.isLocalOnly -> Icons.Rounded.Smartphone
                space.syncState == SyncState.SYNCED -> Icons.Rounded.CloudDone
                space.syncState == SyncState.CONFLICT -> Icons.Rounded.CloudOff
                else -> Icons.Rounded.CloudUpload
              }
            Row(
              verticalAlignment = Alignment.CenterVertically,
              modifier =
                Modifier
                  .clip(RoundedCornerShape(8.dp))
                  .background(syncColor.copy(alpha = 0.14f))
                  .padding(horizontal = 6.dp, vertical = 2.dp),
            ) {
              Icon(syncIcon, null, tint = syncColor, modifier = Modifier.size(12.dp))
              Spacer(modifier = Modifier.width(3.dp))
              Text(syncText, color = syncColor, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.SemiBold)
            }
          }
        }
      }
    }
  }
}

@Composable
private fun StatusPill(text: String, color: Color) {
  Box(
    modifier =
      Modifier
        .clip(RoundedCornerShape(8.dp))
        .background(color.copy(alpha = 0.14f))
        .border(1.dp, color.copy(alpha = 0.35f), RoundedCornerShape(8.dp))
        .padding(horizontal = 7.dp, vertical = 2.dp),
  ) {
    Text(text, color = color, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
  }
}

@Composable
private fun EmptyHubStateCard(title: String, hint: String) {
  val colors = LocalGroupHubColors.current
  GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 18.dp) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(22.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Icon(Icons.Rounded.CloudOff, null, tint = NeonBlueEnd, modifier = Modifier.size(36.dp))
      Spacer(modifier = Modifier.height(8.dp))
      Text(title, color = colors.textPrimary, fontWeight = FontWeight.Bold)
      Spacer(modifier = Modifier.height(4.dp))
      Text(hint, color = colors.textSecondary, style = MaterialTheme.typography.bodySmall)
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CreateSpaceBottomSheet(
  categories: List<CategoryItem>,
  language: AppLanguage,
  strings: AppStrings,
  cStrings: CommunityStrings,
  onDismiss: () -> Unit,
  onCreate: (
    name: String,
    description: String,
    kind: SpaceKind,
    visibility: SpaceVisibility,
    categoryId: String,
    isLocalOnly: Boolean,
    avatarUri: Uri?,
    coverUri: Uri?,
  ) -> Unit,
) {
  var kind by remember { mutableStateOf(SpaceKind.CHANNEL) }
  var visibility by remember { mutableStateOf(SpaceVisibility.PUBLIC) }
  var isLocalOnly by remember { mutableStateOf(false) }
  var name by remember { mutableStateOf("") }
  var description by remember { mutableStateOf("") }
  var categoryId by remember { mutableStateOf(categories.firstOrNull()?.id ?: "general") }
  var avatarUri by remember { mutableStateOf<Uri?>(null) }
  var coverUri by remember { mutableStateOf<Uri?>(null) }

  val avatarPicker =
    rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
      if (uri != null) avatarUri = uri
    }
  val coverPicker =
    rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
      if (uri != null) coverUri = uri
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
        text = if (kind == SpaceKind.CHANNEL) cStrings.createChannelTitle else cStrings.createGroupTitle,
        style = MaterialTheme.typography.titleLarge,
        fontWeight = FontWeight.Bold,
      )

      Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        FilterChip(
          selected = kind == SpaceKind.CHANNEL,
          onClick = { kind = SpaceKind.CHANNEL },
          label = { Text(cStrings.spaceKindChannel) },
        )
        FilterChip(
          selected = kind == SpaceKind.GROUP,
          onClick = { kind = SpaceKind.GROUP },
          label = { Text(cStrings.spaceKindGroup) },
        )
      }

      Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        FilterChip(
          selected = visibility == SpaceVisibility.PUBLIC,
          onClick = { visibility = SpaceVisibility.PUBLIC },
          label = { Text(cStrings.visibilityPublic) },
        )
        FilterChip(
          selected = visibility == SpaceVisibility.PRIVATE,
          onClick = { visibility = SpaceVisibility.PRIVATE },
          label = { Text(cStrings.visibilityPrivate) },
        )
      }

      Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        FilterChip(
          selected = isLocalOnly,
          onClick = { isLocalOnly = true },
          label = { Text(cStrings.storageModeLocal) },
        )
        FilterChip(
          selected = !isLocalOnly,
          onClick = { isLocalOnly = false },
          label = { Text(cStrings.storageModeHybrid) },
        )
      }

      OutlinedTextField(
        value = name,
        onValueChange = { name = it.take(80) },
        singleLine = true,
        label = { Text(cStrings.spaceNameLabel) },
        modifier = Modifier.fillMaxWidth().testTag("create_space_name_input"),
      )

      OutlinedTextField(
        value = description,
        onValueChange = { description = it.take(400) },
        minLines = 2,
        maxLines = 4,
        label = { Text(cStrings.spaceDescriptionLabel) },
        modifier = Modifier.fillMaxWidth(),
      )

      if (categories.isNotEmpty()) {
        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          items(categories, key = { it.id }) { cat ->
            FilterChip(
              selected = categoryId == cat.id,
              onClick = { categoryId = cat.id },
              label = { Text(cat.localizedName(language)) },
            )
          }
        }
      }

      Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedButton(
          onClick = { avatarPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
          modifier = Modifier.weight(1f),
        ) {
          Icon(Icons.Rounded.Image, null, modifier = Modifier.size(16.dp))
          Spacer(modifier = Modifier.width(6.dp))
          Text(if (avatarUri == null) cStrings.pickAvatarLabel else "✓ ${cStrings.pickAvatarLabel}")
        }
        OutlinedButton(
          onClick = { coverPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
          modifier = Modifier.weight(1f),
        ) {
          Icon(Icons.Rounded.Image, null, modifier = Modifier.size(16.dp))
          Spacer(modifier = Modifier.width(6.dp))
          Text(if (coverUri == null) cStrings.pickCoverLabel else "✓ ${cStrings.pickCoverLabel}")
        }
      }

      NeonGradientButton(
        text = cStrings.createAction,
        enabled = name.trim().length >= 2,
        onClick = {
          onCreate(name, description, kind, visibility, categoryId, isLocalOnly, avatarUri, coverUri)
        },
        modifier = Modifier.fillMaxWidth().testTag("create_space_submit"),
      )

      Spacer(modifier = Modifier.height(16.dp))
    }
  }
}
