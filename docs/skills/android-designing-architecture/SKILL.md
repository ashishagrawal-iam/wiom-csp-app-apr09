---
name: android-designing-architecture
description: Enforces MVVM + Clean Architecture, Hilt DI scopes, module boundaries, StateFlow UDF patterns, and Kotlin conventions for Android projects. Use when reviewing architecture, designing module structure, auditing code organization, or when the user asks about architecture, patterns, modules, code structure, or layer separation.
---

# Designing Architecture

## 12 Absolute Non-Negotiable Rules

Violating any rule below is a blocker — refuse to generate code that breaks these:

1. **No hardcoded hex colors** — always use named color tokens (`PriCtaBg`, `BgSurface`, etc.)
2. **No raw `.sp` font sizes** — always use `WiomTextStyle.*` constants
3. **No raw `N.dp` spacing** — always use `WiomSpacing.*` constants (exception: 1.dp borders)
4. **No `GlobalScope`** — always scope coroutines to `viewModelScope` or `lifecycleScope`
5. **No swallowed exceptions** — every `catch` block must log + handle or re-throw
6. **No hardcoded secrets or API keys** in source code
7. **No new screen without unit tests AND analytics events**
8. **No `!!` force-unwrap** without a guaranteed non-null proof
9. **No `Dispatchers.IO` hardcoded** — inject `@IoDispatcher` or let repository own the dispatcher
10. **No `var` fields in UI state** — all state fields must be `val`
11. **No DTOs or Room entities exposed to UI/ViewModel layer** — map to domain models
12. **No critical files modified** without explicit user instruction

---

## Library Stack

### Use
| Category | Library |
|----------|---------|
| UI | Jetpack Compose (BOM) |
| Architecture | ViewModel, Lifecycle, Navigation Compose |
| DI | Hilt + `hilt-navigation-compose` |
| Networking | Retrofit 3 + OkHttp 4 |
| JSON | `kotlinx.serialization` (never Gson/Moshi) |
| Database | Room with KSP compiler |
| Key-Value | DataStore (never SharedPreferences) |
| Background | WorkManager + `@HiltWorker` |
| Images | Coil 3 |
| Logging | Timber (never `Log.d`) |
| Testing | JUnit4 + MockK + Turbine + Truth |

### Never Use
| Avoid | Reason |
|-------|--------|
| Gson / Moshi | Use `kotlinx.serialization` |
| RxJava | Use Coroutines + Flow |
| `kapt` | Use `ksp` |
| `LiveData` (new code) | Use `StateFlow` |
| `SharedPreferences` | Use DataStore |
| Glide | Use Coil 3 |
| `GlobalScope` | Use `viewModelScope` |
| Dagger (direct) | Use Hilt |

---

## Module structure

```
app/                    → @HiltAndroidApp, root NavGraph, MainActivity
core/common/            → Theme, shared composables, navigation routes
core/model/             → Pure Kotlin DTOs and domain models (no Android deps)
core/data/              → Repositories, SessionManager, DataStores, DI modules
core/network/           → Retrofit services, interceptors, JwtTokenStore
feature/<name>/         → Feature UI + ViewModel only. Never depends on other features.
```

**Hard rule:** Feature modules never depend on other feature modules.

**Feature module creation rule:** Only create a new `feature/<name>/` Gradle module for screens with an independent navigation entry point (drawer item, tab, deep link). Drilldowns, action sheets, and bottom sheet content invoked from within a feature belong to that feature as sub-packages — not separate modules. Example: Install/Restore drilldowns are displayed over the Home screen → they live in `feature/home/ui/drilldowns/install/` and `feature/home/ui/drilldowns/restore/`, not in `feature/install/` or `feature/restore/`.

---

## Feature Module Template (MANDATORY — every new module)

Every feature module with an independent entry point (drawer item, tab, deep link) MUST be scaffolded with this structure before any screen is built:

```
feature/<name>/
├── build.gradle.kts
├── src/main/java/.../feature/<name>/
│   ├── viewmodel/<Name>ViewModel.kt       ← Single ViewModel, all screen states
│   ├── ui/<Name>Screen.kt                 ← Screens render from ViewModel only
│   ├── ui/components/                     ← Module-specific reusable composables
│   ├── ui/<Name>DebugScreen.kt            ← Debug panel (debug builds)
│   └── navigation/<Name>NavGraph.kt       ← Routes
```

And in core layers:
```
core/model/.../wallet/<Name>Models.kt           ← Response types matching API schemas
core/data/.../repository/<Name>Repository.kt     ← Interface — defines all data operations
core/data/.../repository/Mock<Name>Repository.kt ← Mock implementation — swap to real later
core/data/.../repository/di/<Name>RepositoryModule.kt ← Hilt binding — one line to swap
```

### 6 mandatory requirements:

| # | Requirement | Why |
|---|---|---|
| 1 | **Repository interface** | Defines all data operations. Backend swap = new implementation, no ViewModel/UI changes. |
| 2 | **Mock repository implementation** | Returns test data. All Hindi strings here (simulates server). |
| 3 | **Hilt DI binding** | `@Binds Mock<Name>Repository: <Name>Repository`. One line change to swap to real. |
| 4 | **Single ViewModel** | Holds ALL screen states via StateFlow. No screen-level ViewModels. |
| 5 | **State-driven UI** | Composables render from ViewModel state ONLY. Never reference mock data. Never import Mock*Repository in UI code. |
| 6 | **Debug panel** | Toggles for every state variant, role, data combination. Modifies mock repository, triggers ViewModel refresh. Shared ViewModel instance (scoped to nav graph). |

**Scaffold this FIRST, before building any screen.** Screens are built on top of the ViewModel's StateFlow, not on top of mock data.

**Why this exists:** NetBox was built without a repository pattern — hardcoded mock data in ViewModels. Cannot swap to real backend without rewriting. Wallet was built with repository pattern — backend swap = one Hilt binding change. Every module must follow Wallet's pattern.

---

## Single Source of Truth per Task (MANDATORY)

Card and drilldown MUST read from the same data object. Never create separate mock/data objects for card rendering vs drilldown rendering.

| Wrong | Right |
|-------|-------|
| `TaskCardData` for card + `InstallDrilldownData` for drilldown | `TaskDetail` contains all fields — card renders summary, drilldown renders detail |
| Drilldown looks up mock data by state string | Drilldown receives the same object the card was rendered from |
| Nav arguments: taskId + taskType → look up separate data | Shared ViewModel holds full task → both card and drilldown read from it |
| `InstallMockData.kt` + `RestoreMockData.kt` separate from `MockData.kt` | One mock data source per task, card + drilldown fields together |

**Why:** Separate data objects for the same entity guarantee they will diverge. Card shows "ग्राहक चुन रहा है" while drilldown shows "समय भेजें" — because they read from different sources. When backend arrives, the API returns ONE response per task. The architecture must mirror this from day one.

**Implementation:**
1. `TaskDetail` in `core/model/` — contains card-level fields (type, state, reason, timer, CTA) AND drilldown-level fields (address, slots, executor, proof, timeline)
2. `HomeViewModel` holds `List<TaskDetail>` — card renders `.cardSummary()`, drilldown renders `.drilldownDetail()`
3. Tapping a card → ViewModel sets `selectedTaskDetail` → drilldown screen reads from it directly
4. No nav arguments for task data. Shared ViewModel is the data channel.
5. Mock data: ONE `MockData.tasks` list with full `TaskDetail` objects. No separate drilldown mock files.

---

## Layer responsibilities

| Layer | Location | Responsibility | Forbidden |
|-------|----------|---------------|-----------|
| UI | `feature/*/ui/` | Render state, forward events | Business logic, direct API calls |
| ViewModel | `feature/*/viewmodel/` | Hold state, delegate to data layer | Context, Activity, NavController |
| Repository | `core/data/` | Single source of truth, wrap API + DataStore | UI concerns |
| Model | `core/model/` | DTOs, domain models | Android framework imports |

---

## StateFlow UDF pattern

```kotlin
// State — always sealed interface with all val fields
sealed interface MyUiState {
    data object Loading : MyUiState
    data class Success(val items: ImmutableList<Item>) : MyUiState  // all val
    data class Error(val message: String) : MyUiState
    // For offline-first apps, add:
    data class Offline<T>(val cachedData: T) : MyUiState
}

// ViewModel
private val _uiState = MutableStateFlow<MyUiState>(MyUiState.Loading)
val uiState: StateFlow<MyUiState> = _uiState.asStateFlow()
// Update: _uiState.update { it.copy(isLoading = true) }  OR  _uiState.value = MyUiState.Success(data)

// One-shot effects (navigation, snackbar) — use Channel, NOT SharedFlow
// Channel guarantees delivery; SharedFlow can miss emissions if no subscriber
private val _effect = Channel<MyEffect>(Channel.BUFFERED)
val effect = _effect.receiveAsFlow()
// Emit: _effect.send(MyEffect.NavigateToNext)

// Collect effects in Screen composable:
// LaunchedEffect(Unit) { viewModel.effect.collect { when(it) { ... } } }
```

---

## Hilt scopes

```kotlin
@Singleton        // one instance for app lifetime (Retrofit, OkHttp, Repositories)
@ViewModelScoped  // one instance per ViewModel lifetime
@ActivityScoped   // one instance per Activity lifetime

// ViewModel
@HiltViewModel
class MyViewModel @Inject constructor(...) : ViewModel()

// Dispatcher qualifiers
@Qualifier @Retention(BINARY) annotation class IoDispatcher
@Qualifier @Retention(BINARY) annotation class DefaultDispatcher
```

---

## Hilt provider rules

### Rule: Never construct dependencies inside a `@Provides` lambda

A `@Singleton` provider runs once and caches the result. Any object created *inside* the
lambda is also created once — but it is **invisible to Hilt**, so it cannot be injected
elsewhere, cannot be replaced in tests, and bypasses the DI graph entirely.

```kotlin
// ❌ WRONG — SharedPreferences constructed inside the lambda.
// Every consumer of this interceptor shares a prefs handle that nobody else can inject or mock.
@Provides @Singleton
fun provideAuthInterceptor(@ApplicationContext context: Context): Interceptor = Interceptor { chain ->
    val prefs = context.getSharedPreferences("session", Context.MODE_PRIVATE)  // ← hidden construction
    val token = prefs.getString("auth_token", null)
    ...
}

// ✅ CORRECT — SharedPreferences is its own @Provides, injected as a parameter.
// Any other module that needs the same prefs gets the same singleton.
@Provides @Singleton @Named("session")
fun provideSessionPrefs(@ApplicationContext context: Context): SharedPreferences =
    context.getSharedPreferences("session", Context.MODE_PRIVATE)

@Provides @Singleton
fun provideAuthInterceptor(@Named("session") prefs: SharedPreferences): Interceptor = Interceptor { chain ->
    val token = prefs.getString("auth_token", null)
    ...
}
```

**Rule:** Every dependency a `@Provides` method needs must arrive as a **parameter**, never
be constructed inside the method body or its lambda. If you find yourself writing
`SomeClass(...)` or `context.getSomething(...)` inside a provider body, extract it into its
own `@Provides` method and inject it.

**Why it matters:**
- Hidden construction = hidden singleton. Two modules creating their own `SharedPreferences`
  handle for the same file is safe on Android, but two modules creating their own
  `OkHttpClient` or `Retrofit` instance is a resource and consistency bug.
- Untestable. You cannot replace an object constructed inside a lambda with a test double.
- Violates the single-responsibility of a provider — a provider should wire, not construct.

**Common offenders to check:**
```kotlin
// All of these inside a @Provides body are red flags:
context.getSharedPreferences(...)   // → own @Provides @Named
context.getSystemService(...)       // → own @Provides
SomeClass(context, ...)             // → inject SomeClass directly
File(context.filesDir, ...)         // → own @Provides @Named
```

---

## Analytics & Logging abstractions

### Rule: Feature code never imports an analytics or logging SDK directly

All analytics calls go through `AnalyticsTracker`. All logging goes through `Timber`.
Feature modules must never import `com.clevertap.*`, `com.google.firebase.analytics.*`,
`com.google.firebase.crashlytics.*`, or any other analytics SDK directly.

**Why:** The SDK is wired once in `core/data`. If we swap CleverTap for Amplitude tomorrow,
we change one Hilt binding — no feature code changes. If feature modules import CleverTap
directly, every one of them becomes a migration task.

```kotlin
// ❌ WRONG — CleverTap imported directly in a ViewModel
import com.clevertap.android.sdk.CleverTapAPI

class HomeViewModel @Inject constructor(...) {
    fun onCardOpen() {
        CleverTapAPI.getDefaultInstance(context)?.pushEvent("card_open")  // hardwired to CleverTap
    }
}

// ✅ CORRECT — AnalyticsTracker injected; SDK is invisible to feature code
class HomeViewModel @Inject constructor(
    val analytics: AnalyticsTracker,
    ...
) {
    fun onCardOpen() {
        analytics.track(Events.CARD_OPEN)  // works with CleverTap, Amplitude, or any future SDK
    }
}
```

### How the analytics stack is wired

```
AnalyticsTracker (interface, core/data)
    ↑ @Binds
CleverTapAnalyticsTracker (implementation, core/data)
    ↑ @Inject
CleverTapAPI (singleton, provided by AnalyticsModule)

// To swap SDK: change one @Binds line in AnalyticsModule. Zero feature changes.
```

### Adding a new analytics provider

1. Create `<Provider>AnalyticsTracker` in `core/data/analytics/` implementing `AnalyticsTracker`
2. Add `@Provides @Singleton fun provide<Provider>(...)` in `AnalyticsModule`
3. Change `@Binds` in `AnalyticsModule` to point to the new implementation
4. Init the SDK in `WiomCspApplication.onCreate()` — nowhere else

Never init an analytics SDK in a Fragment, Activity, ViewModel, or Repository.

### `identifyUser` — call once after login

```kotlin
// In AuthRepository, after token is stored:
analyticsTracker.identifyUser(
    userId = response.user.id.toString(),
    name  = fullName,
    phone = response.user.phoneNumber,
)
```

Every `AnalyticsTracker` implementation must handle `identifyUser`. If a provider doesn't
support identity, implement it as `= Unit`.

### Logging rule

`Timber` is the logging abstraction. Never use `android.util.Log` directly.

```kotlin
// ❌ WRONG
Log.d("HomeViewModel", "task loaded")
Log.e("HomeViewModel", "error", e)

// ✅ CORRECT
Timber.d("task loaded")
Timber.e(e, "error loading tasks")
```

`Timber.DebugTree` is planted only in debug builds (`WiomCspApplication`). Release builds
are silent by default. If a production logging backend (Datadog, Sentry) is added later,
plant a custom `Timber.Tree` — no feature code changes needed.

---

## Repository pattern

```kotlin
class MyRepository @Inject constructor(
    private val apiService: MyApiService,
    private val sessionManager: SessionManager,
) {
    suspend fun getData(): Result<MyData> = runCatching {
        apiService.getData(sessionManager.accountId).toDomainModel()
    }
}
```

Always `runCatching` → `Result<T>`. Map DTO → domain model here, never in ViewModel.

---

## Kotlin conventions

- Non-nullable by default; `Type?` only when null is semantically meaningful
- Never `!!` — use `?: return`, `?: throw`, or safe operators
- `data class` for DTOs, UI state, domain models
- `sealed interface` for nav events, result types
- `const val` for all string constants — never raw strings inline
- Never `GlobalScope` — always `viewModelScope` or `lifecycleScope`
- Never `LiveData` in new code — use `StateFlow`

---

## Naming

| Type | Pattern | Example |
|------|---------|---------|
| Screen composable | `<Name>Screen` | `PlansScreen` |
| Content composable | `<Name>Content` | `PlansContent` |
| ViewModel | `<Name>ViewModel` | `PlansViewModel` |
| UiState | `<Name>UiState` | `PlansUiState` |
| Repository | `<Name>Repository` | `RenewalRepository` |
| API Service | `<Name>ApiService` | `PaymentApiService` |
| Route | `<Name>Routes` | `RenewalRoutes` |
| Nav event | `<Name>NavEvent` | `PlansNavEvent` |

---

## Anti-patterns to reject

| Wrong | Right |
|-------|-------|
| `LiveData` | `StateFlow` |
| `GlobalScope` | `viewModelScope` |
| Business logic in Composable | Move to ViewModel |
| `Gson` | `kotlinx.serialization` |
| `SharedPreferences` | `DataStore` |
| `kapt` | `ksp` |
| Feature module → feature module dep | Shared code in `core/` |
| Raw strings for events | `Events.CONSTANT` |
| Mocking DataStores in tests | Real instances |

---

## Domain Modeling — Three-Layer Separation

Never use the same data class across API, domain, and UI layers.

| Model Type | Layer | Purpose |
|------------|-------|---------|
| **Entity** (Room) | Database | Persisted to SQLite. `@Entity`. May have `@ColumnInfo`, foreign keys. |
| **Domain Model** | Domain | Pure Kotlin, no framework dependencies. Non-nullable with meaningful defaults. |
| **DTO** (API) | Network | Mirrors API response. `@Serializable`. Snake_case names, nullable fields allowed. |

Map at the repository boundary. Never expose `@Entity` or DTO classes to the ViewModel or UI layer.

```kotlin
// Room entity — database layer only
@Entity(tableName = "tasks")
data class TaskEntity(
    @PrimaryKey val id: String,
    @ColumnInfo(name = "current_state") val currentState: String,
    @ColumnInfo(name = "task_type") val taskType: String,
)

// Domain model — pure Kotlin, no Android/Room imports
data class Task(
    val id: String,
    val currentState: String,
    val taskType: String,
)

// DTO — matches API response shape
@Serializable
data class TaskDto(
    @SerialName("task_id") val taskId: String,
    @SerialName("current_state") val currentState: String?,
    @SerialName("task_type") val taskType: String,
)

// Mappers live in the data layer (repository boundary)
fun TaskDto.toDomain() = Task(id = taskId, currentState = currentState ?: "", taskType = taskType)
fun Task.toEntity() = TaskEntity(id = id, currentState = currentState, taskType = taskType)
fun TaskEntity.toDomain() = Task(id = id, currentState = currentState, taskType = taskType)
```

---

## Advanced Kotlin Patterns

### Value Classes (`@JvmInline`)

Zero runtime overhead. Use for type-safe domain identifiers — prevents accidental ID mix-ups.

```kotlin
@JvmInline value class UserId(val value: String)
@JvmInline value class TaskId(val value: String)

// Compiler rejects wrong ID type at call site
fun getTask(taskId: TaskId, userId: UserId) { /* ... */ }
```

### `by lazy`

Thread-safe one-time init. Use for expensive resources that may not always be needed.

```kotlin
private val heavyProcessor: DataProcessor by lazy { DataProcessor(config) }
```

### `reified` Type Parameters

Access type `T` at runtime without reflection. Use in inline utilities.

```kotlin
inline fun <reified T : Activity> Context.startActivity(block: Intent.() -> Unit = {}) {
    startActivity(Intent(this, T::class.java).apply(block))
}
```

### `buildList` / `buildMap`

Cleaner collection construction without mutable intermediaries.

```kotlin
val menuItems = buildList {
    add(MenuItem.Home)
    if (user.isAdmin) add(MenuItem.Admin)
    addAll(user.features.map { MenuItem.Feature(it) })
}
```

---

## Process Death — SavedStateHandle

**Rule:** All user-input state and screen arguments in ViewModels must use `SavedStateHandle`. In-memory ViewModel fields are destroyed on process death; `SavedStateHandle` survives via the back stack Bundle.

```kotlin
@HiltViewModel
class SearchViewModel @Inject constructor(
    private val savedStateHandle: SavedStateHandle,
    private val searchUseCase: SearchUseCase
) : ViewModel() {

    // Backed by SavedStateHandle — survives process death and config change
    val query: StateFlow<String> = savedStateHandle.getStateFlow("query", "")

    fun onQueryChanged(newQuery: String) {
        savedStateHandle["query"] = newQuery
    }
}
```

**Rules:**
- Use `savedStateHandle.getStateFlow("key", default)` for reactive state derived from saved state.
- Store IDs only — not full domain objects. Re-fetch data from the repository using the saved ID.
- Bundle limit is ~500 KB; large objects will cause `TransactionTooLargeException`.
- Navigation arguments should be retrieved from `SavedStateHandle`, not raw `backStackEntry`.

---

## Feature Flags via Remote Config

Wrap Firebase Remote Config behind a `FeatureFlagManager` interface so the flag system is swappable and testable.

```kotlin
interface FeatureFlagProvider {
    suspend fun isEnabled(flag: FeatureFlag): Boolean
}

enum class FeatureFlag(val key: String, val defaultValue: Boolean) {
    NEW_HOME_FEED("feature_new_home_feed_enabled", false),
    CHECKOUT_REDESIGN("feature_checkout_redesign_enabled", false),
}

@Singleton
class RemoteConfigFeatureFlagProvider @Inject constructor(
    private val remoteConfig: FirebaseRemoteConfig
) : FeatureFlagProvider {
    override suspend fun isEnabled(flag: FeatureFlag): Boolean =
        // Falls back to defaultValue if key is missing — never crashes
        runCatching { remoteConfig.getBoolean(flag.key) }
            .getOrDefault(flag.defaultValue)
}
```

**Rules:**
- All flags must declare a `defaultValue` matching the safe/off state — app must function correctly when Remote Config is unreachable.
- Never crash if a flag key is missing; use `runCatching` and fall back to `defaultValue`.
- Evaluate flags in the ViewModel, not in Composables — keeps UI dumb and testable.
- Never gate critical startup or auth flows behind a flag.
- Flag naming convention: `feature_<team>_<name>_enabled`.
