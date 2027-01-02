# Architecture extraction history — superseded by the current standalone integration map

> This file retains the historical extraction decisions below. Earlier checkpoint statements such as “host implementations pending” and “quranApp is not yet created” are historical, not the current project state. The active source of truth is `PROJECT_STATE.md`, `ROADMAP.md`, and the route/data map in this section. No alternate source tree is active.

## Current implementation map — Pass 123 (2027-01-02)

### Build ownership and execution chain

| Layer | Existing implementation path | Responsibility / execution |
|---|---|---|
| Domain | `quran-domain/src/main/kotlin/ai/bfb/azkar/domain/quran/` | Canonical models, schedules, target resolution, verified reading ledger, Hifz mastery, Tasmee contracts, offline-package contracts. |
| Data | `quran-data/src/main/java/ai/bfb/azkar/data/quran/` and `data/quranws/` | Host-namespaced DataStore, signed catalog, package validation/install, recitation catalogue/player/private library, page/ornament/Tajweed stores. |
| Shared UI | `quran-reader-ui/src/main/java/ai/bfb/azkar/quran/ui/` | Dashboard, reusable center cards/dialogs, theme/tokens, reader surface and Hifz/Tasmee/topic UI. |
| Standalone host | `quranApp/src/main/java/ai/bfb/azkar/quran/standalone/` | Activity navigation, standalone storage namespace, operational calendar/reminder worker, permissions, file roots, download orchestration, center-specific host screens. |
| Verification | Existing module `src/test` and `src/androidTest` paths plus `.github/workflows/` | Domain/data tests, Android integration checks, Kotlin compilation and lint; CI is configured without APK output. |

### Dashboard-to-execution route map

Dashboard entry is `QuranCentersDashboard.kt`; its `QuranCenterDestination` enum is routed by `QuranStandaloneActivity.kt`. The following are the existing UI and internal execution paths:

| Dashboard destination | UI entry / route | Internal data and execution path |
|---|---|---|
| MUSHAF | `QuranReaderSurface.kt`, route in `QuranStandaloneActivity.kt` | `QuranOfflinePackageRepository`, `QuranWsPageStore`, `QuranWsTajweedSchemeStore`, `QuranWsOrnamentsRepository`, canonical Quran corpus. |
| WIRD / KHATMAH | `QuranStandalonePlansScreen.kt`, `QuranPlanEditorDialog.kt`, `QuranWirdCenterScreen` | `QuranStudyCenterCoordinator`, `QuranStudyCenterEngine`, `QuranStudyCenterDataStore`, `StandaloneQuranCalendarTimeHost` and reminder worker. |
| HIFZ / MURAJAAH | `QuranHifzPracticeScreen.kt` and plan route in Activity | Existing memorization-session, word-mask, mastery and review records in `QuranStudyCenterRepository`; canonical PAGE/SURAH resolution uses the domain engine. |
| TASMEE | `QuranTasmeeCenterScreen`, recorder/review dialogs in Activity | Private recording files, `QuranTasmeeAsrRecognitionService`, model contract/package store, assistive-only attempt judge and repository. |
| TAFSIR | `QuranStandaloneStudyLibraries.kt` (`QuranStandaloneTafsirScreen`) and Activity route | Signed/pinned tafsir package catalog, decoder and private package store. |
| TRANSLATIONS | `QuranStandaloneStudyLibraries.kt` (`QuranStandaloneTranslationsScreen`) | Translation catalog and verified installed package store; unavailable packages remain uninstalled/not selectable. |
| WORD_MEANINGS | `QuranStandaloneStudyLibraries.kt` (`QuranStandaloneWordMeaningsScreen`) and `QuranWordMeaningDialog.kt` | Quranics word-meaning package contract, verified offline package and canonical ayah lookup. |
| TOPICS | `QuranTopicsCenterScreen` in `QuranCenterScreens.kt`, topic dialogs | `QuranStudyCenterRepository.topics/topicLinks/replaceTopicLinks`; no second topic database. |
| RECITATIONS | `QuranStandaloneRecitationsScreen.kt` | `QuranRecitationCatalog`, `QuranAyahAudioPlayer`, `QuranRecitationLibraryStore`; Activity-owned player and mini-controls remain alive while navigating between centers. Offline distribution remains rights-gated. |
| DOWNLOADS | `QuranStandaloneDownloadsScreen.kt` | `QuranStandaloneDownloadRepository`, signed catalog, pinned content contracts, WorkManager workers, integrity/coverage checks and private install roots. |
| PERSONAL_LIBRARY | `QuranStandalonePersonalLibraryScreen.kt` | `QuranReaderLibraryStore` plus the same study repository for collections/topic links; bookmarks, notes, search history and collections remain separate record types. |
| CALENDAR | `QuranStandaloneCalendarScreen.kt` | Same study repository and `QuranCalendarTimeHost` operational date/time zone; plan links route back to their owning center. |
| STATISTICS | `QuranStandaloneStatisticsScreen.kt` | Same reading-event ledger, plan entries, mastery, Tasmee count and topics; 7/30/90-day windows use operational calendar dates. |
| SETTINGS | `QuranStandaloneSettingsScreen.kt` | `QuranStandaloneReaderSettingsStore` and shared `LocalQuranThemeController`; theme is applied by `QuranAppTheme`. |

### Archive and deletion boundary

- Historical extracted sources remain under `docs/standalone-quran/archive/legacy-quran-data/`, `legacy-quran-domain/`, and `legacy-quran-reader/`. These are documentation/archive assets, not Gradle source roots.
- Do not create another legacy, v2, replacement, bridge or parallel implementation directory.
- Do not delete the still-active Azkar-host reader/data sources under `:androidApp`: they belong to the main Azkar application and are not safe to remove as part of the standalone app cleanup.
- Any additional old implementation may be deleted only after repository-wide reference checks, Gradle source-set checks, migration/data-compatibility proof and exact-head CI. Otherwise keep it in the existing archive and label it superseded.
- All new work must modify the existing paths listed above; update the three canonical project documents in the same work slice.

---

# Standalone Quran — host and module extraction plan

**Branch:** `standalone-quran-app`  
**Status:** `:quran-domain` extracted; `:quran-data` extraction in progress; reader UI and standalone host not started.  
**Rule:** one Quran engine, two application hosts. Do not create a second copy of the reader.
# Standalone Quran — host and module extraction plan

**Branch:** `standalone-quran-app`  
**Status:** architecture audit complete; extraction not yet started  
**Rule:** one Quran engine, two application hosts. Do not create a second copy of the reader.

## 1. Verified current repository shape

- Gradle currently includes `:quran-domain`, `:core-domain` and `:androidApp`. The new `:quran-domain` is the first extracted module; the standalone app and Quran Android/UI libraries are not created yet.
- There is no standalone Quran Android application module and no extracted Quran Android library module yet.
- Quran domain models and engines have been extracted into `:quran-domain` under the compatibility package `ai.bfb.azkar.domain.quran`: offline package models, tafsir package decoding, word meanings, reflections, search/reader models and Quran wird engine/target resolution. `:core-domain` depends on `:quran-domain` for transitional compatibility.
- The current reader UI and Quran Android data/renderer integration still live inside `:androidApp`.
- `QuranReaderScreen.kt` is a large host-coupled Compose screen. It directly constructs preferences, offline package repositories, QVP/QVL page stores, tafsir stores, recitation catalogue/player and reflection storage.
- `MainActivity` owns the Azkar-specific entry/exit behavior: daily-plan session context, page-progress persistence, immersive orientation, appearance/theme injection, and export of selected Quran ayahs into the Azkar personal-dhikr library.
- The standalone app therefore cannot safely be created by copying `QuranReaderScreen.kt` or by simply adding another launcher Activity to `:androidApp`.

## 2. Target Gradle graph

```text
:quran-domain       (pure Kotlin; Quran models, use cases, contracts)
       ↑
:quran-data         (Android library; package stores, signed catalog,
       ↑              downloads/workers, QVP/QVL, audio, tafsir stores)
:quran-reader-ui    (Android library; Compose reader and reusable centers)
       ↑
  ┌────┴───────────┐
:androidApp     :quranApp
Azkar host      standalone host
```

Dependency direction is one-way. `:quran-domain` must not depend on either application host. `:quran-data` must not read an application's `BuildConfig`, resources or preferences directly. `:quran-reader-ui` receives host services and appearance through explicit interfaces.

### Extraction sequence

1. **Domain boundary:** move the Quran-specific pure Kotlin source set from `:core-domain` into `:quran-domain`; keep stable public package names during the first move to avoid a broad rename. Make `:core-domain` depend on `:quran-domain` only where Azkar daily-plan projections need Quran domain types. Add module-level contract tests before moving any UI.
2. **Data boundary:** extract Quran package repositories, signature verification, installers, QVP/QVL stores, download workers, tafsir stores and recitation library into `:quran-data`. Inject trust anchors and storage roots; remove app-specific BuildConfig/resource assumptions.
3. **UI boundary:** extract the reader in small vertical slices, not as one 4,000-line file move. Split page surface, navigation, appearance, study/tafsir pane, recitation controls, downloads, bookmarks/reflections and share/export into independently testable Compose components.
4. **Host contract:** define `QuranHostServices` for theme/appearance, calendar/time, notifications, navigation/back, optional plan-session progress and optional selected-ayah export. The reader must remain usable when optional host services are absent.
5. **Azkar adapter:** implement the host contract using the existing Azkar calendar/time/notification source, daily-plan session and personal-dhikr export. Preserve current preference keys and storage paths in this host; do not reset user settings.
6. **Standalone host:** create `:quranApp` with its own app identity, navigation, calendar/time source, notifications and settings namespace. It uses the same reader UI and data engine, not a fork.
7. **Acceptance:** compile both hosts; verify the Azkar host's daily-plan return/progress/export behavior and standalone host's independent calendar/notifications. Device-test phone and MatePad before considering the old reader replaceable.

## 3. Host contract boundaries

| Concern | Azkar host | Standalone host |
|---|---|---|
| Calendar/time | Reuse existing Azkar source; no duplicate engine | Independent source behind the same contract |
| Daily plan | Optional session and actual page-progress callback | Not required; standalone Quran wird center owns its plans |
| Notifications | Reuse Azkar notification scheduling where applicable | Standalone scheduler |
| Appearance | Adapt current Azkar palette/accessibility settings | Standalone Quran appearance settings |
| Personal notes/bookmarks | Quran library storage | Independent Quran library storage |
| Export selected ayahs | Existing Azkar personal-dhikr integration | Share/export from Quran library |
| App navigation | Return to daily plan or Azkar home | Standalone home/navigation |

## 4. Data and compatibility constraints

- Preserve existing Azkar Quran preference keys and installed data. No destructive migration during extraction.
- Standalone app data must be isolated from Azkar data by default; cross-host transfer/sync is a later explicit opt-in.
- Keep stable Quran package IDs, recitation codes, page/ayah IDs and versioned manifests.
- Keep signed catalog verification trust anchors outside mutable UI state; inject the pinned public key rather than reading an Azkar-only `BuildConfig`.
- QVP/QVL, Tanzil, tafsir, Quranics and audio downloads retain their current integrity and license gates.
- WorkManager unique-work names, storage roots and notification IDs must be host-scoped so the two installed applications cannot collide.
- Do not change signing identity, app icon or Azkar versioning while extracting the shared library.
- The existing reader remains the rollback path until both hosts pass acceptance.

## 5. Exit criteria

- [ ] `:quran-domain` exists and has no Android/Compose dependency.
- [ ] `:quran-data` owns Quran package/storage/download code and passes isolated tests.
- [ ] `:quran-reader-ui` has no direct dependency on Azkar `MainActivity`, app palette, daily-plan repository or dhikr library.
- [ ] `:androidApp` uses the shared reader through the Azkar host adapter.
- [ ] `:quranApp` launches the same reader through the standalone host adapter.
- [ ] Both hosts pass CI and preserve their separate data/settings.
- [ ] MatePad and phone acceptance passes in portrait and landscape.
- [ ] User approves the standalone APK before any merge or reader replacement.

## 6. Immediate next implementation slice

Start with the host contract and domain boundary tests, not a new APK. First isolate the reader's required inputs/outputs and optional Azkar callbacks, then move the smallest pure Quran domain slice. Keep the current reader screen and Azkar host operational throughout.


## Progress update — first module extracted (2026-12-29)
- [x] Created pure Kotlin module `:quran-domain` and moved the Quran-specific domain models, package/manifest contracts, wird engine/target resolver, search model/settings, reading preferences and reader-library models into it.
- [x] Moved the eight corresponding domain test files into `:quran-domain`; CI now runs `:quran-domain:test` explicitly.
- [x] Kept stable package names during this first extraction to avoid a mass rename. `:core-domain` depends on `:quran-domain` for compatibility, and `:androidApp` depends on both directly.
- [x] Archived every original source/test file under `docs/standalone-quran/archive/legacy-quran-domain/` before removing it from the old active source sets.
- [ ] Exact-head CI for the new module and dependency graph.
- Remaining extraction steps are unchanged: Android data/download/renderer library, reusable Compose reader UI, Azkar host adapter and standalone `:quranApp` host.


## Current extraction status
- Completed: pure Kotlin `:quran-domain` with its domain tests; original files preserved in `docs/standalone-quran/archive/legacy-quran-domain/`.
- Still pending: `:quran-data`, `:quran-reader-ui`, Azkar host adapter, standalone `:quranApp`, and device acceptance.


## Data module scaffold — 2026-12-29
- Created Android library module `:quran-data` with namespace `ai.bfb.azkar.quran.data`, minSdk 26, Java/Kotlin 17 and an explicit dependency on `:quran-domain`.
- Added WorkManager, BouncyCastle Ed25519 and Commons Compress as module runtime dependencies required by the current Quran data layer.
- Wired `:androidApp` to consume `:quran-data`; existing data implementations remain in the host temporarily so this is a non-destructive transitional boundary.
- No production data file has moved yet. The next code slice will establish injected trust-anchor and host-owned catalogue contracts before moving the first verifier/parser helpers.
- CI now explicitly runs `:quran-data:testDebugUnitTest` and `:quran-data:lintDebug` in addition to compiling the Android host (which compiles the library transitively).


## First data implementation moved — catalog signature verification (2026-12-29)
- Moved `QuranCatalogSignatureVerifier` into `:quran-data` under its existing package name so the Azkar host can consume it without call-site renaming.
- Preserved the original source verbatim in `docs/standalone-quran/archive/legacy-quran-data/QuranCatalogSignatureVerifier.kt` before removing the old active copy.
- Added isolated unit tests for valid Ed25519 signatures and payload tampering.
- The pinned public key is still passed by the current host caller; the next step is to replace that BuildConfig read with an injected configuration before moving catalog parsing/repositories.


## Catalog parser and model moved — 2026-12-29
- Moved `QuranDownloadCatalogParser` and `QuranDownloadCatalogItem` into `:quran-data`, preserving their package and public shape for the existing host repository.
- Introduced `QuranDownloadCatalogContract` in the data module to remove the parser's dependency on constants owned by the Android host.
- Archived the previous parser and model source before removing their active host definitions.
- Added parser tests for valid metadata/hash normalization, duplicate IDs, non-HTTPS URLs, and unsupported categories.
- The host repository still owns Android preferences, HTTP fetch, WorkManager scheduling, and the current pinned-key lookup; those remain for the next decoupling slice.


## Current extraction checkpoint — 2026-12-29

The earlier status notes above are historical snapshots. The current repository state is:
- `:quran-domain` is extracted and its exact-head verification passed in run #7366.
- `:quran-data` exists and is wired into `:androidApp`. It owns catalog signature verification, catalog parser/model, recitation parser/models, pinned resumable HTTP primitives and the signed catalog client.
- The Azkar host owns the pinned public-key provider, SharedPreferences, WorkManager scheduling and the QVP/QVL adapter. The reusable signed catalog client is shared by repository and Quran text worker, eliminating duplicate catalog validation logic.
- QVP/QVL storage/worker, offline package installation/storage, tafsir and word-meaning host implementations remain to be extracted. Do not change their on-device paths, preference keys, package IDs or WorkManager identifiers.
- `:quran-reader-ui`, the Azkar reader host adapter and standalone `:quranApp` are not started.

**Immediate next slice:** extract the offline Quran package installation/store seam with an explicit host storage-root contract. Preserve the existing Azkar install layout and keep the current reader operational.


## Current implementation checkpoint — Pass 47 (2026-12-29)

The previous extraction-only roadmap has been superseded by the broader product scope in PRODUCT_SCOPE_AND_ACCEPTANCE.md. The current source now also includes:
- :quran-reader-ui Compose library, wired into :androidApp.
- Reusable Arabic dashboard and center screens for the Mushaf/study area, wird/khatmah, hifz/revision, tasmee', content downloads, topics and recitations.
- Host-neutral center models, schedule rules, verified reading event ledger contracts, mastery/review models, tasmee' attempt models, topic links and progress reporting in :quran-domain.
- Host-namespaced AndroidX DataStore persistence in :quran-data with atomic/idempotent writes, explicit plan-event assignment and resumable memorization sessions.
- Pure domain engines for recurrence, unique verified reading progress, khatmah allocation and spaced review.
- QuranStudyCenterRepository and QuranCalendarTimeHost contracts, with host implementations still pending.

This does not mean the centers or standalone app are complete. The screens still need durable persistence, real reader/content/audio integrations, host navigation and end-to-end workflows. :quranApp is not yet created. Preserve the existing Azkar reader as rollback and keep main untouched.

Next implementation slice: durable host-scoped center storage and event-ledger implementation, then connect the reader and center workflows to it.

- The native Quran.ws QVP page surface and QTD1 Tajweed renderer adapter now live in :quran-reader-ui, with original files archived and host-provided pinned renderer runtime. This is a real reader rendering component extraction; the larger QuranReaderScreen navigation/study shell remains host-coupled and is not yet extracted.

- QuranStudyCenterCoordinator now owns plan lifecycle orchestration, but delegates all persistence to QuranStudyCenterRepository and all date/time/reminders to QuranCalendarTimeHost. It resolves plan targets against the canonical 6,236-ayah order and records progress only from verified events explicitly assigned to a plan.

- :quran-data now owns the Quran.ws Madinah package contract, atomic archive installer, verified QVP/QVL page store and source-verified Hafs text adapter. Host WorkManager orchestration remains outside the shared module until a host-injected worker trust provider is in place.
- :quran-reader-ui now owns the QVP page surface/QTD1 renderer and reusable tafsir, translation and audio controls. The main reader shell remains large and still directly depends on Azkar stores, settings and navigation.

- Added QuranReaderSurface as a host-neutral Compose reader shell around the extracted QVP page renderer. It accepts only host-supplied page/letter-layer bytes and exposes callbacks for search, page picker, bookmarks, tafsir, audio and downloads. No Quran text or sample page is fabricated in the UI module.


## Latest architecture checkpoint — standalone host and center integration (2026-12-29)

The earlier sections describe historical extraction stages. The current state is:
- `:quran-domain` owns the pure Quran models, target resolution, study coordinator, hifz mastery/review engine, search and attribution models.
- `:quran-data` owns the signed catalog client and parser, trust injection, pinned HTTP helpers, Quran offline package repository, QVP/QVL package integration, tafsir/word-meaning stores and workers, recitation catalogue/player/store/queue, and the private reader-library store.
- `:quran-reader-ui` owns reusable reader chrome/page rendering and the shared center components for plans, hifz, tasmee, topics, tafsir and content/download presentation.
- `:quranApp` is now an actual standalone host, not only a Gradle scaffold. It owns its independent application identity, preferences, calendar/time source, notification chain, private recording files, and host navigation.
- The Azkar host continues to own its own calendar/time, daily-plan integration, existing preference namespace and storage layout. Shared stores accept host-specific namespaces/roots; the Azkar defaults remain compatible.
- The standalone Activity connects the reader, signed download center, tafsir, reciter library, wird/khatmah, hifz/murajaah, tasmee recording, topics, word meanings, translations when installed, bookmarks, private ayah notes, search history, statistics and reader settings.
- Reader progress is fed to the domain coordinator using canonical ordinal ranges after explicit confirmation or sustained page reading followed by navigation. This is the data path that drives daily-plan progress.
- Audio catalogue validation and streaming are available. Offline recitation download is intentionally gated pending recording-specific rights review. Tasmee currently stores private recordings; automatic speech recognition/comparison remains out of scope until a suitable licensed offline solution is chosen.

### Remaining boundaries
1. Add a licensed translation-package installer and keep offline audio download gated by recording-specific rights.
2. Add automated Tasmee comparison only after accuracy, consent, privacy and licensing requirements are specified.
3. Add automated Tasmee comparison only after accuracy, consent, privacy and licensing requirements are specified.
4. Consider offline Tasmee comparison only after accuracy, consent, privacy and licensing requirements are specified.
5. Run grouped no-APK CI for both hosts and all shared modules. Do not build an APK or run emulator/device tests unless the user explicitly requests it.


## Download-center and audio-host boundary — 2026-12-29
- Standalone download UI now consumes the signed package catalog and pinned library definitions through the standalone download repository. It displays progress and exposes cancel/retry/removal only for stores that safely support those operations.
- Standalone recitation downloads pass a validated relative storage root to the shared worker. The worker rejects absolute/traversal paths and confines the resolved directory to the host app's private files directory. Azkar callers that omit the input retain the legacy Azkar path.
- Gradle host dependencies resolve the shared QVP AAR from the reader-ui subproject via the root project, avoiding Kotlin DSL dependency-handler resolution errors.
