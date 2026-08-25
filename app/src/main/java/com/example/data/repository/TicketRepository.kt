package com.example.data.repository

import com.example.data.model.Ticket
import com.example.data.model.TicketStatus
import kotlinx.coroutines.flow.Flow

interface TicketRepository {
    fun getTicketsForWorker(workerId: String): Flow<List<Ticket>>
    fun getAllTickets(): Flow<List<Ticket>>
    suspend fun updateTicketStatus(ticketId: String, status: TicketStatus): Result<Unit>
}
