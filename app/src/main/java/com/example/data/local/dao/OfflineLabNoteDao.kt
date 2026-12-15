package com.example.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.local.entity.OfflineLabNote
import kotlinx.coroutines.flow.Flow

/**
 * Data Access Object for persisting and querying offline laboratory notes.
 */
@Dao
interface OfflineLabNoteDao {

  @Query("SELECT * FROM offline_lab_notes ORDER BY isPinned DESC, updatedAt DESC")
  fun getAll(): Flow<List<OfflineLabNote>>

  @Query("SELECT * FROM offline_lab_notes ORDER BY isPinned DESC, updatedAt DESC")
  suspend fun getAllDirect(): List<OfflineLabNote>

  @Query("SELECT * FROM offline_lab_notes WHERE departmentId = :deptId ORDER BY isPinned DESC, updatedAt DESC")
  fun getByDepartmentId(deptId: String): Flow<List<OfflineLabNote>>

  @Query("SELECT * FROM offline_lab_notes WHERE experimentId = :experimentId ORDER BY isPinned DESC, updatedAt DESC")
  fun getByExperimentId(experimentId: String): Flow<List<OfflineLabNote>>

  @Query("SELECT * FROM offline_lab_notes WHERE id = :id LIMIT 1")
  fun getById(id: Long): Flow<OfflineLabNote?>

  @Query("SELECT * FROM offline_lab_notes WHERE id = :id LIMIT 1")
  suspend fun getByIdDirect(id: Long): OfflineLabNote?

  @Query("SELECT * FROM offline_lab_notes WHERE title LIKE '%' || :query || '%' OR content LIKE '%' || :query || '%' OR observations LIKE '%' || :query || '%' OR tags LIKE '%' || :query || '%' ORDER BY isPinned DESC, updatedAt DESC")
  fun searchNotes(query: String): Flow<List<OfflineLabNote>>

  @Query("SELECT * FROM offline_lab_notes WHERE isPinned = 1 ORDER BY updatedAt DESC")
  fun getPinnedNotes(): Flow<List<OfflineLabNote>>

  @Query("SELECT COUNT(*) FROM offline_lab_notes")
  fun count(): Flow<Int>

  @Query("SELECT COUNT(*) FROM offline_lab_notes")
  suspend fun countDirect(): Int

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insert(note: OfflineLabNote): Long

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertAll(notes: List<OfflineLabNote>)

  @Update
  suspend fun update(note: OfflineLabNote)

  @Query("UPDATE offline_lab_notes SET isPinned = :isPinned, updatedAt = :updatedAt WHERE id = :id")
  suspend fun setPinned(id: Long, isPinned: Boolean, updatedAt: Long = System.currentTimeMillis())

  @Delete
  suspend fun delete(note: OfflineLabNote)

  @Query("DELETE FROM offline_lab_notes WHERE id = :id")
  suspend fun deleteById(id: Long)

  @Query("DELETE FROM offline_lab_notes")
  suspend fun deleteAll()
}
