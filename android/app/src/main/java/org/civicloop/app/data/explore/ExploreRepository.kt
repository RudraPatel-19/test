package org.civicloop.app.data.explore

import kotlinx.coroutines.flow.Flow

interface ExploreRepository {

    fun getCollectionPointsStream(): Flow<List<ExploreCollectionPoint>>

    fun getNearbyReportsStream(): Flow<List<ExploreWasteReport>>

    fun getCollectionPointById(id: String): Flow<ExploreCollectionPoint?>

    suspend fun refreshNearbyLocations(
        userLat: Double?,
        userLng: Double?,
        radiusKm: Double = 10.0
    ): Result<Unit>

    suspend fun searchCollectionPoints(
        query: String,
        userLat: Double?,
        userLng: Double?
    ): List<ExploreCollectionPoint>

    suspend fun filterCollectionPoints(
        filter: ExploreFilter,
        query: String,
        userLat: Double?,
        userLng: Double?
    ): List<ExploreCollectionPoint>

    fun getLastUpdatedTimestamp(): Long?
}
