package org.civicloop.app.data.waste

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow
import org.civicloop.app.data.waste.models.LocalWasteClassificationEntity

@Dao
interface LocalWasteDao {

    @Query("SELECT * FROM waste_classifications ORDER BY createdAt DESC LIMIT :limit")
    fun getRecentClassifications(limit: Int = 5): Flow<List<LocalWasteClassificationEntity>>

    @Query("SELECT * FROM waste_classifications ORDER BY createdAt DESC")
    fun getAllClassifications(): Flow<List<LocalWasteClassificationEntity>>

    @Query("SELECT * FROM waste_classifications WHERE id = :id LIMIT 1")
    suspend fun getClassificationById(id: String): LocalWasteClassificationEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertClassification(classification: LocalWasteClassificationEntity)

    @Query("DELETE FROM waste_classifications WHERE id = :id")
    suspend fun deleteClassificationById(id: String)

    @Query("DELETE FROM waste_classifications")
    suspend fun clearAll()
}
