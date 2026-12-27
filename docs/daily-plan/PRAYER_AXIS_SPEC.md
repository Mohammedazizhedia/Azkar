## Implementation checkpoint — 2026-12-17 (gated preview; verification pending)

- Prayer routine defaults are modeled as 28 stable daily V2 rules and have a separate strict preferences repository.
- Category and per-prayer visibility/enablement controls are connected to the opt-in V2 preview. Visibility filters presentation only; enablement is applied through dated rule revisions.
- `PrayerPlanGoal` now models Nafl/Qiyam/Witr/Custom, rakaat target, optional associated Fard prayer, optional Surah/ayah passage, optional local execution time and notes. V2 rule-store serialization and Android round-trip tests were added.
- The preview editor supports one-time or Daily/Weekly/Monthly selected-days/Yearly goals, optional active-until date, and installed-corpus Surah/ayah validation when the verified Quran package is available.
- This remains a gated preview, not the production dashboard. Exact-head CI and device visual acceptance are pending. No APK, merge or V2 cutover.

---

# Prayer Axis — Approved Product Specification

**Status:** User-approved requirements (2026-12-17); implementation not yet complete.  
**Integration:** Daily Plan V2, PR #124, Draft/unmerged.  
**Safety:** V1 remains production-authoritative. No user data migration, APK, merge, package-ID change, or signing change is authorized by this specification.

## 1. Two connected but separate systems

### A. Prayer inside Daily Plan

The Prayer axis organizes what the user intends to do devotionally during each day. It is not a prayer-times screen.

It supports:
- Automatic routine defaults for the five obligatory prayers and the approved prayer-related recurring acts below.
- User-created routine or one-time worship goals.
- Date-scoped completion and accountability.
- Independent display and achievement/history within Daily Plan V2.

### B. Prayer-time and notification service

This service calculates or reads prayer times, schedules pre-prayer alerts, prayer accountability reminders, adhan playback, iqama reminders and post-prayer adhkar reminders.

It remains a separate workspace/service. It may create or update the relevant date-scoped Prayer-axis state, but it must not become a second owner of Daily Plan rules or progress.

## 2. Default routine prayer plan

The following categories are enabled by default and can be independently shown/hidden or enabled/disabled in settings:

1. The five obligatory prayers: Fajr, Dhuhr, Asr, Maghrib and Isha.
2. Their applicable Sunnah Rawatib before/after prayers, preserving the existing per-prayer counts and semantics.
3. Repeating the adhan and the dua after the adhan.
4. Duha prayer.
5. Night prayer / Qiyam.
6. Shaf and Witr.
7. The applicable post-prayer adhkar bundle, sourced by stable V11 placement references.

Settings must support category-level and, where meaningful, per-prayer visibility/enablement. Hiding an item affects its presentation; disabling a routine prevents future projections. Neither operation deletes historical completion or closed-day snapshots.

The initial defaults must be represented as V2 routine rules or an equivalent V2-native default-template source. They must not be inserted into V1 DailyPlanTask as a shortcut.

## 3. Custom prayer goals

The user can add a prayer goal as either:
- **Non-routine:** one selected date by default, with optional time/due-time.
- **Routine:** Daily, selected weekdays, Monthly selected days/pattern, or Yearly.

A custom goal may include:
- Related obligatory prayer or an independent time period.
- Prayer/action type or a user-defined title.
- Target rakaat count.
- Optional Quran target (Surah, Juz, Hizb, or ayah/page range) using canonical verified Quran references.
- Optional notes and time.
- Active-from/active-until dates for routines.

Custom goals retain stable IDs and date-scoped progress. A one-time goal never becomes recurring unless the user explicitly selects Routine.

## 4. Reminder policy

### 4.1 Before prayer

- Default lead time: **15 minutes** before each enabled obligatory prayer.
- User can change the lead time or disable this reminder in settings.
- Existing explicit user values must be preserved during migration; only a missing preference receives the new 15-minute default.

### 4.2 Prayer accountability reminders

If the user has not recorded an outcome for a prayer, default reminder offsets from the prayer time are:
- +30 minutes
- +60 minutes
- +120 minutes

The reminder sequence ends immediately when the user records a prayer outcome, or when the next obligatory prayer time begins, whichever comes first. It must not send stale reminders after either boundary. The sequence and offsets are configurable in settings.

A prayer outcome is user-confirmed; the app must not claim to detect that the user physically prayed.

### 4.3 Post-prayer adhkar reminders

- The post-prayer adhkar reminder sequence starts only after the user records that the associated prayer was performed.
- Default first delay: **30 minutes after the recorded performance time**.
- If the adhkar bundle remains incomplete, reminders may repeat according to a separately configurable cadence.
- Stop immediately when the relevant adhkar bundle is completed or the next obligatory prayer time begins.
- Keep prayer accountability completion and post-prayer adhkar completion as separate states.

### 4.4 Adhan and iqama

- Adhan repetition/response remains a first-class prayer-related routine item.
- Actual adhan playback and audio selection remain controlled by the existing Prayer Automation settings.
- Iqama reminders remain independently configurable per prayer.
- These controls must not be conflated with the Daily Plan completion state.

## 5. Settings structure

Provide controls for:
- Each default routine category and per-prayer item visibility/enablement.
- Pre-prayer reminder enablement and lead minutes (default 15).
- Accountability reminder sequence enablement and offsets (default 30/60/120 minutes).
- Post-prayer adhkar reminder enablement, first delay (default 30 minutes), and repeat cadence.
- Per-prayer exclusions where applicable.
- Adhan response and playback settings, including selected prayers/audio/volume.
- Per-prayer iqama settings.
- Existing smart-silent and Friday settings, without changing their independent behavior.

## 6. State and timing invariants

- Prayer time is resolved in the configured local timezone.
- Accountability is attached to the local date on which the prayer occurred, including notification flows crossing midnight.
- The next prayer boundary is calculated from the same active prayer-time source and timezone.
- A reminder is valid only while its associated state remains incomplete and its stop boundary has not passed.
- Rescheduling, reboot, timezone changes, manual time changes and notification-permission recovery must not replay stale reminders.
- Repeated alarms must be idempotent and use stable request identities.
- Closing a Daily Plan date freezes its V2 snapshot/history; later rule edits do not rewrite it.
- V1 prayer subtasks and existing accountability data must be preserved losslessly before any migration is considered.

## 7. Closed implementation sequence

1. **Inventory and compatibility:** map all V1 prayer task/subtask types and existing prayer-accountability fields to V2 without data loss.
2. **Domain contracts:** add V2-native prayer action/target metadata, default routine definitions and settings policy.
3. **Persistence:** serialize/read back prayer rules, visibility preferences and reminder policies; retain old preference compatibility.
4. **Create:** implement the Prayer Routine/Non-routine editor and default-template controls.
5. **View:** render prayer tasks by selected date and connect existing prayer accountability states.
6. **Notifications:** implement pre-prayer 15-minute alert, 30/60/120-minute accountability reminders, and post-record adhkar reminder sequence with stop boundaries.
7. **Achievement/history:** aggregate prayer and adhkar progress independently, respecting immutable closed dates.
8. **Verification:** domain tests, Android persistence/alarm tests, exact-head CI, then Huawei tablet and Android phone acceptance.

## 8. Acceptance gates

- All default categories appear on new V2 plans unless disabled/hidden in settings.
- User can create a one-time prayer goal and a recurring prayer goal with target rakaat and optional verified Quran target.
- The prayer-accountability reminder sequence stops on outcome recording or next prayer.
- Post-prayer adhkar reminders start only after prayer completion is recorded and stop on adhkar completion or next prayer.
- Existing V1 prayer subtask data and old preferences round-trip without loss.
- Closed-day snapshots remain immutable.
- Exact-head CI passes before any implementation slice is described as verified.
- No V2 production activation, merge, or APK is implied by documentation or partial code work.

## Implementation audit — 2026-12-27

- [x] The V2 screen seeds the approved prayer-axis default routine through `DailyPlanPrayerRoutineRepository.ensureDefaults`.
- [x] Category and per-prayer visibility/enablement settings are connected to the V2 prayer settings dialog.
- [x] The custom prayer-goal editor supports one-time, daily, weekly, monthly, and yearly schedules; optional time, active-until date, rakaat target, and optional verified Quran passage.
- [x] Prayer goal progress is connected to the V2 date-scoped prayer progress store.
- [ ] The approved 15-minute alert before each obligatory prayer is not yet wired to the five prayer-time events.
- [ ] The 30/60/120-minute accountability follow-ups and their stop-at-outcome/next-prayer boundaries are not yet integrated into the V2 daily-plan reminder scheduler.
- [ ] Post-prayer adhkar reminders do not yet start from the recorded prayer-completion timestamp and stop on adhkar completion/next prayer.
- [ ] Exact-main CI and Huawei tablet/Android phone acceptance remain required.

Important distinction: the generic V2 reminder scheduler currently schedules an explicit `scheduledAt` item with a 10-minute lead. That is not equivalent to the approved Fard prayer-time reminder and accountability sequence above.
