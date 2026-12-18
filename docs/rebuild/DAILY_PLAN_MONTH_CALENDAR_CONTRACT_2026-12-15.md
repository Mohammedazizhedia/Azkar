# Daily Plan month calendar contract — 2026-12-15

## Scope
Platform-neutral month projection contract only. This batch does not add UI, change the V1 dashboard, migrate user data, or activate V2.

## Date evidence rules
- Operational today is supplied by the caller from the configured operational-day resolver; this engine does not infer it from the device clock.
- Today may expose progress only from the date-scoped live ledger.
- A past date may expose progress or achievement only from its immutable closure snapshot.
- A past date without a closure is explicitly unavailable; it must never fall back to today's ledger or current mutable rules to invent history.
- A future date may expose planned-item counts only; completion and achievement fields must remain absent.
- The caller supplies the date facts. The domain engine validates that each source is legal for the date boundary.

## Calendar labels
- Gregorian day is derived from LocalDate.
- Hijri year/month/day are derived through the platform Java Hijrah chronology, with a bounded -2..+2 day adjustment.
- This is a calendar-label conversion, not a religious determination of moon sighting or a replacement for a verified local Hijri calendar provider.

## Closed acceptance gate
- [x] Every Gregorian date in the requested YearMonth is represented exactly once.
- [x] Selected date must belong to the requested month and remains stable at month boundaries.
- [x] Historical closed/unavailable, today-live, and future-planned evidence are separated and validated.
- [x] Future progress is rejected; historical live-ledger evidence is rejected.
- [x] Hijri labels and bounded adjustment are covered by tests.
- [x] Domain foundation exact-head CI #3058 passed on commit `c9bbb216de5de923a542c8e8cb3a9d3f1d6fb557` (run [49544908994](https://github.com/Mohammedazizhedia/Azkar/actions/runs/49544908994)); APK job skipped.
- [x] Add an Android source adapter: immutable historical closure, explicit live-today provider, and explicit V1 future-schedule provider.
- [ ] Exact-head CI must pass for the adapter and revised metric naming.
- [ ] Implement concrete V1 providers and source-boundary tests; UI wiring remains a later gate.

## Guardrails
V1 remains authoritative. No migration writes, V2 read switch, APK, Release build, device acceptance, or PR merge.


## Data-source adapter boundary
- `DailyPlanMonthCalendarDataSource` is a source-selection adapter, not yet a complete live integration.
- Historical dates use `DailyPlanClosureStore`; a missing closure is unavailable.
- Operational today uses `DailyPlanLiveCalendarFactsProvider`, which must be implemented from existing V1/date-scoped live stores.
- Future dates use `DailyPlanFutureCalendarPlanProvider`, which must be implemented from the V1 plan schedule.
- The adapter intentionally does not read V2 rule storage or inert migration staging. Do not wire UI until concrete V1 providers and tests pass.


## Concrete V1 provider implementation (verification pending)
- `DailyPlanV1CalendarProviders` supplies the adapter's live and future provider implementations.
- Live today reads V1 tasks, the date-scoped Dhikr ledger, Quran page progress and prayer accountability. It reuses `DailyPlanClosureCoordinator.createSnapshot` for the exact existing scoring/count semantics and does not persist a closure.
- Future dates combine persisted tasks with generated default adhkar without saving or reading progress. The legacy Quran recurrence is projected only for tomorrow; farther dates are not guessed.
- Exact-head CI #3061 passed for the immediately preceding adapter/source-boundary batch. This provider implementation requires its own exact-head CI and dedicated instrumentation tests before UI integration.


## Dashboard integration and V1 metric refinements (verification pending)
- The Daily Plan dashboard now opens a month-grid dialog with month navigation and date selection; selecting a date returns to the existing selected-date plan view.
- Cell states display historical immutable closure metrics, live operational-today metrics, unavailable-history marker, or future planned-only count.
- Future planned count = unique Dhikr member IDs across tasks + each non-Dhikr task. No implicit prayer items are added without an authoritative future-date source.
- Today's live facts overlay active in-memory session Dhikr counts over persisted daily counts only when the session date matches operational today.
- Exact-head CI for current commit `fc24d500981809de35585928b390d4c1dd6a926d` is pending; device acceptance remains required.


## 2026-12-18 — V2 calendar destination integration
- The V2 destination now exposes the month grid, month paging, and tap-to-select date navigation.
- V2 historical facts are read directly through the V2 archive coordinator; corrupt archive reads remain fail-closed and are not downgraded to an ordinary missing-history marker.
- Today uses the lock-consistent V2 preview when open; future days use only the V2 date projection count. Missing evidence is represented as an explicit unavailable state.
- V1 calendar providers and V1 plan data are not used by the V2 calendar.
- Gregorian and Java Hijrah labels are shown. The V2 screen currently supplies a zero-day Hijri offset; connecting the existing user adjustment preference and completing device review remain open.
- The new V2 month UI includes accessible day-selection descriptions. Exact-head CI and device acceptance remain required.
