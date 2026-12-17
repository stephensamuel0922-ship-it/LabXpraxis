package com.example

import com.example.engine.DampingRegime
import com.example.engine.PendulumParams
import com.example.engine.PendulumState
import com.example.engine.PhysicsSimulationEngine
import com.example.engine.PhysicsSimulationMode
import com.example.engine.SpringMassParams
import com.example.engine.SpringMassState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs

class PhysicsSimulationEngineUnitTest {

  @Test
  fun undampedPendulumConservesMechanicalEnergy() {
    val params = PendulumParams(
      gravityMs2 = 9.81,
      lengthMeters = 1.5,
      dampingCoeff = 0.0,
      massKg = 1.5,
      initialAngleDeg = 40.0
    )
    var state = PendulumState(angleRad = Math.toRadians(40.0), angularVelocityRadS = 0.0)
    val initialEnergy = PhysicsSimulationEngine.computePendulumTelemetry(state, params).totalEnergyJ

    repeat(120) {
      state = PhysicsSimulationEngine.stepPendulum(state, params, dtSeconds = 1.0 / 60.0)
    }

    val finalEnergy = PhysicsSimulationEngine.computePendulumTelemetry(state, params).totalEnergyJ
    assertTrue("Initial energy should be positive", initialEnergy > 0.1)
    assertEquals(
      "Undamped RK4 pendulum must conserve total mechanical energy",
      initialEnergy,
      finalEnergy,
      0.01
    )
  }

  @Test
  fun dampedPendulumDissipatesEnergyOverTime() {
    val params = PendulumParams(
      gravityMs2 = 9.81,
      lengthMeters = 1.2,
      dampingCoeff = 0.65,
      massKg = 1.0,
      initialAngleDeg = 45.0
    )
    var state = PendulumState(angleRad = Math.toRadians(45.0), angularVelocityRadS = 0.0)
    val initialEnergy = PhysicsSimulationEngine.computePendulumTelemetry(state, params).totalEnergyJ

    repeat(180) {
      state = PhysicsSimulationEngine.stepPendulum(state, params, dtSeconds = 1.0 / 60.0)
    }

    val finalEnergy = PhysicsSimulationEngine.computePendulumTelemetry(state, params).totalEnergyJ
    assertTrue(
      "Damped pendulum must lose mechanical energy (initial=$initialEnergy, final=$finalEnergy)",
      finalEnergy < initialEnergy * 0.5
    )
  }

  @Test
  fun pendulumPeriodScalesWithLengthAndGravity() {
    val shortPeriod = PhysicsSimulationEngine.pendulumPeriodSmallAngle(lengthMeters = 1.0, gravityMs2 = 9.81)
    val longPeriod = PhysicsSimulationEngine.pendulumPeriodSmallAngle(lengthMeters = 4.0, gravityMs2 = 9.81)
    assertEquals("Quadrupling length should double period", shortPeriod * 2.0, longPeriod, 0.001)

    val moonPeriod = PhysicsSimulationEngine.pendulumPeriodSmallAngle(lengthMeters = 1.0, gravityMs2 = 1.62)
    assertTrue("Lower gravity on Moon should increase pendulum period", moonPeriod > shortPeriod * 2.0)

    val zeroGPeriod = PhysicsSimulationEngine.pendulumPeriodSmallAngle(lengthMeters = 1.0, gravityMs2 = 0.0)
    assertTrue("Zero-G pendulum period should be infinite", zeroGPeriod.isInfinite())
  }

  @Test
  fun springEquilibriumStretchAndRestLengthRespondToGravityAndLength() {
    val earthParams = SpringMassParams(
      gravityMs2 = 9.81,
      restLengthMeters = 1.2,
      dampingCoeff = 0.0,
      springConstantNm = 20.0,
      massKg = 2.0
    )
    val eqExtEarth = PhysicsSimulationEngine.computeSpringEquilibriumExtension(earthParams)
    assertEquals(0.981, eqExtEarth, 0.0001)

    val jupiterParams = earthParams.copy(gravityMs2 = 24.79)
    val eqExtJupiter = PhysicsSimulationEngine.computeSpringEquilibriumExtension(jupiterParams)
    assertTrue("Higher gravity must increase static spring extension", eqExtJupiter > eqExtEarth * 2.0)

    val longerSpringParams = earthParams.copy(restLengthMeters = 2.2)
    val restState = SpringMassState(displacementMeters = 0.0, velocityMs = 0.0)
    val lenShort = PhysicsSimulationEngine.computeSpringCurrentLength(restState, earthParams)
    val lenLong = PhysicsSimulationEngine.computeSpringCurrentLength(restState, longerSpringParams)
    assertEquals("Increasing rest length by 1m increases total length by 1m", 1.0, lenLong - lenShort, 0.0001)
  }

  @Test
  fun undampedSpringMassConservesHarmonicEnergyAndDampedDecays() {
    val undampedParams = SpringMassParams(
      gravityMs2 = 9.81,
      restLengthMeters = 1.4,
      dampingCoeff = 0.0,
      springConstantNm = 25.0,
      massKg = 1.0,
      initialDisplacementMeters = 0.5
    )
    var state = SpringMassState(displacementMeters = 0.5, velocityMs = 0.0)
    val initialEnergy = PhysicsSimulationEngine.computeSpringTelemetry(state, undampedParams).totalEnergyJ

    repeat(120) {
      state = PhysicsSimulationEngine.stepSpringMass(state, undampedParams, dtSeconds = 1.0 / 60.0)
    }
    val conservedEnergy = PhysicsSimulationEngine.computeSpringTelemetry(state, undampedParams).totalEnergyJ
    assertEquals("Undamped spring-mass must conserve harmonic energy", initialEnergy, conservedEnergy, 0.01)

    val dampedParams = undampedParams.copy(dampingCoeff = 2.0)
    var dampedState = SpringMassState(displacementMeters = 0.5, velocityMs = 0.0)
    repeat(180) {
      dampedState = PhysicsSimulationEngine.stepSpringMass(dampedState, dampedParams, dtSeconds = 1.0 / 60.0)
    }
    val decayedEnergy = PhysicsSimulationEngine.computeSpringTelemetry(dampedState, dampedParams).totalEnergyJ
    assertTrue("Damped spring-mass must dissipate energy", decayedEnergy < initialEnergy * 0.2)
    assertTrue("Damped spring-mass amplitude should decay", abs(dampedState.displacementMeters) < 0.25)
  }

  @Test
  fun criticalDampingAndRegimeClassificationAreAccurate() {
    val springParams = SpringMassParams(springConstantNm = 25.0, massKg = 1.0)
    val bCrit = PhysicsSimulationEngine.computeCriticalDamping(
      mode = PhysicsSimulationMode.SPRING_MASS,
      pendulumParams = PendulumParams(),
      springParams = springParams
    )
    // b_crit = 2 * sqrt(k * m) = 2 * sqrt(25 * 1) = 10.0
    assertEquals(10.0, bCrit, 0.0001)

    val telemetryCrit = PhysicsSimulationEngine.computeSpringTelemetry(
      SpringMassState(),
      springParams.copy(dampingCoeff = bCrit)
    )
    assertEquals(1.0, telemetryCrit.dampingRatio, 0.001)
    assertEquals(DampingRegime.CRITICALLY_DAMPED, telemetryCrit.dampingRegime)

    assertEquals(DampingRegime.UNDAMPED, PhysicsSimulationEngine.classifyDampingRegime(0.0))
    assertEquals(DampingRegime.UNDERDAMPED, PhysicsSimulationEngine.classifyDampingRegime(0.35))
    assertEquals(DampingRegime.CRITICALLY_DAMPED, PhysicsSimulationEngine.classifyDampingRegime(1.0))
    assertEquals(DampingRegime.OVERDAMPED, PhysicsSimulationEngine.classifyDampingRegime(1.8))
  }
}
