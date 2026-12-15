package com.example.data.local.entity

import androidx.room.Embedded
import androidx.room.Relation

/**
 * Room relationship model joining a curriculum Category with all its associated Experiments.
 */
data class CategoryWithExperiments(
  @Embedded val category: Category,
  @Relation(
    parentColumn = "id",
    entityColumn = "departmentId"
  )
  val experiments: List<Experiment>
)
