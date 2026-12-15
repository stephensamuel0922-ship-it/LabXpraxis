package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// =============================================================================
// Scientia Lab Academic Color Palette (Base Legacy & Compatibility)
// =============================================================================
val Navy900 = Color(0xFF0A1931)
val Navy800 = Color(0xFF12284A)
val Navy700 = Color(0xFF1B3A66)
val Navy600 = Color(0xFF244C82)
val Navy100 = Color(0xFFE6ECF5)
val Navy50 = Color(0xFFF4F7FB)

val Teal500 = Color(0xFF00D1B2)
val Teal600 = Color(0xFF00B89C)
val Teal700 = Color(0xFF00967F)
val Teal100 = Color(0xFFD6F8F2)
val Teal50 = Color(0xFFEAFBF7)

// Status Accents
val SuccessGreen = Color(0xFF16A34A)
val WarningAmber = Color(0xFFF59E0B)
val DangerRed = Color(0xFFDC2626)
val InfoBlue = Color(0xFF2563EB)

// Department Accents
val DeptPhysics = Color(0xFF0284C7)
val DeptChemistry = Color(0xFF00D1B2)
val DeptBiology = Color(0xFF10B981)
val DeptMicrobiology = Color(0xFF7C3AED)
val DeptPharma = Color(0xFF2563EB)
val DeptFood = Color(0xFFF59E0B)
val DeptForensic = Color(0xFFDC2626)
val DeptPetroleum = Color(0xFF334155)

// Neutral Surfaces & Ink Tokens (Slate palette, no pure black)
val InkSlate800 = Color(0xFF1E293B)
val InkSlate600 = Color(0xFF475569)
val InkSlate500 = Color(0xFF64748B)
val LineSlate200 = Color(0xFFE2E8F0)
val LineSlate300 = Color(0xFFCBD5E1)
val SurfaceSunken = Color(0xFFF1F5F9)
val SurfaceLight = Color(0xFFFAFBFD)
val BorderLight = Color(0xFFE2E8F0)
val TextMuted = Color(0xFF64748B)
val TextNavy = Color(0xFF1E293B)
val CardElevated = Color(0xFFFFFFFF)

// Lab Bench Scene Colors
val BenchBg = Color(0xFFF1F5F9)
val BenchSurface = Color(0xFFE2E8F0)
val GlassHighlight = Color(0x66FFFFFF)
val GlassBorder = Color(0x8894A3B8)

// =============================================================================
// Dedicated 'Science Lab' High-Contrast Analytical Visualization Palette
// =============================================================================

// Laboratory Analytical Dark Workstation Bases (Cleanroom Dark)
val ScienceLabDarkBackground = Color(0xFF070B14)
val ScienceLabDarkSurface = Color(0xFF0F172A)
val ScienceLabDarkSurfaceElevated = Color(0xFF162036)
val ScienceLabDarkSurfaceVariant = Color(0xFF1E293B)
val ScienceLabDarkBorder = Color(0xFF334155)
val ScienceLabDarkBorderHighlight = Color(0xFF00F0FF)

// Laboratory Sterile Light Cleanroom Bases
val ScienceLabLightBackground = Color(0xFFF8FAFC)
val ScienceLabLightSurface = Color(0xFFFFFFFF)
val ScienceLabLightSurfaceElevated = Color(0xFFF1F5F9)
val ScienceLabLightSurfaceVariant = Color(0xFFE2E8F0)
val ScienceLabLightBorder = Color(0xFFCBD5E1)
val ScienceLabLightBorderHighlight = Color(0xFF0284C7)

// High-Contrast Pure Analytical Mode Bases (Low-Vision & Graph Analysis Calibrated)
val ScienceLabHighContrastBackground = Color(0xFF000000)
val ScienceLabHighContrastSurface = Color(0xFF0A0F1A)
val ScienceLabHighContrastSurfaceElevated = Color(0xFF11192C)
val ScienceLabHighContrastSurfaceVariant = Color(0xFF182238)
val ScienceLabHighContrastBorder = Color(0xFF00FFFF)
val ScienceLabHighContrastBorderWarning = Color(0xFFFFD600)

// High-Contrast Spectral Analytical Emission Palette
val ScienceLabSpectralCyan = Color(0xFF00F0FF)      // Oscilloscope / Primary Spectrum / Active Kinetics
val ScienceLabSpectralEmerald = Color(0xFF00E676)   // Equilibrium Yield / Stable Phase / Synthesis Success
val ScienceLabSpectralAmber = Color(0xFFFFD600)     // Thermal Rate / Activation Energy / Pre-ignition
val ScienceLabSpectralCrimson = Color(0xFFFF1744)   // Runaway Volatility / Hazard Alarm / Acidic Peak
val ScienceLabSpectralViolet = Color(0xFFD500F9)    // UV Spectrometry / Electron Transition / Ionization
val ScienceLabSpectralCobalt = Color(0xFF2979FF)    // Cryogenic Baseline / Deep Ocean / Aqueous Solvent
val ScienceLabSpectralOrange = Color(0xFFFF6D00)    // Exothermic Enthalpy / Flame / Combustion
val ScienceLabSpectralLime = Color(0xFFAEEA00)      // Bio-fluorescence / Enzyme Velocity / Alkaline State
val ScienceLabSpectralPink = Color(0xFFFF4081)      // High-Energy Radical / Plasma Emission

// Instrumentation, Display & Chart Marking Colors
val ScienceLabGridLineDark = Color(0x3338BDF8)
val ScienceLabGridLineLight = Color(0x1F0A1931)
val ScienceLabGridLineHighContrast = Color(0x5500FFFF)

val ScienceLabCrosshairDark = Color(0x9900F0FF)
val ScienceLabCrosshairLight = Color(0x800A1931)
val ScienceLabCrosshairHighContrast = Color(0xCC00FFFF)

val ScienceLabDigitalDisplayBgDark = Color(0xFF030712)
val ScienceLabDigitalDisplayTextDark = Color(0xFF00F0FF)
val ScienceLabDigitalDisplayBgLight = Color(0xFF0A1931)
val ScienceLabDigitalDisplayTextLight = Color(0xFF38BDF8)

// Analytical Categorical Data Series (High Contrast for Multi-Series Graphs)
val AnalyticalDataSeriesDark = listOf(
  ScienceLabSpectralCyan,     // Series 1: Primary Analyte
  ScienceLabSpectralEmerald,  // Series 2: Equilibrium Product
  ScienceLabSpectralAmber,    // Series 3: Intermediate Complex
  ScienceLabSpectralViolet,   // Series 4: Catalyst Activity
  ScienceLabSpectralCrimson,  // Series 5: Inhibitor / Temperature
  ScienceLabSpectralOrange,   // Series 6: Gas Phase Moles
  ScienceLabSpectralCobalt,   // Series 7: Solvent Pressure
  ScienceLabSpectralLime      // Series 8: Yield %
)

val AnalyticalDataSeriesLight = listOf(
  Color(0xFF0284C7), // Cobalt Cyan
  Color(0xFF0D9488), // Deep Teal
  Color(0xFFD97706), // Deep Amber
  Color(0xFF7C3AED), // Royal Violet
  Color(0xFFDC2626), // Signal Red
  Color(0xFFEA580C), // Deep Orange
  Color(0xFF2563EB), // Sapphire Blue
  Color(0xFF65A30D)  // Olive Lime
)

val AnalyticalDataSeriesHighContrast = listOf(
  Color(0xFF00FFFF), // Pure Neon Cyan
  Color(0xFF00FF66), // Pure Neon Green
  Color(0xFFFFEE00), // Pure Electric Yellow
  Color(0xFFFF0055), // Pure Neon Crimson
  Color(0xFFE040FB), // Pure Fluorescent Violet
  Color(0xFFFF8800), // Pure Neon Orange
  Color(0xFF40C4FF), // Vivid Sky
  Color(0xFFEEFF41)  // Fluorescent Lime
)
