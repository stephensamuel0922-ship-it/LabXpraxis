package com.example.engine.reaction

import androidx.compose.ui.graphics.Color
import com.example.engine.model.SubstancePhase
import com.example.engine.molecular.MolecularMassCalculator
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.round

/**
 * High-precision simulation engine for chemical reaction stoichiometry and laboratory recipe planning.
 * Computes stoichiometric molar and mass ratios, suggests exact bench-scale measurement recipes,
 * calculates green chemistry atom economy metrics, and parses custom reaction equations.
 */
object LabStoichiometryEngine {

  /**
   * Calculates the theoretical molar and mass ratios for any balanced chemical reaction.
   */
  fun calculateStoichiometricRatios(reaction: ChemicalReactionDefinition): Pair<StoichiometricMolarRatio, StoichiometricMassRatio> {
    require(reaction.reactants.isNotEmpty()) { "Reaction must have reactants" }
    require(reaction.products.isNotEmpty()) { "Reaction must have products" }

    // 1. Molar Ratios
    val reactantMolesMap = reaction.reactants.associate { it.formula to it.coefficient }
    val productMolesMap = reaction.products.associate { it.formula to it.coefficient }

    val minCoeff = (reaction.reactants.map { it.coefficient } + reaction.products.map { it.coefficient }).minOrNull() ?: 1
    val normalizedRatios = (reaction.reactants + reaction.products).associate {
      it.formula to roundToDigits(it.coefficient.toDouble() / minCoeff, 2)
    }

    val reactantRatioStr = reaction.reactants.joinToString(" : ") { "${it.coefficient} mol ${it.formula}" }
    val productRatioStr = reaction.products.joinToString(" : ") { "${it.coefficient} mol ${it.formula}" }
    val molarRatioString = "$reactantRatioStr → $productRatioStr"

    val molarRatios = StoichiometricMolarRatio(
      simplifiedRatioString = molarRatioString,
      reactantMolesPerEq = reactantMolesMap,
      productMolesPerEq = productMolesMap,
      normalizedMolarRatios = normalizedRatios
    )

    // 2. Mass Ratios per stoichiometric equivalent (1 mol reaction extent)
    val massPerEq = mutableMapOf<String, Double>()
    var totalReactantMass = 0.0
    var totalProductMass = 0.0

    for (r in reaction.reactants) {
      val mass = r.coefficient * r.molecularMassGPerMol
      massPerEq[r.formula] = roundToDigits(mass, 3)
      totalReactantMass += mass
    }

    for (p in reaction.products) {
      val mass = p.coefficient * p.molecularMassGPerMol
      massPerEq[p.formula] = roundToDigits(mass, 3)
      totalProductMass += mass
    }

    val reactantMassFractions = mutableMapOf<String, Double>()
    for (r in reaction.reactants) {
      val mass = massPerEq[r.formula] ?: 0.0
      val fraction = if (totalReactantMass > 0) (mass / totalReactantMass) * 100.0 else 0.0
      reactantMassFractions[r.formula] = roundToDigits(fraction, 2)
    }

    val isConserved = abs(totalReactantMass - totalProductMass) <= 0.08

    val reactantMassStr = reaction.reactants.joinToString(" : ") {
      "${massPerEq[it.formula]} g ${it.formula} (${reactantMassFractions[it.formula]}%)"
    }
    val productMassStr = reaction.products.joinToString(" : ") {
      "${massPerEq[it.formula]} g ${it.formula}"
    }
    val formattedMassStr = "$reactantMassStr → $productMassStr"

    val massRatios = StoichiometricMassRatio(
      massGramsPerEquivalent = massPerEq,
      reactantMassFractions = reactantMassFractions,
      totalReactantMassGrams = roundToDigits(totalReactantMass, 3),
      totalProductMassGrams = roundToDigits(totalProductMass, 3),
      isMassConserved = isConserved,
      formattedMassRatioString = formattedMassStr
    )

    return Pair(molarRatios, massRatios)
  }

  /**
   * Generates a complete, actionable laboratory experiment plan suggesting exact reagent masses,
   * buffer tolerances, expected yields, and procedure guidelines.
   */
  fun planExperiment(
    reaction: ChemicalReactionDefinition,
    targetBasis: TargetPlanningBasis = TargetPlanningBasis.PRODUCT_YIELD_MASS,
    targetEntityFormula: String = reaction.products.firstOrNull()?.formula ?: "",
    targetQuantity: Double = 5.0, // grams or moles
    excessPercentNonLimiting: Double = 0.0, // e.g. 5.0% excess
    desiredProductFormula: String = reaction.products.firstOrNull()?.formula ?: ""
  ): LabExperimentPlan {
    val (molarRatios, massRatios) = calculateStoichiometricRatios(reaction)

    // Calculate reaction extent (scale in moles of equivalent reaction)
    val extentMoles: Double = when (targetBasis) {
      TargetPlanningBasis.PRODUCT_YIELD_MASS -> {
        val product = reaction.products.find { it.formula == targetEntityFormula } ?: reaction.products.first()
        val targetMassGrams = max(0.001, targetQuantity)
        val targetMoles = targetMassGrams / product.molecularMassGPerMol
        targetMoles / product.coefficient
      }
      TargetPlanningBasis.REACTANT_INPUT_MASS -> {
        val reactant = reaction.reactants.find { it.formula == targetEntityFormula } ?: reaction.reactants.first()
        val inputMassGrams = max(0.001, targetQuantity)
        val inputMoles = inputMassGrams / reactant.molecularMassGPerMol
        inputMoles / reactant.coefficient
      }
      TargetPlanningBasis.SCALE_FACTOR -> {
        max(0.0001, targetQuantity)
      }
    }

    // Determine limiting reagent formula
    val limitingFormula = when (targetBasis) {
      TargetPlanningBasis.REACTANT_INPUT_MASS -> targetEntityFormula
      else -> reaction.reactants.first().formula
    }

    // Generate reagent requirements
    val reagents = reaction.reactants.map { reactant ->
      val isLimiting = (reactant.formula == limitingFormula)
      val stoichMoles = reactant.coefficient * extentMoles
      val stoichGrams = stoichMoles * reactant.molecularMassGPerMol

      val excessPct = if (isLimiting) 0.0 else excessPercentNonLimiting
      val dispenseGrams = stoichGrams * (1.0 + (excessPct / 100.0))
      val dispenseMoles = dispenseGrams / reactant.molecularMassGPerMol

      // Suggest convenient laboratory aqueous solution parameters if aqueous
      val (solutionMolarity, solutionVolumeMl) = if (reactant.phase == SubstancePhase.AQUEOUS) {
        val targetM = when {
          dispenseMoles < 0.05 -> 0.1
          dispenseMoles < 0.2 -> 0.5
          dispenseMoles < 1.0 -> 1.0
          else -> 2.0
        }
        val volumeMl = (dispenseMoles / targetM) * 1000.0
        Pair(targetM, roundToDigits(volumeMl, 1))
      } else Pair(null, null)

      val handling = when (reactant.phase) {
        SubstancePhase.SOLID -> "Weigh on an analytical balance (±0.001 g) in a tared, dry weighing boat or dish."
        SubstancePhase.AQUEOUS -> "Dispense ${solutionVolumeMl ?: 50.0} mL of ${solutionMolarity ?: 1.0} M stock solution using a volumetric pipette or graduated cylinder."
        SubstancePhase.LIQUID -> "Measure liquid volume using a precision graduated pipette or burette under proper ventilation."
        SubstancePhase.GAS -> "Deliver gas at 1.0 atm via calibrated mass flow controller or eudiometer gas tube."
      }

      LabReagentRequirement(
        formula = reactant.formula,
        name = reactant.name,
        coefficient = reactant.coefficient,
        molecularMass = roundToDigits(reactant.molecularMassGPerMol, 3),
        stoichiometricMoles = roundToDigits(stoichMoles, 5),
        stoichiometricGrams = roundToDigits(stoichGrams, 3),
        excessPercentage = excessPct,
        recommendedDispenseGrams = roundToDigits(dispenseGrams, 3),
        recommendedDispenseMoles = roundToDigits(dispenseMoles, 5),
        isLimitingReagent = isLimiting,
        recommendedSolutionMolarity = solutionMolarity,
        recommendedSolutionVolumeMl = solutionVolumeMl,
        glasswareAndHandling = handling
      )
    }

    // Generate product yields
    val products = reaction.products.map { product ->
      val theoreticalMoles = product.coefficient * extentMoles
      val theoreticalGrams = theoreticalMoles * product.molecularMassGPerMol
      val realistic85 = theoreticalGrams * 0.85
      val realistic95 = theoreticalGrams * 0.95

      LabProductYieldEstimate(
        formula = product.formula,
        name = product.name,
        coefficient = product.coefficient,
        molecularMass = roundToDigits(product.molecularMassGPerMol, 3),
        theoreticalMoles = roundToDigits(theoreticalMoles, 5),
        theoreticalGrams = roundToDigits(theoreticalGrams, 3),
        realisticYield85PctGrams = roundToDigits(realistic85, 3),
        realisticYield95PctGrams = roundToDigits(realistic95, 3),
        isPrimaryDesiredProduct = product.formula == desiredProductFormula
      )
    }

    // Atom Economy & Environmental Factor (E-factor)
    val primaryProduct = reaction.products.find { it.formula == desiredProductFormula } ?: reaction.products.first()
    val totalReactantEqMass = reaction.reactants.sumOf { it.coefficient * it.molecularMassGPerMol }
    val desiredProductEqMass = primaryProduct.coefficient * primaryProduct.molecularMassGPerMol

    val atomEconomy = if (totalReactantEqMass > 0) (desiredProductEqMass / totalReactantEqMass) * 100.0 else 100.0
    val totalReagentMassUsed = reagents.sumOf { it.recommendedDispenseGrams }
    val theoreticalDesiredGrams = products.find { it.formula == desiredProductFormula }?.theoreticalGrams ?: 1.0
    val eFactor = if (theoreticalDesiredGrams > 0) (totalReagentMassUsed - theoreticalDesiredGrams) / theoreticalDesiredGrams else 0.0

    // Safety guidelines & Step-by-Step Procedure
    val safetyList = mutableListOf(
      "Wear mandatory personal protective equipment: safety splash goggles, nitrile gloves, and chemical-resistant lab coat.",
      "Inspect all glassware for micro-cracks or etching before assembling the reaction apparatus."
    )
    if (reaction.isExothermic) {
      safetyList.add("EXOTHERMIC THERMAL HAZARD: Reaction releases enthalpy (ΔH = ${reaction.enthalpyDeltaHKj} kJ/mol). Add reagents slowly and have an ice-water quenching bath accessible.")
    }
    if (reaction.products.any { it.phase == SubstancePhase.GAS }) {
      safetyList.add("PRESSURE / GAS EVOLUTION: Rapid gas effervescence expected. Ensure reaction vessel is properly vented and conduct reaction in a certified chemical fume hood.")
    }
    if (reaction.products.any { it.phase == SubstancePhase.SOLID }) {
      safetyList.add("PRECIPITATE FORMATION: Solid precipitate will nucleate. Prepare vacuum Buchner filtration with fine analytical filter paper for quantitative isolation.")
    }

    val procedure = listOf(
      "1. Equipment Setup: Clean and dry reaction flask, magnetic stir plate, thermometer probe, and analytical balance.",
      "2. Limiting Reagent Measurement: Accurately weigh ${reagents.firstOrNull { it.isLimitingReagent }?.recommendedDispenseGrams ?: 0.0} g of limiting reactant (${limitingFormula}). Record tare and final weight.",
      "3. Co-Reagent Preparation: Measure stoichiometric co-reactants strictly according to the suggested molar ratio (${molarRatios.simplifiedRatioString}).",
      "4. Reaction Mixing: Introduce limiting reagent into the vessel, initiate stirring, and introduce secondary reactants smoothly while monitoring temperature.",
      "5. Conversion & Completion: Allow reaction to proceed until bubbling ceases, temperature normalizes, or precipitation reaches quantitative equilibrium.",
      "6. Product Isolation & Yield: Filter or collect product, dry to constant mass in a desiccator, and calculate experimental percent yield vs theoretical (${products.firstOrNull()?.theoreticalGrams ?: 0.0} g)."
    )

    return LabExperimentPlan(
      reaction = reaction,
      targetBasis = targetBasis,
      targetEntityFormula = targetEntityFormula,
      targetQuantity = roundToDigits(targetQuantity, 3),
      scaleExtentMoles = roundToDigits(extentMoles, 5),
      molarRatios = molarRatios,
      massRatios = massRatios,
      reagents = reagents,
      products = products,
      atomEconomyPercent = roundToDigits(atomEconomy, 2),
      environmentalFactorE = roundToDigits(eFactor, 2),
      limitingReagentFormula = limitingFormula,
      safetyAndPrecautions = safetyList,
      stepByStepProcedure = procedure
    )
  }

  /**
   * Parses free-form user chemical equations (e.g. "2 H2 + O2 -> 2 H2O" or "CaCO3 + 2 HCl -> CaCl2 + H2O + CO2"),
   * computes molecular masses for all species, validates element conservation, and constructs a
   * valid [ChemicalReactionDefinition].
   */
  fun parseCustomReaction(equationString: String): Result<ChemicalReactionDefinition> {
    return try {
      val trimmed = equationString.trim()
      require(trimmed.isNotEmpty()) { "Equation string cannot be empty" }

      val separatorRegex = "\\s*(?:->|=>|⇌|→|=|-->)\\s*".toRegex()
      val parts = trimmed.split(separatorRegex)
      require(parts.size == 2) { "Equation must contain exactly one reaction arrow ('->' or '⇌')" }

      val reactantTerms = parts[0].split('+').map { it.trim() }.filter { it.isNotEmpty() }
      val productTerms = parts[1].split('+').map { it.trim() }.filter { it.isNotEmpty() }

      require(reactantTerms.isNotEmpty()) { "At least one reactant is required" }
      require(productTerms.isNotEmpty()) { "At least one product is required" }

      val reactants = reactantTerms.map { parseSpeciesTerm(it) }
      val products = productTerms.map { parseSpeciesTerm(it) }

      val definition = ChemicalReactionDefinition(
        id = "custom_${System.currentTimeMillis() % 10000}",
        title = "Custom: ${reactants.joinToString(" + ") { it.formula }} → ${products.joinToString(" + ") { it.formula }}",
        type = ReactionType.SYNTHESIS,
        reactants = reactants,
        products = products,
        enthalpyDeltaHKj = -45.0,
        activationEnergyEaKj = 40.0,
        isReversible = trimmed.contains("⇌") || trimmed.contains("="),
        description = "User-defined custom laboratory reaction parsed by the simulation engine."
      )

      val (isBalanced, comparison) = definition.verifyElementBalance()
      if (!isBalanced) {
        val imbalanceDetails = comparison.filter { it.value.first != it.value.second }
          .map { "${it.key}: ${it.value.first} (reactants) vs ${it.value.second} (products)" }
          .joinToString(", ")
        return Result.failure(IllegalArgumentException("Chemical equation is not element-balanced! Imbalance in: $imbalanceDetails"))
      }

      Result.success(definition)
    } catch (e: Exception) {
      Result.failure(e)
    }
  }

  private fun parseSpeciesTerm(term: String): ReactionSpecies {
    val clean = term.trim()
    // Match optional coefficient (e.g. "2 H2O" or "3Ca(OH)2" or "H2SO4(aq)")
    val termRegex = "^(\\d+)?\\s*([A-Za-z0-9()\\[\\]{}*·•.]+)(?:\\s*\\(([a-zA-Z]+)\\))?$".toRegex()
    val match = termRegex.find(clean) ?: throw IllegalArgumentException("Cannot parse species term '$clean'")

    val coeff = match.groupValues[1].toIntOrNull() ?: 1
    val formula = match.groupValues[2]
    val phaseStr = match.groupValues[3].lowercase()

    val phase = when (phaseStr) {
      "s", "solid" -> SubstancePhase.SOLID
      "l", "liquid" -> SubstancePhase.LIQUID
      "g", "gas" -> SubstancePhase.GAS
      "aq", "aqueous" -> SubstancePhase.AQUEOUS
      else -> deduceDefaultPhase(formula)
    }

    val composition = MolecularMassCalculator.calculate(formula)
    return ReactionSpecies(
      formula = formula,
      name = formula,
      coefficient = coeff,
      phase = phase,
      color = Color.Transparent,
      molecularMassGPerMol = composition.molecularMassGPerMol,
      composition = composition
    )
  }

  private fun deduceDefaultPhase(formula: String): SubstancePhase {
    val upper = formula.uppercase()
    return when {
      upper in listOf("O2", "H2", "N2", "CO2", "CO", "CH4", "NH3", "CL2", "NO2", "SO2") -> SubstancePhase.GAS
      upper in listOf("H2O") -> SubstancePhase.LIQUID
      upper.startsWith("HCL") || upper.startsWith("HNO3") || upper.startsWith("H2SO4") || upper.startsWith("NAOH") || upper.startsWith("KOH") -> SubstancePhase.AQUEOUS
      else -> SubstancePhase.SOLID
    }
  }

  private fun roundToDigits(value: Double, digits: Int): Double {
    val factor = Math.pow(10.0, digits.toDouble())
    return round(value * factor) / factor
  }
}
