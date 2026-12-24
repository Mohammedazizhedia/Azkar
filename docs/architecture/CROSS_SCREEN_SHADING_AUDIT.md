# Cross-screen shading and shadow root-cause audit

**Status:** Accepted for an upcoming release; audit opened on `main` at `6b3c1d959bbbf4ab7b19157f7fe18ea56883eaf4` (2026-12-24). No visual code has been changed and no APK has been built.

## User-visible problem

Unwanted shading / shadow-like darkening appears across multiple areas, including Adhkar, Daily Plan, Prayer, and other screens. The task is application-wide: identify every source and interaction, then fix the underlying shared causes without flattening the approved 3D visual language.

## Confirmed source findings

1. **Shared glass primitive — `GlassComponents.kt`**
   - `AzkarGlassSurface` treats reduced opacity OR non-zero glow as `glassActive`.
   - When active, it automatically adds a Compose shadow of `(0.5 + glow * 1.5)dp` and replaces a solid fill with a three-stop gradient containing white, tint, and accent alpha layers.
   - Therefore transparency/glow settings can unintentionally activate both a shadow and visible tonal shading at once. These are separate visual effects but are currently coupled.
   - `AzkarGlassIconTile` also adds shadow whenever `enabled` is true, even when glow is zero (minimum 0.5dp).

2. **Prayer dashboard — `PrayerDashboardScreen.kt`**
   - Many content sections call the shared `AzkarGlassSurface` with screen-level `glassOpacity` and `glassGlow`, so one shared implementation can reproduce the effect across several Prayer cards.
   - The countdown card explicitly sets `shadowElevation = 0.dp`; this shows that not every dark edge on this screen is a Material shadow. The glass fill/gradient and other surface treatments must be inspected separately.

3. **Home dashboard — `MainActivity.kt`**
   - Several home cards expose an `ELEVATED` style with explicit 5dp or 6dp shadow elevation.
   - `HomeQuickAction` uses `(1 + glassGlow * 4)dp`, which creates a minimum 1dp shadow even when glow is zero.
   - Home dashboard tiles wrap the glass primitive in a Material3 `Surface`; the outer Surface has zero shadow, but the inner glass component can still add its own effects.
   - The home screen also has separate translucent accent fills and background gradients; these must not be mislabeled as shadows.

4. **Adhkar reader — `AdhkarReadingCard.kt` / `AdhkarTextSurface.kt`**
   - The reader card's explicit `.shadow(0.dp)` does not create a conventional drop shadow.
   - The text surface uses an accent/background gradient with alpha values. A user may perceive this as shading even when elevation is zero.
   - The reorder-target drawing overlay is state-specific and must remain distinct from always-visible card styling.

5. **Daily Plan token**
   - `AzkarVisualTokens.DAILY_PLAN_CARD_ELEVATION_DP` is declared as 7dp. Its actual call sites and whether it contributes to the current Daily Plan rendering still need a repository-wide reference audit; do not assume this constant is active merely because it exists.

## Root-cause model to verify

The strongest confirmed systemic issue is **effect coupling and duplicated visual layers**: a shared glass component derives shadow from opacity/glow, while individual screens and home components also apply their own elevation, gradients, translucent accent fills, and nested surfaces. As a result, a screen can look shaded even when one particular Surface reports zero shadow elevation. The final audit must determine which layers are actually active for each user theme and setting.

Material3 also has two distinct concepts: shadow elevation (drop shadow) and tonal elevation (surface color overlay). Parent Surface tonal elevation can accumulate through nested surfaces. Every relevant Surface chain must be checked explicitly rather than treating all darkening as a drop shadow.

## Permanent fix direction

- Separate **surface fill**, **tonal tint**, **shadow**, **glow**, and **state overlay** into independent controls. Opacity or glow must never implicitly enable a shadow.
- Establish one shared depth contract and tokens for flat, restrained raised, and floating elements. Default cards should not receive accidental elevation; use explicit, intentional depth only where the hierarchy needs it.
- Make the shared glass primitive default to no shadow. If a screen intentionally needs depth, pass an explicit depth token/parameter rather than inferring it from opacity or glow.
- Remove unconditional minimum shadow from icon tiles and quick actions unless a reviewed design explicitly requires it.
- Prevent nested parent/child elevations from stacking. Set Material3 shadow/tonal elevation explicitly where needed and use surface colors/borders/shape contrast to preserve the approved 3D look.
- Keep decorative gradients and selected/reorder/pressed overlays, but ensure they are deliberate, low-noise, and not mistaken for persistent shadows.
- Do not globally set every elevation to zero or flatten the UI; retain approved card hierarchy and the matte black / emerald / restrained gold identity.

## Audit and delivery plan

1. Inventory all Compose shadow/elevation APIs, shared glass components, alpha/gradient overlays, custom draw layers, and nested Material3 surfaces across the full Android UI source.
2. Trace actual runtime values and preference defaults for every screen, theme, and card style. Record each effect as intentional or accidental.
3. Build a screen/component matrix for Adhkar, Daily Plan, Prayer, home, settings, drawers, and other shared surfaces. Identify common source(s) and screen-specific exceptions.
4. Implement the smallest shared fix first, then remove duplicate per-screen patches and dead/unused depth tokens only after reference verification.
5. Add regression checks for the shared visual contract and capture/review screenshots in light/dark, phone/tablet, portrait/landscape. Confirm text contrast, borders, focus/selected states, and intentional 3D depth.
6. Update `PROJECT_STATE.md`, `ROADMAP.md`, and `CHANGELOG.md` with exact evidence and remaining device acceptance. No APK or emulator unless explicitly requested.

## Acceptance criteria

- No unexplained persistent dark halos, gray veils, muddy fills, or stacked shadows on Adhkar, Daily Plan, Prayer, or other audited screens.
- Shadow and tonal tint can be independently reasoned about; changing opacity/glow alone does not create a new drop shadow.
- Approved raised cards still read as 3D through controlled hierarchy, shape, border, and surface contrast.
- No regression in readability, selected/completed states, drag targets, scrolling, or touch targets.
- All 8 combinations are reviewed: phone/tablet × portrait/landscape × light/dark.
- Build/test/device evidence is reported accurately; CI alone is not visual device acceptance.
