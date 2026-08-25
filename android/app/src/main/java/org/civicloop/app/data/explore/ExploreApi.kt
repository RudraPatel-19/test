package org.civicloop.app.data.explore

import com.google.gson.annotations.SerializedName
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Query

data class NearbyCollectionPointsResponse(
    @SerializedName("items")
    val items: List<ApiCollectionPointDto> = emptyList()
)

data class ApiCollectionPointDto(
    @SerializedName("id")
    val id: String,
    @SerializedName("name")
    val name: String,
    @SerializedName("address")
    val address: String? = null,
    @SerializedName("latitude")
    val latitude: Double,
    @SerializedName("longitude")
    val longitude: Double,
    @SerializedName("type")
    val type: String? = "Recycling Hub",
    @SerializedName("acceptedWaste")
    val acceptedWaste: List<String>? = emptyList(),
    @SerializedName("isOpen")
    val isOpen: Boolean = true,
    @SerializedName("operatingHours")
    val operatingHours: String? = "8:00 AM - 6:00 PM",
    @SerializedName("ward")
    val ward: String? = "Ward 04",
    @SerializedName("contactPhone")
    val contactPhone: String? = null
)

data class NearbyReportsResponse(
    @SerializedName("items")
    val items: List<ApiPublicReportDto> = emptyList()
)

data class ApiPublicReportDto(
    @SerializedName("id")
    val id: String,
    @SerializedName("category")
    val category: String,
    @SerializedName("description")
    val description: String,
    @SerializedName("address")
    val address: String,
    @SerializedName("ward")
    val ward: String,
    @SerializedName("status")
    val status: String,
    @SerializedName("latitude")
    val latitude: Double,
    @SerializedName("longitude")
    val longitude: Double,
    @SerializedName("timestamp")
    val timestamp: String,
    @SerializedName("imageUrl")
    val imageUrl: String? = null
)

interface ExploreApi {

    @GET("/api/collection-points/nearby")
    suspend fun getNearbyCollectionPoints(
        @Query("latitude") latitude: Double,
        @Query("longitude") longitude: Double,
        @Query("radius") radiusKm: Double = 10.0,
        @Query("category") category: String? = null,
        @Query("search") search: String? = null
    ): Response<NearbyCollectionPointsResponse>

    @GET("/api/reports/nearby")
    suspend fun getNearbyReports(
        @Query("latitude") latitude: Double,
        @Query("longitude") longitude: Double,
        @Query("radius") radiusKm: Double = 10.0
    ): Response<NearbyReportsResponse>
}
