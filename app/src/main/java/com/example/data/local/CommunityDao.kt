package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface CommunityDao {
  // --- Spaces (Channels & Groups) ---
  @Query(
    """
    SELECT * FROM local_spaces
    WHERE deleted = 0
    ORDER BY isPinned DESC, updatedAtMillis DESC
    """
  )
  fun observeAllSpaces(): Flow<List<CommunitySpaceEntity>>

  @Query("SELECT * FROM local_spaces WHERE id = :spaceId AND deleted = 0 LIMIT 1")
  fun observeSpaceById(spaceId: String): Flow<CommunitySpaceEntity?>

  @Query("SELECT * FROM local_spaces WHERE id = :spaceId LIMIT 1")
  suspend fun getSpaceByIdOnce(spaceId: String): CommunitySpaceEntity?

  @Query("SELECT * FROM local_spaces WHERE deleted = 0")
  suspend fun getAllActiveSpacesOnce(): List<CommunitySpaceEntity>

  @Query("SELECT * FROM local_spaces WHERE syncState IN ('pending_upload', 'pending_update', 'conflict')")
  suspend fun getPendingSyncSpaces(): List<CommunitySpaceEntity>

  @Query(
    """
    SELECT * FROM local_spaces
    WHERE deleted = 0
      AND (name LIKE '%' || :query || '%' OR description LIKE '%' || :query || '%')
    ORDER BY isPinned DESC, updatedAtMillis DESC
    """
  )
  fun searchSpaces(query: String): Flow<List<CommunitySpaceEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertSpace(space: CommunitySpaceEntity)

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertSpaces(spaces: List<CommunitySpaceEntity>)

  // --- Channel Posts (Paginated + Search + Saved Offline) ---
  @Query(
    """
    SELECT * FROM space_posts
    WHERE spaceId = :spaceId AND deleted = 0
    ORDER BY isPinned DESC, createdAtMillis DESC
    LIMIT :limit
    """
  )
  fun observePostsForSpace(spaceId: String, limit: Int): Flow<List<ChannelPostEntity>>

  @Query(
    """
    SELECT * FROM space_posts
    WHERE spaceId = :spaceId AND deleted = 0
      AND (title LIKE '%' || :query || '%' OR content LIKE '%' || :query || '%')
    ORDER BY isPinned DESC, createdAtMillis DESC
    LIMIT :limit
    """
  )
  fun searchPostsForSpace(spaceId: String, query: String, limit: Int): Flow<List<ChannelPostEntity>>

  @Query(
    """
    SELECT * FROM space_posts
    WHERE deleted = 0 AND isSavedOffline = 1
    ORDER BY updatedAtMillis DESC
    """
  )
  fun observeSavedOfflinePosts(): Flow<List<ChannelPostEntity>>

  @Query(
    """
    SELECT * FROM space_posts
    WHERE deleted = 0
      AND (title LIKE '%' || :query || '%' OR content LIKE '%' || :query || '%')
    ORDER BY updatedAtMillis DESC
    LIMIT 60
    """
  )
  fun searchAllPosts(query: String): Flow<List<ChannelPostEntity>>

  @Query("SELECT * FROM space_posts WHERE id = :postId LIMIT 1")
  suspend fun getPostByIdOnce(postId: String): ChannelPostEntity?

  @Query("SELECT * FROM space_posts WHERE syncState IN ('pending_upload', 'pending_update', 'conflict')")
  suspend fun getPendingSyncPosts(): List<ChannelPostEntity>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertPost(post: ChannelPostEntity)

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertPosts(posts: List<ChannelPostEntity>)

  // --- Group Chat Messages (Paginated + Search + Pinned) ---
  @Query(
    """
    SELECT * FROM space_messages
    WHERE spaceId = :spaceId AND deleted = 0
    ORDER BY createdAtMillis DESC
    LIMIT :limit
    """
  )
  fun observeMessagesForSpace(spaceId: String, limit: Int): Flow<List<GroupChatMessageEntity>>

  @Query(
    """
    SELECT * FROM space_messages
    WHERE spaceId = :spaceId AND deleted = 0
      AND (text LIKE '%' || :query || '%' OR senderName LIKE '%' || :query || '%')
    ORDER BY createdAtMillis DESC
    LIMIT :limit
    """
  )
  fun searchMessagesForSpace(spaceId: String, query: String, limit: Int): Flow<List<GroupChatMessageEntity>>

  @Query(
    """
    SELECT * FROM space_messages
    WHERE deleted = 0
      AND (text LIKE '%' || :query || '%' OR senderName LIKE '%' || :query || '%')
    ORDER BY createdAtMillis DESC
    LIMIT 60
    """
  )
  fun searchAllMessages(query: String): Flow<List<GroupChatMessageEntity>>

  @Query("SELECT * FROM space_messages WHERE id = :messageId LIMIT 1")
  suspend fun getMessageByIdOnce(messageId: String): GroupChatMessageEntity?

  @Query("SELECT * FROM space_messages WHERE syncState IN ('pending_upload', 'pending_update', 'conflict')")
  suspend fun getPendingSyncMessages(): List<GroupChatMessageEntity>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertMessage(message: GroupChatMessageEntity)

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertMessages(messages: List<GroupChatMessageEntity>)

  // --- Space Members & Roles ---
  @Query("SELECT * FROM space_members WHERE spaceId = :spaceId AND deleted = 0 ORDER BY joinedAtMillis ASC")
  fun observeMembersForSpace(spaceId: String): Flow<List<SpaceMemberEntity>>

  @Query("SELECT * FROM space_members WHERE spaceId = :spaceId AND userId = :userId AND deleted = 0 LIMIT 1")
  suspend fun getMemberOnce(spaceId: String, userId: String): SpaceMemberEntity?

  @Query("SELECT * FROM space_members WHERE syncState IN ('pending_upload', 'pending_update', 'conflict')")
  suspend fun getPendingSyncMembers(): List<SpaceMemberEntity>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertMember(member: SpaceMemberEntity)

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertMembers(members: List<SpaceMemberEntity>)

  // --- Local Attachments ---
  @Query("SELECT * FROM local_attachments WHERE spaceId = :spaceId ORDER BY createdAtMillis DESC")
  fun observeAttachmentsForSpace(spaceId: String): Flow<List<LocalAttachmentEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertAttachment(attachment: LocalAttachmentEntity)

  @Query("DELETE FROM local_attachments WHERE ownerRecordId = :ownerRecordId")
  suspend fun deleteAttachmentsForRecord(ownerRecordId: String)

  // --- Activity Logs ---
  @Query("SELECT * FROM activity_logs ORDER BY timestampMillis DESC LIMIT 60")
  fun observeRecentActivity(): Flow<List<ActivityLogEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertActivityLog(log: ActivityLogEntity)

  @Query("DELETE FROM activity_logs WHERE timestampMillis < :cutoffMillis")
  suspend fun pruneOldActivityLogs(cutoffMillis: Long)

  // --- Sync Counters ---
  @Query(
    """
    SELECT
      (SELECT COUNT(*) FROM local_spaces WHERE syncState IN ('pending_upload', 'pending_update')) +
      (SELECT COUNT(*) FROM space_posts WHERE syncState IN ('pending_upload', 'pending_update')) +
      (SELECT COUNT(*) FROM space_messages WHERE syncState IN ('pending_upload', 'pending_update')) +
      (SELECT COUNT(*) FROM space_members WHERE syncState IN ('pending_upload', 'pending_update'))
    """
  )
  fun observePendingSyncCount(): Flow<Int>

  @Query(
    """
    SELECT
      (SELECT COUNT(*) FROM local_spaces WHERE syncState = 'conflict') +
      (SELECT COUNT(*) FROM space_posts WHERE syncState = 'conflict') +
      (SELECT COUNT(*) FROM space_messages WHERE syncState = 'conflict')
    """
  )
  fun observeConflictCount(): Flow<Int>
}
