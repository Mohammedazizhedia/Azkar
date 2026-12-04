package ai.bfb.azkar.domain.suggestions

import java.time.LocalTime
import org.junit.Assert.assertEquals
import org.junit.Test

class SmartDhikrSuggestionEngineTest {
    private val candidates = listOf(
        SmartDhikrCandidate("m1", "ذكر الصباح", "morning", 0, 3, false),
        SmartDhikrCandidate("e1", "ذكر المساء", "evening", 0, 3, true),
        SmartDhikrCandidate("g1", "ذكر عام", "general", 0, 3, true),
        SmartDhikrCandidate("m2", "ذكر مكتمل", "morning", 3, 3, true)
    )

    @Test fun prioritizesMorningAndUnfinishedContentInMorningWindow() {
        val result = SmartDhikrSuggestionEngine.suggest(LocalTime.of(8, 0), candidates)
        assertEquals("m1", result.first().id)
        assertEquals(3, result.size)
        assertFalse(result.any { it.id == "m2" })
    }

    @Test fun prioritizesEveningAndFavoritesInEveningWindow() {
        val result = SmartDhikrSuggestionEngine.suggest(LocalTime.of(18, 0), candidates)
        assertEquals("e1", result.first().id)
    }

    @Test fun returnsNoSuggestionWhenAllItemsAreComplete() {
        val completed = candidates.map { it.copy(currentCount = it.target) }
        assertEquals(emptyList<SmartDhikrCandidate>(), SmartDhikrSuggestionEngine.suggest(LocalTime.NOON, completed))
    }

    @Test fun fallsBackToGeneralOutsideMorningAndEveningWindows() {
        val result = SmartDhikrSuggestionEngine.suggest(LocalTime.of(13, 0), candidates)
        assertEquals("g1", result.first().id)
    }

    private fun assertFalse(value: Boolean) = org.junit.Assert.assertFalse(value)
}
