package ai.bfb.azkar.quranws

import org.junit.Assert.assertEquals
import org.junit.Test

class QuranPresentationZoomPolicyTest {
    @Test
    fun naturalKeepsPrintedPageUnlessManualZoomIsHigher() {
        assertEquals(0, quranPresentationZoomStep(presentationStage = 0, manualZoomStep = 0))
        assertEquals(2, quranPresentationZoomStep(presentationStage = 0, manualZoomStep = 2))
    }

    @Test
    fun expandedAndFocusRaiseTheMinimumReadableZoom() {
        assertEquals(1, quranPresentationZoomStep(presentationStage = 1, manualZoomStep = 0))
        assertEquals(2, quranPresentationZoomStep(presentationStage = 2, manualZoomStep = 0))
    }

    @Test
    fun presentationNeverReducesAnExplicitLargerZoom() {
        assertEquals(3, quranPresentationZoomStep(presentationStage = 1, manualZoomStep = 3))
        assertEquals(3, quranPresentationZoomStep(presentationStage = 2, manualZoomStep = 3))
    }

    @Test
    fun rejectsInvalidPresentationOrManualZoomSteps() {
        org.junit.Assert.assertThrows(IllegalArgumentException::class.java) {
            quranPresentationZoomStep(presentationStage = 3, manualZoomStep = 0)
        }
        org.junit.Assert.assertThrows(IllegalArgumentException::class.java) {
            quranPresentationZoomStep(presentationStage = 0, manualZoomStep = 4)
        }
    }
}
