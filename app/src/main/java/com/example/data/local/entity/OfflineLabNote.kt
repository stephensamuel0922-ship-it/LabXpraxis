package com.example.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Room entity representing an offline laboratory note created by students
 * to document bench observations, hypotheses, methodology, and conclusions
 * across science departments and experiment simulations.
 */
@Entity(tableName = "offline_lab_notes")
data class OfflineLabNote(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val title: String,
  val content: String,
  val departmentId: String = "chemistry",
  val experimentId: String? = null,
  val experimentTitle: String? = null,
  val hypothesis: String = "",
  val methodology: String = "",
  val observations: String = "",
  val conclusion: String = "",
  val tags: String = "",
  val temperatureRecorded: String? = null,
  val pressureRecorded: String? = null,
  val isPinned: Boolean = false,
  val isDraft: Boolean = false,
  val createdAt: Long = System.currentTimeMillis(),
  val updatedAt: Long = System.currentTimeMillis()
)
