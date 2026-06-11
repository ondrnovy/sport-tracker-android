package com.ondrnovy.sporttracker.data.repository

import com.ondrnovy.sporttracker.data.local.LocalActivityDataSource
import com.ondrnovy.sporttracker.data.remote.RemoteActivityDataSource
import com.ondrnovy.sporttracker.domain.model.Activity
import com.ondrnovy.sporttracker.domain.model.StorageFilter
import com.ondrnovy.sporttracker.domain.model.StorageType
import com.ondrnovy.sporttracker.domain.repository.ActivityRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import javax.inject.Inject

class ActivityRepositoryImpl @Inject constructor(
    private val local: LocalActivityDataSource,
    private val remote: RemoteActivityDataSource,
) : ActivityRepository {

    override fun isRemoteAvailable(): Boolean = remote.isConfigured

    override fun observeActivities(filter: StorageFilter): Flow<List<Activity>> =
        when (filter) {
            StorageFilter.LOCAL -> local.observeAll()
            StorageFilter.REMOTE -> remote.observeAll()
            StorageFilter.ALL -> combine(
                local.observeAll(),
                remote.observeAll(),
            ) { localItems, remoteItems ->
                (localItems + remoteItems).sortedByDescending { it.createdAt }
            }
        }

    override suspend fun addActivity(activity: Activity): Result<Unit> = runCatching {
        when (activity.storageType) {
            StorageType.LOCAL -> local.add(activity)
            StorageType.REMOTE -> remote.add(activity)
        }
    }

    override suspend fun deleteActivity(activity: Activity): Result<Unit> = runCatching {
        when (activity.storageType) {
            StorageType.LOCAL -> local.delete(activity.id)
            StorageType.REMOTE -> remote.delete(activity.id)
        }
    }
}
