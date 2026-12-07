package ai.bfb.azkar.domain.prayer

import ai.bfb.azkar.domain.widget.PrayerName
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PrayerDhikrBundlesTest {
    @Test fun allFardBundlesReferenceCanonicalPostPrayerContentWithoutDuplicatingText() {
        listOf(PrayerName.FAJR, PrayerName.DHUHR, PrayerName.ASR, PrayerName.MAGHRIB, PrayerName.ISHA).forEach { prayer ->
            val bundle = PrayerDhikrBundles.forPrayer(prayer)
            assertEquals(bundle.size, bundle.map { it.canonicalDhikrId }.toSet().size)
            assertTrue(bundle.any { it.canonicalDhikrId == "encyclopedia-v11-111--after_prayer" && it.phase == PrayerDhikrPhase.BEFORE_SALAM })
            assertTrue(bundle.any { it.canonicalDhikrId == "encyclopedia-v11-104--after_prayer" && it.phase == PrayerDhikrPhase.AFTER_SALAM })
            assertTrue(bundle.any { it.canonicalDhikrId == "encyclopedia-v11-109--after_prayer" && it.phase == PrayerDhikrPhase.FLEXIBLE_BEFORE_OR_AFTER_SALAM })
        }
    }

    @Test fun specialTenfoldDhikrIsOnlyIncludedAfterFajrAndMaghrib() {
        assertTrue(PrayerDhikrBundles.forPrayer(PrayerName.FAJR).any { it.canonicalDhikrId == "encyclopedia-v11-113--after_prayer" })
        assertTrue(PrayerDhikrBundles.forPrayer(PrayerName.MAGHRIB).any { it.canonicalDhikrId == "encyclopedia-v11-113--after_prayer" })
        assertFalse(PrayerDhikrBundles.forPrayer(PrayerName.DHUHR).any { it.canonicalDhikrId == "encyclopedia-v11-113--after_prayer" })
        assertFalse(PrayerDhikrBundles.forPrayer(PrayerName.ASR).any { it.canonicalDhikrId == "encyclopedia-v11-113--after_prayer" })
        assertFalse(PrayerDhikrBundles.forPrayer(PrayerName.ISHA).any { it.canonicalDhikrId == "encyclopedia-v11-113--after_prayer" })
    }

    @Test fun witrDhikrIsKeptSeparateFromTheFiveFardBundles() {
        assertEquals("encyclopedia-v11-110--after_prayer", PrayerDhikrBundles.afterWitr.canonicalDhikrId)
        assertEquals(PrayerDhikrPhase.AFTER_WITR, PrayerDhikrBundles.afterWitr.phase)
        assertTrue(PrayerName.entries.all { prayer ->
            PrayerDhikrBundles.forPrayer(prayer).none { it.canonicalDhikrId == "encyclopedia-v11-110--after_prayer" }
        })
    }
}
