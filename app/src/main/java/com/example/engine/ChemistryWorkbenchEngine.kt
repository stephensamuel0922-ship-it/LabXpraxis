package com.example.engine

import androidx.compose.ui.graphics.Color
import com.example.engine.molecular.MolecularMassCalculator
import kotlin.math.abs
import kotlin.math.log10
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sqrt

// =============================================================================
// 1. MOLECULAR BONDING SIMULATION ENGINE
// =============================================================================

enum class BondCategory(val label: String, val shortTag: String) {
  NONPOLAR_COVALENT("Nonpolar Covalent", "Nonpolar"),
  POLAR_COVALENT("Polar Covalent", "Polar"),
  IONIC("Ionic Transfer", "Ionic")
}

data class AtomSpec(
  val symbol: String,
  val name: String,
  val atomicNumber: Int,
  val valenceElectrons: Int,
  val targetElectrons: Int,
  val maxBonds: Int,
  val electronegativity: Double,
  val isMetal: Boolean,
  val colorHex: Long,
  val radiusFactor: Float
)

data class WorkbenchAtom(
  val id: Int,
  val symbol: String,
  val xNorm: Float,
  val yNorm: Float
)

data class WorkbenchBond(
  val id: Int,
  val atomAId: Int,
  val atomBId: Int,
  val order: Int = 1 // 1 = single, 2 = double, 3 = triple
)

data class BondInspection(
  val bond: WorkbenchBond,
  val symbolA: String,
  val symbolB: String,
  val deltaEn: Double,
  val category: BondCategory,
  val moreElectronegativeAtomId: Int?
)

data class AtomStatus(
  val atom: WorkbenchAtom,
  val spec: AtomSpec,
  val bondOrderSum: Int,
  val lonePairs: Int,
  val formalOctetSatisfied: Boolean,
  val ionicCharge: Int // +1, -1, 0
)

data class RecognizedMolecule(
  val formula: String,
  val name: String,
  val geometry: String,
  val bondAngle: String,
  val polarity: String,
  val description: String
)

data class MoleculePreset(
  val id: String,
  val title: String,
  val formula: String,
  val atoms: List<WorkbenchAtom>,
  val bonds: List<WorkbenchBond>
)

data class BondingAnalysis(
  val formula: String,
  val formattedFormula: String,
  val molarMassGPerMol: Double,
  val atomStatuses: Map<Int, AtomStatus>,
  val bondInspections: List<BondInspection>,
  val isConnected: Boolean,
  val allAtomsSatisfied: Boolean,
  val recognizedMolecule: RecognizedMolecule?,
  val overallBondSummary: String
)

object MolecularBondingEngine {

  val palette: List<AtomSpec> = listOf(
    AtomSpec("H", "Hydrogen", 1, 1, 2, 1, 2.20, false, 0xFFE2E8F0, 0.72f),
    AtomSpec("C", "Carbon", 6, 4, 8, 4, 2.55, false, 0xFF475569, 1.00f),
    AtomSpec("N", "Nitrogen", 7, 5, 8, 3, 3.04, false, 0xFF3B82F6, 0.96f),
    AtomSpec("O", "Oxygen", 8, 6, 8, 2, 3.44, false, 0xFFEF4444, 0.94f),
    AtomSpec("F", "Fluorine", 9, 7, 8, 1, 3.98, false, 0xFF22C55E, 0.88f),
    AtomSpec("Cl", "Chlorine", 17, 7, 8, 1, 3.16, false, 0xFF10B981, 1.06f),
    AtomSpec("S", "Sulfur", 16, 6, 8, 2, 2.58, false, 0xFFEAB308, 1.08f),
    AtomSpec("Na", "Sodium", 11, 1, 8, 1, 0.93, true, 0xFFA855F7, 1.12f)
  )

  private val specBySymbol = palette.associateBy { it.symbol }

  fun specFor(symbol: String): AtomSpec = specBySymbol[symbol] ?: palette.first()

  val presets: List<MoleculePreset> = listOf(
    MoleculePreset(
      id = "water",
      title = "Water",
      formula = "H₂O",
      atoms = listOf(
        WorkbenchAtom(1, "O", 0.50f, 0.44f),
        WorkbenchAtom(2, "H", 0.30f, 0.64f),
        WorkbenchAtom(3, "H", 0.70f, 0.64f)
      ),
      bonds = listOf(
        WorkbenchBond(1, 1, 2, 1),
        WorkbenchBond(2, 1, 3, 1)
      )
    ),
    MoleculePreset(
      id = "co2",
      title = "Carbon Dioxide",
      formula = "CO₂",
      atoms = listOf(
        WorkbenchAtom(1, "O", 0.22f, 0.50f),
        WorkbenchAtom(2, "C", 0.50f, 0.50f),
        WorkbenchAtom(3, "O", 0.78f, 0.50f)
      ),
      bonds = listOf(
        WorkbenchBond(1, 1, 2, 2),
        WorkbenchBond(2, 2, 3, 2)
      )
    ),
    MoleculePreset(
      id = "methane",
      title = "Methane",
      formula = "CH₄",
      atoms = listOf(
        WorkbenchAtom(1, "C", 0.50f, 0.50f),
        WorkbenchAtom(2, "H", 0.50f, 0.22f),
        WorkbenchAtom(3, "H", 0.50f, 0.78f),
        WorkbenchAtom(4, "H", 0.24f, 0.50f),
        WorkbenchAtom(5, "H", 0.76f, 0.50f)
      ),
      bonds = listOf(
        WorkbenchBond(1, 1, 2, 1),
        WorkbenchBond(2, 1, 3, 1),
        WorkbenchBond(3, 1, 4, 1),
        WorkbenchBond(4, 1, 5, 1)
      )
    ),
    MoleculePreset(
      id = "nacl",
      title = "Sodium Chloride",
      formula = "NaCl",
      atoms = listOf(
        WorkbenchAtom(1, "Na", 0.34f, 0.50f),
        WorkbenchAtom(2, "Cl", 0.66f, 0.50f)
      ),
      bonds = listOf(
        WorkbenchBond(1, 1, 2, 1)
      )
    ),
    MoleculePreset(
      id = "ammonia",
      title = "Ammonia",
      formula = "NH₃",
      atoms = listOf(
        WorkbenchAtom(1, "N", 0.50f, 0.36f),
        WorkbenchAtom(2, "H", 0.26f, 0.64f),
        WorkbenchAtom(3, "H", 0.50f, 0.72f),
        WorkbenchAtom(4, "H", 0.74f, 0.64f)
      ),
      bonds = listOf(
        WorkbenchBond(1, 1, 2, 1),
        WorkbenchBond(2, 1, 3, 1),
        WorkbenchBond(3, 1, 4, 1)
      )
    ),
    MoleculePreset(
      id = "nitrogen",
      title = "Nitrogen Gas",
      formula = "N₂",
      atoms = listOf(
        WorkbenchAtom(1, "N", 0.34f, 0.50f),
        WorkbenchAtom(2, "N", 0.66f, 0.50f)
      ),
      bonds = listOf(
        WorkbenchBond(1, 1, 2, 3)
      )
    ),
    MoleculePreset(
      id = "ethene",
      title = "Ethene",
      formula = "C₂H₄",
      atoms = listOf(
        WorkbenchAtom(1, "C", 0.38f, 0.50f),
        WorkbenchAtom(2, "C", 0.62f, 0.50f),
        WorkbenchAtom(3, "H", 0.22f, 0.28f),
        WorkbenchAtom(4, "H", 0.22f, 0.72f),
        WorkbenchAtom(5, "H", 0.78f, 0.28f),
        WorkbenchAtom(6, "H", 0.78f, 0.72f)
      ),
      bonds = listOf(
        WorkbenchBond(1, 1, 2, 2),
        WorkbenchBond(2, 1, 3, 1),
        WorkbenchBond(3, 1, 4, 1),
        WorkbenchBond(4, 2, 5, 1),
        WorkbenchBond(5, 2, 6, 1)
      )
    ),
    MoleculePreset(
      id = "hcl",
      title = "Hydrogen Chloride",
      formula = "HCl",
      atoms = listOf(
        WorkbenchAtom(1, "H", 0.34f, 0.50f),
        WorkbenchAtom(2, "Cl", 0.66f, 0.50f)
      ),
      bonds = listOf(
        WorkbenchBond(1, 1, 2, 1)
      )
    )
  )

  private val knownMolecules: Map<String, RecognizedMolecule> = mapOf(
    "H2O" to RecognizedMolecule(
      formula = "H2O",
      name = "Water",
      geometry = "Bent (Angular)",
      bondAngle = "104.5°",
      polarity = "Polar Molecule",
      description = "Two lone pairs on Oxygen compress the H–O–H angle below tetrahedral, giving water a strong net dipole and hydrogen-bonding ability."
    ),
    "CO2" to RecognizedMolecule(
      formula = "CO2",
      name = "Carbon Dioxide",
      geometry = "Linear",
      bondAngle = "180°",
      polarity = "Nonpolar Molecule (Symmetric Dipoles)",
      description = "Although each C=O double bond is polar (ΔEN = 0.89), the linear 180° symmetry cancels the opposing dipole vectors."
    ),
    "CH4" to RecognizedMolecule(
      formula = "CH4",
      name = "Methane",
      geometry = "Tetrahedral",
      bondAngle = "109.5°",
      polarity = "Nonpolar Molecule",
      description = "Four equivalent C–H single bonds arranged symmetrically around sp³-hybridized Carbon."
    ),
    "NH3" to RecognizedMolecule(
      formula = "NH3",
      name = "Ammonia",
      geometry = "Trigonal Pyramidal",
      bondAngle = "107°",
      polarity = "Polar Molecule",
      description = "One lone pair on Nitrogen repels the three N–H bonding pairs, creating a polar pyramidal structure and Brønsted base."
    ),
    "ClNa" to RecognizedMolecule(
      formula = "NaCl",
      name = "Sodium Chloride",
      geometry = "Ionic Ion Pair / Cubic Lattice",
      bondAngle = "90° (crystal)",
      polarity = "Ionic Compound",
      description = "Large electronegativity difference (ΔEN = 2.23) causes complete transfer of 3s¹ electron from Na to Cl, forming Na⁺ and Cl⁻ ions."
    ),
    "NaCl" to RecognizedMolecule(
      formula = "NaCl",
      name = "Sodium Chloride",
      geometry = "Ionic Ion Pair / Cubic Lattice",
      bondAngle = "90° (crystal)",
      polarity = "Ionic Compound",
      description = "Large electronegativity difference (ΔEN = 2.23) causes complete transfer of 3s¹ electron from Na to Cl, forming Na⁺ and Cl⁻ ions."
    ),
    "FNa" to RecognizedMolecule(
      formula = "NaF",
      name = "Sodium Fluoride",
      geometry = "Ionic Ion Pair",
      bondAngle = "90° (crystal)",
      polarity = "Ionic Compound",
      description = "Extreme ΔEN = 3.05 transfers Sodium's valence electron to Fluorine, yielding stable Na⁺ and F⁻ noble-gas configurations."
    ),
    "N2" to RecognizedMolecule(
      formula = "N2",
      name = "Dinitrogen",
      geometry = "Linear",
      bondAngle = "180°",
      polarity = "Nonpolar Molecule",
      description = "A remarkably strong N≡N triple bond (1 σ + 2 π bonds, 945 kJ/mol) gives atmospheric nitrogen high chemical inertness."
    ),
    "O2" to RecognizedMolecule(
      formula = "O2",
      name = "Dioxygen",
      geometry = "Linear",
      bondAngle = "180°",
      polarity = "Nonpolar Molecule",
      description = "Two oxygen atoms share two pairs of electrons in a double bond, each retaining two lone pairs."
    ),
    "H2" to RecognizedMolecule(
      formula = "H2",
      name = "Dihydrogen",
      geometry = "Linear",
      bondAngle = "180°",
      polarity = "Nonpolar Molecule",
      description = "Pure nonpolar covalent sigma bond where both Hydrogen atoms complete their 1s² duet."
    ),
    "Cl2" to RecognizedMolecule(
      formula = "Cl2",
      name = "Chlorine Gas",
      geometry = "Linear",
      bondAngle = "180°",
      polarity = "Nonpolar Molecule",
      description = "Equal sharing (ΔEN = 0.00) of one electron pair gives each Chlorine atom a complete octet."
    ),
    "F2" to RecognizedMolecule(
      formula = "F2",
      name = "Fluorine Gas",
      geometry = "Linear",
      bondAngle = "180°",
      polarity = "Nonpolar Molecule",
      description = "Diatomic halogen united by a single nonpolar covalent bond."
    ),
    "ClH" to RecognizedMolecule(
      formula = "HCl",
      name = "Hydrogen Chloride",
      geometry = "Linear",
      bondAngle = "180°",
      polarity = "Polar Molecule",
      description = "Chlorine pulls shared electrons strongly (ΔEN = 0.96), producing a polar covalent bond that ionizes completely in water as a strong acid."
    ),
    "FH" to RecognizedMolecule(
      formula = "HF",
      name = "Hydrogen Fluoride",
      geometry = "Linear",
      bondAngle = "180°",
      polarity = "Strongly Polar Molecule",
      description = "Very high ΔEN (1.78) creates intense polarity and exceptionally strong intermolecular hydrogen bonding."
    ),
    "H2S" to RecognizedMolecule(
      formula = "H2S",
      name = "Hydrogen Sulfide",
      geometry = "Bent (Angular)",
      bondAngle = "92.1°",
      polarity = "Slightly Polar Molecule",
      description = "Analogous to water with two lone pairs on Sulfur, though much weaker dipole due to lower electronegativity of Sulfur."
    ),
    "C2H4" to RecognizedMolecule(
      formula = "C2H4",
      name = "Ethene (Ethylene)",
      geometry = "Trigonal Planar (at each C)",
      bondAngle = "120°",
      polarity = "Nonpolar Molecule",
      description = "Contains a rigid C=C double bond (sp² hybridization) that restricts rotation and enables alkene addition reactions."
    ),
    "C2H2" to RecognizedMolecule(
      formula = "C2H2",
      name = "Ethyne (Acetylene)",
      geometry = "Linear",
      bondAngle = "180°",
      polarity = "Nonpolar Molecule",
      description = "Linear sp-hybridized alkyne featuring a high-energy C≡C triple bond."
    ),
    "CHN" to RecognizedMolecule(
      formula = "HCN",
      name = "Hydrogen Cyanide",
      geometry = "Linear",
      bondAngle = "180°",
      polarity = "Polar Molecule",
      description = "Linear molecule containing a C≡N triple bond and a single C–H bond."
    ),
    "CH2O" to RecognizedMolecule(
      formula = "CH2O",
      name = "Formaldehyde",
      geometry = "Trigonal Planar",
      bondAngle = "120°",
      polarity = "Polar Molecule",
      description = "Simplest aldehyde with a polar carbonyl C=O double bond."
    ),
    "H2O2" to RecognizedMolecule(
      formula = "H2O2",
      name = "Hydrogen Peroxide",
      geometry = "Skewed Bent",
      bondAngle = "94.8°",
      polarity = "Polar Molecule",
      description = "Contains a reactive O–O single peroxide linkage with lone-pair repulsion."
    )
  )

  fun classifyBond(symbolA: String, symbolB: String): Pair<BondCategory, Double> {
    val specA = specFor(symbolA)
    val specB = specFor(symbolB)
    val deltaEn = abs(specA.electronegativity - specB.electronegativity)
    val category = when {
      (specA.isMetal != specB.isMetal) && deltaEn >= 1.5 -> BondCategory.IONIC
      deltaEn >= 1.7 && (specA.isMetal || specB.isMetal) -> BondCategory.IONIC
      deltaEn >= 0.4 -> BondCategory.POLAR_COVALENT
      else -> BondCategory.NONPOLAR_COVALENT
    }
    return category to ((deltaEn * 100.0).roundToInt() / 100.0)
  }

  fun bondOrderSum(atomId: Int, bonds: List<WorkbenchBond>): Int {
    return bonds.sumOf { if (it.atomAId == atomId || it.atomBId == atomId) it.order else 0 }
  }

  fun canIncreaseBond(atomA: WorkbenchAtom, atomB: WorkbenchAtom, bonds: List<WorkbenchBond>): Boolean {
    val existing = bonds.find {
      (it.atomAId == atomA.id && it.atomBId == atomB.id) ||
        (it.atomAId == atomB.id && it.atomBId == atomA.id)
    }
    val specA = specFor(atomA.symbol)
    val specB = specFor(atomB.symbol)
    val usedA = bondOrderSum(atomA.id, bonds)
    val usedB = bondOrderSum(atomB.id, bonds)

    // Ionic pairs only support order 1
    val (cat, _) = classifyBond(atomA.symbol, atomB.symbol)
    if (cat == BondCategory.IONIC && existing != null) return false

    val nextOrder = (existing?.order ?: 0) + 1
    if (nextOrder > 3) return false
    return usedA + 1 <= specA.maxBonds && usedB + 1 <= specB.maxBonds
  }

  fun analyze(atoms: List<WorkbenchAtom>, bonds: List<WorkbenchBond>): BondingAnalysis {
    if (atoms.isEmpty()) {
      return BondingAnalysis(
        formula = "—",
        formattedFormula = "—",
        molarMassGPerMol = 0.0,
        atomStatuses = emptyMap(),
        bondInspections = emptyList(),
        isConnected = false,
        allAtomsSatisfied = false,
        recognizedMolecule = null,
        overallBondSummary = "Add atoms from the element tray below to build a molecule."
      )
    }

    val atomById = atoms.associateBy { it.id }
    val validBonds = bonds.filter { atomById.containsKey(it.atomAId) && atomById.containsKey(it.atomBId) }

    // Inspect bonds
    val inspections = validBonds.map { bond ->
      val a = atomById.getValue(bond.atomAId)
      val b = atomById.getValue(bond.atomBId)
      val specA = specFor(a.symbol)
      val specB = specFor(b.symbol)
      val (category, deltaEn) = classifyBond(a.symbol, b.symbol)
      val moreEnId = when {
        abs(specA.electronegativity - specB.electronegativity) < 0.05 -> null
        specA.electronegativity > specB.electronegativity -> a.id
        else -> b.id
      }
      BondInspection(
        bond = bond,
        symbolA = a.symbol,
        symbolB = b.symbol,
        deltaEn = deltaEn,
        category = category,
        moreElectronegativeAtomId = moreEnId
      )
    }

    // Atom statuses (octet/duet & lone pairs & ionic charges)
    val statuses = atoms.associate { atom ->
      val spec = specFor(atom.symbol)
      val attached = inspections.filter { it.bond.atomAId == atom.id || it.bond.atomBId == atom.id }
      val usedOrder = attached.sumOf { it.bond.order }
      val hasIonic = attached.any { it.category == BondCategory.IONIC }
      val ionicCharge = when {
        !hasIonic -> 0
        spec.isMetal -> +usedOrder
        else -> -usedOrder
      }
      val satisfied = if (spec.isMetal) {
        usedOrder == spec.valenceElectrons
      } else {
        (spec.valenceElectrons + usedOrder) == spec.targetElectrons
      }
      val remainingNonBonding = if (spec.isMetal && hasIonic) {
        0
      } else if (!spec.isMetal && hasIonic) {
        (spec.valenceElectrons + usedOrder).coerceAtLeast(0)
      } else {
        (spec.valenceElectrons - usedOrder).coerceAtLeast(0)
      }
      val lonePairs = remainingNonBonding / 2

      atom.id to AtomStatus(
        atom = atom,
        spec = spec,
        bondOrderSum = usedOrder,
        lonePairs = lonePairs,
        formalOctetSatisfied = satisfied,
        ionicCharge = ionicCharge
      )
    }

    // Graph connectivity check (BFS)
    val isConnected = if (atoms.size <= 1) {
      true
    } else {
      val visited = mutableSetOf<Int>()
      val queue = ArrayDeque<Int>()
      queue.add(atoms.first().id)
      visited.add(atoms.first().id)
      while (queue.isNotEmpty()) {
        val current = queue.removeFirst()
        for (b in validBonds) {
          val neighbor = when (current) {
            b.atomAId -> b.atomBId
            b.atomBId -> b.atomAId
            else -> null
          }
          if (neighbor != null && visited.add(neighbor)) {
            queue.add(neighbor)
          }
        }
      }
      visited.size == atoms.size
    }

    // Hill formula generation
    val counts = atoms.groupingBy { it.symbol }.eachCount()
    val orderedSymbols = buildList {
      if (counts.containsKey("C")) {
        add("C")
        if (counts.containsKey("H")) add("H")
        addAll(counts.keys.filter { it != "C" && it != "H" }.sorted())
      } else {
        // Put metals first for familiar ionic display like NaCl, NaF
        val metals = counts.keys.filter { specFor(it).isMetal }.sorted()
        val nonMetals = counts.keys.filter { !specFor(it).isMetal }.sorted()
        addAll(metals)
        addAll(nonMetals)
      }
    }
    val rawFormula = orderedSymbols.joinToString("") { sym ->
      val c = counts.getValue(sym)
      if (c == 1) sym else "$sym$c"
    }
    val hillKey = buildString {
      if (counts.containsKey("C")) {
        append("C").append(if (counts.getValue("C") > 1) counts.getValue("C") else "")
        if (counts.containsKey("H")) {
          append("H").append(if (counts.getValue("H") > 1) counts.getValue("H") else "")
        }
        counts.keys.filter { it != "C" && it != "H" }.sorted().forEach { s ->
          append(s).append(if (counts.getValue(s) > 1) counts.getValue(s) else "")
        }
      } else {
        counts.keys.sorted().forEach { s ->
          append(s).append(if (counts.getValue(s) > 1) counts.getValue(s) else "")
        }
      }
    }

    val allSatisfied = statuses.values.all { it.formalOctetSatisfied }
    val recognized = if (isConnected && allSatisfied && validBonds.isNotEmpty()) {
      knownMolecules[rawFormula] ?: knownMolecules[hillKey]
    } else {
      null
    }

    val molarMass = MolecularMassCalculator.calculateOrNull(rawFormula)?.molecularMassGPerMol ?: 0.0
    val formattedFormula = MolecularMassCalculator.toSubscriptFormula(recognized?.formula ?: rawFormula)

    val summary = when {
      validBonds.isEmpty() -> "Tap an atom, then tap another atom to form a chemical bond."
      !isConnected -> "Multiple separate fragments — connect remaining atoms to form a single molecule."
      !allSatisfied -> {
        val unsatisfied = statuses.values.filter { !it.formalOctetSatisfied }
          .joinToString(", ") { "${it.atom.symbol} (needs ${it.spec.maxBonds - it.bondOrderSum} more)" }
        "Valence incomplete: $unsatisfied."
      }
      recognized != null -> "${recognized.name} • ${recognized.geometry} (${recognized.bondAngle}) — ${recognized.polarity}."
      inspections.any { it.category == BondCategory.IONIC } -> "Stable ionic complex formed via electron transfer."
      inspections.any { it.category == BondCategory.POLAR_COVALENT } -> "Stable polar covalent molecule — all valence shells satisfied."
      else -> "Stable nonpolar covalent molecule — all valence shells satisfied."
    }

    return BondingAnalysis(
      formula = recognized?.formula ?: rawFormula,
      formattedFormula = formattedFormula,
      molarMassGPerMol = molarMass,
      atomStatuses = statuses,
      bondInspections = inspections,
      isConnected = isConnected,
      allAtomsSatisfied = allSatisfied,
      recognizedMolecule = recognized,
      overallBondSummary = summary
    )
  }
}

// =============================================================================
// 2. PRECISION ACID-BASE TITRATION SIMULATION ENGINE
// =============================================================================

enum class TitrationSystemId(
  val title: String,
  val analyteLabel: String,
  val titrantLabel: String,
  val equation: String,
  val recommendedIndicator: TitrationIndicatorId,
  val analyteIsAcid: Boolean,
  val analyteStrong: Boolean,
  val analyteValency: Int = 1,
  val kaOrKb: Double = 1.0,
  val description: String
) {
  HCL_NAOH(
    title = "Strong Acid + Strong Base",
    analyteLabel = "HCl (Analyte)",
    titrantLabel = "NaOH (Burette)",
    equation = "HCl(aq) + NaOH(aq) → NaCl(aq) + H₂O(l)",
    recommendedIndicator = TitrationIndicatorId.PHENOLPHTHALEIN,
    analyteIsAcid = true,
    analyteStrong = true,
    analyteValency = 1,
    description = "Sharp vertical equivalence jump from pH 3 to pH 11 centered at pH 7.00."
  ),
  CH3COOH_NAOH(
    title = "Weak Acid + Strong Base",
    analyteLabel = "CH₃COOH (Analyte)",
    titrantLabel = "NaOH (Burette)",
    equation = "CH₃COOH + NaOH → CH₃COONa + H₂O",
    recommendedIndicator = TitrationIndicatorId.PHENOLPHTHALEIN,
    analyteIsAcid = true,
    analyteStrong = false,
    analyteValency = 1,
    kaOrKb = 1.8e-5,
    description = "Exhibits a Henderson–Hasselbalch buffer zone at pH = pKa (4.74) and a basic equivalence point (~pH 8.7)."
  ),
  NH3_HCL(
    title = "Weak Base + Strong Acid",
    analyteLabel = "NH₃ (Analyte)",
    titrantLabel = "HCl (Burette)",
    equation = "NH₃(aq) + HCl(aq) → NH₄Cl(aq)",
    recommendedIndicator = TitrationIndicatorId.METHYL_ORANGE,
    analyteIsAcid = false,
    analyteStrong = false,
    analyteValency = 1,
    kaOrKb = 1.8e-5,
    description = "Buffer zone around pH = 9.26 with an acidic equivalence point (~pH 5.3) due to NH₄⁺ hydrolysis."
  ),
  H2SO4_NAOH(
    title = "Diprotic Acid + Strong Base",
    analyteLabel = "H₂SO₄ (Analyte)",
    titrantLabel = "NaOH (Burette)",
    equation = "H₂SO₄(aq) + 2 NaOH(aq) → Na₂SO₄(aq) + 2 H₂O(l)",
    recommendedIndicator = TitrationIndicatorId.BROMOTHYMOL_BLUE,
    analyteIsAcid = true,
    analyteStrong = true,
    analyteValency = 2,
    description = "Requires twice the molar volume of NaOH to neutralize both acidic protons at pH 7.00."
  )
}

enum class TitrationIndicatorId(
  val title: String,
  val lowPh: Double,
  val highPh: Double,
  val transitionNote: String
) {
  PHENOLPHTHALEIN("Phenolphthalein", 8.2, 10.0, "Colorless (<8.2) → Faint Pink → Magenta (>10.0)"),
  METHYL_ORANGE("Methyl Orange", 3.1, 4.4, "Crimson (<3.1) → Orange (3.7) → Yellow (>4.4)"),
  BROMOTHYMOL_BLUE("Bromothymol Blue", 6.0, 7.6, "Yellow (<6.0) → Emerald Green (7.0) → Blue (>7.6)"),
  UNIVERSAL("Universal Indicator", 1.0, 14.0, "Full pH 1–14 Rainbow Spectrum")
}

data class TitrationPoint(
  val volumeAddedMl: Double,
  val ph: Double
)

data class TitrationEndpointTrial(
  val trialNumber: Int,
  val systemTitle: String,
  val recordedVolumeMl: Double,
  val theoreticalEqVolumeMl: Double,
  val errorMl: Double,
  val recordedPh: Double,
  val grade: String
)

data class TitrationSnapshot(
  val volumeAddedMl: Double,
  val ph: Double,
  val equivalenceVolumeMl: Double,
  val equivalencePh: Double,
  val phaseLabel: String,
  val solutionColor: Color,
  val indicatorSuitable: Boolean,
  val indicatorAdvice: String,
  val calculatedAnalyteMolarity: Double
)

object TitrationSimulationEngine {

  private const val KW = 1.0e-14

  fun equivalenceVolumeMl(
    system: TitrationSystemId,
    analyteVolumeMl: Double,
    analyteMolarity: Double,
    titrantMolarity: Double
  ): Double {
    if (titrantMolarity <= 0.0001) return 25.0
    return (analyteVolumeMl * analyteMolarity * system.analyteValency) / titrantMolarity
  }

  /**
   * Computes analytically accurate pH at any added titrant volume (mL).
   */
  fun computePh(
    system: TitrationSystemId,
    analyteVolumeMl: Double,
    analyteMolarity: Double,
    titrantMolarity: Double,
    volumeAddedMl: Double
  ): Double {
    val vA = analyteVolumeMl.coerceAtLeast(1.0) / 1000.0
    val vT = volumeAddedMl.coerceAtLeast(0.0) / 1000.0
    val totalV = (vA + vT).coerceAtLeast(1e-6)

    val molesAnalyte = vA * analyteMolarity * system.analyteValency
    val molesTitrant = vT * titrantMolarity

    val ph = when {
      // Strong Acid + Strong Base (HCl / H2SO4 + NaOH)
      system.analyteIsAcid && system.analyteStrong -> {
        val diff = molesAnalyte - molesTitrant
        when {
          abs(diff) < 1e-10 -> 7.00
          diff > 0.0 -> {
            val cH = diff / totalV
            val hPlus = 0.5 * (cH + sqrt(cH * cH + 4.0 * KW))
            -log10(hPlus)
          }
          else -> {
            val cOH = -diff / totalV
            val ohMinus = 0.5 * (cOH + sqrt(cOH * cOH + 4.0 * KW))
            14.0 + log10(ohMinus)
          }
        }
      }

      // Weak Acid + Strong Base (CH3COOH + NaOH)
      system.analyteIsAcid && !system.analyteStrong -> {
        val ka = system.kaOrKb
        when {
          vT <= 1e-9 -> {
            val cA = molesAnalyte / totalV
            val hPlus = 0.5 * (-ka + sqrt(ka * ka + 4.0 * ka * cA))
            -log10(hPlus.coerceAtLeast(1e-14))
          }
          molesTitrant < molesAnalyte * 0.9995 -> {
            val cAcid = (molesAnalyte - molesTitrant) / totalV
            val cSalt = molesTitrant / totalV
            // Exact quadratic for weak acid + conjugate base buffer: [H+]^2 + (Ka + cSalt)[H+] - Ka*cAcid = 0
            val b = ka + cSalt
            val hPlus = 0.5 * (-b + sqrt(b * b + 4.0 * ka * cAcid))
            -log10(hPlus.coerceAtLeast(1e-14))
          }
          abs(molesTitrant - molesAnalyte) <= molesAnalyte * 0.0005 -> {
            // Equivalence point: hydrolysis of conjugate base A- (Kb = Kw / Ka)
            val cSalt = molesAnalyte / totalV
            val kb = KW / ka
            val ohMinus = 0.5 * (-kb + sqrt(kb * kb + 4.0 * kb * cSalt))
            14.0 + log10(ohMinus.coerceAtLeast(1e-14))
          }
          else -> {
            // Excess strong base
            val cOH = (molesTitrant - molesAnalyte) / totalV
            val ohMinus = 0.5 * (cOH + sqrt(cOH * cOH + 4.0 * KW))
            14.0 + log10(ohMinus.coerceAtLeast(1e-14))
          }
        }
      }

      // Weak Base + Strong Acid (NH3 + HCl)
      else -> {
        val kb = system.kaOrKb
        when {
          vT <= 1e-9 -> {
            val cB = molesAnalyte / totalV
            val ohMinus = 0.5 * (-kb + sqrt(kb * kb + 4.0 * kb * cB))
            14.0 + log10(ohMinus.coerceAtLeast(1e-14))
          }
          molesTitrant < molesAnalyte * 0.9995 -> {
            val cBase = (molesAnalyte - molesTitrant) / totalV
            val cSalt = molesTitrant / totalV
            val b = kb + cSalt
            val ohMinus = 0.5 * (-b + sqrt(b * b + 4.0 * kb * cBase))
            14.0 + log10(ohMinus.coerceAtLeast(1e-14))
          }
          abs(molesTitrant - molesAnalyte) <= molesAnalyte * 0.0005 -> {
            // Equivalence point: hydrolysis of conjugate acid BH+ (Ka = Kw / Kb)
            val cSalt = molesAnalyte / totalV
            val ka = KW / kb
            val hPlus = 0.5 * (-ka + sqrt(ka * ka + 4.0 * ka * cSalt))
            -log10(hPlus.coerceAtLeast(1e-14))
          }
          else -> {
            // Excess strong acid
            val cH = (molesTitrant - molesAnalyte) / totalV
            val hPlus = 0.5 * (cH + sqrt(cH * cH + 4.0 * KW))
            -log10(hPlus.coerceAtLeast(1e-14))
          }
        }
      }
    }

    return ph.coerceIn(0.2, 13.8)
  }

  /**
   * Smooth indicator color transition for the Erlenmeyer flask liquid.
   */
  fun indicatorLiquidColor(indicator: TitrationIndicatorId, ph: Double): Color {
    return when (indicator) {
      TitrationIndicatorId.PHENOLPHTHALEIN -> {
        val clearWater = Color(0xCCDBEAFE)
        val faintPink = Color(0xDDF9A8D4)
        val deepMagenta = Color(0xEEEC4899)
        when {
          ph <= 8.0 -> clearWater
          ph <= 8.8 -> lerpColor(clearWater, faintPink, ((ph - 8.0) / 0.8).toFloat())
          ph <= 10.0 -> lerpColor(faintPink, deepMagenta, ((ph - 8.8) / 1.2).toFloat())
          else -> deepMagenta
        }
      }
      TitrationIndicatorId.METHYL_ORANGE -> {
        val red = Color(0xEEEF4444)
        val orange = Color(0xEEF97316)
        val yellow = Color(0xEEFACC15)
        when {
          ph <= 3.1 -> red
          ph <= 3.8 -> lerpColor(red, orange, ((ph - 3.1) / 0.7).toFloat())
          ph <= 4.4 -> lerpColor(orange, yellow, ((ph - 3.8) / 0.6).toFloat())
          else -> yellow
        }
      }
      TitrationIndicatorId.BROMOTHYMOL_BLUE -> {
        val yellow = Color(0xEEFACC15)
        val green = Color(0xEE10B981)
        val blue = Color(0xEE2563EB)
        when {
          ph <= 6.0 -> yellow
          ph <= 7.0 -> lerpColor(yellow, green, ((ph - 6.0) / 1.0).toFloat())
          ph <= 7.6 -> lerpColor(green, blue, ((ph - 7.0) / 0.6).toFloat())
          else -> blue
        }
      }
      TitrationIndicatorId.UNIVERSAL -> {
        val stops = listOf(
          1.0 to Color(0xEEEF4444),
          3.0 to Color(0xEEF97316),
          5.5 to Color(0xEEFACC15),
          7.0 to Color(0xEE22C55E),
          8.5 to Color(0xEE06B6D4),
          10.5 to Color(0xEE3B82F6),
          13.0 to Color(0xEE8B5CF6)
        )
        if (ph <= stops.first().first) return stops.first().second
        if (ph >= stops.last().first) return stops.last().second
        for (i in 0 until stops.size - 1) {
          val (p0, c0) = stops[i]
          val (p1, c1) = stops[i + 1]
          if (ph in p0..p1) {
            return lerpColor(c0, c1, ((ph - p0) / (p1 - p0)).toFloat())
          }
        }
        Color(0xEE22C55E)
      }
    }
  }

  fun evaluateSnapshot(
    system: TitrationSystemId,
    indicator: TitrationIndicatorId,
    analyteVolumeMl: Double,
    analyteMolarity: Double,
    titrantMolarity: Double,
    volumeAddedMl: Double
  ): TitrationSnapshot {
    val eqVol = equivalenceVolumeMl(system, analyteVolumeMl, analyteMolarity, titrantMolarity)
    val ph = computePh(system, analyteVolumeMl, analyteMolarity, titrantMolarity, volumeAddedMl)
    val eqPh = computePh(system, analyteVolumeMl, analyteMolarity, titrantMolarity, eqVol)
    val ratio = if (eqVol > 0.0) volumeAddedMl / eqVol else 0.0

    val phaseLabel = when {
      volumeAddedMl <= 0.01 -> "Initial Analyte Solution"
      !system.analyteStrong && abs(ratio - 0.5) <= 0.08 ->
        if (system.analyteIsAcid) "Half-Equivalence Buffer (pH ≈ pKa)" else "Half-Equivalence Buffer (pOH ≈ pKb)"
      abs(volumeAddedMl - eqVol) <= 0.25 -> "Equivalence Point Reached!"
      volumeAddedMl < eqVol - 2.0 -> if (system.analyteStrong) "Pre-Equivalence Region" else "Buffer Region"
      volumeAddedMl < eqVol -> "Approaching Endpoint — Add Dropwise!"
      else -> "Post-Equivalence (Excess Titrant)"
    }

    val suitable = when (indicator) {
      TitrationIndicatorId.UNIVERSAL -> true
      else -> eqPh in (indicator.lowPh - 1.4)..(indicator.highPh + 1.4) ||
        (system.analyteStrong && indicator.lowPh >= 3.0 && indicator.highPh <= 10.5)
    }

    val advice = if (suitable) {
      "${indicator.title} transitions neatly across the steep equivalence jump (pH ${String.format("%.2f", eqPh)})."
    } else {
      "${indicator.title} (${indicator.lowPh}–${indicator.highPh}) shifts too far from equivalence pH ${String.format("%.2f", eqPh)}. Try ${system.recommendedIndicator.title}."
    }

    val observedMolarity = if (analyteVolumeMl > 0.0) {
      (titrantMolarity * volumeAddedMl) / (analyteVolumeMl * system.analyteValency)
    } else {
      0.0
    }

    return TitrationSnapshot(
      volumeAddedMl = volumeAddedMl,
      ph = ph,
      equivalenceVolumeMl = eqVol,
      equivalencePh = eqPh,
      phaseLabel = phaseLabel,
      solutionColor = indicatorLiquidColor(indicator, ph),
      indicatorSuitable = suitable,
      indicatorAdvice = advice,
      calculatedAnalyteMolarity = observedMolarity
    )
  }

  fun generateTheoreticalCurve(
    system: TitrationSystemId,
    analyteVolumeMl: Double,
    analyteMolarity: Double,
    titrantMolarity: Double,
    maxVolumeMl: Double = 50.0
  ): List<TitrationPoint> {
    val eqVol = equivalenceVolumeMl(system, analyteVolumeMl, analyteMolarity, titrantMolarity)
    val volumes = sortedSetOf<Double>()
    var v = 0.0
    while (v <= maxVolumeMl + 0.001) {
      volumes.add((v * 100.0).roundToInt() / 100.0)
      v += 1.0
    }
    // Dense sampling around equivalence point for crisp S-curve inflection
    for (offset in -20..20) {
      val sample = eqVol + offset * 0.1
      if (sample in 0.0..maxVolumeMl) {
        volumes.add((sample * 100.0).roundToInt() / 100.0)
      }
    }
    return volumes.map { vol ->
      TitrationPoint(
        volumeAddedMl = vol,
        ph = computePh(system, analyteVolumeMl, analyteMolarity, titrantMolarity, vol)
      )
    }
  }

  fun gradeEndpoint(recordedMl: Double, theoreticalEqMl: Double): String {
    val err = abs(recordedMl - theoreticalEqMl)
    return when {
      err <= 0.15 -> "Analytical Grade (±${String.format("%.2f", err)} mL)"
      err <= 0.50 -> "Excellent (±${String.format("%.2f", err)} mL)"
      err <= 1.25 -> "Good (±${String.format("%.2f", err)} mL)"
      else -> "Overshot / Early (±${String.format("%.2f", err)} mL)"
    }
  }

  private fun lerpColor(a: Color, b: Color, t: Float): Color {
    val f = t.coerceIn(0f, 1f)
    return Color(
      red = a.red + (b.red - a.red) * f,
      green = a.green + (b.green - a.green) * f,
      blue = a.blue + (b.blue - a.blue) * f,
      alpha = a.alpha + (b.alpha - a.alpha) * f
    )
  }
}
