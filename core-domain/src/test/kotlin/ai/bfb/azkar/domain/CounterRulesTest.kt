package ai.bfb.azkar.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CounterRulesTest {
    @Test
    fun changingTargetPreservesCompletedProgress() {
        assertEquals(CounterProgress(2, 5), CounterProgress(2, 3).changeTarget(5))
    }

    @Test
    fun loweringTargetDoesNotEraseProgressAndIncrementDoesNotClampIt() {
        val lowered = CounterProgress(8, 10).changeTarget(3)
        assertEquals(8, lowered.completed)
        assertTrue(lowered.isComplete)
        assertEquals(lowered, lowered.increment())
    }

    @Test
    fun decrementCanReduceProgressAfterTargetWasLowered() {
        assertEquals(CounterProgress(7, 3), CounterProgress(8, 10).changeTarget(3).decrement())
    }

    @Test
    fun repetitionUsesItemThenCategoryThenGlobalPrecedence() {
        val settings = RepetitionSettings(
            globalDefault = 33,
            categoryOverrides = mapOf("morning" to 50),
            itemOverrides = mapOf("dhikr-1" to 100)
        )
        assertEquals(100, settings.resolve("morning", "dhikr-1"))
        assertEquals(50, settings.resolve("morning", "dhikr-2"))
        assertEquals(33, settings.resolve("evening", "dhikr-3"))
    }

    @Test
    fun changingGlobalDefaultDoesNotEraseCategoryOrItemOverrides() {
        val original = RepetitionSettings(33)
            .withCategoryOverride("morning", 50)
            .withItemOverride("dhikr-1", 100)
        val changed = original.withGlobalDefault(25)
        assertEquals(25, changed.resolve("evening", "dhikr-2"))
        assertEquals(50, changed.resolve("morning", "dhikr-2"))
        assertEquals(100, changed.resolve("morning", "dhikr-1"))
    }

    @Test
    fun nullOverrideRestoresInheritance() {
        val settings = RepetitionSettings(33)
            .withCategoryOverride("morning", 50)
            .withItemOverride("dhikr-1", 100)
            .withItemOverride("dhikr-1", null)
            .withCategoryOverride("morning", null)
        assertEquals(33, settings.resolve("morning", "dhikr-1"))
        assertFalse(settings.resolve("morning", "dhikr-1") == 50)
    }
}
