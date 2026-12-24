# Cross-screen shading and shadow root-cause audit

**Status:** Accepted for an upcoming release; audit opened on `main` at `6b3c1d959bbbf4ab7b19157f7fe18ea56883eaf4` (2026-12-24). No visual code has been changed and no APK has been built.

## User-visible problem

Unwanted shading / shadow-like darkening appears across multiple areas, including Adhkar, Daily Plan, Prayer, and other screens. The task is application-wide: identify every source and interaction, then fix the underlying shared causes without flattening the approved 3D visual language.



## Deep source trace — 2026-12-24 (runtime values and cross-screen propagation)

This section refines the initial audit using the current main source. It records verified call paths, not a visual-device diagnosis.

### Runtime settings and shared propagation

- AccessibilitySettings defaults glassEnabled=false, glassOpacity=0.76, and glassGlow=0.24. The settings repository also falls back to opacity 0.76 and glow 0.24. Therefore the shared-glass path is not automatically active for a fresh default settings object, but it can be active for a user who enabled glass or has saved preferences.
- MainActivity derives useGlassSurfaces from the selected theme and glassEnabled, adjusts opacity by material (FROSTED/CRYSTAL/LIQUID/CLEAR), then passes the resolved surface alpha and glow to the Prayer dashboard. The actual result depends on persisted settings, theme and material—not only the Prayer screen's function defaults.
- When AzkarGlassSurface sees opacity below 0.999 OR glow above zero, it both adds shadow() and switches to a layered gradient. These effects are currently inseparable. The shadow formula has a non-zero 0.5dp floor whenever the condition is active.

### Confirmed screen-specific contributions

- Prayer: multiple sections use AzkarGlassSurface with the runtime opacity/glow passed from MainActivity. The countdown Surface sets shadowElevation=0.dp, proving that a darkened edge elsewhere cannot be attributed to Material shadow alone.
- Daily Plan V2: the outer workspace and several inner surfaces explicitly use zero tonal and shadow elevation. However, axis/create cards use shadowElevation=1.dp, selected segment controls use 1.dp, and AzkarGlassIconTile(enabled=true) still creates its own minimum 0.5dp shadow even when glow=0. This is a concrete source of small shadows inside a largely flat plan screen. The declared 7dp Daily Plan token is not evidence of an active 7dp runtime shadow; its call sites still require a repository-wide reference check.
- Home: the home dashboard tile's outer Material3 Surface has zero shadow, but its inner glass surface and icon tile can add shadows independently. HomeQuickAction always sets at least 1dp shadow (1 + glassGlow * 4). Separate home cards can intentionally use 5dp/6dp when their resolved style is ELEVATED. Thus some home shading remains even when Emerald Sanctuary sets palette glow to zero.
- Adhkar reader: AdhkarReadingCard explicitly uses .shadow(0.dp), so that modifier is not the cause. AdhkarTextSurface and the card background use multi-stop alpha gradients (including accent alpha), which can create a persistent shaded/toned appearance without any drop shadow.

### Refined root-cause conclusion

The evidence supports multiple simultaneous mechanisms, not one universal shadow bug:

1. Shared glass effect coupling: opacity/glow activates both drop shadow and gradient tint.
2. Unconditional minimum shadows in shared icon tiles and Home quick actions.
3. Explicit small elevations on selected Daily Plan surfaces and optional larger elevations on Home cards.
4. Alpha gradients/translucent fills that look like shading but are not shadows.
5. Possible additional Material3 tonal overlays or parent/child elevation stacking on surfaces not yet fully inventoried; these remain audit targets, not confirmed causes in every screen.

### Final implementation contract

- Replace inferred glassActive behavior with independent, explicit parameters for opaque/translucent fill, decorative tint/gradient, glow, shadow elevation and interaction-state overlay.
- Shared surfaces and icon tiles default to zero drop shadow. enabled, opacity or glow must not implicitly create elevation.
- Add one documented depth scale (FLAT, SUBTLE, FLOATING) with explicit opt-in. Default content cards and quick actions are flat; only specifically approved hero/floating components may opt in.
- Remove the unconditional 1dp HomeQuickAction shadow and the icon-tile minimum shadow. Review the 1dp Daily Plan axis/selected shadows; replace them with border/accent/fill state treatment unless an approved interaction explicitly requires elevation.
- Keep the home 5dp/6dp elevated style only if the user selected it and the design review confirms it is intentional; do not stack it with an inner glass shadow.
- For Adhkar gradients, make the default card/text fill solid and theme-aware. Retain only an explicitly selected decorative treatment with a controlled low alpha; do not use gradient opacity as a substitute for surface depth.
- Explicitly set both shadowElevation and tonalElevation on Material3 surfaces where the contract requires flatness. Audit parent/child chains to avoid additive depth.
- Preserve state overlays (pressed, selected, reorder target, disabled) as separate transient states; they must not look like a persistent gray veil.
- Verify the 8 device/layout/theme combinations and capture before/after screenshots. No APK/emulator unless the user explicitly requests it.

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


## Second deep pass — additional confirmed contributors (2026-12-24)

### 1. Root-level background mismatch (high-priority shared candidate)

- AppSettings defaults themeId to EMERALD_SANCTUARY and appearanceMode to DARK.
- MainActivity's root content Box selects a plain background only for AURORA_A; every other theme, including the default EMERALD_SANCTUARY, calls auroraBackground(isDarkAppearance, ...).
- AzkarVisualTokens.auroraBackground paints two radial gradients: primary alpha 0.28 / 0.16 and secondary alpha 0.16 / 0.09 (dark/light). The function's own comment explicitly says Emerald Sanctuary screens use emeraldSanctuaryBackground() and never enter this fallback.
- This is a confirmed mismatch in the root background routing. It can leak through transparent/partial child surfaces, gutters, sheets and uncovered regions; it is not yet proof that every opaque screen card is tinted by it. Treat this as a high-priority shared candidate to isolate with screenshots and a root-background toggle test.

### 2. Adhkar landing has explicit strong elevations

- AdhkarLandingScreen applies 5dp to Favorites, 7dp to collection cards, and 4dp to user-group cards. These are real active shadows, independent of the shared glass component. They can explain visible halos around Adhkar groups and are not accidental inferred elevation; they are explicit call-site values that need design approval or replacement with border/edge depth.

### 3. Daily Plan editor dialogs have much stronger shadows than the normal dashboard

- DailyPlanAdhkarRuleEditorDialog uses 5dp shadow for period filters; 5dp for group preview; and 5dp / 8dp for group selection, plus tonalElevation 1dp / 3dp. This applies while the editor is open, not to the normal dashboard at rest. It can create conspicuous card shadows and stacked tonal treatment in the selection dialog.
- PrayerRoutineSettingsDialog has a nested section Surface with background alpha 0.55 and tonalElevation 1dp. This can appear as a shaded inset even without a drop shadow.

### 4. Other confirmed tint/overlay mechanisms

- AdhkarDetailsSection uses backgroundColor alpha 0.55, a translucent fill that reveals the parent color beneath it.
- AdhkarTextSurface uses a three-stop vertical alpha gradient; this is decorative shading, not a shadow.
- EmeraldSanctuaryBackground adds a low-alpha geometric ornament layer (alpha 0.07). It is texture, not elevation, but should be checked against the user's description of a gray veil.
- Home image mode has a configurable image-protection overlay, default alpha 0.38 (allowed 0.25–0.85). This is intentional text legibility treatment, only relevant when a home background image is active; it cannot explain shading on Prayer or Adhkar screens.
- DailyPlanAdhkarRuleEditorDialog's use of MaterialTheme surfaceVariant at alpha 0.45 / 0.55 introduces extra translucent layers inside the dialog.

### 5. Modal scrims and Android system window dimming — conditional, not global

- MainActivity contains AlertDialog, ModalBottomSheet and ModalNavigationDrawer; Prayer and Daily Plan screens also open platform/Compose dialogs. Their modal scrims intentionally dim content behind them while open. This is expected behavior, not a persistent all-screen cause.
- AndroidManifest requests SYSTEM_ALERT_WINDOW and registers OutsideAppDhikrBubbleService. Floating bubble overlays are a separate WindowManager layer; their own visuals contain 14dp / 22dp shadows and alpha animation. No source evidence found that this service installs a full-screen dim layer. Do not attribute general app shading to it without a device reproduction.
- No explicit app-wide Window dimAmount or FLAG_DIM_BEHIND assignment was found in the inspected MainActivity window setup. Device/system overlays (HarmonyOS display effects, accessibility color filters, eye-comfort/night mode, screenshots/compositor) remain unverified external variables, not source-confirmed causes.

### Updated prioritization

P0 investigation: root background mismatch (default Emerald routed through Aurora radial gradients); isolate parent background to see whether it leaks through child screens.
P1 visual contributors: AdhkarLanding 4–7dp elevations; shared glass opacity/glow coupling; icon/HomeQuickAction minimum shadows; Adhkar alpha gradients and translucent fills.
P2 modal-only contributors: Daily Plan editor 5–8dp shadows and tonal elevations; Prayer routine inset surfaces; AlertDialog/BottomSheet/Drawer scrims.
P3 external validation: HarmonyOS/system display filters and device compositor; compare a screenshot from the same screen with system effects disabled if possible.

### Critical diagnostic distinction

A screenshot with a persistent haze over the entire screen points toward root background, window/system overlay or a full-screen translucent layer. Halos only around cards point toward elevation/tonalElevation/parent-child stacking. A tinted interior without a cast edge points toward alpha fill/gradient/tonal surface. Dimming only behind an open dialog/drawer/sheet is a modal scrim. These signatures must be separated before changing code.


## Initial root fix — 2026-12-24

- Fixed the root background routing in `MainActivity`: Emerald Sanctuary now receives its opaque palette/custom background directly and no longer receives the legacy Aurora radial overlays. Legacy non-Emerald themes retain their existing Aurora atmosphere; Aurora A remains unchanged.
- Decoupled shared glass drop-shadow elevation from opacity/glow in `GlassComponents.kt`. `AzkarGlassSurface` and `AzkarGlassIconTile` now default to zero drop shadow and expose an explicit `shadowElevation` opt-in. Existing fill, tint, border and selection treatments remain separate.
- This is the first shared-source correction, not final visual acceptance. Screen-specific alpha gradients, Material tonal elevation and explicitly raised cards remain in the audit matrix and must be resolved without flattening intentional 3D hierarchy.
- No files were deleted in this pass: the existing file ledger contains deferred cleanup candidates whose reachability/fixtures/indirect references are not yet proven. Deletion is gated on a complete reference and build-task audit to avoid removing runtime assets, test fixtures, migration inputs or CI scripts.
- No APK, emulator or physical-device validation was run. Next: repository-wide Compose effect inventory, safe dead-file proof, regression tests and CI.


## Remediation pass 2 — 2026-12-24

The shared fix was extended across the active Compose surfaces:

- `AzkarGlassSurface` now paints an opaque tint rather than layered translucent white/accent gradients; `AzkarGlassIconTile` uses a single semantic tint fill. Explicit shadow elevation remains opt-in and defaults to zero.
- `AzkarVisualTokens.auroraBackground` now paints only the selected base background; radial full-screen accent haze is removed from legacy themes too.
- Adhkar landing favorites, groups and subgroup surfaces are opaque and have zero drop elevation. Reading cards and the expandable text/details surfaces use solid theme surfaces instead of layered or translucent fills.
- Daily Plan adhkar-rule editor, V2 presentation, launch panel and month calendar have their drop/tonal elevations removed; selection state and borders remain.
- Prayer dashboard nested settings and Prayer settings sections use opaque theme surfaces. Prayer routine settings dialog no longer applies a translucent inset surface or tonal elevation.
- MainActivity's remaining translucent panel fills and optional drop shadows were flattened to opaque surfaces/zero elevation; custom user-selected background images and their protection overlay remain supported.
- Removed six unreachable private composables from `MainActivity.kt` (`Header`, `BottomBar`, `NavigationItem`, `StatisticsDialog`, `HomeDashboardTile`, `HomeQuickAction`) after confirming each had no live call site; removed the two imports left unused by that deletion.

No whole source file has yet met the deletion gate. Historical archive files, migration payloads/mappers, preview-named files that provide the active V2 screen, tests, resources and build inputs are being treated as potentially live until complete reference and task-graph proof is available. Do not delete based on filename or apparent age.

Validation boundary: source-only edits. No APK, emulator or physical-device validation. Run the no-APK verification workflow before claiming compile/test success.


## Final sweep — Quran and Widget surfaces — 2026-12-24

- Removed tonal elevation from the Quran study side pane, download center and offline recitation library dialogs. The white Mushaf page, verse focus/highlight accents, and image-backed page settings were left unchanged.
- Widget Studio option tiles now use an opaque base surface instead of translucent background overlays. Actual home-screen widget background opacity and its subtle foreground texture remain configurable and were intentionally preserved as explicit user appearance settings, not treated as accidental screen haze.
- Repository-wide path review found no whole source file that can yet be deleted safely. The legacy daily-plan payload/mapper and tests are migration compatibility; the V2 dashboard file is actively called from MainActivity; archived Figma material is historical evidence. The earlier MainActivity dead UI helpers were removed at function level instead.


## Remediation status — 2026-12-24

The source-level remediation has now covered the shared and route-level causes identified in the audit:

- `AzkarVisualTokens.auroraBackground` paints a solid base color rather than radial accent haze. This also closes the independent Prayer and Quran route fallbacks that called the same helper.
- Emerald Sanctuary remains on its dedicated background. Root routing uses an opaque palette/custom background for Emerald and Aurora A.
- Shared Glass fills are opaque; shadow elevation is independent and defaults to zero. Adhkar landing, Daily Plan editor and preview, Prayer surfaces, app-shell cards, Quran utility dialogs, and Widget Studio base surfaces have had unintended alpha overlays and/or elevation removed.
- The final Daily Plan group-preview 5dp shadow was removed. Borders, selected-state tints, Quran Mushaf page/frame, custom background images, widget opacity preferences, and modal-only scrims remain intentional.
- Six unreachable private MainActivity composables were removed after call-site review. No whole source file passed complete reachability proof; retain active route files, migration compatibility, assets, tests, CI/build inputs and historical archives.

**Validation boundary:** source review only. Exact-head no-APK verification (unit tests, Kotlin and Android test compilation, lint) is still pending. No APK, emulator or physical-device validation is claimed. HarmonyOS/system display effects remain external variables until device comparison.


## Final implementation delta — opaque icon tiles and Daily Plan accent — 2026-12-24

- Follow-up source review caught two remaining opacity paths in the shared icon tile: its default and selected fills were alpha overlays (0.10 / 0.18). Replaced them with fully opaque blends between the current theme surface and accent, preserving selected/disabled distinction without showing the parent surface through the tile.
- Updated all three call sites in MainActivity.kt and DailyPlanDashboardV2Preview.kt to provide the matching theme surface.
- Replaced the Daily Plan group accent bar's 0.88-alpha fill with the solid accent color.
- The shared Glass surface remains opaque; its saved opacity preference maps to an opaque surface tint blend, while glow maps to the border treatment. Neither setting implicitly adds a drop shadow.
- Source cleanup remains conservative: six unreachable private composables and their unused imports are removed; no entire Kotlin/resource/data file has passed the full reachability gate. The V2 dashboard file is active despite its historical Preview suffix; legacy daily-plan payload/mapper and tests remain migration compatibility. Archived design evidence remains outside the app source/build path.
- Exact-head verification is being re-run with the no-APK [verify] path. Previous exact-head run 51609109801 failed in the Gradle verification step; no usable report artifact was produced, so its underlying Gradle error is not yet established.
- No APK, emulator or physical-device validation has been run. Visual acceptance on HarmonyOS remains open.


## Additional persistent panel/root tint removal — 2026-12-24

- The final line-by-line Daily Plan review found two section surfaces still using alpha-only accent fills (0.12 and 0.085). Replaced both with opaque blends against the correct theme surface; progress-track and selection-state colors remain semantic state indicators.
- Removed the remaining low-alpha accent gradient from the Home dashboard content root for non-Emerald themes. Home image overlays remain user-configurable and only apply when the user has selected a background image.
- The circular adhkar counter's accent gradient is retained as a local control treatment, not a screen/card shadow; it does not create a full-screen veil or drop shadow.
- This closes the source-level root haze and known persistent card/panel alpha overlays identified in the audit. CI and HarmonyOS visual acceptance remain separate gates.



## Focus counter and floating-bubble correction — 2026-12-24

- The focused-reading counter in `FocusModeDialog` did not have an explicit Compose drop-shadow modifier; its circular center used a linear accent gradient that could read as a shaded disc. Replaced it with the solid theme accent while preserving the circular progress arc, count, target and tap action.
- Removed the 22dp drop shadow from the in-app floating dhikr orb and the 14dp animated shadow from the chain-of-bubbles overlay. Their spherical gradients, specular highlights, border, motion, opacity and gestures remain intact.
- Removed the 10dp Android View elevation from the outside-app WindowManager bubble. Its rounded outline, highlights, opacity, drag/scroll/long-press behavior and notification controls remain unchanged.
- Removed the stale shadow import from the focused counter section. No counter state, persistence or interaction logic changed.
- Exact-head no-APK verification remains pending; no APK, emulator or device visual acceptance is claimed.
