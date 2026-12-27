# Daily Plan — Group & Schedule Redesign

**Status:** Active implementation specification  
**Date:** 2026-12-26  
**Runtime:** Daily Plan V2 only  
**Source of truth:** `main`

## 1. Product structure

Keep exactly three workspaces:

1. **إنشاء** — author groups and schedules.
2. **عرض** — open the due groups and continue reading.
3. **إنجاز** — review completion and accountability.

Inside إنشاء, keep three colored axis cards: **الأذكار، القرآن، الصلاة**. Each card has one create action. The user must never choose between "روتيني" and "غير روتيني".

## 2. Unified schedule

Schedule is an editor field shared by the three axes:

- مرة واحدة
- يومي
- أسبوعي — select one or more weekdays; selected days recur every week.
- شهري — select one or more days of the month.
- سنوي — repeat on the selected month/day.

An optional execution time is selected with an AM/PM picker. A recurring rule may have an optional end date. The chosen schedule determines the internal occurrence type; internal storage distinctions must not leak into the UI as "routine/non-routine".

Prayer keeps its existing accountability, prayer defaults, completion ledger, and special prayer-goal semantics. Only the creation entry point and schedule vocabulary are unified.

## 3. Adhkar group creation

New Adhkar group creation starts with its name:

1. Ask for the group name.
2. Confirm the name.
3. Open the V12 encyclopedia selector, initially collapsed by section.
4. Allow the user to expand and select full groups, subgroups, or individual adhkar. A new group may combine selected existing groups and individual adhkar.
5. Choose the schedule time and recurrence.
6. Save the named group and add one group link to the Daily Plan.

Use canonical V12 record IDs and original placements. Never duplicate encyclopedia content. Existing user-group hierarchy remains the canonical group tree. The group name is confirmed before content selection, not requested after selection.

## 4. Quran group creation

Use the same schedule editor and one create action. A named Quran group can contain:

- Surah(s)
- Juz / Hizb
- A page range
- A selected reading target/range supported by the verified Quran catalog

The saved group appears as a large, clearly labeled card. Its title (surah, part, hizb, or page range) must be readable without opening a small text row. Tapping opens the Quran reader directly.

On Back from the reader, restore the same Daily Plan date, selected Quran group, scroll position, and prior selection. Mark the completed target with a clear completion ring/check, then allow the user to open the next group. Do not reset the list or lose the selected item.

## 5. View and visual design

- View shows named group cards, not tiny text links.
- Adhkar cards show the group name and readable adhkar content.
- Quran cards show a large, prominent surah / juz / hizb / page-range title.
- Use colorful, restrained 3D card treatments consistent with Emerald Sanctuary; preserve readable contrast in light and dark modes.
- The user can return to the exact point in the plan after reading.

## 6. Isolation and data safety

- V2 remains the only active app-facing Daily Plan runtime.
- Legacy V1 dashboard/navigation stays retired.
- Keep V1 migration readers, fingerprints, journals, and historical payloads isolated and read-only until migration parity/recovery gates are formally closed.
- Do not delete historical records, V2 rule stores, progress ledgers, closed-day archives, prayer-accountability stores, or canonical V12 content while replacing UI.
- New UI must write through existing V2 repositories and closure guards. No parallel progress store.
- V12 remains the active Adhkar runtime source. V12 stays separate until its review/correction is complete and explicit integration approval is given.

## 7. Closed roadmap

### Milestone A — Remove the old creation vocabulary
- [x] Replace Quran and Prayer's two creation buttons with one create action.
- [x] Put مرة واحدة / يومي / أسبوعي / شهري / سنوي inside the schedule editor for Adhkar, Quran, and Prayer.
- [x] Let Adhkar choose multiple monthly days and an independent annual month/day.
- [x] Let Quran and Prayer choose an independent annual month/day; retain their existing multi-day monthly selector.
- [x] Ask for the new Adhkar group name before opening the selection flow.
- [x] Support composing the named Adhkar group from selected existing groups and individual canonical records.
- [ ] Pass exact-head Kotlin compilation, unit tests, Android test compilation, and lint. Latest run reached tests after Kotlin compilation; 11 V12 importer/content tests failed.

### Milestone B — New group-first authoring
- [x] Replace the remaining legacy-shaped Adhkar picker states with one explicit group-first flow (new-group creation path; legacy controls remain edit-only).
- [x] Support combining multiple existing groups, subgroups, and individual V12 adhkar in the same named group.
- [x] Make all encyclopedia sections and subgroups collapsed initially; preserve user-controlled expand/collapse state while browsing.
- [ ] Verify source counts, canonical IDs, subgroup hierarchy, ordering, and deduplication.
- [x] Ensure Adhkar group schedule and time are persisted with the named group through the V2 rule store and projected by the selected date. Exact-head and source-parity verification remain separate gates.

### Milestone C — View cards and reader return
- [x] Replace small Quran rows with large, named, colorful 3D cards.
- [x] Ensure Adhkar groups appear with their chosen group name and the member adhkar render in the dedicated reading cards.
- [x] Preserve the selected plan date, scroll offset, and last-opened Quran target across reader navigation. A named multi-target Quran group is still not implemented.
- [x] Show Quran page progress and a completion check when the target is complete. [ ] Add named multi-target Quran groups and explicit next-item progression.
- [x] Keep prayer accountability and existing completion behavior connected to its V2 progress store. [ ] Complete prayer-time reminder integration.

### Milestone D — Isolation and verification
- [ ] Move superseded authoring UI into an explicit legacy archive only after replacement parity is proven.
- [ ] Keep migration/data compatibility code read-only and covered by tests.
- [ ] Add regression tests for all recurrence modes, mixed group membership, reader return, and progress isolation.
- [ ] Verify phone/tablet, portrait/landscape, RTL, light/dark.
- [ ] APK only after explicit user request; no emulator unless separately authorized.

## 8. Current implementation boundary

The first code pass is on `main`. It changes only the active V2 creation entry points and schedule selectors, plus the first-step group-name dialog. Existing V2 stores and progress/closure systems are unchanged. This is a partial implementation milestone, not device acceptance or a finished redesign.


## 2026-12-26 correction update
- Root cause and correction are recorded in `docs/daily-plan/ADHKAR_GROUP_FIRST_FLOW_CORRECTION_2026-12-26.md`.
- The new-group name dialog now gates the selector; the selector is a single collapsed-by-default V12 tree and the old split mode/destination-group picker is hidden from this path.
- Runtime source confirmed in `MainActivity.kt`: `azkar-encyclopedia-v12.source.json` is imported and installed as the active content package.
- Schedule UI follow-up: Adhkar monthly multi-day selection and independent yearly date; Quran/Prayer independent yearly date are implemented on main. Exact-head CI remains required.
- Exact-head CI verification is pending; device acceptance remains open.


## Implementation audit — 2026-12-27

### Confirmed on main
- The active route is `DailyPlanDashboardV2Screen`, with the three workspaces `إنشاء / عرض / إنجاز`.
- Each creation axis has one action. The dormant two-button `روتيني / غير روتيني` branch was removed from the active axis-card component.
- The schedule choices are presented as `مرة واحدة / يومي / أسبوعي / شهري / سنوي`; weekday/month-day/year-date and optional end-date controls exist. The selected dashboard date is the start date for one-time and recurring entries.
- Adhkar creation asks for the group name first, then uses the V12 source package to select multiple groups, subgroups, and individual records. It writes one user-group identity and V2 plan references without copying canonical dhikr content.
- Adhkar group time, placement, recurrence, and end date are written into V2 rule items and projected for the selected date.
- Quran view uses large colored cards, direct reader launch, page progress, and a completion check. The selected date, scroll offset, and last-opened target are retained.
- Prayer defaults, settings, and custom goal authoring are connected to V2.

### Confirmed gaps
- Quran authoring currently creates one target per editor save. It does not yet create a named Quran group containing multiple surahs/juz/hizb/page ranges.
- The schedule choices share the same recurrence model, but the three editors still duplicate parts of their schedule UI instead of using one shared schedule-editor component.
- Prayer reminders do not yet meet the approved 15-minute pre-prayer plus 30/60/120-minute accountability and post-prayer-adhkar sequence. The current generic V2 scheduled-item reminder uses a 10-minute lead from an item's explicit time; this is not the approved Fard prayer-time reminder service.
- V12 canonical/source/subgroup parity remains unverified while the V12 importer/content tests fail.

### Legacy boundary and why some old entries are not shown
- The V1 dashboard is archived outside Android source sets; it is not an active fallback screen.
- The old unused launch panel containing `إعداد الخطة` and `أنشئ روتينًا أو أضف مهامًا مجدولة` has been archived outside Android source sets.
- V1 records remain in their original store. If a date has old V1 data without a verified migration journal, V2 opens independently and does not display those unverified V1 items. If the legacy diagnostic is corrupt, a staged migration payload is incomplete, or a closure fingerprint mismatches, the date is deliberately fail-closed. The reason is now shown in the V2 screen instead of a generic empty state.
- V11 content remains read-only compatibility for already-saved legacy placements; new Adhkar group authoring uses V12. No V1 dashboard route is reconnected and no historical data is deleted.

### Verification
- Previous exact-main run `52097971973`: Kotlin compilation succeeded after the chevron correction; unit tests then failed in 11 V12 importer/content tests (228 passed, 11 failed). No APK or emulator.
- Latest verification after this audit and the V12/main updates is required. Device acceptance remains pending; no APK or emulator.

## V12 import blocker — confirmed source audit (2026-12-27)

- The bundled V12 JSON was inspected read-only; no JSON change was made.
- Header declares `total_source_records = 388` and `total_unique_items = 395`, while `master_items` currently contains 406 rows; resolving the existing `duplicateOf` aliases yields 395 canonical IDs.
- The importer requires `master_items.length == total_source_records`; it therefore throws before creating the V12 `ContentPackage`.
- Further read-only parity checks found 12 `group_catalog` membership mismatches and 11 subgroup coverage mismatches against `master_items.groups`.
- `MainActivity` catches the import failure and leaves `contentPackages` empty, so the Daily Plan receives `v12SourcePackage = null`; this prevents loading the V12 source picker and can make V12-backed adhkar content unavailable.
- The Daily Plan Adhkar creation card now displays the source-import error rather than silently presenting an empty picker.
- Do not weaken importer validation or alter JSON in this workstream. V12 source reconciliation remains a separate, approval-gated task.
