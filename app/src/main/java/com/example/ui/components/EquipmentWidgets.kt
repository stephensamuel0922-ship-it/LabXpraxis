package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.Thermostat
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.BorderLight
import com.example.ui.theme.Navy800
import com.example.ui.theme.Navy900
import com.example.ui.theme.Teal500

@Composable
fun BunsenControlCard(
  isActive: Boolean,
  onToggle: (Boolean) -> Unit,
  power: Float,
  onPowerChange: (Float) -> Unit,
  isSafetyFlame: Boolean,
  onSafetyToggle: (Boolean) -> Unit,
  modifier: Modifier = Modifier
) {
  Card(
    colors = CardDefaults.cardColors(containerColor = Color.White),
    border = androidx.compose.foundation.BorderStroke(1.dp, BorderLight),
    shape = RoundedCornerShape(12.dp),
    modifier = modifier.fillMaxWidth()
  ) {
    Column(modifier = Modifier.padding(12.dp)) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier.fillMaxWidth()
      ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(
            imageVector = Icons.Default.LocalFireDepartment,
            contentDescription = null,
            tint = if (isActive) Color(0xFFEF4444) else Color(0xFF94A3B8),
            modifier = Modifier.size(20.dp)
          )
          Spacer(modifier = Modifier.width(8.dp))
          Text(
            text = "Bunsen Burner",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = Navy900)
          )
        }
        Switch(
          checked = isActive,
          onCheckedChange = onToggle,
          colors = SwitchDefaults.colors(
            checkedThumbColor = Color.White,
            checkedTrackColor = Teal500
          ),
          modifier = Modifier.testTag("bunsen_switch")
        )
      }

      if (isActive) {
        Spacer(modifier = Modifier.height(8.dp))
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
          modifier = Modifier.fillMaxWidth()
        ) {
          Text(
            text = if (isSafetyFlame) "Air Collar: Closed (Yellow Safety)" else "Air Collar: Open (Roaring Blue)",
            style = MaterialTheme.typography.bodySmall.copy(color = Color(0xFF64748B))
          )
          Button(
            onClick = { onSafetyToggle(!isSafetyFlame) },
            colors = ButtonDefaults.buttonColors(
              containerColor = if (isSafetyFlame) Color(0xFFFEF3C7) else Color(0xFFE0F2FE),
              contentColor = if (isSafetyFlame) Color(0xFFB45309) else Color(0xFF0369A1)
            ),
            shape = RoundedCornerShape(8.dp),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 8.dp, vertical = 2.dp)
          ) {
            Text(text = if (isSafetyFlame) "Set Blue" else "Set Yellow", fontSize = 11.sp)
          }
        }

        Spacer(modifier = Modifier.height(4.dp))
        Text(
          text = "Flame Heat Power: ${(power * 100).toInt()}%",
          style = MaterialTheme.typography.labelSmall.copy(color = Navy900)
        )
        Slider(
          value = power,
          onValueChange = onPowerChange,
          valueRange = 0.2f..1.0f,
          colors = SliderDefaults.colors(thumbColor = Teal500, activeTrackColor = Teal500),
          modifier = Modifier.testTag("bunsen_power_slider")
        )
      }
    }
  }
}

@Composable
fun StirrerControlCard(
  isActive: Boolean,
  onToggle: (Boolean) -> Unit,
  rpm: Int,
  onRpmChange: (Int) -> Unit,
  modifier: Modifier = Modifier
) {
  Card(
    colors = CardDefaults.cardColors(containerColor = Color.White),
    border = androidx.compose.foundation.BorderStroke(1.dp, BorderLight),
    shape = RoundedCornerShape(12.dp),
    modifier = modifier.fillMaxWidth()
  ) {
    Column(modifier = Modifier.padding(12.dp)) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier.fillMaxWidth()
      ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(
            imageVector = Icons.Default.Sync,
            contentDescription = null,
            tint = if (isActive) Teal500 else Color(0xFF94A3B8),
            modifier = Modifier.size(20.dp)
          )
          Spacer(modifier = Modifier.width(8.dp))
          Text(
            text = "Magnetic Stirrer",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = Navy900)
          )
        }
        Switch(
          checked = isActive,
          onCheckedChange = onToggle,
          colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = Teal500),
          modifier = Modifier.testTag("stirrer_switch")
        )
      }

      if (isActive) {
        Spacer(modifier = Modifier.height(6.dp))
        Text(
          text = "Vortex Speed: $rpm RPM",
          style = MaterialTheme.typography.labelSmall.copy(color = Navy900)
        )
        Slider(
          value = rpm.toFloat(),
          onValueChange = { onRpmChange(it.toInt()) },
          valueRange = 100f..1500f,
          steps = 13,
          colors = SliderDefaults.colors(thumbColor = Teal500, activeTrackColor = Teal500),
          modifier = Modifier.testTag("stirrer_rpm_slider")
        )
      }
    }
  }
}

@Composable
fun PipetteDispenserCard(
  volumeToDispense: Double,
  onVolumeChange: (Double) -> Unit,
  onDispense: () -> Unit,
  onTitrateDrop: () -> Unit,
  modifier: Modifier = Modifier
) {
  Card(
    colors = CardDefaults.cardColors(containerColor = Color.White),
    border = androidx.compose.foundation.BorderStroke(1.dp, BorderLight),
    shape = RoundedCornerShape(12.dp),
    modifier = modifier.fillMaxWidth()
  ) {
    Column(modifier = Modifier.padding(12.dp)) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
          imageVector = Icons.Default.WaterDrop,
          contentDescription = null,
          tint = Teal500,
          modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
          text = "Precision Dispenser / Burette",
          style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = Navy900)
        )
      }

      Spacer(modifier = Modifier.height(8.dp))
      Text(
        text = "Transfer Volume: ${String.format("%.1f", volumeToDispense)} mL",
        style = MaterialTheme.typography.labelMedium.copy(color = Navy900)
      )

      Slider(
        value = volumeToDispense.toFloat(),
        onValueChange = { onVolumeChange(it.toDouble()) },
        valueRange = 1.0f..50.0f,
        colors = SliderDefaults.colors(thumbColor = Teal500, activeTrackColor = Teal500),
        modifier = Modifier.testTag("dispense_volume_slider")
      )

      Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxWidth()
      ) {
        Button(
          onClick = onTitrateDrop,
          colors = ButtonDefaults.buttonColors(containerColor = Navy800, contentColor = Color.White),
          shape = RoundedCornerShape(8.dp),
          modifier = Modifier
            .weight(1f)
            .testTag("dropwise_titrate_button")
        ) {
          Text(text = "Drop (0.05 mL)", fontSize = 12.sp)
        }

        Button(
          onClick = onDispense,
          colors = ButtonDefaults.buttonColors(containerColor = Teal500, contentColor = Navy900),
          shape = RoundedCornerShape(8.dp),
          modifier = Modifier
            .weight(1f)
            .testTag("dispense_batch_button")
        ) {
          Text(text = "Dispense Batch", fontWeight = FontWeight.Bold, fontSize = 12.sp)
        }
      }
    }
  }
}

@Composable
fun MeasurementReadoutRow(
  temperature: Double,
  ph: Double,
  volume: Double,
  modifier: Modifier = Modifier
) {
  Row(
    horizontalArrangement = Arrangement.spacedBy(8.dp),
    modifier = modifier.fillMaxWidth()
  ) {
    // Temperature LCD Widget
    Box(
      modifier = Modifier
        .weight(1f)
        .background(Color(0xFF0F172A), RoundedCornerShape(10.dp))
        .border(1.dp, Color(0xFF334155), RoundedCornerShape(10.dp))
        .padding(8.dp)
    ) {
      Column {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(
            imageVector = Icons.Default.Thermostat,
            contentDescription = null,
            tint = if (temperature > 50.0) Color(0xFFF87171) else Color(0xFF38BDF8),
            modifier = Modifier.size(14.dp)
          )
          Spacer(modifier = Modifier.width(4.dp))
          Text(text = "TEMP", style = MaterialTheme.typography.labelSmall.copy(color = Color(0xFF94A3B8), fontSize = 10.sp))
        }
        Text(
          text = "${String.format("%.1f", temperature)} °C",
          style = MaterialTheme.typography.titleMedium.copy(
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF38BDF8)
          )
        )
      }
    }

    // Digital pH Widget
    Box(
      modifier = Modifier
        .weight(1f)
        .background(Color(0xFF0F172A), RoundedCornerShape(10.dp))
        .border(1.dp, Color(0xFF334155), RoundedCornerShape(10.dp))
        .padding(8.dp)
    ) {
      Column {
        Text(text = "DIGITAL pH", style = MaterialTheme.typography.labelSmall.copy(color = Color(0xFF94A3B8), fontSize = 10.sp))
        Text(
          text = String.format("%.2f", ph),
          style = MaterialTheme.typography.titleMedium.copy(
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold,
            color = if (ph < 7.0) Color(0xFFF87171) else if (ph > 7.0) Color(0xFF818CF8) else Color(0xFF4ADE80)
          )
        )
      }
    }

    // Total Volume Widget
    Box(
      modifier = Modifier
        .weight(1f)
        .background(Color(0xFF0F172A), RoundedCornerShape(10.dp))
        .border(1.dp, Color(0xFF334155), RoundedCornerShape(10.dp))
        .padding(8.dp)
    ) {
      Column {
        Text(text = "VOLUME", style = MaterialTheme.typography.labelSmall.copy(color = Color(0xFF94A3B8), fontSize = 10.sp))
        Text(
          text = "${String.format("%.1f", volume)} mL",
          style = MaterialTheme.typography.titleMedium.copy(
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold,
            color = Color(0xFFF1F5F9)
          )
        )
      }
    }
  }
}
