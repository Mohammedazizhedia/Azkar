package ai.bfb.azkar.domain.widget

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class SavedPrayerLocationTest {
    @Test fun acceptsValidLocationAndPreservesItsValues() {
        val location = SavedPrayerLocation(
            name = "الزقازيق",
            latitude = 30.5877,
            longitude = 31.5020,
            timeZoneId = "Africa/Cairo"
        )
        assertEquals("الزقازيق", location.name)
        assertEquals(30.5877, location.latitude, 0.0)
        assertEquals(31.5020, location.longitude, 0.0)
        assertEquals("Africa/Cairo", location.timeZoneId)
    }

    @Test fun rejectsBlankName() {
        assertThrows(IllegalArgumentException::class.java) {
            SavedPrayerLocation(" ", 30.0, 31.0, "Africa/Cairo")
        }
    }

    @Test fun rejectsNonFiniteOrOutOfRangeCoordinates() {
        assertThrows(IllegalArgumentException::class.java) {
            SavedPrayerLocation("Test", Double.NaN, 31.0, "Africa/Cairo")
        }
        assertThrows(IllegalArgumentException::class.java) {
            SavedPrayerLocation("Test", 90.1, 31.0, "Africa/Cairo")
        }
        assertThrows(IllegalArgumentException::class.java) {
            SavedPrayerLocation("Test", 30.0, Double.POSITIVE_INFINITY, "Africa/Cairo")
        }
        assertThrows(IllegalArgumentException::class.java) {
            SavedPrayerLocation("Test", 30.0, 181.0, "Africa/Cairo")
        }
    }

    @Test fun rejectsUnknownTimeZone() {
        assertThrows(IllegalArgumentException::class.java) {
            SavedPrayerLocation("Test", 30.0, 31.0, "Not/A_TimeZone")
        }
    }
}
