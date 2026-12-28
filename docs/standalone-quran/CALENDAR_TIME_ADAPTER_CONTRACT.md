# Calendar and Time Adapter Contract

## Status
Gate 0 architecture finding. Contract approved for implementation; no calendar code has been extracted or changed yet.

## Source audit — existing Azkar implementation
The existing app already has a single set of date/time services that the integrated Quran feature must consume:

- Operational day: `DailyPlanOperationalDate.kt` exposes `currentDailyPlanOperationalDate(context, instant)` and `resolveOperationalDateForMode(...)`. It reads the saved `OperationalDaySettingsRepository` mode and the saved prayer-dashboard timezone. Supported boundaries are midnight, Fajr, or Maghrib through the domain `OperationalDayResolver`.
- Hijri display/calendar: `IslamicCalendarDialog.kt` uses `IslamicCalendarEngine` and the saved prayer settings/timezone. The engine uses `HijrahChronology`; the user's existing correction is persisted by `IslamicCalendarPreferencesStore` in `azkar_islamic_calendar_v1`, constrained to -2..+2 days.
- Daily-plan month calendar: `DailyPlanV2MonthCalendarDataSource` uses the selected date, operationalToday, timezone, current plan projection, and immutable historical closure snapshots.
- Schedule recurrence: `DailyPlanRules.kt` evaluates once/weekly/monthly/yearly recurrence against a selected `LocalDate`; it does not invent a second calendar.
- Quran schedule authoring: `DailyPlanQuranRuleEditorDialog` uses `LocalDate` and `LocalTime`; `DailyPlanQuranRuleRepository` validates scheduled time and writes into the existing V2 rule store.
- Reminders: `DailyPlanAlarmScheduler` resolves the shared operational date/timezone, reads the same V2 projections and schedules existing local reminders.
- Quran session identity: `QuranPlanSessionContext` carries the selected date, projection ID, source item ID and exact page range; V2 progress is keyed by projection ID.

## Azkar host — mandatory behavior
1. Do not create a Quran-specific calendar screen, date engine, Hijri offset, operational-day preference, timezone preference, or reminder scheduler.
2. For "today"/operational-date decisions, delegate to the existing Azkar operational-date resolver.
3. For date selection and Hijri display, reuse the existing Azkar calendar UI/engine and the existing saved correction.
4. For recurring awrad/khatma/memorization/revision plans, store rules in the existing plan date/rule contract and project them through the existing V2 coordinator.
5. For scheduled notifications, register through the existing Azkar daily-plan reminder infrastructure; do not schedule duplicate Quran alarms.
6. Keep Quran target/progress/session identity in Quran-specific contracts, but use the date and projection supplied by the Azkar host.
7. Opening the Mushaf must not create completion. Only explicit verified reading/session progress updates the existing date-scoped Quran progress ledger.

## Standalone host — mandatory behavior
- Must work without Azkar installed, running, or linked.
- Supplies a separate `StandaloneCalendarTimeAdapter` and independent local settings/database/notification schedule.
- Its user-facing date/time behavior may reuse a shared extracted calendar component only after the component is genuinely host-neutral and has no Azkar preferences, prayer repositories, navigation, or Android application identity dependencies.
- Standalone's own date correction and timezone settings remain separate from Azkar's settings.

## Shared interface boundary (design target)
Keep the interface in a host-neutral Quran/domain contract; implementations live in each host:
- `todayOperationalDate(now: Instant): LocalDate`
- `selectedCalendarDate(): LocalDate` / date selection is a host UI concern
- `formatCalendarDate(date: LocalDate): CalendarDatePresentation`
- `scheduleReminder(request: ReminderRequest): ReminderHandle`
- `cancelReminder(handle: ReminderHandle)`
- `zoneId(): ZoneId`

The interface must not expose Azkar classes, SharedPreferences keys, prayer settings models, Compose UI types, or AlarmManager types to the reusable Quran core.

## Acceptance tests
- Azkar Quran awrad uses exactly the date selected in the existing Azkar calendar and the same Hijri correction.
- Fajr/Maghrib operational-day boundaries match Azkar for the same instant, saved prayer settings and timezone.
- V2 recurrence/projection and closure rules are identical for Quran items and other plan axes.
- Quran reminders appear once through the existing scheduler; no duplicate alarm is registered.
- Standalone date selection and reminders work with Azkar absent and never read Azkar preferences.
- Timezone changes do not rewrite historical completion instants.
- Migration preserves existing Quran date/projection progress without marking a page-open as completed.
