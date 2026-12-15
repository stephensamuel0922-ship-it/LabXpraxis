package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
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
import com.example.data.QuestionsData
import com.example.data.model.Question
import com.example.data.model.QuestionType
import com.example.ui.components.LearnFromMitCard
import com.example.ui.theme.BorderLight
import com.example.ui.theme.Navy800
import com.example.ui.theme.Navy900
import com.example.ui.theme.Teal500

@Composable
fun AssessmentsScreen(
  onNavigateToCertificates: () -> Unit
) {
  val questions = remember { QuestionsData.list }
  var currentQuestionIndex by remember { mutableIntStateOf(0) }
  val userMcqAnswers = remember { mutableStateMapOf<String, Int>() }
  val userNumericAnswers = remember { mutableStateMapOf<String, String>() }
  val userTextAnswers = remember { mutableStateMapOf<String, String>() }
  var isSubmitted by remember { mutableStateOf(false) }

  // Calculation of scores
  var totalPointsEarned by remember { mutableIntStateOf(0) }
  var totalPointsPossible by remember { mutableIntStateOf(0) }

  fun evaluateQuiz() {
    var earned = 0
    var possible = 0

    questions.forEach { q ->
      possible += q.points
      when (q.type) {
        QuestionType.MCQ -> {
          if (userMcqAnswers[q.id] == q.correctOptionIndex) {
            earned += q.points
          }
        }
        QuestionType.NUMERIC -> {
          val entered = userNumericAnswers[q.id]?.toDoubleOrNull()
          if (entered != null && q.targetNumericValue != null) {
            val tol = q.numericTolerance ?: 0.05
            if (Math.abs(entered - q.targetNumericValue) <= tol) {
              earned += q.points
            }
          }
        }
        QuestionType.SHORT_ANSWER -> {
          val text = userTextAnswers[q.id]?.lowercase() ?: ""
          val matches = q.rubricKeywords.count { text.contains(it.lowercase()) }
          if (matches >= 2) {
            earned += q.points
          } else if (matches == 1) {
            earned += (q.points / 2)
          }
        }
      }
    }
    totalPointsEarned = earned
    totalPointsPossible = possible
    isSubmitted = true
  }

  Column(
    modifier = Modifier
      .fillMaxSize()
      .background(Color(0xFFF8FAFC))
      .testTag("assessments_screen")
  ) {
    // Header
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .background(Color.White)
        .border(androidx.compose.foundation.BorderStroke(1.dp, BorderLight))
        .padding(horizontal = 16.dp, vertical = 14.dp)
    ) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
          imageVector = Icons.Default.Quiz,
          contentDescription = null,
          tint = Teal500,
          modifier = Modifier.size(24.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Column {
          Text(
            text = "Scientific Assessments & Auto-Grading",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = Navy900)
          )
          Text(
            text = "Bloom's Taxonomy Rubrics & Numeric Tolerance Evaluation",
            style = MaterialTheme.typography.bodySmall.copy(color = Color(0xFF64748B), fontSize = 11.sp)
          )
        }
      }
    }

    if (!isSubmitted) {
      // Quiz In-Progress Runner
      LazyColumn(
        modifier = Modifier
          .fillMaxSize()
          .padding(16.dp)
      ) {
        items(questions) { q ->
          QuestionCard(
            question = q,
            selectedOption = userMcqAnswers[q.id],
            onOptionSelected = { userMcqAnswers[q.id] = it },
            numericAnswer = userNumericAnswers[q.id] ?: "",
            onNumericChanged = { userNumericAnswers[q.id] = it },
            textAnswer = userTextAnswers[q.id] ?: "",
            onTextChanged = { userTextAnswers[q.id] = it }
          )
          Spacer(modifier = Modifier.height(14.dp))
        }

        item {
          Button(
            onClick = { evaluateQuiz() },
            colors = ButtonDefaults.buttonColors(containerColor = Navy900, contentColor = Color.White),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
              .fillMaxWidth()
              .height(48.dp)
              .testTag("submit_quiz_button")
          ) {
            Icon(imageVector = Icons.Default.CheckCircle, contentDescription = null, tint = Teal500, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text("Submit Assessment & Auto-Grade", fontWeight = FontWeight.Bold)
          }
          Spacer(modifier = Modifier.height(30.dp))
        }
      }
    } else {
      // Result Summary & Performance Breakdown
      val percentage = if (totalPointsPossible > 0) ((totalPointsEarned.toDouble() / totalPointsPossible) * 100).toInt() else 0

      LazyColumn(
        modifier = Modifier
          .fillMaxSize()
          .padding(16.dp)
      ) {
        item {
          // Score Card
          Card(
            colors = CardDefaults.cardColors(containerColor = Color.White),
            border = androidx.compose.foundation.BorderStroke(1.dp, BorderLight),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
          ) {
            Column(
              horizontalAlignment = Alignment.CenterHorizontally,
              modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp)
            ) {
              Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                  .size(80.dp)
                  .clip(CircleShape)
                  .background(if (percentage >= 80) Color(0xFFDCFCE7) else Color(0xFFFEF3C7))
              ) {
                Icon(
                  imageVector = Icons.Default.EmojiEvents,
                  contentDescription = null,
                  tint = if (percentage >= 80) Color(0xFF16A34A) else Color(0xFFD97706),
                  modifier = Modifier.size(44.dp)
                )
              }

              Spacer(modifier = Modifier.height(12.dp))

              Text(
                text = "$percentage% Final Score",
                style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.Bold, color = Navy900)
              )
              Text(
                text = "$totalPointsEarned of $totalPointsPossible points earned",
                style = MaterialTheme.typography.bodyMedium.copy(color = Color(0xFF64748B))
              )

              Spacer(modifier = Modifier.height(16.dp))

              Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
              ) {
                Button(
                  onClick = {
                    isSubmitted = false
                    userMcqAnswers.clear()
                    userNumericAnswers.clear()
                    userTextAnswers.clear()
                  },
                  colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF1F5F9), contentColor = Navy900),
                  shape = RoundedCornerShape(10.dp),
                  modifier = Modifier.weight(1f)
                ) {
                  Icon(imageVector = Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                  Spacer(modifier = Modifier.width(4.dp))
                  Text("Retake", fontSize = 12.sp)
                }

                Button(
                  onClick = onNavigateToCertificates,
                  colors = ButtonDefaults.buttonColors(containerColor = Teal500, contentColor = Navy900),
                  shape = RoundedCornerShape(10.dp),
                  modifier = Modifier.weight(1f)
                ) {
                  Text("View Certificate", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
              }
            }
          }

          Spacer(modifier = Modifier.height(14.dp))

          // Learn From MIT Card on assessment result screen
          LearnFromMitCard(
            experimentTitle = "Science Assessment & Laboratory Mastery",
            departmentName = "All Sciences"
          )

          Spacer(modifier = Modifier.height(16.dp))
          Text(
            text = "DETAILED RUBRIC FEEDBACK",
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, color = Navy900)
          )
          Spacer(modifier = Modifier.height(8.dp))
        }

        items(questions) { q ->
          Card(
            colors = CardDefaults.cardColors(containerColor = Color.White),
            border = androidx.compose.foundation.BorderStroke(1.dp, BorderLight),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
              .fillMaxWidth()
              .padding(vertical = 4.dp)
          ) {
            Column(modifier = Modifier.padding(14.dp)) {
              Text(
                text = "${q.questionText} (${q.points} pts • ${q.bloomLevel})",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = Navy900, fontSize = 14.sp)
              )
              Spacer(modifier = Modifier.height(6.dp))
              Text(
                text = "Explanation: ${q.explanation}",
                style = MaterialTheme.typography.bodySmall.copy(color = Color(0xFF475569), lineHeight = 18.sp)
              )
            }
          }
        }
      }
    }
  }
}

@Composable
private fun QuestionCard(
  question: Question,
  selectedOption: Int?,
  onOptionSelected: (Int) -> Unit,
  numericAnswer: String,
  onNumericChanged: (String) -> Unit,
  textAnswer: String,
  onTextChanged: (String) -> Unit
) {
  Card(
    colors = CardDefaults.cardColors(containerColor = Color.White),
    border = androidx.compose.foundation.BorderStroke(1.dp, BorderLight),
    shape = RoundedCornerShape(14.dp),
    modifier = Modifier.fillMaxWidth()
  ) {
    Column(modifier = Modifier.padding(16.dp)) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier.fillMaxWidth()
      ) {
        Box(
          modifier = Modifier
            .background(Color(0xFFE6ECF5), RoundedCornerShape(6.dp))
            .padding(horizontal = 8.dp, vertical = 2.dp)
        ) {
          Text(
            text = "${question.type} • Bloom: ${question.bloomLevel}",
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, color = Navy900, fontSize = 10.sp)
          )
        }
        Text(
          text = "${question.points} Points",
          style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, color = Teal500)
        )
      }

      Spacer(modifier = Modifier.height(8.dp))

      Text(
        text = question.questionText,
        style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold, color = Navy900)
      )

      Spacer(modifier = Modifier.height(10.dp))

      when (question.type) {
        QuestionType.MCQ -> {
          question.options.forEachIndexed { idx, opt ->
            Row(
              verticalAlignment = Alignment.CenterVertically,
              modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 3.dp)
                .clip(RoundedCornerShape(8.dp))
                .clickable { onOptionSelected(idx) }
                .background(if (selectedOption == idx) Color(0xFFF0FDF4) else Color(0xFFF8FAFC))
                .padding(8.dp)
            ) {
              RadioButton(
                selected = selectedOption == idx,
                onClick = { onOptionSelected(idx) },
                colors = RadioButtonDefaults.colors(selectedColor = Teal500)
              )
              Text(
                text = opt,
                style = MaterialTheme.typography.bodyMedium.copy(color = Navy900, fontSize = 13.sp),
                modifier = Modifier.padding(start = 6.dp)
              )
            }
          }
        }
        QuestionType.NUMERIC -> {
          OutlinedTextField(
            value = numericAnswer,
            onValueChange = onNumericChanged,
            placeholder = { Text("Enter numeric value (e.g. 0.0856)...", fontSize = 13.sp) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
          )
        }
        QuestionType.SHORT_ANSWER -> {
          OutlinedTextField(
            value = textAnswer,
            onValueChange = onTextChanged,
            placeholder = { Text("Enter your scientific explanation...", fontSize = 13.sp) },
            minLines = 3,
            modifier = Modifier.fillMaxWidth()
          )
        }
      }
    }
  }
}
