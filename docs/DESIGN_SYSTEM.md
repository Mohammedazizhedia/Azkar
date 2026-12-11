# Azkar Design System

## Direction

**Selected direction: HYBRID**

- Main, adhkar-list, prayer, and settings screens: Design A composition and color system.
- Single-dhikr focus mode: Design B interaction model (one dhikr per screen, large circular counter, swipe navigation).
- Aurora A and Aurora B remain separately selectable theme presets. Existing 28 theme presets are retained.

## Source of truth

- `androidApp/src/main/java/ai/bfb/azkar/AzkarVisualTokens.kt`: palette definitions, A/B colors, radii, spacing, motion, touch targets, Quran typography, and Aurora backgrounds.
- `androidApp/src/main/java/ai/bfb/azkar/GlassComponents.kt`: shared surface and icon primitives. Prefer opaque token surfaces for Design A; glass effects remain opt-in and must not be layered on every card.
- `androidApp/src/main/java/ai/bfb/azkar/AzkarDesignTokens.kt`: Compose typography provider and shared reading layout measurements.
- `androidApp/src/main/java/ai/bfb/azkar/AzkarFonts.kt`: offline font loading.

## Theme compatibility

The existing theme IDs are preserved. New IDs are appended only:

- `AURORA_A`
- `AURORA_B`

Do not reorder enum values because palette selection and legacy preferences use stable ordinal positions. New colors must be added to the token library and corresponding light/dark palette lists in matching order.

## Typography status

- Readex Pro, Amiri Quran, IBM Plex Sans Arabic (Regular/Medium/SemiBold/Bold), Noto Kufi Arabic, and Noto Naskh Arabic are bundled for offline use in `androidApp/src/main/assets/fonts` and loaded into app-private storage.
- IBM Plex Sans Arabic is available as an offline interface family; do not fetch it remotely or silently substitute another font.
- Quran text uses the bundled Amiri Quran family; the current size token is 22sp and line-height token is 45sp.

## Accessibility and layout

- RTL is enforced at the root Compose composition.
- Minimum touch target token: 44dp.
- Shared motion token: 200ms; reduced motion must bypass animation.
- Tablet content maximum width token: 720dp.
- Verify text contrast on actual light/dark surfaces and do not rely on translucent overlays to create contrast.

## Implementation status

- Aurora A uses an opaque screen/card surface treatment; legacy themes retain their saved glass settings.
- The dedicated Focus Mode dialog now uses a 190dp circular counter, tappable center, selected-theme gradient, and horizontal swipe navigation. It uses bundled Readex Pro for the adhkar body; Quran remains on Amiri Quran.
- This is an initial HYBRID slice, not completion of the app-wide redesign. Main, adhkar-list, prayer, and settings screens still need their full A layouts and device review.

Complete and validate screens incrementally, without changing domain logic or user-owned data.


## Arabic typography — offline families

The app bundles its Arabic font files in `androidApp/src/main/assets/fonts`; font loading decodes them once to app-private storage, so typography works offline.

- **IBM Plex Sans Arabic** — interface text, navigation, labels and dense information. Four bundled weights: 400, 500, 600 and 700.
- **Readex Pro** — alternative modern interface and dhikr typeface.
- **Noto Kufi Arabic** — short headings and section labels.
- **Noto Naskh Arabic** — long-form Arabic reading with clear traditional Naskh shapes and diacritics.
- **Amiri Quran** — Quranic text styling; retained as the dedicated Quranic face.

The UI font and adhkar font remain independently selectable in Settings > typography. Existing saved choices remain valid; new choices are additive. Font binaries and their OFL notices are stored with the app assets.


## Source reconciliation — 2026-12-11

The earlier statement that IBM Plex Sans Arabic was not bundled is superseded by the current `AzkarFonts.kt` and font assets. This correction reflects source inspection only; it does not claim the full HYBRID redesign, WCAG contrast audit or device validation is complete. The main/prayer/settings screen redesign remains incremental, and `MainActivity.kt` still needs controlled decomposition without changing domain behavior.
