package com.example.ui.components

import android.graphics.Paint
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.engine.model.ReactionVisualState
import com.example.engine.model.SubstancePhase
import com.example.ui.theme.analyticalColors
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.random.Random

/**
 * High-precision Canvas rendering of reaction states in a physical chemistry vessel.
 * Supports:
 * - Fluid meniscus wave physics and animated volume levels
 * - Dynamic color transitions and precipitate turbidity
 * - Rising effervescence gas bubble particles (Brownian motion)
 * - Solid precipitate crystal sedimentation on vessel base
 * - Thermal mantle glow and convection heat shimmers
 * - Hermetic gas pressure piston compression
 */
@Composable
fun GenericReactionChamberCanvas(
  visualState: ReactionVisualState,
  modifier: Modifier = Modifier
    .fillMaxWidth()
    .height(280.dp),
  isPistonVessel: Boolean = false
) {
  val analytical = MaterialTheme.analyticalColors

  // Continuous animation clock for fluid sloshing, effervescence bubbles, and thermal glow
  val infiniteTransition = rememberInfiniteTransition(label = "chamber_anim")
  val wavePhase by infiniteTransition.animateFloat(
    initialValue = 0f,
    targetValue = (2f * PI).toFloat(),
    animationSpec = infiniteRepeatable(
      animation = tween(durationMillis = 2400, easing = LinearEasing),
      repeatMode = RepeatMode.Restart
    ),
    label = "wave_phase"
  )

  val bubbleTicker by infiniteTransition.animateFloat(
    initialValue = 0f,
    targetValue = 1f,
    animationSpec = infiniteRepeatable(
      animation = tween(durationMillis = 1500, easing = LinearEasing),
      repeatMode = RepeatMode.Restart
    ),
    label = "bubble_ticker"
  )

  // Seeded bubble coordinates to prevent recreation on recomposition
  val bubbleSeeds = remember {
    List(24) { i ->
      Triple(
        Random(i * 31).nextFloat(), // normalized X (0.1f .. 0.9f)
        Random(i * 47).nextFloat(), // speed multiplier
        Random(i * 13).nextFloat() * 4f + 2f // radius dp
      )
    }
  }

  Box(
    modifier = modifier
      .clip(RoundedCornerShape(14.dp))
      .background(Color(0xFF0F172A)) // High-contrast analytical lab background
      .border(1.dp, analytical.cardBorder, RoundedCornerShape(14.dp))
      .testTag("generic_reaction_chamber_canvas_box")
  ) {
    Canvas(
      modifier = Modifier
        .fillMaxSize()
        .testTag("generic_reaction_chamber_canvas")
    ) {
      val w = size.width
      val h = size.height

      // 1. Draw Coordinate Grid & Background Measurement Lines
      drawAnalyticalGrid(w, h)

      // Vessel Dimensions (Centered in Canvas)
      val vesselWidth = w * 0.62f
      val vesselHeight = h * 0.72f
      val vesselLeft = (w - vesselWidth) / 2f
      val vesselTop = h * 0.14f
      val vesselBottom = vesselTop + vesselHeight

      // 2. Thermal Mantle / Heating Jacket Glow (if exothermic or heated)
      if (visualState.thermalGlowRatio > 0.05f) {
        val glowColor = if (visualState.temperatureKelvin > 373.15) {
          Color(0xFFEF4444) // Boiling red
        } else {
          Color(0xFFF59E0B) // Amber warmth
        }
        val mantleRadius = vesselWidth * 0.65f
        val mantleCenter = Offset(w / 2f, vesselBottom + 8.dp.toPx())

        drawCircle(
          brush = Brush.radialGradient(
            colors = listOf(
              glowColor.copy(alpha = 0.45f * visualState.thermalGlowRatio),
              glowColor.copy(alpha = 0.15f * visualState.thermalGlowRatio),
              Color.Transparent
            ),
            center = mantleCenter,
            radius = mantleRadius
          ),
          center = mantleCenter,
          radius = mantleRadius
        )
      }

      // 3. Fluid Volume & Meniscus Height
      val liquidFillHeight = vesselHeight * 0.58f
      val liquidTop = vesselBottom - liquidFillHeight

      // Render Fluid Path with Wave Meniscus
      val fluidPath = Path().apply {
        moveTo(vesselLeft + 4.dp.toPx(), vesselBottom - 6.dp.toPx())
        lineTo(vesselLeft + 4.dp.toPx(), liquidTop)

        // Wave surface across liquidTop
        val waveAmplitude = (3.dp.toPx() * (1f + visualState.effervescenceIntensity * 2f))
        val segments = 24
        val stepX = (vesselWidth - 8.dp.toPx()) / segments

        for (i in 0..segments) {
          val currentX = vesselLeft + 4.dp.toPx() + (i * stepX)
          val currentY = liquidTop + sin(wavePhase + (i * 0.45f)) * waveAmplitude
          lineTo(currentX, currentY)
        }

        lineTo(vesselLeft + vesselWidth - 4.dp.toPx(), vesselBottom - 6.dp.toPx())
        close()
      }

      // Fluid Color with Turbidity & Color Gradient
      val baseColor = visualState.solutionColor
      val liquidBrush = Brush.verticalGradient(
        colors = listOf(
          baseColor.copy(alpha = (0.55f + visualState.turbidity * 0.35f).coerceAtMost(0.95f)),
          baseColor.copy(alpha = (0.75f + visualState.turbidity * 0.2f).coerceAtMost(0.98f)),
          baseColor.copy(alpha = 0.9f)
        ),
        startY = liquidTop,
        endY = vesselBottom
      )
      drawPath(path = fluidPath, brush = liquidBrush)

      // Turbidity Haze Layer
      if (visualState.turbidity > 0.05f) {
        drawPath(
          path = fluidPath,
          color = visualState.precipitateColor.copy(alpha = visualState.turbidity * 0.45f)
        )
      }

      // 4. Precipitate Sediment Layer at Bottom of Vessel
      if (visualState.precipitateSedimentFraction > 0.02f) {
        val sedimentHeight = (vesselHeight * 0.18f * visualState.precipitateSedimentFraction)
          .coerceAtMost(liquidFillHeight * 0.5f)
        val sedimentTop = vesselBottom - sedimentHeight

        val sedimentPath = Path().apply {
          moveTo(vesselLeft + 5.dp.toPx(), vesselBottom - 4.dp.toPx())
          lineTo(vesselLeft + 5.dp.toPx(), sedimentTop)

          // Granular crystalline surface
          val granularSteps = 16
          val stepW = (vesselWidth - 10.dp.toPx()) / granularSteps
          for (i in 0..granularSteps) {
            val sx = vesselLeft + 5.dp.toPx() + (i * stepW)
            val sy = sedimentTop + sin(i * 1.2f) * 2.dp.toPx()
            lineTo(sx, sy)
          }

          lineTo(vesselLeft + vesselWidth - 5.dp.toPx(), vesselBottom - 4.dp.toPx())
          close()
        }

        drawPath(
          path = sedimentPath,
          color = visualState.precipitateColor.copy(alpha = 0.92f)
        )
        // Sediment border line
        drawPath(
          path = sedimentPath,
          color = visualState.precipitateColor.copy(alpha = 0.4f),
          style = Stroke(width = 1.5.dp.toPx())
        )
      }

      // 5. Rising Effervescence Gas Bubbles
      if (visualState.effervescenceIntensity > 0.01f || visualState.activePhases.contains(SubstancePhase.GAS)) {
        val bubbleCount = (bubbleSeeds.size * visualState.effervescenceIntensity).toInt().coerceAtLeast(3)

        for (i in 0 until bubbleCount) {
          val (seedX, seedSpeed, baseRadius) = bubbleSeeds[i]

          val bubbleProgress = (bubbleTicker * (0.8f + seedSpeed * 0.4f) + (i * 0.17f)) % 1f
          val bubbleY = vesselBottom - (liquidFillHeight * bubbleProgress)
          val wobble = sin(wavePhase * 2f + i) * 5.dp.toPx()
          val bubbleX = vesselLeft + 16.dp.toPx() + (seedX * (vesselWidth - 32.dp.toPx())) + wobble

          if (bubbleY >= liquidTop && bubbleY <= vesselBottom) {
            val alpha = if (bubbleProgress > 0.85f) (1f - bubbleProgress) / 0.15f else 0.85f
            val radius = (baseRadius.dp.toPx() * (0.6f + bubbleProgress * 0.6f))

            drawCircle(
              color = Color.White.copy(alpha = (alpha * 0.75f).coerceIn(0f, 1f)),
              radius = radius,
              center = Offset(bubbleX, bubbleY),
              style = Stroke(width = 1.2.dp.toPx())
            )
            // Bubble highlight dot
            drawCircle(
              color = Color.White.copy(alpha = (alpha * 0.9f).coerceIn(0f, 1f)),
              radius = radius * 0.35f,
              center = Offset(bubbleX - radius * 0.35f, bubbleY - radius * 0.35f)
            )
          }
        }
      }

      // 6. Glass Vessel Outline & Volume Graduations
      val glassColor = Color(0xFF94A3B8)
      val glassHighlight = Color(0xFFE2E8F0)

      // Vessel Outline
      drawRoundRect(
        color = glassColor.copy(alpha = 0.85f),
        topLeft = Offset(vesselLeft, vesselTop),
        size = Size(vesselWidth, vesselHeight),
        cornerRadius = CornerRadius(12.dp.toPx(), 12.dp.toPx()),
        style = Stroke(width = 3.dp.toPx())
      )

      // Glass specular reflection highlight
      drawLine(
        color = glassHighlight.copy(alpha = 0.35f),
        start = Offset(vesselLeft + 6.dp.toPx(), vesselTop + 12.dp.toPx()),
        end = Offset(vesselLeft + 6.dp.toPx(), vesselBottom - 14.dp.toPx()),
        strokeWidth = 2.dp.toPx(),
        cap = StrokeCap.Round
      )

      // Measurement Graduations on Glass
      val graduationSteps = 5
      val gradSpacing = (vesselHeight * 0.75f) / graduationSteps
      for (g in 1..graduationSteps) {
        val gy = vesselBottom - (g * gradSpacing)
        val isMajor = (g % 2 == 1)
        val markLength = if (isMajor) 14.dp.toPx() else 8.dp.toPx()

        drawLine(
          color = glassColor.copy(alpha = 0.6f),
          start = Offset(vesselLeft + vesselWidth - markLength, gy),
          end = Offset(vesselLeft + vesselWidth - 3.dp.toPx(), gy),
          strokeWidth = 1.2.dp.toPx()
        )
      }

      // 7. Hermetic Movable Piston (If pressure chamber mode active)
      if (isPistonVessel || visualState.activePhases.contains(SubstancePhase.GAS)) {
        val pistonY = vesselTop + (vesselHeight * (1f - visualState.pistonHeightNormalized))
          .coerceIn(8.dp.toPx(), liquidTop - 20.dp.toPx())

        // Piston Rod
        val rodWidth = 10.dp.toPx()
        drawRect(
          color = Color(0xFF64748B),
          topLeft = Offset(w / 2f - rodWidth / 2f, 0f),
          size = Size(rodWidth, pistonY)
        )

        // Piston Head
        drawRoundRect(
          color = Color(0xFF334155),
          topLeft = Offset(vesselLeft + 2.dp.toPx(), pistonY),
          size = Size(vesselWidth - 4.dp.toPx(), 16.dp.toPx()),
          cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
        )
        // Piston Head Seal Ring
        drawRoundRect(
          color = analytical.spectralCobalt,
          topLeft = Offset(vesselLeft + 4.dp.toPx(), pistonY + 4.dp.toPx()),
          size = Size(vesselWidth - 8.dp.toPx(), 8.dp.toPx()),
          cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx()),
          style = Stroke(width = 1.5.dp.toPx())
        )
      }

      // 8. Heads-Up Display (HUD) Telemetry Overlay on Canvas
      drawChamberHudOverlay(visualState, w, h, analytical)
    }
  }
}

/**
 * Draws coordinate grids and engineering tick marks.
 */
private fun DrawScope.drawAnalyticalGrid(w: Float, h: Float) {
  val gridColor = Color(0xFF1E293B)
  val step = 28.dp.toPx()

  var x = step
  while (x < w) {
    drawLine(color = gridColor, start = Offset(x, 0f), end = Offset(x, h), strokeWidth = 0.75f)
    x += step
  }

  var y = step
  while (y < h) {
    drawLine(color = gridColor, start = Offset(0f, y), end = Offset(w, y), strokeWidth = 0.75f)
    y += step
  }
}

/**
 * Draws on-canvas analytical telemetry labels and status gauges.
 */
private fun DrawScope.drawChamberHudOverlay(
  state: ReactionVisualState,
  w: Float,
  h: Float,
  analytical: com.example.ui.theme.ScienceLabAnalyticalColors
) {
  val paint = Paint().apply {
    isAntiAlias = true
    typeface = android.graphics.Typeface.MONOSPACE
  }

  // Top Left: Temperature & Pressure readout
  paint.color = analytical.spectralAmber.toArgb()
  paint.textSize = 10.dp.toPx()
  paint.isFakeBoldText = true

  val tempText = "T: ${String.format("%.1f", state.temperatureKelvin)} K (${String.format("%.1f", state.temperatureCelsius)} °C)"
  drawContext.canvas.nativeCanvas.drawText(tempText, 14.dp.toPx(), 20.dp.toPx(), paint)

  paint.color = analytical.spectralCobalt.toArgb()
  val pressureText = "P: ${String.format("%.2f", state.pressureAtm)} atm"
  drawContext.canvas.nativeCanvas.drawText(pressureText, 14.dp.toPx(), 34.dp.toPx(), paint)

  // Top Right: Conversion Extent Progress Badge
  val progressPercent = (state.progressFraction * 100f)
  val progressText = "${String.format("%.1f", progressPercent)}% CONVERTED"
  paint.color = if (progressPercent >= 99f) analytical.spectralEmerald.toArgb() else analytical.spectralCyan.toArgb()
  paint.textAlign = Paint.Align.RIGHT
  drawContext.canvas.nativeCanvas.drawText(progressText, w - 14.dp.toPx(), 20.dp.toPx(), paint)

  // Bottom Status or Observation Banner
  val statusText = state.status.name.replace("_", " ")
  paint.color = if (state.safetyAlert != null) analytical.spectralCrimson.toArgb() else Color(0xFF94A3B8).toArgb()
  paint.textAlign = Paint.Align.LEFT
  paint.textSize = 9.dp.toPx()
  drawContext.canvas.nativeCanvas.drawText("STATUS: $statusText", 14.dp.toPx(), h - 12.dp.toPx(), paint)

  if (state.safetyAlert != null) {
    paint.color = analytical.spectralCrimson.toArgb()
    paint.textAlign = Paint.Align.RIGHT
    drawContext.canvas.nativeCanvas.drawText("⚠️ ${state.safetyAlert}", w - 14.dp.toPx(), h - 12.dp.toPx(), paint)
  }
}
