package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.model.Experiment
import com.example.ui.theme.BorderLight
import com.example.ui.theme.Navy900
import com.example.ui.theme.Teal500

@Composable
fun ExperimentGuideModal(
  experiment: Experiment,
  completedStepIndices: Set<Int>,
  onToggleStep: (Int) -> Unit,
  onDismiss: () -> Unit
) {
  var selectedTab by remember { mutableStateOf(0) }
  val tabs = listOf("Aim", "Theory", "Procedure", "Viva Voce")

  Dialog(onDismissRequest = onDismiss) {
    Surface(
      shape = RoundedCornerShape(16.dp),
      color = Color.White,
      shadowElevation = 10.dp,
      modifier = Modifier
        .fillMaxWidth()
        .padding(12.dp)
        .testTag("experiment_guide_modal")
    ) {
      Column(modifier = Modifier.padding(16.dp)) {
        // Modal Header
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
          modifier = Modifier.fillMaxWidth()
        ) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
              imageVector = Icons.Default.MenuBook,
              contentDescription = null,
              tint = Teal500,
              modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Column {
              Text(
                text = "Experiment Lab Manual",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = Navy900)
              )
              Text(
                text = experiment.title,
                style = MaterialTheme.typography.bodySmall.copy(color = Color(0xFF64748B)),
                maxLines = 1
              )
            }
          }
          IconButton(onClick = onDismiss) {
            Icon(imageVector = Icons.Default.Close, contentDescription = "Close", tint = Color(0xFF64748B))
          }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Tabs
        ScrollableTabRow(
          selectedTabIndex = selectedTab,
          containerColor = Color(0xFFF8FAFC),
          contentColor = Navy900,
          edgePadding = 4.dp,
          modifier = Modifier.fillMaxWidth()
        ) {
          tabs.forEachIndexed { idx, title ->
            Tab(
              selected = selectedTab == idx,
              onClick = { selectedTab = idx },
              text = {
                Text(
                  text = title,
                  fontWeight = if (selectedTab == idx) FontWeight.Bold else FontWeight.Normal,
                  color = if (selectedTab == idx) Teal500 else Navy900,
                  fontSize = 13.sp
                )
              }
            )
          }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Tab Content
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .height(380.dp)
        ) {
          when (selectedTab) {
            0 -> AimTab(experiment)
            1 -> TheoryTab(experiment)
            2 -> ProcedureTab(experiment, completedStepIndices, onToggleStep)
            3 -> VivaTab(experiment)
          }
        }
      }
    }
  }
}

@Composable
private fun AimTab(experiment: Experiment) {
  Column(
    modifier = Modifier
      .fillMaxWidth()
      .verticalScroll(rememberScrollState())
  ) {
    Text(
      text = "EXPERIMENT AIM & OBJECTIVE",
      style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, color = Teal500)
    )
    Spacer(modifier = Modifier.height(6.dp))
    Text(
      text = experiment.aim,
      style = MaterialTheme.typography.bodyMedium.copy(color = Navy900, lineHeight = 22.sp)
    )

    Spacer(modifier = Modifier.height(14.dp))

    Text(
      text = "EXPECTED OBSERVATIONS",
      style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, color = Color(0xFF2563EB))
    )
    Spacer(modifier = Modifier.height(4.dp))
    Text(
      text = experiment.expectedObservations,
      style = MaterialTheme.typography.bodySmall.copy(color = Color(0xFF334155))
    )

    Spacer(modifier = Modifier.height(14.dp))

    Text(
      text = "ACADEMIC REFERENCES",
      style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, color = Color(0xFF64748B))
    )
    Spacer(modifier = Modifier.height(4.dp))
    experiment.references.forEach { ref ->
      Text(
        text = "• $ref",
        style = MaterialTheme.typography.bodySmall.copy(color = Color(0xFF64748B))
      )
    }
  }
}

@Composable
private fun TheoryTab(experiment: Experiment) {
  Column(
    modifier = Modifier
      .fillMaxWidth()
      .verticalScroll(rememberScrollState())
  ) {
    Text(
      text = "SCIENTIFIC THEORY & PRINCIPLES",
      style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, color = Teal500)
    )
    Spacer(modifier = Modifier.height(6.dp))
    Text(
      text = experiment.theoryMarkdown,
      style = MaterialTheme.typography.bodyMedium.copy(color = Navy900, lineHeight = 22.sp)
    )

    if (experiment.chemicalEquations.isNotEmpty()) {
      Spacer(modifier = Modifier.height(14.dp))
      Text(
        text = "GOVERNING EQUATIONS",
        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, color = Color(0xFF0F766E))
      )
      Spacer(modifier = Modifier.height(6.dp))

      experiment.chemicalEquations.forEach { eq ->
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp)
            .background(Color(0xFF0F172A), RoundedCornerShape(8.dp))
            .padding(horizontal = 10.dp, vertical = 6.dp)
        ) {
          Text(
            text = eq,
            style = MaterialTheme.typography.bodySmall.copy(
              fontFamily = FontFamily.Monospace,
              fontWeight = FontWeight.SemiBold,
              color = Color(0xFF38BDF8)
            )
          )
        }
      }
    }

    Spacer(modifier = Modifier.height(14.dp))

    // Learn from MIT card inside experiment guide theory
    LearnFromMitCard(
      experimentTitle = experiment.title,
      departmentName = experiment.departmentId,
      compact = true
    )
  }
}

@Composable
private fun ProcedureTab(
  experiment: Experiment,
  completedStepIndices: Set<Int>,
  onToggleStep: (Int) -> Unit
) {
  LazyColumn(modifier = Modifier.fillMaxWidth()) {
    itemsIndexed(experiment.steps) { idx, step ->
      val isDone = completedStepIndices.contains(idx)
      val isNext = !isDone && (idx == 0 || completedStepIndices.contains(idx - 1))

      Card(
        colors = CardDefaults.cardColors(
          containerColor = if (isDone) Color(0xFFF0FDF4) else if (isNext) Color(0xFFEFF6FF) else Color.White
        ),
        border = androidx.compose.foundation.BorderStroke(
          1.dp,
          if (isNext) Color(0xFF3B82F6) else BorderLight
        ),
        shape = RoundedCornerShape(10.dp),
        modifier = Modifier
          .fillMaxWidth()
          .padding(vertical = 4.dp)
          .clickable { onToggleStep(idx) }
      ) {
        Row(
          verticalAlignment = Alignment.Top,
          modifier = Modifier.padding(10.dp)
        ) {
          // Checkmark / number circle
          Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
              .size(26.dp)
              .clip(CircleShape)
              .background(if (isDone) Color(0xFF16A34A) else if (isNext) Color(0xFF2563EB) else Color(0xFFE2E8F0))
          ) {
            if (isDone) {
              Icon(imageVector = Icons.Default.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
            } else {
              Text(
                text = "${step.stepNumber}",
                style = MaterialTheme.typography.labelSmall.copy(
                  fontWeight = FontWeight.Bold,
                  color = if (isNext) Color.White else Color(0xFF64748B)
                )
              )
            }
          }

          Spacer(modifier = Modifier.width(10.dp))

          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = step.instruction,
              style = MaterialTheme.typography.bodyMedium.copy(
                fontWeight = if (isNext) FontWeight.SemiBold else FontWeight.Normal,
                color = if (isDone) Color(0xFF15803D) else Navy900
              )
            )
            Spacer(modifier = Modifier.height(2.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(imageVector = Icons.Default.Lightbulb, contentDescription = null, tint = Color(0xFFD97706), modifier = Modifier.size(12.dp))
              Spacer(modifier = Modifier.width(4.dp))
              Text(
                text = step.hint,
                style = MaterialTheme.typography.bodySmall.copy(color = Color(0xFF64748B), fontSize = 11.sp)
              )
            }
          }
        }
      }
    }
  }
}

@Composable
private fun VivaTab(experiment: Experiment) {
  LazyColumn(modifier = Modifier.fillMaxWidth()) {
    itemsIndexed(experiment.vivaQuestions) { index, card ->
      var isRevealed by remember { mutableStateOf(false) }

      Card(
        colors = CardDefaults.cardColors(containerColor = Color(0xFFF8FAFC)),
        border = androidx.compose.foundation.BorderStroke(1.dp, BorderLight),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
          .fillMaxWidth()
          .padding(vertical = 4.dp)
      ) {
        Column(modifier = Modifier.padding(12.dp)) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
          ) {
            Box(
              modifier = Modifier
                .background(Color(0xFFE0F2FE), RoundedCornerShape(6.dp))
                .padding(horizontal = 6.dp, vertical = 2.dp)
            ) {
              Text(
                text = "Viva ${index + 1} • ${card.category}",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, color = Color(0xFF0369A1))
              )
            }

            Button(
              onClick = { isRevealed = !isRevealed },
              colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent, contentColor = Teal500),
              contentPadding = androidx.compose.foundation.layout.PaddingValues(0.dp)
            ) {
              Icon(imageVector = Icons.Default.Visibility, contentDescription = null, modifier = Modifier.size(16.dp))
              Spacer(modifier = Modifier.width(4.dp))
              Text(text = if (isRevealed) "Hide" else "Reveal Answer", fontSize = 11.sp)
            }
          }

          Spacer(modifier = Modifier.height(6.dp))
          Text(
            text = card.question,
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold, color = Navy900)
          )

          AnimatedVisibility(visible = isRevealed) {
            Column {
              Spacer(modifier = Modifier.height(6.dp))
              Box(
                modifier = Modifier
                  .fillMaxWidth()
                  .background(Color(0xFFF0FDF4), RoundedCornerShape(8.dp))
                  .padding(10.dp)
              ) {
                Text(
                  text = card.answer,
                  style = MaterialTheme.typography.bodySmall.copy(color = Color(0xFF14532D), lineHeight = 18.sp)
                )
              }
            }
          }
        }
      }
    }
  }
}
