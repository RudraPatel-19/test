package org.civicloop.app.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ActivityDao {
    @Query("SELECT * FROM activities WHERE userId = :userId ORDER BY timestamp DESC LIMIT :limit")
    fun getRecentActivitiesForUser(userId: String, limit: Int = 4): Flow<List<CivicActivityEntity>>

    @Query("SELECT * FROM activities WHERE userId = :userId ORDER BY timestamp DESC")
    fun getAllActivitiesForUser(userId: String): Flow<List<CivicActivityEntity>>

    @Query("SELECT COUNT(*) FROM activities WHERE userId = :userId AND type = 'REPORT_SUBMITTED'")
    fun getReportCountForUser(userId: String): Flow<Int>

    @Query("SELECT COUNT(*) FROM activities WHERE userId = :userId AND type = 'REPORT_RESOLVED'")
    fun getResolvedCountForUser(userId: String): Flow<Int>

    @Query("SELECT COUNT(*) FROM activities WHERE userId = :userId AND type = 'WASTE_CLASSIFIED'")
    fun getClassifiedCountForUser(userId: String): Flow<Int>

    @Query("SELECT COALESCE(SUM(pointsEarned), 0) FROM activities WHERE userId = :userId")
    fun getTotalPointsForUser(userId: String): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertActivity(activity: CivicActivityEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertActivities(activities: List<CivicActivityEntity>)

    @Query("DELETE FROM activities WHERE userId = :userId")
    suspend fun clearActivitiesForUser(userId: String)
}
