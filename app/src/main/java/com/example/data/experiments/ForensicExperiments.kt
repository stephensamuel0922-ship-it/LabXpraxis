package com.example.data.experiments

import com.example.data.model.Experiment
import com.example.data.model.ExperimentStep
import com.example.data.model.VivaCard

object ForensicExperiments {

  val list: List<Experiment> = listOf(
    // 1. Latent Fingerprint Development
    Experiment(
      id = "forensic-01-fingerprint-development",
      departmentId = "forensic",
      title = "Latent Fingerprint Chemical Development",
      level = "Undergraduate / Forensic",
      difficultyDots = 2,
      durationMinutes = 25,
      aim = "Develop latent friction ridge impressions on porous (paper) and non-porous (glass) substrates using ninhydrin (Ruhemann's purple) and cyanoacrylate ester fuming.",
      theoryMarkdown = "Latent fingerprints consist of eccrine sweat secretions containing water, inorganic salts, lipids, and trace amino acids (serine, glycine). Ninhydrin (triketohydrindene hydrate) reacts with free alpha-amino acids at elevated temperatures (60–80 °C) via oxidative decarboxylation to form Ruhemann's purple (diketohydrindylidene-diketohydrindamine, λmax 570 nm). On non-porous surfaces, ethyl cyanoacrylate monomer vapors polymerize catalytically along ridge sweat residue into hard, durable white polycyanoacrylate ribbons.",
      chemicalEquations = listOf(
        "Ninhydrin Reaction: 2 C9H6O4 (Ninhydrin) + R-CH(NH2)-COOH -> Ruhemann's Purple ([C18H9N2O4]-) + R-CHO + CO2 + 3H2O",
        "Superglue Fuming: n CH2=C(CN)COOC2H5 --[Trace H2O/OH-]--> -[CH2-C(CN)(COOC2H5)]_n- [White Polymer]"
      ),
      steps = listOf(
        ExperimentStep(1, "Deposit a sebum/eccrine friction ridge impression onto porous filter paper and glass microscope slide.", "DEPOSIT_PRINT", "Place latent print.", "vessel_ready"),
        ExperimentStep(2, "Spray paper with 0.5% Ninhydrin solution in ethanol/acetone solvent.", "APPLY_NINHYDRIN", "Apply ninhydrin spray.", "has_chemical(ethanol)"),
        ExperimentStep(3, "Heat the treated paper at 70 °C for 5 minutes; observe vivid magenta/Ruhemann's purple ridge details.", "HEAT_PRINT", "Heat paper to develop ridges.", "temperature >= 60.0"),
        ExperimentStep(4, "Place glass slide in cyanoacrylate fuming chamber with 2 drops superglue and warm water dish.", "FUME_CYANOACRYLATE", "Expose slide to superglue fumes.", "vessel_ready")
      ),
      vivaQuestions = listOf(
        VivaCard("viva-fo1", "Why is ninhydrin particularly effective on documents that are several years old?", "Amino acids in eccrine residue bind tenaciously to cellulose fibers in paper and undergo minimal degradation over extended periods.", "Recall")
      ),
      safetyAlerts = listOf("Cyanoacrylate vapors severely irritate eye and bronchial membranes; fume in a closed cabinet."),
      expectedObservations = "Porous paper develops sharp, high-contrast Ruhemann's purple ridge minutiae (bifurcations, ridge endings). Glass slide develops crisp white 3D polymeric ridge lines.",
      references = listOf("Lee and Gaensslen's Advances in Fingerprint Technology, 3rd Ed.")
    ),

    // 2. ABO and Rh Blood Typing
    Experiment(
      id = "forensic-02-blood-typing",
      departmentId = "forensic",
      title = "ABO & Rh Blood Typing Agglutination Assay",
      level = "High School / College",
      difficultyDots = 2,
      durationMinutes = 20,
      aim = "Identify the ABO and Rhesus (RhD) blood group of an unknown synthetic blood sample using Anti-A, Anti-B, and Anti-D monoclonal antibody reagents.",
      theoryMarkdown = "Human erythrocyte membranes display genetically determined carbohydrate antigens (A and B) and polypeptide antigens (Rh factor / D antigen). Mixing erythrocytes with specific IgM/IgG antibodies causes agglutination (clumping) if the complementary antigen is present. Type A agglutinates with Anti-A; Type B with Anti-B; Type AB with both; Type O with neither. Agglutination with Anti-D indicates Rh-positive phenotype.",
      chemicalEquations = listOf(
        "Direct Agglutination: RBC-Antigen [A/B/D] + Bivalent IgM Antibody -> Multivalent Clumped Lattice",
        "Phenotype Matrix: A+ (Anti-A +, Anti-B -, Anti-D +); O- (Anti-A -, Anti-B -, Anti-D -)"
      ),
      steps = listOf(
        ExperimentStep(1, "Place 3 drops of blood sample onto 3 distinct wells of a white ceramic spot plate marked A, B, and Rh.", "DISPENSE_SAMPLE", "Dispense blood into wells.", "vessel_ready"),
        ExperimentStep(2, "Add 1 drop of Anti-A reagent (blue) to Well A; mix with clean toothpick.", "ADD_ANTI_A", "Add Anti-A antiserum.", "vessel_ready"),
        ExperimentStep(3, "Add 1 drop of Anti-B reagent (yellow) to Well B; mix with fresh toothpick.", "ADD_ANTI_B", "Add Anti-B antiserum.", "vessel_ready"),
        ExperimentStep(4, "Add 1 drop of Anti-D reagent (clear) to Well Rh; rock plate gently for 60 seconds.", "ADD_ANTI_D", "Add Anti-D antiserum.", "vessel_ready"),
        ExperimentStep(5, "Inspect wells for granular clumping vs smooth suspension; deduce ABO/Rh blood group.", "READ_AGGLUTINATION", "Identify blood type.", "vessel_ready")
      ),
      vivaQuestions = listOf(
        VivaCard("viva-fo2", "Why is blood type O-negative designated as the universal red cell donor?", "Type O erythrocytes lack A, B, and RhD surface antigens, preventing hemolytic transfusion reactions in recipients with circulating anti-A, anti-B, or anti-D antibodies.", "Recall")
      ),
      safetyAlerts = listOf("Treat all biological fluids with standard universal precautions (nitrile gloves, biohazard disposal)."),
      expectedObservations = "Distinct macroscopic granular red clumping appears in Well A and Well Rh, while Well B remains smooth and homogeneous, confirming Blood Group A-positive (A+).",
      references = listOf("AABB Technical Manual for Blood Banking and Transfusion Medicine")
    ),

    // 3. Toxicology Spot Tests (Marquis & Simon)
    Experiment(
      id = "forensic-03-toxicology-spot-tests",
      departmentId = "forensic",
      title = "Toxicological Color Spot Tests (Marquis & Simon)",
      level = "Undergraduate / Forensic",
      difficultyDots = 3,
      durationMinutes = 25,
      aim = "Presumptively identify unknown alkaloids and suspected controlled substances using the Marquis (formaldehyde in H2SO4) and Simon color spot reagents.",
      theoryMarkdown = "Presumptive color tests exploit electrophilic aromatic substitution and condensation reactions with concentrated sulfuric acid. Marquis reagent consists of 1% formaldehyde in concentrated H2SO4. Formaldehyde acts as a methylene bridge crosslinker between electron-rich aromatic alkaloid rings, creating extensive conjugated carbocation systems that absorb visible light. Morphine/codeine produces purple-violet; amphetamines produce orange-brown; MDMA produces dark purple to black.",
      chemicalEquations = listOf(
        "Marquis Reagent: Formaldehyde (HCHO) + concentrated H2SO4",
        "Condensation: 2 Ar-H + HCHO --[H2SO4, dehydration]--> Ar-CH2-Ar --[oxidation]--> [Ar-CH=Ar]+ [Conjugated Chromophore]"
      ),
      steps = listOf(
        ExperimentStep(1, "Place a small scraping (approx 1 mg) of test sample into a depression of a porcelain spot plate.", "PLACE_ANALYTE", "Place drug sample on spot plate.", "vessel_ready"),
        ExperimentStep(2, "Add 2 drops of freshly prepared Marquis reagent (HCHO + conc. H2SO4).", "ADD_MARQUIS", "Add Marquis reagent.", "has_chemical(h2so4)"),
        ExperimentStep(3, "Observe instantaneous color transitions over 60 seconds (orange -> brown for amphetamine; violet for opiates).", "OBSERVE_COLOR", "Note color change.", "vessel_ready"),
        ExperimentStep(4, "Confirm secondary amines with Simon's test (sodium nitroprusside + sodium carbonate): cobalt blue in positive.", "SIMON_TEST", "Test with Simon reagent.", "has_chemical(na2co3)")
      ),
      vivaQuestions = listOf(
        VivaCard("viva-fo3", "Why are color spot tests considered presumptive rather than confirmatory in legal forensic court?", "Color tests are subject to false positives from legal cross-reacting compounds; confirmation requires GC-MS or LC-MS/MS spectral matching.", "Analysis")
      ),
      safetyAlerts = listOf("Marquis reagent contains concentrated sulfuric acid; do not allow skin contact."),
      expectedObservations = "Instant flash of vivid reddish-orange transitioning to dark mahogany brown for amphetamine, and immediate royal purple-violet for opiate analogues.",
      references = listOf("UNODC Rapid Testing Methods of Drugs of Abuse")
    ),

    // 4. Ink Analysis by Paper Chromatography
    Experiment(
      id = "forensic-04-ink-chromatography",
      departmentId = "forensic",
      title = "Questioned Document Ink Chromatography",
      level = "High School / College",
      difficultyDots = 2,
      durationMinutes = 25,
      aim = "Compare ink samples from a questioned ransom note against suspect ballpoint pens using thin layer/paper chromatography and retention factor (Rf) calculation.",
      theoryMarkdown = "Pen inks are complex formulations of dyes, pigments, and resins. Paper chromatography separates dye components based on differential partition between the stationary polar cellulose phase and a migrating organic mobile phase (e.g., ethanol:water:acetic acid). Components with higher affinity for the mobile phase migrate further. The retention factor Rf is an intrinsic characteristic: Rf = distance traveled by solute / distance traveled by solvent front.",
      chemicalEquations = listOf(
        "Partition Coefficient: K = C_stationary / C_mobile",
        "Retention Factor: Rf = d_spot / d_solvent_front"
      ),
      steps = listOf(
        ExperimentStep(1, "Draw a pencil baseline 1.5 cm from the bottom edge of a Whatman chromatography strip.", "PREP_STRIP", "Draw baseline on chromatography paper.", "vessel_ready"),
        ExperimentStep(2, "Spot tiny ink dots from the questioned document (Q) and suspect pens (P1, P2, P3) along the baseline.", "SPOT_INKS", "Spot ink samples.", "vessel_ready"),
        ExperimentStep(3, "Pour 15 mL solvent mixture (ethanol : water : acetic acid, 70:20:10) into developing chamber.", "ADD_SOLVENT", "Add developing solvent.", "has_chemical(ethanol) && has_chemical(ch3cooh) && has_chemical(distilled_water)"),
        ExperimentStep(4, "Suspend strip in chamber without submerging spots; allow solvent front to ascend 8 cm.", "DEVELOP_STRIP", "Run chromatogram.", "vessel == BEAKER"),
        ExperimentStep(5, "Remove, mark solvent front, measure band distances, and calculate Rf values to identify matching pen.", "CALC_RF", "Measure Rf values.", "vessel_ready")
      ),
      vivaQuestions = listOf(
        VivaCard("viva-fo4", "Why must the solvent baseline strictly be drawn in pencil rather than pen?", "Graphite in pencil is insoluble in the solvent and will not migrate or contaminate the developing ink chromatogram.", "Recall")
      ),
      safetyAlerts = listOf("Ethanol solvent is flammable; cover developing chamber tightly."),
      expectedObservations = "Questioned ink separates into 3 distinct bands: yellow (Rf 0.28), magenta (Rf 0.54), and cyan (Rf 0.82), matching Pen P2 exactly and excluding Pens P1 and P3.",
      references = listOf("Brunelle, R. L. Identification of Questioned Documents by Ink Analysis")
    ),

    // 5. Luminol Presumptive Blood Test
    Experiment(
      id = "forensic-05-luminol-test",
      departmentId = "forensic",
      title = "Chemiluminescent Luminol Blood Detection",
      level = "Undergraduate / Forensic",
      difficultyDots = 3,
      durationMinutes = 25,
      aim = "Detect latent, washed trace bloodstains via catalytic chemiluminescence of luminol with hydrogen peroxide in alkaline medium in a darkened chamber.",
      theoryMarkdown = "Luminol (5-amino-2,3-dihydro-1,4-phthalazinedione) exhibits bright blue chemiluminescence when oxidized. In alkaline solution (NaOH or Na2CO3), luminol exists as a dianion. Iron(III) in the heme prosthetic group of hemoglobin catalyzes the reduction of hydrogen peroxide to generate reactive oxygen radicals. These radicals oxidize luminol to an excited 3-aminophthalate intermediate. Upon relaxation to the electronic ground state, a blue photon is emitted (λmax 425 nm).",
      chemicalEquations = listOf(
        "Luminol dianion + 2H2O2 --[Hemoglobin Fe3+ catalyst, base]--> 3-Aminophthalate* + N2 + 2H2O + hν",
        "Chemiluminescent Emission: 3-Aminophthalate* -> 3-Aminophthalate + Blue Light (λ = 425 nm)"
      ),
      steps = listOf(
        ExperimentStep(1, "Prepare alkaline luminol working solution (luminol + Na2CO3 + distilled water).", "PREP_LUMINOL", "Prepare luminol solution.", "has_chemical(na2co3) && has_chemical(distilled_water)"),
        ExperimentStep(2, "Add 3% Hydrogen Peroxide immediately before spraying.", "ADD_OXIDANT", "Add hydrogen peroxide.", "vessel == BEAKER"),
        ExperimentStep(3, "Dim the laboratory lights to complete darkness.", "DARKEN_ROOM", "Turn off ambient lights.", "vessel_ready"),
        ExperimentStep(4, "Mist luminol reagent evenly over suspected fabric/floor surface.", "SPRAY_SURFACE", "Mist test surface.", "vessel_ready"),
        ExperimentStep(5, "Observe intense, eerie royal-blue glow persisting for 30–60 seconds over latent blood spatter areas.", "OBSERVE_GLOW", "Record chemiluminescent luminescence.", "vessel_ready")
      ),
      vivaQuestions = listOf(
        VivaCard("viva-fo5", "What common household cleaner produces false-positive luminescence with luminol?", "Sodium hypochlorite (bleach), because hypochlorite directly oxidizes luminol without requiring iron catalysis.", "Analysis")
      ),
      safetyAlerts = listOf("Luminol aerosol mist should not be inhaled; spray in well-ventilated enclosure with respirator."),
      expectedObservations = "A striking, ghostly bright cyan-blue chemiluminescence glows intensely in total darkness over areas with trace blood dilution down to 1 : 100,000.",
      references = listOf("Saferstein, R. Criminalistics: An Introduction to Forensic Science")
    ),

    // 6. Fiber and Glass Evidence Analysis
    Experiment(
      id = "forensic-06-trace-evidence",
      departmentId = "forensic",
      title = "Trace Evidence: Fiber & Glass Refractive Index",
      level = "Undergraduate",
      difficultyDots = 2,
      durationMinutes = 25,
      aim = "Match questioned glass fragments and textile fibers recovered from a suspect to crime scene exemplars using the Becke line immersion refractive index method and polarized light microscopy.",
      theoryMarkdown = "Glass fragments are compared by measuring refractive index (n) via the Becke line method. When a glass particle is immersed in an oil of different refractive index, a bright halo (Becke line) appears near its border under microscope defocusing. When increasing the working distance (raising objective), the Becke line moves toward the medium of higher refractive index. When glass and oil have identical refractive indices (n_glass = n_oil), the Becke line and boundaries disappear entirely.",
      chemicalEquations = listOf(
        "Snell's Law: n1 * sin(θ1) = n2 * sin(θ2)",
        "Becke Match Condition: As |n_glass - n_oil| -> 0, boundary contrast and Becke line vanish"
      ),
      steps = listOf(
        ExperimentStep(1, "Mount questioned glass fragment on glass slide in immersion oil of known n = 1.515.", "MOUNT_GLASS", "Mount glass fragment in oil.", "vessel_ready"),
        ExperimentStep(2, "Focus under 200x microscope and slightly raise the microscope focus knob.", "OBSERVE_BECKE", "Observe Becke line halo direction.", "vessel_ready"),
        ExperimentStep(3, "Note whether Becke halo moves into glass (n_glass > 1.515) or into oil (n_glass < 1.515).", "ANALYZE_HALO", "Determine relative refractive index.", "vessel_ready"),
        ExperimentStep(4, "Mount suspect synthetic fibers under cross-polarized light: identify characteristic birefringence colors.", "TEST_FIBERS", "Examine fiber birefringence.", "vessel_ready")
      ),
      vivaQuestions = listOf(
        VivaCard("viva-fo6", "How does heating the immersion oil allow precise refractive index matching?", "Liquids have a much larger negative temperature coefficient of refractive index (dn/dT ~ -4 x 10^-4 /°C) than solids, enabling fine thermal tuning until match point.", "Application")
      ),
      safetyAlerts = listOf("Handle sharp glass fragments with precision tweezers to avoid puncture cuts."),
      expectedObservations = "At 25.4 °C in immersion oil (n = 1.520), the glass fragment boundary and Becke line vanish completely, confirming forensic identity with the scene broken window glass.",
      references = listOf("ASTM E1967: Standard Test Method for the Automated Determination of Refractive Index of Glass")
    )
  )
}
