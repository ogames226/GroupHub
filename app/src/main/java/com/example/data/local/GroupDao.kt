package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface GroupDao {
  @Query("SELECT * FROM favorite_groups ORDER BY savedAtMillis DESC")
  fun observeFavorites(): Flow<List<FavoriteGroupEntity>>

  @Query("SELECT id FROM favorite_groups")
  fun observeFavoriteIds(): Flow<List<String>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertFavorite(favorite: FavoriteGroupEntity)

  @Query("DELETE FROM favorite_groups WHERE id = :groupId")
  suspend fun removeFavorite(groupId: String)

  @Query("UPDATE favorite_groups SET folderName = :folderName WHERE id = :groupId")
  suspend fun updateFavoriteFolder(groupId: String, folderName: String)

  @Query("UPDATE favorite_groups SET folderName = 'DEFAULT' WHERE folderName = :folderName")
  suspend fun resetFolderToDefault(folderName: String)

  @Query("SELECT * FROM recently_viewed ORDER BY viewedAtMillis DESC LIMIT 12")
  fun observeRecentlyViewed(): Flow<List<RecentlyViewedEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertRecentlyViewed(item: RecentlyViewedEntity)

  @Query("DELETE FROM recently_viewed")
  suspend fun clearRecentlyViewed()
}
