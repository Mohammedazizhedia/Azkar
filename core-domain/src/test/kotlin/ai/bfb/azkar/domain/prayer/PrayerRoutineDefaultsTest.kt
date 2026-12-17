package ai.bfb.azkar.domain.prayer

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PrayerRoutineDefaultsTest {
    @Test
    fun starterTemplateIncludesAllApprovedCategories() {
        val items = PrayerRoutineDefaults.items()
        assertEquals(28, items.size)
        assertEquals(
            PrayerRoutineCategory.entries.toSet(),
            items.map { it.category }.toSet()
        )
        assertEquals(5, items.count { it.category == PrayerRoutineCategory.OBLIGATORY })
        assertEquals(5, items.count { it.category == PrayerRoutineCategory.ADHAN_RESPONSE })
        assertEquals(5, items.count { it.category == PrayerRoutineCategory.DUA_AFTER_ADHAN })
        assertEquals(5, items.count { it.category == PrayerRoutineCategory.POST_PRAYER_ADHKAR })
        assertEquals(3, items.count { it.category in setOf(PrayerRoutineCategory.DUHA, PrayerRoutineCategory.QIYAM, PrayerRoutineCategory.SHAF_WITR) })
    }

    @Test
    fun rawatibDefaultsUseExistingPerPrayerCountsAndSkipInapplicableItems() {
        val items = PrayerRoutineDefaults.items()
        val rawatib = items.filter { it.category in setOf(PrayerRoutineCategory.RAWATIB_BEFORE, PrayerRoutineCategory.RAWATIB_AFTER) }
        assertEquals(5, rawatib.size)
        assertEquals(12, rawatib.sumOf { it.rakaatTarget ?: 0 })
        assertFalse(rawatib.any { it.prayer == FardPrayer.ASR })
    }

    @Test
    fun visibilityAndEnablementAreIndependentAndDefaultOn() {
        val item = PrayerRoutineDefaults.items().first { it.category == PrayerRoutineCategory.OBLIGATORY && it.prayer == FardPrayer.FAJR }
        val defaults = PrayerRoutinePreferences()
        assertTrue(defaults.isVisible(item))
        assertTrue(defaults.isEnabled(item))

        val hiddenOnly = defaults.copy(visiblePrayers = defaults.visiblePrayers - FardPrayer.FAJR)
        assertFalse(hiddenOnly.isVisible(item))
        assertTrue(hiddenOnly.isEnabled(item))

        val disabledOnly = defaults.copy(enabledCategories = defaults.enabledCategories - PrayerRoutineCategory.OBLIGATORY)
        assertTrue(disabledOnly.isVisible(item))
        assertFalse(disabledOnly.isEnabled(item))
    }

    @Test
    fun stableIdsDoNotDependOnDisplayText() {
        val first = PrayerRoutineDefaults.items().map { it.id }
        val second = PrayerRoutineDefaults.items().map { it.id }
        assertEquals(first, second)
        assertEquals(first.size, first.distinct().size)
    }
}
