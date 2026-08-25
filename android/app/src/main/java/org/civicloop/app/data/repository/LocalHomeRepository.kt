package org.civicloop.app.data.repository

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import org.civicloop.app.data.local.ActivityDao
import org.civicloop.app.data.local.CivicActivityEntity
import org.civicloop.app.data.local.CollectionPointDao
import org.civicloop.app.data.local.CollectionPointEntity

class LocalHomeRepository(
    private val activityDao: ActivityDao,
    private val collectionPointDao: CollectionPointDao
) : HomeRepository {

    override fun getUserStats(userId: String): Flow<CivicImpactStats> {
        return combine(
            activityDao.getTotalPointsForUser(userId),
            activityDao.getReportCountForUser(userId),
            activityDao.getResolvedCountForUser(userId),
            activityDao.getClassifiedCountForUser(userId)
        ) { points, reports, resolved, classified ->
            CivicImpactStats(
                greenPoints = points,
                reportsCount = reports,
                resolvedCount = resolved,
                classifiedCount = classified
            )
        }
    }

    override fun getRecentActivities(userId: String, limit: Int): Flow<List<CivicActivityEntity>> {
        return activityDao.getRecentActivitiesForUser(userId, limit)
    }

    override fun getAllActivities(userId: String): Flow<List<CivicActivityEntity>> {
        return activityDao.getAllActivitiesForUser(userId)
    }

    override fun getNearbyCollectionPoints(limit: Int): Flow<List<CollectionPointEntity>> {
        return collectionPointDao.getNearbyCollectionPoints(limit)
    }

    override suspend fun recordActivity(activity: CivicActivityEntity) {
        activityDao.insertActivity(activity)
    }

    override suspend fun seedInitialDataIfEmpty() {
        val count = collectionPointDao.getCollectionPointsCount()
        if (count == 0) {
            val samplePoints = listOf(
                CollectionPointEntity(
                    id = "cp_1",
                    name = "Central Ward Eco-Hub",
                    address = "Sector 4 Civic Boulevard",
                    type = "Smart Recycling Hub",
                    distanceKm = 0.6,
                    latitude = 12.9750,
                    longitude = 77.6050,
                    isOpen = true,
                    operatingHours = "7:00 AM - 7:00 PM",
                    acceptedWaste = "Plastic, Paper, Metal, Glass",
                    ward = "Ward 04",
                    contactPhone = "+91 80 2558 9101"
                ),
                CollectionPointEntity(
                    id = "cp_2",
                    name = "GreenWay Organic Drop-off",
                    address = "12 Market Street, Indiranagar",
                    type = "Compost & Organic Hub",
                    distanceKm = 1.2,
                    latitude = 12.9710,
                    longitude = 77.5990,
                    isOpen = true,
                    operatingHours = "8:00 AM - 6:00 PM",
                    acceptedWaste = "Organic, Garden Waste, Food Scraps",
                    ward = "Ward 04",
                    contactPhone = "+91 80 2558 9202"
                ),
                CollectionPointEntity(
                    id = "cp_3",
                    name = "Metro E-Waste & Hazardous Depot",
                    address = "Industrial Area Gate 3",
                    type = "E-Waste & Battery Depot",
                    distanceKm = 2.4,
                    latitude = 12.9640,
                    longitude = 77.6120,
                    isOpen = false,
                    operatingHours = "9:00 AM - 5:00 PM",
                    acceptedWaste = "E-Waste, Metal, Hazardous",
                    ward = "Ward 04",
                    contactPhone = "+91 80 2558 9303"
                ),
                CollectionPointEntity(
                    id = "cp_4",
                    name = "Civic Bottle & Glass Deposit Unit",
                    address = "MG Road Metro Junction",
                    type = "Reverse Vending Kiosk",
                    distanceKm = 0.8,
                    latitude = 12.9770,
                    longitude = 77.6080,
                    isOpen = true,
                    operatingHours = "24 Hours Open",
                    acceptedWaste = "Glass, Plastic, Metal",
                    ward = "Ward 04",
                    contactPhone = "+91 80 2558 9404"
                )
            )
            collectionPointDao.insertCollectionPoints(samplePoints)
        }
    }
}
