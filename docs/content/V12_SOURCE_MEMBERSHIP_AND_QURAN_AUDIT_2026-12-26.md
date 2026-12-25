# V12 source membership and Quran text audit — 2026-12-26

## Source workbook reconciliation

- Workbook: `موسوعة_الأذكار_الشاملة_V12_محدث_3_26.xlsx`
- Actual workbook: 28 worksheets = master sheet + 26 group tabs + application-features sheet.
- The master matrix defines **28 group labels** and the current app projection contains **579 placements**. This remains the active app taxonomy.
- The 26 actual group tabs contain **605 source rows**. Mapping those rows to canonical V12 records and collapsing repeated canonical dhikr within the same tab gives **588 unique placements**; the approved split of source record 210 adds three records, giving **591 source-tab placements**.
- The 26-tab structure is stored separately in `source_sheet_projection`. It is audit/provenance data only; it does not replace the active 28-group model.
- **19 master records** have no corresponding row in the 26 actual tabs. They remain assigned according to their original master-matrix groups; they are not treated as ungrouped in the app.
- The 17 repeated rows within a source tab are retained in `source_group_rows`, `source_local_numbers`, and `source_subgroups`; the audit projection displays one canonical record per tab.
- Where one canonical item appears under multiple subgroup headings in a source tab, the first occurrence is the audit display position and all headings remain in `source_subgroups`.
- Original master-matrix memberships are retained in both active `groups` and `source_matrix_groups`.

## Approved split of source record 210

In the 26-tab audit projection, source record 210 is at local position 17 in `أذكار وأدعية الصلاة`. It is represented there as four consecutive items:

1. 210 — سبحان الله — 33
2. 409 — الحمد لله — 33
3. 410 — الله أكبر — 33
4. 411 — لا إله إلا الله وحده لا شريك له، له الملك وله الحمد وهو على كل شيء قدير — 1

New records 409–411 have their own stable IDs and `derived_from_source_ids: [210]`; they do not alias source ID 210. The active 28-group master-matrix memberships/local numbers remain unchanged pending approval of the group taxonomy.

## Quran text gate — still open

- The V12 asset contains **181 records** with explicit Quranic surah/ayah references.
- **27 records** contain ellipses or omission markers and cannot be treated as complete Quran text.
- Affected canonical IDs: 4, 14, 33, 45, 50, 51, 52, 56, 57, 64, 99, 112, 115, 118, 129, 146, 149, 154, 156, 158, 159, 160, 162, 168, 174, 175, 180, 305, 342, 343, 350.
- No Quran matn was auto-completed or guessed.
- The pinned text authority remains Tanzil Uthmani 1.1 (Hafs), with KFGQPC Hafs as an independent verification reference. Each full verse/range must be recovered from the pinned source and checked against its surah/ayah citation before replacing an excerpt.
- Required formatting remains: complete exact verse text, surah/ayah citation, basmala on a separate line when present, then `<<باقي الاذكار>>` on its own line when non-Quran content follows.
- This audit does not approve unsupported special virtues, fixed recitation counts, or ritual claims adjacent to Quranic passages.

## Verification state

- The importer honors active master-matrix local numbers and uses a V12-specific guard so V12 record 69 is not mistaken for V11's Surah Al-Mulk record.
- The Android test asserts 388 canonical records, 579 active matrix placements, 28 active groups, and separately validates the 591-item source-tab projection and the 210 split positions 17–20.
- Exact-head quality verification is queued/running. No APK was built and no emulator was run.
- V12 must not be labelled Quran-verified or release-final until all 27 incomplete records are resolved and the full Quran inventory is checked.

## Group taxonomy approval required

The master matrix has 28 group labels, while the workbook has 26 actual group tabs. In particular, the actual tab `أذكار وأدعية الصلاة` combines content that the master matrix separates into `أذكار الصلاة` and `أدعية الصلاة`. The app remains on the existing 28-group model. The 26-tab projection is preserved separately and will not be activated until the user approves which structure should define the app's groups.
