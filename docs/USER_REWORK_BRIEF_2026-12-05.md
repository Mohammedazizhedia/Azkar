# Azkar — User Rework Brief (2026-12-05)

This brief records the user's latest acceptance feedback. It is additive to `docs/USER_ACCEPTANCE_REWORK_2026-12-05.md` and is a release-blocking product brief, not evidence that any feature has been implemented.

## User's explicit feedback

1. Prayer times: timezone is wrong; prayer times do not load.
2. Quran: no download link and no tafsir.
3. Design: current design is not professional enough; user requests a professional front-end designer/art direction pass, including a real Home screen.
4. Daily tasks: tomorrow's plan/tasks must be interactive and scheduled; items appear at their configured time and tapping an item deep-links to its exact destination section. Quran tasks must deep-link to the assigned reading range.
5. Qibla: no compass.
6. Dhikr groups: user cannot find/use create group; must be able to add a group, edit its name, and edit its current contents.
7. Widgets: no visible widget on the user's device; user rejects the current result and reiterates the previously discussed requirement for 30 or more widgets with genuinely different designs.

## Required product behavior and acceptance

### A. Home and visual direction
- Create a dedicated, obvious Home destination and a stable navigation model.
- Redesign the first screen with a professional Arabic-first visual system: deliberate hierarchy, typography, spacing, surfaces, iconography, micro-interactions, and responsive tablet composition.
- Keep the primary dhikr/counter content immediately visible; secondary tools must not bury the reading experience.
- Include clear destinations for Prayer & Qibla, Quran, Daily Plan, Widgets, Groups, and Settings.
- Preserve the sixteen existing calm theme directions; do not discard previously approved directions.
- Provide reviewable screen compositions before claiming the design is complete.

### B. Prayer times and timezone
- Resolve the actual device timezone dynamically from `ZoneId.systemDefault()`; never hardcode Cairo or UTC offsets.
- Recompute when device timezone/date changes and handle daylight-saving transitions.
- Provide opt-in location permission with a clear rationale and denial path; retain manual city/coordinate fallback.
- Load and visibly report loading, success, permission-denied, unavailable-location, and error states; never show blank cards or stale times as if current.
- Display resolved location, timezone ID, calculation method, Asr method, and correction offsets.
- Cross-check Egypt results against trustworthy local timetables before calling them accurate. The calculation engine is an estimate until validated.
- Provide retry and cached-last-known results with a clear stale label when offline.

### C. Quran, downloads, and tafsir
- Deliver an actual usable Quran reader, not only metadata models.
- Provide a clearly visible download/install action for the licensed Quran data package, with source, edition, size, checksum, progress, pause/resume, retry, storage check, and offline-ready status.
- Keep exact Quran text immutable and verify package checksums before activation.
- Provide tafsir selection and navigation attached to the current ayah; support only editions whose exact edition and redistribution rights have been checked.
- Initial candidate editions already recorded in the project: Ibn Kathir, al-Tabari, al-Sa'di, and al-Muyassar. Do not claim they are downloadable until package binaries and licenses are actually verified.
- Retain the user's selected Madarsoft Quran app as the primary reading-UX benchmark, while using Azkar's own brand identity.

### D. Interactive daily plan and tasks
- Create/edit/reorder/delete plan items; support today and tomorrow as separate plans.
- Each task has a scheduled local time, optional reminder, recurrence/day selection, completion state, and progress/target.
- At the scheduled time, show an in-app notification/card according to Android notification permission and background-execution constraints; do not promise exact background delivery if Android defers it.
- Tapping a task opens the exact destination: dhikr placement/group, prayer section, or Quran surah/ayah/page range.
- Quran range tasks must remain disabled until verified page/verse mapping is installed.
- Copy today's plan to tomorrow without mutating today's history; support templates and partial completion.
- Explain notification permission and allow quiet hours.

### E. Qibla compass
- Implement a live compass using Android rotation-vector / geomagnetic sensors, with permission-free sensor access where supported.
- Show a clear Qibla bearing, live needle, heading, accuracy/calibration status, and a calibration prompt when sensor accuracy is unreliable.
- Keep a numeric true-north bearing fallback when sensors are absent/unavailable.
- Do not label a static bearing calculator as a compass.

### F. Custom dhikr groups
- Make group management discoverable from Home and the groups area, not buried in settings.
- Support create, rename, description/color edit, add/remove adhkar, reorder groups and members, and delete with confirmation/undo.
- Provide explicit save/cancel and clear empty/error states.
- Preserve stable dhikr IDs, counters, favorites, notes, and group order.
- Verify the exact flow on a physical tablet; source-level repository support alone is not acceptance.

### G. Widgets — 30+ genuinely different designs
- Deliver at least 30 ready-to-add widget designs, not 30 color variants of one layout.
- Designs must vary in composition, information density, typography, geometry, and interaction: compact counters, large single-dhikr cards, morning/evening panels, prayer timetable, next-prayer countdown, date/time, Quran reading progress, daily plan, Qibla direction, favorites, mixed dashboard, and minimal/typographic layouts.
- Offer compact, medium, and expanded/responsive sizes where the launcher supports them.
- Each widget preview must match its actual rendered widget. Provide a gallery/catalog, category filters, preview, add/pin instructions, per-instance configuration, and a clear empty/unavailable state.
- Verify receiver/provider registration, widget discovery, pinning, resize, multiple instances, process death, reboot, and counter synchronization on the user's tablet.
- Do not count theme colors, background opacity, or rearrangements of the same single template as separate designs.

## Execution order (release blockers)
1. Stability and current-HEAD build validation.
2. Home/navigation and design system; expose Groups and all primary destinations.
3. Prayer timezone/location/load states and sensor-based Qibla.
4. Widget discovery/add flow and 30+ distinct preset catalog.
5. Quran reader/download pipeline and licensed tafsir packages.
6. Interactive daily plan with scheduled tasks and deep links.
7. Full tablet acceptance and signed APK.

## Truth and safety rules
- A source model, placeholder, metadata contract, or screen shortcut is not a completed feature.
- Do not fabricate prayer times, Quran text, tafsir, download links, or sensor readings.
- Do not bundle Quran/tafsir content until exact source, edition, license, integrity, and provenance are verified.
- Do not silently overwrite or reset user data.
- Do not claim widget availability, timing accuracy, compass calibration, or tablet compatibility before physical-device testing.
