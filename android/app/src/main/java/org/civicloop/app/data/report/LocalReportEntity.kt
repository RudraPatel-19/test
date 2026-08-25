package org.civicloop.app.data.report

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "waste_reports")
data class LocalReportEntity(
    @PrimaryKey
    val reportId: String,
    val userId: String,
    val citizenName: String,
    val category: String,
    val imageUri: String? = null,
    val imageUrl: String? = null,
    val latitude: Double,
    val longitude: Double,
    val accuracy: Float = 0f,
    val address: String,
    val ward: String,
    val description: String,
    val status: String = "SUBMITTED",
    val priority: String = "MEDIUM",
    val syncStatus: String = "PENDING", // PENDING, SYNCING, SYNCED, FAILED
    val retryCount: Int = 0,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)
