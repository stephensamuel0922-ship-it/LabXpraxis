package com.example.engine.reaction

/**
 * Theoretical molar ratio breakdown for a balanced reaction equation.
 */
data class StoichiometricMolarRatio(
  val simplifiedRatioString: String,
  val reactantMolesPerEq: Map<String, Int>,
  val productMolesPerEq: Map<String, Int>,
  val normalizedMolarRatios: Map<String, Double>
)

/**
 * Theoretical mass ratio breakdown per stoichiometric equivalent.
 */
data class StoichiometricMassRatio(
  val massGramsPerEquivalent: Map<String, Double>,
  val reactantMassFractions: Map<String, Double>,
  val totalReactantMassGrams: Double,
  val totalProductMassGrams: Double,
  val isMassConserved: Boolean,
  val formattedMassRatioString: String
)

/**
 * Method used to determine the experimental scale of the reaction.
 */
enum class TargetPlanningBasis(val displayName: String, val unitLabel: String) {
  PRODUCT_YIELD_MASS("Target Desired Product Yield", "g"),
  REACTANT_INPUT_MASS("Available Limiting Reactant", "g"),
  SCALE_FACTOR("Batch Molar Scale (Extent)", "mol")
}

/**
 * Exact laboratory measurement recommendation for a specific reactant.
 */
data class LabReagentRequirement(
  val formula: String,
  val name: String,
  val coefficient: Int,
  val molecularMass: Double,
  val stoichiometricMoles: Double,
  val stoichiometricGrams: Double,
  val excessPercentage: Double,
  val recommendedDispenseGrams: Double,
  val recommendedDispenseMoles: Double,
  val isLimitingReagent: Boolean,
  val recommendedSolutionMolarity: Double? = null,
  val recommendedSolutionVolumeMl: Double? = null,
  val glasswareAndHandling: String
)

/**
 * Expected theoretical and realistic lab yields for a reaction product.
 */
data class LabProductYieldEstimate(
  val formula: String,
  val name: String,
  val coefficient: Int,
  val molecularMass: Double,
  val theoreticalMoles: Double,
  val theoreticalGrams: Double,
  val realisticYield85PctGrams: Double,
  val realisticYield95PctGrams: Double,
  val isPrimaryDesiredProduct: Boolean
)

/**
 * Complete actionable laboratory experiment plan with suggested stoichiometric ratios,
 * exact bench masses, safety guidelines, and green chemistry metrics.
 */
data class LabExperimentPlan(
  val reaction: ChemicalReactionDefinition,
  val targetBasis: TargetPlanningBasis,
  val targetEntityFormula: String,
  val targetQuantity: Double,
  val scaleExtentMoles: Double,
  val molarRatios: StoichiometricMolarRatio,
  val massRatios: StoichiometricMassRatio,
  val reagents: List<LabReagentRequirement>,
  val products: List<LabProductYieldEstimate>,
  val atomEconomyPercent: Double,
  val environmentalFactorE: Double,
  val limitingReagentFormula: String,
  val safetyAndPrecautions: List<String>,
  val stepByStepProcedure: List<String>
)
