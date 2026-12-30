# Home Studio — Home dashboard personalization specification

**Date:** 2026-12-06  
**Status:** Android source implementation complete; device/CI validation and HarmonyOS parity remain open  
**Platform scope:** Android Compose first; HarmonyOS native parity is a separate follow-up  
**Build policy:** Source/GitHub maintenance only. Do not run or trigger builds. Keep version 0.3.0-dev / build 7.

## Goal
Provide a dedicated Home Studio inside Appearance Studio so the user can control the complete visual appearance of the Home dashboard, not just choose a global palette. Every setting must have an observable effect, persist safely, and preview before applying.

## 1. Home background
- Background source: theme default, solid custom color, gradient/mesh gradient, or user-selected local image.
- For image backgrounds: crop/fit mode, focal position where feasible, and overlay tint.
- Controls: background opacity/overlay strength, blur only where platform/runtime supports it, and reset-to-theme.
- Preserve readable content by applying contrast-aware surfaces behind text; do not promise legibility from arbitrary images without an overlay.
- A missing/unreadable image must fall back to the previous valid background without resetting preferences.

## 2. Theme and colors
- Keep all existing theme IDs and user selections; add no destructive migration.
- Home may follow the global theme or use a Home-only appearance override.
- Light / Dark / System mode, accent, page background, card surface, text, muted text, border, and highlight colors.
- Color presets and custom HEX inputs must show a live sample and validate input.
- Maintain WCAG 4.5:1 normal-text contrast as a design target; automatically correct or warn on unsafe combinations.

## 3. Typography
- Independent Home typography override: follow global or select a Home-specific bundled font.
- Font family, size, weight, line height, letter spacing where meaningful, and numeric/counter font treatment.
- Live Arabic preview using representative Home labels, adhkar, and numerals.
- Never use DejaVu Sans. Preserve offline font availability and do not silently substitute an unbundled family.

## 4. Icon system
- Provide multiple coherent icon families (not arbitrary per-icon mismatches), with preview tiles and consistent geometry/optical weight.
- Each family covers the Home quick actions and relevant dashboard actions: adhkar, Quran, prayer, counter, favorites, widgets, settings, daily plan, and navigation.
- Controls: icon family, size, stroke/weight or filled/duotone style where supported, container shape, container fill, active/selected state, and optional label visibility.
- Global Home icon style with optional per-action override; default behavior remains consistent.
- Minimum accessible touch target remains independent of glyph size. Larger glyphs must not shrink the hit area.
- Avoid the previously rejected generic thin-line set. Use the Azkar Spiritual Futurism icon language and restrained Islamic motifs.

## 5. Home cards and components
- Global card preset plus optional per-card overrides.
- Controls: card style (solid, soft glass, outlined, elevated), opacity, corner radius, border visibility/weight, shadow/elevation, internal padding, spacing, and compact/comfortable density.
- Card-specific controls for the daily plan, next prayer, progress, quick actions, adhkar preview, Quran/reading, and shortcuts.
- Content size and hierarchy remain responsive; customization must not cause clipping, overlap, or inaccessible controls.
- Keep the current compact HYBRID composition as the baseline; do not restore oversized gradient banners or excessive empty space.

## 6. Studio interaction and persistence
- Organize as expandable sections: Background, Theme & Colors, Typography, Icons, Cards & Layout.
- Every setting has a meaningful icon, clear Arabic label, current value, and reset action where applicable.
- Provide live preview, Apply, Cancel, Reset current section, and Reset Home appearance. Reset requires confirmation and must not reset counters, plans, notes, or other user data.
- Support global defaults and per-component overrides. Show when a value is inherited versus overridden.
- Persist using additive, versioned preference keys with safe defaults. Legacy settings remain intact; parse errors must not silently erase preferences.
- Preview/cancel must not mutate persisted values until Apply.
- Settings must have actual visual effect; remove or disable controls that are not wired.

## 7. Acceptance checklist
- [ ] Changing Home background, opacity, and overlay visibly changes the Home screen after navigation/restart.
- [ ] Home-only theme override does not alter prayer, Quran, adhkar reader, widgets, or global appearance.
- [ ] Font selection, size, weight, and line spacing update all applicable Home text without changing independent Quran/adhkar settings unless the user selects global inheritance.
- [ ] Each icon family is visually coherent across every Home action; size and active state update correctly.
- [ ] Card style, transparency, radius, spacing, and density work on every Home card including the daily plan and next-prayer card.
- [ ] Per-card override is isolated and can be reset to inherited global values.
- [ ] RTL Arabic and LTR layouts, phone portrait, tablet widths, large fonts, contrast, touch targets, and image fallback are reviewed.
- [ ] Cancel leaves saved values unchanged; Apply persists; reset changes appearance only and preserves all user data.
- [ ] No build/test/device validation claim until separately performed with explicit user authorization.

## Implementation order
1. Audit current AppSettings, Appearance Studio, AzkarAppearanceProvider, and Home dashboard rendering to identify existing settings and avoid duplicate keys.
2. Add versioned Home appearance model/repository and pure validation/merge helpers with tests.
3. Wire background and card surface/opacity consistently across every Home component.
4. Add typography inheritance/overrides and live preview.
5. Add icon-family catalog, Home action mapping, size and active states.
6. Add card presets and per-card overrides.
7. Update documentation and perform source review; wait for explicit authorization before any build.

## 8. Source implementation checkpoint — 2026-12-06
- Added `HomeAppearanceSettings` with validated Home-only background/surface/accent colors, card style/opacity/radius, icon family/scale, and optional independent typography.
- Added backward-compatible SharedPreferences keys with versioned `_v1` suffixes and safe defaults. Existing global appearance preferences remain separate.
- Added Home Studio controls in Appearance Sheet: HEX colors, solid/glass/outlined/elevated card presets, glass opacity, radius, three icon treatments, icon scale, follow-global typography toggle, Home font family and 80–200% size, preview tile, and Home-only reset.
- Wired Home background/accent/surface and card styling into the dashboard. Card radius and elevated/outlined treatments now affect the main prayer, daily plan, tomorrow plan, weekly activity, Quran, morning/evening progress, and feature cards.
- Added domain tests for defaults and validation boundaries. Tests have been authored but **not run**.
- **Still open:** image/photo background and crop/overlay, actual separate icon artwork catalogs (current three options style existing semantic icons), per-card overrides, theme palette override beyond independent Home color overrides, transactional Apply/Cancel, card density/padding/spacing, broader icon mapping, contrast review for user HEX combinations, device review.
- No build, test execution, CI dispatch, or device validation. Version 0.3.0-dev / build 7 unchanged.

### Source follow-up — constructor compatibility and contrast
- `AppSettings.homeAppearance` is appended after the existing constructor fields to preserve positional call compatibility.
- Home text, muted text, and accent roles now pass through contrast adjustment against the chosen background and blended card surface. This is a safeguard, not a substitute for accessibility/device review.


## Source continuation checkpoint — 2026-12-06 (layout controls)
- Added validated Home layout settings: card inner padding (8–24 dp), section spacing (6–24 dp), and density presets (Compact / Comfortable / Spacious).
- Added backward-compatible versioned preference keys; defaults preserve the previous visual layout.
- Wired padding and spacing into the prayer, daily-plan, tomorrow-plan, activity, Quran, morning/evening progress, and quick-action cards. Density scales the selected spacing and padding consistently.
- Added unit-test cases for default values and invalid layout bounds; tests are authored but not run.
- Source review found and removed a duplicate border named argument in the next-prayer card. This is a source-level correction only and is not a compile/test result.
- Remaining: photo background and crop/overlay; actual distinct icon artwork catalogs (current icon families still wrap the semantic glyphs); per-card overrides; Home-only theme mode/palette; transactional Apply/Cancel; typography weight/line-height/letter spacing; card border/shadow/label controls; comprehensive contrast and responsive review; HarmonyOS parity.
- No build, test, CI, or device validation. Version remains 0.3.0-dev / build 7.


## Persistence completion — 2026-12-06
- Completed the previously declared but disconnected Home Studio persistence contract for image library references, selected image, background fit, overlay color/strength, Home-only theme mode, foreground/muted colors, font weight, line-height, letter spacing, and per-card override maps.
- Added bounded JSON encoding/decoding for the image list and card override map, with versioned preference keys already reserved by the settings adapter.
- Added safe defaults and range/color filtering when loading user preferences. Invalid or missing selected image references fall back through the settings model's existing validation path; image files remain app-owned.
- This closes persistence only. It does **not** claim that every corresponding UI control or rendering behavior is wired. Crop focal-point editing, text-protection overlay rendering, actual icon artwork packs, per-card editor UI, full typography UI, and Home-only theme application remain under implementation/review.
- Source commit: `3cda278eb2e6e5f68cf909f011cc2574f0d89245`. No build, tests, CI, or device validation. Version/build remain 0.3.0-dev / 7.

## Home Studio implementation batch — 2026-12-06
- Added precise image focal-point controls (horizontal/vertical 0–100%) and applied the same alignment to the editor preview and the live Home background for Crop/Fit/Fill modes.
- Applied a readable protective overlay to the full Home background. The editor now enforces a 25–85% overlay range so its visible value matches the rendered value and text contrast is not silently weakened.
- Audited and connected the existing five distinct icon artwork treatments (semantic outline, rounded, duotone, Islamic geometric motif, and soft-filled vector glyphs) to the main prayer, plan, Quran, progress, and feature cards rather than only selected tiles.
- Completed per-card editor controls for style, opacity, radius, padding, spacing, surface/accent colors, text scale, and icon scale. Per-card text/icon scaling is now consumed by the corresponding dashboard cards; common settings remain the fallback and the reset action removes only that card's override.
- Confirmed Home-only Light/Dark/Follow-global mode and foreground colors are passed into the live dashboard. Home typography controls cover family, scale, weight, line-height, and letter spacing; the preview sample reflects the custom foreground and typography values.
- Apply persists the draft; Cancel now discards newly imported draft images, restores the saved model, and closes the editor without saving.
- Added validation/test cases for focal-point bounds, minimum overlay contrast guard, and per-card typography/icon scales. Tests are authored but not run.
- Source commits in this batch: `c30e90b`, `79feedc`, `6c6c681`, `9224af8`, `7dacdee`, `a53b023`, `0d38a42`, `124c756`, `988d3f7`, `8fc0356`, `322dbdd`, `c4ba6df`.
- Remaining acceptance: run tests/build only after authorization; verify crop direction and readability on actual phone/tablet screens, landscape, large text, RTL and contrast edge cases. Source implementation is not device acceptance. Version/build stay 0.3.0-dev / 7.


## Complete Home Studio source implementation — 2026-12-06

### Delivered in Android source
- **Private image library:** multi-select import from the device; copies images into the app-private `filesDir/home-backgrounds` directory (no broad media permission); up to 12 entries, 20 MB per imported image; thumbnail gallery; select/remove; bounded bitmap decoding for thumbnails, preview, and dashboard.
- **Image composition:** Crop / Fit / Fill bounds, horizontal and vertical focal-point sliders, configurable overlay color and opacity, plus an automatic minimum protective overlay when a photo is active. Failed or missing images fall back to the selected Home color theme.
- **Real icon artwork families:** existing bespoke semantic artwork, outlined Material artwork, duotone treatment, a custom Islamic geometric star motif with distinct outlined glyphs, and a soft filled glyph set. All `AzkarIconKind` values are mapped in both vector sets.
- **Per-card customization:** 11 Home cards have independent overrides for style, opacity, radius, inner padding, spacing, accent/surface colors, font scale, and icon scale. Missing override values inherit the general Home Studio setting; each card can be reset independently.
- **Independent Home theme:** Follow global, Light, or Dark with Home-specific background/surface/text/muted/accent values.
- **Transactional editing:** Home controls update an in-memory draft. The preview reflects the draft; Apply writes settings first and only then removes replaced private image assets; Cancel restores the saved draft and removes newly imported uncommitted images. Closing the sheet without Apply discards the draft.
- **Typography:** Home font family and scale (or global inheritance), weight 400–900, line-height multiplier 0.9–1.6, and letter spacing -0.02–0.12 em. Amiri is included among the Arabic font choices.
- **Accessibility safeguards:** WCAG contrast adjustment for primary text (4.5:1) and supporting/accent roles (3:1 where used for non-body roles); per-card text contrast recalculation; photo overlay protection; bounded image decode; scrollable settings controls and 76 dp image thumbnails. The dashboard content remains width-constrained for larger displays.

### Validation and remaining acceptance
- [x] Source model, validation bounds, versioned persistence, UI controls, dashboard wiring, and documentation updated.
- [x] JVM test cases added for defaults, image URI/focal-point bounds, theme, typography, icon family, and card override validation.
- [ ] Run tests/build only after the user's explicit authorization.
- [ ] Device QA on a narrow phone and a tablet: import/restore/remove images, memory behavior, RTL, large font scaling, all card overrides, screen-reader labels, and contrast on real photographs.
- [ ] HarmonyOS native implementation remains a separate platform task; this batch is Android Compose only.

**No build, tests, CI, or device checks were run. Product version remains 0.3.0-dev; build/versionCode remains 7.**


## Original illustrated icon family — 2026-12-06
- Added `HomeIconFamily.ILLUSTRATED` as a distinct selectable family in Home Studio, separate from semantic, rounded, duotone, Islamic-geometric, and soft-filled treatments.
- The new pack draws dedicated Canvas artwork for morning sun, evening crescent, mosque, heart, widget grid, settings gear, open Quran, clock, tasbih beads, Qibla compass, daily-plan calendar/check, and collections folder. These are original icon drawings rather than the same Material glyph inside a different container.
- Existing saved icon-family names remain valid; the new enum value is appended for backward compatibility. A model test accepts the new family.
- Static delimiter review passed for `MainActivity.kt` and `AppSettings.kt`; this is not a Kotlin compile. Tests/build/CI/device QA were not run.


## Selected-card live preview — 2026-12-06
- The Home Studio preview now reflects the currently selected card's own style, surface/accent colors, opacity, radius, padding, font scale, and icon scale instead of showing only the global card style.
- Preview contrast is recalculated against the composed card surface, and the preview title names the selected Home destination.
- Source-only change; no UI runtime validation or build was run.

- Preview typography now respects the Home Studio inheritance switch: it uses global font scale/family when following the app, and Home-only scale/family when independent.


## 2026-12-27 — Deep Obsidian Matte Home isolation

- Confirmed Deep Obsidian Matte as the Home visual direction: matte near-black / warm ivory with restrained non-glossy gold; light mode uses warm ivory and muted gold.
- Removed the duplicate legacy «ورد اليوم» hero; the single canonical «الخطة اليومية» card remains and retains its live V2 progress and task preview.
- Removed the duplicate «آخر موضع قراءة» card; the Quran quick-access card remains the single resume entry and still displays the saved page.
- Replaced Aurora-named Home card renderers with Deep Obsidian Home progress/action renderers and removed the Emerald/Aurora-specific Home background branch.
- Preserved the existing Home route, actions, data, Home Studio overrides, image background support, and all non-Home routes. No new screen, route, source path, JSON edit, or V1 data deletion.
- Historical V1 data and verified-migration safeguards remain isolated in their existing migration layer; they are not rendered as a fallback Home dashboard.
- Verification/device acceptance pending on the exact commit. No APK or emulator.


## 2026-12-30 — Home dashboard source audit
- Confirmed the current Home route is the existing `HomeDashboardScreen` in `MainActivity.kt`; no parallel Home screen or route was created.
- Current rendered order is header/date, next-prayer hero with live countdown and five prayer-time previews, one Quran resume card, morning/evening progress cards, seven-day activity/streak, live Daily Plan preview, then library/tool shortcuts.
- The Home route consumes the already-resolved app palette. Home Studio source includes background image handling, protective overlay, typography/icon families, global and per-card appearance controls, and draft Apply/Cancel behavior.
- Preserved the 2026-12-27 Deep Obsidian Matte decision: removed duplicate «ورد اليوم» and duplicate «آخر موضع قراءة» cards; the single live Daily Plan card and single Quran resume card remain. The older Penpot board remains a visual source, but its duplicate daily-wird hero is superseded by this later decision.
- Exact-main CI run `52725313960` passed Kotlin compilation, unit tests, Android test compilation, and lint. This workflow skipped emulator instrumentation and APK generation.
- Remaining acceptance: add focused Home rendering/interaction regression coverage where practical, then visually inspect the actual rendered Home on a compact phone and Huawei MatePad/tablet in portrait/landscape, RTL, light/dark, and large-font modes. Source/CI success is not device visual acceptance. No APK or emulator was created.


## Home dashboard regression coverage — 2026-12-30
- Added a stable Compose test tag to the existing Home dashboard root; no visual/layout behavior or navigation changed.
- Expanded the existing Activity Compose instrumentation test to assert the Home root and its primary sections (header, next prayer, Quran, weekly activity, daily plan, and library/tools) are present.
- This is source-level test coverage pending CI compilation and explicit device execution; it does not establish visual acceptance across phone/tablet configurations.
