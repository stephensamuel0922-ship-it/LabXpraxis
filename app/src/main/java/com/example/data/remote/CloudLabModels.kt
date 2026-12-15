package com.example.data.remote

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class UserProfile(
  @DocumentId val id: String = "",
  val userId: String = "",
  val displayName: String = "",
  val email: String = "",
  val photoUrl: String? = null,
  val role: String = "student",
  val safetySavvyBadge: Boolean = false,
  val totalCompletedCount: Long = 0L,
  @ServerTimestamp val createdAt: Timestamp? = null,
  @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class LabProgressRecord(
  @DocumentId val id: String = "",
  val userId: String = "",
  val experimentId: String = "",
  val title: String = "",
  val departmentId: String = "",
  val completed: Boolean = false,
  val score: Long = 0L,
  val safetyChecklistCompleted: Boolean = false,
  val notes: String? = null,
  @ServerTimestamp val createdAt: Timestamp? = null,
  @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ResearchBrief(
  @DocumentId val id: String = "",
  val userId: String = "",
  val query: String = "",
  val title: String = "",
  val executiveSummary: String = "",
  val methodology: String = "",
  val keyFindings: List<String> = emptyList(),
  val safetyConsiderations: String = "",
  val relatedLabIds: List<String> = emptyList(),
  @ServerTimestamp val createdAt: Timestamp? = null,
  @ServerTimestamp val updatedAt: Timestamp? = null
)
