package ai.bfb.azkar.domain.dailyplan

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test
import java.time.LocalDate

class QuranPlanSessionContextTest {
    private val date = LocalDate.of(2026, 12, 16)

    private fun projected(
        axis: PlanAxis = PlanAxis.QURAN,
        projectionId: String = "routine-quran:kahf",
        sourceId: String = "kahf"
    ) = ProjectedPlanItem(
        projectionId = projectionId,
        item = PlanItem(sourceId, axis, "سورة الكهف"),
        placement = PlanPlacement.QURAN,
        origin = PlanRuleOrigin.ROUTINE,
        sourceRuleId = "routine-quran"
    )

    @Test fun contextPreservesProjectionAndSourceIdentityAndRange() {
        val context = QuranPlanSessionContext.fromProjection(date, projected(), 293, 304)
        assertEquals(date, context.date)
        assertEquals("routine-quran:kahf", context.projectionId)
        assertEquals("kahf", context.sourceItemId)
        context.requirePageInRange(293)
        context.requirePageInRange(304)
    }

    @Test fun sameSourceInTwoPlacementsKeepsDifferentSessionIdentities() {
        val morning = QuranPlanSessionContext.fromProjection(
            date, projected(projectionId = "morning:kahf"), 293, 304
        )
        val evening = QuranPlanSessionContext.fromProjection(
            date, projected(projectionId = "evening:kahf"), 293, 304
        )
        assertEquals("kahf", morning.sourceItemId)
        assertEquals("kahf", evening.sourceItemId)
        assertEquals(false, morning.projectionId == evening.projectionId)
    }

    @Test fun rejectsNonQuranProjection() {
        assertThrows(IllegalArgumentException::class.java) {
            QuranPlanSessionContext.fromProjection(
                date, projected(axis = PlanAxis.ADHKAR), 1, 1
            )
        }
    }

    @Test fun rejectsInvalidRangesAndOutOfRangePage() {
        assertThrows(IllegalArgumentException::class.java) {
            QuranPlanSessionContext(date, "quran", "kahf", 0, 10)
        }
        val context = QuranPlanSessionContext(date, "quran", "kahf", 10, 20)
        assertThrows(IllegalArgumentException::class.java) { context.requirePageInRange(9) }
        assertThrows(IllegalArgumentException::class.java) { context.requirePageInRange(21) }
    }

    @Test fun rejectsBlankIdentity() {
        assertThrows(IllegalArgumentException::class.java) {
            QuranPlanSessionContext(date, " ", "kahf", 1, 1)
        }
        assertThrows(IllegalArgumentException::class.java) {
            QuranPlanSessionContext(date, "quran", " ", 1, 1)
        }
    }
}
