package com.ondrnovy.sporttracker.data.repository

import app.cash.turbine.test
import com.ondrnovy.sporttracker.data.local.LocalPerformanceDataSource
import com.ondrnovy.sporttracker.data.remote.RemotePerformanceDataSource
import com.ondrnovy.sporttracker.domain.model.Performance
import com.ondrnovy.sporttracker.domain.model.StorageFilter
import com.ondrnovy.sporttracker.domain.model.StorageType
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test
import kotlin.time.Duration.Companion.minutes

class PerformanceRepositoryImplTest {

    private val local = FakeLocalDataSource()
    private val remote = FakeRemoteDataSource()
    private val repository = PerformanceRepositoryImpl(local, remote)

    @Test
    fun `ALL merges both stores sorted by newest first`() = runTest {
        local.emit(listOf(performance("l1", StorageType.LOCAL, createdAt = 100)))
        remote.emit(listOf(performance("r1", StorageType.REMOTE, createdAt = 200)))

        repository.observePerformances(StorageFilter.ALL).test {
            val merged = awaitItem()
            assertEquals(listOf("r1", "l1"), merged.map { it.id })
        }
    }

    @Test
    fun `LOCAL filter only returns local records`() = runTest {
        local.emit(listOf(performance("l1", StorageType.LOCAL)))
        remote.emit(listOf(performance("r1", StorageType.REMOTE)))

        repository.observePerformances(StorageFilter.LOCAL).test {
            assertEquals(listOf("l1"), awaitItem().map { it.id })
        }
    }

    @Test
    fun `add routes local records to the local store`() = runTest {
        val result = repository.addPerformance(performance("l1", StorageType.LOCAL))

        assertEquals(true, result.isSuccess)
        assertEquals(listOf("l1"), local.current().map { it.id })
    }

    @Test
    fun `add routes remote records to the remote store`() = runTest {
        val result = repository.addPerformance(performance("r1", StorageType.REMOTE))

        assertEquals(true, result.isSuccess)
        assertEquals(listOf("r1"), remote.current().map { it.id })
    }

    private fun performance(
        id: String,
        storageType: StorageType,
        createdAt: Long = 0L,
    ) = Performance(
        id = id,
        name = "name-$id",
        place = "place-$id",
        duration = 10.minutes,
        storageType = storageType,
        createdAt = createdAt,
    )
}

private class FakeLocalDataSource : LocalPerformanceDataSource {
    private val items = MutableStateFlow<List<Performance>>(emptyList())
    fun emit(value: List<Performance>) {
        items.value = value
    }

    fun current(): List<Performance> = items.value
    override fun observeAll(): Flow<List<Performance>> = items
    override suspend fun add(performance: Performance) {
        items.value = items.value + performance
    }

    override suspend fun delete(id: String) {
        items.value = items.value.filterNot { it.id == id }
    }
}

private class FakeRemoteDataSource : RemotePerformanceDataSource {
    private val items = MutableStateFlow<List<Performance>>(emptyList())
    override val isConfigured: Boolean = true
    fun emit(value: List<Performance>) {
        items.value = value
    }

    fun current(): List<Performance> = items.value
    override fun observeAll(): Flow<List<Performance>> = items
    override suspend fun add(performance: Performance) {
        items.value = items.value + performance
    }

    override suspend fun delete(id: String) {
        items.value = items.value.filterNot { it.id == id }
    }
}
