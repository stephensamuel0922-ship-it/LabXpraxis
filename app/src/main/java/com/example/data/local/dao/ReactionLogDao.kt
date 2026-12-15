package com.example.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.data.local.entity.ReactionLog
import kotlinx.coroutines.flow.Flow

@Dao
interface ReactionLogDao {

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insert(log: ReactionLog): Long

  @Delete
  suspend fun delete(log: ReactionLog)

  @Query("DELETE FROM reaction_logs WHERE id = :id")
  suspend fun deleteById(id: Long)

  @Query("DELETE FROM reaction_logs")
  suspend fun clearAll()

  @Query("SELECT * FROM reaction_logs ORDER BY timestamp DESC")
  fun getAll(): Flow<List<ReactionLog>>

  @Query("SELECT * FROM reaction_logs WHERE reactionId = :reactionId ORDER BY timestamp DESC")
  fun getByReactionId(reactionId: String): Flow<List<ReactionLog>>

  @Query("SELECT * FROM reaction_logs WHERE id = :id")
  suspend fun getById(id: Long): ReactionLog?
}
