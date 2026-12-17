package ai.bfb.azkar.domain.prayer

import java.time.LocalTime

enum class PrayerPlanGoalType {
    NAFL,
    QIYAM,
    WITR,
    CUSTOM
}

/**
 * A canonical Quran passage associated with a prayer goal.
 * Ayah bounds are validated structurally here and against the installed Quran corpus
 * before a reader is opened.
 */
data class PrayerPlanQuranPassage(
    val surahNumber: Int,
    val startAyah: Int? = null,
    val endAyah: Int? = null
) {
    init {
        require(surahNumber in 1..114) { "رقم السورة يجب أن يكون بين 1 و114." }
        require((startAyah == null) == (endAyah == null)) {
            "يجب تحديد بداية الآيات ونهايتها معًا."
        }
        require(startAyah == null || startAyah >= 1)
        require(endAyah == null || endAyah >= requireNotNull(startAyah))
        // The corpus-specific upper bound is checked by QuranOfflinePackageRepository.
        require(endAyah == null || endAyah <= 286) {
            "نطاق الآيات يتجاوز الحد البنيوي المسموح؛ تحقق من السورة والمصحف المثبت."
        }
    }
}

data class PrayerPlanGoal(
    val type: PrayerPlanGoalType,
    val rakaatTarget: Int,
    val associatedPrayer: FardPrayer? = null,
    val quranPassage: PrayerPlanQuranPassage? = null,
    val executionTime: LocalTime? = null,
    val notes: String? = null
) {
    init {
        require(rakaatTarget in 1..200) { "عدد الركعات يجب أن يكون بين 1 و200." }
        require(notes == null || notes.length <= 2000)
    }
}
