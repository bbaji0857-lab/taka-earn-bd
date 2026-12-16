package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        EarningHistoryEntity::class,
        WithdrawRequestEntity::class,
        AdminNoticeEntity::class,
        AppUserEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class TakaEarnDatabase : RoomDatabase() {
    abstract fun takaEarnDao(): TakaEarnDao

    companion object {
        @Volatile
        private var INSTANCE: TakaEarnDatabase? = null

        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "ALTER TABLE withdraw_requests ADD COLUMN userName TEXT NOT NULL DEFAULT 'Rahim Uddin'"
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS app_users (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        name TEXT NOT NULL,
                        phone TEXT NOT NULL,
                        email TEXT NOT NULL,
                        coins INTEGER NOT NULL,
                        isBlocked INTEGER NOT NULL DEFAULT 0,
                        isCurrentDeviceUser INTEGER NOT NULL DEFAULT 0,
                        createdAt INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
            }
        }

        fun getInstance(context: Context): TakaEarnDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    TakaEarnDatabase::class.java,
                    "taka_earn_bd.db"
                )
                    .addMigrations(MIGRATION_1_2)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
