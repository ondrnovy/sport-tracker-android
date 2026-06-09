package com.ondrnovy.sporttracker.data.local

import com.ondrnovy.sporttracker.domain.model.Performance
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class RoomPerformanceDataSource @Inject constructor(
    private val dao: PerformanceDao,
) : LocalPerformanceDataSource {

    override fun observeAll(): Flow<List<Performance>> =
        dao.observeAll().map { entities -> entities.map { it.toDomain() } }

    override suspend fun add(performance: Performance) =
        dao.upsert(performance.toEntity())

    override suspend fun delete(id: String) =
        dao.deleteById(id)
}
