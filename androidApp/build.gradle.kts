plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}

// Single source of truth: repository-root VERSION and BUILD_NUMBER files.
val appVersion = rootProject.file("VERSION").readText().trim()
val appBuildNumber = rootProject.file("BUILD_NUMBER").readText().trim().toInt()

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
        // Ed25519 SubjectPublicKeyInfo (X.509 DER), pinned in the client. Private signing key must remain in CI secrets.
        buildConfigField("String", "QURAN_CATALOG_PUBLIC_KEY_X509", "\"MCowBQYDK2VwAyEAREXC+2Kwqq4uQw4OVHHDscf0g2Ov17P2tGYUWdHWTqI=\"")
    }

    buildFeatures {
        buildConfig = true
    }

    signingConfigs {
        create("release") {
            storeFile = rootProject.file(System.getenv("AZKAR_KEYSTORE_PATH") ?: "azkar-release.jks")
            storePassword = System.getenv("AZKAR_KEYSTORE_PASSWORD") ?: ""
            keyAlias = System.getenv("AZKAR_KEY_ALIAS") ?: ""
            keyPassword = System.getenv("AZKAR_KEY_PASSWORD") ?: ""
        }
    }

    buildTypes {
        debug {
            // Keep Debug isolated from Release until signing continuity is verified.
            applicationIdSuffix = ".debug"
            versionNameSuffix = "-debug"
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
    // Ed25519 verification is required below Android 13 (API 33), where the platform provider lacks it.
    implementation("org.bouncycastle:bcprov-jdk18on:1.87")
    debugImplementation("androidx.compose.ui:ui-tooling")
    testImplementation("junit:junit:4.13.2")
    testImplementation("org.json:json:20240303")
    androidTestImplementation("androidx.test:runner:1.6.2")
    androidTestImplementation("androidx.test:core:1.6.1")
    androidTestImplementation("androidx.test.ext:junit:1.2.1")
}
