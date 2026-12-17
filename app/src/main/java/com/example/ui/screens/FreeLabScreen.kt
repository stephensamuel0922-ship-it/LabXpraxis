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
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ChemicalsData
import com.example.data.model.Chemical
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
import com.example.ui.components.ExperimentViewportContainer
import com.example.ui.components.FluidCanvas
import com.example.ui.components.InLabAiTutorFab
import com.example.ui.components.InLabAiTutorModal
import com.example.ui.components.InteractivePeriodicTable
import com.example.ui.components.MeasurementReadoutRow
import com.example.ui.components.MsdsDialog
import com.example.ui.components.PipetteDispenserCard
import com.example.ui.components.SafetyModal
import com.example.ui.components.SceneSpec
import com.example.ui.components.StirrerControlCard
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
fun FreeLabScreen(
  onNavigateBack: () -> Unit,
  onOpenTutorWithQuery: (String) -> Unit
) {
  var vesselType by remember { mutableStateOf(VesselType.CONICAL_FLASK) }
  val vesselSpecies = remember { mutableStateListOf<VesselSpecies>() }
  var currentVolumeMl by remember { mutableDoubleStateOf(0.0) }
  var currentTempCelsius by remember { mutableDoubleStateOf(22.0) }
  var currentPh by remember { mutableDoubleStateOf(7.0) }
  var currentColor by remember { mutableStateOf(Color(0x2038BDF8)) }
  var hasPrecipitate by remember { mutableStateOf(false) }
  var precipitateColor by remember { mutableStateOf(Color.White) }
  var isEffervescing by remember { mutableStateOf(false) }

  var bunsenActive by remember { mutableStateOf(false) }
  var bunsenPower by remember { mutableFloatStateOf(0.8f) }
  var isSafetyFlame by remember { mutableStateOf(false) }
  var stirrerActive by remember { mutableStateOf(false) }
  var stirrerRpm by remember { mutableIntStateOf(400) }
  var dispenseVolume by remember { mutableDoubleStateOf(10.0) }
  var selectedPipetteChemical by remember {
    mutableStateOf(ChemicalsData.getById("distilled_water") ?: ChemicalsData.list.first())
  }

  var activeReaction by remember { mutableStateOf<ReactionResult?>(null) }
  val observations = remember { mutableStateListOf<String>() }
  var selectedMsdsChemical by remember { mutableStateOf<Chemical?>(null) }
  var activeSafetyAlert by remember { mutableStateOf<SafetyAlert?>(null) }
  var showPeriodicTableDialog by remember { mutableStateOf(false) }

  // In-Lab Firebase AI Tutor State
  var showInLabTutor by remember { mutableStateOf(false) }
  var pendingTutorQuery by remember { mutableStateOf<String?>(null) }
  val tutorViewModel: TutorChatViewModel = viewModel(key = "freelab_sandbox")

  val liveSimulationContext = remember(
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
    observations.size
  ) {
    LabSimulationContext(
      experimentTitle = "Free Lab Discovery Sandbox",
      departmentName = "Chemistry",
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
      recentObservations = observations.takeLast(4)
    )
  }

  LaunchedEffect(liveSimulationContext) {
    tutorViewModel.updateSimulationContext(liveSimulationContext)
  }

  fun timeStamp(): String = SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date())

  fun reEvaluateVessel() {
    val totalVol = vesselSpecies.sumOf { it.volumeMl }
    currentVolumeMl = totalVol
    currentPh = PhEngine.calculatePh(vesselSpecies)
    val result = ReactionEngine.evaluateReactions(vesselSpecies, currentTempCelsius, bunsenActive)
    activeReaction = result

    if (result != null) {
      if (result.newPh != null) currentPh = result.newPh
      if (result.newColor != null) currentColor = result.newColor
      hasPrecipitate = result.precipitateFormed
      precipitateColor = result.precipitateColor
      isEffervescing = result.gasEvolved
      if (!observations.any { it.contains(result.reactionName) }) {
        observations.add("${timeStamp()} - ${result.observationDescription}")
      }
    } else {
      hasPrecipitate = false
      isEffervescing = false
      currentColor = if (vesselSpecies.isEmpty()) Color(0x2038BDF8) else vesselSpecies.last().color
    }
  }

  fun addChemical(chemical: Chemical, volumeToAdd: Double) {
    val existingIds = vesselSpecies.map { it.chemicalId }.toSet()
    val alert = SafetyEngine.checkAdditionSafety(
      addedChemicalId = chemical.id,
      existingChemicalIds = existingIds,
      hasActiveFlame = bunsenActive,
      ppeGloves = true,
      ppeGoggles = true,
      ppeCoat = true
    )

    if (alert != null) {
      activeSafetyAlert = alert
      if (alert.severity == SafetySeverity.BLOCKED) return
    }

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
    observations.add("${timeStamp()} - Added ${String.format("%.1f", volumeToAdd)} mL/g of ${chemical.formula} (${chemical.name})")
    reEvaluateVessel()
  }

  LaunchedEffect(bunsenActive, bunsenPower) {
    while (true) {
      delay(300)
      currentTempCelsius = ThermoEngine.updateTemperature(
        currentTemp = currentTempCelsius,
        hasActiveFlame = bunsenActive,
        flamePower = bunsenPower,
        deltaTimeSeconds = 0.3
      )
    }
  }

  Scaffold(
    topBar = {
      TopAppBar(
        title = {
          Column {
            Text(
              text = "Free Lab Sandbox",
              style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = Color.White)
            )
            Text(
              text = "ALL 35 REAGENTS & GLASSWARE UNRESTRICTED",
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
          IconButton(
            onClick = { showInLabTutor = true },
            modifier = Modifier.testTag("free_lab_tutor_button")
          ) {
            Icon(imageVector = Icons.Default.AutoAwesome, contentDescription = "In-Lab AI Tutor", tint = Teal500)
          }

          IconButton(
            onClick = { showPeriodicTableDialog = true },
            modifier = Modifier.testTag("open_periodic_table_button")
          ) {
            Icon(imageVector = Icons.Default.GridView, contentDescription = "Periodic Table", tint = Teal500)
          }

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
              observations.add("${timeStamp()} - Sandbox bench reset.")
            },
            modifier = Modifier.testTag("free_lab_reset")
          ) {
            Icon(imageVector = Icons.Default.DeleteSweep, contentDescription = "Reset", tint = Color.White)
          }
        },
        colors = TopAppBarDefaults.topAppBarColors(containerColor = Navy900)
      )
    },
    floatingActionButton = {
      InLabAiTutorFab(
        onClick = { showInLabTutor = true },
        hasActiveReaction = activeReaction != null
      )
    }
  ) { padding ->
    Column(
      modifier = Modifier
        .fillMaxSize()
        .padding(padding)
        .verticalScroll(rememberScrollState())
        .background(Color(0xFFF1F5F9))
    ) {
      // Sandbox Experiment Ideas Carousel
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .background(Color(0xFFEFF6FF))
          .padding(horizontal = 12.dp, vertical = 8.dp)
      ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(imageVector = Icons.Default.Lightbulb, contentDescription = null, tint = Color(0xFF2563EB), modifier = Modifier.size(16.dp))
          Spacer(modifier = Modifier.width(6.dp))
          Text(text = "Try these discovery experiments in Free Lab:", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, color = Color(0xFF1E40AF)))
        }
        Spacer(modifier = Modifier.height(4.dp))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          item {
            Box(
              modifier = Modifier
                .background(Color.White, RoundedCornerShape(8.dp))
                .border(1.dp, BorderLight, RoundedCornerShape(8.dp))
                .clickable {
                  ChemicalsData.getById("fecl3")?.let { addChemical(it, 10.0) }
                  ChemicalsData.getById("kscn")?.let { addChemical(it, 10.0) }
                }
                .padding(horizontal = 10.dp, vertical = 6.dp)
            ) {
              Text("Blood-Red Complex (FeCl3 + KSCN)", fontSize = 11.sp, color = Navy900, fontWeight = FontWeight.Medium)
            }
          }
          item {
            Box(
              modifier = Modifier
                .background(Color.White, RoundedCornerShape(8.dp))
                .border(1.dp, BorderLight, RoundedCornerShape(8.dp))
                .clickable {
                  ChemicalsData.getById("pbno3_2")?.let { addChemical(it, 10.0) }
                  ChemicalsData.getById("ki")?.let { addChemical(it, 10.0) }
                }
                .padding(horizontal = 10.dp, vertical = 6.dp)
            ) {
              Text("Golden Rain (Pb(NO3)2 + KI)", fontSize = 11.sp, color = Navy900, fontWeight = FontWeight.Medium)
            }
          }
          item {
            Box(
              modifier = Modifier
                .background(Color.White, RoundedCornerShape(8.dp))
                .border(1.dp, BorderLight, RoundedCornerShape(8.dp))
                .clickable {
                  ChemicalsData.getById("caco3")?.let { addChemical(it, 5.0) }
                  ChemicalsData.getById("hcl")?.let { addChemical(it, 20.0) }
                }
                .padding(horizontal = 10.dp, vertical = 6.dp)
            ) {
              Text("CO2 Effervescence (CaCO3 + HCl)", fontSize = 11.sp, color = Navy900, fontWeight = FontWeight.Medium)
            }
          }
        }
      }

      // Glassware selection
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .background(Color.White)
          .padding(horizontal = 12.dp, vertical = 6.dp)
      ) {
        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          items(VesselType.values()) { type ->
            val isSelected = vesselType == type
            Box(
              modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .background(if (isSelected) Navy900 else Color(0xFFF8FAFC))
                .border(1.dp, if (isSelected) Navy900 else BorderLight, RoundedCornerShape(8.dp))
                .clickable { vesselType = type }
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

      // Fluid Canvas / 3D View Toggle
      ExperimentViewportContainer(
        experimentId = "free-lab-sandbox",
        title = "Free Lab Discovery Sandbox",
        sceneOverride = SceneSpec.LabVessel(
          vesselLabel = vesselType.displayName,
          fillFraction = (currentVolumeMl / 250.0).toFloat().coerceIn(0f, 0.92f),
          liquidColor = currentColor,
          hasPrecipitate = hasPrecipitate,
          precipitateColor = precipitateColor,
          isEffervescing = isEffervescing,
          isHeating = bunsenActive,
          isStirring = stirrerActive
        ),
        height = 300.dp
      ) {
        Box(modifier = Modifier.fillMaxSize()) {
          val currentVesselState = remember(
            vesselType, currentVolumeMl, currentTempCelsius, currentPh, currentColor,
            hasPrecipitate, isEffervescing, stirrerActive, stirrerRpm, bunsenActive
          ) {
            VesselState(
              id = "free-lab-vessel",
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
        }
      }

      // Telemetry row
      Box(modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)) {
        MeasurementReadoutRow(
          temperature = currentTempCelsius,
          ph = currentPh,
          volume = currentVolumeMl
        )
      }

      // Equipment
      Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)) {
        BunsenControlCard(
          isActive = bunsenActive,
          onToggle = { bunsenActive = it },
          power = bunsenPower,
          onPowerChange = { bunsenPower = it },
          isSafetyFlame = isSafetyFlame,
          onSafetyToggle = { isSafetyFlame = it }
        )
        Spacer(modifier = Modifier.height(6.dp))
        StirrerControlCard(
          isActive = stirrerActive,
          onToggle = { stirrerActive = it },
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

      // Chemical inventory (All 35 Reagents + Periodic Table Elements)
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(12.dp)
          .background(Color.White, RoundedCornerShape(14.dp))
          .border(1.dp, BorderLight, RoundedCornerShape(14.dp))
          .padding(12.dp)
      ) {
        // Interactive Periodic Table Banner Card
        Card(
          colors = CardDefaults.cardColors(containerColor = Navy900),
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier
            .fillMaxWidth()
            .clickable { showPeriodicTableDialog = true }
            .testTag("open_periodic_table_card_button")
        ) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              modifier = Modifier.weight(1f)
            ) {
              Box(
                modifier = Modifier
                  .size(36.dp)
                  .background(Teal500.copy(alpha = 0.2f), CircleShape),
                contentAlignment = Alignment.Center
              ) {
                Icon(imageVector = Icons.Default.GridView, contentDescription = null, tint = Teal500, modifier = Modifier.size(20.dp))
              }
              Spacer(modifier = Modifier.width(10.dp))
              Column {
                Text(
                  text = "PERIODIC TABLE OF ELEMENTS",
                  style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, color = Teal500, fontSize = 9.5.sp)
                )
                Text(
                  text = "Select Elemental Ingredients",
                  style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, color = Color.White)
                )
                Text(
                  text = "Inspect atomic parameters, oxidation states, and dispense pure elements",
                  style = MaterialTheme.typography.bodySmall.copy(color = Color(0xFF94A3B8), fontSize = 10.sp)
                )
              }
            }

            Surface(
              color = Teal500,
              shape = RoundedCornerShape(8.dp)
            ) {
              Text(
                text = "Open Table",
                color = Navy900,
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
              )
            }
          }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Text(
          text = "ALL 35 STANDARD REAGENTS & SOLVENTS",
          style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, color = Navy900)
        )
        Spacer(modifier = Modifier.height(6.dp))
        ChemicalsData.list.forEach { chem ->
          ChemicalChip(
            chemical = chem,
            onAdd = { addChemical(chem, dispenseVolume) },
            onOpenMsds = { selectedMsdsChemical = chem }
          )
        }
      }

      // Dashboard
      Box(modifier = Modifier.padding(12.dp)) {
        DashboardTabsPanel(
          reactionResult = activeReaction,
          currentPh = currentPh,
          observations = observations,
          onAddNote = { observations.add("${timeStamp()} - $it") },
          onAskTutor = { query ->
            pendingTutorQuery = query.ifBlank { null }
            showInLabTutor = true
          }
        )
      }

      Spacer(modifier = Modifier.height(24.dp))
    }
  }

  // Periodic Table Elements Selector Modal Dialog
  if (showPeriodicTableDialog) {
    Dialog(
      onDismissRequest = { showPeriodicTableDialog = false },
      properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
      Box(
        modifier = Modifier
          .fillMaxSize()
          .padding(top = 28.dp)
      ) {
        InteractivePeriodicTable(
          modifier = Modifier.fillMaxSize(),
          onSelectElementForExperiment = { chem, dose ->
            addChemical(chem, dose)
            showPeriodicTableDialog = false
          },
          onDismiss = { showPeriodicTableDialog = false }
        )
      }
    }
  }

  selectedMsdsChemical?.let { chem ->
    MsdsDialog(chemical = chem, onDismiss = { selectedMsdsChemical = null })
  }

  activeSafetyAlert?.let { alert ->
    SafetyModal(alert = alert, onDismiss = { activeSafetyAlert = null }, onAwardSafetySavvyBadge = {})
  }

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
