package com.example.engine

data class BalancedReaction(
  val reactants: List<StoichSpecies>,
  val products: List<StoichSpecies>,
  val fullEquation: String,
  val limitingReagent: String? = null,
  val theoreticalYieldGrams: Double? = null
)

data class StoichSpecies(
  val formula: String,
  val coefficient: Int,
  val state: String = "aq"
)

object ChemicalBalancer {

  // Catalog of validated chemical equations balanced stoichiometrically
  private val balancedMap = mapOf(
    "kmno4_feso4_h2so4" to BalancedReaction(
      reactants = listOf(
        StoichSpecies("KMnO4", 2, "aq"),
        StoichSpecies("FeSO4", 10, "aq"),
        StoichSpecies("H2SO4", 8, "aq")
      ),
      products = listOf(
        StoichSpecies("K2SO4", 1, "aq"),
        StoichSpecies("MnSO4", 2, "aq"),
        StoichSpecies("Fe2(SO4)3", 5, "aq"),
        StoichSpecies("H2O", 8, "l")
      ),
      fullEquation = "2 KMnO4 + 10 FeSO4 + 8 H2SO4 -> K2SO4 + 2 MnSO4 + 5 Fe2(SO4)3 + 8 H2O"
    ),
    "hcl_naoh" to BalancedReaction(
      reactants = listOf(StoichSpecies("HCl", 1, "aq"), StoichSpecies("NaOH", 1, "aq")),
      products = listOf(StoichSpecies("NaCl", 1, "aq"), StoichSpecies("H2O", 1, "l")),
      fullEquation = "HCl(aq) + NaOH(aq) -> NaCl(aq) + H2O(l)"
    ),
    "caco3_hcl" to BalancedReaction(
      reactants = listOf(StoichSpecies("CaCO3", 1, "s"), StoichSpecies("HCl", 2, "aq")),
      products = listOf(
        StoichSpecies("CaCl2", 1, "aq"),
        StoichSpecies("H2O", 1, "l"),
        StoichSpecies("CO2", 1, "g")
      ),
      fullEquation = "CaCO3(s) + 2 HCl(aq) -> CaCl2(aq) + H2O(l) + CO2(g)↑"
    ),
    "agno3_nacl" to BalancedReaction(
      reactants = listOf(StoichSpecies("AgNO3", 1, "aq"), StoichSpecies("NaCl", 1, "aq")),
      products = listOf(StoichSpecies("AgCl", 1, "s"), StoichSpecies("NaNO3", 1, "aq")),
      fullEquation = "AgNO3(aq) + NaCl(aq) -> AgCl(s)↓ + NaNO3(aq)"
    ),
    "pbno3_2_ki" to BalancedReaction(
      reactants = listOf(StoichSpecies("Pb(NO3)2", 1, "aq"), StoichSpecies("KI", 2, "aq")),
      products = listOf(StoichSpecies("PbI2", 1, "s"), StoichSpecies("KNO3", 2, "aq")),
      fullEquation = "Pb(NO3)2(aq) + 2 KI(aq) -> PbI2(s)↓ + 2 KNO3(aq)"
    ),
    "cuso4_naoh" to BalancedReaction(
      reactants = listOf(StoichSpecies("CuSO4", 1, "aq"), StoichSpecies("NaOH", 2, "aq")),
      products = listOf(StoichSpecies("Cu(OH)2", 1, "s"), StoichSpecies("Na2SO4", 1, "aq")),
      fullEquation = "CuSO4(aq) + 2 NaOH(aq) -> Cu(OH)2(s)↓ + Na2SO4(aq)"
    ),
    "na2s2o3_hcl" to BalancedReaction(
      reactants = listOf(StoichSpecies("Na2S2O3", 1, "aq"), StoichSpecies("HCl", 2, "aq")),
      products = listOf(
        StoichSpecies("NaCl", 2, "aq"),
        StoichSpecies("SO2", 1, "g"),
        StoichSpecies("S", 1, "s"),
        StoichSpecies("H2O", 1, "l")
      ),
      fullEquation = "Na2S2O3(aq) + 2 HCl(aq) -> 2 NaCl(aq) + SO2(g)↑ + S(s)↓ + H2O(l)"
    )
  )

  fun getBalanced(key: String): BalancedReaction? = balancedMap[key.lowercase()]

  fun calculateStoichiometry(
    molesReactantA: Double,
    molesReactantB: Double,
    coeffA: Int,
    coeffB: Int
  ): Pair<String, Double> {
    val equivA = molesReactantA / coeffA
    val equivB = molesReactantB / coeffB
    return if (equivA <= equivB) {
      Pair("Reactant A", equivA)
    } else {
      Pair("Reactant B", equivB)
    }
  }
}
