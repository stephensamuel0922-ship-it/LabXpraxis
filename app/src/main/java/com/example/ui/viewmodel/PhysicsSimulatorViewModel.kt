package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.engine.GravityPreset
import com.example.engine.PendulumParams
import com.example.engine.PendulumState
import com.example.engine.PhysicsSimulationEngine
import com.example.engine.PhysicsSimulationMode
import com.example.engine.PhysicsTelemetry
import com.example.engine.SpringMassParams
import com.example.engine.SpringMassState
import com.example.engine.WaveformSample
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.PI

data class TrailPoint(
  val normalizedX: Float,
  val normalizedY: Float
)

data class PhysicsSimulatorUiState(
  val activeMode: PhysicsSimulationMode = PhysicsSimulationMode.PENDULUM,
  val isRunning: Boolean = true,
  val isDragging: Boolean = false,
  val timeScale: Float = 1.0f,
  val showVectors: Boolean = true,
  val showTrail: Boolean = true,
  val pendulumParams: PendulumParams = PendulumParams(),
  val pendulumState: PendulumState = PendulumState(),
  val springParams: SpringMassParams = SpringMassParams(),
  val springState: SpringMassState = SpringMassState(),
  val telemetry: PhysicsTelemetry = PhysicsSimulationEngine.computePendulumTelemetry(
    PendulumState(),
    PendulumParams()
  ),
  val waveformHistory: List<WaveformSample> = emptyList(),
  val pendulumTrail: List<TrailPoint> = emptyList(),
  val peakReferenceEnergyJ: Double = 4.0
)

class PhysicsSimulatorViewModel : ViewModel() {

  private val _uiState = MutableStateFlow(createInitialState())
  val uiState: StateFlow<PhysicsSimulatorUiState> = _uiState.asStateFlow()

  private var loopJob: Job? = null

  init {
    startSimulationLoop()
  }

  private fun createInitialState(): PhysicsSimulatorUiState {
    val pParams = PendulumParams()
    val pState = PendulumState(angleRad = Math.toRadians(pParams.initialAngleDeg))
    val sParams = SpringMassParams()
    val sState = SpringMassState(displacementMeters = sParams.initialDisplacementMeters)
    val telemetry = PhysicsSimulationEngine.computePendulumTelemetry(pState, pParams)
    return PhysicsSimulatorUiState(
      pendulumParams = pParams,
      pendulumState = pState,
      springParams = sParams,
      springState = sState,
      telemetry = telemetry,
      peakReferenceEnergyJ = telemetry.totalEnergyJ.coerceAtLeast(1.0)
    )
  }

  private fun startSimulationLoop() {
    loopJob?.cancel()
    loopJob = viewModelScope.launch {
      while (isActive) {
        delay(FRAME_DELAY_MS)
        val current = _uiState.value
        if (current.isRunning && !current.isDragging) {
          advanceStep(DT_SECONDS * current.timeScale)
        }
      }
    }
  }

  fun setMode(mode: PhysicsSimulationMode) {
    _uiState.update { state ->
      if (state.activeMode == mode) return@update state
      val telemetry = when (mode) {
        PhysicsSimulationMode.PENDULUM ->
          PhysicsSimulationEngine.computePendulumTelemetry(state.pendulumState, state.pendulumParams)
        PhysicsSimulationMode.SPRING_MASS ->
          PhysicsSimulationEngine.computeSpringTelemetry(state.springState, state.springParams)
      }
      state.copy(
        activeMode = mode,
        telemetry = telemetry,
        waveformHistory = emptyList(),
        pendulumTrail = emptyList(),
        peakReferenceEnergyJ = telemetry.totalEnergyJ.coerceAtLeast(1.0)
      )
    }
  }

  fun togglePlayPause() {
    _uiState.update { it.copy(isRunning = !it.isRunning) }
  }

  fun stepOnce() {
    _uiState.update { it.copy(isRunning = false) }
    advanceStep(DT_SECONDS * 2.0)
  }

  fun resetSimulation() {
    _uiState.update { state ->
      val resetPendulum = PendulumState(
        angleRad = Math.toRadians(state.pendulumParams.initialAngleDeg),
        angularVelocityRadS = 0.0,
        angularAccelerationRadS2 = 0.0,
        elapsedSeconds = 0.0
      )
      val resetSpring = SpringMassState(
        displacementMeters = state.springParams.initialDisplacementMeters,
        velocityMs = 0.0,
        accelerationMs2 = 0.0,
        elapsedSeconds = 0.0
      )
      val telemetry = when (state.activeMode) {
        PhysicsSimulationMode.PENDULUM ->
          PhysicsSimulationEngine.computePendulumTelemetry(resetPendulum, state.pendulumParams)
        PhysicsSimulationMode.SPRING_MASS ->
          PhysicsSimulationEngine.computeSpringTelemetry(resetSpring, state.springParams)
      }
      state.copy(
        pendulumState = resetPendulum,
        springState = resetSpring,
        telemetry = telemetry,
        waveformHistory = emptyList(),
        pendulumTrail = emptyList(),
        peakReferenceEnergyJ = telemetry.totalEnergyJ.coerceAtLeast(1.0),
        isRunning = true
      )
    }
  }

  fun setTimeScale(scale: Float) {
    _uiState.update { it.copy(timeScale = scale.coerceIn(0.25f, 2.0f)) }
  }

  fun toggleVectors() {
    _uiState.update { it.copy(showVectors = !it.showVectors) }
  }

  fun toggleTrail() {
    _uiState.update { it.copy(showTrail = !it.showTrail, pendulumTrail = if (it.showTrail) emptyList() else it.pendulumTrail) }
  }

  // --- Shared Primary Parameter Sliders (Gravity, Length, Damping) ---

  fun setGravity(gravityMs2: Double) {
    val g = gravityMs2.coerceIn(0.0, 25.0)
    _uiState.update { state ->
      val newP = state.pendulumParams.copy(gravityMs2 = g)
      val newS = state.springParams.copy(gravityMs2 = g)
      val telemetry = when (state.activeMode) {
        PhysicsSimulationMode.PENDULUM ->
          PhysicsSimulationEngine.computePendulumTelemetry(state.pendulumState, newP)
        PhysicsSimulationMode.SPRING_MASS ->
          PhysicsSimulationEngine.computeSpringTelemetry(state.springState, newS)
      }
      state.copy(
        pendulumParams = newP,
        springParams = newS,
        telemetry = telemetry,
        peakReferenceEnergyJ = maxOf(state.peakReferenceEnergyJ, telemetry.totalEnergyJ, 1.0)
      )
    }
  }

  fun applyGravityPreset(preset: GravityPreset) {
    setGravity(preset.gravityMs2)
  }

  fun setLength(lengthMeters: Double) {
    val l = lengthMeters.coerceIn(0.50, 3.00)
    _uiState.update { state ->
      val newP = state.pendulumParams.copy(lengthMeters = l)
      val newS = state.springParams.copy(restLengthMeters = l)
      val telemetry = when (state.activeMode) {
        PhysicsSimulationMode.PENDULUM ->
          PhysicsSimulationEngine.computePendulumTelemetry(state.pendulumState, newP)
        PhysicsSimulationMode.SPRING_MASS ->
          PhysicsSimulationEngine.computeSpringTelemetry(state.springState, newS)
      }
      state.copy(
        pendulumParams = newP,
        springParams = newS,
        telemetry = telemetry,
        pendulumTrail = emptyList(),
        peakReferenceEnergyJ = maxOf(state.peakReferenceEnergyJ, telemetry.totalEnergyJ, 1.0)
      )
    }
  }

  fun setDamping(dampingCoeff: Double) {
    _uiState.update { state ->
      val newP = state.pendulumParams.copy(dampingCoeff = dampingCoeff.coerceIn(0.0, 2.5))
      val newS = state.springParams.copy(dampingCoeff = dampingCoeff.coerceIn(0.0, 6.0))
      val telemetry = when (state.activeMode) {
        PhysicsSimulationMode.PENDULUM ->
          PhysicsSimulationEngine.computePendulumTelemetry(state.pendulumState, newP)
        PhysicsSimulationMode.SPRING_MASS ->
          PhysicsSimulationEngine.computeSpringTelemetry(state.springState, newS)
      }
      state.copy(
        pendulumParams = newP,
        springParams = newS,
        telemetry = telemetry
      )
    }
  }

  fun applyDampingRatioPreset(targetZeta: Double) {
    val state = _uiState.value
    val criticalB = PhysicsSimulationEngine.computeCriticalDamping(
      state.activeMode,
      state.pendulumParams,
      state.springParams
    )
    val b = (criticalB * targetZeta).coerceIn(
      0.0,
      if (state.activeMode == PhysicsSimulationMode.PENDULUM) 2.5 else 6.0
    )
    setDamping(b)
  }

  // --- Mode-Specific Sliders ---

  fun setMass(massKg: Double) {
    val m = massKg.coerceIn(0.5, 5.0)
    _uiState.update { state ->
      val newP = state.pendulumParams.copy(massKg = m)
      val newS = state.springParams.copy(massKg = m)
      val telemetry = when (state.activeMode) {
        PhysicsSimulationMode.PENDULUM ->
          PhysicsSimulationEngine.computePendulumTelemetry(state.pendulumState, newP)
        PhysicsSimulationMode.SPRING_MASS ->
          PhysicsSimulationEngine.computeSpringTelemetry(state.springState, newS)
      }
      state.copy(
        pendulumParams = newP,
        springParams = newS,
        telemetry = telemetry,
        peakReferenceEnergyJ = maxOf(state.peakReferenceEnergyJ, telemetry.totalEnergyJ, 1.0)
      )
    }
  }

  fun setSpringConstant(kNm: Double) {
    val k = kNm.coerceIn(5.0, 60.0)
    _uiState.update { state ->
      val newS = state.springParams.copy(springConstantNm = k)
      val telemetry = if (state.activeMode == PhysicsSimulationMode.SPRING_MASS) {
        PhysicsSimulationEngine.computeSpringTelemetry(state.springState, newS)
      } else {
        state.telemetry
      }
      state.copy(
        springParams = newS,
        telemetry = telemetry,
        peakReferenceEnergyJ = maxOf(state.peakReferenceEnergyJ, telemetry.totalEnergyJ, 1.0)
      )
    }
  }

  fun setInitialPendulumAngle(angleDeg: Double) {
    val deg = angleDeg.coerceIn(-85.0, 85.0)
    _uiState.update { state ->
      val newP = state.pendulumParams.copy(initialAngleDeg = deg)
      val newState = PendulumState(angleRad = Math.toRadians(deg), angularVelocityRadS = 0.0)
      val telemetry = PhysicsSimulationEngine.computePendulumTelemetry(newState, newP)
      state.copy(
        pendulumParams = newP,
        pendulumState = newState,
        telemetry = telemetry,
        waveformHistory = emptyList(),
        pendulumTrail = emptyList(),
        peakReferenceEnergyJ = telemetry.totalEnergyJ.coerceAtLeast(1.0)
      )
    }
  }

  // --- Direct Touch Drag Interactions on Canvas ---

  fun onDragStart() {
    _uiState.update { it.copy(isDragging = true) }
  }

  fun onPendulumDragAngle(angleRad: Double) {
    val clamped = angleRad.coerceIn(-PI * 0.92, PI * 0.92)
    _uiState.update { state ->
      val newPState = state.pendulumState.copy(
        angleRad = clamped,
        angularVelocityRadS = 0.0,
        angularAccelerationRadS2 = 0.0
      )
      val telemetry = PhysicsSimulationEngine.computePendulumTelemetry(newPState, state.pendulumParams)
      state.copy(
        pendulumState = newPState,
        pendulumParams = state.pendulumParams.copy(initialAngleDeg = Math.toDegrees(clamped).coerceIn(-85.0, 85.0)),
        telemetry = telemetry,
        pendulumTrail = emptyList(),
        peakReferenceEnergyJ = maxOf(telemetry.totalEnergyJ, 1.0)
      )
    }
  }

  fun onSpringDragDisplacement(displacementMeters: Double) {
    val clamped = displacementMeters.coerceIn(-0.90, 1.10)
    _uiState.update { state ->
      val newSState = state.springState.copy(
        displacementMeters = clamped,
        velocityMs = 0.0,
        accelerationMs2 = 0.0
      )
      val telemetry = PhysicsSimulationEngine.computeSpringTelemetry(newSState, state.springParams)
      state.copy(
        springState = newSState,
        springParams = state.springParams.copy(initialDisplacementMeters = clamped),
        telemetry = telemetry,
        peakReferenceEnergyJ = maxOf(telemetry.totalEnergyJ, 1.0)
      )
    }
  }

  fun onDragEnd() {
    _uiState.update { it.copy(isDragging = false, isRunning = true) }
  }

  private fun advanceStep(dtSeconds: Double) {
    _uiState.update { state ->
      when (state.activeMode) {
        PhysicsSimulationMode.PENDULUM -> {
          val nextP = PhysicsSimulationEngine.stepPendulum(state.pendulumState, state.pendulumParams, dtSeconds)
          val telemetry = PhysicsSimulationEngine.computePendulumTelemetry(nextP, state.pendulumParams)
          val peakE = maxOf(state.peakReferenceEnergyJ, telemetry.totalEnergyJ, 0.5)
          val sample = WaveformSample(
            timeSeconds = nextP.elapsedSeconds,
            normalizedValue = (nextP.angleRad / (PI * 0.5)).toFloat().coerceIn(-1.2f, 1.2f),
            kineticFraction = (telemetry.kineticEnergyJ / peakE).toFloat().coerceIn(0f, 1f),
            potentialFraction = (telemetry.potentialEnergyJ / peakE).toFloat().coerceIn(0f, 1f)
          )
          val newHistory = (state.waveformHistory + sample).takeLast(MAX_WAVEFORM_SAMPLES)
          val bobNormX = kotlin.math.sin(nextP.angleRad).toFloat()
          val bobNormY = kotlin.math.cos(nextP.angleRad).toFloat()
          val newTrail = if (state.showTrail) {
            (state.pendulumTrail + TrailPoint(bobNormX, bobNormY)).takeLast(MAX_TRAIL_POINTS)
          } else {
            emptyList()
          }
          state.copy(
            pendulumState = nextP,
            telemetry = telemetry,
            waveformHistory = newHistory,
            pendulumTrail = newTrail,
            peakReferenceEnergyJ = peakE
          )
        }

        PhysicsSimulationMode.SPRING_MASS -> {
          val nextS = PhysicsSimulationEngine.stepSpringMass(state.springState, state.springParams, dtSeconds)
          val telemetry = PhysicsSimulationEngine.computeSpringTelemetry(nextS, state.springParams)
          val peakE = maxOf(state.peakReferenceEnergyJ, telemetry.totalEnergyJ, 0.5)
          val sample = WaveformSample(
            timeSeconds = nextS.elapsedSeconds,
            normalizedValue = (nextS.displacementMeters / 0.85).toFloat().coerceIn(-1.2f, 1.2f),
            kineticFraction = (telemetry.kineticEnergyJ / peakE).toFloat().coerceIn(0f, 1f),
            potentialFraction = (telemetry.potentialEnergyJ / peakE).toFloat().coerceIn(0f, 1f)
          )
          val newHistory = (state.waveformHistory + sample).takeLast(MAX_WAVEFORM_SAMPLES)
          state.copy(
            springState = nextS,
            telemetry = telemetry,
            waveformHistory = newHistory,
            peakReferenceEnergyJ = peakE
          )
        }
      }
    }
  }

  override fun onCleared() {
    loopJob?.cancel()
    super.onCleared()
  }

  private companion object {
    const val FRAME_DELAY_MS = 16L
    const val DT_SECONDS = 0.016
    const val MAX_WAVEFORM_SAMPLES = 150
    const val MAX_TRAIL_POINTS = 48
  }
}
