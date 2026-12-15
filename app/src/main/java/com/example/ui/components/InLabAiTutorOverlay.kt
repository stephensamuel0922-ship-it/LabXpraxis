package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.TipsAndUpdates
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.screens.tutor.LabSimulationContext
import com.example.ui.screens.tutor.TutorChatMessage
import com.example.ui.screens.tutor.TutorChatViewModel
import com.example.ui.theme.BorderLight
import com.example.ui.theme.Navy800
import com.example.ui.theme.Navy900
import com.example.ui.theme.Teal500
import java.util.Locale

/**
 * Floating action button allowing users to open Dr. Scientia AI Tutor
 * directly inside any active simulation without losing bench state.
 */
@Composable
fun InLabAiTutorFab(
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  hasActiveReaction: Boolean = false
) {
  ExtendedFloatingActionButton(
    onClick = onClick,
    containerColor = Navy900,
    contentColor = Teal500,
    shape = RoundedCornerShape(16.dp),
    modifier = modifier
      .minimumInteractiveComponentSize()
      .testTag("in_lab_tutor_fab"),
    icon = {
      Icon(
        imageVector = Icons.Default.AutoAwesome,
        contentDescription = "Ask In-Lab AI Tutor",
        tint = Teal500
      )
    },
    text = {
      Text(
        text = if (hasActiveReaction) "Explain Reaction" else "Ask AI Tutor",
        fontWeight = FontWeight.Bold,
        color = Color.White,
        fontSize = 13.sp
      )
    }
  )
}

/**
 * In-Lab Contextual AI Tutor Modal powered by Firebase AI SDK (Gemini).
 * Displays live bench telemetry and streams context-aware Socratic or Direct explanations
 * right over the active simulation workspace.
 */
@Composable
fun InLabAiTutorModal(
  viewModel: TutorChatViewModel,
  simulationContext: LabSimulationContext,
  initialQuery: String? = null,
  onConsumeInitialQuery: () -> Unit = {},
  onLogInsightToNotes: ((String) -> Unit)? = null,
  onDismiss: () -> Unit
) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  var inputText by remember { mutableStateOf("") }
  val listState = rememberLazyListState()

  LaunchedEffect(simulationContext) {
    viewModel.updateSimulationContext(simulationContext)
  }

  LaunchedEffect(initialQuery) {
    if (!initialQuery.isNullOrBlank()) {
      viewModel.sendMessage(initialQuery)
      onConsumeInitialQuery()
    }
  }

  LaunchedEffect(uiState.messages.size, uiState.isStreaming) {
    if (uiState.messages.isNotEmpty()) {
      listState.animateScrollToItem(uiState.messages.size - 1)
    }
  }

  Dialog(
    onDismissRequest = onDismiss,
    properties = DialogProperties(
      usePlatformDefaultWidth = false,
      decorFitsSystemWindows = false
    )
  ) {
    Surface(
      shape = RoundedCornerShape(20.dp),
      color = Color(0xFFF8FAFC),
      border = BorderStroke(1.dp, Color(0xFFCBD5E1)),
      shadowElevation = 16.dp,
      modifier = Modifier
        .fillMaxWidth(0.96f)
        .fillMaxHeight(0.88f)
        .imePadding()
        .testTag("in_lab_ai_tutor_modal")
    ) {
      Column(modifier = Modifier.fillMaxSize()) {
        // 1. Branded Header
        InLabTutorHeader(
          isSocraticMode = uiState.isSocraticMode,
          onToggleMode = { viewModel.toggleSocraticMode(it) },
          onResetThread = { viewModel.resetSession() },
          onDismiss = onDismiss
        )

        // 2. Live Simulation Telemetry Ribbon
        LiveTelemetryRibbon(
          context = uiState.simulationContext,
          onExplainPrinciples = { viewModel.explainCurrentPrinciples() }
        )

        // 3. Context-Aware Quick Help Prompts
        LazyRow(
          contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
          horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          items(uiState.quickPrompts) { prompt ->
            Surface(
              onClick = { viewModel.sendMessage(prompt) },
              shape = RoundedCornerShape(16.dp),
              color = Color.White,
              border = BorderStroke(1.dp, Color(0xFFCBD5E1))
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
              ) {
                Icon(
                  imageVector = Icons.Default.TipsAndUpdates,
                  contentDescription = null,
                  tint = Teal500,
                  modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(5.dp))
                Text(
                  text = prompt,
                  style = MaterialTheme.typography.labelSmall.copy(
                    color = Navy900,
                    fontWeight = FontWeight.Medium,
                    fontSize = 11.sp
                  )
                )
              }
            }
          }
        }

        // 4. Transparent Error Banner
        AnimatedVisibility(
          visible = uiState.errorMessage != null,
          enter = fadeIn(),
          exit = fadeOut()
        ) {
          uiState.errorMessage?.let { error ->
            InLabTutorErrorBanner(
              errorMessage = error,
              onRetry = { viewModel.retryLastMessage() },
              onDismiss = { viewModel.clearError() }
            )
          }
        }

        // 5. Chat Messages List
        LazyColumn(
          state = listState,
          modifier = Modifier
            .weight(1f)
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 4.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
          items(items = uiState.messages, key = { it.id }) { msg ->
            InLabMessageCard(
              message = msg,
              onFollowUpClick = { viewModel.sendMessage(it) },
              onSaveToNotes = onLogInsightToNotes
            )
          }

          if (uiState.isLoading) {
            item {
              InLabLoadingIndicator()
            }
          }
        }

        // 6. Input Dock
        Surface(
          color = Color.White,
          shadowElevation = 6.dp,
          border = BorderStroke(1.dp, BorderLight),
          modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 12.dp, vertical = 8.dp)
          ) {
            OutlinedTextField(
              value = inputText,
              onValueChange = { inputText = it },
              placeholder = {
                Text(
                  text = "Ask about this simulation...",
                  fontSize = 13.sp,
                  color = Color(0xFF94A3B8)
                )
              },
              maxLines = 3,
              shape = RoundedCornerShape(22.dp),
              colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Teal500,
                unfocusedBorderColor = BorderLight,
                cursorColor = Teal500
              ),
              modifier = Modifier
                .weight(1f)
                .testTag("in_lab_tutor_input")
            )

            Spacer(modifier = Modifier.width(8.dp))

            val canSend = inputText.isNotBlank() && !uiState.isLoading && !uiState.isStreaming
            IconButton(
              onClick = {
                if (canSend) {
                  viewModel.sendMessage(inputText)
                  inputText = ""
                }
              },
              enabled = canSend,
              modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .background(if (canSend) Navy900 else Color(0xFFE2E8F0))
                .testTag("in_lab_tutor_send")
            ) {
              if (uiState.isLoading || uiState.isStreaming) {
                CircularProgressIndicator(
                  modifier = Modifier.size(18.dp),
                  strokeWidth = 2.dp,
                  color = Teal500
                )
              } else {
                Icon(
                  imageVector = Icons.AutoMirrored.Filled.Send,
                  contentDescription = "Send Question",
                  tint = if (canSend) Teal500 else Color(0xFF94A3B8),
                  modifier = Modifier.size(20.dp)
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
private fun InLabTutorHeader(
  isSocraticMode: Boolean,
  onToggleMode: (Boolean) -> Unit,
  onResetThread: () -> Unit,
  onDismiss: () -> Unit
) {
  Box(
    modifier = Modifier
      .fillMaxWidth()
      .background(Brush.horizontalGradient(listOf(Navy900, Navy800)))
      .padding(horizontal = 14.dp, vertical = 10.dp)
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
      modifier = Modifier.fillMaxWidth()
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.weight(1f)
      ) {
        Box(
          contentAlignment = Alignment.Center,
          modifier = Modifier
            .size(34.dp)
            .clip(CircleShape)
            .background(Teal500)
        ) {
          Icon(
            imageVector = Icons.Default.AutoAwesome,
            contentDescription = null,
            tint = Navy900,
            modifier = Modifier.size(18.dp)
          )
        }
        Spacer(modifier = Modifier.width(8.dp))
        Column {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
              text = "Dr. Scientia",
              style = MaterialTheme.typography.titleSmall.copy(
                fontWeight = FontWeight.Bold,
                color = Color.White,
                fontSize = 15.sp
              )
            )
            Spacer(modifier = Modifier.width(6.dp))
            Box(
              modifier = Modifier
                .clip(RoundedCornerShape(4.dp))
                .background(Teal500.copy(alpha = 0.25f))
                .padding(horizontal = 5.dp, vertical = 1.dp)
            ) {
              Text(
                text = "Gemini AI",
                style = MaterialTheme.typography.labelSmall.copy(
                  color = Teal500,
                  fontWeight = FontWeight.Bold,
                  fontSize = 9.sp
                )
              )
            }
          }
          Text(
            text = if (isSocraticMode) "Socratic Mode • Guided Discovery" else "Direct Mode • Principles & Laws",
            style = MaterialTheme.typography.bodySmall.copy(
              color = Color(0xFFCBD5E1),
              fontSize = 10.sp
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
          )
        }
      }

      Row(verticalAlignment = Alignment.CenterVertically) {
        // Socratic / Direct Toggle Pill
        Row(
          modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .background(Color.White.copy(alpha = 0.12f))
            .padding(2.dp)
        ) {
          Box(
            modifier = Modifier
              .clip(RoundedCornerShape(14.dp))
              .background(if (isSocraticMode) Teal500 else Color.Transparent)
              .clickable { onToggleMode(true) }
              .padding(horizontal = 8.dp, vertical = 5.dp)
              .testTag("in_lab_socratic_toggle")
          ) {
            Text(
              text = "Socratic",
              fontSize = 10.sp,
              fontWeight = FontWeight.Bold,
              color = if (isSocraticMode) Navy900 else Color.White
            )
          }
          Box(
            modifier = Modifier
              .clip(RoundedCornerShape(14.dp))
              .background(if (!isSocraticMode) Teal500 else Color.Transparent)
              .clickable { onToggleMode(false) }
              .padding(horizontal = 8.dp, vertical = 5.dp)
              .testTag("in_lab_direct_toggle")
          ) {
            Text(
              text = "Direct",
              fontSize = 10.sp,
              fontWeight = FontWeight.Bold,
              color = if (!isSocraticMode) Navy900 else Color.White
            )
          }
        }

        IconButton(
          onClick = onResetThread,
          modifier = Modifier
            .minimumInteractiveComponentSize()
            .testTag("in_lab_tutor_reset")
        ) {
          Icon(
            imageVector = Icons.Default.RestartAlt,
            contentDescription = "New Inquiry",
            tint = Color(0xFFCBD5E1),
            modifier = Modifier.size(18.dp)
          )
        }

        IconButton(
          onClick = onDismiss,
          modifier = Modifier
            .minimumInteractiveComponentSize()
            .testTag("in_lab_tutor_close")
        ) {
          Icon(
            imageVector = Icons.Default.Close,
            contentDescription = "Return to Simulation",
            tint = Color.White,
            modifier = Modifier.size(20.dp)
          )
        }
      }
    }
  }
}

@Composable
private fun LiveTelemetryRibbon(
  context: LabSimulationContext,
  onExplainPrinciples: () -> Unit
) {
  Surface(
    color = Color(0xFFEFF6FF),
    border = BorderStroke(1.dp, Color(0xFFBFDBFE)),
    modifier = Modifier
      .fillMaxWidth()
      .testTag("in_lab_live_telemetry_ribbon")
  ) {
    Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier.fillMaxWidth()
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          modifier = Modifier.weight(1f)
        ) {
          Icon(
            imageVector = Icons.Default.Science,
            contentDescription = null,
            tint = Color(0xFF0284C7),
            modifier = Modifier.size(15.dp)
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            text = context.experimentTitle,
            style = MaterialTheme.typography.labelSmall.copy(
              fontWeight = FontWeight.Bold,
              color = Navy900,
              fontSize = 11.5.sp
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
          )
        }

        Surface(
          onClick = onExplainPrinciples,
          shape = RoundedCornerShape(8.dp),
          color = Color(0xFF0F766E),
          modifier = Modifier.testTag("in_lab_explain_principle_chip")
        ) {
          Text(
            text = "Explain Science",
            color = Color.White,
            fontWeight = FontWeight.Bold,
            fontSize = 10.sp,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
          )
        }
      }

      Spacer(modifier = Modifier.height(6.dp))

      Row(
        modifier = Modifier
          .fillMaxWidth()
          .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
      ) {
        context.ph?.let { ph ->
          TelemetryPill("pH ${String.format(Locale.US, "%.2f", ph)}", Color(0xFF0284C7))
        }
        context.temperatureCelsius?.let { temp ->
          TelemetryPill("${String.format(Locale.US, "%.1f", temp)}°C", Color(0xFFDC2626))
        }
        context.volumeMl?.let { vol ->
          if (vol > 0.0) {
            TelemetryPill("${String.format(Locale.US, "%.1f", vol)} mL", Color(0xFF0D9488))
          }
        }
        context.activeReactionName?.let { rxn ->
          TelemetryPill("Reaction: $rxn", Color(0xFF15803D))
        }
        if (context.reagentsInVessel.isNotEmpty()) {
          TelemetryPill("Vessel: ${context.reagentsInVessel.joinToString(" + ")}", Navy900)
        }
        context.extraTelemetry.forEach { (k, v) ->
          TelemetryPill("$k: $v", Color(0xFF4338CA))
        }
      }
    }
  }
}

@Composable
private fun TelemetryPill(label: String, accentColor: Color) {
  Box(
    modifier = Modifier
      .clip(RoundedCornerShape(6.dp))
      .background(Color.White)
      .border(1.dp, accentColor.copy(alpha = 0.35f), RoundedCornerShape(6.dp))
      .padding(horizontal = 7.dp, vertical = 3.dp)
  ) {
    Text(
      text = label,
      style = MaterialTheme.typography.labelSmall.copy(
        fontFamily = FontFamily.Monospace,
        fontWeight = FontWeight.SemiBold,
        color = accentColor,
        fontSize = 10.sp
      )
    )
  }
}

@Composable
private fun InLabMessageCard(
  message: TutorChatMessage,
  onFollowUpClick: (String) -> Unit,
  onSaveToNotes: ((String) -> Unit)?
) {
  var savedToNotes by remember(message.id) { mutableStateOf(false) }

  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = if (message.isUser) Arrangement.End else Arrangement.Start
  ) {
    if (!message.isUser) {
      Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
          .size(30.dp)
          .clip(CircleShape)
          .background(Navy900)
      ) {
        Icon(
          imageVector = Icons.Default.School,
          contentDescription = "Dr. Scientia",
          tint = Teal500,
          modifier = Modifier.size(16.dp)
        )
      }
      Spacer(modifier = Modifier.width(6.dp))
    }

    Column(
      modifier = Modifier.fillMaxWidth(if (message.isUser) 0.84f else 0.90f),
      horizontalAlignment = if (message.isUser) Alignment.End else Alignment.Start
    ) {
      Surface(
        color = if (message.isUser) Navy900 else Color.White,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, if (message.isUser) Navy900 else BorderLight),
        shadowElevation = 1.dp
      ) {
        Column(modifier = Modifier.padding(12.dp)) {
          Text(
            text = message.text,
            style = MaterialTheme.typography.bodyMedium.copy(
              color = if (message.isUser) Color.White else Navy900,
              lineHeight = 20.sp,
              fontSize = 13.5.sp
            )
          )

          if (message.isStreaming) {
            Spacer(modifier = Modifier.height(6.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
              CircularProgressIndicator(
                modifier = Modifier.size(12.dp),
                strokeWidth = 2.dp,
                color = Teal500
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text(
                text = "Analyzing live simulation with Gemini...",
                fontSize = 10.sp,
                color = Color(0xFF64748B)
              )
            }
          }

          if (!message.isUser && !message.isStreaming && onSaveToNotes != null && message.text.length > 40) {
            Spacer(modifier = Modifier.height(8.dp))
            Surface(
              onClick = {
                if (!savedToNotes) {
                  savedToNotes = true
                  onSaveToNotes("AI Tutor Insight: ${message.text.take(180).replace("\n", " ")}")
                }
              },
              shape = RoundedCornerShape(6.dp),
              color = if (savedToNotes) Color(0xFFDCFCE7) else Color(0xFFF1F5F9)
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
              ) {
                Icon(
                  imageVector = Icons.Default.BookmarkAdd,
                  contentDescription = null,
                  tint = if (savedToNotes) Color(0xFF15803D) else Color(0xFF475569),
                  modifier = Modifier.size(13.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                  text = if (savedToNotes) "Saved to Observation Log" else "Save to Lab Notes",
                  fontSize = 10.sp,
                  fontWeight = FontWeight.SemiBold,
                  color = if (savedToNotes) Color(0xFF15803D) else Color(0xFF475569)
                )
              }
            }
          }
        }
      }

      if (!message.isUser && message.suggestedQuestions.isNotEmpty()) {
        Spacer(modifier = Modifier.height(6.dp))
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
          message.suggestedQuestions.forEach { followUp ->
            Surface(
              onClick = { onFollowUpClick(followUp) },
              shape = RoundedCornerShape(10.dp),
              color = Color(0xFFE0F2FE),
              border = BorderStroke(1.dp, Color(0xFFBAE6FD))
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp)
              ) {
                Icon(
                  imageVector = Icons.Default.Psychology,
                  contentDescription = null,
                  tint = Color(0xFF0369A1),
                  modifier = Modifier.size(13.dp)
                )
                Spacer(modifier = Modifier.width(5.dp))
                Text(
                  text = followUp,
                  fontSize = 11.sp,
                  fontWeight = FontWeight.Medium,
                  color = Color(0xFF0369A1)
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
private fun InLabLoadingIndicator() {
  Row(
    verticalAlignment = Alignment.CenterVertically,
    modifier = Modifier.padding(vertical = 4.dp)
  ) {
    CircularProgressIndicator(
      modifier = Modifier.size(16.dp),
      strokeWidth = 2.dp,
      color = Teal500
    )
    Spacer(modifier = Modifier.width(8.dp))
    Text(
      text = "Dr. Scientia is inspecting live bench telemetry...",
      fontSize = 11.5.sp,
      color = Color(0xFF64748B)
    )
  }
}

@Composable
private fun InLabTutorErrorBanner(
  errorMessage: String,
  onRetry: () -> Unit,
  onDismiss: () -> Unit
) {
  Card(
    colors = CardDefaults.cardColors(containerColor = Color(0xFFFEF2F2)),
    border = BorderStroke(1.dp, Color(0xFFFECACA)),
    shape = RoundedCornerShape(8.dp),
    modifier = Modifier
      .fillMaxWidth()
      .padding(horizontal = 12.dp, vertical = 4.dp)
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      modifier = Modifier.padding(10.dp)
    ) {
      Icon(
        imageVector = Icons.Default.Warning,
        contentDescription = "AI Error",
        tint = Color(0xFFDC2626),
        modifier = Modifier.size(18.dp)
      )
      Spacer(modifier = Modifier.width(8.dp))
      Text(
        text = errorMessage,
        fontSize = 11.5.sp,
        color = Color(0xFF991B1B),
        modifier = Modifier.weight(1f)
      )
      IconButton(onClick = onRetry, modifier = Modifier.minimumInteractiveComponentSize()) {
        Icon(Icons.Default.Refresh, contentDescription = "Retry", tint = Color(0xFFDC2626))
      }
      IconButton(onClick = onDismiss, modifier = Modifier.minimumInteractiveComponentSize()) {
        Icon(Icons.Default.Close, contentDescription = "Dismiss", tint = Color(0xFF64748B))
      }
    }
  }
}
