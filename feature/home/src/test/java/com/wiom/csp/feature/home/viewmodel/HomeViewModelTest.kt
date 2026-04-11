package com.wiom.csp.feature.home.viewmodel

import com.wiom.csp.core.common.connectivity.ConnectivityObserver
import com.wiom.csp.core.common.connectivity.OfflineGuard
import com.wiom.csp.core.data.repository.CachingTaskRepository
import com.wiom.csp.core.data.repository.MockTaskRepository
import com.wiom.csp.core.database.dao.TaskDao
import com.wiom.csp.core.database.entity.TaskEntity
import com.wiom.csp.feature.home.ui.HomeUiState
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var viewModel: HomeViewModel
    private lateinit var repo: CachingTaskRepository

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        val fakeDao = FakeTaskDao()
        val mockSource = MockTaskRepository()
        repo = CachingTaskRepository(fakeDao, mockSource)
        // Mock connectivity as online — write actions allowed in tests
        val connectivity = mockk<ConnectivityObserver>(relaxed = true).apply {
            every { isOnline } returns kotlinx.coroutines.flow.MutableStateFlow(true)
        }
        val offlineGuard = mockk<OfflineGuard>(relaxed = true).apply {
            every { checkOrToast() } returns true
            every { toastEvents } returns kotlinx.coroutines.flow.emptyFlow()
        }
        viewModel = HomeViewModel(repo, connectivity, offlineGuard)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun advance() {
        testDispatcher.scheduler.advanceTimeBy(5000)
        testDispatcher.scheduler.runCurrent()
    }

    @Test
    fun `initial load produces Success state with tasks`() = runTest(testDispatcher) {
        advance()
        val state = viewModel.uiState.value
        assertTrue("State should be Success", state is HomeUiState.Success)
        val success = state as HomeUiState.Success
        assertTrue("Should have tasks", success.tasks.isNotEmpty())
        assertEquals("Rajesh Kumar", success.cspName)
    }

    @Test
    fun `onCardBodyClick sets selectedTask`() = runTest(testDispatcher) {
        advance()
        val tasks = (viewModel.uiState.value as HomeUiState.Success).tasks
        val card = tasks.first()

        viewModel.onCardBodyClick(card)

        assertEquals(card.id, viewModel.selectedTask.value?.id)
    }

    @Test
    fun `onDismissTaskDrilldown clears selectedTask and resets badge`() = runTest(testDispatcher) {
        advance()
        val tasks = (viewModel.uiState.value as HomeUiState.Success).tasks
        val card = tasks.first { it.updateCount > 0 }

        viewModel.onCardBodyClick(card)
        viewModel.onDismissTaskDrilldown()
        advance()

        assertNull(viewModel.selectedTask.value)
        val updatedCard = (viewModel.uiState.value as HomeUiState.Success).tasks.find { it.id == card.id }
        assertEquals(0, updatedCard?.updateCount)
    }

    @Test
    fun `onExitConfirmed removes card from feed`() = runTest(testDispatcher) {
        advance()
        val initialCount = (viewModel.uiState.value as HomeUiState.Success).tasks.size

        viewModel.onExitConfirmed("INS-1041")
        advance()

        val newCount = (viewModel.uiState.value as HomeUiState.Success).tasks.size
        assertEquals(initialCount - 1, newCount)
    }

    @Test
    fun `onExecutorAssigned morphs card to delegation state`() = runTest(testDispatcher) {
        advance()
        // Pick any install card from the current mock feed
        val installCard = (viewModel.uiState.value as HomeUiState.Success)
            .tasks.first { it.taskType == "INSTALL" }

        viewModel.onExecutorAssigned(installCard.id, "\u0930\u093E\u091C\u0947\u0936", false)
        advance()

        val card = (viewModel.uiState.value as HomeUiState.Success).tasks.find { it.id == installCard.id }
        assertEquals("DELEGATED_NOT_STARTED", card?.currentState)
        assertEquals("\u0930\u093E\u091C\u0947\u0936", card?.executorName)
    }

    @Test
    fun `non-terminal card persists after drilldown dismiss`() = runTest(testDispatcher) {
        // Validates that non-terminal cards are NOT removed on drilldown exit,
        // only RESOLVED/RECLASSIFIED are. (Mock data no longer includes a pre-resolved card
        // since the trim — the terminal-removal branch is covered by integration testing.)
        advance()
        val anyCard = (viewModel.uiState.value as HomeUiState.Success).tasks.first()

        viewModel.onCardBodyClick(anyCard)
        viewModel.onDismissTaskDrilldown()
        advance()

        val remaining = (viewModel.uiState.value as HomeUiState.Success).tasks
        assertTrue("Non-terminal card should remain", remaining.any { it.id == anyCard.id })
    }
}

private class FakeTaskDao : TaskDao {
    val entities = MutableStateFlow<List<TaskEntity>>(emptyList())
    override fun observeAll(): Flow<List<TaskEntity>> = entities
    override suspend fun upsertAll(tasks: List<TaskEntity>) {
        val current = entities.value.toMutableList()
        for (newTask in tasks) {
            current.removeAll { existing: TaskEntity -> existing.id == newTask.id }
            current.add(newTask)
        }
        entities.value = current.sortedByDescending { it.updatedAt }
    }
    override suspend fun deleteById(taskId: String) { entities.value = entities.value.filter { it.id != taskId } }
    override suspend fun deleteAll() { entities.value = emptyList() }
}
