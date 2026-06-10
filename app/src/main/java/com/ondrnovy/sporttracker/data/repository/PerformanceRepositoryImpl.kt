package com.ondrnovy.sporttracker.data.repository

import com.ondrnovy.sporttracker.data.local.LocalPerformanceDataSource
import com.ondrnovy.sporttracker.data.remote.RemotePerformanceDataSource
import com.ondrnovy.sporttracker.domain.model.Performance
import com.ondrnovy.sporttracker.domain.model.StorageFilter
import com.ondrnovy.sporttracker.domain.model.StorageType
import com.ondrnovy.sporttracker.domain.repository.PerformanceRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import javax.inject.Inject

class PerformanceRepositoryImpl @Inject constructor(
    private val local: LocalPerformanceDataSource,
    private val remote: RemotePerformanceDataSource,
) : PerformanceRepository {

    override fun isRemoteAvailable(): Boolean = remote.isConfigured

    override fun observePerformances(filter: StorageFilter): Flow<List<Performance>> =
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

    override suspend fun addPerformance(performance: Performance): Result<Unit> = runCatching {
        when (performance.storageType) {
            StorageType.LOCAL -> local.add(performance)
            StorageType.REMOTE -> remote.add(performance)
        }
    }

    override suspend fun deletePerformance(performance: Performance): Result<Unit> = runCatching {
        when (performance.storageType) {
            StorageType.LOCAL -> local.delete(performance.id)
            StorageType.REMOTE -> remote.delete(performance.id)
        }
    }
}
