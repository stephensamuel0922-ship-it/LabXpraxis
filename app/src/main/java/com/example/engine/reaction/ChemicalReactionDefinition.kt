package com.example.engine.reaction

import kotlin.math.abs

/**
 * Reaction classification type.
 */
enum class ReactionType(val displayName: String) {
  SYNTHESIS("Synthesis / Combination"),
  DECOMPOSITION("Thermal / Catalytic Decomposition"),
  SINGLE_REPLACEMENT("Single Displacement / Redox"),
  DOUBLE_REPLACEMENT_PRECIPITATION("Double Replacement / Precipitation"),
  NEUTRALIZATION("Acid-Base Neutralization"),
  COMBUSTION("Exothermic Hydrocarbon Combustion"),
  REDOX("Oxidation-Reduction")
}

/**
 * Complete immutable definition of a balanced chemical reaction.
 */
data class ChemicalReactionDefinition(
  val id: String,
  val title: String,
  val type: ReactionType,
  val reactants: List<ReactionSpecies>,
  val products: List<ReactionSpecies>,
  val enthalpyDeltaHKj: Double = -50.0, // kJ/mol (negative = exothermic, positive = endothermic)
  val activationEnergyEaKj: Double = 60.0, // kJ/mol
  val isReversible: Boolean = true,
  val equilibriumConstantKeq298: Double = 10.0,
  val arrheniusPreExponentialA: Double = 1.0e7,
  val description: String = ""
) {

  val isExothermic: Boolean
    get() = enthalpyDeltaHKj < 0.0

  val equationString: String
    get() {
      val arrow = if (isReversible) "⇌" else "→"
      val left = reactants.joinToString(" + ") { it.formattedEquationTerm }
      val right = products.joinToString(" + ") { it.formattedEquationTerm }
      return "$left $arrow $right"
    }

  val totalReactantStoichiometricMass: Double
    get() = reactants.sumOf { it.coefficient * it.molecularMassGPerMol }

  val totalProductStoichiometricMass: Double
    get() = products.sumOf { it.coefficient * it.molecularMassGPerMol }

  /**
   * Verifies conservation of mass: total mass of reactants must match products
   * within floating point tolerance (0.05 g/mol).
   */
  fun isMassConserved(tolerance: Double = 0.05): Boolean {
    return abs(totalReactantStoichiometricMass - totalProductStoichiometricMass) <= tolerance
  }

  /**
   * Verifies that the count of each chemical element is conserved between reactants and products.
   */
  fun verifyElementBalance(): Pair<Boolean, Map<String, Pair<Int, Int>>> {
    val reactantAtoms = mutableMapOf<String, Int>()
    val productAtoms = mutableMapOf<String, Int>()

    for (species in reactants) {
      val counts = species.composition?.elementCounts ?: emptyMap()
      for ((elem, count) in counts) {
        reactantAtoms[elem] = (reactantAtoms[elem] ?: 0) + (count * species.coefficient)
      }
    }

    for (species in products) {
      val counts = species.composition?.elementCounts ?: emptyMap()
      for ((elem, count) in counts) {
        productAtoms[elem] = (productAtoms[elem] ?: 0) + (count * species.coefficient)
      }
    }

    val allElements = reactantAtoms.keys + productAtoms.keys
    val comparison = mutableMapOf<String, Pair<Int, Int>>()
    var balanced = true

    for (elem in allElements) {
      val rCount = reactantAtoms[elem] ?: 0
      val pCount = productAtoms[elem] ?: 0
      comparison[elem] = Pair(rCount, pCount)
      if (rCount != pCount) {
        balanced = false
      }
    }

    return Pair(balanced, comparison)
  }
}
