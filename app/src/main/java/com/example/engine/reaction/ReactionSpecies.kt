package com.example.engine.reaction

import androidx.compose.ui.graphics.Color
import com.example.engine.model.SubstancePhase
import com.example.engine.molecular.MolecularComposition
import com.example.engine.molecular.MolecularMassCalculator

/**
 * An individual chemical species participating in a chemical reaction.
 * Stoichiometric coefficient, molecular mass, and elemental composition are tracked.
 */
data class ReactionSpecies(
  val formula: String,
  val name: String,
  val coefficient: Int = 1,
  val phase: SubstancePhase = SubstancePhase.AQUEOUS,
  val color: Color = Color.Transparent,
  val molecularMassGPerMol: Double = MolecularMassCalculator.calculateOrNull(formula)?.molecularMassGPerMol ?: 18.0,
  val composition: MolecularComposition? = MolecularMassCalculator.calculateOrNull(formula)
) {
  val phaseSuffix: String
    get() = when (phase) {
      SubstancePhase.SOLID -> "(s)"
      SubstancePhase.LIQUID -> "(l)"
      SubstancePhase.GAS -> "(g)"
      SubstancePhase.AQUEOUS -> "(aq)"
    }

  val formattedEquationTerm: String
    get() = if (coefficient > 1) "$coefficient $formula$phaseSuffix" else "$formula$phaseSuffix"

  /**
   * Converts mass in grams to moles.
   */
  fun gramsToMoles(grams: Double): Double {
    require(molecularMassGPerMol > 0) { "Molecular mass must be positive" }
    return grams / molecularMassGPerMol
  }

  /**
   * Converts moles to mass in grams.
   */
  fun molesToGrams(moles: Double): Double {
    return moles * molecularMassGPerMol
  }
}
