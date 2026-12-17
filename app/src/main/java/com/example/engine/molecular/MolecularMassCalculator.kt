package com.example.engine.molecular

import java.util.Stack
import kotlin.math.round

/**
 * Breakdown of an individual element's contribution to a molecule.
 */
data class ElementMassContribution(
  val element: Element,
  val atomCount: Int,
  val massContributionGPerMol: Double,
  val massPercentage: Double
)

/**
 * Full molecular composition and mass result for a parsed chemical formula.
 */
data class MolecularComposition(
  val rawFormula: String,
  val formattedFormula: String,
  val molecularMassGPerMol: Double,
  val totalAtoms: Int,
  val elements: List<ElementMassContribution>,
  val elementCounts: Map<String, Int>
) {
  /**
   * Formatted string showing molecular mass to 3 decimal places.
   */
  val formattedMass: String
    get() = String.format("%.3f g/mol", molecularMassGPerMol)
}

/**
 * Robust parser and calculator for chemical formulas, supporting parentheses,
 * brackets, nested groups, hydrates, and mass percentage breakdowns.
 */
object MolecularMassCalculator {

  /**
   * Calculates molecular mass and elemental composition for a given formula string.
   * Throws [IllegalArgumentException] if formula is malformed or contains unknown elements.
   */
  fun calculate(rawFormula: String): MolecularComposition {
    val clean = rawFormula.trim().replace("\\s+".toRegex(), "")
    require(clean.isNotEmpty()) { "Chemical formula cannot be empty" }

    // Handle hydrates separated by dot or asterisk (e.g. CuSO4*5H2O or CuSO4·5H2O)
    val parts = clean.split("[*·•.]".toRegex())
    val combinedCounts = mutableMapOf<String, Int>()

    for (part in parts) {
      if (part.isEmpty()) continue
      // Check if this part has a leading coefficient (e.g. "5H2O")
      var coeff = 1
      var formulaPart = part
      val coeffMatch = "^(\\d+)(.+)".toRegex().find(part)
      if (coeffMatch != null) {
        coeff = coeffMatch.groupValues[1].toInt()
        formulaPart = coeffMatch.groupValues[2]
      }

      val counts = parseFormulaPart(formulaPart)
      for ((sym, count) in counts) {
        combinedCounts[sym] = (combinedCounts[sym] ?: 0) + (count * coeff)
      }
    }

    require(combinedCounts.isNotEmpty()) { "No valid elements found in formula '$rawFormula'" }

    // Compute molecular mass and elemental contributions
    var totalMass = 0.0
    var totalAtoms = 0
    val contributions = mutableListOf<ElementMassContribution>()

    for ((symbol, count) in combinedCounts) {
      val element = ElementRegistry.getBySymbol(symbol)
        ?: throw IllegalArgumentException("Unknown chemical element symbol '$symbol' in formula '$rawFormula'")
      val mass = element.atomicMass * count
      totalMass += mass
      totalAtoms += count
    }

    // Calculate percentages
    for ((symbol, count) in combinedCounts) {
      val element = requireNotNull(ElementRegistry.getBySymbol(symbol)) {
        "Unknown chemical element symbol '$symbol' in formula '$rawFormula'"
      }
      val mass = element.atomicMass * count
      val percentage = if (totalMass > 0.0) (mass / totalMass) * 100.0 else 0.0
      contributions.add(
        ElementMassContribution(
          element = element,
          atomCount = count,
          massContributionGPerMol = round(mass * 1000.0) / 1000.0,
          massPercentage = round(percentage * 100.0) / 100.0
        )
      )
    }

    // Sort contributions by atomic number
    contributions.sortBy { it.element.atomicNumber }

    return MolecularComposition(
      rawFormula = rawFormula,
      formattedFormula = toSubscriptFormula(clean),
      molecularMassGPerMol = round(totalMass * 1000.0) / 1000.0,
      totalAtoms = totalAtoms,
      elements = contributions,
      elementCounts = combinedCounts
    )
  }

  /**
   * Safely calculates molecular mass, returning null if formula cannot be parsed.
   */
  fun calculateOrNull(rawFormula: String): MolecularComposition? {
    return try {
      calculate(rawFormula)
    } catch (_: Exception) {
      null
    }
  }

  /**
   * Helper that returns just the numeric molecular weight in g/mol.
   */
  fun getMolarMass(rawFormula: String): Double {
    return calculate(rawFormula).molecularMassGPerMol
  }

  /**
   * Parses an un-hydrated formula segment supporting parentheses and brackets.
   */
  private fun parseFormulaPart(formula: String): Map<String, Int> {
    val stack = Stack<MutableMap<String, Int>>()
    stack.push(mutableMapOf())

    var i = 0
    val n = formula.length

    while (i < n) {
      val c = formula[i]

      when {
        c == '(' || c == '[' || c == '{' -> {
          stack.push(mutableMapOf())
          i++
        }
        c == ')' || c == ']' || c == '}' -> {
          require(stack.size > 1) { "Mismatched closing bracket in formula '$formula'" }
          val inner = stack.pop()
          i++

          // Read multiplying index after bracket
          val numStart = i
          while (i < n && formula[i].isDigit()) {
            i++
          }
          val multiplier = if (i > numStart) formula.substring(numStart, i).toInt() else 1

          val top = stack.peek()
          for ((sym, count) in inner) {
            top[sym] = (top[sym] ?: 0) + (count * multiplier)
          }
        }
        c.isUpperCase() -> {
          // Read element symbol (Uppercase letter followed by optional lowercase letter)
          val symStart = i
          i++
          if (i < n && formula[i].isLowerCase()) {
            i++
          }
          val symbol = formula.substring(symStart, i)

          // Read quantity digit(s)
          val numStart = i
          while (i < n && formula[i].isDigit()) {
            i++
          }
          val count = if (i > numStart) formula.substring(numStart, i).toInt() else 1

          val top = stack.peek()
          top[symbol] = (top[symbol] ?: 0) + count
        }
        else -> {
          throw IllegalArgumentException("Unexpected character '$c' at position $i in formula '$formula'")
        }
      }
    }

    require(stack.size == 1) { "Unclosed bracket in formula '$formula'" }
    return stack.pop()
  }

  /**
   * Converts numbers in a formula to Unicode subscript characters for display.
   * e.g. "H2SO4" -> "H₂SO₄", "Ca(OH)2" -> "Ca(OH)₂"
   */
  fun toSubscriptFormula(formula: String): String {
    val subscripts = mapOf(
      '0' to '₀', '1' to '₁', '2' to '₂', '3' to '₃', '4' to '₄',
      '5' to '₅', '6' to '₆', '7' to '₇', '8' to '₈', '9' to '₉'
    )
    val sb = StringBuilder()
    var isAfterLetterOrBracket = false

    for (c in formula) {
      if (c.isDigit() && isAfterLetterOrBracket) {
        sb.append(subscripts[c] ?: c)
      } else {
        sb.append(c)
        isAfterLetterOrBracket = c.isLetter() || c == ')' || c == ']' || c == '}'
      }
    }
    return sb.toString()
  }
}
