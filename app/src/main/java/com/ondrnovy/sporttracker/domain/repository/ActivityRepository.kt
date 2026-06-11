package com.ondrnovy.sporttracker.domain.repository

import com.ondrnovy.sporttracker.domain.model.Activity
import com.ondrnovy.sporttracker.domain.model.StorageFilter
import kotlinx.coroutines.flow.Flow

/**
 * Single entry point to activity data. It hides the fact that records live in two
 * very different stores (Room and Firestore) and exposes one merged, observable feed.
 */
interface ActivityRepository {

    /** Whether the remote backend is configured and usable on this build. */
    fun isRemoteAvailable(): Boolean

    /** Emits the current activities for [filter] and every change afterwards. */
    fun observeActivities(filter: StorageFilter): Flow<List<Activity>>

    /** Persists [activity] into the store described by its [Activity.storageType]. */
    suspend fun addActivity(activity: Activity): Result<Unit>

    /** Removes [activity] from whichever store it belongs to. */
    suspend fun deleteActivity(activity: Activity): Result<Unit>
}
