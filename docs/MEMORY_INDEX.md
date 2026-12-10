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


## 9. Dhikr encyclopedia management (2026-12-10)

- Canonical specification and phased plan: `docs/DHIKR_ENCYCLOPEDIA_MANAGEMENT_ROADMAP_2026-12-10.md`.
- Active implementation branch: `feature/dhikr-encyclopedia-management-2026-12-10`; started from main checkpoint `189c471dcf6932bc8c57a896dddc6657093b8651`.
- The branch introduces a pure domain ijtihadi count rule engine and placement move/copy operations with unit tests. CI is not yet confirmed.
- Provenance correction: user confirms ijtihadi values such as 7 were deliberately entered in the original Excel workbook before app import. Preserve them as user-authored values. Importer now activates explicit source custom counts and leaves missing values unset; MainActivity no longer synthesizes 7. The inspected V11 JSON has blank `custom_count` in master_items/by_sheet; Dropbox currently exposes V10 XLSX and V11 JSON, so exact V11 workbook-to-JSON mapping remains to be verified.
- Preserve V11 source verbatim; keep canonical dhikr separate from placements; use per-placement count overrides and local numbering. Count precedence is placement override > matching rule evaluated against original source count > explicit legacy workbook ijtihadi count > original source count. A persistent SharedPreferences repository now stores rules and placement overrides with validation and corruption-safe writes; parent-group rules inherit into subgroups, with subgroup-specific rules taking precedence. UI integration is pending.
- No APK/build, device test, or merge.

- Count storage now includes a helper for copying the source placement's active count into a new independent destination override; live move/copy action wiring remains pending.

- Source evidence boundary: GitHub V11 JSON is 291 rows with blank `custom_count`; Dropbox file named V11 JSON internally labels itself V10; available workbook is V10 XLSX, not V11. The user's manually entered ijtihadi counts must be retained, but exact V11 workbook comparison is still blocked.


- UI integration checkpoint: MainActivity now wires the rule engine, provides searchable per-placement count overrides, and refreshes linked Daily Plan targets without resetting progress. Cards show the source-defined count/wording and label an active ijtihadi target as an additional choice. Actual move/copy UI wiring remains pending.


## 2026-12-10 — Latest encyclopedia management checkpoint

- Canonical roadmap: `docs/DHIKR_ENCYCLOPEDIA_MANAGEMENT_ROADMAP_2026-12-10.md`; active PR #98 remains Draft/open/unmerged.
- The count-rule engine is wired to settings and active target resolution; per-placement overrides persist independently and preserve progress.
- The central matrix supports hierarchical membership selection, new parent/subgroups, copy/move semantics, selected source count snapshots and local numbering.
- When-to-say metadata is imported from XLSX/JSON, displayed, and personally editable. Unnamed entries use local placement serials.
- Structured calendar triggers, moon-sighting confirmation, exact V11 workbook matching and day-boundary integration remain pending. No APK/device test/merge.


## 2026-12-10 — Structured Hijri occasion trigger foundation

- PR #98 adds a typed placement-level trigger model and pure matcher for Islamic event, Hijri month/date/range and weekday rules.
- Content schema v1, JSON codec and V11/legacy JSON importer accept optional `occasionTriggers`; absent fields remain backward compatible.
- Existing `timingNoteAr` remains display-only. No canonical V11 mappings have been inferred or added.
- Latest exact-head CI: run #48595588287 on `918d1b61838f383ddcc2fc51eedbdf466c243df9`, cancelled before any jobs started; no exact-head validation. No APK/device test/merge.
