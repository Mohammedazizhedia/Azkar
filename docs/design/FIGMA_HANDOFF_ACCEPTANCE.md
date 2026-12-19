# Azkar V2 — Figma Handoff Acceptance

## Source package
- `design/figma-import/azkar-v2-emerald-sanctuary.svg`: five RTL screen frames.
- `design/figma-import/azkar-v2-component-library.svg`: reusable button, card, chip, toggle, progress, navigation, reader, recitation, and share references.
- `design/figma-import/tokens.json`: color, typography, spacing, radius, elevation, and design principles.
- `design/figma-import/README.md`: destination and import steps.

## Visual constraints
- Deep matte black and emerald with restrained non-glossy gold.
- Mushaf paper remains bright white and separate from ornament layers.
- Arabic-first RTL; use Cairo / IBM Plex Sans Arabic / Amiri after confirming font availability.
- The boards are visual references only. They do not supply Quran text or replace the verified Quran package.

## Import acceptance
1. Import both SVG boards into the created Figma Design file.
2. Ungroup and verify each screen/component group retains its stable IDs and editable vector/text elements.
3. Rebuild repeated cards, buttons, chips, and navigation as native Figma components.
4. Map component styles to `tokens.json`.
5. Compare the native reader against the actual Android app at phone/tablet sizes and portrait/landscape.

## Fidelity boundary
The SVGs and token file are committed and validated as source assets. The Figma canvas is not claimed as populated until the imported layers and native components are visible in the destination file. The connected Starter-plan Figma write quota prevented that final canvas operation in this session.
