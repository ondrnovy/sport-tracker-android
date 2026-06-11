package com.ondrnovy.sporttracker.data.repository

import app.cash.turbine.test
import com.ondrnovy.sporttracker.data.local.LocalActivityDataSource
import com.ondrnovy.sporttracker.data.remote.RemoteActivityDataSource
import com.ondrnovy.sporttracker.domain.model.Activity
import com.ondrnovy.sporttracker.domain.model.StorageFilter
import com.ondrnovy.sporttracker.domain.model.StorageType
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test
import kotlin.time.Duration.Companion.minutes

class ActivityRepositoryImplTest {

    private val local = FakeLocalDataSource()
    private val remote = FakeRemoteDataSource()
    private val repository = ActivityRepositoryImpl(local, remote)

    @Test
    fun `ALL merges both stores sorted by newest first`() = runTest {
        local.emit(listOf(activity("l1", StorageType.LOCAL, createdAt = 100)))
        remote.emit(listOf(activity("r1", StorageType.REMOTE, createdAt = 200)))

        repository.observeActivities(StorageFilter.ALL).test {
            val merged = awaitItem()
            assertEquals(listOf("r1", "l1"), merged.map { it.id })
        }
    }

    @Test
    fun `LOCAL filter only returns local records`() = runTest {
        local.emit(listOf(activity("l1", StorageType.LOCAL)))
        remote.emit(listOf(activity("r1", StorageType.REMOTE)))

        repository.observeActivities(StorageFilter.LOCAL).test {
            assertEquals(listOf("l1"), awaitItem().map { it.id })
        }
    }

    @Test
    fun `add routes local records to the local store`() = runTest {
        val result = repository.addActivity(activity("l1", StorageType.LOCAL))

        assertEquals(true, result.isSuccess)
        assertEquals(listOf("l1"), local.current().map { it.id })
    }

    @Test
    fun `add routes remote records to the remote store`() = runTest {
        val result = repository.addActivity(activity("r1", StorageType.REMOTE))

        assertEquals(true, result.isSuccess)
        assertEquals(listOf("r1"), remote.current().map { it.id })
    }

    private fun activity(
        id: String,
        storageType: StorageType,
        createdAt: Long = 0L,
    ) = Activity(
        id = id,
        name = "name-$id",
        place = "place-$id",
        duration = 10.minutes,
        date = createdAt,
        storageType = storageType,
        createdAt = createdAt,
    )
}

private class FakeLocalDataSource : LocalActivityDataSource {
    private val items = MutableStateFlow<List<Activity>>(emptyList())
    fun emit(value: List<Activity>) {
        items.value = value
    }

    fun current(): List<Activity> = items.value
    override fun observeAll(): Flow<List<Activity>> = items
    override suspend fun add(activity: Activity) {
        items.value = items.value + activity
    }

    override suspend fun delete(id: String) {
        items.value = items.value.filterNot { it.id == id }
    }
}

private class FakeRemoteDataSource : RemoteActivityDataSource {
    private val items = MutableStateFlow<List<Activity>>(emptyList())
    override val isConfigured: Boolean = true
    fun emit(value: List<Activity>) {
        items.value = value
    }

    fun current(): List<Activity> = items.value
    override fun observeAll(): Flow<List<Activity>> = items
    override suspend fun add(activity: Activity) {
        items.value = items.value + activity
    }

    override suspend fun delete(id: String) {
        items.value = items.value.filterNot { it.id == id }
    }
}
