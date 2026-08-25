package com.example.data.model

data class Report(
    val id: String = "",
    val citizenId: String = "",
    val citizenName: String = "Citizen",
    val imageUrl: String = "",
    val description: String = "",
    val address: String = "MG Road, Near Central Plaza",
    val ward: String = "Ward 04",
    val latitude: Double = 12.9716,
    val longitude: Double = 77.5946,
    val timestamp: Long = System.currentTimeMillis(),
    val category: WasteCategory = WasteCategory.RECYCLABLE,
    val aiConfidence: Float = 0.94f,
    val status: ReportStatus = ReportStatus.TICKET_CREATED,
    val priority: Priority = Priority.NORMAL,
    val isHotspot: Boolean = false,
    val duplicateOfId: String? = null,
    val ticketId: String? = null
)

enum class WasteCategory(val displayName: String, val ecoColorHex: Long) {
    ORGANIC("Organic Waste", 0xFF2D6A4F),
    RECYCLABLE("Recyclable Material", 0xFF1B4332),
    E_WASTE("Electronic Waste", 0xFFD97706),
    MIXED("Mixed Municipal Waste", 0xFF4B5563),
    HAZARDOUS("Hazardous / Chemical", 0xFFDC2626),
    OTHER("Other Waste", 0xFF6B7280)
}

enum class ReportStatus(val label: String) {
    REPORTED("Reported"),
    TICKET_CREATED("Ticket Created"),
    ASSIGNED("Worker Assigned"),
    IN_PROGRESS("In Progress"),
    CLEANED_PENDING_CONFIRMATION("Cleaned - Review"),
    RESOLVED("Verified & Closed"),
    DISMISSED("Dismissed")
}

enum class Priority(val label: String) {
    LOW("Low"),
    NORMAL("Normal"),
    HIGH("High"),
    CRITICAL("Critical")
}
