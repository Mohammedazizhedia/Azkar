# Azkar Roadmap

All approved requirements remain in scope. A checkbox is marked complete only when supported by code and/or test evidence. Reordering or deferring a feature does not remove it.

## Stage 0 — Requirements and technical baseline
- [x] Private GitHub repository exists and is accessible.
- [x] Android project baseline and continuity documents exist.
- [x] Version/build baseline recorded as 0.2.0-dev / 5.
- [x] Reconcile current project documentation and correct stale build metadata.
- [ ] Confirm final application identity with the user.
- [ ] Confirm Android/HarmonyOS build strategy and shared-module boundaries.

## Stage 1 — Research and prioritization
- [ ] Competitor and feature research.
- [ ] Prioritized delivery plan with dependencies and acceptance criteria.

## Stage 2 — Brand identity
- [ ] Spiritual Futurism brand system and Azkar-specific identity.
- [ ] Typography, color, spacing, iconography, motion, accessibility tokens.
- [ ] All 16 retained theme directions refined and implemented as selectable presets (user explicitly chose to retain all 16; exact palettes remain provisional).
- [ ] User approval gate before final visual implementation.

**Work started 2026-12-04:** Draft proposal created at `docs/BRAND_IDENTITY_PROPOSAL.md` (v0.1). It defines brand principles, a provisional mineral-teal/ivory/brass territory, Arabic/Latin typeface candidates, icon/motion principles, accessibility targets, and 16 theme directions. This is a proposal only; no theme or final identity is approved and no app UI was changed.
- [ ] Spiritual Futurism brand system and Azkar-specific identity.
- [ ] Typography, color, spacing, iconography, motion, accessibility tokens.
- [ ] At least 8 approved theme directions/presets.
- [ ] User approval gate before final visual implementation.

## Stage 3 — Screen and widget design
- [ ] Screen mockups and responsive phone/tablet layouts.
- [ ] RTL/LTR and Light/Dark variants.
- [ ] Loading, Empty, Error, Success states.
- [ ] Appearance preview and Widget Studio preview.
- [ ] User approval gate before final UI implementation.

**Work started 2026-12-04:** Added `docs/STAGE_03_SCREEN_DESIGN.md` v0.1 as the design baseline. It defines navigation, Home, Dhikr Card, Focus Mode, Groups/Content Management, Statistics, Settings, Widget Studio, UI states, responsive/accessibility rules, and review gates. The user's latest bilingual «أذكار» / “Azkar” icon concept is recorded as the selected artwork direction; the exact image binary is not yet in the repository, so no launcher asset or app UI has been changed.

## Stage 4 — Core architecture and settings
- [ ] Layered architecture, navigation, dependency strategy.
- [ ] Independent settings engine and persistence.
- [ ] Database schema, migrations, repository layer.
- [ ] Localization and accessibility foundations.
- [ ] Theme/font changes apply immediately without restart.

## Stage 5 — Adhkar and counter
- [x] Initial Arabic Compose demonstration screen and sample dhikr cards.
- [x] Basic increment/decrement and target editing.
- [x] Preserve current progress when changing target in the prototype.
- [x] Prevent progress from decreasing when target is lowered below completed count.
- [x] Persist global repetition default across app launches.
- [x] Add testable counter and global/category/item repetition inheritance domain rules.
- [x] Add JUnit tests for counter and inheritance invariants (not executed yet).
- [x] Integrate domain counter rules and global default fallback in Compose.
- [x] Persist and edit category-level repetition override (sample category foundation).
- [x] Reset category overrides to global inheritance.
- [x] Reset item overrides to inherited category/global values.
- [x] Configure guarded final Android build automation: manual dispatch remains available; pushes build only when the commit message contains `[build]`.
- [x] Define versioned seed-content package contract (JSON Schema v1).
- [x] Define content revision, diff/review, rollback, and user-state preservation policy.
- [x] Add typed Kotlin content package/domain models with structural invariants.
- [x] Add JUnit tests for canonical IDs, shared placements, count alternatives, and invalid references (not executed).
- [x] Implement runtime JSON parsing/serialization and dependency-free schema-v1 structural validation before decoding.
- [x] Implement local content repository boundary and adapter over atomic persistent storage.
- [x] Implement revision-aware JSON import preview/diff/approval/rollback; field-level diff drill-down remains open.
- [x] Transcribe first submitted batch into schema-v1 DRAFT records (47 canonical records / 46 placements; editorial review pending).
- [ ] Editorially verify Quranic text, hadith wording, references, grading, and virtue descriptions.
- [x] Connect the bundled first-batch DRAFT to the home screen as a clearly labelled unverified preview; approved local content takes precedence.
- [ ] Complete editorial review and approve batch 1 through the revision workflow.
- [x] Connect approved-package runtime loading; approved local content is authoritative and bundled DRAFT is fallback only.
- [x] Add a count-alternatives picker for USER_SELECTABLE options without overwriting progress; UI/restart verification pending.
- [ ] Category/global/per-item repetition inheritance across real editable categories; current home cards now use stable placement IDs and package-provided initial targets.
- [x] Active focus-session persistence/recovery and basic Focus Mode.
- [ ] Completed-session advanced recovery, Eyes-free, one-handed use, and on-device validation.
- [x] List completion hide/advance behaviors with 10-second Undo.
- [ ] 30-day trash for manual deletion and Compose edge-case tests.
- [x] Persistent favorites and per-dhikr local notes.
- [ ] Rename/reorder/move and custom sections.
- [ ] Import pipeline for user's Excel workbook and other approved formats.

## Stage 6 — Daily plan and dashboard
- [ ] Editable daily plans and reusable templates.
- [x] Basic all-time/today/rolling-seven-day focus-session activity summaries.
- [ ] Daily completion totals and full monthly/yearly progress analytics.
- [ ] Streaks, heatmap, goal-vs-completion analytics.

## Stage 7 — Widgets and Widget Studio
- [x] Basic Android Glance widget foundation only.
- [ ] Expandable template library; no fixed 30-template cap.
- [ ] Multiple sizes/layouts and dynamic content.
- [ ] Universal Widget Actions and interactive controls.
- [ ] Backgrounds, transparency, gradients, typography, colors, presets.
- [ ] Save/import/export widget configurations.
- [ ] Native HarmonyOS widgets implemented separately in ArkTS/ArkUI.

## Stage 8 — Prayer utilities
- [ ] Prayer times and selectable calculation methods.
- [ ] Qibla and Hijri calendar.
- [ ] Offline Adhan, DST, and location/city selection without Google services.

## Stage 9 — Quran and recitation
- [ ] Offline Quran (Hafs).
- [ ] Search, bookmarks, reading progress, khatma.
- [ ] Optional tafsir packages with license and checksum validation.
- [ ] Offline recitation.

## Stage 10 — Sync, backup, and security
- [ ] Encrypted backup/restore.
- [ ] WebDAV/Nextcloud.
- [ ] Local-network QR/NSD sync.
- [ ] Optional user-owned Cloudflare Worker relay.
- [ ] Conflict-safe synchronization and E2EE design.
- [ ] SQLCipher/AES-256-GCM and platform keystore integration.
- [ ] Threat model, privacy/security documentation.

## Stage 11 — Professional intelligence and expansion
- [ ] Azkar Intelligence.
- [ ] Smart Counter Recovery.
- [ ] Universal Widget Actions.
- [ ] Content Integrity Center.
- [ ] Local Design Presets Marketplace.
- [ ] Device Compatibility Engine.
- [ ] Ramadan, tasbih, child mode, encrypted dua journal, profiles, shortcuts, wearables where supported.

## Stage 12 — Quality, compatibility, and security
- [ ] Unit, integration, UI, migration, and import/export tests.
- [ ] Samsung S25 Ultra and Android tablet validation.
- [ ] HarmonyOS native compatibility validation.
- [ ] Accessibility, performance, SAST, dependency review, SBOM, MobSF.
- [ ] Verify no Google SDK/services in Mode A.

## Stage 13 — Build, release, and delivery
- [x] Debug APK build workflow succeeded on an earlier verified commit (run #9, commit 2385bbe).
- [ ] Release APK build.
- [ ] Stable signing strategy approved and configured through secrets.
- [ ] Verify update-over-install without uninstalling.
- [ ] Version/About/build metadata consistency.
- [ ] SHA256, release notes, README Arabic/English, privacy and permissions docs.
- [ ] Final user acceptance: **اعتمد**.

## Current execution focus
Stage 5 is the active implementation focus. The home screen now uses approved local content exclusively when available and otherwise displays the bundled batch-1 DRAFT as an unverified preview. Four collection filters, repetition alternatives, a counter-progress repository, current-progress statistics, and resumable Focus Mode are implemented. The content editor already supports JSON import, revision history, diff preview, approval, and rollback. Remaining work includes completed-session history, advanced completion/undo/trash behavior, favorites/notes/custom groups, Excel import, full theme and visual design approval, Widget Studio, prayer/Quran modules, backup/sync/security, and HarmonyOS. No current build or test result is claimed.

## Content batch 1 intake (2026-12-04)
- [x] Register 24 morning and 22 evening placements in a stable-ID seed manifest.
- [x] Transcribe batch 1 Arabic content, virtues, references, counts, and timing into schema-v1 structured records (DRAFT; editorial verification pending).
- [ ] Editorially verify religious text and attributions.
- [ ] Integrate approved records into the app without overwriting user customizations.

## Content package contract (2026-12-04)
- [x] `docs/content/CONTENT_SCHEMA_V1.schema.json` — versioned content package schema.
- [x] `docs/content/CONTENT_LIFECYCLE.md` — revisioning, import diff, editorial review, rollback, and user-data isolation rules.
- [x] `androidApp/src/main/java/ai/bfb/azkar/domain/content/ContentModels.kt` — typed Kotlin domain models.
- [x] `androidApp/src/test/java/ai/bfb/azkar/domain/content/ContentModelsTest.kt` — model invariant tests authored; execution pending.
- [x] Add schema-v1 JSON encode/decode adapter.
- [x] Add atomic local content package staging/current storage.
- [x] Add explicit draft-to-review lifecycle transition.
- [x] Add stable-ID added/unchanged/modified/removed diff preview.
- [x] Bind approval to the reviewed diff fingerprint and retain approved snapshots for rollback.
- [x] Add JUnit tests for content diff classification/fingerprint (authored; execution pending).
- [x] Add strict schema-v1 structural validation before decoding and validator test coverage (tests authored, not executed).
- [x] Add JSON codec round-trip and invalid-field JUnit tests (authored, not executed).
- [x] Author Android instrumentation tests for local store staging, revision immutability, draft-to-review, fresh fingerprint approval, and rollback (not executed).
- [x] Add initial Compose content-management screen with JSON paste, validation, staging, review, diff summary, and approval; keep home-screen sample content unchanged.
- [x] Add Android document-picker JSON import with bounded 5 MiB streaming reads.
- [x] Add staged revision history/discovery, reopen pending revisions, approved snapshot history, and confirmed rollback UI.
- [ ] Add detailed field-level diff drill-down and richer revision metadata.
- [ ] Add secure XLSX/Excel import after parser and archive-safety design.
- [ ] Connect approved repository content to home-screen Compose UI and keep user-owned state separate.
- [ ] Complete user-facing import preview/review/approval/rollback flow with file import, revision history, detailed field changes, and rollback controls.


**User decision 2026-12-04:** Retain all 16 directions shown in the brand explorations: Emerald Sanctuary, Moonlit Indigo, Dawn Sandstone, Jade Horizon, Obsidian Halo, Pearl & Sage, Twilight Plum, Desert Night, Sage Harmony, Evening Rose, Serene Gray, Soft Beige, Twilight Lavender, Dusty Rose, Dune Warmth, and Mist Aqua. Every direction is expected to support Light/Dark variants and accessible Arabic-first layouts. This does not yet approve final exact colors or authorize replacing the current app theme.

## Stage 3 wireframe blueprint — 2026-12-04
- [x] Convert screen requirements into concrete layout and interaction contracts.
- Added `docs/STAGE_03_WIREFRAMES.md` v0.1. This is a design deliverable only; visual mockups, user review, accessibility validation, and final UI approval remain open. No production UI changes were made.

## Stage 4 architecture foundation — 2026-12-04
- [x] Add a platform-neutral typed settings model and repository boundary.
- [x] Represent all 16 retained theme directions using stable theme IDs.
- [x] Validate font scale bounds and positive global repetition defaults.
- [x] Add backward-compatible persistence adapter and instrumentation tests (authored; execution pending).
- [ ] Extract settings/domain use cases from the Compose root and introduce navigation boundaries.
- [ ] Decide database technology and document versioned migration plan.

Stage 4 is active in parallel with remaining Stage 3 visual-review deliverables. The typed settings model and backward-compatible adapter are now wired for the currently exposed palette, font scale, global repetition default, completion behavior, and Focus Mode screen-awake preference. All 16 theme variants, remaining accessibility controls, navigation/state extraction, and database migration remain open. Stage 3 is not complete: visual mockups, accessibility validation, and user review remain pending. See `docs/ARCHITECTURE.md` and `domain/settings/AppSettings.kt`.

## Stage 4 settings persistence adapter — 2026-12-04
- [x] Add backward-compatible SharedPreferences settings adapter.
- [x] Preserve legacy palette/font-scale/global-target keys while introducing typed settings keys.
- [x] Add instrumentation tests for legacy reads, typed round-trip, and invalid enum fallback (authored; execution pending).
- [x] Wire the currently exposed palette, font scale, global target, completion behavior, and Focus Mode screen-awake preference through the typed settings adapter (tests pending).
- [ ] Complete navigation/domain extraction and decide database/migration strategy after data migration tests.


## Stage 4 settings UI integration — 2026-12-04
- [x] Wire the typed settings repository into the Compose root for the existing four-palette selection, font scale, and global repetition default.
- [x] Preserve the legacy `palette`, `font_scale`, and `global_target` keys through the adapter.
- [ ] Wire all 16 theme candidates and System/Light/Dark mode with separately tuned Light/Dark palettes.
- [ ] Wire completion behavior, reduced motion, haptics, sound, and Focus Mode screen-awake settings.
- [ ] Extract navigation and settings state/use cases from `MainActivity.kt`.
- [ ] Execute unit/instrumentation tests and validate existing stored preferences on-device.
- [ ] Select database technology only after mapping current counter/content persistence and migration requirements.

The latest code change is a partial UI integration, not a completed settings engine. Counter/category/item keys and content storage were deliberately left untouched. No build or tests have run for this commit.


## Final build automation — 2026-12-04
- [x] Keep manual workflow dispatch available.
- [x] Add a guarded push trigger that runs the Debug + signed Release build only when the final commit message contains `[build]`.
- [ ] Trigger and verify the final build after all implementation, tests, security checks, and version metadata are complete.
- [ ] Inspect APK artifacts and SHA-256 checksums; validate release signing continuity before claiming install-over-update readiness.

The workflow-configuration commit itself has no associated run in the connected run listing. This is not a build result.

## Stage 5 — user-selectable repetition options
- [x] Carry count alternatives from the versioned content package into the displayed dhikr model.
- [x] Show a count picker only for `USER_SELECTABLE` repetition definitions with multiple options.
- [x] Persist a selected count as an item override while preserving current progress.
- [ ] UI-test the picker and verify the selected count survives app restart and content revision changes.
- [ ] Keep `EDITORIAL_REVIEW_REQUIRED` choices hidden until editorial approval changes their policy.

## Stage 5 implementation increment — collections, statistics, and progress storage
- [x] Add a dedicated counter-progress repository while retaining the legacy `progress_<placementId>` keys.
- [x] Add Android instrumentation tests for legacy progress reads, save isolation from target/category preferences, and invalid negative stored values (authored; execution pending).
- [x] Route increment, decrement, and target-change progress writes through the progress repository.
- [x] Add home collection navigation for morning, evening, after-prayer, and general content.
- [x] Ensure an approved local content package is authoritative; use bundled DRAFT only when no approved package exists (prevents mixing approved content with draft content).
- [x] Add a current-progress summary by dhikr and collection; clearly distinguish it from daily/historical analytics.
- [ ] Add durable focus-session lifecycle and crash recovery.
- [ ] Add Focus Mode, Eyes-free and one-handed interaction.
- [ ] Implement completion behavior only with an explicit, consistent product rule; keep KEEP_VISIBLE as the safe default until hide/advance semantics are fully implemented.
- [ ] Add undo and 30-day trash for manual deletion.
- [ ] Add persistent favorites, notes, and custom collection ordering.
- [ ] Execute unit and instrumentation tests after the implementation batch is complete.

## Stage 5 — focus sessions and progress reporting
- [x] Add a recoverable active focus-session model and persistence adapter in a separate session preference store.
- [x] Add Focus Mode dialog with previous/next navigation, increment/decrement, resume after app relaunch, and explicit finish/temporary-hide actions.
- [x] Wire optional keep-screen-on behavior to the Focus Mode setting.
- [x] Add unit and Android instrumentation tests for session invariants and persistence (authored; execution pending).
- [x] Add current-progress statistics by dhikr and collection; daily/history reports remain future work until completed sessions are recorded.
- [ ] Add Eyes-free, one-handed controls, completion hide/advance/10-second Undo, and 30-day trash.
- [ ] Validate focus-session recovery and screen-awake behavior on a real Android device.

## Stage 5 — favorites
- [x] Add a separate favorites repository keyed by stable placement ID.
- [x] Add favorite toggle to each dhikr card and a favorites collection filter.
- [x] Preserve favorites independently from content package revisions and counter progress.
- [x] Add Android instrumentation tests for add/remove persistence and store isolation (authored; execution pending).
- [ ] Add favorites migration/merge handling when editorial content changes stable placement identifiers.

## Stage 5 — personal notes
- [x] Add per-placement notes in a separate local user-notes store.
- [x] Add a note editor to each dhikr card with save/delete and a 2,000-character limit.
- [x] Keep notes separate from versioned content and religious text.
- [x] Add instrumentation coverage for save/trim/delete behavior (authored; execution pending).
- [ ] Add encrypted notes storage when the application encryption/key-management layer is implemented.

## Stage 6 — session history and basic activity analytics
- [x] Record completed focus sessions separately from active-session recovery.
- [x] Preserve up to 500 completed session summaries locally (collection, start/end time, focus-mode increments).
- [x] Show all-time completed sessions, recorded elapsed duration, today's sessions/increments, and rolling seven-day sessions/increments.
- [ ] Add daily completion totals, monthly/yearly views, streaks, heatmap, and goal-vs-completion analytics.
- [ ] Validate date boundaries, timezone changes, and session history recovery on device.

## Stage 5 — completion behavior
- [x] Expose Keep Visible, Hide with Undo, and Advance with Undo as persisted settings.
- [x] Implement hide-until-next-local-day for completed list entries, with a 10-second snackbar Undo that restores visibility and reverses the completing tap.
- [x] Implement advance-to-next list behavior with a 10-second Undo that returns to the previous item and reverses the completing tap.
- [x] Keep KEEP_VISIBLE as the default; Focus Mode remains manually navigated and is explicitly documented as separate from list completion behavior.
- [ ] Add Compose UI tests for completion, undo timeout, list boundaries, target edits while Undo is pending, and day rollover.

## Stage 7 — Widget Studio (scope and baseline)
- [x] Inspect and record the existing Glance widget baseline.
- [x] Add `docs/WIDGET_STUDIO_SPEC.md` with modes, layout families, interaction rules, data integrity, accessibility/privacy, implementation sequence, and acceptance tests.
- [ ] Build a shared widget-facing state/action boundary over approved content and the existing counter-progress repository.
- [ ] Implement Single Dhikr Counter with per-instance selection and direct increment action.
- [ ] Add safe decrement, progress display, and targeted refresh after counter changes.
- [ ] Add Daily Collection mode and deep links to the matching app item.
- [ ] Add compact/standard/expanded layouts and verify resize behavior on phone/tablet launchers.
- [ ] Add per-instance Widget Studio configuration and preview.
- [ ] Add Focus Counter and Compact Reminder only after session/lifecycle behavior is specified and tested.
- [ ] Execute widget tests for process death, reboot, rapid taps, multiple instances, stale content IDs, approved/DRAFT precedence, RTL, and accessibility.

Current status: only a static hard-coded Glance widget exists. The checked items above document scope and baseline only; interactive widget functionality is still pending.

## Stage 7 — Widget Studio expanded scope
- [x] Separate app-linked widgets from independent dashboard widgets in the product specification.
- [x] Add validated independent widget content item model for Quranic text, dhikr, and free text.
- [x] Add a dedicated local widget content library with CRUD persistence isolated from counter and canonical content stores.
- [x] Add unit/instrumentation test sources for exact text preservation, validation, CRUD, and data-store isolation (authored; execution pending).
- [ ] Build the independent content editor: add/edit/delete, pin/unpin, reorder, reference metadata, and preview.
- [ ] Render selected independent text in a Glance widget without requiring a dhikr placement or counter.
- [ ] Render Arabic weekday names and Gregorian date; add optional Hijri date with disclosed convention/source.
- [ ] Add prayer-time preferences: opt-in location, manual location/timetable, calculation method, Asr method, high-latitude rule, timezone/time format.
- [ ] Integrate a validated prayer-time calculation/provider and verify against documented local method; do not claim precision before validation.
- [ ] Build configurable combined dashboard layouts and per-instance settings.
- [ ] Implement app-linked counter/collection widgets using the existing canonical progress store.
- [ ] Verify lifecycle, data integrity, privacy, RTL, contrast, resizing, phone/tablet, and launcher compatibility.


## Stage 7 — multi-instance prayer/calendar dashboard increment
- [x] Model independent widget instances by Android AppWidget ID, with compact/standard/expanded layout selection, ordered dashboard elements, selected text IDs, per-widget appearance, Arabic digits, seconds, and Hijri adjustment.
- [x] Persist each instance independently in a dedicated local dashboard-widget configuration store.
- [x] Model prayer-time source/method, Asr method, high-latitude rule, timezone, 12/24-hour preference, and manual timetable fallback in a separate local store.
- [x] Add prayer schedule validation and next-salah countdown domain logic (Sunrise excluded; next-day Fajr required after Isha).
- [x] Add Arabic weekday, Gregorian date, and disclosed Android/JDK Umm al-Qura Hijri formatter.
- [x] Add unit/instrumentation test sources (authored only; execution pending).
- [ ] Build the in-app multi-widget studio to add/configure/preview/manage several widget instances independently.
- [ ] Render all dashboard elements in Glance and support actual compact/standard/expanded responsive layouts.
- [ ] Implement validated prayer calculation provider and manual per-date correction; do not show calculated times until source/method/location are explicit.
- [ ] Implement time/date boundary refresh, next-prayer countdown refresh, reboot/timezone handling, and widget update lifecycle.
- [ ] Verify several different dashboard designs and sizes on phone and tablet launchers.
\n\n## Stage 7 — independent dashboard UI and renderer increment\n- [x] Add in-app Widget Studio entry and discover installed widget instance IDs.\n- [x] Persist per-instance layout family, ordered elements, theme, selected independent text IDs, Arabic digits, seconds, and Hijri adjustment.\n- [x] Add independent text editor for Quranic text/dhikr/free text with add/edit/delete, pin/unpin, reorder, source/reference, and approximate preview.\n- [x] Add Glance rendering for Arabic weekday, clock, Gregorian date, Umm al-Qura Hijri date, manual prayer timetable, next prayer/countdown, and selected text.\n- [x] Request immediate widget refresh after saved Studio changes and configure a 30-minute periodic refresh.\n- [x] Add manual fixed daily prayer timetable editor, timezone, Asr method, high-latitude rule, and 12/24-hour preference.\n- [ ] Replace fixed manual timetable with a validated location/method-aware daily prayer calculation provider and date-specific manual corrections.\n- [ ] Improve countdown freshness beyond the current 15-minute best-effort WorkManager refresh plus the 30-minute system fallback and test reboot/timezone/date transitions.\n- [ ] Validate all 16 theme contrast pairs, all sizes, launcher resizing, and phone/tablet layouts.\n- [ ] Implement app-linked counter/collection widgets using the canonical counter repository.\n- [ ] Execute unit, instrumentation, Glance, and on-device acceptance tests; current test sources are authored but not run.

- Added `WidgetRefreshWorker` using WorkManager with a 15-minute periodic request; Android may defer execution, and the widget provider retains its 30-minute periodic fallback. This improves countdown freshness but does not provide minute-accurate timing.


- [x] Resolve FOLLOW_APP appearance through the saved app theme and expose Hijri day adjustment, Arabic digits, seconds, and 12/24-hour display preferences.\n- [x] Clean up only the removed AppWidget ID configuration when a launcher widget is deleted; surface unreadable config without silently overwriting it.\n- [x] Add best-effort WorkManager refresh at 15-minute cadence (system may defer); exact minute-level countdown remains open.