package com.example.ui.screens

import androidx.compose.runtime.Composable

@Composable
fun LabsCatalogScreen(
  initialDepartmentId: String? = null,
  onLaunchExperiment: (String) -> Unit
) {
  LaboratoryDashboardScreen(
    initialDepartmentId = initialDepartmentId,
    onLaunchExperiment = onLaunchExperiment
  )
}
