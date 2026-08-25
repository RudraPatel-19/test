package org.civicloop.app.ui.collection.request

import android.annotation.SuppressLint
import android.content.Context
import android.location.Geocoder
import android.location.Location
import android.location.LocationManager
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.civicloop.app.data.collection.CollectionRepository
import org.civicloop.app.data.collection.CollectionRequestItem
import org.civicloop.app.data.collection.CreateCollectionRequestDto
import org.civicloop.app.data.collection.DuplicateRequestException
import org.civicloop.app.data.collection.TimeSlot
import org.civicloop.app.data.explore.ExploreCollectionPoint
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

data class RequestCollectionUiState(
    val collectionPointId: String = "",
    val collectionPoint: ExploreCollectionPoint? = null,
    val acceptedWasteCategories: List<String> = emptyList(),
    val selectedWasteCategory: String? = null,
    val quantity: String = "5",
    val selectedUnit: String = "kg",
    val latitude: Double = 12.9716,
    val longitude: Double = 77.5946,
    val accuracyMeters: Float = 4.5f,
    val address: String = "104 MG Road, Central Ward",
    val preferredDateIso: String = "", // YYYY-MM-DD
    val preferredDateDisplay: String = "", // e.g. "Wed, 26 Aug 2026"
    val availableTimeSlots: List<TimeSlot> = emptyList(),
    val selectedTimeSlot: TimeSlot? = null,
    val additionalNotes: String = "",
    val isLoadingPoint: Boolean = true,
    val isRefreshingLocation: Boolean = false,
    val isSubmitting: Boolean = false,
    val validationError: String? = null,
    val submissionError: String? = null,
    val isDuplicateError: Boolean = false,
    val submittedRequest: CollectionRequestItem? = null
)

class RequestCollectionViewModel(
    private val collectionPointId: String,
    private val collectionRepository: CollectionRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(RequestCollectionUiState(collectionPointId = collectionPointId))
    val uiState: StateFlow<RequestCollectionUiState> = _uiState.asStateFlow()

    init {
        initDefaultDate()
        loadCollectionPoint()
    }

    private fun initDefaultDate() {
        // Default to tomorrow
        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_YEAR, 1)
        val isoFormat = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val displayFormat = SimpleDateFormat("EEE, dd MMM yyyy", Locale.US)
        val dateIso = isoFormat.format(cal.time)
        val dateDisplay = displayFormat.format(cal.time)

        _uiState.update {
            it.copy(
                preferredDateIso = dateIso,
                preferredDateDisplay = dateDisplay
            )
        }

        fetchAvailableSlots(dateIso)
    }

    fun loadCollectionPoint() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingPoint = true, submissionError = null) }
            collectionRepository.getCollectionPoint(collectionPointId).collect { point ->
                if (point != null) {
                    val accepted = point.acceptedWaste.ifEmpty { listOf("Plastic", "Paper", "Metal") }
                    val currentSelected = _uiState.value.selectedWasteCategory
                    val newSelected = if (currentSelected != null && accepted.contains(currentSelected)) {
                        currentSelected
                    } else {
                        accepted.firstOrNull()
                    }

                    _uiState.update {
                        it.copy(
                            collectionPoint = point,
                            acceptedWasteCategories = accepted,
                            selectedWasteCategory = newSelected,
                            isLoadingPoint = false
                        )
                    }
                } else {
                    _uiState.update {
                        it.copy(isLoadingPoint = false)
                    }
                }
            }
        }
    }

    fun selectWasteCategory(category: String) {
        val accepted = _uiState.value.acceptedWasteCategories
        if (accepted.isEmpty() || accepted.any { it.equals(category, ignoreCase = true) }) {
            _uiState.update {
                it.copy(
                    selectedWasteCategory = category,
                    validationError = null
                )
            }
        }
    }

    fun onQuantityChanged(newQuantity: String) {
        // Filter numeric or decimal dot
        val filtered = newQuantity.filter { it.isDigit() || it == '.' }
        if (filtered.count { it == '.' } <= 1) {
            _uiState.update {
                it.copy(
                    quantity = filtered,
                    validationError = null
                )
            }
        }
    }

    fun onUnitChanged(unit: String) {
        _uiState.update {
            it.copy(selectedUnit = unit)
        }
    }

    fun onAddressChanged(newAddress: String) {
        _uiState.update {
            it.copy(
                address = newAddress,
                validationError = null
            )
        }
    }

    fun onDateSelected(year: Int, month: Int, dayOfMonth: Int) {
        val cal = Calendar.getInstance()
        cal.set(year, month, dayOfMonth, 0, 0, 0)
        cal.set(Calendar.MILLISECOND, 0)

        val todayCal = Calendar.getInstance()
        todayCal.set(Calendar.HOUR_OF_DAY, 0)
        todayCal.set(Calendar.MINUTE, 0)
        todayCal.set(Calendar.SECOND, 0)
        todayCal.set(Calendar.MILLISECOND, 0)

        if (cal.before(todayCal)) {
            _uiState.update {
                it.copy(validationError = "Please select a pickup date today or in the future.")
            }
            return
        }

        val isoFormat = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val displayFormat = SimpleDateFormat("EEE, dd MMM yyyy", Locale.US)
        val dateIso = isoFormat.format(cal.time)
        val dateDisplay = displayFormat.format(cal.time)

        _uiState.update {
            it.copy(
                preferredDateIso = dateIso,
                preferredDateDisplay = dateDisplay,
                validationError = null
            )
        }

        fetchAvailableSlots(dateIso)
    }

    fun fetchAvailableSlots(dateIso: String) {
        viewModelScope.launch {
            val result = collectionRepository.getAvailablePickupSlots(collectionPointId, dateIso)
            if (result.isSuccess) {
                val slots = result.getOrNull() ?: emptyList()
                val currentSlot = _uiState.value.selectedTimeSlot
                val validSlot = if (currentSlot != null && slots.any { it.id == currentSlot.id && it.available }) {
                    currentSlot
                } else {
                    slots.firstOrNull { it.available }
                }

                _uiState.update {
                    it.copy(
                        availableTimeSlots = slots,
                        selectedTimeSlot = validSlot
                    )
                }
            }
        }
    }

    fun selectTimeSlot(slot: TimeSlot) {
        if (slot.available) {
            _uiState.update {
                it.copy(
                    selectedTimeSlot = slot,
                    validationError = null
                )
            }
        }
    }

    fun onNotesChanged(notes: String) {
        if (notes.length <= 300) {
            _uiState.update {
                it.copy(additionalNotes = notes)
            }
        }
    }

    @SuppressLint("MissingPermission")
    fun refreshLocation(context: Context) {
        viewModelScope.launch {
            _uiState.update { it.copy(isRefreshingLocation = true) }
            try {
                val locationManager = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
                val isGpsEnabled = locationManager?.isProviderEnabled(LocationManager.GPS_PROVIDER) ?: false
                val isNetworkEnabled = locationManager?.isProviderEnabled(LocationManager.NETWORK_PROVIDER) ?: false

                var location: Location? = null
                if (isGpsEnabled) {
                    location = locationManager?.getLastKnownLocation(LocationManager.GPS_PROVIDER)
                }
                if (location == null && isNetworkEnabled) {
                    location = locationManager?.getLastKnownLocation(LocationManager.NETWORK_PROVIDER)
                }

                if (location != null) {
                    val lat = location.latitude
                    val lon = location.longitude
                    val accuracy = location.accuracy

                    val resolvedAddress = withContext(Dispatchers.IO) {
                        try {
                            val geocoder = Geocoder(context, Locale.getDefault())
                            val addresses = geocoder.getFromLocation(lat, lon, 1)
                            if (!addresses.isNullOrEmpty()) {
                                val addr = addresses[0]
                                listOfNotNull(
                                    addr.thoroughfare ?: addr.subLocality,
                                    addr.locality,
                                    addr.subAdminArea
                                ).joinToString(", ")
                            } else {
                                null
                            }
                        } catch (e: Exception) {
                            null
                        }
                    } ?: "Near ${String.format(Locale.US, "%.4f, %.4f", lat, lon)}"

                    _uiState.update {
                        it.copy(
                            latitude = lat,
                            longitude = lon,
                            accuracyMeters = accuracy,
                            address = resolvedAddress,
                            isRefreshingLocation = false
                        )
                    }
                } else {
                    _uiState.update {
                        it.copy(isRefreshingLocation = false)
                    }
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(isRefreshingLocation = false) }
            }
        }
    }

    fun submitRequest(onSuccess: (CollectionRequestItem) -> Unit) {
        val state = _uiState.value

        // Validation
        if (state.selectedWasteCategory.isNullOrBlank()) {
            _uiState.update { it.copy(validationError = "Select a waste type.") }
            return
        }

        val qty = state.quantity.toDoubleOrNull()
        if (qty == null || qty <= 0.0) {
            _uiState.update { it.copy(validationError = "Enter a valid quantity greater than zero.") }
            return
        }

        if (qty > 500.0) {
            _uiState.update { it.copy(validationError = "Maximum allowed quantity for standard collection is 500 ${state.selectedUnit}.") }
            return
        }

        if (state.address.isBlank()) {
            _uiState.update { it.copy(validationError = "Pickup location address is required.") }
            return
        }

        if (state.preferredDateIso.isBlank()) {
            _uiState.update { it.copy(validationError = "Select a valid pickup date.") }
            return
        }

        if (state.selectedTimeSlot == null) {
            _uiState.update { it.copy(validationError = "Please select an available pickup time slot.") }
            return
        }

        _uiState.update {
            it.copy(
                isSubmitting = true,
                validationError = null,
                submissionError = null,
                isDuplicateError = false
            )
        }

        viewModelScope.launch {
            val requestDto = CreateCollectionRequestDto(
                collectionPointId = state.collectionPointId,
                wasteCategoryId = state.selectedWasteCategory.lowercase(Locale.ROOT),
                quantity = qty,
                unit = state.selectedUnit,
                latitude = state.latitude,
                longitude = state.longitude,
                accuracy = state.accuracyMeters,
                address = state.address.trim(),
                preferredDate = state.preferredDateIso,
                preferredTimeSlotId = state.selectedTimeSlot.id,
                preferredTimeSlotText = state.selectedTimeSlot.timeText,
                notes = state.additionalNotes.ifBlank { null }
            )

            val result = collectionRepository.createCollectionRequest(requestDto)

            if (result.isSuccess) {
                val created = result.getOrNull()
                _uiState.update {
                    it.copy(
                        isSubmitting = false,
                        submittedRequest = created
                    )
                }
                if (created != null) {
                    onSuccess(created)
                }
            } else {
                val exception = result.exceptionOrNull()
                val isDuplicate = exception is DuplicateRequestException
                _uiState.update {
                    it.copy(
                        isSubmitting = false,
                        isDuplicateError = isDuplicate,
                        submissionError = exception?.message ?: "We couldn't create your collection request. Please try again."
                    )
                }
            }
        }
    }

    fun dismissErrors() {
        _uiState.update {
            it.copy(
                validationError = null,
                submissionError = null,
                isDuplicateError = false
            )
        }
    }
}

class RequestCollectionViewModelFactory(
    private val collectionPointId: String,
    private val collectionRepository: CollectionRepository
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(RequestCollectionViewModel::class.java)) {
            return RequestCollectionViewModel(collectionPointId, collectionRepository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
