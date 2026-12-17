package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ShowChart
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.BubbleChart
import androidx.compose.material.icons.filled.Compress
import androidx.compose.material.icons.filled.FiberManualRecord
import androidx.compose.material.icons.filled.Grain
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Thermostat
import androidx.compose.material.icons.filled.Timeline
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.BorderLight
import com.example.ui.theme.Navy800
import com.example.ui.theme.Navy900
import com.example.ui.theme.Teal500
import kotlinx.coroutines.delay
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.random.Random

/**
 * Visualizer display modes for ExperimentVisualizer.
 */
enum class VisualizerMode(val title: String, val shortTitle: String, val icon: ImageVector) {
  CHAMBER("Reaction Chamber", "Chamber", Icons.Default.Science),
  ENERGY_PROFILE("Energy Coordinate", "Ea Profile", Icons.AutoMirrored.Filled.ShowChart),
  MAXWELL_BOLTZMANN("Maxwell-Boltzmann", "Distribution", Icons.Default.Timeline),
  KINETICS_PLOT("Kinetics Curves", "Kinetics", Icons.Default.Grain)
}

/**
 * Physics particle for the chamber simulation.
 */
private data class ChamberParticle(
  var x: Float,
  var y: Float,
  var vx: Float,
  var vy: Float,
  var radius: Float,
  var color: Color,
  var isProduct: Boolean = false,
  var life: Float = 1.0f
)

/**
 * Effervescent gas bubble for reaction bubbling outcomes.
 */
private data class EffervescentBubble(
  var x: Float,
  var y: Float,
  var speed: Float,
  var radius: Float,
  var alpha: Float
)

/**
 * ExperimentVisualizer renders real-time chemical reaction outcomes driven by values
 * from the LaboratoryBoard (temperature, pressure, catalyst concentration, reaction presets,
 * and reaction progress) using native Jetpack Compose Canvas.
 */
@Composable
fun ExperimentVisualizer(
  modifier: Modifier = Modifier,
  temperatureKelvin: Float = 298.15f,
  pressureAtm: Float = 1.0f,
  catalystConcentration: Float = 0.25f,
  reactionPreset: ReactionPreset = ReactionPreset.HABER_BOSCH,
  catalystType: CatalystType = CatalystType.PLATINUM,
  isRunning: Boolean = false,
  progressPercent: Float = 0f,
  onProgressChange: ((Float) -> Unit)? = null
) {
  var selectedMode by remember { mutableStateOf(VisualizerMode.CHAMBER) }
  var isVisualizerActive by remember { mutableStateOf(true) }

  // Infinite transition for continuous wave / particle clock
  val infiniteTransition = rememberInfiniteTransition(label = "experiment_visualizer_clock")
  val animClock by infiniteTransition.animateFloat(
    initialValue = 0f,
    targetValue = 2f * PI.toFloat(),
    animationSpec = infiniteRepeatable(
      animation = tween(4000, easing = LinearEasing),
      repeatMode = RepeatMode.Restart
    ),
    label = "anim_clock"
  )

  // Safety Hazard check
  val activeHazard = remember(temperatureKelvin, pressureAtm, catalystConcentration, reactionPreset, catalystType) {
    SafetyProtocolEvaluator.evaluate(temperatureKelvin, pressureAtm, catalystConcentration, reactionPreset, catalystType)
  }

  // Energy & Kinetics calculations
  val rGasConstant = 8.314f // J / (mol*K)
  val rawEaJoules = reactionPreset.baseEaKj * 1000f
  val eaReductionJoules = rawEaJoules * catalystType.efficiencyMultiplier * min(1.0f, catalystConcentration / 1.0f)
  val effectiveEaJoules = max(10000f, rawEaJoules - eaReductionJoules)
  val effectiveEaKj = effectiveEaJoules / 1000f

  // Molecular velocity RMS: v_rms ∝ sqrt(T)
  val velocityFactor = sqrt(temperatureKelvin / 298.15f).coerceIn(0.5f, 3.2f)

  // Mean free path: λ ∝ T / P (relative scale)
  val meanFreePathRel = (temperatureKelvin / (pressureAtm * 298.15f)).coerceIn(0.05f, 5.0f)

  // Collision frequency: Z ∝ P * sqrt(T)
  val collisionFreqFactor = (pressureAtm * sqrt(temperatureKelvin / 298.15f)).coerceIn(0.1f, 150.0f)

  // Reactive fraction with E >= Ea from Maxwell-Boltzmann: f = exp(-Ea / RT)
  val expFactor = exp(-effectiveEaJoules / (rGasConstant * max(100f, temperatureKelvin)))
  val reactiveFractionPercent = (expFactor * 100f * 1e4f).coerceIn(0.0001f, 100.0f)

  // Arrhenius rate constant k
  val arrheniusPreExp = 1.0e6f
  val rateConstant = (arrheniusPreExp * expFactor * collisionFreqFactor).coerceIn(0.001f, 999.0f)

  // Le Chatelier equilibrium yield
  val equilibriumYield = run {
    var base = 65.0f
    if (reactionPreset.isExothermic) {
      base += (350f - temperatureKelvin) * 0.12f
    } else {
      base += (temperatureKelvin - 298f) * 0.15f
    }
    if (reactionPreset == ReactionPreset.HABER_BOSCH || reactionPreset == ReactionPreset.NO2_DIMERIZATION) {
      base += (pressureAtm - 1.0f) * 1.6f
    }
    base.coerceIn(5.0f, 98.5f)
  }

  // Thermal jacket glow color
  val jacketColor by animateColorAsState(
    targetValue = when {
      temperatureKelvin < 260f -> Color(0xFF38BDF8) // Cryogenic Cyan
      temperatureKelvin < 370f -> Color(0xFF10B981) // Ambient Teal-Green
      temperatureKelvin < 550f -> Color(0xFFF59E0B) // Heated Amber
      else -> Color(0xFFEF4444) // High Heat Crimson
    },
    animationSpec = tween(400, easing = FastOutSlowInEasing),
    label = "jacket_glow_color"
  )

  Card(
    modifier = modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(16.dp))
      .border(1.dp, BorderLight, RoundedCornerShape(16.dp))
      .testTag("experiment_visualizer"),
    colors = CardDefaults.cardColors(containerColor = Color.White),
    elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(16.dp)
    ) {
      // -------------------------------------------------------------
      // 1. VISUALIZER HEADER & TELEMETRY SUMMARY
      // -------------------------------------------------------------
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
              .size(36.dp)
              .clip(CircleShape)
              .background(Navy900)
          ) {
            Icon(
              imageVector = Icons.Default.Science,
              contentDescription = "Experiment Visualizer",
              tint = Teal500,
              modifier = Modifier.size(20.dp)
            )
          }
          Spacer(modifier = Modifier.width(10.dp))
          Column {
            Text(
              text = "EXPERIMENT VISUALIZER",
              style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.Bold,
                color = Navy900,
                letterSpacing = 0.5.sp
              )
            )
            Text(
              text = "${reactionPreset.displayName} • ${reactionPreset.equation}",
              style = MaterialTheme.typography.bodySmall.copy(
                color = Color(0xFF64748B),
                fontSize = 11.sp
              )
            )
          }
        }

        // Live Rate & Yield Chip (Or Safety Alert Indicator)
        Surface(
          color = when {
            activeHazard != null && activeHazard.severity == com.example.engine.SafetySeverity.BLOCKED -> Color(0xFFFEE2E2)
            activeHazard != null -> Color(0xFFFEF3C7)
            else -> Color(0xFFF0FDF4)
          },
          shape = RoundedCornerShape(20.dp),
          border = androidx.compose.foundation.BorderStroke(
            1.dp,
            when {
              activeHazard != null && activeHazard.severity == com.example.engine.SafetySeverity.BLOCKED -> Color(0xFFF87171)
              activeHazard != null -> Color(0xFFFCD34D)
              else -> Color(0xFF86EFAC)
            }
          )
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically
          ) {
            Box(
              modifier = Modifier
                .size(7.dp)
                .clip(CircleShape)
                .background(
                  when {
                    activeHazard != null && activeHazard.severity == com.example.engine.SafetySeverity.BLOCKED -> Color(0xFFDC2626)
                    activeHazard != null -> Color(0xFFD97706)
                    isRunning -> Color(0xFF16A34A)
                    else -> Color(0xFF94A3B8)
                  }
                )
            )
            Spacer(modifier = Modifier.width(5.dp))
            Text(
              text = when {
                activeHazard != null -> "HAZARD: ${activeHazard.parameterName.uppercase()}"
                isRunning -> "REACTION ACTIVE"
                else -> "EQUILIBRIUM"
              },
              style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.Bold,
                color = when {
                  activeHazard != null && activeHazard.severity == com.example.engine.SafetySeverity.BLOCKED -> Color(0xFFB91C1C)
                  activeHazard != null -> Color(0xFFB45309)
                  isRunning -> Color(0xFF15803D)
                  else -> Color(0xFF475569)
                },
                fontSize = 9.5.sp
              )
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(12.dp))

      // -------------------------------------------------------------
      // 2. MODE SELECTOR TABS
      // -------------------------------------------------------------
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .clip(RoundedCornerShape(10.dp))
          .background(Color(0xFFF1F5F9))
          .padding(3.dp)
          .testTag("visualizer_mode_tabs"),
        horizontalArrangement = Arrangement.spacedBy(2.dp)
      ) {
        VisualizerMode.values().forEach { mode ->
          val isSelected = selectedMode == mode
          val tabTag = when (mode) {
            VisualizerMode.CHAMBER -> "visualizer_tab_chamber"
            VisualizerMode.ENERGY_PROFILE -> "visualizer_tab_energy"
            VisualizerMode.MAXWELL_BOLTZMANN -> "visualizer_tab_boltzmann"
            VisualizerMode.KINETICS_PLOT -> "visualizer_tab_kinetics"
          }

          Box(
            modifier = Modifier
              .weight(1f)
              .height(44.dp)
              .clip(RoundedCornerShape(8.dp))
              .background(if (isSelected) Navy900 else Color.Transparent)
              .clickable { selectedMode = mode }
              .padding(horizontal = 4.dp),
            contentAlignment = Alignment.Center
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.Center
            ) {
              Icon(
                imageVector = mode.icon,
                contentDescription = null,
                tint = if (isSelected) Teal500 else Color(0xFF64748B),
                modifier = Modifier.size(14.dp)
              )
              Spacer(modifier = Modifier.width(4.dp))
              Text(
                text = mode.shortTitle,
                style = MaterialTheme.typography.labelSmall.copy(
                  fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                  color = if (isSelected) Color.White else Color(0xFF475569),
                  fontSize = 10.sp
                ),
                maxLines = 1
              )
            }
          }
        }
      }

      Spacer(modifier = Modifier.height(10.dp))

      // -------------------------------------------------------------
      // 3. MAIN CANVAS RENDER CONTAINER
      // -------------------------------------------------------------
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .height(260.dp)
          .clip(RoundedCornerShape(14.dp))
          .background(Color(0xFF0F172A))
          .border(1.dp, Color(0xFF1E293B), RoundedCornerShape(14.dp))
          .testTag("reactor_canvas")
      ) {
        when (selectedMode) {
          VisualizerMode.CHAMBER -> {
            ChamberCanvas(
              temperatureK = temperatureKelvin,
              pressureAtm = pressureAtm,
              catalystConcentration = catalystConcentration,
              catalystType = catalystType,
              reactionPreset = reactionPreset,
              isRunning = isRunning,
              progressPercent = progressPercent,
              animClock = animClock,
              jacketColor = jacketColor,
              velocityFactor = velocityFactor
            )
          }
          VisualizerMode.ENERGY_PROFILE -> {
            EnergyCoordinateCanvas(
              reactionPreset = reactionPreset,
              baseEaKj = reactionPreset.baseEaKj,
              effectiveEaKj = effectiveEaKj,
              catalystType = catalystType,
              progressPercent = progressPercent,
              isRunning = isRunning,
              animClock = animClock
            )
          }
          VisualizerMode.MAXWELL_BOLTZMANN -> {
            MaxwellBoltzmannCanvas(
              temperatureK = temperatureKelvin,
              effectiveEaKj = effectiveEaKj,
              reactiveFractionPercent = reactiveFractionPercent,
              animClock = animClock
            )
          }
          VisualizerMode.KINETICS_PLOT -> {
            KineticsPlotCanvas(
              rateConstant = rateConstant,
              equilibriumYield = equilibriumYield,
              progressPercent = progressPercent,
              reactionPreset = reactionPreset,
              animClock = animClock
            )
          }
        }

        // Overlay Badge indicating current physical model
        Surface(
          color = Color(0xCC000000),
          shape = RoundedCornerShape(6.dp),
          modifier = Modifier
            .align(Alignment.TopEnd)
            .padding(10.dp)
        ) {
          Text(
            text = when (selectedMode) {
              VisualizerMode.CHAMBER -> "P = ${String.format(Locale.US, "%.1f", pressureAtm)} atm • T = ${temperatureKelvin.toInt()} K"
              VisualizerMode.ENERGY_PROFILE -> "Ea = ${String.format(Locale.US, "%.1f", effectiveEaKj)} kJ/mol"
              VisualizerMode.MAXWELL_BOLTZMANN -> "Reactive Fraction: ${String.format(Locale.US, "%.2f", reactiveFractionPercent)}%"
              VisualizerMode.KINETICS_PLOT -> "Equilibrium Yield: ${String.format(Locale.US, "%.1f", equilibriumYield)}%"
            },
            style = MaterialTheme.typography.labelSmall.copy(
              color = Teal500,
              fontFamily = FontFamily.Monospace,
              fontSize = 9.sp,
              fontWeight = FontWeight.Bold
            ),
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
          )
        }
      }

      Spacer(modifier = Modifier.height(10.dp))

      // -------------------------------------------------------------
      // 4. REAL-TIME PHYSICAL TELEMETRY BAR
      // -------------------------------------------------------------
      Surface(
        color = Color(0xFFF8FAFC),
        shape = RoundedCornerShape(10.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, BorderLight),
        modifier = Modifier
          .fillMaxWidth()
          .testTag("visualizer_telemetry_bar")
      ) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 8.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          VisualizerTelemetryItem(
            label = "RMS VELOCITY",
            value = String.format(Locale.US, "%.1f v₀", velocityFactor),
            sub = "v ∝ √T"
          )
          VisualizerTelemetryItem(
            label = "COLLISION FREQ",
            value = String.format(Locale.US, "%.1fx", collisionFreqFactor),
            sub = "Z ∝ P·√T"
          )
          VisualizerTelemetryItem(
            label = "MEAN FREE PATH",
            value = String.format(Locale.US, "%.2f λ₀", meanFreePathRel),
            sub = "λ ∝ T/P"
          )
          VisualizerTelemetryItem(
            label = "RATE CONSTANT",
            value = String.format(Locale.US, "%.2f s⁻¹", rateConstant),
            sub = "k = A·e^(-Ea/RT)"
          )
        }
      }
    }
  }
}

// -----------------------------------------------------------------------------
// CANVAS 1: REACTION CHAMBER (LIVE REACTOR VESSEL)
// -----------------------------------------------------------------------------
@Composable
private fun ChamberCanvas(
  temperatureK: Float,
  pressureAtm: Float,
  catalystConcentration: Float,
  catalystType: CatalystType,
  reactionPreset: ReactionPreset,
  isRunning: Boolean,
  progressPercent: Float,
  animClock: Float,
  jacketColor: Color,
  velocityFactor: Float
) {
  // Color calculation based on reaction preset & Le Chatelier shift
  val fluidColor = remember(reactionPreset, temperatureK, pressureAtm, progressPercent) {
    when (reactionPreset) {
      ReactionPreset.NO2_DIMERIZATION -> {
        // NO2 is dark reddish-brown; N2O4 is colorless.
        // High temp or low pressure increases NO2 (brown).
        // High pressure or low temp increases N2O4 (clear).
        val no2Fraction = ((temperatureK - 273f) / 400f * 0.7f + (10f / (pressureAtm + 2f)) * 0.3f)
          .coerceIn(0.05f, 0.95f)
        Color(
          red = (0.55f * no2Fraction + 0.1f).coerceIn(0.1f, 0.85f),
          green = (0.22f * no2Fraction + 0.1f).coerceIn(0.05f, 0.5f),
          blue = (0.12f * no2Fraction + 0.15f).coerceIn(0.05f, 0.4f),
          alpha = (0.35f + no2Fraction * 0.5f).coerceIn(0.3f, 0.85f)
        )
      }
      ReactionPreset.PEROXIDE_DECOMPOSITION -> {
        // Clear aqueous solution turning more effervescent
        Color(0x5506B6D4)
      }
      ReactionPreset.HABER_BOSCH -> {
        // High pressure ammonia gas mist
        val mistAlpha = (pressureAtm / 50f * 0.5f + 0.25f).coerceIn(0.2f, 0.75f)
        Color(0x38BDF8).copy(alpha = mistAlpha)
      }
      ReactionPreset.ESTERIFICATION -> {
        // Organic phase transition
        Color(0x55A855F7)
      }
    }
  }

  Canvas(modifier = Modifier.fillMaxSize()) {
    val canvasW = size.width
    val canvasH = size.height

    // Chamber bounds inside canvas
    val chamberLeft = canvasW * 0.14f
    val chamberRight = canvasW * 0.86f
    val chamberWidth = chamberRight - chamberLeft
    val chamberBottom = canvasH * 0.88f

    // Piston height: higher pressure compresses the piston downward
    // Pressure range: 0.1 to 50 atm -> piston moves from 0.12h to 0.45h
    val pistonCompressionFraction = ((pressureAtm - 0.1f) / 49.9f).coerceIn(0f, 1f)
    val chamberTop = canvasH * (0.16f + pistonCompressionFraction * 0.26f)
    val chamberHeight = chamberBottom - chamberTop

    // 1. Draw Thermal Jacket (glowing outer thermal layer)
    val jacketPadding = 12f
    drawRoundRect(
      brush = Brush.verticalGradient(
        colors = listOf(jacketColor.copy(alpha = 0.8f), jacketColor.copy(alpha = 0.3f))
      ),
      topLeft = Offset(chamberLeft - jacketPadding, chamberTop - 6f),
      size = Size(chamberWidth + (jacketPadding * 2f), chamberHeight + jacketPadding + 6f),
      cornerRadius = CornerRadius(14f, 14f),
      style = Stroke(width = 6f)
    )

    // Jacket cooling/heating coils (horizontal rib lines)
    val coilSpacing = 26f
    var coilY = chamberTop + 10f
    while (coilY < chamberBottom - 10f) {
      drawLine(
        color = jacketColor.copy(alpha = 0.4f),
        start = Offset(chamberLeft - jacketPadding - 4f, coilY),
        end = Offset(chamberLeft, coilY),
        strokeWidth = 3f,
        cap = StrokeCap.Round
      )
      drawLine(
        color = jacketColor.copy(alpha = 0.4f),
        start = Offset(chamberRight, coilY),
        end = Offset(chamberRight + jacketPadding + 4f, coilY),
        strokeWidth = 3f,
        cap = StrokeCap.Round
      )
      coilY += coilSpacing
    }

    // 2. Chamber Vessel Glass / Stainless Wall
    drawRoundRect(
      color = Color(0xFF1E293B),
      topLeft = Offset(chamberLeft, chamberTop),
      size = Size(chamberWidth, chamberHeight),
      cornerRadius = CornerRadius(10f, 10f),
      style = Stroke(width = 3.5f)
    )

    // 3. Fluid / Gas Reaction Medium Inside Chamber
    drawRoundRect(
      brush = Brush.verticalGradient(
        colors = listOf(fluidColor.copy(alpha = 0.25f), fluidColor)
      ),
      topLeft = Offset(chamberLeft + 2f, chamberTop + 2f),
      size = Size(chamberWidth - 4f, chamberHeight - 4f),
      cornerRadius = CornerRadius(8f, 8f)
    )

    // 4. Moving Pressure Piston Head
    val pistonHeight = 16f
    // Piston shaft
    drawRect(
      color = Color(0xFF94A3B8),
      topLeft = Offset((canvasW / 2f) - 8f, 10f),
      size = Size(16f, chamberTop - 10f)
    )
    // Piston cylinder plate
    drawRoundRect(
      color = Color(0xFFCBD5E1),
      topLeft = Offset(chamberLeft + 3f, chamberTop - pistonHeight),
      size = Size(chamberWidth - 6f, pistonHeight),
      cornerRadius = CornerRadius(4f, 4f)
    )
    // Piston seal rubber gasket
    drawRect(
      color = Color(0xFF475569),
      topLeft = Offset(chamberLeft + 4f, chamberTop - 4f),
      size = Size(chamberWidth - 8f, 4f)
    )

    // 5. Catalyst Bed at the bottom of the vessel
    val catalystBedH = 22f
    val catalystBedTop = chamberBottom - catalystBedH
    drawRect(
      brush = Brush.verticalGradient(
        colors = listOf(Color(0xFF334155), Color(0xFF1E293B))
      ),
      topLeft = Offset(chamberLeft + 4f, catalystBedTop),
      size = Size(chamberWidth - 8f, catalystBedH)
    )

    // Porous Catalyst Honeycomb / Active Sites
    val siteCount = (14 + (catalystConcentration * 16).toInt()).coerceIn(10, 36)
    val siteSpacing = (chamberWidth - 20f) / siteCount
    for (i in 0 until siteCount) {
      val siteX = chamberLeft + 10f + i * siteSpacing
      val siteY = catalystBedTop + (catalystBedH / 2f) + sin(animClock * 2f + i) * 3f
      val sitePulse = (sin(animClock * 3f + i) * 0.4f + 0.6f).coerceIn(0.2f, 1.0f)

      val catalystColor = when (catalystType) {
        CatalystType.PLATINUM -> Color(0xFFE2E8F0)
        CatalystType.MANGANESE_DIOXIDE -> Color(0xFFF59E0B)
        CatalystType.ACID_CATALYST -> Color(0xFFEF4444)
        CatalystType.ENZYME -> Color(0xFF10B981)
        CatalystType.NONE -> Color(0xFF64748B)
      }

      drawCircle(
        color = catalystColor.copy(alpha = if (catalystType == CatalystType.NONE) 0.2f else sitePulse),
        radius = if (catalystType == CatalystType.NONE) 2f else 3.5f,
        center = Offset(siteX, siteY)
      )
    }

    // 6. Dynamic Bubbles / Effervescence (Peroxide decomposition or active bubbling)
    if (isRunning || reactionPreset == ReactionPreset.PEROXIDE_DECOMPOSITION) {
      val bubbleCount = (12 + (progressPercent * 0.25f).toInt()).coerceIn(8, 28)
      for (b in 0 until bubbleCount) {
        val seed = (b * 47).toFloat()
        val bubbleProgress = ((animClock * 1.5f + (b * 0.35f)) % 1f)
        val bubbleY = catalystBedTop - (bubbleProgress * (chamberHeight - catalystBedH - 10f))
        val bubbleX = chamberLeft + 20f + ((seed * 19f) % (chamberWidth - 40f)) + sin(animClock * 3f + b) * 5f
        val bubbleRadius = 2.5f + (b % 4) * 1.2f

        drawCircle(
          color = Color.White.copy(alpha = (1f - bubbleProgress) * 0.75f),
          radius = bubbleRadius,
          center = Offset(bubbleX, bubbleY),
          style = Stroke(width = 1.5f)
        )
      }
    }

    // 7. Dynamic Gas Molecule Particles moving at velocity v ∝ sqrt(T)
    val particleCount = (16 + (pressureAtm * 1.4f).toInt()).coerceIn(12, 50)
    val productFraction = (progressPercent / 100f).coerceIn(0f, 1f)

    for (p in 0 until particleCount) {
      val seedX = ((p * 73) % 100) / 100f
      val seedY = ((p * 41) % 100) / 100f

      // Orbit / bounce simulation based on temperature speed
      val speedScale = velocityFactor * 0.8f
      val px = chamberLeft + 15f + ((seedX * (chamberWidth - 30f) + cos(animClock * speedScale + p) * 20f) % (chamberWidth - 30f))
      val py = chamberTop + 15f + ((seedY * (chamberHeight - catalystBedH - 30f) + sin(animClock * speedScale + p * 1.3f) * 20f) % (chamberHeight - catalystBedH - 30f))

      val isProductParticle = p < (particleCount * productFraction).toInt()
      val particleColor = if (isProductParticle) {
        Color(0xFF38BDF8) // Product C (cyan)
      } else if (p % 2 == 0) {
        Color(0xFFF43F5E) // Reactant A (rose)
      } else {
        Color(0xFFFBBF24) // Reactant B (amber)
      }

      // Draw particle core
      drawCircle(
        color = particleColor,
        radius = if (isProductParticle) 4.5f else 3.8f,
        center = Offset(px, py)
      )

      // Velocity trace tail
      val tailVx = -cos(animClock * speedScale + p) * 6f * velocityFactor
      val tailVy = -sin(animClock * speedScale + p * 1.3f) * 6f * velocityFactor
      drawLine(
        color = particleColor.copy(alpha = 0.4f),
        start = Offset(px, py),
        end = Offset(px + tailVx, py + tailVy),
        strokeWidth = 2f,
        cap = StrokeCap.Round
      )
    }

    // 8. Bottom Catalyst Grid Label
    drawRect(
      color = Color(0xFF0F172A),
      topLeft = Offset(chamberLeft, chamberBottom),
      size = Size(chamberWidth, 8f)
    )
  }
}

// -----------------------------------------------------------------------------
// CANVAS 2: ENERGY COORDINATE DIAGRAM (Ea PROFILE)
// -----------------------------------------------------------------------------
@Composable
private fun EnergyCoordinateCanvas(
  reactionPreset: ReactionPreset,
  baseEaKj: Float,
  effectiveEaKj: Float,
  catalystType: CatalystType,
  progressPercent: Float,
  isRunning: Boolean,
  animClock: Float
) {
  Canvas(modifier = Modifier.fillMaxSize()) {
    val canvasW = size.width
    val canvasH = size.height

    val marginL = canvasW * 0.12f
    val marginR = canvasW * 0.90f
    val marginT = canvasH * 0.16f
    val marginB = canvasH * 0.82f
    val plotW = marginR - marginL
    val plotH = marginB - marginT

    // 1. Axes lines
    // Y-axis (Potential Energy E)
    drawLine(
      color = Color(0xFF475569),
      start = Offset(marginL, marginT - 10f),
      end = Offset(marginL, marginB),
      strokeWidth = 2.5f
    )
    // X-axis (Reaction Coordinate)
    drawLine(
      color = Color(0xFF475569),
      start = Offset(marginL, marginB),
      end = Offset(marginR + 10f, marginB),
      strokeWidth = 2.5f
    )

    // Axis Arrow Heads
    val arrowPathY = Path().apply {
      moveTo(marginL - 4f, marginT - 6f)
      lineTo(marginL + 4f, marginT - 6f)
      lineTo(marginL, marginT - 14f)
      close()
    }
    drawPath(arrowPathY, Color(0xFF94A3B8))

    val arrowPathX = Path().apply {
      moveTo(marginR + 6f, marginB - 4f)
      lineTo(marginR + 6f, marginB + 4f)
      lineTo(marginR + 14f, marginB)
      close()
    }
    drawPath(arrowPathX, Color(0xFF94A3B8))

    // 2. Reactant Ground State Level
    val reactantY = marginB - (plotH * 0.35f)
    val reactantXEnd = marginL + (plotW * 0.22f)
    drawLine(
      color = Color(0xFFF43F5E),
      start = Offset(marginL, reactantY),
      end = Offset(reactantXEnd, reactantY),
      strokeWidth = 3f
    )

    // 3. Product Ground State Level (based on deltaH exothermic vs endothermic)
    val productDeltaHOffset = if (reactionPreset.isExothermic) (plotH * 0.18f) else (-plotH * 0.14f)
    val productY = reactantY + productDeltaHOffset
    val productXStart = marginL + (plotW * 0.78f)
    drawLine(
      color = Color(0xFF38BDF8),
      start = Offset(productXStart, productY),
      end = Offset(marginR, productY),
      strokeWidth = 3f
    )

    // 4. Uncatalyzed Reaction Path (Dashed Rose Curve)
    val uncatalyzedPeakH = (baseEaKj / 180f * plotH * 0.55f).coerceIn(40f, plotH * 0.65f)
    val uncatalyzedPeakY = reactantY - uncatalyzedPeakH
    val peakX = marginL + (plotW * 0.50f)

    val uncatalyzedPath = Path().apply {
      moveTo(reactantXEnd, reactantY)
      cubicTo(
        marginL + (plotW * 0.35f), reactantY,
        peakX - 30f, uncatalyzedPeakY,
        peakX, uncatalyzedPeakY
      )
      cubicTo(
        peakX + 30f, uncatalyzedPeakY,
        marginL + (plotW * 0.65f), productY,
        productXStart, productY
      )
    }
    drawPath(
      path = uncatalyzedPath,
      color = Color(0xFFF43F5E).copy(alpha = 0.55f),
      style = Stroke(
        width = 2.5f,
        pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f))
      )
    )

    // 5. Catalyzed Reaction Path (Lowered Barrier Curve - Teal)
    val catalyzedPeakH = (effectiveEaKj / 180f * plotH * 0.55f).coerceIn(20f, uncatalyzedPeakH)
    val catalyzedPeakY = reactantY - catalyzedPeakH

    val catalyzedPath = Path().apply {
      moveTo(reactantXEnd, reactantY)
      cubicTo(
        marginL + (plotW * 0.35f), reactantY,
        peakX - 30f, catalyzedPeakY,
        peakX, catalyzedPeakY
      )
      cubicTo(
        peakX + 30f, catalyzedPeakY,
        marginL + (plotW * 0.65f), productY,
        productXStart, productY
      )
    }

    // Shaded gradient under catalyzed curve
    val fillPath = Path().apply {
      addPath(catalyzedPath)
      lineTo(productXStart, marginB)
      lineTo(reactantXEnd, marginB)
      close()
    }
    drawPath(
      path = fillPath,
      brush = Brush.verticalGradient(
        colors = listOf(Teal500.copy(alpha = 0.25f), Color.Transparent),
        startY = catalyzedPeakY,
        endY = marginB
      )
    )

    // Solid Catalyzed Pathway Stroke
    drawPath(
      path = catalyzedPath,
      color = Teal500,
      style = Stroke(width = 3.5f)
    )

    // 6. Activation Energy Dimension Bar (Ea)
    val dimX = peakX + 24f
    drawLine(
      color = Color(0xFFFBBF24),
      start = Offset(dimX, reactantY),
      end = Offset(dimX, catalyzedPeakY),
      strokeWidth = 2f
    )
    // T-ends
    drawLine(color = Color(0xFFFBBF24), start = Offset(dimX - 5f, reactantY), end = Offset(dimX + 5f, reactantY), strokeWidth = 2f)
    drawLine(color = Color(0xFFFBBF24), start = Offset(dimX - 5f, catalyzedPeakY), end = Offset(dimX + 5f, catalyzedPeakY), strokeWidth = 2f)

    // 7. Enthalpy Delta H dimension line
    val deltaHX = marginR - 12f
    drawLine(
      color = Color(0xFF818CF8),
      start = Offset(deltaHX, reactantY),
      end = Offset(deltaHX, productY),
      strokeWidth = 2f
    )
    drawLine(color = Color(0xFF818CF8), start = Offset(deltaHX - 4f, reactantY), end = Offset(deltaHX + 4f, reactantY), strokeWidth = 2f)
    drawLine(color = Color(0xFF818CF8), start = Offset(deltaHX - 4f, productY), end = Offset(deltaHX + 4f, productY), strokeWidth = 2f)

    // 8. Progress packet marker traveling along the curve
    val progressT = if (isRunning) {
      ((animClock / (2f * PI.toFloat()))).coerceIn(0f, 1f)
    } else {
      (progressPercent / 100f).coerceIn(0f, 1f)
    }
    val packetX = reactantXEnd + (productXStart - reactantXEnd) * progressT
    // Approximate cubic Bezier Y
    val u = 1f - progressT
    val packetY = (u.pow(3) * reactantY) +
      (3 * u.pow(2) * progressT * catalyzedPeakY) +
      (3 * u * progressT.pow(2) * catalyzedPeakY) +
      (progressT.pow(3) * productY)

    // Glowing packet
    drawCircle(
      color = Color(0xFF38BDF8).copy(alpha = 0.35f),
      radius = 11f,
      center = Offset(packetX, packetY)
    )
    drawCircle(
      color = Color.White,
      radius = 5.5f,
      center = Offset(packetX, packetY)
    )
  }
}

// -----------------------------------------------------------------------------
// CANVAS 3: MAXWELL-BOLTZMANN SPEED DISTRIBUTION
// -----------------------------------------------------------------------------
@Composable
private fun MaxwellBoltzmannCanvas(
  temperatureK: Float,
  effectiveEaKj: Float,
  reactiveFractionPercent: Float,
  animClock: Float
) {
  Canvas(modifier = Modifier.fillMaxSize()) {
    val canvasW = size.width
    val canvasH = size.height

    val marginL = canvasW * 0.12f
    val marginR = canvasW * 0.90f
    val marginT = canvasH * 0.16f
    val marginB = canvasH * 0.82f
    val plotW = marginR - marginL
    val plotH = marginB - marginT

    // 1. Axes
    drawLine(color = Color(0xFF475569), start = Offset(marginL, marginT - 10f), end = Offset(marginL, marginB), strokeWidth = 2.5f)
    drawLine(color = Color(0xFF475569), start = Offset(marginL, marginB), end = Offset(marginR + 10f, marginB), strokeWidth = 2.5f)

    // 2. Generate Maxwell-Boltzmann Curve: f(v) = C * v^2 * exp(-v^2 / (2 * v_mp^2))
    // Most probable speed v_mp scales with sqrt(T)
    val vMp = (plotW * 0.28f * sqrt(temperatureK / 300f)).coerceIn(plotW * 0.15f, plotW * 0.55f)
    val peakHeight = (plotH * 0.72f * (300f / temperatureK).pow(0.5f)).coerceIn(plotH * 0.35f, plotH * 0.85f)

    // Activation energy threshold line along the velocity axis
    val eaThresholdX = marginL + (plotW * 0.58f)

    val curvePath = Path()
    val shadedPath = Path()
    var isShadedStarted = false

    val steps = 80
    for (i in 0..steps) {
      val v = (i.toFloat() / steps) * plotW
      val normV = v / vMp
      val fv = (normV.pow(2) * exp(1f - normV.pow(2))) // peak at normV = 1
      val plotX = marginL + v
      val plotY = marginB - (fv * peakHeight)

      if (i == 0) {
        curvePath.moveTo(plotX, plotY)
      } else {
        curvePath.lineTo(plotX, plotY)
      }

      // Shaded area under the tail where E >= Ea
      if (plotX >= eaThresholdX) {
        if (!isShadedStarted) {
          shadedPath.moveTo(plotX, marginB)
          shadedPath.lineTo(plotX, plotY)
          isShadedStarted = true
        } else {
          shadedPath.lineTo(plotX, plotY)
        }
      }
    }

    if (isShadedStarted) {
      shadedPath.lineTo(marginL + plotW, marginB)
      shadedPath.close()

      // Draw highlighted shaded reactive area
      drawPath(
        path = shadedPath,
        brush = Brush.verticalGradient(
          colors = listOf(Color(0xFF10B981).copy(alpha = 0.5f), Color(0xFF10B981).copy(alpha = 0.15f)),
          startY = marginT,
          endY = marginB
        )
      )
    }

    // Draw Main Distribution Curve
    drawPath(
      path = curvePath,
      color = Color(0xFF38BDF8),
      style = Stroke(width = 3.5f)
    )

    // 3. Draw Activation Energy Barrier Threshold line
    drawLine(
      color = Color(0xFFEF4444),
      start = Offset(eaThresholdX, marginT),
      end = Offset(eaThresholdX, marginB),
      strokeWidth = 2.5f,
      pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f))
    )

    // Glowing threshold point at peak intersection
    drawCircle(
      color = Color(0xFFEF4444),
      radius = 4f,
      center = Offset(eaThresholdX, marginT + 10f)
    )
  }
}

// -----------------------------------------------------------------------------
// CANVAS 4: KINETICS CONCENTRATION-TIME CURVES
// -----------------------------------------------------------------------------
@Composable
private fun KineticsPlotCanvas(
  rateConstant: Float,
  equilibriumYield: Float,
  progressPercent: Float,
  reactionPreset: ReactionPreset,
  animClock: Float
) {
  Canvas(modifier = Modifier.fillMaxSize()) {
    val canvasW = size.width
    val canvasH = size.height

    val marginL = canvasW * 0.12f
    val marginR = canvasW * 0.90f
    val marginT = canvasH * 0.16f
    val marginB = canvasH * 0.82f
    val plotW = marginR - marginL
    val plotH = marginB - marginT

    // 1. Axes
    drawLine(color = Color(0xFF475569), start = Offset(marginL, marginT - 10f), end = Offset(marginL, marginB), strokeWidth = 2.5f)
    drawLine(color = Color(0xFF475569), start = Offset(marginL, marginB), end = Offset(marginR + 10f, marginB), strokeWidth = 2.5f)

    // 2. Reactant Decay Curve: [A](t) = [A]0 * exp(-k_eff * t)
    val reactantPath = Path()
    val productPath = Path()

    val kEff = (rateConstant * 0.08f).coerceIn(0.2f, 4.0f)
    val yieldFraction = (equilibriumYield / 100f).coerceIn(0.1f, 0.98f)

    val steps = 60
    for (i in 0..steps) {
      val tNorm = i.toFloat() / steps
      val concA = exp(-kEff * tNorm)
      val concP = (1f - exp(-kEff * tNorm)) * yieldFraction

      val px = marginL + (tNorm * plotW)
      val pyA = marginB - (concA * plotH * 0.85f)
      val pyP = marginB - (concP * plotH * 0.85f)

      if (i == 0) {
        reactantPath.moveTo(px, pyA)
        productPath.moveTo(px, pyP)
      } else {
        reactantPath.lineTo(px, pyA)
        productPath.lineTo(px, pyP)
      }
    }

    // Draw Reactant [A] Curve (Rose)
    drawPath(
      path = reactantPath,
      color = Color(0xFFF43F5E),
      style = Stroke(width = 3.5f)
    )

    // Draw Product [P] Curve (Teal/Cyan)
    drawPath(
      path = productPath,
      color = Teal500,
      style = Stroke(width = 3.5f)
    )

    // 3. Equilibrium Asymptote line for Product
    val eqY = marginB - (yieldFraction * plotH * 0.85f)
    drawLine(
      color = Color(0xFF94A3B8),
      start = Offset(marginL, eqY),
      end = Offset(marginR, eqY),
      strokeWidth = 1.5f,
      pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 6f))
    )

    // 4. Progress vertical line
    val currentProgressX = marginL + (progressPercent / 100f * plotW)
    drawLine(
      color = Color.White.copy(alpha = 0.8f),
      start = Offset(currentProgressX, marginT),
      end = Offset(currentProgressX, marginB),
      strokeWidth = 2f
    )
    drawCircle(
      color = Color.White,
      radius = 4f,
      center = Offset(currentProgressX, marginB)
    )
  }
}

@Composable
private fun VisualizerTelemetryItem(
  label: String,
  value: String,
  sub: String
) {
  Column(horizontalAlignment = Alignment.Start) {
    Text(
      text = label,
      style = MaterialTheme.typography.labelSmall.copy(
        fontSize = 8.5.sp,
        fontWeight = FontWeight.Bold,
        color = Color(0xFF64748B),
        letterSpacing = 0.5.sp
      )
    )
    Text(
      text = value,
      style = MaterialTheme.typography.bodySmall.copy(
        fontWeight = FontWeight.Bold,
        color = Navy900,
        fontFamily = FontFamily.Monospace,
        fontSize = 11.sp
      )
    )
    Text(
      text = sub,
      style = MaterialTheme.typography.bodySmall.copy(
        fontSize = 8.sp,
        color = Color(0xFF94A3B8)
      )
    )
  }
}
