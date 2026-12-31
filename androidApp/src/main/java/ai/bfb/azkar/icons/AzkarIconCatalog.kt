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
        AzkarIconSpec(AzkarIconTokens.ADHKAR_MORNING, "أذكار الصباح", "Morning Adhkar", AzkarIconDomain.ADHKAR_GROUP, "ic_morning_old", IconStyleOption.SUBTLE_3D),
        AzkarIconSpec(AzkarIconTokens.ADHKAR_EVENING, "أذكار المساء", "Evening Adhkar", AzkarIconDomain.ADHKAR_GROUP, "ic_evening_old", IconStyleOption.SUBTLE_3D),
        AzkarIconSpec(AzkarIconTokens.ADHKAR_DAILY_AWRAAD, "الأوراد اليومية", "Daily Awraad", AzkarIconDomain.ADHKAR_GROUP, "ic_awraad_old", IconStyleOption.SUBTLE_3D),
        AzkarIconSpec(AzkarIconTokens.QURAN_MUSHAF, "المصحف الشريف", "Mushaf", AzkarIconDomain.QURAN, "ic_mushaf_old", IconStyleOption.REFINED_LINE),
        AzkarIconSpec(AzkarIconTokens.PRAYER_TIMES, "مواقيت الصلاة", "Prayer Times", AzkarIconDomain.PRAYER, "ic_prayer_old", IconStyleOption.REFINED_LINE),
        AzkarIconSpec(AzkarIconTokens.DAILY_PLAN, "الخطة اليومية", "Daily Plan", AzkarIconDomain.DAILY_PLAN, "ic_plan_old", IconStyleOption.REFINED_LINE),
        AzkarIconSpec(AzkarIconTokens.WIDGETS_GALLERY, "مركز التحكم بالودجت", "Widgets Control Center", AzkarIconDomain.WIDGET, "ic_widget_old", IconStyleOption.FILLED),
        AzkarIconSpec(AzkarIconTokens.SETTINGS_DOWNLOADS, "التحميلات وإدارة المساحة", "Downloads & Storage", AzkarIconDomain.SETTINGS_CATEGORY, "ic_downloads_old", IconStyleOption.REFINED_LINE),
        AzkarIconSpec(AzkarIconTokens.PRAYER_FAJR, "الفجر", "Fajr", AzkarIconDomain.PRAYER, "ic_fajr_old", IconStyleOption.REFINED_LINE),
        AzkarIconSpec(AzkarIconTokens.PRAYER_DHUHR, "الظهر", "Dhuhr", AzkarIconDomain.PRAYER, "ic_dhuhr_old", IconStyleOption.REFINED_LINE),
        AzkarIconSpec(AzkarIconTokens.PRAYER_ASR, "العصر", "Asr", AzkarIconDomain.PRAYER, "ic_asr_old", IconStyleOption.REFINED_LINE),
        AzkarIconSpec(AzkarIconTokens.PRAYER_MAGHRIB, "المغرب", "Maghrib", AzkarIconDomain.PRAYER, "ic_maghrib_old", IconStyleOption.REFINED_LINE),
        AzkarIconSpec(AzkarIconTokens.PRAYER_ISHA, "العشاء", "Isha", AzkarIconDomain.PRAYER, "ic_isha_old", IconStyleOption.REFINED_LINE),
        AzkarIconSpec(AzkarIconTokens.PRAYER_SUNNAH, "السنن وقيام الليل", "Sunnah & Qiyam", AzkarIconDomain.PRAYER, "ic_sunnah_old", IconStyleOption.SUBTLE_3D),
        AzkarIconSpec(AzkarIconTokens.PLAN_COMPLETED, "مهام مكتملة", "Completed Tasks", AzkarIconDomain.DAILY_PLAN, "ic_done_old", IconStyleOption.FILLED),
        AzkarIconSpec(AzkarIconTokens.PLAN_PROGRESS, "تقدم الخطة", "Plan Progress", AzkarIconDomain.DAILY_PLAN, "ic_progress_old", IconStyleOption.REFINED_LINE),
        AzkarIconSpec(AzkarIconTokens.SETTINGS_GENERAL, "عام", "General", AzkarIconDomain.SETTINGS_CATEGORY, "ic_set_general_old", IconStyleOption.REFINED_LINE),
        AzkarIconSpec(AzkarIconTokens.SETTINGS_APPEARANCE, "المظهر والألوان", "Appearance", AzkarIconDomain.SETTINGS_CATEGORY, "ic_set_theme_old", IconStyleOption.REFINED_LINE),
        AzkarIconSpec(AzkarIconTokens.SETTINGS_PRIVACY, "الخصوصية والنسخ الاحتياطي", "Privacy & Backup", AzkarIconDomain.SETTINGS_CATEGORY, "ic_set_privacy_old", IconStyleOption.REFINED_LINE),
        AzkarIconSpec(AzkarIconTokens.SETTINGS_ACCESSIBILITY, "سهولة الاستخدام", "Accessibility", AzkarIconDomain.SETTINGS_CATEGORY, "ic_set_a11y_old", IconStyleOption.REFINED_LINE),
        AzkarIconSpec(AzkarIconTokens.ACTION_SEARCH, "بحث", "Search", AzkarIconDomain.ACTION, "ic_search_old", IconStyleOption.REFINED_LINE, allowsScopeOverride = false),
        AzkarIconSpec(AzkarIconTokens.ACTION_SHARE, "مشاركة", "Share", AzkarIconDomain.ACTION, "ic_share_old", IconStyleOption.REFINED_LINE, allowsScopeOverride = false),
        AzkarIconSpec(AzkarIconTokens.ACTION_DOWNLOAD, "تحميل", "Download", AzkarIconDomain.ACTION, "ic_dl_old", IconStyleOption.REFINED_LINE, allowsScopeOverride = false)
    )
    private val byId = items.associateBy { it.id }
    private val byLegacyName = items.associateBy { it.legacyDrawableName }
    fun findById(id: String): AzkarIconSpec? = byId[id]
    fun resolveLegacyName(legacyName: String): AzkarIconSpec? = byLegacyName[legacyName]
}
