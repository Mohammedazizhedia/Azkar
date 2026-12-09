## Navigation implementation update — 2026-12-09

### Completed in this batch
- A Dhikr task click now opens one unified normal Dhikr list/session containing all Dhikr members selected in that date's plan, rather than only the clicked Dhikr's original category/subgroup.
- Session members are selected by canonical V11 IDs, de-duplicated, unknown IDs dropped, and displayed in canonical source order.
- Existing normal card UI and canonical counter/progress keys are reused. Both system Back and the list toolbar return to the originating plan; the exact date is retained.
- Added JVM tests for source ordering, duplicates, non-Dhikr tasks and unknown IDs.

### Validation and remaining scope
- Branch `feature/daily-plan-dhikr-session-mainline-2026-12-09` was created from current main `38e9312941b46ae9314fe23d3c532cb348081f8e`. The older branch `feature/daily-plan-dhikr-session-2026-12-07` is 33 commits ahead and 394 behind current main; do not merge it wholesale.
- CI is pending. This batch does not complete Issue #24: session-only completion visibility and sequential undo, reminder behavior, missed-task reporting, rollover edge cases and physical device acceptance remain open.
- V11 remains the only bundled Dhikr content source. Prayer, Mushaf/QVP, widgets, bubble and curtain paths are outside this patch.

# Daily Plan — Group and Individual Dhikr Selection

## Daily Plan & Dhikr — merged and CI-validated (2026-12-07)

- PR [#26](https://github.com/Mohammedazizhedia/Azkar/pull/26) was squash-merged into `main` as commit `c5465fa8d71bb7d28f30c59fe90cfbd49384027b`.
- CI run [#1776](https://github.com/Mohammedazizhedia/Azkar/actions/runs/47894715943) passed on the PR merge ref `e819d272644d3e13e84b39d35b64f60928f5a5e0`.
- JVM unit tests: **226 passed, 0 failures, 0 ignored**. Android instrumentation Kotlin sources compiled successfully; instrumentation execution and physical device acceptance were not performed.
- Debug lint: **0 errors, 34 warnings**. Debug APK assembly, signature verification, package ID and version metadata checks passed.
- Delivered artifact: `Azkar_v0.3.0-dev_build10_debug.apk`; package ID `ai.bfb.azkar.debug`; Android versionName `0.3.0-dev-debug`; versionCode `10`.
- APK SHA-256: `e9448689fbfa8face8b0ba28e77692b3751a951f01870c39c25c60e97ef9342a`.
- Version remains **0.3.0-dev / Build 10**; Debug only. No Release APK was built.
- Issue [#25](https://github.com/Mohammedazizhedia/Azkar/issues/25) remains open only for physical phone/tablet acceptance: RTL layout, group switching/restoration, multi-step Undo, date-specific Today/Tomorrow behavior, notifications and permission/exact-alarm behavior.


**Status:** Automated tests and Debug build passed; physical device validation pending  
**Recorded:** 2026-12-06  
**Scope:** Today's plan and Tomorrow's plan

## User requirement
The user must be able to add a whole adhkar group to either today's or tomorrow's plan in one action, while also choosing individual adhkar from within that group.

## Selection experience
1. Show available adhkar groups in a compact, expandable hierarchy.
2. Each group has a clear **Select group** action. Selecting it adds all eligible adhkar in that group to the chosen plan.
3. Expanding a group reveals its individual adhkar with independent checkboxes.
4. The user can select only some adhkar, deselect individual items after selecting the whole group, or select all again.
5. Show the selected-item count and prevent duplicate plan entries for the same dhikr identity and plan date.
6. Apply the same flow to Today and Tomorrow; make the destination explicit before saving.

## Identity and persistence invariants
- Store the stable dhikr ID (dhikrId) in each plan task. Never use visible list position, array index, or current sort order as identity.
- Resolve group selection to the stable IDs of its members when the user confirms selection.
- Reordering a group or its adhkar must not retarget an existing plan task.
- Renaming a dhikr must not break the task link.
- If an item becomes unavailable, retain the plan record and show a safe unavailable-item state; never replace it with the item now occupying the old position.
- Preserve task schedule, reminder lead time, completion state, counter progress, event history, and date-keyed plan history when editing selections.
- Adding/removing items in one date's plan must not mutate another date's plan or historical records.
- Never reset lifetime counter history when a plan task is added, removed, or reselected.

## Acceptance checks
- Add an entire group to Today; all expected dhikr IDs appear once.
- Add an entire group to Tomorrow; Today remains unchanged.
- Select a group, deselect two individual adhkar, and save; only the remaining selected IDs are added.
- Select one individual dhikr without selecting its group.
- Reorder the source group and its items; saved plan tasks still open the exact same dhikr.
- Rename a selected dhikr; its plan task still resolves by ID.
- Attempt to add the same dhikr twice to the same date; no duplicate task is created.
- Existing completion/progress/reminders and daily/weekly/monthly/yearly history remain intact.
- Verify RTL selection controls, touch targets, and compact behavior on phone and tablet.

## Implementation boundary
This document records the requested behavior. It must not be described as implemented or validated until source changes, automated tests, and device checks demonstrate it. No build is authorized by this requirement record.


## Implementation status update — 2026-12-06
- Source implementation is now present in DailyPlanDashboardScreen.kt: expandable main groups and subgroups, multi-group selection, individual inclusion/exclusion, selected count, Select All, and Clear All.
- Each generated task stores Dhikr.id in dhikrId. Same-date merge logic prevents duplicate dhikr IDs and retains non-dhikr tasks.
- JVM test cases have been authored for duplicate prevention, identity stability with reordered input, and Quran/non-dhikr retention.
- Remaining: run tests/compile when explicitly authorized, then physical RTL/touch/navigation/reminder verification on phone and tablet.
- No build was run as part of this implementation.

## Group naming and order controls — added 2026-12-06
- In both Today and Tomorrow, each selected plan group exposes a rename action. Renaming is scoped to the selected date's plan and must not rename the canonical source category or any other day's plan.
- Each group exposes move-up/move-down actions. Moving a group moves all its plan dhikr tasks together and preserves their internal order.
- Rename/reorder must preserve task IDs, stable dhikrId links, current counter progress, completion state, scheduled time, reminder lead time, and all historical analytics/counter events. Quran/non-dhikr tasks must not be dropped.
- Source implementation and JVM regression tests are now authored. Tests and device checks remain pending; no build was run.
- A rename that would collide with another group name is rejected rather than merging the groups implicitly.

## Individual plan task controls — added 2026-12-06
- Each task may have a plan-local display title, scheduled time, and reminder lead edited without changing the canonical adhkar text, stable dhikrId, target count, live counter progress, or completion state.
- Individual dhikr tasks can move up/down within their own group; movement must not change group membership or other groups' ordering.
- Saving an edited time/reminder reschedules upcoming plan alarms. Blank time disables that task's scheduled reminder; reminder lead is constrained to 0–60 minutes.
- Source and regression tests are authored. Tests, compilation, alarm permission/reboot behavior, and physical UI checks remain pending.


## Unified plan and completion behavior — 2026-12-07
- User clarified that selecting parent groups, subgroups, or individual adhkar must produce one organized plan collection; overlapping selection is deduplicated by stable Dhikr ID. Removing a plan entry is reversible plan-membership removal and never deletes source content.
- Today and Tomorrow remain date-keyed independent plans. Tomorrow's date-keyed records naturally become today's plan after local midnight; completion history remains with its date. A save confirmation now explicitly tells the user that tomorrow's plan becomes today's after midnight.
- Plan deep links now carry the selected plan date into the reading flow so a completion can update the correct date's task, including when opening tomorrow's plan.
- Completed items must be restored visibly when the user leaves/reopens a list or enters another group; counter values and event history remain unchanged.
- A bounded in-session undo history (up to 100 completion events) and a persistent visible Undo control are being added so the user can reverse several completed adhkar in reverse order. Snackbar Undo routes through the same action.
- Dhikr toolbar secondary actions are consolidated into a labeled overflow menu to reduce ambiguous crowded icons.
- Implementation is in branch `feature/daily-plan-dhikr-experience-2026-12-07`; source changes are not yet tested, built, merged, or device-validated. Continue with automated regression tests and current-HEAD Debug build before marking any acceptance criterion complete.


## Priority Dhikr and reminder management — 2026-12-07
- Plan items now retain the source's virtue/benefit text and source reference separately from the grouping label.
- Each plan date allows up to two Dhikr tasks to be marked as priority. The limit is enforced when saving the task edit; removing priority frees a slot.
- A global Daily Plan reminder switch and a separate missed-priority-Dhikr reminder switch are exposed in settings. Both are off/on according to explicit stored preferences; missed reminders default off.
- A priority Dhikr with a scheduled time can receive one additional follow-up reminder 30 minutes after its due time if it remains incomplete. Completion updates reschedule/cancel pending reminders. Quran missed-task reminders are intentionally unchanged/out of scope.
- Missed notifications quote the benefit and source exactly as stored, clearly labeling it as the encyclopedia's wording; they do not claim that a spiritual reward has definitely been lost.
- Reordering controls in Dhikr lists and custom-group management are being consolidated into labeled menus instead of persistent paired arrows.
- The top-level background modifier now paints behind system-bar insets before applying safe-area padding; physical phone/tablet verification is still required.
- Current branch head: `a83ceacb5b80db70cb16e252fd1294ae346f8393`. The previous successful Debug build #1740 validated earlier SHA `cbca52bc81b9c5fa710b74d319d79b8b4523817d`, not this later expanded checkpoint. A fresh PR build is required.

## Progress and reminder validation follow-up — 2026-12-07

- The selected plan reports completed, partially completed, not-started, and overdue tasks separately. The overdue count is a subset of unfinished tasks whose scheduled time has passed.
- Today's Dhikr progress is read from the live counter and current target. Historical daily-chart values must use the completion state saved on that date; current counter values are not historical snapshots.
- Historical Quran task progress continues to use the page-visit progress stored for that plan date.
- The seven-day chart is labelled as a completion rate for saved tasks, not a claim about reading time or devotional quality.
- Missed reminders are eligible only when the global plan-reminder switch and missed-Dhikr switch are enabled, the task is a Dhikr task marked priority, it is still incomplete, and the grace-period reminder is still in the future.
- Added unit coverage for progress status classification, historical/current chart behavior, and missed-reminder eligibility. Physical phone/tablet notification delivery and visual acceptance remain a separate device check.

- Current/future/historical plan progress is date-scoped: live counters are used only for today's plan; other dates use the completion state stored with that date's task. This avoids today's counter leaking into tomorrow's plan or historical charts.
