package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

// =============================================================================
// Science Lab Theme Modes
// =============================================================================

enum class ScienceLabThemeMode(val title: String, val shortLabel: String, val description: String) {
  ANALYTICAL_DARK(
    title = "Analytical Dark",
    shortLabel = "Dark Lab",
    description = "Cleanroom dark workstation with spectral neon telemetry readouts"
  ),
  STERILE_LIGHT(
    title = "Sterile Light",
    shortLabel = "Light Lab",
    description = "Clinical high-contrast daylight with deep obsidian markers"
  ),
  HIGH_CONTRAST(
    title = "High Contrast Analytical",
    shortLabel = "High Contrast",
    description = "Maximum accessibility mode with pure blacks and hyper-saturated emission lines"
  ),
  SYSTEM(
    title = "System Adaptive",
    shortLabel = "Auto",
    description = "Synchronizes with the operating system dark theme preference"
  )
}

// =============================================================================
// Extended Semantic Analytical Colors
// =============================================================================

@Immutable
data class ScienceLabAnalyticalColors(
  val isDark: Boolean,
  val isHighContrast: Boolean,
  val spectralCyan: Color,
  val spectralEmerald: Color,
  val spectralAmber: Color,
  val spectralCrimson: Color,
  val spectralViolet: Color,
  val spectralCobalt: Color,
  val spectralOrange: Color,
  val spectralLime: Color,
  val spectralPink: Color,
  val gridLine: Color,
  val crosshair: Color,
  val digitalDisplayBg: Color,
  val digitalDisplayText: Color,
  val chartAxis: Color,
  val highContrastBorder: Color,
  val cardBorder: Color,
  val nominalZone: Color,
  val warningZone: Color,
  val criticalZone: Color,
  val cryoZone: Color,
  val thermalZone: Color,
  val dataSeries: List<Color>
)

val DarkAnalyticalColors = ScienceLabAnalyticalColors(
  isDark = true,
  isHighContrast = false,
  spectralCyan = ScienceLabSpectralCyan,
  spectralEmerald = ScienceLabSpectralEmerald,
  spectralAmber = ScienceLabSpectralAmber,
  spectralCrimson = ScienceLabSpectralCrimson,
  spectralViolet = ScienceLabSpectralViolet,
  spectralCobalt = ScienceLabSpectralCobalt,
  spectralOrange = ScienceLabSpectralOrange,
  spectralLime = ScienceLabSpectralLime,
  spectralPink = ScienceLabSpectralPink,
  gridLine = ScienceLabGridLineDark,
  crosshair = ScienceLabCrosshairDark,
  digitalDisplayBg = ScienceLabDigitalDisplayBgDark,
  digitalDisplayText = ScienceLabDigitalDisplayTextDark,
  chartAxis = Color(0xFF64748B),
  highContrastBorder = ScienceLabDarkBorderHighlight,
  cardBorder = ScienceLabDarkBorder,
  nominalZone = Color(0xFF10B981),
  warningZone = Color(0xFFF59E0B),
  criticalZone = Color(0xFFEF4444),
  cryoZone = Color(0xFF00B0FF),
  thermalZone = Color(0xFFFF6D00),
  dataSeries = AnalyticalDataSeriesDark
)

val LightAnalyticalColors = ScienceLabAnalyticalColors(
  isDark = false,
  isHighContrast = false,
  spectralCyan = Color(0xFF0284C7),
  spectralEmerald = Color(0xFF0D9488),
  spectralAmber = Color(0xFFD97706),
  spectralCrimson = Color(0xFFDC2626),
  spectralViolet = Color(0xFF7C3AED),
  spectralCobalt = Color(0xFF2563EB),
  spectralOrange = Color(0xFFEA580C),
  spectralLime = Color(0xFF65A30D),
  spectralPink = Color(0xFFDB2777),
  gridLine = ScienceLabGridLineLight,
  crosshair = ScienceLabCrosshairLight,
  digitalDisplayBg = ScienceLabDigitalDisplayBgLight,
  digitalDisplayText = ScienceLabDigitalDisplayTextLight,
  chartAxis = Color(0xFF94A3B8),
  highContrastBorder = ScienceLabLightBorderHighlight,
  cardBorder = ScienceLabLightBorder,
  nominalZone = Color(0xFF059669),
  warningZone = Color(0xFFD97706),
  criticalZone = Color(0xFFDC2626),
  cryoZone = Color(0xFF0284C7),
  thermalZone = Color(0xFFEA580C),
  dataSeries = AnalyticalDataSeriesLight
)

val HighContrastAnalyticalColors = ScienceLabAnalyticalColors(
  isDark = true,
  isHighContrast = true,
  spectralCyan = Color(0xFF00FFFF),
  spectralEmerald = Color(0xFF00FF66),
  spectralAmber = Color(0xFFFFEE00),
  spectralCrimson = Color(0xFFFF0055),
  spectralViolet = Color(0xFFE040FB),
  spectralCobalt = Color(0xFF40C4FF),
  spectralOrange = Color(0xFFFF8800),
  spectralLime = Color(0xFFEEFF41),
  spectralPink = Color(0xFFFF1780),
  gridLine = ScienceLabGridLineHighContrast,
  crosshair = ScienceLabCrosshairHighContrast,
  digitalDisplayBg = Color(0xFF000000),
  digitalDisplayText = Color(0xFF00FFFF),
  chartAxis = Color(0xFFFFFFFF),
  highContrastBorder = ScienceLabHighContrastBorder,
  cardBorder = ScienceLabHighContrastBorder,
  nominalZone = Color(0xFF00FF66),
  warningZone = Color(0xFFFFEE00),
  criticalZone = Color(0xFFFF0055),
  cryoZone = Color(0xFF00FFFF),
  thermalZone = Color(0xFFFF8800),
  dataSeries = AnalyticalDataSeriesHighContrast
)

val LocalScienceLabColors = staticCompositionLocalOf { DarkAnalyticalColors }

// Direct convenience extension on MaterialTheme
val MaterialTheme.scienceLabColors: ScienceLabAnalyticalColors
  @Composable
  get() = LocalScienceLabColors.current

val MaterialTheme.analyticalColors: ScienceLabAnalyticalColors
  @Composable
  get() = LocalScienceLabColors.current

// =============================================================================
// Interactive Theme Controller
// =============================================================================

@Immutable
data class ScienceLabThemeController(
  val currentMode: ScienceLabThemeMode,
  val isDark: Boolean,
  val isHighContrast: Boolean,
  val setMode: (ScienceLabThemeMode) -> Unit,
  val toggleHighContrast: () -> Unit,
  val toggleDarkLight: () -> Unit
)

val LocalScienceLabThemeController = staticCompositionLocalOf {
  ScienceLabThemeController(
    currentMode = ScienceLabThemeMode.ANALYTICAL_DARK,
    isDark = true,
    isHighContrast = false,
    setMode = {},
    toggleHighContrast = {},
    toggleDarkLight = {}
  )
}

// =============================================================================
// Material 3 Color Schemes
// =============================================================================

val ScienceLabDarkColorScheme: ColorScheme = darkColorScheme(
  primary = ScienceLabSpectralCyan,
  onPrimary = Color(0xFF050914),
  primaryContainer = Color(0xFF004D5A),
  onPrimaryContainer = Color(0xFFE0FBFF),
  secondary = ScienceLabSpectralEmerald,
  onSecondary = Color(0xFF050914),
  secondaryContainer = Color(0xFF00522B),
  onSecondaryContainer = Color(0xFFB9F6CA),
  tertiary = ScienceLabSpectralAmber,
  onTertiary = Color(0xFF050914),
  tertiaryContainer = Color(0xFF5A4900),
  onTertiaryContainer = Color(0xFFFFF1A8),
  background = ScienceLabDarkBackground,
  onBackground = Color(0xFFF1F5F9),
  surface = ScienceLabDarkSurface,
  onSurface = Color(0xFFF8FAFC),
  surfaceVariant = ScienceLabDarkSurfaceVariant,
  onSurfaceVariant = Color(0xFF94A3B8),
  surfaceContainer = ScienceLabDarkSurfaceElevated,
  outline = ScienceLabDarkBorder,
  outlineVariant = Color(0xFF1E293B),
  error = ScienceLabSpectralCrimson,
  onError = Color.White,
  errorContainer = Color(0xFF5C0011),
  onErrorContainer = Color(0xFFFFD9DC)
)

val ScienceLabLightColorScheme: ColorScheme = lightColorScheme(
  primary = Color(0xFF0A1931),
  onPrimary = Color.White,
  primaryContainer = Color(0xFFE2E8F0),
  onPrimaryContainer = Color(0xFF0A1931),
  secondary = Color(0xFF009688),
  onSecondary = Color.White,
  secondaryContainer = Color(0xFFCCFBF1),
  onSecondaryContainer = Color(0xFF042F2E),
  tertiary = Color(0xFF0284C7),
  onTertiary = Color.White,
  tertiaryContainer = Color(0xFFE0F2FE),
  onTertiaryContainer = Color(0xFF0369A1),
  background = ScienceLabLightBackground,
  onBackground = Color(0xFF0A1931),
  surface = ScienceLabLightSurface,
  onSurface = Color(0xFF0A1931),
  surfaceVariant = ScienceLabLightSurfaceVariant,
  onSurfaceVariant = Color(0xFF334155),
  surfaceContainer = ScienceLabLightSurfaceElevated,
  outline = ScienceLabLightBorder,
  outlineVariant = Color(0xFFE2E8F0),
  error = Color(0xFFDC2626),
  onError = Color.White,
  errorContainer = Color(0xFFFEE2E2),
  onErrorContainer = Color(0xFF7F1D1D)
)

val ScienceLabHighContrastColorScheme: ColorScheme = darkColorScheme(
  primary = Color(0xFF00FFFF),
  onPrimary = Color.Black,
  primaryContainer = Color(0xFF003844),
  onPrimaryContainer = Color(0xFF00FFFF),
  secondary = Color(0xFF00FF66),
  onSecondary = Color.Black,
  secondaryContainer = Color(0xFF003816),
  onSecondaryContainer = Color(0xFF00FF66),
  tertiary = Color(0xFFFFEE00),
  onTertiary = Color.Black,
  tertiaryContainer = Color(0xFF403B00),
  onTertiaryContainer = Color(0xFFFFEE00),
  background = ScienceLabHighContrastBackground,
  onBackground = Color.White,
  surface = ScienceLabHighContrastSurface,
  onSurface = Color.White,
  surfaceVariant = ScienceLabHighContrastSurfaceVariant,
  onSurfaceVariant = Color(0xFFE2E8F0),
  surfaceContainer = ScienceLabHighContrastSurfaceElevated,
  outline = ScienceLabHighContrastBorder,
  outlineVariant = Color(0xFF38BDF8),
  error = Color(0xFFFF0055),
  onError = Color.Black,
  errorContainer = Color(0xFF6B0022),
  onErrorContainer = Color(0xFFFF809F)
)

// Precision Instrument Shapes
val ScienceLabShapes = Shapes(
  extraSmall = RoundedCornerShape(4.dp),
  small = RoundedCornerShape(6.dp),
  medium = RoundedCornerShape(10.dp),
  large = RoundedCornerShape(14.dp),
  extraLarge = RoundedCornerShape(20.dp)
)

// =============================================================================
// Theme Providers
// =============================================================================

/**
 * Core Material 3 theme provider configured specifically with the 'Science Lab'
 * high-contrast color palette, analytical extended tokens, precision shapes,
 * and dynamic theme mode switching.
 */
@Composable
fun ScienceLabThemeProvider(
  themeMode: ScienceLabThemeMode = ScienceLabThemeMode.ANALYTICAL_DARK,
  onThemeModeChanged: ((ScienceLabThemeMode) -> Unit)? = null,
  content: @Composable () -> Unit
) {
  var internalMode by remember { mutableStateOf(themeMode) }
  val activeMode = onThemeModeChanged?.let { themeMode } ?: internalMode

  val systemInDark = isSystemInDarkTheme()
  val resolvedDark = when (activeMode) {
    ScienceLabThemeMode.ANALYTICAL_DARK -> true
    ScienceLabThemeMode.STERILE_LIGHT -> false
    ScienceLabThemeMode.HIGH_CONTRAST -> true
    ScienceLabThemeMode.SYSTEM -> systemInDark
  }

  val resolvedHighContrast = activeMode == ScienceLabThemeMode.HIGH_CONTRAST

  val colorScheme = when {
    resolvedHighContrast -> ScienceLabHighContrastColorScheme
    resolvedDark -> ScienceLabDarkColorScheme
    else -> ScienceLabLightColorScheme
  }

  val analyticalColors = when {
    resolvedHighContrast -> HighContrastAnalyticalColors
    resolvedDark -> DarkAnalyticalColors
    else -> LightAnalyticalColors
  }

  val controller = remember(activeMode, resolvedDark, resolvedHighContrast) {
    ScienceLabThemeController(
      currentMode = activeMode,
      isDark = resolvedDark,
      isHighContrast = resolvedHighContrast,
      setMode = { newMode ->
        internalMode = newMode
        onThemeModeChanged?.invoke(newMode)
      },
      toggleHighContrast = {
        val next = if (activeMode == ScienceLabThemeMode.HIGH_CONTRAST) {
          if (resolvedDark) ScienceLabThemeMode.ANALYTICAL_DARK else ScienceLabThemeMode.STERILE_LIGHT
        } else {
          ScienceLabThemeMode.HIGH_CONTRAST
        }
        internalMode = next
        onThemeModeChanged?.invoke(next)
      },
      toggleDarkLight = {
        val next = if (resolvedDark) ScienceLabThemeMode.STERILE_LIGHT else ScienceLabThemeMode.ANALYTICAL_DARK
        internalMode = next
        onThemeModeChanged?.invoke(next)
      }
    )
  }

  CompositionLocalProvider(
    LocalScienceLabColors provides analyticalColors,
    LocalScienceLabThemeController provides controller
  ) {
    MaterialTheme(
      colorScheme = colorScheme,
      typography = Typography,
      shapes = ScienceLabShapes,
      content = content
    )
  }
}

/**
 * Primary application theme entry point.
 * Preserves backwards compatibility for existing calls while automatically providing
 * the 'Science Lab' high-contrast analytical color palette and controllers.
 */
@Composable
fun ScientiaLabTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  themeMode: ScienceLabThemeMode? = null,
  onThemeModeChanged: ((ScienceLabThemeMode) -> Unit)? = null,
  content: @Composable () -> Unit
) {
  val initialMode = themeMode ?: if (darkTheme) {
    ScienceLabThemeMode.ANALYTICAL_DARK
  } else {
    ScienceLabThemeMode.STERILE_LIGHT
  }

  ScienceLabThemeProvider(
    themeMode = initialMode,
    onThemeModeChanged = onThemeModeChanged,
    content = content
  )
}
