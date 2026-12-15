package com.example.engine.model

import androidx.compose.ui.graphics.Color

/**
 * Role of a chemical substance in the reaction vessel.
 */
enum class SubstanceRole {
  REACTANT,
  PRODUCT,
  CATALYST,
  SOLVENT,
  SPECTATOR
}

/**
 * Physical phase of the substance.
 */
enum class SubstancePhase {
  AQUEOUS,
  LIQUID,
  GAS,
  SOLID
}

/**
 * Represents an individual chemical substance participating in or present
 * during a chemical reaction simulation.
 */
data class ReactionSubstance(
  val id: String,
  val name: String,
  val formula: String,
  val role: SubstanceRole,
  val phase: SubstancePhase = SubstancePhase.AQUEOUS,
  val molarMassGPerMol: Double = 18.0,
  val initialConcentrationMolar: Double = 1.0,
  val currentConcentrationMolar: Double = initialConcentrationMolar,
  val currentMoles: Double = 0.05,
  val stoichiometricCoefficient: Int = 1,
  val reactionOrder: Double = 1.0,
  val color: Color = Color.Transparent,
  val turbidityContribution: Float = 0.0f
) {
  val isExhausted: Boolean
    get() = role == SubstanceRole.REACTANT && currentConcentrationMolar <= 1e-6
}

/**
 * Reaction kinetic parameters modeling the Arrhenius rate law,
 * collision theory, and reaction velocities.
 */
data class KineticsParameters(
  val activationEnergyJoules: Double = 75000.0, // Ea in J/mol
  val preExponentialFactorA: Double = 1.2e7,     // Arrhenius pre-exponential A
  val rateConstantK: Double = 0.045,            // Forward rate constant k_f
  val reverseRateConstantK: Double = 0.005,     // Reverse rate constant k_r
  val forwardRate: Double = 0.0,                // r_f = k_f * [Reactants]^orders
  val reverseRate: Double = 0.0,                // r_r = k_r * [Products]^orders
  val netReactionRate: Double = 0.0,            // r_net = r_f - r_r (mol/(L*s))
  val collisionFrequencyZ: Double = 1.0,        // Collision frequency factor
  val boltzmannActivationFraction: Double = 0.01,// e^(-Ea / RT)
  val halfLifeSeconds: Double? = null,
  val catalystEfficiency: Double = 0.0          // 0.0 (no catalyst) to ~0.70 (effective)
)

/**
 * Thermodynamic and physical state of the reaction system.
 */
data class ThermodynamicState(
  val temperatureKelvin: Double = 298.15,       // Standard 25 °C = 298.15 K
  val pressureAtm: Double = 1.0,               // Standard 1.0 atm
  val volumeLiters: Double = 0.1,              // Vessel volume (100 mL default)
  val standardEnthalpyChangeKj: Double = -57.1, // ΔH° in kJ/mol (negative = exothermic)
  val standardEntropyChangeJPerK: Double = -75.0,// ΔS° in J/(mol*K)
  val equilibriumConstantKeq: Double = 15.0,    // K_eq = k_f / k_r
  val reactionQuotientQ: Double = 0.0,         // Q = [Products] / [Reactants]
  val equilibriumYieldPercent: Double = 0.0,   // Equilibrium conversion yield %
  val heatCapacityJPerKelvin: Double = 418.4,   // Thermal heat capacity of solution
  val externalHeatSourceActive: Boolean = false,
  val heatSourcePowerRatio: Double = 0.0        // 0.0 to 1.0
) {
  val temperatureCelsius: Double
    get() = temperatureKelvin - 273.15

  val pressureKpa: Double
    get() = pressureAtm * 101.325

  val isExothermic: Boolean
    get() = standardEnthalpyChangeKj < 0.0

  val standardGibbsFreeEnergyKj: Double
    get() = standardEnthalpyChangeKj - (temperatureKelvin * standardEntropyChangeJPerK / 1000.0)

  val isSpontaneous: Boolean
    get() = standardGibbsFreeEnergyKj < 0.0
}

/**
 * Operational status of the chemical reaction simulation.
 */
enum class ReactionSimulationStatus {
  READY,
  RUNNING,
  PAUSED,
  EQUILIBRIUM_REACHED,
  REACTANTS_DEPLETED,
  THERMAL_RUNAWAY_WARNING,
  OVERPRESSURE_SHUTDOWN
}

/**
 * Specific interaction event occurring in the reaction vessel.
 */
data class SubstanceInteractionEvent(
  val timestampSeconds: Double,
  val title: String,
  val description: String,
  val type: InteractionEventType
)

enum class InteractionEventType {
  PRECIPITATION,
  GAS_EVOLUTION,
  NEUTRALIZATION,
  EQUILIBRIUM_ACHIEVED,
  LIMITING_REAGENT_DEPLETED,
  THERMAL_SPIKE,
  CATALYTIC_ACCELERATION,
  PHASE_CHANGE
}

/**
 * High-density historical telemetry sample for graphing kinetics and thermochemistry.
 */
data class SimulationTelemetryPoint(
  val timeSeconds: Double,
  val temperatureKelvin: Double,
  val pressureAtm: Double,
  val reactionRate: Double,
  val reactantConcentration: Double,
  val productConcentration: Double,
  val yieldPercent: Double
)

/**
 * Complete, immutable state representing a chemical reaction in progress.
 */
data class ChemicalReactionState(
  val reactionId: String = "reaction_default",
  val title: String = "Chemical Reaction",
  val balancedEquation: String = "A + B ⇌ C + D",
  val substances: List<ReactionSubstance> = emptyList(),
  val thermodynamics: ThermodynamicState = ThermodynamicState(),
  val kinetics: KineticsParameters = KineticsParameters(),
  val status: ReactionSimulationStatus = ReactionSimulationStatus.READY,
  val elapsedTimeSeconds: Double = 0.0,
  val simulationSpeedMultiplier: Double = 1.0,
  val extentOfReactionMoles: Double = 0.0,
  val limitingReactantId: String? = null,
  val conversionPercent: Double = 0.0,
  val hasPrecipitate: Boolean = false,
  val precipitateName: String? = null,
  val precipitateColor: Color = Color.White,
  val isEffervescing: Boolean = false,
  val gasEvolvedName: String? = null,
  val solutionColor: Color = Color(0x2238BDF8),
  val solutionTurbidity: Float = 0.0f,
  val recentInteractions: List<SubstanceInteractionEvent> = emptyList(),
  val telemetryHistory: List<SimulationTelemetryPoint> = emptyList(),
  val safetyWarning: String? = null,
  val molarRatioAnalysis: MolarRatioAnalysis? = null,
  val phaseChangeHistory: List<PhaseChangeEvent> = emptyList()
) {
  val primaryReactantConcentration: Double
    get() = substances.firstOrNull { it.role == SubstanceRole.REACTANT }?.currentConcentrationMolar ?: 0.0

  val primaryProductConcentration: Double
    get() = substances.firstOrNull { it.role == SubstanceRole.PRODUCT }?.currentConcentrationMolar ?: 0.0

  val isRunning: Boolean
    get() = status == ReactionSimulationStatus.RUNNING

  val isEquilibrium: Boolean
    get() = status == ReactionSimulationStatus.EQUILIBRIUM_REACHED
}
