package org.civicloop.app

import android.app.Application
import okhttp3.OkHttpClient
import org.civicloop.app.data.collection.CollectionApi
import org.civicloop.app.data.collection.CollectionRepository
import org.civicloop.app.data.collection.CollectionRepositoryImpl
import org.civicloop.app.data.explore.ExploreApi
import org.civicloop.app.data.explore.ExploreRepository
import org.civicloop.app.data.explore.LocalExploreRepository
import org.civicloop.app.data.local.CivicLoopDatabase
import org.civicloop.app.data.local.SessionManager
import org.civicloop.app.data.report.ReportApi
import org.civicloop.app.data.report.ReportRepository
import org.civicloop.app.data.report.ReportRepositoryImpl
import org.civicloop.app.data.repository.AuthRepository
import org.civicloop.app.data.repository.HomeRepository
import org.civicloop.app.data.repository.LocalAuthRepository
import org.civicloop.app.data.repository.LocalHomeRepository
import org.civicloop.app.data.waste.WasteApi
import org.civicloop.app.data.waste.WasteRepository
import org.civicloop.app.data.waste.WasteRepositoryImpl
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

class CivicLoopApplication : Application() {

    val database by lazy { CivicLoopDatabase.getInstance(this) }
    val sessionManager by lazy { SessionManager(this) }

    private val okHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .build()
    }

    private val retrofit by lazy {
        Retrofit.Builder()
            .baseUrl("https://localhost:3000/")
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    val wasteApi: WasteApi by lazy {
        retrofit.create(WasteApi::class.java)
    }

    val reportApi: ReportApi by lazy {
        retrofit.create(ReportApi::class.java)
    }

    val exploreApi: ExploreApi by lazy {
        retrofit.create(ExploreApi::class.java)
    }

    val authRepository: AuthRepository by lazy {
        LocalAuthRepository(database.userDao(), sessionManager)
    }

    val homeRepository: HomeRepository by lazy {
        LocalHomeRepository(database.activityDao(), database.collectionPointDao())
    }

    val wasteRepository: WasteRepository by lazy {
        WasteRepositoryImpl(
            wasteApi = wasteApi,
            localWasteDao = database.localWasteDao(),
            activityDao = database.activityDao(),
            sessionManager = sessionManager
        )
    }

    val reportRepository: ReportRepository by lazy {
        ReportRepositoryImpl(
            reportApi = reportApi,
            localReportDao = database.localReportDao(),
            activityDao = database.activityDao(),
            sessionManager = sessionManager
        )
    }

    val exploreRepository: ExploreRepository by lazy {
        LocalExploreRepository(
            exploreApi = exploreApi,
            collectionPointDao = database.collectionPointDao(),
            localReportDao = database.localReportDao()
        )
    }

    val collectionApi: CollectionApi by lazy {
        retrofit.create(CollectionApi::class.java)
    }

    val collectionRepository: CollectionRepository by lazy {
        CollectionRepositoryImpl(
            collectionApi = collectionApi,
            exploreRepository = exploreRepository,
            activityDao = database.activityDao(),
            sessionManager = sessionManager
        )
    }

    override fun onCreate() {
        super.onCreate()
    }
}

