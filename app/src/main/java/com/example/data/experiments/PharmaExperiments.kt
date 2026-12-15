package com.example.data.experiments

import com.example.data.model.Experiment
import com.example.data.model.ExperimentStep
import com.example.data.model.VivaCard

object PharmaExperiments {

  val list: List<Experiment> = listOf(
    // 1. Tablet Dissolution (USP II)
    Experiment(
      id = "pharma-01-tablet-dissolution",
      departmentId = "pharma",
      title = "Tablet Dissolution Testing (USP Apparatus II)",
      level = "Undergraduate / Pharm-D",
      difficultyDots = 3,
      durationMinutes = 35,
      aim = "Evaluate the in vitro drug release dissolution profile of 500 mg paracetamol tablets in 900 mL of simulated gastric fluid (0.1 N HCl) at 37 °C and 50 RPM paddle speed.",
      theoryMarkdown = "The USP Apparatus II (Paddle Method) measures drug release from solid oral dosage forms. Noyes–Whitney equation models dissolution rate: dC/dt = (D * A / h) * (Cs - C), where D is diffusion coefficient, A is surface area, h is diffusion layer thickness, Cs is saturation solubility, and C is concentration at time t. The USP pharmacopeial acceptance criterion Q dictates that >=75% of labeled drug must dissolve within 45 minutes.",
      chemicalEquations = listOf(
        "Noyes-Whitney Model: dM/dt = (D * A / h) * (Cs - Ct)",
        "USP Criterion: Q = 75% dissolved at t = 45 min in 0.1 N HCl (pH 1.2)"
      ),
      steps = listOf(
        ExperimentStep(1, "Fill 1000 mL dissolution vessel with 900 mL of 0.1 N HCl dissolution medium.", "ADD_MEDIUM", "Add dissolution medium.", "has_chemical(hcl)"),
        ExperimentStep(2, "Maintain water bath temperature at 37.0 ± 0.5 °C.", "HEAT_VESSEL", "Heat medium to 37 °C.", "temperature >= 36.0 && temperature <= 38.0"),
        ExperimentStep(3, "Drop one 500 mg paracetamol tablet into vessel and start paddle rotation at 50 RPM.", "START_PADDLE", "Drop tablet and start stirrer at 50 RPM.", "stirrer_active == true"),
        ExperimentStep(4, "Withdraw 5.0 mL sample aliquots at 5, 15, 30, and 45 minutes (replacing with fresh medium).", "SAMPLE_ALIQUOTS", "Take sample aliquots.", "vessel_ready"),
        ExperimentStep(5, "Measure UV absorbance at 243 nm and plot cumulative percent drug dissolved vs time curve.", "PLOT_PROFILE", "Compute % dissolution curve.", "vessel_ready")
      ),
      vivaQuestions = listOf(
        VivaCard("viva-p1", "Why must the volume of withdrawn sample be immediately replaced with equal volume of fresh medium?", "To maintain sink conditions (C < 0.1 to 0.2 Cs) and constant dissolution volume (900 mL).", "Recall"),
        VivaCard("viva-p2", "What is the physiological significance of testing in 0.1 N HCl?", "It mimics the acidic gastric fluid environment of the human stomach (pH 1.0–1.4).", "Application")
      ),
      safetyAlerts = listOf("Ensure electrical grounding of dissolution heating mantles; use eye protection."),
      expectedObservations = "The tablet disintegrates into fine granules within 3 minutes; drug concentration increases smoothly: 38% at 5 min, 72% at 15 min, 91% at 30 min, and 98% at 45 min, exceeding the USP Q=75% specification.",
      references = listOf("United States Pharmacopeia (USP) <711> Dissolution")
    ),

    // 2. Synthesis of Aspirin
    Experiment(
      id = "pharma-02-aspirin-synthesis",
      departmentId = "pharma",
      title = "Synthesis of Aspirin (Acetylsalicylic Acid)",
      level = "Undergraduate / Pharm-D",
      difficultyDots = 3,
      durationMinutes = 40,
      aim = "Synthesize acetylsalicylic acid by esterification of salicylic acid with acetic anhydride using concentrated sulfuric acid catalyst, followed by recrystallization from ethanol-water.",
      theoryMarkdown = "Aspirin is synthesized via acid-catalyzed esterification (O-acylation). The phenolic -OH group of salicylic acid attacks the electrophilic carbonyl carbon of acetic anhydride in the presence of trace H2SO4 catalyst. The intermediate eliminates acetic acid byproduct to yield acetylsalicylic acid. Purity is verified using FeCl3: unreacted salicylic acid produces an intense royal purple complex with Fe3+, while pure aspirin produces no color shift.",
      chemicalEquations = listOf(
        "C7H6O3 (Salicylic acid) + C4H6O3 (Acetic anhydride) --[H2SO4, 60°C]--> C9H8O4 (Aspirin) + CH3COOH",
        "Purity Check: Salicylic Acid + FeCl3 -> Purple Phenol-Fe3+ complex (Pure aspirin stays clear)"
      ),
      steps = listOf(
        ExperimentStep(1, "Place 2.00 g salicylic acid into a dry 250 mL Erlenmeyer flask.", "ADD_SALICYLIC", "Add salicylic acid to flask.", "vessel == CONICAL_FLASK"),
        ExperimentStep(2, "Add 5.0 mL acetic anhydride and 5 drops of concentrated H2SO4 catalyst.", "ADD_REACTANTS", "Add acetic anhydride and H2SO4.", "has_chemical(h2so4)"),
        ExperimentStep(3, "Heat the flask in a 60–65 °C water bath for 15 minutes to drive esterification.", "HEAT_WATER_BATH", "Heat mixture to 65 °C.", "temperature >= 60.0"),
        ExperimentStep(4, "Carefully add 20 mL ice-cold water to quench excess anhydride and precipitate crude aspirin crystals.", "QUENCH_WATER", "Add cold water to precipitate crystals.", "has_chemical(distilled_water)"),
        ExperimentStep(5, "Test a small crystal with 0.1 M FeCl3 solution: verify absence of purple coloration.", "TEST_PURITY", "Perform FeCl3 purity test.", "has_chemical(fecl3)")
      ),
      vivaQuestions = listOf(
        VivaCard("viva-p3", "Why is acetic anhydride used instead of glacial acetic acid in aspirin synthesis?", "Acetic anhydride is far more reactive and provides an irreversible acetylation without generating water that could hydrolyze the ester product.", "Analysis")
      ),
      safetyAlerts = listOf("Acetic anhydride and concentrated H2SO4 are corrosive lachrymators; prepare exclusively in a fume hood."),
      expectedObservations = "White crystalline needles of acetylsalicylic acid precipitate upon quenching with cold water. FeCl3 test remains pale yellow, confirming complete absence of free salicylic acid starting material.",
      references = listOf("Vogel's Practical Organic Chemistry, 5th Ed.")
    ),

    // 3. UV Assay of Paracetamol (Beer-Lambert)
    Experiment(
      id = "pharma-03-paracetamol-uv",
      departmentId = "pharma",
      title = "Spectrophotometric UV Assay of Paracetamol",
      level = "Undergraduate",
      difficultyDots = 2,
      durationMinutes = 25,
      aim = "Construct a calibration curve for paracetamol in 0.1 M NaOH at λmax 257 nm and determine the percent purity of commercial tablet samples using the Beer–Lambert Law.",
      theoryMarkdown = "The Beer–Lambert law establishes direct proportionality between absorbance (A) and chromophore concentration (c): A = ε * b * c = A(1%, 1cm) * b * c. In alkaline solution (0.1 M NaOH), paracetamol's phenolic proton is removed to form the phenolate anion, shifting the absorption maximum (bathochromic shift) to 257 nm with a specific absorbance A(1%, 1cm) of 715.",
      chemicalEquations = listOf(
        "Beer-Lambert Law: A = ε * b * c",
        "Bathochromic Ionization: C8H9NO2 + OH- -> [C8H8NO2]- (phenolate) + H2O (λmax = 257 nm)"
      ),
      steps = listOf(
        ExperimentStep(1, "Prepare standard stock solutions of paracetamol (2, 4, 6, 8, 10 µg/mL) in 0.1 M NaOH.", "PREP_STANDARDS", "Prepare standard dilutions.", "has_chemical(naoh)"),
        ExperimentStep(2, "Blank the UV-Vis spectrophotometer at 257 nm using 0.1 M NaOH reference cuvette.", "BLANK_UV", "Zero instrument with blank.", "vessel_ready"),
        ExperimentStep(3, "Measure absorbance of standard series and generate linear calibration curve (R^2 > 0.999).", "MEASURE_STANDARDS", "Record absorbance data.", "vessel_ready"),
        ExperimentStep(4, "Measure tablet sample solution and calculate assay content against claimed label amount.", "MEASURE_SAMPLE", "Determine sample concentration.", "vessel_ready")
      ),
      vivaQuestions = listOf(
        VivaCard("viva-p4", "Why does ionizing the phenolic group shift the absorption peak to longer wavelengths?", "Delocalization of negative oxygen charge into the aromatic ring lowers the HOMO-LUMO π->π* transition energy gap.", "Analysis")
      ),
      safetyAlerts = listOf("0.1 M NaOH is corrosive to corneal tissue; handle quartz cuvettes with gloves."),
      expectedObservations = "Linear calibration plot passing through the origin (A = 0.0715 * conc). Commercial tablet sample reads A = 0.536 at 7.5 µg/mL, corresponding to 99.4% label purity.",
      references = listOf("British Pharmacopoeia (BP) Volume II, Paracetamol Monograph")
    ),

    // 4. Tablet Disintegration
    Experiment(
      id = "pharma-04-tablet-disintegration",
      departmentId = "pharma",
      title = "Tablet Disintegration Testing (USP <701>)",
      level = "Undergraduate",
      difficultyDots = 2,
      durationMinutes = 25,
      aim = "Measure the disintegration time of uncoated and film-coated tablets in simulated gastric fluid at 37 °C using the standard basket-rack assembly.",
      theoryMarkdown = "Disintegration is the essential prerequisite step for tablet dissolution and subsequent systemic absorption. The USP apparatus oscillates a basket-rack assembly containing 6 cylindrical tubes with 10-mesh bottom wire screens through a 55 mm stroke distance at 29–32 cycles per minute. Uncoated tablets must break down into particles capable of passing through the mesh within 15 minutes.",
      chemicalEquations = listOf(
        "Superdisintegrant Mechanism: Capillary water uptake (wicking) + rapid particle swelling pressure",
        "USP Limit: Disintegration complete within 15 min for conventional immediate-release tablets"
      ),
      steps = listOf(
        ExperimentStep(1, "Place 6 tablets into the cylindrical tubes of the basket-rack assembly.", "LOAD_TABLETS", "Load tablets into tubes.", "vessel_ready"),
        ExperimentStep(2, "Immerse basket into 1 L beaker of distilled water maintained at 37.0 °C.", "IMMERSE_BASKET", "Immerse in water bath at 37 °C.", "temperature >= 35.0"),
        ExperimentStep(3, "Activate motor oscillation at 30 cycles per minute and start timer.", "START_OSCILLATION", "Start basket motor.", "stirrer_active == true"),
        ExperimentStep(4, "Record time when all tablets have completely disintegrated and fallen through the bottom screen.", "RECORD_TIME", "Log disintegration completion time.", "vessel_ready")
      ),
      vivaQuestions = listOf(
        VivaCard("viva-p5", "What is the function of fluted plastic auxiliary disks placed on top of tablets?", "They prevent buoyant tablets from floating out and provide gentle mechanical rubbing to simulate peristaltic action.", "Recall")
      ),
      safetyAlerts = listOf("Keep fingers clear of moving mechanical basket arm."),
      expectedObservations = "Uncoated tablets swell and disintegrate into soft granular particles within 4 minutes and 15 seconds, well within the 15-minute pharmacopeial limit.",
      references = listOf("USP <701> Disintegration Standards")
    ),

    // 5. Limit Test for Chlorides
    Experiment(
      id = "pharma-05-limit-test-chlorides",
      departmentId = "pharma",
      title = "Pharmacopoeial Limit Test for Chlorides",
      level = "Undergraduate",
      difficultyDots = 2,
      durationMinutes = 20,
      aim = "Perform a semiquantitative nephelometric limit test on active pharmaceutical ingredients (APIs) to ensure chloride impurity is below the pharmacopeial threshold (100 ppm).",
      theoryMarkdown = "Limit tests determine whether trace impurities in pharmaceutical compounds lie within safe regulatory thresholds. In dilute nitric acid medium, trace chloride ions react with silver nitrate to precipitate insoluble silver chloride (AgCl): Cl-(aq) + Ag+(aq) -> AgCl(s)↓. The opalescence (turbidity) developed in the test Nessler cylinder is visually compared against a standard cylinder prepared from known chloride concentration.",
      chemicalEquations = listOf(
        "Cl-(aq) [trace impurity] + AgNO3(aq) --[dil. HNO3]--> AgCl(s)↓ [opalescence] + NO3-(aq)",
        "Pass Criterion: Opalescence_test <= Opalescence_standard"
      ),
      steps = listOf(
        ExperimentStep(1, "Place two 50 mL Nessler cylinders (marked 'Test' and 'Standard') on black bench surface.", "SETUP_CYLINDERS", "Prepare Nessler cylinders.", "vessel == MEASURING_CYLINDER"),
        ExperimentStep(2, "In 'Standard', add 1.0 mL standard chloride solution (0.05845% NaCl) and 10 mL dilute HNO3.", "PREP_STANDARD", "Prepare standard chloride.", "has_chemical(nacl) && has_chemical(hno3)"),
        ExperimentStep(3, "In 'Test', dissolve 1.0 g pharmaceutical sample in 10 mL dilute HNO3.", "PREP_TEST", "Dissolve sample in HNO3.", "has_chemical(hno3)"),
        ExperimentStep(4, "Add 1.0 mL 0.1 M AgNO3 to both cylinders, dilute with water to 50 mL mark, stir, and wait 5 min.", "ADD_AGNO3", "Add AgNO3 and mix.", "has_chemical(agno3)"),
        ExperimentStep(5, "View down the axis against black background: confirm test opalescence is less intense than standard.", "COMPARE_OPALESCENCE", "Compare turbidity visually.", "vessel_ready")
      ),
      vivaQuestions = listOf(
        VivaCard("viva-p6", "Why is dilute nitric acid added to the limit test for chlorides?", "HNO3 prevents precipitation of other acid-soluble silver salts like silver carbonate, phosphate, or hydroxide.", "Analysis")
      ),
      safetyAlerts = listOf("Silver nitrate stains skin black upon UV exposure; wear nitrile gloves."),
      expectedObservations = "The standard Nessler cylinder shows a distinct faint opalescent milkiness. The API test sample shows minimal turbidity, confirming chloride content is well below 100 ppm.",
      references = listOf("Indian Pharmacopoeia (IP) Appendix 13, Limit Tests")
    ),

    // 6. Acid-Neutralizing Capacity of Antacids
    Experiment(
      id = "pharma-06-antacid-capacity",
      departmentId = "pharma",
      title = "Acid-Neutralizing Capacity (ANC) of Antacids",
      level = "Undergraduate",
      difficultyDots = 2,
      durationMinutes = 30,
      aim = "Determine the acid-neutralizing capacity (mEq HCl neutralized per gram of antacid) of commercial antacid formulations via back-titration against standard NaOH.",
      theoryMarkdown = "Antacids (containing CaCO3, Mg(OH)2, Al(OH)3, or NaHCO3) relieve gastric hyperacidity. Because antacid powders dissolve slowly, a back-titration is performed: a known excess of standard 1.0 M HCl is added to react completely with all neutralizing bases: CaCO3 + 2HCl -> CaCl2 + H2O + CO2↑. The remaining unreacted HCl is then back-titrated with standardized 0.50 M NaOH to a phenolphthalein or pH 3.5 endpoint: ANC (mEq/g) = (V_HCl * N_HCl - V_NaOH * N_NaOH) / sample weight.",
      chemicalEquations = listOf(
        "Neutralization: CaCO3(s) + 2HCl(aq) -> CaCl2(aq) + H2O(l) + CO2(g)↑",
        "Back-Titration: Residual HCl(aq) + NaOH(aq) -> NaCl(aq) + H2O(l)",
        "ANC Formula: mEq = (Volume_HCl * Normality_HCl) - (Volume_NaOH * Normality_NaOH)"
      ),
      steps = listOf(
        ExperimentStep(1, "Weigh out 1.00 g finely powdered antacid tablet into a 250 mL conical flask.", "WEIGH_ANTACID", "Weigh antacid powder.", "has_chemical(caco3)"),
        ExperimentStep(2, "Add exactly 30.0 mL of 1.00 M HCl with precision pipette; stir magnetically for 10 minutes.", "ADD_EXCESS_ACID", "Add 30 mL HCl to react with antacid.", "has_chemical(hcl)"),
        ExperimentStep(3, "Add 3 drops phenolphthalein indicator and note the residual acidic solution.", "ADD_INDICATOR", "Add phenolphthalein indicator.", "has_chemical(phenolphthalein)"),
        ExperimentStep(4, "Back-titrate unreacted acid with 0.50 M NaOH until a permanent pale pink hue persists.", "BACK_TITRATE", "Titrate excess acid with NaOH.", "has_chemical(naoh) && ph >= 8.2"),
        ExperimentStep(5, "Calculate ANC: typically 18.4 mEq HCl neutralized per gram of tablet.", "CALC_ANC", "Compute mEq neutralizing capacity.", "vessel_ready")
      ),
      vivaQuestions = listOf(
        VivaCard("viva-p7", "Why is back-titration necessary rather than direct titration with HCl?", "Solid antacid bases dissolve slowly and heterogeneous reaction kinetics make direct visual endpoint detection inaccurate.", "Recall")
      ),
      safetyAlerts = listOf("Avoid inhaling fine antacid or carbonate dust."),
      expectedObservations = "Vigorous fizzing as CO2 evolves upon adding 1 M HCl. Back-titrating requires 23.2 mL of 0.5 M NaOH, yielding an ANC value of 18.4 mEq/g.",
      references = listOf("USP <301> Acid-Neutralizing Capacity")
    )
  )
}
