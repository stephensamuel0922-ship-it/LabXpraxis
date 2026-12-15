package com.example.engine.adapter

import androidx.compose.ui.graphics.Color
import com.example.engine.model.GenericChemistrySimulationState
import com.example.engine.model.ParameterCategory
import com.example.engine.model.ReactionSimulationStatus
import com.example.engine.model.ReactionVisualState
import com.example.engine.model.SimulationParameter
import com.example.engine.model.SpeciesTelemetry
import com.example.engine.model.SubstancePhase
import com.example.engine.model.SubstanceRole
import com.example.engine.reaction.ChemicalReactionDefinition
import com.example.engine.reaction.ChemicalReactionSimulator
import com.example.engine.reaction.ReactionCatalog
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlin.math.max
import kotlin.math.min

/**
 * Concrete adapter that bridges [ChemicalReactionSimulator] and [ChemicalReactionDefinition]
 * to the generic [GenericChemistrySimulationState] interface.
 * Exposes real-time continuous parameter controls (Temperature, Pressure, Volume, Activation Energy,
 * and Reactant Feed Amounts) with reactive Compose updates.
 */
class KineticsReactionSimulationAdapter(
  initialReaction: ChemicalReactionDefinition = ReactionCatalog.haberBoschAmmonia,
  private val scope: CoroutineScope? = null
) : GenericChemistrySimulationState {

  private val simulator = ChemicalReactionSimulator(initialReaction)

  override val simulationTitle: String
    get() = currentReaction.title

  override val reactionEquation: String
    get() = currentReaction.equationString

  override val reactionTypeDisplayName: String
    get() = currentReaction.type.displayName

  override val description: String
    get() = currentReaction.description

  private var currentReaction: ChemicalReactionDefinition = initialReaction
  private var currentTempK: Double = 298.15
  private var currentPressureAtm: Double = 1.0
  private var currentVolumeL: Double = 1.0
  private var currentEaKj: Double = initialReaction.activationEnergyEaKj

  private val reactantMolesConfig = mutableMapOf<String, Double>()

  private val _visualState = MutableStateFlow(createInitialVisualState(initialReaction))
  override val visualState: StateFlow<ReactionVisualState> = _visualState.asStateFlow()

  private val _parameters = MutableStateFlow<List<SimulationParameter>>(emptyList())
  override val parameters: StateFlow<List<SimulationParameter>> = _parameters.asStateFlow()

  private val _speciesTelemetry = MutableStateFlow<List<SpeciesTelemetry>>(emptyList())
  override val speciesTelemetry: StateFlow<List<SpeciesTelemetry>> = _speciesTelemetry.asStateFlow()

  private val _isRunning = MutableStateFlow(false)
  override val isRunning: StateFlow<Boolean> = _isRunning.asStateFlow()

  private val _timeElapsed = MutableStateFlow(0.0)
  override val timeElapsedSeconds: StateFlow<Double> = _timeElapsed.asStateFlow()

  private var loopJob: Job? = null

  init {
    loadReaction(initialReaction)
  }

  fun loadReaction(reaction: ChemicalReactionDefinition) {
    currentReaction = reaction
    currentTempK = 298.15
    currentPressureAtm = 1.0
    currentVolumeL = 1.0
    currentEaKj = reaction.activationEnergyEaKj

    reactantMolesConfig.clear()
    for (r in reaction.reactants) {
      reactantMolesConfig[r.formula] = r.coefficient.toDouble() * 2.0
    }

    simulator.loadReaction(
      reaction = reaction,
      reactantAmountsMoles = reactantMolesConfig,
      temperatureK = currentTempK,
      volumeL = currentVolumeL
    )

    rebuildParameters()
    syncWithSimulator()
  }

  override fun play() {
    _isRunning.value = true
    if (scope != null && (loopJob == null || loopJob?.isActive == false)) {
      loopJob = scope.launch {
        while (_isRunning.value) {
          step(0.15)
          delay(80)
        }
      }
    }
  }

  override fun pause() {
    _isRunning.value = false
    loopJob?.cancel()
  }

  override fun step(deltaTimeSeconds: Double) {
    simulator.step(deltaTimeSeconds)
    syncWithSimulator()
  }

  override fun reset() {
    pause()
    simulator.loadReaction(
      reaction = currentReaction,
      reactantAmountsMoles = reactantMolesConfig,
      temperatureK = currentTempK,
      volumeL = currentVolumeL
    )
    syncWithSimulator()
  }

  override fun setParameter(parameterId: String, newValue: Double) {
    when (parameterId) {
      "param_temp" -> {
        currentTempK = newValue.coerceIn(200.0, 900.0)
        simulator.setTemperature(currentTempK)
      }
      "param_pressure" -> {
        currentPressureAtm = newValue.coerceIn(0.2, 10.0)
        simulator.setPressure(currentPressureAtm)
      }
      "param_volume" -> {
        currentVolumeL = newValue.coerceIn(0.1, 5.0)
        simulator.setVolume(currentVolumeL)
      }
      "param_ea" -> {
        currentEaKj = newValue.coerceIn(10.0, 150.0)
        currentReaction = currentReaction.copy(activationEnergyEaKj = currentEaKj)
      }
      else -> {
        if (parameterId.startsWith("param_reactant_")) {
          val formula = parameterId.removePrefix("param_reactant_")
          reactantMolesConfig[formula] = newValue.coerceIn(0.01, 10.0)
          simulator.loadReaction(
            reaction = currentReaction,
            reactantAmountsMoles = reactantMolesConfig,
            temperatureK = currentTempK,
            volumeL = currentVolumeL
          )
        }
      }
    }
    rebuildParameters()
    syncWithSimulator()
  }

  private fun rebuildParameters() {
    val paramList = mutableListOf<SimulationParameter>()

    // 1. Thermodynamics: Temperature
    paramList.add(
      SimulationParameter(
        id = "param_temp",
        name = "Reaction Temperature",
        unit = "K",
        currentValue = currentTempK,
        minValue = 200.0,
        maxValue = 900.0,
        step = 5.0,
        category = ParameterCategory.THERMODYNAMICS,
        description = "Adjusts thermal kinetic energy and shifts equilibrium yields via Arrhenius and van 't Hoff equations.",
        onValueChange = { setParameter("param_temp", it) }
      )
    )

    // 2. Physical Chamber: Pressure & Volume
    paramList.add(
      SimulationParameter(
        id = "param_pressure",
        name = "Chamber Pressure",
        unit = "atm",
        currentValue = currentPressureAtm,
        minValue = 0.2,
        maxValue = 10.0,
        step = 0.1,
        category = ParameterCategory.PHYSICAL_CHAMBER,
        description = "Controls gas phase compression, influencing molecular collision rates and Le Chatelier equilibrium shifts.",
        onValueChange = { setParameter("param_pressure", it) }
      )
    )

    paramList.add(
      SimulationParameter(
        id = "param_volume",
        name = "Vessel Volume",
        unit = "L",
        currentValue = currentVolumeL,
        minValue = 0.1,
        maxValue = 5.0,
        step = 0.05,
        category = ParameterCategory.PHYSICAL_CHAMBER,
        description = "Dilutes or concentrates all species; lower volume multiplies molar collision frequencies.",
        onValueChange = { setParameter("param_volume", it) }
      )
    )

    // 3. Kinetics: Activation Energy barrier
    paramList.add(
      SimulationParameter(
        id = "param_ea",
        name = "Activation Energy (Ea)",
        unit = "kJ/mol",
        currentValue = currentEaKj,
        minValue = 10.0,
        maxValue = 150.0,
        step = 1.0,
        category = ParameterCategory.KINETICS,
        description = "Height of the transition state activation barrier; catalytic lowering accelerates forward and reverse rates.",
        onValueChange = { setParameter("param_ea", it) }
      )
    )

    // 4. Reagent Feeds: Reactant initial amounts
    for (r in currentReaction.reactants) {
      val moles = reactantMolesConfig[r.formula] ?: (r.coefficient.toDouble() * 2.0)
      paramList.add(
        SimulationParameter(
          id = "param_reactant_${r.formula}",
          name = "${r.name} Feed [${r.formula}]",
          unit = "mol",
          currentValue = moles,
          minValue = 0.1,
          maxValue = 10.0,
          step = 0.1,
          category = ParameterCategory.REAGENT_FEED,
          description = "Initial stoichiometric feed quantity of ${r.name} (${r.formula}).",
          onValueChange = { setParameter("param_reactant_${r.formula}", it) }
        )
      )
    }

    _parameters.value = paramList
  }

  private fun syncWithSimulator() {
    val snapshot = simulator.snapshot.value
    _timeElapsed.value = snapshot.timeElapsedSeconds

    // Species Telemetry mapping
    val telemetryList = mutableListOf<SpeciesTelemetry>()
    for (r in currentReaction.reactants) {
      val currMoles = snapshot.speciesMoles[r.formula] ?: 0.0
      val conc = snapshot.speciesConcentrationsMolar[r.formula] ?: 0.0
      val initMoles = reactantMolesConfig[r.formula] ?: (r.coefficient.toDouble() * 2.0)
      telemetryList.add(
        SpeciesTelemetry(
          formula = r.formula,
          name = r.name,
          role = SubstanceRole.REACTANT,
          phase = r.phase,
          concentrationMolar = conc,
          currentMoles = currMoles,
          initialMoles = initMoles,
          color = if (r.color != Color.Transparent) r.color else Color(0xFF38BDF8)
        )
      )
    }

    for (p in currentReaction.products) {
      val currMoles = snapshot.speciesMoles[p.formula] ?: 0.0
      val conc = snapshot.speciesConcentrationsMolar[p.formula] ?: 0.0
      val theoreticalMaxMoles = (reactantMolesConfig.values.minOrNull() ?: 2.0) * p.coefficient
      telemetryList.add(
        SpeciesTelemetry(
          formula = p.formula,
          name = p.name,
          role = SubstanceRole.PRODUCT,
          phase = p.phase,
          concentrationMolar = conc,
          currentMoles = currMoles,
          initialMoles = theoreticalMaxMoles,
          color = if (p.color != Color.Transparent) p.color else Color(0xFF10B981)
        )
      )
    }
    _speciesTelemetry.value = telemetryList

    // Reaction Visual State mapping
    val progress = (snapshot.conversionPercent / 100.0).toFloat().coerceIn(0f, 1f)
    val effervescence = if (currentReaction.products.any { it.phase == SubstancePhase.GAS }) {
      (snapshot.netRate * 4.0).toFloat().coerceIn(0f, 1f)
    } else 0f

    val precipitateSediment = if (snapshot.precipitateGrams > 0.0) {
      (snapshot.precipitateGrams / 5.0).toFloat().coerceIn(0f, 1f)
    } else 0f

    val precipitateCol = currentReaction.products.find { it.phase == SubstancePhase.SOLID }?.color
      ?: Color.White

    val thermalGlow = if (snapshot.temperatureKelvin > 310.0) {
      ((snapshot.temperatureKelvin - 310.0) / 300.0).toFloat().coerceIn(0f, 1f)
    } else 0f

    val pistonHeight = (1.0 - (snapshot.pressureAtm / 12.0)).toFloat().coerceIn(0.2f, 0.95f)

    val simStatus = when {
      snapshot.thermalAlert != null -> ReactionSimulationStatus.THERMAL_RUNAWAY_WARNING
      snapshot.isEquilibrium -> ReactionSimulationStatus.EQUILIBRIUM_REACHED
      snapshot.isComplete -> ReactionSimulationStatus.REACTANTS_DEPLETED
      _isRunning.value -> ReactionSimulationStatus.RUNNING
      else -> ReactionSimulationStatus.PAUSED
    }

    val activePhasesSet = (currentReaction.reactants.map { it.phase } + currentReaction.products.map { it.phase }).toSet()

    _visualState.value = ReactionVisualState(
      progressFraction = progress,
      status = simStatus,
      solutionColor = snapshot.currentSolutionColor,
      targetColor = currentReaction.products.firstOrNull()?.color ?: Color(0xFF0284C7),
      turbidity = (precipitateSediment * 1.5f).coerceIn(0f, 1f),
      effervescenceIntensity = effervescence,
      precipitateSedimentFraction = precipitateSediment,
      precipitateColor = precipitateCol,
      temperatureKelvin = snapshot.temperatureKelvin,
      thermalGlowRatio = thermalGlow,
      vesselVolumeLiters = snapshot.volumeLiters,
      pressureAtm = snapshot.pressureAtm,
      pistonHeightNormalized = pistonHeight,
      isExothermic = currentReaction.isExothermic,
      activePhases = activePhasesSet,
      activeObservationEvents = snapshot.observationEvents,
      safetyAlert = snapshot.thermalAlert
    )
  }

  private fun createInitialVisualState(reaction: ChemicalReactionDefinition): ReactionVisualState {
    return ReactionVisualState(
      progressFraction = 0f,
      status = ReactionSimulationStatus.READY,
      solutionColor = Color(0x3338BDF8),
      targetColor = reaction.products.firstOrNull()?.color ?: Color(0xFF0284C7),
      turbidity = 0f,
      effervescenceIntensity = 0f,
      precipitateSedimentFraction = 0f,
      temperatureKelvin = 298.15,
      pressureAtm = 1.0,
      vesselVolumeLiters = 1.0,
      activePhases = (reaction.reactants.map { it.phase } + reaction.products.map { it.phase }).toSet()
    )
  }
}
