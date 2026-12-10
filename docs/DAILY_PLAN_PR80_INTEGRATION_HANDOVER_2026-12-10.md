# Daily Plan / Prayer selective integration — handover

**Date:** 2026-12-10  
**Repository:** https://github.com/Mohammedazizhedia/Azkar  
**Integration branch:** `integration/daily-plan-mainline-2026-12-10`

## Source and branch discipline

- The source PR is [#80](https://github.com/Mohammedazizhedia/Azkar/pull/80), which remains open and unchanged.
- PR #80 had diverged from current main. A new branch was created from the post-PR #88 mainline.
- Latest main documentation commit `c4e1f1a99482cc4a1cbb960e96e6e90326ce91da` was merged into the integration branch.
- The transfer is selective: no wholesale merge of PR #80 and no copy of its unrelated Quran publisher/workflow changes.

## Code transferred

- `DailyPlanAlarmScheduler.kt`: deferred reminder persistence/replay, permission/channel availability checks, freshness checks, task-state revalidation, and missed-reminder gating.
- `DailyPlanClosureCoordinator.kt`: grouped Dhikr completion and closure snapshots across every member.
- `DailyPlanDashboardScreen.kt`: grouped routine membership, shared progress, target-change completion refresh, schedule offsets, future-date defaults, copy-to-tomorrow behavior, missed-task list, and prayer-task navigation.
- `DhikrCompletionUndo.kt`: session visibility/undo support.
- `MainActivity.kt`: Daily Plan/session routing and prayer-accountability navigation.
- `PrayerAccountabilityPanel.kt`, `PrayerAutomation.kt`, `PrayerDashboardScreen.kt`, and `domain/prayer/PrayerAccountability.kt`: selected prayer expansion, deferred post-prayer follow-up, missed-prayer history, and related domain behavior.
- Regression tests were added/updated for reminder replay, grouped routines, closure, task progress, session visibility, prayer automation, and prayer accountability.

## Explicit prayer routing completion

A prayer task now passes its `prayerName` through the Daily Plan callback. MainActivity stores the selected prayer and supplies it as `initialAccountabilityPrayer` to PrayerDashboardScreen. PrayerAccountabilityPanel expands the corresponding branch. General accountability entry points pass no selected prayer and retain the normal overview.

## Conflict handling

Three PR #80 MainActivity hunks could not be applied cleanly because they target the old side-curtain category/subgroup/Dhikr UI. They were intentionally skipped because PR #88 already owns the current curtain UI and ordering implementation. No PR #80 curtain code was used to overwrite it.

## Reminder test correction

Previous PR #80 CI run [#48436387839](https://github.com/Mohammedazizhedia/Azkar/actions/runs/48436387839) ran 428 tests and failed two assertions:
- `DailyPlanAlarmSchedulerTest.deferredPlanReminderIsReplayedOnlyWithinItsTwelveHourWindow`
- `PrayerAutomationPreferencesTest.deferredPrayerFollowUpIsReplayedOnlyWithinSixHours`

The fixtures used `now=1,000,000` and `now=2,000,000`, smaller than the 12-hour and 6-hour subtraction respectively. The resulting trigger timestamp was negative, correctly rejected by the production predicate requiring a positive timestamp. The integration branch changes the synthetic `now` to `100,000,000` in both tests. Production replay rules were not weakened.

## Quran / Mushaf preservation

The Quran task-to-reader routing in MainActivity was compared with current main and remains unchanged. The existing reader/offline package flow is preserved; the Mushaf itself was not redesigned. PR #80's Quran catalog/workflow files were not copied because the corresponding Quran integration is already on main.

## Validation and remaining work

- [x] New integration branch based on post-PR #88 main.
- [x] Selective Daily Plan and prayer source transfer.
- [x] Latest main documentation checkpoint synchronized.
- [x] Selected-prayer navigation completed.
- [x] Invalid reminder-window test fixtures corrected.
- [ ] Exact-head CI on this integration branch.
- [ ] Review the final diff and resolve any CI or Kotlin issues.
- [ ] Ask for user approval before merging.

**No APK was built.** No physical-device acceptance is claimed. Application ID, version/build, and signing configuration were not intentionally changed. PR #80 remains untouched; PRs #84/#86 remain open.


## Follow-up CI diagnosis — 2026-12-10

- CI run [48455911091](https://github.com/Mohammedazizhedia/Azkar/actions/runs/48455911091) reached Kotlin compilation and failed in `DailyPlanDashboardScreen.kt:1520`: the selected-prayer callback was invoked without its required `String?` argument.
- Corrected the task click route to pass `task.prayerName`, preserving task-specific accountability navigation.
- Fix commit: `eb6f0a59227daf6b8fe27bf20c412f3fd87d2292`.
- The fix is committed, but a fresh exact-head CI result is still required before merge. Do not treat the previous run as passing.
- APK remains intentionally unbuilt; no device testing is claimed.
