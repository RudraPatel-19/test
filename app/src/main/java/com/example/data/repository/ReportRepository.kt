package com.example.data.repository

import com.example.data.model.Report
import kotlinx.coroutines.flow.Flow

interface ReportRepository {
    fun getReportsForCitizen(citizenId: String): Flow<List<Report>>
    fun getAllReports(): Flow<List<Report>>
    suspend fun submitReport(report: Report): Result<String>
}
