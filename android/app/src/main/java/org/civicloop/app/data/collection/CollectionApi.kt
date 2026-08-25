package org.civicloop.app.data.collection

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface CollectionApi {

    @POST("/api/collection-requests")
    suspend fun createCollectionRequest(
        @Body request: CreateCollectionRequestDto
    ): Response<CollectionRequestResponse>

    @GET("/api/collection-requests")
    suspend fun getCollectionRequests(
        @Query("citizenId") citizenId: String? = null,
        @Query("status") status: String? = null
    ): Response<CollectionRequestsListResponse>

    @GET("/api/collection-requests/{id}")
    suspend fun getCollectionRequestById(
        @Path("id") id: String
    ): Response<CollectionRequestResponse>

    @GET("/api/collection-points/{id}/availability")
    suspend fun getAvailablePickupSlots(
        @Path("id") collectionPointId: String,
        @Query("date") date: String
    ): Response<PickupAvailabilityResponse>

    @PATCH("/api/collection-requests/{id}/schedule")
    suspend fun reschedulePickup(
        @Path("id") id: String,
        @Body body: RescheduleRequestDto
    ): Response<PickupActionResponse>

    @POST("/api/collection-requests/{id}/cancel")
    suspend fun cancelPickup(
        @Path("id") id: String,
        @Body body: CancelRequestDto
    ): Response<PickupActionResponse>
}
