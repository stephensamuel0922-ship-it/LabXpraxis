package com.example.ui.components

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Compress
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Thermostat
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.local.AppDatabase
import com.example.data.local.entity.ReactionLog
import com.example.data.local.entity.VolatilityRisk
import com.example.ui.theme.BorderLight
import com.example.ui.theme.Navy800
import com.example.ui.theme.Navy900
import com.example.ui.theme.Teal500
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Dialog displaying historical chemical reaction logs persisted in Room,
 * including operational parameters, volatility classifications, and simulation outcomes.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ReactionLogsDialog(
  reactionIdFilter: String? = null,
  onDismiss: () -> Unit
) {
  val context = LocalContext.current
  val database = remember { AppDatabase.getDatabase(context) }
  val repository = remember {
    com.example.data.local.ExperimentRepository(
      database.experimentDao(),
      database.laboratoryStatusDao(),
      database.simulationNoteDao(),
      database.reactionLogDao()
    )
  }

  val allLogs by repository.allReactionLogs.collectAsState(initial = emptyList())
  val scope = rememberCoroutineScope()

  var selectedFilter by remember { mutableStateOf("ALL") } // ALL, VOLATILE, CONTROLLED

  val filteredLogs = remember(allLogs, selectedFilter, reactionIdFilter) {
    allLogs.filter { log ->
      val matchesReaction = reactionIdFilter == null || log.reactionId == reactionIdFilter
      val matchesRisk = when (selectedFilter) {
        "VOLATILE" -> log.volatilityRisk == VolatilityRisk.HIGH.name || log.volatilityRisk == VolatilityRisk.CRITICAL.name
        "CONTROLLED" -> log.volatilityRisk == VolatilityRisk.LOW.name || log.volatilityRisk == VolatilityRisk.MODERATE.name
        else -> true
      }
      matchesReaction && matchesRisk
    }
  }

  Dialog(onDismissRequest = onDismiss) {
    Surface(
      shape = RoundedCornerShape(20.dp),
      color = Color.White,
      shadowElevation = 16.dp,
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 4.dp, vertical = 12.dp)
        .testTag("reaction_logs_dialog")
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(20.dp)
      ) {
        // Header Row
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
              modifier = Modifier
                .size(36.dp)
                .background(Color(0xFFEFF6FF), CircleShape),
              contentAlignment = Alignment.Center
            ) {
              Icon(
                imageVector = Icons.Default.History,
                contentDescription = null,
                tint = Navy900,
                modifier = Modifier.size(20.dp)
              )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column {
              Text(
                text = "CHEMICAL REACTION LOGS",
                style = MaterialTheme.typography.labelSmall.copy(
                  fontWeight = FontWeight.Bold,
                  color = Teal500,
                  letterSpacing = 0.5.sp
                )
              )
              Text(
                text = "Simulation Execution History",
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

        Spacer(modifier = Modifier.height(12.dp))

        // Summary Bar & Action
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Text(
            text = "${allLogs.size} Total Reaction Runs Recorded",
            style = MaterialTheme.typography.bodySmall.copy(
              color = Color(0xFF64748B),
              fontWeight = FontWeight.SemiBold,
              fontSize = 11.5.sp
            )
          )

          if (allLogs.isNotEmpty()) {
            OutlinedButton(
              onClick = {
                scope.launch { repository.clearReactionLogs() }
              },
              shape = RoundedCornerShape(8.dp),
              modifier = Modifier
                .height(32.dp)
                .testTag("clear_reaction_logs_button")
            ) {
              Icon(imageVector = Icons.Default.DeleteSweep, contentDescription = null, modifier = Modifier.size(14.dp))
              Spacer(modifier = Modifier.width(4.dp))
              Text("Clear Logs", fontSize = 10.sp, color = Color(0xFFDC2626))
            }
          }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Filter chips
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          FilterChipItem("All Runs (${allLogs.size})", isSelected = selectedFilter == "ALL") {
            selectedFilter = "ALL"
          }
          FilterChipItem("Volatile Only", isSelected = selectedFilter == "VOLATILE") {
            selectedFilter = "VOLATILE"
          }
          FilterChipItem("Controlled", isSelected = selectedFilter == "CONTROLLED") {
            selectedFilter = "CONTROLLED"
          }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Logs List
        if (filteredLogs.isEmpty()) {
          Box(
            modifier = Modifier
              .fillMaxWidth()
              .height(180.dp)
              .clip(RoundedCornerShape(12.dp))
              .background(Color(0xFFF8FAFC)),
            contentAlignment = Alignment.Center
          ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
              Icon(imageVector = Icons.Default.Science, contentDescription = null, tint = Color(0xFF94A3B8), modifier = Modifier.size(36.dp))
              Spacer(modifier = Modifier.height(8.dp))
              Text("No reaction logs recorded yet", color = Color(0xFF64748B), fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
              Text("Initiate a chemical simulation to log parameters and outcomes.", color = Color(0xFF94A3B8), fontSize = 11.sp)
            }
          }
        } else {
          LazyColumn(
            modifier = Modifier
              .fillMaxWidth()
              .heightIn(max = 380.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
          ) {
            items(filteredLogs, key = { it.id }) { log ->
              ReactionLogItemCard(log = log, onDelete = {
                scope.launch { repository.deleteReactionLogById(log.id) }
              })
            }
          }
        }
      }
    }
  }
}

@Composable
private fun ReactionLogItemCard(
  log: ReactionLog,
  onDelete: () -> Unit
) {
  val riskEnum = try {
    VolatilityRisk.valueOf(log.volatilityRisk)
  } catch (e: Exception) {
    VolatilityRisk.LOW
  }

  val riskColor = when (riskEnum) {
    VolatilityRisk.CRITICAL -> Color(0xFFDC2626)
    VolatilityRisk.HIGH -> Color(0xFFD97706)
    VolatilityRisk.MODERATE -> Color(0xFF2563EB)
    else -> Color(0xFF16A34A)
  }

  val timeFormatter = remember { SimpleDateFormat("hh:mm:ss a", Locale.getDefault()) }
  val formattedTime = remember(log.timestamp) { timeFormatter.format(Date(log.timestamp)) }

  Card(
    colors = CardDefaults.cardColors(containerColor = Color(0xFFF8FAFC)),
    border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
    shape = RoundedCornerShape(12.dp),
    modifier = Modifier
      .fillMaxWidth()
      .testTag("reaction_log_item")
  ) {
    Column(modifier = Modifier.padding(12.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Surface(
            color = riskColor.copy(alpha = 0.12f),
            shape = RoundedCornerShape(6.dp),
            border = BorderStroke(1.dp, riskColor.copy(alpha = 0.3f))
          ) {
            Text(
              text = riskEnum.label,
              color = riskColor,
              fontWeight = FontWeight.Bold,
              fontSize = 9.5.sp,
              modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
            )
          }

          if (log.wasUserConfirmed) {
            Spacer(modifier = Modifier.width(6.dp))
            Surface(
              color = Color(0xFFF0FDF4),
              shape = RoundedCornerShape(6.dp),
              border = BorderStroke(1.dp, Color(0xFFBBF7D0))
            ) {
              Text(
                text = "✓ SAFETY CONFIRMED",
                color = Color(0xFF16A34A),
                fontWeight = FontWeight.Bold,
                fontSize = 9.sp,
                modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
              )
            }
          }
        }

        Text(
          text = formattedTime,
          style = MaterialTheme.typography.bodySmall.copy(color = Color(0xFF94A3B8), fontSize = 10.sp)
        )
      }

      Spacer(modifier = Modifier.height(6.dp))

      Text(
        text = log.reactionTitle,
        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, color = Navy900)
      )

      Text(
        text = log.balancedEquation,
        style = MaterialTheme.typography.bodySmall.copy(
          fontFamily = FontFamily.Monospace,
          color = Color(0xFF475569),
          fontSize = 10.5.sp
        )
      )

      Spacer(modifier = Modifier.height(8.dp))

      // Parameters Grid
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .clip(RoundedCornerShape(8.dp))
          .background(Color(0xFFF1F5F9))
          .padding(8.dp),
        horizontalArrangement = Arrangement.SpaceBetween
      ) {
        Column {
          Text("TEMPERATURE", fontSize = 8.5.sp, fontWeight = FontWeight.Bold, color = Color(0xFF64748B))
          Text(String.format(Locale.US, "%.1f K", log.temperatureKelvin), fontWeight = FontWeight.Bold, fontSize = 11.sp, color = Navy900)
        }
        Column {
          Text("PRESSURE", fontSize = 8.5.sp, fontWeight = FontWeight.Bold, color = Color(0xFF64748B))
          Text(String.format(Locale.US, "%.2f atm", log.pressureAtm), fontWeight = FontWeight.Bold, fontSize = 11.sp, color = Navy900)
        }
        Column {
          Text("CONVERSION", fontSize = 8.5.sp, fontWeight = FontWeight.Bold, color = Color(0xFF64748B))
          Text(String.format(Locale.US, "%.1f%%", log.finalConversionPercent), fontWeight = FontWeight.Bold, fontSize = 11.sp, color = Color(0xFF2563EB))
        }
        Column {
          Text("YIELD", fontSize = 8.5.sp, fontWeight = FontWeight.Bold, color = Color(0xFF64748B))
          Text(String.format(Locale.US, "%.1f%%", log.equilibriumYieldPercent), fontWeight = FontWeight.Bold, fontSize = 11.sp, color = Color(0xFF16A34A))
        }
      }

      if (log.catalystName != null && log.catalystConcentrationMolar > 0.0) {
        Spacer(modifier = Modifier.height(4.dp))
        Text(
          text = "Catalyst: ${log.catalystName} (${String.format(Locale.US, "%.2f M", log.catalystConcentrationMolar)})",
          fontSize = 10.sp,
          color = Color(0xFF7C3AED),
          fontWeight = FontWeight.Medium
        )
      }

      if (!log.safetyAlertsEncountered.isNullOrBlank()) {
        Spacer(modifier = Modifier.height(4.dp))
        Text(
          text = "⚠️ Alert: ${log.safetyAlertsEncountered}",
          fontSize = 10.sp,
          color = Color(0xFFDC2626),
          fontWeight = FontWeight.SemiBold
        )
      }
    }
  }
}

@Composable
private fun FilterChipItem(
  label: String,
  isSelected: Boolean,
  onClick: () -> Unit
) {
  Box(
    modifier = Modifier
      .clip(RoundedCornerShape(6.dp))
      .background(if (isSelected) Navy900 else Color(0xFFF1F5F9))
      .clickable(onClick = onClick)
      .padding(horizontal = 8.dp, vertical = 4.dp)
  ) {
    Text(
      text = label,
      fontSize = 10.sp,
      fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
      color = if (isSelected) Color.White else Color(0xFF475569)
    )
  }
}
