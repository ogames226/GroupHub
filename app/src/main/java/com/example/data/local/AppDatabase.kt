package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
  entities = [FavoriteGroupEntity::class, RecentlyViewedEntity::class],
  version = 3,
  exportSchema = false,
)
abstract class AppDatabase : RoomDatabase() {
  abstract fun groupDao(): GroupDao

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

    fun getInstance(context: Context): AppDatabase =
      instance
        ?: synchronized(this) {
          instance
            ?: Room.databaseBuilder(
                context.applicationContext,
                AppDatabase::class.java,
                "grouphub.db",
              )
              .addMigrations(MIGRATION_1_2, MIGRATION_2_3)
              .fallbackToDestructiveMigration(dropAllTables = true)
              .fallbackToDestructiveMigrationOnDowngrade(dropAllTables = true)
              .build()
              .also { instance = it }
        }
  }
}
