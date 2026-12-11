package ai.bfb.azkar.domain.experience

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BubbleChainPreferencesTest {
    @Test fun chainIsOptInAndUsesSafeDefaults() {
        val preferences = DhikrBubblePreferences()
        assertFalse(preferences.chainEnabled)
        assertEquals(45, preferences.chainIntervalSeconds)
        assertEquals(5, preferences.bubblesPerChain)
        assertEquals(3, preferences.maxConcurrentBubbles)
        assertEquals(1, preferences.chainCount)
    }

    @Test fun zeroChainCountMeansContinuousMode() {
        val preferences = DhikrBubblePreferences(chainEnabled = true, chainCount = 0)
        assertTrue(preferences.chainEnabled)
        assertEquals(0, preferences.chainCount)
    }

    @Test(expected = IllegalArgumentException::class)
    fun intervalCannotBeBelowFiveSeconds() {
        DhikrBubblePreferences(chainIntervalSeconds = 4)
    }

    @Test(expected = IllegalArgumentException::class)
    fun concurrentBubbleLimitCannotExceedTen() {
        DhikrBubblePreferences(maxConcurrentBubbles = 11)
    }

    @Test(expected = IllegalArgumentException::class)
    fun bubbleSizeCannotBeOutsideSupportedRange() {
        DhikrBubblePreferences(chainBubbleSizeDp = 121)
    }
}
