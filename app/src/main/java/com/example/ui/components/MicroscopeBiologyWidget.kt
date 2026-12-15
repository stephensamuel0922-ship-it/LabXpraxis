package com.example.ui.components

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
import androidx.compose.material.icons.filled.Biotech
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Opacity
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.BorderLight
import com.example.ui.theme.DeptBiology
import com.example.ui.theme.Navy800
import com.example.ui.theme.Navy900
import com.example.ui.theme.Teal500
import kotlin.math.abs
import kotlin.random.Random

data class MicrobeSpecimen(
  val name: String,
  val commonName: String,
  val morphology: String,
  val gramStatus: String, // Gram-Positive or Gram-Negative
  val stainColor: Color,
  val cellWallType: String
)

val standardSpecimens = listOf(
  MicrobeSpecimen("Staphylococcus aureus", "Golden Staph", "Cocci in clusters", "Gram-Positive (+)", Color(0xFF6B21A8), "Thick Peptidoglycan (40 nm)"),
  MicrobeSpecimen("Escherichia coli", "E. coli", "Single Bacilli rods", "Gram-Negative (-)", Color(0xFFE11D48), "Thin Peptidoglycan + LPS Outer Layer"),
  MicrobeSpecimen("Bacillus subtilis", "Hay Bacillus", "Chains of rods with spores", "Gram-Positive (+)", Color(0xFF4C1D95), "Endospore-forming thick wall"),
  MicrobeSpecimen("Pseudomonas aeruginosa", "Blue-Green Pus", "Slender rods", "Gram-Negative (-)", Color(0xFFF43F5E), "Outer lipopolysaccharide membrane")
)

@Composable
fun MicroscopeBiologyWidget(
  modifier: Modifier = Modifier
) {
  var selectedSpecimenIndex by remember { mutableIntStateOf(0) }
  var magnification by remember { mutableIntStateOf(1000) } // 100x, 400x, 1000x
  var fineFocusKnob by remember { mutableFloatStateOf(0.0f) } // 0 is sharp, -10 to +10 is blurry
  var isOilImmersionApplied by remember { mutableStateOf(true) }

  val specimen = standardSpecimens[selectedSpecimenIndex]
  val blurAmount = abs(fineFocusKnob) // 0 to 10

  Card(
    colors = CardDefaults.cardColors(containerColor = Color.White),
    border = androidx.compose.foundation.BorderStroke(1.dp, BorderLight),
    shape = RoundedCornerShape(16.dp),
    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    modifier = modifier
      .fillMaxWidth()
      .testTag("biology_interactive_microscope")
  ) {
    Column(modifier = Modifier.padding(16.dp)) {
      // Header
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
              .background(DeptBiology.copy(alpha = 0.15f))
          ) {
            Icon(
              imageVector = Icons.Default.Biotech,
              contentDescription = null,
              tint = DeptBiology,
              modifier = Modifier.size(20.dp)
            )
          }
          Spacer(modifier = Modifier.width(10.dp))
          Column {
            Text(
              text = "Virtual Compound Light Microscope",
              style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = Navy900)
            )
            Text(
              text = "Differential Gram Staining & Bacterial Morphology",
              style = MaterialTheme.typography.bodySmall.copy(color = Color(0xFF64748B), fontSize = 11.sp)
            )
          }
        }

        // Objective Magnification Selector (100x, 400x, 1000x)
        Row(
          modifier = Modifier
            .background(Color(0xFFF1F5F9), RoundedCornerShape(8.dp))
            .padding(2.dp)
        ) {
          listOf(100, 400, 1000).forEach { mag ->
            Box(
              modifier = Modifier
                .clip(RoundedCornerShape(6.dp))
                .background(if (magnification == mag) DeptBiology else Color.Transparent)
                .clickable { magnification = mag }
                .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
              Text(
                text = "${mag}X",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = if (magnification == mag) Color.White else Navy900
              )
            }
          }
        }
      }

      Spacer(modifier = Modifier.height(12.dp))

      // Circular Microscope Field of View (2D Canvas / Interactive 3D Toggle)
      val specimenScene = remember(selectedSpecimenIndex) {
        if (specimen.gramStatus.contains("Positive", ignoreCase = true)) {
          SceneSpec.Gram(stage = 2) // Deep violet crystal violet-iodine retention
        } else {
          SceneSpec.Gram(stage = 4) // Pink/red safranin counterstained Gram-negative rods
        }
      }
      ExperimentViewportContainer(
        experimentId = specimen.name,
        title = specimen.name,
        sceneOverride = specimenScene,
        height = 240.dp
      ) {
        Box(
          contentAlignment = Alignment.Center,
          modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 0.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0xFF0F172A))
        ) {
          MicroscopeCanvas(
            specimen = specimen,
            magnification = magnification,
            blurAmount = blurAmount
          )

          // Immersion Oil Indicator
          if (magnification == 1000) {
            Box(
              modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(8.dp)
                .background(Color(0xCC059669), RoundedCornerShape(6.dp))
                .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
              Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(imageVector = Icons.Default.Opacity, contentDescription = null, tint = Color.White, modifier = Modifier.size(12.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("OIL IMMERSION (1.515 n)", color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Bold)
              }
            }
          }

          // Focus reticle status
          if (blurAmount < 1.0f) {
            Box(
              modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(8.dp)
                .background(Color(0xCC0F172A), RoundedCornerShape(6.dp))
                .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
              Text("★ CRISP FOCAL PLANE (Optimal Resolution)", color = Color(0xFF34D399), fontSize = 10.sp, fontWeight = FontWeight.Bold)
            }
          }
        }
      }

      Spacer(modifier = Modifier.height(12.dp))

      // Telemetry Bar
      Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxWidth()
      ) {
        BioMetric("GRAM REACTION", specimen.gramStatus, specimen.stainColor, Modifier.weight(1f))
        BioMetric("MORPHOLOGY", specimen.morphology, DeptBiology, Modifier.weight(1f))
        BioMetric("MAGNIFICATION", "${magnification}X", Color(0xFF0284C7), Modifier.weight(1f))
      }

      Spacer(modifier = Modifier.height(12.dp))

      // Specimen Selection Chips
      Column(modifier = Modifier.fillMaxWidth()) {
        Text(text = "Select Bacterial Slide Specimen:", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Navy900)
        Spacer(modifier = Modifier.height(6.dp))
        Row(
          horizontalArrangement = Arrangement.spacedBy(6.dp),
          modifier = Modifier.fillMaxWidth()
        ) {
          standardSpecimens.forEachIndexed { index, s ->
            Box(
              modifier = Modifier
                .weight(1f)
                .clip(RoundedCornerShape(8.dp))
                .background(if (selectedSpecimenIndex == index) s.stainColor else Color(0xFFF1F5F9))
                .clickable { selectedSpecimenIndex = index }
                .padding(vertical = 8.dp, horizontal = 4.dp),
              contentAlignment = Alignment.Center
            ) {
              Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                  text = s.name.split(" ").first(),
                  fontSize = 11.sp,
                  fontWeight = FontWeight.Bold,
                  color = if (selectedSpecimenIndex == index) Color.White else Navy900
                )
                Text(
                  text = s.gramStatus.split(" ").first(),
                  fontSize = 9.sp,
                  color = if (selectedSpecimenIndex == index) Color(0xFFE2E8F0) else Color(0xFF64748B)
                )
              }
            }
          }
        }
      }

      Spacer(modifier = Modifier.height(12.dp))

      // Fine Focus Adjustment Knob Slider
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier.fillMaxWidth()
      ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(imageVector = Icons.Default.Tune, contentDescription = null, tint = DeptBiology, modifier = Modifier.size(16.dp))
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            text = "Fine Focus Adjustment Knob (Z-Axis): ${if (blurAmount < 1.0f) "Sharp" else "Defocused"}",
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            color = Navy900
          )
        }
        Text(
          text = "${String.format("%.1f", fineFocusKnob)} µm",
          fontSize = 11.sp,
          fontFamily = FontFamily.Monospace,
          color = Color(0xFF64748B)
        )
      }
      Slider(
        value = fineFocusKnob,
        onValueChange = { fineFocusKnob = it },
        valueRange = -10.0f..10.0f,
        colors = SliderDefaults.colors(thumbColor = DeptBiology, activeTrackColor = DeptBiology),
        modifier = Modifier.testTag("microscope_focus_slider")
      )

      // Cell Wall & Biochemical Principle Card
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .background(Color(0xFFF8FAFC), RoundedCornerShape(8.dp))
          .border(1.dp, BorderLight, RoundedCornerShape(8.dp))
          .padding(10.dp)
      ) {
        Column {
          Text(
            text = "Cell Wall Structure: ${specimen.cellWallType}",
            fontWeight = FontWeight.Bold,
            fontSize = 12.sp,
            color = Navy900
          )
          Spacer(modifier = Modifier.height(2.dp))
          Text(
            text = if (specimen.gramStatus.contains("Positive"))
              "Thick multi-layered peptidoglycan retains Crystal Violet-Iodine (CV-I) complex upon 95% ethanol wash, resisting decolorization."
            else
              "Thin peptidoglycan + outer lipopolysaccharide membrane dissolves in alcohol, releasing CV-I complex. Stained pink/red by Safranin counterstain.",
            fontSize = 10.sp,
            color = Color(0xFF475569)
          )
        }
      }
    }
  }
}

@Composable
private fun MicroscopeCanvas(
  specimen: MicrobeSpecimen,
  magnification: Int,
  blurAmount: Float
) {
  Canvas(modifier = Modifier.fillMaxSize()) {
    val w = size.width
    val h = size.height
    val center = Offset(w * 0.5f, h * 0.5f)
    val fieldRadius = h * 0.44f

    // Circular illuminated aperture background (warm yellowish/white halogen light)
    drawCircle(
      brush = Brush.radialGradient(
        colors = listOf(Color(0xFFFFFBEB), Color(0xFFFEF3C7), Color(0xFFD97706).copy(alpha = 0.3f)),
        center = center,
        radius = fieldRadius
      ),
      radius = fieldRadius,
      center = center
    )

    // Dark iris diaphragm border
    drawCircle(
      color = Color(0xFF0F172A),
      radius = fieldRadius,
      center = center,
      style = Stroke(width = 16f)
    )

    // Cell size and density scaling based on magnification
    val scale = when (magnification) {
      100 -> 0.3f
      400 -> 1.0f
      else -> 2.2f // 1000x Oil immersion
    }

    val cellColor = specimen.stainColor.copy(alpha = (1.0f - blurAmount * 0.07f).coerceIn(0.2f, 1.0f))
    val blurRadiusAdd = blurAmount * 1.5f

    val rng = Random(specimen.name.hashCode())

    // Render bacterial cells inside aperture
    val cellCount = when (magnification) {
      100 -> 90
      400 -> 45
      else -> 25
    }

    val isCocci = specimen.morphology.contains("Cocci", ignoreCase = true)

    for (i in 0 until cellCount) {
      val angle = rng.nextFloat() * 2 * kotlin.math.PI.toFloat()
      val dist = rng.nextFloat() * (fieldRadius - 35f)
      val cx = center.x + dist * kotlin.math.cos(angle)
      val cy = center.y + dist * kotlin.math.sin(angle)

      if (isCocci) {
        // Spherical cocci
        val r = (4f * scale) + blurRadiusAdd
        drawCircle(color = cellColor, radius = r, center = Offset(cx, cy))
        // Occasional cluster pairing
        if (i % 2 == 0) {
          drawCircle(color = cellColor, radius = r, center = Offset(cx + r * 1.5f, cy + r * 0.5f))
        }
      } else {
        // Cylindrical bacilli rods
        val rodW = (12f * scale) + blurRadiusAdd
        val rodH = (4.5f * scale) + blurRadiusAdd
        val rodAngle = rng.nextFloat() * 3.14f
        drawCircle(color = cellColor, radius = rodH, center = Offset(cx, cy))
        drawCircle(color = cellColor, radius = rodH, center = Offset(cx + rodW * kotlin.math.cos(rodAngle), cy + rodW * kotlin.math.sin(rodAngle)))
        drawLine(
          color = cellColor,
          start = Offset(cx, cy),
          end = Offset(cx + rodW * kotlin.math.cos(rodAngle), cy + rodW * kotlin.math.sin(rodAngle)),
          strokeWidth = rodH * 1.8f
        )
      }
    }

    // Microscope stage grid / scale bar
    val scaleBarLengthPx = 40f * scale
    drawLine(
      color = Color(0x88000000),
      start = Offset(center.x - fieldRadius + 30f, center.y + fieldRadius - 20f),
      end = Offset(center.x - fieldRadius + 30f + scaleBarLengthPx, center.y + fieldRadius - 20f),
      strokeWidth = 3f
    )
  }
}

@Composable
private fun BioMetric(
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
        fontSize = 11.sp,
        color = accentColor,
        maxLines = 1
      )
    }
  }
}
