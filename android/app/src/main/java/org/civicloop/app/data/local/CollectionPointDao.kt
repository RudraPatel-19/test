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

    @Query("SELECT * FROM collection_points WHERE id = :id LIMIT 1")
    fun getCollectionPointById(id: String): Flow<CollectionPointEntity?>

    @Query("SELECT * FROM collection_points WHERE id = :id LIMIT 1")
    suspend fun getCollectionPointByIdDirect(id: String): CollectionPointEntity?

    @Query("SELECT * FROM collection_points WHERE name LIKE '%' || :query || '%' OR address LIKE '%' || :query || '%' OR type LIKE '%' || :query || '%' OR acceptedWaste LIKE '%' || :query || '%' ORDER BY distanceKm ASC")
    fun searchCollectionPoints(query: String): Flow<List<CollectionPointEntity>>

    @Query("SELECT COUNT(*) FROM collection_points")
    suspend fun getCollectionPointsCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCollectionPoints(points: List<CollectionPointEntity>)

    @Query("DELETE FROM collection_points")
    suspend fun clearAll()
}
