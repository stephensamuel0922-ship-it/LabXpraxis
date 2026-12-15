package com.example

import com.example.data.LablockSimulationsData
import com.example.engine.ClinicalFlag
import com.example.engine.LablockClinicalEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LablockUnitTest {

  @Test
  fun cbc_calculates_indices_and_detects_microcytic_pattern() {
    val normalMale = LablockClinicalEngine.evaluateCbc(true, "14", "4.8", "42", "7", "250")
    assertEquals(87.5, normalMale.mcv, 0.1)
    assertEquals("", normalMale.morphologyHint)

    val microcytic = LablockClinicalEngine.evaluateCbc(false, "9.0", "4.5", "30", "6", "220")
    assertEquals(66.7, microcytic.mcv, 0.2)
    assertTrue(microcytic.morphologyHint.contains("microcytic"))
    assertEquals(ClinicalFlag.LOW, microcytic.rows.first().flag)
  }

  @Test
  fun codon_translation_transcribes_and_stops_at_stop_codon() {
    val res = LablockClinicalEngine.evaluateCodons("atggcctttaaatga")
    assertTrue(res.hasStartCodon)
    assertEquals("AUGGCCUUUAAAUGA", res.mRna)
    assertEquals(listOf("Met", "Ala", "Phe", "Lys", "Stop"), res.codons.map { it.aminoAcid })
    assertTrue(res.codons.last().isStop)
  }

  @Test
  fun punnett_square_computes_monohybrid_ratios() {
    val res = LablockClinicalEngine.evaluatePunnett("Aa", "Aa")
    assertEquals(1, res.countAA)
    assertEquals(2, res.countAa)
    assertEquals(1, res.countaa)
    assertEquals(3, res.dominantCount)
    assertEquals(1, res.recessiveCount)
  }

  @Test
  fun diagnostic_matrix_computes_sensitivity_specificity_ppv_npv() {
    val m = LablockClinicalEngine.evaluateDiagnosticMatrix("90", "20", "10", "180")
    assertEquals("90.0%", m.sensitivityPct)
    assertEquals("90.0%", m.specificityPct)
    assertEquals("81.8%", m.ppvPct)
    assertEquals("94.7%", m.npvPct)
    assertEquals("90.0%", m.accuracyPct)
  }

  @Test
  fun action_potential_fires_at_minus_55mv_threshold() {
    val sub = LablockClinicalEngine.evaluateActionPotential(10)
    assertEquals(-60, sub.membranePotentialMv)
    assertFalse(sub.thresholdReached)

    val supra = LablockClinicalEngine.evaluateActionPotential(15)
    assertEquals(-55, supra.membranePotentialMv)
    assertTrue(supra.thresholdReached)
  }

  @Test
  fun lablock_practicals_data_is_complete() {
    assertEquals(5, LablockSimulationsData.practicals.size)
    assertTrue(LablockSimulationsData.practicals.all { it.procedure.isNotEmpty() && it.quiz.isNotEmpty() && it.qa.isNotEmpty() })
  }
}
