## 2026-12-11 — Single source of truth and archive policy

- `main` is the only canonical production source baseline; open PR branches are proposals until reviewed and integrated.
- Keep one concise root `PROJECT_STATE.md` for current facts, one root `ROADMAP.md` for active work, one `docs/HANDOVER.md` for resumption, and one `docs/MEMORY_INDEX.md` for routing. Do not append duplicate status snapshots to all of them.
- Preserve historical status files, stale branches, and superseded PR evidence under `docs/archive/` or the branch retention index. Archive is not deletion.
- Old references should resolve to a short pointer to the canonical document. Keep archived copies byte-for-byte with their source blob SHA.
- Archive/branch deletion is prohibited until final application review, CI, data-integrity checks, target-device acceptance and explicit user approval.

---

## Approved full Android architecture refactor — 2026-12-11

The user explicitly authorizes full decomposition/refactoring of `MainActivity.kt` and related Android source responsibilities. This supersedes the earlier restriction against changing `MainActivity.kt`. The controlling condition is **zero loss of existing functionality**; optimization and professional coordination between app features and services are required.

Implementation policy:
- Refactor incrementally on isolated branches/stacked PRs; do not perform a single high-risk rewrite.
- Preserve all existing public/internal contracts until callers are migrated and verified.
- Preserve data formats, IDs, SharedPreferences keys, database schemas, notification IDs/channels, deep links, widget actions, service intents, permission flows, and backup/sync compatibility.
- Separate UI, navigation, state ownership, domain logic, repositories, and Android platform services; do not move Android lifecycle work into composables.
- Add tests before changing behavior; performance claims require measurable evidence.
- No feature removal, version/build/package-ID/signing change, APK/release build, installation, or merge is authorized merely by this refactor approval.

Canonical plan: `docs/ANDROID_ARCHITECTURE_REFACTOR.md`.

---

# Architecture & Product Decisions

## Daily Plan & Dhikr — merged and CI-validated (2026-12-07)

- PR [#26](https://github.com/Mohammedazizhedia/Azkar/pull/26) was squash-merged into `main` as commit `c5465fa8d71bb7d28f30c59fe90cfbd49384027b`.
- CI run [#1776](https://github.com/Mohammedazizhedia/Azkar/actions/runs/47894715943) passed on the PR merge ref `e819d272644d3e13e84b39d35b64f60928f5a5e0`.
- JVM unit tests: **226 passed, 0 failures, 0 ignored**. Android instrumentation Kotlin sources compiled successfully; instrumentation execution and physical device acceptance were not performed.
- Debug lint: **0 errors, 34 warnings**. Debug APK assembly, signature verification, package ID and version metadata checks passed.
- Delivered artifact: `Azkar_v0.3.0-dev_build10_debug.apk`; package ID `ai.bfb.azkar.debug`; Android versionName `0.3.0-dev-debug`; versionCode `10`.
- APK SHA-256: `e9448689fbfa8face8b0ba28e77692b3751a951f01870c39c25c60e97ef9342a`.
- Version remains **0.3.0-dev / Build 10**; Debug only. No Release APK was built.
- Issue [#25](https://github.com/Mohammedazizhedia/Azkar/issues/25) remains open only for physical phone/tablet acceptance: RTL layout, group switching/restoration, multi-step Undo, date-specific Today/Tomorrow behavior, notifications and permission/exact-alarm behavior.


## Approved product decisions

| Area | Approved decision |
|---|---|
| Platforms | Android Native and HarmonyOS Native are both in scope and are to be developed in parallel, with platform-appropriate implementations. |
| Android | Kotlin, Jetpack Compose, Android Glance. |
| HarmonyOS | ArkTS and ArkUI; Android Glance is not treated as a native HarmonyOS widget implementation. |
| Google services | Mode A — No Google Services in the app. |
| Quran | Offline Quran; tafsir packages are optional downloads. |
| Prayer times | User selects the calculation method during setup. |
| Audio | Offline Adhan and recitation. |
| Language | Follow device language. |
| App lock | Optional and disabled by default. |
| Settings engine | Build independently, then evaluate reuse in SuperHub. |
| Repository | `Mohammedazizhedia/Azkar`, public, default branch `main`. |
| Package ID | Current observed Android ID is `ai.bfb.azkar`; final identity remains subject to user confirmation. Do not change without approval. |
| Widgets | Expandable library without a fixed 30-template ceiling; Widget Studio is required. |
| Dashboard | Daily/weekly/monthly/yearly dashboard and editable reusable daily plans. |
| Data portability | Import the user's Excel file when supplied; support exporting all or selected content in multiple formats. |
| Customization | Categories and adhkar can be renamed, reordered, moved, and customized. |
| Sync/security | Preserve the approved encrypted backup and sync channels; do not silently drop any channel. |
| Professional additions | Azkar Intelligence, Smart Counter Recovery, Universal Widget Actions, Content Integrity Center, local Design Presets Marketplace, Device Compatibility Engine are all in scope. |

## Counter behavior
- Changing a target must preserve the completed count. Example: 2/3 becomes 2/5.
- Keep target count and completed count as separate values.
- A lower target must not silently erase completed progress.
- Increment actions must not clamp an already-completed count down to a newly lowered target.
- Default targets come from each entry's repetition definition in the supplied content sheet. Open-ended or unresolved wording is not to be misrepresented as a verified numeric count.
- Repetition inheritance order: per-dhikr override > subgroup override > parent category override > sheet-provided default. A group-wide edit updates the current group while preserving progress and explicit per-dhikr overrides.
- Global repetition default is persisted. Domain resolution is implemented as item override > category override > global default.
- Changing a parent default must not overwrite explicit category or item overrides. Null overrides restore inheritance.
- Category override editing is persisted for the current demonstration category; reset returns to the global default.
- Per-item override editing is persisted; reset returns to the category override or global default.
- Current UI demonstrates sample data only. Real user-defined group/category management remains in progress.

## Content lifecycle (approved engineering policy)
- Seed content is versioned and replaceable; user-owned state is stored separately.
- Stable IDs identify canonical dhikr records and collection placements. Morning/evening placements may reference the same canonical record.
- Every batch revision is preserved; a resubmission creates a new revision and a diff, never a silent overwrite.
- Import changes are classified as added, unchanged, modified, or proposed removal.
- Text/reference/virtue/grading changes and removals require editorial review before publication.
- Count alternatives remain explicit options; never collapse alternatives such as 10/100 to an arbitrary number.
- Seed updates must not reset completed progress, user repetition overrides, favorites, notes, sessions, or custom ordering.
- User-submitted religious text/attributions remain unverified until independently reviewed.
- Contract: `docs/content/CONTENT_SCHEMA_V1.schema.json`; lifecycle rules: `docs/content/CONTENT_LIFECYCLE.md`.
- Runtime foundations now exist: typed models, schema-v1 JSON codec, strict dependency-free structural validation before decoding, atomic local package staging/current storage, explicit draft-to-review transition, immutable revision snapshots, stable-ID diff classification, review fingerprint, approval, and rollback. The application-facing `ContentRepository` interface and `LocalContentRepository` adapter are in place. Validator, codec, and Android store instrumentation tests are authored but unexecuted; Compose UI integration remains pending. Approval must use the fingerprint returned by a fresh diff preview.

## Visual identity and approval gates
- Direction: Spiritual Futurism, independent Azkar identity.
- No DejaVu Sans.
- Support RTL/LTR, Light/Dark, responsive phone/tablet layouts, and WCAG contrast targets.
- Do not begin final visual implementation before the user approves the design.
- Final delivery is not approved until the user explicitly says: **اعتمد**.

## Current observed technical facts (not final product decisions)
- Current repository version: `0.3.0-dev`.
- Current build number / Android versionCode: `10` (root `BUILD_NUMBER`).
- Current Android applicationId: `ai.bfb.azkar`.
- Debug build currently appends `.debug` to applicationId and `-debug` to versionName.
- Android build workflow is manual-only (`workflow_dispatch`) during feature development.
- Release signing is configured in Gradle/workflow but signed Release and update-over-install remain unvalidated by a new CI run.
- Do not commit signing keys or secrets. Do not change applicationId or signing identity without inspection and appropriate approval.

## Change control
Do not delete or materially weaken an approved requirement without explicit user approval. Record new decisions here and update `PROJECT_STATE.md`, `ROADMAP.md`, `CHANGELOG.md`, and `docs/HANDOVER.md` in the same change batch.

## Content-management UI boundary — 2026-12-04
- The first management UI is a separate full-screen Compose flow opened from the home header.
- Initial import is JSON paste only and accepts schema-v1 packages in `DRAFT` status; the existing codec validator runs before local staging.
- Approval is only offered after explicit draft-to-review and diff preview, and uses the exact preview fingerprint.
- Pending batch ID/revision are stored in UI preferences to restore the review after screen recreation; content itself remains in the atomic repository store.
- The current approved package is shown independently. The home screen continues to use demonstration records until the original batch is transcribed exactly and migration can preserve all user-owned state.
- No build or tests were run for this UI milestone.

## JSON document import — 2026-12-04
- The content-management screen supports Android Storage Access Framework document selection for JSON files in addition to paste.
- File content is read incrementally and rejected above 5 MiB before decoding; package schema validation and DRAFT-only staging remain mandatory.
- Spreadsheet import is intentionally deferred until archive expansion, parser limits, formula handling, and malformed workbook defenses are specified.

## Revision history and rollback UI — 2026-12-04
- The local repository exposes lists of staged (draft/review) and approved revisions for management screens.
- Approved revisions are removed from the pending queue by updating the staged lifecycle copy to APPROVED; immutable approved snapshots remain under the approved store.
- The UI supports reopening staged revisions and requires explicit confirmation before making an older approved snapshot current again. Rollback does not delete newer snapshots or touch user-owned counters/settings.


## First adhkar batch transcription — 2026-12-04
- The user's first batch is stored at `docs/content/seed-batch-01.v1.json` as batch `seed-batch-01`, revision 1, status `draft`.
- It contains 24 morning placements and 22 evening placements (46 total) across 47 canonical records. Separate canonical records preserve session-specific wording/virtue/reference differences.
- The submitted repetition alternatives are represented explicitly: morning placement 14 offers 1/10/100 as stated by the user; evening placement 13 offers 10/100. The after-Fajr timing note is retained.
- Every canonical record is marked `user_submitted_unverified`. This is transcription, not hadith authentication or editorial approval.
- Do not load the draft into the home screen. First review its exact text and references through the revision-aware workflow, then approve and integrate while keeping user-owned state separate.


## Batch-1 runtime preview decision — 2026-12-04
- The first user batch is bundled as an Android asset and rendered on the home screen as a DRAFT preview when no approved local package exists.
- The home screen must show an explicit warning while displaying any unapproved user-submitted religious text/virtue/reference. This preview is not editorial approval or a claim of religious verification.
- A locally approved package takes precedence over the bundled DRAFT. The normal content-management lifecycle remains the only approval route.
- Stable placement IDs are used as counter-progress and per-item-override keys; seed content remains separate from user-owned state.
- Repetition alternatives stay intact in the package. Until an alternatives selector is implemented, the UI initializes from the declared default, then the first option, then 33 as fallback.


## Brand identity proposal — 2026-12-04
- `docs/BRAND_IDENTITY_PROPOSAL.md` v0.1 is a proposal for user review, not an approved design decision.
- The proposal follows the previously approved Spiritual Futurism direction and explores eight theme directions within one Azkar identity.
- Mineral teal, warm ivory, antique brass, and the listed font candidates are provisional. Do not lock palette, typeface, logo, app icon, or replace current UI until explicit user approval.
- Contrast figures are preliminary pair calculations; final component/state contrast and device rendering must be tested before implementation.


## Theme library expansion — 2026-12-04
- The user explicitly chose to retain all 16 visual theme directions as selectable theme candidates; do not reduce the set to a shortlist.
- The 16 candidate directions are listed in `docs/BRAND_IDENTITY_PROPOSAL.md` v0.2: Emerald Sanctuary, Moonlit Indigo, Dawn Sandstone, Jade Horizon, Obsidian Halo, Pearl & Sage, Twilight Plum, Desert Night, Sage Harmony, Evening Rose, Serene Gray, Soft Beige, Twilight Lavender, Dusty Rose, Dune Warmth, and Mist Aqua.
- Each direction is intended to support separately tuned Light and Dark variants, accessible contrast, Arabic RTL, and phone/tablet layouts.
- This confirms retention of the full theme scope, not final approval of exact hex values, typography, logo, or implementation. Do not change the app's current theme until the final visual system is explicitly approved.


## Selected bilingual app icon concept — 2026-12-04
- User explicitly selected the latest ornate icon concept containing both «أذكار» and “Azkar”. Treat this as the selected artwork direction and do not revert to the text-free concept.
- At the time of this decision (2026-12-04), the exact approved image file was not yet present. Superseding update (2026-12-05): bilingual artwork is now stored at `brand/icon/azkar-launcher-original.png` and Android launcher assets are committed. Its byte-for-byte identity against the separate Google Drive file remains unverified.
- This icon decision does not approve the remaining screen mockups, exact theme palettes, or font selection.

## Stage 3 screen-design baseline — 2026-12-04
- `docs/STAGE_03_SCREEN_DESIGN.md` v0.1 defines navigation and screen requirements for Home, Dhikr Card, Focus Mode, Groups/Content Management, Statistics, Settings, and Widget Studio.
- All 16 theme directions remain in scope, each with Light/Dark variants; contrast, Arabic shaping, RTL/LTR, responsive phone/tablet, and accessible states are required.
- This is a design specification only. No production UI implementation or theme replacement is approved until the user reviews the screen designs.

## Stage 4 settings domain contract — 2026-12-04
- Introduce a platform-neutral settings model before wiring new UI or persistence. Stable theme IDs retain all 16 user-requested directions.
- Default appearance follows the system. Font scale is constrained to 0.85–1.60. Global repetition default must be positive.
- Completion behavior defaults to KEEP_VISIBLE; HIDE_WITH_UNDO and ADVANCE_WITH_UNDO are modeled but not activated without user choice.
- Settings remain separate from content packages and counter progress.
- Existing SharedPreferences keys and current UI behavior must remain intact until a backward-compatible adapter and migration tests are in place.
- Implementation baseline: `domain/settings/AppSettings.kt`; architecture sequence: `docs/ARCHITECTURE.md`.

## Stage 4 settings persistence adapter — 2026-12-04
- The first persistence adapter reuses the existing `azkar_preferences` SharedPreferences file to avoid a destructive migration.
- Legacy `palette`, `font_scale`, and `global_target` remain readable. Typed keys are added for the new settings contract.
- Only Emerald Sanctuary, Moonlit Indigo, Dawn Sandstone, and Twilight Lavender map to the current four prototype palettes. Other theme IDs must remain distinct and must not be coerced into an unrelated legacy color set.
- UI migration is deferred until adapter tests run and current preference behavior is verified.
- Adapter: `data/settings/SharedPreferencesSettingsRepository.kt`; tests: `androidTest/.../SharedPreferencesSettingsRepositoryTest.kt`.



## Decision — batch sharing, exports, and private notes (2026-12-04)
- Users can select individual adhkar, the current collection, multiple built-in collections, and saved custom groups.
- Sharing opens the Android Sharesheet. Export formats are TXT, Markdown, JSON content package, CSV, and HTML.
- Personal notes are excluded by default. A user may opt in to include notes in text/CSV/HTML; JSON content-package export excludes notes to keep private user notes outside canonical content.
- CSV includes UTF-8 BOM and prefixes formula-leading cells to reduce spreadsheet formula injection. Import is currently JSON package or CSV; direct XLSX parsing remains pending.
- Imported content is always DRAFT / USER_SUBMITTED_UNVERIFIED. Import does not approve or replace the active package.


## 2026-12-06 — No-build development and continuity decisions
- Current user instruction supersedes earlier build cadence: continue code and GitHub edits, but do not initiate builds until explicitly requested.
- Keep app version 0.3.0-dev and BUILD_NUMBER 7; do not consume a versionCode merely for source edits.
- Development workflow is manual-dispatch only and Debug-only. Release packaging is excluded from the active test workflow; preserve existing signing identity/secrets for any future explicitly approved release process.
- Temporary completed-card hiding is presentation state only. Returning Home restores visibility but must not alter counter progress, events, session history, or daily/weekly/monthly/yearly achievements. Existing Undo remains available before leaving the reading session.
- Daily plans are calendar-date keyed. Midnight rollover changes which date is presented as today; it must not copy/delete plan records or mutate prior achievement history.
- Status-bar, home opacity, plan-row navigation, and midnight-refresh source edits await verification and physical-device acceptance.

## Home Studio implementation decisions — 2026-12-06
- Home background crop uses normalized focal coordinates (0.0–1.0) on both axes; the same alignment is used by preview and dashboard so selected framing is predictable.
- The text-protection overlay has a 25% minimum opacity. Users may choose stronger protection up to 85%; this intentionally prevents a fully exposed photo from silently reducing text readability.
- Per-card appearance overrides inherit global Home values until explicitly overridden. Reset removes only the selected card's override and does not modify global appearance.
- Home Studio edits remain draft-only until Apply. Cancel closes the editor and discards draft changes; imported-but-unapplied images are cleaned up as part of the cancellation path.
- Actual phone/tablet accessibility acceptance remains a separate gate; source contrast calculations are safeguards, not a substitute for device testing.


## Prayer accountability architecture — 2026-12-06
- Reuse the existing `PrayerName`, timezone-aware `PrayerTimeCalculator`, `PrayerDashboardScreen`, and `PrayerAlarmScheduler`. Do not add a parallel prayer-time engine, receiver, application ID, or package namespace.
- Keep accountability as a separate domain and repository bounded context. Daily JSON snapshots and follow-up settings use their own SharedPreferences namespace; they must not rewrite counters, adhkar, favorites, notes, settings, or widget data.
- Outcomes are explicitly user-reported. The app must not infer whether a prayer was performed from elapsed time, notification delivery, or opening the app.
- A follow-up reminder is disabled by default, uses 30 minutes when enabled, supports per-prayer opt-out and delay overrides, and uses the existing seven-day scheduler. Do not assume exact-alarm access; preserve a graceful inexact fallback.
- Rawatib, Shaf/Witr, and Qiyam are separate tracking categories. The default 12-rakah rawatib structure is a baseline for tracking only; school-specific differences and religious wording require qualified review.
- Notification body tap opens the Prayer Dashboard with the accountability panel expanded. Three one-tap actions record congregation / on-time / not-yet in the scheduled local-date record; not-yet is not counted as missed.

- Reuse the existing Glance Widget Studio and per-instance `DashboardWidgetConfig`. Add accountability as a new widget element/template; do not copy the sample's static `RemoteViews` providers or create duplicate widgets. Request a best-effort one-time refresh after notification actions.


## 2026-12-06 — Evaluation build and emulator gate
- Decision: keep the Android evaluation package Debug-only; do not generate a Release APK without the user's separate approval and a verified stable signing key.
- Push-triggered `[build]` runs execute JVM tests, compile instrumentation sources, lint, assemble Debug, verify APK metadata/signature, and upload the APK/ZIP/checksums.
- Emulator-backed instrumentation execution is retained for manual workflow dispatch so a slow emulator boot does not block delivery of the evaluation APK. It remains an explicit QA gate, not a passed test in run #1325.
- The Debug signing certificate changed between build 8 and build 10. Future update continuity requires a stable keystore managed as a protected GitHub Actions secret; do not advise uninstalling the user's current app without data backup.

## Super Master Advisor — user decision 2026-12-06
- The user rejected an autonomous Super Master Agent empowered to make and execute project decisions on their behalf.
- Adopt an advisory-only Super Master Advisor for the Azkar project. It reviews repository/code/CI evidence, coordinates specialist perspectives, analyzes priorities and risks, and recommends the best option with alternatives and rollback considerations.
- The user alone makes final decisions. Any product/source implementation, commit, build dispatch, release/publication, data migration, religious-content approval, package/signing identity change, or consequential/destructive action requires explicit user authorization.
- Read-only inspection and preparation of decision briefs/proposals are permitted. No recurring automation, continuous background operation, or control of ChatGPT's New Chat UI is authorized or promised.
- Absolute boundaries: never delete or disable the app/repository; never delete or silently overwrite user data or approved work; never change package identity/signing identity; never change version/build or dispatch a build without specific approval; never claim unverified evidence.
- Full operating contract: `docs/SUPER_MASTER_ADVISOR.md`.



## 2026-12-07 — Adhkar DRAFT provenance and fast-build policy

- Preserve the user's 253-record source exactly; append user-requested salawat only with explicit editorial classification and provenance.
- Salat al-Madad and Salat al-Inam are stored as `IJTIHAD`, not as verified hadith/sunnah. No fixed count or special virtue is asserted.
- Mashishiyya and the requested ahzab must not be added from partial, conflicting, or uncollated text; retain them as pending until a complete source and human collation are available.
- Standard Debug build workflow is hard-capped at 20 minutes. To achieve this, the default workflow runs JVM tests, compiles Android instrumentation tests, lint, and APK assembly without emulator boot/run. This reduces runtime coverage; instrumentation tests remain compiled but are not executed in this fast path.
- No version/build-number change and no build dispatch in this integration batch.


## 2026-12-07 — Daily plan and shared dhikr presentation
- In daily-plan rows and the Home plan preview, display the linked dhikr body instead of its numbered source title. Do not change the saved schedule, reminder, counter, completion, or ordering settings.
- Add a persisted opt-in setting to open categories with no subgroups directly on their adhkar. Categories with subgroups keep the existing hierarchy and explicit show-all action; this setting never flattens a branched category.
- Use one Quran-aware dhikr text presentation for all entries: retain Quranic curly braces, center a detected basmala on its own line, and show a trailing bracketed surah/ayah citation below the text. Do not alter stored source text or references.
- Custom group names must be unique (case-insensitive); renaming the same group remains valid and must preserve its stable ID and position.
- No build/version increment or test pass is claimed until CI is run.


## Dynamic content sections and V10 intake — 2026-12-07
- The content taxonomy must have no fixed maximum number of sections. Section IDs are generated from stable section names; the import pipeline discovers section membership from workbook headers rather than enumerating known categories.
- For V10 workbooks with a consolidated membership matrix, the matrix is authoritative for canonical records and section placements. Individual section tabs provide order, subgroup headings, and local count wording. Exact-text duplicate records share one canonical record but keep separate placements.
- Non-dhikr planning material (currently the single `مقترح - خصائص التطبيق` row) must not be presented as a countable dhikr. Proposed spiritual-content sections remain visibly prefixed as `مقترح` and remain DRAFT until review.
- V10 index reports 322 placements and 264 unique materials; individual sheet totals are inconsistent, so import must use the consolidated membership matrix and surface the generated counts for review. Never silently reconcile by dropping or inventing content.

## Ijtihadi repetition and editorial status display — 2026-12-07
- Ijtihadi target defaults are derived from the parsed source default: preserve 4, 7, or 100; use 7 for every other or unresolved default. Keep the source's ijtihadi wording separately as audit metadata.
- Ijtihadi mode is disabled by default. It is a separate setting from the existing default-count mode and has persisted per-section and per-subgroup overrides. Toggling modes must not reset progress or overwrite explicit per-dhikr targets.
- Editorial status colors are presentation only, never a substitute for the actual status text. The UI offers side-bar, corner-mark, and colored-border styles, plus a global disable switch. The status label remains available in expanded details.


## Workbook technical proposals are not dhikr — 2026-12-07
- The V10 `مقترح - خصائص التطبيق` sheet describes application metadata (material type: Quran/Hadith/Wird, time, search tags, Durrar al-Sunniyyah source link, audio reading). Do not present that row as a countable dhikr. Preserve the requirements in the roadmap and implement them as structured content metadata when scheduled.


## V10_2 JSON matrix reconciliation — 2026-12-07
- Imported source format: `موسوعة_الأذكار_الشاملة_V10_2.json` (291 master records).
- The source matrix (`master_items.groups`) contains 348 membership marks including one technical-only membership. After excluding the technical row, 347 dhikr memberships remain across 25 groups.
- One additional source dhikr (ID 69) has an empty matrix membership list; it is preserved as an unassigned row. The technical-only feature row (ID 260) is excluded.
- The category-sheet representation contains 346 item rows, two fewer than the non-technical matrix memberships. Those two matrix-only memberships are retained because the user explicitly requested the matrix checkmarks to drive the application.
- All category names beginning with the source proposal prefix are displayed as normal group names; the technical feature sheet is not imported as dhikr.
- Reliability labels are preserved as supplied. The source label `موثوق` is not treated as independent verification by the application.
- This is structural reconciliation only, not independent religious review.


## Daily Plan and Dhikr completion UX — 2026-12-07
- Selecting parent groups, subgroups, and individual adhkar creates one date-specific plan membership set. Deduplication uses stable Dhikr IDs; removing a plan item must never delete canonical content.
- Today and Tomorrow are independent date-keyed plans. At local midnight, tomorrow's date becomes today's without copying or resetting historical completion.
- A Dhikr task opened from a dated plan must retain that plan date for completion synchronization.
- Completed-item hiding is presentation/session state, not content deletion or counter reset. Reopening a list restores visibility while preserving count and history.
- Undo is a reverse-ordered session action and must be available for multiple completed items while the list remains open.
- Secondary Dhikr toolbar actions are grouped in a clearly labeled menu to reduce unexplained icons and crowding.
- This records the user's requested behavior; implementation remains subject to automated and physical-device validation.


## Priority Dhikr and reminder behavior — 2026-12-07
- A daily plan may mark at most two Dhikr tasks as priority. This is a plan-local flag and does not alter source content or repetition counts.
- Optional missed reminders are only scheduled for explicitly prioritized Dhikr tasks, 30 minutes after their scheduled time, and only while they remain incomplete. The feature is disabled by default and controlled separately from ordinary plan reminders.
- The reminder may show the benefit and reference exactly as stored in the source, with wording that identifies it as source-provided text. The app must not claim that a user definitely lost a divine reward or spiritual benefit.
- A notification opens the date-specific Today/Tomorrow plan. Device acceptance of notification delivery, permissions, exact-alarm fallback, and navigation remains required.


## 2026-12-08 — Prayer product scope decisions
- Adopt the prayer master execution prompt as the implementation source of truth: `docs/PRAYER_MASTER_EXECUTION_PROMPT.md`.
- Prayer tasks in Daily Plan are prayer bundles with independent Fard, rawatib, Adhan response, dua, post-prayer adhkar, Qiyam and Shaf/Witr subtasks; no duplicate prayer database.
- Fard primary outcomes: congregation, on-time alone, missed. Not-yet/not-recorded/excused remain neutral and distinct. First congregation is a separate target.
- Canonical Azkar records are reused for religious text to avoid duplicated or drifting wording.
- Widget Studio is deferred to the final cross-domain integration phase.
- The Elmoshaf Dropbox folder contains Mushaf materials, not verified Adhan audio/assets; do not infer Adhan content from it.


## 2026-12-08 — Prayer implementation decisions

- Keep the prayer work on a dedicated feature branch until source verification is complete; do not open a pull request while the only repository PR workflow automatically builds and packages a Debug APK.
- Use Android's platform Geocoder for optional city-name lookup instead of adding a Google Play Services dependency. A selected result only fills the city label and coordinates; the user must verify the IANA time zone. Manual coordinates remain the fallback on devices without a geocoder backend.
- Treat the iqama countdown as a personal reminder based on the user's configured delay. Never represent it as the actual mosque iqama schedule.
- Friday quiet mode is opt-in and independently configurable; preserve a restoration alarm so disabling automations cannot leave Do Not Disturb active indefinitely.
- Keep Adhan recordings user-selected and local until a catalogue's redistribution licences and attribution are verified. No unverified audio source is bundled.
- Keep the after-Adhan supplication in a sourced reminder card; do not duplicate it into the canonical adhkar dataset without the separate content-integrity review.


- Add native current-device location selection using Android `LocationManager` with runtime coarse/fine permission handling. Do not assume the device's time zone matches a manually selected remote city; require the user to verify it before saving.


## 2026-12-08 — Prayer implementation batch 2

- Prayer follow-up notifications now expose the three requested recorded outcomes as Android notification actions: congregation, on-time alone, and missed. The neutral “not yet” state remains available in the accountability screen rather than consuming a fourth notification action that Android may hide.
- Fixed cross-midnight attribution: a post-prayer follow-up is recorded against the local calendar date of the original prayer time, not the later notification delivery date. Added a pure date helper and a regression test for a 23:50 prayer whose 30-minute follow-up arrives after midnight.
- Added `PrayerDhikrBundles`, a canonical-ID-only map against `azkar-encyclopedia-v11.source.json`: pre-salam content (ID 111), common post-salam content (IDs 104–109 and 112), the special Fajr/Maghrib dhikr (ID 113), and the separate post-Witr dhikr (ID 110). The mapping deliberately does not copy text, counts, benefits, sources, or reliability metadata. Shared morning/evening adhkar (IDs 11, 76–78) are not duplicated into the post-prayer sequence.
- Added unit tests for bundle uniqueness, phase placement, Fajr/Maghrib-only inclusion, and Witr separation.

### Remaining integration
- The canonical bundle mapping is implemented and tested in source, but its interactive session UI/deep link and Daily Plan prayer-bundle presentation are not yet wired. Do not describe the post-prayer adhkar session as complete until the UI uses these IDs and the user can open/complete them.
- The full Gradle test suite, lint, physical device checks, and APK build have still not been run in this workstream.


## 2026-12-08 — Prayer implementation batch 3

- Connected the prayer dashboard to the V11 post-prayer content. The dashboard now exposes separate entry points for Fajr, Dhuhr, Asr, Maghrib, Isha, and Witr; each opens the corresponding filtered dhikr session, and Back returns to the prayer dashboard.
- Corrected the bundle references to the actual V11 placement IDs (encyclopedia-v11-NNN--after_prayer). The source IDs alone are not the IDs used by the app's displayed placements; this correction prevents empty/missing prayer sessions. The bundle continues to reference content only and does not duplicate editorial text or metadata.
- Added a prayer-and-sunnah summary card to the Daily Plan. It reads the selected date's prayer accountability record, shows the five fard prayers with configured times when available, displays recorded outcome states, and summarizes rawatib, Shaf/Witr, and Qiyam. Opening the card routes to the prayer dashboard with accountability expanded. The card remains a summary of the existing accountability source of truth, not a second independent prayer-completion store.
- Added no new audio assets and no unlicensed recordings. City/time-zone limitations from prior batches remain: a selected remote city's IANA time zone still requires user verification.
- Source edits and unit-test expectations are committed on this feature branch only. No Gradle tests, lint, APK build, or physical-device checks have been run. No PR was opened or merged; 0.3.0-dev / Build 10 remain unchanged.

### Remaining work
- Run the full JVM test suite and Android lint/build after authorization; verify the prayer session opens every referenced V11 placement and Back navigation on-device.
- Verify the prayer-aware Daily Plan scoring with the added regression suite and device checks; fard and rawatib progress is now derived from the existing accountability repository as the single source of truth.
- Complete IANA time-zone selection/verification, licensed Adhan catalogue/downloads, and review smart-silent/Friday-mode restoration interactions.


## 2026-12-08 — Prayer / Daily Plan integration batch 4

- Removed the stale duplicate prayer-card block and redundant repository state from DailyPlanDashboardScreen. The previous duplicate referenced an obsolete callback name and duplicated the newer dedicated prayer summary. The surviving card is wired to the current onOpenPrayerAccountability callback.
- Daily Plan progress now incorporates the five fard accountability outcomes and the twelve-rakah rawatib baseline in its completion percentage, alongside the existing dhikr and Quran tasks. Jamaah/on-time count as completed; missed fards count as missed and incomplete; rawatib contributes a 0..1 partial fraction.
- Neutral prayer states (NOT_RECORDED and NOT_YET) are excluded from the fard percentage denominator until the user records a final outcome. They remain visible as neutral labels in the prayer summary card and are not silently classified as missed.
- Weekly completion bars now include the available prayer-accountability progress for each date. The seven-day count includes the five fard slots and the rawatib item when prayer data is readable.
- Daily Plan prayer summary now displays configured prayer times from the saved prayer settings when available, and safely shows a dash when no prayer schedule is configured. The nullable settings load is handled without crashing.
- The completion summary card was retained/restored and now explains that Qiyam and Shaf/Witr are shown as rakah records without inventing a target. Their counts remain visible in the prayer card but are not scored until the user-defined goal semantics are specified.
- Added DailyPlanPrayerProgressTest coverage for completed fards/rawatib, missed and neutral prayer outcomes, and the no-prayer-data fallback. Tests have been added but not run.

### Remaining work
- Integrate user-selectable Qiyam and Shaf/Witr goals only after agreeing clear target semantics; do not assume a fixed nightly target.
- Continue reviewing quiet-mode overlap, manual DND changes, permission revocation, and restoration reliability.
- Complete explicit IANA timezone selection/verification and a license-checked Adhan audio catalogue/download workflow.
- Run JVM tests, lint, and debug build only when build/test execution is authorized; physical-device validation remains outstanding. No APK, PR, merge, or release was performed in this batch.


## 2026-12-08 — Prayer automation hardening batch 5

- Quiet-mode start now validates the intended end timestamp before saving the user's previous interruption-filter snapshot. A delayed/expired start alarm can no longer create a stale restoration snapshot without actually entering quiet mode.
- Quiet-mode restoration now checks whether the current interruption filter is still the app's quiet filter. If the user changed DND to another mode during the quiet interval, Azkar preserves that newer choice and clears its stale restoration metadata instead of overwriting the user's manual change.
- The prayer-aware Daily Plan completion calculation treats NOT_RECORDED and NOT_YET fard states as neutral and excludes them from the fard denominator. A missed fard remains incomplete and is separately counted as missed. Rawatib contributes partial progress against the 12-rakah baseline.
- Added regression tests for prayer-aware progress and neutral fard states. No tests, lint, build, or device validation have been executed in this batch.

### Remaining work
- Verify quiet-mode restoration on Android versions/devices, including permission revocation and device reboot; the current manual-DND guard protects explicit filter changes that are observable at restore time.
- Decide whether and how users configure Qiyam and Shaf/Witr targets before counting them as completion goals; current UI records rakaat without imposing a default.
- Complete IANA time-zone selection/verification and the license-checked Adhan audio catalogue/download workflow.
- Run JVM tests, lint, and debug build only after explicit build/test authorization. No APK, PR, merge, or release was performed.


## 2026-12-08 — Quiet-mode permission recovery
- If notification-policy access is revoked when the quiet-mode restoration alarm fires, retain the original filter snapshot rather than discarding it.
- Retry restoration when the app resumes after access is granted again. Respect any manual interruption-filter change made by the user; never overwrite it with the saved pre-quiet filter.
- This is a source-level reliability change and remains unvalidated on physical devices.


## 2026-12-08 — Explicit IANA time-zone selection
- Prayer setup exposes a searchable list of valid IANA zone IDs and retains manual entry. A city lookup or GPS coordinate fix must not silently infer the time zone; the user explicitly selects/verifies the city's zone.
- Save-time `ZoneId.of` validation remains authoritative.


## 2026-12-08 — Quiet-mode boot recovery
- Active quiet-mode restoration must be independent of prayer schedule configuration. Rebuild its end alarm before attempting to load prayer settings, so missing/corrupt settings cannot strand a quiet interval.
- On boot and relevant time/package/alarm-permission events, first reconcile an expired saved quiet interval if DND policy access is available, then rebuild prayer and Daily Plan alarms.
- Manual DND changes continue to take precedence over the stored prior filter.


## 2026-12-08 — Debug signing continuity

The Debug application remains isolated as `ai.bfb.azkar.debug`. CI must use a project-stable Debug-only signing key to permit in-place updates across runner instances. The key is provisioned through the GitHub Actions secret `AZKAR_DEBUG_KEYSTORE_BASE64`; it is never committed to the public repository and must never be reused for Release signing. Until the secret exists, CI explicitly labels its Debug output `ephemeral` and the artifact must not be treated as an update over an earlier Debug installation.


## 2026-12-08 — Release signing and download-center safety

- The app-update test APK must use the existing `AZKAR_KEYSTORE_BASE64`, `AZKAR_KEYSTORE_PASSWORD`, `AZKAR_KEY_ALIAS`, and `AZKAR_KEY_PASSWORD` secrets with the unchanged `ai.bfb.azkar` application ID. Do not generate or substitute an Android signing key.
- Pull-request verification must not create an APK. The release-signed test APK is built only through an explicit manual workflow input after acceptance gates are met.
- The Download Center verifies a signed catalog, package size, SHA-256, and package ID. Only the primary Quran text package may enter the primary Quran store. Optional content categories require independent stores/readers and license verification.
- No production catalog URL or durable signed package host is assumed or invented.


## 2026-12-08 — Quran content distribution policy

- Do not re-host Quran Foundation Content Sync resources as standalone ZIP packages. Use the authenticated Content Sync API and refresh at least every seven days; keep OAuth secrets on the backend and audio in private app storage without export.
- Standalone Quran text packages are currently allowlisted to Tanzil Project / CC BY 3.0 / Hafs an Asim. Catalog and embedded package provenance must match.
- KFGQPC official 1441 Hafs vector material may be used in software; do not advertise a 604-page image package until every rendered page is validated.
- QuranEnc translations require edition-specific compliance with no modification, attribution, version/transcript metadata, corrections reporting, and update conditions. No tafsir redistribution right is inferred.


## Verified execution update — 2026-12-08 18:46 UTC

- **XLSX fail-closed repair merged:** PR #34 merged as `8e5f94eb2a51185a29607de08db2ded32b08b6e9` after exact-head CI #1865 passed Kotlin compilation, JVM tests, Android test compilation and lint. Added worksheet-specific failure for missing headers, missing count/benefit/source columns and empty eligible category sheets. No APK was built. Issues #4 and #12 remain open for actual workbook import through Android SAF and Huawei/Samsung device acceptance.
- **Quran catalog publishing:** PR #33 remains draft. Exact-head CI #1864 passed catalog builder/signature tests, Tanzil package validation, JVM tests, Android test compilation, Kotlin compilation and lint. The APK job was skipped. No signing secret was accessed and no catalog was published.
- **Quran wird widget:** PR #35 remains draft and exact-head CI is pending. It adds a Glance element backed by the existing date-keyed DailyPlanStore, with exact task-ID matching and no inferred page range or second progress store.
- **Prayer/Adhan:** source audit is documented in issue #10. Multi-city/season official fixtures and physical Huawei/Samsung alarm/audio evidence remain outstanding.
- **Daily Plan/Dhikr:** stable-ID multi-select and deduplication exist. Mixed-category plan-session navigation remains incomplete because the current MainActivity callback opens one item's original category/subgroup rather than all selected date-plan Dhikr IDs. This shared-file change is held until the separate Bubble/Curtain conversation's ownership window is clear.
- **Scope boundary:** Bubble and side-curtain implementation remains with the user's separate conversation. Do not modify its files here.
- **Version/build:** preserve `0.3.0-dev` / build `10`; Debug only. No APK or Release artifact was created in this batch.
- **No PR other than #34 was merged in this batch.** No physical-device acceptance is claimed.


## 2026-12-08 19:43 UTC — Verified continuation checkpoint

- PR #36 (signed Tanzil catalog publisher) merged to `main` at `c3f6b662245733485bbad264ffb9876b3749e5e2`. Exact-head CI #1877 succeeded: publisher/signature unit tests, Tanzil package validation, JVM tests, Android test compilation, Kotlin compilation and lint. APK job was skipped. No catalog signing secret was accessed and no catalog was published; the manual publish workflow still requires the dedicated `AZKAR_QURAN_CATALOG_PRIVATE_KEY_BASE64` secret and explicit authorization.
- Quran-wird Glance work was moved from stale PR #37 to clean current-main PR #38 (`feature/quran-wird-widget-clean-after-catalog-2026-12-08`) after #36 merged. Old PR #37 is closed as superseded. PR #38 contains only the widget implementation/tests (no duplicated status-doc edits); exact-head CI run #1880 is in progress. Do not merge until that run succeeds and the diff is reviewed.
- The widget reads the existing date-keyed `DailyPlanStore`, matches Quran progress by exact task ID, and does not infer page ranges or create a second progress store. Huawei/Samsung launcher resize/refresh acceptance remains outstanding.
- XLSX fail-closed importer fix PR #34 remains merged at `8e5f94eb2a51185a29607de08db2ded32b08b6e9`; actual Android SAF workbook import and device acceptance are still open.
- Prayer/Adhan multi-city/season fixtures and physical alarm/audio evidence remain open. Daily Plan mixed-category session navigation remains held because it touches shared `MainActivity` while the separate Bubble/Curtain work is active.
- Bubble/Curtain ownership remains with the separate conversation; no files from that workstream were changed here.
- Preserve `VERSION=0.3.0-dev`, `BUILD_NUMBER=10`, and `applicationId=ai.bfb.azkar`. No APK was built, no Release output was created, no device test was claimed, and no production catalog was published.


## 2026-12-08 — Adhkar Experience Redesign decisions
- Drawer appears only inside Adhkar browsing; invocation is right-edge gesture plus a visible contextual control. It must not be globally available from Home, Prayer, Mushaf, Settings, Statistics, Content Management or Widget Studio.
- Drawer hierarchy is section → subgroup → dhikr, with semantic icons, compact cards, drag reorder and persisted stable IDs.
- Soap-bubble interaction is approved both in-app and as an optional external Android overlay. External overlay requires explicit opt-in and permission disclosure. Tap triggers the configured action and pops/dismisses; long press opens the related notification settings/details. Notification scheduling/content rotation details remain pending the user's later specification.
- Hidden-item management is approved as Show All + sequential Undo + durable chronological history. Undo reverses the most recent visibility operation. Trash/deletion remains a distinct workflow.
- All screens need consistent top bars; count subtitles must be legible. Existing four-action menu semantics are retained and visually refined.
- Color selection is visual-first; opacity controls expose 0–100% where applicable. Add app-level 12/24-hour display formatting without changing stored instants or alarm calculations.
- Source-defined repetition counts take precedence; no blanket default of 33. Repetition overrides remain item > subgroup > section > source count > explicitly chosen fallback for genuinely unspecified values.
- Quran-aware marker/template logic must avoid double wrapping while preserving original text and citation semantics.
- Implementation branch: feature/adhkar-experience-redesign-2026-12-08. Master prompt and detailed spec are stored in docs/ADHKAR_EXPERIENCE_REDESIGN_MASTER_PROMPT.md and docs/ADHKAR_EXPERIENCE_REDESIGN_SPEC.md.
- First visibility-history domain/repository/test slice is authored but not UI-wired or build-verified.

## 2026-12-08 — Appearance and time controls
- App-level time display preference is SYSTEM / HOUR_12 / HOUR_24, default SYSTEM. It changes display formatting only; stored prayer instants, timezone rules and alarm scheduling remain unchanged. It is applied to Home, Prayer, Daily Plan and Settings previews.
- Opacity for glass surfaces, Home cards, per-card overrides and Home image overlay supports 0–100%. Text contrast is computed independently and must not be faded as a side effect of surface opacity.
- Color selection is visual-first via gradient HSV picker. HEX remains optional under advanced controls, not the primary input path.


## Android outside-app bubble — 2026-12-09

- Use a separate Android `WindowManager` service with `TYPE_APPLICATION_OVERLAY`; do not overload the in-app Compose bubble.
- Require the user to explicitly grant `SYSTEM_ALERT_WINDOW`; the setting must not report active when permission is missing.
- Use a user-visible `specialUse` foreground service with a persistent Stop/Restore notification for ongoing overlay operation. The declared subtype explains the user-enabled dhikr reminder use case.
- Hide the external window while the Azkar activity is foregrounded to prevent duplicate in-app/external bubbles.
- Persist only the overlay's dock coordinates in a dedicated preference file; reuse the existing bubble preferences for size, opacity, palette and duration.
- Do not promise lock-screen display or boot auto-start. Validate OEM behavior separately.
- HarmonyOS requires a separate ArkUI/system-overlay design; Android APIs are not assumed portable.
- This is an implementation checkpoint, not release approval: CI, device QA and Play policy review remain outstanding.

# Architecture & Product Decisions

## Bubble/curtain review decisions — 2026-12-09

- External-bubble duration means maximum background-visible time, not service lifetime while the app is foreground. The timer is cancelled on foreground entry and restarted on background entry/notification restore.
- Notification Stop is a user opt-out and persists `showOutsideApp=false`; this avoids lifecycle callbacks restarting a service the user explicitly stopped.
- Do not expose settings that currently have no runtime implementation. Lock-screen visibility remains platform/OEM-dependent; scheduled triggers/quiet hours await scheduler integration; curtain reduced-motion awaits animation wiring. Existing serialized preference fields are retained for compatibility.
- Curtain edge settings are literal edge-only gestures. Disable the framework's broad drawer swipe recognizer and route only the selected left/right edge drags to `drawerState.open()`.
- Configuration changes are not app-background transitions; suppress the background signal during activity recreation to avoid overlay flashes.


## Curtain gesture ownership clarification — 2026-12-09

- A curtain edge recognizer must not claim horizontal gestures that start in the middle of the adhkar content. Filter the initial pointer-down against enabled physical edge zones before waiting for horizontal touch slop; use `requireUnconsumed=true` so child controls retain already-claimed gestures.
- The framework drawer swipe recognizer remains disabled. Only a completed drag from a configured edge in the matching direction may open the curtain.


## Notification action state propagation — 2026-12-09

- When a foreground-service notification changes a persisted setting, any still-composed settings UI must observe the same SharedPreferences store and refresh its local state. The listener is scoped to the settings composable lifetime and removed on disposal.


## Foreground-service recreation semantics — 2026-12-09

- Any non-STOP notification or lifecycle command must ensure foreground promotion before it can return from `onStartCommand`, including when a PendingIntent recreates the service.
- A fresh service instance cannot infer that an Activity is visible; default to background and require Activity lifecycle synchronization to explicitly set foreground. Existing service instances continue to use ACTION_FOREGROUND/ACTION_BACKGROUND.


## Debug signing key continuity and clean-install baseline — 2026-12-09

- The user approved uninstalling the currently installed Build 10 before installing the next Debug APK; this permits a clean install rather than an in-place update from the old certificate.
- Retain the existing GitHub signing secrets unchanged. The permanent Debug signing certificate pin is `57fd77f3d60faa95c362668b89c83cfe80a4ffd32f9f68edcf731d5b2064ce3c`.
- Set `docs/INSTALLED_DEBUG_CERT_SHA256` to the same fingerprint as the canonical pin to record the approved clean-install baseline. This is not key generation or rotation.
- Every future Debug APK must be signed by the same pinned certificate. Any future rotation requires explicit user approval and a documented migration/backup plan. Never silently generate an ephemeral key.
- Uninstalling the current app can erase local app data; advise a backup first. Debug only; no Release APK.


## Daily Plan clean-main integration decision — 2026-12-09

- Treat current `main` as the sole source of truth for all existing product code and cross-workstream state. Recover only the reviewed Daily Plan/calendar delta from PR #43 onto a new branch based directly on current main; do not merge, rebase, or force-push the divergent PR #43 branch.
- Preserve current-main `MainActivity.kt`, QuranWirdTargetResolver/Quran.ws integration, V11 content, prayer runtime, outside-app bubble/curtain, workflow and signing configuration. Do not edit bubble/curtain-owned files in the Daily Plan integration.
- The Daily Plan screen may be transplanted only after its callback signature is checked against current MainActivity. Quran tasks must continue to open the target through the installed offline corpus and the current Quran resolver; no parallel Quran navigation resolver is introduced.
- Shared project documents are updated as a separate documentation/memory synchronization commit on the integration branch. Historical status snapshots are not current truth once superseded by the latest coordinator checkpoint.
- CI and device acceptance are separate gates. The PR workflow's quality verification does not build an APK; no build, merge, or device result is inferred from source transfer.

 
## Bubble consolidation decision — 2026-12-10
- Do not merge the stacked PR #84/#86 chain directly: #84 was based on an older main commit and GitHub currently reports it as not mergeable; #86 is based on #84 rather than current main.
- Consolidate the reviewed bubble source changes on a fresh branch created from current main. Transfer only the five relevant Android source files; do not copy stale Gradle/signing/catalog configuration or overwrite current-main documentation wholesale.
- Preserve current-main Quran catalog public key, application identity, version/build, and signing configuration.
- The outside-app empty-text change is a candidate recovery fix, not proof that overlay visibility works on a real device. Treat CI, APK production, and device acceptance as separate gates.
- Superseded PRs and branches must remain available until the consolidated implementation is validated and merged. No destructive cleanup before verified merge.


## PR #88 synchronization decision — 2026-12-10
- Never merge #88 while its shared preference/settings/test files revert PR #87's 45-second default, 15–180-second duration bounds, Lavender option or regression tests.
- Reconcile on the #88 branch using current-main versions as the baseline, then reapply only #88 curtain-specific defaults and ordering helper. Preserve MainActivity curtain behavior and avoid overwriting unrelated current-main work.
- Keep #88 Draft/unmerged until exact-head no-APK CI and later physical-device acceptance. No APK unless the user explicitly requests it.


## PR #80 selective integration decision — 2026-12-10

- Do not merge the stale/diverged PR #80 branch wholesale. Selectively port its Daily Plan and prayer work onto a fresh branch from current main.
- Current-main implementations take precedence for files/hunks already changed by PR #88, especially the side curtain. Do not copy the three stale curtain-overlap hunks from PR #80 MainActivity.
- Preserve the current-main Quran reader and signed-catalog work. Do not copy PR #80's Quran publisher/workflow changes unless a separate review proves they are still needed.
- Keep the original PR #80 open and unchanged for traceability. Merge the new integration PR only after exact-head CI and code review pass, and only with user approval.
- Reminder freshness tests must use positive synthetic epoch timestamps that remain positive after subtracting their full replay window; do not weaken production time-window predicates to accommodate invalid fixtures.


## Selective integration of PR #80 — 2026-12-10

- Decision: do not merge the stale/diverged PR #80 branch wholesale. Transfer only reviewed Daily Plan/prayer behavior onto a branch based on current main.
- Preserve mainline Quran/Mushaf integration and current curtain implementation; do not transplant unrelated Quran publisher/workflow or old curtain changes.
- A Daily Plan prayer task must pass its specific Fard prayer to accountability navigation; the panel expands the matching prayer. Generic entry opens the overview.
- Keep positive timestamp validation in production. Tests must use a synthetic `now` value greater than their 12-hour/6-hour subtraction windows.
- Merge gate: exact-head CI green, final diff reviewed, then explicit user approval. No APK build during this integration.


## Dhikr encyclopedia count semantics — 2026-12-10

- Original source count and its exact wording are immutable source data.
- A user-authored legacy ijtihadi count from the workbook must be retained as provenance and active fallback; never classify it as an app-generated suggestion.
- New rules compare only against the original source count, never chain on a prior rule output. Scope order is global < group < subgroup; narrower overlapping multi-group scope wins at the same hierarchy level. Ambiguous overlapping scopes with conflicting outputs are rejected.
- Effective-count precedence: per-placement override > most-specific matching rule > explicit legacy workbook ijtihadi count > original source count. If all are absent, keep the count unset; do not invent 7 or 33.
- Move preserves placement identity and count; copy creates a new placement and must carry the active source-placement count as an independent destination override. New group numbering is appended locally.
- Preserve the V11 source verbatim. Reconcile the actual workbook and JSON before any migration; current Dropbox contains a V10 XLSX and a V11 JSON only.
- Implementation is isolated in Draft PR #98; merge only after exact-head CI, review, and explicit user approval. No APK build.

- Copying an existing placement snapshots its current effective count into an independent destination override. Later source edits/rule changes do not silently change the copied placement. Moving keeps the original placement ID and therefore its existing override.

- Do not infer user-authored ijtihadi counts from the JSON when `custom_count` is blank. GitHub V11 JSON is 291 rows but empty custom counts; Dropbox file named V11 JSON has internal title V10; the only available XLSX is V10. The exact V11 workbook is required for source reconciliation; never substitute V10.


## UI and count-provenance decisions — 2026-12-10

- Conditional ijtihadi rules are editable from the existing group settings section and may be global or scoped to selected parent/subgroup IDs.
- Per-placement overrides are stored against placement IDs, searchable by dhikr title/text, and do not change other appearances of the same canonical dhikr.
- Applying or removing an override updates the active target and linked Daily Plan target only for items without an explicit manual target; current progress is preserved.
- Every dhikr card displays the source-defined count and source repetition wording when present. When an ijtihadi target is active, the card states that it is an additional choice and not the source count.
- The helper for copying an active count exists, but actual move/copy UI/service wiring is not complete.


## 2026-12-10 — Count, membership and occasion decisions

- Matrix copy/move is expressed through membership checkboxes: retain source + add destination = copy; remove source + add destination = move.
- The count source is selected per dhikr row. A new placement snapshots the source placement's active target when available; otherwise the persistent count resolver is used. The snapshot is stored under the new placement ID so later source changes do not propagate.
- New placement positions are assigned within the destination parent/subgroup list, not copied from the source list.
- `timingNoteAr` is the independent free-text “when to say / occasion” field. It is preserved by XLSX and JSON import, displayed in cards/Focus Mode and editable as device-only personalization.
- Free-text occasion notes are not sufficient to trigger calendar automation. Structured Hijri/event triggers and moon-sighting confirmation remain a separate phase; do not infer them from prose.
- Approved day-boundary choices are midnight, Fajr and Maghrib; integrate one canonical day ID across plans, stats, sessions and reminders before claiming completion.


## Structured Hijri occasion linkage — 2026-12-10

- Calendar automation must use explicit structured triggers attached to placements; legacy `timingNoteAr` is display text only and must never be parsed heuristically.
- Trigger types currently supported in the content model: named Islamic event, Hijri month, exact Hijri date, inclusive day range within a Hijri month, and ISO weekday.
- A trigger may carry an Arabic display label and source reference. The source reference is provenance text, not proof of religious authenticity.
- No automatic trigger mappings are being written into canonical V11 until each mapping is reviewed. Calculated dates and physical moon-sighting confirmation remain distinct states.
- Occasion recommendations/reminders must remain optional and must not silently alter the user's Daily Plan.


## Azkar settings center boundaries — 2026-12-10

- Azkar settings must have a dedicated الأذكار والعداد center rather than being buried in General.
- Keep card presentation settings separate from counter behavior settings. Scope-aware appearance (all cards, group, individual dhikr) must not mutate content or progress.
- A count-target change must preserve current progress. Hiding a completed dhikr is a visibility action, not deletion; restoration and Undo remain available.
- Counter haptics and sound are user preferences and must be wired to actual counter interactions. Defaults: haptics enabled, sound disabled.
- Advanced settings should be progressively disclosed; do not expose a control until its persistence and behavior are implemented and tested.


## قرارات مركز إعدادات الأذكار — محتوى البطاقة — 2026-12-10

- تفضيلات إظهار الفائدة والفضل والمصدر ووصف التكرار ووقت القول إعدادات عرض محلية مستقلة عن بيانات الموسوعة.
- القيم الافتراضية تحافظ على السلوك السابق: العناصر ظاهرة، والتفاصيل قابلة للفتح والإغلاق.
- وضع «عرض التفاصيل دائمًا» بديل عن الفتح اليدوي، ويمكن الرجوع للوضع القابل للطي.
- إخفاء المصدر يخفي ملخص العدد/العبارة المصدرية وسطر الاستشهاد معًا؛ وإخفاء وصف التكرار يخفي العبارة في جميع مواضع عرضها.
- لا تسمح هذه المفاتيح بإخفاء حالة التوثيق أو تحذير مراجعة العدد داخل لوحة التفاصيل.
- لا تغيّر تفضيلات العرض نص الذكر أو المصدر المرجعي أو العدد المستهدف أو التقدم.
- لا تُضاف إعدادات شكلية أخرى قبل ربطها بسلوك محفوظ واختبارها.
