package ai.bfb.azkar.data.widget

import ai.bfb.azkar.domain.widget.SavedPrayerLocation
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class SavedPrayerLocationsCodecTest {
    @Test
    fun roundTripsMultipleLocationsAndTimeZones() {
        val locations = listOf(
            SavedPrayerLocation("Zagazig", 30.5877, 31.5020, "Africa/Cairo"),
            SavedPrayerLocation("London", 51.5072, -0.1276, "Europe/London")
        )
        assertEquals(locations, SavedPrayerLocationsCodec.decode(SavedPrayerLocationsCodec.encode(locations)))
    }

    @Test
    fun rejectsDuplicateNamesCaseInsensitively() {
        val locations = listOf(
            SavedPrayerLocation("Cairo", 30.0444, 31.2357, "Africa/Cairo"),
            SavedPrayerLocation("cAIRO", 30.1, 31.2, "Africa/Cairo")
        )
        assertThrows(IllegalArgumentException::class.java) {
            SavedPrayerLocationsCodec.encode(locations)
        }
    }

    @Test
    fun rejectsInvalidCoordinatesAndTimeZones() {
        assertThrows(IllegalArgumentException::class.java) {
            SavedPrayerLocation("Bad", 95.0, 31.0, "Africa/Cairo")
        }
        assertThrows(IllegalArgumentException::class.java) {
            SavedPrayerLocation("Bad", 30.0, 31.0, "Not/AZone")
        }
    }
}
