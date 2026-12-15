package com.example.data.local

import com.example.data.local.entity.Category
import com.example.data.local.entity.CategoryWithExperiments
import com.example.data.local.entity.DepartmentProgress
import com.example.data.local.entity.Experiment
import com.example.data.local.entity.LaboratoryStatus
import com.example.data.local.entity.OfflineLabNote
import com.example.data.local.entity.ReactionLog
import com.example.data.local.entity.SavedExperiment
import com.example.data.local.entity.SimulationNote
import kotlinx.coroutines.flow.Flow

/**
 * Summary of a student's aggregated laboratory progress across curriculum departments.
 */
data class UserProgressSummary(
  val totalExperiments: Int = 0,
  val completedExperiments: Int = 0,
  val overallProgressPercent: Float = 0f,
  val overallAverageScore: Int = 0,
  val departmentProgressMap: Map<String, Int> = emptyMap(),
  val totalTimeSpentSeconds: Long = 0L
)

/**
 * Clean Repository interface abstracting Room data sources for ViewModels and UI.
 * Provides unified, reactive methods for fetching curriculum data, tracking experiment steps,
 * logging scientific observations, persisting saved experiments, tracking user progress across
 * the 6 science departments, and storing offline laboratory notes.
 */
interface LabRepository {
  val allExperiments: Flow<List<Experiment>>
  val allCategories: Flow<List<Category>>
  val allStatuses: Flow<List<LaboratoryStatus>>
  val completedExperiments: Flow<List<Experiment>>
  val allSimulationNotes: Flow<List<SimulationNote>>
  val allReactionLogs: Flow<List<ReactionLog>>
  val allCategoriesWithExperiments: Flow<List<CategoryWithExperiments>>
  val userProgressSummary: Flow<UserProgressSummary>

  // Saved Experiments & Department Progress & Offline Notes
  val allSavedExperiments: Flow<List<SavedExperiment>>
  val allDepartmentProgress: Flow<List<DepartmentProgress>>
  val allOfflineLabNotes: Flow<List<OfflineLabNote>>

  fun getExperimentById(id: String): Flow<Experiment?>
  suspend fun getExperimentByIdDirect(id: String): Experiment?

  fun getExperimentsByDepartment(deptId: String): Flow<List<Experiment>>
  fun getExperimentsByCategoryId(categoryId: String): Flow<List<Experiment>>

  fun getCategoryById(id: String): Flow<Category?>
  suspend fun getCategoryByIdDirect(id: String): Category?

  fun getCategoryWithExperiments(id: String): Flow<CategoryWithExperiments?>

  fun getStatusByExperimentId(experimentId: String): Flow<LaboratoryStatus?>
  suspend fun getStatusByExperimentIdDirect(experimentId: String): LaboratoryStatus?

  fun getStatusesByDepartment(deptId: String): Flow<List<LaboratoryStatus>>

  suspend fun insertExperiment(experiment: Experiment)
  suspend fun insertStatus(status: LaboratoryStatus)
  suspend fun insertCategory(category: Category)
  suspend fun insertAllCategories(categories: List<Category>)

  /**
   * Persists user progress on an experiment and automatically synchronizes
   * the parent Category's and DepartmentProgress' aggregated completion and score stats.
   */
  suspend fun updateExperimentProgress(
    experimentId: String,
    completed: Boolean,
    progressPercent: Int,
    score: Int,
    currentStep: Int = 0,
    notes: String? = null,
    observations: String? = null
  )

  /**
   * Increments and records granular step progress within an active experiment session.
   */
  suspend fun recordStepProgress(
    experimentId: String,
    currentStep: Int,
    totalSteps: Int
  )

  // ---------------------------------------------------------------------------
  // Saved Experiments Operations
  // ---------------------------------------------------------------------------
  fun getSavedExperiments(): Flow<List<SavedExperiment>>
  fun isExperimentSaved(experimentId: String): Flow<Boolean>
  suspend fun saveExperiment(
    experimentId: String,
    customNotes: String = "",
    configJson: String = "{}",
    tags: String = ""
  ): SavedExperiment?
  suspend fun removeSavedExperiment(experimentId: String)
  suspend fun toggleExperimentSaved(experimentId: String): Boolean

  // ---------------------------------------------------------------------------
  // Science Department Progress Operations
  // ---------------------------------------------------------------------------
  fun getDepartmentProgress(departmentId: String): Flow<DepartmentProgress?>
  suspend fun getDepartmentProgressDirect(departmentId: String): DepartmentProgress?
  suspend fun updateDepartmentProgress(progress: DepartmentProgress)
  suspend fun recalculateDepartmentProgress(departmentId: String)

  // ---------------------------------------------------------------------------
  // Offline Laboratory Notes Operations
  // ---------------------------------------------------------------------------
  suspend fun saveOfflineLabNote(note: OfflineLabNote): Long
  suspend fun updateOfflineLabNote(note: OfflineLabNote)
  suspend fun deleteOfflineLabNote(note: OfflineLabNote)
  suspend fun deleteOfflineLabNoteById(id: Long)
  suspend fun setOfflineLabNotePinned(id: Long, isPinned: Boolean)
  fun getOfflineLabNoteById(id: Long): Flow<OfflineLabNote?>
  fun getOfflineNotesByDepartment(deptId: String): Flow<List<OfflineLabNote>>
  fun getOfflineNotesByExperiment(experimentId: String): Flow<List<OfflineLabNote>>
  fun searchOfflineLabNotes(query: String): Flow<List<OfflineLabNote>>
  fun getPinnedOfflineLabNotes(): Flow<List<OfflineLabNote>>

  // ---------------------------------------------------------------------------
  // Observation and hypothesis simulation note operations
  // ---------------------------------------------------------------------------
  suspend fun saveSimulationNote(note: SimulationNote): Long
  fun getSimulationNotesForExperiment(experimentId: String): Flow<List<SimulationNote>>
  fun getSimulationNotesForDepartment(deptId: String): Flow<List<SimulationNote>>
  suspend fun deleteSimulationNote(note: SimulationNote)
  suspend fun deleteSimulationNoteById(id: Long)

  // Chemical reaction execution logging operations
  suspend fun logReaction(log: ReactionLog): Long
  fun getReactionLogsForReaction(reactionId: String): Flow<List<ReactionLog>>
  suspend fun deleteReactionLog(log: ReactionLog)
  suspend fun deleteReactionLogById(id: Long)
  suspend fun clearReactionLogs()

  // Curriculum database seeding & reset
  suspend fun seedCategories(): Int
  suspend fun seedDepartmentProgress(): Int
  suspend fun seedCurriculumExperiments(): Int
  suspend fun seedAllExperiments(): Int
  suspend fun ensureSeeded()
  suspend fun clearAll()
}
