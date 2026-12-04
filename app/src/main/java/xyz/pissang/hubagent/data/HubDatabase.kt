package xyz.pissang.hubagent.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(entities = [Agent::class, Command::class, HubTask::class], version = 2, exportSchema = false)
abstract class HubDatabase : RoomDatabase() {
    abstract fun agentDao(): AgentDao
    abstract fun commandDao(): CommandDao
    abstract fun taskDao(): TaskDao

    companion object {
        /** v1 → v2: catat provider yang menghasilkan hasil + pesan error terakhir. */
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE tasks ADD COLUMN providerUsed TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE tasks ADD COLUMN error TEXT NOT NULL DEFAULT ''")
            }
        }

        @Volatile
        private var INSTANCE: HubDatabase? = null

        fun get(context: Context): HubDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    HubDatabase::class.java,
                    "hub-agent.db"
                ).addMigrations(MIGRATION_1_2).build().also { INSTANCE = it }
            }
    }
}
