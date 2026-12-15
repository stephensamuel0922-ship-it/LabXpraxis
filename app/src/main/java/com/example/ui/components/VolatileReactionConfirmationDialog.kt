package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Compress
import androidx.compose.material.icons.filled.Dangerous
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Thermostat
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.window.Dialog
import com.example.data.local.entity.VolatilityRisk
import com.example.ui.theme.BorderLight
import com.example.ui.theme.Navy800
import com.example.ui.theme.Navy900
import com.example.ui.theme.Teal500
import java.util.Locale

/**
 * Evaluates whether a planned chemical reaction execution has volatile parameters
 * requiring user safety confirmation.
 */
fun evaluateReactionVolatility(
  temperatureKelvin: Float,
  pressureAtm: Float,
  catalystConcentrationM: Float,
  preset: ReactionPreset
): VolatilityRisk {
  return when {
    temperatureKelvin >= 720f || pressureAtm >= 40f -> VolatilityRisk.CRITICAL
    temperatureKelvin >= 580f || pressureAtm >= 25f || (preset.isExothermic && catalystConcentrationM >= 0.75f && temperatureKelvin >= 450f) -> VolatilityRisk.HIGH
    temperatureKelvin >= 400f || pressureAtm >= 10f || catalystConcentrationM >= 0.50f -> VolatilityRisk.MODERATE
    else -> VolatilityRisk.LOW
  }
}

fun isReactionConsideredVolatile(
  temperatureKelvin: Float,
  pressureAtm: Float,
  catalystConcentrationM: Float,
  preset: ReactionPreset
): Boolean {
  val risk = evaluateReactionVolatility(temperatureKelvin, pressureAtm, catalystConcentrationM, preset)
  return risk == VolatilityRisk.HIGH || risk == VolatilityRisk.CRITICAL
}

/**
 * Confirmation dialog presented prior to initiating a volatile or hazardous chemical reaction.
 * Warns users of prospective thermodynamic spikes, overpressure, and chemical hazards,
 * requiring explicit safety protocol confirmation before simulation start.
 */
@Composable
fun VolatileReactionConfirmationDialog(
  reactionTitle: String,
  balancedEquation: String,
  deltaH: String,
  temperatureKelvin: Float,
  pressureAtm: Float,
  catalystName: String,
  catalystConcentrationM: Float,
  volatilityRisk: VolatilityRisk,
  onConfirm: () -> Unit,
  onDismiss: () -> Unit
) {
  var userAcknowledged by remember { mutableStateOf(false) }

  val headerBgColor = when (volatilityRisk) {
    VolatilityRisk.CRITICAL -> Color(0xFFFEF2F2)
    VolatilityRisk.HIGH -> Color(0xFFFFFBEB)
    else -> Color(0xFFEFF6FF)
  }

  val headerBorderColor = when (volatilityRisk) {
    VolatilityRisk.CRITICAL -> Color(0xFFFCA5A5)
    VolatilityRisk.HIGH -> Color(0xFFFCD34D)
    else -> Color(0xFFBFDBFE)
  }

  val accentColor = when (volatilityRisk) {
    VolatilityRisk.CRITICAL -> Color(0xFFDC2626)
    VolatilityRisk.HIGH -> Color(0xFFD97706)
    else -> Color(0xFF2563EB)
  }

  Dialog(onDismissRequest = onDismiss) {
    Surface(
      shape = RoundedCornerShape(20.dp),
      color = Color.White,
      shadowElevation = 16.dp,
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 4.dp, vertical = 12.dp)
        .testTag("volatile_reaction_dialog")
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(20.dp)
          .verticalScroll(rememberScrollState())
      ) {
        // 1. Top Hazard Warning Header
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
              modifier = Modifier
                .size(38.dp)
                .background(accentColor.copy(alpha = 0.15f), CircleShape),
              contentAlignment = Alignment.Center
            ) {
              Icon(
                imageVector = when (volatilityRisk) {
                  VolatilityRisk.CRITICAL -> Icons.Default.Dangerous
                  VolatilityRisk.HIGH -> Icons.Default.Warning
                  else -> Icons.Default.Security
                },
                contentDescription = "Volatility Warning",
                tint = accentColor,
                modifier = Modifier.size(22.dp)
              )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column {
              Text(
                text = "VOLATILE REACTION PROTOCOL",
                style = MaterialTheme.typography.labelSmall.copy(
                  fontWeight = FontWeight.Bold,
                  color = accentColor,
                  letterSpacing = 0.5.sp
                )
              )
              Text(
                text = "Confirm Reaction Initiation",
                style = MaterialTheme.typography.titleMedium.copy(
                  fontWeight = FontWeight.Bold,
                  color = Navy900
                )
              )
            }
          }

          IconButton(onClick = onDismiss, modifier = Modifier.size(32.dp)) {
            Icon(imageVector = Icons.Default.Close, contentDescription = "Close", tint = Color(0xFF64748B))
          }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // 2. Risk Badge & Reaction Details Banner
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(headerBgColor)
            .border(1.dp, headerBorderColor, RoundedCornerShape(12.dp))
            .padding(12.dp)
        ) {
          Column {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Text(
                text = reactionTitle,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, color = Navy900)
              )
              Surface(
                color = accentColor,
                shape = RoundedCornerShape(6.dp)
              ) {
                Text(
                  text = volatilityRisk.label.uppercase(Locale.US),
                  color = Color.White,
                  fontSize = 9.sp,
                  fontWeight = FontWeight.Bold,
                  modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                )
              }
            }

            Spacer(modifier = Modifier.height(4.dp))

            Text(
              text = balancedEquation,
              style = MaterialTheme.typography.bodySmall.copy(
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFF334155),
                fontSize = 11.5.sp
              )
            )

            Spacer(modifier = Modifier.height(6.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
              Text(
                text = "Enthalpy: $deltaH",
                style = MaterialTheme.typography.bodySmall.copy(
                  color = if (deltaH.contains("-")) Color(0xFFDC2626) else Color(0xFF2563EB),
                  fontWeight = FontWeight.Bold,
                  fontSize = 10.5.sp
                )
              )
              Text(
                text = "T: ${String.format(Locale.US, "%.1f K", temperatureKelvin)}",
                style = MaterialTheme.typography.bodySmall.copy(
                  color = Color(0xFF475569),
                  fontWeight = FontWeight.SemiBold,
                  fontSize = 10.5.sp
                )
              )
              Text(
                text = "P: ${String.format(Locale.US, "%.1f atm", pressureAtm)}",
                style = MaterialTheme.typography.bodySmall.copy(
                  color = Color(0xFF475569),
                  fontWeight = FontWeight.SemiBold,
                  fontSize = 10.5.sp
                )
              )
            }
          }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // 3. Predicted Simulation Outcomes Warning Breakdown
        Text(
          text = "PREDICTED SIMULATION OUTCOMES & HAZARDS",
          style = MaterialTheme.typography.labelSmall.copy(
            fontWeight = FontWeight.Bold,
            color = Color(0xFF64748B)
          )
        )

        Spacer(modifier = Modifier.height(8.dp))

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          // Outcome 1: Thermal energy
          OutcomeHazardRow(
            icon = Icons.Default.LocalFireDepartment,
            iconTint = Color(0xFFEA580C),
            title = if (deltaH.contains("-")) "Thermal Heat Spike & Runaway Risk" else "Endothermic Heat Absorption",
            description = when {
              temperatureKelvin >= 700f -> "Furnace temperature exceeding 700 K will accelerate molecular collision velocity exponentially, risking thermal runaway."
              deltaH.contains("-") -> "Rapid exothermic energy release ($deltaH). Reaction mixture will heat rapidly without external cooling."
              else -> "Reaction requires sustained thermal input. Chamber will cool without continuous heater engagement."
            }
          )

          // Outcome 2: Pressure & Volumetric Expansion
          OutcomeHazardRow(
            icon = Icons.Default.Compress,
            iconTint = Color(0xFF7C3AED),
            title = "Autoclave Pressure Dynamics",
            description = when {
              pressureAtm >= 35f -> "Hyperbaric chamber pressure (${String.format(Locale.US, "%.1f atm", pressureAtm)}) approaching maximum safety burst threshold (40-50 atm)."
              pressureAtm >= 15f -> "High compressed gas density inside cylinder. Pressure relief valve interlock active."
              else -> "Standard ambient/moderate pressure regime inside vessel."
            }
          )

          // Outcome 3: Chemical & Kinetic Acceleration
          OutcomeHazardRow(
            icon = Icons.Default.Science,
            iconTint = Teal500,
            title = "Kinetic Acceleration & Phase Changes",
            description = "Catalyst ($catalystName @ ${String.format(Locale.US, "%.2f M", catalystConcentrationM)}) lowers activation barrier, causing instantaneous reaction velocity upon initiation."
          )
        }

        Spacer(modifier = Modifier.height(14.dp))

        // 4. Required Protective Measures & Controls
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(Color(0xFFF1F5F9))
            .padding(10.dp)
        ) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
              imageVector = Icons.Default.Shield,
              contentDescription = null,
              tint = Navy900,
              modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
              text = "Required Controls: Chemical Splash Goggles, Autoclave Blast Shield & Exhaust Active",
              style = MaterialTheme.typography.bodySmall.copy(
                fontWeight = FontWeight.SemiBold,
                color = Navy900,
                fontSize = 10.5.sp
              )
            )
          }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // 5. User Safety Acknowledgment Checkbox
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .clickable { userAcknowledged = !userAcknowledged }
            .padding(vertical = 4.dp),
          verticalAlignment = Alignment.CenterVertically
        ) {
          Checkbox(
            checked = userAcknowledged,
            onCheckedChange = { userAcknowledged = it },
            colors = CheckboxDefaults.colors(
              checkedColor = accentColor,
              uncheckedColor = Color(0xFF94A3B8)
            ),
            modifier = Modifier.testTag("volatile_acknowledge_checkbox")
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            text = "I have reviewed the thermodynamic outcomes and authorize volatile simulation activation.",
            style = MaterialTheme.typography.bodySmall.copy(
              color = if (userAcknowledged) Navy900 else Color(0xFF475569),
              fontWeight = if (userAcknowledged) FontWeight.Bold else FontWeight.Normal,
              fontSize = 11.sp
            )
          )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // 6. Action Buttons: Cancel vs Authorize
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
          OutlinedButton(
            onClick = onDismiss,
            shape = RoundedCornerShape(10.dp),
            border = BorderStroke(1.dp, Color(0xFFCBD5E1)),
            modifier = Modifier
              .weight(1f)
              .height(48.dp)
              .testTag("cancel_volatile_reaction_button")
          ) {
            Text("Cancel / Reconfigure", fontSize = 11.5.sp, color = Color(0xFF475569))
          }

          Button(
            onClick = {
              if (userAcknowledged || volatilityRisk == VolatilityRisk.MODERATE) {
                onConfirm()
              }
            },
            enabled = userAcknowledged || volatilityRisk == VolatilityRisk.MODERATE,
            colors = ButtonDefaults.buttonColors(
              containerColor = accentColor,
              disabledContainerColor = Color(0xFFE2E8F0)
            ),
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier
              .weight(1.3f)
              .height(48.dp)
              .testTag("confirm_volatile_reaction_button")
          ) {
            Icon(imageVector = Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text(
              text = "Initiate Reaction",
              fontSize = 12.sp,
              fontWeight = FontWeight.Bold,
              color = if (userAcknowledged || volatilityRisk == VolatilityRisk.MODERATE) Color.White else Color(0xFF94A3B8)
            )
          }
        }
      }
    }
  }
}

@Composable
private fun OutcomeHazardRow(
  icon: androidx.compose.ui.graphics.vector.ImageVector,
  iconTint: Color,
  title: String,
  description: String
) {
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(8.dp))
      .background(Color(0xFFF8FAFC))
      .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(8.dp))
      .padding(10.dp),
    verticalAlignment = Alignment.Top
  ) {
    Box(
      modifier = Modifier
        .size(24.dp)
        .background(iconTint.copy(alpha = 0.12f), CircleShape),
      contentAlignment = Alignment.Center
    ) {
      Icon(imageVector = icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(14.dp))
    }
    Spacer(modifier = Modifier.width(8.dp))
    Column {
      Text(
        text = title,
        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, color = Navy900, fontSize = 11.5.sp)
      )
      Spacer(modifier = Modifier.height(2.dp))
      Text(
        text = description,
        style = MaterialTheme.typography.bodySmall.copy(color = Color(0xFF475569), fontSize = 10.5.sp, lineHeight = 14.sp)
      )
    }
  }
}
