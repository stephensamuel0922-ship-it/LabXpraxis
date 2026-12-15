package com.example.engine

import androidx.compose.ui.graphics.Color
import com.example.data.model.VesselSpecies
import com.example.data.model.VesselState

data class ReactionResult(
  val reactionName: String,
  val balancedEquation: String,
  val netIonicEquation: String,
  val deltaH: Double, // kJ/mol
  val precipitateFormed: Boolean = false,
  val precipitateName: String? = null,
  val precipitateColor: Color = Color.White,
  val gasEvolved: Boolean = false,
  val gasName: String? = null,
  val newPh: Double? = null,
  val newColor: Color? = null,
  val observationDescription: String
)

object ReactionEngine {

  fun evaluateReactions(
    species: List<VesselSpecies>,
    currentTemp: Double,
    hasFlame: Boolean
  ): ReactionResult? {
    val chemicalIds = species.map { it.chemicalId.lowercase() }.toSet()

    // 1. Acid-Base Neutralization (HCl + NaOH)
    if (chemicalIds.contains("hcl") && chemicalIds.contains("naoh")) {
      val hcl = species.first { it.chemicalId.equals("hcl", ignoreCase = true) }
      val naoh = species.first { it.chemicalId.equals("naoh", ignoreCase = true) }
      val isNeutral = Math.abs(hcl.volumeMl - naoh.volumeMl) < 2.0
      val endPh = if (isNeutral) 7.0 else if (hcl.volumeMl > naoh.volumeMl) 2.1 else 12.4
      val hasPhenol = chemicalIds.contains("phenolphthalein")
      val col = if (hasPhenol && endPh >= 8.2) Color(0xFFF43F5E) else Color(0x2038BDF8)

      return ReactionResult(
        reactionName = "Strong Acid-Base Neutralization",
        balancedEquation = "HCl(aq) + NaOH(aq) -> NaCl(aq) + H2O(l)",
        netIonicEquation = "H+(aq) + OH-(aq) -> H2O(l)",
        deltaH = -57.1,
        newPh = endPh,
        newColor = col,
        observationDescription = if (hasPhenol && endPh >= 8.2)
          "Sharp pink color flash at equivalence point as phenolphthalein deprotonates (pH >= 8.2). Exothermic heat released."
        else
          "Clear solution neutralizes. Exothermic heat warms the vessel."
      )
    }

    // 2. Acetic Acid + NaOH Buffer/Neutralization
    if (chemicalIds.contains("ch3cooh") && chemicalIds.contains("naoh")) {
      val hasPhenol = chemicalIds.contains("phenolphthalein")
      return ReactionResult(
        reactionName = "Weak Acid Neutralization & Buffering",
        balancedEquation = "CH3COOH(aq) + NaOH(aq) -> CH3COONa(aq) + H2O(l)",
        netIonicEquation = "CH3COOH(aq) + OH-(aq) -> CH3COO-(aq) + H2O(l)",
        deltaH = -55.8,
        newPh = 8.72,
        newColor = if (hasPhenol) Color(0xFFFB7185) else Color(0x20F1F5F9),
        observationDescription = "Buffering plateau observed. At equivalence, solution turns alkaline (pH ~8.7) turning phenolphthalein pink."
      )
    }

    // 3. Lead Nitrate + Potassium Iodide (Golden Rain)
    if (chemicalIds.contains("pbno3_2") && chemicalIds.contains("ki")) {
      return ReactionResult(
        reactionName = "Lead(II) Iodide Precipitation",
        balancedEquation = "Pb(NO3)2(aq) + 2KI(aq) -> PbI2(s)↓ + 2KNO3(aq)",
        netIonicEquation = "Pb2+(aq) + 2I-(aq) -> PbI2(s)↓",
        deltaH = -61.2,
        precipitateFormed = true,
        precipitateName = "Lead(II) Iodide (PbI2)",
        precipitateColor = Color(0xFFFACC15), // vibrant yellow
        newColor = Color(0xFFEAB308),
        observationDescription = "Instant, brilliant golden-yellow precipitate of PbI2 nucleates immediately throughout the solution."
      )
    }

    // 4. Silver Nitrate + Sodium Chloride
    if (chemicalIds.contains("agno3") && (chemicalIds.contains("nacl") || chemicalIds.contains("hcl"))) {
      return ReactionResult(
        reactionName = "Silver Chloride Precipitation",
        balancedEquation = "AgNO3(aq) + NaCl(aq) -> AgCl(s)↓ + NaNO3(aq)",
        netIonicEquation = "Ag+(aq) + Cl-(aq) -> AgCl(s)↓",
        deltaH = -65.5,
        precipitateFormed = true,
        precipitateName = "Silver Chloride (AgCl)",
        precipitateColor = Color(0xFFF8FAFC), // curdy white
        newColor = Color(0xEEF8FAFC),
        observationDescription = "Dense, curdy snow-white precipitate of AgCl forms instantaneously."
      )
    }

    // 5. Barium Chloride + Sulfuric Acid
    if (chemicalIds.contains("bacl2") && chemicalIds.contains("h2so4")) {
      return ReactionResult(
        reactionName = "Barium Sulfate Precipitation",
        balancedEquation = "BaCl2(aq) + H2SO4(aq) -> BaSO4(s)↓ + 2HCl(aq)",
        netIonicEquation = "Ba2+(aq) + SO4 2-(aq) -> BaSO4(s)↓",
        deltaH = -26.3,
        precipitateFormed = true,
        precipitateName = "Barium Sulfate (BaSO4)",
        precipitateColor = Color(0xFFFFFFFF),
        newColor = Color(0xF0FFFFFF),
        observationDescription = "Heavy, fine white precipitate of insoluble BaSO4 settles rapidly."
      )
    }

    // 6. Copper Sulfate + Sodium Hydroxide
    if (chemicalIds.contains("cuso4") && (chemicalIds.contains("naoh") || chemicalIds.contains("koh"))) {
      return ReactionResult(
        reactionName = "Copper(II) Hydroxide Precipitation",
        balancedEquation = "CuSO4(aq) + 2NaOH(aq) -> Cu(OH)2(s)↓ + Na2SO4(aq)",
        netIonicEquation = "Cu2+(aq) + 2OH-(aq) -> Cu(OH)2(s)↓",
        deltaH = -45.0,
        precipitateFormed = true,
        precipitateName = "Copper(II) Hydroxide [Cu(OH)2]",
        precipitateColor = Color(0xFF0284C7), // royal blue
        newColor = Color(0xDD0369A1),
        observationDescription = "Gelatinous, vivid royal-blue precipitate of Cu(OH)2 forms."
      )
    }

    // 7. Iron(III) + Potassium Thiocyanate (Blood Red Complex)
    if ((chemicalIds.contains("fecl3") || chemicalIds.contains("feno3_3")) && chemicalIds.contains("kscn")) {
      return ReactionResult(
        reactionName = "Iron(III) Thiocyanate Complexation",
        balancedEquation = "FeCl3(aq) + KSCN(aq) <=> [Fe(SCN)]Cl2(aq) + KCl(aq)",
        netIonicEquation = "Fe3+(aq) + SCN-(aq) <=> [Fe(SCN)]2+(aq)",
        deltaH = -16.8,
        newColor = Color(0xFF991B1B), // intense blood red
        observationDescription = "A breathtaking, deep ruby blood-red color flashes instantaneously throughout the vessel."
      )
    }

    // 8. Copper Sulfate + Aqueous Ammonia (Deep Tetraammine Complex)
    if (chemicalIds.contains("cuso4") && chemicalIds.contains("nh3")) {
      return ReactionResult(
        reactionName = "Tetraamminecopper(II) Complexation",
        balancedEquation = "CuSO4(aq) + 4NH3(aq) -> [Cu(NH3)4]SO4(aq)",
        netIonicEquation = "Cu2+(aq) + 4NH3(aq) -> [Cu(NH3)4]2+(aq)",
        deltaH = -88.0,
        newColor = Color(0xFF1E3A8A), // deep sapphire royal blue
        observationDescription = "Initial light precipitate redissolves into an intense, deep midnight sapphire-blue solution."
      )
    }

    // 9. Redox: KMnO4 + Mohr's Salt in Acid
    if (chemicalIds.contains("kmno4") && chemicalIds.contains("mohr_salt") && chemicalIds.contains("h2so4")) {
      return ReactionResult(
        reactionName = "Redox Permanganometric Titration",
        balancedEquation = "2KMnO4 + 10FeSO4 + 8H2SO4 -> K2SO4 + 2MnSO4 + 5Fe2(SO4)3 + 8H2O",
        netIonicEquation = "MnO4-(aq) + 5Fe2+(aq) + 8H+(aq) -> Mn2+(aq) + 5Fe3+(aq) + 4H2O(l)",
        deltaH = -148.0,
        newColor = Color(0x30FDF2F8), // faint light pink / nearly colorless
        observationDescription = "Deep purple permanganate instantly discharges to faint straw-pink as Mn(VII) reduces to Mn(II)."
      )
    }

    // 10. Calcium Carbonate + HCl Gas Evolution
    if (chemicalIds.contains("caco3") && chemicalIds.contains("hcl")) {
      return ReactionResult(
        reactionName = "Carbonate Acid Effervescence",
        balancedEquation = "CaCO3(s) + 2HCl(aq) -> CaCl2(aq) + H2O(l) + CO2(g)↑",
        netIonicEquation = "CaCO3(s) + 2H+(aq) -> Ca2+(aq) + H2O(l) + CO2(g)↑",
        deltaH = -15.2,
        gasEvolved = true,
        gasName = "Carbon Dioxide (CO2)",
        newPh = 4.2,
        newColor = Color(0x25E2E8F0),
        observationDescription = "Vigorous fizzing and frothing effervescence as carbon dioxide gas bubbles rapidly escape."
      )
    }

    // 11. Zinc Metal + HCl Gas Evolution
    if (chemicalIds.contains("zn_granules") && chemicalIds.contains("hcl")) {
      return ReactionResult(
        reactionName = "Metal Acid Single Displacement",
        balancedEquation = "Zn(s) + 2HCl(aq) -> ZnCl2(aq) + H2(g)↑",
        netIonicEquation = "Zn(s) + 2H+(aq) -> Zn2+(aq) + H2(g)↑",
        deltaH = -153.9,
        gasEvolved = true,
        gasName = "Hydrogen (H2)",
        newColor = Color(0x20F1F5F9),
        observationDescription = "Vigorous bubbling on zinc metal surface releasing flammable hydrogen gas."
      )
    }

    // 12. Sodium Thiosulfate + HCl (Sulfur Colloidal Precipitation)
    if (chemicalIds.contains("na2s2o3") && chemicalIds.contains("hcl")) {
      return ReactionResult(
        reactionName = "Kinetics: Thiosulfate Acid Cleavage",
        balancedEquation = "Na2S2O3(aq) + 2HCl(aq) -> 2NaCl(aq) + SO2(g)↑ + S(s)↓ + H2O(l)",
        netIonicEquation = "S2O3 2-(aq) + 2H+(aq) -> SO2(g) + S(s)↓ + H2O(l)",
        deltaH = -22.5,
        precipitateFormed = true,
        precipitateName = "Colloidal Sulfur (S)",
        precipitateColor = Color(0xFFFEF08A),
        gasEvolved = true,
        gasName = "Sulfur Dioxide (SO2)",
        newColor = Color(0xE0FDE047),
        observationDescription = "Solution progressively clouds with milky-yellow colloidal sulfur until completely opaque."
      )
    }

    // 13. Starch + Iodine (Clock / Detection)
    if (chemicalIds.contains("starch_solution") && chemicalIds.contains("ki")) {
      return ReactionResult(
        reactionName = "Starch-Triiodide Inclusion Complex",
        balancedEquation = "I2(aq) + I-(aq) <=> I3-(aq); I3- + Amylose -> [Starch-I3-]",
        netIonicEquation = "I3-(aq) + Starch -> [Starch-I3-] complex",
        deltaH = -18.0,
        newColor = Color(0xFF0F172A), // midnight blue-black
        observationDescription = "Instant, dramatic flash to an opaque, deep midnight blue-black."
      )
    }

    // 14. Iron(III) Hydroxide precipitation
    if (chemicalIds.contains("fecl3") && (chemicalIds.contains("naoh") || chemicalIds.contains("nh3"))) {
      return ReactionResult(
        reactionName = "Iron(III) Hydroxide Precipitation",
        balancedEquation = "FeCl3(aq) + 3NaOH(aq) -> Fe(OH)3(s)↓ + 3NaCl(aq)",
        netIonicEquation = "Fe3+(aq) + 3OH-(aq) -> Fe(OH)3(s)↓",
        deltaH = -38.2,
        precipitateFormed = true,
        precipitateName = "Iron(III) Hydroxide [Fe(OH)3]",
        precipitateColor = Color(0xFF78350F), // reddish brown rust
        newColor = Color(0xEE92400E),
        observationDescription = "Dense reddish-brown rust precipitate of Fe(OH)3 forms."
      )
    }

    return null
  }
}
