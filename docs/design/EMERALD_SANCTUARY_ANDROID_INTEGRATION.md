# Emerald Sanctuary — Android integration status

## Applied in this branch

- The default Android palette is the approved Emerald Sanctuary light/dark pair (merged separately through PR #164).
- The default surface behavior is matte/opaque. Glass remains available as an explicit user preference.
- The Home dashboard receives a restrained, low-opacity geometric background texture when Emerald Sanctuary is selected.
- Home cards inherit the Emerald palette and render without the glass glow by default.
- Quran page content remains independent from the decorative background layer; the Quran paper surface must stay white.

## Design source

The Penpot-ready package is maintained under `design/penpot-import/`:
- `azkar-v2-emerald-sanctuary.svg`
- `azkar-v2-component-library.svg`
- `tokens.json`

These are editable SVG/JSON handoff sources, not a native hosted Penpot workspace file.

## Remaining acceptance work

1. Apply and visually verify the same card, divider, typography, spacing and control rules on Quran Reader, Daily Plan, Adhkar Management, Prayer and Settings.
2. Verify light and dark mode on a narrow phone and a tablet layout.
3. Verify that enabling the optional glass preference still works and does not change stored user content or progress.
4. Confirm the Quran paper is pure white and ornament remains a separate presentation-only layer.
5. Run Android unit tests, Android test compilation, Kotlin compilation and lint before merge.
6. Build an APK only after this design integration PR and the Penpot handoff are merged and verified.

## Scope guard

This branch does not replace feature logic, repository ownership, navigation routes, Quran text, or persisted content. The Home background ornament is decorative only. Do not treat the SVG reference boards as Quran source content or as proof of device-level visual acceptance.
