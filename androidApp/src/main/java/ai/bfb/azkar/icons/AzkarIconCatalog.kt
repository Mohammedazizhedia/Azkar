package ai.bfb.azkar.icons

import ai.bfb.azkar.domain.settings.IconStyleOption

enum class AzkarIconDomain { ADHKAR_GROUP, QURAN, PRAYER, DAILY_PLAN, WIDGET, SETTINGS_CATEGORY, ACTION }

data class AzkarIconSpec(
    val id: String, val nameAr: String, val nameEn: String, val domain: AzkarIconDomain,
    val legacyDrawableName: String, val defaultVariant: IconStyleOption,
    val recommendedSizeDp: Int = 24, val allowsScopeOverride: Boolean = true,
    val lineRes: Int = 0, val filledRes: Int = 0, val subtle3dRes: Int = 0
)

object AzkarIconCatalog {
    val items = listOf(
        AzkarIconSpec("ic_adhkar_morning", "أذكار الصباح", "Morning Adhkar", AzkarIconDomain.ADHKAR_GROUP, "ic_morning_old", IconStyleOption.SUBTLE_3D),
        AzkarIconSpec("ic_adhkar_evening", "أذكار المساء", "Evening Adhkar", AzkarIconDomain.ADHKAR_GROUP, "ic_evening_old", IconStyleOption.SUBTLE_3D),
        AzkarIconSpec("ic_adhkar_daily_awraad", "الأوراد اليومية", "Daily Awraad", AzkarIconDomain.ADHKAR_GROUP, "ic_awraad_old", IconStyleOption.SUBTLE_3D),
        AzkarIconSpec("ic_quran_mushaf", "المصحف الشريف", "Mushaf", AzkarIconDomain.QURAN, "ic_mushaf_old", IconStyleOption.REFINED_LINE),
        AzkarIconSpec("ic_prayer_times", "مواقيت الصلاة", "Prayer Times", AzkarIconDomain.PRAYER, "ic_prayer_old", IconStyleOption.REFINED_LINE),
        AzkarIconSpec("ic_daily_plan", "الخطة اليومية", "Daily Plan", AzkarIconDomain.DAILY_PLAN, "ic_plan_old", IconStyleOption.REFINED_LINE),
        AzkarIconSpec("ic_widgets_gallery", "مركز التحكم بالودجت", "Widgets Control Center", AzkarIconDomain.WIDGET, "ic_widget_old", IconStyleOption.FILLED),
        AzkarIconSpec("ic_settings_downloads", "التحميلات وإدارة المساحة", "Downloads & Storage", AzkarIconDomain.SETTINGS_CATEGORY, "ic_downloads_old", IconStyleOption.REFINED_LINE),
        AzkarIconSpec("ic_prayer_fajr", "الفجر", "Fajr", AzkarIconDomain.PRAYER, "ic_fajr_old", IconStyleOption.REFINED_LINE),
        AzkarIconSpec("ic_prayer_dhuhr", "الظهر", "Dhuhr", AzkarIconDomain.PRAYER, "ic_dhuhr_old", IconStyleOption.REFINED_LINE),
        AzkarIconSpec("ic_prayer_asr", "العصر", "Asr", AzkarIconDomain.PRAYER, "ic_asr_old", IconStyleOption.REFINED_LINE),
        AzkarIconSpec("ic_prayer_maghrib", "المغرب", "Maghrib", AzkarIconDomain.PRAYER, "ic_maghrib_old", IconStyleOption.REFINED_LINE),
        AzkarIconSpec("ic_prayer_isha", "العشاء", "Isha", AzkarIconDomain.PRAYER, "ic_isha_old", IconStyleOption.REFINED_LINE),
        AzkarIconSpec("ic_prayer_sunnah", "السنن وقيام الليل", "Sunnah & Qiyam", AzkarIconDomain.PRAYER, "ic_sunnah_old", IconStyleOption.SUBTLE_3D),
        AzkarIconSpec("ic_plan_completed", "مهام مكتملة", "Completed Tasks", AzkarIconDomain.DAILY_PLAN, "ic_done_old", IconStyleOption.FILLED),
        AzkarIconSpec("ic_plan_progress", "تقدم الخطة", "Plan Progress", AzkarIconDomain.DAILY_PLAN, "ic_progress_old", IconStyleOption.REFINED_LINE),
        AzkarIconSpec("ic_settings_general", "عام", "General", AzkarIconDomain.SETTINGS_CATEGORY, "ic_set_general_old", IconStyleOption.REFINED_LINE),
        AzkarIconSpec("ic_settings_appearance", "المظهر والألوان", "Appearance", AzkarIconDomain.SETTINGS_CATEGORY, "ic_set_theme_old", IconStyleOption.REFINED_LINE),
        AzkarIconSpec("ic_settings_privacy", "الخصوصية والنسخ الاحتياطي", "Privacy & Backup", AzkarIconDomain.SETTINGS_CATEGORY, "ic_set_privacy_old", IconStyleOption.REFINED_LINE),
        AzkarIconSpec("ic_settings_accessibility", "سهولة الاستخدام", "Accessibility", AzkarIconDomain.SETTINGS_CATEGORY, "ic_set_a11y_old", IconStyleOption.REFINED_LINE),
        AzkarIconSpec("ic_action_search", "بحث", "Search", AzkarIconDomain.ACTION, "ic_search_old", IconStyleOption.REFINED_LINE, allowsScopeOverride = false),
        AzkarIconSpec("ic_action_share", "مشاركة", "Share", AzkarIconDomain.ACTION, "ic_share_old", IconStyleOption.REFINED_LINE, allowsScopeOverride = false),
        AzkarIconSpec("ic_action_download", "تحميل", "Download", AzkarIconDomain.ACTION, "ic_dl_old", IconStyleOption.REFINED_LINE, allowsScopeOverride = false)
    )
    private val byId = items.associateBy { it.id }
    private val byLegacyName = items.associateBy { it.legacyDrawableName }
    fun findById(id: String): AzkarIconSpec? = byId[id]
    fun resolveLegacyName(legacyName: String): AzkarIconSpec? = byLegacyName[legacyName]
}
