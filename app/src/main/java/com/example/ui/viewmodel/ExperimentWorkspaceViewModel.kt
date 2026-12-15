package com.example.ui.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.ExperimentRepository
import com.example.data.local.LabRepository
import com.example.data.local.entity.Experiment
import com.example.data.local.entity.HypothesisOutcome
import com.example.data.local.entity.LaboratoryStatus
import com.example.data.local.entity.SimulationNote
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancelChildren
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * ViewModel managing the interactive laboratory experiment workspace.
 * Tracks step-by-step experiment execution, active simulation notes, hypothesis validation,
 * and user progress synchronization via [LabRepository].
 */
@OptIn(ExperimentalCoroutinesApi::class)
class ExperimentWorkspaceViewModel(
  private val repository: LabRepository,
  started: SharingStarted = SharingStarted.WhileSubscribed(5_000),
  coroutineScope: CoroutineScope? = null
) : ViewModel() {

  private val scope: CoroutineScope = coroutineScope ?: viewModelScope

  // Currently loaded experiment ID
  private val _activeExperimentId = MutableStateFlow<String?>(null)
  val activeExperimentId: StateFlow<String?> = _activeExperimentId.asStateFlow()

  // Real-time experiment entity from database
  val currentExperiment: StateFlow<Experiment?> = _activeExperimentId
    .flatMapLatest { id ->
      if (id.isNullOrEmpty()) flowOf(null) else repository.getExperimentById(id)
    }
    .stateIn(
      scope = scope,
      started = started,
      initialValue = null
    )

  // Real-time laboratory operational status
  val currentStatus: StateFlow<LaboratoryStatus?> = _activeExperimentId
    .flatMapLatest { id ->
      if (id.isNullOrEmpty()) flowOf(null) else repository.getStatusByExperimentId(id)
    }
    .stateIn(
      scope = scope,
      started = started,
      initialValue = null
    )

  // Observation notes recorded specifically for this experiment
  val experimentNotes: StateFlow<List<SimulationNote>> = _activeExperimentId
    .flatMapLatest { id ->
      if (id.isNullOrEmpty()) flowOf(emptyList()) else repository.getSimulationNotesForExperiment(id)
    }
    .stateIn(
      scope = scope,
      started = started,
      initialValue = emptyList()
    )

  fun clearScope() {
    scope.coroutineContext.cancelChildren()
  }

  // Granular step navigation within the active simulation
  private val _currentStepIndex = MutableStateFlow(0)
  val currentStepIndex: StateFlow<Int> = _currentStepIndex.asStateFlow()

  private val _totalSteps = MutableStateFlow(5)
  val totalSteps: StateFlow<Int> = _totalSteps.asStateFlow()

  // In-session drafts for notes and observations
  private val _draftHypothesis = MutableStateFlow("")
  val draftHypothesis: StateFlow<String> = _draftHypothesis.asStateFlow()

  private val _draftObservations = MutableStateFlow("")
  val draftObservations: StateFlow<String> = _draftObservations.asStateFlow()

  // Ephemeral feedback / status
  private val _statusMessage = MutableStateFlow<String?>(null)
  val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

  /**
   * Loads an experiment into the active workspace, initializing step index and draft notes.
   */
  fun loadExperiment(experimentId: String, totalStepsCount: Int = 5): Job {
    _activeExperimentId.value = experimentId
    _totalSteps.value = totalStepsCount.coerceAtLeast(1)

    return scope.launch {
      val exp = repository.getExperimentByIdDirect(experimentId)
      if (exp != null) {
        _currentStepIndex.value = exp.currentStepIndex
        if (exp.totalSteps > 0) {
          _totalSteps.value = exp.totalSteps
        }
        _draftObservations.value = exp.observations
      }
    }
  }

  fun setTotalSteps(total: Int) {
    _totalSteps.value = total.coerceAtLeast(1)
  }

  fun setStep(step: Int): Job? {
    val total = _totalSteps.value
    val clamped = step.coerceIn(0, total - 1)
    _currentStepIndex.value = clamped
    return recordStepProgress()
  }

  fun nextStep(): Job? {
    val current = _currentStepIndex.value
    val total = _totalSteps.value
    return if (current < total - 1) {
      _currentStepIndex.value = current + 1
      recordStepProgress()
    } else null
  }

  fun previousStep(): Job? {
    val current = _currentStepIndex.value
    return if (current > 0) {
      _currentStepIndex.value = current - 1
      recordStepProgress()
    } else null
  }

  fun updateDraftHypothesis(hypothesis: String) {
    _draftHypothesis.value = hypothesis
  }

  fun updateDraftObservations(observations: String) {
    _draftObservations.value = observations
  }

  fun clearStatusMessage() {
    _statusMessage.value = null
  }

  /**
   * Persists the current step progress to the database via repository.
   */
  fun recordStepProgress(): Job? {
    val expId = _activeExperimentId.value ?: return null
    val step = _currentStepIndex.value
    val total = _totalSteps.value

    return scope.launch {
      try {
        repository.recordStepProgress(
          experimentId = expId,
          currentStep = step + 1,
          totalSteps = total
        )
      } catch (e: Exception) {
        _statusMessage.value = "Failed to record step progress: ${e.localizedMessage}"
      }
    }
  }

  /**
   * Marks the experiment as fully completed with final score and observation notes.
   */
  fun completeExperiment(
    score: Int = 100,
    notes: String? = null,
    observations: String? = null
  ): Job? {
    val expId = _activeExperimentId.value ?: return null
    return scope.launch {
      try {
        val total = _totalSteps.value
        _currentStepIndex.value = total - 1

        val finalObs = observations ?: _draftObservations.value
        val finalNotes = notes ?: "Experiment successfully completed with score $score%"

        repository.updateExperimentProgress(
          experimentId = expId,
          completed = true,
          progressPercent = 100,
          score = score,
          currentStep = total,
          notes = finalNotes,
          observations = finalObs
        )
        _statusMessage.value = "Experiment completed with score $score%!"
      } catch (e: Exception) {
        _statusMessage.value = "Failed to complete experiment: ${e.localizedMessage}"
      }
    }
  }

  /**
   * Saves an observation and hypothesis entry for this experiment.
   */
  fun saveObservationNote(
    hypothesis: String = _draftHypothesis.value,
    observations: String = _draftObservations.value,
    outcome: HypothesisOutcome = HypothesisOutcome.CONFIRMED,
    temperatureRecorded: String? = null,
    pressureRecorded: String? = null,
    catalystRecorded: String? = null,
    onSaved: ((Long) -> Unit)? = null
  ): Job? {
    val expId = _activeExperimentId.value ?: return null
    val exp = currentExperiment.value
    val title = exp?.title ?: "Laboratory Simulation"
    val deptId = exp?.departmentId ?: "chemistry"

    return scope.launch {
      try {
        val note = SimulationNote(
          experimentId = expId,
          simulationTitle = title,
          departmentId = deptId,
          hypothesis = hypothesis,
          observations = observations,
          outcome = outcome.name,
          temperatureRecorded = temperatureRecorded,
          pressureRecorded = pressureRecorded,
          catalystRecorded = catalystRecorded
        )
        val noteId = repository.saveSimulationNote(note)
        _statusMessage.value = "Observation logged successfully"
        onSaved?.invoke(noteId)
      } catch (e: Exception) {
        _statusMessage.value = "Failed to log observation: ${e.localizedMessage}"
      }
    }
  }

  /**
   * Deletes a specific note.
   */
  fun deleteNote(note: SimulationNote): Job = scope.launch {
    try {
      repository.deleteSimulationNote(note)
      _statusMessage.value = "Note deleted"
    } catch (e: Exception) {
      _statusMessage.value = "Failed to delete note: ${e.localizedMessage}"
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
          if (modelClass.isAssignableFrom(ExperimentWorkspaceViewModel::class.java)) {
            return ExperimentWorkspaceViewModel(repository) as T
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
