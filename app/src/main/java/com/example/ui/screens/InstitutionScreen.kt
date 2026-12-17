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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.AssignmentTurnedIn
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import com.example.data.StudentsData
import com.example.data.model.StudentRecord
import com.example.ui.theme.BorderLight
import com.example.ui.theme.Navy800
import com.example.ui.theme.Navy900
import com.example.ui.theme.Teal500

@Composable
fun InstitutionScreen() {
  var selectedClass by remember { mutableStateOf(StudentsData.classes.first()) }
  var searchQuery by remember { mutableStateOf("") }

  val classStudents = remember(selectedClass, searchQuery) {
    val filtered = StudentsData.getByClass(selectedClass)
    if (searchQuery.isNotBlank()) {
      filtered.filter { it.name.lowercase().contains(searchQuery.lowercase()) }
    } else {
      filtered
    }
  }

  // Calculate cohort KPIs
  val avgScore = remember(classStudents) {
    if (classStudents.isNotEmpty()) classStudents.map { it.averageScore }.average() else 0.0
  }
  val avgCompletion = remember(classStudents) {
    if (classStudents.isNotEmpty()) classStudents.map { it.completionRate.toDouble() }.average() * 100 else 0.0
  }
  val atRiskCount = remember(classStudents) {
    classStudents.count { it.averageScore < 75.0 }
  }

  Column(
    modifier = Modifier
      .fillMaxSize()
      .background(Color(0xFFF8FAFC))
      .testTag("institution_screen")
  ) {
    // Header with Demo tag
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .background(Color.White)
        .border(androidx.compose.foundation.BorderStroke(1.dp, BorderLight))
        .padding(horizontal = 16.dp, vertical = 14.dp)
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier.fillMaxWidth()
      ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(imageVector = Icons.Default.School, contentDescription = null, tint = Teal500, modifier = Modifier.size(24.dp))
          Spacer(modifier = Modifier.width(8.dp))
          Column {
            Text(
              text = "Institution Analytics & Gradebook",
              style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = Navy900)
            )
            Text(
              text = "Cohort Performance Tracking across 48 Students",
              style = MaterialTheme.typography.bodySmall.copy(color = Color(0xFF64748B), fontSize = 11.sp)
            )
          }
        }

        Box(
          modifier = Modifier
            .background(Color(0xFFFEF3C7), RoundedCornerShape(12.dp))
            .padding(horizontal = 8.dp, vertical = 4.dp)
        ) {
          Text("Demo Data", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFFB45309))
        }
      }
    }

    // Class selection chips
    LazyRow(
      horizontalArrangement = Arrangement.spacedBy(8.dp),
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 16.dp, vertical = 10.dp)
    ) {
      items(StudentsData.classes) { cls ->
        val isSelected = selectedClass == cls
        Box(
          modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(if (isSelected) Navy900 else Color.White)
            .border(1.dp, if (isSelected) Navy900 else BorderLight, RoundedCornerShape(20.dp))
            .clickable { selectedClass = cls }
            .padding(horizontal = 14.dp, vertical = 6.dp)
        ) {
          Text(
            text = cls,
            style = MaterialTheme.typography.bodySmall.copy(
              fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
              color = if (isSelected) Color.White else Color(0xFF334155),
              fontSize = 12.sp
            )
          )
        }
      }
    }

    LazyColumn(
      modifier = Modifier
        .fillMaxSize()
        .padding(horizontal = 16.dp)
    ) {
      // KPI Metric Cards
      item {
        Row(
          horizontalArrangement = Arrangement.spacedBy(10.dp),
          modifier = Modifier.fillMaxWidth()
        ) {
          KpiCard(
            title = "AVG SCORE",
            value = "${String.format("%.1f", avgScore)}%",
            icon = Icons.AutoMirrored.Filled.TrendingUp,
            accent = Teal500,
            modifier = Modifier.weight(1f)
          )
          KpiCard(
            title = "COMPLETION",
            value = "${avgCompletion.toInt()}%",
            icon = Icons.Default.AssignmentTurnedIn,
            accent = Color(0xFF2563EB),
            modifier = Modifier.weight(1f)
          )
          KpiCard(
            title = "AT RISK (<75%)",
            value = "$atRiskCount",
            icon = Icons.Default.Group,
            accent = if (atRiskCount > 0) Color(0xFFDC2626) else Color(0xFF16A34A),
            modifier = Modifier.weight(1f)
          )
        }
        Spacer(modifier = Modifier.height(14.dp))
      }

      // Search student bar
      item {
        OutlinedTextField(
          value = searchQuery,
          onValueChange = { searchQuery = it },
          placeholder = { Text("Filter student by name...", fontSize = 12.sp) },
          leadingIcon = { Icon(imageVector = Icons.Default.Search, contentDescription = null, tint = Color(0xFF64748B)) },
          singleLine = true,
          shape = RoundedCornerShape(10.dp),
          modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(10.dp))
      }

      // Student Roster
      items(classStudents) { student ->
        StudentRowCard(student)
        Spacer(modifier = Modifier.height(6.dp))
      }
    }
  }
}

@Composable
private fun KpiCard(
  title: String,
  value: String,
  icon: androidx.compose.ui.graphics.vector.ImageVector,
  accent: Color,
  modifier: Modifier = Modifier
) {
  Card(
    colors = CardDefaults.cardColors(containerColor = Color.White),
    border = androidx.compose.foundation.BorderStroke(1.dp, BorderLight),
    shape = RoundedCornerShape(12.dp),
    modifier = modifier
  ) {
    Column(modifier = Modifier.padding(12.dp)) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier.fillMaxWidth()
      ) {
        Text(text = title, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, color = Color(0xFF64748B), fontSize = 10.sp))
        Icon(imageVector = icon, contentDescription = null, tint = accent, modifier = Modifier.size(16.dp))
      }
      Spacer(modifier = Modifier.height(4.dp))
      Text(
        text = value,
        style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold, color = Navy900)
      )
    }
  }
}

@Composable
private fun StudentRowCard(student: StudentRecord) {
  Card(
    colors = CardDefaults.cardColors(containerColor = Color.White),
    border = androidx.compose.foundation.BorderStroke(1.dp, BorderLight),
    shape = RoundedCornerShape(12.dp),
    modifier = Modifier.fillMaxWidth()
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      modifier = Modifier.padding(12.dp)
    ) {
      Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
          .size(38.dp)
          .clip(CircleShape)
          .background(Color(0xFFE6ECF5))
      ) {
        Text(
          text = student.avatarInitials,
          style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = Navy900, fontSize = 13.sp)
        )
      }

      Spacer(modifier = Modifier.width(12.dp))

      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = student.name,
          style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = Navy900, fontSize = 14.sp)
        )
        Text(
          text = "${(student.completionRate * 100).toInt()}% completed • ${student.timeOnTaskHours}h on bench • Active ${student.lastActive}",
          style = MaterialTheme.typography.bodySmall.copy(color = Color(0xFF64748B), fontSize = 11.sp)
        )
      }

      Column(horizontalAlignment = Alignment.End) {
        Text(
          text = "${student.averageScore.toInt()}%",
          style = MaterialTheme.typography.titleMedium.copy(
            fontWeight = FontWeight.Bold,
            color = if (student.averageScore >= 85) Color(0xFF16A34A) else if (student.averageScore >= 75) Navy900 else Color(0xFFDC2626)
          )
        )
        Text(
          text = "Avg Score",
          style = MaterialTheme.typography.labelSmall.copy(color = Color(0xFF94A3B8), fontSize = 10.sp)
        )
      }
    }
  }
}
