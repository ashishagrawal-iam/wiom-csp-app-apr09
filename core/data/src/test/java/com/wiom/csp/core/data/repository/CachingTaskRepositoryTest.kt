package com.wiom.csp.core.data.repository

import com.wiom.csp.core.data.session.CspProfileSource
import com.wiom.csp.core.database.dao.TaskDao
import com.wiom.csp.core.database.entity.TaskEntity
import com.wiom.csp.core.model.TimerState
import com.wiom.csp.core.network.service.ConnectionsApiResponse
import com.wiom.csp.core.network.service.EarningsApiResponse
import com.wiom.csp.core.network.service.ExposureApiResponse
import com.wiom.csp.core.network.service.FeedApiResponse
import com.wiom.csp.core.network.service.FeedCtaDto
import com.wiom.csp.core.network.service.HomeApiService
import com.wiom.csp.core.network.service.QualityApiResponse
import com.wiom.csp.core.network.service.StripApiResponse
import com.wiom.csp.core.network.service.TaskCardDto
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
    private lateinit var fakeApi: FakeHomeApiService
    private lateinit var fakeProfile: FakeCspProfileSource

    @Before
    fun setup() {
        fakeDao = FakeTaskDao()
        fakeApi = FakeHomeApiService()
        fakeProfile = FakeCspProfileSource()
        repo = CachingTaskRepository(fakeDao, fakeApi, fakeProfile)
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
        assertEquals("Test CSP", feed.cspName)
    }

    @Test
    fun `morphTask updates detail cache and Room`() = runTest {
        repo.refreshFromSource()

        val taskId = "TSK-001"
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
        repo.removeTask("TSK-001")

        assertEquals(initialCount - 1, fakeDao.entities.value.size)
        val feed = repo.getTaskFeed().first().getOrThrow()
        assertTrue("Task should be removed", feed.tasks.none { it.id == "TSK-001" })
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

    override suspend fun getById(id: String): TaskEntity? =
        entities.value.find { it.id == id }

    override suspend fun deleteById(taskId: String) {
        entities.value = entities.value.filter { it.id != taskId }
    }

    override suspend fun deleteAll() {
        entities.value = emptyList()
    }
}

/**
 * Fake HomeApiService returning minimal feed data for unit tests.
 */
class FakeHomeApiService : HomeApiService {
    override suspend fun getFeed() = FeedApiResponse(
        tasks = listOf(
            TaskCardDto(
                id = "TSK-001",
                taskType = "INSTALL",
                currentState = "AWAITING_SLOT_PROPOSAL",
                typeIconName = "home",
                typeLabelDisplay = "Install",
                locality = "Sector 8",
                reasonTimerDisplay = "Schedule needed",
                cta = FeedCtaDto(labelKey = "cta.schedule", labelDisplay = "Schedule", executionMode = "ACTION_SHEET", action = "PROPOSE_SLOT"),
            ),
            TaskCardDto(
                id = "TSK-002",
                taskType = "RESTORE",
                currentState = "RESPOND_NOW",
                typeIconName = "build",
                typeLabelDisplay = "Restore",
                locality = "Sector 5",
                reasonTimerDisplay = "Customer outage",
                timerState = "overdue",
                accent = "negative",
                cta = FeedCtaDto(labelKey = "cta.start_work", labelDisplay = "Start", executionMode = "DIRECT", action = "START_WORK"),
            ),
        ),
    )
    override suspend fun getStrip() = StripApiResponse()
    override suspend fun getConnections() = ConnectionsApiResponse()
    override suspend fun getEarnings() = EarningsApiResponse()
    override suspend fun getQuality() = QualityApiResponse()
    override suspend fun getExposure() = ExposureApiResponse()
}

/**
 * Fake CspProfileSource for unit tests.
 */
class FakeCspProfileSource(
    override val cspName: String? = "Test CSP",
    override val roleLabel: String? = "Admin",
    override val cspId: String? = "CSP-001",
) : CspProfileSource
