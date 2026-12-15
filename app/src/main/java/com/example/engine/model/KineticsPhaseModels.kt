package com.example.engine.model

/**
 * Types of thermodynamic phase transitions supported by the kinetics simulation engine.
 */
enum class PhaseTransitionType(val displayName: String, val isEndothermic: Boolean) {
  BOILING("Vaporization / Boiling", true),
  CONDENSATION("Condensation", false),
  FREEZING("Freezing / Solidification", false),
  MELTING("Melting / Liquefaction", true),
  SUBLIMATION("Sublimation", true),
  DEPOSITION("Deposition / Desublimation", false),
  PRECIPITATION("Precipitation", false),
  DISSOLUTION("Dissolution", true)
}

/**
 * Information describing a detected phase transition event during reaction kinetics.
 */
data class PhaseChangeEvent(
  val timestampSeconds: Double,
  val substanceId: String,
  val formula: String,
  val name: String,
  val fromPhase: SubstancePhase,
  val toPhase: SubstancePhase,
  val transitionType: PhaseTransitionType,
  val transitionTemperatureK: Double,
  val currentTemperatureK: Double,
  val pressureAtm: Double,
  val latentHeatJoules: Double = 0.0,
  val description: String
)

/**
 * Detailed stoichiometric and molar ratio comparison between a pair of reactants.
 */
data class MolarRatioPair(
  val reactantAFormula: String,
  val reactantBFormula: String,
  val reactantAId: String,
  val reactantBId: String,
  val stoichiometricRatioAtoB: Double, // ν_A / ν_B
  val actualMoleRatioAtoB: Double,     // n_A / n_B
  val relativeExcessReactant: String?,
  val statusDescription: String
)

/**
 * Information on an excess reactant remaining after theoretical limiting consumption.
 */
data class ExcessReactantInfo(
  val substanceId: String,
  val formula: String,
  val name: String,
  val initialMoles: Double,
  val consumedMolesAtLimit: Double,
  val excessMolesRemaining: Double,
  val excessPercent: Double
)

/**
 * Theoretical and stoichiometric molar yield analysis for a reaction system.
 */
data class MolarRatioAnalysis(
  val limitingReactantId: String?,
  val limitingReactantFormula: String?,
  val limitingReactantName: String?,
  val maxReactionExtentMoles: Double,
  val excessReactants: List<ExcessReactantInfo> = emptyList(),
  val molarRatioPairs: List<MolarRatioPair> = emptyList(),
  val theoreticalProductYieldMoles: Map<String, Double> = emptyMap(),
  val theoreticalProductYieldGrams: Map<String, Double> = emptyMap(),
  val actualProductYieldMoles: Map<String, Double> = emptyMap(),
  val currentYieldPercent: Double = 0.0,
  val summaryText: String = ""
)

/**
 * Thermodynamic and physical phase parameters for common chemical compounds.
 */
data class CompoundPhaseProperties(
  val compoundId: String,
  val formula: String,
  val name: String,
  val molarMassGPerMol: Double,
  val normalMeltingPointK: Double,
  val normalBoilingPointK: Double,
  val enthalpyOfFusionJPerMol: Double = 6000.0,
  val enthalpyOfVaporizationJPerMol: Double = 40000.0,
  val enthalpyOfSublimationJPerMol: Double = 46000.0,
  val isSublimationDominantAt1Atm: Boolean = false,
  val sublimationPointK: Double? = null,
  val criticalTemperatureK: Double? = null,
  val criticalPressureAtm: Double? = null,
  val solubilityProductKsp298: Double? = null,
  val standardStatePhase: SubstancePhase = SubstancePhase.LIQUID
)
