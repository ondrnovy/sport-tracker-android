package com.ondrnovy.sporttracker.domain.repository

import com.ondrnovy.sporttracker.domain.model.Performance
import com.ondrnovy.sporttracker.domain.model.StorageFilter
import kotlinx.coroutines.flow.Flow

/**
 * Single entry point to performance data. It hides the fact that records live in two
 * very different stores (Room and Firestore) and exposes one merged, observable feed.
 */
interface PerformanceRepository {

    /** Whether the remote backend is configured and usable on this build. */
    fun isRemoteAvailable(): Boolean

    /** Emits the current performances for [filter] and every change afterwards. */
    fun observePerformances(filter: StorageFilter): Flow<List<Performance>>

    /** Persists [performance] into the store described by its [Performance.storageType]. */
    suspend fun addPerformance(performance: Performance): Result<Unit>

    /** Removes [performance] from whichever store it belongs to. */
    suspend fun deletePerformance(performance: Performance): Result<Unit>
}
