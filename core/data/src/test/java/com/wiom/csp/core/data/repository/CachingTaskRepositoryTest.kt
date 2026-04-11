package com.wiom.csp.core.data.repository

import com.wiom.csp.core.database.dao.TaskDao
import com.wiom.csp.core.database.entity.TaskEntity
import com.wiom.csp.core.model.TimerState
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class CachingTaskRepositoryTest {

    private lateinit var repo: CachingTaskRepository
    private lateinit var fakeDao: FakeTaskDao
    private lateinit var mockSource: MockTaskRepository

    @Before
    fun setup() {
        fakeDao = FakeTaskDao()
        mockSource = MockTaskRepository()
        repo = CachingTaskRepository(fakeDao, mockSource)
    }

    @Test
    fun `refreshFromSource populates Room and detail cache`() = runTest {
        repo.refreshFromSource()

        // Room should have entities
        val entities = fakeDao.entities.value
        assertTrue("Room should have tasks after refresh", entities.isNotEmpty())

        // Feed should be available
        val result = repo.getTaskFeed().first()
        assertTrue("Feed should be success", result.isSuccess)
        val feed = result.getOrThrow()
        assertTrue("Feed should have tasks", feed.tasks.isNotEmpty())
        assertEquals("Rajesh Kumar", feed.cspName)
    }

    @Test
    fun `morphTask updates detail cache and Room`() = runTest {
        repo.refreshFromSource()

        val taskId = "INS-1041"
        repo.morphTask(taskId) { it.copy(currentState = "SCHEDULED", reasonTimerDisplay = "test") }

        // Room entity should be updated
        val entity = fakeDao.entities.value.find { it.id == taskId }
        assertEquals("SCHEDULED", entity?.currentState)

        // Detail cache should reflect morph
        val feed = repo.getTaskFeed().first().getOrThrow()
        val task = feed.tasks.find { it.id == taskId }
        assertEquals("SCHEDULED", task?.currentState)
        assertEquals("test", task?.reasonTimerDisplay)
    }

    @Test
    fun `removeTask removes from Room and detail cache`() = runTest {
        repo.refreshFromSource()

        val initialCount = fakeDao.entities.value.size
        repo.removeTask("INS-1041")

        assertEquals(initialCount - 1, fakeDao.entities.value.size)
        val feed = repo.getTaskFeed().first().getOrThrow()
        assertTrue("Task should be removed", feed.tasks.none { it.id == "INS-1041" })
    }
}

/**
 * Fake TaskDao backed by MutableStateFlow — no Room needed for unit tests.
 */
class FakeTaskDao : TaskDao {
    val entities = MutableStateFlow<List<TaskEntity>>(emptyList())

    override fun observeAll(): Flow<List<TaskEntity>> = entities

    override suspend fun upsertAll(tasks: List<TaskEntity>) {
        val current = entities.value.toMutableList()
        tasks.forEach { newTask ->
            current.removeAll { it.id == newTask.id }
            current.add(newTask)
        }
        entities.value = current.sortedByDescending { it.updatedAt }
    }

    override suspend fun deleteById(taskId: String) {
        entities.value = entities.value.filter { it.id != taskId }
    }

    override suspend fun deleteAll() {
        entities.value = emptyList()
    }
}
