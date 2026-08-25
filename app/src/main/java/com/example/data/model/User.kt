package com.example.data.model

data class User(
    val id: String = "",
    val name: String = "",
    val email: String = "",
    val phone: String = "",
    val role: Role = Role.CITIZEN,
    val city: String = "Metro City",
    val ward: String = "Ward 04 - Central",
    val photoUrl: String = "",
    val credits: Int = 1240,
    val impactScore: Int = 76,
    val civicStreakDays: Int = 7,
    val badges: List<String> = listOf("First Reporter", "Waste Warrior", "Recycling Champion"),
    val createdAt: Long = System.currentTimeMillis()
)

enum class Role {
    CITIZEN,
    WORKER,
    ADMIN
}
