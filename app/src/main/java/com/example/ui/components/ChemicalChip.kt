package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Chemical
import com.example.ui.theme.BorderLight
import com.example.ui.theme.Navy900
import com.example.ui.theme.Teal500
import com.example.ui.theme.Teal50

@Composable
fun ChemicalChip(
  chemical: Chemical,
  onAdd: () -> Unit,
  onOpenMsds: () -> Unit,
  modifier: Modifier = Modifier
) {
  Surface(
    shape = RoundedCornerShape(12.dp),
    color = Color.White,
    border = androidx.compose.foundation.BorderStroke(1.dp, BorderLight),
    shadowElevation = 1.dp,
    modifier = modifier
      .fillMaxWidth()
      .padding(vertical = 4.dp)
      .testTag("chemical_chip_${chemical.id}")
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 12.dp, vertical = 8.dp)
    ) {
      // Swatch circle indicating real chemical color
      Box(
        modifier = Modifier
          .size(24.dp)
          .clip(CircleShape)
          .background(chemical.baseColor)
          .border(1.dp, Color(0x33000000), CircleShape)
      )

      Spacer(modifier = Modifier.width(10.dp))

      // Chemical Formula & Name
      Column(modifier = Modifier.weight(1f)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Text(
            text = chemical.formula,
            style = MaterialTheme.typography.titleMedium.copy(
              fontFamily = FontFamily.Monospace,
              fontWeight = FontWeight.Bold,
              color = Navy900
            )
          )
          if (chemical.hazards.isNotEmpty()) {
            Spacer(modifier = Modifier.width(6.dp))
            Icon(
              imageVector = Icons.Default.Warning,
              contentDescription = "Hazard Warning",
              tint = Color(0xFFF59E0B),
              modifier = Modifier.size(16.dp)
            )
          }
        }
        Text(
          text = chemical.name,
          style = MaterialTheme.typography.bodySmall.copy(
            color = Color(0xFF64748B),
            fontSize = 11.sp
          ),
          maxLines = 1
        )
      }

      // MSDS Info Icon Button
      IconButton(
        onClick = onOpenMsds,
        modifier = Modifier
          .size(36.dp)
          .testTag("msds_button_${chemical.id}")
      ) {
        Icon(
          imageVector = Icons.Default.Info,
          contentDescription = "View Material Safety Data Sheet",
          tint = Color(0xFF94A3B8),
          modifier = Modifier.size(20.dp)
        )
      }

      // Add to Vessel Button
      Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
          .size(36.dp)
          .clip(RoundedCornerShape(8.dp))
          .background(Teal50)
          .border(1.dp, Teal500.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
          .clickable { onAdd() }
          .testTag("add_chemical_${chemical.id}")
      ) {
        Icon(
          imageVector = Icons.Default.Add,
          contentDescription = "Add ${chemical.formula} to Vessel",
          tint = Teal500,
          modifier = Modifier.size(20.dp)
        )
      }
    }
  }
}
