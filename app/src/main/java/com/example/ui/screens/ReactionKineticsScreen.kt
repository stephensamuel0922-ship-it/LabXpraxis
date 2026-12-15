package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Timeline
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.clickable
import androidx.compose.ui.draw.clip
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.LaunchedEffect
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.components.ChemicalReactionSimulatorView
import com.example.ui.components.ChemistrySimulationUI
import com.example.ui.components.ExperimentVisualizer
import com.example.ui.components.GenericChemistrySimulationView
import com.example.ui.components.InLabAiTutorFab
import com.example.ui.components.InLabAiTutorModal
import com.example.ui.components.LaboratoryBoard
import com.example.ui.components.MolecularBondingVisualizer
import com.example.ui.components.ReactionKineticsVisualizer
import com.example.ui.components.ScienceLabAnalyticalPaletteLegend
import com.example.ui.components.ScienceLabThemeQuickToggle
import com.example.ui.components.ScienceLabThemeSelectorRow
import com.example.ui.components.SimulationNotesDialog
import com.example.ui.screens.tutor.LabSimulationContext
import com.example.ui.screens.tutor.TutorChatViewModel
import com.example.ui.theme.BorderLight
import com.example.ui.theme.Navy900
import com.example.ui.theme.Teal500

enum class KineticsScreenMode {
  CHEMISTRY_SIMULATION,
  GENERIC_SIMULATION,
  MOLECULAR_BONDING,
  LABORATORY_BOARD,
  EXPERIMENT_VISUALIZER,
  COLLISION_CHAMBER,
  MOLECULAR_SIMULATOR
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReactionKineticsScreen(
  onNavigateBack: () -> Unit
) {
  var selectedMode by remember { mutableStateOf(KineticsScreenMode.CHEMISTRY_SIMULATION) }
  var showNotebookDialog by remember { mutableStateOf(false) }
  var showInLabTutor by remember { mutableStateOf(false) }
  val tutorViewModel: TutorChatViewModel = viewModel(key = "kinetics_lab_tutor")

  val kineticsContext = remember(selectedMode) {
    val (modeTitle, telemetry) = when (selectedMode) {
      KineticsScreenMode.CHEMISTRY_SIMULATION -> "Interactive Chemistry Simulation (Arrhenius & Equilibrium)" to mapOf(
        "Simulation Mode" to "Real-Time Sliders",
        "Laws" to "Arrhenius, Le Chatelier, Boyle's Law"
      )
      KineticsScreenMode.GENERIC_SIMULATION -> "Generic Chemistry Chamber Simulation" to mapOf(
        "Reaction" to "Haber-Bosch / Kinetics Adapter",
        "Parameters" to "Thermodynamics, Physical Chamber, Kinetics"
      )
      KineticsScreenMode.MOLECULAR_BONDING -> "Canvas Molecular Bonding & Orbital Overlap" to mapOf(
        "Phenomena" to "Covalent sharing & ionic electron transfer",
        "Metrics" to "Bond order, vibrational harmonic energy"
      )
      KineticsScreenMode.LABORATORY_BOARD -> "Laboratory Parameter Control Board" to mapOf(
        "Focus" to "Temperature, Pressure & Catalyst Ea lowering"
      )
      KineticsScreenMode.EXPERIMENT_VISUALIZER -> "Experiment Reaction Outcomes & Energy Profile" to mapOf(
        "Visual" to "Maxwell-Boltzmann & Activation Energy Curve"
      )
      KineticsScreenMode.COLLISION_CHAMBER -> "Collision Theory & Activation Energy Chamber" to mapOf(
        "Rate Law" to "r = k[A][B], k = A·exp(-Ea/RT)"
      )
      KineticsScreenMode.MOLECULAR_SIMULATOR -> "Stoichiometry, Molar Mass & Reaction Planner" to mapOf(
        "Focus" to "IUPAC Molecular Weight, Mass Ratios & Limiting Reagent"
      )
    }
    LabSimulationContext(
      experimentTitle = modeTitle,
      departmentName = "Chemistry",
      vesselType = "Interactive Kinetics & Thermodynamics Simulator",
      extraTelemetry = telemetry
    )
  }

  LaunchedEffect(kineticsContext) {
    tutorViewModel.updateSimulationContext(kineticsContext)
  }

  Scaffold(
    topBar = {
      TopAppBar(
        title = {
          Column {
            Text(
              text = "Chemical Reaction Kinetics",
              style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = Color.White)
            )
            Text(
              text = "Collision Theory, Arrhenius & Parameter Control",
              style = MaterialTheme.typography.bodySmall.copy(color = Teal500, fontSize = 10.sp)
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
            modifier = Modifier.testTag("kinetics_topbar_tutor_button")
          ) {
            Icon(
              imageVector = Icons.Default.AutoAwesome,
              contentDescription = "In-Lab AI Tutor",
              tint = Teal500
            )
          }
          ScienceLabThemeQuickToggle()
          IconButton(
            onClick = { showNotebookDialog = true },
            modifier = Modifier.testTag("kinetics_topbar_notebook_button")
          ) {
            Icon(
              imageVector = Icons.Default.EditNote,
              contentDescription = "Lab Notebook",
              tint = Teal500
            )
          }
        },
        colors = TopAppBarDefaults.topAppBarColors(containerColor = Navy900)
      )
    },
    floatingActionButton = {
      InLabAiTutorFab(
        onClick = { showInLabTutor = true }
      )
    }
  ) { padding ->
    Column(
      modifier = Modifier
        .fillMaxSize()
        .padding(padding)
        .verticalScroll(rememberScrollState())
        .background(MaterialTheme.colorScheme.background)
        .padding(14.dp)
        .testTag("reaction_kinetics_screen")
    ) {
      // High-Contrast Science Lab Theme Mode Selector
      ScienceLabThemeSelectorRow(modifier = Modifier.padding(bottom = 10.dp))

      // Analytical Spectral Palette Legend
      ScienceLabAnalyticalPaletteLegend(modifier = Modifier.padding(bottom = 12.dp))

      // Screen View Mode Switcher (Horizontally scrollable for touch ergonomics)
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .clip(RoundedCornerShape(10.dp))
          .background(Color(0xFFE2E8F0))
          .horizontalScroll(rememberScrollState())
          .padding(3.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
      ) {
        listOf(
          KineticsScreenMode.CHEMISTRY_SIMULATION to ("Simulation UI" to "switch_to_chem_sim_button"),
          KineticsScreenMode.GENERIC_SIMULATION to ("Generic Sim View" to "switch_to_generic_sim_button"),
          KineticsScreenMode.MOLECULAR_BONDING to ("Bonding Canvas" to "switch_to_bonding_canvas_button"),
          KineticsScreenMode.LABORATORY_BOARD to ("Lab Board" to "switch_to_laboratory_board_button"),
          KineticsScreenMode.EXPERIMENT_VISUALIZER to ("Visualizer" to "switch_to_visualizer_button"),
          KineticsScreenMode.COLLISION_CHAMBER to ("Collision" to "switch_to_collision_chamber_button"),
          KineticsScreenMode.MOLECULAR_SIMULATOR to ("Stoichiometry & Lab" to "switch_to_molecular_sim_button")
        ).forEach { (mode, meta) ->
          val (label, testTagId) = meta
          val isSelected = selectedMode == mode
          Box(
            modifier = Modifier
              .clip(RoundedCornerShape(8.dp))
              .background(if (isSelected) Navy900 else Color.Transparent)
              .clickable { selectedMode = mode }
              .padding(horizontal = 14.dp, vertical = 8.dp)
              .testTag(testTagId),
            contentAlignment = Alignment.Center
          ) {
            Text(
              text = label,
              style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.Bold,
                color = if (isSelected) Color.White else Navy900,
                fontSize = 11.sp
              )
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(12.dp))

      // Pedagogical Context Card
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .background(Color(0xFFF0FDF4), RoundedCornerShape(12.dp))
          .border(1.dp, Color(0xFFBBF7D0), RoundedCornerShape(12.dp))
          .padding(12.dp)
      ) {
        Row(verticalAlignment = Alignment.Top) {
          Icon(
            imageVector = Icons.Default.Info,
            contentDescription = null,
            tint = Color(0xFF16A34A),
            modifier = Modifier.size(20.dp)
          )
          Spacer(modifier = Modifier.width(8.dp))
          Column {
            Text(
              text = when (selectedMode) {
                KineticsScreenMode.CHEMISTRY_SIMULATION -> "Interactive Chemistry Simulation: Real-Time Sliders"
                KineticsScreenMode.GENERIC_SIMULATION -> "Generic Simulation View: Real-Time Adjustments & Dynamic State Canvas"
                KineticsScreenMode.MOLECULAR_BONDING -> "Canvas Molecular Bonding Animation: Valence Electron Overlap & Bonds"
                KineticsScreenMode.LABORATORY_BOARD -> "Reaction Parameter Control: Temperature, Pressure & Catalysis"
                KineticsScreenMode.EXPERIMENT_VISUALIZER -> "Canvas Reaction Outcomes: Live Chamber, Energy Coordinates & Kinetics"
                KineticsScreenMode.COLLISION_CHAMBER -> "Interactive Collision Theory & Arrhenius Equation"
                KineticsScreenMode.MOLECULAR_SIMULATOR -> "Stoichiometry & Lab Planner: Molecular Masses & Ratio Suggestions"
              },
              style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = Color(0xFF14532D), fontSize = 13.sp)
            )
            Text(
              text = when (selectedMode) {
                KineticsScreenMode.CHEMISTRY_SIMULATION -> "Adjust real-time temperature and pressure sliders to witness immediate Arrhenius velocity acceleration, Le Chatelier equilibrium shifts, and Boyle's law piston compression."
                KineticsScreenMode.GENERIC_SIMULATION -> "Universal chemistry simulation interface with categorized real-time parameter controls (Thermodynamics, Physical Chamber, Kinetics, Reagents) and Canvas state visualization (fluid wave meniscus, precipitate sediment, bubble physics, mantle glow, piston compression)."
                KineticsScreenMode.MOLECULAR_BONDING -> "Observe dynamic covalent sharing (single, double, triple bonds) and ionic electron transfer rendered on Compose Canvas with continuous orbital animation, harmonic bond vibrations, and potential energy coordinate synchronization."
                KineticsScreenMode.LABORATORY_BOARD -> "Use the interactive sliders and synchronized inputs on the Laboratory Board to adjust thermodynamic and kinetic variables, lowering activation barriers and analyzing Le Chatelier equilibrium yields."
                KineticsScreenMode.EXPERIMENT_VISUALIZER -> "Observe real-time chemical reaction outcomes rendered via Compose Canvas, including piston compression, thermal jacket glow, bubble effervescence, Maxwell-Boltzmann velocity distributions, and activation energy profiles."
                KineticsScreenMode.COLLISION_CHAMBER -> "Adjust temperature and concentrations below to observe how molecular velocities, collision frequencies, and the fraction of collisions exceeding the activation energy barrier (E ≥ Ea) dictate the reaction rate r = k[A][B]."
                KineticsScreenMode.MOLECULAR_SIMULATOR -> "Calculate IUPAC molecular weights, analyze elemental mass fractions, suggest exact stoichiometric molar and mass ratios for bench experiments, and simulate chemical reactions with mass conservation."
              },
              style = MaterialTheme.typography.bodySmall.copy(color = Color(0xFF166534), fontSize = 11.sp, lineHeight = 16.sp)
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(14.dp))

      // Render Active Component
      when (selectedMode) {
        KineticsScreenMode.CHEMISTRY_SIMULATION -> {
          ChemistrySimulationUI(
            onOpenNotebook = { showNotebookDialog = true }
          )
        }
        KineticsScreenMode.GENERIC_SIMULATION -> {
          GenericChemistrySimulationView()
        }
        KineticsScreenMode.MOLECULAR_BONDING -> {
          MolecularBondingVisualizer(
            modifier = Modifier.fillMaxWidth()
          )
        }
        KineticsScreenMode.LABORATORY_BOARD -> {
          LaboratoryBoard()
        }
        KineticsScreenMode.EXPERIMENT_VISUALIZER -> {
          ExperimentVisualizer()
        }
        KineticsScreenMode.COLLISION_CHAMBER -> {
          ReactionKineticsVisualizer()
        }
        KineticsScreenMode.MOLECULAR_SIMULATOR -> {
          ChemicalReactionSimulatorView()
        }
      }

      Spacer(modifier = Modifier.height(14.dp))

      // Scientific Theory Summary Card
      Card(
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = androidx.compose.foundation.BorderStroke(1.dp, BorderLight),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth()
      ) {
        Column(modifier = Modifier.padding(16.dp)) {
          Text(
            text = "KEY KINETIC PRINCIPLES",
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, color = Teal500)
          )
          Spacer(modifier = Modifier.height(6.dp))
          Text(
            text = "1. Temperature Effect (Arrhenius)",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = Navy900, fontSize = 13.sp)
          )
          Text(
            text = "As temperature T increases, molecules acquire higher kinetic energy (v ∝ √T). The Maxwell-Boltzmann distribution shifts to the right, exponentially increasing the fraction of collisions with E ≥ Ea.",
            style = MaterialTheme.typography.bodySmall.copy(color = Color(0xFF475569), fontSize = 11.sp)
          )

          Spacer(modifier = Modifier.height(8.dp))

          Text(
            text = "2. Concentration Effect (Collision Frequency)",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = Navy900, fontSize = 13.sp)
          )
          Text(
            text = "Increasing reactant concentrations [A] and [B] packs more particles per unit volume, directly multiplying the number of bimolecular collisions per second (Z ∝ [A][B]).",
            style = MaterialTheme.typography.bodySmall.copy(color = Color(0xFF475569), fontSize = 11.sp)
          )

          Spacer(modifier = Modifier.height(8.dp))

          Text(
            text = "3. Catalysis (Activation Energy Lowering)",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = Navy900, fontSize = 13.sp)
          )
          Text(
            text = "A catalyst provides an alternative reaction pathway with a lower activation energy barrier (Ea,cat < Ea), allowing a vastly larger fraction of collisions to result in product formation without being consumed.",
            style = MaterialTheme.typography.bodySmall.copy(color = Color(0xFF475569), fontSize = 11.sp)
          )
        }
      }

      Spacer(modifier = Modifier.height(24.dp))
    }
  }

  if (showNotebookDialog) {
    SimulationNotesDialog(
      experimentId = "simulation_kinetics_arrhenius",
      simulationTitle = "Chemical Reaction Kinetics & Collision Theory",
      departmentId = "chemistry",
      onDismiss = { showNotebookDialog = false }
    )
  }

  if (showInLabTutor) {
    InLabAiTutorModal(
      viewModel = tutorViewModel,
      simulationContext = kineticsContext,
      onDismiss = { showInLabTutor = false }
    )
  }
}
