package com.example.data.model

data class Reward(
    val id: String = "",
    val title: String = "",
    val description: String = "",
    val partner: String = "",
    val category: String = "Eco",
    val creditsCost: Int = 100,
    val imageUrl: String = "",
    val terms: String = "Valid for 30 days from redemption",
    val isAvailable: Boolean = true,
    val iconName: String = "eco"
)

data class Redemption(
    val id: String = "",
    val userId: String = "",
    val rewardId: String = "",
    val rewardTitle: String = "",
    val partner: String = "",
    val creditsCost: Int = 0,
    val redemptionCode: String = "",
    val timestamp: Long = System.currentTimeMillis(),
    val status: String = "ACTIVE"
)

data class CreditTransaction(
    val id: String = "",
    val userId: String = "",
    val amount: Int = 0,
    val isPositive: Boolean = true,
    val reason: String = "",
    val timestamp: Long = System.currentTimeMillis()
)

data class CivicNotification(
    val id: String = "",
    val userId: String = "",
    val title: String = "",
    val message: String = "",
    val timestamp: Long = System.currentTimeMillis(),
    val isRead: Boolean = false,
    val type: String = "GENERAL"
)
