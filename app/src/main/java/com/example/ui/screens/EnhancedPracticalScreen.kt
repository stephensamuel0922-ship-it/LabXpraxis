package com.example.ui.screens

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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.EnhancedPractical
import com.example.data.EnhancedPracticalsData
import com.example.data.IChcProblem
import com.example.ui.components.BloodGroupPattern
import com.example.ui.components.SceneSpec
import com.example.ui.components.ThreeViewportCompose
import com.example.ui.theme.BorderLight
import com.example.ui.theme.Navy900
import com.example.ui.theme.Teal500

/**
 * Mirrors EnhancedPractical.tsx: interactive 3D guided practical with step progress bar,
 * pedagogical "Why" card, Back/Next/Viva controls, and regional context note.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EnhancedPracticalScreen(
  practicalId: String,
  onNavigateBack: () -> Unit,
  onLaunchLinkedExperiment: ((String) -> Unit)? = null
) {
  val practical: EnhancedPractical = remember(practicalId) {
    EnhancedPracticalsData.list.find { it.id == practicalId } ?: EnhancedPracticalsData.list.first()
  }

  var stepIndex by remember(practical.id) { mutableIntStateOf(0) }
  var showViva by remember(practical.id) { mutableStateOf(false) }

  // Interactive blood group sample pattern selector when on the final ABO/Rh reading step
  var selectedBloodPreset by remember(practical.id) { mutableStateOf("A+") }
  val bloodPattern = when (selectedBloodPreset) {
    "A+" -> BloodGroupPattern(a = true, b = false, d = true)
    "B+" -> BloodGroupPattern(a = false, b = true, d = true)
    "AB+" -> BloodGroupPattern(a = true, b = true, d = true)
    else -> BloodGroupPattern(a = false, b = false, d = false) // O-
  }

  val step = practical.steps[stepIndex]
  val isLast = stepIndex == practical.steps.lastIndex
  val activeScene = when (val s = step.scene) {
    is SceneSpec.BloodGroup -> SceneSpec.BloodGroup(stage = s.stage, pattern = bloodPattern)
    else -> s
  }

  Scaffold(
    topBar = {
      TopAppBar(
        title = {
          Column {
            Text(
              text = practical.title,
              style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = Color.White),
              maxLines = 1
            )
            Text(
              text = practical.course,
              style = MaterialTheme.typography.bodySmall.copy(color = Teal500, fontSize = 11.sp),
              maxLines = 1
            )
          }
        },
        navigationIcon = {
          IconButton(
            onClick = onNavigateBack,
            modifier = Modifier.testTag("enhanced_practical_back_button")
          ) {
            Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back to practicals", tint = Color.White)
          }
        },
        colors = TopAppBarDefaults.topAppBarColors(containerColor = Navy900)
      )
    }
  ) { padding ->
    Column(
      modifier = Modifier
        .fillMaxSize()
        .padding(padding)
        .verticalScroll(rememberScrollState())
        .background(Color(0xFFF8FAFC))
        .padding(16.dp)
        .testTag("enhanced_practical_screen")
    ) {
      Text(
        text = practical.objective,
        style = MaterialTheme.typography.bodyMedium.copy(color = Color(0xFF475569), lineHeight = 20.sp)
      )

      Spacer(modifier = Modifier.height(12.dp))

      // 3D Viewport
      ThreeViewportCompose(
        experimentId = practical.id,
        title = practical.title,
        scene = activeScene,
        height = 290.dp
      )

      // Optional Blood Group Pattern Tester on Blood Grouping step 4
      if (activeScene is SceneSpec.BloodGroup && activeScene.stage >= 3) {
        Spacer(modifier = Modifier.height(10.dp))
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
          modifier = Modifier.fillMaxWidth()
        ) {
          Text(
            text = "Test blood group:",
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = Navy900
          )
          listOf("A+", "B+", "AB+", "O-").forEach { group ->
            val selected = selectedBloodPreset == group
            Box(
              contentAlignment = Alignment.Center,
              modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .background(if (selected) Color(0xFF0F766E) else Color.White)
                .border(1.dp, if (selected) Color(0xFF0F766E) else BorderLight, RoundedCornerShape(8.dp))
                .clickable { selectedBloodPreset = group }
                .padding(horizontal = 10.dp, vertical = 6.dp)
            ) {
              Text(
                text = group,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = if (selected) Color.White else Navy900
              )
            }
          }
        }
      }

      Spacer(modifier = Modifier.height(14.dp))

      // Segmented Progress Bar
      Row(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        modifier = Modifier
          .fillMaxWidth()
          .testTag("enhanced_practical_progress")
      ) {
        practical.steps.forEachIndexed { idx, _ ->
          Box(
            modifier = Modifier
              .weight(1f)
              .height(6.dp)
              .clip(RoundedCornerShape(3.dp))
              .background(if (idx <= stepIndex) Color(0xFF0F766E) else Color(0xFFE2E8F0))
          )
        }
      }

      Spacer(modifier = Modifier.height(14.dp))

      // Active Step Instruction Card
      Card(
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, BorderLight),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth()
      ) {
        Column(modifier = Modifier.padding(16.dp)) {
          Text(
            text = "Step ${stepIndex + 1} of ${practical.steps.size}: ${step.title}",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = Navy900)
          )
          Spacer(modifier = Modifier.height(8.dp))
          Text(
            text = step.instruction,
            style = MaterialTheme.typography.bodyMedium.copy(color = Color(0xFF334155), lineHeight = 21.sp)
          )

          Spacer(modifier = Modifier.height(12.dp))

          // "Why:" Card
          Surface(
            color = Color(0xFFF0FDFA),
            shape = RoundedCornerShape(10.dp),
            border = BorderStroke(1.dp, Color(0xFF99F6E4)),
            modifier = Modifier.fillMaxWidth()
          ) {
            Row(
              verticalAlignment = Alignment.Top,
              modifier = Modifier.padding(12.dp)
            ) {
              Icon(
                imageVector = Icons.Default.Lightbulb,
                contentDescription = null,
                tint = Color(0xFF0F766E),
                modifier = Modifier.size(18.dp)
              )
              Spacer(modifier = Modifier.width(8.dp))
              Text(
                text = "Why: ${step.why}",
                fontSize = 13.sp,
                color = Color(0xFF134E4A),
                lineHeight = 19.sp
              )
            }
          }
        }
      }

      Spacer(modifier = Modifier.height(14.dp))

      // Navigation Buttons (48.dp minimum height)
      Row(
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxWidth()
      ) {
        OutlinedButton(
          onClick = { if (stepIndex > 0) stepIndex -= 1 },
          enabled = stepIndex > 0,
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier
            .weight(1f)
            .height(48.dp)
            .testTag("practical_prev_step")
        ) {
          Text("Back", fontWeight = FontWeight.SemiBold)
        }

        if (!isLast) {
          Button(
            onClick = { stepIndex += 1 },
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0F766E), contentColor = Color.White),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
              .weight(1f)
              .height(48.dp)
              .testTag("practical_next_step")
          ) {
            Text("Next step", fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.width(6.dp))
            Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(16.dp))
          }
        } else {
          Button(
            onClick = { showViva = true },
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0F766E), contentColor = Color.White),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
              .weight(1f)
              .height(48.dp)
              .testTag("practical_viva_button")
          ) {
            Icon(Icons.AutoMirrored.Filled.HelpOutline, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("Viva question", fontWeight = FontWeight.Bold)
          }
        }
      }

      // Viva & Regional Context Note
      AnimatedVisibility(visible = showViva) {
        Surface(
          color = Color(0xFFFFFBEB),
          shape = RoundedCornerShape(14.dp),
          border = BorderStroke(1.dp, Color(0xFFFDE68A)),
          modifier = Modifier
            .fillMaxWidth()
            .padding(top = 14.dp)
        ) {
          Column(modifier = Modifier.padding(14.dp)) {
            Text(
              text = "Viva: ${practical.viva}",
              fontWeight = FontWeight.Bold,
              fontSize = 13.5.sp,
              color = Navy900
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
              text = "In your region: ${practical.africaNote}",
              fontSize = 12.5.sp,
              color = Color(0xFF334155),
              lineHeight = 18.sp
            )
          }
        }
      }

      // R10 Medical Safety Disclaimer on health labs
      if (practical.isMedicalHealthLab) {
        Spacer(modifier = Modifier.height(14.dp))
        Surface(
          color = Color(0xFFF1F5F9),
          shape = RoundedCornerShape(12.dp),
          border = BorderStroke(1.dp, Color(0xFFCBD5E1)),
          modifier = Modifier.fillMaxWidth()
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(12.dp)
          ) {
            Icon(
              imageVector = Icons.Default.MedicalServices,
              contentDescription = null,
              tint = Color(0xFF0F766E),
              modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
              text = "Simulated values for learning. Do not use this app to diagnose or treat a real patient. See a health worker or clinic.",
              fontSize = 11.5.sp,
              color = Color(0xFF475569),
              lineHeight = 16.sp
            )
          }
        }
      }

      if (practical.linkedExperimentId != null && onLaunchLinkedExperiment != null) {
        Spacer(modifier = Modifier.height(14.dp))
        OutlinedButton(
          onClick = { onLaunchLinkedExperiment(practical.linkedExperimentId) },
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
        ) {
          Icon(Icons.Default.Science, contentDescription = null, tint = Color(0xFF0F766E), modifier = Modifier.size(18.dp))
          Spacer(modifier = Modifier.width(8.dp))
          Text("Open Full Lab Bench Simulation", fontWeight = FontWeight.Bold, color = Navy900)
        }
      }

      Spacer(modifier = Modifier.height(24.dp))
    }
  }
}

/**
 * Interactive module for the International Chemistry Competition (IChC) Edition of 2027 Qualification Round
 * Problems A through E bundled from the Scientia Lab upgrade folder.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IChcQualificationScreen(
  initialProblemId: String? = null,
  onNavigateBack: () -> Unit,
  onLaunchExperiment: (String) -> Unit
) {
  val problems = EnhancedPracticalsData.ichcProblems
  var selectedId by remember(initialProblemId) {
    mutableStateOf(initialProblemId ?: problems.first().id)
  }
  val problem: IChcProblem = problems.find { it.id == selectedId } ?: problems.first()
  var showHints by remember(problem.id) { mutableStateOf(false) }
  var showSolution by remember(problem.id) { mutableStateOf(false) }

  Scaffold(
    topBar = {
      TopAppBar(
        title = {
          Column {
            Text(
              text = "IChC 2027 Qualification Round",
              style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = Color.White),
              maxLines = 1
            )
            Text(
              text = "International Chemistry Competition • Problems A–E",
              style = MaterialTheme.typography.bodySmall.copy(color = Teal500, fontSize = 10.5.sp)
            )
          }
        },
        navigationIcon = {
          IconButton(onClick = onNavigateBack) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
          }
        },
        colors = TopAppBarDefaults.topAppBarColors(containerColor = Navy900)
      )
    }
  ) { padding ->
    Column(
      modifier = Modifier
        .fillMaxSize()
        .padding(padding)
        .verticalScroll(rememberScrollState())
        .background(Color(0xFFF8FAFC))
        .padding(16.dp)
        .testTag("ichc_qualification_screen")
    ) {
      // Problem Selector Chips
      LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items(problems) { item ->
          val selected = item.id == problem.id
          Surface(
            color = if (selected) Navy900 else Color.White,
            shape = RoundedCornerShape(10.dp),
            border = BorderStroke(1.dp, if (selected) Navy900 else BorderLight),
            modifier = Modifier
              .clickable { selectedId = item.id }
              .testTag("ichc_chip_${item.id}")
          ) {
            Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
              Text(
                text = item.code,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = if (selected) Teal500 else Color(0xFF0F766E)
              )
              Text(
                text = item.title,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = if (selected) Color.White else Navy900
              )
            }
          }
        }
      }

      Spacer(modifier = Modifier.height(14.dp))

      // Main Problem Card
      Card(
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, BorderLight),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth()
      ) {
        Column(modifier = Modifier.padding(16.dp)) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.EmojiEvents, contentDescription = null, tint = Color(0xFFD97706), modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = "${problem.code}: ${problem.title}",
              style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = Navy900)
            )
          }
          Text(
            text = problem.subtitle,
            fontSize = 11.5.sp,
            fontWeight = FontWeight.SemiBold,
            color = Color(0xFF0F766E)
          )

          Spacer(modifier = Modifier.height(10.dp))
          Text(
            text = problem.scenario,
            fontSize = 13.sp,
            color = Color(0xFF334155),
            lineHeight = 19.sp
          )

          Spacer(modifier = Modifier.height(12.dp))
          Surface(
            color = Color(0xFFF8FAFC),
            shape = RoundedCornerShape(10.dp),
            border = BorderStroke(1.dp, BorderLight),
            modifier = Modifier.fillMaxWidth()
          ) {
            Column(modifier = Modifier.padding(12.dp)) {
              Text("GIVEN DATA & OBSERVATIONS", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color(0xFF64748B))
              Spacer(modifier = Modifier.height(6.dp))
              problem.dataGiven.forEach { line ->
                Text("• $line", fontSize = 12.sp, color = Navy900, lineHeight = 17.sp)
              }
            }
          }

          if (problem.safetyNote != null) {
            Spacer(modifier = Modifier.height(10.dp))
            Surface(
              color = Color(0xFFFEF2F2),
              shape = RoundedCornerShape(10.dp),
              border = BorderStroke(1.dp, Color(0xFFFCA5A5)),
              modifier = Modifier.fillMaxWidth()
            ) {
              Row(verticalAlignment = Alignment.Top, modifier = Modifier.padding(10.dp)) {
                Icon(Icons.Default.Security, contentDescription = null, tint = Color(0xFFDC2626), modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                  text = "Safety: ${problem.safetyNote}",
                  fontSize = 11.5.sp,
                  color = Color(0xFF991B1B),
                  lineHeight = 16.sp
                )
              }
            }
          }

          Spacer(modifier = Modifier.height(12.dp))
          Text("TASKS", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color(0xFF64748B))
          Spacer(modifier = Modifier.height(4.dp))
          problem.tasks.forEach { task ->
            Text(
              text = task,
              fontSize = 13.sp,
              fontWeight = FontWeight.Medium,
              color = Navy900,
              lineHeight = 18.sp,
              modifier = Modifier.padding(vertical = 2.dp)
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(12.dp))

      // Toggle Hints & Solution
      Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
        OutlinedButton(
          onClick = { showHints = !showHints },
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier
            .weight(1f)
            .height(48.dp)
        ) {
          Icon(Icons.Default.Lightbulb, contentDescription = null, modifier = Modifier.size(16.dp))
          Spacer(modifier = Modifier.width(6.dp))
          Text(if (showHints) "Hide Hints" else "Step Hints", fontWeight = FontWeight.SemiBold)
        }

        Button(
          onClick = { showSolution = !showSolution },
          colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0F766E), contentColor = Color.White),
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier
            .weight(1f)
            .height(48.dp)
        ) {
          Icon(Icons.Default.Visibility, contentDescription = null, modifier = Modifier.size(16.dp))
          Spacer(modifier = Modifier.width(6.dp))
          Text(if (showSolution) "Hide Solution" else "Reveal Solution", fontWeight = FontWeight.Bold)
        }
      }

      AnimatedVisibility(visible = showHints) {
        Surface(
          color = Color(0xFFF0FDFA),
          shape = RoundedCornerShape(12.dp),
          border = BorderStroke(1.dp, Color(0xFF99F6E4)),
          modifier = Modifier
            .fillMaxWidth()
            .padding(top = 12.dp)
        ) {
          Column(modifier = Modifier.padding(12.dp)) {
            Text("STEP-BY-STEP HINTS", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0F766E))
            Spacer(modifier = Modifier.height(6.dp))
            problem.stepHints.forEach { hint ->
              Text("• $hint", fontSize = 12.5.sp, color = Color(0xFF134E4A), modifier = Modifier.padding(vertical = 2.dp))
            }
          }
        }
      }

      AnimatedVisibility(visible = showSolution) {
        Surface(
          color = Color(0xFF0F172A),
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier
            .fillMaxWidth()
            .padding(top = 12.dp)
        ) {
          Column(modifier = Modifier.padding(14.dp)) {
            Text("VERIFIED SOLUTION", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Teal500)
            Spacer(modifier = Modifier.height(6.dp))
            problem.verifiedSolution.forEach { sol ->
              Text(sol, fontSize = 12.5.sp, color = Color.White, lineHeight = 18.sp, modifier = Modifier.padding(vertical = 3.dp))
            }
          }
        }
      }

      if (problem.linkedExperimentId != null) {
        Spacer(modifier = Modifier.height(14.dp))
        Button(
          onClick = { onLaunchExperiment(problem.linkedExperimentId) },
          colors = ButtonDefaults.buttonColors(containerColor = Navy900, contentColor = Color.White),
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
        ) {
          Icon(Icons.Default.Science, contentDescription = null, tint = Teal500, modifier = Modifier.size(18.dp))
          Spacer(modifier = Modifier.width(8.dp))
          Text("Explore Related Experiment in Lab Bench", fontWeight = FontWeight.Bold)
        }
      }

      Spacer(modifier = Modifier.height(24.dp))
    }
  }
}
