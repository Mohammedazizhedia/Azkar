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
            assertTrue(bundle.any { it.canonicalDhikrId == "111" && it.phase == PrayerDhikrPhase.BEFORE_SALAM })
            assertTrue(bundle.any { it.canonicalDhikrId == "104" && it.phase == PrayerDhikrPhase.AFTER_SALAM })
            assertTrue(bundle.any { it.canonicalDhikrId == "109" && it.phase == PrayerDhikrPhase.FLEXIBLE_BEFORE_OR_AFTER_SALAM })
        }
    }

    @Test fun specialTenfoldDhikrIsOnlyIncludedAfterFajrAndMaghrib() {
        assertTrue(PrayerDhikrBundles.forPrayer(PrayerName.FAJR).any { it.canonicalDhikrId == "113" })
        assertTrue(PrayerDhikrBundles.forPrayer(PrayerName.MAGHRIB).any { it.canonicalDhikrId == "113" })
        assertFalse(PrayerDhikrBundles.forPrayer(PrayerName.DHUHR).any { it.canonicalDhikrId == "113" })
        assertFalse(PrayerDhikrBundles.forPrayer(PrayerName.ASR).any { it.canonicalDhikrId == "113" })
        assertFalse(PrayerDhikrBundles.forPrayer(PrayerName.ISHA).any { it.canonicalDhikrId == "113" })
    }

    @Test fun witrDhikrIsKeptSeparateFromTheFiveFardBundles() {
        assertEquals("110", PrayerDhikrBundles.afterWitr.canonicalDhikrId)
        assertEquals(PrayerDhikrPhase.AFTER_WITR, PrayerDhikrBundles.afterWitr.phase)
        assertTrue(PrayerName.entries.all { prayer ->
            PrayerDhikrBundles.forPrayer(prayer).none { it.canonicalDhikrId == "110" }
        })
    }
}
