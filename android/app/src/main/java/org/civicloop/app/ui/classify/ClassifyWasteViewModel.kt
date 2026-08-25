package org.civicloop.app.ui.classify

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.civicloop.app.data.waste.WasteRepository
import org.civicloop.app.data.waste.models.WasteClassification
import java.io.File

class ClassifyWasteViewModel(
    private val repository: WasteRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ClassifyWasteScreenState())
    val uiState: StateFlow<ClassifyWasteScreenState> = _uiState.asStateFlow()

    private var analysisJob: Job? = null

    init {
        observeRecentClassifications()
        loadRecentClassifications()
    }

    private fun observeRecentClassifications() {
        viewModelScope.launch {
            repository.observeRecentClassifications().collect { recentList ->
                _uiState.update { it.copy(recentClassifications = recentList) }
            }
        }
    }

    fun loadRecentClassifications() {
        viewModelScope.launch {
            repository.getRecentClassifications().onSuccess { recentList ->
                if (recentList.isNotEmpty()) {
                    _uiState.update { it.copy(recentClassifications = recentList) }
                }
            }
        }
    }

    fun onImageSelected(uri: Uri?, file: File?) {
        if (file != null && file.exists()) {
            _uiState.update {
                it.copy(
                    selectedImageFile = file,
                    selectedImageUri = uri,
                    classificationState = ClassificationUiState.SelectingImage,
                    isCameraActive = false,
                    isCameraPermissionDenied = false,
                    isOfflineSaved = false
                )
            }
        }
    }

    fun onImageCaptured(file: File) {
        _uiState.update {
            it.copy(
                selectedImageFile = file,
                selectedImageUri = Uri.fromFile(file),
                classificationState = ClassificationUiState.SelectingImage,
                isCameraActive = false,
                isCameraPermissionDenied = false,
                isOfflineSaved = false
            )
        }
    }

    fun onRemoveImage() {
        analysisJob?.cancel()
        _uiState.update {
            it.copy(
                selectedImageFile = null,
                selectedImageUri = null,
                classificationState = ClassificationUiState.Idle,
                isOfflineSaved = false
            )
        }
    }

    fun classifyImage() {
        val file = _uiState.value.selectedImageFile
        if (file == null || !file.exists()) {
            _uiState.update {
                it.copy(
                    classificationState = ClassificationUiState.Error(
                        "This image cannot be analyzed. Please choose a clear photo of the waste item."
                    )
                )
            }
            return
        }

        // Prevent duplicate classification requests
        if (_uiState.value.classificationState is ClassificationUiState.Analyzing) return

        _uiState.update {
            it.copy(
                classificationState = ClassificationUiState.Analyzing,
                analysisStep = "Identifying material..."
            )
        }

        analysisJob = viewModelScope.launch {
            // Animate progress steps for smooth civic experience
            launch {
                delay(600)
                _uiState.update { it.copy(analysisStep = "Checking waste category...") }
                delay(700)
                _uiState.update { it.copy(analysisStep = "Preparing disposal guidance...") }
            }

            val result = repository.classifyWaste(file)

            result.fold(
                onSuccess = { classification ->
                    _uiState.update {
                        it.copy(
                            classificationState = ClassificationUiState.Success(classification)
                        )
                    }
                },
                onFailure = { error ->
                    val errorMsg = error.message ?: "Something went wrong. We couldn't classify this image."
                    val isOffline = errorMsg.contains("internet", ignoreCase = true)
                    _uiState.update {
                        it.copy(
                            classificationState = ClassificationUiState.Error(errorMsg),
                            isOffline = isOffline
                        )
                    }
                }
            )
        }
    }

    fun classifyAnother() {
        analysisJob?.cancel()
        _uiState.update {
            it.copy(
                selectedImageFile = null,
                selectedImageUri = null,
                classificationState = ClassificationUiState.Idle,
                isOfflineSaved = false,
                showManualCategoryPicker = false
            )
        }
    }

    fun saveImageOffline() {
        val file = _uiState.value.selectedImageFile
        if (file != null) {
            viewModelScope.launch {
                val offlineItem = WasteClassification(
                    id = "offline_${System.currentTimeMillis()}",
                    category = "unknown",
                    item = "Saved Waste Image (Pending Upload)",
                    confidence = null,
                    disposalType = "unknown",
                    disposalInstruction = "Image saved locally on device. Analysis will be requested when internet connectivity is restored.",
                    imageUrl = file.absolutePath
                )
                repository.saveClassificationLocally(offlineItem, file.absolutePath)
                _uiState.update { it.copy(isOfflineSaved = true) }
            }
        }
    }

    fun showManualPicker() {
        _uiState.update { it.copy(showManualCategoryPicker = true) }
    }

    fun hideManualPicker() {
        _uiState.update { it.copy(showManualCategoryPicker = false) }
    }

    fun selectManualCategory(category: String, item: String) {
        val disposalType = when (category) {
            "plastic", "paper", "glass", "metal" -> "recyclable"
            "organic" -> "organic"
            "e_waste" -> "e_waste"
            "hazardous" -> "hazardous"
            "sanitary" -> "sanitary"
            else -> "general"
        }

        val instruction = when (disposalType) {
            "recyclable" -> "Place in the dry recycling stream or dedicated collection facility."
            "organic" -> "Deposit in the organic compost bin."
            "e_waste" -> "Drop off at a certified e-waste recycling depot."
            "hazardous" -> "Do not place in curbside bins. Hand over at a municipal hazardous depot."
            "sanitary" -> "Wrap securely and place in the sanitary waste container."
            else -> "Dispose in the general non-recyclable municipal bin."
        }

        val manualClassification = WasteClassification(
            id = "manual_${System.currentTimeMillis()}",
            category = category,
            item = item,
            confidence = 1.0f,
            disposalType = disposalType,
            disposalInstruction = instruction,
            imageUrl = _uiState.value.selectedImageFile?.absolutePath
        )

        viewModelScope.launch {
            repository.saveClassificationLocally(manualClassification, _uiState.value.selectedImageFile?.absolutePath)
        }

        _uiState.update {
            it.copy(
                showManualCategoryPicker = false,
                classificationState = ClassificationUiState.Success(manualClassification)
            )
        }
    }

    fun startCamera() {
        _uiState.update { it.copy(isCameraActive = true, isCameraPermissionDenied = false) }
    }

    fun closeCamera() {
        _uiState.update { it.copy(isCameraActive = false) }
    }

    fun setCameraPermissionDenied(denied: Boolean) {
        _uiState.update { it.copy(isCameraPermissionDenied = denied, isCameraActive = false) }
    }
}
