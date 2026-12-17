package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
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
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.engine.PendulumParams
import com.example.engine.PendulumState
import com.example.engine.PhysicsSimulationEngine
import com.example.engine.PhysicsTelemetry
import com.example.engine.SpringMassParams
import com.example.engine.SpringMassState
import com.example.engine.WaveformSample
import com.example.ui.viewmodel.TrailPoint
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin

private val CanvasBgTop = Color(0xFF071427)
private val CanvasBgBottom = Color(0xFF0B1E38)
private val GridLineColor = Color(0xFF173254)
private val CyanVector = Color(0xFF00E5FF)
private val EmeraldAccent = Color(0xFF10B981)
private val AmberAccent = Color(0xFFF59E0B)
private val RoseForce = Color(0xFFF43F5E)
private val SlateLabel = Color(0xFF94A3B8)

@Composable
fun PendulumSimulationCanvas(
  state: PendulumState,
  params: PendulumParams,
  trail: List<TrailPoint>,
  showVectors: Boolean,
  showTrail: Boolean,
  isDragging: Boolean,
  onDragStart: () -> Unit,
  onDragAngle: (Double) -> Unit,
  onDragEnd: () -> Unit,
  modifier: Modifier = Modifier
) {
  Surface(
    color = CanvasBgTop,
    border = BorderStroke(1.dp, Color(0xFF1E3A5F)),
    shape = RoundedCornerShape(16.dp),
    modifier = modifier
      .fillMaxWidth()
      .height(290.dp)
      .testTag("pendulum_simulation_canvas")
  ) {
    Box(modifier = Modifier.fillMaxSize()) {
      Canvas(
        modifier = Modifier
          .fillMaxSize()
          .pointerInput(Unit) {
            detectDragGestures(
              onDragStart = { offset ->
                onDragStart()
                val pivotX = size.width * 0.5f
                val pivotY = size.height * 0.14f
                val dx = offset.x - pivotX
                val dy = offset.y - pivotY
                val angle = atan2(dx.toDouble(), dy.toDouble())
                onDragAngle(angle)
              },
              onDragEnd = { onDragEnd() },
              onDragCancel = { onDragEnd() },
              onDrag = { change, _ ->
                change.consume()
                val pivotX = size.width * 0.5f
                val pivotY = size.height * 0.14f
                val dx = change.position.x - pivotX
                val dy = change.position.y - pivotY
                val angle = atan2(dx.toDouble(), dy.toDouble())
                onDragAngle(angle)
              }
            )
          }
      ) {
        drawBlueprintGrid()

        val pivot = Offset(size.width * 0.5f, size.height * 0.14f)
        // Map length [0.5m .. 3.0m] smoothly to visual rod length
        val minRodPx = size.height * 0.25f
        val maxRodPx = size.height * 0.68f
        val lengthFrac = ((params.lengthMeters - 0.5) / 2.5).toFloat().coerceIn(0f, 1f)
        val rodLengthPx = minRodPx + lengthFrac * (maxRodPx - minRodPx)

        // Structural ceiling beam & pivot mount
        drawRoundRect(
          brush = Brush.verticalGradient(listOf(Color(0xFF334155), Color(0xFF1E293B))),
          topLeft = Offset(pivot.x - 68f, pivot.y - 22f),
          size = Size(136f, 16f),
          cornerRadius = CornerRadius(6f, 6f)
        )
        drawLine(
          color = Color(0xFF64748B),
          start = Offset(pivot.x - 68f, pivot.y - 6f),
          end = Offset(pivot.x + 68f, pivot.y - 6f),
          strokeWidth = 2f
        )

        // Equilibrium vertical dashed line
        drawLine(
          color = Color(0xFF33547D),
          start = pivot,
          end = Offset(pivot.x, pivot.y + rodLengthPx + 24f),
          strokeWidth = 1.6f,
          pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 8f))
        )

        // Protractor arc & angle wedge
        val arcRadius = (rodLengthPx * 0.34f).coerceIn(32f, 68f)
        val sweepDeg = (-Math.toDegrees(state.angleRad)).toFloat()
        drawArc(
          color = CyanVector.copy(alpha = 0.18f),
          startAngle = 90f,
          sweepAngle = sweepDeg,
          useCenter = true,
          topLeft = Offset(pivot.x - arcRadius, pivot.y - arcRadius),
          size = Size(arcRadius * 2f, arcRadius * 2f)
        )
        drawArc(
          color = CyanVector.copy(alpha = 0.7f),
          startAngle = 90f,
          sweepAngle = sweepDeg,
          useCenter = false,
          topLeft = Offset(pivot.x - arcRadius, pivot.y - arcRadius),
          size = Size(arcRadius * 2f, arcRadius * 2f),
          style = Stroke(width = 2.2f, cap = StrokeCap.Round)
        )

        // Fading motion trail
        if (showTrail && trail.size > 1) {
          for (i in 1 until trail.size) {
            val alpha = (i.toFloat() / trail.size.toFloat()) * 0.65f
            val p1 = Offset(pivot.x + trail[i - 1].normalizedX * rodLengthPx, pivot.y + trail[i - 1].normalizedY * rodLengthPx)
            val p2 = Offset(pivot.x + trail[i].normalizedX * rodLengthPx, pivot.y + trail[i].normalizedY * rodLengthPx)
            drawLine(
              color = CyanVector.copy(alpha = alpha),
              start = p1,
              end = p2,
              strokeWidth = 3f * (0.4f + alpha),
              cap = StrokeCap.Round
            )
          }
        }

        // Bob position
        val bobX = pivot.x + sin(state.angleRad).toFloat() * rodLengthPx
        val bobY = pivot.y + cos(state.angleRad).toFloat() * rodLengthPx
        val bobCenter = Offset(bobX, bobY)

        // Steel rod
        drawLine(
          color = Color(0xFFCBD5E1),
          start = pivot,
          end = bobCenter,
          strokeWidth = 3.5f,
          cap = StrokeCap.Round
        )

        // Pivot bearing pin
        drawCircle(color = Color(0xFF94A3B8), radius = 7.5f, center = pivot)
        drawCircle(color = CyanVector, radius = 3.2f, center = pivot)

        // Bob radius scaled smoothly by mass [0.5 .. 5.0 kg]
        val massFrac = ((params.massKg - 0.5) / 4.5).toFloat().coerceIn(0f, 1f)
        val bobRadius = 15f + massFrac * 13f

        // Dragging / energy glow halo
        drawCircle(
          brush = Brush.radialGradient(
            colors = listOf(
              (if (isDragging) AmberAccent else EmeraldAccent).copy(alpha = 0.42f),
              Color.Transparent
            ),
            center = bobCenter,
            radius = bobRadius * 2.1f
          ),
          radius = bobRadius * 2.1f,
          center = bobCenter
        )

        // Metallic 3D pendulum bob
        drawCircle(
          brush = Brush.radialGradient(
            colors = listOf(Color(0xFF6EE7B7), EmeraldAccent, Color(0xFF065F46)),
            center = Offset(bobCenter.x - bobRadius * 0.3f, bobCenter.y - bobRadius * 0.3f),
            radius = bobRadius * 1.4f
          ),
          radius = bobRadius,
          center = bobCenter
        )
        drawCircle(
          color = Color.White.copy(alpha = 0.7f),
          radius = bobRadius,
          center = bobCenter,
          style = Stroke(width = 1.6f)
        )
        // Specular highlight dot
        drawCircle(
          color = Color.White.copy(alpha = 0.75f),
          radius = bobRadius * 0.24f,
          center = Offset(bobCenter.x - bobRadius * 0.32f, bobCenter.y - bobRadius * 0.32f)
        )

        // Live Physics Vectors (Velocity + Gravity)
        if (showVectors) {
          // Gravity vector downward: proportional to g
          if (params.gravityMs2 > 0.05) {
            val gLen = (params.gravityMs2.toFloat() * 3.2f).coerceIn(14f, 68f)
            drawVectorArrow(
              start = bobCenter,
              end = Offset(bobCenter.x, bobCenter.y + gLen),
              color = AmberAccent,
              strokeWidth = 2.6f
            )
          }

          // Tangential Velocity vector: tangent = (cos θ, -sin θ) * (L * ω)
          val vTangential = (params.lengthMeters * state.angularVelocityRadS).toFloat()
          if (abs(vTangential) > 0.05f) {
            val vScale = (vTangential * 16f).coerceIn(-86f, 86f)
            val vx = cos(state.angleRad).toFloat() * vScale
            val vy = -sin(state.angleRad).toFloat() * vScale
            drawVectorArrow(
              start = bobCenter,
              end = Offset(bobCenter.x + vx, bobCenter.y + vy),
              color = CyanVector,
              strokeWidth = 3f
            )
          }
        }
      }

      // Top-left interactive hint badge
      Surface(
        color = Color(0xCC061121),
        border = BorderStroke(1.dp, Color(0xFF1E3A5F)),
        shape = RoundedCornerShape(8.dp),
        modifier = Modifier
          .align(Alignment.TopStart)
          .padding(10.dp)
      ) {
        Text(
          text = if (isDragging) "Release bob to swing" else "Drag bob to set angle",
          color = if (isDragging) AmberAccent else SlateLabel,
          fontSize = 10.sp,
          fontWeight = FontWeight.SemiBold,
          modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
      }

      // Top-right live parameter pill
      Surface(
        color = Color(0xCC061121),
        border = BorderStroke(1.dp, EmeraldAccent.copy(alpha = 0.5f)),
        shape = RoundedCornerShape(8.dp),
        modifier = Modifier
          .align(Alignment.TopEnd)
          .padding(10.dp)
      ) {
        Text(
          text = "L=${String.format("%.2f", params.lengthMeters)}m · g=${String.format("%.2f", params.gravityMs2)} · b=${String.format("%.2f", params.dampingCoeff)}",
          color = CyanVector,
          fontFamily = FontFamily.Monospace,
          fontSize = 9.5.sp,
          fontWeight = FontWeight.Bold,
          modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
      }

      // Bottom-left Vector Legend
      if (showVectors) {
        Row(
          horizontalArrangement = Arrangement.spacedBy(10.dp),
          modifier = Modifier
            .align(Alignment.BottomStart)
            .padding(10.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(Color(0xBB061121))
            .padding(horizontal = 8.dp, vertical = 4.dp)
        ) {
          CanvasLegendDot(color = CyanVector, label = "Velocity v")
          CanvasLegendDot(color = AmberAccent, label = "Gravity mg")
        }
      }
    }
  }
}

@Composable
fun SpringMassSimulationCanvas(
  state: SpringMassState,
  params: SpringMassParams,
  showVectors: Boolean,
  isDragging: Boolean,
  onDragStart: () -> Unit,
  onDragDisplacement: (Double) -> Unit,
  onDragEnd: () -> Unit,
  modifier: Modifier = Modifier
) {
  val eqExt = PhysicsSimulationEngine.computeSpringEquilibriumExtension(params)

  Surface(
    color = CanvasBgTop,
    border = BorderStroke(1.dp, Color(0xFF1E3A5F)),
    shape = RoundedCornerShape(16.dp),
    modifier = modifier
      .fillMaxWidth()
      .height(290.dp)
      .testTag("spring_mass_simulation_canvas")
  ) {
    Box(modifier = Modifier.fillMaxSize()) {
      Canvas(
        modifier = Modifier
          .fillMaxSize()
          .pointerInput(params.restLengthMeters, params.gravityMs2, params.springConstantNm, params.massKg) {
            detectDragGestures(
              onDragStart = { offset ->
                onDragStart()
                val anchorY = size.height * 0.10f
                val pixelsPerMeter = (size.height * 0.72f) / 4.2f
                val eqY = anchorY + ((params.restLengthMeters + eqExt).toFloat() * pixelsPerMeter)
                val dispMeters = ((offset.y - eqY) / pixelsPerMeter).toDouble()
                onDragDisplacement(dispMeters)
              },
              onDragEnd = { onDragEnd() },
              onDragCancel = { onDragEnd() },
              onDrag = { change, _ ->
                change.consume()
                val anchorY = size.height * 0.10f
                val pixelsPerMeter = (size.height * 0.72f) / 4.2f
                val eqY = anchorY + ((params.restLengthMeters + eqExt).toFloat() * pixelsPerMeter)
                val dispMeters = ((change.position.y - eqY) / pixelsPerMeter).toDouble()
                onDragDisplacement(dispMeters)
              }
            )
          }
      ) {
        drawBlueprintGrid()

        val centerX = size.width * 0.52f
        val anchorY = size.height * 0.10f
        val pixelsPerMeter = (size.height * 0.72f) / 4.2f

        // Left vertical meter ruler
        val rulerX = 34f
        drawLine(
          color = Color(0xFF475569),
          start = Offset(rulerX, anchorY),
          end = Offset(rulerX, size.height - 16f),
          strokeWidth = 2f
        )
        for (tick in 0..16) {
          val meters = tick * 0.25f
          val y = anchorY + meters * pixelsPerMeter
          if (y > size.height - 14f) break
          val isMajor = tick % 4 == 0
          drawLine(
            color = if (isMajor) CyanVector.copy(alpha = 0.75f) else Color(0xFF475569),
            start = Offset(rulerX, y),
            end = Offset(rulerX + if (isMajor) 14f else 7f, y),
            strokeWidth = if (isMajor) 2f else 1.2f
          )
        }

        // Ceiling structural anchor bar
        drawRoundRect(
          brush = Brush.verticalGradient(listOf(Color(0xFF334155), Color(0xFF1E293B))),
          topLeft = Offset(centerX - 72f, anchorY - 18f),
          size = Size(144f, 16f),
          cornerRadius = CornerRadius(6f, 6f)
        )

        // Reference line 1: Unstretched Natural Length L0
        val naturalY = (anchorY + params.restLengthMeters.toFloat() * pixelsPerMeter).coerceIn(anchorY + 24f, size.height - 32f)
        drawLine(
          color = AmberAccent.copy(alpha = 0.55f),
          start = Offset(rulerX + 18f, naturalY),
          end = Offset(size.width - 18f, naturalY),
          strokeWidth = 1.4f,
          pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 6f))
        )

        // Reference line 2: Static Equilibrium Position (L0 + mg/k)
        val eqY = (anchorY + (params.restLengthMeters + eqExt).toFloat() * pixelsPerMeter).coerceIn(anchorY + 28f, size.height - 36f)
        drawLine(
          color = EmeraldAccent.copy(alpha = 0.75f),
          start = Offset(rulerX + 18f, eqY),
          end = Offset(size.width - 18f, eqY),
          strokeWidth = 1.8f,
          pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 6f))
        )

        // Current Mass Block center Y
        val massHalfHeight = (20f + ((params.massKg - 0.5) / 4.5).toFloat().coerceIn(0f, 1f) * 10f)
        val massHalfWidth = massHalfHeight * 1.25f
        val currentTotalLen = PhysicsSimulationEngine.computeSpringCurrentLength(state, params).toFloat()
        val massCenterY = (anchorY + currentTotalLen * pixelsPerMeter).coerceIn(anchorY + 46f, size.height - massHalfHeight - 10f)
        val springBottomY = massCenterY - massHalfHeight

        // Draw Helical Spring Coils
        val coilCount = (8 + (params.restLengthMeters * 3).toInt()).coerceIn(9, 17)
        val coilWidth = 22f
        val leadIn = 12f
        val usableSpringHeight = (springBottomY - anchorY - leadIn * 2f).coerceAtLeast(16f)

        val springColor = when {
          state.displacementMeters > 0.08 -> CyanVector
          state.displacementMeters < -0.08 -> AmberAccent
          else -> Color(0xFFCBD5E1)
        }

        val springPath = Path().apply {
          moveTo(centerX, anchorY)
          lineTo(centerX, anchorY + leadIn)
          val stepY = usableSpringHeight / coilCount
          for (i in 0 until coilCount) {
            val yStart = anchorY + leadIn + i * stepY
            val dir = if (i % 2 == 0) 1f else -1f
            lineTo(centerX + dir * coilWidth, yStart + stepY * 0.5f)
            lineTo(centerX, yStart + stepY)
          }
          lineTo(centerX, springBottomY)
        }

        // Subtle outer glow on spring
        drawPath(
          path = springPath,
          color = springColor.copy(alpha = 0.25f),
          style = Stroke(width = 7f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
        drawPath(
          path = springPath,
          color = springColor,
          style = Stroke(width = 3.2f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )

        // Draw Mass Block with 3D metallic finish
        val blockTopLeft = Offset(centerX - massHalfWidth, massCenterY - massHalfHeight)
        val blockSize = Size(massHalfWidth * 2f, massHalfHeight * 2f)

        // Glow behind block
        drawRoundRect(
          color = (if (isDragging) AmberAccent else EmeraldAccent).copy(alpha = 0.25f),
          topLeft = Offset(blockTopLeft.x - 5f, blockTopLeft.y - 5f),
          size = Size(blockSize.width + 10f, blockSize.height + 10f),
          cornerRadius = CornerRadius(14f, 14f)
        )
        drawRoundRect(
          brush = Brush.verticalGradient(
            colors = listOf(Color(0xFF34D399), Color(0xFF059669), Color(0xFF064E3B)),
            startY = blockTopLeft.y,
            endY = blockTopLeft.y + blockSize.height
          ),
          topLeft = blockTopLeft,
          size = blockSize,
          cornerRadius = CornerRadius(10f, 10f)
        )
        drawRoundRect(
          color = Color.White.copy(alpha = 0.7f),
          topLeft = blockTopLeft,
          size = blockSize,
          cornerRadius = CornerRadius(10f, 10f),
          style = Stroke(width = 1.6f)
        )

        // Center calibration crosshair dot
        drawCircle(color = Color.White, radius = 3.5f, center = Offset(centerX, massCenterY))

        // Live Vectors (Velocity on left side, Net Restoring Force on right side)
        if (showVectors) {
          val vPx = (state.velocityMs.toFloat() * 24f).coerceIn(-70f, 70f)
          if (abs(vPx) > 3f) {
            val vxAnchor = Offset(centerX - massHalfWidth - 18f, massCenterY)
            drawVectorArrow(
              start = vxAnchor,
              end = Offset(vxAnchor.x, vxAnchor.y + vPx),
              color = CyanVector,
              strokeWidth = 3f
            )
          }

          val netForce = (-params.springConstantNm * state.displacementMeters - params.dampingCoeff * state.velocityMs).toFloat()
          val fPx = (netForce * 3.0f).coerceIn(-70f, 70f)
          if (abs(fPx) > 3f) {
            val fxAnchor = Offset(centerX + massHalfWidth + 18f, massCenterY)
            drawVectorArrow(
              start = fxAnchor,
              end = Offset(fxAnchor.x, fxAnchor.y + fPx),
              color = RoseForce,
              strokeWidth = 3f
            )
          }
        }
      }

      // Top-left interactive hint badge
      Surface(
        color = Color(0xCC061121),
        border = BorderStroke(1.dp, Color(0xFF1E3A5F)),
        shape = RoundedCornerShape(8.dp),
        modifier = Modifier
          .align(Alignment.TopStart)
          .padding(10.dp)
      ) {
        Text(
          text = if (isDragging) "Release mass to oscillate" else "Pull mass up/down",
          color = if (isDragging) AmberAccent else SlateLabel,
          fontSize = 10.sp,
          fontWeight = FontWeight.SemiBold,
          modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
      }

      // Top-right equilibrium telemetry pill
      Surface(
        color = Color(0xCC061121),
        border = BorderStroke(1.dp, EmeraldAccent.copy(alpha = 0.5f)),
        shape = RoundedCornerShape(8.dp),
        modifier = Modifier
          .align(Alignment.TopEnd)
          .padding(10.dp)
      ) {
        Text(
          text = "L₀=${String.format("%.2f", params.restLengthMeters)}m · Δx_eq=${String.format("%.2f", eqExt)}m",
          color = CyanVector,
          fontFamily = FontFamily.Monospace,
          fontSize = 9.5.sp,
          fontWeight = FontWeight.Bold,
          modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
      }

      // Bottom legend row
      Row(
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier
          .align(Alignment.BottomStart)
          .padding(10.dp)
          .clip(RoundedCornerShape(8.dp))
          .background(Color(0xBB061121))
          .padding(horizontal = 8.dp, vertical = 4.dp)
      ) {
        CanvasLegendDot(color = AmberAccent, label = "Rest L₀")
        CanvasLegendDot(color = EmeraldAccent, label = "Eq")
        if (showVectors) {
          CanvasLegendDot(color = CyanVector, label = "Vel v")
          CanvasLegendDot(color = RoseForce, label = "Force F")
        }
      }
    }
  }
}

@Composable
fun OscillationTelemetryCard(
  waveform: List<WaveformSample>,
  telemetry: PhysicsTelemetry,
  peakReferenceEnergyJ: Double,
  modifier: Modifier = Modifier
) {
  Surface(
    color = Color(0xFF0E1D34),
    border = BorderStroke(1.dp, Color(0xFF1E3A5F)),
    shape = RoundedCornerShape(14.dp),
    modifier = modifier
      .fillMaxWidth()
      .testTag("physics_waveform_card")
  ) {
    Column(
      verticalArrangement = Arrangement.spacedBy(10.dp),
      modifier = Modifier.padding(12.dp)
    ) {
      Row(
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth()
      ) {
        Text(
          text = "LIVE OSCILLOSCOPE & ENERGY",
          color = Color.White,
          fontWeight = FontWeight.Bold,
          fontSize = 11.sp,
          letterSpacing = 0.6.sp
        )
        Text(
          text = "ζ = ${String.format("%.2f", telemetry.dampingRatio)} · ${telemetry.dampingRegime.label}",
          color = when (telemetry.dampingRegime) {
            com.example.engine.DampingRegime.UNDAMPED -> CyanVector
            com.example.engine.DampingRegime.UNDERDAMPED -> EmeraldAccent
            com.example.engine.DampingRegime.CRITICALLY_DAMPED -> AmberAccent
            com.example.engine.DampingRegime.OVERDAMPED -> RoseForce
          },
          fontFamily = FontFamily.Monospace,
          fontSize = 10.sp,
          fontWeight = FontWeight.Bold
        )
      }

      // Live Displacement/Angle Waveform Canvas
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .height(92.dp)
          .clip(RoundedCornerShape(10.dp))
          .background(Color(0xFF061121))
      ) {
        Canvas(modifier = Modifier.fillMaxSize().padding(horizontal = 8.dp, vertical = 8.dp)) {
          val midY = size.height * 0.5f
          // Zero equilibrium baseline
          drawLine(
            color = Color(0xFF284770),
            start = Offset(0f, midY),
            end = Offset(size.width, midY),
            strokeWidth = 1.2f,
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 6f))
          )

          if (waveform.size >= 2) {
            val path = Path()
            val stepX = size.width / (waveform.size - 1).coerceAtLeast(1)
            waveform.forEachIndexed { idx, sample ->
              val x = idx * stepX
              val y = (midY - sample.normalizedValue * (size.height * 0.44f)).coerceIn(4f, size.height - 4f)
              if (idx == 0) path.moveTo(x, y) else path.lineTo(x, y)
            }
            drawPath(
              path = path,
              color = CyanVector,
              style = Stroke(width = 2.6f, cap = StrokeCap.Round, join = StrokeJoin.Round)
            )
            // Leading edge cursor dot
            val last = waveform.last()
            val lastY = (midY - last.normalizedValue * (size.height * 0.44f)).coerceIn(4f, size.height - 4f)
            drawCircle(color = Color.White, radius = 4f, center = Offset(size.width, lastY))
          }
        }
      }

      // Kinetic & Potential Energy Live Bars
      val safePeak = peakReferenceEnergyJ.coerceAtLeast(0.1)
      val keFrac = (telemetry.kineticEnergyJ / safePeak).toFloat().coerceIn(0f, 1f)
      val peFrac = (telemetry.potentialEnergyJ / safePeak).toFloat().coerceIn(0f, 1f)
      val totalFrac = (telemetry.totalEnergyJ / safePeak).toFloat().coerceIn(0f, 1f)

      Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
        EnergyBarRow(label = "KE", valueJ = telemetry.kineticEnergyJ, fraction = keFrac, color = CyanVector)
        EnergyBarRow(label = "PE", valueJ = telemetry.potentialEnergyJ, fraction = peFrac, color = EmeraldAccent)
        EnergyBarRow(label = "E_tot", valueJ = telemetry.totalEnergyJ, fraction = totalFrac, color = AmberAccent)
      }
    }
  }
}

@Composable
private fun EnergyBarRow(
  label: String,
  valueJ: Double,
  fraction: Float,
  color: Color
) {
  Row(
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(8.dp),
    modifier = Modifier.fillMaxWidth()
  ) {
    Text(
      text = label,
      color = SlateLabel,
      fontFamily = FontFamily.Monospace,
      fontWeight = FontWeight.Bold,
      fontSize = 10.sp,
      modifier = Modifier.width(38.dp)
    )
    Box(
      modifier = Modifier
        .weight(1f)
        .height(7.dp)
        .clip(RoundedCornerShape(4.dp))
        .background(Color(0xFF061121))
    ) {
      Box(
        modifier = Modifier
          .fillMaxWidth(fraction.coerceIn(0.01f, 1f))
          .height(7.dp)
          .clip(RoundedCornerShape(4.dp))
          .background(color)
      )
    }
    Text(
      text = "${String.format("%.2f", valueJ)} J",
      color = Color.White,
      fontFamily = FontFamily.Monospace,
      fontSize = 10.sp,
      modifier = Modifier.width(54.dp)
    )
  }
}

@Composable
private fun CanvasLegendDot(color: Color, label: String) {
  Row(verticalAlignment = Alignment.CenterVertically) {
    Box(
      modifier = Modifier
        .size(7.dp)
        .clip(CircleShape)
        .background(color)
    )
    Spacer(modifier = Modifier.width(4.dp))
    Text(
      text = label,
      color = Color(0xFFCBD5E1),
      fontSize = 9.5.sp,
      fontWeight = FontWeight.Medium
    )
  }
}

private fun DrawScope.drawBlueprintGrid() {
  drawRect(
    brush = Brush.verticalGradient(listOf(CanvasBgTop, CanvasBgBottom))
  )
  val step = 28f
  var x = step
  while (x < size.width) {
    drawLine(GridLineColor.copy(alpha = 0.55f), Offset(x, 0f), Offset(x, size.height), strokeWidth = 1f)
    x += step
  }
  var y = step
  while (y < size.height) {
    drawLine(GridLineColor.copy(alpha = 0.55f), Offset(0f, y), Offset(size.width, y), strokeWidth = 1f)
    y += step
  }
}

private fun DrawScope.drawVectorArrow(
  start: Offset,
  end: Offset,
  color: Color,
  strokeWidth: Float = 2.8f
) {
  drawLine(
    color = color,
    start = start,
    end = end,
    strokeWidth = strokeWidth,
    cap = StrokeCap.Round
  )
  val angle = atan2((end.y - start.y).toDouble(), (end.x - start.x).toDouble())
  val headLen = 11f
  val spread = PI / 6.5
  val p1 = Offset(
    end.x - (headLen * cos(angle - spread)).toFloat(),
    end.y - (headLen * sin(angle - spread)).toFloat()
  )
  val p2 = Offset(
    end.x - (headLen * cos(angle + spread)).toFloat(),
    end.y - (headLen * sin(angle + spread)).toFloat()
  )
  drawLine(color = color, start = end, end = p1, strokeWidth = strokeWidth, cap = StrokeCap.Round)
  drawLine(color = color, start = end, end = p2, strokeWidth = strokeWidth, cap = StrokeCap.Round)
}
