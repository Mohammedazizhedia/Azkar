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
- [ ] Exact-head CI must pass before this batch is marked verified.
- [ ] Android data adapter must resolve facts from closure snapshots, today's Dhikr/Quran/task ledgers, and future rule projections; UI wiring remains a later gate.

## Guardrails
V1 remains authoritative. No migration writes, V2 read switch, APK, Release build, device acceptance, or PR merge.
