package com.example.ui.auth

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Science
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.LABZONE_CLASS_LEVELS
import com.example.data.local.LabZoneUser
import com.example.data.local.LabZoneUserStore

private val LabZoneDarkBlueTop = Color(0xFF061326)
private val LabZoneDarkBlueMid = Color(0xFF0A1F3D)
private val LabZoneDarkGreenBottom = Color(0xFF063A32)
private val LabZoneCardSurface = Color(0xFF0E1D34)
private val LabZoneFieldSurface = Color(0xFF142847)
private val LabZoneGreen = Color(0xFF10B981)
private val LabZoneGreenAction = Color(0xFF059669)
private val LabZoneTextSecondary = Color(0xFFCBD5E1)
private val LabZoneBorderGreen = Color(0xFF1E4D45)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LabZoneSignUpWall(
  onSignUpSuccess: (LabZoneUser) -> Unit
) {
  val context = LocalContext.current

  var fullName by remember { mutableStateOf("") }
  var schoolName by remember { mutableStateOf("") }
  var classLevel by remember { mutableStateOf("") }
  var phoneNumber by remember { mutableStateOf("") }
  var classDropdownExpanded by remember { mutableStateOf(false) }
  var errorMessage by remember { mutableStateOf<String?>(null) }

  val fieldColors = OutlinedTextFieldDefaults.colors(
    focusedTextColor = Color.White,
    unfocusedTextColor = Color.White,
    focusedContainerColor = LabZoneFieldSurface,
    unfocusedContainerColor = LabZoneFieldSurface,
    focusedBorderColor = LabZoneGreen,
    unfocusedBorderColor = Color(0xFF334155),
    focusedLabelColor = LabZoneGreen,
    unfocusedLabelColor = Color(0xFF94A3B8),
    focusedPlaceholderColor = Color(0xFF64748B),
    unfocusedPlaceholderColor = Color(0xFF64748B),
    cursorColor = LabZoneGreen
  )

  Box(
    contentAlignment = Alignment.Center,
    modifier = Modifier
      .fillMaxSize()
      .background(
        Brush.verticalGradient(
          colors = listOf(LabZoneDarkBlueTop, LabZoneDarkBlueMid, LabZoneDarkGreenBottom)
        )
      )
      .systemBarsPadding()
      .imePadding()
      .verticalScroll(rememberScrollState())
      .padding(horizontal = 16.dp, vertical = 24.dp)
      .testTag("labzone_hard_signup_wall")
  ) {
    Card(
      colors = CardDefaults.cardColors(containerColor = LabZoneCardSurface),
      border = BorderStroke(1.dp, LabZoneBorderGreen),
      shape = RoundedCornerShape(20.dp),
      elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
      modifier = Modifier
        .fillMaxWidth()
        .widthIn(max = 460.dp)
    ) {
      Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 20.dp, vertical = 24.dp)
      ) {
        // Top: LABZONE logo + "Learn. Practice. Master."
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.Center,
          modifier = Modifier.fillMaxWidth()
        ) {
          Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
              .size(44.dp)
              .clip(RoundedCornerShape(12.dp))
              .background(LabZoneGreen.copy(alpha = 0.2f))
          ) {
            Icon(
              imageVector = Icons.Default.Science,
              contentDescription = "LABZONE Logo",
              tint = LabZoneGreen,
              modifier = Modifier.size(26.dp)
            )
          }
          Spacer(modifier = Modifier.width(10.dp))
          Column(horizontalAlignment = Alignment.Start) {
            Text(
              text = "LABZONE",
              fontSize = 20.sp,
              fontWeight = FontWeight.ExtraBold,
              letterSpacing = 1.6.sp,
              color = Color.White
            )
            Text(
              text = "Learn. Practice. Master.",
              fontSize = 12.sp,
              fontWeight = FontWeight.Medium,
              color = LabZoneGreen
            )
          }
        }

        Spacer(modifier = Modifier.height(2.dp))

        // Title & Subtitle
        Text(
          text = "Welcome to LabZone",
          fontSize = 23.sp,
          fontWeight = FontWeight.Bold,
          color = Color.White,
          textAlign = TextAlign.Center
        )
        Text(
          text = "Create your account to start practicing online.",
          fontSize = 13.sp,
          lineHeight = 19.sp,
          color = LabZoneTextSecondary,
          textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(4.dp))

        // 1. Full Name * (required)
        OutlinedTextField(
          value = fullName,
          onValueChange = {
            fullName = it.take(120)
            if (errorMessage != null) errorMessage = null
          },
          label = { Text("Full Name *") },
          placeholder = { Text("Enter your full name") },
          leadingIcon = {
            Icon(
              imageVector = Icons.Default.Badge,
              contentDescription = null,
              tint = LabZoneGreen
            )
          },
          singleLine = true,
          keyboardOptions = KeyboardOptions(
            capitalization = KeyboardCapitalization.Words,
            imeAction = ImeAction.Next
          ),
          colors = fieldColors,
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier
            .fillMaxWidth()
            .testTag("signup_full_name_input")
        )

        // 2. School Name (optional)
        OutlinedTextField(
          value = schoolName,
          onValueChange = { schoolName = it.take(160) },
          label = { Text("School Name") },
          placeholder = { Text("Optional") },
          leadingIcon = {
            Icon(
              imageVector = Icons.Default.School,
              contentDescription = null,
              tint = Color(0xFF94A3B8)
            )
          },
          singleLine = true,
          keyboardOptions = KeyboardOptions(
            capitalization = KeyboardCapitalization.Words,
            imeAction = ImeAction.Next
          ),
          colors = fieldColors,
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier
            .fillMaxWidth()
            .testTag("signup_school_name_input")
        )

        // 3. Class / Level * (dropdown required)
        ExposedDropdownMenuBox(
          expanded = classDropdownExpanded,
          onExpandedChange = { classDropdownExpanded = !classDropdownExpanded },
          modifier = Modifier.fillMaxWidth()
        ) {
          OutlinedTextField(
            value = classLevel,
            onValueChange = {},
            readOnly = true,
            label = { Text("Class / Level *") },
            placeholder = { Text("Select your class") },
            trailingIcon = {
              ExposedDropdownMenuDefaults.TrailingIcon(expanded = classDropdownExpanded)
            },
            colors = fieldColors,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
              .fillMaxWidth()
              .menuAnchor(MenuAnchorType.PrimaryNotEditable)
              .testTag("signup_class_level_dropdown")
          )

          ExposedDropdownMenu(
            expanded = classDropdownExpanded,
            onDismissRequest = { classDropdownExpanded = false },
            containerColor = LabZoneFieldSurface
          ) {
            LABZONE_CLASS_LEVELS.forEach { level ->
              DropdownMenuItem(
                text = {
                  Text(
                    text = level,
                    color = Color.White,
                    fontWeight = if (classLevel == level) FontWeight.Bold else FontWeight.Normal
                  )
                },
                onClick = {
                  classLevel = level
                  classDropdownExpanded = false
                  if (errorMessage != null) errorMessage = null
                },
                modifier = Modifier.testTag("signup_class_option_$level")
              )
            }
          }
        }

        // 4. Phone Number (optional)
        OutlinedTextField(
          value = phoneNumber,
          onValueChange = { phoneNumber = it.take(40) },
          label = { Text("Phone Number") },
          placeholder = { Text("Optional") },
          leadingIcon = {
            Icon(
              imageVector = Icons.Default.Phone,
              contentDescription = null,
              tint = Color(0xFF94A3B8)
            )
          },
          singleLine = true,
          keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.Phone,
            imeAction = ImeAction.Done
          ),
          colors = fieldColors,
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier
            .fillMaxWidth()
            .testTag("signup_phone_input")
        )

        if (errorMessage != null) {
          Surface(
            color = Color(0xFF450A0A),
            border = BorderStroke(1.dp, Color(0xFFEF4444)),
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier.fillMaxWidth()
          ) {
            Text(
              text = errorMessage ?: "",
              color = Color(0xFFFCA5A5),
              fontSize = 13.sp,
              fontWeight = FontWeight.Medium,
              modifier = Modifier
                .padding(horizontal = 12.dp, vertical = 10.dp)
                .testTag("signup_error_text")
            )
          }
        }

        Spacer(modifier = Modifier.height(2.dp))

        // Big green button: ENTER LABZONE
        Button(
          onClick = {
            val validationError = LabZoneUserStore.validateProfileInput(fullName, classLevel)
            if (validationError != null) {
              errorMessage = validationError
              return@Button
            }
            val saved = LabZoneUserStore.saveUser(
              context = context,
              user = LabZoneUser(
                fullName = fullName.trim(),
                schoolName = schoolName.trim(),
                classLevel = classLevel.trim(),
                phoneNumber = phoneNumber.trim()
              )
            )
            onSignUpSuccess(saved)
          },
          colors = ButtonDefaults.buttonColors(
            containerColor = LabZoneGreenAction,
            contentColor = Color.White
          ),
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier
            .fillMaxWidth()
            .height(54.dp)
            .testTag("enter_labzone_button")
        ) {
          Text(
            text = "ENTER LABZONE",
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.8.sp
          )
          Spacer(modifier = Modifier.width(8.dp))
          Icon(
            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
            contentDescription = null,
            modifier = Modifier.size(18.dp)
          )
        }

        Text(
          text = "Create your profile to continue.",
          fontSize = 12.sp,
          color = Color(0xFF94A3B8),
          textAlign = TextAlign.Center
        )
      }
    }
  }
}
