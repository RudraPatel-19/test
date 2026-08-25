package org.civicloop.app.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import org.civicloop.app.data.report.LocalReportDao
import org.civicloop.app.data.report.LocalReportEntity
import org.civicloop.app.data.waste.LocalWasteDao
import org.civicloop.app.data.waste.models.LocalWasteClassificationEntity

@Database(
    entities = [
        UserEntity::class,
        CivicActivityEntity::class,
        CollectionPointEntity::class,
        LocalWasteClassificationEntity::class,
        LocalReportEntity::class
    ],
    version = 4,
    exportSchema = false
)
abstract class CivicLoopDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun activityDao(): ActivityDao
    abstract fun collectionPointDao(): CollectionPointDao
    abstract fun localWasteDao(): LocalWasteDao
    abstract fun localReportDao(): LocalReportDao

    companion object {
        @Volatile
        private var INSTANCE: CivicLoopDatabase? = null

        fun getInstance(context: Context): CivicLoopDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    CivicLoopDatabase::class.java,
                    "civicloop_local.db"
                ).fallbackToDestructiveMigration().build()
                INSTANCE = instance
                instance
            }
        }
    }
}

