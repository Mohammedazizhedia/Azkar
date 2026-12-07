package ai.bfb.azkar.domain.prayer

import ai.bfb.azkar.domain.widget.PrayerName

/**
 * References the stable V11 display-placement IDs derived from canonical source records.
 * The importer creates IDs in the form encyclopedia-v11-NNN--after_prayer. This mapping stores IDs only; source text, counts, benefits,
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
    val placementId: String,
    val phase: PrayerDhikrPhase
)

object PrayerDhikrBundles {
    private val commonAfterPrayer = listOf(
        PrayerDhikrReference("encyclopedia-v11-104--after_prayer", PrayerDhikrPhase.AFTER_SALAM),
        PrayerDhikrReference("encyclopedia-v11-105--after_prayer", PrayerDhikrPhase.AFTER_SALAM),
        PrayerDhikrReference("encyclopedia-v11-106--after_prayer", PrayerDhikrPhase.AFTER_SALAM),
        PrayerDhikrReference("encyclopedia-v11-107--after_prayer", PrayerDhikrPhase.AFTER_SALAM),
        PrayerDhikrReference("encyclopedia-v11-108--after_prayer", PrayerDhikrPhase.AFTER_SALAM),
        PrayerDhikrReference("encyclopedia-v11-109--after_prayer", PrayerDhikrPhase.FLEXIBLE_BEFORE_OR_AFTER_SALAM),
        PrayerDhikrReference("encyclopedia-v11-112--after_prayer", PrayerDhikrPhase.AFTER_SALAM)
    )

    private val beforeSalam = PrayerDhikrReference("encyclopedia-v11-111--after_prayer", PrayerDhikrPhase.BEFORE_SALAM)
    private val fajrMaghribSpecific = PrayerDhikrReference("encyclopedia-v11-113--after_prayer", PrayerDhikrPhase.AFTER_FAJR_OR_MAGHRIB)
    val afterWitr = PrayerDhikrReference("encyclopedia-v11-110--after_prayer", PrayerDhikrPhase.AFTER_WITR)

    fun forPrayer(prayer: PrayerName): List<PrayerDhikrReference> = buildList {
        add(beforeSalam)
        addAll(commonAfterPrayer)
        if (prayer == PrayerName.FAJR || prayer == PrayerName.MAGHRIB) add(fajrMaghribSpecific)
    }
}
