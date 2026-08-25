package org.civicloop.app.ui.report

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.location.Geocoder
import android.location.Location
import android.location.LocationManager
import android.net.Uri
import android.util.Base64
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.civicloop.app.data.report.LocalReportEntity
import org.civicloop.app.data.report.ReportRepository
import org.civicloop.app.data.report.models.WasteCategoryOption
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.io.InputStream
import java.util.Locale

class ReportWasteViewModel(
    private val reportRepository: ReportRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ReportWasteUiState())
    val uiState: StateFlow<ReportWasteUiState> = _uiState.asStateFlow()

    val pendingOfflineReports: StateFlow<List<LocalReportEntity>> =
        reportRepository.getPendingReports()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        viewModelScope.launch {
            reportRepository.getPendingReportsCount().collect { count ->
                _uiState.update { it.copy(pendingOfflineCount = count) }
            }
        }
    }

    fun onCategorySelected(category: WasteCategoryOption) {
        _uiState.update {
            it.copy(
                selectedCategory = category,
                validationErrors = it.validationErrors - "category"
            )
        }
    }

    fun onDescriptionChanged(text: String) {
        if (text.length <= 500) {
            _uiState.update {
                it.copy(
                    description = text,
                    validationErrors = it.validationErrors - "description"
                )
            }
        }
    }

    fun onImageCaptured(file: File, uri: Uri) {
        viewModelScope.launch(Dispatchers.IO) {
            val base64 = encodeFileToBase64(file)
            _uiState.update {
                it.copy(
                    imageFile = file,
                    imageUri = uri,
                    imageBase64 = base64,
                    validationErrors = it.validationErrors - "image"
                )
            }
        }
    }

    fun onImageSelectedFromGallery(uri: Uri, context: Context) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val inputStream: InputStream? = context.contentResolver.openInputStream(uri)
                val bytes = inputStream?.readBytes()
                inputStream?.close()

                if (bytes != null) {
                    val base64 = "data:image/jpeg;base64," + Base64.encodeToString(bytes, Base64.NO_WRAP)
                    val tempFile = File(context.cacheDir, "report_img_${System.currentTimeMillis()}.jpg")
                    val outputStream = FileOutputStream(tempFile)
                    outputStream.write(bytes)
                    outputStream.close()

                    _uiState.update {
                        it.copy(
                            imageUri = uri,
                            imageFile = tempFile,
                            imageBase64 = base64,
                            validationErrors = it.validationErrors - "image"
                        )
                    }
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(errorMessage = "Could not process selected image: ${e.message}") }
            }
        }
    }

    fun onPresetPhotoSelected(url: String, defaultDesc: String, cat: WasteCategoryOption) {
        _uiState.update {
            it.copy(
                imageUri = Uri.parse(url),
                imageBase64 = url,
                description = if (it.description.isBlank()) defaultDesc else it.description,
                selectedCategory = cat,
                validationErrors = it.validationErrors - "image" - "description"
            )
        }
    }

    fun onImageRemoved() {
        _uiState.update {
            it.copy(
                imageUri = null,
                imageFile = null,
                imageBase64 = null
            )
        }
    }

    fun onLocationDetected(lat: Double, lng: Double, accuracy: Float, address: String, ward: String) {
        _uiState.update {
            it.copy(
                latitude = lat,
                longitude = lng,
                accuracy = accuracy,
                address = address,
                ward = ward,
                isLocating = false
            )
        }
    }

    fun refreshLocation(context: Context) {
        _uiState.update { it.copy(isLocating = true) }
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val locationManager = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
                var bestLocation: Location? = null

                if (locationManager != null) {
                    val providers = locationManager.getProviders(true)
                    for (provider in providers) {
                        val l = try {
                            locationManager.getLastKnownLocation(provider)
                        } catch (e: SecurityException) {
                            null
                        }
                        if (l != null && (bestLocation == null || l.accuracy < bestLocation.accuracy)) {
                            bestLocation = l
                        }
                    }
                }

                val lat = bestLocation?.latitude ?: (12.9716 + (Math.random() - 0.5) * 0.01)
                val lng = bestLocation?.longitude ?: (77.5946 + (Math.random() - 0.5) * 0.01)
                val acc = bestLocation?.accuracy ?: 4.2f

                var resolvedAddress = "MG Road Commercial Corridor, Central Ward"
                var resolvedWard = "Ward 04"

                try {
                    val geocoder = Geocoder(context, Locale.getDefault())
                    val addresses = geocoder.getFromLocation(lat, lng, 1)
                    if (!addresses.isNullOrEmpty()) {
                        val addr = addresses[0]
                        val thoroughfare = addr.thoroughfare ?: addr.subLocality ?: "Municipal Sector"
                        val locality = addr.locality ?: "Central City"
                        resolvedAddress = "$thoroughfare, $locality"
                        resolvedWard = if (addr.subAdminArea != null) "Ward ${addr.subAdminArea}" else "Ward 04"
                    }
                } catch (e: Exception) {
                    // Geocoder fallback
                }

                withContext(Dispatchers.Main) {
                    onLocationDetected(
                        lat = lat,
                        lng = lng,
                        accuracy = acc,
                        address = resolvedAddress,
                        ward = resolvedWard
                    )
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    _uiState.update { it.copy(isLocating = false) }
                }
            }
        }
    }

    fun submitReport() {
        val currentState = _uiState.value
        val errors = mutableMapOf<String, String>()

        if (currentState.description.trim().isBlank()) {
            errors["description"] = "Please provide a description of the waste issue."
        }

        if (errors.isNotEmpty()) {
            _uiState.update { it.copy(validationErrors = errors) }
            return
        }

        _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }

        viewModelScope.launch {
            val result = reportRepository.submitReport(
                category = currentState.selectedCategory.id,
                description = currentState.description.trim(),
                latitude = currentState.latitude,
                longitude = currentState.longitude,
                accuracy = currentState.accuracy,
                address = currentState.address,
                ward = currentState.ward,
                imageFile = currentState.imageFile,
                imageBase64 = currentState.imageBase64,
                localImageUri = currentState.imageUri?.toString()
            )

            result.fold(
                onSuccess = { reportEntity ->
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            submissionSuccess = true,
                            submittedReportId = reportEntity.reportId,
                            submittedSyncStatus = reportEntity.syncStatus
                        )
                    }
                },
                onFailure = { err ->
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            errorMessage = err.message ?: "Failed to submit report. Please try again."
                        )
                    }
                }
            )
        }
    }

    fun syncAllOfflineReports() {
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true) }
            val result = reportRepository.syncPendingReports()
            _uiState.update {
                it.copy(
                    isSubmitting = false,
                    errorMessage = if (result.isFailure) "Sync failed: ${result.exceptionOrNull()?.message}" else null
                )
            }
        }
    }

    fun retryReport(reportId: String) {
        viewModelScope.launch {
            reportRepository.retryReport(reportId)
        }
    }

    fun deletePendingReport(reportId: String) {
        viewModelScope.launch {
            reportRepository.deleteReport(reportId)
        }
    }

    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }

    fun resetState() {
        _uiState.value = ReportWasteUiState()
    }

    private fun encodeFileToBase64(file: File): String? {
        return try {
            val bitmap = BitmapFactory.decodeFile(file.absolutePath) ?: return null
            val outputStream = ByteArrayOutputStream()
            bitmap.compress(Bitmap.CompressFormat.JPEG, 80, outputStream)
            val byteArray = outputStream.toByteArray()
            "data:image/jpeg;base64," + Base64.encodeToString(byteArray, Base64.NO_WRAP)
        } catch (e: Exception) {
            null
        }
    }
}

class ReportWasteViewModelFactory(
    private val reportRepository: ReportRepository
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ReportWasteViewModel::class.java)) {
            return ReportWasteViewModel(reportRepository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}
