package ai.bfb.azkar.domain.prayer

/**
 * User-controlled groups for the default recurring Prayer-axis template.
 * Visibility is presentation-only; enabled state controls future projection.
 */
enum class PrayerRoutineCategory {
    OBLIGATORY,
    RAWATIB_BEFORE,
    RAWATIB_AFTER,
    ADHAN_RESPONSE,
    DUA_AFTER_ADHAN,
    DUHA,
    QIYAM,
    SHAF_WITR,
    POST_PRAYER_ADHKAR
}

data class PrayerRoutineDefaultItem(
    /** Stable identity; independent of localized title text. */
    val id: String,
    val category: PrayerRoutineCategory,
    val prayer: FardPrayer? = null,
    /** Set only when this default item has a known rakaat target, e.g. Rawatib. */
    val rakaatTarget: Int? = null
) {
    init {
        require(id.isNotBlank())
        require(rakaatTarget == null || rakaatTarget > 0)
        require((category in setOf(
            PrayerRoutineCategory.OBLIGATORY,
            PrayerRoutineCategory.RAWATIB_BEFORE,
            PrayerRoutineCategory.RAWATIB_AFTER,
            PrayerRoutineCategory.ADHAN_RESPONSE,
            PrayerRoutineCategory.DUA_AFTER_ADHAN,
            PrayerRoutineCategory.POST_PRAYER_ADHKAR
        )) == (prayer != null)) {
            "Per-prayer routine categories must identify their associated obligatory prayer."
        }
        require(
            (category == PrayerRoutineCategory.RAWATIB_BEFORE && rakaatTarget == prayer?.rawatibBeforeRequired) ||
            (category == PrayerRoutineCategory.RAWATIB_AFTER && rakaatTarget == prayer?.rawatibAfterRequired) ||
            (category !in setOf(PrayerRoutineCategory.RAWATIB_BEFORE, PrayerRoutineCategory.RAWATIB_AFTER) && rakaatTarget == null)
        ) {
            "Only applicable Rawatib items carry their canonical rakaat target."
        }
    }
}

data class PrayerRoutinePreferences(
    val visibleCategories: Set<PrayerRoutineCategory> = PrayerRoutineCategory.entries.toSet(),
    val enabledCategories: Set<PrayerRoutineCategory> = PrayerRoutineCategory.entries.toSet(),
    val visiblePrayers: Set<FardPrayer> = FardPrayer.entries.toSet(),
    val enabledPrayers: Set<FardPrayer> = FardPrayer.entries.toSet()
) {
    init {
        require(visibleCategories.all { it in PrayerRoutineCategory.entries })
        require(enabledCategories.all { it in PrayerRoutineCategory.entries })
        require(visiblePrayers.all { it in FardPrayer.entries })
        require(enabledPrayers.all { it in FardPrayer.entries })
    }

    fun isVisible(item: PrayerRoutineDefaultItem): Boolean =
        item.category in visibleCategories && (item.prayer == null || item.prayer in visiblePrayers)

    fun isEnabled(item: PrayerRoutineDefaultItem): Boolean =
        item.category in enabledCategories && (item.prayer == null || item.prayer in enabledPrayers)
}

object PrayerRoutineDefaults {
    /** Complete approved starter template. The list is descriptive until V2 persistence/projection is wired. */
    fun items(): List<PrayerRoutineDefaultItem> = buildList {
        FardPrayer.entries.forEach { prayer ->
            add(PrayerRoutineDefaultItem("prayer-default-fard-${prayer.name.lowercase()}", PrayerRoutineCategory.OBLIGATORY, prayer))
            if (prayer.rawatibBeforeRequired > 0) {
                add(PrayerRoutineDefaultItem(
                    "prayer-default-rawatib-before-${prayer.name.lowercase()}",
                    PrayerRoutineCategory.RAWATIB_BEFORE,
                    prayer,
                    prayer.rawatibBeforeRequired
                ))
            }
            if (prayer.rawatibAfterRequired > 0) {
                add(PrayerRoutineDefaultItem(
                    "prayer-default-rawatib-after-${prayer.name.lowercase()}",
                    PrayerRoutineCategory.RAWATIB_AFTER,
                    prayer,
                    prayer.rawatibAfterRequired
                ))
            }
            add(PrayerRoutineDefaultItem("prayer-default-adhan-response-${prayer.name.lowercase()}", PrayerRoutineCategory.ADHAN_RESPONSE, prayer))
            add(PrayerRoutineDefaultItem("prayer-default-adhan-dua-${prayer.name.lowercase()}", PrayerRoutineCategory.DUA_AFTER_ADHAN, prayer))
            add(PrayerRoutineDefaultItem("prayer-default-post-adhkar-${prayer.name.lowercase()}", PrayerRoutineCategory.POST_PRAYER_ADHKAR, prayer))
        }
        add(PrayerRoutineDefaultItem("prayer-default-duha", PrayerRoutineCategory.DUHA))
        add(PrayerRoutineDefaultItem("prayer-default-qiyam", PrayerRoutineCategory.QIYAM))
        add(PrayerRoutineDefaultItem("prayer-default-shaf-witr", PrayerRoutineCategory.SHAF_WITR))
    }
}
