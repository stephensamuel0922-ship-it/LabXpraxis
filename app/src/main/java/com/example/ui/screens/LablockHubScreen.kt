package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.DepartmentsData
import com.example.data.ExperimentsData
import com.example.data.LablockPractical
import com.example.data.LablockQaItem
import com.example.data.LablockSimulationsData
import com.example.data.QuestionsData
import com.example.data.local.LabProgressStore
import com.example.ui.components.LablockCompletionProgressBar
import com.example.ui.components.LablockSimulationHost
import com.example.ui.theme.InkSlate500
import com.example.ui.theme.InkSlate600
import com.example.ui.theme.InkSlate800
import com.example.ui.theme.LineSlate200
import com.example.ui.theme.LineSlate300
import com.example.ui.theme.Navy900
import com.example.ui.theme.SurfaceSunken

enum class LablockHubTab(val label: String) {
  CLINICAL_SIMS("Clinical Sims"),
  QUESTION_BANK("Question Bank"),
  ALL_PROGRESS("All Labs"),
  ABOUT_INFO("About & Info")
}

private enum class LegalSection(val title: String) {
  ABOUT("About"),
  FOUNDATION("Foundation"),
  PRIVACY("Privacy"),
  TERMS("Terms"),
  CONTACT("Contact")
}

@Composable
fun LablockHubScreen(
  initialTab: LablockHubTab = LablockHubTab.CLINICAL_SIMS,
  onNavigateBack: () -> Unit,
  onLaunchExperiment: (String) -> Unit
) {
  val context = LocalContext.current
  val completedIds by remember(context) {
    LabProgressStore.observeCompletedIds(context)
  }.collectAsStateWithLifecycle(initialValue = emptySet())

  var selectedTab by remember(initialTab) { mutableStateOf(initialTab) }
  var activePracticalId by remember { mutableStateOf<String?>(null) }

  val activePractical = activePracticalId?.let { LablockSimulationsData.getById(it) }
  if (activePractical != null) {
    BackHandler { activePracticalId = null }
    LablockPracticalDetailScreen(
      practical = activePractical,
      isCompleted = completedIds.contains(activePractical.id),
      onToggleComplete = { LabProgressStore.toggleCompleted(context, activePractical.id) },
      onMarkComplete = { score -> LabProgressStore.markCompleted(context, activePractical.id, score) },
      onBack = { activePracticalId = null }
    )
    return
  }

  Column(
    modifier = Modifier
      .fillMaxSize()
      .background(Color.White)
      .testTag("lablock_hub_screen")
  ) {
    // Sticky LABLOCK header with circular founder emblem & overall completion progress bar
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .background(Color.White)
        .border(BorderStroke(1.dp, LineSlate200))
        .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth()
      ) {
        IconButton(
          onClick = onNavigateBack,
          modifier = Modifier.size(40.dp)
        ) {
          Icon(
            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
            contentDescription = "Back",
            tint = InkSlate800
          )
        }
        Spacer(modifier = Modifier.width(6.dp))
        Image(
          painter = painterResource(id = R.drawable.lablock_founder_avatar),
          contentDescription = "LABLOCK emblem",
          modifier = Modifier
            .size(32.dp)
            .clip(CircleShape)
        )
        Spacer(modifier = Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = "LABLOCK",
            fontSize = 16.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = (-0.3).sp,
            color = InkSlate800
          )
          Text(
            text = "Learn online · clinical practicals",
            fontSize = 11.sp,
            color = InkSlate500
          )
        }
      }

      Spacer(modifier = Modifier.height(10.dp))

      LablockCompletionProgressBar(
        completedCount = completedIds.size,
        totalCount = LabProgressStore.totalLabsCount
      )
    }

    // Section tabs
    ScrollableTabRow(
      selectedTabIndex = LablockHubTab.entries.indexOf(selectedTab),
      containerColor = Color.White,
      contentColor = InkSlate800,
      edgePadding = 12.dp
    ) {
      LablockHubTab.entries.forEach { tab ->
        Tab(
          selected = selectedTab == tab,
          onClick = { selectedTab = tab },
          text = {
            Text(
              text = tab.label,
              fontSize = 13.sp,
              fontWeight = if (selectedTab == tab) FontWeight.SemiBold else FontWeight.Medium,
              color = if (selectedTab == tab) InkSlate800 else InkSlate500
            )
          }
        )
      }
    }

    when (selectedTab) {
      LablockHubTab.CLINICAL_SIMS -> {
        ClinicalSimsList(
          completedIds = completedIds,
          onOpenPractical = { activePracticalId = it },
          onOpenQuestionBank = { selectedTab = LablockHubTab.QUESTION_BANK }
        )
      }
      LablockHubTab.QUESTION_BANK -> {
        QuestionBankPane()
      }
      LablockHubTab.ALL_PROGRESS -> {
        AllLabsProgressPane(
          completedIds = completedIds,
          onToggleComplete = { LabProgressStore.toggleCompleted(context, it) },
          onLaunchCurriculumLab = onLaunchExperiment,
          onOpenClinicalLab = { activePracticalId = it }
        )
      }
      LablockHubTab.ABOUT_INFO -> {
        LablockLegalPane()
      }
    }
  }
}

@Composable
private fun ClinicalSimsList(
  completedIds: Set<String>,
  onOpenPractical: (String) -> Unit,
  onOpenQuestionBank: () -> Unit
) {
  var filterCategory by remember { mutableStateOf("All") }
  var searchQuery by remember { mutableStateOf("") }
  val categories = remember {
    listOf("All") + LablockSimulationsData.practicals.map { it.category }.distinct()
  }

  val filtered = remember(filterCategory, searchQuery) {
    val q = searchQuery.trim().lowercase()
    LablockSimulationsData.practicals.filter { p ->
      (filterCategory == "All" || p.category == filterCategory) &&
        (q.isEmpty() || p.title.lowercase().contains(q) || p.aim.lowercase().contains(q))
    }
  }

  LazyColumn(
    verticalArrangement = Arrangement.spacedBy(12.dp),
    modifier = Modifier
      .fillMaxSize()
      .padding(16.dp)
  ) {
    item {
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
          text = "MLS & CLINICAL PRACTICALS",
          fontSize = 10.sp,
          fontWeight = FontWeight.SemiBold,
          letterSpacing = 0.8.sp,
          color = InkSlate500
        )
        Text(
          text = "Online Interactive Simulations",
          fontSize = 20.sp,
          fontWeight = FontWeight.SemiBold,
          letterSpacing = (-0.2).sp,
          color = InkSlate800
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          OutlinedButton(
            onClick = onOpenQuestionBank,
            border = BorderStroke(1.dp, LineSlate300),
            shape = RoundedCornerShape(8.dp),
            modifier = Modifier.testTag("lablock_open_qa_button")
          ) {
            Icon(Icons.Default.HelpOutline, contentDescription = null, tint = InkSlate600, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("Question bank", fontSize = 13.sp, color = InkSlate600, fontWeight = FontWeight.SemiBold)
          }
        }
        OutlinedTextField(
          value = searchQuery,
          onValueChange = { searchQuery = it.take(60) },
          placeholder = { Text("Search clinical practicals", fontSize = 13.sp, color = InkSlate500) },
          leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = InkSlate500) },
          singleLine = true,
          colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = Color(0xFF0EA5E9),
            unfocusedBorderColor = LineSlate200,
            focusedContainerColor = Color.White,
            unfocusedContainerColor = Color.White
          ),
          shape = RoundedCornerShape(8.dp),
          modifier = Modifier.fillMaxWidth()
        )
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          items(categories) { cat ->
            val on = filterCategory == cat
            Box(
              modifier = Modifier
                .clip(RoundedCornerShape(999.dp))
                .background(if (on) InkSlate800 else Color.White)
                .border(1.dp, if (on) InkSlate800 else LineSlate200, RoundedCornerShape(999.dp))
                .clickable { filterCategory = cat }
                .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
              Text(
                text = cat,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                color = if (on) Color.White else InkSlate600
              )
            }
          }
        }
      }
    }

    items(filtered, key = { it.id }) { practical ->
      val isDone = completedIds.contains(practical.id)
      Card(
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, LineSlate200),
        shape = RoundedCornerShape(10.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        modifier = Modifier
          .fillMaxWidth()
          .clickable { onOpenPractical(practical.id) }
          .testTag("lablock_practical_${practical.id}")
      ) {
        Column(
          verticalArrangement = Arrangement.spacedBy(4.dp),
          modifier = Modifier.padding(16.dp)
        ) {
          Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top,
            modifier = Modifier.fillMaxWidth()
          ) {
            Text(
              text = practical.title,
              fontSize = 14.sp,
              fontWeight = FontWeight.SemiBold,
              lineHeight = 18.sp,
              color = InkSlate800,
              modifier = Modifier.weight(1f)
            )
            if (isDone) {
              Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                  .size(20.dp)
                  .clip(CircleShape)
                  .background(Color(0xFF16A34A))
              ) {
                Icon(Icons.Default.Check, contentDescription = "Completed", tint = Color.White, modifier = Modifier.size(13.dp))
              }
            }
          }
          Text(
            text = practical.category,
            fontSize = 12.sp,
            color = InkSlate500
          )
          Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.padding(top = 6.dp)
          ) {
            SmallSunkenBadge(practical.level)
            SmallSunkenBadge("${practical.minutes} min")
          }
        }
      }
    }
  }
}

@Composable
private fun SmallSunkenBadge(text: String) {
  Box(
    modifier = Modifier
      .clip(RoundedCornerShape(4.dp))
      .background(SurfaceSunken)
      .padding(horizontal = 6.dp, vertical = 2.dp)
  ) {
    Text(
      text = text,
      fontSize = 10.sp,
      fontWeight = FontWeight.Medium,
      color = InkSlate600
    )
  }
}

@Composable
private fun LablockPracticalDetailScreen(
  practical: LablockPractical,
  isCompleted: Boolean,
  onToggleComplete: () -> Unit,
  onMarkComplete: (Int) -> Unit,
  onBack: () -> Unit
) {
  val tabs = listOf("Aim", "Principle", "Procedure", "Interactive Simulation", "Quiz", "Q&A")
  var selectedTab by remember(practical.id) { mutableIntStateOf(3) } // Open on Simulation or Aim cleanly
  val answers = remember(practical.id) { mutableStateMapOf<Int, Int>() }
  val allAnswered = practical.quiz.isNotEmpty() && answers.size == practical.quiz.size
  val score = practical.quiz.indices.count { idx -> answers[idx] == practical.quiz[idx].correctIndex }
  val passed = allAnswered && (score.toDouble() / practical.quiz.size.toDouble()) >= 0.7

  LaunchedEffect(passed) {
    if (passed && !isCompleted) {
      val pct = ((score.toDouble() / practical.quiz.size.toDouble()) * 100).toInt()
      onMarkComplete(pct)
    }
  }

  Column(
    modifier = Modifier
      .fillMaxSize()
      .background(Color.White)
      .testTag("lablock_practical_detail_${practical.id}")
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      modifier = Modifier
        .fillMaxWidth()
        .border(BorderStroke(1.dp, LineSlate200))
        .padding(horizontal = 12.dp, vertical = 10.dp)
    ) {
      IconButton(onClick = onBack, modifier = Modifier.size(40.dp)) {
        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "All labs", tint = InkSlate800)
      }
      Spacer(modifier = Modifier.width(4.dp))
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = "${practical.category.uppercase()} · ${practical.level.uppercase()} · ${practical.minutes} MIN",
          fontSize = 10.sp,
          fontWeight = FontWeight.SemiBold,
          letterSpacing = 0.8.sp,
          color = InkSlate500
        )
        Text(
          text = practical.title,
          fontSize = 16.sp,
          fontWeight = FontWeight.SemiBold,
          color = InkSlate800
        )
      }
    }

    ScrollableTabRow(
      selectedTabIndex = selectedTab,
      containerColor = Color.White,
      contentColor = InkSlate800,
      edgePadding = 12.dp
    ) {
      tabs.forEachIndexed { idx, label ->
        Tab(
          selected = selectedTab == idx,
          onClick = { selectedTab = idx },
          text = {
            Text(
              text = label,
              fontSize = 13.sp,
              fontWeight = if (selectedTab == idx) FontWeight.SemiBold else FontWeight.Medium,
              color = if (selectedTab == idx) InkSlate800 else InkSlate500
            )
          }
        )
      }
    }

    LazyColumn(
      verticalArrangement = Arrangement.spacedBy(12.dp),
      modifier = Modifier
        .weight(1f)
        .fillMaxWidth()
        .padding(16.dp)
    ) {
      when (selectedTab) {
        0 -> item {
          Text(text = practical.aim, fontSize = 14.sp, lineHeight = 22.sp, color = InkSlate800)
        }
        1 -> item {
          Text(text = practical.principle, fontSize = 14.sp, lineHeight = 22.sp, color = InkSlate800)
        }
        2 -> items(practical.procedure.withIndex().toList()) { (idx, step) ->
          Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier
              .fillMaxWidth()
              .clip(RoundedCornerShape(10.dp))
              .border(1.dp, LineSlate200, RoundedCornerShape(10.dp))
              .padding(12.dp)
          ) {
            Text(
              text = "${idx + 1}.",
              fontWeight = FontWeight.SemiBold,
              color = InkSlate500,
              fontSize = 14.sp
            )
            Text(text = step, fontSize = 14.sp, lineHeight = 20.sp, color = InkSlate800)
          }
        }
        3 -> item {
          LablockSimulationHost(kind = practical.simKind)
        }
        4 -> {
          items(practical.quiz.withIndex().toList()) { (qi, qItem) ->
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
              Text(
                text = "${qi + 1}. ${qItem.question}",
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = InkSlate800
              )
              val picked = answers[qi]
              qItem.options.forEachIndexed { oi, optText ->
                val isCorrect = oi == qItem.correctIndex
                val bg = when {
                  picked == null -> Color.White
                  isCorrect -> Color(0xFFF0FDF4)
                  picked == oi -> Color(0xFFFEF2F2)
                  else -> Color.White
                }
                val border = when {
                  picked == null -> LineSlate200
                  isCorrect -> Color(0xFF16A34A)
                  picked == oi -> Color(0xFFDC2626)
                  else -> LineSlate200
                }
                Box(
                  modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(bg)
                    .border(1.dp, border, RoundedCornerShape(8.dp))
                    .clickable(enabled = picked == null) { answers[qi] = oi }
                    .padding(12.dp)
                ) {
                  Text(text = optText, fontSize = 13.sp, color = InkSlate800)
                }
              }
            }
          }
          if (allAnswered) {
            item {
              Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(
                  modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(SurfaceSunken)
                    .border(1.dp, LineSlate200, RoundedCornerShape(10.dp))
                    .padding(14.dp)
                ) {
                  Text(
                    text = "Score: $score / ${practical.quiz.size}" +
                      if (passed) " — Lab marked complete." else " — Review the procedure and try again.",
                    fontSize = 14.sp,
                    color = InkSlate800
                  )
                }
                OutlinedButton(
                  onClick = { answers.clear() },
                  border = BorderStroke(1.dp, LineSlate300),
                  shape = RoundedCornerShape(8.dp)
                ) {
                  Text("Retry quiz", color = InkSlate600, fontWeight = FontWeight.SemiBold)
                }
              }
            }
          }
        }
        5 -> items(practical.qa) { qa ->
          QaAccordionCard(qa)
        }
      }

      item {
        Spacer(modifier = Modifier.height(6.dp))
        Button(
          onClick = onToggleComplete,
          colors = ButtonDefaults.buttonColors(
            containerColor = if (isCompleted) Color.White else Color(0xFF0EA5E9),
            contentColor = if (isCompleted) InkSlate600 else Color.White
          ),
          border = if (isCompleted) BorderStroke(1.dp, LineSlate300) else null,
          shape = RoundedCornerShape(8.dp),
          modifier = Modifier
            .fillMaxWidth()
            .height(46.dp)
            .testTag("lablock_mark_complete_btn")
        ) {
          Text(
            text = if (isCompleted) "Completed ✓ (tap to undo)" else "Mark as complete",
            fontWeight = FontWeight.SemiBold,
            fontSize = 13.sp
          )
        }
      }
    }
  }
}

@Composable
fun QuestionBankPane() {
  var searchQuery by remember { mutableStateOf("") }
  var selectedCategory by remember { mutableStateOf("All") }

  val allQaItems = remember {
    val curriculumViva = ExperimentsData.all.flatMap { exp ->
      val deptName = DepartmentsData.getById(exp.departmentId)?.name ?: exp.departmentId.replaceFirstChar { it.uppercase() }
      exp.vivaQuestions.map { viva ->
        Triple(deptName, viva.question, viva.answer) to exp.title
      }
    }
    val quizExplanations = QuestionsData.list.map { q ->
      val exp = ExperimentsData.getById(q.experimentId)
      val deptName = DepartmentsData.getById(exp?.departmentId ?: "")?.name ?: "Science"
      Triple(deptName, q.questionText, q.explanation) to (exp?.title ?: "Curriculum Assessment")
    }
    val lablockQa = LablockSimulationsData.practicals.flatMap { p ->
      p.qa.map { qa -> Triple(p.category, qa.question, qa.answer) to qa.labTitle }
    }
    (lablockQa + curriculumViva + quizExplanations).map { (triple, labTitle) ->
      triple.first to LablockQaItem(
        question = triple.second,
        answer = triple.third,
        labTitle = labTitle
      )
    }
  }

  val categories = remember(allQaItems) {
    listOf("All") + allQaItems.map { it.first }.distinct()
  }

  val filtered = remember(allQaItems, selectedCategory, searchQuery) {
    val q = searchQuery.trim().lowercase()
    allQaItems
      .filter { (cat, item) ->
        (selectedCategory == "All" || cat == selectedCategory) &&
          (q.isEmpty() || item.question.lowercase().contains(q) || item.answer.lowercase().contains(q) || item.labTitle.lowercase().contains(q))
      }
      .map { it.second }
  }

  LazyColumn(
    verticalArrangement = Arrangement.spacedBy(10.dp),
    modifier = Modifier
      .fillMaxSize()
      .padding(16.dp)
      .testTag("question_bank_pane")
  ) {
    item {
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
          text = "REVISION",
          fontSize = 10.sp,
          fontWeight = FontWeight.SemiBold,
          letterSpacing = 0.8.sp,
          color = InkSlate500
        )
        Text(
          text = "Question bank (${filtered.size})",
          fontSize = 20.sp,
          fontWeight = FontWeight.SemiBold,
          color = InkSlate800
        )
        OutlinedTextField(
          value = searchQuery,
          onValueChange = { searchQuery = it.take(60) },
          placeholder = { Text("Search questions or answers", fontSize = 13.sp, color = InkSlate500) },
          leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = InkSlate500) },
          singleLine = true,
          colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = Color(0xFF0EA5E9),
            unfocusedBorderColor = LineSlate200,
            focusedContainerColor = Color.White,
            unfocusedContainerColor = Color.White
          ),
          shape = RoundedCornerShape(8.dp),
          modifier = Modifier.fillMaxWidth()
        )
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          items(categories) { cat ->
            val on = selectedCategory == cat
            Box(
              modifier = Modifier
                .clip(RoundedCornerShape(999.dp))
                .background(if (on) InkSlate800 else Color.White)
                .border(1.dp, if (on) InkSlate800 else LineSlate200, RoundedCornerShape(999.dp))
                .clickable { selectedCategory = cat }
                .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
              Text(
                text = cat,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                color = if (on) Color.White else InkSlate600
              )
            }
          }
        }
      }
    }

    if (filtered.isEmpty()) {
      item {
        Text(text = "No questions match your search.", fontSize = 14.sp, color = InkSlate500)
      }
    } else {
      items(filtered) { qa ->
        QaAccordionCard(qa)
      }
    }
  }
}

@Composable
private fun QaAccordionCard(item: LablockQaItem) {
  var expanded by remember { mutableStateOf(false) }
  Card(
    colors = CardDefaults.cardColors(containerColor = Color.White),
    border = BorderStroke(1.dp, LineSlate200),
    shape = RoundedCornerShape(10.dp),
    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    modifier = Modifier
      .fillMaxWidth()
      .clickable { expanded = !expanded }
  ) {
    Column(modifier = Modifier.padding(14.dp)) {
      Row(
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier.fillMaxWidth()
      ) {
        Text(
          text = item.question,
          fontSize = 14.sp,
          fontWeight = FontWeight.SemiBold,
          lineHeight = 19.sp,
          color = InkSlate800,
          modifier = Modifier.weight(1f)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Icon(
          imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
          contentDescription = if (expanded) "Collapse" else "Expand",
          tint = InkSlate500,
          modifier = Modifier.size(20.dp)
        )
      }
      AnimatedVisibility(visible = expanded) {
        Column(modifier = Modifier.padding(top = 8.dp)) {
          Text(
            text = item.answer,
            fontSize = 13.sp,
            lineHeight = 20.sp,
            color = InkSlate600
          )
          Spacer(modifier = Modifier.height(6.dp))
          SmallSunkenBadge(item.labTitle)
        }
      }
    }
  }
}

@Composable
private fun AllLabsProgressPane(
  completedIds: Set<String>,
  onToggleComplete: (String) -> Unit,
  onLaunchCurriculumLab: (String) -> Unit,
  onOpenClinicalLab: (String) -> Unit
) {
  var query by remember { mutableStateOf("") }
  val allEntries = remember {
    val clinical = LablockSimulationsData.practicals.map {
      Triple(it.id, it.title, "${it.category} · ${it.minutes} min") to true
    }
    val curriculum = ExperimentsData.all.map { exp ->
      val dept = DepartmentsData.getById(exp.departmentId)?.name ?: exp.departmentId
      Triple(exp.id, exp.title, "$dept · ${exp.durationMinutes} min") to false
    }
    clinical + curriculum
  }

  val visible = remember(query) {
    val q = query.trim().lowercase()
    if (q.isEmpty()) allEntries
    else allEntries.filter { (t, _) ->
      t.second.lowercase().contains(q) || t.third.lowercase().contains(q)
    }
  }

  LazyColumn(
    verticalArrangement = Arrangement.spacedBy(8.dp),
    modifier = Modifier
      .fillMaxSize()
      .padding(16.dp)
  ) {
    item {
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
          text = "CURRICULUM PROGRESS",
          fontSize = 10.sp,
          fontWeight = FontWeight.SemiBold,
          letterSpacing = 0.8.sp,
          color = InkSlate500
        )
        Text(
          text = "All labs (${completedIds.size} / ${allEntries.size} complete)",
          fontSize = 20.sp,
          fontWeight = FontWeight.SemiBold,
          color = InkSlate800
        )
        OutlinedTextField(
          value = query,
          onValueChange = { query = it.take(60) },
          placeholder = { Text("Filter all ${allEntries.size} labs", fontSize = 13.sp, color = InkSlate500) },
          leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = InkSlate500) },
          singleLine = true,
          colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = Color(0xFF0EA5E9),
            unfocusedBorderColor = LineSlate200,
            focusedContainerColor = Color.White,
            unfocusedContainerColor = Color.White
          ),
          shape = RoundedCornerShape(8.dp),
          modifier = Modifier.fillMaxWidth()
        )
      }
    }

    items(visible, key = { it.first.first }) { (info, isClinical) ->
      val (id, title, subtitle) = info
      val done = completedIds.contains(id)
      Card(
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, LineSlate200),
        shape = RoundedCornerShape(10.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        modifier = Modifier.fillMaxWidth()
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          modifier = Modifier
            .clickable {
              if (isClinical) onOpenClinicalLab(id) else onLaunchCurriculumLab(id)
            }
            .padding(14.dp)
        ) {
          Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
              .size(28.dp)
              .clip(CircleShape)
              .background(if (done) Color(0xFF16A34A) else SurfaceSunken)
              .border(1.dp, if (done) Color(0xFF16A34A) else LineSlate300, CircleShape)
              .clickable { onToggleComplete(id) }
          ) {
            if (done) {
              Icon(Icons.Default.Check, contentDescription = "Completed", tint = Color.White, modifier = Modifier.size(16.dp))
            }
          }
          Spacer(modifier = Modifier.width(12.dp))
          Column(modifier = Modifier.weight(1f)) {
            Text(text = title, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = InkSlate800)
            Text(text = subtitle, fontSize = 12.sp, color = InkSlate500)
          }
          Icon(
            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
            contentDescription = "Open lab",
            tint = InkSlate500,
            modifier = Modifier.size(18.dp)
          )
        }
      }
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun LablockLegalPane() {
  val context = LocalContext.current
  var section by remember { mutableStateOf(LegalSection.ABOUT) }

  LazyColumn(
    verticalArrangement = Arrangement.spacedBy(14.dp),
    modifier = Modifier
      .fillMaxSize()
      .padding(16.dp)
      .testTag("lablock_legal_pane")
  ) {
    item {
      FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        LegalSection.entries.forEach { item ->
          val on = section == item
          Box(
            modifier = Modifier
              .clip(RoundedCornerShape(999.dp))
              .background(if (on) InkSlate800 else Color.White)
              .border(1.dp, if (on) InkSlate800 else LineSlate200, RoundedCornerShape(999.dp))
              .clickable { section = item }
              .padding(horizontal = 12.dp, vertical = 6.dp)
          ) {
            Text(
              text = item.title,
              fontSize = 12.sp,
              fontWeight = FontWeight.Medium,
              color = if (on) Color.White else InkSlate600
            )
          }
        }
      }
    }

    item {
      Card(
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, LineSlate200),
        shape = RoundedCornerShape(10.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        modifier = Modifier.fillMaxWidth()
      ) {
        Column(
          verticalArrangement = Arrangement.spacedBy(12.dp),
          modifier = Modifier.padding(16.dp)
        ) {
          when (section) {
            LegalSection.ABOUT -> {
              Text(text = "About LABLOCK · Scientia Lab", fontSize = 20.sp, fontWeight = FontWeight.SemiBold, color = InkSlate800)
              Text(
                text = "LABLOCK is an online virtual laboratory module inside Scientia Lab for Medical Laboratory Science and undergraduate science students.",
                fontSize = 14.sp, lineHeight = 22.sp, color = InkSlate800
              )
              Text(
                text = "Our mission is simple: put core practicals in haematology, microbiology, parasitology, chemistry, and histopathology on any Android phone so students can learn and practice online anywhere.",
                fontSize = 14.sp, lineHeight = 22.sp, color = InkSlate600
              )
            }
            LegalSection.FOUNDATION -> {
              Text(text = "Foundation story", fontSize = 20.sp, fontWeight = FontWeight.SemiBold, color = InkSlate800)
              Text(
                text = "In South Sudan, many Medical Laboratory Science students train with few working laboratories and limited reagents. Practical learning is often delayed or missed.",
                fontSize = 14.sp, lineHeight = 22.sp, color = InkSlate800
              )
              Text(
                text = "LABLOCK began as a response to that gap: an online way to rehearse procedures, understand scientific principles, and test knowledge before and alongside supervised bench work on Android phones.",
                fontSize = 14.sp, lineHeight = 22.sp, color = InkSlate600
              )
            }
            LegalSection.PRIVACY -> {
              Text(text = "Privacy", fontSize = 20.sp, fontWeight = FontWeight.SemiBold, color = InkSlate800)
              Text(
                text = "Core simulations, question banks, and progress tracking help you learn online safely and collect zero tracking data.",
                fontSize = 14.sp, lineHeight = 22.sp, color = InkSlate800
              )
              Text(
                text = "There are no tracking cookies or ads. Your LabZone profile and progress are saved securely on your device.",
                fontSize = 14.sp, lineHeight = 22.sp, color = InkSlate600
              )
            }
            LegalSection.TERMS -> {
              Text(text = "Terms of use", fontSize = 20.sp, fontWeight = FontWeight.SemiBold, color = InkSlate800)
              Text(
                text = "Scientia Lab & LABLOCK are for educational use only and are not a replacement for supervised laboratory training.",
                fontSize = 14.sp, lineHeight = 22.sp, color = InkSlate800
              )
              Text(
                text = "Never use simulated values for clinical diagnosis or patient-care decisions. Always follow your institution's safety rules, supervisor instructions, and consult a qualified clinic or health worker for patient care.",
                fontSize = 14.sp, lineHeight = 22.sp, color = InkSlate600
              )
            }
            LegalSection.CONTACT -> {
              Text(text = "Contact", fontSize = 20.sp, fontWeight = FontWeight.SemiBold, color = InkSlate800)
              Text(
                text = "Medical Laboratory Science · Juba, South Sudan",
                fontSize = 14.sp, lineHeight = 22.sp, color = InkSlate800
              )
              OutlinedButton(
                onClick = {
                  val intent = Intent(Intent.ACTION_SENDTO).apply {
                    data = Uri.parse("mailto:stephensamuel0922@gmail.com")
                    putExtra(Intent.EXTRA_SUBJECT, "Scientia Lab / LABLOCK Inquiry")
                  }
                  runCatching { context.startActivity(intent) }
                },
                border = BorderStroke(1.dp, LineSlate300),
                shape = RoundedCornerShape(8.dp)
              ) {
                Text("Email project maintainer", fontSize = 13.sp, color = InkSlate800, fontWeight = FontWeight.SemiBold)
              }
            }
          }
        }
      }
    }

    item {
      Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
          .fillMaxWidth()
          .padding(top = 8.dp, bottom = 16.dp)
      ) {
        Text(
          text = "LABLOCK · Scientia Lab · Learn Online",
          fontSize = 12.sp,
          color = InkSlate500
        )
      }
    }
  }
}
