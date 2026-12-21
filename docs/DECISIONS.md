## 2026-12-21 — Return from V1 fallback to the originating V2 date

- When V2 opens a preserved V1 plan from its legacy notice, Back must return to that same V2 date.
- Keep this route flag separate from the general "return home from V1 plan" flag so other V1 entry paths do not change.
- Build 16 already produced an artifact; the final code follow-up uses BUILD_NUMBER 17. Keep VERSION 0.3.0-dev, app ID and stable signing key unchanged.

---

## 2026-12-21 — V2 editing beside unverified legacy dates

- A valid V1 date without an exact-date verified migration journal must not silently appear as an empty V2 plan or block all V2 authoring.
- Keep the V1 source and progress untouched. Expose a separate V2 projection with a persistent notice and explicit legacy-plan route.
- Do not merge legacy tasks/progress into V2 until the exact-date fingerprint, staged payload and identity mapping pass the verified migration gate.
- Corrupt data, mismatched dates, incomplete staged migration payloads and fingerprint mismatches remain fail-closed.
- Build 16 is already a verified artifact; the return-route correction uses BUILD_NUMBER 17. Keep VERSION 0.3.0-dev, app ID and stable signing key unchanged.

---

## 2026-12-21 — Build 15 release and Adhkar shelf navigation

- Build 14 was already a verified artifact. Build 15 is now the verified follow-up (run #50813271412, artifact #17442938905); any subsequent code changes require the next build number. Keep VERSION 0.3.0-dev.
- Android system Back inside the Adhkar shelf must mirror the toolbar hierarchy, not finish the activity while a subgroup or dhikr list is open.
- For active Daily Plan V2/legacy/prayer sessions, Back returns to the originating workspace before stepping through shelf levels.
- Moving an adhkar between plan periods preserves canonical identity, completed count and sibling items; split only the moved item from a multi-item rule.
- Missing source repetition counts remain silently defaulted to 1; do not restore the older extra-count validation field.
- Keep application ID and stable debug signing certificate unchanged.

---

## 2026-12-21 — Daily Plan reader identity and completion

- Display identity is the stable placement ID; date-scoped repetition/progress identity is the canonical dhikr ID. Resolve either form at the boundary, but never use placement IDs as progress keys.
- The plan reader preserves the explicit order of selected placements and deduplicates canonical content.
- Repetition count is the single source of truth for adhkar completion. Do not show a second independent completion checkbox that can disagree with the visible counter.
- Count precedence: explicit plan override, positive source default, first positive selectable source option, then 1. Never block plan creation for a missing source count.
- The V1 migration gate remains non-destructive. When today's legacy payload is not verified, open the exact date in the legacy dashboard; do not bypass the gate or overwrite V1 data.
- A verified QVP page image is sufficient to display the Mushaf page. QVL letter segmentation is optional enhancement and cannot make an otherwise valid page package appear absent.

---

## 2026-12-15 — Quran content source selection

- Prefer Quran Foundation Content Sync for the integrated offline Quran/Tajweed/tafsir pipeline: `quran_core` includes exact Uthmani text and word-level `text_uthmani_tajweed`; `tafsirs` are supported resource groups. The official font guide documents nested Tajweed markup and QCF V4 page rendering.
- Content Sync app registration and credentials are required; private credentials must never be embedded in the APK. The local snapshot must follow the documented refresh requirement (at least every seven days when connected) and retain source/version/license metadata.
- QuranEnc API is a secondary candidate for individual Arabic tafsir editions; do not assume the browse API grants offline redistribution rights.

---

## 2026-12-15 — User acceptance failures are release blockers

- A passing Kotlin build is not sufficient acceptance for visible features. Daily Plan must visibly reload persisted tasks; Quran tafsir must actually download/install/open offline; tajweed must use verified rule ranges; frame must match the approved artwork rather than a generic geometric placeholder.
- Quran content must not be scraped or cached outside a publisher-permitted offline mechanism. Candidate QuranEnc tafsir resources require review of exact download format, source/version attribution, update obligations and license before implementation. Quran Foundation Content Sync is a separate authenticated path with a seven-day refresh obligation when available.
- Never infer tajweed rule offsets from rendered text. Only color ranges tied to the exact verified text edition may be applied.
- No merge or release based solely on CI success; require device acceptance for the three user-reported failures.

---

## 2026-12-14 — Migration coordinator verification and read-bridge guardrails

- A successful stage/readback fingerprint and VERIFIED journal state are necessary but not sufficient to activate V2 reads.
- The read bridge must accept only VERIFIED or COMMITTED migration entries whose source fingerprint still matches the current V1 date payload; staged keys alone are never authoritative.
- Recurring rules and migrated date-specific V1 tasks must be composed without duplicate task identities. Similar titles are not proof of identity; use stable IDs/canonical IDs and explicit migration provenance.
- Closed dates always resolve from immutable closure snapshots, never regenerated recurrence or mutable progress.
- Until the read bridge and full write-operation parity are tested, V1 remains the dashboard source of truth and V2 is read-only/inert. No APK, device acceptance, or merge is implied.

---

## 2026-12-14 — Daily Plan mutation serialization and migration retry identity

- All Daily Plan V2 persistence boundaries (closure, Quran date progress, Dhikr progress, rule definitions and migration journal) use one process-wide reentrant mutation lock. Store methods must not introduce instance-level monitors around the shared lock.
- A future migration coordinator must hold this same lock across source re-fingerprint, staging, readback, journal transitions and rollback so normal progress/rule writes and closure cannot interleave with migration.
- Each migration attempt has a durable positive attempt number included in the SHA-256 identity. A rolled-back attempt is immutable; the next attempt increments the number and receives a distinct record. Active attempts are reused; committed attempts remain terminal.
- Journal record schema version 2 persists the attempt number. Unknown, malformed or unsupported records fail closed and are never overwritten.
- This is a safety foundation only: no V1→V2 write, live-read switch, APK, device acceptance or merge is authorized by this decision.

## Decision RB-DP-002 — date-scoped Daily Plan Dhikr progress and operational-day boundary — 2026-12-13

**Status: IMPLEMENTED IN SOURCE; exact-head CI pending**

1. Ordinary Adhkar browsing retains the existing global counter as its source of truth.
2. A Daily Plan session uses a date-keyed repetition ledger so previous-day/global counts cannot seed or cap a new plan day. It reuses the same Dhikr card UI and action semantics; it is not a second global counter.
3. The ledger supports increment/decrement/reset/exact restoration, rejects writes after closure, and is frozen atomically into the closure snapshot. Historical dates without trustworthy ledger evidence are not backfilled.
4. Completed Dhikr cards and repetition totals are separate metrics.
5. Operational-day options are fixed: midnight→midnight; Fajr→next Fajr; Maghrib→next Maghrib. Fajr/Maghrib use the saved local prayer timetable. The interval after Isha and before the next Fajr remains in the same Fajr-based day.
6. V1 remains authoritative until migration parity, idempotency, readback, recovery and rollback gates pass. No V2 live switch or migration write is authorized by this implementation batch.

**Evidence:** `DailyPlanDhikrProgressStore`, `DailyPlanOperationalDayPreferencesStore`, `DailyPlanClosureCoordinator`, `DailyPlanDashboardScreen`, `DailyPlanAlarmScheduler`, and associated tests.

---

## Decision RB-001 — clean rebuild and source protection (2026-12-11)

**Status: APPROVED**

1. The active rebuild target is the isolated branch `rebuild/clean-application-2026-12-11`, based on `main@189c471dcf6932bc8c57a896dddc6657093b8651`.
2. The source `main` branch and historical branches remain read-only evidence during the rebuild.
3. No whole PR or branch is accepted by default. Each candidate file/feature requires two documented reviews and an explicit `ACCEPT`, `REWORK`, `REJECT`, or `DEFER` disposition.
4. Old code, data, and branches cannot be deleted until functional parity, technical acceptance, required device acceptance, and archive integrity are proven.
5. Preserve current app ID, signing identity, version/build, user data, offline-first behavior, RTL, accessibility, and source/content provenance unless separately approved.
6. Build policy remains Debug only when explicitly authorized; no Release artifact.

**Evidence:** `ROADMAP.md`, `PROJECT_STATE.md`, `docs/rebuild/REBUILD_PROTOCOL.md`, `docs/rebuild/FILE_MIGRATION_LEDGER.md`.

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


## 2026-12-12 — Prayer automation module boundary

Pure prayer-automation state and rules belong in `:core-domain` when they depend only on Kotlin/JVM time and domain prayer types. Android persistence and one-time SharedPreferences migrations, AlarmManager scheduling, BroadcastReceivers, notification channels, audio playback, sensors and Do Not Disturb access remain in `:androidApp`. This boundary avoids leaking Android APIs into the domain module and preserves existing on-device preference keys.


## 2026-12-12 — Explicit APK build gate

A Debug APK may be produced only by an explicit `workflow_dispatch` request with `build_debug_apk=true`. Pull-request titles and commit-message markers must never trigger APK assembly. Pull-request validation remains no-APK. This prevents routine source migration and test verification from producing installable artifacts without the user's request.


## ADR-RB-003 — Coordinated V2 user-group UI cutover

**Status:** Implemented in the isolated rebuild branch; device acceptance pending.

The Settings management flow and batch-selection flow must move to the V2 hierarchical repository/controller together. Mixing V1 and V2 writers risks divergent persisted representations. Batch selection is read-only and resolves selected root/subgroup membership through the tree-aware resolver. Group membership changes must not delete canonical dhikr records or counter progress. No on-device migration/write is permitted without backup-first review and user approval.

Exact-head source verification passed on `f56f28a` (workflow 48999526225). This does not constitute device acceptance or permission to merge PR #124.


## Quran text-package crash recovery — 2026-12-12

A package may be restored only from an archive that passes the repository's complete decoder/integrity checks. A valid active package wins over a stale backup; when active is missing or corrupt, a verified backup may be restored. Invalid active bytes are quarantined where restoration is possible. Staging data is never promoted solely because it exists. The previous backup is retained until the newly activated archive passes decoding. Explicit package removal must delete recovery backup/staging files to avoid resurrecting removed content. Exact-head CI and device acceptance are mandatory follow-up gates; this change does not establish the cause of the separate two-package update regression.


## Quran recovery verification boundary — 2026-12-12

Workflow #49019065891 validates commit `14d4a710`, including the first four recovery tests. Any later test additions or source changes require a new exact-head CI run; earlier green CI must not be attributed to a later commit. Debug APK production remains manual-only and was skipped for this verification.


## Quran.ws page-package recovery rules — 2026-12-12

The QVP page installer uses uniquely named staging and backup directories. Recovery may restore only a backup that passes complete manifest, exact inventory, per-file SHA-256 and 604-page header verification. A valid active package takes precedence; invalid active data is quarantined before restore. Staging is never promoted based on presence or partial contents. The reader checks for backup candidates before invoking full recovery so ordinary page reads do not repeatedly hash the complete package. Exact-head CI and update-over-existing device validation are required before declaring this complete.


## QVP recovery concurrency — 2026-12-12

QVP recovery must use a process-wide lock because page-store readers may instantiate separate installer objects concurrently. Instance-level synchronization alone is insufficient to prevent two readers racing to rename the same backup directory. Regression coverage must include concurrent reader initialization.


## ADR — Daily Plan routine/calendar redesign target (2026-12-13)

**Status:** Product target accepted; persistence and boundary implementation pending.  
**Tracking:** [Issue #126](https://github.com/Mohammedazizhedia/Azkar/issues/126).

1. Replace manual Today/Tomorrow generation as the primary mental model with a persistent routine template projected automatically onto each operational date.
2. Separate routine rules from non-routine date/recurrence rules; do not copy yesterday's tasks or progress to tomorrow.
3. Organize Daily Plan around setup, execution/display, progress/accountability and a dedicated calendar.
4. Setup includes adhkar, Quran and prayer. Adhkar routine has morning, evening and during-day periods; users can select groups, subgroups or individual adhkar and create personal adhkar without editing V11.
5. Execution reuses existing adhkar counters/session, Quran reader/QuranWirdEngine and prayer accountability; no duplicate progress stores.
6. Accountability reports adhkar-card counts and repetition counts separately, plus prayer and Quran progress.
7. Routine edits affect future/open dates only; closed-day snapshots remain immutable. Calendar recurrence edits distinguish a single date from future occurrences.
8. Boundary semantics remain unresolved: Maghrib→Maghrib and midnight→midnight are clear; latest wording says Fajr→Isha, while prior accepted context names Fajr as a day-start option and an earlier preference was Isha→next-Maghrib. Resolve post-Isha attribution before coding.
9. No APK/build in this phase; no Release or merge; preserve app identity, signing, VERSION, BUILD_NUMBER and user data.


## Daily Plan boundary clarification — 2026-12-13 (confirmed)

The user confirmed the three selectable operational-day modes: **Midnight→midnight**, **Fajr→next Fajr**, and **Maghrib→next Maghrib**. In Fajr mode, the period after Isha through the next Fajr remains within the same operational day; Isha is not a closing boundary. This resolves the earlier ambiguity. Use local saved prayer times/timezone for Fajr and Maghrib modes.


## Decision — global personal Dhikr library and Mushaf export (2026-12-13)

- Dhikr authoring is a global Adhkar-library capability, not a Daily Plan-only feature. Daily Plan references and schedules durable library records.
- User-created Dhikr content lives in a separate versioned user-owned repository; packaged V11 remains immutable. Existing canonical Dhikr are linked by stable IDs, not copied.
- Reuse the existing canonical user group tree and management controller for personal groups/subgroups and membership. Do not add a parallel group editor.
- Mushaf supports exporting one or multiple selected ayat into an existing or newly created Adhkar group. Multiple ayat can become separate Dhikr records or one combined record, preserving exact order, Uthmani text and Quran source/package/surah/ayah provenance.
- Quran-derived text remains immutable within the imported record; optional title, benefit/notes and repetition target are user metadata. Missing/unverified source text must fail closed; never fabricate or normalize Quran text.
- Imported personal Dhikr must flow through the same search, selection, counter/session and Daily Plan adapters as other library records, with no duplicate counters or Quran reading progress.


## Technical decision — personal Dhikr library and Quran export (2026-12-13)

- User-created Dhikr records live in a separate versioned local library, not inside or as edits to the immutable V11 source package.
- Each personal record has one stable ID used by the unified Adhkar list and group membership. Group placement references this ID; do not clone content or counters per group.
- Quran export uses exact ayah text and source metadata from the checksum-validated installed Quran package. Preserve selection in Mushaf order; never normalize or manually reconstruct Quran text. Quran-derived text is immutable in the personal editor.
- Multi-ayah export is a separate explicit selection mode. Preserve existing long-press share and word-study gestures.
- Export first persists the personal record, then optionally adds its ID to a selected group. If group assignment fails, the saved record remains in the general personal library; do not roll back or discard it.
- Current integration checkpoint: "أذكاري" is a normal Adhkar collection; group manager can include personal records. Exposing every user group in the main drawer and adding safe archive/delete controls remain follow-up work.


## Technical decision — custom group browsing (2026-12-13)

- User-created groups are navigation scopes, not new content stores. Resolve membership to stable Dhikr IDs and display the existing records and counters.
- Selecting a root includes its direct members and its direct subgroups; selecting a subgroup includes only its own members. Overlapping memberships are de-duplicated by the existing domain resolver.
- Group mutations notify the host state to reload the canonical tree. A load/codec failure must remain visible and must not be treated as an empty tree or saved over.
- Personal library search and metadata display are read-only presentation changes; user-entered authentication notes are not equivalent to editorial verification.
- Do not implement permanent deletion of personal records until content-preserving trash/restore semantics are designed and tested.


## Technical decision — custom group ordering (2026-12-13)

- The user-managed group tree owns display order for custom group views: root/subgroup positions determine group sequence, and each group's member ID sequence determines member order.
- Root selection includes direct members followed by subgroups; subgroup selection remains scoped to that subgroup. Duplicate member IDs are emitted once, at first occurrence.
- Do not apply catalog/category reorder to custom group views; it must not override the explicit order saved in group management.


## 2026-12-13 — Daily Plan UX structure
- Adopt `docs/DAILY_PLAN_UX_DESIGN_SPEC_2026-12-13.md` as the visual/interaction companion to the canonical functional target.
- The four destinations are distinct: Build, Run, Progress, Calendar. The landing panel is only an overview and must not masquerade as the complete plan experience.
- First-use state must not show fabricated/zero progress. Adhkar card completion and repetition completion remain separate units.
- Preserve existing source-of-truth repositories; UI must not create parallel counters or prayer/Quran progress stores.


## 2026-12-13 — Daily Plan status reconciliation

- Existing V1 Daily Plan and global personal Dhikr/Mushaf export features are prior implementation, not new backlog to recreate.
- V2 rule/projection domain and persistence are foundations only until the live dashboard uses them. No production UI may silently mix V1 and V2 writers.
- Do not switch the dashboard from V1 until complete lossless mapping, date-scoped Quran progress persistence, dry-run/parity, journaled writes, verified readback and rollback safeguards are complete.
- The launch panel's existing View/Progress/Calendar actions are not accepted as completed Run/Progress/Calendar workspaces.


## 2026-12-13 — Daily Plan V1 compatibility mapping
- Map all 18 serialized V1 task kinds explicitly to one of the three V2 axes; unknown values fail closed and remain eligible for raw-payload migration diagnostics.
- Preserve V1 task completion/target in compatibility metadata; do not convert the Boolean to V2 repetition progress. V2 rule-definition completion remains zero.
- Preserve Quran target discriminator/reference and keep visited-page progress date-scoped and separate from recurring rules.
- Preserve grouped Dhikr membership/member completion and prayer identity/subtask as references to their existing sources of truth.

## Daily Plan — authoritative checkpoint 2026-12-13 21:58 Egypt

> This checkpoint supersedes earlier Daily Plan notes that describe Tomorrow as a separate product feature or mark Calendar/Update as unstarted without checking the existing work. Do not reimplement completed Update/Calendar work. The product has four required stages: Setup, Run, Achievement, Calendar. Both routine and non-routine task types participate in every relevant stage.

### Product rules (locked)
- **Routine:** configure a persistent template once; project it automatically onto every applicable operational day, including future days. Each date receives independent task progress. Routine edits affect open/future projections only; closed-day snapshots stay immutable.
- **Non-routine:** one-off dated tasks or explicitly recurring rules (selected weekdays/intervals/supported Hijri dates); show only on applicable dates. Never promote to daily routine implicitly.
- **Calendar:** select any date and show that date's routine projection + matching scheduled rules + date overrides, with source labels and historical progress. Calendar is not a Today/Tomorrow tab pair.
- **Achievement:** distinct Dhikr cards completed and total repetitions are separate measures; include Quran and prayer accountability, daily/weekly/monthly/yearly history and trends. Unrecorded prayer is neutral, not missed.
- Do not create a separate Tomorrow feature. Automatic future routine projection is a rule-engine behavior, not a Tomorrow workflow.
- Reuse existing V1 counters, prayer repository, Quran progress/reader and closure snapshots. Never introduce parallel counters or mutate closed history.

### Verified branch checkpoint
- PR #124 remains Draft/open, unmerged; branch `rebuild/clean-application-2026-12-11`; head `09e62d25dbcd2dd77eb300b10899f69ea63730bb` at review time.
- Implemented: V2 routine/scheduled/date-override domain + recurrence projection and operational-day boundaries; versioned rule store; V1 mapper for all 17 persisted task kinds; Quran date-progress staging store; read-only selected-date projection coordinator; read-only migration dry-run with per-date hashes and diagnostics.
- Exact-head CI for `09e62d25...` was queued/pending in the latest recorded issue comment; no pass is claimed.
- No V1 migration writes, live dashboard switch, APK, device acceptance, Release or merge is claimed.

### Next execution order (closed gates)
1. **V1 contract audit:** verify exact task JSON fields/keys, Quran progress serialization, closure snapshot semantics, prayer repository date keys and all V1 producers/consumers. No writes.
2. **Migration safety:** deterministic journal, source fingerprint recheck, per-date semantic parity (including grouped Dhikr/member completion, prayer subtask identity, Quran page progress), idempotent staging, readback, interruption recovery and rollback. Keep V1 authoritative until all gates pass.
3. **Live projection bridge:** integrate routine + scheduled + date overrides with selected-date dashboard behind a reversible read gate; materialize without duplicate IDs/counters; future routine projection must work beyond a single next-day special case.
4. **Setup workspaces:** Adhkar/Quran/Prayer × Routine/Non-routine editors, reuse global personal Dhikr library and existing Quran/prayer sources.
5. **Run workspace:** selected-date task execution and correct deep-link/Back restoration; preserve current counters and progress.
6. **Achievement workspace:** dual Adhkar units, Quran and prayer detail, historical periods and immutable snapshots.
7. **Calendar workspace:** complete selected-date calendar, recurrence/exception editing and Hijri/Gregorian context, reusing any already completed calendar/update components.
8. **Verification:** domain/storage/instrumentation/UI/navigation/RTL/accessibility/performance tests; exact-head CI; device acceptance only when authorized.

### Current gate
- The branch has foundations and migration diagnostics, not a complete Daily Plan. The next code batch is V1 source-contract/parity work; do not switch live reads or write migrated user data before the migration gates above pass.


## 2026-12-15 — Live achievement bridge visibility
- Decision: `aggregateCurrent` is `internal`, not public, because it accepts internal application task/progress types. Do not widen those types solely to expose this bridge.
- Rationale: preserve the app-internal boundary and avoid leaking implementation-specific models into a public API.


## 2026-12-15 — Android test import hygiene
- Keep one import per type in `DailyPlanAchievementRepositoryTest`; the CI #3052 failure was caused by duplicated imports, not by widening production APIs.


## 2026-12-15 — Grouped Dhikr achievement units
- Grouped Dhikr tasks are expanded into unique canonical member PlanItems for closure axis scoring.
- Each member uses its date-scoped count and own repetition target. The task-level target is not reused as a repetition target for every member; missing grouped-member targets default to 1.
- Task progress snapshots remain card-count based, while axis achievement totals represent actual repetition units. This removes the synthetic 1000 denominator.



## 2026-12-15 — Date-scoped ledger and grouped closure validation

- MainActivity Daily Plan Dhikr sessions must read and persist through the operational-date ledger; ordinary global counters are not a substitute for daily history.
- Current live achievement is valid only for the current operational date. If a closure exists, it is authoritative and no live summary is supplied for that date.
- Grouped axis scoring counts each canonical Dhikr ID once across the plan, uses the member's own target, defaults a missing grouped-member target to 1, and clamps scored completion to that target. The frozen raw count remains available in the progress snapshot.
- Regression tests explicitly cover missing targets, over-target counts and overlap between morning/evening groups.


## 2026-12-15 — Month calendar evidence contract
- The month calendar domain must receive the operational date from the configured operational-day resolver; it must not derive it from the device civil date.
- Today's completion markers may come only from the current operational date-scoped ledgers.
- Historical completion/achievement markers may come only from immutable closure snapshots. If a historical snapshot is missing, the date is marked unavailable; never recalculate history from current mutable rules or today's counters.
- Future dates may show projected plan items but cannot expose completion counts or achievement scores.
- Hijri labels use Java's Hijrah chronology with a bounded -2..+2 day display adjustment. This is a calendar conversion, not a moon-sighting/religious ruling or a substitute for a verified local calendar provider.


## 2026-12-15 — Calendar adapter source ownership
- The calendar adapter must not read V2 rule storage or inert migration staging while V1 remains authoritative.
- Historical days resolve from immutable closure snapshots only; a missing snapshot is explicitly unavailable.
- Operational today is supplied by a live provider backed by V1/current date-scoped ledgers. The adapter validates that the provider labels the result TODAY_LIVE.
- Future planned counts are supplied by an explicit V1 schedule provider; they never include completion or achievement values.
- The UI must not be wired until concrete V1 providers and their source-boundary tests pass.


## 2026-12-15 — Calendar source-boundary regression gate
- A corrupt historical closure is not equivalent to a missing closure: corrupt data must fail closed and remain byte-for-byte preserved.
- Historical, current-day, and future providers must be invoked only for their respective date ranges. The calendar adapter must not fall back across source boundaries.


## 2026-12-15 — Concrete V1 calendar provider behavior
- Live operational-today facts must be read from V1 stores scoped to the supplied operational date: plan tasks, daily Dhikr ledger, Quran page ledger, and prayer-accountability day.
- The live calendar provider reuses `DailyPlanClosureCoordinator.createSnapshot` as a pure calculation bridge to preserve V1 recorded/total-item and achievement semantics; it must not write a closure or advance any cursor.
- Future projection may combine persisted V1 plan tasks and generated default adhkar. It must not read any future completion/progress ledger.
- The legacy Quran recurrence source is only valid through tomorrow. Do not fabricate recurrence for later dates until a separate recurrence model is implemented.


## 2026-12-15 — Calendar dashboard integration and planned-item counting
- The month calendar is embedded in the Daily Plan dashboard. Month navigation is read-only; choosing a date hands off to the existing selected-date dashboard, preserving its task editing/progress flows.
- Today's calendar facts merge active in-memory Dhikr session counts over persisted daily-ledger values only when the session date equals operational today.
- Future planned count is the number of unique Dhikr members across planned groups plus each non-Dhikr task. Do not add implicit prayer items unless a future-date source explicitly supplies them.
- Calendar cells must distinguish historical closed, historical unavailable, today's live, and future planned-only states. Future dates never expose completion or achievement.

## 2026-12-15 — Quran reader experience and share/export contract
- The Quran reader opens in immersive reading mode by default; Azkar bottom navigation must not cover or consume the Mushaf reading canvas.
- The reader's default visual state prioritizes the page. Dense controls, notices, and app navigation are hidden or revealed on demand.
- Horizontal page turning must work in both directions with RTL-aware ordering, with accessible previous/next and direct page jump retained.
- Difficult-word meaning highlighting and Tajweed coloring are separate systems with independent controls and verified data provenance.
- Ayah sharing/export is a first-class feature: single or multiple ayahs, customizable Story 9:16 and square/feed templates, preview, save, share and copy. Preserve exact Quran text and attribution; never silently clip or modify it.
- Existing single-ayah Story rendering is not equivalent to complete multi-ayah export/editor support. Feature status must reflect tested paths only.
- The Madar app is the primary interaction reference; do not copy proprietary assets or code. Azkar retains its own design system and uses only assets/content with verified rights.


## 2026-12-15 — دمج الإطار الزخرفي في قارئ المصحف

- أُضيف `QuranOrnamentalFrame.kt` كطبقة Compose مستقلة ترسم الإطار والزخارف هندسيًا، دون تعديل صورة صفحة المصحف أو نصها.
- دُمجت الطبقة حول صفحات المدينة المثبتة مع إزاحة مساحة الصفحة للداخل لحماية النص من التغطية.
- أُضيفت أربعة طرز (أندلسي، عثماني، مملوكي، مشربية) وخمس لوحات ألوان (زمردي/ذهبي، ذهبي، فيروزي، أزرق ملكي، عنابي).
- أُضيف التحكم في إظهار الإطار، والسُمك، وكثافة الزخارف، مع معاينة مؤقتة وتطبيق/إلغاء وحفظ محلي للإعدادات.
- ملفات التنفيذ: `androidApp/src/main/java/ai/bfb/azkar/QuranOrnamentalFrame.kt` و`QuranReaderScreen.kt`.
- commit التنفيذ: `046b2c81dfbc24bbc7e11030de0f0a6afd8c4602`.
- الحالة: الدمج البرمجي الأولي تم؛ التحقق الدقيق على CI وفحص العرض على الجهاز لم يكتمل بعد. لا APK ولا دمج PR ولا تغيير لـ`main` في هذه الدفعة.


## 2026-12-15 — استكمال زخارف أرقام الآيات والتحكم في الشفافية

- أُضيفت ميدالية زخرفية لرقم الآية في عرض بطاقات الآيات النصي، باستخدام نفس طراز الإطار ولوحة ألوانه وشفافيته.
- أُضيف تحكم الشفافية من 20% إلى 100% وحفظه محليًا مع بقية إعدادات الإطار.
- أرقام الآيات داخل صفحات مصحف المدينة المصوّرة تظل جزءًا من الصفحة الأصلية المعتمدة؛ لم نغطّها أو نعدّلها أو نولّد بديلًا لها.
- فحوص المصدر البنيوية أكدت وجود ربط الإطار، إعدادات الحفظ، معاينة التطبيق/الإلغاء، وميدالية الآية. لم يتوفر تشغيل CI أو بناء Android في هذه الجلسة؛ قبول العرض على الجهاز ما زال مطلوبًا.
- آخر كود قارئ: `5f2f66518aac8fdb3aac6925687b1911f0782194`؛ ملف الرسم: `18a2be6455b3758d6ab70146328be948523bf2c2`.
- لا APK، لا دمج PR، ولا تعديل لـ`main`.


## 2026-12-15 — إغلاق دفعة إصلاحات واجهة قارئ المصحف

- الوضع الافتراضي عند فتح القارئ أصبح وضع القراءة المركّزة، وتُرسل حالة immersive إلى التطبيق لإخفاء شريط التنقل السفلي الخاص بالتطبيق أثناء القراءة.
- اختُصر الرأس إلى شريط أدوات صغير يعرض رقم الصفحة، مع السابق/التالي وقائمة أدوات. يمكن إخفاء الشريط وإظهاره بالنقر على المساحة الفارغة في صفحة المصحف.
- مساحة صفحة المصحف أصبحت تأخذ المساحة المتبقية من الشاشة؛ أزيل الحشو السفلي القديم 112dp الذي كان يترك فراغًا كبيرًا ويحجز مساحة شريط التنقل رغم إخفائه.
- تقليب الصفحات موصول بواجهة QVP الأصلية عبر `onSwipe`. توثيق QVP 0.11.0 يحدد الإشارة +1 للصفحة التالية في ترتيب المصحف و-1 للسابقة؛ المحرك يحدد اتجاه السحب الفيزيائي بنفسه. أضيفت أيضًا أزرار السابق/التالي كبديل.
- أضيفت واجهة مظهر القراءة للتحكم في حجم الخط وتباعد السطور وحفظهما محليًا. هذه الخيارات تخص عرض الآيات النصي ولوحة الدراسة؛ صفحة المدينة المصوّرة تحتفظ بخطها وأبعادها الأصلية.
- ألوان الكلمات الصعبة أصبحت قابلة للفتح حتى قبل تثبيت حزمة المعاني، مع توضيح أن التمييز الفعلي يحتاج حزمة موثقة. التفسير والتلاوة يعرضان حالة عدم التثبيت صراحة ولا يعرضان محتوى مختلقًا.
- رُبطت زخارف الإطار وميداليات أرقام الآيات بلون الإطار وشفافيته.
- فحوص المصدر البنيوية لهذه الدفعة: موجودة (callbacks السحب/النقر، أزرار الصفحة، إخفاء الشريط، تفضيلات الخط، وقائمة الأدوات). فحص CI على أحدث رأس بعد الدفعة لم يُحسم بعد.
- ما زال مطلوبًا قبل إغلاق العيوب بالكامل: توفير حزمة معاني كلمات عربية موثقة ومرخصة، حزم تفسير وتلاوة ذات حقوق توزيع مثبتة، ثم اختبار فعلي على الهاتف والتابلت للتحقق من المساحات والسحب في الاتجاهين.
- لا APK في هذه الدفعة، ولا دمج PR، ولا تعديل لـ`main`.

## 2026-12-18 — قرار دمج مركز إدارة الأذكار في V2

- لا يُدمج فرع مركز الإدارة القديم بالكامل؛ لأنه مبني على قاعدة أقدم ومختلفة عن إعادة بناء V2. تُنقل القدرات المطلوبة فقط إلى فرع V2 النشط.
- ترتيب المجموعات والفرعيات يُحفظ كحقل اختياري groupOrder داخل مراجعة حزمة المحتوى schema v1؛ غيابه في الحزم القديمة يعني ترتيب المصدر، ولا يُحوّل إلى تقدم أو تخصيص شخصي.
- النقل بين المجموعات ينقل معرّف الموضع الأصلي ليظل التقدم والمفضلة والملاحظات مرتبطة به. النسخ ينشئ معرّف موضع جديدًا ويحفظ العدد الفعلي من مصدره المحدد كاستثناء مستقل.
- النص المرجعي V11 يظل ثابتًا؛ تعديلات وقت القول الشخصية تُحفظ محليًا خارج الحزمة المرجعية. قواعد الأعداد الاجتهادية ومخصصات المواضع تبقى منفصلة عن العدد الأصلي.
- لا يُعلن الدمج مكتملًا قبل نجاح فحوص الرأس الدقيق ومراجعة تفاعلات المصفوفة؛ لا يتطلب هذا التغيير APK أو تغيير التوقيع أو رقم الإصدار.


## 2026-12-20 — Build 13 Mushaf focus and ornamental-frame acceptance

- The next Build 13 APK is expected to include the approved Mushaf visual design and the Quran interaction fixes as one closed release scope.
- Focus mode is landscape/full-screen. Header and footer are compact; Surah/Juz metadata and page number remain visible but must not dominate the viewport.
- The user-selected ornamental frame is visible in focus mode immediately after selection. The frame encloses the page and page-number medallion/area as one composition; it is not satisfied by a geometric background behind a plain white page.
- Pinch zoom scales the page and frame together and reveals ornamental detail without clipping or covering Quran text.
- Frame appearance controls must change the rendered frame and persist. Glyph coloring applies to the actual word text, while selected ayahs use a separate clear selection treatment.
- Selection/share/copy/download flows and Daily Plan persistence are release gates.
- These are acceptance criteria, not a claim of completion. Require exact-head CI plus emulator and physical-device evidence before declaring Build 13 ready.
