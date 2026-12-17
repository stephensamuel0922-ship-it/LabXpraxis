package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.engine.AtomStatus
import com.example.engine.BondCategory
import com.example.engine.BondInspection
import com.example.engine.BondingAnalysis
import com.example.engine.MolecularBondingEngine
import com.example.engine.WorkbenchAtom
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

@Composable
fun MolecularBondingCanvas(
  atoms: List<WorkbenchAtom>,
  analysis: BondingAnalysis,
  selectedAtomId: Int?,
  showLonePairs: Boolean,
  showDipoles: Boolean,
  onTapAtom: (Int) -> Unit,
  onMoveAtom: (atomId: Int, newXNorm: Float, newYNorm: Float) -> Unit,
  modifier: Modifier = Modifier
) {
  val latestAtoms by rememberUpdatedState(atoms)
  val latestOnTap by rememberUpdatedState(onTapAtom)
  val latestOnMove by rememberUpdatedState(onMoveAtom)

  var draggingAtomId by remember { mutableStateOf<Int?>(null) }

  Box(
    modifier = modifier
      .fillMaxWidth()
      .height(310.dp)
      .clip(RoundedCornerShape(18.dp))
      .background(
        Brush.radialGradient(
          colors = listOf(Color(0xFF0E233F), Color(0xFF071426))
        )
      )
      .border(1.dp, Color(0xFF1E3A5F), RoundedCornerShape(18.dp))
      .testTag("molecular_bonding_canvas")
  ) {
    Canvas(
      modifier = Modifier
        .fillMaxSize()
        .pointerInput(Unit) {
          detectTapGestures { tapOffset ->
            val w = size.width.toFloat().coerceAtLeast(1f)
            val h = size.height.toFloat().coerceAtLeast(1f)
            val hitRadius = (minOf(w, h) * 0.115f).coerceAtLeast(44f)
            val hit = latestAtoms.minByOrNull { atom ->
              hypot(atom.xNorm * w - tapOffset.x, atom.yNorm * h - tapOffset.y)
            }
            if (hit != null) {
              val dist = hypot(hit.xNorm * w - tapOffset.x, hit.yNorm * h - tapOffset.y)
              if (dist <= hitRadius) {
                latestOnTap(hit.id)
              }
            }
          }
        }
        .pointerInput(Unit) {
          detectDragGestures(
            onDragStart = { startOffset ->
              val w = size.width.toFloat().coerceAtLeast(1f)
              val h = size.height.toFloat().coerceAtLeast(1f)
              val hitRadius = (minOf(w, h) * 0.12f).coerceAtLeast(46f)
              val hit = latestAtoms.minByOrNull { atom ->
                hypot(atom.xNorm * w - startOffset.x, atom.yNorm * h - startOffset.y)
              }
              draggingAtomId = if (hit != null && hypot(hit.xNorm * w - startOffset.x, hit.yNorm * h - startOffset.y) <= hitRadius) {
                hit.id
              } else {
                null
              }
            },
            onDragEnd = { draggingAtomId = null },
            onDragCancel = { draggingAtomId = null },
            onDrag = { change, dragAmount ->
              val activeId = draggingAtomId ?: return@detectDragGestures
              change.consume()
              val atom = latestAtoms.find { it.id == activeId } ?: return@detectDragGestures
              val w = size.width.toFloat().coerceAtLeast(1f)
              val h = size.height.toFloat().coerceAtLeast(1f)
              latestOnMove(
                activeId,
                atom.xNorm + dragAmount.x / w,
                atom.yNorm + dragAmount.y / h
              )
            }
          )
        }
    ) {
      drawLabDraftingGrid()

      val atomMap = atoms.associateBy { it.id }
      val baseRadius = (minOf(size.width, size.height) * 0.088f).coerceIn(22f, 36f)

      // 1. Draw all bonds beneath atoms
      analysis.bondInspections.forEach { inspection ->
        val atomA = atomMap[inspection.bond.atomAId] ?: return@forEach
        val atomB = atomMap[inspection.bond.atomBId] ?: return@forEach
        drawChemicalBond(
          pA = Offset(atomA.xNorm * size.width, atomA.yNorm * size.height),
          pB = Offset(atomB.xNorm * size.width, atomB.yNorm * size.height),
          inspection = inspection,
          showDipoles = showDipoles,
          atomAId = atomA.id
        )
      }

      // 2. Draw all atoms, lone pairs, and octet stability rings
      atoms.forEach { atom ->
        val center = Offset(atom.xNorm * size.width, atom.yNorm * size.height)
        val status = analysis.atomStatuses[atom.id]
        val spec = status?.spec ?: MolecularBondingEngine.specFor(atom.symbol)
        val radius = baseRadius * spec.radiusFactor

        // Find occupied angles from bonds so lone pairs avoid colliding with bonds
        val bondAngles = analysis.bondInspections.mapNotNull { insp ->
          when (atom.id) {
            insp.bond.atomAId -> atomMap[insp.bond.atomBId]?.let { other ->
              atan2(other.yNorm * size.height - center.y, other.xNorm * size.width - center.x)
            }
            insp.bond.atomBId -> atomMap[insp.bond.atomAId]?.let { other ->
              atan2(other.yNorm * size.height - center.y, other.xNorm * size.width - center.x)
            }
            else -> null
          }
        }

        if (showLonePairs && status != null && status.lonePairs > 0) {
          drawLonePairs(
            center = center,
            atomRadius = radius,
            lonePairCount = status.lonePairs,
            occupiedAngles = bondAngles
          )
        }

        drawAtomSphere(
          center = center,
          radius = radius,
          symbol = atom.symbol,
          baseColor = Color(spec.colorHex),
          isSelected = atom.id == selectedAtomId,
          status = status
        )
      }
    }

    // Top-left interactive hint pill
    Text(
      text = if (atoms.isEmpty()) {
        "Tap an element below to begin"
      } else {
        "Drag atoms • Tap two atoms to bond"
      },
      color = Color(0xFF94A3B8),
      fontSize = 11.sp,
      fontWeight = FontWeight.Medium,
      modifier = Modifier
        .align(Alignment.TopStart)
        .padding(horizontal = 12.dp, vertical = 8.dp)
    )

    // Top-right formula badge
    if (atoms.isNotEmpty()) {
      Box(
        modifier = Modifier
          .align(Alignment.TopEnd)
          .padding(8.dp)
          .clip(RoundedCornerShape(10.dp))
          .background(Color(0xCC0A1931))
          .border(
            1.dp,
            if (analysis.allAtomsSatisfied && analysis.isConnected) Color(0xFF10B981) else Color(0xFF334155),
            RoundedCornerShape(10.dp)
          )
          .padding(horizontal = 10.dp, vertical = 4.dp)
      ) {
        Text(
          text = analysis.formattedFormula,
          color = if (analysis.allAtomsSatisfied && analysis.isConnected) Color(0xFF34D399) else Color.White,
          fontSize = 14.sp,
          fontWeight = FontWeight.Bold
        )
      }
    }
  }
}

private fun DrawScope.drawLabDraftingGrid() {
  val step = 36f
  val gridColor = Color(0x1638BDF8)
  var x = step
  while (x < size.width) {
    drawLine(gridColor, Offset(x, 0f), Offset(x, size.height), strokeWidth = 1f)
    x += step
  }
  var y = step
  while (y < size.height) {
    drawLine(gridColor, Offset(0f, y), Offset(size.width, y), strokeWidth = 1f)
    y += step
  }
}

private fun DrawScope.drawChemicalBond(
  pA: Offset,
  pB: Offset,
  inspection: BondInspection,
  showDipoles: Boolean,
  atomAId: Int
) {
  val dx = pB.x - pA.x
  val dy = pB.y - pA.y
  val dist = hypot(dx, dy).coerceAtLeast(1f)
  val nx = -dy / dist
  val ny = dx / dist

  when (inspection.category) {
    BondCategory.IONIC -> {
      // Electrostatic attraction dashed arc + transfer glow
      drawLine(
        color = Color(0xFFF59E0B),
        start = pA,
        end = pB,
        strokeWidth = 4.5f,
        cap = StrokeCap.Round,
        pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 10f), 0f)
      )
    }
    BondCategory.POLAR_COVALENT, BondCategory.NONPOLAR_COVALENT -> {
      val lineColor = if (inspection.category == BondCategory.POLAR_COVALENT) {
        Color(0xFF38BDF8)
      } else {
        Color(0xFFCBD5E1)
      }
      val order = inspection.bond.order
      val offsets = when (order) {
        2 -> listOf(-7.5f, 7.5f)
        3 -> listOf(-12f, 0f, 12f)
        else -> listOf(0f)
      }
      offsets.forEach { shift ->
        val ox = nx * shift
        val oy = ny * shift
        drawLine(
          color = lineColor.copy(alpha = 0.28f),
          start = Offset(pA.x + ox, pA.y + oy),
          end = Offset(pB.x + ox, pB.y + oy),
          strokeWidth = 9f,
          cap = StrokeCap.Round
        )
        drawLine(
          color = lineColor,
          start = Offset(pA.x + ox, pA.y + oy),
          end = Offset(pB.x + ox, pB.y + oy),
          strokeWidth = 4.2f,
          cap = StrokeCap.Round
        )
      }

      // Draw dipole vector arrow toward the more electronegative atom
      if (showDipoles && inspection.category == BondCategory.POLAR_COVALENT && inspection.moreElectronegativeAtomId != null) {
        val towardB = inspection.moreElectronegativeAtomId != atomAId
        val mid = Offset((pA.x + pB.x) / 2f, (pA.y + pB.y) / 2f)
        val dirX = if (towardB) dx / dist else -dx / dist
        val dirY = if (towardB) dy / dist else -dy / dist
        val arrowLen = (dist * 0.20f).coerceIn(14f, 26f)
        val offsetSide = if (order >= 2) 22f else 15f
        val base = Offset(mid.x + nx * offsetSide - dirX * (arrowLen / 2f), mid.y + ny * offsetSide - dirY * (arrowLen / 2f))
        val tip = Offset(mid.x + nx * offsetSide + dirX * (arrowLen / 2f), mid.y + ny * offsetSide + dirY * (arrowLen / 2f))
        val dipoleColor = Color(0xFFFBBF24)
        drawLine(dipoleColor, base, tip, strokeWidth = 2.6f, cap = StrokeCap.Round)
        // Crossbar on tail (δ+ sign)
        val crossPos = Offset(base.x + dirX * 5f, base.y + dirY * 5f)
        drawLine(
          dipoleColor,
          Offset(crossPos.x - nx * 5f, crossPos.y - ny * 5f),
          Offset(crossPos.x + nx * 5f, crossPos.y + ny * 5f),
          strokeWidth = 2.2f
        )
        // Arrowhead at tip (δ-)
        val head1 = Offset(tip.x - dirX * 7f + nx * 4.5f, tip.y - dirY * 7f + ny * 4.5f)
        val head2 = Offset(tip.x - dirX * 7f - nx * 4.5f, tip.y - dirY * 7f - ny * 4.5f)
        drawLine(dipoleColor, tip, head1, strokeWidth = 2.4f, cap = StrokeCap.Round)
        drawLine(dipoleColor, tip, head2, strokeWidth = 2.4f, cap = StrokeCap.Round)
      }
    }
  }
}

private fun DrawScope.drawLonePairs(
  center: Offset,
  atomRadius: Float,
  lonePairCount: Int,
  occupiedAngles: List<Float>
) {
  val candidates = (0 until 12).map { it * (2f * PI.toFloat() / 12f) - PI.toFloat() / 2f }
  val chosenAngles = mutableListOf<Float>()
  val taken = occupiedAngles.toMutableList()

  repeat(lonePairCount.coerceAtMost(4)) {
    val best = candidates.maxByOrNull { angle ->
      if (taken.isEmpty()) 10f
      else taken.minOf { occ ->
        var diff = absAngleDiff(angle, occ)
        diff
      }
    } ?: 0f
    chosenAngles.add(best)
    taken.add(best)
  }

  val orbitRadius = atomRadius + 10f
  chosenAngles.forEach { angle ->
    val pairSpread = 0.22f
    val dot1 = Offset(
      center.x + cos(angle - pairSpread) * orbitRadius,
      center.y + sin(angle - pairSpread) * orbitRadius
    )
    val dot2 = Offset(
      center.x + cos(angle + pairSpread) * orbitRadius,
      center.y + sin(angle + pairSpread) * orbitRadius
    )
    drawCircle(color = Color(0xFF00E5FF), radius = 3.2f, center = dot1)
    drawCircle(color = Color(0xFF00E5FF), radius = 3.2f, center = dot2)
  }
}

private fun absAngleDiff(a: Float, b: Float): Float {
  var d = (a - b) % (2f * PI.toFloat())
  if (d > PI.toFloat()) d -= 2f * PI.toFloat()
  if (d < -PI.toFloat()) d += 2f * PI.toFloat()
  return kotlin.math.abs(d)
}

private fun DrawScope.drawAtomSphere(
  center: Offset,
  radius: Float,
  symbol: String,
  baseColor: Color,
  isSelected: Boolean,
  status: AtomStatus?
) {
  // Selection or Octet Satisfaction Glow Ring
  if (isSelected) {
    drawCircle(
      color = Color(0xFF00E5FF).copy(alpha = 0.28f),
      radius = radius + 11f,
      center = center
    )
    drawCircle(
      color = Color(0xFF00E5FF),
      radius = radius + 5f,
      center = center,
      style = Stroke(width = 3f)
    )
  } else if (status?.formalOctetSatisfied == true) {
    drawCircle(
      color = Color(0xFF10B981).copy(alpha = 0.65f),
      radius = radius + 3.5f,
      center = center,
      style = Stroke(width = 2.2f)
    )
  }

  // 3D CPK-shaded sphere
  val highlightCenter = Offset(center.x - radius * 0.30f, center.y - radius * 0.32f)
  drawCircle(
    brush = Brush.radialGradient(
      colors = listOf(Color.White.copy(alpha = 0.92f), baseColor, baseColor.copy(alpha = 0.72f)),
      center = highlightCenter,
      radius = radius * 1.45f
    ),
    radius = radius,
    center = center
  )
  drawCircle(
    color = Color.White.copy(alpha = 0.35f),
    radius = radius,
    center = center,
    style = Stroke(width = 1.4f)
  )

  // Element symbol + ionic charge badge
  val labelText = when {
    status != null && status.ionicCharge > 0 -> "$symbol⁺"
    status != null && status.ionicCharge < 0 -> "$symbol⁻"
    else -> symbol
  }
  val textColor = if (symbol == "H" || symbol == "S") android.graphics.Color.parseColor("#0F172A") else android.graphics.Color.WHITE
  val paint = android.graphics.Paint().apply {
    isAntiAlias = true
    color = textColor
    textAlign = android.graphics.Paint.Align.CENTER
    textSize = radius * 0.86f
    isFakeBoldText = true
  }
  val textY = center.y - (paint.descent() + paint.ascent()) / 2f
  drawContext.canvas.nativeCanvas.drawText(labelText, center.x, textY, paint)
}
