package com.example.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.local.entity.SimulationNote
import kotlinx.coroutines.flow.Flow

@Dao
interface SimulationNoteDao {

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insert(note: SimulationNote): Long

  @Update
  suspend fun update(note: SimulationNote)

  @Delete
  suspend fun delete(note: SimulationNote)

  @Query("DELETE FROM simulation_notes WHERE id = :id")
  suspend fun deleteById(id: Long)

  @Query("SELECT * FROM simulation_notes ORDER BY timestamp DESC")
  fun getAll(): Flow<List<SimulationNote>>

  @Query("SELECT * FROM simulation_notes WHERE experimentId = :experimentId ORDER BY timestamp DESC")
  fun getByExperimentId(experimentId: String): Flow<List<SimulationNote>>

  @Query("SELECT * FROM simulation_notes WHERE departmentId = :deptId ORDER BY timestamp DESC")
  fun getByDepartmentId(deptId: String): Flow<List<SimulationNote>>

  @Query("SELECT * FROM simulation_notes WHERE id = :id")
  suspend fun getById(id: Long): SimulationNote?
}
