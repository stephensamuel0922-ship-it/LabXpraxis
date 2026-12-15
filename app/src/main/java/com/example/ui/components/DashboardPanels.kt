package com.example.ui.components

import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.engine.ReactionResult
import com.example.ui.theme.BorderLight
import com.example.ui.theme.Navy800
import com.example.ui.theme.Navy900
import com.example.ui.theme.Teal500

@Composable
fun DashboardTabsPanel(
  reactionResult: ReactionResult?,
  currentPh: Double,
  observations: List<String>,
  onAddNote: (String) -> Unit,
  onAskTutor: (String) -> Unit,
  modifier: Modifier = Modifier
) {
  var selectedTab by remember { mutableStateOf(0) }
  val tabs = listOf("Equation", "pH Spectrum", "Observations", "Kinetics", "AI Tutor")

  Card(
    colors = CardDefaults.cardColors(containerColor = Color.White),
    border = androidx.compose.foundation.BorderStroke(1.dp, BorderLight),
    shape = RoundedCornerShape(16.dp),
    modifier = modifier.fillMaxWidth()
  ) {
    Column {
      ScrollableTabRow(
        selectedTabIndex = selectedTab,
        containerColor = Color(0xFFF8FAFC),
        contentColor = Navy900,
        edgePadding = 8.dp,
        modifier = Modifier.fillMaxWidth()
      ) {
        tabs.forEachIndexed { index, title ->
          Tab(
            selected = selectedTab == index,
            onClick = { selectedTab = index },
            text = {
              Text(
                text = title,
                fontWeight = if (selectedTab == index) FontWeight.Bold else FontWeight.Normal,
                color = if (selectedTab == index) Teal500 else Navy900,
                fontSize = 13.sp
              )
            }
          )
        }
      }

      Box(modifier = Modifier.padding(14.dp)) {
        when (selectedTab) {
          0 -> EquationPanel(reactionResult)
          1 -> PhSpectrumPanel(currentPh)
          2 -> ObservationNotesPanel(observations, onAddNote)
          3 -> ReactionKineticsVisualizer()
          4 -> TutorDockPanel(
            reactionResult = reactionResult,
            currentPh = currentPh,
            onAskTutor = onAskTutor
          )
        }
      }
    }
  }
}

@Composable
fun EquationPanel(reactionResult: ReactionResult?) {
  Column(modifier = Modifier.fillMaxWidth()) {
    if (reactionResult != null) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
          modifier = Modifier
            .size(8.dp)
            .clip(CircleShape)
            .background(Color(0xFF16A34A))
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
          text = reactionResult.reactionName,
          style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = Navy900)
        )
      }

      Spacer(modifier = Modifier.height(8.dp))

      Box(
        modifier = Modifier
          .fillMaxWidth()
          .background(Color(0xFF0F172A), RoundedCornerShape(8.dp))
          .padding(10.dp)
      ) {
        Column {
          Text(
            text = "BALANCED EQUATION",
            style = MaterialTheme.typography.labelSmall.copy(color = Color(0xFF94A3B8), fontSize = 10.sp)
          )
          Spacer(modifier = Modifier.height(2.dp))
          Text(
            text = reactionResult.balancedEquation,
            style = MaterialTheme.typography.bodyMedium.copy(
              fontFamily = FontFamily.Monospace,
              fontWeight = FontWeight.SemiBold,
              color = Color(0xFF38BDF8)
            )
          )
        }
      }

      Spacer(modifier = Modifier.height(6.dp))

      Text(
        text = "Net Ionic: ${reactionResult.netIonicEquation}",
        style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace, color = Color(0xFF475569))
      )
      Text(
        text = "Enthalpy: ΔH = ${reactionResult.deltaH} kJ/mol (${if (reactionResult.deltaH < 0) "Exothermic" else "Endothermic"})",
        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium, color = if (reactionResult.deltaH < 0) Color(0xFFDC2626) else Color(0xFF2563EB))
      )

      Spacer(modifier = Modifier.height(10.dp))

      // Learn From MIT Card for this active reaction result
      LearnFromMitCard(
        experimentTitle = reactionResult.reactionName,
        departmentName = "Chemistry",
        compact = true
      )
    } else {
      Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
          .fillMaxWidth()
          .padding(vertical = 12.dp)
      ) {
        Icon(
          imageVector = Icons.Default.Info,
          contentDescription = null,
          tint = Color(0xFF94A3B8),
          modifier = Modifier.size(24.dp)
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
          text = "No active chemical reaction detected",
          style = MaterialTheme.typography.bodyMedium.copy(color = Color(0xFF64748B))
        )
        Text(
          text = "Dispense reagents from the Chemical Shelf into the vessel to initiate reaction equilibria.",
          style = MaterialTheme.typography.bodySmall.copy(color = Color(0xFF94A3B8)),
          fontSize = 11.sp
        )
      }
    }
  }
}

@Composable
fun PhSpectrumPanel(currentPh: Double) {
  Column(modifier = Modifier.fillMaxWidth()) {
    Row(
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
      modifier = Modifier.fillMaxWidth()
    ) {
      Text(
        text = "pH INDICATOR SPECTRUM",
        style = MaterialTheme.typography.labelSmall.copy(color = Color(0xFF64748B), fontWeight = FontWeight.Bold)
      )
      Text(
        text = "pH ${String.format("%.2f", currentPh)} (${when {
          currentPh < 6.5 -> "Acidic"
          currentPh > 7.5 -> "Alkaline / Basic"
          else -> "Neutral"
        }})",
        style = MaterialTheme.typography.titleMedium.copy(
          fontFamily = FontFamily.Monospace,
          fontWeight = FontWeight.Bold,
          color = Navy900
        )
      )
    }

    Spacer(modifier = Modifier.height(8.dp))

    // 0 to 14 Rainbow spectrum bar with needle pointer
    Canvas(
      modifier = Modifier
        .fillMaxWidth()
        .height(30.dp)
    ) {
      val w = size.width
      val h = size.height

      // Continuous gradient bar
      drawRoundRect(
        brush = Brush.horizontalGradient(
          colors = listOf(
            Color(0xFFDC2626), // 0 Red
            Color(0xFFEA580C), // 3 Orange
            Color(0xFFFACC15), // 6 Yellow
            Color(0xFF16A34A), // 7 Green
            Color(0xFF0284C7), // 9 Blue
            Color(0xFF7C3AED), // 12 Violet
            Color(0xFF4C1D95)  // 14 Purple
          )
        ),
        topLeft = Offset(0f, 10f),
        size = Size(w, h - 10f),
        cornerRadius = androidx.compose.ui.geometry.CornerRadius(4f, 4f)
      )

      // Needle position
      val needleX = (currentPh / 14.0).toFloat().coerceIn(0f, 1f) * w
      val pointerPath = Path().apply {
        moveTo(needleX, 10f)
        lineTo(needleX - 6f, 0f)
        lineTo(needleX + 6f, 0f)
        close()
      }
      drawPath(pointerPath, Color(0xFF0A1931))
      drawLine(
        color = Color(0xFFFFFFFF),
        start = Offset(needleX, 10f),
        end = Offset(needleX, h),
        strokeWidth = 2.5f
      )
    }

    Spacer(modifier = Modifier.height(6.dp))
    Row(
      horizontalArrangement = Arrangement.SpaceBetween,
      modifier = Modifier.fillMaxWidth()
    ) {
      Text(text = "0 (Strong Acid)", fontSize = 10.sp, color = Color(0xFFDC2626))
      Text(text = "7 (Neutral)", fontSize = 10.sp, color = Color(0xFF16A34A))
      Text(text = "14 (Strong Base)", fontSize = 10.sp, color = Color(0xFF7C3AED))
    }
  }
}

@Composable
fun ObservationNotesPanel(
  observations: List<String>,
  onAddNote: (String) -> Unit
) {
  var noteInput by remember { mutableStateOf("") }

  Column(modifier = Modifier.fillMaxWidth()) {
    Text(
      text = "LAB FIELD OBSERVATION LOG",
      style = MaterialTheme.typography.labelSmall.copy(color = Color(0xFF64748B), fontWeight = FontWeight.Bold)
    )

    Spacer(modifier = Modifier.height(6.dp))

    LazyColumn(
      modifier = Modifier
        .fillMaxWidth()
        .height(110.dp)
        .background(Color(0xFFF8FAFC), RoundedCornerShape(8.dp))
        .border(1.dp, BorderLight, RoundedCornerShape(8.dp))
        .padding(8.dp)
    ) {
      if (observations.isEmpty()) {
        item {
          Text(
            text = "No observation events recorded yet. Reactions and temperature changes will be logged automatically here.",
            style = MaterialTheme.typography.bodySmall.copy(color = Color(0xFF94A3B8)),
            fontSize = 11.sp
          )
        }
      } else {
        items(observations) { obs ->
          Row(
            verticalAlignment = Alignment.Top,
            modifier = Modifier.padding(vertical = 2.dp)
          ) {
            Icon(
              imageVector = Icons.Default.CheckCircle,
              contentDescription = null,
              tint = Teal500,
              modifier = Modifier
                .size(14.dp)
                .padding(top = 2.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(text = obs, style = MaterialTheme.typography.bodySmall.copy(color = Navy900, fontSize = 11.sp))
          }
        }
      }
    }

    Spacer(modifier = Modifier.height(8.dp))

    Row(
      verticalAlignment = Alignment.CenterVertically,
      modifier = Modifier.fillMaxWidth()
    ) {
      OutlinedTextField(
        value = noteInput,
        onValueChange = { noteInput = it },
        placeholder = { Text("Log manual qualitative note...", fontSize = 11.sp) },
        singleLine = true,
        modifier = Modifier
          .weight(1f)
          .testTag("student_note_input")
      )
      Spacer(modifier = Modifier.width(6.dp))
      Button(
        onClick = {
          if (noteInput.isNotBlank()) {
            onAddNote(noteInput)
            noteInput = ""
          }
        },
        colors = ButtonDefaults.buttonColors(containerColor = Navy800, contentColor = Color.White),
        shape = RoundedCornerShape(8.dp)
      ) {
        Text(text = "Log", fontSize = 12.sp)
      }
    }
  }
}

@Composable
fun TutorDockPanel(
  onAskTutor: (String) -> Unit,
  reactionResult: ReactionResult? = null,
  currentPh: Double = 7.0
) {
  var customQuestion by remember { mutableStateOf("") }

  Column(modifier = Modifier.fillMaxWidth()) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
      modifier = Modifier.fillMaxWidth()
    ) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
          imageVector = Icons.Default.AutoAwesome,
          contentDescription = null,
          tint = Teal500,
          modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
          text = "IN-LAB AI TUTOR • GEMINI",
          style = MaterialTheme.typography.labelSmall.copy(color = Navy900, fontWeight = FontWeight.Bold)
        )
      }
      Box(
        modifier = Modifier
          .clip(RoundedCornerShape(6.dp))
          .background(Color(0xFFCCFBF1))
          .padding(horizontal = 6.dp, vertical = 2.dp)
      ) {
        Text(
          text = "Live Telemetry",
          fontSize = 9.sp,
          fontWeight = FontWeight.Bold,
          color = Color(0xFF0F766E)
        )
      }
    }

    Spacer(modifier = Modifier.height(6.dp))
    Text(
      text = if (reactionResult != null) {
        "Active reaction detected (${reactionResult.reactionName}). Ask Dr. Scientia to explain the mechanism, stoichiometry, or energy profile."
      } else {
        "Get real-time contextual guidance on scientific principles, pH shifts (pH ${String.format("%.2f", currentPh)}), or next procedure steps without leaving the lab."
      },
      style = MaterialTheme.typography.bodySmall.copy(color = Color(0xFF475569), fontSize = 11.5.sp)
    )

    Spacer(modifier = Modifier.height(10.dp))

    Row(
      horizontalArrangement = Arrangement.spacedBy(8.dp),
      modifier = Modifier.fillMaxWidth()
    ) {
      Button(
        onClick = {
          val query = if (reactionResult != null) {
            "Explain the scientific principles and equation for ${reactionResult.reactionName}"
          } else {
            "Explain the scientific principles of this experiment"
          }
          onAskTutor(query)
        },
        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF1F5F9), contentColor = Navy900),
        shape = RoundedCornerShape(8.dp),
        modifier = Modifier.weight(1f)
      ) {
        Text(
          text = if (reactionResult != null) "Explain Reaction" else "Explain Principles",
          fontSize = 11.sp
        )
      }
      Button(
        onClick = { onAskTutor("Give me a hint for the next step based on my vessel state") },
        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF1F5F9), contentColor = Navy900),
        shape = RoundedCornerShape(8.dp),
        modifier = Modifier.weight(1f)
      ) {
        Text("Next Step Hint", fontSize = 11.sp)
      }
    }

    Spacer(modifier = Modifier.height(8.dp))

    Row(
      verticalAlignment = Alignment.CenterVertically,
      modifier = Modifier.fillMaxWidth()
    ) {
      OutlinedTextField(
        value = customQuestion,
        onValueChange = { customQuestion = it },
        placeholder = { Text("Ask Dr. Scientia a question...", fontSize = 11.sp) },
        singleLine = true,
        modifier = Modifier
          .weight(1f)
          .testTag("dock_tutor_quick_input")
      )
      Spacer(modifier = Modifier.width(6.dp))
      Button(
        onClick = {
          val q = customQuestion.trim()
          customQuestion = ""
          onAskTutor(q)
        },
        colors = ButtonDefaults.buttonColors(containerColor = Navy900, contentColor = Teal500),
        shape = RoundedCornerShape(8.dp),
        modifier = Modifier.testTag("open_in_lab_tutor_button")
      ) {
        Text(text = if (customQuestion.isBlank()) "Open Chat" else "Ask AI", fontSize = 11.sp, fontWeight = FontWeight.Bold)
      }
    }
  }
}
