package com.example.engine

enum class SafetySeverity {
  INFO, CAUTION, HAZARD, BLOCKED
}

enum class SafetyChecklistCategory {
  PPE,
  BASIC_RULES
}

data class SafetyChecklistItem(
  val id: String,
  val title: String,
  val description: String,
  val category: SafetyChecklistCategory,
  val isMandatory: Boolean = true,
  val iconType: String = "SHIELD"
)

data class SafetySavvyBadge(
  val badgeId: String = "safety_savvy",
  val title: String = "Safety Savvy",
  val subtitle: String = "Certified Laboratory Safety Practitioner",
  val description: String = "Awarded for 100% compliance with essential PPE inspection and laboratory safety protocols.",
  val iconName: String = "MilitaryTech",
  val timestamp: Long = System.currentTimeMillis()
)

data class SafetyAlert(
  val title: String,
  val severity: SafetySeverity,
  val consequencesText: String,
  val scientificReasonText: String,
  val safeAlternativeText: String,
  val quizCheckQuestion: String,
  val quizCheckCorrectOption: String,
  val quizCheckWrongOptions: List<String>
)

object SafetyEngine {

  const val BADGE_SAFETY_SAVVY = "Safety Savvy"

  /**
   * Generates curriculum-aligned pre-lab safety checklist items,
   * spanning mandatory PPE and fundamental safety rules.
   */
  fun getPreLabChecklist(
    experimentId: String? = null,
    departmentId: String? = null
  ): List<SafetyChecklistItem> {
    val items = mutableListOf<SafetyChecklistItem>()

    // 1. Essential PPE Items
    items.add(
      SafetyChecklistItem(
        id = "ppe_goggles",
        title = "Safety Splash Goggles",
        description = "Wear ANSI Z87.1 certified splash goggles. Protects eyes against corrosive splashes, boiling vapors, and thermal glass fractures.",
        category = SafetyChecklistCategory.PPE,
        iconType = "GOGGLES"
      )
    )
    items.add(
      SafetyChecklistItem(
        id = "ppe_gloves",
        title = "Nitrile Chemical Gloves",
        description = "Inspect and don powder-free nitrile gloves. Provides dermal barrier against mineral acids (HCl, H2SO4), caustic alkalis (NaOH), and staining reagents.",
        category = SafetyChecklistCategory.PPE,
        iconType = "GLOVES"
      )
    )
    items.add(
      SafetyChecklistItem(
        id = "ppe_coat",
        title = "Flame-Resistant Lab Coat",
        description = "100% cotton knee-length coat fastened securely. Shields torso, arms, and clothing from hot chemical drips and open thermal heat.",
        category = SafetyChecklistCategory.PPE,
        iconType = "COAT"
      )
    )

    if (departmentId.equals("physics", ignoreCase = true)) {
      items.add(
        SafetyChecklistItem(
          id = "ppe_laser_shield",
          title = "Optical Laser Safety Shielding",
          description = "Use wavelength-specific optical density eye protection before energizing optical lasers or high-voltage discharge tubes.",
          category = SafetyChecklistCategory.PPE,
          iconType = "SHIELD"
        )
      )
    }

    // 2. Basic Safety Rules
    items.add(
      SafetyChecklistItem(
        id = "rule_no_food_drink",
        title = "Zero Food, Drink & Gum",
        description = "Strict prohibition of food, beverages, and cosmetic application inside the workspace to eliminate inadvertent oral toxic chemical ingestion.",
        category = SafetyChecklistCategory.BASIC_RULES,
        iconType = "FOOD"
      )
    )
    items.add(
      SafetyChecklistItem(
        id = "rule_emergency_stations",
        title = "Emergency Stations Identified",
        description = "Verify unobstructed access to emergency eye-wash fountain, deluge safety shower, Class ABC fire extinguisher, and first-aid station.",
        category = SafetyChecklistCategory.BASIC_RULES,
        iconType = "EMERGENCY"
      )
    )
    items.add(
      SafetyChecklistItem(
        id = "rule_msds_hazard",
        title = "Check MSDS & Chemical Hazards",
        description = "Inspect reagent SDS hazard diamonds, vapor flash points, and chemical incompatibility before unsealing or dispensing bottles.",
        category = SafetyChecklistCategory.BASIC_RULES,
        iconType = "MSDS"
      )
    )
    items.add(
      SafetyChecklistItem(
        id = "rule_acid_to_water",
        title = "Dilution Rule ('Acid into Water')",
        description = "Always add concentrated acid into water slowly down the container wall with continuous swirling; never pour water into concentrated acid.",
        category = SafetyChecklistCategory.BASIC_RULES,
        iconType = "DILUTION"
      )
    )
    items.add(
      SafetyChecklistItem(
        id = "rule_unattended_heat_spills",
        title = "Never Leave Heat Unattended & Report Spills",
        description = "Never leave active Bunsen burners or heating mantles unattended. Contain and neutralize chemical spills immediately with instructor guidance.",
        category = SafetyChecklistCategory.BASIC_RULES,
        iconType = "HEAT"
      )
    )

    return items
  }

  /**
   * Verifies that all mandatory checklist items are checked off.
   */
  fun isChecklistFullySatisfied(
    checkedIds: Set<String>,
    items: List<SafetyChecklistItem>
  ): Boolean {
    val mandatoryIds = items.filter { it.isMandatory }.map { it.id }.toSet()
    return checkedIds.containsAll(mandatoryIds)
  }

  fun createSafetySavvyBadge(): SafetySavvyBadge = SafetySavvyBadge()

  fun checkAdditionSafety(
    addedChemicalId: String,
    existingChemicalIds: Set<String>,
    hasActiveFlame: Boolean,
    ppeGloves: Boolean,
    ppeGoggles: Boolean,
    ppeCoat: Boolean
  ): SafetyAlert? {
    val added = addedChemicalId.lowercase()

    // 1. BLOCKED: Adding Water to Concentrated Sulfuric Acid
    if (added == "distilled_water" && existingChemicalIds.contains("h2so4")) {
      return SafetyAlert(
        title = "CRITICAL HAZARD: Water Added to Concentrated Sulfuric Acid",
        severity = SafetySeverity.BLOCKED,
        consequencesText = "Vigorous local boiling with violent acid splattering, corrosive steam ejection, and potential thermal shock glass shattering.",
        scientificReasonText = "Sulfuric acid hydration is violently exothermic (ΔH = -880 kJ/mol). Water is less dense (1.0 g/mL) than concentrated H2SO4 (1.84 g/mL) and floats on top. The extreme heat concentrated at the interface instantly flash-boils the top layer of water, ejecting droplets of boiling corrosive acid into the air.",
        safeAlternativeText = "ALWAYS add ACID to WATER slowly down the side of the vessel ('Do as you oughter, add acid to water'), with continuous swirling in an ice bath.",
        quizCheckQuestion = "Why must concentrated acid always be added slowly to water rather than water to acid?",
        quizCheckCorrectOption = "Water has a high specific heat capacity and absorbs the hydration heat safely when acid is added in small increments",
        quizCheckWrongOptions = listOf(
          "Water is denser and sinks to the bottom",
          "Acid does not dissolve in water if added second",
          "Water neutralizes acid immediately without releasing heat"
        )
      )
    }

    // 2. BLOCKED: Flammable Solvent Near Active Bunsen Flame
    if ((added == "ethanol") && hasActiveFlame) {
      return SafetyAlert(
        title = "FIRE HAZARD: Flammable Solvent Introduced Near Open Flame",
        severity = SafetySeverity.BLOCKED,
        consequencesText = "Vapor ignition flash, sustained fireball across lab bench, and risk of severe thermal burns.",
        scientificReasonText = "Ethanol has a low flash point (13 °C / 55 °F) and a high vapor pressure. Invisible ethanol vapors are heavier than air and travel across the benchtop surface directly to the Bunsen burner flame, triggering explosive open flash combustion.",
        safeAlternativeText = "Extinguish all Bunsen burner flames before dispensing flammable solvents. Use a closed-loop thermostatic electric heating mantle or warm water bath instead.",
        quizCheckQuestion = "What makes ethanol vapor particularly hazardous around open Bunsen flames?",
        quizCheckCorrectOption = "Ethanol vapor is heavier than air and rapidly creeps along bench surfaces to ignition sources",
        quizCheckWrongOptions = listOf(
          "Ethanol freezes when heated over Bunsen burner",
          "Ethanol produces toxic chlorine gas when exposed to heat",
          "Ethanol destroys glassware instantly upon contact"
        )
      )
    }

    // 3. HAZARD: Concentrated Nitric Acid + Flammable Solvent / Organics
    if (added == "ethanol" && existingChemicalIds.contains("hno3")) {
      return SafetyAlert(
        title = "REACTION HAZARD: Strong Oxidizer (HNO3) with Organic Solvent",
        severity = SafetySeverity.BLOCKED,
        consequencesText = "Runaway exothermic oxidation, formation of toxic nitrogen dioxide (NO2) red-brown fumes, and pressure burst.",
        scientificReasonText = "Nitric acid is an aggressive oxidizing agent that violently oxidizes organic alcohols to aldehydes and acids while releasing toxic brown NO2 gas and extreme thermal energy.",
        safeAlternativeText = "Never mix strong mineral oxidizers with organic alcohols or solvents unless following a rigorously chilled, stoichiometric micro-synthesis procedure.",
        quizCheckQuestion = "What gas is released when concentrated nitric acid aggressively oxidizes organic compounds?",
        quizCheckCorrectOption = "Toxic, choking reddish-brown nitrogen dioxide (NO2) gas",
        quizCheckWrongOptions = listOf(
          "Inert noble neon gas",
          "Pure breathable medical oxygen",
          "Neutral sweet-smelling helium"
        )
      )
    }

    // 4. CAUTION: Handling Corrosive Acids/Bases without Essential PPE
    val isCorrosive = added in listOf("hcl", "h2so4", "hno3", "naoh", "koh")
    if (isCorrosive && (!ppeGoggles || !ppeGloves)) {
      return SafetyAlert(
        title = "SAFETY PROTOCOL: Required Personal Protective Equipment (PPE) Missing",
        severity = SafetySeverity.CAUTION,
        consequencesText = "Risk of permanent chemical eye injury or caustic dermal skin burns.",
        scientificReasonText = "Caustic alkalis (NaOH/KOH) saponify tissue lipids and cause rapid, irreversible corneal necrosis within seconds. Concentrated acids denature skin keratins causing severe chemical burns.",
        safeAlternativeText = "Ensure safety splash goggles and nitrile gloves are donned before unsealing corrosive chemical bottles.",
        quizCheckQuestion = "Why do strong base solutions (like NaOH) feel slippery when splashed on skin?",
        quizCheckCorrectOption = "They react with natural fatty acids and epidermal oils via saponification to form soap",
        quizCheckWrongOptions = listOf(
          "They contain added commercial lubricants",
          "They rapidly freeze skin moisture into slick ice",
          "They polymerize skin proteins into silicone"
        )
      )
    }

    return null
  }
}
