package com.example.ui.components

import android.graphics.Paint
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
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.FastForward
import androidx.compose.material.icons.filled.Grain
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.Opacity
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Timeline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.Navy800
import com.example.ui.theme.Navy900
import com.example.ui.theme.Teal500
import com.example.ui.theme.analyticalColors
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.math.min
import kotlin.math.max
import kotlin.math.round

/**
 * Classification of chemical bonding mechanisms visualized in the Canvas engine.
 */
enum class BondingMechanism(val displayName: String) {
  COVALENT_NONPOLAR("Nonpolar Covalent (Symmetric Sharing)"),
  COVALENT_POLAR("Polar Covalent (Unequal Dipole Sharing)"),
  COVALENT_MULTIPLE_DOUBLE("Double Covalent (σ + π Bond)"),
  COVALENT_MULTIPLE_TRIPLE("Triple Covalent (σ + 2π Bond)"),
  IONIC_TRANSFER("Ionic Bonding (Valence Electron Transfer)")
}

/**
 * Visual representation of an atom participating in bond formation.
 */
data class BondingAtom(
  val symbol: String,
  val name: String,
  val atomicNumber: Int,
  val valenceElectrons: Int,
  val electronegativity: Double,
  val radiusDp: Float,
  val baseColor: Color,
  // Relative position coordinates normalized to canvas [-1f .. 1f]
  val reactantNormPos: Offset,
  val productNormPos: Offset
)

/**
 * Specification for a chemical bond formed between two atoms.
 */
data class BondingConnection(
  val atomAIndex: Int,
  val atomBIndex: Int,
  val bondOrder: Int, // 1 = Single, 2 = Double, 3 = Triple
  val bondLengthPm: Double,
  val bondEnergyKj: Double,
  val sharedElectrons: Int
)

/**
 * Preset chemical reaction scenario for molecular bonding animation.
 */
data class ReactionBondingScenario(
  val id: String,
  val title: String,
  val equation: String,
  val mechanism: BondingMechanism,
  val description: String,
  val deltaH: Double, // kJ/mol
  val activationEnergyKj: Double, // kJ/mol
  val atoms: List<BondingAtom>,
  val productBonds: List<BondingConnection>,
  val transitionStateNote: String
)

object MolecularBondingCatalog {

  val ammoniaSynthesis = ReactionBondingScenario(
    id = "haber_ammonia",
    title = "Haber-Bosch Ammonia Synthesis",
    equation = "N₂ + 3H₂ ⇌ 2NH₃",
    mechanism = BondingMechanism.COVALENT_POLAR,
    description = "Cleavage of the ultra-strong N≡N triple bond (945 kJ/mol) and H-H single bonds, forming trigonal pyramidal NH₃ with 3 polar N-H covalent bonds and a lone pair.",
    deltaH = -92.4,
    activationEnergyKj = 65.0,
    atoms = listOf(
      // Central Nitrogen
      BondingAtom("N", "Nitrogen", 7, 5, 3.04, 32f, Color(0xFF38BDF8), Offset(-0.4f, -0.3f), Offset(0.0f, -0.08f)),
      // Three Hydrogen atoms
      BondingAtom("H", "Hydrogen 1", 1, 1, 2.20, 18f, Color(0xFFF8FAFC), Offset(-0.7f, 0.4f), Offset(-0.35f, 0.22f)),
      BondingAtom("H", "Hydrogen 2", 1, 1, 2.20, 18f, Color(0xFFF8FAFC), Offset(0.0f, 0.6f), Offset(0.0f, 0.38f)),
      BondingAtom("H", "Hydrogen 3", 1, 1, 2.20, 18f, Color(0xFFF8FAFC), Offset(0.7f, 0.4f), Offset(0.35f, 0.22f))
    ),
    productBonds = listOf(
      BondingConnection(0, 1, 1, 101.7, 391.0, 2),
      BondingConnection(0, 2, 1, 101.7, 391.0, 2),
      BondingConnection(0, 3, 1, 101.7, 391.0, 2)
    ),
    transitionStateNote = "Activated Complex: Iron catalyst bed weakens N≡N triple bond, allowing synchronous hydrogen adatom insertion."
  )

  val waterSynthesis = ReactionBondingScenario(
    id = "water_synthesis",
    title = "Water Synthesis (Hydrogen-Oxygen Combustion)",
    equation = "2H₂ + O₂ → 2H₂O",
    mechanism = BondingMechanism.COVALENT_POLAR,
    description = "Homolytic cleavage of O=O double bond (498 kJ/mol) and H-H bonds, forming strongly polar bent water molecules (104.5° bond angle) with 2 lone pairs.",
    deltaH = -285.8,
    activationEnergyKj = 45.0,
    atoms = listOf(
      BondingAtom("O", "Oxygen", 8, 6, 3.44, 30f, Color(0xFFEF4444), Offset(0.0f, -0.45f), Offset(0.0f, -0.06f)),
      BondingAtom("H", "Hydrogen 1", 1, 1, 2.20, 18f, Color(0xFFF8FAFC), Offset(-0.65f, 0.4f), Offset(-0.32f, 0.22f)),
      BondingAtom("H", "Hydrogen 2", 1, 1, 2.20, 18f, Color(0xFFF8FAFC), Offset(0.65f, 0.4f), Offset(0.32f, 0.22f))
    ),
    productBonds = listOf(
      BondingConnection(0, 1, 1, 95.8, 464.0, 2),
      BondingConnection(0, 2, 1, 95.8, 464.0, 2)
    ),
    transitionStateNote = "Transition State: Radical H• attacks O=O bond, transitioning through an excited [H···O···O···H]‡ barrier."
  )

  val sodiumChloride = ReactionBondingScenario(
    id = "nacl_ionic",
    title = "Sodium Chloride Ionic Synthesis",
    equation = "2Na + Cl₂ → 2NaCl",
    mechanism = BondingMechanism.IONIC_TRANSFER,
    description = "Complete transfer of 3s¹ valence electron from low-electronegativity Sodium (χ=0.93) to Chlorine (χ=3.16), forming electrostatic Na⁺ and Cl⁻ ionic crystal pair.",
    deltaH = -411.2,
    activationEnergyKj = 28.0,
    atoms = listOf(
      BondingAtom("Na", "Sodium", 11, 1, 0.93, 34f, Color(0xFFF59E0B), Offset(-0.55f, 0.0f), Offset(-0.25f, 0.0f)),
      BondingAtom("Cl", "Chlorine", 17, 7, 3.16, 32f, Color(0xFF10B981), Offset(0.55f, 0.0f), Offset(0.25f, 0.0f))
    ),
    productBonds = listOf(
      BondingConnection(0, 1, 1, 236.0, 787.0, 2)
    ),
    transitionStateNote = "Electron Transfer: Coulombic attraction dominates as Na 3s¹ electron jumps across ionization threshold into Cl 3p shell."
  )

  val carbonDioxide = ReactionBondingScenario(
    id = "co2_double_bonds",
    title = "Carbon Dioxide Complete Combustion",
    equation = "C + O₂ → CO₂",
    mechanism = BondingMechanism.COVALENT_MULTIPLE_DOUBLE,
    description = "Formation of two strong covalent double bonds (O=C=O) with sp hybridization, resulting in a perfectly linear 180° molecule with zero net dipole.",
    deltaH = -393.5,
    activationEnergyKj = 72.0,
    atoms = listOf(
      BondingAtom("C", "Carbon", 6, 4, 2.55, 28f, Color(0xFF94A3B8), Offset(0.0f, -0.4f), Offset(0.0f, 0.0f)),
      BondingAtom("O", "Oxygen 1", 8, 6, 3.44, 30f, Color(0xFFEF4444), Offset(-0.6f, 0.35f), Offset(-0.42f, 0.0f)),
      BondingAtom("O", "Oxygen 2", 8, 6, 3.44, 30f, Color(0xFFEF4444), Offset(0.6f, 0.35f), Offset(0.42f, 0.0f))
    ),
    productBonds = listOf(
      BondingConnection(0, 1, 2, 116.3, 799.0, 4),
      BondingConnection(0, 2, 2, 116.3, 799.0, 4)
    ),
    transitionStateNote = "Transition State: Overlapping p_y and p_z orbitals form orthogonal π clouds while sp hybrids form σ framework."
  )

  val methaneFormation = ReactionBondingScenario(
    id = "methane_bonding",
    title = "Methane C-H Tetrahedral Bonding",
    equation = "C + 2H₂ → CH₄",
    mechanism = BondingMechanism.COVALENT_NONPOLAR,
    description = "Carbon promotes 2s electron to 2p forming 4 equivalent sp³ hybrid orbitals that overlap with 1s Hydrogen orbitals at 109.5° angles.",
    deltaH = -74.8,
    activationEnergyKj = 55.0,
    atoms = listOf(
      BondingAtom("C", "Carbon", 6, 4, 2.55, 30f, Color(0xFF94A3B8), Offset(0.0f, -0.3f), Offset(0.0f, 0.0f)),
      BondingAtom("H", "Hydrogen 1", 1, 1, 2.20, 18f, Color(0xFFF8FAFC), Offset(-0.6f, -0.4f), Offset(0.0f, -0.35f)),
      BondingAtom("H", "Hydrogen 2", 1, 1, 2.20, 18f, Color(0xFFF8FAFC), Offset(-0.6f, 0.4f), Offset(-0.35f, 0.2f)),
      BondingAtom("H", "Hydrogen 3", 1, 1, 2.20, 18f, Color(0xFFF8FAFC), Offset(0.6f, 0.4f), Offset(0.35f, 0.2f)),
      BondingAtom("H", "Hydrogen 4", 1, 1, 2.20, 18f, Color(0xFFF8FAFC), Offset(0.6f, -0.4f), Offset(0.0f, 0.35f))
    ),
    productBonds = listOf(
      BondingConnection(0, 1, 1, 108.7, 413.0, 2),
      BondingConnection(0, 2, 1, 108.7, 413.0, 2),
      BondingConnection(0, 3, 1, 108.7, 413.0, 2),
      BondingConnection(0, 4, 1, 108.7, 413.0, 2)
    ),
    transitionStateNote = "sp³ Orbital Hybridization: Carbon s-p orbital mixing creates directional lobes minimizing electron pair repulsion."
  )

  val allScenarios = listOf(
    ammoniaSynthesis,
    waterSynthesis,
    sodiumChloride,
    carbonDioxide,
    methaneFormation
  )
}

/**
 * Interactive Compose Canvas component visualizing the molecular bonding process.
 * Animates reactant approach, valence electron cloud overlap, transition state activation,
 * bond formation (single, double, triple, and ionic), harmonic bond vibrations, and potential energy sync.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MolecularBondingVisualizer(
  modifier: Modifier = Modifier,
  initialScenarioId: String? = null
) {
  val analytical = MaterialTheme.analyticalColors
  val scenarios = MolecularBondingCatalog.allScenarios

  var selectedScenario by remember {
    mutableStateOf(scenarios.find { it.id == initialScenarioId } ?: scenarios.first())
  }

  // Reaction Coordinate Progress (0f = Reactants, 0.5f = Transition State, 1f = Bonded Products)
  var reactionProgress by remember { mutableFloatStateOf(0.0f) }
  var isAutoPlaying by remember { mutableStateOf(true) }
  var playSpeed by remember { mutableFloatStateOf(1.0f) }

  // Visual Display Toggles
  var showElectronClouds by remember { mutableStateOf(true) }
  var showEnergyCurve by remember { mutableStateOf(true) }
  var showVibrationalModes by remember { mutableStateOf(true) }
  var showOrbitalLabels by remember { mutableStateOf(true) }

  // Continuous 60fps clock for electron circulation, orbital pulsing, and bond vibration
  val infiniteTransition = rememberInfiniteTransition(label = "bonding_ticker")
  val timeElapsed by infiniteTransition.animateFloat(
    initialValue = 0f,
    targetValue = 2f * PI.toFloat(),
    animationSpec = infiniteRepeatable(
      animation = tween(durationMillis = 3000, easing = LinearEasing),
      repeatMode = RepeatMode.Restart
    ),
    label = "orbital_time"
  )

  // Auto-play progress looper (advances 0 -> 1 -> holds -> resets to 0)
  LaunchedEffect(isAutoPlaying, playSpeed) {
    while (isAutoPlaying) {
      delay(30)
      reactionProgress += (0.008f * playSpeed)
      if (reactionProgress > 1.25f) {
        // Reset to reactants after brief pause at completed product
        reactionProgress = 0.0f
      }
    }
  }

  Card(
    modifier = modifier
      .fillMaxWidth()
      .testTag("molecular_bonding_visualizer_card"),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    shape = RoundedCornerShape(16.dp),
    border = androidx.compose.foundation.BorderStroke(1.5.dp, analytical.cardBorder)
  ) {
    Column(modifier = Modifier.padding(14.dp)) {
      // Header: Title and Scenario Selector
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
              .size(32.dp)
              .clip(CircleShape)
              .background(analytical.spectralCyan.copy(alpha = 0.2f))
          ) {
            Icon(
              imageVector = Icons.Default.Grain,
              contentDescription = null,
              tint = analytical.spectralCyan,
              modifier = Modifier.size(18.dp)
            )
          }
          Spacer(modifier = Modifier.width(8.dp))
          Column {
            Text(
              text = "MOLECULAR BONDING ANIMATION",
              style = MaterialTheme.typography.labelSmall.copy(
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp,
                color = analytical.spectralCyan
              )
            )
            Text(
              text = "Canvas Orbital Overlap • Bond Formation • Energy Profile",
              style = MaterialTheme.typography.bodySmall.copy(
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 11.sp
              )
            )
          }
        }

        // Active state badge
        val clampedProgress = reactionProgress.coerceIn(0f, 1f)
        val stageLabel = when {
          clampedProgress < 0.25f -> "REACTANTS"
          clampedProgress in 0.25f..0.75f -> "TRANSITION STATE [‡]"
          else -> "BONDED PRODUCT"
        }
        val stageColor = when {
          clampedProgress < 0.25f -> analytical.spectralCobalt
          clampedProgress in 0.25f..0.75f -> analytical.spectralAmber
          else -> analytical.spectralEmerald
        }

        Box(
          modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(stageColor.copy(alpha = 0.2f))
            .border(1.dp, stageColor, RoundedCornerShape(6.dp))
            .padding(horizontal = 8.dp, vertical = 3.dp)
        ) {
          Text(
            text = stageLabel,
            style = MaterialTheme.typography.labelSmall.copy(
              fontFamily = FontFamily.Monospace,
              fontWeight = FontWeight.Bold,
              fontSize = 9.sp,
              color = stageColor
            )
          )
        }
      }

      Spacer(modifier = Modifier.height(10.dp))

      // Scenario Chips Selection Row
      FlowRow(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
        modifier = Modifier.fillMaxWidth()
      ) {
        scenarios.forEach { sc ->
          val isSelected = sc.id == selectedScenario.id
          Box(
            modifier = Modifier
              .clip(RoundedCornerShape(8.dp))
              .background(
                if (isSelected) analytical.spectralCyan.copy(alpha = 0.25f)
                else MaterialTheme.colorScheme.surfaceVariant
              )
              .border(
                width = 1.dp,
                color = if (isSelected) analytical.spectralCyan else analytical.cardBorder,
                shape = RoundedCornerShape(8.dp)
              )
              .clickable {
                selectedScenario = sc
                reactionProgress = 0.0f
              }
              .padding(horizontal = 8.dp, vertical = 4.dp)
              .testTag("bonding_scenario_chip_${sc.id}")
          ) {
            Text(
              text = sc.title.split(" ").take(2).joinToString(" "),
              style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                fontSize = 11.sp,
                color = if (isSelected) analytical.spectralCyan else MaterialTheme.colorScheme.onSurface
              )
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(12.dp))

      // Balanced Equation Banner & Mechanism Details
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .clip(RoundedCornerShape(10.dp))
          .background(analytical.digitalDisplayBg)
          .border(1.dp, analytical.cardBorder, RoundedCornerShape(10.dp))
          .padding(10.dp)
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Column {
            Text(
              text = selectedScenario.equation,
              style = MaterialTheme.typography.titleMedium.copy(
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                color = analytical.spectralCyan
              )
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
              text = "Mechanism: ${selectedScenario.mechanism.displayName}",
              style = MaterialTheme.typography.bodySmall.copy(
                fontSize = 10.sp,
                color = analytical.spectralAmber
              )
            )
          }

          Column(horizontalAlignment = Alignment.End) {
            Text(
              text = "ΔH: ${selectedScenario.deltaH} kJ/mol",
              style = MaterialTheme.typography.labelSmall.copy(
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                color = if (selectedScenario.deltaH < 0) analytical.spectralEmerald else analytical.spectralAmber
              )
            )
            Text(
              text = "Ea: ${selectedScenario.activationEnergyKj} kJ/mol",
              style = MaterialTheme.typography.labelSmall.copy(
                fontFamily = FontFamily.Monospace,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 10.sp
              )
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(12.dp))

      // THE CORE ANIMATED CANVAS
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .height(280.dp)
          .clip(RoundedCornerShape(14.dp))
          .background(Color(0xFF040810))
          .border(1.dp, analytical.cardBorder, RoundedCornerShape(14.dp))
          .testTag("molecular_bonding_canvas_container")
      ) {
        val clampedXi = reactionProgress.coerceIn(0f, 1f)

        Canvas(
          modifier = Modifier
            .fillMaxSize()
            .testTag("molecular_bonding_canvas")
        ) {
          // Always rely strictly on DrawScope properties size.width and size.height
          val canvasWidth = size.width
          val canvasHeight = size.height
          val centerX = canvasWidth / 2f
          val centerY = canvasHeight / 2f
          val minDimension = min(canvasWidth, canvasHeight)

          // 1. Draw Analytical Coordinate Grid
          drawAnalyticalGrid(canvasWidth, canvasHeight)

          // 2. Compute animated atom center positions based on reaction coordinate xi
          val atomPositions = selectedScenario.atoms.map { atom ->
            // Interpolate position from Reactant position to Product position
            val interpX = lerp(atom.reactantNormPos.x, atom.productNormPos.x, clampedXi)
            val interpY = lerp(atom.reactantNormPos.y, atom.productNormPos.y, clampedXi)

            // Add harmonic bond vibration when bond has formed (xi > 0.8f)
            val vibrationOffset = if (showVibrationalModes && clampedXi > 0.75f) {
              val vibMag = 2.5f * (clampedXi - 0.75f) / 0.25f
              val freq = timeElapsed * 6f + atom.atomicNumber.toFloat()
              Offset(cos(freq) * vibMag, sin(freq) * vibMag)
            } else Offset.Zero

            Offset(
              x = centerX + (interpX * minDimension * 0.42f) + vibrationOffset.x,
              y = centerY + (interpY * minDimension * 0.42f) + vibrationOffset.y
            )
          }

          // 3. Draw Active Bonds / Molecular Bridges
          drawBondConnections(
            scenario = selectedScenario,
            atomPositions = atomPositions,
            reactionProgress = clampedXi,
            timeElapsed = timeElapsed,
            showVibration = showVibrationalModes
          )

          // 4. Draw Electron Clouds, Wavefunctions & Orbiting Valence Electrons
          if (showElectronClouds) {
            drawElectronCloudsAndOrbitals(
              scenario = selectedScenario,
              atomPositions = atomPositions,
              reactionProgress = clampedXi,
              timeElapsed = timeElapsed
            )
          }

          // 5. Draw Atoms (Nuclei with 3D gradient, outer shell borders, labels)
          for (i in selectedScenario.atoms.indices) {
            val atom = selectedScenario.atoms[i]
            val pos = atomPositions[i]
            drawAtomNode(
              atom = atom,
              pos = pos,
              reactionProgress = clampedXi,
              timeElapsed = timeElapsed,
              showLabels = showOrbitalLabels
            )
          }

          // 6. Draw Potential Energy Synchronized Profile Mini-Plot in corner
          if (showEnergyCurve) {
            drawEnergyProfileOverlay(
              canvasWidth = canvasWidth,
              canvasHeight = canvasHeight,
              deltaH = selectedScenario.deltaH,
              ea = selectedScenario.activationEnergyKj,
              currentXi = clampedXi
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(10.dp))

      // Reaction Coordinate Scrubber Slider
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Text(
          text = "Reaction Coordinate (ξ): ${round(reactionProgress.coerceIn(0f, 1f) * 100).toInt()}%",
          style = MaterialTheme.typography.labelSmall.copy(
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
          )
        )
        Text(
          text = if (reactionProgress < 0.3f) "Reactant Approach"
          else if (reactionProgress < 0.75f) "Orbital Overlap / Barrier"
          else "Stable Covalent Minimum",
          style = MaterialTheme.typography.bodySmall.copy(
            fontSize = 11.sp,
            color = analytical.spectralAmber
          )
        )
      }

      Slider(
        value = reactionProgress.coerceIn(0f, 1f),
        onValueChange = {
          reactionProgress = it
          isAutoPlaying = false // Pause when user scrubs manually
        },
        colors = SliderDefaults.colors(
          thumbColor = analytical.spectralCyan,
          activeTrackColor = analytical.spectralCyan
        ),
        modifier = Modifier.testTag("reaction_coordinate_scrubber_slider")
      )

      // Animation Playback & Step Controls
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
      ) {
        Button(
          onClick = { isAutoPlaying = !isAutoPlaying },
          colors = ButtonDefaults.buttonColors(
            containerColor = if (isAutoPlaying) analytical.spectralAmber else analytical.spectralEmerald
          ),
          modifier = Modifier
            .weight(1.2f)
            .testTag("bonding_play_pause_button")
        ) {
          Icon(
            imageVector = if (isAutoPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
            contentDescription = null,
            tint = Color.Black,
            modifier = Modifier.size(16.dp)
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            text = if (isAutoPlaying) "Pause" else "Animate",
            color = Color.Black,
            fontWeight = FontWeight.Bold
          )
        }

        OutlinedButton(
          onClick = {
            isAutoPlaying = false
            reactionProgress = if (reactionProgress >= 1f) 0f else min(1f, reactionProgress + 0.15f)
          },
          modifier = Modifier
            .weight(1f)
            .testTag("bonding_step_forward_button")
        ) {
          Icon(imageVector = Icons.Default.FastForward, contentDescription = null, modifier = Modifier.size(16.dp))
          Spacer(modifier = Modifier.width(4.dp))
          Text("Step +15%")
        }

        IconButton(
          onClick = {
            reactionProgress = 0f
            isAutoPlaying = false
          },
          modifier = Modifier
            .size(40.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .testTag("bonding_reset_button")
        ) {
          Icon(imageVector = Icons.Default.Refresh, contentDescription = "Reset to Reactants")
        }
      }

      Spacer(modifier = Modifier.height(10.dp))

      // Visual Display Toggle Chips
      Text(
        text = "CANVAS DISPLAY LAYERS:",
        style = MaterialTheme.typography.labelSmall.copy(
          fontFamily = FontFamily.Monospace,
          fontWeight = FontWeight.Bold,
          fontSize = 10.sp,
          color = MaterialTheme.colorScheme.onSurfaceVariant
        )
      )
      Spacer(modifier = Modifier.height(4.dp))

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
      ) {
        DisplayToggleChip(
          label = "Electron Clouds",
          isActive = showElectronClouds,
          onToggle = { showElectronClouds = !showElectronClouds },
          modifier = Modifier.weight(1f)
        )
        DisplayToggleChip(
          label = "Energy Curve",
          isActive = showEnergyCurve,
          onToggle = { showEnergyCurve = !showEnergyCurve },
          modifier = Modifier.weight(1f)
        )
        DisplayToggleChip(
          label = "Vibrations",
          isActive = showVibrationalModes,
          onToggle = { showVibrationalModes = !showVibrationalModes },
          modifier = Modifier.weight(1f)
        )
      }

      Spacer(modifier = Modifier.height(10.dp))

      // Pedagogical Transition State Explanatory Card
      Card(
        colors = CardDefaults.cardColors(
          containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
        ),
        shape = RoundedCornerShape(10.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, analytical.cardBorder),
        modifier = Modifier.fillMaxWidth()
      ) {
        Row(
          modifier = Modifier.padding(10.dp),
          verticalAlignment = Alignment.Top
        ) {
          Icon(
            imageVector = Icons.Default.Info,
            contentDescription = null,
            tint = analytical.spectralAmber,
            modifier = Modifier.size(16.dp)
          )
          Spacer(modifier = Modifier.width(8.dp))
          Text(
            text = selectedScenario.transitionStateNote,
            style = MaterialTheme.typography.bodySmall.copy(
              fontSize = 11.sp,
              color = MaterialTheme.colorScheme.onSurface,
              lineHeight = 15.sp
            )
          )
        }
      }
    }
  }
}

/**
 * Toggle chip for visual canvas overlay layers.
 */
@Composable
private fun DisplayToggleChip(
  label: String,
  isActive: Boolean,
  onToggle: () -> Unit,
  modifier: Modifier = Modifier
) {
  val analytical = MaterialTheme.analyticalColors
  Box(
    modifier = modifier
      .clip(RoundedCornerShape(6.dp))
      .background(
        if (isActive) analytical.spectralCobalt.copy(alpha = 0.2f)
        else MaterialTheme.colorScheme.surfaceVariant
      )
      .border(
        width = 1.dp,
        color = if (isActive) analytical.spectralCobalt else analytical.cardBorder,
        shape = RoundedCornerShape(6.dp)
      )
      .clickable { onToggle() }
      .padding(vertical = 6.dp),
    contentAlignment = Alignment.Center
  ) {
    Text(
      text = label,
      style = MaterialTheme.typography.labelSmall.copy(
        fontWeight = if (isActive) FontWeight.Bold else FontWeight.Normal,
        fontSize = 10.sp,
        color = if (isActive) analytical.spectralCobalt else MaterialTheme.colorScheme.onSurfaceVariant
      )
    )
  }
}

/**
 * Draws the high-contrast analytical laboratory background grid.
 */
private fun DrawScope.drawAnalyticalGrid(width: Float, height: Float) {
  val gridColor = Color(0xFF0F172A)
  val step = 28f

  var x = 0f
  while (x < width) {
    drawLine(
      color = gridColor,
      start = Offset(x, 0f),
      end = Offset(x, height),
      strokeWidth = 1f
    )
    x += step
  }

  var y = 0f
  while (y < height) {
    drawLine(
      color = gridColor,
      start = Offset(0f, y),
      end = Offset(width, y),
      strokeWidth = 1f
    )
    y += step
  }
}

/**
 * Draws animated covalent bonds (single, double, triple) or ionic electrostatic flux fields.
 */
private fun DrawScope.drawBondConnections(
  scenario: ReactionBondingScenario,
  atomPositions: List<Offset>,
  reactionProgress: Float,
  timeElapsed: Float,
  showVibration: Boolean
) {
  // Bonds only start materializing when atoms come within interaction proximity (progress > 0.3f)
  if (reactionProgress < 0.3f) return
  val bondAlpha = ((reactionProgress - 0.3f) / 0.7f).coerceIn(0f, 1f)

  for (bond in scenario.productBonds) {
    if (bond.atomAIndex >= atomPositions.size || bond.atomBIndex >= atomPositions.size) continue
    val posA = atomPositions[bond.atomAIndex]
    val posB = atomPositions[bond.atomBIndex]

    val dx = posB.x - posA.x
    val dy = posB.y - posA.y
    val dist = sqrt(dx * dx + dy * dy)
    if (dist < 1e-4) continue

    // Normal vector perpendicular to the bond line
    val nx = -dy / dist
    val ny = dx / dist

    when (scenario.mechanism) {
      BondingMechanism.IONIC_TRANSFER -> {
        // Draw dashed electrostatic field lines between Na+ and Cl-
        val pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), timeElapsed * 15f)
        drawLine(
          color = Color(0xFFF59E0B).copy(alpha = bondAlpha * 0.85f),
          start = posA,
          end = posB,
          strokeWidth = 3f,
          pathEffect = pathEffect
        )

        // Electrostatic attractive force glow pulse
        val mid = Offset((posA.x + posB.x) / 2f, (posA.y + posB.y) / 2f)
        drawCircle(
          brush = Brush.radialGradient(
            colors = listOf(Color(0xFFF59E0B).copy(alpha = bondAlpha * 0.4f), Color.Transparent),
            center = mid,
            radius = dist * 0.4f
          ),
          radius = dist * 0.4f,
          center = mid
        )
      }

      BondingMechanism.COVALENT_MULTIPLE_DOUBLE -> {
        // Draw dual parallel glowing beam bridges (σ bond and π bond)
        val spacing = 7f
        val offsetVec = Offset(nx * spacing, ny * spacing)

        // Upper beam
        drawLine(
          brush = Brush.linearGradient(
            colors = listOf(Color(0xFF00E5FF).copy(alpha = bondAlpha), Color(0xFF00FF66).copy(alpha = bondAlpha)),
            start = posA,
            end = posB
          ),
          start = posA + offsetVec,
          end = posB + offsetVec,
          strokeWidth = 4.5f,
          cap = StrokeCap.Round
        )

        // Lower beam
        drawLine(
          brush = Brush.linearGradient(
            colors = listOf(Color(0xFF00E5FF).copy(alpha = bondAlpha), Color(0xFF00FF66).copy(alpha = bondAlpha)),
            start = posA,
            end = posB
          ),
          start = posA - offsetVec,
          end = posB - offsetVec,
          strokeWidth = 4.5f,
          cap = StrokeCap.Round
        )
      }

      BondingMechanism.COVALENT_MULTIPLE_TRIPLE -> {
        // Draw triple covalent beam bridges (one σ and two π bonds)
        val spacing = 8f
        val offsetVec = Offset(nx * spacing, ny * spacing)

        // Central σ bond
        drawLine(
          color = Color(0xFF00E5FF).copy(alpha = bondAlpha),
          start = posA,
          end = posB,
          strokeWidth = 4f,
          cap = StrokeCap.Round
        )
        // Top π bond
        drawLine(
          color = Color(0xFF38BDF8).copy(alpha = bondAlpha * 0.85f),
          start = posA + offsetVec,
          end = posB + offsetVec,
          strokeWidth = 3.5f,
          cap = StrokeCap.Round
        )
        // Bottom π bond
        drawLine(
          color = Color(0xFF38BDF8).copy(alpha = bondAlpha * 0.85f),
          start = posA - offsetVec,
          end = posB - offsetVec,
          strokeWidth = 3.5f,
          cap = StrokeCap.Round
        )
      }

      else -> {
        // Standard Single Covalent Bond (e.g. N-H in NH3, O-H in H2O, C-H in CH4)
        // Core luminous beam
        drawLine(
          brush = Brush.linearGradient(
            colors = listOf(Color(0xFF00E5FF).copy(alpha = bondAlpha), Color(0xFF00FF66).copy(alpha = bondAlpha)),
            start = posA,
            end = posB
          ),
          start = posA,
          end = posB,
          strokeWidth = 4f,
          cap = StrokeCap.Round
        )

        // Soft outer electron density glow
        drawLine(
          color = Color(0xFF00E5FF).copy(alpha = bondAlpha * 0.35f),
          start = posA,
          end = posB,
          strokeWidth = 10f,
          cap = StrokeCap.Round
        )
      }
    }
  }
}

/**
 * Draws valence electron clouds and circulating electrons between bonded nuclei.
 */
private fun DrawScope.drawElectronCloudsAndOrbitals(
  scenario: ReactionBondingScenario,
  atomPositions: List<Offset>,
  reactionProgress: Float,
  timeElapsed: Float
) {
  // If Ionic, animate electron jumping across
  if (scenario.mechanism == BondingMechanism.IONIC_TRANSFER && atomPositions.size >= 2) {
    val posNa = atomPositions[0]
    val posCl = atomPositions[1]

    // Electron transfer progress moves from 0 to 1 during xi in [0.35 .. 0.75]
    val transferFrac = ((reactionProgress - 0.35f) / 0.4f).coerceIn(0f, 1f)
    val electronPos = Offset(
      x = lerp(posNa.x, posCl.x, transferFrac),
      y = lerp(posNa.y, posCl.y, transferFrac) + (sin(transferFrac * PI.toFloat()) * -25f)
    )

    // Draw transferred electron with cyan aura
    drawCircle(
      color = Color(0xFF00FFFF),
      radius = 5f,
      center = electronPos
    )
    drawCircle(
      color = Color(0xFF00FFFF).copy(alpha = 0.4f),
      radius = 10f,
      center = electronPos
    )
    return
  }

  // Covalent Shared Electron Pairs
  for (bond in scenario.productBonds) {
    if (bond.atomAIndex >= atomPositions.size || bond.atomBIndex >= atomPositions.size) continue
    val posA = atomPositions[bond.atomAIndex]
    val posB = atomPositions[bond.atomBIndex]

    val midX = (posA.x + posB.x) / 2f
    val midY = (posA.y + posB.y) / 2f
    val mid = Offset(midX, midY)

    val cloudAlpha = ((reactionProgress - 0.25f) / 0.75f).coerceIn(0f, 1f)
    if (cloudAlpha <= 0f) continue

    // Molecular Orbital Shared Electron Cloud (Oval / Elliptical Glow)
    val cloudRadius = 24f * cloudAlpha
    drawCircle(
      brush = Brush.radialGradient(
        colors = listOf(Color(0xFF00FF66).copy(alpha = 0.45f * cloudAlpha), Color.Transparent),
        center = mid,
        radius = cloudRadius
      ),
      radius = cloudRadius,
      center = mid
    )

    // Circulating shared valence electrons along oval trajectory
    val dx = posB.x - posA.x
    val dy = posB.y - posA.y
    val bondAngle = kotlin.math.atan2(dy, dx)

    val electronCount = bond.sharedElectrons
    for (e in 0 until electronCount) {
      val phase = timeElapsed * 3f + (e * (2f * PI.toFloat() / electronCount))
      val orbitRadiusX = 14f * cloudAlpha
      val orbitRadiusY = 7f * cloudAlpha

      // Rotate orbit along the bond axis
      val localX = cos(phase) * orbitRadiusX
      val localY = sin(phase) * orbitRadiusY

      val rotX = localX * cos(bondAngle) - localY * sin(bondAngle)
      val rotY = localX * sin(bondAngle) + localY * cos(bondAngle)

      val electronCoord = Offset(midX + rotX, midY + rotY)

      drawCircle(
        color = Color(0xFFFFFFFF),
        radius = 3.5f,
        center = electronCoord
      )
      drawCircle(
        color = Color(0xFF00FFFF).copy(alpha = 0.6f),
        radius = 7f,
        center = electronCoord
      )
    }
  }
}

/**
 * Draws an individual atom with 3D gradient spherical depth, outer electron shells, and element label.
 */
private fun DrawScope.drawAtomNode(
  atom: BondingAtom,
  pos: Offset,
  reactionProgress: Float,
  timeElapsed: Float,
  showLabels: Boolean
) {
  val r = atom.radiusDp

  // 1. Concentric Electron Shell Rings (dashed)
  val shellRadius = r + 14f
  drawCircle(
    color = atom.baseColor.copy(alpha = 0.22f),
    radius = shellRadius,
    center = pos,
    style = Stroke(
      width = 1.2f,
      pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 6f), timeElapsed * 8f)
    )
  )

  // 2. Spherical 3D Radial Gradient for the Atom Core
  val highlightCenter = Offset(pos.x - r * 0.35f, pos.y - r * 0.35f)
  drawCircle(
    brush = Brush.radialGradient(
      colors = listOf(Color.White.copy(alpha = 0.85f), atom.baseColor, atom.baseColor.copy(alpha = 0.65f)),
      center = highlightCenter,
      radius = r * 1.2f
    ),
    radius = r,
    center = pos
  )

  // 3. Crisp Atomic Boundary Ring
  drawCircle(
    color = atom.baseColor,
    radius = r,
    center = pos,
    style = Stroke(width = 1.8f)
  )

  // 4. Element Symbol Text via Native Canvas Paint
  if (showLabels) {
    val paint = Paint().apply {
      isAntiAlias = true
      textAlign = Paint.Align.CENTER
      textSize = if (r > 24f) 28f else 22f
      color = Color.White.toArgb()
      typeface = android.graphics.Typeface.DEFAULT_BOLD
    }
    // Vertical centering offset
    val fontMetrics = paint.fontMetrics
    val yOffset = -(fontMetrics.ascent + fontMetrics.descent) / 2f
    drawContext.canvas.nativeCanvas.drawText(
      atom.symbol,
      pos.x,
      pos.y + yOffset,
      paint
    )
  }
}

/**
 * Draws potential energy curve overlay in the bottom-right corner of the Canvas.
 * Synchronized with the current reaction progress coordinate xi.
 */
private fun DrawScope.drawEnergyProfileOverlay(
  canvasWidth: Float,
  canvasHeight: Float,
  deltaH: Double,
  ea: Double,
  currentXi: Float
) {
  val plotWidth = 110f
  val plotHeight = 65f
  val plotLeft = canvasWidth - plotWidth - 14f
  val plotTop = canvasHeight - plotHeight - 14f

  // Background box
  drawRoundRect(
    color = Color(0xFF0F172A).copy(alpha = 0.85f),
    topLeft = Offset(plotLeft, plotTop),
    size = Size(plotWidth, plotHeight),
    cornerRadius = CornerRadius(6f, 6f)
  )
  drawRoundRect(
    color = Color(0xFF334155),
    topLeft = Offset(plotLeft, plotTop),
    size = Size(plotWidth, plotHeight),
    cornerRadius = CornerRadius(6f, 6f),
    style = Stroke(width = 1f)
  )

  // Title
  val textPaint = Paint().apply {
    isAntiAlias = true
    textSize = 18f
    color = Color(0xFF38BDF8).toArgb()
    typeface = android.graphics.Typeface.MONOSPACE
  }
  drawContext.canvas.nativeCanvas.drawText(
    "E_pot vs ξ",
    plotLeft + 8f,
    plotTop + 18f,
    textPaint
  )

  // Path representing reaction energy coordinate
  val startY = plotTop + plotHeight * 0.65f
  val barrierY = plotTop + plotHeight * 0.22f
  val endY = if (deltaH < 0) plotTop + plotHeight * 0.82f else plotTop + plotHeight * 0.45f

  val energyPath = Path().apply {
    moveTo(plotLeft + 8f, startY)
    // Bezier curve through activation barrier to products
    cubicTo(
      plotLeft + plotWidth * 0.35f, startY - 5f,
      plotLeft + plotWidth * 0.45f, barrierY,
      plotLeft + plotWidth * 0.52f, barrierY
    )
    cubicTo(
      plotLeft + plotWidth * 0.62f, barrierY,
      plotLeft + plotWidth * 0.75f, endY,
      plotLeft + plotWidth - 8f, endY
    )
  }

  // Draw energy path
  drawPath(
    path = energyPath,
    color = Color(0xFF00FF66),
    style = Stroke(width = 2f)
  )

  // Current position glowing dot along path
  val progressDotX = plotLeft + 8f + (plotWidth - 16f) * currentXi
  val progressDotY = when {
    currentXi < 0.5f -> lerp(startY, barrierY, currentXi / 0.5f)
    else -> lerp(barrierY, endY, (currentXi - 0.5f) / 0.5f)
  }

  drawCircle(
    color = Color(0xFFFFEE00),
    radius = 3.5f,
    center = Offset(progressDotX, progressDotY)
  )
}

/**
 * Float linear interpolation utility.
 */
private fun lerp(start: Float, end: Float, fraction: Float): Float {
  return start + (end - start) * fraction
}
