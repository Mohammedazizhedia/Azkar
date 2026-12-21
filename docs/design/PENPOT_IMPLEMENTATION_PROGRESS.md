# Penpot implementation progress

Baseline: current `main` at `58abddd3062fc480f86550dafe8904e72df93f63` (2026-12-21). Initial screen pass merged in PR #179 (`79b154242158e2a0230ee9f7aecb21cdebfb1e1e`); this branch carries the clean follow-up delta.
Canonical source: `docs/design/DESIGN_SOURCE_OF_TRUTH.md`.

## Implemented in this branch

- Replaced the shared Emerald Sanctuary light/dark semantic colors with the canonical Penpot values, set dark as the fresh-install default, matched 16dp/20dp card radii, and removed Aurora radial glow from the shared matte background. The separately selectable Aurora A/B palettes remain available.
- Aligned independent Home appearance defaults and typography colors with the Emerald Sanctuary palette while preserving explicit user-saved overrides.
- Reordered Home to the Penpot progress-first hierarchy: daily-wird progress hero, morning and Mushaf quick cards, next-prayer card, then secondary activity/evening access. The Home title/subtitle now match the reference.
- Updated Adhkar Management with the V11 hero and Penpot action order: group management, distribution matrix, count rules, content review, then Hijri occasions.
- Matched Daily Plan's progress hero to the emerald/gold reference and replaced the generic seven-day bar chart with a selectable seven-day achievement calendar.
- Updated Settings with the Emerald Sanctuary hero, direct shortcuts for Home appearance, Quran reader settings, curtain/bubble settings, saved colors, and local content revision history. Added persistent saved accent-color swatches (up to eight) in Appearance Studio.
- Fixed the Quran orientation default: entering the reader now requests portrait. Added a persisted optional landscape setting in Quran settings; legacy preference files default safely to portrait.
- Preserved the approved Quran frame drawable as a separate overlay and kept the Quran page white and independent. The SVG's explanatory sample text is not used as Quran content.
- Matched the canvas to Penpot's dark/light diagonal gradient and nested geometric pattern; IBM Plex Sans Arabic is now the fresh-install UI/Home default.
- Added the Home last-read resume card and moved the detailed daily-plan card after the prayer card to follow the board's information order.
- Split Settings shortcuts into distinct side-curtain and floating-bubble entries.
- Applied the matte/gold edge treatment to the prayer countdown and timetable cards.
- Added row-to-date prayer calendar access with a Saturday-first month grid showing Gregorian and Hijri day numbers, dual Hijri/Gregorian month labels, month navigation and direct date picker.
- Added confirmed per-prayer minute correction (±30 minutes) with base/current/result preview; corrections now apply to both calculated and manual timetables and invalid time order is rejected before save.

## Remaining acceptance / explicit limitations

- A full encrypted backup of all app data is not yet implemented. The Settings shortcut currently opens the existing local content revision/integrity/rollback workflow only; it is not represented as a whole-device backup.
- Hosted Penpot workspace import remains unverified. The repository's canonical editable SVG/token handoff is the source used here.
- The prayer dashboard is governed by the separate approved `PRAYER_CARD_CALENDAR_DESIGN_SPEC_2026-12-11.md`, not one of the five Penpot boards. Remaining: full unified Hijri month-grid/date-jump behavior, Qibla card comparison, and full prayer-tablet layout review.
- Exact visual acceptance on phone/tablet, portrait/landscape, light/dark, RTL, Arabic font availability and touch targets remains unverified without device inspection.

## Verification boundary

No automated tests, emulator, APK build, or physical-device validation were run, per the user's instruction. PR #179 is merged; PR #180 is the clean follow-up based on current main. This branch is a source-level implementation pass and must not be described as device-validated or release-ready.
