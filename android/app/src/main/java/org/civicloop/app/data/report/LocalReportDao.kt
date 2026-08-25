package org.civicloop.app.data.report

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface LocalReportDao {

    @Query("SELECT * FROM waste_reports WHERE userId = :userId ORDER BY createdAt DESC")
    fun getAllReports(userId: String): Flow<List<LocalReportEntity>>

    @Query("SELECT * FROM waste_reports WHERE syncStatus != 'SYNCED' ORDER BY createdAt DESC")
    fun getPendingReports(): Flow<List<LocalReportEntity>>

    @Query("SELECT * FROM waste_reports WHERE reportId = :reportId LIMIT 1")
    fun getReportById(reportId: String): Flow<LocalReportEntity?>

    @Query("SELECT * FROM waste_reports WHERE reportId = :reportId LIMIT 1")
    suspend fun getReportByIdDirect(reportId: String): LocalReportEntity?

    @Query("SELECT COUNT(*) FROM waste_reports WHERE syncStatus != 'SYNCED'")
    fun getPendingReportsCount(): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReport(report: LocalReportEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReports(reports: List<LocalReportEntity>)

    @Update
    suspend fun updateReport(report: LocalReportEntity)

    @Query("UPDATE waste_reports SET syncStatus = :syncStatus, retryCount = :retryCount, updatedAt = :updatedAt WHERE reportId = :reportId")
    suspend fun updateSyncStatus(reportId: String, syncStatus: String, retryCount: Int, updatedAt: Long = System.currentTimeMillis())

    @Query("DELETE FROM waste_reports WHERE reportId = :reportId")
    suspend fun deleteReport(reportId: String)

    @Query("DELETE FROM waste_reports")
    suspend fun clearAll()
}
