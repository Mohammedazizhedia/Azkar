# Azkar — Project State

**Last updated:** 2026-12-04  
**Current release line:** 0.1.0  
**Build number:** 1  
**Platform in active scope:** Android only  
**Repository:** https://github.com/Mohammedazizhedia/Azkar

## Current status
- [x] Android-only scope confirmed for this phase.
- [x] Initial repository/bootstrap structure prepared.
- [ ] First successful GitHub Actions build not yet verified.
- [ ] APK artifact not yet verified.
- [ ] Final visual identity and screen designs not yet approved.
- [ ] Core application features not yet implemented.

## Technical baseline
- Kotlin 2.0.21
- Jetpack Compose
- Android Gradle Plugin 8.7.3
- Gradle 8.9 (provisioned by GitHub Actions)
- JDK 17
- compileSdk 35 / targetSdk 35 / minSdk 26
- Application ID: `ai.bfb.azkar`

## Product decisions
- Android first; HarmonyOS deferred.
- Offline-first Quran and core content.
- No Google SDK/services in the selected Google Mode A.
- Device language determines app language.
- App lock is optional and disabled by default.
- Do not remove approved requirements without explicit user approval.
- Do not claim a feature, build, release, or repository push unless verified.

## Next execution step
Upload this archive's **contents** to the repository root, run **Actions → Android Build**, then inspect the workflow result and APK artifact. Update this file with the real run URL, commit SHA, and outcome.
