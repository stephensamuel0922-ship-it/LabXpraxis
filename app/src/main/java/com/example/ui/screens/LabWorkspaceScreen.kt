package com.example.ui.screens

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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.MilitaryTech
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.ChemicalsData
import com.example.data.ExperimentsData
import com.example.data.local.LabProgressStore
import com.example.data.model.Chemical
import com.example.data.model.Experiment
import com.example.data.model.VesselSpecies
import com.example.data.model.VesselState
import com.example.data.model.VesselType
import com.example.engine.PhEngine
import com.example.engine.ReactionEngine
import com.example.engine.ReactionResult
import com.example.engine.SafetyAlert
import com.example.engine.SafetyEngine
import com.example.engine.SafetySeverity
import com.example.engine.ThermoEngine
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.components.BunsenControlCard
import com.example.ui.components.ChemicalChip
import com.example.ui.components.DashboardTabsPanel
import com.example.ui.components.ExperimentGuideModal
import com.example.ui.components.ExperimentViewportContainer
import com.example.ui.components.FluidCanvas
import com.example.ui.components.InLabAiTutorFab
import com.example.ui.components.InLabAiTutorModal
import com.example.ui.components.LearnFromMitSection
import com.example.ui.components.MeasurementReadoutRow
import com.example.ui.components.MsdsDialog
import com.example.ui.components.PipetteDispenserCard
import com.example.ui.components.SafetyFirstChecklistModal
import com.example.ui.components.SafetyModal
import com.example.ui.components.SafetySavvyBadgePill
import com.example.ui.components.SceneSpec
import com.example.ui.components.StirrerControlCard
import com.example.ui.components.resolveScene
import com.example.ui.screens.tutor.LabSimulationContext
import com.example.ui.screens.tutor.TutorChatViewModel
import com.example.ui.theme.BorderLight
import com.example.ui.theme.Navy900
import com.example.ui.theme.Teal500
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LabWorkspaceScreen(
  experimentId: String,
  onNavigateBack: () -> Unit,
  onOpenTutorWithQuery: (String) -> Unit,
  onCloudProgressSync: ((experimentId: String, title: String, departmentId: String, completed: Boolean, score: Int, safetyChecklistCompleted: Boolean) -> Unit)? = null
) {
  val experiment: Experiment = remember(experimentId) {
    ExperimentsData.getById(experimentId) ?: ExperimentsData.all.first()
  }
  val context = LocalContext.current
  val completedIds by remember(context) {
    LabProgressStore.observeCompletedIds(context)
  }.collectAsStateWithLifecycle(initialValue = emptySet())
  val isLabCompleted = completedIds.contains(experiment.id)

  // Active Glassware Vessel State
  var vesselType by remember {
    mutableStateOf(
      if (experiment.title.contains("Titration", ignoreCase = true)) VesselType.CONICAL_FLASK
      else if (experiment.title.contains("Distillation", ignoreCase = true)) VesselType.ROUND_BOTTOM_FLASK
      else if (experiment.title.contains("Petri", ignoreCase = true) || experiment.title.contains("Streak", ignoreCase = true)) VesselType.PETRI_DISH
      else VesselType.BEAKER
    )
  }

  var vesselSpecies = remember { mutableStateListOf<VesselSpecies>() }
  var currentVolumeMl by remember { mutableDoubleStateOf(0.0) }
  var currentTempCelsius by remember { mutableDoubleStateOf(22.0) }
  var currentPh by remember { mutableDoubleStateOf(7.0) }
  var currentColor by remember { mutableStateOf(Color(0x2038BDF8)) }
  var hasPrecipitate by remember { mutableStateOf(false) }
  var precipitateColor by remember { mutableStateOf(Color.White) }
  var isEffervescing by remember { mutableStateOf(false) }
  var isBoiling by remember { mutableDoubleStateOf(0.0) }

  // Equipment states
  var bunsenActive by remember { mutableStateOf(false) }
  var bunsenPower by remember { mutableFloatStateOf(0.8f) }
  var isSafetyFlame by remember { mutableStateOf(false) }
  var stirrerActive by remember { mutableStateOf(false) }
  var stirrerRpm by remember { mutableIntStateOf(400) }
  var dispenseVolume by remember { mutableDoubleStateOf(10.0) }
  var selectedPipetteChemical by remember {
    mutableStateOf(ChemicalsData.getById("distilled_water") ?: ChemicalsData.list.first())
  }
  var reagentSearchQuery by remember { mutableStateOf("") }
  var showAllReagents by remember { mutableStateOf(false) }

  // Safety First Pre-Lab Gate State (Appears before experiment begins)
  var showSafetyChecklist by remember { mutableStateOf(true) }
  var hasCompletedSafetyChecklist by remember { mutableStateOf(false) }
  var safetyChecklistCheckedIds by remember { mutableStateOf(setOf<String>()) }

  // PPE states (initialized upon Safety First checklist completion)
  var ppeGoggles by remember { mutableStateOf(false) }
  var ppeGloves by remember { mutableStateOf(false) }
  var ppeCoat by remember { mutableStateOf(false) }

  // Reaction & Observations
  var activeReaction by remember { mutableStateOf<ReactionResult?>(null) }
  val observations = remember { mutableStateListOf<String>() }
  val completedStepIndices = remember { mutableStateListOf<Int>() }

  // Modals
  var showGuideModal by remember { mutableStateOf(false) }
  var selectedMsdsChemical by remember { mutableStateOf<Chemical?>(null) }
  var activeSafetyAlert by remember { mutableStateOf<SafetyAlert?>(null) }
  var safetySavvyBadgeAwarded by remember { mutableStateOf(false) }

  // In-Lab Firebase AI Tutor State
  var showInLabTutor by remember { mutableStateOf(false) }
  var pendingTutorQuery by remember { mutableStateOf<String?>(null) }
  val tutorViewModel: TutorChatViewModel = viewModel(key = "workspace_${experiment.id}")

  val liveSimulationContext = remember(
    experiment.id,
    vesselType,
    vesselSpecies.size,
    currentTempCelsius,
    currentPh,
    currentVolumeMl,
    bunsenActive,
    stirrerActive,
    hasPrecipitate,
    isEffervescing,
    activeReaction,
    completedStepIndices.size,
    observations.size
  ) {
    LabSimulationContext(
      experimentTitle = experiment.title,
      departmentName = experiment.departmentId.replaceFirstChar { it.uppercase() },
      vesselType = vesselType.displayName,
      reagentsInVessel = vesselSpecies.map { "${it.formula} (${String.format(Locale.US, "%.1f", it.volumeMl)} mL)" },
      temperatureCelsius = currentTempCelsius,
      ph = currentPh,
      volumeMl = currentVolumeMl,
      isHeating = bunsenActive,
      isStirring = stirrerActive,
      isBoiling = currentTempCelsius >= 99.0,
      hasPrecipitate = hasPrecipitate,
      isEffervescing = isEffervescing,
      activeReactionName = activeReaction?.reactionName,
      balancedEquation = activeReaction?.balancedEquation,
      netIonicEquation = activeReaction?.netIonicEquation,
      enthalpyDeltaH = activeReaction?.deltaH,
      currentStepText = experiment.steps.getOrNull(completedStepIndices.size)?.instruction,
      completedStepsCount = completedStepIndices.size,
      totalStepsCount = experiment.steps.size,
      recentObservations = observations.takeLast(4)
    )
  }

  LaunchedEffect(liveSimulationContext) {
    tutorViewModel.updateSimulationContext(liveSimulationContext)
  }

  // Time helper
  fun timeStamp(): String = SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date())

  fun matchesClause(clause: String): Boolean {
    val c = clause.trim().lowercase()
    val chemSet = vesselSpecies.map { it.chemicalId.lowercase() }.toSet()
    val volByChem = vesselSpecies.groupBy { it.chemicalId.lowercase() }.mapValues { (_, list) -> list.sumOf { it.volumeMl } }
    return when {
      c.contains("has_chemical(") -> {
        val target = c.substringAfter("has_chemical(").substringBefore(")").trim()
        chemSet.contains(target)
      }
      c.contains("volume(") && c.contains(">=") -> {
        val target = c.substringAfter("volume(").substringBefore(")").trim()
        val threshold = c.substringAfter(">=").trim().toDoubleOrNull() ?: 0.0
        (volByChem[target] ?: 0.0) >= threshold
      }
      c.contains("vessel == ") -> {
        val targetVessel = c.substringAfter("vessel == ").trim()
        vesselType.name.equals(targetVessel, ignoreCase = true)
      }
      c.contains("stirrer_active") -> stirrerActive
      c.contains("bunsen_active") || c.contains("flame") -> bunsenActive
      c.contains("ph >= ") -> {
        val threshold = c.substringAfter("ph >= ").trim().toDoubleOrNull() ?: 0.0
        currentPh >= threshold
      }
      c.contains("ph <= ") -> {
        val threshold = c.substringAfter("ph <= ").trim().toDoubleOrNull() ?: 14.0
        currentPh <= threshold
      }
      c == "vessel_ready" -> vesselSpecies.isNotEmpty() || currentVolumeMl > 0.0
      else -> false
    }
  }

  fun evaluateStepProgression(reactionTriggered: ReactionResult?) {
    val chemSet = vesselSpecies.map { it.chemicalId.lowercase() }.toSet()
    experiment.steps.forEachIndexed { idx, step ->
      if (completedStepIndices.contains(idx)) return@forEachIndexed
      val rule = step.autoCheckCriteria.lowercase()
      val action = step.expectedAction.lowercase()

      val ruleMatched = when {
        rule.contains("||") -> rule.split("||").any { matchesClause(it) }
        rule.contains("&&") -> rule.split("&&").all { matchesClause(it) }
        else -> matchesClause(rule)
      }

      val matched = ruleMatched || when {
        action.contains("heat") || action.contains("flame") || action.contains("boil") ->
          bunsenActive || currentTempCelsius >= 50.0
        action.contains("stir") || action.contains("mix") ->
          stirrerActive || chemSet.size >= 2
        reactionTriggered != null && idx == completedStepIndices.size -> true
        else -> false
      }
      if (matched) {
        completedStepIndices.add(idx)
      }
    }
    if (experiment.steps.isNotEmpty() && completedStepIndices.size >= experiment.steps.size && !isLabCompleted) {
      LabProgressStore.markCompleted(context, experiment.id)
      onCloudProgressSync?.invoke(
        experiment.id,
        experiment.title,
        experiment.departmentId,
        true,
        100,
        hasCompletedSafetyChecklist
      )
    }
  }

  // Core reaction re-evaluator
  fun reEvaluateVessel() {
    val totalVol = vesselSpecies.sumOf { it.volumeMl }
    currentVolumeMl = totalVol

    // Compute pH
    currentPh = PhEngine.calculatePh(vesselSpecies)

    // Evaluate Chemical Reactions
    val result = ReactionEngine.evaluateReactions(vesselSpecies, currentTempCelsius, bunsenActive)
    activeReaction = result

    if (result != null) {
      if (result.newPh != null) currentPh = result.newPh
      if (result.newColor != null) currentColor = result.newColor
      hasPrecipitate = result.precipitateFormed
      precipitateColor = result.precipitateColor
      isEffervescing = result.gasEvolved

      // Auto-log observation if not already logged
      if (!observations.any { it.contains(result.reactionName) }) {
        observations.add("${timeStamp()} - ${result.observationDescription}")
      }
    } else {
      hasPrecipitate = false
      isEffervescing = false
      if (vesselSpecies.isEmpty()) {
        currentColor = Color(0x2038BDF8)
      } else {
        currentColor = vesselSpecies.last().color
      }
    }

    evaluateStepProgression(result)
  }

  // Handle chemical addition
  fun addChemical(chemical: Chemical, volumeToAdd: Double) {
    // Safety check first!
    val existingIds = vesselSpecies.map { it.chemicalId }.toSet()
    val alert = SafetyEngine.checkAdditionSafety(
      addedChemicalId = chemical.id,
      existingChemicalIds = existingIds,
      hasActiveFlame = bunsenActive,
      ppeGloves = ppeGloves,
      ppeGoggles = ppeGoggles,
      ppeCoat = ppeCoat
    )

    if (alert != null) {
      activeSafetyAlert = alert
      if (alert.severity == SafetySeverity.BLOCKED) {
        // Block action!
        return
      }
    }

    // Add chemical
    val moles = chemical.concentrationMolar * (volumeToAdd / 1000.0)
    vesselSpecies.add(
      VesselSpecies(
        chemicalId = chemical.id,
        name = chemical.name,
        formula = chemical.formula,
        volumeMl = volumeToAdd,
        moles = moles,
        color = chemical.baseColor
      )
    )

    selectedPipetteChemical = chemical
    observations.add("${timeStamp()} - Added ${String.format("%.1f", volumeToAdd)} mL of ${chemical.formula}")
    reEvaluateVessel()
  }

  // Continuous physics ticker (Bunsen heating / cooling)
  LaunchedEffect(bunsenActive, bunsenPower) {
    while (true) {
      delay(300)
      currentTempCelsius = ThermoEngine.updateTemperature(
        currentTemp = currentTempCelsius,
        hasActiveFlame = bunsenActive,
        flamePower = bunsenPower,
        deltaTimeSeconds = 0.3
      )
      if (currentTempCelsius >= 99.5 && currentVolumeMl > 5.0) {
        if (!observations.any { it.contains("boiling") }) {
          observations.add("${timeStamp()} - Boiling point reached (100 °C). Steam vapor condensing on rim.")
        }
      }
    }
  }

  Scaffold(
    topBar = {
      TopAppBar(
        title = {
          Column {
            Text(
              text = experiment.title,
              style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = Color.White),
              maxLines = 1
            )
            Text(
              text = "SCIENTIA LAB • VIRTUAL BENCH",
              style = MaterialTheme.typography.labelSmall.copy(color = Teal500, fontSize = 10.sp)
            )
          }
        },
        navigationIcon = {
          IconButton(onClick = onNavigateBack) {
            Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
          }
        },
        actions = {
          // In-Lab AI Tutor button
          IconButton(
            onClick = { showInLabTutor = true },
            modifier = Modifier.testTag("toolbar_in_lab_tutor_button")
          ) {
            Icon(
              imageVector = Icons.Default.AutoAwesome,
              contentDescription = "In-Lab AI Tutor",
              tint = Teal500
            )
          }

          // Safety First Checklist button
          IconButton(
            onClick = { showSafetyChecklist = true },
            modifier = Modifier.testTag("toolbar_safety_checklist_button")
          ) {
            Icon(
              imageVector = Icons.Default.Security,
              contentDescription = "Safety First Checklist",
              tint = if (hasCompletedSafetyChecklist) Color(0xFF10B981) else Color(0xFFF59E0B)
            )
          }

          // Lab Manual Guide button
          Button(
            onClick = { showGuideModal = true },
            colors = ButtonDefaults.buttonColors(containerColor = Teal500, contentColor = Navy900),
            shape = RoundedCornerShape(8.dp),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 10.dp, vertical = 4.dp),
            modifier = Modifier.testTag("open_guide_modal_button")
          ) {
            Icon(imageVector = Icons.AutoMirrored.Filled.MenuBook, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text("Guide (${completedStepIndices.size}/${experiment.steps.size})", fontWeight = FontWeight.Bold, fontSize = 11.sp)
          }

          // Reset Bench button
          IconButton(
            onClick = {
              vesselSpecies.clear()
              currentVolumeMl = 0.0
              currentTempCelsius = 22.0
              currentPh = 7.0
              currentColor = Color(0x2038BDF8)
              hasPrecipitate = false
              isEffervescing = false
              activeReaction = null
              observations.add("${timeStamp()} - Bench cleared and glassware rinsed with deionized water.")
            },
            modifier = Modifier.testTag("reset_bench_button")
          ) {
            Icon(imageVector = Icons.Default.DeleteSweep, contentDescription = "Reset Bench", tint = Color.White)
          }
        },
        colors = TopAppBarDefaults.topAppBarColors(containerColor = Navy900)
      )
    },
    floatingActionButton = {
      if (hasCompletedSafetyChecklist) {
        InLabAiTutorFab(
          onClick = { showInLabTutor = true },
          hasActiveReaction = activeReaction != null
        )
      }
    }
  ) { padding ->
    Column(
      modifier = Modifier
        .fillMaxSize()
        .padding(padding)
        .verticalScroll(rememberScrollState())
        .background(Color(0xFFF1F5F9))
    ) {
      // 1. Glassware Selector Tray
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .background(Color.White)
          .padding(horizontal = 12.dp, vertical = 8.dp)
      ) {
        Text(
          text = "GLASSWARE SELECTION",
          style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, color = Color(0xFF64748B))
        )
        Spacer(modifier = Modifier.height(4.dp))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          items(VesselType.values()) { type ->
            val isSelected = vesselType == type
            Box(
              modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .background(if (isSelected) Navy900 else Color(0xFFF8FAFC))
                .border(1.dp, if (isSelected) Navy900 else BorderLight, RoundedCornerShape(8.dp))
                .clickable {
                  vesselType = type
                  evaluateStepProgression(activeReaction)
                }
                .padding(horizontal = 10.dp, vertical = 6.dp)
            ) {
              Text(
                text = type.displayName,
                style = MaterialTheme.typography.bodySmall.copy(
                  fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                  color = if (isSelected) Color.White else Color(0xFF334155),
                  fontSize = 11.sp
                )
              )
            }
          }
        }
      }

      // 2. Center Lab Bench with 2D Fluid Simulation Canvas / 3D View Toggle
      val baseResolvedScene = remember(experiment.id, experiment.title) {
        resolveScene(experiment.id, experiment.title)
      }
      val live3dScene = if (baseResolvedScene is SceneSpec.LabVessel) {
        SceneSpec.LabVessel(
          vesselLabel = vesselType.displayName,
          fillFraction = (currentVolumeMl / 250.0).toFloat().coerceIn(0f, 0.92f),
          liquidColor = currentColor,
          hasPrecipitate = hasPrecipitate,
          precipitateColor = precipitateColor,
          isEffervescing = isEffervescing,
          isHeating = bunsenActive,
          isStirring = stirrerActive
        )
      } else {
        baseResolvedScene
      }
      ExperimentViewportContainer(
        experimentId = experiment.id,
        title = experiment.title,
        sceneOverride = live3dScene,
        height = 300.dp
      ) {
        Box(modifier = Modifier.fillMaxSize()) {
          val currentVesselState = remember(
            vesselType, currentVolumeMl, currentTempCelsius, currentPh, currentColor,
            hasPrecipitate, isEffervescing, stirrerActive, stirrerRpm, bunsenActive
          ) {
            VesselState(
              id = "vessel-active",
              type = vesselType,
              label = vesselType.displayName,
              currentVolumeMl = currentVolumeMl,
              temperatureCelsius = currentTempCelsius,
              ph = currentPh,
              currentColor = currentColor,
              hasPrecipitate = hasPrecipitate,
              precipitateColor = precipitateColor,
              isEffervescing = isEffervescing,
              isBoiling = currentTempCelsius >= 99.0,
              magneticStirrerActive = stirrerActive,
              stirrerRpm = stirrerRpm,
              isUnderFlame = bunsenActive
            )
          }

          FluidCanvas(
            vessel = currentVesselState,
            flameActive = bunsenActive,
            flamePower = bunsenPower,
            isSafetyFlame = isSafetyFlame
          )

          // Safety Badge Floating Overlay if earned
          if (safetySavvyBadgeAwarded) {
            Box(
              modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(12.dp)
            ) {
              SafetySavvyBadgePill(
                onClick = { showSafetyChecklist = true }
              )
            }
          }
        }
      }

      // 3. Telemetry Readout LCD Bar
      Box(modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)) {
        MeasurementReadoutRow(
          temperature = currentTempCelsius,
          ph = currentPh,
          volume = currentVolumeMl
        )
      }

      // 4. Equipment Controls (Bunsen, Stirrer, Pipette)
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 12.dp, vertical = 4.dp)
      ) {
        BunsenControlCard(
          isActive = bunsenActive,
          onToggle = {
            bunsenActive = it
            evaluateStepProgression(activeReaction)
          },
          power = bunsenPower,
          onPowerChange = { bunsenPower = it },
          isSafetyFlame = isSafetyFlame,
          onSafetyToggle = { isSafetyFlame = it }
        )

        Spacer(modifier = Modifier.height(6.dp))

        StirrerControlCard(
          isActive = stirrerActive,
          onToggle = {
            stirrerActive = it
            evaluateStepProgression(activeReaction)
          },
          rpm = stirrerRpm,
          onRpmChange = { stirrerRpm = it }
        )

        Spacer(modifier = Modifier.height(6.dp))

        PipetteDispenserCard(
          volumeToDispense = dispenseVolume,
          onVolumeChange = { dispenseVolume = it },
          onDispense = { addChemical(selectedPipetteChemical, dispenseVolume) },
          onTitrateDrop = { addChemical(selectedPipetteChemical, 0.05) }
        )
      }

      // 5. Chemical Inventory Shelf (smart-sorted by experiment relevance + searchable + full 35 access)
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(12.dp)
          .background(Color.White, RoundedCornerShape(14.dp))
          .border(1.dp, BorderLight, RoundedCornerShape(14.dp))
          .padding(12.dp)
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
          modifier = Modifier.fillMaxWidth()
        ) {
          Text(
            text = "REAGENTS & INVENTORY (${ChemicalsData.list.size})",
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, color = Navy900)
          )
          Text(
            text = "Pipette: ${selectedPipetteChemical.formula} (${String.format("%.1f", dispenseVolume)} mL)",
            style = MaterialTheme.typography.bodySmall.copy(color = Color(0xFF64748B), fontSize = 11.sp)
          )
        }

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
          value = reagentSearchQuery,
          onValueChange = { reagentSearchQuery = it.take(40) },
          placeholder = { Text("Search all 35 reagents (e.g. phenol, KI, ethanol, HCl)...", fontSize = 12.sp) },
          leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = Color(0xFF64748B)) },
          trailingIcon = {
            if (reagentSearchQuery.isNotEmpty()) {
              IconButton(onClick = { reagentSearchQuery = "" }) {
                Icon(Icons.Default.Clear, contentDescription = "Clear", tint = Color(0xFF64748B))
              }
            }
          },
          singleLine = true,
          colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = Teal500,
            unfocusedBorderColor = BorderLight
          ),
          shape = RoundedCornerShape(10.dp),
          modifier = Modifier
            .fillMaxWidth()
            .testTag("workspace_reagent_search")
        )

        Spacer(modifier = Modifier.height(6.dp))

        val prioritizedChemicals = remember(experiment.id) {
          val expBlob = buildString {
            append(experiment.title).append(' ')
            append(experiment.aim).append(' ')
            append(experiment.theoryMarkdown).append(' ')
            append(experiment.chemicalEquations.joinToString(" ")).append(' ')
            append(experiment.steps.joinToString(" ") { "${it.instruction} ${it.autoCheckCriteria} ${it.expectedAction}" })
          }.lowercase()
          ChemicalsData.list.sortedByDescending { chem ->
            var score = 0
            if (expBlob.contains(chem.id.lowercase())) score += 5
            if (expBlob.contains(chem.formula.lowercase())) score += 4
            val firstWord = chem.name.substringBefore(" ").lowercase()
            if (firstWord.length >= 3 && expBlob.contains(firstWord)) score += 3
            if (chem.id == "distilled_water") score += 1
            score
          }
        }

        val displayedChemicals = remember(prioritizedChemicals, reagentSearchQuery, showAllReagents) {
          val q = reagentSearchQuery.trim().lowercase()
          if (q.isNotEmpty()) {
            prioritizedChemicals.filter {
              it.name.lowercase().contains(q) || it.formula.lowercase().contains(q) || it.id.lowercase().contains(q)
            }
          } else if (showAllReagents) {
            prioritizedChemicals
          } else {
            prioritizedChemicals.take(12)
          }
        }

        displayedChemicals.forEach { chem ->
          ChemicalChip(
            chemical = chem,
            onAdd = { addChemical(chem, dispenseVolume) },
            onOpenMsds = { selectedMsdsChemical = chem }
          )
        }

        if (reagentSearchQuery.isBlank()) {
          Spacer(modifier = Modifier.height(6.dp))
          OutlinedButton(
            onClick = { showAllReagents = !showAllReagents },
            shape = RoundedCornerShape(8.dp),
            modifier = Modifier
              .fillMaxWidth()
              .testTag("toggle_all_reagents_btn")
          ) {
            Text(
              text = if (showAllReagents) "Show Top 12 Recommended" else "Show All ${ChemicalsData.list.size} Reagents",
              fontSize = 12.sp,
              fontWeight = FontWeight.SemiBold,
              color = Navy900
            )
          }
        }
      }

      // 6. Bottom Measurement Dashboard (Equations, pH Spectrum, Field Notes, AI Tutor)
      Box(modifier = Modifier.padding(12.dp)) {
        DashboardTabsPanel(
          reactionResult = activeReaction,
          currentPh = currentPh,
          observations = observations,
          onAddNote = { note ->
            observations.add("${timeStamp()} - $note")
          },
          onAskTutor = { query ->
            pendingTutorQuery = query.ifBlank { null }
            showInLabTutor = true
          }
        )
      }

      // 6b. Lab Completion Toggle (LABLOCK progress sync)
      Box(modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)) {
        Button(
          onClick = {
            val nextCompleted = !isLabCompleted
            LabProgressStore.toggleCompleted(context, experiment.id)
            onCloudProgressSync?.invoke(
              experiment.id,
              experiment.title,
              experiment.departmentId,
              nextCompleted,
              if (nextCompleted) 100 else 0,
              hasCompletedSafetyChecklist
            )
          },
          colors = ButtonDefaults.buttonColors(
            containerColor = if (isLabCompleted) Color.White else Color(0xFF0EA5E9),
            contentColor = if (isLabCompleted) Color(0xFF166534) else Color.White
          ),
          border = if (isLabCompleted) androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF16A34A)) else null,
          shape = RoundedCornerShape(10.dp),
          modifier = Modifier
            .fillMaxWidth()
            .height(46.dp)
            .testTag("workspace_mark_complete_btn")
        ) {
          Text(
            text = if (isLabCompleted) "Completed ✓ (tap to undo)" else "Mark Lab as Complete",
            fontWeight = FontWeight.SemiBold,
            fontSize = 13.sp
          )
        }
      }

      // 7. Learn From MIT - Free Section inside Experiment Results
      Box(modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)) {
        LearnFromMitSection(
          experimentTitle = experiment.title,
          departmentName = experiment.departmentId
        )
      }

      Spacer(modifier = Modifier.height(24.dp))
    }
  }

  // Modals & Dialogs
  if (showGuideModal) {
    ExperimentGuideModal(
      experiment = experiment,
      completedStepIndices = completedStepIndices.toSet(),
      onToggleStep = { idx ->
        if (completedStepIndices.contains(idx)) {
          completedStepIndices.remove(idx)
        } else {
          completedStepIndices.add(idx)
        }
      },
      onDismiss = { showGuideModal = false }
    )
  }

  selectedMsdsChemical?.let { chem ->
    MsdsDialog(
      chemical = chem,
      onDismiss = { selectedMsdsChemical = null }
    )
  }

  activeSafetyAlert?.let { alert ->
    SafetyModal(
      alert = alert,
      onDismiss = { activeSafetyAlert = null },
      onAwardSafetySavvyBadge = {
        safetySavvyBadgeAwarded = true
        observations.add("${timeStamp()} - Earned 'Safety Savvy' Badge for identifying chemical hazard rationale.")
      }
    )
  }

  // Pre-Lab 'Safety First' Checklist Modal (Gated before experiment workspace access)
  if (showSafetyChecklist) {
    SafetyFirstChecklistModal(
      experimentTitle = experiment.title,
      departmentId = experiment.departmentId,
      initialCheckedIds = safetyChecklistCheckedIds,
      onDismiss = {
        if (hasCompletedSafetyChecklist) {
          showSafetyChecklist = false
        } else {
          onNavigateBack()
        }
      },
      onProceedToWorkspace = { checkedIds, badge ->
        safetyChecklistCheckedIds = checkedIds
        hasCompletedSafetyChecklist = true
        showSafetyChecklist = false
        safetySavvyBadgeAwarded = true
        ppeGoggles = true
        ppeGloves = true
        ppeCoat = true
        observations.add("${timeStamp()} - Pre-Lab Safety Verified: Essential PPE donned & safety rules confirmed. Awarded 'Safety Savvy' Badge.")
        onCloudProgressSync?.invoke(
          experiment.id,
          experiment.title,
          experiment.departmentId,
          isLabCompleted,
          if (isLabCompleted) 100 else 0,
          true
        )
      }
    )
  }

  // In-Lab Contextual Firebase AI Tutor Modal (keeps active simulation intact)
  if (showInLabTutor) {
    InLabAiTutorModal(
      viewModel = tutorViewModel,
      simulationContext = liveSimulationContext,
      initialQuery = pendingTutorQuery,
      onConsumeInitialQuery = { pendingTutorQuery = null },
      onLogInsightToNotes = { note ->
        observations.add("${timeStamp()} - $note")
      },
      onDismiss = { showInLabTutor = false }
    )
  }
}
