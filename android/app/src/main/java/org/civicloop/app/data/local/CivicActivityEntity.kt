package org.civicloop.app.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "activities")
data class CivicActivityEntity(
    @PrimaryKey
    val id: String,
    val userId: String,
    val type: String, // REPORT_SUBMITTED, REPORT_RESOLVED, WASTE_CLASSIFIED, COLLECTION_REQUESTED, COLLECTION_COMPLETED, POINTS_EARNED
    val title: String,
    val category: String,
    val timestamp: Long = System.currentTimeMillis(),
    val pointsEarned: Int = 0
)
