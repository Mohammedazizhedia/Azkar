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
Stage 4 — Core architecture and settings is active. The typed settings model, backward-compatible SharedPreferences adapter, and tests have been added. The Compose root now uses the typed repository for the currently exposed four-palette choice, font scale, and global repetition default. This is partial integration; the remaining 12 themes, appearance modes, accessibility/completion controls, navigation extraction, and database/migration strategy are open.

Stage 3 remains an outstanding dependency: visual mockups, accessibility review, final visual approval, and the exact selected bilingual «أذكار» / “Azkar” icon binary are not yet committed. Preserve all 16 theme directions; do not claim final theme or icon implementation. Stage 5+ product work remains in scope and is not complete.

## Latest verified repository and CI facts
- Current HEAD is a content-model/documentation milestone; see the live commit history on `main`.
- Earlier implementation baseline: `b1a1162d7b6689a2d348245a8442f0f6c0778235`.
- Earlier Android Build workflow run #9 succeeded on commit `2385bbe3b8b5361cef79218bdcf324c9e8bece49`; artifact SHA-256 reported by GitHub: `94d47266954168cab3ff1a02df6f368604481cecca59df78d20e95362596adbc`.
- Run URL: https://github.com/Mohammedazizhedia/Azkar/actions/runs/47345148066
- Run #9 is historical evidence and does not validate current HEAD.
- No build result is claimed for the current development HEAD. The guarded final-build trigger was added, but the workflow-configuration commit had no associated run in the connected run listing.
- User previously reported successful installation and launch on Huawei MatePad Air 2023; this is user-reported device evidence.

## Current implementation
- Android Kotlin + Jetpack Compose; namespace/applicationId `ai.bfb.azkar`; Debug adds `.debug`.
- Counter domain rules and repetition inheritance foundations exist; the home screen maps stable placement IDs to counter state and displays the batch-1 morning/evening collections.
- Global repetition default, sample category override, item override/reset, and counter progress are persisted using the current prototype's SharedPreferences approach.
- Four appearance palettes and font scaling controls exist as prototype features.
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
- Full session persistence/recovery, completion hiding, 10-second undo, 30-day trash, Focus/Eyes-free and related counter requirements.
- Final approved brand identity, full theme library, screen designs, and Widget Studio.
- Daily plan, dashboard, prayer times, qibla, Hijri calendar, offline Quran/tafsir/recitation.
- Backup, sync channels, encryption, professional intelligence additions, security review, and full test suite.
- Native HarmonyOS app and widgets.

## Current Android build configuration facts
- `VERSION` = `0.2.0-dev`; `BUILD_NUMBER` = `5`; Android versionCode reads BUILD_NUMBER.
- Android build workflow is manual-only; do not start it during feature development without the user's request.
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
1. Review `docs/BRAND_IDENTITY_PROPOSAL.md` with the user; select or revise the visual direction. Do not implement final tokens or replace app themes before approval.
2. Prepare comparable sample screens/moodboards for the selected directions, then verify contrast, Arabic shaping, RTL/LTR, phone/tablet and Light/Dark states.
3. Continue the content crash/seed fixes validation and remaining product work after the design approval gate.
1. Audit validator coverage against the complete JSON Schema contract and add local store recovery edge-case tests.
2. Add detailed field-level diff drill-down and improve revision-history ordering/metadata; extend file import to XLSX only after secure parsing is designed.
3. Transcribe the original batch exactly, then connect approved repository content to the home screen while preserving user-owned state.
3. Transcribe the original first batch fully from its exact source; do not reconstruct missing text.
4. Migrate UI away from hard-coded sample data while preserving progress and overrides.
5. Implement real categories and durable counter sessions.
6. User requested build validation on 2026-12-04. The current HEAD has no associated workflow run; manual dispatch is not exposed through the connected GitHub action interface. User can start it from Actions → Android Build → Run workflow. Do not claim success without an actual workflow result.

## Change history
- 2026-12-04: Android Compose prototype, basic Glance widget, version 0.2.0-dev/build 2.
- 2026-12-04: Verified successful Android Debug CI run #9 on commit 2385bbe (historical).
- 2026-12-04: Counter/repetition domain rules, JUnit coverage (not run), persisted sample category override UI, item override reset, manual-only build trigger; build 5.
- 2026-12-04: First content manifest, schema v1, lifecycle policy, typed Kotlin models, JSON codec, strict schema-v1 structural validator, atomic local package store, ContentRepository abstraction/adapter, Compose JSON import/review/approval screen, pending-review pointer persistence, stable-ID diff/review fingerprint, approval/rollback, and diff/validator/codec/store tests authored. No build/test execution; version/build unchanged.\n- 2026-12-04: Batch 1 transcribed to `docs/content/seed-batch-01.v1.json` as DRAFT revision 1: 47 canonical records, 46 placements (24 morning, 22 evening), selectable count alternatives, after-Fajr timing, and user-submitted-unverified editorial status. Home screen remains on demo data; runtime integration and editorial review are pending.

## NEXT SESSION HANDOVER
- Review first: `PROJECT_STATE.md`, `docs/HANDOVER.md`, `docs/DECISIONS.md`, content schema/policy, `ContentModels.kt`, `CounterRules.kt`, and `MainActivity.kt`.
- Current code still uses hard-coded demonstration content; no runtime content integration is claimed.
- No build or tests were run for this content foundation.
- Exact next action: add file-based import and staged revision history/rollback controls; then transcribe the exact original user batch before replacing demo content. Keep counters and user overrides isolated.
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
