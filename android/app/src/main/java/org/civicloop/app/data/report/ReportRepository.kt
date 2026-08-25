package org.civicloop.app.data.report

import kotlinx.coroutines.flow.Flow
import java.io.File

interface ReportRepository {

    suspend fun submitReport(
        category: String,
        description: String,
        latitude: Double,
        longitude: Double,
        accuracy: Float,
        address: String,
        ward: String,
        imageFile: File? = null,
        imageBase64: String? = null,
        localImageUri: String? = null
    ): Result<LocalReportEntity>

    fun getReportById(reportId: String): Flow<LocalReportEntity?>

    fun getReportsForUser(userId: String): Flow<List<LocalReportEntity>>

    fun getPendingReports(): Flow<List<LocalReportEntity>>

    fun getPendingReportsCount(): Flow<Int>

    suspend fun syncPendingReports(): Result<Int>

    suspend fun retryReport(reportId: String): Result<LocalReportEntity>

    suspend fun deleteReport(reportId: String): Result<Unit>
}
