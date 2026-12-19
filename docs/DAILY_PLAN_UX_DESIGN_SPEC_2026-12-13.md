# Daily Plan — UX / Visual Design System (2026-12-13)

**Canonical functional target:** `docs/DAILY_PLAN_REDESIGN_TARGET_2026-12-13.md`  
**Tracking:** Issue #126  
**Scope:** Design definition for the four connected surfaces. This is not a completion claim.

## Design direction

A calm, premium Islamic productivity experience: Spiritual Futurism, restrained emerald surfaces and champagne-gold accents inherited from the app palette, clear Arabic hierarchy, compact cards, subtle depth, generous readable content, and no oversized header/footer. RTL is the primary layout; LTR must mirror correctly. All color comes from `Palette` / design tokens, never new hard-coded component colors.

Use one consistent card language: 18–28dp corner radii, thin accent borders, restrained surface tonal elevation, compact metadata, clear iconography, and visible touch targets. Avoid excessive glass blur, ornamental clutter, decorative charts, and fake progress.

## Navigation model

Four destinations are persistent and visually equal in importance:
1. **إعداد الخطة** — Build
2. **عرض الخطة** — Run
3. **الإنجاز** — Progress
4. **تقويم الخطة** — Calendar

The landing panel is an overview, not a substitute for the four destinations. On phone, cards stack in a compact two-plus-one layout; on tablet, use a balanced three-column row. Calendar remains a distinct wide card. The empty state prioritizes setup and suppresses percentages, charts, and zero-value progress decoration.

## 1. Landing / Overview

- Header: “مسارك اليومي”, selected operational date and a compact progress capsule.
- If no active plan: one explanatory empty-state row and highlighted “إعداد الخطة”; do not show a 0% success-style indicator.
- If a plan exists: overall progress bar and completed/total item count.
- Three destination cards with icon, title and one-line purpose.
- Separate full-width calendar entry with recurrence/exception explanation.
- Date controls remain accessible without consuming a large vertical header.

## 2. Build / Setup

A three-axis workspace: **الأذكار | القرآن | الصلاة**. Each axis has two modes: **روتيني** and **مجدول**. Use a compact top-level segmented selector, then contextual content; do not put all settings into one long form.

### Adhkar
- Three period cards: الصباح، المساء، خلال اليوم.
- Each period expands into selection and scheduling controls.
- Selector hierarchy: category → subgroup → individual Dhikr; search, multi-select, selected-count summary, source/provenance, and explicit remove/reorder.
- During-day scheduling supports fixed times or interval distribution with deduplicated quiet reminders.
- Personal Dhikr creation is routed to the global library, not a duplicate Daily Plan authoring system.

### Quran
- Target type selector: سورة، مجموعة سور، جزء، حزب، صفحة/نطاق صفحات.
- Selected targets appear as reorderable compact rows with target, time and reminder.
- Opening a target uses the existing Mushaf; Back returns to the same plan date and target list.

### Prayer
- Five independent Fard prayer cards.
- Each expands into separately typed tasks: adhan response/wasila, fard, congregation/on-time/late/missed, rawatib, post-prayer adhkar, and optional Duha/night prayer.
- No entry is neutral; absence of a record is never styled as failure.

### Routine / Scheduled editor
- Routine rule: active from/until, enabled state, selected periods/items.
- Scheduled rule: one date, selected weekdays with interval, monthly date, or supported Hijri event when a trustworthy source is wired.
- Date-only exception editor: add/remove/disable rule for this date only.
- Editing a recurring occurrence must ask: this date only, or this and future occurrences.
- Rule source and recurrence summary are always visible.

## 3. Run / Daily execution

A date-first execution view with three axis cards:
- **الأذكار:** three period cards; selecting a period opens the existing normal Dhikr list/session. Never auto-start a counter session.
- **القرآن:** selected target list; open the current Mushaf at the requested target; preserve date, list, selected item and scroll/reader context on return.
- **الصلاة:** five prayer groups with expandable subtasks and deep links to existing prayer flows.

Each task row shows title, scheduled time, source (routine / scheduled / date override), and only the progress that its real source of truth provides. Reorder and edit actions are contextual, not always-visible icon clutter.

## 4. Progress / Accountability

- Overview first: overall progress and separate axis ratios.
- Adhkar metrics must show two distinct units:
  - completed Dhikr cards / selected Dhikr cards;
  - completed repetitions / target repetitions.
- Break down morning, evening and during-day before presenting the combined total.
- Prayer: per-fard and per-subtask recorded state; neutral when no record exists.
- Quran: target/unit/page progress from the existing Quran progress source.
- Time ranges: day, week, month, year; historical list opens immutable daily snapshots.
- Weight settings are configurable and normalized across active axes; never imply religious scoring authority.

## 5. Calendar

A dedicated month grid, not a generic date-picker dialog. Each day cell can show restrained indicators for routine, scheduled occurrence, date override, and closure. Selecting a date opens its projected plan and source breakdown. Month navigation and “اليوم” are persistent. A side/detail panel on tablet and bottom sheet on phone show the selected date's items. Closed days are visibly read-only.

## Interaction and accessibility

- RTL-first layout, correct mirrored navigation, Arabic numerals formatting preference respected.
- Touch targets at least 48dp; scalable text; TalkBack labels for icons and chart values.
- Do not encode status by color alone.
- Use reduced-motion-friendly transitions; no auto-advancing carousels.
- Tablet: content max-width and two-pane calendar/detail where space permits.
- Empty, loading, read-error, corrupt-data, closed-day and no-permission states must be designed explicitly.
- Keep all mutations behind explicit save/apply actions; cancel discards draft edits.

## Data and behavior constraints

Use the canonical functional target and existing sources of truth. No parallel Dhikr counter, prayer log, Quran page counter or closure store. Daily projection is read-only composition of rule definitions and date overrides. Completion belongs to date-scoped operational state; routine edits never mutate closed snapshots. Keep the three confirmed operational day modes: midnight→midnight, Fajr→next Fajr, Maghrib→next Maghrib.

## Delivery sequence

1. Landing panel visual foundation (current batch).
2. Dedicated Build workspace and routine/scheduled editors.
3. Run workspace with period and axis routing.
4. Progress dashboard with correct independent units.
5. Dedicated Calendar with projection/source details.
6. Wire V1 legacy payload/date progress migration without data loss.
7. Exact-head CI and acceptance gates; no APK or merge in this design phase.

A visual component is not “finished” until it is connected to the real rule/projection stores and passes the functional acceptance gates in Issue #126.
