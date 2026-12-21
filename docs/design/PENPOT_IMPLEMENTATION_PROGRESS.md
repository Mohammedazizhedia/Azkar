# Penpot implementation progress

Baseline: `main` at `78368bd8317013606ee206abfbe5c8fcdbd94df6` (2026-12-21).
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

## Remaining acceptance / explicit limitations

- A full encrypted backup of all app data is not yet implemented. The Settings shortcut currently opens the existing local content revision/integrity/rollback workflow only; it is not represented as a whole-device backup.
- Hosted Penpot workspace import remains unverified. The repository's canonical editable SVG/token handoff is the source used here.
- The prayer dashboard is governed by the separate approved `PRAYER_CARD_CALENDAR_DESIGN_SPEC_2026-12-11.md`, not one of the five Penpot boards; its remaining screen-level comparison is separate work.
- Exact visual acceptance on phone/tablet, portrait/landscape, light/dark, RTL, Arabic font availability and touch targets remains unverified without device inspection.

## Verification boundary

No automated tests, emulator, APK build, or physical-device validation were run, per the user's instruction. This branch is a source-level implementation pass and must not be described as device-validated or release-ready.
