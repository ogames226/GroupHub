package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.model.AlertNotification
import com.example.model.GroupCategory
import com.example.model.GroupItem
import com.example.model.GroupPlatform

@Entity(tableName = "groups")
data class GroupEntity(
  @PrimaryKey val id: String,
  val name: String,
  val shortDescription: String,
  val fullDescription: String,
  val memberCount: Int,
  val platformId: String,
  val categoryId: String,
  val inviteUrl: String,
  val isVerified: Boolean,
  val isNew: Boolean,
  val isFavorite: Boolean,
  val createdAt: String,
  val groupLanguage: String,
  val tagsCsv: String,
  val avatarKey: String,
  val customImageUri: String?,
  val sortOrder: Int,
) {
  fun toDomain(): GroupItem =
    GroupItem(
      id = id,
      name = name,
      shortDescription = shortDescription,
      fullDescription = fullDescription,
      memberCount = memberCount,
      platform = GroupPlatform.fromId(platformId),
      category = GroupCategory.fromId(categoryId),
      inviteUrl = inviteUrl,
      isVerified = isVerified,
      isNew = isNew,
      isFavorite = isFavorite,
      createdAt = createdAt,
      groupLanguage = groupLanguage,
      tags = tagsCsv.split("|").map { it.trim() }.filter { it.isNotEmpty() },
      avatarKey = avatarKey,
      customImageUri = customImageUri,
    )

  companion object {
    fun fromDomain(item: GroupItem, sortOrder: Int): GroupEntity =
      GroupEntity(
        id = item.id,
        name = item.name,
        shortDescription = item.shortDescription,
        fullDescription = item.fullDescription,
        memberCount = item.memberCount,
        platformId = item.platform.id,
        categoryId = item.category.id,
        inviteUrl = item.inviteUrl,
        isVerified = item.isVerified,
        isNew = item.isNew,
        isFavorite = item.isFavorite,
        createdAt = item.createdAt,
        groupLanguage = item.groupLanguage,
        tagsCsv = item.tags.joinToString("|"),
        avatarKey = item.avatarKey,
        customImageUri = item.customImageUri,
        sortOrder = sortOrder,
      )
  }
}

@Entity(tableName = "alerts")
data class AlertEntity(
  @PrimaryKey val id: String,
  val groupId: String,
  val title: String,
  val body: String,
  val timeLabel: String,
  val isUnread: Boolean,
  val sortOrder: Int,
) {
  fun toDomain(): AlertNotification =
    AlertNotification(
      id = id,
      groupId = groupId,
      title = title,
      body = body,
      timeLabel = timeLabel,
      isUnread = isUnread,
    )
}
