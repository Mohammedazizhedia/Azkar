## Latest executable migration checkpoint — 2026-12-11
- First real source migration: `d8a78eced7e73c3f3b952bccebf734ccaf02bdf0`, PR #124.
- Kotlin/JVM `:core-domain` now owns V1 content models, JSON codec, strict validator and pure model/validator tests; Android app depends on it. Existing package names and V1 wire format retained.
- V11 importer/asset integration remains app-layer; no user data, preference keys, content assets, app ID or version changed.
- Exact-head CI run `48831295922` queued/in progress at last check; no test/build success claimed.

## Latest clean-rebuild truth — optimization gate (2026-12-11)
- Mandatory cross-workstream standard: `docs/rebuild/ARCHITECTURE_OPTIMIZATION_STANDARD.md`.
- Apply before migration to MainActivity decomposition and every feature/platform workstream. Numeric performance budgets await reproducible device baselines; do not guess thresholds.
- No app source migration, test, build, CI, APK or device acceptance occurred in this batch.

## Latest clean-rebuild truth — 2026-12-11
- Active branch: `rebuild/clean-application-2026-12-11`; immutable main baseline: `189c471dcf6932bc8c57a896dddc6657093b8651`.
- Group/content Pass B completed; PR #123 group model and PR #122 opaque groupOrder require REWORK. See `docs/rebuild/ADR-RB-002-GROUP-TAXONOMY.md`.
- V2 contract and draft artifacts: `docs/rebuild/CONTENT_PACKAGE_V2_DESIGN.md`, `docs/rebuild/drafts/`; schema semantic validation and real V1 fixtures pending.
- PR #122 importer slices remain REWORK: keep timing/occasion and explicit count provenance; restore differentiated fallback titles.
- PR #122 exact-head CI run `48786019437` failed because `AppearanceSheet` calls experimental Material3 `ModalBottomSheet` at `MainActivity.kt:4557` without an opt-in annotation; Debug and Release Kotlin compile tasks failed. PR #123 run `48810070199` passed. Neither is a rebuild-branch check.
- No app source migration, build, APK, or device acceptance on the rebuild branch.
- Next: correct and reverify PR #122's opt-in on its source branch only if selected, validate V2 schema semantically, and complete V1 importer/exporter + preference migration matrix.

# Azkar — Project Memory Index

**Updated:** 2026-12-11 (Egypt time)  
**Active workstream:** Clean rebuild on `rebuild/clean-application-2026-12-11`  
**Immutable source baseline:** `main@189c471dcf6932bc8c57a896dddc6657093b8651`

> Clean-rebuild routing: read `PROJECT_STATE.md`, `ROADMAP.md`, `TASK_TRACKER.md`, and `docs/rebuild/REBUILD_PROTOCOL.md` before implementation. File-level decisions belong only in `docs/rebuild/FILE_MIGRATION_LEDGER.md`. The original main branch and legacy PRs remain read-only evidence until acceptance.

## Current rebuild truth
- Dedicated branch exists from the exact main baseline; initialization documentation is committed.
- No source migration has been approved or performed yet.
- Do not import PR #122 wholesale. The previously identified 64-file comparison scope is an initial candidate set, not a completed full-repository inventory.
- Every candidate requires two documented reviews and an explicit disposition.
- No old material may be deleted until functional parity, technical acceptance, target-device checks, and archive verification are complete.
- Preserve package/signing/version identity, offline-first behavior, user data, RTL, accessibility, and content provenance.
- Debug-only policy remains; do not build or produce Release output without separate authorization.

## Active canonical records
- Project state: `PROJECT_STATE.md`
- Roadmap: `ROADMAP.md`
- Task tracker: `TASK_TRACKER.md`
- Rebuild protocol: `docs/rebuild/REBUILD_PROTOCOL.md`
- File migration ledger: `docs/rebuild/FILE_MIGRATION_LEDGER.md`
- Changelog: `CHANGELOG.md`

---

# Azkar — Project Memory Index

**Updated:** 2026-12-10 (Egypt time)  
**Repository:** https://github.com/Mohammedazizhedia/Azkar  
**Main baseline:** `c4e1f1a99482cc4a1cbb960e96e6e90326ce91da`  
**Recorded product identity:** `ai.bfb.azkar`, `VERSION=0.3.0-dev`, `BUILD_NUMBER=10`. Do not change these without explicit approval.

> Routing aid only. Feature specifications and current source code remain authoritative. Verify live GitHub/CI state before any action; archived prompts are historical references, not current implementation instructions.

## 1. Non-negotiable project rules

1. GitHub is the engineering continuity record. Dropbox remains the original source for workbook, V11 JSON, legacy JSON and design references unless a verified copy is recorded.
2. Do not change app ID, signing identity, version or build number without explicit approval.
3. Current instruction: continue work **without building**. No APK dispatch. If later authorized, Debug only; never Release unless separately approved.
4. Never claim CI, tests, APK, install, device acceptance, merge, publication or upload unless verified against the exact commit/artifact/device.
5. Preserve user data, offline-first behavior, RTL, tablet usability and accessibility.
6. Android/Kotlin and HarmonyOS/ArkTS are separate deliverables. Do not claim native HarmonyOS code exists here without evidence.
7. Imported religious content is not authenticated merely because a source label exists. Keep editorial/hadith review separate.
8. Preserve Quran text, diacritics, references, edition and page provenance. No silent source substitution.

## 2. Current integration checkpoints

- **#87 Bubble:** merged; merge commit `176f9aa27385d75888a993577953ac816ef91b97`.
- **#88 Side curtain:** merged; merge commit `efdf42856b834a65b602f4c58a00e20a3a7f61ec`. Device acceptance remains pending.
- **#73 Daily Plan/calendar foundation:** merged; short merge SHA `aa029207`.
- **#78 unified dhikr session navigation:** merged; merge commit `4a1abfa0b5bbded73b19c399692f7c65e5bd45bf`.
- **#83 Quran/Mushaf integration:** merged; 604-page Madinah package/catalog route connected. Offline publication/install and device acceptance are separate gates.
- **#84 and #86:** closed unmerged; bubble changes consolidated into #87. Do not re-port duplicates.
- **#74:** older documentation-only PR, still Draft/open and based on a stale main snapshot. Its original branch remains historical; do not merge stale root-doc snapshots.
- **#80:** original Daily Plan/prayer branch remains Draft/open and unchanged; do not merge wholesale.
- **#89:** selective current-main integration for Daily Plan/prayer; Draft/open/unmerged. Head `71ff76c95813d5a4dd5052ecbbddc28b204599a7`. Exact-head run `48457869061` was pending with zero jobs instantiated at last observation; this is not a passing CI result. Do not merge until exact-head checks pass.

## 3. Daily Plan and prayer transfer from #80 to #89

Selected transfer includes reminder replay/closure, grouped routines and shared dhikr progress, target-change completion sync, copy-to-tomorrow, closure snapshots, session-local hide/undo, missed-task ordering, prayer automation/accountability, collapsible prayer branches and task-specific routing to the selected Fard prayer row.

Two invalid synthetic-time fixtures were changed to positive timestamps; production replay-window guards were not weakened. A Kotlin callback compile failure was corrected by passing `task.prayerName` to `onOpenPrayerAccountability`. Latest exact-head CI remains unverified because the recorded run had no jobs. PR #80's branch was not modified.

## 4. Quran / Mushaf

One reader surface has two distinct content paths, not two independent reader applications:
- Tanzil offline text path for verse text/search and text-oriented functions.
- Quran.ws / KFGQPC 604-page Madinah page-image path.

Preserve both and their provenance. The QVP page surface is prioritized with text fallback. Do not create a third reader, re-port superseded #82, or redesign the Mushaf. Do not claim word-tap/page-swipe integration unless confirmed in current source. See `docs/MUSHAF_ROADMAP.md` and `docs/quran/`.

## 5. V11 adhkar source

- Bundled source: `androidApp/src/main/assets/content/azkar-encyclopedia-v11.source.json`.
- Handover: `docs/content/V11_PR55_HANDOVER_2026-12-09.md`.
- Import/editorial lifecycle: `docs/content/IMPORT_STANDARD.md`, `docs/content/CONTENT_LIFECYCLE.md`, `docs/content/ENCYCLOPEDIA_IMPORT_REVIEW.md`.

Preserve source rows and stable identity. Import validation, hadith grading, Quran/virtue review and editorial approval are separate gates.

## 6. Historical Dropbox archive

Eight original Markdown prompts/code-reference documents are preserved verbatim under `docs/archive/dropbox/AZKAR/`. Each starts with the original Dropbox path, modification timestamp and a historical-reference warning. They are not canonical current implementation instructions.

Dropbox remains the original location for the V10 workbook, V11 source JSON, legacy JSON and four design/reference images. The V11 runtime JSON is present in the repository; workbook and images were not copied in this documentation-only operation.

## 7. Active gates

1. Complete #89 exact-head CI before merge; no APK build.
2. After #89 validation/integration, compare #80 file-by-file against main and #89; document transferred/excluded work, then close obsolete #80 only after preservation is proven.
3. Validate #74 archive/index on a clean current-main branch; never merge its stale root-doc snapshots.
4. Test actual V10 workbook import through Android SAF on target devices.
5. Complete Quran page integrity, catalog publication, offline install and device acceptance.
6. Complete curtain/bubble gesture, RTL, accessibility and persistence acceptance on Android and Huawei MatePad.
7. Continue prayer scheduling/audio/location validation and device acceptance.
8. Keep Settings Studio, visual system, widgets, home/dashboard and HarmonyOS work tied to their canonical specs.

## 8. Evidence boundary

This is a documentation-only refresh. No app source, package ID, version/build identity or signing material is changed. No APK/build or physical-device test is performed. The original #74 branch remains unmerged and unchanged.

## 2026-12-11 — V1 content contract audit
- Read `docs/rebuild/CONTENT_V1_CONTRACT_AUDIT_2026-12-11.md` before changing content models, import/export, user groups, or personalization.
- Preserve V1 models/codec/schema as a compatibility surface; V2 must use explicit schema-version dispatch.
- User groups and personalization are user-owned preferences, not source-package taxonomy. Legacy keys must be preserved and migrated non-destructively.
- Current JSON export is selected-record interchange, not full-package backup. Do not describe it as lossless backup.
- No source migration or tests were performed in this audit batch.
