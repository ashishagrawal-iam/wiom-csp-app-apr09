# Setting Up a Project — Reference

## Full `libs.versions.toml`

```toml
[versions]
agp                          = "8.7.3"
kotlin                       = "2.1.21"
ksp                          = "2.1.21-2.0.1"
compileSdk                   = "35"
minSdk                       = "23"
targetSdk                    = "35"
composeBom                   = "2025.05.01"
coreKtx                      = "1.16.0"
lifecycle                    = "2.10.0"
activityCompose              = "1.12.0"
navigationCompose            = "2.9.0"
datastore                    = "1.1.4"
hiltNavigationCompose        = "1.3.0"
hilt                         = "2.56.2"
retrofit                     = "3.0.0"
okhttp                       = "4.12.0"
kotlinxSerializationJson     = "1.8.1"
kotlinxCoroutines            = "1.10.2"
coil                         = "3.2.0"
timber                       = "5.0.1"
junit                        = "4.13.2"
mockk                        = "1.14.2"
turbine                      = "1.2.0"

[libraries]
androidx-core-ktx                  = { module = "androidx.core:core-ktx",                                   version.ref = "coreKtx" }
androidx-activity-compose          = { module = "androidx.activity:activity-compose",                        version.ref = "activityCompose" }
compose-bom                        = { module = "androidx.compose:compose-bom",                              version.ref = "composeBom" }
compose-ui                         = { module = "androidx.compose.ui:ui" }
compose-ui-tooling                 = { module = "androidx.compose.ui:ui-tooling" }
compose-ui-tooling-preview         = { module = "androidx.compose.ui:ui-tooling-preview" }
compose-material3                  = { module = "androidx.compose.material3:material3" }
compose-material-icons-extended    = { module = "androidx.compose.material:material-icons-extended" }
lifecycle-runtime-compose          = { module = "androidx.lifecycle:lifecycle-runtime-compose",              version.ref = "lifecycle" }
lifecycle-viewmodel-compose        = { module = "androidx.lifecycle:lifecycle-viewmodel-compose",            version.ref = "lifecycle" }
navigation-compose                 = { module = "androidx.navigation:navigation-compose",                    version.ref = "navigationCompose" }
datastore-preferences              = { module = "androidx.datastore:datastore-preferences",                  version.ref = "datastore" }
hilt-android                       = { module = "com.google.dagger:hilt-android",                           version.ref = "hilt" }
hilt-compiler                      = { module = "com.google.dagger:hilt-compiler",                          version.ref = "hilt" }
hilt-navigation-compose            = { module = "androidx.hilt:hilt-navigation-compose",                    version.ref = "hiltNavigationCompose" }
retrofit                           = { module = "com.squareup.retrofit2:retrofit",                           version.ref = "retrofit" }
retrofit-kotlinx-serialization     = { module = "com.squareup.retrofit2:converter-kotlinx-serialization",   version.ref = "retrofit" }
okhttp                             = { module = "com.squareup.okhttp3:okhttp",                              version.ref = "okhttp" }
okhttp-logging                     = { module = "com.squareup.okhttp3:logging-interceptor",                 version.ref = "okhttp" }
kotlinx-coroutines-android         = { module = "org.jetbrains.kotlinx:kotlinx-coroutines-android",         version.ref = "kotlinxCoroutines" }
kotlinx-coroutines-test            = { module = "org.jetbrains.kotlinx:kotlinx-coroutines-test",            version.ref = "kotlinxCoroutines" }
kotlinx-serialization-json         = { module = "org.jetbrains.kotlinx:kotlinx-serialization-json",         version.ref = "kotlinxSerializationJson" }
coil-compose                       = { module = "io.coil-kt.coil3:coil-compose",                            version.ref = "coil" }
coil-network-okhttp                = { module = "io.coil-kt.coil3:coil-network-okhttp",                     version.ref = "coil" }
timber                             = { module = "com.jakewharton.timber:timber",                             version.ref = "timber" }
junit                              = { module = "junit:junit",                                               version.ref = "junit" }
mockk                              = { module = "io.mockk:mockk",                                            version.ref = "mockk" }
turbine                            = { module = "app.cash.turbine:turbine",                                  version.ref = "turbine" }

[plugins]
android-application  = { id = "com.android.application",                   version.ref = "agp" }
android-library      = { id = "com.android.library",                       version.ref = "agp" }
kotlin-android       = { id = "org.jetbrains.kotlin.android",              version.ref = "kotlin" }
kotlin-serialization = { id = "org.jetbrains.kotlin.plugin.serialization", version.ref = "kotlin" }
kotlin-compose       = { id = "org.jetbrains.kotlin.plugin.compose",       version.ref = "kotlin" }
hilt                 = { id = "com.google.dagger.hilt.android",            version.ref = "hilt" }
ksp                  = { id = "com.google.devtools.ksp",                   version.ref = "ksp" }
```

---

## Feature module `build.gradle.kts`

```kotlin
plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.hilt)
    alias(libs.plugins.ksp)
}

android {
    namespace = "<package>.feature.<name>"
    compileSdk = 35
    defaultConfig { minSdk = 23 }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

dependencies {
    implementation(project(":core:common"))
    implementation(project(":core:data"))
    implementation(project(":core:model"))

    implementation(platform(libs.compose.bom))
    implementation(libs.compose.ui)
    implementation(libs.compose.material3)
    implementation(libs.lifecycle.viewmodel.compose)
    implementation(libs.lifecycle.runtime.compose)
    implementation(libs.navigation.compose)
    implementation(libs.hilt.android)
    implementation(libs.hilt.navigation.compose)
    ksp(libs.hilt.compiler)

    testImplementation(libs.junit)
    testImplementation(libs.mockk)
    testImplementation(libs.turbine)
    testImplementation(libs.kotlinx.coroutines.test)
}
```

---

## Feature module directory structure

```
feature/<name>/
├── build.gradle.kts
└── src/
    ├── main/java/<package>/feature/<name>/
    │   ├── navigation/
    │   │   ├── <Name>NavGraph.kt
    │   │   └── <Name>Routes.kt
    │   ├── ui/
    │   │   ├── <Name>Screen.kt
    │   │   └── <Name>UiState.kt
    │   └── viewmodel/
    │       └── <Name>ViewModel.kt
    └── test/java/<package>/feature/<name>/
        └── viewmodel/
            └── <Name>ViewModelTest.kt
```

---

## `.gitignore`

```
*.apk
*.aab
build/
**/build/
.gradle/
local.properties
*.keystore
.idea/
*.iml
.DS_Store

# Claude Code
.claude/settings.local.json
.claude/worktrees/
```
