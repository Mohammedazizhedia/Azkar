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


## Build 10 evaluation result — 2026-12-06
- CI workflow: Android Build #1325 — SUCCESS. Source commit: `24fcb2c7bf67748a2b81ea38a70761750b65c8c5`.
- Version: `0.3.0-dev`; build number / Android `versionCode=10`; Android `versionName=0.3.0-dev-debug`; application ID `ai.bfb.azkar.debug`.
- JVM unit tests: 151 passed, 0 failed, 0 ignored.
- Android instrumentation sources: compiled successfully. Emulator-backed execution was skipped on the fast push build; it remains available through manual workflow dispatch and is not claimed as passed.
- Android lint: 0 errors, 33 non-blocking warnings. Warnings mainly concern dependency freshness, redundant SDK guards given minSdk 26, target-SDK freshness, and duplicate launcher icon resources.
- Debug APK assembly, APK signature verification, application ID/version metadata verification, versioned APK ZIP, build manifest, and SHA-256 upload: all succeeded.
- APK SHA-256: `2fdaa2627114a6fd948f7389a8c88916a148cccf376b41d019feb91e8a0a162d`.
- Evaluation ZIP SHA-256: `502bd658495262b2be746f0fe5b4c213627807b4740871a481d330e755c9e4d1`.
- Debug certificate SHA-256: `9c8301bda85eec22ad1b89bdeb875cec33388639f10dbd4a1ce0a5fa19113fa5`.
- Important signing note: the Debug certificate differs from the older build 8 certificate (`d248d260818796e80e9cb688916671033b433cc05c2d6cf1670e9947fc186384`). Android may reject an in-place update from that earlier APK. Do not uninstall an existing app with important local data before exporting/backing it up. A stable signing key must be configured for future update continuity.
- This is a Debug evaluation build, not a production release. Huawei security reputation and physical-device install/playback are not verified by CI.
- Device acceptance still open: Samsung S25 Ultra, Huawei MatePad, Adhan local URI persistence/playback, exact alarms/Doze/reboot/timezone behavior, and HarmonyOS-native playback.
