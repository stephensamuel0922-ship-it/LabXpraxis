package com.example.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.local.entity.Experiment
import kotlinx.coroutines.flow.Flow

@Dao
interface ExperimentDao {

  @Query("SELECT * FROM experiments ORDER BY id ASC")
  fun getAll(): Flow<List<Experiment>>

  @Query("SELECT * FROM experiments ORDER BY id ASC")
  fun getAllExperiments(): Flow<List<Experiment>>

  @Query("SELECT * FROM experiments WHERE departmentId = :deptId ORDER BY id ASC")
  fun getByDepartment(deptId: String): Flow<List<Experiment>>

  @Query("SELECT * FROM experiments WHERE categoryId = :categoryId OR departmentId = :categoryId ORDER BY id ASC")
  fun getByCategoryId(categoryId: String): Flow<List<Experiment>>

  @Query("SELECT * FROM experiments WHERE id = :id LIMIT 1")
  fun getById(id: String): Flow<Experiment?>

  @Query("SELECT * FROM experiments WHERE id = :id LIMIT 1")
  suspend fun getByIdDirect(id: String): Experiment?

  @Query("SELECT * FROM experiments WHERE isCompleted = 1 ORDER BY lastAccessedTimestamp DESC")
  fun getCompleted(): Flow<List<Experiment>>

  @Query("SELECT * FROM experiments WHERE isSaved = 1 ORDER BY savedAtTimestamp DESC, lastAccessedTimestamp DESC")
  fun getSaved(): Flow<List<Experiment>>

  @Query("UPDATE experiments SET isSaved = :isSaved, savedAtTimestamp = :timestamp WHERE id = :id")
  suspend fun updateSavedStatus(
    id: String,
    isSaved: Boolean,
    timestamp: Long? = System.currentTimeMillis()
  )

  @Query("SELECT COUNT(*) FROM experiments")
  fun count(): Flow<Int>

  @Query("SELECT COUNT(*) FROM experiments")
  suspend fun countDirect(): Int

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insert(experiment: Experiment)

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertAll(experiments: List<Experiment>)

  @Update
  suspend fun update(experiment: Experiment)

  @Query("UPDATE experiments SET isCompleted = :completed, progressPercent = :progress, score = :score, currentStepIndex = :currentStep, notes = COALESCE(:notes, notes), observations = COALESCE(:observations, observations), lastAccessedTimestamp = :timestamp WHERE id = :id")
  suspend fun updateProgress(
    id: String,
    completed: Boolean,
    progress: Int,
    score: Int,
    currentStep: Int = 0,
    notes: String? = null,
    observations: String? = null,
    timestamp: Long = System.currentTimeMillis()
  )

  @Delete
  suspend fun delete(experiment: Experiment)

  @Query("DELETE FROM experiments WHERE id = :id")
  suspend fun deleteById(id: String)

  @Query("DELETE FROM experiments")
  suspend fun deleteAll()
}
