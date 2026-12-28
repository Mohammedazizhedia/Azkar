# Gate 0 — Quran Dependency and Module Boundary Map

## Audited baseline
- Branch: `standalone-quran-app`
- HEAD at this audit update: `09e3769b3f35d7524d9afb29b07ace5bc669a9de`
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


## Pass 4 — source inventory and direct integration trace (2026-12-28)
- Re-verified refs: `main=2db77c0e9906ee6a36da2b465989dd106e018dbe`; work branch `09e3769b3f35d7524d9afb29b07ace5bc669a9de`; compare is 40 ahead / 0 behind. The branch delta remains documentation-only.
- Enumerated the complete repository tree (674 files; tree response not truncated) and identified 141 Quran-named paths, including app source, core-domain contracts, tests, assets, workers, workflows, content docs and build scripts.
- Reconfirmed Gradle graph from `settings.gradle.kts`: only `:core-domain` and `:androidApp`; no standalone host or extracted Quran Android/UI modules.
- Confirmed `:core-domain` is JVM Kotlin/JDK 17 with `org.json`; `:androidApp` directly depends on `:core-domain`, Compose, WorkManager, Bouncy Castle, Commons Compress, `ws.quran:quran-text:0.1.0`, and the custom SHA-pinned QVP 0.11.0 AAR.
- Direct runtime path: `MainActivity` owns the V2 Quran session context, opens `QuranReaderScreen`, initializes `QuranWsPageStore` and tafsir storage; `QuranReaderScreen` constructs the SharedPreferences reflection repository and hosts `QuranWsPageSurface`.
- QVP adapter maps stages 1/2 to the same `MAGNIFY` zoom mode and requests `fillHeight`; this confirms the current three-stage UI is not yet evidence of three distinct, correctly sized viewport policies. A geometry/device acceptance pass remains required.
- Page installer contract claims signed catalog validation, outer archive digest, per-file VERSION.json digests and complete 604-page inventory; code-level guards exist. This does not independently prove current downloaded archive bytes or upstream release rights.
- Quran reflection data is stored in ordinary `Context.MODE_PRIVATE` SharedPreferences. Android manifest currently has `allowBackup=true`; privacy, backup/export and migration policy must be resolved before a standalone host.
- `QuranPlanSessionContext` uses date, projection ID, source item ID and page range; it validates visited pages. This is a session identity contract, not proof that real reading progress is recorded or that end-to-end completion is correct.
- **Still open:** imports/call sites for every Quran helper/resource/worker/test; all app-navigation and lifecycle paths; binary archive download/re-hash and catalog signature verification; per-edition redistribution rights; viewport measurement and device crash/gesture acceptance. No source code, APK, emulator or main ref changed in this pass.


## Pass 5 — Quran source import and integration boundary review (2026-12-28)
### Inventory reviewed
- Re-enumerated the branch tree at audit start: 674 tracked files, 141 Quran-named paths, 81 Kotlin/Kotlin-DSL paths.
- Reviewed Kotlin source/import declarations across reader UI, QVP adapter/text source, page store/installer/downloader, catalog/signature/download pipeline, recitation/player/library, tafsir/word-meaning packages, reflection/settings persistence, Quran search/bookmark domain, Quran wird domain, V2 plan editor/session contracts and selected tests.
- Reviewed non-Kotlin Quran resources: workflows, scripts, fonts/license notice, Mushaf frame/share paths, package/metadata/license docs and content fixtures. These are part of the extraction closure and cannot be omitted when moving modules.

### Confirmed runtime and ownership boundaries
| Area | Current owner | Extraction direction |
|---|---|---|
| Reader screen, page/text UI, settings panels, gestures | `:androidApp` Compose UI | Move to `:quran-ui` after splitting screen into feature surfaces |
| QVP view, QVP layers, text source | `:androidApp` adapter | Reusable `:quran-data-android` / renderer adapter; pin artifact and resources |
| Page archive store/installer/download | `:androidApp` data | Reusable Android data module; keep signed catalog and atomic installer contract |
| Tafsir/word-meaning packages | `:core-domain` contracts + app stores/workers | Domain contracts to `:quran-domain`; Android storage/workers to `:quran-data-android` |
| Recitation catalog/player/library | app UI/player/store/workers | Separate reusable audio domain, Android player and download adapters |
| Search/bookmarks/share/reflections | app/domain/store/renderer | Domain payloads to `:quran-domain`; persistence and bitmap/share bridge to data/UI |
| Quran daily-plan editor/projection/session | Azkar `:core-domain` + app repository | Keep Azkar schedule/calendar/reminder adapters in host; define neutral Quran target/session contracts in shared domain |
| Calendar/date/time/reminders | Azkar calendar + daily-plan infrastructure | Azkar host adapter only; standalone host owns independent adapter as already specified |

### Direct call-site trace
- `MainActivity` owns reader destination state, V2 plan launch, session identity, return-to-plan flow, page-progress callback, settings injection, package-backed export to personal dhikr and navigation/back/immersive behavior.
- `MainActivity` constructs reading-settings persistence and calendar preferences, resolves Quran plan targets through the verified offline package, creates `QuranPlanSessionContext`, and forwards page visits to `DailyPlanDateProgressStore.recordProjectedQuranPage`.
- `QuranReaderScreen` constructs the QVP page store, ornament repository, tajweed scheme store, offline text package repository, bookmark/library store, recitation player/library, tafsir store and reflection repository. It also owns reader-local SharedPreferences keys for view mode, zoom, audio selection, 3D frame settings and share customization.
- `QuranWsPageSurface` directly depends on Android View/Canvas/ScaleGestureDetector and QVP classes; it is not pure Compose/domain code.
- `QuranDownloadCenterDialog` wires WorkManager requests to page/text/word-meaning/tafsir/tajweed download workers and stores. `QuranRecitationLibraryDialog` wires recitation downloads and playback.
- `QuranWsPageStore` delegates package validation/locking to `QuranWsMadinahPagesInstaller`; page downloader validates signed catalog entry then archive hash before installation.
- Quran daily-plan session context validates projection/source identity and page range, but end-to-end progress semantics still require test evidence.

### Newly explicit blockers / constraints
1. `QuranReaderScreen.kt` is a 3,800+ line orchestration surface; moving it intact would reproduce host coupling. Split by responsibility before extraction.
2. `MainActivity.kt` is the host composition root; do not move it or Azkar personal-dhikr export/calendar/daily-plan navigation into shared Quran modules.
3. Reader has additional local preference keys not covered by `SharedPreferencesQuranReadingSettingsRepository`; migration inventory must include them all.
4. Current app manifest has broad app-level permissions/services and `allowBackup=true`; standalone manifest must be purpose-built, not copied wholesale.
5. Android UI tests, core JVM tests, app resources, font license, build workflows, package scripts and provenance docs are part of the dependency closure.
6. This pass did not download package archives or run cryptographic verification. GitHub connector returned catalog/reports and source text but did not provide a verified local binary payload for independent digest/signature recomputation. Keep all binary integrity/rights gates open.

### Completion status
- Direct runtime entry points and major dependency classes are mapped.
- **Not complete:** exhaustive reference/call-site closure for all 141 Quran-named paths, every preference key, resource lookup, worker registration, navigation path and test fixture. Gate 0 remains open.
- No application source code, build files, APK, emulator or `main` ref changed.
