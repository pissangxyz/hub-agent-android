package xyz.pissang.hubagent.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [Agent::class, Command::class, HubTask::class], version = 1, exportSchema = false)
abstract class HubDatabase : RoomDatabase() {
    abstract fun agentDao(): AgentDao
    abstract fun commandDao(): CommandDao
    abstract fun taskDao(): TaskDao

    companion object {
        @Volatile
        private var INSTANCE: HubDatabase? = null

        fun get(context: Context): HubDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    HubDatabase::class.java,
                    "hub-agent.db"
                ).build().also { INSTANCE = it }
            }
    }
}
