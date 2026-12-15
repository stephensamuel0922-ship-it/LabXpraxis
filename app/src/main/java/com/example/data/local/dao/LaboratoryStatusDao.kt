package com.example.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.local.entity.LaboratoryStatus
import kotlinx.coroutines.flow.Flow

@Dao
interface LaboratoryStatusDao {

  @Query("SELECT * FROM laboratory_status ORDER BY lastUpdated DESC")
  fun getAll(): Flow<List<LaboratoryStatus>>

  @Query("SELECT * FROM laboratory_status ORDER BY lastUpdated DESC")
  fun getAllStatuses(): Flow<List<LaboratoryStatus>>

  @Query("SELECT * FROM laboratory_status WHERE experimentId = :experimentId LIMIT 1")
  fun getByExperimentId(experimentId: String): Flow<LaboratoryStatus?>

  @Query("SELECT * FROM laboratory_status WHERE experimentId = :experimentId LIMIT 1")
  suspend fun getByExperimentIdDirect(experimentId: String): LaboratoryStatus?

  @Query("SELECT * FROM laboratory_status WHERE departmentId = :deptId")
  fun getByDepartment(deptId: String): Flow<List<LaboratoryStatus>>

  @Query("SELECT * FROM laboratory_status WHERE isCompleted = 1")
  fun getCompleted(): Flow<List<LaboratoryStatus>>

  @Query("SELECT COUNT(*) FROM laboratory_status")
  fun count(): Flow<Int>

  @Query("SELECT COUNT(*) FROM laboratory_status")
  suspend fun countDirect(): Int

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insert(status: LaboratoryStatus)

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertAll(statuses: List<LaboratoryStatus>)

  @Update
  suspend fun update(status: LaboratoryStatus)

  @Query("UPDATE laboratory_status SET progressPercent = :progress, isCompleted = :completed, currentStepIndex = :currentStep, score = :score, lastUpdated = :lastUpdated WHERE experimentId = :experimentId")
  suspend fun updateProgress(
    experimentId: String,
    progress: Int,
    completed: Boolean,
    currentStep: Int,
    score: Int,
    lastUpdated: Long = System.currentTimeMillis()
  )

  @Delete
  suspend fun delete(status: LaboratoryStatus)

  @Query("DELETE FROM laboratory_status WHERE experimentId = :experimentId")
  suspend fun deleteByExperimentId(experimentId: String)

  @Query("DELETE FROM laboratory_status")
  suspend fun deleteAll()
}
