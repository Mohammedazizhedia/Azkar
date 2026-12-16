package ai.bfb.azkar.domain.dailyplan

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class QuranPlanTargetTest {
    @Test fun nativeTargetPreservesKindAndReference() {
        val target = QuranPlanTarget(QuranPlanTargetKind.PAGES, "من 10 إلى 12")
        assertEquals(QuranPlanTargetKind.PAGES, target.kind)
        assertEquals("من 10 إلى 12", target.reference)
    }

    @Test fun blankReferenceIsRejected() {
        assertThrows(IllegalArgumentException::class.java) {
            QuranPlanTarget(QuranPlanTargetKind.SURAH, "  ")
        }
    }

    @Test fun nonQuranAxisCannotCarryQuranTarget() {
        assertThrows(IllegalArgumentException::class.java) {
            PlanItem(
                id = "invalid",
                axis = PlanAxis.ADHKAR,
                title = "ذكر",
                quranTarget = QuranPlanTarget(QuranPlanTargetKind.SURAH, "الكهف")
            )
        }
    }
}
