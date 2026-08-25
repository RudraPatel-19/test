package org.civicloop.app.data.collection

import kotlinx.coroutines.flow.Flow
import org.civicloop.app.data.explore.ExploreCollectionPoint

interface CollectionRepository {

    fun getCollectionPoint(id: String): Flow<ExploreCollectionPoint?>

    suspend fun getAvailablePickupSlots(
        collectionPointId: String,
        date: String
    ): Result<List<TimeSlot>>

    suspend fun createCollectionRequest(
        request: CreateCollectionRequestDto
    ): Result<CollectionRequestItem>

    suspend fun getCollectionRequestById(
        id: String
    ): Result<CollectionRequestItem>

    fun getUserCollectionRequests(
        citizenId: String
    ): Flow<List<CollectionRequestItem>>

    suspend fun getMyCollectionRequests(): Result<List<CollectionRequestItem>>

    suspend fun reschedulePickup(
        requestId: String,
        newDate: String,
        timeSlotId: String? = null,
        timeSlotText: String? = null
    ): Result<CollectionRequestItem>

    suspend fun cancelPickup(
        requestId: String,
        reason: String? = null
    ): Result<CollectionRequestItem>
}
