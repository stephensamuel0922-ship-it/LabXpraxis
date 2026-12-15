package com.example.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.data.model.Department

/**
 * Room entity representing a curriculum category / scientific department in the lab.
 * Stores both static curriculum specifications and the user's aggregated progress for this category.
 */
@Entity(tableName = "categories")
data class Category(
  @PrimaryKey val id: String, // e.g. "chemistry", "physics", "microbiology"
  val name: String,
  val shortLabel: String,
  val tagline: String = "",
  val description: String = "",
  val iconName: String = "science",
  val colorHex: String = "#0284C7",
  val totalExperiments: Int = 0,
  val completedExperiments: Int = 0,
  val progressPercent: Int = 0, // 0 to 100
  val averageScore: Int = 0,
  val orderIndex: Int = 0,
  val lastActiveTimestamp: Long = System.currentTimeMillis()
)

typealias CategoryEntity = Category
typealias DepartmentCategory = Category

/**
 * Converts a domain Department specification into a persistent Room Category entity.
 */
fun Department.toCategoryEntity(
  completedCount: Int = 0,
  progressPercent: Int = 0,
  averageScore: Int = 0,
  orderIndex: Int = 0
): Category {
  return Category(
    id = this.id,
    name = this.name,
    shortLabel = when (this.id) {
      "microbiology" -> "Biology"
      "pharma" -> "Pharma"
      "forensics" -> "Forensics"
      "petroleum" -> "Petroleum"
      else -> this.name
    },
    tagline = this.tagline,
    description = this.description,
    iconName = this.iconName,
    colorHex = when (this.id) {
      "physics" -> "#0284C7"
      "chemistry" -> "#0D9488"
      "microbiology" -> "#10B981"
      "pharma" -> "#8B5CF6"
      "food" -> "#F59E0B"
      "forensics" -> "#EC4899"
      "petroleum" -> "#6366F1"
      else -> "#0284C7"
    },
    totalExperiments = this.experimentCount,
    completedExperiments = completedCount,
    progressPercent = progressPercent,
    averageScore = averageScore,
    orderIndex = orderIndex,
    lastActiveTimestamp = System.currentTimeMillis()
  )
}
