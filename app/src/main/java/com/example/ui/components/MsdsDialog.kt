package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.model.Chemical
import com.example.ui.theme.Navy900
import com.example.ui.theme.Teal500

@Composable
fun MsdsDialog(
  chemical: Chemical,
  onDismiss: () -> Unit
) {
  val msds = chemical.msds

  Dialog(onDismissRequest = onDismiss) {
    Surface(
      shape = RoundedCornerShape(16.dp),
      color = Color.White,
      shadowElevation = 10.dp,
      modifier = Modifier
        .fillMaxWidth()
        .padding(12.dp)
        .testTag("msds_dialog_${chemical.id}")
    ) {
      Column(
        modifier = Modifier
          .padding(20.dp)
          .verticalScroll(rememberScrollState())
      ) {
        // Top Header
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
          modifier = Modifier.fillMaxWidth()
        ) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
              imageVector = Icons.Default.Description,
              contentDescription = null,
              tint = Teal500,
              modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
              text = "Material Safety Data Sheet (MSDS)",
              style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = Navy900)
            )
          }
          IconButton(onClick = onDismiss, modifier = Modifier.size(32.dp)) {
            Icon(imageVector = Icons.Default.Close, contentDescription = "Close", tint = Color(0xFF64748B))
          }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Chemical Identification Card
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFFF8FAFC), RoundedCornerShape(10.dp))
            .padding(12.dp)
        ) {
          Column {
            Text(
              text = chemical.name,
              style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold, color = Navy900)
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
              text = "IUPAC Name: ${msds.iupacName}",
              style = MaterialTheme.typography.bodySmall.copy(color = Color(0xFF475569))
            )
            Text(
              text = "CAS Registry Number: ${msds.casNumber} | Formula: ${msds.formula}",
              style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace, color = Color(0xFF64748B))
            )
            Text(
              text = "Molecular Weight: ${msds.molecularWeight} g/mol | Density: ${msds.density} g/cm³",
              style = MaterialTheme.typography.bodySmall.copy(color = Color(0xFF64748B))
            )
          }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // GHS Hazards
        if (chemical.hazards.isNotEmpty()) {
          Text(
            text = "GHS HAZARDS IDENTIFICATION",
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, color = Color(0xFFDC2626))
          )
          Spacer(modifier = Modifier.height(4.dp))
          Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.fillMaxWidth()
          ) {
            chemical.hazards.forEach { hazard ->
              Box(
                modifier = Modifier
                  .background(Color(0xFFFEF2F2), RoundedCornerShape(6.dp))
                  .padding(horizontal = 8.dp, vertical = 4.dp)
              ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                  Icon(
                    imageVector = Icons.Default.Warning,
                    contentDescription = null,
                    tint = Color(0xFFDC2626),
                    modifier = Modifier.size(14.dp)
                  )
                  Spacer(modifier = Modifier.width(4.dp))
                  Text(
                    text = "${hazard.label} (${hazard.code})",
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold, color = Color(0xFF991B1B), fontSize = 11.sp)
                  )
                }
              }
            }
          }
          Spacer(modifier = Modifier.height(14.dp))
        }

        // First Aid Measures
        Text(
          text = "FIRST AID MEASURES",
          style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, color = Color(0xFF0F766E))
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
          text = "• Inhalation: ${msds.firstAidInhalation}",
          style = MaterialTheme.typography.bodySmall.copy(color = Color(0xFF334155))
        )
        Text(
          text = "• Eye Contact: ${msds.firstAidEye}",
          style = MaterialTheme.typography.bodySmall.copy(color = Color(0xFF334155))
        )
        Text(
          text = "• Skin Contact: ${msds.firstAidSkin}",
          style = MaterialTheme.typography.bodySmall.copy(color = Color(0xFF334155))
        )

        Spacer(modifier = Modifier.height(14.dp))

        // Safe Handling & Storage
        Text(
          text = "STORAGE & SPILL RESPONSE",
          style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, color = Navy900)
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
          text = "Storage: ${msds.storageAdvice}",
          style = MaterialTheme.typography.bodySmall.copy(color = Color(0xFF334155))
        )
        Text(
          text = "Spill Handling: ${msds.spillHandling}",
          style = MaterialTheme.typography.bodySmall.copy(color = Color(0xFF334155))
        )

        Spacer(modifier = Modifier.height(14.dp))

        // Mandatory PPE
        Text(
          text = "REQUIRED PERSONAL PROTECTIVE EQUIPMENT (PPE)",
          style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, color = Color(0xFF1D4ED8))
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
          text = msds.requiredPpe.joinToString(separator = " • "),
          style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium, color = Color(0xFF1E3A8A))
        )

        Spacer(modifier = Modifier.height(16.dp))

        Button(
          onClick = onDismiss,
          colors = ButtonDefaults.buttonColors(containerColor = Navy900, contentColor = Color.White),
          shape = RoundedCornerShape(8.dp),
          modifier = Modifier.align(Alignment.End)
        ) {
          Text("Close MSDS", fontSize = 12.sp)
        }
      }
    }
  }
}
