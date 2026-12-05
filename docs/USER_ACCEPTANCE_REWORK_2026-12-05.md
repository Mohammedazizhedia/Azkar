# User Acceptance Rework — 2026-12-05

This document records the user's direct device feedback. It supersedes assumptions that the current screens are acceptable merely because corresponding source files exist. Nothing below is considered complete until it passes automated tests and physical-tablet acceptance.

## Release gate 0 — Stability (block all feature rollout)
- Reproduce and fix app freezes, unexpected exits, and crashes while navigating, counting, opening the file picker, importing, and returning from background.
- Add crash-safe state restoration and guard expensive work off the main thread.
- Add structured local diagnostics (redacted; no adhkar/private notes in logs).
- Acceptance: 30-minute mixed-use session on the target tablet, repeated screen transitions, process recreation, and import; no ANR/crash/data loss. Capture logcat for any failure.
- Current status: user reports freezes and unexpected exits; not reproduced or resolved yet. CI instrumentation currently fails before a verified physical-device result; see run #661.

## Release gate 1 — Home reading-first layout
- Remove the tall stack of large navigation buttons and excessive greeting/spacing from the top of the home screen.
- Make the adhkar reading/counter list the dominant area (target at least 70% of usable height on a typical portrait tablet after compact app bar and essential filters).
- Move secondary navigation to a compact bottom bar, navigation drawer, or compact icon/label row; avoid duplicate large controls.
- Keep section/subgroup filtering available without pushing the actual adhkar below the fold.
- Acceptance: at first launch, the first dhikr card and counter are visible without scrolling; on tablet, the reading area is visibly dominant; font scaling and RTL remain usable.

## Release gate 2 — Selection and user-managed groups
- Tap a dhikr card to toggle selection when selection mode is active; provide a clear selection-mode entry/exit.
- Add explicit Select all and Clear selection actions for the current filtered list.
- Create a custom group; rename it; delete with undo/confirmation; reorder groups; reorder items inside a group; add/remove items; preserve stable IDs and counter progress.
- Selection of custom groups must resolve to their member dhikr IDs for share/export.
- Acceptance: create two groups, rename/reorder both, reorder items, restart app, verify order and membership persist; select one item by tapping its card; select all/clear all; share/export selected group.

## Release gate 3 — Settings redesign
Replace the current long, dense dialog with dedicated, categorized settings screens:
- Appearance: all 16 retained palettes, Light/Dark/System, font family/size, card density, spacing, Arabic typography preview.
- Reading & counter: default repetition, per-section/per-item overrides, completion behavior, haptics, sound, keep-screen-on, counter button size.
- Home layout: compact/comfortable density, visible sections, filter placement.
- Widgets: instance management and presets.
- Prayer & location: permission-gated automatic location, manual fallback, calculation method, Asr method, high-latitude rule, per-prayer offsets, time format, timezone.
- Data: import/export, backup/restore, privacy.
- Acceptance: each control changes a visible behavior, persists after process death, and has a reset-to-default option where appropriate.

## Release gate 4 — Daily plan and analytics dashboard
- Create a real dashboard screen (not a small statistics dialog).
- Allow named daily plans and reusable templates.
- Plan items may include morning/evening adhkar, any adhkar collection or custom group, free dhikr, Quran surahs, juz, hizb, or page ranges (only when a verified Quran package with page mapping is installed).
- Each item has a target, schedule/day selection, optional reminder, completion state, and progress.
- Dashboard: today's planned vs completed count and percentage, per-task progress, remaining items, streak, weekly/monthly charts, category breakdown, and plan history.
- Allow a "tomorrow" plan to be created/copied/edited independently.
- Analytics must distinguish planned completion from raw counter taps and Focus Mode sessions.
- Acceptance: create a plan containing morning/evening adhkar, a custom group, and Quran range; complete part of it; verify percentages and charts; copy it to tomorrow and edit without altering today.

## Release gate 5 — Prayer location and timings
- Add opt-in Android location permission flow with a clear explanation and graceful denial path.
- Resolve coordinates from device location only after permission; allow manual city/coordinates fallback and remember the user's choice.
- Calculate today's and tomorrow's prayer times automatically for the resolved coordinates, selected method, timezone, and Asr rule; show next prayer/countdown.
- Show the selected location and calculation method, and allow manual per-prayer corrections.
- Add trusted timetable cross-checks for Egyptian cities/seasons before claiming local accuracy.
- Acceptance: test location granted/denied, location unavailable, manual fallback, timezone/DST, and comparison with trusted local schedules.
- Current source has offline calculation and manual coordinates; automatic location and verified local accuracy are not complete.

## Release gate 6 — Actual launcher widgets
- Verify Android manifest receiver/provider registration and launcher discovery on a physical tablet.
- Provide a simple "Add widget" walkthrough and at least one working compact widget that updates after app changes.
- Ensure app-linked counter and independent dashboard widgets are both available and multiple instances preserve independent configuration.
- Acceptance: add widget from launcher, resize it, add a second independent instance, edit each configuration, reboot, and verify both remain visible and update within Android scheduling constraints.
- Current source contains Glance widget implementation/configuration, but physical launcher availability and behavior have not been validated; user reports no widget visible.

## Release gate 7 — User-selected launcher icon
- Use only the exact bilingual Arabic/English icon selected by the user.
- Previously supplied Google Drive file ID: 1etRbqG3IFllQd7PW4q8LuzUkJuEElLk3.
- The image bytes are not currently present in the repository and the Drive link was not retrievable through the connected GitHub/Dropbox tools.
- Do not substitute a generated or unrelated icon. Once the user attaches the original image in chat, prepare adaptive foreground/background and legacy launcher densities, update manifest resources, and verify installed icon after signed update.

## Current verified observations from source review
- Main screen stacks a greeting, four large navigation buttons, multiple filter/selection rows, a Focus Mode button, and only then the LazyColumn; this matches the user's report that the reading area is crowded out.
- Selection currently relies on per-item checkboxes plus a "select current group" action; there is no obvious tap-card selection flow or explicit clear-all for the current filtered list.
- Custom group model/repository supports persistence, but the current picker only exposes delete; rename and ordering controls are absent.
- Statistics are currently shown in an AlertDialog with text and simple progress bars, not a full daily-plan dashboard.
- Settings are currently one dense AlertDialog, not categorized settings pages.
- Prayer dashboard uses manually configured coordinates; automatic location flow is not implemented.
- Glance widget source exists, but physical launcher visibility has not been proven.
- The bilingual icon asset is still absent from repository resources.

## CI state at this checkpoint
- Workflow run #661, attempt 2, completed with overall failure because Android instrumentation failed.
- JVM unit tests passed; Debug and signed Release APK packaging, signature/metadata verification, checksum preparation, and artifact uploads passed.
- This does not establish physical-device stability or widget behavior. Do not call the build a validated release.
