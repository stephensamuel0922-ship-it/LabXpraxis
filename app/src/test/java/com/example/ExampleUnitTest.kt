package com.example

import androidx.compose.ui.graphics.Color
import com.example.data.model.VesselSpecies
import com.example.engine.ChemicalBalancer
import com.example.engine.PhEngine
import com.example.engine.ReactionEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {

  @Test
  fun testPhNeutralWater() {
    val ph = PhEngine.calculatePh(emptyList())
    assertEquals(7.0, ph, 0.01)
  }

  @Test
  fun testPhStrongAcid() {
    val hcl = VesselSpecies(
      chemicalId = "hcl",
      name = "Hydrochloric Acid",
      formula = "HCl",
      volumeMl = 100.0,
      moles = 0.1, // 1 M
      color = Color.Transparent
    )
    val ph = PhEngine.calculatePh(listOf(hcl))
    assertTrue("pH of 1 M HCl should be near 1.0", ph <= 1.5)
  }

  @Test
  fun testChemicalReactionLeadIodidePrecipitate() {
    val species = listOf(
      VesselSpecies("pbno3_2", "Lead(II) Nitrate", "Pb(NO3)2", 20.0, 0.004, Color.Transparent),
      VesselSpecies("ki", "Potassium Iodide", "KI", 20.0, 0.01, Color.Transparent)
    )
    val reaction = ReactionEngine.evaluateReactions(species, currentTemp = 22.0, hasFlame = false)
    assertNotNull(reaction)
    assertTrue("Should form yellow precipitate of PbI2", reaction?.precipitateFormed == true)
  }

  @Test
  fun testChemicalBalancerCatalog() {
    val kmno4Bal = ChemicalBalancer.getBalanced("kmno4_feso4_h2so4")
    assertNotNull(kmno4Bal)
    assertEquals(
      "2 KMnO4 + 10 FeSO4 + 8 H2SO4 -> K2SO4 + 2 MnSO4 + 5 Fe2(SO4)3 + 8 H2O",
      kmno4Bal?.fullEquation
    )
  }

  @Test
  fun testParseCustomReactionDirect() {
    val r = com.example.engine.reaction.LabStoichiometryEngine.parseCustomReaction("2 H2 + O2 -> 2 H2O")
    assertTrue(r.isSuccess)
    assertEquals(2, r.getOrThrow().reactants.size)
  }
}
