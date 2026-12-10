package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface GroupDao {
  @Query("SELECT * FROM groups ORDER BY sortOrder ASC")
  fun observeAllGroups(): Flow<List<GroupEntity>>

  @Query("SELECT * FROM groups WHERE id = :groupId LIMIT 1")
  fun observeGroupById(groupId: String): Flow<GroupEntity?>

  @Query("SELECT COUNT(*) FROM groups")
  suspend fun countGroups(): Int

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertAll(groups: List<GroupEntity>)

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertGroup(group: GroupEntity)

  @Query("UPDATE groups SET isFavorite = :isFavorite WHERE id = :groupId")
  suspend fun updateFavorite(groupId: String, isFavorite: Boolean)

  @Query("SELECT * FROM alerts ORDER BY sortOrder ASC")
  fun observeAlerts(): Flow<List<AlertEntity>>

  @Query("SELECT COUNT(*) FROM alerts")
  suspend fun countAlerts(): Int

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertAlerts(alerts: List<AlertEntity>)

  @Query("UPDATE alerts SET isUnread = 0")
  suspend fun markAllAlertsRead()

  @Query("UPDATE alerts SET isUnread = 0 WHERE id = :alertId")
  suspend fun markAlertRead(alertId: String)
}
