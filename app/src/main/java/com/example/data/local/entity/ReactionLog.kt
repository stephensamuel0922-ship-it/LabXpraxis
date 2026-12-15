package com.example.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Volatility risk assessment category for a chemical reaction.
 */
enum class VolatilityRisk(val label: String, val levelNumber: Int) {
  LOW("Standard / Controlled", 1),
  MODERATE("Moderate Thermal / Pressure Activity", 2),
  HIGH("Elevated Volatility Risk", 3),
  CRITICAL("Critical Runaway / Severe Hazard", 4)
}

/**
 * Room entity storing empirical reaction execution logs, capturing operational parameters,
 * safety confirmations, and final simulation outcomes.
 */
@Entity(tableName = "reaction_logs")
data class ReactionLog(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val reactionId: String,
  val reactionTitle: String,
  val balancedEquation: String,
  val temperatureKelvin: Double,
  val pressureAtm: Double,
  val catalystName: String? = null,
  val catalystConcentrationMolar: Double = 0.0,
  val volatilityRisk: String = VolatilityRisk.LOW.name,
  val wasUserConfirmed: Boolean = false,
  val finalConversionPercent: Double = 0.0,
  val peakRateConstantK: Double = 0.0,
  val equilibriumYieldPercent: Double = 0.0,
  val phaseChangeEvents: String? = null,
  val safetyAlertsEncountered: String? = null,
  val timestamp: Long = System.currentTimeMillis()
)
