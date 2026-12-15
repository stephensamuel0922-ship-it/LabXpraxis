package com.example.ui.components

import androidx.compose.foundation.background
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
import androidx.compose.material.icons.filled.Dangerous
import androidx.compose.material.icons.filled.MilitaryTech
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.engine.SafetyAlert
import com.example.engine.SafetySeverity
import com.example.ui.theme.Navy900
import com.example.ui.theme.Teal500

@Composable
fun SafetyModal(
  alert: SafetyAlert,
  onDismiss: () -> Unit,
  onAwardSafetySavvyBadge: () -> Unit
) {
  var selectedQuizOption by remember { mutableStateOf<String?>(null) }
  var hasSubmittedQuiz by remember { mutableStateOf(false) }
  var quizPassed by remember { mutableStateOf(false) }

  val options = remember(alert) {
    (listOf(alert.quizCheckCorrectOption) + alert.quizCheckWrongOptions).shuffled()
  }

  Dialog(onDismissRequest = onDismiss) {
    Surface(
      shape = RoundedCornerShape(16.dp),
      color = Color.White,
      shadowElevation = 8.dp,
      modifier = Modifier
        .fillMaxWidth()
        .padding(16.dp)
        .testTag("safety_modal")
    ) {
      Column(
        modifier = Modifier
          .padding(20.dp)
          .fillMaxWidth()
      ) {
        // Header with hazard indicator
        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(
            imageVector = if (alert.severity == SafetySeverity.BLOCKED) Icons.Default.Dangerous else Icons.Default.Warning,
            contentDescription = null,
            tint = if (alert.severity == SafetySeverity.BLOCKED) Color(0xFFDC2626) else Color(0xFFF59E0B),
            modifier = Modifier.size(28.dp)
          )
          Spacer(modifier = Modifier.width(10.dp))
          Text(
            text = alert.title,
            style = MaterialTheme.typography.titleMedium.copy(
              fontWeight = FontWeight.Bold,
              color = if (alert.severity == SafetySeverity.BLOCKED) Color(0xFFDC2626) else Color(0xFFB45309),
              fontSize = 16.sp
            )
          )
        }

        Spacer(modifier = Modifier.height(14.dp))

        // 1. What would happen
        Text(
          text = "WHAT WOULD HAPPEN:",
          style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, color = Color(0xFF64748B))
        )
        Text(
          text = alert.consequencesText,
          style = MaterialTheme.typography.bodyMedium.copy(color = Color(0xFF334155))
        )

        Spacer(modifier = Modifier.height(10.dp))

        // 2. Scientific Reason
        Text(
          text = "SCIENTIFIC RATIONALE:",
          style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, color = Color(0xFF64748B))
        )
        Text(
          text = alert.scientificReasonText,
          style = MaterialTheme.typography.bodySmall.copy(color = Color(0xFF475569))
        )

        Spacer(modifier = Modifier.height(10.dp))

        // 3. Safe Alternative
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFFF0FDF4), RoundedCornerShape(8.dp))
            .padding(10.dp)
        ) {
          Column {
            Text(
              text = "SAFE PROTOCOL ALTERNATIVE:",
              style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, color = Color(0xFF16A34A))
            )
            Text(
              text = alert.safeAlternativeText,
              style = MaterialTheme.typography.bodySmall.copy(color = Color(0xFF14532D))
            )
          }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // 4. "Why was this dangerous?" quiz check to earn Safety Savvy Badge
        Card(
          colors = CardDefaults.cardColors(containerColor = Color(0xFFF8FAFC)),
          shape = RoundedCornerShape(10.dp)
        ) {
          Column(modifier = Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(
                imageVector = Icons.Default.MilitaryTech,
                contentDescription = null,
                tint = Color(0xFFD97706),
                modifier = Modifier.size(18.dp)
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text(
                text = "Earn 'Safety Savvy' Badge: Answer correctly",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, color = Navy900)
              )
            }

            Spacer(modifier = Modifier.height(6.dp))
            Text(
              text = alert.quizCheckQuestion,
              style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium, color = Navy900)
            )

            options.forEach { opt ->
              Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(vertical = 2.dp)
              ) {
                RadioButton(
                  selected = selectedQuizOption == opt,
                  onClick = {
                    if (!hasSubmittedQuiz) {
                      selectedQuizOption = opt
                    }
                  },
                  colors = RadioButtonDefaults.colors(selectedColor = Teal500)
                )
                Text(
                  text = opt,
                  style = MaterialTheme.typography.bodySmall.copy(color = Color(0xFF334155), fontSize = 11.sp),
                  modifier = Modifier.padding(start = 4.dp)
                )
              }
            }

            if (hasSubmittedQuiz) {
              Spacer(modifier = Modifier.height(4.dp))
              Text(
                text = if (quizPassed) "Correct! 'Safety Savvy' badge awarded." else "Review the scientific rationale above.",
                style = MaterialTheme.typography.labelSmall.copy(
                  color = if (quizPassed) Color(0xFF16A34A) else Color(0xFFDC2626),
                  fontWeight = FontWeight.Bold
                )
              )
            }
          }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Row(
          horizontalArrangement = Arrangement.End,
          modifier = Modifier.fillMaxWidth()
        ) {
          if (!hasSubmittedQuiz && selectedQuizOption != null) {
            Button(
              onClick = {
                hasSubmittedQuiz = true
                if (selectedQuizOption == alert.quizCheckCorrectOption) {
                  quizPassed = true
                  onAwardSafetySavvyBadge()
                }
              },
              colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0F766E), contentColor = Color.White),
              shape = RoundedCornerShape(8.dp),
              modifier = Modifier.padding(end = 8.dp)
            ) {
              Text("Verify Safety", fontSize = 12.sp)
            }
          }

          Button(
            onClick = onDismiss,
            colors = ButtonDefaults.buttonColors(containerColor = Navy900, contentColor = Color.White),
            shape = RoundedCornerShape(8.dp),
            modifier = Modifier.testTag("dismiss_safety_modal")
          ) {
            Text("Understood", fontSize = 12.sp)
          }
        }
      }
    }
  }
}
