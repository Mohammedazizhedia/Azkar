## Emulator instrumentation — ADB runner fallback (2026-12-19)

- The serialized TCG smoke attempt booted the emulator, but Android Gradle Plugin failed to open its emulator console and instrumentation terminated before starting any tests (0 tests executed). This was a hosted emulator/console failure, not an app test failure.
- The instrumentation script now builds the app and test APKs, installs both with ADB, resolves the installed AndroidJUnitRunner from `pm list instrumentation`, and runs either the focused launch test or the full release suite using `am instrument`. This avoids the failing AGP EmulatorConsole path while retaining real Android instrumentation.
- A release APK remains gated on a non-empty successful instrumentation summary, no failure marker, stable signing verification, and APK identity checks.

---

# Android CI transient repository recovery

The Android verification workflow uses a Google-hosted Maven Central mirror before the canonical Maven Central endpoint. The original endpoint remains configured as a fallback.

Gradle invocations in the verification and emulator jobs use:
- no parallel project execution;
- at most two Gradle workers;
- up to four attempts only when logs show HTTP 429 or transient HTTP 5xx/repository-unavailable responses;
- exponential backoff of 30, 60, then 120 seconds.

Non-transient compilation, test, lint, or assertion failures fail immediately and are not retried.

The emulator smoke-test and APK assembly jobs are pinned to Ubuntu 24.04. Emulator smoke tests use a 45-minute job timeout and a 30-minute boot allowance, and explicitly enable Android's TCG software-emulation mode when the runner does not expose KVM. The emulator action executes its script lines in separate `/bin/sh` invocations, so the workflow now calls a standalone POSIX script at `.github/scripts/run-android-instrumentation.sh` with one command. The script owns the retry function and avoids Bash-only syntax. APK assembly uses the same bounded transient retry policy. This keeps emulator startup failures distinct from application test failures.

## Quran source verification scope

The expensive Quran.ws/Hafs release reconciliation and Tanzil offline-package checks run only when the QVP/source package files change, or on an explicit workflow dispatch / `[build]` release-candidate push. Reader UI, recitation queue, tafsir, calendar, design, and settings-only PRs do not repeat the previously completed Quran source audit. The final APK candidate still forces one source-package validation before building.

## Emulator test scope

Pull requests run the Android app-launch instrumentation smoke test after the normal Kotlin/unit-test, Android-test compilation, and lint checks. The complete Android instrumentation suite runs once for an explicit release-candidate build (`[build]` push or workflow dispatch), and APK assembly waits for that full suite. This avoids running the full emulator suite repeatedly across unrelated PRs while preserving a full pre-APK test gate.
