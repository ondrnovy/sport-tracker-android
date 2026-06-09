package com.ondrnovy.sporttracker.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.ondrnovy.sporttracker.data.local.entity.PerformanceEntity

@Database(
    entities = [PerformanceEntity::class],
    version = 1,
    exportSchema = false,
)
abstract class SportTrackerDatabase : RoomDatabase() {
    abstract fun performanceDao(): PerformanceDao
}
