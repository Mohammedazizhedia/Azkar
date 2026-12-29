# Pass 47 — Quran centers implementation record

**Branch:** standalone-quran-app  
**Scope:** host-neutral domain and reusable Compose UI foundation  
**No APK, emulator, device session, or main merge.**

## Implemented contracts

- Concurrent independent study plans: wird, khatmah, hifz and muraja'ah.
- Target types: ayah ordinal range, page, surah, juz and hizb.
- Recurrence: once, daily, weekly, monthly, yearly and selected weekdays, with date bounds and optional preferred time.
- Verified reading events with stable event/session identity; duplicate event IDs and unverified events do not inflate progress.
- Date-scoped plan entries with planned/partial/completed/missed/rescheduled/rest states.
- Hifz mastery, lapse tracking, due-review scheduling and progressive masking session state.
- Tasmee' attempts with private local recording references, exact ayah references and typed mistake records. Text comparison is explicitly assistive-only or unavailable; no tajweed scoring claim.
- Quran topic records, exact ayah links, study collections and separate progress metrics.
- Host-owned repository and calendar/time contracts. The Azkar host must use its existing calendar/time and plan infrastructure; the standalone host supplies its own.

## Implemented engines

- Deterministic recurrence projection.
- Unique verified reading range aggregation.
- Khatmah remaining-page allocation across the remaining schedule.
- Conservative review interval calculation with shorter intervals after a lapse.
- Separate reading, hifz, review and tasmee' statistics snapshot.

## Reusable UI added

- Arabic RTL center dashboard.
- Wird/khatmah plan list with progress and pause/resume callbacks.
- Hifz/revision due queue and mastery overview.
- Tasmee' attempt history with private recording replay/delete callbacks.
- Generic verified content package screen for tafsir, translations, meanings and other datasets.
- Quran topics index and recitation library index.
- Module is wired into androidApp. These are reusable surfaces and typed host callbacks; persistence, navigation wiring and real content/player adapters remain open.

## Verification

The next grouped exact-HEAD workflow is expected to run quran-domain tests, quran-data tests/lint and Android compilation/lint. It is a verification-only workflow: no APK and no emulator.
