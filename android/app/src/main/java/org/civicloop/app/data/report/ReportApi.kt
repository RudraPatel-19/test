package org.civicloop.app.data.report

import okhttp3.MultipartBody
import okhttp3.RequestBody
import org.civicloop.app.data.report.models.ReportDetailResponse
import org.civicloop.app.data.report.models.ReportJsonRequest
import org.civicloop.app.data.report.models.ReportListResponse
import org.civicloop.app.data.report.models.ReportSubmissionResponse
import org.civicloop.app.data.report.models.ReportSyncRequest
import org.civicloop.app.data.report.models.ReportSyncResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part
import retrofit2.http.Path
import retrofit2.http.Query

interface ReportApi {

    @Multipart
    @POST("api/reports")
    suspend fun submitReportMultipart(
        @Part image: MultipartBody.Part,
        @Part("category") category: RequestBody,
        @Part("description") description: RequestBody,
        @Part("latitude") latitude: RequestBody,
        @Part("longitude") longitude: RequestBody,
        @Part("accuracy") accuracy: RequestBody,
        @Part("address") address: RequestBody,
        @Part("ward") ward: RequestBody,
        @Part("citizenId") citizenId: RequestBody,
        @Part("citizenName") citizenName: RequestBody
    ): Response<ReportSubmissionResponse>

    @POST("api/reports")
    suspend fun submitReportJson(
        @Body request: ReportJsonRequest
    ): Response<ReportSubmissionResponse>

    @GET("api/reports")
    suspend fun getReports(
        @Query("citizenId") citizenId: String? = null,
        @Query("status") status: String? = null
    ): Response<ReportListResponse>

    @GET("api/reports/{id}")
    suspend fun getReportById(
        @Path("id") id: String
    ): Response<ReportDetailResponse>

    @POST("api/reports/sync")
    suspend fun syncOfflineReports(
        @Body request: ReportSyncRequest
    ): Response<ReportSyncResponse>
}
