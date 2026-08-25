package org.civicloop.app.data.report.models

import com.google.gson.annotations.SerializedName

enum class WasteCategoryOption(
    val id: String,
    val displayName: String,
    val description: String,
    val iconName: String
) {
    PLASTIC("plastic", "Plastic", "Bottles, bags, containers, wrappers", "Recycle"),
    PAPER("paper", "Paper & Cardboard", "Boxes, newspapers, office paper", "Description"),
    GLASS("glass", "Glass", "Bottles, jars, broken glassware", "Science"),
    METAL("metal", "Metal & Cans", "Aluminum cans, tins, scrap metal", "Build"),
    ORGANIC("organic", "Organic Waste", "Food scraps, vegetable peels, yard waste", "Eco"),
    E_WASTE("e_waste", "E-Waste", "Batteries, chargers, broken electronics", "Bolt"),
    HAZARDOUS("hazardous", "Hazardous Waste", "Paints, chemicals, motor oil, medical", "Warning"),
    SANITARY("sanitary", "Sanitary Waste", "Diapers, hygiene items, wipes", "Shield"),
    CONSTRUCTION("construction", "Construction Rubble", "Bricks, concrete debris, drywall", "Foundation"),
    ILLEGAL_DUMPING("illegal_dumping", "Illegal Dumping", "Unapproved large waste heaps", "DeleteSweep"),
    OVERFLOWING_BIN("overflowing_bin", "Overflowing Bin", "Full public containers spilling over", "Report"),
    OTHER("general", "Other / General", "Mixed municipal unsegregated waste", "Delete");

    companion object {
        fun fromId(id: String): WasteCategoryOption {
            return values().firstOrNull { it.id.equals(id, ignoreCase = true) } ?: OTHER
        }
    }
}

enum class ReportSyncStatus {
    PENDING,
    SYNCING,
    SYNCED,
    FAILED
}

data class RemoteReportDto(
    @SerializedName("id") val id: String,
    @SerializedName("citizenId") val citizenId: String,
    @SerializedName("citizenName") val citizenName: String,
    @SerializedName("imageUrl") val imageUrl: String? = null,
    @SerializedName("category") val category: String,
    @SerializedName("description") val description: String,
    @SerializedName("latitude") val latitude: Double,
    @SerializedName("longitude") val longitude: Double,
    @SerializedName("accuracy") val accuracy: Float? = null,
    @SerializedName("address") val address: String,
    @SerializedName("ward") val ward: String,
    @SerializedName("priority") val priority: String,
    @SerializedName("status") val status: String,
    @SerializedName("estimatedVolumeKg") val estimatedVolumeKg: Int? = null,
    @SerializedName("hazardRating") val hazardRating: String? = null,
    @SerializedName("aiTrustScore") val aiTrustScore: Int? = null,
    @SerializedName("createdAt") val createdAt: String,
    @SerializedName("updatedAt") val updatedAt: String
)

data class ReportSubmissionResponse(
    @SerializedName("success") val success: Boolean,
    @SerializedName("report") val report: RemoteReportDto? = null,
    @SerializedName("error") val error: String? = null
)

data class ReportDetailResponse(
    @SerializedName("success") val success: Boolean,
    @SerializedName("report") val report: RemoteReportDto? = null,
    @SerializedName("error") val error: String? = null
)

data class ReportListResponse(
    @SerializedName("success") val success: Boolean,
    @SerializedName("data") val data: List<RemoteReportDto> = emptyList(),
    @SerializedName("count") val count: Int = 0,
    @SerializedName("error") val error: String? = null
)

data class ReportJsonRequest(
    val imageBase64: String? = null,
    val category: String,
    val description: String,
    val latitude: Double,
    val longitude: Double,
    val accuracy: Float,
    val address: String,
    val ward: String,
    val citizenId: String,
    val citizenName: String
)

data class ReportSyncRequest(
    val reports: List<ReportJsonRequest>
)

data class ReportSyncResponse(
    @SerializedName("success") val success: Boolean,
    @SerializedName("syncedCount") val syncedCount: Int = 0,
    @SerializedName("syncedReports") val syncedReports: List<RemoteReportDto> = emptyList(),
    @SerializedName("error") val error: String? = null
)
