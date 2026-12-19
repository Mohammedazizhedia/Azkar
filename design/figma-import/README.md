# Azkar V2 — Figma handoff source

## Figma destination
- Created Figma Design file: https://www.figma.com/design/Mq7Zc1cTGj8Lo9MYL8Ye30

## Deliverables
- `azkar-v2-emerald-sanctuary.svg`: editable vector board containing five RTL screen frames (Home, Quran Reader, Daily Plan, Adhkar Management, Settings). The SVG is grouped by stable layer IDs and uses editable text and vector shapes.
- `azkar-v2-component-library.svg`: reusable editable examples for buttons, cards, chips, toggles, progress, navigation, reader, recitation, and share components.
- `tokens.json`: canonical design tokens and visual rules.

## Import to Figma
1. Open the Azkar V2 — Emerald Sanctuary Design System file.
2. Import or drag `azkar-v2-emerald-sanctuary.svg` and `azkar-v2-component-library.svg` onto a Design page.
3. Ungroup the imported SVGs if individual child editing is needed. Text and shapes are vector objects; confirm Cairo / IBM Plex Sans Arabic / Amiri font availability before final typography adjustments.
4. Rebuild repeated card/button patterns as native Figma components and bind them to the values in `tokens.json`.

## Fidelity boundary
This is an editable vector handoff alternative, not a claim that the SVG has already been imported into the Figma document. Figma MCP writes are currently blocked by the Starter-plan tool-call limit. The existing design file was created, but its canvas could not be populated in this session. The SVG preserves the approved design direction and can be imported directly when Figma editing is available.

## Product constraints
- Quran paper is white; ornamental frames are separate vector layers.
- Quran text in the app must come from verified content packages, never from this illustrative board.
- The board is a design reference, not a functional prototype or a substitute for device acceptance.
