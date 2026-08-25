package com.example.data.repository

import com.example.data.model.Role
import com.example.data.model.User
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

class MockAuthRepository : AuthRepository {
    private val currentUser = MutableStateFlow<User?>(null)

    override fun getCurrentUser(): Flow<User?> = currentUser

    override suspend fun login(email: String, role: String): Result<User> {
        val parsedRole = try {
            Role.valueOf(role.uppercase())
        } catch (e: Exception) {
            Role.CITIZEN
        }
        val user = User(
            id = "user_${System.currentTimeMillis()}",
            name = "Demo User",
            email = email,
            role = parsedRole,
            credits = if (parsedRole == Role.CITIZEN) 1240 else 0,
            impactScore = if (parsedRole == Role.CITIZEN) 76 else 0
        )
        currentUser.value = user
        return Result.success(user)
    }

    override suspend fun logout() {
        currentUser.value = null
    }
}
