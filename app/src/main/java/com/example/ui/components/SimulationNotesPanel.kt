package com.example.ui.components

import android.content.Context
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Sensors
import androidx.compose.material.icons.filled.Thermostat
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.local.AppDatabase
import com.example.data.local.entity.HypothesisOutcome
import com.example.data.local.entity.SimulationNote
import com.example.ui.theme.BorderLight
import com.example.ui.theme.Navy800
import com.example.ui.theme.Navy900
import com.example.ui.theme.Teal500
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Dialog overlay allowing students to log observations, formulate hypotheses,
 * record outcomes, and view their local Room-persisted laboratory notebook.
 */
@Composable
fun SimulationNotesDialog(
  experimentId: String = "simulation_kinetics",
  simulationTitle: String = "Chemical Reaction Simulation",
  departmentId: String = "chemistry",
  currentTemperatureDisplay: String? = null,
  currentPressureDisplay: String? = null,
  currentCatalystDisplay: String? = null,
  onDismiss: () -> Unit
) {
  Dialog(onDismissRequest = onDismiss) {
    Surface(
      shape = RoundedCornerShape(16.dp),
      color = Color.White,
      shadowElevation = 10.dp,
      modifier = Modifier
        .fillMaxWidth()
        .padding(4.dp)
        .testTag("simulation_notes_dialog")
    ) {
      SimulationNotesContent(
        experimentId = experimentId,
        simulationTitle = simulationTitle,
        departmentId = departmentId,
        currentTemperatureDisplay = currentTemperatureDisplay,
        currentPressureDisplay = currentPressureDisplay,
        currentCatalystDisplay = currentCatalystDisplay,
        onClose = onDismiss
      )
    }
  }
}

/**
 * Inner notebook content containing hypothesis input, observation logging,
 * telemetry auto-capture, and the Room-persisted history list.
 */
@Composable
fun SimulationNotesContent(
  experimentId: String,
  simulationTitle: String,
  departmentId: String,
  currentTemperatureDisplay: String? = null,
  currentPressureDisplay: String? = null,
  currentCatalystDisplay: String? = null,
  onClose: (() -> Unit)? = null,
  modifier: Modifier = Modifier
) {
  val context = LocalContext.current
  val scope = rememberCoroutineScope()
  val focusManager = LocalFocusManager.current

  // Access Room DAO
  val database = remember { AppDatabase.getDatabase(context) }
  val noteDao = remember { database.simulationNoteDao() }

  // Observe notes from Room Flow for this experiment
  val savedNotes by noteDao.getByExperimentId(experimentId).collectAsState(initial = emptyList())

  // Tab: 0 for "New Observation", 1 for "Notebook History (N)"
  var activeNotebookTab by remember { mutableStateOf(0) }

  // Form State
  var hypothesisText by remember { mutableStateOf("") }
  var observationsText by remember { mutableStateOf("") }
  var selectedOutcome by remember { mutableStateOf(HypothesisOutcome.CONFIRMED) }
  var isTelemetrySnapshotAttached by remember { mutableStateOf(true) }
  var validationError by remember { mutableStateOf<String?>(null) }
  var saveSuccessNotification by remember { mutableStateOf(false) }

  Column(
    modifier = modifier
      .fillMaxWidth()
      .padding(18.dp)
      .testTag("simulation_notes_panel")
  ) {
    // -------------------------------------------------------------------------
    // 1. DIALOG HEADER: Title, Simulation Context & Close Button
    // -------------------------------------------------------------------------
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically
    ) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
          contentAlignment = Alignment.Center,
          modifier = Modifier
            .size(38.dp)
            .clip(CircleShape)
            .background(Navy900)
        ) {
          Icon(
            imageVector = Icons.Default.EditNote,
            contentDescription = "Lab Notebook",
            tint = Teal500,
            modifier = Modifier.size(22.dp)
          )
        }
        Spacer(modifier = Modifier.width(10.dp))
        Column {
          Text(
            text = "LABORATORY NOTEBOOK",
            style = MaterialTheme.typography.titleMedium.copy(
              fontWeight = FontWeight.Bold,
              color = Navy900,
              letterSpacing = 0.5.sp
            )
          )
          Text(
            text = "$simulationTitle • ${departmentId.replaceFirstChar { it.uppercase() }}",
            style = MaterialTheme.typography.bodySmall.copy(
              color = Color(0xFF64748B),
              fontSize = 11.sp
            ),
            maxLines = 1
          )
        }
      }

      if (onClose != null) {
        IconButton(
          onClick = onClose,
          modifier = Modifier
            .size(36.dp)
            .testTag("close_notes_button")
        ) {
          Icon(
            imageVector = Icons.Default.Close,
            contentDescription = "Close",
            tint = Color(0xFF64748B)
          )
        }
      }
    }

    Spacer(modifier = Modifier.height(12.dp))

    // -------------------------------------------------------------------------
    // 2. TAB TOGGLE: Log New Note vs History Log
    // -------------------------------------------------------------------------
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(8.dp))
        .background(Color(0xFFF1F5F9))
        .padding(2.dp)
    ) {
      Box(
        modifier = Modifier
          .weight(1f)
          .clip(RoundedCornerShape(6.dp))
          .background(if (activeNotebookTab == 0) Navy900 else Color.Transparent)
          .clickable { activeNotebookTab = 0 }
          .padding(vertical = 7.dp),
        contentAlignment = Alignment.Center
      ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(
            imageVector = Icons.Default.Add,
            contentDescription = null,
            tint = if (activeNotebookTab == 0) Teal500 else Color(0xFF64748B),
            modifier = Modifier.size(14.dp)
          )
          Spacer(modifier = Modifier.width(4.dp))
          Text(
            text = "Log Observation",
            style = MaterialTheme.typography.labelSmall.copy(
              fontWeight = FontWeight.Bold,
              color = if (activeNotebookTab == 0) Color.White else Navy900,
              fontSize = 11.sp
            )
          )
        }
      }

      Box(
        modifier = Modifier
          .weight(1f)
          .clip(RoundedCornerShape(6.dp))
          .background(if (activeNotebookTab == 1) Navy900 else Color.Transparent)
          .clickable { activeNotebookTab = 1 }
          .padding(vertical = 7.dp),
        contentAlignment = Alignment.Center
      ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(
            imageVector = Icons.Default.History,
            contentDescription = null,
            tint = if (activeNotebookTab == 1) Teal500 else Color(0xFF64748B),
            modifier = Modifier.size(14.dp)
          )
          Spacer(modifier = Modifier.width(4.dp))
          Text(
            text = "Saved Notes (${savedNotes.size})",
            style = MaterialTheme.typography.labelSmall.copy(
              fontWeight = FontWeight.Bold,
              color = if (activeNotebookTab == 1) Color.White else Navy900,
              fontSize = 11.sp
            )
          )
        }
      }
    }

    Spacer(modifier = Modifier.height(12.dp))

    // -------------------------------------------------------------------------
    // 3. TAB 0: LOG NEW OBSERVATION & HYPOTHESIS FORM
    // -------------------------------------------------------------------------
    if (activeNotebookTab == 0) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .verticalScroll(rememberScrollState())
      ) {
        // Telemetry snapshot badge if parameters exist
        if (currentTemperatureDisplay != null || currentPressureDisplay != null) {
          Surface(
            color = Color(0xFFF0FDF4),
            shape = RoundedCornerShape(8.dp),
            border = BorderStroke(1.dp, Color(0xFFBBF7D0)),
            modifier = Modifier.fillMaxWidth()
          ) {
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 6.dp),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                  imageVector = Icons.Default.Sensors,
                  contentDescription = null,
                  tint = Color(0xFF16A34A),
                  modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                  text = "Telemetry: T = ${currentTemperatureDisplay ?: "—"} • P = ${currentPressureDisplay ?: "—"}",
                  style = MaterialTheme.typography.bodySmall.copy(
                    fontSize = 10.5.sp,
                    color = Color(0xFF14532D),
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.SemiBold
                  )
                )
              }

              Text(
                text = if (isTelemetrySnapshotAttached) "Attached" else "Ignored",
                style = MaterialTheme.typography.labelSmall.copy(
                  fontSize = 9.5.sp,
                  color = if (isTelemetrySnapshotAttached) Color(0xFF16A34A) else Color(0xFF64748B),
                  fontWeight = FontWeight.Bold
                ),
                modifier = Modifier
                  .clickable { isTelemetrySnapshotAttached = !isTelemetrySnapshotAttached }
                  .testTag("snapshot_telemetry_button")
              )
            }
          }
          Spacer(modifier = Modifier.height(10.dp))
        }

        // Input 1: Hypothesis
        Text(
          text = "SCIENTIFIC HYPOTHESIS",
          style = MaterialTheme.typography.labelSmall.copy(
            fontWeight = FontWeight.Bold,
            color = Color(0xFF475569),
            fontSize = 9.5.sp,
            letterSpacing = 0.5.sp
          )
        )
        Spacer(modifier = Modifier.height(4.dp))
        OutlinedTextField(
          value = hypothesisText,
          onValueChange = {
            hypothesisText = it
            validationError = null
          },
          placeholder = {
            Text(
              "e.g. 'Increasing temperature to 500 K will lower the effective activation barrier and double the conversion rate...'",
              fontSize = 11.sp,
              color = Color(0xFF94A3B8)
            )
          },
          minLines = 2,
          maxLines = 4,
          keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
          shape = RoundedCornerShape(8.dp),
          colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = Teal500,
            unfocusedBorderColor = BorderLight,
            focusedContainerColor = Color.White,
            unfocusedContainerColor = Color.White
          ),
          modifier = Modifier
            .fillMaxWidth()
            .testTag("hypothesis_input")
        )

        Spacer(modifier = Modifier.height(10.dp))

        // Input 2: Empirical Observations
        Text(
          text = "SIMULATION OBSERVATIONS & EMPIRICAL RESULTS",
          style = MaterialTheme.typography.labelSmall.copy(
            fontWeight = FontWeight.Bold,
            color = Color(0xFF475569),
            fontSize = 9.5.sp,
            letterSpacing = 0.5.sp
          )
        )
        Spacer(modifier = Modifier.height(4.dp))
        OutlinedTextField(
          value = observationsText,
          onValueChange = {
            observationsText = it
            validationError = null
          },
          placeholder = {
            Text(
              "e.g. 'At 450 K and 30 atm, rapid bubbling was observed, color shifted towards colorless N2O4, and 78% yield was reached in 15 seconds.'",
              fontSize = 11.sp,
              color = Color(0xFF94A3B8)
            )
          },
          minLines = 3,
          maxLines = 5,
          keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
          shape = RoundedCornerShape(8.dp),
          colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = Teal500,
            unfocusedBorderColor = BorderLight,
            focusedContainerColor = Color.White,
            unfocusedContainerColor = Color.White
          ),
          modifier = Modifier
            .fillMaxWidth()
            .testTag("observation_input")
        )

        Spacer(modifier = Modifier.height(10.dp))

        // Input 3: Hypothesis Outcome Evaluation
        Text(
          text = "HYPOTHESIS OUTCOME",
          style = MaterialTheme.typography.labelSmall.copy(
            fontWeight = FontWeight.Bold,
            color = Color(0xFF475569),
            fontSize = 9.5.sp,
            letterSpacing = 0.5.sp
          )
        )
        Spacer(modifier = Modifier.height(6.dp))

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
          HypothesisOutcome.values().forEach { outcome ->
            val isSelected = selectedOutcome == outcome
            val (chipBg, chipBorder, chipText) = when (outcome) {
              HypothesisOutcome.CONFIRMED -> Triple(Color(0xFFECFDF5), Color(0xFF10B981), Color(0xFF047857))
              HypothesisOutcome.REFUTED -> Triple(Color(0xFFFEF2F2), Color(0xFFEF4444), Color(0xFFB91C1C))
              HypothesisOutcome.PARTIALLY_SUPPORTED -> Triple(Color(0xFFFFFBEB), Color(0xFFF59E0B), Color(0xFFB45309))
              HypothesisOutcome.INCONCLUSIVE -> Triple(Color(0xFFF0F9FF), Color(0xFF0284C7), Color(0xFF0369A1))
            }

            Box(
              modifier = Modifier
                .weight(1f)
                .clip(RoundedCornerShape(6.dp))
                .background(if (isSelected) chipBg else Color(0xFFF8FAFC))
                .border(
                  width = if (isSelected) 1.5.dp else 1.dp,
                  color = if (isSelected) chipBorder else BorderLight,
                  shape = RoundedCornerShape(6.dp)
                )
                .clickable { selectedOutcome = outcome }
                .padding(vertical = 7.dp, horizontal = 2.dp)
                .testTag("outcome_chip_${outcome.name.lowercase()}"),
              contentAlignment = Alignment.Center
            ) {
              Text(
                text = outcome.shortLabel,
                style = MaterialTheme.typography.labelSmall.copy(
                  fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                  color = if (isSelected) chipText else Color(0xFF64748B),
                  fontSize = 9.5.sp
                ),
                maxLines = 1
              )
            }
          }
        }

        // Error message if any
        if (validationError != null) {
          Spacer(modifier = Modifier.height(6.dp))
          Text(
            text = validationError ?: "",
            style = MaterialTheme.typography.bodySmall.copy(
              color = Color(0xFFDC2626),
              fontSize = 11.sp,
              fontWeight = FontWeight.Medium
            )
          )
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Save Button (Saves to Room)
        Button(
          onClick = {
            if (hypothesisText.isBlank() && observationsText.isBlank()) {
              validationError = "Please enter your hypothesis or experimental observations."
              return@Button
            }

            val note = SimulationNote(
              experimentId = experimentId,
              simulationTitle = simulationTitle,
              departmentId = departmentId,
              hypothesis = hypothesisText.trim(),
              observations = observationsText.trim(),
              outcome = selectedOutcome.name,
              temperatureRecorded = if (isTelemetrySnapshotAttached) currentTemperatureDisplay else null,
              pressureRecorded = if (isTelemetrySnapshotAttached) currentPressureDisplay else null,
              catalystRecorded = if (isTelemetrySnapshotAttached) currentCatalystDisplay else null,
              timestamp = System.currentTimeMillis()
            )

            scope.launch(Dispatchers.IO) {
              noteDao.insert(note)
            }

            // Clear inputs and switch to history
            hypothesisText = ""
            observationsText = ""
            validationError = null
            focusManager.clearFocus()
            activeNotebookTab = 1
          },
          colors = ButtonDefaults.buttonColors(containerColor = Navy900),
          shape = RoundedCornerShape(10.dp),
          modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .testTag("save_note_button")
        ) {
          Icon(
            imageVector = Icons.Default.Bookmark,
            contentDescription = null,
            tint = Teal500,
            modifier = Modifier.size(18.dp)
          )
          Spacer(modifier = Modifier.width(8.dp))
          Text(
            text = "Save to Lab Notebook (Room)",
            fontWeight = FontWeight.Bold,
            color = Color.White,
            fontSize = 13.sp
          )
        }
      }
    }

    // -------------------------------------------------------------------------
    // 4. TAB 1: SAVED NOTEBOOK LOG LIST (ROOM FLOW)
    // -------------------------------------------------------------------------
    if (activeNotebookTab == 1) {
      if (savedNotes.isEmpty()) {
        Box(
          contentAlignment = Alignment.Center,
          modifier = Modifier
            .fillMaxWidth()
            .height(200.dp)
            .padding(16.dp)
        ) {
          Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
              imageVector = Icons.Default.Book,
              contentDescription = null,
              tint = Color(0xFFCBD5E1),
              modifier = Modifier.size(44.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
              text = "No observation notes logged yet",
              style = MaterialTheme.typography.titleSmall.copy(
                fontWeight = FontWeight.Bold,
                color = Navy900,
                fontSize = 13.sp
              )
            )
            Text(
              text = "Switch to 'Log Observation' to record your first hypothesis, empirical results, and simulation telemetry.",
              style = MaterialTheme.typography.bodySmall.copy(
                color = Color(0xFF64748B),
                fontSize = 11.sp
              ),
              modifier = Modifier.padding(horizontal = 16.dp)
            )
          }
        }
      } else {
        LazyColumn(
          modifier = Modifier
            .fillMaxWidth()
            .height(300.dp)
            .testTag("saved_notes_list"),
          verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          items(savedNotes, key = { it.id }) { note ->
            SavedNoteCard(
              note = note,
              onDelete = {
                scope.launch(Dispatchers.IO) {
                  noteDao.deleteById(note.id)
                }
              }
            )
          }
        }
      }
    }
  }
}

/**
 * Visual card for an individual saved observation note item in the notebook.
 */
@Composable
private fun SavedNoteCard(
  note: SimulationNote,
  onDelete: () -> Unit
) {
  val outcomeEnum = try {
    HypothesisOutcome.valueOf(note.outcome)
  } catch (e: Exception) {
    HypothesisOutcome.CONFIRMED
  }

  val (outcomeBg, outcomeBorder, outcomeText) = when (outcomeEnum) {
    HypothesisOutcome.CONFIRMED -> Triple(Color(0xFFECFDF5), Color(0xFF86EFAC), Color(0xFF047857))
    HypothesisOutcome.REFUTED -> Triple(Color(0xFFFEF2F2), Color(0xFFFCA5A5), Color(0xFFB91C1C))
    HypothesisOutcome.PARTIALLY_SUPPORTED -> Triple(Color(0xFFFFFBEB), Color(0xFFFDE68A), Color(0xFFB45309))
    HypothesisOutcome.INCONCLUSIVE -> Triple(Color(0xFFF0F9FF), Color(0xFFBAE6FD), Color(0xFF0369A1))
  }

  val dateFormatted = remember(note.timestamp) {
    val sdf = SimpleDateFormat("MMM dd, yyyy • HH:mm", Locale.US)
    sdf.format(Date(note.timestamp))
  }

  Card(
    colors = CardDefaults.cardColors(containerColor = Color(0xFFF8FAFC)),
    border = BorderStroke(1.dp, BorderLight),
    shape = RoundedCornerShape(10.dp),
    modifier = Modifier
      .fillMaxWidth()
      .testTag("note_item_card")
  ) {
    Column(modifier = Modifier.padding(12.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        // Outcome Badge
        Surface(
          color = outcomeBg,
          shape = RoundedCornerShape(12.dp),
          border = BorderStroke(1.dp, outcomeBorder)
        ) {
          Text(
            text = outcomeEnum.label,
            style = MaterialTheme.typography.labelSmall.copy(
              fontWeight = FontWeight.Bold,
              color = outcomeText,
              fontSize = 9.5.sp
            ),
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
          )
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
          Text(
            text = dateFormatted,
            style = MaterialTheme.typography.bodySmall.copy(
              fontSize = 9.5.sp,
              color = Color(0xFF94A3B8)
            )
          )
          Spacer(modifier = Modifier.width(4.dp))
          IconButton(
            onClick = onDelete,
            modifier = Modifier
              .size(24.dp)
              .testTag("delete_note_button")
          ) {
            Icon(
              imageVector = Icons.Default.DeleteOutline,
              contentDescription = "Delete Note",
              tint = Color(0xFF94A3B8),
              modifier = Modifier.size(16.dp)
            )
          }
        }
      }

      if (note.hypothesis.isNotBlank()) {
        Spacer(modifier = Modifier.height(6.dp))
        Text(
          text = "Hypothesis: ${note.hypothesis}",
          style = MaterialTheme.typography.bodySmall.copy(
            fontWeight = FontWeight.Medium,
            color = Navy900,
            fontSize = 11.5.sp
          )
        )
      }

      if (note.observations.isNotBlank()) {
        Spacer(modifier = Modifier.height(4.dp))
        Text(
          text = "Observations: ${note.observations}",
          style = MaterialTheme.typography.bodySmall.copy(
            color = Color(0xFF475569),
            fontSize = 11.sp,
            lineHeight = 15.sp
          )
        )
      }

      // Recorded Telemetry Parameters Chip
      if (note.temperatureRecorded != null || note.pressureRecorded != null) {
        Spacer(modifier = Modifier.height(6.dp))
        Surface(
          color = Color(0xFFEEF2F6),
          shape = RoundedCornerShape(6.dp)
        ) {
          Text(
            text = "Parameters: T = ${note.temperatureRecorded ?: "—"} | P = ${note.pressureRecorded ?: "—"}",
            style = MaterialTheme.typography.labelSmall.copy(
              fontFamily = FontFamily.Monospace,
              color = Color(0xFF334155),
              fontSize = 9.sp
            ),
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
          )
        }
      }
    }
  }
}
