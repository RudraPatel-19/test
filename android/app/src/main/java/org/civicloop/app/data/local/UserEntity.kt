package org.civicloop.app.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey
    val id: String,
    val name: String,
    val identifier: String, // email or normalized phone number
    val passwordHash: String,
    val salt: String,
    val role: String = "CITIZEN",
    val createdAt: Long = System.currentTimeMillis()
)
