package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Grain
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.ShowChart
import androidx.compose.material.icons.filled.Thermostat
import androidx.compose.material.icons.filled.Timeline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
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
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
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
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.random.Random

// Molecular particle in the collision chamber
data class Molecule(
  var x: Float,
  var y: Float,
  var vx: Float,
  var vy: Float,
  var type: MoleculeType, // REACTANT_A, REACTANT_B, PRODUCT_C
  var radius: Float = 7f,
  var flashAnim: Float = 0f
)

enum class MoleculeType {
  REACTANT_A, REACTANT_B, PRODUCT_C
}

enum class KineticsViewTab {
  COLLISION_CHAMBER,
  MAXWELL_BOLTZMANN,
  ENERGY_PROFILE
}

@Composable
fun ReactionKineticsVisualizer(
  modifier: Modifier = Modifier
) {
  // Interactive Parameters
  var temperatureKelvin by remember { mutableFloatStateOf(298.15f) } // 25 °C default
  var concentrationA by remember { mutableFloatStateOf(1.0f) } // Molar [A]
  var concentrationB by remember { mutableFloatStateOf(1.0f) } // Molar [B]
  var activationEnergyEa by remember { mutableFloatStateOf(45.0f) } // kJ/mol
  var isCatalyzed by remember { mutableStateOf(false) }
  var isRunning by remember { mutableStateOf(true) }
  var selectedTab by remember { mutableStateOf(KineticsViewTab.COLLISION_CHAMBER) }

  // Statistical metrics
  var totalCollisions by remember { mutableIntStateOf(0) }
  var fruitfulCollisions by remember { mutableIntStateOf(0) }
  var reactionProgressTime by remember { mutableFloatStateOf(0f) }

  // Arrhenius calculations
  val effectiveEa = if (isCatalyzed) (activationEnergyEa - 20f).coerceAtLeast(10f) else activationEnergyEa
  val rConst = 8.314f // J/(mol*K)
  val arrheniusExponent = -(effectiveEa * 1000f) / (rConst * temperatureKelvin)
  // Fraction of molecules with E >= Ea
  val reactiveFraction = exp(arrheniusExponent.toDouble()).toFloat().coerceIn(0.0001f, 0.999f)
  // Rate constant k = A * exp(-Ea/RT)
  val rateConstantK = (1.5e4f * reactiveFraction).coerceIn(0.01f, 999.0f)
  // Reaction rate r = k * [A] * [B]
  val reactionRate = rateConstantK * concentrationA * concentrationB

  // Particle pool for microscopic collision canvas
  val molecules = remember { mutableStateListOf<Molecule>() }

  // Initialize or re-populate molecules based on concentrations
  fun resetMolecules(width: Float = 400f, height: Float = 260f) {
    molecules.clear()
    totalCollisions = 0
    fruitfulCollisions = 0
    reactionProgressTime = 0f

    val countA = (concentrationA * 16).toInt().coerceIn(6, 40)
    val countB = (concentrationB * 16).toInt().coerceIn(6, 40)
    val speedBase = sqrt(temperatureKelvin / 298.15f) * 3.5f

    val rng = Random(42)
    for (i in 0 until countA) {
      val angle = rng.nextFloat() * 2 * PI.toFloat()
      molecules.add(
        Molecule(
          x = rng.nextFloat() * (width - 40f) + 20f,
          y = rng.nextFloat() * (height - 40f) + 20f,
          vx = cos(angle) * speedBase,
          vy = sin(angle) * speedBase,
          type = MoleculeType.REACTANT_A
        )
      )
    }
    for (i in 0 until countB) {
      val angle = rng.nextFloat() * 2 * PI.toFloat()
      molecules.add(
        Molecule(
          x = rng.nextFloat() * (width - 40f) + 20f,
          y = rng.nextFloat() * (height - 40f) + 20f,
          vx = cos(angle) * speedBase,
          vy = sin(angle) * speedBase,
          type = MoleculeType.REACTANT_B
        )
      )
    }
  }

  // Ticker for physics updates (60fps simulation loop)
  LaunchedEffect(isRunning, temperatureKelvin, concentrationA, concentrationB, effectiveEa) {
    if (molecules.isEmpty()) {
      resetMolecules()
    }
    while (isRunning) {
      delay(16) // ~60 FPS
      reactionProgressTime += 0.016f

      val speedFactor = sqrt(temperatureKelvin / 298.15f)
      val boxWidth = 360f
      val boxHeight = 220f

      // Update positions & wall reflections
      for (m in molecules) {
        m.x += m.vx * speedFactor * 0.7f
        m.y += m.vy * speedFactor * 0.7f

        if (m.flashAnim > 0f) {
          m.flashAnim = (m.flashAnim - 0.08f).coerceAtLeast(0f)
        }

        // Walls
        if (m.x - m.radius < 0f) {
          m.x = m.radius
          m.vx = -m.vx
        } else if (m.x + m.radius > boxWidth) {
          m.x = boxWidth - m.radius
          m.vx = -m.vx
        }
        if (m.y - m.radius < 0f) {
          m.y = m.radius
          m.vy = -m.vy
        } else if (m.y + m.radius > boxHeight) {
          m.y = boxHeight - m.radius
          m.vy = -m.vy
        }
      }

      // Inter-particle collision detection
      for (i in 0 until molecules.size) {
        val m1 = molecules[i]
        for (j in i + 1 until molecules.size) {
          val m2 = molecules[j]
          val dx = m2.x - m1.x
          val dy = m2.y - m1.y
          val distSq = dx * dx + dy * dy
          val minDist = m1.radius + m2.radius

          if (distSq < minDist * minDist && distSq > 0.001f) {
            totalCollisions++

            // Normal and tangential velocities
            val dist = sqrt(distSq)
            val nx = dx / dist
            val ny = dy / dist

            val kx = m1.vx - m2.vx
            val ky = m1.vy - m2.vy
            val p = 2 * (nx * kx + ny * ky) / 2f

            m1.vx -= p * nx
            m1.vy -= p * ny
            m2.vx += p * nx
            m2.vy += p * ny

            // Relative kinetic energy of collision
            val relativeSpeedSq = (m1.vx - m2.vx) * (m1.vx - m2.vx) + (m1.vy - m2.vy) * (m1.vy - m2.vy)
            val collisionEnergy = 0.5f * relativeSpeedSq * (temperatureKelvin / 100f)

            // Reaction check: Must be Reactant A + Reactant B and collisionEnergy >= threshold
            val canReact = (m1.type == MoleculeType.REACTANT_A && m2.type == MoleculeType.REACTANT_B) ||
              (m1.type == MoleculeType.REACTANT_B && m2.type == MoleculeType.REACTANT_A)

            val energyThreshold = effectiveEa * 0.35f
            if (canReact && (collisionEnergy >= energyThreshold || Random.nextFloat() < reactiveFraction * 0.6f)) {
              fruitfulCollisions++
              m1.type = MoleculeType.PRODUCT_C
              m2.type = MoleculeType.PRODUCT_C
              m1.flashAnim = 1.0f
              m2.flashAnim = 1.0f
            }
          }
        }
      }
    }
  }

  Card(
    colors = CardDefaults.cardColors(containerColor = Color.White),
    border = androidx.compose.foundation.BorderStroke(1.dp, BorderLight),
    shape = RoundedCornerShape(16.dp),
    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    modifier = modifier
      .fillMaxWidth()
      .testTag("reaction_kinetics_visualizer")
  ) {
    Column(modifier = Modifier.padding(16.dp)) {
      // 1. Title Bar & Status
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier.fillMaxWidth()
      ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
              .size(36.dp)
              .clip(CircleShape)
              .background(Color(0xFFE0F2FE))
          ) {
            Icon(
              imageVector = Icons.Default.Timeline,
              contentDescription = null,
              tint = Color(0xFF0284C7),
              modifier = Modifier.size(20.dp)
            )
          }
          Spacer(modifier = Modifier.width(10.dp))
          Column {
            Text(
              text = "Reaction Kinetics & Collision Dynamics",
              style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = Navy900)
            )
            Text(
              text = "Maxwell-Boltzmann & Arrhenius Model: A + B → C",
              style = MaterialTheme.typography.bodySmall.copy(color = Color(0xFF64748B), fontSize = 11.sp)
            )
          }
        }

        // Play/Pause and Reset Controls
        Row(verticalAlignment = Alignment.CenterVertically) {
          IconButton(
            onClick = { isRunning = !isRunning },
            modifier = Modifier
              .size(36.dp)
              .testTag("kinetics_play_pause")
          ) {
            Icon(
              imageVector = if (isRunning) Icons.Default.Pause else Icons.Default.PlayArrow,
              contentDescription = if (isRunning) "Pause" else "Play",
              tint = Navy900
            )
          }
          IconButton(
            onClick = { resetMolecules() },
            modifier = Modifier
              .size(36.dp)
              .testTag("kinetics_reset")
          ) {
            Icon(
              imageVector = Icons.Default.Refresh,
              contentDescription = "Reset Simulation",
              tint = Navy900
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(12.dp))

      // 2. View Mode Tabs (Collision Chamber / Maxwell-Boltzmann / Potential Energy Profile)
      Row(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        modifier = Modifier.fillMaxWidth()
      ) {
        KineticsTabButton(
          title = "Collision Chamber",
          icon = Icons.Default.Grain,
          isSelected = selectedTab == KineticsViewTab.COLLISION_CHAMBER,
          onClick = { selectedTab = KineticsViewTab.COLLISION_CHAMBER },
          modifier = Modifier.weight(1f)
        )
        KineticsTabButton(
          title = "Maxwell-Boltzmann",
          icon = Icons.Default.ShowChart,
          isSelected = selectedTab == KineticsViewTab.MAXWELL_BOLTZMANN,
          onClick = { selectedTab = KineticsViewTab.MAXWELL_BOLTZMANN },
          modifier = Modifier.weight(1f)
        )
        KineticsTabButton(
          title = "Energy Profile",
          icon = Icons.Default.Bolt,
          isSelected = selectedTab == KineticsViewTab.ENERGY_PROFILE,
          onClick = { selectedTab = KineticsViewTab.ENERGY_PROFILE },
          modifier = Modifier.weight(1f)
        )
      }

      Spacer(modifier = Modifier.height(12.dp))

      // 3. Dynamic Interactive Canvas Visualizer
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .height(230.dp)
          .clip(RoundedCornerShape(12.dp))
          .background(Color(0xFF0F172A)) // Dark slate scientific viewport
          .border(1.dp, Color(0xFF334155), RoundedCornerShape(12.dp))
      ) {
        when (selectedTab) {
          KineticsViewTab.COLLISION_CHAMBER -> {
            CollisionChamberCanvas(
              molecules = molecules,
              effectiveEa = effectiveEa,
              temperatureK = temperatureKelvin
            )
          }
          KineticsViewTab.MAXWELL_BOLTZMANN -> {
            MaxwellBoltzmannCanvas(
              temperatureK = temperatureKelvin,
              activationEnergyEa = effectiveEa,
              reactiveFraction = reactiveFraction
            )
          }
          KineticsViewTab.ENERGY_PROFILE -> {
            PotentialEnergyProfileCanvas(
              activationEnergyEa = effectiveEa,
              isCatalyzed = isCatalyzed,
              progressTime = reactionProgressTime
            )
          }
        }

        // Legend overlay in bottom left
        Box(
          modifier = Modifier
            .align(Alignment.BottomStart)
            .padding(8.dp)
            .background(Color(0xCC0F172A), RoundedCornerShape(6.dp))
            .padding(horizontal = 8.dp, vertical = 4.dp)
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
          ) {
            LegendItem(color = Color(0xFF38BDF8), label = "Reactant A")
            LegendItem(color = Color(0xFFF59E0B), label = "Reactant B")
            LegendItem(color = Color(0xFFA855F7), label = "Product C")
          }
        }
      }

      Spacer(modifier = Modifier.height(12.dp))

      // 4. Real-time Computed Rates & Energetics Summary Bar
      Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxWidth()
      ) {
        MetricTile(
          label = "RATE CONSTANT k",
          value = String.format("%.2f", rateConstantK) + " s⁻¹",
          accentColor = Color(0xFF0284C7),
          modifier = Modifier.weight(1f)
        )
        MetricTile(
          label = "INSTANT RATE r",
          value = String.format("%.2f", reactionRate) + " M/s",
          accentColor = Teal500,
          modifier = Modifier.weight(1f)
        )
        MetricTile(
          label = "FRUITFUL (E ≥ Ea)",
          value = if (totalCollisions > 0) "${((fruitfulCollisions.toFloat() / totalCollisions) * 100).toInt()}%" else "0%",
          accentColor = Color(0xFFA855F7),
          modifier = Modifier.weight(1f)
        )
      }

      Spacer(modifier = Modifier.height(14.dp))

      // 5. Interactive Parameter Sliders
      // (a) Temperature Control Slider
      Column(modifier = Modifier.fillMaxWidth()) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
          modifier = Modifier.fillMaxWidth()
        ) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
              imageVector = Icons.Default.Thermostat,
              contentDescription = null,
              tint = if (temperatureKelvin > 350f) Color(0xFFEF4444) else Color(0xFF0284C7),
              modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = "Temperature: ${temperatureKelvin.toInt()} K (${(temperatureKelvin - 273.15f).toInt()} °C)",
              style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold, color = Navy900)
            )
          }
          Text(
            text = if (temperatureKelvin > 373f) "High Energy" else if (temperatureKelvin > 298f) "Moderate" else "Low T",
            style = MaterialTheme.typography.labelSmall.copy(color = Color(0xFF64748B))
          )
        }
        Slider(
          value = temperatureKelvin,
          onValueChange = { temperatureKelvin = it },
          valueRange = 273.15f..500.0f,
          colors = SliderDefaults.colors(
            thumbColor = if (temperatureKelvin > 350f) Color(0xFFEF4444) else Teal500,
            activeTrackColor = if (temperatureKelvin > 350f) Color(0xFFEF4444) else Teal500
          ),
          modifier = Modifier.testTag("kinetics_temp_slider")
        )
      }

      // (b) Concentration Sliders [A] and [B]
      Row(
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxWidth()
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = "Reactant [A]: ${String.format("%.2f", concentrationA)} M",
            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold, color = Color(0xFF0284C7))
          )
          Slider(
            value = concentrationA,
            onValueChange = {
              concentrationA = it
              resetMolecules()
            },
            valueRange = 0.2f..2.5f,
            colors = SliderDefaults.colors(thumbColor = Color(0xFF0284C7), activeTrackColor = Color(0xFF0284C7)),
            modifier = Modifier.testTag("kinetics_conc_a_slider")
          )
        }

        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = "Reactant [B]: ${String.format("%.2f", concentrationB)} M",
            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold, color = Color(0xFFD97706))
          )
          Slider(
            value = concentrationB,
            onValueChange = {
              concentrationB = it
              resetMolecules()
            },
            valueRange = 0.2f..2.5f,
            colors = SliderDefaults.colors(thumbColor = Color(0xFFF59E0B), activeTrackColor = Color(0xFFF59E0B)),
            modifier = Modifier.testTag("kinetics_conc_b_slider")
          )
        }
      }

      // (c) Activation Energy and Catalyst Toggle
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier
          .fillMaxWidth()
          .background(Color(0xFFF8FAFC), RoundedCornerShape(10.dp))
          .border(1.dp, BorderLight, RoundedCornerShape(10.dp))
          .padding(horizontal = 12.dp, vertical = 8.dp)
      ) {
        Column {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
              imageVector = Icons.Default.AutoAwesome,
              contentDescription = null,
              tint = if (isCatalyzed) Teal500 else Color(0xFF94A3B8),
              modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = if (isCatalyzed) "Catalyst Added (Ea = ${effectiveEa.toInt()} kJ/mol)" else "Uncatalyzed (Ea = ${activationEnergyEa.toInt()} kJ/mol)",
              style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.Bold,
                color = if (isCatalyzed) Color(0xFF0F766E) else Navy900,
                fontSize = 13.sp
              )
            )
          }
          Text(
            text = if (isCatalyzed) "Lowers activation barrier by 20 kJ/mol, dramatically increasing rate" else "Toggle catalyst to lower activation energy barrier",
            style = MaterialTheme.typography.bodySmall.copy(color = Color(0xFF64748B), fontSize = 11.sp)
          )
        }

        Switch(
          checked = isCatalyzed,
          onCheckedChange = { isCatalyzed = it },
          colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = Teal500),
          modifier = Modifier.testTag("catalyst_switch")
        )
      }

      Spacer(modifier = Modifier.height(10.dp))

      // Quick Parameter Presets
      Row(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        modifier = Modifier.fillMaxWidth()
      ) {
        PresetButton("Room Temp (298 K)") {
          temperatureKelvin = 298.15f
          resetMolecules()
        }
        PresetButton("Hot (420 K)") {
          temperatureKelvin = 420.0f
          resetMolecules()
        }
        PresetButton("High [A] & [B]") {
          concentrationA = 2.0f
          concentrationB = 2.0f
          resetMolecules()
        }
      }
    }
  }
}

// -------------------------------------------------------------
// View 1: Canvas Rendering for 2D Molecular Collision Chamber
// -------------------------------------------------------------
@Composable
private fun CollisionChamberCanvas(
  molecules: List<Molecule>,
  effectiveEa: Float,
  temperatureK: Float
) {
  Canvas(modifier = Modifier.fillMaxSize()) {
    val w = size.width
    val h = size.height

    // Subtle grid background
    for (x in 0..(w.toInt()) step 40) {
      drawLine(Color(0x15FFFFFF), Offset(x.toFloat(), 0f), Offset(x.toFloat(), h), 1f)
    }
    for (y in 0..(h.toInt()) step 40) {
      drawLine(Color(0x15FFFFFF), Offset(0f, y.toFloat()), Offset(w, y.toFloat()), 1f)
    }

    // Scale molecules coordinates to fit canvas dimensions
    val scaleX = w / 360f
    val scaleY = h / 220f

    for (m in molecules) {
      val renderX = m.x * scaleX
      val renderY = m.y * scaleY
      val r = m.radius * ((scaleX + scaleY) * 0.5f)

      // Base color based on type
      val baseColor = when (m.type) {
        MoleculeType.REACTANT_A -> Color(0xFF38BDF8) // Light Cyan
        MoleculeType.REACTANT_B -> Color(0xFFF59E0B) // Amber
        MoleculeType.PRODUCT_C -> Color(0xFFA855F7) // Purple
      }

      // Energy flash shockwave on reaction
      if (m.flashAnim > 0f) {
        val flashRadius = r + (1f - m.flashAnim) * 22f
        drawCircle(
          color = Color(0xFFFACC15).copy(alpha = m.flashAnim * 0.8f),
          radius = flashRadius,
          center = Offset(renderX, renderY),
          style = Stroke(width = 2.5f)
        )
      }

      // Particle sphere with 3D specular highlight
      drawCircle(
        color = baseColor,
        radius = r,
        center = Offset(renderX, renderY)
      )
      drawCircle(
        color = Color(0x99FFFFFF),
        radius = r * 0.35f,
        center = Offset(renderX - r * 0.3f, renderY - r * 0.3f)
      )
    }
  }
}

// -------------------------------------------------------------
// View 2: Canvas Rendering for Maxwell-Boltzmann Energy Curve
// -------------------------------------------------------------
@Composable
private fun MaxwellBoltzmannCanvas(
  temperatureK: Float,
  activationEnergyEa: Float,
  reactiveFraction: Float
) {
  Canvas(modifier = Modifier.fillMaxSize()) {
    val w = size.width
    val h = size.height
    val paddingLeft = 35f
    val paddingBottom = 30f
    val graphW = w - paddingLeft - 20f
    val graphH = h - paddingBottom - 20f

    // Axes
    drawLine(
      color = Color(0xFF64748B),
      start = Offset(paddingLeft, h - paddingBottom),
      end = Offset(w - 10f, h - paddingBottom),
      strokeWidth = 2f
    )
    drawLine(
      color = Color(0xFF64748B),
      start = Offset(paddingLeft, h - paddingBottom),
      end = Offset(paddingLeft, 10f),
      strokeWidth = 2f
    )

    // Maxwell-Boltzmann distribution function curve
    // f(E) = C * sqrt(E) * exp(-E / (kT))
    val tNorm = (temperatureK / 300f).coerceIn(0.5f, 2.5f)
    val points = 80
    val curvePath = Path()
    val shadedPath = Path()

    val eaXNorm = (activationEnergyEa / 90f).coerceIn(0.1f, 0.9f)
    val eaPixelX = paddingLeft + eaXNorm * graphW

    var firstShaded = false

    for (i in 0..points) {
      val frac = i.toFloat() / points
      val energy = frac * 100f
      // Maxwell Boltzmann approx
      val yVal = sqrt(energy) * exp((-energy / (22f * tNorm)).toDouble()).toFloat()
      val screenX = paddingLeft + frac * graphW
      val screenY = (h - paddingBottom) - (yVal * (graphH * 0.38f / sqrt(tNorm)))

      if (i == 0) {
        curvePath.moveTo(screenX, screenY)
      } else {
        curvePath.lineTo(screenX, screenY)
      }

      // Shaded area for molecules with E >= Ea
      if (screenX >= eaPixelX) {
        if (!firstShaded) {
          shadedPath.moveTo(screenX, h - paddingBottom)
          shadedPath.lineTo(screenX, screenY)
          firstShaded = true
        } else {
          shadedPath.lineTo(screenX, screenY)
        }
      }
    }

    if (firstShaded) {
      shadedPath.lineTo(paddingLeft + graphW, h - paddingBottom)
      shadedPath.close()
      // Shaded area under curve representing molecules with sufficient energy
      drawPath(
        path = shadedPath,
        brush = Brush.verticalGradient(
          colors = listOf(Color(0x8800D1B2), Color(0x2200D1B2)),
          startY = 20f,
          endY = h - paddingBottom
        )
      )
    }

    // Draw main curve line
    drawPath(
      path = curvePath,
      color = Color(0xFF38BDF8),
      style = Stroke(width = 3f)
    )

    // Vertical Activation Energy Ea Line
    drawLine(
      color = Color(0xFFF43F5E),
      start = Offset(eaPixelX, 15f),
      end = Offset(eaPixelX, h - paddingBottom),
      strokeWidth = 2.5f,
      pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f), 0f)
    )

    // Shaded region label
    drawCircle(
      color = Color(0xFFF43F5E),
      radius = 4f,
      center = Offset(eaPixelX, 15f)
    )
  }
}

// -------------------------------------------------------------
// View 3: Canvas Rendering for Potential Energy Profile & Transition State
// -------------------------------------------------------------
@Composable
private fun PotentialEnergyProfileCanvas(
  activationEnergyEa: Float,
  isCatalyzed: Boolean,
  progressTime: Float
) {
  Canvas(modifier = Modifier.fillMaxSize()) {
    val w = size.width
    val h = size.height
    val paddingLeft = 40f
    val paddingBottom = 30f
    val graphW = w - paddingLeft - 20f
    val graphH = h - paddingBottom - 30f

    // Axes
    drawLine(Color(0xFF64748B), Offset(paddingLeft, h - paddingBottom), Offset(w - 10f, h - paddingBottom), 2f)
    drawLine(Color(0xFF64748B), Offset(paddingLeft, h - paddingBottom), Offset(paddingLeft, 15f), 2f)

    // Reactants baseline (left)
    val reactantY = h - paddingBottom - graphH * 0.35f
    // Products baseline (right, exothermic ΔH < 0)
    val productY = h - paddingBottom - graphH * 0.15f
    // Peak (Transition State)
    val uncatalyzedPeakY = h - paddingBottom - (graphH * (0.35f + activationEnergyEa / 90f * 0.6f))
    val catalyzedPeakY = h - paddingBottom - (graphH * (0.35f + (activationEnergyEa - 20f) / 90f * 0.6f))

    // Uncatalyzed curve
    val uncatalyzedPath = Path().apply {
      moveTo(paddingLeft, reactantY)
      lineTo(paddingLeft + graphW * 0.2f, reactantY)
      cubicTo(
        paddingLeft + graphW * 0.35f, reactantY,
        paddingLeft + graphW * 0.42f, uncatalyzedPeakY,
        paddingLeft + graphW * 0.5f, uncatalyzedPeakY
      )
      cubicTo(
        paddingLeft + graphW * 0.58f, uncatalyzedPeakY,
        paddingLeft + graphW * 0.65f, productY,
        paddingLeft + graphW * 0.8f, productY
      )
      lineTo(paddingLeft + graphW, productY)
    }

    drawPath(uncatalyzedPath, Color(0xFF38BDF8), style = Stroke(width = 3f))

    // Catalyzed curve if active
    if (isCatalyzed) {
      val catalyzedPath = Path().apply {
        moveTo(paddingLeft + graphW * 0.2f, reactantY)
        cubicTo(
          paddingLeft + graphW * 0.35f, reactantY,
          paddingLeft + graphW * 0.42f, catalyzedPeakY,
          paddingLeft + graphW * 0.5f, catalyzedPeakY
        )
        cubicTo(
          paddingLeft + graphW * 0.58f, catalyzedPeakY,
          paddingLeft + graphW * 0.65f, productY,
          paddingLeft + graphW * 0.8f, productY
        )
      }
      drawPath(
        catalyzedPath,
        Color(0xFF00D1B2),
        style = Stroke(width = 2.5f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f), 0f))
      )
    }

    // Moving molecular ball on reaction coordinate
    val progress = (progressTime * 0.8f) % 2.0f
    val currentFrac = if (progress <= 1.0f) progress else 2.0f - progress
    val ballX = paddingLeft + graphW * (0.2f + currentFrac * 0.6f)
    val effectivePeak = if (isCatalyzed) catalyzedPeakY else uncatalyzedPeakY
    val peakWeight = sin(currentFrac * PI).toFloat()
    val ballY = (reactantY * (1f - currentFrac) + productY * currentFrac) - (effectivePeak - reactantY).coerceAtMost(0f) * peakWeight * -1f

    drawCircle(
      color = Color(0xFFF59E0B),
      radius = 8f,
      center = Offset(ballX, (ballY).coerceIn(15f, h - paddingBottom))
    )
  }
}

@Composable
private fun KineticsTabButton(
  title: String,
  icon: androidx.compose.ui.graphics.vector.ImageVector,
  isSelected: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier
) {
  Box(
    modifier = modifier
      .clip(RoundedCornerShape(8.dp))
      .background(if (isSelected) Navy900 else Color(0xFFF1F5F9))
      .clickable { onClick() }
      .padding(vertical = 8.dp, horizontal = 4.dp),
    contentAlignment = Alignment.Center
  ) {
    Row(verticalAlignment = Alignment.CenterVertically) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint = if (isSelected) Teal500 else Color(0xFF64748B),
        modifier = Modifier.size(14.dp)
      )
      Spacer(modifier = Modifier.width(4.dp))
      Text(
        text = title,
        style = MaterialTheme.typography.bodySmall.copy(
          fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
          color = if (isSelected) Color.White else Navy900,
          fontSize = 10.sp
        )
      )
    }
  }
}

@Composable
private fun MetricTile(
  label: String,
  value: String,
  accentColor: Color,
  modifier: Modifier = Modifier
) {
  Box(
    modifier = modifier
      .background(Color(0xFF0F172A), RoundedCornerShape(8.dp))
      .border(1.dp, Color(0xFF334155), RoundedCornerShape(8.dp))
      .padding(8.dp)
  ) {
    Column {
      Text(
        text = label,
        style = MaterialTheme.typography.labelSmall.copy(color = Color(0xFF94A3B8), fontSize = 9.sp)
      )
      Text(
        text = value,
        style = MaterialTheme.typography.titleMedium.copy(
          fontFamily = FontFamily.Monospace,
          fontWeight = FontWeight.Bold,
          color = accentColor,
          fontSize = 13.sp
        )
      )
    }
  }
}

@Composable
private fun LegendItem(color: Color, label: String) {
  Row(verticalAlignment = Alignment.CenterVertically) {
    Box(
      modifier = Modifier
        .size(8.dp)
        .clip(CircleShape)
        .background(color)
    )
    Spacer(modifier = Modifier.width(4.dp))
    Text(text = label, fontSize = 9.sp, color = Color(0xFFCBD5E1))
  }
}

@Composable
private fun PresetButton(text: String, onClick: () -> Unit) {
  Box(
    modifier = Modifier
      .clip(RoundedCornerShape(6.dp))
      .background(Color(0xFFF1F5F9))
      .border(1.dp, BorderLight, RoundedCornerShape(6.dp))
      .clickable { onClick() }
      .padding(horizontal = 8.dp, vertical = 4.dp)
  ) {
    Text(text = text, fontSize = 10.sp, color = Navy900, fontWeight = FontWeight.Medium)
  }
}
