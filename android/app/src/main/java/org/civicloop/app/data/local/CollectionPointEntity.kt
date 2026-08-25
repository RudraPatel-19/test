package org.civicloop.app.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "collection_points")
data class CollectionPointEntity(
    @PrimaryKey
    val id: String,
    val name: String,
    val address: String,
    val type: String, // Recycling Hub, Organic Drop-off, E-Waste Facility, Hazardous
    val distanceKm: Double,
    val latitude: Double,
    val longitude: Double,
    val isOpen: Boolean = true,
    val operatingHours: String = "8:00 AM - 6:00 PM"
)
