# Emerald Sanctuary settings and icons — integration audit

Date: 2026-12-31  
Canonical source: main

## Existing implementation to preserve

- Settings contract: core-domain/.../domain/settings/AppSettings.kt already defines appearance mode, global icon style, theme preset and palette customization, typography/accessibility, home appearance, completion behavior, and global repetition defaults.
- Persistence: SharedPreferencesSettingsRepository is the active adapter for the complete AppSettings object. It preserves a large existing key set and performs a one-time legacy count normalization.
- Icons: AzkarIconCatalog and resolveAzkarIconDrawable already provide catalog lookup, three-style resolution, and safe fallback to real assets. Existing drawable resources are a subset of the sample pack; missing resources must not be referenced by name.
- Downloads: Quran downloads already use dedicated repositories and WorkManager workers. A controller that only changes an in-memory StateFlow or assigns 5% progress is not a real download implementation.
- Widgets: AzkarWidgetReceiver and the current widget configuration/refresh pipeline are canonical. A new SharedPreferences side channel is not sufficient to synchronize Glance rendering.

## Why the sample cannot be copied verbatim

1. Its package and source paths do not match this repository.
2. Its new SettingsUiState duplicates values already represented in AppSettings, while omitting most current persisted settings.
3. Its resetAllPreferences() would erase only its own new store, not reset the actual app settings or coordinate all dependent settings.
4. Its sample download queue does not pause/resume a real transfer, synthesizes progress, and removes pack paths without integrating the current package catalog.
5. Its widget bridge writes an unrelated preference file and sends a broadcast rather than using the current widget config/theme source.
6. Several icon binding examples refer to drawable resources not present in the repository; some variants are mapped to the same image. Resource references must be validated against actual files.

## Safe implementation sequence

1. Keep AppSettings as the single domain contract and add tested JSON backup/restore for the complete supported schema.
2. Introduce DataStore only after mapping every current settings key and reader/writer. Migrate atomically, verify the resulting AppSettings, preserve the old preferences as rollback source, and only then switch the active repository.
3. Keep download operations on the existing Quran download catalog/workers and connect UI to their real WorkManager state.
4. Extend the existing icon catalog/resolver and test every resource/style combination.
5. Keep widget appearance synchronization on the existing app-theme and widget refresh pipeline.

## Current code correction

The existing HomeDashboardScreen already receives iconStyle; its body had incorrectly referenced appSettings.iconStyle, which is out of scope. This has been corrected by using the existing parameter. No preference schema or user data changed.