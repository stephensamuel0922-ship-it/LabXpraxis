package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.BubbleChart
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.FastForward
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Grain
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Thermostat
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.engine.model.SubstancePhase
import com.example.engine.molecular.MolecularMassCalculator
import com.example.engine.reaction.ChemicalReactionDefinition
import com.example.engine.reaction.ReactionCatalog
import com.example.engine.reaction.ReactionType
import com.example.ui.components.MolecularBondingVisualizer
import com.example.ui.components.ScienceLabThemeQuickToggle
import com.example.ui.theme.Navy800
import com.example.ui.theme.Navy900
import com.example.ui.theme.Teal500
import com.example.ui.theme.analyticalColors
import kotlinx.coroutines.delay
import kotlin.math.exp
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.round

enum class ChamberDisplayMode {
  TELEMETRY,
  MOLECULAR_BONDING
}

/**
 * Operational execution status of an ongoing simulation.
 */
enum class SimulationRunStatus(val displayName: String) {
  RUNNING("RUNNING"),
  EQUILIBRIUM("EQUILIBRIUM"),
  PAUSED("PAUSED"),
  VOLATILE_ALERT("HAZARD ALERT"),
  COMPLETED("COMPLETED")
}

/**
 * Data model for an ongoing experiment with live chemical reaction simulation state.
 */
data class OngoingExperimentSimulation(
  val id: String,
  val title: String,
  val departmentId: String,
  val departmentLabel: String,
  val reaction: ChemicalReactionDefinition,
  var progressPercent: Float, // 0.0f .. 100.0f
  var currentStep: Int,
  val totalSteps: Int,
  var currentPhaseDescription: String,
  var status: SimulationRunStatus,
  var temperatureKelvin: Double,
  var pressureAtm: Double,
  var timeElapsedSeconds: Double,
  var conversionYieldPercent: Double,
  val initialMoles: Map<String, Double>,
  var currentMoles: MutableMap<String, Double>,
  var activeAlert: String? = null,
  var precipitateFormed: Boolean = false,
  var precipitateMassGrams: Double = 0.0,
  var gasEffervescing: Boolean = false,
  var gasEvolvedLiters: Double = 0.0
)

/**
 * Filter options for the ongoing experiments list.
 */
enum class SimulationFilter(val label: String) {
  ALL("All Active"),
  RUNNING("Running"),
  EQUILIBRIUM("Equilibrium"),
  PAUSED("Paused"),
  HAZARD("Safety Alerts")
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ActiveReactionsScreen(
  onNavigateBack: () -> Unit,
  onLaunchWorkspaceExperiment: ((String) -> Unit)? = null
) {
  val analytical = MaterialTheme.analyticalColors

  // Initialize realistic ongoing chemical reactions across departments
  val ongoingExperiments = remember {
    mutableStateListOf(
      OngoingExperimentSimulation(
        id = "sim_haber_bosch",
        title = "Haber-Bosch Ammonia Synthesis",
        departmentId = "chemistry",
        departmentLabel = "Chemistry",
        reaction = ReactionCatalog.haberBoschAmmonia,
        progressPercent = 64.5f,
        currentStep = 3,
        totalSteps = 5,
        currentPhaseDescription = "Catalytic gas compression over porous iron promoter bed",
        status = SimulationRunStatus.RUNNING,
        temperatureKelvin = 450.0,
        pressureAtm = 30.0,
        timeElapsedSeconds = 48.0,
        conversionYieldPercent = 64.5,
        initialMoles = mapOf("N2" to 2.0, "H2" to 6.0),
        currentMoles = mutableMapOf("N2" to 0.71, "H2" to 2.13, "NH3" to 2.58),
        gasEffervescing = false,
        precipitateFormed = false
      ),
      OngoingExperimentSimulation(
        id = "sim_golden_rain",
        title = "Lead(II) Iodide Golden Rain Precipitation",
        departmentId = "chemistry",
        departmentLabel = "Chemistry",
        reaction = ReactionCatalog.goldenRainLeadIodide,
        progressPercent = 88.5f,
        currentStep = 4,
        totalSteps = 4,
        currentPhaseDescription = "Spontaneous nucleation of golden yellow hexagonal crystals",
        status = SimulationRunStatus.EQUILIBRIUM,
        temperatureKelvin = 295.0,
        pressureAtm = 1.0,
        timeElapsedSeconds = 125.0,
        conversionYieldPercent = 88.5,
        initialMoles = mapOf("Pb(NO3)2" to 0.5, "KI" to 1.0),
        currentMoles = mutableMapOf("Pb(NO3)2" to 0.05, "KI" to 0.11, "PbI2" to 0.44, "KNO3" to 0.89),
        precipitateFormed = true,
        precipitateMassGrams = 202.8,
        gasEffervescing = false
      ),
      OngoingExperimentSimulation(
        id = "sim_peroxide_decomp",
        title = "Catalytic Hydrogen Peroxide Decomposition",
        departmentId = "pharma",
        departmentLabel = "Pharma",
        reaction = ReactionCatalog.peroxideDecomposition,
        progressPercent = 73.2f,
        currentStep = 3,
        totalSteps = 4,
        currentPhaseDescription = "Rapid thermal decomposition releasing vigorous O2 effervescence",
        status = SimulationRunStatus.RUNNING,
        temperatureKelvin = 345.0,
        pressureAtm = 1.2,
        timeElapsedSeconds = 34.0,
        conversionYieldPercent = 73.2,
        initialMoles = mapOf("H2O2" to 4.0),
        currentMoles = mutableMapOf("H2O2" to 1.07, "H2O" to 2.93, "O2" to 1.46),
        gasEffervescing = true,
        gasEvolvedLiters = 35.7,
        precipitateFormed = false
      ),
      OngoingExperimentSimulation(
        id = "sim_methane_combust",
        title = "Methane Hydrocarbon Bomb Calorimetry",
        departmentId = "petroleum",
        departmentLabel = "Petroleum",
        reaction = ReactionCatalog.methaneCombustion,
        progressPercent = 42.0f,
        currentStep = 2,
        totalSteps = 5,
        currentPhaseDescription = "High-enthalpy combustion wave expanding in closed calorimeter",
        status = SimulationRunStatus.VOLATILE_ALERT,
        temperatureKelvin = 740.0,
        pressureAtm = 4.8,
        timeElapsedSeconds = 18.0,
        conversionYieldPercent = 42.0,
        initialMoles = mapOf("CH4" to 1.0, "O2" to 2.0),
        currentMoles = mutableMapOf("CH4" to 0.58, "O2" to 1.16, "CO2" to 0.42, "H2O" to 0.84),
        activeAlert = "High Combustion Temperature (740 K) - Approaching vessel thermal rating",
        gasEffervescing = true,
        precipitateFormed = false
      ),
      OngoingExperimentSimulation(
        id = "sim_neutralization",
        title = "Hydrochloric Acid - Sodium Hydroxide Titration",
        departmentId = "chemistry",
        departmentLabel = "Chemistry",
        reaction = ReactionCatalog.acidBaseNeutralization,
        progressPercent = 91.0f,
        currentStep = 4,
        totalSteps = 5,
        currentPhaseDescription = "Burette fine dropwise delivery near equivalence pH 7.0",
        status = SimulationRunStatus.PAUSED,
        temperatureKelvin = 302.0,
        pressureAtm = 1.0,
        timeElapsedSeconds = 90.0,
        conversionYieldPercent = 91.0,
        initialMoles = mapOf("HCl" to 1.0, "NaOH" to 1.0),
        currentMoles = mutableMapOf("HCl" to 0.09, "NaOH" to 0.09, "NaCl" to 0.91, "H2O" to 0.91),
        precipitateFormed = false,
        gasEffervescing = false
      ),
      OngoingExperimentSimulation(
        id = "sim_calcium_carbonate",
        title = "Calcium Carbonate Acid Dissolution",
        departmentId = "forensic",
        departmentLabel = "Forensic",
        reaction = ReactionCatalog.calciumCarbonateAcid,
        progressPercent = 52.8f,
        currentStep = 2,
        totalSteps = 4,
        currentPhaseDescription = "Limestone substrate effervescing dense carbon dioxide gas",
        status = SimulationRunStatus.RUNNING,
        temperatureKelvin = 298.0,
        pressureAtm = 1.0,
        timeElapsedSeconds = 29.0,
        conversionYieldPercent = 52.8,
        initialMoles = mapOf("CaCO3" to 1.0, "HCl" to 2.0),
        currentMoles = mutableMapOf("CaCO3" to 0.47, "HCl" to 0.94, "CaCl2" to 0.53, "H2O" to 0.53, "CO2" to 0.53),
        gasEffervescing = true,
        gasEvolvedLiters = 12.9,
        precipitateFormed = false
      )
    )
  }

  // Selected experiment for the detailed Chamber Telemetry card
  var selectedExperimentId by remember { mutableStateOf(ongoingExperiments.first().id) }
  val selectedExperiment = ongoingExperiments.find { it.id == selectedExperimentId } ?: ongoingExperiments.first()

  // Global simulation ticker state
  var isMasterRunning by remember { mutableStateOf(true) }
  var searchQuery by remember { mutableStateOf("") }
  var selectedFilter by remember { mutableStateOf(SimulationFilter.ALL) }

  // Periodic simulation loop advancing active experiments
  LaunchedEffect(isMasterRunning) {
    while (isMasterRunning) {
      delay(400) // tick every 400ms
      for (i in ongoingExperiments.indices) {
        val exp = ongoingExperiments[i]
        if (exp.status == SimulationRunStatus.RUNNING || exp.status == SimulationRunStatus.VOLATILE_ALERT) {
          // Increment simulation time and progress
          exp.timeElapsedSeconds += 0.5
          if (exp.progressPercent < 99.5f) {
            val stepInc = (0.25f + (exp.temperatureKelvin / 1000.0).toFloat() * 0.2f)
            exp.progressPercent = min(100.0f, exp.progressPercent + stepInc)
            exp.conversionYieldPercent = exp.progressPercent.toDouble()

            // Update step milestones
            val targetStep = ((exp.progressPercent / 100f) * exp.totalSteps).toInt().coerceIn(1, exp.totalSteps)
            exp.currentStep = targetStep

            // Adjust mole quantities based on reaction progression
            val extentDelta = 0.005 * (exp.temperatureKelvin / 300.0)
            for (r in exp.reaction.reactants) {
              val current = exp.currentMoles[r.formula] ?: 0.0
              exp.currentMoles[r.formula] = max(0.01, current - extentDelta * r.coefficient)
            }
            for (p in exp.reaction.products) {
              val current = exp.currentMoles[p.formula] ?: 0.0
              exp.currentMoles[p.formula] = current + extentDelta * p.coefficient
            }

            // Update gas/precipitate quantities
            if (exp.gasEffervescing) {
              exp.gasEvolvedLiters += 0.15
            }
            if (exp.precipitateFormed) {
              exp.precipitateMassGrams += 0.8
            }

            // Check if equilibrium reached
            if (exp.reaction.isReversible && exp.progressPercent >= 85.0f) {
              exp.status = SimulationRunStatus.EQUILIBRIUM
              exp.currentPhaseDescription = "Dynamic chemical equilibrium reached (forward rate = reverse rate)"
            } else if (exp.progressPercent >= 99.0f) {
              exp.status = SimulationRunStatus.COMPLETED
              exp.currentPhaseDescription = "Reaction reached stoichiometric completion"
            }
          }
        }
      }
    }
  }

  // Filter experiments based on search and status chip
  val filteredExperiments = remember(searchQuery, selectedFilter, ongoingExperiments.size) {
    ongoingExperiments.filter { item ->
      val matchesSearch = searchQuery.isBlank() ||
        item.title.contains(searchQuery, ignoreCase = true) ||
        item.departmentLabel.contains(searchQuery, ignoreCase = true) ||
        item.reaction.equationString.contains(searchQuery, ignoreCase = true)

      val matchesFilter = when (selectedFilter) {
        SimulationFilter.ALL -> true
        SimulationFilter.RUNNING -> item.status == SimulationRunStatus.RUNNING
        SimulationFilter.EQUILIBRIUM -> item.status == SimulationRunStatus.EQUILIBRIUM
        SimulationFilter.PAUSED -> item.status == SimulationRunStatus.PAUSED
        SimulationFilter.HAZARD -> item.status == SimulationRunStatus.VOLATILE_ALERT || item.activeAlert != null
      }

      matchesSearch && matchesFilter
    }
  }

  Scaffold(
    topBar = {
      TopAppBar(
        title = {
          Column {
            Text(
              text = "Active Chemical Reactions",
              style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = Color.White)
            )
            Text(
              text = "Live Kinetics • Ongoing Experiments • Real-Time Progress",
              style = MaterialTheme.typography.bodySmall.copy(color = Teal500, fontSize = 10.sp)
            )
          }
        },
        navigationIcon = {
          IconButton(
            onClick = onNavigateBack,
            modifier = Modifier.testTag("active_reactions_back_button")
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Filled.ArrowBack,
              contentDescription = "Back",
              tint = Color.White
            )
          }
        },
        actions = {
          ScienceLabThemeQuickToggle()
          IconButton(
            onClick = { isMasterRunning = !isMasterRunning },
            modifier = Modifier.testTag("simulation_master_play_pause_button")
          ) {
            Icon(
              imageVector = if (isMasterRunning) Icons.Default.Pause else Icons.Default.PlayArrow,
              contentDescription = if (isMasterRunning) "Pause All Simulations" else "Run All Simulations",
              tint = if (isMasterRunning) analytical.spectralAmber else analytical.spectralEmerald
            )
          }
        },
        colors = TopAppBarDefaults.topAppBarColors(containerColor = Navy900)
      )
    }
  ) { padding ->
    LazyColumn(
      modifier = Modifier
        .fillMaxSize()
        .padding(padding)
        .background(MaterialTheme.colorScheme.background)
        .padding(horizontal = 14.dp, vertical = 10.dp)
        .testTag("active_reactions_screen")
    ) {
      // 1. Simulation Fleet Telemetry Strip
      item {
        SimulationOverviewTelemetryStrip(
          totalExperiments = ongoingExperiments.size,
          runningCount = ongoingExperiments.count { it.status == SimulationRunStatus.RUNNING },
          equilibriumCount = ongoingExperiments.count { it.status == SimulationRunStatus.EQUILIBRIUM },
          pausedCount = ongoingExperiments.count { it.status == SimulationRunStatus.PAUSED },
          hazardCount = ongoingExperiments.count { it.status == SimulationRunStatus.VOLATILE_ALERT || it.activeAlert != null },
          averageProgressPercent = ongoingExperiments.map { it.progressPercent }.average().toFloat(),
          isMasterRunning = isMasterRunning,
          onToggleMasterRun = { isMasterRunning = !isMasterRunning },
          onStepAll = {
            for (exp in ongoingExperiments) {
              if (exp.progressPercent < 100f) {
                exp.progressPercent = min(100f, exp.progressPercent + 2.0f)
                exp.timeElapsedSeconds += 1.0
                exp.conversionYieldPercent = exp.progressPercent.toDouble()
              }
            }
          },
          onResetAll = {
            for (exp in ongoingExperiments) {
              exp.progressPercent = 10.0f
              exp.timeElapsedSeconds = 0.0
              exp.conversionYieldPercent = 10.0
              exp.status = SimulationRunStatus.RUNNING
            }
          }
        )
        Spacer(modifier = Modifier.height(14.dp))
      }

      // 2. Focused Active Reaction Chamber Monitor (Hero Visualizer)
      item {
        ActiveReactionFocusedChamber(
          experiment = selectedExperiment,
          onTogglePlayPause = {
            selectedExperiment.status = if (selectedExperiment.status == SimulationRunStatus.RUNNING)
              SimulationRunStatus.PAUSED else SimulationRunStatus.RUNNING
          },
          onStep = {
            selectedExperiment.progressPercent = min(100f, selectedExperiment.progressPercent + 2.5f)
            selectedExperiment.timeElapsedSeconds += 1.0
            selectedExperiment.conversionYieldPercent = selectedExperiment.progressPercent.toDouble()
          },
          onTemperatureChange = { newTemp ->
            selectedExperiment.temperatureKelvin = newTemp
            if (newTemp >= 700.0) {
              selectedExperiment.status = SimulationRunStatus.VOLATILE_ALERT
              selectedExperiment.activeAlert = "High Thermal Runaway Risk (${round(newTemp)} K)"
            } else if (selectedExperiment.status == SimulationRunStatus.VOLATILE_ALERT) {
              selectedExperiment.status = SimulationRunStatus.RUNNING
              selectedExperiment.activeAlert = null
            }
          },
          onPressureChange = { newPres ->
            selectedExperiment.pressureAtm = newPres
          },
          onOpenFullWorkspace = {
            onLaunchWorkspaceExperiment?.invoke(selectedExperiment.id)
          }
        )
        Spacer(modifier = Modifier.height(18.dp))
      }

      // 3. Search and Category Filter Section
      item {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically
        ) {
          OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = { Text("Search ongoing reactions, formulas, departments...", fontSize = 12.sp) },
            leadingIcon = {
              Icon(
                imageVector = Icons.Default.Search,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(18.dp)
              )
            },
            trailingIcon = {
              if (searchQuery.isNotEmpty()) {
                IconButton(onClick = { searchQuery = "" }) {
                  Icon(imageVector = Icons.Default.Clear, contentDescription = "Clear", modifier = Modifier.size(16.dp))
                }
              }
            },
            singleLine = true,
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier
              .weight(1f)
              .testTag("ongoing_experiments_search_input"),
            colors = OutlinedTextFieldDefaults.colors(
              focusedBorderColor = analytical.spectralCyan,
              unfocusedBorderColor = analytical.cardBorder
            )
          )
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Status Filter Chips
        FlowRow(
          horizontalArrangement = Arrangement.spacedBy(6.dp),
          verticalArrangement = Arrangement.spacedBy(6.dp),
          modifier = Modifier.fillMaxWidth()
        ) {
          SimulationFilter.values().forEach { filter ->
            val isSelected = selectedFilter == filter
            Box(
              modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .background(
                  if (isSelected) analytical.spectralCobalt.copy(alpha = 0.25f)
                  else MaterialTheme.colorScheme.surfaceVariant
                )
                .border(
                  width = 1.dp,
                  color = if (isSelected) analytical.spectralCobalt else analytical.cardBorder,
                  shape = RoundedCornerShape(8.dp)
                )
                .clickable { selectedFilter = filter }
                .padding(horizontal = 10.dp, vertical = 6.dp)
                .testTag("filter_chip_${filter.name.lowercase()}")
            ) {
              Text(
                text = filter.label,
                style = MaterialTheme.typography.labelSmall.copy(
                  fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                  color = if (isSelected) analytical.spectralCobalt else MaterialTheme.colorScheme.onSurface
                )
              )
            }
          }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Header for Ongoing Experiments List
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Text(
            text = "ONGOING EXPERIMENTS & ACTIVE STATE (${filteredExperiments.size})",
            style = MaterialTheme.typography.labelSmall.copy(
              fontFamily = FontFamily.Monospace,
              fontWeight = FontWeight.Bold,
              letterSpacing = 1.sp,
              color = analytical.spectralCobalt
            )
          )
          Text(
            text = "Click to focus in chamber",
            style = MaterialTheme.typography.bodySmall.copy(
              fontSize = 11.sp,
              color = MaterialTheme.colorScheme.onSurfaceVariant
            )
          )
        }
        Spacer(modifier = Modifier.height(8.dp))
      }

      // 4. List of Ongoing Experiments with State Progress Bars
      if (filteredExperiments.isEmpty()) {
        item {
          Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(12.dp)
          ) {
            Column(
              modifier = Modifier
                .fillMaxWidth()
                .padding(32.dp),
              horizontalAlignment = Alignment.CenterHorizontally
            ) {
              Icon(
                imageVector = Icons.Default.Science,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(36.dp)
              )
              Spacer(modifier = Modifier.height(8.dp))
              Text(
                text = "No ongoing reactions match your filter.",
                style = MaterialTheme.typography.bodyMedium.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
              )
            }
          }
        }
      } else {
        items(
          items = filteredExperiments,
          key = { it.id }
        ) { experiment ->
          val isSelected = experiment.id == selectedExperiment.id
          OngoingExperimentItemCard(
            experiment = experiment,
            isSelected = isSelected,
            onSelect = { selectedExperimentId = experiment.id },
            onToggleStatus = {
              experiment.status = if (experiment.status == SimulationRunStatus.RUNNING)
                SimulationRunStatus.PAUSED else SimulationRunStatus.RUNNING
            },
            onStep = {
              experiment.progressPercent = min(100f, experiment.progressPercent + 2.0f)
              experiment.timeElapsedSeconds += 1.0
              experiment.conversionYieldPercent = experiment.progressPercent.toDouble()
            },
            onReset = {
              experiment.progressPercent = 10f
              experiment.timeElapsedSeconds = 0.0
              experiment.conversionYieldPercent = 10.0
              experiment.status = SimulationRunStatus.RUNNING
            }
          )
          Spacer(modifier = Modifier.height(10.dp))
        }
      }

      item {
        Spacer(modifier = Modifier.height(28.dp))
      }
    }
  }
}

/**
 * Overview telemetry row displaying fleet statistics and master simulation controls.
 */
@Composable
private fun SimulationOverviewTelemetryStrip(
  totalExperiments: Int,
  runningCount: Int,
  equilibriumCount: Int,
  pausedCount: Int,
  hazardCount: Int,
  averageProgressPercent: Float,
  isMasterRunning: Boolean,
  onToggleMasterRun: () -> Unit,
  onStepAll: () -> Unit,
  onResetAll: () -> Unit
) {
  val analytical = MaterialTheme.analyticalColors

  Card(
    modifier = Modifier
      .fillMaxWidth()
      .testTag("simulation_telemetry_overview_card"),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    shape = RoundedCornerShape(14.dp),
    border = androidx.compose.foundation.BorderStroke(1.dp, analytical.cardBorder)
  ) {
    Column(modifier = Modifier.padding(14.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
              .size(28.dp)
              .clip(CircleShape)
              .background(analytical.spectralCyan.copy(alpha = 0.2f))
          ) {
            Icon(
              imageVector = Icons.Default.Speed,
              contentDescription = null,
              tint = analytical.spectralCyan,
              modifier = Modifier.size(16.dp)
            )
          }
          Spacer(modifier = Modifier.width(8.dp))
          Column {
            Text(
              text = "REACTION SIMULATION FLEET",
              style = MaterialTheme.typography.labelSmall.copy(
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                color = analytical.spectralCyan
              )
            )
            Text(
              text = "$totalExperiments Active Reaction Systems Monitored",
              style = MaterialTheme.typography.bodySmall.copy(
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 11.sp
              )
            )
          }
        }

        // Master Control Buttons
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          Button(
            onClick = onToggleMasterRun,
            colors = ButtonDefaults.buttonColors(
              containerColor = if (isMasterRunning) analytical.spectralAmber else analytical.spectralEmerald
            ),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 10.dp, vertical = 4.dp),
            modifier = Modifier.testTag("master_run_pause_button")
          ) {
            Icon(
              imageVector = if (isMasterRunning) Icons.Default.Pause else Icons.Default.PlayArrow,
              contentDescription = null,
              tint = Color.Black,
              modifier = Modifier.size(14.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
              text = if (isMasterRunning) "Pause All" else "Run All",
              fontSize = 11.sp,
              fontWeight = FontWeight.Bold,
              color = Color.Black
            )
          }

          IconButton(
            onClick = onStepAll,
            modifier = Modifier
              .size(32.dp)
              .clip(RoundedCornerShape(6.dp))
              .background(MaterialTheme.colorScheme.surfaceVariant)
              .testTag("master_step_all_button")
          ) {
            Icon(
              imageVector = Icons.Default.FastForward,
              contentDescription = "Step All",
              tint = MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.size(16.dp)
            )
          }

          IconButton(
            onClick = onResetAll,
            modifier = Modifier
              .size(32.dp)
              .clip(RoundedCornerShape(6.dp))
              .background(MaterialTheme.colorScheme.surfaceVariant)
              .testTag("master_reset_all_button")
          ) {
            Icon(
              imageVector = Icons.Default.Refresh,
              contentDescription = "Reset All",
              tint = MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.size(16.dp)
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(12.dp))

      // Multi-metric digital summary tiles
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        MetricTile(
          label = "RUNNING",
          value = "$runningCount",
          color = analytical.spectralEmerald,
          modifier = Modifier.weight(1f)
        )
        MetricTile(
          label = "EQUILIBRIUM",
          value = "$equilibriumCount",
          color = analytical.spectralCyan,
          modifier = Modifier.weight(1f)
        )
        MetricTile(
          label = "PAUSED",
          value = "$pausedCount",
          color = Color(0xFF94A3B8),
          modifier = Modifier.weight(1f)
        )
        MetricTile(
          label = "ALERTS",
          value = "$hazardCount",
          color = if (hazardCount > 0) analytical.spectralCrimson else analytical.spectralEmerald,
          modifier = Modifier.weight(1f)
        )
      }

      Spacer(modifier = Modifier.height(10.dp))

      // Aggregate Progress Bar across ongoing experiments
      Column {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween
        ) {
          Text(
            text = "FLEET AVERAGE CONVERSION COMPLETION",
            style = MaterialTheme.typography.labelSmall.copy(
              fontSize = 9.sp,
              fontFamily = FontFamily.Monospace,
              color = MaterialTheme.colorScheme.onSurfaceVariant
            )
          )
          Text(
            text = "${String.format("%.1f", averageProgressPercent)}%",
            style = MaterialTheme.typography.labelSmall.copy(
              fontSize = 10.sp,
              fontFamily = FontFamily.Monospace,
              fontWeight = FontWeight.Bold,
              color = analytical.spectralCyan
            )
          )
        }
        Spacer(modifier = Modifier.height(4.dp))
        LinearProgressIndicator(
          progress = { (averageProgressPercent / 100f).coerceIn(0f, 1f) },
          modifier = Modifier
            .fillMaxWidth()
            .height(6.dp)
            .clip(RoundedCornerShape(3.dp))
            .testTag("fleet_average_progress_bar"),
          color = analytical.spectralCyan,
          trackColor = MaterialTheme.colorScheme.surfaceVariant
        )
      }
    }
  }
}

@Composable
private fun MetricTile(
  label: String,
  value: String,
  color: Color,
  modifier: Modifier = Modifier
) {
  val analytical = MaterialTheme.analyticalColors
  Box(
    modifier = modifier
      .clip(RoundedCornerShape(8.dp))
      .background(analytical.digitalDisplayBg)
      .border(1.dp, color.copy(alpha = 0.4f), RoundedCornerShape(8.dp))
      .padding(horizontal = 8.dp, vertical = 6.dp)
  ) {
    Column {
      Text(
        text = label,
        style = MaterialTheme.typography.labelSmall.copy(
          fontSize = 8.sp,
          fontWeight = FontWeight.Bold,
          color = color
        )
      )
      Text(
        text = value,
        style = MaterialTheme.typography.titleMedium.copy(
          fontFamily = FontFamily.Monospace,
          fontWeight = FontWeight.Bold,
          color = analytical.digitalDisplayText
        )
      )
    }
  }
}

/**
 * Detailed Focused Active Reaction Chamber View.
 * Displays high-precision live telemetry, reaction equation, molecular mass metrics,
 * real-time species concentration progress bars, and thermodynamic controls.
 */
@Composable
private fun ActiveReactionFocusedChamber(
  experiment: OngoingExperimentSimulation,
  onTogglePlayPause: () -> Unit,
  onStep: () -> Unit,
  onTemperatureChange: (Double) -> Unit,
  onPressureChange: (Double) -> Unit,
  onOpenFullWorkspace: () -> Unit
) {
  val analytical = MaterialTheme.analyticalColors

  Card(
    modifier = Modifier
      .fillMaxWidth()
      .testTag("active_chamber_card_${experiment.id}"),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    shape = RoundedCornerShape(16.dp),
    border = androidx.compose.foundation.BorderStroke(1.5.dp, analytical.spectralCyan.copy(alpha = 0.6f))
  ) {
    Column(modifier = Modifier.padding(16.dp)) {
      // Header: Department, Status & Active Pulse
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Box(
            modifier = Modifier
              .clip(RoundedCornerShape(6.dp))
              .background(Teal500.copy(alpha = 0.2f))
              .border(1.dp, Teal500, RoundedCornerShape(6.dp))
              .padding(horizontal = 8.dp, vertical = 3.dp)
          ) {
            Text(
              text = experiment.departmentLabel.uppercase(),
              style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.Bold,
                fontSize = 10.sp,
                color = Teal500
              )
            )
          }
          Spacer(modifier = Modifier.width(8.dp))
          Text(
            text = "CHAMBER MONITOR #1",
            style = MaterialTheme.typography.labelSmall.copy(
              fontFamily = FontFamily.Monospace,
              fontWeight = FontWeight.Bold,
              color = analytical.spectralAmber
            )
          )
        }

        // Status badge
        StatusBadge(status = experiment.status)
      }

      Spacer(modifier = Modifier.height(10.dp))

      // Experiment Title & Balanced Chemical Equation
      Text(
        text = experiment.title,
        style = MaterialTheme.typography.titleLarge.copy(
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.onSurface
        )
      )

      Spacer(modifier = Modifier.height(4.dp))

      // Equation Banner with Mass Conservation
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .clip(RoundedCornerShape(8.dp))
          .background(analytical.digitalDisplayBg)
          .border(1.dp, analytical.cardBorder, RoundedCornerShape(8.dp))
          .padding(horizontal = 12.dp, vertical = 8.dp)
      ) {
        Column {
          Text(
            text = experiment.reaction.equationString,
            style = MaterialTheme.typography.titleMedium.copy(
              fontFamily = FontFamily.Monospace,
              fontWeight = FontWeight.Bold,
              color = analytical.spectralCyan
            )
          )
          Spacer(modifier = Modifier.height(2.dp))
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
              imageVector = Icons.Default.CheckCircle,
              contentDescription = null,
              tint = analytical.spectralEmerald,
              modifier = Modifier.size(12.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
              text = "Mass Conserved: ${String.format("%.2f", experiment.reaction.totalReactantStoichiometricMass)} g/mol ⇌ ${String.format("%.2f", experiment.reaction.totalProductStoichiometricMass)} g/mol",
              style = MaterialTheme.typography.labelSmall.copy(
                fontFamily = FontFamily.Monospace,
                fontSize = 9.sp,
                color = analytical.spectralEmerald
              )
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(10.dp))

      var chamberDisplayMode by remember(experiment.id) { mutableStateOf(ChamberDisplayMode.TELEMETRY) }

      // View Mode Toggle (Telemetry vs Molecular Bonding Canvas)
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .clip(RoundedCornerShape(8.dp))
          .background(analytical.digitalDisplayBg)
          .border(1.dp, analytical.cardBorder, RoundedCornerShape(8.dp))
          .padding(3.dp)
      ) {
        Box(
          modifier = Modifier
            .weight(1f)
            .clip(RoundedCornerShape(6.dp))
            .background(if (chamberDisplayMode == ChamberDisplayMode.TELEMETRY) MaterialTheme.colorScheme.primary else Color.Transparent)
            .clickable { chamberDisplayMode = ChamberDisplayMode.TELEMETRY }
            .padding(vertical = 8.dp)
            .testTag("chamber_mode_telemetry_button"),
          contentAlignment = Alignment.Center
        ) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
              imageVector = Icons.Default.Speed,
              contentDescription = null,
              tint = if (chamberDisplayMode == ChamberDisplayMode.TELEMETRY) Color.Black else analytical.spectralCyan,
              modifier = Modifier.size(14.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = "Telemetry & Extent",
              style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.Bold,
                color = if (chamberDisplayMode == ChamberDisplayMode.TELEMETRY) Color.Black else MaterialTheme.colorScheme.onSurface
              )
            )
          }
        }

        Box(
          modifier = Modifier
            .weight(1f)
            .clip(RoundedCornerShape(6.dp))
            .background(if (chamberDisplayMode == ChamberDisplayMode.MOLECULAR_BONDING) analytical.spectralEmerald else Color.Transparent)
            .clickable { chamberDisplayMode = ChamberDisplayMode.MOLECULAR_BONDING }
            .padding(vertical = 8.dp)
            .testTag("chamber_mode_bonding_button"),
          contentAlignment = Alignment.Center
        ) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
              imageVector = Icons.Default.Grain,
              contentDescription = null,
              tint = if (chamberDisplayMode == ChamberDisplayMode.MOLECULAR_BONDING) Color.Black else analytical.spectralEmerald,
              modifier = Modifier.size(14.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = "Molecular Bonding",
              style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.Bold,
                color = if (chamberDisplayMode == ChamberDisplayMode.MOLECULAR_BONDING) Color.Black else MaterialTheme.colorScheme.onSurface
              )
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(12.dp))

      if (chamberDisplayMode == ChamberDisplayMode.MOLECULAR_BONDING) {
        val mappedScenarioId = when (experiment.id) {
          "sim_haber_bosch" -> "haber_ammonia"
          "sim_methane_combust" -> "methane_bonding"
          "sim_calcium_carbonate" -> "co2_double_bonds"
          "sim_peroxide_decomp" -> "water_synthesis"
          "sim_neutralization" -> "water_synthesis"
          "sim_golden_rain" -> "nacl_ionic"
          else -> "haber_ammonia"
        }
        MolecularBondingVisualizer(
          modifier = Modifier.fillMaxWidth(),
          initialScenarioId = mappedScenarioId
        )
      } else {
        // State Progress Bar with Current Phase Description
        Column {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Text(
              text = "REACTION CONVERSION STATE",
            style = MaterialTheme.typography.labelSmall.copy(
              fontFamily = FontFamily.Monospace,
              fontWeight = FontWeight.Bold,
              fontSize = 10.sp,
              color = analytical.spectralCobalt
            )
          )
          Text(
            text = "Step ${experiment.currentStep}/${experiment.totalSteps} • ${String.format("%.1f", experiment.progressPercent)}%",
            style = MaterialTheme.typography.labelSmall.copy(
              fontFamily = FontFamily.Monospace,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.primary
            )
          )
        }
        Spacer(modifier = Modifier.height(4.dp))
        LinearProgressIndicator(
          progress = { (experiment.progressPercent / 100f).coerceIn(0f, 1f) },
          modifier = Modifier
            .fillMaxWidth()
            .height(8.dp)
            .clip(RoundedCornerShape(4.dp))
            .testTag("focused_chamber_progress_bar"),
          color = if (experiment.status == SimulationRunStatus.VOLATILE_ALERT) analytical.spectralCrimson else analytical.spectralEmerald,
          trackColor = MaterialTheme.colorScheme.surfaceVariant
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
          text = "Phase: ${experiment.currentPhaseDescription}",
          style = MaterialTheme.typography.bodySmall.copy(
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontSize = 11.sp
          )
        )
      }

      Spacer(modifier = Modifier.height(12.dp))

      // Digital Telemetry Gauges (Temperature, Pressure, Time, Yield)
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        ChamberTelemetryMetric(
          label = "TEMPERATURE",
          value = "${round(experiment.temperatureKelvin)} K (${round(experiment.temperatureKelvin - 273.15)} °C)",
          icon = Icons.Default.Thermostat,
          color = analytical.spectralAmber,
          modifier = Modifier.weight(1f)
        )
        ChamberTelemetryMetric(
          label = "PRESSURE",
          value = "${String.format("%.1f", experiment.pressureAtm)} atm",
          icon = Icons.Default.Speed,
          color = analytical.spectralCobalt,
          modifier = Modifier.weight(1f)
        )
        ChamberTelemetryMetric(
          label = "ELAPSED",
          value = "${String.format("%.1f", experiment.timeElapsedSeconds)}s",
          icon = Icons.Default.Science,
          color = analytical.spectralCyan,
          modifier = Modifier.weight(1f)
        )
      }

      // Safety Alert Banner (if present)
      if (experiment.activeAlert != null) {
        Spacer(modifier = Modifier.height(10.dp))
        Row(
          verticalAlignment = Alignment.CenterVertically,
          modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(analytical.spectralCrimson.copy(alpha = 0.15f))
            .border(1.dp, analytical.spectralCrimson, RoundedCornerShape(8.dp))
            .padding(8.dp)
        ) {
          Icon(
            imageVector = Icons.Default.Warning,
            contentDescription = null,
            tint = analytical.spectralCrimson,
            modifier = Modifier.size(16.dp)
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            text = experiment.activeAlert ?: "",
            style = MaterialTheme.typography.bodySmall.copy(
              color = analytical.spectralCrimson,
              fontWeight = FontWeight.Bold,
              fontSize = 11.sp
            )
          )
        }
      }

      Spacer(modifier = Modifier.height(12.dp))

      // Species Live Quantities & Progress Bars
      Text(
        text = "SPECIES QUANTITIES & EXTENT:",
        style = MaterialTheme.typography.labelSmall.copy(
          fontFamily = FontFamily.Monospace,
          fontWeight = FontWeight.Bold,
          fontSize = 10.sp,
          color = MaterialTheme.colorScheme.onSurface
        )
      )
      Spacer(modifier = Modifier.height(6.dp))

      experiment.currentMoles.forEach { (formula, moles) ->
        val isReactant = experiment.reaction.reactants.any { it.formula == formula }
        val barColor = if (isReactant) analytical.spectralCobalt else analytical.spectralEmerald
        val speciesObj = (experiment.reaction.reactants + experiment.reaction.products).find { it.formula == formula }
        val massGrams = speciesObj?.molesToGrams(moles) ?: 0.0

        Column(modifier = Modifier.padding(vertical = 2.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
          ) {
            Text(
              text = "${if (isReactant) "[Reactant]" else "[Product]"} $formula",
              style = MaterialTheme.typography.labelSmall.copy(
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                color = barColor
              )
            )
            Text(
              text = "${String.format("%.3f", moles)} mol | ${String.format("%.2f", massGrams)} g",
              style = MaterialTheme.typography.labelSmall.copy(
                fontFamily = FontFamily.Monospace,
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurface
              )
            )
          }
          Spacer(modifier = Modifier.height(2.dp))
          LinearProgressIndicator(
            progress = { (moles / 4.0).toFloat().coerceIn(0f, 1f) },
            modifier = Modifier
              .fillMaxWidth()
              .height(5.dp)
              .clip(RoundedCornerShape(2.5.dp)),
            color = barColor,
            trackColor = MaterialTheme.colorScheme.surfaceVariant
          )
        }
      }

      Spacer(modifier = Modifier.height(12.dp))

      // Temperature adjustment slider
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Text(
          text = "Chamber Thermal Control: ${round(experiment.temperatureKelvin)} K",
          style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium)
        )
        Text(
          text = "Arrhenius Shift",
          style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, color = analytical.spectralAmber)
        )
      }
      Slider(
        value = experiment.temperatureKelvin.toFloat(),
        onValueChange = { onTemperatureChange(it.toDouble()) },
        valueRange = 270f..850f,
        colors = SliderDefaults.colors(
          thumbColor = analytical.spectralAmber,
          activeTrackColor = analytical.spectralAmber
        ),
        modifier = Modifier.testTag("chamber_temperature_slider")
      )

      // Chamber Control Action Buttons
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
      ) {
        Button(
          onClick = onTogglePlayPause,
          colors = ButtonDefaults.buttonColors(
            containerColor = if (experiment.status == SimulationRunStatus.RUNNING) analytical.spectralAmber else analytical.spectralEmerald
          ),
          modifier = Modifier
            .weight(1.2f)
            .testTag("chamber_toggle_status_button")
        ) {
          Icon(
            imageVector = if (experiment.status == SimulationRunStatus.RUNNING) Icons.Default.Pause else Icons.Default.PlayArrow,
            contentDescription = null,
            tint = Color.Black,
            modifier = Modifier.size(16.dp)
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            text = if (experiment.status == SimulationRunStatus.RUNNING) "Pause" else "Run Sim",
            color = Color.Black,
            fontWeight = FontWeight.Bold
          )
        }

        OutlinedButton(
          onClick = onStep,
          modifier = Modifier
            .weight(1f)
            .testTag("chamber_step_button")
        ) {
          Icon(imageVector = Icons.Default.FastForward, contentDescription = null, modifier = Modifier.size(16.dp))
          Spacer(modifier = Modifier.width(4.dp))
          Text("Step +1s")
        }

        OutlinedButton(
          onClick = onOpenFullWorkspace,
          modifier = Modifier
            .weight(1.2f)
            .testTag("chamber_open_workspace_button")
        ) {
          Icon(imageVector = Icons.Default.Science, contentDescription = null, modifier = Modifier.size(16.dp))
          Spacer(modifier = Modifier.width(4.dp))
          Text("Open Lab")
        }
      }
      }
    }
  }
}

@Composable
private fun ChamberTelemetryMetric(
  label: String,
  value: String,
  icon: androidx.compose.ui.graphics.vector.ImageVector,
  color: Color,
  modifier: Modifier = Modifier
) {
  val analytical = MaterialTheme.analyticalColors
  Box(
    modifier = modifier
      .clip(RoundedCornerShape(8.dp))
      .background(analytical.digitalDisplayBg)
      .border(1.dp, color.copy(alpha = 0.3f), RoundedCornerShape(8.dp))
      .padding(8.dp)
  ) {
    Column {
      Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(imageVector = icon, contentDescription = null, tint = color, modifier = Modifier.size(12.dp))
        Spacer(modifier = Modifier.width(4.dp))
        Text(
          text = label,
          style = MaterialTheme.typography.labelSmall.copy(
            fontSize = 8.sp,
            fontWeight = FontWeight.Bold,
            color = color
          )
        )
      }
      Spacer(modifier = Modifier.height(2.dp))
      Text(
        text = value,
        style = MaterialTheme.typography.labelMedium.copy(
          fontFamily = FontFamily.Monospace,
          fontWeight = FontWeight.Bold,
          fontSize = 11.sp,
          color = analytical.digitalDisplayText
        ),
        maxLines = 1,
        overflow = TextOverflow.Ellipsis
      )
    }
  }
}

/**
 * Individual Ongoing Experiment Item Card in the active simulation list.
 * Features an prominent state progress bar, status chip, live key metrics,
 * and quick simulation step/pause controls.
 */
@Composable
private fun OngoingExperimentItemCard(
  experiment: OngoingExperimentSimulation,
  isSelected: Boolean,
  onSelect: () -> Unit,
  onToggleStatus: () -> Unit,
  onStep: () -> Unit,
  onReset: () -> Unit
) {
  val analytical = MaterialTheme.analyticalColors
  val animatedProgress by animateFloatAsState(
    targetValue = (experiment.progressPercent / 100f).coerceIn(0f, 1f),
    animationSpec = tween(300),
    label = "experiment_progress"
  )

  Card(
    modifier = Modifier
      .fillMaxWidth()
      .clickable { onSelect() }
      .testTag("ongoing_experiment_card_${experiment.id}"),
    colors = CardDefaults.cardColors(
      containerColor = if (isSelected)
        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
      else MaterialTheme.colorScheme.surface
    ),
    shape = RoundedCornerShape(12.dp),
    border = androidx.compose.foundation.BorderStroke(
      width = if (isSelected) 1.5.dp else 1.dp,
      color = if (isSelected) analytical.spectralCyan else analytical.cardBorder
    )
  ) {
    Column(modifier = Modifier.padding(14.dp)) {
      // Header: Department, Title & Status
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          modifier = Modifier.weight(1f)
        ) {
          Box(
            modifier = Modifier
              .clip(RoundedCornerShape(4.dp))
              .background(Teal500.copy(alpha = 0.15f))
              .padding(horizontal = 6.dp, vertical = 2.dp)
          ) {
            Text(
              text = experiment.departmentLabel.uppercase(),
              style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold,
                color = Teal500
              )
            )
          }
          Spacer(modifier = Modifier.width(8.dp))
          Text(
            text = experiment.title,
            style = MaterialTheme.typography.titleMedium.copy(
              fontWeight = FontWeight.Bold,
              fontSize = 14.sp,
              color = MaterialTheme.colorScheme.onSurface
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
          )
        }

        Spacer(modifier = Modifier.width(8.dp))
        StatusBadge(status = experiment.status)
      }

      Spacer(modifier = Modifier.height(6.dp))

      // Equation preview
      Text(
        text = experiment.reaction.equationString,
        style = MaterialTheme.typography.labelSmall.copy(
          fontFamily = FontFamily.Monospace,
          color = analytical.spectralCobalt,
          fontSize = 11.sp
        ),
        maxLines = 1,
        overflow = TextOverflow.Ellipsis
      )

      Spacer(modifier = Modifier.height(10.dp))

      // Current State Progress Bar Section (MANDATORY REQUIREMENT)
      Column(modifier = Modifier.fillMaxWidth()) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Text(
            text = "STATE PROGRESS (Step ${experiment.currentStep}/${experiment.totalSteps})",
            style = MaterialTheme.typography.labelSmall.copy(
              fontFamily = FontFamily.Monospace,
              fontSize = 9.sp,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.onSurfaceVariant
            )
          )
          Text(
            text = "${String.format("%.1f", experiment.progressPercent)}%",
            style = MaterialTheme.typography.labelSmall.copy(
              fontFamily = FontFamily.Monospace,
              fontWeight = FontWeight.Bold,
              fontSize = 11.sp,
              color = if (experiment.status == SimulationRunStatus.VOLATILE_ALERT) analytical.spectralCrimson else analytical.spectralEmerald
            )
          )
        }

        Spacer(modifier = Modifier.height(4.dp))

        // Styled State Progress Bar
        LinearProgressIndicator(
          progress = { animatedProgress },
          modifier = Modifier
            .fillMaxWidth()
            .height(7.dp)
            .clip(RoundedCornerShape(3.5.dp))
            .testTag("experiment_progress_bar_${experiment.id}"),
          color = when (experiment.status) {
            SimulationRunStatus.RUNNING -> analytical.spectralEmerald
            SimulationRunStatus.EQUILIBRIUM -> analytical.spectralCyan
            SimulationRunStatus.PAUSED -> Color(0xFF94A3B8)
            SimulationRunStatus.VOLATILE_ALERT -> analytical.spectralCrimson
            SimulationRunStatus.COMPLETED -> Teal500
          },
          trackColor = MaterialTheme.colorScheme.surfaceVariant
        )

        Spacer(modifier = Modifier.height(4.dp))

        // Phase description text
        Text(
          text = experiment.currentPhaseDescription,
          style = MaterialTheme.typography.bodySmall.copy(
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontSize = 11.sp
          ),
          maxLines = 1,
          overflow = TextOverflow.Ellipsis
        )
      }

      Spacer(modifier = Modifier.height(10.dp))

      // Bottom Metrics & Item Controls
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
          Text(
            text = "T: ${round(experiment.temperatureKelvin)} K",
            style = MaterialTheme.typography.labelSmall.copy(
              fontFamily = FontFamily.Monospace,
              fontSize = 10.sp,
              color = analytical.spectralAmber
            )
          )
          Text(
            text = "P: ${String.format("%.1f", experiment.pressureAtm)} atm",
            style = MaterialTheme.typography.labelSmall.copy(
              fontFamily = FontFamily.Monospace,
              fontSize = 10.sp,
              color = analytical.spectralCobalt
            )
          )
          Text(
            text = "Yield: ${String.format("%.1f", experiment.conversionYieldPercent)}%",
            style = MaterialTheme.typography.labelSmall.copy(
              fontFamily = FontFamily.Monospace,
              fontSize = 10.sp,
              color = analytical.spectralEmerald
            )
          )
        }

        // Action Buttons for this simulation
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
          IconButton(
            onClick = onToggleStatus,
            modifier = Modifier
              .size(28.dp)
              .testTag("item_toggle_status_button_${experiment.id}")
          ) {
            Icon(
              imageVector = if (experiment.status == SimulationRunStatus.RUNNING) Icons.Default.Pause else Icons.Default.PlayArrow,
              contentDescription = if (experiment.status == SimulationRunStatus.RUNNING) "Pause" else "Play",
              tint = if (experiment.status == SimulationRunStatus.RUNNING) analytical.spectralAmber else analytical.spectralEmerald,
              modifier = Modifier.size(16.dp)
            )
          }

          IconButton(
            onClick = onStep,
            modifier = Modifier
              .size(28.dp)
              .testTag("item_step_button_${experiment.id}")
          ) {
            Icon(
              imageVector = Icons.Default.FastForward,
              contentDescription = "Step +1s",
              tint = MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.size(16.dp)
            )
          }

          IconButton(
            onClick = onReset,
            modifier = Modifier
              .size(28.dp)
              .testTag("item_reset_button_${experiment.id}")
          ) {
            Icon(
              imageVector = Icons.Default.Refresh,
              contentDescription = "Reset",
              tint = MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.size(16.dp)
            )
          }
        }
      }
    }
  }
}

/**
 * High-contrast color-coded simulation status chip badge.
 */
@Composable
private fun StatusBadge(status: SimulationRunStatus) {
  val analytical = MaterialTheme.analyticalColors
  val (badgeBg, badgeBorder, badgeText) = when (status) {
    SimulationRunStatus.RUNNING -> Triple(
      analytical.spectralEmerald.copy(alpha = 0.2f),
      analytical.spectralEmerald,
      analytical.spectralEmerald
    )
    SimulationRunStatus.EQUILIBRIUM -> Triple(
      analytical.spectralCyan.copy(alpha = 0.2f),
      analytical.spectralCyan,
      analytical.spectralCyan
    )
    SimulationRunStatus.PAUSED -> Triple(
      Color(0xFF64748B).copy(alpha = 0.2f),
      Color(0xFF64748B),
      Color(0xFF94A3B8)
    )
    SimulationRunStatus.VOLATILE_ALERT -> Triple(
      analytical.spectralCrimson.copy(alpha = 0.2f),
      analytical.spectralCrimson,
      analytical.spectralCrimson
    )
    SimulationRunStatus.COMPLETED -> Triple(
      Teal500.copy(alpha = 0.2f),
      Teal500,
      Teal500
    )
  }

  Box(
    modifier = Modifier
      .clip(RoundedCornerShape(6.dp))
      .background(badgeBg)
      .border(1.dp, badgeBorder, RoundedCornerShape(6.dp))
      .padding(horizontal = 6.dp, vertical = 2.dp)
  ) {
    Text(
      text = status.displayName,
      style = MaterialTheme.typography.labelSmall.copy(
        fontFamily = FontFamily.Monospace,
        fontWeight = FontWeight.Bold,
        fontSize = 9.sp,
        color = badgeText
      )
    )
  }
}
