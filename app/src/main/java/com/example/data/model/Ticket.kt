package com.example.data.model

data class Ticket(
    val id: String = "",
    val reportId: String = "",
    val citizenId: String = "",
    val citizenName: String = "Citizen",
    val workerId: String? = null,
    val workerName: String? = null,
    val workerPhone: String? = null,
    val status: TicketStatus = TicketStatus.UNASSIGNED,
    val category: WasteCategory = WasteCategory.RECYCLABLE,
    val address: String = "",
    val ward: String = "Ward 04",
    val latitude: Double = 12.9716,
    val longitude: Double = 77.5946,
    val distanceKm: Double = 1.2,
    val priority: Priority = Priority.NORMAL,
    val beforePhoto: String = "",
    val afterPhoto: String? = null,
    val civicTrustScore: Int = 0,
    val assignedAt: Long? = null,
    val startedAt: Long? = null,
    val arrivedAt: Long? = null,
    val completedAt: Long? = null,
    val verifiedAt: Long? = null,
    val citizenConfirmed: Boolean = false
)

enum class TicketStatus(val label: String, val stepIndex: Int) {
    UNASSIGNED("Awaiting Dispatch", 0),
    ASSIGNED("Worker Assigned", 1),
    EN_ROUTE("Worker En Route", 2),
    ARRIVED("Worker Arrived", 3),
    IN_PROGRESS("Cleanup In Progress", 4),
    COMPLETED("Cleanup Completed", 5),
    VERIFIED("Verified & Closed", 6)
}
