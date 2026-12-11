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


## City presets and timezone consistency — 2026-12-05
- Added offline Egypt city-centre presets to the prayer setup selector; selecting a city fills its coordinates, IANA timezone, Egypt calculation method, and calculated mode. These are approximate city-centre coordinates, not the user's exact location.
- The prayer dashboard and 31-day alarm scheduler now use the saved prayer timezone rather than always forcing the device timezone. This keeps displayed times, countdown targets, and scheduled alarms aligned with the selected city across travel and timezone differences.
- Remaining before acceptance: verify all city presets against official local timetables; add boundary tests for DST/timezone changes, alarm rescheduling after edits and device time changes, notification permissions and DND restoration; validate on the actual tablet.
- No official timetable feed or independently verified authority data has been added. The Egyptian method remains an offline astronomical calculation estimate.


## Official Egyptian reference cross-check — 2026-12-05
A live reference sample was retrieved from the Egyptian Survey Authority prayer-times page (https://www.esa.gov.eg/praytimes.aspx) and corroborated by Egypt's Dar al-Ifta page (https://www.dar-alifta.org/ar/prayer). For Cairo on 2026-12-05, the published times are Fajr 05:04, Sunrise 06:36, Dhuhr 11:45, Asr 14:36, Maghrib 16:55, Isha 18:17.
Using the current offline calculator with the Cairo city-centre preset (30.0444, 31.2357), Africa/Cairo, Egyptian method, and zero offsets yields approximately 05:04, 06:36, 11:47, 14:36, 16:56, 18:18. The sample differences are 0, 0, +2, 0, +1, +1 minutes respectively. A regression test now keeps this sample within a two-minute tolerance; this is a smoke/reference test, not proof of year-round equivalence or official certification.
Do not hardcode a correction from one date. Before production acceptance, collect more dates across the year and more Egyptian cities, investigate systematic Dhuhr/Maghrib/Isha differences, and agree an explicit acceptable tolerance with the product owner. The app must continue to label these as calculated estimates, not official published times.


## Accountability extension — 2026-12-06

- The prayer-time engine remains the single source for prayer times. Accountability uses the existing `PrayerName` enum and selected IANA timezone; it does not introduce a second calculator or hardcoded city/time defaults.
- Daily records are isolated under `azkar_prayer_accountability_v1`, one JSON snapshot per date. The schema is versioned and malformed records surface as storage errors instead of silently resetting the user's history.
- Outcomes are self-reported: not recorded, in congregation, on time, or missed. A missed record can carry a reason and a separately marked make-up state. Changing an outcome clears stale missed metadata.
- Rawatib are recorded as completed rakah counts before/after the relevant Fard. The current default structure totals twelve rakahs (2 before Fajr, 4 before and 2 after Dhuhr, 2 after Maghrib, 2 after Isha); this is a tracking baseline, not a ruling for every school or circumstance.
- Shaf/Witr and Qiyam are separate counts. Analytics aggregate recorded days for day/week/month/year periods and do not infer unrecorded prayer outcomes.
- Post-prayer follow-up is stored separately, disabled by default, and uses a 30-minute default delay when enabled. Per-prayer disable and delay overrides are supported. It is scheduled by the existing rolling seven-day alarm scheduler, including the remaining same-day delay window.
- Android exact-alarm access is not assumed. Existing scheduler fallback remains inexact when the special permission is unavailable; Android documents that exact alarms may be denied by default on fresh installs and recommends graceful fallback. [Android exact-alarm guidance](https://developer.android.com/about/versions/14/changes/schedule-exact-alarms)
- Notification actions record congregation / on-time / not-yet directly; not-yet is excluded from missed counts and finalized on-time percentages. Tapping the notification body deep-links to the Prayer Dashboard and opens the accountability panel expanded. Qualified religious review, persistence instrumentation tests, scheduler tests, and device validation remain open.


## Offline Adhan playback — 2026-12-06
- Android uses a user-selected local audio URI per prayer, with persisted read permission and no network streaming.
- `PrayerAutomationPreferences` stores independent audio enablement, prayer selection, local URI mapping, and playback gain.
- `AdhanPlaybackService` is a foreground mediaPlayback service using alarm audio attributes, audio focus, transient pause/resume, permanent-loss stop, completion cleanup, and a stop notification action.
- The existing `PrayerAlarmScheduler` and `PrayerAlarmReceiver` remain the single scheduling path. Adhan-only prayer selection is scheduled even when prayer notification and smart-silent options are disabled.
- No default recording is bundled; users select local audio they are entitled to use. No system volume override or DND bypass.
- Current-HEAD CI and device verification remain pending; Android implementation does not constitute HarmonyOS-native support.


## Source reconciliation — 2026-12-11

The current source now includes per-prayer local Adhan audio selection/playback and a prayer-accountability follow-up flow, in addition to offline calculation, city presets, manual coordinates, timezone-aware scheduling and Qibla bearing. See `ADHAN_AUDIO_SPEC.md` and `PRAYER_ACCOUNTABILITY_SPEC.md`. The old “remaining Adhan scheduling/audio” bullet above is superseded by the later implementation notes; device acceptance remains open. The current visual is a solar-position arc, not the archived interactive Fajr-to-Isha prayer arc.
