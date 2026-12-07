# Prayer, Adhan & Qibla — Master Product/Implementation Brief

**Date:** 2026-12-08  
**Status:** Approved requirements baseline for implementation planning; source changes and device acceptance are not implied by this document.  
**Android baseline:** `0.3.0-dev` / build `10` until an explicitly approved build/version change.  
**Primary reference experience:** Athanotify (feature/quality reference only; do not copy protected assets or branding).  
**Widget scope:** Explicitly excluded from this phase. Prayer data contracts must remain reusable by the existing Widget Studio/Glance integration in a later, separate phase.

## 1. Product objective

Deliver a polished, reliable, compact prayer experience built into Azkar: accurate and transparently sourced prayer times, next/previous prayer context, live countdowns, Adhan and notification automation, iqama reminders/countdowns, a trustworthy Qibla compass, location setup that is not restricted to a hard-coded Egyptian city list, and a private date-scoped prayer accountability workflow integrated into the existing Daily Plan.

This is a redesign and completion of the existing prayer domain. Do not create a second prayer calculator, alarm scheduler, settings store, dashboard, or accountability database.

## 2. Non-negotiable scope boundaries

- Reuse the existing prayer calculator, `PrayerDashboardPreferences`, `PrayerAutomationRepository`, `PrayerAlarmScheduler`, `PrayerAlarmReceiver`, `AdhanPlaybackService`, Qibla bearing calculation, and date-scoped accountability repository/engine wherever suitable.
- Preserve the existing app identity, package IDs, user settings, prayer history, audio URI permissions, and all unrelated Azkar/Quran data.
- No Google Play Services or Google location SDK dependency.
- No Widget Studio redesign or widget implementation in this phase. Keep stable, documented data contracts for later widget consumption.
- Do not claim computed times are official. Clearly label calculated times as estimates and expose their calculation method and adjustments.
- Never fabricate prayer times, sunrise/sunset, Qibla heading, audio content, religious rulings, or accountability outcomes.
- Do not silently enable location, notifications, exact alarms, DND access, audio, or background permissions. Explain each permission at the point of use and request only after an explicit user action.
- Android Native is the active implementation. HarmonyOS-native ArkTS/ArkUI behavior must be documented separately; Android services are not proof of HarmonyOS support.

## 3. Current repository baseline and audit findings

The following source exists on `main`:

- `PrayerDashboardScreen.kt`: standalone prayer dashboard, next-prayer countdown, today's prayer list, expandable solar path, week/month timetable, accountability panel, Adhan/audio controls, iqama reminder, smart silent mode and permission status.
- `QiblaCompass.kt`: rotation-vector sensor, display-orientation remapping, geomagnetic declination correction, bearing display and sensor accuracy/calibration guidance.
- `PrayerAutomation.kt`: rolling alarm scheduler, prayer notifications, Adhan dispatch, iqama reminder, smart silent-mode actions, boot/time/timezone rescheduling and diagnostic logging.
- `AdhanPlaybackService.kt`: foreground media playback service with audio focus and stop handling.
- `PrayerAccountabilityPanel.kt`: date-scoped Fard outcomes, congregation/on-time/missed states, missed reasons/makeup flag, rawatib, Shaf/Witr and Qiyam counters, follow-up configuration.
- Existing calculation engine supports Egyptian General Authority, Umm al-Qura, Muslim World League, North America, Karachi, standard/Hanafi Asr, high-latitude rules, per-prayer offsets, manual coordinates and manual timetables.

### Confirmed UX defect to fix

The Qibla section is currently wrapped in a full-width `AzkarGlassSurface`, and `QiblaCompass` itself uses `Column(Modifier.fillMaxWidth())`. The dial is fixed at 216 dp, but its visual container stretches across the available width, creating a disproportionately wide/empty compass panel. Fix the actual parent and child layout, not just the dial drawing:

- Use a compact, centered compass module with a bounded width appropriate to the available window size.
- Remove unnecessary full-width card framing and excessive inner padding.
- Keep the compass dial visually dominant but proportionate (responsive size; do not enlarge it to fill a tablet).
- Put bearing, calibration state and location accuracy in a compact supporting row/stack.
- On wide screens, use a balanced two-column/details arrangement only when it improves density; never stretch the compass graphic or its card to consume empty horizontal space.
- On phones, use a centered compact card/section with normal touch targets.
- Verify portrait/landscape, RTL, font scaling, and tablet window sizes.

### Known functional gaps / validation still open

- Dashboard currently highlights the next prayer, but does not clearly expose the previous prayer and a dedicated live “time since previous prayer” state.
- Iqama is scheduled as a delay after prayer time, but a clear live “time until iqama” state and per-prayer configurable iqama model need a product/UX audit.
- Existing accountability is embedded in the prayer dashboard, not yet a first-class Daily Plan workflow for tomorrow's intended prayers and congregation target.
- Location setup is currently manual coordinates plus hard-coded Egypt city-centre presets. There is no polished online global city search/geocoding flow or optional device-location acquisition flow.
- Adhan currently requires the user to select local audio URIs per prayer. There is no curated in-app catalogue of 4–10 licensed recordings with online preview/download management.
- Smart silent mode uses Android Do Not Disturb access. It must be reviewed for safe entry/exit, Friday profile, manual override and OEM restrictions.
- Source diagnostics and authored tests are not physical-device acceptance. Issue #10 remains open.

## 4. Prayer dashboard information architecture

Organize the screen by user priority, not by implementation history:

1. **Compact top bar:** Prayer & Qibla title, current location label, location status/action, date (Hijri date only with source/convention disclosure).
2. **Current prayer context:** previous prayer and its time/status; current interval; next prayer name/time; live countdown to next prayer. Make the upcoming prayer immediately obvious.
3. **Five-prayer timetable:** Fajr, Dhuhr, Asr, Maghrib, Isha in a compact, aligned list/grid. Highlight the next prayer; mark passed prayers subtly. Sunrise is a solar event, not one of the five obligatory prayers.
4. **Iqama panel:** show configured iqama time/countdown for the relevant prayer when the user enables/configures it. Clearly distinguish an estimated/default reminder delay from an actual mosque iqama timetable. Never imply the app knows a mosque's real iqama time unless the user entered or selected a verified source.
5. **Quick actions:** Adhan settings, reminders, Qibla, location/calculation settings.
6. **Expandable secondary sections:** weekly/monthly timetable, solar path, detailed calculation diagnostics, automation permissions, accountability history. Do not place every setting expanded on initial entry.
7. **Qibla module:** compact and centered; no oversized full-width empty card.

Use a clear hierarchy and compact spacing. Do not wrap every row in nested cards. Avoid 18–20 dp padding repeated at multiple levels. Reuse the app design tokens, RTL rules, typography, theme and accessibility settings. All controls must be functional and persistent.

## 5. Prayer time context and calculations

### Required visible states

- Previous prayer: name, time, and elapsed duration since its time (when meaningful).
- Next prayer: name, exact scheduled local time, and live remaining countdown in hours/minutes/seconds.
- Current prayer interval: state whether the user is between prayer times; do not infer whether they prayed.
- Today's five Fard times and sunrise.
- Tomorrow's next Fajr after Isha, without a midnight gap or stale countdown.
- Optional time until the next configured iqama reminder, clearly labelled as a reminder, not a universal iqama time.
- Source/method label: calculated estimate or user-entered timetable.
- Last calculation/update time and location/timezone context when useful.

Use one clock/time source and the saved IANA timezone consistently for display, countdown, accountability date, and alarms. Recompute on local midnight, timezone change, DST transition, manual time change, location change, and settings changes. Avoid stale remembered dates.

### Calculation setup

Keep and audit:
- Egyptian General Authority, Umm al-Qura, Muslim World League, North America, Karachi, and Manual.
- Standard and Hanafi Asr.
- High-latitude rule and explicit unsupported/polar-condition behavior.
- Per-prayer minute offsets within existing validated bounds.
- Manual verified timetable fallback.
- IANA timezone and daylight-saving behavior.

Egyptian authority comparison must include Cairo, Alexandria, Zagazig, Aswan and other latitudes across winter/summer, DST and seasonal boundaries, with recorded deltas and a declared tolerance. Existing Cairo samples (2026-12-05 and 2026-12-06) are smoke fixtures only; they do not establish year-round official accuracy. Do not tune constants to one sample.

If solar events cannot be computed safely (e.g. polar day/night), show a clear unsupported-calculation state and offer a verified manual timetable. Never manufacture missing times.

## 6. Location setup — multiple methods, not an Egypt-only list

Offer a clear location setup wizard with these independent options:

1. **Use device location:** opt-in only, using Android `LocationManager`/platform providers without Google dependencies. Request foreground location only when the user selects this action. Explain approximate vs precise location and handle denied, disabled, stale and unavailable location states.
2. **Search online for a city/place:** searchable global city/place picker, not a fixed Egyptian dropdown. Search by Arabic or English city/region/country; display disambiguated results and selected coordinates/timezone. Use a compliant geocoding provider with attribution, caching, rate limits, privacy disclosure and a documented fallback. Do not send precise device coordinates to the geocoding provider.
3. **Enter coordinates manually:** latitude/longitude with validation, optional label and IANA timezone selection.
4. **Use a saved location:** allow multiple named saved locations and choose the active one; changing active location recalculates times and reschedules alarms only after confirmation.

Do not silently use the approximate account region as a selected location. Do not hardcode Zagazig or any other city as the user's confirmed location. The selected city-centre coordinate must be labelled approximate; GPS/manual coordinates are more precise.

No network must not break an already configured prayer schedule: retain the last verified selected location and use offline calculation. Online city search is an enhancement, not a runtime dependency for calculating or displaying saved times.

## 7. Adhan and prayer notifications

### User-facing controls

- Master prayer notifications switch.
- Independent enablement for each of the five prayers.
- Pre-prayer reminder lead time, independently configurable where practical.
- At-prayer notification separate from full Adhan playback.
- Full Adhan audio toggle and per-prayer selection.
- Fajr-specific recording/choice where catalogue licensing allows.
- Test preview, stop current playback, selected recording label, download state and storage size.
- Independent volume/gain within the app; never force the system volume.
- Notification sound/vibration controls with a clear explanation of Android notification-channel behavior.
- Optional silent/vibration-only/notification-only profiles.
- Respect Android audio focus, DND, ringer mode and user/system controls; never bypass them.

### Adhan catalogue and downloads

- Provide an initial curated catalogue of **4–5 recordings**, with a hard maximum of **10 featured recordings** in the built-in catalogue.
- Include an online catalogue/browse-more destination for additional choices; the user chooses which recording to download.
- Every recording must have verified source, creator/reciter attribution, license/permission for redistribution, format, duration, file size, language/style label and checksum.
- Do not bundle or stream recordings without a verified redistribution/streaming license. “Free on the internet” does not automatically mean reusable.
- Allow online preview where the source terms permit; downloaded recordings must play offline.
- Downloads need progress, pause/cancel, retry, integrity verification, storage management, remove-download action and safe handling of interrupted/corrupt files.
- Support assigning a recording globally or per prayer; retain the current local-file picker as an advanced/import option.
- No audio URI, private file path or personal location in diagnostic logs.

### Scheduling and reliability

- Reuse the existing rolling scheduler and receiver; do not create duplicate alarms.
- Audit exact/inexact alarms, Android 13+ notification permission, Android 14+ foreground media-playback restrictions, Doze, battery optimization, reboot, app update, date/time/timezone changes, force-stop, permission denial and OEM background policies.
- Explain exact-alarm permission only when needed and provide graceful inexact fallback.
- Reconcile/cancel old alarms whenever settings, location, timezone, selected audio or enabled prayers change.
- Ensure one event per prayer; prevent duplicate audio and overlapping alarms.
- Foreground service must expose a clear stop action and clean up after completion/error.
- Preserve user choices after app restart and upgrade; if provider URI access is lost, show a recoverable reselect action.

## 8. Iqama reminders and Friday mode

### Iqama

- Distinguish Adhan time from Iqama reminder/time.
- Allow per-prayer iqama mode: disabled, delay after Adhan (user-configured), or a manually entered fixed local time where the user knows the mosque schedule.
- Show “remaining until iqama” only when a configured iqama event exists.
- Support a pre-iqama reminder and a configurable post-Adhan delay; never present the default delay as an authoritative mosque schedule.
- Reschedule safely after date/time/timezone/location changes.
- Keep iqama notification separate from full Adhan audio.

### Friday mode

- Dedicated Friday profile, active only on Friday in the selected local timezone.
- Optional Dhuhr/Jumu'ah-specific reminder configuration and user-defined preparation reminders (e.g. before departure); do not assert mosque-specific Jumu'ah time without user input.
- Optional reduced notification profile during the user's configured Friday prayer window.
- Friday mode must not disable Fajr/Asr/Maghrib/Isha reminders unintentionally.
- Clear status, next activation and manual override; no automatic DND changes without permission and explicit enablement.

## 9. Smart silent / quiet profiles

- Offer named profiles such as Normal, Silent at prayer, Vibration only, and Friday profile.
- Default off. Each profile is opt-in and individually configurable by prayer/day/time.
- If using Android DND, request policy access only after the user enables the feature and explains the behavior.
- Snapshot the user's previous interruption/ringer state and restore it reliably at the configured end time, app restart, reboot and cancellation.
- Never overwrite a user manual change made while the profile is active; define and test conflict resolution.
- Provide an immediate manual “restore normal sound” action and visible active-state indicator.
- If permission is unavailable or OEM blocks behavior, show a non-deceptive status; do not claim silent mode is active.

## 10. Qibla accuracy and compact compass UX

- Compute true bearing from the selected coordinates using the existing spherical bearing engine.
- Distinguish true bearing from magnetic/device heading; apply geomagnetic declination correctly.
- Use rotation-vector sensor when available, with display-orientation remapping and lifecycle-safe registration.
- Show sensor availability and calibration quality. Explain figure-eight calibration; never claim high accuracy when the sensor reports unreliable.
- Provide a numeric true-north bearing fallback if the device has no suitable sensor.
- Add a clear alignment state: “اتجه نحو القبلة” / “أنت في اتجاه القبلة” with a documented tolerance and stable hysteresis to avoid flicker.
- Handle tablets, cases/magnetic covers, sensor noise, landscape rotation and low sensor accuracy.
- Keep the compass module compact, centered, responsive and free of unused full-width blank space. Target a bounded dial around 200–240 dp on phones, scaled conservatively on tablets; the parent card should wrap/center around the module rather than stretch to screen width.
- Keep location accuracy/source visible (GPS, selected city centre, manual coordinates) so the user understands bearing precision.

## 11. Daily Plan integration — prayer accountability as scheduled goals

Prayer accountability must become a first-class task type in the existing Today/Tomorrow Daily Plan, not a separate duplicate prayer database.

### Tomorrow plan creation

The user can add a complete prayer routine to Tomorrow in one action:

- Five Fard prayers, each with a target of **praying in congregation (جماعة)**.
- A configurable “first congregation” target/priority where the user means the first congregation at their chosen mosque; do not infer mosque schedules or claim first-jama'ah success automatically.
- The twelve-rakah rawatib baseline as separate, linked tasks:
  - Fajr: 2 before.
  - Dhuhr: 4 before and 2 after.
  - Asr: none in this twelve-rakah baseline.
  - Maghrib: 2 after.
  - Isha: 2 after.
- Qiyam al-Layl as a configurable target.
- Shaf and Witr as separate configurable targets or a combined configurable task; user may choose the structure.
- Optional pre-prayer preparation/leave-for-mosque reminders.
- The user can add/remove/reorder any prayer or sunnah task without deleting the underlying prayer records.

The above rawatib arrangement totals twelve rakahs and is the user's tracking baseline. Religious descriptions and optional school-specific variations require qualified review; do not present this app preference as a universal ruling.

### Completion and accountability

- One source of truth: date-scoped prayer accountability records already in the prayer domain. Daily Plan tasks reference stable prayer/task IDs and the plan date.
- Avoid duplicate tasks when the user selects a whole prayer routine plus individual prayers or sunnah tasks.
- Task statuses: planned, pending, completed, partially completed, skipped/not applicable, and overdue; preserve the user's explicit outcome and never infer worship completion from time, alarm dismissal, app open, or location.
- Fard outcomes remain self-reported: congregation, on-time (not congregation), not-yet, missed, not-recorded. Keep missed reason/makeup state where relevant.
- Rawatib and Qiyam/Shaf/Witr progress is recorded by rakah count; changing targets preserves already completed counts and history.
- The user can mark congregation and first-jama'ah target separately. Do not equate “congregation” with “first congregation”.
- Plan progress must be date-scoped and stable across midnight, app restart, timezone changes and editing Tomorrow after it becomes Today.
- The Daily Plan should show prayer tasks alongside Dhikr and Quran tasks in the same plan surface, with clear category grouping and no duplicated prayer task instances.
- Reminder actions may open the correct prayer/task and record only the outcome explicitly selected by the user.
- Keep analytics honest: no record is not missed; unrecorded items are excluded from success percentages.

## 12. Prayer accountability history and analytics

- Daily, weekly, monthly and yearly summaries for Fard outcomes, congregation, rawatib, Qiyam and Shaf/Witr.
- Separate counts for planned, recorded, in congregation, on time, missed, makeup completed and unrecorded.
- Do not blend Fard and Sunnah totals into one misleading score.
- Allow editing historical records with a visible date context and confirmation for material changes.
- Never delete or silently rewrite historical records during plan changes or location/timezone changes.
- Make all accountability private and locally stored under the existing repository until a separately approved secure backup/sync design is implemented.

## 13. Settings and UX quality

- One organized Prayer Settings area with sections: Location, Calculation, Prayer alerts, Adhan sounds, Iqama, Friday, Quiet profiles, Qibla, Accountability.
- Searchable settings where useful; concise descriptions; meaningful icons; no oversized nested cards.
- Every visible switch/button/slider must have a real persisted effect and clear permission/error state.
- RTL-first Arabic layout with English localization support, dynamic type, touch targets, TalkBack labels, contrast and light/dark themes.
- Responsive layouts for phone and tablet; avoid fixed widths that overflow or full-width modules that waste space.
- Avoid a wall of settings on the main dashboard; advanced configuration is collapsed until requested.
- No widget work in this phase. Do not add widget mockups or claim widget completion.

## 14. Engineering and data safety requirements

- Audit actual current code before changing it. Reuse existing domain and persistence types; propose migrations before any schema changes.
- Keep calculation, scheduling, audio catalogue/download, Qibla sensor, and accountability concerns in clear layers.
- Use stable IDs and date/timezone-aware event keys to prevent duplicate alarms and plan tasks.
- Validate all user input (coordinates, timezone IDs, offsets, delays, audio metadata and file sizes).
- Use cancellation-safe coroutines and lifecycle-aware sensors.
- Keep logs free of precise location, selected audio URI, personal prayer outcomes and private notes.
- Add unit tests for calculation boundaries, previous/next prayer transitions, midnight rollover, iqama countdown, Friday profile, alarm de-duplication, permission fallback, quiet-mode restoration, location provider failure, Qibla bearing/declination and Daily Plan task de-duplication.
- Add instrumentation/UI tests for location permission flow, audio URI persistence, audio preview/stop, notification channels, DND permission denial, screen resizing, RTL, and process death.
- No destructive migrations. Preserve existing prayer history and settings.

## 15. Required acceptance matrix

| Area | Required evidence |
|---|---|
| Layout | Phone + tablet screenshots, portrait/landscape, compact Qibla module, RTL and dynamic font sizes |
| Calculation | Official Egyptian fixtures across multiple cities/seasons + other method sanity fixtures + DST/high-latitude tests |
| Next/previous | Tests at each prayer boundary, midnight and timezone transition |
| Location | GPS opt-in, online city search, manual coordinates, saved-location switching, offline fallback |
| Adhan | 4–5 initial licensed catalogue items, maximum 10 featured; preview/download/hash/offline playback |
| Scheduling | Exact/inexact permission, notifications, Doze, reboot, app update, time/timezone changes, force-stop, OEM behavior |
| Iqama | Delay and fixed-time modes, live countdown, no false mosque-time claims |
| Friday/quiet | Friday-only activation, manual override, DND denial, restoration after interruption/reboot |
| Qibla | Sensor/no-sensor, declination, calibration, landscape/tablet, accuracy disclosure |
| Daily Plan | Tomorrow routine generation, dedupe, Fard congregation target, first-jama'ah separate target, 12 rawatib, Qiyam, Shaf/Witr |
| Data | Existing settings/history preserved; plan edits do not rewrite accountability history |
| Device | Physical Samsung and Huawei MatePad validation; Android version-specific restrictions recorded |
| Build | Authorized current-HEAD CI, debug APK signature/version/hash manifest; no build unless user explicitly authorizes it |

## 16. Execution order

1. **Audit and compact Qibla fix:** reproduce the oversized panel; adjust parent and child constraints; capture phone/tablet before/after evidence.
2. **Dashboard hierarchy:** implement previous/next prayer context, live countdown, compact five-prayer timetable, configured iqama countdown.
3. **Location wizard:** device location opt-in, online global city search, manual coordinates, saved locations, timezone consistency.
4. **Automation reliability:** notifications, Adhan, iqama, Friday profile, quiet-mode restoration and permission state.
5. **Adhan catalogue:** source/licensing verification, 4–5 featured items (maximum 10), preview/download/offline playback.
6. **Daily Plan bridge:** tomorrow Fard congregation targets, first-jama'ah target, twelve rawatib, Qiyam, Shaf/Witr, de-duplication and history-safe completion.
7. **Accountability history and analytics:** separate Fard/Sunnah/night-prayer reporting.
8. **Quality gates:** tests, lint, instrumentation, responsive screenshots, Samsung/Huawei device acceptance.
9. **Only after explicit authorization:** create a new Debug evaluation APK and record SHA/version/build metadata.

## 17. Reference links and existing project tracking

- Prayer implementation validation: [Issue #10](https://github.com/Mohammedazizhedia/Azkar/issues/10)
- Main roadmap: [Issue #1](https://github.com/Mohammedazizhedia/Azkar/issues/1)
- Prayer engine: `docs/PRAYER_ENGINE.md`
- Accuracy reference: `docs/PRAYER_TIMING_ACCURACY.md`
- Accountability spec: `docs/PRAYER_ACCOUNTABILITY_SPEC.md`
- Adhan audio spec: `docs/ADHAN_AUDIO_SPEC.md`

Athanotify is a product-quality and feature-coverage reference only. Wadiget remains the later widget reference; Widget Studio integration is intentionally deferred until the prayer, Quran and Dhikr data contracts are stable.


## Expanded prayer bundle and product roadmap — 2026-12-08

The authoritative execution instructions are now in [PRAYER_MASTER_EXECUTION_PROMPT.md](PRAYER_MASTER_EXECUTION_PROMPT.md). This document remains the concise product requirements reference. Added explicit per-prayer outcome states (congregation, on-time alone, missed, plus neutral states), separate first-jama'ah target, Adhan response, dua after Adhan asking Al-Wasilah, post-prayer canonical adhkar links, twelve rawatib, Qiyam, Shaf/Witr and per-prayer evaluation. Widget Studio remains deferred.
