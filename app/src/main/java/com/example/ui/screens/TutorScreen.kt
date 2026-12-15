package com.example.ui.screens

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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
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
import com.example.engine.OfflineTutor
import com.example.engine.TutorResponse
import com.example.ui.theme.BorderLight
import com.example.ui.theme.Navy800
import com.example.ui.theme.Navy900
import com.example.ui.theme.Teal500

data class ChatMessage(
  val isUser: Boolean,
  val text: String,
  val mechanismTitle: String? = null,
  val mechanismSteps: List<String> = emptyList(),
  val followUpPrompt: String? = null
)

@Composable
fun TutorChat(
  initialQuery: String? = null,
  experimentTitle: String? = null,
  currentObservation: String? = null,
  onNavigateBack: (() -> Unit)? = null
) {
  com.example.ui.screens.tutor.TutorChat(
    initialQuery = initialQuery,
    experimentTitle = experimentTitle,
    currentObservation = currentObservation,
    onNavigateBack = onNavigateBack
  )
}

@Composable
fun TutorScreen(
  initialQuery: String? = null
) {
  com.example.ui.screens.tutor.TutorChat(
    initialQuery = initialQuery
  )
}

@Composable
private fun LegacyTutorScreenUnused(
  initialQuery: String? = null
) {
  var isSocraticMode by remember { mutableStateOf(true) }
  var messageInput by remember { mutableStateOf("") }
  val listState = rememberLazyListState()

  val messages = remember {
    mutableStateListOf(
      ChatMessage(
        isUser = false,
        text = "Welcome to the Scientia Socratic Tutor! I'm here to guide your scientific inquiry across all 49 experiments, reaction kinetics, and mechanism pathways. What are you investigating today?",
        followUpPrompt = "Ask me to explain any titration curve, precipitation equilibrium, or redox reaction!"
      )
    )
  }

  fun sendMessage(query: String) {
    if (query.isBlank()) return
    messages.add(ChatMessage(isUser = true, text = query))

    val response: TutorResponse = OfflineTutor.getTutorAdvice(
      query = query,
      experimentTitle = "Virtual Lab Simulation",
      activeReaction = null,
      currentPh = 7.0,
      currentTemp = 25.0,
      isSocraticMode = isSocraticMode
    )

    messages.add(
      ChatMessage(
        isUser = false,
        text = response.reply,
        mechanismTitle = response.mechanismTitle,
        mechanismSteps = response.mechanismSteps,
        followUpPrompt = response.followUpPrompt
      )
    )
    messageInput = ""
  }

  LaunchedEffect(initialQuery) {
    if (!initialQuery.isNullOrBlank()) {
      sendMessage(initialQuery)
    }
  }

  Column(
    modifier = Modifier
      .fillMaxSize()
      .background(Color(0xFFF8FAFC))
      .testTag("tutor_screen")
  ) {
    // Header & Mode Toggle
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .background(Color.White)
        .border(androidx.compose.foundation.BorderStroke(1.dp, BorderLight))
        .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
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
            modifier = Modifier.size(24.dp)
          )
          Spacer(modifier = Modifier.width(8.dp))
          Column {
            Text(
              text = "SCIENTIA AI TUTOR",
              style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = Navy900)
            )
            Text(
              text = "Pedagogical Socratic & Mechanistic Engine",
              style = MaterialTheme.typography.bodySmall.copy(color = Color(0xFF64748B), fontSize = 11.sp)
            )
          }
        }

        // Socratic vs Direct Mode switch
        Row(
          modifier = Modifier
            .background(Color(0xFFF1F5F9), RoundedCornerShape(20.dp))
            .border(1.dp, BorderLight, RoundedCornerShape(20.dp))
            .padding(2.dp)
        ) {
          Box(
            modifier = Modifier
              .clip(RoundedCornerShape(18.dp))
              .background(if (isSocraticMode) Navy900 else Color.Transparent)
              .clickable { isSocraticMode = true }
              .padding(horizontal = 10.dp, vertical = 4.dp)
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
              .clickable { isSocraticMode = false }
              .padding(horizontal = 10.dp, vertical = 4.dp)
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

      Spacer(modifier = Modifier.height(10.dp))

      // Starter Prompt Chips
      LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        item {
          PromptChip("Explain equivalence point pH") { sendMessage("Explain equivalence point pH") }
        }
        item {
          PromptChip("KMnO4 redox mechanism") { sendMessage("KMnO4 redox electron transfer") }
        }
        item {
          PromptChip("Why did PbI2 precipitate?") { sendMessage("Explain precipitation and Ksp") }
        }
        item {
          PromptChip("Buffer Henderson-Hasselbalch") { sendMessage("How does buffer resistance work?") }
        }
      }
    }

    // Message History
    LazyColumn(
      state = listState,
      modifier = Modifier
        .weight(1f)
        .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
      items(messages) { msg ->
        MessageBubble(msg = msg, onFollowUpClick = { sendMessage(it) })
        Spacer(modifier = Modifier.height(12.dp))
      }
    }

    // Bottom Input Bar
    Surface(
      color = Color.White,
      shadowElevation = 4.dp,
      border = androidx.compose.foundation.BorderStroke(1.dp, BorderLight),
      modifier = Modifier.fillMaxWidth()
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
      ) {
        OutlinedTextField(
          value = messageInput,
          onValueChange = { messageInput = it },
          placeholder = { Text("Ask about stoichiometry, mechanisms, or safety...", fontSize = 13.sp) },
          singleLine = true,
          shape = RoundedCornerShape(24.dp),
          modifier = Modifier
            .weight(1f)
            .testTag("tutor_input_field")
        )

        Spacer(modifier = Modifier.width(8.dp))

        IconButton(
          onClick = { sendMessage(messageInput) },
          modifier = Modifier
            .size(44.dp)
            .clip(CircleShape)
            .background(Navy900)
            .testTag("tutor_send_button")
        ) {
          Icon(
            imageVector = Icons.AutoMirrored.Filled.Send,
            contentDescription = "Send",
            tint = Teal500,
            modifier = Modifier.size(18.dp)
          )
        }
      }
    }
  }
}

@Composable
private fun PromptChip(text: String, onClick: () -> Unit) {
  Box(
    modifier = Modifier
      .clip(RoundedCornerShape(16.dp))
      .background(Color(0xFFE6ECF5))
      .clickable { onClick() }
      .padding(horizontal = 10.dp, vertical = 4.dp)
  ) {
    Text(
      text = text,
      style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium, color = Navy900, fontSize = 11.sp)
    )
  }
}

@Composable
private fun MessageBubble(
  msg: ChatMessage,
  onFollowUpClick: (String) -> Unit
) {
  Row(
    horizontalArrangement = if (msg.isUser) Arrangement.End else Arrangement.Start,
    modifier = Modifier.fillMaxWidth()
  ) {
    if (!msg.isUser) {
      Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
          .size(32.dp)
          .clip(CircleShape)
          .background(Teal500)
      ) {
        Icon(imageVector = Icons.Default.School, contentDescription = null, tint = Navy900, modifier = Modifier.size(18.dp))
      }
      Spacer(modifier = Modifier.width(8.dp))
    }

    Column(
      horizontalAlignment = if (msg.isUser) Alignment.End else Alignment.Start,
      modifier = Modifier.width(320.dp)
    ) {
      Box(
        modifier = Modifier
          .clip(
            RoundedCornerShape(
              topStart = 16.dp,
              topEnd = 16.dp,
              bottomStart = if (msg.isUser) 16.dp else 4.dp,
              bottomEnd = if (msg.isUser) 4.dp else 16.dp
            )
          )
          .background(if (msg.isUser) Navy900 else Color.White)
          .border(1.dp, if (msg.isUser) Navy900 else BorderLight, RoundedCornerShape(16.dp))
          .padding(14.dp)
      ) {
        Column {
          Text(
            text = msg.text,
            style = MaterialTheme.typography.bodyMedium.copy(
              color = if (msg.isUser) Color.White else Navy900,
              lineHeight = 20.sp
            )
          )

          // Mechanism Breakdown Box if present
          if (msg.mechanismTitle != null && msg.mechanismSteps.isNotEmpty()) {
            Spacer(modifier = Modifier.height(10.dp))
            Card(
              colors = CardDefaults.cardColors(containerColor = Color(0xFFF8FAFC)),
              shape = RoundedCornerShape(8.dp),
              modifier = Modifier.fillMaxWidth()
            ) {
              Column(modifier = Modifier.padding(10.dp)) {
                Text(
                  text = msg.mechanismTitle.uppercase(),
                  style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF0F766E),
                    letterSpacing = 0.5.sp
                  )
                )
                Spacer(modifier = Modifier.height(6.dp))
                msg.mechanismSteps.forEach { step ->
                  Text(
                    text = step,
                    style = MaterialTheme.typography.bodySmall.copy(
                      fontFamily = FontFamily.Monospace,
                      color = Color(0xFF1E293B),
                      fontSize = 11.sp,
                      lineHeight = 16.sp
                    )
                  )
                  Spacer(modifier = Modifier.height(2.dp))
                }
              }
            }
          }
        }
      }

      // Socratic Follow-up Prompt Chip
      if (msg.followUpPrompt != null) {
        Spacer(modifier = Modifier.height(6.dp))
        Box(
          modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0xFFE0F2FE))
            .clickable { onFollowUpClick(msg.followUpPrompt) }
            .padding(horizontal = 10.dp, vertical = 6.dp)
        ) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(imageVector = Icons.Default.Psychology, contentDescription = null, tint = Color(0xFF0369A1), modifier = Modifier.size(14.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text(
              text = msg.followUpPrompt,
              style = MaterialTheme.typography.bodySmall.copy(color = Color(0xFF0369A1), fontSize = 11.sp, fontWeight = FontWeight.Medium)
            )
          }
        }
      }
    }
  }
}
