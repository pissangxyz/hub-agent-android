package xyz.pissang.hubagent.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface AgentDao {
    @Query("SELECT * FROM agents ORDER BY role DESC, name ASC")
    fun observeAll(): Flow<List<Agent>>

    @Query("SELECT * FROM agents WHERE id = :id")
    suspend fun getById(id: String): Agent?

    @Query("SELECT COUNT(*) FROM agents")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(agents: List<Agent>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(agent: Agent)

    @Update
    suspend fun update(agent: Agent)

    @Delete
    suspend fun delete(agent: Agent)

    @Query("SELECT * FROM agents WHERE role = 'Kepala' LIMIT 1")
    suspend fun getHead(): Agent?

    @Query("UPDATE agents SET role = 'Pekerja' WHERE role = 'Kepala'")
    suspend fun clearHead()
}
