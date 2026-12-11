# Prayer Accountability — Integration Specification

**Date:** 2026-12-06  
**Status:** Source implementation started; build, tests, and device validation pending.

## Scope

Integrate prayer accountability into Azkar's existing Prayer Dashboard and prayer engine. This is not a second app or a replacement prayer calculator.

## Architecture boundaries

- Existing prayer times remain owned by `domain/widget/PrayerTimeCalculator.kt` and `PrayerDashboardPreferences`.
- Existing alarm ownership remains in `PrayerAutomation.kt` and `PrayerAlarmScheduler`.
- Accountability domain: `domain/prayer/PrayerAccountability.kt`.
- Local persistence: `data/prayer/SharedPreferencesPrayerAccountabilityRepository.kt`.
- UI: `PrayerAccountabilityPanel.kt`, embedded in `PrayerDashboardScreen.kt`.
- Daily snapshots are isolated by date and persisted under `azkar_prayer_accountability_v1`. They do not rewrite other preference namespaces.

## Fard outcome model

Each of the five obligatory prayers may be:
- Not recorded
- Explicitly not yet prayed (pending, not counted as missed)
- Performed in congregation
- Performed on time
- Missed

These are self-reported states. The app does not infer a state or issue a religious ruling. A missed record may include a structured reason and a separate make-up completion flag. Free-text notes are intentionally excluded until the app's encrypted personal-notes storage is available. Changing the outcome clears stale missed metadata.

## Sunnah and night-prayer tracking

- Rawatib are tracked as rakah counts before/after each relevant Fard, bounded by the default twelve-rakah structure: 2 before Fajr, 4 before and 2 after Dhuhr, 2 after Maghrib, 2 after Isha.
- Shaf/Witr and Qiyam are separate counters.
- These defaults are a tracking convention, not a claim that every school or circumstance has identical rulings. Religious content requires qualified review.

## Follow-up reminders

- Disabled by default; default delay is 30 minutes when enabled.
- Supports per-prayer opt-out and optional delay override.
- Uses the existing seven-day rolling scheduler and the selected IANA timezone.
- The same-day reminder is scheduled if prayer time has passed but the configured delay remains in the future.
- Exact-alarm access is not assumed. The existing scheduler uses its inexact fallback when exact access is unavailable.
- Notification body tap opens the Prayer Dashboard with the accountability panel expanded. Three one-tap actions record congregation / on-time / not-yet in the scheduled local-date record. Not-yet is not a missed prayer; users must explicitly mark missed in the panel.

## Analytics

Day/week/month/year summaries aggregate saved daily records. Unrecorded Fard slots are excluded from outcome percentages. The app does not convert missing entries into missed prayers.

## Remaining work

1. Add notification action buttons and direct navigation to the accountability panel.
2. Add persistence and scheduler tests, including process death, same-day delay, timezone changes, notification permission denial, and exact-alarm denial.
3. Review religious wording and school-specific settings with qualified sources.
4. Validate accessibility, RTL, tablet layout, and behavior on supported devices after an explicitly approved build.

## Validation status

The domain tests are authored but not run. No Gradle build, CI, APK/ZIP, instrumentation, or physical-device validation was performed for this integration batch.

## Widget integration

- The prayer, Qibla, selected-text, and linked-dhikr widget capabilities remain in the existing Glance widget system.
- Added a dedicated `PRAYER_ACCOUNTABILITY` element and a `prayer-accountability` template. It reads the same date-scoped repository and shows Fard recording, congregation/on-time/missed counts, and rawatib progress.
- Widget Studio keeps per-instance configuration and themes. No duplicate static `RemoteViews` providers are introduced.
- Notification actions request a best-effort one-time WorkManager widget refresh; Android may defer delivery.

## Explicitly not included in this batch

- Actual Adhan audio playback, mu'adhdhin/recording selection, and per-prayer volume settings. Current work adds follow-up notifications only.
- Automatic location permission flow. Existing city presets/manual coordinates remain the current source; no Google location dependency was added.
- Free-text accountability notes. They remain excluded until encrypted personal-note storage is implemented.
- A dedicated after-prayer-adhkar deep link from the panel. The app's existing adhkar and daily-plan flows remain unchanged.


## Subsequent implementation update — offline Adhan audio (2026-12-06)
The earlier “Explicitly not included” section describes the original accountability integration batch. A subsequent Android source batch now adds per-prayer local audio selection, persisted URI permission, independent prayer toggles, playback gain, test-play/stop controls, and a foreground mediaPlayback service with audio-focus handling. It reuses the existing prayer scheduler and remains disabled by default. Current-HEAD build/instrumentation and physical-device acceptance are still pending; HarmonyOS-native playback remains out of scope for this Android batch.


## Current-source reconciliation — 2026-12-11

- Source inspection confirms `PrayerAccountabilityPanel` provides NOT_YET and MISSED outcomes, missed-reason selection, make-up tracking, rawatib, night-prayer counts and day/week/month/year summaries.
- The follow-up model defaults to 30 minutes. There is a default-state discrepancy to resolve: `PostPrayerFollowUpConfig` model default is enabled=true and the repository returns that model default when no key exists, while this specification previously said disabled by default. Do not change fresh-install behavior until this product decision is recorded and tested.
- Current notification actions are «في جماعة», «في الوقت», and «فاتتني». The panel supports «لم أصل بعد», but there is no matching NOT_YET quick action in the notification. Decide whether to add it and how repeated follow-up should behave.
- When a prayer is marked MISSED without a reason, the current panel defaults the reason to DELAY. This should be changed to explicit user selection or nullable/unknown until selected; do not infer the cause.
- The current `PrayerDashboardScreen` renders a solar-position arc from sunrise to Maghrib, not the archived requested interactive Fajr-to-Isha prayer arc. PR #102 remains a design/spec only; the new prayer-card/arc redesign is not implemented.
- These are source findings, not device validation. Notification permissions, exact-alarm fallback, timezone changes, reboot, Huawei/HarmonyOS behavior and audio playback still require target-device acceptance.
