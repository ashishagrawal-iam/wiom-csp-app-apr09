---
name: android-debugging
description: Diagnoses and fixes Android bugs including crashes, ANRs, memory leaks, Compose recomposition issues, coroutine problems, Hilt DI errors, and Retrofit network failures. Returns a structured diagnosis with root cause, explanation, and fix. Use when investigating a crash, bug, unexpected behavior, ANR, memory leak, or performance issue.
---

# Debugging Android

## Response format

Always structure diagnosis as:

```
## Root cause
[One sentence]

## Why it happens
[Technical explanation]

## Fix
[Before/after code]

## Prevention
[Rule to prevent this class of bug]
```

---

## ANR

**Cause:** I/O, network, or `runBlocking` on main thread; heavy work in `onCreate`.

```kotlin
// BAD
val data = runBlocking { repository.getData() }

// GOOD
viewModelScope.launch { val data = repository.getData() }
```

Check: `StrictMode` violations, `Thread.sleep()` in lifecycle callbacks, DB queries on main thread.

---

## Memory leaks

**Common causes:** Activity/Context held in `@Singleton` or ViewModel; `callbackFlow` without `awaitClose`; `DisposableEffect` without `onDispose`.

```kotlin
// BAD
class MyViewModel(private val activity: Activity) : ViewModel()

// GOOD — use ApplicationContext only if needed
class MyViewModel @Inject constructor(@ApplicationContext private val context: Context) : ViewModel()

// callbackFlow — awaitClose is REQUIRED
callbackFlow {
    val listener = source.addListener { trySend(it) }
    awaitClose { listener.remove() }
}
```

---

## StateFlow / Compose not updating

**Causes:** Direct object mutation; `collectAsState()` instead of `collectAsStateWithLifecycle()`; unstable lambda refs.

```kotlin
// BAD — StateFlow doesn't see mutation
_uiState.value.items.add(item)

// GOOD
_uiState.update { it.copy(items = it.items + item) }
```

Check: Is `collectAsStateWithLifecycle()` used? Is `_uiState.update { }` used?

---

## Coroutine issues

**Causes:** `GlobalScope`; missing `advanceUntilIdle()` in tests; wrong dispatcher.

```kotlin
// BAD
GlobalScope.launch { repository.getData() }

// GOOD
viewModelScope.launch(Dispatchers.IO) { repository.getData() }

// Parallel fetches
viewModelScope.launch {
    val (a, b) = awaitAll(async { repo1.get() }, async { repo2.get() })
}
```

---

## Hilt crashes

**Causes:** Missing `@HiltViewModel`; missing `@AndroidEntryPoint`; wrong scope.

```kotlin
// BAD
class MyViewModel @Inject constructor(...) : ViewModel()

// GOOD
@HiltViewModel
class MyViewModel @Inject constructor(...) : ViewModel()
```

---

## Retrofit / serialization crashes

**Causes:** Non-nullable field when API returns null; missing `@SerialName`; exception swallowed.

```kotlin
// BAD — crashes if "amount" is null in JSON
data class Response(val amount: Double)

// GOOD
data class Response(val amount: Double? = null)

// BAD — silent failure
try { apiService.getData() } catch (e: Exception) { }

// GOOD
runCatching { apiService.getData() }
    .onFailure { Timber.e(it); _uiState.update { s -> s.copy(error = it.message) } }
```

---

## Navigation issues

**Causes:** Back stack corruption; duplicate screens on rapid taps; missing args.

```kotlin
// Prevent duplicate on rapid tap
navController.navigate(route) { launchSingleTop = true }

// Replace current screen
navController.navigate(route) { popUpTo(currentRoute) { inclusive = true } }
```

---

## Crash: "No destination with route X is on the NavController's back stack"

**Root cause:** `navController.getBackStackEntry(GRAPH_ROUTE)` called directly inside
a `composable {}` lambda, without `remember`. Compose fires one final recomposition during
the exit animation after the graph is popped from the back stack. At that point the route
is already gone — `getBackStackEntry` throws `IllegalArgumentException`.

**Fix:** Always wrap in `remember(backStackEntry)`:

```kotlin
// ✅ CORRECT — executes getBackStackEntry only on first composition;
// subsequent recompositions (including exit animation) return the cached value
composable(route = MyRoutes.SCREEN) { backStackEntry ->
    val parentEntry = remember(backStackEntry) {
        navController.getBackStackEntry(GRAPH_ROUTE)
    }
    MyScreen(navController, viewModel = hiltViewModel(parentEntry))
}

// ❌ WRONG — crashes on the exit-animation recomposition
composable(route = MyRoutes.SCREEN) { backStackEntry ->
    val parentEntry = navController.getBackStackEntry(GRAPH_ROUTE)
    MyScreen(navController, viewModel = hiltViewModel(parentEntry))
}
```

**Rule:** Every call to `getBackStackEntry` inside a `composable {}` lambda must be
inside `remember(backStackEntry) { }`. No exceptions — applies to every screen in the graph.

---

## Debug tools

| Tool | Use when |
|------|---------|
| `Timber.d/e` | General logging (strips in release) |
| LeakCanary | Memory leak detection |
| Layout Inspector | Recomposition tracking |
| `StrictMode` | Main-thread I/O detection |
| Android Profiler | CPU / memory / network |
| Firebase Crashlytics | Production crashes |

---

## Diagnostic questions

1. Consistent or intermittent?
2. Device / OS version?
3. Debug or release build?
4. Full stack trace?
5. What did the user do immediately before?
6. Any coroutine / threading clues in stack?
