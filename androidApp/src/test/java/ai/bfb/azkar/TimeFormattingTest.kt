package ai.bfb.azkar

import ai.bfb.azkar.domain.settings.TimeFormatPreference
import org.junit.Assert.assertEquals
import org.junit.Test

class TimeFormattingTest {
    @Test fun systemPreferenceFollowsDeviceClock() {
        assertEquals("HH:mm", clockPattern(TimeFormatPreference.SYSTEM, true))
        assertEquals("h:mm a", clockPattern(TimeFormatPreference.SYSTEM, false))
    }

    @Test fun explicitTwelveAndTwentyFourHourPreferencesOverrideSystem() {
        assertEquals("h:mm a", clockPattern(TimeFormatPreference.HOUR_12, true))
        assertEquals("h:mm a", clockPattern(TimeFormatPreference.HOUR_12, false))
        assertEquals("HH:mm", clockPattern(TimeFormatPreference.HOUR_24, true))
        assertEquals("HH:mm", clockPattern(TimeFormatPreference.HOUR_24, false))
    }
}
