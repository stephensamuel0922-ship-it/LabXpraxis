package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.FastForward
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Thermostat
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.engine.adapter.KineticsReactionSimulationAdapter
import com.example.engine.model.GenericChemistrySimulationState
import com.example.engine.model.ParameterCategory
import com.example.engine.model.ReactionSimulationStatus
import com.example.engine.model.ReactionVisualState
import com.example.engine.model.SimulationParameter
import com.example.engine.model.SpeciesTelemetry
import com.example.engine.model.SubstancePhase
import com.example.engine.model.SubstanceRole
import com.example.engine.reaction.ChemicalReactionDefinition
import com.example.engine.reaction.ReactionCatalog
import com.example.ui.theme.analyticalColors

val SubstancePhase.symbol: String
  get() = when (this) {
    SubstancePhase.AQUEOUS -> "aq"
    SubstancePhase.LIQUID -> "l"
    SubstancePhase.GAS -> "g"
    SubstancePhase.SOLID -> "s"
  }

/**
 * Visual inspection sub-view modes for the generic reaction chamber section.
 */
enum class ChamberVisualMode(val label: String, val testTagId: String) {
  CHAMBER_VESSEL("Reaction Chamber", "mode_chamber_vessel"),
  SPECIES_DISTRIBUTION("Species Telemetry", "mode_species_distribution"),
  THERMODYNAMICS_HUD("Analytical Gauges", "mode_thermodynamics_hud")
}

/**
 * Generic Chemistry Simulation View Composable.
 *
 * Implements a universal, decoupled interface for hosting any chemistry simulation engine
 * conforming to [GenericChemistrySimulationState].
 * Features:
 * - Real-time continuous parameter adjustment sliders with discrete +/- tactile buttons
 * - Category-based filtering (Thermodynamics, Physical Chamber, Kinetics, Reagent Feed)
 * - Dynamic visual representation via [GenericReactionChamberCanvas]
 * - Telemetry monitors for species concentrations and molar extents
 * - Playback controls (Play, Pause, Step, Reset, Speed)
 * - Safety alert monitoring and observation event reporting
 */
@Composable
fun GenericChemistrySimulationView(
  modifier: Modifier = Modifier,
  simulationState: GenericChemistrySimulationState? = null
) {
  val scope = rememberCoroutineScope()
  val defaultAdapter = remember {
    KineticsReactionSimulationAdapter(ReactionCatalog.haberBoschAmmonia, scope)
  }
  val activeSim: GenericChemistrySimulationState = simulationState ?: defaultAdapter

  val visualState by activeSim.visualState.collectAsState()
  val parameters by activeSim.parameters.collectAsState()
  val speciesTelemetry by activeSim.speciesTelemetry.collectAsState()
  val isRunning by activeSim.isRunning.collectAsState()
  val timeElapsed by activeSim.timeElapsedSeconds.collectAsState()

  var selectedCategory by remember { mutableStateOf(ParameterCategory.ALL) }
  var visualMode by remember { mutableStateOf(ChamberVisualMode.CHAMBER_VESSEL) }
  var selectedReactionId by remember { mutableStateOf(ReactionCatalog.haberBoschAmmonia.id) }

  val analytical = MaterialTheme.analyticalColors

  Column(
    modifier = modifier
      .fillMaxWidth()
      .testTag("generic_chemistry_simulation_view"),
    verticalArrangement = Arrangement.spacedBy(14.dp)
  ) {
    // 1. Simulation Title & Reaction Header Card
    Card(
      modifier = Modifier
        .fillMaxWidth()
        .testTag("generic_sim_header_card"),
      colors = CardDefaults.cardColors(containerColor = Color.White),
      border = androidx.compose.foundation.BorderStroke(1.dp, analytical.cardBorder),
      shape = RoundedCornerShape(12.dp)
    ) {
      Column(modifier = Modifier.padding(14.dp)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = activeSim.simulationTitle,
              style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.Bold,
                color = Color(0xFF0F172A)
              ),
              modifier = Modifier.testTag("generic_sim_title")
            )
            Text(
              text = activeSim.reactionTypeDisplayName.uppercase(),
              style = MaterialTheme.typography.labelSmall.copy(
                color = analytical.spectralCobalt,
                fontWeight = FontWeight.SemiBold,
                fontSize = 10.sp
              )
            )
          }

          // Status Badge
          StatusBadge(status = visualState.status, isExothermic = visualState.isExothermic)
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Chemical Equation Monospace Display
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(Color(0xFF0F172A))
            .border(1.dp, Color(0xFF1E293B), RoundedCornerShape(8.dp))
            .padding(horizontal = 12.dp, vertical = 8.dp)
            .testTag("generic_sim_equation_box")
        ) {
          Text(
            text = activeSim.reactionEquation,
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold,
            color = analytical.spectralAmber,
            fontSize = 13.sp,
            modifier = Modifier.testTag("generic_sim_equation_text")
          )
        }

        Spacer(modifier = Modifier.height(6.dp))

        Text(
          text = activeSim.description,
          style = MaterialTheme.typography.bodySmall.copy(
            color = Color(0xFF475569),
            fontSize = 11.sp,
            lineHeight = 15.sp
          )
        )

        // Reaction Presets Bar (If standard adapter is used)
        if (activeSim is KineticsReactionSimulationAdapter) {
          Spacer(modifier = Modifier.height(10.dp))
          Text(
            text = "SELECT REACTION MODEL:",
            style = MaterialTheme.typography.labelSmall.copy(
              fontWeight = FontWeight.Bold,
              color = Color(0xFF64748B),
              fontSize = 9.sp
            )
          )
          Spacer(modifier = Modifier.height(4.dp))
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
          ) {
            ReactionCatalog.allReactions.forEach { rxn ->
              val isSelected = rxn.id == selectedReactionId
              Box(
                modifier = Modifier
                  .clip(RoundedCornerShape(6.dp))
                  .background(if (isSelected) analytical.spectralCobalt else Color(0xFFF1F5F9))
                  .border(
                    1.dp,
                    if (isSelected) analytical.spectralCobalt else Color(0xFFCBD5E1),
                    RoundedCornerShape(6.dp)
                  )
                  .clickable {
                    selectedReactionId = rxn.id
                    activeSim.loadReaction(rxn)
                  }
                  .padding(horizontal = 10.dp, vertical = 6.dp)
                  .testTag("rxn_preset_${rxn.id}")
              ) {
                Text(
                  text = rxn.title,
                  style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                    color = if (isSelected) Color.White else Color(0xFF334155),
                    fontSize = 10.sp
                  )
                )
              }
            }
          }
        }
      }
    }

    // 2. Safety Alert Banner (if threshold exceeded)
    if (visualState.safetyAlert != null) {
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .clip(RoundedCornerShape(10.dp))
          .background(Color(0xFFFEF2F2))
          .border(1.5.dp, analytical.spectralCrimson, RoundedCornerShape(10.dp))
          .padding(12.dp)
          .testTag("generic_sim_safety_alert_banner")
      ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(
            imageVector = Icons.Default.Warning,
            contentDescription = "Safety Alert",
            tint = analytical.spectralCrimson,
            modifier = Modifier.size(24.dp)
          )
          Spacer(modifier = Modifier.width(10.dp))
          Column {
            Text(
              text = "SAFETY ALERT: THERMAL / PRESSURE THRESHOLD EXCEEDED",
              style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.Bold,
                color = analytical.spectralCrimson
              )
            )
            Text(
              text = visualState.safetyAlert ?: "",
              style = MaterialTheme.typography.bodySmall.copy(
                color = Color(0xFF991B1B),
                fontSize = 11.sp
              )
            )
          }
        }
      }
    }

    // 3. Chamber Visual Section with Mode Selector
    Card(
      modifier = Modifier
        .fillMaxWidth()
        .testTag("generic_sim_chamber_card"),
      colors = CardDefaults.cardColors(containerColor = Color.White),
      border = androidx.compose.foundation.BorderStroke(1.dp, analytical.cardBorder),
      shape = RoundedCornerShape(12.dp)
    ) {
      Column(modifier = Modifier.padding(14.dp)) {
        // Mode Selector Tabs
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(Color(0xFFE2E8F0))
            .padding(3.dp),
          horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
          ChamberVisualMode.values().forEach { mode ->
            val isSelected = visualMode == mode
            Box(
              modifier = Modifier
                .weight(1f)
                .clip(RoundedCornerShape(6.dp))
                .background(if (isSelected) Color(0xFF0F172A) else Color.Transparent)
                .clickable { visualMode = mode }
                .padding(vertical = 8.dp)
                .testTag(mode.testTagId),
              contentAlignment = Alignment.Center
            ) {
              Text(
                text = mode.label,
                style = MaterialTheme.typography.labelSmall.copy(
                  fontWeight = FontWeight.Bold,
                  color = if (isSelected) Color.White else Color(0xFF334155),
                  fontSize = 10.sp
                )
              )
            }
          }
        }

        Spacer(modifier = Modifier.height(12.dp))

        when (visualMode) {
          ChamberVisualMode.CHAMBER_VESSEL -> {
            // Live Canvas Chamber
            GenericReactionChamberCanvas(
              visualState = visualState,
              modifier = Modifier
                .fillMaxWidth()
                .height(260.dp),
              isPistonVessel = visualState.activePhases.contains(SubstancePhase.GAS)
            )

            // Dynamic Observation Log Chips
            if (visualState.activeObservationEvents.isNotEmpty()) {
              Spacer(modifier = Modifier.height(8.dp))
              Text(
                text = "ACTIVE OBSERVATION PHENOMENA:",
                style = MaterialTheme.typography.labelSmall.copy(
                  fontWeight = FontWeight.Bold,
                  color = Color(0xFF64748B),
                  fontSize = 9.sp
                )
              )
              Spacer(modifier = Modifier.height(4.dp))
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
              ) {
                visualState.activeObservationEvents.forEach { obs ->
                  Box(
                    modifier = Modifier
                      .clip(RoundedCornerShape(6.dp))
                      .background(Color(0xFFF0FDF4))
                      .border(1.dp, Color(0xFF86EFAC), RoundedCornerShape(6.dp))
                      .padding(horizontal = 8.dp, vertical = 4.dp)
                  ) {
                    Text(
                      text = "• $obs",
                      style = MaterialTheme.typography.labelSmall.copy(
                        color = Color(0xFF166534),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Medium
                      )
                    )
                  }
                }
              }
            }
          }

          ChamberVisualMode.SPECIES_DISTRIBUTION -> {
            // Species Progress Telemetry Breakdown
            SpeciesTelemetryList(speciesList = speciesTelemetry)
          }

          ChamberVisualMode.THERMODYNAMICS_HUD -> {
            // Detailed Analytical Readings
            ThermodynamicsHudPanel(visualState = visualState)
          }
        }
      }
    }

    // 4. Playback & Simulation Execution Controls
    Card(
      modifier = Modifier
        .fillMaxWidth()
        .testTag("generic_sim_controls_card"),
      colors = CardDefaults.cardColors(containerColor = Color.White),
      border = androidx.compose.foundation.BorderStroke(1.dp, analytical.cardBorder),
      shape = RoundedCornerShape(12.dp)
    ) {
      Column(modifier = Modifier.padding(14.dp)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          // Time ticker
          Column {
            Text(
              text = "ELAPSED TIME",
              style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.Bold,
                color = Color(0xFF64748B),
                fontSize = 9.sp
              )
            )
            Text(
              text = String.format("t = %.1f s", timeElapsed),
              fontFamily = FontFamily.Monospace,
              fontWeight = FontWeight.Bold,
              color = Color(0xFF0F172A),
              fontSize = 15.sp,
              modifier = Modifier.testTag("generic_sim_elapsed_time")
            )
          }

          // Reaction Extent Progress
          Column(horizontalAlignment = Alignment.End) {
            Text(
              text = "CONVERSION EXTENT",
              style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.Bold,
                color = Color(0xFF64748B),
                fontSize = 9.sp
              )
            )
            Text(
              text = String.format("%.1f%%", visualState.progressFraction * 100f),
              fontFamily = FontFamily.Monospace,
              fontWeight = FontWeight.Bold,
              color = analytical.spectralEmerald,
              fontSize = 15.sp,
              modifier = Modifier.testTag("generic_sim_progress_extent")
            )
          }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Progress bar
        LinearProgressIndicator(
          progress = { visualState.progressFraction },
          modifier = Modifier
            .fillMaxWidth()
            .height(8.dp)
            .clip(RoundedCornerShape(4.dp))
            .testTag("generic_sim_progress_bar"),
          color = analytical.spectralEmerald,
          trackColor = Color(0xFFE2E8F0)
        )

        Spacer(modifier = Modifier.height(14.dp))

        // Action Buttons Row (Min 48dp touch targets)
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalAlignment = Alignment.CenterVertically
        ) {
          // Play / Pause Button
          Button(
            onClick = {
              if (isRunning) activeSim.pause() else activeSim.play()
            },
            modifier = Modifier
              .weight(1.3f)
              .height(48.dp)
              .testTag("generic_sim_play_pause_button"),
            colors = ButtonDefaults.buttonColors(
              containerColor = if (isRunning) analytical.spectralAmber else analytical.spectralCobalt
            ),
            shape = RoundedCornerShape(8.dp)
          ) {
            Icon(
              imageVector = if (isRunning) Icons.Default.Pause else Icons.Default.PlayArrow,
              contentDescription = if (isRunning) "Pause" else "Play",
              tint = Color.White
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = if (isRunning) "PAUSE" else "RUN SIM",
              fontWeight = FontWeight.Bold,
              color = Color.White,
              fontSize = 12.sp
            )
          }

          // Step Forward Button (+0.2s)
          Button(
            onClick = { activeSim.step(0.2) },
            modifier = Modifier
              .weight(1f)
              .height(48.dp)
              .testTag("generic_sim_step_button"),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF1F5F9)),
            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFCBD5E1)),
            shape = RoundedCornerShape(8.dp)
          ) {
            Icon(
              imageVector = Icons.Default.FastForward,
              contentDescription = "Step +0.2s",
              tint = Color(0xFF334155)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
              text = "+0.2s",
              fontWeight = FontWeight.Bold,
              color = Color(0xFF334155),
              fontSize = 11.sp
            )
          }

          // Reset Button
          Button(
            onClick = { activeSim.reset() },
            modifier = Modifier
              .weight(1f)
              .height(48.dp)
              .testTag("generic_sim_reset_button"),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF1F5F9)),
            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFCBD5E1)),
            shape = RoundedCornerShape(8.dp)
          ) {
            Icon(
              imageVector = Icons.Default.Refresh,
              contentDescription = "Reset Simulation",
              tint = Color(0xFF64748B)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
              text = "RESET",
              fontWeight = FontWeight.Bold,
              color = Color(0xFF64748B),
              fontSize = 11.sp
            )
          }
        }
      }
    }

    // 5. Real-Time Parameter Adjustment Deck
    Card(
      modifier = Modifier
        .fillMaxWidth()
        .testTag("generic_sim_parameters_card"),
      colors = CardDefaults.cardColors(containerColor = Color.White),
      border = androidx.compose.foundation.BorderStroke(1.dp, analytical.cardBorder),
      shape = RoundedCornerShape(12.dp)
    ) {
      Column(modifier = Modifier.padding(14.dp)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
              imageVector = Icons.Default.Tune,
              contentDescription = "Parameters",
              tint = analytical.spectralCobalt,
              modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = "REAL-TIME PARAMETER ADJUSTMENTS",
              style = MaterialTheme.typography.titleSmall.copy(
                fontWeight = FontWeight.Bold,
                color = Color(0xFF0F172A)
              )
            )
          }

          Text(
            text = "${parameters.size} Controls",
            style = MaterialTheme.typography.labelSmall.copy(
              color = Color(0xFF64748B),
              fontWeight = FontWeight.SemiBold
            )
          )
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Parameter Category Filter Chips
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
          ParameterCategory.values().forEach { category ->
            val isSelected = selectedCategory == category
            Box(
              modifier = Modifier
                .clip(RoundedCornerShape(6.dp))
                .background(if (isSelected) analytical.spectralCobalt else Color(0xFFF1F5F9))
                .border(
                  1.dp,
                  if (isSelected) analytical.spectralCobalt else Color(0xFFCBD5E1),
                  RoundedCornerShape(6.dp)
                )
                .clickable { selectedCategory = category }
                .padding(horizontal = 10.dp, vertical = 6.dp)
                .testTag("param_cat_${category.name.lowercase()}"),
              contentAlignment = Alignment.Center
            ) {
              Text(
                text = category.displayName,
                style = MaterialTheme.typography.labelSmall.copy(
                  fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                  color = if (isSelected) Color.White else Color(0xFF334155),
                  fontSize = 10.sp
                )
              )
            }
          }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Filtered Parameter List
        val filteredParams = parameters.filter {
          selectedCategory == ParameterCategory.ALL || it.category == selectedCategory
        }

        if (filteredParams.isEmpty()) {
          Box(
            modifier = Modifier
              .fillMaxWidth()
              .padding(vertical = 16.dp),
            contentAlignment = Alignment.Center
          ) {
            Text(
              text = "No parameters available for this category.",
              style = MaterialTheme.typography.bodySmall.copy(color = Color(0xFF94A3B8))
            )
          }
        } else {
          Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            filteredParams.forEach { param ->
              SimulationParameterControlCard(parameter = param)
            }
          }
        }
      }
    }

    // 6. Learn From MIT - Free Section
    LearnFromMitSection(
      experimentTitle = activeSim.simulationTitle,
      departmentName = "Chemistry"
    )
  }
}

/**
 * Individual parameter control card with tactile +/- step buttons, continuous slider,
 * range boundaries, and parameter description.
 */
@Composable
fun SimulationParameterControlCard(
  parameter: SimulationParameter,
  modifier: Modifier = Modifier
) {
  val analytical = MaterialTheme.analyticalColors

  Card(
    modifier = modifier
      .fillMaxWidth()
      .testTag("param_card_${parameter.id}"),
    colors = CardDefaults.cardColors(containerColor = Color(0xFFF8FAFC)),
    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE2E8F0)),
    shape = RoundedCornerShape(10.dp)
  ) {
    Column(modifier = Modifier.padding(12.dp)) {
      // Header: Name, Unit Badge & Locked indicator
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = parameter.name,
            style = MaterialTheme.typography.labelMedium.copy(
              fontWeight = FontWeight.Bold,
              color = Color(0xFF1E293B)
            )
          )
          if (parameter.description.isNotBlank()) {
            Text(
              text = parameter.description,
              style = MaterialTheme.typography.bodySmall.copy(
                color = Color(0xFF64748B),
                fontSize = 10.sp,
                lineHeight = 13.sp
              )
            )
          }
        }

        Spacer(modifier = Modifier.width(8.dp))

        // Formatted Value Badge
        Box(
          modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(Color(0xFF0F172A))
            .padding(horizontal = 10.dp, vertical = 5.dp)
            .testTag("param_value_${parameter.id}")
        ) {
          Text(
            text = parameter.formattedValue,
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold,
            color = analytical.spectralCyan,
            fontSize = 12.sp
          )
        }
      }

      Spacer(modifier = Modifier.height(10.dp))

      // Slider & Tactile +/- Buttons Row
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
      ) {
        // Minus Button
        IconButton(
          onClick = {
            val nextVal = (parameter.currentValue - parameter.step)
              .coerceIn(parameter.minValue, parameter.maxValue)
            parameter.onValueChange(nextVal)
          },
          enabled = !parameter.isLocked && parameter.currentValue > parameter.minValue,
          modifier = Modifier
            .size(48.dp)
            .testTag("param_minus_${parameter.id}")
        ) {
          Box(
            modifier = Modifier
              .size(32.dp)
              .clip(CircleShape)
              .background(Color(0xFFE2E8F0)),
            contentAlignment = Alignment.Center
          ) {
            Icon(
              imageVector = Icons.Default.Remove,
              contentDescription = "Decrease ${parameter.name}",
              tint = Color(0xFF334155),
              modifier = Modifier.size(18.dp)
            )
          }
        }

        // Continuous Slider
        Slider(
          value = parameter.currentValue.toFloat(),
          onValueChange = { newVal ->
            parameter.onValueChange(newVal.toDouble())
          },
          valueRange = parameter.minValue.toFloat()..parameter.maxValue.toFloat(),
          enabled = !parameter.isLocked,
          modifier = Modifier
            .weight(1f)
            .padding(horizontal = 6.dp)
            .testTag("param_slider_${parameter.id}"),
          colors = SliderDefaults.colors(
            thumbColor = analytical.spectralCobalt,
            activeTrackColor = analytical.spectralCobalt,
            inactiveTrackColor = Color(0xFFCBD5E1)
          )
        )

        // Plus Button
        IconButton(
          onClick = {
            val nextVal = (parameter.currentValue + parameter.step)
              .coerceIn(parameter.minValue, parameter.maxValue)
            parameter.onValueChange(nextVal)
          },
          enabled = !parameter.isLocked && parameter.currentValue < parameter.maxValue,
          modifier = Modifier
            .size(48.dp)
            .testTag("param_plus_${parameter.id}")
        ) {
          Box(
            modifier = Modifier
              .size(32.dp)
              .clip(CircleShape)
              .background(Color(0xFFE2E8F0)),
            contentAlignment = Alignment.Center
          ) {
            Icon(
              imageVector = Icons.Default.Add,
              contentDescription = "Increase ${parameter.name}",
              tint = Color(0xFF334155),
              modifier = Modifier.size(18.dp)
            )
          }
        }
      }

      // Min / Max labels
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
      ) {
        Text(
          text = "Min: ${parameter.minValue} ${parameter.unit}",
          style = MaterialTheme.typography.labelSmall.copy(color = Color(0xFF94A3B8), fontSize = 9.sp)
        )
        Text(
          text = "Max: ${parameter.maxValue} ${parameter.unit}",
          style = MaterialTheme.typography.labelSmall.copy(color = Color(0xFF94A3B8), fontSize = 9.sp)
        )
      }
    }
  }
}

/**
 * Detailed breakdown of species concentrations, moles, and progress extents.
 */
@Composable
fun SpeciesTelemetryList(speciesList: List<SpeciesTelemetry>) {
  val analytical = MaterialTheme.analyticalColors

  Column(
    modifier = Modifier
      .fillMaxWidth()
      .testTag("species_telemetry_list"),
    verticalArrangement = Arrangement.spacedBy(8.dp)
  ) {
    Text(
      text = "SPECIES CONCENTRATIONS & STOICHIOMETRIC PROGRESS",
      style = MaterialTheme.typography.labelSmall.copy(
        fontWeight = FontWeight.Bold,
        color = Color(0xFF64748B),
        fontSize = 9.sp
      )
    )

    speciesList.forEach { species ->
      Card(
        modifier = Modifier
          .fillMaxWidth()
          .testTag("species_item_${species.formula}"),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFF8FAFC)),
        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE2E8F0)),
        shape = RoundedCornerShape(8.dp)
      ) {
        Column(modifier = Modifier.padding(10.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Box(
                modifier = Modifier
                  .size(12.dp)
                  .clip(CircleShape)
                  .background(species.color)
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text(
                text = species.formula,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF0F172A),
                fontSize = 13.sp
              )
              Spacer(modifier = Modifier.width(4.dp))
              Text(
                text = "(${species.phase.symbol})",
                style = MaterialTheme.typography.labelSmall.copy(color = Color(0xFF64748B), fontSize = 10.sp)
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text(
                text = species.name,
                style = MaterialTheme.typography.bodySmall.copy(color = Color(0xFF475569), fontSize = 10.sp)
              )
            }

            // Role Badge (Reactant vs Product)
            Box(
              modifier = Modifier
                .clip(RoundedCornerShape(4.dp))
                .background(
                  if (species.isReactant) Color(0xFFE0F2FE) else Color(0xFFDCFCE7)
                )
                .padding(horizontal = 6.dp, vertical = 2.dp)
            ) {
              Text(
                text = species.role.name,
                style = MaterialTheme.typography.labelSmall.copy(
                  fontWeight = FontWeight.Bold,
                  color = if (species.isReactant) analytical.spectralCobalt else analytical.spectralEmerald,
                  fontSize = 9.sp
                )
              )
            }
          }

          Spacer(modifier = Modifier.height(6.dp))

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
          ) {
            Text(
              text = String.format("[M] = %.3f M", species.concentrationMolar),
              fontFamily = FontFamily.Monospace,
              fontWeight = FontWeight.SemiBold,
              color = Color(0xFF1E293B),
              fontSize = 11.sp
            )
            Text(
              text = String.format("n = %.3f mol", species.currentMoles),
              fontFamily = FontFamily.Monospace,
              fontWeight = FontWeight.SemiBold,
              color = Color(0xFF64748B),
              fontSize = 11.sp
            )
          }

          Spacer(modifier = Modifier.height(6.dp))

          // Fraction bar
          val progressRatio = if (species.isReactant) {
            species.fractionRemaining
          } else {
            (species.currentMoles / (species.initialMoles.coerceAtLeast(0.01))).toFloat().coerceIn(0f, 1f)
          }

          LinearProgressIndicator(
            progress = { progressRatio },
            modifier = Modifier
              .fillMaxWidth()
              .height(6.dp)
              .clip(RoundedCornerShape(3.dp)),
            color = if (species.isReactant) analytical.spectralCobalt else analytical.spectralEmerald,
            trackColor = Color(0xFFE2E8F0)
          )
        }
      }
    }
  }
}

/**
 * Analytical telemetry HUD panel presenting thermal and physical chamber readings.
 */
@Composable
fun ThermodynamicsHudPanel(visualState: ReactionVisualState) {
  val analytical = MaterialTheme.analyticalColors

  Column(
    modifier = Modifier
      .fillMaxWidth()
      .testTag("thermodynamics_hud_panel"),
    verticalArrangement = Arrangement.spacedBy(10.dp)
  ) {
    Text(
      text = "ANALYTICAL THERMODYNAMICS & PHYSICAL VESSEL TELEMETRY",
      style = MaterialTheme.typography.labelSmall.copy(
        fontWeight = FontWeight.Bold,
        color = Color(0xFF64748B),
        fontSize = 9.sp
      )
    )

    // 2x2 Grid of Telemetry Readouts
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
      TelemetryMetricCard(
        title = "Temperature (T)",
        value = String.format("%.1f K", visualState.temperatureKelvin),
        subValue = String.format("%.1f °C", visualState.temperatureCelsius),
        color = analytical.spectralAmber,
        modifier = Modifier.weight(1f)
      )
      TelemetryMetricCard(
        title = "Pressure (P)",
        value = String.format("%.2f atm", visualState.pressureAtm),
        subValue = String.format("%.1f kPa", visualState.pressureAtm * 101.325),
        color = analytical.spectralCobalt,
        modifier = Modifier.weight(1f)
      )
    }

    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
      TelemetryMetricCard(
        title = "Vessel Volume (V)",
        value = String.format("%.2f L", visualState.vesselVolumeLiters),
        subValue = String.format("%.0f mL", visualState.vesselVolumeLiters * 1000.0),
        color = analytical.spectralCyan,
        modifier = Modifier.weight(1f)
      )
      TelemetryMetricCard(
        title = "Effervescence Rate",
        value = String.format("%.1f%%", visualState.effervescenceIntensity * 100f),
        subValue = if (visualState.effervescenceIntensity > 0.05f) "Gas bubbling active" else "Quiescent fluid",
        color = analytical.spectralEmerald,
        modifier = Modifier.weight(1f)
      )
    }

    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
      TelemetryMetricCard(
        title = "Solution Turbidity",
        value = String.format("%.1f%%", visualState.turbidity * 100f),
        subValue = if (visualState.turbidity > 0.1f) "Precipitate suspension" else "Optically clear",
        color = Color(0xFF94A3B8),
        modifier = Modifier.weight(1f)
      )
      TelemetryMetricCard(
        title = "Sediment Accumulation",
        value = String.format("%.1f%%", visualState.precipitateSedimentFraction * 100f),
        subValue = if (visualState.precipitateSedimentFraction > 0.01f) "Bottom crystal layer" else "No precipitate",
        color = analytical.spectralAmber,
        modifier = Modifier.weight(1f)
      )
    }
  }
}

@Composable
fun TelemetryMetricCard(
  title: String,
  value: String,
  subValue: String,
  color: Color,
  modifier: Modifier = Modifier
) {
  Card(
    modifier = modifier,
    colors = CardDefaults.cardColors(containerColor = Color(0xFFF8FAFC)),
    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE2E8F0)),
    shape = RoundedCornerShape(8.dp)
  ) {
    Column(modifier = Modifier.padding(10.dp)) {
      Text(
        text = title,
        style = MaterialTheme.typography.labelSmall.copy(color = Color(0xFF64748B), fontSize = 10.sp)
      )
      Spacer(modifier = Modifier.height(2.dp))
      Text(
        text = value,
        fontFamily = FontFamily.Monospace,
        fontWeight = FontWeight.Bold,
        color = color,
        fontSize = 14.sp
      )
      Text(
        text = subValue,
        style = MaterialTheme.typography.bodySmall.copy(color = Color(0xFF94A3B8), fontSize = 9.sp)
      )
    }
  }
}

/**
 * Status indicator badge with descriptive icon and high-contrast color styling.
 */
@Composable
fun StatusBadge(
  status: ReactionSimulationStatus,
  isExothermic: Boolean,
  modifier: Modifier = Modifier
) {
  val analytical = MaterialTheme.analyticalColors

  val (bgColor, textColor, label) = when (status) {
    ReactionSimulationStatus.READY -> Triple(Color(0xFFF1F5F9), Color(0xFF475569), "READY")
    ReactionSimulationStatus.RUNNING -> Triple(Color(0xFFE0F2FE), analytical.spectralCobalt, "RUNNING")
    ReactionSimulationStatus.PAUSED -> Triple(Color(0xFFFEF3C7), Color(0xFFB45309), "PAUSED")
    ReactionSimulationStatus.EQUILIBRIUM_REACHED -> Triple(Color(0xFFDCFCE7), analytical.spectralEmerald, "EQUILIBRIUM")
    ReactionSimulationStatus.REACTANTS_DEPLETED -> Triple(Color(0xFFF3E8FF), Color(0xFF7E22CE), "DEPLETED")
    ReactionSimulationStatus.THERMAL_RUNAWAY_WARNING -> Triple(Color(0xFFFEE2E2), analytical.spectralCrimson, "OVERHEAT")
    ReactionSimulationStatus.OVERPRESSURE_SHUTDOWN -> Triple(Color(0xFFFEE2E2), analytical.spectralCrimson, "OVERPRESSURE")
  }

  Box(
    modifier = modifier
      .clip(RoundedCornerShape(6.dp))
      .background(bgColor)
      .border(1.dp, textColor.copy(alpha = 0.4f), RoundedCornerShape(6.dp))
      .padding(horizontal = 8.dp, vertical = 4.dp)
      .testTag("generic_sim_status_badge"),
    contentAlignment = Alignment.Center
  ) {
    Text(
      text = label,
      style = MaterialTheme.typography.labelSmall.copy(
        fontWeight = FontWeight.Bold,
        color = textColor,
        fontSize = 10.sp
      )
    )
  }
}
