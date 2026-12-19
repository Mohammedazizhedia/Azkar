# Azkar — File-by-File Reconstruction Ledger

This ledger is append-only during the reconstruction. Never overwrite a completed task record; add a superseding record with the reason and exact source SHA.

## Status vocabulary

- `planned`: both source-review passes complete; implementation not started.
- `in_progress`: implementation started against the approved source baseline.
- `code_complete`: code and local tests prepared; exact-head CI not yet verified.
- `ci_verified`: exact-head CI passed; runtime/device acceptance may remain.
- `device_verified`: relevant target-device checks completed and evidenced.
- `accepted`: all task-specific gates passed and source register updated.
- `blocked`: conflict, regression, missing evidence or unresolved product decision.

## Task record template

Copy this section for each file or tightly coupled file set.

### [TASK-ID] — [Feature / responsibility]

- Status:
- Date:
- Target file(s):
- Responsibility and public contract:
- Pass A — current `main` SHA and source path:
- Pass A — callers, state owners, persistence and tests:
- Pass B — archive / branch / PR source SHAs:
- Per-file comparison and behavior deltas:
- Decision: adopt / retain / superseded / unresolved:
- Dependencies and allowed touch-set:
- User-data and migration impact:
- Performance, memory and battery impact:
- Tests and regression cases:
- Exact-head CI run / result:
- Manual or device acceptance:
- Risks / blockers:
- Follow-up documentation updated:
- Supersedes / superseded by:

---

## Initial queue

### REBUILD-001 — Dhikr identity, placements, counters and group hierarchy

- Status: blocked pending completion of Pass B and resolution of the identified data-integrity gaps; no application code has been changed.
- Risk class: critical — user progress and custom organization can be lost if identity or persistence changes incorrectly.
- Pass A — integrated main:
  - Baseline: `main` SHA `189c471dcf6932bc8c57a896dddc6657093b8651`.
  - `domain/groups/CustomDhikrGroup.kt` blob `6157b3f5f72c714a775d2b22898604e094e198ea`: custom groups require at least one Dhikr ID; there is no parent/subgroup relationship in this model.
  - `data/groups/SharedPreferencesCustomDhikrGroupRepository.kt` blob `d0eead2158fbd06053c78e41d1cc44eac20767a6`: persists group name, Dhikr IDs, timestamps, description and color in one JSON preference; no independently persisted empty group definitions or parent hierarchy.
  - `data/user/SharedPreferencesDhikrPersonalizationRepository.kt` blob `e7ebf7717c2b2c3f579124ee18e6bc1fbcc3466d`: personal edits/order are keyed by Dhikr/category; comparator calls `items.indexOf` and can degrade toward O(n²).
- Pass A — latest source integration candidate:
  - PR #122 head `482ccab0eae376978a325f9b3904907f127f6571`; full changed-file list reviewed (64 files).
  - `domain/content/DhikrPlacementOperations.kt` blob `ed62486a98279ca22865c2cdc5818c29f91da0d8`: domain `move` preserves placement ID; domain `copy` creates a caller-supplied new ID. Tests cover those helper semantics, but not the full repository/UI transaction.
  - `data/user/SharedPreferencesDhikrPersonalizationRepository.kt` blob `5c4bcea57736982129052d7eedc246de56463061`: fixes the O(n²) ordering comparator using stable indexed sorting (O(n log n)) and persists `timingNoteAr`; this is a candidate improvement to retain after CI and regression review.
  - `domain/content/ContentModels.kt` blob `758d5ce13a3f42b8b34f56d77cba92596c617836`: `ContentPackage.groupOrder` stores ordered keys, but there is no independent durable group-definition collection with parent metadata.
  - Candidate `MainActivity.kt` blob `d37b3210ea436fa5878f37707f8031005b98fc2d` contains drag-and-drop for adhkar and group headers in the encyclopedia membership matrix. It creates new placement IDs when adding a membership and saves an effective-count snapshot. Its text says removing the source membership represents a move, but the save path rebuilds the destination placement with a new ID rather than invoking the identity-preserving domain `move` helper. This remains a P0 risk until counter/progress identity is proven at repository/UI level.
  - The matrix's `additionalMatrixGroups` and title overrides are Compose state; `groupOrder` persists keys, but empty group/subgroup definitions and their parent relationship are not independently persisted. A group without placements can disappear after reload.
- Pass B — retained feature branch:
  - `feature/dhikr-encyclopedia-management-2026-12-10` head `cd119efd9bc224a2a2a3030e2e206ddc8897974a`; it is an ancestor of PR #122 (PR #122 is 73 commits ahead of it).
  - Its roadmap `docs/DHIKR_ENCYCLOPEDIA_MANAGEMENT_ROADMAP_2026-12-10.md` blob `1c7b3f7f8c2f65806a53eea4bf0139e0f90e83a5` contains explicit user decisions: move preserves the effective count; copy creates a separate placement and starts from the source placement's effective count; new placement from the combined library starts at the original count; edits to one placement do not affect another. Therefore the earlier concern that copy should automatically reset to a default count is **not** a valid blocker; follow this recorded user-approved snapshot rule.
  - The same roadmap records that multi-membership, local numbering, independent ordering, drag-and-drop group/subgroup ordering, and group/subgroup parent constraints were implemented in the candidate matrix, but persistence/round-trip and exact-head CI were still acceptance gates. Treat roadmap checkboxes as claims to verify against code and tests, not as proof by themselves.
  - Older branch `feature/adhkar-experience-redesign-2026-12-08-clean` is divergent from current main (14 commits ahead, 261 behind; merge base `01b0109b4408d4e0554d5d4dc1b91252fb7eb9f9`). It contains earlier visibility-history and ordering tests, but is not the current source for encyclopedia management.
- Confirmed decisions:
  - Copy count snapshot: use the source placement's current effective count as an independent override on the new placement, per the 2026-12-10 roadmap.
  - Move must preserve the placement ID and all attached progress/overrides.
  - Canonical Dhikr record and placement identity remain separate; multiple placements must not duplicate canonical text/source.
- Remaining P0 gaps:
  1. Wire the identity-preserving move operation through repository and UI; prove progress, effective count, notes/favorites or other placement-owned state survive.
  2. Persist group and subgroup definitions independently of placements, including stable ID, parent ID, title, order and empty groups.
  3. Separate source provenance from editorial verification; imported source status must not automatically grant human-reviewed `VERIFIED`.
  4. Add repository/UI round-trip tests for move, copy, reorder, empty group persistence, per-placement counts and rollback on failed writes.
  5. Finish Pass B across all relevant historical branches and archived snapshots before implementation.
- CI boundary: PR #122 exact-head run `48786019437` failed Kotlin compilation; its earlier passing runs do not validate the current head. PR #121's then-current head passed run `48800507434`, but that run predates the newly added blueprint/ledger commits; latest documentation-head run `48804333309` was pending at the last check.
- Required comparisons still to complete: PR #103–109 source/test ancestry; PR #97 persistence tests; every active branch touching placement identity, group hierarchy, order or count overrides; archive snapshots and the original V11/Excel import path.
- Do not proceed to implementation until the remaining double revision and acceptance contract are complete.


## Pass B extension — historical branches, importers and V11 provenance (2026-12-11)

### Branch ancestry correction

- The branch `refactor/dhikr-order-scope-utility-2026-12-11` is **not newer than PR #122**. Its current head `804f9d9785363888a6cf92f95343493a3f1bf2fd` is an ancestor of PR #122 head `482ccab0eae376978a325f9b3904907f127f6571`; comparison shows PR #122 is 31 commits ahead of that branch.
- The branch `refactor/content-import-utilities-2026-12-11` is likewise an ancestor of PR #122; PR #122 is 35 commits ahead. Its helpers are already present in the candidate integration.
- The encyclopedia management branch `feature/dhikr-encyclopedia-management-2026-12-10` is an ancestor of PR #122; PR #122 is 73 commits ahead. These branches are source ancestry, not separate newer implementations.
- Therefore the #122 candidate is the most advanced integration of those three branches by ancestry, but it still requires its own review and must not override later fixes already present on current main or unique historical fix branches.

### Historical evidence retained

- `feature/adhkar-experience-redesign-2026-12-08-clean` head `e1674eae0c5d6b723b435a09faf05ff3a73ad366` is highly divergent (14 commits ahead / 261 behind main). It contains `DhikrVisibilityHistory`, a SharedPreferences history repository, UI dialog and tests. Preserve these as historical feature evidence; do not transplant without comparing current completion/hide/undo behavior.
- `feature/adhkar-experience-redesign-2026-12-08` is far more divergent (242 ahead / 404 behind main) and contains overlapping older UI/settings work. It is not a safe integration base.
- Daily Plan historical branches remain divergent. The mainline session branch `feature/daily-plan-dhikr-session-mainline-2026-12-09` is 12 commits ahead / 31 behind main; older daily-plan branches are substantially further behind. Their undo/session visibility and scheduler tests are evidence for the later Daily Plan audit, not candidates to merge wholesale.
- Import-specific historical fixes are also divergent and must be compared per file: `fix/import-contracts-and-arabic-counts-20261207`, `fix/importer-matrix-regression-20261207`, `fix/importer-matrix-regression-v2-20261207`, `fix/matrix-import-projection-audit-2026-12-09`, `fix/xlsx-import-fail-closed-2026-12-08`, and `fix/apk-importer-tests-2026-12-07`.
- `docs/v11-adhkar-verification-ledger-main-2026-12-09` adds the 255 KB audit ledger (blob `da491c25287fc173b1d05bf0b02c46a7b54a15e6`). The same file is present in the #122 integration candidate. It explicitly marks the 291 raw records / 288 retained records inventory as DRAFT / NOT RELIGIOUSLY VERIFIED and says source `reliability` claims such as «موثوق» are not hadith grading.

### Importer comparison — main vs #122 candidate

- Main JSON importer blob: `3d797c14f9730816fb2286db9d1e909329d7e86d`; #122 candidate blob: `bc99b267b528cfebb49ed23062a26fa3e7aa5090`. The candidate extends accepted optional fields and includes explicit-Ijtihadi-count parsing plus additional matrix-projection tests. Main importer tests: 404 lines; candidate tests: 444 lines. Retain candidate additions after regression review.
- Both main and candidate JSON importers map source strings `"verified"`, `"موثوق"`, and `"موثّق"` directly to `EditorialStatus.VERIFIED`. This conflicts with the V11 audit ledger's explicit rule that these are unverified source assertions. Both paths can also use that status to permit repetition counts. This is a P0 content-integrity defect, not merely a UI label issue.
- Main XLSX importer blob: `40d0daf2c17e37e0c8f8365662089c70ac3aeb85`; #122 candidate blob: `187f2a422637b34b9704e79198001124363af790`. Both contain bounded ZIP/XML parsing, formula rejection, and secure XML parser configuration. Main also contains the later strict missing-header failure path and additional bounded worksheet parsing safeguards; the historical branch `fix/xlsx-import-fail-closed-2026-12-08` has the same importer blob as main, confirming that hardening is already integrated in main. Do not replace main's importer with an older candidate copy.
- Main XLSX importer also maps source labels `"موثوق"` / `"verified"` to `EditorialStatus.VERIFIED`, and its reviewed repetition logic activates parsed counts for that status. It shares the same P0 provenance/editorial conflation.
- Main XLSX tests: 18,252 chars; candidate tests: 19,182 chars. Candidate adds matrix/explicit-count coverage; preserve useful tests while retaining current-main fail-closed and parser hardening.
- The V11 audit ledger reports all source custom_count fields blank. Therefore no imported personalized custom-count values should be invented from V11; the importer must retain source defaults, explicit ijtihadi count wording, and unresolved values separately.

### Revised acceptance criteria for REBUILD-001

1. Placement identity and user-owned state are keyed by stable placement ID. A Move must call the identity-preserving operation in the persisted write path; tests must cover repository reload, count override, progress and other placement-owned state.
2. Copy must create a distinct placement ID and independently snapshot the source placement's current effective count. Add an explicit assertion for the copied `repetition.defaultCount` / effective-count override, not only its ijtihadi count.
3. A group/subgroup definition must persist independently of placements: stable ID, parent ID, title, order, type and empty-state. The current `ContentPackage.groupOrder` is only a list of keys; it is not a group-definition model. The current custom-group model requires non-empty `dhikrIds`, so it cannot represent a durable empty group.
4. Source provenance (original source label/text, locator, source file and batch) must be distinct from editorial review status. Imported «موثوق» must remain a source claim and must never automatically become human-reviewed `VERIFIED`.
5. Repetition defaults and ijtihadi/custom count claims must remain separately represented; pending/unverified claims cannot silently activate as authoritative fixed counts.
6. Save across staged content and count-rule storage must be atomic or recoverable. The current matrix path writes copied-placement count overrides before revising the content package and attempts cleanup on failure; crash/restart behavior and orphaned override recovery need tests.
7. Keep current-main XLSX parser hardening and add candidate matrix projection/explicit count tests. Do not port importer files as a bundle.

### Pass B status

- Dhikr identity/group and importer ancestry branches have been inventoried and key source files compared.
- Full review of all archive snapshots, PR discussion threads, every active branch touching user progress, and repository/UI persistence call paths is **not complete**.
- REBUILD-001 remains blocked. No application source code has been changed.


### Persistence and test review — REBUILD-001

- `ContentPackage` schema v1 stores canonical `dhikr`, placements and `groupOrder: List<String>`. Codec round-trips only that key list; there is no first-class collection of group definitions, parent-child definitions or empty groups.
- `LocalContentPackageStore.reviseStagedPlacements` creates an immutable next draft revision and uses `AtomicFile` for each package file. It validates unique placement IDs and canonical references, but does not validate or persist a complete group-definition tree.
- `SharedPreferencesIjtihadiCountRulesRepository` stores placement count overrides separately from the AtomicFile content package. `initializeCopiedPlacementOverride` correctly snapshots a positive source effective count under a new placement ID. However, the matrix UI writes these overrides before the package revision and attempts rollback only when an exception is caught. Process death between writes is not covered by an atomic transaction; add crash/recovery and orphan cleanup tests.
- `DhikrPlacementOperationsTest` tests domain-level Move identity and Copy ID independence, but does not test repository/UI persistence. Copy test does not explicitly assert that copied `repetition.defaultCount` equals the source effective count; add that assertion and verify independent subsequent edits.
- `LocalContentPackageStoreTest` covers immutable revisions, matrix membership edits, corrupt-store preservation, approval, rollback and source refresh. It does not prove group-definition persistence, empty subgroup round-trip, Move identity with count overrides, or atomicity across content and count override stores.
- `CustomDhikrGroup` requires `dhikrIds.isNotEmpty()`; this user-created custom-group model cannot represent an empty group. Keep this distinct from the encyclopedia section/subgroup hierarchy, but both require explicit persistence contracts if empty containers are a supported product behavior.
- PR #92's patch removes only private legacy XLSX helpers (`firstWorksheetPath`, `parseWorksheet`, and `csvEscape`) from the importer; it does not remove the active multi-sheet reader. This looks like a narrow cleanup candidate, but verify no indirect/reflection references and exact-head tests before accepting. Do not delete other XLSX code based on this PR.


## REBUILD-002 — File import pipeline (initial source audit)

- Status: blocked on end-to-end reproduction with the user's actual file; code-level source review is underway.
- Main and #122 use the same `ContentImportFormat.kt` blob `a1300b8958d28f0683ff4b9dc4ab673aad846ecf`. It detects XLSX from ZIP signature, legacy XLS from OLE signature, JSON from extension/MIME/content prefix, and CSV from extension/MIME or a comma-bearing first line. It intentionally does not guess semicolon-delimited text as CSV.
- Main and #122 use the same `StrictUtf8.kt` blob `d2607148c1e09dfa4c78b7546bcf01f4f987ed3b`; malformed UTF-8 is rejected rather than silently replacing bytes and corrupting Arabic.
- Main and #122 use the same CSV importer blob `7f8bc32f2fdb3b120f2ac2719ff81d6330a200bc`, with strict quoted-field parsing, Arabic-Indic count parsing, preservation of source text and row-level validation. Its tests cover escaped quotes, exact whitespace/diacritics, multiline quoted text and malformed quoting.
- Main and #122 use the same ContentImportFormatTest and StrictUtf8Test blobs. Tests cover generic MIME/document names, ZIP signature detection, JSON/CSV sniffing, legacy XLS rejection, malformed UTF-8 and BOM handling.
- Main Activity's SAF flow runs file reads and parsing on Dispatchers.IO, uses a 10 MiB bounded stream read, queries display name/MIME, detects format, and stages JSON/XLSX/CSV as a draft. The document picker accepts JSON, CSV, XLSX, octet-stream and wildcard MIME.
- Historical `fix/adhkar-file-import` is older than current main in the importer path: its CSV importer is 132 lines and its tests 81 lines, while main has a stricter 181-line parser and 146-line tests. Its Activity path predates current format detection and strict UTF-8 handling. Do not transplant this branch over main.
- Limitation: current tests validate parser utilities, not a complete Android SAF/provider-to-staging round trip on the target tablet. The user's reported file-import failure has not been reproduced because the failing file and exact error are not yet available. Do not claim the import problem is fixed.
- Required next checks: identify the actual input format/extension/encoding and provider MIME from a sample; add a regression fixture; test the full picker/read/detect/parse/stage path, including a generic MIME provider; preserve all imported records and source wording; test failure messages and ensure the previous staged/current package is unchanged on failure.

### REBUILD-002 file scope

1. `androidApp/src/main/java/ai/bfb/azkar/MainActivity.kt` — SAF picker and orchestration; extract orchestration only after a contract is tested.
2. `androidApp/src/main/java/ai/bfb/azkar/domain/content/ContentImportFormat.kt` — format detection.
3. `androidApp/src/main/java/ai/bfb/azkar/domain/content/StrictUtf8.kt` — strict text decoding.
4. `androidApp/src/main/java/ai/bfb/azkar/data/content/ContentImportUtilities.kt` — bounded stream read and stable import batch ID.
5. `androidApp/src/main/java/ai/bfb/azkar/domain/content/AdhkarCsvImporter.kt` — CSV parsing.
6. `androidApp/src/main/java/ai/bfb/azkar/domain/content/AdhkarXlsxImporter.kt` — bounded XLSX parser and XML hardening.
7. `androidApp/src/main/java/ai/bfb/azkar/domain/content/AzkarEncyclopediaJsonImporter.kt` — source JSON/V11 conversion and provenance policy.
8. Related parser tests and staged package store tests.


### Existing reversible visibility feature — do not duplicate

- `DhikrVisibilityHistory.kt` blob `c7c9847816ce645a270bcffeb3f92c95b810437d`, `SharedPreferencesDhikrVisibilityHistoryRepository.kt` blob `3886862db0a1a13c1af25788679a4bb2d165a3e2`, and `DhikrVisibilityHistoryDialog.kt` are already present on current main. The domain and repository blobs match the older `feature/adhkar-experience-redesign-2026-12-08-clean` branch; current main's domain tests are newer than that branch's tests. The #122 candidate also contains these existing files.
- The visibility feature already models reversible HIDE/RESTORE/SHOW_ALL operations and stores previous visibility channels for undo. Do not recreate it from the old branch. Later UX/lifecycle work must extend the integrated feature with regression coverage, not replace it.


### Placement identity impact across user-owned data

- `SharedPreferencesCounterProgressRepository` keys counter progress by `placementId` (`progress_<placementId>`).
- `SharedPreferencesFavoritesRepository` stores favorite placement IDs; `SharedPreferencesNotesRepository` keys notes by placement ID.
- `SharedPreferencesDhikrPersonalizationRepository` keys text/title/virtue/source edits by `Dhikr.id`; the display mapper assigns the placement ID as `Dhikr.id`.
- `SharedPreferencesIjtihadiCountRulesRepository` keys copied-count overrides by placement ID. The reversible visibility history also records placement IDs.
- Therefore the UI matrix Move path's new placement ID can orphan more than the counter: it can detach progress, favorite state, notes, personal edits, count overrides, ordering and visibility-history references. This is a data-loss-class P0, not merely a display/count mismatch.
- Move acceptance must prove that the same ID survives across all these repositories after save/reload. Copy must receive a distinct ID and not alias mutable user state; approved count snapshot is copied as an independent override. Copy behavior for notes/favorite/personal text should be explicit and independent (default empty/not-favorite unless a separately approved clone policy exists).


### Move/Copy intent and schema migration design gates

- The membership matrix is a multi-membership editor. A membership added while another remains is a Copy/additional placement; a membership removed from one group and added to another in the same save may represent a Move. Do not infer intent from a final membership set when multiple sources/destinations make the operation ambiguous. The UI/domain contract must express explicit Move versus Copy intent, or reject ambiguous transitions with a clear choice.
- For a Move: select the exact source placement ID, update its destination fields and position, preserve its ID, and leave all placement-keyed repositories untouched. For Copy: generate a new ID, snapshot effective count as a new override, and initialize other mutable placement-owned state independently according to an explicit clone policy.
- `ContentPackage` is schema v1 and the JSON validator/codec are strict. A first-class group-definition model and separate source-reliability claim require a versioned schema migration with v1 compatibility. Migration tests must cover existing staged, approved, active and rollback snapshots; do not silently rewrite the user's authoritative package.
- Existing `editorialStatus=VERIFIED` records cannot automatically be treated as independently reviewed unless durable review evidence exists. The migration design must distinguish known human-reviewed records from imported source assertions; where evidence is absent, keep the record pending review rather than manufacture a reviewer or review event.
- PR #97's Android regression tests for Dhikr personalization and visibility history are present in #122 (with a newer personalization test blob), along with Hijri calendar preference tests. They are not in current main. #122's exact-head Kotlin job currently fails before the candidate can be considered test-verified; test source presence is not test execution evidence.


## REBUILD-003 — Daily Plan, sessions and Hijri calendar (initial double revision)

- Status: in progress; first source comparison complete for core files, full archive/PR acceptance review remains open.
- Main baseline is `189c471dcf6932bc8c57a896dddc6657093b8651`. Current main already contains `DailyPlanEngine`, `DailyPlanClosureCoordinator`, `DailyPlanClosureStore`, `DailyPlanSpecialDateStore`, `IslamicCalendarDialog`, `IslamicCalendarEngine`, `IslamicCalendarPreferencesStore`, and the Daily Plan closure tests. The `integration/daily-plan-mainline-2026-12-10` branch has identical blobs for the checked coordinator, special-date store, calendar dialog, engine, scheduler, task-progress tests and MainActivity; it is not a newer source for those files.
- `DailyPlanDashboardScreen.kt` main blob is `7bda6f5c3d8aa396e80758e4f9f1c098a421c81f`; #122 candidate blob is `e3b08aae5435dd63d8a54c28ab350808b3f238db`. Candidate adds a precomputed `DailyPlanDhikrTaskIndexes` lookup (one grouping/index pass per task-list change) instead of filtering the entire task list for every row. This avoids the prior O(n²)-prone row rendering pattern. Candidate helper blob `93596720688ded8a09bb35e55eeca81a867658ab` and tests blob `c57fa8c74623cb9212a443f64f6f879611698eda` are present in #122. The standalone PR #101 exact-head CI run #48767801498 passed; candidate integration still needs exact-head CI and regression validation.
- The older `feature/daily-plan-session-visibility-2026-12-09` branch changes `onOpenPrayerAccountability` from `(String?) -> Unit` to `() -> Unit`, removing the ability to open accountability for the specific prayer associated with a task. Current main and #122 retain the richer prayer-name callback. Do not port the older callback change.
- `DhikrCompletionUndo.kt` and `DailyPlanClosureCoordinator.kt` blobs match main and the historical session-visibility branch. `DhikrSessionVisibilityTest.kt` also matches main. No need to recreate these existing capabilities.
- `feature/daily-plan-accountability-2026-12-09` contains earlier copies of the engine, Eid-date, closure and calendar features, but those core source blobs are already present in main. Retain only genuinely unique tests/specifications after file-level comparison; do not bulk-port the divergent branch.
- `integration/daily-plan-mainline-2026-12-10` is 10 commits ahead / 2 behind main, but checked core source files are byte-identical. The candidate #122 has 10 additional branch-only commits not in main and must be reviewed by file content, not ancestry/date alone.
- Required remaining review: exact Daily Plan task persistence and next-day rollover, date-zone/time-change behavior, reminder scheduling/permission recovery, prayer/Quran progress linking, historical closure immutability, Hijri special-date editing and offsets, Android test execution, process-death/reboot behavior, and user-data migration.
- Performance gate: keep the precomputed index approach if profiling/tests confirm it; ensure the cache is keyed by immutable task-list changes and does not retain stale lists or trigger repeated rebuilds. Do not add polling for plan progress; derive from persisted state and lifecycle-aware updates.


## REBUILD-004 — Prayer dashboard, calculation and refresh policy (initial double revision)

- Status: in progress; code-source comparison completed for the current optimization/refactor candidates; visual redesign implementation remains unstarted.
- Current main `PrayerDashboardScreen.kt` blob: `954ee836038fb099e78e49028c1278a7962370d9` (87,519 chars). #122 candidate blob: `f3565b02cf6d89d05a1f2238309782e246473ce6` (85,825 chars). Candidate separates `PrayerTimesResolver.kt` and `PrayerExpandableHeader.kt` and uses a refresh policy to reduce whole-dashboard invalidation while keeping countdown precision.
- #122 includes `PrayerTimesResolver.kt` blob `fdf670caf681b3d5e9aaeeccdeeb68eff1a2c5c0`, `PrayerExpandableHeader.kt` blob `4adbafaaeaa7de1f4b8b96b5ee39e8d16cb66c8a`, and `PrayerDashboardRefreshPolicyTest.kt` blob `dcca7b6daa4e8765224e4d1debf211b5751779b5`. These correspond to open PRs #110–112; their standalone exact-head CI runs were recorded successful in the prior workstream inventory. Candidate #122 still requires its own exact-head CI, which currently fails Kotlin compilation elsewhere.
- PR #99 isolates the one-second countdown clock inside the countdown card so the parent dashboard does not recompose every second. PR #110 formalizes the 15-second aligned parent refresh policy in a unit test. Keep this separation; do not replace it with a high-frequency whole-screen timer.
- `PrayerTimesResolver` is a pure adapter over existing calculated/manual preferences and does not mutate settings. Its failure paths for invalid/missing location/timezone/manual fields still require explicit UI error handling tests.
- `PrayerExpandableHeader` supports click and horizontal swipe, but its drag direction is hard-coded and must be checked against RTL gesture expectations; accessibility semantics, TalkBack expansion state and reduced-motion behavior also need acceptance tests.
- PR #102 (`docs/prayer-card-calendar-redesign-2026-12-11`) is design/spec documentation only. `feature/prayer-dashboard-redesign-phase1-2026-12-11` is still exactly at main SHA `189c471dcf6932bc8c57a896dddc6657093b8651`; it contains no implementation. Do not report the requested new prayer-card design as implemented.
- Remaining review: prayer calculation correctness and manual schedules, date/time-zone/DST boundaries, refresh/reschedule triggers, adhan/iqama and automation integration, screen adaptive layout, card density, settings and device acceptance. Preserve existing calculation and prayer automation behavior while redesigning presentation.
- Performance/battery gate: countdown updates should remain scoped to the countdown card; schedule calculation and alarms must run only when relevant inputs/date/timezone change; no whole-dashboard per-second recomposition, busy polling or duplicate alarm rescheduling.


## REBUILD-005 — Quran reader, offline packages and publishing (initial double revision)

- Status: in progress; core source comparison complete, full provenance/license/device acceptance review remains open.
- Current main already contains the Madinah page package installer (`QuranWsMadinahPagesInstaller.kt` blob `31a4a401e77dc64bb367dba6b1ee74d2e11c80c7`), download worker (`QuranWsMadinahPagesDownloadWorker.kt` blob `012e6db98f08db502d2fba681224dc9932584ec7`), page store, Hafs text source and page surface. These blobs are also present in #122. The historical installer/worker/engine branches are not a reason to rebuild these capabilities from scratch.
- `QuranOfflinePackage.kt` blob `8e9e8a81b4dd83647ed42a56c00f2548741681b7` is identical in main, #122 and the historical `fix/quran-metadata-integrity-2026-12-09` branch. Treat that metadata validation work as already integrated; retain its test evidence and do not reapply an older patch.
- Main `QuranReaderScreen.kt` blob `8a14ff731a46a132e39e159af4e1b3c193d752c0` performs package lifecycle work in the current UI path. #122 candidate blob `2ce4cc2d90ddabd0f02978126152e135bd30aa9a` includes the background-IO changes from PR #95: load, inspect page inventory, install and remove package work are moved to `Dispatchers.IO`, with loading/busy state surfaced to the UI. Standalone PR #95 exact-head run #48768120189 passed; #122 still requires its own exact-head CI and runtime regression validation.
- The #122 candidate's Quran download repository and reader include the already integrated Madinah package worker/store. Do not transplant old worker/installer branches over current main without per-file diff and test evidence.
- `fix/quran-package-load-bounded-read-2026-12-08` is behind current main; its bounded-read work is superseded by current code.
- `docs/quran/QURAN_METADATA_PROVENANCE_AUDIT.md`, `docs/quran/CONTENT_SOURCES_AND_LICENSES.md`, KFGQPC page-reference audit and V11 Quran text/virtues audit are important source-of-truth evidence. Preserve exact source attribution, page mapping and license notices; source text correctness and page-image alignment require independent verification.
- `work/quran-content-publishing-2026-12-08` adds catalog publishing workflow/scripts and signing-related documentation. This is release infrastructure, not reader runtime; review signing key custody, reproducibility and secret handling separately. `fix/rotate-quran-catalog-signing-key-2026-12-10` is not an automatic adoption: signing key changes require an explicit migration/rotation plan and must not break already-installed catalog verification.
- Remaining acceptance: offline read with network disabled; install/update/rollback of page and text packages; interrupted download recovery; package checksum/signature verification; low-storage handling; no partial install; page 1 and 604 integrity; text-to-page/surah/ayah mapping; reading position/bookmarks/notes preservation; accessibility/font scaling; process death and device storage behavior; license attribution.
- Performance/battery gate: large package IO, hashing, decompression and page inventory checks stay off Main; use bounded streaming and WorkManager constraints/backoff; avoid full package reload on every recomposition and avoid background polling. Verify cancellation and cleanup on lifecycle changes.


## REBUILD-006 — Bubbles and side curtain (initial double revision)

- Status: in progress; current implementation and historical branch comparisons completed for core bubble/curtain files; lifecycle/device acceptance remains open.
- Current main and #122 contain `DhikrFloatingBubbleOverlay.kt`, `ChainOfBubblesOverlay.kt`, `OutsideAppDhikrBubbleService.kt`, `BubbleDhikrSelector.kt`, `OutsideAppBubbleActivationPolicy.kt`, their preferences/repository and tests. These are already integrated capabilities; do not recreate them from older feature branches.
- Main `OutsideAppDhikrBubbleService.kt` blob `da915fbcc1198e8b2813a654d8d30d4d3aaf07d5` is identical in #122 and the bubble-consolidation branch. `BubbleDhikrSelector.kt` blob `a5da2908171f018ee3b4ac5706c20fdd52a591df` and its tests are likewise already integrated.
- `AdhkarExperiencePreferences.kt` and its SharedPreferences repository are identical between main and the old curtain reorder branch. The `fix/curtain-cards-icons-reorder-current-mainline-2026-12-10` MainActivity is an older divergent snapshot; do not replace the current MainActivity with it. The current preferences model/settings section already include the curtain controls and should be reviewed as a whole before adding anything.
- The older bubble palette/reading-speed branches differ in `ChainOfBubblesOverlay.kt`, but their visible unique additions are primarily shadow/gradient/palette lines. They do not establish a later functional source than the current bubble-consolidation implementation. Preserve their visual changes as comparison references; adopt only if they improve contrast, performance and user-approved controls without regressing current features.
- `DhikrFloatingBubbleOverlay.kt` differs between main and #122 only by an extra unused `Path` import in main; no behavioral difference was found in that file comparison. `AdhkarExperienceSettingsSection.kt` main/candidate difference is unused imports only.
- Existing bubble functionality includes in-app floating bubble, chain-of-bubbles, outside-app service and selector. Remaining acceptance includes permission revocation, service stop/restart, reboot, Android/OEM background restrictions, overlay gesture conflicts with scrolling/dragging, accessibility, text speed/hold semantics, palette contrast, opacity and battery impact.
- Curtain acceptance remains: user-controlled show/hide curtain and hamburger entry point, list/grid presentation, stable card order and icons, RTL gesture opening, TalkBack semantics, and no conflict with the main app's navigation/back handling. Do not assume a preference field is wired to all runtime entry points without testing.
- Performance/battery gate: no polling loops for bubble content; schedule or event-drive updates; stop outside-app service and observers when disabled or permission is revoked; avoid continuous expensive blur/shadow/animation; ensure gestures do not keep a service alive unnecessarily.


## REBUILD-007 — Widget Studio and Glance widgets (initial source audit)

- Status: in progress; main-source inspection complete, widget lifecycle/device acceptance and import/export design remain open. No widget-specific active branch was found by branch-name inventory; current main is the primary source.
- Current implementation is more advanced than the stale `docs/WIDGET_STUDIO_SPEC.md` status paragraph suggests. `AzkarWidget.kt` uses Jetpack Glance, `AzkarWidgetReceiver` registers it, and `WidgetStudioScreen.kt` provides per-instance configuration, template selection, prayer settings, content selection and preview. The spec still claims only a static foundation and that all actions/configuration/Studio are pending; it must be reconciled with the actual code.
- App-linked counter actions already exist: increment/decrement use the shared `SharedPreferencesCounterProgressRepository`, respect target/nonnegative rules, record activity and refresh all widget instances. Open-app/action callbacks are present. However, read-modify-write is not serialized across rapid concurrent widget taps; add concurrency/race tests before calling this safe under repeated taps.
- Independent widget text library exists and is separate from canonical dhikr/counters/favorites/notes. It supports add/edit/pin/reorder/delete, exact body preservation and source/reference. It is capped at 500 items (`WidgetContentItem.MAX_LIBRARY_ITEMS`), not unlimited.
- The bundled template catalog is fixed at 24 templates (`WidgetTemplateCatalog` requires at least 24). It is a static asset catalog, not a user-created unlimited template repository. Widget Studio exposes fixed layout/theme/element/background choices; per-instance config is persisted separately by appWidgetId.
- Current background controls are SOLID/GLASS/TRANSPARENT plus opacity and theme palettes. `DashboardWidgetConfig` has no image URI/path field; despite the JSON schema mentioning image backgrounds, image selection/storage/rendering is not wired into the app model. No template/content import/export workflow was found in WidgetStudioScreen. Arbitrary custom actions are also not represented by the fixed `DashboardWidgetElement` model; current actions are a limited set of explicit callbacks.
- `WidgetRefreshWorker` uses a 15-minute periodic WorkManager request and a one-time refresh. This is conservative and Android may defer it; do not claim minute-accurate countdown freshness. `AzkarWidget.provideGlance` ensures scheduling and computes local prayer/date content on widget refresh.
- Widget XML advertises launcher resizing, but `AzkarWidget` has no explicit Glance `sizeMode` override. Responsive rendering at actual launcher sizes is therefore unproven and needs a phone/tablet launcher test. Current layout config COMPACT/STANDARD/EXPANDED is stored per instance, but must be checked against actual widget host size changes.
- `WidgetStudioScreen` includes opt-in location permission handling and calculation settings. Verify that location is requested only when the user explicitly configures prayer-time content, that any location listener is removed promptly, and that no background location polling remains.
- Android Glance implementation only. No native HarmonyOS widget implementation is present in the current tree; Android-on-HarmonyOS compatibility is not native parity.
- Required next acceptance: multi-instance config isolation; rapid concurrent increment/decrement; counter consistency with app; widget update after counter/target/content changes; missing placement fallback; reboot/process death; resize/minimum bounds; RTL and Arabic font scaling; location permission denied/revoked; refresh/Doze/OEM battery behavior; no private notes rendered; export/import schema validation and round-trip if implemented.


## REBUILD-008 — Settings, visual tokens and typography (initial source audit)

- Status: in progress; settings model/repository and main UI were inspected. Full token coverage, accessibility contrast and per-screen application review remain open.
- `AzkarVisualTokens.kt` is the central palette/spacing/radius/motion source and includes 30 light and 30 dark palette entries, Aurora A/B colors, touch-target and motion tokens. `AzkarDesignTokens.kt` provides shared typography scale and layout measurements. However, this does not prove all screen colors/spacing have been migrated; MainActivity and other screens still contain many inline values. The redesign is a partial HYBRID slice, not complete app-wide tokenization.
- `AzkarFonts.kt` currently bundles and loads offline Readex Pro, Amiri Quran, IBM Plex Sans Arabic (400/500/600/700), Noto Naskh Arabic and Noto Kufi Arabic. `docs/DESIGN_SYSTEM.md` is stale where it says IBM Plex Sans Arabic is not bundled; update it to match the source. Font files include OFL notices.
- `AppSettings.kt` and `SharedPreferencesSettingsRepository.kt` already model global theme/light-dark/system, global font scale, Quran font scale, independent adhkar font family/letter spacing/line spacing, glass material/opacity/glow, haptics/sound/reduced motion, and separate home appearance. Home appearance includes independent theme, colors, image library (max 12), crop/fit/fill, image positioning, text-protection overlay, card style/opacity/radius/padding/spacing/density, icon family/scale, font family/scale/weight, line height, letter spacing and per-card overrides.
- MainActivity contains a Settings/Appearance Studio with live previews, typography controls, home image picker, per-card controls and restore-to-global defaults. The home appearance editor has explicit Cancel without saving and Apply/commit flow. Thus these features should not be rebuilt from scratch; verify every control is actually wired to all relevant screens and persists correctly.
- Gaps against the user's full request: no global adhkar font-weight field in `AccessibilitySettings` (weight is available for home typography only); no variable font width control; image library is capped at 12; per-card overrides are capped at 12; full token coverage and WCAG 4.5:1 contrast across all themes/surfaces are not evidenced by current tests. The existing `AzkarDesignTokensTest` only checks font-scale clamping, not contrast or visual regression.
- `HomeAppearanceSettings` has per-card overrides and the UI exposes “إرجاع الكارت للإعدادات العامة”. Preview/cancel exists; ensure imported image permissions or app-private copies survive reboot and that deleting/replacing images never breaks saved settings.
- `MainActivity.kt` remains a large 8,377-line owner of navigation, settings, home and many feature screens. PR #122 candidate is 9,248 lines; decomposition is not complete merely because helper files were extracted. New screens/settings should be split into feature-owned files with narrow state contracts.
- `docs/DESIGN_SYSTEM.md` states IBM Plex is not bundled and says main/prayer/settings full layouts remain outstanding; update only the font statement, keep the redesign completion limitation. Preserve the selected HYBRID direction and theme enum ordinal compatibility.
- Required acceptance: every setting round-trip, preview cancel leaves persisted values unchanged, Apply persists once, home/global theme independence, image URI recovery, per-card reset, 200% font scale, Arabic diacritics/line spacing, RTL/LTR, TalkBack, 4.5:1 contrast across all palettes and glass opacity extremes, reduced motion, phone/tablet density, and no user-data mutation.


## REBUILD-009 — Platform architecture and HarmonyOS boundary (initial source audit)

- Status: initial inventory complete; native HarmonyOS implementation is absent from current main.
- The recursive main tree contains Android Gradle modules/configuration only (`androidApp`, root Gradle files) and no `.ets` or `.arkts` sources or ArkUI module. The current product is Android/Kotlin/Compose/Glance. Running the Android package on a HarmonyOS device is not native HarmonyOS support.
- HarmonyOS 4.2 target-device compatibility remains a separate acceptance target for the Android build, while native ArkTS/ArkUI requires a separately scoped platform module with shared domain/data contracts and platform-specific UI/services. Do not claim native parity or create an empty module as proof of support.
- Architecture gate: isolate domain logic and storage contracts from Android framework types; platform adapters own alarm scheduling, background work, location, overlay windows, widgets, file pickers, keystore and notifications. Any native module must implement those contracts and data migrations explicitly.
- Required platform acceptance: API parity matrix; data import/export compatibility; offline content and encryption/key-storage strategy; prayer/adhan scheduling and lifecycle; widget parity; accessibility/RTL; permission and background restrictions; backup/restore; device-specific tests on HarmonyOS 4.2.


### Prayer archive reconciliation — accountability and UX requirements

- The archived 2026-12-06 prayer master prompt is a requirements source, not executable code. Current source already implements offline calculation, per-prayer adjustments, manual/city setup, a solar-position arc, week/month timetable, post-prayer follow-up config (30-minute default), accountability outcomes, missed reasons, makeup status, rawatib, shaf/witr, qiyam, day/week/month/year analytics, per-prayer Adhan audio URI and foreground playback service.
- Important distinction: current `SolarArc` is a sunrise-to-Maghrib solar-position curve. It is **not** the requested interactive RTL prayer arc with Fajr/Sunrise/Dhuhr/Asr/Maghrib/Isha nodes and a current-prayer indicator. That design remains unimplemented; PR #102 is only a specification.
- `PrayerAccountabilityPanel` exposes NOT_YET and MISSED states, reason selection and analytics. The notification itself currently exposes three actions: «في جماعة», «في الوقت», and «فاتتني»; there is no «لم أصل بعد» quick action in the notification, even though NOT_YET is available in the panel. Verify the desired notification flow before changing it.
- The panel currently defaults a newly marked MISSED record to `MissedPrayerReason.DELAY` when no reason exists. This can falsely attribute the cause. Change acceptance to require explicit reason selection or preserve null until the user chooses; never infer delay from the missed outcome.
- Missed reasons are a fixed enum with prevention tips; no free-text/custom reason field is stored. `PRAYER_ACCOUNTABILITY_SPEC.md` says free-text is excluded pending encrypted personal notes. Keep this boundary unless secure notes storage is approved.
- Follow-up enablement default is inconsistent: `PostPrayerFollowUpConfig` model default is enabled=true, and repository returns that default when no value exists, while `docs/PRAYER_ACCOUNTABILITY_SPEC.md` says disabled by default. A saved JSON config defaults missing `enabled` to false. Resolve this discrepancy explicitly and test fresh-install vs migrated settings. Keep 30-minute delay default.
- The follow-up notification is a one-shot scheduled event; `NOT_YET` is considered eligible for follow-up replay, but the notification actions do not include NOT_YET. Test whether repeated reminders should continue until outcome changes, and avoid repeated alarms or battery polling.
- `PrayerAutomation.kt`, accountability domain/repository and panel are identical in main and #122 except a small UI file difference; #122 does not offer a materially newer source for this subsystem.
- The old prayer archive's broader feature set includes a root-cause workflow and multi-period analytics; core counts/periods exist, but user-editable prevention plans, custom causes and richer analytics need acceptance against the current UI.


### Dropbox archive reconciliation — Quran, prayer and settings bundles

- The Dropbox archive under `docs/archive/dropbox/AZKAR` contains original prompts and consolidated code snapshots with explicit import timestamps and original modification dates. These are historical evidence, not current source files. Preserve them as references; do not overwrite or delete.
- Quran archive files use old packages/architecture (`ai.bfb.azkar.quran`, `com.bfb.ai.adhkar.quran`, Room/DAO/FullQuranBundleImporter) and contain a broad proposed feature set: dual classic/analytical reading modes, multi-ayah selection, tafsir editions, asbab al-nuzul, word meanings, recitation, ayah-to-custom-group export, image/text sharing, bookmarks/reflections, partial downloads and daily-wird scheduling. Current implementation uses Quran.ws page/text packages and a different package architecture; do not transplant the archived Room code wholesale.
- Current `QuranReaderScreen` already provides page navigation/search, bookmarks, word-meaning UI when a licensed package is present, ayah reflection, share card rendering and page-view callbacks for Daily Plan. It exposes tafsir selection UI but states that tafsir/translation/recitation content appears only after licensed packages are installed. Read-aloud is currently a notice; it does not play Quran recitation. The current screen does not expose a second analytical-card reader mode or an ayah-to-custom-adhkar-group export action in the inspected file. Multi-ayah selection was not found. Track these as remaining archive requirements, not as already implemented.
- The old prayer archive is a separate package (`com.bfb.azkarprayer`) and proposes Room schemas, an interactive Fajr-to-Isha prayer arc, Adhan follow-up, accountability and analytics. Reuse its requirements, not its code or package structure. Current prayer accountability/audio are integrated, but the requested prayer arc is not; the current solar arc is a different visualization.
- The old Settings bundle uses DataStore and legacy `ai.bfb.azkar` code blocks with a 16-theme baseline and claims Quran/bubble/language features absent. Current main uses `SharedPreferencesSettingsRepository`, a richer typed settings model, 30 palettes, bundled Arabic fonts, Widget Studio and bubble services. Do not reintroduce archived DataStore or old theme implementations without an explicit migration reason.
- Archive files are dated 2026-12-06 and imported 2026-12-09; they predate many integrated capabilities. Their requirements remain useful where not superseded, but each item must be reconciled with the live feature source register.


### Daily Plan archive and interaction reconciliation

- Current `DailyPlanEngine` defines PRAYER/ADHKAR/QURAN axes, date-specific snapshots, rolling templates, Friday/Eid day kinds, deduplication by canonical content ID, weighted summaries and a single next-prayer coaching signal. `DailyPlanClosureCoordinator`/store persist closed-day snapshots so later template edits do not rewrite history.
- Current Quran wird engine generates sequential portions from the installed canonical ayah corpus and resolves SURAH/JUZ/HIZB/PAGES targets to validated Madinah page ranges. Daily Plan reader callback carries a target page and records page views for the task date. This is a real integration, not the old archived Room bridge.
- `DailyPlanSelectionSpec` records whole-group/subgroup and individual Dhikr selection, per-date isolation, stable IDs, group-local rename/order and plan-local task edits. The current `DailyPlanDashboardScreen` inspected on main uses reorder options/swap controls; no `detectDragGestures`/drag-and-drop handler was found. The user's later explicit drag-and-drop preference therefore remains unimplemented in the Daily Plan screen and must be included in its redesign acceptance.
- Tomorrow naturally resolves to its date-keyed plan and becomes today's plan after local midnight; date-scoped completion and closed-day history must remain independent. Verify timezone changes and process-death around midnight.
- The archived Quran/Daily Plan prompt includes scheduled templates for fixed daily surahs, weekly surahs, reminders, progress and analytics. Current Quran task target engine handles page/surah/juz/hizb ranges, but verify template UI, per-task reminders, missed-task reporting and weekly/monthly/yearly progress against the archive before marking complete.
- Current code uses task-local reorder controls, not the user's later requested drag/drop. Do not port older daily-plan branch UI blindly; preserve the mainline prayer-specific callback and candidate precomputed indexes.


## REBUILD-010 — Application shell and architecture decomposition (initial audit)

- Status: in progress; baseline and extraction history identified. Full state-ownership/call-graph audit remains open.
- Current main `MainActivity.kt` is 8,377 lines. PR #122 candidate `MainActivity.kt` is 9,248 lines; it adds more features and extracts some helpers but remains a large orchestration/UI owner. Decomposition is incomplete.
- The pre-decomposition safety copy is preserved at `docs/safety/MainActivity.pre-decomposition-2026-12-11.kt` on branch `safety/mainactivity-pre-decomposition-2026-12-11`; exact blob SHA matches the source snapshot `58999d0a3148d4fda4ce81b0861454546bde9916` and is 9,542 lines. Never overwrite this backup.
- PR #103 (`refactor/compose-architecture-preserve-features-2026-12-11`) and PRs #104–109 extracted small helpers; their exact-head CI success was recorded in the previous audit. PR #122 integrates many of these extractions plus additional work, but exact-head Kotlin CI fails because the candidate lost an `@OptIn(ExperimentalMaterial3Api::class)` annotation in MainActivity. Fix and re-run before treating the integration as build-valid.
- Useful extracted boundaries already visible in #122 include PrayerTimesResolver, PrayerExpandableHeader, ContentImportUtilities, DailyPlanDhikrTaskIndexes and domain operations. Retain cohesive pure helpers and tests. Do not extract arbitrary composable fragments that still depend on the entire MainActivity state closure.
- Target structure: app bootstrap/window host; typed navigation/deep links; feature-owned screens and state holders; domain policies; repositories/storage; Android service adapters; shared design system. Each extracted screen should receive a narrow immutable state model and explicit callbacks, not a broad bag of MainActivity variables.
- Required next audit: call graph for MainActivity state/effects; all event/permission/activity-result launchers; service scheduling and cancellation; state restoration/process death; navigation/back behavior; shared mutable preferences; duplicate calculation/caching; screen-specific recomposition; accessibility and RTL. Preserve all current routes and deep links.
- No new architecture framework should be introduced without proof it reduces complexity. Keep Compose lifecycle-aware state, structured concurrency and explicit repository boundaries; avoid duplicated ViewModels/state stores and global singletons.


## REBUILD-011 — Data security, encryption, backup and sync (initial gap audit)

- Status: high-priority design gap; no encryption/sync implementation has been found in current main.
- Source search found no SQLCipher, AES/GCM, AndroidKeyStore, EncryptedSharedPreferences, Argon2, WebDAV, Nextcloud or Cloudflare Worker implementation. No app-lock/PIN/biometric files or native backup/restore module were found by tree inventory.
- User-owned data currently uses ordinary SharedPreferences/JSON stores. AndroidManifest sets `android:allowBackup="true"`; no explicit backup/data-extraction rules were found in the inspected main tree. This needs a privacy/data-at-rest review before production. Do not change backup behavior until an explicit safe migration policy is ready.
- The current build uses application ID `ai.bfb.azkar`, target SDK 35 and Android Gradle only; no Google Services/Firebase plugin was found in inspected Gradle files. Keep package ID/signing/version untouched.
- Proposal: `docs/rebuild/DATA_SECURITY_SYNC_PROPOSAL.md` defines data classification, AES-256-GCM envelope, Keystore/HUKS abstraction, optional lock, Argon2id recovery wrapping, versioned migration, encrypted backup/restore, WebDAV/Nextcloud and ciphertext-only Worker relay. It is design only; no key or store was changed.
- Required before implementation: full inventory of every preference/file/URI store, threat model, backup inclusion matrix, key invalidation/recovery strategy, migration/rollback fixtures, and explicit user-facing restore/merge policy. Encrypt one store at a time and keep rollback until equality/restore tests pass.


## REBUILD-012 — Localization, device language and RTL/LTR (initial source audit)

- Status: gap confirmed; localization implementation not started.
- The current Android resource tree contains only `res/values/strings.xml` with the app name and widget description. No `values-en`, `locale_config.xml`, or other locale resource sets were found.
- MainActivity provides `LocalLayoutDirection = LayoutDirection.Rtl` unconditionally at the root. No `setApplicationLocales`, LocaleManager/AppCompat language preference, or dynamic direction provider was found in the inspected source.
- Most UI strings are authored directly in Arabic Compose code, and date formatting often hardcodes `Locale("ar", "EG")`. The current app is Arabic-first/Arabic-only in source; it does not yet follow device language or provide verified English UI.
- Required architecture: use Android resource localization and supported per-app language configuration; resolve UI locale independently from speech-recognition locale; derive layout direction from the active UI locale (RTL Arabic, LTR English); preserve Arabic religious text and Arabic digit preference independently from UI language.
- Required acceptance: fresh install under Arabic and English device locales; in-app language changes without data reset; process recreation; mixed Arabic/English text; correct bidi punctuation/numbers; date/time formats; widgets and notifications in selected language; TalkBack labels; RTL/LTR navigation and gestures. No locale-specific religious content should be translated without editorial review.


### REBUILD-001A — First new domain file: taxonomy group definitions

- Status: code complete; exact-head CI queued; not yet accepted or integrated.
- New branch: `rebuild/dhikr-group-domain-foundation-2026-12-11`, created from main `189c471dcf6932bc8c57a896dddc6657093b8651`.
- Draft PR: [#123](https://github.com/Mohammedazizhedia/Azkar/pull/123), head `9513de92bca89857a8bca784d8a04820f4906e3d`.
- New production file: `androidApp/src/main/java/ai/bfb/azkar/domain/content/ContentGroupDefinition.kt` — defines SECTION/SUBGROUP, source/user origin, stable ID/title/order/parent/source locator, accepts empty definitions, validates parent/type/unique ID/sibling order and returns deterministic section-then-subgroup order.
- New JVM tests: `androidApp/src/test/java/ai/bfb/azkar/domain/content/ContentGroupDefinitionTest.kt` — covers empty groups, deterministic order, duplicate IDs, missing/wrong parent, invalid nesting and duplicate sibling order.
- Scope is intentionally additive: no schema v1 change, codec/repository/UI wiring, data migration, or existing group/counter state mutation. It is not yet the persistence fix for empty groups.
- Exact-head Actions run `48810070199` is queued. No test pass is claimed. No APK build, device test, PR merge or release action.
- Before the next file, repeat Pass A/Pass B for the v1 codec/store migration path; do not start group persistence until exact-head CI and migration contract review are complete.


### Schema compatibility finding — main v1 vs #122 candidate v1

- Main v1 JSON schema blob `472a94c314f18010cd1a466dd405a7868c995eb9` uses `additionalProperties:false` and its root allowlist excludes `groupOrder`; placement allowlist excludes `occasionTriggers`.
- #122 candidate schema blob `9005d6076a600e2db76016bab0d6178da34b6f0e` adds optional root `groupOrder` and placement `occasionTriggers`, but leaves `schemaVersion` and `ContentPackage.CURRENT_SCHEMA_VERSION` at 1. Candidate validator/codec accept and serialize these fields; current main validator rejects them as unknown fields.
- This is a concrete backward-compatibility/schema-versioning defect: a package emitted by the candidate may be rejected by current-main v1. Both schemas remain strict with `additionalProperties:false`, so this is not merely a tolerant reader difference.
- Required rule: do not merge the candidate's schema expansion under v1 unchanged. The next schema contract must explicitly account for the current-main v1 format and the known #122 v1-extension format (if any such packages may have been exported/installed), then introduce v2 with first-class group definitions and occasion triggers. Preserve all groupOrder keys and occasionTriggers during migration.
- `ContentPackageJsonCodec` main blob `9c8cb1b85b17491ecefd3dc4d91ed9051a354dfe`; candidate blob `be69a6396ff3367438a84b0dddc01706a62c0aa0`. Main `ContentPackageJsonValidator` blob `b48e5cf8c20b8b4c8c323ef769a69222e107cb9f`; candidate blob `657a801ee8a488407c0d21deebf069c5d3f146dd`. Candidate `ContentModels.kt` blob `758d5ce13a3f42b8b34f56d77cba92596c617836` still declares CURRENT_SCHEMA_VERSION=1.
- Update the v2 proposal and migration fixtures before adding persistence. Do not change current main's strict v1 parser until compatibility tests exist.


### Dropbox vs GitHub V11 source — exact content comparison (2026-12-11)

- Dropbox `/AZKAR/Alzekr Encyclopedia/موسوعة_الأذكار_الشاملة_V11.json` metadata: modified `2026-12-07T12:03:45Z`, 1,042,560 bytes, revision `6620a0489ce5c20e58aaf`. Despite the filename V11, its internal `title` identifies the source as V10.
- Current GitHub asset `androidApp/src/main/assets/content/azkar-encyclopedia-v11.source.json` last source commit: `6114ac5a28f4e27e68d8928f17af94b4301e6e4c` at `2026-12-09T10:06:27Z`; its internal title identifies V11.
- Both have 291 master records, identical ID sets, and all `custom_count` fields blank. The reliability distribution in the GitHub master list is: 268 «موثوق», 3 «غير موثق», 18 «اجتهاد», and 2 longer descriptive reliability claims.
- Exact comparison: all 126 changed master records differ only in `text`; replacing the legacy curly braces `{...}` with Quranic ornamental brackets `﴿...﴾` makes every changed master text equal. Across the 27 `by_sheet` projections (672 entries), all 277 changed entries are the same wrapper-only text normalization; no other fields, titles, counts, sources or reliability values differ. No record was added/removed and no custom count was populated.
- Decision: the GitHub V11 asset is the newer canonical source over the Dropbox file whose filename says V11 but internal title says V10. Adopt only the Quranic wrapper normalization; do not infer any change in hadith grading or repetition counts from it.
- The source audit ledger still labels the dataset DRAFT / NOT RELIGIOUSLY VERIFIED. «موثوق» remains a source reliability claim, not a hadith grade or human review. The importer promotion bug remains P0.


### Dropbox archive fidelity check — 2026-12-11

- Connected Dropbox `/AZKAR` was inspected read-only. The repository `docs/archive/dropbox/AZKAR` copies for the Elmoshaf prompt/code bundle, Settings prompt/code bundle and Azan prompt/code bundle are byte-for-byte content matches to their Dropbox originals except for one leading HTML provenance comment added by the repository archive process. No original lines are missing from those copies.
- Dropbox originals were modified on 2026-12-06 (Settings/Azan) and 2026-12-07 (Elmoshaf); the GitHub archive comments record the same original timestamps. Keep both source and archived copy; the comment is provenance metadata, not a content change.
- The Dropbox Encyclopedia folder contains the V11-named JSON (internally V10) and V10 XLSX workbook. The JSON was compared exactly against the current GitHub V11 source as recorded above. The XLSX file metadata was inspected (129,039 bytes, modified 2026-12-07 06:30 UTC) but its binary workbook contents have not yet been parsed; do not claim that workbook has been validated against the importer.
- Dropbox `/AZKAR/NEW PHOTO DESIGHN` contains four PNG reference images modified 2026-12-09; these are not in the current `docs/archive/dropbox` tree. Their visual/design relevance and provenance should be reviewed before using them in the redesign. No image was copied or altered.
