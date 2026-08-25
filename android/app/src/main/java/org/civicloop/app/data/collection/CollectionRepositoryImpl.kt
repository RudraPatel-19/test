package org.civicloop.app.data.collection

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.flow
import org.civicloop.app.data.explore.ExploreCollectionPoint
import org.civicloop.app.data.explore.ExploreRepository
import org.civicloop.app.data.local.ActivityDao
import org.civicloop.app.data.local.CivicActivityEntity
import org.civicloop.app.data.local.SessionManager
import java.util.UUID

class CollectionRepositoryImpl(
    private val collectionApi: CollectionApi,
    private val exploreRepository: ExploreRepository,
    private val activityDao: ActivityDao,
    private val sessionManager: SessionManager
) : CollectionRepository {

    override fun getCollectionPoint(id: String): Flow<ExploreCollectionPoint?> {
        return exploreRepository.getCollectionPointById(id)
    }

    override suspend fun getAvailablePickupSlots(
        collectionPointId: String,
        date: String
    ): Result<List<TimeSlot>> {
        return try {
            val response = collectionApi.getAvailablePickupSlots(collectionPointId, date)
            if (response.isSuccessful && response.body()?.success == true) {
                val slots = response.body()?.slots ?: emptyList()
                Result.success(slots)
            } else {
                // Return default standard municipal slots as fallback
                Result.success(getDefaultTimeSlots())
            }
        } catch (e: Exception) {
            Result.success(getDefaultTimeSlots())
        }
    }

    override suspend fun createCollectionRequest(
        request: CreateCollectionRequestDto
    ): Result<CollectionRequestItem> {
        return try {
            val session = sessionManager.userSession.firstOrNull()
            val finalRequest = if (request.citizenId.isNullOrBlank() && session?.userId != null) {
                request.copy(
                    citizenId = session.userId,
                    citizenName = session.userName ?: "Aarav Sharma"
                )
            } else {
                request
            }

            val response = collectionApi.createCollectionRequest(finalRequest)
            if (response.isSuccessful && response.body()?.success == true) {
                val item = response.body()?.request
                    ?: return Result.failure(Exception("Missing collection request data from server."))

                // Record in local CivicActivityEntity so Screen 14 reflects it
                val userId = session?.userId ?: "citizen_1"
                val activity = CivicActivityEntity(
                    id = "act_" + UUID.randomUUID().toString().take(8),
                    userId = userId,
                    type = "COLLECTION_REQUESTED",
                    title = "Requested Doorstep Collection",
                    category = item.wasteCategoryName,
                    timestamp = System.currentTimeMillis(),
                    pointsEarned = 25
                )
                activityDao.insertActivity(activity)

                Result.success(item)
            } else if (response.code() == 409) {
                Result.failure(DuplicateRequestException("You already have an active collection request for this location and waste type."))
            } else {
                val errorMsg = response.body()?.error ?: "We couldn't create your collection request. Please try again."
                Result.failure(Exception(errorMsg))
            }
        } catch (e: DuplicateRequestException) {
            Result.failure(e)
        } catch (e: Exception) {
            Result.failure(Exception("An internet connection is required to request a collection."))
        }
    }

    override suspend fun getCollectionRequestById(id: String): Result<CollectionRequestItem> {
        return try {
            val response = collectionApi.getCollectionRequestById(id)
            if (response.isSuccessful && response.body()?.success == true && response.body()?.request != null) {
                Result.success(response.body()!!.request!!)
            } else {
                Result.failure(Exception(response.body()?.error ?: "Collection request not found."))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Unable to retrieve collection request details. Check internet connection."))
        }
    }

    override suspend fun getMyCollectionRequests(): Result<List<CollectionRequestItem>> {
        return try {
            val session = sessionManager.userSession.firstOrNull()
            val citizenId = session?.userId ?: "citizen_1"
            val response = collectionApi.getCollectionRequests(citizenId = citizenId)
            if (response.isSuccessful && response.body()?.success == true) {
                val items = response.body()?.data ?: emptyList()
                cachedRequests = items
                lastUpdatedTimestamp = System.currentTimeMillis()
                Result.success(items)
            } else {
                if (cachedRequests.isNotEmpty()) {
                    Result.success(cachedRequests)
                } else {
                    Result.failure(Exception(response.body()?.count?.let { "Unable to load collection requests." } ?: "Unable to fetch collection requests."))
                }
            }
        } catch (e: Exception) {
            if (cachedRequests.isNotEmpty()) {
                Result.success(cachedRequests)
            } else {
                Result.failure(Exception("Unable to refresh pickup schedule. Check your internet connection."))
            }
        }
    }

    override suspend fun reschedulePickup(
        requestId: String,
        newDate: String,
        timeSlotId: String?,
        timeSlotText: String?
    ): Result<CollectionRequestItem> {
        return try {
            val body = RescheduleRequestDto(
                date = newDate,
                timeSlotId = timeSlotId,
                timeSlotText = timeSlotText
            )
            val response = collectionApi.reschedulePickup(requestId, body)
            if (response.isSuccessful && response.body()?.success == true && response.body()?.request != null) {
                val updated = response.body()!!.request!!
                cachedRequests = cachedRequests.map { if (it.id == updated.id) updated else it }
                Result.success(updated)
            } else {
                val errorMsg = response.body()?.error ?: "Unable to reschedule pickup."
                Result.failure(Exception(errorMsg))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Unable to reschedule pickup. Please verify your connection."))
        }
    }

    override suspend fun cancelPickup(
        requestId: String,
        reason: String?
    ): Result<CollectionRequestItem> {
        return try {
            val body = CancelRequestDto(reason = reason)
            val response = collectionApi.cancelPickup(requestId, body)
            if (response.isSuccessful && response.body()?.success == true && response.body()?.request != null) {
                val updated = response.body()!!.request!!
                cachedRequests = cachedRequests.map { if (it.id == updated.id) updated else it }
                Result.success(updated)
            } else {
                val errorMsg = response.body()?.error ?: "Unable to cancel pickup."
                Result.failure(Exception(errorMsg))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Unable to cancel pickup. Please verify your connection."))
        }
    }

    override fun getUserCollectionRequests(citizenId: String): Flow<List<CollectionRequestItem>> = flow {
        try {
            val response = collectionApi.getCollectionRequests(citizenId = citizenId)
            if (response.isSuccessful && response.body()?.success == true) {
                emit(response.body()?.data ?: emptyList())
            } else {
                emit(emptyList())
            }
        } catch (e: Exception) {
            emit(emptyList())
        }
    }

    private var cachedRequests: List<CollectionRequestItem> = emptyList()
    var lastUpdatedTimestamp: Long? = null
        private set

    private fun getDefaultTimeSlots(): List<TimeSlot> {
        return listOf(
            TimeSlot(id = "slot_01", timeText = "09:00 AM – 11:00 AM", available = true, capacityRemaining = 8),
            TimeSlot(id = "slot_02", timeText = "11:00 AM – 01:00 PM", available = true, capacityRemaining = 6),
            TimeSlot(id = "slot_03", timeText = "02:00 PM – 04:00 PM", available = true, capacityRemaining = 10),
            TimeSlot(id = "slot_04", timeText = "04:00 PM – 06:00 PM", available = true, capacityRemaining = 4)
        )
    }
}

class DuplicateRequestException(message: String) : Exception(message)
