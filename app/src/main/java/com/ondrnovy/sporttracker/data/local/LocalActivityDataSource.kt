package com.ondrnovy.sporttracker.data.local

import com.ondrnovy.sporttracker.domain.model.Activity
import kotlinx.coroutines.flow.Flow

/** Local (on-device) persistence backed by Room. */
interface LocalActivityDataSource {
    fun observeAll(): Flow<List<Activity>>
    suspend fun add(activity: Activity)
    suspend fun delete(id: String)
}
