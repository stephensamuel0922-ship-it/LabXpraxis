package com.example

import com.example.data.EnhancedPracticalsData
import com.example.data.local.LABZONE_CLASS_LEVELS
import com.example.data.local.LabZoneUserStore
import com.example.engine.BondCategory
import com.example.engine.MatchItemKind
import com.example.engine.MolecularBondingEngine
import com.example.engine.SemanticMatcher
import com.example.engine.TitrationIndicatorId
import com.example.engine.TitrationSimulationEngine
import com.example.engine.TitrationSystemId
import com.example.ui.components.SceneSpec
import com.example.ui.components.resolveScene
import com.example.ui.screens.tutor.AssistantFocusMode
import com.example.ui.screens.tutor.LabSimulationContext
import com.example.ui.screens.tutor.buildContextualQuickPrompts
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ScientiaUpgradeUnitTest {

  @Test
  fun testResolveSceneMappings() {
    assertTrue(resolveScene("bio-para-malaria-smear") is SceneSpec.Malaria)
    assertTrue(resolveScene("micro-01-gram-staining") is SceneSpec.Gram)
    assertTrue(resolveScene("bio-hema-abo") is SceneSpec.BloodGroup)
    assertTrue(resolveScene("bio-hema-smear") is SceneSpec.Blood)
    assertTrue(resolveScene("helminth-ova-stool") is SceneSpec.Parasite)
    assertTrue(resolveScene("chem-01-strong-acid-base") is SceneSpec.LabVessel)
    assertTrue(resolveScene("bio-01-cell-microscopy") is SceneSpec.Microscope)
  }

  @Test
  fun testEnhancedPracticalsIntegrity() {
    assertEquals(6, EnhancedPracticalsData.list.size)
    EnhancedPracticalsData.list.forEach { practical ->
      assertTrue(practical.steps.isNotEmpty())
      assertTrue(practical.viva.isNotBlank())
      assertTrue(practical.africaNote.isNotBlank())
      if (practical.isMedicalHealthLab) {
        assertTrue(
          "Health lab ${practical.id} must include clinic safety reminder",
          practical.africaNote.contains("health worker or clinic", ignoreCase = true) ||
            practical.steps.last().why.contains("health worker or clinic", ignoreCase = true)
        )
      }
    }
  }

  @Test
  fun testIchc2027ProblemsIntegrity() {
    val problems = EnhancedPracticalsData.ichcProblems
    assertEquals(5, problems.size)
    assertEquals(listOf("Problem A", "Problem B", "Problem C", "Problem D", "Problem E"), problems.map { it.code })
    problems.forEach { p ->
      assertTrue(p.tasks.isNotEmpty())
      assertTrue(p.stepHints.isNotEmpty())
      assertTrue(p.verifiedSolution.isNotEmpty())
    }
  }

  @Test
  fun testSemanticMatcherRanking() {
    val titrationMatches = SemanticMatcher.search("acid base titration phenolphthalein")
    assertTrue(titrationMatches.isNotEmpty())
    assertTrue(
      "Expected titration lab or phenolphthalein reagent in top results",
      titrationMatches.take(5).any {
        it.title.contains("Acid-Base", ignoreCase = true) || it.title.contains("Phenolphthalein", ignoreCase = true)
      }
    )

    val malariaMatches = SemanticMatcher.search("plasmodium giemsa blood smear", expandedTerms = listOf("malaria", "trophozoite"))
    assertTrue(malariaMatches.isNotEmpty())
    assertTrue(
      "Expected malaria smear practical or clinical sim",
      malariaMatches.take(5).any {
        it.title.contains("Malaria", ignoreCase = true) &&
          (it.kind == MatchItemKind.PRACTICAL_3D || it.kind == MatchItemKind.CLINICAL_SIM)
      }
    )
  }

  @Test
  fun testLabZoneProfileValidationAndLevels() {
    assertEquals(
      listOf("S1", "S2", "S3", "S4", "University", "Medical Student", "Other"),
      LABZONE_CLASS_LEVELS
    )
    assertEquals(
      "Please enter your name and select your class to continue.",
      LabZoneUserStore.validateProfileInput("", "S1")
    )
    assertEquals(
      "Please enter your name and select your class to continue.",
      LabZoneUserStore.validateProfileInput("   ", "University")
    )
    assertEquals(
      "Please enter your name and select your class to continue.",
      LabZoneUserStore.validateProfileInput("Amina Kato", "")
    )
    assertEquals(
      "Please enter your name and select your class to continue.",
      LabZoneUserStore.validateProfileInput("Amina Kato", "UnknownLevel")
    )
    LABZONE_CLASS_LEVELS.forEach { level ->
      assertNull(
        "Expected valid profile input for level $level",
        LabZoneUserStore.validateProfileInput("Amina Kato", level)
      )
    }
  }

  @Test
  fun testMolecularBondingEngineAnalysis() {
    // Bond polarity classification
    assertEquals(BondCategory.IONIC, MolecularBondingEngine.classifyBond("Na", "Cl").first)
    assertEquals(BondCategory.POLAR_COVALENT, MolecularBondingEngine.classifyBond("O", "H").first)
    assertEquals(BondCategory.NONPOLAR_COVALENT, MolecularBondingEngine.classifyBond("C", "H").first)

    // Water preset recognition & octet check
    val water = MolecularBondingEngine.presets.first { it.id == "water" }
    val waterAnalysis = MolecularBondingEngine.analyze(water.atoms, water.bonds)
    assertTrue(waterAnalysis.isConnected)
    assertTrue(waterAnalysis.allAtomsSatisfied)
    assertNotNull(waterAnalysis.recognizedMolecule)
    assertEquals("Water", waterAnalysis.recognizedMolecule?.name)
    assertEquals(18.015, waterAnalysis.molarMassGPerMol, 0.05)

    // NaCl ionic transfer recognition
    val nacl = MolecularBondingEngine.presets.first { it.id == "nacl" }
    val naclAnalysis = MolecularBondingEngine.analyze(nacl.atoms, nacl.bonds)
    assertTrue(naclAnalysis.allAtomsSatisfied)
    assertEquals("Sodium Chloride", naclAnalysis.recognizedMolecule?.name)
    assertEquals(BondCategory.IONIC, naclAnalysis.bondInspections.first().category)
  }

  @Test
  fun testTitrationSimulationEngineAccuracy() {
    // 25 mL of 0.10 M HCl + 0.10 M NaOH -> Veq = 25.0 mL, pH = 7.00
    val eqVolStrong = TitrationSimulationEngine.equivalenceVolumeMl(TitrationSystemId.HCL_NAOH, 25.0, 0.10, 0.10)
    assertEquals(25.0, eqVolStrong, 0.01)
    val phEqStrong = TitrationSimulationEngine.computePh(TitrationSystemId.HCL_NAOH, 25.0, 0.10, 0.10, 25.0)
    assertEquals(7.00, phEqStrong, 0.05)

    // Weak acid (CH3COOH, pKa = 4.74) at half-equivalence (12.5 mL) -> pH ≈ 4.74; at equivalence (25 mL) -> basic (~8.72)
    val phHalfWeakAcid = TitrationSimulationEngine.computePh(TitrationSystemId.CH3COOH_NAOH, 25.0, 0.10, 0.10, 12.5)
    assertEquals(4.74, phHalfWeakAcid, 0.10)
    val phEqWeakAcid = TitrationSimulationEngine.computePh(TitrationSystemId.CH3COOH_NAOH, 25.0, 0.10, 0.10, 25.0)
    assertTrue("Weak acid + strong base equivalence pH should be basic (>8.2), was $phEqWeakAcid", phEqWeakAcid > 8.2)

    // Weak base (NH3) + Strong acid (HCl) equivalence -> acidic (<6.0)
    val phEqWeakBase = TitrationSimulationEngine.computePh(TitrationSystemId.NH3_HCL, 25.0, 0.10, 0.10, 25.0)
    assertTrue("Weak base + strong acid equivalence pH should be acidic (<6.0), was $phEqWeakBase", phEqWeakBase < 6.0)

    // Diprotic H2SO4 requires 2x NaOH volume
    val eqVolDiprotic = TitrationSimulationEngine.equivalenceVolumeMl(TitrationSystemId.H2SO4_NAOH, 25.0, 0.10, 0.10)
    assertEquals(50.0, eqVolDiprotic, 0.01)

    // Indicator suitability check
    val snap = TitrationSimulationEngine.evaluateSnapshot(
      system = TitrationSystemId.CH3COOH_NAOH,
      indicator = TitrationIndicatorId.PHENOLPHTHALEIN,
      analyteVolumeMl = 25.0,
      analyteMolarity = 0.10,
      titrantMolarity = 0.10,
      volumeAddedMl = 25.0
    )
    assertTrue(snap.indicatorSuitable)
  }

  @Test
  fun testAssistantHypothesisAndSafetyPrompts() {
    val ctx = LabSimulationContext(
      experimentTitle = "Titration Bench: Weak Acid + Strong Base",
      reagentsInVessel = listOf("CH3COOH", "NaOH"),
      ph = 4.74
    )
    val hypothesisPrompts = buildContextualQuickPrompts(ctx, AssistantFocusMode.HYPOTHESIS)
    assertTrue(hypothesisPrompts.any { it.contains("hypothesis", ignoreCase = true) })
    assertTrue(hypothesisPrompts.any { it.contains("variables", ignoreCase = true) })

    val safetyPrompts = buildContextualQuickPrompts(ctx, AssistantFocusMode.SAFETY)
    assertTrue(safetyPrompts.any { it.contains("PPE", ignoreCase = true) })
    assertTrue(safetyPrompts.any { it.contains("spill", ignoreCase = true) })
  }
}
