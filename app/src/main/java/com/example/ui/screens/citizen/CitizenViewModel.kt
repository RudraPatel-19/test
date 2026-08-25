package com.example.ui.screens.citizen

import android.graphics.Bitmap
import android.util.Base64
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.BuildConfig
import com.example.data.api.*
import com.example.data.model.*
import com.example.data.repository.CivicRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.io.ByteArrayOutputStream
import javax.inject.Inject

@HiltViewModel
class CitizenViewModel @Inject constructor(
    private val civicRepository: CivicRepository
) : ViewModel() {

    val currentUser: StateFlow<User?> = civicRepository.currentUser
    val reports: StateFlow<List<Report>> = civicRepository.reports
    val tickets: StateFlow<List<Ticket>> = civicRepository.tickets
    val rewards: StateFlow<List<Reward>> = civicRepository.rewards
    val redemptions: StateFlow<List<Redemption>> = civicRepository.redemptions
    val transactions: StateFlow<List<CreditTransaction>> = civicRepository.transactions
    val notifications: StateFlow<List<CivicNotification>> = civicRepository.notifications

    // Waste Reporting Form State
    private val _isScanning = MutableStateFlow(false)
    val isScanning: StateFlow<Boolean> = _isScanning.asStateFlow()

    private val _scanCategory = MutableStateFlow<WasteCategory>(WasteCategory.RECYCLABLE)
    val scanCategory: StateFlow<WasteCategory> = _scanCategory.asStateFlow()

    private val _scanConfidence = MutableStateFlow(0.94f)
    val scanConfidence: StateFlow<Float> = _scanConfidence.asStateFlow()

    private val _detectedWard = MutableStateFlow("Ward 04 - Central")
    val detectedWard: StateFlow<String> = _detectedWard.asStateFlow()

    private val _detectedAddress = MutableStateFlow("MG Road, Near Metro Gate 2")
    val detectedAddress: StateFlow<String> = _detectedAddress.asStateFlow()

    private val _isSubmitting = MutableStateFlow(false)
    val isSubmitting: StateFlow<Boolean> = _isSubmitting.asStateFlow()

    private val _reportSuccessTicket = MutableStateFlow<Ticket?>(null)
    val reportSuccessTicket: StateFlow<Ticket?> = _reportSuccessTicket.asStateFlow()

    // Redeem State
    private val _latestRedeemed = MutableStateFlow<Redemption?>(null)
    val latestRedeemed: StateFlow<Redemption?> = _latestRedeemed.asStateFlow()

    fun runRealAiScan(bitmap: Bitmap, onScanComplete: () -> Unit = {}) {
        viewModelScope.launch {
            _isScanning.value = true
            
            try {
                val outputStream = ByteArrayOutputStream()
                bitmap.compress(Bitmap.CompressFormat.JPEG, 80, outputStream)
                val base64Image = Base64.encodeToString(outputStream.toByteArray(), Base64.NO_WRAP)
                
                val prompt = "Analyze the image and determine the primary type of waste. Choose exactly one category from: RECYCLABLE, ORGANIC, HAZARDOUS, E_WASTE, MIXED. Also estimate your confidence from 0 to 100. Respond strictly with the category name followed by the confidence number (e.g. 'RECYCLABLE 95')."
                
                val request = GenerateContentRequest(
                    contents = listOf(Content(
                        parts = listOf(
                            Part(text = prompt),
                            Part(inlineData = InlineData(mimeType = "image/jpeg", data = base64Image))
                        )
                    ))
                )
                
                val apiKey = BuildConfig.GEMINI_API_KEY
                val response = RetrofitClient.service.generateContent(apiKey, request)
                
                val responseText = response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text ?: ""
                
                var parsedCategory = WasteCategory.MIXED
                var parsedConfidence = 0.5f

                val textUpper = responseText.uppercase()
                if (textUpper.contains("RECYCLABLE")) parsedCategory = WasteCategory.RECYCLABLE
                else if (textUpper.contains("ORGANIC")) parsedCategory = WasteCategory.ORGANIC
                else if (textUpper.contains("HAZARDOUS")) parsedCategory = WasteCategory.HAZARDOUS
                else if (textUpper.contains("E_WASTE") || textUpper.contains("E-WASTE") || textUpper.contains("EWASTE")) parsedCategory = WasteCategory.E_WASTE
                else if (textUpper.contains("MIXED")) parsedCategory = WasteCategory.MIXED

                val numberRegex = Regex("\\d+")
                val matches = numberRegex.findAll(responseText).toList()
                if (matches.isNotEmpty()) {
                    val num = matches.last().value.toFloatOrNull() ?: 50f
                    if (num in 1f..100f) {
                        parsedConfidence = num / 100f
                    }
                }
                
                _scanCategory.value = parsedCategory
                _scanConfidence.value = parsedConfidence
            } catch (e: Exception) {
                e.printStackTrace()
            } finally {
                _isScanning.value = false
                onScanComplete()
            }
        }
    }

    fun runAiScanSimulation(imageKey: String, onScanComplete: () -> Unit = {}) {
        viewModelScope.launch {
            _isScanning.value = true
            delay(1400) // Realistic AI scanning delay
            // Determine category
            val (category, confidence) = when {
                imageKey.contains("plastic", ignoreCase = true) || imageKey.contains("bottle", ignoreCase = true) ->
                    WasteCategory.RECYCLABLE to 0.96f
                imageKey.contains("food", ignoreCase = true) || imageKey.contains("leaf", ignoreCase = true) ->
                    WasteCategory.ORGANIC to 0.91f
                imageKey.contains("battery", ignoreCase = true) || imageKey.contains("circuit", ignoreCase = true) ->
                    WasteCategory.E_WASTE to 0.98f
                else ->
                    WasteCategory.RECYCLABLE to 0.94f
            }
            _scanCategory.value = category
            _scanConfidence.value = confidence
            _isScanning.value = false
            onScanComplete()
        }
    }

    fun setCategoryManually(category: WasteCategory) {
        _scanCategory.value = category
        _scanConfidence.value = 1.0f
    }

    fun submitReport(
        description: String,
        onSuccess: (Ticket) -> Unit,
        onError: (String) -> Unit
    ) {
        viewModelScope.launch {
            _isSubmitting.value = true
            val result = civicRepository.submitReport(
                description = description.ifBlank { "Waste cluster identified on sidewalk" },
                address = _detectedAddress.value,
                ward = _detectedWard.value,
                latitude = 12.9716 + (Math.random() - 0.5) * 0.008,
                longitude = 77.5946 + (Math.random() - 0.5) * 0.008,
                category = _scanCategory.value,
                aiConfidence = _scanConfidence.value,
                imageUrl = "report_img_${System.currentTimeMillis()}"
            )
            _isSubmitting.value = false
            if (result.isSuccess) {
                val report = result.getOrNull()
                val assignedTicket = civicRepository.tickets.value.firstOrNull { it.reportId == report?.id }
                _reportSuccessTicket.value = assignedTicket
                if (assignedTicket != null) {
                    onSuccess(assignedTicket)
                }
            } else {
                onError(result.exceptionOrNull()?.message ?: "Submission failed")
            }
        }
    }

    fun confirmCleanup(ticketId: String, onConfirmed: () -> Unit = {}) {
        viewModelScope.launch {
            civicRepository.confirmCitizenCleanup(ticketId)
            onConfirmed()
        }
    }

    fun redeemReward(rewardId: String, onSuccess: (Redemption) -> Unit, onError: (String) -> Unit) {
        viewModelScope.launch {
            val result = civicRepository.redeemReward(rewardId)
            if (result.isSuccess) {
                val redemption = result.getOrNull()!!
                _latestRedeemed.value = redemption
                onSuccess(redemption)
            } else {
                onError(result.exceptionOrNull()?.message ?: "Redemption failed")
            }
        }
    }
}
