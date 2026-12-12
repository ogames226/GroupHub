package com.example.ui.screens

import android.content.Intent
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.CreateNewFolder
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DriveFileMove
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.i18n.AppLanguage
import com.example.i18n.AppStrings
import com.example.model.CategoryItem
import com.example.model.GroupItem
import com.example.model.formatPostCount
import com.example.ui.components.GlassCard
import com.example.ui.components.GroupAvatarArt
import com.example.ui.components.GroupRowCard
import com.example.ui.theme.BadgeRed
import com.example.ui.theme.CrownGold
import com.example.ui.theme.LocalGroupHubColors
import com.example.ui.theme.NeonBlueEnd
import com.example.ui.theme.NeonBlueStart
import com.example.ui.theme.PurpleAccentStart

@Composable
fun FavoritesScreen(
  favorites: List<GroupItem>,
  remindLaterGroups: List<GroupItem>,
  recentlyViewed: List<GroupItem>,
  categories: List<CategoryItem>,
  customFolders: Set<String>,
  language: AppLanguage,
  strings: AppStrings,
  onAddFolder: (String) -> Unit,
  onAssignFolder: (groupId: String, folderName: String) -> Unit,
  onExportLists: () -> String,
  onGroupClick: (GroupItem) -> Unit,
  onToggleFavorite: (GroupItem) -> Unit,
  onRemoveRemindLater: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  val colors = LocalGroupHubColors.current
  val context = LocalContext.current
  val categoryMap = remember(categories) { categories.associateBy { it.id } }

  var selectedTopTab by remember { mutableIntStateOf(0) } // 0 = Favorites, 1 = Remind Later
  var selectedFolder by remember { mutableStateOf("ALL") }
  var showNewFolderDialog by remember { mutableStateOf(false) }
  var newFolderName by remember { mutableStateOf("") }
  var moveTargetGroup by remember { mutableStateOf<GroupItem?>(null) }

  val allFolderKeys =
    remember(customFolders, favorites) {
      val builtIn = listOf("DEFAULT", "Study", "Work", "Entertainment")
      val fromFavs = favorites.map { it.folderName }.filter { it.isNotBlank() }
      (builtIn + customFolders + fromFavs).distinct()
    }

  fun folderLabel(key: String): String =
    when (key) {
      "ALL" -> strings.folderAll
      "DEFAULT" -> strings.folderGeneral
      "Study" -> strings.folderStudy
      "Work" -> strings.folderWork
      "Entertainment" -> strings.folderEntertainment
      else -> key
    }

  val displayedFavorites =
    remember(favorites, selectedFolder) {
      if (selectedFolder == "ALL") favorites else favorites.filter { it.folderName == selectedFolder }
    }

  Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    Column(
      modifier =
        Modifier
          .fillMaxSize()
          .widthIn(max = 600.dp)
          .statusBarsPadding()
          .padding(horizontal = 16.dp),
    ) {
      Spacer(modifier = Modifier.height(10.dp))

      Row(
        modifier = Modifier.fillMaxWidth().height(48.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        IconButton(
          onClick = { showNewFolderDialog = true },
          modifier = Modifier.size(48.dp).testTag("favorites_new_folder_button"),
        ) {
          Icon(Icons.Rounded.CreateNewFolder, strings.newFolderButton, tint = NeonBlueEnd, modifier = Modifier.size(24.dp))
        }
        Text(
          text = strings.myListsTitle,
          color = colors.textPrimary,
          style = MaterialTheme.typography.titleLarge,
          fontWeight = FontWeight.Bold,
        )
        IconButton(
          onClick = {
            val payload = onExportLists()
            val intent =
              Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_SUBJECT, strings.myListsTitle)
                putExtra(Intent.EXTRA_TEXT, payload)
              }
            runCatching {
              context.startActivity(Intent.createChooser(intent, strings.exportListsButton))
            }
          },
          modifier = Modifier.size(48.dp).testTag("favorites_export_button"),
        ) {
          Icon(Icons.Rounded.Share, strings.exportListsButton, tint = CrownGold, modifier = Modifier.size(24.dp))
        }
      }

      Spacer(modifier = Modifier.height(8.dp))

      // Segmented switch: Favorites vs Remind Me Later
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        FolderChip(
          label = "${strings.favoritesTitle} (${favorites.size})",
          selected = selectedTopTab == 0,
          onClick = { selectedTopTab = 0 },
          modifier = Modifier.weight(1f),
        )
        FolderChip(
          label = "${strings.remindLaterTabTitle} (${remindLaterGroups.size})",
          selected = selectedTopTab == 1,
          onClick = { selectedTopTab = 1 },
          modifier = Modifier.weight(1f),
        )
      }

      Spacer(modifier = Modifier.height(10.dp))

      if (selectedTopTab == 0) {
        // Folder Filter Chips
        LazyRow(
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          modifier = Modifier.fillMaxWidth(),
        ) {
          item {
            FolderChip(
              label = strings.folderAll,
              selected = selectedFolder == "ALL",
              onClick = { selectedFolder = "ALL" },
            )
          }
          items(allFolderKeys) { key ->
            FolderChip(
              label = folderLabel(key),
              selected = selectedFolder == key,
              onClick = { selectedFolder = key },
            )
          }
        }

        Spacer(modifier = Modifier.height(12.dp))

        LazyColumn(
          modifier = Modifier.weight(1f).fillMaxWidth().testTag("favorites_list"),
          contentPadding = PaddingValues(bottom = 24.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          if (recentlyViewed.isNotEmpty()) {
            item {
              Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(bottom = 4.dp)) {
                Icon(Icons.Rounded.History, null, tint = NeonBlueEnd, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                  text = strings.recentlyViewedTitle,
                  color = colors.textPrimary,
                  style = MaterialTheme.typography.titleSmall,
                  fontWeight = FontWeight.Bold,
                )
              }
              LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(recentlyViewed.take(10), key = { "fav_recent_${it.id}" }) { recent ->
                  val iconKey = recent.customIconKey.ifBlank { categoryMap[recent.categoryId]?.iconKey ?: recent.categoryId }
                  GlassCard(
                    cornerRadius = 14.dp,
                    modifier = Modifier.width(165.dp).clickable { onGroupClick(recent) },
                  ) {
                    Row(
                      modifier = Modifier.fillMaxWidth().padding(8.dp),
                      verticalAlignment = Alignment.CenterVertically,
                    ) {
                      GroupAvatarArt(iconKey = iconKey, imageUrl = recent.effectiveCoverUrl, size = 36.dp)
                      Spacer(modifier = Modifier.width(8.dp))
                      Text(
                        text = recent.name,
                        color = colors.textPrimary,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                      )
                    }
                  }
                }
              }
              Spacer(modifier = Modifier.height(6.dp))
            }
          }

          if (displayedFavorites.isEmpty()) {
            item {
              Box(modifier = Modifier.fillMaxWidth().padding(top = 24.dp), contentAlignment = Alignment.TopCenter) {
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                  Column(
                    modifier = Modifier.fillMaxWidth().padding(28.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                  ) {
                    Icon(Icons.Rounded.Star, null, tint = CrownGold, modifier = Modifier.size(48.dp))
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                      text = strings.favoritesEmptyTitle,
                      color = colors.textPrimary,
                      style = MaterialTheme.typography.titleMedium,
                      fontWeight = FontWeight.Bold,
                      textAlign = TextAlign.Center,
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                      text = strings.favoritesEmptySubtitle,
                      color = colors.textSecondary,
                      style = MaterialTheme.typography.bodyMedium,
                      textAlign = TextAlign.Center,
                    )
                  }
                }
              }
            }
          } else {
            items(items = displayedFavorites, key = { it.id }) { group ->
              Column {
                GroupRowCard(
                  group = group,
                  categoryIconKey = categoryMap[group.categoryId]?.iconKey ?: group.categoryId,
                  formattedMemberCount = formatPostCount(group.memberCount, group.type, language, strings),
                  strings = strings,
                  onClick = { onGroupClick(group) },
                  onToggleFavorite = { onToggleFavorite(group) },
                )
                Row(
                  modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 2.dp),
                  horizontalArrangement = Arrangement.End,
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier =
                      Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(colors.chipInactiveBg)
                        .clickable { moveTargetGroup = group }
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                  ) {
                    Icon(Icons.Rounded.DriveFileMove, null, tint = NeonBlueEnd, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                      text = "${strings.moveToFolderTitle}: ${folderLabel(group.folderName)}",
                      color = colors.textSecondary,
                      style = MaterialTheme.typography.labelSmall,
                    )
                  }
                }
              }
            }
          }
        }
      } else {
        // Remind Me Later list
        if (remindLaterGroups.isEmpty()) {
          Box(modifier = Modifier.fillMaxWidth().padding(top = 24.dp), contentAlignment = Alignment.TopCenter) {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
              Column(
                modifier = Modifier.fillMaxWidth().padding(28.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
              ) {
                Icon(Icons.Rounded.Bookmark, null, tint = NeonBlueEnd, modifier = Modifier.size(48.dp))
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                  text = strings.remindLaterEmptyTitle,
                  color = colors.textPrimary,
                  style = MaterialTheme.typography.titleMedium,
                  fontWeight = FontWeight.Bold,
                  textAlign = TextAlign.Center,
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                  text = strings.remindLaterEmptyHint,
                  color = colors.textSecondary,
                  style = MaterialTheme.typography.bodyMedium,
                  textAlign = TextAlign.Center,
                )
              }
            }
          }
        } else {
          LazyColumn(
            modifier = Modifier.weight(1f).fillMaxWidth().testTag("remind_later_list"),
            contentPadding = PaddingValues(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            items(items = remindLaterGroups, key = { "remind_${it.id}" }) { group ->
              Column {
                GroupRowCard(
                  group = group,
                  categoryIconKey = categoryMap[group.categoryId]?.iconKey ?: group.categoryId,
                  formattedMemberCount = formatPostCount(group.memberCount, group.type, language, strings),
                  strings = strings,
                  onClick = { onGroupClick(group) },
                  onToggleFavorite = { onToggleFavorite(group) },
                )
                Row(
                  modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 2.dp),
                  horizontalArrangement = Arrangement.End,
                ) {
                  Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier =
                      Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(BadgeRed.copy(alpha = 0.14f))
                        .clickable { onRemoveRemindLater(group.id) }
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                  ) {
                    Icon(Icons.Rounded.DeleteOutline, null, tint = BadgeRed, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                      text = strings.adminDeleteLabel,
                      color = BadgeRed,
                      style = MaterialTheme.typography.labelSmall,
                      fontWeight = FontWeight.Bold,
                    )
                  }
                }
              }
            }
          }
        }
      }
    }
  }

  // Create New Folder Dialog
  if (showNewFolderDialog) {
    AlertDialog(
      onDismissRequest = { showNewFolderDialog = false },
      containerColor = colors.surfaceElevated,
      titleContentColor = colors.textPrimary,
      textContentColor = colors.textPrimary,
      title = { Text(strings.newFolderTitle, fontWeight = FontWeight.Bold) },
      text = {
        Box(
          modifier =
            Modifier
              .fillMaxWidth()
              .height(48.dp)
              .clip(RoundedCornerShape(12.dp))
              .background(colors.inputBg)
              .border(1.dp, colors.cardBorder, RoundedCornerShape(12.dp))
              .padding(horizontal = 12.dp),
          contentAlignment = Alignment.CenterStart,
        ) {
          if (newFolderName.isEmpty()) {
            Text(strings.newFolderPlaceholder, color = colors.textMuted, style = MaterialTheme.typography.bodyMedium)
          }
          BasicTextField(
            value = newFolderName,
            onValueChange = { newFolderName = it },
            singleLine = true,
            textStyle = MaterialTheme.typography.bodyLarge.copy(color = colors.textPrimary),
            cursorBrush = SolidColor(NeonBlueEnd),
            modifier = Modifier.fillMaxWidth(),
          )
        }
      },
      confirmButton = {
        Button(
          onClick = {
            if (newFolderName.isNotBlank()) {
              val clean = newFolderName.trim()
              onAddFolder(clean)
              selectedFolder = clean
              newFolderName = ""
              showNewFolderDialog = false
            }
          },
          colors = ButtonDefaults.buttonColors(containerColor = NeonBlueStart),
        ) {
          Text(strings.adminSaveButton, color = Color.White, fontWeight = FontWeight.Bold)
        }
      },
      dismissButton = {
        TextButton(onClick = { showNewFolderDialog = false }) { Text(strings.closeLabel) }
      },
    )
  }

  // Move Group to Folder Dialog
  if (moveTargetGroup != null) {
    val target = moveTargetGroup!!
    AlertDialog(
      onDismissRequest = { moveTargetGroup = null },
      containerColor = colors.surfaceElevated,
      titleContentColor = colors.textPrimary,
      textContentColor = colors.textPrimary,
      title = { Text("${strings.moveToFolderTitle} · ${target.name}", fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis) },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
          allFolderKeys.forEach { key ->
            val selected = target.folderName == key
            Row(
              modifier =
                Modifier
                  .fillMaxWidth()
                  .clip(RoundedCornerShape(12.dp))
                  .background(if (selected) NeonBlueStart.copy(alpha = 0.2f) else colors.inputBg)
                  .clickable {
                    onAssignFolder(target.id, key)
                    moveTargetGroup = null
                  }
                  .padding(horizontal = 12.dp, vertical = 10.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Icon(Icons.Rounded.Folder, null, tint = if (selected) NeonBlueEnd else colors.textSecondary, modifier = Modifier.size(18.dp))
              Spacer(modifier = Modifier.width(8.dp))
              Text(folderLabel(key), color = colors.textPrimary, fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium)
            }
          }
        }
      },
      confirmButton = {
        TextButton(onClick = { moveTargetGroup = null }) { Text(strings.closeLabel) }
      },
    )
  }
}

@Composable
private fun FolderChip(
  label: String,
  selected: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val colors = LocalGroupHubColors.current
  val shape = RoundedCornerShape(14.dp)
  Box(
    modifier =
      modifier
        .clip(shape)
        .background(
          if (selected) Brush.horizontalGradient(listOf(NeonBlueStart, PurpleAccentStart))
          else Brush.horizontalGradient(listOf(colors.chipInactiveBg, colors.chipInactiveBg))
        )
        .border(1.dp, if (selected) Color.Transparent else colors.cardBorder, shape)
        .clickable(onClick = onClick)
        .padding(horizontal = 14.dp, vertical = 9.dp),
    contentAlignment = Alignment.Center,
  ) {
    Text(
      text = label,
      color = if (selected) Color.White else colors.textPrimary,
      style = MaterialTheme.typography.labelMedium,
      fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
    )
  }
}
