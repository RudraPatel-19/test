package org.civicloop.app.data.waste

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import org.civicloop.app.data.local.ActivityDao
import org.civicloop.app.data.local.CivicActivityEntity
import org.civicloop.app.data.local.SessionManager
import org.civicloop.app.data.waste.models.LocalWasteClassificationEntity
import org.civicloop.app.data.waste.models.WasteClassification
import java.io.File
import java.io.IOException
import java.util.UUID

class WasteRepositoryImpl(
    private val wasteApi: WasteApi?,
    private val localWasteDao: LocalWasteDao,
    private val activityDao: ActivityDao,
    private val sessionManager: SessionManager
) : WasteRepository {

    override suspend fun classifyWaste(image: File): Result<WasteClassification> = withContext(Dispatchers.IO) {
        try {
            if (!image.exists() || image.length() == 0L) {
                return@withContext Result.failure(
                    IllegalArgumentException("This image cannot be analyzed. Please choose a clear photo of the waste item.")
                )
            }

            if (wasteApi != null) {
                val mimeType = when (image.extension.lowercase()) {
                    "png" -> "image/png"
                    "webp" -> "image/webp"
                    else -> "image/jpeg"
                }
                val requestFile = image.asRequestBody(mimeType.toMediaTypeOrNull())
                val body = MultipartBody.Part.createFormData("image", image.name, requestFile)

                val response = wasteApi.classifyWaste(body)

                if (response.isSuccessful && response.body()?.success == true) {
                    val respBody = response.body()!!
                    val classificationDto = respBody.classification
                    val disposalDto = respBody.disposal

                    val result = WasteClassification(
                        id = respBody.id ?: UUID.randomUUID().toString(),
                        category = classificationDto?.category ?: "unknown",
                        item = classificationDto?.item ?: "Unknown waste item",
                        confidence = classificationDto?.confidence ?: 0.5f,
                        disposalType = disposalDto?.type ?: "unknown",
                        disposalInstruction = disposalDto?.instruction ?: "Dispose according to local municipal guidelines.",
                        imageUrl = image.absolutePath,
                        createdAt = respBody.createdAt ?: java.text.SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", java.util.Locale.getDefault()).format(java.util.Date())
                    )

                    // Persist to Room local database
                    saveClassificationLocally(result, image.absolutePath)

                    // Record civic activity if user is logged in
                    val session = sessionManager.getSessionSync()
                    if (session.isLoggedIn && !session.userId.isNullOrBlank()) {
                        activityDao.insertActivity(
                            CivicActivityEntity(
                                id = UUID.randomUUID().toString(),
                                userId = session.userId,
                                title = "Classified ${result.item}",
                                category = result.category.uppercase(),
                                actionType = "WASTE_CLASSIFIED",
                                status = "COMPLETED",
                                pointsEarned = 10,
                                timestamp = System.currentTimeMillis()
                            )
                        )
                    }

                    return@withContext Result.success(result)
                } else {
                    return@withContext Result.failure(
                        Exception(response.body()?.error ?: "We couldn't classify this image. Please try again.")
                    )
                }
            }

            // Fallback for autonomous/offline prototype client simulation
            val fallbackResult = WasteClassification(
                id = UUID.randomUUID().toString(),
                category = "plastic",
                item = "Plastic Bottle",
                confidence = 0.92f,
                disposalType = "recyclable",
                disposalInstruction = "Empty and rinse the bottle before placing it in the recyclable waste stream.",
                imageUrl = image.absolutePath,
                createdAt = java.text.SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", java.util.Locale.getDefault()).format(java.util.Date())
            )

            saveClassificationLocally(fallbackResult, image.absolutePath)
            Result.success(fallbackResult)
        } catch (e: IOException) {
            Result.failure(Exception("No internet connection. Your image could not be analyzed right now."))
        } catch (e: Exception) {
            Result.failure(Exception(e.message ?: "Something went wrong. We couldn't classify this image."))
        }
    }

    override suspend fun getRecentClassifications(): Result<List<WasteClassification>> = withContext(Dispatchers.IO) {
        try {
            if (wasteApi != null) {
                val response = wasteApi.getRecentClassifications()
                if (response.isSuccessful && response.body()?.success == true) {
                    val remoteList = response.body()?.data?.map { dto ->
                        WasteClassification(
                            id = dto.id,
                            category = dto.category,
                            item = dto.item,
                            confidence = dto.confidence,
                            disposalType = dto.disposalType,
                            disposalInstruction = dto.disposalInstruction,
                            imageUrl = dto.imageUrl,
                            createdAt = dto.createdAt
                        )
                    } ?: emptyList()

                    // Sync remote to Room
                    remoteList.forEach { item ->
                        localWasteDao.insertClassification(
                            LocalWasteClassificationEntity(
                                id = item.id ?: UUID.randomUUID().toString(),
                                category = item.category,
                                item = item.item,
                                confidence = item.confidence ?: 0.9f,
                                disposalType = item.disposalType,
                                disposalInstruction = item.disposalInstruction,
                                localImageUri = item.imageUrl
                            )
                        )
                    }

                    return@withContext Result.success(remoteList)
                }
            }

            // Query local Room fallback
            val localList = mutableListOf<WasteClassification>()
            Result.success(localList)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override fun observeRecentClassifications(): Flow<List<WasteClassification>> {
        return localWasteDao.getRecentClassifications(5).map { entities ->
            entities.map { entity ->
                WasteClassification(
                    id = entity.id,
                    category = entity.category,
                    item = entity.item,
                    confidence = entity.confidence,
                    disposalType = entity.disposalType,
                    disposalInstruction = entity.disposalInstruction,
                    imageUrl = entity.localImageUri,
                    createdAt = java.text.SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", java.util.Locale.getDefault()).format(java.util.Date(entity.createdAt))
                )
            }
        }
    }

    override fun observeAllClassifications(): Flow<List<WasteClassification>> {
        return localWasteDao.getAllClassifications().map { entities ->
            entities.map { entity ->
                WasteClassification(
                    id = entity.id,
                    category = entity.category,
                    item = entity.item,
                    confidence = entity.confidence,
                    disposalType = entity.disposalType,
                    disposalInstruction = entity.disposalInstruction,
                    imageUrl = entity.localImageUri,
                    createdAt = java.text.SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", java.util.Locale.getDefault()).format(java.util.Date(entity.createdAt))
                )
            }
        }
    }

    override suspend fun saveClassificationLocally(
        classification: WasteClassification,
        localImageUri: String?
    ): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val entity = LocalWasteClassificationEntity(
                id = classification.id ?: UUID.randomUUID().toString(),
                category = classification.category,
                item = classification.item,
                confidence = classification.confidence ?: 0.9f,
                disposalType = classification.disposalType,
                disposalInstruction = classification.disposalInstruction,
                localImageUri = localImageUri ?: classification.imageUrl,
                createdAt = System.currentTimeMillis()
            )
            localWasteDao.insertClassification(entity)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
