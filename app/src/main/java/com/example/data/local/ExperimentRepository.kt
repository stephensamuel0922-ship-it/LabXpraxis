package com.example.data.local

import android.content.Context
import com.example.data.DepartmentsData
import com.example.data.ExperimentsData
import com.example.data.local.dao.CategoryDao
import com.example.data.local.dao.DepartmentProgressDao
import com.example.data.local.dao.ExperimentDao
import com.example.data.local.dao.LaboratoryStatusDao
import com.example.data.local.dao.OfflineLabNoteDao
import com.example.data.local.dao.ReactionLogDao
import com.example.data.local.dao.SavedExperimentDao
import com.example.data.local.dao.SimulationNoteDao
import com.example.data.local.entity.Category
import com.example.data.local.entity.CategoryWithExperiments
import com.example.data.local.entity.DepartmentProgress
import com.example.data.local.entity.DepartmentProgressDefaults
import com.example.data.local.entity.Experiment
import com.example.data.local.entity.LaboratoryStatus
import com.example.data.local.entity.OfflineLabNote
import com.example.data.local.entity.ReactionLog
import com.example.data.local.entity.SavedExperiment
import com.example.data.local.entity.SimulationNote
import com.example.data.local.entity.toCategoryEntity
import com.example.data.local.entity.toEntity
import com.example.data.local.entity.toInitialStatus
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.firstOrNull

/**
 * Concrete Repository implementation that abstracts Room data sources (DAOs) and provides
 * a clean, reactive, and unified API for ViewModels to fetch experiment curriculum data,
 * track user progress across the 6 science departments, persist saved experiments, and
 * manage offline laboratory notes.
 */
class ExperimentRepository(
  private val experimentDao: ExperimentDao,
  private val laboratoryStatusDao: LaboratoryStatusDao,
  private val simulationNoteDao: SimulationNoteDao? = null,
  private val reactionLogDao: ReactionLogDao? = null,
  private val categoryDao: CategoryDao? = null,
  private val savedExperimentDao: SavedExperimentDao? = null,
  private val departmentProgressDao: DepartmentProgressDao? = null,
  private val offlineLabNoteDao: OfflineLabNoteDao? = null
) : LabRepository {

  companion object {
    @Volatile
    private var INSTANCE: ExperimentRepository? = null

    /**
     * Singleton accessor for ExperimentRepository given an Android Context.
     */
    fun getInstance(context: Context): ExperimentRepository {
      return INSTANCE ?: synchronized(this) {
        val database = AppDatabase.getDatabase(context.applicationContext)
        val instance = fromDatabase(database)
        INSTANCE = instance
        instance
      }
    }

    /**
     * Factory method creating a repository instance directly from an initialized Room database.
     */
    fun fromDatabase(database: AppDatabase): ExperimentRepository {
      return ExperimentRepository(
        experimentDao = database.experimentDao(),
        laboratoryStatusDao = database.laboratoryStatusDao(),
        simulationNoteDao = database.simulationNoteDao(),
        reactionLogDao = database.reactionLogDao(),
        categoryDao = database.categoryDao(),
        savedExperimentDao = database.savedExperimentDao(),
        departmentProgressDao = database.departmentProgressDao(),
        offlineLabNoteDao = database.offlineLabNoteDao()
      )
    }
  }

  // ---------------------------------------------------------------------------
  // Reactive Streams (Flow) for ViewModel Observation
  // ---------------------------------------------------------------------------

  override val allExperiments: Flow<List<Experiment>> = experimentDao.getAll()
  override val allStatuses: Flow<List<LaboratoryStatus>> = laboratoryStatusDao.getAll()
  override val completedExperiments: Flow<List<Experiment>> = experimentDao.getCompleted()
  override val allSimulationNotes: Flow<List<SimulationNote>> = simulationNoteDao?.getAll() ?: emptyFlow()
  override val allReactionLogs: Flow<List<ReactionLog>> = reactionLogDao?.getAll() ?: emptyFlow()
  override val allCategories: Flow<List<Category>> = categoryDao?.getAll() ?: emptyFlow()
  override val allCategoriesWithExperiments: Flow<List<CategoryWithExperiments>> =
    categoryDao?.getAllCategoriesWithExperiments() ?: emptyFlow()

  override val allSavedExperiments: Flow<List<SavedExperiment>> =
    savedExperimentDao?.getAll() ?: emptyFlow()

  override val allDepartmentProgress: Flow<List<DepartmentProgress>> =
    departmentProgressDao?.getAll() ?: emptyFlow()

  override val allOfflineLabNotes: Flow<List<OfflineLabNote>> =
    offlineLabNoteDao?.getAll() ?: emptyFlow()

  /**
   * Dynamically aggregates overall user laboratory progress across experiments and departments.
   */
  override val userProgressSummary: Flow<UserProgressSummary> =
    combine(allExperiments, allCategories) { experiments, categories ->
      val total = experiments.size
      val completed = experiments.count { it.isCompleted }
      val overallPercent = if (total > 0) (completed.toFloat() / total.toFloat()) * 100f else 0f
      val completedScores = experiments.filter { it.isCompleted && it.score > 0 }.map { it.score }
      val avgScore = if (completedScores.isNotEmpty()) completedScores.average().toInt() else 0
      val deptProgress = categories.associate { it.id to it.progressPercent }
      val totalTime = experiments.sumOf { it.timeSpentSeconds }

      UserProgressSummary(
        totalExperiments = total,
        completedExperiments = completed,
        overallProgressPercent = overallPercent,
        overallAverageScore = avgScore,
        departmentProgressMap = deptProgress,
        totalTimeSpentSeconds = totalTime
      )
    }

  // ---------------------------------------------------------------------------
  // Experiment Queries & Mutations
  // ---------------------------------------------------------------------------

  override fun getExperimentById(id: String): Flow<Experiment?> =
    experimentDao.getById(id)

  override suspend fun getExperimentByIdDirect(id: String): Experiment? =
    experimentDao.getByIdDirect(id)

  override fun getExperimentsByDepartment(deptId: String): Flow<List<Experiment>> =
    experimentDao.getByDepartment(deptId)

  override fun getExperimentsByCategoryId(categoryId: String): Flow<List<Experiment>> =
    experimentDao.getByCategoryId(categoryId)

  override fun getCategoryById(id: String): Flow<Category?> =
    categoryDao?.getById(id) ?: emptyFlow()

  override suspend fun getCategoryByIdDirect(id: String): Category? =
    categoryDao?.getByIdDirect(id)

  override fun getCategoryWithExperiments(id: String): Flow<CategoryWithExperiments?> =
    categoryDao?.getCategoryWithExperiments(id) ?: emptyFlow()

  override fun getStatusByExperimentId(experimentId: String): Flow<LaboratoryStatus?> =
    laboratoryStatusDao.getByExperimentId(experimentId)

  override suspend fun getStatusByExperimentIdDirect(experimentId: String): LaboratoryStatus? =
    laboratoryStatusDao.getByExperimentIdDirect(experimentId)

  override fun getStatusesByDepartment(deptId: String): Flow<List<LaboratoryStatus>> =
    laboratoryStatusDao.getByDepartment(deptId)

  override suspend fun insertExperiment(experiment: Experiment) {
    experimentDao.insert(experiment)
  }

  override suspend fun insertStatus(status: LaboratoryStatus) {
    laboratoryStatusDao.insert(status)
  }

  override suspend fun insertCategory(category: Category) {
    categoryDao?.insert(category)
  }

  override suspend fun insertAllCategories(categories: List<Category>) {
    categoryDao?.insertAll(categories)
  }

  // ---------------------------------------------------------------------------
  // User Progress Updates & Department Synchronization
  // ---------------------------------------------------------------------------

  override suspend fun updateExperimentProgress(
    experimentId: String,
    completed: Boolean,
    progressPercent: Int,
    score: Int,
    currentStep: Int,
    notes: String?,
    observations: String?
  ) {
    experimentDao.updateProgress(
      id = experimentId,
      completed = completed,
      progress = progressPercent,
      score = score,
      currentStep = currentStep,
      notes = notes,
      observations = observations
    )

    val existingStatus = laboratoryStatusDao.getByExperimentIdDirect(experimentId)
    if (existingStatus != null) {
      laboratoryStatusDao.updateProgress(
        experimentId = experimentId,
        progress = progressPercent,
        completed = completed,
        currentStep = currentStep,
        score = score
      )
    } else {
      val exp = experimentDao.getByIdDirect(experimentId)
      laboratoryStatusDao.insert(
        LaboratoryStatus(
          experimentId = experimentId,
          departmentId = exp?.departmentId ?: "",
          isCompleted = completed,
          progressPercent = progressPercent,
          currentStepIndex = currentStep,
          totalSteps = exp?.totalSteps ?: 0,
          score = score,
          notes = notes ?: "",
          observations = observations ?: ""
        )
      )
    }

    // Synchronize parent Category aggregated progress
    val exp = experimentDao.getByIdDirect(experimentId)
    val deptId = exp?.departmentId ?: exp?.categoryId
    if (deptId != null) {
      if (categoryDao != null) {
        val category = categoryDao.getByIdDirect(deptId)
        if (category != null) {
          val completedCount = if (completed) category.completedExperiments + 1 else category.completedExperiments
          val total = category.totalExperiments.coerceAtLeast(1)
          val newProgress = ((completedCount.toDouble() / total) * 100.0).toInt().coerceIn(0, 100)
          categoryDao.updateProgress(
            id = deptId,
            completed = completedCount,
            progress = newProgress,
            avgScore = maxOf(category.averageScore, score)
          )
        }
      }

      // Synchronize DepartmentProgress entity
      recalculateDepartmentProgress(deptId)
    }
  }

  override suspend fun recordStepProgress(
    experimentId: String,
    currentStep: Int,
    totalSteps: Int
  ) {
    val progressPercent = if (totalSteps > 0) {
      ((currentStep.toFloat() / totalSteps.toFloat()) * 100f).toInt().coerceIn(0, 100)
    } else 0
    val isCompleted = currentStep >= totalSteps && totalSteps > 0

    updateExperimentProgress(
      experimentId = experimentId,
      completed = isCompleted,
      progressPercent = progressPercent,
      score = if (isCompleted) 100 else 0,
      currentStep = currentStep
    )
  }

  // ---------------------------------------------------------------------------
  // Saved Experiments Operations
  // ---------------------------------------------------------------------------

  override fun getSavedExperiments(): Flow<List<SavedExperiment>> =
    savedExperimentDao?.getAll() ?: emptyFlow()

  override fun isExperimentSaved(experimentId: String): Flow<Boolean> =
    savedExperimentDao?.isExperimentSaved(experimentId) ?: emptyFlow()

  override suspend fun saveExperiment(
    experimentId: String,
    customNotes: String,
    configJson: String,
    tags: String
  ): SavedExperiment? {
    val exp = experimentDao.getByIdDirect(experimentId) ?: return null
    val saved = SavedExperiment(
      id = experimentId,
      experimentId = experimentId,
      title = exp.title,
      departmentId = exp.departmentId,
      categoryName = exp.categoryId,
      customNotes = customNotes,
      configurationJson = configJson,
      tags = tags,
      score = exp.score,
      progressPercent = exp.progressPercent,
      isFavorite = true,
      savedAtTimestamp = System.currentTimeMillis()
    )
    savedExperimentDao?.insert(saved)
    experimentDao.updateSavedStatus(experimentId, true, System.currentTimeMillis())
    return saved
  }

  override suspend fun removeSavedExperiment(experimentId: String) {
    savedExperimentDao?.deleteByExperimentId(experimentId)
    experimentDao.updateSavedStatus(experimentId, false, null)
  }

  override suspend fun toggleExperimentSaved(experimentId: String): Boolean {
    val isSaved = savedExperimentDao?.isExperimentSavedDirect(experimentId) ?: false
    if (isSaved) {
      removeSavedExperiment(experimentId)
      return false
    } else {
      saveExperiment(experimentId)
      return true
    }
  }

  // ---------------------------------------------------------------------------
  // Science Department Progress Operations
  // ---------------------------------------------------------------------------

  override fun getDepartmentProgress(departmentId: String): Flow<DepartmentProgress?> =
    departmentProgressDao?.getByDepartmentId(departmentId) ?: emptyFlow()

  override suspend fun getDepartmentProgressDirect(departmentId: String): DepartmentProgress? =
    departmentProgressDao?.getByDepartmentIdDirect(departmentId)

  override suspend fun updateDepartmentProgress(progress: DepartmentProgress) {
    departmentProgressDao?.update(progress)
  }

  override suspend fun recalculateDepartmentProgress(departmentId: String) {
    if (departmentProgressDao == null) return
    val experiments = experimentDao.getByDepartment(departmentId).firstOrNull() ?: emptyList()
    val total = experiments.size
    val completed = experiments.count { it.isCompleted }
    val progressPercent = if (total > 0) ((completed.toDouble() / total) * 100.0).toInt().coerceIn(0, 100) else 0
    val scores = experiments.filter { it.isCompleted && it.score > 0 }.map { it.score }
    val avgScore = if (scores.isNotEmpty()) scores.average().toInt() else 0
    val totalTime = experiments.sumOf { it.timeSpentSeconds }
    val mastery = DepartmentProgressDefaults.calculateMasteryLevel(progressPercent, avgScore)

    val existing = departmentProgressDao.getByDepartmentIdDirect(departmentId)
    if (existing != null) {
      departmentProgressDao.updateStats(
        deptId = departmentId,
        completed = completed,
        total = total,
        progress = progressPercent,
        avgScore = avgScore,
        additionalTime = 0L,
        mastery = mastery,
        timestamp = System.currentTimeMillis()
      )
    } else {
      val deptData = DepartmentsData.getById(departmentId)
      val newDept = DepartmentProgress(
        departmentId = departmentId,
        departmentName = deptData?.name ?: departmentId.replaceFirstChar { it.uppercase() },
        shortLabel = deptData?.let { DepartmentsData.shortLabelForDepartment(it.id, it.name) } ?: departmentId,
        completedExperiments = completed,
        totalExperiments = total,
        progressPercent = progressPercent,
        averageScore = avgScore,
        totalTimeSpentSeconds = totalTime,
        masteryLevel = mastery,
        lastActivityTimestamp = System.currentTimeMillis()
      )
      departmentProgressDao.insert(newDept)
    }
  }

  override suspend fun seedDepartmentProgress(): Int {
    if (departmentProgressDao == null) return 0
    val defaults = DepartmentProgressDefaults.initialDepartmentProgressList()
    departmentProgressDao.insertAll(defaults)
    return defaults.size
  }

  // ---------------------------------------------------------------------------
  // Offline Laboratory Notes Operations
  // ---------------------------------------------------------------------------

  override suspend fun saveOfflineLabNote(note: OfflineLabNote): Long =
    offlineLabNoteDao?.insert(note) ?: -1L

  override suspend fun updateOfflineLabNote(note: OfflineLabNote) {
    offlineLabNoteDao?.update(note)
  }

  override suspend fun deleteOfflineLabNote(note: OfflineLabNote) {
    offlineLabNoteDao?.delete(note)
  }

  override suspend fun deleteOfflineLabNoteById(id: Long) {
    offlineLabNoteDao?.deleteById(id)
  }

  override suspend fun setOfflineLabNotePinned(id: Long, isPinned: Boolean) {
    offlineLabNoteDao?.setPinned(id, isPinned)
  }

  override fun getOfflineLabNoteById(id: Long): Flow<OfflineLabNote?> =
    offlineLabNoteDao?.getById(id) ?: emptyFlow()

  override fun getOfflineNotesByDepartment(deptId: String): Flow<List<OfflineLabNote>> =
    offlineLabNoteDao?.getByDepartmentId(deptId) ?: emptyFlow()

  override fun getOfflineNotesByExperiment(experimentId: String): Flow<List<OfflineLabNote>> =
    offlineLabNoteDao?.getByExperimentId(experimentId) ?: emptyFlow()

  override fun searchOfflineLabNotes(query: String): Flow<List<OfflineLabNote>> =
    offlineLabNoteDao?.searchNotes(query) ?: emptyFlow()

  override fun getPinnedOfflineLabNotes(): Flow<List<OfflineLabNote>> =
    offlineLabNoteDao?.getPinnedNotes() ?: emptyFlow()

  // ---------------------------------------------------------------------------
  // Observation and Hypothesis Simulation Note Operations
  // ---------------------------------------------------------------------------

  override fun getSimulationNotesForExperiment(experimentId: String): Flow<List<SimulationNote>> =
    simulationNoteDao?.getByExperimentId(experimentId) ?: emptyFlow()

  override fun getSimulationNotesForDepartment(deptId: String): Flow<List<SimulationNote>> =
    simulationNoteDao?.getByDepartmentId(deptId) ?: emptyFlow()

  override suspend fun saveSimulationNote(note: SimulationNote): Long =
    simulationNoteDao?.insert(note) ?: -1L

  override suspend fun deleteSimulationNote(note: SimulationNote) {
    simulationNoteDao?.delete(note)
  }

  override suspend fun deleteSimulationNoteById(id: Long) {
    simulationNoteDao?.deleteById(id)
  }

  // ---------------------------------------------------------------------------
  // Chemical Reaction Execution Logging Operations
  // ---------------------------------------------------------------------------

  override fun getReactionLogsForReaction(reactionId: String): Flow<List<ReactionLog>> =
    reactionLogDao?.getByReactionId(reactionId) ?: emptyFlow()

  override suspend fun logReaction(log: ReactionLog): Long =
    reactionLogDao?.insert(log) ?: -1L

  override suspend fun deleteReactionLog(log: ReactionLog) {
    reactionLogDao?.delete(log)
  }

  override suspend fun deleteReactionLogById(id: Long) {
    reactionLogDao?.deleteById(id)
  }

  override suspend fun clearReactionLogs() {
    reactionLogDao?.clearAll()
  }

  // ---------------------------------------------------------------------------
  // Curriculum Database Seeding & Setup
  // ---------------------------------------------------------------------------

  override suspend fun seedCategories(): Int {
    if (categoryDao == null) return 0
    val categories = DepartmentsData.list.mapIndexed { index, dept ->
      dept.toCategoryEntity(orderIndex = index)
    }
    categoryDao.insertAll(categories)
    return categories.size
  }

  override suspend fun seedCurriculumExperiments(): Int {
    seedCategories()
    seedDepartmentProgress()
    val curriculum = ExperimentsData.curriculum49
    val experimentEntities = curriculum.map { it.toEntity() }
    val statusEntities = curriculum.map { it.toInitialStatus() }
    experimentDao.insertAll(experimentEntities)
    laboratoryStatusDao.insertAll(statusEntities)
    return experimentEntities.size
  }

  override suspend fun seedAllExperiments(): Int {
    seedCategories()
    seedDepartmentProgress()
    val allExps = ExperimentsData.all
    val experimentEntities = allExps.map { it.toEntity() }
    val statusEntities = allExps.map { it.toInitialStatus() }
    experimentDao.insertAll(experimentEntities)
    laboratoryStatusDao.insertAll(statusEntities)
    return experimentEntities.size
  }

  override suspend fun ensureSeeded() {
    if (categoryDao != null && categoryDao.countDirect() == 0) {
      seedCategories()
    }
    if (departmentProgressDao != null && departmentProgressDao.countDirect() == 0) {
      seedDepartmentProgress()
    }
    if (experimentDao.countDirect() == 0) {
      seedCurriculumExperiments()
    }
  }

  override suspend fun clearAll() {
    experimentDao.deleteAll()
    laboratoryStatusDao.deleteAll()
    categoryDao?.deleteAll()
    savedExperimentDao?.deleteAll()
    departmentProgressDao?.deleteAll()
    offlineLabNoteDao?.deleteAll()
  }
}
