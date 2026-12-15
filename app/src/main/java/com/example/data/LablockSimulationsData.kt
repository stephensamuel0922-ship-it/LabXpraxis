package com.example.data

enum class LablockSimKind {
  CBC,
  CODON,
  PUNNETT,
  DIAGNOSTIC_2X2,
  ACTION_POTENTIAL
}

data class LablockQuizItem(
  val question: String,
  val options: List<String>,
  val correctIndex: Int
)

data class LablockQaItem(
  val question: String,
  val answer: String,
  val labTitle: String
)

data class LablockPractical(
  val id: String,
  val title: String,
  val category: String,
  val level: String,
  val minutes: Int,
  val simKind: LablockSimKind,
  val aim: String,
  val principle: String,
  val procedure: List<String>,
  val quiz: List<LablockQuizItem>,
  val qa: List<LablockQaItem>
)

object LablockSimulationsData {

  val practicals: List<LablockPractical> = listOf(
    LablockPractical(
      id = "lablock-cbc-indices",
      title = "Complete Blood Count & Red Cell Indices",
      category = "Haematology",
      level = "MLS Practical",
      minutes = 15,
      simKind = LablockSimKind.CBC,
      aim = "Calculate MCV, MCH, and MCHC from haemoglobin, RBC count, and haematocrit, and classify anaemia patterns (microcytic, normocytic, macrocytic) using sex-specific reference ranges.",
      principle = "Red cell indices describe erythrocyte size (MCV = Hct × 10 / RBC in fL) and haemoglobin content (MCH = Hb × 10 / RBC in pg; MCHC = Hb / Hct × 100 in g/dL). Combined with haemoglobin concentration, MCV separates microcytic (e.g. iron deficiency), normocytic (acute blood loss), and macrocytic (B12/folate deficiency) patterns.",
      procedure = listOf(
        "Select patient sex (Male or Female) to apply the appropriate adult reference range.",
        "Enter or adjust Haemoglobin (g/dL), RBC count (×10¹²/L), Haematocrit (%), WBC, and Platelets.",
        "Observe MCV, MCH, and MCHC calculated automatically with Low / Normal / High flags.",
        "Lower Hb below the reference limit and vary Hct or RBC to test microcytic (<80 fL) vs macrocytic (>100 fL) classification."
      ),
      quiz = listOf(
        LablockQuizItem(
          question = "Which formula correctly calculates Mean Corpuscular Volume (MCV) in femtolitres (fL)?",
          options = listOf(
            "(Haematocrit % × 10) / RBC (×10¹²/L)",
            "(Haemoglobin g/dL × 100) / Haematocrit %",
            "(Haemoglobin g/dL × 10) / WBC (×10⁹/L)",
            "RBC × Haematocrit % / 10"
          ),
          correctIndex = 0
        ),
        LablockQuizItem(
          question = "A patient has Hb 9.2 g/dL and MCV 68 fL. Which morphological pattern is present?",
          options = listOf(
            "Normocytic anaemia",
            "Microcytic anaemia",
            "Macrocytic anaemia",
            "Polycythaemia"
          ),
          correctIndex = 1
        ),
        LablockQuizItem(
          question = "Which index measures the average concentration of haemoglobin within a given volume of packed red cells?",
          options = listOf("MCV", "RDW", "MCHC", "Plateletcrit"),
          correctIndex = 2
        )
      ),
      qa = listOf(
        LablockQaItem(
          question = "Why does MCV help narrow down the cause of low haemoglobin?",
          answer = "MCV measures average red cell volume. Microcytic (<80 fL) points toward impaired haemoglobin synthesis (iron deficiency or thalassaemia), whereas macrocytic (>100 fL) suggests impaired DNA synthesis (B12 or folate deficiency).",
          labTitle = "Complete Blood Count & Red Cell Indices"
        ),
        LablockQaItem(
          question = "What causes an artificially high MCHC?",
          answer = "Lipemia, cold agglutinins (clumped RBCs lowering the measured RBC count), or severe intravascular haemolysis can falsely elevate calculated MCHC above 36 g/dL.",
          labTitle = "Complete Blood Count & Red Cell Indices"
        )
      )
    ),
    LablockPractical(
      id = "lablock-codon-translation",
      title = "DNA to mRNA & Codon Translation",
      category = "Molecular Biology",
      level = "MLS Practical",
      minutes = 12,
      simKind = LablockSimKind.CODON,
      aim = "Transcribe a DNA coding strand into mRNA and translate nucleotide triplets from the first AUG start codon to a stop codon.",
      principle = "In the genetic code, each non-overlapping triplet (codon) specifies one amino acid or a translation termination signal (UAA, UAG, UGA). Translation initiates at the first AUG (Methionine) and proceeds in the 5'→3' reading frame until a stop codon releases the polypeptide.",
      procedure = listOf(
        "Enter a DNA coding strand sequence containing only bases A, T, G, and C.",
        "Inspect the transcribed mRNA strand where thymine (T) corresponds to uracil (U).",
        "Locate the first AUG start codon that sets the open reading frame.",
        "Read the translated amino acid chips until a Stop codon terminates translation."
      ),
      quiz = listOf(
        LablockQuizItem(
          question = "Which mRNA codon acts as the canonical start codon encoding Methionine (Met)?",
          options = listOf("UAA", "AUG", "UGG", "GCA"),
          correctIndex = 1
        ),
        LablockQuizItem(
          question = "Which of the following is a translation stop codon in mRNA?",
          options = listOf("UAG", "AUG", "UUU", "CCG"),
          correctIndex = 0
        ),
        LablockQuizItem(
          question = "During transcription of a DNA coding strand, thymine (T) corresponds to which base in mRNA?",
          options = listOf("Cytosine (C)", "Guanine (G)", "Uracil (U)", "Adenine (A)"),
          correctIndex = 2
        )
      ),
      qa = listOf(
        LablockQaItem(
          question = "What happens if a single base is inserted before the stop codon?",
          answer = "An insertion that is not a multiple of 3 causes a frameshift mutation, altering every downstream codon and often introducing a premature stop codon.",
          labTitle = "DNA to mRNA & Codon Translation"
        )
      )
    ),
    LablockPractical(
      id = "lablock-punnett-cross",
      title = "Mendelian Monohybrid Punnett Cross",
      category = "Genetics",
      level = "Foundations",
      minutes = 10,
      simKind = LablockSimKind.PUNNETT,
      aim = "Predict offspring genotypic and phenotypic ratios for a single-locus Mendelian trait using a 2×2 Punnett square.",
      principle = "According to Mendel's Law of Segregation, diploid parents carry two alleles per autosomal locus and pass one allele at random into each gamete. Combining parental gametes in a 2×2 grid yields the expected probability distribution of homozygous dominant (AA), heterozygous (Aa), and homozygous recessive (aa) genotypes.",
      procedure = listOf(
        "Select Parent 1 genotype (AA, Aa, or aa).",
        "Select Parent 2 genotype (AA, Aa, or aa).",
        "Examine each of the four offspring cells in the 2×2 Punnett grid.",
        "Compare the genotypic ratio (AA : Aa : aa) against the dominant-to-recessive phenotypic ratio."
      ),
      quiz = listOf(
        LablockQuizItem(
          question = "In a cross between two heterozygotes (Aa × Aa), what is the expected genotypic ratio AA : Aa : aa?",
          options = listOf("1 : 2 : 1", "3 : 1 : 0", "2 : 2 : 0", "1 : 1 : 2"),
          correctIndex = 0
        ),
        LablockQuizItem(
          question = "In a cross between Aa and aa, what fraction of offspring express the recessive phenotype?",
          options = listOf("0 out of 4", "1 out of 4", "2 out of 4 (50%)", "3 out of 4 (75%)"),
          correctIndex = 2
        )
      ),
      qa = listOf(
        LablockQaItem(
          question = "Why can a carrier cross (Aa × Aa) produce an affected child (aa) even when neither parent shows the recessive trait?",
          answer = "Each heterozygous parent carries one recessive 'a' allele; there is a 1 in 4 (25%) probability per pregnancy that both gametes contribute 'a', yielding genotype aa.",
          labTitle = "Mendelian Monohybrid Punnett Cross"
        )
      )
    ),
    LablockPractical(
      id = "lablock-diagnostic-2x2",
      title = "Diagnostic Test Evaluation (2×2 Matrix)",
      category = "Epidemiology & Lab QC",
      level = "MLS Practical",
      minutes = 15,
      simKind = LablockSimKind.DIAGNOSTIC_2X2,
      aim = "Evaluate a diagnostic assay by computing sensitivity, specificity, positive predictive value (PPV), negative predictive value (NPV), and overall accuracy from a 2×2 contingency table.",
      principle = "Sensitivity = TP / (TP + FN) measures how well a test detects true disease; specificity = TN / (TN + FP) measures how well it rules out disease in healthy individuals. Unlike sensitivity and specificity, PPV and NPV depend heavily on disease prevalence in the tested population.",
      procedure = listOf(
        "Enter True Positive (TP), False Positive (FP), False Negative (FN), and True Negative (TN) counts.",
        "Review Sensitivity and Specificity values calculated in real time.",
        "Lower disease prevalence (reduce TP + FN while increasing TN + FP) to observe how PPV drops even when sensitivity and specificity stay constant."
      ),
      quiz = listOf(
        LablockQuizItem(
          question = "A test has TP = 90 and FN = 10. What is its Sensitivity?",
          options = listOf("80.0%", "85.0%", "90.0%", "95.0%"),
          correctIndex = 2
        ),
        LablockQuizItem(
          question = "Which pair of metrics changes when disease prevalence changes in the population?",
          options = listOf(
            "Sensitivity and Specificity",
            "PPV and NPV",
            "Only Specificity",
            "None of the metrics change"
          ),
          correctIndex = 1
        )
      ),
      qa = listOf(
        LablockQaItem(
          question = "When should a laboratory prioritize a high-sensitivity screening test?",
          answer = "High sensitivity minimizes false negatives (SnNOut: high Sensitivity, Negative rules Out), which is critical for blood donor screening and dangerous treatable infections like malaria.",
          labTitle = "Diagnostic Test Evaluation (2×2 Matrix)"
        )
      )
    ),
    LablockPractical(
      id = "lablock-action-potential",
      title = "Neuronal Action Potential & Threshold",
      category = "Neurophysiology",
      level = "Foundations",
      minutes = 10,
      simKind = LablockSimKind.ACTION_POTENTIAL,
      aim = "Demonstrate the all-or-none threshold principle of a neuronal membrane by applying graded depolarising stimuli above a -70 mV resting potential.",
      principle = "A resting neuron sits near -70 mV. Sub-threshold stimuli cause proportional graded changes that fade quickly. Once depolarisation reaches -55 mV (threshold), voltage-gated Na+ channels open explosively, driving the membrane toward +30 mV before K+ efflux restores the resting potential.",
      procedure = listOf(
        "Observe the resting membrane potential at -70 mV with +0 mV stimulus.",
        "Slowly drag the stimulus slider upward from +0 mV toward +15 mV.",
        "Note the abrupt transition at -55 mV (+15 mV stimulus) where the all-or-none action potential fires."
      ),
      quiz = listOf(
        LablockQuizItem(
          question = "At a resting potential of -70 mV and threshold of -55 mV, what minimum depolarising stimulus is needed to fire an action potential?",
          options = listOf("+5 mV", "+10 mV", "+15 mV", "+40 mV"),
          correctIndex = 2
        ),
        LablockQuizItem(
          question = "Which ion channel opening drives the rapid upstroke (depolarisation) of the action potential?",
          options = listOf(
            "Voltage-gated Na+ channels",
            "Voltage-gated K+ channels",
            "Cl- leak channels",
            "Ca2+-ATPase pumps"
          ),
          correctIndex = 0
        )
      ),
      qa = listOf(
        LablockQaItem(
          question = "What does the 'all-or-none' law mean for action potentials?",
          answer = "Any stimulus reaching or exceeding the -55 mV threshold triggers a full-amplitude action potential (~+30 mV peak); stronger stimuli increase firing frequency, not spike height.",
          labTitle = "Neuronal Action Potential & Threshold"
        )
      )
    )
  )

  fun getById(id: String): LablockPractical? = practicals.find { it.id == id }
}
