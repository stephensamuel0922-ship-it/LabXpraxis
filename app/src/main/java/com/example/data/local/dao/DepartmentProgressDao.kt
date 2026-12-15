package com.example.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.local.entity.DepartmentProgress
import kotlinx.coroutines.flow.Flow

/**
 * Data Access Object for persisting and tracking user progress across the science departments.
 */
@Dao
interface DepartmentProgressDao {

  @Query("SELECT * FROM department_progress ORDER BY departmentName ASC")
  fun getAll(): Flow<List<DepartmentProgress>>

  @Query("SELECT * FROM department_progress ORDER BY departmentName ASC")
  suspend fun getAllDirect(): List<DepartmentProgress>

  @Query("SELECT * FROM department_progress WHERE departmentId = :deptId LIMIT 1")
  fun getByDepartmentId(deptId: String): Flow<DepartmentProgress?>

  @Query("SELECT * FROM department_progress WHERE departmentId = :deptId LIMIT 1")
  suspend fun getByDepartmentIdDirect(deptId: String): DepartmentProgress?

  @Query("SELECT AVG(progressPercent) FROM department_progress")
  fun getOverallAverageProgress(): Flow<Float?>

  @Query("SELECT SUM(completedExperiments) FROM department_progress")
  fun getTotalCompletedExperiments(): Flow<Int?>

  @Query("SELECT COUNT(*) FROM department_progress")
  fun count(): Flow<Int>

  @Query("SELECT COUNT(*) FROM department_progress")
  suspend fun countDirect(): Int

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insert(progress: DepartmentProgress)

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertAll(progressList: List<DepartmentProgress>)

  @Update
  suspend fun update(progress: DepartmentProgress)

  @Query("UPDATE department_progress SET completedExperiments = :completed, totalExperiments = :total, progressPercent = :progress, averageScore = :avgScore, totalTimeSpentSeconds = totalTimeSpentSeconds + :additionalTime, masteryLevel = :mastery, lastActivityTimestamp = :timestamp WHERE departmentId = :deptId")
  suspend fun updateStats(
    deptId: String,
    completed: Int,
    total: Int,
    progress: Int,
    avgScore: Int,
    additionalTime: Long,
    mastery: String,
    timestamp: Long = System.currentTimeMillis()
  )

  @Delete
  suspend fun delete(progress: DepartmentProgress)

  @Query("DELETE FROM department_progress WHERE departmentId = :deptId")
  suspend fun deleteByDepartmentId(deptId: String)

  @Query("DELETE FROM department_progress")
  suspend fun deleteAll()
}
