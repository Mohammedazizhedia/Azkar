# Azkar build review — 2026-12-06

## Candidate
- Product version: 0.3.0-dev
- Candidate build number: 9
- Variant: Android Debug only
- CI source commit before this review: `a3295550d988fea2338e5b9e00d905c0763a8b1e`
- CI run: [Android Build #1313](https://github.com/Mohammedazizhedia/Azkar/actions/runs/47670669746)

## Findings and corrections
1. Kotlin compilation found invalid combined `Modifier.padding(start, vertical)` calls in `DailyPlanDashboardScreen.kt`; changed them to explicit top/bottom arguments.
2. Kotlin compilation found a missing `verticalScroll` import in `PrayerDashboardScreen.kt`; added the import.
3. Kotlin compilation found `JSONObject.putNullable` returned `Unit`, breaking the chained JSON encoder; it now returns the updated `JSONObject`.
4. Unit tests found the Cairo DST test used a restrictive solar-time assertion that was not a valid timezone assertion. It now verifies the actual `Africa/Cairo` UTC offsets (UTC+2 winter, UTC+3 summer) and keeps a broad sanity check for Dhuhr.
5. Lint found three `ProduceStateDoesNotAssignValue` errors in Home image preview/library/dashboard image loading. Replaced those producers with explicit `remember` state and `LaunchedEffect` loading, preserving asynchronous IO behavior.

## Validation state
- The previous run #1313 compiled far enough to run 151 JVM tests; 150 passed and the Cairo DST test failed before its assertion was corrected.
- The previous run also found three Compose lint errors before the image-loading state was corrected.
- Those corrections are committed; a fresh [build] workflow must validate the current source before an APK/ZIP is distributed.
- The previous run produced quality reports only; it did not produce an APK or evaluation ZIP.
- The 33 lint warnings were non-error notices, mainly dependency freshness, SDK guards already redundant at minSdk 26, target SDK freshness, and duplicate launcher icon resources. They remain visible for a later focused cleanup; no warning baseline was added to hide them.

## Device acceptance still required
- Samsung Android device and Huawei MatePad testing.
- Adhan file URI persistence, playback, stop action, audio focus, exact/inexact alarm behavior, reboot/timezone changes, and vendor battery restrictions.
- Verify app version/build label and APK/ZIP metadata on the actual install.
- Huawei security reputation/signature continuity must be checked on device; CI cannot guarantee that Huawei will suppress a warning.
- HarmonyOS-native playback is not delivered by this Android foreground service.


## CI execution split
- Push-triggered `[build]` evaluation runs execute JVM unit tests, compile Android instrumentation tests, run lint, assemble the Debug APK, and verify package metadata.
- The emulator-backed instrumentation execution is retained for manual workflow dispatch to avoid holding the evaluation APK behind emulator boot/runtime on every source push. It remains a required device/emulator QA gate before broader release acceptance.
