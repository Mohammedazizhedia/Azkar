// Transient Maven 429/5xx retry and bounded Gradle worker policy live in .github/workflows/build-android.yml.
pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        // Google-hosted Maven Central mirror reduces dependence on a single
        // rate-limited Central endpoint; Maven Central remains the fallback.
        maven {
            name = "MavenCentralGoogleMirror"
            url = uri("https://maven-central.storage-download.googleapis.com/maven2/")
        }
        mavenCentral()
    }
}
rootProject.name = "Azkar"
include(":core-domain", ":androidApp")
