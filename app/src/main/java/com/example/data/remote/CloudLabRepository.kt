package com.example.data.remote

import android.content.Context
import com.example.R
import com.example.util.OperationType
import com.example.util.handleFirestoreError
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.util.UUID

class CloudLabRepository(
  private val db: FirebaseFirestore,
  private val auth: FirebaseAuth = Firebase.auth
) {

  constructor(context: Context) : this(
    FirebaseFirestore.getInstance(
      context.applicationContext.getString(R.string.firestore_database_id)
    )
  )

  private fun requireUserId(): String {
    return auth.currentUser?.uid
      ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
  }

  fun observeUserProfile(userId: String): Flow<UserProfile?> = flow {
    if (userId.isBlank()) return@flow
    val docRef = db.collection("users").document(userId)
    emitAll(
      docRef.snapshots()
        .map { snapshot ->
          snapshot.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
        }
        .catch { error ->
          val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
          if (firestoreError == null && error is CancellationException) throw error
          val exceptionToLog = firestoreError ?: (error as? Exception)
          if (exceptionToLog != null && auth.currentUser?.uid == userId) {
            handleFirestoreError(exceptionToLog, OperationType.GET, docRef.path)
          }
          throw error
        }
    )
  }

  fun observeLabProgress(userId: String): Flow<List<LabProgressRecord>> = flow {
    if (userId.isBlank()) return@flow
    val colRef = db.collection("users").document(userId).collection("lab_progress")
    emitAll(
      colRef.snapshots()
        .map { snapshot ->
          snapshot.toObjects(
            LabProgressRecord::class.java,
            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
          )
        }
        .catch { error ->
          val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
          if (firestoreError == null && error is CancellationException) throw error
          val exceptionToLog = firestoreError ?: (error as? Exception)
          if (exceptionToLog != null && auth.currentUser?.uid == userId) {
            handleFirestoreError(exceptionToLog, OperationType.LIST, colRef.path)
          }
          throw error
        }
    )
  }

  fun observeResearchBriefs(userId: String): Flow<List<ResearchBrief>> = flow {
    if (userId.isBlank()) return@flow
    val colRef = db.collection("users").document(userId).collection("research_briefs")
    emitAll(
      colRef.snapshots()
        .map { snapshot ->
          snapshot.toObjects(
            ResearchBrief::class.java,
            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
          )
        }
        .catch { error ->
          val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
          if (firestoreError == null && error is CancellationException) throw error
          val exceptionToLog = firestoreError ?: (error as? Exception)
          if (exceptionToLog != null && auth.currentUser?.uid == userId) {
            handleFirestoreError(exceptionToLog, OperationType.LIST, colRef.path)
          }
          throw error
        }
    )
  }

  suspend fun ensureUserProfile(
    displayName: String,
    email: String,
    photoUrl: String?,
    safetySavvyBadge: Boolean,
    totalCompletedCount: Int
  ): Result<Unit> {
    var docPath = "users/unauthenticated"
    return try {
      val uid = requireUserId()
      val docRef = db.collection("users").document(uid)
      docPath = docRef.path
      val safeName = displayName.trim().ifBlank { "Scientia Researcher" }.take(120)
      val safeEmail = email.trim().take(200)
      val safePhoto = photoUrl?.trim()?.take(500)?.takeIf { it.isNotBlank() }
      val clampedCount = totalCompletedCount.coerceIn(0, 500).toLong()

      val existingSnap = docRef.get().await()
      if (!existingSnap.exists()) {
        val createPayload = mapOf(
          "userId" to uid,
          "displayName" to safeName,
          "email" to safeEmail,
          "photoUrl" to safePhoto,
          "role" to "student",
          "safetySavvyBadge" to safetySavvyBadge,
          "totalCompletedCount" to clampedCount,
          "createdAt" to FieldValue.serverTimestamp(),
          "updatedAt" to FieldValue.serverTimestamp()
        ).filterValues { it != null }
        docRef.set(createPayload).await()
      } else {
        val prevBadge = existingSnap.getBoolean("safetySavvyBadge") == true
        val prevCount = existingSnap.getLong("totalCompletedCount") ?: 0L
        val updatePayload = mapOf(
          "displayName" to safeName,
          "email" to safeEmail,
          "photoUrl" to safePhoto,
          "safetySavvyBadge" to (prevBadge || safetySavvyBadge),
          "totalCompletedCount" to maxOf(prevCount, clampedCount),
          "updatedAt" to FieldValue.serverTimestamp()
        ).filterValues { it != null }
        docRef.update(updatePayload).await()
      }
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.WRITE, docPath)
      Result.failure(e)
    }
  }

  suspend fun upsertLabProgress(
    experimentId: String,
    title: String,
    departmentId: String,
    completed: Boolean,
    score: Int,
    safetyChecklistCompleted: Boolean,
    notes: String? = null
  ): Result<Unit> {
    val cleanId = experimentId.trim().replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(128)
    var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/lab_progress/$cleanId"
    return try {
      val uid = requireUserId()
      require(cleanId.isNotBlank()) { "experimentId must not be blank" }
      val docRef = db.collection("users").document(uid)
        .collection("lab_progress").document(cleanId)
      docPath = docRef.path

      val safeTitle = title.trim().ifBlank { cleanId }.take(160)
      val safeDept = departmentId.trim().ifBlank { "general" }.take(80)
      val safeScore = score.coerceIn(0, 100).toLong()
      val safeNotes = notes?.trim()?.take(2000)?.takeIf { it.isNotBlank() }

      val existingSnap = docRef.get().await()
      if (!existingSnap.exists()) {
        val createPayload = mapOf(
          "userId" to uid,
          "experimentId" to cleanId,
          "title" to safeTitle,
          "departmentId" to safeDept,
          "completed" to completed,
          "score" to safeScore,
          "safetyChecklistCompleted" to safetyChecklistCompleted,
          "notes" to safeNotes,
          "createdAt" to FieldValue.serverTimestamp(),
          "updatedAt" to FieldValue.serverTimestamp()
        ).filterValues { it != null }
        docRef.set(createPayload).await()
      } else {
        val updatePayload = mapOf(
          "title" to safeTitle,
          "departmentId" to safeDept,
          "completed" to completed,
          "score" to safeScore,
          "safetyChecklistCompleted" to safetyChecklistCompleted,
          "notes" to safeNotes,
          "updatedAt" to FieldValue.serverTimestamp()
        ).filterValues { it != null }
        docRef.update(updatePayload).await()
      }
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.WRITE, docPath)
      Result.failure(e)
    }
  }

  suspend fun saveResearchBrief(
    query: String,
    title: String,
    executiveSummary: String,
    methodology: String,
    keyFindings: List<String>,
    safetyConsiderations: String,
    relatedLabIds: List<String>
  ): Result<String> {
    val briefId = "brief_${UUID.randomUUID().toString().replace("-", "").take(16)}"
    var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/research_briefs/$briefId"
    return try {
      val uid = requireUserId()
      val docRef = db.collection("users").document(uid)
        .collection("research_briefs").document(briefId)
      docPath = docRef.path

      val cleanFindings = keyFindings
        .map { it.trim().take(500) }
        .filter { it.isNotBlank() }
        .take(10)
      val cleanRelated = relatedLabIds
        .map { it.trim().replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(128) }
        .filter { it.isNotBlank() }
        .take(10)

      val payload = mapOf(
        "userId" to uid,
        "query" to query.trim().ifBlank { "Laboratory Topic" }.take(500),
        "title" to title.trim().ifBlank { "Research Brief" }.take(200),
        "executiveSummary" to executiveSummary.trim().ifBlank { "Summary unavailable." }.take(4000),
        "methodology" to methodology.trim().take(4000),
        "keyFindings" to cleanFindings,
        "safetyConsiderations" to safetyConsiderations.trim().take(2000),
        "relatedLabIds" to cleanRelated,
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
      )
      docRef.set(payload).await()
      Result.success(briefId)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.CREATE, docPath)
      Result.failure(e)
    }
  }

  suspend fun deleteResearchBrief(briefId: String): Result<Unit> {
    val cleanId = briefId.trim().replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(128)
    var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/research_briefs/$cleanId"
    return try {
      val uid = requireUserId()
      require(cleanId.isNotBlank()) { "briefId must not be blank" }
      val docRef = db.collection("users").document(uid)
        .collection("research_briefs").document(cleanId)
      docPath = docRef.path
      docRef.delete().await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.DELETE, docPath)
      Result.failure(e)
    }
  }
}
