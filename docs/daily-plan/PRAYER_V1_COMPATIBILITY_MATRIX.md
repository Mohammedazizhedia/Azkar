# Prayer V1 → V2 Compatibility Matrix

**Source of truth for V1 inventory:** production branch `main`, `DailyPlanDashboardScreen.kt` and the V1 prayer accountability repository/model.
**V2 target:** PR #124, Draft/unmerged.
**Rule:** this is an inventory/mapping contract only. No user-device data has been migrated.

## 1. V1 DailyPlanTask kinds

| V1 kind | Axis | Associated identity | Existing target/progress owner | V2 mapping |
|---|---|---|---|---|
| PRAYER_FARD | Prayer | prayerName = FardPrayer name; prayerSubtask = kind | PrayerAccountabilityRecord.outcome | LegacyDailyPlanTaskPayload retains kind/name/subtask/target; date progress must map to accountability outcome |
| PRAYER_ADHAN_RESPONSE | Prayer | prayerName + subtask | PrayerAccountabilityRecord.adhanResponseCompleted | Retain payload; map progress to separate accountability field |
| PRAYER_WASILA_DUA | Prayer | prayerName + subtask | PrayerAccountabilityRecord.duaAfterAdhanCompleted | Retain payload; map progress to separate accountability field |
| PRAYER_FIRST_JAMAAH | Prayer | prayerName + subtask | PrayerAccountabilityRecord.firstJamaahCompleted | Retain payload; do not discard even if not a default item |
| PRAYER_RAWATIB_BEFORE | Prayer | prayerName + subtask | PrayerAccountabilityRecord.rawatibBeforeCompleted; target from FardPrayer.rawatibBeforeRequired | Retain exact target/name/subtask; progress remains per-date |
| PRAYER_RAWATIB_AFTER | Prayer | prayerName + subtask | PrayerAccountabilityRecord.rawatibAfterCompleted; target from FardPrayer.rawatibAfterRequired | Retain exact target/name/subtask; progress remains per-date |
| PRAYER_POST_ADHKAR | Prayer | prayerName + subtask | PrayerAccountabilityRecord.postPrayerAdhkarCompleted | Retain payload; V2 must keep adhkar completion independent of Fard completion |
| PRAYER_QIYAM | Prayer | prayerName = NIGHT; prayerSubtask = kind | NightPrayerRecord.qiyamRakaat | Retain task metadata; migrate rakaat count to date-scoped prayer progress |
| PRAYER_SHAF_WITR | Prayer | prayerName = NIGHT; prayerSubtask = kind | NightPrayerRecord.shafAndWitrRakaat | Retain task metadata; migrate rakaat count to date-scoped prayer progress |

## 2. V1 PrayerAccountabilityRecord fields

| Field | Meaning | V2 requirement |
|---|---|---|
| date + prayer | Stable local-day/prayer identity | Preserve local date and prayer identity |
| outcome | NOT_RECORDED / NOT_YET / IN_JAMAAH / ON_TIME / MISSED | Preserve as date-scoped prayer accountability |
| missedReason | Reason associated with MISSED | Preserve only when outcome is MISSED |
| makeupCompleted | Makeup completion | Preserve independently |
| rawatibBeforeCompleted / rawatibAfterCompleted | Completed rakaat counts | Preserve separate before/after counts |
| additionalNawafilRakaat | Additional Nawafil count | Preserve; support V2 custom goal linkage without overwriting |
| adhanResponseCompleted | Response to adhan | Preserve independently |
| duaAfterAdhanCompleted | Dua after adhan | Preserve independently |
| firstJamaahCompleted | First-Jamaah goal | Preserve even if the default routine is disabled |
| postPrayerAdhkarCompleted | Post-prayer adhkar completion | Preserve independently from Fard outcome |
| NightPrayerRecord.qiyamRakaat | Night prayer count | Preserve |
| NightPrayerRecord.shafAndWitrRakaat | Shaf/Witr count | Preserve |

## 3. Known gaps / new V2-native concepts

- **Duha:** not present in the V1 DailyTaskKind enum or NightPrayerRecord. Add as a V2-native routine/custom goal; never synthesize it as if it were an existing V1 task.
- **Custom prayer goal metadata:** V1 task data has title/detail/target/time and prayerName/subtask, but no typed verified Quran target associated with a prayer goal. V2 must add native typed metadata for rakaat and optional Quran targets.
- **Performed-at timestamp:** V1 accountability stores an outcome but no exact time the user recorded performance. Post-prayer adhkar reminders must use a new explicit V2 timestamp/state; do not infer it from the prayer timetable.
- **Default visibility/enablement:** V1 selection is passed into createPrayerDailyPlanTasks; it does not provide the approved V2 category/per-prayer visibility and enabled policy. V2 needs its own persisted preferences.
- **Reminder semantics:** existing alarm code schedules one +30-minute accountability follow-up from the prayer timetable. It does not implement the approved +30/+60/+120 sequence, and it must not be reused as the post-prayer adhkar reminder sequence.

## 4. V2-native custom prayer goal metadata

PlanItem.prayerGoal is V2-only and has no lossless V1 field equivalent. It stores:
- Goal type: NAFL / QIYAM / WITR / CUSTOM.
- Required rakaat target (1–200).
- Optional associated Fard prayer.
- Optional canonical Surah number and ayah range.
- Optional local execution time and notes.

Do not encode this metadata into V1 DailyPlanTask detail strings. Keep the typed V2 object intact through rule-store round trips. Validate Surah/ayah bounds against the installed verified Quran corpus before opening a reader. Legacy items without this field remain valid and load with prayerGoal = null.

## 5. Migration invariants

- Keep all nine V1 task kinds and every V1 prayer accountability field readable.
- Preserve stable task IDs, prayerName/prayerSubtask, targets, schedule metadata and date-specific progress.
- Never move completion counts into reusable V2 routine definitions.
- Do not write to V1 as a compatibility workaround.
- Closed-day V2 snapshots are immutable.
- No migration is accepted until mapping, readback, rollback/recovery and device tests prove parity.