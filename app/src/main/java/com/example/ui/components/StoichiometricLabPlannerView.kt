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
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Balance
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FastForward
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PrecisionManufacturing
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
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
import com.example.engine.reaction.ChemicalReactionDefinition
import com.example.engine.reaction.LabStoichiometryEngine
import com.example.engine.reaction.ReactionCatalog
import com.example.engine.reaction.TargetPlanningBasis
import com.example.ui.theme.analyticalColors

/**
 * Interactive Stoichiometry & Lab Experiment Recipe Planner.
 * Suggests exact stoichiometric ratios, reactant dispense masses, solution preparation volumes,
 * and green chemistry metrics for lab experiments.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun StoichiometricLabPlannerView(
  modifier: Modifier = Modifier,
  initialReaction: ChemicalReactionDefinition = ReactionCatalog.haberBoschAmmonia,
  onSendToSimulator: ((ChemicalReactionDefinition, Map<String, Double>) -> Unit)? = null
) {
  val analytical = MaterialTheme.analyticalColors
  val catalog = ReactionCatalog.allReactions

  var selectedReaction by remember { mutableStateOf(initialReaction) }
  var isCustomMode by remember { mutableStateOf(false) }
  var customEquationInput by remember { mutableStateOf("2 H2 + O2 -> 2 H2O") }
  var customParseError by remember { mutableStateOf<String?>(null) }

  // Target Planning Controls
  var planningBasis by remember { mutableStateOf(TargetPlanningBasis.PRODUCT_YIELD_MASS) }
  var targetAmount by remember { mutableDoubleStateOf(10.0) } // 10 grams default
  var excessBufferPercent by remember { mutableDoubleStateOf(5.0) } // 5% default excess for non-limiting reagents

  var selectedTargetEntity by remember(selectedReaction, planningBasis) {
    mutableStateOf(
      if (planningBasis == TargetPlanningBasis.PRODUCT_YIELD_MASS)
        selectedReaction.products.firstOrNull()?.formula ?: ""
      else
        selectedReaction.reactants.firstOrNull()?.formula ?: ""
    )
  }

  // Calculate Plan
  val experimentPlan = remember(selectedReaction, planningBasis, selectedTargetEntity, targetAmount, excessBufferPercent) {
    LabStoichiometryEngine.planExperiment(
      reaction = selectedReaction,
      targetBasis = planningBasis,
      targetEntityFormula = selectedTargetEntity,
      targetQuantity = targetAmount,
      excessPercentNonLimiting = excessBufferPercent,
      desiredProductFormula = selectedReaction.products.firstOrNull()?.formula ?: ""
    )
  }

  Column(
    modifier = modifier
      .fillMaxWidth()
      .testTag("stoichiometric_lab_planner_view"),
    verticalArrangement = Arrangement.spacedBy(14.dp)
  ) {
    // 1. Header & Reaction Selector Card
    Card(
      modifier = Modifier
        .fillMaxWidth()
        .testTag("stoichiometry_header_card"),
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
          Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
              contentAlignment = Alignment.Center,
              modifier = Modifier
                .size(34.dp)
                .clip(CircleShape)
                .background(analytical.spectralEmerald.copy(alpha = 0.2f))
            ) {
              Icon(
                imageVector = Icons.Default.Balance,
                contentDescription = null,
                tint = analytical.spectralEmerald,
                modifier = Modifier.size(20.dp)
              )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column {
              Text(
                text = "STOICHIOMETRY & LAB PLANNER",
                style = MaterialTheme.typography.labelSmall.copy(
                  fontFamily = FontFamily.Monospace,
                  fontWeight = FontWeight.Bold,
                  letterSpacing = 1.sp,
                  color = analytical.spectralEmerald
                )
              )
              Text(
                text = "Molecular Mass Ratios & Bench Recipe Suggestions",
                style = MaterialTheme.typography.bodySmall.copy(
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                  fontSize = 11.sp
                )
              )
            }
          }

          // Toggle Custom Equation vs Catalog
          OutlinedButton(
            onClick = {
              isCustomMode = !isCustomMode
              customParseError = null
            },
            shape = RoundedCornerShape(8.dp),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 10.dp, vertical = 4.dp),
            modifier = Modifier.testTag("toggle_custom_equation_button")
          ) {
            Icon(
              imageVector = if (isCustomMode) Icons.Default.Science else Icons.Default.Edit,
              contentDescription = null,
              modifier = Modifier.size(14.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
              text = if (isCustomMode) "Catalog Rxns" else "Custom Equation",
              style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, fontSize = 11.sp)
            )
          }
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (isCustomMode) {
          // Custom chemical equation input
          Column {
            OutlinedTextField(
              value = customEquationInput,
              onValueChange = {
                customEquationInput = it
                customParseError = null
              },
              label = { Text("Enter Balanced Equation (e.g. 2 H2 + O2 -> 2 H2O or CaCO3 + 2 HCl -> CaCl2 + H2O + CO2)") },
              modifier = Modifier
                .fillMaxWidth()
                .testTag("custom_equation_input_field"),
              singleLine = true
            )
            Spacer(modifier = Modifier.height(6.dp))
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Text(
                text = "Format: 'Reactants -> Products' (use '+' between species)",
                style = MaterialTheme.typography.labelSmall.copy(
                  fontSize = 10.sp,
                  color = MaterialTheme.colorScheme.onSurfaceVariant
                )
              )
              Button(
                onClick = {
                  val result = LabStoichiometryEngine.parseCustomReaction(customEquationInput)
                  result.onSuccess {
                    selectedReaction = it
                    customParseError = null
                    selectedTargetEntity = it.products.firstOrNull()?.formula ?: ""
                  }.onFailure {
                    customParseError = it.message ?: "Invalid equation syntax"
                  }
                },
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.testTag("parse_custom_equation_button")
              ) {
                Text("Calculate Ratios", fontSize = 11.sp, fontWeight = FontWeight.Bold)
              }
            }

            if (customParseError != null) {
              Spacer(modifier = Modifier.height(6.dp))
              Text(
                text = "⚠️ ${customParseError ?: ""}",
                style = MaterialTheme.typography.bodySmall.copy(color = analytical.spectralCrimson, fontSize = 11.sp)
              )
            }
          }
        } else {
          // Preset reaction chips
          Text(
            text = "Select Reaction from Laboratory Curriculum:",
            style = MaterialTheme.typography.labelSmall.copy(
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              fontWeight = FontWeight.Bold
            )
          )
          Spacer(modifier = Modifier.height(6.dp))
          FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
          ) {
            catalog.forEach { reaction ->
              val isSelected = reaction.id == selectedReaction.id
              Box(
                modifier = Modifier
                  .clip(RoundedCornerShape(8.dp))
                  .background(if (isSelected) analytical.spectralEmerald.copy(alpha = 0.2f) else MaterialTheme.colorScheme.surfaceVariant)
                  .border(
                    1.dp,
                    if (isSelected) analytical.spectralEmerald else Color.Transparent,
                    RoundedCornerShape(8.dp)
                  )
                  .clickable {
                    selectedReaction = reaction
                    selectedTargetEntity = if (planningBasis == TargetPlanningBasis.PRODUCT_YIELD_MASS)
                      reaction.products.firstOrNull()?.formula ?: ""
                    else
                      reaction.reactants.firstOrNull()?.formula ?: ""
                  }
                  .padding(horizontal = 10.dp, vertical = 6.dp)
                  .testTag("stoich_reaction_chip_${reaction.id}")
              ) {
                Text(
                  text = reaction.title,
                  style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                    color = if (isSelected) analytical.spectralEmerald else MaterialTheme.colorScheme.onSurface
                  )
                )
              }
            }
          }
        }
      }
    }

    // 2. Balanced Reaction & Molecular Masses Card
    Card(
      modifier = Modifier
        .fillMaxWidth()
        .testTag("stoichiometry_equation_card"),
      colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
      shape = RoundedCornerShape(14.dp),
      border = androidx.compose.foundation.BorderStroke(1.dp, analytical.cardBorder)
    ) {
      Column(modifier = Modifier.padding(16.dp)) {
        Text(
          text = "BALANCED CHEMICAL EQUATION & MOLECULAR WEIGHTS",
          style = MaterialTheme.typography.labelSmall.copy(
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold,
            color = analytical.spectralCobalt
          )
        )
        Spacer(modifier = Modifier.height(8.dp))

        // Equation Banner
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(analytical.digitalDisplayBg)
            .border(1.dp, analytical.cardBorder, RoundedCornerShape(10.dp))
            .padding(12.dp)
        ) {
          Column {
            Text(
              text = selectedReaction.equationString,
              style = MaterialTheme.typography.titleMedium.copy(
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                color = analytical.spectralCyan,
                fontSize = 15.sp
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
              Spacer(modifier = Modifier.width(6.dp))
              Text(
                text = "Mass Conserved: ${String.format("%.3f", selectedReaction.totalReactantStoichiometricMass)} g/mol ⇌ ${String.format("%.3f", selectedReaction.totalProductStoichiometricMass)} g/mol",
                style = MaterialTheme.typography.labelSmall.copy(
                  fontFamily = FontFamily.Monospace,
                  color = analytical.spectralEmerald,
                  fontWeight = FontWeight.Bold
                )
              )
            }
          }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Molecular Masses breakdown table chips
        Text(
          text = "Species Molecular Weights (g/mol):",
          style = MaterialTheme.typography.labelSmall.copy(
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontWeight = FontWeight.Bold
          )
        )
        Spacer(modifier = Modifier.height(6.dp))
        FlowRow(
          horizontalArrangement = Arrangement.spacedBy(6.dp),
          verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
          (selectedReaction.reactants + selectedReaction.products).forEach { species ->
            val isReactant = selectedReaction.reactants.any { it.formula == species.formula }
            Box(
              modifier = Modifier
                .clip(RoundedCornerShape(6.dp))
                .background(if (isReactant) analytical.spectralCobalt.copy(alpha = 0.15f) else analytical.spectralEmerald.copy(alpha = 0.15f))
                .border(
                  1.dp,
                  if (isReactant) analytical.spectralCobalt.copy(alpha = 0.5f) else analytical.spectralEmerald.copy(alpha = 0.5f),
                  RoundedCornerShape(6.dp)
                )
                .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
              Text(
                text = "${species.formula}: ${String.format("%.3f", species.molecularMassGPerMol)} g/mol",
                style = MaterialTheme.typography.labelSmall.copy(
                  fontFamily = FontFamily.Monospace,
                  fontSize = 11.sp,
                  fontWeight = FontWeight.Bold,
                  color = if (isReactant) analytical.spectralCobalt else analytical.spectralEmerald
                )
              )
            }
          }
        }
      }
    }

    // 3. Stoichiometric Ratios Breakdown Card (Molar & Mass)
    Card(
      modifier = Modifier
        .fillMaxWidth()
        .testTag("stoichiometric_ratios_summary_card"),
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
          Text(
            text = "THEORETICAL STOICHIOMETRIC RATIOS",
            style = MaterialTheme.typography.labelSmall.copy(
              fontFamily = FontFamily.Monospace,
              fontWeight = FontWeight.Bold,
              color = analytical.spectralAmber
            )
          )
          Text(
            text = "Mole & Mass Equivalence",
            style = MaterialTheme.typography.labelSmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 10.sp)
          )
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Molar Ratio Row
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
            .padding(10.dp)
        ) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
              text = "MOLAR RATIO:",
              style = MaterialTheme.typography.labelSmall.copy(
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                fontSize = 10.sp,
                color = analytical.spectralAmber
              )
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
              text = experimentPlan.molarRatios.simplifiedRatioString,
              style = MaterialTheme.typography.bodyMedium.copy(
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
              )
            )
          }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Mass Ratio Row
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
            .padding(10.dp)
        ) {
          Text(
            text = "MASS RATIO (per 1 eq reaction extent):",
            style = MaterialTheme.typography.labelSmall.copy(
              fontFamily = FontFamily.Monospace,
              fontWeight = FontWeight.Bold,
              fontSize = 10.sp,
              color = analytical.spectralCyan
            )
          )
          Spacer(modifier = Modifier.height(4.dp))
          Text(
            text = experimentPlan.massRatios.formattedMassRatioString,
            style = MaterialTheme.typography.bodySmall.copy(
              fontFamily = FontFamily.Monospace,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.onSurface,
              fontSize = 12.sp
            )
          )

          Spacer(modifier = Modifier.height(8.dp))

          // Percentage Mass fractions bar
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            experimentPlan.reaction.reactants.forEach { r ->
              val pct = experimentPlan.massRatios.reactantMassFractions[r.formula] ?: 0.0
              Column(modifier = Modifier.weight(pct.toFloat().coerceAtLeast(1f))) {
                LinearProgressIndicator(
                  progress = { 1f },
                  modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp)),
                  color = analytical.spectralCobalt,
                  trackColor = MaterialTheme.colorScheme.surfaceVariant
                )
                Text(
                  text = "${r.formula} (${pct}%)",
                  style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = FontFamily.Monospace,
                    fontSize = 9.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                  )
                )
              }
            }
          }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Green Chemistry Metrics: Atom Economy & E-Factor
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          Box(
            modifier = Modifier
              .weight(1f)
              .clip(RoundedCornerShape(8.dp))
              .background(analytical.spectralEmerald.copy(alpha = 0.1f))
              .border(1.dp, analytical.spectralEmerald.copy(alpha = 0.4f), RoundedCornerShape(8.dp))
              .padding(8.dp)
          ) {
            Column {
              Text(
                text = "ATOM ECONOMY",
                style = MaterialTheme.typography.labelSmall.copy(
                  fontFamily = FontFamily.Monospace,
                  fontSize = 9.sp,
                  fontWeight = FontWeight.Bold,
                  color = analytical.spectralEmerald
                )
              )
              Text(
                text = "${experimentPlan.atomEconomyPercent}%",
                style = MaterialTheme.typography.titleMedium.copy(
                  fontFamily = FontFamily.Monospace,
                  fontWeight = FontWeight.Bold,
                  color = analytical.spectralEmerald
                )
              )
              Text(
                text = if (experimentPlan.atomEconomyPercent >= 99.0) "100% stoichiometric efficiency" else "Byproduct atoms formed",
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
              )
            }
          }

          Box(
            modifier = Modifier
              .weight(1f)
              .clip(RoundedCornerShape(8.dp))
              .background(analytical.spectralCobalt.copy(alpha = 0.1f))
              .border(1.dp, analytical.spectralCobalt.copy(alpha = 0.4f), RoundedCornerShape(8.dp))
              .padding(8.dp)
          ) {
            Column {
              Text(
                text = "ENVIRONMENTAL E-FACTOR",
                style = MaterialTheme.typography.labelSmall.copy(
                  fontFamily = FontFamily.Monospace,
                  fontSize = 9.sp,
                  fontWeight = FontWeight.Bold,
                  color = analytical.spectralCobalt
                )
              )
              Text(
                text = String.format("%.2f kg waste/kg", experimentPlan.environmentalFactorE),
                style = MaterialTheme.typography.titleMedium.copy(
                  fontFamily = FontFamily.Monospace,
                  fontWeight = FontWeight.Bold,
                  color = analytical.spectralCobalt
                )
              )
              Text(
                text = "Waste mass per unit product",
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
              )
            }
          }
        }
      }
    }

    // 4. Lab Experiment Recipe Planner (Input Target & Reagent Masses)
    Card(
      modifier = Modifier
        .fillMaxWidth()
        .testTag("stoichiometry_recipe_planner_card"),
      colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
      shape = RoundedCornerShape(14.dp),
      border = androidx.compose.foundation.BorderStroke(1.dp, analytical.spectralCyan.copy(alpha = 0.6f))
    ) {
      Column(modifier = Modifier.padding(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(
            imageVector = Icons.Default.PrecisionManufacturing,
            contentDescription = null,
            tint = analytical.spectralCyan,
            modifier = Modifier.size(20.dp)
          )
          Spacer(modifier = Modifier.width(8.dp))
          Text(
            text = "LAB BENCH RECIPE CALCULATOR",
            style = MaterialTheme.typography.labelSmall.copy(
              fontFamily = FontFamily.Monospace,
              fontWeight = FontWeight.Bold,
              letterSpacing = 1.sp,
              color = analytical.spectralCyan
            )
          )
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Target Basis Selection Tabs
        Text(
          text = "Specify Target Planning Basis:",
          style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)
        )
        Spacer(modifier = Modifier.height(4.dp))
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(2.dp),
          horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
          TargetPlanningBasis.values().forEach { basis ->
            val isSelected = planningBasis == basis
            Box(
              contentAlignment = Alignment.Center,
              modifier = Modifier
                .weight(1f)
                .clip(RoundedCornerShape(6.dp))
                .background(if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent)
                .clickable {
                  planningBasis = basis
                  selectedTargetEntity = when (basis) {
                    TargetPlanningBasis.PRODUCT_YIELD_MASS -> selectedReaction.products.firstOrNull()?.formula ?: ""
                    TargetPlanningBasis.REACTANT_INPUT_MASS -> selectedReaction.reactants.firstOrNull()?.formula ?: ""
                    TargetPlanningBasis.SCALE_FACTOR -> ""
                  }
                }
                .padding(vertical = 8.dp)
                .testTag("planning_basis_chip_${basis.name}")
            ) {
              Text(
                text = basis.displayName,
                style = MaterialTheme.typography.labelSmall.copy(
                  fontWeight = FontWeight.Bold,
                  fontSize = 10.sp,
                  color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                )
              )
            }
          }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Entity selector (if product or reactant)
        if (planningBasis != TargetPlanningBasis.SCALE_FACTOR) {
          val entities = if (planningBasis == TargetPlanningBasis.PRODUCT_YIELD_MASS)
            selectedReaction.products
          else
            selectedReaction.reactants

          Text(
            text = if (planningBasis == TargetPlanningBasis.PRODUCT_YIELD_MASS) "Target Product Entity:" else "Available Limiting Reagent Entity:",
            style = MaterialTheme.typography.labelSmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
          )
          Spacer(modifier = Modifier.height(4.dp))
          Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            entities.forEach { entity ->
              val isSelected = selectedTargetEntity == entity.formula
              Box(
                modifier = Modifier
                  .clip(RoundedCornerShape(6.dp))
                  .background(if (isSelected) analytical.spectralCobalt else MaterialTheme.colorScheme.surfaceVariant)
                  .clickable { selectedTargetEntity = entity.formula }
                  .padding(horizontal = 10.dp, vertical = 6.dp)
                  .testTag("target_entity_chip_${entity.formula}")
              ) {
                Text(
                  text = "${entity.formula} (${entity.name})",
                  style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Bold,
                    color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface
                  )
                )
              }
            }
          }
          Spacer(modifier = Modifier.height(10.dp))
        }

        // Amount Input Slider & Presets
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Text(
            text = "Target Amount: ${String.format("%.2f", targetAmount)} ${planningBasis.unitLabel}",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, fontSize = 14.sp)
          )
          Text(
            text = "Extent: ${String.format("%.4f", experimentPlan.scaleExtentMoles)} mol",
            style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace, color = analytical.spectralEmerald)
          )
        }

        val rangeMax = if (planningBasis == TargetPlanningBasis.SCALE_FACTOR) 2.0f else 50.0f
        val rangeMin = if (planningBasis == TargetPlanningBasis.SCALE_FACTOR) 0.01f else 0.5f

        Slider(
          value = targetAmount.toFloat().coerceIn(rangeMin, rangeMax),
          onValueChange = { targetAmount = it.toDouble() },
          valueRange = rangeMin..rangeMax,
          colors = SliderDefaults.colors(
            thumbColor = analytical.spectralCyan,
            activeTrackColor = analytical.spectralCyan
          ),
          modifier = Modifier.testTag("stoichiometry_target_amount_slider")
        )

        // Quick amount chips
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          val presets = if (planningBasis == TargetPlanningBasis.SCALE_FACTOR)
            listOf(0.01, 0.05, 0.1, 0.25, 0.5, 1.0)
          else
            listOf(1.0, 5.0, 10.0, 20.0, 50.0)

          presets.forEach { preset ->
            Box(
              modifier = Modifier
                .clip(RoundedCornerShape(6.dp))
                .background(if (Math.abs(targetAmount - preset) < 0.01) analytical.spectralCyan.copy(alpha = 0.2f) else MaterialTheme.colorScheme.surfaceVariant)
                .border(
                  1.dp,
                  if (Math.abs(targetAmount - preset) < 0.01) analytical.spectralCyan else Color.Transparent,
                  RoundedCornerShape(6.dp)
                )
                .clickable { targetAmount = preset }
                .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
              Text(
                text = "${preset} ${planningBasis.unitLabel}",
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold)
              )
            }
          }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Excess Buffer Toggle (0%, 5%, 10%)
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Column {
            Text(
              text = "Co-Reactant Excess Buffer:",
              style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)
            )
            Text(
              text = "Provides extra non-limiting reactant to ensure 100% conversion",
              style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            )
          }

          Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            listOf(0.0 to "0% (Exact)", 5.0 to "+5%", 10.0 to "+10%").forEach { (excess, label) ->
              val isSelected = Math.abs(excessBufferPercent - excess) < 0.1
              Box(
                modifier = Modifier
                  .clip(RoundedCornerShape(6.dp))
                  .background(if (isSelected) analytical.spectralAmber else MaterialTheme.colorScheme.surfaceVariant)
                  .clickable { excessBufferPercent = excess }
                  .padding(horizontal = 8.dp, vertical = 4.dp)
                  .testTag("excess_buffer_chip_${excess.toInt()}")
              ) {
                Text(
                  text = label,
                  style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 10.sp,
                    color = if (isSelected) Color.Black else MaterialTheme.colorScheme.onSurface
                  )
                )
              }
            }
          }
        }
      }
    }

    // 5. Suggested Reagent Measurements Table
    Card(
      modifier = Modifier
        .fillMaxWidth()
        .testTag("suggested_reagents_measurements_card"),
      colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
      shape = RoundedCornerShape(14.dp),
      border = androidx.compose.foundation.BorderStroke(1.dp, analytical.cardBorder)
    ) {
      Column(modifier = Modifier.padding(16.dp)) {
        Text(
          text = "SUGGESTED DISPENSE MEASUREMENTS (BENCH RECIPE)",
          style = MaterialTheme.typography.labelSmall.copy(
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold,
            color = analytical.spectralCobalt
          )
        )
        Spacer(modifier = Modifier.height(10.dp))

        experimentPlan.reagents.forEach { reagent ->
          Box(
            modifier = Modifier
              .fillMaxWidth()
              .clip(RoundedCornerShape(10.dp))
              .background(analytical.digitalDisplayBg)
              .border(
                1.dp,
                if (reagent.isLimitingReagent) analytical.spectralAmber else analytical.cardBorder,
                RoundedCornerShape(10.dp)
              )
              .padding(12.dp)
          ) {
            Column {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
              ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                  Text(
                    text = "${reagent.coefficient} ${reagent.formula}",
                    style = MaterialTheme.typography.titleMedium.copy(
                      fontFamily = FontFamily.Monospace,
                      fontWeight = FontWeight.Bold,
                      color = analytical.spectralCobalt
                    )
                  )
                  Spacer(modifier = Modifier.width(6.dp))
                  Text(
                    text = "(${reagent.name})",
                    style = MaterialTheme.typography.bodySmall.copy(
                      color = MaterialTheme.colorScheme.onSurfaceVariant,
                      fontSize = 11.sp
                    )
                  )
                }

                if (reagent.isLimitingReagent) {
                  Box(
                    modifier = Modifier
                      .clip(RoundedCornerShape(4.dp))
                      .background(analytical.spectralAmber.copy(alpha = 0.2f))
                      .border(1.dp, analytical.spectralAmber, RoundedCornerShape(4.dp))
                      .padding(horizontal = 6.dp, vertical = 2.dp)
                  ) {
                    Text(
                      text = "LIMITING REAGENT",
                      style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = FontFamily.Monospace,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        color = analytical.spectralAmber
                      )
                    )
                  }
                } else if (reagent.excessPercentage > 0) {
                  Text(
                    text = "+${reagent.excessPercentage.toInt()}% excess",
                    style = MaterialTheme.typography.labelSmall.copy(
                      fontFamily = FontFamily.Monospace,
                      fontSize = 10.sp,
                      color = analytical.spectralEmerald
                    )
                  )
                }
              }

              Spacer(modifier = Modifier.height(6.dp))

              // Recommended Dispense Mass & Moles
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
              ) {
                Column {
                  Text(
                    text = "DISPENSE MASS:",
                    style = MaterialTheme.typography.labelSmall.copy(
                      fontFamily = FontFamily.Monospace,
                      fontSize = 9.sp,
                      color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                  )
                  Text(
                    text = "${String.format("%.3f", reagent.recommendedDispenseGrams)} g",
                    style = MaterialTheme.typography.titleMedium.copy(
                      fontFamily = FontFamily.Monospace,
                      fontWeight = FontWeight.Bold,
                      color = analytical.spectralCyan
                    )
                  )
                }

                Column(horizontalAlignment = Alignment.End) {
                  Text(
                    text = "MOLAR QUANTITY:",
                    style = MaterialTheme.typography.labelSmall.copy(
                      fontFamily = FontFamily.Monospace,
                      fontSize = 9.sp,
                      color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                  )
                  Text(
                    text = "${String.format("%.4f", reagent.recommendedDispenseMoles)} mol",
                    style = MaterialTheme.typography.bodyMedium.copy(
                      fontFamily = FontFamily.Monospace,
                      fontWeight = FontWeight.Bold,
                      color = MaterialTheme.colorScheme.onSurface
                    )
                  )
                }
              }

              Spacer(modifier = Modifier.height(4.dp))
              Text(
                text = "📌 ${reagent.glasswareAndHandling}",
                style = MaterialTheme.typography.bodySmall.copy(
                  fontSize = 10.sp,
                  color = MaterialTheme.colorScheme.onSurfaceVariant
                )
              )
            }
          }
          Spacer(modifier = Modifier.height(8.dp))
        }
      }
    }

    // 6. Expected Product Yields Card
    Card(
      modifier = Modifier
        .fillMaxWidth()
        .testTag("expected_product_yields_card"),
      colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
      shape = RoundedCornerShape(14.dp),
      border = androidx.compose.foundation.BorderStroke(1.dp, analytical.cardBorder)
    ) {
      Column(modifier = Modifier.padding(16.dp)) {
        Text(
          text = "THEORETICAL & REALISTIC PRODUCT YIELDS",
          style = MaterialTheme.typography.labelSmall.copy(
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold,
            color = analytical.spectralEmerald
          )
        )
        Spacer(modifier = Modifier.height(10.dp))

        experimentPlan.products.forEach { prod ->
          Box(
            modifier = Modifier
              .fillMaxWidth()
              .clip(RoundedCornerShape(8.dp))
              .background(analytical.digitalDisplayBg)
              .border(1.dp, analytical.spectralEmerald.copy(alpha = 0.4f), RoundedCornerShape(8.dp))
              .padding(10.dp)
          ) {
            Column {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
              ) {
                Text(
                  text = "${prod.formula} (${prod.name})",
                  style = MaterialTheme.typography.bodyMedium.copy(
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    color = analytical.spectralEmerald
                  )
                )
                Text(
                  text = "${String.format("%.4f", prod.theoreticalMoles)} mol",
                  style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace)
                )
              }
              Spacer(modifier = Modifier.height(4.dp))
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
              ) {
                Text(
                  text = "Theoretical (100%): ${String.format("%.3f", prod.theoreticalGrams)} g",
                  style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                  )
                )
                Text(
                  text = "Bench Expected (85-95%): ${String.format("%.2f", prod.realisticYield85PctGrams)} - ${String.format("%.2f", prod.realisticYield95PctGrams)} g",
                  style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = FontFamily.Monospace,
                    color = analytical.spectralAmber
                  )
                )
              }
            }
          }
          Spacer(modifier = Modifier.height(6.dp))
        }
      }
    }

    // 7. Step-by-Step Procedure & Safety Card
    Card(
      modifier = Modifier
        .fillMaxWidth()
        .testTag("stoichiometry_procedure_card"),
      colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
      shape = RoundedCornerShape(14.dp),
      border = androidx.compose.foundation.BorderStroke(1.dp, analytical.cardBorder)
    ) {
      Column(modifier = Modifier.padding(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(
            imageVector = Icons.Default.ContentPaste,
            contentDescription = null,
            tint = analytical.spectralAmber,
            modifier = Modifier.size(18.dp)
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            text = "LAB EXECUTION PROTOCOL & PRECAUTIONS",
            style = MaterialTheme.typography.labelSmall.copy(
              fontFamily = FontFamily.Monospace,
              fontWeight = FontWeight.Bold,
              color = analytical.spectralAmber
            )
          )
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Safety tips
        experimentPlan.safetyAndPrecautions.forEach { note ->
          Row(modifier = Modifier.padding(vertical = 2.dp), verticalAlignment = Alignment.Top) {
            Text(text = "•", style = MaterialTheme.typography.bodySmall.copy(color = analytical.spectralCrimson, fontWeight = FontWeight.Bold))
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = note,
              style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            )
          }
        }

        Spacer(modifier = Modifier.height(8.dp))
        Text(
          text = "Procedure Steps:",
          style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)
        )
        Spacer(modifier = Modifier.height(4.dp))
        experimentPlan.stepByStepProcedure.forEach { step ->
          Text(
            text = step,
            style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface),
            modifier = Modifier.padding(vertical = 2.dp)
          )
        }
      }
    }

    // 8. Send to Simulation Action Button
    if (onSendToSimulator != null) {
      Button(
        onClick = {
          val reactantMoles = experimentPlan.reagents.associate {
            it.formula to it.recommendedDispenseMoles
          }
          onSendToSimulator(selectedReaction, reactantMoles)
        },
        colors = ButtonDefaults.buttonColors(containerColor = analytical.spectralEmerald),
        shape = RoundedCornerShape(10.dp),
        modifier = Modifier
          .fillMaxWidth()
          .height(48.dp)
          .testTag("send_to_simulator_action_button")
      ) {
        Icon(
          imageVector = Icons.Default.PlayArrow,
          contentDescription = null,
          tint = Color.Black,
          modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
          text = "Simulate This Recipe in Reaction Kinetics Engine",
          color = Color.Black,
          fontWeight = FontWeight.Bold,
          fontSize = 13.sp
        )
      }
    }
  }
}
