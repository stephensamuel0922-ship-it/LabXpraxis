package com.example.engine

import androidx.compose.ui.graphics.Color
import com.example.data.model.VesselSpecies

object PhEngine {

  fun calculatePh(species: List<VesselSpecies>): Double {
    if (species.isEmpty()) return 7.0

    var totalMolesH = 0.0
    var totalMolesOH = 0.0
    var totalVolumeL = 0.0

    for (s in species) {
      val volL = s.volumeMl / 1000.0
      totalVolumeL += volL
      val id = s.chemicalId.lowercase()

      when (id) {
        "hcl" -> totalMolesH += s.moles * 1.0 // monoprotic strong
        "h2so4" -> totalMolesH += s.moles * 2.0 // diprotic strong
        "hno3" -> totalMolesH += s.moles * 1.0
        "ch3cooh" -> {
          // weak acid dissociation Ka = 1.8e-5
          val c = s.moles / (if (volL > 0) volL else 0.001)
          val hPlus = Math.sqrt(1.8e-5 * c)
          totalMolesH += hPlus * volL
        }
        "naoh" -> totalMolesOH += s.moles * 1.0
        "koh" -> totalMolesOH += s.moles * 1.0
        "nh3" -> {
          // weak base Kb = 1.8e-5
          val c = s.moles / (if (volL > 0) volL else 0.001)
          val ohMinus = Math.sqrt(1.8e-5 * c)
          totalMolesOH += ohMinus * volL
        }
        "na2co3" -> totalMolesOH += s.moles * 0.1
        "nahco3" -> totalMolesOH += s.moles * 0.01
      }
    }

    if (totalVolumeL <= 0.0001) return 7.0

    val netMolesH = totalMolesH - totalMolesOH
    return when {
      Math.abs(netMolesH) < 1e-8 -> 7.00
      netMolesH > 0 -> {
        val concH = netMolesH / totalVolumeL
        val ph = -Math.log10(concH.coerceAtLeast(1e-14))
        ph.coerceIn(0.0, 7.0)
      }
      else -> {
        val concOH = -netMolesH / totalVolumeL
        val poh = -Math.log10(concOH.coerceAtLeast(1e-14))
        val ph = 14.0 - poh
        ph.coerceIn(7.0, 14.0)
      }
    }
  }

  // Visual pH Spectrum color (Universal indicator mapping)
  fun getPhColor(ph: Double): Color {
    return when {
      ph < 2.0 -> Color(0xFFEF4444) // Bright Red
      ph < 4.0 -> Color(0xFFF97316) // Orange
      ph < 6.0 -> Color(0xFFFACC15) // Yellow
      ph < 7.5 -> Color(0xFF22C55E) // Green (Neutral)
      ph < 9.0 -> Color(0xFF06B6D4) // Cyan / Blue-Green
      ph < 11.5 -> Color(0xFF3B82F6) // Deep Blue
      else -> Color(0xFF8B5CF6) // Violet / Purple
    }
  }

  // Indicator specific color
  fun getIndicatorColor(indicatorId: String, ph: Double): Color {
    return when (indicatorId.lowercase()) {
      "phenolphthalein" -> {
        if (ph >= 8.2) Color(0xFFF43F5E) else Color(0x10FFFFFF)
      }
      "methyl_orange" -> {
        if (ph < 3.1) Color(0xFFDC2626) else if (ph <= 4.4) Color(0xFFEA580C) else Color(0xFFFACC15)
      }
      "bromothymol_blue" -> {
        if (ph < 6.0) Color(0xFFFACC15) else if (ph <= 7.6) Color(0xFF16A34A) else Color(0xFF2563EB)
      }
      "universal_indicator" -> getPhColor(ph)
      else -> getPhColor(ph)
    }
  }
}
