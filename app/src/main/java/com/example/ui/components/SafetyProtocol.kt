package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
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
import androidx.compose.material.icons.filled.AcUnit
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Compress
import androidx.compose.material.icons.filled.Dangerous
import androidx.compose.material.icons.filled.Emergency
import androidx.compose.material.icons.filled.FiberManualRecord
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Thermostat
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.engine.SafetySeverity
import com.example.ui.theme.BorderLight
import com.example.ui.theme.Navy800
import com.example.ui.theme.Navy900
import com.example.ui.theme.Teal500
import java.util.Locale

/**
 * Categorized simulated laboratory hazard.
 */
data class LaboratoryHazard(
  val id: String,
  val title: String,
  val severity: SafetySeverity,
  val parameterName: String,
  val currentValueFormatted: String,
  val safeThresholdFormatted: String,
  val consequencesText: String,
  val scientificReasonText: String,
  val emergencyProtocolText: String,
  val icon: ImageVector,
  val canAutoRelievePressure: Boolean = false,
  val canAutoQuenchTemp: Boolean = false,
  val canAutoDiluteCatalyst: Boolean = false
)

/**
 * Safety evaluator that checks LaboratoryBoard settings against chemical and physical thresholds.
 */
object SafetyProtocolEvaluator {

  fun evaluate(
    temperatureKelvin: Float,
    pressureAtm: Float,
    catalystConcentrationM: Float,
    preset: ReactionPreset,
    catalystType: CatalystType
  ): LaboratoryHazard? {
    // 1. CRITICAL: Simultaneous Extreme Temperature and Overpressure (Dual Failure)
    if (temperatureKelvin > 650f && pressureAtm > 35f) {
      return LaboratoryHazard(
        id = "CRITICAL_DUAL_FAILURE",
        title = "CRITICAL HAZARD: Dual Thermal-Overpressure Rupture Risk",
        severity = SafetySeverity.BLOCKED,
        parameterName = "Combined Temperature & Pressure",
        currentValueFormatted = String.format(Locale.US, "%.1f K (%.1f °C) • %.1f atm", temperatureKelvin, temperatureKelvin - 273.15f, pressureAtm),
        safeThresholdFormatted = "Max 600.0 K • Max 30.0 atm",
        consequencesText = "Immediate danger of catastrophic vessel explosion. High-velocity metallic and glass shrapnel ejection, release of superheated corrosive gases, and potential facility-level blast wave.",
        scientificReasonText = "According to Gay-Lussac's Law and the Arrhenius relation, extreme temperature exponentially multiplies molecular collision energy (k ∝ exp(-Ea/RT)) while elevated pressure packs reactant molecules into minimum volume. The resulting exothermic energy dissipation overwhelms reactor heat-exchange walls, causing instant thermal stress fracture.",
        emergencyProtocolText = "1. Immediate emergency depressurization via safety rupture disk.\n2. Engage cryogenic emergency quench loop.\n3. Cut power to induction heating jackets.",
        icon = Icons.Default.Dangerous,
        canAutoRelievePressure = true,
        canAutoQuenchTemp = true
      )
    }

    // 2. HAZARD: Vessel Overpressure Hazard
    if (pressureAtm > 38f) {
      return LaboratoryHazard(
        id = "VESSEL_OVERPRESSURE",
        title = "OVERPRESSURE HAZARD: Borosilicate Viewport Limit Exceeded",
        severity = SafetySeverity.HAZARD,
        parameterName = "Vessel Pressure",
        currentValueFormatted = String.format(Locale.US, "%.2f atm (%.0f kPa)", pressureAtm, pressureAtm * 101.325f),
        safeThresholdFormatted = "Max Safe Operating Limit: 35.00 atm",
        consequencesText = "Reactor vessel seal failure and borosilicate viewing window catastrophic blowout. High-pressure jet stream of hot pressurized gas into the immediate laboratory workspace.",
        scientificReasonText = "Mechanical hoop stress on cylindrical autoclave walls increases proportionally with internal pressure: σ = (P · r) / t. At 38+ atm, mechanical tensile stress surpasses the safety factor of standard optical observation ports.",
        emergencyProtocolText = "Slowly open pressure relief bypass needle valve to bleed gas into a scrubbed fume exhaust chamber until pressure drops below 10 atm.",
        icon = Icons.Default.Compress,
        canAutoRelievePressure = true
      )
    }

    // 3. HAZARD: Extreme High Temperature (Thermal Runaway)
    if (temperatureKelvin > 660f) {
      return LaboratoryHazard(
        id = "THERMAL_RUNAWAY",
        title = "THERMAL HAZARD: High Thermal Load & Gasket Pyrolysis",
        severity = SafetySeverity.HAZARD,
        parameterName = "Reaction Temperature",
        currentValueFormatted = String.format(Locale.US, "%.1f K (%.1f °C)", temperatureKelvin, temperatureKelvin - 273.15f),
        safeThresholdFormatted = "Max Safe Thermal Limit: 620.0 K (346.9 °C)",
        consequencesText = "Viton/PTFE reactor O-ring seal decomposition, releasing toxic fluorocarbon vapors. Rapid catalyst sintering and thermal runaway boiling of reaction contents.",
        scientificReasonText = "At temperatures above 660 K, elastomeric seals undergo thermal pyrolysis and lose mechanical elasticity. Uncontrolled exothermic kinetics generate heat faster than vessel radiative dissipation.",
        emergencyProtocolText = "Activate external cooling water mantle immediately. Reduce electric heater setpoint to ambient (298 K).",
        icon = Icons.Default.LocalFireDepartment,
        canAutoQuenchTemp = true
      )
    }

    // 4. PRESET HAZARD: Hydrogen Peroxide Violent Effervescence & O2 Spike
    if (preset == ReactionPreset.PEROXIDE_DECOMPOSITION && catalystConcentrationM > 0.85f && temperatureKelvin > 325f) {
      return LaboratoryHazard(
        id = "PEROXIDE_SURGE",
        title = "RUNAWAY OXYGEN SPIKE: Violent Peroxide Effervescence",
        severity = SafetySeverity.HAZARD,
        parameterName = "Catalyst Molarity & Temp",
        currentValueFormatted = String.format(Locale.US, "%.2f M %s at %.1f K", catalystConcentrationM, catalystType.displayName, temperatureKelvin),
        safeThresholdFormatted = "Safe Decomposition: Max 0.50 M at T ≤ 315 K",
        consequencesText = "Violent foaming eruption out of the reactor head, rapid oxygen gas overpressure spike, and corrosive aerosol mist ejection.",
        scientificReasonText = "The decomposition of H2O2 is strongly exothermic (ΔH = -196 kJ/mol). High catalyst concentration exponentially lowers the activation barrier (Ea drops from 75 kJ to ~30 kJ), causing instantaneous stoichiometric oxygen evolution: 2H2O2 → 2H2O + O2(g) ↑.",
        emergencyProtocolText = "Inject distilled water diluent to reduce catalyst concentration below 0.2 M and lower solution temperature.",
        icon = Icons.Default.Bolt,
        canAutoDiluteCatalyst = true,
        canAutoQuenchTemp = true
      )
    }

    // 5. PRESET HAZARD: Esterification Organic Solvent Flash Risk
    if (preset == ReactionPreset.ESTERIFICATION && temperatureKelvin > 360f) {
      return LaboratoryHazard(
        id = "ESTERIFICATION_FLASH",
        title = "FIRE HAZARD: Flammable Solvent Above Atmospheric Boiling Point",
        severity = SafetySeverity.CAUTION,
        parameterName = "Alcohol Temperature",
        currentValueFormatted = String.format(Locale.US, "%.1f K (%.1f °C)", temperatureKelvin, temperatureKelvin - 273.15f),
        safeThresholdFormatted = "Ethanol B.P.: 351.5 K (78.4 °C)",
        consequencesText = "Ethanol vapor pressure exceeds reflux condenser condensation capacity, resulting in flammable alcohol vapor cloud escaping into ambient room air.",
        scientificReasonText = "Ethanol has a flash point of 13 °C and boils at 78.4 °C (351.5 K). Heating beyond 360 K generates high vapor volume that can ignite on contact with electric heating coils or sparks.",
        emergencyProtocolText = "Lower thermostat to 340 K (66.8 °C) to maintain controlled, gentle reflux.",
        icon = Icons.Default.Warning,
        canAutoQuenchTemp = true
      )
    }

    // 6. PRESET HAZARD: NO2 Toxic Fume Burst Risk
    if (preset == ReactionPreset.NO2_DIMERIZATION && (temperatureKelvin > 520f || pressureAtm > 30f)) {
      return LaboratoryHazard(
        id = "TOXIC_NO2_HAZARD",
        title = "TOXIC FUME HAZARD: High-Concentration Nitrogen Dioxide Risk",
        severity = SafetySeverity.CAUTION,
        parameterName = "NO2 Thermal-Pressure State",
        currentValueFormatted = String.format(Locale.US, "%.1f K • %.1f atm", temperatureKelvin, pressureAtm),
        safeThresholdFormatted = "Recommended: T ≤ 450 K • P ≤ 20 atm",
        consequencesText = "High internal concentration of corrosive, pulmonary-irritant nitrogen dioxide (NO2) gas under pressure. Potential catastrophic acute respiratory hazard if seal breaches.",
        scientificReasonText = "Thermal dissociation favors deep brown NO2 over colorless N2O4 at elevated temperatures. Nitrogen dioxide reacts with lung moisture to form nitric acid (HNO3), causing delayed pulmonary edema.",
        emergencyProtocolText = "Verify exhaust scrubber hood is at maximum ventilation. Reduce temperature to shift equilibrium to liquid N2O4.",
        icon = Icons.Default.Warning,
        canAutoQuenchTemp = true,
        canAutoRelievePressure = true
      )
    }

    // 7. CAUTION: Cryogenic Freeze-Out & Gasket Brittleness
    if (temperatureKelvin < 210f) {
      return LaboratoryHazard(
        id = "CRYOGENIC_VACUUM",
        title = "CRYOGENIC CAUTION: Cold Embrittlement & Negative Pressure",
        severity = SafetySeverity.CAUTION,
        parameterName = "Cryogenic Temperature",
        currentValueFormatted = String.format(Locale.US, "%.1f K (%.1f °C)", temperatureKelvin, temperatureKelvin - 273.15f),
        safeThresholdFormatted = "Min Service Temperature: 220.0 K (-53.1 °C)",
        consequencesText = "Seal elastomer glass transition (embrittlement) causing vacuum leak. Condensation of atmospheric gases inside reaction lines.",
        scientificReasonText = "At cryogenic temperatures, fluoroelastomer O-rings transition below their glass transition temperature (Tg), becoming brittle and losing elastic sealing force.",
        emergencyProtocolText = "Slowly warm system to 273 K before adjusting vessel pressures.",
        icon = Icons.Default.AcUnit,
        canAutoQuenchTemp = true
      )
    }

    return null
  }
}

/**
 * Animated Hazard Banner shown directly in the LaboratoryBoard when settings exceed thresholds.
 */
@Composable
fun SafetyHazardBanner(
  hazard: LaboratoryHazard,
  onOpenProtocol: () -> Unit,
  onQuickRelief: (() -> Unit)? = null,
  modifier: Modifier = Modifier
) {
  val isCritical = hazard.severity == SafetySeverity.BLOCKED || hazard.severity == SafetySeverity.HAZARD

  // Pulsing animation for high hazard
  val infiniteTransition = rememberInfiniteTransition(label = "hazard_pulse")
  val pulseAlpha by infiniteTransition.animateFloat(
    initialValue = 0.85f,
    targetValue = 1.0f,
    animationSpec = infiniteRepeatable(
      animation = tween(600, easing = LinearEasing),
      repeatMode = RepeatMode.Reverse
    ),
    label = "pulse_alpha"
  )

  val bgColor = if (isCritical) Color(0xFFFEF2F2) else Color(0xFFFFFBEB)
  val borderColor = if (isCritical) Color(0xFFF87171) else Color(0xFFFCD34D)
  val textColor = if (isCritical) Color(0xFF991B1B) else Color(0xFF92400E)
  val iconColor = if (isCritical) Color(0xFFDC2626) else Color(0xFFD97706)

  Surface(
    color = bgColor.copy(alpha = pulseAlpha),
    shape = RoundedCornerShape(12.dp),
    border = BorderStroke(1.5.dp, borderColor),
    modifier = modifier
      .fillMaxWidth()
      .testTag("safety_hazard_banner")
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(12.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween
    ) {
      Row(
        modifier = Modifier.weight(1f),
        verticalAlignment = Alignment.CenterVertically
      ) {
        Box(
          contentAlignment = Alignment.Center,
          modifier = Modifier
            .size(34.dp)
            .clip(CircleShape)
            .background(if (isCritical) Color(0xFFFEE2E2) else Color(0xFFFEF3C7))
        ) {
          Icon(
            imageVector = hazard.icon,
            contentDescription = "Hazard Warning",
            tint = iconColor,
            modifier = Modifier.size(20.dp)
          )
        }
        Spacer(modifier = Modifier.width(10.dp))
        Column {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
              text = if (isCritical) "SIMULATED HAZARD WARNING" else "SAFETY CAUTION",
              style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.Bold,
                color = iconColor,
                fontSize = 9.sp,
                letterSpacing = 0.5.sp
              )
            )
            Spacer(modifier = Modifier.width(6.dp))
            Box(
              modifier = Modifier
                .size(6.dp)
                .clip(CircleShape)
                .background(iconColor)
            )
          }
          Text(
            text = hazard.title,
            style = MaterialTheme.typography.titleSmall.copy(
              fontWeight = FontWeight.Bold,
              color = textColor,
              fontSize = 11.5.sp
            ),
            maxLines = 1
          )
          Text(
            text = "${hazard.parameterName}: ${hazard.currentValueFormatted} (${hazard.safeThresholdFormatted})",
            style = MaterialTheme.typography.bodySmall.copy(
              color = textColor.copy(alpha = 0.85f),
              fontSize = 10.sp
            ),
            maxLines = 1
          )
        }
      }

      Spacer(modifier = Modifier.width(8.dp))

      // Action Button to view protocol overlay
      Button(
        onClick = onOpenProtocol,
        colors = ButtonDefaults.buttonColors(
          containerColor = if (isCritical) Color(0xFFDC2626) else Navy900
        ),
        shape = RoundedCornerShape(8.dp),
        modifier = Modifier
          .height(38.dp)
          .testTag("view_safety_protocol_button")
      ) {
        Icon(
          imageVector = Icons.Default.Security,
          contentDescription = null,
          tint = Color.White,
          modifier = Modifier.size(14.dp)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
          text = "Protocol",
          style = MaterialTheme.typography.labelSmall.copy(
            fontWeight = FontWeight.Bold,
            color = Color.White,
            fontSize = 11.sp
          )
        )
      }
    }
  }
}

/**
 * Full SafetyProtocol Overlay Dialog that presents simulated hazard details,
 * scientific context, and interactive safety relief controls.
 */
@Composable
fun SafetyProtocolOverlay(
  hazard: LaboratoryHazard,
  onDismiss: () -> Unit,
  onEmergencyRelief: (() -> Unit)? = null,
  onQuenchCooling: (() -> Unit)? = null,
  onDiluteCatalyst: (() -> Unit)? = null,
  modifier: Modifier = Modifier
) {
  val isCritical = hazard.severity == SafetySeverity.BLOCKED || hazard.severity == SafetySeverity.HAZARD
  var acknowledgedInSimulation by remember { mutableStateOf(false) }

  Dialog(onDismissRequest = onDismiss) {
    Surface(
      shape = RoundedCornerShape(16.dp),
      color = Color.White,
      shadowElevation = 12.dp,
      modifier = modifier
        .fillMaxWidth()
        .padding(horizontal = 4.dp, vertical = 12.dp)
        .testTag("safety_protocol_overlay")
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .verticalScroll(rememberScrollState())
          .padding(20.dp)
      ) {
        // -------------------------------------------------------------
        // 1. HEADER: Hazard Badge & Close Button
        // -------------------------------------------------------------
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
              contentAlignment = Alignment.Center,
              modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(if (isCritical) Color(0xFFFEE2E2) else Color(0xFFFEF3C7))
            ) {
              Icon(
                imageVector = hazard.icon,
                contentDescription = null,
                tint = if (isCritical) Color(0xFFDC2626) else Color(0xFFD97706),
                modifier = Modifier.size(24.dp)
              )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column {
              Surface(
                color = if (isCritical) Color(0xFFFEE2E2) else Color(0xFFFEF3C7),
                shape = RoundedCornerShape(12.dp)
              ) {
                Text(
                  text = if (isCritical) "CRITICAL SAFETY INTERLOCK" else "SAFETY ADVISORY PROTOCOL",
                  style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Bold,
                    color = if (isCritical) Color(0xFFB91C1C) else Color(0xFFB45309),
                    fontSize = 9.sp,
                    letterSpacing = 0.5.sp
                  ),
                  modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                )
              }
              Spacer(modifier = Modifier.height(2.dp))
              Text(
                text = "SIMULATED HAZARD ACTIVE",
                style = MaterialTheme.typography.titleMedium.copy(
                  fontWeight = FontWeight.Bold,
                  color = Navy900,
                  fontSize = 14.sp
                )
              )
            }
          }

          IconButton(
            onClick = onDismiss,
            modifier = Modifier.testTag("close_safety_protocol_button")
          ) {
            Icon(
              imageVector = Icons.Default.Close,
              contentDescription = "Close Safety Protocol",
              tint = Color(0xFF64748B)
            )
          }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // -------------------------------------------------------------
        // 2. HAZARD TITLE & TELEMETRY COMPARISON
        // -------------------------------------------------------------
        Text(
          text = hazard.title,
          style = MaterialTheme.typography.titleMedium.copy(
            fontWeight = FontWeight.Bold,
            color = if (isCritical) Color(0xFFB91C1C) else Color(0xFF92400E),
            fontSize = 14.sp
          )
        )

        Spacer(modifier = Modifier.height(8.dp))

        // Comparison Chip Card
        Surface(
          color = Color(0xFF0F172A),
          shape = RoundedCornerShape(10.dp),
          modifier = Modifier.fillMaxWidth()
        ) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Column {
              Text(
                text = "DETECTED VALUE",
                style = MaterialTheme.typography.labelSmall.copy(
                  color = Color(0xFF94A3B8),
                  fontSize = 9.sp,
                  fontWeight = FontWeight.Bold
                )
              )
              Text(
                text = hazard.currentValueFormatted,
                style = MaterialTheme.typography.bodyMedium.copy(
                  color = Color(0xFFF87171),
                  fontWeight = FontWeight.Bold,
                  fontFamily = FontFamily.Monospace,
                  fontSize = 12.sp
                )
              )
            }

            Column(horizontalAlignment = Alignment.End) {
              Text(
                text = "SAFE OPERATING THRESHOLD",
                style = MaterialTheme.typography.labelSmall.copy(
                  color = Color(0xFF94A3B8),
                  fontSize = 9.sp,
                  fontWeight = FontWeight.Bold
                )
              )
              Text(
                text = hazard.safeThresholdFormatted,
                style = MaterialTheme.typography.bodyMedium.copy(
                  color = Teal500,
                  fontWeight = FontWeight.Bold,
                  fontFamily = FontFamily.Monospace,
                  fontSize = 12.sp
                )
              )
            }
          }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // -------------------------------------------------------------
        // 3. PHYSICAL & CHEMICAL CONSEQUENCES
        // -------------------------------------------------------------
        Card(
          colors = CardDefaults.cardColors(containerColor = Color(0xFFFEF2F2)),
          border = BorderStroke(1.dp, Color(0xFFFCA5A5)),
          shape = RoundedCornerShape(10.dp),
          modifier = Modifier.fillMaxWidth()
        ) {
          Column(modifier = Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(
                imageVector = Icons.Default.Warning,
                contentDescription = null,
                tint = Color(0xFFDC2626),
                modifier = Modifier.size(16.dp)
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text(
                text = "SIMULATED PHYSICAL CONSEQUENCES",
                style = MaterialTheme.typography.labelSmall.copy(
                  fontWeight = FontWeight.Bold,
                  color = Color(0xFF991B1B),
                  fontSize = 10.sp
                )
              )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
              text = hazard.consequencesText,
              style = MaterialTheme.typography.bodySmall.copy(
                color = Color(0xFF7F1D1D),
                fontSize = 11.5.sp,
                lineHeight = 16.sp
              )
            )
          }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // -------------------------------------------------------------
        // 4. SCIENTIFIC PRINCIPLES
        // -------------------------------------------------------------
        Card(
          colors = CardDefaults.cardColors(containerColor = Color(0xFFF0FDF4)),
          border = BorderStroke(1.dp, Color(0xFFBBF7D0)),
          shape = RoundedCornerShape(10.dp),
          modifier = Modifier.fillMaxWidth()
        ) {
          Column(modifier = Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(
                imageVector = Icons.Default.Security,
                contentDescription = null,
                tint = Color(0xFF16A34A),
                modifier = Modifier.size(16.dp)
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text(
                text = "SCIENTIFIC REASONING & THERMODYNAMICS",
                style = MaterialTheme.typography.labelSmall.copy(
                  fontWeight = FontWeight.Bold,
                  color = Color(0xFF14532D),
                  fontSize = 10.sp
                )
              )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
              text = hazard.scientificReasonText,
              style = MaterialTheme.typography.bodySmall.copy(
                color = Color(0xFF166534),
                fontSize = 11.5.sp,
                lineHeight = 16.sp
              )
            )
          }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // -------------------------------------------------------------
        // 5. EMERGENCY PROCEDURE PROTOCOL
        // -------------------------------------------------------------
        Card(
          colors = CardDefaults.cardColors(containerColor = Color(0xFFF8FAFC)),
          border = BorderStroke(1.dp, BorderLight),
          shape = RoundedCornerShape(10.dp),
          modifier = Modifier.fillMaxWidth()
        ) {
          Column(modifier = Modifier.padding(12.dp)) {
            Text(
              text = "STANDARD LABORATORY MITIGATION PROTOCOL",
              style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.Bold,
                color = Navy900,
                fontSize = 10.sp
              )
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
              text = hazard.emergencyProtocolText,
              style = MaterialTheme.typography.bodySmall.copy(
                color = Color(0xFF334155),
                fontSize = 11.5.sp,
                lineHeight = 16.sp
              )
            )
          }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // -------------------------------------------------------------
        // 6. INTERACTIVE MITIGATION CONTROLS
        // -------------------------------------------------------------
        Text(
          text = "EXECUTE SIMULATED SAFETY CONTROLS",
          style = MaterialTheme.typography.labelSmall.copy(
            fontWeight = FontWeight.Bold,
            color = Navy900,
            letterSpacing = 0.5.sp,
            fontSize = 10.sp
          )
        )

        Spacer(modifier = Modifier.height(8.dp))

        Column(
          modifier = Modifier.fillMaxWidth(),
          verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          // Action 1: Emergency Pressure Relief
          if (hazard.canAutoRelievePressure && onEmergencyRelief != null) {
            Button(
              onClick = {
                onEmergencyRelief.invoke()
                onDismiss.invoke()
              },
              colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0284C7)),
              shape = RoundedCornerShape(10.dp),
              modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("emergency_relief_button")
            ) {
              Icon(imageVector = Icons.Default.Compress, contentDescription = null, tint = Color.White)
              Spacer(modifier = Modifier.width(8.dp))
              Text(
                text = "Engage Emergency Pressure Relief (Vent to 1.0 atm)",
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                color = Color.White
              )
            }
          }

          // Action 2: Rapid Quench Cooling
          if (hazard.canAutoQuenchTemp && onQuenchCooling != null) {
            Button(
              onClick = {
                onQuenchCooling.invoke()
                onDismiss.invoke()
              },
              colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0F766E)),
              shape = RoundedCornerShape(10.dp),
              modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("quench_cooling_button")
            ) {
              Icon(imageVector = Icons.Default.Thermostat, contentDescription = null, tint = Color.White)
              Spacer(modifier = Modifier.width(8.dp))
              Text(
                text = "Activate Cryogenic Quench (Cool to 298.15 K)",
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                color = Color.White
              )
            }
          }

          // Action 3: Dilute Catalyst
          if (hazard.canAutoDiluteCatalyst && onDiluteCatalyst != null) {
            Button(
              onClick = {
                onDiluteCatalyst.invoke()
                onDismiss.invoke()
              },
              colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF16A34A)),
              shape = RoundedCornerShape(10.dp),
              modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("dilute_catalyst_button")
            ) {
              Icon(imageVector = Icons.Default.Bolt, contentDescription = null, tint = Color.White)
              Spacer(modifier = Modifier.width(8.dp))
              Text(
                text = "Inject Diluent Buffer (Reduce Catalyst to 0.10 M)",
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                color = Color.White
              )
            }
          }

          // Action 4: Acknowledge & Continue in Safety Simulation Mode
          OutlinedButton(
            onClick = {
              acknowledgedInSimulation = true
              onDismiss.invoke()
            },
            shape = RoundedCornerShape(10.dp),
            border = BorderStroke(1.dp, BorderLight),
            modifier = Modifier
              .fillMaxWidth()
              .height(48.dp)
              .testTag("acknowledge_hazard_button")
          ) {
            Icon(imageVector = Icons.Default.Check, contentDescription = null, tint = Navy900)
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = "Acknowledge & Continue (Safety Simulation Mode)",
              fontWeight = FontWeight.Medium,
              fontSize = 12.sp,
              color = Navy900
            )
          }
        }
      }
    }
  }
}
