package com.example.ui.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.ExperimentRepository
import com.example.data.local.LabRepository
import com.example.data.local.UserProgressSummary
import com.example.data.local.entity.Category
import com.example.data.local.entity.Experiment
import com.example.data.local.entity.ReactionLog
import com.example.data.local.entity.SimulationNote
import com.example.data.local.entity.VolatilityRisk
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancelChildren
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * ViewModel managing curriculum discovery, department filtering, user progress aggregation,
 * and observational note logging.
 *
 * Adheres strictly to the clean architecture Repository pattern: it interacts solely with
 * [LabRepository] without any direct references to Room DAOs or SQLite databases.
 */
class LabCurriculumViewModel(
  private val repository: LabRepository,
  started: SharingStarted = SharingStarted.WhileSubscribed(5_000),
  coroutineScope: CoroutineScope? = null
) : ViewModel() {

  private val scope: CoroutineScope = coroutineScope ?: viewModelScope

  // Selected department filter; null indicates "All Departments"
  private val _selectedDepartmentId = MutableStateFlow<String?>(null)
  val selectedDepartmentId: StateFlow<String?> = _selectedDepartmentId.asStateFlow()

  // Real-time search query for filtering experiments
  private val _searchQuery = MutableStateFlow("")
  val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

  // Ephemeral feedback / status message
  private val _statusMessage = MutableStateFlow<String?>(null)
  val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

  // All categories / scientific departments from repository
  val categories: StateFlow<List<Category>> = repository.allCategories
    .stateIn(
      scope = scope,
      started = started,
      initialValue = emptyList()
    )

  // All experiments in curriculum
  val allExperiments: StateFlow<List<Experiment>> = repository.allExperiments
    .stateIn(
      scope = scope,
      started = started,
      initialValue = emptyList()
    )

  // Completed experiments
  val completedExperiments: StateFlow<List<Experiment>> = repository.completedExperiments
    .stateIn(
      scope = scope,
      started = started,
      initialValue = emptyList()
    )

  // Aggregated user progress summary (overall completion, average score, department progress)
  val userProgressSummary: StateFlow<UserProgressSummary> = repository.userProgressSummary
    .stateIn(
      scope = scope,
      started = started,
      initialValue = UserProgressSummary()
    )

  // Filtered experiments matching current department selection and search query
  val filteredExperiments: StateFlow<List<Experiment>> = combine(
    repository.allExperiments,
    _selectedDepartmentId,
    _searchQuery
  ) { experiments, deptId, query ->
    experiments.filter { exp ->
      val matchesDept = deptId.isNullOrEmpty() || exp.departmentId.equals(deptId, ignoreCase = true) || exp.categoryId.equals(deptId, ignoreCase = true)
      val matchesQuery = query.isBlank() || exp.title.contains(query, ignoreCase = true) || exp.aim.contains(query, ignoreCase = true) || exp.level.contains(query, ignoreCase = true)
      matchesDept && matchesQuery
    }
  }.stateIn(
    scope = scope,
    started = started,
    initialValue = emptyList()
  )

  // All simulation notes recorded by the student
  val allSimulationNotes: StateFlow<List<SimulationNote>> = repository.allSimulationNotes
    .stateIn(
      scope = scope,
      started = started,
      initialValue = emptyList()
    )

  // All reaction execution logs
  val allReactionLogs: StateFlow<List<ReactionLog>> = repository.allReactionLogs
    .stateIn(
      scope = scope,
      started = started,
      initialValue = emptyList()
    )

  fun clearScope() {
    scope.coroutineContext.cancelChildren()
  }

  init {
    // Ensure database curriculum is seeded on startup
    scope.launch {
      repository.ensureSeeded()
    }
  }

  fun selectDepartment(deptId: String?) {
    _selectedDepartmentId.value = deptId
  }

  fun setSearchQuery(query: String) {
    _searchQuery.value = query
  }

  fun clearStatusMessage() {
    _statusMessage.value = null
  }

  /**
   * Persists progress for an experiment and updates the parent category's stats.
   */
  fun updateExperimentProgress(
    experimentId: String,
    completed: Boolean,
    progressPercent: Int,
    score: Int,
    currentStep: Int = 0,
    notes: String? = null,
    observations: String? = null
  ): Job = scope.launch {
    try {
      repository.updateExperimentProgress(
        experimentId = experimentId,
        completed = completed,
        progressPercent = progressPercent,
        score = score,
        currentStep = currentStep,
        notes = notes,
        observations = observations
      )
      _statusMessage.value = "Progress updated for $experimentId"
    } catch (e: Exception) {
      _statusMessage.value = "Failed to update progress: ${e.localizedMessage}"
    }
  }

  /**
   * Records step progress within an active experiment session.
   */
  fun recordStepProgress(
    experimentId: String,
    currentStep: Int,
    totalSteps: Int
  ): Job = scope.launch {
    try {
      repository.recordStepProgress(experimentId, currentStep, totalSteps)
    } catch (e: Exception) {
      _statusMessage.value = "Failed to record step: ${e.localizedMessage}"
    }
  }

  /**
   * Saves a student observation and hypothesis note.
   */
  fun saveSimulationNote(
    note: SimulationNote,
    onSaved: ((Long) -> Unit)? = null
  ): Job = scope.launch {
    try {
      val id = repository.saveSimulationNote(note)
      _statusMessage.value = "Observation note saved"
      onSaved?.invoke(id)
    } catch (e: Exception) {
      _statusMessage.value = "Failed to save note: ${e.localizedMessage}"
    }
  }

  /**
   * Deletes a student simulation note.
   */
  fun deleteSimulationNote(note: SimulationNote): Job = scope.launch {
    try {
      repository.deleteSimulationNote(note)
      _statusMessage.value = "Note deleted"
    } catch (e: Exception) {
      _statusMessage.value = "Failed to delete note: ${e.localizedMessage}"
    }
  }

  /**
   * Logs a chemical reaction execution.
   */
  fun logReactionExecution(
    reactionId: String,
    reactionTitle: String,
    balancedEquation: String = "",
    temperatureKelvin: Double = 298.15,
    pressureAtm: Double = 1.0,
    catalystName: String? = null,
    catalystConcentrationMolar: Double = 0.0,
    volatilityRisk: VolatilityRisk = VolatilityRisk.LOW,
    wasUserConfirmed: Boolean = false,
    finalConversionPercent: Double = 0.0,
    peakRateConstantK: Double = 0.0,
    equilibriumYieldPercent: Double = 0.0,
    phaseChangeEvents: String? = null,
    safetyAlertsEncountered: String? = null
  ): Job = scope.launch {
    try {
      val log = ReactionLog(
        reactionId = reactionId,
        reactionTitle = reactionTitle,
        balancedEquation = balancedEquation,
        temperatureKelvin = temperatureKelvin,
        pressureAtm = pressureAtm,
        catalystName = catalystName,
        catalystConcentrationMolar = catalystConcentrationMolar,
        volatilityRisk = volatilityRisk.name,
        wasUserConfirmed = wasUserConfirmed,
        finalConversionPercent = finalConversionPercent,
        peakRateConstantK = peakRateConstantK,
        equilibriumYieldPercent = equilibriumYieldPercent,
        phaseChangeEvents = phaseChangeEvents,
        safetyAlertsEncountered = safetyAlertsEncountered
      )
      repository.logReaction(log)
      _statusMessage.value = "Reaction execution logged"
    } catch (e: Exception) {
      _statusMessage.value = "Failed to log reaction: ${e.localizedMessage}"
    }
  }

  /**
   * Clears reaction history logs.
   */
  fun clearReactionLogs(): Job = scope.launch {
    try {
      repository.clearReactionLogs()
      _statusMessage.value = "Reaction logs cleared"
    } catch (e: Exception) {
      _statusMessage.value = "Failed to clear reaction logs: ${e.localizedMessage}"
    }
  }

  /**
   * Resets all user progress and re-seeds curriculum defaults.
   */
  fun resetAllProgress(): Job = scope.launch {
    try {
      repository.clearAll()
      repository.seedAllExperiments()
      _statusMessage.value = "All laboratory progress reset"
    } catch (e: Exception) {
      _statusMessage.value = "Failed to reset progress: ${e.localizedMessage}"
    }
  }

  companion object {
    /**
     * Factory provider for standard ViewModel injection with [LabRepository].
     */
    fun provideFactory(repository: LabRepository): ViewModelProvider.Factory =
      object : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
          if (modelClass.isAssignableFrom(LabCurriculumViewModel::class.java)) {
            return LabCurriculumViewModel(repository) as T
          }
          throw IllegalArgumentException("Unknown ViewModel class ${modelClass.name}")
        }
      }

    /**
     * Factory provider creating a default repository instance from an Android Context.
     */
    fun provideFactory(context: Context): ViewModelProvider.Factory {
      val repository = ExperimentRepository.getInstance(context)
      return provideFactory(repository)
    }
  }
}
