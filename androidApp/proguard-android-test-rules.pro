# Error Prone annotations expose javax.lang.model.element.Modifier in their metadata.
# This JDK compiler-model type is not shipped on Android; it is not needed at runtime
# by AndroidX instrumentation tests. Suppress only this test-shrinker reference.
-dontwarn javax.lang.model.element.Modifier
