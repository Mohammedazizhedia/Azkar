# Widget Studio — Product and Engineering Specification

> Historical implementation snapshots are retained below for traceability. The latest status section at the end supersedes earlier implementation notes where they differ.

Status: Widget Factory canvas implementation is integrated; current merge gate is exact-main verification plus launcher acceptance on target devices.
Version: 0.2
Date: 2026-12-04

## Current verified baseline

The Android app registers a Jetpack Glance widget through `AzkarWidgetReceiver`, `AzkarWidget.kt`, and `res/xml/azkar_widget_info.xml`. The independent dashboard renderer now reads per-instance configuration, selected independent text, Arabic weekday, clock, Gregorian/Hijri date, and a manually entered prayer timetable. The old app-linked counter modes are still not implemented. Per-instance configuration and content editing UI are present, but live countdown freshness is limited by Android's 15-minute best-effort WorkManager refresh (Android may defer it); no minute-accurate refresh is claimed. Calculated prayer times are not implemented; manual times only. Launcher resizing is enabled in metadata but has not been device-validated.

## Product goal

Turn the home-screen widget into a first-class, reliable companion to the Azkar app. It must allow a user to view a chosen dhikr and make meaningful progress without opening the app, while preserving the same content, repetition target, and counter state used by the main app.

## Widget modes

1. **Single Dhikr Counter** — one selected dhikr, Arabic text, current count, target, progress indicator, increment action, and open-app action.
2. **Daily Collection** — current item from a selected collection (Morning, Evening, After Prayer, General, or Favorites), with next-item navigation and a direct count action.
3. **Compact Reminder** — short selected dhikr or rotating eligible dhikr with a tap-through to the app. No automatic rotation until scheduling and battery behavior are validated.
4. **Focus Counter** — mirrors the active Focus Mode item and its counter; widget actions must not silently change the active session's selected collection.

## Layout families

- Compact: 2x2 equivalent, minimal text and one primary action.
- Standard: 4x2 equivalent, readable dhikr text, count/target, progress, increment.
- Expanded: 4x4 equivalent, full text, collection context, count controls, progress, and navigation.
- Exact dimensions and typography must be validated on phone and tablet launchers; the above are layout families, not fixed pixel promises.

## Required interactions

- Increment the currently displayed dhikr directly from the widget.
- Decrement only where the chosen widget layout exposes a deliberate secondary action; prevent negative counts.
- Advance to the next eligible item only in Daily Collection mode.
- Open the app at the matching collection/item.
- Refresh every widget instance after a counter or selected-item change.
- Use explicit Glance action callbacks; no click target may be decorative or inert.
- Handle repeated taps safely and avoid stale read-modify-write races.

## Data and integrity rules

- Reuse stable placement IDs and the existing counter persistence contract; do not create a second, conflicting counter.
- Read content from the same source precedence as the app: approved local package first, bundled DRAFT only when no approved package exists.
- Never mix an unapproved DRAFT into an approved package.
- If the selected item disappears after a content revision, show a safe fallback and let the user reselect it; never reset or overwrite unrelated progress.
- Widget configuration (mode, collection, selected placement, appearance override) is per widget instance.
- Do not display private notes in widgets.
- Keep content, counter progress, widget configuration, favorites, and session state in their separate persistence domains.
- Use the user's selected appearance/theme where supported, with readable fallback colors and sufficient contrast.

## Widget Studio configuration

A dedicated in-app Widget Studio should allow:
- selecting a widget instance's mode;
- selecting a collection and/or a specific dhikr;
- choosing compact, standard, or expanded layout;
- choosing follow-app appearance or a supported per-widget appearance override;
- previewing the configuration before saving;
- resetting one widget instance without affecting other widgets.

## Reliability, accessibility, and privacy

- Arabic shaping, diacritics, RTL, long-text clipping, and font scaling must be checked.
- Support launcher resize behavior and graceful rendering at minimum supported dimensions.
- Provide meaningful content descriptions and accessible action labels.
- Do not rely on frequent background polling; use targeted widget updates after relevant state changes and a conservative scheduled refresh only if justified.
- Keep all core counter actions offline-capable.
- No analytics or network requirement for basic widget operation.
- Avoid leaking notes, sensitive activity, or full session history onto the home screen.

## Implementation sequence

1. Extract a shared widget-facing state/read-write boundary over existing content and counter repositories.
2. Implement the Single Dhikr Counter with per-instance configuration and increment action.
3. Add safe decrement, progress rendering, and targeted refresh of all affected widget instances.
4. Add Daily Collection mode and deep links into the matching app item.
5. Add Compact Reminder and Focus Counter only after state ownership and lifecycle rules are covered.
6. Build Widget Studio configuration and live preview.
7. Validate resize, RTL, theme contrast, process death, reboot, multiple widget instances, stale content IDs, and rapid repeated taps.

## Acceptance tests (must be executed before claiming completion)

- Widget count equals the app count before and after widget increments/decrements.
- Counts never become negative; completion and target changes preserve progress.
- Multiple widget instances retain independent configuration but share the canonical counter for the same placement.
- Widget actions remain correct after process death and device reboot.
- Approved content always wins over bundled DRAFT content.
- Missing/deleted placement IDs fail safely without corrupting counters.
- All widget sizes render readable Arabic text on phone and tablet.
- Every visible control has a verified action.
- Widget updates do not mutate favorites, notes, settings, or active sessions unexpectedly.

## Current status

Only the static Glance widget foundation is present. All modes, actions, per-instance configuration, Widget Studio, and acceptance tests above remain pending. No build or runtime verification is claimed.

## Product clarification — independent dashboard widgets (2026-12-04)

The widget system has two distinct families. They must not be forced into one data model or one interaction model.

### A. App-linked widgets

These read the app's approved dhikr content and existing counter progress:
- Single Dhikr Counter
- Daily Collection
- Focus Counter
- Favorites/selected collection views

They use stable placement IDs and the existing counter store. They can offer direct increment/decrement and deep links into the matching app screen.

### B. Independent dashboard widgets

These are presentation widgets and do not need to be connected to the app's dhikr list or counter:
- **Quran / selected text card:** display a user-selected Quranic passage or a personal selection of text.
- **Personal Dhikr card:** display a user-added dhikr or reminder, optionally without a counter.
- **Prayer-times panel:** show Fajr, Sunrise, Dhuhr, Asr, Maghrib, and Isha with a clear current/next prayer indication.
- **Arabic week/date panel:** show the weekday names in Arabic (الأحد، الاثنين، الثلاثاء، الأربعاء، الخميس، الجمعة، السبت), the current Gregorian date, and an optional Hijri date only when a reliable date source/calculation is selected.
- **Combined spiritual dashboard:** a user-arranged composition of prayer times, Arabic date/day, and one or more selected text cards, subject to launcher size limits.

### Independent content library and editor

A user-owned library must allow the user to:
- Add, edit, pin/unpin, reorder, and delete a text item.
- Choose the item kind: Quranic text, dhikr, or free text/reminder.
- Enter a title, exact body text, and optional source/reference.
- Select which item appears in each independent text widget.
- Preview the widget before saving.
- Keep independent content separate from canonical app dhikr packages, favorites, notes, and counter progress.

Quranic text integrity:
- Preserve the body exactly as entered. Never silently normalize, autocorrect, paraphrase, add/remove diacritics, or claim verification.
- Keep optional surah/ayah or source/reference metadata as entered.
- Make it clear that user-entered content is not automatically authenticated or checked against a Quran source.
- A future trusted Quran source integration must be separately licensed/verified and must not silently replace the user's own text.

### Prayer times and calendar requirements

- Prayer times require an explicit location choice and a documented calculation method. Provide opt-in device location, manual city/location selection, and manual timetable fallback.
- Expose calculation method, Asr juristic method, high-latitude rule where applicable, and time format/timezone in settings.
- Do not request location until the user enables prayer-time widgets or prayer-time features.
- Clearly label calculation-based times as calculated; allow manual correction/override where appropriate.
- Refresh at local date/time boundaries and after location/method changes without excessive background polling.
- Arabic weekday labels must remain Arabic regardless of the device's display language when the user selects Arabic widget language.
- Hijri date is optional and must disclose its calendar convention/source because dates can differ by method/region. Gregorian day/date remains the reliable baseline.

### Per-widget configuration

Every widget instance independently chooses:
- family: app-linked or independent dashboard;
- content mode: counter, selected text, prayer times, Arabic date/day, or combined dashboard;
- selected user-library item(s), collection/placement if app-linked;
- layout size and density;
- language preference (Arabic first; mixed Arabic/English only when chosen);
- theme: follow app / light / dark / supported palette;
- prayer location and calculation settings when prayer times are enabled.

### Foundation implemented in this increment

- Added `domain/widget/WidgetContentItem.kt`: validated user-owned content item model with Quranic text, dhikr, and free-text kinds.
- Added `data/widget/SharedPreferencesWidgetContentLibrary.kt`: a separate local persistence store supporting load, upsert, and delete, with a bounded 500-item library.
- Added unit and Android instrumentation test sources for exact Arabic body preservation, validation, CRUD persistence, and isolation from counter preferences.
- Corrupt/unreadable widget content storage now fails safely instead of being interpreted as an empty library and overwritten.
- These are persistence/domain foundations only. No editor screen, widget configuration activity, prayer-time calculation, or new rendered widget mode is claimed as implemented.

### Revised implementation order

1. Complete independent content library management UI (add/edit/delete/pin/reorder, reference field, preview).
2. Implement independent selected-text widget, reading the independent library only.
3. Implement Arabic weekday/Gregorian date panel.
4. Implement prayer-time settings and a verified calculation/provider strategy with manual fallback.
5. Compose configurable independent dashboard layouts.
6. Implement app-linked counter widgets against the canonical app progress store.
7. Add per-instance configuration, previews, refresh orchestration, and widget management.
8. Run all acceptance tests on phone/tablet launchers and verify lifecycle, offline, privacy, and date/location edge cases.


## Multi-instance prayer and calendar dashboard — implementation foundation (2026-12-04)

The user requires multiple dashboard widgets on the launcher at the same time. Each instance must be configurable independently, including a different combination of visible elements, theme, and size. Supported dashboard elements are Arabic weekday, clock, Gregorian date, Hijri date, prayer schedule, next prayer, remaining countdown, and one or more selected independent text items.

### Per-instance model and persistence added
- `domain/widget/DashboardWidgetConfig.kt` defines a configuration keyed by Android AppWidget ID. It stores layout family (compact/standard/expanded), ordered visible elements, selected content IDs, theme, Arabic-digit preference, seconds visibility, and a bounded Hijri adjustment.
- The theme model retains all 16 project palette candidates in addition to follow-app/light/dark choices.
- `data/widget/SharedPreferencesDashboardWidgetConfigRepository.kt` stores configurations separately in `azkar_dashboard_widgets`.

### Prayer/calendar domain foundation added
- Prayer preferences support explicit MANUAL or CALCULATED source, calculation method, Asr juristic method, high-latitude rule, timezone, 12/24-hour clock, and six manual time values.
- `SharedPreferencesPrayerDashboardRepository` persists these settings in its own local store. It does not request or infer device location.
- `PrayerTimesDay` validates chronological Fajr, Sunrise, Dhuhr, Asr, Maghrib, and Isha values. `PrayerCountdownCalculator` counts only Fajr, Dhuhr, Asr, Maghrib, and Isha; after Isha it requires tomorrow's Fajr schedule.
- `ArabicDashboardDate` formats Arabic weekday and Gregorian date and exposes Hijri formatting through the Android/JDK Umm al-Qura implementation, with an explicit -2..+2 day adjustment.
- Unit and instrumentation tests have been authored but are not executed.

### Not yet implemented / important limitation
The existing `AzkarWidget.kt` remains a static hard-coded widget. These models and stores are not yet connected to a visible editor or Glance rendering. There is no verified astronomical prayer-time calculation provider yet, no live countdown refresh loop, and no proof that multiple layouts resize correctly on a launcher. Until a provider is integrated and checked against a documented method and location, the app must not fabricate or label prayer times as calculated. Manual schedule entry remains the safe fallback.
\n\n## Current implementation update — 2026-12-04\n- Added the in-app Widget Studio entry from Settings. It discovers installed widget IDs and stores independent per-instance composition, order, size family, theme, selected text, Arabic digits, and seconds preferences.\n- Added independent text editor for Quranic text, dhikr, and free text, including add/edit/delete, pin/unpin, move up/down, reference, and approximate preview. Text remains in its separate local store and Quranic text is preserved exactly as entered.\n- Glance renderer now reads the selected instance configuration and renders Arabic weekday, clock, Gregorian date, Umm al-Qura Hijri date, manual prayer timetable, next prayer/countdown, and selected user text. The 16 dashboard theme candidates map to distinct preliminary color palettes.\n- Widget provider refresh interval is 30 minutes (Android's periodic widget update floor). Save operations also request immediate Glance updates. Therefore countdown text can be stale between refreshes; minute-level accuracy is not claimed.\n- Prayer times currently support manual fixed daily values only. There is no astronomical calculation provider, dynamic date-specific schedule, or location integration. The UI does not request location permission.\n- Compact/standard/expanded modes change density/font sizing; Android resize metadata is enabled, but launcher-specific resizing and accessibility remain untested.\n- No build or test execution is claimed for these changes.

- Added `WidgetRefreshWorker` using WorkManager with a 15-minute periodic request; Android may defer execution, and the widget provider retains its 30-minute periodic fallback. This improves countdown freshness but does not provide minute-accurate timing.


- Follow-app theme resolution, distinct preliminary theme palettes, Arabic digits, 12/24-hour format, seconds, and Hijri adjustment controls are now connected to the Glance renderer. Per-widget config is removed when that widget is deleted; unreadable config is surfaced rather than silently reset.\n- A WorkManager periodic refresh request is scheduled every 15 minutes as best effort, with the provider's 30-minute update interval as fallback. Android can defer work; this is not a precise minute timer.


## Implementation increment — 2026-12-04
- The dashboard renderer now supports the independent date/time/prayer/text dashboard and an optional app-linked counter element.
- The linked counter selects a stable dhikr placement ID from current app content and its +/− Glance actions use the same persisted counter repository as the app. Activity events are recorded for analytics.
- Prayer settings support manual timetable or offline calculation from manually entered latitude/longitude, timezone, calculation method, Asr juristic method, and high-latitude rule. Calculations are approximate; no location permission or official local feed is used.
- Sixteen preliminary app themes now have Light/Dark/System variants; the widget retains its own theme mappings and per-instance layout.
- WorkManager requests refresh every 15 minutes as best effort, with a 30-minute provider fallback. Android may defer refresh; no minute-accurate countdown is promised.
- Multi-instance, resize, battery restrictions, process recreation, and physical-device behavior still require testing.



- Added a Qibla-bearing dashboard element. It calculates initial bearing clockwise from true north using manually entered coordinates; no location permission or magnetic compass sensor is used.

## User-requested premium appearance and preset compositions — 2026-12-04
- The user requires widgets as a first-class feature on Samsung S25 Ultra and Android tablets, with multiple instances, multiple sizes, distinct combinations, and per-instance control of colors, fonts, content, and actions. HarmonyOS 4.2 requires a separate native implementation and validation.
- Added per-instance background modes: SOLID, GLASS, and TRANSPARENT, plus adjustable opacity (20–100%). GLASS is a translucent color layer, not a live blurred backdrop; launcher rendering of alpha/transparent backgrounds varies and must be device-tested.
- Added ready-made composition presets in Widget Studio: Time & Date, Prayer Board, Full Daily Dashboard, Texts & Adhkar, Dhikr Counter, and Prayer & Qibla. Each preset remains editable through element selection and reordering.
- The widget configuration repository reads older records with safe defaults (solid, 78% opacity) and persists new appearance fields per AppWidget ID.
- New unit and instrumentation assertions cover background mode/opacity; sources are authored only until the current HEAD build and test run completes.
- Do not claim glass blur, per-minute countdown, resize compatibility, or S25 Ultra/tablet validation until verified on the actual launchers/devices.


## Widget Factory direction — approved 2026-12-29

The user approved a single Widget Factory model with these decisions:
- Element placement supports both a smart grid and a freeform canvas; smart grid is the default.
- Editing combines direct visual manipulation with a detailed properties panel.
- The first delivery target is native Android home-screen widgets (Jetpack Glance); a per-design installable package is not the initial export target.
- Each widget instance remains independently configured. A widget is a composition of reusable elements, not a fixed template type.
- The component library is intended to cover prayer times/current-next/countdown, Hijri and Gregorian calendar/date/week/day, static and rotating adhkar, linked interactive counters, Quran, qibla, weather, free text, separators, and spacers.
- Styling must be independently configurable: Arabic and Latin fonts, per-element colors, opacity, background, theme, and motion.
- Every component uses normalized canvas coordinates so the design is independent of launcher density. Launcher resize bounds remain authoritative; user-selected nominal sizes are defaults, not promises that override launcher constraints.
- Templates remain starter compositions. Users may create new designs from a full-size blank canvas and save copies without changing the originals.

### Factory foundation status
- Added a version-compatible domain model for grid/freeform composition and reusable canvas elements.
- Added per-element visibility, normalized geometry, z-order, content/counter bindings, typography, colors, opacity, and rotating-content interval settings.
- Added backward-compatible per-instance persistence: old widget configurations load with smart-grid defaults and no canvas elements.
- Added domain tests for normalized bounds, unique component IDs, freeform mode, and element settings.
- Not yet complete: visual drag/resize editor, component palette, real-time Glance rendering of arbitrary canvas elements, all-component data adapters, theme/font controls, and export validation. Do not call the factory complete until these are implemented and verified.


### Visual editor implementation update — 2026-12-29
- Implemented a first canvas/editor pass in the existing Widget Studio, not a second route.
- Added draggable normalized canvas elements and a palette for all current factory element kinds.
- Added grid/freeform mode selection, blank canvas, per-element visibility/duplication/deletion/size/opacity/font-size controls, and independent Arabic/Latin font-family plus motion settings.
- Per-widget configuration continues to be stored by Android AppWidget ID, so separate installed widgets do not share editor state.
- The editor preview is not yet the final launcher renderer. The next required phase is mapping each canvas kind to canonical data and rendering it through Jetpack Glance, followed by multi-instance pinning/resize tests.


### Glance renderer integration — 2026-12-29
- The launcher renderer now consumes saved canvas compositions instead of ignoring them. Existing configurations with no canvas composition retain their legacy rendering behavior.
- Supported live data mappings: clock, weekday, Gregorian/Hijri date, prayer times, next prayer, countdown, Qibla, V2 Quran daily-wird progress, and linked dhikr counter actions.
- Saved-content mappings: static adhkar, rotating saved adhkar (per-element interval), saved Quran verse, and free text. Divider and spacer are also rendered. Calendar month currently renders month/year; weather is explicitly a placeholder.
- Per-element visibility, text/background colors, opacity and font size are applied in Glance. Arabic/Latin font-family preferences remain persisted but not yet applied to RemoteViews text.
- Geometry limitation: current Glance output uses vertical RemoteViews flow; freeform coordinates currently influence ordering only (y then x). True normalized positioning, width/height geometry and smart-grid rows remain open work. Glance supports Box/Row/Column layouts rather than an arbitrary Compose canvas.
- Next: responsive row/column layout mapping for canvas geometry, followed by remaining data adapters and multi-instance launcher-size validation.


### Rotation and refresh policy
- Rotating saved adhkar uses 15-minute minimum increments up to 24 hours. This aligns with WorkManager's minimum periodic interval; older saved values below 15 minutes are clamped to 15 minutes on load.
- Android may defer periodic work, so the configured interval is a best-effort refresh target, not a precise alarm or guaranteed exact-time rotation.

- The inspector now edits per-element text and background colors through HEX inputs and can restore inherited theme colors. Glance applies the saved colors, opacity and font size.


## Single shared calendar and date source — binding rule (2026-12-29)

The app has one canonical Hijri/Gregorian calendar engine: `core-domain/calendar/IslamicCalendarEngine`.
All app surfaces must reuse it for Hijri date conversion, weekday/date labels, month navigation, and Islamic occasion markers. Daily Plan may keep its own **progress projection** (planned/completed adhkar, Quran, and prayer counts), but it must obtain every calendar date from the canonical engine; it is not a second calendar implementation.

Widget Studio and launcher widgets must consume the same date/weekday facade backed by that engine. Do not add a widget-specific Hijri conversion, a second calendar preference store, or a separate date-boundary calculation. The app's existing operational-day resolver and saved prayer timezone remain the shared source for day boundaries and timezone-sensitive schedules. A feature may add presentation or progress data, never a competing calendar/time authority.

Any future calendar changes must be implemented once in the domain engine, then exposed through thin adapters. Add cross-surface tests proving the same Gregorian date and Hijri adjustment produce identical Hijri year/month/day in the Islamic calendar, Daily Plan, and widgets.


## Responsive Glance layout engine — implementation update (2026-12-29)

The launcher renderer now consumes a normalized row layout from `WidgetCanvasLayoutEngine`:
- Smart Grid groups elements by their saved row and orders cells horizontally.
- Freeform groups vertically overlapping elements into rows, then applies normalized horizontal offsets and widths.
- Launcher width and height are read from Glance's current widget size; the same saved composition is proportionally adapted to the actual widget bounds.
- Hidden elements remain hidden; an intentionally empty canvas remains empty.
- The editor displays a warning that freeform placement is an approximation because Glance maps to Android RemoteViews row/column layouts, not a fully arbitrary Compose canvas. Overlapping elements cannot be layered with exact z-order in the launcher.

This closes the first responsive-layout slice only. Exact arbitrary overlap, per-element height enforcement, font-family application, motion, full month-grid rendering, weather data, and independent design-library persistence remain open.


## Independent design library (2026-12-29)

Widget designs are persisted in a dedicated design-library preference store, separate from Android launcher instance IDs. Each saved design reuses the exact existing widget-configuration serializer through a separate repository instance, rather than introducing a second configuration format. Users can save the current composition, apply it to an installed widget, duplicate it, update it from the current editor state, or delete it. Applying a design changes the editor's pending configuration; the normal widget save/update action remains the commit to that launcher instance.


### Hijri month grid renderer — 2026-12-30
- `CALENDAR_MONTH` renders the complete Hijri month rather than a Gregorian month/year placeholder.
- Month selection, Hijri dates, weekday alignment, and Islamic event markers come exclusively from `IslamicCalendarEngine`.
- The grid is Saturday-first, uses the widget's existing Hijri adjustment and digit preference, and highlights today's date. Launcher-size legibility still requires device validation.


### Periodic content behavior
- The periodic-content toggle controls `DHIKR_ROTATING`: enabled content advances in configured slots; disabled content remains on the first sorted library item.
- Refresh is best-effort and subject to Android WorkManager/launcher scheduling, with a 15-minute minimum; it is not an exact timer or animated transition.
- Historical snapshot: custom font-family rendering was still pending at this point; see the current status section below for the completed bundled/system font path.


## Current Widget Factory status — 2026-12-30

The following implementation has superseded earlier partial-status notes:
- One registered Android AppWidget receiver and one Jetpack Glance widget runtime.
- Widget Studio supports smart-grid and freeform composition, element palette, per-element normalized geometry, visibility, z-order, text/background color, opacity, font size, Arabic/Latin font choices, and design-library save/apply/duplicate/update/delete.
- Canvas rendering uses normalized x/y/width/height and layer order. The editor preview uses the same layout contract; launcher pixel layout remains subject to launcher/device validation.
- Live element adapters include clock, weekday, Gregorian/Hijri date, full Hijri month grid, prayer schedule/next/countdown, prayer accountability, Quran daily-wird progress, Quran verse from the optional offline Hafs package, Qibla, MET Norway weather, battery status, static/rotating adhkar, saved text, divider, and spacer.
- Widget theme inheritance, independent per-widget appearance, bundled/system font rendering, cached bitmap text fallback, and normalized template-to-canvas geometry preservation are implemented. Rotating content follows Android's 15-minute minimum periodic-work interval; refresh is best effort, not an exact animation or timer.
- Legacy saved widget records now migrate to canvas on first repository access, preserving their AppWidget IDs and stored settings. Repository writes normalize legacy input to canvas. New instances and catalog templates also use canvas.
- The compatibility renderer remains temporarily as a defensive fallback. It may be retired only after migration and phone/tablet launcher acceptance are confirmed; Glance behavior can vary by launcher, especially freeform overlap, clipping, text baselines, resizing, and transparent backgrounds.
- Remaining acceptance: execute Android instrumentation tests on a supported device/emulator only with user approval, and have the user verify the actual Huawei MatePad/HarmonyOS launcher plus a phone launcher. Do not claim device acceptance from compilation or unit tests.
- No per-widget APK/export package is required: the current export target is the native Android widget runtime.


## Widget Factory exact-main verification and merge gate — 2026-12-30
- [x] Widget Factory source integration is already on `main` at `b31f11ba502a9c0db0063a25ab04dd8f020aa039`; no separate Widget Factory pull request remains to merge.
- [x] Exact-main verification run `52788942234` succeeded: unit tests, Android test compilation, Kotlin debug/release compilation, and lint.
- [x] One registered AppWidget receiver and one Jetpack Glance runtime remain; template geometry and battery component are included.
- [x] Legacy saved configurations are automatically migrated and persisted as canvas compositions while preserving AppWidget IDs and saved settings.
- [ ] Android instrumentation execution and launcher visual acceptance on Huawei MatePad/HarmonyOS plus a phone remain device-gated; they were not run in this verification run.
- [ ] Keep the compatibility renderer until installed-widget behavior is accepted on real launchers. Do not delete this fallback based only on compilation/unit-test success.
- No APK or emulator was produced for this verification gate.


## Legacy editor retirement and migration safety — 2026-12-30
- The obsolete Widget Studio panel that edited the old `DashboardWidgetElement` list is retired. The active editor is the canvas palette/inspector only.
- Do not remove `DashboardWidgetElement`, the legacy JSON decoder, old persisted fields, or `toCanvasComposition()`: they are the compatibility input used to migrate existing launcher instances without losing selected content, linked dhikr, theme, layout, digit, Hijri-offset, seconds, and background preferences.
- Keep the renderer's non-canvas fallback as a defensive read path until migrated instances are confirmed on the Huawei MatePad/HarmonyOS launcher and a phone launcher. This fallback is not a second provider/receiver.
- APK creation remains paused until the Widget Factory merge and device-acceptance gate is complete.


## Daily Plan V2 Adhkar counter binding — 2026-12-31

The existing `DHIKR_COUNTER` canvas element can opt into «ربط تلقائي بالخطة اليومية» per card. This is a source mode on the existing counter, not a second widget kind or a separate progress store.

- The launcher resolves only the current operational date's `OpenV2` Adhkar projection. Closed/unavailable dates fail closed; the card does not silently fall back to manual/global counters.
- Rows require a canonical V13 content ID and source placement ID, and the loaded placement is checked against the projected canonical identity.
- Date-scoped progress is read from `DailyPlanDhikrProgressStore`, preserving the plan's group context so identical canonical adhkar in separate groups retain independent progress.
- Widget increment/decrement actions write to the same Daily Plan ledger. The increment ceiling is enforced atomically inside the ledger mutation lock, so concurrent launcher taps cannot exceed the plan target. Manual/group counter cards keep their existing global counter path.
- Backward-compatible per-card source configuration and regression coverage are present. Exact-main verification for the atomic target-guard follow-up is tracked in `ROADMAP.md`; no APK or emulator is produced for that gate.
- Remaining acceptance is physical launcher behavior: verify plan-to-widget and widget-to-plan synchronization, multiple independent widget instances, refresh after taps, and the target cap on Huawei MatePad/HarmonyOS plus a phone. Do not remove the compatibility renderer until installed-widget migration is accepted.


## Widget preview/layout correction — 2027-01-02

- The editor canvas and its secondary layout preview now consume the same `WidgetCanvasLayoutEngine.arrange` result as the launcher renderer, using the saved `SMART_GRID` or `FREEFORM` mode rather than independently placing every element over the full canvas.
- Preview row grouping, normalized x/y offsets, element widths/heights, visibility, and z-order now follow the launcher layout contract. Dragging continues to update the persisted normalized coordinates.
- This closes a structural layout mismatch; it does **not** establish pixel-perfect rendering parity. The editor still uses component labels instead of resolved live data and Glance typography/background rendering. Physical launcher sizing, clipping, Arabic font appearance, and counter refresh still require device acceptance on the MatePad/HarmonyOS launcher and a phone.
- Keep the compatibility renderer and APK gate unchanged until the remaining acceptance checks pass.


## Widget Factory repair checkpoint — 2027-01-02
- The active editor is the canvas-based Widget Factory. New additions now use a three-column staggered starting layout and a monotonically increasing z-order; existing saved coordinates are not migrated or overwritten.
- The independent theme picker is presented as an Arabic palette gallery with color swatches for the supported DashboardWidgetTheme values. Follow-app mode remains available and remains the default.
- Per-element HEX colors remain supported; quick text and background color presets are now exposed beside those controls.
- The old DashboardWidgetElement path is retained strictly for compatibility with saved launcher configurations. New Factory compositions set canvasCompositionEnabled=true and use the canvas renderer. Do not delete legacy decoding or fallback until migration tests prove all existing widgets are safe.
- Previous exact-main verification run 53307545428 failed at Kotlin compilation in WidgetFactoryCanvas because nested layout code referenced an implicit maxHeight receiver. The repair is included in the next exact-main verification; no successful verification is claimed yet.
- Still open: real Glance visual parity, launcher resize/clipping, Arabic font rendering, per-instance save/reload, repeated additions, counter/Daily Plan synchronization, and physical-device acceptance.



## Theme and preview follow-up — 2027-01-02
- Theme gallery remains visible while the widget inherits the app theme; selecting a theme card switches that widget instance to independent appearance.
- Editor preview resolves selected free text and saved dhikr bodies where available, and uses per-element color and opacity preferences. Dynamic content uses representative labels, not live values.
- The editor preview is not a pixel-perfect Glance renderer. Live launcher parity, resize/clipping, Arabic shaping, and physical-device validation remain required.


## Repeated canvas additions guard — 2027-01-02
- Centralized new-element placement in the domain layout engine.
- The starter grid has 24 distinct cells (3 columns × 8 rows); add controls disable at capacity rather than wrapping new elements over existing content.
- Added a JVM regression test for all 24 additions and the overflow guard.
- Existing saved element coordinates are not rewritten. Verify on exact-main CI and physical launcher before acceptance.
