package com.example.data.model

data class SanitationWorker(
    val id: String = "",
    val name: String = "",
    val phone: String = "",
    val ward: String = "Ward 04",
    val latitude: Double = 12.9725,
    val longitude: Double = 77.5950,
    val isAvailable: Boolean = true,
    val rating: Double = 4.9,
    val completedTasks: Int = 142,
    val avgResponseTimeMinutes: Int = 18,
    val activeTicketId: String? = null
)
