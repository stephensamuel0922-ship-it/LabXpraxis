package com.example.data

import com.example.data.model.Question
import com.example.data.model.QuestionType

object QuestionsData {

  val list: List<Question> = listOf(
    // Titration Questions
    Question(
      id = "q-chem-01-1",
      experimentId = "chem-01-strong-acid-base",
      type = QuestionType.MCQ,
      questionText = "Which visual indicator is most appropriate for titrating 0.1 M HCl with 0.1 M NaOH?",
      options = listOf("Phenolphthalein", "Methyl Orange", "Bromocresol Green", "Alizarin Yellow"),
      correctOptionIndex = 0,
      explanation = "Phenolphthalein has a sharp transition range (pH 8.2–10.0) that falls directly on the steep vertical equivalence inflection (pH 4 to 10) of a strong acid-strong base titration curve.",
      points = 10,
      bloomLevel = "Understand"
    ),
    Question(
      id = "q-chem-01-2",
      experimentId = "chem-01-strong-acid-base",
      type = QuestionType.NUMERIC,
      questionText = "If 25.0 mL of unknown HCl requires exactly 21.40 mL of 0.100 M NaOH to reach the phenolphthalein endpoint, calculate the molar concentration of HCl (in mol/L):",
      targetNumericValue = 0.0856,
      numericTolerance = 0.002,
      explanation = "Using M_acid * V_acid = M_base * V_base: M_acid = (0.100 M * 21.40 mL) / 25.0 mL = 0.0856 M.",
      points = 15,
      bloomLevel = "Apply"
    ),
    Question(
      id = "q-chem-01-3",
      experimentId = "chem-01-strong-acid-base",
      type = QuestionType.SHORT_ANSWER,
      questionText = "Explain why the equivalence point of a strong acid-strong base titration occurs at pH 7.00 at 25 °C.",
      rubricKeywords = listOf("autoionization", "neutral", "hydrolysis", "water", "neither"),
      explanation = "Neither Na+ nor Cl- undergoes hydrolysis in water. Consequently, the only H+ and OH- present at the equivalence point come from water autoionization (Kw = 1.0 x 10^-14), yielding [H+] = 10^-7 M, or pH 7.00.",
      points = 15,
      bloomLevel = "Analyze"
    ),

    // Weak Acid Titration & pKa
    Question(
      id = "q-chem-02-1",
      experimentId = "chem-02-weak-acid-base",
      type = QuestionType.NUMERIC,
      questionText = "At the half-equivalence point in the titration of 0.10 M acetic acid with 0.10 M NaOH, the measured pH is 4.76. What is the value of pKa for acetic acid?",
      targetNumericValue = 4.76,
      numericTolerance = 0.05,
      explanation = "According to the Henderson-Hasselbalch equation, pH = pKa + log([A-]/[HA]). At the half-equivalence point, [HA] = [A-], so log(1) = 0 and pH = pKa.",
      points = 10,
      bloomLevel = "Apply"
    ),
    Question(
      id = "q-chem-02-2",
      experimentId = "chem-02-weak-acid-base",
      type = QuestionType.MCQ,
      questionText = "Why is the equivalence point pH greater than 7 in a weak acid - strong base titration?",
      options = listOf(
        "The conjugate base A- hydrolyzes with water to produce OH- ions",
        "Excess strong base is required to reach stoichiometry",
        "The weak acid dissociates completely at high pH",
        "Carbon dioxide dissolves from the atmosphere"
      ),
      correctOptionIndex = 0,
      explanation = "At equivalence, only conjugate base CH3COO- exists, which reacts with water: CH3COO- + H2O <=> CH3COOH + OH-, causing an alkaline pH (~8.7).",
      points = 10,
      bloomLevel = "Analyze"
    ),

    // Redox KMnO4
    Question(
      id = "q-chem-03-1",
      experimentId = "chem-03-redox-titration",
      type = QuestionType.NUMERIC,
      questionText = "In the redox titration of Fe2+ with KMnO4 in acid, how many moles of Fe2+ are oxidized by 1 mole of MnO4-?",
      targetNumericValue = 5.0,
      numericTolerance = 0.1,
      explanation = "Permanganate is reduced from Mn(+7) to Mn(+2) (5 electrons gained), while Fe2+ is oxidized to Fe3+ (1 electron lost). Ratio is 5:1.",
      points = 10,
      bloomLevel = "Remember"
    ),

    // Gram Staining
    Question(
      id = "q-micro-01-1",
      experimentId = "micro-01-gram-staining",
      type = QuestionType.MCQ,
      questionText = "What color do Gram-negative bacteria appear after proper completion of the Gram stain procedure?",
      options = listOf("Pink / Red", "Dark Purple", "Bright Green", "Colorless"),
      correctOptionIndex = 0,
      explanation = "Gram-negative bacteria lose the crystal violet dye during ethanol decolorization due to their thin peptidoglycan layer and outer lipid membrane, taking up the pink safranin counterstain.",
      points = 10,
      bloomLevel = "Remember"
    ),
    Question(
      id = "q-micro-01-2",
      experimentId = "micro-01-gram-staining",
      type = QuestionType.SHORT_ANSWER,
      questionText = "Describe the physiological role of the 95% ethanol decolorization step in distinguishing bacterial cell walls.",
      rubricKeywords = listOf("ethanol", "peptidoglycan", "lipid", "decolorize", "outer membrane"),
      explanation = "Ethanol dissolves the lipid-rich outer membrane of Gram-negative bacteria and washes away the CV-I complex. In Gram-positive bacteria, ethanol dehydrates the thick peptidoglycan mesh, trapping the CV-I dye inside.",
      points = 15,
      bloomLevel = "Analyze"
    ),

    // Kirby-Bauer Susceptibility
    Question(
      id = "q-micro-04-1",
      experimentId = "micro-04-kirby-bauer",
      type = QuestionType.MCQ,
      questionText = "The boundary edge of a zone of inhibition on a Kirby-Bauer agar plate corresponds to which antibiotic concentration?",
      options = listOf(
        "The Minimum Inhibitory Concentration (MIC)",
        "The Maximum Tolerated Dose (MTD)",
        "The Minimum Bactericidal Concentration (MBC)",
        "Zero concentration"
      ),
      correctOptionIndex = 0,
      explanation = "As the antibiotic diffuses radially outward, its concentration drops until it equals the MIC of the bacterial isolate at the visible zone margin.",
      points = 10,
      bloomLevel = "Understand"
    ),

    // Aspirin Synthesis
    Question(
      id = "q-pharma-02-1",
      experimentId = "pharma-02-aspirin-synthesis",
      type = QuestionType.NUMERIC,
      questionText = "Calculate the theoretical yield (in grams) of aspirin (MW = 180.16 g/mol) synthesized from 2.00 g of salicylic acid (MW = 138.12 g/mol) with excess acetic anhydride:",
      targetNumericValue = 2.61,
      numericTolerance = 0.05,
      explanation = "Moles salicylic acid = 2.00 / 138.12 = 0.01448 mol. Theoretical yield = 0.01448 mol * 180.16 g/mol = 2.61 g.",
      points = 15,
      bloomLevel = "Apply"
    ),
    Question(
      id = "q-pharma-02-2",
      experimentId = "pharma-02-aspirin-synthesis",
      type = QuestionType.MCQ,
      questionText = "What observation confirms that the synthesized aspirin is pure and completely free of starting salicylic acid?",
      options = listOf(
        "FeCl3 solution shows no purple color change (remains yellow)",
        "The crystals dissolve completely in cold water",
        "The solution turns deep magenta with ninhydrin",
        "The pH drops below 1.0"
      ),
      correctOptionIndex = 0,
      explanation = "FeCl3 forms an intense violet-purple complex with phenolic -OH groups. Because the phenolic -OH in aspirin is acetylated into an ester, pure aspirin shows no reaction with FeCl3.",
      points = 10,
      bloomLevel = "Evaluate"
    ),

    // Food Science: Vitamin C
    Question(
      id = "q-food-02-1",
      experimentId = "food-02-vitamin-c-titration",
      type = QuestionType.MCQ,
      questionText = "What serves as the indicator and signals the endpoint in the iodometric titration of Vitamin C?",
      options = listOf(
        "Starch solution, turning dark blue-black with free iodine",
        "Phenolphthalein, turning faint pink",
        "Methyl orange, turning yellow",
        "Potassium chromate, forming red precipitate"
      ),
      correctOptionIndex = 0,
      explanation = "As soon as all ascorbic acid is oxidized, the first trace excess of iodine forms triiodide which complexes with the amylose coils in starch to produce a vivid midnight blue-black.",
      points = 10,
      bloomLevel = "Understand"
    ),

    // Forensic Science: Luminol
    Question(
      id = "q-forensic-05-1",
      experimentId = "forensic-05-luminol-test",
      type = QuestionType.MCQ,
      questionText = "What component of blood catalyzes the oxidation and blue chemiluminescence of luminol?",
      options = listOf(
        "Iron(III) in the heme group of hemoglobin",
        "Fibrinogen in blood plasma",
        "White blood cell nuclei",
        "Sodium chloride in serum"
      ),
      correctOptionIndex = 0,
      explanation = "The iron ion in heme catalyzes the decomposition of hydrogen peroxide into reactive oxygen radicals, which oxidizes luminol into excited 3-aminophthalate, emitting 425 nm blue light.",
      points = 10,
      bloomLevel = "Remember"
    ),

    // Petroleum: Flash Point
    Question(
      id = "q-petro-03-1",
      experimentId = "petro-03-flash-point",
      type = QuestionType.MCQ,
      questionText = "How is the flash point defined in the Pensky-Martens closed-cup test?",
      options = listOf(
        "The lowest temperature at which fuel vapor ignites momentarily across the cup surface",
        "The temperature at which fuel sustains continuous combustion for 5 seconds",
        "The boiling point of the lightest hydrocarbon fraction",
        "The temperature at which paraffin wax crystals first precipitate"
      ),
      correctOptionIndex = 0,
      explanation = "Flash point is the lowest temperature at which vapors form an ignitable mixture that produces a momentary flash upon application of test flame; fire point requires sustained burning.",
      points = 10,
      bloomLevel = "Understand"
    )
  )

  fun getByExperiment(experimentId: String): List<Question> =
    list.filter { it.experimentId.equals(experimentId, ignoreCase = true) }
}
