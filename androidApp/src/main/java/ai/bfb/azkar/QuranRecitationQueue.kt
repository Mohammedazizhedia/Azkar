package ai.bfb.azkar

/** Keeps multi-surah download selection in the provider's published Mushaf order. */
internal object QuranRecitationQueue {
    fun selectedInCatalogueOrder(
        availableSurahs: List<Int>,
        selectedSurahs: Set<Int>,
        downloadedSurahs: Set<Int>,
        activeSurahs: Set<Int> = emptySet()
    ): List<Int> = availableSurahs.distinct().filter { surah ->
        surah in selectedSurahs && surah !in downloadedSurahs && surah !in activeSurahs
    }
}
