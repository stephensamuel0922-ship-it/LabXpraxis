package com.example.engine.reaction

import androidx.compose.ui.graphics.Color
import com.example.engine.model.SubstancePhase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlin.math.abs
import kotlin.math.exp
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.round

/**
 * Observable snapshot of a reaction simulation at a specific timestamp.
 */
data class ReactionSimulationSnapshot(
  val reaction: ChemicalReactionDefinition,
  val timeElapsedSeconds: Double = 0.0,
  val temperatureKelvin: Double = 298.15,
  val pressureAtm: Double = 1.0,
  val volumeLiters: Double = 1.0,
  val speciesMoles: Map<String, Double> = emptyMap(),
  val speciesConcentrationsMolar: Map<String, Double> = emptyMap(),
  val speciesMassesGrams: Map<String, Double> = emptyMap(),
  val extentOfReactionMoles: Double = 0.0,
  val conversionPercent: Double = 0.0,
  val forwardRate: Double = 0.0,
  val reverseRate: Double = 0.0,
  val netRate: Double = 0.0,
  val reactionQuotientQ: Double = 0.0,
  val currentKeq: Double = 1.0,
  val isEquilibrium: Boolean = false,
  val isComplete: Boolean = false,
  val precipitateGrams: Double = 0.0,
  val gasEvolvedLiters: Double = 0.0,
  val currentSolutionColor: Color = Color(0xFFE2E8F0),
  val observationEvents: List<String> = emptyList(),
  val thermalAlert: String? = null
) {
  val temperatureCelsius: Double
    get() = round((temperatureKelvin - 273.15) * 10.0) / 10.0

  val formattedTime: String
    get() = String.format("%.1f s", timeElapsedSeconds)
}

/**
 * High-performance reaction kinetics and thermodynamics simulation engine.
 */
class ChemicalReactionSimulator(
  initialReaction: ChemicalReactionDefinition = ReactionCatalog.haberBoschAmmonia
) {
  companion object {
    const val GAS_CONSTANT_R = 8.314462618 // J / (mol * K)
    const val AMBIENT_TEMP_KELVIN = 298.15
    const val STANDARD_MOLAR_VOLUME_GAS = 24.45 // L/mol at 298 K, 1 atm
    const val SPECIFIC_HEAT_CAPACITY = 4184.0 // J / (kg * K) approx for aqueous/dilute
  }

  private var activeReaction: ChemicalReactionDefinition = initialReaction
  private var currentTempK: Double = 298.15
  private var vesselVolumeL: Double = 1.0
  private var vesselPressureAtm: Double = 1.0
  private var timeSeconds: Double = 0.0
  private var extentMoles: Double = 0.0

  // Maps of current quantities
  private val currentMoles = mutableMapOf<String, Double>()
  private var initialLimitingMoles: Double = 1.0
  private var maxExtentMoles: Double = 1.0

  private val eventsList = mutableListOf<String>()

  private val _snapshot = MutableStateFlow(createSnapshot(0.0, 0.0, 0.0, 0.0, 1.0, false, false))
  val snapshot: StateFlow<ReactionSimulationSnapshot> = _snapshot.asStateFlow()

  init {
    loadReaction(initialReaction)
  }

  /**
   * Initializes the simulation with a specified reaction and default reactant stoichiometry.
   */
  fun loadReaction(
    reaction: ChemicalReactionDefinition,
    reactantAmountsMoles: Map<String, Double>? = null,
    temperatureK: Double = 298.15,
    volumeL: Double = 1.0
  ) {
    activeReaction = reaction
    currentTempK = temperatureK
    vesselVolumeL = volumeL
    timeSeconds = 0.0
    extentMoles = 0.0
    eventsList.clear()
    currentMoles.clear()

    // Setup initial moles
    if (reactantAmountsMoles != null && reactantAmountsMoles.isNotEmpty()) {
      for (r in reaction.reactants) {
        currentMoles[r.formula] = reactantAmountsMoles[r.formula] ?: (r.coefficient.toDouble())
      }
    } else {
      for (r in reaction.reactants) {
        currentMoles[r.formula] = r.coefficient.toDouble() * 2.0 // default 2 moles equivalent
      }
    }

    for (p in reaction.products) {
      currentMoles[p.formula] = 0.0
    }

    // Determine max extent from initial amounts
    val stoich = StoichiometrySolver.solveFromMoles(
      reaction,
      reaction.reactants.associate { it.formula to (currentMoles[it.formula] ?: 0.0) }
    )
    maxExtentMoles = max(1e-6, stoich.maxExtentOfReactionMoles)
    initialLimitingMoles = currentMoles[stoich.limitingReactant.formula] ?: 1.0

    eventsList.add("Simulation initialized: ${reaction.equationString}")
    evaluateState(0.0)
  }

  /**
   * Advances the simulation forward in time by [deltaTimeSeconds].
   */
  fun step(deltaTimeSeconds: Double) {
    if (deltaTimeSeconds <= 0.0) return
    val dt = min(deltaTimeSeconds, 1.0) // Clamp max step for numerical stability
    val steps = (deltaTimeSeconds / dt).toInt().coerceAtLeast(1)

    for (i in 0 until steps) {
      performSingleStep(dt)
    }
  }

  private fun performSingleStep(dt: Double) {
    val T = currentTempK
    val V = max(0.05, vesselVolumeL)

    // Calculate Arrhenius forward rate constant k_f(T) = A * exp(-Ea / RT)
    val eaJoules = activeReaction.activationEnergyEaKj * 1000.0
    val kf = activeReaction.arrheniusPreExponentialA * exp(-eaJoules / (GAS_CONSTANT_R * T))

    // Calculate equilibrium constant Keq(T) using van 't Hoff equation
    val deltaHJoules = activeReaction.enthalpyDeltaHKj * 1000.0
    val vanTHoffFactor = -(deltaHJoules / GAS_CONSTANT_R) * ((1.0 / T) - (1.0 / 298.15))
    val keqT = max(1e-9, activeReaction.equilibriumConstantKeq298 * exp(vanTHoffFactor))

    // Reverse rate constant k_r = k_f / Keq
    val kr = if (activeReaction.isReversible) kf / keqT else 0.0

    // Compute forward rate r_f = k_f * Product([Reactants]^coeff)
    var forwardRate = kf
    var hasReactants = true
    for (r in activeReaction.reactants) {
      val conc = (currentMoles[r.formula] ?: 0.0) / V
      if (conc <= 1e-7) {
        hasReactants = false
      }
      forwardRate *= conc.coerceAtLeast(0.0).pow(r.coefficient.toDouble().coerceAtMost(2.0))
    }
    if (!hasReactants) forwardRate = 0.0

    // Compute reverse rate r_r = k_r * Product([Products]^coeff)
    var reverseRate = kr
    var hasProducts = true
    for (p in activeReaction.products) {
      val conc = (currentMoles[p.formula] ?: 0.0) / V
      if (conc <= 1e-7) {
        hasProducts = false
      }
      reverseRate *= conc.coerceAtLeast(0.0).pow(p.coefficient.toDouble().coerceAtMost(2.0))
    }
    if (!hasProducts || !activeReaction.isReversible) reverseRate = 0.0

    // Net reaction rate in mol/(L*s)
    val netRate = forwardRate - reverseRate
    val deltaMolesExtent = netRate * V * dt

    // Apply change in moles to reactants and products
    var actualDeltaExtent = deltaMolesExtent
    for (r in activeReaction.reactants) {
      val available = currentMoles[r.formula] ?: 0.0
      val needed = deltaMolesExtent * r.coefficient
      if (needed > available && available > 0) {
        actualDeltaExtent = min(actualDeltaExtent, available / r.coefficient)
      }
    }

    if (actualDeltaExtent < 0 && !activeReaction.isReversible) {
      actualDeltaExtent = 0.0
    }

    // Update species moles
    for (r in activeReaction.reactants) {
      val curr = currentMoles[r.formula] ?: 0.0
      currentMoles[r.formula] = max(0.0, curr - (actualDeltaExtent * r.coefficient))
    }
    for (p in activeReaction.products) {
      val curr = currentMoles[p.formula] ?: 0.0
      currentMoles[p.formula] = max(0.0, curr + (actualDeltaExtent * p.coefficient))
    }

    extentMoles = max(0.0, extentMoles + actualDeltaExtent)
    timeSeconds += dt

    // Update thermodynamics (enthalpy released -> thermal energy change)
    // q = -DeltaH * deltaExtent
    val heatJoules = -deltaHJoules * actualDeltaExtent
    val solutionMassKg = V * 1.0 // approx 1 kg / L
    val heatCapacity = solutionMassKg * SPECIFIC_HEAT_CAPACITY
    val deltaTemp = heatJoules / heatCapacity

    // Temperature evolution + ambient cooling
    val coolingRate = 0.02 * (currentTempK - AMBIENT_TEMP_KELVIN) * dt
    currentTempK = max(250.0, currentTempK + deltaTemp - coolingRate)

    // Update gas pressure using ideal gas law
    val totalGasMoles = activeReaction.products.filter { it.phase == SubstancePhase.GAS }
      .sumOf { currentMoles[it.formula] ?: 0.0 } +
      activeReaction.reactants.filter { it.phase == SubstancePhase.GAS }
        .sumOf { currentMoles[it.formula] ?: 0.0 }
    vesselPressureAtm = if (totalGasMoles > 0.0) {
      // P = nRT / V (R = 0.082057 L*atm/(mol*K))
      (totalGasMoles * 0.082057 * currentTempK) / V
    } else 1.0

    // Evaluate equilibrium and visual events
    evaluateState(netRate, forwardRate, reverseRate, keqT)
  }

  private fun evaluateState(
    netRate: Double,
    forwardRate: Double = 0.0,
    reverseRate: Double = 0.0,
    keq: Double = activeReaction.equilibriumConstantKeq298
  ) {
    val V = max(0.05, vesselVolumeL)

    // Compute reaction quotient Q = Product([P]^p) / Product([R]^r)
    var num = 1.0
    for (p in activeReaction.products) {
      val c = ((currentMoles[p.formula] ?: 0.0) / V).coerceAtLeast(1e-8)
      num *= c.pow(p.coefficient.toDouble())
    }
    var den = 1.0
    for (r in activeReaction.reactants) {
      val c = ((currentMoles[r.formula] ?: 0.0) / V).coerceAtLeast(1e-8)
      den *= c.pow(r.coefficient.toDouble())
    }
    val Q = num / den

    val isEquil = activeReaction.isReversible && (abs(forwardRate - reverseRate) < 1e-4 && extentMoles > 1e-4)
    val isDone = !activeReaction.isReversible && (activeReaction.reactants.any { (currentMoles[it.formula] ?: 0.0) < 1e-5 })

    // Compute precipitates and gas evolution
    val precipitateSpecies = activeReaction.products.filter { it.phase == SubstancePhase.SOLID }
    val precipitateGrams = precipitateSpecies.sumOf { p ->
      val moles = currentMoles[p.formula] ?: 0.0
      p.molesToGrams(moles)
    }

    val gasSpecies = activeReaction.products.filter { it.phase == SubstancePhase.GAS }
    val gasMoles = gasSpecies.sumOf { currentMoles[it.formula] ?: 0.0 }
    val gasLiters = gasMoles * STANDARD_MOLAR_VOLUME_GAS * (currentTempK / 298.15) / vesselPressureAtm.coerceAtLeast(0.1)

    // Color mixing / solution appearance
    val dominantColor = when {
      precipitateGrams > 0.1 && precipitateSpecies.isNotEmpty() -> precipitateSpecies.first().color
      activeReaction.products.any { it.color != Color.Transparent } -> activeReaction.products.first { it.color != Color.Transparent }.color
      else -> Color(0xFF38BDF8)
    }

    // Safety / Thermal warnings
    val thermalAlert = when {
      currentTempK > 373.15 -> "BOILING HAZARD: Solution temperature exceeded 100 °C!"
      currentTempK > 340.0 -> "THERMAL WARNING: Highly exothermic reaction generating substantial heat."
      vesselPressureAtm > 3.0 -> "HIGH PRESSURE WARNING: Gas evolution generating elevated vessel pressure."
      else -> null
    }

    // Event triggers
    if (precipitateGrams > 0.05 && !eventsList.any { it.contains("Precipitate") }) {
      eventsList.add("Precipitate formed: ${precipitateSpecies.joinToString { it.name }} (solid mass: ${String.format("%.2f g", precipitateGrams)})")
    }
    if (gasLiters > 0.1 && !eventsList.any { it.contains("Gas effervescence") }) {
      eventsList.add("Gas effervescence observed: ${gasSpecies.joinToString { it.name }} (${String.format("%.2f L", gasLiters)} evolved)")
    }
    if (isEquil && !eventsList.any { it.contains("Dynamic equilibrium") }) {
      eventsList.add("Dynamic equilibrium achieved (Q ≈ Keq = ${String.format("%.2f", keq)})")
    }

    val convPercent = min(100.0, (extentMoles / maxExtentMoles) * 100.0)

    _snapshot.value = createSnapshot(
      netRate = netRate,
      forwardRate = forwardRate,
      reverseRate = reverseRate,
      Q = Q,
      keq = keq,
      isEquil = isEquil,
      isDone = isDone,
      precipitateGrams = precipitateGrams,
      gasLiters = gasLiters,
      color = dominantColor,
      alert = thermalAlert,
      conversion = convPercent
    )
  }

  private fun createSnapshot(
    netRate: Double,
    forwardRate: Double,
    reverseRate: Double,
    Q: Double,
    keq: Double,
    isEquil: Boolean,
    isDone: Boolean,
    precipitateGrams: Double = 0.0,
    gasLiters: Double = 0.0,
    color: Color = Color(0xFF38BDF8),
    alert: String? = null,
    conversion: Double = 0.0
  ): ReactionSimulationSnapshot {
    val V = max(0.05, vesselVolumeL)

    val concMap = mutableMapOf<String, Double>()
    val massMap = mutableMapOf<String, Double>()

    for (r in activeReaction.reactants) {
      val moles = currentMoles[r.formula] ?: 0.0
      concMap[r.formula] = round(moles / V * 10000.0) / 10000.0
      massMap[r.formula] = round(r.molesToGrams(moles) * 1000.0) / 1000.0
    }
    for (p in activeReaction.products) {
      val moles = currentMoles[p.formula] ?: 0.0
      concMap[p.formula] = round(moles / V * 10000.0) / 10000.0
      massMap[p.formula] = round(p.molesToGrams(moles) * 1000.0) / 1000.0
    }

    return ReactionSimulationSnapshot(
      reaction = activeReaction,
      timeElapsedSeconds = round(timeSeconds * 100.0) / 100.0,
      temperatureKelvin = round(currentTempK * 100.0) / 100.0,
      pressureAtm = round(vesselPressureAtm * 100.0) / 100.0,
      volumeLiters = round(vesselVolumeL * 100.0) / 100.0,
      speciesMoles = currentMoles.mapValues { round(it.value * 10000.0) / 10000.0 },
      speciesConcentrationsMolar = concMap,
      speciesMassesGrams = massMap,
      extentOfReactionMoles = round(extentMoles * 10000.0) / 10000.0,
      conversionPercent = round(conversion * 100.0) / 100.0,
      forwardRate = round(forwardRate * 10000.0) / 10000.0,
      reverseRate = round(reverseRate * 10000.0) / 10000.0,
      netRate = round(netRate * 10000.0) / 10000.0,
      reactionQuotientQ = round(Q * 1000.0) / 1000.0,
      currentKeq = round(keq * 1000.0) / 1000.0,
      isEquilibrium = isEquil,
      isComplete = isDone,
      precipitateGrams = round(precipitateGrams * 1000.0) / 1000.0,
      gasEvolvedLiters = round(gasLiters * 1000.0) / 1000.0,
      currentSolutionColor = color,
      observationEvents = eventsList.toList(),
      thermalAlert = alert
    )
  }

  fun setTemperature(kelvin: Double) {
    currentTempK = kelvin.coerceIn(150.0, 1500.0)
    evaluateState(0.0)
  }

  fun setPressure(atm: Double) {
    vesselPressureAtm = atm.coerceIn(0.1, 50.0)
    evaluateState(0.0)
  }

  fun setVolume(liters: Double) {
    vesselVolumeL = liters.coerceIn(0.05, 50.0)
    evaluateState(0.0)
  }

  fun reset() {
    loadReaction(activeReaction)
  }
}
