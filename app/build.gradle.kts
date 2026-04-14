plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.hilt)
    alias(libs.plugins.ksp)
    id("com.google.gms.google-services")
    id("com.google.firebase.crashlytics")
}

android {
    namespace = "com.wiom.csp"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.wiom.csp"
        minSdk = 23
        targetSdk = 35
        versionCode = 1
        versionName = "1.0.0"
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }

    signingConfigs {
        getByName("debug") {
            // Uses default debug keystore
        }
        // Release signing — reads from env vars. Team provides keystore file.
        // Uncomment when keystore is available:
        // create("release") {
        //     storeFile = file(System.getenv("WIOM_KEYSTORE_PATH") ?: "debug.keystore")
        //     storePassword = System.getenv("WIOM_KEYSTORE_PASSWORD") ?: ""
        //     keyAlias = System.getenv("WIOM_KEY_ALIAS") ?: ""
        //     keyPassword = System.getenv("WIOM_KEY_PASSWORD") ?: ""
        // }
    }

    flavorDimensions += "environment"
    productFlavors {
        create("staging") {
            dimension = "environment"
            applicationIdSuffix = ".staging"
            versionNameSuffix = "-staging"
            buildConfigField("String", "BASE_URL", "\"https://csp-gateway-service-qa.i2e1agents.in/\"")
            buildConfigField("String", "ENVIRONMENT", "\"staging\"")
        }
        create("prod") {
            dimension = "environment"
            buildConfigField("String", "BASE_URL", "\"https://csp-gateway-service.i2e1agents.in/\"")
            buildConfigField("String", "ENVIRONMENT", "\"prod\"")
        }
        create("mock") {
            dimension = "environment"
            // Same suffix as staging so the same google-services.json applies.
            applicationIdSuffix = ".staging"
            versionNameSuffix = "-mock"
            // Mock always uses the staging gateway so auth and Firebase work.
            buildConfigField("String", "BASE_URL", "\"https://csp-gateway-service-qa.i2e1agents.in/\"")
            buildConfigField("String", "ENVIRONMENT", "\"mock\"")
        }
    }

    buildTypes {
        debug {
            isMinifyEnabled = false
            signingConfig = signingConfigs.getByName("debug")
            // Debug always hits QA — overrides any flavor's BASE_URL
            buildConfigField("String", "BASE_URL", "\"https://csp-gateway-service-qa.i2e1agents.in/\"")
        }
        release {
            isMinifyEnabled = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            // signingConfig = signingConfigs.getByName("release") // Uncomment when keystore available
        }
    }

    packaging {
        resources {
            // JSch (0.2.16) and jspecify both ship META-INF/versions/9/OSGI-INF/MANIFEST.MF.
            // Exclude duplicates so the merged APK build doesn't fail.
            excludes += "META-INF/versions/9/OSGI-INF/MANIFEST.MF"
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }
}

dependencies {
    implementation(project(":core:common"))
    implementation(project(":core:model"))
    implementation(project(":core:data"))
    implementation(project(":core:network"))
    implementation(project(":core:logging"))
    implementation(libs.clevertap.android.sdk)
    implementation(project(":core:database"))
    implementation(project(":feature:home"))
    implementation(project(":feature:netbox"))
    implementation(project(":feature:wallet"))
    implementation(project(":feature:auth"))
    implementation(project(":feature:my-team"))
    implementation(project(":feature:sla"))
    implementation(project(":feature:settings"))
    implementation(project(":feature:policies"))
    implementation(project(":feature:support"))
    implementation(project(":feature:installation"))
    implementation(project(":feature:pickup"))
    implementation(project(":feature:recharge"))

    implementation(platform(libs.compose.bom))
    implementation(libs.compose.ui)
    implementation(libs.compose.material3)
    implementation(libs.compose.material.icons.extended)
    implementation(libs.compose.ui.tooling.preview)
    debugImplementation(libs.compose.ui.tooling)

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(libs.lifecycle.runtime.compose)
    implementation(libs.lifecycle.viewmodel.compose)
    implementation(libs.navigation.compose)
    implementation(libs.hilt.android)
    implementation(libs.hilt.navigation.compose)
    ksp(libs.hilt.compiler)

    implementation(libs.timber)

    // Firebase — Crashlytics + Analytics + Messaging
    implementation(platform(libs.firebase.bom))
    implementation(libs.firebase.crashlytics)
    implementation(libs.firebase.analytics)
    implementation(libs.firebase.messaging)

    testImplementation(libs.junit)
    testImplementation(libs.mockk)
    testImplementation(libs.turbine)
    testImplementation(libs.kotlinx.coroutines.test)
}

// Pre-flight checks — runs automatically before every assembleDebug
tasks.register("preFlightCheck") {
    group = "verification"
    description = "Checks for hardcoded Hindi, empty lambdas, missing label keys, raw colors"

    doLast {
        val rootDir = rootProject.projectDir
        val featureDir = File(rootDir, "feature")
        val assetsDir = File(rootDir, "app/src/main/assets")

        if (!featureDir.exists()) {
            println("PREFLIGHT: feature/ dir not found — skipping")
            return@doLast
        }

        var failures = 0

        // 1. Hardcoded Hindi/Devanagari strings in UI code
        println("\n=== CHECK 1: Hardcoded Hindi in UI composables ===")
        val hindiPattern = Regex(""""[^"]*[\u0900-\u097F][^"]*"""")
        featureDir.walkTopDown()
            .filter { it.extension == "kt"
                && !it.name.contains("MockData")
                && !it.name.contains("Mock")
                && !it.name.contains("ViewModel") }
            .forEach { file ->
                file.readLines().forEachIndexed { index, line ->
                    val trimmed = line.trim()
                    if (hindiPattern.containsMatchIn(line)
                        && !line.contains("WiomLabels")
                        && !trimmed.startsWith("//")
                        && !trimmed.startsWith("*")
                        && !trimmed.startsWith("import")
                        && !trimmed.startsWith("package")) {
                        println("  FAIL: ${file.relativeTo(rootDir)}:${index + 1} → ${trimmed.take(120)}")
                        failures++
                    }
                }
            }
        if (failures == 0) println("  PASS")

        // 2. Empty action lambdas on click handlers
        val prevFailures = failures
        println("\n=== CHECK 2: Empty action lambdas ===")
        val emptyLambdaPattern = Regex("""on\w+Click\s*=\s*\{\s*\}|on\w+Submit\s*=\s*\{\s*\}|on\w+Assign\s*=\s*\{\s*\}""")
        featureDir.walkTopDown()
            .filter { it.extension == "kt" }
            .forEach { file ->
                file.readLines().forEachIndexed { index, line ->
                    if (emptyLambdaPattern.containsMatchIn(line)) {
                        println("  FAIL: ${file.relativeTo(rootDir)}:${index + 1} → $line")
                        failures++
                    }
                }
            }
        if (failures == prevFailures) println("  PASS")

        // 3. Label key verification
        val prevFailures3 = failures
        println("\n=== CHECK 3: Label keys exist in JSON ===")
        val labelKeyPattern = Regex("""WiomLabels\.(?:get|format)\("([^"]+)"""")
        val allKeys = mutableSetOf<String>()
        featureDir.walkTopDown()
            .filter { it.extension == "kt" }
            .forEach { file ->
                file.readLines().forEach { line ->
                    labelKeyPattern.findAll(line).forEach { match ->
                        allKeys.add(match.groupValues[1])
                    }
                }
            }
        val jsonKeys = mutableSetOf<String>()
        assetsDir.listFiles()
            ?.filter { it.name.endsWith("_hi_en.json") }
            ?.forEach { file ->
                val keyPattern = Regex(""""([^"]+)"\s*:\s*\{""")
                file.readLines().forEach { line ->
                    keyPattern.findAll(line).forEach { match ->
                        jsonKeys.add(match.groupValues[1])
                    }
                }
            }
        allKeys.forEach { key ->
            if (key !in jsonKeys) {
                println("  MISSING: $key")
                failures++
            }
        }
        if (failures == prevFailures3) println("  PASS")

        // 4. Raw hex colors in screen/content files
        val prevFailures4 = failures
        println("\n=== CHECK 4: Raw hex colors ===")
        val rawColorPattern = Regex("""Color\(0x""")
        featureDir.walkTopDown()
            .filter { it.extension == "kt" && (it.name.contains("Screen") || it.name.contains("Content") || it.name.contains("Drilldown")) }
            .forEach { file ->
                file.readLines().forEachIndexed { index, line ->
                    if (rawColorPattern.containsMatchIn(line)) {
                        println("  FAIL: ${file.relativeTo(rootDir)}:${index + 1} → $line")
                        failures++
                    }
                }
            }
        if (failures == prevFailures4) println("  PASS")

        println("\n=== PREFLIGHT RESULT: ${if (failures == 0) "ALL PASS ✓" else "$failures FAILURES ✗"} ===\n")

        if (failures > 0) {
            throw GradleException("Pre-flight check failed with $failures issues. Fix before building.")
        }
    }
}

afterEvaluate {
    tasks.matching { it.name.startsWith("assemble") && it.name.contains("Debug") }.configureEach {
        dependsOn("preFlightCheck")
    }
}
