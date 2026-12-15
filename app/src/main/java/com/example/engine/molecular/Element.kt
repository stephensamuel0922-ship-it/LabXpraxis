package com.example.engine.molecular

/**
 * Standard IUPAC Chemical Element representation for molecular mass and reaction modeling.
 */
data class Element(
  val atomicNumber: Int,
  val symbol: String,
  val name: String,
  val atomicMass: Double, // in g/mol or atomic mass units (u)
  val category: String = "Nonmetal",
  val period: Int = 1,
  val group: Int = 1
)

/**
 * Authoritative IUPAC standard atomic weights table and element registry.
 */
object ElementRegistry {

  private val elementsList = listOf(
    Element(1, "H", "Hydrogen", 1.008, "Reactive Nonmetal", 1, 1),
    Element(2, "He", "Helium", 4.0026, "Noble Gas", 1, 18),
    Element(3, "Li", "Lithium", 6.94, "Alkali Metal", 2, 1),
    Element(4, "Be", "Beryllium", 9.0122, "Alkaline Earth Metal", 2, 2),
    Element(5, "B", "Boron", 10.81, "Metalloid", 2, 13),
    Element(6, "C", "Carbon", 12.011, "Reactive Nonmetal", 2, 14),
    Element(7, "N", "Nitrogen", 14.007, "Reactive Nonmetal", 2, 15),
    Element(8, "O", "Oxygen", 15.999, "Reactive Nonmetal", 2, 16),
    Element(9, "F", "Fluorine", 18.998, "Reactive Nonmetal", 2, 17),
    Element(10, "Ne", "Neon", 20.180, "Noble Gas", 2, 18),
    Element(11, "Na", "Sodium", 22.990, "Alkali Metal", 3, 1),
    Element(12, "Mg", "Magnesium", 24.305, "Alkaline Earth Metal", 3, 2),
    Element(13, "Al", "Aluminum", 26.982, "Post-Transition Metal", 3, 13),
    Element(14, "Si", "Silicon", 28.085, "Metalloid", 3, 14),
    Element(15, "P", "Phosphorus", 30.974, "Reactive Nonmetal", 3, 15),
    Element(16, "S", "Sulfur", 32.06, "Reactive Nonmetal", 3, 16),
    Element(17, "Cl", "Chlorine", 35.45, "Reactive Nonmetal", 3, 17),
    Element(18, "Ar", "Argon", 39.95, "Noble Gas", 3, 18),
    Element(19, "K", "Potassium", 39.098, "Alkali Metal", 4, 1),
    Element(20, "Ca", "Calcium", 40.078, "Alkaline Earth Metal", 4, 2),
    Element(21, "Sc", "Scandium", 44.956, "Transition Metal", 4, 3),
    Element(22, "Ti", "Titanium", 47.867, "Transition Metal", 4, 4),
    Element(23, "V", "Vanadium", 50.942, "Transition Metal", 4, 5),
    Element(24, "Cr", "Chromium", 51.996, "Transition Metal", 4, 6),
    Element(25, "Mn", "Manganese", 54.938, "Transition Metal", 4, 7),
    Element(26, "Fe", "Iron", 55.845, "Transition Metal", 4, 8),
    Element(27, "Co", "Cobalt", 58.933, "Transition Metal", 4, 9),
    Element(28, "Ni", "Nickel", 58.693, "Transition Metal", 4, 10),
    Element(29, "Cu", "Copper", 63.546, "Transition Metal", 4, 11),
    Element(30, "Zn", "Zinc", 65.38, "Transition Metal", 4, 12),
    Element(31, "Ga", "Gallium", 69.723, "Post-Transition Metal", 4, 13),
    Element(32, "Ge", "Germanium", 72.630, "Metalloid", 4, 14),
    Element(33, "As", "Arsenic", 74.922, "Metalloid", 4, 15),
    Element(34, "Se", "Selenium", 78.971, "Reactive Nonmetal", 4, 16),
    Element(35, "Br", "Bromine", 79.904, "Reactive Nonmetal", 4, 17),
    Element(36, "Kr", "Krypton", 83.798, "Noble Gas", 4, 18),
    Element(37, "Rb", "Rubidium", 85.468, "Alkali Metal", 5, 1),
    Element(38, "Sr", "Strontium", 87.62, "Alkaline Earth Metal", 5, 2),
    Element(39, "Y", "Yttrium", 88.906, "Transition Metal", 5, 3),
    Element(40, "Zr", "Zirconium", 91.224, "Transition Metal", 5, 4),
    Element(41, "Nb", "Niobium", 92.906, "Transition Metal", 5, 5),
    Element(42, "Mo", "Molybdenum", 95.95, "Transition Metal", 5, 6),
    Element(43, "Tc", "Technetium", 98.0, "Transition Metal", 5, 7),
    Element(44, "Ru", "Ruthenium", 101.07, "Transition Metal", 5, 8),
    Element(45, "Rh", "Rhodium", 102.91, "Transition Metal", 5, 9),
    Element(46, "Pd", "Palladium", 106.42, "Transition Metal", 5, 10),
    Element(47, "Ag", "Silver", 107.87, "Transition Metal", 5, 11),
    Element(48, "Cd", "Cadmium", 112.41, "Transition Metal", 5, 12),
    Element(49, "In", "Indium", 114.82, "Post-Transition Metal", 5, 13),
    Element(50, "Sn", "Tin", 118.71, "Post-Transition Metal", 5, 14),
    Element(51, "Sb", "Antimony", 121.76, "Metalloid", 5, 15),
    Element(52, "Te", "Tellurium", 127.60, "Metalloid", 5, 16),
    Element(53, "I", "Iodine", 126.90, "Reactive Nonmetal", 5, 17),
    Element(54, "Xe", "Xenon", 131.29, "Noble Gas", 5, 18),
    Element(55, "Cs", "Cesium", 132.91, "Alkali Metal", 6, 1),
    Element(56, "Ba", "Barium", 137.33, "Alkaline Earth Metal", 6, 2),
    Element(57, "La", "Lanthanum", 138.91, "Lanthanide", 6, 3),
    Element(58, "Ce", "Cerium", 140.12, "Lanthanide", 6, 0),
    Element(59, "Pr", "Praseodymium", 140.91, "Lanthanide", 6, 0),
    Element(60, "Nd", "Neodymium", 144.24, "Lanthanide", 6, 0),
    Element(74, "W", "Tungsten", 183.84, "Transition Metal", 6, 6),
    Element(78, "Pt", "Platinum", 195.08, "Transition Metal", 6, 10),
    Element(79, "Au", "Gold", 196.97, "Transition Metal", 6, 11),
    Element(80, "Hg", "Mercury", 200.59, "Transition Metal", 6, 12),
    Element(82, "Pb", "Lead", 207.2, "Post-Transition Metal", 6, 14),
    Element(83, "Bi", "Bismuth", 208.98, "Post-Transition Metal", 6, 15),
    Element(86, "Rn", "Radon", 222.0, "Noble Gas", 6, 18),
    Element(88, "Ra", "Radium", 226.0, "Alkaline Earth Metal", 7, 2),
    Element(92, "U", "Uranium", 238.03, "Actinide", 7, 0)
  )

  private val bySymbolMap: Map<String, Element> = elementsList.associateBy { it.symbol }
  private val bySymbolCaseInsensitive: Map<String, Element> = elementsList.associateBy { it.symbol.lowercase() }
  private val byAtomicNumberMap: Map<Int, Element> = elementsList.associateBy { it.atomicNumber }
  private val byNameMap: Map<String, Element> = elementsList.associateBy { it.name.lowercase() }

  val allElements: List<Element> get() = elementsList

  /**
   * Finds an element by symbol (e.g. "Fe", "O", "Na").
   * Performs standard matching first, then case-insensitive fallback.
   */
  fun getBySymbol(symbol: String): Element? {
    val clean = symbol.trim()
    return bySymbolMap[clean] ?: bySymbolCaseInsensitive[clean.lowercase()]
  }

  fun getByAtomicNumber(atomicNumber: Int): Element? = byAtomicNumberMap[atomicNumber]

  fun getByName(name: String): Element? = byNameMap[name.trim().lowercase()]

  fun containsSymbol(symbol: String): Boolean {
    val clean = symbol.trim()
    return bySymbolMap.containsKey(clean) || bySymbolCaseInsensitive.containsKey(clean.lowercase())
  }
}
