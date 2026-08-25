package com.example.di

import com.example.data.repository.*
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    private val sharedCivicRepository = MockCivicRepository()

    @Provides
    @Singleton
    fun provideCivicRepository(): CivicRepository {
        return sharedCivicRepository
    }

    @Provides
    @Singleton
    fun provideAuthRepository(): AuthRepository {
        return MockAuthRepository()
    }

    @Provides
    @Singleton
    fun provideReportRepository(): ReportRepository {
        return MockReportRepository()
    }

    @Provides
    @Singleton
    fun provideTicketRepository(): TicketRepository {
        return MockTicketRepository()
    }

    @Provides
    @Singleton
    fun provideLeaderboardRepository(): LeaderboardRepository {
        return FirestoreLeaderboardRepository()
    }
}
