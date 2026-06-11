package com.ondrnovy.sporttracker.di

import android.content.Context
import androidx.room.Room
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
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

    // v2 adds the user-chosen activity date; existing rows back-fill it from createdAt.
    private val MIGRATION_1_2 = object : Migration(1, 2) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL("ALTER TABLE activities ADD COLUMN date INTEGER NOT NULL DEFAULT 0")
            db.execSQL("UPDATE activities SET date = createdAt")
        }
    }

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): SportTrackerDatabase =
        Room.databaseBuilder(
            context,
            SportTrackerDatabase::class.java,
            "sport_tracker.db",
        )
            .addMigrations(MIGRATION_1_2)
            .build()

    @Provides
    fun provideActivityDao(database: SportTrackerDatabase): ActivityDao =
        database.activityDao()
}
