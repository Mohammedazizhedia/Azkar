import java.io.File
import org.gradle.api.tasks.Copy
import java.net.URL
import java.security.MessageDigest

plugins {
    id("com.android.library")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}

// Pin the official Quran.ws renderer here so both hosts consume one verified artifact.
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
            setRequestProperty("User-Agent", "Azkar-Quran-UI-Build")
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

// Reuse the approved Mushaf frame artwork already maintained by the Azkar host.
val copyApprovedMushafFrame by tasks.registering(Copy::class) {
    from(rootProject.file("androidApp/src/main/res/drawable-nodpi/quran_ornamental_frame_approved.webp"))
    into(layout.buildDirectory.dir("generated/res/quranApprovedFrame/drawable-nodpi"))
}

android {
    namespace = "ai.bfb.azkar.quran.ui"
    compileSdk = 35
    defaultConfig { minSdk = 26 }
    buildFeatures { compose = true }
    sourceSets.getByName("main").res.srcDir(layout.buildDirectory.dir("generated/res/quranApprovedFrame"))
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

tasks.named("preBuild").configure { dependsOn(copyApprovedMushafFrame) }

kotlin { jvmToolchain(17) }

dependencies {
    implementation(project(":quran-domain"))
    compileOnly(qvpAarDependency)
    implementation(platform("androidx.compose:compose-bom:2024.12.01"))
    implementation("androidx.activity:activity-compose:1.10.0")
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.foundation:foundation")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.customview:customview:1.2.0")
    testImplementation(qvpAarDependency)
    testImplementation("junit:junit:4.13.2")
    testImplementation("org.json:json:20240303")
}