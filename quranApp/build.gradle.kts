plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}

val appVersion = rootProject.file("VERSION").readText().trim()
val appBuildNumber = rootProject.file("BUILD_NUMBER").readText().trim().toInt()

android {
    namespace = "ai.bfb.azkar.quran.standalone"
    compileSdk = 35
    buildFeatures { compose = true }
    defaultConfig {
        applicationId = "ai.bfb.azkar.quran.standalone"
        minSdk = 26
        targetSdk = 35
        versionCode = appBuildNumber
        versionName = appVersion
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

kotlin { jvmToolchain(17) }

dependencies {
    implementation(project(":quran-domain"))
    implementation(project(":quran-data"))
    implementation(project(":quran-reader-ui"))
    implementation(
        files(rootProject.project(":quran-reader-ui").layout.buildDirectory.file("quran-ws/qvp-android-0.11.0.aar"))
            .builtBy(rootProject.project(":quran-reader-ui").tasks.named("downloadQvpAar"))
    )
    implementation(platform("androidx.compose:compose-bom:2024.12.01"))
    implementation("androidx.activity:activity-compose:1.10.0")
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.foundation:foundation")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.work:work-runtime-ktx:2.10.0")
    implementation("androidx.core:core-ktx:1.15.0")
}
