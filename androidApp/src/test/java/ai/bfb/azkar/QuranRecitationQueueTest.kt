package ai.bfb.azkar

import org.junit.Assert.assertEquals
import org.junit.Test

class QuranRecitationQueueTest {
    @Test
    fun selectedSurahsFollowPublishedCatalogueOrderNotTapOrder() {
        assertEquals(
            listOf(2, 7, 57, 114),
            QuranRecitationQueue.selectedInCatalogueOrder(
                availableSurahs = listOf(2, 7, 57, 114),
                selectedSurahs = linkedSetOf(114, 57, 2, 7),
                downloadedSurahs = emptySet()
            )
        )
    }

    @Test
    fun queueOmitsAlreadyDownloadedAndActiveSurahs() {
        assertEquals(
            listOf(7, 114),
            QuranRecitationQueue.selectedInCatalogueOrder(
                availableSurahs = listOf(2, 7, 57, 114),
                selectedSurahs = setOf(2, 7, 57, 114),
                downloadedSurahs = setOf(2),
                activeSurahs = setOf(57)
            )
        )
    }

    @Test
    fun unavailableSurahsCannotEnterTheQueue() {
        assertEquals(
            listOf(57),
            QuranRecitationQueue.selectedInCatalogueOrder(
                availableSurahs = listOf(1, 57, 114),
                selectedSurahs = setOf(57, 115),
                downloadedSurahs = emptySet()
            )
        )
    }
}
