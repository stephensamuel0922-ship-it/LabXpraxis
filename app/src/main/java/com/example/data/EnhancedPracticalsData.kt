package com.example.data

import com.example.ui.components.BloodGroupPattern
import com.example.ui.components.SceneSpec

data class PracticalStep(
  val title: String,
  val instruction: String,
  val why: String,
  val scene: SceneSpec
)

data class EnhancedPractical(
  val id: String,
  val title: String,
  val course: String,
  val objective: String,
  val steps: List<PracticalStep>,
  val viva: String,
  val africaNote: String,
  val linkedExperimentId: String? = null,
  val isMedicalHealthLab: Boolean = false
)

data class IChcProblem(
  val id: String,
  val code: String,
  val title: String,
  val subtitle: String,
  val scenario: String,
  val dataGiven: List<String>,
  val tasks: List<String>,
  val stepHints: List<String>,
  val verifiedSolution: List<String>,
  val safetyNote: String? = null,
  val linkedExperimentId: String? = null
)

object EnhancedPracticalsData {

  val list: List<EnhancedPractical> = listOf(
    EnhancedPractical(
      id = "practical-gram-stain-3d",
      title = "Differential Gram Staining (3D Guided)",
      course = "Medical Microbiology • Bacteriology",
      objective = "Distinguish Gram-positive cocci from Gram-negative rods across all 5 staining stages.",
      linkedExperimentId = "micro-01-gram-staining",
      steps = listOf(
        PracticalStep(
          title = "Prepare & Heat-Fix Smear",
          instruction = "Spread a thin bacterial smear on a clean glass slide, air-dry, and pass gently over a flame to fix cells.",
          why = "Heat fixing adheres bacteria firmly to the slide so reagents do not wash them away during rinsing.",
          scene = SceneSpec.Gram(stage = 0)
        ),
        PracticalStep(
          title = "Apply Crystal Violet (Primary Stain)",
          instruction = "Flood the fixed smear with Crystal Violet for 60 seconds, then rinse gently with water.",
          why = "Both Gram-positive and Gram-negative cells absorb the purple Crystal Violet dye.",
          scene = SceneSpec.Gram(stage = 1)
        ),
        PracticalStep(
          title = "Add Gram's Iodine Mordant",
          instruction = "Cover the smear with Gram's Iodine for 60 seconds to form large Crystal Violet–Iodine (CV-I) complexes.",
          why = "Iodine locks the primary stain inside thick peptidoglycan cell walls as an insoluble dark-violet complex.",
          scene = SceneSpec.Gram(stage = 2)
        ),
        PracticalStep(
          title = "Decolorize with 95% Ethanol",
          instruction = "Tilt the slide and apply 95% ethanol for 10–15 seconds until the runoff is clear, then rinse immediately.",
          why = "Alcohol dissolves the outer lipid layer of Gram-negative rods and washes out CV-I, while shrinking thick Gram-positive walls.",
          scene = SceneSpec.Gram(stage = 3)
        ),
        PracticalStep(
          title = "Counterstain with Safranin",
          instruction = "Apply Safranin for 45 seconds, rinse, blot dry, and inspect under 100x oil immersion.",
          why = "Colorless Gram-negative rods turn pink/red while Gram-positive cocci stay deep purple.",
          scene = SceneSpec.Gram(stage = 4)
        )
      ),
      viva = "Why must ethanol decolorization never exceed 15–20 seconds?",
      africaNote = "Rapid Gram staining of sputum, CSF, or wound swabs helps regional clinics choose targeted antibiotics immediately while cultures are still incubating."
    ),

    EnhancedPractical(
      id = "practical-malaria-giemsa-3d",
      title = "Malaria Blood Film & Plasmodium Detection",
      course = "Clinical Parasitology • Hematology",
      objective = "Prepare thick and thin blood films, stain with 10% Giemsa, and identify ring-stage Plasmodium.",
      linkedExperimentId = "micro-01-gram-staining",
      isMedicalHealthLab = true,
      steps = listOf(
        PracticalStep(
          title = "Make Thick & Thin Blood Films",
          instruction = "Place a drop of blood in a circle for the thick film, and pull a second drop into a feathered thin smear.",
          why = "The thick film concentrates parasites for faster screening; the thin film preserves red blood cell shape to identify species.",
          scene = SceneSpec.Malaria(stage = 0)
        ),
        PracticalStep(
          title = "Fix ONLY the Thin Film with Methanol",
          instruction = "Touch absolute methanol to the thin film only. Never let methanol touch the thick film.",
          why = "Methanol locks red cells on the thin film, whereas the thick film must stay unfixed so red cells lyse during staining.",
          scene = SceneSpec.Malaria(stage = 1)
        ),
        PracticalStep(
          title = "Stain with 10% Giemsa (10 min)",
          instruction = "Flood both films with freshly diluted 10% Giemsa at pH 7.2 for 10 minutes, then rinse gently.",
          why = "Giemsa colors white blood cell nuclei purple, red cells pale pink, and parasite chromatin bright red.",
          scene = SceneSpec.Malaria(stage = 2)
        ),
        PracticalStep(
          title = "Scan at 100x Oil for Ring Forms",
          instruction = "Focus with immersion oil and look inside pink red cells for tiny blue rings carrying a red chromatin dot.",
          why = "Signet-ring trophozoites are the most common blood stage seen in acute Plasmodium falciparum malaria.",
          scene = SceneSpec.Malaria(stage = 3)
        ),
        PracticalStep(
          title = "Check for Crescent Gametocytes & Report",
          instruction = "Note any banana-shaped gametocytes with brown pigment, record Positive/Negative, and clean the lens.",
          why = "Accurate microscopy guides safe antimalarial dosing. Simulated values for learning — always see a health worker or clinic.",
          scene = SceneSpec.Malaria(stage = 4)
        )
      ),
      viva = "Why must the thick blood film never be fixed with methanol?",
      africaNote = "Across South Sudan and East Africa, quality Giemsa microscopy alongside Malaria Rapid Diagnostic Tests prevents unnecessary antibiotics and catches severe P. falciparum early. See a health worker or clinic for real care."
    ),

    EnhancedPractical(
      id = "practical-blood-grouping-3d",
      title = "ABO & Rhesus (D) Blood Grouping",
      course = "Immunohematology • Blood Bank",
      objective = "Interpret Anti-A, Anti-B, and Anti-D agglutination patterns on a glass slide.",
      isMedicalHealthLab = true,
      steps = listOf(
        PracticalStep(
          title = "Label Clean Slide Wells",
          instruction = "Place a clean glass slide on a white background and mark three zones: Anti-A, Anti-B, and Anti-D.",
          why = "Clear separation prevents reagent cross-contamination that causes false clumping.",
          scene = SceneSpec.BloodGroup(stage = 0)
        ),
        PracticalStep(
          title = "Add Three Drops of Blood",
          instruction = "Dispense one small drop of whole blood onto each of the three marked zones on the slide.",
          why = "Red blood cells carry A, B, and Rh(D) surface antigens tested independently in each drop.",
          scene = SceneSpec.BloodGroup(stage = 1)
        ),
        PracticalStep(
          title = "Add Antisera (Anti-A, Anti-B, Anti-D)",
          instruction = "Place 1 drop of blue Anti-A, yellow Anti-B, and colorless Anti-D next to each blood drop and mix with separate sticks.",
          why = "Matching antibodies cross-link red cell surface antigens to produce visible clumping (agglutination).",
          scene = SceneSpec.BloodGroup(stage = 2)
        ),
        PracticalStep(
          title = "Read Agglutination Result (A Positive)",
          instruction = "Rock the slide gently for 2 minutes. Clumping in Anti-A and Anti-D with smooth Anti-B indicates Blood Group A+.",
          why = "Confirmed ABO and Rh compatibility prevents fatal hemolytic transfusion reactions. Simulated values for learning — see a health worker or clinic.",
          scene = SceneSpec.BloodGroup(stage = 3, pattern = BloodGroupPattern(a = true, b = false, d = true))
        )
      ),
      viva = "Which blood group is the universal donor for red blood cells and why?",
      africaNote = "Safe blood grouping is critical in maternity wards and emergency trauma care in district hospitals. Always follow certified blood-bank cross-matching protocols and see a health worker or clinic."
    ),

    EnhancedPractical(
      id = "practical-microscope-optics-3d",
      title = "Compound Microscope & Fine Focus",
      course = "Foundational Lab Skills • Optics",
      objective = "Align illumination, rotate objective lenses, and adjust Z-axis focus safely without cracking the slide.",
      steps = listOf(
        PracticalStep(
          title = "Inspect Base, Stage & Illuminator",
          instruction = "Drag the 3D microscope to inspect the sturdy base, halogen light source, and mechanical stage clip.",
          why = "Checking light alignment before placing a specimen ensures even field illumination.",
          scene = SceneSpec.Microscope(focus = -0.8f)
        ),
        PracticalStep(
          title = "Coarse Focus at Low Power (10x)",
          instruction = "Mount the glass slide on the stage and bring the objective close using the 10x lens first.",
          why = "Starting at low power gives a wide field of view and keeps the working distance safe from the slide.",
          scene = SceneSpec.Microscope(focus = 0.2f)
        ),
        PracticalStep(
          title = "Fine Focus for Crisp Focal Plane",
          instruction = "Rotate the turret to 40x or 100x oil and use only the fine focus knob for razor-sharp resolution.",
          why = "High-power lenses sit fractions of a millimeter above the coverslip; fine focus prevents shattering glass.",
          scene = SceneSpec.Microscope(focus = 0.8f)
        )
      ),
      viva = "Why should you never use the coarse adjustment knob when viewing under the 100x oil lens?",
      africaNote = "Routine lens cleaning with lens tissue and wiping off immersion oil after every session keeps school and clinic microscopes sharp for years."
    ),

    EnhancedPractical(
      id = "practical-blood-smear-3d",
      title = "Peripheral Blood Film Morphology",
      course = "Hematology • Cellular Diagnostics",
      objective = "Identify biconcave red blood cells, multi-lobed neutrophils, and platelets in 3D.",
      isMedicalHealthLab = true,
      steps = listOf(
        PracticalStep(
          title = "Survey Erythrocytes (Red Blood Cells)",
          instruction = "Observe the uniform biconcave discs packed across the smear field.",
          why = "Red cells transport oxygen via hemoglobin; pale or irregular shapes warn of anaemia or sickle traits.",
          scene = SceneSpec.Blood
        ),
        PracticalStep(
          title = "Spot White Blood Cells & Platelets",
          instruction = "Locate the large purple multi-lobed neutrophil and tiny purple platelet fragments between red cells.",
          why = "White blood cells fight infection and platelets initiate clotting. Simulated values for learning — see a health worker or clinic.",
          scene = SceneSpec.Blood
        )
      ),
      viva = "How can you tell a mature red blood cell apart from a neutrophil on a stained blood smear?",
      africaNote = "Peripheral smears help evaluate severe anaemia from malaria, nutrition deficiencies, or sickle cell disease. See a health worker or clinic for real testing."
    ),

    EnhancedPractical(
      id = "practical-parasitology-3d",
      title = "Clinical Parasitology: Helminths, Ova & Cysts",
      course = "Parasitology & Tropical Medicine",
      objective = "Recognize motile helminth forms, thick-walled parasite eggs (ova), and protozoan cysts.",
      isMedicalHealthLab = true,
      steps = listOf(
        PracticalStep(
          title = "Observe Motile Helminth Larva",
          instruction = "Scan a wet mount at low power to detect smooth, undulating movement across the field.",
          why = "Characteristic motility separates live larvae from plant fibers or food debris in stool samples.",
          scene = SceneSpec.Parasite
        ),
        PracticalStep(
          title = "Measure Ova & Cysts",
          instruction = "Compare the golden oval eggs with thick outer shells against the smooth circular blue cyst.",
          why = "Egg shell thickness, size, and internal nuclei identify species cleanly. Simulated values for learning — see a health worker or clinic.",
          scene = SceneSpec.Parasite
        )
      ),
      viva = "Why is clean boiled or filtered water essential for breaking the transmission cycle of intestinal cysts?",
      africaNote = "Safe drinking water, handwashing, and sanitation reduce intestinal parasite transmission across schools and rural communities. Always see a health worker or clinic if ill."
    )
  )

  val ichcProblems: List<IChcProblem> = listOf(
    IChcProblem(
      id = "ichc-2027-a",
      code = "Problem A",
      title = "A Map of the Elements",
      subtitle = "Periodic Table Structure & Physical States",
      scenario = "In 1869, Dmitri Mendeleev arranged known elements by properties and left gaps. Using the 18-group periodic table, eight cells A–H are marked: A(P1,G1), B(P1,G18), C(P2,G14), D(P2,G16), E(P3,G1), F(P3,G17), G(P4,G8), H(P6,G11), with Group 1 and Group 18 shaded.",
      dataGiven = listOf(
        "A: Period 1, Group 1  |  B: Period 1, Group 18",
        "C: Period 2, Group 14 |  D: Period 2, Group 16",
        "E: Period 3, Group 1  |  F: Period 3, Group 17",
        "G: Period 4, Group 8  |  H: Period 6, Group 11",
        "Shaded columns: Group 1 and Group 18"
      ),
      tasks = listOf(
        "(a) Give the name and symbol of elements in cells A to H.",
        "(b) Name the two shaded groups of elements.",
        "(c) Which of the marked elements A to H are gases at room temperature (25 °C) and normal pressure?"
      ),
      stepHints = listOf(
        "Count periods (rows 1–7) from the top and groups (columns 1–18) from left to right.",
        "Remember Group 18 contains the Noble Gases; Group 1 below Hydrogen forms the Alkali Metals.",
        "At 25 °C and 1 atm, nonmetals H₂, He, O₂, and Cl₂ exist as gases, whereas Na, C, Fe, and Au are solids."
      ),
      verifiedSolution = listOf(
        "(a) A = Hydrogen (H), B = Helium (He), C = Carbon (C), D = Oxygen (O), E = Sodium (Na), F = Chlorine (Cl), G = Iron (Fe), H = Gold (Au).",
        "(b) Group 1 = Alkali metals (note: Hydrogen is in Group 1 but is a nonmetal); Group 18 = Noble gases.",
        "(c) Gases at 25 °C and 1 atm: A (Hydrogen, H₂), B (Helium, He), D (Oxygen, O₂), and F (Chlorine, Cl₂)."
      )
    ),
    IChcProblem(
      id = "ichc-2027-b",
      code = "Problem B",
      title = "A Glass of Water in the Ocean",
      subtitle = "Stoichiometry & Avogadro Particle Counting",
      scenario = "Molecules are extraordinarily small, so even a single 250 mL glass of pure water contains an astronomical number of H₂O molecules.",
      dataGiven = listOf(
        "Volume of pure water: V = 250 mL",
        "Density of water: ρ = 1.00 g/mL",
        "Molar mass of H₂O: M = 18.02 g/mol",
        "Avogadro constant: N_A = 6.022 × 10²³ mol⁻¹"
      ),
      tasks = listOf(
        "Calculate the exact number of water molecules in the 250 mL glass, showing every step."
      ),
      stepHints = listOf(
        "Step 1: Convert volume to mass using m = ρ × V.",
        "Step 2: Convert mass to moles using n = m / M.",
        "Step 3: Multiply moles by N_A to find molecule count N = n × N_A."
      ),
      verifiedSolution = listOf(
        "1. Mass: m = 250 mL × 1.00 g/mL = 250 g",
        "2. Moles: n = 250 g / 18.02 g/mol ≈ 13.873 mol",
        "3. Molecules: N = 13.873 mol × 6.022 × 10²³ mol⁻¹ ≈ 8.35 × 10²⁴ water molecules"
      ),
      linkedExperimentId = "chem-14-gas-evolution"
    ),
    IChcProblem(
      id = "ichc-2027-c",
      code = "Problem C",
      title = "Four White Powders",
      subtitle = "Qualitative Identification & Ionic Dissociation",
      scenario = "Four unlabeled jars P, Q, R, and S contain table salt (NaCl), sugar (sucrose), baking soda (NaHCO₃), and corn starch. Five laboratory tests distinguish them cleanly.",
      dataGiven = listOf(
        "P: Dissolves, no vinegar fizz, non-conductive, iodine stays brown, melts & smells of caramel",
        "Q: Dissolves, no vinegar fizz, conducts electricity, iodine stays brown, no change on heating",
        "R: Dissolves, strong fizzing with vinegar, conducts electricity, iodine stays brown, releases gas on heating",
        "S: Milky/insoluble, no vinegar fizz, non-conductive, turns blue-black with iodine, chars/burns on heating"
      ),
      tasks = listOf(
        "(a) Identify powders P, Q, R, and S and state the decisive observation for each.",
        "(b) Write a balanced equation for the vinegar fizzing reaction in Test 2.",
        "(c) Explain why aqueous Q and R conduct electricity while aqueous P does not."
      ),
      stepHints = listOf(
        "Starch forms a deep blue-black complex with iodine (Test 4). Carbonates fizz with acetic acid (Test 2).",
        "Sucrose is covalent/molecular (melts to caramel, zero ions); NaCl is an ionic salt with a very high melting point.",
        "Remember electrical conductivity in solution requires mobile charged ions."
      ),
      verifiedSolution = listOf(
        "(a) P = Sugar (sucrose) — dissolves without conducting and caramelizes on heating; Q = Table salt (NaCl) — dissolves, conducts, no fizzing, stable to spoon heating; R = Baking soda (NaHCO₃) — strong fizzing with vinegar; S = Corn starch — turns blue-black with iodine and stays insoluble.",
        "(b) NaHCO₃(s) + CH₃COOH(aq) → CH₃COONa(aq) + H₂O(l) + CO₂(g)↑",
        "(c) Q (NaCl) and R (NaHCO₃) are ionic compounds that dissociate into mobile hydrated ions (Na⁺, Cl⁻, HCO₃⁻) capable of carrying electric current. P (sucrose) is a molecular covalent compound that dissolves as neutral intact molecules without forming ions."
      ),
      linkedExperimentId = "chem-12-iodine-clock"
    ),
    IChcProblem(
      id = "ichc-2027-d",
      code = "Problem D",
      title = "The Fizz in a Soda Bottle",
      subtitle = "Henry's Law, Ideal Gas Escape & Carbonic Acid pH",
      scenario = "A 1.50 L bottle is filled with pure water and sealed under 3.0 atm of CO₂ at 25 °C. After opening, it equilibrates with air (p(CO₂) = 4.2 × 10⁻⁴ atm).",
      dataGiven = listOf(
        "V = 1.50 L, T = 25 °C (298.15 K), p_closed = 3.0 atm",
        "K_H(CO₂, 25 °C) = 3.4 × 10⁻² mol L⁻¹ atm⁻¹",
        "p_air(CO₂) = 4.2 × 10⁻⁴ atm",
        "CO₂(aq) + H₂O(l) ⇌ H⁺(aq) + HCO₃⁻(aq), K_a = 4.5 × 10⁻⁷ mol/L",
        "M(CO₂) = 44.01 g/mol, R = 0.08206 L·atm·mol⁻¹·K⁻¹"
      ),
      tasks = listOf(
        "(a) Calculate the mass of CO₂ dissolved in the closed bottle.",
        "(b) Calculate the volume of CO₂ gas that escapes at 25 °C and 1.00 atm after equilibration with air.",
        "(c) Calculate the pH of the sparkling water right after opening and after going flat."
      ),
      stepHints = listOf(
        "Use Henry's Law c = K_H · p to find molarity before multiplying by 1.50 L and molar mass.",
        "Subtract flat equilibrium moles from initial moles, then use V = nRT / P at 298.15 K and 1.00 atm.",
        "Solve K_a = x² / (c - x) for [H⁺] = x, checking whether x is small relative to c (when flat, solve the quadratic!)."
      ),
      verifiedSolution = listOf(
        "(a) c₀ = 3.4×10⁻² × 3.0 = 0.102 mol/L → n₀ = 0.102 × 1.50 = 0.153 mol → m = 0.153 × 44.01 ≈ 6.73 g CO₂.",
        "(b) c_flat = 3.4×10⁻² × 4.2×10⁻⁴ = 1.428×10⁻⁵ mol/L (n_flat = 2.14×10⁻⁵ mol). Escaping Δn ≈ 0.153 mol → V = (0.153 × 0.08206 × 298.15) / 1.00 ≈ 3.74 L.",
        "(c) Freshly opened: [H⁺] ≈ √(4.5×10⁻⁷ × 0.102) ≈ 2.14×10⁻⁴ M → pH ≈ 3.67. Gone flat: solving x² + 4.5×10⁻⁷x - 6.43×10⁻¹² = 0 gives [H⁺] ≈ 2.32×10⁻⁶ M → pH ≈ 5.63."
      ),
      linkedExperimentId = "chem-06-buffers"
    ),
    IChcProblem(
      id = "ichc-2027-e",
      code = "Problem E",
      title = "Secret Messages with Invisible Ink",
      subtitle = "Kitchen Chemistry, Thermal Dehydration & Caramelization",
      scenario = "Compare lemon juice, milk, sugar water (1 tsp sugar in 3 tbsp water), and tap water as invisible inks on white paper heated gently with a dry iron.",
      dataGiven = listOf(
        "Liquids: Lemon juice, Milk, Sugar water, Tap water",
        "Medium: White cellulose printer paper",
        "Heat source: Dry household iron on a towel (no steam)"
      ),
      tasks = listOf(
        "(a) Write a clear observation protocol comparing all four fields after drying and during heating.",
        "(b) Identify which liquid produces the clearest message and explain why tap water stays invisible.",
        "(c) Explain chemically why lemon juice, milk, and sugar water brown before clean paper scorches."
      ),
      stepHints = listOf(
        "Observe transparency after 15 min drying, then which liquid turns golden-brown fastest upon heating.",
        "Tap water contains negligible dissolved organic solutes or acids.",
        "Think about acid-catalyzed dehydration of cellulose (lemon juice) and Maillard/caramelization reactions (milk, sugar)."
      ),
      verifiedSolution = listOf(
        "(a) After drying all four fields appear nearly invisible. Upon slow dry ironing, lemon juice turns dark brown first, followed by sugar water (golden-brown) and milk (light tan/brown), while tap water remains invisible.",
        "(b) Lemon juice gives the sharpest dark message because its citric acid rapidly weakens paper fibers. Tap water evaporates leaving only trace minerals that do not char or caramelize.",
        "(c) Citric acid in lemon juice catalyzes thermal dehydration of paper cellulose into darker carbon-rich compounds at lower temperatures; sugars in sugar water and milk caramelize, and milk proteins + lactose undergo Maillard browning."
      ),
      safetyNote = "Always have an adult operate the household iron. Never use an open flame or candle, and stop heating immediately once the writing appears."
    )
  )
}
