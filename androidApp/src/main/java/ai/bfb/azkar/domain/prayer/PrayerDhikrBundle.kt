package ai.bfb.azkar.domain.prayer

import ai.bfb.azkar.domain.widget.PrayerName

/**
 * References canonical Dhikr IDs from azkar-encyclopedia-v11.source.json.
 * This mapping deliberately stores IDs only; the source text, counts, benefits,
 * citations and reliability labels remain owned by the content repository.
 */
enum class PrayerDhikrPhase {
    BEFORE_SALAM,
    AFTER_SALAM,
    FLEXIBLE_BEFORE_OR_AFTER_SALAM,
    AFTER_FAJR_OR_MAGHRIB,
    AFTER_WITR
}

data class PrayerDhikrReference(
    val canonicalDhikrId: String,
    val phase: PrayerDhikrPhase
)

object PrayerDhikrBundles {
    private val commonAfterPrayer = listOf(
        PrayerDhikrReference("104", PrayerDhikrPhase.AFTER_SALAM),
        PrayerDhikrReference("105", PrayerDhikrPhase.AFTER_SALAM),
        PrayerDhikrReference("106", PrayerDhikrPhase.AFTER_SALAM),
        PrayerDhikrReference("107", PrayerDhikrPhase.AFTER_SALAM),
        PrayerDhikrReference("108", PrayerDhikrPhase.AFTER_SALAM),
        PrayerDhikrReference("109", PrayerDhikrPhase.FLEXIBLE_BEFORE_OR_AFTER_SALAM),
        PrayerDhikrReference("112", PrayerDhikrPhase.AFTER_SALAM)
    )

    private val beforeSalam = PrayerDhikrReference("111", PrayerDhikrPhase.BEFORE_SALAM)
    private val fajrMaghribSpecific = PrayerDhikrReference("113", PrayerDhikrPhase.AFTER_FAJR_OR_MAGHRIB)
    val afterWitr = PrayerDhikrReference("110", PrayerDhikrPhase.AFTER_WITR)

    fun forPrayer(prayer: PrayerName): List<PrayerDhikrReference> = buildList {
        add(beforeSalam)
        addAll(commonAfterPrayer)
        if (prayer == PrayerName.FAJR || prayer == PrayerName.MAGHRIB) add(fajrMaghribSpecific)
    }
}
