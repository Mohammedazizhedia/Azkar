# Azkar V2 — Penpot design handoff

## Decision
Penpot is the selected free/open-source design workspace for this project. Figma is no longer a dependency or acceptance target. The earlier Figma file was created but its canvas was not populated; it is not part of the active workflow.

- Official workspace: https://penpot.app/
- Browser editor: https://design.penpot.app/
- Penpot is open source, supports SVG-based editable design, components, prototypes, design tokens, and developer inspection. The hosted free workspace is sufficient for this handoff; self-hosting is optional.

## Source package
- `azkar-v2-emerald-sanctuary.svg`: five RTL visual reference screens — Home, Quran Reader, Daily Plan, Adhkar Management, Settings.
- `azkar-v2-mushaf-focus.svg`: dedicated portrait and landscape Mushaf reference with independently layered ornament, page medallion, compact reader chrome, focus mode, glyph-color states, and selection actions. Quran lines are explicitly placeholders, never app content.
- `azkar-v2-component-library.svg`: editable vector examples for buttons, cards, chips, toggles, progress, navigation, reader, recitation and sharing.
- `tokens.json`: semantic dark/light palettes, typography, spacing, radii, elevation and product constraints. The Mushaf paper token remains white in both modes.

## Import into Penpot
1. Open the Penpot browser editor and create a design file named **Azkar V2 — Emerald Sanctuary**.
2. Import each SVG from this folder as a separate page/board (or drag the SVG files onto the canvas).
3. Ungroup imported SVGs to edit individual text and vector objects. Install Cairo / IBM Plex Sans Arabic / Amiri where available.
4. Convert repeated buttons/cards/navigation patterns into native Penpot components and apply values from `tokens.json`.
5. Apply the matching `themes.dark` or `themes.light` semantic palette; do not hardcode mode-specific component colors.
6. Keep Quran paper pure white and the ornamental frame as a separate layer. Never use illustrative Quran text from these boards as app Quran content.

## Scope and honesty
This repository now contains the Penpot-ready source package and removes Figma from the active workflow. The SVGs are editable vector imports, not a completed native Penpot workspace file. Creating the hosted Penpot file requires signing into the user's Penpot account and importing the package there; no account or design file is claimed to have been created by this commit.

The boards are design references, not a functional app prototype and not proof that the Android screens have been updated. Device visual acceptance remains a separate product gate.


## Mushaf focus board
The dedicated board separates the white page, ornament frame, and page medallion into independent named SVG groups. The page and its ornament/medallion are intended to share one zoom transform. It defines portrait and landscape focus compositions, text-glyph color examples (not background highlights), and the selected-ayah action rail. Treat all sample Quran-like lines as non-script placeholders; production rendering must continue to use the verified Quran package only.
