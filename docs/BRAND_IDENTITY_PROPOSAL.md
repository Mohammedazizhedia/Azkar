# Azkar Brand Identity — Proposal v0.2

**Status:** Expanded theme scope confirmed by user; final visual system and implementation remain under review — NOT FINALLY APPROVED  
**Product direction:** Spiritual Futurism  
**Scope:** Independent Azkar identity for Android and HarmonyOS  
**User decision (2026-12-04):** Retain all 16 proposed color directions as selectable theme candidates. Do not reduce the library to a shortlist.

## 1. Brand intent

Azkar should feel like a calm, trustworthy spiritual companion: contemporary and quietly intelligent, never clinical, gamified, loud, or ornamental for its own sake.

### Brand principles
1. Sakina first: visual calm, generous breathing room, restrained motion.
2. Clarity before decoration: Arabic text, repetition count, source, and completion state must be immediately legible.
3. Spiritual warmth, modern craft: deep mineral colors, warm light, subtle metallic accents, precise geometry.
4. Respectful interaction: no celebratory fireworks, streak pressure, guilt language, or manipulative engagement.
5. Trust and provenance: distinguish verified content from draft/unverified material with clear, non-alarming status treatments.
6. Inclusive by design: Arabic-first RTL, correct shaping, scalable type, strong contrast, tablet layouts, and accessible touch targets.

## 2. Proposed core visual territory

This is a starting proposal, not a locked palette.

- Primary mineral teal: #102A27 — depth, steadiness, night mode surfaces.
- Secondary deep teal: #1B4940 — elevated surfaces and selected states.
- Warm ivory: #F7F4EC — primary light canvas.
- Muted parchment: #EAE3D5 — secondary light surfaces.
- Antique brass: #D6B779 — restrained accent, progress and selected emphasis.
- Ink: #18211F — light-mode primary text.
- Muted sage: #52665E — secondary text, only where contrast is sufficient.
- Semantic success: #2F765A; warning: #8A5A22; error: #A33E3E. Semantic colors must never rely on hue alone.

### Contrast rules
- Body text and essential icons: WCAG 2.2 AA target, minimum 4.5:1.
- Large text and essential UI graphics: minimum 3:1.
- Never place small text directly on the brass accent unless measured contrast passes.
- Avoid opacity-only text hierarchy; use explicit accessible color tokens.
- Prototype pair checks: ivory on mineral teal ≈ 13.8:1; parchment-dark ink ≈ 13.1:1; antique brass on mineral teal ≈ 7.9:1. Recalculate all final state combinations in code before release.

## 3. Typography proposal

No DejaVu Sans.

Use a bundled, licensed Arabic-capable family after license and shaping validation. Candidate evaluation order:
- Noto Sans Arabic — robust UI readability and broad coverage.
- IBM Plex Sans Arabic — technical clarity with a distinctive contemporary voice.
- Noto Naskh Arabic — reserve for long devotional passages if UI sans shaping/readability tests show a benefit; do not mix families casually.

Latin companion: Inter or IBM Plex Sans, selected to harmonize with the approved Arabic family.

Typography roles:
- Arabic dhikr text: comfortable reading size, generous line height, carefully controlled line length.
- Titles and group labels: medium/semibold, not excessively heavy.
- Counts: tabular numerals where supported; stable width to prevent layout jitter.
- Sources and status metadata: smaller but never below accessibility and legibility thresholds.
- User font scaling must reflow cards rather than clip or overlap.

Before selecting a font, test: Arabic shaping, diacritics/tashkeel, Quranic marks, mixed Arabic/Latin, numerals, punctuation, fallback glyphs, Android and HarmonyOS rendering, and redistribution license.

## 4. Shape, iconography, and imagery

- Geometry: softly rounded rectangles and circles; consistent radius scale rather than arbitrary rounding.
- Cards: quiet surfaces with clear elevation/border separation; no excessive glassmorphism.
- Iconography: one coherent outline/filled family, consistent stroke, simple silhouettes, no emoji as primary controls.
- Brand mark exploration: abstract meeting of a luminous point, a protective arch, and a subtle orbital path. Avoid literal mosque/minaret clichés, generic crescent-only marks, and ornate calligraphy that harms small-size recognition.
- Motion: short, purposeful transitions; respect system reduced-motion settings. Counter feedback should be tactile and subtle, not game-like.
- Background motifs: optional extremely low-contrast geometric or orbital texture, never behind dense Arabic text.

## 5. Component and accessibility foundations

Create design tokens for:
- Color roles: background, surface, elevated surface, text, secondary text, border, accent, focus, success, warning, error.
- Typography: family, role, size, weight, line-height, letter spacing.
- Spacing: 4-point base scale.
- Shape: card, control, dialog, pill, and sheet radii.
- Elevation: border-first separation with restrained shadows.
- Interaction: default, pressed, focused, selected, disabled, loading, error, completed.
- Layout: compact phone, expanded phone, tablet, split-pane; safe areas and RTL/LTR.
- Accessibility: scalable text, minimum 48dp touch targets, screen-reader labels, focus order, contrast validation, reduced motion.

Every component must define Loading, Empty, Error, Success, Disabled, and Focus states where applicable.

## 6. Theme library — 16 directions retained

The user explicitly requested that every direction be retained. These are 16 selectable theme candidates within one coherent Azkar brand system, not 16 unrelated brands. Names and exact color values remain provisional and may be refined during contrast testing.

| # | Direction | Character | Main palette concept |
|---|---|---|---|
| 1 | Emerald Sanctuary | Signature, grounded, contemplative | Mineral teal, warm ivory, antique brass |
| 2 | Moonlit Indigo | Quiet night reading | Ink navy, moon silver, cool mist |
| 3 | Dawn Sandstone | Warm, natural daytime | Sand, clay, date-palm green |
| 4 | Jade Horizon | Fresh, balanced, modern | Deep jade, pale mint, soft gold |
| 5 | Obsidian Halo | High-contrast premium dark | Charcoal, graphite, restrained champagne |
| 6 | Pearl & Sage | Soft, minimal, restorative | Pearl, sage, olive ink |
| 7 | Twilight Plum | Reflective, elegant, distinctive | Deep plum, lilac-grey, muted copper |
| 8 | Desert Night | Heritage warmth without nostalgia | Midnight teal, dune, terracotta, brass |
| 9 | Sage Harmony | Calm, botanical, restorative | Soft sage, pale leaf, deep forest |
| 10 | Evening Rose | Gentle, warm, understated | Dusty rose, blush, muted berry |
| 11 | Serene Gray | Quiet, neutral, contemporary | Blue-grey, mist, charcoal |
| 12 | Soft Beige | Warm minimalism | Sand beige, cream, soft brown |
| 13 | Twilight Lavender | Airy, reflective, gentle | Muted lavender, lilac mist, plum |
| 14 | Dusty Rose | Soft, intimate, muted | Rose taupe, pale blush, muted rosewood |
| 15 | Dune Warmth | Earthy, sunlit, grounded | Dune, warm clay, cocoa |
| 16 | Mist Aqua | Fresh, light, tranquil | Mist aqua, pale seafoam, deep teal |

### Theme behavior requirements
- Retain all 16 directions in the theme library; do not silently remove or replace any.
- Every theme must provide Light and Dark variants, with separately tuned surfaces and semantic tokens rather than simple color inversion.
- Each theme must define background, surface, elevated surface, primary/secondary text, border, accent, focus, success, warning, and error roles.
- Maintain WCAG 2.2 AA contrast targets for all actual component states; adjust individual shades when needed without changing the theme's character.
- Arabic-first RTL, mixed Arabic/Latin, scalable text, tablet layouts, and screen-reader states must work consistently across all themes.
- Theme selection must not alter content, counters, user settings, or the meaning of status colors.
- Users may preview a theme before applying it and return to the previous theme safely.
- Provide a sensible system-following Light/Dark option in addition to manual mode selection.

## 7. Exploration and selection workflow

1. Keep all 16 directions in the proposal and future theme library.
2. Produce comparable sample screens for the full set, with representative screens for home, dhikr card, counter completion, and settings.
3. Test phone and tablet, Arabic RTL and mixed-language content, Light and Dark, and large text.
4. Run contrast and accessibility checks on actual component states.
5. Record detailed palette refinements and any explicit user approvals in docs/DECISIONS.md.
6. Only after the user approves the final visual system, implement tokens and migrate screens incrementally.

## 8. Explicit non-goals at this stage

- Do not replace the current app theme yet.
- Do not change the package ID, app icon, launch assets, or signing identity.
- Do not claim a final logo or final typeface.
- Do not create visual decoration that reduces Arabic text clarity.
- Do not mark Stage 2 or Stage 3 complete until review and user approval are recorded.

## 9. Acceptance criteria for this phase

- [ ] User reviews and approves the overall brand system.
- [ ] All 16 theme directions are represented in the theme library.
- [ ] Arabic and Latin typefaces pass rendering and license review.
- [ ] Every theme has validated Light and Dark token sets.
- [ ] Contrast matrix passes for text, controls, status, and focus states.
- [ ] RTL/LTR and phone/tablet token behavior is specified.
- [ ] Brand mark direction is approved.
- [ ] Design tokens and component-state catalog are ready for implementation.
- [ ] User explicitly approves before final visual implementation.


## 10. User review correction — 2026-12-05 (not approved)
The user explicitly rejected the current app themes as visually poor and not harmonious with the selected bilingual launcher icon, and asked where the promised 16 themes and customization are.

Important implementation truth:
- The 16 names above are retained design directions only. They are NOT currently implemented as 16 selectable, complete app themes.
- The current application UI is still wired to only four legacy palettes. The typed ThemeId model and preliminary widget mappings do not make the 16 app themes available to the user.
- Full in-app theme customization is NOT implemented. A theme enum or stored preference is not a customization UI.
- The current launcher icon is still old because the selected image file has not been imported into repository resources.

### Revised visual acceptance requirements
1. Obtain and inspect the exact selected bilingual Arabic/English icon before locking the brand palette. Use its actual dominant colors and visual character as the brand anchor; do not invent an unrelated palette or redraw/replace the selected mark.
2. Rework all 16 retained directions as coordinated variations of the same icon-led brand system. Each direction must visibly harmonize with the icon rather than behaving like an unrelated template.
3. Implement both Light and Dark variants for every direction, with independently designed surfaces, text, borders, accents, and semantic colors.
4. Add a real Theme Gallery in Settings: 16 named previews, Light/Dark/System mode, live preview before Apply, restore previous theme, and persist selection after process death.
5. Add practical customization controls: app background/surface/accent selection within safe palettes, Arabic text family and size, reading line-height, card density, corner radius, spacing, counter appearance, and separate widget appearance. Offer reset-to-theme-default.
6. Keep advanced custom colors optional; enforce readable foreground/background pairs and never permit low-contrast combinations for essential text/actions. Validate small text at 4.5:1 and large text/non-text UI at 3:1 as applicable.
7. Build comparable screenshots for all 16 directions on the same home and dhikr-reading screens, with icon shown alongside, before asking the user to approve.
8. Do not mark Stage 2 complete until all 16 are selectable, their Light/Dark variants work across the app, customization persists, and the user approves the visual result.

The Android Material 3 guidance supports role-based tonal palettes, coherent surface hierarchy, and accessible contrast; see https://developer.android.com/develop/ui/compose/designsystems/material3 and https://developer.android.com/codelabs/m3-design-theming?hl=en.
