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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Timeline
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.engine.GravityPreset
import com.example.engine.PhysicsSimulationMode
import com.example.ui.components.OscillationTelemetryCard
import com.example.ui.components.PendulumSimulationCanvas
import com.example.ui.components.SpringMassSimulationCanvas
import com.example.ui.viewmodel.PhysicsSimulatorUiState
import com.example.ui.viewmodel.PhysicsSimulatorViewModel
import kotlin.math.abs

private val SimBg = Color(0xFF061121)
private val SimCard = Color(0xFF0E1D34)
private val SimCardAlt = Color(0xFF132642)
private val SimBorder = Color(0xFF1E3A5F)
private val SimCyan = Color(0xFF00E5FF)
private val SimEmerald = Color(0xFF10B981)
private val SimAmber = Color(0xFFF59E0B)
private val SimMuted = Color(0xFF94A3B8)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PhysicsSimulatorScreen(
  initialMode: PhysicsSimulationMode = PhysicsSimulationMode.PENDULUM,
  onNavigateBack: () -> Unit,
  simulatorViewModel: PhysicsSimulatorViewModel = viewModel()
) {
  val uiState by simulatorViewModel.uiState.collectAsStateWithLifecycle()

  LaunchedEffect(initialMode) {
    simulatorViewModel.setMode(initialMode)
  }

  Scaffold(
    containerColor = SimBg,
    topBar = {
      TopAppBar(
        title = {
          Column {
            Text(
              text = "Physics Mechanics Simulator",
              color = Color.White,
              fontWeight = FontWeight.Bold,
              fontSize = 15.sp,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis
            )
            Text(
              text = "Pendulum & Spring-Mass RK4 Engine",
              color = SimCyan,
              fontSize = 11.sp
            )
          }
        },
        navigationIcon = {
          IconButton(
            onClick = onNavigateBack,
            modifier = Modifier.testTag("physics_simulator_back_button")
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Filled.ArrowBack,
              contentDescription = "Back",
              tint = Color.White
            )
          }
        },
        actions = {
          IconButton(
            onClick = { simulatorViewModel.resetSimulation() },
            modifier = Modifier.testTag("physics_topbar_reset_button")
          ) {
            Icon(
              imageVector = Icons.Default.Refresh,
              contentDescription = "Reset Simulation",
              tint = SimEmerald
            )
          }
        },
        colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF0A1931))
      )
    }
  ) { innerPadding ->
    LazyColumn(
      contentPadding = PaddingValues(16.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
      modifier = Modifier
        .fillMaxSize()
        .padding(innerPadding)
        .background(SimBg)
        .testTag("physics_simulator_screen")
    ) {
      item {
        PhysicsModeSwitcher(
          activeMode = uiState.activeMode,
          onSelectMode = { simulatorViewModel.setMode(it) }
        )
      }
      item {
        PhysicsSimulationCanvasSection(
          uiState = uiState,
          viewModel = simulatorViewModel
        )
      }
      item {
        PhysicsPlaybackToolbar(
          uiState = uiState,
          viewModel = simulatorViewModel
        )
      }
      item {
        PhysicsTelemetryGrid(uiState = uiState)
      }
      item {
        PhysicsParametersCard(
          uiState = uiState,
          viewModel = simulatorViewModel
        )
      }
      item {
        OscillationTelemetryCard(
          waveform = uiState.waveformHistory,
          telemetry = uiState.telemetry,
          peakReferenceEnergyJ = uiState.peakReferenceEnergyJ
        )
      }
    }
  }
}

/**
 * Compact embeddable version for use inside LaboratoryDashboardScreen's Physics Workbench tab.
 */
@Composable
fun PhysicsSimulatorEmbeddedModule(
  simulatorViewModel: PhysicsSimulatorViewModel = viewModel(key = "dashboard_physics_sim")
) {
  val uiState by simulatorViewModel.uiState.collectAsStateWithLifecycle()

  Column(
    verticalArrangement = Arrangement.spacedBy(10.dp),
    modifier = Modifier
      .fillMaxWidth()
      .background(SimBg, RoundedCornerShape(16.dp))
      .padding(12.dp)
      .testTag("physics_simulator_embedded_module")
  ) {
    PhysicsModeSwitcher(
      activeMode = uiState.activeMode,
      onSelectMode = { simulatorViewModel.setMode(it) }
    )
    PhysicsSimulationCanvasSection(
      uiState = uiState,
      viewModel = simulatorViewModel
    )
    PhysicsPlaybackToolbar(
      uiState = uiState,
      viewModel = simulatorViewModel
    )
    PhysicsTelemetryGrid(uiState = uiState)
    PhysicsParametersCard(
      uiState = uiState,
      viewModel = simulatorViewModel
    )
    OscillationTelemetryCard(
      waveform = uiState.waveformHistory,
      telemetry = uiState.telemetry,
      peakReferenceEnergyJ = uiState.peakReferenceEnergyJ
    )
  }
}

@Composable
private fun PhysicsModeSwitcher(
  activeMode: PhysicsSimulationMode,
  onSelectMode: (PhysicsSimulationMode) -> Unit
) {
  Row(
    horizontalArrangement = Arrangement.spacedBy(10.dp),
    modifier = Modifier.fillMaxWidth()
  ) {
    PhysicsSimulationMode.entries.forEach { mode ->
      val selected = activeMode == mode
      Surface(
        color = if (selected) SimEmerald else SimCardAlt,
        border = BorderStroke(1.dp, if (selected) SimEmerald else SimBorder),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
          .weight(1f)
          .minimumInteractiveComponentSize()
          .clickable { onSelectMode(mode) }
          .testTag("physics_mode_${mode.name.lowercase()}")
      ) {
        Column(
          horizontalAlignment = Alignment.CenterHorizontally,
          modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp)
        ) {
          Text(
            text = mode.label,
            color = if (selected) Color(0xFF061121) else Color.White,
            fontWeight = FontWeight.Bold,
            fontSize = 13.sp,
            maxLines = 1
          )
          Text(
            text = mode.subtitle,
            color = if (selected) Color(0xFF064E3B) else SimMuted,
            fontSize = 10.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
          )
        }
      }
    }
  }
}

@Composable
private fun PhysicsSimulationCanvasSection(
  uiState: PhysicsSimulatorUiState,
  viewModel: PhysicsSimulatorViewModel
) {
  when (uiState.activeMode) {
    PhysicsSimulationMode.PENDULUM -> {
      PendulumSimulationCanvas(
        state = uiState.pendulumState,
        params = uiState.pendulumParams,
        trail = uiState.pendulumTrail,
        showVectors = uiState.showVectors,
        showTrail = uiState.showTrail,
        isDragging = uiState.isDragging,
        onDragStart = { viewModel.onDragStart() },
        onDragAngle = { viewModel.onPendulumDragAngle(it) },
        onDragEnd = { viewModel.onDragEnd() }
      )
    }
    PhysicsSimulationMode.SPRING_MASS -> {
      SpringMassSimulationCanvas(
        state = uiState.springState,
        params = uiState.springParams,
        showVectors = uiState.showVectors,
        isDragging = uiState.isDragging,
        onDragStart = { viewModel.onDragStart() },
        onDragDisplacement = { viewModel.onSpringDragDisplacement(it) },
        onDragEnd = { viewModel.onDragEnd() }
      )
    }
  }
}

@Composable
private fun PhysicsPlaybackToolbar(
  uiState: PhysicsSimulatorUiState,
  viewModel: PhysicsSimulatorViewModel
) {
  Surface(
    color = SimCard,
    border = BorderStroke(1.dp, SimBorder),
    shape = RoundedCornerShape(14.dp),
    modifier = Modifier.fillMaxWidth()
  ) {
    Column(
      verticalArrangement = Arrangement.spacedBy(8.dp),
      modifier = Modifier.padding(10.dp)
    ) {
      Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth()
      ) {
        Button(
          onClick = { viewModel.togglePlayPause() },
          colors = ButtonDefaults.buttonColors(
            containerColor = if (uiState.isRunning) SimAmber else SimEmerald,
            contentColor = Color(0xFF061121)
          ),
          shape = RoundedCornerShape(10.dp),
          modifier = Modifier
            .weight(1.2f)
            .height(48.dp)
            .testTag("physics_play_pause_button")
        ) {
          Icon(
            imageVector = if (uiState.isRunning) Icons.Default.Pause else Icons.Default.PlayArrow,
            contentDescription = if (uiState.isRunning) "Pause" else "Play",
            modifier = Modifier.size(18.dp)
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            text = if (uiState.isRunning) "Pause" else "Resume",
            fontWeight = FontWeight.Bold,
            fontSize = 12.sp
          )
        }

        OutlinedButton(
          onClick = { viewModel.stepOnce() },
          border = BorderStroke(1.dp, SimBorder),
          shape = RoundedCornerShape(10.dp),
          contentPadding = PaddingValues(horizontal = 10.dp),
          modifier = Modifier
            .weight(0.9f)
            .height(48.dp)
            .testTag("physics_step_button")
        ) {
          Icon(
            imageVector = Icons.Default.SkipNext,
            contentDescription = "Step Forward",
            tint = SimCyan,
            modifier = Modifier.size(18.dp)
          )
          Spacer(modifier = Modifier.width(4.dp))
          Text("Step", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
        }

        OutlinedButton(
          onClick = { viewModel.resetSimulation() },
          border = BorderStroke(1.dp, SimBorder),
          shape = RoundedCornerShape(10.dp),
          contentPadding = PaddingValues(horizontal = 10.dp),
          modifier = Modifier
            .weight(0.9f)
            .height(48.dp)
            .testTag("physics_reset_button")
        ) {
          Icon(
            imageVector = Icons.Default.Refresh,
            contentDescription = "Reset",
            tint = SimEmerald,
            modifier = Modifier.size(18.dp)
          )
          Spacer(modifier = Modifier.width(4.dp))
          Text("Reset", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
        }
      }

      // Visual & Speed toggles
      LazyRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
      ) {
        item {
          FilterChip(
            selected = uiState.showVectors,
            onClick = { viewModel.toggleVectors() },
            label = { Text("Vectors", fontSize = 11.sp) },
            leadingIcon = {
              Icon(Icons.Default.Speed, contentDescription = null, modifier = Modifier.size(14.dp))
            },
            colors = FilterChipDefaults.filterChipColors(
              containerColor = SimCardAlt,
              labelColor = SimMuted,
              selectedContainerColor = SimCyan.copy(alpha = 0.2f),
              selectedLabelColor = SimCyan
            ),
            modifier = Modifier.testTag("physics_toggle_vectors")
          )
        }
        if (uiState.activeMode == PhysicsSimulationMode.PENDULUM) {
          item {
            FilterChip(
              selected = uiState.showTrail,
              onClick = { viewModel.toggleTrail() },
              label = { Text("Trail", fontSize = 11.sp) },
              leadingIcon = {
                Icon(Icons.Default.Timeline, contentDescription = null, modifier = Modifier.size(14.dp))
              },
              colors = FilterChipDefaults.filterChipColors(
                containerColor = SimCardAlt,
                labelColor = SimMuted,
                selectedContainerColor = SimEmerald.copy(alpha = 0.2f),
                selectedLabelColor = SimEmerald
              ),
              modifier = Modifier.testTag("physics_toggle_trail")
            )
          }
        }
        items(listOf(0.25f to "0.25x", 0.5f to "0.5x", 1.0f to "1.0x")) { (scale, label) ->
          val active = abs(uiState.timeScale - scale) < 0.01f
          FilterChip(
            selected = active,
            onClick = { viewModel.setTimeScale(scale) },
            label = { Text(label, fontSize = 11.sp, fontFamily = FontFamily.Monospace) },
            colors = FilterChipDefaults.filterChipColors(
              containerColor = SimCardAlt,
              labelColor = SimMuted,
              selectedContainerColor = SimAmber.copy(alpha = 0.22f),
              selectedLabelColor = SimAmber
            )
          )
        }
      }
    }
  }
}

@Composable
private fun PhysicsTelemetryGrid(uiState: PhysicsSimulatorUiState) {
  val t = uiState.telemetry
  Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
    Row(
      horizontalArrangement = Arrangement.spacedBy(8.dp),
      modifier = Modifier.fillMaxWidth()
    ) {
      TelemetryReadoutTile(
        label = t.primaryValueLabel,
        value = t.primaryValueText,
        accent = SimCyan,
        modifier = Modifier.weight(1f)
      )
      TelemetryReadoutTile(
        label = t.velocityLabel,
        value = t.velocityText,
        accent = SimEmerald,
        modifier = Modifier.weight(1f)
      )
    }
    Row(
      horizontalArrangement = Arrangement.spacedBy(8.dp),
      modifier = Modifier.fillMaxWidth()
    ) {
      TelemetryReadoutTile(
        label = "PERIOD T",
        value = t.periodText,
        accent = SimAmber,
        modifier = Modifier.weight(1f)
      )
      TelemetryReadoutTile(
        label = "FREQUENCY f",
        value = t.frequencyText,
        accent = Color(0xFFA78BFA),
        modifier = Modifier.weight(1f)
      )
    }
    Surface(
      color = SimCardAlt,
      border = BorderStroke(1.dp, SimBorder),
      shape = RoundedCornerShape(10.dp),
      modifier = Modifier.fillMaxWidth()
    ) {
      Text(
        text = t.equationText,
        color = Color(0xFFBAE6FD),
        fontFamily = FontFamily.Monospace,
        fontSize = 11.sp,
        fontWeight = FontWeight.SemiBold,
        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
      )
    }
  }
}

@Composable
private fun TelemetryReadoutTile(
  label: String,
  value: String,
  accent: Color,
  modifier: Modifier = Modifier
) {
  Surface(
    color = SimCard,
    border = BorderStroke(1.dp, SimBorder),
    shape = RoundedCornerShape(12.dp),
    modifier = modifier
  ) {
    Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
      Text(
        text = label,
        color = SimMuted,
        fontSize = 9.5.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = 0.5.sp,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis
      )
      Spacer(modifier = Modifier.height(2.dp))
      Text(
        text = value,
        color = accent,
        fontFamily = FontFamily.Monospace,
        fontWeight = FontWeight.Bold,
        fontSize = 15.sp,
        maxLines = 1
      )
    }
  }
}

@Composable
private fun PhysicsParametersCard(
  uiState: PhysicsSimulatorUiState,
  viewModel: PhysicsSimulatorViewModel
) {
  val isPendulum = uiState.activeMode == PhysicsSimulationMode.PENDULUM
  val currentGravity = if (isPendulum) uiState.pendulumParams.gravityMs2 else uiState.springParams.gravityMs2
  val currentLength = if (isPendulum) uiState.pendulumParams.lengthMeters else uiState.springParams.restLengthMeters
  val currentDamping = if (isPendulum) uiState.pendulumParams.dampingCoeff else uiState.springParams.dampingCoeff
  val maxDamping = if (isPendulum) 2.5f else 6.0f
  val currentMass = if (isPendulum) uiState.pendulumParams.massKg else uiState.springParams.massKg

  Surface(
    color = SimCard,
    border = BorderStroke(1.dp, SimBorder),
    shape = RoundedCornerShape(14.dp),
    modifier = Modifier
      .fillMaxWidth()
      .testTag("physics_parameters_card")
  ) {
    Column(
      verticalArrangement = Arrangement.spacedBy(12.dp),
      modifier = Modifier.padding(14.dp)
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        Icon(
          imageVector = Icons.Default.Tune,
          contentDescription = null,
          tint = SimCyan,
          modifier = Modifier.size(18.dp)
        )
        Text(
          text = "PHYSICAL PARAMETERS",
          color = Color.White,
          fontWeight = FontWeight.Bold,
          fontSize = 12.sp,
          letterSpacing = 0.6.sp
        )
      }

      // 1. GRAVITY SLIDER + CELESTIAL PRESETS
      ParameterSliderBlock(
        label = "Gravity (g)",
        valueText = "${String.format("%.2f", currentGravity)} m/s²",
        value = currentGravity.toFloat(),
        valueRange = 0.0f..25.0f,
        accentColor = SimAmber,
        sliderTag = "physics_gravity_slider",
        onValueChange = { viewModel.setGravity(it.toDouble()) }
      )
      LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        items(GravityPreset.entries) { preset ->
          val active = abs(currentGravity - preset.gravityMs2) < 0.15
          FilterChip(
            selected = active,
            onClick = { viewModel.applyGravityPreset(preset) },
            label = {
              Text(
                text = "${preset.label} (${String.format("%.1f", preset.gravityMs2)})",
                fontSize = 10.5.sp
              )
            },
            colors = FilterChipDefaults.filterChipColors(
              containerColor = SimCardAlt,
              labelColor = SimMuted,
              selectedContainerColor = SimAmber.copy(alpha = 0.22f),
              selectedLabelColor = SimAmber
            ),
            modifier = Modifier.testTag("gravity_preset_${preset.name.lowercase()}")
          )
        }
      }

      // 2. LENGTH SLIDER (Pendulum Rod Length / Spring Natural Length)
      ParameterSliderBlock(
        label = if (isPendulum) "Pendulum Length (L)" else "Spring Natural Length (L₀)",
        valueText = "${String.format("%.2f", currentLength)} m",
        value = currentLength.toFloat(),
        valueRange = 0.50f..3.00f,
        accentColor = SimCyan,
        sliderTag = "physics_length_slider",
        onValueChange = { viewModel.setLength(it.toDouble()) }
      )

      // 3. DAMPING COEFFICIENT SLIDER + REGIME PRESETS
      ParameterSliderBlock(
        label = "Damping Coefficient (b)",
        valueText = "${String.format("%.2f", currentDamping)} N·s/m",
        value = currentDamping.toFloat(),
        valueRange = 0.0f..maxDamping,
        accentColor = SimEmerald,
        sliderTag = "physics_damping_slider",
        onValueChange = { viewModel.setDamping(it.toDouble()) }
      )
      LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        val regimes = listOf(
          0.0 to "Undamped",
          0.12 to "Underdamped",
          1.0 to "Critical (ζ=1)",
          1.6 to "Overdamped"
        )
        items(regimes) { (zeta, label) ->
          FilterChip(
            selected = false,
            onClick = { viewModel.applyDampingRatioPreset(zeta) },
            label = { Text(label, fontSize = 10.5.sp) },
            colors = FilterChipDefaults.filterChipColors(
              containerColor = SimCardAlt,
              labelColor = Color(0xFFCBD5E1)
            )
          )
        }
      }

      // 4. MASS SLIDER
      ParameterSliderBlock(
        label = if (isPendulum) "Bob Mass (m)" else "Block Mass (m)",
        valueText = "${String.format("%.2f", currentMass)} kg",
        value = currentMass.toFloat(),
        valueRange = 0.50f..5.00f,
        accentColor = Color(0xFFA78BFA),
        sliderTag = "physics_mass_slider",
        onValueChange = { viewModel.setMass(it.toDouble()) }
      )

      // 5. MODE-SPECIFIC SLIDER: Initial Release Angle (Pendulum) or Spring Stiffness k (Spring-Mass)
      if (isPendulum) {
        ParameterSliderBlock(
          label = "Release Angle (θ₀)",
          valueText = "${String.format("%+.0f", uiState.pendulumParams.initialAngleDeg)}°",
          value = uiState.pendulumParams.initialAngleDeg.toFloat(),
          valueRange = -85f..85f,
          accentColor = Color(0xFF38BDF8),
          sliderTag = "physics_initial_angle_slider",
          onValueChange = { viewModel.setInitialPendulumAngle(it.toDouble()) }
        )
      } else {
        ParameterSliderBlock(
          label = "Spring Constant (k)",
          valueText = "${String.format("%.1f", uiState.springParams.springConstantNm)} N/m",
          value = uiState.springParams.springConstantNm.toFloat(),
          valueRange = 5.0f..60.0f,
          accentColor = Color(0xFF38BDF8),
          sliderTag = "physics_spring_constant_slider",
          onValueChange = { viewModel.setSpringConstant(it.toDouble()) }
        )
      }
    }
  }
}

@Composable
private fun ParameterSliderBlock(
  label: String,
  valueText: String,
  value: Float,
  valueRange: ClosedFloatingPointRange<Float>,
  accentColor: Color,
  sliderTag: String,
  onValueChange: (Float) -> Unit
) {
  Column(modifier = Modifier.fillMaxWidth()) {
    Row(
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
      modifier = Modifier.fillMaxWidth()
    ) {
      Text(
        text = label,
        color = Color(0xFFE2E8F0),
        fontWeight = FontWeight.SemiBold,
        fontSize = 12.5.sp
      )
      Surface(
        color = Color(0xFF061121),
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.45f)),
        shape = RoundedCornerShape(6.dp)
      ) {
        Text(
          text = valueText,
          color = accentColor,
          fontFamily = FontFamily.Monospace,
          fontWeight = FontWeight.Bold,
          fontSize = 11.5.sp,
          modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
        )
      }
    }
    Slider(
      value = value.coerceIn(valueRange.start, valueRange.endInclusive),
      onValueChange = onValueChange,
      valueRange = valueRange,
      colors = SliderDefaults.colors(
        thumbColor = accentColor,
        activeTrackColor = accentColor,
        inactiveTrackColor = Color(0xFF1E3A5F)
      ),
      modifier = Modifier
        .fillMaxWidth()
        .testTag(sliderTag)
    )
  }
}
