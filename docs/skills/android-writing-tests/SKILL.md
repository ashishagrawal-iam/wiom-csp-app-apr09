---
name: android-writing-tests
description: Writes unit tests for Android ViewModels and Repositories using JUnit4, MockK, Turbine, and kotlinx-coroutines-test following the project's conventions. Use when writing, adding, or generating unit tests, test coverage, test cases, or when the user says 'write tests for', 'add tests', 'test this ViewModel', or 'test this Repository'.
---

# Writing Tests

## Stack

| Tool | Usage |
|------|-------|
| JUnit 4 | `@Test`, `@Before`, `@After` |
| MockK | `mockk()`, `coEvery`, `every`, `verify`, `coVerify` |
| Turbine | `uiState.test { awaitItem() }` |
| kotlinx-coroutines-test | `runTest`, `StandardTestDispatcher`, `advanceUntilIdle()` |

File: `<ClassName>Test.kt` in `src/test/java/` (not `androidTest`), mirroring the main package.

---

## Test naming

```kotlin
`should load plans when repository returns success`
`should emit error state when API returns failure`
`should update selectedPlanId when selectPlan is called`
`should emit NavigateToNext when onPrimaryAction is called`
```
Format: `` `should <expected behaviour> when <condition>` ``

---

## ViewModel test structure

```kotlin
@OptIn(ExperimentalCoroutinesApi::class)
class MyViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    // Real DataStore instances — NEVER mock DataStores
    private lateinit var myDataStore: MyDataStore

    // Mocked dependencies
    private lateinit var repository: MyRepository
    private lateinit var analytics: AnalyticsTracker       // always mockk(relaxed = true)
    private lateinit var screenContext: ScreenContextHolder // always mockk(relaxed = true)
    private lateinit var sessionManager: SessionManager

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        myDataStore = MyDataStore()          // real instance
        repository = mockk(relaxed = true)
        analytics = mockk(relaxed = true)
        screenContext = mockk(relaxed = true)
        sessionManager = mockk(relaxed = true)
    }

    @After
    fun tearDown() { Dispatchers.resetMain() }

    private fun createViewModel() = MyViewModel(myDataStore, repository, sessionManager, analytics, screenContext)
}
```

Key rules:
- `StandardTestDispatcher` for ViewModels → requires `advanceUntilIdle()`
- `UnconfinedTestDispatcher` for Repositories → runs eagerly
- DataStores = **real instances**, never mocked
- `analytics` and `screenContext` = always `mockk(relaxed = true)`
- Use `createViewModel()` factory, not direct init in `setUp()`

---

## Testing state with Turbine

```kotlin
@Test
fun `should show data when repository returns success`() = runTest {
    coEvery { repository.getData() } returns Result.success(fakeData)
    viewModel = createViewModel()
    advanceUntilIdle()
    viewModel.uiState.test {
        val state = awaitItem()
        assertFalse(state.isLoading)
        assertEquals(fakeData, state.data)
    }
}
```

---

## Always test both paths

For every API call, write both:
- `Result.success(...)` → correct state emitted
- `Result.failure(Exception("..."))` → error state emitted

---

## Testing nav events

```kotlin
viewModel.navEvent.test {
    viewModel.onPrimaryAction()
    advanceUntilIdle()
    assertEquals(MyNavEvent.NavigateToNext, awaitItem())
}
```

---

## Repository test structure

```kotlin
// Use UnconfinedTestDispatcher — runs eagerly
private val testDispatcher = UnconfinedTestDispatcher()
private val apiService: MyApiService = mockk()  // strict mock for API
private val sessionManager: SessionManager = mockk(relaxed = true)

@Before
fun setUp() {
    Dispatchers.setMain(testDispatcher)
    every { sessionManager.accountId } returns 100L
}

@Test
fun `should return success when API responds correctly`() = runTest {
    coEvery { apiService.getData(any()) } returns fakeApiResponse
    val result = repository.getData()
    assertTrue(result.isSuccess)
}

@Test
fun `should return failure when API throws`() = runTest {
    coEvery { apiService.getData(any()) } throws Exception("timeout")
    val result = repository.getData()
    assertTrue(result.isFailure)
}
```

---

## MockK quick reference

```kotlin
coEvery { repository.getData() } returns Result.success(data)  // suspend mock
every { sessionManager.accountId } returns 100L                 // regular mock
coVerify { repository.getData() }                               // verify call
verify { analytics.track(Events.MY_EVENT) }                     // verify analytics
val slot = slot<String>(); every { analytics.track(capture(slot)) } just Runs  // capture arg
```

---

## PR checklist

- [ ] File in `src/test/java/` matching main package
- [ ] `@Before` sets `Dispatchers.setMain()` + real DataStores
- [ ] `@After` calls `Dispatchers.resetMain()`
- [ ] Initial `uiState` tested
- [ ] All public ViewModel methods tested
- [ ] API success + failure paths both tested
- [ ] Extension functions tested
- [ ] Test names follow `` `should ... when ...` `` convention

---

## Room / Repository Integration Tests

Use in-memory Room databases for DAO tests — no mocking, real SQL queries.

```kotlin
@RunWith(AndroidJUnit4::class)
class TaskDaoTest {

    private lateinit var database: AppDatabase
    private lateinit var taskDao: TaskDao

    @Before
    fun setUp() {
        // In-memory database — wiped between test runs, no disk I/O
        database = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            AppDatabase::class.java
        )
            .allowMainThreadQueries()   // acceptable in tests only
            .build()
        taskDao = database.taskDao()
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun `should return inserted task when queried by id`() = runTest {
        val entity = TaskEntity(id = "task-1", currentState = "OPEN", taskType = "INSTALL")
        taskDao.insert(entity)

        val result = taskDao.getById("task-1")

        assertNotNull(result)
        assertEquals("OPEN", result?.currentState)
    }

    @Test
    fun `should emit updated task when state changes`() = runTest {
        val entity = TaskEntity(id = "task-1", currentState = "OPEN", taskType = "INSTALL")
        taskDao.insert(entity)

        taskDao.observeById("task-1").test {
            assertEquals("OPEN", awaitItem()?.currentState)

            taskDao.applyOptimisticUpdate("task-1", "IN_PROGRESS")

            assertEquals("IN_PROGRESS", awaitItem()?.currentState)
            cancelAndIgnoreRemainingEvents()
        }
    }
}
```

**Rules:**
- Use `Room.inMemoryDatabaseBuilder()` — never a real database file in tests.
- `@RunWith(AndroidJUnit4::class)` with Robolectric allows running on the JVM without an emulator.
- `@Before` creates the database; `@After` closes it — never share database state between tests.
- Test DAOs directly: insert → query → assert. No mocking.
- For migration tests, use `MigrationTestHelper` from `room-testing`.

---

## Offline Scenario Tests

Test that the app behaves correctly when connectivity is absent or restored.

```kotlin
@OptIn(ExperimentalCoroutinesApi::class)
class TasksViewModelOfflineTest {

    private val testDispatcher = StandardTestDispatcher()

    @Before fun setUp() { Dispatchers.setMain(testDispatcher) }
    @After fun tearDown() { Dispatchers.resetMain() }

    @Test
    fun `should emit Offline state when connectivity is false`() = runTest {
        val connectivity = FakeConnectivityMonitor(isOnline = false)
        val taskDao = FakeTaskDao(tasks = listOf(fakeTaskEntity))
        val viewModel = QueueViewModel(taskDao, fakeSchemaDao, fakeSyncOrchestrator, connectivity)

        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertTrue(state is UiState.Offline)
        assertTrue((state as UiState.Offline<*>).cachedData is List<*>)
    }

    @Test
    fun `should queue pending action when offline`() = runTest {
        val connectivity = FakeConnectivityMonitor(isOnline = false)
        val pendingDao = FakePendingActionDao()
        val useCase = TaskActionUseCase(fakeTaskDao, pendingDao, fakeApi, connectivity)

        val result = useCase.executeAction("task-1", claimAction)

        assertEquals(ActionResult.Queued, result)
        assertEquals(1, pendingDao.getPendingActions().size)
    }

    @Test
    fun `should flush pending actions when connectivity is restored`() = runTest {
        val connectivity = FakeConnectivityMonitor(isOnline = true)
        val pendingDao = FakePendingActionDao()
        // Pre-populate a pending action
        pendingDao.insert(PendingActionEntity(actionId = "a1", taskId = "t1", actionType = "CLAIM", payload = "{}", createdAt = 0L))

        val worker = PendingActionsWorker(fakeTaskRepository, pendingDao)
        worker.doWork()

        assertTrue(pendingDao.getPendingActions().isEmpty())
    }

    @Test
    fun `should trigger sync on app open`() = runTest {
        val syncOrchestrator = FakeSyncOrchestrator()
        val viewModel = QueueViewModel(fakeTaskDao, fakeSchemaDao, syncOrchestrator, fakeConnectivity)

        advanceUntilIdle()

        assertTrue(syncOrchestrator.onAppOpenCalled)
    }
}
```

**Rules:**
- Use `FakeConnectivityMonitor(isOnline = false/true)` — never mock real `ConnectivityManager`.
- Test that ViewModel emits `UiState.Offline` when `isOnline = false` and data is in cache.
- Test that pending actions are inserted to the queue when offline.
- Test that the sync orchestrator's `onAppOpen()` is called on ViewModel init.
- Use `FakePendingActionDao` backed by a `MutableList` — keeps tests fast and deterministic.
