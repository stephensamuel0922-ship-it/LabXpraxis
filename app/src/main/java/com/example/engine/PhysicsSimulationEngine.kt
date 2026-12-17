package com.example.engine

import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

enum class PhysicsSimulationMode(val label: String, val subtitle: String) {
  PENDULUM("Pendulum", "Simple & Damped Harmonic Swing"),
  SPRING_MASS("Spring-Mass", "Hooke's Law & Damped Oscillator")
}

enum class GravityPreset(val label: String, val gravityMs2: Double) {
  EARTH("Earth", 9.81),
  MOON("Moon", 1.62),
  MARS("Mars", 3.72),
  JUPITER("Jupiter", 24.79),
  ZERO_G("Zero-G", 0.0)
}

enum class DampingRegime(val label: String) {
  UNDAMPED("Undamped"),
  UNDERDAMPED("Underdamped"),
  CRITICALLY_DAMPED("Critically Damped"),
  OVERDAMPED("Overdamped")
}

data class PendulumParams(
  val gravityMs2: Double = 9.81,
  val lengthMeters: Double = 1.50,
  val dampingCoeff: Double = 0.08,
  val massKg: Double = 1.50,
  val initialAngleDeg: Double = 42.0
)

data class PendulumState(
  val angleRad: Double = Math.toRadians(42.0),
  val angularVelocityRadS: Double = 0.0,
  val angularAccelerationRadS2: Double = 0.0,
  val elapsedSeconds: Double = 0.0
)

data class SpringMassParams(
  val gravityMs2: Double = 9.81,
  val restLengthMeters: Double = 1.40,
  val dampingCoeff: Double = 0.25,
  val springConstantNm: Double = 22.0,
  val massKg: Double = 1.50,
  val initialDisplacementMeters: Double = 0.45
)

data class SpringMassState(
  /** Displacement relative to static equilibrium (positive downward). */
  val displacementMeters: Double = 0.45,
  val velocityMs: Double = 0.0,
  val accelerationMs2: Double = 0.0,
  val elapsedSeconds: Double = 0.0
)

data class PhysicsTelemetry(
  val primaryValueLabel: String,
  val primaryValueText: String,
  val velocityLabel: String,
  val velocityText: String,
  val periodText: String,
  val frequencyText: String,
  val kineticEnergyJ: Double,
  val potentialEnergyJ: Double,
  val totalEnergyJ: Double,
  val dampingRatio: Double,
  val dampingRegime: DampingRegime,
  val equationText: String
)

data class WaveformSample(
  val timeSeconds: Double,
  val normalizedValue: Float,
  val kineticFraction: Float,
  val potentialFraction: Float
)

/**
 * Pure 4th-order Runge-Kutta (RK4) mechanics solver for customizable Pendulum
 * and vertical Spring-Mass harmonic oscillators.
 */
object PhysicsSimulationEngine {

  /**
   * Advances the nonlinear damped pendulum ODE using RK4:
   *   d²θ/dt² = -(g / L) * sin(θ) - (b / m) * (dθ/dt)
   */
  fun stepPendulum(
    state: PendulumState,
    params: PendulumParams,
    dtSeconds: Double,
    subSteps: Int = 4
  ): PendulumState {
    if (dtSeconds <= 0.0) return state
    val safeL = params.lengthMeters.coerceAtLeast(0.25)
    val safeM = params.massKg.coerceAtLeast(0.1)
    val safeG = params.gravityMs2.coerceAtLeast(0.0)
    val safeB = params.dampingCoeff.coerceAtLeast(0.0)
    val h = dtSeconds / subSteps.coerceAtLeast(1)

    fun accel(theta: Double, omega: Double): Double {
      return -(safeG / safeL) * sin(theta) - (safeB / safeM) * omega
    }

    var theta = state.angleRad
    var omega = state.angularVelocityRadS

    repeat(subSteps.coerceAtLeast(1)) {
      val k1Theta = omega
      val k1Omega = accel(theta, omega)

      val k2Theta = omega + 0.5 * h * k1Omega
      val k2Omega = accel(theta + 0.5 * h * k1Theta, omega + 0.5 * h * k1Omega)

      val k3Theta = omega + 0.5 * h * k2Omega
      val k3Omega = accel(theta + 0.5 * h * k2Theta, omega + 0.5 * h * k2Omega)

      val k4Theta = omega + h * k3Omega
      val k4Omega = accel(theta + h * k3Theta, omega + h * k3Omega)

      theta += (h / 6.0) * (k1Theta + 2.0 * k2Theta + 2.0 * k3Theta + k4Theta)
      omega += (h / 6.0) * (k1Omega + 2.0 * k2Omega + 2.0 * k3Omega + k4Omega)
    }

    // Wrap angle into [-π, π] for clean display when swinging past top in Zero-G
    while (theta > PI) theta -= 2.0 * PI
    while (theta < -PI) theta += 2.0 * PI

    val finalAccel = accel(theta, omega)
    return PendulumState(
      angleRad = theta,
      angularVelocityRadS = omega,
      angularAccelerationRadS2 = finalAccel,
      elapsedSeconds = state.elapsedSeconds + dtSeconds
    )
  }

  /**
   * Static equilibrium extension Δx_eq = m * g / k for a vertical spring under gravity.
   */
  fun computeSpringEquilibriumExtension(params: SpringMassParams): Double {
    val safeK = params.springConstantNm.coerceAtLeast(1.0)
    return (params.massKg.coerceAtLeast(0.1) * params.gravityMs2.coerceAtLeast(0.0)) / safeK
  }

  /**
   * Total physical spring length at current state: L_total = L_0 + Δx_eq + y.
   */
  fun computeSpringCurrentLength(state: SpringMassState, params: SpringMassParams): Double {
    val eqExt = computeSpringEquilibriumExtension(params)
    return (params.restLengthMeters + eqExt + state.displacementMeters).coerceAtLeast(0.20)
  }

  /**
   * Advances the damped vertical spring-mass ODE around static equilibrium using RK4:
   *   m * d²y/dt² = -k * y - b * (dy/dt)
   * Note: Gravity mg is identically balanced by k * Δx_eq at equilibrium, so gravity shifts
   * the physical equilibrium length (L_0 + mg/k) while oscillations occur around equilibrium.
   */
  fun stepSpringMass(
    state: SpringMassState,
    params: SpringMassParams,
    dtSeconds: Double,
    subSteps: Int = 4
  ): SpringMassState {
    if (dtSeconds <= 0.0) return state
    val safeM = params.massKg.coerceAtLeast(0.1)
    val safeK = params.springConstantNm.coerceAtLeast(1.0)
    val safeB = params.dampingCoeff.coerceAtLeast(0.0)
    val h = dtSeconds / subSteps.coerceAtLeast(1)

    fun accel(y: Double, v: Double): Double {
      return (-safeK * y - safeB * v) / safeM
    }

    var y = state.displacementMeters
    var v = state.velocityMs

    repeat(subSteps.coerceAtLeast(1)) {
      val k1Y = v
      val k1V = accel(y, v)

      val k2Y = v + 0.5 * h * k1V
      val k2V = accel(y + 0.5 * h * k1Y, v + 0.5 * h * k1V)

      val k3Y = v + 0.5 * h * k2V
      val k3V = accel(y + 0.5 * h * k2Y, v + 0.5 * h * k2V)

      val k4Y = v + h * k3V
      val k4V = accel(y + h * k3Y, v + h * k3V)

      y += (h / 6.0) * (k1Y + 2.0 * k2Y + 2.0 * k3Y + k4Y)
      v += (h / 6.0) * (k1V + 2.0 * k2V + 2.0 * k3V + k4V)
    }

    // Prevent unphysical penetration above the ceiling mount
    val eqExt = computeSpringEquilibriumExtension(params)
    val minY = -(params.restLengthMeters + eqExt - 0.22)
    if (y < minY) {
      y = minY
      if (v < 0.0) v = -v * 0.4
    }

    val finalAccel = accel(y, v)
    return SpringMassState(
      displacementMeters = y,
      velocityMs = v,
      accelerationMs2 = finalAccel,
      elapsedSeconds = state.elapsedSeconds + dtSeconds
    )
  }

  /**
   * Computes exact critical damping coefficient b_crit for the current mode.
   */
  fun computeCriticalDamping(
    mode: PhysicsSimulationMode,
    pendulumParams: PendulumParams,
    springParams: SpringMassParams
  ): Double {
    return when (mode) {
      PhysicsSimulationMode.PENDULUM -> {
        val omega0 = sqrt(
          pendulumParams.gravityMs2.coerceAtLeast(0.01) /
            pendulumParams.lengthMeters.coerceAtLeast(0.25)
        )
        2.0 * pendulumParams.massKg.coerceAtLeast(0.1) * omega0
      }
      PhysicsSimulationMode.SPRING_MASS -> {
        2.0 * sqrt(springParams.springConstantNm.coerceAtLeast(1.0) * springParams.massKg.coerceAtLeast(0.1))
      }
    }
  }

  fun classifyDampingRegime(dampingRatio: Double): DampingRegime {
    return when {
      dampingRatio <= 0.001 -> DampingRegime.UNDAMPED
      dampingRatio < 0.96 -> DampingRegime.UNDERDAMPED
      dampingRatio <= 1.05 -> DampingRegime.CRITICALLY_DAMPED
      else -> DampingRegime.OVERDAMPED
    }
  }

  fun computePendulumTelemetry(state: PendulumState, params: PendulumParams): PhysicsTelemetry {
    val safeL = params.lengthMeters.coerceAtLeast(0.25)
    val safeM = params.massKg.coerceAtLeast(0.1)
    val safeG = params.gravityMs2.coerceAtLeast(0.0)
    val safeB = params.dampingCoeff.coerceAtLeast(0.0)

    val tangentialSpeed = safeL * state.angularVelocityRadS
    val ke = 0.5 * safeM * tangentialSpeed * tangentialSpeed
    val pe = safeM * safeG * safeL * (1.0 - cos(state.angleRad))
    val totalE = ke + pe

    val omega0 = if (safeG > 0.001) sqrt(safeG / safeL) else 0.0
    val period = if (omega0 > 0.001) (2.0 * PI) / omega0 else Double.POSITIVE_INFINITY
    val freq = if (omega0 > 0.001) omega0 / (2.0 * PI) else 0.0
    val zeta = if (omega0 > 0.001) safeB / (2.0 * safeM * omega0) else 0.0

    val angleDeg = Math.toDegrees(state.angleRad)
    return PhysicsTelemetry(
      primaryValueLabel = "ANGLE θ",
      primaryValueText = String.format("%+.1f°", angleDeg),
      velocityLabel = "ANGULAR ω",
      velocityText = String.format("%+.2f rad/s", state.angularVelocityRadS),
      periodText = if (period.isFinite()) String.format("%.2f s", period) else "∞ (0g)",
      frequencyText = if (freq > 0.0) String.format("%.2f Hz", freq) else "0.00 Hz",
      kineticEnergyJ = ke,
      potentialEnergyJ = pe,
      totalEnergyJ = totalE,
      dampingRatio = zeta,
      dampingRegime = classifyDampingRegime(zeta),
      equationText = "θ̈ + (b/m)θ̇ + (g/L)sinθ = 0"
    )
  }

  fun computeSpringTelemetry(state: SpringMassState, params: SpringMassParams): PhysicsTelemetry {
    val safeM = params.massKg.coerceAtLeast(0.1)
    val safeK = params.springConstantNm.coerceAtLeast(1.0)
    val safeB = params.dampingCoeff.coerceAtLeast(0.0)

    val ke = 0.5 * safeM * state.velocityMs * state.velocityMs
    // Effective harmonic potential energy about static equilibrium: U_eff = ½ k y²
    val pe = 0.5 * safeK * state.displacementMeters * state.displacementMeters
    val totalE = ke + pe

    val omega0 = sqrt(safeK / safeM)
    val period = (2.0 * PI) / omega0
    val freq = omega0 / (2.0 * PI)
    val zeta = safeB / (2.0 * sqrt(safeK * safeM))

    val currentLen = computeSpringCurrentLength(state, params)
    return PhysicsTelemetry(
      primaryValueLabel = "OFFSET y (L=${String.format("%.2f", currentLen)}m)",
      primaryValueText = String.format("%+.2f m", state.displacementMeters),
      velocityLabel = "VELOCITY v",
      velocityText = String.format("%+.2f m/s", state.velocityMs),
      periodText = String.format("%.2f s", period),
      frequencyText = String.format("%.2f Hz", freq),
      kineticEnergyJ = ke,
      potentialEnergyJ = pe,
      totalEnergyJ = totalE,
      dampingRatio = zeta,
      dampingRegime = classifyDampingRegime(zeta),
      equationText = "mÿ + bẏ + ky = 0  (Δx_eq = mg/k)"
    )
  }

  fun pendulumPeriodSmallAngle(lengthMeters: Double, gravityMs2: Double): Double {
    if (gravityMs2 <= 0.001) return Double.POSITIVE_INFINITY
    return 2.0 * PI * sqrt(lengthMeters.coerceAtLeast(0.05) / gravityMs2)
  }

  fun springNaturalPeriod(massKg: Double, springConstantNm: Double): Double {
    return 2.0 * PI * sqrt(massKg.coerceAtLeast(0.05) / springConstantNm.coerceAtLeast(0.1))
  }

  fun isSettled(mode: PhysicsSimulationMode, pState: PendulumState, sState: SpringMassState): Boolean {
    return when (mode) {
      PhysicsSimulationMode.PENDULUM ->
        abs(pState.angleRad) < 0.002 && abs(pState.angularVelocityRadS) < 0.002
      PhysicsSimulationMode.SPRING_MASS ->
        abs(sState.displacementMeters) < 0.002 && abs(sState.velocityMs) < 0.002
    }
  }
}
