package org.civicloop.app.ui.collection.schedule

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.civicloop.app.data.collection.CollectionRepository
import org.civicloop.app.data.collection.CollectionRequestItem
import org.civicloop.app.data.collection.CollectionStatusHelper
import org.civicloop.app.data.collection.ScheduleFilter
import org.civicloop.app.data.collection.TimeSlot
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

data class PickupScheduleUiState(
    val initialRequestId: String? = null,
    val selectedRequestId: String? = null,
    val allRequests: List<CollectionRequestItem> = emptyList(),
    val filteredRequests: List<CollectionRequestItem> = emptyList(),
    val selectedFilter: ScheduleFilter = ScheduleFilter.UPCOMING,
    val isLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    val errorMessage: String? = null,
    val successNotification: String? = null,
    // Reschedule state
    val isRescheduleDialogOpen: Boolean = false,
    val rescheduleTargetRequest: CollectionRequestItem? = null,
    val rescheduleDate: String = "",
    val availableDates: List<String> = emptyList(),
    val rescheduleSlots: List<TimeSlot> = emptyList(),
    val selectedSlot: TimeSlot? = null,
    val isLoadingSlots: Boolean = false,
    val isSubmittingAction: Boolean = false,
    // Cancel state
    val isCancelDialogOpen: Boolean = false,
    val cancelTargetRequest: CollectionRequestItem? = null,
    val cancelReason: String = "Plans changed",
    val cancelReasonOptions: List<String> = listOf(
        "Plans changed",
        "Already dropped off at collection center",
        "Incorrect date or time selected",
        "Wrong waste material category",
        "Other reasons"
    )
) {
    val selectedRequest: CollectionRequestItem?
        get() = if (selectedRequestId != null) {
            allRequests.find { it.id == selectedRequestId }
        } else null

    val upcomingCount: Int
        get() = allRequests.count { CollectionStatusHelper.isUpcoming(it.status) }

    val pastCount: Int
        get() = allRequests.count { CollectionStatusHelper.isPast(it.status) }

    val cancelledCount: Int
        get() = allRequests.count { CollectionStatusHelper.isCancelled(it.status) }
}

class PickupScheduleViewModel(
    private val initialRequestId: String? = null,
    private val collectionRepository: CollectionRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        PickupScheduleUiState(
            initialRequestId = initialRequestId,
            selectedRequestId = initialRequestId
        )
    )
    val uiState: StateFlow<PickupScheduleUiState> = _uiState.asStateFlow()

    init {
        loadSchedule()
    }

    fun loadSchedule(isRefresh: Boolean = false) {
        viewModelScope.launch {
            if (isRefresh) {
                _uiState.update { it.copy(isRefreshing = true, errorMessage = null) }
            } else {
                _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            }

            val result = collectionRepository.getMyCollectionRequests()
            if (result.isSuccess) {
                val requests = result.getOrDefault(emptyList()).sortedByDescending { it.createdAt }
                _uiState.update { state ->
                    val filtered = applyFilter(requests, state.selectedFilter)
                    state.copy(
                        allRequests = requests,
                        filteredRequests = filtered,
                        isLoading = false,
                        isRefreshing = false
                    )
                }
            } else {
                _uiState.update { state ->
                    state.copy(
                        isLoading = false,
                        isRefreshing = false,
                        errorMessage = result.exceptionOrNull()?.message ?: "Unable to fetch pickup schedule."
                    )
                }
            }
        }
    }

    fun selectFilter(filter: ScheduleFilter) {
        _uiState.update { state ->
            state.copy(
                selectedFilter = filter,
                filteredRequests = applyFilter(state.allRequests, filter)
            )
        }
    }

    fun selectRequest(requestId: String?) {
        _uiState.update { it.copy(selectedRequestId = requestId) }
    }

    fun openReschedule(request: CollectionRequestItem) {
        val nextDates = generateNext7Days()
        val defaultDate = nextDates.firstOrNull() ?: SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
        _uiState.update {
            it.copy(
                isRescheduleDialogOpen = true,
                rescheduleTargetRequest = request,
                availableDates = nextDates,
                rescheduleDate = defaultDate,
                selectedSlot = null,
                rescheduleSlots = emptyList()
            )
        }
        loadTimeSlotsForDate(request.collectionPointId, defaultDate)
    }

    fun onSelectRescheduleDate(date: String) {
        val currentTarget = _uiState.value.rescheduleTargetRequest ?: return
        _uiState.update {
            it.copy(
                rescheduleDate = date,
                selectedSlot = null
            )
        }
        loadTimeSlotsForDate(currentTarget.collectionPointId, date)
    }

    fun onSelectRescheduleSlot(slot: TimeSlot) {
        _uiState.update { it.copy(selectedSlot = slot) }
    }

    fun closeReschedule() {
        _uiState.update {
            it.copy(
                isRescheduleDialogOpen = false,
                rescheduleTargetRequest = null,
                rescheduleSlots = emptyList(),
                selectedSlot = null
            )
        }
    }

    private fun loadTimeSlotsForDate(pointId: String, date: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingSlots = true) }
            val result = collectionRepository.getAvailablePickupSlots(pointId, date)
            if (result.isSuccess) {
                val slots = result.getOrDefault(emptyList())
                _uiState.update {
                    it.copy(
                        isLoadingSlots = false,
                        rescheduleSlots = slots,
                        selectedSlot = slots.firstOrNull { slot -> slot.available }
                    )
                }
            } else {
                _uiState.update { it.copy(isLoadingSlots = false) }
            }
        }
    }

    fun submitReschedule() {
        val target = _uiState.value.rescheduleTargetRequest ?: return
        val date = _uiState.value.rescheduleDate
        val slot = _uiState.value.selectedSlot

        if (date.isBlank()) return

        viewModelScope.launch {
            _uiState.update { it.copy(isSubmittingAction = true, errorMessage = null) }
            val result = collectionRepository.reschedulePickup(
                requestId = target.id,
                newDate = date,
                timeSlotId = slot?.id,
                timeSlotText = slot?.timeText
            )

            if (result.isSuccess) {
                val updatedItem = result.getOrNull()
                _uiState.update { state ->
                    val updatedAll = state.allRequests.map {
                        if (it.id == target.id && updatedItem != null) updatedItem else it
                    }
                    state.copy(
                        isSubmittingAction = false,
                        isRescheduleDialogOpen = false,
                        rescheduleTargetRequest = null,
                        allRequests = updatedAll,
                        filteredRequests = applyFilter(updatedAll, state.selectedFilter),
                        successNotification = "Pickup successfully rescheduled to $date."
                    )
                }
            } else {
                _uiState.update {
                    it.copy(
                        isSubmittingAction = false,
                        errorMessage = result.exceptionOrNull()?.message ?: "Failed to reschedule pickup."
                    )
                }
            }
        }
    }

    fun openCancelDialog(request: CollectionRequestItem) {
        _uiState.update {
            it.copy(
                isCancelDialogOpen = true,
                cancelTargetRequest = request,
                cancelReason = it.cancelReasonOptions.first()
            )
        }
    }

    fun setCancelReason(reason: String) {
        _uiState.update { it.copy(cancelReason = reason) }
    }

    fun closeCancelDialog() {
        _uiState.update {
            it.copy(
                isCancelDialogOpen = false,
                cancelTargetRequest = null
            )
        }
    }

    fun submitCancel() {
        val target = _uiState.value.cancelTargetRequest ?: return
        val reason = _uiState.value.cancelReason

        viewModelScope.launch {
            _uiState.update { it.copy(isSubmittingAction = true, errorMessage = null) }
            val result = collectionRepository.cancelPickup(
                requestId = target.id,
                reason = reason
            )

            if (result.isSuccess) {
                val updatedItem = result.getOrNull()
                _uiState.update { state ->
                    val updatedAll = state.allRequests.map {
                        if (it.id == target.id && updatedItem != null) updatedItem else it
                    }
                    state.copy(
                        isSubmittingAction = false,
                        isCancelDialogOpen = false,
                        cancelTargetRequest = null,
                        allRequests = updatedAll,
                        filteredRequests = applyFilter(updatedAll, state.selectedFilter),
                        successNotification = "Pickup request #${target.id} has been cancelled."
                    )
                }
            } else {
                _uiState.update {
                    it.copy(
                        isSubmittingAction = false,
                        errorMessage = result.exceptionOrNull()?.message ?: "Failed to cancel pickup."
                    )
                }
            }
        }
    }

    fun clearNotification() {
        _uiState.update { it.copy(successNotification = null, errorMessage = null) }
    }

    private fun applyFilter(list: List<CollectionRequestItem>, filter: ScheduleFilter): List<CollectionRequestItem> {
        return when (filter) {
            ScheduleFilter.UPCOMING -> list.filter { CollectionStatusHelper.isUpcoming(it.status) }
            ScheduleFilter.PAST -> list.filter { CollectionStatusHelper.isPast(it.status) }
            ScheduleFilter.CANCELLED -> list.filter { CollectionStatusHelper.isCancelled(it.status) }
            ScheduleFilter.ALL -> list
        }
    }

    private fun generateNext7Days(): List<String> {
        val format = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val calendar = Calendar.getInstance()
        val dates = mutableListOf<String>()
        // Start from tomorrow
        for (i in 1..7) {
            calendar.add(Calendar.DAY_OF_YEAR, 1)
            dates.add(format.format(calendar.time))
        }
        return dates
    }
}

class PickupScheduleViewModelFactory(
    private val initialRequestId: String? = null,
    private val collectionRepository: CollectionRepository
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(PickupScheduleViewModel::class.java)) {
            return PickupScheduleViewModel(initialRequestId, collectionRepository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}

