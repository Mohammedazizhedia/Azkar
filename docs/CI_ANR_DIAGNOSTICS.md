# Android Emulator ANR Diagnostics

This run validates the CI failure-capture path added in PR #171.

## Capture behavior

When `.github/scripts/run-android-instrumentation.sh` exits unsuccessfully, its exit trap attempts to preserve:

- Full emulator logcat and the crash buffer.
- `dumpsys activity lastanr`, activity processes, process list, CPU and app memory.
- `dumpsys activity exit-info ai.bfb.azkar.debug`.
- Instrumentation output and Gradle output.
- A best-effort copy of `/data/anr/*`; Android may restrict access on a non-root emulator.

GitHub Actions uploads the files as `azkar-emulator-diagnostics-<run number>` even when the emulator job fails. Artifacts are retained for 14 days.

## Interpretation

A system ANR (for example, `com.android.phone`) is not evidence that Azkar itself ANR'd. Attribute an ANR to Azkar only when the captured trace or exit information identifies `ai.bfb.azkar.debug` or its process.

## Acceptance

- The emulator instrumentation job must execute, not be skipped.
- A successful run must report the instrumentation test summary.
- A failing run must publish the diagnostics artifact with the summary and available logs.
- The Debug APK job may run only after verification and emulator smoke succeed; its signing certificate must remain pinned to the existing project key.
