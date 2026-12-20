# Error Prone annotations expose javax.lang.model.element.Modifier in their metadata.
# This JDK compiler-model type is not shipped on Android; it is not needed at runtime
# by AndroidX instrumentation tests. Suppress only this test-shrinker reference.
-dontwarn javax.lang.model.element.Modifier

# AndroidX Test's Kotlin-based startup code calls into kotlin.LazyKt. Keep the
# test runtime intact when AGP/R8 shrinks androidTest, even if references are
# discovered reflectively by the instrumentation runner.
-keep class kotlin.** { *; }
-keep class kotlin.Metadata { *; }
