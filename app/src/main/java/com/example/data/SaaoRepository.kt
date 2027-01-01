package com.example.data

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

class SaaoRepository(
  private val db: FirebaseFirestore,
  private val auth: FirebaseAuth = Firebase.auth,
) {

  private fun requireUserId(expectedUserId: String? = null): String {
    val uid = auth.currentUser?.uid
      ?: throw IllegalStateException("Please sign in with Google before saving field records.")
    if (expectedUserId != null && uid != expectedUserId) {
      throw IllegalStateException("Account changed. Please retry.")
    }
    return uid
  }

  private fun farmersCollection(userId: String) =
    db.collection("users").document(userId).collection("farmers")

  private fun visitsCollection(userId: String) =
    db.collection("users").document(userId).collection("visits")

  private fun tasksCollection(userId: String) =
    db.collection("users").document(userId).collection("tasks")

  // --- REAL-TIME STREAMS (User-scoped subcollections, ServerTimestampBehavior.ESTIMATE) ---

  fun observeFarmers(userId: String): Flow<List<Farmer>> = flow {
    val path = "users/$userId/farmers"
    emitAll(
      farmersCollection(userId)
        .snapshots()
        .map { snapshot ->
          snapshot.toObjects(Farmer::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            .sortedBy { it.name.lowercase() }
        }
        .catch { error ->
          logStreamErrorIfActive(error, userId, OperationType.LIST, path)
          throw error
        }
    )
  }

  fun observeVisits(userId: String): Flow<List<FieldVisit>> = flow {
    val path = "users/$userId/visits"
    emitAll(
      visitsCollection(userId)
        .snapshots()
        .map { snapshot ->
          snapshot.toObjects(FieldVisit::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            .sortedWith(
              compareByDescending<FieldVisit> { it.visitDateLabel }
                .thenByDescending { it.createdAt?.seconds ?: 0L }
            )
        }
        .catch { error ->
          logStreamErrorIfActive(error, userId, OperationType.LIST, path)
          throw error
        }
    )
  }

  fun observeTasks(userId: String): Flow<List<FieldTask>> = flow {
    val path = "users/$userId/tasks"
    emitAll(
      tasksCollection(userId)
        .snapshots()
        .map { snapshot ->
          snapshot.toObjects(FieldTask::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            .sortedWith(
              compareBy<FieldTask> { it.completed }
                .thenByDescending { it.priority == "High" }
                .thenByDescending { it.createdAt?.seconds ?: 0L }
            )
        }
        .catch { error ->
          logStreamErrorIfActive(error, userId, OperationType.LIST, path)
          throw error
        }
    )
  }

  private fun logStreamErrorIfActive(
    error: Throwable,
    userId: String,
    operationType: OperationType,
    path: String,
  ) {
    val firestoreError = generateSequence(error) { it.cause }
      .filterIsInstance<FirebaseFirestoreException>()
      .firstOrNull()
    if (firestoreError == null && error is CancellationException) throw error
    val exceptionToLog = firestoreError ?: error
    if (auth.currentUser?.uid == userId) {
      handleFirestoreError(exceptionToLog, operationType, path)
    }
  }

  // --- FARMER MUTATIONS ---

  suspend fun saveFarmer(userId: String, farmer: Farmer): Result<Unit> {
    val isNew = farmer.id.isBlank()
    val op = if (isNew) OperationType.CREATE else OperationType.UPDATE
    var path = "users/$userId/farmers"
    return try {
      val uid = requireUserId(userId)
      val name = farmer.name.trim()
      val village = farmer.village.trim()
      val phone = farmer.phone.trim()
      val blockName = farmer.blockName.trim()
      val crop = farmer.primaryCrop.trim()
      val notes = farmer.notes.trim()

      require(name.isNotEmpty() && name.length <= 100) { "Farmer name must be 1–100 characters." }
      require(village.isNotEmpty() && village.length <= 80) { "Village name must be 1–80 characters." }
      require(phone.length <= 25) { "Phone number must be 25 characters or fewer." }
      require(blockName.length <= 80) { "Block name must be 80 characters or fewer." }
      require(crop.isNotEmpty() && crop.length <= 60) { "Primary crop is required." }
      require(farmer.landAreaDecimals > 0.0 && farmer.landAreaDecimals <= 100000.0) {
        "Land area must be greater than 0 and up to 100,000 decimals."
      }
      require(farmer.soilType in FieldOptions.soilTypes) { "Select a valid soil type." }
      require(notes.length <= 500) { "Notes must be 500 characters or fewer." }

      val docRef = if (isNew) {
        farmersCollection(uid).document()
      } else {
        farmersCollection(uid).document(farmer.id)
      }
      path = docRef.path

      if (isNew) {
        val payload = mapOf(
          "userId" to uid,
          "name" to name,
          "phone" to phone,
          "village" to village,
          "blockName" to blockName,
          "primaryCrop" to crop,
          "landAreaDecimals" to farmer.landAreaDecimals,
          "soilType" to farmer.soilType,
          "notes" to notes,
          "createdAt" to FieldValue.serverTimestamp(),
          "updatedAt" to FieldValue.serverTimestamp(),
        )
        docRef.set(payload).await()
      } else {
        val payload = mapOf(
          "name" to name,
          "phone" to phone,
          "village" to village,
          "blockName" to blockName,
          "primaryCrop" to crop,
          "landAreaDecimals" to farmer.landAreaDecimals,
          "soilType" to farmer.soilType,
          "notes" to notes,
          "updatedAt" to FieldValue.serverTimestamp(),
        )
        docRef.update(payload).await()
      }
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, op, path)
      Result.failure(e)
    }
  }

  suspend fun deleteFarmer(userId: String, farmerId: String): Result<Unit> {
    val path = "users/$userId/farmers/$farmerId"
    return try {
      val uid = requireUserId(userId)
      require(farmerId.isNotBlank()) { "Invalid farmer ID." }
      farmersCollection(uid).document(farmerId).delete().await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.DELETE, path)
      Result.failure(e)
    }
  }

  // --- FIELD VISIT MUTATIONS ---

  suspend fun saveVisit(userId: String, visit: FieldVisit): Result<Unit> {
    val isNew = visit.id.isBlank()
    val op = if (isNew) OperationType.CREATE else OperationType.UPDATE
    var path = "users/$userId/visits"
    return try {
      val uid = requireUserId(userId)
      val farmerName = visit.farmerName.trim()
      val village = visit.village.trim()
      val crop = visit.crop.trim()
      val stage = visit.cropStage.trim()
      val observations = visit.observations.trim()
      val recommendation = visit.recommendation.trim()
      val dateLabel = visit.visitDateLabel.trim()

      require(farmerName.isNotEmpty() && farmerName.length <= 100) {
        "Farmer name must be 1–100 characters."
      }
      require(village.length <= 80) { "Village must be 80 characters or fewer." }
      require(crop.isNotEmpty() && crop.length <= 60) { "Crop name is required." }
      require(stage.length <= 60) { "Crop stage must be 60 characters or fewer." }
      require(visit.issueCategory in FieldOptions.issueCategories) { "Select a valid issue category." }
      require(visit.severity in FieldOptions.severities) { "Select a valid severity." }
      require(visit.status in FieldOptions.visitStatuses) { "Select a valid status." }
      require(observations.length <= 1000) { "Observations must be 1,000 characters or fewer." }
      require(recommendation.length <= 1000) { "Recommendation must be 1,000 characters or fewer." }
      require(dateLabel.isNotEmpty() && dateLabel.length <= 30) { "Visit date is required." }

      val docRef = if (isNew) {
        visitsCollection(uid).document()
      } else {
        visitsCollection(uid).document(visit.id)
      }
      path = docRef.path

      if (isNew) {
        val payload = mapOf(
          "userId" to uid,
          "farmerId" to visit.farmerId.trim().take(128),
          "farmerName" to farmerName,
          "village" to village,
          "crop" to crop,
          "cropStage" to stage,
          "issueCategory" to visit.issueCategory,
          "severity" to visit.severity,
          "status" to visit.status,
          "observations" to observations,
          "recommendation" to recommendation,
          "visitDateLabel" to dateLabel,
          "createdAt" to FieldValue.serverTimestamp(),
          "updatedAt" to FieldValue.serverTimestamp(),
        )
        docRef.set(payload).await()
      } else {
        val payload = mapOf(
          "farmerId" to visit.farmerId.trim().take(128),
          "farmerName" to farmerName,
          "village" to village,
          "crop" to crop,
          "cropStage" to stage,
          "issueCategory" to visit.issueCategory,
          "severity" to visit.severity,
          "status" to visit.status,
          "observations" to observations,
          "recommendation" to recommendation,
          "visitDateLabel" to dateLabel,
          "updatedAt" to FieldValue.serverTimestamp(),
        )
        docRef.update(payload).await()
      }
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, op, path)
      Result.failure(e)
    }
  }

  suspend fun updateVisitStatus(userId: String, visitId: String, status: String): Result<Unit> {
    val path = "users/$userId/visits/$visitId"
    return try {
      val uid = requireUserId(userId)
      require(visitId.isNotBlank()) { "Invalid visit ID." }
      require(status in FieldOptions.visitStatuses) { "Invalid visit status." }
      visitsCollection(uid).document(visitId).update(
        mapOf(
          "status" to status,
          "updatedAt" to FieldValue.serverTimestamp(),
        )
      ).await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.UPDATE, path)
      Result.failure(e)
    }
  }

  suspend fun deleteVisit(userId: String, visitId: String): Result<Unit> {
    val path = "users/$userId/visits/$visitId"
    return try {
      val uid = requireUserId(userId)
      require(visitId.isNotBlank()) { "Invalid visit ID." }
      visitsCollection(uid).document(visitId).delete().await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.DELETE, path)
      Result.failure(e)
    }
  }

  // --- TASK MUTATIONS ---

  suspend fun addTask(
    userId: String,
    title: String,
    category: String,
    dueDateLabel: String,
    priority: String,
  ): Result<Unit> {
    var path = "users/$userId/tasks"
    return try {
      val uid = requireUserId(userId)
      val cleanTitle = title.trim()
      val cleanDue = dueDateLabel.trim()
      require(cleanTitle.isNotEmpty() && cleanTitle.length <= 140) {
        "Task title must be 1–140 characters."
      }
      require(category in FieldOptions.taskCategories) { "Select a valid task category." }
      require(cleanDue.length <= 40) { "Due label must be 40 characters or fewer." }
      require(priority in FieldOptions.taskPriorities) { "Select a valid priority." }

      val docRef = tasksCollection(uid).document()
      path = docRef.path
      val payload = mapOf(
        "userId" to uid,
        "title" to cleanTitle,
        "category" to category,
        "dueDateLabel" to cleanDue,
        "priority" to priority,
        "completed" to false,
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp(),
      )
      docRef.set(payload).await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.CREATE, path)
      Result.failure(e)
    }
  }

  suspend fun toggleTaskCompleted(
    userId: String,
    taskId: String,
    completed: Boolean,
  ): Result<Unit> {
    val path = "users/$userId/tasks/$taskId"
    return try {
      val uid = requireUserId(userId)
      require(taskId.isNotBlank()) { "Invalid task ID." }
      tasksCollection(uid).document(taskId).update(
        mapOf(
          "completed" to completed,
          "updatedAt" to FieldValue.serverTimestamp(),
        )
      ).await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.UPDATE, path)
      Result.failure(e)
    }
  }

  suspend fun deleteTask(userId: String, taskId: String): Result<Unit> {
    val path = "users/$userId/tasks/$taskId"
    return try {
      val uid = requireUserId(userId)
      require(taskId.isNotBlank()) { "Invalid task ID." }
      tasksCollection(uid).document(taskId).delete().await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.DELETE, path)
      Result.failure(e)
    }
  }
}
