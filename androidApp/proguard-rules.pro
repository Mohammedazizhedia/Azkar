# Project-specific R8 rules will be added as modules are implemented.

# AndroidX instrumentation runner resolves Kotlin lazy APIs from the target app classloader.
-keep class kotlin.LazyKt { *; }
-keep class kotlin.LazyKt__LazyJVMKt { *; }
-keep class kotlin.Metadata { *; }
