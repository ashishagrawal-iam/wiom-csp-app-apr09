---
name: android-offline-sync
description: Implements offline-first architecture with Room SQLite cache, sync orchestration, WorkManager background sync, Firebase push-triggered sync, optimistic UI, and budget Android performance targets. Use when building any data persistence layer, sync mechanism, offline support, background work, push notifications, or when targeting budget Tier-3 India devices.
allowed-tools: Read, Write, Edit, Bash, Glob, Grep
---

# Offline-First & Sync Architecture

The app is offline-first. Every screen renders from SQLite cache alone — no network blocking at render time. Sync happens in the background; UI updates reactively via Flow.

**Core principle:** App opens → reads SQLite → renders in < 200ms. Network is for keeping SQLite fresh.

---

## Budget Android Performance Targets

These are survival rules for Tier-3 India on 2GB RAM devices:

| Metric | Target |
|--------|--------|
| App open | < 500ms |
| Screen navigation | < 200ms |
| Action tap response | < 100ms |
| Offline reads | 100% functional |
| Data freshness | < 60 seconds |

### Performance Rules
- Every screen renders from SQLite cache — no network blocking
- Schema + data in SQLite, not in-memory — budget Android kills background apps aggressively
- No heavy client-side computation — queue ordering, SLA calculations are server-side
- Minimal payloads: schema 50–100 KB (once), delta sync 2–5 KB, full refresh 20–50 KB
- Animations: `tween(200)` max — no physics-based animations on budget hardware

---

## Room Database Setup

Build the cache layer **before any screen**. Screens have nothing to render without it.

```kotlin
@Database(
    entities = [
        SchemaEntity::class,
        TaskEntity::class,
        WalletEntity::class,
        AssuranceChipEntity::class,
        QueueOrderEntity::class,
        PendingActionEntity::class
    ],
    version = 1,
    exportSchema = true
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun schemaDao(): SchemaDao
    abstract fun taskDao(): TaskDao
    abstract fun walletDao(): WalletDao
    abstract fun assuranceDao(): AssuranceDao
    abstract fun pendingActionDao(): PendingActionDao
}

// Hilt provision
@Provides
@Singleton
fun provideAppDatabase(@ApplicationContext context: Context): AppDatabase =
    Room.databaseBuilder(context, AppDatabase::class.java, "app.db")
        .fallbackToDestructiveMigration()  // replace with real migration before production
        .build()
```

---

## DAOs

### Schema DAO — Cached Separately, Updated on Version Bump

```kotlin
@Dao
interface SchemaDao {
    @Query("SELECT * FROM schema WHERE task_type = :taskType")
    suspend fun getSchemaForTaskType(taskType: String): SchemaEntity?

    @Query("SELECT * FROM schema")
    fun observeAllSchemas(): Flow<List<SchemaEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSchemas(schemas: List<SchemaEntity>)

    @Query("SELECT schema_version FROM schema_metadata LIMIT 1")
    suspend fun getSchemaVersion(): String?

    @Query("INSERT OR REPLACE INTO schema_metadata (id, schema_version) VALUES (1, :version)")
    suspend fun updateSchemaVersion(version: String)
}
```

### Task DAO — Live Data, Preserves Server Order

```kotlin
@Dao
interface TaskDao {
    // NEVER add ORDER BY anything else — server order is canonical (Build Rule 5)
    @Query("SELECT * FROM tasks ORDER BY queue_position ASC")
    fun observeTasksInQueueOrder(): Flow<List<TaskEntity>>

    @Query("SELECT * FROM tasks WHERE task_id = :taskId")
    fun observeTask(taskId: String): Flow<TaskEntity?>

    @Query("SELECT last_sync_timestamp FROM sync_metadata LIMIT 1")
    suspend fun getLastSyncTimestamp(): Long

    @Transaction
    suspend fun replaceAllTasks(tasks: List<TaskEntity>) {
        deleteAll()
        insertAll(tasks)
    }

    @Insert
    suspend fun insertAll(tasks: List<TaskEntity>)

    @Query("DELETE FROM tasks")
    suspend fun deleteAll()

    @Query("UPDATE tasks SET current_state = :newState WHERE task_id = :taskId")
    suspend fun applyOptimisticUpdate(taskId: String, newState: String)
}
```

### Pending Actions DAO — Offline Queue

```kotlin
@Entity(tableName = "pending_actions")
data class PendingActionEntity(
    @PrimaryKey val actionId: String,
    val taskId: String,
    val actionType: String,
    val payload: String,           // JSON blob
    val createdAt: Long,
    val status: String = "PENDING" // PENDING | SYNCING | FAILED
)

@Dao
interface PendingActionDao {
    @Query("SELECT * FROM pending_actions WHERE status = 'PENDING' ORDER BY createdAt ASC")
    suspend fun getPendingActions(): List<PendingActionEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(action: PendingActionEntity)

    @Query("DELETE FROM pending_actions WHERE actionId = :actionId")
    suspend fun delete(actionId: String)

    @Query("UPDATE pending_actions SET status = :status WHERE actionId = :actionId")
    suspend fun updateStatus(actionId: String, status: String)
}
```

---

## Sync Orchestration

Three mechanisms keep data fresh — rendering never waits for network.

```kotlin
@Singleton
class SyncOrchestrator @Inject constructor(
    private val schemaSync: SchemaSync,
    private val dataSync: DataSync,
    private val pendingActionSync: PendingActionSync,
    private val connectivityMonitor: ConnectivityMonitor
) {
    // Full refresh on app open — screens render from cache immediately
    suspend fun onAppOpen() {
        if (connectivityMonitor.isOnline()) {
            supervisorScope {              // one failure must not cancel others
                launch { dataSync.fullRefresh() }
                launch { pendingActionSync.flushPending() }
                launch { schemaSync.checkForUpdates() }
            }
        }
    }

    // Push-triggered: cache updated before user taps notification
    suspend fun onPushReceived(syncType: String) {
        when (syncType) {
            "TASK_UPDATE"   -> dataSync.deltaSync()
            "SCHEMA_UPDATE" -> schemaSync.fullRefresh()
            "WALLET_UPDATE" -> dataSync.syncWallet()
        }
    }

    // Periodic pull while app is open
    fun startPeriodicSync(): Flow<SyncStatus> = flow {
        while (true) {
            if (connectivityMonitor.isOnline()) {
                emit(dataSync.deltaSync())
            }
            delay(30_000)
        }
    }.flowOn(Dispatchers.IO)
}
```

### Delta vs Full Refresh

```kotlin
class DataSync @Inject constructor(
    private val api: AppApi,
    private val taskDao: TaskDao,
    private val walletDao: WalletDao,
    private val assuranceDao: AssuranceDao
) {
    // Delta sync: 2–5 KB — only what changed since last sync
    suspend fun deltaSync(): SyncStatus = try {
        val lastSync = taskDao.getLastSyncTimestamp()
        val delta = api.getDelta(since = lastSync)
        taskDao.applyDelta(delta.tasks)
        walletDao.applyDelta(delta.wallet)
        assuranceDao.applyDelta(delta.assuranceChips)
        SyncStatus.Success(delta.serverTimestamp)
    } catch (e: CancellationException) {
        throw e  // never swallow CancellationException
    } catch (e: Exception) {
        SyncStatus.Failed(e)
    }

    // Full refresh: 20–50 KB — used on app open and schema updates
    suspend fun fullRefresh(): SyncStatus = try {
        val snapshot = api.getFullSnapshot()
        taskDao.replaceAllTasks(snapshot.tasks.toEntities())
        walletDao.replaceAll(snapshot.wallet.toEntity())
        assuranceDao.replaceAll(snapshot.assuranceChips.toEntities())
        SyncStatus.Success(snapshot.serverTimestamp)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        SyncStatus.Failed(e)
    }
}
```

---

## Connectivity Monitor

```kotlin
@Singleton
class ConnectivityMonitor @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val connectivityManager = context.getSystemService<ConnectivityManager>()

    fun isOnline(): Boolean {
        val network = connectivityManager?.activeNetwork ?: return false
        val capabilities = connectivityManager.getNetworkCapabilities(network) ?: return false
        return capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }

    fun observeConnectivity(): Flow<Boolean> = callbackFlow {
        val callback = object : ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: Network) { trySend(true) }
            override fun onLost(network: Network) { trySend(false) }
        }
        connectivityManager?.registerDefaultNetworkCallback(callback)
        awaitClose { connectivityManager?.unregisterNetworkCallback(callback) }
    }
}
```

---

## Optimistic UI — Action Dispatch

```kotlin
class TaskActionUseCase @Inject constructor(
    private val taskDao: TaskDao,
    private val pendingActionDao: PendingActionDao,
    private val api: AppApi,
    private val connectivityMonitor: ConnectivityMonitor
) {
    suspend fun executeAction(taskId: String, action: ActionDefinition): ActionResult {
        // 1. Always queue locally — regardless of connectivity
        val pendingAction = PendingActionEntity(
            actionId = UUID.randomUUID().toString(),
            taskId = taskId,
            actionType = action.actionId,
            payload = "{}",
            createdAt = System.currentTimeMillis()
        )
        pendingActionDao.insert(pendingAction)

        // 2. Optimistic UI update — user sees immediate feedback
        taskDao.applyOptimisticUpdate(taskId, action.actionId)

        // 3. If online, flush immediately; otherwise stays queued
        return if (connectivityMonitor.isOnline()) {
            try {
                val response = api.executeAction(taskId, action.actionId)
                pendingActionDao.delete(pendingAction.actionId)
                taskDao.applyOptimisticUpdate(taskId, response.newState)
                ActionResult.Confirmed
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                ActionResult.Queued  // will retry on reconnect
            }
        } else {
            ActionResult.Queued
        }
    }
}
```

---

## Push Notification → Background Sync

```kotlin
// Firebase message triggers cache update before user taps notification
class AppFirebaseMessagingService : FirebaseMessagingService() {

    @Inject lateinit var syncOrchestrator: SyncOrchestrator

    override fun onMessageReceived(remoteMessage: RemoteMessage) {
        val syncType = remoteMessage.data["sync_type"] ?: return
        CoroutineScope(Dispatchers.IO).launch {
            syncOrchestrator.onPushReceived(syncType)
        }
    }
}
```

### Periodic Background Sync via WorkManager

```kotlin
@HiltWorker
class PeriodicSyncWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted params: WorkerParameters,
    private val dataSync: DataSync
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result = try {
        dataSync.deltaSync()
        Result.success()
    } catch (e: Exception) {
        if (runAttemptCount < 3) Result.retry() else Result.failure()
    }
}

// Schedule on app start — minimum 15 minutes for WorkManager periodic
fun schedulePeriodicSync(context: Context) {
    val request = PeriodicWorkRequestBuilder<PeriodicSyncWorker>(15, TimeUnit.MINUTES)
        .setConstraints(
            Constraints.Builder()
                .setRequiredNetworkType(NetworkType.CONNECTED)
                .build()
        )
        .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 30, TimeUnit.SECONDS)
        .build()

    WorkManager.getInstance(context)
        .enqueueUniquePeriodicWork("periodic_sync", ExistingPeriodicWorkPolicy.KEEP, request)
}
```

---

## Cache-First ViewModel Pattern

```kotlin
@HiltViewModel
class QueueViewModel @Inject constructor(
    private val taskDao: TaskDao,
    private val schemaDao: SchemaDao,
    private val syncOrchestrator: SyncOrchestrator,
    private val connectivityMonitor: ConnectivityMonitor
) : ViewModel() {

    // Combines local cache + schema + connectivity — reactive, no polling
    val uiState: StateFlow<UiState<List<TaskWithSchema>>> =
        combine(
            taskDao.observeTasksInQueueOrder(),  // server order preserved
            schemaDao.observeAllSchemas(),
            connectivityMonitor.observeConnectivity()
        ) { tasks, schemas, isOnline ->
            val taskWithSchemas = tasks.map { task ->
                val schema = schemas.findSchemaForState(task.taskType, task.currentState)
                TaskWithSchema(task.toData(), schema)
            }
            if (isOnline) UiState.Success(taskWithSchemas)
            else UiState.Offline(taskWithSchemas)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), UiState.Loading)

    init {
        // Background sync on open — does NOT block screen render
        viewModelScope.launch { syncOrchestrator.onAppOpen() }
    }
}
```

---

## Offline-First Testing

```kotlin
@Test
fun `action queued locally when offline`() = runTest {
    val connectivity = FakeConnectivityMonitor(isOnline = false)
    val pendingDao = FakePendingActionDao()
    val useCase = TaskActionUseCase(fakeTaskDao, pendingDao, fakeApi, connectivity)

    val result = useCase.executeAction("task-1", claimAction)

    assertEquals(ActionResult.Queued, result)
    assertEquals(1, pendingDao.getPendingActions().size)
}

@Test
fun `screen renders cached data when offline`() = runTest {
    val connectivity = FakeConnectivityMonitor(isOnline = false)
    val viewModel = QueueViewModel(fakeTaskDao, fakeSchemaDao, fakeSyncOrchestrator, connectivity)

    val result = viewModel.uiState.first { it !is UiState.Loading }
    assertTrue(result is UiState.Offline)
    assertTrue((result as UiState.Offline).cachedData.isNotEmpty())
}
```

---

## Coroutines Rules for Sync Code

- `supervisorScope` for concurrent sync tasks — one failure must not cancel others
- Always rethrow `CancellationException` — never swallow it
- `yield()` in loops over pending actions to respect cancellation
- Never `runBlocking` in production sync code
- Never `GlobalScope` — use `viewModelScope` or injected `CoroutineScope`

---

## Schema vs Data Entities — Amendment Architecture

Schema and data change at fundamentally different rates. Cache them in separate Room entities.

| | Schema | Data |
|---|---|---|
| **Change frequency** | Monthly (OS amendments) | Every second (task state changes) |
| **Payload size** | 50–100 KB | 2–50 KB per sync |
| **Cache strategy** | Version-bumped update in background | Synced via push + periodic pull |

```kotlin
// Schema entity — cached once, updated only on schema version bump
@Entity(tableName = "task_schema")
data class TaskSchemaEntity(
    @PrimaryKey val taskType: String,
    val schemaVersion: Int,
    val statesJson: String,   // JSON array of TaskStateDefinition — labels, colors, allowed actions
    val updatedAt: Long
)

// Data entity — synced frequently (every push or periodic pull)
@Entity(tableName = "tasks")
data class TaskEntity(
    @PrimaryKey val id: String,
    val taskType: String,
    val currentState: String,
    val queuePosition: Int,
    val updatedAt: Long
)
```

**Render equation — both reads are local (SQLite), no network call at render time:**
```
schema[task_type][current_state] → label, color, allowed actions
```

```kotlin
fun renderTask(entity: TaskEntity, schema: TaskSchemaEntity): TaskUiModel {
    val stateDef = schema.states.first { it.stateId == entity.currentState }
    return TaskUiModel(
        id = entity.id,
        label = stateDef.labelHi,     // from schema — never hardcoded
        color = stateDef.color,       // color token from schema — never hardcoded
        actions = stateDef.allowedActions.map { ActionUiModel(it) }
    )
}
```

**Rules:**
- `render = schema[task_type][current_state]` — both reads are local SQLite. No network at render time.
- Never hardcode state labels, colors, or allowed actions in the app. They come from schema.
- Update schema only on `schemaVersion` bump — not every sync. Avoids re-parsing 50–100 KB on every tick.

---

## Deep Link from Push Notification

When a push notification is tapped, the user must land directly on the relevant screen — never on the splash or home screen.

Use `NavDeepLinkBuilder` to construct the `contentIntent` on the notification, which pre-populates the back stack correctly.

```kotlin
// In NotificationHandler — build the PendingIntent using NavDeepLinkBuilder
fun buildTaskNotification(context: Context, taskId: String): Notification {
    val deepLinkPendingIntent = NavDeepLinkBuilder(context)
        .setComponentName(MainActivity::class.java)
        .setGraph(R.navigation.app_nav_graph)
        .setDestination(R.id.taskDetailFragment)   // or route for Compose Navigation
        .setArguments(bundleOf("taskId" to taskId))
        .createPendingIntent()

    return NotificationCompat.Builder(context, CHANNEL_ID)
        .setContentTitle("Task Update")
        .setContentText("Your task has a new state")
        .setSmallIcon(R.drawable.ic_notification)
        .setContentIntent(deepLinkPendingIntent)   // tap → deep link directly to task detail
        .setAutoCancel(true)
        .build()
}
```

**Rules:**
- `contentIntent` on every notification must be a `NavDeepLinkBuilder` `PendingIntent` — never a generic `MainActivity` launch intent.
- Notification tap must navigate directly to the relevant screen (e.g. task detail, wallet) without routing through splash or home.
- Use `FLAG_IMMUTABLE` on all `PendingIntent` constructions (required Android 12+).
- Never include sensitive PII in notification payloads — use the `taskId` to fetch data on arrival.
- The target screen must render from cache immediately — sync should have already fired on push receipt before the user tapped.
