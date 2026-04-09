---
name: android-general-libraries
description: Reference for the standard Android library stack — what to use, what to avoid, and how to add each dependency. Use when setting up a new project, adding a new library, asking which library to use for a task, or reviewing Gradle dependencies.
allowed-tools: Read, Write, Edit, Bash, Glob, Grep
---

# Android General Libraries

## Standard Library Stack

| Category | Library | Version (BOM / latest) |
|----------|---------|------------------------|
| UI | Jetpack Compose BOM | `2025.05.01` |
| Architecture | ViewModel, Lifecycle, Navigation Compose | Compose BOM |
| DI | Hilt + `hilt-navigation-compose` | `2.56.2` |
| Networking | Retrofit 3 + OkHttp 4 | Retrofit `3.0.0`, OkHttp `4.12+` |
| JSON | `kotlinx.serialization` | `1.7+` |
| Database | Room + KSP | `2.7.1` |
| Key-Value store | DataStore Preferences | `1.1+` |
| Background work | WorkManager + `@HiltWorker` | `2.10.0` |
| Image loading | Coil 3 | `3.2.0` |
| Logging | Timber | `5.x` |
| Testing | JUnit4 + MockK + Turbine + Truth | MockK `1.13+`, Turbine `1.x` |
| Security | `security-crypto` | `1.1.0-alpha06` |
| Code quality | `detekt` | `1.23.8` |
| Leak detection | LeakCanary (`debugImplementation` only) | `2.14` |
| Benchmarking | Macrobenchmark | `1.3.4` |
| Pagination | `paging-compose` | `3.3.6` |
| Splash screen | `core-splashscreen` | `1.0.1` |

---

## What to Avoid

| Avoid | Use instead | Reason |
|-------|------------|--------|
| Gson / Moshi | `kotlinx.serialization` | Native Kotlin, no reflection |
| RxJava | Coroutines + Flow | Kotlin-native, simpler lifecycle |
| `kapt` | `ksp` | Faster incremental builds |
| `LiveData` (new code) | `StateFlow` | Works outside lifecycle, testable |
| `SharedPreferences` | DataStore | Type-safe, coroutine-native |
| Glide | Coil 3 | Compose-native, Kotlin-first |
| `GlobalScope` | `viewModelScope` / `lifecycleScope` | Lifecycle-safe |
| Dagger (direct) | Hilt | Less boilerplate, Android-aware |
| `Log.d` / `Log.e` | Timber | Controlled, strippable in release |
| `java.util.Date` | `kotlinx-datetime` | Kotlin-native datetime, timezone-safe |
| `AsyncTask` | Coroutines | Deprecated; coroutines are structured and lifecycle-safe |

---

## Gradle Setup

### `libs.versions.toml` (Version Catalog)

```toml
[versions]
kotlin = "2.1.21"
ksp = "2.1.21-1.0.31"
hilt = "2.56.2"
compose-bom = "2025.05.01"
retrofit = "3.0.0"
okhttp = "4.12.0"
room = "2.7.1"
datastore = "1.1.1"
workmanager = "2.10.0"
coil = "3.2.0"
timber = "5.0.1"
kotlinx-serialization = "1.7.1"
mockk = "1.13.11"
turbine = "1.1.0"
security-crypto = "1.1.0-alpha06"
detekt = "1.23.8"
leakcanary = "2.14"
macrobenchmark = "1.3.4"
paging = "3.3.6"
splashscreen = "1.0.1"

[libraries]
# Compose
compose-bom = { group = "androidx.compose", name = "compose-bom", version.ref = "compose-bom" }
compose-ui = { group = "androidx.compose.ui", name = "ui" }
compose-ui-tooling-preview = { group = "androidx.compose.ui", name = "ui-tooling-preview" }
compose-material3 = { group = "androidx.compose.material3", name = "material3" }
compose-ui-tooling = { group = "androidx.compose.ui", name = "ui-tooling" }

# Lifecycle / ViewModel
lifecycle-viewmodel-compose = { group = "androidx.lifecycle", name = "lifecycle-viewmodel-compose", version = "2.8.3" }
lifecycle-runtime-compose = { group = "androidx.lifecycle", name = "lifecycle-runtime-compose", version = "2.8.3" }

# Navigation
navigation-compose = { group = "androidx.navigation", name = "navigation-compose", version = "2.7.7" }

# Hilt
hilt-android = { group = "com.google.dagger", name = "hilt-android", version.ref = "hilt" }
hilt-compiler = { group = "com.google.dagger", name = "hilt-android-compiler", version.ref = "hilt" }
hilt-navigation-compose = { group = "androidx.hilt", name = "hilt-navigation-compose", version = "1.2.0" }
hilt-work = { group = "androidx.hilt", name = "hilt-work", version = "1.2.0" }
hilt-work-compiler = { group = "androidx.hilt", name = "hilt-compiler", version = "1.2.0" }

# Networking
retrofit = { group = "com.squareup.retrofit2", name = "retrofit", version.ref = "retrofit" }
retrofit-kotlinx-serialization = { group = "com.jakewharton.retrofit", name = "retrofit2-kotlinx-serialization-converter", version = "1.0.0" }
okhttp-bom = { group = "com.squareup.okhttp3", name = "okhttp-bom", version.ref = "okhttp" }
okhttp = { group = "com.squareup.okhttp3", name = "okhttp" }
okhttp-logging = { group = "com.squareup.okhttp3", name = "logging-interceptor" }

# Serialization
kotlinx-serialization-json = { group = "org.jetbrains.kotlinx", name = "kotlinx-serialization-json", version.ref = "kotlinx-serialization" }

# Room
room-runtime = { group = "androidx.room", name = "room-runtime", version.ref = "room" }
room-ktx = { group = "androidx.room", name = "room-ktx", version.ref = "room" }
room-compiler = { group = "androidx.room", name = "room-compiler", version.ref = "room" }

# DataStore
datastore-preferences = { group = "androidx.datastore", name = "datastore-preferences", version.ref = "datastore" }

# WorkManager
workmanager-ktx = { group = "androidx.work", name = "work-runtime-ktx", version.ref = "workmanager" }

# Coil
coil-compose = { group = "io.coil-kt.coil3", name = "coil-compose", version.ref = "coil" }
coil-network-okhttp = { group = "io.coil-kt.coil3", name = "coil-network-okhttp", version.ref = "coil" }

# Timber
timber = { group = "com.jakewharton.timber", name = "timber", version.ref = "timber" }

# Testing
junit = { group = "junit", name = "junit", version = "4.13.2" }
mockk = { group = "io.mockk", name = "mockk", version.ref = "mockk" }
turbine = { group = "app.cash.turbine", name = "turbine", version.ref = "turbine" }
truth = { group = "com.google.truth", name = "truth", version = "1.4.2" }
kotlinx-coroutines-test = { group = "org.jetbrains.kotlinx", name = "kotlinx-coroutines-test", version = "1.8.1" }

[plugins]
android-application = { id = "com.android.application", version = "8.5.0" }
kotlin-android = { id = "org.jetbrains.kotlin.android", version.ref = "kotlin" }
kotlin-compose = { id = "org.jetbrains.kotlin.plugin.compose", version.ref = "kotlin" }
kotlin-serialization = { id = "org.jetbrains.kotlin.plugin.serialization", version.ref = "kotlin" }
hilt = { id = "com.google.dagger.hilt.android", version.ref = "hilt" }
ksp = { id = "com.google.devtools.ksp", version.ref = "ksp" }
```

---

## `build.gradle.kts` (App Module)

```kotlin
plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.hilt)
    alias(libs.plugins.ksp)
}

dependencies {
    // Compose
    val composeBom = platform(libs.compose.bom)
    implementation(composeBom)
    implementation(libs.compose.ui)
    implementation(libs.compose.ui.tooling.preview)
    implementation(libs.compose.material3)
    debugImplementation(libs.compose.ui.tooling)

    // Lifecycle
    implementation(libs.lifecycle.viewmodel.compose)
    implementation(libs.lifecycle.runtime.compose)

    // Navigation
    implementation(libs.navigation.compose)

    // Hilt
    implementation(libs.hilt.android)
    ksp(libs.hilt.compiler)
    implementation(libs.hilt.navigation.compose)
    implementation(libs.hilt.work)
    ksp(libs.hilt.work.compiler)

    // Networking
    implementation(platform(libs.okhttp.bom))
    implementation(libs.okhttp)
    implementation(libs.okhttp.logging)
    implementation(libs.retrofit)
    implementation(libs.retrofit.kotlinx.serialization)

    // Serialization
    implementation(libs.kotlinx.serialization.json)

    // Room
    implementation(libs.room.runtime)
    implementation(libs.room.ktx)
    ksp(libs.room.compiler)

    // DataStore
    implementation(libs.datastore.preferences)

    // WorkManager
    implementation(libs.workmanager.ktx)

    // Coil
    implementation(libs.coil.compose)
    implementation(libs.coil.network.okhttp)

    // Timber
    implementation(libs.timber)

    // Testing
    testImplementation(libs.junit)
    testImplementation(libs.mockk)
    testImplementation(libs.turbine)
    testImplementation(libs.truth)
    testImplementation(libs.kotlinx.coroutines.test)
}
```

---

## Quick Usage Patterns

### Retrofit + kotlinx.serialization

```kotlin
val retrofit = Retrofit.Builder()
    .baseUrl(BuildConfig.BASE_URL)
    .client(okHttpClient)
    .addConverterFactory(
        Json { ignoreUnknownKeys = true }.asConverterFactory("application/json".toMediaType())
    )
    .build()
```

### Coil 3 in Compose

```kotlin
AsyncImage(
    model = imageUrl,
    contentDescription = null,
    contentScale = ContentScale.Crop,
    modifier = Modifier.fillMaxWidth()
)
```

### Timber initialization

```kotlin
// In Application class
if (BuildConfig.DEBUG) Timber.plant(Timber.DebugTree())

// Usage (never Log.d)
Timber.d("message")
Timber.e(exception, "error context")
```

### DataStore

```kotlin
// Definition
val Context.myDataStore by preferencesDataStore(name = "my_prefs")

// Read
val value: Flow<String> = context.myDataStore.data.map { prefs ->
    prefs[stringPreferencesKey("key")] ?: ""
}

// Write
context.myDataStore.edit { prefs ->
    prefs[stringPreferencesKey("key")] = newValue
}
```

### WorkManager with Hilt

```kotlin
@HiltWorker
class MyWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted params: WorkerParameters,
    private val repository: MyRepository
) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result = try {
        repository.sync()
        Result.success()
    } catch (e: Exception) {
        if (runAttemptCount < 3) Result.retry() else Result.failure()
    }
}
```

---

## detekt Configuration

Add `detekt` to the root `build.gradle.kts` and create a `detekt.yml` at the project root.

### Root `build.gradle.kts` — apply detekt plugin

```kotlin
plugins {
    id("io.gitlab.arturbosch.detekt") version "1.23.8" apply false
}

subprojects {
    apply(plugin = "io.gitlab.arturbosch.detekt")
    detekt {
        config.setFrom(files("$rootDir/detekt.yml"))
        buildUponDefaultConfig = true
    }
}
```

### `detekt.yml` — minimal rule set

```yaml
build:
  maxIssues: 0   # fail build on any violation

complexity:
  LongMethod:
    threshold: 60       # functions longer than 60 lines
  LongParameterList:
    functionThreshold: 6
    constructorThreshold: 7
  ComplexCondition:
    threshold: 4

style:
  MagicNumber:
    active: true
    ignoreNumbers: ['-1', '0', '1', '2']
    ignoreHashCodeFunction: true
    ignorePropertyDeclaration: true
  WildcardImport:
    active: true
  UnusedImports:
    active: true
  ReturnCount:
    max: 3

naming:
  FunctionNaming:
    functionPattern: '[a-z][a-zA-Z0-9]*'
    excludes: ['**/test/**', '**/*Test.kt']  # allow backtick test names
  ClassNaming:
    classPattern: '[A-Z][a-zA-Z0-9]*'
  VariableNaming:
    variablePattern: '[a-z][A-Za-z0-9]*'

potential-bugs:
  LateinitUsage:
    active: true
    excludeAnnotatedProperties: ['Inject', 'VisibleForTesting']
  UnsafeCallOnNullableType:
    active: true   # flags !! usage
```

**Rules:**
- Run `./gradlew detekt` in CI on every PR.
- `maxIssues: 0` — build fails on any unresolved violation.
- Exclude test files from `FunctionNaming` to allow backtick test names (e.g. `` `should ... when ...` ``).
- Add `// detekt:ignore MagicNumber` inline for justified exceptions (e.g. known HTTP codes).
