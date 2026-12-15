package com.example.engine

data class TutorResponse(
  val reply: String,
  val mechanismTitle: String? = null,
  val mechanismSteps: List<String> = emptyList(),
  val followUpPrompt: String? = null,
  val isOfflineFallback: Boolean = true
)

object OfflineTutor {

  fun getTutorAdvice(
    query: String,
    experimentTitle: String,
    activeReaction: String?,
    currentPh: Double,
    currentTemp: Double,
    isSocraticMode: Boolean
  ): TutorResponse {
    val q = query.lowercase()

    // 1. Inquiries about pH / equivalence
    if (q.contains("ph") || q.contains("equivalence") || q.contains("indicator")) {
      return if (isSocraticMode) {
        TutorResponse(
          reply = "Consider the chemical species present at stoichiometry: both H+ from strong acid and OH- from strong base neutralize completely to form H2O. What ions remain in solution, and can either of them hydrolyze with water?",
          mechanismTitle = "Acid-Base Equivalence Mechanism",
          mechanismSteps = listOf(
            "1. H+(aq) + OH-(aq) -> H2O(l) (Fast neutralization, ΔH = -57.1 kJ/mol)",
            "2. Residual ions (Na+, Cl-) are conjugate spectators with zero affinity for proton transfer",
            "3. [H+] = [OH-] = 1.0 x 10^-7 M, yielding exact neutral pH 7.00 at 25 °C",
            "4. Phenolphthalein loses protons at pH 8.2–10.0, forming a planar quinoid chromophore that absorbs green light and reflects vivid pink"
          ),
          followUpPrompt = "Would you like to examine how weak acids differ at equivalence due to conjugate base hydrolysis?"
        )
      } else {
        TutorResponse(
          reply = "At equivalence in a strong acid-strong base titration, pH is exactly 7.00. For weak acids (like acetic acid), the equivalence pH is basic (~8.7) because acetate hydrolyzes to form OH- ions.",
          mechanismTitle = "Buffer & Equivalence Dynamics",
          mechanismSteps = listOf(
            "Henderson-Hasselbalch equation: pH = pKa + log([A-]/[HA])",
            "Half-equivalence: [A-] = [HA] -> pH = pKa",
            "Equivalence: CH3COO- + H2O <=> CH3COOH + OH- -> pH > 7"
          ),
          followUpPrompt = "Ask me how to calculate pKa from the half-equivalence volume!"
        )
      }
    }

    // 2. Inquiries about redox / KMnO4
    if (q.contains("redox") || q.contains("permanganate") || q.contains("kmno4") || q.contains("electron")) {
      return TutorResponse(
        reply = "KMnO4 is acting as a strong electron acceptor (oxidizing agent). In acidic sulfuric acid solution, manganese drops from +7 oxidation state to +2, requiring 5 electrons per formula unit.",
        mechanismTitle = "Permanganate Redox Electron Transfer",
        mechanismSteps = listOf(
          "Oxidation Half: 5 Fe2+(aq) -> 5 Fe3+(aq) + 5 e- (Color: pale green -> faint yellow)",
          "Reduction Half: MnO4-(aq) + 8 H+(aq) + 5 e- -> Mn2+(aq) + 4 H2O(l) (Color: deep purple -> colorless)",
          "Net Balanced Equation: MnO4- + 5 Fe2+ + 8 H+ -> Mn2+ + 5 Fe3+ + 4 H2O",
          "Self-Indication: The first microdrop of excess MnO4- at equivalence provides an indelible pale pink tint"
        ),
        followUpPrompt = "Why can't hydrochloric acid be used to acidify KMnO4 redox titrations?"
      )
    }

    // 3. Inquiries about precipitation / solubility
    if (q.contains("precipitate") || q.contains("solubility") || q.contains("ksp")) {
      return TutorResponse(
        reply = "Precipitation occurs whenever the instantaneous ion product (Qsp) exceeds the thermodynamic solubility product constant (Ksp). The ions assemble into an insoluble crystal lattice that separates from the liquid phase.",
        mechanismTitle = "Ionic Nucleation & Crystal Growth",
        mechanismSteps = listOf(
          "1. Solvation shells dehydrate as oppositely charged ions collide",
          "2. Sub-nanometer crystal nuclei form once Qsp > Ksp",
          "3. Secondary crystal growth aggregates particles into macroscopic visible precipitate flocs",
          "4. Stokes gravitational settling causes dense solids (e.g. BaSO4, PbI2) to accumulate at vessel bottom"
        ),
        followUpPrompt = "Ask about how stirring or heating alters precipitate suspension and dissolution!"
      )
    }

    // 4. Default / General inquiry for current experiment
    return if (isSocraticMode) {
      TutorResponse(
        reply = "In $experimentTitle, current vessel status shows pH ${String.format("%.2f", currentPh)} and temperature ${String.format("%.1f", currentTemp)} °C. What specific chemical change did you observe, and how does it correlate with the theoretical reaction mechanism?",
        mechanismTitle = "Scientific Inquiry Guidance",
        mechanismSteps = listOf(
          "Formulate your hypothesis based on the balanced stoichiometry",
          "Observe physical phase indicators: color shifts, gas evolution, or turbidity",
          "Measure thermodynamic and electrochemical changes using your bench widgets"
        ),
        followUpPrompt = "Ask 'Explain this reaction' or 'Give me a hint for the next step'!"
      )
    } else {
      TutorResponse(
        reply = "For $experimentTitle: follow the procedure steps in the left Experiment Guide. Ensure proper PPE is selected, glassware is appropriately sized, and reagents are added according to stoichiometric ratios.",
        mechanismTitle = "Procedure Overview",
        mechanismSteps = listOf(
          "1. Inspect reactant concentrations in the Chemical Inventory",
          "2. Monitor temperature and pH in the measurement widgets",
          "3. Complete the Viva flashcards and assessment quiz to earn your department badge"
        ),
        followUpPrompt = "Ask any specific chemistry, biology, or engineering question!"
      )
    }
  }
}
