package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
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
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Biotech
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocalGasStation
import androidx.compose.material.icons.filled.Medication
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Timeline
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.DepartmentsData
import com.example.data.ExperimentsData
import com.example.data.local.LabProgressStore
import com.example.data.model.Department
import com.example.data.model.Experiment
import com.example.data.model.ScienceDepartment
import com.example.data.model.ScienceDepartmentNavItem
import com.example.ui.components.ChemistrySimulationUI
import com.example.ui.components.DepartmentProgressChart
import com.example.ui.components.ExperimentVisualizer
import com.example.ui.components.LaboratoryBoard
import com.example.ui.components.LearnFromMitSection
import com.example.ui.components.MicroscopeBiologyWidget
import com.example.ui.components.ReactionKineticsVisualizer
import com.example.ui.components.SafetyFirstChecklistCard
import com.example.ui.components.SafetyFirstChecklistModal
import com.example.ui.components.SnellOpticsSimWidget
import com.example.ui.theme.BorderLight
import com.example.ui.theme.Navy800
import com.example.ui.theme.Navy900
import com.example.ui.theme.Teal500

enum class DashboardTab {
  WORKBENCH,
  CURRICULUM_LABS,
  APPARATUS_PPE,
  VIVA_PREP,
  PROGRESS_ANALYTICS
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LaboratoryDashboardScreen(
  initialDepartmentId: String? = null,
  onLaunchExperiment: (String) -> Unit,
  onNavigateToFreeLab: () -> Unit = {},
  onNavigateToKinetics: () -> Unit = {}
) {
  // Department selection state (defaults to Physics, or initialDepartmentId if provided)
  var selectedDepartmentId by remember {
    mutableStateOf(initialDepartmentId ?: "physics")
  }

  // Active dashboard tab state
  var activeTab by remember { mutableStateOf(DashboardTab.WORKBENCH) }

  // Search & Filter state
  var searchQuery by remember { mutableStateOf("") }
  var selectedDifficultyFilter by remember { mutableIntStateOf(0) } // 0: All, 1: Beginner, 2: Intermediate, 3: Advanced

  val context = LocalContext.current
  val completedIds by remember(context) {
    LabProgressStore.observeCompletedIds(context)
  }.collectAsStateWithLifecycle(initialValue = emptySet())

  val currentDept = DepartmentsData.getById(selectedDepartmentId) ?: DepartmentsData.list.first()

  // Experiments filtered by department, search query, and difficulty
  val departmentExperiments = remember(selectedDepartmentId, searchQuery, selectedDifficultyFilter) {
    var exps = ExperimentsData.getByDepartment(selectedDepartmentId)
    if (searchQuery.isNotBlank()) {
      val q = searchQuery.lowercase()
      exps = exps.filter { it.title.lowercase().contains(q) || it.aim.lowercase().contains(q) }
    }
    if (selectedDifficultyFilter > 0) {
      exps = exps.filter { it.difficultyDots == selectedDifficultyFilter }
    }
    exps
  }

  Row(
    modifier = Modifier
      .fillMaxSize()
      .background(Color(0xFFF8FAFC))
      .testTag("laboratory_dashboard_screen")
  ) {
    // -------------------------------------------------------------
    // 1. Material3 NavigationRail for Department Switching
    // -------------------------------------------------------------
    NavigationRail(
      containerColor = Navy900,
      contentColor = Color.White,
      header = {
        Column(
          horizontalAlignment = Alignment.CenterHorizontally,
          modifier = Modifier.padding(top = 10.dp, bottom = 8.dp)
        ) {
          // Scientia Lab Emblem / Logo
          Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
              .size(42.dp)
              .clip(CircleShape)
              .background(
                Brush.radialGradient(
                  colors = listOf(Teal500, Navy800)
                )
              )
              .border(1.5.dp, Teal500.copy(alpha = 0.8f), CircleShape)
          ) {
            Icon(
              imageVector = Icons.Default.Science,
              contentDescription = "Scientia Lab",
              tint = Color.White,
              modifier = Modifier.size(22.dp)
            )
          }

          Spacer(modifier = Modifier.height(4.dp))

          Text(
            text = "SCIENTIA",
            style = MaterialTheme.typography.labelSmall.copy(
              fontWeight = FontWeight.Black,
              color = Teal500,
              letterSpacing = 1.2.sp,
              fontSize = 9.sp
            )
          )
          Text(
            text = "DEPARTMENTS",
            style = MaterialTheme.typography.labelSmall.copy(
              fontWeight = FontWeight.Bold,
              color = Color(0xFF94A3B8),
              fontSize = 7.5.sp,
              letterSpacing = 0.5.sp
            )
          )
        }
      },
      modifier = Modifier
        .width(82.dp)
        .fillMaxHeight()
        .testTag("department_navigation_rail")
    ) {
      Spacer(modifier = Modifier.height(6.dp))

      // Map ScienceDepartment data class items to populate NavigationRail items
      val scienceDeptNavItems: List<ScienceDepartment> = remember { DepartmentsData.scienceDepartments }
      scienceDeptNavItems.forEach { dept ->
        val isSelected = selectedDepartmentId.equals(dept.id, ignoreCase = true) ||
          (selectedDepartmentId.equals("biology", ignoreCase = true) && dept.id.equals("microbiology", ignoreCase = true))

        NavigationRailItem(
          selected = isSelected,
          onClick = {
            selectedDepartmentId = dept.id
            // Reset search query when switching departments
            searchQuery = ""
          },
          icon = {
            BadgedBox(
              badge = {
                Badge(
                  containerColor = if (isSelected) dept.accentColor else Color(0xFF334155),
                  contentColor = Color.White
                ) {
                  Text(
                    text = "${dept.experimentCount}",
                    fontSize = 8.5.sp,
                    fontWeight = FontWeight.Bold
                  )
                }
              }
            ) {
              Icon(
                imageVector = dept.icon,
                contentDescription = dept.name,
                modifier = Modifier.size(22.dp)
              )
            }
          },
          label = {
            Text(
              text = dept.shortLabel,
              fontSize = 10.sp,
              fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis
            )
          },
          colors = NavigationRailItemDefaults.colors(
            selectedIconColor = Navy900,
            selectedTextColor = Color.White,
            indicatorColor = dept.accentColor,
            unselectedIconColor = Color(0xFF94A3B8),
            unselectedTextColor = Color(0xFF94A3B8)
          ),
          modifier = Modifier
            .padding(vertical = 4.dp)
            .testTag("navigation_rail_item_${dept.id}")
        )
      }

      Spacer(modifier = Modifier.weight(1f))

      // Bottom quick launcher on NavigationRail
      IconButton(
        onClick = onNavigateToFreeLab,
        modifier = Modifier
          .padding(bottom = 12.dp)
          .size(48.dp)
          .background(Color(0xFF1E293B), CircleShape)
          .testTag("nav_rail_sandbox_btn")
      ) {
        Icon(
          imageVector = Icons.Default.PlayArrow,
          contentDescription = "Sandbox",
          tint = Teal500,
          modifier = Modifier.size(20.dp)
        )
      }
    }

    // -------------------------------------------------------------
    // 2. Main Interactive Department Dashboard Pane
    // -------------------------------------------------------------
    Column(
      modifier = Modifier
        .weight(1f)
        .fillMaxHeight()
        .verticalScroll(rememberScrollState())
        .padding(14.dp)
        .testTag("dashboard_content_pane")
    ) {
      // Top Status Bar: Department Tag & Global Search
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier.fillMaxWidth()
      ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Box(
            modifier = Modifier
              .size(8.dp)
              .clip(CircleShape)
              .background(currentDept.accentColor)
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            text = "FACULTY OF SCIENCE • ${currentDept.name.uppercase()}",
            style = MaterialTheme.typography.labelSmall.copy(
              fontWeight = FontWeight.Bold,
              color = currentDept.accentColor,
              letterSpacing = 0.8.sp,
              fontSize = 10.sp
            )
          )
        }

        // Live Virtual Lab Status badge
        Box(
          modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(Color(0xFFE2E8F0))
            .padding(horizontal = 8.dp, vertical = 3.dp)
        ) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
              modifier = Modifier
                .size(6.dp)
                .clip(CircleShape)
                .background(Color(0xFF16A34A))
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
              text = "Live Virtual Lab",
              fontSize = 9.sp,
              fontWeight = FontWeight.Bold,
              color = Color(0xFF166534)
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(10.dp))

      // Department Hero Banner Card
      DepartmentHeroBanner(
        department = currentDept,
        onExploreClick = { activeTab = DashboardTab.CURRICULUM_LABS }
      )

      Spacer(modifier = Modifier.height(14.dp))

      // Tab Navigation within the Department
      Row(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        modifier = Modifier.fillMaxWidth()
      ) {
        DashboardTabButton(
          title = "Interactive Workbench",
          icon = Icons.Default.Tune,
          isSelected = activeTab == DashboardTab.WORKBENCH,
          onClick = { activeTab = DashboardTab.WORKBENCH },
          accentColor = currentDept.accentColor,
          modifier = Modifier.weight(1f)
        )
        DashboardTabButton(
          title = "Curriculum Labs (${departmentExperiments.size})",
          icon = Icons.Default.Science,
          isSelected = activeTab == DashboardTab.CURRICULUM_LABS,
          onClick = { activeTab = DashboardTab.CURRICULUM_LABS },
          accentColor = currentDept.accentColor,
          modifier = Modifier.weight(1f)
        )
        DashboardTabButton(
          title = "Apparatus & PPE",
          icon = Icons.Default.Security,
          isSelected = activeTab == DashboardTab.APPARATUS_PPE,
          onClick = { activeTab = DashboardTab.APPARATUS_PPE },
          accentColor = currentDept.accentColor,
          modifier = Modifier.weight(1f)
        )
        DashboardTabButton(
          title = "Viva Prep",
          icon = Icons.AutoMirrored.Filled.HelpOutline,
          isSelected = activeTab == DashboardTab.VIVA_PREP,
          onClick = { activeTab = DashboardTab.VIVA_PREP },
          accentColor = currentDept.accentColor,
          modifier = Modifier.weight(1f)
        )
        DashboardTabButton(
          title = "Progress",
          icon = Icons.AutoMirrored.Filled.TrendingUp,
          isSelected = activeTab == DashboardTab.PROGRESS_ANALYTICS,
          onClick = { activeTab = DashboardTab.PROGRESS_ANALYTICS },
          accentColor = currentDept.accentColor,
          modifier = Modifier.weight(1f)
        )
      }

      Spacer(modifier = Modifier.height(14.dp))

      // Tab Content Views
      when (activeTab) {
        DashboardTab.WORKBENCH -> {
          // Dynamic Interactive Simulation Widget based on selected department
          when (selectedDepartmentId.lowercase()) {
            "physics" -> {
              var physicsViewMode by remember { mutableIntStateOf(0) }
              Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                  modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xFFE2E8F0))
                    .padding(3.dp)
                ) {
                  Box(
                    modifier = Modifier
                      .weight(1f)
                      .height(48.dp)
                      .clip(RoundedCornerShape(8.dp))
                      .background(if (physicsViewMode == 0) Navy900 else Color.Transparent)
                      .clickable { physicsViewMode = 0 }
                      .testTag("physics_workbench_tab_mechanics"),
                    contentAlignment = Alignment.Center
                  ) {
                    Text(
                      text = "Mechanics Simulator",
                      style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = if (physicsViewMode == 0) Color.White else Navy900,
                        fontSize = 12.sp
                      )
                    )
                  }
                  Box(
                    modifier = Modifier
                      .weight(1f)
                      .height(48.dp)
                      .clip(RoundedCornerShape(8.dp))
                      .background(if (physicsViewMode == 1) Navy900 else Color.Transparent)
                      .clickable { physicsViewMode = 1 }
                      .testTag("physics_workbench_tab_optics"),
                    contentAlignment = Alignment.Center
                  ) {
                    Text(
                      text = "Snell Optics",
                      style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = if (physicsViewMode == 1) Color.White else Navy900,
                        fontSize = 12.sp
                      )
                    )
                  }
                }

                if (physicsViewMode == 0) {
                  PhysicsSimulatorEmbeddedModule()
                } else {
                  SnellOpticsSimWidget()
                }
              }
            }
            "chemistry" -> {
              var chemViewMode by remember { mutableStateOf(0) }
              Column {
                Row(
                  modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color(0xFFE2E8F0))
                    .padding(2.dp)
                ) {
                  Box(
                    modifier = Modifier
                      .weight(1.1f)
                      .clip(RoundedCornerShape(6.dp))
                      .background(if (chemViewMode == 0) Navy900 else Color.Transparent)
                      .clickable { chemViewMode = 0 }
                      .padding(vertical = 6.dp),
                    contentAlignment = Alignment.Center
                  ) {
                    Text(
                      text = "Simulation UI",
                      style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        color = if (chemViewMode == 0) Color.White else Navy900,
                        fontSize = 10.sp
                      )
                    )
                  }
                  Box(
                    modifier = Modifier
                      .weight(1f)
                      .clip(RoundedCornerShape(6.dp))
                      .background(if (chemViewMode == 1) Navy900 else Color.Transparent)
                      .clickable { chemViewMode = 1 }
                      .padding(vertical = 6.dp),
                    contentAlignment = Alignment.Center
                  ) {
                    Text(
                      text = "Lab Board",
                      style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        color = if (chemViewMode == 1) Color.White else Navy900,
                        fontSize = 10.sp
                      )
                    )
                  }
                  Box(
                    modifier = Modifier
                      .weight(1f)
                      .clip(RoundedCornerShape(6.dp))
                      .background(if (chemViewMode == 2) Navy900 else Color.Transparent)
                      .clickable { chemViewMode = 2 }
                      .padding(vertical = 6.dp),
                    contentAlignment = Alignment.Center
                  ) {
                    Text(
                      text = "Visualizer",
                      style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        color = if (chemViewMode == 2) Color.White else Navy900,
                        fontSize = 10.sp
                      )
                    )
                  }
                  Box(
                    modifier = Modifier
                      .weight(1f)
                      .clip(RoundedCornerShape(6.dp))
                      .background(if (chemViewMode == 3) Navy900 else Color.Transparent)
                      .clickable { chemViewMode = 3 }
                      .padding(vertical = 6.dp),
                    contentAlignment = Alignment.Center
                  ) {
                    Text(
                      text = "Collision",
                      style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        color = if (chemViewMode == 3) Color.White else Navy900,
                        fontSize = 10.sp
                      )
                    )
                  }
                }

                Spacer(modifier = Modifier.height(10.dp))

                when (chemViewMode) {
                  0 -> ChemistrySimulationUI(
                    onOpenNotebook = { onLaunchExperiment("simulation_kinetics_arrhenius") }
                  )
                  1 -> LaboratoryBoard()
                  2 -> ExperimentVisualizer()
                  else -> ReactionKineticsVisualizer()
                }
              }
            }
            "microbiology", "biology" -> {
              MicroscopeBiologyWidget()
            }
            else -> {
              // Department specific laboratory station for Pharma, Food, Forensics, Petroleum
              GenericDepartmentWorkbench(
                department = currentDept,
                onLaunchSample = {
                  val firstExp = departmentExperiments.firstOrNull()
                  if (firstExp != null) onLaunchExperiment(firstExp.id)
                }
              )
            }
          }
        }

        DashboardTab.CURRICULUM_LABS -> {
          // Search Bar & Difficulty Filters
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .background(Color.White, RoundedCornerShape(12.dp))
              .border(1.dp, BorderLight, RoundedCornerShape(12.dp))
              .padding(12.dp)
          ) {
            OutlinedTextField(
              value = searchQuery,
              onValueChange = { searchQuery = it },
              placeholder = { Text("Filter ${currentDept.name} experiments by title, aim, or reaction...", fontSize = 12.sp) },
              leadingIcon = {
                Icon(imageVector = Icons.Default.Search, contentDescription = null, tint = Color(0xFF64748B))
              },
              trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                  IconButton(onClick = { searchQuery = "" }) {
                    Icon(imageVector = Icons.Default.Clear, contentDescription = "Clear", tint = Color(0xFF64748B))
                  }
                }
              },
              singleLine = true,
              colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = currentDept.accentColor,
                unfocusedBorderColor = BorderLight
              ),
              shape = RoundedCornerShape(10.dp),
              modifier = Modifier
                .fillMaxWidth()
                .testTag("department_search_input")
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Difficulty Chips
            Row(
              horizontalArrangement = Arrangement.spacedBy(6.dp),
              verticalAlignment = Alignment.CenterVertically
            ) {
              Text(text = "Difficulty:", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Navy900)
              listOf(
                0 to "All Levels",
                1 to "Beginner",
                2 to "Intermediate",
                3 to "Advanced"
              ).forEach { (diffLevel, label) ->
                Box(
                  modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .background(if (selectedDifficultyFilter == diffLevel) currentDept.accentColor else Color(0xFFF1F5F9))
                    .clickable { selectedDifficultyFilter = diffLevel }
                    .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                  Text(
                    text = label,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Medium,
                    color = if (selectedDifficultyFilter == diffLevel) Color.White else Navy900
                  )
                }
              }
            }
          }

          Spacer(modifier = Modifier.height(12.dp))

          // List of experiments for this department
          if (departmentExperiments.isEmpty()) {
            Box(
              contentAlignment = Alignment.Center,
              modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 40.dp)
            ) {
              Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(imageVector = Icons.Default.Search, contentDescription = null, tint = Color(0xFF94A3B8), modifier = Modifier.size(36.dp))
                Spacer(modifier = Modifier.height(8.dp))
                Text("No experiments found matching '$searchQuery'", color = Color(0xFF64748B), fontSize = 13.sp)
              }
            }
          } else {
            departmentExperiments.forEach { exp ->
              DepartmentExperimentCard(
                experiment = exp,
                accentColor = currentDept.accentColor,
                isCompleted = completedIds.contains(exp.id),
                onLaunch = { onLaunchExperiment(exp.id) }
              )
              Spacer(modifier = Modifier.height(10.dp))
            }
          }
        }

        DashboardTab.APPARATUS_PPE -> {
          DepartmentApparatusSection(department = currentDept)
        }

        DashboardTab.VIVA_PREP -> {
          DepartmentVivaSection(departmentExperiments = departmentExperiments, accentColor = currentDept.accentColor)
        }

        DashboardTab.PROGRESS_ANALYTICS -> {
          DepartmentProgressChart(
            onDepartmentClick = { deptProgress ->
              selectedDepartmentId = deptProgress.departmentId
            }
          )
        }
      }

      Spacer(modifier = Modifier.height(20.dp))

      // -------------------------------------------------------------
      // Learn From MIT - Free Section on Main Dashboard
      // -------------------------------------------------------------
      LearnFromMitSection(
        departmentName = currentDept.name,
        modifier = Modifier.padding(bottom = 12.dp)
      )

      Spacer(modifier = Modifier.height(24.dp))
    }
  }
}

// -------------------------------------------------------------
// Component: Department Hero Banner
// -------------------------------------------------------------
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DepartmentHeroBanner(
  department: Department,
  onExploreClick: () -> Unit
) {
  Box(
    modifier = Modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(16.dp))
      .background(
        Brush.linearGradient(
          colors = listOf(Navy900, Navy800, department.accentColor.copy(alpha = 0.35f))
        )
      )
      .border(1.dp, department.accentColor.copy(alpha = 0.4f), RoundedCornerShape(16.dp))
      .padding(16.dp)
  ) {
    Column {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier.fillMaxWidth()
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = department.name,
            style = MaterialTheme.typography.headlineSmall.copy(
              fontWeight = FontWeight.Bold,
              color = Color.White
            )
          )
          Text(
            text = department.tagline,
            style = MaterialTheme.typography.bodySmall.copy(
              color = department.accentColor,
              fontWeight = FontWeight.SemiBold,
              fontSize = 11.5.sp
            )
          )
        }

        // Experiment count badge
        Box(
          contentAlignment = Alignment.Center,
          modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .background(department.accentColor.copy(alpha = 0.2f))
            .border(1.dp, department.accentColor, RoundedCornerShape(10.dp))
            .padding(horizontal = 12.dp, vertical = 6.dp)
        ) {
          Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
              text = "${department.experimentCount}",
              fontWeight = FontWeight.Black,
              color = Color.White,
              fontSize = 16.sp
            )
            Text(
              text = "Labs",
              fontWeight = FontWeight.Bold,
              color = department.accentColor,
              fontSize = 9.sp
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(8.dp))

      Text(
        text = department.description,
        style = MaterialTheme.typography.bodySmall.copy(
          color = Color(0xFFCBD5E1),
          fontSize = 11.5.sp,
          lineHeight = 16.sp
        )
      )

      Spacer(modifier = Modifier.height(10.dp))

      // Career Pathways Chips
      Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
          text = "Career Tracks: ",
          fontSize = 10.sp,
          fontWeight = FontWeight.Bold,
          color = Color(0xFF94A3B8)
        )
        FlowRow(
          horizontalArrangement = Arrangement.spacedBy(4.dp),
          verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
          department.careerOutcomes.forEach { career ->
            Box(
              modifier = Modifier
                .background(Color(0x33000000), RoundedCornerShape(4.dp))
                .border(0.5.dp, Color(0x44FFFFFF), RoundedCornerShape(4.dp))
                .padding(horizontal = 6.dp, vertical = 2.dp)
            ) {
              Text(text = career, fontSize = 9.sp, color = Color.White)
            }
          }
        }
      }
    }
  }
}

// -------------------------------------------------------------
// Component: Department Tab Button
// -------------------------------------------------------------
@Composable
private fun DashboardTabButton(
  title: String,
  icon: ImageVector,
  isSelected: Boolean,
  onClick: () -> Unit,
  accentColor: Color,
  modifier: Modifier = Modifier
) {
  Box(
    modifier = modifier
      .clip(RoundedCornerShape(8.dp))
      .background(if (isSelected) Navy900 else Color.White)
      .border(1.dp, if (isSelected) Navy900 else BorderLight, RoundedCornerShape(8.dp))
      .clickable { onClick() }
      .padding(vertical = 8.dp, horizontal = 4.dp),
    contentAlignment = Alignment.Center
  ) {
    Row(verticalAlignment = Alignment.CenterVertically) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint = if (isSelected) accentColor else Color(0xFF64748B),
        modifier = Modifier.size(14.dp)
      )
      Spacer(modifier = Modifier.width(4.dp))
      Text(
        text = title,
        style = MaterialTheme.typography.bodySmall.copy(
          fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
          color = if (isSelected) Color.White else Navy900,
          fontSize = 10.sp
        ),
        maxLines = 1,
        overflow = TextOverflow.Ellipsis
      )
    }
  }
}

// -------------------------------------------------------------
// Component: Experiment Card in Department
// -------------------------------------------------------------
@Composable
private fun DepartmentExperimentCard(
  experiment: Experiment,
  accentColor: Color,
  isCompleted: Boolean = false,
  onLaunch: () -> Unit
) {
  Card(
    colors = CardDefaults.cardColors(containerColor = Color.White),
    border = androidx.compose.foundation.BorderStroke(1.dp, BorderLight),
    shape = RoundedCornerShape(12.dp),
    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    modifier = Modifier
      .fillMaxWidth()
      .testTag("experiment_card_${experiment.id}")
  ) {
    Column(modifier = Modifier.padding(14.dp)) {
      Row(
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier.fillMaxWidth()
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = experiment.title,
            style = MaterialTheme.typography.titleMedium.copy(
              fontWeight = FontWeight.Bold,
              color = Navy900,
              fontSize = 14.sp
            )
          )
          Spacer(modifier = Modifier.height(2.dp))
          Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
              text = experiment.level,
              style = MaterialTheme.typography.labelSmall.copy(
                color = accentColor,
                fontWeight = FontWeight.Bold,
                fontSize = 10.sp
              )
            )
            Text(text = " • ", color = Color(0xFF94A3B8), fontSize = 10.sp)
            Icon(
              imageVector = Icons.Default.AccessTime,
              contentDescription = null,
              tint = Color(0xFF64748B),
              modifier = Modifier.size(11.dp)
            )
            Spacer(modifier = Modifier.width(3.dp))
            Text(
              text = "${experiment.durationMinutes} min",
              style = MaterialTheme.typography.labelSmall.copy(color = Color(0xFF64748B), fontSize = 10.sp)
            )
          }
        }

        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
          modifier = Modifier.padding(top = 2.dp)
        ) {
          if (isCompleted) {
            Box(
              contentAlignment = Alignment.Center,
              modifier = Modifier
                .size(18.dp)
                .clip(CircleShape)
                .background(Color(0xFF16A34A))
            ) {
              Icon(
                imageVector = Icons.Default.Check,
                contentDescription = "Completed",
                tint = Color.White,
                modifier = Modifier.size(12.dp)
              )
            }
          }
          // Difficulty Dots Indicator
          Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
            repeat(3) { index ->
              Box(
                modifier = Modifier
                  .size(6.dp)
                  .clip(CircleShape)
                  .background(
                    if (index < experiment.difficultyDots) accentColor else Color(0xFFE2E8F0)
                  )
              )
            }
          }
        }
      }

      Spacer(modifier = Modifier.height(6.dp))

      Text(
        text = experiment.aim,
        style = MaterialTheme.typography.bodySmall.copy(
          color = Color(0xFF475569),
          fontSize = 11.5.sp,
          lineHeight = 15.sp
        ),
        maxLines = 2,
        overflow = TextOverflow.Ellipsis
      )

      Spacer(modifier = Modifier.height(10.dp))

      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier.fillMaxWidth()
      ) {
        Text(
          text = "${experiment.steps.size} Procedural Steps",
          style = MaterialTheme.typography.labelSmall.copy(color = Color(0xFF64748B), fontSize = 10.sp)
        )

        Button(
          onClick = onLaunch,
          colors = ButtonDefaults.buttonColors(
            containerColor = Navy900,
            contentColor = Color.White
          ),
          shape = RoundedCornerShape(8.dp),
          modifier = Modifier
            .height(34.dp)
            .testTag("launch_experiment_${experiment.id}")
        ) {
          Icon(
            imageVector = Icons.Default.PlayArrow,
            contentDescription = null,
            tint = Teal500,
            modifier = Modifier.size(14.dp)
          )
          Spacer(modifier = Modifier.width(4.dp))
          Text(text = "Launch Lab", fontSize = 11.sp, fontWeight = FontWeight.Bold)
        }
      }
    }
  }
}

// -------------------------------------------------------------
// Component: Generic Department Station (Pharma, Food, Forensics, Petroleum)
// -------------------------------------------------------------
@Composable
private fun GenericDepartmentWorkbench(
  department: Department,
  onLaunchSample: () -> Unit
) {
  Card(
    colors = CardDefaults.cardColors(containerColor = Color.White),
    border = androidx.compose.foundation.BorderStroke(1.dp, BorderLight),
    shape = RoundedCornerShape(16.dp),
    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    modifier = Modifier.fillMaxWidth()
  ) {
    Column(modifier = Modifier.padding(16.dp)) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
          contentAlignment = Alignment.Center,
          modifier = Modifier
            .size(36.dp)
            .clip(CircleShape)
            .background(department.accentColor.copy(alpha = 0.15f))
        ) {
          Icon(imageVector = Icons.Default.Science, contentDescription = null, tint = department.accentColor)
        }
        Spacer(modifier = Modifier.width(10.dp))
        Column {
          Text(
            text = "${department.name} Analytical Workbench",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = Navy900)
          )
          Text(
            text = "Automated spectrophotometric & instrumentation protocols",
            style = MaterialTheme.typography.bodySmall.copy(color = Color(0xFF64748B), fontSize = 11.sp)
          )
        }
      }

      Spacer(modifier = Modifier.height(14.dp))

      Box(
        modifier = Modifier
          .fillMaxWidth()
          .height(180.dp)
          .clip(RoundedCornerShape(12.dp))
          .background(Color(0xFF0F172A))
          .padding(16.dp)
      ) {
        Column(
          verticalArrangement = Arrangement.Center,
          horizontalAlignment = Alignment.CenterHorizontally,
          modifier = Modifier.fillMaxSize()
        ) {
          Icon(
            imageVector = Icons.Default.Tune,
            contentDescription = null,
            tint = department.accentColor,
            modifier = Modifier.size(38.dp)
          )
          Spacer(modifier = Modifier.height(10.dp))
          Text(
            text = "Dedicated Apparatus: ${department.name}",
            color = Color.White,
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp
          )
          Text(
            text = "Calibrated digital sensors and precision glassware ready for execution.",
            color = Color(0xFF94A3B8),
            fontSize = 11.sp,
            modifier = Modifier.padding(top = 4.dp)
          )
        }
      }

      Spacer(modifier = Modifier.height(14.dp))

      Button(
        onClick = onLaunchSample,
        colors = ButtonDefaults.buttonColors(containerColor = Navy900),
        shape = RoundedCornerShape(10.dp),
        modifier = Modifier.fillMaxWidth()
      ) {
        Text("Launch Primary Simulation in ${department.name}", fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.width(6.dp))
        Icon(imageVector = Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(16.dp))
      }
    }
  }
}

// -------------------------------------------------------------
// Component: Apparatus & PPE Checklist Section
// -------------------------------------------------------------
@Composable
private fun DepartmentApparatusSection(department: Department) {
  val apparatusList = when (department.id.lowercase()) {
    "physics" -> listOf(
      "Precision Optical Bench (1.5 m with rail sliders)",
      "Collimated 532 nm Green Diode Laser (Class 2)",
      "Semicircular Crown Glass Prism (n = 1.520)",
      "Photogate Optical Timing Gate (0.1 ms resolution)",
      "Brass Pendulum Bobs (50 g, 100 g, 200 g)",
      "Digital DC Power Supply (0-30 V, 0-5 A)",
      "Acoustic Resonance Tube with water reservoir"
    )
    "chemistry" -> listOf(
      "50 mL Class-A Precision Burette (±0.05 mL tolerance)",
      "250 mL Pyrex Conical Erlenmeyer Flasks",
      "Digital pH / Oxidation-Reduction Potential (ORP) Probe",
      "Variable Magnetic Stirrer with PTFE Teflon bar",
      "Bunsen Burner with dual needle valve flame regulator",
      "25 mL Volumetric Transfer Pipettes"
    )
    "microbiology", "biology" -> listOf(
      "Compound Optical Light Microscope (10x, 40x, 100x Oil)",
      "Nichrome Inoculation Loops & Bunsen burner for flamed sterilization",
      "Sterile Petri Dishes with Nutrient Agar & MacConkey media",
      "Gram Stain Reagents: Crystal Violet, Iodine, 95% EtOH, Safranin",
      "Benchtop Digital Incubator (37.0 °C physiological regulation)"
    )
    else -> listOf(
      "UV-Visible Spectrophotometer (190 - 1100 nm scanning range)",
      "Digital Analytical Balance (0.0001 g precision)",
      "Constant Temperature Water Bath (±0.1 °C stability)",
      "Fume Hood with laminar airflow exhaust"
    )
  }

  var showSafetyModal by remember { mutableStateOf(false) }
  var isSafetyVerified by remember { mutableStateOf(false) }

  Column(modifier = Modifier.fillMaxWidth()) {
    // 1. Safety First Protocol Card
    SafetyFirstChecklistCard(
      departmentId = department.id,
      isCompleted = isSafetyVerified,
      onOpenChecklist = { showSafetyModal = true },
      modifier = Modifier.padding(bottom = 12.dp)
    )

    Card(
      colors = CardDefaults.cardColors(containerColor = Color.White),
      border = androidx.compose.foundation.BorderStroke(1.dp, BorderLight),
      shape = RoundedCornerShape(14.dp),
      modifier = Modifier.fillMaxWidth()
    ) {
      Column(modifier = Modifier.padding(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(imageVector = Icons.Default.Security, contentDescription = null, tint = department.accentColor)
          Spacer(modifier = Modifier.width(8.dp))
          Text(
            text = "Required Safety PPE & Equipment Certification",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = Navy900)
          )
        }

        Spacer(modifier = Modifier.height(12.dp))

        // PPE badges
        Row(
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          modifier = Modifier.fillMaxWidth()
        ) {
          PpeBadge("Nitrile Gloves", true, Modifier.weight(1f))
          PpeBadge("Safety Goggles", true, Modifier.weight(1f))
          PpeBadge("Lab Coat", true, Modifier.weight(1f))
          PpeBadge("Laser Shield", department.id == "physics", Modifier.weight(1f))
        }

      Spacer(modifier = Modifier.height(14.dp))

      Text(
        text = "AUTHORIZED APPARATUS INVENTORY",
        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, color = Color(0xFF64748B))
      )
      Spacer(modifier = Modifier.height(6.dp))

      apparatusList.forEach { app ->
        Row(
          verticalAlignment = Alignment.CenterVertically,
          modifier = Modifier.padding(vertical = 4.dp)
        ) {
          Icon(
            imageVector = Icons.Default.Check,
            contentDescription = null,
            tint = department.accentColor,
            modifier = Modifier.size(16.dp)
          )
          Spacer(modifier = Modifier.width(8.dp))
          Text(text = app, fontSize = 12.sp, color = Navy900)
        }
      }
    }
  }

  if (showSafetyModal) {
    SafetyFirstChecklistModal(
      departmentId = department.id,
      onDismiss = { showSafetyModal = false },
      onProceedToWorkspace = { _, _ ->
        isSafetyVerified = true
        showSafetyModal = false
      }
    )
  }
}
}

@Composable
private fun PpeBadge(name: String, required: Boolean, modifier: Modifier = Modifier) {
  Box(
    modifier = modifier
      .background(if (required) Color(0xFFEFF6FF) else Color(0xFFF1F5F9), RoundedCornerShape(8.dp))
      .border(1.dp, if (required) Color(0xFF93C5FD) else BorderLight, RoundedCornerShape(8.dp))
      .padding(vertical = 8.dp, horizontal = 4.dp),
    contentAlignment = Alignment.Center
  ) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
      Icon(
        imageVector = if (required) Icons.Default.Check else Icons.Default.Clear,
        contentDescription = null,
        tint = if (required) Color(0xFF2563EB) else Color(0xFF94A3B8),
        modifier = Modifier.size(14.dp)
      )
      Spacer(modifier = Modifier.height(2.dp))
      Text(
        text = name,
        fontSize = 9.sp,
        fontWeight = FontWeight.Bold,
        color = if (required) Color(0xFF1E40AF) else Color(0xFF64748B)
      )
    }
  }
}

// -------------------------------------------------------------
// Component: Viva Voce Exam Prep Section
// -------------------------------------------------------------
@Composable
private fun DepartmentVivaSection(departmentExperiments: List<Experiment>, accentColor: Color) {
  val allQuestions = remember(departmentExperiments) {
    departmentExperiments.flatMap { it.vivaQuestions }
  }

  Column(modifier = Modifier.fillMaxWidth()) {
    Text(
      text = "Viva Voce Oral Exam Flashcards (${allQuestions.size} Questions)",
      style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = Navy900)
    )
    Spacer(modifier = Modifier.height(8.dp))

    allQuestions.take(8).forEach { q ->
      var isRevealed by remember { mutableStateOf(false) }

      Card(
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = androidx.compose.foundation.BorderStroke(1.dp, BorderLight),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
          .fillMaxWidth()
          .padding(vertical = 4.dp)
          .clickable { isRevealed = !isRevealed }
      ) {
        Column(modifier = Modifier.padding(14.dp)) {
          Row(
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
          ) {
            Text(
              text = q.question,
              fontWeight = FontWeight.Bold,
              fontSize = 12.5.sp,
              color = Navy900,
              modifier = Modifier.weight(1f)
            )
            Icon(
              imageVector = if (isRevealed) Icons.Default.Visibility else Icons.AutoMirrored.Filled.HelpOutline,
              contentDescription = null,
              tint = accentColor,
              modifier = Modifier.size(18.dp)
            )
          }

          AnimatedVisibility(visible = isRevealed) {
            Column(modifier = Modifier.padding(top = 8.dp)) {
              Box(
                modifier = Modifier
                  .fillMaxWidth()
                  .background(Color(0xFFF1F5F9), RoundedCornerShape(8.dp))
                  .padding(10.dp)
              ) {
                Text(
                  text = q.answer,
                  fontSize = 11.5.sp,
                  color = Color(0xFF334155),
                  lineHeight = 16.sp
                )
              }
            }
          }
        }
      }
    }
  }
}
