---
name: android-setting-up-project
description: Bootstraps a new Android Kotlin project from scratch with multi-module architecture, Hilt DI, Jetpack Compose navigation, Retrofit networking, base theme, SessionManager, and analytics scaffold. Use when starting a new project, setting up project structure, scaffolding a new Android app, or when the user says 'create a new project', 'start a new app', or 'set up project structure'.
---

# Setting Up a Project

Generate in this order — each step builds on the previous.

## Project structure

```
<root>/
├── app/                        → @HiltAndroidApp, MainActivity, AppNavGraph
├── core/
│   ├── common/                 → Theme, shared composables, routes, utils
│   ├── model/                  → Pure Kotlin DTOs and domain models
│   ├── data/                   → Repositories, SessionManager, DataStores, DI
│   └── network/                → Retrofit services, interceptors
├── feature/<name>/             → Feature UI + ViewModel (one per feature)
├── gradle/
│   └── libs.versions.toml
├── settings.gradle.kts
└── build.gradle.kts
```

For full `libs.versions.toml`, module `build.gradle.kts` templates, and feature module scaffold, read [reference.md](reference.md).

---

## Step 1 — `settings.gradle.kts`

```kotlin
pluginManagement {
    repositories { google(); mavenCentral(); gradlePluginPortal() }
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories { google(); mavenCentral() }
}
rootProject.name = "MyApp"
include(":app", ":core:common", ":core:model", ":core:data", ":core:network")
// Add feature modules: include(":feature:home")
```

---

## Step 2 — Application class

```kotlin
@HiltAndroidApp
class MyApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        if (BuildConfig.DEBUG) Timber.plant(Timber.DebugTree())
    }
}
```

`AndroidManifest.xml`: `android:name=".MyApplication"`, `android:allowBackup="false"`.

---

## Step 3 — MainActivity

> **REQUIRED:** Read and apply `skills/android-system-ui/SKILL.md` here. Every Activity must call `enableEdgeToEdge()` before `setContent` and every screen must consume Scaffold `paddingValues`. Skipping this causes content to render behind status bar and navigation bar.

```kotlin
import androidx.activity.enableEdgeToEdge

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()  // MUST be before setContent — see android-system-ui skill
        setContent {
            MyAppTheme {
                val navController = rememberNavController()
                AppNavGraph(navController = navController)
            }
        }
    }
}
```

---

## Step 4 — Root NavGraph

```kotlin
@Composable
fun AppNavGraph(navController: NavHostController) {
    NavHost(navController = navController, startDestination = "splash") {
        // Register feature nav graphs here:
        // authNavGraph(navController)
        // homeNavGraph(navController)
    }
}
```

---

## Step 5 — Base theme (`core/common/`)

```kotlin
object AppColors {
    val Primary = Color(0xFFD9008D)
    val PrimaryText = Color(0xFF161021)
    val SecondaryText = Color(0xFF665E75)
    val HintText = Color(0xFFA7A1B2)
    val Surface = Color(0xFFFAF9FC)
    val Stroke = Color(0xFFE8E4F0)
}

@Composable
fun MyAppTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = lightColorScheme(primary = AppColors.Primary, background = AppColors.Surface),
        content = content,
    )
}
```

---

## Step 6 — Network module (`core/network/`)

```kotlin
@Module @InstallIn(SingletonComponent::class)
object NetworkModule {
    @Provides @Singleton
    fun provideOkHttpClient(): OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .apply { if (BuildConfig.DEBUG) addInterceptor(HttpLoggingInterceptor().apply { level = Level.BODY }) }
        .build()

    @Provides @Singleton
    fun provideRetrofit(client: OkHttpClient): Retrofit = Retrofit.Builder()
        .baseUrl(BuildConfig.BASE_URL)
        .client(client)
        .addConverterFactory(Json { ignoreUnknownKeys = true }.asConverterFactory("application/json".toMediaType()))
        .build()
}
```

`BASE_URL` in `local.properties` → surfaced via `BuildConfig`. Never hardcode.

---

## Step 7 — Analytics scaffold (`core/data/`)

```kotlin
interface AnalyticsTracker {
    fun track(eventName: String, key: String = "", properties: Map<String, Any> = emptyMap())
}

class ScreenContextHolder @Inject constructor() {
    var pageName = ""; var flow = ""; var funnelStep = ""
    fun update(pageName: String, flow: String, funnelStep: String) {
        this.pageName = pageName; this.flow = flow; this.funnelStep = funnelStep
    }
}

// Empty constants files — fill as screens are built
object Events { /* const val SPLASH_PAGE_LOADED = "splash_page_loaded" */ }
object ScreenNames { /* const val SPLASH = "splash" */ }
object Flows { /* const val ONBOARDING = "onboarding" */ }
object FunnelSteps { /* const val ONBOARDING = "onboarding" */ }
```

---

## Step 8 — SessionManager (`core/data/`)

```kotlin
class SessionManager @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    // Prefer DataStore for new projects over SharedPreferences
    private val prefs = context.getSharedPreferences("session", Context.MODE_PRIVATE)

    var authToken: String?
        get() = prefs.getString("auth_token", null)
        set(value) = prefs.edit().putString("auth_token", value).apply()

    var accountId: Long
        get() = prefs.getLong("account_id", 0L)
        set(value) = prefs.edit().putLong("account_id", value).apply()

    fun clearSession() = prefs.edit().clear().apply()
}
```

---

## Step 9 — Room Database module (`core/database/`)

Build the database module before any feature screens — screens have nothing to render without it.

```kotlin
// AppDatabase.kt in core/database/
@Database(
    entities = [
        TaskEntity::class,
        WalletEntity::class,
        PendingActionEntity::class,
        // Add all base entities here
    ],
    version = 1,
    exportSchema = true
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun taskDao(): TaskDao
    abstract fun walletDao(): WalletDao
    abstract fun pendingActionDao(): PendingActionDao
}

// DatabaseModule.kt — Hilt provision
@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideAppDatabase(@ApplicationContext context: Context): AppDatabase =
        Room.databaseBuilder(context, AppDatabase::class.java, "app.db")
            // Replace with explicit migrations before production — never use destructive migration in prod
            .fallbackToDestructiveMigration()
            .build()

    @Provides
    fun provideTaskDao(db: AppDatabase): TaskDao = db.taskDao()

    @Provides
    fun provideWalletDao(db: AppDatabase): WalletDao = db.walletDao()

    @Provides
    fun providePendingActionDao(db: AppDatabase): PendingActionDao = db.pendingActionDao()
}
```

**Rule:** Build the `AppDatabase` module and wire all DAOs in `DatabaseModule` before writing any feature screen. Screens depend on DAOs for cache-first rendering.

---

## Step 10 — Security baseline

### Network security config (`res/xml/network_security_config.xml`)

```xml
<?xml version="1.0" encoding="utf-8"?>
<network-security-config>
    <base-config cleartextTrafficPermitted="false">
        <trust-anchors>
            <certificates src="system" />
        </trust-anchors>
    </base-config>
    <!-- Allow cleartext only for debug builds (remove in release) -->
    <debug-overrides>
        <trust-anchors>
            <certificates src="system" />
            <certificates src="user" />
        </trust-anchors>
    </debug-overrides>
</network-security-config>
```

### `AndroidManifest.xml` — reference network security config

```xml
<application
    android:networkSecurityConfig="@xml/network_security_config"
    android:allowBackup="false"
    android:debuggable="false"
    ...>
```

### API key security rule

All API keys and secrets must live in `local.properties` (gitignored), surfaced to code via `BuildConfig`. Never commit secrets to source control.

```
# local.properties (gitignored)
BASE_URL=https://api.example.com/
API_KEY=your_secret_key
```

```kotlin
// build.gradle.kts — read from local.properties
val localProperties = java.util.Properties().apply {
    load(rootProject.file("local.properties").inputStream())
}
buildConfigField("String", "BASE_URL", "\"${localProperties["BASE_URL"]}\"")
buildConfigField("String", "API_KEY", "\"${localProperties["API_KEY"]}\"")
```

### LeakCanary — debug only

```kotlin
// build.gradle.kts
debugImplementation("com.squareup.leakcanary:leakcanary-android:2.14")
```

LeakCanary installs itself automatically — no code needed. It only runs in debug builds.

---

## Setup checklist

- [ ] `libs.versions.toml` with all dependencies
- [ ] `settings.gradle.kts` declares all modules
- [ ] `@HiltAndroidApp` on Application
- [ ] `@AndroidEntryPoint` on MainActivity
- [ ] Root `AppNavGraph` wired into `setContent`
- [ ] Base theme in `core/common/`
- [ ] `NetworkModule` with timeouts + `BASE_URL` from `BuildConfig`
- [ ] `SessionManager` in `core/data/`
- [ ] `AnalyticsTracker`, `ScreenContextHolder`, `Events`, `ScreenNames`, `Flows`, `FunnelSteps` scaffolded
- [ ] Room `AppDatabase` in `core/database/`
- [ ] `DatabaseModule` providing all DAOs
- [ ] `network_security_config.xml` with `cleartextTrafficPermitted="false"`
- [ ] `.gitignore` covers `build/`, `.gradle/`, `local.properties`, `*.keystore`
- [ ] `LeakCanary` as `debugImplementation` only
- [ ] OkHttp logging as `debugImplementation` only
- [ ] `enableEdgeToEdge()` called in MainActivity before `setContent` (per `android-system-ui` skill)
- [ ] Every screen uses Scaffold with consumed `paddingValues` — content never behind system bars
