package com.example.data.model

import androidx.compose.ui.graphics.Color

// GHS Hazard Class
enum class GhsHazard(val label: String, val code: String) {
  FLAMMABLE("Flammable", "GHS02"),
  OXIDIZER("Oxidizing", "GHS03"),
  CORROSIVE("Corrosive", "GHS05"),
  TOXIC("Acute Toxic", "GHS06"),
  HARMFUL("Irritant / Harmful", "GHS07"),
  HEALTH_HAZARD("Health Hazard", "GHS08"),
  ENVIRONMENTAL("Aquatic Hazard", "GHS09")
}

// MSDS Block
data class MsdsData(
  val iupacName: String,
  val casNumber: String,
  val formula: String,
  val molecularWeight: Double,
  val density: Double, // g/cm3
  val firstAidInhalation: String,
  val firstAidEye: String,
  val firstAidSkin: String,
  val storageAdvice: String,
  val spillHandling: String,
  val requiredPpe: List<String>
)

// Chemical definition
data class Chemical(
  val id: String,
  val name: String,
  val formula: String,
  val state: ChemicalState, // LIQUID, SOLID, GAS, SOLUTION
  val concentrationMolar: Double = 1.0,
  val baseColor: Color,
  val basePh: Double,
  val turbidity: Float = 0f, // 0 = transparent, 1 = opaque
  val hazards: List<GhsHazard> = emptyList(),
  val msds: MsdsData,
  val isFlammable: Boolean = false,
  val isOxidizer: Boolean = false,
  val isAcid: Boolean = false,
  val isBase: Boolean = false
)

enum class ChemicalState {
  LIQUID, SOLID, SOLUTION, GAS
}

// Glassware Vessel
enum class VesselType(val displayName: String, val maxVolumeMl: Double) {
  BEAKER("Beaker (250 mL)", 250.0),
  CONICAL_FLASK("Erlenmeyer Flask (250 mL)", 250.0),
  TEST_TUBE("Test Tube (50 mL)", 50.0),
  BURETTE("Burette (50 mL)", 50.0),
  MEASURING_CYLINDER("Graduated Cylinder (100 mL)", 100.0),
  PETRI_DISH("Petri Dish", 40.0),
  ROUND_BOTTOM_FLASK("Round Bottom Flask (250 mL)", 250.0)
}

// Liquid layer / species inside a vessel
data class VesselSpecies(
  val chemicalId: String,
  val name: String,
  val formula: String,
  val volumeMl: Double,
  val moles: Double,
  val color: Color
)

// Vessel state in the laboratory
data class VesselState(
  val id: String,
  val type: VesselType,
  val label: String,
  val currentVolumeMl: Double = 0.0,
  val temperatureCelsius: Double = 22.0,
  val ph: Double = 7.0,
  val currentColor: Color = Color(0x2238BDF8),
  val turbidity: Float = 0.0f,
  val species: List<VesselSpecies> = emptyList(),
  val activeReactionDescription: String? = null,
  val hasPrecipitate: Boolean = false,
  val precipitateColor: Color = Color.White,
  val precipitateName: String? = null,
  val isBoiling: Boolean = false,
  val isEffervescing: Boolean = false, // gas bubbles
  val gasName: String? = null,
  val magneticStirrerActive: Boolean = false,
  val stirrerRpm: Int = 0,
  val isUnderFlame: Boolean = false
)

// Department definition
data class Department(
  val id: String,
  val name: String,
  val tagline: String,
  val description: String,
  val accentColor: Color,
  val iconName: String,
  val careerOutcomes: List<String>,
  val experimentCount: Int
)

/**
 * Data class representing a Science Department with its respective Material icon,
 * display name, short label, accent color, experiment count, and navigation properties.
 */
data class ScienceDepartment(
  val id: String,
  val name: String,
  val shortLabel: String,
  val icon: androidx.compose.ui.graphics.vector.ImageVector,
  val accentColor: Color,
  val experimentCount: Int,
  val tagline: String = "",
  val description: String = "",
  val careerOutcomes: List<String> = emptyList()
)

// Convenient typealias for navigation-focused contexts
typealias ScienceDepartmentNavItem = ScienceDepartment

// Experiment definition
data class ExperimentStep(
  val stepNumber: Int,
  val instruction: String,
  val expectedAction: String, // e.g., "ADD_HCL", "HEAT_TO_60", "TITRATE_ENDPOINT"
  val hint: String,
  val autoCheckCriteria: String
)

data class VivaCard(
  val id: String,
  val question: String,
  val answer: String,
  val category: String // Recall, Application, Analysis
)

data class Experiment(
  val id: String,
  val departmentId: String,
  val title: String,
  val level: String, // "High School", "Undergraduate", "Advanced"
  val difficultyDots: Int, // 1 to 5
  val durationMinutes: Int,
  val aim: String,
  val theoryMarkdown: String,
  val chemicalEquations: List<String>,
  val steps: List<ExperimentStep>,
  val vivaQuestions: List<VivaCard>,
  val safetyAlerts: List<String>,
  val expectedObservations: String,
  val references: List<String>
)

// Assessment question
data class Question(
  val id: String,
  val experimentId: String,
  val type: QuestionType, // MCQ, NUMERIC, SHORT_ANSWER
  val questionText: String,
  val options: List<String> = emptyList(),
  val correctOptionIndex: Int = -1,
  val targetNumericValue: Double? = null,
  val numericTolerance: Double? = null,
  val rubricKeywords: List<String> = emptyList(),
  val explanation: String,
  val points: Int = 10,
  val bloomLevel: String // "Remember", "Understand", "Apply", "Analyze", "Evaluate"
)

enum class QuestionType {
  MCQ, NUMERIC, SHORT_ANSWER
}

// Student record for analytics
data class StudentRecord(
  val id: String,
  val name: String,
  val avatarInitials: String,
  val className: String,
  val completionRate: Float, // 0.0 to 1.0
  val averageScore: Double,
  val timeOnTaskHours: Double,
  val lastActive: String,
  val experimentScores: Map<String, Int>
)

// Alias pointing to Room LaboratoryStatus entity
typealias LaboratoryStatus = com.example.data.local.entity.LaboratoryStatus
