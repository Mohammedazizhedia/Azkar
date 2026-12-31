## Repository coverage audit — 2026-12-31
- The 26-entry semantic VectorDrawable catalog is the canonical artwork registry; do not create another icon catalog for screen-specific needs.
- V13 content already provides source glyph metadata for 29 top-level groups and their subgroups. The Adhkar landing collection/subgroup models consume this metadata, and the navigation drawer now renders the same metadata for group tiles and subgroup rows, with the existing Material glyph retained as a fallback.
- A source audit also found remaining Material icon consumers in Quran reader, prayer dashboard/settings, Widget Studio, settings surfaces, and common actions. These are still open migration targets; the 23-vector pack is not yet a claim of full-app icon coverage.
- Keep source glyph metadata separate from the three artwork variants: content-defined glyphs are per-group/per-subgroup, while catalog IDs are stable application-level semantic assets.

# Azkar icon pack — semantic index

This is the replacement contract for the app's temporary icon artwork. Keep semantic IDs stable when the final design pack is delivered.

## Visual language

- **Refined Line:** open outlines, 1.6dp stroke, transparent interior, warm gold `#C2933B`.
- **Filled:** solid emerald `#1B664D`, stronger 2.1dp edge and filled silhouette.
- **Subtle 3D:** offset dark-gold base `#79551F` plus a raised champagne-gold face `#E5C579`; restrained depth, no external glow or card shadow.
- Artboards: 24×24 viewport, scalable VectorDrawable, RTL-safe where directionality applies.
- Each visual variant has its own XML resource. Variants share the same semantic silhouette so the selected style changes presentation, not meaning.

## Stable semantic IDs and resources

| Variable | Stable ID | Arabic meaning | Line resource | Filled resource | 3D resource |
|---|---|---|---|---|---|
| `AzkarIconTokens.ADHKAR_MORNING` | `ic_adhkar_morning` | أذكار الصباح | `azkar_adhkar_morning_line` | `azkar_adhkar_morning_filled` | `azkar_adhkar_morning_3d` |
| `AzkarIconTokens.ADHKAR_EVENING` | `ic_adhkar_evening` | أذكار المساء | `azkar_adhkar_evening_line` | `azkar_adhkar_evening_filled` | `azkar_adhkar_evening_3d` |
| `AzkarIconTokens.ADHKAR_DAILY_AWRAAD` | `ic_adhkar_daily_awraad` | الأوراد اليومية | `azkar_adhkar_daily_awraad_line` | `azkar_adhkar_daily_awraad_filled` | `azkar_adhkar_daily_awraad_3d` |
| `AzkarIconTokens.ADHKAR_FAVORITES` | `ic_adhkar_favorites` | المفضلة | `azkar_adhkar_favorites_line` | `azkar_adhkar_favorites_filled` | `azkar_adhkar_favorites_3d` |
| `AzkarIconTokens.ADHKAR_TASBIH` | `ic_adhkar_tasbih` | التسبيح | `azkar_adhkar_tasbih_line` | `azkar_adhkar_tasbih_filled` | `azkar_adhkar_tasbih_3d` |
| `AzkarIconTokens.PRAYER_QIBLA` | `ic_prayer_qibla` | القبلة | `azkar_prayer_qibla_line` | `azkar_prayer_qibla_filled` | `azkar_prayer_qibla_3d` |
| `AzkarIconTokens.QURAN_MUSHAF` | `ic_quran_mushaf` | المصحف الشريف | `azkar_quran_mushaf_line` | `azkar_quran_mushaf_filled` | `azkar_quran_mushaf_3d` |
| `AzkarIconTokens.PRAYER_TIMES` | `ic_prayer_times` | مواقيت الصلاة | `azkar_prayer_times_line` | `azkar_prayer_times_filled` | `azkar_prayer_times_3d` |
| `AzkarIconTokens.DAILY_PLAN` | `ic_daily_plan` | الخطة اليومية | `azkar_daily_plan_line` | `azkar_daily_plan_filled` | `azkar_daily_plan_3d` |
| `AzkarIconTokens.WIDGETS_GALLERY` | `ic_widgets_gallery` | مركز التحكم بالودجت | `azkar_widgets_gallery_line` | `azkar_widgets_gallery_filled` | `azkar_widgets_gallery_3d` |
| `AzkarIconTokens.SETTINGS_DOWNLOADS` | `ic_settings_downloads` | التحميلات وإدارة المساحة | `azkar_settings_downloads_line` | `azkar_settings_downloads_filled` | `azkar_settings_downloads_3d` |
| `AzkarIconTokens.PRAYER_FAJR` | `ic_prayer_fajr` | الفجر | `azkar_prayer_fajr_line` | `azkar_prayer_fajr_filled` | `azkar_prayer_fajr_3d` |
| `AzkarIconTokens.PRAYER_DHUHR` | `ic_prayer_dhuhr` | الظهر | `azkar_prayer_dhuhr_line` | `azkar_prayer_dhuhr_filled` | `azkar_prayer_dhuhr_3d` |
| `AzkarIconTokens.PRAYER_ASR` | `ic_prayer_asr` | العصر | `azkar_prayer_asr_line` | `azkar_prayer_asr_filled` | `azkar_prayer_asr_3d` |
| `AzkarIconTokens.PRAYER_MAGHRIB` | `ic_prayer_maghrib` | المغرب | `azkar_prayer_maghrib_line` | `azkar_prayer_maghrib_filled` | `azkar_prayer_maghrib_3d` |
| `AzkarIconTokens.PRAYER_ISHA` | `ic_prayer_isha` | العشاء | `azkar_prayer_isha_line` | `azkar_prayer_isha_filled` | `azkar_prayer_isha_3d` |
| `AzkarIconTokens.PRAYER_SUNNAH` | `ic_prayer_sunnah` | السنن وقيام الليل | `azkar_prayer_sunnah_line` | `azkar_prayer_sunnah_filled` | `azkar_prayer_sunnah_3d` |
| `AzkarIconTokens.PLAN_COMPLETED` | `ic_plan_completed` | مهام مكتملة | `azkar_plan_completed_line` | `azkar_plan_completed_filled` | `azkar_plan_completed_3d` |
| `AzkarIconTokens.PLAN_PROGRESS` | `ic_plan_progress` | تقدم الخطة | `azkar_plan_progress_line` | `azkar_plan_progress_filled` | `azkar_plan_progress_3d` |
| `AzkarIconTokens.SETTINGS_GENERAL` | `ic_settings_general` | عام | `azkar_settings_general_line` | `azkar_settings_general_filled` | `azkar_settings_general_3d` |
| `AzkarIconTokens.SETTINGS_APPEARANCE` | `ic_settings_appearance` | المظهر والألوان | `azkar_settings_appearance_line` | `azkar_settings_appearance_filled` | `azkar_settings_appearance_3d` |
| `AzkarIconTokens.SETTINGS_PRIVACY` | `ic_settings_privacy` | الخصوصية والنسخ الاحتياطي | `azkar_settings_privacy_line` | `azkar_settings_privacy_filled` | `azkar_settings_privacy_3d` |
| `AzkarIconTokens.SETTINGS_ACCESSIBILITY` | `ic_settings_accessibility` | سهولة الاستخدام | `azkar_settings_accessibility_line` | `azkar_settings_accessibility_filled` | `azkar_settings_accessibility_3d` |
| `AzkarIconTokens.ACTION_SEARCH` | `ic_action_search` | بحث | `azkar_action_search_line` | `azkar_action_search_filled` | `azkar_action_search_3d` |
| `AzkarIconTokens.ACTION_SHARE` | `ic_action_share` | مشاركة | `azkar_action_share_line` | `azkar_action_share_filled` | `azkar_action_share_3d` |
| `AzkarIconTokens.ACTION_DOWNLOAD` | `ic_action_download` | تحميل | `azkar_action_download_line` | `azkar_action_download_filled` | `azkar_action_download_3d` |

## Code contract

- `AzkarIconTokens.kt` owns stable semantic IDs.
- `AzkarIconCatalog.kt` is the single mapping from semantic ID to three drawable resources.
- `AzkarIconResolver.kt` resolves the selected `IconStyleOption` from the catalog.
- Screen code should pass a semantic ID; it must not reference a drawable resource directly.
- The catalog fails fast if an icon is missing a style or maps two styles to the same resource. Unknown IDs resolve to null.

## Final-pack replacement procedure

1. Match each supplied icon to an existing semantic ID in this index.
2. Replace the corresponding three XML drawables (or update only their resource references in the catalog).
3. Preserve every `AzkarIconTokens` value.
4. Run `AzkarIconCatalogTest` and the Android verification workflow.
5. Do not delete legacy drawable assets until a repository-wide usage audit proves they are unused.

## Current scope

26 semantic icons across Adhkar, Quran, prayer, daily plan, widgets, settings, and common actions. This is the first stable base pack; later icon batches should extend this catalog rather than create parallel registries.
