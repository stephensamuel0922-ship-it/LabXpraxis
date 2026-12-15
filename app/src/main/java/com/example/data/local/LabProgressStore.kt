package com.example.data.local

import android.content.Context
import com.example.data.ExperimentsData
import com.example.data.LablockSimulationsData
import com.example.data.local.entity.LaboratoryStatus
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

/**
 * Offline-first on-device progress manager backed by Room's laboratory_status table.
 * Tracks completion across all curriculum experiments and LABLOCK clinical practicals.
 */
object LabProgressStore {

  private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

  val totalLabsCount: Int
    get() = ExperimentsData.all.size + LablockSimulationsData.practicals.size

  fun observeCompletedIds(context: Context): Flow<Set<String>> {
    val db = AppDatabase.getDatabase(context.applicationContext)
    return db.laboratoryStatusDao().getCompleted().map { list ->
      list.map { it.experimentId }.toSet()
    }
  }

  fun markCompleted(context: Context, labId: String, score: Int = 100) {
    val appContext = context.applicationContext
    scope.launch {
      val repo = ExperimentRepository.getInstance(appContext)
      val curriculumExp = ExperimentsData.getById(labId)
      if (curriculumExp != null) {
        repo.updateExperimentProgress(
          experimentId = labId,
          completed = true,
          progressPercent = 100,
          score = score,
          currentStep = curriculumExp.steps.size
        )
      } else {
        val db = AppDatabase.getDatabase(appContext)
        val practical = LablockSimulationsData.getById(labId)
        db.laboratoryStatusDao().insert(
          LaboratoryStatus(
            experimentId = labId,
            departmentId = practical?.category ?: "lablock",
            isCompleted = true,
            progressPercent = 100,
            currentStepIndex = practical?.procedure?.size ?: 0,
            totalSteps = practical?.procedure?.size ?: 0,
            score = score,
            lastUpdated = System.currentTimeMillis()
          )
        )
      }
    }
  }

  fun toggleCompleted(context: Context, labId: String) {
    val appContext = context.applicationContext
    scope.launch {
      val db = AppDatabase.getDatabase(appContext)
      val existing = db.laboratoryStatusDao().getByExperimentIdDirect(labId)
      val currentlyDone = existing?.isCompleted == true
      if (currentlyDone) {
        val curriculumExp = ExperimentsData.getById(labId)
        if (curriculumExp != null) {
          ExperimentRepository.getInstance(appContext).updateExperimentProgress(
            experimentId = labId,
            completed = false,
            progressPercent = 0,
            score = 0,
            currentStep = 0
          )
        } else {
          db.laboratoryStatusDao().updateProgress(
            experimentId = labId,
            progress = 0,
            completed = false,
            currentStep = 0,
            score = 0
          )
        }
      } else {
        markCompleted(appContext, labId)
      }
    }
  }
}
