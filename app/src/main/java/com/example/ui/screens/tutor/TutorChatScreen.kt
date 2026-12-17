package com.example.ui.screens.tutor

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.HealthAndSafety
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.TipsAndUpdates
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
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
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.theme.BorderLight
import com.example.ui.theme.Navy800
import com.example.ui.theme.Navy900
import com.example.ui.theme.Teal500
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun TutorChat(
  initialQuery: String? = null,
  experimentTitle: String? = null,
  currentObservation: String? = null,
  onNavigateBack: (() -> Unit)? = null,
  viewModel: TutorChatViewModel = viewModel()
) {
  TutorChatScreen(
    initialQuery = initialQuery,
    experimentTitle = experimentTitle,
    currentObservation = currentObservation,
    onNavigateBack = onNavigateBack,
    viewModel = viewModel
  )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TutorChatScreen(
  initialQuery: String? = null,
  experimentTitle: String? = null,
  currentObservation: String? = null,
  onNavigateBack: (() -> Unit)? = null,
  viewModel: TutorChatViewModel = viewModel()
) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  var textInput by remember { mutableStateOf("") }
  val listState = rememberLazyListState()
  var showEditContextDialog by remember { mutableStateOf(false) }
  var showHypothesisDialog by remember { mutableStateOf(false) }

  // Update context when passed as arguments
  LaunchedEffect(experimentTitle, currentObservation) {
    if (experimentTitle != null) {
      viewModel.setExperimentContext(experimentTitle, currentObservation)
    }
  }

  // Handle incoming initial query
  LaunchedEffect(initialQuery) {
    if (!initialQuery.isNullOrBlank()) {
      viewModel.sendMessage(initialQuery)
    }
  }

  // Scroll to bottom when new messages arrive or when streaming
  LaunchedEffect(uiState.messages.size, uiState.isStreaming) {
    if (uiState.messages.isNotEmpty()) {
      listState.animateScrollToItem(uiState.messages.size - 1)
    }
  }

  Column(
    modifier = Modifier
      .fillMaxSize()
      .background(Color(0xFFF8FAFC))
      .imePadding()
      .testTag("tutor_chat_screen")
  ) {
    // Top Bar & Mode Selection
    TutorChatHeader(
      isSocraticMode = uiState.isSocraticMode,
      selectedExperiment = uiState.selectedExperimentTitle,
      currentObservation = uiState.currentObservation,
      onToggleMode = { viewModel.toggleSocraticMode(it) },
      onEditContext = { showEditContextDialog = true },
      onNavigateBack = onNavigateBack
    )

    // Focus Mode & Real-Time Hypothesis / Safety Bar
    AssistantFocusStrip(
      activeFocus = uiState.focusMode,
      onSelectFocus = { viewModel.setFocusMode(it) },
      onOpenHypothesisBuilder = { showHypothesisDialog = true },
      onRequestSafetyBrief = { viewModel.requestSafetyBrief() }
    )

    // Quick Prompts Carousel
    QuickPromptsBar(
      prompts = uiState.quickPrompts,
      onSelectPrompt = { viewModel.sendMessage(it) }
    )

    // Error Alert Banner if an error occurs
    AnimatedVisibility(
      visible = uiState.errorMessage != null,
      enter = fadeIn(),
      exit = fadeOut()
    ) {
      uiState.errorMessage?.let { error ->
        ErrorBanner(
          errorMessage = error,
          onDismiss = { viewModel.clearError() },
          onRetry = { viewModel.retryLastMessage() }
        )
      }
    }

    // Message History List
    LazyColumn(
      state = listState,
      modifier = Modifier
        .weight(1f)
        .fillMaxWidth()
        .padding(horizontal = 16.dp, vertical = 8.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
      items(
        items = uiState.messages,
        key = { it.id }
      ) { message ->
        TutorMessageItem(
          message = message,
          onFollowUpClick = { followUp ->
            viewModel.sendMessage(followUp)
          }
        )
      }

      if (uiState.isLoading) {
        item {
          LoadingAssistantBubble()
        }
      }
    }

    // Bottom Input Dock
    TutorInputDock(
      inputText = textInput,
      isLoading = uiState.isLoading || uiState.isStreaming,
      onInputChanged = { textInput = it },
      onSendMessage = {
        if (textInput.isNotBlank()) {
          viewModel.sendMessage(textInput)
          textInput = ""
        }
      }
    )
  }

  // Dialog to customize experiment context
  if (showEditContextDialog) {
    EditExperimentContextDialog(
      initialTitle = uiState.selectedExperimentTitle,
      initialObservation = uiState.currentObservation,
      onDismiss = { showEditContextDialog = false },
      onConfirm = { newTitle, newObservation ->
        viewModel.setExperimentContext(newTitle, newObservation)
        showEditContextDialog = false
      }
    )
  }

  // Dialog to test a structured experiment hypothesis
  if (showHypothesisDialog) {
    HypothesisEvaluatorDialog(
      experimentTitle = uiState.selectedExperimentTitle,
      onDismiss = { showHypothesisDialog = false },
      onSubmitHypothesis = { hypothesis ->
        showHypothesisDialog = false
        viewModel.evaluateHypothesis(hypothesis)
      }
    )
  }
}

@Composable
private fun TutorChatHeader(
  isSocraticMode: Boolean,
  selectedExperiment: String,
  currentObservation: String,
  onToggleMode: (Boolean) -> Unit,
  onEditContext: () -> Unit,
  onNavigateBack: (() -> Unit)?
) {
  Surface(
    color = Color.White,
    shadowElevation = 2.dp,
    border = androidx.compose.foundation.BorderStroke(1.dp, BorderLight),
    modifier = Modifier.fillMaxWidth()
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 16.dp, vertical = 10.dp)
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
      ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          if (onNavigateBack != null) {
            IconButton(
              onClick = onNavigateBack,
              modifier = Modifier.testTag("tutor_chat_back_button")
            ) {
              Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Back",
                tint = Navy900
              )
            }
            Spacer(modifier = Modifier.width(4.dp))
          }

          Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
              .size(36.dp)
              .clip(CircleShape)
              .background(Navy900)
          ) {
            Icon(
              imageVector = Icons.Default.AutoAwesome,
              contentDescription = null,
              tint = Teal500,
              modifier = Modifier.size(20.dp)
            )
          }

          Spacer(modifier = Modifier.width(10.dp))

          Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Text(
                text = "AI Lab Assistant",
                style = MaterialTheme.typography.titleMedium.copy(
                  fontWeight = FontWeight.Bold,
                  color = Navy900
                )
              )
              Spacer(modifier = Modifier.width(6.dp))
              Box(
                modifier = Modifier
                  .clip(RoundedCornerShape(4.dp))
                  .background(Teal500.copy(alpha = 0.2f))
                  .padding(horizontal = 6.dp, vertical = 2.dp)
              ) {
                Text(
                  text = "Live AI",
                  style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF0F766E)
                  )
                )
              }
            }
            Text(
              text = if (isSocraticMode) "Socratic Lab Inquiry Mode" else "Direct Mechanistic Mode",
              style = MaterialTheme.typography.bodySmall.copy(
                fontSize = 11.sp,
                color = if (isSocraticMode) Color(0xFF0284C7) else Color(0xFF475569),
                fontWeight = FontWeight.Medium
              )
            )
          }
        }

        // Socratic vs Direct toggle
        Row(
          modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(Color(0xFFF1F5F9))
            .border(1.dp, BorderLight, RoundedCornerShape(20.dp))
            .padding(2.dp),
          verticalAlignment = Alignment.CenterVertically
        ) {
          Box(
            modifier = Modifier
              .clip(RoundedCornerShape(18.dp))
              .background(if (isSocraticMode) Navy900 else Color.Transparent)
              .clickable { onToggleMode(true) }
              .padding(horizontal = 10.dp, vertical = 6.dp)
              .testTag("toggle_socratic_mode_button")
          ) {
            Text(
              text = "Socratic",
              style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.Bold,
                color = if (isSocraticMode) Color.White else Color(0xFF64748B)
              )
            )
          }
          Box(
            modifier = Modifier
              .clip(RoundedCornerShape(18.dp))
              .background(if (!isSocraticMode) Navy900 else Color.Transparent)
              .clickable { onToggleMode(false) }
              .padding(horizontal = 10.dp, vertical = 6.dp)
              .testTag("toggle_direct_mode_button")
          ) {
            Text(
              text = "Direct",
              style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.Bold,
                color = if (!isSocraticMode) Color.White else Color(0xFF64748B)
              )
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(8.dp))

      // Experiment & Observation Context Pill
      Surface(
        color = Color(0xFFF8FAFC),
        shape = RoundedCornerShape(8.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, BorderLight),
        modifier = Modifier
          .fillMaxWidth()
          .clickable { onEditContext() }
          .testTag("tutor_experiment_context_pill")
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween
        ) {
          Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically
          ) {
            Icon(
              imageVector = Icons.Default.Science,
              contentDescription = null,
              tint = Color(0xFF0284C7),
              modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Column {
              Text(
                text = selectedExperiment,
                style = MaterialTheme.typography.labelSmall.copy(
                  fontWeight = FontWeight.Bold,
                  color = Navy900
                ),
                maxLines = 1
              )
              Text(
                text = currentObservation,
                style = MaterialTheme.typography.bodySmall.copy(
                  fontSize = 10.sp,
                  color = Color(0xFF64748B)
                ),
                maxLines = 1
              )
            }
          }
          Icon(
            imageVector = Icons.Default.Edit,
            contentDescription = "Edit Experiment Context",
            tint = Color(0xFF64748B),
            modifier = Modifier.size(14.dp)
          )
        }
      }
    }
  }
}

@Composable
private fun AssistantFocusStrip(
  activeFocus: AssistantFocusMode,
  onSelectFocus: (AssistantFocusMode) -> Unit,
  onOpenHypothesisBuilder: () -> Unit,
  onRequestSafetyBrief: () -> Unit
) {
  Column(
    verticalArrangement = Arrangement.spacedBy(6.dp),
    modifier = Modifier
      .fillMaxWidth()
      .background(Color(0xFFF1F5F9))
      .padding(horizontal = 16.dp, vertical = 8.dp)
  ) {
    Row(
      horizontalArrangement = Arrangement.spacedBy(8.dp),
      modifier = Modifier.fillMaxWidth()
    ) {
      AssistantFocusMode.entries.forEach { mode ->
        val selected = activeFocus == mode
        val accent = when (mode) {
          AssistantFocusMode.GENERAL -> Navy900
          AssistantFocusMode.HYPOTHESIS -> Color(0xFF0284C7)
          AssistantFocusMode.SAFETY -> Color(0xFFDC2626)
        }
        Surface(
          color = if (selected) accent else Color.White,
          border = androidx.compose.foundation.BorderStroke(1.dp, if (selected) accent else BorderLight),
          shape = RoundedCornerShape(10.dp),
          modifier = Modifier
            .weight(1f)
            .clickable { onSelectFocus(mode) }
            .testTag("assistant_focus_${mode.name.lowercase()}")
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 7.dp)
          ) {
            Icon(
              imageVector = when (mode) {
                AssistantFocusMode.GENERAL -> Icons.Default.Science
                AssistantFocusMode.HYPOTHESIS -> Icons.Default.Lightbulb
                AssistantFocusMode.SAFETY -> Icons.Default.HealthAndSafety
              },
              contentDescription = null,
              tint = if (selected) Color.White else accent,
              modifier = Modifier.size(14.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
              text = mode.badge,
              color = if (selected) Color.White else Navy900,
              fontSize = 11.sp,
              fontWeight = FontWeight.Bold
            )
          }
        }
      }
    }

    Row(
      horizontalArrangement = Arrangement.spacedBy(8.dp),
      modifier = Modifier.fillMaxWidth()
    ) {
      OutlinedButton(
        onClick = onOpenHypothesisBuilder,
        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
        shape = RoundedCornerShape(10.dp),
        modifier = Modifier
          .weight(1f)
          .height(34.dp)
          .testTag("assistant_test_hypothesis_button")
      ) {
        Icon(Icons.Default.Lightbulb, contentDescription = null, tint = Color(0xFF0284C7), modifier = Modifier.size(14.dp))
        Spacer(modifier = Modifier.width(5.dp))
        Text("Test a Hypothesis", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = Navy900)
      }
      OutlinedButton(
        onClick = onRequestSafetyBrief,
        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
        shape = RoundedCornerShape(10.dp),
        modifier = Modifier
          .weight(1f)
          .height(34.dp)
          .testTag("assistant_safety_brief_button")
      ) {
        Icon(Icons.Default.HealthAndSafety, contentDescription = null, tint = Color(0xFFDC2626), modifier = Modifier.size(14.dp))
        Spacer(modifier = Modifier.width(5.dp))
        Text("Safety Protocol Brief", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF991B1B))
      }
    }
  }
}

@Composable
private fun QuickPromptsBar(
  prompts: List<String>,
  onSelectPrompt: (String) -> Unit
) {
  LazyRow(
    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
    horizontalArrangement = Arrangement.spacedBy(8.dp)
  ) {
    items(prompts) { prompt ->
      Box(
        modifier = Modifier
          .clip(RoundedCornerShape(16.dp))
          .background(Color.White)
          .border(1.dp, BorderLight, RoundedCornerShape(16.dp))
          .clickable { onSelectPrompt(prompt) }
          .padding(horizontal = 12.dp, vertical = 6.dp)
      ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(
            imageVector = Icons.Default.TipsAndUpdates,
            contentDescription = null,
            tint = Teal500,
            modifier = Modifier.size(14.dp)
          )
          Spacer(modifier = Modifier.width(4.dp))
          Text(
            text = prompt,
            style = MaterialTheme.typography.bodySmall.copy(
              fontSize = 11.sp,
              fontWeight = FontWeight.Medium,
              color = Navy900
            )
          )
        }
      }
    }
  }
}

@Composable
private fun TutorMessageItem(
  message: TutorChatMessage,
  onFollowUpClick: (String) -> Unit
) {
  val timeFormat = remember { SimpleDateFormat("h:mm a", Locale.getDefault()) }
  val formattedTime = remember(message.timestamp) { timeFormat.format(Date(message.timestamp)) }

  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = if (message.isUser) Arrangement.End else Arrangement.Start
  ) {
    if (!message.isUser) {
      Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
          .size(34.dp)
          .clip(CircleShape)
          .background(Navy900)
      ) {
        Icon(
          imageVector = Icons.Default.School,
          contentDescription = "Tutor Avatar",
          tint = Teal500,
          modifier = Modifier.size(18.dp)
        )
      }
      Spacer(modifier = Modifier.width(8.dp))
    }

    Column(
      modifier = Modifier.fillMaxWidth(if (message.isUser) 0.82f else 0.88f),
      horizontalAlignment = if (message.isUser) Alignment.End else Alignment.Start
    ) {
      Surface(
        color = if (message.isUser) Navy900 else Color.White,
        shape = RoundedCornerShape(
          topStart = 16.dp,
          topEnd = 16.dp,
          bottomStart = if (message.isUser) 16.dp else 4.dp,
          bottomEnd = if (message.isUser) 4.dp else 16.dp
        ),
        shadowElevation = if (message.isUser) 1.dp else 2.dp,
        border = androidx.compose.foundation.BorderStroke(
          1.dp,
          if (message.isUser) Navy900 else BorderLight
        )
      ) {
        Column(modifier = Modifier.padding(14.dp)) {
          Text(
            text = message.text,
            style = MaterialTheme.typography.bodyMedium.copy(
              color = if (message.isUser) Color.White else Navy900,
              lineHeight = 22.sp,
              fontSize = 14.sp
            )
          )

          if (message.isStreaming) {
            Spacer(modifier = Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
              CircularProgressIndicator(
                modifier = Modifier.size(14.dp),
                strokeWidth = 2.dp,
                color = Teal500
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text(
                text = "Reasoning with Gemini...",
                style = MaterialTheme.typography.bodySmall.copy(
                  fontSize = 10.sp,
                  color = Color(0xFF64748B)
                )
              )
            }
          }
        }
      }

      // Timestamp
      Text(
        text = formattedTime,
        style = MaterialTheme.typography.bodySmall.copy(
          fontSize = 10.sp,
          color = Color(0xFF94A3B8)
        ),
        modifier = Modifier.padding(top = 4.dp, start = 4.dp, end = 4.dp)
      )

      // Socratic Follow-up Prompt Chips
      if (!message.isUser && message.suggestedQuestions.isNotEmpty()) {
        Spacer(modifier = Modifier.height(6.dp))
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
          message.suggestedQuestions.forEach { followUp ->
            Box(
              modifier = Modifier
                .clip(RoundedCornerShape(12.dp))
                .background(Color(0xFFE0F2FE))
                .border(1.dp, Color(0xFFBAE6FD), RoundedCornerShape(12.dp))
                .clickable { onFollowUpClick(followUp) }
                .padding(horizontal = 10.dp, vertical = 6.dp)
            ) {
              Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                  imageVector = Icons.Default.Psychology,
                  contentDescription = null,
                  tint = Color(0xFF0369A1),
                  modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                  text = followUp,
                  style = MaterialTheme.typography.bodySmall.copy(
                    color = Color(0xFF0369A1),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium
                  )
                )
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun LoadingAssistantBubble() {
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.Start
  ) {
    Box(
      contentAlignment = Alignment.Center,
      modifier = Modifier
        .size(34.dp)
        .clip(CircleShape)
        .background(Navy900)
    ) {
      Icon(
        imageVector = Icons.Default.School,
        contentDescription = null,
        tint = Teal500,
        modifier = Modifier.size(18.dp)
      )
    }
    Spacer(modifier = Modifier.width(8.dp))

    Surface(
      color = Color.White,
      shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp, bottomEnd = 16.dp, bottomStart = 4.dp),
      shadowElevation = 2.dp,
      border = androidx.compose.foundation.BorderStroke(1.dp, BorderLight)
    ) {
      Row(
        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
      ) {
        CircularProgressIndicator(
          modifier = Modifier.size(16.dp),
          strokeWidth = 2.dp,
          color = Teal500
        )
        Spacer(modifier = Modifier.width(10.dp))
        Text(
          text = "Formulating Socratic question...",
          style = MaterialTheme.typography.bodySmall.copy(
            color = Color(0xFF64748B),
            fontSize = 12.sp
          )
        )
      }
    }
  }
}

@Composable
private fun ErrorBanner(
  errorMessage: String,
  onDismiss: () -> Unit,
  onRetry: () -> Unit
) {
  Card(
    colors = CardDefaults.cardColors(containerColor = Color(0xFFFEF2F2)),
    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFFECACA)),
    shape = RoundedCornerShape(8.dp),
    modifier = Modifier
      .fillMaxWidth()
      .padding(horizontal = 16.dp, vertical = 6.dp)
  ) {
    Row(
      modifier = Modifier.padding(12.dp),
      verticalAlignment = Alignment.CenterVertically
    ) {
      Icon(
        imageVector = Icons.Default.Warning,
        contentDescription = "Error",
        tint = Color(0xFFDC2626),
        modifier = Modifier.size(20.dp)
      )
      Spacer(modifier = Modifier.width(10.dp))
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = errorMessage,
          style = MaterialTheme.typography.bodySmall.copy(
            color = Color(0xFF991B1B),
            fontSize = 12.sp
          )
        )
      }
      IconButton(onClick = onRetry) {
        Icon(
          imageVector = Icons.Default.Refresh,
          contentDescription = "Retry",
          tint = Color(0xFFDC2626),
          modifier = Modifier.size(20.dp)
        )
      }
      IconButton(onClick = onDismiss) {
        Icon(
          imageVector = Icons.Default.Close,
          contentDescription = "Dismiss",
          tint = Color(0xFF64748B),
          modifier = Modifier.size(20.dp)
        )
      }
    }
  }
}

@Composable
private fun TutorInputDock(
  inputText: String,
  isLoading: Boolean,
  onInputChanged: (String) -> Unit,
  onSendMessage: () -> Unit
) {
  Surface(
    color = Color.White,
    shadowElevation = 8.dp,
    border = androidx.compose.foundation.BorderStroke(1.dp, BorderLight),
    modifier = Modifier
      .fillMaxWidth()
      .navigationBarsPadding()
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 12.dp, vertical = 8.dp),
      verticalAlignment = Alignment.CenterVertically
    ) {
      OutlinedTextField(
        value = inputText,
        onValueChange = onInputChanged,
        placeholder = {
          Text(
            text = "Ask about hypotheses, variables, or safety protocols...",
            fontSize = 13.sp,
            color = Color(0xFF94A3B8)
          )
        },
        maxLines = 4,
        shape = RoundedCornerShape(24.dp),
        colors = OutlinedTextFieldDefaults.colors(
          focusedBorderColor = Teal500,
          unfocusedBorderColor = BorderLight,
          cursorColor = Teal500
        ),
        modifier = Modifier
          .weight(1f)
          .testTag("tutor_input_field")
      )

      Spacer(modifier = Modifier.width(8.dp))

      val canSend = inputText.isNotBlank() && !isLoading
      IconButton(
        onClick = onSendMessage,
        enabled = canSend,
        modifier = Modifier
          .size(48.dp)
          .clip(CircleShape)
          .background(if (canSend) Navy900 else Color(0xFFE2E8F0))
          .testTag("tutor_send_button")
      ) {
        if (isLoading) {
          CircularProgressIndicator(
            modifier = Modifier.size(18.dp),
            strokeWidth = 2.dp,
            color = Color.White
          )
        } else {
          Icon(
            imageVector = Icons.AutoMirrored.Filled.Send,
            contentDescription = "Send Message",
            tint = if (canSend) Teal500 else Color(0xFF94A3B8),
            modifier = Modifier.size(20.dp)
          )
        }
      }
    }
  }
}

@Composable
private fun EditExperimentContextDialog(
  initialTitle: String,
  initialObservation: String,
  onDismiss: () -> Unit,
  onConfirm: (String, String) -> Unit
) {
  var title by remember { mutableStateOf(initialTitle) }
  var observation by remember { mutableStateOf(initialObservation) }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = {
      Text(
        text = "Experiment Inquiry Context",
        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = Navy900)
      )
    },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
          text = "Specify the experiment and current observations to tailor Dr. Scientia's Socratic questions.",
          style = MaterialTheme.typography.bodySmall.copy(color = Color(0xFF64748B))
        )

        OutlinedTextField(
          value = title,
          onValueChange = { title = it },
          label = { Text("Experiment Title") },
          singleLine = true,
          modifier = Modifier
            .fillMaxWidth()
            .testTag("dialog_experiment_title_input")
        )

        OutlinedTextField(
          value = observation,
          onValueChange = { observation = it },
          label = { Text("Current Observations / State") },
          maxLines = 3,
          modifier = Modifier
            .fillMaxWidth()
            .testTag("dialog_observation_input")
        )
      }
    },
    confirmButton = {
      Button(
        onClick = { onConfirm(title, observation) },
        colors = ButtonDefaults.buttonColors(containerColor = Navy900),
        modifier = Modifier.testTag("dialog_save_context_button")
      ) {
        Text("Update Context", color = Color.White)
      }
    },
    dismissButton = {
        TextButton(onClick = onDismiss) {
          Text("Cancel", color = Color(0xFF64748B))
        }
      }
    )
  }

@Composable
private fun HypothesisEvaluatorDialog(
  experimentTitle: String,
  onDismiss: () -> Unit,
  onSubmitHypothesis: (String) -> Unit
) {
  var hypothesisText by remember { mutableStateOf("") }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = {
      Text(
        text = "Test Your Hypothesis",
        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = Navy900)
      )
    },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
          text = "Write a hypothesis for $experimentTitle (e.g., \"If I increase NaOH concentration, then the equivalence volume decreases because fewer milliliters supply the same moles of OH⁻\").",
          style = MaterialTheme.typography.bodySmall.copy(color = Color(0xFF64748B))
        )
        OutlinedTextField(
          value = hypothesisText,
          onValueChange = { hypothesisText = it },
          label = { Text("Your Hypothesis") },
          placeholder = { Text("If ..., then ..., because ...") },
          minLines = 3,
          maxLines = 5,
          modifier = Modifier
            .fillMaxWidth()
            .testTag("hypothesis_dialog_input")
        )
      }
    },
    confirmButton = {
      Button(
        onClick = { onSubmitHypothesis(hypothesisText) },
        enabled = hypothesisText.isNotBlank(),
        colors = ButtonDefaults.buttonColors(containerColor = Navy900),
        modifier = Modifier.testTag("hypothesis_dialog_submit")
      ) {
        Text("Evaluate Live", color = Color.White)
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) {
        Text("Cancel", color = Color(0xFF64748B))
      }
    }
  )
}
