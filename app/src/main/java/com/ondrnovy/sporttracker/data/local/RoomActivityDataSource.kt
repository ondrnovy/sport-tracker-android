package com.ondrnovy.sporttracker.data.local

import com.ondrnovy.sporttracker.domain.model.Activity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class RoomActivityDataSource @Inject constructor(
    private val dao: ActivityDao,
) : LocalActivityDataSource {

    override fun observeAll(): Flow<List<Activity>> =
        dao.observeAll().map { entities -> entities.map { it.toDomain() } }

    override suspend fun add(activity: Activity) =
        dao.upsert(activity.toEntity())

    override suspend fun delete(id: String) =
        dao.deleteById(id)
}
