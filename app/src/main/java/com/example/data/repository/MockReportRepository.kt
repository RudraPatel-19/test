package com.example.data.repository

import com.example.data.model.Report
import com.example.data.model.ReportStatus
import com.example.data.model.WasteCategory
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

class MockReportRepository : ReportRepository {
    private val reports = MutableStateFlow<List<Report>>(listOf(
        Report(
            id = "1",
            citizenId = "user_1",
            citizenName = "Citizen",
            imageUrl = "",
            description = "Plastic bottles pile",
            address = "MG Road, Ward 04",
            ward = "Ward 04",
            latitude = 12.9716,
            longitude = 77.5946,
            timestamp = System.currentTimeMillis() - 86400000,
            category = WasteCategory.RECYCLABLE,
            aiConfidence = 0.95f,
            status = ReportStatus.RESOLVED
        ),
        Report(
            id = "2",
            citizenId = "user_1",
            citizenName = "Citizen",
            imageUrl = "",
            description = "Organic waste dump",
            address = "8th Cross, Ward 04",
            ward = "Ward 04",
            latitude = 12.9740,
            longitude = 77.5980,
            timestamp = System.currentTimeMillis() - 3600000,
            category = WasteCategory.ORGANIC,
            aiConfidence = 0.88f,
            status = ReportStatus.TICKET_CREATED
        )
    ))

    override fun getReportsForCitizen(citizenId: String): Flow<List<Report>> {
        return reports.map { list -> list.filter { it.citizenId == citizenId || citizenId.startsWith("user_") } }
    }

    override fun getAllReports(): Flow<List<Report>> = reports

    override suspend fun submitReport(report: Report): Result<String> {
        val newReport = report.copy(id = "report_${System.currentTimeMillis()}")
        val currentList = reports.value.toMutableList()
        currentList.add(0, newReport)
        reports.value = currentList
        return Result.success(newReport.id)
    }
}
