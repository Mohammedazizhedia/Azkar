package ai.bfb.azkar.icons

import ai.bfb.azkar.R
import ai.bfb.azkar.domain.settings.IconStyleOption

enum class AzkarIconDomain { ADHKAR_GROUP, QURAN, PRAYER, DAILY_PLAN, WIDGET, SETTINGS_CATEGORY, ACTION }

/**
 * One semantic icon definition. The stable ID is the public contract; resource names
 * are replaceable artwork details and must never be used directly by screen code.
 */
data class AzkarIconSpec(
    val id: String,
    val nameAr: String,
    val nameEn: String,
    val domain: AzkarIconDomain,
    val legacyDrawableName: String,
    val defaultVariant: IconStyleOption,
    val recommendedSizeDp: Int = 24,
    val allowsScopeOverride: Boolean = true,
    val lineRes: Int,
    val filledRes: Int,
    val subtle3dRes: Int
) {
    init {
        require(id.isNotBlank())
        require(lineRes != 0 && filledRes != 0 && subtle3dRes != 0) {
            "Every catalog icon must provide all three artwork variants: $id"
        }
        require(lineRes != filledRes && lineRes != subtle3dRes && filledRes != subtle3dRes) {
            "Every catalog icon must map three distinct drawable resources: $id"
        }
    }
}

object AzkarIconCatalog {
    val items = listOf(
        AzkarIconSpec(AzkarIconTokens.HOME, "الرئيسية", "Home", AzkarIconDomain.ACTION, "ic_home_old", IconStyleOption.REFINED_LINE, lineRes = R.drawable.azkar_home_line, filledRes = R.drawable.azkar_home_filled, subtle3dRes = R.drawable.azkar_home_3d),
        AzkarIconSpec(AzkarIconTokens.ADHKAR_MORNING, "أذكار الصباح", "Morning Adhkar", AzkarIconDomain.ADHKAR_GROUP, "ic_morning_old", IconStyleOption.SUBTLE_3D, lineRes = R.drawable.azkar_adhkar_morning_line, filledRes = R.drawable.azkar_adhkar_morning_filled, subtle3dRes = R.drawable.azkar_adhkar_morning_3d),
        AzkarIconSpec(AzkarIconTokens.ADHKAR_EVENING, "أذكار المساء", "Evening Adhkar", AzkarIconDomain.ADHKAR_GROUP, "ic_evening_old", IconStyleOption.SUBTLE_3D, lineRes = R.drawable.azkar_adhkar_evening_line, filledRes = R.drawable.azkar_adhkar_evening_filled, subtle3dRes = R.drawable.azkar_adhkar_evening_3d),
        AzkarIconSpec(AzkarIconTokens.ADHKAR_DAILY_AWRAAD, "الأوراد اليومية", "Daily Awraad", AzkarIconDomain.ADHKAR_GROUP, "ic_awraad_old", IconStyleOption.SUBTLE_3D, lineRes = R.drawable.azkar_adhkar_daily_awraad_line, filledRes = R.drawable.azkar_adhkar_daily_awraad_filled, subtle3dRes = R.drawable.azkar_adhkar_daily_awraad_3d),
        AzkarIconSpec(AzkarIconTokens.QURAN_MUSHAF, "المصحف الشريف", "Mushaf", AzkarIconDomain.QURAN, "ic_mushaf_old", IconStyleOption.REFINED_LINE, lineRes = R.drawable.azkar_quran_mushaf_line, filledRes = R.drawable.azkar_quran_mushaf_filled, subtle3dRes = R.drawable.azkar_quran_mushaf_3d),
        AzkarIconSpec(AzkarIconTokens.PRAYER_TIMES, "مواقيت الصلاة", "Prayer Times", AzkarIconDomain.PRAYER, "ic_prayer_old", IconStyleOption.REFINED_LINE, lineRes = R.drawable.azkar_prayer_times_line, filledRes = R.drawable.azkar_prayer_times_filled, subtle3dRes = R.drawable.azkar_prayer_times_3d),
        AzkarIconSpec(AzkarIconTokens.DAILY_PLAN, "الخطة اليومية", "Daily Plan", AzkarIconDomain.DAILY_PLAN, "ic_plan_old", IconStyleOption.REFINED_LINE, lineRes = R.drawable.azkar_daily_plan_line, filledRes = R.drawable.azkar_daily_plan_filled, subtle3dRes = R.drawable.azkar_daily_plan_3d),
        AzkarIconSpec(AzkarIconTokens.WIDGETS_GALLERY, "مركز التحكم بالودجت", "Widgets Control Center", AzkarIconDomain.WIDGET, "ic_widget_old", IconStyleOption.FILLED, lineRes = R.drawable.azkar_widgets_gallery_line, filledRes = R.drawable.azkar_widgets_gallery_filled, subtle3dRes = R.drawable.azkar_widgets_gallery_3d),
        AzkarIconSpec(AzkarIconTokens.SETTINGS_DOWNLOADS, "التحميلات وإدارة المساحة", "Downloads & Storage", AzkarIconDomain.SETTINGS_CATEGORY, "ic_downloads_old", IconStyleOption.REFINED_LINE, lineRes = R.drawable.azkar_settings_downloads_line, filledRes = R.drawable.azkar_settings_downloads_filled, subtle3dRes = R.drawable.azkar_settings_downloads_3d),
        AzkarIconSpec(AzkarIconTokens.PRAYER_FAJR, "الفجر", "Fajr", AzkarIconDomain.PRAYER, "ic_fajr_old", IconStyleOption.REFINED_LINE, lineRes = R.drawable.azkar_prayer_fajr_line, filledRes = R.drawable.azkar_prayer_fajr_filled, subtle3dRes = R.drawable.azkar_prayer_fajr_3d),
        AzkarIconSpec(AzkarIconTokens.PRAYER_DHUHR, "الظهر", "Dhuhr", AzkarIconDomain.PRAYER, "ic_dhuhr_old", IconStyleOption.REFINED_LINE, lineRes = R.drawable.azkar_prayer_dhuhr_line, filledRes = R.drawable.azkar_prayer_dhuhr_filled, subtle3dRes = R.drawable.azkar_prayer_dhuhr_3d),
        AzkarIconSpec(AzkarIconTokens.PRAYER_ASR, "العصر", "Asr", AzkarIconDomain.PRAYER, "ic_asr_old", IconStyleOption.REFINED_LINE, lineRes = R.drawable.azkar_prayer_asr_line, filledRes = R.drawable.azkar_prayer_asr_filled, subtle3dRes = R.drawable.azkar_prayer_asr_3d),
        AzkarIconSpec(AzkarIconTokens.PRAYER_MAGHRIB, "المغرب", "Maghrib", AzkarIconDomain.PRAYER, "ic_maghrib_old", IconStyleOption.REFINED_LINE, lineRes = R.drawable.azkar_prayer_maghrib_line, filledRes = R.drawable.azkar_prayer_maghrib_filled, subtle3dRes = R.drawable.azkar_prayer_maghrib_3d),
        AzkarIconSpec(AzkarIconTokens.PRAYER_ISHA, "العشاء", "Isha", AzkarIconDomain.PRAYER, "ic_isha_old", IconStyleOption.REFINED_LINE, lineRes = R.drawable.azkar_prayer_isha_line, filledRes = R.drawable.azkar_prayer_isha_filled, subtle3dRes = R.drawable.azkar_prayer_isha_3d),
        AzkarIconSpec(AzkarIconTokens.PRAYER_SUNNAH, "السنن وقيام الليل", "Sunnah & Qiyam", AzkarIconDomain.PRAYER, "ic_sunnah_old", IconStyleOption.SUBTLE_3D, lineRes = R.drawable.azkar_prayer_sunnah_line, filledRes = R.drawable.azkar_prayer_sunnah_filled, subtle3dRes = R.drawable.azkar_prayer_sunnah_3d),
        AzkarIconSpec(AzkarIconTokens.PLAN_COMPLETED, "مهام مكتملة", "Completed Tasks", AzkarIconDomain.DAILY_PLAN, "ic_done_old", IconStyleOption.FILLED, lineRes = R.drawable.azkar_plan_completed_line, filledRes = R.drawable.azkar_plan_completed_filled, subtle3dRes = R.drawable.azkar_plan_completed_3d),
        AzkarIconSpec(AzkarIconTokens.PLAN_PROGRESS, "تقدم الخطة", "Plan Progress", AzkarIconDomain.DAILY_PLAN, "ic_progress_old", IconStyleOption.REFINED_LINE, lineRes = R.drawable.azkar_plan_progress_line, filledRes = R.drawable.azkar_plan_progress_filled, subtle3dRes = R.drawable.azkar_plan_progress_3d),
        AzkarIconSpec(AzkarIconTokens.SETTINGS_GENERAL, "عام", "General", AzkarIconDomain.SETTINGS_CATEGORY, "ic_set_general_old", IconStyleOption.REFINED_LINE, lineRes = R.drawable.azkar_settings_general_line, filledRes = R.drawable.azkar_settings_general_filled, subtle3dRes = R.drawable.azkar_settings_general_3d),
        AzkarIconSpec(AzkarIconTokens.SETTINGS_APPEARANCE, "المظهر والألوان", "Appearance", AzkarIconDomain.SETTINGS_CATEGORY, "ic_set_theme_old", IconStyleOption.REFINED_LINE, lineRes = R.drawable.azkar_settings_appearance_line, filledRes = R.drawable.azkar_settings_appearance_filled, subtle3dRes = R.drawable.azkar_settings_appearance_3d),
        AzkarIconSpec(AzkarIconTokens.SETTINGS_PRIVACY, "الخصوصية والنسخ الاحتياطي", "Privacy & Backup", AzkarIconDomain.SETTINGS_CATEGORY, "ic_set_privacy_old", IconStyleOption.REFINED_LINE, lineRes = R.drawable.azkar_settings_privacy_line, filledRes = R.drawable.azkar_settings_privacy_filled, subtle3dRes = R.drawable.azkar_settings_privacy_3d),
        AzkarIconSpec(AzkarIconTokens.SETTINGS_ACCESSIBILITY, "سهولة الاستخدام", "Accessibility", AzkarIconDomain.SETTINGS_CATEGORY, "ic_set_a11y_old", IconStyleOption.REFINED_LINE, lineRes = R.drawable.azkar_settings_accessibility_line, filledRes = R.drawable.azkar_settings_accessibility_filled, subtle3dRes = R.drawable.azkar_settings_accessibility_3d),
        AzkarIconSpec(AzkarIconTokens.ACTION_SEARCH, "بحث", "Search", AzkarIconDomain.ACTION, "ic_search_old", IconStyleOption.REFINED_LINE, lineRes = R.drawable.azkar_action_search_line, filledRes = R.drawable.azkar_action_search_filled, subtle3dRes = R.drawable.azkar_action_search_3d),
        AzkarIconSpec(AzkarIconTokens.ACTION_SHARE, "مشاركة", "Share", AzkarIconDomain.ACTION, "ic_share_old", IconStyleOption.REFINED_LINE, lineRes = R.drawable.azkar_action_share_line, filledRes = R.drawable.azkar_action_share_filled, subtle3dRes = R.drawable.azkar_action_share_3d),
        AzkarIconSpec(AzkarIconTokens.ACTION_DOWNLOAD, "تحميل", "Download", AzkarIconDomain.ACTION, "ic_dl_old", IconStyleOption.REFINED_LINE, lineRes = R.drawable.azkar_action_download_line, filledRes = R.drawable.azkar_action_download_filled, subtle3dRes = R.drawable.azkar_action_download_3d),
        AzkarIconSpec(AzkarIconTokens.ADHKAR_FAVORITES, "المفضلة", "Favorites", AzkarIconDomain.ADHKAR_GROUP, "ic_favorites_old", IconStyleOption.REFINED_LINE, lineRes = R.drawable.azkar_adhkar_favorites_line, filledRes = R.drawable.azkar_adhkar_favorites_filled, subtle3dRes = R.drawable.azkar_adhkar_favorites_3d),
        AzkarIconSpec(AzkarIconTokens.ADHKAR_TASBIH, "التسبيح", "Tasbih", AzkarIconDomain.ADHKAR_GROUP, "ic_tasbih_old", IconStyleOption.SUBTLE_3D, lineRes = R.drawable.azkar_adhkar_tasbih_line, filledRes = R.drawable.azkar_adhkar_tasbih_filled, subtle3dRes = R.drawable.azkar_adhkar_tasbih_3d),
        AzkarIconSpec(AzkarIconTokens.PRAYER_QIBLA, "القبلة", "Qibla", AzkarIconDomain.PRAYER, "ic_qibla_old", IconStyleOption.REFINED_LINE, lineRes = R.drawable.azkar_prayer_qibla_line, filledRes = R.drawable.azkar_prayer_qibla_filled, subtle3dRes = R.drawable.azkar_prayer_qibla_3d)
    )

    private val byId = items.associateBy { it.id }
    private val byLegacyName = items.associateBy { it.legacyDrawableName }

    init {
        require(byId.size == items.size) { "Duplicate semantic icon IDs in AzkarIconCatalog" }
        require(byLegacyName.size == items.size) { "Duplicate legacy icon aliases in AzkarIconCatalog" }
    }

    fun findById(id: String): AzkarIconSpec? = byId[id]

    /** Stable routing from every SettingsDialog section to the shared semantic icon pack. */
    fun settingsSectionIconId(sectionKey: String): String? = when (sectionKey) {
        "general" -> AzkarIconTokens.SETTINGS_GENERAL
        "appearance" -> AzkarIconTokens.SETTINGS_APPEARANCE
        "day" -> AzkarIconTokens.DAILY_PLAN
        "quran" -> AzkarIconTokens.QURAN_MUSHAF
        "experience" -> AzkarIconTokens.SETTINGS_ACCESSIBILITY
        "prayer" -> AzkarIconTokens.PRAYER_TIMES
        "sources" -> AzkarIconTokens.SETTINGS_PRIVACY
        "groups" -> AzkarIconTokens.ADHKAR_DAILY_AWRAAD
        "items" -> AzkarIconTokens.ADHKAR_MORNING
        else -> null
    }

    fun resolveLegacyName(legacyName: String): AzkarIconSpec? = byLegacyName[legacyName]
}
