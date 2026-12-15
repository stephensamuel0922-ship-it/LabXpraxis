package com.example.data

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Biotech
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.LocalGasStation
import androidx.compose.material.icons.filled.Medication
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Search
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.data.model.Department
import com.example.data.model.ScienceDepartment
import com.example.ui.theme.DeptBiology
import com.example.ui.theme.DeptChemistry
import com.example.ui.theme.DeptFood
import com.example.ui.theme.DeptForensic
import com.example.ui.theme.DeptMicrobiology
import com.example.ui.theme.DeptPetroleum
import com.example.ui.theme.DeptPharma
import com.example.ui.theme.DeptPhysics

object DepartmentsData {

  val list: List<Department> = listOf(
    Department(
      id = "physics",
      name = "Physics",
      tagline = "Optics, Mechanics & Electromagnetism",
      description = "Investigate Snell's refraction law, simple harmonic pendulum dynamics, Ohm's law, the photoelectric effect, and acoustic resonance tube harmonics.",
      accentColor = DeptPhysics,
      iconName = "Bolt",
      careerOutcomes = listOf("Optical Physicist", "Acoustics Engineer", "Photonics Specialist", "Quantum Systems Researcher"),
      experimentCount = 6
    ),
    Department(
      id = "chemistry",
      name = "Chemistry",
      tagline = "Inorganic, Analytical & Physical Chemistry",
      description = "Master volumetric titrations, reaction thermodynamics, precipitation equilibria, and complexation kinetics with molecular precision.",
      accentColor = DeptChemistry,
      iconName = "Science",
      careerOutcomes = listOf("Analytical Chemist", "Process Development Scientist", "Materials Researcher"),
      experimentCount = 15
    ),
    Department(
      id = "microbiology",
      name = "Biology & Microbiology",
      tagline = "Bacteriology, Immunology & Cell Biology",
      description = "Explore differential Gram staining, streak plate isolation, Kirby-Bauer antibiotic sensitivity halos, and bacterial growth kinetics.",
      accentColor = DeptBiology,
      iconName = "Biotech",
      careerOutcomes = listOf("Clinical Microbiologist", "Infectious Disease Specialist", "Biotech Quality Lead"),
      experimentCount = 10
    ),
    Department(
      id = "pharma",
      name = "Pharmaceutical Sciences",
      tagline = "Formulation, Pharmacognosy & Assay",
      description = "Perform USP Apparatus II dissolution profiling, organic synthesis of acetylsalicylic acid (aspirin), and spectrophotometric Beer-Lambert assays.",
      accentColor = DeptPharma,
      iconName = "Medication",
      careerOutcomes = listOf("Formulation Pharmacist", "QA/QC Analytical Chemist", "Clinical Trial Coordinator"),
      experimentCount = 6
    ),
    Department(
      id = "food",
      name = "Food Technology",
      tagline = "Nutritional Biochemistry & Food Safety",
      description = "Conduct adulteration screening in dairy, iodometric titration of Vitamin C, Biuret peptide quantification, and Rancimat oil oxidation testing.",
      accentColor = DeptFood,
      iconName = "Restaurant",
      careerOutcomes = listOf("Food Safety Inspector", "Sensory & Nutritional Chemist", "Product Development Technologist"),
      experimentCount = 6
    ),
    Department(
      id = "forensic",
      name = "Forensic Science",
      tagline = "Criminalistics & Evidence Identification",
      description = "Analyze latent fingerprint minutiae, perform luminol chemiluminescence presumptive blood tests, and execute toxicology spot reactions.",
      accentColor = DeptForensic,
      iconName = "Search",
      careerOutcomes = listOf("Forensic Laboratory Examiner", "Crime Scene Investigator", "Toxicology Analyst"),
      experimentCount = 6
    ),
    Department(
      id = "petroleum",
      name = "Petroleum & Chemical Eng",
      tagline = "Refining, Rheology & Transport Phenomena",
      description = "Simulate crude oil fractional distillation columns, Ostwald capillary viscometry, Pensky-Martens flash point, and emulsion destabilization.",
      accentColor = DeptPetroleum,
      iconName = "LocalGasStation",
      careerOutcomes = listOf("Refinery Process Engineer", "Drilling Fluids Specialist", "Petrochemical R&D Engineer"),
      experimentCount = 6
    )
  )

  fun getById(id: String): Department? = list.find {
    it.id.equals(id, ignoreCase = true) ||
      (id.equals("biology", ignoreCase = true) && it.id.equals("microbiology", ignoreCase = true))
  }

  /**
   * Resolves the primary Material icon for a given science department ID.
   */
  fun iconForDepartment(id: String): ImageVector = when (id.lowercase()) {
    "physics" -> Icons.Default.Bolt
    "chemistry" -> Icons.Default.Science
    "microbiology", "biology" -> Icons.Default.Biotech
    "pharma" -> Icons.Default.Medication
    "food" -> Icons.Default.Restaurant
    "forensic" -> Icons.Default.Search
    "petroleum" -> Icons.Default.LocalGasStation
    else -> Icons.Default.School
  }

  /**
   * Resolves a concise, rail-friendly label for a science department.
   */
  fun shortLabelForDepartment(id: String, fallbackName: String): String = when (id.lowercase()) {
    "physics" -> "Physics"
    "chemistry" -> "Chemistry"
    "microbiology", "biology" -> "Biology"
    "pharma" -> "Pharma"
    "food" -> "Food"
    "forensic" -> "Forensics"
    "petroleum" -> "Petroleum"
    else -> fallbackName.split(" ").first()
  }

  /**
   * Maps a Department data object into a strongly-typed ScienceDepartment
   * containing its display label and Material ImageVector.
   */
  fun Department.toScienceDepartment(): ScienceDepartment {
    return ScienceDepartment(
      id = this.id,
      name = this.name,
      shortLabel = shortLabelForDepartment(this.id, this.name),
      icon = iconForDepartment(this.id),
      accentColor = this.accentColor,
      experimentCount = this.experimentCount,
      tagline = this.tagline,
      description = this.description,
      careerOutcomes = this.careerOutcomes
    )
  }

  /**
   * Pre-mapped collection of ScienceDepartment instances with Material icons,
   * ideal for driving NavigationRail and dashboard navigation.
   */
  val scienceDepartments: List<ScienceDepartment> = list.map { it.toScienceDepartment() }

  fun getScienceDepartmentById(id: String): ScienceDepartment? = scienceDepartments.find {
    it.id.equals(id, ignoreCase = true) ||
      (id.equals("biology", ignoreCase = true) && it.id.equals("microbiology", ignoreCase = true))
  }
}
