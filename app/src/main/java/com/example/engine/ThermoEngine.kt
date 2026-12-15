package com.example.engine

object ThermoEngine {

  const val AMBIENT_TEMP_CELSIUS = 22.0
  const val BOILING_POINT_WATER = 100.0
  private const val HEAT_CAPACITY_WATER = 4.184 // J/(g·°C)
  private const val COOLING_CONSTANT_K = 0.025 // per second

  fun calculateReactionTempRise(
    deltaH_kJ_per_mol: Double,
    molesReacted: Double,
    totalVolumeMl: Double
  ): Double {
    if (totalVolumeMl <= 0.0) return 0.0
    val massGrams = totalVolumeMl * 1.0 // density approx 1 g/mL
    val heatJoules = -deltaH_kJ_per_mol * molesReacted * 1000.0 // exothermic gives positive heat
    val deltaT = heatJoules / (massGrams * HEAT_CAPACITY_WATER)
    return deltaT.coerceIn(-50.0, 80.0)
  }

  fun updateTemperature(
    currentTemp: Double,
    hasActiveFlame: Boolean,
    flamePower: Float, // 0.0 to 1.0
    deltaTimeSeconds: Double
  ): Double {
    var newTemp = currentTemp

    if (hasActiveFlame) {
      // Heating from Bunsen burner (higher power heats faster)
      val maxFlameTemp = 100.0 // aqueous solution boiling plateau
      val heatingRate = 12.0 * flamePower // °C per sec
      newTemp += heatingRate * deltaTimeSeconds
      if (newTemp > maxFlameTemp) {
        newTemp = maxFlameTemp // plateau at boiling point
      }
    } else {
      // Newton's law of cooling toward ambient 22 °C
      val diff = newTemp - AMBIENT_TEMP_CELSIUS
      val cooling = COOLING_CONSTANT_K * diff * deltaTimeSeconds
      newTemp -= cooling
    }

    return newTemp.coerceIn(AMBIENT_TEMP_CELSIUS, 100.0)
  }
}
