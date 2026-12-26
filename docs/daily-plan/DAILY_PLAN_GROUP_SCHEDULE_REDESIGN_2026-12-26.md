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
- [ ] Run exact-head Kotlin compilation, unit tests, Android test compilation, and lint.

### Milestone B — New group-first authoring
- [x] Replace the remaining legacy-shaped Adhkar picker states with one explicit group-first flow (new-group creation path; legacy controls remain edit-only).
- [x] Support combining multiple existing groups, subgroups, and individual V12 adhkar in the same named group.
- [x] Make all encyclopedia sections and subgroups collapsed initially; preserve user-controlled expand/collapse state while browsing.
- [ ] Verify source counts, canonical IDs, subgroup hierarchy, ordering, and deduplication.
- [ ] Ensure schedule and time are persisted with the named group and projected into the correct dates.

### Milestone C — View cards and reader return
- [ ] Replace small Quran rows with large, named, colorful 3D cards.
- [x] Ensure Adhkar groups appear with their chosen group name and the member adhkar render in the dedicated reading cards.
- [ ] Preserve plan date, selected group, scroll position, and item selection across reader navigation.
- [ ] Add completion ring/check and next-item flow for Quran targets.
- [ ] Keep prayer accountability and its existing completion behavior intact.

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
