package com.example.ui.screens.admin

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.*
import com.example.data.repository.CivicRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class CityKpiStats(
    val totalReports: Int = 0,
    val openTickets: Int = 0,
    val inProgressTickets: Int = 0,
    val resolvedCleanups: Int = 0,
    val activeWorkersCount: Int = 0,
    val cleanlinessScore: Int = 89
)

@HiltViewModel
class AdminViewModel @Inject constructor(
    private val civicRepository: CivicRepository
) : ViewModel() {

    val currentUser: StateFlow<User?> = civicRepository.currentUser
    val allReports: StateFlow<List<Report>> = civicRepository.reports
    val allTickets: StateFlow<List<Ticket>> = civicRepository.tickets
    val allWorkers: StateFlow<List<SanitationWorker>> = civicRepository.workers
    val allRewards: StateFlow<List<Reward>> = civicRepository.rewards
    val allRedemptions: StateFlow<List<Redemption>> = civicRepository.redemptions

    val kpiStats: StateFlow<CityKpiStats> = combine(
        allReports, allTickets, allWorkers
    ) { reports, tickets, workers ->
        val total = reports.size
        val open = tickets.count { it.status == TicketStatus.UNASSIGNED || it.status == TicketStatus.ASSIGNED }
        val inProgress = tickets.count { it.status == TicketStatus.EN_ROUTE || it.status == TicketStatus.ARRIVED || it.status == TicketStatus.IN_PROGRESS }
        val resolved = tickets.count { it.status == TicketStatus.COMPLETED || it.status == TicketStatus.VERIFIED }
        val activeWorkers = workers.count { it.isAvailable }
        val score = if (total > 0) ((resolved.toDouble() / total) * 100).toInt().coerceIn(70, 98) else 89

        CityKpiStats(
            totalReports = total,
            openTickets = open,
            inProgressTickets = inProgress,
            resolvedCleanups = resolved,
            activeWorkersCount = activeWorkers,
            cleanlinessScore = score
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), CityKpiStats())

    fun reassignWorker(ticketId: String, workerId: String) {
        viewModelScope.launch {
            civicRepository.adminReassignWorker(ticketId, workerId)
        }
    }

    fun overrideTicketStatus(ticketId: String, status: TicketStatus) {
        viewModelScope.launch {
            civicRepository.adminOverrideStatus(ticketId, status)
        }
    }

    fun addReward(title: String, description: String, partner: String, cost: Int, category: String) {
        viewModelScope.launch {
            val reward = Reward(
                id = "rew_${System.currentTimeMillis()}",
                title = title,
                description = description,
                partner = partner,
                creditsCost = cost,
                category = category
            )
            civicRepository.adminAddReward(reward)
        }
    }

    fun updateReward(reward: Reward) {
        viewModelScope.launch {
            civicRepository.adminUpdateReward(reward)
        }
    }

    fun deleteReward(rewardId: String) {
        viewModelScope.launch {
            civicRepository.adminDeleteReward(rewardId)
        }
    }
}
