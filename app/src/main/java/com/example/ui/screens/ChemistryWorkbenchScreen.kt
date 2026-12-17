package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Hub
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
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
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.engine.BondCategory
import com.example.engine.MolecularBondingEngine
import com.example.engine.TitrationIndicatorId
import com.example.engine.TitrationSystemId
import com.example.ui.components.MolecularBondingCanvas
import com.example.ui.components.TitrationApparatusCanvas
import com.example.ui.components.TitrationCurveChart
import com.example.ui.screens.tutor.LabSimulationContext
import com.example.ui.screens.tutor.TutorChatScreen
import com.example.ui.screens.tutor.TutorChatViewModel
import com.example.ui.viewmodel.BondingToolMode
import com.example.ui.viewmodel.ChemistryWorkbenchUiState
import com.example.ui.viewmodel.ChemistryWorkbenchViewModel
import com.example.ui.viewmodel.WorkbenchMode

private val BenchBg = Color(0xFF061121)
private val BenchCard = Color(0xFF0E1D34)
private val BenchCardAlt = Color(0xFF132642)
private val BenchBorder = Color(0xFF1E3A5F)
private val BenchCyan = Color(0xFF00E5FF)
private val BenchEmerald = Color(0xFF10B981)
private val BenchAmber = Color(0xFFF59E0B)
private val BenchMuted = Color(0xFF94A3B8)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChemistryWorkbenchScreen(
  initialMode: WorkbenchMode = WorkbenchMode.MOLECULAR_BONDING,
  onNavigateBack: () -> Unit,
  workbenchViewModel: ChemistryWorkbenchViewModel = viewModel(),
  assistantViewModel: TutorChatViewModel = viewModel(key = "workbench_ai_assistant")
) {
  val uiState by workbenchViewModel.uiState.collectAsStateWithLifecycle()
  var showAiAssistantSheet by remember { mutableStateOf(false) }

  LaunchedEffect(initialMode) {
    workbenchViewModel.setMode(initialMode)
  }

  // Keep the real-time AI Lab Assistant grounded in live workbench telemetry
  LaunchedEffect(
    uiState.activeMode,
    uiState.bondingAnalysis.formula,
    uiState.bondingAnalysis.overallBondSummary,
    uiState.titrationSystem,
    uiState.titrationIndicator,
    uiState.volumeAddedMl,
    uiState.titrationSnapshot.ph,
    uiState.analyteMolarity,
    uiState.titrantMolarity
  ) {
    val liveContext = when (uiState.activeMode) {
      WorkbenchMode.MOLECULAR_BONDING -> LabSimulationContext(
        experimentTitle = "Molecular Bonding Studio (${uiState.bondingAnalysis.recognizedMolecule?.name ?: uiState.bondingAnalysis.formattedFormula})",
        departmentName = "Chemistry",
        vesselType = "Molecular Workbench",
        reagentsInVessel = uiState.atoms.map { it.symbol }.distinct(),
        activeReactionName = uiState.bondingAnalysis.recognizedMolecule?.name,
        recentObservations = listOf(uiState.bondingAnalysis.overallBondSummary),
        extraTelemetry = mapOf(
          "Formula" to uiState.bondingAnalysis.formattedFormula,
          "MolarMass" to "${String.format("%.2f", uiState.bondingAnalysis.molarMassGPerMol)} g/mol",
          "OctetSatisfied" to uiState.bondingAnalysis.allAtomsSatisfied.toString(),
          "Bonds" to uiState.bondingAnalysis.bondInspections.joinToString("; ") {
            "${it.symbolA}-${it.symbolB}(${it.category.shortTag}, ΔEN=${String.format("%.2f", it.deltaEn)})"
          }.ifBlank { "None" }
        )
      )
      WorkbenchMode.TITRATION_LAB -> LabSimulationContext(
        experimentTitle = "Titration Bench: ${uiState.titrationSystem.title}",
        departmentName = "Chemistry",
        vesselType = "50 mL Burette & Conical Flask",
        reagentsInVessel = listOf(
          "${uiState.titrationSystem.analyteLabel} (${String.format("%.2f", uiState.analyteMolarity)} M)",
          "${uiState.titrationSystem.titrantLabel} (${String.format("%.2f", uiState.titrantMolarity)} M)",
          "Indicator: ${uiState.titrationIndicator.title}"
        ),
        ph = uiState.titrationSnapshot.ph,
        volumeMl = uiState.volumeAddedMl,
        balancedEquation = uiState.titrationSystem.equation,
        recentObservations = listOf(uiState.titrationSnapshot.phaseLabel, uiState.titrationSnapshot.indicatorAdvice),
        extraTelemetry = mapOf(
          "AnalyteVolume" to "${String.format("%.0f", uiState.analyteVolumeMl)} mL",
          "TitrantAdded" to "${String.format("%.2f", uiState.volumeAddedMl)} mL",
          "EquivalenceVolume" to "${String.format("%.2f", uiState.titrationSnapshot.equivalenceVolumeMl)} mL",
          "Indicator" to uiState.titrationIndicator.title
        )
      )
    }
    assistantViewModel.updateSimulationContext(liveContext)
  }

  Scaffold(
    containerColor = BenchBg,
    topBar = {
      TopAppBar(
        title = {
          Column {
            Text(
              text = "Chemistry Simulation Workbench",
              color = Color.White,
              fontWeight = FontWeight.Bold,
              fontSize = 15.sp,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis
            )
            Text(
              text = "Molecular Bonding & Analytical Titration",
              color = BenchEmerald,
              fontSize = 11.sp
            )
          }
        },
        navigationIcon = {
          IconButton(
            onClick = {
              workbenchViewModel.stopStopcockFlow()
              onNavigateBack()
            },
            modifier = Modifier.testTag("workbench_back_button")
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Filled.ArrowBack,
              contentDescription = "Back",
              tint = Color.White
            )
          }
        },
        actions = {
          Surface(
            color = Color(0xFF064E3B),
            border = BorderStroke(1.dp, BenchEmerald),
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier
              .padding(end = 10.dp)
              .clickable {
                workbenchViewModel.stopStopcockFlow()
                showAiAssistantSheet = true
              }
              .testTag("workbench_open_ai_assistant")
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
            ) {
              Icon(
                imageVector = Icons.Default.AutoAwesome,
                contentDescription = "Open AI Lab Assistant",
                tint = BenchCyan,
                modifier = Modifier.size(16.dp)
              )
              Spacer(modifier = Modifier.width(5.dp))
              Text(
                text = "AI Lab Help",
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp
              )
            }
          }
        },
        colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF0A1931))
      )
    }
  ) { innerPadding ->
    Column(
      modifier = Modifier
        .fillMaxSize()
        .padding(innerPadding)
        .background(BenchBg)
        .testTag("chemistry_workbench_screen")
    ) {
      // Segmented Mode Switcher
      Row(
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier
          .fillMaxWidth()
          .background(Color(0xFF0A1931))
          .padding(horizontal = 16.dp, vertical = 10.dp)
      ) {
        WorkbenchMode.entries.forEach { mode ->
          val selected = uiState.activeMode == mode
          Surface(
            color = if (selected) BenchEmerald else BenchCardAlt,
            border = BorderStroke(1.dp, if (selected) BenchEmerald else BenchBorder),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
              .weight(1f)
              .height(44.dp)
              .clickable { workbenchViewModel.setMode(mode) }
              .testTag("workbench_tab_${mode.name.lowercase()}")
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.Center,
              modifier = Modifier.fillMaxSize()
            ) {
              Icon(
                imageVector = if (mode == WorkbenchMode.MOLECULAR_BONDING) Icons.Default.Hub else Icons.Default.Science,
                contentDescription = null,
                tint = if (selected) Color(0xFF051322) else BenchCyan,
                modifier = Modifier.size(18.dp)
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text(
                text = mode.label,
                color = if (selected) Color(0xFF051322) else Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp
              )
            }
          }
        }
      }

      when (uiState.activeMode) {
        WorkbenchMode.MOLECULAR_BONDING -> MolecularBondingPane(
          uiState = uiState,
          viewModel = workbenchViewModel
        )
        WorkbenchMode.TITRATION_LAB -> TitrationBenchPane(
          uiState = uiState,
          viewModel = workbenchViewModel
        )
      }
    }
  }

  if (showAiAssistantSheet) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
      onDismissRequest = { showAiAssistantSheet = false },
      sheetState = sheetState,
      containerColor = Color(0xFFF8FAFC)
    ) {
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .height(580.dp)
          .testTag("workbench_ai_assistant_sheet")
      ) {
        TutorChatScreen(
          onNavigateBack = { showAiAssistantSheet = false },
          viewModel = assistantViewModel
        )
      }
    }
  }
}

@Composable
private fun MolecularBondingPane(
  uiState: ChemistryWorkbenchUiState,
  viewModel: ChemistryWorkbenchViewModel
) {
  val analysis = uiState.bondingAnalysis

  LazyColumn(
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
    modifier = Modifier
      .fillMaxSize()
      .testTag("molecular_bonding_pane")
  ) {
    // 1. Preset Molecules Quick-Load Strip
    item {
      Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
          text = "MOLECULE PRESETS",
          color = BenchMuted,
          fontSize = 11.sp,
          fontWeight = FontWeight.Bold,
          letterSpacing = 0.8.sp
        )
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          items(MolecularBondingEngine.presets, key = { it.id }) { preset ->
            val active = uiState.activePresetId == preset.id
            FilterChip(
              selected = active,
              onClick = { viewModel.loadMoleculePreset(preset.id) },
              label = {
                Text(
                  text = "${preset.title} (${preset.formula})",
                  fontSize = 12.sp,
                  fontWeight = if (active) FontWeight.Bold else FontWeight.Medium
                )
              },
              colors = FilterChipDefaults.filterChipColors(
                containerColor = BenchCard,
                labelColor = Color.White,
                selectedContainerColor = BenchCyan.copy(alpha = 0.22f),
                selectedLabelColor = BenchCyan
              ),
              border = FilterChipDefaults.filterChipBorder(
                enabled = true,
                selected = active,
                borderColor = BenchBorder,
                selectedBorderColor = BenchCyan
              ),
              modifier = Modifier.testTag("preset_molecule_${preset.id}")
            )
          }
        }
      }
    }

    // 2. Interactive Molecular Canvas
    item {
      MolecularBondingCanvas(
        atoms = uiState.atoms,
        analysis = analysis,
        selectedAtomId = uiState.selectedAtomId,
        showLonePairs = uiState.showLonePairs,
        showDipoles = uiState.showDipoles,
        onTapAtom = { viewModel.tapAtom(it) },
        onMoveAtom = { id, x, y -> viewModel.moveAtom(id, x, y) }
      )
    }

    // 3. Feedback Banner + Tool Controls
    item {
      if (!uiState.bondingFeedback.isNullOrBlank()) {
        Surface(
          color = BenchCardAlt,
          border = BorderStroke(1.dp, BenchCyan.copy(alpha = 0.45f)),
          shape = RoundedCornerShape(10.dp),
          modifier = Modifier.fillMaxWidth()
        ) {
          Text(
            text = uiState.bondingFeedback,
            color = Color(0xFFE0F2FE),
            fontSize = 12.sp,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
          )
        }
        Spacer(modifier = Modifier.height(8.dp))
      }

      Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth()
      ) {
        FilterChip(
          selected = uiState.toolMode == BondingToolMode.BOND,
          onClick = { viewModel.setBondingTool(BondingToolMode.BOND) },
          label = { Text("Bond / Move", fontSize = 11.sp) },
          colors = FilterChipDefaults.filterChipColors(
            containerColor = BenchCard,
            labelColor = Color.White,
            selectedContainerColor = BenchEmerald.copy(alpha = 0.25f),
            selectedLabelColor = BenchEmerald
          ),
          modifier = Modifier.testTag("tool_bond_mode")
        )
        FilterChip(
          selected = uiState.toolMode == BondingToolMode.DELETE,
          onClick = { viewModel.setBondingTool(BondingToolMode.DELETE) },
          label = { Text("Erase", fontSize = 11.sp) },
          leadingIcon = {
            Icon(Icons.Default.DeleteOutline, contentDescription = null, modifier = Modifier.size(15.dp))
          },
          colors = FilterChipDefaults.filterChipColors(
            containerColor = BenchCard,
            labelColor = Color.White,
            selectedContainerColor = Color(0xFF7F1D1D),
            selectedLabelColor = Color(0xFFFCA5A5)
          ),
          modifier = Modifier.testTag("tool_erase_mode")
        )
        FilterChip(
          selected = uiState.showLonePairs,
          onClick = { viewModel.toggleLonePairs() },
          label = { Text("Lone Pairs", fontSize = 11.sp) },
          colors = FilterChipDefaults.filterChipColors(
            containerColor = BenchCard,
            labelColor = BenchMuted,
            selectedContainerColor = BenchCardAlt,
            selectedLabelColor = BenchCyan
          )
        )
        Spacer(modifier = Modifier.weight(1f))
        IconButton(
          onClick = { viewModel.clearBondingCanvas() },
          modifier = Modifier
            .size(48.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(BenchCard)
            .testTag("clear_bonding_canvas_button")
        ) {
          Icon(Icons.Default.Refresh, contentDescription = "Clear Workbench", tint = Color(0xFFFCA5A5), modifier = Modifier.size(18.dp))
        }
      }
    }

    // 4. Atom Palette Tray (Tap to add atoms)
    item {
      Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
          text = "ADD ATOMS TO WORKBENCH",
          color = BenchMuted,
          fontSize = 11.sp,
          fontWeight = FontWeight.Bold,
          letterSpacing = 0.8.sp
        )
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          items(MolecularBondingEngine.palette, key = { it.symbol }) { spec ->
            Surface(
              color = BenchCard,
              border = BorderStroke(1.dp, BenchBorder),
              shape = RoundedCornerShape(12.dp),
              modifier = Modifier
                .width(68.dp)
                .clickable { viewModel.addAtom(spec.symbol) }
                .testTag("add_atom_${spec.symbol}")
            ) {
              Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp)
              ) {
                Box(
                  contentAlignment = Alignment.Center,
                  modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(Color(spec.colorHex))
                ) {
                  Text(
                    text = spec.symbol,
                    color = if (spec.symbol == "H" || spec.symbol == "S") Color(0xFF0F172A) else Color.White,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 13.sp
                  )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                  text = "EN ${String.format("%.1f", spec.electronegativity)}",
                  color = BenchMuted,
                  fontSize = 9.sp,
                  fontFamily = FontFamily.Monospace
                )
                Text(
                  text = "Val ${spec.valenceElectrons}",
                  color = BenchCyan,
                  fontSize = 9.sp,
                  fontWeight = FontWeight.SemiBold
                )
              }
            }
          }
        }
      }
    }

    // 5. Live Molecular & VSEPR Telemetry Card
    item {
      Card(
        colors = CardDefaults.cardColors(containerColor = BenchCard),
        border = BorderStroke(1.dp, if (analysis.allAtomsSatisfied && analysis.isConnected) BenchEmerald.copy(alpha = 0.6f) else BenchBorder),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
          .fillMaxWidth()
          .testTag("molecular_analysis_card")
      ) {
        Column(
          verticalArrangement = Arrangement.spacedBy(8.dp),
          modifier = Modifier.padding(14.dp)
        ) {
          Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
          ) {
            Column {
              Text(
                text = analysis.recognizedMolecule?.name ?: "Custom Molecular Assembly",
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp
              )
              Text(
                text = "Formula: ${analysis.formattedFormula}  •  Molar Mass: ${String.format("%.2f", analysis.molarMassGPerMol)} g/mol",
                color = BenchCyan,
                fontSize = 12.sp,
                fontFamily = FontFamily.Monospace
              )
            }
            Icon(
              imageVector = if (analysis.allAtomsSatisfied && analysis.isConnected) Icons.Default.CheckCircle else Icons.Default.WarningAmber,
              contentDescription = null,
              tint = if (analysis.allAtomsSatisfied && analysis.isConnected) BenchEmerald else BenchAmber,
              modifier = Modifier.size(22.dp)
            )
          }

          Text(
            text = analysis.overallBondSummary,
            color = Color(0xFFCBD5E1),
            fontSize = 12.sp,
            lineHeight = 18.sp
          )

          analysis.recognizedMolecule?.let { mol ->
            Row(
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              modifier = Modifier.fillMaxWidth()
            ) {
              MetricChip(label = "VSEPR", value = mol.geometry, modifier = Modifier.weight(1f))
              MetricChip(label = "Angle", value = mol.bondAngle, modifier = Modifier.weight(0.7f))
            }
            Text(
              text = mol.description,
              color = BenchMuted,
              fontSize = 12.sp,
              lineHeight = 17.sp
            )
          }

          if (analysis.bondInspections.isNotEmpty()) {
            Spacer(modifier = Modifier.height(2.dp))
            Text(
              text = "BOND POLARITY BREAKDOWN (PAULING ΔEN)",
              color = BenchMuted,
              fontSize = 10.sp,
              fontWeight = FontWeight.Bold,
              letterSpacing = 0.7.sp
            )
            analysis.bondInspections.forEach { insp ->
              val bondSymbol = when (insp.bond.order) {
                2 -> "="
                3 -> "≡"
                else -> "–"
              }
              val badgeColor = when (insp.category) {
                BondCategory.IONIC -> BenchAmber
                BondCategory.POLAR_COVALENT -> BenchCyan
                BondCategory.NONPOLAR_COVALENT -> BenchEmerald
              }
              Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                  .fillMaxWidth()
                  .clip(RoundedCornerShape(8.dp))
                  .background(BenchCardAlt)
                  .padding(horizontal = 10.dp, vertical = 6.dp)
              ) {
                Text(
                  text = "${insp.symbolA} $bondSymbol ${insp.symbolB}",
                  color = Color.White,
                  fontWeight = FontWeight.Bold,
                  fontSize = 13.sp,
                  fontFamily = FontFamily.Monospace
                )
                Text(
                  text = "ΔEN = ${String.format("%.2f", insp.deltaEn)}",
                  color = BenchMuted,
                  fontSize = 12.sp,
                  fontFamily = FontFamily.Monospace
                )
                Text(
                  text = insp.category.label,
                  color = badgeColor,
                  fontSize = 11.sp,
                  fontWeight = FontWeight.SemiBold
                )
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun TitrationBenchPane(
  uiState: ChemistryWorkbenchUiState,
  viewModel: ChemistryWorkbenchViewModel
) {
  val snap = uiState.titrationSnapshot

  LazyColumn(
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
    modifier = Modifier
      .fillMaxSize()
      .testTag("titration_bench_pane")
  ) {
    // 1. Reaction System Presets
    item {
      Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
          text = "TITRATION EXPERIMENT",
          color = BenchMuted,
          fontSize = 11.sp,
          fontWeight = FontWeight.Bold,
          letterSpacing = 0.8.sp
        )
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          items(TitrationSystemId.entries, key = { it.name }) { system ->
            val selected = uiState.titrationSystem == system
            FilterChip(
              selected = selected,
              onClick = { viewModel.selectTitrationSystem(system) },
              label = { Text(system.title, fontSize = 12.sp, fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium) },
              colors = FilterChipDefaults.filterChipColors(
                containerColor = BenchCard,
                labelColor = Color.White,
                selectedContainerColor = BenchEmerald.copy(alpha = 0.24f),
                selectedLabelColor = BenchEmerald
              ),
              border = FilterChipDefaults.filterChipBorder(
                enabled = true,
                selected = selected,
                borderColor = BenchBorder,
                selectedBorderColor = BenchEmerald
              ),
              modifier = Modifier.testTag("titration_system_${system.name.lowercase()}")
            )
          }
        }
        Text(
          text = uiState.titrationSystem.equation,
          color = BenchCyan,
          fontSize = 12.sp,
          fontFamily = FontFamily.Monospace,
          fontWeight = FontWeight.SemiBold
        )
      }
    }

    // 2. Animated Burette + Conical Flask + Digital pH Meter
    item {
      TitrationApparatusCanvas(
        snapshot = snap,
        isStopcockOpen = uiState.isStopcockOpen,
        titrantLabel = "${uiState.titrationSystem.titrantLabel} (${String.format("%.2f", uiState.titrantMolarity)} M)",
        analyteLabel = "${uiState.titrationSystem.analyteLabel} (${String.format("%.0f", uiState.analyteVolumeMl)} mL, ${String.format("%.2f", uiState.analyteMolarity)} M)"
      )
    }

    // 3. Stopcock & Precision Dosing Controls
    item {
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          modifier = Modifier.fillMaxWidth()
        ) {
          Button(
            onClick = { viewModel.toggleStopcockFlow() },
            colors = ButtonDefaults.buttonColors(
              containerColor = if (uiState.isStopcockOpen) Color(0xFFDC2626) else BenchEmerald,
              contentColor = Color.White
            ),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
              .weight(1.3f)
              .height(48.dp)
              .testTag("titration_stopcock_toggle")
          ) {
            Icon(
              imageVector = if (uiState.isStopcockOpen) Icons.Default.Pause else Icons.Default.PlayArrow,
              contentDescription = null,
              modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = if (uiState.isStopcockOpen) "Close Valve" else "Open Stopcock",
              fontWeight = FontWeight.Bold,
              fontSize = 13.sp
            )
          }

          Button(
            onClick = { viewModel.recordEndpointTrial() },
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0284C7), contentColor = Color.White),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
              .weight(1f)
              .height(48.dp)
              .testTag("titration_record_endpoint")
          ) {
            Icon(Icons.Default.Flag, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(5.dp))
            Text("Log Endpoint", fontWeight = FontWeight.Bold, fontSize = 12.sp)
          }
        }

        Row(
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          modifier = Modifier.fillMaxWidth()
        ) {
          DoseButton("+1 Drop", "0.05 mL", Modifier.weight(1f).testTag("dose_drop_005")) {
            viewModel.addTitrantVolume(0.05)
          }
          DoseButton("+0.5 mL", "Slow", Modifier.weight(1f).testTag("dose_05")) {
            viewModel.addTitrantVolume(0.50)
          }
          DoseButton("+2.0 mL", "Fast", Modifier.weight(1f).testTag("dose_20")) {
            viewModel.addTitrantVolume(2.00)
          }
          OutlinedButton(
            onClick = { viewModel.resetTitrationFlask() },
            border = BorderStroke(1.dp, BenchBorder),
            shape = RoundedCornerShape(12.dp),
            contentPadding = PaddingValues(0.dp),
            modifier = Modifier
              .width(52.dp)
              .height(48.dp)
              .testTag("titration_reset_button")
          ) {
            Icon(Icons.Default.Refresh, contentDescription = "Reset Flask", tint = Color(0xFFFCA5A5), modifier = Modifier.size(18.dp))
          }
        }
      }
    }

    // 4. Live Titration Curve Chart
    item {
      TitrationCurveChart(
        recordedCurve = uiState.recordedCurve,
        theoreticalCurve = uiState.theoreticalCurve,
        snapshot = snap,
        indicator = uiState.titrationIndicator,
        showTheoreticalGuide = uiState.showTheoreticalGuide
      )
    }

    // 5. Indicator Selector & Suitability Banner
    item {
      Card(
        colors = CardDefaults.cardColors(containerColor = BenchCard),
        border = BorderStroke(1.dp, BenchBorder),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth()
      ) {
        Column(
          verticalArrangement = Arrangement.spacedBy(8.dp),
          modifier = Modifier.padding(14.dp)
        ) {
          Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
          ) {
            Text(
              text = "pH INDICATOR",
              color = BenchMuted,
              fontSize = 11.sp,
              fontWeight = FontWeight.Bold,
              letterSpacing = 0.8.sp
            )
            Text(
              text = if (uiState.showTheoreticalGuide) "Hide Guide Curve" else "Show Guide Curve",
              color = BenchCyan,
              fontSize = 11.sp,
              fontWeight = FontWeight.SemiBold,
              modifier = Modifier
                .clickable { viewModel.toggleTheoreticalGuide() }
                .padding(4.dp)
            )
          }

          LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(TitrationIndicatorId.entries, key = { it.name }) { ind ->
              val selected = uiState.titrationIndicator == ind
              FilterChip(
                selected = selected,
                onClick = { viewModel.selectTitrationIndicator(ind) },
                label = { Text(ind.title, fontSize = 11.sp) },
                leadingIcon = {
                  Icon(Icons.Default.WaterDrop, contentDescription = null, modifier = Modifier.size(14.dp))
                },
                colors = FilterChipDefaults.filterChipColors(
                  containerColor = BenchCardAlt,
                  labelColor = Color.White,
                  selectedContainerColor = Color(0x33EC4899),
                  selectedLabelColor = Color(0xFFF9A8D4)
                ),
                modifier = Modifier.testTag("indicator_${ind.name.lowercase()}")
              )
            }
          }

          Text(
            text = uiState.titrationIndicator.transitionNote,
            color = BenchMuted,
            fontSize = 11.sp
          )

          Surface(
            color = if (snap.indicatorSuitable) Color(0xFF064E3B) else Color(0xFF451A03),
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier.fillMaxWidth()
          ) {
            Text(
              text = snap.indicatorAdvice,
              color = if (snap.indicatorSuitable) Color(0xFFA7F3D0) else Color(0xFFFDE68A),
              fontSize = 12.sp,
              lineHeight = 17.sp,
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
            )
          }
        }
      }
    }

    // 6. Molarity Sliders & Feedback
    item {
      Card(
        colors = CardDefaults.cardColors(containerColor = BenchCard),
        border = BorderStroke(1.dp, BenchBorder),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth()
      ) {
        Column(
          verticalArrangement = Arrangement.spacedBy(8.dp),
          modifier = Modifier.padding(14.dp)
        ) {
          Text(
            text = "REAGENT CONCENTRATIONS",
            color = BenchMuted,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.8.sp
          )

          Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
          ) {
            Text("Analyte Molarity", color = Color.White, fontSize = 12.sp)
            Text(
              "${String.format("%.2f", uiState.analyteMolarity)} M",
              color = BenchEmerald,
              fontFamily = FontFamily.Monospace,
              fontWeight = FontWeight.Bold,
              fontSize = 12.sp
            )
          }
          Slider(
            value = uiState.analyteMolarity.toFloat(),
            onValueChange = { viewModel.updateConcentrations(analyteM = it.toDouble()) },
            valueRange = 0.05f..0.20f,
            steps = 14,
            colors = SliderDefaults.colors(thumbColor = BenchEmerald, activeTrackColor = BenchEmerald)
          )

          Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
          ) {
            Text("Titrant Molarity", color = Color.White, fontSize = 12.sp)
            Text(
              "${String.format("%.2f", uiState.titrantMolarity)} M",
              color = BenchCyan,
              fontFamily = FontFamily.Monospace,
              fontWeight = FontWeight.Bold,
              fontSize = 12.sp
            )
          }
          Slider(
            value = uiState.titrantMolarity.toFloat(),
            onValueChange = { viewModel.updateConcentrations(titrantM = it.toDouble()) },
            valueRange = 0.05f..0.20f,
            steps = 14,
            colors = SliderDefaults.colors(thumbColor = BenchCyan, activeTrackColor = BenchCyan)
          )

          if (!uiState.titrationFeedback.isNullOrBlank()) {
            Text(
              text = uiState.titrationFeedback,
              color = Color(0xFFE0F2FE),
              fontSize = 12.sp
            )
          }
        }
      }
    }

    // 7. Recorded Endpoint Trials Log
    if (uiState.endpointTrials.isNotEmpty()) {
      item {
        Card(
          colors = CardDefaults.cardColors(containerColor = BenchCard),
          border = BorderStroke(1.dp, BenchEmerald.copy(alpha = 0.5f)),
          shape = RoundedCornerShape(16.dp),
          modifier = Modifier
            .fillMaxWidth()
            .testTag("titration_trials_log")
        ) {
          Column(
            verticalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.padding(14.dp)
          ) {
            Text(
              text = "RECORDED ENDPOINT TRIALS",
              color = BenchEmerald,
              fontSize = 11.sp,
              fontWeight = FontWeight.Bold,
              letterSpacing = 0.8.sp
            )
            uiState.endpointTrials.forEach { trial ->
              Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                  .fillMaxWidth()
                  .clip(RoundedCornerShape(8.dp))
                  .background(BenchCardAlt)
                  .padding(horizontal = 10.dp, vertical = 8.dp)
              ) {
                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    text = "#${trial.trialNumber} • ${trial.systemTitle}",
                    color = Color.White,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                  )
                  Text(
                    text = "Logged: ${String.format("%.2f", trial.recordedVolumeMl)} mL (pH ${String.format("%.2f", trial.recordedPh)}) • Veq: ${String.format("%.2f", trial.theoreticalEqVolumeMl)} mL",
                    color = BenchMuted,
                    fontSize = 11.sp,
                    fontFamily = FontFamily.Monospace
                  )
                }
                Text(
                  text = trial.grade,
                  color = if (trial.grade.startsWith("Analytical") || trial.grade.startsWith("Excellent")) BenchEmerald else BenchAmber,
                  fontSize = 11.sp,
                  fontWeight = FontWeight.Bold
                )
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun DoseButton(
  title: String,
  subtitle: String,
  modifier: Modifier = Modifier,
  onClick: () -> Unit
) {
  Surface(
    color = BenchCardAlt,
    border = BorderStroke(1.dp, BenchBorder),
    shape = RoundedCornerShape(12.dp),
    modifier = modifier
      .height(48.dp)
      .clickable(onClick = onClick)
  ) {
    Column(
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.Center,
      modifier = Modifier.fillMaxSize()
    ) {
      Text(title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
      Text(subtitle, color = BenchCyan, fontSize = 10.sp, fontFamily = FontFamily.Monospace)
    }
  }
}

@Composable
private fun MetricChip(
  label: String,
  value: String,
  modifier: Modifier = Modifier
) {
  Column(
    modifier = modifier
      .clip(RoundedCornerShape(10.dp))
      .background(BenchCardAlt)
      .padding(horizontal = 10.dp, vertical = 6.dp)
  ) {
    Text(text = label, color = BenchMuted, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
    Text(text = value, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
  }
}
