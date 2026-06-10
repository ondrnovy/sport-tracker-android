package com.ondrnovy.sporttracker.di

import android.content.Context
import androidx.room.Room
import com.ondrnovy.sporttracker.data.local.PerformanceDao
import com.ondrnovy.sporttracker.data.local.SportTrackerDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): SportTrackerDatabase =
        Room.databaseBuilder(
            context,
            SportTrackerDatabase::class.java,
            "sport_tracker.db",
        ).build()

    @Provides
    fun providePerformanceDao(database: SportTrackerDatabase): PerformanceDao =
        database.performanceDao()
}
