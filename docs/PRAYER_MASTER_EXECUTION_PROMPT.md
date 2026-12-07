# Azkar Prayer Experience — Master Execution Prompt & Product Roadmap

**Created:** 2026-12-08  
**Product:** Azkar Android  
**Baseline:** `0.3.0-dev`, Build `10`; preserve until explicitly authorized.  
**Primary product benchmark:** Athanotify for breadth and practical prayer automation; Pillars for calm UI, privacy-first location handling and clean prayer tracking; Muslim Pro for breadth of Quran/dua integration. These are references for product evaluation, not assets or code to copy.  
**Execution mode:** Audit → design → implement in small verifiable batches → test → update project records. No APK build, workflow dispatch, release, or device-acceptance claim without explicit authorization.

---

## 0. Role and standard

Act as the principal product architect, senior Android/Kotlin engineer, Islamic-content data steward, UX lead and QA owner for Azkar.

Do not merely implement a list of requests. Evaluate every idea for user value, reliability, usability, religious/content integrity, privacy, accessibility, maintainability and offline behavior. Reject or defer features that add complexity without clear user value. Propose better alternatives where appropriate, but explain trade-offs and record decisions.

The target is a cohesive, premium-quality prayer experience embedded in Azkar—not a thin clone of another app and not a collection of unrelated cards. The experience should feel unusually polished, trustworthy, calm, fast and useful.

## 1. Product vision and differentiators

Build one connected worship workflow:

1. **Know:** reliable prayer times, previous/next prayer, live countdown, sunrise and night-prayer times.
2. **Prepare:** Adhan response, dua after Adhan, mosque/iqama preparation and optional reminders.
3. **Pray:** configurable prayer notifications/audio, Friday profile and carefully controlled quiet mode.
4. **Record:** a private, honest, date-based prayer log without assuming worship happened.
5. **Improve:** a Daily Plan that combines each Fard prayer with its own Sunnah/rawatib, relevant Adhan/post-prayer adhkar, Qiyam and Shaf/Witr.
6. **Understand:** a compact, accurate Qibla compass and transparent calculation/location details.
7. **Continue:** retain stable domain data contracts for the final cross-domain Widget Studio integration. Widgets are expressly out of scope for this phase.

The differentiator is not simply “more features.” It is the connected, editable, date-aware prayer routine: each prayer is a complete task bundle with its own outcome, Sunnah, Adhan response and relevant adhkar, while all records remain individually traceable and historically correct.

## 2. Non-negotiable engineering and product guardrails

- Audit the current `main` branch and reuse existing prayer calculator, preferences, alarm scheduler/receiver, playback service, Qibla bearing engine, accountability repository and Daily Plan infrastructure.
- Do not create duplicate prayer calculators, schedulers, settings stores, prayer history databases or plan systems.
- Preserve existing prayer history, user settings, adhkar counts, favourites, notes, custom groups, content packages, Mushaf data and widget configuration.
- No Google Play Services or Google location SDK dependency. Android platform location APIs may be used after explicit opt-in.
- Do not silently request/enable location, notification, exact-alarm, DND, media or background permissions.
- Do not silently mark a prayer as completed from an alarm dismissal, app launch, location, device motion or elapsed time.
- Calculated times must be labelled as calculated estimates and disclose method/adjustments. User-entered or verified mosque times must be distinguished from calculated times.
- Never fabricate prayer times, mosque iqama schedules, audio files, religious texts, hadith attributions, virtues or accountability results.
- Use stable IDs and date/timezone-aware keys. A task in Tomorrow must become the same date's Today task at midnight, not a copied duplicate.
- Keep personal prayer outcomes and precise location out of diagnostic logs.
- Arabic RTL is first-class; support English LTR, phone/tablet, portrait/landscape, dynamic type, TalkBack and accessible contrast.
- Android implementation is not evidence of HarmonyOS-native support.
- Do not change application/package identity, version or build number without approval.
- Do not build or dispatch APK workflows unless the user explicitly authorizes a new evaluation build.
- Widget Studio is deferred to the final Azkar + Prayer + Mushaf + Dhikr integration phase.

## 3. Existing implementation audit

Existing code to inspect and reuse:

- `PrayerDashboardScreen.kt`: prayer dashboard, next-prayer countdown, daily list, solar path, weekly/monthly timetable, accountability, Adhan controls, iqama reminder and smart silent mode.
- `QiblaCompass.kt`: rotation-vector sensor, orientation remapping, geomagnetic declination, bearing and calibration state.
- `PrayerAutomation.kt`: rolling alarm scheduling, notifications, Adhan dispatch, iqama reminder, quiet-mode actions, boot/time/timezone rescheduling.
- `AdhanPlaybackService.kt`: foreground media playback and audio focus.
- `PrayerAccountabilityPanel.kt`: date-scoped Fard outcomes, congregation/on-time/missed states, missed reason/makeup, rawatib, Shaf/Witr, Qiyam.
- Existing calculation engine: Egyptian General Authority, Umm al-Qura, Muslim World League, North America, Karachi, Standard/Hanafi Asr, high-latitude rules, offsets, manual coordinates/timetables.
- Existing Daily Plan: Dhikr and Quran task framework; integrate prayer task types through stable references, not duplicated records.

### Confirmed Qibla layout defect

The Qibla section is hosted in a full-width `AzkarGlassSurface`; `QiblaCompass` uses `Column(Modifier.fillMaxWidth())`; the dial itself is fixed at 216dp. The parent and child expand horizontally and leave excessive blank width. Fix both parent and child constraints. Do not only resize the Canvas.

### Known gaps to close

- Previous prayer name/time and elapsed time are not presented as a clear first-class state.
- Iqama countdown is not a robust per-prayer configured state; do not imply a mosque's real iqama time from a generic delay.
- Location experience relies on manual coordinates and a fixed Egyptian city-centre list; global search and a platform location flow are needed.
- Adhan selection relies on local URI selection; a curated, rights-verified downloadable catalogue is needed.
- Friday profile and safe smart-silence restoration need completion and validation.
- Prayer accountability is not yet a first-class Daily Plan bundle for Tomorrow.
- Fard outcomes need an unambiguous three-way core status: **in congregation**, **on time but not in congregation**, **missed**. Keep “not yet / not recorded / excused or not applicable” as separate states, not forced into these three.
- Adhan response and dua after Adhan are not tracked as prayer-linked plan subtasks.
- The existing selected-Dhikr plan navigation has a separate known defect recorded in Section 11.

## 4. Prayer dashboard — information architecture

The screen must answer immediately: What prayer was last? What is next? How long remains? What should I do now?

1. **Compact top bar:** Prayer & Qibla, selected location, location action, local date and optional Hijri date with convention/source.
2. **Prayer context:** previous prayer/time + elapsed time; current interval; next prayer/time + live countdown (hours/minutes/seconds).
3. **Five Fard timetable:** Fajr, Dhuhr, Asr, Maghrib, Isha; highlight next prayer and subtly mark passed prayers. Sunrise is a solar event, not a Fard prayer.
4. **Iqama:** show a countdown only when the user has configured a delay or fixed time. Clearly label “personal reminder” versus “mosque-published iqama.”
5. **Quick actions:** Adhan, prayer plan, Qibla, location/calculation.
6. **Collapsed secondary details:** weekly/monthly timetable, solar path, calculation diagnostics, permissions and accountability history.
7. **Qibla:** compact, centered, bounded-width module; no oversized blank full-width panel.

Avoid nested cards and repeated large padding. Do not turn every row into a separate card. Keep the next prayer the primary visual anchor without making it dominate the whole screen.

## 5. Prayer calculations and time integrity

Required states:
- Previous prayer and elapsed duration.
- Next prayer and exact scheduled local time plus live countdown.
- Current prayer interval, without assuming whether the user prayed.
- Five Fard prayer times and sunrise.
- Next Fajr after Isha with no midnight countdown gap.
- Optional middle of night and last third of night.
- Calculation source/method, location, timezone and last update context.
- Manual verified timetable mode.

Retain calculation methods already present. Validate Egyptian General Authority comparison across Cairo, Alexandria, Zagazig, Aswan and varied latitudes/seasons, with explicit tolerance and documented source fixtures. Existing single-day Cairo samples are smoke tests, not proof of annual accuracy. Test DST, local midnight, polar/high-latitude edge cases and timezone changes. When computation is unsupported, say so and offer a manual verified timetable; never invent missing times.

Use one time source and saved IANA timezone consistently for display, countdown, date-keyed plan records and alarms. Recalculate on date/time/timezone/DST/location/method/offset changes.

## 6. Location experience — global and user-controlled

Offer four independent paths:

1. **Use device location:** Android `LocationManager`/platform providers, opt-in only, approximate/precise explanation, foreground permission, disabled/denied/stale/unavailable states. No Google SDK.
2. **Search city/place online:** global searchable city picker in Arabic and English, disambiguated by region/country, show coordinate/timezone and provider attribution. Use a compliant geocoder with rate limiting, caching and privacy disclosure.
3. **Manual coordinates:** validated latitude/longitude, label and IANA timezone.
4. **Saved locations:** multiple named places; switching requires confirmation and then recalculates times/reschedules alarms.

Never hard-code a city as the user's confirmed location. Label city-centre coordinates as approximate. Once selected, location and calculation must work offline; global online search is optional enhancement, not runtime dependency. Do not send exact GPS coordinates to geocoding services.

## 7. Adhan, Takbir and notifications

### Per-prayer behavior
- Master notification control and independent controls for each of the five prayers.
- Pre-prayer reminder lead time.
- At-prayer notification independent from full Adhan playback.
- Per-prayer Adhan/takbir/custom system tone selection.
- Optional Fajr-specific selection.
- Preview, stop, volume, vibration, notification-only, silent and full-Adhan choices.
- Respect Android audio focus, DND, ringer mode and user/system volume. Never bypass system controls.
- Do not play duplicate/overlapping Adhan events.

### Curated audio catalogue
- Start with 4–5 featured recordings; maximum 10 featured entries.
- Provide a “browse more online” destination for additional recordings.
- Every recording requires verified creator/reciter, source, redistribution/streaming license, attribution, duration, file size, codec, checksum and stable source URL.
- Free-to-listen does not imply permission to redistribute or bundle. Do not package or stream unlicensed audio.
- Preview only where permitted; downloaded files must work offline.
- Download manager: progress, pause/cancel, retry, integrity/hash verification, corrupt-file recovery, storage use and remove-download.
- Assign globally or per prayer; preserve local file import as advanced option.

### Scheduling/reliability
Reuse the existing rolling scheduler. Audit Android notification permission, exact/inexact alarms, Doze, battery optimization, boot, update, force-stop, manual clock/timezone change, Android 14+ foreground media restrictions and OEM behavior (Samsung/Huawei).
Explain exact-alarm access only when needed; provide honest fallback. Reconcile old alarms when preferences/location/timezone/audio changes. No duplicate alarms. Foreground service has stop action and reliable cleanup. Preserve URI grants or offer recovery.

## 8. Adhan response and post-Adhan adhkar

Each prayer event may include an optional, separately trackable preparation/follow-up sequence:

1. **Listen and repeat the Adhan phrases** with the established response wording and correct handling of the Hayya 'ala al-salah / Hayya 'ala al-falah response. Do not invent a new formula; use reviewed, sourced content.
2. **Dua after Adhan:** include the established supplication asking Allah to grant Prophet Muhammad ﷺ Al-Wasilah and Al-Fadilah and the praised station, with a reliable source reference.
3. Optional user-controlled reminder to perform the dua after the Adhan ends; do not make it a distracting full-screen interruption.
4. Link the relevant adhkar to the canonical Azkar content records so wording, source and grading are not duplicated or drifted.
5. Make these subtasks independently checkable in the prayer bundle. Do not infer completion from audio playback.

Religious text and attribution must be reviewed against reliable sources before shipping. The app must distinguish confirmed Sunnah wording from optional personal notes.

## 9. Iqama, Friday and quiet profiles

### Iqama
- Per-prayer modes: off, configured delay after Adhan, or user-entered fixed local time.
- Separate pre-iqama reminder from Adhan.
- Show remaining time only when configured.
- Do not call a delay the mosque's actual iqama time.
- Date/time/timezone/location changes reschedule safely.

### Friday
- Friday-only profile based on selected local timezone.
- Optional Jumu'ah-specific reminder and user-defined preparation/departure reminder.
- User-configured Friday quiet window.
- Must not unintentionally suppress other prayer alerts.
- Clear active state, next activation and manual override.

### Smart quiet mode
- Profiles: Normal, Silent during selected prayer windows, Vibration only, Friday profile.
- Default off; explicit opt-in for each schedule.
- DND permission only when user enables it.
- Snapshot previous device state and restore reliably on end/reboot/restart/cancellation.
- Never overwrite a manual user change made during active profile; define conflict rules.
- Manual restore-now control.
- If permission/OEM restriction prevents behavior, show truthful inactive state.

## 10. Qibla — accuracy and responsive layout

- Use selected coordinates and existing spherical true-bearing engine.
- Distinguish true bearing from magnetic/device heading; apply geomagnetic declination correctly.
- Rotation-vector sensor, display-orientation remapping, lifecycle-safe registration.
- Sensor accuracy/calibration guidance and figure-eight instructions; do not overstate accuracy.
- Numeric true-bearing fallback when sensor unavailable.
- Stable alignment state with documented tolerance/hysteresis to avoid flicker.
- Handle tablets, magnetic covers, landscape and sensor noise.
- Bounded centered dial approximately 200–240dp on phones, scaled conservatively on tablets.
- Parent should wrap/center around content, not stretch into empty width.
- Show location source/accuracy: GPS, city-centre estimate or manual coordinates.

## 11. Daily Plan — complete prayer bundles

Prayer is a first-class task type in the existing Today/Tomorrow plan. It must coexist with Dhikr and Quran tasks in one unified plan without a separate duplicate plan database.

### Add the full prayer routine to Tomorrow
One action can create the five Fard prayer bundles and their selected subtasks. User may also add or remove any prayer individually.

**Fard target:** five prayers, each with congregation as the primary goal. The user can optionally mark a separate “first congregation at my mosque” target. Do not infer mosque schedule or first-jama'ah completion without a selected/verified mosque timetable and explicit user confirmation.

**Core outcome states per Fard prayer:**
- **صليت في جماعة** — performed in congregation.
- **صليت في وقتها (فرادى)** — performed within its time but not in congregation.
- **فاتتني الصلاة** — missed.
- Additional neutral states: not yet due, not recorded, excused/not applicable (only where user explicitly configures an applicable reason). Never force an unrecorded prayer into missed.

Keep prayer-time punctuality and congregation as separate dimensions if a user needs more detail; the three labels above are the primary simple interaction.

### Sunnah/rawatib baseline — twelve rak'ahs
- Fajr: 2 before.
- Dhuhr: 4 before + 2 after.
- Asr: none in this twelve-rakah baseline.
- Maghrib: 2 after.
- Isha: 2 after.

These are individual linked subtasks with editable targets; changing a target preserves completed rak'ahs and history. Do not merge their completion into the Fard outcome.

### Other prayer-linked tasks
- Adhan response / repeating the phrases.
- Dua after Adhan asking for Al-Wasilah.
- After-prayer adhkar for the relevant prayer, linked to canonical Azkar records (do not hardcode duplicate text).
- Qiyam al-Layl with configurable target.
- Shaf and Witr as separate or combined configurable targets.
- Optional preparation, leaving-for-mosque and pre-iqama reminders.

### Task structure and scoring
Each prayer is a parent bundle with independently visible child tasks: Fard outcome, congregation/first-jama'ah target, rawatib, Adhan response, dua after Adhan, after-prayer adhkar and optional notes/reminders. A prayer has its own evaluation card; child completion remains visible. Do not collapse all items into a single opaque score.
- Overall plan and per-prayer progress are both visible.
- Fard and Sunnah/night-prayer analytics are separate.
- Missing data is not a failure; only explicitly recorded outcomes contribute to rates.
- No automatic completion from alarm, app open, location or time.
- Edits to Tomorrow do not rewrite historical records.
- Deduplicate overlapping selections by stable task IDs.
- When Tomorrow becomes Today at local midnight, keep the same logical tasks and date history.

### First-congregation accuracy
The first-jama'ah goal is a user-defined intention/target. If the user enters a mosque's first congregation time, store its source and effective date. If unknown, do not invent a time or mark success automatically.

## 12. Prayer accountability analytics

Daily, weekly, monthly, yearly views:
- Fard: congregation, on-time alone, missed, makeup completed, not recorded, excused/not applicable.
- Sunnah: rawatib rakahs completed/target.
- Qiyam, Shaf and Witr separately.
- Adhan response and post-Adhan dua completion separately.
- Post-prayer adhkar progress by canonical Dhikr IDs.
- Prayer-level evaluation card and transparent overall plan progress.
- Edit historical records with visible date and confirmation for material changes.
- Never delete/rewrite history after changing a plan, location or timezone.
- Private local storage under existing repository; no new cloud sync in this scope.

## 13. Settings and accessibility

One organized Prayer Studio:
- Location & saved places.
- Calculation method & adjustments.
- Prayer alerts & Adhan audio.
- Iqama.
- Friday.
- Quiet profiles.
- Qibla.
- Daily Plan / accountability.

Every control must persist and have a clear permission/error state. Advanced settings remain collapsed by default. Arabic RTL-first, English LTR, dynamic type, TalkBack, contrast, touch targets, light/dark themes and phone/tablet responsive layout.

## 14. Product research and value-add decisions

Benchmark public feature coverage:
- **Athanotify:** prayer countdown, calculation methods, downloadable Adhan voices, iqama reminders, smart silent/Jumu'ah/Tarawih profiles, offline Qibla, weekly/monthly timetables and per-prayer settings. This is the breadth/automation reference.
- **Pillars:** calm interface, privacy-first on-device location calculations, simple prayer tracker, individual Adhan/notification preferences and transparent location behavior. This is the simplicity/privacy reference.
- **Muslim Pro:** broad Quran, duas/dhikr and prayer habit integration. This is the cross-content breadth reference.

Azkar should not blindly copy every feature. Prioritize the value-adds that fit its unified ecosystem:
1. Prayer bundle in Today/Tomorrow with Fard + rawatib + Adhan response + dua + post-prayer adhkar.
2. Each prayer gets a distinct, editable evaluation card and transparent progress.
3. Privacy-first local calculation with global city search as an optional convenience.
4. Clear previous/next prayer context and truthful iqama state.
5. Licensed downloadable audio catalogue with offline use.
6. Reliable quiet-mode restoration and permission diagnostics.
7. Canonical links to existing Azkar content rather than duplicate religious text.
8. Future shared Widget Studio data contracts only after all domains stabilize.

Do not add moon/hilal prediction, mosque social feeds, AI religious rulings, gamification streak pressure, or unrelated discovery surfaces to this phase unless a separate evidence-based product decision approves them. Keep the core prayer experience focused.

## 15. Separate known Dhikr plan navigation defect — preserve as a distinct backlog item

User-reported behavior: after selecting and aggregating adhkar into a plan, opening the plan task opens the plan/dashboard itself instead of opening the actual selected adhkar list. The user asks: what is the difference if tapping a task only reopens the plan?

Required expected behavior:
- Tapping a plan's Dhikr task opens the normal Dhikr list view containing exactly the selected plan members for that date.
- It must not open the plan editor/dashboard again.
- Preserve source group/subgroup context, original ordering and normal Dhikr card presentation.
- Keep counters, targets, benefits, citations, completion visibility and undo behavior.
- If the plan contains multiple groups/subgroups, open a unified plan-session list or a clear source-group chooser; do not silently open an unrelated group.
- Back navigation returns to the same plan/date and preserves scroll/progress.
- Today and Tomorrow deep links resolve to the correct date and canonical Dhikr IDs.
- Add navigation tests proving the destination is the list/session, not the plan screen.

Track this independently under the existing Dhikr plan issue; do not mix this bug into prayer calculations or Adhan scope.

## 16. Test and acceptance matrix

- Calculations: Egypt official reference fixtures across city/season, other methods, DST, high latitude, manual fallback.
- Countdown: every prayer boundary, previous/next transitions, midnight and timezone changes.
- Location: opt-in, denied, approximate/precise, global search, disambiguation, manual, saved places, offline.
- Adhan: licensed catalogue metadata, preview, download/hash, offline playback, cancellation, per-prayer assignment.
- Notifications: exact/inexact, Android 13+ permission, Doze, reboot, app update, force-stop, OEM behavior, no duplicate playback.
- Iqama: delay and fixed-time, countdown, no false mosque schedule.
- Friday/quiet: Friday-only behavior, manual override, DND denial, restoration after interruption/reboot/manual user change.
- Qibla: sensor/no sensor, declination, calibration, landscape/tablet, compact parent width, RTL.
- Prayer plan: five Fard, three core outcomes, first congregation distinct, twelve rawatib, Adhan response, dua, post-prayer adhkar, Qiyam, Shaf/Witr, date rollover, no duplicates.
- Analytics: no-record is not missed; Fard/Sunnah separated; date-specific history stable.
- Dhikr navigation: selected adhkar open the normal list/session, not the plan dashboard.
- Data: existing settings/history/content untouched.
- Physical: Huawei MatePad 2023 and Samsung S25 Ultra; record exact OS/build and results. No claim before real device testing.

## 17. Execution roadmap

**Phase 0 — Audit & evidence**
- Map current source classes, data flow, navigation, permissions, scheduler, repository and tests.
- Reproduce oversized Qibla layout and capture baseline screenshots.
- Inspect prayer/accountability tables and all prior user requirements before schema decisions.
- Review audio sources/licensing before selecting any recording.
- Deliver a concise audit with source paths and known risks.

**Phase 1 — P0 compact Qibla + dashboard hierarchy**
- Fix full-width parent and child constraints.
- Compact responsive dial and details.
- Add previous prayer and elapsed time.
- Refine next prayer/countdown and five-prayer timetable.
- Phone/tablet/landscape/RTL evidence.

**Phase 2 — Location and calculation integrity**
- Add global city search, platform location opt-in, manual and saved places.
- Preserve offline calculation.
- Add Egypt multi-city/season fixtures, timezone and high-latitude behavior.

**Phase 3 — Adhan and prayer automation**
- Per-prayer notifications/audio, licensed catalogue, download manager.
- Iqama modes/countdown, Friday profile, safe quiet mode.
- Android permission/OEM reliability tests.

**Phase 4 — Prayer bundle in Today/Tomorrow**
- Stable prayer parent/child task model.
- Five Fard goals and distinct congregation/first congregation.
- Twelve rawatib, Adhan response, dua after Adhan, post-prayer adhkar.
- Qiyam, Shaf/Witr.
- Per-prayer evaluation and history-safe analytics.

**Phase 5 — Verification and polish**
- Unit/instrumentation/UI tests, lint, accessibility and responsive screenshots.
- Physical Samsung/Huawei acceptance.
- Update project state, changelog, decisions, handover, roadmap and release history.
- Only after explicit authorization, create Debug evaluation APK and verify signature/version/hash.

**Final phase — Widget Studio integration**
- Deferred until Azkar, Prayer, Mushaf and Dhikr contracts stabilize.
- One Widget Studio consumes the unified data contracts; no widget redesign or implementation in this prayer phase.

## 18. Project tracking

- Prayer UX workstream: [Issue #27](https://github.com/Mohammedazizhedia/Azkar/issues/27)
- Prayer calculation/automation validation: [Issue #10](https://github.com/Mohammedazizhedia/Azkar/issues/10)
- Dhikr plan navigation/session behavior: [Issue #24](https://github.com/Mohammedazizhedia/Azkar/issues/24)
- Master spec: `docs/PRAYER_EXPERIENCE_MASTER_SPEC.md`
- This execution prompt: `docs/PRAYER_MASTER_EXECUTION_PROMPT.md`

**Definition of done:** all user-facing states are functional, persisted, accessible and tested; source/license provenance is documented; no existing data is lost; all project docs reflect actual merged code; no build/device claims are made without evidence.


## 19. Existing canonical prayer-adhkar content and evidence

- The current Library source `azkar-encyclopedia-v10_2.source.json` includes the `أذكار الصلاة` category; indexed metadata reports 14 entries. Its entries carry source and reliability fields. Prayer bundles must reference canonical content IDs from the approved package, not duplicate their Arabic text into a parallel prayer table.
- Audit the source, reliability, count and applicability of each record before assigning it to a particular prayer. Some records are before-salam (e.g. final tashahhud supplications), some are after-prayer, and some have special Fajr/Maghrib counts; do not flatten them into one generic after-prayer list.
- The Adhan response and the post-Adhan dua for Al-Wasilah are distinct from post-prayer adhkar. They require separate canonical content records or reviewed references; current Dropbox Elmoshaf materials did not contain Adhan audio/text assets, and the V10_2 search did not surface these two items.
- Historical workbook context from 2026-12-06 included a 12-sheet adhkar workbook with a prayer sheet and prayer-on-the-Prophet sheet; the exact workbook file and sheet columns are not currently available as a citeable artifact. Do not invent table fields from that historical summary.
