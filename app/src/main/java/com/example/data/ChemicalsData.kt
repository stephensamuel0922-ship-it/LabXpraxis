package com.example.data

import androidx.compose.ui.graphics.Color
import com.example.data.model.Chemical
import com.example.data.model.ChemicalState
import com.example.data.model.GhsHazard
import com.example.data.model.MsdsData

object ChemicalsData {

  val list: List<Chemical> = listOf(
    // 1. Hydrochloric Acid
    Chemical(
      id = "hcl",
      name = "Hydrochloric Acid (1.0 M)",
      formula = "HCl",
      state = ChemicalState.SOLUTION,
      concentrationMolar = 1.0,
      baseColor = Color(0x30E2E8F0),
      basePh = 0.1,
      turbidity = 0.0f,
      hazards = listOf(GhsHazard.CORROSIVE, GhsHazard.HARMFUL),
      isAcid = true,
      msds = MsdsData(
        iupacName = "Chlorane / Hydrochloric Acid",
        casNumber = "7647-01-0",
        formula = "HCl(aq)",
        molecularWeight = 36.46,
        density = 1.18,
        firstAidInhalation = "Move victim to fresh air. Administer oxygen if breathing is labored.",
        firstAidEye = "Rinse continuously with water for at least 15 minutes, holding eyelids open.",
        firstAidSkin = "Flush with copious water, remove contaminated clothing immediately.",
        storageAdvice = "Store in acid-resistant cabinet away from oxidizing agents and bases.",
        spillHandling = "Neutralize cautiously with sodium bicarbonate before wiping with absorbent pads.",
        requiredPpe = listOf("Nitrile gloves", "Splash goggles", "Lab coat", "Fume hood")
      )
    ),

    // 2. Sulfuric Acid
    Chemical(
      id = "h2so4",
      name = "Sulfuric Acid (Concentrated / 1.0 M)",
      formula = "H2SO4",
      state = ChemicalState.SOLUTION,
      concentrationMolar = 1.0,
      baseColor = Color(0x35CBD5E1),
      basePh = 0.0,
      turbidity = 0.0f,
      hazards = listOf(GhsHazard.CORROSIVE, GhsHazard.HEALTH_HAZARD),
      isAcid = true,
      msds = MsdsData(
        iupacName = "Sulfuric Acid",
        casNumber = "7664-93-9",
        formula = "H2SO4",
        molecularWeight = 98.08,
        density = 1.84,
        firstAidInhalation = "Remove to fresh air. Provide respiratory assistance if necessary.",
        firstAidEye = "Irrigate eyes immediately with eye wash for 20 minutes; call emergency services.",
        firstAidSkin = "Drench skin with safety shower; never apply dry neutralizers directly.",
        storageAdvice = "Dedicated acid cabinet. Keep dry; never add water directly to concentrated acid.",
        spillHandling = "Surround spill with dry sand/neutralizing agent, allow cooling, mop up with neutralizer.",
        requiredPpe = listOf("Heavy neoprene/nitrile gloves", "Full face shield", "Rubber apron")
      )
    ),

    // 3. Nitric Acid
    Chemical(
      id = "hno3",
      name = "Nitric Acid (1.0 M)",
      formula = "HNO3",
      state = ChemicalState.SOLUTION,
      concentrationMolar = 1.0,
      baseColor = Color(0x30FEF08A),
      basePh = 0.2,
      hazards = listOf(GhsHazard.OXIDIZER, GhsHazard.CORROSIVE),
      isAcid = true,
      isOxidizer = true,
      msds = MsdsData(
        iupacName = "Nitric Acid",
        casNumber = "7697-37-2",
        formula = "HNO3",
        molecularWeight = 63.01,
        density = 1.41,
        firstAidInhalation = "Move into fresh air; avoid inhaling yellow nitrogen dioxide fumes.",
        firstAidEye = "Immediate saline or water irrigation for at least 15 min.",
        firstAidSkin = "Wash thoroughly; note that yellow staining (xanthoproteic) indicates protein nitration.",
        storageAdvice = "Segregate strictly from organic solvents, reducers, and combustible materials.",
        spillHandling = "Neutralize with lime slurry or sodium carbonate under active ventilation.",
        requiredPpe = listOf("Nitrile gloves", "Face shield", "Chemical-resistant apron")
      )
    ),

    // 4. Acetic Acid
    Chemical(
      id = "ch3cooh",
      name = "Acetic Acid (0.1 M)",
      formula = "CH3COOH",
      state = ChemicalState.SOLUTION,
      concentrationMolar = 0.1,
      baseColor = Color(0x20F1F5F9),
      basePh = 2.88,
      hazards = listOf(GhsHazard.CORROSIVE, GhsHazard.FLAMMABLE),
      isAcid = true,
      msds = MsdsData(
        iupacName = "Ethanoic Acid",
        casNumber = "64-19-7",
        formula = "CH3COOH",
        molecularWeight = 60.05,
        density = 1.05,
        firstAidInhalation = "Move to fresh air. Treat for airway irritation if vapor is heavy.",
        firstAidEye = "Rinse with lukewarm water for 15 minutes.",
        firstAidSkin = "Wash affected skin with mild soap and water.",
        storageAdvice = "Store above 17°C to prevent glacial freezing; keep away from open flames.",
        spillHandling = "Dilute with water and neutralize with sodium bicarbonate.",
        requiredPpe = listOf("Standard nitrile gloves", "Safety glasses", "Lab coat")
      )
    ),

    // 5. Phosphoric Acid
    Chemical(
      id = "h3po4",
      name = "Phosphoric Acid (0.5 M)",
      formula = "H3PO4",
      state = ChemicalState.SOLUTION,
      concentrationMolar = 0.5,
      baseColor = Color(0x20F8FAFC),
      basePh = 1.5,
      hazards = listOf(GhsHazard.CORROSIVE),
      isAcid = true,
      msds = MsdsData(
        iupacName = "Phosphoric Acid",
        casNumber = "7664-38-2",
        formula = "H3PO4",
        molecularWeight = 98.00,
        density = 1.68,
        firstAidInhalation = "Supply fresh air, keep warm and rested.",
        firstAidEye = "Flush thoroughly with gentle stream of water.",
        firstAidSkin = "Remove clothes and wash thoroughly.",
        storageAdvice = "Store in tightly closed glass or polyethylene container.",
        spillHandling = "Neutralize with alkaline material (lime/soda ash).",
        requiredPpe = listOf("Nitrile gloves", "Safety glasses")
      )
    ),

    // 6. Sodium Hydroxide
    Chemical(
      id = "naoh",
      name = "Sodium Hydroxide (1.0 M)",
      formula = "NaOH",
      state = ChemicalState.SOLUTION,
      concentrationMolar = 1.0,
      baseColor = Color(0x25F8FAFC),
      basePh = 14.0,
      hazards = listOf(GhsHazard.CORROSIVE),
      isBase = true,
      msds = MsdsData(
        iupacName = "Sodium Hydroxide",
        casNumber = "1310-73-2",
        formula = "NaOH",
        molecularWeight = 40.00,
        density = 1.04,
        firstAidInhalation = "Move victim outside. Alkali dust/mist causes caustic damage.",
        firstAidEye = "Extreme risk of permanent corneal injury. Flush for at least 30 minutes.",
        firstAidSkin = "Feel soapy due to saponification. Rinse with running water for 20 minutes.",
        storageAdvice = "Keep tightly stoppered; absorbs atmospheric CO2 to form carbonate.",
        spillHandling = "Neutralize with dilute citric or boric acid before wiping up.",
        requiredPpe = listOf("Heavy nitrile gloves", "Goggles with side shields", "Lab coat")
      )
    ),

    // 7. Potassium Hydroxide
    Chemical(
      id = "koh",
      name = "Potassium Hydroxide (1.0 M)",
      formula = "KOH",
      state = ChemicalState.SOLUTION,
      concentrationMolar = 1.0,
      baseColor = Color(0x20F8FAFC),
      basePh = 14.0,
      hazards = listOf(GhsHazard.CORROSIVE, GhsHazard.HARMFUL),
      isBase = true,
      msds = MsdsData(
        iupacName = "Potassium Hydroxide",
        casNumber = "1310-58-3",
        formula = "KOH",
        molecularWeight = 56.11,
        density = 1.05,
        firstAidInhalation = "Seek fresh air immediately.",
        firstAidEye = "Immediate copious rinsing for 20 minutes.",
        firstAidSkin = "Continuous washing with running tap water.",
        storageAdvice = "Corrosive-resistant plastic bottles.",
        spillHandling = "Absorb with inert binder and neutralize.",
        requiredPpe = listOf("Nitrile gloves", "Chemical goggles")
      )
    ),

    // 8. Aqueous Ammonia
    Chemical(
      id = "nh3",
      name = "Ammonia Solution (Aqueous 1.0 M)",
      formula = "NH3(aq)",
      state = ChemicalState.SOLUTION,
      concentrationMolar = 1.0,
      baseColor = Color(0x25F1F5F9),
      basePh = 11.6,
      hazards = listOf(GhsHazard.CORROSIVE, GhsHazard.ENVIRONMENTAL),
      isBase = true,
      msds = MsdsData(
        iupacName = "Ammonium Hydroxide",
        casNumber = "1336-21-6",
        formula = "NH4OH",
        molecularWeight = 35.05,
        density = 0.91,
        firstAidInhalation = "Sharp pungent odor. Move outdoors or to ventilated chamber.",
        firstAidEye = "Irrigate eyes with physiological saline or water.",
        firstAidSkin = "Wash thoroughly with mild cleanser.",
        storageAdvice = "Well-ventilated cool space; caps may develop slight vapor pressure.",
        spillHandling = "Neutralize with dilute acid in a ventilated fume hood.",
        requiredPpe = listOf("Nitrile gloves", "Goggles", "Fume hood use recommended")
      )
    ),

    // 9. Sodium Carbonate
    Chemical(
      id = "na2co3",
      name = "Sodium Carbonate (0.5 M)",
      formula = "Na2CO3",
      state = ChemicalState.SOLUTION,
      concentrationMolar = 0.5,
      baseColor = Color(0x1CF8FAFC),
      basePh = 11.5,
      hazards = listOf(GhsHazard.HARMFUL),
      isBase = true,
      msds = MsdsData(
        iupacName = "Sodium Carbonate",
        casNumber = "497-19-8",
        formula = "Na2CO3",
        molecularWeight = 105.99,
        density = 1.05,
        firstAidInhalation = "Fresh air.",
        firstAidEye = "Rinse with clean water for 15 minutes.",
        firstAidSkin = "Wash with soap and water.",
        storageAdvice = "Dry storage, keep closed.",
        spillHandling = "Sweep or wipe up with wet cloth.",
        requiredPpe = listOf("Safety glasses", "Gloves")
      )
    ),

    // 10. Sodium Bicarbonate
    Chemical(
      id = "nahco3",
      name = "Sodium Bicarbonate (0.5 M)",
      formula = "NaHCO3",
      state = ChemicalState.SOLUTION,
      concentrationMolar = 0.5,
      baseColor = Color(0x18F8FAFC),
      basePh = 8.3,
      hazards = emptyList(),
      isBase = true,
      msds = MsdsData(
        iupacName = "Sodium Hydrogen Carbonate",
        casNumber = "144-55-8",
        formula = "NaHCO3",
        molecularWeight = 84.01,
        density = 1.02,
        firstAidInhalation = "Non-toxic; rest in fresh air if dusted.",
        firstAidEye = "Flush dust out with water.",
        firstAidSkin = "Wash with water.",
        storageAdvice = "Room temperature, ambient moisture.",
        spillHandling = "Wipe clean with moist mop.",
        requiredPpe = listOf("Standard safety glasses")
      )
    ),

    // 11. Sodium Chloride
    Chemical(
      id = "nacl",
      name = "Sodium Chloride (1.0 M)",
      formula = "NaCl",
      state = ChemicalState.SOLUTION,
      concentrationMolar = 1.0,
      baseColor = Color(0x15F1F5F9),
      basePh = 7.0,
      hazards = emptyList(),
      msds = MsdsData(
        iupacName = "Sodium Chloride",
        casNumber = "7647-14-5",
        formula = "NaCl",
        molecularWeight = 58.44,
        density = 1.04,
        firstAidInhalation = "Not hazardous.",
        firstAidEye = "Rinse with water if irritating.",
        firstAidSkin = "Rinse with tap water.",
        storageAdvice = "Standard chemical shelving.",
        spillHandling = "Clean up with damp sponge.",
        requiredPpe = listOf("Safety glasses")
      )
    ),

    // 12. Copper Sulfate
    Chemical(
      id = "cuso4",
      name = "Copper(II) Sulfate (0.5 M)",
      formula = "CuSO4",
      state = ChemicalState.SOLUTION,
      concentrationMolar = 0.5,
      baseColor = Color(0xCC0284C7), // characteristic azure blue
      basePh = 4.2,
      turbidity = 0.0f,
      hazards = listOf(GhsHazard.HARMFUL, GhsHazard.ENVIRONMENTAL),
      msds = MsdsData(
        iupacName = "Copper(II) Sulfate Pentahydrate",
        casNumber = "7758-99-8",
        formula = "CuSO4·5H2O",
        molecularWeight = 249.68,
        density = 1.08,
        firstAidInhalation = "Move to fresh air.",
        firstAidEye = "Rinse with clean water for 15 min.",
        firstAidSkin = "Wash skin thoroughly; may stain skin briefly.",
        storageAdvice = "Store separated from strong bases and food items.",
        spillHandling = "Do not allow into aquatic drains; collect with absorbent.",
        requiredPpe = listOf("Nitrile gloves", "Safety goggles")
      )
    ),

    // 13. Iron(III) Chloride
    Chemical(
      id = "fecl3",
      name = "Iron(III) Chloride (0.2 M)",
      formula = "FeCl3",
      state = ChemicalState.SOLUTION,
      concentrationMolar = 0.2,
      baseColor = Color(0xDDB45309), // amber-brown yellow
      basePh = 2.0,
      hazards = listOf(GhsHazard.CORROSIVE, GhsHazard.HARMFUL),
      isAcid = true,
      msds = MsdsData(
        iupacName = "Iron(III) Chloride Hexahydrate",
        casNumber = "10025-77-1",
        formula = "FeCl3·6H2O",
        molecularWeight = 270.30,
        density = 1.03,
        firstAidInhalation = "Fresh air.",
        firstAidEye = "Flush thoroughly; corrosive to eye tissues.",
        firstAidSkin = "Wash with soap; leaves persistent rust-colored stain.",
        storageAdvice = "Light-protected amber bottles, hygroscopic.",
        spillHandling = "Neutralize with lime slurry, collect iron precipitate.",
        requiredPpe = listOf("Nitrile gloves", "Goggles", "Lab coat")
      )
    ),

    // 14. Iron(III) Nitrate
    Chemical(
      id = "feno3_3",
      name = "Iron(III) Nitrate (0.1 M)",
      formula = "Fe(NO3)3",
      state = ChemicalState.SOLUTION,
      concentrationMolar = 0.1,
      baseColor = Color(0xCCD97706),
      basePh = 2.1,
      hazards = listOf(GhsHazard.OXIDIZER, GhsHazard.CORROSIVE),
      isOxidizer = true,
      msds = MsdsData(
        iupacName = "Iron(III) Nitrate Nonahydrate",
        casNumber = "7782-61-8",
        formula = "Fe(NO3)3·9H2O",
        molecularWeight = 404.00,
        density = 1.02,
        firstAidInhalation = "Move to fresh air.",
        firstAidEye = "Rinse for 15 minutes.",
        firstAidSkin = "Wash off with abundant water.",
        storageAdvice = "Keep away from combustible materials.",
        spillHandling = "Collect with inert absorbent.",
        requiredPpe = listOf("Gloves", "Safety goggles")
      )
    ),

    // 15. Potassium Thiocyanate
    Chemical(
      id = "kscn",
      name = "Potassium Thiocyanate (0.1 M)",
      formula = "KSCN",
      state = ChemicalState.SOLUTION,
      concentrationMolar = 0.1,
      baseColor = Color(0x1AF1F5F9), // colorless
      basePh = 6.8,
      hazards = listOf(GhsHazard.HARMFUL),
      msds = MsdsData(
        iupacName = "Potassium Thiocyanate",
        casNumber = "333-20-0",
        formula = "KSCN",
        molecularWeight = 97.18,
        density = 1.01,
        firstAidInhalation = "Fresh air.",
        firstAidEye = "Rinse with water.",
        firstAidSkin = "Wash with soap and water.",
        storageAdvice = "Keep dry; never mix with strong hot acids (toxic HCN/COS release).",
        spillHandling = "Absorb with paper towel, dispose in chemical waste.",
        requiredPpe = listOf("Safety glasses", "Nitrile gloves")
      )
    ),

    // 16. Silver Nitrate
    Chemical(
      id = "agno3",
      name = "Silver Nitrate (0.1 M)",
      formula = "AgNO3",
      state = ChemicalState.SOLUTION,
      concentrationMolar = 0.1,
      baseColor = Color(0x1DF8FAFC), // clear in amber bottle
      basePh = 5.5,
      hazards = listOf(GhsHazard.OXIDIZER, GhsHazard.CORROSIVE, GhsHazard.ENVIRONMENTAL),
      isOxidizer = true,
      msds = MsdsData(
        iupacName = "Silver Nitrate",
        casNumber = "7761-88-8",
        formula = "AgNO3",
        molecularWeight = 169.87,
        density = 1.02,
        firstAidInhalation = "Fresh air.",
        firstAidEye = "Urgent irrigation; silver precipitates cause severe corneal burns.",
        firstAidSkin = "Forms black metallic silver stains on skin on exposure to light.",
        storageAdvice = "Amber glass bottle protected strictly from sunlight.",
        spillHandling = "Precipitate silver with NaCl, filter and recover.",
        requiredPpe = listOf("Nitrile gloves", "Goggles")
      )
    ),

    // 17. Barium Chloride
    Chemical(
      id = "bacl2",
      name = "Barium Chloride (0.2 M)",
      formula = "BaCl2",
      state = ChemicalState.SOLUTION,
      concentrationMolar = 0.2,
      baseColor = Color(0x18F8FAFC),
      basePh = 6.5,
      hazards = listOf(GhsHazard.TOXIC, GhsHazard.HARMFUL),
      msds = MsdsData(
        iupacName = "Barium Chloride Dihydrate",
        casNumber = "10326-27-9",
        formula = "BaCl2·2H2O",
        molecularWeight = 244.26,
        density = 1.03,
        firstAidInhalation = "Toxic if swallowed/inhaled. Seek medical attention immediately.",
        firstAidEye = "Flush for 15 minutes.",
        firstAidSkin = "Wash thoroughly with soap and water.",
        storageAdvice = "Locked poisons cabinet.",
        spillHandling = "Precipitate with sodium sulfate to inert BaSO4 before disposal.",
        requiredPpe = listOf("Nitrile gloves", "Safety goggles", "Lab coat")
      )
    ),

    // 18. Potassium Iodide
    Chemical(
      id = "ki",
      name = "Potassium Iodide (0.5 M)",
      formula = "KI",
      state = ChemicalState.SOLUTION,
      concentrationMolar = 0.5,
      baseColor = Color(0x18FEF08A),
      basePh = 7.1,
      hazards = listOf(GhsHazard.HEALTH_HAZARD),
      msds = MsdsData(
        iupacName = "Potassium Iodide",
        casNumber = "7681-11-0",
        formula = "KI",
        molecularWeight = 166.00,
        density = 1.06,
        firstAidInhalation = "Fresh air.",
        firstAidEye = "Rinse with clear water.",
        firstAidSkin = "Wash with soap and water.",
        storageAdvice = "Protect from direct light (turns yellow due to I2 oxidation).",
        spillHandling = "Clean up with paper towel.",
        requiredPpe = listOf("Safety glasses", "Gloves")
      )
    ),

    // 19. Lead(II) Nitrate
    Chemical(
      id = "pbno3_2",
      name = "Lead(II) Nitrate (0.2 M)",
      formula = "Pb(NO3)2",
      state = ChemicalState.SOLUTION,
      concentrationMolar = 0.2,
      baseColor = Color(0x18F8FAFC),
      basePh = 4.0,
      hazards = listOf(GhsHazard.TOXIC, GhsHazard.HEALTH_HAZARD, GhsHazard.ENVIRONMENTAL),
      msds = MsdsData(
        iupacName = "Lead(II) Nitrate",
        casNumber = "10099-74-8",
        formula = "Pb(NO3)2",
        molecularWeight = 331.21,
        density = 1.05,
        firstAidInhalation = "Urgent medical attention. Reproductive and neurotoxin.",
        firstAidEye = "Flush for 15 minutes with saline/water.",
        firstAidSkin = "Wash with soap and running water.",
        storageAdvice = "Dedicated toxic substance storage. Heavy metal protocol.",
        spillHandling = "Precipitate with iodide (golden spangles) or carbonate, collect solids.",
        requiredPpe = listOf("Double nitrile gloves", "Goggles", "Fume hood")
      )
    ),

    // 20. Potassium Permanganate
    Chemical(
      id = "kmno4",
      name = "Potassium Permanganate (0.02 M)",
      formula = "KMnO4",
      state = ChemicalState.SOLUTION,
      concentrationMolar = 0.02,
      baseColor = Color(0xEE7E22CE), // rich royal deep purple
      basePh = 7.0,
      hazards = listOf(GhsHazard.OXIDIZER, GhsHazard.HARMFUL, GhsHazard.ENVIRONMENTAL),
      isOxidizer = true,
      msds = MsdsData(
        iupacName = "Potassium Permanganate",
        casNumber = "7722-64-7",
        formula = "KMnO4",
        molecularWeight = 158.03,
        density = 1.01,
        firstAidInhalation = "Fresh air.",
        firstAidEye = "Irrigate thoroughly; brown MnO2 stains can form.",
        firstAidSkin = "Leaves indelible brown MnO2 skin stains. Wash immediately.",
        storageAdvice = "Segregate strictly from all organic chemicals, glycerol, and acids.",
        spillHandling = "Reduce carefully with sodium bisulfite/thiosulfate until colorless.",
        requiredPpe = listOf("Nitrile gloves", "Safety goggles", "Lab coat")
      )
    ),

    // 21. Potassium Dichromate
    Chemical(
      id = "k2cr2o7",
      name = "Potassium Dichromate (0.1 M)",
      formula = "K2Cr2O7",
      state = ChemicalState.SOLUTION,
      concentrationMolar = 0.1,
      baseColor = Color(0xEEEA580C), // bright fiery orange
      basePh = 3.8,
      hazards = listOf(GhsHazard.OXIDIZER, GhsHazard.TOXIC, GhsHazard.HEALTH_HAZARD),
      isOxidizer = true,
      msds = MsdsData(
        iupacName = "Potassium Dichromate",
        casNumber = "7778-50-9",
        formula = "K2Cr2O7",
        molecularWeight = 294.18,
        density = 1.04,
        firstAidInhalation = "Carcinogenic Cr(VI). Seek urgent specialized care.",
        firstAidEye = "Copious eye irrigation.",
        firstAidSkin = "Drench with water; potential skin sensitizer.",
        storageAdvice = "Secure carcinogen cabinet.",
        spillHandling = "Reduce Cr(VI) to Cr(III) with sodium metabisulfite before disposal.",
        requiredPpe = listOf("Nitrile gloves", "Safety glasses", "Full PPE")
      )
    ),

    // 22. Sodium Thiosulfate
    Chemical(
      id = "na2s2o3",
      name = "Sodium Thiosulfate (0.1 M)",
      formula = "Na2S2O3",
      state = ChemicalState.SOLUTION,
      concentrationMolar = 0.1,
      baseColor = Color(0x18F8FAFC),
      basePh = 7.5,
      hazards = emptyList(),
      msds = MsdsData(
        iupacName = "Sodium Thiosulfate Pentahydrate",
        casNumber = "10102-17-7",
        formula = "Na2S2O3·5H2O",
        molecularWeight = 248.18,
        density = 1.02,
        firstAidInhalation = "Fresh air.",
        firstAidEye = "Rinse with clean water.",
        firstAidSkin = "Wash with water.",
        storageAdvice = "Cool dry storage.",
        spillHandling = "Wipe with damp cloth.",
        requiredPpe = listOf("Safety glasses")
      )
    ),

    // 23. Mohr's Salt
    Chemical(
      id = "mohr_salt",
      name = "Mohr's Salt / Fe(II) (0.05 M)",
      formula = "Fe(NH4)2(SO4)2",
      state = ChemicalState.SOLUTION,
      concentrationMolar = 0.05,
      baseColor = Color(0x40A7F3D0), // pale seafoam green
      basePh = 3.5,
      hazards = listOf(GhsHazard.HARMFUL),
      msds = MsdsData(
        iupacName = "Ammonium Iron(II) Sulfate Hexahydrate",
        casNumber = "7783-85-9",
        formula = "(NH4)2Fe(SO4)2·6H2O",
        molecularWeight = 392.14,
        density = 1.02,
        firstAidInhalation = "Fresh air.",
        firstAidEye = "Rinse with water.",
        firstAidSkin = "Wash thoroughly.",
        storageAdvice = "Keep lightly acidified with dilute H2SO4 to prevent aerial oxidation.",
        spillHandling = "Absorb and wipe.",
        requiredPpe = listOf("Nitrile gloves", "Safety glasses")
      )
    ),

    // 24. Calcium Carbonate
    Chemical(
      id = "caco3",
      name = "Calcium Carbonate (Powder)",
      formula = "CaCO3",
      state = ChemicalState.SOLID,
      concentrationMolar = 1.0,
      baseColor = Color(0xFAFFFFFF),
      basePh = 8.5,
      turbidity = 0.9f,
      hazards = emptyList(),
      msds = MsdsData(
        iupacName = "Calcium Carbonate",
        casNumber = "471-34-1",
        formula = "CaCO3",
        molecularWeight = 100.09,
        density = 2.71,
        firstAidInhalation = "Move away from dust cloud.",
        firstAidEye = "Rinse dust particles out with water.",
        firstAidSkin = "Wash with water.",
        storageAdvice = "Keep dry.",
        spillHandling = "Sweep up powder.",
        requiredPpe = listOf("Dust mask", "Safety glasses")
      )
    ),

    // 25. Zinc Granules
    Chemical(
      id = "zn_granules",
      name = "Zinc Metal (Granules)",
      formula = "Zn",
      state = ChemicalState.SOLID,
      concentrationMolar = 1.0,
      baseColor = Color(0xFF64748B), // slate metallic
      basePh = 7.0,
      hazards = listOf(GhsHazard.ENVIRONMENTAL),
      msds = MsdsData(
        iupacName = "Zinc Metal",
        casNumber = "7440-66-6",
        formula = "Zn",
        molecularWeight = 65.38,
        density = 7.14,
        firstAidInhalation = "Inhalation of metal fume causes fever; granules are safe.",
        firstAidEye = "Rinse mechanical particles out.",
        firstAidSkin = "Wash hands.",
        storageAdvice = "Keep away from acids and strong oxidizers in dry cabinet.",
        spillHandling = "Sweep up metallic pieces.",
        requiredPpe = listOf("Lab coat", "Safety glasses")
      )
    ),

    // 26. Magnesium Ribbon
    Chemical(
      id = "mg_ribbon",
      name = "Magnesium Ribbon",
      formula = "Mg",
      state = ChemicalState.SOLID,
      concentrationMolar = 1.0,
      baseColor = Color(0xFF94A3B8), // bright silver metallic
      basePh = 7.0,
      hazards = listOf(GhsHazard.FLAMMABLE),
      isFlammable = true,
      msds = MsdsData(
        iupacName = "Magnesium Ribbon",
        casNumber = "7439-95-4",
        formula = "Mg",
        molecularWeight = 24.31,
        density = 1.74,
        firstAidInhalation = "Fresh air.",
        firstAidEye = "Never look directly at burning magnesium (intense UV flash hazard).",
        firstAidSkin = "Treat potential burns with cold water.",
        storageAdvice = "Dry, fireproof cabinet. Class D fire extinguisher required.",
        spillHandling = "Collect ribbons.",
        requiredPpe = listOf("Heat-resistant tongs", "UV eye protection")
      )
    ),

    // 27. Copper Foil / Electrodes
    Chemical(
      id = "cu_foil",
      name = "Copper Metal (Foil / Strip)",
      formula = "Cu",
      state = ChemicalState.SOLID,
      concentrationMolar = 1.0,
      baseColor = Color(0xFFB45309), // copper reddish gold
      basePh = 7.0,
      hazards = emptyList(),
      msds = MsdsData(
        iupacName = "Copper Metal",
        casNumber = "7440-50-8",
        formula = "Cu",
        molecularWeight = 63.55,
        density = 8.96,
        firstAidInhalation = "Not applicable for metal sheet.",
        firstAidEye = "Flush out mechanical dust.",
        firstAidSkin = "Wash hands.",
        storageAdvice = "Store dry.",
        spillHandling = "Pick up metal strips.",
        requiredPpe = listOf("Safety glasses")
      )
    ),

    // 28. Phenolphthalein Indicator
    Chemical(
      id = "phenolphthalein",
      name = "Phenolphthalein (1% Solution)",
      formula = "C20H14O4",
      state = ChemicalState.SOLUTION,
      concentrationMolar = 0.01,
      baseColor = Color(0x10FFFFFF), // colorless in acid/neutral
      basePh = 7.0,
      hazards = listOf(GhsHazard.HEALTH_HAZARD),
      msds = MsdsData(
        iupacName = "3,3-bis(4-hydroxyphenyl)-2-benzofuran-1-one",
        casNumber = "77-09-8",
        formula = "C20H14O4",
        molecularWeight = 318.32,
        density = 0.95,
        firstAidInhalation = "Fresh air.",
        firstAidEye = "Flush with water.",
        firstAidSkin = "Wash with soap and water.",
        storageAdvice = "Flammable cabinet due to ethanol solvent.",
        spillHandling = "Wipe with alcohol swab.",
        requiredPpe = listOf("Nitrile gloves", "Safety glasses")
      )
    ),

    // 29. Methyl Orange Indicator
    Chemical(
      id = "methyl_orange",
      name = "Methyl Orange (0.1%)",
      formula = "C14H14N3NaO3S",
      state = ChemicalState.SOLUTION,
      concentrationMolar = 0.005,
      baseColor = Color(0xEEF97316), // intense orange
      basePh = 5.0,
      hazards = listOf(GhsHazard.TOXIC),
      msds = MsdsData(
        iupacName = "Sodium 4-{[4-(dimethylamino)phenyl]diazenyl}benzenesulfonate",
        casNumber = "547-58-0",
        formula = "C14H14N3NaO3S",
        molecularWeight = 327.33,
        density = 1.00,
        firstAidInhalation = "Fresh air.",
        firstAidEye = "Flush with water.",
        firstAidSkin = "Wash with soap and water.",
        storageAdvice = "Standard chemical shelf.",
        spillHandling = "Wipe with damp paper towel.",
        requiredPpe = listOf("Gloves", "Safety glasses")
      )
    ),

    // 30. Bromothymol Blue Indicator
    Chemical(
      id = "bromothymol_blue",
      name = "Bromothymol Blue (0.1%)",
      formula = "C27H28Br2O5S",
      state = ChemicalState.SOLUTION,
      concentrationMolar = 0.005,
      baseColor = Color(0xEE0284C7), // blue when neutral/basic
      basePh = 7.0,
      hazards = emptyList(),
      msds = MsdsData(
        iupacName = "Bromothymol Blue",
        casNumber = "76-59-5",
        formula = "C27H28Br2O5S",
        molecularWeight = 624.38,
        density = 1.00,
        firstAidInhalation = "Fresh air.",
        firstAidEye = "Flush with water.",
        firstAidSkin = "Wash with soap.",
        storageAdvice = "Cool, dark shelf.",
        spillHandling = "Wipe up spills.",
        requiredPpe = listOf("Safety glasses")
      )
    ),

    // 31. Universal Indicator
    Chemical(
      id = "universal_indicator",
      name = "Universal Indicator Solution",
      formula = "Multi-Indicator Blend",
      state = ChemicalState.SOLUTION,
      concentrationMolar = 0.01,
      baseColor = Color(0xEE22C55E), // green at pH 7
      basePh = 7.0,
      hazards = listOf(GhsHazard.FLAMMABLE),
      msds = MsdsData(
        iupacName = "Universal Indicator Formulation (Yamada formulation)",
        casNumber = "Mixture",
        formula = "Blend",
        molecularWeight = 300.0,
        density = 0.93,
        firstAidInhalation = "Fresh air.",
        firstAidEye = "Rinse with clean water.",
        firstAidSkin = "Wash with soap and water.",
        storageAdvice = "Keep away from sparks and flames.",
        spillHandling = "Wipe with wet cloth.",
        requiredPpe = listOf("Safety glasses")
      )
    ),

    // 32. Starch Solution
    Chemical(
      id = "starch_solution",
      name = "Starch Indicator (1% w/v)",
      formula = "(C6H10O5)n",
      state = ChemicalState.SOLUTION,
      concentrationMolar = 0.01,
      baseColor = Color(0x28F1F5F9), // translucent cloudy
      basePh = 6.8,
      turbidity = 0.2f,
      hazards = emptyList(),
      msds = MsdsData(
        iupacName = "Soluble Amylomaize Starch",
        casNumber = "9005-25-8",
        formula = "(C6H10O5)n",
        molecularWeight = 50000.0,
        density = 1.01,
        firstAidInhalation = "Safe.",
        firstAidEye = "Rinse out with water.",
        firstAidSkin = "Wash with water.",
        storageAdvice = "Refrigerate or prepare freshly to prevent fungal growth.",
        spillHandling = "Mop up with water.",
        requiredPpe = listOf("Safety glasses")
      )
    ),

    // 33. EDTA Disodium
    Chemical(
      id = "edta",
      name = "EDTA Disodium Salt (0.01 M)",
      formula = "Na2EDTA",
      state = ChemicalState.SOLUTION,
      concentrationMolar = 0.01,
      baseColor = Color(0x18F8FAFC),
      basePh = 8.5,
      hazards = listOf(GhsHazard.HARMFUL),
      msds = MsdsData(
        iupacName = "Disodium Ethylenediaminetetraacetate Dihydrate",
        casNumber = "6381-92-6",
        formula = "C10H14N2Na2O8·2H2O",
        molecularWeight = 372.24,
        density = 1.01,
        firstAidInhalation = "Fresh air.",
        firstAidEye = "Flush eyes.",
        firstAidSkin = "Wash thoroughly.",
        storageAdvice = "Standard chemical shelves.",
        spillHandling = "Absorb with inert binder.",
        requiredPpe = listOf("Nitrile gloves", "Safety glasses")
      )
    ),

    // 34. Ethanol (95%)
    Chemical(
      id = "ethanol",
      name = "Ethanol (95% Analytical Grade)",
      formula = "C2H5OH",
      state = ChemicalState.LIQUID,
      concentrationMolar = 16.0,
      baseColor = Color(0x18E0F2FE),
      basePh = 7.0,
      hazards = listOf(GhsHazard.FLAMMABLE, GhsHazard.HARMFUL),
      isFlammable = true,
      msds = MsdsData(
        iupacName = "Ethanol",
        casNumber = "64-17-5",
        formula = "C2H5OH",
        molecularWeight = 46.07,
        density = 0.789,
        firstAidInhalation = "Move to fresh air in case of dizziness.",
        firstAidEye = "Flush immediately for 15 minutes.",
        firstAidSkin = "Wash with water.",
        storageAdvice = "Dedicated flammables cabinet. Strict exclusion of open flames.",
        spillHandling = "Eliminate all ignition sources immediately, absorb with non-combustible sand.",
        requiredPpe = listOf("Nitrile gloves", "Safety glasses", "Flammables grounding")
      )
    ),

    // 35. Distilled Water
    Chemical(
      id = "distilled_water",
      name = "Distilled Deionized Water",
      formula = "H2O",
      state = ChemicalState.LIQUID,
      concentrationMolar = 55.5,
      baseColor = Color(0x1238BDF8), // clear faint cyan
      basePh = 7.0,
      hazards = emptyList(),
      msds = MsdsData(
        iupacName = "Oxidane / Pure Dihydrogen Monoxide",
        casNumber = "7732-18-5",
        formula = "H2O",
        molecularWeight = 18.015,
        density = 1.00,
        firstAidInhalation = "Safe.",
        firstAidEye = "Safe.",
        firstAidSkin = "Safe.",
        storageAdvice = "Sealed carboy or wash bottle.",
        spillHandling = "Mop up with cloth or squeegee.",
        requiredPpe = listOf("Standard lab safety")
      )
    )
  )

  fun getById(id: String): Chemical? = list.find { it.id.equals(id, ignoreCase = true) }
}
