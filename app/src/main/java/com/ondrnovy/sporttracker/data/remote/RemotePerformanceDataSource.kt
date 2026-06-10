package com.ondrnovy.sporttracker.data.remote

import com.ondrnovy.sporttracker.domain.model.Performance
import kotlinx.coroutines.flow.Flow

/** Remote (cloud) persistence backed by Cloud Firestore. */
interface RemotePerformanceDataSource {

    /** Whether a Firebase configuration is present and the backend can be used. */
    val isConfigured: Boolean

    fun observeAll(): Flow<List<Performance>>
    suspend fun add(performance: Performance)
    suspend fun delete(id: String)
}

/** Thrown when a remote operation is attempted without a Firebase configuration. */
class RemoteNotConfiguredException : Exception(
    "Remote backend is not configured. Add app/google-services.json to enable it.",
)
