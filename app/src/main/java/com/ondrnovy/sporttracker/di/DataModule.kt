package com.ondrnovy.sporttracker.di

import com.ondrnovy.sporttracker.data.local.LocalPerformanceDataSource
import com.ondrnovy.sporttracker.data.local.RoomPerformanceDataSource
import com.ondrnovy.sporttracker.data.remote.FirestorePerformanceDataSource
import com.ondrnovy.sporttracker.data.remote.RemotePerformanceDataSource
import com.ondrnovy.sporttracker.data.repository.PerformanceRepositoryImpl
import com.ondrnovy.sporttracker.domain.repository.PerformanceRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class DataModule {

    @Binds
    @Singleton
    abstract fun bindLocalDataSource(
        impl: RoomPerformanceDataSource,
    ): LocalPerformanceDataSource

    @Binds
    @Singleton
    abstract fun bindRemoteDataSource(
        impl: FirestorePerformanceDataSource,
    ): RemotePerformanceDataSource

    @Binds
    @Singleton
    abstract fun bindPerformanceRepository(
        impl: PerformanceRepositoryImpl,
    ): PerformanceRepository
}
