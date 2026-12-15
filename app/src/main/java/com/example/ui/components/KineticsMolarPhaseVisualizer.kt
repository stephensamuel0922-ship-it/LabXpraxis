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
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Opacity
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Thermostat
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import com.example.engine.ReactionKineticsEngine
import com.example.engine.model.MolarRatioAnalysis
import com.example.engine.model.PhaseChangeEvent
import com.example.engine.model.ReactionSubstance
import com.example.engine.model.SubstancePhase
import com.example.engine.model.SubstanceRole
import com.example.ui.theme.BorderLight
import com.example.ui.theme.Navy800
import com.example.ui.theme.Navy900
import com.example.ui.theme.Teal500
import java.util.Locale

/**
 * Interactive inspection card rendering real-time stoichiometric molar ratios,
 * limiting reagent analysis, theoretical yields, and Clausius-Clapeyron phase transitions
 * calculated by the Reaction Kinetics Simulation Engine.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun KineticsMolarPhaseVisualizer(
  substances: List<ReactionSubstance>,
  temperatureKelvin: Double,
  pressureAtm: Double,
  molarRatioAnalysis: MolarRatioAnalysis?,
  phaseEvents: List<PhaseChangeEvent> = emptyList(),
  modifier: Modifier = Modifier
) {
  var selectedTab by remember { mutableIntStateOf(0) } // 0 = Molar Ratios & Stoichiometry, 1 = Thermodynamic Phase Changes

  // Compute live analysis if null
  val analysis = remember(substances, temperatureKelvin, pressureAtm, molarRatioAnalysis) {
    molarRatioAnalysis ?: ReactionKineticsEngine.calculateMolarRatios(
      reactants = substances.filter { it.role == SubstanceRole.REACTANT },
      products = substances.filter { it.role == SubstanceRole.PRODUCT }
    )
  }

  Card(
    colors = CardDefaults.cardColors(containerColor = Color.White),
    border = androidx.compose.foundation.BorderStroke(1.dp, BorderLight),
    shape = RoundedCornerShape(16.dp),
    modifier = modifier
      .fillMaxWidth()
      .testTag("kinetics_molar_phase_visualizer")
  ) {
    Column(modifier = Modifier.padding(14.dp)) {
      // Header with Title & Engine Badge
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Box(
            modifier = Modifier
              .size(28.dp)
              .background(Color(0xFFE0F2FE), CircleShape),
            contentAlignment = Alignment.Center
          ) {
            Icon(
              imageVector = if (selectedTab == 0) Icons.Default.Balance else Icons.Default.Opacity,
              contentDescription = "Kinetics Engine",
              tint = Color(0xFF0284C7),
              modifier = Modifier.size(16.dp)
            )
          }
          Spacer(modifier = Modifier.width(8.dp))
          Column {
            Text(
              text = "REACTION KINETICS ENGINE",
              style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.Bold,
                color = Teal500,
                letterSpacing = 0.5.sp
              )
            )
            Text(
              text = if (selectedTab == 0) "Molar Ratios & Limiting Reagent" else "Clausius-Clapeyron Phase Changes",
              style = MaterialTheme.typography.bodySmall.copy(
                color = Navy900,
                fontWeight = FontWeight.SemiBold,
                fontSize = 12.sp
              )
            )
          }
        }

        Surface(
          color = Color(0xFFF1F5F9),
          shape = RoundedCornerShape(6.dp)
        ) {
          Text(
            text = "P=${String.format(Locale.US, "%.1f", pressureAtm)} atm · T=${String.format(Locale.US, "%.0f", temperatureKelvin)} K",
            style = MaterialTheme.typography.bodySmall.copy(
              fontFamily = FontFamily.Monospace,
              fontSize = 10.sp,
              color = Color(0xFF475569)
            ),
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
          )
        }
      }

      Spacer(modifier = Modifier.height(10.dp))

      // Tab selector
      TabRow(
        selectedTabIndex = selectedTab,
        containerColor = Color(0xFFF8FAFC),
        contentColor = Navy900,
        modifier = Modifier
          .fillMaxWidth()
          .clip(RoundedCornerShape(8.dp))
      ) {
        Tab(
          selected = selectedTab == 0,
          onClick = { selectedTab = 0 },
          text = {
            Text(
              text = "Molar Ratios & Yield",
              fontSize = 11.5.sp,
              fontWeight = if (selectedTab == 0) FontWeight.Bold else FontWeight.Normal
            )
          },
          modifier = Modifier.testTag("tab_molar_ratios")
        )
        Tab(
          selected = selectedTab == 1,
          onClick = { selectedTab = 1 },
          text = {
            Text(
              text = "Compound Phase States",
              fontSize = 11.5.sp,
              fontWeight = if (selectedTab == 1) FontWeight.Bold else FontWeight.Normal
            )
          },
          modifier = Modifier.testTag("tab_phase_changes")
        )
      }

      Spacer(modifier = Modifier.height(12.dp))

      // Content by Tab
      if (selectedTab == 0) {
        MolarRatiosContent(analysis = analysis, substances = substances)
      } else {
        PhaseChangesContent(
          substances = substances,
          temperatureKelvin = temperatureKelvin,
          pressureAtm = pressureAtm,
          phaseEvents = phaseEvents
        )
      }
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun MolarRatiosContent(
  analysis: MolarRatioAnalysis,
  substances: List<ReactionSubstance>
) {
  Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
    // 1. Limiting Reactant Banner
    val limitingFormula = analysis.limitingReactantFormula
    val limitingName = analysis.limitingReactantName

    Surface(
      color = if (limitingFormula != null) Color(0xFFFFFBEB) else Color(0xFFF8FAFC),
      shape = RoundedCornerShape(10.dp),
      border = androidx.compose.foundation.BorderStroke(
        1.dp,
        if (limitingFormula != null) Color(0xFFFDE68A) else Color(0xFFE2E8F0)
      ),
      modifier = Modifier
        .fillMaxWidth()
        .testTag("limiting_reactant_banner")
    ) {
      Row(
        modifier = Modifier.padding(10.dp),
        verticalAlignment = Alignment.CenterVertically
      ) {
        Box(
          modifier = Modifier
            .size(32.dp)
            .background(Color(0xFFFEF3C7), CircleShape),
          contentAlignment = Alignment.Center
        ) {
          Icon(
            imageVector = Icons.Default.Speed,
            contentDescription = null,
            tint = Color(0xFFD97706),
            modifier = Modifier.size(18.dp)
          )
        }
        Spacer(modifier = Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = "LIMITING REAGENT",
            fontSize = 9.5.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFFB45309)
          )
          Text(
            text = if (limitingFormula != null) "$limitingFormula ($limitingName)" else "Equimolar Stoichiometric Feed",
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            color = Navy900
          )
          Text(
            text = "Theoretical extent of reaction: ${String.format(Locale.US, "%.4f", analysis.maxReactionExtentMoles)} mol",
            fontSize = 10.5.sp,
            color = Color(0xFF64748B)
          )
        }
      }
    }

    // 2. Pairwise Molar Ratio Breakdown (Stoichiometric vs Actual)
    if (analysis.molarRatioPairs.isNotEmpty()) {
      Text(
        text = "STOICHIOMETRIC VS FEED RATIO",
        fontSize = 10.sp,
        fontWeight = FontWeight.Bold,
        color = Color(0xFF475569)
      )

      Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        analysis.molarRatioPairs.forEach { pair ->
          Surface(
            color = Color(0xFFF8FAFC),
            shape = RoundedCornerShape(8.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE2E8F0)),
            modifier = Modifier.fillMaxWidth()
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Column {
                Text(
                  text = "${pair.reactantAFormula} : ${pair.reactantBFormula}",
                  fontWeight = FontWeight.Bold,
                  fontSize = 12.sp,
                  color = Navy900
                )
                Text(
                  text = pair.statusDescription,
                  fontSize = 10.sp,
                  color = if (pair.statusDescription.contains("Balanced")) Color(0xFF059669) else Color(0xFFD97706)
                )
              }

              Column(horizontalAlignment = Alignment.End) {
                Text(
                  text = "Stoich: ${String.format(Locale.US, "%.2f", pair.stoichiometricRatioAtoB)}:1",
                  fontSize = 10.5.sp,
                  fontFamily = FontFamily.Monospace,
                  color = Color(0xFF64748B)
                )
                Text(
                  text = "Actual: ${String.format(Locale.US, "%.2f", pair.actualMoleRatioAtoB)}:1",
                  fontSize = 11.sp,
                  fontWeight = FontWeight.Bold,
                  fontFamily = FontFamily.Monospace,
                  color = Navy900
                )
              }
            }
          }
        }
      }
    }

    // 3. Excess Reactants
    if (analysis.excessReactants.isNotEmpty()) {
      Text(
        text = "EXCESS REAGENTS REMAINING",
        fontSize = 10.sp,
        fontWeight = FontWeight.Bold,
        color = Color(0xFF475569)
      )

      FlowRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
      ) {
        analysis.excessReactants.forEach { excess ->
          Surface(
            color = Color(0xFFF0FDF4),
            shape = RoundedCornerShape(8.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFBBF7D0))
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
              verticalAlignment = Alignment.CenterVertically
            ) {
              Text(
                text = "${excess.formula}: +${String.format(Locale.US, "%.3f", excess.excessMolesRemaining)} mol",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF166534)
              )
              Spacer(modifier = Modifier.width(4.dp))
              Text(
                text = "(${String.format(Locale.US, "%.1f", excess.excessPercent)}% excess)",
                fontSize = 10.sp,
                color = Color(0xFF15803D)
              )
            }
          }
        }
      }
    }

    // 4. Theoretical vs Actual Product Yields
    val products = substances.filter { it.role == SubstanceRole.PRODUCT }
    if (products.isNotEmpty()) {
      Text(
        text = "THEORETICAL PRODUCT YIELDS",
        fontSize = 10.sp,
        fontWeight = FontWeight.Bold,
        color = Color(0xFF475569)
      )

      Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        products.forEach { prod ->
          val theoMol = analysis.theoreticalProductYieldMoles[prod.id] ?: 0.0
          val theoG = analysis.theoreticalProductYieldGrams[prod.id] ?: 0.0
          val actualMol = prod.currentMoles
          val pct = if (theoMol > 1e-6) ((actualMol / theoMol) * 100.0).coerceIn(0.0, 100.0) else 0.0

          Surface(
            color = Color(0xFFF8FAFC),
            shape = RoundedCornerShape(8.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE2E8F0)),
            modifier = Modifier.fillMaxWidth()
          ) {
            Column(modifier = Modifier.padding(10.dp)) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
              ) {
                Text(
                  text = "${prod.name} (${prod.formula})",
                  fontWeight = FontWeight.Bold,
                  fontSize = 12.sp,
                  color = Navy900
                )
                Text(
                  text = "${String.format(Locale.US, "%.1f", pct)}% Yield",
                  fontWeight = FontWeight.Bold,
                  fontSize = 11.5.sp,
                  color = if (pct >= 80.0) Color(0xFF059669) else Color(0xFF2563EB)
                )
              }

              Spacer(modifier = Modifier.height(4.dp))
              LinearProgressIndicator(
                progress = { (pct / 100.0).toFloat() },
                modifier = Modifier
                  .fillMaxWidth()
                  .height(6.dp)
                  .clip(RoundedCornerShape(3.dp)),
                color = Teal500,
                trackColor = Color(0xFFE2E8F0)
              )

              Spacer(modifier = Modifier.height(4.dp))
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
              ) {
                Text(
                  text = "Current: ${String.format(Locale.US, "%.3f", actualMol)} mol",
                  fontSize = 10.sp,
                  color = Color(0xFF64748B)
                )
                Text(
                  text = "Theoretical Max: ${String.format(Locale.US, "%.3f", theoMol)} mol (${String.format(Locale.US, "%.2f", theoG)} g)",
                  fontSize = 10.sp,
                  fontWeight = FontWeight.Medium,
                  color = Navy800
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
private fun PhaseChangesContent(
  substances: List<ReactionSubstance>,
  temperatureKelvin: Double,
  pressureAtm: Double,
  phaseEvents: List<PhaseChangeEvent>
) {
  Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
    Text(
      text = "THERMODYNAMIC PHASE TRANSITIONS (CLAUSIUS-CLAPEYRON)",
      fontSize = 10.sp,
      fontWeight = FontWeight.Bold,
      color = Color(0xFF475569)
    )

    // Current Substance Phase Badges
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
      substances.forEach { sub ->
        val props = ReactionKineticsEngine.getCompoundProperties(sub.formula.ifEmpty { sub.id })
        val dynamicTb = ReactionKineticsEngine.calculateDynamicBoilingPoint(props.compoundId, pressureAtm)
        val dynamicTm = ReactionKineticsEngine.calculateDynamicMeltingPoint(props.compoundId, pressureAtm)

        val phaseColor = when (sub.phase) {
          SubstancePhase.GAS -> Color(0xFFDC2626) // Red/orange for gas
          SubstancePhase.LIQUID -> Color(0xFF0284C7) // Blue for liquid
          SubstancePhase.SOLID -> Color(0xFF7C3AED) // Purple for solid
          SubstancePhase.AQUEOUS -> Color(0xFF059669) // Green for aqueous
        }

        Surface(
          color = Color(0xFFF8FAFC),
          shape = RoundedCornerShape(8.dp),
          border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE2E8F0)),
          modifier = Modifier.fillMaxWidth()
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Surface(
                color = phaseColor.copy(alpha = 0.12f),
                shape = RoundedCornerShape(6.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, phaseColor.copy(alpha = 0.35f))
              ) {
                Text(
                  text = sub.phase.name,
                  fontWeight = FontWeight.Bold,
                  fontSize = 9.5.sp,
                  color = phaseColor,
                  modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                )
              }
              Spacer(modifier = Modifier.width(8.dp))
              Column {
                Text(
                  text = "${sub.name} (${sub.formula})",
                  fontWeight = FontWeight.Bold,
                  fontSize = 12.sp,
                  color = Navy900
                )
                Text(
                  text = if (props.isSublimationDominantAt1Atm) {
                    "Sublimation point: ${String.format(Locale.US, "%.1f", props.sublimationPointK ?: 194.65)} K"
                  } else {
                    "Boiling Tb(P): ${String.format(Locale.US, "%.1f", dynamicTb)} K · Melting Tm: ${String.format(Locale.US, "%.1f", dynamicTm)} K"
                  },
                  fontSize = 10.sp,
                  color = Color(0xFF64748B)
                )
              }
            }

            // Saturation Vapor Pressure
            val pSat = ReactionKineticsEngine.calculateSaturationVaporPressure(props.compoundId, temperatureKelvin)
            Column(horizontalAlignment = Alignment.End) {
              Text(
                text = "P_sat(T)",
                fontSize = 9.sp,
                color = Color(0xFF64748B)
              )
              Text(
                text = "${String.format(Locale.US, "%.2f", pSat)} atm",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace,
                color = Navy900
              )
            }
          }
        }
      }
    }

    // Recent Phase Transition History
    if (phaseEvents.isNotEmpty()) {
      Spacer(modifier = Modifier.height(4.dp))
      Text(
        text = "RECENT PHASE TRANSITION EVENTS",
        fontSize = 10.sp,
        fontWeight = FontWeight.Bold,
        color = Color(0xFF475569)
      )

      Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        phaseEvents.take(3).forEach { event ->
          Surface(
            color = Color(0xFFEFF6FF),
            shape = RoundedCornerShape(6.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFBFDBFE)),
            modifier = Modifier.fillMaxWidth()
          ) {
            Row(
              modifier = Modifier.padding(8.dp),
              verticalAlignment = Alignment.CenterVertically
            ) {
              Icon(
                imageVector = Icons.Default.Info,
                contentDescription = null,
                tint = Color(0xFF2563EB),
                modifier = Modifier.size(16.dp)
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text(
                text = event.description,
                fontSize = 10.5.sp,
                color = Color(0xFF1E40AF),
                lineHeight = 14.sp
              )
            }
          }
        }
      }
    }
  }
}
