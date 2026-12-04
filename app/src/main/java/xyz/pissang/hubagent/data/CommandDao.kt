package xyz.pissang.hubagent.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface CommandDao {
    @Query("SELECT * FROM commands ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<Command>>

    @Insert
    suspend fun insert(command: Command)

    @Delete
    suspend fun delete(command: Command)
}
