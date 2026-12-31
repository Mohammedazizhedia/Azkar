package ai.bfb.azkar.icons

import ai.bfb.azkar.R
import ai.bfb.azkar.domain.settings.IconStyleOption

/** Resolves only assets actually supplied by the approved icon pack. Missing variants fall back safely. */
fun resolveAzkarIconDrawable(iconId: String, style: IconStyleOption): Int? {
    val spec = AzkarIconCatalog.findById(iconId) ?: return null
    val bound = when (iconId) {
        "ic_adhkar_morning" -> spec.copy(lineRes = R.drawable.ic_adhkar_morning_line, filledRes = R.drawable.ic_adhkar_morning_filled, subtle3dRes = R.drawable.ic_adhkar_morning_filled)
        "ic_adhkar_evening" -> spec.copy(lineRes = R.drawable.ic_adhkar_evening_3d, filledRes = R.drawable.ic_adhkar_evening_3d, subtle3dRes = R.drawable.ic_adhkar_evening_3d)
        "ic_adhkar_daily_awraad" -> spec.copy(lineRes = R.drawable.ic_adhkar_daily_awraad_line, filledRes = R.drawable.ic_adhkar_daily_awraad_line, subtle3dRes = R.drawable.ic_adhkar_daily_awraad_line)
        "ic_prayer_times" -> spec.copy(lineRes = R.drawable.ic_prayer_times_line, filledRes = R.drawable.ic_prayer_times_filled, subtle3dRes = R.drawable.ic_prayer_times_3d)
        "ic_daily_plan" -> spec.copy(lineRes = R.drawable.ic_daily_plan_line, filledRes = R.drawable.ic_daily_plan_line, subtle3dRes = R.drawable.ic_daily_plan_line)
        "ic_widgets_gallery" -> spec.copy(lineRes = R.drawable.ic_widgets_gallery_filled, filledRes = R.drawable.ic_widgets_gallery_filled, subtle3dRes = R.drawable.ic_widgets_gallery_filled)
        "ic_settings_downloads" -> spec.copy(lineRes = R.drawable.ic_settings_downloads_line, filledRes = R.drawable.ic_settings_downloads_line, subtle3dRes = R.drawable.ic_settings_downloads_line)
        "ic_prayer_fajr" -> spec.copy(lineRes = R.drawable.ic_prayer_fajr_line, filledRes = R.drawable.ic_prayer_fajr_line, subtle3dRes = R.drawable.ic_prayer_fajr_line)
        "ic_prayer_maghrib" -> spec.copy(lineRes = R.drawable.ic_prayer_maghrib_line, filledRes = R.drawable.ic_prayer_maghrib_line, subtle3dRes = R.drawable.ic_prayer_maghrib_line)
        "ic_prayer_isha" -> spec.copy(lineRes = R.drawable.ic_prayer_isha_line, filledRes = R.drawable.ic_prayer_isha_line, subtle3dRes = R.drawable.ic_prayer_isha_line)
        "ic_action_search" -> spec.copy(lineRes = R.drawable.ic_action_search_line, filledRes = R.drawable.ic_action_search_line, subtle3dRes = R.drawable.ic_action_search_line)
        "ic_action_share" -> spec.copy(lineRes = R.drawable.ic_action_share_line, filledRes = R.drawable.ic_action_share_line, subtle3dRes = R.drawable.ic_action_share_line)
        else -> spec
    }
    val resolved = when (style) {
        IconStyleOption.REFINED_LINE -> bound.lineRes.takeIf { it != 0 } ?: bound.filledRes.takeIf { it != 0 } ?: bound.subtle3dRes
        IconStyleOption.FILLED -> bound.filledRes.takeIf { it != 0 } ?: bound.lineRes.takeIf { it != 0 } ?: bound.subtle3dRes
        IconStyleOption.SUBTLE_3D -> bound.subtle3dRes.takeIf { it != 0 } ?: bound.filledRes.takeIf { it != 0 } ?: bound.lineRes
    }
    return resolved.takeIf { it != 0 }
}
