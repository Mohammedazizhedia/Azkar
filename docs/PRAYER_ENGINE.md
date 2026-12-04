# Prayer, Qibla, and Calendar Engineering Notes

Last reviewed: 2026-12-04

## User requirements

- No Google services/SDKs.
- Offline calculation after the user selects the method.
- Supported methods: Egyptian General Authority, Umm al-Qura, Muslim World League, North America, Karachi.
- Standard/Hanafi Asr, high-latitude rules, per-prayer minute offsets, timezone-aware DST.
- Manual city/coordinates and manual timetable; optional location only after explicit opt-in.
- Qibla bearing from coordinates; magnetic compass is a separate sensor/calibration task.
- Hijri date must disclose its convention/source and allow bounded adjustment.

## Current implementation

- Offline solar calculator and configurable method/Asr/high-latitude rules.
- Manual coordinates and timezone; no location permission is requested.
- Per-prayer corrections are now modeled and persisted for Fajr, Dhuhr, Asr, Maghrib, and Isha, bounded to -30..+30 minutes, and exposed in Widget Studio.
- Manual timetable and calculated timetable feed the dashboard widget.
- Qibla true-bearing calculation uses manually supplied coordinates.

## Accuracy and safety boundaries

- Calculated times are estimates until independently cross-checked against official local timetables across seasons, cities, DST changes, and each supported method.
- Do not label calculated output as an official Egyptian authority timetable; the method name identifies the selected angle convention only.
- Do not fabricate missing sunrise/sunset in polar conditions; fail safely and request a verified manual timetable.
- DST is derived from the selected IANA ZoneId. Verify transitions with device timezone changes and date-scoped tests.
- Prayer countdown is best-effort because Android widget refresh scheduling is throttled; do not promise exact per-minute updates.
- Location permission must remain absent until a user explicitly enables location-based setup. Prefer manual city/coordinate setup in the no-Google baseline.

## Remaining

- Optional location provider: Android LocationManager; Huawei HMS location is a separate opt-in integration and must not introduce Google dependencies.
- Licensed/verified city database and city search.
- Official timetable comparison fixtures for Cairo, Alexandria, Zagazig, Aswan, and other latitudes over solstice/equinox and DST boundaries.
- Per-prayer offset tests including invalid chronology after offsets.
- Adhan notification scheduling, audio controls, Doze/reboot rescheduling.
- Magnetic compass sensor, declination handling, and calibration.
- Hijri calendar convention/source and regional disclosure.
