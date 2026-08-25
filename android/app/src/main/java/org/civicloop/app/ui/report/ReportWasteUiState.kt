package org.civicloop.app.ui.report

import android.net.Uri
import org.civicloop.app.data.report.models.WasteCategoryOption
import java.io.File

data class ReportWasteUiState(
    val selectedCategory: WasteCategoryOption = WasteCategoryOption.PLASTIC,
    val imageUri: Uri? = null,
    val imageFile: File? = null,
    val imageBase64: String? = null,
    val description: String = "",
    val latitude: Double = 12.9716,
    val longitude: Double = 77.5946,
    val accuracy: Float = 4.5f,
    val address: String = "MG Road Metro Station (Exit Gate 2), Central Ward",
    val ward: String = "Ward 04",
    val isLocating: Boolean = false,
    val isSubmitting: Boolean = false,
    val isOnline: Boolean = true,
    val submissionSuccess: Boolean = false,
    val submittedReportId: String? = null,
    val submittedSyncStatus: String? = null,
    val errorMessage: String? = null,
    val validationErrors: Map<String, String> = emptyMap(),
    val pendingOfflineCount: Int = 0
) {
    val isDescriptionValid: Boolean
        get() = description.trim().isNotBlank() && description.length <= 500

    val isCategoryValid: Boolean
        get() = true

    val isFormValid: Boolean
        get() = isDescriptionValid && isCategoryValid && !isSubmitting
}
