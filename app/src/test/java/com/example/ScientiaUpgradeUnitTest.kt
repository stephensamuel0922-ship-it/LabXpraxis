package com.example

import com.example.data.EnhancedPracticalsData
import com.example.data.local.LABZONE_CLASS_LEVELS
import com.example.data.local.LabZoneUserStore
import com.example.engine.MatchItemKind
import com.example.engine.SemanticMatcher
import com.example.ui.components.SceneSpec
import com.example.ui.components.resolveScene
import org.junit.Assert.assertEquals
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
}
