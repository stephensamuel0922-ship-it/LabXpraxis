package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.engine.TitrationIndicatorId
import com.example.engine.TitrationPoint
import com.example.engine.TitrationSnapshot
import kotlin.math.PI
import kotlin.math.sin

@Composable
fun TitrationApparatusCanvas(
  snapshot: TitrationSnapshot,
  isStopcockOpen: Boolean,
  titrantLabel: String,
  analyteLabel: String,
  modifier: Modifier = Modifier
) {
  val infiniteTransition = rememberInfiniteTransition(label = "titration_anim")
  val dropPhase by infiniteTransition.animateFloat(
    initialValue = 0f,
    targetValue = 1f,
    animationSpec = infiniteRepeatable(
      animation = tween(durationMillis = 520, easing = LinearEasing),
      repeatMode = RepeatMode.Restart
    ),
    label = "drop_phase"
  )
  val swirlPhase by infiniteTransition.animateFloat(
    initialValue = 0f,
    targetValue = (2.0 * PI).toFloat(),
    animationSpec = infiniteRepeatable(
      animation = tween(durationMillis = 2200, easing = LinearEasing),
      repeatMode = RepeatMode.Restart
    ),
    label = "swirl_phase"
  )

  Box(
    modifier = modifier
      .fillMaxWidth()
      .height(275.dp)
      .clip(RoundedCornerShape(18.dp))
      .background(
        Brush.verticalGradient(
          colors = listOf(Color(0xFF0A1B33), Color(0xFF061121))
        )
      )
      .border(1.dp, Color(0xFF1E3A5F), RoundedCornerShape(18.dp))
      .testTag("titration_apparatus_canvas")
  ) {
    Canvas(modifier = Modifier.fillMaxSize()) {
      val w = size.width
      val h = size.height
      val benchY = h * 0.90f

      // Lab bench top
      drawRect(
        brush = Brush.verticalGradient(
          colors = listOf(Color(0xFF1E293B), Color(0xFF0F172A)),
          startY = benchY,
          endY = h
        ),
        topLeft = Offset(0f, benchY),
        size = Size(w, h - benchY)
      )
      drawLine(Color(0xFF38BDF8).copy(alpha = 0.35f), Offset(0f, benchY), Offset(w, benchY), strokeWidth = 2f)

      // Retort Stand rod & base (left side)
      val standX = w * 0.24f
      drawRoundRect(
        color = Color(0xFF334155),
        topLeft = Offset(standX - 38f, benchY - 12f),
        size = Size(138f, 12f),
        cornerRadius = CornerRadius(4f, 4f)
      )
      drawRect(
        color = Color(0xFF64748B),
        topLeft = Offset(standX - 4f, h * 0.08f),
        size = Size(8f, benchY - h * 0.08f - 10f)
      )

      // Burette center X
      val buretteX = w * 0.44f
      val buretteTop = h * 0.07f
      val buretteBottom = h * 0.50f
      val buretteWidth = 24f

      // Clamp arm from retort stand to burette
      drawLine(
        color = Color(0xFF94A3B8),
        start = Offset(standX + 4f, h * 0.24f),
        end = Offset(buretteX - buretteWidth / 2f, h * 0.24f),
        strokeWidth = 6f,
        cap = StrokeCap.Round
      )
      drawRoundRect(
        color = Color(0xFF475569),
        topLeft = Offset(standX - 9f, h * 0.215f),
        size = Size(18f, 16f),
        cornerRadius = CornerRadius(3f, 3f)
      )

      // Burette liquid fill (50 mL capacity -> drains as volumeAddedMl increases)
      val remainingFraction = ((50.0 - snapshot.volumeAddedMl) / 50.0).coerceIn(0.0, 1.0).toFloat()
      val liquidHeight = (buretteBottom - buretteTop - 10f) * remainingFraction
      if (liquidHeight > 2f) {
        val topLiquidY = buretteBottom - 4f - liquidHeight
        drawRect(
          color = Color(0xAA38BDF8),
          topLeft = Offset(buretteX - buretteWidth / 2f + 2f, topLiquidY),
          size = Size(buretteWidth - 4f, liquidHeight)
        )
        // Meniscus highlight
        drawLine(
          color = Color(0xFFE0F2FE),
          start = Offset(buretteX - buretteWidth / 2f + 3f, topLiquidY),
          end = Offset(buretteX + buretteWidth / 2f - 3f, topLiquidY),
          strokeWidth = 2f
        )
      }

      // Burette glass body + graduation ticks
      drawRoundRect(
        color = Color(0xFFCBD5E1).copy(alpha = 0.85f),
        topLeft = Offset(buretteX - buretteWidth / 2f, buretteTop),
        size = Size(buretteWidth, buretteBottom - buretteTop),
        cornerRadius = CornerRadius(4f, 4f),
        style = Stroke(width = 2.2f)
      )
      for (i in 0..10) {
        val ty = buretteTop + 8f + (buretteBottom - buretteTop - 16f) * (i / 10f)
        val tickLen = if (i % 2 == 0) 9f else 5f
        drawLine(
          color = Color(0xFF94A3B8),
          start = Offset(buretteX + buretteWidth / 2f - tickLen, ty),
          end = Offset(buretteX + buretteWidth / 2f, ty),
          strokeWidth = 1.4f
        )
      }

      // Stopcock valve & tapered tip
      val tipBottom = buretteBottom + 28f
      drawLine(
        color = Color(0xFFCBD5E1),
        start = Offset(buretteX - 4f, buretteBottom),
        end = Offset(buretteX - 2f, tipBottom),
        strokeWidth = 2f
      )
      drawLine(
        color = Color(0xFFCBD5E1),
        start = Offset(buretteX + 4f, buretteBottom),
        end = Offset(buretteX + 2f, tipBottom),
        strokeWidth = 2f
      )
      val valveY = buretteBottom + 11f
      val valveColor = if (isStopcockOpen) Color(0xFF10B981) else Color(0xFFEF4444)
      drawCircle(color = valveColor, radius = 6.5f, center = Offset(buretteX, valveY))
      if (isStopcockOpen) {
        // Vertical handle = OPEN
        drawLine(valveColor, Offset(buretteX, valveY - 12f), Offset(buretteX, valveY + 12f), strokeWidth = 4f, cap = StrokeCap.Round)
      } else {
        // Horizontal handle = CLOSED
        drawLine(valveColor, Offset(buretteX - 13f, valveY), Offset(buretteX + 13f, valveY), strokeWidth = 4f, cap = StrokeCap.Round)
      }

      // Erlenmeyer Conical Flask below burette
      val flaskNeckTop = h * 0.62f
      val flaskNeckBottom = h * 0.70f
      val flaskBottom = benchY - 2f
      val neckHalfW = 18f
      val baseHalfW = 54f

      val flaskPath = Path().apply {
        moveTo(buretteX - neckHalfW, flaskNeckTop)
        lineTo(buretteX - neckHalfW, flaskNeckBottom)
        lineTo(buretteX - baseHalfW, flaskBottom - 8f)
        quadraticTo(buretteX - baseHalfW, flaskBottom, buretteX - baseHalfW + 10f, flaskBottom)
        lineTo(buretteX + baseHalfW - 10f, flaskBottom)
        quadraticTo(buretteX + baseHalfW, flaskBottom, buretteX + baseHalfW, flaskBottom - 8f)
        lineTo(buretteX + neckHalfW, flaskNeckBottom)
        lineTo(buretteX + neckHalfW, flaskNeckTop)
        close()
      }

      // Animated falling droplet when stopcock is open
      if (isStopcockOpen && snapshot.volumeAddedMl < 50.0) {
        val dropY = tipBottom + 4f + dropPhase * (flaskBottom - 28f - tipBottom)
        drawCircle(
          color = Color(0xFF38BDF8),
          radius = 3.8f,
          center = Offset(buretteX, dropY)
        )
        val dropY2 = tipBottom + 4f + ((dropPhase + 0.5f) % 1f) * (flaskBottom - 28f - tipBottom)
        drawCircle(
          color = Color(0xAA7DD3FC),
          radius = 3.0f,
          center = Offset(buretteX, dropY2)
        )
      }

      // Dynamic liquid inside flask (clipped to conical shape)
      val fillRatio = (0.34f + (snapshot.volumeAddedMl / 50.0).toFloat() * 0.42f).coerceIn(0.32f, 0.78f)
      val liquidSurfaceY = flaskBottom - (flaskBottom - flaskNeckBottom) * fillRatio
      val waveAmp = if (isStopcockOpen) 4.2f else 1.8f

      clipPath(flaskPath) {
        val liquidPath = Path().apply {
          moveTo(buretteX - baseHalfW - 4f, flaskBottom + 2f)
          lineTo(buretteX - baseHalfW - 4f, liquidSurfaceY)
          val segments = 18
          for (i in 0..segments) {
            val frac = i.toFloat() / segments
            val lx = (buretteX - baseHalfW) + frac * (baseHalfW * 2f)
            val ly = liquidSurfaceY + sin(swirlPhase + frac * 5.5f) * waveAmp
            lineTo(lx, ly)
          }
          lineTo(buretteX + baseHalfW + 4f, flaskBottom + 2f)
          close()
        }
        drawPath(path = liquidPath, color = snapshot.solutionColor)
        drawLine(
          color = Color.White.copy(alpha = 0.42f),
          start = Offset(buretteX - baseHalfW * 0.7f, liquidSurfaceY),
          end = Offset(buretteX + baseHalfW * 0.7f, liquidSurfaceY),
          strokeWidth = 2f
        )
      }

      // Flask glass outline + specular sheen
      drawPath(
        path = flaskPath,
        color = Color(0xFFE2E8F0).copy(alpha = 0.85f),
        style = Stroke(width = 2.6f)
      )
      drawLine(
        color = Color.White.copy(alpha = 0.35f),
        start = Offset(buretteX - baseHalfW * 0.55f, flaskBottom - 16f),
        end = Offset(buretteX - neckHalfW * 0.9f, flaskNeckBottom + 6f),
        strokeWidth = 3f,
        cap = StrokeCap.Round
      )

      // Digital pH Electrode Probe leading to right-hand pH Meter
      val meterLeft = w * 0.67f
      val meterTop = h * 0.24f
      val meterW = w * 0.28f
      val meterH = h * 0.44f

      // Probe wire
      val wirePath = Path().apply {
        moveTo(meterLeft, meterTop + meterH * 0.35f)
        cubicTo(
          buretteX + 55f, flaskNeckTop - 32f,
          buretteX + 22f, flaskNeckTop - 22f,
          buretteX + 9f, flaskNeckTop + 4f
        )
      }
      drawPath(wirePath, color = Color(0xFF94A3B8), style = Stroke(width = 2.5f))
      // Probe rod dipped inside flask
      drawLine(
        color = Color(0xFFCBD5E1),
        start = Offset(buretteX + 9f, flaskNeckTop + 2f),
        end = Offset(buretteX + 14f, flaskBottom - 10f),
        strokeWidth = 3.2f,
        cap = StrokeCap.Round
      )

      // Digital pH Meter Housing
      drawRoundRect(
        color = Color(0xFF0F172A),
        topLeft = Offset(meterLeft, meterTop),
        size = Size(meterW, meterH),
        cornerRadius = CornerRadius(12f, 12f)
      )
      drawRoundRect(
        color = Color(0xFF334155),
        topLeft = Offset(meterLeft, meterTop),
        size = Size(meterW, meterH),
        cornerRadius = CornerRadius(12f, 12f),
        style = Stroke(width = 2f)
      )
      // LCD screen inside meter
      drawRoundRect(
        color = Color(0xFF042F2E),
        topLeft = Offset(meterLeft + 8f, meterTop + 24f),
        size = Size(meterW - 16f, meterH * 0.42f),
        cornerRadius = CornerRadius(6f, 6f)
      )
      val phTextColor = when {
        snapshot.ph < 6.0 -> android.graphics.Color.parseColor("#F87171")
        snapshot.ph <= 8.0 -> android.graphics.Color.parseColor("#34D399")
        else -> android.graphics.Color.parseColor("#38BDF8")
      }
      val labelPaint = android.graphics.Paint().apply {
        isAntiAlias = true
        color = android.graphics.Color.parseColor("#94A3B8")
        textAlign = android.graphics.Paint.Align.CENTER
        textSize = 21f
        isFakeBoldText = true
      }
      val phPaint = android.graphics.Paint().apply {
        isAntiAlias = true
        color = phTextColor
        textAlign = android.graphics.Paint.Align.CENTER
        textSize = (meterW * 0.26f).coerceIn(26f, 40f)
        isFakeBoldText = true
        typeface = android.graphics.Typeface.MONOSPACE
      }
      val volPaint = android.graphics.Paint().apply {
        isAntiAlias = true
        color = android.graphics.Color.parseColor("#E2E8F0")
        textAlign = android.graphics.Paint.Align.CENTER
        textSize = 22f
        typeface = android.graphics.Typeface.MONOSPACE
      }
      drawContext.canvas.nativeCanvas.drawText("pH METER", meterLeft + meterW / 2f, meterTop + 18f, labelPaint)
      drawContext.canvas.nativeCanvas.drawText(
        String.format("%.2f", snapshot.ph),
        meterLeft + meterW / 2f,
        meterTop + 24f + meterH * 0.28f,
        phPaint
      )
      drawContext.canvas.nativeCanvas.drawText(
        "${String.format("%.2f", snapshot.volumeAddedMl)} mL",
        meterLeft + meterW / 2f,
        meterTop + meterH - 12f,
        volPaint
      )
    }

    // Floating labels for Burette & Flask
    Column(
      modifier = Modifier
        .align(Alignment.TopStart)
        .padding(10.dp),
      verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
      Text(
        text = titrantLabel,
        color = Color(0xFF38BDF8),
        fontSize = 11.sp,
        fontWeight = FontWeight.Bold
      )
      Text(
        text = analyteLabel,
        color = Color(0xFFCBD5E1),
        fontSize = 11.sp,
        fontWeight = FontWeight.Medium
      )
    }

    Box(
      modifier = Modifier
        .align(Alignment.BottomCenter)
        .padding(bottom = 5.dp)
    ) {
      Text(
        text = snapshot.phaseLabel,
        color = if (snapshot.phaseLabel.contains("Equivalence Point")) Color(0xFF34D399) else Color(0xFF94A3B8),
        fontSize = 11.sp,
        fontWeight = FontWeight.SemiBold,
        fontFamily = FontFamily.Monospace
      )
    }
  }
}

@Composable
fun TitrationCurveChart(
  recordedCurve: List<TitrationPoint>,
  theoreticalCurve: List<TitrationPoint>,
  snapshot: TitrationSnapshot,
  indicator: TitrationIndicatorId,
  showTheoreticalGuide: Boolean,
  modifier: Modifier = Modifier
) {
  Column(
    modifier = modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(16.dp))
      .background(Color(0xFF0A1628))
      .border(1.dp, Color(0xFF1E3A5F), RoundedCornerShape(16.dp))
      .padding(12.dp)
      .testTag("titration_curve_chart")
  ) {
    Row(
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
      modifier = Modifier.fillMaxWidth()
    ) {
      Text(
        text = "LIVE TITRATION CURVE (pH vs Volume)",
        color = Color(0xFFCBD5E1),
        fontSize = 11.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = 0.6.sp
      )
      Text(
        text = "Veq ≈ ${String.format("%.1f", snapshot.equivalenceVolumeMl)} mL",
        color = Color(0xFF34D399),
        fontSize = 11.sp,
        fontWeight = FontWeight.Bold,
        fontFamily = FontFamily.Monospace
      )
    }

    Canvas(
      modifier = Modifier
        .fillMaxWidth()
        .height(165.dp)
        .padding(top = 8.dp)
    ) {
      val padLeft = 36f
      val padRight = 14f
      val padTop = 10f
      val padBottom = 26f
      val chartW = (size.width - padLeft - padRight).coerceAtLeast(1f)
      val chartH = (size.height - padTop - padBottom).coerceAtLeast(1f)

      fun mapX(vol: Double): Float = padLeft + ((vol / 50.0).coerceIn(0.0, 1.0).toFloat() * chartW)
      fun mapY(ph: Double): Float = padTop + ((1.0 - (ph / 14.0).coerceIn(0.0, 1.0)).toFloat() * chartH)

      // Shaded indicator transition pH band
      if (indicator != TitrationIndicatorId.UNIVERSAL) {
        val bandTop = mapY(indicator.highPh)
        val bandBottom = mapY(indicator.lowPh)
        drawRect(
          color = Color(0x28EC4899),
          topLeft = Offset(padLeft, bandTop),
          size = Size(chartW, (bandBottom - bandTop).coerceAtLeast(4f))
        )
      }

      // Horizontal pH grid lines (0, 7, 14) + labels
      val axisPaint = android.graphics.Paint().apply {
        isAntiAlias = true
        color = android.graphics.Color.parseColor("#94A3B8")
        textSize = 20f
        textAlign = android.graphics.Paint.Align.RIGHT
      }
      listOf(0.0, 4.0, 7.0, 10.0, 14.0).forEach { phMark ->
        val y = mapY(phMark)
        drawLine(
          color = if (phMark == 7.0) Color(0x5510B981) else Color(0x2264748B),
          start = Offset(padLeft, y),
          end = Offset(padLeft + chartW, y),
          strokeWidth = if (phMark == 7.0) 1.6f else 1f
        )
        drawContext.canvas.nativeCanvas.drawText(
          phMark.toInt().toString(),
          padLeft - 6f,
          y + 7f,
          axisPaint
        )
      }

      // Vertical volume ticks (0..50 mL)
      val xPaint = android.graphics.Paint().apply {
        isAntiAlias = true
        color = android.graphics.Color.parseColor("#94A3B8")
        textSize = 19f
        textAlign = android.graphics.Paint.Align.CENTER
      }
      listOf(0.0, 10.0, 20.0, 30.0, 40.0, 50.0).forEach { vMark ->
        val x = mapX(vMark)
        drawLine(
          color = Color(0x2264748B),
          start = Offset(x, padTop),
          end = Offset(x, padTop + chartH),
          strokeWidth = 1f
        )
        drawContext.canvas.nativeCanvas.drawText(
          "${vMark.toInt()}mL",
          x,
          padTop + chartH + 20f,
          xPaint
        )
      }

      // Axes border
      drawLine(Color(0xFF475569), Offset(padLeft, padTop), Offset(padLeft, padTop + chartH), strokeWidth = 2f)
      drawLine(Color(0xFF475569), Offset(padLeft, padTop + chartH), Offset(padLeft + chartW, padTop + chartH), strokeWidth = 2f)

      // Theoretical guide curve (dashed)
      if (showTheoreticalGuide && theoreticalCurve.size >= 2) {
        val guidePath = Path()
        theoreticalCurve.forEachIndexed { idx, pt ->
          val x = mapX(pt.volumeAddedMl)
          val y = mapY(pt.ph)
          if (idx == 0) guidePath.moveTo(x, y) else guidePath.lineTo(x, y)
        }
        drawPath(
          path = guidePath,
          color = Color(0xFF64748B).copy(alpha = 0.75f),
          style = Stroke(
            width = 2.2f,
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f), 0f)
          )
        )
        // Equivalence point crosshair dot on guide
        if (snapshot.equivalenceVolumeMl in 0.0..50.0) {
          val eqX = mapX(snapshot.equivalenceVolumeMl)
          val eqY = mapY(snapshot.equivalencePh)
          drawCircle(Color(0xFF10B981).copy(alpha = 0.8f), radius = 4.5f, center = Offset(eqX, eqY))
        }
      }

      // Recorded experimental curve (solid spectral cyan)
      if (recordedCurve.size >= 2) {
        val expPath = Path()
        recordedCurve.forEachIndexed { idx, pt ->
          val x = mapX(pt.volumeAddedMl)
          val y = mapY(pt.ph)
          if (idx == 0) expPath.moveTo(x, y) else expPath.lineTo(x, y)
        }
        drawPath(
          path = expPath,
          color = Color(0xFF00E5FF),
          style = Stroke(width = 3.5f, cap = StrokeCap.Round)
        )
      }

      // Glowing live state cursor
      val curX = mapX(snapshot.volumeAddedMl)
      val curY = mapY(snapshot.ph)
      drawCircle(Color(0xFF00E5FF).copy(alpha = 0.28f), radius = 11f, center = Offset(curX, curY))
      drawCircle(Color(0xFF00E5FF), radius = 5.5f, center = Offset(curX, curY))
      drawCircle(Color.White, radius = 2.2f, center = Offset(curX, curY))
    }
  }
}
