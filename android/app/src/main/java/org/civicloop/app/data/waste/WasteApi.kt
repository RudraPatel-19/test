package org.civicloop.app.data.waste

import okhttp3.MultipartBody
import okhttp3.RequestBody
import org.civicloop.app.data.waste.models.ClassifyResponse
import org.civicloop.app.data.waste.models.RecentClassificationsResponse
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part

/**
 * Retrofit Interface for CivicLoop Backend Waste Classification API.
 * The backend proxies securely to Gemini models without exposing secrets to the client.
 */
interface WasteApi {

    @Multipart
    @POST("api/waste/classify")
    suspend fun classifyWaste(
        @Part image: MultipartBody.Part,
        @Part("userId") userId: RequestBody? = null
    ): Response<ClassifyResponse>

    @GET("api/waste/classifications/recent")
    suspend fun getRecentClassifications(): Response<RecentClassificationsResponse>
}
