package ai.bfb.azkar.settings

/**
 * Pure routing and asynchronous-import guards shared by the settings UI and its regression tests.
 * Keep persistence and draft ownership in MainActivity's existing settings state.
 */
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

    fun shouldAcceptHomeImageImport(
        requestGeneration: Int,
        currentGeneration: Int,
        settingsOpen: Boolean
    ): Boolean = settingsOpen && requestGeneration == currentGeneration
}
