# Azkar V2 — Approved Visual Design Contract

**Status:** User-approved visual direction; Android implementation in progress on main (acceptance not complete)  
**Approved:** 2026-12-18  
**Active integration line:** `main` (single source of truth)  
**Scope:** Daily Plan V2 only. V1, production routing, package identity, signing and stored data remain unchanged.

## Current implementation status — 2026-12-24

Implemented on main: shared Daily Plan geometry tokens; responsive Create cards; axis-colored Achievement progress cards; View group layout and 48dp reorder targets. The user's Build 29 screenshots exposed excessive stacked elevation, weak secondary-text contrast, RTL reversal of the aggregate progress ratio, and the bottom navigation covering part of the Adhkar reader viewport. Corrective changes are now on main: restrained surface depth/contrast, LTR numeric ratio rendering, and reader viewport reservation above bottom navigation. Build 29 passed package/version/stable-signature verification but predates these corrections; Build 30 is the next APK-only verification gate.

Still open: split View into clearly independent Adhkar/Quran/Prayer reading workspaces (current UI filters one shared View), full RTL/accessibility/overflow review, all eight phone/tablet × orientation × light/dark acceptance configurations, and user device acceptance of the corrective build. A successful APK build is not visual acceptance.


## 1. Approval and source of truth

The user explicitly approved the generated Azkar V2 visual concept and authorized its use in the application. This document turns that approval into the implementation contract. The approved visual is a direction reference, not evidence that the Android screens or an editable Figma file are complete.

Figma workspace: https://www.figma.com/design/rcG6Es3G7VkYDs2RShQE2C

## 2. Visual language

- Emerald Sanctuary: deep matte charcoal/black surfaces, subdued non-glossy gold for emphasis, restrained emerald accents, and warm ivory surfaces in light mode.
- Arabic-first RTL composition with clear hierarchy and comfortable reading line-height.
- Elevated cards with restrained depth, subtle borders and deliberate spacing; avoid glossy gradients, heavy glow, and decorative clutter.
- Preserve the approved Islamic geometric ornament language as a light supporting layer; never place ornament over Quran text or reduce text contrast.
- Distinguish Routine and Non-routine items consistently without relying on color alone.
- Use the existing app typography assets and verified Arabic font family; do not introduce an unverified font dependency.

## 3. Responsive acceptance matrix

The same information architecture must adapt deliberately to all four form factors, in both themes:

| Form factor | Orientation | Layout contract |
|---|---|---|
| Phone | Portrait | Single-column cards, compact top bar, bottom/segmented workspace navigation |
| Phone | Landscape | Two-pane where width allows; compact header and no clipped controls |
| Tablet | Portrait | Wider content column with balanced side margins; cards may use two columns |
| Tablet | Landscape | Master/detail or multi-column workspace; preserve readable card widths |

Each configuration must be checked in Light and Dark mode (8 acceptance configurations total). Do not scale a phone screenshot to fill a tablet.

## 4. V2 information architecture

- Three primary workspaces only: Create, View, Achievement.
- Create: Adhkar, Quran and Prayer; each axis offers Routine and Non-routine before its specific editor.
- View: independent Adhkar, Quran and Prayer reading/display workspaces; opening View must not launch an editor.
- Achievement: date-scoped progress and history across all axes, with daily/weekly/monthly/yearly summaries.
- Date navigation and V1 fallback remain visible and understandable without competing with the main task.

## 5. Component and interaction contract

- Reusable card, section header, axis selector, workspace tab, date navigator, progress indicator, status chip, and primary/secondary action components.
- Minimum touch target 48dp; readable Arabic at phone width; no clipped text, overlapping controls, or horizontal scrolling on phone portrait.
- Clear focus/pressed/disabled/selected states and adequate contrast in both themes.
- Closed dates remain read-only and visually distinct; errors and fallback states must be calm, explicit and actionable.
- Loading, empty, partial-progress, completed and closed-day states must each have a designed state.

## 6. Implementation boundaries

- Apply visual changes to the V2 destination and V2-specific components only.
- Keep V1 screens, data stores, routes and reminder behavior unchanged.
- Do not activate V2 globally, migrate user data, change package ID/signing identity, VERSION or BUILD_NUMBER, or merge PR #124 as part of visual adoption.
- Preserve V2 closure guards, date-scoped progress, stable IDs and V1 fallback.
- Do not create an APK until the visual implementation passes exact-head CI and is needed for device acceptance.

## 7. Closed implementation gates

1. Extract/centralize V2 design tokens and reusable Compose components.
2. Apply the approved visual hierarchy to the V2 shell and date navigation.
3. Restyle Create and its three axis editors without changing their persistence contracts.
4. Build separate View workspaces for Adhkar, Quran and Prayer.
5. Complete Achievement daily/weekly/monthly/yearly presentation.
6. Verify RTL, state restoration, touch targets, accessibility and overflow.
7. Validate all 8 responsive/theme configurations on emulator/device screenshots.
8. Run exact-head CI; then perform Huawei MatePad and Android phone acceptance.
9. Keep V1 fallback and all release gates intact until explicit acceptance.

A phase is closed only when its implementation and relevant tests are present. A visual mockup or documentation update alone does not close an implementation gate.


Adhkar reading-card layout is a separate in-progress acceptance item on main: the user's requested three-zone single-line header, full text body, collapsed metadata and left footer minus/value/plus row are implemented in source. Build 30 predates this card batch; Build 31 is the next verification candidate. Device acceptance is pending.