package com.example

import com.example.engine.ChemicalReactionSimulationController
import com.example.engine.createGoldenRainPreset
import com.example.engine.createHaberBoschPreset
import com.example.engine.createNO2DimerizationPreset
import com.example.engine.createPeroxideDecompositionPreset
import com.example.engine.model.InteractionEventType
import com.example.engine.model.ReactionSimulationStatus
import com.example.engine.model.ReactionSubstance
import com.example.engine.model.SubstancePhase
import com.example.engine.model.SubstanceRole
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
class ChemicalReactionSimulationControllerTest {

  @Test
  fun `verify substance consumption and product generation during simulation step`() {
    val controller = ChemicalReactionSimulationController(createHaberBoschPreset())
    val initialState = controller.reactionState.value

    val initialN2 = initialState.substances.first { it.id == "n2" }.currentConcentrationMolar
    val initialH2 = initialState.substances.first { it.id == "h2" }.currentConcentrationMolar
    val initialNH3 = initialState.substances.first { it.id == "nh3" }.currentConcentrationMolar

    assertEquals(1.0, initialN2, 1e-4)
    assertEquals(3.0, initialH2, 1e-4)
    assertEquals(0.0, initialNH3, 1e-4)

    // Execute 10 discrete simulation steps of 1 second each
    repeat(10) {
      controller.step(1.0)
    }

    val updatedState = controller.reactionState.value
    val updatedN2 = updatedState.substances.first { it.id == "n2" }.currentConcentrationMolar
    val updatedH2 = updatedState.substances.first { it.id == "h2" }.currentConcentrationMolar
    val updatedNH3 = updatedState.substances.first { it.id == "nh3" }.currentConcentrationMolar

    // Reactants should be consumed, products generated
    assertTrue("N2 concentration should decrease", updatedN2 < initialN2)
    assertTrue("H2 concentration should decrease", updatedH2 < initialH2)
    assertTrue("NH3 concentration should increase", updatedNH3 > initialNH3)

    // Stoichiometric consumption ratio check: deltaH2 should be ~3 * deltaN2
    val deltaN2 = initialN2 - updatedN2
    val deltaH2 = initialH2 - updatedH2
    assertEquals(3.0 * deltaN2, deltaH2, 0.05)

    // Conversion % should be positive
    assertTrue("Conversion % should be greater than 0", updatedState.conversionPercent > 0.0)
    assertTrue("Telemetry history should record snapshots", updatedState.telemetryHistory.isNotEmpty())
  }

  @Test
  fun `verify Arrhenius temperature dependence and kinetics acceleration`() {
    val controller = ChemicalReactionSimulationController(createHaberBoschPreset())

    // Initial state at 300 K
    controller.setTemperature(300.0)
    val rateAt300K = controller.reactionState.value.kinetics.rateConstantK

    // Increase temperature to 600 K
    controller.setTemperature(600.0)
    val rateAt600K = controller.reactionState.value.kinetics.rateConstantK

    // Rate constant k must exponentially increase with temperature: k = A * exp(-Ea / RT)
    assertTrue("Rate constant k at 600 K must be significantly higher than at 300 K", rateAt600K > rateAt300K * 10.0)

    // Boltzmann fraction e^(-Ea / RT) must also be higher
    val fractionAt300K = controller.reactionState.value.kinetics.boltzmannActivationFraction
    controller.setTemperature(300.0)
    val fractionLower = controller.reactionState.value.kinetics.boltzmannActivationFraction
    assertTrue(fractionAt300K > fractionLower || fractionAt300K == fractionLower)
  }

  @Test
  fun `verify catalyst lowers effective activation energy and increases rate constant`() {
    val controller = ChemicalReactionSimulationController(createHaberBoschPreset())

    // Remove catalyst concentration
    controller.setCatalystConcentration("fe_catalyst", 0.0)
    val uncatalyzedEa = controller.reactionState.value.kinetics.activationEnergyJoules
    val uncatalyzedK = controller.reactionState.value.kinetics.rateConstantK

    // Add 1.0 M catalyst
    controller.setCatalystConcentration("fe_catalyst", 1.0)
    val catalyzedEa = controller.reactionState.value.kinetics.activationEnergyJoules
    val catalyzedK = controller.reactionState.value.kinetics.rateConstantK

    assertTrue("Catalyst must lower effective activation energy", catalyzedEa < uncatalyzedEa)
    assertTrue("Catalyst must increase reaction rate constant", catalyzedK > uncatalyzedK)
  }

  @Test
  fun `verify exothermic reaction enthalpy generates thermal rise in solution`() {
    val controller = ChemicalReactionSimulationController(createPeroxideDecompositionPreset())
    val initialTemp = controller.reactionState.value.thermodynamics.temperatureKelvin

    // Run rapid decomposition
    repeat(15) {
      controller.step(0.5)
    }

    val finalTemp = controller.reactionState.value.thermodynamics.temperatureKelvin
    assertTrue("Exothermic peroxide decomposition (-196 kJ/mol) should release heat into solution", finalTemp > initialTemp)
  }

  @Test
  fun `verify external heat source increases reaction temperature`() {
    val controller = ChemicalReactionSimulationController(createHaberBoschPreset())
    controller.setTemperature(300.0)
    val tempBeforeHeating = controller.reactionState.value.thermodynamics.temperatureKelvin

    // Turn on Bunsen burner at 100% power
    controller.setExternalHeatSource(active = true, powerRatio = 1.0)

    repeat(5) {
      controller.step(1.0)
    }

    val tempAfterHeating = controller.reactionState.value.thermodynamics.temperatureKelvin
    assertTrue("Active flame must heat reaction vessel", tempAfterHeating > tempBeforeHeating)
  }

  @Test
  fun `verify phase change detection for insoluble precipitate and gas evolution`() {
    // 1. Golden Rain precipitation
    val goldenRainController = ChemicalReactionSimulationController(createGoldenRainPreset())
    assertFalse(goldenRainController.reactionState.value.hasPrecipitate)

    goldenRainController.step(1.0)
    assertTrue("Lead(II) iodide precipitation must be flagged", goldenRainController.reactionState.value.hasPrecipitate)
    assertEquals("Lead(II) Iodide", goldenRainController.reactionState.value.precipitateName)
    assertTrue(goldenRainController.reactionState.value.solutionTurbidity > 0.5f)

    // 2. Peroxide gas evolution
    val peroxideController = ChemicalReactionSimulationController(createPeroxideDecompositionPreset())
    peroxideController.step(1.0)
    assertTrue("O2 gas effervescence should be flagged", peroxideController.reactionState.value.isEffervescing)
    assertEquals("O₂", peroxideController.reactionState.value.gasEvolvedName)
  }

  @Test
  fun `verify dynamic substance addition during ongoing reaction`() {
    val controller = ChemicalReactionSimulationController(createHaberBoschPreset())
    val initialReactantCount = controller.reactionState.value.substances.size

    val newCatalyst = ReactionSubstance(
      id = "pt_promoter",
      name = "Platinum Promoter",
      formula = "Pt",
      role = SubstanceRole.CATALYST,
      phase = SubstancePhase.SOLID,
      initialConcentrationMolar = 0.5,
      currentConcentrationMolar = 0.5,
      currentMoles = 0.05
    )

    controller.addSubstance(newCatalyst)
    val updatedState = controller.reactionState.value

    assertEquals(initialReactantCount + 1, updatedState.substances.size)
    assertNotNull(updatedState.substances.firstOrNull { it.id == "pt_promoter" })
    assertTrue("Interaction event must be logged", updatedState.recentInteractions.any { it.title.contains("Platinum") })
  }

  @Test
  fun `verify simulation pause and reset restoration`() {
    val controller = ChemicalReactionSimulationController(createHaberBoschPreset())
    repeat(10) { controller.step(1.0) }

    assertTrue(controller.reactionState.value.conversionPercent > 0.0)
    assertTrue(controller.reactionState.value.elapsedTimeSeconds > 0.0)

    controller.reset()
    val resetState = controller.reactionState.value

    assertEquals(ReactionSimulationStatus.READY, resetState.status)
    assertEquals(0.0, resetState.elapsedTimeSeconds, 1e-6)
    assertEquals(0.0, resetState.conversionPercent, 1e-6)
    assertEquals(1.0, resetState.substances.first { it.id == "n2" }.currentConcentrationMolar, 1e-6)
  }

  @Test
  fun `verify Le Chatelier pressure effect and collision frequency scaling`() {
    val controller = ChemicalReactionSimulationController(createHaberBoschPreset())

    controller.setPressure(1.0)
    val zAt1Atm = controller.reactionState.value.kinetics.collisionFrequencyZ
    val yieldAt1Atm = controller.reactionState.value.thermodynamics.equilibriumYieldPercent

    controller.setPressure(30.0)
    val zAt30Atm = controller.reactionState.value.kinetics.collisionFrequencyZ
    val yieldAt30Atm = controller.reactionState.value.thermodynamics.equilibriumYieldPercent

    assertTrue("Collision frequency Z must be much higher at 30 atm", zAt30Atm > zAt1Atm * 20.0)
    assertTrue("Equilibrium yield of ammonia must increase with pressure (Le Chatelier)", yieldAt30Atm > yieldAt1Atm)
  }
}
