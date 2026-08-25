package org.civicloop.app.data.report

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import org.civicloop.app.data.local.ActivityDao
import org.civicloop.app.data.local.CivicActivityEntity
import org.civicloop.app.data.local.SessionManager
import org.civicloop.app.data.report.models.ReportJsonRequest
import org.civicloop.app.data.report.models.ReportSyncRequest
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ReportRepositoryImpl(
    private val reportApi: ReportApi,
    private val localReportDao: LocalReportDao,
    private val activityDao: ActivityDao,
    private val sessionManager: SessionManager
) : ReportRepository {

    private fun getCurrentUser(): Pair<String, String> {
        val session = sessionManager.session.value
        val userId = if (session.userId.isNotBlank()) session.userId else "citizen_1"
        val userName = if (session.userName.isNotBlank()) session.userName else "Aarav Sharma"
        return Pair(userId, userName)
    }

    private fun generateLocalReportId(): String {
        val dateStr = SimpleDateFormat("yyyyMMdd", Locale.getDefault()).format(Date())
        val randomDigits = (1000..9999).random()
        return "CL-$dateStr-$randomDigits"
    }

    override suspend fun submitReport(
        category: String,
        description: String,
        latitude: Double,
        longitude: Double,
        accuracy: Float,
        address: String,
        ward: String,
        imageFile: File?,
        imageBase64: String?,
        localImageUri: String?
    ): Result<LocalReportEntity> {
        val (userId, userName) = getCurrentUser()
        val now = System.currentTimeMillis()

        try {
            var responseSuccess = false
            var serverReportId: String? = null
            var serverStatus = "SUBMITTED"
            var serverPriority = "MEDIUM"
            var serverImageUrl: String? = null

            if (imageFile != null && imageFile.exists()) {
                val mediaType = "image/jpeg".toMediaTypeOrNull()
                val requestFile = imageFile.asRequestBody(mediaType)
                val body = MultipartBody.Part.createFormData("image", imageFile.name, requestFile)

                val catBody = category.toRequestBody("text/plain".toMediaTypeOrNull())
                val descBody = description.toRequestBody("text/plain".toMediaTypeOrNull())
                val latBody = latitude.toString().toRequestBody("text/plain".toMediaTypeOrNull())
                val lngBody = longitude.toString().toRequestBody("text/plain".toMediaTypeOrNull())
                val accBody = accuracy.toString().toRequestBody("text/plain".toMediaTypeOrNull())
                val addrBody = address.toRequestBody("text/plain".toMediaTypeOrNull())
                val wardBody = ward.toRequestBody("text/plain".toMediaTypeOrNull())
                val userBody = userId.toRequestBody("text/plain".toMediaTypeOrNull())
                val nameBody = userName.toRequestBody("text/plain".toMediaTypeOrNull())

                val apiResponse = reportApi.submitReportMultipart(
                    image = body,
                    category = catBody,
                    description = descBody,
                    latitude = latBody,
                    longitude = lngBody,
                    accuracy = accBody,
                    address = addrBody,
                    ward = wardBody,
                    citizenId = userBody,
                    citizenName = nameBody
                )

                if (apiResponse.isSuccessful && apiResponse.body()?.success == true) {
                    val repDto = apiResponse.body()?.report
                    responseSuccess = true
                    serverReportId = repDto?.id
                    serverStatus = repDto?.status ?: "SUBMITTED"
                    serverPriority = repDto?.priority ?: "MEDIUM"
                    serverImageUrl = repDto?.imageUrl
                }
            } else {
                val request = ReportJsonRequest(
                    imageBase64 = imageBase64,
                    category = category,
                    description = description,
                    latitude = latitude,
                    longitude = longitude,
                    accuracy = accuracy,
                    address = address,
                    ward = ward,
                    citizenId = userId,
                    citizenName = userName
                )

                val apiResponse = reportApi.submitReportJson(request)
                if (apiResponse.isSuccessful && apiResponse.body()?.success == true) {
                    val repDto = apiResponse.body()?.report
                    responseSuccess = true
                    serverReportId = repDto?.id
                    serverStatus = repDto?.status ?: "SUBMITTED"
                    serverPriority = repDto?.priority ?: "MEDIUM"
                    serverImageUrl = repDto?.imageUrl
                }
            }

            if (responseSuccess && !serverReportId.isNullOrBlank()) {
                val entity = LocalReportEntity(
                    reportId = serverReportId,
                    userId = userId,
                    citizenName = userName,
                    category = category,
                    imageUri = localImageUri,
                    imageUrl = serverImageUrl,
                    latitude = latitude,
                    longitude = longitude,
                    accuracy = accuracy,
                    address = address,
                    ward = ward,
                    description = description,
                    status = serverStatus,
                    priority = serverPriority,
                    syncStatus = "SYNCED",
                    retryCount = 0,
                    createdAt = now,
                    updatedAt = now
                )

                localReportDao.insertReport(entity)

                // Record real activity in Screen 14 history
                activityDao.insertActivity(
                    CivicActivityEntity(
                        id = "act_rep_${System.currentTimeMillis()}",
                        userId = userId,
                        type = "REPORT_SUBMITTED",
                        title = "Reported ${category.replace('_', ' ').capitalize(Locale.ROOT)} Waste",
                        category = category,
                        timestamp = now,
                        pointsEarned = 40
                    )
                )

                return Result.success(entity)
            } else {
                // Server responded with error or unreachable -> Queue offline
                return queueOfflineReport(
                    userId = userId,
                    userName = userName,
                    category = category,
                    description = description,
                    latitude = latitude,
                    longitude = longitude,
                    accuracy = accuracy,
                    address = address,
                    ward = ward,
                    localImageUri = localImageUri,
                    imageBase64 = imageBase64,
                    now = now
                )
            }
        } catch (e: Exception) {
            // Network connection exception or offline -> Queue offline
            return queueOfflineReport(
                userId = userId,
                userName = userName,
                category = category,
                description = description,
                latitude = latitude,
                longitude = longitude,
                accuracy = accuracy,
                address = address,
                ward = ward,
                localImageUri = localImageUri,
                imageBase64 = imageBase64,
                now = now
            )
        }
    }

    private suspend fun queueOfflineReport(
        userId: String,
        userName: String,
        category: String,
        description: String,
        latitude: Double,
        longitude: Double,
        accuracy: Float,
        address: String,
        ward: String,
        localImageUri: String?,
        imageBase64: String?,
        now: Long
    ): Result<LocalReportEntity> {
        val offlineId = generateLocalReportId()
        val entity = LocalReportEntity(
            reportId = offlineId,
            userId = userId,
            citizenName = userName,
            category = category,
            imageUri = localImageUri,
            imageUrl = imageBase64,
            latitude = latitude,
            longitude = longitude,
            accuracy = accuracy,
            address = address,
            ward = ward,
            description = description,
            status = "PENDING_SYNC",
            priority = "MEDIUM",
            syncStatus = "PENDING",
            retryCount = 0,
            createdAt = now,
            updatedAt = now
        )

        localReportDao.insertReport(entity)

        activityDao.insertActivity(
            CivicActivityEntity(
                id = "act_rep_off_${System.currentTimeMillis()}",
                userId = userId,
                type = "REPORT_SUBMITTED",
                title = "Waste Report Queued (Offline)",
                category = category,
                timestamp = now,
                pointsEarned = 0
            )
        )

        return Result.success(entity)
    }

    override fun getReportById(reportId: String): Flow<LocalReportEntity?> {
        return localReportDao.getReportById(reportId)
    }

    override fun getReportsForUser(userId: String): Flow<List<LocalReportEntity>> {
        return localReportDao.getAllReports(userId)
    }

    override fun getPendingReports(): Flow<List<LocalReportEntity>> {
        return localReportDao.getPendingReports()
    }

    override fun getPendingReportsCount(): Flow<Int> {
        return localReportDao.getPendingReportsCount()
    }

    override suspend fun syncPendingReports(): Result<Int> {
        return try {
            val pendingList = localReportDao.getPendingReports().firstOrNull() ?: emptyList()
            if (pendingList.isEmpty()) {
                return Result.success(0)
            }

            var syncedCount = 0
            for (report in pendingList) {
                localReportDao.updateSyncStatus(report.reportId, "SYNCING", report.retryCount)

                val req = ReportJsonRequest(
                    imageBase64 = report.imageUrl ?: report.imageUri,
                    category = report.category,
                    description = report.description,
                    latitude = report.latitude,
                    longitude = report.longitude,
                    accuracy = report.accuracy,
                    address = report.address,
                    ward = report.ward,
                    citizenId = report.userId,
                    citizenName = report.citizenName
                )

                val response = reportApi.submitReportJson(req)
                if (response.isSuccessful && response.body()?.success == true) {
                    val serverReport = response.body()?.report
                    val finalId = serverReport?.id ?: report.reportId

                    localReportDao.deleteReport(report.reportId)
                    localReportDao.insertReport(
                        report.copy(
                            reportId = finalId,
                            status = serverReport?.status ?: "SUBMITTED",
                            syncStatus = "SYNCED",
                            updatedAt = System.currentTimeMillis()
                        )
                    )

                    activityDao.insertActivity(
                        CivicActivityEntity(
                            id = "act_synced_${System.currentTimeMillis()}_$finalId",
                            userId = report.userId,
                            type = "REPORT_SUBMITTED",
                            title = "Report Synced (${report.category.capitalize(Locale.ROOT)})",
                            category = report.category,
                            timestamp = System.currentTimeMillis(),
                            pointsEarned = 40
                        )
                    )
                    syncedCount++
                } else {
                    localReportDao.updateSyncStatus(report.reportId, "FAILED", report.retryCount + 1)
                }
            }

            Result.success(syncedCount)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun retryReport(reportId: String): Result<LocalReportEntity> {
        val report = localReportDao.getReportByIdDirect(reportId)
            ?: return Result.failure(IllegalArgumentException("Report not found"))

        localReportDao.updateSyncStatus(reportId, "SYNCING", report.retryCount + 1)

        return try {
            val req = ReportJsonRequest(
                imageBase64 = report.imageUrl ?: report.imageUri,
                category = report.category,
                description = report.description,
                latitude = report.latitude,
                longitude = report.longitude,
                accuracy = report.accuracy,
                address = report.address,
                ward = report.ward,
                citizenId = report.userId,
                citizenName = report.citizenName
            )

            val response = reportApi.submitReportJson(req)
            if (response.isSuccessful && response.body()?.success == true) {
                val serverReport = response.body()?.report
                val finalId = serverReport?.id ?: report.reportId

                val updated = report.copy(
                    reportId = finalId,
                    status = serverReport?.status ?: "SUBMITTED",
                    syncStatus = "SYNCED",
                    updatedAt = System.currentTimeMillis()
                )

                localReportDao.deleteReport(report.reportId)
                localReportDao.insertReport(updated)

                activityDao.insertActivity(
                    CivicActivityEntity(
                        id = "act_synced_${System.currentTimeMillis()}_$finalId",
                        userId = report.userId,
                        type = "REPORT_SUBMITTED",
                        title = "Report Synced (${report.category.capitalize(Locale.ROOT)})",
                        category = report.category,
                        timestamp = System.currentTimeMillis(),
                        pointsEarned = 40
                    )
                )

                Result.success(updated)
            } else {
                localReportDao.updateSyncStatus(reportId, "FAILED", report.retryCount + 1)
                Result.failure(Exception("Sync failed: ${response.message()}"))
            }
        } catch (e: Exception) {
            localReportDao.updateSyncStatus(reportId, "FAILED", report.retryCount + 1)
            Result.failure(e)
        }
    }

    override suspend fun deleteReport(reportId: String): Result<Unit> {
        return try {
            localReportDao.deleteReport(reportId)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
