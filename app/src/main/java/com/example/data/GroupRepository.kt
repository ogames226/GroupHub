package com.example.data

import com.example.data.local.GroupDao
import com.example.data.local.GroupEntity
import com.example.data.local.SeedData
import com.example.model.AlertNotification
import com.example.model.GroupCategory
import com.example.model.GroupItem
import com.example.model.GroupPlatform
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class GroupRepository(private val dao: GroupDao) {

  val allGroups: Flow<List<GroupItem>> =
    dao.observeAllGroups().map { list -> list.map { it.toDomain() } }

  val alerts: Flow<List<AlertNotification>> =
    dao.observeAlerts().map { list -> list.map { it.toDomain() } }

  fun observeGroup(groupId: String): Flow<GroupItem?> =
    dao.observeGroupById(groupId).map { it?.toDomain() }

  suspend fun ensureSeeded() {
    if (dao.countGroups() == 0) {
      dao.insertAll(SeedData.initialGroups)
    }
    if (dao.countAlerts() == 0) {
      dao.insertAlerts(SeedData.initialAlerts)
    }
  }

  suspend fun toggleFavorite(groupId: String, currentlyFavorite: Boolean) {
    dao.updateFavorite(groupId, !currentlyFavorite)
  }

  suspend fun markAllAlertsRead() {
    dao.markAllAlertsRead()
  }

  suspend fun markAlertRead(alertId: String) {
    dao.markAlertRead(alertId)
  }

  suspend fun publishGroup(
    name: String,
    description: String,
    platform: GroupPlatform,
    category: GroupCategory,
    inviteUrl: String,
    customImageUri: String?,
    groupLanguage: String,
  ): GroupItem {
    val today = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
    val cleanDesc =
      description.trim().ifEmpty {
        when (platform) {
          GroupPlatform.WHATSAPP -> "مجموعة واتساب جديدة في قسم ${category.id}"
          GroupPlatform.TELEGRAM -> "قناة أو مجموعة تلغرام جديدة"
        }
      }
    val avatarKey =
      when (category) {
        GroupCategory.GAMES -> "gaming_pad"
        GroupCategory.APPS -> "apps_bot"
        GroupCategory.MOVIES -> "movies_clap"
        GroupCategory.ANIME -> "anime_hero"
        GroupCategory.TECH -> "tech_chip"
        GroupCategory.GENERAL -> "general_chat"
        GroupCategory.ENTERTAINMENT -> "fun_smile"
        GroupCategory.SPORTS -> "sports_ball"
      }
    val item =
      GroupItem(
        id = "grp_${UUID.randomUUID().toString().take(8)}",
        name = name.trim(),
        shortDescription = cleanDesc,
        fullDescription = cleanDesc,
        memberCount = 1,
        platform = platform,
        category = category,
        inviteUrl = inviteUrl.trim(),
        isVerified = false,
        isNew = true,
        isFavorite = false,
        createdAt = today,
        groupLanguage = groupLanguage,
        tags = listOf(category.id, platform.id),
        avatarKey = avatarKey,
        customImageUri = customImageUri,
      )
    dao.insertGroup(GroupEntity.fromDomain(item, sortOrder = 0))
    return item
  }
}
