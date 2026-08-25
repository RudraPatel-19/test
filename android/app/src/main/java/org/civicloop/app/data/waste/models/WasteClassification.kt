package org.civicloop.app.data.waste.models

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Domain model representing a Waste Classification result.
 */
data class WasteClassification(
    val id: String? = null,
    val category: String, // organic, paper, plastic, glass, metal, e_waste, hazardous, textile, sanitary, general, unknown
    val item: String,
    val confidence: Float? = null,
    val disposalType: String, // recyclable, organic, general, e_waste, hazardous, sanitary, unknown
    val disposalInstruction: String,
    val imageUrl: String? = null,
    val createdAt: String? = null
) {
    val formattedDate: String
        get() {
            if (createdAt.isNullOrBlank()) return "Just now"
            return try {
                val inputFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.getDefault())
                val date = inputFormat.parse(createdAt.substringBefore("."))
                val outputFormat = SimpleDateFormat("MMM d, h:mm a", Locale.getDefault())
                if (date != null) outputFormat.format(date) else createdAt
            } catch (e: Exception) {
                "Recently"
            }
        }
}

/**
 * Backend API request/response wrapper models
 */
data class ClassifyResponse(
    val success: Boolean,
    val classification: ClassificationDto?,
    val disposal: DisposalDto?,
    val id: String?,
    val createdAt: String?,
    val error: String?
)

data class ClassificationDto(
    val category: String,
    val item: String,
    val confidence: Float
)

data class DisposalDto(
    val type: String,
    val instruction: String
)

data class RecentClassificationsResponse(
    val success: Boolean,
    val data: List<RecentClassificationDto>?
)

data class RecentClassificationDto(
    val id: String,
    val category: String,
    val item: String,
    val confidence: Float,
    val disposalType: String,
    val disposalInstruction: String,
    val imageUrl: String?,
    val createdAt: String
)

/**
 * Room Entity for local persistent classification history
 */
@Entity(tableName = "waste_classifications")
data class LocalWasteClassificationEntity(
    @PrimaryKey
    val id: String,
    val category: String,
    val item: String,
    val confidence: Float,
    val disposalType: String,
    val disposalInstruction: String,
    val localImageUri: String? = null,
    val createdAt: Long = System.currentTimeMillis()
)
