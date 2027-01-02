import java.net.URL
import java.security.MessageDigest
import java.nio.file.Files
import java.nio.file.StandardCopyOption

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}

val appVersion = rootProject.file("VERSION").readText().trim()
val appBuildNumber = rootProject.file("BUILD_NUMBER").readText().trim().toInt()

// Match the host app's signing identity sources. Debug and release remain separate
// install tracks, but each track keeps one stable certificate across updates.
val debugKeystorePath = System.getenv("QURAN_DEBUG_KEYSTORE_PATH")
val debugSigningEnabled = !debugKeystorePath.isNullOrBlank()
val debugSigningConfigured = debugSigningEnabled &&
    rootProject.file(requireNotNull(debugKeystorePath)).isFile &&
    !System.getenv("QURAN_DEBUG_KEYSTORE_PASSWORD").isNullOrBlank() &&
    !System.getenv("QURAN_DEBUG_KEY_ALIAS").isNullOrBlank() &&
    !System.getenv("QURAN_DEBUG_KEY_PASSWORD").isNullOrBlank()
val releaseKeystorePath = System.getenv("QURAN_KEYSTORE_PATH")
val releaseKeystoreFile = rootProject.file(releaseKeystorePath ?: "azkar-release.jks")
val releaseSigningConfigured = releaseKeystoreFile.isFile && !releaseKeystorePath.isNullOrBlank() &&
    !System.getenv("QURAN_KEYSTORE_PASSWORD").isNullOrBlank() &&
    !System.getenv("QURAN_KEY_ALIAS").isNullOrBlank() &&
    !System.getenv("QURAN_KEY_PASSWORD").isNullOrBlank()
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
    throw GradleException("Refusing to publish a Debug APK without the repository's stable QURAN_DEBUG_KEYSTORE_* signing secret.")
}
if (isCiBuild && requestsReleasePackage && !releaseSigningConfigured) {
    throw GradleException("Refusing to publish a Release APK without the repository's stable QURAN_KEYSTORE_* signing secret.")
}

android {
    namespace = "ai.bfb.azkar.quran.standalone"
    compileSdk = 35
    buildFeatures { compose = true }
    packaging {
        resources {
            excludes += "/META-INF/versions/9/OSGI-INF/MANIFEST.MF"
        }
    }
    defaultConfig {
        applicationId = "ai.bfb.azkar.quran.standalone"
        minSdk = 26
        targetSdk = 35
        versionCode = appBuildNumber
        versionName = appVersion
    }
    signingConfigs {
        if (debugSigningEnabled) {
            create("debugStable") {
                storeFile = file(requireNotNull(debugKeystorePath))
                storePassword = System.getenv("QURAN_DEBUG_KEYSTORE_PASSWORD") ?: ""
                keyAlias = System.getenv("QURAN_DEBUG_KEY_ALIAS") ?: ""
                keyPassword = System.getenv("QURAN_DEBUG_KEY_PASSWORD") ?: ""
            }
        }
        create("release") {
            storeFile = rootProject.file(System.getenv("QURAN_KEYSTORE_PATH") ?: "azkar-release.jks")
            storePassword = System.getenv("QURAN_KEYSTORE_PASSWORD") ?: ""
            keyAlias = System.getenv("QURAN_KEY_ALIAS") ?: ""
            keyPassword = System.getenv("QURAN_KEY_PASSWORD") ?: ""
        }
    }

    buildTypes {
        debug {
            // Preserve the installed standalone Quran package identity.
            if (debugSigningEnabled) signingConfig = signingConfigs.getByName("debugStable")
        }
        release {
            signingConfig = signingConfigs.getByName("release")
            isMinifyEnabled = false
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

kotlin { jvmToolchain(17) }

val tasmeeOrtAar = layout.buildDirectory.file("tasmee-ort/onnxruntime-android-arm64.aar")
val downloadTasmeeOrtAar = tasks.register("downloadPinnedTasmeeOrtAar") {
    outputs.file(tasmeeOrtAar)
    outputs.upToDateWhen { false }
    doLast {
        val destination = tasmeeOrtAar.get().asFile
        destination.parentFile.mkdirs()
        val temporary = File(destination.parentFile, destination.name + ".part")
        temporary.delete()
        val connection = URL(
            "https://github.com/Mohammedazizhedia/Azkar/releases/download/tasmee-asr-package-v1.1.0/tasmee-onnxruntime-android-arm64.aar"
        ).openConnection().apply {
            connectTimeout = 30_000
            readTimeout = 120_000
        }
        connection.getInputStream().use { input ->
            temporary.outputStream().buffered().use { output -> input.copyTo(output) }
        }
        val expectedSize = 4_422_521L
        val expectedSha256 = "959ead804315e79c63bd2fe85a832013dff0a858278c85e9bb0991f14c15edad"
        check(temporary.isFile && temporary.length() == expectedSize) {
            "Pinned ONNX Runtime AAR size mismatch."
        }
        val digest = MessageDigest.getInstance("SHA-256")
            .digest(temporary.readBytes())
            .joinToString("") { "%02x".format(it) }
        check(digest == expectedSha256) { "Pinned ONNX Runtime AAR SHA-256 mismatch." }
        Files.move(
            temporary.toPath(),
            destination.toPath(),
            StandardCopyOption.REPLACE_EXISTING,
            StandardCopyOption.ATOMIC_MOVE
        )
    }
}

dependencies {
    implementation(files(tasmeeOrtAar).builtBy(downloadTasmeeOrtAar))
    implementation(project(":quran-domain"))
    implementation(project(":quran-data"))
    implementation(project(":quran-reader-ui"))
    implementation(
        files(rootProject.project(":quran-reader-ui").layout.buildDirectory.file("quran-ws/qvp-android-0.11.0.aar"))
            .builtBy(":quran-reader-ui:downloadQvpAar")
    )
    implementation(platform("androidx.compose:compose-bom:2024.12.01"))
    implementation("androidx.activity:activity-compose:1.10.0")
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.foundation:foundation")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.work:work-runtime-ktx:2.10.0")
    implementation("androidx.core:core-ktx:1.15.0")
}
