package com.example.data.experiments

import com.example.data.model.Experiment
import com.example.data.model.ExperimentStep
import com.example.data.model.VivaCard

object FoodExperiments {

  val list: List<Experiment> = listOf(
    // 1. Milk Adulteration Tests
    Experiment(
      id = "food-01-milk-adulteration",
      departmentId = "food",
      title = "Screening for Chemical Adulterants in Milk",
      level = "Undergraduate",
      difficultyDots = 2,
      durationMinutes = 25,
      aim = "Detect illegal adulterants in commercial raw milk samples: starch/flour (iodine test), detergent/urea, and neutralizers (rosalic acid / bromothymol blue).",
      theoryMarkdown = "Adulteration of milk with starch increases solids-not-fat (SNF) viscosity, while urea and ammonium salts elevate apparent protein readings. Neutralizers (NaOH, Na2CO3, NaHCO3) are illicitly added to souring milk to mask acidity. Starch is detected using Lugol's iodine (amylose-iodine helical complex, deep dark blue). Neutralizers are detected via alkaline pH indicators (rosalic acid rose-red or bromothymol blue royal blue at pH > 7.6).",
      chemicalEquations = listOf(
        "Starch Adulteration: Amylose + I3- -> [Starch-Triiodide] complex [Deep Blue-Black]",
        "Neutralizer Test: Milk + Rosalic Acid (pH > 7.6) -> Intense Rose-Red Color"
      ),
      steps = listOf(
        ExperimentStep(1, "Place 3 clean test tubes in rack labelled Sample A, Sample B, and Control.", "SETUP_TUBES", "Prepare test tubes.", "vessel == TEST_TUBE"),
        ExperimentStep(2, "Pipette 5.0 mL milk into each tube and boil for 2 minutes to gelatinize starch.", "BOIL_MILK", "Heat milk sample.", "temperature >= 70.0"),
        ExperimentStep(3, "Cool and add 2 drops of Iodine solution to Tube 1: observe immediate deep blue-black in adulterated milk.", "TEST_STARCH", "Add iodine indicator.", "has_chemical(ki)"),
        ExperimentStep(4, "Add 1 mL of 0.1% Rosalic Acid (or Bromothymol Blue) to Tube 2: observe intense rose-red/royal blue if neutralizer present.", "TEST_NEUTRALIZER", "Add alkaline indicator.", "has_chemical(bromothymol_blue) && ph >= 7.6")
      ),
      vivaQuestions = listOf(
        VivaCard("viva-f1", "Why do unscrupulous suppliers add sodium bicarbonate or carbonate to milk?", "To neutralize lactic acid produced by bacterial fermentation, artificially reducing titratable acidity to pass incoming quality checks.", "Recall")
      ),
      safetyAlerts = listOf("Wear safety glasses; hot milk can scald upon boiling."),
      expectedObservations = "Control pure milk remains creamy yellowish-white upon iodine addition. Starch-adulterated milk turns an immediate unmistakable deep indigo blue.",
      references = listOf("FSSAI Manual of Methods of Analysis of Foods: Milk and Milk Products")
    ),

    // 2. Vitamin C by Iodometric Titration
    Experiment(
      id = "food-02-vitamin-c-titration",
      departmentId = "food",
      title = "Quantification of Vitamin C in Citrus Juice",
      level = "High School / College",
      difficultyDots = 2,
      durationMinutes = 25,
      aim = "Determine the L-ascorbic acid (Vitamin C) content in fresh orange and lemon juices using redox iodometric titration with starch indicator.",
      theoryMarkdown = "Ascorbic acid (C6H8O6) is a mild reducing agent that is oxidized to dehydroascorbic acid (C6H6O6) by iodine (I2). In iodometric titration, iodine is generated or titrated into the juice sample: C6H8O6 + I2 -> C6H6O6 + 2I- + 2H+. As long as ascorbic acid is present, iodine is consumed immediately. At the equivalence point, the first excess trace drop of I2 binds with the amylose helical structure of starch, yielding an unmistakable persistent dark blue-black endpoint.",
      chemicalEquations = listOf(
        "Ascorbic Acid Redox: C6H8O6(aq) + I2(aq) -> C6H6O6(aq) + 2I-(aq) + 2H+(aq)",
        "Endpoint Indication: Free I2 + I- <=> I3- + Starch -> [Starch-I3-] [Deep Blue-Black]"
      ),
      steps = listOf(
        ExperimentStep(1, "Filter 20.0 mL freshly squeezed orange juice into a 250 mL conical flask.", "PREP_JUICE", "Measure fruit juice sample.", "vessel == CONICAL_FLASK"),
        ExperimentStep(2, "Add 5.0 mL 1.0 M dilute sulfuric acid and 2.0 mL of 1% starch indicator.", "ADD_ACID_STARCH", "Add acid and starch indicator.", "has_chemical(h2so4) && has_chemical(starch_solution)"),
        ExperimentStep(3, "Fill burette with standard 0.005 M Iodine solution.", "FILL_IODINE", "Fill burette with iodine.", "has_chemical(ki)"),
        ExperimentStep(4, "Titrate dropwise while gently swirling until a permanent dark navy-blue color persists for 30 s.", "TITRATE_VIT_C", "Titrate to dark blue endpoint.", "has_chemical(ki) && has_chemical(starch_solution)")
      ),
      vivaQuestions = listOf(
        VivaCard("viva-f2", "Why must the titration be performed rapidly and at room temperature?", "Ascorbic acid is susceptible to rapid aerial oxidation by dissolved oxygen, especially when heated or exposed to bright light.", "Analysis")
      ),
      safetyAlerts = listOf("Sulfuric acid is corrosive; measure with pipette filler."),
      expectedObservations = "The yellow citrus juice turns dark olive-blue at the endpoint (approx 14.8 mL titer for fresh orange juice, equating to 52 mg Vitamin C per 100 mL).",
      references = listOf("AOAC Official Method 967.21: Ascorbic Acid in Vitamin Preparations and Juices")
    ),

    // 3. Protein by Biuret Assay
    Experiment(
      id = "food-03-biuret-protein",
      departmentId = "food",
      title = "Colorimetric Protein Estimation (Biuret Method)",
      level = "Undergraduate",
      difficultyDots = 2,
      durationMinutes = 25,
      aim = "Determine the total soluble protein concentration in egg albumin or bovine serum albumin (BSA) solutions using the alkaline copper Biuret reaction at 540 nm.",
      theoryMarkdown = "The Biuret reaction is specific for peptide bonds. Under alkaline conditions, copper(II) ions (Cu2+) coordinate with the unshared electron pairs of four adjacent peptide nitrogens from two peptide backbones, forming a distinctive square-planar violet-purple chelate complex. The intensity of the violet color is directly proportional to the number of peptide bonds present, measured spectrophotometrically at 540 nm according to Beer's Law.",
      chemicalEquations = listOf(
        "Biuret Chelate: Cu2+(aq) + 4 -CO-NH- (peptide bonds) + 2OH- -> [Cu(Peptide)4]2- [Deep Violet-Purple]",
        "Spectrophotometric reading at λmax = 540 nm"
      ),
      steps = listOf(
        ExperimentStep(1, "Prepare a series of test tubes with standard BSA solutions (1 to 10 mg/mL).", "SETUP_STANDARDS", "Prepare protein standards.", "vessel == TEST_TUBE"),
        ExperimentStep(2, "Add 4.0 mL of alkaline Biuret reagent (CuSO4 + sodium potassium tartrate in NaOH) to each tube.", "ADD_BIURET", "Add alkaline copper reagent.", "has_chemical(cuso4) && has_chemical(naoh)"),
        ExperimentStep(3, "Incubate at room temperature for 20 minutes for full chromophore coordination.", "INCUBATE_COLOR", "Allow color development.", "vessel_ready"),
        ExperimentStep(4, "Read absorbance at 540 nm against reagent blank; calculate unknown protein concentration.", "READ_ABSORBANCE", "Measure 540 nm absorbance.", "vessel_ready")
      ),
      vivaQuestions = listOf(
        VivaCard("viva-f3", "Why is sodium potassium tartrate included in the Biuret reagent?", "It acts as a chelating stabilizer that prevents the precipitation of copper(II) as insoluble copper hydroxide (Cu(OH)2) in the strongly alkaline solution.", "Analysis")
      ),
      safetyAlerts = listOf("Biuret reagent contains caustic NaOH; rinse splashes with water immediately."),
      expectedObservations = "The light blue copper solution transforms into a brilliant royal violet-purple color, with absorbance increasing linearly with protein concentration.",
      references = listOf("Gornall, A. G. et al. Determination of Serum Proteins by Means of the Biuret Reaction")
    ),

    // 4. Starch & Reducing Sugars (Benedict's & Iodine)
    Experiment(
      id = "food-04-carbohydrates-benedict",
      departmentId = "food",
      title = "Carbohydrate Profiling: Benedict's & Iodine Tests",
      level = "High School / College",
      difficultyDots = 2,
      durationMinutes = 20,
      aim = "Classify unknown dietary carbohydrates as polysaccharides (starch) or reducing sugars (glucose, maltose) using Iodine and Benedict's reduction tests.",
      theoryMarkdown = "Reducing carbohydrates contain free hemiacetal or hemiketal groups with an active carbonyl capable of reducing alkaline cupric ions (Cu2+) to cuprous oxide (Cu2O). Heating reducing sugars with Benedict's reagent produces an insoluble brick-red cuprous oxide precipitate: R-CHO + 2Cu2+ + 5OH- -> R-COO- + Cu2O(s)↓ + 3H2O. Polysaccharides like starch do not reduce Benedict's reagent, but bind triiodide to yield a vivid dark blue complex.",
      chemicalEquations = listOf(
        "Benedict's Reduction: R-CHO + 2Cu2+(citrate) + 4OH- --[Heat]--> R-COOH + Cu2O(s)↓ [Brick Red] + 2H2O",
        "Amylose Complexation: Starch + I3- -> [Starch-I3-] [Deep Blue-Black]"
      ),
      steps = listOf(
        ExperimentStep(1, "Place 3 test tubes containing Glucose, Starch, and Water (control).", "SETUP_TUBES", "Prepare carbohydrate tubes.", "vessel == TEST_TUBE"),
        ExperimentStep(2, "Test 1 mL of each solution with 2 drops of Iodine solution: note instant blue in Starch.", "TEST_IODINE", "Add iodine solution.", "has_chemical(ki)"),
        ExperimentStep(3, "To fresh aliquots, add 2 mL of Benedict's reagent (CuSO4 in alkaline sodium citrate).", "ADD_BENEDICT", "Add Benedict's reagent.", "has_chemical(cuso4) && has_chemical(na2co3)"),
        ExperimentStep(4, "Immerse in boiling water bath for 3–5 minutes: observe green -> yellow -> dense brick-red precipitate in glucose.", "BOIL_BENEDICT", "Heat tubes in boiling water bath.", "temperature >= 75.0")
      ),
      vivaQuestions = listOf(
        VivaCard("viva-f4", "Why does sucrose yield a negative Benedict's test unless hydrolyzed?", "Sucrose is a non-reducing disaccharide because the anomeric carbons of both glucose and fructose are locked in the glycosidic bond.", "Recall")
      ),
      safetyAlerts = listOf("Boiling test tubes can violently eject hot liquid (bumping); point tube mouths away from people."),
      expectedObservations = "Glucose displays a color progression from clear cyan blue through green, orange, and finally an opaque brick-red precipitate. Starch remains clear cyan with Benedict's, but flashes deep blue with iodine.",
      references = listOf("Plummer, D. T. An Introduction to Practical Biochemistry")
    ),

    // 5. Peroxide Value of Edible Oils
    Experiment(
      id = "food-05-peroxide-value",
      departmentId = "food",
      title = "Rancidity & Peroxide Value of Edible Oils",
      level = "Undergraduate",
      difficultyDots = 3,
      durationMinutes = 30,
      aim = "Quantify the primary oxidative rancidity (hydroperoxide content) of stored cooking oil by iodometric titration against 0.01 N sodium thiosulfate.",
      theoryMarkdown = "Lipid autoxidation involves free-radical attack on unsaturated fatty acids, generating lipid hydroperoxides (ROOH). In glacial acetic acid-chloroform medium, hydroperoxides oxidize iodide ions to elemental iodine: ROOH + 2I- + 2H+ -> ROH + I2 + H2O. The liberated iodine is titrated with standardized sodium thiosulfate: I2 + 2S2O3 2- -> 2I- + S4O6 2-. Peroxide value (PV) is reported as milliequivalents of active oxygen per kilogram of oil (mEq/kg). Fresh oil has PV < 5 mEq/kg; rancid oil exceeds 10–20 mEq/kg.",
      chemicalEquations = listOf(
        "Peroxide Oxidation: ROOH + 2H+ + 2I- -> ROH + H2O + I2",
        "Thiosulfate Titration: I2 + 2Na2S2O3 -> 2NaI + Na2S4O6",
        "PV (mEq/kg) = (V_titre [mL] * N_thiosulfate * 1000) / Mass_oil [g]"
      ),
      steps = listOf(
        ExperimentStep(1, "Weigh 5.00 g of stored cooking oil into a 250 mL stoppered conical flask.", "WEIGH_OIL", "Measure oil sample.", "vessel == CONICAL_FLASK"),
        ExperimentStep(2, "Dissolve oil in 30.0 mL of glacial acetic acid solvent mixture.", "DISSOLVE_OIL", "Add acetic acid solvent.", "has_chemical(ch3cooh)"),
        ExperimentStep(3, "Add 0.5 mL saturated Potassium Iodide (KI) solution, stopper, and swirl in the dark for 1 minute.", "ADD_KI", "Add potassium iodide in the dark.", "has_chemical(ki)"),
        ExperimentStep(4, "Add 30 mL distilled water and 1 mL starch indicator: solution turns purple-blue.", "ADD_STARCH", "Add water and starch.", "has_chemical(distilled_water) && has_chemical(starch_solution)"),
        ExperimentStep(5, "Titrate with 0.010 N Na2S2O3 until the blue color completely disappears.", "TITRATE_PV", "Titrate with thiosulfate to colorless.", "has_chemical(na2s2o3)")
      ),
      vivaQuestions = listOf(
        VivaCard("viva-f5", "Why must the reaction with KI occur in the dark?", "Light accelerates the photochemical oxidation of iodide ions by atmospheric oxygen, which would artificially inflate the peroxide value.", "Analysis")
      ),
      safetyAlerts = listOf("Glacial acetic acid is corrosive; work under an exhaust fume hood."),
      expectedObservations = "Liberated iodine gives a dark amber color upon KI addition, turning deep blue with starch. Titration with 0.01 N Na2S2O3 discharges the blue color cleanly to pale yellow-white at 4.2 mL (PV = 8.4 mEq/kg).",
      references = listOf("AOCS Official Method Cd 8-53: Peroxide Value Acetic Acid-Isooctane Method")
    ),

    // 6. Food Preservation Factors
    Experiment(
      id = "food-06-preservation-factors",
      departmentId = "food",
      title = "Food Preservation: pH, Water Activity & Osmosis",
      level = "High School / College",
      difficultyDots = 2,
      durationMinutes = 25,
      aim = "Evaluate the antimicrobial efficacy of lowering pH (pickling with acetic acid) and increasing osmotic pressure (high NaCl and sugar) on microbial spoilage inhibition.",
      theoryMarkdown = "Hurdle technology combines preservation factors to inhibit microbial growth. High salt (NaCl >= 10%) or sugar concentrations lower water activity (aw) and create a hypertonic environment, causing plasmolysis of microbial cells due to osmotic water efflux. Acetic acid (pH < 4.0) permeates microbial membranes in undissociated form, collapsing the transmembrane proton gradient (ΔpH) and acidifying the intracellular cytoplasm.",
      chemicalEquations = listOf(
        "Osmotic Pressure: Π = i * M * R * T (Hypertonic plasmolysis)",
        "Membrane Permeation: CH3COOH(ext) <=> CH3COOH(cytoplasm) -> CH3COO- + H+ [Denaturing enzymes]"
      ),
      steps = listOf(
        ExperimentStep(1, "Prepare 4 tubes with nutrient broth: Tube 1 (Control), Tube 2 (10% NaCl), Tube 3 (0.5 M Acetic Acid, pH 3.2), Tube 4 (20% Sugar).", "SETUP_TUBES", "Prepare preservation media.", "vessel == TEST_TUBE"),
        ExperimentStep(2, "Inoculate each tube with 0.1 mL active yeast/bacterial broth culture.", "INOCULATE_TUBES", "Inoculate test tubes.", "vessel_ready"),
        ExperimentStep(3, "Measure initial optical density and pH across all treatments.", "MEASURE_INITIAL", "Record baseline readings.", "vessel_ready"),
        ExperimentStep(4, "Incubate at 30 °C for 48 hours; observe turbidity inhibition in acid and salt tubes.", "CHECK_GROWTH", "Assess growth inhibition.", "vessel_ready")
      ),
      vivaQuestions = listOf(
        VivaCard("viva-f6", "What is the critical pH threshold below which Clostridium botulinum spores cannot germinate?", "pH 4.6 (the regulatory boundary separating low-acid from acid food canning).", "Recall")
      ),
      safetyAlerts = listOf("Properly sterilize spoiled food test cultures before disposal."),
      expectedObservations = "Control tube shows heavy turbid microbial growth (OD600 > 1.1). Tubes with 10% NaCl and 0.5 M Acetic Acid remain clear with zero visible turbidity.",
      references = listOf("Jay, J. M. Modern Food Microbiology, 7th Ed.")
    )
  )
}
