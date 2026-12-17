package com.example.ui.screens

import androidx.compose.foundation.Image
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
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Biotech
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Grade
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Hub
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Timeline
import androidx.compose.material.icons.filled.ViewInAr
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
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
import com.example.data.EnhancedPracticalsData
import com.example.data.local.LabProgressStore
import com.example.ui.components.LablockCompletionProgressBar
import com.example.ui.theme.BorderLight
import com.example.ui.theme.InkSlate500
import com.example.ui.theme.InkSlate600
import com.example.ui.theme.InkSlate800
import com.example.ui.theme.LineSlate200
import com.example.ui.theme.Navy800
import com.example.ui.theme.Navy900
import com.example.ui.theme.SurfaceSunken
import com.example.ui.theme.Teal500

@Composable
fun LandingScreen(
  onNavigateToLabs: (departmentId: String?) -> Unit,
  onNavigateToFreeLab: () -> Unit,
  onNavigateToKinetics: () -> Unit,
  onNavigateToTutor: () -> Unit,
  onNavigateToAssessments: () -> Unit,
  onNavigateToInstitution: () -> Unit,
  onNavigateToPeriodicTable: (() -> Unit)? = null,
  onNavigateToActiveReactions: (() -> Unit)? = null,
  onOpenEnhancedPractical: ((String) -> Unit)? = null,
  onOpenIchcChallenge: ((String?) -> Unit)? = null,
  onOpenLablock: ((LablockHubTab) -> Unit)? = null,
  onOpenResearchMatch: ((tabIndex: Int) -> Unit)? = null,
  onOpenChemistryWorkbench: ((tabIndex: Int) -> Unit)? = null,
  onOpenPhysicsSimulator: ((tabIndex: Int) -> Unit)? = null
) {
  val context = LocalContext.current
  val completedIds by remember(context) {
    LabProgressStore.observeCompletedIds(context)
  }.collectAsStateWithLifecycle(initialValue = emptySet())

  LazyColumn(
    modifier = Modifier
      .fillMaxSize()
      .background(Color.White)
      .testTag("landing_screen")
  ) {
    // 1. Navy Gradient Hero Section
    item {
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .background(
            Brush.verticalGradient(
              colors = listOf(Navy900, Navy800),
              startY = 0f,
              endY = 800f
            )
          )
          .padding(horizontal = 20.dp, vertical = 32.dp)
      ) {
        Column {
          // Brand Chip
          Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
              .background(Color(0x3300D1B2), RoundedCornerShape(20.dp))
              .border(1.dp, Teal500.copy(alpha = 0.5f), RoundedCornerShape(20.dp))
              .padding(horizontal = 12.dp, vertical = 6.dp)
          ) {
            Icon(
              imageVector = Icons.Default.Science,
              contentDescription = null,
              tint = Teal500,
              modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = "SCIENTIA LAB • VIRTUAL SCIENCE LABORATORY",
              style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.SemiBold,
                color = Teal500,
                letterSpacing = 0.8.sp
              )
            )
          }

          Spacer(modifier = Modifier.height(16.dp))

          Text(
            text = "Precision Science.\nZero Simulation Boundaries.",
            style = MaterialTheme.typography.displayLarge.copy(
              color = Color.White,
              fontWeight = FontWeight.SemiBold,
              fontSize = 24.sp,
              lineHeight = 30.sp,
              letterSpacing = (-0.25).sp
            )
          )

          Spacer(modifier = Modifier.height(10.dp))

          Text(
            text = "A world-class interactive virtual laboratory for universities, high schools, and medical institutes. Explore 49 curriculum experiments across 6 departments with real-time fluid dynamics, thermochemistry, and Socratic AI guidance.",
            style = MaterialTheme.typography.bodyMedium.copy(
              color = Color(0xFFCBD5E1),
              fontSize = 14.sp,
              lineHeight = 22.sp
            )
          )

          Spacer(modifier = Modifier.height(24.dp))

          // Primary CTAs
          Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxWidth()
          ) {
            Button(
              onClick = onNavigateToFreeLab,
              colors = ButtonDefaults.buttonColors(
                containerColor = Teal500,
                contentColor = Navy900
              ),
              shape = RoundedCornerShape(12.dp),
              modifier = Modifier
                .weight(1f)
                .height(48.dp)
                .testTag("hero_start_free_lab")
            ) {
              Icon(imageVector = Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
              Spacer(modifier = Modifier.width(6.dp))
              Text("Free Sandbox", fontWeight = FontWeight.SemiBold)
            }

            OutlinedButton(
              onClick = { onNavigateToLabs(null) },
              colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
              border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF64748B)),
              shape = RoundedCornerShape(12.dp),
              modifier = Modifier
                .weight(1f)
                .height(48.dp)
                .testTag("hero_explore_labs")
            ) {
              Text("49 Labs")
              Spacer(modifier = Modifier.width(4.dp))
              Icon(imageVector = Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(16.dp))
            }
          }

          if (onOpenChemistryWorkbench != null) {
            Spacer(modifier = Modifier.height(12.dp))
            Card(
              colors = CardDefaults.cardColors(containerColor = Color(0xFF0E2A3F)),
              border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF10B981).copy(alpha = 0.75f)),
              shape = RoundedCornerShape(14.dp),
              modifier = Modifier
                .fillMaxWidth()
                .testTag("hero_chemistry_workbench_card")
            ) {
              Column(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(14.dp)
              ) {
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                  Icon(
                    imageVector = Icons.Default.Hub,
                    contentDescription = null,
                    tint = Color(0xFF34D399),
                    modifier = Modifier.size(20.dp)
                  )
                  Column(modifier = Modifier.weight(1f)) {
                    Text(
                      text = "Chemistry Simulation Workbench",
                      color = Color.White,
                      fontWeight = FontWeight.Bold,
                      fontSize = 14.sp
                    )
                    Text(
                      text = "Interactive Molecular Bonding Studio & Live Acid-Base Titration Lab",
                      color = Color(0xFFCBD5E1),
                      fontSize = 11.sp
                    )
                  }
                }
                Row(
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                  modifier = Modifier.fillMaxWidth()
                ) {
                  Button(
                    onClick = { onOpenChemistryWorkbench(0) },
                    colors = ButtonDefaults.buttonColors(
                      containerColor = Color(0xFF059669),
                      contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                      .weight(1f)
                      .height(42.dp)
                      .testTag("hero_open_bonding_workbench")
                  ) {
                    Text("Molecular Bonding", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                  }
                  Button(
                    onClick = { onOpenChemistryWorkbench(1) },
                    colors = ButtonDefaults.buttonColors(
                      containerColor = Color(0xFF0284C7),
                      contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                      .weight(1f)
                      .height(42.dp)
                      .testTag("hero_open_titration_workbench")
                  ) {
                    Text("Titration Lab", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                  }
                }
              }
            }
          }

          if (onOpenPhysicsSimulator != null) {
            Spacer(modifier = Modifier.height(12.dp))
            Card(
              colors = CardDefaults.cardColors(containerColor = Color(0xFF10243C)),
              border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF38BDF8).copy(alpha = 0.75f)),
              shape = RoundedCornerShape(14.dp),
              modifier = Modifier
                .fillMaxWidth()
                .testTag("hero_physics_simulator_card")
            ) {
              Column(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(14.dp)
              ) {
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                  Icon(
                    imageVector = Icons.Default.Speed,
                    contentDescription = null,
                    tint = Color(0xFF38BDF8),
                    modifier = Modifier.size(20.dp)
                  )
                  Column(modifier = Modifier.weight(1f)) {
                    Text(
                      text = "Physics Mechanics Simulator",
                      color = Color.White,
                      fontWeight = FontWeight.Bold,
                      fontSize = 14.sp
                    )
                    Text(
                      text = "Customizable Pendulum & Spring-Mass Oscillator with Gravity, Length & Damping Sliders",
                      color = Color(0xFFCBD5E1),
                      fontSize = 11.sp
                    )
                  }
                }
                Row(
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                  modifier = Modifier.fillMaxWidth()
                ) {
                  Button(
                    onClick = { onOpenPhysicsSimulator(0) },
                    colors = ButtonDefaults.buttonColors(
                      containerColor = Color(0xFF0284C7),
                      contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                      .weight(1f)
                      .height(48.dp)
                      .testTag("hero_open_pendulum_simulator")
                  ) {
                    Text("Pendulum Lab", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                  }
                  Button(
                    onClick = { onOpenPhysicsSimulator(1) },
                    colors = ButtonDefaults.buttonColors(
                      containerColor = Color(0xFFD97706),
                      contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                      .weight(1f)
                      .height(48.dp)
                      .testTag("hero_open_spring_simulator")
                  ) {
                    Text("Spring-Mass Lab", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                  }
                }
              }
            }
          }

          Spacer(modifier = Modifier.height(10.dp))

          // Real-time Reaction Kinetics Simulator CTA
          Button(
            onClick = onNavigateToKinetics,
            colors = ButtonDefaults.buttonColors(
              containerColor = Color(0x3300D1B2),
              contentColor = Color.White
            ),
            border = androidx.compose.foundation.BorderStroke(1.dp, Teal500.copy(alpha = 0.6f)),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
              .fillMaxWidth()
              .height(44.dp)
              .testTag("hero_kinetics_button")
          ) {
            Icon(imageVector = Icons.Default.Timeline, contentDescription = null, tint = Teal500, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text("Interactive Reaction Kinetics Simulator", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
          }

          if (onNavigateToPeriodicTable != null) {
            Spacer(modifier = Modifier.height(10.dp))
            Button(
              onClick = onNavigateToPeriodicTable,
              colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF1E293B),
                contentColor = Color.White
              ),
              border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF475569)),
              shape = RoundedCornerShape(12.dp),
              modifier = Modifier
                .fillMaxWidth()
                .height(44.dp)
                .testTag("hero_periodic_table_button")
            ) {
              Icon(imageVector = Icons.Default.GridView, contentDescription = null, tint = Color(0xFF38BDF8), modifier = Modifier.size(18.dp))
              Spacer(modifier = Modifier.width(8.dp))
              Text("Interactive Periodic Table of Elements", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
            }
          }

          if (onNavigateToActiveReactions != null) {
            Spacer(modifier = Modifier.height(10.dp))
            Button(
              onClick = onNavigateToActiveReactions,
              colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF0F172A),
                contentColor = Color.White
              ),
              border = androidx.compose.foundation.BorderStroke(1.dp, Teal500.copy(alpha = 0.8f)),
              shape = RoundedCornerShape(12.dp),
              modifier = Modifier
                .fillMaxWidth()
                .height(44.dp)
                .testTag("hero_active_reactions_button")
            ) {
              Icon(imageVector = Icons.Default.Speed, contentDescription = null, tint = Teal500, modifier = Modifier.size(18.dp))
              Spacer(modifier = Modifier.width(8.dp))
              Text("Active Reaction Simulations (Ongoing State)", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
            }
          }
        }
      }
    }

    // 2. Stats Bar Count-Ups
    item {
      Row(
        horizontalArrangement = Arrangement.SpaceAround,
        modifier = Modifier
          .fillMaxWidth()
          .background(Color(0xFFF8FAFC))
          .border(androidx.compose.foundation.BorderStroke(1.dp, BorderLight))
          .padding(vertical = 16.dp, horizontal = 12.dp)
      ) {
        StatItem("55", "Experiments")
        StatItem("35", "Real Reagents")
        StatItem("7", "Departments")
        StatItem("100%", "Open Access")
      }
    }

    // 2.5 Deep Research & Smart Semantic Match
    if (onOpenResearchMatch != null) {
      item {
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .padding(start = 16.dp, end = 16.dp, top = 16.dp)
            .testTag("landing_research_match_section")
        ) {
          Card(
            colors = CardDefaults.cardColors(containerColor = Navy900),
            border = androidx.compose.foundation.BorderStroke(1.dp, Teal500.copy(alpha = 0.45f)),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth()
          ) {
            Column(
              verticalArrangement = Arrangement.spacedBy(10.dp),
              modifier = Modifier.padding(16.dp)
            ) {
              Text(
                text = "AI RESEARCH & SEMANTIC DISCOVERY",
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.8.sp,
                color = Teal500
              )
              Text(
                text = "Synthesize deep scientific research briefs with AI, or rank all 55 labs, 3D practicals, and 35 reagents with semantic matching.",
                fontSize = 12.sp,
                lineHeight = 18.sp,
                color = Color(0xFFCBD5E1)
              )
              Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
              ) {
                Button(
                  onClick = { onOpenResearchMatch(0) },
                  colors = ButtonDefaults.buttonColors(
                    containerColor = Teal500,
                    contentColor = Navy900
                  ),
                  shape = RoundedCornerShape(10.dp),
                  modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("landing_deep_research_btn")
                ) {
                  Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                  Spacer(modifier = Modifier.width(6.dp))
                  Text("Deep Research", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                }
                OutlinedButton(
                  onClick = { onOpenResearchMatch(1) },
                  colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                  border = androidx.compose.foundation.BorderStroke(1.dp, Teal500.copy(alpha = 0.7f)),
                  shape = RoundedCornerShape(10.dp),
                  modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("landing_smart_search_btn")
                ) {
                  Icon(Icons.Default.Hub, contentDescription = null, tint = Teal500, modifier = Modifier.size(16.dp))
                  Spacer(modifier = Modifier.width(6.dp))
                  Text("Smart Match", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                }
              }
            }
          }
        }
      }
    }

    // 2a. LABLOCK Practicals, Progress & Clinical Simulators
    if (onOpenLablock != null) {
      item {
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .padding(start = 16.dp, end = 16.dp, top = 16.dp)
            .testTag("landing_lablock_section")
        ) {
          Card(
            colors = CardDefaults.cardColors(containerColor = Color.White),
            border = androidx.compose.foundation.BorderStroke(1.dp, LineSlate200),
            shape = RoundedCornerShape(10.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
            modifier = Modifier.fillMaxWidth()
          ) {
            Column(
              verticalArrangement = Arrangement.spacedBy(10.dp),
              modifier = Modifier.padding(16.dp)
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
              ) {
                Image(
                  painter = painterResource(id = R.drawable.lablock_founder_avatar),
                  contentDescription = "LABLOCK emblem",
                  modifier = Modifier
                    .size(36.dp)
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
                    text = "Interactive clinical practicals, CBC, Genetics & Question Bank",
                    fontSize = 12.sp,
                    color = InkSlate500
                  )
                }
              }

              LablockCompletionProgressBar(
                completedCount = completedIds.size,
                totalCount = LabProgressStore.totalLabsCount
              )

              Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
              ) {
                Button(
                  onClick = { onOpenLablock(LablockHubTab.CLINICAL_SIMS) },
                  colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF0EA5E9),
                    contentColor = Color.White
                  ),
                  shape = RoundedCornerShape(8.dp),
                  modifier = Modifier
                    .weight(1f)
                    .testTag("landing_open_lablock_sims")
                ) {
                  Text("5 Clinical Sims", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                }
                OutlinedButton(
                  onClick = { onOpenLablock(LablockHubTab.QUESTION_BANK) },
                  border = androidx.compose.foundation.BorderStroke(1.dp, LineSlate200),
                  shape = RoundedCornerShape(8.dp),
                  modifier = Modifier
                    .weight(1f)
                    .testTag("landing_open_lablock_qa")
                ) {
                  Text("Question Bank", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = InkSlate600)
                }
              }

              Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
              ) {
                OutlinedButton(
                  onClick = { onOpenLablock(LablockHubTab.ALL_PROGRESS) },
                  border = androidx.compose.foundation.BorderStroke(1.dp, LineSlate200),
                  shape = RoundedCornerShape(8.dp),
                  modifier = Modifier.weight(1f)
                ) {
                  Text("All Labs Progress", fontSize = 11.sp, fontWeight = FontWeight.Medium, color = InkSlate600)
                }
                OutlinedButton(
                  onClick = { onOpenLablock(LablockHubTab.ABOUT_INFO) },
                  border = androidx.compose.foundation.BorderStroke(1.dp, LineSlate200),
                  shape = RoundedCornerShape(8.dp),
                  modifier = Modifier.weight(1f)
                ) {
                  Text("Foundation & Info", fontSize = 11.sp, fontWeight = FontWeight.Medium, color = InkSlate600)
                }
              }
            }
          }
        }
      }
    }

    // 2b. 3D Guided Practicals & IChC 2027 Challenge (Scientia Lab Upgrade)
    if (onOpenEnhancedPractical != null || onOpenIchcChallenge != null) {
      item {
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 16.dp)
            .testTag("landing_3d_practicals_section")
        ) {
          if (onOpenEnhancedPractical != null) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween,
              modifier = Modifier.fillMaxWidth()
            ) {
              Column {
                Text(
                  text = "3D GUIDED PRACTICALS",
                  style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF0F766E),
                    letterSpacing = 0.8.sp
                  )
                )
                Text(
                  text = "Interactive Step-by-Step 3D Labs",
                  style = MaterialTheme.typography.headlineMedium.copy(
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 20.sp,
                    lineHeight = 24.sp,
                    letterSpacing = (-0.2).sp,
                    color = InkSlate800
                  )
                )
              }
              Surface(
                color = Color(0xFFCCFBF1),
                shape = RoundedCornerShape(12.dp)
              ) {
                Text(
                  text = "${EnhancedPracticalsData.list.size} Labs • Learn Online",
                  fontSize = 10.sp,
                  fontWeight = FontWeight.SemiBold,
                  color = Color(0xFF0F766E),
                  modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
              }
            }

            Spacer(modifier = Modifier.height(10.dp))

            EnhancedPracticalsData.list.forEach { practical ->
              Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFFF0FDFA)),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF99F6E4)),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(vertical = 4.dp)
                  .clickable { onOpenEnhancedPractical(practical.id) }
                  .testTag("enhanced_practical_card_${practical.id}")
              ) {
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  modifier = Modifier.padding(14.dp)
                ) {
                  Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                      .size(40.dp)
                      .clip(RoundedCornerShape(10.dp))
                      .background(Color(0xFF0F766E))
                  ) {
                    Icon(
                      imageVector = Icons.Default.ViewInAr,
                      contentDescription = null,
                      tint = Color.White,
                      modifier = Modifier.size(20.dp)
                    )
                  }
                  Spacer(modifier = Modifier.width(12.dp))
                  Column(modifier = Modifier.weight(1f)) {
                    Text(
                      text = practical.title,
                      style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp,
                        color = InkSlate800
                      )
                    )
                    Text(
                      text = "${practical.course} • ${practical.steps.size} steps",
                      style = MaterialTheme.typography.bodySmall.copy(
                        color = InkSlate600,
                        fontSize = 12.sp
                      )
                    )
                  }
                  Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = "Open 3D Practical",
                    tint = Color(0xFF0F766E),
                    modifier = Modifier.size(18.dp)
                  )
                }
              }
            }
          }

          if (onOpenIchcChallenge != null) {
            Spacer(modifier = Modifier.height(14.dp))
            Card(
              colors = CardDefaults.cardColors(containerColor = Navy900),
              border = androidx.compose.foundation.BorderStroke(1.dp, Teal500.copy(alpha = 0.5f)),
              shape = RoundedCornerShape(16.dp),
              modifier = Modifier
                .fillMaxWidth()
                .clickable { onOpenIchcChallenge(null) }
                .testTag("ichc_2027_landing_card")
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(16.dp)
              ) {
                Box(
                  contentAlignment = Alignment.Center,
                  modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0x33F59E0B))
                ) {
                  Icon(
                    imageVector = Icons.Default.EmojiEvents,
                    contentDescription = null,
                    tint = Color(0xFFFBBF24),
                    modifier = Modifier.size(24.dp)
                  )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    text = "IChC 2027 Qualification Round",
                    style = MaterialTheme.typography.titleSmall.copy(
                      fontWeight = FontWeight.SemiBold,
                      color = Color.White
                    )
                  )
                  Text(
                    text = "Problems A–E: Periodic map, water molecules, 4 powders, Henry's law fizz & invisible ink.",
                    style = MaterialTheme.typography.bodySmall.copy(
                      color = Color(0xFFCBD5E1),
                      fontSize = 12.sp
                    )
                  )
                }
                Icon(
                  imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                  contentDescription = "Open IChC Problems",
                  tint = Teal500,
                  modifier = Modifier.size(20.dp)
                )
              }
            }
          }
        }
      }
    }

    // 3. Departments Grid (sl-page 16dp, sl-eyebrow, sl-h1, 2-column sl-grid with 12dp gap)
    item {
      Column(modifier = Modifier.padding(16.dp)) {
        Text(
          text = "ACADEMIC DEPARTMENTS",
          style = MaterialTheme.typography.labelSmall.copy(
            fontWeight = FontWeight.SemiBold,
            fontSize = 10.sp,
            color = InkSlate500,
            letterSpacing = 0.8.sp
          )
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
          text = "Comprehensive Laboratory Curricula",
          style = MaterialTheme.typography.headlineMedium.copy(
            fontWeight = FontWeight.SemiBold,
            fontSize = 20.sp,
            lineHeight = 24.sp,
            letterSpacing = (-0.2).sp,
            color = InkSlate800
          )
        )
        Spacer(modifier = Modifier.height(16.dp))

        val deptRows = DepartmentsData.list.chunked(2)
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
          deptRows.forEach { rowItems ->
            Row(
              horizontalArrangement = Arrangement.spacedBy(12.dp),
              modifier = Modifier.fillMaxWidth()
            ) {
              rowItems.forEach { dept ->
                DepartmentCard(
                  department = dept,
                  onClick = { onNavigateToLabs(dept.id) },
                  modifier = Modifier.weight(1f)
                )
              }
              if (rowItems.size == 1) {
                Spacer(modifier = Modifier.weight(1f))
              }
            }
          }
        }
      }
    }

    // 4. Feature Showcase
    item {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .background(Color(0xFFF8FAFC))
          .padding(16.dp)
      ) {
        Text(
          text = "PEDAGOGICAL EXCELLENCE",
          style = MaterialTheme.typography.labelSmall.copy(
            fontWeight = FontWeight.SemiBold,
            fontSize = 10.sp,
            color = InkSlate500,
            letterSpacing = 0.8.sp
          )
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
          text = "Built for Genuine Scientific Mastery",
          style = MaterialTheme.typography.headlineMedium.copy(
            fontWeight = FontWeight.SemiBold,
            fontSize = 20.sp,
            lineHeight = 24.sp,
            letterSpacing = (-0.2).sp,
            color = InkSlate800
          )
        )
        Spacer(modifier = Modifier.height(14.dp))

        FeatureRow(
          icon = Icons.Default.Speed,
          title = "60 FPS Fluid & Reaction Physics",
          description = "True meniscus surface dynamics, dynamic vortex stirring, diffusion plumes, and particle precipitates rendered at smooth 60 frames per second."
        )
        FeatureRow(
          icon = Icons.Default.Security,
          title = "Zero-Tolerance Safety Intelligence",
          description = "Detects hazardous chemical interactions, missing PPE, and violent exotherms with rigorous scientific explanations and 'Safety Savvy' badges."
        )
        FeatureRow(
          icon = Icons.Default.Biotech,
          title = "AI Socratic Lab Tutor",
          description = "Scaffolded pedagogical inquiry that prompts hypotheses and mechanistic understanding without spoiling answers, powered by real-time AI guidance."
        )
        FeatureRow(
          icon = Icons.Default.Grade,
          title = "Auto-Graded Viva & Assessments",
          description = "Bloom's taxonomy quizzes, numeric tolerance grading, and complete institutional gradebook tracking for 48 cohort students."
        )
      }
    }

    // 5. Comparison Table ("Scientia Lab vs Typical Virtual Labs")
    item {
      Column(modifier = Modifier.padding(20.dp)) {
        Text(
          text = "SCIENTIA LAB VS TRADITIONAL VIRTUAL LABS",
          style = MaterialTheme.typography.labelSmall.copy(
            fontWeight = FontWeight.SemiBold,
            fontSize = 10.sp,
            letterSpacing = 0.8.sp,
            color = InkSlate500
          )
        )
        Spacer(modifier = Modifier.height(12.dp))

        ComparisonRow("Real continuous fluid physics & meniscus", scientia = true, others = false)
        ComparisonRow("49 complete curriculum experiments", scientia = true, others = false)
        ComparisonRow("Real MSDS blocks for all 35 reagents", scientia = true, others = false)
        ComparisonRow("Interactive online AI tutor & research briefs", scientia = true, others = false)
        ComparisonRow("Complete institution & teacher analytics", scientia = true, others = false)
      }
    }

    // 6. Testimonials & Footer
    item {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .background(Navy900)
          .padding(24.dp)
      ) {
        Text(
          text = "“Scientia Lab provides our medical and chemistry undergraduates with an authentic laboratory bench before stepping into physical facilities.”",
          style = MaterialTheme.typography.bodyLarge.copy(
            color = Color.White,
            fontStyle = androidx.compose.ui.text.font.FontStyle.Italic,
            lineHeight = 24.sp
          )
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
          text = "— Dept. of Biochemistry & Chemical Engineering, Global University Partner",
          style = MaterialTheme.typography.bodySmall.copy(color = Teal500)
        )

        Spacer(modifier = Modifier.height(28.dp))

        Text(
          text = "© 2025 SCIENTIA LAB. All rights reserved.",
          style = MaterialTheme.typography.bodySmall.copy(color = Color(0xFF94A3B8))
        )
        Text(
          text = "Academic Virtual Science Laboratory · Privacy · Terms · Accessibility",
          style = MaterialTheme.typography.bodySmall.copy(color = Color(0xFF64748B), fontSize = 11.sp)
        )
      }
    }
  }
}

@Composable
private fun StatItem(value: String, label: String) {
  Column(horizontalAlignment = Alignment.CenterHorizontally) {
    Text(
      text = value,
      style = MaterialTheme.typography.headlineLarge.copy(
        fontWeight = FontWeight.SemiBold,
        fontSize = 20.sp,
        color = InkSlate800
      )
    )
    Text(
      text = label,
      style = MaterialTheme.typography.bodySmall.copy(
        color = InkSlate500,
        fontSize = 12.sp
      )
    )
  }
}

@Composable
private fun DepartmentCard(
  department: com.example.data.model.Department,
  onClick: () -> Unit,
  modifier: Modifier = Modifier
) {
  Card(
    colors = CardDefaults.cardColors(containerColor = Color.White),
    border = androidx.compose.foundation.BorderStroke(1.dp, LineSlate200),
    shape = RoundedCornerShape(10.dp),
    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    modifier = modifier
      .fillMaxWidth()
      .clickable { onClick() }
      .testTag("dept_card_${department.id}")
  ) {
    Column(
      verticalArrangement = Arrangement.spacedBy(4.dp),
      modifier = Modifier.padding(16.dp)
    ) {
      Icon(
        imageVector = DepartmentsData.iconForDepartment(department.id),
        contentDescription = null,
        tint = InkSlate500,
        modifier = Modifier
          .padding(bottom = 4.dp)
          .size(20.dp)
      )
      Text(
        text = department.name,
        style = MaterialTheme.typography.titleMedium.copy(
          fontWeight = FontWeight.SemiBold,
          fontSize = 14.sp,
          lineHeight = 18.sp,
          color = InkSlate800
        ),
        maxLines = 2
      )
      Text(
        text = department.tagline,
        style = MaterialTheme.typography.bodySmall.copy(
          fontWeight = FontWeight.Normal,
          fontSize = 12.sp,
          lineHeight = 17.sp,
          color = InkSlate500
        ),
        maxLines = 2
      )
      Box(
        modifier = Modifier
          .padding(top = 6.dp)
          .clip(RoundedCornerShape(4.dp))
          .background(SurfaceSunken)
          .padding(horizontal = 6.dp, vertical = 2.dp)
      ) {
        Text(
          text = "${department.experimentCount} ${if (department.experimentCount == 1) "Lab" else "Labs"}",
          style = MaterialTheme.typography.labelMedium.copy(
            fontWeight = FontWeight.Medium,
            fontSize = 10.sp,
            lineHeight = 14.sp,
            color = InkSlate600
          )
        )
      }
    }
  }
}

@Composable
private fun FeatureRow(
  icon: androidx.compose.ui.graphics.vector.ImageVector,
  title: String,
  description: String
) {
  Row(
    verticalAlignment = Alignment.Top,
    modifier = Modifier
      .fillMaxWidth()
      .padding(vertical = 8.dp)
  ) {
    Box(
      contentAlignment = Alignment.Center,
      modifier = Modifier
        .size(36.dp)
        .clip(CircleShape)
        .background(Color(0xFFE6ECF5))
    ) {
      Icon(imageVector = icon, contentDescription = null, tint = Navy900, modifier = Modifier.size(18.dp))
    }
    Spacer(modifier = Modifier.width(12.dp))
    Column(modifier = Modifier.weight(1f)) {
      Text(
        text = title,
        style = MaterialTheme.typography.titleMedium.copy(
          fontWeight = FontWeight.SemiBold,
          color = InkSlate800,
          fontSize = 14.sp
        )
      )
      Spacer(modifier = Modifier.height(2.dp))
      Text(
        text = description,
        style = MaterialTheme.typography.bodySmall.copy(color = InkSlate600, fontSize = 12.sp, lineHeight = 18.sp)
      )
    }
  }
}

@Composable
private fun ComparisonRow(feature: String, scientia: Boolean, others: Boolean) {
  Row(
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceBetween,
    modifier = Modifier
      .fillMaxWidth()
      .padding(vertical = 6.dp)
      .background(Color(0xFFF8FAFC), RoundedCornerShape(8.dp))
      .padding(horizontal = 12.dp, vertical = 8.dp)
  ) {
    Text(
      text = feature,
      style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium, color = InkSlate800),
      modifier = Modifier.weight(1f)
    )
    Row(verticalAlignment = Alignment.CenterVertically) {
      Icon(
        imageVector = if (scientia) Icons.Default.Check else Icons.Default.Close,
        contentDescription = null,
        tint = if (scientia) Color(0xFF16A34A) else Color(0xFFDC2626),
        modifier = Modifier.size(18.dp)
      )
      Spacer(modifier = Modifier.width(16.dp))
      Icon(
        imageVector = if (others) Icons.Default.Check else Icons.Default.Close,
        contentDescription = null,
        tint = if (others) Color(0xFF16A34A) else Color(0xFF94A3B8),
        modifier = Modifier.size(18.dp)
      )
    }
  }
}
