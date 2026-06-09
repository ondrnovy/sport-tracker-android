package com.ondrnovy.sporttracker.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.ondrnovy.sporttracker.data.local.entity.PerformanceEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface PerformanceDao {

    @Query("SELECT * FROM performances ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<PerformanceEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: PerformanceEntity)

    @Query("DELETE FROM performances WHERE id = :id")
    suspend fun deleteById(id: String)
}
