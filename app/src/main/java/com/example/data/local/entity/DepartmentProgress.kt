package com.example.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Room entity representing user progress across the curriculum science departments:
 * Physics, Chemistry, Biology & Microbiology, Pharmaceutical Sciences, Food Technology,
 * and Forensic Science (and Petroleum Engineering).
 */
@Entity(tableName = "department_progress")
data class DepartmentProgress(
  @PrimaryKey val departmentId: String, // e.g. "physics", "chemistry", "microbiology", "pharma", "food", "forensic"
  val departmentName: String,
  val shortLabel: String,
  val completedExperiments: Int = 0,
  val totalExperiments: Int = 0,
  val progressPercent: Int = 0, // 0 to 100
  val averageScore: Int = 0,
  val totalTimeSpentSeconds: Long = 0L,
  val masteryLevel: String = "Novice", // "Novice", "Apprentice", "Proficient", "Expert", "Master"
  val badgesEarned: Int = 0,
  val isUnlocked: Boolean = true,
  val lastActivityTimestamp: Long = System.currentTimeMillis()
) {
  val progressFraction: Float
    get() = (progressPercent / 100f).coerceIn(0f, 1f)
}

/**
 * Default seed definitions for the 6 core science departments.
 */
object DepartmentProgressDefaults {

  fun initialDepartmentProgressList(): List<DepartmentProgress> = listOf(
    DepartmentProgress(
      departmentId = "physics",
      departmentName = "Physics",
      shortLabel = "Physics",
      totalExperiments = 6,
      completedExperiments = 0,
      progressPercent = 0,
      averageScore = 0,
      masteryLevel = "Novice"
    ),
    DepartmentProgress(
      departmentId = "chemistry",
      departmentName = "Chemistry",
      shortLabel = "Chemistry",
      totalExperiments = 15,
      completedExperiments = 0,
      progressPercent = 0,
      averageScore = 0,
      masteryLevel = "Novice"
    ),
    DepartmentProgress(
      departmentId = "microbiology",
      departmentName = "Biology & Microbiology",
      shortLabel = "Biology",
      totalExperiments = 10,
      completedExperiments = 0,
      progressPercent = 0,
      averageScore = 0,
      masteryLevel = "Novice"
    ),
    DepartmentProgress(
      departmentId = "pharma",
      departmentName = "Pharmaceutical Sciences",
      shortLabel = "Pharma",
      totalExperiments = 6,
      completedExperiments = 0,
      progressPercent = 0,
      averageScore = 0,
      masteryLevel = "Novice"
    ),
    DepartmentProgress(
      departmentId = "food",
      departmentName = "Food Technology",
      shortLabel = "Food",
      totalExperiments = 6,
      completedExperiments = 0,
      progressPercent = 0,
      averageScore = 0,
      masteryLevel = "Novice"
    ),
    DepartmentProgress(
      departmentId = "forensic",
      departmentName = "Forensic Science",
      shortLabel = "Forensic",
      totalExperiments = 6,
      completedExperiments = 0,
      progressPercent = 0,
      averageScore = 0,
      masteryLevel = "Novice"
    ),
    DepartmentProgress(
      departmentId = "petroleum",
      departmentName = "Petroleum & Chemical Eng",
      shortLabel = "Petroleum",
      totalExperiments = 6,
      completedExperiments = 0,
      progressPercent = 0,
      averageScore = 0,
      masteryLevel = "Novice"
    )
  )

  /**
   * Calculates student mastery level title based on progress percentage and average score.
   */
  fun calculateMasteryLevel(progressPercent: Int, averageScore: Int): String {
    return when {
      progressPercent >= 100 && averageScore >= 90 -> "Master"
      progressPercent >= 80 && averageScore >= 80 -> "Expert"
      progressPercent >= 50 && averageScore >= 70 -> "Proficient"
      progressPercent >= 20 -> "Apprentice"
      else -> "Novice"
    }
  }
}
