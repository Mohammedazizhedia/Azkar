# Settings, appearance, and icon execution map

## Single settings source
- Domain contract: `core-domain/src/main/kotlin/ai/bfb/azkar/domain/settings/AppSettings.kt`
- Active persistence adapter: `androidApp/src/main/java/ai/bfb/azkar/data/settings/SharedPreferencesSettingsRepository.kt`
- Settings entry point, routing, save queue, optimistic state, and recovery: `androidApp/src/main/java/ai/bfb/azkar/MainActivity.kt`
- Settings UI and embedded Appearance Studio: `SettingsDialog` and `AppearanceSheet` composables in `MainActivity.kt`
- Pure routing/import/save-generation policy: `androidApp/src/main/java/ai/bfb/azkar/settings/SettingsFlowPolicy.kt`

## Appearance execution
1. Settings controls update the existing `AppSettings` snapshot.
2. `persistAppSettings` serializes writes through the existing mutex and `SettingsRepository`.
3. `AzkarVisualTokens.paletteFor` resolves the active theme and light/dark palette.
4. `AzkarAppearanceProvider` applies shared typography and density to screen content.
5. `AzkarWidget` reads the same settings repository when widget theme is `FOLLOW_APP`; widget-specific theme remains an explicit opt-out.

Active selectable presets are defined once in `AzkarVisualTokens.selectableThemes`. Legacy ThemeId values are compatibility aliases, not parallel active palettes.

## Icon execution
- Stable IDs: `androidApp/src/main/java/ai/bfb/azkar/icons/AzkarIconTokens.kt`
- ID/name/domain/artwork mapping: `AzkarIconCatalog.kt`
- Global style resolution: `AzkarIconResolver.kt`
- Replaceable artwork: `androidApp/src/main/res/drawable/azkar_*`
- Screen consumers: `MainActivity.kt` (home dashboard and settings category routing), `AzkarBottomNavigation.kt`, `PrayerSettingsSection.kt`, and `QuranReaderScreen.kt`.

Functional navigation icons use semantic tokens and the persisted global icon style. Quran ornamental frame/divider assets are decorative artwork, not action icons.

## Verification
- `AzkarIconCatalogTest` checks stable IDs, unique aliases, three distinct resources per icon, all style resolutions, and fail-closed unknown IDs.
- `SettingsFlowPolicyTest` checks destination routing, import ownership, stale-save side-effect guards, and stale recovery guards.
- No APK or emulator is part of this integration check.


## Shared semantic icon rendering
1. Stable semantic ID comes from `AzkarIconTokens`.
2. Settings section routing is defined by `AzkarIconCatalog.settingsSectionIconId`; every SettingsDialog key has an explicit mapping and unknown keys return null.
3. `AzkarSemanticIcon` in the existing `AzkarIconResolver.kt` resolves the saved `IconStyleOption` to line, filled, or native-color subtle-3D artwork.
4. UI consumers: `AzkarBottomNavigation.kt`, SettingsDialog/AppearanceSheet in `MainActivity.kt`, `PrayerSettingsSection.kt`, and Quran reader controls in `QuranReaderScreen.kt`.
5. Add a new semantic icon only by adding its stable ID, catalog mapping, and three replaceable drawable resources under the existing drawable resource directory; never refer to drawable names from screens.

Generic affordances without a matching semantic artwork (e.g. chevrons, refresh, play/stop) remain Material controls. Do not remove legacy resources until repository-wide references show zero active use.
