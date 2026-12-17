package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DonutLarge
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Radar
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.DepartmentsData
import com.example.ui.theme.BorderLight
import com.example.ui.theme.DeptBiology
import com.example.ui.theme.DeptChemistry
import com.example.ui.theme.DeptFood
import com.example.ui.theme.DeptForensic
import com.example.ui.theme.DeptPharma
import com.example.ui.theme.DeptPhysics
import com.example.ui.theme.Navy800
import com.example.ui.theme.Navy900
import com.example.ui.theme.Teal500
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Recharts visualization modes supported by the component.
 */
enum class RechartsChartType(val displayName: String, val icon: ImageVector) {
  RADIAL_BAR("Radial Bar", Icons.Default.DonutLarge),
  BAR_CHART("Bar Chart", Icons.Default.BarChart),
  RADAR_CHART("Radar Web", Icons.Default.Radar)
}

/**
 * Data item representing the user's progress in a scientific department.
 */
data class DepartmentProgressData(
  val departmentId: String,
  val name: String,
  val shortLabel: String,
  val color: Color,
  val progressPercent: Float, // 0f to 100f
  val completedCount: Int,
  val totalCount: Int,
  val averageScore: Int,
  val keyCompetencies: List<String>
)

/**
 * Default simulated progress across the 6 core scientific departments.
 */
val DefaultSixDepartmentProgress: List<DepartmentProgressData> = listOf(
  DepartmentProgressData(
    departmentId = "physics",
    name = "Physics",
    shortLabel = "Physics",
    color = DeptPhysics,
    progressPercent = 83.3f, // 5 of 6
    completedCount = 5,
    totalCount = 6,
    averageScore = 92,
    keyCompetencies = listOf("Snell's Refraction", "Harmonic Oscillation", "Ohm's Law", "Photoelectric Effect")
  ),
  DepartmentProgressData(
    departmentId = "chemistry",
    name = "Chemistry",
    shortLabel = "Chemistry",
    color = DeptChemistry,
    progressPercent = 73.3f, // 11 of 15
    completedCount = 11,
    totalCount = 15,
    averageScore = 88,
    keyCompetencies = listOf("Redox Titration", "Arrhenius Kinetics", "Equilibrium Le Chatelier", "Buffer Capacity")
  ),
  DepartmentProgressData(
    departmentId = "microbiology",
    name = "Biology & Microbiology",
    shortLabel = "Biology",
    color = DeptBiology,
    progressPercent = 60.0f, // 6 of 10
    completedCount = 6,
    totalCount = 10,
    averageScore = 85,
    keyCompetencies = listOf("Gram Staining", "Aseptic Streak Isolation", "Kirby-Bauer Halo Assay", "Bacterial Growth")
  ),
  DepartmentProgressData(
    departmentId = "pharma",
    name = "Pharmaceutical Sciences",
    shortLabel = "Pharma",
    color = DeptPharma,
    progressPercent = 50.0f, // 3 of 6
    completedCount = 3,
    totalCount = 6,
    averageScore = 79,
    keyCompetencies = listOf("USP Dissolution Profiling", "Aspirin Synthesis", "Beer-Lambert UV Assay")
  ),
  DepartmentProgressData(
    departmentId = "food",
    name = "Food Technology",
    shortLabel = "Food Tech",
    color = DeptFood,
    progressPercent = 66.7f, // 4 of 6
    completedCount = 4,
    totalCount = 6,
    averageScore = 90,
    keyCompetencies = listOf("Vitamin C Titration", "Milk Adulteration Assay", "Biuret Peptide Analysis")
  ),
  DepartmentProgressData(
    departmentId = "forensic",
    name = "Forensic Science",
    shortLabel = "Forensics",
    color = DeptForensic,
    progressPercent = 83.3f, // 5 of 6
    completedCount = 5,
    totalCount = 6,
    averageScore = 94,
    keyCompetencies = listOf("Luminol Chemiluminescence", "Latent Fingerprints", "Toxicology Spot Testing")
  )
)

/**
 * Recharts-inspired data visualization component for displaying user progress
 * across the 6 scientific departments with interactive RadialBarChart, BarChart,
 * and RadarChart Canvas visualizations, legends, and detailed tooltips.
 */
@Composable
fun DepartmentProgressChart(
  modifier: Modifier = Modifier,
  departmentsProgress: List<DepartmentProgressData> = DefaultSixDepartmentProgress,
  onDepartmentClick: ((DepartmentProgressData) -> Unit)? = null,
  initialChartType: RechartsChartType = RechartsChartType.RADIAL_BAR
) {
  var selectedChartType by remember { mutableStateOf(initialChartType) }
  var selectedDepartmentId by remember {
    mutableStateOf(departmentsProgress.firstOrNull()?.departmentId ?: "physics")
  }

  // Animation trigger on load / change
  var animationTarget by remember { mutableStateOf(0f) }
  LaunchedEffect(Unit) {
    animationTarget = 1f
  }
  val animProgress by animateFloatAsState(
    targetValue = animationTarget,
    animationSpec = tween(durationMillis = 1000, easing = FastOutSlowInEasing),
    label = "recharts_anim"
  )

  val activeDepartment = departmentsProgress.find { it.departmentId == selectedDepartmentId }
    ?: departmentsProgress.first()

  // Calculate overall progress across the 6 scientific departments
  val overallCompleted = departmentsProgress.sumOf { it.completedCount }
  val overallTotal = departmentsProgress.sumOf { it.totalCount }
  val overallProgressPercent = if (overallTotal > 0) {
    (overallCompleted.toFloat() / overallTotal.toFloat()) * 100f
  } else 0f
  val overallAverageScore = if (departmentsProgress.isNotEmpty()) {
    departmentsProgress.map { it.averageScore }.average().toInt()
  } else 0

  Card(
    modifier = modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(16.dp))
      .border(1.dp, BorderLight, RoundedCornerShape(16.dp))
      .testTag("department_progress_chart"),
    colors = CardDefaults.cardColors(containerColor = Color.White),
    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(16.dp)
    ) {
      // ---------------------------------------------------------------------
      // 1. RECHARTS HEADER: Title & Chart Type Selector
      // ---------------------------------------------------------------------
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
              .size(36.dp)
              .clip(CircleShape)
              .background(Navy900)
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Filled.TrendingUp,
              contentDescription = "Progress Analytics",
              tint = Teal500,
              modifier = Modifier.size(20.dp)
            )
          }
          Spacer(modifier = Modifier.width(10.dp))
          Column {
            Text(
              text = "SCIENTIFIC CURRICULUM PROGRESS",
              style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.Bold,
                color = Navy900,
                letterSpacing = 0.5.sp
              )
            )
            Text(
              text = "Progress across 6 Science Departments • ${departmentsProgress.size} Departments",
              style = MaterialTheme.typography.bodySmall.copy(
                color = Color(0xFF64748B),
                fontSize = 11.sp
              )
            )
          }
        }

        // Overall Faculty Score Badge
        Surface(
          color = Color(0xFFF0FDF4),
          shape = RoundedCornerShape(20.dp),
          border = BorderStroke(1.dp, Color(0xFF86EFAC))
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
          ) {
            Icon(
              imageVector = Icons.Default.CheckCircle,
              contentDescription = null,
              tint = Color(0xFF16A34A),
              modifier = Modifier.size(12.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
              text = "${overallProgressPercent.toInt()}% COMPLETE",
              style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.Bold,
                color = Color(0xFF15803D),
                fontSize = 10.sp
              )
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(14.dp))

      // ---------------------------------------------------------------------
      // 2. RECHARTS MODE SELECTOR TABS
      // ---------------------------------------------------------------------
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .clip(RoundedCornerShape(10.dp))
          .background(Color(0xFFF1F5F9))
          .padding(3.dp)
          .testTag("progress_chart_view_mode_selector"),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
      ) {
        RechartsChartType.values().forEach { chartType ->
          val isSelected = selectedChartType == chartType
          val tabTag = when (chartType) {
            RechartsChartType.RADIAL_BAR -> "progress_chart_radial_tab"
            RechartsChartType.BAR_CHART -> "progress_chart_bar_tab"
            RechartsChartType.RADAR_CHART -> "progress_chart_radar_tab"
          }

          Box(
            modifier = Modifier
              .weight(1f)
              .height(40.dp)
              .clip(RoundedCornerShape(8.dp))
              .background(if (isSelected) Navy900 else Color.Transparent)
              .clickable { selectedChartType = chartType }
              .padding(horizontal = 6.dp)
              .testTag(tabTag),
            contentAlignment = Alignment.Center
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.Center
            ) {
              Icon(
                imageVector = chartType.icon,
                contentDescription = null,
                tint = if (isSelected) Teal500 else Color(0xFF64748B),
                modifier = Modifier.size(14.dp)
              )
              Spacer(modifier = Modifier.width(5.dp))
              Text(
                text = chartType.displayName,
                style = MaterialTheme.typography.labelSmall.copy(
                  fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                  color = if (isSelected) Color.White else Color(0xFF475569),
                  fontSize = 11.sp
                )
              )
            }
          }
        }
      }

      Spacer(modifier = Modifier.height(12.dp))

      // ---------------------------------------------------------------------
      // 3. MAIN CANVAS DATA VISUALIZATION
      // ---------------------------------------------------------------------
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .height(240.dp)
          .clip(RoundedCornerShape(14.dp))
          .background(Color(0xFF0F172A))
          .border(1.dp, Color(0xFF1E293B), RoundedCornerShape(14.dp))
          .testTag("department_progress_canvas")
      ) {
        when (selectedChartType) {
          RechartsChartType.RADIAL_BAR -> {
            RechartsRadialBarCanvas(
              departments = departmentsProgress,
              animProgress = animProgress,
              selectedId = selectedDepartmentId,
              onSelectDepartment = { deptId ->
                selectedDepartmentId = deptId
                departmentsProgress.find { it.departmentId == deptId }?.let { onDepartmentClick?.invoke(it) }
              },
              overallPercent = overallProgressPercent
            )
          }
          RechartsChartType.BAR_CHART -> {
            RechartsBarChartCanvas(
              departments = departmentsProgress,
              animProgress = animProgress,
              selectedId = selectedDepartmentId,
              onSelectDepartment = { deptId ->
                selectedDepartmentId = deptId
                departmentsProgress.find { it.departmentId == deptId }?.let { onDepartmentClick?.invoke(it) }
              }
            )
          }
          RechartsChartType.RADAR_CHART -> {
            RechartsRadarChartCanvas(
              departments = departmentsProgress,
              animProgress = animProgress,
              selectedId = selectedDepartmentId,
              onSelectDepartment = { deptId ->
                selectedDepartmentId = deptId
                departmentsProgress.find { it.departmentId == deptId }?.let { onDepartmentClick?.invoke(it) }
              }
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(12.dp))

      // ---------------------------------------------------------------------
      // 4. RECHARTS-STYLE INTERACTIVE TOOLTIP CARD
      // ---------------------------------------------------------------------
      Surface(
        color = Color(0xFFF8FAFC),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, activeDepartment.color.copy(alpha = 0.5f)),
        modifier = Modifier
          .fillMaxWidth()
          .testTag("department_progress_tooltip")
      ) {
        Column(modifier = Modifier.padding(14.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Box(
                modifier = Modifier
                  .size(10.dp)
                  .clip(CircleShape)
                  .background(activeDepartment.color)
              )
              Spacer(modifier = Modifier.width(8.dp))
              Text(
                text = activeDepartment.name,
                style = MaterialTheme.typography.titleSmall.copy(
                  fontWeight = FontWeight.Bold,
                  color = Navy900,
                  fontSize = 13.sp
                )
              )
            }

            Surface(
              color = activeDepartment.color.copy(alpha = 0.15f),
              shape = RoundedCornerShape(8.dp)
            ) {
              Text(
                text = "${String.format(Locale.US, "%.1f", activeDepartment.progressPercent)}% COMPLETED",
                style = MaterialTheme.typography.labelSmall.copy(
                  fontWeight = FontWeight.Bold,
                  color = activeDepartment.color,
                  fontFamily = FontFamily.Monospace,
                  fontSize = 11.sp
                ),
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
              )
            }
          }

          Spacer(modifier = Modifier.height(8.dp))

          // Progress Track Bar
          Box(
            modifier = Modifier
              .fillMaxWidth()
              .height(8.dp)
              .clip(RoundedCornerShape(4.dp))
              .background(Color(0xFFE2E8F0))
          ) {
            Box(
              modifier = Modifier
                .fillMaxWidth(fraction = (activeDepartment.progressPercent / 100f).coerceIn(0f, 1f))
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(
                  Brush.horizontalGradient(
                    colors = listOf(activeDepartment.color, activeDepartment.color.copy(alpha = 0.7f))
                  )
                )
            )
          }

          Spacer(modifier = Modifier.height(8.dp))

          // Metrics Summary Row
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
          ) {
            Text(
              text = "Labs Completed: ${activeDepartment.completedCount} / ${activeDepartment.totalCount}",
              style = MaterialTheme.typography.bodySmall.copy(
                color = Color(0xFF64748B),
                fontSize = 11.sp
              )
            )
            Text(
              text = "Assessment Avg: ${activeDepartment.averageScore}%",
              style = MaterialTheme.typography.bodySmall.copy(
                fontWeight = FontWeight.SemiBold,
                color = Navy900,
                fontSize = 11.sp
              )
            )
          }

          Spacer(modifier = Modifier.height(6.dp))

          // Competencies Chips
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
          ) {
            activeDepartment.keyCompetencies.take(3).forEach { competency ->
              Box(
                modifier = Modifier
                  .clip(RoundedCornerShape(4.dp))
                  .background(Color.White)
                  .border(1.dp, BorderLight, RoundedCornerShape(4.dp))
                  .padding(horizontal = 6.dp, vertical = 2.dp)
              ) {
                Text(
                  text = competency,
                  style = MaterialTheme.typography.bodySmall.copy(
                    fontSize = 9.sp,
                    color = Color(0xFF475569)
                  ),
                  maxLines = 1
                )
              }
            }
          }
        }
      }

      Spacer(modifier = Modifier.height(12.dp))

      // ---------------------------------------------------------------------
      // 5. RECHARTS-STYLE INTERACTIVE LEGEND ROW
      // ---------------------------------------------------------------------
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .testTag("department_progress_legend"),
        horizontalArrangement = Arrangement.SpaceBetween
      ) {
        departmentsProgress.forEach { dept ->
          val isSelected = dept.departmentId == selectedDepartmentId
          Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
              .clip(RoundedCornerShape(6.dp))
              .background(if (isSelected) dept.color.copy(alpha = 0.15f) else Color.Transparent)
              .clickable {
                selectedDepartmentId = dept.departmentId
                onDepartmentClick?.invoke(dept)
              }
              .padding(horizontal = 4.dp, vertical = 4.dp)
          ) {
            Box(
              modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(dept.color)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
              text = dept.shortLabel,
              style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                color = if (isSelected) Navy900 else Color(0xFF64748B),
                fontSize = 9.5.sp
              )
            )
          }
        }
      }
    }
  }
}

// -----------------------------------------------------------------------------
// RECHARTS VISUALIZATION 1: RADIAL BAR CHART CANVAS
// -----------------------------------------------------------------------------
@Composable
private fun RechartsRadialBarCanvas(
  departments: List<DepartmentProgressData>,
  animProgress: Float,
  selectedId: String,
  onSelectDepartment: (String) -> Unit,
  overallPercent: Float
) {
  Canvas(
    modifier = Modifier
      .fillMaxSize()
      .padding(12.dp)
  ) {
    val canvasW = size.width
    val canvasH = size.height
    val center = Offset(canvasW / 2f, canvasH / 2f)
    val maxRadius = (minOf(canvasW, canvasH) / 2f) - 10f

    val ringCount = departments.size
    val ringStroke = 9f
    val ringSpacing = (maxRadius * 0.72f) / ringCount

    // Draw central overall faculty score
    drawCircle(
      color = Color(0xFF1E293B),
      radius = maxRadius * 0.28f,
      center = center
    )

    // Render concentric department progress rings from outermost to innermost
    departments.forEachIndexed { index, dept ->
      val radius = maxRadius - (index * ringSpacing)
      val isSelected = dept.departmentId == selectedId
      val animatedSweep = (dept.progressPercent / 100f) * 360f * animProgress

      // 1. Background Track Arc (Recharts `<RadialBar background={{ fill: '#334155' }}/>`)
      drawCircle(
        color = Color(0xFF334155).copy(alpha = 0.35f),
        radius = radius,
        center = center,
        style = Stroke(width = ringStroke, cap = StrokeCap.Round)
      )

      // 2. Active Progress Arc
      val arcStroke = if (isSelected) ringStroke + 3f else ringStroke
      val arcColor = if (isSelected) dept.color else dept.color.copy(alpha = 0.9f)

      val arcRect = Size(radius * 2f, radius * 2f)
      val topLeft = Offset(center.x - radius, center.y - radius)

      drawArc(
        color = arcColor,
        startAngle = -90f,
        sweepAngle = animatedSweep,
        useCenter = false,
        topLeft = topLeft,
        size = arcRect,
        style = Stroke(width = arcStroke, cap = StrokeCap.Round)
      )

      // Active tip indicator dot
      if (animatedSweep > 5f) {
        val angleRad = ((-90f + animatedSweep) * PI / 180.0).toFloat()
        val dotX = center.x + radius * cos(angleRad)
        val dotY = center.y + radius * sin(angleRad)
        drawCircle(
          color = Color.White,
          radius = 3.5f,
          center = Offset(dotX, dotY)
        )
      }
    }
  }
}

// -----------------------------------------------------------------------------
// RECHARTS VISUALIZATION 2: CARTESIAN BAR CHART CANVAS
// -----------------------------------------------------------------------------
@Composable
private fun RechartsBarChartCanvas(
  departments: List<DepartmentProgressData>,
  animProgress: Float,
  selectedId: String,
  onSelectDepartment: (String) -> Unit
) {
  Canvas(
    modifier = Modifier
      .fillMaxSize()
      .padding(14.dp)
  ) {
    val canvasW = size.width
    val canvasH = size.height

    val marginL = 36f
    val marginR = canvasW - 16f
    val marginT = 20f
    val marginB = canvasH - 30f
    val plotW = marginR - marginL
    val plotH = marginB - marginT

    // 1. Cartesian Gridlines (Recharts `<CartesianGrid strokeDasharray="3 3"/>`)
    val gridSteps = 4
    for (i in 0..gridSteps) {
      val y = marginB - (i.toFloat() / gridSteps * plotH)
      drawLine(
        color = Color(0xFF334155),
        start = Offset(marginL, y),
        end = Offset(marginR, y),
        strokeWidth = 1f,
        pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 6f))
      )
    }

    // 2. Reference Line: 70% Benchmark (Recharts `<ReferenceLine y={70}/>`)
    val benchY = marginB - (0.70f * plotH)
    drawLine(
      color = Color(0xFFF59E0B).copy(alpha = 0.6f),
      start = Offset(marginL, benchY),
      end = Offset(marginR, benchY),
      strokeWidth = 1.5f,
      pathEffect = PathEffect.dashPathEffect(floatArrayOf(4f, 4f))
    )

    // 3. Render Vertical Rounded Bars
    val barCount = departments.size
    val groupSlot = plotW / barCount
    val barWidth = (groupSlot * 0.58f).coerceIn(16f, 32f)

    departments.forEachIndexed { i, dept ->
      val isSelected = dept.departmentId == selectedId
      val barH = (dept.progressPercent / 100f) * plotH * animProgress
      val barX = marginL + (i * groupSlot) + ((groupSlot - barWidth) / 2f)
      val barY = marginB - barH

      // Bar Background Track
      drawRoundRect(
        color = Color(0xFF1E293B),
        topLeft = Offset(barX, marginT),
        size = Size(barWidth, plotH),
        cornerRadius = CornerRadius(6f, 6f)
      )

      // Animated Filled Bar
      drawRoundRect(
        brush = Brush.verticalGradient(
          colors = listOf(
            dept.color,
            dept.color.copy(alpha = if (isSelected) 0.9f else 0.7f)
          ),
          startY = barY,
          endY = marginB
        ),
        topLeft = Offset(barX, barY),
        size = Size(barWidth, barH),
        cornerRadius = CornerRadius(6f, 6f)
      )

      // Bar Highlight border if selected
      if (isSelected) {
        drawRoundRect(
          color = Color.White,
          topLeft = Offset(barX - 1.5f, barY - 1.5f),
          size = Size(barWidth + 3f, barH + 3f),
          cornerRadius = CornerRadius(7f, 7f),
          style = Stroke(width = 2f)
        )
      }
    }
  }
}

// -----------------------------------------------------------------------------
// RECHARTS VISUALIZATION 3: RADAR / SPIDER CHART CANVAS
// -----------------------------------------------------------------------------
@Composable
private fun RechartsRadarChartCanvas(
  departments: List<DepartmentProgressData>,
  animProgress: Float,
  selectedId: String,
  onSelectDepartment: (String) -> Unit
) {
  Canvas(
    modifier = Modifier
      .fillMaxSize()
      .padding(12.dp)
  ) {
    val canvasW = size.width
    val canvasH = size.height
    val center = Offset(canvasW / 2f, canvasH / 2f)
    val maxRadius = (minOf(canvasW, canvasH) / 2f) - 16f

    val count = departments.size
    if (count < 3) return@Canvas
    val angleStep = (2f * PI.toFloat()) / count

    // 1. Polar Grid Webs (Recharts `<PolarGrid/>`)
    val gridLevels = 4
    for (level in 1..gridLevels) {
      val r = (level.toFloat() / gridLevels) * maxRadius
      val webPath = Path()
      for (i in 0 until count) {
        val angle = (-PI.toFloat() / 2f) + (i * angleStep)
        val x = center.x + r * cos(angle)
        val y = center.y + r * sin(angle)
        if (i == 0) webPath.moveTo(x, y) else webPath.lineTo(x, y)
      }
      webPath.close()
      drawPath(
        path = webPath,
        color = Color(0xFF334155),
        style = Stroke(width = 1f)
      )
    }

    // 2. Polar Spokes
    for (i in 0 until count) {
      val angle = (-PI.toFloat() / 2f) + (i * angleStep)
      val x = center.x + maxRadius * cos(angle)
      val y = center.y + maxRadius * sin(angle)
      drawLine(
        color = Color(0xFF334155),
        start = center,
        end = Offset(x, y),
        strokeWidth = 1f
      )
    }

    // 3. User Progress Radar Polygon (Recharts `<Radar/>`)
    val polygonPath = Path()
    val points = mutableListOf<Offset>()

    for (i in 0 until count) {
      val dept = departments[i]
      val fraction = (dept.progressPercent / 100f) * animProgress
      val r = fraction * maxRadius
      val angle = (-PI.toFloat() / 2f) + (i * angleStep)
      val px = center.x + r * cos(angle)
      val py = center.y + r * sin(angle)
      val pt = Offset(px, py)
      points.add(pt)

      if (i == 0) polygonPath.moveTo(px, py) else polygonPath.lineTo(px, py)
    }
    polygonPath.close()

    // Shaded Translucent Fill
    drawPath(
      path = polygonPath,
      brush = Brush.radialGradient(
        colors = listOf(Teal500.copy(alpha = 0.5f), Teal500.copy(alpha = 0.15f)),
        center = center,
        radius = maxRadius
      ),
      style = Fill
    )

    // Outer Polygon Stroke
    drawPath(
      path = polygonPath,
      color = Teal500,
      style = Stroke(width = 2.5f)
    )

    // 4. Vertex Node Dots (Recharts `<PolarAngleAxis/>`)
    points.forEachIndexed { i, pt ->
      val dept = departments[i]
      val isSelected = dept.departmentId == selectedId

      drawCircle(
        color = dept.color,
        radius = if (isSelected) 6f else 4f,
        center = pt
      )
      drawCircle(
        color = Color.White,
        radius = if (isSelected) 3f else 2f,
        center = pt
      )
    }
  }
}

/**
 * Convenient alias component for RechartsProgressVisualizer.
 */
@Composable
fun RechartsDepartmentProgressVisualizer(
  modifier: Modifier = Modifier,
  departmentsProgress: List<DepartmentProgressData> = DefaultSixDepartmentProgress,
  onDepartmentClick: ((DepartmentProgressData) -> Unit)? = null
) {
  DepartmentProgressChart(
    modifier = modifier.testTag("recharts_progress_visualizer"),
    departmentsProgress = departmentsProgress,
    onDepartmentClick = onDepartmentClick
  )
}
