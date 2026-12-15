package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.BorderLight
import com.example.ui.theme.DeptPhysics
import com.example.ui.theme.Navy800
import com.example.ui.theme.Navy900
import com.example.ui.theme.Teal500
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.asin
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

enum class PhysicsSimTab {
  SNELL_OPTICS,
  PENDULUM_MECHANICS
}

data class OpticalMedium(val name: String, val refractiveIndex: Float)

val standardMedia = listOf(
  OpticalMedium("Air", 1.000f),
  OpticalMedium("Water", 1.333f),
  OpticalMedium("Crown Glass", 1.520f),
  OpticalMedium("Flint Glass", 1.660f),
  OpticalMedium("Diamond", 2.417f)
)

@Composable
fun SnellOpticsSimWidget(
  modifier: Modifier = Modifier
) {
  var selectedTab by remember { mutableStateOf(PhysicsSimTab.SNELL_OPTICS) }

  // Optics Parameters
  var incidentAngleDeg by remember { mutableFloatStateOf(45.0f) }
  var selectedMediumIndex by remember { mutableStateOf(2) } // Crown glass default (n = 1.52)
  var isInternalReflectionMode by remember { mutableStateOf(true) } // Dense -> Rare to demonstrate TIR
  var laserWavelengthNm by remember { mutableFloatStateOf(532f) } // Green laser default

  // Pendulum Parameters
  var stringLengthM by remember { mutableFloatStateOf(1.0f) }
  var gravityAcc by remember { mutableFloatStateOf(9.81f) } // Earth default
  var initialAngleDeg by remember { mutableFloatStateOf(12.0f) }
  var isSimRunning by remember { mutableStateOf(true) }
  var simElapsedTime by remember { mutableFloatStateOf(0f) }

  // Ticker for pendulum animation
  LaunchedEffect(isSimRunning, gravityAcc, stringLengthM) {
    while (isSimRunning) {
      delay(16)
      simElapsedTime += 0.016f
    }
  }

  val medium = standardMedia[selectedMediumIndex]
  val n1 = if (isInternalReflectionMode) medium.refractiveIndex else 1.000f
  val n2 = if (isInternalReflectionMode) 1.000f else medium.refractiveIndex

  // Snell's Law calculations: n1 * sin(θ1) = n2 * sin(θ2)
  val theta1Rad = (incidentAngleDeg * PI / 180.0).toFloat()
  val sinTheta2 = (n1 / n2) * sin(theta1Rad)
  val isTotalInternalReflection = sinTheta2 > 1.0f
  val theta2Deg = if (isTotalInternalReflection) 90.0f else (asin(sinTheta2.toDouble()) * 180.0 / PI).toFloat()

  // Critical angle
  val criticalAngleDeg = if (n1 > n2) (asin((n2 / n1).toDouble()) * 180.0 / PI).toFloat() else null

  // Pendulum calculations
  val pendulumPeriod = (2.0 * PI * sqrt((stringLengthM / gravityAcc).toDouble())).toFloat()
  val pendulumFreq = if (pendulumPeriod > 0) 1.0f / pendulumPeriod else 0f
  val omega = 2.0 * PI / pendulumPeriod
  val currentPendulumAngleRad = ((initialAngleDeg * PI / 180.0) * cos((omega * simElapsedTime).toDouble())).toFloat()

  Card(
    colors = CardDefaults.cardColors(containerColor = Color.White),
    border = androidx.compose.foundation.BorderStroke(1.dp, BorderLight),
    shape = RoundedCornerShape(16.dp),
    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    modifier = modifier
      .fillMaxWidth()
      .testTag("physics_interactive_workbench")
  ) {
    Column(modifier = Modifier.padding(16.dp)) {
      // Header & Tabs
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
              .background(DeptPhysics.copy(alpha = 0.15f))
          ) {
            Icon(
              imageVector = Icons.Default.Bolt,
              contentDescription = null,
              tint = DeptPhysics,
              modifier = Modifier.size(20.dp)
            )
          }
          Spacer(modifier = Modifier.width(10.dp))
          Column {
            Text(
              text = "Physics Interactive Workbench",
              style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = Navy900)
            )
            Text(
              text = if (selectedTab == PhysicsSimTab.SNELL_OPTICS) "Optics: Snell's Law & Total Internal Reflection" else "Mechanics: Simple Harmonic Pendulum",
              style = MaterialTheme.typography.bodySmall.copy(color = Color(0xFF64748B), fontSize = 11.sp)
            )
          }
        }

        // View Mode Switcher
        Row(
          modifier = Modifier
            .background(Color(0xFFF1F5F9), RoundedCornerShape(8.dp))
            .padding(2.dp)
        ) {
          Box(
            modifier = Modifier
              .clip(RoundedCornerShape(6.dp))
              .background(if (selectedTab == PhysicsSimTab.SNELL_OPTICS) Navy900 else Color.Transparent)
              .clickable { selectedTab = PhysicsSimTab.SNELL_OPTICS }
              .padding(horizontal = 8.dp, vertical = 4.dp)
          ) {
            Text(
              text = "Optics",
              fontSize = 11.sp,
              fontWeight = FontWeight.SemiBold,
              color = if (selectedTab == PhysicsSimTab.SNELL_OPTICS) Color.White else Navy900
            )
          }
          Box(
            modifier = Modifier
              .clip(RoundedCornerShape(6.dp))
              .background(if (selectedTab == PhysicsSimTab.PENDULUM_MECHANICS) Navy900 else Color.Transparent)
              .clickable { selectedTab = PhysicsSimTab.PENDULUM_MECHANICS }
              .padding(horizontal = 8.dp, vertical = 4.dp)
          ) {
            Text(
              text = "Pendulum",
              fontSize = 11.sp,
              fontWeight = FontWeight.SemiBold,
              color = if (selectedTab == PhysicsSimTab.PENDULUM_MECHANICS) Color.White else Navy900
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(12.dp))

      // Main Simulation Viewport (Canvas)
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .height(230.dp)
          .clip(RoundedCornerShape(12.dp))
          .background(Color(0xFF0A0F1D))
          .border(1.dp, Color(0xFF1E293B), RoundedCornerShape(12.dp))
      ) {
        if (selectedTab == PhysicsSimTab.SNELL_OPTICS) {
          SnellCanvas(
            incidentAngleDeg = incidentAngleDeg,
            theta2Deg = theta2Deg,
            isTir = isTotalInternalReflection,
            isInternalMode = isInternalReflectionMode,
            mediumName = medium.name,
            refractiveIndex = medium.refractiveIndex
          )
        } else {
          PendulumCanvas(
            angleRad = currentPendulumAngleRad,
            stringLengthM = stringLengthM
          )
        }

        // TIR or Physics mode badge overlay
        if (selectedTab == PhysicsSimTab.SNELL_OPTICS && isTotalInternalReflection) {
          Box(
            modifier = Modifier
              .align(Alignment.TopEnd)
              .padding(8.dp)
              .background(Color(0xDDEF4444), RoundedCornerShape(6.dp))
              .padding(horizontal = 8.dp, vertical = 4.dp)
          ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(imageVector = Icons.Default.Warning, contentDescription = null, tint = Color.White, modifier = Modifier.size(12.dp))
              Spacer(modifier = Modifier.width(4.dp))
              Text(
                text = "TOTAL INTERNAL REFLECTION (100% TIR)",
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 9.sp
              )
            }
          }
        }
      }

      Spacer(modifier = Modifier.height(12.dp))

      // Real-time Telemetry Bar
      if (selectedTab == PhysicsSimTab.SNELL_OPTICS) {
        Row(
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          modifier = Modifier.fillMaxWidth()
        ) {
          OpticsMetric("INCIDENT θ₁", "${incidentAngleDeg.toInt()}°", DeptPhysics, Modifier.weight(1f))
          OpticsMetric(
            "REFRACTED θ₂",
            if (isTotalInternalReflection) "TIR (No Ray)" else "${String.format("%.1f", theta2Deg)}°",
            if (isTotalInternalReflection) Color(0xFFEF4444) else Teal500,
            Modifier.weight(1f)
          )
          OpticsMetric(
            "CRITICAL θ_c",
            if (criticalAngleDeg != null) "${String.format("%.1f", criticalAngleDeg)}°" else "N/A",
            Color(0xFFF59E0B),
            Modifier.weight(1f)
          )
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Sliders & Controls for Optics
        Column(modifier = Modifier.fillMaxWidth()) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
          ) {
            Text(
              text = "Incident Angle θ₁: ${incidentAngleDeg.toInt()}°",
              style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold, color = Navy900)
            )
            Text(
              text = "Ratio sinθ₁/sinθ₂ = ${String.format("%.3f", if (sinTheta2 > 0) sin(theta1Rad) / sinTheta2 else 0.0)}",
              style = MaterialTheme.typography.labelSmall.copy(color = Color(0xFF64748B), fontFamily = FontFamily.Monospace)
            )
          }
          Slider(
            value = incidentAngleDeg,
            onValueChange = { incidentAngleDeg = it },
            valueRange = 0f..85f,
            colors = SliderDefaults.colors(thumbColor = DeptPhysics, activeTrackColor = DeptPhysics),
            modifier = Modifier.testTag("optics_angle_slider")
          )
        }

        // Material Selector Chips
        Row(
          horizontalArrangement = Arrangement.spacedBy(6.dp),
          verticalAlignment = Alignment.CenterVertically,
          modifier = Modifier.fillMaxWidth()
        ) {
          Text(text = "Medium:", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Navy900)
          standardMedia.forEachIndexed { index, med ->
            Box(
              modifier = Modifier
                .clip(RoundedCornerShape(6.dp))
                .background(if (selectedMediumIndex == index) DeptPhysics else Color(0xFFF1F5F9))
                .clickable { selectedMediumIndex = index }
                .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
              Text(
                text = "${med.name} (n=${med.refractiveIndex})",
                fontSize = 10.sp,
                fontWeight = FontWeight.Medium,
                color = if (selectedMediumIndex == index) Color.White else Navy900
              )
            }
          }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Direction Toggle (Dense -> Rare or Rare -> Dense)
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
          modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFFF8FAFC), RoundedCornerShape(8.dp))
            .border(1.dp, BorderLight, RoundedCornerShape(8.dp))
            .padding(horizontal = 12.dp, vertical = 6.dp)
        ) {
          Column {
            Text(
              text = if (isInternalReflectionMode) "Internal Reflection Mode (${medium.name} → Air)" else "Standard Refraction (Air → ${medium.name})",
              fontWeight = FontWeight.Bold,
              fontSize = 12.sp,
              color = Navy900
            )
            Text(
              text = if (isInternalReflectionMode) "Observe Total Internal Reflection when θ₁ > critical angle" else "Light bends toward the normal line (n₁ < n₂)",
              fontSize = 10.sp,
              color = Color(0xFF64748B)
            )
          }
          Switch(
            checked = isInternalReflectionMode,
            onCheckedChange = { isInternalReflectionMode = it },
            colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = DeptPhysics),
            modifier = Modifier.testTag("optics_tir_toggle")
          )
        }
      } else {
        // Pendulum Telemetry Bar
        Row(
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          modifier = Modifier.fillMaxWidth()
        ) {
          OpticsMetric("PERIOD T", "${String.format("%.2f", pendulumPeriod)} s", DeptPhysics, Modifier.weight(1f))
          OpticsMetric("FREQUENCY f", "${String.format("%.2f", pendulumFreq)} Hz", Teal500, Modifier.weight(1f))
          OpticsMetric("GRAVITY g", "${gravityAcc} m/s²", Color(0xFFF59E0B), Modifier.weight(1f))
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Pendulum Controls
        Column(modifier = Modifier.fillMaxWidth()) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
          ) {
            Text(
              text = "String Length L: ${String.format("%.2f", stringLengthM)} m",
              style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold, color = Navy900)
            )
            IconButton(
              onClick = { isSimRunning = !isSimRunning },
              modifier = Modifier.size(32.dp)
            ) {
              Icon(
                imageVector = if (isSimRunning) Icons.Default.Pause else Icons.Default.PlayArrow,
                contentDescription = if (isSimRunning) "Pause" else "Play",
                tint = Navy900
              )
            }
          }
          Slider(
            value = stringLengthM,
            onValueChange = { stringLengthM = it },
            valueRange = 0.2f..2.0f,
            colors = SliderDefaults.colors(thumbColor = DeptPhysics, activeTrackColor = DeptPhysics),
            modifier = Modifier.testTag("pendulum_length_slider")
          )
        }

        // Celestial Body Gravity Presets
        Row(
          horizontalArrangement = Arrangement.spacedBy(6.dp),
          verticalAlignment = Alignment.CenterVertically,
          modifier = Modifier.fillMaxWidth()
        ) {
          Text(text = "Gravity:", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Navy900)
          listOf(
            "Earth (9.81)" to 9.81f,
            "Moon (1.62)" to 1.62f,
            "Mars (3.71)" to 3.71f,
            "Jupiter (24.8)" to 24.79f
          ).forEach { (label, gVal) ->
            Box(
              modifier = Modifier
                .clip(RoundedCornerShape(6.dp))
                .background(if (gravityAcc == gVal) DeptPhysics else Color(0xFFF1F5F9))
                .clickable { gravityAcc = gVal }
                .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
              Text(
                text = label,
                fontSize = 10.sp,
                fontWeight = FontWeight.Medium,
                color = if (gravityAcc == gVal) Color.White else Navy900
              )
            }
          }
        }
      }
    }
  }
}

@Composable
private fun SnellCanvas(
  incidentAngleDeg: Float,
  theta2Deg: Float,
  isTir: Boolean,
  isInternalMode: Boolean,
  mediumName: String,
  refractiveIndex: Float
) {
  Canvas(modifier = Modifier.fillMaxSize()) {
    val w = size.width
    val h = size.height
    val originX = w * 0.5f
    val originY = h * 0.5f
    val rayLength = 110f

    // Draw media boundary line (horizontal)
    drawLine(
      color = Color(0xFF475569),
      start = Offset(20f, originY),
      end = Offset(w - 20f, originY),
      strokeWidth = 2f
    )

    // Top medium shaded region
    val topColor = if (isInternalMode) Color(0x330284C7) else Color(0x11FFFFFF)
    drawRect(color = topColor, topLeft = Offset(20f, 20f), size = Size(w - 40f, originY - 20f))

    // Bottom medium shaded region
    val bottomColor = if (isInternalMode) Color(0x11FFFFFF) else Color(0x330284C7)
    drawRect(color = bottomColor, topLeft = Offset(20f, originY), size = Size(w - 40f, h - originY - 20f))

    // Normal line (dashed vertical)
    drawLine(
      color = Color(0xFF94A3B8),
      start = Offset(originX, 20f),
      end = Offset(originX, h - 20f),
      strokeWidth = 1.5f,
      pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 6f), 0f)
    )

    // Incident Ray (comes from top-left toward origin)
    val theta1Rad = (incidentAngleDeg * PI / 180.0).toFloat()
    val incidentStartX = originX - rayLength * sin(theta1Rad)
    val incidentStartY = originY - rayLength * cos(theta1Rad)

    // Collimated Laser Beam
    drawLine(
      color = Color(0xFF22C55E), // Green 532 nm laser
      start = Offset(incidentStartX, incidentStartY),
      end = Offset(originX, originY),
      strokeWidth = 3f,
      cap = StrokeCap.Round
    )

    // Laser emitter body
    drawCircle(
      color = Color(0xFF15803D),
      radius = 6f,
      center = Offset(incidentStartX, incidentStartY)
    )

    // Reflected Ray (always present, angle of reflection = angle of incidence)
    val reflectEndX = originX + rayLength * sin(theta1Rad)
    val reflectEndY = originY - rayLength * cos(theta1Rad)
    val reflectAlpha = if (isTir) 1.0f else 0.35f
    drawLine(
      color = Color(0xFF22C55E).copy(alpha = reflectAlpha),
      start = Offset(originX, originY),
      end = Offset(reflectEndX, reflectEndY),
      strokeWidth = if (isTir) 3f else 1.5f,
      cap = StrokeCap.Round
    )

    // Refracted Ray (transmitted into bottom medium if not TIR)
    if (!isTir) {
      val theta2Rad = (theta2Deg * PI / 180.0).toFloat()
      val refractEndX = originX + rayLength * sin(theta2Rad)
      val refractEndY = originY + rayLength * cos(theta2Rad)

      drawLine(
        color = Color(0xFF38BDF8),
        start = Offset(originX, originY),
        end = Offset(refractEndX, refractEndY),
        strokeWidth = 3f,
        cap = StrokeCap.Round
      )
    }

    // Origin interaction focal dot
    drawCircle(color = Color(0xFFFACC15), radius = 4f, center = Offset(originX, originY))
  }
}

@Composable
private fun PendulumCanvas(
  angleRad: Float,
  stringLengthM: Float
) {
  Canvas(modifier = Modifier.fillMaxSize()) {
    val w = size.width
    val h = size.height
    val pivotX = w * 0.5f
    val pivotY = 30f

    // Scale string length to canvas
    val visualLength = (stringLengthM / 2.0f) * (h - 70f) + 40f
    val bobX = pivotX + visualLength * sin(angleRad)
    val bobY = pivotY + visualLength * cos(angleRad)

    // Suspension Support bar
    drawLine(
      color = Color(0xFF64748B),
      start = Offset(pivotX - 35f, pivotY),
      end = Offset(pivotX + 35f, pivotY),
      strokeWidth = 4f
    )

    // Equilibrium vertical dashed line
    drawLine(
      color = Color(0x3394A3B8),
      start = Offset(pivotX, pivotY),
      end = Offset(pivotX, pivotY + visualLength + 20f),
      strokeWidth = 1f,
      pathEffect = PathEffect.dashPathEffect(floatArrayOf(4f, 4f), 0f)
    )

    // Pendulum string
    drawLine(
      color = Color(0xFFE2E8F0),
      start = Offset(pivotX, pivotY),
      end = Offset(bobX, bobY),
      strokeWidth = 2f
    )

    // Metallic Brass Bob with specular highlight
    drawCircle(color = Color(0xFFF59E0B), radius = 14f, center = Offset(bobX, bobY))
    drawCircle(color = Color(0x88FFFFFF), radius = 5f, center = Offset(bobX - 4f, bobY - 4f))

    // Pivot bearing
    drawCircle(color = Color(0xFF38BDF8), radius = 5f, center = Offset(pivotX, pivotY))
  }
}

@Composable
private fun OpticsMetric(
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
      Text(text = label, fontSize = 9.sp, color = Color(0xFF94A3B8), fontWeight = FontWeight.Bold)
      Text(
        text = value,
        fontFamily = FontFamily.Monospace,
        fontWeight = FontWeight.Bold,
        fontSize = 13.sp,
        color = accentColor
      )
    }
  }
}
