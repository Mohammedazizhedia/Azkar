# Handover — Azkar

## Repository
- Repository: https://github.com/Mohammedazizhedia/Azkar
- Visibility: Private
- Branch: `main`
- Current product version: `0.2.0-dev`
- Current build number / Android versionCode: `5`

## Verified build evidence
- Latest push run #47402093966 completed with conclusion `skipped` because the development commit was not marked `[build]`. This is not a build or test result. The final `[build]` commit is reserved for the end-of-implementation validation checkpoint.
- Earlier GitHub Actions Android Build run #9 succeeded on commit `2385bbe3b8b5361cef79218bdcf324c9e8bece49`.
- Artifact: `azkar-debug-apk` (17,588,373 bytes).
- GitHub-reported artifact SHA-256: `94d47266954168cab3ff1a02df6f368604481cecca59df78d20e95362596adbc`.
- Run URL: https://github.com/Mohammedazizhedia/Azkar/actions/runs/47345148066
- This is historical evidence for that commit, not proof that the current HEAD was built.

## Current implementation facts
- Android Kotlin + Jetpack Compose project; namespace/applicationId `ai.bfb.azkar`.
- Debug build adds `.debug` to applicationId and `-debug` to versionName.
- Android build workflow supports manual dispatch and a guarded push trigger; the final commit message must contain `[build]` to run the full build automatically.
- Release signing is configured in Gradle/workflow but a new signed Release validation and update-over-install test remain pending.
- `MainActivity.kt` now renders batch-1 morning/evening cards from the bundled JSON asset. A locally approved package takes precedence; otherwise the bundled DRAFT is displayed with an unverified-content warning and staged locally for review.
- Four legacy palettes are wired to the UI; all 16 retained theme directions, Light/Dark/System variants, and a complete design system remain open.
- Glance widget is a basic foundation, not Widget Studio.
- HarmonyOS native implementation is not present in the current Android project.

## Current content foundation (2026-12-04)
- `docs/content/SEED_BATCH_01.md` inventories 24 morning and 22 evening placements with stable placement IDs and initial targets.
- `docs/content/CONTENT_SCHEMA_V1.schema.json` defines the versioned package shape, canonical dhikr records, collection placements, count options, provenance, and editorial status.
- `docs/content/CONTENT_LIFECYCLE.md` defines revisioning, diff classification, approval, rollback, and user-state isolation.
- Typed Kotlin domain models now exist at `androidApp/src/main/java/ai/bfb/azkar/domain/content/ContentModels.kt`.
- JUnit tests for those models exist at `androidApp/src/test/java/ai/bfb/azkar/domain/content/ContentModelsTest.kt`; they have not been executed.
- Runtime foundations now exist: `ContentPackageJsonCodec.kt` for schema-v1 JSON, `LocalContentPackageStore.kt` for atomic staging/current snapshots, explicit draft-to-review transition, approval, and rollback, and `ContentPackageDiff.kt` for stable-ID diffing and review fingerprints, and `ContentPackageJsonValidator.kt` for strict structural validation before decoding, `ContentRepository.kt` for the application boundary, and `LocalContentRepository.kt` for the local adapter. Approval requires a fresh matching fingerprint. Strict dependency-free schema-v1 structural validation now runs before JSON decoding via `ContentPackageJsonValidator.kt`; validator tests are authored but not executed. Codec/store automated tests remain authored but unexecuted. A first Compose content-management screen now supports JSON paste and Android document-picker import, strict decode validation, local draft staging, draft-to-review, diff summary, and fingerprint-gated approval. The document picker reads JSON only and enforces a 5 MiB input limit while streaming. The repository now exposes staged and approved revision listings; the UI can reopen saved drafts/reviews, show approved history, and confirm rollback to a selected approved snapshot. Approval moves the staged entry out of the pending queue while retaining its immutable approved snapshot. Pending batch ID/revision are persisted in UI preferences so the review can be reopened after screen recreation. Home-screen integration now reads the approved local package first; if none exists, it displays the bundled DRAFT as an explicitly unverified preview. The DRAFT is staged locally on first launch so it appears in revision history. The card now exposes a picker only for USER_SELECTABLE count alternatives; the selection is persisted as an item override while preserving current progress. UI/restart verification remains pending.
- The first user batch is now transcribed into `docs/content/seed-batch-01.v1.json` as DRAFT revision 1: 47 canonical records and 46 placements (24 morning, 22 evening). Repetition variants and the after-Fajr note are included. All records remain `user_submitted_unverified`; editorial review and approval are pending.
- User resubmissions must create a new batch revision and a reviewable diff; never overwrite historical source material.
- Keep progress, count overrides, favorites, notes, sessions, and custom ordering outside seed content.

## Open issues
1. Audit schema-validator coverage and add store recovery edge-case tests.
2. Add detailed field-level diff drill-down and improve revision-history ordering/metadata; design secure XLSX parsing before adding spreadsheet import.
3. Transcribe the first batch fully from its exact original source; preserve wording and mark religious attributions unverified until reviewed.
4. Complete editorial verification, then use the management screen's draft → review → diff → approval flow; verify approved content is loaded on next app launch without mixing counters/settings with seed content.
5. Add real editable custom groups/categories, ordering/move operations, and 30-day trash for manual deletion.
6. Complete Eyes-free/one-handed controls, Focus Mode UI tests, completion Undo edge cases, and post-approval live content refresh.
7. Execute the complete unit/instrumentation/Compose/migration test plan after the implementation batch is complete; tests are currently authored but not executed.
8. Signed Release is configured but unvalidated. Do not promise update-over-install until package ID and signing certificate match are proven.

## Latest implementation baseline
- Counter rules: `androidApp/src/main/java/ai/bfb/azkar/domain/CounterRules.kt`.
- Content models: `androidApp/src/main/java/ai/bfb/azkar/domain/content/ContentModels.kt`.
- Content model tests: `androidApp/src/test/java/ai/bfb/azkar/domain/content/ContentModelsTest.kt`.
- Counter tests: `androidApp/src/test/java/ai/bfb/azkar/domain/CounterRulesTest.kt`.
- Current UI and sample content: `androidApp/src/main/java/ai/bfb/azkar/MainActivity.kt`.
- Build metadata is centralized in root `VERSION` and `BUILD_NUMBER`.
- Content implementation commits: `d5b49f5b0106fcf4af81c65c1323988155eb50ac` (models), `3d75726f85bd25cff4daa99ecae8f4b316c3f0c8` (model tests), `18c7c2505821d6e52b5ff551c3a8da653bd80211` (JSON codec), `8091582c0d9ec455edcd1dc8de23df288594d91d` (AtomicFile recovery read), `bfc417dd3fcf6fdb9c1c479daf4a2ff7bfe7411c` (diff), `2e66c72a00472178c3907a95b1fc859c0f9d6464` (fingerprint-gated approval), `ba42babd79e4d475c903e14675d84c4cc4680339` (diff tests), and `7542631c0572874fe8f81626bfea1095b806a37e` (draft-to-review transition).

## Next execution
1. Continue Stage 5 with editable custom collections, trash, advanced Focus Mode, and favorites/notes migration safety.
2. Complete Stage 4 navigation/state extraction, data migration strategy, and the full 16-theme/appearance system after visual approval.
3. Complete Stage 3 mockups and accessibility review; obtain the exact selected bilingual icon binary before applying launcher resources.
4. Continue Widget Studio, prayer utilities, Quran/recitation, backup/sync/security, professional features, and native HarmonyOS.
5. After implementation is complete, run the full test plan, fix failures, then create the final commit marked `[build]` and verify Debug + signed Release artifacts, checksums, and update-over-install.

## Session rules
- Read `PROJECT_STATE.md` and this file first.
- Treat code and successful CI/device evidence as truth; roadmap checkboxes are not proof.
- Preserve every approved requirement. Do not remove scope without explicit user approval.
- Final visual implementation requires user approval; final project acceptance requires the user to say **اعتمد**.
- The user requested full testing and fixes after implementation is complete; do not run the final validation early. Never commit signing secrets.


## Batch-1 runtime connection — 2026-12-04
- Bundled asset: `androidApp/src/main/assets/content/seed-batch-01.v1.json` (same 40,580-character JSON as the docs package at time of integration).
- Home list is now driven by the 24 morning and 22 evening placements and their canonical records, not the three demo cards when the package is available.
- Initial targets come from each placement's default, otherwise its first selectable option, otherwise 33. Stable placement IDs key persisted counter progress and item overrides.
- Approved local content takes precedence over the bundled asset. With no approved current package, the bundled DRAFT is displayed only as a clearly warned, unverified preview and is staged locally for management/review.
- Four home collection filters and the USER_SELECTABLE alternatives picker are implemented. Post-approval live refresh without relaunch remains follow-up work.
- No build or tests have been executed for this integration. Current HEAD has no validated APK.


## Brand identity phase started — 2026-12-04
- Active phase: Stage 2 — Brand identity proposal and review.
- Draft: `docs/BRAND_IDENTITY_PROPOSAL.md` v0.1. It includes brand principles, provisional core palette, Arabic/Latin typography candidates, iconography/motion principles, accessibility foundations, and eight theme directions.
- Proposal is not approved. Do not replace the current app theme, lock the logo/typeface, or change app icon/assets before the user explicitly approves.
- Next: review proposal with user, select/revise direction, then create comparative sample screens/moodboards and validate Arabic shaping, contrast, RTL/LTR, Light/Dark, and tablet layouts.


## Brand identity and theme library update — 2026-12-04
- Updated proposal: `docs/BRAND_IDENTITY_PROPOSAL.md` v0.2.
- User explicitly requested retaining all 16 theme directions: Emerald Sanctuary, Moonlit Indigo, Dawn Sandstone, Jade Horizon, Obsidian Halo, Pearl & Sage, Twilight Plum, Desert Night, Sage Harmony, Evening Rose, Serene Gray, Soft Beige, Twilight Lavender, Dusty Rose, Dune Warmth, and Mist Aqua.
- All 16 are planned as selectable themes with separately tuned Light and Dark variants, contrast validation, Arabic RTL, scalable text, and phone/tablet support.
- The user's choice retains the full set; it does not finalize exact hex values, font, logo, or authorize replacing the current application UI. Keep the visual implementation approval gate.


## Stage 3 design and selected icon — 2026-12-04
- Current phase: Stage 3 — Screen and widget design; baseline is `docs/STAGE_03_SCREEN_DESIGN.md` v0.1.
- User selected the latest ornate bilingual icon concept with «أذكار» and “Azkar”. This is the selected artwork direction. The exact image binary is not yet in the repository; do not substitute a new variant or claim the launcher icon has been applied.
- Next design work: prepare comparable screen mockups for Home (phone/tablet), Dhikr Card (incomplete/completed), Focus Mode, Settings appearance preview (all 16 themes, Light/Dark), and Widget Studio; then obtain user review before final UI implementation.
- Keep all 16 theme directions. Do not lock exact palettes/fonts or modify app UI before the review gate.
- The Stage 3 document is a specification, not a completed design approval or build artifact. No Android source, version, signing, or launcher resources were changed in this milestone.

## Stage 3 wireframe blueprint — 2026-12-04
- Added `docs/STAGE_03_WIREFRAMES.md` v0.1 with concrete phone/tablet layouts and interaction contracts for Home, Dhikr cards, Focus Mode, Collections/content management, Statistics, Settings, and Widget Studio.
- Stage 3 is still active; do not mark screen design complete. Visual mockups and user approval are still required before production UI changes.
- Exact selected bilingual icon image is not yet available as a repository binary. The user also supplied a Gemini share link, but its contents were not accessible; request an image attachment before using or editing that artwork.
- No Android source, build metadata, signing configuration, icon resources, or user data changed in this milestone.

## Stage 4 architecture foundation — 2026-12-04
- New architecture baseline: `docs/ARCHITECTURE.md` v0.1.
- New typed settings domain contract: `androidApp/src/main/java/ai/bfb/azkar/domain/settings/AppSettings.kt`.
- New settings tests: `androidApp/src/test/java/ai/bfb/azkar/domain/settings/AppSettingsTest.kt` (authored, not executed).
- Stable IDs exist for all 16 retained theme directions; font scale is bounded 0.85–1.60; completion behavior defaults to KEEP_VISIBLE; global repetition default must be positive.
- This is domain groundwork only. Existing `MainActivity.kt` settings logic and SharedPreferences keys remain unchanged. Next Stage 4 task: implement a backward-compatible adapter and tests before migrating UI state.
- Stage 3 visual mockups, review, and approval remain outstanding; Stage 4 groundwork does not mark Stage 3 complete.
- No build/tests executed; no signing, version, icon, or user data changed.

## Stage 4 settings persistence adapter — 2026-12-04
- Adapter: `androidApp/src/main/java/ai/bfb/azkar/data/settings/SharedPreferencesSettingsRepository.kt`.
- Instrumentation tests: `androidApp/src/androidTest/java/ai/bfb/azkar/data/settings/SharedPreferencesSettingsRepositoryTest.kt` (authored, not executed).
- Adapter uses the existing `azkar_preferences` store and reads legacy `palette`, `font_scale`, and `global_target`; it adds typed keys for new settings. It maps only the four legacy palette equivalents and does not coerce other themes.
- `MainActivity.kt` still reads/writes preferences directly. Do not switch the UI or delete old keys until tests are run and behavior is checked. Next Stage 4 tasks: test/build checkpoint, integrate the adapter, extract navigation/use cases, and decide database migration strategy.
- No build/test execution is claimed. Stage 3 mockups/review also remain pending.


## Stage 4 settings UI wiring — 2026-12-04
- Latest change: `MainActivity.kt` now loads and saves the currently exposed palette, font-scale, and global repetition settings through `SharedPreferencesSettingsRepository`.
- Legacy keys are still mirrored by the adapter. Counter progress, category/item overrides, and content package state were not migrated.
- This change has not been compiled or tested. Do not infer build success from prior historical runs.
- Remaining: all-16 theme UI, Light/Dark/System mode, completion behavior and accessibility controls, navigation/use-case extraction, test execution, and database/migration decision.
- Continue to preserve existing preference keys and the selected bilingual icon direction. The original icon binary still needs to be attached/committed.


## Final build trigger
- `.github/workflows/build-android.yml` now supports both manual dispatch and a guarded push trigger.
- A push to `main` runs the build job only when the head commit message contains `[build]`; routine development/documentation commits skip the job.
- After implementation and tests are complete, make the final version/source commit with `[build]`, then inspect the workflow run and both APK artifacts. No final build has run yet.

## Stage 5 count alternatives picker — 2026-12-04
- `MainActivity.kt` now carries package count options into the card model and exposes a picker only for `USER_SELECTABLE` definitions with multiple options.
- Choosing an option reuses the existing target-change handler, saves it as an item override, and preserves current completed progress.
- Fixed and editorial-review-required options are not exposed.
- No build or UI test has verified this new Compose interaction yet.

## Latest Stage 5 implementation increment — 2026-12-04
- Counter progress is now accessed through `SharedPreferencesCounterProgressRepository`, preserving the legacy `progress_<placementId>` keys. Increment, decrement, and target-change writes use this adapter; target/custom/category keys remain unchanged.
- Instrumentation tests cover legacy progress reads, save isolation from other preference keys, duplicate IDs, and normalization of negative values. Authored, not executed.
- Home has four collection filters: morning, evening, after-prayer, and general.
- Approved local content now takes precedence exclusively. The bundled DRAFT is only a fallback when no approved package exists; this fixes the previous merge behavior that could show a DRAFT beside approved content.
- A current-progress summary by collection and dhikr is available. It is not a daily or historical report.
- Remaining Stage 5: persistent focus sessions/recovery, Focus Mode, completion semantics, undo/trash, favorites/notes/custom ordering, and Excel import.
- No build or tests have been run for this increment.

## Focus Mode and session recovery — 2026-12-04
- Domain model: `domain/session/FocusSessionState.kt`.
- Repository: `data/session/SharedPreferencesFocusSessionRepository.kt`; store name is `azkar_sessions`, separate from counter and content storage.
- Main UI can start/resume a session, navigate through the selected collection, count up/down, temporarily hide the focus dialog, and finish the session.
- Keep-screen-on in Focus Mode is controlled by typed setting `keepScreenOnInFocusMode`; it is off by default and only applies while Focus Mode is visible.
- Tests: `FocusSessionStateTest.kt` and `SharedPreferencesFocusSessionRepositoryTest.kt`; authored, not executed.
- Remaining: device validation, Eyes-free/one-handed controls, session history for daily analytics, completion behavior/Undo/trash, and Compose interaction tests.
- No build or runtime verification is claimed.

## Handover correction — 2026-12-04
- Latest Stage 5 work includes the counter-progress repository, four collection filters, current-progress statistics, and resumable Focus Mode.
- Active focus session state is persisted independently from counter progress and content packages. Keep-screen-on is optional and off by default.
- The latest test classes are authored but have not been executed; no build result is claimed for current HEAD.

## Favorites implementation — 2026-12-04
- Repository: `data/user/SharedPreferencesFavoritesRepository.kt`, separate preference file `azkar_user_library`.
- Dhikr card bookmark is now interactive; favorites are accessible through the home collection filter.
- Focus Mode started from favorites navigates only the favorite entries.
- Android instrumentation tests are authored but not executed. Stable-ID migration when editorial content changes IDs remains open.

## Personal notes
- Repository: `data/user/SharedPreferencesNotesRepository.kt`, preference store `azkar_user_notes`.
- Each dhikr card has a personal note editor with save/delete; note content is capped at 2,000 characters and stored separately from canonical text.
- Notes are local plaintext in the current implementation, not encrypted. Encryption/key management is still pending Stage 10.
- Instrumentation test is authored but not executed.

## Completed session history and analytics
- Added `FocusSessionSummary` and completed-session history in `SharedPreferencesFocusSessionRepository`; history is stored in the `azkar_sessions` file and bounded to the latest 500 entries.
- Finishing a focus session archives its start/end time, collection, and Focus Mode increment count, then clears active state.
- Statistics now show all-time session count/elapsed duration, today's sessions and increments, rolling seven-day sessions and increments, plus current counter progress by collection.
- Duration is wall-clock elapsed time; daily/week grouping uses the device's current system timezone. Full daily plan, streaks, heatmap, monthly/yearly breakdowns remain open.
- Session model and repository tests are authored but not executed.

## Completion behavior settings
- `AppSettings.completionBehavior` is now wired to settings UI: Keep Visible (default), Hide with Undo, Advance with Undo.
- List Hide mode uses a local-date-scoped hidden-ID set; list Advance mode scrolls to the next visible item. Both expose a 10-second snackbar Undo that reverses the completion tap.
- Focus Mode intentionally remains manual navigation and does not apply list hide/advance behavior; the settings screen says so.
- UI tests for snackbar timing, day rollover, list boundaries, and concurrent target changes are pending.

## Latest execution checkpoint — 2026-12-04
- The latest workflow run associated with development HEAD was skipped by the guarded workflow because its commit message did not contain `[build]`; no build was performed.
- Current code now includes Focus Mode/session history, favorites, notes, collection filters, current/today/seven-day statistics, and list completion behavior settings. These changes remain uncompiled and untested.
- The final test/build gate is still pending by design until the implementation scope is complete.

- Latest guarded push run: #47402301250; workflow created, but its Android Build job concluded `skipped` because this was a development/documentation commit without `[build]`. No APK was built.

## Widget Studio handover — 2026-12-04
- New specification: `docs/WIDGET_STUDIO_SPEC.md`.
- Verified current baseline: `AzkarWidget.kt` is a static hard-coded Glance widget. Receiver and manifest registration exist, but there is no persisted counter binding, direct increment action, per-instance configuration, or Widget Studio.
- Do not call the widget complete. Implement Single Dhikr Counter first, reusing the existing stable placement IDs and counter-progress store; then add collection mode, layouts, per-instance configuration, and studio preview.
- Preserve approved-package precedence, independent user state, and the no-private-notes-on-widget rule. Widget acceptance tests are listed in the spec and must be executed during final validation.

## Widget product clarification and content-library foundation — 2026-12-04
- Two widget families are now explicit: (1) app-linked widgets using approved content and canonical counter progress; (2) independent dashboard widgets for user-entered Quranic text/dhikr, prayer times, Arabic weekday/date, and combined layouts.
- Added `domain/widget/WidgetContentItem.kt` and `data/widget/SharedPreferencesWidgetContentLibrary.kt`. The independent local library supports load/upsert/delete and keeps text separate from app dhikr, notes, favorites, and counter progress.
- Quranic body text is preserved exactly as entered; do not claim authentication or auto-correct it. Optional source/reference is user-entered.
- Tests added: `WidgetContentItemTest.kt` and `SharedPreferencesWidgetContentLibraryTest.kt`; authored, not executed.
- Current static Glance widget remains unchanged. No editor UI or new widget rendering has been implemented yet.
- Next: editor UI (add/edit/delete/pin/reorder/preview), selected-text widget, Arabic weekday/Gregorian date, prayer-time settings/provider/manual fallback, then app-linked counter widget. Full requirements are in `docs/WIDGET_STUDIO_SPEC.md`.


## Multi-instance prayer and calendar dashboard foundation — 2026-12-04
- User requirement: allow multiple independent dashboard widgets, each with its own composition, design, and resizable layout. The composition can include Arabic weekday, clock, Gregorian date, Hijri date, prayer times, next prayer, countdown, and selected independent text.
- Added `domain/widget/DashboardWidgetConfig.kt` and `data/widget/SharedPreferencesDashboardWidgetConfigRepository.kt`. Per-instance configuration is keyed by Android AppWidget ID; layout, ordered elements, theme, selected text IDs, Arabic digits, seconds, and Hijri adjustment are stored separately for each instance. Theme candidates include all 16 directions already retained in project requirements.
- Added prayer schedule/preferences domain models and local repository. Settings include manual/calculated source, calculation method, Asr method, high-latitude rule, timezone, time format, and manual Fajr/Sunrise/Dhuhr/Asr/Maghrib/Isha values. No location permission is requested by this foundation.
- Added `PrayerCountdownCalculator`: five obligatory prayers are considered for the next-prayer countdown; Sunrise is shown as a schedule landmark but not counted as salah. Tomorrow's schedule is needed after Isha.
- Added Arabic weekday/Gregorian date and Android/JDK Umm al-Qura Hijri formatter with explicit bounded day adjustment.
- Tests were added but not executed. This does NOT yet render a dashboard or provide verified calculated prayer times. `AzkarWidget.kt` remains static. Next: build the configuration/editor UI, then a Glance renderer that consumes per-instance config, implement reliable prayer calculation/provider with documented local settings and manual override, and schedule conservative time/date refreshes. Do not claim widget resizing/multiple rendered designs until tested on launchers.
\n\n## Widget Studio UI and Glance dashboard integration — 2026-12-04\n- `WidgetStudioScreen.kt` is now connected from Settings. It discovers installed `AzkarWidgetReceiver` AppWidget IDs and allows each installed instance to have its own compact/standard/expanded selection, ordered elements, theme, selected content IDs, Arabic digits, seconds, and Hijri adjustment. To create multiple copies, add Azkar widgets from the launcher's widget picker, then configure each ID in Studio.\n- The independent content editor now supports Quranic text, dhikr, and free text with add/edit/delete, pin/unpin, move up/down, reference, and approximate preview. Manual order is persisted in `WidgetContentItem.sortOrder`.\n- `AzkarWidget.kt` now renders configured independent dashboard elements: Arabic weekday, clock, Gregorian date, Umm al-Qura Hijri date, manual prayer schedule, next prayer/countdown, and selected user text. It uses per-instance config and distinct preliminary palette mappings for all 16 candidate themes.\n- The prayer editor stores a manual fixed daily timetable and calculation preferences, but no astronomical calculation engine or date-specific schedule provider exists yet. No device location permission is requested. Do not describe manual values as automatically calculated.\n- Widget updates are requested immediately after Studio changes and periodically every 15 minutes on a best-effort WorkManager schedule, with the provider's 30-minute refresh as backup. Countdown can therefore be stale between updates; minute-accurate behavior remains open. Compact/standard/expanded alter density/font sizing; launcher resize support is enabled in metadata but not validated.\n- The app-linked counter widget modes are still pending. Unit and instrumentation test sources are authored only; no build or tests have been executed for this increment.

- Added `WidgetRefreshWorker` using WorkManager with a 15-minute periodic request; Android may defer execution, and the widget provider retains its 30-minute periodic fallback. This improves countdown freshness but does not provide minute-accurate timing.


- Follow-app theme now resolves through saved app appearance/theme; all 16 dashboard candidate themes have distinct preliminary Glance palette mappings. Clock/prayer times/countdown honor Arabic digits, clock format honors 12/24-hour preference, and Hijri day adjustment is available in Studio.\n- Studio handles system Back and fails safely on unreadable per-widget config. Studio prunes stale configurations for AppWidget IDs no longer installed when it opens.\n- WorkManager requests a best-effort 15-minute refresh; provider metadata remains a 30-minute fallback. Android can defer work, so the countdown is not guaranteed to tick each minute.

## Latest GitHub checkpoint — 2026-12-04 19:25 UTC
- HEAD: `871bb68b5ccabd4f9169113bf9f86b3b7a4f94a3` (`refactor: simplify follow-app theme resolution`).
- Associated push workflow run: `47408187132`; conclusion `skipped` because this development commit did not contain the guarded `[build]` marker. No APK was generated and no compile/test result is available for the latest widget work.



## Implementation checkpoint — 2026-12-04
- Batch selection is now connected to the home list: select individual dhikr, select the current collection, select several built-in collections or saved custom groups, and save the current selection as a reusable custom group.
- Share uses Android Sharesheet; export supports TXT, Markdown, JSON, CSV, and HTML. CSV has a UTF-8 BOM for spreadsheet compatibility and prefixes formula-leading cells to reduce spreadsheet formula injection. A JSON/CSV importer converts CSV rows to a DRAFT package; direct XLSX parsing is not implemented.
- Added custom group persistence and 30-day trash with Undo, restore, and expired-item hiding. The canonical content package is not mutated by soft deletion.
- Added local counter activity events and daily / 7-day / 30-day summaries, activity bars, and current streak. Events are stored locally and pruned to one year; not synced.
- Added offline solar prayer calculation methods and manual coordinate entry. Calculations are approximate; no GPS permission or official local timetable feed is used. Polar sunrise/sunset cases fail safely.
- Added an app-linked Glance counter element with +/− actions that use the same counter-progress repository and append activity events.
- App now has sixteen preliminary theme directions with Light/Dark/System variants; accessibility controls include reduce motion and haptics.
- Current-HEAD tests/build/device validation is still pending. Workflow now runs unit tests and lint before APK packaging when triggered. Do not report success until a current run finishes successfully.
- Remaining major scope: direct XLSX import, encrypted backup/sync, Quran/recitation/Qibla, HarmonyOS native app/widgets, approved launcher icon binary, final visual/accessibility review, and full device verification.



- Share format selection now supports TXT, Markdown, JSON DRAFT package, CSV, and HTML through Android Sharesheet. Personal notes are opt-in for text/CSV/HTML and excluded from JSON content packages.
- Added a basic Content Integrity Report for current and staged content; it surfaces unverified count, missing reference/virtue metadata, duplicate body groups, and unlinked placements. It is a technical check, not religious authentication.
- Added Qibla bearing calculation and widget element based on manually entered coordinates; it reports degrees from true north and does not use a magnetic compass sensor.

## User-requested premium appearance and preset compositions — 2026-12-04
- The user requires widgets as a first-class feature on Samsung S25 Ultra and Android tablets, with multiple instances, multiple sizes, distinct combinations, and per-instance control of colors, fonts, content, and actions. HarmonyOS 4.2 requires a separate native implementation and validation.
- Added per-instance background modes: SOLID, GLASS, and TRANSPARENT, plus adjustable opacity (20–100%). GLASS is a translucent color layer, not a live blurred backdrop; launcher rendering of alpha/transparent backgrounds varies and must be device-tested.
- Added ready-made composition presets in Widget Studio: Time & Date, Prayer Board, Full Daily Dashboard, Texts & Adhkar, Dhikr Counter, and Prayer & Qibla. Each preset remains editable through element selection and reordering.
- The widget configuration repository reads older records with safe defaults (solid, 78% opacity) and persists new appearance fields per AppWidget ID.
- New unit and instrumentation assertions cover background mode/opacity; sources are authored only until the current HEAD build and test run completes.
- Do not claim glass blur, per-minute countdown, resize compatibility, or S25 Ultra/tablet validation until verified on the actual launchers/devices.



## Intermediate CI evidence and current version
- Successful historical checkpoint: Run 47414578430 on commit 023bedda7c99d23c8d44f23f4314d6fb3d0fbd6a. 59 JVM unit tests passed; lint had 0 errors / 9 warnings; Debug and signed Release APK packaging succeeded; release checksum matched.
- That checkpoint predates the later Qibla, content integrity, multi-format share, smart suggestion, and version 0.3.0-dev build 6 changes. Do not use it to claim current HEAD passes.
- Current version files are 0.3.0-dev / build 6. Workflow now includes emulator instrumentation and apksigner/version metadata verification; run these on current HEAD before claiming completion.


## 2026-12-04 — Quran and prayer handover
- New domain package: `domain/quran/QuranPackageModels.kt`; test: `domain/quran/QuranPackageManifestTest.kt`.
- Package model enforces Hafs/Uthmani metadata, 114 surahs, 6,236 ayahs, source/license URLs, and 64-character SHA-256; `QuranPackageIntegrity.verify` compares package bytes before loading.
- QuranAyah preserves exact text; QuranSearchNormalizer is search-only. Tajweed ranges are bounds-checked. Tafsir manifests cover Ibn Kathir, al-Tabari, al-Sa'di, and al-Muyassar.
- PrayerMinuteAdjustments model and persistence are wired; Widget Studio exposes five per-prayer correction fields. Widget schedule applies corrections to manual and calculated data.
- New prayer unit test covers offsets; instrumentation source covers preference round-trip. Tests are not yet executed on current HEAD.
- Tanzil Uthmani 1.1 is a candidate source under verbatim-only terms; keep its exact notice and attribution. Do not normalize its displayed text. Tajweed segment metadata, page assets, tafsir digital editions, and recitation audio each require separate provenance/license verification.
- Current implementation is foundation only: no full Mushaf, tafsir content, recitation, downloader, or reader UI yet.



- Direct XLSX import has now been added for the first worksheet. It is bounded to 10 MiB archive / 30 MiB expanded content, limits entries/rows/columns/cell length, rejects path traversal, macro workbooks, and formula cells, and stages as DRAFT. Validate against real Microsoft Excel and LibreOffice workbooks before treating broad XLSX compatibility as complete.


## Continuation checkpoint — Quran reader and sharing (2026-12-04)
- Latest implementation commits: `83ed58266eaa47b323fe50be150a95213533f007` (word-meaning/share domain contracts), `347e78b4da73388a00dff2fe6385b4e1f8174267` (unit test source), `bebed8d47ca3c052c668d2f695af39ce1e9641b6` (corrected exact Arabic UTF-16 offsets in test), and `d871ff1346adbd6cddb29ebee46d26d36edecb07` (reader interaction specification).
- The user wants a Madinah-style Hafs Mushaf, difficult words highlighted with tap-to-meaning and long-press contextual actions, tafsir options, and shareable ayah images containing surah name, ayah number, Arabic text, and an optional attributed translation.
- Group adhkar sharing should reuse the existing in-app multi-select + Android Sharesheet/export feature; preserve collection boundaries and selection order.
- Current code remains a foundation only: no Quran text/page assets, licensed word-gloss corpus, tafsir corpus, translation package, reader UI, or ayah-image renderer is present yet. Do not call the Mushaf complete.
- The current HEAD must be built/tested before treating new tests or code as verified. Do not change release signing configuration or secrets.

- Follow-up licensing gate: `d6fc15e3ae3b488d133de4d5fe1e0356c8d5f140` records that QUL rights are resource-specific and Quranic Arabic Corpus GPL/non-commercial terms must not be treated as blanket redistribution permission. No word-gloss corpus has been imported.
- Latest HEAD at this checkpoint: `d6fc15e3ae3b488d133de4d5fe1e0356c8d5f140`. No build/test run has been started for these new Quran-reader commits; test sources remain unexecuted.

- Batch-sharing correction: `0d525aa0514dfab94eba8b9aa11c0f3f8428c673` adds a pure custom-group selection resolver; `d85abbd93877c61aade4aa8944e01f72fd30e030` adds unit tests; `3209486f9e8e2d765044b63deec024ce62b2a905` wires the resolver into the multi-group selection UI. This fixes custom groups being selectable but omitted from the share/export batch.

- Latest follow-up commits: `a50b05806dd53d7929f49ced77f72b980eb77ad6` tightens word-span overlap validation and requires Quran text source attribution in share payloads; `58484cdebaf7792a6f6e9430cb0f2a7274e011f8` updates the share payload test; `07a5ac6fc671d1603c5dd19e396fc612fb7b1fca` records the official King Fahd Complex digital Mushaf asset source and font-license gate. Latest HEAD at this checkpoint: `07a5ac6fc671d1603c5dd19e396fc612fb7b1fca`.

- Final source review correction: `c6d46050ee7f1d8d469c0e3e5c00c94c8247b68a` adds the missing resolver import to MainActivity; `44e6d66ccdfc3f8d5ebe6959f77367d152c2b288` fixes share-caption source attribution to use the selected Quran package metadata rather than hardcoding Tanzil. These changes have not been compiled or tested.

- Current continuation HEAD after the final documentation checkpoint: `2418f0dad8648c7b2470b49fd6b59cb3bfeca09e` (the handover update immediately following this entry will become the new HEAD). GitHub Actions has no run associated with this commit; no build/test success is claimed.


## Quran gesture clarification checkpoint — 2026-12-04
- User clarified two separate long-press targets. Long-pressing a highlighted difficult word offers **Tafsir** and **Read Aloud**; a normal tap on that word shows its meaning.
- Long-pressing the ayah itself opens the ayah-sharing chooser, with multiple visual templates and aspect ratios. It is not the same menu as the word menu.
- Domain contract updated in `QuranWordMeaning.kt`: `QuranWordLongPressAction`, `QuranAyahLongPressAction`, and six `QuranAyahShareTemplate` variants.
- Share caption now contains surah Arabic name and number, ayah number, exact Arabic text, and optional translation publisher/edition/source/license attribution.
- Unit tests were updated for the gesture separation, templates, and caption metadata. They are authored but not run; no build verification is claimed.
- Still pending: Compose reader gestures/UI, licensed word meanings, actual offline recitation audio and playback, verified tafsir/translation packages, share-card image renderer and preview, and Madinah page/font assets.
- Related commits: `dc8687f48d7afdd9e4bf3b262f50b772bf8734a1`, `805433ca09cdd827f0bae06bc68bdb0b73649422`, `a84856c975ac9aa250a891e3537500c206035ce3`, `e1a9fbd7d05109f5fc60826af23a4a4798f34361`.


## Quran reader UI and image sharing implementation checkpoint — 2026-12-04
- Added `QuranReaderScreen.kt`, connected from Settings. It supports configurable difficult-word highlight color, a page-data-driven ayah text component, tap-to-meaning, word-long-press action menu, and ayah-long-press share chooser. The actual screen currently receives no page data from MainActivity, so it correctly shows an empty-state notice rather than inventing Quran text.
- Added `QuranAyahShareCardRenderer.kt`: six framed card styles, square/portrait/story dimensions, RTL `StaticLayout` rendering, surah name/number, ayah number, exact ayah text, optional translation and attribution footer, and cache-only FileProvider sharing.
- Added `quran_share_paths.xml`, FileProvider manifest registration, and AndroidX Core dependency.
- The preview is generated from the same renderer before the user shares. Share image currently uses Android system serif fallback, not the verified Madinah Mushaf font.
- The word menu presents Tafsir and Read Aloud choices, but both remain placeholders until rights-verified tafsir data and offline recitation audio are integrated. No audio is played and no tafsir content is shown yet.
- Still pending: official Madinah page image/font assets and license verification for the exact package, full offline Quran text/metadata loader, tajweed ranges, licensed difficult-word meanings, tafsir/translation corpora, audio packages/playback, true page-turn UI, and actual device validation.
- Current build/tests are not yet verified. Preserve the explicit empty state until a complete verified content package is installed.


## Official Madinah source update — 2026-12-04
- Confirmed the official KFGQPC public digital-use route for the Hafs Madinah digital edition and recorded official package/font versions, SHA-256 fingerprints, and source URLs in `docs/QURAN_TAFSIR_SOURCES.md`.
- The official source route is rights-cleared for relevant digital/software use, but no asset binaries have been downloaded or included yet. Keep the reader's explicit empty state until the page images/font and complete text package are acquired, checksum-verified, and validated.


## Offline Quran package import checkpoint — 2026-12-04
- Added domain/quran/QuranOfflinePackage.kt and data/quran/QuranOfflinePackageRepository.kt.
- The importer accepts a local ZIP containing manifest.json, ayahs.json, surahs.json, and required LICENSE.txt. It bounds archive/entry/expanded sizes, rejects unexpected/duplicate paths, validates source and license attribution, verifies SHA-256 of exact ayahs.json bytes, and validates 114 surahs, 6,236 ordered ayahs, all 604 Madinah page numbers, and page/juz/hizb bounds.
- Package replacement stages the new archive and backs up the previous package; if activation fails, the previous archive is restored.
- QuranReaderScreen now offers a document picker to install a local package and navigate pages 1–604. It builds attributed ayah-share payloads from the installed manifest.
- This is a text/page-index foundation, not the final Madinah 15-line page image view. The actual source package has not yet been obtained, and no word gloss, tajweed, tafsir, translation, or audio dataset is bundled.
- Package format: docs/QURAN_OFFLINE_PACKAGE_FORMAT.md. Structural tests are authored; CI for this increment is pending.


## Difficult-word package integration — 2026-12-04
- Extended Quran package manifest with optional includesWordMeanings flag and wordMeaningsSha256.
- Optional word-meanings.json records are parsed into QuranAyahWordMeanings, grouped by ayah, checksum-checked, and validated against exact unchanged Quran text using UTF-16 offsets and per-record source/license provenance.
- QuranOfflinePackage exposes the validated word-meaning map, and QuranReaderScreen uses it when present to enable highlighted-word tap/long-press actions.
- Added structural tests for licensed word meaning attachment. The dataset itself is still absent; no guessed glosses are included.


## Translation package and share attribution — 2026-12-04
- Added optional translation.json support to the offline Quran package. It carries one complete 6,236-ayah edition plus publisher/translator, edition, source URL, license name, license URL, and a payload SHA-256.
- QuranOfflinePackage validates complete translation coverage and feeds the corresponding translation into ayah share payloads.
- Share payload and renderer now include Quran text license attribution and, when present, translation source/license links. Share chooser warns when no translation package is installed.
- No translation content is bundled yet; do not claim translation is available until a rights-verified edition is imported.


## Latest continuation checkpoint — 2026-12-04 20:56 UTC
- Latest implementation/build-trigger commit: `37c3c6d6b58d8585025416fbfc66b307c430fdba`. A later source-documentation-only commit records official KFGQPC digital asset evidence.
- CI run `47422986173` compiled Android production Kotlin successfully, then failed only at unit-test source compilation because `QuranWordMeaningTest.kt` passed `licenseUrl` twice. The duplicate argument was removed in `c8cc35cf64019c7db9f033287ca658d16ba75f67`.
- Fresh full validation run `47423392875` is in progress. No current Debug APK, signed Release APK, emulator result, or release checksum is available yet.
- Current code includes the reader route, configurable word highlights, separate word/ayah long-press resolution, Tafsir/Read Aloud UI states, six share-card templates with rendered preview and source/license attributions, and offline Quran package import with optional licensed word-meaning and translation datasets.
- Still missing: actual official Madinah page/font binaries and exact page-image rendering; actual complete Quran package; Tajweed segment data; licensed word glossary, translation edition, tafsir corpus, and recitation audio. The reader must continue to show its empty state until a verified content package is installed.


## Emulator CI fix — 2026-12-04
- Run `47423392875`: all JVM unit tests passed. Android instrumentation failed before Gradle instrumentation execution because Android Emulator 37.3.10 on the hosted Ubuntu 26.04 runner refused to start with `-accel off`: `Software CPU emulation (-accel off) is not supported`.
- Updated `.github/workflows/build-android.yml` to set `ANDROID_I_WANT_MY_TCG=yes` for the emulator step, the explicit opt-in required by that emulator version for TCG software CPU mode. This is an infrastructure workaround, not a product-code change.
- Next CI run must confirm emulator boot, instrumentation tests, debug/release APK builds, signing verification, and artifact upload.


## Follow-on UI and share-card refinements — 2026-12-04
- `b16ac722` makes Quran ayah surfaces follow the active theme instead of hard-coded translucent white.
- `06a5b28d` retains the selected difficult word when opening Tafsir/Read Aloud choices and exposes the glossary source URL, edition, license, and license URL in the meaning sheet.
- `13982d27` / `cec15e45` add an attributed text caption to the image Sharesheet alongside the PNG, with ClipData URI grant handling.
- `d5ca0e28` adds surah selection/navigation based on the imported package's verified surah/page map.
- `091ab7d4` shrinks long ayah text to fit the selected share-card frame more safely.
- These changes were committed after CI run `47426305605` started, so they still require a fresh CI run. The in-flight run is testing the emulator TCG workaround on an earlier commit.


## Current handover update — 2026-12-04 21:42 UTC
- Latest verified HEAD at this checkpoint includes commits after `f9cc069`; check the current `main` branch before continuing.
- Run `47426942683` failed after production Kotlin compilation and Debug packaging. JVM report artifact exists; Android instrumentation crashed before running tests (0 tests). Do not distribute an APK from this run as a validated release; no signed Release artifact was generated.
- Workflow retry settings now target API 34, allocate 4 GiB emulator memory, disable snapshots, and preserve logcat on instrumentation failure. Wait for the next full build run to determine whether this resolves the crash.
- XLSX import is implemented for the first worksheet with bounded ZIP/XML parsing and formula rejection. New source hardening rejects duplicate ZIP entries, path traversal, external worksheet relationships, and macro-enabled content types. Regression tests were added but are not yet executed.
- No user action is required for these changes. Continue from current `main`; preserve release signing secrets/JKS and never ask for secret values.


## Follow-up work after the CI diagnosis — 2026-12-04
- Prayer-time minute correction inputs now reject empty, malformed, and out-of-range values instead of silently saving them as zero. Added unit tests for valid boundaries and invalid inputs.
- XLSX import hardening includes duplicate ZIP entry rejection, parent-path traversal rejection, external worksheet relationship rejection, macro-enabled content-type rejection, and support for standard ZIP directory entries. Added regression tests for worksheet traversal/external links.
- A new full validation run was triggered on commit `7750ae197aa99192886c5b4888c98efd30d949b3`: https://github.com/Mohammedazizhedia/Azkar/actions/runs/47431704859
- At the last check the run was still in progress during Gradle setup. It has not yet validated the new code; check the run before proceeding to APK delivery.


## User request: Mushaf UX benchmark and tablet test APK — 2026-12-04 22:26 UTC
- User identified Google Play `com.madarsoft.quran` as the desired reading-experience benchmark. Use its Mushaf-style reading flow as a product reference, not a source of copied assets. Extend Azkar's own agreed features: customizable difficult-word colors, tap for meaning, long-press word for Tafsir/Read Aloud, long-press ayah for designed share cards, offline reading, reading position/bookmarks/khatma, recitation and tafsir packages with provenance.
- Do not overstate current implementation: QuranReaderScreen is still an offline package-import/text-page-group reader, not the full Madinah page-image/page-turning experience. No actual Quran data/page assets, Tajweed ranges, word-gloss corpus, tafsir corpora, translation, or audio are bundled yet.
- Run `47435914628` failed at Android instrumentation. JVM unit tests passed; APK build, signature verification, and artifact uploads were skipped. Quality report artifact ID `15893829159` exists. Run URL: https://github.com/Mohammedazizhedia/Azkar/actions/runs/47435914628
- Workflow updated in commit `b5830d4469e8f499c6297683d08039436af58e56`: APK build/signature verification/upload now run after the instrumentation step even if emulator tests fail; the workflow still correctly reports failure if instrumentation fails. This is for a clearly labelled user test candidate, not a release-quality claim.
- Next: trigger `[build]` run on current main, inspect job steps/artifacts and signature checks. If APKs are generated, provide Debug APK for first tablet trial and Release only after confirming signing and update compatibility. Never ask user for keystore secrets or uninstall the current app.


## Build request — 2026-12-04
- Trigger a fresh Android validation/build after the workflow's test-failure artifact behavior change; APKs are test candidates if instrumentation still fails.


## 2026-12-04 — واجهة الوصول واستيراد الملفات
- أظهرنا في الشاشة الرئيسية اختصارات مباشرة إلى استوديو الودجات/إعدادات الصلاة والقبلة، وقارئ المصحف، وإدارة استيراد الملفات؛ كانت هذه الوظائف موجودة خلف الإعدادات فقط ولم تكن واضحة للمستخدم.
- أصلحنا اختيار الملفات باستخدام مرشح `*/*` وقراءة الاسم الحقيقي للملف من `OpenableColumns.DISPLAY_NAME` بدل الاعتماد على `uri.lastPathSegment`، لأن مزودي الملفات قد يعيدون URI لا يحتوي اسم الملف أو MIME دقيقًا.
- التغيير في `MainActivity.kt` على commit `02a1474c90a3870e2c72c6d291a963beaaa99783`، وGitHub Actions run `47443700082` قيد التنفيذ عند التوثيق.
- حدود مهمة لم تُحل بعد: إعدادات الصلاة داخل استوديو الودجات وليست شاشة مواقيت مستقلة كاملة؛ الويدجت لا يُضاف تلقائيًا إلى الشاشة الرئيسية ويجب إضافته من مشغّل الجهاز؛ قارئ المصحف لا يعرض نصًا قبل استيراد حزمة قرآن مرخصة، والحزمة غير مرفقة حاليًا. لا تُقدّم هذه العناصر على أنها مكتملة.


## 2026-12-05 continuation
- Added `PrayerDashboardScreen.kt` and connected the home-screen “الصلاة والقبلة” entry to a standalone dashboard (instead of opening Widget Studio).
- Dashboard reads local prayer preferences and displays date, prayer timetable, live next-prayer countdown, and Qibla bearing if manual/calculated coordinates are configured. It does not request location permission or invent a location.
- The settings CTA currently routes to the existing Widget Studio prayer configuration section. Dedicated settings UI, sensor compass, and real-device validation remain pending.
- CI run #565 built Debug and signed Release APKs and verified their signatures, but instrumentation did not start: the hosted runner had 6.94 GB free while the default AVD userdata partition required 7.37 GB. JVM unit tests passed.
- Workflow now sets the AVD userdata partition to 2 GB before emulator launch. This adjustment and the prayer dashboard still need a fresh CI run before being considered verified.
- Do not distribute the prior #565 APK as containing the new standalone dashboard; it predates these commits.


## Latest continuation checkpoint — 2026-12-05
- Last verified workflow run #574 (47446467172) failed during emulator startup, not during a test assertion. JVM unit tests passed; Debug and signed Release APK builds, signature verification, and artifact uploads passed. Emulator log showed pre-emulator-launch-script could not find the AVD config because ANDROID_AVD_HOME was unset in that shell; the 2GB setting was therefore never applied, and emulator default userdata required 7.37GB with only 6.94GB available.
- Fixed workflow AVD path resolution: use ANDROID_AVD_HOME when present, otherwise $HOME/.android/avd, with a fallback find; then set and echo disk.dataPartition.size=2G. This fix is committed but not yet run.
- Improved file import feedback: empty files are rejected, .xls receives an explicit conversion-to-.xlsx message, and only XLSX/CSV/JSON are accepted with a clear unsupported-format error. The current picker limit is 10MB; the JSON package staging limit remains 5MB. XLSX reads the first worksheet only.
- Real-device file import with actual user workbooks remains unverified. Do not claim upload fixed until the user tests or an automated fixture covers it.
- Commits: workflow 2d0429bdde3f68f5400502689ecf4fe75d3595fe; import handling 7047fca4a4218a851bbf53726ee3ec725ce86a7d; status docs updated in the next docs commit.
- Next: commit a [build] checkpoint after the docs update; inspect emulator boot, instrumentation result, JVM tests, lint, signed Release, artifacts and checksums. If emulator still cannot boot, add preflight diagnostics for the AVD config and use a smaller emulator profile/system image rather than masking instrumentation failure.
