package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.model.GroupItem
import com.example.model.GroupPlatform
import com.example.model.GroupStatus

@Entity(tableName = "favorite_groups")
data class FavoriteGroupEntity(
  @PrimaryKey val id: String,
  val name: String,
  val shortDescription: String,
  val fullDescription: String,
  val memberCount: Int,
  val joinCount: Int,
  val platformId: String,
  val categoryId: String,
  val inviteUrl: String,
  val imageUrl: String?,
  val isVerified: Boolean,
  val isFeatured: Boolean,
  val createdAtLabel: String,
  val groupLanguage: String,
  val country: String,
  val tagsCsv: String,
  val savedAtMillis: Long,
  val folderName: String = "DEFAULT",
) {
  fun toDomain(): GroupItem =
    GroupItem(
      id = id,
      name = name,
      shortDescription = shortDescription,
      fullDescription = fullDescription,
      memberCount = memberCount,
      joinCount = joinCount,
      platform = GroupPlatform.fromId(platformId),
      categoryId = categoryId,
      inviteUrl = inviteUrl,
      imageUrl = imageUrl,
      coverData = imageUrl?.takeIf { it.startsWith("data:image/", ignoreCase = true) },
      coverUrl = imageUrl?.takeIf { it.startsWith("https://", ignoreCase = true) },
      status = GroupStatus.APPROVED,
      isVisible = true,
      isVerified = isVerified,
      isFeatured = isFeatured,
      isFavorite = true,
      createdAtLabel = createdAtLabel,
      groupLanguage = groupLanguage,
      country = country,
      tags = tagsCsv.split("|").map { it.trim() }.filter { it.isNotEmpty() },
      folderName = folderName.ifBlank { "DEFAULT" },
    )

  companion object {
    fun fromDomain(item: GroupItem, folderName: String = item.folderName): FavoriteGroupEntity =
      FavoriteGroupEntity(
        id = item.id,
        name = item.name,
        shortDescription = item.shortDescription,
        fullDescription = item.fullDescription,
        memberCount = item.memberCount,
        joinCount = item.joinCount,
        platformId = item.platform.id,
        categoryId = item.categoryId,
        inviteUrl = item.inviteUrl,
        imageUrl = item.effectiveCoverUrl,
        isVerified = item.isVerified,
        isFeatured = item.isFeatured,
        createdAtLabel = item.createdAtLabel,
        groupLanguage = item.groupLanguage,
        country = item.country,
        tagsCsv = item.tags.joinToString("|"),
        savedAtMillis = System.currentTimeMillis(),
        folderName = folderName.ifBlank { "DEFAULT" },
      )
  }
}

@Entity(tableName = "recently_viewed")
data class RecentlyViewedEntity(
  @PrimaryKey val id: String,
  val name: String,
  val shortDescription: String,
  val fullDescription: String,
  val memberCount: Int,
  val joinCount: Int,
  val platformId: String,
  val categoryId: String,
  val inviteUrl: String,
  val imageUrl: String?,
  val isVerified: Boolean,
  val isFeatured: Boolean,
  val createdAtLabel: String,
  val groupLanguage: String,
  val country: String,
  val tagsCsv: String,
  val viewedAtMillis: Long,
) {
  fun toDomain(isFav: Boolean): GroupItem =
    GroupItem(
      id = id,
      name = name,
      shortDescription = shortDescription,
      fullDescription = fullDescription,
      memberCount = memberCount,
      joinCount = joinCount,
      platform = GroupPlatform.fromId(platformId),
      categoryId = categoryId,
      inviteUrl = inviteUrl,
      imageUrl = imageUrl,
      coverData = imageUrl?.takeIf { it.startsWith("data:image/", ignoreCase = true) },
      coverUrl = imageUrl?.takeIf { it.startsWith("https://", ignoreCase = true) },
      status = GroupStatus.APPROVED,
      isVisible = true,
      isVerified = isVerified,
      isFeatured = isFeatured,
      isFavorite = isFav,
      createdAtLabel = createdAtLabel,
      groupLanguage = groupLanguage,
      country = country,
      tags = tagsCsv.split("|").map { it.trim() }.filter { it.isNotEmpty() },
    )

  companion object {
    fun fromDomain(item: GroupItem): RecentlyViewedEntity =
      RecentlyViewedEntity(
        id = item.id,
        name = item.name,
        shortDescription = item.shortDescription,
        fullDescription = item.fullDescription,
        memberCount = item.memberCount,
        joinCount = item.joinCount,
        platformId = item.platform.id,
        categoryId = item.categoryId,
        inviteUrl = item.inviteUrl,
        imageUrl = item.effectiveCoverUrl,
        isVerified = item.isVerified,
        isFeatured = item.isFeatured,
        createdAtLabel = item.createdAtLabel,
        groupLanguage = item.groupLanguage,
        country = item.country,
        tagsCsv = item.tags.joinToString("|"),
        viewedAtMillis = System.currentTimeMillis(),
      )
  }
}
