package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

sealed interface UiState<out T> {
  data object Loading : UiState<Nothing>
  data class Success<T>(val data: T) : UiState<T>
  data class Error(val message: String) : UiState<Nothing>
}

@Keep
@IgnoreExtraProperties
data class Farmer(
  @DocumentId val id: String = "",
  val userId: String = "",
  val name: String = "",
  val phone: String = "",
  val village: String = "",
  val blockName: String = "",
  val primaryCrop: String = "Boro Rice",
  val landAreaDecimals: Double = 0.0,
  val soilType: String = "Loamy",
  val notes: String = "",
  @ServerTimestamp val createdAt: Timestamp? = null,
  @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class FieldVisit(
  @DocumentId val id: String = "",
  val userId: String = "",
  val farmerId: String = "",
  val farmerName: String = "",
  val village: String = "",
  val crop: String = "Boro Rice",
  val cropStage: String = "",
  val issueCategory: String = "Healthy",
  val severity: String = "Low",
  val status: String = "Completed",
  val observations: String = "",
  val recommendation: String = "",
  val visitDateLabel: String = "",
  @ServerTimestamp val createdAt: Timestamp? = null,
  @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class FieldTask(
  @DocumentId val id: String = "",
  val userId: String = "",
  val title: String = "",
  val category: String = "Field Visit",
  val dueDateLabel: String = "",
  val priority: String = "Normal",
  val completed: Boolean = false,
  @ServerTimestamp val createdAt: Timestamp? = null,
  @ServerTimestamp val updatedAt: Timestamp? = null,
)

object FieldOptions {
  val soilTypes = listOf("Loamy", "Clay", "Sandy Loam", "Silt", "Peat")
  val commonCrops = listOf(
    "Boro Rice",
    "T. Aman Rice",
    "Aus Rice",
    "Wheat",
    "Potato",
    "Maize",
    "Mustard",
    "Jute",
    "Vegetables",
  )
  val issueCategories = listOf("Healthy", "Pest", "Disease", "Nutrient", "Irrigation", "General")
  val severities = listOf("Low", "Medium", "High")
  val visitStatuses = listOf("Scheduled", "Completed", "Follow-Up")
  val taskCategories = listOf("Field Visit", "Report", "Training", "Distribution", "Advisory")
  val taskPriorities = listOf("Normal", "High")
  val cropStages = listOf(
    "Seedbed",
    "Transplanting",
    "Vegetative",
    "Tillering",
    "Flowering",
    "Grain Filling",
    "Maturity",
    "Harvesting",
  )
}
