package com.example.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.Farmer
import com.example.data.FieldTask
import com.example.data.FieldVisit
import com.example.data.SaaoRepository
import com.example.data.UiState
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Locale

data class BlockSummary(
  val totalFarmers: Int = 0,
  val totalAcres: Double = 0.0,
  val totalVisits: Int = 0,
  val followUpVisits: Int = 0,
  val completedVisits: Int = 0,
  val pendingTasks: Int = 0,
  val completedTasks: Int = 0,
  val highSeverityAlerts: Int = 0,
)

class SaaoViewModel(
  private val repository: SaaoRepository,
  val currentUserId: String,
) : ViewModel() {

  private val _messages = MutableSharedFlow<String>(extraBufferCapacity = 4)
  val messages: SharedFlow<String> = _messages.asSharedFlow()

  private val _isSaving = MutableStateFlow(false)
  val isSaving: StateFlow<Boolean> = _isSaving.asStateFlow()

  val farmersState: StateFlow<UiState<List<Farmer>>> = repository.observeFarmers(currentUserId)
    .map<List<Farmer>, UiState<List<Farmer>>> { UiState.Success(it) }
    .catch { error ->
      val root = unwrapFirestoreErrorOrRethrow(error, "farmers")
      emit(UiState.Error(root.message ?: "Failed to load farmer records."))
    }
    .stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
      initialValue = UiState.Loading,
    )

  val visitsState: StateFlow<UiState<List<FieldVisit>>> = repository.observeVisits(currentUserId)
    .map<List<FieldVisit>, UiState<List<FieldVisit>>> { UiState.Success(it) }
    .catch { error ->
      val root = unwrapFirestoreErrorOrRethrow(error, "visits")
      emit(UiState.Error(root.message ?: "Failed to load field visits."))
    }
    .stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
      initialValue = UiState.Loading,
    )

  val tasksState: StateFlow<UiState<List<FieldTask>>> = repository.observeTasks(currentUserId)
    .map<List<FieldTask>, UiState<List<FieldTask>>> { UiState.Success(it) }
    .catch { error ->
      val root = unwrapFirestoreErrorOrRethrow(error, "tasks")
      emit(UiState.Error(root.message ?: "Failed to load tasks."))
    }
    .stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
      initialValue = UiState.Loading,
    )

  val summary: StateFlow<BlockSummary> = combine(farmersState, visitsState, tasksState) { f, v, t ->
    val farmers = (f as? UiState.Success)?.data.orEmpty()
    val visits = (v as? UiState.Success)?.data.orEmpty()
    val tasks = (t as? UiState.Success)?.data.orEmpty()
    BlockSummary(
      totalFarmers = farmers.size,
      totalAcres = farmers.sumOf { it.landAreaDecimals } / 100.0,
      totalVisits = visits.size,
      followUpVisits = visits.count { it.status == "Follow-Up" },
      completedVisits = visits.count { it.status == "Completed" },
      pendingTasks = tasks.count { !it.completed },
      completedTasks = tasks.count { it.completed },
      highSeverityAlerts = visits.count { it.severity == "High" && it.status != "Completed" },
    )
  }.stateIn(
    scope = viewModelScope,
    started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
    initialValue = BlockSummary(),
  )

  private fun unwrapFirestoreErrorOrRethrow(error: Throwable, stream: String): Throwable {
    val firestoreError = generateSequence(error) { it.cause }
      .filterIsInstance<FirebaseFirestoreException>()
      .firstOrNull()
    if (firestoreError == null && error is CancellationException) {
      throw error
    }
    val root = firestoreError ?: error
    Log.w(TAG, "Error observing $stream", root)
    return root
  }

  fun saveFarmer(farmer: Farmer, onSuccess: () -> Unit = {}) {
    viewModelScope.launch {
      _isSaving.value = true
      val result = repository.saveFarmer(currentUserId, farmer)
      _isSaving.value = false
      result.fold(
        onSuccess = {
          _messages.tryEmit(if (farmer.id.isBlank()) "Farmer added" else "Farmer updated")
          onSuccess()
        },
        onFailure = { error ->
          _messages.tryEmit(error.message ?: "Could not save farmer.")
        },
      )
    }
  }

  fun deleteFarmer(farmerId: String) {
    viewModelScope.launch {
      repository.deleteFarmer(currentUserId, farmerId).fold(
        onSuccess = { _messages.tryEmit("Farmer removed") },
        onFailure = { error -> _messages.tryEmit(error.message ?: "Could not remove farmer.") },
      )
    }
  }

  fun saveVisit(visit: FieldVisit, onSuccess: () -> Unit = {}) {
    viewModelScope.launch {
      _isSaving.value = true
      val result = repository.saveVisit(currentUserId, visit)
      _isSaving.value = false
      result.fold(
        onSuccess = {
          _messages.tryEmit(if (visit.id.isBlank()) "Field visit logged" else "Visit updated")
          onSuccess()
        },
        onFailure = { error ->
          _messages.tryEmit(error.message ?: "Could not save visit.")
        },
      )
    }
  }

  fun updateVisitStatus(visitId: String, status: String) {
    viewModelScope.launch {
      repository.updateVisitStatus(currentUserId, visitId, status).fold(
        onSuccess = { _messages.tryEmit("Marked as $status") },
        onFailure = { error -> _messages.tryEmit(error.message ?: "Could not update status.") },
      )
    }
  }

  fun deleteVisit(visitId: String) {
    viewModelScope.launch {
      repository.deleteVisit(currentUserId, visitId).fold(
        onSuccess = { _messages.tryEmit("Visit deleted") },
        onFailure = { error -> _messages.tryEmit(error.message ?: "Could not delete visit.") },
      )
    }
  }

  fun addTask(title: String, category: String, dueDateLabel: String, priority: String, onSuccess: () -> Unit = {}) {
    viewModelScope.launch {
      _isSaving.value = true
      val result = repository.addTask(currentUserId, title, category, dueDateLabel, priority)
      _isSaving.value = false
      result.fold(
        onSuccess = {
          _messages.tryEmit("Task added")
          onSuccess()
        },
        onFailure = { error ->
          _messages.tryEmit(error.message ?: "Could not add task.")
        },
      )
    }
  }

  fun toggleTask(task: FieldTask) {
    viewModelScope.launch {
      repository.toggleTaskCompleted(currentUserId, task.id, !task.completed).fold(
        onSuccess = {},
        onFailure = { error -> _messages.tryEmit(error.message ?: "Could not update task.") },
      )
    }
  }

  fun deleteTask(taskId: String) {
    viewModelScope.launch {
      repository.deleteTask(currentUserId, taskId).fold(
        onSuccess = { _messages.tryEmit("Task deleted") },
        onFailure = { error -> _messages.tryEmit(error.message ?: "Could not delete task.") },
      )
    }
  }

  fun buildBlockReportText(officerName: String, officerEmail: String): String {
    val s = summary.value
    val acresStr = String.format(Locale.US, "%.2f", s.totalAcres)
    val visits = (visitsState.value as? UiState.Success)?.data.orEmpty().take(5)
    val visitLines = if (visits.isEmpty()) {
      "  • No field visits logged yet."
    } else {
      visits.joinToString("\n") {
        "  • ${it.visitDateLabel} — ${it.farmerName} (${it.crop}): ${it.issueCategory} [${it.status}]"
      }
    }
    return """
      Smart SAAO — Block Field Summary
      Officer: ${officerName.ifBlank { "SAAO" }} ($officerEmail)

      Registered Farmers: ${s.totalFarmers}
      Total Cultivated Area: $acresStr acres
      Field Visits Logged: ${s.totalVisits} (${s.completedVisits} completed, ${s.followUpVisits} follow-up)
      Open High-Severity Alerts: ${s.highSeverityAlerts}
      Tasks: ${s.pendingTasks} pending / ${s.completedTasks} completed

      Recent Visits:
      $visitLines
    """.trimIndent()
  }

  private companion object {
    const val TAG = "SaaoVM"
    const val STOP_TIMEOUT_MS = 5000L
  }
}
