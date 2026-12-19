# Azkar V2 — Penpot design handoff

## Decision
Penpot is the selected free/open-source design workspace for this project. Figma is no longer a dependency or acceptance target. The earlier Figma file was not populated and is not part of the active workflow.

- Official workspace: https://penpot.app/
- Browser editor: https://design.penpot.app/
- The hosted free workspace supports editable SVG imports, reusable components, prototypes and design tokens.

## Source package
- `azkar-v2-emerald-sanctuary.svg`: five RTL visual reference screens — Home, Quran Reader, Daily Plan, Adhkar Management and Settings.
- `azkar-v2-component-library.svg`: editable vector examples for buttons, cards, chips, toggles, progress, navigation, reader, recitation and sharing.
- `tokens.json`: canonical colors, typography, spacing, radii, elevation and product constraints.

## Import into Penpot
1. Open the Penpot browser editor and create a design file named **Azkar V2 — Emerald Sanctuary**.
2. Import each SVG from this folder as a separate page/board (or drag the SVG files onto the canvas).
3. Ungroup imported SVGs to edit individual text and vector objects. Install Cairo / IBM Plex Sans Arabic / Amiri where available.
4. Convert repeated buttons/cards/navigation patterns into native Penpot components and apply values from `tokens.json`.
5. Keep Quran paper pure white and the ornamental frame as a separate layer. Never use illustrative Quran text from these boards as app Quran content.

## Scope and honesty
This repository contains the Penpot-ready source package. The SVGs are editable vector imports, not a completed native Penpot workspace file. Creating the hosted Penpot file requires signing into the user's Penpot account and importing the package there; no account or design file is claimed to have been created by this commit.

The boards are design references, not a functional app prototype and not proof that Android screens have been updated. Device visual acceptance remains a separate product gate.
