package com.example.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.remote.CloudLabRepository
import com.example.data.remote.LabProgressRecord
import com.example.data.remote.ResearchBrief
import com.example.data.remote.UserProfile
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface CloudUiState<out T> {
  data object Loading : CloudUiState<Nothing>
  data class Success<T>(val data: T) : CloudUiState<T>
  data class Error(val message: String) : CloudUiState<Nothing>
}

class CloudAccountViewModel(
  private val repository: CloudLabRepository,
  private val currentUserId: String
) : ViewModel() {

  val profileState: StateFlow<CloudUiState<UserProfile?>> = repository.observeUserProfile(currentUserId)
    .map<UserProfile?, CloudUiState<UserProfile?>> { CloudUiState.Success(it) }
    .catch { error ->
      val firestoreError = generateSequence(error) { it.cause }
        .filterIsInstance<FirebaseFirestoreException>()
        .firstOrNull()
      if (firestoreError == null && error is CancellationException) throw error
      val rootError = firestoreError ?: error
      Log.w(TAG, "Error observing profile", rootError)
      emit(CloudUiState.Error(rootError.message ?: "Failed to load cloud profile"))
    }
    .stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
      initialValue = CloudUiState.Loading
    )

  val labProgressState: StateFlow<CloudUiState<List<LabProgressRecord>>> = repository.observeLabProgress(currentUserId)
    .map<List<LabProgressRecord>, CloudUiState<List<LabProgressRecord>>> { CloudUiState.Success(it) }
    .catch { error ->
      val firestoreError = generateSequence(error) { it.cause }
        .filterIsInstance<FirebaseFirestoreException>()
        .firstOrNull()
      if (firestoreError == null && error is CancellationException) throw error
      val rootError = firestoreError ?: error
      Log.w(TAG, "Error observing lab progress", rootError)
      emit(CloudUiState.Error(rootError.message ?: "Failed to sync lab progress"))
    }
    .stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
      initialValue = CloudUiState.Loading
    )

  val researchBriefsState: StateFlow<CloudUiState<List<ResearchBrief>>> = repository.observeResearchBriefs(currentUserId)
    .map<List<ResearchBrief>, CloudUiState<List<ResearchBrief>>> { list ->
      val sorted = list.sortedByDescending { it.createdAt?.seconds ?: 0L }
      CloudUiState.Success(sorted)
    }
    .catch { error ->
      val firestoreError = generateSequence(error) { it.cause }
        .filterIsInstance<FirebaseFirestoreException>()
        .firstOrNull()
      if (firestoreError == null && error is CancellationException) throw error
      val rootError = firestoreError ?: error
      Log.w(TAG, "Error observing research briefs", rootError)
      emit(CloudUiState.Error(rootError.message ?: "Failed to load saved research briefs"))
    }
    .stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
      initialValue = CloudUiState.Loading
    )

  private val _syncMessage = MutableStateFlow<String?>(null)
  val syncMessage: StateFlow<String?> = _syncMessage.asStateFlow()

  fun ensureUserProfile(
    displayName: String,
    email: String,
    photoUrl: String?,
    safetySavvyBadge: Boolean,
    totalCompletedCount: Int
  ) {
    viewModelScope.launch {
      val result = repository.ensureUserProfile(
        displayName = displayName,
        email = email,
        photoUrl = photoUrl,
        safetySavvyBadge = safetySavvyBadge,
        totalCompletedCount = totalCompletedCount
      )
      result.onFailure { err ->
        _syncMessage.value = err.localizedMessage ?: "Profile sync failed"
      }
    }
  }

  fun syncLabRecord(
    experimentId: String,
    title: String,
    departmentId: String,
    completed: Boolean,
    score: Int,
    safetyChecklistCompleted: Boolean,
    notes: String? = null
  ) {
    viewModelScope.launch {
      val result = repository.upsertLabProgress(
        experimentId = experimentId,
        title = title,
        departmentId = departmentId,
        completed = completed,
        score = score,
        safetyChecklistCompleted = safetyChecklistCompleted,
        notes = notes
      )
      result.onSuccess {
        _syncMessage.value = "Synced \"$title\" to cloud"
      }.onFailure { err ->
        _syncMessage.value = err.localizedMessage ?: "Failed to sync lab record"
      }
    }
  }

  fun deleteBrief(briefId: String) {
    viewModelScope.launch {
      repository.deleteResearchBrief(briefId).onFailure { err ->
        _syncMessage.value = err.localizedMessage ?: "Failed to delete research brief"
      }
    }
  }

  fun clearSyncMessage() {
    _syncMessage.value = null
  }

  private companion object {
    const val TAG = "CloudAccountVM"
    const val STOP_TIMEOUT_MILLIS = 5000L
  }
}
