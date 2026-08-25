package org.civicloop.app.data.repository

import kotlinx.coroutines.flow.Flow
import org.civicloop.app.data.local.UserEntity
import org.civicloop.app.data.local.UserSession

sealed class AuthResult<out T> {
    data class Success<T>(val data: T) : AuthResult<T>()
    data class Error(val message: String) : AuthResult<Nothing>()
    object Loading : AuthResult<Nothing>()
}

interface AuthRepository {
    val session: Flow<UserSession>
    val isOnboardingCompleted: Flow<Boolean>
    suspend fun signIn(identifier: String, password: String): AuthResult<UserEntity>
    suspend fun createAccount(name: String, identifier: String, password: String): AuthResult<UserEntity>
    suspend fun resetPasswordLocal(identifier: String, newPassword: String): AuthResult<Unit>
    suspend fun setOnboardingCompleted()
    suspend fun signOut()
}
