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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.i18n.AppLanguage
import com.example.i18n.AppStrings
import com.example.model.CategoryItem
import com.example.model.GroupItem
import com.example.model.GroupPlatform
import com.example.model.GroupStatus
import com.example.model.formatPostCount
import com.example.ui.components.GlassCard
import com.example.ui.components.GroupAvatarArt
import com.example.ui.components.GroupCoverImage
import com.example.ui.components.NeonGradientButton
import com.example.ui.components.PostTypeBadgePill
import com.example.ui.components.TelegramBadgeIcon
import com.example.ui.components.WhatsAppBadgeIcon
import com.example.ui.theme.BadgeRed
import com.example.ui.theme.CrownGold
import com.example.ui.theme.LocalGroupHubColors
import com.example.ui.theme.NeonBlueEnd
import com.example.ui.theme.NeonBlueStart
import com.example.ui.theme.WhatsAppGreen
import kotlinx.coroutines.launch

@Composable
fun MyGroupsScreen(
  myGroups: List<GroupItem>,
  categories: List<CategoryItem>,
  language: AppLanguage,
  strings: AppStrings,
  onBack: () -> Unit,
  onPublishNew: () -> Unit,
  onOpenGroup: (GroupItem) -> Unit,
  onEditGroup: (GroupItem) -> Unit,
  onDeleteGroup: suspend (String) -> Result<Unit>,
  onShowMessage: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  val colors = LocalGroupHubColors.current
  val scope = rememberCoroutineScope()
  val categoryMap = remember(categories) { categories.associateBy { it.id } }
  val pendingCount = remember(myGroups) { myGroups.count { it.status == GroupStatus.PENDING } }

  var deleteTarget by remember { mutableStateOf<GroupItem?>(null) }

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

      Row(
        modifier = Modifier.fillMaxWidth().height(48.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        IconButton(
          onClick = onBack,
          modifier = Modifier.size(48.dp).testTag("my_groups_back_button"),
        ) {
          Icon(Icons.AutoMirrored.Rounded.ArrowBack, strings.backContentDesc, tint = colors.textPrimary)
        }
        Text(
          text = strings.myPostsTitle,
          color = colors.textPrimary,
          style = MaterialTheme.typography.titleLarge,
          fontWeight = FontWeight.Bold,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Box(
          modifier =
            Modifier
              .clip(RoundedCornerShape(50))
              .background(if (pendingCount >= 5) BadgeRed.copy(alpha = 0.2f) else NeonBlueStart.copy(alpha = 0.16f))
              .border(1.dp, if (pendingCount >= 5) BadgeRed else NeonBlueEnd, RoundedCornerShape(50))
              .padding(horizontal = 10.dp, vertical = 4.dp),
        ) {
          Text(
            text = "$pendingCount/5",
            color = if (pendingCount >= 5) BadgeRed else NeonBlueEnd,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
          )
        }
      }

      Spacer(modifier = Modifier.height(10.dp))

      if (myGroups.isEmpty()) {
        GlassCard(modifier = Modifier.fillMaxWidth()) {
          Column(
            modifier = Modifier.fillMaxWidth().padding(28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
          ) {
            Icon(Icons.Rounded.FolderOpen, null, tint = NeonBlueEnd, modifier = Modifier.size(48.dp))
            Spacer(modifier = Modifier.height(12.dp))
            Text(
              text = strings.myGroupsEmptyTitle,
              color = colors.textPrimary,
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold,
              textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
              text = strings.myGroupsEmptyHint,
              color = colors.textSecondary,
              style = MaterialTheme.typography.bodyMedium,
              textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(18.dp))
            NeonGradientButton(
              text = strings.publishActionLabel,
              onClick = onPublishNew,
              leadingContent = { Icon(Icons.Rounded.Add, null, tint = Color.White) },
            )
          }
        }
      } else {
        LazyColumn(
          modifier = Modifier.weight(1f).fillMaxWidth().testTag("my_groups_list"),
          verticalArrangement = Arrangement.spacedBy(12.dp),
          contentPadding = PaddingValues(bottom = 24.dp),
        ) {
          items(items = myGroups, key = { it.id }) { group ->
            val iconKey = group.customIconKey.ifBlank { categoryMap[group.categoryId]?.iconKey ?: group.categoryId }
            val coverSource = group.effectiveCoverUrl
            val statusColor =
              when (group.status) {
                GroupStatus.PENDING -> CrownGold
                GroupStatus.APPROVED -> WhatsAppGreen
                GroupStatus.REJECTED -> BadgeRed
              }
            val statusLabel =
              when (group.status) {
                GroupStatus.PENDING -> strings.statusPendingLabel
                GroupStatus.APPROVED -> strings.statusApprovedLabel
                GroupStatus.REJECTED -> strings.statusRejectedLabel
              }
            val statusIcon =
              when (group.status) {
                GroupStatus.PENDING -> Icons.Rounded.Schedule
                GroupStatus.APPROVED -> Icons.Rounded.CheckCircle
                GroupStatus.REJECTED -> Icons.Rounded.ErrorOutline
              }

            GlassCard(
              modifier =
                Modifier
                  .fillMaxWidth()
                  .let { mod ->
                    if (group.status == GroupStatus.APPROVED) mod.clickable { onOpenGroup(group) } else mod
                  }
                  .testTag("my_group_card_${group.id}"),
            ) {
              Column(modifier = Modifier.fillMaxWidth()) {
                if (!coverSource.isNullOrBlank()) {
                  GroupCoverImage(
                    coverSource = coverSource,
                    iconKey = iconKey,
                    contentDescription = group.name,
                    modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)),
                  )
                }

                Column(modifier = Modifier.fillMaxWidth().padding(14.dp)) {
                  Row(verticalAlignment = Alignment.CenterVertically) {
                    GroupAvatarArt(iconKey = iconKey, imageUrl = coverSource, size = 50.dp)
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                      Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                          text = group.name,
                          color = colors.textPrimary,
                          style = MaterialTheme.typography.titleMedium,
                          fontWeight = FontWeight.Bold,
                          maxLines = 1,
                          overflow = TextOverflow.Ellipsis,
                          modifier = Modifier.weight(1f, fill = false),
                        )
                        PostTypeBadgePill(type = group.type, strings = strings)
                      }
                      Spacer(modifier = Modifier.height(2.dp))
                      Text(
                        text = "${categoryMap[group.categoryId]?.localizedName(language) ?: group.categoryId} · ${formatPostCount(group.memberCount, group.type, language, strings)} · ${group.createdAtLabel}",
                        color = colors.textSecondary,
                        style = MaterialTheme.typography.labelSmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                      )
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    if (group.platform == GroupPlatform.WHATSAPP) WhatsAppBadgeIcon(size = 24.dp) else TelegramBadgeIcon(size = 24.dp)
                  }

                  Spacer(modifier = Modifier.height(10.dp))

                  Row(
                    modifier =
                      Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(statusColor.copy(alpha = 0.14f))
                        .border(1.dp, statusColor.copy(alpha = 0.45f), RoundedCornerShape(10.dp))
                        .padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                  ) {
                    Icon(statusIcon, null, tint = statusColor, modifier = Modifier.size(15.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(statusLabel, color = statusColor, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                  }

                  if (group.status == GroupStatus.REJECTED && !group.rejectionReason.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Box(
                      modifier =
                        Modifier
                          .fillMaxWidth()
                          .clip(RoundedCornerShape(12.dp))
                          .background(BadgeRed.copy(alpha = 0.10f))
                          .border(1.dp, BadgeRed.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
                          .padding(10.dp),
                    ) {
                      Text(
                        text = "${strings.rejectionReasonLabel}: ${group.rejectionReason}",
                        color = BadgeRed,
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Medium,
                      )
                    }
                  }

                  if (!group.ownerNote.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                      modifier =
                        Modifier
                          .fillMaxWidth()
                          .clip(RoundedCornerShape(12.dp))
                          .background(CrownGold.copy(alpha = 0.12f))
                          .border(1.dp, CrownGold.copy(alpha = 0.45f), RoundedCornerShape(12.dp))
                          .padding(10.dp),
                      verticalAlignment = Alignment.CenterVertically,
                    ) {
                      Icon(Icons.Rounded.Info, null, tint = CrownGold, modifier = Modifier.size(16.dp))
                      Spacer(modifier = Modifier.width(6.dp))
                      Text(
                        text = "${strings.ownerNoteLabel}: ${group.ownerNote}",
                        color = colors.textPrimary,
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Medium,
                      )
                    }
                  }

                  Spacer(modifier = Modifier.height(12.dp))
                  Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                  ) {
                    Button(
                      onClick = { onEditGroup(group) },
                      colors = ButtonDefaults.buttonColors(containerColor = NeonBlueStart),
                      modifier = Modifier.weight(1f).height(44.dp).testTag("edit_my_group_${group.id}"),
                    ) {
                      Icon(Icons.Outlined.Edit, null, tint = Color.White, modifier = Modifier.size(16.dp))
                      Spacer(modifier = Modifier.width(6.dp))
                      Text(
                        text = if (group.status == GroupStatus.REJECTED) strings.resubmitGroupButton else strings.editPostTitle,
                        color = Color.White,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                      )
                    }
                    OutlinedButton(
                      onClick = { deleteTarget = group },
                      modifier = Modifier.height(44.dp).testTag("delete_my_group_${group.id}"),
                    ) {
                      Icon(Icons.Outlined.DeleteOutline, strings.adminDeleteLabel, tint = BadgeRed, modifier = Modifier.size(18.dp))
                    }
                  }
                }
              }
            }
          }
        }
      }
    }
  }

  if (deleteTarget != null) {
    val target = deleteTarget!!
    AlertDialog(
      onDismissRequest = { deleteTarget = null },
      containerColor = colors.surfaceElevated,
      titleContentColor = colors.textPrimary,
      textContentColor = colors.textPrimary,
      title = { Text(strings.deleteGroupConfirmTitle, fontWeight = FontWeight.Bold) },
      text = { Text("${target.name}\n${strings.deleteGroupConfirmBody}", color = colors.textSecondary) },
      confirmButton = {
        Button(
          onClick = {
            deleteTarget = null
            scope.launch {
              onDeleteGroup(target.id)
                .onFailure { onShowMessage(it.localizedMessage ?: strings.errorTitle) }
            }
          },
          colors = ButtonDefaults.buttonColors(containerColor = BadgeRed),
        ) {
          Text(strings.adminDeleteLabel, color = Color.White, fontWeight = FontWeight.Bold)
        }
      },
      dismissButton = {
        TextButton(onClick = { deleteTarget = null }) { Text(strings.cancelLabel) }
      },
    )
  }
}
