package xyz.pissang.hubagent.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface TaskDao {
    @Query("SELECT * FROM tasks ORDER BY rowid DESC")
    fun observeAll(): Flow<List<HubTask>>

    @Query("SELECT * FROM tasks WHERE id = :id")
    suspend fun getById(id: String): HubTask?

    /** Tugas satu perintah, urutan dibuat (paling lama dulu) — untuk rantai antar pekerja. */
    @Query("SELECT * FROM tasks WHERE commandId = :commandId ORDER BY rowid ASC")
    suspend fun getByCommand(commandId: String): List<HubTask>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(tasks: List<HubTask>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(task: HubTask)

    @Update
    suspend fun update(task: HubTask)

    @Delete
    suspend fun delete(task: HubTask)

    @Query("DELETE FROM tasks WHERE commandId = :commandId")
    suspend fun deleteByCommand(commandId: String)
}
