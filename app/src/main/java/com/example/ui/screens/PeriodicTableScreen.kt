package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import com.example.data.model.Chemical
import com.example.ui.components.InteractivePeriodicTable
import com.example.ui.theme.Navy900
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PeriodicTableScreen(
  onNavigateBack: () -> Unit,
  onNavigateToFreeLabWithElement: ((chemical: Chemical) -> Unit)? = null
) {
  BackHandler { onNavigateBack() }
  val snackbarHostState = remember { SnackbarHostState() }
  val coroutineScope = rememberCoroutineScope()

  Scaffold(
    snackbarHost = { SnackbarHost(snackbarHostState) },
    modifier = Modifier
      .fillMaxSize()
      .testTag("periodic_table_screen")
  ) { padding ->
    Box(
      modifier = Modifier
        .fillMaxSize()
        .padding(padding)
    ) {
      InteractivePeriodicTable(
        modifier = Modifier.fillMaxSize(),
        onSelectElementForExperiment = { chemical, amount ->
          coroutineScope.launch {
            snackbarHostState.showSnackbar(
              message = "Selected ${chemical.name} ($amount g) for chemical experiments"
            )
          }
          onNavigateToFreeLabWithElement?.invoke(chemical)
        },
        onDismiss = onNavigateBack
      )
    }
  }
}
