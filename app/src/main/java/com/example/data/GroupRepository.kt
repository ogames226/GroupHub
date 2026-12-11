package com.example.data

import com.example.data.local.FavoriteGroupEntity
import com.example.data.local.GroupDao
import com.example.data.local.RecentlyViewedEntity
import com.example.model.GroupItem
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map

class GroupRepository(private val dao: GroupDao) {

  val favoriteGroups: Flow<List<GroupItem>> =
    dao.observeFavorites().map { list -> list.map { it.toDomain() } }

  val favoriteIds: Flow<Set<String>> =
    dao.observeFavoriteIds().map { it.toSet() }

  val recentlyViewed: Flow<List<GroupItem>> =
    combine(dao.observeRecentlyViewed(), favoriteIds) { items, favIds ->
      items.map { it.toDomain(isFav = it.id in favIds) }
    }

  suspend fun toggleFavorite(group: GroupItem) {
    if (group.isFavorite) {
      dao.removeFavorite(group.id)
    } else {
      dao.upsertFavorite(FavoriteGroupEntity.fromDomain(group))
    }
  }

  suspend fun recordRecentlyViewed(group: GroupItem) {
    dao.upsertRecentlyViewed(RecentlyViewedEntity.fromDomain(group))
  }

  suspend fun clearRecentlyViewed() {
    dao.clearRecentlyViewed()
  }
}
