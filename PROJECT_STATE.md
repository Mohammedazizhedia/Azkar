# Azkar — Project State

**Last updated:** 2026-12-04  
**Product version:** 0.2.0-dev  
**Build number:** 5  
**Android versionCode:** 5  
**Repository:** https://github.com/Mohammedazizhedia/Azkar  
**Visibility:** Private  
**Branch:** main  
**Current platform implementation:** Android  
**Approved platform scope:** Android Native + HarmonyOS Native (parallel, platform-specific)

## Current phase
Stage 5 — Adhkar, counter, and Focus Mode is the active implementation focus. The app now supports approved-package-first content, four collection filters, selectable repetition alternatives where permitted, dedicated counter-progress persistence, current-progress statistics, and a resumable Focus Mode session with optional keep-screen-on. These are implementation increments, not yet build-verified.

Stage 4 remains partially open: all 16 theme directions, Light/Dark/System appearance variants, remaining accessibility settings, navigation/state extraction, and a durable database/migration strategy are incomplete. Stage 3 remains open: visual mockups, accessibility review, final visual approval, and the exact selected bilingual «أذكار» / “Azkar” icon binary are not yet committed. Preserve all 16 directions; do not claim final visual or icon implementation.

## Latest verified repository and CI facts
- Current HEAD includes Stage 5 counter, Focus Mode, favorites, notes, session-history analytics, and list completion behavior increments; see the live commit history on `main`.
- Earlier implementation baseline: `b1a1162d7b6689a2d348245a8442f0f6c0778235`.
- Earlier Android Build workflow run #9 succeeded on commit `2385bbe3b8b5361cef79218bdcf324c9e8bece49`; artifact SHA-256 reported by GitHub: `94d47266954168cab3ff1a02df6f368604481cecca59df78d20e95362596adbc`.
- Run URL: https://github.com/Mohammedazizhedia/Azkar/actions/runs/47345148066
- Run #9 is historical evidence and does not validate current HEAD.
- The latest push workflow run #47402093966 completed with conclusion `skipped` because the commit was not marked `[build]`. This is not a build or test result. The final marked commit is reserved for the end-of-implementation validation checkpoint.
- User previously reported successful installation and launch on Huawei MatePad Air 2023; this is user-reported device evidence.

## Current implementation
- Android Kotlin + Jetpack Compose; namespace/applicationId `ai.bfb.azkar`; Debug adds `.debug`.
- Home maps stable placement IDs to content and counter state, supports morning/evening/after-prayer/general collections, and uses an approved local package exclusively when available; bundled DRAFT is fallback only.
- Global/category/item repetition inheritance and reset foundations exist; user-selectable package count alternatives are exposed through a picker.
- Counter progress uses a dedicated backward-compatible repository retaining the existing progress keys.
- Basic Focus Mode supports recoverable active sessions, in-collection navigation, count controls, temporary hide/resume, explicit finish, and optional keep-screen-on.
- Current-progress statistics are shown by dhikr and collection; no daily or historical analytics are claimed.
- Four legacy appearance palettes and font scaling are wired through the typed settings adapter; the complete 16-theme/Light-Dark-System system remains open.
- Basic Android Glance widget foundation exists; it is not Widget Studio.
- Android build workflow supports manual dispatch and a guarded push trigger: the build job runs only when the pushed head commit message contains `[build]`.
- Release signing is configured but a new signed Release build and update-over-install are not verified.
- HarmonyOS native app implementation is not present in this Android project.

## Content intake and lifecycle
- First user batch manifest: `docs/content/SEED_BATCH_01.md` — 24 morning + 22 evening placements (46 total).
- Content package contract: `docs/content/CONTENT_SCHEMA_V1.schema.json`.
- Revision and data-protection policy: `docs/content/CONTENT_LIFECYCLE.md`.
- Typed Kotlin domain models: `androidApp/src/main/java/ai/bfb/azkar/domain/content/ContentModels.kt`.
- Model tests: `androidApp/src/test/java/ai/bfb/azkar/domain/content/ContentModelsTest.kt` (authored, not executed).
- Runtime JSON encode/decode, strict dependency-free schema-v1 structural validation before decoding, atomic local staging/current storage, explicit draft-to-review transition, stable-ID diff preview, fingerprint-gated approval, and rollback to approved snapshots are implemented. `ContentRepository` and `LocalContentRepository` isolate storage mechanics. A first Compose content-management screen now supports JSON paste and Android document-picker import, strict validation, draft staging, draft-to-review, diff summary, fingerprint-gated approval, staged-revision selection, approved-revision history, and confirmed rollback. Pending batch pointers survive screen recreation. File reads are bounded to 5 MiB before JSON parsing. The approved package is displayed separately. The home screen now reads the locally approved package when present; otherwise it loads the bundled batch-1 DRAFT as a clearly labelled preview and stages that DRAFT locally for the review workflow. Validator and codec round-trip/rejection JUnit tests are authored but not executed; Android instrumentation coverage for store lifecycle, immutability, fingerprint freshness, approval, and rollback is authored but not executed.
- First batch structured package: `docs/content/seed-batch-01.v1.json` — 47 canonical records and 46 placements (24 morning, 22 evening), schema v1, DRAFT revision 1. Repetition variants and the after-Fajr timing note are represented. All records remain user-submitted/unverified; editorial review is pending.
- Religious text and attributions remain user-submitted/unverified until independently reviewed.
- Resubmitted batches must be new revisions with a diff; never overwrite historical content or user-owned state.
- Seed content and user-owned state are separate. Progress, overrides, favorites, notes, sessions, and ordering must survive seed updates.

## What is not complete
- Full structured and editorially reviewed adhkar database and Excel import; batch 1 is transcribed but not editorially verified.
- Editorial approval of batch 1 and validation of the approved-package runtime switch; current bundled DRAFT display is a preview only.
- Real editable groups/categories and complete global → category → individual repetition inheritance across actual data.
- Completed-session history, daily analytics, Eyes-free/one-handed interaction, completion hide/advance semantics, 10-second Undo, and 30-day trash.
- Final approved brand identity, full theme library, screen designs, and Widget Studio.
- Daily plan, dashboard, prayer times, qibla, Hijri calendar, offline Quran/tafsir/recitation.
- Backup, sync channels, encryption, professional intelligence additions, security review, and full test suite.
- Native HarmonyOS app and widgets.

## Current Android build configuration facts
- `VERSION` = `0.2.0-dev`; `BUILD_NUMBER` = `5`; Android versionCode reads BUILD_NUMBER.
- Android build workflow supports manual dispatch and a guarded push trigger; the full build job runs automatically only when the pushed head commit message contains `[build]`.
- Release signing is configured through environment/repository secrets; do not commit keystores, passwords, or signing secrets.
- Do not change applicationId or signing identity without inspection and appropriate approval.

## User-approved product and engineering constraints
- Preserve all requirements from the master execution prompt and approved v5.0 scope; do not drop features.
- Android and HarmonyOS remain in scope with native platform implementations.
- Mode A: no Google Services/SDK inside the app.
- Spiritual Futurism; independent Azkar identity; no DejaVu Sans.
- Do not begin final visual implementation before user design approval.
- Final acceptance only after the user says **اعتمد**.
- Preserve counter progress when target changes.
- All six professional additions remain in scope: Azkar Intelligence, Smart Counter Recovery, Universal Widget Actions, Content Integrity Center, local Design Presets Marketplace, Device Compatibility Engine.
- Keep repository private unless explicitly requested otherwise.

## Current next steps
1. Continue the Stage 5 data model: completed-session history, daily/weekly/monthly analytics, favorites, notes, custom groups, completion rules, undo, and trash.
2. Complete Stage 4 architecture: settings controls, all theme variants after visual review, navigation/state boundaries, and persistence/migration strategy.
3. Complete Stage 3 visual mockups and review; obtain the exact selected bilingual icon image file before creating launcher resources.
4. Finish content revision field-level diff, validate the approved-package runtime path, and design secure Excel import.
5. Continue Widget Studio, prayer utilities, Quran/recitation, backup/sync/security, professional features, and native HarmonyOS.
6. After implementation is complete, execute the full test plan, fix failures, and trigger the final Debug + signed Release build using a final commit marked `[build]`.

## Change history
- 2026-12-04: Android Compose prototype, basic Glance widget, version 0.2.0-dev/build 2.
- 2026-12-04: Verified successful Android Debug CI run #9 on commit 2385bbe (historical).
- 2026-12-04: Counter/repetition domain rules, JUnit coverage (not run), persisted sample category override UI, item override reset, manual-only build trigger; build 5.
- 2026-12-04: First content manifest, schema v1, lifecycle policy, typed Kotlin models, JSON codec, strict schema-v1 structural validator, atomic local package store, ContentRepository abstraction/adapter, Compose JSON import/review/approval screen, pending-review pointer persistence, stable-ID diff/review fingerprint, approval/rollback, and diff/validator/codec/store tests authored. No build/test execution; version/build unchanged.\n- 2026-12-04: Batch 1 transcribed to `docs/content/seed-batch-01.v1.json` as DRAFT revision 1: 47 canonical records, 46 placements (24 morning, 22 evening), selectable count alternatives, after-Fajr timing, and user-submitted-unverified editorial status. Home screen remains on demo data; runtime integration and editorial review are pending.

## NEXT SESSION HANDOVER
- Review first: `PROJECT_STATE.md`, `docs/HANDOVER.md`, `docs/DECISIONS.md`, content schema/policy, `ContentModels.kt`, `CounterRules.kt`, and `MainActivity.kt`.
- Home uses the bundled batch-1 DRAFT only as an unverified fallback; an approved local package takes precedence exclusively.
- Current code includes collections, repetition alternatives, progress persistence, statistics, and resumable Focus Mode. Latest changes have not been built or tested.
- Exact next action: continue Stage 5 session history/completion/favorites/custom groups, then Stage 4 and Stage 3 remaining work. Keep counters and user overrides isolated from content revisions.
- Never overwrite user-owned counter progress or settings during content refresh.
- Final visual work requires design approval; final project acceptance requires **اعتمد**.


## Batch-1 home-screen integration — 2026-12-04
- Bundled `docs/content/seed-batch-01.v1.json` into `androidApp/src/main/assets/content/seed-batch-01.v1.json`.
- `MainActivity.kt` maps the 46 stable collection placements to morning/evening cards, showing canonical Arabic text, submitted virtue/reference fields, and initial repetition targets from the package.
- Local approved content takes precedence. If none exists, the bundled DRAFT is displayed with a persistent warning that its text/virtues/references are user-submitted and unverified; the same DRAFT is staged locally so it appears in content-management revision history.
- Counter progress and per-item customization keys use placement IDs and remain outside seed content. Existing demo counters are not deleted.
- Count alternatives are preserved in the package, but the home card currently initializes to the package default/first option; an explicit alternatives picker remains pending.
- No editorial approval, build, or test execution is claimed. Version/build remain 0.2.0-dev / 5.


## Theme library decision — 2026-12-04
- User decision: retain all 16 explored color directions as theme candidates; no direction is to be discarded.
- Full list and behavior requirements are recorded in `docs/BRAND_IDENTITY_PROPOSAL.md` v0.2.
- All 16 are planned to support Light and Dark variants, accessible contrast, Arabic RTL, and responsive phone/tablet layouts.
- This is not permission to replace the current app UI yet; final palette refinement and implementation remain behind the explicit visual approval gate.

## Stage 3 wireframe blueprint — 2026-12-04
- Added `docs/STAGE_03_WIREFRAMES.md` v0.1, translating the screen specification into concrete phone/tablet layout contracts, incomplete/completed card behavior, Focus Mode, collections/content review, statistics, settings, Widget Studio, interaction states, accessibility gates, and explicit dependencies.
- This remains a review artifact, not a user-approved final design. No Android UI, theme tokens, icon resources, version, signing, or user data were changed.
- Stage 3 remains active. Next: create visual mockups for review, then obtain explicit approval before final UI implementation. The original selected bilingual icon binary is still outstanding.

## Stage 4 architecture foundation — 2026-12-04
- Added `docs/ARCHITECTURE.md` v0.1 defining logical layers, dependency direction, platform boundaries, offline/privacy constraints, migration safety, and Stage 4 sequence.
- Added platform-neutral `domain/settings/AppSettings.kt`: System/Light/Dark, 16 stable theme IDs, bounded font scale, reduced motion, haptics/sound, global repetition default, completion behavior (KEEP_VISIBLE default), and Focus Mode screen-awake preference; includes a `SettingsRepository` boundary.
- Added `AppSettingsTest.kt` covering defaults, all 16 theme IDs, font-scale bounds, finite values, and positive repetition default. Tests are authored but have not been executed.
- Existing Compose settings and SharedPreferences keys were not changed; no migration or UI integration is claimed.
- Stage 4 is active in parallel with outstanding Stage 3 mockups/review. No build, tests, version change, signing change, or app icon change.

## Stage 4 settings persistence adapter — 2026-12-04
- Added `data/settings/SharedPreferencesSettingsRepository.kt` over the existing `azkar_preferences` file. It reads legacy `palette`, `font_scale`, and `global_target` values and adds typed keys for appearance mode, all 16 theme IDs, accessibility toggles, completion behavior, and Focus Mode screen-awake preference.
- Legacy palette mapping is explicit for the four prototype palettes only; other theme IDs are not silently mapped to unrelated legacy palettes.
- Added `SharedPreferencesSettingsRepositoryTest.kt` instrumentation coverage for legacy reads, typed round-trip, and malformed enum fallback. Tests are authored but not executed.
- The current Compose root still uses its existing direct preference access. No UI migration, database migration, or navigation refactor is claimed. Do not remove legacy keys.
- Stage 4 remains active; no build/tests were run, and version/build/signing remain unchanged.


## Stage 4 settings UI integration — 2026-12-04
- Updated `MainActivity.kt` to load typed `AppSettings` through `SharedPreferencesSettingsRepository`.
- Appearance selection (the four currently implemented legacy palettes), font scale, and global repetition default now save through the typed repository; its adapter continues mirroring the existing legacy keys for compatibility.
- Counter progress, category/item overrides, content package storage, and other user-owned keys remain on their existing paths and were not migrated or deleted.
- This is a partial integration only: the UI still exposes four palettes, and the other 12 theme candidates, System/Light/Dark appearance selection, completion behavior, haptics, sound, reduced motion, and Focus Mode screen-awake controls are not yet wired.
- No test/build run is associated with this change. Do not claim compile or runtime verification. Signing, applicationId, version/build, and icon assets were not changed.
- Current next work: finish typed settings UI and state boundaries; then add durable counter sessions, completion/undo/trash behavior, and real collection management. Stage 3 mockups and the exact selected icon binary remain outstanding.


## Final-build automation — 2026-12-04
- Updated `.github/workflows/build-android.yml`: manual `workflow_dispatch` remains available, and pushes to `main` now evaluate a guarded build job.
- Routine commits do not build. The full Debug + signed Release APK job runs automatically only when the pushed head commit message contains `[build]` (or when manually dispatched).
- This enables the final source/version commit to trigger the requested build without spending CI minutes on every development commit.
- No workflow run was returned for the workflow-configuration commit; no build result is claimed. Final build still pending.

## Stage 5 repetition alternatives picker — 2026-12-04
- Dhikr display mapping now carries package repetition options only when `selectionPolicy == USER_SELECTABLE`.
- Cards expose a picker when multiple user-selectable counts exist. Choosing an option uses the existing item-target persistence path and preserves the completed count; the choice is stored as an explicit user override.
- Fixed counts and `EDITORIAL_REVIEW_REQUIRED` alternatives are not exposed as user-selectable options.
- Existing counter domain tests cover target changes preserving completed progress, but the new Compose picker has not been compiled or UI-tested.

## Stage 5 implementation increment — 2026-12-04
- Added `SharedPreferencesCounterProgressRepository` as a dedicated persistence boundary for counter progress. It intentionally reads/writes the existing `progress_<placementId>` keys, preserving existing installations.
- Main Compose UI now routes counter increment, decrement, and target-change progress writes through this repository. Counter target and custom override keys remain untouched.
- Added instrumentation tests for legacy progress reads, save isolation from target/category overrides, duplicate IDs, and normalization of negative stored values. Tests are authored but not executed.
- Home collection navigation now includes morning, evening, after-prayer, and general collections.
- Fixed package precedence: an approved local package is now the sole home content source; the bundled DRAFT is used only when no approved local package exists. This avoids mixing approved and unapproved revisions.
- Added a current-progress statistics screen by item and collection. It reports saved current progress only; it does not claim daily streaks or historical analytics because session history is not implemented.
- Focus sessions, crash recovery, completion hide/advance/undo, 30-day trash, favorites, notes, custom groups, and Excel import remain open.
- No build or test execution is claimed for this increment.

## Focus sessions and Focus Mode — 2026-12-04
- Added `FocusSessionState` and `FocusSessionRepository` domain contracts plus `SharedPreferencesFocusSessionRepository` in a separate `azkar_sessions` store.
- Main UI can start or resume a session, navigate within its collection, increment/decrement the active dhikr, temporarily hide Focus Mode while preserving the active session, and explicitly finish/clear it.
- Session state records collection, stable placement ID, start/last-activity timestamps, and increments performed inside Focus Mode. It is independent from content revisions and counter progress.
- The Focus Mode preference for keeping the screen awake is now wired to the Android view while the dialog is active; default remains off.
- Added unit tests for session invariants and Android instrumentation tests for session round-trip, clear isolation, and invalid stored data. Tests are authored but not executed.
- No build, Compose UI test, or on-device session-recovery check has been run for this increment.

## Favorites — 2026-12-04
- Added `SharedPreferencesFavoritesRepository` in the separate `azkar_user_library` preference store.
- Dhikr cards now have a working favorite toggle and the home collection row includes a favorites filter.
- Focus Mode started from favorites retains the favorites collection when moving between entries.
- Favorite IDs use stable placement IDs and are independent from content package revisions and counter progress.
- Instrumentation tests cover add/remove persistence and isolation from the counter preference store; authored, not executed.

## Personal notes — 2026-12-04
- Added `SharedPreferencesNotesRepository` using a dedicated `azkar_user_notes` store, keyed by stable placement ID.
- Dhikr cards now open a personal note editor with save/delete actions and a 2,000-character limit.
- Notes remain separate from the canonical religious text and imported content packages.
- Notes are currently stored locally without application-level encryption. Do not describe them as encrypted; encryption/key management remains a Stage 10 security task.
- Instrumentation test covers trim/save/delete behavior; authored, not executed.

## Completed-session history and activity analytics — 2026-12-04
- Added `FocusSessionSummary` with validated start/end timestamps, collection ID, and Focus Mode increment count.
- The focus-session repository now atomically archives a finished active session and clears active state; it retains the latest 500 summaries in versioned local JSON storage.
- The Statistics screen now shows completed-session count, total recorded elapsed duration, today's session/increment totals, rolling seven-day session/increment totals, and current counter progress by collection.
- This is local activity analytics, not a cloud-synced or full daily-plan/streak/heatmap system. Duration is wall-clock elapsed time between session start and finish.
- Unit/instrumentation tests for counter, settings, favorites, notes, focus sessions, session history, and content remain authored but not executed.

## Completion behavior — 2026-12-04
- Settings now persist three list completion policies: KEEP_VISIBLE (default), HIDE_WITH_UNDO, and ADVANCE_WITH_UNDO.
- HIDE_WITH_UNDO hides a completed list entry for the current local-date key and offers a 10-second snackbar Undo that restores the item and reverses the completing increment.
- ADVANCE_WITH_UNDO scrolls to the next list entry and offers a 10-second Undo that returns to the prior item and reverses the completing increment.
- Focus Mode remains manually navigated; the setting UI explicitly explains that these completion policies apply to the list, not the focused card.
- Compose behavior, day rollover, and undo edge cases have not been UI-tested or build-verified.

- Latest guarded push run: #47402301250; workflow created, but its Android Build job concluded `skipped` because this was a development/documentation commit without `[build]`. No APK was built.

## Widget Studio scope update — 2026-12-04
- Added `docs/WIDGET_STUDIO_SPEC.md` as the implementation contract for a real interactive Glance Widget Studio.
- Verified the current `AzkarWidget.kt` is static and hard-coded: it does not read approved content or persisted counter progress and has no counter action or per-instance configuration.
- Planned widget modes: Single Dhikr Counter, Daily Collection, Compact Reminder, and Focus Counter; layouts: compact, standard, expanded.
- Required behavior: direct counter action using the existing stable placement ID/progress store, safe update of all relevant widget instances, deep-link to the matching app item, per-instance configuration, RTL/theme/accessibility, and safe handling of stale content IDs.
- The widget must obey approved-package precedence and must not display private notes. Widget Studio and interactive actions remain NOT IMPLEMENTED; no build or runtime verification is claimed.
- Next widget implementation step: add a shared widget-facing state/action boundary over the existing content and counter repositories, then implement and test the Single Dhikr Counter before expanding modes.

## Independent Widget content foundation — 2026-12-04
- Product requirement clarified: Azkar has two widget families, app-linked counter/collection widgets and independent dashboard widgets that do not depend on the app's dhikr list or counter.
- Independent dashboard scope includes user-selected Quranic text, user-added dhikr/reminders, prayer times, Arabic weekday/Gregorian date, optional Hijri date with disclosed convention, and combined layouts.
- Added `domain/widget/WidgetContentItem.kt` with Quranic-text, dhikr, and free-text item kinds. Body text is preserved exactly; validation does not rewrite Arabic text.
- Added `data/widget/SharedPreferencesWidgetContentLibrary.kt`, a separate local store for add/update/delete operations, bounded to 500 items and isolated from counter/content/favorites/notes stores.
- Corrupt widget content storage fails safely instead of being silently treated as empty and overwritten.
- Added unit and instrumentation test source for validation, exact Arabic body preservation, CRUD, and storage isolation. Tests are authored, not executed.
- Not yet implemented: editor UI, pin/reorder UI, selected-text rendered widget, Arabic calendar widget, prayer-time calculation/settings, combined dashboard, per-instance configuration. See `docs/WIDGET_STUDIO_SPEC.md`.
- Prayer-time implementation must be method/location-aware, opt-in for location, disclose calculation conventions, and support manual fallback. Do not claim prayer-time accuracy until validated.


## Multi-instance dashboard widget foundation — 2026-12-04
- Added `DashboardWidgetConfig` with a stable Android AppWidget ID, independently selected layout (compact/standard/expanded), ordered visible elements, selected independent-content IDs, Arabic-digit preference, Hijri day adjustment, seconds toggle, and per-widget theme selection covering all 16 existing candidate directions plus follow-app/light/dark.
- Added `SharedPreferencesDashboardWidgetConfigRepository` in a dedicated `azkar_dashboard_widgets` store. Each widget instance has its own configuration; saving/removing one ID does not intentionally mutate another instance.
- Added prayer dashboard domain contracts: explicit manual/calculated source, calculation method, Asr juristic method, high-latitude rule, timezone, time format, and six manual daily time values. Added a separate local `azkar_prayer_dashboard` settings repository; it never requests or infers device location.
- Added a validated prayer schedule model and next-prayer countdown calculator. Sunrise is displayed but excluded from the five-salah countdown; after Isha, the next day's Fajr schedule is required.
- Added Arabic weekday/Gregorian/Hijri formatting helper. Hijri output explicitly uses the Android/JDK Umm al-Qura implementation and supports a bounded -2..+2 day adjustment.
- Added unit test sources for widget configuration, prayer ordering/countdown, and Arabic dates, plus instrumentation test source for prayer settings persistence. Tests are authored, NOT executed.
- Important implementation boundary: these are domain and persistence foundations only. The Glance widget is still the old static rendering; there is not yet a visible Widget Studio, AppWidget configuration activity, multi-layout renderer, live clock/countdown refresh, or verified prayer calculation engine. Calculated mode is a contract for a future validated provider and must not display invented times. Manual timetable mode is the only source that can be populated without that provider.
\n\n## Widget Studio UI and first Glance dashboard renderer — 2026-12-04\n- Added `WidgetStudioScreen.kt` and connected it from the app Settings dialog. The screen discovers currently installed widget IDs, lets the user select each instance, and saves independent layout, element order, theme, selected text IDs, Arabic digits, seconds, and Hijri adjustment. Add multiple instances from the Android launcher widget picker; each installed ID is configured separately here.\n- Added editor UI for independent Quranic text, dhikr, and free text: add/edit/delete, pin/unpin, move up/down, optional source/reference, and an approximate preview. Content ordering is now persisted using `sortOrder`; legacy stored entries default to order 0.\n- Replaced the static hard-coded Glance content with a configurable renderer for Arabic weekday, clock, Gregorian date, Android/JDK Umm al-Qura Hijri date, manual prayer times, next prayer/countdown, and selected independent text. All 16 preliminary theme directions have distinct color mappings in the widget renderer.\n- Saving widget configuration, prayer settings, or text requests an immediate update of installed Glance widgets. Provider metadata also requests periodic updates every 15 minutes on a best-effort WorkManager schedule, with the provider's 30-minute refresh as backup. This is NOT a minute-accurate countdown: the countdown can be stale between system refreshes.\n- Manual prayer schedule UI stores a fixed daily template with city label, timezone, Fajr, Sunrise, Dhuhr, Asr, Maghrib, Isha, Asr juristic method, high-latitude rule, and 12/24-hour preference. It does not calculate changing daily prayer times. No location permission is requested.\n- Compact/standard/expanded choices currently change density/font sizing; resize metadata is enabled. Actual launcher resizing, tablet behavior, contrast, and accessibility are not verified.\n- App-linked counter widgets and calculated prayer times are still unimplemented. All newly authored tests remain unexecuted; no build has been run.

- Added `WidgetRefreshWorker` using WorkManager with a 15-minute periodic request; Android may defer execution, and the widget provider retains its 30-minute periodic fallback. This improves countdown freshness but does not provide minute-accurate timing.


- Follow-app widget theme now resolves from the app's saved appearance mode and selected ThemeId; the 16 dashboard themes have distinct preliminary palette mappings. Arabic-digit preference applies to the clock, prayer times, and countdown; 12/24-hour preference applies to the clock and prayer display. Hijri adjustment is exposed in the Studio UI.\n- Added `BackHandler` support in Widget Studio and safe handling for unreadable per-widget config (the screen surfaces the error and does not silently recreate/overwrite it). When Studio opens, it prunes saved configurations whose AppWidget IDs are no longer installed.\n- WorkManager requests best-effort refresh every 15 minutes; provider metadata retains 30-minute periodic refresh as fallback. Android may defer background work, so countdown is not minute-accurate.

## Latest GitHub checkpoint — 2026-12-04 19:25 UTC
- HEAD: `871bb68b5ccabd4f9169113bf9f86b3b7a4f94a3` (`refactor: simplify follow-app theme resolution`).
- Associated push workflow run: `47408187132`; conclusion `skipped` because this development commit did not contain the guarded `[build]` marker. No APK was generated and no compile/test result is available for the latest widget work.
