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


## Pass 6 — Preference, worker, manifest and host-closure review (2026-12-28)

### Verified persistence inventory (source-level)
- QuranReaderScreen owns the SharedPreferences file azkar_quran_reader and directly reads/writes reader state beyond the dedicated settings repository. Reviewed key families:
  - Position/content: last_read_page, quran_reader_content_mode.
  - Text presentation: reader_font_scale, quran_word_zoom_step, reader_line_spacing.
  - Audio selection: quran_recitation_code.
  - Word/ayah colors: difficult_word_color, ayah_marker_color, ayah_selection_color.
  - Page/frame presentation: ornamental_frame_enabled/style/color/thickness/density/opacity; qvp_ornaments_enabled/style; qvp_ayah_marks_enabled; qvp_surah_header_enabled; qvp_page_frame_enabled; quran_3d_cards_enabled/depth; quran_page_card_3d_enabled; quran_text_card_3d_enabled; quran_surah_card_3d_enabled; quran_surah_header_frame_enabled; quran_media_player_enabled.
  - Share customization: share_template, share_as_image, share_include_quran_text, share_background_index, share_font_scale, share_frame_thickness, share_ornament_enabled, share_include_translation, share_include_tafsir, share_include_meanings, share_include_sources.
- Other independently persisted Quran stores identified: azkar_quran_reading_settings_v1 (reading preferences + wird schedule), azkar_quran_reflections (personal reflections), azkar_quran_library (bookmarks/library), and azkar_quran_download_center (download-center UI state).
- This is a concrete initial inventory, not proof that every preference access and migration edge is captured. QuranRecitationLibraryStore and offline package stores also own filesystem data; their exact directory/schema migration remains open.
- The dedicated reading-settings repository intentionally persists only presentation and wird settings; it does not subsume reader-local keys or reading progress. Migration must preserve stable key semantics and test import/export before standalone use.

### Worker and manifest trace
- Quran download workers are not manually registered in MainActivity. WorkManager requests are created by QuranDownloadCenterDialog and QuranRecitationLibraryDialog; source-level trace covered text/page, Quranics meanings, Quranpedia tafsir, Al-Muyassar, recitation surah and recitation clip flows.
- AndroidManifest.xml sets android:allowBackup="true", declares Azkar-specific playback/bubble services, prayer/daily-plan receivers, widget receiver and a FileProvider whose paths include Quran share paths. A standalone manifest must not inherit these host components or backup behavior by copy/paste.
- androidApp/build.gradle.kts pins the QVP 0.11.0 AAR by SHA-256 and declares ws.quran:quran-text:0.1.0. The current Gradle graph remains only :core-domain and :androidApp; no extracted Quran or standalone module exists.

### Branch ancestry evidence warning
- Recheck at this pass: main=2db77c0e9906ee6a36da2b465989dd106e018dbe and standalone-quran-app=85459199228606313b589d058f811dc2e1673b4f.
- GitHub compare returned status=diverged, ahead_by=49 and behind_by=1, while reporting the merge base as the exact main SHA and listing only the 13 documentation additions. These fields are internally inconsistent; do not infer safe ancestry from ahead/behind counters alone. No rebase, merge, ref movement or source change was attempted. Resolve with direct commit-parent/ancestry evidence before future integration.

### Gate 0 status
- Improved: reader preference families, separate stores, download worker launch points, manifest host components and QVP Gradle pins are now explicitly recorded.
- Still open: exhaustive repository-wide references and resource lookups; all preference reads/writes and data-directory schemas; WorkManager initializer/runtime factory behavior; package archive bytes and inner hashes; catalog signature cryptographic verification; edition rights; viewport/device/crash/gesture and daily-plan end-to-end acceptance.
- No application source/build files changed. No build, APK, emulator or device test was run. main was not modified.


## Pass 7 — Synchronize the latest verified main viewport correction (2026-12-28)

- During Pass 6, main advanced from 2db77c0 to d084af6 through five commits. The change set was inspected before synchronization.
- The source correction in c609d82 changes QuranWsPageSurface so MAGNIFY mode no longer invokes QVP zoomToStep; that command switches the renderer to STEPPED/reflow mode. The host now preserves native MAGNIFY scaling and only applies zoomToStep in non-MAGNIFY modes.
- This is a source-level correction to the mode conflict, not proof that the user's ~70% viewport utilization issue is solved. Actual page-area utilization and gesture behavior still require device acceptance.
- The latest main changes were merged into standalone-quran-app using a two-parent merge commit, preserving both histories. Merge commit: 8a648966ace4404f2aa6724f37aee34af2d63224. The branch now compares as 55 ahead / 0 behind main; compare file delta is only the 13 standalone-quran documentation files.
- The latest main verification check was in progress when inspected; signing-key check was skipped. No APK or emulator job was requested or started by this work. Do not mark the QVP correction device-verified until checks and device review finish.
- No changes were made to main. Gate 0 remains open; no module extraction started.


## Pass 8 — CI result and unrelated compile blocker (2026-12-28)

- GitHub Actions run 52308767442 for main commit d084af600784530a345ccc59704283903464b402 completed with failure in the Kotlin/tests/lint job.
- Exact compiler diagnostic: androidApp/src/main/java/ai/bfb/azkar/DailyPlanDashboardV2Preview.kt:600:39 — Unresolved reference: presentation. The failing task was :androidApp:compileReleaseKotlin and the debug compile also reported the same source error.
- This file is outside the Quran source change set from the five commits that advanced main (the only Kotlin file changed there was QuranWsPageSurface.kt). Treat this as a separate pre-existing/mainline build blocker; do not fold an unrelated daily-plan edit into the Quran extraction work without a separate scoped task.
- Tajweed payload verification step passed in the run. Quran catalog/page package validation steps were skipped because the workflow's source-change detector did not classify this commit as a Quran source-data change.
- APK build, emulator instrumentation and signing-key verification were skipped. No APK was produced.
- The CI result does not validate the new QVP correction because compilation failed before the quality job completed. Device acceptance remains open.


## Pass 9 — Comparison-driven viewport refinement and touch-safe sizing (2026-12-28)

- Rechecked branch heads and inspected the latest mainline changes before syncing.
- Integrated the mainline Mushaf viewport correction: remove redundant nested page insets, keep the native QVP printed-page renderer/verse geometry, and compact surrounding reader chrome.
- Latest touch-safe dimensions from QuranReaderScreen: top reader bar 40dp; combined footer bar 38dp; page-jump and surah picker cards 34dp high. Outer horizontal/vertical spacing was reduced to 2–3dp. These are source dimensions, not measured device viewport results.
- Integrated the Daily Plan compile fix: LaunchedEffect now keys on selectedDate rather than the out-of-scope presentation.date.
- Mainline quality workflow for exact head cb92fdd45c8e109ec26d0ea6fedacd5e6f57541e is queued as run 52310514220. Earlier runs for intermediate commits were skipped/cancelled by the workflow; do not treat them as pass or failure.
- Working branch merge commit: f4f49b12ab79f6ed95113d243c56245a5ccdb901. Verified compare: 68 ahead / 0 behind; only the 13 docs/standalone-quran files differ from main.
- Gate 0 remains open. The new page layout still needs real phone/MatePad portrait/landscape acceptance, page aspect ratio and touch/gesture review. No APK, emulator or device test was run.


## Pass 10 — Persistent data, backup boundary and share/resource closure (2026-12-28)

### Filesystem-backed Quran data
- Native 604-page package root: filesDir/quran-ws/madinah-pages-data-v0.7.0 (QVP/QVL page store). MainActivity's diagnostic/status surface also reads this path directly; host-specific path ownership must be replaced by a host-neutral package-store contract.
- QVP ornament asset root: filesDir/quran-ws/ornaments-data-v0.7.0/ornaments.qvo.
- Quran text offline package: filesDir/quran/offline-hafs-package.zip with .bak/.tmp/.corrupt recovery siblings.
- Recitations and ayah clips/timing: filesDir/quran/recitations/{recitation-code}/ with MP3, clips/, timing JSON, .part/.bak files.
- Tafsir packages: filesDir/quran/tafsir/{package-id}.zip with temporary/backup files.
- Tajweed scheme: filesDir/quran-ws/tajweed-v0.3.0/dar-al-maarifa.qtd.
- Share-card scratch output: cacheDir/quran-share/, exposed through the existing FileProvider path quran_share_cards. This is temporary data and should not be migrated as user content.
- Download workers also use cacheDir .part files for staged packages/audio; only verified installed packages belong in the durable standalone store.
- Existing bookmark/search history store: SharedPreferences azkar_quran_library (keys bookmarks, search_history). Reflections: azkar_quran_reflections/reflections_v1. Reading settings/wird: azkar_quran_reading_settings_v1 (reading_preferences, wird_schedule). Download center: azkar_quran_download_center/signed_catalog_url. Reader presentation: azkar_quran_reader with 38 discovered preference keys, including last_read_page, content mode, fonts/spacing, recitation, frame/ornament/3D settings, word/ayah colors and share customization. Preserve all keys/types/defaults in migration tests.
- The Amiri Quran font asset carries an OFL 1.1 notice. The Tanzil notice in assets/licenses explicitly states that it is a candidate terms record and that no Tanzil Quran text data is bundled there yet; re-check the exact source release notice before packaging.

### Backup, FileProvider and worker initialization boundary
- Current app manifest has allowBackup=true. Standalone host must set an explicit backup/data-extraction policy rather than inherit Azkar backup defaults, especially because Quran reflections are personal user content.
- Existing FileProvider authority is applicationId.fileprovider and exposes only cache/quran-share/. Standalone share export should use its own application ID authority and explicit cache-only paths.
- Source inspection found WorkManager 2.10.0 and CoroutineWorker subclasses; no app-owned WorkerFactory or explicit WorkManager.initialize call was found in the inspected Quran call paths. Default AndroidX Startup/merged-manifest initialization still needs build-manifest confirmation. Standalone workers must be scoped to their own app storage and unique-work namespace.
- No custom Application-level lifecycle/worker bootstrap was established by this pass. Confirm merged manifest, provider startup and worker construction when a standalone host skeleton exists.

### Gate 0 remaining
- Remaining: exhaustive app-wide reference/resource closure (including indirect resource names and all lifecycle routes); merged-manifest/WorkManager runtime verification; migration schema/import-export tests; independent package bytes/inner hashes/signature verification; per-edition redistribution rights; and physical-device viewport/gesture/plan acceptance.
- No application source or build file changed. No build/APK/emulator/device test was run. main untouched.


## Pass 11 — Correct diagnosis of the remaining Kotlin gate (2026-12-28)

- Exact-main CI run 52310514220 failed again in both debug and release Kotlin compilation at DailyPlanDashboardV2Preview.kt:600:39.
- The latest attempted replacement, selectedDate, is also unresolved because line 600 belongs to the separate DailyPlanDashboardV2Content composable. selectedDate is owned by the parent DailyPlanDashboardV2Screen and is not passed into the child.
- The child receives source: DailyPlanDashboardSource?, whose sealed interface explicitly exposes val date: LocalDate. The safe scope-correct effect key is therefore source?.date (alongside selectedWorkspace), not selectedDate or presentation.date. This is a source-level diagnosis only; no code patch was made in this Quran workstream.
- The failure occurs before Kotlin/test/lint completion. Tajweed payload verification passed; QVP page package, catalog signing and Tanzil packaging steps were skipped by workflow conditions. Signing, APK and emulator jobs were skipped.
- Keep this daily-plan compile correction separate from Quran feature implementation. Once corrected on the owning source branch, rerun exact-head Kotlin/tests/lint; then device-verify the viewport change.



## Pass 12 — reader preference and viewport-stage closure (2026-12-28)

### Reader persistence inventory
- Direct QuranReaderScreen.kt access uses SharedPreferences file azkar_quran_reader and 38 literal keys:
  ayah_marker_color, ayah_selection_color, difficult_word_color, last_read_page, ornamental_frame_color, ornamental_frame_density, ornamental_frame_enabled, ornamental_frame_opacity, ornamental_frame_style, ornamental_frame_thickness, quran_3d_cards_enabled, quran_3d_depth, quran_media_player_enabled, quran_page_card_3d_enabled, quran_reader_content_mode, quran_recitation_code, quran_surah_card_3d_enabled, quran_surah_header_frame_enabled, quran_text_card_3d_enabled, quran_word_zoom_step, qvp_ayah_marks_enabled, qvp_ornament_style, qvp_ornaments_enabled, qvp_page_frame_enabled, qvp_surah_header_enabled, reader_font_scale, reader_line_spacing, share_as_image, share_background_index, share_font_scale, share_frame_thickness, share_include_meanings, share_include_quran_text, share_include_sources, share_include_tafsir, share_include_translation, share_ornament_enabled, share_template.
- Separate SharedPreferencesQuranReadingSettingsRepository uses azkar_quran_reading_settings_v1 with JSON keys reading_preferences and wird_schedule. Its model includes paper theme, landscape, tajweed/difficult-word settings, selected tafsir, surah banner, wird completion behavior, recurrence and scheduled surah rules.
- These are not interchangeable stores. Migration must preserve types/defaults and JSON schema, and keep reading progress, bookmarks, reflections, schedules and downloaded package metadata in their own migration domains.

### Native viewport path
- Stages 0/1/2 are present. Stage 0 uses QVP CONTINUOUS/default fit. Stages 1 and 2 request QVP MAGNIFY and fillHeight=true; stage-1 bottom controls remain visible, while stage 2 removes footer/frame and overlays an exit-focus action.
- fillHeight is documented as increasing printed line leading to use viewport height without stretching glyphs. The host does not set a measured global scale; actual width/height utilization is governed by QVP layout and must be measured on devices.
- Toggling fillHeight calls relayout() and resetView(). QVP MAGNIFY intentionally avoids zoomToStep because that switches to STEPPED/reflow. Marker overlay positions read QVP viewScale/viewOx/viewOy.
- No physical viewport measurement, page aspect-ratio result, or gesture acceptance is available. Do not claim the 60–70% utilization issue is solved from these source paths.

### Gate 0 status
- Preference key enumeration advanced; all 38 direct reader keys and the separate settings JSON store are now recorded.
- Remaining: call-site closure for every preference read/write, indirect resource/lifecycle closure, migration schema/import-export tests, merged-manifest startup verification, independent package bytes/signature/rights, and phone/tablet device acceptance.
- No app source/build changes, APK, emulator or device test in this pass.



## Pass 13 — upstream QVP 0.11.0 layout contract (2026-12-28)

### Exact upstream version reviewed
- Reviewed quran-ws/quran-engine tag v0.11.0 at commit 3b65c408c4e97c8ad852379669a29c41fb121503. GitHub reports the annotated tag signature as valid. This verifies the upstream tag object, not the downloaded AAR bytes; the app still pins the AAR SHA-256 separately.
- Reviewed packages/android/qvp/.../QvpPageView.kt, crates/qvp-core/src/layout.rs, crates/qvp-core/src/zoom.rs and upstream layout/zoom conformance tests.

### Confirmed rendering semantics
- QVP MAGNIFY scales the already-laid-out printed page as a view transform; it does not reflow rows. CONTINUOUS and STEPPED are reflow-oriented zoom policies.
- fillHeight is not a page-scale multiplier. It computes extra leading between printed lines so the page/grid can fill the available viewport height; it never tightens below printed spacing and does not stretch glyphs or alter horizontal text width.
- QVP fits a printed page as a whole using fitScale/fitX/fitY. The host QvpPageView layoutSpec does not override maxAspectSlack (QvpLayoutSpec default is 0), so content width is the viewport width; fitScale still shrinks/centres the page when its height is the limiting dimension.
- The app's stages 1 and 2 both request MAGNIFY and fillHeight=true. Stage 2 additionally removes the page frame and bottom chrome; there is no separate initial zoom multiplier between stages in the inspected host code.
- Therefore stage 1/2 do not independently widen the printed page. Stage 1 primarily uses available vertical space by opening line leading; stage 2 gets a taller viewport by removing chrome/frame. In landscape, a whole-page fit can remain narrow because page aspect ratio and available height are limiting. This is an evidence-based source finding, not yet a device measurement.
- QVP's page view exposes its native fit geometry and pan/zoom transform; the host's 3D marker overlay already uses viewScale/viewOx/viewOy. Do not introduce reflection or a second layout engine.

### Implementation decision
- Do not change the native page's aspect ratio, clip Quran text, or crop printed margins by guesswork.
- Before changing stages, measure page bounds and compare fitScale/contentW/contentH for representative 604-page layouts across phone/tablet portrait/landscape, with/without ornament dress.
- Stage contract must explicitly distinguish: whole printed-page fit; expanded bordered presentation; and focus presentation. If focus requires a width-first magnification with vertical pan, it must be a deliberate separate interaction and pass word-hit/ayah-overlay/gesture tests.
- No app source/build change, AAR download/hash verification, APK, emulator or physical-device test in this pass.



## Pass 14 — Tafsir lifecycle and branch verification (2026-12-28)
- Quranpedia archive integrity is now checked after process recreation before its installed coverage is reported or commentary is exposed. The check covers all 114 surah payload hashes, sizes, ayah references/counts and the aggregate digest.
- Both Al-Muyassar and Quranpedia pinned downloads now retain partial data on transient I/O failures and use validated HTTP byte ranges on retry; final SHA-256 remains mandatory before installation.
- Added instrumentation fixtures for store recreation and corrupted archive rejection.
- Enabled the standalone branch in the no-APK Android verification workflow. Run #7216 is in progress; only setup and source integrity steps have passed so far.
- No APK/emulator/device test; main remains unchanged.
