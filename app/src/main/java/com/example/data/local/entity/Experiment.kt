package com.example.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.data.model.Experiment as DomainExperiment

/**
 * Room entity representing an experiment, storing curriculum specifications and local user progress.
 */
@Entity(tableName = "experiments")
data class Experiment(
  @PrimaryKey val id: String,
  val departmentId: String,
  val categoryId: String = departmentId,
  val title: String,
  val level: String = "Undergraduate",
  val difficultyDots: Int = 3,
  val durationMinutes: Int = 45,
  val aim: String = "",
  val isCompleted: Boolean = false,
  val progressPercent: Int = 0,
  val score: Int = 0,
  val currentStepIndex: Int = 0,
  val totalSteps: Int = 0,
  val notes: String = "",
  val observations: String = "",
  val timeSpentSeconds: Long = 0L,
  val lastAccessedTimestamp: Long = System.currentTimeMillis(),
  val isSaved: Boolean = false,
  val savedAtTimestamp: Long? = null
)

typealias ExperimentEntity = Experiment

/**
 * Extension to convert domain Experiment model into persistent Room entity.
 */
fun DomainExperiment.toEntity(
  isCompleted: Boolean = false,
  progressPercent: Int = 0,
  score: Int = 0,
  currentStepIndex: Int = 0,
  notes: String = "",
  observations: String = "",
  timeSpentSeconds: Long = 0L,
  lastAccessedTimestamp: Long = System.currentTimeMillis(),
  isSaved: Boolean = false,
  savedAtTimestamp: Long? = null
): Experiment {
  return Experiment(
    id = this.id,
    departmentId = this.departmentId,
    categoryId = this.departmentId,
    title = this.title,
    level = this.level,
    difficultyDots = this.difficultyDots,
    durationMinutes = this.durationMinutes,
    aim = this.aim,
    isCompleted = isCompleted,
    progressPercent = progressPercent,
    score = score,
    currentStepIndex = currentStepIndex,
    totalSteps = this.steps.size,
    notes = notes,
    observations = observations,
    timeSpentSeconds = timeSpentSeconds,
    lastAccessedTimestamp = lastAccessedTimestamp,
    isSaved = isSaved,
    savedAtTimestamp = savedAtTimestamp
  )
}
