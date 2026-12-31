package ai.bfb.azkar.icons

import ai.bfb.azkar.R
import ai.bfb.azkar.domain.settings.IconStyleOption

/**
 * Resolves stable semantic IDs to the artwork currently packaged in the app.
 * This is a replaceable artwork layer: final icon files can be swapped without
 * changing IDs or any screen call sites. Missing visual variants safely fall back.
 */
fun resolveAzkarIconDrawable(iconId: String, style: IconStyleOption): Int? {
    val spec = AzkarIconCatalog.findById(iconId) ?: return null
    val variants = when (iconId) {
        AzkarIconTokens.ADHKAR_MORNING -> Triple(R.drawable.ic_adhkar_morning_line, R.drawable.ic_adhkar_morning_filled, R.drawable.ic_adhkar_morning_filled)
        AzkarIconTokens.ADHKAR_EVENING -> Triple(R.drawable.ic_adhkar_evening_3d, R.drawable.ic_adhkar_evening_3d, R.drawable.ic_adhkar_evening_3d)
        AzkarIconTokens.ADHKAR_DAILY_AWRAAD -> Triple(R.drawable.ic_adhkar_daily_awraad_line, R.drawable.ic_adhkar_daily_awraad_line, R.drawable.ic_adhkar_daily_awraad_line)
        AzkarIconTokens.QURAN_MUSHAF -> Triple(R.drawable.ic_quran_mushaf_line, R.drawable.ic_quran_mushaf_line, R.drawable.ic_quran_mushaf_line)
        AzkarIconTokens.PRAYER_TIMES -> Triple(R.drawable.ic_prayer_times_line, R.drawable.ic_prayer_times_filled, R.drawable.ic_prayer_times_3d)
        AzkarIconTokens.DAILY_PLAN -> Triple(R.drawable.ic_daily_plan_line, R.drawable.ic_daily_plan_line, R.drawable.ic_daily_plan_line)
        AzkarIconTokens.WIDGETS_GALLERY -> Triple(R.drawable.ic_widgets_gallery_filled, R.drawable.ic_widgets_gallery_filled, R.drawable.ic_widgets_gallery_filled)
        AzkarIconTokens.SETTINGS_DOWNLOADS -> Triple(R.drawable.ic_settings_downloads_line, R.drawable.ic_settings_downloads_line, R.drawable.ic_settings_downloads_line)
        AzkarIconTokens.PRAYER_FAJR -> Triple(R.drawable.ic_prayer_fajr_line, R.drawable.ic_prayer_fajr_line, R.drawable.ic_prayer_fajr_line)
        AzkarIconTokens.PRAYER_DHUHR -> Triple(R.drawable.ic_prayer_dhuhr_line, R.drawable.ic_prayer_dhuhr_line, R.drawable.ic_prayer_dhuhr_line)
        AzkarIconTokens.PRAYER_ASR -> Triple(R.drawable.ic_prayer_asr_line, R.drawable.ic_prayer_asr_line, R.drawable.ic_prayer_asr_line)
        AzkarIconTokens.PRAYER_MAGHRIB -> Triple(R.drawable.ic_prayer_maghrib_line, R.drawable.ic_prayer_maghrib_line, R.drawable.ic_prayer_maghrib_line)
        AzkarIconTokens.PRAYER_ISHA -> Triple(R.drawable.ic_prayer_isha_line, R.drawable.ic_prayer_isha_line, R.drawable.ic_prayer_isha_line)
        AzkarIconTokens.PRAYER_SUNNAH -> Triple(R.drawable.ic_prayer_sunnah_line, R.drawable.ic_prayer_sunnah_line, R.drawable.ic_prayer_sunnah_line)
        AzkarIconTokens.PLAN_COMPLETED -> Triple(R.drawable.ic_plan_completed_line, R.drawable.ic_plan_completed_line, R.drawable.ic_plan_completed_line)
        AzkarIconTokens.PLAN_PROGRESS -> Triple(R.drawable.ic_plan_progress_line, R.drawable.ic_plan_progress_line, R.drawable.ic_plan_progress_line)
        AzkarIconTokens.SETTINGS_GENERAL -> Triple(R.drawable.ic_settings_general_line, R.drawable.ic_settings_general_line, R.drawable.ic_settings_general_line)
        AzkarIconTokens.SETTINGS_APPEARANCE -> Triple(R.drawable.ic_settings_appearance_line, R.drawable.ic_settings_appearance_line, R.drawable.ic_settings_appearance_line)
        AzkarIconTokens.SETTINGS_PRIVACY -> Triple(R.drawable.ic_settings_privacy_line, R.drawable.ic_settings_privacy_line, R.drawable.ic_settings_privacy_line)
        AzkarIconTokens.SETTINGS_ACCESSIBILITY -> Triple(R.drawable.ic_settings_accessibility_line, R.drawable.ic_settings_accessibility_line, R.drawable.ic_settings_accessibility_line)
        AzkarIconTokens.ACTION_SEARCH -> Triple(R.drawable.ic_action_search_line, R.drawable.ic_action_search_line, R.drawable.ic_action_search_line)
        AzkarIconTokens.ACTION_SHARE -> Triple(R.drawable.ic_action_share_line, R.drawable.ic_action_share_line, R.drawable.ic_action_share_line)
        AzkarIconTokens.ACTION_DOWNLOAD -> Triple(R.drawable.ic_action_download_line, R.drawable.ic_action_download_line, R.drawable.ic_action_download_line)
        else -> return null
    }
    // Keep a defensive catalog guard so stale IDs never resolve accidentally.
    if (spec.id != iconId) return null
    return when (style) {
        IconStyleOption.REFINED_LINE -> variants.first
        IconStyleOption.FILLED -> variants.second
        IconStyleOption.SUBTLE_3D -> variants.third
    }
}
