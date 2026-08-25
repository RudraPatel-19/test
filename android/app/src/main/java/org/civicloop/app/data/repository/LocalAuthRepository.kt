package org.civicloop.app.data.repository

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import org.civicloop.app.data.local.SessionManager
import org.civicloop.app.data.local.UserDao
import org.civicloop.app.data.local.UserEntity
import org.civicloop.app.data.local.UserSession
import org.civicloop.app.data.security.PasswordHasher
import java.util.UUID

class LocalAuthRepository(
    private val userDao: UserDao,
    private val sessionManager: SessionManager
) : AuthRepository {

    override val session: Flow<UserSession> = sessionManager.userSession
    override val isOnboardingCompleted: Flow<Boolean> = sessionManager.isOnboardingCompleted

    override suspend fun signIn(identifier: String, password: String): AuthResult<UserEntity> =
        withContext(Dispatchers.IO) {
            try {
                val cleanIdentifier = identifier.trim()
                val user = userDao.findByIdentifier(cleanIdentifier)
                    ?: return@withContext AuthResult.Error("Account not found. Please create an account first.")

                val isValidPassword = PasswordHasher.verifyPassword(
                    password = password,
                    salt = user.salt,
                    expectedHash = user.passwordHash
                )

                if (!isValidPassword) {
                    return@withContext AuthResult.Error("Incorrect password. Please try again.")
                }

                sessionManager.saveSession(user)
                AuthResult.Success(user)
            } catch (e: Exception) {
                AuthResult.Error("Authentication failed: ${e.localizedMessage ?: "Unknown error"}")
            }
        }

    override suspend fun createAccount(
        name: String,
        identifier: String,
        password: String
    ): AuthResult<UserEntity> = withContext(Dispatchers.IO) {
        try {
            val cleanIdentifier = identifier.trim()
            val existing = userDao.findByIdentifier(cleanIdentifier)
            if (existing != null) {
                return@withContext AuthResult.Error("An account with this email or mobile number already exists.")
            }

            val salt = PasswordHasher.generateSalt()
            val passwordHash = PasswordHasher.hashPassword(password, salt)
            val newUser = UserEntity(
                id = UUID.randomUUID().toString(),
                name = name.trim(),
                identifier = cleanIdentifier,
                passwordHash = passwordHash,
                salt = salt,
                role = "CITIZEN"
            )

            userDao.insertUser(newUser)
            sessionManager.saveSession(newUser)
            AuthResult.Success(newUser)
        } catch (e: Exception) {
            AuthResult.Error("Account creation failed: ${e.localizedMessage ?: "Unknown error"}")
        }
    }

    override suspend fun resetPasswordLocal(
        identifier: String,
        newPassword: String
    ): AuthResult<Unit> = withContext(Dispatchers.IO) {
        try {
            val cleanIdentifier = identifier.trim()
            val user = userDao.findByIdentifier(cleanIdentifier)
                ?: return@withContext AuthResult.Error("Account not found for verification.")

            val newSalt = PasswordHasher.generateSalt()
            val newHash = PasswordHasher.hashPassword(newPassword, newSalt)
            userDao.updatePassword(user.id, newHash, newSalt)
            AuthResult.Success(Unit)
        } catch (e: Exception) {
            AuthResult.Error("Password reset failed: ${e.localizedMessage ?: "Unknown error"}")
        }
    }

    override suspend fun setOnboardingCompleted() {
        sessionManager.setOnboardingCompleted(true)
    }

    override suspend fun signOut() {
        sessionManager.clearSession()
    }
}
