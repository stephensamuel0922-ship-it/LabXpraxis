package com.example.engine.model

import androidx.compose.ui.graphics.Color
import kotlinx.coroutines.flow.StateFlow

/**
 * Categorization of adjustable simulation parameters.
 */
enum class ParameterCategory(val displayName: String) {
  ALL("All Parameters"),
  THERMODYNAMICS("Thermodynamics (T, ΔH)"),
  PHYSICAL_CHAMBER("Chamber & Pressure (P, V)"),
  KINETICS("Kinetics & Catalysis (Ea, k)"),
  REAGENT_FEED("Reagents & Concentrations ([A], [B])")
}

/**
 * Specification for a real-time adjustable parameter in the simulation view.
 * Encapsulates range, units, current value, step intervals, and mutation callback.
 */
data class SimulationParameter(
  val id: String,
  val name: String,
  val unit: String,
  val currentValue: Double,
  val minValue: Double,
  val maxValue: Double,
  val step: Double = (maxValue - minValue) / 100.0,
  val category: ParameterCategory = ParameterCategory.THERMODYNAMICS,
  val description: String = "",
  val isLocked: Boolean = false,
  val onValueChange: (Double) -> Unit
) {
  val formattedValue: String
    get() = if (currentValue >= 1000.0 || (currentValue < 0.01 && currentValue > 0.0)) {
      String.format("%.2e %s", currentValue, unit)
    } else if (currentValue % 1.0 == 0.0) {
      String.format("%.0f %s", currentValue, unit)
    } else {
      String.format("%.2f %s", currentValue, unit)
    }

  val normalizedRatio: Float
    get() = ((currentValue - minValue) / (maxValue - minValue)).toFloat().coerceIn(0f, 1f)
}

/**
 * Visual representation of the reaction state rendered dynamically on Canvas.
 * Captures liquid phases, colors, effervescence, precipitate sediment, and vessel mechanics.
 */
data class ReactionVisualState(
  val progressFraction: Float = 0f, // 0.0 (start) to 1.0 (complete or equilibrium)
  val status: ReactionSimulationStatus = ReactionSimulationStatus.READY,
  val solutionColor: Color = Color(0x3338BDF8),
  val targetColor: Color = Color(0xFF0284C7),
  val turbidity: Float = 0f, // 0.0 (clear) to 1.0 (opaque precipitate)
  val effervescenceIntensity: Float = 0f, // 0.0 (still) to 1.0 (rapid gas evolution)
  val precipitateSedimentFraction: Float = 0f, // 0.0 to 1.0 accumulated solid at vessel bottom
  val precipitateColor: Color = Color.White,
  val temperatureKelvin: Double = 298.15,
  val thermalGlowRatio: Float = 0f, // 0.0 (ambient) to 1.0 (intense exothermic heat)
  val vesselVolumeLiters: Double = 1.0,
  val pressureAtm: Double = 1.0,
  val pistonHeightNormalized: Float = 0.8f, // 1.0 (top) to 0.2 (compressed)
  val isExothermic: Boolean = true,
  val activePhases: Set<SubstancePhase> = setOf(SubstancePhase.LIQUID),
  val activeObservationEvents: List<String> = emptyList(),
  val safetyAlert: String? = null
) {
  val temperatureCelsius: Double
    get() = temperatureKelvin - 273.15
}

/**
 * Real-time telemetry for an individual chemical species in the reaction vessel.
 */
data class SpeciesTelemetry(
  val formula: String,
  val name: String,
  val role: SubstanceRole,
  val phase: SubstancePhase,
  val concentrationMolar: Double,
  val currentMoles: Double,
  val initialMoles: Double,
  val color: Color = Color.Transparent
) {
  val isReactant: Boolean
    get() = role == SubstanceRole.REACTANT

  val isProduct: Boolean
    get() = role == SubstanceRole.PRODUCT

  val fractionRemaining: Float
    get() = if (initialMoles > 0.0) {
      (currentMoles / initialMoles).toFloat().coerceIn(0f, 1f)
    } else 0f
}

/**
 * Generic interface contract that any chemistry simulation controller or engine
 * must implement to be hosted by the generic chemistry simulation view.
 */
interface GenericChemistrySimulationState {
  val simulationTitle: String
  val reactionEquation: String
  val reactionTypeDisplayName: String
  val description: String

  // Observable state flows
  val visualState: StateFlow<ReactionVisualState>
  val parameters: StateFlow<List<SimulationParameter>>
  val speciesTelemetry: StateFlow<List<SpeciesTelemetry>>
  val isRunning: StateFlow<Boolean>
  val timeElapsedSeconds: StateFlow<Double>

  // Execution actions
  fun play()
  fun pause()
  fun step(deltaTimeSeconds: Double = 0.2)
  fun reset()
  fun setParameter(parameterId: String, newValue: Double)
}
