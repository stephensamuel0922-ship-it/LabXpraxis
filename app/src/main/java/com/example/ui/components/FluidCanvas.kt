package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import com.example.data.model.VesselState
import com.example.data.model.VesselType

@Composable
fun FluidCanvas(
  vessel: VesselState,
  flameActive: Boolean = false,
  flamePower: Float = 0.8f,
  isSafetyFlame: Boolean = false,
  modifier: Modifier = Modifier
) {
  val transition = rememberInfiniteTransition(label = "fluid_sim")
  val wavePhase by transition.animateFloat(
    initialValue = 0f,
    targetValue = 6.28318f,
    animationSpec = infiniteRepeatable(
      animation = tween(2000, easing = LinearEasing),
      repeatMode = RepeatMode.Restart
    ),
    label = "wave"
  )
  val bubblePhase by transition.animateFloat(
    initialValue = 0f,
    targetValue = 1f,
    animationSpec = infiniteRepeatable(
      animation = tween(1400, easing = LinearEasing),
      repeatMode = RepeatMode.Restart
    ),
    label = "bubbles"
  )
  val flameFlicker by transition.animateFloat(
    initialValue = 0.9f,
    targetValue = 1.1f,
    animationSpec = infiniteRepeatable(
      animation = tween(180, easing = LinearEasing),
      repeatMode = RepeatMode.Reverse
    ),
    label = "flame"
  )

  Canvas(modifier = modifier.fillMaxSize()) {
    val canvasWidth = size.width
    val canvasHeight = size.height

    // 1. Draw Lab Bench surface & reflection gradient
    drawBenchBackground(canvasWidth, canvasHeight)

    // 2. Draw Bunsen Burner Flame if active underneath vessel
    if (flameActive) {
      drawBunsenFlame(
        centerX = canvasWidth * 0.5f,
        baseY = canvasHeight * 0.88f,
        power = flamePower,
        flicker = flameFlicker,
        isSafety = isSafetyFlame
      )
    }

    // 3. Draw Selected Glassware Vessel with Fluid Dynamics
    drawVesselWithFluid(
      vessel = vessel,
      canvasWidth = canvasWidth,
      canvasHeight = canvasHeight,
      wavePhase = wavePhase,
      bubblePhase = bubblePhase
    )
  }
}

private fun DrawScope.drawBenchBackground(width: Float, height: Float) {
  // Ceramic tiled lab bench back wall
  drawRect(
    brush = Brush.verticalGradient(
      colors = listOf(Color(0xFFF8FAFC), Color(0xFFE2E8F0)),
      startY = 0f,
      endY = height * 0.75f
    ),
    topLeft = Offset(0f, 0f),
    size = Size(width, height * 0.75f)
  )

  // Polished laboratory worktop bench
  drawRect(
    brush = Brush.verticalGradient(
      colors = listOf(Color(0xFFCBD5E1), Color(0xFF94A3B8)),
      startY = height * 0.75f,
      endY = height
    ),
    topLeft = Offset(0f, height * 0.75f),
    size = Size(width, height * 0.25f)
  )

  // Bench surface highlight line
  drawLine(
    color = Color(0xFFFFFFFF),
    start = Offset(0f, height * 0.75f),
    end = Offset(width, height * 0.75f),
    strokeWidth = 2f
  )
}

private fun DrawScope.drawBunsenFlame(
  centerX: Float,
  baseY: Float,
  power: Float,
  flicker: Float,
  isSafety: Boolean
) {
  val flameHeight = 75f * power * flicker
  val flameWidth = 26f * power

  // Flame glow aura
  drawCircle(
    brush = Brush.radialGradient(
      colors = if (isSafety)
        listOf(Color(0x40F59E0B), Color.Transparent)
      else
        listOf(Color(0x4038BDF8), Color.Transparent),
      center = Offset(centerX, baseY - flameHeight * 0.5f),
      radius = flameHeight * 0.9f
    ),
    radius = flameHeight * 0.9f,
    center = Offset(centerX, baseY - flameHeight * 0.5f)
  )

  // Outer flame cone
  val outerFlame = Path().apply {
    moveTo(centerX - flameWidth * 0.5f, baseY)
    quadraticBezierTo(
      centerX - flameWidth * 0.7f,
      baseY - flameHeight * 0.6f,
      centerX,
      baseY - flameHeight
    )
    quadraticBezierTo(
      centerX + flameWidth * 0.7f,
      baseY - flameHeight * 0.6f,
      centerX + flameWidth * 0.5f,
      baseY
    )
    close()
  }

  val outerColor = if (isSafety) Color(0xFFF59E0B) else Color(0xFF0284C7)
  drawPath(outerFlame, Brush.verticalGradient(listOf(Color(0xFF67E8F9), outerColor), startY = baseY - flameHeight, endY = baseY))

  // Inner oxidizing cone (intense cyan/white core)
  if (!isSafety) {
    val innerFlame = Path().apply {
      val innerH = flameHeight * 0.45f
      val innerW = flameWidth * 0.35f
      moveTo(centerX - innerW * 0.5f, baseY)
      quadraticBezierTo(centerX - innerW * 0.6f, baseY - innerH * 0.5f, centerX, baseY - innerH)
      quadraticBezierTo(centerX + innerW * 0.6f, baseY - innerH * 0.5f, centerX + innerW * 0.5f, baseY)
      close()
    }
    drawPath(innerFlame, Brush.verticalGradient(listOf(Color(0xFFE0F2FE), Color(0xFF00D1B2)), startY = baseY - flameHeight * 0.45f, endY = baseY))
  }

  // Metal Bunsen barrel collar
  drawRoundRect(
    color = Color(0xFF475569),
    topLeft = Offset(centerX - 10f, baseY),
    size = Size(20f, 25f),
    cornerRadius = CornerRadius(2f, 2f)
  )
}

private fun DrawScope.drawVesselWithFluid(
  vessel: VesselState,
  canvasWidth: Float,
  canvasHeight: Float,
  wavePhase: Float,
  bubblePhase: Float
) {
  val centerX = canvasWidth * 0.5f
  val benchTopY = canvasHeight * 0.75f

  val maxVol = vessel.type.maxVolumeMl
  val fillFraction = (vessel.currentVolumeMl / maxVol).toFloat().coerceIn(0.0f, 0.92f)

  when (vessel.type) {
    VesselType.CONICAL_FLASK -> {
      drawConicalFlask(centerX, benchTopY, fillFraction, vessel, wavePhase, bubblePhase)
    }
    VesselType.BEAKER -> {
      drawBeaker(centerX, benchTopY, fillFraction, vessel, wavePhase, bubblePhase)
    }
    VesselType.TEST_TUBE -> {
      drawTestTube(centerX, benchTopY, fillFraction, vessel, wavePhase, bubblePhase)
    }
    VesselType.BURETTE -> {
      drawBurette(centerX, benchTopY, fillFraction, vessel, wavePhase, bubblePhase)
    }
    VesselType.MEASURING_CYLINDER -> {
      drawGraduatedCylinder(centerX, benchTopY, fillFraction, vessel, wavePhase, bubblePhase)
    }
    VesselType.PETRI_DISH -> {
      drawPetriDish(centerX, benchTopY, fillFraction, vessel, wavePhase)
    }
    VesselType.ROUND_BOTTOM_FLASK -> {
      drawRoundBottomFlask(centerX, benchTopY, fillFraction, vessel, wavePhase, bubblePhase)
    }
  }
}

// 1. Conical (Erlenmeyer) Flask Renderer
private fun DrawScope.drawConicalFlask(
  centerX: Float,
  baseY: Float,
  fillFraction: Float,
  vessel: VesselState,
  wavePhase: Float,
  bubblePhase: Float
) {
  val flaskHeight = 220f
  val baseWidth = 160f
  val neckWidth = 44f
  val neckHeight = 55f

  val topY = baseY - flaskHeight
  val neckBottomY = topY + neckHeight

  // Soft glass contact shadow on bench
  drawOval(
    color = Color(0x330A1931),
    topLeft = Offset(centerX - baseWidth * 0.55f, baseY - 8f),
    size = Size(baseWidth * 1.1f, 16f)
  )

  // Fluid inside conical body
  if (fillFraction > 0.01f) {
    val fluidHeight = (flaskHeight - neckHeight) * fillFraction
    val fluidTopY = baseY - fluidHeight
    val fluidTopWidth = baseWidth - (baseWidth - neckWidth) * (fluidHeight / (flaskHeight - neckHeight))

    val fluidPath = Path().apply {
      moveTo(centerX - baseWidth * 0.48f, baseY - 4f)
      lineTo(centerX - fluidTopWidth * 0.48f, fluidTopY)

      // Dynamic surface meniscus & wave
      val waveOffset = if (vessel.magneticStirrerActive) {
        // Stirrer creates center vortex dip
        val vortexDepth = 18f * (vessel.stirrerRpm / 1000f).coerceIn(0.2f, 1.5f)
        quadraticBezierTo(centerX, fluidTopY + vortexDepth, centerX + fluidTopWidth * 0.48f, fluidTopY)
      } else {
        // Subtle capillary meniscus
        val waveAmplitude = 2.5f
        quadraticBezierTo(
          centerX,
          fluidTopY - (Math.sin(wavePhase.toDouble()).toFloat() * waveAmplitude),
          centerX + fluidTopWidth * 0.48f,
          fluidTopY
        )
      }

      lineTo(centerX + baseWidth * 0.48f, baseY - 4f)
      close()
    }

    // Liquid body
    drawPath(
      path = fluidPath,
      brush = Brush.verticalGradient(
        colors = listOf(vessel.currentColor.copy(alpha = 0.85f), vessel.currentColor.copy(alpha = 0.95f)),
        startY = fluidTopY,
        endY = baseY
      )
    )

    // Meniscus surface highlight line
    drawOval(
      color = Color(0x60FFFFFF),
      topLeft = Offset(centerX - fluidTopWidth * 0.46f, fluidTopY - 3f),
      size = Size(fluidTopWidth * 0.92f, 6f),
      style = Stroke(width = 1.5f)
    )

    // Effervescence bubbles / boiling steam
    if (vessel.isEffervescing || vessel.isBoiling) {
      drawFluidBubbles(centerX, fluidTopY, baseY, fluidTopWidth * 0.8f, bubblePhase)
    }

    // Precipitate settling at vessel bottom
    if (vessel.hasPrecipitate) {
      drawOval(
        color = vessel.precipitateColor.copy(alpha = 0.9f),
        topLeft = Offset(centerX - baseWidth * 0.42f, baseY - 12f),
        size = Size(baseWidth * 0.84f, 10f)
      )
    }
  }

  // Flask Glass Outline & Specular Rim
  val flaskOutline = Path().apply {
    moveTo(centerX - neckWidth * 0.5f, topY)
    lineTo(centerX - neckWidth * 0.5f, neckBottomY)
    lineTo(centerX - baseWidth * 0.5f, baseY - 6f)
    quadraticBezierTo(centerX - baseWidth * 0.5f, baseY, centerX - baseWidth * 0.4f, baseY)
    lineTo(centerX + baseWidth * 0.4f, baseY)
    quadraticBezierTo(centerX + baseWidth * 0.5f, baseY, centerX + baseWidth * 0.5f, baseY - 6f)
    lineTo(centerX + neckWidth * 0.5f, neckBottomY)
    lineTo(centerX + neckWidth * 0.5f, topY)
    close()
  }

  // Glass thickness stroke
  drawPath(
    path = flaskOutline,
    color = Color(0xCC94A3B8),
    style = Stroke(width = 2.5f)
  )

  // Rim lip ellipse
  drawOval(
    color = Color(0xFF64748B),
    topLeft = Offset(centerX - neckWidth * 0.55f, topY - 3f),
    size = Size(neckWidth * 1.1f, 6f),
    style = Stroke(width = 2f)
  )

  // Specular reflection highlight on left glass flank
  drawLine(
    brush = Brush.verticalGradient(
      colors = listOf(Color(0x80FFFFFF), Color(0x10FFFFFF)),
      startY = neckBottomY + 10f,
      endY = baseY - 20f
    ),
    start = Offset(centerX - neckWidth * 0.45f, neckBottomY + 10f),
    end = Offset(centerX - baseWidth * 0.44f, baseY - 15f),
    strokeWidth = 3f
  )
}

// 2. Beaker Renderer
private fun DrawScope.drawBeaker(
  centerX: Float,
  baseY: Float,
  fillFraction: Float,
  vessel: VesselState,
  wavePhase: Float,
  bubblePhase: Float
) {
  val beakerHeight = 180f
  val beakerWidth = 140f
  val topY = baseY - beakerHeight

  // Soft contact shadow
  drawOval(
    color = Color(0x330A1931),
    topLeft = Offset(centerX - beakerWidth * 0.55f, baseY - 6f),
    size = Size(beakerWidth * 1.1f, 14f)
  )

  // Fluid inside beaker
  if (fillFraction > 0.01f) {
    val fluidHeight = beakerHeight * fillFraction
    val fluidTopY = baseY - fluidHeight

    val fluidPath = Path().apply {
      moveTo(centerX - beakerWidth * 0.48f, baseY - 4f)
      lineTo(centerX - beakerWidth * 0.48f, fluidTopY)
      quadraticBezierTo(
        centerX,
        fluidTopY - (Math.sin(wavePhase.toDouble()).toFloat() * 2f),
        centerX + beakerWidth * 0.48f,
        fluidTopY
      )
      lineTo(centerX + beakerWidth * 0.48f, baseY - 4f)
      close()
    }

    drawPath(
      path = fluidPath,
      brush = Brush.verticalGradient(
        colors = listOf(vessel.currentColor.copy(alpha = 0.85f), vessel.currentColor.copy(alpha = 0.95f)),
        startY = fluidTopY,
        endY = baseY
      )
    )

    // Meniscus
    drawOval(
      color = Color(0x60FFFFFF),
      topLeft = Offset(centerX - beakerWidth * 0.46f, fluidTopY - 3f),
      size = Size(beakerWidth * 0.92f, 6f),
      style = Stroke(width = 1.5f)
    )

    if (vessel.isEffervescing || vessel.isBoiling) {
      drawFluidBubbles(centerX, fluidTopY, baseY, beakerWidth * 0.8f, bubblePhase)
    }

    if (vessel.hasPrecipitate) {
      drawOval(
        color = vessel.precipitateColor.copy(alpha = 0.9f),
        topLeft = Offset(centerX - beakerWidth * 0.44f, baseY - 10f),
        size = Size(beakerWidth * 0.88f, 8f)
      )
    }
  }

  // Beaker glass cylindrical body
  val beakerOutline = Path().apply {
    moveTo(centerX - beakerWidth * 0.5f - 8f, topY) // Spout lip
    lineTo(centerX - beakerWidth * 0.5f, topY + 6f)
    lineTo(centerX - beakerWidth * 0.5f, baseY - 6f)
    quadraticBezierTo(centerX - beakerWidth * 0.5f, baseY, centerX - beakerWidth * 0.45f, baseY)
    lineTo(centerX + beakerWidth * 0.45f, baseY)
    quadraticBezierTo(centerX + beakerWidth * 0.5f, baseY, centerX + beakerWidth * 0.5f, baseY - 6f)
    lineTo(centerX + beakerWidth * 0.5f, topY)
    close()
  }

  drawPath(
    path = beakerOutline,
    color = Color(0xCC94A3B8),
    style = Stroke(width = 2.5f)
  )

  // Graduated marks (50, 100, 150, 200 mL)
  for (i in 1..4) {
    val markY = baseY - (beakerHeight * 0.18f * i)
    drawLine(
      color = Color(0x88475569),
      start = Offset(centerX - beakerWidth * 0.48f, markY),
      end = Offset(centerX - beakerWidth * 0.35f, markY),
      strokeWidth = 1.5f
    )
  }

  // Specular reflection highlight
  drawLine(
    brush = Brush.verticalGradient(
      colors = listOf(Color(0x80FFFFFF), Color(0x10FFFFFF)),
      startY = topY + 15f,
      endY = baseY - 20f
    ),
    start = Offset(centerX - beakerWidth * 0.44f, topY + 15f),
    end = Offset(centerX - beakerWidth * 0.44f, baseY - 20f),
    strokeWidth = 3f
  )
}

// 3. Test Tube Renderer
private fun DrawScope.drawTestTube(
  centerX: Float,
  baseY: Float,
  fillFraction: Float,
  vessel: VesselState,
  wavePhase: Float,
  bubblePhase: Float
) {
  val tubeHeight = 210f
  val tubeWidth = 44f
  val topY = baseY - tubeHeight

  // Fluid
  if (fillFraction > 0.01f) {
    val fluidHeight = (tubeHeight - tubeWidth * 0.5f) * fillFraction
    val fluidTopY = baseY - tubeHeight * 0.1f - fluidHeight

    val fluidPath = Path().apply {
      moveTo(centerX - tubeWidth * 0.46f, baseY - tubeWidth * 0.5f)
      lineTo(centerX - tubeWidth * 0.46f, fluidTopY)
      quadraticBezierTo(centerX, fluidTopY - 2f, centerX + tubeWidth * 0.46f, fluidTopY)
      lineTo(centerX + tubeWidth * 0.46f, baseY - tubeWidth * 0.5f)
      quadraticBezierTo(centerX, baseY, centerX - tubeWidth * 0.46f, baseY - tubeWidth * 0.5f)
      close()
    }

    drawPath(
      path = fluidPath,
      color = vessel.currentColor.copy(alpha = 0.9f)
    )

    if (vessel.isEffervescing || vessel.isBoiling) {
      drawFluidBubbles(centerX, fluidTopY, baseY - 10f, tubeWidth * 0.7f, bubblePhase)
    }

    if (vessel.hasPrecipitate) {
      drawCircle(
        color = vessel.precipitateColor.copy(alpha = 0.95f),
        radius = tubeWidth * 0.35f,
        center = Offset(centerX, baseY - tubeWidth * 0.4f)
      )
    }
  }

  // Test tube U-bottom outline
  val tubePath = Path().apply {
    moveTo(centerX - tubeWidth * 0.5f, topY)
    lineTo(centerX - tubeWidth * 0.5f, baseY - tubeWidth * 0.5f)
    quadraticBezierTo(centerX, baseY, centerX + tubeWidth * 0.5f, baseY - tubeWidth * 0.5f)
    lineTo(centerX + tubeWidth * 0.5f, topY)
  }

  drawPath(tubePath, Color(0xCC94A3B8), style = Stroke(width = 2.5f))

  // Flanged rim lip
  drawOval(
    color = Color(0xFF64748B),
    topLeft = Offset(centerX - tubeWidth * 0.58f, topY - 3f),
    size = Size(tubeWidth * 1.16f, 6f),
    style = Stroke(width = 2f)
  )
}

// 4. Burette Renderer (for Titrations)
private fun DrawScope.drawBurette(
  centerX: Float,
  baseY: Float,
  fillFraction: Float,
  vessel: VesselState,
  wavePhase: Float,
  bubblePhase: Float
) {
  val buretteHeight = 240f
  val buretteWidth = 26f
  val topY = baseY - buretteHeight

  // Fluid column
  if (fillFraction > 0.01f) {
    val fluidHeight = buretteHeight * 0.75f * fillFraction
    val fluidTopY = baseY - 40f - fluidHeight

    drawRect(
      color = vessel.currentColor.copy(alpha = 0.85f),
      topLeft = Offset(centerX - buretteWidth * 0.42f, fluidTopY),
      size = Size(buretteWidth * 0.84f, fluidHeight)
    )
  }

  // Cylindrical glass column with stopcock tip
  val burettePath = Path().apply {
    moveTo(centerX - buretteWidth * 0.5f, topY)
    lineTo(centerX - buretteWidth * 0.5f, baseY - 40f)
    lineTo(centerX - 4f, baseY - 15f)
    lineTo(centerX - 3f, baseY)
    lineTo(centerX + 3f, baseY)
    lineTo(centerX + 4f, baseY - 15f)
    lineTo(centerX + buretteWidth * 0.5f, baseY - 40f)
    lineTo(centerX + buretteWidth * 0.5f, topY)
  }

  drawPath(burettePath, Color(0xCC94A3B8), style = Stroke(width = 2f))

  // Stopcock valve knob
  drawRoundRect(
    color = Color(0xFF0F766E),
    topLeft = Offset(centerX - 14f, baseY - 28f),
    size = Size(28f, 8f),
    cornerRadius = CornerRadius(2f, 2f)
  )
}

// 5. Graduated Cylinder Renderer
private fun DrawScope.drawGraduatedCylinder(
  centerX: Float,
  baseY: Float,
  fillFraction: Float,
  vessel: VesselState,
  wavePhase: Float,
  bubblePhase: Float
) {
  val cylinderHeight = 220f
  val cylinderWidth = 56f
  val topY = baseY - cylinderHeight

  // Broad hexagonal stable base
  drawRoundRect(
    color = Color(0xFF94A3B8),
    topLeft = Offset(centerX - cylinderWidth * 0.75f, baseY - 6f),
    size = Size(cylinderWidth * 1.5f, 8f),
    cornerRadius = CornerRadius(2f, 2f)
  )

  // Fluid column
  if (fillFraction > 0.01f) {
    val fluidHeight = (cylinderHeight - 15f) * fillFraction
    val fluidTopY = baseY - 6f - fluidHeight

    drawRect(
      brush = Brush.verticalGradient(
        colors = listOf(vessel.currentColor.copy(alpha = 0.85f), vessel.currentColor.copy(alpha = 0.95f)),
        startY = fluidTopY,
        endY = baseY
      ),
      topLeft = Offset(centerX - cylinderWidth * 0.46f, fluidTopY),
      size = Size(cylinderWidth * 0.92f, fluidHeight)
    )

    // Meniscus
    drawOval(
      color = Color(0x60FFFFFF),
      topLeft = Offset(centerX - cylinderWidth * 0.46f, fluidTopY - 2f),
      size = Size(cylinderWidth * 0.92f, 4f),
      style = Stroke(width = 1.5f)
    )
  }

  // Outline
  drawRect(
    color = Color(0xCC94A3B8),
    topLeft = Offset(centerX - cylinderWidth * 0.5f, topY),
    size = Size(cylinderWidth, cylinderHeight - 6f),
    style = Stroke(width = 2.5f)
  )

  // Calibrated tick lines (10 to 100 mL)
  for (i in 1..9) {
    val markY = baseY - 6f - (cylinderHeight * 0.09f * i)
    val tickWidth = if (i % 2 == 0) cylinderWidth * 0.35f else cylinderWidth * 0.2f
    drawLine(
      color = Color(0xFF475569),
      start = Offset(centerX - cylinderWidth * 0.46f, markY),
      end = Offset(centerX - cylinderWidth * 0.46f + tickWidth, markY),
      strokeWidth = 1.5f
    )
  }
}

// 6. Petri Dish Renderer
private fun DrawScope.drawPetriDish(
  centerX: Float,
  baseY: Float,
  fillFraction: Float,
  vessel: VesselState,
  wavePhase: Float
) {
  val dishWidth = 190f
  val dishHeight = 40f
  val topY = baseY - dishHeight

  // Agar layer inside
  drawOval(
    color = Color(0xFFFEF08A).copy(alpha = 0.8f), // nutrient agar amber
    topLeft = Offset(centerX - dishWidth * 0.46f, baseY - 22f),
    size = Size(dishWidth * 0.92f, 20f)
  )

  // Outer glass dish
  drawOval(
    color = Color(0xCC94A3B8),
    topLeft = Offset(centerX - dishWidth * 0.5f, topY),
    size = Size(dishWidth, dishHeight),
    style = Stroke(width = 2.5f)
  )
}

// 7. Round Bottom Flask Renderer (Distillation)
private fun DrawScope.drawRoundBottomFlask(
  centerX: Float,
  baseY: Float,
  fillFraction: Float,
  vessel: VesselState,
  wavePhase: Float,
  bubblePhase: Float
) {
  val bulbRadius = 65f
  val neckWidth = 32f
  val neckHeight = 60f
  val bulbCenterY = baseY - bulbRadius
  val topY = bulbCenterY - bulbRadius - neckHeight

  // Fluid inside spherical bulb
  if (fillFraction > 0.01f) {
    drawCircle(
      color = vessel.currentColor.copy(alpha = 0.9f),
      radius = bulbRadius * 0.95f * Math.sqrt(fillFraction.toDouble()).toFloat(),
      center = Offset(centerX, bulbCenterY)
    )

    if (vessel.isEffervescing || vessel.isBoiling) {
      drawFluidBubbles(centerX, bulbCenterY - bulbRadius * 0.7f, bulbCenterY + bulbRadius * 0.5f, bulbRadius * 1.2f, bubblePhase)
    }
  }

  // Spherical bulb outline
  drawCircle(
    color = Color(0xCC94A3B8),
    radius = bulbRadius,
    center = Offset(centerX, bulbCenterY),
    style = Stroke(width = 2.5f)
  )

  // Neck
  drawRect(
    color = Color(0xCC94A3B8),
    topLeft = Offset(centerX - neckWidth * 0.5f, topY),
    size = Size(neckWidth, neckHeight + 8f),
    style = Stroke(width = 2.5f)
  )
}

// Helper: Effervescent bubbles
private fun DrawScope.drawFluidBubbles(
  centerX: Float,
  topY: Float,
  bottomY: Float,
  width: Float,
  bubblePhase: Float
) {
  val bubbleCount = 7
  val columnHeight = bottomY - topY

  for (i in 0 until bubbleCount) {
    val xOffset = ((i * 47) % width.toInt()) - width * 0.5f
    val prog = ((bubblePhase + i * 0.14f) % 1.0f)
    val curY = bottomY - prog * columnHeight
    val radius = 2.5f + (i % 3) * 1.2f

    drawCircle(
      color = Color(0x88FFFFFF),
      radius = radius,
      center = Offset(centerX + xOffset, curY)
    )
    drawCircle(
      color = Color(0xCCFFFFFF),
      radius = radius * 0.4f,
      center = Offset(centerX + xOffset - radius * 0.3f, curY - radius * 0.3f)
    )
  }
}
