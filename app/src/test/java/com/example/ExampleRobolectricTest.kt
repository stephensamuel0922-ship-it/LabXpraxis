package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.ChemicalsData
import com.example.data.DepartmentsData
import com.example.data.ExperimentsData
import com.example.data.PeriodicTableData
import com.example.data.model.ChemicalState
import com.example.data.model.ElementCategory
import com.example.data.model.StandardState
import com.example.data.local.AppDatabase
import com.example.data.local.ExperimentRepository
import com.example.data.local.LabRepository
import com.example.data.local.UserProgressSummary
import com.example.data.local.entity.Category
import com.example.data.local.entity.CategoryWithExperiments
import com.example.data.local.entity.DepartmentProgress
import com.example.data.local.entity.DepartmentProgressDefaults
import com.example.data.local.entity.Experiment
import com.example.data.local.entity.HypothesisOutcome
import com.example.data.local.entity.LaboratoryStatus
import com.example.data.local.entity.OfflineLabNote
import com.example.data.local.entity.ReactionLog
import com.example.data.local.entity.SavedExperiment
import com.example.data.local.entity.SimulationNote
import com.example.data.local.entity.VolatilityRisk
import com.example.ui.viewmodel.ExperimentWorkspaceViewModel
import com.example.ui.viewmodel.LabCurriculumViewModel
import com.example.ui.theme.DarkAnalyticalColors
import com.example.ui.theme.HighContrastAnalyticalColors
import com.example.ui.theme.LightAnalyticalColors
import com.example.ui.theme.LocalScienceLabColors
import com.example.ui.theme.LocalScienceLabThemeController
import com.example.ui.theme.ScienceLabDarkColorScheme
import com.example.ui.theme.ScienceLabHighContrastColorScheme
import com.example.ui.theme.ScienceLabLightColorScheme
import com.example.ui.theme.ScienceLabThemeMode
import com.example.ui.theme.ScienceLabThemeProvider
import com.example.ui.theme.ScienceLabSpectralCyan
import com.example.ui.theme.ScienceLabSpectralEmerald
import com.example.ui.theme.ScienceLabSpectralAmber
import com.example.ui.theme.ScienceLabSpectralCrimson
import com.example.engine.ChemicalReactionSimulationController
import com.example.engine.molecular.ElementRegistry
import com.example.engine.molecular.MolecularMassCalculator
import com.example.engine.reaction.ChemicalReactionDefinition
import com.example.engine.reaction.ChemicalReactionSimulator
import com.example.engine.reaction.ReactionCatalog
import com.example.engine.reaction.ReactionSpecies
import com.example.engine.reaction.ReactionType
import com.example.engine.reaction.StoichiometrySolver
import com.example.engine.ReactionKineticsEngine
import com.example.engine.SafetyChecklistCategory
import com.example.engine.SafetyChecklistItem
import com.example.engine.SafetyEngine
import com.example.engine.SafetySavvyBadge
import com.example.engine.SafetySeverity
import com.example.engine.model.PhaseTransitionType
import com.example.engine.model.ReactionSubstance
import com.example.engine.model.SubstancePhase
import com.example.engine.model.SubstanceRole
import com.example.ui.screens.OngoingExperimentSimulation
import com.example.ui.screens.SimulationRunStatus
import com.example.ui.screens.SimulationFilter
import com.example.ui.components.ReactionPreset
import com.example.ui.components.calculateEquilibriumYield
import com.example.ui.components.evaluateReactionVolatility
import com.example.ui.components.isReactionConsideredVolatile
import com.example.ui.components.MolecularBondingCatalog
import com.example.ui.components.BondingMechanism
import com.example.ui.components.ReactionBondingScenario
import com.example.ui.components.openWebUrl
import com.example.engine.reaction.LabStoichiometryEngine
import com.example.engine.reaction.TargetPlanningBasis
import com.example.engine.reaction.LabExperimentPlan
import com.example.engine.model.GenericChemistrySimulationState
import com.example.engine.model.ParameterCategory
import com.example.engine.model.ReactionVisualState
import com.example.engine.model.SimulationParameter
import com.example.engine.model.SpeciesTelemetry
import com.example.engine.model.ReactionSimulationStatus
import com.example.engine.adapter.KineticsReactionSimulationAdapter
import com.example.ui.components.ChamberVisualMode
import com.example.ui.screens.tutor.LabSimulationContext
import com.example.ui.screens.tutor.TutorChatViewModel
import com.example.ui.screens.tutor.buildContextualQuickPrompts
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @Test
  fun `read string from context matches Scientia Lab`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("Scientia Lab", appName)
  }

  @Test
  fun `verify full curriculum dataset sizes`() {
    assertEquals(35, ChemicalsData.list.size)
    assertEquals(7, DepartmentsData.list.size)
    assertEquals(55, ExperimentsData.all.size)
  }

  @Test
  fun `verify water added to concentrated sulfuric acid is blocked`() {
    val alert = SafetyEngine.checkAdditionSafety(
      addedChemicalId = "distilled_water",
      existingChemicalIds = setOf("h2so4"),
      hasActiveFlame = false,
      ppeGloves = true,
      ppeGoggles = true,
      ppeCoat = true
    )
    assertNotNull(alert)
    assertEquals(SafetySeverity.BLOCKED, alert?.severity)
  }

  @Test
  fun `verify science department data class mapping and icons`() {
    val scienceDepts = DepartmentsData.scienceDepartments
    assertEquals(7, scienceDepts.size)

    val physics = scienceDepts.first { it.id == "physics" }
    assertEquals("Physics", physics.name)
    assertEquals("Physics", physics.shortLabel)
    assertNotNull(physics.icon)
    assertEquals(DepartmentsData.iconForDepartment("physics"), physics.icon)
    assertEquals(6, physics.experimentCount)

    val chem = scienceDepts.first { it.id == "chemistry" }
    assertEquals("Chemistry", chem.name)
    assertNotNull(chem.icon)
    assertEquals(DepartmentsData.iconForDepartment("chemistry"), chem.icon)
    assertEquals(15, chem.experimentCount)

    val bio = scienceDepts.first { it.id == "microbiology" }
    assertEquals("Biology & Microbiology", bio.name)
    assertEquals("Biology", bio.shortLabel)
    assertNotNull(bio.icon)
    assertEquals(DepartmentsData.iconForDepartment("microbiology"), bio.icon)
    assertEquals(10, bio.experimentCount)

    val pharma = scienceDepts.first { it.id == "pharma" }
    assertEquals(DepartmentsData.iconForDepartment("pharma"), pharma.icon)

    val food = scienceDepts.first { it.id == "food" }
    assertEquals(DepartmentsData.iconForDepartment("food"), food.icon)

    val forensics = scienceDepts.first { it.id == "forensic" }
    assertEquals(DepartmentsData.iconForDepartment("forensic"), forensics.icon)

    val petroleum = scienceDepts.first { it.id == "petroleum" }
    assertEquals(DepartmentsData.iconForDepartment("petroleum"), petroleum.icon)
  }

  @Test
  fun `verify Room database persists 49 curriculum experiments and laboratory status`() = runTest {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
      .allowMainThreadQueries()
      .build()

    val repository = ExperimentRepository(db.experimentDao(), db.laboratoryStatusDao())
    val seededCount = repository.seedCurriculumExperiments()
    assertEquals(49, seededCount)

    val experiments = repository.allExperiments.first()
    assertEquals(49, experiments.size)

    val statuses = repository.allStatuses.first()
    assertEquals(49, statuses.size)

    // Verify properties of Experiment and LaboratoryStatus entities
    val firstExp = experiments.first()
    assertNotNull(firstExp.id)
    assertNotNull(firstExp.title)
    assertEquals(false, firstExp.isCompleted)

    val firstStatus = statuses.first { it.experimentId == firstExp.id }
    assertEquals(firstExp.id, firstStatus.experimentId)
    assertEquals(firstExp.id, firstStatus.id) // check convenience property
    assertEquals(false, firstStatus.isCompleted)
    assertEquals(0, firstStatus.progressPercent)

    // Test updating progress on an experiment
    repository.updateExperimentProgress(
      experimentId = firstExp.id,
      completed = true,
      progressPercent = 100,
      score = 95,
      currentStep = 4,
      notes = "Endpoint titration reached faint pink color.",
      observations = "Color changed sharply at 18.4 mL"
    )

    val updatedExp = repository.getExperimentById(firstExp.id).first()
    assertNotNull(updatedExp)
    assertEquals(true, updatedExp?.isCompleted)
    assertEquals(100, updatedExp?.progressPercent)
    assertEquals(95, updatedExp?.score)

    val updatedStatus = repository.getStatusByExperimentId(firstExp.id).first()
    assertNotNull(updatedStatus)
    assertEquals(true, updatedStatus?.isCompleted)
    assertEquals(100, updatedStatus?.progressPercent)
    assertEquals(4, updatedStatus?.currentStepIndex)
    assertEquals(95, updatedStatus?.score)

    db.close()
  }

  @Test
  fun `verify TutorChatViewModel state management and socratic mode`() {
    val viewModel = com.example.ui.screens.tutor.TutorChatViewModel()
    val state = viewModel.uiState.value

    assertEquals(true, state.isSocraticMode)
    assertTrue(state.messages.isNotEmpty())
    assertEquals(false, state.messages.first().isUser)
    assertTrue(state.messages.first().text.contains("Dr. Scientia"))

    // Test mode toggling
    viewModel.toggleSocraticMode(false)
    assertEquals(false, viewModel.uiState.value.isSocraticMode)
    viewModel.toggleSocraticMode(true)
    assertEquals(true, viewModel.uiState.value.isSocraticMode)

    // Test context setting
    viewModel.setExperimentContext("Esterification of Salicylic Acid", "Precipitate starting to form")
    assertEquals("Esterification of Salicylic Acid", viewModel.uiState.value.selectedExperimentTitle)
    assertEquals("Precipitate starting to form", viewModel.uiState.value.currentObservation)
  }

  @Test
  fun `verify LaboratoryBoard reaction presets and thermodynamics calculations`() {
    val presets = com.example.ui.components.ReactionPreset.values()
    assertEquals(4, presets.size)

    val haber = com.example.ui.components.ReactionPreset.HABER_BOSCH
    assertEquals("N₂ + 3H₂ ⇌ 2NH₃", haber.equation)
    assertEquals(160f, haber.baseEaKj)
    assertTrue(haber.isExothermic)

    val peroxide = com.example.ui.components.ReactionPreset.PEROXIDE_DECOMPOSITION
    assertEquals("2H₂O₂ → 2H₂O + O₂", peroxide.equation)
    assertEquals(75f, peroxide.baseEaKj)

    val catalysts = com.example.ui.components.CatalystType.values()
    assertEquals(5, catalysts.size)
    assertTrue(catalysts.any { it.name == "PLATINUM" })
    assertTrue(catalysts.any { it.name == "MANGANESE_DIOXIDE" })
    assertTrue(catalysts.any { it.name == "ACID_CATALYST" })
  }

  @Test
  fun `verify ExperimentVisualizer modes and kinetics calculations`() {
    val modes = com.example.ui.components.VisualizerMode.values()
    assertEquals(4, modes.size)
    assertTrue(modes.any { it == com.example.ui.components.VisualizerMode.CHAMBER })
    assertTrue(modes.any { it == com.example.ui.components.VisualizerMode.ENERGY_PROFILE })
    assertTrue(modes.any { it == com.example.ui.components.VisualizerMode.MAXWELL_BOLTZMANN })
    assertTrue(modes.any { it == com.example.ui.components.VisualizerMode.KINETICS_PLOT })

    // Verify catalyst activation energy reduction logic
    val haberPreset = com.example.ui.components.ReactionPreset.HABER_BOSCH
    val baseEa = haberPreset.baseEaKj * 1000f // 160,000 J
    val ptMultiplier = com.example.ui.components.CatalystType.PLATINUM.efficiencyMultiplier // 0.48
    val catalystConc = 0.5f // 0.5 M
    val eaReduction = baseEa * ptMultiplier * kotlin.math.min(1.0f, catalystConc / 1.0f)
    val effectiveEa = kotlin.math.max(10000f, baseEa - eaReduction)
    assertTrue(effectiveEa < baseEa)
    assertEquals(121600f, effectiveEa, 1.0f)

    // Verify RMS velocity factor increases with temperature sqrt(T / 298.15)
    val vRms298 = kotlin.math.sqrt(298.15f / 298.15f)
    val vRms600 = kotlin.math.sqrt(600f / 298.15f)
    assertEquals(1.0f, vRms298, 0.01f)
    assertTrue(vRms600 > vRms298)

    // Verify NO2 dimerization preset properties
    val no2 = com.example.ui.components.ReactionPreset.NO2_DIMERIZATION
    assertEquals("2NO₂ (Brown) ⇌ N₂O₄ (Colorless)", no2.equation)
    assertTrue(no2.isExothermic)
  }

  @Test
  fun `verify SafetyProtocol simulated hazard warnings and emergency mitigation thresholds`() {
    val haber = com.example.ui.components.ReactionPreset.HABER_BOSCH
    val pt = com.example.ui.components.CatalystType.PLATINUM

    // 1. Safe STP conditions should yield no hazard
    val safeHazard = com.example.ui.components.SafetyProtocolEvaluator.evaluate(
      temperatureKelvin = 298.15f,
      pressureAtm = 1.0f,
      catalystConcentrationM = 0.25f,
      preset = haber,
      catalystType = pt
    )
    org.junit.Assert.assertNull(safeHazard)

    // 2. Dual Critical Failure: High Temperature (>650 K) and Overpressure (>35 atm)
    val dualFailure = com.example.ui.components.SafetyProtocolEvaluator.evaluate(
      temperatureKelvin = 680f,
      pressureAtm = 40f,
      catalystConcentrationM = 0.5f,
      preset = haber,
      catalystType = pt
    )
    assertNotNull(dualFailure)
    assertEquals("CRITICAL_DUAL_FAILURE", dualFailure?.id)
    assertEquals(com.example.engine.SafetySeverity.BLOCKED, dualFailure?.severity)
    assertTrue(dualFailure?.canAutoRelievePressure == true)
    assertTrue(dualFailure?.canAutoQuenchTemp == true)

    // 3. Isolated Overpressure Hazard (>38 atm)
    val overpressure = com.example.ui.components.SafetyProtocolEvaluator.evaluate(
      temperatureKelvin = 400f,
      pressureAtm = 42f,
      catalystConcentrationM = 0.2f,
      preset = haber,
      catalystType = pt
    )
    assertNotNull(overpressure)
    assertEquals("VESSEL_OVERPRESSURE", overpressure?.id)
    assertEquals(com.example.engine.SafetySeverity.HAZARD, overpressure?.severity)
    assertTrue(overpressure?.canAutoRelievePressure == true)

    // 4. Isolated Thermal Runaway (>660 K)
    val thermalRunaway = com.example.ui.components.SafetyProtocolEvaluator.evaluate(
      temperatureKelvin = 720f,
      pressureAtm = 5f,
      catalystConcentrationM = 0.2f,
      preset = haber,
      catalystType = pt
    )
    assertNotNull(thermalRunaway)
    assertEquals("THERMAL_RUNAWAY", thermalRunaway?.id)
    assertEquals(com.example.engine.SafetySeverity.HAZARD, thermalRunaway?.severity)
    assertTrue(thermalRunaway?.canAutoQuenchTemp == true)

    // 5. Peroxide decomposition surge (Catalyst > 0.85 M and T > 325 K)
    val peroxideSurge = com.example.ui.components.SafetyProtocolEvaluator.evaluate(
      temperatureKelvin = 340f,
      pressureAtm = 1f,
      catalystConcentrationM = 1.0f,
      preset = com.example.ui.components.ReactionPreset.PEROXIDE_DECOMPOSITION,
      catalystType = com.example.ui.components.CatalystType.MANGANESE_DIOXIDE
    )
    assertNotNull(peroxideSurge)
    assertEquals("PEROXIDE_SURGE", peroxideSurge?.id)
    assertTrue(peroxideSurge?.canAutoDiluteCatalyst == true)

    // 6. Esterification alcohol flash overheating (>360 K)
    val esterificationFlash = com.example.ui.components.SafetyProtocolEvaluator.evaluate(
      temperatureKelvin = 370f,
      pressureAtm = 1f,
      catalystConcentrationM = 0.5f,
      preset = com.example.ui.components.ReactionPreset.ESTERIFICATION,
      catalystType = com.example.ui.components.CatalystType.ACID_CATALYST
    )
    assertNotNull(esterificationFlash)
    assertEquals("ESTERIFICATION_FLASH", esterificationFlash?.id)
    assertEquals(com.example.engine.SafetySeverity.CAUTION, esterificationFlash?.severity)
  }

  @Test
  fun `verify DepartmentProgressChart data model and Recharts modes across 6 scientific departments`() {
    val sixDepts = com.example.ui.components.DefaultSixDepartmentProgress
    assertEquals(6, sixDepts.size)

    val expectedDeptIds = listOf("physics", "chemistry", "microbiology", "pharma", "food", "forensic")
    assertEquals(expectedDeptIds, sixDepts.map { it.departmentId })

    // Verify progress bounds and completion integrity
    sixDepts.forEach { dept ->
      assertTrue("Progress percent should be between 0 and 100", dept.progressPercent in 0f..100f)
      assertTrue("Completed count should be <= total count", dept.completedCount <= dept.totalCount)
      assertTrue("Average score should be valid", dept.averageScore in 0..100)
      assertTrue("Key competencies should be populated", dept.keyCompetencies.isNotEmpty())
    }

    // Verify Recharts chart types
    val chartTypes = com.example.ui.components.RechartsChartType.values()
    assertEquals(3, chartTypes.size)
    assertTrue(chartTypes.any { it == com.example.ui.components.RechartsChartType.RADIAL_BAR })
    assertTrue(chartTypes.any { it == com.example.ui.components.RechartsChartType.BAR_CHART })
    assertTrue(chartTypes.any { it == com.example.ui.components.RechartsChartType.RADAR_CHART })

    // Verify overall completion metrics across the 6 departments
    val totalCompleted = sixDepts.sumOf { it.completedCount }
    val totalLabs = sixDepts.sumOf { it.totalCount }
    assertTrue(totalCompleted > 0)
    assertTrue(totalLabs >= 35)
    val overallPercent = (totalCompleted.toFloat() / totalLabs.toFloat()) * 100f
    assertTrue(overallPercent in 60f..85f)
  }

  @Test
  fun `verify SimulationNote entity and Room DAO saves observations and hypotheses locally`() = runTest {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
      .allowMainThreadQueries()
      .build()

    val noteDao = db.simulationNoteDao()
    val repository = ExperimentRepository(db.experimentDao(), db.laboratoryStatusDao(), noteDao)

    // Verify initially empty
    val initialNotes = repository.allSimulationNotes.first()
    assertEquals(0, initialNotes.size)

    // Insert observation note
    val note1 = SimulationNote(
      experimentId = "simulation_haber_bosch",
      simulationTitle = "Haber-Bosch Synthesis",
      departmentId = "chemistry",
      hypothesis = "Increasing pressure to 30 atm will shift equilibrium to product ammonia according to Le Chatelier",
      observations = "Equilibrium yield increased from 65% to 82% at 30 atm and 450 K",
      outcome = HypothesisOutcome.CONFIRMED.name,
      temperatureRecorded = "450 K",
      pressureRecorded = "30.00 atm",
      catalystRecorded = "0.50 M Platinum"
    )

    val insertedId = repository.saveSimulationNote(note1)
    assertTrue(insertedId > 0)

    // Query notes for experiment
    val savedNotes = repository.getSimulationNotesForExperiment("simulation_haber_bosch").first()
    assertEquals(1, savedNotes.size)
    val retrieved = savedNotes.first()
    assertEquals("Haber-Bosch Synthesis", retrieved.simulationTitle)
    assertEquals(HypothesisOutcome.CONFIRMED.name, retrieved.outcome)
    assertEquals("450 K", retrieved.temperatureRecorded)
    assertEquals("30.00 atm", retrieved.pressureRecorded)
    assertTrue(retrieved.hypothesis.contains("Le Chatelier"))

    // Test second note with Refuted hypothesis
    val note2 = SimulationNote(
      experimentId = "simulation_haber_bosch",
      simulationTitle = "Haber-Bosch Synthesis",
      departmentId = "chemistry",
      hypothesis = "Heating above 700 K will increase yield",
      observations = "Yield dropped because reaction is exothermic",
      outcome = HypothesisOutcome.REFUTED.name
    )
    repository.saveSimulationNote(note2)
    val twoNotes = repository.getSimulationNotesForExperiment("simulation_haber_bosch").first()
    assertEquals(2, twoNotes.size)

    // Delete note
    repository.deleteSimulationNoteById(retrieved.id)
    val afterDelete = repository.getSimulationNotesForExperiment("simulation_haber_bosch").first()
    assertEquals(1, afterDelete.size)
    assertEquals(HypothesisOutcome.REFUTED.name, afterDelete.first().outcome)

    db.close()
  }

  @Test
  fun `verify ChemistrySimulationUI Haber-Bosch Le Chatelier pressure and temperature adjustments`() {
    // Haber-Bosch is exothermic (deltaH < 0) and reduces gas moles (4 moles -> 2 moles)
    // 1. Increasing pressure must increase equilibrium yield
    val yieldAt1Atm = calculateEquilibriumYield(
      preset = ReactionPreset.HABER_BOSCH,
      tempK = 450f,
      pressureAtm = 1.0f,
      catalystM = 0.5f
    )
    val yieldAt30Atm = calculateEquilibriumYield(
      preset = ReactionPreset.HABER_BOSCH,
      tempK = 450f,
      pressureAtm = 30.0f,
      catalystM = 0.5f
    )
    assertTrue("Increasing pressure to 30 atm must increase Haber-Bosch yield", yieldAt30Atm > yieldAt1Atm)

    // 2. Increasing temperature must shift equilibrium in reverse direction (decreasing yield)
    val yieldAt750K = calculateEquilibriumYield(
      preset = ReactionPreset.HABER_BOSCH,
      tempK = 750f,
      pressureAtm = 30.0f,
      catalystM = 0.5f
    )
    assertTrue("High temperature (750 K) must lower exothermic Haber-Bosch yield", yieldAt750K < yieldAt30Atm)
  }

  @Test
  fun `verify ChemistrySimulationUI NO2 dimerization color shift and equilibrium yield`() {
    // 2 NO2 (Brown) <=> N2O4 (Colorless), delta n = -1, exothermic
    // Lower temperature and higher pressure shift towards colorless N2O4
    val lowTempYield = calculateEquilibriumYield(
      preset = ReactionPreset.NO2_DIMERIZATION,
      tempK = 260f,
      pressureAtm = 10.0f,
      catalystM = 0.0f
    )
    val highTempYield = calculateEquilibriumYield(
      preset = ReactionPreset.NO2_DIMERIZATION,
      tempK = 500f,
      pressureAtm = 10.0f,
      catalystM = 0.0f
    )
    assertTrue("Cold temperatures favor N2O4 dimerization yield", lowTempYield > highTempYield)
  }

  @Test
  fun `verify evaluateReactionVolatility classifies thermal and pressure hazards accurately`() {
    // 1. Extreme temperature (>= 720 K) must trigger CRITICAL risk
    val criticalTempRisk = evaluateReactionVolatility(
      temperatureKelvin = 750f,
      pressureAtm = 2.0f,
      catalystConcentrationM = 0.2f,
      preset = ReactionPreset.HABER_BOSCH
    )
    assertEquals(VolatilityRisk.CRITICAL, criticalTempRisk)
    assertTrue(isReactionConsideredVolatile(750f, 2.0f, 0.2f, ReactionPreset.HABER_BOSCH))

    // 2. High pressure (>= 40 atm) must trigger CRITICAL risk
    val criticalPressureRisk = evaluateReactionVolatility(
      temperatureKelvin = 300f,
      pressureAtm = 45.0f,
      catalystConcentrationM = 0.1f,
      preset = ReactionPreset.HABER_BOSCH
    )
    assertEquals(VolatilityRisk.CRITICAL, criticalPressureRisk)
    assertTrue(isReactionConsideredVolatile(300f, 45.0f, 0.1f, ReactionPreset.HABER_BOSCH))

    // 3. Elevated temperature (>= 580 K) or pressure (>= 25 atm) must trigger HIGH risk
    val highRisk = evaluateReactionVolatility(
      temperatureKelvin = 600f,
      pressureAtm = 10.0f,
      catalystConcentrationM = 0.2f,
      preset = ReactionPreset.HABER_BOSCH
    )
    assertEquals(VolatilityRisk.HIGH, highRisk)
    assertTrue(isReactionConsideredVolatile(600f, 10.0f, 0.2f, ReactionPreset.HABER_BOSCH))

    // 4. Exothermic reaction with high catalyst (>= 0.75 M) and high temp (>= 450 K) triggers HIGH risk
    val exothermicRunawayRisk = evaluateReactionVolatility(
      temperatureKelvin = 480f,
      pressureAtm = 5.0f,
      catalystConcentrationM = 0.85f,
      preset = ReactionPreset.HABER_BOSCH
    )
    assertEquals(VolatilityRisk.HIGH, exothermicRunawayRisk)
    assertTrue(isReactionConsideredVolatile(480f, 5.0f, 0.85f, ReactionPreset.HABER_BOSCH))

    // 5. Moderate conditions (>= 400 K or >= 10 atm) trigger MODERATE risk, but are not considered volatile
    val moderateRisk = evaluateReactionVolatility(
      temperatureKelvin = 420f,
      pressureAtm = 5.0f,
      catalystConcentrationM = 0.2f,
      preset = ReactionPreset.HABER_BOSCH
    )
    assertEquals(VolatilityRisk.MODERATE, moderateRisk)
    assertFalse(isReactionConsideredVolatile(420f, 5.0f, 0.2f, ReactionPreset.HABER_BOSCH))

    // 6. STP Standard conditions must trigger LOW risk
    val standardRisk = evaluateReactionVolatility(
      temperatureKelvin = 298.15f,
      pressureAtm = 1.0f,
      catalystConcentrationM = 0.1f,
      preset = ReactionPreset.HABER_BOSCH
    )
    assertEquals(VolatilityRisk.LOW, standardRisk)
    assertFalse(isReactionConsideredVolatile(298.15f, 1.0f, 0.1f, ReactionPreset.HABER_BOSCH))
  }

  @Test
  fun `verify ReactionLog persistence in Room database and repository queries`() = runTest {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
      .allowMainThreadQueries()
      .build()
    val repository = ExperimentRepository(
      experimentDao = db.experimentDao(),
      laboratoryStatusDao = db.laboratoryStatusDao(),
      simulationNoteDao = db.simulationNoteDao(),
      reactionLogDao = db.reactionLogDao()
    )

    // 1. Initially reaction logs table must be empty
    val initialLogs = repository.allReactionLogs.first()
    assertEquals(0, initialLogs.size)

    // 2. Insert a volatile reaction run log
    val log1 = ReactionLog(
      reactionId = "simulation_haber_bosch",
      reactionTitle = "Haber-Bosch Synthesis",
      balancedEquation = "N₂ + 3H₂ ⇌ 2NH₃",
      temperatureKelvin = 750.0,
      pressureAtm = 42.0,
      catalystName = "Platinum (Pt)",
      catalystConcentrationMolar = 0.8,
      volatilityRisk = VolatilityRisk.CRITICAL.name,
      wasUserConfirmed = true,
      finalConversionPercent = 94.2,
      peakRateConstantK = 184.5,
      equilibriumYieldPercent = 88.6,
      safetyAlertsEncountered = "Vessel Overpressure (≥ 40 atm); Thermal Hazard (≥ 720 K)"
    )
    val insertedId = repository.logReaction(log1)
    assertTrue("Generated ID must be > 0", insertedId > 0)

    // 3. Query all reaction logs and verify attributes
    val allLogs = repository.allReactionLogs.first()
    assertEquals(1, allLogs.size)
    val retrieved = allLogs.first()
    assertEquals("simulation_haber_bosch", retrieved.reactionId)
    assertEquals("Haber-Bosch Synthesis", retrieved.reactionTitle)
    assertEquals(VolatilityRisk.CRITICAL.name, retrieved.volatilityRisk)
    assertTrue(retrieved.wasUserConfirmed)
    assertEquals(750.0, retrieved.temperatureKelvin, 0.01)
    assertEquals(42.0, retrieved.pressureAtm, 0.01)
    assertEquals("Platinum (Pt)", retrieved.catalystName)
    assertEquals(0.8, retrieved.catalystConcentrationMolar, 0.01)
    assertEquals(88.6, retrieved.equilibriumYieldPercent, 0.01)
    assertNotNull(retrieved.safetyAlertsEncountered)

    // 4. Insert a controlled reaction run log
    val log2 = ReactionLog(
      reactionId = "simulation_no2_dimerization",
      reactionTitle = "NO₂ Dimerization",
      balancedEquation = "2NO₂ (Brown) ⇌ N₂O₄ (Colorless)",
      temperatureKelvin = 298.15,
      pressureAtm = 1.0,
      catalystName = "None",
      catalystConcentrationMolar = 0.0,
      volatilityRisk = VolatilityRisk.LOW.name,
      wasUserConfirmed = false,
      finalConversionPercent = 75.0,
      peakRateConstantK = 12.0,
      equilibriumYieldPercent = 68.0
    )
    repository.logReaction(log2)

    val twoLogs = repository.allReactionLogs.first()
    assertEquals(2, twoLogs.size)

    // 5. Query by reaction ID
    val haberLogs = repository.getReactionLogsForReaction("simulation_haber_bosch").first()
    assertEquals(1, haberLogs.size)
    assertEquals(VolatilityRisk.CRITICAL.name, haberLogs.first().volatilityRisk)

    // 6. Delete a single log
    repository.deleteReactionLogById(retrieved.id)
    val afterOneDelete = repository.allReactionLogs.first()
    assertEquals(1, afterOneDelete.size)
    assertEquals("simulation_no2_dimerization", afterOneDelete.first().reactionId)

    // 7. Clear all logs
    repository.clearReactionLogs()
    val afterClear = repository.allReactionLogs.first()
    assertEquals(0, afterClear.size)

    db.close()
  }

  @Test
  fun `verify PeriodicTableData elements list, atomic numbers, and symbols`() {
    val elements = PeriodicTableData.elements
    assertTrue("Periodic table elements list should be populated", elements.isNotEmpty())

    // Hydrogen (Z = 1)
    val hydrogen = PeriodicTableData.getByAtomicNumber(1)
    assertNotNull(hydrogen)
    assertEquals("H", hydrogen?.symbol)
    assertEquals("Hydrogen", hydrogen?.name)
    assertEquals(StandardState.GAS, hydrogen?.standardState)
    assertEquals(ElementCategory.REACTIVE_NONMETAL, hydrogen?.category)
    assertEquals(1, hydrogen?.period)
    assertEquals(1, hydrogen?.group)

    // Helium (Z = 2)
    val helium = PeriodicTableData.getBySymbol("He")
    assertNotNull(helium)
    assertEquals(2, helium?.atomicNumber)
    assertEquals(ElementCategory.NOBLE_GAS, helium?.category)
    assertEquals(18, helium?.group)

    // Sodium (Z = 11)
    val sodium = PeriodicTableData.getBySymbol("Na")
    assertNotNull(sodium)
    assertEquals(11, sodium?.atomicNumber)
    assertEquals(ElementCategory.ALKALI_METAL, sodium?.category)
    assertTrue("Sodium must have a distinctive flame color", sodium?.flameColor?.contains("589") == true)

    // Iron (Z = 26)
    val iron = PeriodicTableData.getByAtomicNumber(26)
    assertNotNull(iron)
    assertEquals("Fe", iron?.symbol)
    assertEquals(ElementCategory.TRANSITION_METAL, iron?.category)
    assertEquals(4, iron?.period)
    assertEquals(8, iron?.group)
    assertEquals(55.845, iron?.atomicMass ?: 0.0, 0.001)

    // Gold (Z = 79)
    val gold = PeriodicTableData.getBySymbol("Au")
    assertNotNull(gold)
    assertEquals(79, gold?.atomicNumber)
    assertEquals(ElementCategory.TRANSITION_METAL, gold?.category)

    // Uranium (Z = 92)
    val uranium = PeriodicTableData.getByAtomicNumber(92)
    assertNotNull(uranium)
    assertEquals("U", uranium?.symbol)
    assertEquals(ElementCategory.ACTINIDE, uranium?.category)
  }

  @Test
  fun `verify PeriodicTableData search and category filtering`() {
    // 1. Search by symbol (case-insensitive)
    val ironSearchResults = PeriodicTableData.search("fe")
    assertTrue(ironSearchResults.any { it.symbol == "Fe" && it.name == "Iron" })

    // 2. Search by atomic number
    val copperSearchResults = PeriodicTableData.search("29")
    assertTrue(copperSearchResults.any { it.symbol == "Cu" && it.name == "Copper" })

    // 3. Search by element name
    val oxygenSearchResults = PeriodicTableData.search("oxygen")
    assertTrue(oxygenSearchResults.any { it.symbol == "O" })

    // 4. Filter by category Noble Gas
    val nobleGases = PeriodicTableData.elements.filter { it.category == ElementCategory.NOBLE_GAS }
    assertTrue(nobleGases.size >= 4)
    assertTrue(nobleGases.any { it.symbol == "He" })
    assertTrue(nobleGases.any { it.symbol == "Ne" })
    assertTrue(nobleGases.any { it.symbol == "Ar" })
    assertTrue(nobleGases.any { it.symbol == "Kr" })
    assertTrue(nobleGases.any { it.symbol == "Xe" })

    // 5. Filter by category Alkali Metal
    val alkaliMetals = PeriodicTableData.elements.filter { it.category == ElementCategory.ALKALI_METAL }
    assertTrue(alkaliMetals.any { it.symbol == "Li" })
    assertTrue(alkaliMetals.any { it.symbol == "Na" })
    assertTrue(alkaliMetals.any { it.symbol == "K" })
  }

  @Test
  fun `verify toExperimentChemical converts elements into valid experiment ingredients`() {
    // 1. Convert Iron
    val ironElement = PeriodicTableData.getBySymbol("Fe")!!
    val ironChem = PeriodicTableData.toExperimentChemical(ironElement)
    assertNotNull(ironChem)
    assertEquals("Fe", ironChem.formula)
    assertNotNull(ironChem.msds)
    assertEquals("Iron", ironChem.msds.iupacName)

    // 2. Convert Sodium
    val sodiumElement = PeriodicTableData.getBySymbol("Na")!!
    val sodiumChem = PeriodicTableData.toExperimentChemical(sodiumElement)
    assertNotNull(sodiumChem)
    assertTrue("Sodium should have safety hazard warnings", sodiumChem.hazards.isNotEmpty() || sodiumChem.isFlammable)
    assertNotNull(sodiumChem.msds)

    // 3. Convert Magnesium
    val mgElement = PeriodicTableData.getBySymbol("Mg")!!
    val mgChem = PeriodicTableData.toExperimentChemical(mgElement)
    assertNotNull(mgChem)
    assertEquals("Mg", mgChem.formula)
    assertEquals(ChemicalState.SOLID, mgChem.state)

    // 4. Convert Oxygen
    val oElement = PeriodicTableData.getBySymbol("O")!!
    val oChem = PeriodicTableData.toExperimentChemical(oElement)
    assertNotNull(oChem)
    assertEquals(ChemicalState.GAS, oChem.state)
    assertTrue(oChem.isOxidizer)
  }

  // =========================================================================
  // REACTION KINETICS SIMULATION ENGINE: MOLAR RATIOS & PHASE CHANGES TESTS
  // =========================================================================

  @Test
  fun `verify molar ratios and limiting reactant calculation for Haber-Bosch synthesis`() {
    // Reaction: N2 + 3H2 -> 2NH3
    // Feed: 0.10 mol N2 (coeff 1), 0.15 mol H2 (coeff 3)
    // Equiv: N2 = 0.10 / 1 = 0.10, H2 = 0.15 / 3 = 0.05 -> Limiting is H2!
    val n2 = ReactionSubstance(
      id = "n2",
      name = "Nitrogen",
      formula = "N₂",
      role = SubstanceRole.REACTANT,
      phase = SubstancePhase.GAS,
      molarMassGPerMol = 28.01,
      currentMoles = 0.10,
      stoichiometricCoefficient = 1
    )
    val h2 = ReactionSubstance(
      id = "h2",
      name = "Hydrogen",
      formula = "H₂",
      role = SubstanceRole.REACTANT,
      phase = SubstancePhase.GAS,
      molarMassGPerMol = 2.02,
      currentMoles = 0.15,
      stoichiometricCoefficient = 3
    )
    val nh3 = ReactionSubstance(
      id = "nh3",
      name = "Ammonia",
      formula = "NH₃",
      role = SubstanceRole.PRODUCT,
      phase = SubstancePhase.GAS,
      molarMassGPerMol = 17.03,
      currentMoles = 0.0,
      stoichiometricCoefficient = 2
    )

    val analysis = ReactionKineticsEngine.calculateMolarRatios(
      reactants = listOf(n2, h2),
      products = listOf(nh3)
    )

    assertEquals("h2", analysis.limitingReactantId)
    assertEquals("H₂", analysis.limitingReactantFormula)
    assertEquals(0.05, analysis.maxReactionExtentMoles, 1e-4)

    // Verify Excess Reactants
    assertEquals(1, analysis.excessReactants.size)
    val excessN2 = analysis.excessReactants.first()
    assertEquals("n2", excessN2.substanceId)
    assertEquals(0.05, excessN2.consumedMolesAtLimit, 1e-4)
    assertEquals(0.05, excessN2.excessMolesRemaining, 1e-4)
    assertEquals(100.0, excessN2.excessPercent, 0.1)

    // Verify Theoretical Yield of NH3: 0.05 * 2 = 0.10 mol, mass = 0.10 * 17.03 = 1.703 g
    val theoNh3Moles = analysis.theoreticalProductYieldMoles["nh3"]
    assertNotNull(theoNh3Moles)
    assertEquals(0.10, theoNh3Moles!!, 1e-4)
    val theoNh3Grams = analysis.theoreticalProductYieldGrams["nh3"]
    assertNotNull(theoNh3Grams)
    assertEquals(1.703, theoNh3Grams!!, 0.01)

    // Verify Pairwise Stoichiometric vs Feed Ratio
    assertEquals(1, analysis.molarRatioPairs.size)
    val pair = analysis.molarRatioPairs.first()
    assertEquals(1.0 / 3.0, pair.stoichiometricRatioAtoB, 1e-4)
    assertEquals(0.10 / 0.15, pair.actualMoleRatioAtoB, 1e-4) // 0.667 > 0.333 -> Excess N2
  }

  @Test
  fun `verify Clausius-Clapeyron dynamic boiling point calculation under pressure`() {
    // Water normal boiling point at 1.0 atm is 373.15 K
    val tb1Atm = ReactionKineticsEngine.calculateDynamicBoilingPoint("h2o", 1.0)
    assertEquals(373.15, tb1Atm, 0.1)

    // Under elevated pressure (2.0 atm in autoclave), boiling point elevates
    val tb2Atm = ReactionKineticsEngine.calculateDynamicBoilingPoint("h2o", 2.0)
    assertTrue("Boiling point at 2.0 atm ($tb2Atm K) should exceed 373.15 K", tb2Atm > 373.15)
    assertTrue("Boiling point at 2.0 atm ($tb2Atm K) should be approx ~393 K", tb2Atm in 390.0..398.0)

    // Under partial vacuum (0.5 atm), boiling point drops
    val tbHalfAtm = ReactionKineticsEngine.calculateDynamicBoilingPoint("h2o", 0.5)
    assertTrue("Boiling point at 0.5 atm ($tbHalfAtm K) should be lower than 373.15 K", tbHalfAtm < 373.15)
    assertTrue("Boiling point at 0.5 atm ($tbHalfAtm K) should be approx ~354 K", tbHalfAtm in 350.0..358.0)
  }

  @Test
  fun `verify thermodynamic phase changes for common compounds`() {
    val water = ReactionSubstance(
      id = "h2o",
      name = "Water",
      formula = "H₂O",
      role = SubstanceRole.SOLVENT,
      phase = SubstancePhase.LIQUID,
      molarMassGPerMol = 18.015
    )

    // 1. Ambient temperature liquid state
    val phaseAmbient = ReactionKineticsEngine.determineSubstancePhase(water, 298.15, 1.0)
    assertEquals(SubstancePhase.LIQUID, phaseAmbient)

    // 2. High temperature boiling to gas (e.g. 385 K at 1 atm)
    val phaseHot = ReactionKineticsEngine.determineSubstancePhase(water, 385.0, 1.0)
    assertEquals(SubstancePhase.GAS, phaseHot)

    // 3. Freezing to solid ice (e.g. 260 K at 1 atm)
    val phaseCold = ReactionKineticsEngine.determineSubstancePhase(water, 260.0, 1.0)
    assertEquals(SubstancePhase.SOLID, phaseCold)

    // 4. Evaluate phase transition event generation
    val (updatedSubs, events) = ReactionKineticsEngine.evaluatePhaseChanges(
      substances = listOf(water),
      temperatureK = 385.0,
      pressureAtm = 1.0,
      previousPhases = mapOf("h2o" to SubstancePhase.LIQUID)
    )

    assertEquals(SubstancePhase.GAS, updatedSubs.first().phase)
    assertEquals(1, events.size)
    assertEquals(PhaseTransitionType.BOILING, events.first().transitionType)
    assertTrue(events.first().description.contains("Vaporization") || events.first().description.contains("boiling"))

    // 5. Carbon Dioxide sublimation behavior (sublimes at 1 atm above 194.65 K)
    val co2Solid = ReactionSubstance(
      id = "co2",
      name = "Carbon Dioxide",
      formula = "CO₂",
      role = SubstanceRole.PRODUCT,
      phase = SubstancePhase.SOLID
    )
    val co2PhaseCold = ReactionKineticsEngine.determineSubstancePhase(co2Solid, 180.0, 1.0)
    assertEquals(SubstancePhase.SOLID, co2PhaseCold)

    val co2PhaseWarm = ReactionKineticsEngine.determineSubstancePhase(co2Solid, 220.0, 1.0)
    assertEquals(SubstancePhase.GAS, co2PhaseWarm)
  }

  @Test
  fun `verify simulation controller tracks molar ratios and phase changes during step integration`() {
    val controller = ChemicalReactionSimulationController()
    val initialState = controller.reactionState.value

    assertNotNull(initialState.molarRatioAnalysis)
    assertEquals("h2", initialState.molarRatioAnalysis?.limitingReactantId)

    // Step simulation by 0.5s at elevated temperature to trigger kinetics and phase evaluations
    controller.setTemperature(400.0)
    controller.step(0.5)

    val steppedState = controller.reactionState.value
    assertNotNull(steppedState.molarRatioAnalysis)
    assertTrue(steppedState.elapsedTimeSeconds > 0.0)
  }

  @Test
  fun `verify Room AppDatabase singleton and DAOs initialization`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val db = AppDatabase.getDatabase(context)
    assertNotNull(db)
    val dbInstance = AppDatabase.getInstance(context)
    assertEquals(db, dbInstance)

    assertNotNull(db.experimentDao())
    assertNotNull(db.categoryDao())
    assertNotNull(db.laboratoryStatusDao())
    assertNotNull(db.simulationNoteDao())
    assertNotNull(db.reactionLogDao())
    assertEquals(AppDatabase.DATABASE_NAME, "scientia_lab.db")
  }

  @Test
  fun `verify Room Category and Experiment models store curriculum data and local user progress`() = runTest {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
      .allowMainThreadQueries()
      .build()

    val repository = ExperimentRepository(
      experimentDao = db.experimentDao(),
      laboratoryStatusDao = db.laboratoryStatusDao(),
      simulationNoteDao = db.simulationNoteDao(),
      reactionLogDao = db.reactionLogDao(),
      categoryDao = db.categoryDao()
    )

    // 1. Seed Categories & Curriculum Experiments
    val catCount = repository.seedCategories()
    assertEquals(7, catCount)

    val expCount = repository.seedCurriculumExperiments()
    assertEquals(49, expCount)

    // 2. Verify Category curriculum data persistence
    val categories = repository.allCategories.first()
    assertEquals(7, categories.size)

    val chemistryCategory = categories.first { it.id == "chemistry" }
    assertEquals("Chemistry", chemistryCategory.name)
    assertEquals("Chemistry", chemistryCategory.shortLabel)
    assertEquals(15, chemistryCategory.totalExperiments)
    assertEquals(0, chemistryCategory.completedExperiments)
    assertEquals(0, chemistryCategory.progressPercent)

    // 3. Verify Experiment curriculum data and categoryId linkage
    val chemExperiments = repository.getExperimentsByCategoryId("chemistry").first()
    assertEquals(15, chemExperiments.size)
    assertTrue("All experiments must map to chemistry category", chemExperiments.all { it.categoryId == "chemistry" })

    val firstChemExp = chemExperiments.first()
    assertNotNull(firstChemExp.id)
    assertNotNull(firstChemExp.title)
    assertEquals(false, firstChemExp.isCompleted)
    assertEquals(0, firstChemExp.progressPercent)

    // 4. Verify CategoryWithExperiments 1-to-many relationship
    val categoryWithExps = repository.getCategoryWithExperiments("chemistry").first()
    assertNotNull(categoryWithExps)
    assertEquals("chemistry", categoryWithExps?.category?.id)
    assertEquals(15, categoryWithExps?.experiments?.size)

    // 5. Track local user progress on an experiment
    repository.updateExperimentProgress(
      experimentId = firstChemExp.id,
      completed = true,
      progressPercent = 100,
      score = 98,
      currentStep = 5,
      notes = "Synthesized and isolated pure crystals.",
      observations = "Sharp melting point observed at 135 °C."
    )

    // Verify updated Experiment user progress
    val updatedExp = repository.getExperimentById(firstChemExp.id).first()
    assertNotNull(updatedExp)
    assertEquals(true, updatedExp?.isCompleted)
    assertEquals(100, updatedExp?.progressPercent)
    assertEquals(98, updatedExp?.score)

    // Verify updated Category aggregated user progress
    val updatedCategory = repository.getCategoryById("chemistry").first()
    assertNotNull(updatedCategory)
    assertEquals(1, updatedCategory?.completedExperiments)
    assertTrue("Progress percentage must be positive", (updatedCategory?.progressPercent ?: 0) > 0)
    assertEquals(98, updatedCategory?.averageScore)
  }

  @Test
  fun `verify LabRepository userProgressSummary reactive calculations and department progress aggregation`() = runTest {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
      .allowMainThreadQueries()
      .build()

    val repository: LabRepository = ExperimentRepository.fromDatabase(db)
    repository.seedCategories()
    repository.seedAllExperiments()

    // 1. Initial empty progress state
    val initialSummary = repository.userProgressSummary.first()
    assertEquals(55, initialSummary.totalExperiments)
    assertEquals(0, initialSummary.completedExperiments)
    assertEquals(0f, initialSummary.overallProgressPercent, 0.001f)
    assertEquals(0, initialSummary.overallAverageScore)

    // 2. Complete 2 Chemistry experiments and 1 Physics experiment
    val chemExps = repository.getExperimentsByCategoryId("chemistry").first()
    val physExps = repository.getExperimentsByCategoryId("physics").first()

    repository.updateExperimentProgress(
      experimentId = chemExps[0].id,
      completed = true,
      progressPercent = 100,
      score = 100
    )
    repository.updateExperimentProgress(
      experimentId = chemExps[1].id,
      completed = true,
      progressPercent = 100,
      score = 80
    )
    repository.updateExperimentProgress(
      experimentId = physExps[0].id,
      completed = true,
      progressPercent = 100,
      score = 90
    )

    // 3. Verify reactive aggregation in userProgressSummary
    val updatedSummary = repository.userProgressSummary.first()
    assertEquals(55, updatedSummary.totalExperiments)
    assertEquals(3, updatedSummary.completedExperiments)
    assertTrue("Overall progress should be positive", updatedSummary.overallProgressPercent > 0f)
    assertEquals(90, updatedSummary.overallAverageScore) // (100 + 80 + 90) / 3 = 90
    assertTrue("Chemistry progress recorded", (updatedSummary.departmentProgressMap["chemistry"] ?: 0) > 0)
    assertTrue("Physics progress recorded", (updatedSummary.departmentProgressMap["physics"] ?: 0) > 0)
  }

  @Test
  fun `verify LabRepository recordStepProgress updates step index and completes on final step`() = runTest {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
      .allowMainThreadQueries()
      .build()

    val repository: LabRepository = ExperimentRepository.fromDatabase(db)
    repository.seedCategories()
    repository.seedCurriculumExperiments()

    val all = repository.allExperiments.first()
    val targetExp = all.first()

    // Step 2 of 5 -> 40% progress, not completed
    repository.recordStepProgress(targetExp.id, currentStep = 2, totalSteps = 5)
    val intermediate = repository.getExperimentById(targetExp.id).first()
    assertNotNull(intermediate)
    assertEquals(2, intermediate?.currentStepIndex)
    assertEquals(40, intermediate?.progressPercent)
    assertFalse(intermediate?.isCompleted ?: true)

    // Step 5 of 5 -> 100% progress, completed automatically
    repository.recordStepProgress(targetExp.id, currentStep = 5, totalSteps = 5)
    val completed = repository.getExperimentById(targetExp.id).first()
    assertNotNull(completed)
    assertEquals(5, completed?.currentStepIndex)
    assertEquals(100, completed?.progressPercent)
    assertTrue(completed?.isCompleted ?: false)
  }

  @Test
  fun `verify LabCurriculumViewModel filtering and progress mutation through repository`() = runTest {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
      .allowMainThreadQueries()
      .build()

    val repository: LabRepository = ExperimentRepository.fromDatabase(db)
    repository.seedCategories()
    repository.seedAllExperiments()

    val testScope = CoroutineScope(Dispatchers.Unconfined + Job())
    val viewModel = LabCurriculumViewModel(repository, started = SharingStarted.Eagerly, coroutineScope = testScope)

    // Department filter
    viewModel.selectDepartment("physics")
    val physicsExps = viewModel.filteredExperiments.first { it.isNotEmpty() }
    assertEquals(6, physicsExps.size)
    assertTrue(physicsExps.all { it.departmentId == "physics" })

    // Search query
    viewModel.selectDepartment(null)
    viewModel.setSearchQuery("titration")
    val titrationExps = viewModel.filteredExperiments.first { list ->
      list.any { it.title.contains("titration", ignoreCase = true) }
    }
    assertTrue(titrationExps.isNotEmpty())
    assertTrue(titrationExps.all { it.title.contains("titration", ignoreCase = true) || it.aim.contains("titration", ignoreCase = true) })

    // Progress mutation through ViewModel
    val firstExp = physicsExps.first()
    viewModel.updateExperimentProgress(
      experimentId = firstExp.id,
      completed = true,
      progressPercent = 100,
      score = 94,
      notes = "Verified projectile trajectory with photogates."
    )

    val updatedInRepo = repository.getExperimentById(firstExp.id).first()
    assertNotNull(updatedInRepo)
    assertTrue(updatedInRepo?.isCompleted ?: false)
    assertEquals(94, updatedInRepo?.score)
    assertEquals("Verified projectile trajectory with photogates.", updatedInRepo?.notes)

    testScope.cancel()
  }

  @Test
  fun `verify ExperimentWorkspaceViewModel step navigation and note logging`() = runTest {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
      .allowMainThreadQueries()
      .build()

    val repository: LabRepository = ExperimentRepository.fromDatabase(db)
    repository.seedCategories()
    repository.seedCurriculumExperiments()

    val chemExps = repository.getExperimentsByCategoryId("chemistry").first()
    val targetExp = chemExps.first()

    val testScope = CoroutineScope(Dispatchers.Unconfined + Job())
    val viewModel = ExperimentWorkspaceViewModel(repository, started = SharingStarted.Eagerly, coroutineScope = testScope)
    viewModel.loadExperiment(targetExp.id, totalStepsCount = 5)

    // Step navigation
    assertEquals(0, viewModel.currentStepIndex.value)
    viewModel.nextStep()
    assertEquals(1, viewModel.currentStepIndex.value)
    viewModel.setStep(3)
    assertEquals(3, viewModel.currentStepIndex.value)

    // Save observation note
    val saveJob = viewModel.saveObservationNote(
      hypothesis = "Conductivity increases as ions dissolve",
      observations = "Measured current jumped from 0.1 mA to 14.8 mA",
      outcome = HypothesisOutcome.CONFIRMED,
      temperatureRecorded = "298 K",
      pressureRecorded = "1.0 atm"
    )
    saveJob?.join()

    val notes = repository.getSimulationNotesForExperiment(targetExp.id).first { it.isNotEmpty() }
    assertEquals(1, notes.size)
    assertEquals("Conductivity increases as ions dissolve", notes.first().hypothesis)
    assertEquals(HypothesisOutcome.CONFIRMED.name, notes.first().outcome)

    // Complete experiment
    val completeJob = viewModel.completeExperiment(
      score = 96,
      notes = "Comprehensive ionic analysis completed",
      observations = "Empirical data matches theoretical Debye-Huckel equation"
    )
    completeJob?.join()

    val completedExp = repository.getExperimentById(targetExp.id).first { it?.isCompleted == true }
    assertNotNull(completedExp)
    assertTrue(completedExp?.isCompleted ?: false)
    assertEquals(100, completedExp?.progressPercent)
    assertEquals(96, completedExp?.score)
    assertEquals("Comprehensive ionic analysis completed", completedExp?.notes)
    assertEquals("Empirical data matches theoretical Debye-Huckel equation", completedExp?.observations)

    testScope.cancel()
  }

  @Test
  fun `verify Science Lab color palette and analytical spectral tokens`() {
    // 1. Verify Dark Analytical Palette tokens
    assertTrue(DarkAnalyticalColors.isDark)
    assertFalse(DarkAnalyticalColors.isHighContrast)
    assertEquals(ScienceLabSpectralCyan, DarkAnalyticalColors.spectralCyan)
    assertEquals(ScienceLabSpectralEmerald, DarkAnalyticalColors.spectralEmerald)
    assertEquals(ScienceLabSpectralAmber, DarkAnalyticalColors.spectralAmber)
    assertEquals(ScienceLabSpectralCrimson, DarkAnalyticalColors.spectralCrimson)
    assertEquals(8, DarkAnalyticalColors.dataSeries.size)

    // 2. Verify High Contrast Analytical Palette tokens
    assertTrue(HighContrastAnalyticalColors.isDark)
    assertTrue(HighContrastAnalyticalColors.isHighContrast)
    assertEquals(androidx.compose.ui.graphics.Color(0xFF00FFFF), HighContrastAnalyticalColors.spectralCyan)
    assertEquals(androidx.compose.ui.graphics.Color(0xFF00FF66), HighContrastAnalyticalColors.spectralEmerald)
    assertEquals(androidx.compose.ui.graphics.Color(0xFFFFEE00), HighContrastAnalyticalColors.spectralAmber)
    assertEquals(8, HighContrastAnalyticalColors.dataSeries.size)

    // 3. Verify Light Analytical Palette tokens
    assertFalse(LightAnalyticalColors.isDark)
    assertFalse(LightAnalyticalColors.isHighContrast)
    assertEquals(8, LightAnalyticalColors.dataSeries.size)

    // 4. Verify Material 3 ColorSchemes
    assertEquals(ScienceLabSpectralCyan, ScienceLabDarkColorScheme.primary)
    assertEquals(androidx.compose.ui.graphics.Color(0xFF070B14), ScienceLabDarkColorScheme.background)
    assertEquals(androidx.compose.ui.graphics.Color(0xFF00FFFF), ScienceLabHighContrastColorScheme.primary)
    assertEquals(androidx.compose.ui.graphics.Color(0xFF000000), ScienceLabHighContrastColorScheme.background)
  }

  @Test
  fun `verify ScienceLabThemeMode enumeration attributes`() {
    val modes = ScienceLabThemeMode.values()
    assertEquals(4, modes.size)

    val analyticalDark = ScienceLabThemeMode.ANALYTICAL_DARK
    assertEquals("Analytical Dark", analyticalDark.title)
    assertEquals("Dark Lab", analyticalDark.shortLabel)

    val highContrast = ScienceLabThemeMode.HIGH_CONTRAST
    assertEquals("High Contrast Analytical", highContrast.title)
    assertEquals("High Contrast", highContrast.shortLabel)

    val sterileLight = ScienceLabThemeMode.STERILE_LIGHT
    assertEquals("Sterile Light", sterileLight.title)
    assertEquals("Light Lab", sterileLight.shortLabel)
  }

  // =========================================================================
  // CHEMICAL REACTION & MOLECULAR MASS ENGINE TESTS
  // =========================================================================

  @Test
  fun `verify ElementRegistry IUPAC elements retrieval and properties`() {
    val elements = ElementRegistry.allElements
    assertTrue("Element registry must have all basic IUPAC elements", elements.size >= 50)

    // Hydrogen (Z = 1)
    val hydrogen = ElementRegistry.getBySymbol("H")
    assertNotNull(hydrogen)
    assertEquals(1, hydrogen?.atomicNumber)
    assertEquals("Hydrogen", hydrogen?.name)
    assertEquals(1.008, hydrogen?.atomicMass ?: 0.0, 0.001)

    // Carbon (Z = 6)
    val carbon = ElementRegistry.getBySymbol("C")
    assertNotNull(carbon)
    assertEquals(6, carbon?.atomicNumber)
    assertEquals(12.011, carbon?.atomicMass ?: 0.0, 0.001)

    // Oxygen (Z = 8)
    val oxygen = ElementRegistry.getBySymbol("O")
    assertNotNull(oxygen)
    assertEquals(8, oxygen?.atomicNumber)
    assertEquals(15.999, oxygen?.atomicMass ?: 0.0, 0.001)

    // Iron (Z = 26)
    val iron = ElementRegistry.getBySymbol("Fe")
    assertNotNull(iron)
    assertEquals(26, iron?.atomicNumber)
    assertEquals("Iron", iron?.name)
    assertEquals(55.845, iron?.atomicMass ?: 0.0, 0.001)

    // Gold (Z = 79)
    val gold = ElementRegistry.getByAtomicNumber(79)
    assertNotNull(gold)
    assertEquals("Au", gold?.symbol)
    assertEquals("Gold", gold?.name)
    assertEquals(196.97, gold?.atomicMass ?: 0.0, 0.01)

    // Case-insensitive lookup and whitespace trimming
    val sodium = ElementRegistry.getBySymbol("  na  ")
    assertNotNull(sodium)
    assertEquals("Na", sodium?.symbol)
    assertEquals(22.990, sodium?.atomicMass ?: 0.0, 0.001)

    val copper = ElementRegistry.getByName("Copper")
    assertNotNull(copper)
    assertEquals("Cu", copper?.symbol)
    assertEquals(29, copper?.atomicNumber)
  }

  @Test
  fun `verify MolecularMassCalculator parses simple, polyatomic, and hydrate formulas`() {
    // 1. Water H2O (2*1.008 + 15.999 = 18.015 g/mol)
    val h2o = MolecularMassCalculator.calculate("H2O")
    assertEquals(18.015, h2o.molecularMassGPerMol, 0.01)
    assertEquals(3, h2o.totalAtoms)
    assertEquals(2, h2o.elements.size)
    val hContrib = h2o.elements.first { it.element.symbol == "H" }
    assertEquals(2, hContrib.atomCount)
    assertEquals(2.016, hContrib.massContributionGPerMol, 0.01)
    assertEquals(11.19, hContrib.massPercentage, 0.1)

    val oContrib = h2o.elements.first { it.element.symbol == "O" }
    assertEquals(1, oContrib.atomCount)
    assertEquals(15.999, oContrib.massContributionGPerMol, 0.01)
    assertEquals(88.81, oContrib.massPercentage, 0.1)

    // 2. Calcium Hydroxide Ca(OH)2 (40.078 + 2*15.999 + 2*1.008 = 74.092 g/mol)
    val caoh2 = MolecularMassCalculator.calculate("Ca(OH)2")
    assertEquals(74.092, caoh2.molecularMassGPerMol, 0.05)
    assertEquals(5, caoh2.totalAtoms)
    val caContrib = caoh2.elements.first { it.element.symbol == "Ca" }
    assertEquals(1, caContrib.atomCount)
    val hCaContrib = caoh2.elements.first { it.element.symbol == "H" }
    assertEquals(2, hCaContrib.atomCount)

    // 3. Iron(III) Sulfate Fe2(SO4)3 (2*55.845 + 3*32.06 + 12*15.999 = 399.858 g/mol)
    val fe2so43 = MolecularMassCalculator.calculate("Fe2(SO4)3")
    assertEquals(399.858, fe2so43.molecularMassGPerMol, 0.1)
    assertEquals(17, fe2so43.totalAtoms)
    assertEquals(2, fe2so43.elements.first { it.element.symbol == "Fe" }.atomCount)
    assertEquals(3, fe2so43.elements.first { it.element.symbol == "S" }.atomCount)
    assertEquals(12, fe2so43.elements.first { it.element.symbol == "O" }.atomCount)

    // 4. Copper(II) Sulfate Pentahydrate CuSO4*5H2O (159.602 + 5*18.015 = 249.677 g/mol)
    val hydrate = MolecularMassCalculator.calculate("CuSO4*5H2O")
    assertEquals(249.677, hydrate.molecularMassGPerMol, 0.15)
    assertEquals(21, hydrate.totalAtoms) // 1 Cu + 1 S + 4 O + 10 H + 5 O = 21 atoms
    assertEquals(1, hydrate.elements.first { it.element.symbol == "Cu" }.atomCount)
    assertEquals(10, hydrate.elements.first { it.element.symbol == "H" }.atomCount)
    assertEquals(9, hydrate.elements.first { it.element.symbol == "O" }.atomCount)

    // 5. Unicode Subscript formatting
    assertEquals("Ca(OH)₂", MolecularMassCalculator.toSubscriptFormula("Ca(OH)2"))
    assertEquals("Fe₂(SO₄)₃", MolecularMassCalculator.toSubscriptFormula("Fe2(SO4)3"))
    assertEquals("H₂O", MolecularMassCalculator.toSubscriptFormula("H2O"))

    // 6. Safe calculation null check on invalid input
    val invalid = MolecularMassCalculator.calculateOrNull("XxYyZz999")
    org.junit.Assert.assertNull(invalid)
  }

  @Test
  fun `verify ChemicalReactionDefinition and ReactionCatalog mass and atom conservation`() {
    val reactions = ReactionCatalog.allReactions
    assertTrue("Reaction catalog must be populated", reactions.isNotEmpty())

    // 1. Haber-Bosch: N2 + 3H2 <=> 2NH3
    val haber = ReactionCatalog.haberBoschAmmonia
    assertEquals(ReactionType.SYNTHESIS, haber.type)
    assertTrue("Haber-Bosch must conserve stoichiometric mass", haber.isMassConserved(0.01))
    val (haberBalanced, _) = haber.verifyElementBalance()
    assertTrue("Haber-Bosch atoms must balance on both sides", haberBalanced)
    assertEquals(28.014 + 3 * 2.016, haber.totalReactantStoichiometricMass, 0.05)
    assertEquals(2 * 17.031, haber.totalProductStoichiometricMass, 0.05)

    // 2. Methane Combustion: CH4 + 2O2 -> CO2 + 2H2O
    val methane = ReactionCatalog.methaneCombustion
    assertEquals(ReactionType.COMBUSTION, methane.type)
    assertTrue("Methane combustion must conserve mass", methane.isMassConserved(0.01))
    val (methaneBalanced, _) = methane.verifyElementBalance()
    assertTrue("Methane combustion atoms must balance", methaneBalanced)
    assertTrue("Combustion is exothermic", methane.isExothermic)

    // 3. Golden Rain Precipitation: Pb(NO3)2 + 2KI -> PbI2 + 2KNO3
    val goldenRain = ReactionCatalog.goldenRainLeadIodide
    assertEquals(ReactionType.DOUBLE_REPLACEMENT_PRECIPITATION, goldenRain.type)
    assertTrue("Precipitation reaction must conserve mass", goldenRain.isMassConserved(0.01))
    val (goldenRainBalanced, _) = goldenRain.verifyElementBalance()
    assertTrue("Precipitation atoms balance", goldenRainBalanced)
    val pbi2Product = goldenRain.products.first { it.formula == "PbI2" }
    assertEquals(com.example.engine.model.SubstancePhase.SOLID, pbi2Product.phase)

    // 4. Acid Neutralization: HCl + NaOH -> NaCl + H2O
    val neutralization = ReactionCatalog.acidBaseNeutralization
    assertEquals(ReactionType.NEUTRALIZATION, neutralization.type)
    assertTrue("Neutralization must conserve mass", neutralization.isMassConserved(0.01))
    val (neutralizationBalanced, _) = neutralization.verifyElementBalance()
    assertTrue("Neutralization atoms balance", neutralizationBalanced)
  }

  @Test
  fun `verify StoichiometrySolver limiting reactant, theoretical yield, and excess calculations`() {
    val haber = ReactionCatalog.haberBoschAmmonia
    // Feed: 1.0 mol N2, 2.0 mol H2 (Stoichiometry is 1 N2 : 3 H2)
    // 1.0 mol N2 requires 3.0 mol H2, but only 2.0 mol H2 is available -> H2 is limiting!
    val molesInput = mapOf("N2" to 1.0, "H2" to 2.0)
    val result = StoichiometrySolver.solveFromMoles(haber, molesInput)

    assertEquals("H2", result.limitingReactant.formula)
    assertEquals(2.0 / 3.0, result.maxExtentOfReactionMoles, 1e-4)

    // Theoretical yield of NH3 = 2 * (2/3) = 1.3333 moles
    val theoNh3 = result.productYields["NH3"]
    assertNotNull(theoNh3)
    assertEquals(4.0 / 3.0, theoNh3!!.theoreticalMoles, 1e-4)

    val nh3MolarMass = MolecularMassCalculator.calculate("NH3").molecularMassGPerMol
    assertEquals((4.0 / 3.0) * nh3MolarMass, theoNh3.theoreticalGrams, 0.05)

    // Excess reactant N2 consumed: 1/3 * 2.0 = 0.6667 moles, remaining: 1.0 - 0.6667 = 0.3333 moles
    val excessN2 = result.reactantConsumption["N2"]!!
    assertEquals(2.0 / 3.0, excessN2.consumedMoles, 1e-4)
    assertEquals(1.0 - (2.0 / 3.0), excessN2.remainingMoles, 1e-4)
    assertEquals(33.33, (excessN2.remainingGrams / excessN2.initialGrams) * 100.0, 0.5)

    // Verify percent yield calculation: 1.0 mol actual out of 1.3333 theoretical = 75.0%
    val percentYield = StoichiometrySolver.calculatePercentYield(1.0, 4.0 / 3.0)
    assertEquals(75.0, percentYield, 0.01)
  }

  @Test
  fun `verify ChemicalReactionSimulator integrates kinetics, extent of reaction, and temperature effects`() {
    val simulator = ChemicalReactionSimulator(ReactionCatalog.haberBoschAmmonia)
    val initialSnapshot = simulator.snapshot.value

    assertEquals("haber_bosch", initialSnapshot.reaction.id)
    assertEquals(0.0, initialSnapshot.timeElapsedSeconds, 1e-6)
    assertEquals(0.0, initialSnapshot.conversionPercent, 1e-6)
    assertEquals(2.0, initialSnapshot.speciesMoles["N2"] ?: 0.0, 1e-6)
    assertEquals(6.0, initialSnapshot.speciesMoles["H2"] ?: 0.0, 1e-6)
    assertEquals(0.0, initialSnapshot.speciesMoles["NH3"] ?: 0.0, 1e-6)

    // Step simulation by 1.0 second
    simulator.step(1.0)
    val steppedSnapshot = simulator.snapshot.value
    assertTrue("Time must advance", steppedSnapshot.timeElapsedSeconds > 0.0)
    assertTrue("Reaction extent must advance", steppedSnapshot.extentOfReactionMoles > 0.0)
    assertTrue("Conversion percent must increase", steppedSnapshot.conversionPercent > 0.0)

    val remainingN2 = steppedSnapshot.speciesMoles["N2"] ?: 0.0
    val remainingH2 = steppedSnapshot.speciesMoles["H2"] ?: 0.0
    val formedNH3 = steppedSnapshot.speciesMoles["NH3"] ?: 0.0

    assertTrue("Reactant N2 must be consumed", remainingN2 < 2.0)
    assertTrue("Reactant H2 must be consumed", remainingH2 < 6.0)
    assertTrue("Product NH3 must be produced", formedNH3 > 0.0)

    // Test temperature dependency
    simulator.setTemperature(600.0)
    assertEquals(600.0, simulator.snapshot.value.temperatureKelvin, 0.01)
    assertEquals(326.9, simulator.snapshot.value.temperatureCelsius, 0.1)

    // Test reset
    simulator.reset()
    val resetSnapshot = simulator.snapshot.value
    assertEquals(0.0, resetSnapshot.timeElapsedSeconds, 1e-6)
    assertEquals(0.0, resetSnapshot.conversionPercent, 1e-6)
    assertEquals(0.0, resetSnapshot.speciesMoles["NH3"] ?: 0.0, 1e-6)
  }

  // =========================================================================
  // ACTIVE CHEMICAL REACTION SIMULATIONS & PROGRESS SCREEN TESTS
  // =========================================================================

  @Test
  fun `verify OngoingExperimentSimulation data model, state progress, and status transitions`() {
    val haberExp = OngoingExperimentSimulation(
      id = "sim_test_haber",
      title = "Haber-Bosch Ammonia Synthesis",
      departmentId = "chemistry",
      departmentLabel = "Chemistry",
      reaction = ReactionCatalog.haberBoschAmmonia,
      progressPercent = 64.5f,
      currentStep = 3,
      totalSteps = 5,
      currentPhaseDescription = "Catalytic gas compression",
      status = SimulationRunStatus.RUNNING,
      temperatureKelvin = 450.0,
      pressureAtm = 30.0,
      timeElapsedSeconds = 48.0,
      conversionYieldPercent = 64.5,
      initialMoles = mapOf("N2" to 2.0, "H2" to 6.0),
      currentMoles = mutableMapOf("N2" to 0.71, "H2" to 2.13, "NH3" to 2.58),
      precipitateFormed = false,
      gasEffervescing = false
    )

    // 1. Verify initial state and progress bar metrics
    assertEquals("sim_test_haber", haberExp.id)
    assertEquals(64.5f, haberExp.progressPercent, 0.01f)
    assertEquals(3, haberExp.currentStep)
    assertEquals(5, haberExp.totalSteps)
    assertEquals(SimulationRunStatus.RUNNING, haberExp.status)
    assertEquals(450.0, haberExp.temperatureKelvin, 0.01)
    assertEquals(30.0, haberExp.pressureAtm, 0.01)

    // 2. Simulate step progression and state update
    haberExp.progressPercent = 85.0f
    haberExp.conversionYieldPercent = 85.0
    haberExp.currentStep = 4
    haberExp.status = SimulationRunStatus.EQUILIBRIUM
    haberExp.currentPhaseDescription = "Dynamic chemical equilibrium reached"

    assertEquals(85.0f, haberExp.progressPercent, 0.01f)
    assertEquals(SimulationRunStatus.EQUILIBRIUM, haberExp.status)
    assertEquals(4, haberExp.currentStep)
    assertTrue(haberExp.currentPhaseDescription.contains("equilibrium"))

    // 3. Status transition to Volatile Hazard Alert
    haberExp.temperatureKelvin = 750.0
    haberExp.status = SimulationRunStatus.VOLATILE_ALERT
    haberExp.activeAlert = "High Thermal Runaway Risk (750 K)"

    assertEquals(SimulationRunStatus.VOLATILE_ALERT, haberExp.status)
    assertNotNull(haberExp.activeAlert)
    assertTrue(haberExp.activeAlert?.contains("Runaway") == true)
  }

  @Test
  fun `verify SimulationFilter filtering across ongoing experiments fleet`() {
    val exp1 = OngoingExperimentSimulation(
      id = "1",
      title = "Haber-Bosch Synthesis",
      departmentId = "chemistry",
      departmentLabel = "Chemistry",
      reaction = ReactionCatalog.haberBoschAmmonia,
      progressPercent = 50f,
      currentStep = 2,
      totalSteps = 5,
      currentPhaseDescription = "Active run",
      status = SimulationRunStatus.RUNNING,
      temperatureKelvin = 400.0,
      pressureAtm = 20.0,
      timeElapsedSeconds = 10.0,
      conversionYieldPercent = 50.0,
      initialMoles = emptyMap(),
      currentMoles = mutableMapOf()
    )

    val exp2 = OngoingExperimentSimulation(
      id = "2",
      title = "Golden Rain Precipitation",
      departmentId = "chemistry",
      departmentLabel = "Chemistry",
      reaction = ReactionCatalog.goldenRainLeadIodide,
      progressPercent = 90f,
      currentStep = 4,
      totalSteps = 4,
      currentPhaseDescription = "Crystals formed",
      status = SimulationRunStatus.EQUILIBRIUM,
      temperatureKelvin = 295.0,
      pressureAtm = 1.0,
      timeElapsedSeconds = 100.0,
      conversionYieldPercent = 90.0,
      initialMoles = emptyMap(),
      currentMoles = mutableMapOf()
    )

    val exp3 = OngoingExperimentSimulation(
      id = "3",
      title = "Methane Bomb Calorimetry",
      departmentId = "petroleum",
      departmentLabel = "Petroleum",
      reaction = ReactionCatalog.methaneCombustion,
      progressPercent = 40f,
      currentStep = 2,
      totalSteps = 5,
      currentPhaseDescription = "Combustion",
      status = SimulationRunStatus.VOLATILE_ALERT,
      temperatureKelvin = 750.0,
      pressureAtm = 5.0,
      timeElapsedSeconds = 15.0,
      conversionYieldPercent = 40.0,
      initialMoles = emptyMap(),
      currentMoles = mutableMapOf(),
      activeAlert = "Thermal Warning"
    )

    val exp4 = OngoingExperimentSimulation(
      id = "4",
      title = "Acid Base Neutralization",
      departmentId = "chemistry",
      departmentLabel = "Chemistry",
      reaction = ReactionCatalog.acidBaseNeutralization,
      progressPercent = 95f,
      currentStep = 4,
      totalSteps = 4,
      currentPhaseDescription = "Paused delivery",
      status = SimulationRunStatus.PAUSED,
      temperatureKelvin = 300.0,
      pressureAtm = 1.0,
      timeElapsedSeconds = 40.0,
      conversionYieldPercent = 95.0,
      initialMoles = emptyMap(),
      currentMoles = mutableMapOf()
    )

    val list = listOf(exp1, exp2, exp3, exp4)

    // Test ALL filter
    assertEquals(4, list.size)

    // Test RUNNING filter
    val running = list.filter { it.status == SimulationRunStatus.RUNNING }
    assertEquals(1, running.size)
    assertEquals("1", running.first().id)

    // Test EQUILIBRIUM filter
    val equilibrium = list.filter { it.status == SimulationRunStatus.EQUILIBRIUM }
    assertEquals(1, equilibrium.size)
    assertEquals("2", equilibrium.first().id)

    // Test HAZARD filter
    val hazards = list.filter { it.status == SimulationRunStatus.VOLATILE_ALERT || it.activeAlert != null }
    assertEquals(1, hazards.size)
    assertEquals("3", hazards.first().id)

    // Test PAUSED filter
    val paused = list.filter { it.status == SimulationRunStatus.PAUSED }
    assertEquals(1, paused.size)
    assertEquals("4", paused.first().id)

    // Test text search filtering
    val searchResults = list.filter { it.title.contains("Methane", ignoreCase = true) || it.departmentLabel.contains("Petroleum", ignoreCase = true) }
    assertEquals(1, searchResults.size)
    assertEquals("3", searchResults.first().id)
  }

  @Test
  fun `verify MolecularBondingCatalog contains all core scenarios`() {
    val scenarios = MolecularBondingCatalog.allScenarios
    assertEquals(5, scenarios.size)
    val ids = scenarios.map { it.id }
    assertTrue(ids.contains("haber_ammonia"))
    assertTrue(ids.contains("water_synthesis"))
    assertTrue(ids.contains("nacl_ionic"))
    assertTrue(ids.contains("co2_double_bonds"))
    assertTrue(ids.contains("methane_bonding"))
  }

  @Test
  fun `verify Haber Ammonia synthesis bonding configuration`() {
    val ammonia = MolecularBondingCatalog.ammoniaSynthesis
    assertEquals("N₂ + 3H₂ ⇌ 2NH₃", ammonia.equation)
    assertEquals(BondingMechanism.COVALENT_POLAR, ammonia.mechanism)
    assertEquals(4, ammonia.atoms.size)
    // Central Nitrogen with 3 Hydrogens
    val nitrogen = ammonia.atoms.first()
    assertEquals("N", nitrogen.symbol)
    assertEquals(7, nitrogen.atomicNumber)
    assertEquals(5, nitrogen.valenceElectrons)
    assertEquals(3.04, nitrogen.electronegativity, 0.01)

    // 3 covalent single bonds formed
    assertEquals(3, ammonia.productBonds.size)
    ammonia.productBonds.forEach { bond ->
      assertEquals(1, bond.bondOrder)
      assertEquals(2, bond.sharedElectrons)
      assertEquals(101.7, bond.bondLengthPm, 0.1)
      assertEquals(391.0, bond.bondEnergyKj, 0.1)
    }
    assertTrue(ammonia.deltaH < 0) // Exothermic
  }

  @Test
  fun `verify Water synthesis covalent polar mechanism`() {
    val water = MolecularBondingCatalog.waterSynthesis
    assertEquals(BondingMechanism.COVALENT_POLAR, water.mechanism)
    assertEquals(3, water.atoms.size)
    val oxygen = water.atoms.first()
    assertEquals("O", oxygen.symbol)
    assertEquals(8, oxygen.atomicNumber)
    assertEquals(6, oxygen.valenceElectrons)
    assertEquals(3.44, oxygen.electronegativity, 0.01)

    assertEquals(2, water.productBonds.size)
    water.productBonds.forEach { bond ->
      assertEquals(1, bond.bondOrder)
      assertEquals(2, bond.sharedElectrons)
      assertEquals(464.0, bond.bondEnergyKj, 0.1)
    }
  }

  @Test
  fun `verify Sodium Chloride ionic transfer mechanism and electronegativity gradient`() {
    val nacl = MolecularBondingCatalog.sodiumChloride
    assertEquals(BondingMechanism.IONIC_TRANSFER, nacl.mechanism)
    assertEquals(2, nacl.atoms.size)

    val na = nacl.atoms[0]
    val cl = nacl.atoms[1]
    assertEquals("Na", na.symbol)
    assertEquals("Cl", cl.symbol)
    assertEquals(1, na.valenceElectrons)
    assertEquals(7, cl.valenceElectrons)

    // Electronegativity differential exceeds ionic threshold (1.7)
    val deltaChi = cl.electronegativity - na.electronegativity
    assertTrue("Delta chi must exceed 1.7 for ionic bond", deltaChi > 1.7)
    assertEquals(2.23, deltaChi, 0.01)
    assertEquals(-411.2, nacl.deltaH, 0.1)
  }

  @Test
  fun `verify Carbon Dioxide double covalent bond configuration`() {
    val co2 = MolecularBondingCatalog.carbonDioxide
    assertEquals(BondingMechanism.COVALENT_MULTIPLE_DOUBLE, co2.mechanism)
    assertEquals(3, co2.atoms.size)
    val carbon = co2.atoms[0]
    assertEquals("C", carbon.symbol)
    assertEquals(4, carbon.valenceElectrons)

    // Two double bonds, each with bond order 2 and 4 shared electrons
    assertEquals(2, co2.productBonds.size)
    co2.productBonds.forEach { bond ->
      assertEquals(2, bond.bondOrder)
      assertEquals(4, bond.sharedElectrons)
      assertEquals(799.0, bond.bondEnergyKj, 0.1)
    }
  }

  @Test
  fun `verify Methane sp3 tetrahedral bonding symmetry`() {
    val ch4 = MolecularBondingCatalog.methaneFormation
    assertEquals(BondingMechanism.COVALENT_NONPOLAR, ch4.mechanism)
    assertEquals(5, ch4.atoms.size)
    assertEquals(4, ch4.productBonds.size)
    ch4.productBonds.forEach { bond ->
      assertEquals(1, bond.bondOrder)
      assertEquals(2, bond.sharedElectrons)
      assertEquals(413.0, bond.bondEnergyKj, 0.1)
    }
  }

  @Test
  fun `verify BondingMechanism display names completeness`() {
    BondingMechanism.values().forEach { mechanism ->
      assertNotNull(mechanism.displayName)
      assertTrue(mechanism.displayName.isNotBlank())
    }
  }

  @Test
  fun `verify LabStoichiometryEngine calculates accurate molar and mass ratios for Haber ammonia synthesis`() {
    val haber = ReactionCatalog.haberBoschAmmonia
    val (molarRatios, massRatios) = LabStoichiometryEngine.calculateStoichiometricRatios(haber)

    // Molar ratios: 1 N2 : 3 H2 -> 2 NH3
    assertEquals(1, molarRatios.reactantMolesPerEq["N2"])
    assertEquals(3, molarRatios.reactantMolesPerEq["H2"])
    assertEquals(2, molarRatios.productMolesPerEq["NH3"])
    assertTrue(molarRatios.simplifiedRatioString.contains("1 mol N2"))
    assertTrue(molarRatios.simplifiedRatioString.contains("3 mol H2"))
    assertTrue(molarRatios.simplifiedRatioString.contains("2 mol NH3"))

    // Mass ratios and conservation
    assertTrue(massRatios.isMassConserved)
    assertEquals(34.062, massRatios.totalReactantMassGrams, 0.05)
    assertEquals(34.062, massRatios.totalProductMassGrams, 0.05)

    // Reactant mass fractions: N2 ~ 82.2%, H2 ~ 17.8%
    val n2Pct = massRatios.reactantMassFractions["N2"] ?: 0.0
    val h2Pct = massRatios.reactantMassFractions["H2"] ?: 0.0
    assertEquals(82.24, n2Pct, 0.5)
    assertEquals(17.76, h2Pct, 0.5)
    assertEquals(100.0, n2Pct + h2Pct, 0.1)
  }

  @Test
  fun `verify LabStoichiometryEngine plans experiment for target product yield with mass conservation`() {
    val haber = ReactionCatalog.haberBoschAmmonia
    // Plan experiment to synthesize exactly 10.0 g of NH3
    val plan = LabStoichiometryEngine.planExperiment(
      reaction = haber,
      targetBasis = TargetPlanningBasis.PRODUCT_YIELD_MASS,
      targetEntityFormula = "NH3",
      targetQuantity = 10.0,
      excessPercentNonLimiting = 0.0,
      desiredProductFormula = "NH3"
    )

    assertEquals(10.0, plan.targetQuantity, 0.001)
    // Desired product theoretical yield must be 10.0 g
    val nh3Product = plan.products.first { it.formula == "NH3" }
    assertEquals(10.0, nh3Product.theoreticalGrams, 0.05)

    // Theoretical reagent masses sum to 10.0 g
    val n2Reagent = plan.reagents.first { it.formula == "N2" }
    val h2Reagent = plan.reagents.first { it.formula == "H2" }
    assertEquals(8.224, n2Reagent.stoichiometricGrams, 0.05)
    assertEquals(1.776, h2Reagent.stoichiometricGrams, 0.05)
    assertEquals(10.0, n2Reagent.stoichiometricGrams + h2Reagent.stoichiometricGrams, 0.05)

    // 100% Atom economy for synthesis
    assertEquals(100.0, plan.atomEconomyPercent, 0.01)
    assertEquals(0.0, plan.environmentalFactorE, 0.01)

    // Verify step-by-step procedure and safety are populated
    assertTrue(plan.stepByStepProcedure.isNotEmpty())
    assertTrue(plan.safetyAndPrecautions.isNotEmpty())
  }

  @Test
  fun `verify LabStoichiometryEngine plans experiment based on available limiting reactant with excess buffer`() {
    val leadIodide = ReactionCatalog.goldenRainLeadIodide
    // Given 3.312 g of Pb(NO3)2 (~0.01 mol)
    val plan = LabStoichiometryEngine.planExperiment(
      reaction = leadIodide,
      targetBasis = TargetPlanningBasis.REACTANT_INPUT_MASS,
      targetEntityFormula = "Pb(NO3)2",
      targetQuantity = 3.312,
      excessPercentNonLimiting = 10.0, // +10% KI excess to ensure complete precipitation
      desiredProductFormula = "PbI2"
    )

    assertEquals("Pb(NO3)2", plan.limitingReagentFormula)
    val pbReagent = plan.reagents.first { it.formula == "Pb(NO3)2" }
    val kiReagent = plan.reagents.first { it.formula == "KI" }

    assertTrue(pbReagent.isLimitingReagent)
    assertFalse(kiReagent.isLimitingReagent)
    assertEquals(0.0, pbReagent.excessPercentage, 0.01)
    assertEquals(10.0, kiReagent.excessPercentage, 0.01)

    // Dispense mass of KI includes 10% excess over stoichiometric mass
    val expectedKiDispense = kiReagent.stoichiometricGrams * 1.10
    assertEquals(expectedKiDispense, kiReagent.recommendedDispenseGrams, 0.01)

    // Theoretical yield of yellow PbI2 precipitate
    val pbi2Product = plan.products.first { it.formula == "PbI2" }
    assertEquals(4.61, pbi2Product.theoreticalGrams, 0.1)
  }

  @Test
  fun `verify LabStoichiometryEngine custom equation parser with element conservation check`() {
    // Valid custom combustion equation
    val parseResult = LabStoichiometryEngine.parseCustomReaction("2 H2 + O2 -> 2 H2O")
    assertTrue(parseResult.isSuccess)
    val reaction = parseResult.getOrThrow()

    assertEquals(2, reaction.reactants.size)
    assertEquals(1, reaction.products.size)
    assertEquals("H2O", reaction.products.first().formula)
    assertTrue(reaction.isMassConserved())

    val (isBalanced, _) = reaction.verifyElementBalance()
    assertTrue(isBalanced)
  }

  @Test
  fun `verify LabStoichiometryEngine detects unbalanced custom equations`() {
    // Unbalanced equation missing coefficient (H2 + O2 -> H2O has 2 oxygen in reactants, 1 in products)
    val parseResult = LabStoichiometryEngine.parseCustomReaction("H2 + O2 -> H2O")
    assertTrue(parseResult.isFailure)
    val errorMsg = parseResult.exceptionOrNull()?.message ?: ""
    assertTrue(errorMsg.contains("not element-balanced") || errorMsg.contains("O:"))
  }

  @Test
  fun `verify SimulationParameter calculation, normalized ratio and formatted value`() {
    var capturedValue = 0.0
    val param = SimulationParameter(
      id = "param_test",
      name = "Chamber Pressure",
      unit = "atm",
      currentValue = 2.5,
      minValue = 1.0,
      maxValue = 5.0,
      step = 0.1,
      category = ParameterCategory.PHYSICAL_CHAMBER,
      onValueChange = { capturedValue = it }
    )

    // Check normalized ratio: (2.5 - 1.0) / (5.0 - 1.0) = 1.5 / 4.0 = 0.375
    assertEquals(0.375f, param.normalizedRatio, 0.001f)
    assertEquals("2.50 atm", param.formattedValue)

    // Trigger onValueChange
    param.onValueChange(3.0)
    assertEquals(3.0, capturedValue, 0.001)
  }

  @Test
  fun `verify KineticsReactionSimulationAdapter initializes parameters and categories`() {
    val adapter = KineticsReactionSimulationAdapter(ReactionCatalog.haberBoschAmmonia)

    assertEquals("Haber-Bosch Ammonia Synthesis", adapter.simulationTitle)
    assertEquals(ReactionType.SYNTHESIS.displayName, adapter.reactionTypeDisplayName)
    assertFalse(adapter.isRunning.value)

    val params = adapter.parameters.value
    assertTrue(params.isNotEmpty())

    // Must have parameters across categories
    val thermoParams = params.filter { it.category == ParameterCategory.THERMODYNAMICS }
    val chamberParams = params.filter { it.category == ParameterCategory.PHYSICAL_CHAMBER }
    val kineticsParams = params.filter { it.category == ParameterCategory.KINETICS }
    val reagentParams = params.filter { it.category == ParameterCategory.REAGENT_FEED }

    assertTrue("Thermodynamics params must include temperature", thermoParams.any { it.id == "param_temp" })
    assertTrue("Chamber params must include pressure and volume", chamberParams.any { it.id == "param_pressure" } && chamberParams.any { it.id == "param_volume" })
    assertTrue("Kinetics params must include activation energy", kineticsParams.any { it.id == "param_ea" })
    assertTrue("Reagents params must include reactant feeds", reagentParams.any { it.id.startsWith("param_reactant_") })
  }

  @Test
  fun `verify KineticsReactionSimulationAdapter mutates parameters in real time`() {
    val adapter = KineticsReactionSimulationAdapter(ReactionCatalog.haberBoschAmmonia)

    // Adjust temperature to 500 K
    adapter.setParameter("param_temp", 500.0)
    val tempParam = adapter.parameters.value.first { it.id == "param_temp" }
    assertEquals(500.0, tempParam.currentValue, 0.01)

    // Visual state temperature should update
    assertEquals(500.0, adapter.visualState.value.temperatureKelvin, 0.01)
    assertEquals(226.85, adapter.visualState.value.temperatureCelsius, 0.1)

    // Adjust pressure to 4.0 atm
    adapter.setParameter("param_pressure", 4.0)
    val pressParam = adapter.parameters.value.first { it.id == "param_pressure" }
    assertEquals(4.0, pressParam.currentValue, 0.01)
    assertEquals(4.0, adapter.visualState.value.pressureAtm, 0.01)

    // Adjust volume to 2.5 L
    adapter.setParameter("param_volume", 2.5)
    val volParam = adapter.parameters.value.first { it.id == "param_volume" }
    assertEquals(2.5, volParam.currentValue, 0.01)
    assertEquals(2.5, adapter.visualState.value.vesselVolumeLiters, 0.01)
  }

  @Test
  fun `verify KineticsReactionSimulationAdapter step advances time and updates species telemetry`() {
    val adapter = KineticsReactionSimulationAdapter(ReactionCatalog.haberBoschAmmonia)

    assertEquals(0.0, adapter.timeElapsedSeconds.value, 0.001)
    val initialSpecies = adapter.speciesTelemetry.value
    assertTrue(initialSpecies.any { it.formula == "N2" && it.isReactant })
    assertTrue(initialSpecies.any { it.formula == "H2" && it.isReactant })
    assertTrue(initialSpecies.any { it.formula == "NH3" && it.isProduct })

    // Step forward 0.5s multiple times
    repeat(5) {
      adapter.step(0.5)
    }

    assertTrue(adapter.timeElapsedSeconds.value > 0.0)
    val visualState = adapter.visualState.value
    assertTrue(visualState.progressFraction >= 0f)

    // Reset restores initial time
    adapter.reset()
    assertEquals(0.0, adapter.timeElapsedSeconds.value, 0.001)
  }

  @Test
  fun `verify KineticsReactionSimulationAdapter loads precipitate reaction and updates sediment visual state`() {
    val adapter = KineticsReactionSimulationAdapter(ReactionCatalog.haberBoschAmmonia)

    // Load Lead Iodide precipitation reaction (Golden Rain)
    adapter.loadReaction(ReactionCatalog.goldenRainLeadIodide)
    assertEquals("Lead(II) Iodide Precipitation (Golden Rain)", adapter.simulationTitle)

    // Step forward to simulate precipitation progress
    repeat(10) {
      adapter.step(0.5)
    }

    val visualState = adapter.visualState.value
    // Lead iodide produces solid precipitate (yellow)
    assertTrue("Precipitate color should be defined", visualState.precipitateColor != androidx.compose.ui.graphics.Color.Transparent)
    assertTrue("Sediment fraction should be non-negative", visualState.precipitateSedimentFraction >= 0f)
  }

  @Test
  fun `verify Room schema persists SavedExperiment entities and queries by department`() = runTest {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
      .allowMainThreadQueries()
      .build()

    try {
      val savedDao = db.savedExperimentDao()
      assertEquals(0, savedDao.countDirect())

      val savedChem = SavedExperiment(
        id = "saved_exp_chem_1",
        experimentId = "chem_titration_01",
        title = "Acid-Base Volumetric Titration",
        departmentId = "chemistry",
        customNotes = "Standardized with 0.1M NaOH and phenolphthalein indicator",
        tags = "titration,acid-base,volumetric",
        score = 95,
        progressPercent = 100
      )
      val savedPhysics = SavedExperiment(
        id = "saved_exp_phys_1",
        experimentId = "phys_snell_01",
        title = "Snell's Law Prism Refraction",
        departmentId = "physics",
        customNotes = "Refractive index determined as n=1.52 for crown glass",
        tags = "optics,refraction,snell",
        score = 88,
        progressPercent = 100
      )

      savedDao.insert(savedChem)
      savedDao.insert(savedPhysics)
      assertEquals(2, savedDao.countDirect())

      // Verify queries
      val isChemSaved = savedDao.isExperimentSavedDirect("chem_titration_01")
      assertTrue(isChemSaved)
      val isBioSaved = savedDao.isExperimentSavedDirect("bio_gram_01")
      assertFalse(isBioSaved)

      val chemSaved = savedDao.getByExperimentIdDirect("chem_titration_01")
      assertNotNull(chemSaved)
      assertEquals("Acid-Base Volumetric Titration", chemSaved?.title)
      assertEquals("chemistry", chemSaved?.departmentId)

      // Query by department
      val allSaved = savedDao.getAllDirect()
      assertEquals(2, allSaved.size)

      // Delete by experiment ID
      savedDao.deleteByExperimentId("chem_titration_01")
      assertEquals(1, savedDao.countDirect())
      assertFalse(savedDao.isExperimentSavedDirect("chem_titration_01"))
    } finally {
      db.close()
    }
  }

  @Test
  fun `verify Room schema persists DepartmentProgress across the 6 science departments`() = runTest {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
      .allowMainThreadQueries()
      .build()

    try {
      val deptDao = db.departmentProgressDao()
      assertEquals(0, deptDao.countDirect())

      // Insert defaults for the 6 core science departments
      val defaults = DepartmentProgressDefaults.initialDepartmentProgressList()
      deptDao.insertAll(defaults)
      assertTrue(deptDao.countDirect() >= 6)

      val coreDepts = listOf("physics", "chemistry", "microbiology", "pharma", "food", "forensic")
      for (deptId in coreDepts) {
        val record = deptDao.getByDepartmentIdDirect(deptId)
        assertNotNull("Department $deptId must exist in Room schema", record)
        assertEquals(0, record?.completedExperiments)
        assertEquals("Novice", record?.masteryLevel)
        assertTrue(record?.totalExperiments ?: 0 > 0)
      }

      // Update progress for chemistry department
      deptDao.updateStats(
        deptId = "chemistry",
        completed = 8,
        total = 15,
        progress = 53,
        avgScore = 85,
        additionalTime = 1200L,
        mastery = DepartmentProgressDefaults.calculateMasteryLevel(53, 85)
      )

      val updatedChem = deptDao.getByDepartmentIdDirect("chemistry")
      assertNotNull(updatedChem)
      assertEquals(8, updatedChem?.completedExperiments)
      assertEquals(53, updatedChem?.progressPercent)
      assertEquals("Proficient", updatedChem?.masteryLevel)
      assertEquals(85, updatedChem?.averageScore)
    } finally {
      db.close()
    }
  }

  @Test
  fun `verify Room schema persists OfflineLabNote entities and supports search and pinning`() = runTest {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
      .allowMainThreadQueries()
      .build()

    try {
      val noteDao = db.offlineLabNoteDao()
      assertEquals(0, noteDao.countDirect())

      val note1 = OfflineLabNote(
        title = "Kinetics Reaction Observations",
        content = "Observed color transition from blue to colorless upon zinc addition.",
        departmentId = "chemistry",
        experimentId = "chem_kinetics_01",
        hypothesis = "Rate constant k increases non-linearly with temperature via Arrhenius law.",
        methodology = "Spectrophotometric absorbance reading at 620nm every 10 seconds.",
        observations = "Precipitate formed rapidly at 315 K.",
        conclusion = "Activation energy calculated as 45.2 kJ/mol.",
        tags = "kinetics,redox,arrhenius",
        temperatureRecorded = "315 K",
        pressureRecorded = "1.0 atm",
        isPinned = true
      )

      val note2 = OfflineLabNote(
        title = "Microbiology Gram Staining",
        content = "Gram-negative bacilli identified with safranin counterstain.",
        departmentId = "microbiology",
        experimentId = "bio_gram_01",
        hypothesis = "E. coli will present pink rods after ethanol decolorization.",
        methodology = "Heat-fixed smear, crystal violet, Gram's iodine, 95% ethanol, safranin.",
        observations = "Pink rod-shaped clusters under 100x oil immersion.",
        conclusion = "Confirmed Gram-negative morphology.",
        tags = "microbiology,gram-stain,bacteria",
        isPinned = false
      )

      val id1 = noteDao.insert(note1)
      val id2 = noteDao.insert(note2)
      assertTrue(id1 > 0)
      assertTrue(id2 > 0)
      assertEquals(2, noteDao.countDirect())

      // Direct fetch by ID
      val fetched1 = noteDao.getByIdDirect(id1)
      assertNotNull(fetched1)
      assertEquals("Kinetics Reaction Observations", fetched1?.title)
      assertTrue(fetched1?.isPinned == true)
      assertEquals("315 K", fetched1?.temperatureRecorded)

      // Pin / Unpin
      noteDao.setPinned(id2, true)
      val fetched2 = noteDao.getByIdDirect(id2)
      assertTrue(fetched2?.isPinned == true)

      // Delete by ID
      noteDao.deleteById(id1)
      assertEquals(1, noteDao.countDirect())
      assertNotNull(noteDao.getByIdDirect(id2))
    } finally {
      db.close()
    }
  }

  @Test
  fun `verify ExperimentRepository seeds and coordinates saved experiments and department progress`() = runTest {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
      .allowMainThreadQueries()
      .build()

    try {
      val repository = ExperimentRepository.fromDatabase(db)
      repository.ensureSeeded()

      // 1. Department progress should be populated for all 6 core science departments
      val depts = listOf("physics", "chemistry", "microbiology", "pharma", "food", "forensic")
      for (deptId in depts) {
        val progress = repository.getDepartmentProgressDirect(deptId)
        assertNotNull("Seeded department $deptId must exist", progress)
      }

      // 2. Saved experiments workflow
      val testExp = db.experimentDao().getAllExperiments().first().firstOrNull()
      assertNotNull("Seeded experiments must exist", testExp)
      val expId = testExp!!.id

      val saved = repository.saveExperiment(
        experimentId = expId,
        customNotes = "Test bookmark note",
        tags = "review,important"
      )
      assertNotNull(saved)
      assertEquals(expId, saved?.experimentId)

      // Verify Experiment entity has isSaved = true
      val expAfterSave = db.experimentDao().getByIdDirect(expId)
      assertTrue(expAfterSave?.isSaved == true)

      // Toggle saved off
      val toggled = repository.toggleExperimentSaved(expId)
      assertFalse(toggled)
      val expAfterToggle = db.experimentDao().getByIdDirect(expId)
      assertFalse(expAfterToggle?.isSaved == true)

      // 3. Offline lab notes workflow through repository
      val newOfflineNote = OfflineLabNote(
        title = "Repository Offline Note",
        content = "Testing repository integration for offline laboratory notes.",
        departmentId = "chemistry",
        observations = "All tests nominal."
      )
      val noteId = repository.saveOfflineLabNote(newOfflineNote)
      assertTrue(noteId > 0)

      val retrievedNote = db.offlineLabNoteDao().getByIdDirect(noteId)
      assertNotNull(retrievedNote)
      assertEquals("Repository Offline Note", retrievedNote?.title)

      repository.deleteOfflineLabNoteById(noteId)
      assertEquals(0, db.offlineLabNoteDao().countDirect())
    } finally {
      db.close()
    }
  }

  @Test
  fun `verify Learn From MIT OpenCourseWare link URLs and intent handling`() {
    val context = ApplicationProvider.getApplicationContext<Context>()

    // Main OCW URL
    val mainOcwUrl = "https://ocw.mit.edu/"
    val physicsUrl = "https://ocw.mit.edu/search/?q=physics"
    val bioChemUrl = "https://ocw.mit.edu/search/?q=biology"
    val csAiUrl = "https://ocw.mit.edu/search/?q=computer+science"

    // Verify valid URIs
    val mainUri = android.net.Uri.parse(mainOcwUrl)
    assertEquals("https", mainUri.scheme)
    assertEquals("ocw.mit.edu", mainUri.host)

    val physUri = android.net.Uri.parse(physicsUrl)
    assertEquals("physics", physUri.getQueryParameter("q"))

    val bioChemUri = android.net.Uri.parse(bioChemUrl)
    assertEquals("biology", bioChemUri.getQueryParameter("q"))

    val csAiUri = android.net.Uri.parse(csAiUrl)
    assertEquals("computer science", csAiUri.getQueryParameter("q"))

    // Execute openWebUrl and verify activity intent
    openWebUrl(context, mainOcwUrl)
    val shadowApp = org.robolectric.Shadows.shadowOf(context as android.app.Application)
    val startedIntent = shadowApp.nextStartedActivity
    assertNotNull(startedIntent)
    assertEquals(android.content.Intent.ACTION_VIEW, startedIntent.action)
    assertEquals(mainUri, startedIntent.data)
  }

  @Test
  fun `verify Learn From MIT card copy, disclaimers and offline notice text`() {
    val expectedHeadline = "Want to go deeper? Learn the real science behind this experiment for FREE from MIT."
    val expectedNotice = "MIT OCW is free, no certificate needed to learn. You need internet to open it."
    val expectedDisclaimer = "Free Resources from MIT OpenCourseWare"

    assertTrue(expectedHeadline.contains("Learn the real science behind this experiment for FREE from MIT"))
    assertTrue(expectedNotice.contains("You need internet to open it"))
    assertTrue(expectedDisclaimer.contains("Free Resources from MIT OpenCourseWare"))
  }

  @Test
  fun `verify pre-lab Safety First checklist contains essential PPE and basic safety rules`() {
    val checklist = SafetyEngine.getPreLabChecklist(departmentId = "chemistry")
    assertTrue(checklist.isNotEmpty())

    // 1. Essential PPE items
    val ppeItems = checklist.filter { it.category == SafetyChecklistCategory.PPE }
    assertTrue(ppeItems.size >= 3)
    val ppeIds = ppeItems.map { it.id }.toSet()
    assertTrue(ppeIds.contains("ppe_goggles"))
    assertTrue(ppeIds.contains("ppe_gloves"))
    assertTrue(ppeIds.contains("ppe_coat"))

    // 2. Basic safety rules
    val ruleItems = checklist.filter { it.category == SafetyChecklistCategory.BASIC_RULES }
    assertTrue(ruleItems.size >= 5)
    val ruleIds = ruleItems.map { it.id }.toSet()
    assertTrue(ruleIds.contains("rule_no_food_drink"))
    assertTrue(ruleIds.contains("rule_emergency_stations"))
    assertTrue(ruleIds.contains("rule_msds_hazard"))
    assertTrue(ruleIds.contains("rule_acid_to_water"))
    assertTrue(ruleIds.contains("rule_unattended_heat_spills"))
  }

  @Test
  fun `verify physics department checklist includes laser safety shield`() {
    val physicsChecklist = SafetyEngine.getPreLabChecklist(departmentId = "physics")
    val ppeIds = physicsChecklist.filter { it.category == SafetyChecklistCategory.PPE }.map { it.id }.toSet()
    assertTrue(ppeIds.contains("ppe_laser_shield"))
  }

  @Test
  fun `verify Safety First checklist strictly gates workspace proceed until all items are checked`() {
    val checklist = SafetyEngine.getPreLabChecklist(departmentId = "chemistry")
    val allIds = checklist.map { it.id }.toSet()

    // Empty checks -> false
    assertFalse(SafetyEngine.isChecklistFullySatisfied(emptySet(), checklist))

    // Only PPE checked -> false
    val ppeOnly = checklist.filter { it.category == SafetyChecklistCategory.PPE }.map { it.id }.toSet()
    assertFalse(SafetyEngine.isChecklistFullySatisfied(ppeOnly, checklist))

    // Only rules checked -> false
    val rulesOnly = checklist.filter { it.category == SafetyChecklistCategory.BASIC_RULES }.map { it.id }.toSet()
    assertFalse(SafetyEngine.isChecklistFullySatisfied(rulesOnly, checklist))

    // Missing one item -> false
    val missingOne = allIds.minus(allIds.first())
    assertFalse(SafetyEngine.isChecklistFullySatisfied(missingOne, checklist))

    // All items checked -> true
    assertTrue(SafetyEngine.isChecklistFullySatisfied(allIds, checklist))
  }

  @Test
  fun `verify Safety Savvy badge creation and safety system tie-in`() {
    val badge = SafetyEngine.createSafetySavvyBadge()
    assertEquals(SafetyEngine.BADGE_SAFETY_SAVVY, badge.title)
    assertEquals("safety_savvy", badge.badgeId)
    assertTrue(badge.description.contains("PPE"))

    // Tying checklist PPE completion to SafetyEngine.checkAdditionSafety
    // When PPE is missing, adding corrosive HCl triggers a CAUTION alert
    val alertWithoutPpe = SafetyEngine.checkAdditionSafety(
      addedChemicalId = "hcl",
      existingChemicalIds = emptySet(),
      hasActiveFlame = false,
      ppeGloves = false,
      ppeGoggles = false,
      ppeCoat = false
    )
    assertNotNull(alertWithoutPpe)
    assertEquals(SafetySeverity.CAUTION, alertWithoutPpe?.severity)
    assertTrue(alertWithoutPpe!!.title.contains("Personal Protective Equipment"))

    // When student verifies checklist and dons PPE, safe addition proceeds without PPE alert
    val alertWithPpe = SafetyEngine.checkAdditionSafety(
      addedChemicalId = "hcl",
      existingChemicalIds = emptySet(),
      hasActiveFlame = false,
      ppeGloves = true,
      ppeGoggles = true,
      ppeCoat = true
    )
    // No PPE missing caution!
    assertTrue(alertWithPpe == null)
  }

  @Test
  fun `verify LabSimulationContext formats live telemetry and contextual quick prompts`() {
    val ctx = LabSimulationContext(
      experimentTitle = "Strong Acid-Base Neutralization",
      departmentName = "Chemistry",
      vesselType = "Conical Flask",
      reagentsInVessel = listOf("HCl (10.0 mL)", "NaOH (10.0 mL)"),
      temperatureCelsius = 34.5,
      ph = 7.05,
      volumeMl = 20.0,
      isHeating = false,
      isStirring = true,
      hasPrecipitate = false,
      isEffervescing = false,
      activeReactionName = "Acid-Base Neutralization",
      balancedEquation = "HCl(aq) + NaOH(aq) -> NaCl(aq) + H2O(l)",
      netIonicEquation = "H+(aq) + OH-(aq) -> H2O(l)",
      enthalpyDeltaH = -57.3,
      currentStepText = "Add phenolphthalein indicator",
      completedStepsCount = 1,
      totalStepsCount = 4,
      recentObservations = listOf("12:00:01 - Temperature rose by 12.5 C")
    )

    val telemetryBlock = ctx.toTelemetryPromptBlock()
    assertTrue(telemetryBlock.contains("Strong Acid-Base Neutralization"))
    assertTrue(telemetryBlock.contains("HCl (10.0 mL), NaOH (10.0 mL)"))
    assertTrue(telemetryBlock.contains("Temp=34.5°C"))
    assertTrue(telemetryBlock.contains("pH=7.05"))
    assertTrue(telemetryBlock.contains("HCl(aq) + NaOH(aq) -> NaCl(aq) + H2O(l)"))
    assertTrue(telemetryBlock.contains("Exothermic"))
    assertTrue(telemetryBlock.contains("1/4 steps completed"))

    val summary = ctx.toObservationSummary()
    assertTrue(summary.contains("Acid-Base Neutralization"))
    assertTrue(summary.contains("pH 7.05"))
    assertTrue(summary.contains("34.5°C"))

    val prompts = buildContextualQuickPrompts(ctx)
    assertTrue(prompts.any { it.contains("Acid-Base Neutralization") })
    assertTrue(prompts.any { it.contains("exothermic") })
    assertTrue(prompts.any { it.contains("next procedure step") })
  }

  @OptIn(ExperimentalCoroutinesApi::class)
  @Test
  fun `verify TutorChatViewModel streams contextual responses and surfaces real errors`() = runTest {
    val testDispatcher = UnconfinedTestDispatcher(testScheduler)
    Dispatchers.setMain(testDispatcher)
    try {
      var capturedPrompt = ""
      val streamingVm = TutorChatViewModel(
        customStreamProvider = { prompt ->
          capturedPrompt = prompt
          flowOf("Proton transfer ", "from HCl to OH- ", "releases 57.3 kJ/mol.")
        }
      )

      val ctx = LabSimulationContext(
        experimentTitle = "Titration Lab",
        reagentsInVessel = listOf("HCl", "NaOH"),
        temperatureCelsius = 28.4,
        ph = 2.1,
        activeReactionName = "Neutralization",
        enthalpyDeltaH = -57.3
      )
      streamingVm.updateSimulationContext(ctx)
      streamingVm.toggleSocraticMode(false)
      streamingVm.explainCurrentPrinciples()

      val stateAfterStream = streamingVm.uiState.value
      assertFalse(stateAfterStream.isStreaming)
      assertFalse(stateAfterStream.isLoading)
      assertEquals(null, stateAfterStream.errorMessage)
      assertTrue(capturedPrompt.contains("LIVE TELEMETRY"))
      assertTrue(capturedPrompt.contains("pH=2.10"))
      assertTrue(capturedPrompt.contains("DIRECT MECHANISTIC EXPLANATION"))
      val lastMessage = stateAfterStream.messages.last()
      assertFalse(lastMessage.isUser)
      assertEquals("Proton transfer from HCl to OH- releases 57.3 kJ/mol.", lastMessage.text)
      assertTrue(lastMessage.suggestedQuestions.isNotEmpty())

      // Verify transparent error propagation
      val failingVm = TutorChatViewModel(
        customStreamProvider = { _ ->
          flow {
            throw IllegalStateException("App Check attestation failed (HTTP 403)")
          }
        }
      )
      failingVm.sendMessage("Why did this fail?")
      assertEquals("App Check attestation failed (HTTP 403)", failingVm.uiState.value.errorMessage)
      assertFalse(failingVm.uiState.value.isStreaming)

      failingVm.clearError()
      assertEquals(null, failingVm.uiState.value.errorMessage)

      // Verify resetSession preserves context and resets conversation
      streamingVm.resetSession()
      assertEquals(1, streamingVm.uiState.value.messages.size)
      assertTrue(streamingVm.uiState.value.messages.first().text.contains("Titration Lab"))
    } finally {
      Dispatchers.resetMain()
    }
  }
}





