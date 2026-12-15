package com.example.ui.components

import android.content.Context
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.ViewInAr
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.Navy900
import com.example.ui.theme.Teal500
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin
import kotlin.random.Random

data class BloodGroupPattern(
  val a: Boolean = true,
  val b: Boolean = false,
  val d: Boolean = true
)

sealed interface SceneSpec {
  data class Microscope(val focus: Float = 0f) : SceneSpec
  data class Gram(val stage: Int = 4) : SceneSpec
  data object Blood : SceneSpec
  data class BloodGroup(
    val stage: Int = 3,
    val pattern: BloodGroupPattern = BloodGroupPattern()
  ) : SceneSpec
  data class Malaria(val stage: Int = 4) : SceneSpec
  data object Parasite : SceneSpec
  data class LabVessel(
    val vesselLabel: String = "Conical Flask",
    val fillFraction: Float = 0.35f,
    val liquidColor: Color = Color(0xFF38BDF8),
    val hasPrecipitate: Boolean = false,
    val precipitateColor: Color = Color.White,
    val isEffervescing: Boolean = false,
    val isHeating: Boolean = false,
    val isStirring: Boolean = false
  ) : SceneSpec
}

/**
 * Maps an existing experiment ID or title to the closest matching 3D scene.
 */
fun resolveScene(experimentId: String, title: String = ""): SceneSpec {
  val s = "$experimentId $title".lowercase()
  return when {
    Regex("malaria|plasmod|giemsa").containsMatchIn(s) -> SceneSpec.Malaria(stage = 4)
    Regex("parasit|helminth|ova|stool|schisto|filaria|trypano|leish|worm").containsMatchIn(s) -> SceneSpec.Parasite
    Regex("gram|bacteri|culture|coccus|cocci|bacill|stain|widal|stap|strep|salmon|e-?coli|endospore|acid-fast|catalase|imvic|kirby").containsMatchIn(s) ->
      SceneSpec.Gram(stage = 4)
    Regex("group|abo|rhesus|cross-?match").containsMatchIn(s) -> SceneSpec.BloodGroup(stage = 3)
    Regex("blood|rbc|wbc|hema|haema|esr|pcv|film|smear|platelet|luminol").containsMatchIn(s) -> SceneSpec.Blood
    Regex("microscop|optic|snell|prism|lens|refract|cell|mitosis|histol").containsMatchIn(s) ->
      SceneSpec.Microscope(focus = 0f)
    else -> SceneSpec.LabVessel()
  }
}

private data class Vec3(val x: Float, val y: Float, val z: Float)

private data class ProjectedPoint(val x: Float, val y: Float, val z: Float, val scale: Float)

private fun rotateAndProject(
  p: Vec3,
  yawRad: Float,
  pitchRad: Float,
  centerX: Float,
  centerY: Float,
  worldScale: Float,
  camDist: Float = 9.5f
): ProjectedPoint {
  val cy = cos(yawRad)
  val sy = sin(yawRad)
  val x1 = p.x * cy - p.z * sy
  val z1 = p.x * sy + p.z * cy

  val cp = cos(pitchRad)
  val sp = sin(pitchRad)
  val y2 = p.y * cp - z1 * sp
  val z2 = p.y * sp + z1 * cp

  val depth = (camDist - z2).coerceAtLeast(1.8f)
  val persp = camDist / depth
  return ProjectedPoint(
    x = centerX + x1 * worldScale * persp,
    y = centerY - y2 * worldScale * persp,
    z = z2,
    scale = persp
  )
}

private data class RenderPrimitive(
  val z: Float,
  val draw: DrawScope.() -> Unit
)

private fun DrawScope.drawShadedSphere(
  center: Offset,
  radius: Float,
  baseColor: Color
) {
  val r = radius.coerceAtLeast(2f)
  val highlight = lerp(baseColor, Color.White, 0.42f)
  val shadow = lerp(baseColor, Color.Black, 0.35f)
  drawCircle(
    brush = Brush.radialGradient(
      colors = listOf(highlight, baseColor, shadow),
      center = Offset(center.x - r * 0.3f, center.y - r * 0.3f),
      radius = r * 1.35f
    ),
    radius = r,
    center = center
  )
}

private fun DrawScope.drawContactShadow(
  center: Offset,
  radiusX: Float,
  radiusY: Float,
  alpha: Float = 0.42f
) {
  val rx = radiusX.coerceAtLeast(8f)
  val ry = radiusY.coerceAtLeast(4f)
  drawOval(
    brush = Brush.radialGradient(
      colors = listOf(Color.Black.copy(alpha = alpha), Color.Black.copy(alpha = alpha * 0.45f), Color.Transparent),
      center = center,
      radius = rx
    ),
    topLeft = Offset(center.x - rx, center.y - ry),
    size = Size(rx * 2f, ry * 2f)
  )
}

private fun DrawScope.drawShadedRod(
  p1: Offset,
  p2: Offset,
  thickness: Float,
  baseColor: Color
) {
  val shadow = lerp(baseColor, Color.Black, 0.25f)
  val highlight = lerp(baseColor, Color.White, 0.28f)
  drawLine(
    color = shadow,
    start = Offset(p1.x + 1.5f, p1.y + 1.5f),
    end = Offset(p2.x + 1.5f, p2.y + 1.5f),
    strokeWidth = thickness,
    cap = StrokeCap.Round
  )
  drawLine(
    color = baseColor,
    start = p1,
    end = p2,
    strokeWidth = thickness,
    cap = StrokeCap.Round
  )
  drawLine(
    color = highlight.copy(alpha = 0.55f),
    start = Offset(p1.x - thickness * 0.14f, p1.y - thickness * 0.14f),
    end = Offset(p2.x - thickness * 0.14f, p2.y - thickness * 0.14f),
    strokeWidth = (thickness * 0.32f).coerceAtLeast(1.5f),
    cap = StrokeCap.Round
  )
}

private fun DrawScope.draw3DBox(
  center: Vec3,
  size: Vec3,
  color: Color,
  yawRad: Float,
  pitchRad: Float,
  cx: Float,
  cy: Float,
  worldScale: Float
): RenderPrimitive {
  val hx = size.x * 0.5f
  val hy = size.y * 0.5f
  val hz = size.z * 0.5f
  val corners = listOf(
    Vec3(center.x - hx, center.y - hy, center.z - hz),
    Vec3(center.x + hx, center.y - hy, center.z - hz),
    Vec3(center.x + hx, center.y + hy, center.z - hz),
    Vec3(center.x - hx, center.y + hy, center.z - hz),
    Vec3(center.x - hx, center.y - hy, center.z + hz),
    Vec3(center.x + hx, center.y - hy, center.z + hz),
    Vec3(center.x + hx, center.y + hy, center.z + hz),
    Vec3(center.x - hx, center.y + hy, center.z + hz)
  )
  val proj = corners.map { rotateAndProject(it, yawRad, pitchRad, cx, cy, worldScale) }
  val avgZ = proj.map { it.z }.average().toFloat()

  val faces = listOf(
    Triple(listOf(4, 5, 6, 7), lerp(color, Color.White, 0.12f), 1f), // front
    Triple(listOf(0, 3, 2, 1), lerp(color, Color.Black, 0.28f), 0.9f), // back
    Triple(listOf(3, 7, 6, 2), lerp(color, Color.White, 0.25f), 1f), // top
    Triple(listOf(0, 1, 5, 4), lerp(color, Color.Black, 0.35f), 0.9f), // bottom
    Triple(listOf(1, 2, 6, 5), lerp(color, Color.Black, 0.12f), 1f), // right
    Triple(listOf(0, 4, 7, 3), lerp(color, Color.Black, 0.20f), 1f)  // left
  )
  val sortedFaces = faces.sortedBy { (idxs, _, _) ->
    idxs.map { proj[it].z }.average()
  }

  return RenderPrimitive(avgZ) {
    sortedFaces.forEach { (idxs, faceColor, alpha) ->
      val path = Path().apply {
        moveTo(proj[idxs[0]].x, proj[idxs[0]].y)
        lineTo(proj[idxs[1]].x, proj[idxs[1]].y)
        lineTo(proj[idxs[2]].x, proj[idxs[2]].y)
        lineTo(proj[idxs[3]].x, proj[idxs[3]].y)
        close()
      }
      drawPath(path, color = faceColor.copy(alpha = alpha))
      drawPath(path, color = Color.Black.copy(alpha = 0.14f), style = Stroke(width = 1f))
    }
  }
}

private fun useRbcGrid(seed: Int): List<Vec3> {
  val rng = Random(seed)
  val out = mutableListOf<Vec3>()
  for (row in 0 until 5) {
    for (col in 0 until 6) {
      val x = -3.2f + col * 1.25f + (row % 2) * 0.6f + (rng.nextFloat() - 0.5f) * 0.18f
      val y = -2.2f + row * 1.1f + (rng.nextFloat() - 0.5f) * 0.18f
      if (x * x + y * y < 14.5f) {
        out.add(Vec3(x, y, 0f))
      }
    }
  }
  return out
}

/**
 * Interactive low-poly 3D viewport rendered natively in Jetpack Compose Canvas.
 * Supports drag-to-rotate (for 3D apparatus/slide scenes), zoom controls, and live animated scenes.
 */
@Composable
fun ThreeViewportCompose(
  experimentId: String,
  title: String = "",
  scene: SceneSpec? = null,
  height: Dp = 285.dp,
  modifier: Modifier = Modifier
) {
  val spec = scene ?: remember(experimentId, title) { resolveScene(experimentId, title) }
  val isFieldScene = spec is SceneSpec.Gram ||
    spec is SceneSpec.Blood ||
    spec is SceneSpec.Malaria ||
    spec is SceneSpec.Parasite

  var targetYaw by remember(spec::class) {
    mutableFloatStateOf(
      when (spec) {
        is SceneSpec.Microscope -> 0.55f
        is SceneSpec.BloodGroup -> 0.08f
        is SceneSpec.LabVessel -> 0.42f
        else -> 0f
      }
    )
  }
  var targetPitch by remember(spec::class) {
    mutableFloatStateOf(
      when (spec) {
        is SceneSpec.Microscope -> 0.35f
        is SceneSpec.BloodGroup -> 0.58f
        is SceneSpec.LabVessel -> 0.28f
        else -> 0.08f
      }
    )
  }
  var targetZoom by remember(spec::class) { mutableFloatStateOf(1.0f) }

  var manualYaw by remember(spec::class) { mutableFloatStateOf(targetYaw) }
  var manualPitch by remember(spec::class) { mutableFloatStateOf(targetPitch) }
  var zoom by remember(spec::class) { mutableFloatStateOf(targetZoom) }

  // Exponentially damped camera smoothing at frame rate (1 - exp(-k * dt))
  LaunchedEffect(spec::class) {
    var lastNanos = 0L
    while (true) {
      withFrameNanos { now ->
        if (lastNanos != 0L) {
          val dt = ((now - lastNanos) / 1_000_000_000f).coerceIn(0f, 0.05f)
          val factor = 1f - exp(-12f * dt)
          manualYaw += (targetYaw - manualYaw) * factor
          manualPitch += (targetPitch - manualPitch) * factor
          zoom += (targetZoom - zoom) * factor
        }
        lastNanos = now
      }
    }
  }

  val infiniteTransition = rememberInfiniteTransition(label = "three_viewport_clock")
  val animTime by infiniteTransition.animateFloat(
    initialValue = 0f,
    targetValue = (2.0 * PI).toFloat(),
    animationSpec = infiniteRepeatable(
      animation = tween(5500, easing = LinearEasing),
      repeatMode = RepeatMode.Restart
    ),
    label = "three_anim_time"
  )

  // Smooth Gram stage color transitions (matching ThreeViewport_528d4ac5.tsx)
  val gramStage = (spec as? SceneSpec.Gram)?.stage?.coerceIn(0, 4) ?: 4
  val gramPosTarget = when (gramStage) {
    0 -> Color(0xFFD8D3C4) // unstained smear
    1 -> Color(0xFF6A2FA0) // crystal violet
    else -> Color(0xFF3B1A6E) // Gram's iodine / CV-I complex
  }
  val gramNegTarget = when (gramStage) {
    0 -> Color(0xFFD8D3C4)
    1 -> Color(0xFF6A2FA0)
    2 -> Color(0xFF3B1A6E)
    3 -> Color(0xFFECE8DC) // alcohol decolorized
    else -> Color(0xFFE5457A) // safranin counterstain
  }
  val gramPosColor by animateColorAsState(gramPosTarget, tween(450), label = "gram_pos")
  val gramNegColor by animateColorAsState(gramNegTarget, tween(450), label = "gram_neg")

  // Smooth microscope focus height
  val focusValue = (spec as? SceneSpec.Microscope)?.focus ?: 0f
  val animatedFocus by animateFloatAsState(focusValue, tween(350), label = "microscope_focus")

  val sceneBadge = when (spec) {
    is SceneSpec.Microscope -> "3D COMPOUND MICROSCOPE"
    is SceneSpec.Gram -> when (gramStage) {
      0 -> "3D GRAM: FIXED SMEAR"
      1 -> "3D GRAM: CRYSTAL VIOLET"
      2 -> "3D GRAM: IODINE MORDANT"
      3 -> "3D GRAM: ALCOHOL WASH"
      else -> "3D GRAM: SAFRANIN STAIN"
    }
    is SceneSpec.Blood -> "3D PERIPHERAL BLOOD FILM"
    is SceneSpec.BloodGroup -> "3D ABO / RH SLIDE TEST"
    is SceneSpec.Malaria -> when (spec.stage.coerceIn(0, 4)) {
      0 -> "3D MALARIA: UNFIXED FILM"
      1 -> "3D MALARIA: METHANOL FIX"
      2 -> "3D MALARIA: GIEMSA STAIN"
      3 -> "3D MALARIA: RING TROPHOZOITE"
      else -> "3D MALARIA: GAMETOCYTE STAGE"
    }
    is SceneSpec.Parasite -> "3D PARASITOLOGY FIELD"
    is SceneSpec.LabVessel -> "3D ${spec.vesselLabel.uppercase()}"
  }

  val isClinicalHealthScene = spec is SceneSpec.Malaria ||
    spec is SceneSpec.Blood ||
    spec is SceneSpec.BloodGroup ||
    spec is SceneSpec.Parasite

  Box(
    modifier = modifier
      .fillMaxWidth()
      .height(height)
      .clip(RoundedCornerShape(14.dp))
      .background(Color(0xFF0F172A))
      .border(1.dp, Color(0xFF1E293B), RoundedCornerShape(14.dp))
      .pointerInput(isFieldScene) {
        detectDragGestures { change, dragAmount ->
          change.consume()
          if (!isFieldScene) {
            targetYaw += dragAmount.x * 0.01f
          } else {
            targetYaw = (targetYaw + dragAmount.x * 0.004f).coerceIn(-0.45f, 0.45f)
          }
          targetPitch = (targetPitch + dragAmount.y * 0.008f).coerceIn(-0.9f, 1.15f)
        }
      }
      .testTag("three_viewport_canvas")
  ) {
    Canvas(modifier = Modifier.fillMaxSize()) {
      val cx = size.width * 0.5f
      val cy = size.height * 0.52f
      val worldScale = min(size.width, size.height) * 0.11f * zoom
      val effectiveYaw = if (spec is SceneSpec.Microscope) {
        manualYaw + animTime * 0.35f
      } else if (spec is SceneSpec.LabVessel && spec.isStirring) {
        manualYaw + animTime * 0.25f
      } else {
        manualYaw
      }
      val primitives = mutableListOf<RenderPrimitive>()

      when (spec) {
        is SceneSpec.Microscope -> {
          // Soft radial ground contact shadow
          val shadowCenter = rotateAndProject(Vec3(0f, -1.82f, 0f), effectiveYaw, manualPitch, cx, cy, worldScale)
          primitives += RenderPrimitive(-9.5f) {
            drawContactShadow(
              center = Offset(shadowCenter.x, shadowCenter.y),
              radiusX = 2.4f * worldScale,
              radiusY = 0.72f * worldScale
            )
          }
          // 4 rubber leveling feet + weighted cast-iron base + pillar + upper arm
          listOf(-1.15f to -0.85f, 1.15f to -0.85f, -1.15f to 0.85f, 1.15f to 0.85f).forEach { (fx, fz) ->
            primitives += draw3DBox(Vec3(fx, -1.78f, fz), Vec3(0.32f, 0.10f, 0.32f), Color(0xFF020617), effectiveYaw, manualPitch, cx, cy, worldScale)
          }
          primitives += draw3DBox(Vec3(0f, -1.58f, 0f), Vec3(2.8f, 0.28f, 2.2f), Color(0xFF1E293B), effectiveYaw, manualPitch, cx, cy, worldScale)
          primitives += draw3DBox(Vec3(-0.95f, -0.05f, -0.35f), Vec3(0.46f, 2.9f, 0.54f), Color(0xFF334155), effectiveYaw, manualPitch, cx, cy, worldScale)
          primitives += draw3DBox(Vec3(-0.3f, 1.4f, -0.2f), Vec3(1.55f, 0.45f, 0.52f), Color(0xFF475569), effectiveYaw, manualPitch, cx, cy, worldScale)
          // Coarse & fine dual focus knobs
          listOf(-0.42f, 0.42f).forEach { kz ->
            val knobP = rotateAndProject(Vec3(-0.95f, -0.85f, -0.35f + kz), effectiveYaw, manualPitch, cx, cy, worldScale)
            primitives += RenderPrimitive(knobP.z) {
              drawShadedSphere(Offset(knobP.x, knobP.y), 0.24f * worldScale * knobP.scale, Color(0xFF0F172A))
              drawShadedSphere(Offset(knobP.x, knobP.y), 0.13f * worldScale * knobP.scale, Color(0xFF94A3B8))
            }
          }
          // Mechanical stage + metal slide clips + glass specimen slide
          primitives += draw3DBox(Vec3(0.25f, -0.58f, 0f), Vec3(1.85f, 0.12f, 1.45f), Color(0xFF64748B), effectiveYaw, manualPitch, cx, cy, worldScale)
          primitives += draw3DBox(Vec3(0.25f, -0.49f, 0f), Vec3(1.05f, 0.04f, 0.42f), Color(0xFFBAE6FD), effectiveYaw, manualPitch, cx, cy, worldScale)
          primitives += draw3DBox(Vec3(-0.18f, -0.47f, 0.2f), Vec3(0.26f, 0.03f, 0.08f), Color(0xFFE2E8F0), effectiveYaw, manualPitch, cx, cy, worldScale)
          primitives += draw3DBox(Vec3(0.68f, -0.47f, -0.2f), Vec3(0.26f, 0.03f, 0.08f), Color(0xFFE2E8F0), effectiveYaw, manualPitch, cx, cy, worldScale)

          // Sub-stage condenser + illuminator housing glow
          primitives += draw3DBox(Vec3(0.25f, -0.92f, 0f), Vec3(0.7f, 0.26f, 0.7f), Color(0xFF1E293B), effectiveYaw, manualPitch, cx, cy, worldScale)
          val lampP = rotateAndProject(Vec3(0.25f, -1.26f, 0f), effectiveYaw, manualPitch, cx, cy, worldScale)
          primitives += RenderPrimitive(lampP.z) {
            drawShadedSphere(Offset(lampP.x, lampP.y), 0.24f * worldScale * lampP.scale, Color(0xFFFDE68A))
          }

          // Sliding optical body tube + flared eyecup + rotating nosepiece + 3 banded objectives
          val focusOffset = animatedFocus * 0.25f
          val tubeBottom = rotateAndProject(Vec3(0.25f, 0.35f + focusOffset, 0f), effectiveYaw, manualPitch, cx, cy, worldScale)
          val tubeTop = rotateAndProject(Vec3(0.25f, 1.75f + focusOffset, 0f), effectiveYaw, manualPitch, cx, cy, worldScale)
          val ocularTop = rotateAndProject(Vec3(0.25f, 2.28f + focusOffset, 0f), effectiveYaw, manualPitch, cx, cy, worldScale)
          primitives += RenderPrimitive((tubeBottom.z + tubeTop.z) * 0.5f) {
            drawShadedRod(Offset(tubeBottom.x, tubeBottom.y), Offset(tubeTop.x, tubeTop.y), 0.34f * worldScale, Color(0xFFE2E8F0))
            drawShadedRod(Offset(tubeTop.x, tubeTop.y), Offset(ocularTop.x, ocularTop.y), 0.22f * worldScale, Color(0xFF0F172A))
            drawShadedSphere(Offset(ocularTop.x, ocularTop.y), 0.16f * worldScale * ocularTop.scale, Color(0xFF334155))
          }
          primitives += draw3DBox(Vec3(0.25f, 0.34f + focusOffset, 0f), Vec3(0.75f, 0.14f, 0.55f), Color(0xFF0F172A), effectiveYaw, manualPitch, cx, cy, worldScale)
          listOf(-0.26f, 0.0f, 0.26f).forEachIndexed { idx, ox ->
            val objTop = rotateAndProject(Vec3(0.25f + ox, 0.28f + focusOffset, 0f), effectiveYaw, manualPitch, cx, cy, worldScale)
            val objTip = rotateAndProject(Vec3(0.25f + ox, (-0.02f - idx * 0.08f) + focusOffset, 0f), effectiveYaw, manualPitch, cx, cy, worldScale)
            val bandColor = when (idx) {
              0 -> Color(0xFFEF4444)
              1 -> Color(0xFFFACC15)
              else -> Color(0xFF3B82F6)
            }
            primitives += RenderPrimitive(objTip.z) {
              drawShadedRod(Offset(objTop.x, objTop.y), Offset(objTip.x, objTip.y), 0.13f * worldScale, Color(0xFFCBD5E1))
              drawShadedSphere(Offset(objTip.x, objTip.y), 0.07f * worldScale * objTip.scale, bandColor)
            }
          }
        }

        is SceneSpec.Gram -> {
          drawApertureField(cx, cy, worldScale * 4.5f, Color(0xFFF3E9F0))
          val r = Random(7)
          // 3 grape-like clusters of Staphylococcus (Gram-positive cocci)
          for (k in 0 until 3) {
            val clusterX = -2.2f + k * 0.42f - if (k == 2) 0.55f else 0f
            val clusterY = 1.55f - k * 1.65f
            for (i in 0 until 6) {
              val pos = Vec3(
                clusterX + (r.nextFloat() - 0.5f) * 1.25f,
                clusterY + (r.nextFloat() - 0.5f) * 1.05f,
                (r.nextFloat() - 0.5f) * 0.35f
              )
              val proj = rotateAndProject(pos, effectiveYaw, manualPitch, cx, cy, worldScale)
              primitives += RenderPrimitive(proj.z) {
                drawShadedSphere(Offset(proj.x, proj.y), 0.29f * worldScale * proj.scale, gramPosColor)
              }
            }
          }
          // 12 Bacilli rods (E. coli, Gram-negative)
          for (i in 0 until 12) {
            val bx = 0.7f + r.nextFloat() * 2.5f
            val by = (r.nextFloat() - 0.5f) * 4.6f
            val bz = (r.nextFloat() - 0.5f) * 0.3f
            val rot = r.nextFloat() * PI.toFloat()
            val halfLen = 0.38f
            val p1 = rotateAndProject(Vec3(bx - cos(rot) * halfLen, by - sin(rot) * halfLen, bz), effectiveYaw, manualPitch, cx, cy, worldScale)
            val p2 = rotateAndProject(Vec3(bx + cos(rot) * halfLen, by + sin(rot) * halfLen, bz), effectiveYaw, manualPitch, cx, cy, worldScale)
            primitives += RenderPrimitive((p1.z + p2.z) * 0.5f) {
              drawShadedRod(Offset(p1.x, p1.y), Offset(p2.x, p2.y), 0.24f * worldScale, gramNegColor)
            }
          }
        }

        is SceneSpec.Blood -> {
          drawApertureField(cx, cy, worldScale * 4.5f, Color(0xFFF6DEDE))
          val grid = useRbcGrid(3)
          grid.forEach { pos ->
            val proj = rotateAndProject(pos, effectiveYaw, manualPitch, cx, cy, worldScale)
            primitives += RenderPrimitive(proj.z) {
              val r = 0.52f * worldScale * proj.scale
              drawShadedSphere(Offset(proj.x, proj.y), r, Color(0xFFC0392B))
              drawCircle(color = Color(0xFF991B1B).copy(alpha = 0.45f), radius = r * 0.45f, center = Offset(proj.x, proj.y))
            }
          }
          // Multi-lobed WBC (Neutrophil)
          val wbcProj = rotateAndProject(Vec3(0.6f, 0.6f, 0.22f), effectiveYaw, manualPitch, cx, cy, worldScale)
          primitives += RenderPrimitive(wbcProj.z) {
            drawShadedSphere(Offset(wbcProj.x, wbcProj.y), 0.9f * worldScale * wbcProj.scale, Color(0xFF8B5CF6).copy(alpha = 0.88f))
          }
          for (i in 0 until 3) {
            val lobe = rotateAndProject(Vec3(0.25f + i * 0.42f, 0.35f + (i % 2) * 0.5f, 0.55f), effectiveYaw, manualPitch, cx, cy, worldScale)
            primitives += RenderPrimitive(lobe.z) {
              drawShadedSphere(Offset(lobe.x, lobe.y), 0.34f * worldScale * lobe.scale, Color(0xFF4C1D95))
            }
          }
          // Platelets
          listOf(-1.5f to 1.2f, 2.2f to -1.1f, -2.3f to -0.4f, 1.1f to -2.0f).forEach { (px, py) ->
            val pProj = rotateAndProject(Vec3(px, py, 0.15f), effectiveYaw, manualPitch, cx, cy, worldScale)
            primitives += RenderPrimitive(pProj.z) {
              drawShadedSphere(Offset(pProj.x, pProj.y), 0.15f * worldScale * pProj.scale, Color(0xFFB79AD6))
            }
          }
        }

        is SceneSpec.Malaria -> {
          val stage = spec.stage.coerceIn(0, 4)
          val grid = useRbcGrid(11)
          val rbcColor = when (stage) {
            0 -> Color(0xFFEFE3D6)
            1 -> Color(0xFFE6DCCD)
            else -> Color(0xFFE8A3B8) // Giemsa stain from stage 2
          }
          val fieldBg = if (stage >= 2) Color(0xFFF4EEF7) else Color(0xFFF7F1E8)
          drawApertureField(cx, cy, worldScale * 4.5f, fieldBg)

          grid.forEach { pos ->
            val proj = rotateAndProject(pos, effectiveYaw, manualPitch, cx, cy, worldScale)
            primitives += RenderPrimitive(proj.z) {
              drawShadedSphere(Offset(proj.x, proj.y), 0.52f * worldScale * proj.scale, rbcColor)
            }
          }

          if (stage >= 2) {
            val wbc = rotateAndProject(Vec3(2.3f, 1.5f, 0.15f), effectiveYaw, manualPitch, cx, cy, worldScale)
            primitives += RenderPrimitive(wbc.z) {
              drawShadedSphere(Offset(wbc.x, wbc.y), 0.85f * worldScale * wbc.scale, Color(0xFF6B3FA0))
            }
          }

          if (stage >= 3) {
            val ringIndices = listOf(3, 8, 14, 19, 23)
            ringIndices.forEach { idx ->
              grid.getOrNull(idx)?.let { cellPos ->
                val pulse = 1f + sin(animTime * 2f + cellPos.x) * 0.09f
                val rp = rotateAndProject(Vec3(cellPos.x, cellPos.y, 0.25f), effectiveYaw, manualPitch, cx, cy, worldScale)
                primitives += RenderPrimitive(rp.z) {
                  val ringRadius = 0.26f * worldScale * rp.scale * pulse
                  drawCircle(
                    color = Color(0xFF3A56D4),
                    radius = ringRadius,
                    center = Offset(rp.x, rp.y),
                    style = Stroke(width = (0.09f * worldScale).coerceAtLeast(3f))
                  )
                  drawCircle(
                    color = Color(0xFFC0172B),
                    radius = (0.09f * worldScale * rp.scale).coerceAtLeast(3f),
                    center = Offset(rp.x + ringRadius, rp.y)
                  )
                }
              }
            }
          }

          if (stage >= 4) {
            // Banana-shaped P. falciparum gametocyte + pigment granules
            val gPts = (0..10).map { step ->
              val a = -0.35f + (step / 10f) * (PI.toFloat() * 1.05f)
              val gx = -1.25f + cos(a) * 0.72f
              val gy = 0.2f + sin(a) * 0.72f
              rotateAndProject(Vec3(gx, gy, 0.35f), effectiveYaw, manualPitch, cx, cy, worldScale)
            }
            primitives += RenderPrimitive(gPts.first().z) {
              for (j in 0 until gPts.lastIndex) {
                drawShadedRod(
                  Offset(gPts[j].x, gPts[j].y),
                  Offset(gPts[j + 1].x, gPts[j + 1].y),
                  0.32f * worldScale,
                  Color(0xFF7A4FA8)
                )
              }
              listOf(2, 5, 8).forEach { k ->
                drawCircle(Color(0xFF6B4A1F), radius = 3.5f, center = Offset(gPts[k].x, gPts[k].y))
              }
            }
          }
        }

        is SceneSpec.Parasite -> {
          drawApertureField(cx, cy, worldScale * 4.5f, Color(0xFFF2EFE2))
          // Animated undulating segmented helminth worm
          val wormPts = (0 until 14).map { i ->
            val wx = -2.8f + i * 0.43f
            val wy = sin(animTime * 2.5f - i * 0.5f) * 0.48f
            rotateAndProject(Vec3(wx, wy, 0.1f), effectiveYaw, manualPitch, cx, cy, worldScale)
          }
          wormPts.forEachIndexed { i, pt ->
            primitives += RenderPrimitive(pt.z) {
              drawShadedSphere(Offset(pt.x, pt.y), (0.31f - i * 0.009f) * worldScale * pt.scale, Color(0xFFD9A066))
            }
          }
          // Helminth ova
          listOf(-1.9f to -2.1f, 0.3f to -2.4f, 2.1f to -1.9f).forEach { (ox, oy) ->
            val pulse = 1f + sin(animTime * 2f + ox) * 0.06f
            val op = rotateAndProject(Vec3(ox, oy, 0.05f), effectiveYaw, manualPitch, cx, cy, worldScale)
            primitives += RenderPrimitive(op.z) {
              val rw = 0.62f * worldScale * op.scale * pulse
              val rh = 0.42f * worldScale * op.scale * pulse
              drawOval(
                color = Color(0xFFC8A35A),
                topLeft = Offset(op.x - rw, op.y - rh),
                size = Size(rw * 2f, rh * 2f)
              )
              drawOval(
                color = Color(0xFF8C6B2E),
                topLeft = Offset(op.x - rw, op.y - rh),
                size = Size(rw * 2f, rh * 2f),
                style = Stroke(width = 2.5f)
              )
            }
          }
          // Protozoan cyst
          val cystP = rotateAndProject(Vec3(2.2f, 2.0f, 0.1f), effectiveYaw, manualPitch, cx, cy, worldScale)
          primitives += RenderPrimitive(cystP.z) {
            drawCircle(
              color = Color(0xFF3A56D4),
              radius = 0.45f * worldScale * cystP.scale,
              center = Offset(cystP.x, cystP.y),
              style = Stroke(width = (0.12f * worldScale).coerceAtLeast(3.5f))
            )
          }
        }

        is SceneSpec.BloodGroup -> {
          val stage = spec.stage.coerceIn(0, 3)
          val pattern = spec.pattern
          // Glass slide
          primitives += draw3DBox(Vec3(0f, -0.15f, 0f), Vec3(6.8f, 0.16f, 2.7f), Color(0xFFCFE8EF), effectiveYaw, manualPitch, cx, cy, worldScale)

          val dropDefs = listOf(
            Triple(-2.1f, Color(0xFF3B82F6), pattern.a),
            Triple(0.0f, Color(0xFFFACC15), pattern.b),
            Triple(2.1f, Color(0xFFE2E8F0), pattern.d)
          )
          val clumpRng = Random(5)
          val clumpOffsets = List(9) { (clumpRng.nextFloat() - 0.5f) * 0.9f to (clumpRng.nextFloat() - 0.5f) * 0.6f }

          dropDefs.forEach { (dx, reagentColor, hasAgglutination) ->
            if (stage in 1..2) {
              val dp = rotateAndProject(Vec3(dx, 0.05f, 0f), effectiveYaw, manualPitch, cx, cy, worldScale)
              primitives += RenderPrimitive(dp.z) {
                drawShadedSphere(Offset(dp.x, dp.y), 0.65f * worldScale * dp.scale, Color(0xFFB3261E))
              }
            }
            if (stage == 2) {
              val rp = rotateAndProject(Vec3(dx, 0.68f, 0f), effectiveYaw, manualPitch, cx, cy, worldScale)
              primitives += RenderPrimitive(rp.z) {
                drawShadedSphere(Offset(rp.x, rp.y), 0.24f * worldScale * rp.scale, reagentColor)
              }
            }
            if (stage >= 3) {
              if (hasAgglutination) {
                clumpOffsets.forEach { (cxOff, czOff) ->
                  val cp = rotateAndProject(Vec3(dx + cxOff, 0.1f, czOff), effectiveYaw, manualPitch, cx, cy, worldScale)
                  primitives += RenderPrimitive(cp.z) {
                    drawShadedSphere(Offset(cp.x, cp.y), 0.18f * worldScale * cp.scale, Color(0xFF8E1C16))
                  }
                }
              } else {
                val sp = rotateAndProject(Vec3(dx, 0.05f, 0f), effectiveYaw, manualPitch, cx, cy, worldScale)
                primitives += RenderPrimitive(sp.z) {
                  drawShadedSphere(Offset(sp.x, sp.y), 0.66f * worldScale * sp.scale, Color(0xFFD0453B))
                }
              }
            }
          }
        }

        is SceneSpec.LabVessel -> {
          // Soft radial ground contact shadow + multi-part bench platform + rubber feet
          val shadowCenter = rotateAndProject(Vec3(0f, -1.94f, 0f), effectiveYaw, manualPitch, cx, cy, worldScale)
          primitives += RenderPrimitive(-9.5f) {
            drawContactShadow(
              center = Offset(shadowCenter.x, shadowCenter.y),
              radiusX = 2.6f * worldScale,
              radiusY = 0.78f * worldScale
            )
          }
          listOf(-1.45f to -1.15f, 1.45f to -1.15f, -1.45f to 1.15f, 1.45f to 1.15f).forEach { (fx, fz) ->
            primitives += draw3DBox(Vec3(fx, -1.89f, fz), Vec3(0.28f, 0.1f, 0.28f), Color(0xFF020617), effectiveYaw, manualPitch, cx, cy, worldScale)
          }
          primitives += draw3DBox(
            Vec3(0f, -1.74f, 0f),
            Vec3(3.4f, 0.20f, 2.8f),
            Color(0xFF1E293B),
            effectiveYaw,
            manualPitch,
            cx,
            cy,
            worldScale
          )
          // Ceramic heat-pad / magnetic stir plate top
          primitives += draw3DBox(
            Vec3(0f, -1.61f, 0f),
            Vec3(2.4f, 0.08f, 2.1f),
            Color(0xFFE2E8F0),
            effectiveYaw,
            manualPitch,
            cx,
            cy,
            worldScale
          )

          if (spec.isHeating) {
            // Composite Bunsen Burner (cast base, air collar, brass barrel, tripod legs + gauze ring + dual-cone flame)
            primitives += draw3DBox(Vec3(0f, -1.52f, 0f), Vec3(0.95f, 0.1f, 0.95f), Color(0xFF334155), effectiveYaw, manualPitch, cx, cy, worldScale)
            val collarP = rotateAndProject(Vec3(0f, -1.40f, 0f), effectiveYaw, manualPitch, cx, cy, worldScale)
            val barrelTop = rotateAndProject(Vec3(0f, -1.18f, 0f), effectiveYaw, manualPitch, cx, cy, worldScale)
            primitives += RenderPrimitive(collarP.z) {
              drawShadedRod(Offset(collarP.x, collarP.y), Offset(barrelTop.x, barrelTop.y), 0.18f * worldScale, Color(0xFFD97706))
              drawShadedSphere(Offset(collarP.x, collarP.y), 0.16f * worldScale * collarP.scale, Color(0xFF64748B))
            }
            // Tripod support legs + gauze ring
            for (leg in 0 until 3) {
              val ang = leg * (2.0 * PI / 3.0).toFloat()
              val legBot = rotateAndProject(Vec3(cos(ang) * 1.15f, -1.56f, sin(ang) * 1.15f), effectiveYaw, manualPitch, cx, cy, worldScale)
              val legTop = rotateAndProject(Vec3(cos(ang) * 0.95f, -0.78f, sin(ang) * 0.95f), effectiveYaw, manualPitch, cx, cy, worldScale)
              primitives += RenderPrimitive((legBot.z + legTop.z) * 0.5f) {
                drawShadedRod(Offset(legBot.x, legBot.y), Offset(legTop.x, legTop.y), 0.07f * worldScale, Color(0xFF475569))
              }
            }
            primitives += draw3DBox(Vec3(0f, -0.78f, 0f), Vec3(2.0f, 0.05f, 2.0f), Color(0xFF94A3B8), effectiveYaw, manualPitch, cx, cy, worldScale)

            // Animated inner blue + outer amber Bunsen flame
            val flameHeight = 0.44f + sin(animTime * 4f) * 0.07f
            val fBase = rotateAndProject(Vec3(0f, -1.16f, 0f), effectiveYaw, manualPitch, cx, cy, worldScale)
            val fTip = rotateAndProject(Vec3(0f, -1.16f + flameHeight, 0f), effectiveYaw, manualPitch, cx, cy, worldScale)
            val fInner = rotateAndProject(Vec3(0f, -1.16f + flameHeight * 0.55f, 0f), effectiveYaw, manualPitch, cx, cy, worldScale)
            primitives += RenderPrimitive(fBase.z + 0.05f) {
              drawShadedRod(Offset(fBase.x, fBase.y), Offset(fTip.x, fTip.y), 0.30f * worldScale, Color(0xFF38BDF8))
              drawShadedRod(Offset(fBase.x, fBase.y), Offset(fInner.x, fInner.y), 0.16f * worldScale, Color(0xFFE0F2FE))
              drawShadedSphere(Offset(fBase.x, fBase.y), 0.16f * worldScale * fBase.scale, Color(0xFFF59E0B))
            }
          }

          val isConical = spec.vesselLabel.contains("Conical", ignoreCase = true)
          val isPetri = spec.vesselLabel.contains("Petri", ignoreCase = true)
          val baseY = if (spec.isHeating) -0.74f else -1.55f
          val vesselHeight = if (isPetri) 0.55f else 2.55f
          val bottomRadius = if (isPetri) 1.55f else 1.25f
          val topRadius = if (isConical) 0.44f else bottomRadius

          // Lathe-profiled glassware rings (curved Erlenmeyer shoulder + flared top rim)
          val ringCount = if (isPetri) 4 else 9
          fun radiusAt(t: Float): Float {
            return when {
              isConical && t > 0.72f -> topRadius + (if (t > 0.94f) 0.07f else 0f)
              isConical -> {
                val u = (t / 0.72f).coerceIn(0f, 1f)
                bottomRadius + (topRadius - bottomRadius) * (u * u * (3f - 2f * u))
              }
              else -> bottomRadius + (if (t > 0.94f) 0.05f else 0f)
            }
          }

          for (rIdx in 0 until ringCount) {
            val t = rIdx.toFloat() / (ringCount - 1).coerceAtLeast(1)
            val y = baseY + t * vesselHeight
            val r = radiusAt(t)
            val segs = 18
            val ringPts = (0 until segs).map { sIdx ->
              val ang = (sIdx.toFloat() / segs) * (2.0 * PI).toFloat()
              rotateAndProject(Vec3(cos(ang) * r, y, sin(ang) * r), effectiveYaw, manualPitch, cx, cy, worldScale)
            }
            primitives += RenderPrimitive(ringPts.map { it.z }.average().toFloat()) {
              for (sIdx in 0 until segs) {
                val p1 = ringPts[sIdx]
                val p2 = ringPts[(sIdx + 1) % segs]
                drawLine(
                  color = Color(0xFFBAE6FD).copy(alpha = if (rIdx == ringCount - 1 || rIdx == 0) 0.78f else 0.25f),
                  start = Offset(p1.x, p1.y),
                  end = Offset(p2.x, p2.y),
                  strokeWidth = if (rIdx == ringCount - 1) 2.8f else 1.3f
                )
              }
            }
          }

          // Vertical glass ribs + graduation tick marks
          for (rib in 0 until 4) {
            val ang = (rib.toFloat() / 4f) * (2.0 * PI).toFloat()
            val pBot = rotateAndProject(Vec3(cos(ang) * radiusAt(0f), baseY, sin(ang) * radiusAt(0f)), effectiveYaw, manualPitch, cx, cy, worldScale)
            val pMid = rotateAndProject(Vec3(cos(ang) * radiusAt(0.55f), baseY + vesselHeight * 0.55f, sin(ang) * radiusAt(0.55f)), effectiveYaw, manualPitch, cx, cy, worldScale)
            val pTop = rotateAndProject(Vec3(cos(ang) * radiusAt(1f), baseY + vesselHeight, sin(ang) * radiusAt(1f)), effectiveYaw, manualPitch, cx, cy, worldScale)
            primitives += RenderPrimitive((pBot.z + pTop.z) * 0.5f) {
              drawLine(color = Color(0xFFBAE6FD).copy(alpha = 0.45f), start = Offset(pBot.x, pBot.y), end = Offset(pMid.x, pMid.y), strokeWidth = 1.6f)
              drawLine(color = Color(0xFFBAE6FD).copy(alpha = 0.52f), start = Offset(pMid.x, pMid.y), end = Offset(pTop.x, pTop.y), strokeWidth = 1.8f)
            }
          }

          // Spinning PTFE magnetic stir bar capsule at bottom when stirrer is active
          if (spec.isStirring && !isPetri) {
            val spinAng = animTime * 8f
            val stirHalf = 0.34f
            val sb1 = rotateAndProject(Vec3(-cos(spinAng) * stirHalf, baseY + 0.1f, -sin(spinAng) * stirHalf), effectiveYaw, manualPitch, cx, cy, worldScale)
            val sb2 = rotateAndProject(Vec3(cos(spinAng) * stirHalf, baseY + 0.1f, sin(spinAng) * stirHalf), effectiveYaw, manualPitch, cx, cy, worldScale)
            primitives += RenderPrimitive((sb1.z + sb2.z) * 0.5f - 0.05f) {
              drawShadedRod(Offset(sb1.x, sb1.y), Offset(sb2.x, sb2.y), 0.13f * worldScale, Color.White)
            }
          }

          // Liquid spheres inside vessel
          val fill = spec.fillFraction.coerceIn(0.0f, 0.92f)
          if (fill > 0.02f) {
            val liquidLayers = ((fill * 5f).toInt()).coerceIn(1, 4)
            val liqColor = if (spec.liquidColor.alpha < 0.25f) Color(0xFF38BDF8).copy(alpha = 0.78f) else spec.liquidColor
            for (lIdx in 0 until liquidLayers) {
              val lt = (lIdx + 0.5f) / (liquidLayers + 1.2f)
              val ly = baseY + 0.22f + lt * vesselHeight * fill
              val lr = radiusAt(lt * fill) * 0.64f
              val wobble = if (spec.isStirring) sin(animTime * 3f + lIdx) * 0.12f else 0f
              val lp = rotateAndProject(Vec3(wobble, ly, 0f), effectiveYaw, manualPitch, cx, cy, worldScale)
              primitives += RenderPrimitive(lp.z) {
                drawShadedSphere(Offset(lp.x, lp.y), lr * worldScale * lp.scale, liqColor)
              }
            }
          }

          // Precipitate granules settled at base
          if (spec.hasPrecipitate) {
            val rng = Random(21)
            for (pIdx in 0 until 8) {
              val px = (rng.nextFloat() - 0.5f) * bottomRadius * 1.1f
              val pz = (rng.nextFloat() - 0.5f) * bottomRadius * 1.1f
              val pp = rotateAndProject(Vec3(px, baseY + 0.14f, pz), effectiveYaw, manualPitch, cx, cy, worldScale)
              primitives += RenderPrimitive(pp.z + 0.05f) {
                drawShadedSphere(Offset(pp.x, pp.y), 0.18f * worldScale * pp.scale, spec.precipitateColor)
              }
            }
          }

          // Rising gas bubbles when effervescing
          if (spec.isEffervescing) {
            for (bIdx in 0 until 7) {
              val phase = ((animTime / (2.0 * PI).toFloat()) + bIdx * 0.14f) % 1.0f
              val bx = cos(bIdx * 1.7f) * 0.45f
              val bz = sin(bIdx * 2.1f) * 0.45f
              val by = baseY + 0.2f + phase * vesselHeight * 0.85f
              val bp = rotateAndProject(Vec3(bx, by, bz), effectiveYaw, manualPitch, cx, cy, worldScale)
              primitives += RenderPrimitive(bp.z + 0.1f) {
                drawCircle(
                  color = Color.White.copy(alpha = 0.85f),
                  radius = 0.11f * worldScale * bp.scale,
                  center = Offset(bp.x, bp.y),
                  style = Stroke(width = 2f)
                )
              }
            }
          }
        }
      }

      primitives.sortedBy { it.z }.forEach { it.draw(this) }
    }

    // Scene Label Overlay
    Surface(
      color = Color(0xCC000000),
      shape = RoundedCornerShape(8.dp),
      modifier = Modifier
        .align(Alignment.TopStart)
        .padding(10.dp)
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
      ) {
        Icon(
          imageVector = Icons.Default.ViewInAr,
          contentDescription = null,
          tint = Teal500,
          modifier = Modifier.size(13.dp)
        )
        Spacer(modifier = Modifier.width(5.dp))
        Text(
          text = sceneBadge,
          fontSize = 9.5.sp,
          fontFamily = FontFamily.Monospace,
          fontWeight = FontWeight.Bold,
          color = Teal500
        )
      }
    }

    // Zoom & Reset 3D controls
    Row(
      horizontalArrangement = Arrangement.spacedBy(4.dp),
      modifier = Modifier
        .align(Alignment.TopEnd)
        .padding(8.dp)
    ) {
      Surface(
        color = Color(0xB30F172A),
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(1.dp, Color(0xFF334155))
      ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          IconButton(
            onClick = { targetZoom = (targetZoom - 0.15f).coerceAtLeast(0.65f) },
            modifier = Modifier.size(36.dp)
          ) {
            Icon(Icons.Default.Remove, contentDescription = "Zoom out 3D", tint = Color.White, modifier = Modifier.size(16.dp))
          }
          IconButton(
            onClick = { targetZoom = (targetZoom + 0.15f).coerceAtMost(1.6f) },
            modifier = Modifier.size(36.dp)
          ) {
            Icon(Icons.Default.Add, contentDescription = "Zoom in 3D", tint = Color.White, modifier = Modifier.size(16.dp))
          }
          IconButton(
            onClick = {
              targetZoom = 1.0f
              targetYaw = when (spec) {
                is SceneSpec.Microscope -> 0.55f
                is SceneSpec.BloodGroup -> 0.08f
                is SceneSpec.LabVessel -> 0.42f
                else -> 0f
              }
              targetPitch = when (spec) {
                is SceneSpec.Microscope -> 0.35f
                is SceneSpec.BloodGroup -> 0.58f
                is SceneSpec.LabVessel -> 0.28f
                else -> 0.08f
              }
            },
            modifier = Modifier.size(36.dp)
          ) {
            Icon(Icons.Default.Refresh, contentDescription = "Reset 3D camera", tint = Teal500, modifier = Modifier.size(16.dp))
          }
        }
      }
    }

    // Blood grouping slide labels
    if (spec is SceneSpec.BloodGroup && spec.stage >= 1) {
      Row(
        horizontalArrangement = Arrangement.SpaceEvenly,
        modifier = Modifier
          .align(Alignment.BottomCenter)
          .fillMaxWidth()
          .padding(horizontal = 10.dp, vertical = 10.dp)
      ) {
        val entries = listOf(
          "Anti-A" to spec.pattern.a,
          "Anti-B" to spec.pattern.b,
          "Anti-D" to spec.pattern.d
        )
        entries.forEach { (label, clumped) ->
          Surface(
            color = Color(0xE6FFFFFF),
            shape = RoundedCornerShape(6.dp)
          ) {
            Text(
              text = if (spec.stage >= 3) "$label: ${if (clumped) "clump" else "clear"}" else label,
              fontSize = 10.sp,
              fontWeight = FontWeight.Bold,
              color = if (spec.stage >= 3 && clumped) Color(0xFFB91C1C) else Navy900,
              modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
            )
          }
        }
      }
    } else {
      // Gesture hint / R10 Medical Safety label
      Surface(
        color = Color(0xB30F172A),
        shape = RoundedCornerShape(6.dp),
        modifier = Modifier
          .align(Alignment.BottomStart)
          .padding(10.dp)
      ) {
        Text(
          text = if (isClinicalHealthScene) {
            "Simulated values for learning • Drag to tilt"
          } else {
            "Drag to rotate 3D view"
          },
          fontSize = 9.5.sp,
          color = Color(0xFFCBD5E1),
          modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
      }
    }
  }
}

private fun DrawScope.drawApertureField(cx: Float, cy: Float, radius: Float, bg: Color) {
  drawCircle(
    brush = Brush.radialGradient(
      colors = listOf(Color.White.copy(alpha = 0.9f), bg, lerp(bg, Color.Black, 0.18f)),
      center = Offset(cx, cy),
      radius = radius
    ),
    radius = radius,
    center = Offset(cx, cy)
  )
  drawCircle(
    color = Color(0xFF020617),
    radius = radius,
    center = Offset(cx, cy),
    style = Stroke(width = 10f)
  )
}

/**
 * Mirrors ExperimentViewport.tsx: wraps any existing 2D simulation area with a 2D / 3D segmented toggle.
 * Preserves the user's choice in SharedPreferences ("scientia-view").
 */
@Composable
fun ExperimentViewportContainer(
  experimentId: String,
  title: String = "",
  sceneOverride: SceneSpec? = null,
  height: Dp = 300.dp,
  modifier: Modifier = Modifier,
  content2d: @Composable () -> Unit
) {
  val context = LocalContext.current
  val prefs = remember { context.getSharedPreferences("scientia_prefs", Context.MODE_PRIVATE) }
  var mode by remember {
    mutableStateOf(prefs.getString("scientia-view", "2d") ?: "2d")
  }

  fun pickMode(next: String) {
    mode = next
    prefs.edit().putString("scientia-view", next).apply()
  }

  Column(modifier = modifier.fillMaxWidth()) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 12.dp, vertical = 6.dp)
    ) {
      Row(
        modifier = Modifier
          .clip(CircleShape)
          .background(Color(0xFFE2E8F0))
          .padding(3.dp)
          .testTag("experiment_viewport_toggle")
      ) {
        listOf("2d" to "2D Bench", "3d" to "3D View").forEach { (key, label) ->
          val selected = mode == key
          Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
              .clip(CircleShape)
              .background(if (selected) Color(0xFF0F766E) else Color.Transparent)
              .clickable { pickMode(key) }
              .padding(horizontal = 14.dp, vertical = 8.dp)
              .testTag("viewport_tab_$key")
          ) {
            Text(
              text = label,
              fontSize = 12.sp,
              fontWeight = FontWeight.Bold,
              color = if (selected) Color.White else Color(0xFF475569)
            )
          }
        }
      }

      Text(
        text = if (mode == "3d") "Interactive 3D" else "Live 60 FPS 2D",
        fontSize = 11.sp,
        fontWeight = FontWeight.SemiBold,
        color = Color(0xFF64748B)
      )
    }

    if (mode == "2d") {
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .height(height)
      ) {
        content2d()
      }
    } else {
      ThreeViewportCompose(
        experimentId = experimentId,
        title = title,
        scene = sceneOverride,
        height = height,
        modifier = Modifier.padding(horizontal = 12.dp)
      )
    }
  }
}
