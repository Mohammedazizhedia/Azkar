> **Source-of-truth update — 2026-12-21:** The active shared product UI source is now the canonical Penpot-ready package documented in [DESIGN_SOURCE_OF_TRUTH.md](DESIGN_SOURCE_OF_TRUTH.md). This V1 document remains a detailed Mushaf behavior/ornament specification only. Its older Figma status and color table are historical and are superseded by `design/penpot-import/tokens.json` for current shared palettes. The approved default Mushaf ornament is the separate `quran_ornamental_frame_approved.webp` runtime asset; keep Quran paper pure white and do not replace the approved artwork with a generic background or Canvas approximation. The Penpot SVG's Quran copy is placeholder text, never Quran content.

---

# Azkar Mushaf — Visual System v1

Status: design baseline prepared; Figma canvas authoring is pending Figma MCP quota reset. This document is the implementation source of truth until the editable Figma library is populated.

## Product direction
An original Azkar-native Mushaf experience. Use Madar Software's Quran app as a functional/interaction benchmark only; do not copy its code, artwork, proprietary page assets, or unlicensed fonts. Preserve the existing verified Quran page renderer and content pipeline.

## Design principles
1. Quran page is the primary reading surface, never a card nested in a dashboard.
2. Reading first: controls are compact, contextual, and hidden in immersive mode.
3. Islamic ornament is a separate decorative layer; it must never alter Quran glyphs, line layout, ayah positions, or source content.
4. Shared design language across reader, index, search, tafsir, audio, memorization, bookmarks, and settings.
5. Responsive layouts for phone/tablet, portrait/landscape, light/dark.
6. No decorative animation loops, heavy blur, or always-on effects that waste battery/RAM.
7. Every interactive element must have defined loading, empty, error, disabled, selected, and pressed states.

## Color tokens
| Token | Light | Dark | Usage |
|---|---|---|---|
| brand/emerald | #123D32 | #17483A | Primary actions, selected states |
| brand/emerald-deep | #092820 | #071D17 | App chrome, dark surfaces |
| accent/gold | #B99A5B | #C5A568 | Fine emphasis, ornament, progress |
| canvas/ivory | #F4EBDD | #101A17 | Mushaf page / app background |
| surface/raised | #FFF9F0 | #1B2924 | Panels and sheets |
| text/primary | #29271F | #E9E2D4 | Main UI text |
| text/secondary | #716B5F | #B8B2A5 | Secondary labels |
| border/subtle | #DED3C0 | #34463E | Separators and outlines |
| state/success | #397A57 | #78A987 | Completion |
| state/warning | #A87532 | #D4A45D | Warnings |
| state/error | #A34840 | #D47A70 | Errors |

Gold is an accent, never a default fill for every control. Avoid glossy gradients and thick gold borders.

## Typography
- Quran text: existing verified, licensed Uthmani/Mushaf font and rendering source only. Never substitute a UI font.
- Arabic UI: Cairo or IBM Plex Sans Arabic, subject to font availability and project licensing.
- Latin/numeric UI: Inter or system sans.
- Metadata: compact, high-legibility styles.
- Establish a consistent type scale: 12 / 14 / 16 / 18 / 22 / 28sp; Quran sizing is independently configurable.

## Shape, spacing, elevation
- 4dp base spacing; screen gutters 16dp phone / 24dp tablet.
- Controls radius 12dp; cards radius 16dp; sheets radius 24dp.
- Elevation is subtle and reserved for floating controls/sheets.
- Ornament strokes are thin, low-contrast, and independently configurable.

## Ornament system
Provide independent frame families: Andalusian, Ottoman, Mamluk, Mashrabiya, Minimal, None. Settings: frame family, color, opacity, stroke thickness, density, corner treatment, ayah medallion style. Selected default: Andalusian-inspired fine corner flourishes and restrained geometric rosettes, deep Azkar emerald (#123D32) with matte gold (#B99A5B), 68% opacity, 0.85 stroke thickness and 0.85 detail density. The existing verified Mushaf page artwork remains untouched: do not recolor, crop, overlay, or re-typeset its Quran text. The surrounding reader chrome follows Azkar's existing emerald surfaces; the page's own paper tone is preserved from the licensed page source. Decorations are a separate native-vector layer, clipped to the page frame and excluded from text measurement/accessibility reading order.

## Screen inventory and behavior
### 1. Reader — immersive
- Full-viewport Mushaf page surface; hide app bottom navigation and oversized app header.
- Tap reveals compact contextual toolbar; tap outside or timeout hides it.
- Horizontal page swipe with RTL-aware direction and no conflict with vertical scrolling/zoom.
- Page/surah/juz/hizb metadata remains discoverable but unobtrusive.
- No page-read progress increment merely because a page was opened.

### 2. Reader — assisted
- Compact toolbar: index, search, bookmark, tafsir, audio, display settings.
- Contextual ayah action sheet: tafsir, copy/share, bookmark, repeat, memorization.
- Tablet may show a side panel; phone uses bottom sheet.

### 3. Index and navigation
- Surah list with name, number, and verified metadata.
- Tabs/filters for surah, juz, hizb, page.
- Direct jump to page/ayah/surah.
- Current reading position is highlighted; list scroll position is restored.

### 4. Search
- Search field, clear action, query state.
- Results show surah and ayah references with a short matched excerpt.
- Selecting a result navigates to the canonical Quran location.
- Do not claim semantic search if only literal matching exists.

### 5. Tafsir and word meaning
- Original ayah remains visually distinct from explanatory content.
- Source/author and edition are visible.
- Phone: bottom sheet; tablet: side panel.
- Only display tafsir datasets whose provenance and license are verified.

### 6. Audio
- Compact player with reciter, surah/ayah, progress, play/pause, repeat range, speed.
- Download management and background playback only where supported and licensed.
- Audio availability/error states are explicit.

### 7. Memorization and revision
- Select surah/ayah range.
- Repeat ayah/range; hide/reveal text for recall.
- Record user progress without changing Quran source data.
- Distinguish planned, practiced, and verified mastery.

### 8. Bookmarks and notes
- Bookmark page/ayah/range with user-defined collections and colors.
- Personal notes remain separate from canonical content.
- Resume exact saved location.

### 9. Reader settings
- Light/dark/system theme.
- Quran font size and line spacing where renderer supports it safely.
- Frame family and ornament controls.
- Independent settings for reading surface and app chrome.
- Preview before applying; reset to defaults.

### 10. Home / Mushaf hub
- Continue reading, today's wird, khatma progress, bookmarks, and quick actions.
- Reuse existing daily-plan and wird sources; do not duplicate counters or create a second plan engine.

## Responsive rules
- Phone: one reading page, compact contextual actions, bottom sheets.
- Tablet portrait: larger page with controlled margins; optional contextual panel.
- Tablet landscape: page-centered reading; optional side panel only when requested.
- Maintain readable Quran glyph sizes; do not shrink page to fit decorative chrome.
- Respect system font scaling for UI while preserving Quran-specific sizing controls.

## Motion and accessibility
- Short transitions (120–180ms), no continuous ornament animation.
- Reduced-motion setting respected.
- 48dp minimum touch targets.
- RTL semantics and screen-reader labels for every icon-only action.
- Keyboard/focus order and contrast checked.
- Swipe alternatives available through previous/next page controls.

## Acceptance gates
- [ ] Existing Quran renderer and canonical source remain unchanged.
- [ ] Immersive reader hides bottom navigation and oversized header.
- [ ] Toolbar reveal/hide and page swipe work without gesture conflicts.
- [ ] Ornament customization never overlaps or alters Quran text.
- [ ] Phone/tablet portrait/landscape layouts verified.
- [ ] Light/dark modes and font scaling verified.
- [ ] Index/search/bookmark/tafsir/audio/memorization actions are wired to real behavior or explicitly marked unavailable.
- [ ] Quran integrity and accessibility tests pass.
- [ ] Exact-head CI is green.
- [ ] Physical acceptance on Huawei MatePad and an Android phone.

## Implementation pass — 2026-12-18

### Applied in the Android reader source
- The selected default is the Azkar-native Andalusian treatment: deep emerald `#123D32`, matte gold `#B99A5B`, 68% ornament opacity, 0.85 stroke scale, and 0.85 detail density.
- `QuranOrnamentalFrame.kt` now draws a light double-line frame, sparse geometric diamond accents, and corner rosettes as native Canvas vectors. No external image/font dependency was added.
- `QuranReaderScreen.kt` now hides the page counter/navigation strip together with the compact toolbar in immersive mode, rather than leaving a persistent control row over the reading experience.
- The ornament settings panel now has a live miniature preview, four style choices, five palette swatches, opacity/stroke/density controls, a true ornament-off preview, save, reset, and cancel behavior. The existing preferences remain the persistence layer.
- The existing QVP page renderer, source bytes, Quran text, and page geometry are not modified by the ornament layer.

### Review prototype
- `mushaf-visual-preview.html` is a responsive RTL companion preview for phone/tablet and light/dark themes. It includes the reader shell, page frame, navigation, index/search/bookmark panels, tafsir/audio/memorization panels, and interactive ornament controls.
- Its page body intentionally uses neutral layout placeholders, not Quran text. It is not a Quran source and is not the production reader.

### Validation and remaining gate
- Source changes are committed on `design/mushaf-visual-system-2026-12-18` and tracked in PR #134.
- This is not yet marked accepted: Android compilation/tests, CI on the exact head, TalkBack, phone/tablet portrait/landscape checks, and Huawei MatePad visual acceptance remain required.
- Figma MCP authoring remains blocked by the Starter-plan call quota. The existing Figma file is only a destination shell; no completed Figma screens or component library are claimed. The repository specification and preview remain the current design artifacts until Figma authoring access is available.

## Figma handoff
Target file: https://www.figma.com/design/j4FpTuPmO2bWd3CTVxRyKE
Planned pages: 00 Cover & principles; 01 Foundations; 02 Components; 03 Reader; 04 Navigation & discovery; 05 Tafsir & audio; 06 Memorization & bookmarks; 07 Responsive; 08 States & accessibility.
