package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
  entities = [
    FavoriteGroupEntity::class,
    RecentlyViewedEntity::class,
    CommunitySpaceEntity::class,
    ChannelPostEntity::class,
    GroupChatMessageEntity::class,
    SpaceMemberEntity::class,
    LocalAttachmentEntity::class,
    ActivityLogEntity::class,
  ],
  version = 4,
  exportSchema = false,
)
abstract class AppDatabase : RoomDatabase() {
  abstract fun groupDao(): GroupDao

  abstract fun communityDao(): CommunityDao

  companion object {
    @Volatile private var instance: AppDatabase? = null

    val MIGRATION_1_2 =
      object : Migration(1, 2) {
        override fun migrate(db: SupportSQLiteDatabase) {
          // Wipe all legacy demo groups and demo alerts from v1 installs
          db.execSQL("DROP TABLE IF EXISTS groups")
          db.execSQL("DROP TABLE IF EXISTS alerts")
          db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS favorite_groups (
              id TEXT NOT NULL PRIMARY KEY,
              name TEXT NOT NULL,
              shortDescription TEXT NOT NULL,
              fullDescription TEXT NOT NULL,
              memberCount INTEGER NOT NULL,
              joinCount INTEGER NOT NULL,
              platformId TEXT NOT NULL,
              categoryId TEXT NOT NULL,
              inviteUrl TEXT NOT NULL,
              imageUrl TEXT,
              isVerified INTEGER NOT NULL,
              isFeatured INTEGER NOT NULL,
              createdAtLabel TEXT NOT NULL,
              groupLanguage TEXT NOT NULL,
              country TEXT NOT NULL,
              tagsCsv TEXT NOT NULL,
              savedAtMillis INTEGER NOT NULL
            )
            """.trimIndent()
          )
          db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS recently_viewed (
              id TEXT NOT NULL PRIMARY KEY,
              name TEXT NOT NULL,
              shortDescription TEXT NOT NULL,
              fullDescription TEXT NOT NULL,
              memberCount INTEGER NOT NULL,
              joinCount INTEGER NOT NULL,
              platformId TEXT NOT NULL,
              categoryId TEXT NOT NULL,
              inviteUrl TEXT NOT NULL,
              imageUrl TEXT,
              isVerified INTEGER NOT NULL,
              isFeatured INTEGER NOT NULL,
              createdAtLabel TEXT NOT NULL,
              groupLanguage TEXT NOT NULL,
              country TEXT NOT NULL,
              tagsCsv TEXT NOT NULL,
              viewedAtMillis INTEGER NOT NULL
            )
            """.trimIndent()
          )
        }
      }

    val MIGRATION_2_3 =
      object : Migration(2, 3) {
        override fun migrate(db: SupportSQLiteDatabase) {
          db.execSQL(
            "ALTER TABLE favorite_groups ADD COLUMN folderName TEXT NOT NULL DEFAULT 'DEFAULT'"
          )
        }
      }

    val MIGRATION_3_4 =
      object : Migration(3, 4) {
        override fun migrate(db: SupportSQLiteDatabase) {
          db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS local_spaces (
              id TEXT NOT NULL PRIMARY KEY,
              name TEXT NOT NULL,
              description TEXT NOT NULL,
              kindId TEXT NOT NULL,
              visibilityId TEXT NOT NULL,
              categoryId TEXT NOT NULL,
              avatarPath TEXT,
              coverPath TEXT,
              isLocalOnly INTEGER NOT NULL,
              isSubscribedOrJoined INTEGER NOT NULL,
              isFavorite INTEGER NOT NULL,
              isMuted INTEGER NOT NULL,
              isPinned INTEGER NOT NULL,
              inviteCodeEnc TEXT NOT NULL,
              memberCount INTEGER NOT NULL,
              ownerId TEXT NOT NULL,
              ownerName TEXT NOT NULL,
              currentUserRoleId TEXT NOT NULL,
              version INTEGER NOT NULL,
              createdAtMillis INTEGER NOT NULL,
              updatedAtMillis INTEGER NOT NULL,
              deleted INTEGER NOT NULL,
              syncState TEXT NOT NULL,
              secretNoteEnc TEXT NOT NULL
            )
            """.trimIndent()
          )
          db.execSQL("CREATE INDEX IF NOT EXISTS index_local_spaces_kindId ON local_spaces(kindId)")
          db.execSQL("CREATE INDEX IF NOT EXISTS index_local_spaces_isLocalOnly ON local_spaces(isLocalOnly)")
          db.execSQL("CREATE INDEX IF NOT EXISTS index_local_spaces_syncState ON local_spaces(syncState)")
          db.execSQL("CREATE INDEX IF NOT EXISTS index_local_spaces_updatedAtMillis ON local_spaces(updatedAtMillis)")

          db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS space_posts (
              id TEXT NOT NULL PRIMARY KEY,
              spaceId TEXT NOT NULL,
              authorId TEXT NOT NULL,
              authorName TEXT NOT NULL,
              title TEXT NOT NULL,
              content TEXT NOT NULL,
              mediaTypeId TEXT NOT NULL,
              linkUrl TEXT NOT NULL,
              attachmentId TEXT,
              attachmentName TEXT,
              attachmentMime TEXT,
              attachmentSizeBytes INTEGER NOT NULL,
              attachmentLocalPath TEXT,
              attachmentRemoteUrl TEXT,
              isPinned INTEGER NOT NULL,
              isSavedOffline INTEGER NOT NULL,
              version INTEGER NOT NULL,
              createdAtMillis INTEGER NOT NULL,
              updatedAtMillis INTEGER NOT NULL,
              deleted INTEGER NOT NULL,
              syncState TEXT NOT NULL
            )
            """.trimIndent()
          )
          db.execSQL("CREATE INDEX IF NOT EXISTS index_space_posts_spaceId ON space_posts(spaceId)")
          db.execSQL("CREATE INDEX IF NOT EXISTS index_space_posts_isSavedOffline ON space_posts(isSavedOffline)")
          db.execSQL("CREATE INDEX IF NOT EXISTS index_space_posts_syncState ON space_posts(syncState)")
          db.execSQL("CREATE INDEX IF NOT EXISTS index_space_posts_createdAtMillis ON space_posts(createdAtMillis)")

          db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS space_messages (
              id TEXT NOT NULL PRIMARY KEY,
              spaceId TEXT NOT NULL,
              senderId TEXT NOT NULL,
              senderName TEXT NOT NULL,
              text TEXT NOT NULL,
              messageTypeId TEXT NOT NULL,
              attachmentId TEXT,
              attachmentName TEXT,
              attachmentMime TEXT,
              attachmentSizeBytes INTEGER NOT NULL,
              attachmentLocalPath TEXT,
              attachmentRemoteUrl TEXT,
              replyToMessageId TEXT,
              replyPreviewText TEXT,
              isPinned INTEGER NOT NULL,
              isEdited INTEGER NOT NULL,
              viaNearby INTEGER NOT NULL,
              version INTEGER NOT NULL,
              createdAtMillis INTEGER NOT NULL,
              updatedAtMillis INTEGER NOT NULL,
              deleted INTEGER NOT NULL,
              syncState TEXT NOT NULL
            )
            """.trimIndent()
          )
          db.execSQL("CREATE INDEX IF NOT EXISTS index_space_messages_spaceId ON space_messages(spaceId)")
          db.execSQL("CREATE INDEX IF NOT EXISTS index_space_messages_syncState ON space_messages(syncState)")
          db.execSQL("CREATE INDEX IF NOT EXISTS index_space_messages_createdAtMillis ON space_messages(createdAtMillis)")

          db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS space_members (
              id TEXT NOT NULL PRIMARY KEY,
              spaceId TEXT NOT NULL,
              userId TEXT NOT NULL,
              displayName TEXT NOT NULL,
              roleId TEXT NOT NULL,
              isMuted INTEGER NOT NULL,
              joinedAtMillis INTEGER NOT NULL,
              updatedAtMillis INTEGER NOT NULL,
              deleted INTEGER NOT NULL,
              syncState TEXT NOT NULL
            )
            """.trimIndent()
          )
          db.execSQL("CREATE INDEX IF NOT EXISTS index_space_members_spaceId ON space_members(spaceId)")
          db.execSQL("CREATE INDEX IF NOT EXISTS index_space_members_syncState ON space_members(syncState)")

          db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS local_attachments (
              id TEXT NOT NULL PRIMARY KEY,
              spaceId TEXT NOT NULL,
              ownerRecordId TEXT NOT NULL,
              fileName TEXT NOT NULL,
              mimeType TEXT NOT NULL,
              sizeBytes INTEGER NOT NULL,
              localPath TEXT NOT NULL,
              remoteUrl TEXT,
              thumbnailPath TEXT,
              isDownloaded INTEGER NOT NULL,
              createdAtMillis INTEGER NOT NULL
            )
            """.trimIndent()
          )
          db.execSQL("CREATE INDEX IF NOT EXISTS index_local_attachments_spaceId ON local_attachments(spaceId)")
          db.execSQL("CREATE INDEX IF NOT EXISTS index_local_attachments_ownerRecordId ON local_attachments(ownerRecordId)")

          db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS activity_logs (
              id TEXT NOT NULL PRIMARY KEY,
              spaceId TEXT NOT NULL,
              spaceName TEXT NOT NULL,
              spaceKindId TEXT NOT NULL,
              title TEXT NOT NULL,
              subtitle TEXT NOT NULL,
              timestampMillis INTEGER NOT NULL,
              isLocalOnly INTEGER NOT NULL
            )
            """.trimIndent()
          )
          db.execSQL("CREATE INDEX IF NOT EXISTS index_activity_logs_timestampMillis ON activity_logs(timestampMillis)")
          db.execSQL("CREATE INDEX IF NOT EXISTS index_activity_logs_spaceId ON activity_logs(spaceId)")
        }
      }

    fun getInstance(context: Context): AppDatabase =
      instance
        ?: synchronized(this) {
          instance
            ?: Room.databaseBuilder(
                context.applicationContext,
                AppDatabase::class.java,
                "grouphub.db",
              )
              .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4)
              .fallbackToDestructiveMigrationOnDowngrade(dropAllTables = true)
              .build()
              .also { instance = it }
        }
  }
}
