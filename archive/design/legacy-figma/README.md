# Azkar V2 — Figma import source

This directory contains the editable vector source for the approved Emerald Sanctuary direction.

## Primary file

- `azkar-v2-figma-import.svg` — four grouped RTL screen compositions:
  - Quran reader with isolated white Mushaf paper
  - Daily Plan
  - Prayer dashboard
  - Adhkar management center

## Import into Figma

1. Create/open the Azkar V2 design file.
2. Drag the SVG onto a Figma page, or use **File → Place image**.
3. Ungroup the imported vector group; the named SVG groups identify screen regions and component families.
4. Convert repeated panels, buttons, chips, and headers into Figma components before extending the system.
5. Keep Quran text as a separate trusted data layer in the actual app; the Arabic strings in this visual source are only layout samples.

## Visual tokens

- Canvas: `#080D0C` / `#050908`
- Elevated surfaces: matte charcoal `#17201E`
- Gold: `#C49A4B` with a restrained `#F4D99A` highlight
- Emerald: `#123C35`
- Mushaf paper: opaque `#FFFEFA`
- RTL, Arabic-first typography: Cairo / IBM Plex Sans Arabic / Amiri
- Geometric ornaments are low-contrast and independent from Quran text.

## Delivery boundary

This is a layered vector import source, not a claim that an editable Figma cloud file has been created. The connected Figma workspace was unavailable during this run, so this source is the portable, version-controlled alternative and can be imported without losing vector geometry.
