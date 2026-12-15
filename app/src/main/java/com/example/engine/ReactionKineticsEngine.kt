package com.example.engine

import androidx.compose.ui.graphics.Color
import com.example.engine.model.CompoundPhaseProperties
import com.example.engine.model.ExcessReactantInfo
import com.example.engine.model.KineticsParameters
import com.example.engine.model.MolarRatioAnalysis
import com.example.engine.model.MolarRatioPair
import com.example.engine.model.PhaseChangeEvent
import com.example.engine.model.PhaseTransitionType
import com.example.engine.model.ReactionSubstance
import com.example.engine.model.SubstancePhase
import com.example.engine.model.SubstanceRole
import java.util.Locale
import kotlin.math.exp
import kotlin.math.ln
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.sqrt

/**
 * Reaction Kinetics Simulation Engine.
 *
 * Provides:
 * 1. Stoichiometric molar ratio analysis (limiting reactant determination, excess reagent tracking, theoretical yields).
 * 2. Temperature and pressure dependent thermodynamic phase change evaluation for common chemical compounds
 *    (Clausius-Clapeyron dynamic boiling points, Clapeyron melting points, sublimation, and precipitation).
 * 3. Numerical kinetics rate evaluations (Arrhenius rate laws, collision frequency pressure-temperature scaling).
 */
object ReactionKineticsEngine {

  const val GAS_CONSTANT_R = 8.31446261815324 // J / (mol * K)
  const val STANDARD_PRESSURE_ATM = 1.0
  const val STANDARD_TEMPERATURE_KELVIN = 298.15 // 25.0 °C

  /**
   * Thermodynamic reference database of common chemical compounds and salts.
   */
  private val COMPOUND_REGISTRY = mapOf(
    // Water
    "h2o" to CompoundPhaseProperties(
      compoundId = "h2o",
      formula = "H₂O",
      name = "Water",
      molarMassGPerMol = 18.015,
      normalMeltingPointK = 273.15,
      normalBoilingPointK = 373.15,
      enthalpyOfFusionJPerMol = 6010.0,
      enthalpyOfVaporizationJPerMol = 40660.0,
      criticalTemperatureK = 647.1,
      criticalPressureAtm = 217.75,
      standardStatePhase = SubstancePhase.LIQUID
    ),
    // Ammonia
    "nh3" to CompoundPhaseProperties(
      compoundId = "nh3",
      formula = "NH₃",
      name = "Ammonia",
      molarMassGPerMol = 17.031,
      normalMeltingPointK = 195.42,
      normalBoilingPointK = 239.82,
      enthalpyOfFusionJPerMol = 5660.0,
      enthalpyOfVaporizationJPerMol = 23350.0,
      criticalTemperatureK = 405.5,
      criticalPressureAtm = 111.3,
      standardStatePhase = SubstancePhase.GAS
    ),
    // Nitrogen Dioxide
    "no2" to CompoundPhaseProperties(
      compoundId = "no2",
      formula = "NO₂",
      name = "Nitrogen Dioxide",
      molarMassGPerMol = 46.0055,
      normalMeltingPointK = 261.9,
      normalBoilingPointK = 294.3,
      enthalpyOfFusionJPerMol = 14600.0,
      enthalpyOfVaporizationJPerMol = 38100.0,
      criticalTemperatureK = 431.0,
      criticalPressureAtm = 100.0,
      standardStatePhase = SubstancePhase.GAS
    ),
    // Dinitrogen Tetroxide
    "n2o4" to CompoundPhaseProperties(
      compoundId = "n2o4",
      formula = "N₂O₄",
      name = "Dinitrogen Tetroxide",
      molarMassGPerMol = 92.011,
      normalMeltingPointK = 261.9,
      normalBoilingPointK = 294.3,
      enthalpyOfFusionJPerMol = 14600.0,
      enthalpyOfVaporizationJPerMol = 38100.0,
      standardStatePhase = SubstancePhase.GAS
    ),
    // Carbon Dioxide (Sublimation dominant at 1 atm)
    "co2" to CompoundPhaseProperties(
      compoundId = "co2",
      formula = "CO₂",
      name = "Carbon Dioxide",
      molarMassGPerMol = 44.01,
      normalMeltingPointK = 216.58, // Triple point at 5.11 atm
      normalBoilingPointK = 216.58,
      enthalpyOfSublimationJPerMol = 25200.0,
      isSublimationDominantAt1Atm = true,
      sublimationPointK = 194.65, // -78.5 °C at 1 atm
      criticalTemperatureK = 304.13,
      criticalPressureAtm = 72.8,
      standardStatePhase = SubstancePhase.GAS
    ),
    // Oxygen Gas
    "o2" to CompoundPhaseProperties(
      compoundId = "o2",
      formula = "O₂",
      name = "Oxygen Gas",
      molarMassGPerMol = 31.999,
      normalMeltingPointK = 54.36,
      normalBoilingPointK = 90.20,
      enthalpyOfFusionJPerMol = 440.0,
      enthalpyOfVaporizationJPerMol = 6820.0,
      standardStatePhase = SubstancePhase.GAS
    ),
    // Hydrogen Gas
    "h2" to CompoundPhaseProperties(
      compoundId = "h2",
      formula = "H₂",
      name = "Hydrogen Gas",
      molarMassGPerMol = 2.016,
      normalMeltingPointK = 13.99,
      normalBoilingPointK = 20.27,
      enthalpyOfFusionJPerMol = 117.0,
      enthalpyOfVaporizationJPerMol = 904.0,
      standardStatePhase = SubstancePhase.GAS
    ),
    // Nitrogen Gas
    "n2" to CompoundPhaseProperties(
      compoundId = "n2",
      formula = "N₂",
      name = "Nitrogen Gas",
      molarMassGPerMol = 28.0134,
      normalMeltingPointK = 63.15,
      normalBoilingPointK = 77.36,
      enthalpyOfFusionJPerMol = 720.0,
      enthalpyOfVaporizationJPerMol = 5560.0,
      standardStatePhase = SubstancePhase.GAS
    ),
    // Hydrogen Peroxide
    "h2o2" to CompoundPhaseProperties(
      compoundId = "h2o2",
      formula = "H₂O₂",
      name = "Hydrogen Peroxide",
      molarMassGPerMol = 34.0147,
      normalMeltingPointK = 272.72,
      normalBoilingPointK = 423.35,
      enthalpyOfFusionJPerMol = 12500.0,
      enthalpyOfVaporizationJPerMol = 51600.0,
      standardStatePhase = SubstancePhase.LIQUID
    ),
    // Ethanol
    "c2h5oh" to CompoundPhaseProperties(
      compoundId = "c2h5oh",
      formula = "C₂H₅OH",
      name = "Ethanol",
      molarMassGPerMol = 46.069,
      normalMeltingPointK = 159.05,
      normalBoilingPointK = 351.39, // 78.24 °C
      enthalpyOfFusionJPerMol = 4900.0,
      enthalpyOfVaporizationJPerMol = 38560.0,
      criticalTemperatureK = 514.0,
      criticalPressureAtm = 62.2,
      standardStatePhase = SubstancePhase.LIQUID
    ),
    // Acetic Acid
    "ch3cooh" to CompoundPhaseProperties(
      compoundId = "ch3cooh",
      formula = "CH₃COOH",
      name = "Acetic Acid",
      molarMassGPerMol = 60.052,
      normalMeltingPointK = 289.8,  // 16.6 °C (glacial)
      normalBoilingPointK = 391.2,  // 118.0 °C
      enthalpyOfFusionJPerMol = 11700.0,
      enthalpyOfVaporizationJPerMol = 23700.0,
      standardStatePhase = SubstancePhase.LIQUID
    ),
    // Ethyl Acetate
    "ch3cooc2h5" to CompoundPhaseProperties(
      compoundId = "ch3cooc2h5",
      formula = "CH₃COOC₂H₅",
      name = "Ethyl Acetate",
      molarMassGPerMol = 88.11,
      normalMeltingPointK = 189.6,  // -83.6 °C
      normalBoilingPointK = 350.25, // 77.1 °C
      enthalpyOfFusionJPerMol = 10480.0,
      enthalpyOfVaporizationJPerMol = 31940.0,
      standardStatePhase = SubstancePhase.LIQUID
    ),
    // Hydrogen Chloride
    "hcl" to CompoundPhaseProperties(
      compoundId = "hcl",
      formula = "HCl",
      name = "Hydrogen Chloride",
      molarMassGPerMol = 36.46,
      normalMeltingPointK = 158.95,
      normalBoilingPointK = 188.1,
      enthalpyOfVaporizationJPerMol = 16150.0,
      standardStatePhase = SubstancePhase.GAS
    ),
    // Iodine (Solid that sublimes significantly at room temp)
    "i2" to CompoundPhaseProperties(
      compoundId = "i2",
      formula = "I₂",
      name = "Iodine",
      molarMassGPerMol = 253.8,
      normalMeltingPointK = 386.85, // 113.7 °C
      normalBoilingPointK = 457.4,  // 184.3 °C
      enthalpyOfFusionJPerMol = 15520.0,
      enthalpyOfVaporizationJPerMol = 41570.0,
      enthalpyOfSublimationJPerMol = 62400.0,
      sublimationPointK = 350.0,
      standardStatePhase = SubstancePhase.SOLID
    ),
    // Lead(II) Iodide (Golden precipitate)
    "pbi2" to CompoundPhaseProperties(
      compoundId = "pbi2",
      formula = "PbI₂",
      name = "Lead(II) Iodide",
      molarMassGPerMol = 461.01,
      normalMeltingPointK = 685.0,
      normalBoilingPointK = 1227.0,
      solubilityProductKsp298 = 7.1e-9,
      standardStatePhase = SubstancePhase.SOLID
    ),
    // Silver Chloride (Curdy white precipitate)
    "agcl" to CompoundPhaseProperties(
      compoundId = "agcl",
      formula = "AgCl",
      name = "Silver Chloride",
      molarMassGPerMol = 143.32,
      normalMeltingPointK = 728.15,
      normalBoilingPointK = 1820.0,
      solubilityProductKsp298 = 1.77e-10,
      standardStatePhase = SubstancePhase.SOLID
    ),
    // Calcium Carbonate
    "caco3" to CompoundPhaseProperties(
      compoundId = "caco3",
      formula = "CaCO₃",
      name = "Calcium Carbonate",
      molarMassGPerMol = 100.09,
      normalMeltingPointK = 1612.0,
      normalBoilingPointK = 1612.0,
      solubilityProductKsp298 = 3.36e-9,
      standardStatePhase = SubstancePhase.SOLID
    ),
    // Sodium Chloride
    "nacl" to CompoundPhaseProperties(
      compoundId = "nacl",
      formula = "NaCl",
      name = "Sodium Chloride",
      molarMassGPerMol = 58.44,
      normalMeltingPointK = 1074.15,
      normalBoilingPointK = 1738.0,
      standardStatePhase = SubstancePhase.SOLID
    ),
    // Potassium Iodide
    "ki" to CompoundPhaseProperties(
      compoundId = "ki",
      formula = "KI",
      name = "Potassium Iodide",
      molarMassGPerMol = 166.0,
      normalMeltingPointK = 954.15,
      normalBoilingPointK = 1603.0,
      standardStatePhase = SubstancePhase.SOLID
    ),
    // Potassium Nitrate
    "kno3" to CompoundPhaseProperties(
      compoundId = "kno3",
      formula = "KNO₃",
      name = "Potassium Nitrate",
      molarMassGPerMol = 101.1,
      normalMeltingPointK = 607.15,
      normalBoilingPointK = 673.0,
      standardStatePhase = SubstancePhase.SOLID
    ),
    // Manganese Dioxide (Catalyst)
    "mno2" to CompoundPhaseProperties(
      compoundId = "mno2",
      formula = "MnO₂",
      name = "Manganese Dioxide",
      molarMassGPerMol = 86.94,
      normalMeltingPointK = 808.0,
      normalBoilingPointK = 808.0,
      standardStatePhase = SubstancePhase.SOLID
    )
  )

  /**
   * Resolves compound thermodynamic properties from ID, name, or formula string.
   */
  fun getCompoundProperties(identifier: String): CompoundPhaseProperties {
    val key = normalizeCompoundKey(identifier)
    return COMPOUND_REGISTRY[key] ?: CompoundPhaseProperties(
      compoundId = key,
      formula = identifier,
      name = identifier,
      molarMassGPerMol = 40.0,
      normalMeltingPointK = 273.15,
      normalBoilingPointK = 373.15,
      standardStatePhase = SubstancePhase.LIQUID
    )
  }

  private fun normalizeCompoundKey(raw: String): String {
    val clean = raw.lowercase(Locale.ROOT)
      .replace("₂", "2")
      .replace("₃", "3")
      .replace("₄", "4")
      .replace("₅", "5")
      .replace(" ", "_")
      .replace("-", "_")
      .replace("(", "")
      .replace(")", "")
      .replace("[", "")
      .replace("]", "")

    return when {
      clean.contains("water") || clean == "h2o" -> "h2o"
      clean.contains("ammonia") || clean == "nh3" -> "nh3"
      clean.contains("oxygen") || clean == "o2" -> "o2"
      clean.contains("hydrogen") && !clean.contains("peroxide") && !clean.contains("chloride") || clean == "h2" -> "h2"
      clean.contains("nitrogen_dioxide") || clean == "no2" -> "no2"
      clean.contains("dinitrogen") || clean == "n2o4" -> "n2o4"
      clean.contains("nitrogen") || clean == "n2" -> "n2"
      clean.contains("carbon_dioxide") || clean == "co2" -> "co2"
      clean.contains("peroxide") || clean == "h2o2" -> "h2o2"
      clean.contains("ethanol") || clean == "etoh" || clean == "c2h5oh" -> "c2h5oh"
      clean.contains("acetic") || clean == "ch3cooh" -> "ch3cooh"
      clean.contains("ethyl_acetate") || clean == "etoac" || clean == "ch3cooc2h5" -> "ch3cooc2h5"
      clean.contains("lead") && clean.contains("iodide") || clean == "pbi2" -> "pbi2"
      clean.contains("silver") && clean.contains("chloride") || clean == "agcl" -> "agcl"
      clean.contains("calcium_carbonate") || clean == "caco3" -> "caco3"
      clean.contains("sodium_chloride") || clean == "nacl" -> "nacl"
      clean.contains("potassium_iodide") || clean == "ki" -> "ki"
      clean.contains("potassium_nitrate") || clean == "kno3" -> "kno3"
      clean.contains("manganese") || clean == "mno2" -> "mno2"
      clean.contains("hydrochloric") || clean == "hcl" -> "hcl"
      clean.contains("iodine") || clean == "i2" -> "i2"
      else -> clean
    }
  }

  // =========================================================================
  // 1. MOLAR RATIOS & STOICHIOMETRIC CALCULATIONS
  // =========================================================================

  /**
   * Calculates comprehensive molar ratios, limiting reagent identification,
   * excess reactants analysis, and theoretical product yields.
   *
   * @param reactants Participating reactant substances with initial/current moles.
   * @param products Expected product substances with stoichiometric coefficients.
   * @param currentExtentMoles Extent of reaction (ξ in moles) reached so far.
   */
  fun calculateMolarRatios(
    reactants: List<ReactionSubstance>,
    products: List<ReactionSubstance> = emptyList(),
    currentExtentMoles: Double = 0.0
  ): MolarRatioAnalysis {
    val activeReactants = reactants.filter { it.role == SubstanceRole.REACTANT }
    if (activeReactants.isEmpty()) {
      return MolarRatioAnalysis(
        limitingReactantId = null,
        limitingReactantFormula = null,
        limitingReactantName = null,
        maxReactionExtentMoles = 0.0,
        summaryText = "No reactants present."
      )
    }

    // 1. Identify Limiting Reactant by computing equivalent stoichiometric moles: n_i / ν_i
    var minExtent = Double.MAX_VALUE
    var limitingSubstance: ReactionSubstance? = null

    for (r in activeReactants) {
      val coeff = r.stoichiometricCoefficient.coerceAtLeast(1)
      val equivMoles = r.currentMoles / coeff
      if (equivMoles < minExtent) {
        minExtent = equivMoles
        limitingSubstance = r
      }
    }

    val maxExtentMoles = if (minExtent != Double.MAX_VALUE) max(0.0, minExtent) else 0.0
    val limitingId = limitingSubstance?.id
    val limitingFormula = limitingSubstance?.formula
    val limitingName = limitingSubstance?.name

    // 2. Compute Excess Reactants
    val excessReactants = mutableListOf<ExcessReactantInfo>()
    for (r in activeReactants) {
      if (r.id != limitingId) {
        val coeff = r.stoichiometricCoefficient.coerceAtLeast(1)
        val consumedAtLimit = maxExtentMoles * coeff
        val excessMoles = max(0.0, r.currentMoles - consumedAtLimit)
        val excessPercent = if (consumedAtLimit > 1e-7) {
          (excessMoles / consumedAtLimit) * 100.0
        } else 0.0

        excessReactants.add(
          ExcessReactantInfo(
            substanceId = r.id,
            formula = r.formula,
            name = r.name,
            initialMoles = r.currentMoles,
            consumedMolesAtLimit = consumedAtLimit,
            excessMolesRemaining = excessMoles,
            excessPercent = excessPercent
          )
        )
      }
    }

    // 3. Pairwise Molar Ratio Analysis (e.g. N2 : H2 = 1:3 stoichiometric vs actual)
    val molarRatioPairs = mutableListOf<MolarRatioPair>()
    for (i in 0 until activeReactants.size) {
      for (j in i + 1 until activeReactants.size) {
        val rA = activeReactants[i]
        val rB = activeReactants[j]
        val stoichRatio = rA.stoichiometricCoefficient.toDouble() / rB.stoichiometricCoefficient.coerceAtLeast(1)
        val actualRatio = if (rB.currentMoles > 1e-7) rA.currentMoles / rB.currentMoles else Double.POSITIVE_INFINITY

        val relativeDiff = (actualRatio - stoichRatio) / stoichRatio
        val statusDesc = when {
          kotlin.math.abs(relativeDiff) < 0.05 -> "Stoichiometrically Balanced (Ratio ~${formatDouble(stoichRatio, 2)})"
          actualRatio > stoichRatio -> "Excess ${rA.formula} (Feed: ${formatDouble(actualRatio, 2)}:1 vs Stoich: ${formatDouble(stoichRatio, 2)}:1)"
          else -> "Excess ${rB.formula} (Feed: ${formatDouble(actualRatio, 2)}:1 vs Stoich: ${formatDouble(stoichRatio, 2)}:1)"
        }

        molarRatioPairs.add(
          MolarRatioPair(
            reactantAFormula = rA.formula,
            reactantBFormula = rB.formula,
            reactantAId = rA.id,
            reactantBId = rB.id,
            stoichiometricRatioAtoB = stoichRatio,
            actualMoleRatioAtoB = actualRatio,
            relativeExcessReactant = if (actualRatio > stoichRatio) rA.formula else if (actualRatio < stoichRatio) rB.formula else null,
            statusDescription = statusDesc
          )
        )
      }
    }

    // 4. Theoretical Product Yields (based on limiting reactant conversion)
    val activeProducts = products.filter { it.role == SubstanceRole.PRODUCT }
    val theoreticalYieldMoles = mutableMapOf<String, Double>()
    val theoreticalYieldGrams = mutableMapOf<String, Double>()
    val actualYieldMoles = mutableMapOf<String, Double>()

    for (p in activeProducts) {
      val coeff = p.stoichiometricCoefficient.coerceAtLeast(1)
      val theoMoles = maxExtentMoles * coeff
      val theoGrams = theoMoles * p.molarMassGPerMol
      theoreticalYieldMoles[p.id] = theoMoles
      theoreticalYieldGrams[p.id] = theoGrams
      actualYieldMoles[p.id] = p.currentMoles
    }

    // 5. Current Yield / Conversion Percentage
    val primaryProduct = activeProducts.firstOrNull()
    val yieldPercent = if (primaryProduct != null) {
      val theo = theoreticalYieldMoles[primaryProduct.id] ?: 0.0
      if (theo > 1e-7) {
        ((primaryProduct.currentMoles / theo) * 100.0).coerceIn(0.0, 100.0)
      } else 0.0
    } else 0.0

    // 6. Educational summary text
    val summary = buildString {
      if (limitingFormula != null) {
        append("Limiting Reactant: $limitingFormula ($limitingName). ")
        append("Max extent: ${formatDouble(maxExtentMoles, 4)} mol. ")
      }
      if (excessReactants.isNotEmpty()) {
        val excessDetails = excessReactants.joinToString(", ") {
          "${it.formula} (+${formatDouble(it.excessMolesRemaining, 3)} mol excess, ${formatDouble(it.excessPercent, 1)}%)"
        }
        append("Excess: $excessDetails. ")
      }
      if (theoreticalYieldMoles.isNotEmpty()) {
        val theoDetails = activeProducts.joinToString(", ") { p ->
          val mol = theoreticalYieldMoles[p.id] ?: 0.0
          val g = theoreticalYieldGrams[p.id] ?: 0.0
          "${p.formula}: ${formatDouble(mol, 3)} mol (${formatDouble(g, 2)} g)"
        }
        append("Theoretical Yields: $theoDetails.")
      }
    }

    return MolarRatioAnalysis(
      limitingReactantId = limitingId,
      limitingReactantFormula = limitingFormula,
      limitingReactantName = limitingName,
      maxReactionExtentMoles = maxExtentMoles,
      excessReactants = excessReactants,
      molarRatioPairs = molarRatioPairs,
      theoreticalProductYieldMoles = theoreticalYieldMoles,
      theoreticalProductYieldGrams = theoreticalYieldGrams,
      actualProductYieldMoles = actualYieldMoles,
      currentYieldPercent = yieldPercent,
      summaryText = summary
    )
  }

  // =========================================================================
  // 2. THERMODYNAMIC PHASE CHANGE CALCULATIONS
  // =========================================================================

  /**
   * Calculates dynamic boiling temperature in Kelvin at a given pressure in atmospheres
   * using the integrated Clausius-Clapeyron equation:
   *
   * 1 / T_b(P) = 1 / T_b0 - (R / ΔH_vap) * ln(P / P0)
   */
  fun calculateDynamicBoilingPoint(
    compoundId: String,
    pressureAtm: Double
  ): Double {
    val props = getCompoundProperties(compoundId)
    val pSafe = pressureAtm.coerceAtLeast(0.01)
    val tb0 = props.normalBoilingPointK
    val deltaH = props.enthalpyOfVaporizationJPerMol

    if (deltaH <= 0.0 || tb0 <= 0.0) return tb0

    // Clausius-Clapeyron formula
    val invT = (1.0 / tb0) - (GAS_CONSTANT_R / deltaH) * ln(pSafe / STANDARD_PRESSURE_ATM)
    if (invT <= 1e-5) return props.criticalTemperatureK ?: 2000.0

    val calculatedTb = 1.0 / invT
    return calculatedTb.coerceIn(10.0, props.criticalTemperatureK ?: 2500.0)
  }

  /**
   * Calculates dynamic melting temperature in Kelvin at a given pressure in atmospheres
   * using Clapeyron volume expansion scaling (dT/dP ≈ 0.005 K/atm).
   */
  fun calculateDynamicMeltingPoint(
    compoundId: String,
    pressureAtm: Double
  ): Double {
    val props = getCompoundProperties(compoundId)
    val deltaP = pressureAtm - STANDARD_PRESSURE_ATM
    // Water has a negative slope (ice contracts when melting), most others positive
    val clapeyronSlopeKPerAtm = if (props.compoundId == "h2o") -0.0075 else 0.0045
    val calculatedTm = props.normalMeltingPointK + (clapeyronSlopeKPerAtm * deltaP)
    return calculatedTm.coerceAtLeast(5.0)
  }

  /**
   * Calculates saturation vapor pressure in atmospheres at a given temperature in Kelvin.
   */
  fun calculateSaturationVaporPressure(
    compoundId: String,
    temperatureK: Double
  ): Double {
    val props = getCompoundProperties(compoundId)
    val tb0 = props.normalBoilingPointK
    val deltaH = props.enthalpyOfVaporizationJPerMol
    val tempSafe = temperatureK.coerceAtLeast(10.0)

    val exponent = (-deltaH / GAS_CONSTANT_R) * ((1.0 / tempSafe) - (1.0 / tb0))
    val pAtm = STANDARD_PRESSURE_ATM * exp(exponent.coerceIn(-30.0, 30.0))
    return pAtm.coerceIn(1e-6, 500.0)
  }

  /**
   * Evaluates the physical phase of a substance under current temperature, pressure,
   * and reaction medium conditions.
   */
  fun determineSubstancePhase(
    substance: ReactionSubstance,
    temperatureK: Double,
    pressureAtm: Double,
    isAqueousSolution: Boolean = false,
    ionProductQsp: Double? = null
  ): SubstancePhase {
    val props = getCompoundProperties(substance.formula.ifEmpty { substance.id })

    // 1. Insoluble precipitate salts (e.g. PbI2, AgCl, CaCO3)
    if (props.solubilityProductKsp298 != null) {
      val kSp = props.solubilityProductKsp298
      // If ion product Qsp exceeds Ksp, or if temperature cooled below solubility threshold
      val q = ionProductQsp ?: (substance.currentConcentrationMolar * 2.0)
      if (q >= kSp) {
        return SubstancePhase.SOLID
      }
    }

    // 2. Compounds that sublime at 1 atm (e.g. CO2)
    if (props.isSublimationDominantAt1Atm && pressureAtm < (props.criticalPressureAtm ?: 5.11)) {
      val subPoint = props.sublimationPointK ?: 194.65
      return if (temperatureK >= subPoint) SubstancePhase.GAS else SubstancePhase.SOLID
    }

    // 3. Dynamic phase transition thresholds based on T and P
    val tb = calculateDynamicBoilingPoint(props.compoundId, pressureAtm)
    val tm = calculateDynamicMeltingPoint(props.compoundId, pressureAtm)

    return when {
      // High temperature beyond boiling point -> Gaseous phase
      temperatureK >= tb -> SubstancePhase.GAS

      // In aqueous solution, soluble salts (no K_sp exceeding) remain aqueous if water is liquid
      (isAqueousSolution || substance.phase == SubstancePhase.AQUEOUS) &&
          props.solubilityProductKsp298 == null &&
          temperatureK < tb && temperatureK > 273.15 -> SubstancePhase.AQUEOUS

      // Low temperature below melting point -> Solid phase
      temperatureK <= tm -> SubstancePhase.SOLID

      // Pure liquid state
      else -> {
        if (substance.role == SubstanceRole.SOLVENT || substance.phase == SubstancePhase.LIQUID) {
          SubstancePhase.LIQUID
        } else if (substance.phase == SubstancePhase.AQUEOUS) {
          SubstancePhase.AQUEOUS
        } else {
          props.standardStatePhase
        }
      }
    }
  }

  /**
   * Evaluates phase changes for a collection of substances and outputs detected transition events.
   *
   * @param substances Current reaction substances.
   * @param temperatureK Reaction vessel temperature in Kelvin.
   * @param pressureAtm Reaction vessel pressure in atmospheres.
   * @param previousPhases Map of substance ID to its previous phase.
   * @param timestampSeconds Current elapsed simulation timestamp.
   * @return Pair of updated substances and any newly generated phase change events.
   */
  fun evaluatePhaseChanges(
    substances: List<ReactionSubstance>,
    temperatureK: Double,
    pressureAtm: Double,
    previousPhases: Map<String, SubstancePhase> = emptyMap(),
    timestampSeconds: Double = 0.0
  ): Pair<List<ReactionSubstance>, List<PhaseChangeEvent>> {
    val updatedSubstances = mutableListOf<ReactionSubstance>()
    val detectedEvents = mutableListOf<PhaseChangeEvent>()

    // Determine if vessel contains liquid water solvent or aqueous solution
    val hasAqueousMedium = substances.any {
      (it.id == "h2o" || it.formula.contains("H2O") || it.formula.contains("H₂O")) ||
          (it.phase == SubstancePhase.AQUEOUS)
    }

    for (substance in substances) {
      val oldPhase = previousPhases[substance.id] ?: substance.phase
      val props = getCompoundProperties(substance.formula.ifEmpty { substance.id })
      val newPhase = determineSubstancePhase(
        substance = substance,
        temperatureK = temperatureK,
        pressureAtm = pressureAtm,
        isAqueousSolution = hasAqueousMedium
      )

      if (newPhase != oldPhase) {
        val transitionType = identifyTransitionType(oldPhase, newPhase, props.isSublimationDominantAt1Atm)
        val latentHeat = when (transitionType) {
          PhaseTransitionType.BOILING -> props.enthalpyOfVaporizationJPerMol
          PhaseTransitionType.CONDENSATION -> -props.enthalpyOfVaporizationJPerMol
          PhaseTransitionType.MELTING -> props.enthalpyOfFusionJPerMol
          PhaseTransitionType.FREEZING -> -props.enthalpyOfFusionJPerMol
          PhaseTransitionType.SUBLIMATION -> props.enthalpyOfSublimationJPerMol
          PhaseTransitionType.DEPOSITION -> -props.enthalpyOfSublimationJPerMol
          PhaseTransitionType.PRECIPITATION -> -15000.0
          PhaseTransitionType.DISSOLUTION -> 15000.0
        }

        val eventDesc = generateTransitionDescription(
          substanceName = substance.name,
          formula = substance.formula,
          transitionType = transitionType,
          temperatureK = temperatureK,
          pressureAtm = pressureAtm
        )

        detectedEvents.add(
          PhaseChangeEvent(
            timestampSeconds = timestampSeconds,
            substanceId = substance.id,
            formula = substance.formula,
            name = substance.name,
            fromPhase = oldPhase,
            toPhase = newPhase,
            transitionType = transitionType,
            transitionTemperatureK = if (newPhase == SubstancePhase.GAS) {
              calculateDynamicBoilingPoint(props.compoundId, pressureAtm)
            } else {
              calculateDynamicMeltingPoint(props.compoundId, pressureAtm)
            },
            currentTemperatureK = temperatureK,
            pressureAtm = pressureAtm,
            latentHeatJoules = latentHeat,
            description = eventDesc
          )
        )
      }

      updatedSubstances.add(substance.copy(phase = newPhase))
    }

    return Pair(updatedSubstances, detectedEvents)
  }

  private fun identifyTransitionType(
    from: SubstancePhase,
    to: SubstancePhase,
    isSublimationDominant: Boolean
  ): PhaseTransitionType {
    return when {
      from == SubstancePhase.LIQUID && to == SubstancePhase.GAS -> PhaseTransitionType.BOILING
      from == SubstancePhase.AQUEOUS && to == SubstancePhase.GAS -> PhaseTransitionType.BOILING
      from == SubstancePhase.GAS && to == SubstancePhase.LIQUID -> PhaseTransitionType.CONDENSATION
      from == SubstancePhase.LIQUID && to == SubstancePhase.SOLID -> PhaseTransitionType.FREEZING
      from == SubstancePhase.SOLID && to == SubstancePhase.LIQUID -> PhaseTransitionType.MELTING
      from == SubstancePhase.SOLID && to == SubstancePhase.GAS -> PhaseTransitionType.SUBLIMATION
      from == SubstancePhase.GAS && to == SubstancePhase.SOLID -> PhaseTransitionType.DEPOSITION
      from == SubstancePhase.AQUEOUS && to == SubstancePhase.SOLID -> PhaseTransitionType.PRECIPITATION
      from == SubstancePhase.SOLID && to == SubstancePhase.AQUEOUS -> PhaseTransitionType.DISSOLUTION
      else -> if (isSublimationDominant) PhaseTransitionType.SUBLIMATION else PhaseTransitionType.BOILING
    }
  }

  private fun generateTransitionDescription(
    substanceName: String,
    formula: String,
    transitionType: PhaseTransitionType,
    temperatureK: Double,
    pressureAtm: Double
  ): String {
    val tempC = temperatureK - 273.15
    return when (transitionType) {
      PhaseTransitionType.BOILING ->
        "$substanceName ($formula) reached its dynamic boiling threshold at ${formatDouble(temperatureK, 1)} K (${formatDouble(tempC, 1)} °C, P=${formatDouble(pressureAtm, 2)} atm). Rapid vaporization into gas phase."
      PhaseTransitionType.CONDENSATION ->
        "Gaseous $substanceName ($formula) condensed into liquid phase under elevated pressure (${formatDouble(pressureAtm, 2)} atm) and cooling (${formatDouble(tempC, 1)} °C)."
      PhaseTransitionType.FREEZING ->
        "$substanceName ($formula) solidified / crystallized below freezing point (${formatDouble(tempC, 1)} °C)."
      PhaseTransitionType.MELTING ->
        "Solid $substanceName ($formula) liquefied upon thermal absorption (${formatDouble(tempC, 1)} °C)."
      PhaseTransitionType.SUBLIMATION ->
        "Solid $substanceName ($formula) directly sublimed into gas phase at ${formatDouble(temperatureK, 1)} K."
      PhaseTransitionType.DEPOSITION ->
        "Gaseous $substanceName ($formula) desublimated into solid crystals upon surface contact."
      PhaseTransitionType.PRECIPITATION ->
        "Insoluble crystals of $substanceName ($formula) precipitated out of solution (Q_sp ≥ K_sp)."
      PhaseTransitionType.DISSOLUTION ->
        "Precipitated $substanceName ($formula) redissolved back into aqueous solution."
    }
  }

  // =========================================================================
  // 3. KINETICS RATE CONSTANTS & INTEGRATION
  // =========================================================================

  /**
   * Calculates forward and reverse rate constants using the Arrhenius rate equation
   * coupled with collision frequency pressure/temperature scaling:
   *
   * k = A * exp(-E_eff / (R * T))
   * Z = sqrt(T / T0) * (P / P0)
   */
  fun calculateRateConstants(
    kinetics: KineticsParameters,
    temperatureK: Double,
    pressureAtm: Double
  ): Triple<Double, Double, Double> {
    val tempSafe = temperatureK.coerceAtLeast(50.0)
    val pressSafe = pressureAtm.coerceAtLeast(0.01)

    // Catalyst lowers effective activation energy barrier: E_eff = E_a * (1 - efficiency)
    val effectiveEa = max(8000.0, kinetics.activationEnergyJoules * (1.0 - kinetics.catalystEfficiency.coerceIn(0.0, 0.85)))

    // Arrhenius exponent
    val arrheniusExponent = (-effectiveEa / (GAS_CONSTANT_R * tempSafe)).coerceIn(-60.0, 0.0)
    val boltzmannFactor = exp(arrheniusExponent)

    // Collision frequency factor Z ~ sqrt(T) * P
    val collisionFactor = sqrt(tempSafe / STANDARD_TEMPERATURE_KELVIN) * (pressSafe / STANDARD_PRESSURE_ATM)
    val baseKf = kinetics.preExponentialFactorA * boltzmannFactor * collisionFactor

    // Reverse rate constant
    val baseKr = kinetics.reverseRateConstantK * sqrt(tempSafe / STANDARD_TEMPERATURE_KELVIN)

    return Triple(baseKf, baseKr, effectiveEa)
  }

  private fun formatDouble(value: Double, decimals: Int): String {
    return String.format(Locale.US, "%.${decimals}f", value)
  }
}
