package com.example.engine

import androidx.compose.ui.graphics.Color
import com.example.engine.model.ChemicalReactionState
import com.example.engine.model.InteractionEventType
import com.example.engine.model.KineticsParameters
import com.example.engine.model.ReactionSimulationStatus
import com.example.engine.model.ReactionSubstance
import com.example.engine.model.SimulationTelemetryPoint
import com.example.engine.model.SubstanceInteractionEvent
import com.example.engine.model.SubstancePhase
import com.example.engine.model.SubstanceRole
import com.example.engine.model.ThermodynamicState
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.exp
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.sqrt

/**
 * Controller responsible for managing the continuous physical and chemical simulation state
 * of chemical reactions.
 *
 * It provides:
 * - Numerical integration of chemical kinetics (Arrhenius rate laws, reaction orders)
 * - Substance interactions (stoichiometric consumption, product generation, precipitation, gas effervescence)
 * - Thermodynamic state evolution (enthalpy release, Newton's law of cooling, external heating)
 * - Pressure and Boyle/Gay-Lussac collision frequency scaling
 * - Dynamic equilibrium detection (Q vs Keq, forward vs reverse rate convergence)
 * - Reactive StateFlow exposure for Compose UI observation and control
 */
class ChemicalReactionSimulationController(
  initialState: ChemicalReactionState = createHaberBoschPreset()
) {
  companion object {
    const val GAS_CONSTANT_R = 8.31446261815324 // J / (mol * K)
    const val AMBIENT_TEMPERATURE_KELVIN = 295.15 // 22.0 °C
    const val STANDARD_PRESSURE_ATM = 1.0
    const val NEWTON_COOLING_COEFFICIENT = 0.035 // s^-1
    const val HEATING_RATE_MAX_K_PER_SEC = 18.0   // K/s at 100% flame power
    const val MAX_TELEMETRY_POINTS = 120
  }

  private val _reactionState = MutableStateFlow(initialState)
  val reactionState: StateFlow<ChemicalReactionState> = _reactionState.asStateFlow()

  private var simulationJob: Job? = null
  private var isPaused: Boolean = false

  init {
    // Initial calculation of kinetics and thermodynamic equilibrium
    updateKineticsAndThermodynamics(_reactionState.value)
  }

  // =========================================================================
  // SIMULATION LIFECYCLE CONTROLS
  // =========================================================================

  /**
   * Starts or resumes the automated periodic simulation ticker coroutine.
   */
  fun start(scope: CoroutineScope, tickIntervalMillis: Long = 50L) {
    if (simulationJob?.isActive == true && !isPaused) return

    isPaused = false
    _reactionState.value = _reactionState.value.copy(status = ReactionSimulationStatus.RUNNING)

    simulationJob?.cancel()
    simulationJob = scope.launch {
      val deltaSeconds = (tickIntervalMillis / 1000.0)
      while (isActive) {
        if (!isPaused && _reactionState.value.status == ReactionSimulationStatus.RUNNING) {
          val scaledDelta = deltaSeconds * _reactionState.value.simulationSpeedMultiplier
          step(scaledDelta)
        }
        delay(tickIntervalMillis)
      }
    }
  }

  /**
   * Pauses the automated simulation.
   */
  fun pause() {
    isPaused = true
    if (_reactionState.value.status == ReactionSimulationStatus.RUNNING) {
      _reactionState.value = _reactionState.value.copy(status = ReactionSimulationStatus.PAUSED)
    }
  }

  /**
   * Resumes the paused simulation.
   */
  fun resume() {
    isPaused = false
    if (_reactionState.value.status == ReactionSimulationStatus.PAUSED) {
      _reactionState.value = _reactionState.value.copy(status = ReactionSimulationStatus.RUNNING)
    }
  }

  /**
   * Resets the simulation to the initial configuration of the current reaction preset.
   */
  fun reset() {
    val current = _reactionState.value
    val resetSubstances = current.substances.map {
      it.copy(
        currentConcentrationMolar = it.initialConcentrationMolar,
        currentMoles = it.initialConcentrationMolar * current.thermodynamics.volumeLiters
      )
    }

    val resetThermo = current.thermodynamics.copy(
      temperatureKelvin = 298.15,
      pressureAtm = 1.0,
      externalHeatSourceActive = false,
      heatSourcePowerRatio = 0.0
    )

    _reactionState.value = current.copy(
      substances = resetSubstances,
      thermodynamics = resetThermo,
      status = ReactionSimulationStatus.READY,
      elapsedTimeSeconds = 0.0,
      extentOfReactionMoles = 0.0,
      conversionPercent = 0.0,
      hasPrecipitate = false,
      isEffervescing = false,
      recentInteractions = emptyList(),
      telemetryHistory = emptyList(),
      safetyWarning = null
    )

    updateKineticsAndThermodynamics(_reactionState.value)
  }

  // =========================================================================
  // PARAMETER SLIDER AND INTERACTIVE ADJUSTMENTS
  // =========================================================================

  /**
   * Adjusts temperature in Kelvin in real time.
   */
  fun setTemperature(tempKelvin: Double) {
    val clampedTemp = tempKelvin.coerceIn(150.0, 1000.0)
    val current = _reactionState.value
    val newThermo = current.thermodynamics.copy(temperatureKelvin = clampedTemp)
    _reactionState.value = current.copy(thermodynamics = newThermo)
    updateKineticsAndThermodynamics(_reactionState.value)
  }

  /**
   * Adjusts temperature by relative delta in Kelvin.
   */
  fun adjustTemperature(deltaKelvin: Double) {
    setTemperature(_reactionState.value.thermodynamics.temperatureKelvin + deltaKelvin)
  }

  /**
   * Adjusts reaction vessel pressure in atmospheres in real time.
   */
  fun setPressure(pressureAtm: Double) {
    val clampedPressure = pressureAtm.coerceIn(0.1, 60.0)
    val current = _reactionState.value
    val newThermo = current.thermodynamics.copy(pressureAtm = clampedPressure)
    _reactionState.value = current.copy(thermodynamics = newThermo)
    updateKineticsAndThermodynamics(_reactionState.value)
  }

  /**
   * Sets external heat source (e.g. Bunsen burner / heating mantle).
   */
  fun setExternalHeatSource(active: Boolean, powerRatio: Double = 1.0) {
    val current = _reactionState.value
    val newThermo = current.thermodynamics.copy(
      externalHeatSourceActive = active,
      heatSourcePowerRatio = powerRatio.coerceIn(0.0, 1.0)
    )
    _reactionState.value = current.copy(thermodynamics = newThermo)
  }

  /**
   * Updates catalyst concentration and recalculates effective activation barrier.
   */
  fun setCatalystConcentration(catalystId: String, concentrationMolar: Double) {
    val current = _reactionState.value
    val updatedSubstances = current.substances.map {
      if (it.id == catalystId && it.role == SubstanceRole.CATALYST) {
        it.copy(currentConcentrationMolar = max(0.0, concentrationMolar))
      } else it
    }
    _reactionState.value = current.copy(substances = updatedSubstances)
    updateKineticsAndThermodynamics(_reactionState.value)
  }

  /**
   * Sets the simulation time speed multiplier (0.25x to 10.0x).
   */
  fun setSpeedMultiplier(multiplier: Double) {
    _reactionState.value = _reactionState.value.copy(
      simulationSpeedMultiplier = multiplier.coerceIn(0.1, 10.0)
    )
  }

  /**
   * Dynamically injects an additional chemical substance into the vessel during simulation.
   */
  fun addSubstance(substance: ReactionSubstance) {
    val current = _reactionState.value
    val existingIndex = current.substances.indexOfFirst { it.id == substance.id }

    val updatedSubstances = if (existingIndex >= 0) {
      current.substances.toMutableList().apply {
        val existing = this[existingIndex]
        this[existingIndex] = existing.copy(
          currentConcentrationMolar = existing.currentConcentrationMolar + substance.currentConcentrationMolar,
          currentMoles = existing.currentMoles + substance.currentMoles
        )
      }
    } else {
      current.substances + substance
    }

    val event = SubstanceInteractionEvent(
      timestampSeconds = current.elapsedTimeSeconds,
      title = "Added ${substance.name}",
      description = "Introduced ${String.format("%.2f M", substance.currentConcentrationMolar)} ${substance.formula} into reaction medium.",
      type = if (substance.role == SubstanceRole.CATALYST) InteractionEventType.CATALYTIC_ACCELERATION else InteractionEventType.NEUTRALIZATION
    )

    _reactionState.value = current.copy(
      substances = updatedSubstances,
      recentInteractions = (listOf(event) + current.recentInteractions).take(20)
    )

    updateKineticsAndThermodynamics(_reactionState.value)
  }

  // =========================================================================
  // NUMERICAL SIMULATION INTEGRATION STEP (Δt)
  // =========================================================================

  /**
   * Advances the simulation by delta seconds.
   * Performs continuous numeric integration of reaction kinetics, thermodynamic
   * heat dissipation, and substance interactions.
   */
  fun step(deltaTimeSeconds: Double) {
    if (deltaTimeSeconds <= 0.0) return

    val state = _reactionState.value
    val thermo = state.thermodynamics
    val kinetics = state.kinetics

    // 1. Calculate Arrhenius Rate Constants and Reaction Velocities
    val (rateKForward, rateKReverse, effectiveEa) = calculateRateConstants(state)

    // 2. Compute Forward and Reverse Reaction Rates
    var forwardRate = rateKForward
    var hasExhaustedReactants = false

    val reactants = state.substances.filter { it.role == SubstanceRole.REACTANT }
    val products = state.substances.filter { it.role == SubstanceRole.PRODUCT }

    for (reactant in reactants) {
      if (reactant.currentConcentrationMolar <= 1e-6) {
        hasExhaustedReactants = true
      }
      val factor = reactant.currentConcentrationMolar.coerceAtLeast(0.0).pow(reactant.reactionOrder)
      forwardRate *= factor
    }

    var reverseRate = rateKReverse
    for (product in products) {
      val factor = product.currentConcentrationMolar.coerceAtLeast(0.0).pow(product.reactionOrder)
      reverseRate *= factor
    }

    if (hasExhaustedReactants) {
      forwardRate = 0.0
    }

    val netRate = forwardRate - reverseRate
    val volumeL = thermo.volumeLiters
    val rawDeltaExtent = netRate * volumeL * deltaTimeSeconds

    // Physically bound extent of reaction by available reactant/product moles to prevent numeric instability
    val maxExtentForward = reactants.minOfOrNull { it.currentMoles / it.stoichiometricCoefficient.coerceAtLeast(1) } ?: 0.0
    val maxExtentReverse = products.minOfOrNull { it.currentMoles / it.stoichiometricCoefficient.coerceAtLeast(1) } ?: 0.0
    val deltaExtentMoles = rawDeltaExtent.coerceIn(-maxExtentReverse * 0.90, maxExtentForward * 0.90)

    // 3. Update Substance Concentrations & Moles
    val newInteractions = mutableListOf<SubstanceInteractionEvent>()
    var updatedHasPrecipitate = state.hasPrecipitate
    var updatedPrecipitateName = state.precipitateName
    var updatedIsEffervescing = state.isEffervescing
    var updatedGasName = state.gasEvolvedName

    val updatedSubstances = state.substances.map { substance ->
      when (substance.role) {
        SubstanceRole.REACTANT -> {
          val moleChange = -substance.stoichiometricCoefficient * deltaExtentMoles
          val newMoles = max(0.0, substance.currentMoles + moleChange)
          val newConc = newMoles / volumeL

          if (substance.currentMoles > 1e-5 && newMoles <= 1e-5) {
            newInteractions.add(
              SubstanceInteractionEvent(
                timestampSeconds = state.elapsedTimeSeconds,
                title = "Reactant Depleted",
                description = "${substance.name} (${substance.formula}) has been fully consumed.",
                type = InteractionEventType.LIMITING_REAGENT_DEPLETED
              )
            )
          }

          substance.copy(
            currentMoles = newMoles,
            currentConcentrationMolar = newConc
          )
        }
        SubstanceRole.PRODUCT -> {
          val moleChange = substance.stoichiometricCoefficient * deltaExtentMoles
          val newMoles = max(0.0, substance.currentMoles + moleChange)
          val newConc = newMoles / volumeL

          // Check for phase transitions (Precipitation / Gas effervescence)
          if (substance.phase == SubstancePhase.SOLID && newMoles > 1e-6 && !updatedHasPrecipitate) {
            updatedHasPrecipitate = true
            updatedPrecipitateName = substance.name
            newInteractions.add(
              SubstanceInteractionEvent(
                timestampSeconds = state.elapsedTimeSeconds,
                title = "Precipitate Formed",
                description = "Insoluble crystals of ${substance.name} (${substance.formula}) precipitated from solution.",
                type = InteractionEventType.PRECIPITATION
              )
            )
          }

          if (substance.phase == SubstancePhase.GAS && newMoles > 1e-6 && !updatedIsEffervescing) {
            updatedIsEffervescing = true
            updatedGasName = substance.formula
            newInteractions.add(
              SubstanceInteractionEvent(
                timestampSeconds = state.elapsedTimeSeconds,
                title = "Gas Evolution",
                description = "Effervescent bubbling of gaseous ${substance.name} (${substance.formula}) observed.",
                type = InteractionEventType.GAS_EVOLUTION
              )
            )
          }

          substance.copy(
            currentMoles = newMoles,
            currentConcentrationMolar = newConc
          )
        }
        else -> substance // Catalysts, solvents, spectators unaffected
      }
    }

    // 4. Update Temperature (Thermochemistry Enthalpy + Heat Transfer)
    var newTempKelvin = thermo.temperatureKelvin
    // Enthalpy released: -ΔH * moles reacted
    if (deltaExtentMoles != 0.0) {
      val enthalpyJoules = -thermo.standardEnthalpyChangeKj * 1000.0 * deltaExtentMoles
      val deltaTempFromReaction = enthalpyJoules / thermo.heatCapacityJPerKelvin
      newTempKelvin += deltaTempFromReaction
    }

    // External heat source input
    if (thermo.externalHeatSourceActive) {
      newTempKelvin += HEATING_RATE_MAX_K_PER_SEC * thermo.heatSourcePowerRatio * deltaTimeSeconds
    }

    // Newton's law of ambient cooling
    val tempDiff = newTempKelvin - AMBIENT_TEMPERATURE_KELVIN
    newTempKelvin -= NEWTON_COOLING_COEFFICIENT * tempDiff * deltaTimeSeconds
    newTempKelvin = newTempKelvin.coerceIn(150.0, 950.0)

    // 4.5. Dynamic Phase Change Evaluation via ReactionKineticsEngine
    val previousPhases = state.substances.associate { it.id to it.phase }
    val (phaseUpdatedSubstances, phaseEvents) = ReactionKineticsEngine.evaluatePhaseChanges(
      substances = updatedSubstances,
      temperatureK = newTempKelvin,
      pressureAtm = thermo.pressureAtm,
      previousPhases = previousPhases,
      timestampSeconds = state.elapsedTimeSeconds
    )

    for (pEvent in phaseEvents) {
      newInteractions.add(
        SubstanceInteractionEvent(
          timestampSeconds = state.elapsedTimeSeconds,
          title = "Phase: ${pEvent.transitionType.displayName}",
          description = pEvent.description,
          type = InteractionEventType.PHASE_CHANGE
        )
      )
      if (pEvent.toPhase == SubstancePhase.GAS) {
        updatedIsEffervescing = true
        updatedGasName = pEvent.formula
      }
      if (pEvent.toPhase == SubstancePhase.SOLID && pEvent.fromPhase != SubstancePhase.SOLID) {
        updatedHasPrecipitate = true
        updatedPrecipitateName = pEvent.name
      }
    }

    // 5. Calculate Conversion, Molar Ratios & Reaction Quotient
    val currentMolarAnalysis = ReactionKineticsEngine.calculateMolarRatios(
      reactants = phaseUpdatedSubstances.filter { it.role == SubstanceRole.REACTANT },
      products = phaseUpdatedSubstances.filter { it.role == SubstanceRole.PRODUCT },
      currentExtentMoles = state.extentOfReactionMoles + deltaExtentMoles
    )

    val initialReactant = state.substances.firstOrNull { it.role == SubstanceRole.REACTANT }
    val currentReactant = phaseUpdatedSubstances.firstOrNull { it.role == SubstanceRole.REACTANT }
    val conversionPercent = if (initialReactant != null && initialReactant.initialConcentrationMolar > 0.0) {
      val consumed = initialReactant.initialConcentrationMolar - (currentReactant?.currentConcentrationMolar ?: 0.0)
      ((consumed / initialReactant.initialConcentrationMolar) * 100.0).coerceIn(0.0, 100.0)
    } else 0.0

    // Compute reaction quotient Q
    var prodTerm = 1.0
    for (p in phaseUpdatedSubstances.filter { it.role == SubstanceRole.PRODUCT }) {
      prodTerm *= max(1e-6, p.currentConcentrationMolar).pow(p.stoichiometricCoefficient.toDouble())
    }
    var reactTerm = 1.0
    for (r in phaseUpdatedSubstances.filter { it.role == SubstanceRole.REACTANT }) {
      reactTerm *= max(1e-6, r.currentConcentrationMolar).pow(r.stoichiometricCoefficient.toDouble())
    }
    val reactionQuotientQ = prodTerm / reactTerm

    // Equilibrium Constant van 't Hoff shift
    val kEq = calculateEquilibriumConstant(thermo.standardEnthalpyChangeKj, newTempKelvin)
    val isEquilibrium = Math.abs(forwardRate - reverseRate) < 1e-4 && forwardRate > 1e-6

    // 6. Evaluate Operational Status & Safety
    val safetyWarning: String?
    val newStatus = when {
      newTempKelvin >= 750.0 && thermo.isExothermic -> {
        safetyWarning = "CRITICAL: Thermal runaway alert! Temperature exceeding 750 K."
        ReactionSimulationStatus.THERMAL_RUNAWAY_WARNING
      }
      thermo.pressureAtm >= 48.0 -> {
        safetyWarning = "CRITICAL: Autoclave pressure approaching burst limit (P ≥ 48 atm)."
        ReactionSimulationStatus.OVERPRESSURE_SHUTDOWN
      }
      isEquilibrium -> {
        safetyWarning = null
        ReactionSimulationStatus.EQUILIBRIUM_REACHED
      }
      hasExhaustedReactants && forwardRate == 0.0 -> {
        safetyWarning = null
        ReactionSimulationStatus.REACTANTS_DEPLETED
      }
      else -> {
        safetyWarning = null
        if (state.status == ReactionSimulationStatus.RUNNING) ReactionSimulationStatus.RUNNING else state.status
      }
    }

    // 7. Update Telemetry History
    val newTime = state.elapsedTimeSeconds + deltaTimeSeconds
    val telemetryPoint = SimulationTelemetryPoint(
      timeSeconds = newTime,
      temperatureKelvin = newTempKelvin,
      pressureAtm = thermo.pressureAtm,
      reactionRate = netRate,
      reactantConcentration = currentReactant?.currentConcentrationMolar ?: 0.0,
      productConcentration = phaseUpdatedSubstances.firstOrNull { it.role == SubstanceRole.PRODUCT }?.currentConcentrationMolar ?: 0.0,
      yieldPercent = conversionPercent
    )
    val updatedTelemetry = (state.telemetryHistory + telemetryPoint).takeLast(MAX_TELEMETRY_POINTS)

    // 8. Update Solution Visual Attributes (Color & Turbidity)
    val (newColor, newTurbidity) = calculateSolutionAppearance(phaseUpdatedSubstances, updatedHasPrecipitate)

    // Commit updated state
    val updatedKinetics = kinetics.copy(
      rateConstantK = rateKForward,
      reverseRateConstantK = rateKReverse,
      forwardRate = forwardRate,
      reverseRate = reverseRate,
      netReactionRate = netRate,
      activationEnergyJoules = effectiveEa,
      boltzmannActivationFraction = exp(-effectiveEa / (GAS_CONSTANT_R * newTempKelvin)),
      collisionFrequencyZ = (thermo.pressureAtm / STANDARD_PRESSURE_ATM) * sqrt(newTempKelvin / 298.15)
    )

    val updatedThermo = thermo.copy(
      temperatureKelvin = newTempKelvin,
      equilibriumConstantKeq = kEq,
      reactionQuotientQ = reactionQuotientQ,
      equilibriumYieldPercent = calculateEquilibriumYieldPercent(kEq, thermo.pressureAtm, thermo.isExothermic)
    )

    _reactionState.value = state.copy(
      substances = phaseUpdatedSubstances,
      thermodynamics = updatedThermo,
      kinetics = updatedKinetics,
      status = newStatus,
      elapsedTimeSeconds = newTime,
      extentOfReactionMoles = state.extentOfReactionMoles + deltaExtentMoles,
      limitingReactantId = currentMolarAnalysis.limitingReactantId,
      conversionPercent = conversionPercent,
      hasPrecipitate = updatedHasPrecipitate,
      precipitateName = updatedPrecipitateName,
      isEffervescing = updatedIsEffervescing,
      gasEvolvedName = updatedGasName,
      solutionColor = newColor,
      solutionTurbidity = newTurbidity,
      recentInteractions = (newInteractions + state.recentInteractions).take(20),
      telemetryHistory = updatedTelemetry,
      safetyWarning = safetyWarning,
      molarRatioAnalysis = currentMolarAnalysis,
      phaseChangeHistory = (phaseEvents + state.phaseChangeHistory).take(20)
    )
  }

  // =========================================================================
  // PRESET REACTION BUILDERS
  // =========================================================================

  fun loadHaberBoschPreset() {
    _reactionState.value = createHaberBoschPreset()
    updateKineticsAndThermodynamics(_reactionState.value)
  }

  fun loadPeroxideDecompositionPreset() {
    _reactionState.value = createPeroxideDecompositionPreset()
    updateKineticsAndThermodynamics(_reactionState.value)
  }

  fun loadEsterificationPreset() {
    _reactionState.value = createEsterificationPreset()
    updateKineticsAndThermodynamics(_reactionState.value)
  }

  fun loadNO2DimerizationPreset() {
    _reactionState.value = createNO2DimerizationPreset()
    updateKineticsAndThermodynamics(_reactionState.value)
  }

  fun loadGoldenRainPreset() {
    _reactionState.value = createGoldenRainPreset()
    updateKineticsAndThermodynamics(_reactionState.value)
  }

  fun loadCustomReaction(state: ChemicalReactionState) {
    _reactionState.value = state
    updateKineticsAndThermodynamics(_reactionState.value)
  }

  // =========================================================================
  // INTERNAL KINETIC & THERMODYNAMIC MATHEMATICAL HELPERS
  // =========================================================================

  private fun updateKineticsAndThermodynamics(state: ChemicalReactionState) {
    val (kFwd, kRev, effEa) = calculateRateConstants(state)
    val thermo = state.thermodynamics
    val kEq = calculateEquilibriumConstant(thermo.standardEnthalpyChangeKj, thermo.temperatureKelvin)

    val updatedKinetics = state.kinetics.copy(
      rateConstantK = kFwd,
      reverseRateConstantK = kRev,
      activationEnergyJoules = effEa,
      boltzmannActivationFraction = exp(-effEa / (GAS_CONSTANT_R * thermo.temperatureKelvin)),
      collisionFrequencyZ = (thermo.pressureAtm / STANDARD_PRESSURE_ATM) * sqrt(thermo.temperatureKelvin / 298.15)
    )

    val updatedThermo = thermo.copy(
      equilibriumConstantKeq = kEq,
      equilibriumYieldPercent = calculateEquilibriumYieldPercent(kEq, thermo.pressureAtm, thermo.isExothermic)
    )

    val molarAnalysis = ReactionKineticsEngine.calculateMolarRatios(
      reactants = state.substances.filter { it.role == SubstanceRole.REACTANT },
      products = state.substances.filter { it.role == SubstanceRole.PRODUCT },
      currentExtentMoles = state.extentOfReactionMoles
    )

    _reactionState.value = state.copy(
      kinetics = updatedKinetics,
      thermodynamics = updatedThermo,
      molarRatioAnalysis = molarAnalysis,
      limitingReactantId = molarAnalysis.limitingReactantId
    )
  }

  private fun calculateRateConstants(state: ChemicalReactionState): Triple<Double, Double, Double> {
    val thermo = state.thermodynamics
    val kinetics = state.kinetics
    val t = thermo.temperatureKelvin

    // Catalyst reduction:
    val catalyst = state.substances.firstOrNull { it.role == SubstanceRole.CATALYST }
    val catalystM = catalyst?.currentConcentrationMolar ?: 0.0
    val catalystFactor = kinetics.catalystEfficiency * min(1.0, catalystM / 1.0)
    val effectiveEa = max(10000.0, kinetics.activationEnergyJoules * (1.0 - catalystFactor))

    // Forward Arrhenius Rate: k_f = A * exp(-Ea / RT)
    val exponentForward = -effectiveEa / (GAS_CONSTANT_R * t)
    val kForward = kinetics.preExponentialFactorA * exp(exponentForward)

    // Equilibrium constant K_eq via van 't Hoff relation
    val kEq = calculateEquilibriumConstant(thermo.standardEnthalpyChangeKj, t)
    val kReverse = if (kEq > 1e-9) kForward / kEq else 0.0

    return Triple(kForward, kReverse, effectiveEa)
  }

  private fun calculateEquilibriumConstant(deltaH_kJ: Double, tempK: Double): Double {
    // Reference standard state at 298.15 K
    val baseK = 80.0
    val deltaH_J = deltaH_kJ * 1000.0
    val exponent = (-deltaH_J / (GAS_CONSTANT_R * 2.5)) * ((1.0 / tempK) - (1.0 / 298.15))
    return (baseK * exp(exponent)).coerceIn(1e-4, 1e7)
  }

  private fun calculateEquilibriumYieldPercent(kEq: Double, pressureAtm: Double, isExothermic: Boolean): Double {
    val pressureFactor = (pressureAtm / 1.0).pow(0.35)
    val effectiveK = kEq * pressureFactor
    val rawYield = (effectiveK / (1.0 + effectiveK)) * 100.0
    return rawYield.coerceIn(1.0, 99.0)
  }

  private fun calculateSolutionAppearance(
    substances: List<ReactionSubstance>,
    hasPrecipitate: Boolean
  ): Pair<Color, Float> {
    var r = 0.15f
    var g = 0.55f
    var b = 0.85f
    var a = 0.20f
    var turbidity = if (hasPrecipitate) 0.75f else 0.0f

    for (substance in substances) {
      if (substance.color != Color.Transparent && substance.currentConcentrationMolar > 0.05) {
        val weight = min(1.0f, (substance.currentConcentrationMolar / 1.5).toFloat())
        r = (r * (1f - weight)) + (substance.color.red * weight)
        g = (g * (1f - weight)) + (substance.color.green * weight)
        b = (b * (1f - weight)) + (substance.color.blue * weight)
        a = max(a, substance.color.alpha)
        turbidity = max(turbidity, substance.turbidityContribution * weight)
      }
    }

    return Pair(Color(r, g, b, a), turbidity)
  }
}

// =========================================================================
// FACTORY PRESETS FOR STANDARDIZED CHEMICAL REACTIONS
// =========================================================================

fun createHaberBoschPreset(): ChemicalReactionState {
  return ChemicalReactionState(
    reactionId = "haber_bosch",
    title = "Haber-Bosch Ammonia Synthesis",
    balancedEquation = "N₂(g) + 3H₂(g) ⇌ 2NH₃(g)",
    substances = listOf(
      ReactionSubstance(
        id = "n2",
        name = "Nitrogen",
        formula = "N₂",
        role = SubstanceRole.REACTANT,
        phase = SubstancePhase.GAS,
        molarMassGPerMol = 28.01,
        initialConcentrationMolar = 1.0,
        currentConcentrationMolar = 1.0,
        currentMoles = 0.1,
        stoichiometricCoefficient = 1,
        reactionOrder = 1.0
      ),
      ReactionSubstance(
        id = "h2",
        name = "Hydrogen",
        formula = "H₂",
        role = SubstanceRole.REACTANT,
        phase = SubstancePhase.GAS,
        molarMassGPerMol = 2.02,
        initialConcentrationMolar = 3.0,
        currentConcentrationMolar = 3.0,
        currentMoles = 0.3,
        stoichiometricCoefficient = 3,
        reactionOrder = 1.0
      ),
      ReactionSubstance(
        id = "nh3",
        name = "Ammonia",
        formula = "NH₃",
        role = SubstanceRole.PRODUCT,
        phase = SubstancePhase.GAS,
        molarMassGPerMol = 17.03,
        initialConcentrationMolar = 0.0,
        currentConcentrationMolar = 0.0,
        currentMoles = 0.0,
        stoichiometricCoefficient = 2,
        reactionOrder = 1.0,
        color = Color(0x3306B6D4)
      ),
      ReactionSubstance(
        id = "fe_catalyst",
        name = "Iron-Potassium Catalyst",
        formula = "Fe/K₂O",
        role = SubstanceRole.CATALYST,
        phase = SubstancePhase.SOLID,
        molarMassGPerMol = 55.85,
        initialConcentrationMolar = 0.5,
        currentConcentrationMolar = 0.5,
        currentMoles = 0.05,
        stoichiometricCoefficient = 0
      )
    ),
    thermodynamics = ThermodynamicState(
      temperatureKelvin = 450.0,
      pressureAtm = 25.0,
      volumeLiters = 0.1,
      standardEnthalpyChangeKj = -92.4, // Exothermic
      standardEntropyChangeJPerK = -198.0,
      heatCapacityJPerKelvin = 418.4
    ),
    kinetics = KineticsParameters(
      activationEnergyJoules = 160000.0, // High uncatalyzed Ea
      preExponentialFactorA = 2.5e7,
      catalystEfficiency = 0.55
    ),
    solutionColor = Color(0x2506B6D4)
  )
}

fun createPeroxideDecompositionPreset(): ChemicalReactionState {
  return ChemicalReactionState(
    reactionId = "peroxide_decomposition",
    title = "Catalyzed Hydrogen Peroxide Decomposition",
    balancedEquation = "2H₂O₂(aq) → 2H₂O(l) + O₂(g)↑",
    substances = listOf(
      ReactionSubstance(
        id = "h2o2",
        name = "Hydrogen Peroxide",
        formula = "H₂O₂",
        role = SubstanceRole.REACTANT,
        phase = SubstancePhase.AQUEOUS,
        molarMassGPerMol = 34.01,
        initialConcentrationMolar = 2.0,
        currentConcentrationMolar = 2.0,
        currentMoles = 0.2,
        stoichiometricCoefficient = 2,
        reactionOrder = 1.0,
        color = Color(0x1538BDF8)
      ),
      ReactionSubstance(
        id = "h2o",
        name = "Water",
        formula = "H₂O",
        role = SubstanceRole.PRODUCT,
        phase = SubstancePhase.LIQUID,
        molarMassGPerMol = 18.02,
        initialConcentrationMolar = 0.0,
        currentConcentrationMolar = 0.0,
        currentMoles = 0.0,
        stoichiometricCoefficient = 2
      ),
      ReactionSubstance(
        id = "o2",
        name = "Oxygen Gas",
        formula = "O₂",
        role = SubstanceRole.PRODUCT,
        phase = SubstancePhase.GAS,
        molarMassGPerMol = 32.0,
        initialConcentrationMolar = 0.0,
        currentConcentrationMolar = 0.0,
        currentMoles = 0.0,
        stoichiometricCoefficient = 1
      ),
      ReactionSubstance(
        id = "mno2",
        name = "Manganese Dioxide",
        formula = "MnO₂",
        role = SubstanceRole.CATALYST,
        phase = SubstancePhase.SOLID,
        molarMassGPerMol = 86.94,
        initialConcentrationMolar = 0.5,
        currentConcentrationMolar = 0.5,
        currentMoles = 0.05,
        stoichiometricCoefficient = 0,
        color = Color(0x661E293B)
      )
    ),
    thermodynamics = ThermodynamicState(
      temperatureKelvin = 298.15,
      pressureAtm = 1.0,
      standardEnthalpyChangeKj = -196.0, // Highly exothermic
      standardEntropyChangeJPerK = 125.0
    ),
    kinetics = KineticsParameters(
      activationEnergyJoules = 42000.0,
      preExponentialFactorA = 5.0e6,
      catalystEfficiency = 0.65
    )
  )
}

fun createNO2DimerizationPreset(): ChemicalReactionState {
  return ChemicalReactionState(
    reactionId = "no2_dimerization",
    title = "Nitrogen Dioxide Dimerization Equilibrium",
    balancedEquation = "2NO₂(g, Brown) ⇌ N₂O₄(g, Colorless)",
    substances = listOf(
      ReactionSubstance(
        id = "no2",
        name = "Nitrogen Dioxide",
        formula = "NO₂",
        role = SubstanceRole.REACTANT,
        phase = SubstancePhase.GAS,
        molarMassGPerMol = 46.01,
        initialConcentrationMolar = 1.5,
        currentConcentrationMolar = 1.5,
        currentMoles = 0.15,
        stoichiometricCoefficient = 2,
        reactionOrder = 2.0,
        color = Color(0x889A3412) // Dark reddish brown
      ),
      ReactionSubstance(
        id = "n2o4",
        name = "Dinitrogen Tetroxide",
        formula = "N₂O₄",
        role = SubstanceRole.PRODUCT,
        phase = SubstancePhase.GAS,
        molarMassGPerMol = 92.01,
        initialConcentrationMolar = 0.0,
        currentConcentrationMolar = 0.0,
        currentMoles = 0.0,
        stoichiometricCoefficient = 1,
        reactionOrder = 1.0,
        color = Color(0x11FEF08A) // Pale straw/colorless
      )
    ),
    thermodynamics = ThermodynamicState(
      temperatureKelvin = 298.15,
      pressureAtm = 2.0,
      standardEnthalpyChangeKj = -57.2, // Exothermic
      standardEntropyChangeJPerK = -176.0
    ),
    kinetics = KineticsParameters(
      activationEnergyJoules = 54000.0,
      preExponentialFactorA = 3.5e6,
      catalystEfficiency = 0.0
    ),
    solutionColor = Color(0x779A3412)
  )
}

fun createEsterificationPreset(): ChemicalReactionState {
  return ChemicalReactionState(
    reactionId = "esterification",
    title = "Fischer Esterification",
    balancedEquation = "CH₃COOH(aq) + EtOH(aq) ⇌ EtOAc(aq) + H₂O(l)",
    substances = listOf(
      ReactionSubstance(
        id = "acetic_acid",
        name = "Acetic Acid",
        formula = "CH₃COOH",
        role = SubstanceRole.REACTANT,
        initialConcentrationMolar = 1.0,
        stoichiometricCoefficient = 1
      ),
      ReactionSubstance(
        id = "ethanol",
        name = "Ethanol",
        formula = "C₂H₅OH",
        role = SubstanceRole.REACTANT,
        initialConcentrationMolar = 1.0,
        stoichiometricCoefficient = 1
      ),
      ReactionSubstance(
        id = "ethyl_acetate",
        name = "Ethyl Acetate",
        formula = "CH₃COOC₂H₅",
        role = SubstanceRole.PRODUCT,
        initialConcentrationMolar = 0.0,
        stoichiometricCoefficient = 1
      ),
      ReactionSubstance(
        id = "water",
        name = "Water",
        formula = "H₂O",
        role = SubstanceRole.PRODUCT,
        initialConcentrationMolar = 0.0,
        stoichiometricCoefficient = 1
      )
    ),
    thermodynamics = ThermodynamicState(
      temperatureKelvin = 330.0,
      pressureAtm = 1.0,
      standardEnthalpyChangeKj = 3.8 // Slightly endothermic
    ),
    kinetics = KineticsParameters(
      activationEnergyJoules = 65000.0,
      preExponentialFactorA = 4.0e5,
      catalystEfficiency = 0.45
    )
  )
}

fun createGoldenRainPreset(): ChemicalReactionState {
  return ChemicalReactionState(
    reactionId = "golden_rain",
    title = "Lead(II) Iodide Precipitation (Golden Rain)",
    balancedEquation = "Pb(NO₃)₂(aq) + 2KI(aq) → PbI₂(s)↓ + 2KNO₃(aq)",
    substances = listOf(
      ReactionSubstance(
        id = "pb_no3_2",
        name = "Lead(II) Nitrate",
        formula = "Pb(NO₃)₂",
        role = SubstanceRole.REACTANT,
        initialConcentrationMolar = 0.5,
        stoichiometricCoefficient = 1
      ),
      ReactionSubstance(
        id = "ki",
        name = "Potassium Iodide",
        formula = "KI",
        role = SubstanceRole.REACTANT,
        initialConcentrationMolar = 1.0,
        stoichiometricCoefficient = 2
      ),
      ReactionSubstance(
        id = "pbi2",
        name = "Lead(II) Iodide",
        formula = "PbI₂",
        role = SubstanceRole.PRODUCT,
        phase = SubstancePhase.SOLID,
        initialConcentrationMolar = 0.0,
        stoichiometricCoefficient = 1,
        color = Color(0xFFFACC15), // Golden yellow
        turbidityContribution = 0.90f
      ),
      ReactionSubstance(
        id = "kno3",
        name = "Potassium Nitrate",
        formula = "KNO₃",
        role = SubstanceRole.PRODUCT,
        phase = SubstancePhase.AQUEOUS,
        initialConcentrationMolar = 0.0,
        stoichiometricCoefficient = 2
      )
    ),
    thermodynamics = ThermodynamicState(
      temperatureKelvin = 295.15,
      pressureAtm = 1.0,
      standardEnthalpyChangeKj = -61.2
    ),
    kinetics = KineticsParameters(
      activationEnergyJoules = 22000.0, // Very fast precipitation
      preExponentialFactorA = 8.0e6
    )
  )
}
