package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Biotech
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Hub
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.ViewInAr
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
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
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.ExperimentsData
import com.example.data.remote.ResearchBrief
import com.example.engine.MatchItemKind
import com.example.ui.theme.BorderLight
import com.example.ui.theme.InkSlate500
import com.example.ui.theme.InkSlate600
import com.example.ui.theme.InkSlate800
import com.example.ui.theme.LineSlate200
import com.example.ui.theme.Navy900
import com.example.ui.theme.Teal500
import com.example.ui.viewmodel.CloudAccountViewModel
import com.example.ui.viewmodel.CloudUiState
import com.example.ui.viewmodel.DeepResearchViewModel
import com.example.ui.viewmodel.ResearchPhase
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ResearchAndMatchScreen(
  deepResearchViewModel: DeepResearchViewModel,
  cloudAccountViewModel: CloudAccountViewModel? = null,
  initialTabIndex: Int = 0,
  onNavigateBack: () -> Unit,
  onLaunchExperiment: (String) -> Unit,
  onOpenPractical: (String) -> Unit,
  onOpenLablockSims: () -> Unit,
  onOpenFreeLab: () -> Unit = {}
) {
  val uiState by deepResearchViewModel.uiState.collectAsStateWithLifecycle()
  val savedBriefsState: CloudUiState<List<ResearchBrief>>? = if (cloudAccountViewModel != null) {
    cloudAccountViewModel.researchBriefsState.collectAsStateWithLifecycle().value
  } else {
    null
  }

  var selectedTab by remember(initialTabIndex) { mutableIntStateOf(initialTabIndex) }
  var expandedBrief by remember { mutableStateOf<ResearchBrief?>(null) }

  Column(
    modifier = Modifier
      .fillMaxSize()
      .background(Color(0xFFF8FAFC))
      .testTag("research_and_match_screen")
  ) {
    // Header
    Row(
      verticalAlignment = Alignment.CenterVertically,
      modifier = Modifier
        .fillMaxWidth()
        .background(Navy900)
        .padding(horizontal = 8.dp, vertical = 10.dp)
    ) {
      IconButton(onClick = onNavigateBack) {
        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
      }
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = "Research & Semantic Match",
          color = Color.White,
          fontWeight = FontWeight.SemiBold,
          fontSize = 16.sp
        )
        Text(
          text = if (cloudAccountViewModel != null) {
            "Firebase AI Logic • Cloud Briefs & Cosine Matching"
          } else {
            "Firebase AI Logic • Local Briefs & Cosine Matching"
          },
          color = Teal500,
          fontSize = 11.sp
        )
      }
    }

    TabRow(
      selectedTabIndex = selectedTab,
      containerColor = Color.White,
      contentColor = Navy900
    ) {
      Tab(
        selected = selectedTab == 0,
        onClick = { selectedTab = 0 },
        text = { Text("Deep Research", fontWeight = FontWeight.SemiBold, fontSize = 13.sp) },
        icon = { Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp)) }
      )
      Tab(
        selected = selectedTab == 1,
        onClick = { selectedTab = 1 },
        text = { Text("Smart Search & Match", fontWeight = FontWeight.SemiBold, fontSize = 13.sp) },
        icon = { Icon(Icons.Default.Hub, contentDescription = null, modifier = Modifier.size(18.dp)) }
      )
    }

    if (selectedTab == 0) {
      val starterTopics = listOf(
        "Phenolphthalein equivalence curve in HCl + NaOH titration",
        "Plasmodium falciparum Giemsa stain ring morphology",
        "Arrhenius activation energy and temperature dependence",
        "Le Chatelier equilibrium shift in chromate-dichromate"
      )

      LazyColumn(
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier
          .fillMaxSize()
          .padding(16.dp)
      ) {
        item {
          Card(
            colors = CardDefaults.cardColors(containerColor = Color.White),
            border = BorderStroke(1.dp, LineSlate200),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth()
          ) {
            Column(
              verticalArrangement = Arrangement.spacedBy(10.dp),
              modifier = Modifier.padding(16.dp)
            ) {
              Text(
                text = "SCIENTIFIC RESEARCH SYNTHESIS",
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.8.sp,
                color = Color(0xFF0F766E)
              )
              Text(
                text = if (cloudAccountViewModel != null) {
                  "Generate structured mechanisms, methodology, findings, and lab safety briefs saved to your cloud workspace."
                } else {
                  "Generate structured mechanisms, methodology, findings, and lab safety briefs directly on your device."
                },
                fontSize = 13.sp,
                lineHeight = 19.sp,
                color = InkSlate600
              )
              OutlinedTextField(
                value = uiState.researchQuery,
                onValueChange = { deepResearchViewModel.updateResearchQuery(it) },
                placeholder = { Text("Enter a scientific mechanism, reagent, or lab question...", fontSize = 13.sp) },
                minLines = 2,
                maxLines = 4,
                colors = OutlinedTextFieldDefaults.colors(
                  focusedBorderColor = Teal500,
                  unfocusedBorderColor = BorderLight
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                  .fillMaxWidth()
                  .testTag("deep_research_input")
              )

              Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                  .fillMaxWidth()
                  .horizontalScroll(rememberScrollState())
              ) {
                starterTopics.forEach { topic ->
                  Surface(
                    color = Color(0xFFF0FDFA),
                    border = BorderStroke(1.dp, Color(0xFF99F6E4)),
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier.clickable { deepResearchViewModel.updateResearchQuery(topic) }
                  ) {
                    Text(
                      text = topic,
                      fontSize = 11.sp,
                      color = Color(0xFF0F766E),
                      modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                  }
                }
              }

              val isRunning = uiState.researchPhase is ResearchPhase.Running
              Button(
                onClick = { deepResearchViewModel.runDeepResearch() },
                enabled = !isRunning && uiState.researchQuery.isNotBlank(),
                colors = ButtonDefaults.buttonColors(
                  containerColor = Navy900,
                  contentColor = Color.White
                ),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                  .fillMaxWidth()
                  .height(48.dp)
                  .testTag("run_deep_research_button")
              ) {
                if (isRunning) {
                  CircularProgressIndicator(Modifier.size(18.dp), color = Teal500, strokeWidth = 2.dp)
                  Spacer(modifier = Modifier.width(8.dp))
                  Text("Researching...", fontWeight = FontWeight.SemiBold)
                } else {
                  Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = Teal500, modifier = Modifier.size(18.dp))
                  Spacer(modifier = Modifier.width(8.dp))
                  Text("Run Research Brief", fontWeight = FontWeight.SemiBold)
                }
              }
            }
          }
        }

        when (val phase = uiState.researchPhase) {
          is ResearchPhase.Running -> {
            item {
              Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFFF0FDFA)),
                border = BorderStroke(1.dp, Color(0xFF99F6E4)),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
              ) {
                Column(
                  verticalArrangement = Arrangement.spacedBy(8.dp),
                  modifier = Modifier.padding(14.dp)
                ) {
                  Text(
                    text = phase.stepLabel,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF0F766E)
                  )
                  LinearProgressIndicator(
                    progress = { phase.progressFraction },
                    color = Teal500,
                    trackColor = Color(0xFFCCFBF1),
                    modifier = Modifier.fillMaxWidth()
                  )
                }
              }
            }
          }
          is ResearchPhase.Error -> {
            item {
              Surface(
                color = Color(0xFFFEF2F2),
                border = BorderStroke(1.dp, Color(0xFFFECACA)),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
              ) {
                Text(
                  text = phase.message,
                  color = Color(0xFF991B1B),
                  fontSize = 13.sp,
                  modifier = Modifier.padding(12.dp)
                )
              }
            }
          }
          is ResearchPhase.Completed -> {
            item {
              ResearchBriefCard(
                brief = phase.brief,
                isExpanded = true,
                onToggleExpand = {},
                onLaunchExperiment = onLaunchExperiment,
                onOpenPractical = onOpenPractical,
                onOpenLablockSims = onOpenLablockSims,
                onDelete = null
              )
            }
          }
          ResearchPhase.Idle -> Unit
        }

        item {
          Text(
            text = if (cloudAccountViewModel != null) "SAVED CLOUD RESEARCH BRIEFS" else "RECENT RESEARCH BRIEFS",
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.8.sp,
            color = InkSlate500,
            modifier = Modifier.padding(top = 6.dp)
          )
        }

        if (savedBriefsState == null) {
          if (uiState.sessionBriefs.isEmpty()) {
            item {
              Surface(
                color = Color.White,
                border = BorderStroke(1.dp, LineSlate200),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
              ) {
                Text(
                  text = "No research briefs yet. Run a research brief above to generate one.",
                  fontSize = 12.sp,
                  color = InkSlate500,
                  modifier = Modifier.padding(14.dp)
                )
              }
            }
          } else {
            items(uiState.sessionBriefs, key = { it.id }) { brief ->
              val isExp = expandedBrief?.id == brief.id
              ResearchBriefCard(
                brief = brief,
                isExpanded = isExp,
                onToggleExpand = {
                  expandedBrief = if (isExp) null else brief
                },
                onLaunchExperiment = onLaunchExperiment,
                onOpenPractical = onOpenPractical,
                onOpenLablockSims = onOpenLablockSims,
                onDelete = { deepResearchViewModel.deleteSessionBrief(brief.id) }
              )
            }
          }
        } else {
          when (savedBriefsState) {
            is CloudUiState.Loading -> {
              item {
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                  modifier = Modifier.padding(vertical = 8.dp)
                ) {
                  CircularProgressIndicator(Modifier.size(16.dp), strokeWidth = 2.dp, color = Teal500)
                  Text("Loading saved briefs...", fontSize = 12.sp, color = InkSlate500)
                }
              }
            }
            is CloudUiState.Error -> {
              item {
                Text(savedBriefsState.message, fontSize = 12.sp, color = Color(0xFFB91C1C))
              }
            }
            is CloudUiState.Success -> {
              if (savedBriefsState.data.isEmpty()) {
                item {
                  Surface(
                    color = Color.White,
                    border = BorderStroke(1.dp, LineSlate200),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                  ) {
                    Text(
                      text = "No saved briefs yet. Run a research brief above to save it to Cloud Firestore.",
                      fontSize = 12.sp,
                      color = InkSlate500,
                      modifier = Modifier.padding(14.dp)
                    )
                  }
                }
              } else {
                items(savedBriefsState.data, key = { it.id }) { brief ->
                  val isExp = expandedBrief?.id == brief.id
                  ResearchBriefCard(
                    brief = brief,
                    isExpanded = isExp,
                    onToggleExpand = {
                      expandedBrief = if (isExp) null else brief
                    },
                    onLaunchExperiment = onLaunchExperiment,
                    onOpenPractical = onOpenPractical,
                    onOpenLablockSims = onOpenLablockSims,
                    onDelete = { cloudAccountViewModel?.deleteBrief(brief.id) }
                  )
                }
              }
            }
          }
        }
      }
    } else {
      // TAB 1: SMART SEARCH & SEMANTIC MATCH
      LazyColumn(
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier
          .fillMaxSize()
          .padding(16.dp)
      ) {
        item {
          Card(
            colors = CardDefaults.cardColors(containerColor = Color.White),
            border = BorderStroke(1.dp, LineSlate200),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth()
          ) {
            Column(
              verticalArrangement = Arrangement.spacedBy(10.dp),
              modifier = Modifier.padding(14.dp)
            ) {
              Text(
                text = "SEMANTIC LAB & REAGENT MATCHER",
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.8.sp,
                color = Color(0xFF0F766E)
              )
              OutlinedTextField(
                value = uiState.searchQuery,
                onValueChange = { deepResearchViewModel.updateSearchQuery(it) },
                placeholder = { Text("Describe a phenomenon, symptom, or reagent (e.g. 'pink endpoint acid titration')...", fontSize = 12.sp) },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = InkSlate500) },
                trailingIcon = {
                  if (uiState.searchQuery.isNotEmpty()) {
                    IconButton(onClick = { deepResearchViewModel.updateSearchQuery("") }) {
                      Icon(Icons.Default.Clear, contentDescription = "Clear", tint = InkSlate500)
                    }
                  }
                },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                  focusedBorderColor = Teal500,
                  unfocusedBorderColor = BorderLight
                ),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                  .fillMaxWidth()
                  .testTag("semantic_search_input")
              )

              Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
              ) {
                Button(
                  onClick = { deepResearchViewModel.runAiSemanticMatch() },
                  enabled = uiState.searchQuery.isNotBlank() && !uiState.isSemanticBoosting,
                  colors = ButtonDefaults.buttonColors(containerColor = Navy900, contentColor = Color.White),
                  shape = RoundedCornerShape(10.dp),
                  modifier = Modifier
                    .weight(1f)
                    .height(44.dp)
                    .testTag("ai_semantic_match_button")
                ) {
                  if (uiState.isSemanticBoosting) {
                    CircularProgressIndicator(Modifier.size(16.dp), color = Teal500, strokeWidth = 2.dp)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Matching...", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                  } else {
                    Icon(Icons.Default.Hub, contentDescription = null, tint = Teal500, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("AI Semantic Boost", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                  }
                }
              }

              if (uiState.aiSemanticSummary != null) {
                Text(
                  text = uiState.aiSemanticSummary ?: "",
                  fontSize = 12.sp,
                  color = Color(0xFF0F766E),
                  fontWeight = FontWeight.Medium
                )
              }
              if (uiState.aiExpandedTerms.isNotEmpty()) {
                FlowRow(
                  horizontalArrangement = Arrangement.spacedBy(6.dp),
                  verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                  uiState.aiExpandedTerms.forEach { term ->
                    Surface(
                      color = Color(0xFFE0F2FE),
                      shape = RoundedCornerShape(14.dp)
                    ) {
                      Text(
                        text = term,
                        fontSize = 10.sp,
                        color = Color(0xFF0369A1),
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                      )
                    }
                  }
                }
              }
              if (uiState.semanticError != null) {
                Text(
                  text = uiState.semanticError ?: "",
                  fontSize = 12.sp,
                  color = Color(0xFFB91C1C)
                )
              }
            }
          }
        }

        if (uiState.searchQuery.isBlank()) {
          item {
            Text(
              text = "Type a topic above or tap AI Semantic Boost to rank experiments, 3D practicals, clinical sims, and reagents by cosine similarity.",
              fontSize = 12.sp,
              color = InkSlate500,
              modifier = Modifier.padding(horizontal = 4.dp)
            )
          }
        } else if (uiState.localMatches.isEmpty()) {
          item {
            Text(
              text = "No close matches found yet. Tap 'AI Semantic Boost' to expand scientific synonyms.",
              fontSize = 12.sp,
              color = InkSlate500,
              modifier = Modifier.padding(horizontal = 4.dp)
            )
          }
        } else {
          items(uiState.localMatches, key = { "${it.kind}_${it.id}" }) { match ->
            val pct = (match.similarity * 100.0).roundToInt().coerceIn(1, 100)
            Card(
              colors = CardDefaults.cardColors(containerColor = Color.White),
              border = BorderStroke(1.dp, LineSlate200),
              shape = RoundedCornerShape(12.dp),
              modifier = Modifier
                .fillMaxWidth()
                .clickable {
                  when (match.kind) {
                    MatchItemKind.EXPERIMENT -> onLaunchExperiment(match.id)
                    MatchItemKind.PRACTICAL_3D -> onOpenPractical(match.id)
                    MatchItemKind.CLINICAL_SIM -> onOpenLablockSims()
                    MatchItemKind.REAGENT -> {
                      val firstExp = ExperimentsData.all.firstOrNull { exp ->
                        exp.theoryMarkdown.contains(match.id, ignoreCase = true) ||
                          exp.steps.any { it.autoCheckCriteria.contains(match.id, ignoreCase = true) }
                      }
                      if (firstExp != null) {
                        onLaunchExperiment(firstExp.id)
                      } else {
                        onOpenFreeLab()
                      }
                    }
                  }
                }
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(14.dp)
              ) {
                Box(
                  contentAlignment = Alignment.Center,
                  modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(
                      when (match.kind) {
                        MatchItemKind.EXPERIMENT -> Color(0xFFE0F2FE)
                        MatchItemKind.PRACTICAL_3D -> Color(0xFFCCFBF1)
                        MatchItemKind.CLINICAL_SIM -> Color(0xFFEDE9FE)
                        MatchItemKind.REAGENT -> Color(0xFFFEF3C7)
                      }
                    )
                ) {
                  Icon(
                    imageVector = when (match.kind) {
                      MatchItemKind.EXPERIMENT -> Icons.Default.Science
                      MatchItemKind.PRACTICAL_3D -> Icons.Default.ViewInAr
                      MatchItemKind.CLINICAL_SIM -> Icons.Default.Biotech
                      MatchItemKind.REAGENT -> Icons.Default.Security
                    },
                    contentDescription = null,
                    tint = Navy900,
                    modifier = Modifier.size(20.dp)
                  )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                  Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                  ) {
                    Surface(
                      color = Color(0xFFF1F5F9),
                      shape = RoundedCornerShape(6.dp)
                    ) {
                      Text(
                        text = match.kind.label,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = InkSlate600,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                      )
                    }
                    Surface(
                      color = Color(0xFFDCFCE7),
                      shape = RoundedCornerShape(6.dp)
                    ) {
                      Text(
                        text = "$pct% match",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF166534),
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                      )
                    }
                  }
                  Spacer(modifier = Modifier.height(4.dp))
                  Text(
                    text = match.title,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = InkSlate800
                  )
                  Text(
                    text = match.subtitle,
                    fontSize = 12.sp,
                    color = InkSlate500
                  )
                }
                Icon(
                  imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                  contentDescription = "Open match",
                  tint = Teal500,
                  modifier = Modifier.size(18.dp)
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
private fun ResearchBriefCard(
  brief: ResearchBrief,
  isExpanded: Boolean,
  onToggleExpand: () -> Unit,
  onLaunchExperiment: (String) -> Unit,
  onOpenPractical: (String) -> Unit,
  onOpenLablockSims: () -> Unit,
  onDelete: (() -> Unit)?
) {
  Card(
    colors = CardDefaults.cardColors(containerColor = Color.White),
    border = BorderStroke(1.dp, LineSlate200),
    shape = RoundedCornerShape(14.dp),
    modifier = Modifier
      .fillMaxWidth()
      .clickable { onToggleExpand() }
  ) {
    Column(
      verticalArrangement = Arrangement.spacedBy(8.dp),
      modifier = Modifier.padding(14.dp)
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth()
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = brief.title,
            fontSize = 15.sp,
            fontWeight = FontWeight.SemiBold,
            color = InkSlate800
          )
          Text(
            text = "Topic: ${brief.query}",
            fontSize = 11.sp,
            color = InkSlate500
          )
        }
        if (onDelete != null) {
          IconButton(onClick = onDelete) {
            Icon(Icons.Default.DeleteOutline, contentDescription = "Delete brief", tint = InkSlate500)
          }
        }
      }

      Text(
        text = brief.executiveSummary,
        fontSize = 13.sp,
        lineHeight = 19.sp,
        color = InkSlate600,
        maxLines = if (isExpanded) Int.MAX_VALUE else 3
      )

      if (isExpanded) {
        if (brief.methodology.isNotBlank()) {
          Text(
            text = "METHODOLOGY & MECHANISM",
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF0F766E)
          )
          Text(
            text = brief.methodology,
            fontSize = 12.sp,
            lineHeight = 18.sp,
            color = InkSlate600
          )
        }

        if (brief.keyFindings.isNotEmpty()) {
          Text(
            text = "KEY FINDINGS",
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF0F766E)
          )
          brief.keyFindings.forEach { finding ->
            Text(
              text = "• $finding",
              fontSize = 12.sp,
              lineHeight = 18.sp,
              color = InkSlate800
            )
          }
        }

        if (brief.safetyConsiderations.isNotBlank()) {
          Surface(
            color = Color(0xFFFFFBEB),
            border = BorderStroke(1.dp, Color(0xFFFDE68A)),
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier.fillMaxWidth()
          ) {
            Text(
              text = "Safety: ${brief.safetyConsiderations}",
              fontSize = 12.sp,
              lineHeight = 17.sp,
              color = Color(0xFF92400E),
              modifier = Modifier.padding(10.dp)
            )
          }
        }

        if (brief.relatedLabIds.isNotEmpty()) {
          Text(
            text = "MATCHED IN-APP LABS",
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = InkSlate500
          )
          brief.relatedLabIds.forEach { labId ->
            val exp = ExperimentsData.getById(labId)
            OutlinedButton(
              onClick = {
                when {
                  exp != null -> onLaunchExperiment(exp.id)
                  labId.startsWith("practical-") -> onOpenPractical(labId)
                  labId.startsWith("lablock-") -> onOpenLablockSims()
                }
              },
              border = BorderStroke(1.dp, Teal500),
              shape = RoundedCornerShape(8.dp),
              modifier = Modifier.fillMaxWidth()
            ) {
              Text(
                text = exp?.title ?: labId,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                color = Navy900,
                modifier = Modifier.weight(1f)
              )
              Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = Teal500, modifier = Modifier.size(16.dp))
            }
          }
        }
      }
    }
  }
}
