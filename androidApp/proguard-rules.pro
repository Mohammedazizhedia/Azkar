# Keep Kotlin runtime APIs used by AndroidJUnitRunner and instrumentation tests.
# R8 sees the app and test APKs as separate programs, so test-only references
# do not keep these runtime classes in the target application's classloader.
-keep class kotlin.** { *; }

# Instrumentation tests exercise the persistence API directly. Preserve these
# public/internal methods and their JVM names in the minified debug target APK.
-keep class ai.bfb.azkar.data.dailyplan.** { *; }

# Preserve Kotlin metadata required by reflection and test-side type inspection.
-keep class kotlin.Metadata { *; }
