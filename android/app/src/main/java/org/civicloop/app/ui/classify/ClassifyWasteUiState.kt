package org.civicloop.app.ui.classify

import android.net.Uri
import org.civicloop.app.data.waste.models.WasteClassification
import java.io.File

/**
 * Screen 7 - Classification state machine
 */
sealed interface ClassificationUiState {
    data object Idle : ClassificationUiState
    data object SelectingImage : ClassificationUiState
    data object Analyzing : ClassificationUiState
    data class Success(val result: WasteClassification) : ClassificationUiState
    data class Error(val message: String) : ClassificationUiState
}

data class ClassifyWasteScreenState(
    val classificationState: ClassificationUiState = ClassificationUiState.Idle,
    val selectedImageFile: File? = null,
    val selectedImageUri: Uri? = null,
    val recentClassifications: List<WasteClassification> = emptyList(),
    val isCameraActive: Boolean = false,
    val isCameraPermissionDenied: Boolean = false,
    val showManualCategoryPicker: Boolean = false,
    val isOffline: Boolean = false,
    val isOfflineSaved: Boolean = false,
    val analysisStep: String = "Identifying material..."
)
