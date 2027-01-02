# Standalone Quran startup crash — 2027-01-02

## Root cause found

The standalone Quran manifest removes the AndroidX Startup metadata entry
`androidx.work.WorkManagerInitializer` so the application can provide a custom
WorkManager configuration. The previous `QuranStandaloneApplication`
implemented `Configuration.Provider` but did not call
`WorkManager.initialize(...)`. A configuration provider does not initialize
WorkManager by itself. The first composition constructs
`QuranStandaloneHostServices`, whose calendar adapter calls
`WorkManager.getInstance(...)`; that can fail before the Quran UI appears.

## Fix

- Install the fatal-exception report handler in `Application.onCreate()`.
- Explicitly call `WorkManager.initialize(this, workManagerConfiguration)`
  before the launcher can create host services.
- Route launcher starts through `QuranStandaloneGateActivity`. If a fatal
  exception was recorded on the previous run, show the full report with a copy
  action before attempting the main activity again.
- Keep the report in app-private storage until the user chooses to retry.
- Add a dedicated adaptive launcher icon: emerald background, open Mushaf,
  gold details.

## Validation gate

The GitHub Actions workflow must pass exact-commit tests, Kotlin compilation,
Lint, APK assembly, package identity and signing-certificate verification.
A successful CI build is not proof of device startup. The fix is only considered
device-verified after the user confirms the app opens on the target Huawei
MatePad. If it still fails, copy the report shown by the launcher gate and use
that stack trace for the next correction.

## Scope

Same repository and `standalone-quran-app` branch. No new implementation
branch and no change to the Azkar application package.
