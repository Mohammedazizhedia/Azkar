package ai.bfb.azkar.settings

/**
 * Pure routing and asynchronous-import guards shared by the settings UI and its regression tests.
 * Keep persistence and draft ownership in MainActivity's existing settings state.
 */
data class HomeImageImportPlan(
    val retainedUris: List<String>,
    val rejectedImportedUris: Set<String>,
    val selectedUri: String?
)

object SettingsFlowPolicy {
    private val destinations = setOf(
        "general",
        "day",
        "experience",
        "prayer",
        "sources",
        "quran",
        "groups",
        "items",
        "appearance"
    )

    fun normalizeDestination(candidate: String): String =
        candidate.takeIf { it in destinations } ?: "general"

    fun planHomeImageImport(
        existingUris: List<String>,
        importedUris: List<String>,
        limit: Int = 12
    ): HomeImageImportPlan {
        require(limit > 0) { "Image limit must be positive" }
        val candidates = (existingUris + importedUris).distinct()
        val retained = candidates.takeLast(limit)
        val retainedSet = retained.toSet()
        val rejected = candidates.filter { it in importedUris && it !in retainedSet }.toSet()
        val selected = importedUris.lastOrNull()?.takeIf { it in retainedSet } ?: retained.lastOrNull()
        return HomeImageImportPlan(retained, rejected, selected)
    }

    fun homeImageUrisToDeleteAfterApply(
        previousUris: Set<String>,
        nextUris: Set<String>,
        pendingUris: Set<String>
    ): Set<String> = (previousUris - nextUris) + (pendingUris - nextUris)

    fun shouldAcceptHomeImageImport(
        requestGeneration: Int,
        currentGeneration: Int,
        settingsOpen: Boolean
    ): Boolean = settingsOpen && requestGeneration == currentGeneration

    /** Runs post-save effects only for the latest settings snapshot. */
    fun shouldApplySettingsSaveEffects(
        completedSaveGeneration: Int,
        currentSaveGeneration: Int
    ): Boolean = completedSaveGeneration == currentSaveGeneration

    /** Prevents an asynchronous recovery read from overwriting a newer optimistic settings edit. */
    fun shouldApplySettingsRecovery(
        failedSaveGeneration: Int,
        currentSaveGeneration: Int
    ): Boolean = failedSaveGeneration == currentSaveGeneration
}
