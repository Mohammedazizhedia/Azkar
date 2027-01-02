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
    fun imageImportKeepsNewestTwelveAndRejectsOnlyUnusedNewImports() {
        val plan = SettingsFlowPolicy.planHomeImageImport(
            existingUris = (1..11).map { "old-$it" },
            importedUris = listOf("new-a", "new-b", "new-c")
        )
        assertEquals(12, plan.retainedUris.size)
        assertEquals(listOf("old-11", "new-a", "new-b", "new-c"), plan.retainedUris.takeLast(4))
        assertTrue(plan.rejectedImportedUris.isEmpty())
        assertEquals("new-c", plan.selectedUri)
    }

    @Test
    fun imageImportRejectsOnlyNewImagesTrimmedByLimit() {
        val plan = SettingsFlowPolicy.planHomeImageImport(
            existingUris = (1..12).map { "old-$it" },
            importedUris = listOf("new-a", "new-b")
        )
        assertEquals((3..12).map { "old-$it" } + "new-a" + "new-b", plan.retainedUris)
        assertFalse("old-1" in plan.retainedUris)
        assertTrue(plan.rejectedImportedUris.isEmpty())
        assertEquals("new-b", plan.selectedUri)
    }

    @Test
    fun imageImportMarksOnlyTrimmedNewFilesForDeletion() {
        val plan = SettingsFlowPolicy.planHomeImageImport(
            existingUris = (1..12).map { "old-$it" },
            importedUris = (1..3).map { "new-$it" }
        )
        assertEquals(
            (4..12).map { "old-$it" } + listOf("new-1", "new-2", "new-3"),
            plan.retainedUris
        )
        assertTrue(plan.rejectedImportedUris.isEmpty())
        assertEquals(12, plan.retainedUris.size)
        assertEquals("new-3", plan.selectedUri)
    }

    @Test
    fun applyDeletesRemovedPersistedAndUnselectedPendingImagesOnly() {
        assertEquals(
            setOf("old-removed", "pending-unused"),
            SettingsFlowPolicy.homeImageUrisToDeleteAfterApply(
                previousUris = setOf("old-kept", "old-removed"),
                nextUris = setOf("old-kept", "pending-kept"),
                pendingUris = setOf("pending-kept", "pending-unused")
            )
        )
    }

    @Test
    fun acceptsImageImportOnlyForCurrentOpenSettingsSession() {
        assertTrue(SettingsFlowPolicy.shouldAcceptHomeImageImport(4, 4, true))
        assertFalse(SettingsFlowPolicy.shouldAcceptHomeImageImport(3, 4, true))
        assertFalse(SettingsFlowPolicy.shouldAcceptHomeImageImport(4, 4, false))
    }


    @Test
    fun settingsRecoveryAppliesOnlyWhileItsFailedSaveIsStillTheLatestRequest() {
        assertTrue(SettingsFlowPolicy.shouldApplySettingsRecovery(7, 7))
        assertFalse(SettingsFlowPolicy.shouldApplySettingsRecovery(6, 7))
        assertFalse(SettingsFlowPolicy.shouldApplySettingsRecovery(7, 8))
    }

}


    @Test
    fun settingsRecoveryAppliesOnlyWhileItsFailedSaveIsStillTheLatestRequest() {
        assertTrue(SettingsFlowPolicy.shouldApplySettingsRecovery(7, 7))
        assertFalse(SettingsFlowPolicy.shouldApplySettingsRecovery(6, 7))
        assertFalse(SettingsFlowPolicy.shouldApplySettingsRecovery(7, 8))
    }
