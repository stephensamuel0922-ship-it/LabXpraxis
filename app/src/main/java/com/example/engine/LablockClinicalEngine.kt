package com.example.engine

import kotlin.math.roundToInt

enum class ClinicalFlag(val label: String) {
  LOW("Low"),
  NORMAL("Normal"),
  HIGH("High")
}

data class CbcRow(
  val name: String,
  val valueDisplay: String,
  val referenceRange: String,
  val flag: ClinicalFlag?
)

data class CbcResult(
  val mcv: Double,
  val mch: Double,
  val mchc: Double,
  val rows: List<CbcRow>,
  val morphologyHint: String
)

data class CodonTranslationItem(
  val rnaCodon: String,
  val aminoAcid: String,
  val isStop: Boolean
)

data class CodonResult(
  val cleanedDna: String,
  val mRna: String,
  val hasStartCodon: Boolean,
  val codons: List<CodonTranslationItem>
)

data class PunnettResult(
  val parent1: String,
  val parent2: String,
  val grid: List<List<String>>, // 2x2 offspring genotypes
  val countAA: Int,
  val countAa: Int,
  val countaa: Int,
  val dominantCount: Int,
  val recessiveCount: Int
)

data class DiagnosticMetrics(
  val sensitivityPct: String,
  val specificityPct: String,
  val ppvPct: String,
  val npvPct: String,
  val accuracyPct: String
)

data class ActionPotentialResult(
  val stimulusMv: Int,
  val membranePotentialMv: Int,
  val thresholdReached: Boolean,
  val summary: String
)

/**
 * Pure Kotlin computation engine powering LABLOCK offline clinical & biomedical practicals:
 * CBC indices, Codon translation, Punnett squares, Diagnostic 2x2 tables, and Action potential.
 */
object LablockClinicalEngine {

  private const val CODON_TABLE_AA =
    "FFLLSSSSYY**CC*WLLLLPPPPHHQQRRRRIIIMTTTTNNKKSSRRVVVVAAAADDEEGGGG"
  private const val CODON_BASES = "TCAG"
  private val AMINO_NAMES = mapOf(
    'A' to "Ala", 'R' to "Arg", 'N' to "Asn", 'D' to "Asp", 'C' to "Cys",
    'Q' to "Gln", 'E' to "Glu", 'G' to "Gly", 'H' to "His", 'I' to "Ile",
    'L' to "Leu", 'K' to "Lys", 'M' to "Met", 'F' to "Phe", 'P' to "Pro",
    'S' to "Ser", 'T' to "Thr", 'W' to "Trp", 'Y' to "Tyr", 'V' to "Val",
    '*' to "Stop"
  )

  fun sanitizeDecimalInput(raw: String): String {
    val sb = StringBuilder()
    var seenDot = false
    for (ch in raw) {
      if (ch.isDigit()) {
        sb.append(ch)
      } else if (ch == '.' && !seenDot) {
        seenDot = true
        sb.append(ch)
      }
      if (sb.length >= 7) break
    }
    return sb.toString()
  }

  fun sanitizeDigitsInput(raw: String): String =
    raw.filter { it.isDigit() }.take(6)

  private fun parsePositive(s: String): Double =
    s.toDoubleOrNull()?.takeIf { it.isFinite() && it > 0.0 } ?: Double.NaN

  private fun formatFixed(value: Double, decimals: Int = 1): String =
    if (value.isFinite()) String.format(java.util.Locale.US, "%.${decimals}f", value) else "-"

  fun flagRange(value: Double, lo: Double, hi: Double): ClinicalFlag? {
    if (!value.isFinite()) return null
    return when {
      value < lo -> ClinicalFlag.LOW
      value > hi -> ClinicalFlag.HIGH
      else -> ClinicalFlag.NORMAL
    }
  }

  fun evaluateCbc(
    isMale: Boolean,
    hbStr: String,
    rbcStr: String,
    hctStr: String,
    wbcStr: String,
    pltStr: String
  ): CbcResult {
    val hb = parsePositive(hbStr)
    val rbc = parsePositive(rbcStr)
    val hct = parsePositive(hctStr)
    val wbc = parsePositive(wbcStr)
    val plt = parsePositive(pltStr)

    val mcv = if (hct.isFinite() && rbc.isFinite()) (hct * 10.0) / rbc else Double.NaN
    val mch = if (hb.isFinite() && rbc.isFinite()) (hb * 10.0) / rbc else Double.NaN
    val mchc = if (hb.isFinite() && hct.isFinite()) (hb / hct) * 100.0 else Double.NaN

    val hbLo = if (isMale) 13.5 else 12.0
    val hbHi = if (isMale) 17.5 else 15.5
    val rbcLo = if (isMale) 4.5 else 4.1
    val rbcHi = if (isMale) 5.9 else 5.1
    val hctLo = if (isMale) 41.0 else 36.0
    val hctHi = if (isMale) 53.0 else 46.0

    val rows = listOf(
      CbcRow("Haemoglobin (g/dL)", hbStr.ifBlank { "-" }, if (isMale) "13.5–17.5" else "12.0–15.5", flagRange(hb, hbLo, hbHi)),
      CbcRow("RBC (×10¹²/L)", rbcStr.ifBlank { "-" }, if (isMale) "4.5–5.9" else "4.1–5.1", flagRange(rbc, rbcLo, rbcHi)),
      CbcRow("Haematocrit (%)", hctStr.ifBlank { "-" }, if (isMale) "41–53" else "36–46", flagRange(hct, hctLo, hctHi)),
      CbcRow("MCV (fL) = Hct × 10 / RBC", formatFixed(mcv), "80–100", flagRange(mcv, 80.0, 100.0)),
      CbcRow("MCH (pg) = Hb × 10 / RBC", formatFixed(mch), "27–33", flagRange(mch, 27.0, 33.0)),
      CbcRow("MCHC (g/dL) = Hb / Hct × 100", formatFixed(mchc), "32–36", flagRange(mchc, 32.0, 36.0)),
      CbcRow("WBC (×10⁹/L)", wbcStr.ifBlank { "-" }, "4.0–11.0", flagRange(wbc, 4.0, 11.0)),
      CbcRow("Platelets (×10⁹/L)", pltStr.ifBlank { "-" }, "150–400", flagRange(plt, 150.0, 400.0))
    )

    val lowHb = flagRange(hb, hbLo, hbHi) == ClinicalFlag.LOW && mcv.isFinite()
    val hint = when {
      !lowHb -> ""
      mcv < 80.0 -> "Low Hb with low MCV: microcytic pattern (e.g. iron deficiency, thalassaemia trait)."
      mcv > 100.0 -> "Low Hb with high MCV: macrocytic pattern (e.g. vitamin B12 or folate deficiency)."
      else -> "Low Hb with normal MCV: normocytic pattern (e.g. acute blood loss, chronic disease)."
    }

    return CbcResult(mcv = mcv, mch = mch, mchc = mchc, rows = rows, morphologyHint = hint)
  }

  fun evaluateCodons(rawDna: String): CodonResult {
    val cleaned = rawDna.uppercase().filter { it in CODON_BASES }.take(120)
    val mRna = cleaned.replace('T', 'U')
    val start = cleaned.indexOf("ATG")
    val codons = mutableListOf<CodonTranslationItem>()
    if (start >= 0) {
      var i = start
      while (i + 3 <= cleaned.length) {
        val c = cleaned.substring(i, i + 3)
        val idx = 16 * CODON_BASES.indexOf(c[0]) + 4 * CODON_BASES.indexOf(c[1]) + CODON_BASES.indexOf(c[2])
        val aaChar = CODON_TABLE_AA.getOrElse(idx) { '*' }
        val aaName = AMINO_NAMES[aaChar] ?: "Stop"
        val isStop = aaChar == '*'
        codons.add(CodonTranslationItem(rnaCodon = c.replace('T', 'U'), aminoAcid = aaName, isStop = isStop))
        if (isStop) break
        i += 3
      }
    }
    return CodonResult(
      cleanedDna = cleaned,
      mRna = mRna,
      hasStartCodon = start >= 0,
      codons = codons
    )
  }

  fun evaluatePunnett(parent1Raw: String, parent2Raw: String): PunnettResult {
    val valid = setOf("AA", "Aa", "aa")
    val p1 = if (parent1Raw in valid) parent1Raw else "Aa"
    val p2 = if (parent2Raw in valid) parent2Raw else "Aa"

    fun crossAlleles(a: Char, b: Char): String = if (a == b) "$a$b" else "Aa"

    val row0 = listOf(crossAlleles(p1[0], p2[0]), crossAlleles(p1[0], p2[1]))
    val row1 = listOf(crossAlleles(p1[1], p2[0]), crossAlleles(p1[1], p2[1]))
    val allCells = row0 + row1

    val countAA = allCells.count { it == "AA" }
    val countAa = allCells.count { it == "Aa" }
    val countaa = allCells.count { it == "aa" }
    return PunnettResult(
      parent1 = p1,
      parent2 = p2,
      grid = listOf(row0, row1),
      countAA = countAA,
      countAa = countAa,
      countaa = countaa,
      dominantCount = countAA + countAa,
      recessiveCount = countaa
    )
  }

  fun evaluateDiagnosticMatrix(
    tpStr: String,
    fpStr: String,
    fnStr: String,
    tnStr: String
  ): DiagnosticMetrics {
    val tp = tpStr.toIntOrNull()?.coerceAtLeast(0) ?: 0
    val fp = fpStr.toIntOrNull()?.coerceAtLeast(0) ?: 0
    val fn = fnStr.toIntOrNull()?.coerceAtLeast(0) ?: 0
    val tn = tnStr.toIntOrNull()?.coerceAtLeast(0) ?: 0

    fun pct(a: Int, b: Int): String =
      if (b > 0) String.format(java.util.Locale.US, "%.1f%%", (a.toDouble() / b.toDouble()) * 100.0) else "-"

    return DiagnosticMetrics(
      sensitivityPct = pct(tp, tp + fn),
      specificityPct = pct(tn, tn + fp),
      ppvPct = pct(tp, tp + fp),
      npvPct = pct(tn, tn + fn),
      accuracyPct = pct(tp + tn, tp + fp + fn + tn)
    )
  }

  fun evaluateActionPotential(stimulusMv: Int): ActionPotentialResult {
    val clamped = stimulusMv.coerceIn(0, 40)
    val mv = -70 + clamped
    val fires = mv >= -55
    val summary = if (fires) {
      "Threshold reached ($mv mV ≥ -55 mV). Voltage-gated Na+ channels open, firing an all-or-none action potential (peak ~+30 mV), then K+ channels repolarise the membrane."
    } else {
      "Below threshold ($mv mV < -55 mV). Only a small local graded depolarisation occurs; no action potential fires."
    }
    return ActionPotentialResult(
      stimulusMv = clamped,
      membranePotentialMv = mv,
      thresholdReached = fires,
      summary = summary
    )
  }

  fun computeCompletionPercent(completedCount: Int, totalCount: Int): Int {
    if (totalCount <= 0) return 0
    return ((completedCount.toDouble() / totalCount.toDouble()) * 100.0).roundToInt().coerceIn(0, 100)
  }
}
