package com.example.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Room entity representing a saved or bookmarked experiment,
 * storing user-customized configurations, tags, and offline notes.
 */
@Entity(
  tableName = "saved_experiments",
  indices = [Index(value = ["experimentId"], unique = true)]
)
data class SavedExperiment(
  @PrimaryKey val id: String, // unique ID, defaults to experimentId
  val experimentId: String,
  val title: String,
  val departmentId: String,
  val categoryName: String = "",
  val customNotes: String = "",
  val configurationJson: String = "{}",
  val tags: String = "",
  val score: Int = 0,
  val progressPercent: Int = 0,
  val isFavorite: Boolean = true,
  val savedAtTimestamp: Long = System.currentTimeMillis()
)
