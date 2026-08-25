package org.civicloop.app.data.waste

import kotlinx.coroutines.flow.Flow
import org.civicloop.app.data.waste.models.WasteClassification
import java.io.File

interface WasteRepository {

    suspend fun classifyWaste(
        image: File
    ): Result<WasteClassification>

    suspend fun getRecentClassifications(): Result<List<WasteClassification>>

    fun observeRecentClassifications(): Flow<List<WasteClassification>>

    fun observeAllClassifications(): Flow<List<WasteClassification>>

    suspend fun saveClassificationLocally(
        classification: WasteClassification,
        localImageUri: String? = null
    ): Result<Unit>
}
