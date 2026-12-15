package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Compress
import androidx.compose.material.icons.filled.Dangerous
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.FiberManualRecord
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Thermostat
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.AppDatabase
import com.example.data.local.entity.ReactionLog
import com.example.engine.SafetySeverity
import com.example.ui.theme.BorderLight
import com.example.ui.theme.Navy800
import com.example.ui.theme.Navy900
import com.example.ui.theme.Teal500
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.Locale
import kotlin.math.exp
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.sqrt

// Preset reaction models for the LaboratoryBoard
enum class ReactionPreset(
  val displayName: String,
  val equation: String,
  val baseEaKj: Float,
  val isExothermic: Boolean,
  val deltaH: String,
  val optimalCatalyst: String
) {
  HABER_BOSCH(
    displayName = "Haber-Bosch Synthesis",
    equation = "N₂ + 3H₂ ⇌ 2NH₃",
    baseEaKj = 160f,
    isExothermic = true,
    deltaH = "-92.4 kJ/mol",
    optimalCatalyst = "Fe (Iron) + K₂O"
  ),
  PEROXIDE_DECOMPOSITION(
    displayName = "Peroxide Decomposition",
    equation = "2H₂O₂ → 2H₂O + O₂",
    baseEaKj = 75f,
    isExothermic = true,
    deltaH = "-196 kJ/mol",
    optimalCatalyst = "MnO₂ (Manganese Dioxide)"
  ),
  ESTERIFICATION(
    displayName = "Fischer Esterification",
    equation = "CH₃COOH + EtOH ⇌ EtOAc + H₂O",
    baseEaKj = 65f,
    isExothermic = false,
    deltaH = "+3.8 kJ/mol",
    optimalCatalyst = "H₂SO₄ (Conc. Acid)"
  ),
  NO2_DIMERIZATION(
    displayName = "NO₂ Dimerization",
    equation = "2NO₂ (Brown) ⇌ N₂O₄ (Colorless)",
    baseEaKj = 54f,
    isExothermic = true,
    deltaH = "-57.2 kJ/mol",
    optimalCatalyst = "Pt Nanoparticles"
  )
}

enum class CatalystType(val displayName: String, val efficiencyMultiplier: Float) {
  NONE("None (Uncatalyzed)", 0.0f),
  PLATINUM("Platinum (Pt)", 0.48f),
  MANGANESE_DIOXIDE("Manganese (MnO₂)", 0.42f),
  ACID_CATALYST("Sulfuric Acid (H⁺)", 0.38f),
  ENZYME("Biological Catalase", 0.65f)
}

/**
 * Interactive LaboratoryBoard composable to control chemical reaction parameters
 * such as temperature, pressure, and catalyst concentration via synchronized sliders
 * and numeric input fields.
 */
@Composable
fun LaboratoryBoard(
  modifier: Modifier = Modifier,
  initialTemperature: Float = 298.15f, // 25 °C
  initialPressure: Float = 1.0f, // 1.0 atm
  initialCatalystConcentration: Float = 0.25f, // 0.25 M
  onParametersChanged: ((temperatureK: Float, pressureAtm: Float, catalystM: Float) -> Unit)? = null,
  onRunReaction: ((temperatureK: Float, pressureAtm: Float, catalystM: Float) -> Unit)? = null
) {
  // Primary Controlled Parameters
  var temperatureKelvin by remember { mutableFloatStateOf(initialTemperature) }
  var pressureAtm by remember { mutableFloatStateOf(initialPressure) }
  var catalystConcentrationM by remember { mutableFloatStateOf(initialCatalystConcentration) }

  // Synchronized text input strings
  var tempInputText by remember { mutableStateOf(String.format(Locale.US, "%.1f", initialTemperature)) }
  var pressureInputText by remember { mutableStateOf(String.format(Locale.US, "%.2f", initialPressure)) }
  var catalystInputText by remember { mutableStateOf(String.format(Locale.US, "%.2f", initialCatalystConcentration)) }

  // Reaction Presets & Catalysts
  var selectedPreset by remember { mutableStateOf(ReactionPreset.HABER_BOSCH) }
  var selectedCatalyst by remember { mutableStateOf(CatalystType.PLATINUM) }

  // Simulation State
  var isReactionRunning by remember { mutableStateOf(false) }
  var reactionProgressPercent by remember { mutableFloatStateOf(0f) }
  var currentRateValue by remember { mutableFloatStateOf(0f) }
  var yieldPercent by remember { mutableFloatStateOf(0f) }
  var isPressureInterlockTriggered by remember { mutableStateOf(false) }

  // Unit toggles
  var isTemperatureCelsius by remember { mutableStateOf(false) }

  // Note-taking dialog state
  var showNotebookDialog by remember { mutableStateOf(false) }

  val focusManager = LocalFocusManager.current

  // Notify parameter change callback
  fun updateParameters(t: Float, p: Float, c: Float) {
    onParametersChanged?.invoke(t, p, c)
  }

  // Kinetics calculations
  val rGasConstant = 8.314f // J/(mol*K)
  val rawEaJoules = selectedPreset.baseEaKj * 1000f
  val eaReductionJoules = rawEaJoules * selectedCatalyst.efficiencyMultiplier * min(1.0f, catalystConcentrationM / 1.0f)
  val effectiveEaJoules = max(10000f, rawEaJoules - eaReductionJoules)
  val effectiveEaKj = effectiveEaJoules / 1000f

  // Arrhenius rate calculation: k = A * exp(-Ea / RT)
  val arrheniusPreExponential = 1.0e6f
  val temperatureExpFactor = exp(-effectiveEaJoules / (rGasConstant * max(100f, temperatureKelvin)))
  val collisionFactor = pressureAtm * sqrt(temperatureKelvin / 298.15f)
  val calculatedRate = (arrheniusPreExponential * temperatureExpFactor * collisionFactor)
    .coerceIn(0.001f, 999.0f)

  // Le Chatelier yield estimation based on T, P and reaction thermodynamics
  val calculatedYield = run {
    var baseYield = 65.0f
    // Temperature effect
    if (selectedPreset.isExothermic) {
      baseYield += (350f - temperatureKelvin) * 0.12f
    } else {
      baseYield += (temperatureKelvin - 298f) * 0.15f
    }
    // Pressure effect (Haber-Bosch & NO2 favor higher pressure due to fewer gas moles on product side)
    if (selectedPreset == ReactionPreset.HABER_BOSCH || selectedPreset == ReactionPreset.NO2_DIMERIZATION) {
      baseYield += (pressureAtm - 1.0f) * 1.6f
    }
    // Catalyst doesn't change equilibrium yield, but accelerates time to reach it
    baseYield.coerceIn(5.0f, 98.5f)
  }

  // Safety checks & simulated hazard evaluation
  val activeHazard = remember(temperatureKelvin, pressureAtm, catalystConcentrationM, selectedPreset, selectedCatalyst) {
    SafetyProtocolEvaluator.evaluate(
      temperatureKelvin = temperatureKelvin,
      pressureAtm = pressureAtm,
      catalystConcentrationM = catalystConcentrationM,
      preset = selectedPreset,
      catalystType = selectedCatalyst
    )
  }
  var showSafetyProtocolOverlay by remember { mutableStateOf(false) }

  val isHighTemperatureWarning = temperatureKelvin > 650f
  val isOverpressureRisk = pressureAtm > 35f
  val isCriticalHazard = activeHazard?.severity == SafetySeverity.BLOCKED || (isHighTemperatureWarning && isOverpressureRisk)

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
  val coroutineScope = rememberCoroutineScope()
  var showVolatileConfirmationDialog by remember { mutableStateOf(false) }
  var showReactionLogsDialog by remember { mutableStateOf(false) }

  fun startAndLogReaction(confirmedVolatile: Boolean) {
    isReactionRunning = true
    onRunReaction?.invoke(temperatureKelvin, pressureAtm, catalystConcentrationM)
    val risk = evaluateReactionVolatility(temperatureKelvin, pressureAtm, catalystConcentrationM, selectedPreset)
    coroutineScope.launch {
      val alerts = mutableListOf<String>()
      if (pressureAtm >= 40f) alerts.add("Vessel Overpressure (≥ 40 atm)")
      if (temperatureKelvin >= 720f) alerts.add("Thermal Hazard (≥ 720 K)")
      if (catalystConcentrationM >= 0.75f && selectedPreset.isExothermic) alerts.add("Exothermic Catalyst Acceleration")
      val safetyAlertsStr = if (alerts.isEmpty()) null else alerts.joinToString("; ")

      val log = ReactionLog(
        reactionId = "simulation_${selectedPreset.name.lowercase(Locale.ROOT)}",
        reactionTitle = selectedPreset.displayName,
        balancedEquation = selectedPreset.equation,
        temperatureKelvin = temperatureKelvin.toDouble(),
        pressureAtm = pressureAtm.toDouble(),
        catalystName = selectedCatalyst.displayName,
        catalystConcentrationMolar = catalystConcentrationM.toDouble(),
        volatilityRisk = risk.name,
        wasUserConfirmed = confirmedVolatile,
        finalConversionPercent = reactionProgressPercent.toDouble().coerceAtLeast(10.0),
        peakRateConstantK = calculatedRate.toDouble(),
        equilibriumYieldPercent = calculatedYield.toDouble(),
        phaseChangeEvents = null,
        safetyAlertsEncountered = safetyAlertsStr,
        timestamp = System.currentTimeMillis()
      )
      repository.logReaction(log)
    }
  }

  // Auto-trigger SafetyProtocol overlay when a critical hazard triggers
  LaunchedEffect(activeHazard?.id) {
    if (activeHazard?.severity == SafetySeverity.BLOCKED && !isPressureInterlockTriggered) {
      showSafetyProtocolOverlay = true
      isReactionRunning = false
      isPressureInterlockTriggered = true
    }
  }

  Card(
    modifier = modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(16.dp))
      .border(1.dp, BorderLight, RoundedCornerShape(16.dp))
      .testTag("laboratory_board"),
    colors = CardDefaults.cardColors(containerColor = Color.White),
    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(16.dp)
    ) {
      // ---------------------------------------------------------------------
      // 1. BOARD HEADER: Title, Reaction Preset & Safety Status
      // ---------------------------------------------------------------------
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
      ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
              .size(38.dp)
              .clip(CircleShape)
              .background(Navy900)
          ) {
            Icon(
              imageVector = Icons.Default.Tune,
              contentDescription = "Parameters Control",
              tint = Teal500,
              modifier = Modifier.size(20.dp)
            )
          }
          Spacer(modifier = Modifier.width(10.dp))
          Column {
            Text(
              text = "LABORATORY BOARD",
              style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.Bold,
                color = Navy900,
                letterSpacing = 0.5.sp
              )
            )
            Text(
              text = "Chemical Reaction Parameter Controller",
              style = MaterialTheme.typography.bodySmall.copy(
                color = Color(0xFF64748B),
                fontSize = 11.sp
              )
            )
          }
        }

        // Live Telemetry Badge (Clickable to open Safety Protocol)
        Surface(
          color = when {
            isCriticalHazard -> Color(0xFFFEE2E2)
            activeHazard != null || isHighTemperatureWarning || isOverpressureRisk -> Color(0xFFFEF3C7)
            else -> Color(0xFFECFDF5)
          },
          shape = RoundedCornerShape(20.dp),
          border = androidx.compose.foundation.BorderStroke(
            1.dp,
            when {
              isCriticalHazard -> Color(0xFFFCA5A5)
              activeHazard != null || isHighTemperatureWarning || isOverpressureRisk -> Color(0xFFFCD34D)
              else -> Color(0xFFA7F3D0)
            }
          ),
          modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .clickable(enabled = activeHazard != null) { showSafetyProtocolOverlay = true }
            .testTag("safety_protocol_badge")
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
          ) {
            Icon(
              imageVector = if (isCriticalHazard) Icons.Default.Dangerous else if (activeHazard != null) Icons.Default.Warning else Icons.Default.FiberManualRecord,
              contentDescription = null,
              tint = when {
                isCriticalHazard -> Color(0xFFDC2626)
                activeHazard != null || isHighTemperatureWarning || isOverpressureRisk -> Color(0xFFD97706)
                else -> Color(0xFF059669)
              },
              modifier = Modifier.size(12.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
              text = when {
                isCriticalHazard -> "CRITICAL SAFETY INTERLOCK"
                activeHazard != null -> "SIMULATED HAZARD ACTIVE"
                isHighTemperatureWarning -> "HIGH THERMAL LOAD"
                isOverpressureRisk -> "HIGH VESSEL PRESSURE"
                else -> "EQUILIBRIUM STABLE"
              },
              style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.Bold,
                fontSize = 9.5.sp,
                color = when {
                  isCriticalHazard -> Color(0xFFB91C1C)
                  activeHazard != null || isHighTemperatureWarning || isOverpressureRisk -> Color(0xFFB45309)
                  else -> Color(0xFF047857)
                }
              )
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(12.dp))

      // ---------------------------------------------------------------------
      // 1b. SIMULATED HAZARD WARNING BANNER
      // ---------------------------------------------------------------------
      if (activeHazard != null) {
        SafetyHazardBanner(
          hazard = activeHazard,
          onOpenProtocol = { showSafetyProtocolOverlay = true },
          onQuickRelief = {
            if (activeHazard.canAutoRelievePressure) {
              pressureAtm = 1.0f
              pressureInputText = "1.00"
              updateParameters(temperatureKelvin, 1.0f, catalystConcentrationM)
            }
          }
        )
        Spacer(modifier = Modifier.height(12.dp))
      }

      // ---------------------------------------------------------------------
      // 2. ACTIVE REACTION PRESET SELECTOR
      // ---------------------------------------------------------------------
      Surface(
        color = Color(0xFFF8FAFC),
        shape = RoundedCornerShape(12.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, BorderLight),
        modifier = Modifier.fillMaxWidth()
      ) {
        Column(modifier = Modifier.padding(12.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Text(
              text = "ACTIVE REACTION SYSTEM",
              style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.Bold,
                color = Color(0xFF475569),
                letterSpacing = 0.5.sp
              )
            )
            Text(
              text = "ΔH: ${selectedPreset.deltaH}",
              style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.Bold,
                color = if (selectedPreset.isExothermic) Color(0xFFDC2626) else Color(0xFF0284C7)
              )
            )
          }

          Spacer(modifier = Modifier.height(6.dp))

          Text(
            text = selectedPreset.equation,
            style = MaterialTheme.typography.titleMedium.copy(
              fontWeight = FontWeight.Bold,
              color = Navy900,
              fontFamily = FontFamily.Monospace,
              fontSize = 15.sp
            )
          )

          Spacer(modifier = Modifier.height(8.dp))

          // Preset Chips Selector
          Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.fillMaxWidth()
          ) {
            ReactionPreset.values().forEach { preset ->
              val isSelected = selectedPreset == preset
              Box(
                modifier = Modifier
                  .weight(1f)
                  .clip(RoundedCornerShape(8.dp))
                  .background(if (isSelected) Navy900 else Color.White)
                  .border(1.dp, if (isSelected) Navy900 else BorderLight, RoundedCornerShape(8.dp))
                  .clickable {
                    selectedPreset = preset
                    reactionProgressPercent = 0f
                  }
                  .padding(vertical = 6.dp),
                contentAlignment = Alignment.Center
              ) {
                Text(
                  text = when (preset) {
                    ReactionPreset.HABER_BOSCH -> "Haber"
                    ReactionPreset.PEROXIDE_DECOMPOSITION -> "H₂O₂"
                    ReactionPreset.ESTERIFICATION -> "Ester"
                    ReactionPreset.NO2_DIMERIZATION -> "NO₂"
                  },
                  style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                    color = if (isSelected) Color.White else Navy900,
                    fontSize = 11.sp
                  )
                )
              }
            }
          }
        }
      }

      Spacer(modifier = Modifier.height(14.dp))

      // ---------------------------------------------------------------------
      // 3. PARAMETER 1: TEMPERATURE CONTROL (SLIDER + NUMERIC INPUT)
      // ---------------------------------------------------------------------
      ParameterCard(
        title = "REACTION TEMPERATURE",
        icon = Icons.Default.Thermostat,
        accentColor = if (temperatureKelvin > 450f) Color(0xFFEA580C) else Teal500,
        currentDisplay = if (isTemperatureCelsius) {
          String.format(Locale.US, "%.1f °C", temperatureKelvin - 273.15f)
        } else {
          String.format(Locale.US, "%.1f K", temperatureKelvin)
        },
        unitToggleLabel = if (isTemperatureCelsius) "°C" else "K",
        onToggleUnit = { isTemperatureCelsius = !isTemperatureCelsius },
        sliderValue = temperatureKelvin,
        sliderRange = 200f..800f,
        sliderTestTag = "temperature_slider",
        onSliderChange = { newK ->
          temperatureKelvin = newK
          tempInputText = if (isTemperatureCelsius) {
            String.format(Locale.US, "%.1f", newK - 273.15f)
          } else {
            String.format(Locale.US, "%.1f", newK)
          }
          updateParameters(temperatureKelvin, pressureAtm, catalystConcentrationM)
        },
        inputText = tempInputText,
        inputTestTag = "temperature_input",
        inputLabel = if (isTemperatureCelsius) "Value in °C" else "Value in Kelvin",
        onInputChange = { newText ->
          tempInputText = newText
          val parsed = newText.toFloatOrNull()
          if (parsed != null) {
            val k = if (isTemperatureCelsius) parsed + 273.15f else parsed
            if (k in 150f..1200f) {
              temperatureKelvin = k.coerceIn(200f, 800f)
              updateParameters(temperatureKelvin, pressureAtm, catalystConcentrationM)
            }
          }
        },
        quickPresets = listOf(
          "Ice (273 K)" to 273.15f,
          "Room (298 K)" to 298.15f,
          "Boil (373 K)" to 373.15f,
          "Furnace (650 K)" to 650.0f
        ),
        onSelectPreset = { presetK ->
          temperatureKelvin = presetK
          tempInputText = if (isTemperatureCelsius) {
            String.format(Locale.US, "%.1f", presetK - 273.15f)
          } else {
            String.format(Locale.US, "%.1f", presetK)
          }
          updateParameters(temperatureKelvin, pressureAtm, catalystConcentrationM)
        }
      )

      Spacer(modifier = Modifier.height(12.dp))

      // ---------------------------------------------------------------------
      // 4. PARAMETER 2: VESSEL PRESSURE (SLIDER + NUMERIC INPUT)
      // ---------------------------------------------------------------------
      ParameterCard(
        title = "VESSEL PRESSURE",
        icon = Icons.Default.Compress,
        accentColor = if (pressureAtm > 25f) Color(0xFF9333EA) else Color(0xFF0284C7),
        currentDisplay = String.format(Locale.US, "%.2f atm (%.0f kPa)", pressureAtm, pressureAtm * 101.325f),
        unitToggleLabel = "atm",
        onToggleUnit = {},
        sliderValue = pressureAtm,
        sliderRange = 0.1f..50.0f,
        sliderTestTag = "pressure_slider",
        onSliderChange = { newP ->
          pressureAtm = newP
          pressureInputText = String.format(Locale.US, "%.2f", newP)
          updateParameters(temperatureKelvin, pressureAtm, catalystConcentrationM)
        },
        inputText = pressureInputText,
        inputTestTag = "pressure_input",
        inputLabel = "Pressure in atm",
        onInputChange = { newText ->
          pressureInputText = newText
          val parsed = newText.toFloatOrNull()
          if (parsed != null && parsed in 0.05f..100.0f) {
            pressureAtm = parsed.coerceIn(0.1f, 50.0f)
            updateParameters(temperatureKelvin, pressureAtm, catalystConcentrationM)
          }
        },
        quickPresets = listOf(
          "Vacuum (0.1)" to 0.1f,
          "STP (1.0)" to 1.0f,
          "Autoclave (3.0)" to 3.0f,
          "Industrial (30.0)" to 30.0f
        ),
        onSelectPreset = { presetP ->
          pressureAtm = presetP
          pressureInputText = String.format(Locale.US, "%.2f", presetP)
          updateParameters(temperatureKelvin, pressureAtm, catalystConcentrationM)
        }
      )

      Spacer(modifier = Modifier.height(12.dp))

      // ---------------------------------------------------------------------
      // 5. PARAMETER 3: CATALYST CONCENTRATION & SELECTION
      // ---------------------------------------------------------------------
      ParameterCard(
        title = "CATALYST CONCENTRATION",
        icon = Icons.Default.Bolt,
        accentColor = Color(0xFF16A34A),
        currentDisplay = String.format(Locale.US, "%.2f M [Ea: -%.1f kJ]", catalystConcentrationM, eaReductionJoules / 1000f),
        unitToggleLabel = "M",
        onToggleUnit = {},
        sliderValue = catalystConcentrationM,
        sliderRange = 0.0f..2.0f,
        sliderTestTag = "catalyst_slider",
        onSliderChange = { newC ->
          catalystConcentrationM = newC
          catalystInputText = String.format(Locale.US, "%.2f", newC)
          updateParameters(temperatureKelvin, pressureAtm, catalystConcentrationM)
        },
        inputText = catalystInputText,
        inputTestTag = "catalyst_input",
        inputLabel = "Molarity (mol/L)",
        onInputChange = { newText ->
          catalystInputText = newText
          val parsed = newText.toFloatOrNull()
          if (parsed != null && parsed in 0.0f..5.0f) {
            catalystConcentrationM = parsed.coerceIn(0.0f, 2.0f)
            updateParameters(temperatureKelvin, pressureAtm, catalystConcentrationM)
          }
        },
        quickPresets = listOf(
          "0.0 M" to 0.0f,
          "0.25 M" to 0.25f,
          "0.50 M" to 0.50f,
          "1.00 M" to 1.00f
        ),
        onSelectPreset = { presetC ->
          catalystConcentrationM = presetC
          catalystInputText = String.format(Locale.US, "%.2f", presetC)
          updateParameters(temperatureKelvin, pressureAtm, catalystConcentrationM)
        }
      )

      Spacer(modifier = Modifier.height(8.dp))

      // Catalyst Species Selector Bar
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
      ) {
        CatalystType.values().forEach { catalyst ->
          val isSelected = selectedCatalyst == catalyst
          Box(
            modifier = Modifier
              .weight(1f)
              .clip(RoundedCornerShape(8.dp))
              .background(if (isSelected) Color(0xFF0F766E) else Color(0xFFF1F5F9))
              .border(1.dp, if (isSelected) Color(0xFF0F766E) else BorderLight, RoundedCornerShape(8.dp))
              .clickable { selectedCatalyst = catalyst }
              .padding(vertical = 6.dp),
            contentAlignment = Alignment.Center
          ) {
            Text(
              text = when (catalyst) {
                CatalystType.NONE -> "None"
                CatalystType.PLATINUM -> "Pt"
                CatalystType.MANGANESE_DIOXIDE -> "MnO₂"
                CatalystType.ACID_CATALYST -> "H⁺"
                CatalystType.ENZYME -> "Enzyme"
              },
              style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                color = if (isSelected) Color.White else Navy900,
                fontSize = 10.sp
              )
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(14.dp))

      // ---------------------------------------------------------------------
      // 6. REAL-TIME TELEMETRY BOARD: RATE & EQUILIBRIUM YIELD
      // ---------------------------------------------------------------------
      Surface(
        color = Color(0xFF0B192C),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth()
      ) {
        Column(modifier = Modifier.padding(14.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Text(
              text = "REACTION KINETICS & THERMODYNAMICS",
              style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.Bold,
                color = Teal500,
                letterSpacing = 1.sp
              )
            )
            Text(
              text = "Arrhenius k: ${String.format(Locale.US, "%.3e", calculatedRate)}",
              style = MaterialTheme.typography.bodySmall.copy(
                color = Color(0xFF94A3B8),
                fontFamily = FontFamily.Monospace,
                fontSize = 10.sp
              )
            )
          }

          Spacer(modifier = Modifier.height(10.dp))

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
          ) {
            // Metric 1: Effective Activation Energy Ea
            TelemetryItem(
              title = "ACTIVATION ENERGY",
              value = String.format(Locale.US, "%.1f kJ", effectiveEaKj),
              subtext = "Base: ${selectedPreset.baseEaKj} kJ",
              tint = Teal500
            )

            // Metric 2: Estimated Yield
            TelemetryItem(
              title = "EQUILIBRIUM YIELD",
              value = String.format(Locale.US, "%.1f%%", yieldPercent),
              subtext = if (selectedPreset.isExothermic) "Exothermic shift" else "Endothermic shift",
              tint = Color(0xFF38BDF8)
            )

            // Metric 3: Collision Frequency Factor
            TelemetryItem(
              title = "COLLISION FREQ (Z)",
              value = String.format(Locale.US, "%.1fx", collisionFactor),
              subtext = "P · √(T/298)",
              tint = Color(0xFFFBBF24)
            )
          }

          Spacer(modifier = Modifier.height(10.dp))

          // Progress Conversion Bar
          Column {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween
            ) {
              Text(
                text = "Reaction Conversion Progress",
                style = MaterialTheme.typography.bodySmall.copy(color = Color(0xFF94A3B8), fontSize = 11.sp)
              )
              Text(
                text = "${reactionProgressPercent.toInt()}%",
                style = MaterialTheme.typography.bodySmall.copy(
                  color = Color.White,
                  fontWeight = FontWeight.Bold,
                  fontSize = 11.sp
                )
              )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Box(
              modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(Color(0xFF1E293B))
            ) {
              Box(
                modifier = Modifier
                  .fillMaxWidth(fraction = reactionProgressPercent / 100f)
                  .height(8.dp)
                  .clip(RoundedCornerShape(4.dp))
                  .background(
                    Brush.horizontalGradient(
                      colors = listOf(Teal500, Color(0xFF38BDF8))
                    )
                  )
              )
            }
          }
        }
      }

      Spacer(modifier = Modifier.height(14.dp))

      // ---------------------------------------------------------------------
      // 7. CONTROL ACTIONS: RUN REACTION, RESET, OVERPRESSURE RELIEF
      // ---------------------------------------------------------------------
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        // Run / Pause Button
        Button(
          onClick = {
            if (isReactionRunning) {
              isReactionRunning = false
            } else {
              val isVolatile = isReactionConsideredVolatile(temperatureKelvin, pressureAtm, catalystConcentrationM, selectedPreset)
              if (isVolatile) {
                showVolatileConfirmationDialog = true
              } else {
                startAndLogReaction(confirmedVolatile = false)
              }
            }
          },
          colors = ButtonDefaults.buttonColors(
            containerColor = if (isReactionRunning) Color(0xFFDC2626) else Navy900
          ),
          shape = RoundedCornerShape(10.dp),
          modifier = Modifier
            .weight(1.3f)
            .height(48.dp)
            .testTag("run_reaction_button")
        ) {
          Icon(
            imageVector = if (isReactionRunning) Icons.Default.Pause else Icons.Default.PlayArrow,
            contentDescription = null,
            tint = if (isReactionRunning) Color.White else Teal500,
            modifier = Modifier.size(18.dp)
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            text = if (isReactionRunning) "Halt Reaction" else "Run Reaction",
            color = Color.White,
            fontWeight = FontWeight.Bold,
            fontSize = 12.5.sp
          )
        }

        // Reaction Logs Button
        OutlinedButton(
          onClick = { showReactionLogsDialog = true },
          shape = RoundedCornerShape(10.dp),
          border = androidx.compose.foundation.BorderStroke(1.dp, BorderLight),
          modifier = Modifier
            .weight(0.9f)
            .height(48.dp)
            .testTag("view_reaction_logs_button")
        ) {
          Icon(
            imageVector = Icons.Default.History,
            contentDescription = "Reaction Logs",
            tint = Navy900,
            modifier = Modifier.size(16.dp)
          )
          Spacer(modifier = Modifier.width(4.dp))
          Text(
            text = "Logs",
            color = Navy900,
            fontWeight = FontWeight.SemiBold,
            fontSize = 12.sp
          )
        }

        // Reset to Standard Conditions (STP)
        OutlinedButton(
          onClick = {
            temperatureKelvin = 298.15f
            pressureAtm = 1.0f
            catalystConcentrationM = 0.0f
            tempInputText = "298.2"
            pressureInputText = "1.00"
            catalystInputText = "0.00"
            reactionProgressPercent = 0f
            isReactionRunning = false
            isPressureInterlockTriggered = false
            updateParameters(298.15f, 1.0f, 0.0f)
          },
          shape = RoundedCornerShape(10.dp),
          border = androidx.compose.foundation.BorderStroke(1.dp, BorderLight),
          modifier = Modifier
            .weight(0.9f)
            .height(48.dp)
            .testTag("reset_parameters_button")
        ) {
          Icon(
            imageVector = Icons.Default.Refresh,
            contentDescription = null,
            tint = Navy900,
            modifier = Modifier.size(16.dp)
          )
          Spacer(modifier = Modifier.width(4.dp))
          Text(
            text = "STP",
            color = Navy900,
            fontWeight = FontWeight.Medium,
            fontSize = 12.sp
          )
        }

        // Student Lab Notebook / Observation Logging Button
        Button(
          onClick = { showNotebookDialog = true },
          colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0F766E)),
          shape = RoundedCornerShape(10.dp),
          modifier = Modifier
            .weight(1.0f)
            .height(48.dp)
            .testTag("open_lab_notebook_button")
        ) {
          Icon(
            imageVector = Icons.Default.EditNote,
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size(18.dp)
          )
          Spacer(modifier = Modifier.width(4.dp))
          Text(
            text = "Notes",
            color = Color.White,
            fontWeight = FontWeight.Bold,
            fontSize = 12.sp
          )
        }
      }

      Spacer(modifier = Modifier.height(14.dp))

      // ---------------------------------------------------------------------
      // 8. REAL-TIME EXPERIMENT VISUALIZER OUTCOMES (CANVAS)
      // ---------------------------------------------------------------------
      var showVisualizer by remember { mutableStateOf(true) }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(
            imageVector = Icons.Default.Science,
            contentDescription = null,
            tint = Teal500,
            modifier = Modifier.size(16.dp)
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            text = "REAL-TIME EXPERIMENT OUTCOME",
            style = MaterialTheme.typography.labelSmall.copy(
              fontWeight = FontWeight.Bold,
              color = Navy900,
              letterSpacing = 0.5.sp
            )
          )
        }
        Text(
          text = if (showVisualizer) "Hide Outcome" else "Show Outcome",
          style = MaterialTheme.typography.labelSmall.copy(
            color = Teal500,
            fontWeight = FontWeight.Bold,
            fontSize = 11.sp
          ),
          modifier = Modifier
            .clickable { showVisualizer = !showVisualizer }
            .padding(vertical = 4.dp, horizontal = 6.dp)
            .testTag("toggle_visualizer_button")
        )
      }

      AnimatedVisibility(visible = showVisualizer) {
        Column {
          Spacer(modifier = Modifier.height(8.dp))
          ExperimentVisualizer(
            temperatureKelvin = temperatureKelvin,
            pressureAtm = pressureAtm,
            catalystConcentration = catalystConcentrationM,
            reactionPreset = selectedPreset,
            catalystType = selectedCatalyst,
            isRunning = isReactionRunning,
            progressPercent = reactionProgressPercent,
            onProgressChange = { reactionProgressPercent = it }
          )
        }
      }
    }
  }

  // Safety Protocol Simulated Hazard Overlay Dialog
  if (showSafetyProtocolOverlay && activeHazard != null) {
    SafetyProtocolOverlay(
      hazard = activeHazard,
      onDismiss = { showSafetyProtocolOverlay = false },
      onEmergencyRelief = {
        pressureAtm = 1.0f
        pressureInputText = "1.00"
        updateParameters(temperatureKelvin, 1.0f, catalystConcentrationM)
      },
      onQuenchCooling = {
        temperatureKelvin = 298.15f
        tempInputText = if (isTemperatureCelsius) "25.0" else "298.2"
        updateParameters(298.15f, pressureAtm, catalystConcentrationM)
      },
      onDiluteCatalyst = {
        catalystConcentrationM = 0.10f
        catalystInputText = "0.10"
        updateParameters(temperatureKelvin, pressureAtm, 0.10f)
      }
    )
  }

  // Student Observation & Hypothesis Notebook Dialog (Room Persisted)
  if (showNotebookDialog) {
    SimulationNotesDialog(
      experimentId = "simulation_${selectedPreset.name.lowercase(Locale.ROOT)}",
      simulationTitle = selectedPreset.displayName,
      departmentId = "chemistry",
      currentTemperatureDisplay = "${temperatureKelvin.toInt()} K",
      currentPressureDisplay = "${String.format(Locale.US, "%.2f", pressureAtm)} atm",
      currentCatalystDisplay = "${String.format(Locale.US, "%.2f", catalystConcentrationM)} M ${selectedCatalyst.displayName}",
      onDismiss = { showNotebookDialog = false }
    )
  }

  // Volatile Chemical Reaction Safety Confirmation Dialog
  if (showVolatileConfirmationDialog) {
    val currentRisk = evaluateReactionVolatility(temperatureKelvin, pressureAtm, catalystConcentrationM, selectedPreset)
    VolatileReactionConfirmationDialog(
      reactionTitle = selectedPreset.displayName,
      balancedEquation = selectedPreset.equation,
      deltaH = selectedPreset.deltaH,
      temperatureKelvin = temperatureKelvin,
      pressureAtm = pressureAtm,
      catalystName = selectedCatalyst.displayName,
      catalystConcentrationM = catalystConcentrationM,
      volatilityRisk = currentRisk,
      onConfirm = {
        showVolatileConfirmationDialog = false
        startAndLogReaction(confirmedVolatile = true)
      },
      onDismiss = { showVolatileConfirmationDialog = false }
    )
  }

  // Historical Reaction Execution Logs Dialog
  if (showReactionLogsDialog) {
    ReactionLogsDialog(
      reactionIdFilter = "simulation_${selectedPreset.name.lowercase(Locale.ROOT)}",
      onDismiss = { showReactionLogsDialog = false }
    )
  }
}

/**
 * Reusable parameter card containing:
 * - Title and live value badge
 * - Synchronized Material 3 Slider
 * - Synchronized OutlinedTextField for exact numeric typing
 * - Quick presets chips
 */
@Composable
private fun ParameterCard(
  title: String,
  icon: androidx.compose.ui.graphics.vector.ImageVector,
  accentColor: Color,
  currentDisplay: String,
  unitToggleLabel: String,
  onToggleUnit: () -> Unit,
  sliderValue: Float,
  sliderRange: ClosedFloatingPointRange<Float>,
  sliderTestTag: String,
  onSliderChange: (Float) -> Unit,
  inputText: String,
  inputTestTag: String,
  inputLabel: String,
  onInputChange: (String) -> Unit,
  quickPresets: List<Pair<String, Float>>,
  onSelectPreset: (Float) -> Unit
) {
  val focusManager = LocalFocusManager.current

  Surface(
    color = Color(0xFFF8FAFC),
    shape = RoundedCornerShape(12.dp),
    border = androidx.compose.foundation.BorderStroke(1.dp, BorderLight),
    modifier = Modifier.fillMaxWidth()
  ) {
    Column(modifier = Modifier.padding(12.dp)) {
      // Header Row
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(
            imageVector = icon,
            contentDescription = null,
            tint = accentColor,
            modifier = Modifier.size(18.dp)
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            text = title,
            style = MaterialTheme.typography.labelSmall.copy(
              fontWeight = FontWeight.Bold,
              color = Navy900,
              letterSpacing = 0.5.sp
            )
          )
        }

        Box(
          modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(Color.White)
            .border(1.dp, BorderLight, RoundedCornerShape(6.dp))
            .clickable { onToggleUnit() }
            .padding(horizontal = 8.dp, vertical = 2.dp)
        ) {
          Text(
            text = currentDisplay,
            style = MaterialTheme.typography.labelSmall.copy(
              fontWeight = FontWeight.Bold,
              color = Navy900,
              fontFamily = FontFamily.Monospace,
              fontSize = 11.sp
            )
          )
        }
      }

      Spacer(modifier = Modifier.height(4.dp))

      // Slider Row
      Slider(
        value = sliderValue.coerceIn(sliderRange.start, sliderRange.endInclusive),
        onValueChange = onSliderChange,
        valueRange = sliderRange,
        colors = SliderDefaults.colors(
          thumbColor = accentColor,
          activeTrackColor = accentColor,
          inactiveTrackColor = Color(0xFFCBD5E1)
        ),
        modifier = Modifier
          .fillMaxWidth()
          .testTag(sliderTestTag)
      )

      // Synchronized Numeric Input Field & Quick Presets Row
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        OutlinedTextField(
          value = inputText,
          onValueChange = onInputChange,
          label = { Text(inputLabel, fontSize = 10.sp) },
          singleLine = true,
          keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.Decimal,
            imeAction = ImeAction.Done
          ),
          keyboardActions = KeyboardActions(
            onDone = { focusManager.clearFocus() }
          ),
          shape = RoundedCornerShape(8.dp),
          colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = accentColor,
            unfocusedBorderColor = BorderLight,
            focusedContainerColor = Color.White,
            unfocusedContainerColor = Color.White
          ),
          modifier = Modifier
            .weight(1f)
            .height(52.dp)
            .testTag(inputTestTag)
        )

        // Presets Chips
        Row(
          modifier = Modifier.weight(1.3f),
          horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
          quickPresets.forEach { (label, presetVal) ->
            Box(
              modifier = Modifier
                .weight(1f)
                .clip(RoundedCornerShape(6.dp))
                .background(Color.White)
                .border(1.dp, BorderLight, RoundedCornerShape(6.dp))
                .clickable {
                  onSelectPreset(presetVal)
                  focusManager.clearFocus()
                }
                .padding(vertical = 8.dp),
              contentAlignment = Alignment.Center
            ) {
              Text(
                text = label,
                style = MaterialTheme.typography.bodySmall.copy(
                  fontSize = 9.5.sp,
                  fontWeight = FontWeight.Medium,
                  color = Color(0xFF334155)
                ),
                maxLines = 1
              )
            }
          }
        }
      }
    }
  }
}

@Composable
private fun TelemetryItem(
  title: String,
  value: String,
  subtext: String,
  tint: Color
) {
  Column {
    Text(
      text = title,
      style = MaterialTheme.typography.labelSmall.copy(
        fontSize = 9.sp,
        fontWeight = FontWeight.Bold,
        color = Color(0xFF64748B),
        letterSpacing = 0.5.sp
      )
    )
    Spacer(modifier = Modifier.height(2.dp))
    Text(
      text = value,
      style = MaterialTheme.typography.bodyMedium.copy(
        fontWeight = FontWeight.Bold,
        color = tint,
        fontFamily = FontFamily.Monospace,
        fontSize = 13.sp
      )
    )
    Text(
      text = subtext,
      style = MaterialTheme.typography.bodySmall.copy(
        fontSize = 9.sp,
        color = Color(0xFF94A3B8)
      )
    )
  }
}
