# Azkar Brand Identity — Proposal v0.1

**Status:** Draft for user review — NOT APPROVED  
**Product direction:** Spiritual Futurism  
**Scope:** Independent Azkar identity for Android and HarmonyOS  
**Approval gate:** No final visual implementation, theme replacement, or logo lock-in until the user explicitly approves a direction.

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

## 6. Eight theme directions to explore

These are eight coherent theme directions within one brand system, not eight unrelated brands. Names and exact colors are provisional.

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

All eight must support Light and Dark variants, readable Arabic, semantic states, and the same interaction language. Theme changes must not alter meaning or reduce contrast.

## 7. Exploration and selection workflow

1. Review this proposal and select a preferred direction or request changes.
2. Produce comparable moodboards and sample screens for the leading directions: home, dhikr card, counter completion, settings, and content-integrity status.
3. Test phone and tablet, Arabic RTL and mixed-language content, Light and Dark, and large text.
4. Run contrast and accessibility checks on actual component states.
5. Record the user's selected direction and approval in docs/DECISIONS.md.
6. Only after approval, implement tokens and migrate screens incrementally.

## 8. Explicit non-goals at this stage

- Do not replace the current app theme yet.
- Do not change the package ID, app icon, launch assets, or signing identity.
- Do not claim a final logo or final typeface.
- Do not create visual decoration that reduces Arabic text clarity.
- Do not mark Stage 2 or Stage 3 complete until review and user approval are recorded.

## 9. Acceptance criteria for this phase

- [ ] User approves one brand direction or requests a revision.
- [ ] Arabic and Latin typefaces pass rendering and license review.
- [ ] Eight theme directions are represented consistently.
- [ ] Contrast matrix passes for text, controls, status, and focus states.
- [ ] RTL/LTR and phone/tablet token behavior is specified.
- [ ] Brand mark direction is approved.
- [ ] Design tokens and component-state catalog are ready for implementation.
- [ ] User explicitly approves before final visual implementation.
