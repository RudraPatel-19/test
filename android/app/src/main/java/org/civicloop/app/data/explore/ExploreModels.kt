package org.civicloop.app.data.explore

import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

enum class ExploreMode {
    Map,
    List
}

enum class ExploreFilter(val displayName: String) {
    All("All"),
    CollectionPoints("Collection Points"),
    WasteReports("Waste Reports"),
    Plastic("Plastic"),
    Paper("Paper"),
    Glass("Glass"),
    Metal("Metal"),
    EWaste("E-Waste"),
    Organic("Organic"),
    Hazardous("Hazardous")
}

data class UserLocation(
    val latitude: Double,
    val longitude: Double,
    val accuracyMeters: Float = 0f,
    val timestamp: Long = System.currentTimeMillis()
)

data class ExploreCollectionPoint(
    val id: String,
    val name: String,
    val address: String,
    val type: String,
    val latitude: Double,
    val longitude: Double,
    val distanceMeters: Double = 0.0,
    val formattedDistance: String = "0 m",
    val isOpen: Boolean = true,
    val operatingHours: String = "8:00 AM - 6:00 PM",
    val acceptedWaste: List<String> = listOf("Plastic", "Paper", "Metal"),
    val ward: String = "Ward 04",
    val contactPhone: String = "+91 80 2558 9000"
)

data class ExploreWasteReport(
    val id: String,
    val category: String,
    val description: String,
    val address: String,
    val ward: String,
    val status: String,
    val latitude: Double,
    val longitude: Double,
    val distanceMeters: Double = 0.0,
    val formattedDistance: String = "0 m",
    val reportedTime: String = "",
    val imageUrl: String? = null
)

/**
 * Calculates geographic distance using the Haversine formula (meters).
 */
fun calculateHaversineDistanceMeters(
    lat1: Double,
    lon1: Double,
    lat2: Double,
    lon2: Double
): Double {
    val r = 6371000.0 // Earth radius in meters
    val dLat = Math.toRadians(lat2 - lat1)
    val dLon = Math.toRadians(lon2 - lon1)
    val a = sin(dLat / 2) * sin(dLat / 2) +
            cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) *
            sin(dLon / 2) * sin(dLon / 2)
    val c = 2 * atan2(sqrt(a), sqrt(1 - a))
    return r * c
}

/**
 * Formats distance in meters into human-readable strings like "250 m", "1.2 km", "8.4 km".
 */
fun formatGeoDistance(distanceMeters: Double): String {
    return if (distanceMeters < 1000) {
        "${distanceMeters.toInt()} m"
    } else {
        val km = distanceMeters / 1000.0
        String.format(java.util.Locale.US, "%.1f km", km)
    }
}
