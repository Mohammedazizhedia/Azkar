package ai.bfb.azkar.icons

import ai.bfb.azkar.R
import ai.bfb.azkar.domain.settings.IconStyleOption

/**
 * Single artwork adapter. Replace drawable resources when the final pack arrives;
 * semantic IDs and all screen call sites remain unchanged.
 */
fun resolveAzkarIconDrawable(iconId: String, style: IconStyleOption): Int? {
    if (AzkarIconCatalog.findById(iconId) == null) return null
    val variants = when (iconId) {
        AzkarIconTokens.ADHKAR_MORNING -> Triple(R.drawable.azkar_adhkar_morning_line, R.drawable.azkar_adhkar_morning_filled, R.drawable.azkar_adhkar_morning_3d)
        AzkarIconTokens.ADHKAR_EVENING -> Triple(R.drawable.azkar_adhkar_evening_line, R.drawable.azkar_adhkar_evening_filled, R.drawable.azkar_adhkar_evening_3d)
        AzkarIconTokens.ADHKAR_DAILY_AWRAAD -> Triple(R.drawable.azkar_adhkar_daily_awraad_line, R.drawable.azkar_adhkar_daily_awraad_filled, R.drawable.azkar_adhkar_daily_awraad_3d)
        AzkarIconTokens.QURAN_MUSHAF -> Triple(R.drawable.azkar_quran_mushaf_line, R.drawable.azkar_quran_mushaf_filled, R.drawable.azkar_quran_mushaf_3d)
        AzkarIconTokens.PRAYER_TIMES -> Triple(R.drawable.azkar_prayer_times_line, R.drawable.azkar_prayer_times_filled, R.drawable.azkar_prayer_times_3d)
        AzkarIconTokens.DAILY_PLAN -> Triple(R.drawable.azkar_daily_plan_line, R.drawable.azkar_daily_plan_filled, R.drawable.azkar_daily_plan_3d)
        AzkarIconTokens.WIDGETS_GALLERY -> Triple(R.drawable.azkar_widgets_gallery_line, R.drawable.azkar_widgets_gallery_filled, R.drawable.azkar_widgets_gallery_3d)
        AzkarIconTokens.SETTINGS_DOWNLOADS -> Triple(R.drawable.azkar_settings_downloads_line, R.drawable.azkar_settings_downloads_filled, R.drawable.azkar_settings_downloads_3d)
        AzkarIconTokens.PRAYER_FAJR -> Triple(R.drawable.azkar_prayer_fajr_line, R.drawable.azkar_prayer_fajr_filled, R.drawable.azkar_prayer_fajr_3d)
        AzkarIconTokens.PRAYER_DHUHR -> Triple(R.drawable.azkar_prayer_dhuhr_line, R.drawable.azkar_prayer_dhuhr_filled, R.drawable.azkar_prayer_dhuhr_3d)
        AzkarIconTokens.PRAYER_ASR -> Triple(R.drawable.azkar_prayer_asr_line, R.drawable.azkar_prayer_asr_filled, R.drawable.azkar_prayer_asr_3d)
        AzkarIconTokens.PRAYER_MAGHRIB -> Triple(R.drawable.azkar_prayer_maghrib_line, R.drawable.azkar_prayer_maghrib_filled, R.drawable.azkar_prayer_maghrib_3d)
        AzkarIconTokens.PRAYER_ISHA -> Triple(R.drawable.azkar_prayer_isha_line, R.drawable.azkar_prayer_isha_filled, R.drawable.azkar_prayer_isha_3d)
        AzkarIconTokens.PRAYER_SUNNAH -> Triple(R.drawable.azkar_prayer_sunnah_line, R.drawable.azkar_prayer_sunnah_filled, R.drawable.azkar_prayer_sunnah_3d)
        AzkarIconTokens.PLAN_COMPLETED -> Triple(R.drawable.azkar_plan_completed_line, R.drawable.azkar_plan_completed_filled, R.drawable.azkar_plan_completed_3d)
        AzkarIconTokens.PLAN_PROGRESS -> Triple(R.drawable.azkar_plan_progress_line, R.drawable.azkar_plan_progress_filled, R.drawable.azkar_plan_progress_3d)
        AzkarIconTokens.SETTINGS_GENERAL -> Triple(R.drawable.azkar_settings_general_line, R.drawable.azkar_settings_general_filled, R.drawable.azkar_settings_general_3d)
        AzkarIconTokens.SETTINGS_APPEARANCE -> Triple(R.drawable.azkar_settings_appearance_line, R.drawable.azkar_settings_appearance_filled, R.drawable.azkar_settings_appearance_3d)
        AzkarIconTokens.SETTINGS_PRIVACY -> Triple(R.drawable.azkar_settings_privacy_line, R.drawable.azkar_settings_privacy_filled, R.drawable.azkar_settings_privacy_3d)
        AzkarIconTokens.SETTINGS_ACCESSIBILITY -> Triple(R.drawable.azkar_settings_accessibility_line, R.drawable.azkar_settings_accessibility_filled, R.drawable.azkar_settings_accessibility_3d)
        AzkarIconTokens.ACTION_SEARCH -> Triple(R.drawable.azkar_action_search_line, R.drawable.azkar_action_search_filled, R.drawable.azkar_action_search_3d)
        AzkarIconTokens.ACTION_SHARE -> Triple(R.drawable.azkar_action_share_line, R.drawable.azkar_action_share_filled, R.drawable.azkar_action_share_3d)
        AzkarIconTokens.ACTION_DOWNLOAD -> Triple(R.drawable.azkar_action_download_line, R.drawable.azkar_action_download_filled, R.drawable.azkar_action_download_3d)
        else -> return null
    }
    return when (style) {
        IconStyleOption.REFINED_LINE -> variants.first
        IconStyleOption.FILLED -> variants.second
        IconStyleOption.SUBTLE_3D -> variants.third
    }
}
