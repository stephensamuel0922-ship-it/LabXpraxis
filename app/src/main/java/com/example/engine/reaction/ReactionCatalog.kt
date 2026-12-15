package com.example.engine.reaction

import androidx.compose.ui.graphics.Color
import com.example.engine.model.SubstancePhase

/**
 * Authoritative library of scientifically balanced chemical reactions
 * with molecular mass verification and stoichiometric parameters.
 */
object ReactionCatalog {

  val haberBoschAmmonia = ChemicalReactionDefinition(
    id = "haber_bosch",
    title = "Haber-Bosch Ammonia Synthesis",
    type = ReactionType.SYNTHESIS,
    reactants = listOf(
      ReactionSpecies("N2", "Nitrogen Gas", coefficient = 1, phase = SubstancePhase.GAS),
      ReactionSpecies("H2", "Hydrogen Gas", coefficient = 3, phase = SubstancePhase.GAS)
    ),
    products = listOf(
      ReactionSpecies("NH3", "Ammonia", coefficient = 2, phase = SubstancePhase.GAS, color = Color(0xFF67E8F9))
    ),
    enthalpyDeltaHKj = -92.4, // Exothermic
    activationEnergyEaKj = 65.0,
    isReversible = true,
    equilibriumConstantKeq298 = 4.1e8,
    arrheniusPreExponentialA = 8.5e6,
    description = "Industrial synthesis of ammonia from atmospheric nitrogen and hydrogen gas over an iron catalyst."
  )

  val methaneCombustion = ChemicalReactionDefinition(
    id = "methane_combustion",
    title = "Methane Complete Combustion",
    type = ReactionType.COMBUSTION,
    reactants = listOf(
      ReactionSpecies("CH4", "Methane", coefficient = 1, phase = SubstancePhase.GAS),
      ReactionSpecies("O2", "Oxygen Gas", coefficient = 2, phase = SubstancePhase.GAS)
    ),
    products = listOf(
      ReactionSpecies("CO2", "Carbon Dioxide", coefficient = 1, phase = SubstancePhase.GAS),
      ReactionSpecies("H2O", "Water Vapor", coefficient = 2, phase = SubstancePhase.GAS)
    ),
    enthalpyDeltaHKj = -890.3, // Strongly exothermic
    activationEnergyEaKj = 125.0,
    isReversible = false,
    arrheniusPreExponentialA = 1.5e8,
    description = "Clean hydrocarbon combustion releasing carbon dioxide and water vapor with high thermal enthalpy."
  )

  val goldenRainLeadIodide = ChemicalReactionDefinition(
    id = "golden_rain",
    title = "Lead(II) Iodide Precipitation (Golden Rain)",
    type = ReactionType.DOUBLE_REPLACEMENT_PRECIPITATION,
    reactants = listOf(
      ReactionSpecies("Pb(NO3)2", "Lead(II) Nitrate", coefficient = 1, phase = SubstancePhase.AQUEOUS),
      ReactionSpecies("KI", "Potassium Iodide", coefficient = 2, phase = SubstancePhase.AQUEOUS)
    ),
    products = listOf(
      ReactionSpecies("PbI2", "Lead(II) Iodide", coefficient = 1, phase = SubstancePhase.SOLID, color = Color(0xFFFACC15)),
      ReactionSpecies("KNO3", "Potassium Nitrate", coefficient = 2, phase = SubstancePhase.AQUEOUS)
    ),
    enthalpyDeltaHKj = -61.2,
    activationEnergyEaKj = 22.0,
    isReversible = false,
    arrheniusPreExponentialA = 3.0e7,
    description = "Double displacement reaction producing brilliant golden yellow hexagonal crystalline precipitate of lead(II) iodide."
  )

  val acidBaseNeutralization = ChemicalReactionDefinition(
    id = "acid_base_neutralization",
    title = "Strong Acid-Base Neutralization",
    type = ReactionType.NEUTRALIZATION,
    reactants = listOf(
      ReactionSpecies("HCl", "Hydrochloric Acid", coefficient = 1, phase = SubstancePhase.AQUEOUS),
      ReactionSpecies("NaOH", "Sodium Hydroxide", coefficient = 1, phase = SubstancePhase.AQUEOUS)
    ),
    products = listOf(
      ReactionSpecies("NaCl", "Sodium Chloride (Table Salt)", coefficient = 1, phase = SubstancePhase.AQUEOUS),
      ReactionSpecies("H2O", "Water", coefficient = 1, phase = SubstancePhase.LIQUID)
    ),
    enthalpyDeltaHKj = -57.1,
    activationEnergyEaKj = 15.0,
    isReversible = false,
    arrheniusPreExponentialA = 5.0e7,
    description = "Classic neutralization between a strong acid and strong base yielding neutral table salt and water."
  )

  val peroxideDecomposition = ChemicalReactionDefinition(
    id = "peroxide_decomposition",
    title = "Hydrogen Peroxide Catalytic Decomposition",
    type = ReactionType.DECOMPOSITION,
    reactants = listOf(
      ReactionSpecies("H2O2", "Hydrogen Peroxide", coefficient = 2, phase = SubstancePhase.AQUEOUS)
    ),
    products = listOf(
      ReactionSpecies("H2O", "Water", coefficient = 2, phase = SubstancePhase.LIQUID),
      ReactionSpecies("O2", "Oxygen Gas", coefficient = 1, phase = SubstancePhase.GAS, color = Color(0xFF38BDF8))
    ),
    enthalpyDeltaHKj = -196.1,
    activationEnergyEaKj = 75.0,
    isReversible = false,
    arrheniusPreExponentialA = 2.0e7,
    description = "Exothermic decomposition producing rapid effervescence of pure oxygen gas bubbles and water."
  )

  val calciumCarbonateAcid = ChemicalReactionDefinition(
    id = "calcium_carbonate_acid",
    title = "Calcium Carbonate Acid Dissolution",
    type = ReactionType.DOUBLE_REPLACEMENT_PRECIPITATION,
    reactants = listOf(
      ReactionSpecies("CaCO3", "Calcium Carbonate (Limestone)", coefficient = 1, phase = SubstancePhase.SOLID),
      ReactionSpecies("HCl", "Hydrochloric Acid", coefficient = 2, phase = SubstancePhase.AQUEOUS)
    ),
    products = listOf(
      ReactionSpecies("CaCl2", "Calcium Chloride", coefficient = 1, phase = SubstancePhase.AQUEOUS),
      ReactionSpecies("H2O", "Water", coefficient = 1, phase = SubstancePhase.LIQUID),
      ReactionSpecies("CO2", "Carbon Dioxide Gas", coefficient = 1, phase = SubstancePhase.GAS, color = Color(0xFFA7F3D0))
    ),
    enthalpyDeltaHKj = -15.2,
    activationEnergyEaKj = 35.0,
    isReversible = false,
    arrheniusPreExponentialA = 1.0e7,
    description = "Geological and marine dissolution of limestone releasing carbon dioxide effervescence."
  )

  val silverChloridePrecipitation = ChemicalReactionDefinition(
    id = "silver_chloride_precipitation",
    title = "Silver Chloride Quantitative Precipitation",
    type = ReactionType.DOUBLE_REPLACEMENT_PRECIPITATION,
    reactants = listOf(
      ReactionSpecies("AgNO3", "Silver Nitrate", coefficient = 1, phase = SubstancePhase.AQUEOUS),
      ReactionSpecies("NaCl", "Sodium Chloride", coefficient = 1, phase = SubstancePhase.AQUEOUS)
    ),
    products = listOf(
      ReactionSpecies("AgCl", "Silver Chloride", coefficient = 1, phase = SubstancePhase.SOLID, color = Color(0xFFF8FAFC)),
      ReactionSpecies("NaNO3", "Sodium Nitrate", coefficient = 1, phase = SubstancePhase.AQUEOUS)
    ),
    enthalpyDeltaHKj = -65.5,
    activationEnergyEaKj = 18.0,
    isReversible = false,
    arrheniusPreExponentialA = 4.0e7,
    description = "Curdy white precipitate of silver chloride used in gravimetric chloride analysis."
  )

  val ironCopperDisplacement = ChemicalReactionDefinition(
    id = "iron_copper_displacement",
    title = "Iron-Copper Single Displacement",
    type = ReactionType.SINGLE_REPLACEMENT,
    reactants = listOf(
      ReactionSpecies("Fe", "Iron Metal", coefficient = 1, phase = SubstancePhase.SOLID),
      ReactionSpecies("CuSO4", "Copper(II) Sulfate", coefficient = 1, phase = SubstancePhase.AQUEOUS, color = Color(0xFF0284C7))
    ),
    products = listOf(
      ReactionSpecies("FeSO4", "Iron(II) Sulfate", coefficient = 1, phase = SubstancePhase.AQUEOUS, color = Color(0xFF86EFAC)),
      ReactionSpecies("Cu", "Copper Metal", coefficient = 1, phase = SubstancePhase.SOLID, color = Color(0xFFF97316))
    ),
    enthalpyDeltaHKj = -152.0,
    activationEnergyEaKj = 40.0,
    isReversible = false,
    arrheniusPreExponentialA = 1.2e7,
    description = "Redox single displacement: solid iron displaces blue copper ions, plating reddish-brown metallic copper."
  )

  val allReactions: List<ChemicalReactionDefinition> = listOf(
    haberBoschAmmonia,
    methaneCombustion,
    goldenRainLeadIodide,
    acidBaseNeutralization,
    peroxideDecomposition,
    calciumCarbonateAcid,
    silverChloridePrecipitation,
    ironCopperDisplacement
  )

  fun getById(id: String): ChemicalReactionDefinition? = allReactions.find { it.id.equals(id, ignoreCase = true) }
}
