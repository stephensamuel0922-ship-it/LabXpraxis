package com.example.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.local.entity.SavedExperiment
import kotlinx.coroutines.flow.Flow

/**
 * Data Access Object for persisting and querying saved/bookmarked experiments.
 */
@Dao
interface SavedExperimentDao {

  @Query("SELECT * FROM saved_experiments ORDER BY savedAtTimestamp DESC")
  fun getAll(): Flow<List<SavedExperiment>>

  @Query("SELECT * FROM saved_experiments ORDER BY savedAtTimestamp DESC")
  suspend fun getAllDirect(): List<SavedExperiment>

  @Query("SELECT * FROM saved_experiments WHERE departmentId = :deptId ORDER BY savedAtTimestamp DESC")
  fun getByDepartmentId(deptId: String): Flow<List<SavedExperiment>>

  @Query("SELECT * FROM saved_experiments WHERE id = :id LIMIT 1")
  fun getById(id: String): Flow<SavedExperiment?>

  @Query("SELECT * FROM saved_experiments WHERE experimentId = :experimentId LIMIT 1")
  fun getByExperimentId(experimentId: String): Flow<SavedExperiment?>

  @Query("SELECT * FROM saved_experiments WHERE experimentId = :experimentId LIMIT 1")
  suspend fun getByExperimentIdDirect(experimentId: String): SavedExperiment?

  @Query("SELECT EXISTS(SELECT 1 FROM saved_experiments WHERE experimentId = :experimentId)")
  fun isExperimentSaved(experimentId: String): Flow<Boolean>

  @Query("SELECT EXISTS(SELECT 1 FROM saved_experiments WHERE experimentId = :experimentId)")
  suspend fun isExperimentSavedDirect(experimentId: String): Boolean

  @Query("SELECT COUNT(*) FROM saved_experiments")
  fun count(): Flow<Int>

  @Query("SELECT COUNT(*) FROM saved_experiments")
  suspend fun countDirect(): Int

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insert(savedExperiment: SavedExperiment)

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertAll(savedExperiments: List<SavedExperiment>)

  @Update
  suspend fun update(savedExperiment: SavedExperiment)

  @Delete
  suspend fun delete(savedExperiment: SavedExperiment)

  @Query("DELETE FROM saved_experiments WHERE experimentId = :experimentId")
  suspend fun deleteByExperimentId(experimentId: String)

  @Query("DELETE FROM saved_experiments")
  suspend fun deleteAll()
}
