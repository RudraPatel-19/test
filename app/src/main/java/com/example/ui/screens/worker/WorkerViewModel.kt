package com.example.ui.screens.worker

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.*
import com.example.data.repository.CivicRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class WorkerViewModel @Inject constructor(
    private val civicRepository: CivicRepository
) : ViewModel() {

    val currentUser: StateFlow<User?> = civicRepository.currentUser
    val allTickets: StateFlow<List<Ticket>> = civicRepository.tickets
    val allReports: StateFlow<List<Report>> = civicRepository.reports
    val workers: StateFlow<List<SanitationWorker>> = civicRepository.workers

    val activeWorkerTicket: StateFlow<Ticket?> = allTickets.map { tickets ->
        tickets.firstOrNull { it.status != TicketStatus.VERIFIED && it.status != TicketStatus.COMPLETED }
            ?: tickets.firstOrNull()
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    private val _isSubmittingEvidence = MutableStateFlow(false)
    val isSubmittingEvidence: StateFlow<Boolean> = _isSubmittingEvidence.asStateFlow()

    private val _evidenceSuccessTicket = MutableStateFlow<Ticket?>(null)
    val evidenceSuccessTicket: StateFlow<Ticket?> = _evidenceSuccessTicket.asStateFlow()

    fun updateProgress(ticketId: String, nextStatus: TicketStatus) {
        viewModelScope.launch {
            civicRepository.updateTicketStatus(ticketId, nextStatus)
        }
    }

    fun submitCleanupEvidence(ticketId: String, onComplete: (Ticket) -> Unit) {
        viewModelScope.launch {
            _isSubmittingEvidence.value = true
            val result = civicRepository.submitCleanupEvidence(ticketId, "after_evidence_${System.currentTimeMillis()}")
            _isSubmittingEvidence.value = false
            if (result.isSuccess) {
                val ticket = result.getOrNull()!!
                _evidenceSuccessTicket.value = ticket
                onComplete(ticket)
            }
        }
    }
}
