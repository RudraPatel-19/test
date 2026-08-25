package com.example.data.repository

import com.example.data.model.User
import kotlinx.coroutines.flow.Flow

interface AuthRepository {
    fun getCurrentUser(): Flow<User?>
    suspend fun login(email: String, role: String): Result<User>
    suspend fun logout()
}
