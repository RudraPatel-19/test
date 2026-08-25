package com.example.data.repository

import com.example.data.model.Ticket
import com.example.data.model.TicketStatus
import com.example.data.model.WasteCategory
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

class MockTicketRepository : TicketRepository {
    private val tickets = MutableStateFlow<List<Ticket>>(listOf(
        Ticket(
            id = "t1",
            reportId = "2",
            citizenId = "user_1",
            citizenName = "Citizen",
            workerId = "worker_1",
            workerName = "Rajesh Kumar",
            status = TicketStatus.ASSIGNED,
            category = WasteCategory.ORGANIC,
            address = "8th Cross, Ward 04",
            ward = "Ward 04",
            assignedAt = System.currentTimeMillis()
        )
    ))

    override fun getTicketsForWorker(workerId: String): Flow<List<Ticket>> {
        return tickets.map { list -> list.filter { it.workerId == workerId || workerId.startsWith("user_") } }
    }

    override fun getAllTickets(): Flow<List<Ticket>> = tickets

    override suspend fun updateTicketStatus(ticketId: String, status: TicketStatus): Result<Unit> {
        val currentList = tickets.value.toMutableList()
        val index = currentList.indexOfFirst { it.id == ticketId }
        if (index != -1) {
            val updatedTicket = currentList[index].copy(status = status)
            currentList[index] = updatedTicket
            tickets.value = currentList
            return Result.success(Unit)
        }
        return Result.failure(Exception("Ticket not found"))
    }
}
