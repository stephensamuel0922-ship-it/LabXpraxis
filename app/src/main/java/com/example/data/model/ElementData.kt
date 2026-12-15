package com.example.data.model

import androidx.compose.ui.graphics.Color

/**
 * Standard IUPAC chemical element categories.
 */
enum class ElementCategory(
  val displayName: String,
  val shortLabel: String,
  val color: Color,
  val badgeBg: Color
) {
  REACTIVE_NONMETAL(
    displayName = "Reactive Nonmetal",
    shortLabel = "Nonmetal",
    color = Color(0xFF2563EB),
    badgeBg = Color(0xFFEFF6FF)
  ),
  NOBLE_GAS(
    displayName = "Noble Gas",
    shortLabel = "Noble Gas",
    color = Color(0xFF7C3AED),
    badgeBg = Color(0xFFF5F3FF)
  ),
  ALKALI_METAL(
    displayName = "Alkali Metal",
    shortLabel = "Alkali",
    color = Color(0xFFDC2626),
    badgeBg = Color(0xFFFEF2F2)
  ),
  ALKALINE_EARTH(
    displayName = "Alkaline Earth Metal",
    shortLabel = "Alk. Earth",
    color = Color(0xFFEA580C),
    badgeBg = Color(0xFFFFF7ED)
  ),
  TRANSITION_METAL(
    displayName = "Transition Metal",
    shortLabel = "Transition",
    color = Color(0xFF0284C7),
    badgeBg = Color(0xFFF0F9FF)
  ),
  POST_TRANSITION_METAL(
    displayName = "Post-Transition Metal",
    shortLabel = "Post-Trans.",
    color = Color(0xFF0D9488),
    badgeBg = Color(0xFFF0FDFA)
  ),
  METALLOID(
    displayName = "Metalloid",
    shortLabel = "Metalloid",
    color = Color(0xFF16A34A),
    badgeBg = Color(0xFFF0FDF4)
  ),
  LANTHANIDE(
    displayName = "Lanthanide",
    shortLabel = "Lanthanide",
    color = Color(0xFFCA8A04),
    badgeBg = Color(0xFFFEFCE8)
  ),
  ACTINIDE(
    displayName = "Actinide",
    shortLabel = "Actinide",
    color = Color(0xFFE11D48),
    badgeBg = Color(0xFFFFF1F2)
  ),
  UNKNOWN(
    displayName = "Synthetic / Unknown",
    shortLabel = "Unknown",
    color = Color(0xFF64748B),
    badgeBg = Color(0xFFF8FAFC)
  )
}

/**
 * Physical phase at standard ambient temperature and pressure (298.15 K, 1 atm).
 */
enum class StandardState(val displayName: String) {
  SOLID("Solid"),
  LIQUID("Liquid"),
  GAS("Gas"),
  SYNTHETIC("Synthetic")
}

/**
 * Representation of a chemical element in the periodic table.
 */
data class ChemicalElement(
  val atomicNumber: Int,
  val symbol: String,
  val name: String,
  val atomicMass: Double,
  val category: ElementCategory,
  val standardState: StandardState,
  val period: Int, // 1 to 7
  val group: Int,  // 1 to 18 (0 for f-block lanthanides/actinides)
  val block: String, // s, p, d, f
  val electronConfiguration: String,
  val electronegativity: Double? = null, // Pauling scale
  val densityGPerCm3: Double? = null,
  val meltingPointCelsius: Double? = null,
  val boilingPointCelsius: Double? = null,
  val oxidationStates: List<Int> = emptyList(),
  val summary: String,
  val flameColor: String? = null,
  val flameColorHex: Color? = null,
  val labExperimentRole: String,
  val suggestedReagentName: String,
  val reagentChemicalId: String? = null
)
