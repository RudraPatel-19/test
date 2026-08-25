package com.example.data.repository

import com.example.data.model.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

interface CivicRepository {
    val currentUser: StateFlow<User?>
    val reports: StateFlow<List<Report>>
    val tickets: StateFlow<List<Ticket>>
    val workers: StateFlow<List<SanitationWorker>>
    val rewards: StateFlow<List<Reward>>
    val redemptions: StateFlow<List<Redemption>>
    val transactions: StateFlow<List<CreditTransaction>>
    val notifications: StateFlow<List<CivicNotification>>

    suspend fun login(role: Role, email: String = ""): Result<User>
    suspend fun switchRole(role: Role)
    suspend fun logout()

    suspend fun submitReport(
        description: String,
        address: String,
        ward: String,
        latitude: Double,
        longitude: Double,
        category: WasteCategory,
        aiConfidence: Float,
        imageUrl: String
    ): Result<Report>

    suspend fun updateTicketStatus(ticketId: String, status: TicketStatus): Result<Ticket>
    suspend fun submitCleanupEvidence(ticketId: String, afterPhoto: String): Result<Ticket>
    suspend fun confirmCitizenCleanup(ticketId: String): Result<Ticket>

    suspend fun redeemReward(rewardId: String): Result<Redemption>
    
    suspend fun adminReassignWorker(ticketId: String, workerId: String): Result<Unit>
    suspend fun adminOverrideStatus(ticketId: String, status: TicketStatus): Result<Unit>
    suspend fun adminAddReward(reward: Reward): Result<Unit>
    suspend fun adminUpdateReward(reward: Reward): Result<Unit>
    suspend fun adminDeleteReward(rewardId: String): Result<Unit>
}
