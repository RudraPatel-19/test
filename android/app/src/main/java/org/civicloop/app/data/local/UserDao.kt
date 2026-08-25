package org.civicloop.app.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface UserDao {
    @Query("SELECT * FROM users WHERE LOWER(identifier) = LOWER(:identifier) LIMIT 1")
    suspend fun findByIdentifier(identifier: String): UserEntity?

    @Query("SELECT * FROM users WHERE id = :id LIMIT 1")
    suspend fun findById(id: String): UserEntity?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertUser(user: UserEntity): Long

    @Query("UPDATE users SET passwordHash = :newPasswordHash, salt = :newSalt WHERE id = :userId")
    suspend fun updatePassword(userId: String, newPasswordHash: String, newSalt: String)

    @Query("SELECT COUNT(*) FROM users")
    suspend fun getUserCount(): Int
}
