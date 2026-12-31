plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}

// Single source of truth: repository-root VERSION and BUILD_NUMBER files.
val appVersion = rootProject.file("VERSION").readText().trim()
val appBuildNumber = rootProject.file("BUILD_NUMBER").readText().trim().toInt()

// CI can opt into a project-stable *debug-only* signing key stored in GitHub Secrets.
// Never reuse this key for a production/release build.
val debugKeystorePath = System.getenv("AZKAR_DEBUG_KEYSTORE_PATH")
val debugSigningEnabled = !debugKeystorePath.isNullOrBlank()
val debugSigningConfigured = debugSigningEnabled &&
    rootProject.file(requireNotNull(debugKeystorePath)).isFile &&
    !System.getenv("AZKAR_DEBUG_KEYSTORE_PASSWORD").isNullOrBlank() &&
    !System.getenv("AZKAR_DEBUG_KEY_ALIAS").isNullOrBlank() &&
    !System.getenv("AZKAR_DEBUG_KEY_PASSWORD").isNullOrBlank()
val releaseKeystorePath = System.getenv("AZKAR_KEYSTORE_PATH")
val releaseKeystoreFile = rootProject.file(releaseKeystorePath ?: "azkar-release.jks")
val releaseSigningConfigured = releaseKeystoreFile.isFile && !releaseKeystorePath.isNullOrBlank() &&
    !System.getenv("AZKAR_KEYSTORE_PASSWORD").isNullOrBlank() &&
    !System.getenv("AZKAR_KEY_ALIAS").isNullOrBlank() &&
    !System.getenv("AZKAR_KEY_PASSWORD").isNullOrBlank()
val requestedTasks = gradle.startParameter.taskNames.map { it.lowercase() }
val isCiBuild = System.getenv("CI").equals("true", ignoreCase = true) ||
    System.getenv("GITHUB_ACTIONS").equals("true", ignoreCase = true)
val requestsDebugPackage = requestedTasks.any {
    it.contains("assembledebug") || it.contains("packagedebug") || it.contains("bundledebug")
}
val requestsReleasePackage = requestedTasks.any {
    it.contains("assemblerelease") || it.contains("packagerelease") || it.contains("bundlerelease")
}
if (isCiBuild && requestsDebugPackage && !debugSigningConfigured) {
    throw GradleException("Refusing to publish a Debug APK without the repository's stable AZKAR_DEBUG_KEYSTORE_* signing secret.")
}
if (isCiBuild && requestsReleasePackage && !releaseSigningConfigured) {
    throw GradleException("Refusing to publish a Release APK without the repository's stable AZKAR_KEYSTORE_* signing secret.")
}

android {
    namespace = "ai.bfb.azkar"
    compileSdk = 35

    defaultConfig {
        applicationId = "ai.bfb.azkar"
        minSdk = 26
        targetSdk = 35
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        // Keep the JDK-only Error Prone annotation signature out of the Android test shrinker failure path.
        testProguardFiles("proguard-android-test-rules.pro")
        versionCode = appBuildNumber
        versionName = appVersion
        buildConfigField("String", "APP_VERSION", "\"$appVersion\"")
        buildConfigField("int", "APP_BUILD_NUMBER", appBuildNumber.toString())
        // Ed25519 SubjectPublicKeyInfo (X.509 DER), pinned in the client. The catalog private key stays outside the repository.
    }

    buildFeatures {
        buildConfig = true
    }

    signingConfigs {
        if (debugSigningEnabled) {
            create("debugStable") {
                storeFile = file(requireNotNull(debugKeystorePath))
                storePassword = System.getenv("AZKAR_DEBUG_KEYSTORE_PASSWORD") ?: ""
                keyAlias = System.getenv("AZKAR_DEBUG_KEY_ALIAS") ?: ""
                keyPassword = System.getenv("AZKAR_DEBUG_KEY_PASSWORD") ?: ""
            }
        }
        create("release") {
            storeFile = rootProject.file(System.getenv("AZKAR_KEYSTORE_PATH") ?: "azkar-release.jks")
            storePassword = System.getenv("AZKAR_KEYSTORE_PASSWORD") ?: ""
            keyAlias = System.getenv("AZKAR_KEY_ALIAS") ?: ""
            keyPassword = System.getenv("AZKAR_KEY_PASSWORD") ?: ""
        }
    }

    buildTypes {
        debug {
            // Keep Debug isolated from Release and preserve the stable signing identity.
            // Shrink unused library code (notably the extended Compose icon catalog) so
            // ART does not have to verify an oversized unminified DEX set on first launch.
            applicationIdSuffix = ".debug"
            versionNameSuffix = "-debug"
            // Keep the instrumented debug target unminified. Emulator runs repeatedly
            // fail before test execution when R8 strips Kotlin stdlib file-facade classes
            // (MapsKt/CollectionsKt) from the target APK despite existing keep rules.
            // This is debug/test-only; the release build configuration is unchanged.
            isMinifyEnabled = false
            if (debugSigningEnabled) signingConfig = signingConfigs.getByName("debugStable")
        }
        release {
            signingConfig = signingConfigs.getByName("release")
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

kotlin {
    jvmToolchain(17)
}

dependencies {
    implementation(project(":core-domain"))
    implementation(project(":quran-domain"))
    implementation(project(":quran-data"))
    implementation(project(":quran-reader-ui"))
    // Runtime QVP dependency is supplied by the host; the reusable library compiles against it only.
    implementation(files(rootProject.project(":quran-reader-ui").layout.buildDirectory.file("quran-ws/qvp-android-0.11.0.aar"))
        .builtBy(":quran-reader-ui:downloadQvpAar"))
    implementation(platform("androidx.compose:compose-bom:2024.12.01"))
    implementation("androidx.activity:activity-compose:1.10.0")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.8.7")
    implementation("androidx.core:core-ktx:1.15.0")
    // AndroidX instrumentation starts inside the target process and resolves Kotlin runtime APIs there.
    // Keep stdlib available in the app classloader, not only in the separate androidTest APK.
    implementation("org.jetbrains.kotlin:kotlin-stdlib:2.0.21")
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-extended")
    implementation("androidx.glance:glance-appwidget:1.1.1")
    implementation("androidx.work:work-runtime-ktx:2.10.0")
    // Ed25519 verification is required below Android 13 (API 33).
    implementation("org.bouncycastle:bcprov-jdk18on:1.87")
    // Safe streaming TAR.GZ parsing for the independently signed Madinah page package.
    implementation("org.apache.commons:commons-compress:1.27.1")
    debugImplementation("androidx.compose.ui:ui-tooling")
    testImplementation("junit:junit:4.13.2")
    testImplementation("org.json:json:20240303")
    // AndroidX Test references these annotations while R8 shrinks the instrumented test APK.
    androidTestImplementation("com.google.errorprone:error_prone_annotations:2.36.0")
    // AndroidX Test runner uses Kotlin APIs (e.g. LazyKt) at instrumentation startup.
    androidTestImplementation("org.jetbrains.kotlin:kotlin-stdlib:2.0.21")
    androidTestImplementation("androidx.test:runner:1.6.2")
    androidTestImplementation("androidx.test:core:1.6.1")
    androidTestImplementation("androidx.test.ext:junit:1.2.1")
    androidTestImplementation(platform("androidx.compose:compose-bom:2024.12.01"))
    androidTestImplementation("androidx.compose.ui:ui-test-junit4")
    debugImplementation("androidx.compose.ui:ui-test-manifest")
}
