# Daily Plan & Dhikr Session — Product and Engineering Specification

**Status:** Approved scope; implementation in progress on `feature/daily-plan-dhikr-session-2026-12-07`  
**Tracking:** [GitHub Issue #24](https://github.com/Mohammedazizhedia/Azkar/issues/24)  
**Content source:** V11 only  
**Scope lock:** Dhikr catalogue/list, daily/tomorrow plan, Dhikr completion/undo, Dhikr reminders and achievement reporting. Mushaf, prayer/Adhan, widgets, backup/sync and unrelated settings are excluded.

## 1. Unified selection and aggregation
- Select an entire main group, a subgroup, or individual adhkar; multiple selections may be combined.
- Resolve each selection to canonical Dhikr IDs and aggregate into one organized list for the selected date.
- Deduplicate strictly by canonical ID, including overlaps between parent groups, subgroups, favorites and custom groups.
- Preserve deterministic source/group ordering; retain the original source-group relationship as metadata for navigation.
- Removing an item removes only its membership in that date's plan. It must not mutate V11, delete the Dhikr, or remove it from its original groups.
- Keep task schedule, reminder settings, current count, target, notes, favorites and personalization intact when a selection is edited.

## 2. Today and Tomorrow
- Today and Tomorrow are independent date-keyed plans, each editable without changing the other.
- Provide a reusable starting preset for common Dhikr groups (morning, evening, after-prayer, daily adhkar/awrad); presets are opt-in and must not silently add unwanted content.
- At local midnight, tomorrow's date-keyed plan becomes today's automatically. Do not copy tasks destructively, reset counters, erase progress, or move unfinished tasks to another date.
- Keep each completion event and plan snapshot attached to its original local date.
- Refresh on app resume and handle device timezone/date changes safely.
- Clearly prompt the user to prepare the next Tomorrow plan after rollover.

## 3. Plan navigation and progress
- Tapping a Dhikr task opens its original main group/subgroup in the normal Dhikr list UI, not a special stripped-down reader.
- Preserve RTL, list order, source details, benefits, normal counter controls and accessibility settings.
- Report planned, completed, partial, missed and unscheduled states distinctly.
- Show overall percentage, completed/planned counts, current count/target, group-level progress and date history.
- Re-showing a completed Dhikr must not erase its actual count or historical completion.

## 4. Completion visibility and undo
- Separate durable counter state/history from temporary list visibility.
- User can choose whether completed cards remain visible or are temporarily hidden during the current open-list session.
- Reopening a list restores all non-trashed Dhikr cards. This is a visibility reset only; counter values, counter event history, and date-plan achievement remain unchanged.
- While a list is open, provide sequential undo for the most recent completion actions. Each undo reverses the matching counter increment, event and plan progress exactly once.
- No completion action may permanently delete a Dhikr or mutate V11. Trash/delete remains a separate explicit workflow.
- Handle rapid increments, repeated completion and undo races without double-decrementing.

## 5. Reminders and missed tasks
- Support per-task enable/disable, scheduled time, lead time and global Dhikr reminder controls.
- Avoid duplicate alarms; refresh schedules after edits, completion, day rollover, timezone change and reboot where supported.
- Respect notification permission, quiet hours and Android scheduling limits.
- Notification deep-links to the relevant plan/task/list.
- Optional missed-plan reminders are user-controlled, rate-limited and written in encouraging language. Never claim guaranteed loss of spiritual reward or benefit.

## 6. Dhikr list controls
- Replace ambiguous up/down arrows with an accessible reorder handle or clearly labelled move menu.
- Give actions meaningful icons and Arabic labels; place secondary actions in a compact named dropdown.
- Keep group title, time and progress readable on phones and tablets.
- Preserve original card presentation and current visual identity.

## 7. Data and migration invariants
- V11 remains the only bundled encyclopedia source.
- Use canonical Dhikr IDs; never use list indices, text equality or visible order as identity.
- Plan membership, counter progress, counter events and session visibility are separate concerns.
- Migrations must be idempotent and non-destructive.
- Preserve user counters, targets, favorites, notes, custom groups, content revisions and personalization.
- Corrupt plan payloads must remain recoverable; do not silently replace them with empty plans.

## 8. Regression and acceptance tests
- Parent + child + overlapping groups produce one task per canonical ID.
- Removing a plan item leaves source content and original membership unchanged.
- Today/Tomorrow changes remain independent.
- Midnight rollover, app resume, timezone change and historical progress.
- Reopening a list restores visibility without changing counts/events/plan progress.
- Multiple sequential undo actions and rapid tap behavior.
- Plan task deep-links to the correct main group/subgroup in normal list mode.
- Reminder deduplication, permission denial, quiet hours, rescheduling and deep links.
- RTL layouts and accessible controls on phone/tablet widths.
- Current-HEAD JVM tests, instrumentation compilation/execution where available, lint and Debug APK build.

## 9. Delivery gates
1. Inspect the current source and tests before edits; do not duplicate existing features.
2. Implement only this scope on the dedicated feature branch.
3. Update Issue #1, Issue #24, both roadmap mirrors, PROJECT_STATE, CHANGELOG, DECISIONS and HANDOVER.
4. Open a PR and wait for successful validation before merge.
5. Physical-device acceptance remains pending until the user tests the Debug APK.
