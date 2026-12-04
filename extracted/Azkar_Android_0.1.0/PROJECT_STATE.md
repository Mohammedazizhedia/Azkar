# Azkar — Project State

**Updated:** 2026-12-04  
**Version:** 0.2.0-dev  
**Build number:** 2  
**Active platform:** Android (phone + tablet)  
**Repository:** https://github.com/Mohammedazizhedia/Azkar

## Implemented in this development package
- Replaced the placeholder landing screen with an Arabic Compose home screen.
- Added sample dhikr cards with text, virtue, source, progress, increment/decrement, and target editing.
- Added target editing that preserves the current count when the target changes (clamped only if the new target is lower).
- Added global default target and per-dhikr target settings.
- Added four appearance palettes and live font scaling controls.
- Added Android Glance home-screen widget foundation and receiver declaration.
- Preferences are currently stored locally using SharedPreferences.

## Important limitations
- Sample adhkar are demonstration content, not the final verified Excel-imported database.
- The current global target applies to entries not marked as individually customized; category-level inheritance and Excel import are not implemented yet.
- The widget is a first foundation widget, not the complete Widget Studio. Interactive widget actions, configuration, multiple sizes/designs, and dynamic content are still pending.
- HarmonyOS native widgets require a separate ArkTS/ArkUI implementation. Android APK compatibility on Huawei devices must be tested on-device.
- This package has not been built or tested in GitHub Actions yet. Do not claim build success until workflow evidence is available.

## Next
1. Run Android Build and resolve compiler/dependency issues.
2. Install on Samsung S25 Ultra and tablet; review adaptive layouts.
3. Implement category-level target inheritance and Excel import mapping.
4. Expand Widget Studio and widget actions.
5. Add persistent theme/font settings for every future screen through a shared design system.
6. Add automated tests for counter preservation and settings inheritance.
