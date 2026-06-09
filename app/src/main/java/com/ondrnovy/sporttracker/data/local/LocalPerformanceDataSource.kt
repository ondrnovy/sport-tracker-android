package com.ondrnovy.sporttracker.data.local

import com.ondrnovy.sporttracker.domain.model.Performance
import kotlinx.coroutines.flow.Flow

/** Local (on-device) persistence backed by Room. */
interface LocalPerformanceDataSource {
    fun observeAll(): Flow<List<Performance>>
    suspend fun add(performance: Performance)
    suspend fun delete(id: String)
}
