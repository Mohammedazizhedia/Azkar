# Android Instrumentation Failure — 2026-12-19

## Verified state
- Main commit before diagnostics: `326f7fc8134977f1c61b3c8ee52816f6b511c401`.
- Workflow run: [50538346873](https://github.com/Mohammedazizhedia/Azkar/actions/runs/50538346873), attempt 2.
- Kotlin compilation, unit tests, Android test compilation, and debug/release lint completed successfully.
- The API 35 emulator booted and both the debug app APK and Android test APK installed successfully.
- The complete Android instrumentation invocation returned `INSTRUMENTATION_RESULT: shortMsg=Process crashed`; it did not produce an `OK (n tests)` summary.
- The Debug APK job was skipped because the emulator job failed. No APK was produced by this run.

## Diagnostic change
PR #170 merged a diagnostic-only update to `.github/scripts/run-android-instrumentation.sh`. On instrumentation failure, the script now emits recent AndroidRuntime/fatal-signal logcat context and the recent emulator logcat to the Actions job log.

## Next gate
Run the full Android verification and instrumentation workflow again. Inspect the emitted crash trace before changing app code or test scope. Build the update-compatible Debug APK only after the required verification gates pass.

## Unchanged release identity
- Application ID: `ai.bfb.azkar.debug`
- Version/build remain governed by root `VERSION` and `BUILD_NUMBER`; this diagnostic change does not increment either.
- Stable Debug signing certificate and launcher icon requirements remain unchanged.
