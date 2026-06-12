package com.ondrnovy.sporttracker.di

import android.content.Context
import androidx.room.Room
import com.ondrnovy.sporttracker.data.local.ActivityDao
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
        )
            // The local store is a cache of user-entered records, not a source of truth that
            // must survive schema changes, so we recreate it on any incompatible schema
            // rather than maintaining migrations across the app's pre-release iterations.
            // TODO: before a public release, replace this with real Room migrations so local
            //  data survives upgrades.
            .fallbackToDestructiveMigration()
            .build()

    @Provides
    fun provideActivityDao(database: SportTrackerDatabase): ActivityDao =
        database.activityDao()
}
