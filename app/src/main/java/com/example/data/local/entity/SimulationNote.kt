package com.example.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Outcome category for a student's experimental hypothesis.
 */
enum class HypothesisOutcome(val label: String, val shortLabel: String) {
  CONFIRMED("Confirmed / Supported", "Confirmed"),
  REFUTED("Refuted / Rejected", "Refuted"),
  PARTIALLY_SUPPORTED("Partially Supported", "Partial"),
  INCONCLUSIVE("Inconclusive / Further Data Needed", "Inconclusive")
}

/**
 * Room entity representing an observation and hypothesis log entry recorded by a student
 * during interactive simulation experiments.
 */
@Entity(tableName = "simulation_notes")
data class SimulationNote(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val experimentId: String,
  val simulationTitle: String,
  val departmentId: String,
  val hypothesis: String,
  val observations: String,
  val outcome: String = HypothesisOutcome.CONFIRMED.name,
  val temperatureRecorded: String? = null,
  val pressureRecorded: String? = null,
  val catalystRecorded: String? = null,
  val timestamp: Long = System.currentTimeMillis()
)
