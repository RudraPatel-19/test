package org.civicloop.app.data.repository

import kotlinx.coroutines.flow.Flow
import org.civicloop.app.data.local.CivicActivityEntity
import org.civicloop.app.data.local.CollectionPointEntity

data class CivicImpactStats(
    val greenPoints: Int = 0,
    val reportsCount: Int = 0,
    val resolvedCount: Int = 0,
    val classifiedCount: Int = 0
)

interface HomeRepository {
    fun getUserStats(userId: String): Flow<CivicImpactStats>
    fun getRecentActivities(userId: String, limit: Int = 4): Flow<List<CivicActivityEntity>>
    fun getAllActivities(userId: String): Flow<List<CivicActivityEntity>>
    fun getNearbyCollectionPoints(limit: Int = 3): Flow<List<CollectionPointEntity>>
    suspend fun recordActivity(activity: CivicActivityEntity)
    suspend fun seedInitialDataIfEmpty()
}
