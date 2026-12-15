package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Brightness4
import androidx.compose.material.icons.filled.Contrast
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.LocalScienceLabThemeController
import com.example.ui.theme.ScienceLabThemeMode
import com.example.ui.theme.analyticalColors

/**
 * Compact high-contrast theme badge and quick-toggle designed for header toolbars
 * and analytical experiment screens.
 */
@Composable
fun ScienceLabThemeQuickToggle(
  modifier: Modifier = Modifier
) {
  val controller = LocalScienceLabThemeController.current
  val analytical = MaterialTheme.analyticalColors

  val (icon, tint) = when (controller.currentMode) {
    ScienceLabThemeMode.HIGH_CONTRAST -> Icons.Default.Contrast to analytical.spectralAmber
    ScienceLabThemeMode.ANALYTICAL_DARK -> Icons.Default.DarkMode to analytical.spectralCyan
    ScienceLabThemeMode.STERILE_LIGHT -> Icons.Default.LightMode to analytical.spectralCobalt
    ScienceLabThemeMode.SYSTEM -> Icons.Default.Brightness4 to MaterialTheme.colorScheme.onSurface
  }

  IconButton(
    onClick = { controller.toggleHighContrast() },
    modifier = modifier.testTag("science_lab_theme_quick_toggle")
  ) {
    Box(
      contentAlignment = Alignment.Center,
      modifier = Modifier
        .size(36.dp)
        .clip(CircleShape)
        .background(
          if (controller.isHighContrast) analytical.spectralAmber.copy(alpha = 0.2f)
          else MaterialTheme.colorScheme.surfaceVariant
        )
        .border(
          width = if (controller.isHighContrast) 2.dp else 1.dp,
          color = if (controller.isHighContrast) analytical.spectralAmber else analytical.cardBorder,
          shape = CircleShape
        )
    ) {
      Icon(
        imageVector = icon,
        contentDescription = "Theme: ${controller.currentMode.title}",
        tint = tint,
        modifier = Modifier.size(20.dp)
      )
    }
  }
}

/**
 * Interactive segmented selector for switching among all Science Lab theme modes
 * (Analytical Dark, Sterile Light, High Contrast, System).
 */
@Composable
fun ScienceLabThemeSelectorRow(
  modifier: Modifier = Modifier
) {
  val controller = LocalScienceLabThemeController.current
  val analytical = MaterialTheme.analyticalColors

  Column(
    modifier = modifier
      .fillMaxWidth()
      .padding(vertical = 4.dp)
  ) {
    Text(
      text = "LABORATORY VISUALIZATION THEME",
      style = MaterialTheme.typography.labelSmall.copy(
        fontFamily = FontFamily.Monospace,
        fontWeight = FontWeight.Bold,
        letterSpacing = 1.2.sp,
        color = analytical.spectralCyan
      ),
      modifier = Modifier.padding(bottom = 6.dp)
    )

    Row(
      modifier = Modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(10.dp))
        .background(MaterialTheme.colorScheme.surfaceVariant)
        .border(
          width = if (controller.isHighContrast) 2.dp else 1.dp,
          color = analytical.cardBorder,
          shape = RoundedCornerShape(10.dp)
        )
        .padding(4.dp),
      horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
      ScienceLabThemeMode.values().forEach { mode ->
        val isSelected = controller.currentMode == mode
        val bgAnim by animateColorAsState(
          targetValue = if (isSelected) {
            when (mode) {
              ScienceLabThemeMode.HIGH_CONTRAST -> analytical.spectralAmber.copy(alpha = 0.25f)
              ScienceLabThemeMode.ANALYTICAL_DARK -> analytical.spectralCyan.copy(alpha = 0.2f)
              ScienceLabThemeMode.STERILE_LIGHT -> MaterialTheme.colorScheme.primaryContainer
              ScienceLabThemeMode.SYSTEM -> MaterialTheme.colorScheme.surface
            }
          } else Color.Transparent,
          label = "mode_tab_bg"
        )

        val borderAnim by animateColorAsState(
          targetValue = if (isSelected) {
            when (mode) {
              ScienceLabThemeMode.HIGH_CONTRAST -> analytical.spectralAmber
              ScienceLabThemeMode.ANALYTICAL_DARK -> analytical.spectralCyan
              ScienceLabThemeMode.STERILE_LIGHT -> MaterialTheme.colorScheme.primary
              ScienceLabThemeMode.SYSTEM -> MaterialTheme.colorScheme.outline
            }
          } else Color.Transparent,
          label = "mode_tab_border"
        )

        Box(
          contentAlignment = Alignment.Center,
          modifier = Modifier
            .weight(1f)
            .clip(RoundedCornerShape(8.dp))
            .background(bgAnim)
            .border(
              width = if (isSelected) 1.5.dp else 0.dp,
              color = borderAnim,
              shape = RoundedCornerShape(8.dp)
            )
            .clickable { controller.setMode(mode) }
            .padding(vertical = 8.dp, horizontal = 4.dp)
            .testTag("theme_mode_button_${mode.name.lowercase()}")
        ) {
          Text(
            text = mode.shortLabel,
            style = MaterialTheme.typography.labelMedium.copy(
              fontFamily = FontFamily.Monospace,
              fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
              fontSize = 11.sp,
              color = if (isSelected) {
                if (mode == ScienceLabThemeMode.HIGH_CONTRAST) analytical.spectralAmber
                else MaterialTheme.colorScheme.primary
              } else {
                MaterialTheme.colorScheme.onSurfaceVariant
              }
            ),
            maxLines = 1
          )
        }
      }
    }
  }
}

/**
 * High-Contrast Spectral Palette Analytical Legend.
 * Demonstrates the specialized spectral emission lines calibrated for multi-series graphs,
 * spectrometry readings, and reaction kinetics data.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ScienceLabAnalyticalPaletteLegend(
  modifier: Modifier = Modifier
) {
  val analytical = MaterialTheme.analyticalColors

  val spectralTokens = listOf(
    "Primary Analyte" to analytical.spectralCyan,
    "Equilibrium Product" to analytical.spectralEmerald,
    "Thermal Kinetics" to analytical.spectralAmber,
    "Runaway Hazard" to analytical.spectralCrimson,
    "UV Spectrometry" to analytical.spectralViolet,
    "Combustion Enthalpy" to analytical.spectralOrange,
    "Cryogenic Baseline" to analytical.spectralCobalt,
    "Enzyme Fluorescence" to analytical.spectralLime
  )

  Card(
    modifier = modifier
      .fillMaxWidth()
      .testTag("science_lab_analytical_legend_card"),
    colors = CardDefaults.cardColors(
      containerColor = MaterialTheme.colorScheme.surface
    ),
    shape = RoundedCornerShape(12.dp),
    border = androidx.compose.foundation.BorderStroke(
      width = if (analytical.isHighContrast) 2.dp else 1.dp,
      color = analytical.cardBorder
    )
  ) {
    Column(modifier = Modifier.padding(14.dp)) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier.fillMaxWidth()
      ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Box(
            modifier = Modifier
              .size(10.dp)
              .clip(CircleShape)
              .background(analytical.spectralCyan)
          )
          Spacer(modifier = Modifier.width(8.dp))
          Text(
            text = "HIGH-CONTRAST ANALYTICAL SPECTRA",
            style = MaterialTheme.typography.labelSmall.copy(
              fontFamily = FontFamily.Monospace,
              fontWeight = FontWeight.Bold,
              letterSpacing = 1.sp,
              color = MaterialTheme.colorScheme.onSurface
            )
          )
        }

        Text(
          text = if (analytical.isHighContrast) "HIGH CONTRAST" else "CALIBRATED",
          style = MaterialTheme.typography.labelSmall.copy(
            fontFamily = FontFamily.Monospace,
            fontSize = 9.sp,
            color = if (analytical.isHighContrast) analytical.spectralAmber else analytical.spectralEmerald
          )
        )
      }

      Spacer(modifier = Modifier.height(10.dp))

      FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxWidth()
      ) {
        spectralTokens.forEach { (label, color) ->
          Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
              .clip(RoundedCornerShape(6.dp))
              .background(color.copy(alpha = 0.12f))
              .border(
                width = 1.dp,
                color = color.copy(alpha = if (analytical.isHighContrast) 1f else 0.5f),
                shape = RoundedCornerShape(6.dp)
              )
              .padding(horizontal = 8.dp, vertical = 4.dp)
          ) {
            Box(
              modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(color)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = label,
              style = MaterialTheme.typography.labelSmall.copy(
                fontFamily = FontFamily.Monospace,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                color = if (analytical.isDark) Color(0xFFF1F5F9) else Color(0xFF0F172A)
              )
            )
          }
        }
      }
    }
  }
}
