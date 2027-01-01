package ai.bfb.azkar.settings

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SettingsFlowPolicyTest {
    @Test
    fun acceptsEveryExistingSettingsDestinationIncludingAppearance() {
        listOf(
            "general", "day", "experience", "prayer", "sources",
            "quran", "groups", "items", "appearance"
        ).forEach { destination ->
            assertEquals(destination, SettingsFlowPolicy.normalizeDestination(destination))
        }
    }

    @Test
    fun unknownOrBlankDestinationFallsBackToGeneral() {
        assertEquals("general", SettingsFlowPolicy.normalizeDestination("unknown"))
        assertEquals("general", SettingsFlowPolicy.normalizeDestination(""))
    }

    @Test
    fun acceptsImageImportOnlyForCurrentOpenSettingsSession() {
        assertTrue(SettingsFlowPolicy.shouldAcceptHomeImageImport(4, 4, true))
        assertFalse(SettingsFlowPolicy.shouldAcceptHomeImageImport(3, 4, true))
        assertFalse(SettingsFlowPolicy.shouldAcceptHomeImageImport(4, 4, false))
    }
}
