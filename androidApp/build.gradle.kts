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

android {
    namespace = "ai.bfb.azkar"
    compileSdk = 35

    defaultConfig {
        applicationId = "ai.bfb.azkar"
        minSdk = 26
        targetSdk = 35
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        versionCode = appBuildNumber
        versionName = appVersion
        buildConfigField("String", "APP_VERSION", "\"$appVersion\"")
        buildConfigField("int", "APP_BUILD_NUMBER", appBuildNumber.toString())
        // Ed25519 SubjectPublicKeyInfo (X.509 DER), pinned in the client. The catalog private key stays outside the repository.
        buildConfigField("String", "QURAN_CATALOG_PUBLIC_KEY_X509", "\"MCowBQYDK2VwAyEAREXC+2Kwqq4uQw4OVHHDscf0g2Ov17P2tGYUWdHWTqI=\"")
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
            // Keep Debug isolated from Release; CI uses a stable debug key only when explicitly provisioned.
            applicationIdSuffix = ".debug"
            versionNameSuffix = "-debug"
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
    implementation(platform("androidx.compose:compose-bom:2024.12.01"))
    implementation("androidx.activity:activity-compose:1.10.0")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.8.7")
    implementation("androidx.core:core-ktx:1.15.0")
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-extended")
    implementation("androidx.glance:glance-appwidget:1.1.1")
    implementation("androidx.work:work-runtime-ktx:2.10.0")
    // Ed25519 verification is required below Android 13 (API 33).
    implementation("org.bouncycastle:bcprov-jdk18on:1.87")
    // Quran.ws source-verified Hafs text and native vector Mushaf page renderer.
    implementation("ws.quran:quran-text:0.1.0")
    implementation("ws.quran:qvp-android:0.3.0")
    debugImplementation("androidx.compose.ui:ui-tooling")
    testImplementation("junit:junit:4.13.2")
    testImplementation("org.json:json:20240303")
    androidTestImplementation("androidx.test:runner:1.6.2")
    androidTestImplementation("androidx.test:core:1.6.1")
    androidTestImplementation("androidx.test.ext:junit:1.2.1")
}
