package org.civicloop.app.data.collection

import com.google.gson.annotations.SerializedName

/**
 * DTO for creating a collection request sent to POST /api/collection-requests
 */
data class CreateCollectionRequestDto(
    @SerializedName("collectionPointId")
    val collectionPointId: String,
    @SerializedName("wasteCategoryId")
    val wasteCategoryId: String,
    @SerializedName("quantity")
    val quantity: Double,
    @SerializedName("unit")
    val unit: String = "kg",
    @SerializedName("latitude")
    val latitude: Double,
    @SerializedName("longitude")
    val longitude: Double,
    @SerializedName("accuracy")
    val accuracy: Float? = null,
    @SerializedName("address")
    val address: String,
    @SerializedName("preferredDate")
    val preferredDate: String, // YYYY-MM-DD
    @SerializedName("preferredTimeSlotId")
    val preferredTimeSlotId: String? = null,
    @SerializedName("preferredTimeSlotText")
    val preferredTimeSlotText: String? = null,
    @SerializedName("notes")
    val notes: String? = null,
    @SerializedName("citizenId")
    val citizenId: String? = null,
    @SerializedName("citizenName")
    val citizenName: String? = null
)

data class CollectionRequestResponse(
    @SerializedName("success")
    val success: Boolean,
    @SerializedName("request")
    val request: CollectionRequestItem? = null,
    @SerializedName("error")
    val error: String? = null,
    @SerializedName("duplicate")
    val duplicate: Boolean? = null,
    @SerializedName("existingRequestId")
    val existingRequestId: String? = null
)

data class CollectionRequestsListResponse(
    @SerializedName("success")
    val success: Boolean,
    @SerializedName("data")
    val data: List<CollectionRequestItem> = emptyList(),
    @SerializedName("count")
    val count: Int = 0
)

data class CollectionRequestItem(
    @SerializedName("id")
    val id: String,
    @SerializedName("citizenId")
    val citizenId: String,
    @SerializedName("citizenName")
    val citizenName: String,
    @SerializedName("collectionPointId")
    val collectionPointId: String,
    @SerializedName("collectionPointName")
    val collectionPointName: String,
    @SerializedName("wasteCategoryId")
    val wasteCategoryId: String,
    @SerializedName("wasteCategoryName")
    val wasteCategoryName: String,
    @SerializedName("quantity")
    val quantity: Double,
    @SerializedName("unit")
    val unit: String,
    @SerializedName("latitude")
    val latitude: Double,
    @SerializedName("longitude")
    val longitude: Double,
    @SerializedName("accuracy")
    val accuracy: Float? = null,
    @SerializedName("address")
    val address: String,
    @SerializedName("preferredDate")
    val preferredDate: String,
    @SerializedName("preferredTimeSlotId")
    val preferredTimeSlotId: String? = null,
    @SerializedName("preferredTimeSlotText")
    val preferredTimeSlotText: String = "09:00 AM – 11:00 AM",
    @SerializedName("notes")
    val notes: String? = null,
    @SerializedName("status")
    val status: String = "REQUESTED", // REQUESTED, ASSIGNED, IN_PROGRESS, COLLECTED, CANCELLED
    @SerializedName("scheduledDate")
    val scheduledDate: String,
    @SerializedName("createdAt")
    val createdAt: String,
    @SerializedName("updatedAt")
    val updatedAt: String
)

data class TimeSlot(
    @SerializedName("id")
    val id: String,
    @SerializedName("timeText")
    val timeText: String,
    @SerializedName("available")
    val available: Boolean = true,
    @SerializedName("capacityRemaining")
    val capacityRemaining: Int = 5
)

data class PickupAvailabilityResponse(
    @SerializedName("success")
    val success: Boolean,
    @SerializedName("collectionPointId")
    val collectionPointId: String,
    @SerializedName("date")
    val date: String,
    @SerializedName("slots")
    val slots: List<TimeSlot> = emptyList()
)

data class RescheduleRequestDto(
    @SerializedName("date")
    val date: String, // YYYY-MM-DD
    @SerializedName("timeSlotId")
    val timeSlotId: String? = null,
    @SerializedName("timeSlotText")
    val timeSlotText: String? = null
)

data class CancelRequestDto(
    @SerializedName("reason")
    val reason: String? = null
)

data class PickupActionResponse(
    @SerializedName("success")
    val success: Boolean,
    @SerializedName("message")
    val message: String? = null,
    @SerializedName("request")
    val request: CollectionRequestItem? = null,
    @SerializedName("error")
    val error: String? = null
)

enum class ScheduleFilter(val label: String) {
    UPCOMING("Upcoming"),
    PAST("Past"),
    CANCELLED("Cancelled"),
    ALL("All")
}

data class StatusTimelineStep(
    val title: String,
    val isCompleted: Boolean,
    val isCurrent: Boolean,
    val timestamp: String? = null
)

object CollectionStatusHelper {
    fun getDisplayName(status: String): String {
        return when (status.uppercase()) {
            "REQUESTED" -> "Requested"
            "SCHEDULED" -> "Scheduled"
            "ASSIGNED" -> "Assigned"
            "IN_PROGRESS" -> "In Progress"
            "COLLECTED", "COMPLETED" -> "Completed"
            "CANCELLED" -> "Cancelled"
            "RESCHEDULE_REQUESTED" -> "Reschedule Requested"
            else -> status.replace('_', ' ').lowercase().replaceFirstChar { it.uppercase() }
        }
    }

    fun isUpcoming(status: String): Boolean {
        return when (status.uppercase()) {
            "REQUESTED", "SCHEDULED", "ASSIGNED", "IN_PROGRESS", "RESCHEDULE_REQUESTED" -> true
            else -> false
        }
    }

    fun isPast(status: String): Boolean {
        return when (status.uppercase()) {
            "COLLECTED", "COMPLETED" -> true
            else -> false
        }
    }

    fun isCancelled(status: String): Boolean {
        return status.equals("CANCELLED", ignoreCase = true)
    }

    fun canReschedule(status: String): Boolean {
        return when (status.uppercase()) {
            "REQUESTED", "SCHEDULED", "ASSIGNED", "RESCHEDULE_REQUESTED" -> true
            else -> false
        }
    }

    fun canCancel(status: String): Boolean {
        return when (status.uppercase()) {
            "REQUESTED", "SCHEDULED", "ASSIGNED", "RESCHEDULE_REQUESTED" -> true
            else -> false
        }
    }

    fun getTimeline(request: CollectionRequestItem): List<StatusTimelineStep> {
        val s = request.status.uppercase()
        if (s == "CANCELLED") {
            return listOf(
                StatusTimelineStep("Requested", isCompleted = true, isCurrent = false, timestamp = request.createdAt),
                StatusTimelineStep("Cancelled", isCompleted = true, isCurrent = true, timestamp = request.updatedAt)
            )
        }

        val isRequested = true
        val isAssigned = s in listOf("ASSIGNED", "IN_PROGRESS", "COLLECTED", "COMPLETED")
        val isInProgress = s in listOf("IN_PROGRESS", "COLLECTED", "COMPLETED")
        val isCollected = s in listOf("COLLECTED", "COMPLETED")

        return listOf(
            StatusTimelineStep(
                title = "Requested",
                isCompleted = isRequested,
                isCurrent = s == "REQUESTED" || s == "RESCHEDULE_REQUESTED",
                timestamp = request.createdAt
            ),
            StatusTimelineStep(
                title = "Assigned to Crew",
                isCompleted = isAssigned,
                isCurrent = s == "ASSIGNED",
                timestamp = if (isAssigned) request.updatedAt else null
            ),
            StatusTimelineStep(
                title = "Truck In Transit",
                isCompleted = isInProgress,
                isCurrent = s == "IN_PROGRESS"
            ),
            StatusTimelineStep(
                title = "Collected",
                isCompleted = isCollected,
                isCurrent = isCollected,
                timestamp = if (isCollected) request.updatedAt else null
            )
        )
    }
}

