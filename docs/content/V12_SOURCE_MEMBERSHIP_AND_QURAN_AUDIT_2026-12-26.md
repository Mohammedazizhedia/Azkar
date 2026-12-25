# V12 source membership and Quran text audit — 2026-12-26

## Source workbook and reconciliation

- Workbook: `موسوعة_الأذكار_الشاملة_V12_محدث_3_26.xlsx`
- Dropbox server-modified: `2026-12-25T22:35:18Z`
- Actual workbook structure: 28 worksheets = master sheet + 26 group sheets + application-features sheet.
- The 26 actual group sheets contain **605 source rows**.
- Mapping the source IDs to canonical V12 records and collapsing repeated canonical dhikr within the same sheet yields **588 unique group placements** before the approved prayer split.
- The approved split of source record 210 adds three independent records (409–411), resulting in **591 group placements**.
- **19 master records** have no corresponding row in any of the 26 actual group tabs. They remain in the active 28-group master-matrix model according to their original matrix memberships; they are simply absent from the separate source-tab projection.
- The 17 repeated rows inside the same source tab are retained in provenance metadata (`source_group_rows`, `source_local_numbers`, and `source_subgroups`) while the source-tab projection displays one canonical item per tab.
- Where a canonical item occurs under more than one subgroup heading in the same source tab, the first source occurrence is the display subgroup in the audit projection; every original heading is retained in `source_subgroups`.
- Original master-sheet checkmark labels remain the active app-facing `groups` and are also preserved as `source_matrix_groups`. The 26 actual tabs are stored separately as `source_sheet_projection`; no app-facing group taxonomy change is active.

## Approved split of record 210

In `أذكار وأدعية الصلاة`, source record 210 was at local position 17. It is represented as four consecutive items:

1. 210 — سبحان الله — 33
2. 409 — الحمد لله — 33
3. 410 — الله أكبر — 33
4. 411 — لا إله إلا الله وحده لا شريك له، له الملك وله الحمد وهو على كل شيء قدير — 1

The original source ID 210 remains attached only to the original source record. New records 409–411 have their own stable IDs and `derived_from_source_ids: [210]`; they do not alias source ID 210. The separate 26-tab audit projection places them at positions 17–20 in `أذكار وأدعية الصلاة`; the active 28-group matrix projection is retained unchanged pending approval.

## Quran text gate — still open

- The current V12 asset contains 181 records with explicit Quranic surah/ayah references.
- 27 of those records contain ellipses or omission markers and cannot be treated as complete Quran text.
- Affected canonical IDs: 4, 14, 33, 45, 50, 51, 52, 56, 57, 64, 99, 112, 115, 118, 129, 146, 149, 154, 156, 158, 159, 160, 162, 168, 174, 175, 180.
- No Quran matn was auto-completed or guessed in this reconciliation.
- The repository's pinned text authority remains Tanzil Uthmani 1.1 (Hafs), with KFGQPC Hafs as the independent verification reference. The exact verse text must be recovered from the pinned source and checked against the stated surah/ayah range before replacing any excerpt.
- Required presentation remains: full exact verse text, surah/ayah citation, basmala on a separate line when present, then `<<باقي الاذكار>>` on its own line when non-Quran content follows.
- This audit does not approve unsupported special virtues, fixed recitation counts, or ritual claims adjacent to Quranic passages.

## Verification state

- Source asset now preserves both membership views: the active 28-group master-matrix model (579 placements) and a separate 26-tab source projection (591 placements after the approved split). Importer and test retain the active 28-group model; the source-tab mapping is audit-only pending approval.
- The test has been updated to assert 579 active matrix placements and separately validate the 591-item source-tab projection; it has not yet been run. No APK was built and no emulator was run.
- V12 must not be labelled Quran-verified or release-final until all 27 incomplete Quran records are resolved and the full Quran record inventory is checked.


## Classification decision awaiting user approval

The workbook contains two different structures: 28 group labels in the master matrix, and 26 actual group tabs. The tab `أذكار وأدعية الصلاة` combines content that the master matrix separates into `أذكار الصلاة` and `أدعية الصلاة`. The app remains on the 28-group matrix model for now. The actual 26-tab structure is preserved separately and is not activated until the user approves which structure should define the app's groups.
