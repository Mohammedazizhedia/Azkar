# Temporary Azkar Icon Pack — Stable Token Contract

This pack supplies original, temporary Android VectorDrawable artwork. It is intentionally replaceable.

- Semantic IDs live in `AzkarIconTokens.kt`.
- Metadata lives in `AzkarIconCatalog.kt`.
- The only ID-to-artwork mapping lives in `AzkarIconResolver.kt`.
- Each semantic ID has three separate resources: `line`, `filled`, and `3d`.
- Final artwork delivery replaces drawable XML only; IDs and screen call sites must remain unchanged.

## Palette and construction
- Refined Line: transparent fill, warm muted-gold stroke.
- Filled: emerald solid fill and stroke.
- Subtle 3D: offset dark-gold depth layer and light-gold foreground.
- Vector viewport: 24 × 24; scalable Android VectorDrawable.

## Stable IDs and resources
- `ic_adhkar_morning` → `azkar_adhkar_morning_{line,filled,3d}.xml`
- `ic_adhkar_evening` → `azkar_adhkar_evening_{line,filled,3d}.xml`
- `ic_adhkar_daily_awraad` → `azkar_adhkar_daily_awraad_{line,filled,3d}.xml`
- `ic_quran_mushaf` → `azkar_quran_mushaf_{line,filled,3d}.xml`
- `ic_prayer_times` → `azkar_prayer_times_{line,filled,3d}.xml`
- `ic_daily_plan` → `azkar_daily_plan_{line,filled,3d}.xml`
- `ic_widgets_gallery` → `azkar_widgets_gallery_{line,filled,3d}.xml`
- `ic_settings_downloads` → `azkar_settings_downloads_{line,filled,3d}.xml`
- `ic_prayer_fajr` → `azkar_prayer_fajr_{line,filled,3d}.xml`
- `ic_prayer_dhuhr` → `azkar_prayer_dhuhr_{line,filled,3d}.xml`
- `ic_prayer_asr` → `azkar_prayer_asr_{line,filled,3d}.xml`
- `ic_prayer_maghrib` → `azkar_prayer_maghrib_{line,filled,3d}.xml`
- `ic_prayer_isha` → `azkar_prayer_isha_{line,filled,3d}.xml`
- `ic_prayer_sunnah` → `azkar_prayer_sunnah_{line,filled,3d}.xml`
- `ic_plan_completed` → `azkar_plan_completed_{line,filled,3d}.xml`
- `ic_plan_progress` → `azkar_plan_progress_{line,filled,3d}.xml`
- `ic_settings_general` → `azkar_settings_general_{line,filled,3d}.xml`
- `ic_settings_appearance` → `azkar_settings_appearance_{line,filled,3d}.xml`
- `ic_settings_privacy` → `azkar_settings_privacy_{line,filled,3d}.xml`
- `ic_settings_accessibility` → `azkar_settings_accessibility_{line,filled,3d}.xml`
- `ic_action_search` → `azkar_action_search_{line,filled,3d}.xml`
- `ic_action_share` → `azkar_action_share_{line,filled,3d}.xml`
- `ic_action_download` → `azkar_action_download_{line,filled,3d}.xml`

These are implementation artwork drafts, not the final commissioned icon pack. Review visual balance at 20dp, 24dp, and 32dp on both light and dark surfaces before release.
