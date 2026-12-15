package com.example.data.experiments

import com.example.data.model.Experiment
import com.example.data.model.ExperimentStep
import com.example.data.model.VivaCard

object ChemistryExperiments {

  val list: List<Experiment> = listOf(
    // 1. Strong Acid - Strong Base Titration
    Experiment(
      id = "chem-01-strong-acid-base",
      departmentId = "chemistry",
      title = "Strong Acid–Strong Base Titration",
      level = "High School / AP",
      difficultyDots = 2,
      durationMinutes = 30,
      aim = "Determine the exact molar concentration of an unknown hydrochloric acid (HCl) solution by volumetric titration against standardized 0.100 M sodium hydroxide (NaOH) using phenolphthalein indicator.",
      theoryMarkdown = "In a strong acid–strong base titration, hydrogen ions H+(aq) react quantitatively with hydroxide ions OH-(aq) to form neutral water molecules: H+(aq) + OH-(aq) -> H2O(l). Because both HCl and NaOH dissociate completely in aqueous solution, the equivalence point occurs at exactly pH 7.00 at 25 °C. Phenolphthalein is chosen as the visual indicator because its transition range (pH 8.2–10.0) falls squarely on the steep vertical inflection of the titration curve. The sharp emergence of a persistent, pale faint-pink hue signals the stoichiometric endpoint.",
      chemicalEquations = listOf(
        "HCl(aq) + NaOH(aq) -> NaCl(aq) + H2O(l)",
        "H+(aq) + OH-(aq) -> H2O(l)   [Net Ionic, ΔH = -57.1 kJ/mol]"
      ),
      steps = listOf(
        ExperimentStep(1, "Place a clean 250 mL Erlenmeyer conical flask onto the center lab bench.", "PLACE_FLASK", "Select the Conical Flask from the glassware rack.", "vessel == CONICAL_FLASK"),
        ExperimentStep(2, "Pipette exactly 25.0 mL of unknown HCl solution into the conical flask.", "ADD_HCL", "Use the precision pipette set to 25.0 mL with HCl.", "volume(hcl) >= 20.0"),
        ExperimentStep(3, "Add 2 to 3 drops (0.15 mL) of Phenolphthalein indicator. Observe the clear colorless solution.", "ADD_INDICATOR", "Dispense phenolphthalein into the flask.", "has_chemical(phenolphthalein)"),
        ExperimentStep(4, "Clamp the burette above the flask and fill with standardized 0.100 M NaOH solution.", "FILL_BURETTE", "Fill burette with NaOH solution.", "vessel == BURETTE || has_chemical(naoh)"),
        ExperimentStep(5, "Engage magnetic stirring at 300 RPM for homogenous reagent diffusion.", "STIR_ON", "Turn on magnetic stirrer switch.", "stirrer_active == true"),
        ExperimentStep(6, "Carefully titrate dropwise with NaOH until a permanent pale faint-pink color persists for >30 seconds.", "TITRATE_ENDPOINT", "Watch for pH transition 8.2-9.0 and permanent pink hue.", "ph >= 8.2 && ph <= 9.5")
      ),
      vivaQuestions = listOf(
        VivaCard("viva-1", "Why does the equivalence point of a strong acid-strong base titration occur at exactly pH 7.00?", "Because neither Na+ nor Cl- hydrolyzes in water; the only source of H+ and OH- at equivalence is autoionization of pure water (Kw = 1.0 x 10^-14).", "Recall"),
        VivaCard("viva-2", "Why is phenolphthalein suitable when its pKin is ~9.4 rather than exactly 7.0?", "The pH jumps steeply from ~3.5 to ~10.5 within a fraction of a single drop at the equivalence point, encompassing phenolphthalein's visual transition range perfectly.", "Application"),
        VivaCard("viva-3", "What error occurs if air bubbles in the burette tip dislodge during titration?", "The recorded titer volume is artificially high, leading to an overestimation of the analyte acid concentration.", "Analysis")
      ),
      safetyAlerts = listOf(
        "Hydrochloric acid and sodium hydroxide are corrosive; wear safety goggles and nitrile gloves.",
        "Immediately rinse skin with running water if splashed."
      ),
      expectedObservations = "The solution remains completely colorless as NaOH is introduced. Near the equivalence point, fleeting pink swirls appear upon impact. At equivalence, a single half-drop imparts a persistent pale faint-pink hue (pH 8.4–8.8).",
      references = listOf("Vogel's Textbook of Quantitative Chemical Analysis", "IUPAC Compendium of Chemical Terminology")
    ),

    // 2. Weak Acid - Strong Base Titration
    Experiment(
      id = "chem-02-weak-acid-base",
      departmentId = "chemistry",
      title = "Weak Acid–Strong Base Titration & pKa",
      level = "Undergraduate",
      difficultyDots = 3,
      durationMinutes = 35,
      aim = "Determine the acid dissociation constant (Ka) and pKa of acetic acid (CH3COOH) by titrating against 0.100 M NaOH and recording the half-equivalence point on the potentiometric curve.",
      theoryMarkdown = "Weak monoprotic acids do not dissociate fully: CH3COOH + H2O <=> CH3COO- + H3O+. As strong base NaOH is added, a buffer system of CH3COOH and CH3COO- forms. According to the Henderson–Hasselbalch equation: pH = pKa + log([A-]/[HA]). At the exact half-equivalence point (V = Veq / 2), the molar concentrations of unreacted weak acid and conjugate acetate base are equal ([HA] = [A-]), causing log(1) = 0 and pH = pKa. At the equivalence point, the basic acetate ion hydrolyzes: CH3COO- + H2O <=> CH3COOH + OH-, resulting in an equivalence pH > 7 (typically ~8.7).",
      chemicalEquations = listOf(
        "CH3COOH(aq) + NaOH(aq) -> CH3COONa(aq) + H2O(l)",
        "CH3COO-(aq) + H2O(l) <=> CH3COOH(aq) + OH-(aq)  [Equivalence Hydrolysis, pH ~ 8.7]"
      ),
      steps = listOf(
        ExperimentStep(1, "Place an Erlenmeyer flask on the magnetic stir plate and insert the digital pH electrode.", "SETUP_PH", "Insert digital pH meter into the flask.", "vessel_ready"),
        ExperimentStep(2, "Transfer 25.0 mL of 0.100 M Acetic Acid (CH3COOH) into the flask.", "ADD_ACID", "Dispense acetic acid into the flask.", "has_chemical(ch3cooh)"),
        ExperimentStep(3, "Add 2 drops of phenolphthalein indicator and note the initial acidic pH (~2.88).", "NOTE_INIT_PH", "Check digital pH meter readout.", "ph <= 3.2"),
        ExperimentStep(4, "Commence titration with 0.100 M NaOH in 1.0 mL increments, recording pH values.", "TITRATE_INCREMENT", "Add NaOH stepwise.", "volume(naoh) >= 5.0"),
        ExperimentStep(5, "Identify the buffer plateau and record the half-equivalence pH where pH = pKa (expected 4.76).", "HALF_EQ", "Observe buffer plateau around 12.5 mL added NaOH.", "volume(naoh) >= 12.0 && ph >= 4.5 && ph <= 5.2"),
        ExperimentStep(6, "Continue to the equivalence point (pH ~8.7) where phenolphthalein turns pink.", "REACH_EQUIV", "Reach equivalence point.", "ph >= 8.5")
      ),
      vivaQuestions = listOf(
        VivaCard("viva-4", "Why is the pH at the equivalence point of acetic acid greater than 7?", "The conjugate base CH3COO- hydrolyzes with water generating OH- ions.", "Recall"),
        VivaCard("viva-5", "How is the buffer capacity maximized along the titration curve?", "Buffer capacity is maximized when [HA] = [A-], which is precisely at the half-equivalence point (pH = pKa).", "Application")
      ),
      safetyAlerts = listOf("Acetic acid vapors irritate nasal mucous membranes; use under proper ventilation."),
      expectedObservations = "Initial pH starts at ~2.88. A gentle sigmoidal buffering plateau is observed between pH 4.0 and 5.5, followed by a steep inflection from pH 7 to 10 with an equivalence point at pH ~8.72.",
      references = listOf("Harris, D. C. Quantitative Chemical Analysis (10th ed.)")
    ),

    // 3. Redox Titration (KMnO4 vs Mohr's Salt)
    Experiment(
      id = "chem-03-redox-titration",
      departmentId = "chemistry",
      title = "Redox Titration: KMnO4 vs Mohr's Salt",
      level = "Undergraduate",
      difficultyDots = 3,
      durationMinutes = 30,
      aim = "Standardize potassium permanganate (KMnO4) solution by redox titration against standard ammonium iron(II) sulfate (Mohr's salt) in dilute sulfuric acid medium.",
      theoryMarkdown = "Potassium permanganate (KMnO4) is a powerful oxidizing agent. In acidic solution (H2SO4), the deep purple permanganate ion MnO4- is reduced to the virtually colorless manganese(II) ion Mn2+: MnO4- + 8H+ + 5e- -> Mn2+ + 4H2O. Concurrently, iron(II) ions from Mohr's salt are oxidized to iron(III): 5Fe2+ -> 5Fe3+ + 5e-. Overall: MnO4- + 5Fe2+ + 8H+ -> Mn2+ + 5Fe3+ + 4H2O. KMnO4 serves as its own self-indicator; the first unreduced drop of KMnO4 at the endpoint imparts a permanent light purple-pink tint.",
      chemicalEquations = listOf(
        "MnO4-(aq) + 5Fe2+(aq) + 8H+(aq) -> Mn2+(aq) + 5Fe3+(aq) + 4H2O(l)",
        "2KMnO4 + 10FeSO4 + 8H2SO4 -> K2SO4 + 2MnSO4 + 5Fe2(SO4)3 + 8H2O"
      ),
      steps = listOf(
        ExperimentStep(1, "Place a 250 mL conical flask on the bench.", "PLACE_FLASK", "Select conical flask.", "vessel == CONICAL_FLASK"),
        ExperimentStep(2, "Pipette 20.0 mL of 0.05 M Mohr's salt solution into the flask.", "ADD_MOHR", "Add Mohr's salt solution.", "has_chemical(mohr_salt)"),
        ExperimentStep(3, "Add 10.0 mL of 1.0 M dilute sulfuric acid (H2SO4) to maintain high acidity.", "ADD_ACID", "Dispense H2SO4 into flask.", "has_chemical(h2so4)"),
        ExperimentStep(4, "Fill the burette with 0.02 M KMnO4 solution (deep purple).", "FILL_KMNO4", "Fill burette with KMnO4.", "has_chemical(kmno4)"),
        ExperimentStep(5, "Titrate dropwise while gently swirling until one drop gives a persistent pale pink color.", "TITRATE_END", "Watch purple color discharge until faint pink persists.", "has_chemical(kmno4) && volume(kmno4) >= 15.0")
      ),
      vivaQuestions = listOf(
        VivaCard("viva-6", "Why is dilute H2SO4 used to acidify instead of HCl or HNO3?", "HCl would be oxidized by KMnO4 to chlorine gas (toxic and gives false titer), while HNO3 is itself an oxidizer that would compete with KMnO4.", "Analysis"),
        VivaCard("viva-7", "Why is Mohr's salt preferred over FeSO4·7H2O as a primary standard?", "Mohr's salt is remarkably stable against atmospheric aerial oxidation due to its double-salt crystalline lattice.", "Recall")
      ),
      safetyAlerts = listOf("KMnO4 is a strong oxidizer and stains skin and clothes deep brown; dilute H2SO4 is corrosive."),
      expectedObservations = "Each drop of deep purple KMnO4 instantly discharges to colorless upon hitting the Fe2+ solution. At the equivalence point, a single extra drop turns the entire solution a lasting pale pink.",
      references = listOf("Basset et al., Vogel's Quantitative Inorganic Analysis")
    ),

    // 4. Precipitation and Solubility Rules
    Experiment(
      id = "chem-04-precipitation",
      departmentId = "chemistry",
      title = "Precipitation Reactions & Solubility Rules",
      level = "High School / College",
      difficultyDots = 2,
      durationMinutes = 25,
      aim = "Investigate double displacement reactions and verify precipitation rules by mixing pairs of ionic solutions (AgNO3 + NaCl, BaCl2 + H2SO4, Pb(NO3)2 + KI, CuSO4 + NaOH).",
      theoryMarkdown = "When solutions of two ionic compounds are mixed, an insoluble precipitate forms if the reaction quotient (Qsp) exceeds the solubility product constant (Ksp) of any cation-anion combination. Characteristic precipitates include: Silver chloride (AgCl, curdy white, Ksp = 1.8 x 10^-10), Barium sulfate (BaSO4, heavy white, Ksp = 1.1 x 10^-10), Lead(II) iodide (PbI2, brilliant golden-yellow, Ksp = 9.8 x 10^-9), and Copper(II) hydroxide (Cu(OH)2, gelatinous pale blue).",
      chemicalEquations = listOf(
        "AgNO3(aq) + NaCl(aq) -> AgCl(s)↓ [white] + NaNO3(aq)",
        "BaCl2(aq) + H2SO4(aq) -> BaSO4(s)↓ [dense white] + 2HCl(aq)",
        "Pb(NO3)2(aq) + 2KI(aq) -> PbI2(s)↓ [brilliant yellow] + 2KNO3(aq)",
        "CuSO4(aq) + 2NaOH(aq) -> Cu(OH)2(s)↓ [royal blue] + Na2SO4(aq)"
      ),
      steps = listOf(
        ExperimentStep(1, "Place 4 test tubes in the test tube rack.", "SETUP_TUBES", "Prepare test tubes.", "vessel == TEST_TUBE"),
        ExperimentStep(2, "In Tube 1, add 5 mL AgNO3 and 5 mL NaCl. Observe curdy white AgCl precipitate.", "TEST_AGCL", "Mix AgNO3 and NaCl.", "has_chemical(agno3) && has_chemical(nacl)"),
        ExperimentStep(3, "In Tube 2, add 5 mL BaCl2 and 5 mL H2SO4. Observe dense white BaSO4 precipitate.", "TEST_BASO4", "Mix BaCl2 and H2SO4.", "has_chemical(bacl2) && has_chemical(h2so4)"),
        ExperimentStep(4, "In Tube 3, add 5 mL Pb(NO3)2 and 5 mL KI. Observe instant bright yellow PbI2 precipitate.", "TEST_PBI2", "Mix Pb(NO3)2 and KI.", "has_chemical(pbno3_2) && has_chemical(ki)"),
        ExperimentStep(5, "In Tube 4, add 5 mL CuSO4 and 5 mL NaOH. Observe gelatinous royal blue Cu(OH)2.", "TEST_CUOH2", "Mix CuSO4 and NaOH.", "has_chemical(cuso4) && has_chemical(naoh)")
      ),
      vivaQuestions = listOf(
        VivaCard("viva-8", "What happens to the PbI2 precipitate upon heating and subsequent cooling?", "PbI2 dissolves in boiling water due to endothermic dissolution and recrystallizes upon cooling into glistening golden plates ('Golden Rain').", "Application"),
        VivaCard("viva-9", "Why does AgCl dissolve in excess aqueous ammonia?", "It forms the soluble diamminesilver(I) complex ion: [Ag(NH3)2]+.", "Recall")
      ),
      safetyAlerts = listOf("Lead and barium salts are toxic heavy metals; collect in dedicated heavy-metal waste containers."),
      expectedObservations = "Instant turbidity and distinct precipitate colors: bright yellow for PbI2, snow white for AgCl and BaSO4, and vibrant azure blue for Cu(OH)2.",
      references = listOf("CRC Handbook of Chemistry and Physics")
    ),

    // 5. Le Chatelier: Fe(III)/SCN- Equilibrium
    Experiment(
      id = "chem-05-le-chatelier",
      departmentId = "chemistry",
      title = "Le Chatelier: Fe(III)/SCN⁻ Equilibrium",
      level = "Undergraduate",
      difficultyDots = 3,
      durationMinutes = 25,
      aim = "Demonstrate dynamic chemical equilibrium shifts and Le Chatelier's principle using the iron(III)-thiocyanate complex equilibrium under concentration perturbations.",
      theoryMarkdown = "Pale yellow iron(III) Fe3+ reacts reversibly with colorless thiocyanate SCN- to form blood-red iron(III) monothiocyanate complex: Fe3+(aq) + SCN-(aq) <=> [Fe(SCN)]2+(aq). According to Le Chatelier's principle, if a system at equilibrium is subjected to a disturbance, the system adjusts in a direction that counteracts the effect of the disturbance. Adding Fe3+ or SCN- shifts the equilibrium to the right, deepening the blood-red color. Adding F- or Ag+ precipitates or complexes the ions, shifting the equilibrium left and bleaching the color.",
      chemicalEquations = listOf(
        "Fe3+(aq) [pale yellow] + SCN-(aq) [colorless] <=> [Fe(SCN)]2+(aq) [blood red] (ΔH < 0)",
        "Ag+(aq) + SCN-(aq) -> AgSCN(s)↓ [white, shifts equilibrium to the left]"
      ),
      steps = listOf(
        ExperimentStep(1, "Place a 250 mL beaker on the bench and add 50 mL distilled water.", "SETUP_BEAKER", "Add distilled water to beaker.", "has_chemical(distilled_water)"),
        ExperimentStep(2, "Add 2.0 mL of 0.2 M FeCl3 and 2.0 mL of 0.1 M KSCN to establish blood-red equilibrium.", "FORM_COMPLEX", "Mix FeCl3 and KSCN.", "has_chemical(fecl3) && has_chemical(kscn)"),
        ExperimentStep(3, "Divide the solution into test tubes; add more FeCl3 to Tube 1 and observe color deepening.", "PERTURB_FE", "Add additional FeCl3.", "has_chemical(fecl3)"),
        ExperimentStep(4, "Add AgNO3 to Tube 2 to precipitate SCN- as white AgSCN and observe blood-red color fade.", "SHIFT_LEFT", "Add AgNO3.", "has_chemical(agno3)")
      ),
      vivaQuestions = listOf(
        VivaCard("viva-10", "What happens to this equilibrium when the solution is heated?", "Since the formation of [Fe(SCN)]2+ is exothermic (ΔH < 0), heating shifts equilibrium to the left, decreasing blood-red intensity.", "Analysis")
      ),
      safetyAlerts = listOf("Avoid adding concentrated strong acids to KSCN to prevent formation of toxic thiocyanic vapors."),
      expectedObservations = "A striking, intense blood-red color appears upon mixing Fe3+ and SCN-. Adding excess Fe3+ deepens the red shade, while adding Ag+ forms white precipitate and bleaches the red solution.",
      references = listOf("Journal of Chemical Education, Equilibrium Dynamics")
    ),

    // 6. Buffer Solutions & Henderson-Hasselbalch
    Experiment(
      id = "chem-06-buffers",
      departmentId = "chemistry",
      title = "Buffer Solutions & Henderson–Hasselbalch",
      level = "Undergraduate",
      difficultyDots = 3,
      durationMinutes = 30,
      aim = "Prepare an acetate buffer of pH 4.75 and compare its resistance to pH change upon adding strong acid (HCl) and strong base (NaOH) against unbuffered water.",
      theoryMarkdown = "A buffer solution resists changes in pH when small amounts of an acid or base are added. An acidic buffer consists of a weak acid (CH3COOH) and its conjugate base (CH3COO-). Added H+ reacts with CH3COO-: CH3COO- + H+ -> CH3COOH. Added OH- reacts with CH3COOH: CH3COOH + OH- -> CH3COO- + H2O. The pH is governed by the Henderson–Hasselbalch relationship: pH = pKa + log([CH3COO-]/[CH3COOH]).",
      chemicalEquations = listOf(
        "CH3COOH(aq) + H2O(l) <=> CH3COO-(aq) + H3O+(aq)",
        "Buffering Acid: CH3COO-(aq) + H+(aq) -> CH3COOH(aq)",
        "Buffering Base: CH3COOH(aq) + OH-(aq) -> CH3COO-(aq) + H2O(l)"
      ),
      steps = listOf(
        ExperimentStep(1, "In Beaker A, mix 25 mL 0.1 M CH3COOH and 25 mL 0.1 M CH3COONa (from NaOH neutralization) to form buffer.", "MAKE_BUFFER", "Combine acetic acid and sodium hydroxide.", "has_chemical(ch3cooh) && has_chemical(naoh)"),
        ExperimentStep(2, "In Beaker B, place 50 mL of unbuffered pure distilled water.", "SETUP_CONTROL", "Add distilled water to Beaker B.", "has_chemical(distilled_water)"),
        ExperimentStep(3, "Measure baseline pH: Buffer ~4.75, Water ~7.00.", "MEASURE_BASE", "Check pH meter readings.", "ph >= 4.5 && ph <= 7.2"),
        ExperimentStep(4, "Add 1.0 mL 1.0 M HCl to both beakers and record the dramatic difference in pH shift.", "ADD_ACID_TEST", "Add HCl to test buffering capacity.", "has_chemical(hcl)")
      ),
      vivaQuestions = listOf(
        VivaCard("viva-11", "Why does unbuffered water experience a pH crash from 7 to ~2 with just 1 mL of 1 M HCl?", "Water has no conjugate acid-base reservoir to consume excess hydronium ions, whereas the buffer acetate ions consume added H+.", "Application")
      ),
      safetyAlerts = listOf("Wear safety glasses; handle concentrated acids and bases with pipette dispensers."),
      expectedObservations = "The unbuffered water drops from pH 7.00 down to 2.30 upon adding HCl. In contrast, the acetate buffer solution shifts by only ~0.08 pH units (from 4.75 to 4.67).",
      references = listOf("Lehninger Principles of Biochemistry, Buffer Systems")
    ),

    // 7. Daniell Galvanic Cell
    Experiment(
      id = "chem-07-daniell-cell",
      departmentId = "chemistry",
      title = "Daniell Galvanic Cell & Nernst Equation",
      level = "Undergraduate",
      difficultyDots = 3,
      durationMinutes = 30,
      aim = "Construct a Zn-Cu Daniell electrochemical cell and measure the electromotive force (EMF), verifying the standard cell potential (E°cell = 1.10 V).",
      theoryMarkdown = "The Daniell cell exploits the spontaneous redox reaction between zinc and copper(II) ions. At the anode, zinc undergoes oxidation: Zn(s) -> Zn2+(aq) + 2e- (E° = +0.76 V). At the cathode, copper(II) undergoes reduction: Cu2+(aq) + 2e- -> Cu(s) (E° = +0.34 V). Overall cell: Zn(s) + Cu2+(aq) -> Zn2+(aq) + Cu(s) (E°cell = 1.10 V). A potassium chloride (KCl) salt bridge maintains electrical neutrality by supplying K+ to the cathode and Cl- to the anode.",
      chemicalEquations = listOf(
        "Anode (Oxidation): Zn(s) -> Zn2+(aq) + 2e- [E°ox = +0.76 V]",
        "Cathode (Reduction): Cu2+(aq) + 2e- -> Cu(s) [E°red = +0.34 V]",
        "Cell Reaction: Zn(s) + Cu2+(aq) -> Zn2+(aq) + Cu(s) [E°cell = 1.10 V]"
      ),
      steps = listOf(
        ExperimentStep(1, "Place two 100 mL beakers side by side on the lab bench.", "SETUP_BEAKERS", "Prepare two beakers.", "vessel_ready"),
        ExperimentStep(2, "Fill Beaker 1 with 50 mL 1.0 M CuSO4 and insert the Copper electrode.", "PREP_COPPER", "Add CuSO4 and copper foil.", "has_chemical(cuso4) && has_chemical(cu_foil)"),
        ExperimentStep(3, "Fill Beaker 2 with 50 mL 1.0 M ZnSO4 (or NaCl) and insert the Zinc electrode.", "PREP_ZINC", "Add zinc granules/electrode.", "has_chemical(zn_granules)"),
        ExperimentStep(4, "Connect the salt bridge and attach voltmeter leads to measure the cell potential (1.10 V).", "READ_VOLTS", "Measure standard EMF.", "vessel_ready")
      ),
      vivaQuestions = listOf(
        VivaCard("viva-12", "What is the primary role of the salt bridge in a galvanic cell?", "It completes the electrical circuit and maintains electrical neutrality by ion migration, preventing charge buildup that would arrest the cell current.", "Recall")
      ),
      safetyAlerts = listOf("Dispose of copper and zinc solutions in heavy metal waste canisters."),
      expectedObservations = "Voltmeter registers 1.10 V across standard 1.0 M solutions. As current flows, copper metal plates out onto the cathode while zinc dissolves from the anode.",
      references = listOf("Bard, A. J. Electrochemical Methods: Fundamentals and Applications")
    ),

    // 8. Electrolysis of Copper Sulfate
    Experiment(
      id = "chem-08-electrolysis-cuso4",
      departmentId = "chemistry",
      title = "Electrolysis of Copper Sulfate",
      level = "Undergraduate",
      difficultyDots = 3,
      durationMinutes = 25,
      aim = "Study the non-spontaneous electrochemical deposition of copper at the cathode and oxygen gas evolution at the anode using an external DC power source.",
      theoryMarkdown = "Passing an electric current through aqueous CuSO4 using inert or copper electrodes drives non-spontaneous redox reactions. At the cathode (-), copper ions gain electrons and plate out as salmon-pink metallic copper: Cu2+(aq) + 2e- -> Cu(s). At the anode (+), water is oxidized to oxygen gas: 2H2O(l) -> O2(g) + 4H+(aq) + 4e-. Faraday's laws govern the mass of copper deposited: m = (I * t * M) / (z * F).",
      chemicalEquations = listOf(
        "Cathode (-): Cu2+(aq) + 2e- -> Cu(s) [Salmon-pink metallic deposit]",
        "Anode (+): 2H2O(l) -> O2(g)↑ + 4H+(aq) + 4e- [Effervescence]",
        "Overall: 2CuSO4 + 2H2O -> 2Cu(s) + 2H2SO4 + O2(g)↑"
      ),
      steps = listOf(
        ExperimentStep(1, "Place a 250 mL beaker on the bench and add 100 mL 0.5 M CuSO4.", "ADD_CUSO4", "Dispense copper sulfate solution.", "has_chemical(cuso4)"),
        ExperimentStep(2, "Immerse copper strips and connect to DC power supply.", "SETUP_ELECTRODES", "Attach electrodes to power supply.", "has_chemical(cu_foil)"),
        ExperimentStep(3, "Apply 4.0 V potential and observe bubbles at the anode and fresh copper plating at the cathode.", "APPLY_CURRENT", "Observe deposition and bubbling.", "vessel_ready")
      ),
      vivaQuestions = listOf(
        VivaCard("viva-13", "Why does the blue color of CuSO4 fade if platinum electrodes are used?", "Cu2+ ions are continuously removed from solution at the cathode without being replenished at the inert platinum anode.", "Analysis")
      ),
      safetyAlerts = listOf("Ensure hands and benchtop are dry when operating electrical power supply."),
      expectedObservations = "Fine streams of oxygen bubbles evolve at the positive anode, while the cathode develops a fresh, salmon-pink crystalline deposit of pure copper.",
      references = listOf("Faraday's Laws of Electrolysis, Modern Electrochemistry")
    ),

    // 9. Flame Tests: Metal Cations
    Experiment(
      id = "chem-09-flame-tests",
      departmentId = "chemistry",
      title = "Flame Tests: Metal Cation Identification",
      level = "High School / College",
      difficultyDots = 1,
      durationMinutes = 20,
      aim = "Identify alkali and alkaline earth metal cations based on their characteristic atomic emission spectra in a non-luminous Bunsen burner flame.",
      theoryMarkdown = "When metal salts are introduced into a hot Bunsen flame (approx 1000–1200 °C), thermal energy excites valence electrons into higher quantum orbitals. Upon returning to ground state, electrons emit photons of discrete wavelengths corresponding to the energy gap: ΔE = h * ν = (h * c) / λ. Characteristic colors: Sodium (589 nm doublet, intense yellow-orange), Potassium (violet/lilac), Calcium (brick red), Copper (blue-green), Barium (apple green).",
      chemicalEquations = listOf(
        "Na+ + e- -> Na* -> Na + hν (λ = 589 nm, Golden Yellow)",
        "K+ + e- -> K* -> K + hν (λ = 766 nm, Lilac)",
        "Cu2+ + 2e- -> Cu* -> Cu + hν (λ = 510–550 nm, Emerald Blue-Green)"
      ),
      steps = listOf(
        ExperimentStep(1, "Ignite the Bunsen burner and adjust the air hole collar to produce a roaring non-luminous blue flame.", "IGNITE_BURNER", "Turn on Bunsen burner with blue flame.", "vessel_ready"),
        ExperimentStep(2, "Dip a clean nichrome wire loop into concentrated HCl then touch NaCl. Introduce into the flame.", "TEST_SODIUM", "Observe bright golden yellow flame emission.", "has_chemical(nacl)"),
        ExperimentStep(3, "Clean loop and test Potassium Iodide (KI). Observe soft violet/lilac flame.", "TEST_POTASSIUM", "Observe lilac flame color.", "has_chemical(ki)"),
        ExperimentStep(4, "Test Copper Sulfate (CuSO4). Observe vivid emerald blue-green coloration.", "TEST_COPPER", "Observe blue-green flame color.", "has_chemical(cuso4)")
      ),
      vivaQuestions = listOf(
        VivaCard("viva-14", "Why is cobalt blue glass used when viewing the flame test for potassium?", "Cobalt glass absorbs the intense yellow emission of sodium impurities, allowing the subtle lilac emission of potassium to be clearly seen.", "Application")
      ),
      safetyAlerts = listOf("Never leave Bunsen burner unattended; tie back long hair and wear safety glasses."),
      expectedObservations = "Sodium produces an intense blinding yellow-orange flame. Potassium produces a delicate lilac-violet hue. Copper produces a striking blue-green luminescence.",
      references = listOf("Atomic Absorption and Emission Spectroscopy Principles")
    ),

    // 10. Qualitative Cation Analysis
    Experiment(
      id = "chem-10-qual-cation",
      departmentId = "chemistry",
      title = "Qualitative Cation Analysis (Ag+, Pb2+, Fe3+, Cu2+)",
      level = "Undergraduate",
      difficultyDots = 3,
      durationMinutes = 35,
      aim = "Systematically separate and identify unknown metal cations using group reagent precipitation tests.",
      theoryMarkdown = "Qualitative inorganic analysis classifies metal cations into analytical groups based on the solubility of their chlorides, sulfides, hydroxides, and carbonates. Group I cations (Ag+, Pb2+) precipitate with dilute HCl as insoluble chlorides. Group II cations precipitate as sulfides in acidic medium. Group III cations (Fe3+) precipitate as hydroxides with aqueous ammonia. Confirmation tests use specific complexing agents: Fe3+ forms blood-red [Fe(SCN)]2+; Cu2+ forms deep azure blue tetraamminecopper(II) [Cu(NH3)4]2+.",
      chemicalEquations = listOf(
        "Ag+(aq) + Cl-(aq) -> AgCl(s)↓ [Curdy white, dissolves in NH3]",
        "Pb2+(aq) + 2I-(aq) -> PbI2(s)↓ [Golden yellow, dissolves in hot water]",
        "Fe3+(aq) + 3OH-(aq) -> Fe(OH)3(s)↓ [Reddish-brown rust]",
        "Cu2+(aq) + 4NH3(aq) -> [Cu(NH3)4]2+(aq) [Deep royal sapphire blue]"
      ),
      steps = listOf(
        ExperimentStep(1, "Place test tubes in rack.", "SETUP_TUBES", "Prepare test tubes.", "vessel == TEST_TUBE"),
        ExperimentStep(2, "Add unknown cation solution and treat with dilute HCl to test for Group I precipitate.", "ADD_HCL", "Add dilute HCl.", "has_chemical(hcl)"),
        ExperimentStep(3, "To tube with Fe3+, add aqueous ammonia and observe rust-brown Fe(OH)3.", "TEST_FE", "Add NH3 to iron solution.", "has_chemical(nh3) && has_chemical(fecl3)"),
        ExperimentStep(4, "To tube with Cu2+, add excess aqueous ammonia to observe deep royal blue [Cu(NH3)4]2+ complex.", "TEST_CU_NH3", "Add excess NH3 to CuSO4.", "has_chemical(nh3) && has_chemical(cuso4)")
      ),
      vivaQuestions = listOf(
        VivaCard("viva-15", "How do you distinguish between AgCl and PbCl2 precipitates?", "PbCl2 is soluble in boiling water, while AgCl is insoluble in boiling water but readily soluble in dilute aqueous ammonia.", "Analysis")
      ),
      safetyAlerts = listOf("Perform ammonia reactions in fume hood to avoid respiratory irritation."),
      expectedObservations = "AgCl curdy white precipitate dissolves in ammonia. Iron forms a gelatinous reddish-brown precipitate. Copper initially precipitates pale blue Cu(OH)2, then clears to a mesmerizing intense royal blue solution with excess ammonia.",
      references = listOf("Svehla, G. Vogel's Qualitative Inorganic Analysis")
    ),

    // 11. Rate of Reaction: Na2S2O3 + HCl
    Experiment(
      id = "chem-11-reaction-rate",
      departmentId = "chemistry",
      title = "Reaction Kinetics: Na2S2O3 + HCl",
      level = "High School / College",
      difficultyDots = 2,
      durationMinutes = 25,
      aim = "Investigate the effect of reactant concentration and temperature on the rate of reaction between sodium thiosulfate and hydrochloric acid by measuring the time required for precipitated colloidal sulfur to obscure a cross.",
      theoryMarkdown = "Sodium thiosulfate reacts with hydrochloric acid to precipitate elemental colloidal sulfur: Na2S2O3(aq) + 2HCl(aq) -> 2NaCl(aq) + SO2(g) + S(s)↓ + H2O(l). The precipitated sulfur particles cause increasing turbidity. By timing until a black cross viewed through the bottom of the beaker disappears, the reaction rate (1/t) can be quantified. The rate law is Rate = k [Na2S2O3]^m [HCl]^n. Temperature dependence follows the Arrhenius equation: k = A * exp(-Ea / (R*T)).",
      chemicalEquations = listOf(
        "Na2S2O3(aq) + 2HCl(aq) -> 2NaCl(aq) + SO2(g)↑ + S(s)↓ [Colloidal yellow-white] + H2O(l)",
        "Rate = -d[S2O3 2-]/dt = k [Na2S2O3]^1 (Pseudo first-order in thiosulfate)"
      ),
      steps = listOf(
        ExperimentStep(1, "Place a 100 mL beaker directly over a printed black cross mark on the bench.", "SETUP_CROSS", "Position beaker over visual cross.", "vessel == BEAKER"),
        ExperimentStep(2, "Add 25.0 mL of 0.1 M Na2S2O3 and 25.0 mL distilled water to beaker.", "ADD_THIO", "Dispense thiosulfate solution.", "has_chemical(na2s2o3)"),
        ExperimentStep(3, "Add 5.0 mL of 1.0 M HCl, immediately start the digital stopwatch, and swirl.", "START_TIMER", "Add HCl and start timer.", "has_chemical(hcl)"),
        ExperimentStep(4, "Observe colloidal sulfur formation until the cross mark becomes completely obscured; stop timer.", "RECORD_TIME", "Wait for turbidity to obscure cross.", "vessel_ready")
      ),
      vivaQuestions = listOf(
        VivaCard("viva-16", "Why does the rate of reaction approximately double for every 10 °C increase in temperature?", "According to Maxwell-Boltzmann distribution, an increase in temperature significantly increases the fraction of molecules possessing kinetic energy greater than the activation energy (Ea).", "Analysis")
      ),
      safetyAlerts = listOf("Sulfur dioxide (SO2) gas is released; asthmatics should take caution. Use in ventilated area."),
      expectedObservations = "The solution initially appears clear, gradually turns milky pale yellow due to colloidal sulfur nucleation, and within ~45 seconds becomes entirely opaque, obscuring the cross underneath.",
      references = listOf("Atkins' Physical Chemistry, Chemical Kinetics")
    ),

    // 12. Iodine Clock Reaction
    Experiment(
      id = "chem-12-iodine-clock",
      departmentId = "chemistry",
      title = "Iodine Clock Reaction (Landolt)",
      level = "Undergraduate",
      difficultyDots = 3,
      durationMinutes = 30,
      aim = "Study the chemical clock kinetics of iodide oxidation in the presence of starch and thiosulfate, observing the abrupt delayed appearance of a deep blue-black triiodide-starch complex.",
      theoryMarkdown = "The classic Landolt iodine clock involves competing fast and slow redox steps: Slow: H2O2 + 2I- + 2H+ -> I2 + 2H2O. Fast: I2 + 2S2O3 2- -> 2I- + S4O6 2-. As long as thiosulfate is present, newly generated iodine is instantly scavenged back to iodide, keeping the solution clear. As soon as all thiosulfate is completely consumed, free iodine accumulates and reacts with iodide to form triiodide (I3-), which binds inside the helical amylose coil of starch to form a dramatic, sudden deep midnight blue-black complex.",
      chemicalEquations = listOf(
        "Slow Step: H2O2 + 2I- + 2H+ -> I2 + 2H2O (Rate determining)",
        "Fast Scavenge: I2 + 2S2O3 2- -> 2I- + S4O6 2-",
        "Endpoint Indication: I3- + Starch -> [Starch-I3-] complex [Deep midnight blue-black]"
      ),
      steps = listOf(
        ExperimentStep(1, "In Beaker 1, combine 20 mL Potassium Iodide (KI), 5 mL Sodium Thiosulfate, and 5 mL Starch indicator.", "PREP_MIXTURE_A", "Prepare Solution A with KI, thiosulfate, and starch.", "has_chemical(ki) && has_chemical(na2s2o3) && has_chemical(starch_solution)"),
        ExperimentStep(2, "In Beaker 2, measure 20 mL of oxidizing agent (dilute acidified oxidizer/KMnO4/H2O2).", "PREP_MIXTURE_B", "Prepare oxidant.", "vessel_ready"),
        ExperimentStep(3, "Pour Beaker 2 rapidly into Beaker 1, start the stopwatch, and swirl continuously.", "MIX_CLOCK", "Mix solutions and start timing.", "vessel_ready"),
        ExperimentStep(4, "Observe the sudden, instantaneous jump from crystal clear to dark midnight blue-black.", "OBSERVE_FLASH", "Watch for abrupt color flash.", "vessel_ready")
      ),
      vivaQuestions = listOf(
        VivaCard("viva-17", "What causes the time delay before the blue-black color appears?", "Thiosulfate rapidly reduces iodine back to iodide. Only when thiosulfate is completely exhausted can free iodine interact with starch.", "Recall")
      ),
      safetyAlerts = listOf("Wear eye protection and avoid skin contact with iodine solutions."),
      expectedObservations = "The liquid remains completely water-clear for 35 seconds, then in a fraction of a second flashes into an opaque, stunning midnight blue-black.",
      references = listOf("Shakhashiri, Chemical Demonstrations Vol. 4")
    ),

    // 13. Water Hardness by EDTA Complexometry
    Experiment(
      id = "chem-13-edta-hardness",
      departmentId = "chemistry",
      title = "Total Water Hardness by EDTA Titration",
      level = "Undergraduate",
      difficultyDots = 3,
      durationMinutes = 30,
      aim = "Determine total water hardness (expressed as mg/L CaCO3 equivalent) by complexometric titration with standard disodium EDTA at pH 10 using Eriochrome Black T indicator.",
      theoryMarkdown = "Water hardness is caused by multivalent metal cations, primarily Ca2+ and Mg2+. Disodium EDTA (Na2H2Y) is a hexadentate chelating agent that forms extremely stable, soluble 1:1 octahedral chelate complexes with Ca2+ and Mg2+. At pH 10 (buffered with NH3/NH4Cl), Eriochrome Black T (EBT) binds Mg2+ to form a wine-red complex. EDTA binds free Ca2+ first (Kstab = 10^10.7), then extracts Mg2+ from the indicator-dye complex (Kstab = 10^8.7), releasing free blue EBT indicator to signal the sharp equivalence endpoint: Red-Wine -> Pure Sky Blue.",
      chemicalEquations = listOf(
        "Ca2+(aq) + H2Y2-(aq) -> [CaY]2-(aq) + 2H+(aq)",
        "Mg-EBT [Wine Red] + H2Y2- -> [MgY]2- + Free EBT [Steel/Sky Blue] (pH 10)"
      ),
      steps = listOf(
        ExperimentStep(1, "Place 50.0 mL of tap or hard water sample into a 250 mL conical flask.", "ADD_SAMPLE", "Add water sample.", "has_chemical(distilled_water)"),
        ExperimentStep(2, "Add 2.0 mL of NH3 buffer solution to establish and hold pH at 10.0.", "ADD_BUFFER", "Add ammonia buffer.", "has_chemical(nh3)"),
        ExperimentStep(3, "Add 2 drops of indicator. Observe the wine-red coloration.", "ADD_EBT", "Add indicator and observe wine-red color.", "vessel_ready"),
        ExperimentStep(4, "Titrate with 0.010 M standard Na2EDTA until the wine-red color transitions to clear distinct sky blue.", "TITRATE_EDTA", "Titrate until pure blue endpoint.", "has_chemical(edta)")
      ),
      vivaQuestions = listOf(
        VivaCard("viva-18", "Why must the titration be carried out at pH 10?", "At lower pH, EDTA is protonated and cannot chelate efficiently; at higher pH (>11), Mg(OH)2 precipitates out of solution.", "Analysis")
      ),
      safetyAlerts = listOf("Ammonia buffer has a pungent odor; use in a fume hood."),
      expectedObservations = "The initial wine-red solution turns violet as endpoint nears, culminating in an unmistakable transition to brilliant pure sky blue with zero reddish tint.",
      references = listOf("Standard Methods for the Examination of Water and Wastewater")
    ),

    // 14. CaCO3 + HCl Gas Evolution
    Experiment(
      id = "chem-14-gas-evolution",
      departmentId = "chemistry",
      title = "Gas Evolution: CaCO3 + HCl Stoichiometry",
      level = "High School / College",
      difficultyDots = 2,
      durationMinutes = 20,
      aim = "Measure mass loss and volume of carbon dioxide (CO2) evolved during the acid-carbonate neutralization reaction, verifying the ideal gas law.",
      theoryMarkdown = "When solid calcium carbonate reacts with hydrochloric acid, vigorous effervescence occurs as carbonic acid decomposes into water and carbon dioxide gas: CaCO3(s) + 2HCl(aq) -> CaCl2(aq) + H2O(l) + CO2(g)↑. Placing the reaction flask on an analytical balance allows real-time measurement of mass loss corresponding to the escaped CO2 mass. Using PV = nRT, the theoretical molar volume (approx 24.5 L/mol at 25 °C) can be determined.",
      chemicalEquations = listOf(
        "CaCO3(s) + 2HCl(aq) -> CaCl2(aq) + H2O(l) + CO2(g)↑",
        "Net: CO3 2-(aq) + 2H+(aq) -> H2O(l) + CO2(g)↑ (Vigorous Effervescence)"
      ),
      steps = listOf(
        ExperimentStep(1, "Place a conical flask containing 50.0 mL of 1.0 M HCl onto the analytical digital balance.", "WEIGH_FLASK", "Place flask with HCl on balance.", "has_chemical(hcl)"),
        ExperimentStep(2, "Tare the digital balance to 0.000 g.", "TARE_BALANCE", "Tare balance.", "vessel_ready"),
        ExperimentStep(3, "Weigh out exactly 2.00 g of powdered Calcium Carbonate (CaCO3).", "WEIGH_CACO3", "Measure CaCO3 powder.", "has_chemical(caco3)"),
        ExperimentStep(4, "Add CaCO3 powder to the acid, observe vigorous bubbling effervescence, and record the mass loss.", "OBSERVE_GAS", "Observe bubbling and mass decrease as CO2 leaves.", "has_chemical(caco3) && has_chemical(hcl)")
      ),
      vivaQuestions = listOf(
        VivaCard("viva-19", "Why is the observed mass loss slightly less than theoretical CO2 yield?", "A small portion of generated CO2 dissolves in the aqueous solution as aqueous carbonic acid (H2CO3 / HCO3-).", "Application")
      ),
      safetyAlerts = listOf("Acid spray may occur during rapid bubbling; keep face away from vessel neck."),
      expectedObservations = "Instantaneous white foam and violent effervescent bubbling. The balance readout steadily drops as 0.88 g of CO2 gas escapes into the air.",
      references = listOf("General Chemistry: Principles and Modern Applications (Petrucci)")
    ),

    // 15. Enthalpy of Neutralization
    Experiment(
      id = "chem-15-enthalpy-neutralization",
      departmentId = "chemistry",
      title = "Thermochemistry: Enthalpy of Neutralization",
      level = "Undergraduate",
      difficultyDots = 2,
      durationMinutes = 25,
      aim = "Measure the temperature change (ΔT) during the neutralization of HCl by NaOH in a coffee-cup calorimeter and calculate the molar enthalpy of neutralization (ΔHneut).",
      theoryMarkdown = "The neutralization of a strong acid by a strong base is an exothermic process. The heat evolved (q) is absorbed by the solution and calorimeter: q_rxn = -(m_soln * c_s * ΔT + C_cal * ΔT), where c_s is the specific heat capacity of water (4.184 J/g·°C). For any strong acid-strong base pair: H+(aq) + OH-(aq) -> H2O(l), the theoretical molar enthalpy is ΔH°neut = -57.1 kJ/mol at 298 K.",
      chemicalEquations = listOf(
        "HCl(aq) + NaOH(aq) -> NaCl(aq) + H2O(l) + Heat",
        "H+(aq) + OH-(aq) -> H2O(l)   [ΔH° = -57.1 kJ/mol Exothermic]"
      ),
      steps = listOf(
        ExperimentStep(1, "Place an insulated calorimeter beaker on the bench with the digital thermometer inserted.", "SETUP_CALORIMETER", "Prepare calorimeter beaker with thermometer.", "vessel == BEAKER"),
        ExperimentStep(2, "Measure 50.0 mL of 1.0 M HCl into the calorimeter and record initial temperature T1 (~22.0 °C).", "ADD_HCL", "Add 50 mL HCl and note T1.", "has_chemical(hcl)"),
        ExperimentStep(3, "Measure 50.0 mL of 1.0 M NaOH in a graduated cylinder at the same temperature T1.", "MEASURE_NAOH", "Prepare NaOH.", "has_chemical(naoh)"),
        ExperimentStep(4, "Pour NaOH rapidly into the calorimeter, turn on magnetic stirring, and log temperature peak T2.", "MIX_AND_LOG", "Mix and observe temperature spike.", "has_chemical(hcl) && has_chemical(naoh)")
      ),
      vivaQuestions = listOf(
        VivaCard("viva-20", "Why is the enthalpy of neutralization of weak acetic acid by NaOH slightly less exothermic (~ -55.8 kJ/mol)?", "A portion of the energy released by neutralization is consumed in the endothermic complete dissociation of undissociated CH3COOH molecules.", "Analysis")
      ),
      safetyAlerts = listOf("Handle caustic solutions with gloves; wear eye protection."),
      expectedObservations = "The temperature rises swiftly from 22.0 °C to approximately 28.7 °C, representing a ΔT of ~6.7 °C, confirming the exothermic release of 57 kJ per mole of water formed.",
      references = listOf("Physical Chemistry by P. W. Atkins, Calorimetry Chapters")
    )
  )
}
