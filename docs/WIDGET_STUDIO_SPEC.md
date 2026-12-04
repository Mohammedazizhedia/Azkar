# Widget Studio — Product and Engineering Specification

Status: planned / not implemented
Version: 0.1
Date: 2026-12-04

## Current verified baseline

The Android app currently registers a single Jetpack Glance widget through `AzkarWidgetReceiver`, `AzkarWidget.kt`, and `res/xml/azkar_widget_info.xml`. The widget is static: it renders a hard-coded Arabic dhikr and a prompt to open the app. It does not read the approved content package, display persisted counter progress, expose counter actions, provide per-instance configuration, or offer multiple layouts. This document does not claim those capabilities exist.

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
