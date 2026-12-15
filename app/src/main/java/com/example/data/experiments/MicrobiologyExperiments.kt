package com.example.data.experiments

import com.example.data.model.Experiment
import com.example.data.model.ExperimentStep
import com.example.data.model.VivaCard

object MicrobiologyExperiments {

  val list: List<Experiment> = listOf(
    // 1. Gram Staining
    Experiment(
      id = "micro-01-gram-staining",
      departmentId = "microbiology",
      title = "Differential Gram Staining Technique",
      level = "Undergraduate / Medical",
      difficultyDots = 3,
      durationMinutes = 35,
      aim = "Differentiate bacterial species into Gram-positive (purple) and Gram-negative (pink) based on cell wall peptidoglycan thickness and alcohol decolorization resistance.",
      theoryMarkdown = "Gram staining is the fundamental differential staining procedure in microbiology. Gram-positive bacteria possess a thick peptidoglycan wall (20–80 nm) with teichoic acids that traps the crystal violet-iodine (CV-I) complex upon ethanol decolorization. Gram-negative bacteria have a thinner peptidoglycan layer (2–7 nm) surrounded by an outer lipopolysaccharide (LPS) membrane. Ethanol dissolves the outer lipid bilayer and washes out the primary dye, allowing the pink counterstain (safranin) to stain the colorless cells.",
      chemicalEquations = listOf(
        "Primary Stain: Crystal Violet (hexamethylpararosaniline chloride)",
        "Mordant: Gram's Iodine (I2 + KI -> I3- binding crystal violet)",
        "Decolorizer: 95% Ethanol (dissolves lipid LPS layer in Gram-negative)",
        "Counterstain: Safranin O (stains decolorized Gram-negative pink/red)"
      ),
      steps = listOf(
        ExperimentStep(1, "Prepare a thin bacterial smear on a glass slide and heat-fix over Bunsen flame.", "HEAT_FIX", "Pass glass slide through flame.", "vessel_ready"),
        ExperimentStep(2, "Flood smear with Crystal Violet primary stain for 60 seconds; gently rinse with water.", "ADD_CV", "Apply primary stain.", "has_chemical(distilled_water)"),
        ExperimentStep(3, "Apply Gram's Iodine mordant for 60 seconds to crosslink crystal violet into insoluble complex.", "ADD_IODINE", "Apply iodine mordant.", "has_chemical(ki)"),
        ExperimentStep(4, "Decolorize with 95% Ethanol for exactly 10–15 seconds until runoff is clear; immediately rinse.", "DECOLORIZE", "Apply ethanol carefully.", "has_chemical(ethanol)"),
        ExperimentStep(5, "Counterstain with Safranin for 45 seconds, rinse, blot dry, and examine under 100x oil immersion.", "SAFRANIN", "Apply safranin counterstain.", "vessel_ready")
      ),
      vivaQuestions = listOf(
        VivaCard("viva-m1", "What occurs if the ethanol decolorization step is performed for too long?", "Over-decolorization strips the crystal violet-iodine complex even from Gram-positive cells, causing them to falsely appear pink/Gram-negative.", "Analysis"),
        VivaCard("viva-m2", "What is the biochemical role of iodine in Gram staining?", "Iodine acts as a chemical mordant, forming large, insoluble crystal violet-iodine (CV-I) complexes within the cell wall.", "Recall")
      ),
      safetyAlerts = listOf("Ethanol is flammable; keep away from open Bunsen flames during slide preparation."),
      expectedObservations = "Gram-positive Staphylococcus aureus appear as rich royal violet/purple cocci in clusters. Gram-negative Escherichia coli appear as delicate pink/red bacilli rods.",
      references = listOf("Prescott's Microbiology, Laboratory Manual")
    ),

    // 2. Streak Plate Isolation
    Experiment(
      id = "micro-02-streak-plate",
      departmentId = "microbiology",
      title = "Streak Plate Technique: Pure Culture Isolation",
      level = "Undergraduate",
      difficultyDots = 2,
      durationMinutes = 25,
      aim = "Isolate discrete, single clonal bacterial colonies from a mixed suspension using the quadrant streaking pattern on nutrient agar.",
      theoryMarkdown = "The quadrant streak plate is the standard mechanical dilution method to isolate pure cultures. An inoculating loop is flamed to incandescence, cooled, and dipped into the mixed culture. By streaking consecutively across four quadrants—flaming the loop between each quadrant—the bacterial cell density is sequentially diluted until individual, isolated cells deposit on the agar surface to produce clonal colonies.",
      chemicalEquations = listOf(
        "Sterilization: Bunsen flame incandescence (dry heat >500 °C)",
        "Dilution Gradient: Q1 (confluent lawn) -> Q2 -> Q3 -> Q4 (isolated CFU colonies)"
      ),
      steps = listOf(
        ExperimentStep(1, "Flame the inoculating nichrome loop in the blue flame until red-hot; allow to cool for 15 s.", "FLAME_LOOP", "Sterilize loop in flame.", "vessel_ready"),
        ExperimentStep(2, "Aseptically pick a loopful of mixed bacterial broth culture.", "PICK_INOCULUM", "Dip into sample.", "vessel_ready"),
        ExperimentStep(3, "Streak back and forth across Quadrant 1 of the sterile nutrient agar Petri dish.", "STREAK_Q1", "Inoculate quadrant 1.", "vessel == PETRI_DISH"),
        ExperimentStep(4, "Re-flame loop, rotate dish 90°, draw 2 lines from Q1 and spread across Quadrant 2.", "STREAK_Q2", "Inoculate quadrant 2.", "vessel == PETRI_DISH"),
        ExperimentStep(5, "Repeat for Quadrant 3 and 4; incubate plate inverted at 37 °C for 24 hours.", "INCUBATE", "Place in incubator.", "vessel == PETRI_DISH")
      ),
      vivaQuestions = listOf(
        VivaCard("viva-m3", "Why must agar plates always be incubated inverted (lid down)?", "To prevent condensation droplets forming on the lid from dripping onto the agar surface and smearing distinct colonies.", "Recall")
      ),
      safetyAlerts = listOf("Aseptic technique required; keep plates covered as much as possible to avoid airborne contamination."),
      expectedObservations = "Quadrant 1 displays confluent bacterial lawn. Quadrant 4 displays well-isolated, distinct circular colonies suitable for subculturing.",
      references = listOf("Benson's Microbiological Applications")
    ),

    // 3. Serial Dilution & CFU Count
    Experiment(
      id = "micro-03-serial-dilution",
      departmentId = "microbiology",
      title = "Serial Dilution & Viable CFU Enumeration",
      level = "Undergraduate",
      difficultyDots = 3,
      durationMinutes = 35,
      aim = "Enumerate viable bacterial population density in a culture using tenfold serial dilutions and spread plating, calculating Colony Forming Units (CFU/mL).",
      theoryMarkdown = "Serial dilution sequentially reduces microbial concentration in known tenfold factors (10^-1 through 10^-6). Aliquots (0.1 mL) of each dilution are plated onto nutrient agar. Plates with between 30 and 300 colonies are chosen for statistical validity: CFU/mL = (Number of Colonies) / (Volume Plated [mL] * Dilution Factor).",
      chemicalEquations = listOf(
        "Dilution Factor (DF) = V_sample / (V_sample + V_diluent) = 1.0 mL / 10.0 mL = 10^-1",
        "Viable Titer = (CFU count) / (0.1 mL * 10^-DF) = CFU/mL"
      ),
      steps = listOf(
        ExperimentStep(1, "Arrange 6 sterile test tubes each containing 9.0 mL sterile saline diluent.", "SETUP_TUBES", "Prepare dilution blanks.", "vessel == TEST_TUBE"),
        ExperimentStep(2, "Pipette 1.0 mL culture into Tube 1 (10^-1 dilution) and mix thoroughly.", "DILUTE_1", "Make 10^-1 dilution.", "has_chemical(distilled_water)"),
        ExperimentStep(3, "Transfer 1.0 mL from Tube 1 to Tube 2 (10^-2), continuing through to Tube 6 (10^-6).", "SERIAL_TRANSFER", "Complete serial dilutions.", "vessel == TEST_TUBE"),
        ExperimentStep(4, "Spread plate 0.1 mL of 10^-4, 10^-5, and 10^-6 dilutions onto agar Petri dishes.", "SPREAD_PLATE", "Inoculate agar plates.", "vessel == PETRI_DISH"),
        ExperimentStep(5, "Count colonies on the 10^-5 plate (e.g. 142 CFU) and calculate titer: 1.42 x 10^8 CFU/mL.", "CALC_CFU", "Enumerate colonies.", "vessel_ready")
      ),
      vivaQuestions = listOf(
        VivaCard("viva-m4", "Why are plates with fewer than 30 or greater than 300 colonies excluded from calculation?", "Below 30 colonies sampling error is statistically too high; above 300 overcrowding causes colony overlap and nutrient competition.", "Recall")
      ),
      safetyAlerts = listOf("Sterilize all pipette tips and contaminated tubes via autoclave protocols."),
      expectedObservations = "Countable discrete round colonies on the 10^-5 dilution plate (approx 120–160 colonies), yielding an accurate bacterial density of ~1.4 x 10^8 CFU/mL.",
      references = listOf("Standard Methods for the Examination of Dairy Products, APHA")
    ),

    // 4. Kirby-Bauer Antibiotic Sensitivity
    Experiment(
      id = "micro-04-kirby-bauer",
      departmentId = "microbiology",
      title = "Kirby–Bauer Antibiotic Susceptibility Test",
      level = "Undergraduate / Medical",
      difficultyDots = 3,
      durationMinutes = 30,
      aim = "Evaluate the antibiotic susceptibility profile of clinical bacterial isolates against Ampicillin, Tetracycline, and Ciprofloxacin by measuring zones of inhibition on Mueller-Hinton agar.",
      theoryMarkdown = "The Kirby–Bauer disk diffusion method standardizes susceptibility testing according to CLSI guidelines. A standardized bacterial suspension (0.5 McFarland, ~1.5 x 10^8 CFU/mL) is swabbed as a confluent lawn on Mueller-Hinton agar (4 mm depth, pH 7.2–7.4). Paper disks impregnated with known antibiotic concentrations are placed. As the drug diffuses outward radially, a concentration gradient forms. Bacterial growth is inhibited wherever local drug concentration exceeds the Minimal Inhibitory Concentration (MIC), producing a clear circular zone of inhibition.",
      chemicalEquations = listOf(
        "Diffusion Flux: J = -D * (dC/dr)   [Fick's First Law of Radial Diffusion]",
        "Zone Threshold: Edge of zone marks position where C(r,t) = MIC"
      ),
      steps = listOf(
        ExperimentStep(1, "Swab Mueller-Hinton agar plate with 0.5 McFarland bacterial suspension to create a uniform lawn.", "INOCULATE_LAWN", "Swab Mueller-Hinton plate.", "vessel == PETRI_DISH"),
        ExperimentStep(2, "Dispense antibiotic disks (Ampicillin 10 µg, Tetracycline 30 µg, Ciprofloxacin 5 µg) evenly spaced.", "APPLY_DISKS", "Place antibiotic discs.", "vessel == PETRI_DISH"),
        ExperimentStep(3, "Invert and incubate at 35 °C for 16–18 hours.", "INCUBATE_PLATE", "Incubate plate.", "vessel == PETRI_DISH"),
        ExperimentStep(4, "Measure zone diameters in millimeters using a vernier caliper and compare with CLSI standard tables.", "MEASURE_ZONES", "Read zone diameters.", "vessel_ready")
      ),
      vivaQuestions = listOf(
        VivaCard("viva-m5", "Why must the agar depth strictly be 4 mm?", "If agar is too thin (<4 mm), the antibiotic diffuses faster laterally, giving falsely large zones; if too thick (>4 mm), zones are falsely small.", "Application")
      ),
      safetyAlerts = listOf("Handle potential antibiotic-resistant pathogens under biosafety cabinet precautions."),
      expectedObservations = "Clear circular halo zones of inhibition surrounding antibiotic disks: Ampicillin (14 mm, Resistant), Tetracycline (22 mm, Intermediate), Ciprofloxacin (28 mm, Susceptible).",
      references = listOf("CLSI M100 Performance Standards for Antimicrobial Susceptibility Testing")
    ),

    // 5. Bacterial Growth Curve
    Experiment(
      id = "micro-05-growth-curve",
      departmentId = "microbiology",
      title = "Bacterial Growth Kinetics & Turbidimetry",
      level = "Undergraduate",
      difficultyDots = 3,
      durationMinutes = 35,
      aim = "Track the four growth phases (lag, exponential/log, stationary, death) of E. coli in batch culture by measuring optical density (OD600) and calculating generation doubling time.",
      theoryMarkdown = "Bacterial replication by binary fission follows first-order exponential kinetics during the log phase: N_t = N_0 * 2^n. Optical density measured at 600 nm wavelength (OD600) directly correlates with biomass according to the Beer–Lambert law for light scattering. The generation doubling time (g) is derived from the exponential slope: g = ln(2) / μ.",
      chemicalEquations = listOf(
        "Exponential Growth: dN/dt = μ * N   ->   ln(N_t / N_0) = μ * t",
        "Doubling Generation Time: g = ln(2) / μ = 0.693 / μ"
      ),
      steps = listOf(
        ExperimentStep(1, "Inoculate 100 mL sterile nutrient broth in a 250 mL flask with 1.0 mL overnight E. coli culture.", "INOCULATE_BROTH", "Inoculate broth.", "vessel == CONICAL_FLASK"),
        ExperimentStep(2, "Mount flask in shaking incubator at 37 °C and 180 RPM for aerobic aeration.", "SHAKE_CULTURE", "Start shaking incubator.", "stirrer_active == true"),
        ExperimentStep(3, "Aseptically sample 3 mL broth every 30 minutes and measure OD600 on spectrophotometer.", "MEASURE_OD", "Log optical density.", "vessel_ready"),
        ExperimentStep(4, "Plot ln(OD600) vs time; identify log phase and compute generation time (~22 min).", "PLOT_CURVE", "Calculate doubling time.", "vessel_ready")
      ),
      vivaQuestions = listOf(
        VivaCard("viva-m6", "What biological events occur during the lag phase?", "Cells synthesize vital enzymes, ribosomes, and cofactors required for active metabolism without immediate increase in cell numbers.", "Recall")
      ),
      safetyAlerts = listOf("Disinfect sampling pipettes with 70% alcohol or bleach."),
      expectedObservations = "OD600 rises from initial 0.05 (lag, 0–45 min), climbs steeply to 0.85 (log phase, 45–180 min), and levels off at ~1.20 (stationary phase).",
      references = listOf("Stanier, R. Y. The Microbial World")
    ),

    // 6. Endospore Staining (Schaeffer-Fulton)
    Experiment(
      id = "micro-06-endospore-staining",
      departmentId = "microbiology",
      title = "Endospore Staining (Schaeffer–Fulton)",
      level = "Undergraduate",
      difficultyDots = 3,
      durationMinutes = 30,
      aim = "Identify bacterial endospores in Bacillus subtilis using malachite green with steam heating and safranin counterstain.",
      theoryMarkdown = "Endospores are highly resilient dormant structures produced by Bacillus and Clostridium under nutrient depletion. The dense keratin-like spore coat and dipicolinic acid-calcium matrix resist conventional dyes. The Schaeffer–Fulton method forces primary stain (malachite green) into the spore coat using steam heat. Decolorization with water washes malachite green from the vegetative cell walls while spores retain the green color. Safranin stains vegetative cells pink.",
      chemicalEquations = listOf(
        "Primary Stain: Malachite Green (water-soluble basic dye)",
        "Heat Penetration: Steam drives dye across dipicolinic acid spore coat",
        "Decolorizer: Water (decolorizes vegetative cells; spores retain green)",
        "Counterstain: Safranin (stains vegetative cytoplasm pink)"
      ),
      steps = listOf(
        ExperimentStep(1, "Prepare and heat-fix a smear of 48-hour Bacillus subtilis culture on a glass slide.", "PREP_SMEAR", "Heat fix Bacillus smear.", "vessel_ready"),
        ExperimentStep(2, "Cover smear with paper towel strip and flood with Malachite Green stain.", "FLOOD_GREEN", "Apply malachite green.", "vessel_ready"),
        ExperimentStep(3, "Steam slide gently over boiling water bath for 5 minutes, keeping paper moist with stain.", "STEAM_SLIDE", "Heat slide over steam bath.", "temperature >= 60.0"),
        ExperimentStep(4, "Remove paper, cool, and wash thoroughly with distilled water for 30 seconds.", "WASH_WATER", "Rinse slide with water.", "has_chemical(distilled_water)"),
        ExperimentStep(5, "Counterstain with Safranin for 60 seconds; rinse, dry, and inspect at 1000x magnification.", "SAFRANIN_COUNTER", "Apply safranin counterstain.", "vessel_ready")
      ),
      vivaQuestions = listOf(
        VivaCard("viva-m7", "Why is heat required to drive malachite green into endospores?", "The thick keratin spore coat and dehydrated dipicolinic acid core are impermeable to cold aqueous stains.", "Analysis")
      ),
      safetyAlerts = listOf("Avoid breathing steam containing volatile dye aerosols; use steam bath in ventilated hood."),
      expectedObservations = "Elliptical, bright emerald-green endospores (both free and intracellular) contrasting with pinkish-red vegetative bacillus cell bodies.",
      references = listOf("Atlas, R. M. Principles of Microbiology")
    ),

    // 7. Catalase and Oxidase Tests
    Experiment(
      id = "micro-07-catalase-oxidase",
      departmentId = "microbiology",
      title = "Biochemical Catalase & Oxidase Tests",
      level = "Undergraduate / Medical",
      difficultyDots = 2,
      durationMinutes = 20,
      aim = "Differentiate aerobic and facultative anaerobic bacteria using rapid enzyme assays: catalase (H2O2 breakdown) and cytochrome c oxidase.",
      theoryMarkdown = "Aerobic respiration generates toxic reactive oxygen species (ROS) including hydrogen peroxide (H2O2) and superoxide. Catalase-positive organisms express catalase to catalyze the rapid breakdown: 2H2O2 -> 2H2O + O2(g)↑, producing vigorous bubbling. In the oxidase test, cytochrome c oxidase oxidizes the artificial redox reagent N,N,N',N'-tetramethyl-p-phenylenediamine (TMPD) into a deep indophenol purple/blue pigment within 10–30 seconds.",
      chemicalEquations = listOf(
        "Catalase Reaction: 2H2O2(aq) -> 2H2O(l) + O2(g)↑ [Vigorous Bubbling]",
        "Oxidase Reaction: Reduced TMPD (colorless) + O2 -> Oxidized TMPD [Deep Purple / Indophenol Blue]"
      ),
      steps = listOf(
        ExperimentStep(1, "Place a clean microscope glass slide on the bench.", "SETUP_SLIDE", "Prepare glass slide.", "vessel_ready"),
        ExperimentStep(2, "Aseptically transfer a colony of Staphylococcus to Spot A and Streptococcus to Spot B.", "TRANSFER_COLONIES", "Place test colonies on slide.", "vessel_ready"),
        ExperimentStep(3, "Add 1 drop of 3% Hydrogen Peroxide (H2O2) to each spot and inspect for effervescence.", "ADD_H2O2", "Add H2O2 drop to colonies.", "vessel_ready"),
        ExperimentStep(4, "Impregnate oxidase paper strip with colony using a sterile wooden stick; observe color within 20 s.", "OXIDASE_TEST", "Test oxidase enzyme.", "vessel_ready")
      ),
      vivaQuestions = listOf(
        VivaCard("viva-m8", "Why should a nichrome or platinum wire loop NOT be used for the oxidase test?", "Trace iron or platinum in the loop wire catalyzes artificial auto-oxidation of the TMPD reagent, yielding false-positive results.", "Analysis")
      ),
      safetyAlerts = listOf("Hydrogen peroxide is an oxidizer; avoid contact with skin."),
      expectedObservations = "Staphylococcus produces immediate effervescent foaming (catalase positive), while Streptococcus shows no bubbles. Pseudomonas produces deep dark purple within 15 seconds (oxidase positive).",
      references = listOf("Clinical Microbiology Procedures Handbook, ASM")
    ),

    // 8. MIC by Broth Dilution
    Experiment(
      id = "micro-08-mic-broth-dilution",
      departmentId = "microbiology",
      title = "Minimum Inhibitory Concentration (MIC)",
      level = "Medical / Clinical",
      difficultyDots = 3,
      durationMinutes = 30,
      aim = "Determine the Minimum Inhibitory Concentration (MIC) and Minimum Bactericidal Concentration (MBC) of ampicillin against E. coli via two-fold serial broth microdilution.",
      theoryMarkdown = "The MIC is defined as the lowest concentration of an antimicrobial agent that completely inhibits visible growth of an organism in vitro after incubation. Serial two-fold dilutions of the antibiotic (e.g., 64, 32, 16, 8, 4, 2, 1, 0.5 µg/mL) are inoculated with a standardized bacterial inoculum (5 x 10^5 CFU/mL). The lowest concentration tube showing zero turbidity represents the MIC.",
      chemicalEquations = listOf(
        "Two-fold dilution series: C_n = C_0 / (2^n)",
        "MIC = lowest concentration where ΔOD600 = 0 after 24h incubation"
      ),
      steps = listOf(
        ExperimentStep(1, "Prepare a rack of 8 test tubes with 1.0 mL Mueller-Hinton broth.", "SETUP_TUBES", "Prepare broth tubes.", "vessel == TEST_TUBE"),
        ExperimentStep(2, "Add ampicillin to Tube 1 (64 µg/mL) and perform two-fold serial transfers to Tube 7 (1 µg/mL).", "SERIAL_ANTIBIOTIC", "Serial dilute antibiotic.", "vessel == TEST_TUBE"),
        ExperimentStep(3, "Inoculate all tubes (1 to 7 plus growth control Tube 8) with 1.0 mL bacterial inoculum.", "INOCULATE_TUBES", "Add bacterial inoculum.", "vessel == TEST_TUBE"),
        ExperimentStep(4, "Incubate tubes at 37 °C for 24 hours.", "INCUBATE_TUBES", "Incubate at 37 °C.", "vessel_ready"),
        ExperimentStep(5, "Inspect tubes for turbidity; identify the lowest clear tube (e.g. 4 µg/mL = MIC).", "READ_MIC", "Determine MIC endpoint.", "vessel_ready")
      ),
      vivaQuestions = listOf(
        VivaCard("viva-m9", "How does MBC differ from MIC?", "MIC is the lowest concentration that inhibits visible growth; MBC is the lowest concentration that kills >=99.9% of the initial bacterial inoculum when subcultured onto antibiotic-free agar.", "Recall")
      ),
      safetyAlerts = listOf("Dispose of inoculated tubes in biohazard autoclave bags."),
      expectedObservations = "Tubes 1 to 4 (64, 32, 16, 8 µg/mL) remain optically crystal clear. Tube 5 (4 µg/mL) is clear, while Tube 6 (2 µg/mL) and control tube 8 are turbid. MIC = 4 µg/mL.",
      references = listOf("CLSI Guideline M07: Dilution Antimicrobial Susceptibility Tests")
    ),

    // 9. Acid-Fast Staining (Ziehl-Neelsen)
    Experiment(
      id = "micro-09-acid-fast",
      departmentId = "microbiology",
      title = "Acid-Fast Staining (Ziehl–Neelsen)",
      level = "Medical / Clinical",
      difficultyDots = 3,
      durationMinutes = 35,
      aim = "Differentiate acid-fast mycobacteria (red) from non-acid-fast bacteria (blue) based on mycolic acid content in the waxy cell wall.",
      theoryMarkdown = "The genus Mycobacterium (causing tuberculosis and leprosy) possesses a thick, waxy, lipid-rich cell envelope containing 60% mycolic acids. The Ziehl–Neelsen method employs carbolfuchsin (a phenolic lipid-soluble dye) aided by heating to penetrate the waxy coat. Once inside, the dye resists decolorization even with aggressive acid-alcohol (3% HCl in 95% ethanol). Non-acid-fast cells are decolorized and take up the methylene blue counterstain.",
      chemicalEquations = listOf(
        "Primary Stain: Carbolfuchsin (basic fuchsin dissolved in 5% phenol)",
        "Decolorizer: Acid-Alcohol (3% HCl + 95% Ethanol)",
        "Counterstain: Loeffler's Methylene Blue"
      ),
      steps = listOf(
        ExperimentStep(1, "Prepare a smear containing Mycobacterium smegmatis and E. coli on a glass slide and heat-fix.", "PREP_SMEAR", "Heat-fix smear.", "vessel_ready"),
        ExperimentStep(2, "Flood with Carbolfuchsin and steam over flame for 5 minutes without allowing dye to boil or dry.", "STEAM_CARBOL", "Steam with carbolfuchsin.", "temperature >= 55.0"),
        ExperimentStep(3, "Cool and decolorize aggressively with Acid-Alcohol for 20 seconds; rinse with water.", "ACID_ALCOHOL", "Decolorize with acid-alcohol.", "has_chemical(ethanol)"),
        ExperimentStep(4, "Counterstain with Methylene Blue for 60 seconds, wash, dry, and inspect under oil immersion.", "METHYLENE_BLUE", "Apply methylene blue.", "vessel_ready")
      ),
      vivaQuestions = listOf(
        VivaCard("viva-m10", "Why do acid-fast bacteria resist decolorization by 3% HCl in ethanol?", "Carbolfuchsin has a much higher partition coefficient for the hydrophobic mycolic acid lipid matrix than for the aqueous-acidic solvent.", "Analysis")
      ),
      safetyAlerts = listOf("Phenol vapors in carbolfuchsin are toxic; heat slides inside certified biological fume hood."),
      expectedObservations = "Acid-fast Mycobacterium appear as slender, bright fuchsia/ruby red beaded rods against a clear sky-blue background of non-acid-fast bacilli.",
      references = listOf("WHO Laboratory Manual for Tuberculosis Smear Microscopy")
    ),

    // 10. IMViC Biochemical Battery
    Experiment(
      id = "micro-10-imvic-battery",
      departmentId = "microbiology",
      title = "IMViC Biochemical Identification Battery",
      level = "Undergraduate",
      difficultyDots = 3,
      durationMinutes = 35,
      aim = "Differentiate coliform bacteria (E. coli vs Enterobacter aerogenes) using the IMViC diagnostic battery: Indole, Methyl Red, Voges-Proskauer, and Citrate utilization.",
      theoryMarkdown = "The IMViC battery differentiates enterobacteria. (I) Indole: tests tryptophanase activity; Kovac's reagent reacts with indole yielding a cherry-red ring. (M) Methyl Red: detects mixed acid fermentation (pH < 4.4 turns red). (V) Voges–Proskauer: detects acetoin (acetylmethylcarbinol) via Barritt's reagents forming a crimson red hue. (C) Simmons Citrate: tests citrate permease as sole carbon source; bromothymol blue turns from green to Prussian royal blue as alkaline carbonate accumulates.",
      chemicalEquations = listOf(
        "Indole: Tryptophan -> Indole + Pyruvate + NH3 (Kovac's cherry-red ring)",
        "Methyl Red: Glucose -> Mixed Acids (Lactic, Acetic, Succinic) [pH < 4.4, Red]",
        "Citrate: Citrate -> Pyruvate + CO2 + 2Na+ -> Na2CO3 [pH > 7.6, Royal Prussian Blue]"
      ),
      steps = listOf(
        ExperimentStep(1, "Inoculate 4 test tubes containing Tryptone broth, MR-VP broth (x2), and Simmons Citrate agar slant.", "INOCULATE_IMVIC", "Inoculate media battery.", "vessel == TEST_TUBE"),
        ExperimentStep(2, "Incubate at 37 °C for 48 hours.", "INCUBATE_BATTERY", "Incubate cultures.", "vessel_ready"),
        ExperimentStep(3, "To Indole tube, add 5 drops Kovac's reagent; observe red surface ring in E. coli (+).", "TEST_INDOLE", "Add Kovac's reagent.", "vessel_ready"),
        ExperimentStep(4, "To MR tube, add Methyl Red; note stable red coloration (pH 4.2).", "TEST_MR", "Add Methyl Red.", "has_chemical(methyl_orange)"),
        ExperimentStep(5, "Inspect Citrate slant; E. coli remains green (-), Enterobacter turns intense royal blue (+).", "TEST_CITRATE", "Inspect citrate slant color.", "has_chemical(bromothymol_blue)")
      ),
      vivaQuestions = listOf(
        VivaCard("viva-m11", "What is the typical IMViC profile for Escherichia coli vs Enterobacter aerogenes?", "E. coli is ++-- (Indole +, MR +, VP -, Citrate -), while Enterobacter aerogenes is --++ (Indole -, MR -, VP +, Citrate +).", "Recall")
      ),
      safetyAlerts = listOf("Kovac's reagent contains amyl alcohol and concentrated HCl; handle in hood."),
      expectedObservations = "E. coli shows a cherry-red surface ring for Indole (+), vivid red for Methyl Red (+), colorless VP (-), and forest-green Citrate (-), providing a classic ++-- coliform fingerprint.",
      references = listOf("Bergey's Manual of Systematic Bacteriology")
    )
  )
}
