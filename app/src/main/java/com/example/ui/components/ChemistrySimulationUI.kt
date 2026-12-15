package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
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
import androidx.compose.material.icons.filled.Compress
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Thermostat
import androidx.compose.material.icons.filled.Warning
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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.AppDatabase
import com.example.data.local.entity.ReactionLog
import com.example.data.local.entity.VolatilityRisk
import com.example.ui.theme.BorderLight
import com.example.ui.theme.Navy800
import com.example.ui.theme.Navy900
import com.example.ui.theme.Teal500
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.Locale
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt

import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.rememberCoroutineScope
import com.example.engine.ChemicalReactionSimulationController
import com.example.engine.ReactionKineticsEngine
import com.example.engine.model.ReactionSubstance
import com.example.engine.model.SubstancePhase
import com.example.engine.model.SubstanceRole

/**
 * ChemistrySimulationUI provides an interactive laboratory workbench for adjusting
 * chemical reaction parameters such as temperature and pressure using real-time sliders.
 *
 * It models:
 * - Arrhenius kinetics (k = A * exp(-Ea / RT))
 * - Le Chatelier equilibrium shifts under temperature & pressure
 * - Boyle's law piston compression and particle collision rates
 * - Catalyst activation barrier lowering
 * - Visual chamber feedback with dynamic gas density, color shifts, and thermal glow
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ChemistrySimulationUI(
  modifier: Modifier = Modifier,
  initialTemperature: Float = 298.15f, // 25 °C
  initialPressure: Float = 1.0f,       // 1.0 atm
  initialCatalyst: Float = 0.25f,      // 0.25 M
  simulationController: ChemicalReactionSimulationController? = null,
  onParametersChanged: ((temperatureK: Float, pressureAtm: Float, catalystM: Float) -> Unit)? = null,
  onOpenNotebook: (() -> Unit)? = null
) {
  // Primary Controlled Parameters
  var temperatureK by remember { mutableFloatStateOf(initialTemperature) }
  var pressureAtm by remember { mutableFloatStateOf(initialPressure) }
  var catalystConcentrationM by remember { mutableFloatStateOf(initialCatalyst) }

  // Reaction Preset Selection
  var selectedPreset by remember { mutableStateOf(ReactionPreset.HABER_BOSCH) }
  var selectedCatalystType by remember { mutableStateOf(CatalystType.PLATINUM) }

  // UI state toggles
  var isCelsiusUnit by remember { mutableStateOf(false) }
  var isSimulationRunning by remember { mutableStateOf(true) }
  var showNotebookDialog by remember { mutableStateOf(false) }
  val coroutineScope = rememberCoroutineScope()

  val controllerState = simulationController?.reactionState?.collectAsState()?.value

  val currentSubstances = remember(selectedPreset, controllerState?.substances) {
    if (controllerState != null && controllerState.substances.isNotEmpty()) {
      controllerState.substances
    } else {
      when (selectedPreset) {
        ReactionPreset.HABER_BOSCH -> listOf(
          ReactionSubstance("n2", "Nitrogen", "N₂", SubstanceRole.REACTANT, SubstancePhase.GAS, 28.01, 1.0, 1.0, 0.1, 1),
          ReactionSubstance("h2", "Hydrogen", "H₂", SubstanceRole.REACTANT, SubstancePhase.GAS, 2.02, 3.0, 3.0, 0.3, 3),
          ReactionSubstance("nh3", "Ammonia", "NH₃", SubstanceRole.PRODUCT, SubstancePhase.GAS, 17.03, 0.0, 0.0, 0.0, 2)
        )
        ReactionPreset.PEROXIDE_DECOMPOSITION -> listOf(
          ReactionSubstance("h2o2", "Hydrogen Peroxide", "H₂O₂", SubstanceRole.REACTANT, SubstancePhase.AQUEOUS, 34.01, 2.0, 2.0, 0.2, 2),
          ReactionSubstance("h2o", "Water", "H₂O", SubstanceRole.PRODUCT, SubstancePhase.LIQUID, 18.02, 0.0, 0.0, 0.0, 2),
          ReactionSubstance("o2", "Oxygen Gas", "O₂", SubstanceRole.PRODUCT, SubstancePhase.GAS, 32.0, 0.0, 0.0, 0.0, 1)
        )
        ReactionPreset.ESTERIFICATION -> listOf(
          ReactionSubstance("acetic_acid", "Acetic Acid", "CH₃COOH", SubstanceRole.REACTANT, SubstancePhase.LIQUID, 60.05, 1.0, 1.0, 0.1, 1),
          ReactionSubstance("ethanol", "Ethanol", "C₂H₅OH", SubstanceRole.REACTANT, SubstancePhase.LIQUID, 46.07, 1.0, 1.0, 0.1, 1),
          ReactionSubstance("ethyl_acetate", "Ethyl Acetate", "CH₃COOC₂H₅", SubstanceRole.PRODUCT, SubstancePhase.LIQUID, 88.11, 0.0, 0.0, 0.0, 1),
          ReactionSubstance("water", "Water", "H₂O", SubstanceRole.PRODUCT, SubstancePhase.LIQUID, 18.02, 0.0, 0.0, 0.0, 1)
        )
        ReactionPreset.NO2_DIMERIZATION -> listOf(
          ReactionSubstance("no2", "Nitrogen Dioxide", "NO₂", SubstanceRole.REACTANT, SubstancePhase.GAS, 46.01, 1.5, 1.5, 0.15, 2),
          ReactionSubstance("n2o4", "Dinitrogen Tetroxide", "N₂O₄", SubstanceRole.PRODUCT, SubstancePhase.GAS, 92.01, 0.0, 0.0, 0.0, 1)
        )
      }
    }
  }

  // Sync with simulation controller lifecycle
  LaunchedEffect(isSimulationRunning, simulationController) {
    if (simulationController != null) {
      if (isSimulationRunning) {
        simulationController.start(coroutineScope)
      } else {
        simulationController.pause()
      }
    }
  }

  // Notify listener and sync simulation controller of parameter changes
  LaunchedEffect(temperatureK, pressureAtm, catalystConcentrationM) {
    onParametersChanged?.invoke(temperatureK, pressureAtm, catalystConcentrationM)
    simulationController?.setTemperature(temperatureK.toDouble())
    simulationController?.setPressure(pressureAtm.toDouble())
  }

  // Kinetics & Thermodynamic Calculations
  val universalR = 8.314f // J / (mol * K)
  val baseEa = selectedPreset.baseEaKj
  val catalystReductionFactor = selectedCatalystType.efficiencyMultiplier * min(1.0f, catalystConcentrationM / 1.0f)
  val effectiveEaKj = max(10.0f, baseEa * (1.0f - catalystReductionFactor))

  // Arrhenius rate constant k = A * exp(-Ea / RT)
  val preExponentialA = 1.2e6f
  val arrheniusExponent = (-effectiveEaKj * 1000f) / (universalR * temperatureK)
  val rateConstantK = preExponentialA * exp(arrheniusExponent.toDouble()).toFloat()

  // Collision frequency scaling: Z ∝ P * sqrt(T)
  val baseZ = 1.0f * sqrt(298.15f)
  val collisionFrequencyMultiplier = (pressureAtm * sqrt(temperatureK)) / baseZ

  // Activation fraction: fraction of collisions with E >= Ea
  val activationFraction = exp(arrheniusExponent.toDouble()).toFloat()

  // Equilibrium Yield calculation based on Le Chatelier's Principle
  val equilibriumYieldPercent = calculateEquilibriumYield(
    preset = selectedPreset,
    tempK = temperatureK,
    pressureAtm = pressureAtm,
    catalystM = catalystConcentrationM
  )

  // Safety checks
  val isOverpressureWarning = pressureAtm >= 40.0f
  val isThermalHazard = temperatureK >= 720.0f
  val isCryogenic = temperatureK < 200.0f

  // Room Persistence and Dialog States
  val context = LocalContext.current
  val database = remember { AppDatabase.getDatabase(context) }
  val repository = remember {
    com.example.data.local.ExperimentRepository(
      database.experimentDao(),
      database.laboratoryStatusDao(),
      database.simulationNoteDao(),
      database.reactionLogDao()
    )
  }

  var showVolatileConfirmationDialog by remember { mutableStateOf(false) }
  var showReactionLogsDialog by remember { mutableStateOf(false) }

  fun executeAndLogReaction(confirmedVolatile: Boolean) {
    isSimulationRunning = true
    simulationController?.start(coroutineScope)
    val risk = evaluateReactionVolatility(temperatureK, pressureAtm, catalystConcentrationM, selectedPreset)
    coroutineScope.launch {
      val alerts = mutableListOf<String>()
      if (pressureAtm >= 40f) alerts.add("Vessel Overpressure (≥ 40 atm)")
      if (temperatureK >= 720f) alerts.add("Thermal Hazard (≥ 720 K)")
      if (catalystConcentrationM >= 0.75f && selectedPreset.isExothermic) alerts.add("Exothermic Catalyst Acceleration")
      val safetyAlertsStr = if (alerts.isEmpty()) null else alerts.joinToString("; ")

      val log = ReactionLog(
        reactionId = "simulation_${selectedPreset.name.lowercase(Locale.ROOT)}",
        reactionTitle = selectedPreset.displayName,
        balancedEquation = selectedPreset.equation,
        temperatureKelvin = temperatureK.toDouble(),
        pressureAtm = pressureAtm.toDouble(),
        catalystName = selectedCatalystType.displayName,
        catalystConcentrationMolar = catalystConcentrationM.toDouble(),
        volatilityRisk = risk.name,
        wasUserConfirmed = confirmedVolatile,
        finalConversionPercent = 100.0,
        peakRateConstantK = rateConstantK.toDouble(),
        equilibriumYieldPercent = equilibriumYieldPercent.toDouble(),
        phaseChangeEvents = null,
        safetyAlertsEncountered = safetyAlertsStr,
        timestamp = System.currentTimeMillis()
      )
      repository.logReaction(log)
    }
  }

  fun onInitiateReactionClicked() {
    if (isSimulationRunning) {
      isSimulationRunning = false
      simulationController?.pause()
    } else {
      if (isReactionConsideredVolatile(temperatureK, pressureAtm, catalystConcentrationM, selectedPreset)) {
        showVolatileConfirmationDialog = true
      } else {
        executeAndLogReaction(confirmedVolatile = false)
      }
    }
  }

  Column(
    modifier = modifier
      .fillMaxWidth()
      .testTag("chemistry_simulation_ui")
  ) {
    // -------------------------------------------------------------------------
    // 1. REACTION PRESET SELECTOR
    // -------------------------------------------------------------------------
    Card(
      colors = CardDefaults.cardColors(containerColor = Color.White),
      border = androidx.compose.foundation.BorderStroke(1.dp, BorderLight),
      shape = RoundedCornerShape(16.dp),
      modifier = Modifier
        .fillMaxWidth()
        .testTag("reaction_preset_selector")
    ) {
      Column(modifier = Modifier.padding(14.dp)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
              modifier = Modifier
                .size(32.dp)
                .background(Color(0xFFEFF6FF), CircleShape),
              contentAlignment = Alignment.Center
            ) {
              Icon(
                imageVector = Icons.Default.Science,
                contentDescription = null,
                tint = Navy900,
                modifier = Modifier.size(18.dp)
              )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Column {
              Text(
                text = "Reaction Target",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, color = Color(0xFF64748B))
              )
              Text(
                text = selectedPreset.displayName,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = Navy900)
              )
            }
          }

          // STP Reset Action
          OutlinedButton(
            onClick = {
              temperatureK = 273.15f
              pressureAtm = 1.0f
              catalystConcentrationM = 0.25f
            },
            shape = RoundedCornerShape(8.dp),
            modifier = Modifier.testTag("reset_stp_button")
          ) {
            Icon(imageVector = Icons.Default.Refresh, contentDescription = "Reset to STP", modifier = Modifier.size(14.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text("STP", fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
          }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Equation Banner
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFFF1F5F9), RoundedCornerShape(10.dp))
            .padding(horizontal = 12.dp, vertical = 8.dp)
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Text(
              text = selectedPreset.equation,
              style = MaterialTheme.typography.titleMedium.copy(
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                color = Navy900,
                fontSize = 14.sp
              )
            )
            Surface(
              color = if (selectedPreset.isExothermic) Color(0xFFFEF2F2) else Color(0xFFEFF6FF),
              shape = RoundedCornerShape(6.dp)
            ) {
              Text(
                text = "ΔH: ${selectedPreset.deltaH}",
                color = if (selectedPreset.isExothermic) Color(0xFFDC2626) else Color(0xFF2563EB),
                fontWeight = FontWeight.Bold,
                fontSize = 10.sp,
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
              )
            }
          }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Chips for quick reaction selection
        FlowRow(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(6.dp),
          verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
          ReactionPreset.values().forEach { preset ->
            val isSelected = preset == selectedPreset
            Box(
              modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .background(if (isSelected) Navy900 else Color(0xFFF8FAFC))
                .border(
                  width = 1.dp,
                  color = if (isSelected) Navy900 else Color(0xFFE2E8F0),
                  shape = RoundedCornerShape(8.dp)
                )
                .clickable {
                  selectedPreset = preset
                  when (preset) {
                    ReactionPreset.HABER_BOSCH -> simulationController?.loadHaberBoschPreset()
                    ReactionPreset.PEROXIDE_DECOMPOSITION -> simulationController?.loadPeroxideDecompositionPreset()
                    ReactionPreset.ESTERIFICATION -> simulationController?.loadEsterificationPreset()
                    ReactionPreset.NO2_DIMERIZATION -> simulationController?.loadNO2DimerizationPreset()
                  }
                }
                .padding(horizontal = 10.dp, vertical = 6.dp)
                .testTag("reaction_chip_${preset.name.lowercase(Locale.ROOT)}")
            ) {
              Text(
                text = preset.displayName,
                style = MaterialTheme.typography.labelSmall.copy(
                  fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                  color = if (isSelected) Color.White else Color(0xFF334155),
                  fontSize = 11.sp
                )
              )
            }
          }
        }
      }
    }

    Spacer(modifier = Modifier.height(14.dp))

    // -------------------------------------------------------------------------
    // 2. INTERACTIVE REACTION CHAMBER CANVAS VISUALIZER
    // -------------------------------------------------------------------------
    SimulatedReactionChamber(
      temperatureK = temperatureK,
      pressureAtm = pressureAtm,
      equilibriumYieldPercent = equilibriumYieldPercent,
      rateConstantK = rateConstantK,
      preset = selectedPreset,
      isRunning = isSimulationRunning,
      onToggleRunning = { isSimulationRunning = !isSimulationRunning }
    )

    Spacer(modifier = Modifier.height(14.dp))

    // -------------------------------------------------------------------------
    // 3. PARAMETER ADJUSTMENT SLIDERS (TEMPERATURE & PRESSURE)
    // -------------------------------------------------------------------------
    Card(
      colors = CardDefaults.cardColors(containerColor = Color.White),
      border = androidx.compose.foundation.BorderStroke(1.dp, BorderLight),
      shape = RoundedCornerShape(16.dp),
      modifier = Modifier.fillMaxWidth()
    ) {
      Column(modifier = Modifier.padding(16.dp)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Text(
            text = "REACTION PARAMETERS",
            style = MaterialTheme.typography.labelSmall.copy(
              fontWeight = FontWeight.Bold,
              color = Teal500,
              letterSpacing = 0.5.sp
            )
          )
          Text(
            text = "Real-time slider adjustments",
            style = MaterialTheme.typography.bodySmall.copy(color = Color(0xFF64748B), fontSize = 11.sp)
          )
        }

        Spacer(modifier = Modifier.height(14.dp))

        // ----------------- TEMPERATURE SLIDER -----------------
        val tempDisplayValue = if (isCelsiusUnit) temperatureK - 273.15f else temperatureK
        val tempUnitLabel = if (isCelsiusUnit) "°C" else "K"
        val tempColor = when {
          temperatureK < 273.15f -> Color(0xFF0284C7) // Ice blue
          temperatureK < 350.0f  -> Color(0xFF10B981) // Ambient green
          temperatureK < 550.0f  -> Color(0xFFF59E0B) // Amber
          else                   -> Color(0xFFDC2626) // Hot Crimson
        }

        Column(
          modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0xFFF8FAFC))
            .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(12.dp))
            .padding(12.dp)
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Box(
                modifier = Modifier
                  .size(28.dp)
                  .background(tempColor.copy(alpha = 0.15f), CircleShape),
                contentAlignment = Alignment.Center
              ) {
                Icon(
                  imageVector = Icons.Default.Thermostat,
                  contentDescription = "Temperature",
                  tint = tempColor,
                  modifier = Modifier.size(16.dp)
                )
              }
              Spacer(modifier = Modifier.width(8.dp))
              Column {
                Text(
                  text = "Temperature (T)",
                  style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, color = Navy900)
                )
                Text(
                  text = when {
                    temperatureK < 273.15f -> "Cryogenic / Sub-Zero"
                    temperatureK < 320.0f  -> "Room Ambient (STP ≈ 273 K)"
                    temperatureK < 550.0f  -> "Moderate Thermal Activation"
                    else                   -> "High Thermal Energy (E ≥ Ea)"
                  },
                  style = MaterialTheme.typography.bodySmall.copy(color = Color(0xFF64748B), fontSize = 10.sp)
                )
              }
            }

            // Value badge + Unit switcher
            Row(verticalAlignment = Alignment.CenterVertically) {
              Surface(
                color = tempColor.copy(alpha = 0.12f),
                shape = RoundedCornerShape(8.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, tempColor.copy(alpha = 0.3f))
              ) {
                Text(
                  text = String.format(Locale.US, "%.1f %s", tempDisplayValue, tempUnitLabel),
                  style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = tempColor,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 14.sp
                  ),
                  modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
              }

              Spacer(modifier = Modifier.width(6.dp))

              // Unit toggle button
              Box(
                modifier = Modifier
                  .clip(RoundedCornerShape(6.dp))
                  .background(Color(0xFFE2E8F0))
                  .clickable { isCelsiusUnit = !isCelsiusUnit }
                .padding(horizontal = 8.dp, vertical = 6.dp)
                .testTag("temp_unit_toggle")
              ) {
                Text(
                  text = if (isCelsiusUnit) "⇄ K" else "⇄ °C",
                  fontSize = 10.sp,
                  fontWeight = FontWeight.Bold,
                  color = Navy900
                )
              }
            }
          }

          Spacer(modifier = Modifier.height(8.dp))

          // Real-time Temperature Slider
          Slider(
            value = temperatureK,
            onValueChange = { temperatureK = it },
            valueRange = 150.0f..800.0f,
            colors = SliderDefaults.colors(
              thumbColor = tempColor,
              activeTrackColor = tempColor,
              inactiveTrackColor = Color(0xFFCBD5E1)
            ),
            modifier = Modifier
              .fillMaxWidth()
              .testTag("temp_slider")
          )

          // Stepper chips
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
          ) {
            Text("150 K (-123°C)", fontSize = 10.sp, color = Color(0xFF64748B))

            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
              QuickAdjustmentChip("-10K") { temperatureK = max(150.0f, temperatureK - 10f) }
              QuickAdjustmentChip("-1K")  { temperatureK = max(150.0f, temperatureK - 1f) }
              QuickAdjustmentChip("+1K")  { temperatureK = min(800.0f, temperatureK + 1f) }
              QuickAdjustmentChip("+10K") { temperatureK = min(800.0f, temperatureK + 10f) }
            }

            Text("800 K (527°C)", fontSize = 10.sp, color = Color(0xFF64748B))
          }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // ----------------- PRESSURE SLIDER -----------------
        val pressureColor = when {
          pressureAtm < 1.0f  -> Color(0xFF6366F1) // Indigo partial vacuum
          pressureAtm <= 15.0f -> Color(0xFF0D9488) // Teal normal/moderate
          pressureAtm <= 35.0f -> Color(0xFFD97706) // Amber elevated
          else                 -> Color(0xFFE11D48) // Red hyperbaric
        }

        Column(
          modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0xFFF8FAFC))
            .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(12.dp))
            .padding(12.dp)
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Box(
                modifier = Modifier
                  .size(28.dp)
                  .background(pressureColor.copy(alpha = 0.15f), CircleShape),
                contentAlignment = Alignment.Center
              ) {
                Icon(
                  imageVector = Icons.Default.Compress,
                  contentDescription = "Pressure",
                  tint = pressureColor,
                  modifier = Modifier.size(16.dp)
                )
              }
              Spacer(modifier = Modifier.width(8.dp))
              Column {
                Text(
                  text = "Pressure (P)",
                  style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, color = Navy900)
                )
                Text(
                  text = when {
                    pressureAtm < 1.0f  -> "Partial Vacuum (< 1 atm)"
                    pressureAtm <= 5.0f -> "Atmospheric / Ambient Chamber"
                    pressureAtm <= 25.0f -> "Pressurized Autoclave"
                    else                 -> "Hyperbaric Industrial High-P"
                  },
                  style = MaterialTheme.typography.bodySmall.copy(color = Color(0xFF64748B), fontSize = 10.sp)
                )
              }
            }

            // Dual value badge: atm & kPa
            Surface(
              color = pressureColor.copy(alpha = 0.12f),
              shape = RoundedCornerShape(8.dp),
              border = androidx.compose.foundation.BorderStroke(1.dp, pressureColor.copy(alpha = 0.3f))
            ) {
              Column(
                horizontalAlignment = Alignment.End,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
              ) {
                Text(
                  text = String.format(Locale.US, "%.2f atm", pressureAtm),
                  style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = pressureColor,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 13.sp
                  )
                )
                Text(
                  text = String.format(Locale.US, "%.0f kPa", pressureAtm * 101.325f),
                  style = MaterialTheme.typography.bodySmall.copy(
                    color = pressureColor.copy(alpha = 0.8f),
                    fontFamily = FontFamily.Monospace,
                    fontSize = 9.5.sp
                  )
                )
              }
            }
          }

          Spacer(modifier = Modifier.height(8.dp))

          // Real-time Pressure Slider
          Slider(
            value = pressureAtm,
            onValueChange = { pressureAtm = it },
            valueRange = 0.1f..50.0f,
            colors = SliderDefaults.colors(
              thumbColor = pressureColor,
              activeTrackColor = pressureColor,
              inactiveTrackColor = Color(0xFFCBD5E1)
            ),
            modifier = Modifier
              .fillMaxWidth()
              .testTag("pressure_slider")
          )

          // Stepper chips
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
          ) {
            Text("0.1 atm", fontSize = 10.sp, color = Color(0xFF64748B))

            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
              QuickAdjustmentChip("-1.0") { pressureAtm = max(0.1f, pressureAtm - 1.0f) }
              QuickAdjustmentChip("-0.1") { pressureAtm = max(0.1f, pressureAtm - 0.1f) }
              QuickAdjustmentChip("+0.1") { pressureAtm = min(50.0f, pressureAtm + 0.1f) }
              QuickAdjustmentChip("+1.0") { pressureAtm = min(50.0f, pressureAtm + 1.0f) }
            }

            Text("50.0 atm", fontSize = 10.sp, color = Color(0xFF64748B))
          }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // ----------------- CATALYST CONCENTRATION SLIDER -----------------
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0xFFF8FAFC))
            .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(12.dp))
            .padding(12.dp)
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Box(
                modifier = Modifier
                  .size(28.dp)
                  .background(Color(0xFFEDE9FE), CircleShape),
                contentAlignment = Alignment.Center
              ) {
                Icon(
                  imageVector = Icons.Default.Bolt,
                  contentDescription = "Catalyst",
                  tint = Color(0xFF7C3AED),
                  modifier = Modifier.size(16.dp)
                )
              }
              Spacer(modifier = Modifier.width(8.dp))
              Column {
                Text(
                  text = "Catalyst Concentration",
                  style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, color = Navy900)
                )
                Text(
                  text = "${selectedCatalystType.displayName} (Ea: ${String.format(Locale.US, "%.1f", effectiveEaKj)} kJ)",
                  style = MaterialTheme.typography.bodySmall.copy(color = Color(0xFF64748B), fontSize = 10.sp)
                )
              }
            }

            Surface(
              color = Color(0xFFEDE9FE),
              shape = RoundedCornerShape(8.dp)
            ) {
              Text(
                text = String.format(Locale.US, "%.2f M", catalystConcentrationM),
                style = MaterialTheme.typography.titleMedium.copy(
                  fontWeight = FontWeight.Bold,
                  color = Color(0xFF7C3AED),
                  fontFamily = FontFamily.Monospace,
                  fontSize = 13.sp
                ),
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
              )
            }
          }

          Spacer(modifier = Modifier.height(8.dp))

          Slider(
            value = catalystConcentrationM,
            onValueChange = { catalystConcentrationM = it },
            valueRange = 0.0f..2.0f,
            colors = SliderDefaults.colors(
              thumbColor = Color(0xFF7C3AED),
              activeTrackColor = Color(0xFF7C3AED),
              inactiveTrackColor = Color(0xFFCBD5E1)
            ),
            modifier = Modifier
              .fillMaxWidth()
              .testTag("catalyst_slider")
          )

          // Catalyst selection chips
          FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
          ) {
            CatalystType.values().forEach { cat ->
              val isSelected = cat == selectedCatalystType
              Box(
                modifier = Modifier
                  .clip(RoundedCornerShape(6.dp))
                  .background(if (isSelected) Color(0xFF7C3AED) else Color(0xFFE2E8F0))
                  .clickable { selectedCatalystType = cat }
                  .padding(horizontal = 8.dp, vertical = 4.dp)
              ) {
                Text(
                  text = cat.displayName,
                  fontSize = 10.sp,
                  fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                  color = if (isSelected) Color.White else Navy900
                )
              }
            }
          }
        }
      }
    }

    Spacer(modifier = Modifier.height(14.dp))

    // -------------------------------------------------------------------------
    // 4. LIVE CHEMICAL REACTION TELEMETRY CARD
    // -------------------------------------------------------------------------
    Card(
      colors = CardDefaults.cardColors(containerColor = Color.White),
      border = androidx.compose.foundation.BorderStroke(1.dp, BorderLight),
      shape = RoundedCornerShape(16.dp),
      modifier = Modifier
        .fillMaxWidth()
        .testTag("reaction_telemetry_card")
    ) {
      Column(modifier = Modifier.padding(16.dp)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
              imageVector = Icons.Default.Speed,
              contentDescription = null,
              tint = Teal500,
              modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = "LIVE REACTION KINETICS & THERMODYNAMICS",
              style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.Bold,
                color = Teal500,
                letterSpacing = 0.5.sp
              )
            )
          }

          Text(
            text = "k = A·e^(-Ea/RT)",
            style = MaterialTheme.typography.bodySmall.copy(
              fontFamily = FontFamily.Monospace,
              color = Color(0xFF64748B),
              fontSize = 11.sp
            )
          )
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Grid of 4 Real-time Telemetry Metrics
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          // Arrhenius Rate Constant k
          TelemetryMetricBox(
            title = "Rate Const (k)",
            value = formatRateConstant(rateConstantK),
            unit = "s⁻¹",
            subtitle = "Arrhenius Velocity",
            accentColor = Color(0xFF2563EB),
            modifier = Modifier.weight(1f)
          )

          // Equilibrium Yield %
          TelemetryMetricBox(
            title = "Equilibrium Yield",
            value = String.format(Locale.US, "%.1f%%", equilibriumYieldPercent),
            unit = "yield",
            subtitle = "Le Chatelier Shift",
            accentColor = if (equilibriumYieldPercent > 70f) Color(0xFF16A34A) else Color(0xFFEA580C),
            modifier = Modifier.weight(1f)
          )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          // Collision Frequency factor Z
          TelemetryMetricBox(
            title = "Collision Freq (Z)",
            value = String.format(Locale.US, "%.1f×", collisionFrequencyMultiplier),
            unit = "vs STP",
            subtitle = "Z ∝ P·√T",
            accentColor = Color(0xFF7C3AED),
            modifier = Modifier.weight(1f)
          )

          // Effective Ea
          TelemetryMetricBox(
            title = "Effective Ea",
            value = String.format(Locale.US, "%.1f", effectiveEaKj),
            unit = "kJ/mol",
            subtitle = "-${String.format(Locale.US, "%.0f", catalystReductionFactor * 100f)}% by Catalyst",
            accentColor = Color(0xFF0D9488),
            modifier = Modifier.weight(1f)
          )
        }
      }
    }

    // Safety Alert Banner if thresholds exceeded
    AnimatedVisibility(visible = isOverpressureWarning || isThermalHazard || isCryogenic) {
      Column {
        Spacer(modifier = Modifier.height(12.dp))
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(if (isOverpressureWarning || isThermalHazard) Color(0xFFFEF2F2) else Color(0xFFF0F9FF))
            .border(
              width = 1.dp,
              color = if (isOverpressureWarning || isThermalHazard) Color(0xFFFCA5A5) else Color(0xFFBAE6FD),
              shape = RoundedCornerShape(12.dp)
            )
            .padding(12.dp)
        ) {
          Row(verticalAlignment = Alignment.Top) {
            Icon(
              imageVector = if (isOverpressureWarning || isThermalHazard) Icons.Default.Warning else Icons.Default.Thermostat,
              contentDescription = "Hazard Warning",
              tint = if (isOverpressureWarning || isThermalHazard) Color(0xFFDC2626) else Color(0xFF0284C7),
              modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Column {
              Text(
                text = when {
                  isOverpressureWarning && isThermalHazard -> "CRITICAL SAFETY: Overpressure & Thermal Runaway Hazard"
                  isOverpressureWarning                   -> "HIGH PRESSURE HAZARD: Chamber Pressure ≥ 40 atm"
                  isThermalHazard                         -> "THERMAL HAZARD: Furnace Temperature ≥ 720 K"
                  else                                    -> "CRYOGENIC NOTICE: Sub-200 K Phase Condensation"
                },
                style = MaterialTheme.typography.titleSmall.copy(
                  fontWeight = FontWeight.Bold,
                  color = if (isOverpressureWarning || isThermalHazard) Color(0xFF991B1B) else Color(0xFF075985),
                  fontSize = 12.sp
                )
              )
              Text(
                text = when {
                  isOverpressureWarning -> "Exceeds safe glass/autoclave tensile limit. Pressure relief valve active. Consider reducing pressure slider below 35 atm."
                  isThermalHazard       -> "Exothermic reaction runaway risk. High thermal velocity may cause reactant decomposition."
                  else                  -> "Gas molecular velocity severely retarded; collision frequency insufficient for barrier crossing."
                },
                style = MaterialTheme.typography.bodySmall.copy(
                  color = if (isOverpressureWarning || isThermalHazard) Color(0xFFB91C1C) else Color(0xFF0369A1),
                  fontSize = 11.sp
                )
              )
            }
          }
        }
      }
    }

    Spacer(modifier = Modifier.height(14.dp))

    // -------------------------------------------------------------------------
    // 4.5. REACTION KINETICS ENGINE: MOLAR RATIOS & PHASE CHANGES
    // -------------------------------------------------------------------------
    KineticsMolarPhaseVisualizer(
      substances = currentSubstances,
      temperatureKelvin = temperatureK.toDouble(),
      pressureAtm = pressureAtm.toDouble(),
      molarRatioAnalysis = controllerState?.molarRatioAnalysis,
      phaseEvents = controllerState?.phaseChangeHistory ?: emptyList()
    )

    Spacer(modifier = Modifier.height(14.dp))

    // -------------------------------------------------------------------------
    // 5. NOTEBOOK LOGGING & LAB ACTIONS
    // -------------------------------------------------------------------------
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
      // Initiate / Halt Reaction Button
      Button(
        onClick = { onInitiateReactionClicked() },
        colors = ButtonDefaults.buttonColors(
          containerColor = if (isSimulationRunning) Color(0xFFDC2626) else Navy900
        ),
        shape = RoundedCornerShape(10.dp),
        modifier = Modifier
          .weight(1.3f)
          .testTag("initiate_reaction_button")
      ) {
        Icon(
          imageVector = if (isSimulationRunning) Icons.Default.Pause else Icons.Default.PlayArrow,
          contentDescription = null,
          tint = if (isSimulationRunning) Color.White else Teal500,
          modifier = Modifier.size(16.dp)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
          text = if (isSimulationRunning) "Halt Run" else "Initiate Reaction",
          fontSize = 11.5.sp,
          fontWeight = FontWeight.Bold,
          color = Color.White
        )
      }

      // Reaction Logs Button
      OutlinedButton(
        onClick = { showReactionLogsDialog = true },
        shape = RoundedCornerShape(10.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, BorderLight),
        modifier = Modifier
          .weight(0.9f)
          .testTag("view_reaction_logs_button")
      ) {
        Icon(imageVector = Icons.Default.History, contentDescription = "Reaction Logs", tint = Navy900, modifier = Modifier.size(16.dp))
        Spacer(modifier = Modifier.width(4.dp))
        Text("Logs", fontSize = 11.5.sp, color = Navy900, fontWeight = FontWeight.SemiBold)
      }

      // Observations Notebook Button
      Button(
        onClick = {
          if (onOpenNotebook != null) {
            onOpenNotebook.invoke()
          } else {
            showNotebookDialog = true
          }
        },
        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0F766E)),
        shape = RoundedCornerShape(10.dp),
        modifier = Modifier
          .weight(1.1f)
          .testTag("log_observation_note_button")
      ) {
        Icon(imageVector = Icons.Default.EditNote, contentDescription = null, modifier = Modifier.size(16.dp))
        Spacer(modifier = Modifier.width(4.dp))
        Text("Notebook", fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
      }

      // Pause / Resume Toggle
      OutlinedButton(
        onClick = {
          isSimulationRunning = !isSimulationRunning
        },
        shape = RoundedCornerShape(10.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, BorderLight),
        modifier = Modifier.testTag("toggle_simulation_pause_button")
      ) {
        Icon(
          imageVector = if (isSimulationRunning) Icons.Default.Pause else Icons.Default.PlayArrow,
          contentDescription = null,
          modifier = Modifier.size(16.dp)
        )
      }
    }
  }

  // Volatile Chemical Reaction Safety Confirmation Dialog
  if (showVolatileConfirmationDialog) {
    val currentRisk = evaluateReactionVolatility(temperatureK, pressureAtm, catalystConcentrationM, selectedPreset)
    VolatileReactionConfirmationDialog(
      reactionTitle = selectedPreset.displayName,
      balancedEquation = selectedPreset.equation,
      deltaH = selectedPreset.deltaH,
      temperatureKelvin = temperatureK,
      pressureAtm = pressureAtm,
      catalystName = selectedCatalystType.displayName,
      catalystConcentrationM = catalystConcentrationM,
      volatilityRisk = currentRisk,
      onConfirm = {
        showVolatileConfirmationDialog = false
        executeAndLogReaction(confirmedVolatile = true)
      },
      onDismiss = { showVolatileConfirmationDialog = false }
    )
  }

  // Chemical Reaction Execution Logs History Dialog
  if (showReactionLogsDialog) {
    ReactionLogsDialog(
      reactionIdFilter = "simulation_${selectedPreset.name.lowercase(Locale.ROOT)}",
      onDismiss = { showReactionLogsDialog = false }
    )
  }

  // Simulation Note dialog integration
  if (showNotebookDialog) {
    SimulationNotesDialog(
      experimentId = "simulation_${selectedPreset.name.lowercase(Locale.ROOT)}",
      simulationTitle = "${selectedPreset.displayName} Simulation",
      departmentId = "chemistry",
      currentTemperatureDisplay = String.format(Locale.US, "%.1f K", temperatureK),
      currentPressureDisplay = String.format(Locale.US, "%.2f atm", pressureAtm),
      currentCatalystDisplay = String.format(Locale.US, "%.2f M %s", catalystConcentrationM, selectedCatalystType.displayName),
      onDismiss = { showNotebookDialog = false }
    )
  }
}

/**
 * Animated real-time simulation chamber canvas.
 * Directly links slider variables to visual representation:
 * - Piston position compresses proportionally with pressure (Boyle's law)
 * - Chamber thermal glow / coils scale with temperature
 * - Particle speeds scale with sqrt(T)
 * - Gas color shifts dynamically (especially visible for NO2 <-> N2O4)
 */
@Composable
private fun SimulatedReactionChamber(
  temperatureK: Float,
  pressureAtm: Float,
  equilibriumYieldPercent: Float,
  rateConstantK: Float,
  preset: ReactionPreset,
  isRunning: Boolean,
  onToggleRunning: () -> Unit
) {
  val infiniteTransition = rememberInfiniteTransition(label = "reaction_particles")
  val animationTick by infiniteTransition.animateFloat(
    initialValue = 0f,
    targetValue = 1f,
    animationSpec = infiniteRepeatable(
      animation = tween(durationMillis = 2000, easing = LinearEasing),
      repeatMode = RepeatMode.Restart
    ),
    label = "tick"
  )

  Card(
    colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A)), // Deep space slate
    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF1E293B)),
    shape = RoundedCornerShape(16.dp),
    modifier = Modifier
      .fillMaxWidth()
      .testTag("simulated_reaction_chamber")
  ) {
    Column(modifier = Modifier.padding(14.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Box(
            modifier = Modifier
              .size(8.dp)
              .background(if (isRunning) Color(0xFF10B981) else Color(0xFFF59E0B), CircleShape)
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            text = "REACTION CHAMBER · BOYLE & MAXWELL-BOLTZMANN",
            style = MaterialTheme.typography.labelSmall.copy(
              fontWeight = FontWeight.Bold,
              color = Color(0xFF94A3B8),
              fontSize = 10.sp
            )
          )
        }

        Text(
          text = if (isRunning) "ACTIVE SIMULATION" else "PAUSED",
          style = MaterialTheme.typography.labelSmall.copy(
            fontWeight = FontWeight.Bold,
            color = if (isRunning) Color(0xFF34D399) else Color(0xFFFBBF24),
            fontSize = 9.5.sp
          )
        )
      }

      Spacer(modifier = Modifier.height(10.dp))

      // Compose Canvas for live chamber rendering
      Canvas(
        modifier = Modifier
          .fillMaxWidth()
          .height(180.dp)
          .clip(RoundedCornerShape(12.dp))
          .background(Color(0xFF090D16))
      ) {
        val chamberPadding = 18.dp.toPx()
        val chamberLeft = chamberPadding + 40.dp.toPx()
        val chamberRight = size.width - chamberPadding - 40.dp.toPx()
        val chamberTop = chamberPadding
        val chamberBottom = size.height - chamberPadding
        val totalChamberHeight = chamberBottom - chamberTop

        // Piston compression calculation:
        // Pressure ranges from 0.1 to 50 atm. Piston compresses down with log/linear curve
        val compressionFraction = min(0.65f, max(0.08f, (pressureAtm / 50.0f) * 0.65f))
        val pistonY = chamberTop + (totalChamberHeight * compressionFraction)

        // Thermal glow intensity
        val thermalIntensity = min(1.0f, max(0.0f, (temperatureK - 250f) / 550f))
        val thermalGlowColor = when {
          temperatureK < 273.15f -> Color(0xFF38BDF8).copy(alpha = 0.25f)
          temperatureK < 450f    -> Color(0xFFF59E0B).copy(alpha = 0.15f + thermalIntensity * 0.2f)
          else                   -> Color(0xFFEF4444).copy(alpha = 0.25f + thermalIntensity * 0.35f)
        }

        // Reaction color calculation:
        // For NO2 <-> N2O4: NO2 is brown, N2O4 is clear/pale yellow
        val gasColor = if (preset == ReactionPreset.NO2_DIMERIZATION) {
          // Equilibrium yield of N2O4 increases at low T and high P
          val brownRatio = 1.0f - (equilibriumYieldPercent / 100f)
          Color(
            red = 0.70f * brownRatio + 0.95f * (1f - brownRatio),
            green = 0.25f * brownRatio + 0.95f * (1f - brownRatio),
            blue = 0.10f * brownRatio + 0.85f * (1f - brownRatio),
            alpha = 0.35f + brownRatio * 0.40f
          )
        } else if (preset == ReactionPreset.HABER_BOSCH) {
          // Ammonia synthesis: pale teal/cyan glow
          val ammoniaRatio = equilibriumYieldPercent / 100f
          Color(0xFF06B6D4).copy(alpha = 0.15f + ammoniaRatio * 0.35f)
        } else {
          // General reaction glow
          Color(0xFF8B5CF6).copy(alpha = 0.20f)
        }

        // 1. Draw Thermal Jacket Glow behind chamber
        drawRoundRect(
          color = thermalGlowColor,
          topLeft = Offset(chamberLeft - 6.dp.toPx(), pistonY - 4.dp.toPx()),
          size = Size(chamberRight - chamberLeft + 12.dp.toPx(), chamberBottom - pistonY + 10.dp.toPx()),
          cornerRadius = CornerRadius(8.dp.toPx(), 8.dp.toPx())
        )

        // 2. Draw Gas Volume inside active chamber
        drawRect(
          brush = Brush.verticalGradient(
            colors = listOf(gasColor.copy(alpha = gasColor.alpha * 0.6f), gasColor),
            startY = pistonY,
            endY = chamberBottom
          ),
          topLeft = Offset(chamberLeft, pistonY),
          size = Size(chamberRight - chamberLeft, chamberBottom - pistonY)
        )

        // 3. Draw Chamber Glass Walls (Double line for scientific glassware)
        val glassColor = Color(0xFF475569)
        val glassHighlight = Color(0xFF94A3B8)
        // Left wall
        drawLine(
          color = glassHighlight,
          start = Offset(chamberLeft, chamberTop),
          end = Offset(chamberLeft, chamberBottom),
          strokeWidth = 3.dp.toPx(),
          cap = StrokeCap.Round
        )
        // Right wall
        drawLine(
          color = glassHighlight,
          start = Offset(chamberRight, chamberTop),
          end = Offset(chamberRight, chamberBottom),
          strokeWidth = 3.dp.toPx(),
          cap = StrokeCap.Round
        )
        // Base plate
        drawLine(
          color = Color(0xFF334155),
          start = Offset(chamberLeft - 10.dp.toPx(), chamberBottom),
          end = Offset(chamberRight + 10.dp.toPx(), chamberBottom),
          strokeWidth = 6.dp.toPx(),
          cap = StrokeCap.Round
        )

        // 4. Draw Moving Piston Head & Rod
        val pistonHeight = 12.dp.toPx()
        // Piston Rod
        drawLine(
          color = Color(0xFF94A3B8),
          start = Offset(size.width / 2f, 0f),
          end = Offset(size.width / 2f, pistonY),
          strokeWidth = 8.dp.toPx(),
          cap = StrokeCap.Square
        )
        // Piston Head
        drawRoundRect(
          color = Color(0xFFE2E8F0),
          topLeft = Offset(chamberLeft - 2.dp.toPx(), pistonY - pistonHeight),
          size = Size(chamberRight - chamberLeft + 4.dp.toPx(), pistonHeight),
          cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx())
        )
        // O-Ring Sealing band
        drawRect(
          color = Color(0xFFDC2626),
          topLeft = Offset(chamberLeft - 2.dp.toPx(), pistonY - (pistonHeight / 2f) - 1.dp.toPx()),
          size = Size(chamberRight - chamberLeft + 4.dp.toPx(), 2.dp.toPx())
        )

        // 5. Draw Gas Molecule Particles (Speeds proportional to sqrt(T), Density proportional to P)
        val particleCount = min(40, max(12, (pressureAtm * 1.5f).toInt() + 10))
        val speedFactor = sqrt(temperatureK / 298.15f) * (if (isRunning) 1.0f else 0.0f)

        for (i in 0 until particleCount) {
          val seedX = ((i * 37) % 100) / 100f
          val seedY = ((i * 53) % 100) / 100f
          val phase = ((i * 17) % 360).toFloat()

          val gasHeight = chamberBottom - pistonY
          val particleX = chamberLeft + 8.dp.toPx() + (chamberRight - chamberLeft - 16.dp.toPx()) *
            ((seedX + sin((animationTick * 360f + phase) * Math.PI.toFloat() / 180f) * 0.15f * speedFactor + 1f) % 1f)
          val particleY = pistonY + 6.dp.toPx() + (gasHeight - 12.dp.toPx()) *
            ((seedY + cos((animationTick * 360f + phase) * Math.PI.toFloat() / 180f) * 0.20f * speedFactor + 1f) % 1f)

          val particleColor = if (i % 3 == 0) Color(0xFF38BDF8) else if (i % 3 == 1) Color(0xFFF43F5E) else Color(0xFFFBBF24)
          val particleRadius = if (pressureAtm > 25f) 2.5.dp.toPx() else 3.2.dp.toPx()

          drawCircle(
            color = particleColor,
            radius = particleRadius,
            center = Offset(particleX, particleY)
          )
        }

        // 6. Draw External Thermal Coils on base
        if (temperatureK > 400f) {
          val coilColor = Color(0xFFEF4444).copy(alpha = thermalIntensity)
          val coilY = chamberBottom + 6.dp.toPx()
          val path = Path().apply {
            moveTo(chamberLeft, coilY)
            var currentX = chamberLeft
            val step = 14.dp.toPx()
            while (currentX < chamberRight) {
              relativeQuadraticTo(step / 4f, -6.dp.toPx(), step / 2f, 0f)
              relativeQuadraticTo(step / 4f, 6.dp.toPx(), step / 2f, 0f)
              currentX += step
            }
          }
          drawPath(
            path = path,
            color = coilColor,
            style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round)
          )
        }

        // 7. Pressure Gauge on the Left
        val gaugeCenterX = chamberLeft / 2f
        val gaugeCenterY = chamberTop + 40.dp.toPx()
        val gaugeRadius = 18.dp.toPx()

        drawCircle(color = Color(0xFF1E293B), radius = gaugeRadius, center = Offset(gaugeCenterX, gaugeCenterY))
        drawCircle(color = Color(0xFF94A3B8), radius = gaugeRadius, center = Offset(gaugeCenterX, gaugeCenterY), style = Stroke(width = 2.dp.toPx()))
        // Needle angle
        val needleFraction = min(1.0f, pressureAtm / 50.0f)
        val needleAngleRad = (Math.PI * 0.75 + needleFraction * Math.PI * 1.5).toFloat()
        val needleEndX = gaugeCenterX + cos(needleAngleRad) * (gaugeRadius - 4.dp.toPx())
        val needleEndY = gaugeCenterY + sin(needleAngleRad) * (gaugeRadius - 4.dp.toPx())
        drawLine(
          color = Color(0xFFEF4444),
          start = Offset(gaugeCenterX, gaugeCenterY),
          end = Offset(needleEndX, needleEndY),
          strokeWidth = 2.dp.toPx(),
          cap = StrokeCap.Round
        )
      }

      Spacer(modifier = Modifier.height(6.dp))

      // Visual Legend & Explanation
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Text(
          text = "Piston compresses volume (V ∝ 1/P)",
          style = MaterialTheme.typography.bodySmall.copy(color = Color(0xFF64748B), fontSize = 10.sp)
        )
        Text(
          text = "Molecular Velocity v ∝ √T",
          style = MaterialTheme.typography.bodySmall.copy(color = Color(0xFF64748B), fontSize = 10.sp)
        )
      }
    }
  }
}

/**
 * Metric box displaying live kinetic or thermodynamic values.
 */
@Composable
private fun TelemetryMetricBox(
  title: String,
  value: String,
  unit: String,
  subtitle: String,
  accentColor: Color,
  modifier: Modifier = Modifier
) {
  Box(
    modifier = modifier
      .clip(RoundedCornerShape(10.dp))
      .background(Color(0xFFF8FAFC))
      .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(10.dp))
      .padding(10.dp)
  ) {
    Column {
      Text(
        text = title,
        style = MaterialTheme.typography.labelSmall.copy(
          fontWeight = FontWeight.SemiBold,
          color = Color(0xFF64748B),
          fontSize = 10.sp
        )
      )
      Spacer(modifier = Modifier.height(4.dp))
      Row(verticalAlignment = Alignment.Bottom) {
        Text(
          text = value,
          style = MaterialTheme.typography.titleMedium.copy(
            fontWeight = FontWeight.Bold,
            color = accentColor,
            fontFamily = FontFamily.Monospace,
            fontSize = 15.sp
          )
        )
        Spacer(modifier = Modifier.width(3.dp))
        Text(
          text = unit,
          style = MaterialTheme.typography.bodySmall.copy(
            color = Color(0xFF94A3B8),
            fontSize = 9.sp
          )
        )
      }
      Spacer(modifier = Modifier.height(2.dp))
      Text(
        text = subtitle,
        style = MaterialTheme.typography.bodySmall.copy(
          color = Color(0xFF475569),
          fontSize = 9.5.sp
        )
      )
    }
  }
}

/**
 * Quick stepper button chip.
 */
@Composable
private fun QuickAdjustmentChip(
  label: String,
  onClick: () -> Unit
) {
  Box(
    modifier = Modifier
      .clip(RoundedCornerShape(4.dp))
      .background(Color(0xFFE2E8F0))
      .clickable(onClick = onClick)
      .padding(horizontal = 6.dp, vertical = 2.dp)
  ) {
    Text(
      text = label,
      fontSize = 9.5.sp,
      fontWeight = FontWeight.Bold,
      color = Navy900
    )
  }
}

/**
 * Helper to compute Le Chatelier equilibrium yields under current T and P.
 */
fun calculateEquilibriumYield(
  preset: ReactionPreset,
  tempK: Float,
  pressureAtm: Float,
  catalystM: Float
): Float {
  return when (preset) {
    ReactionPreset.HABER_BOSCH -> {
      // Exothermic (deltaH < 0), delta n_gas = 2 - 4 = -2 < 0
      // Yield increases with Pressure (favors side with fewer gas moles)
      // Yield decreases with Temperature (favors endothermic reverse direction)
      val tempEffect = max(0.15f, 1.0f - ((tempK - 300f) / 600f) * 0.70f)
      val pressureEffect = min(1.0f, (pressureAtm / 40.0f).toDouble().pow(0.35).toFloat())
      val rawYield = (tempEffect * 0.55f + pressureEffect * 0.45f) * 100f
      rawYield.coerceIn(5.0f, 98.0f)
    }
    ReactionPreset.PEROXIDE_DECOMPOSITION -> {
      // Irreversible decomposition: yield depends on kinetics & catalyst
      val tempFactor = min(1.0f, (tempK / 500f))
      val catFactor = min(1.0f, catalystM / 1.0f)
      val rawYield = (40f + tempFactor * 35f + catFactor * 25f)
      rawYield.coerceIn(10.0f, 99.5f)
    }
    ReactionPreset.ESTERIFICATION -> {
      // Near thermoneutral / slightly endothermic (delta n_gas = 0 liquid phase)
      // Pressure has very minimal effect; temperature and catalyst accelerate to equilibrium ~67%
      val baseEquilibrium = 66.7f
      val tempShift = ((tempK - 298.15f) / 400f) * 8.0f
      (baseEquilibrium + tempShift).coerceIn(45.0f, 85.0f)
    }
    ReactionPreset.NO2_DIMERIZATION -> {
      // 2 NO2 (Brown) <=> N2O4 (Colorless)
      // delta n = -1 (fewer moles on N2O4 side)
      // Exothermic (deltaH = -57.2 kJ/mol)
      // Lower T shifts to N2O4 (colorless); Higher P shifts to N2O4
      val tempEffect = max(0.05f, 1.0f - ((tempK - 250f) / 450f) * 0.90f)
      val pressureEffect = min(1.0f, (pressureAtm / 25.0f).toDouble().pow(0.40).toFloat())
      val yieldN2O4 = (tempEffect * 0.60f + pressureEffect * 0.40f) * 100f
      yieldN2O4.coerceIn(2.0f, 99.0f)
    }
  }
}

/**
 * Format rate constant in readable scientific notation.
 */
private fun formatRateConstant(k: Float): String {
  return if (k <= 0f) {
    "0.0"
  } else if (k < 0.001f || k > 9999f) {
    String.format(Locale.US, "%.2e", k)
  } else {
    String.format(Locale.US, "%.3f", k)
  }
}
