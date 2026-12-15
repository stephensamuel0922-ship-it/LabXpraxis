package com.example.data.local.entity

import androidx.room.Entity
import androidx.room.Ignore
import androidx.room.PrimaryKey
import com.example.data.model.Experiment as DomainExperiment

/**
 * Room entity representing the granular status of an experiment laboratory session,
 * tracking real-time steps, completion, scores, safety compliance, and lab notes.
 */
@Entity(tableName = "laboratory_status")
data class LaboratoryStatus(
  @PrimaryKey val experimentId: String,
  val departmentId: String = "",
  val isCompleted: Boolean = false,
  val progressPercent: Int = 0, // 0 to 100
  val currentStepIndex: Int = 0,
  val totalSteps: Int = 0,
  val score: Int = 0,
  val notes: String = "",
  val observations: String = "",
  val hazardsEncountered: Int = 0,
  val ppeComplianceChecked: Boolean = true,
  val lastUpdated: Long = System.currentTimeMillis()
) {
  @get:Ignore
  val id: String
    get() = experimentId
}

typealias LaboratoryStatusEntity = LaboratoryStatus

/**
 * Extension to generate initial laboratory status from a domain experiment.
 */
fun DomainExperiment.toInitialStatus(): LaboratoryStatus {
  return LaboratoryStatus(
    experimentId = this.id,
    departmentId = this.departmentId,
    isCompleted = false,
    progressPercent = 0,
    currentStepIndex = 0,
    totalSteps = this.steps.size,
    score = 0
  )
}
