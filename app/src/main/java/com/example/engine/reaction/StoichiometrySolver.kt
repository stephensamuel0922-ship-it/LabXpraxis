package com.example.engine.reaction

import kotlin.math.round

/**
 * Results of a stoichiometric calculation for a reaction with given initial amounts.
 */
data class StoichiometryResult(
  val reaction: ChemicalReactionDefinition,
  val limitingReactant: ReactionSpecies,
  val maxExtentOfReactionMoles: Double,
  val reactantConsumption: Map<String, ReactantBalance>,
  val productYields: Map<String, ProductYield>
)

data class ReactantBalance(
  val species: ReactionSpecies,
  val initialMoles: Double,
  val initialGrams: Double,
  val consumedMoles: Double,
  val consumedGrams: Double,
  val remainingMoles: Double,
  val remainingGrams: Double,
  val isLimiting: Boolean
)

data class ProductYield(
  val species: ReactionSpecies,
  val theoreticalMoles: Double,
  val theoreticalGrams: Double
)

object StoichiometrySolver {

  /**
   * Calculates limiting reactant, theoretical yields, and unreacted excess quantities
   * given initial reactant amounts (mapped by formula or species index).
   *
   * @param reaction The reaction definition.
   * @param reactantMoles Initial moles for each reactant mapped by formula.
   */
  fun solveFromMoles(
    reaction: ChemicalReactionDefinition,
    reactantMoles: Map<String, Double>
  ): StoichiometryResult {
    require(reaction.reactants.isNotEmpty()) { "Reaction must have reactants" }

    // Determine limiting reactant based on n_i / nu_i
    var minExtent = Double.MAX_VALUE
    var limitingSpecies = reaction.reactants.first()

    for (species in reaction.reactants) {
      val initialN = reactantMoles[species.formula] ?: 0.0
      val extent = initialN / species.coefficient
      if (extent < minExtent) {
        minExtent = extent
        limitingSpecies = species
      }
    }

    val maxExtent = if (minExtent < Double.MAX_VALUE) minExtent else 0.0

    // Compute consumption and remaining for each reactant
    val reactantMap = mutableMapOf<String, ReactantBalance>()
    for (species in reaction.reactants) {
      val initialN = reactantMoles[species.formula] ?: 0.0
      val consumedN = maxExtent * species.coefficient
      val remainingN = (initialN - consumedN).coerceAtLeast(0.0)

      reactantMap[species.formula] = ReactantBalance(
        species = species,
        initialMoles = roundToDigits(initialN, 5),
        initialGrams = roundToDigits(species.molesToGrams(initialN), 3),
        consumedMoles = roundToDigits(consumedN, 5),
        consumedGrams = roundToDigits(species.molesToGrams(consumedN), 3),
        remainingMoles = roundToDigits(remainingN, 5),
        remainingGrams = roundToDigits(species.molesToGrams(remainingN), 3),
        isLimiting = species.formula == limitingSpecies.formula
      )
    }

    // Compute theoretical yield for each product
    val productMap = mutableMapOf<String, ProductYield>()
    for (species in reaction.products) {
      val yieldMoles = maxExtent * species.coefficient
      val yieldGrams = species.molesToGrams(yieldMoles)

      productMap[species.formula] = ProductYield(
        species = species,
        theoreticalMoles = roundToDigits(yieldMoles, 5),
        theoreticalGrams = roundToDigits(yieldGrams, 3)
      )
    }

    return StoichiometryResult(
      reaction = reaction,
      limitingReactant = limitingSpecies,
      maxExtentOfReactionMoles = roundToDigits(maxExtent, 5),
      reactantConsumption = reactantMap,
      productYields = productMap
    )
  }

  /**
   * Solves stoichiometry from initial reactant masses in grams.
   */
  fun solveFromMass(
    reaction: ChemicalReactionDefinition,
    reactantGrams: Map<String, Double>
  ): StoichiometryResult {
    val molesMap = mutableMapOf<String, Double>()
    for (species in reaction.reactants) {
      val grams = reactantGrams[species.formula] ?: 0.0
      molesMap[species.formula] = species.gramsToMoles(grams)
    }
    return solveFromMoles(reaction, molesMap)
  }

  /**
   * Calculates percent yield: (actualGrams / theoreticalGrams) * 100%.
   */
  fun calculatePercentYield(actualGrams: Double, theoreticalGrams: Double): Double {
    if (theoreticalGrams <= 0.0) return 0.0
    val pct = (actualGrams / theoreticalGrams) * 100.0
    return roundToDigits(pct, 2)
  }

  private fun roundToDigits(value: Double, digits: Int): Double {
    val factor = Math.pow(10.0, digits.toDouble())
    return round(value * factor) / factor
  }
}
