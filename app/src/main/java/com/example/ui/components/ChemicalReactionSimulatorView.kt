package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.material.icons.filled.Balance
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.FastForward
import androidx.compose.material.icons.filled.Grain
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Thermostat
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.engine.molecular.MolecularComposition
import com.example.engine.molecular.MolecularMassCalculator
import com.example.engine.reaction.ChemicalReactionDefinition
import com.example.engine.reaction.ChemicalReactionSimulator
import com.example.engine.reaction.ReactionCatalog
import com.example.engine.reaction.StoichiometrySolver
import com.example.ui.theme.analyticalColors
import kotlinx.coroutines.delay

enum class SimulatorViewTab {
  MOLECULAR_MASS,
  STOICHIOMETRY_PLANNER,
  REACTION_SIMULATION
}

/**
 * Interactive Chemical Reaction & Molecular Mass Simulator component.
 * Allows students to calculate molecular weights, analyze elemental mass fractions,
 * and simulate chemical reactions with real-time kinetics, stoichiometry, and thermodynamic controls.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ChemicalReactionSimulatorView(
  modifier: Modifier = Modifier
) {
  val analytical = MaterialTheme.analyticalColors
  var selectedTab by remember { mutableStateOf(SimulatorViewTab.MOLECULAR_MASS) }

  // Molecular Mass Calculator State
  var formulaInput by remember { mutableStateOf("Ca(OH)2") }
  val parsedComposition = remember(formulaInput) {
    MolecularMassCalculator.calculateOrNull(formulaInput)
  }

  // Reaction Simulator State
  val simulator = remember { ChemicalReactionSimulator(ReactionCatalog.haberBoschAmmonia) }
  val simSnapshot by simulator.snapshot.collectAsState()
  var isAutoRunning by remember { mutableStateOf(false) }

  // Auto-run simulation ticker
  LaunchedEffect(isAutoRunning) {
    while (isAutoRunning) {
      simulator.step(0.2)
      delay(100)
    }
  }

  Column(
    modifier = modifier
      .fillMaxWidth()
      .testTag("chemical_reaction_simulator_view")
  ) {
    // Tab Bar Switcher
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(12.dp))
        .background(MaterialTheme.colorScheme.surfaceVariant)
        .padding(4.dp),
      horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
      Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
          .weight(1f)
          .clip(RoundedCornerShape(8.dp))
          .background(
            if (selectedTab == SimulatorViewTab.MOLECULAR_MASS)
              MaterialTheme.colorScheme.primary
            else Color.Transparent
          )
          .clickable { selectedTab = SimulatorViewTab.MOLECULAR_MASS }
          .padding(vertical = 10.dp)
          .testTag("tab_molecular_mass_button")
      ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(
            imageVector = Icons.Default.Calculate,
            contentDescription = null,
            tint = if (selectedTab == SimulatorViewTab.MOLECULAR_MASS)
              MaterialTheme.colorScheme.onPrimary
            else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(16.dp)
          )
          Spacer(modifier = Modifier.width(4.dp))
          Text(
            text = "Molar Mass",
            style = MaterialTheme.typography.labelSmall.copy(
              fontWeight = FontWeight.Bold,
              fontSize = 11.sp,
              color = if (selectedTab == SimulatorViewTab.MOLECULAR_MASS)
                MaterialTheme.colorScheme.onPrimary
              else MaterialTheme.colorScheme.onSurfaceVariant
            )
          )
        }
      }

      Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
          .weight(1.2f)
          .clip(RoundedCornerShape(8.dp))
          .background(
            if (selectedTab == SimulatorViewTab.STOICHIOMETRY_PLANNER)
              MaterialTheme.colorScheme.primary
            else Color.Transparent
          )
          .clickable { selectedTab = SimulatorViewTab.STOICHIOMETRY_PLANNER }
          .padding(vertical = 10.dp)
          .testTag("tab_stoichiometry_planner_button")
      ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(
            imageVector = Icons.Default.Balance,
            contentDescription = null,
            tint = if (selectedTab == SimulatorViewTab.STOICHIOMETRY_PLANNER)
              MaterialTheme.colorScheme.onPrimary
            else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(16.dp)
          )
          Spacer(modifier = Modifier.width(4.dp))
          Text(
            text = "Stoichiometry & Lab",
            style = MaterialTheme.typography.labelSmall.copy(
              fontWeight = FontWeight.Bold,
              fontSize = 11.sp,
              color = if (selectedTab == SimulatorViewTab.STOICHIOMETRY_PLANNER)
                MaterialTheme.colorScheme.onPrimary
              else MaterialTheme.colorScheme.onSurfaceVariant
            )
          )
        }
      }

      Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
          .weight(1f)
          .clip(RoundedCornerShape(8.dp))
          .background(
            if (selectedTab == SimulatorViewTab.REACTION_SIMULATION)
              MaterialTheme.colorScheme.primary
            else Color.Transparent
          )
          .clickable { selectedTab = SimulatorViewTab.REACTION_SIMULATION }
          .padding(vertical = 10.dp)
          .testTag("tab_reaction_simulation_button")
      ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(
            imageVector = Icons.Default.Science,
            contentDescription = null,
            tint = if (selectedTab == SimulatorViewTab.REACTION_SIMULATION)
              MaterialTheme.colorScheme.onPrimary
            else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(16.dp)
          )
          Spacer(modifier = Modifier.width(4.dp))
          Text(
            text = "Kinetics Sim",
            style = MaterialTheme.typography.labelSmall.copy(
              fontWeight = FontWeight.Bold,
              fontSize = 11.sp,
              color = if (selectedTab == SimulatorViewTab.REACTION_SIMULATION)
                MaterialTheme.colorScheme.onPrimary
              else MaterialTheme.colorScheme.onSurfaceVariant
            )
          )
        }
      }
    }

    Spacer(modifier = Modifier.height(14.dp))

    when (selectedTab) {
      SimulatorViewTab.MOLECULAR_MASS -> {
        MolecularMassCalculatorPanel(
          formulaInput = formulaInput,
          onFormulaChange = { formulaInput = it },
          composition = parsedComposition
        )
      }
      SimulatorViewTab.STOICHIOMETRY_PLANNER -> {
        StoichiometricLabPlannerView(
          initialReaction = simulator.snapshot.value.reaction,
          onSendToSimulator = { reaction, reactantMoles ->
            simulator.loadReaction(reaction, reactantAmountsMoles = reactantMoles)
            selectedTab = SimulatorViewTab.REACTION_SIMULATION
            isAutoRunning = true
          }
        )
      }
      SimulatorViewTab.REACTION_SIMULATION -> {
        ReactionSimulationPanel(
          simulator = simulator,
          simSnapshot = simSnapshot,
          isAutoRunning = isAutoRunning,
          onToggleAutoRun = { isAutoRunning = !isAutoRunning }
        )
      }
    }

    Spacer(modifier = Modifier.height(16.dp))

    // Learn from MIT card for chemical reaction simulation results
    LearnFromMitSection(
      experimentTitle = "Chemical Kinetics & Stoichiometric Simulation",
      departmentName = "Chemistry"
    )
  }
}

/**
 * Interactive Molecular Mass Calculator Panel.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun MolecularMassCalculatorPanel(
  formulaInput: String,
  onFormulaChange: (String) -> Unit,
  composition: MolecularComposition?
) {
  val analytical = MaterialTheme.analyticalColors
  val presetFormulas = listOf(
    "H2O", "NaCl", "CO2", "H2SO4", "Ca(OH)2", "C6H12O6", "Fe2(SO4)3", "KMnO4", "CuSO4*5H2O", "Pb(NO3)2"
  )

  Card(
    modifier = Modifier
      .fillMaxWidth()
      .testTag("molecular_mass_calculator_card"),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    shape = RoundedCornerShape(14.dp),
    border = androidx.compose.foundation.BorderStroke(1.dp, analytical.cardBorder)
  ) {
    Column(modifier = Modifier.padding(16.dp)) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
          contentAlignment = Alignment.Center,
          modifier = Modifier
            .size(32.dp)
            .clip(CircleShape)
            .background(analytical.spectralCyan.copy(alpha = 0.2f))
        ) {
          Icon(
            imageVector = Icons.Default.Calculate,
            contentDescription = null,
            tint = analytical.spectralCyan,
            modifier = Modifier.size(18.dp)
          )
        }
        Spacer(modifier = Modifier.width(10.dp))
        Column {
          Text(
            text = "MOLECULAR MASS CALCULATOR",
            style = MaterialTheme.typography.labelSmall.copy(
              fontFamily = FontFamily.Monospace,
              fontWeight = FontWeight.Bold,
              letterSpacing = 1.sp,
              color = analytical.spectralCyan
            )
          )
          Text(
            text = "IUPAC Atomic Weight Parsing with Elemental Mass Percentage",
            style = MaterialTheme.typography.bodySmall.copy(
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              fontSize = 11.sp
            )
          )
        }
      }

      Spacer(modifier = Modifier.height(14.dp))

      // Input field
      OutlinedTextField(
        value = formulaInput,
        onValueChange = onFormulaChange,
        label = { Text("Chemical Formula (e.g. Ca(OH)2, H2SO4, CuSO4*5H2O)") },
        modifier = Modifier
          .fillMaxWidth()
          .testTag("chemical_formula_input_field"),
        singleLine = true
      )

      Spacer(modifier = Modifier.height(10.dp))

      // Preset formula chips
      Text(
        text = "Quick Presets:",
        style = MaterialTheme.typography.labelSmall.copy(
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          fontWeight = FontWeight.Medium
        )
      )
      Spacer(modifier = Modifier.height(6.dp))
      FlowRow(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
        modifier = Modifier.fillMaxWidth()
      ) {
        presetFormulas.forEach { preset ->
          val isSelected = formulaInput.trim().equals(preset, ignoreCase = true)
          Box(
            modifier = Modifier
              .clip(RoundedCornerShape(6.dp))
              .background(
                if (isSelected) analytical.spectralCyan.copy(alpha = 0.25f)
                else MaterialTheme.colorScheme.surfaceVariant
              )
              .border(
                width = 1.dp,
                color = if (isSelected) analytical.spectralCyan else analytical.cardBorder,
                shape = RoundedCornerShape(6.dp)
              )
              .clickable { onFormulaChange(preset) }
              .padding(horizontal = 8.dp, vertical = 4.dp)
              .testTag("preset_formula_chip_$preset")
          ) {
            Text(
              text = MolecularMassCalculator.toSubscriptFormula(preset),
              style = MaterialTheme.typography.labelSmall.copy(
                fontFamily = FontFamily.Monospace,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                color = if (isSelected) analytical.spectralCyan else MaterialTheme.colorScheme.onSurface
              )
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(16.dp))

      // Calculation Result or Error
      if (composition != null) {
        Card(
          colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f)
          ),
          shape = RoundedCornerShape(12.dp),
          border = androidx.compose.foundation.BorderStroke(1.dp, analytical.highContrastBorder),
          modifier = Modifier
            .fillMaxWidth()
            .testTag("molecular_mass_result_card")
        ) {
          Column(modifier = Modifier.padding(14.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Column {
                Text(
                  text = composition.formattedFormula,
                  style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp,
                    color = MaterialTheme.colorScheme.primary
                  )
                )
                Text(
                  text = "${composition.totalAtoms} atoms total in molecule",
                  style = MaterialTheme.typography.bodySmall.copy(
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                  )
                )
              }

              Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                  .clip(RoundedCornerShape(8.dp))
                  .background(analytical.digitalDisplayBg)
                  .border(1.dp, analytical.spectralCyan, RoundedCornerShape(8.dp))
                  .padding(horizontal = 12.dp, vertical = 8.dp)
              ) {
                Text(
                  text = composition.formattedMass,
                  style = MaterialTheme.typography.titleMedium.copy(
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    color = analytical.digitalDisplayText
                  )
                )
              }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
              text = "ELEMENTAL COMPOSITION & MASS FRACTION",
              style = MaterialTheme.typography.labelSmall.copy(
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                color = analytical.spectralAmber
              )
            )

            Spacer(modifier = Modifier.height(8.dp))

            composition.elements.forEachIndexed { index, item ->
              val barColor = analytical.dataSeries[index % analytical.dataSeries.size]
              Column(modifier = Modifier.padding(vertical = 4.dp)) {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically
                ) {
                  Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                      contentAlignment = Alignment.Center,
                      modifier = Modifier
                        .size(26.dp)
                        .clip(CircleShape)
                        .background(barColor.copy(alpha = 0.2f))
                        .border(1.dp, barColor, CircleShape)
                    ) {
                      Text(
                        text = item.element.symbol,
                        style = MaterialTheme.typography.labelSmall.copy(
                          fontWeight = FontWeight.Bold,
                          fontSize = 11.sp,
                          color = barColor
                        )
                      )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                      text = "${item.element.name} (${item.atomCount} × ${item.element.atomicMass})",
                      style = MaterialTheme.typography.bodySmall.copy(
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Medium
                      )
                    )
                  }

                  Text(
                    text = "${item.massContributionGPerMol} g/mol (${item.massPercentage}%)",
                    style = MaterialTheme.typography.labelSmall.copy(
                      fontFamily = FontFamily.Monospace,
                      fontWeight = FontWeight.Bold,
                      color = MaterialTheme.colorScheme.onSurface
                    )
                  )
                }

                Spacer(modifier = Modifier.height(4.dp))
                LinearProgressIndicator(
                  progress = { (item.massPercentage / 100.0).toFloat().coerceIn(0f, 1f) },
                  modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp)),
                  color = barColor,
                  trackColor = MaterialTheme.colorScheme.surface
                )
              }
            }
          }
        }
      } else {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.3f))
            .padding(10.dp)
        ) {
          Icon(
            imageVector = Icons.Default.Warning,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.error,
            modifier = Modifier.size(18.dp)
          )
          Spacer(modifier = Modifier.width(8.dp))
          Text(
            text = "Invalid or unparseable formula. Check chemical element symbols (e.g. Ca, Fe, O) and bracket matching.",
            style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.error)
          )
        }
      }
    }
  }
}

/**
 * Interactive Reaction Simulation Panel.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ReactionSimulationPanel(
  simulator: ChemicalReactionSimulator,
  simSnapshot: com.example.engine.reaction.ReactionSimulationSnapshot,
  isAutoRunning: Boolean,
  onToggleAutoRun: () -> Unit
) {
  val analytical = MaterialTheme.analyticalColors
  val catalog = ReactionCatalog.allReactions
  var selectedReactionId by remember { mutableStateOf(catalog.first().id) }

  Card(
    modifier = Modifier
      .fillMaxWidth()
      .testTag("chemical_reaction_simulation_card"),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    shape = RoundedCornerShape(14.dp),
    border = androidx.compose.foundation.BorderStroke(1.dp, analytical.cardBorder)
  ) {
    Column(modifier = Modifier.padding(16.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Column {
          Text(
            text = "REACTION KINETICS SIMULATOR",
            style = MaterialTheme.typography.labelSmall.copy(
              fontFamily = FontFamily.Monospace,
              fontWeight = FontWeight.Bold,
              letterSpacing = 1.sp,
              color = analytical.spectralEmerald
            )
          )
          Text(
            text = "Arrhenius Rate Laws, Stoichiometry & Le Chatelier Shifts",
            style = MaterialTheme.typography.bodySmall.copy(
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              fontSize = 11.sp
            )
          )
        }

        Box(
          contentAlignment = Alignment.Center,
          modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(
              if (simSnapshot.isEquilibrium) analytical.spectralEmerald.copy(alpha = 0.2f)
              else analytical.spectralCyan.copy(alpha = 0.2f)
            )
            .border(
              1.dp,
              if (simSnapshot.isEquilibrium) analytical.spectralEmerald else analytical.spectralCyan,
              RoundedCornerShape(6.dp)
            )
            .padding(horizontal = 8.dp, vertical = 4.dp)
        ) {
          Text(
            text = if (simSnapshot.isEquilibrium) "EQUILIBRIUM" else "ACTIVE RUN",
            style = MaterialTheme.typography.labelSmall.copy(
              fontFamily = FontFamily.Monospace,
              fontWeight = FontWeight.Bold,
              fontSize = 10.sp,
              color = if (simSnapshot.isEquilibrium) analytical.spectralEmerald else analytical.spectralCyan
            )
          )
        }
      }

      Spacer(modifier = Modifier.height(12.dp))

      // Reaction Catalog Chips
      Text(
        text = "Select Chemical Reaction:",
        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium)
      )
      Spacer(modifier = Modifier.height(6.dp))
      FlowRow(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
        modifier = Modifier.fillMaxWidth()
      ) {
        catalog.forEach { rx ->
          val isSelected = rx.id == selectedReactionId
          Box(
            modifier = Modifier
              .clip(RoundedCornerShape(6.dp))
              .background(
                if (isSelected) analytical.spectralEmerald.copy(alpha = 0.2f)
                else MaterialTheme.colorScheme.surfaceVariant
              )
              .border(
                width = 1.dp,
                color = if (isSelected) analytical.spectralEmerald else analytical.cardBorder,
                shape = RoundedCornerShape(6.dp)
              )
              .clickable {
                selectedReactionId = rx.id
                simulator.loadReaction(rx)
              }
              .padding(horizontal = 8.dp, vertical = 4.dp)
              .testTag("reaction_chip_${rx.id}")
          ) {
            Text(
              text = rx.title,
              style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                fontSize = 11.sp,
                color = if (isSelected) analytical.spectralEmerald else MaterialTheme.colorScheme.onSurface
              )
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(14.dp))

      // Balanced equation banner with mass conservation indicator
      Card(
        colors = CardDefaults.cardColors(
          containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
        ),
        shape = RoundedCornerShape(10.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, analytical.cardBorder),
        modifier = Modifier.fillMaxWidth()
      ) {
        Column(modifier = Modifier.padding(12.dp)) {
          Text(
            text = simSnapshot.reaction.equationString,
            style = MaterialTheme.typography.titleMedium.copy(
              fontWeight = FontWeight.Bold,
              fontFamily = FontFamily.Monospace,
              color = MaterialTheme.colorScheme.primary
            )
          )
          Spacer(modifier = Modifier.height(4.dp))
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
              imageVector = Icons.Default.CheckCircle,
              contentDescription = null,
              tint = analytical.spectralEmerald,
              modifier = Modifier.size(14.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
              text = "Mass Conserved: ${String.format("%.2f", simSnapshot.reaction.totalReactantStoichiometricMass)} g/mol Reactants ⇌ ${String.format("%.2f", simSnapshot.reaction.totalProductStoichiometricMass)} g/mol Products",
              style = MaterialTheme.typography.labelSmall.copy(
                fontFamily = FontFamily.Monospace,
                fontSize = 10.sp,
                color = analytical.spectralEmerald
              )
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(14.dp))

      // Telemetry row: Temperature, Pressure, Conversion, Net Rate
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        Box(
          modifier = Modifier
            .weight(1f)
            .clip(RoundedCornerShape(8.dp))
            .background(analytical.digitalDisplayBg)
            .border(1.dp, analytical.cardBorder, RoundedCornerShape(8.dp))
            .padding(8.dp)
        ) {
          Column {
            Text(
              text = "TEMP",
              style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 9.sp,
                color = analytical.spectralAmber
              )
            )
            Text(
              text = "${simSnapshot.temperatureCelsius} °C",
              style = MaterialTheme.typography.titleSmall.copy(
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                color = analytical.digitalDisplayText
              )
            )
          }
        }

        Box(
          modifier = Modifier
            .weight(1f)
            .clip(RoundedCornerShape(8.dp))
            .background(analytical.digitalDisplayBg)
            .border(1.dp, analytical.cardBorder, RoundedCornerShape(8.dp))
            .padding(8.dp)
        ) {
          Column {
            Text(
              text = "PRESSURE",
              style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 9.sp,
                color = analytical.spectralCobalt
              )
            )
            Text(
              text = "${simSnapshot.pressureAtm} atm",
              style = MaterialTheme.typography.titleSmall.copy(
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                color = analytical.digitalDisplayText
              )
            )
          }
        }

        Box(
          modifier = Modifier
            .weight(1f)
            .clip(RoundedCornerShape(8.dp))
            .background(analytical.digitalDisplayBg)
            .border(1.dp, analytical.cardBorder, RoundedCornerShape(8.dp))
            .padding(8.dp)
        ) {
          Column {
            Text(
              text = "YIELD",
              style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 9.sp,
                color = analytical.spectralEmerald
              )
            )
            Text(
              text = "${simSnapshot.conversionPercent}%",
              style = MaterialTheme.typography.titleSmall.copy(
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                color = analytical.digitalDisplayText
              )
            )
          }
        }

        Box(
          modifier = Modifier
            .weight(1f)
            .clip(RoundedCornerShape(8.dp))
            .background(analytical.digitalDisplayBg)
            .border(1.dp, analytical.cardBorder, RoundedCornerShape(8.dp))
            .padding(8.dp)
        ) {
          Column {
            Text(
              text = "TIME",
              style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 9.sp,
                color = analytical.spectralCyan
              )
            )
            Text(
              text = simSnapshot.formattedTime,
              style = MaterialTheme.typography.titleSmall.copy(
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                color = analytical.digitalDisplayText
              )
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(14.dp))

      // Species Concentration and Mass Live Bars
      Text(
        text = "SPECIES QUANTITIES (CONCENTRATION & MASS):",
        style = MaterialTheme.typography.labelSmall.copy(
          fontFamily = FontFamily.Monospace,
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.onSurface
        )
      )
      Spacer(modifier = Modifier.height(6.dp))

      simSnapshot.speciesMoles.forEach { (formula, moles) ->
        val conc = simSnapshot.speciesConcentrationsMolar[formula] ?: 0.0
        val grams = simSnapshot.speciesMassesGrams[formula] ?: 0.0
        val isReactant = simSnapshot.reaction.reactants.any { it.formula == formula }
        val barColor = if (isReactant) analytical.spectralCobalt else analytical.spectralEmerald

        Column(modifier = Modifier.padding(vertical = 3.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
          ) {
            Text(
              text = "${if (isReactant) "[Reactant]" else "[Product]"} $formula",
              style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace,
                color = if (isReactant) analytical.spectralCobalt else analytical.spectralEmerald
              )
            )
            Text(
              text = "${String.format("%.4f", conc)} M | ${String.format("%.2f", grams)} g",
              style = MaterialTheme.typography.labelSmall.copy(
                fontFamily = FontFamily.Monospace,
                color = MaterialTheme.colorScheme.onSurface
              )
            )
          }
          Spacer(modifier = Modifier.height(2.dp))
          LinearProgressIndicator(
            progress = { (conc / 2.0).toFloat().coerceIn(0f, 1f) },
            modifier = Modifier
              .fillMaxWidth()
              .height(5.dp)
              .clip(RoundedCornerShape(3.dp)),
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
          text = "Temperature: ${simSnapshot.temperatureCelsius} °C (${String.format("%.1f", simSnapshot.temperatureKelvin)} K)",
          style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium)
        )
      }
      Slider(
        value = simSnapshot.temperatureKelvin.toFloat(),
        onValueChange = { simulator.setTemperature(it.toDouble()) },
        valueRange = 250f..1000f,
        colors = SliderDefaults.colors(
          thumbColor = analytical.spectralAmber,
          activeTrackColor = analytical.spectralAmber
        ),
        modifier = Modifier.testTag("reaction_temperature_slider")
      )

      // Play / Pause / Step Controls
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
      ) {
        Button(
          onClick = onToggleAutoRun,
          colors = ButtonDefaults.buttonColors(
            containerColor = if (isAutoRunning) analytical.spectralAmber else analytical.spectralEmerald
          ),
          modifier = Modifier
            .weight(1.2f)
            .testTag("reaction_play_pause_button")
        ) {
          Icon(
            imageVector = if (isAutoRunning) Icons.Default.Pause else Icons.Default.PlayArrow,
            contentDescription = null,
            tint = Color.Black,
            modifier = Modifier.size(18.dp)
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            text = if (isAutoRunning) "Pause" else "Run Sim",
            color = Color.Black,
            fontWeight = FontWeight.Bold
          )
        }

        Button(
          onClick = { simulator.step(1.0) },
          colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
          modifier = Modifier
            .weight(1f)
            .testTag("reaction_step_button")
        ) {
          Icon(
            imageVector = Icons.Default.FastForward,
            contentDescription = null,
            modifier = Modifier.size(16.dp)
          )
          Spacer(modifier = Modifier.width(4.dp))
          Text(text = "Step +1s")
        }

        IconButton(
          onClick = {
            onToggleAutoRun.takeIf { isAutoRunning }?.invoke()
            simulator.reset()
          },
          modifier = Modifier.testTag("reaction_reset_button")
        ) {
          Icon(
            imageVector = Icons.Default.Refresh,
            contentDescription = "Reset Simulation"
          )
        }
      }

      // Observation events list
      if (simSnapshot.observationEvents.isNotEmpty()) {
        Spacer(modifier = Modifier.height(10.dp))
        Card(
          colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
          ),
          shape = RoundedCornerShape(8.dp),
          modifier = Modifier.fillMaxWidth()
        ) {
          Column(modifier = Modifier.padding(10.dp)) {
            Text(
              text = "OBSERVABLE PHENOMENA:",
              style = MaterialTheme.typography.labelSmall.copy(
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                fontSize = 10.sp,
                color = analytical.spectralCyan
              )
            )
            simSnapshot.observationEvents.takeLast(3).forEach { ev ->
              Text(
                text = "• $ev",
                style = MaterialTheme.typography.bodySmall.copy(
                  fontSize = 11.sp,
                  color = MaterialTheme.colorScheme.onSurface
                ),
                modifier = Modifier.padding(vertical = 1.dp)
              )
            }
          }
        }
      }
    }
  }
}
