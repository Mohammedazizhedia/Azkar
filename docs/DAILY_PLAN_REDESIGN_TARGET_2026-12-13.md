# Daily Plan — Complete Redesign Target (2026-12-13)

**Tracking issue:** https://github.com/Mohammedazizhedia/Azkar/issues/126  
**Status:** Approved product target; implementation not yet complete.  
**Build policy:** No APK/build requested or authorized in this phase. Debug-only remains the future validation policy; no Release output.

This document is the canonical functional target for replacing the current Daily Plan experience. It expands the existing Daily Plan engine and must not create parallel counters, prayer logs, Quran progress, or a second adhkar session implementation.

## Product structure

The Daily Plan landing surface is a full-width, responsive hero panel containing three adaptive cards:
1. **إعداد الخطة** — create and manage the plan.
2. **عرض الخطة** — execute the selected date's plan.
3. **الإنجاز** — detailed accountability and analytics.

A fourth, visually related **تقويم الخطة** panel sits below the three cards. With no personal configuration, show a clear first-use state and guide the user to setup; never fabricate progress.

## Setup model

Setup has three axes: **الأذكار، القرآن، الصلاة**. Every axis supports:
- **روتيني:** a persistent template/rule projected onto every operational day, including future days.
- **غير روتيني:** one-off date entries and recurrence rules for selected weekdays, intervals, dates, or supported Hijri occasions.

Routine edits affect open/future projections only. Closed-day snapshots remain immutable. Non-routine entries never become daily defaults unless explicitly converted.

### Adhkar routine
Three independently configured periods:
- **الصباح:** arbitrary adhkar/groups selected for the morning; not restricted to the source category named “أذكار الصباح”.
- **المساء:** arbitrary adhkar/groups selected for the evening.
- **خلال اليوم:** arbitrary adhkar/groups distributed through the day, with configurable fixed times or intervals and quiet, deduplicated reminders.

Selection supports whole category, subgroup, and individual adhkar, search, multi-select, stable canonical identity, and source/provenance visibility. The product must also expose an explicit personal-adhkar creation path (text, title, default repetition count, benefit, source/authentication metadata when supplied, and category/subgroup). Personal records remain user-owned and must not mutate the V11 encyclopedia. Existing items can be selected without duplicating canonical content.

#
## Universal personal Dhikr library and Quran-to-Adhkar import — CONFIRMED 2026-12-13

Daily Plan does not own Dhikr authoring. **Dhikr creation and organization are global capabilities in the main Adhkar library**; Daily Plan only selects and schedules records from that library.

### Global library model
- Users can create unlimited personal root groups and subgroups, then add, remove, reorder, rename and move Dhikr records between them. Reuse the canonical user-owned group tree/management controller; do not create a second group editor or a Daily-Plan-only Dhikr namespace.
- A personal Dhikr is a durable user-owned content record, not a temporary task. It can have text, optional title, default repetition target, optional benefit/notes, source type, exact source reference and optional authentication/grade metadata. It is editable and reusable anywhere in Adhkar, including Daily Plan, search, selection and widgets where supported.
- Sources include manual authoring, existing in-app content linked by stable canonical ID, Quran import, and externally copied/imported text. Preserve provenance and distinguish verified source metadata from user-entered notes; never imply religious authentication merely because text was imported.
- Keep personal content in a separate versioned user-content repository. Never mutate, rewrite or append user content into the packaged V11 encyclopedia. Group membership references stable content IDs; deleting a group must not delete its Dhikr records. Deleting a personal Dhikr must use the existing safe trash/recovery semantics and warn about its group/plan references.
- Existing encyclopedia Dhikr should be linked by canonical ID rather than copied. Avoid duplicate records while allowing the same content to appear in multiple groups/placements when the user intentionally chooses that organization.

### Quran → Adhkar export/import
- From the Mushaf, the user can select one ayah, multiple ayat, or a contiguous ayah range and invoke **أضف إلى الأذكار**. This is a content action available outside Daily Plan; it must not be confused with Quran reading goals or Quran wird scheduling.
- The destination step lets the user choose an existing root group/subgroup or create a new group/subgroup without leaving the flow.
- For multiple selected ayat, offer two explicit outcomes: **كل آية كذكر مستقل** or **جمع الآيات في ذكر واحد**. Preserve selection order and exact verse boundaries.
- Import only the exact Arabic text delivered by the installed verified Quran package (including Uthmani script/diacritics/marks); do not reconstruct, normalize, paraphrase, truncate or retype it. Store stable Quran identity (surah number/name, first and last ayah numbers, and individual ayah references), source/package edition and attribution required by that package. Keep a provenance link to the Quran source while storing a user-owned content snapshot so the record remains available offline.
- User may add an optional display title, benefit/notes and repetition target after import. Imported Quran text itself is read-only in the personal record; editing the wording requires creating a separate manually authored record and must not be presented as Quran text.
- Reject import if exact source text or required package provenance is unavailable or inconsistent. Do not fall back to generic text, translation, tafsir or an unverified source. No network is required when a verified offline package is installed.
- After save, the new record appears immediately in the selected group and the global Adhkar library, is searchable/selectable in Daily Plan, and can be used by the normal counter/session flow without a parallel counter. Returning to the Mushaf restores the previous page and reading position.

### Acceptance gates
1. Create a personal group/subgroup and personal Dhikr from the global Adhkar library; close/reopen the app and verify durable persistence.
2. Add an existing canonical Dhikr to multiple groups without duplicating its content or counter identity.
3. Import one Quran ayah, a multi-ayah selection and a range; verify both separate-item and combined-item outcomes, exact Uthmani text, order and complete provenance.
4. Verify destination selection supports existing/new root and subgroup; verify Mushaf page/scroll context is restored after export.
5. Verify imported records work in normal Adhkar search, selection, counting and Daily Plan while V11 and the Quran package remain byte-for-byte unchanged.
6. Verify edit/delete/trash/recovery behavior, references from groups and plans, offline operation, corruption recovery and schema migration.

## Quran routine and scheduled entries
Support only real target types available from the current Quran domain: surah, ordered surah list, juz, hizb, page/range. Set target, order, time and reminders. Use QuranWirdEngine and the current reader progress source; never create a competing page counter. Quran display lists the selected day's surahs/targets. Selecting one opens the Mushaf at that target; Back restores the same date and Quran task list, allowing the next target to be opened without losing context.

### Prayer routine and scheduled entries
Display the five fard prayers as clear separate groups/cards, with expandable subtasks according to the approved prayer model: adhan response and wasila dua; fard; congregation/on-time/late/missed states; rawatib before/after; post-prayer adhkar; and optional Duha/night prayer tasks. Keep fard, sunnah and adhkar as distinct records. No entry/no log is neutral and must not imply non-performance. A missed prayer is not counted as on-time performance.

## Plan execution
Selecting **الأذكار** shows the selected date's three periods (morning/evening/during-day). It may highlight or suggest the period appropriate to current local time, but must retain explicit user choice and must not launch a session without a user action. A selected period opens the existing normal adhkar list/session with the same cards, counters, progress, benefits, source, ordering, gestures and focus behavior. Return restores the period selector and date.

Selecting **القرآن** shows the selected day's Quran tasks. Opening a surah/target enters the existing Mushaf; Back restores the exact date/task list and position. Selecting **الصلاة** shows the five fard groups and their independent subtasks with deep links to existing prayer flows.

## Progress and accountability
A unified progress view aggregates exactly the configured plan items while reading each axis from its current source of truth.
- Adhkar show two separate units: **number of adhkar** and **number of repetitions**. For each period and overall, show selected/completed adhkar (e.g. x/25) and completed/target repetitions (e.g. y/180), plus remaining values. Do not confuse completion of one dhikr card with completion of its repetition target.
- Break down morning, evening and during-day separately, then total adhkar.
- Prayer details show each fard and each selected subtask's recorded state; never infer from missing data.
- Quran shows target/surah and page/unit progress from the current Quran engine.
- Include overall progress, axis ratios, daily/weekly/monthly/yearly trends and historical records.
- Existing default weights (45% prayer / 30% adhkar / 25% Quran) remain configurable and normalized over active axes; do not silently present them as immutable religious weighting.
- No double counting, silent reopening, or retroactive mutation of closed days.

## Plan calendar
The calendar is dedicated to the Daily Plan. Every date projects the routine template plus matching scheduled rules plus explicit date overrides, with source labels. Selecting a date displays that exact combined plan. Support one-off dates, selected weekdays (e.g. Surah Al-Kahf every Friday), weekly/biweekly/monthly recurrence, date ranges and supported Hijri recurrence. Editing asks whether to change one date or the rule/future occurrences. Cancelling a future rule must not erase historical records.

## Operational day boundary setting
Expose three selectable day-boundary modes, but preserve the decision ambiguity until explicitly resolved:
1. **المغرب → المغرب:** new operational day begins after today's Maghrib and closes at the next Maghrib; the Maghrib-to-Isha interval belongs to the new day. Thus Friday begins at Thursday Maghrib.
2. **الفجر → العشاء:** this wording was in the latest request; the attribution/closure of the interval after Isha until midnight (and whether closure is at Isha or next Fajr) needs a product decision before implementation.
3. **منتصف الليل → منتصف الليل.**

Prior conversation on 2026-12-10 explicitly confirmed the three choices midnight/Fajr/Maghrib; a separate earlier preference was Isha-to-next-Maghrib. Do not silently replace these with Fajr-to-Isha semantics. Record the ambiguity and settle it before boundary-engine code. Use the app's saved local prayer timetable/timezone, handle prayer-time recalculation and timezone changes safely, and prevent duplicate closure or lost tasks.

## Architecture and safety
- Keep DailyPlanStore, PrayerAccountabilityRepository, existing adhkar counters and QuranWirdEngine as sources of truth.
- Introduce distinct concepts for persistent RoutineTemplateRule, ScheduledRule, DateOverride, date-specific DailyProjection and immutable ProgressSnapshot/Closure.
- Stable IDs for rules/tasks/content; canonicalContentId prevents duplicate content while preserving placement/source provenance.
- New-day recurrence resets task completion state, not the lifetime/history counters. Never copy yesterday's completion into a new day.
- Full Offline, no mandatory Google services, RTL/LTR, Arabic/English, phone/tablet responsive layouts, TalkBack, scalable type, reduced motion and accessible contrast.
- Corrupt storage must remain recoverable; never silently turn malformed data into an empty plan.
- Protect application ID, signing, VERSION, BUILD_NUMBER, user data and counter semantics.

## Acceptance gates
1. Create/edit/remove routine adhkar periods; verify across multiple dates.
2. Select existing items and create/edit personal adhkar without modifying V11.
3. Schedule one-off, every Friday, selected weekdays and supported Hijri occurrences.
4. Verify date projection combines rules and overrides without duplicate items.
5. Launch adhkar session through the normal UI and preserve date/return context.
6. Open Quran targets in the Mushaf and restore the exact task list after Back.
7. Verify prayer task structure and source-of-truth state.
8. Verify adhkar card count and repetition count independently.
9. Test all day-boundary modes around Maghrib, Fajr, Isha and midnight, including timezone changes.
10. Verify immutable closure, no lost progress, no duplicate counts, corruption recovery and backward compatibility.
11. Unit/integration/storage failure tests and exact-head CI; only later, if explicitly requested, Debug APK and real-device acceptance on Huawei MatePad 2023 and Android phone.
12. Do not close the initiative or report Done until all gates pass.

## Execution instruction
Treat this as one integrated product initiative with parallel internal workstreams: domain/data model; routine and recurrence engine; calendar/date projection; adhkar/prayer/Quran adapters; setup/execution/progress/calendar UI; analytics; testing and optimization. Audit current files, call sites, stores, preferences and closure records before changing code. Design a backward-compatible migration before any data mutation. Update ROADMAP, PROJECT_STATE, TASK_TRACKER, CHANGELOG, HANDOVER and DECISIONS after each coherent batch. Do not build an APK, produce Release, merge a PR, or alter app identity/data without explicit authorization.


## Operational day boundary setting — CONFIRMED 2026-12-13
Three fixed choices:
1. **Midnight → midnight:** 00:00 to the next 00:00.
2. **Fajr → next Fajr:** starts at today's Fajr and ends at the following day's Fajr. The entire period after Isha until the next Fajr remains part of the same operational day; Isha is not the closing boundary.
3. **Maghrib → next Maghrib:** starts after today's Maghrib and ends at the following Maghrib. The Maghrib-to-Isha interval belongs to the new operational day.
Use the app's local saved/calculated prayer timetable and timezone; handle timetable recalculation and timezone changes without duplicate closure or lost tasks.



## Personal Dhikr library and Quran export implementation — 2026-12-13

- Personal Dhikr is a global user-owned library, independent from the immutable V11 encyclopedia package. Users can author a manual Dhikr or enter an external source and locator, benefit/notes, authentication note, and default repetition count; they can edit their records later.
- Personal records are surfaced as a unified "أذكاري" collection and are available to the existing group-management selector. Group membership references the stable personal record ID, so a record can be referenced by more than one group without duplicating its content or counter.
- Mushaf has a separate explicit multi-ayah selection mode. Tap/select multiple ayat across pages, then export as one personal Dhikr record. Existing ayah long-press share and word-study gestures remain intact.
- Quran export is built only from the installed checksum-validated offline Quran package; preserves exact Uthmani strings, ordered ayah references, riwaya, package ID/version, source and license attribution, and payload SHA-256. Quran-derived wording is read-only; title, notes and repetition target can be edited.
- After export, choose an existing user group or leave the record in the general personal library. If the group store cannot be read, the record remains safely in the general library and the error is shown.
- No personal-record delete/archive UI yet. User-created groups are currently managed from Settings and are not yet all exposed as first-class drawer destinations; this remains an integration item.
- The existing encyclopedia and its source package remain untouched. No counter is cloned when a record is placed in multiple groups.
