# Penpot implementation progress

Baseline: `main` at `78368bd8317013606ee206abfbe5c8fcdbd94df6` (2026-12-21).
Canonical source: `docs/design/DESIGN_SOURCE_OF_TRUTH.md`.

## Implemented in this branch

- Replaced the app's shared Emerald Sanctuary light/dark color values in `AzkarVisualTokens` with the exact semantic colors from `design/penpot-import/tokens.json`.
- Removed Aurora radial glow from the shared `auroraBackground` helper; the canonical design uses a quiet matte canvas. The separate selectable Aurora A palette remains available.
- Aligned independent Home appearance defaults (dark/light canvas, card surface, card radius and image overlay) with the canonical Penpot tokens. Explicit user-saved overrides remain authoritative.
- Updated the Adhkar management hub with the V11 hero panel and Penpot's action hierarchy: content review, distribution matrix, count rules, occasions and group management.
- Preserved the approved Quran ornament drawable and its existing independent overlay binding; no placeholder Quran copy from the SVG was introduced.

## Not yet complete — do not mark the Penpot work closed

- Home: finish matching the board's progress-first hierarchy, quick-entry cards, last-read and plan cards; compare compact/tablet layouts.
- Quran Reader: compare the full reader shell, metadata, toolbar, selection/tafsir states and page-number relationship to the board while preserving verified Quran content, pure-white paper and the approved independent frame.
- Daily Plan: complete visual comparison for progress, task cards, Hijri/Gregorian calendar, date navigation and add-task states.
- Adhkar Management: finish matrix/reorder/review details against the board and verify every action lands on the existing functional workflow.
- Settings: complete the full section-rail, independent appearance controls, theme choices and backup panel comparison.
- Prayer, Calendar and Qibla: implement against the separate approved `PRAYER_CARD_CALENDAR_DESIGN_SPEC_2026-12-11.md`; this is not a sixth Penpot board.
- Responsive acceptance: phone/tablet, portrait/landscape, light/dark, RTL, Arabic font availability and touch targets.
- Hosted Penpot workspace import remains unverified and is not claimed by this code branch.

## Verification boundary

No tests, emulator, APK build, or physical-device validation were run for this branch. This progress document is not a claim of full design fidelity or release readiness.
