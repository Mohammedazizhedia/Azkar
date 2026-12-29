import java.io.File
import java.net.URL
import java.security.MessageDigest

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}

// Pin the official Quran.ws Android renderer release asset; verify bytes before compilation.
val qvpAarFile = layout.buildDirectory.file("quran-ws/qvp-android-0.11.0.aar")
val qvpAarSha256 = "3205091a23a0d4b722c939424e9835957456ad82283096b2a3de43c7a8679393"
val qvpAarUrl = "https://github.com/quran-ws/quran-engine/releases/download/v0.11.0/qvp-android-0.11.0.aar"

fun sha256Hex(file: File): String =
    MessageDigest.getInstance("SHA-256").digest(file.readBytes())
        .joinToString("") { "%02x".format(it) }

val downloadQvpAar by tasks.registering {
    val output = qvpAarFile.get().asFile
    outputs.file(output)
    outputs.upToDateWhen { output.isFile && sha256Hex(output) == qvpAarSha256 }
    doLast {
        output.parentFile.mkdirs()
        val temporary = File(output.parentFile, output.name + ".part")
        temporary.delete()
        val connection = URL(qvpAarUrl).openConnection().apply {
            connectTimeout = 20_000
            readTimeout = 90_000
            setRequestProperty("User-Agent", "Azkar-Android-Build")
        }
        connection.getInputStream().use { input ->
            temporary.outputStream().use { sink -> input.copyTo(sink) }
        }
        val actual = sha256Hex(temporary)
        check(actual == qvpAarSha256) {
            "Quran.ws QVP AAR SHA-256 mismatch: expected $qvpAarSha256, got $actual"
        }
        if (output.exists()) check(output.delete()) { "Could not replace stale QVP AAR." }
        check(temporary.renameTo(output)) { "Could not atomically place verified QVP AAR." }
    }
}
val qvpAarDependency = files(qvpAarFile).builtBy(downloadQvpAar)

// Single source of truth: repository-root VERSION and BUILD_NUMBER files.
val appVersion = rootProject.file("VERSION").readText().trim()
val appBuildNumber = rootProject.file("BUILD_NUMBER").readText().trim().toInt()

// CI can opt into a project-stable *debug-only* signing key stored in GitHub Secrets.
// Never reuse this key for a production/release build.
val debugKeystorePath = System.getenv("AZKAR_DEBUG_KEYSTORE_PATH")
val debugSigningEnabled = !debugKeystorePath.isNullOrBlank()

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
        buildConfigField("String", "QURAN_CATALOG_PUBLIC_KEY_X509", "\"MCowBQYDK2VwAyEAQwz5zTEhGNYF17xskvsN+bKYJtlBOa+d5nTOfhq197Q=\"")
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
    // Quran.ws source-verified Hafs text and native vector Mushaf page renderer.
    implementation("ws.quran:quran-text:0.1.0")
    implementation(qvpAarDependency)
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
