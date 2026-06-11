package com.ondrnovy.sporttracker.di

import com.ondrnovy.sporttracker.data.local.LocalActivityDataSource
import com.ondrnovy.sporttracker.data.local.RoomActivityDataSource
import com.ondrnovy.sporttracker.data.remote.FirestoreActivityDataSource
import com.ondrnovy.sporttracker.data.remote.RemoteActivityDataSource
import com.ondrnovy.sporttracker.data.repository.ActivityRepositoryImpl
import com.ondrnovy.sporttracker.domain.repository.ActivityRepository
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
        impl: RoomActivityDataSource,
    ): LocalActivityDataSource

    @Binds
    @Singleton
    abstract fun bindRemoteDataSource(
        impl: FirestoreActivityDataSource,
    ): RemoteActivityDataSource

    @Binds
    @Singleton
    abstract fun bindActivityRepository(
        impl: ActivityRepositoryImpl,
    ): ActivityRepository
}
