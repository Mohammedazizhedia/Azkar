# Azkar — Figma Screenshot Audit & Native UI Implementation Map

**Date:** 2026-12-13  
**Reference:** User-provided 3×3 screenshot of the Figma file “Azkar — Product Design — Design System”.  
**Figma file:** https://www.figma.com/design/jiaSJgp5gv5fVJPJorKCA6/Azkar-%E2%80%94-Product-Design---Design-System?node-id=0-1  
**Status:** Screenshot reviewed; source-layer extraction blocked by the connected Figma Starter-plan MCP monthly call limit. This is a preliminary visual audit, not a claim that the Figma file has been fully inspected or imported.

## 1. Screens visible in the supplied reference

The image contains nine screen compositions arranged in a 3×3 grid:

1. **Home / dashboard** — greeting, next-prayer/time card, daily wird progress, entry points to morning/evening/after-prayer adhkar.
2. **Adhkar categories** — daily greeting, featured morning-adhkar card, hierarchical category list.
3. **Dhikr reading/session** — current dhikr text, source/benefit metadata, repetition progress, next-dhikr confirmation and share/save actions.
4. **Tasbih / counter** — large central count, target/progress indicator, reset and target-change actions.
5. **Favorites / saved collections** — saved individual adhkar, user collections, create-collection action.
6. **Progress statistics** — period selector, total dhikr, weekly activity chart, category breakdown.
7. **Widget Studio** — widget preview, size selection, content and visibility options.
8. **Settings** — appearance/reading, reminders, content/data sections.
9. **Content review / integrity** — content package status, record counts, validation checklist and review entry point.

The screenshot confirms visual direction and screen intent only. It does not establish exact Figma frame names, component variants, constraints, prototype links, or design-token values.

## 2. Preliminary visual language

Observed visual characteristics:
- Deep evergreen surfaces for primary/high-emphasis cards.
- Warm ivory/off-white page backgrounds.
- Muted champagne-gold for progress, selected states and primary actions.
- Warm neutral borders and low-contrast secondary labels.
- Rounded cards, restrained shadows, compact iconography and RTL Arabic hierarchy.
- A compact bottom navigation with Home, Favorites, Tasbih and Settings destinations.

Approximate colors sampled visually from the screenshot (not Figma variables):
- Evergreen: `#102A27`
- Ivory: `#F7F4EC`
- Muted gold: `#D6B779`
- Warm border: `#E8E2D5`

Do not copy these approximations into production tokens until exact Figma variables/styles can be read and contrast-tested.

## 3. Existing Android implementation landmarks

The current main branch already contains relevant native Compose implementation surfaces:
- Shared appearance/tokens: `AzkarDesignTokens.kt`, `AzkarVisualTokens.kt`.
- Offline font loading and Arabic font families: `AzkarFonts.kt`.
- Main navigation: `AzkarBottomNavigation.kt`.
- Prayer dashboard: `PrayerDashboardScreen.kt`.
- Daily Plan dashboard: `DailyPlanDashboardScreen.kt`.
- Quran reading surface: `QuranReaderScreen.kt`.
- Widget editor: `WidgetStudioScreen.kt`.
- Prayer accountability: `PrayerAccountabilityPanel.kt`.

This inventory is a starting point for targeted reconciliation, not proof that every screenshot screen is already visually implemented or matches the reference.

## 4. Screen-to-native reconciliation plan

| Reference screen | Native implementation target | Required review |
|---|---|---|
| Home / dashboard | Main route and Daily Plan dashboard | Compact information hierarchy; avoid oversized prayer card; make daily plan and next action obvious. |
| Adhkar categories | Adhkar browsing route and hierarchy/drawer | Section → subgroup → dhikr; clear RTL hierarchy; preserve stable IDs, order and progress. |
| Dhikr session | Dhikr card/list and reading-focus presentation | Maximize reading area; hide app chrome while reading; tap to restore; retain count, undo, source and navigation semantics. |
| Tasbih | Existing counter route/state | Large readable count, clear target/progress, reset confirmation and target editing without losing completed count. |
| Favorites/collections | Favorites and custom-group flows | Distinguish saved individual items from user collections; preserve membership and stable identity. |
| Statistics | Existing progress/statistics route | Daily/weekly/monthly/yearly views; accessible chart labels and readable category totals. |
| Widget Studio | `WidgetStudioScreen.kt` | Preview-first editing, size/content controls, real device rendering and save/apply semantics. |
| Settings | Existing settings sections and appearance provider | Group settings by task; consistent icons; live preview/apply/cancel; no duplicate or hard-coded tokens. |
| Content review | Existing content integrity/import workflow | Clearly separate structural validation from independent religious/editorial verification; never label DRAFT as VERIFIED. |

## 5. Cross-screen requirements to preserve

- Native Android Kotlin + Jetpack Compose; no WebView substitution.
- Full RTL for Arabic and correct LTR behavior where needed.
- Responsive phone/tablet layouts; Huawei MatePad 2023 remains a target device.
- Reading-focus mode for adhkar and Quran: hide top/bottom app chrome, expand content, restore chrome on tap.
- Shared color, spacing, shape and typography tokens; avoid scattered hard-coded component colors.
- Arabic font choices already present in source must be audited before adding or replacing fonts. Current font loader includes Readex Pro, Amiri Quran, IBM Plex Sans Arabic, Noto Naskh Arabic and Noto Kufi Arabic.
- User data and existing feature semantics remain authoritative: counters, daily plan, prayer calculations, qibla, Mushaf source/provenance, favorites, custom collections, widget actions, import history and backup.
- Respect existing no-build instruction: no APK/Release build is authorized in this documentation batch.

## 6. Visual acceptance gates

Before marking a screen complete:
1. Obtain exact Figma design context, variables, component variants and prototype interactions when Figma access is available again.
2. Compare the current native screen with the corresponding Figma frame, not just this composite screenshot.
3. Verify phone and tablet constraints, insets, scrolling and content density.
4. Verify RTL/LTR, large text, font weights, line height, contrast, TalkBack labels and 44dp touch targets.
5. Verify loading, empty, selected, completed, error and long-content states.
6. Verify the UI change does not alter domain logic, saved state or user data.
7. Run exact-head CI after implementation changes; physical-device acceptance remains a separate gate.

## 7. Current repository checkpoint

- PR #89 is merged into `main` as `189c471dcf6932bc8c57a896dddc6657093b8651`.
- Exact-head Android Verification and Release Candidate workflow for PR head `71ff76c95813d5a4dd5052ecbbddc28b204599a7` completed successfully (run `48457869061`).
- That workflow result validates its configured CI jobs only. It does not prove physical-device acceptance or a new APK delivery.
- Product identity remains `0.3.0-dev`, build `10`; preserve application ID and signing identity.
- Figma MCP calls are currently blocked by the Starter-plan monthly call limit. Reattempt source extraction only when the plan limit resets or access changes; do not repeatedly retry blocked calls.

## 8. Next execution order

1. Reopen Figma source extraction when available and capture exact page/frame IDs, component inventory, variables, typography, effects and interactions.
2. Audit current main native screens against those exact frames, beginning with Home, Adhkar categories and Dhikr reading.
3. Implement the shared visual system first, then reconcile each screen in isolated, reviewable batches.
4. Continue with Tasbih, Favorites/Collections, Statistics, Widget Studio, Settings and Content Review.
5. Keep Mushaf redesign separate from this nine-screen reference unless the user supplies the corresponding Mushaf frames; preserve its current content/provenance work.
6. Record every batch in project state, changelog, roadmap and handover. Do not build APKs unless separately authorized.

## 9. Follow-up source-code audit — current main

The following findings come from direct inspection of the current-main Kotlin files, not from the screenshot:

### Theme/token architecture
- `AzkarVisualTokens.kt` currently contains a 30-entry light palette catalog and a corresponding dark palette catalog.
- The same file also defines a separate `Colors` token family: `aLight/aDark` (teal/blue) and `light/dark` (purple/magenta), plus `paletteA()` and `palette()`. This is a second visual-token path alongside the user-selectable `palettes` / `darkPalettes` catalog.
- The primary hard-coded Aurora token sets are visibly different from the supplied screenshot's evergreen / ivory / champagne-gold appearance. For example, `aLight.primary` is teal `#0E9F8E`, while `light.primary` is purple `#6D4AFF`; the screenshot's evergreen/gold is therefore not yet proven to be the app-wide active theme.
- `AzkarDesignTokens.kt` currently centralizes only a small subset of shared measurements (standard card radius, section spacing and horizontal padding), while `AzkarVisualTokens.kt` contains most other visual measurements. Consolidation should be planned carefully to avoid two competing token authorities.

### Typography
- `AzkarFonts.kt` already bundles offline font assets and supports Readex Pro, Amiri Quran, IBM Plex Sans Arabic, Noto Naskh Arabic and Noto Kufi Arabic.
- IBM Plex Arabic declares Normal, Medium, SemiBold and Bold weights. The other loaded families are currently created as single-family entries in this loader; do not assume that every font choice exposes the same weight range.
- `FontFamilyChoice.SYSTEM` and `SANS` currently resolve to Readex Pro in `forChoice()`; this behavior should be reflected accurately in the Settings Studio labels and preview.

### Navigation
- `AzkarBottomNavigation.kt` currently defines five destinations: Home, Adhkar, Prayer, Quran and Settings.
- The supplied screenshot depicts four bottom destinations: Home, Favorites, Tasbih and Settings. This is a real information-architecture difference, not merely a color or spacing mismatch. Do not remove Prayer/Quran entry points to imitate the screenshot blindly; reconcile the global navigation with the app's full feature set and use contextual/secondary navigation for high-value destinations only after reviewing the complete routes.

### Implementation decision before visual refactoring
- Do not replace the existing token catalog or navigation in one broad sweep.
- First trace which palette provider and navigation destinations are actually active at the app root, then map every consumer of the two token families.
- Establish one canonical token model with explicit semantic roles (background, surface, elevated surface, primary, gold accent, text, muted, border, success, warning, error), and derive light/dark variants from the same selected brand palette.
- Keep user-selectable palettes as presets, but make the screenshot's evergreen/ivory/gold preset an explicit candidate. Exact values must come from Figma variables when extraction becomes available; screenshot sampling remains provisional.
- Keep typography controls independent from color/theme selection. Preserve the existing font assets and add controls only after confirming the current settings model and line-height/letter-spacing propagation.

## 10. Active theme pipeline and existing personalization — verified follow-up

A deeper read of `MainActivity.kt` and `AppSettings.kt` refines the earlier token audit:

### Active app theme selection
- `AppSettings.themeId` defaults to `ThemeId.EMERALD_SANCTUARY`.
- `MainActivity.kt` selects `palettes` or `darkPalettes` by `AppearanceMode` and system dark mode, then indexes by `themeId.ordinal`.
- The first `ملاذ الزمرد` palette is the app's default preset. Its dark variant already uses the screenshot's principal deep green `#102A27`, champagne accent `#D6B779`, and warm ivory text `#F7F4EC`. The light variant uses pale green/off-white surfaces and a deeper green accent. Therefore the earlier statement that the screenshot palette was not represented in the app was too broad: the dark Emerald Sanctuary preset already contains those core colors. The remaining question is whether individual cards and the light-mode screen composition match the screenshot.
- The separate Aurora A/B colors in `AzkarVisualTokens.kt` are still a competing/legacy token family worth tracing, but they are not the source used by the main `basePalette` selection shown in `MainActivity.kt`.

### Existing typography and home customization
- `AccessibilitySettings` already persists global font scale, Quran font scale, font family, separate adhkar font family, adhkar letter spacing, line spacing and card corner radius.
- `HomeAppearanceSettings` already persists home-specific font family/scale, weight (400–900 in 100 increments), line-height multiplier (0.9–1.6), letter spacing (-0.02–0.12em), separate home theme mode, opacity, background image positioning/fit, overlay, card dimensions and per-card overrides.
- These are existing domain and persistence capabilities, not proof that every control is surfaced in the current settings UI or applied consistently to every screen. Before adding new fields, trace their settings UI bindings and actual typography consumers to avoid duplicate settings or migration risk.

### Updated safe next step
1. Preserve `ThemeId.EMERALD_SANCTUARY` as the current default; do not introduce a duplicate “evergreen” palette.
2. Verify both light and dark Emerald Sanctuary screen compositions against the reference; the screenshot alone is not enough to dictate dark-only behavior.
3. Trace and classify `AzkarVisualTokens.Colors`, `paletteA()` and `palette()` consumers. Remove or consolidate only after proving they are unused or migrating all call sites safely.
4. Audit existing font and home customization controls for UI coverage and application before changing `AppSettings` or SharedPreferences serialization.
5. Prioritize visual component/card-level matching and screen density; preserve the user's current saved settings and backwards-compatible persistence.
