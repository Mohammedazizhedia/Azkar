# Gate 0 — Quran Dependency and Module Boundary Map

## Audited baseline
- Branch: `standalone-quran-app`
- HEAD at audit start: `7a4e3f67ba1efff08df28717aeaa6540058ebce2`
- Existing Gradle modules: `:core-domain`, `:androidApp` only.
- AGP 8.7.3; Kotlin 2.0.21; JDK 17; compileSdk 35; minSdk 26.
- This is a source/configuration audit, not a Gradle build or device acceptance.

## Current dependency layers

### `:core-domain`
JVM-only Kotlin module, currently depends on `org.json:json:20240303` and JUnit for tests.
Contains reusable Quran models/logic such as:
- `QuranWirdEngine`, `QuranWirdTargetResolver`
- Quran word meaning, offline package and tafsir package contracts/decoders
- Quran reflection model
- Quran daily-plan editor/session contracts currently adjacent to Azkar daily-plan domain
- shared daily-plan and Islamic calendar domain contracts

### `:androidApp`
Android application module containing:
- `QuranReaderScreen.kt` — large Compose screen and UI orchestration
- `QuranWsPageSurface.kt` — native QVP surface adapter
- Quran stores, installers, download workers, audio services, study package stores and Android persistence
- Azkar daily-plan integration/editor, reminder scheduling and application navigation
- Quran share rendering and reflection persistence

### Quran-specific external dependencies
- `ws.quran:quran-text:0.1.0`
- Quran.ws QVP Android 0.11.0 AAR, fetched by a custom Gradle task and SHA-256 pinned to `3205091a23a0d4b722c939424e9835957456ad82283096b2a3de43c7a8679393`
- Apache Commons Compress 1.27.1 for the signed TAR.GZ page package
- Bouncy Castle 1.87 for Ed25519 verification on supported Android versions
- Existing AndroidX Compose, WorkManager and Android platform APIs
No dependency is approved for addition merely to simplify extraction.

## Confirmed extraction blockers
1. Only two Gradle modules exist; there is no standalone host or reusable Android Quran feature module.
2. The reader UI is concentrated in a monolithic Compose screen and imports Android/Compose APIs, local stores, QVP surface, sharing and Azkar UI helpers.
3. Quran persistence classes use Android `Context` and SharedPreferences directly.
4. Azkar daily-plan editor/repository/reminder/calendar concerns are adjacent to Quran flows and must remain host adapters.
5. QVP is currently downloaded/pinned by `:androidApp`; extraction must preserve the exact verified artifact and avoid duplicate downloads or version drift.
6. The current reflection store uses ordinary private SharedPreferences, not an encrypted store; standalone extraction must include a privacy/migration decision.
7. The source tree contains historical/parallel UI and compatibility paths. Extract only canonical, reachable code after a call-site and dependency graph review.

## Target module graph (not yet implemented)
- `:quran-domain` — pure Kotlin Quran IDs, text/page references, reading targets, sessions, awrad, khatma, memorization/revision, sync-ready event contracts. No Android, Compose, Azkar or provider dependencies.
- `:quran-data-android` — reusable Android adapters for QVP, page/content stores, installers, study/audio/download persistence and offline services.
- `:quran-ui` — reusable Compose reader and Quran product surfaces, split into page/text/navigation/study/audio/share/awrad/memorization/settings components.
- `:androidApp` — Azkar host; depends on shared Quran modules and supplies Azkar calendar/time, daily-plan, navigation, identity and storage adapters.
- `:quranStandaloneApp` — standalone host; depends on the same shared Quran modules and supplies its own identity, storage, calendar/time, reminders and lifecycle.
- `:core-domain` remains the existing Azkar-wide domain module until a safe boundary is proven; do not move shared non-Quran classes wholesale.

## Extraction rules
- One canonical implementation and versioned contracts; no copied feature implementation between hosts.
- Enforce dependency direction: shared Quran modules cannot import `ai.bfb.azkar` host UI/data packages.
- Move files only with imports, resources, manifests, tests, worker declarations, ProGuard rules and package identities reconciled.
- Do not move the existing app's signing configuration, package ID, version/build number, or release identity.
- Preserve QVP AAR SHA verification and page/data provenance.
- Do not change `main`; do not create an APK or run an emulator unless requested.

## Required next evidence
- Complete call-site and transitive import graph for every Quran file/helper/resource/worker/test.
- Confirm exact active page/content catalogs and their binary bytes/hashes from the content source branch.
- Close viewport and current reader P0 issues with regression evidence.
- Approve data migration for bookmarks, last position, sessions, notes, settings, awrad and downloaded package metadata.
- Then implement the target modules in small commits with compile/test gates.
