package org.civicloop.app.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface CollectionPointDao {
    @Query("SELECT * FROM collection_points ORDER BY distanceKm ASC LIMIT :limit")
    fun getNearbyCollectionPoints(limit: Int = 3): Flow<List<CollectionPointEntity>>

    @Query("SELECT * FROM collection_points ORDER BY distanceKm ASC")
    fun getAllCollectionPoints(): Flow<List<CollectionPointEntity>>

    @Query("SELECT COUNT(*) FROM collection_points")
    suspend fun getCollectionPointsCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCollectionPoints(points: List<CollectionPointEntity>)
}
