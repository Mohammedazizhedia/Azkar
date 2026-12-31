package ai.bfb.azkar

import ai.bfb.azkar.data.dailyplan.ProjectedQuranPageProgress
import ai.bfb.azkar.domain.dailyplan.PlanAxis
import ai.bfb.azkar.domain.dailyplan.PlanItem
import ai.bfb.azkar.domain.dailyplan.PlanPlacement
import ai.bfb.azkar.domain.dailyplan.PlanRuleOrigin
import ai.bfb.azkar.domain.dailyplan.ProjectedPlanItem
import ai.bfb.azkar.domain.dailyplan.QuranPlanTarget
import ai.bfb.azkar.domain.dailyplan.QuranPlanTargetKind
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class DailyPlanWidgetProgressTest {
    private fun quran(id: String, title: String, kind: QuranPlanTargetKind, reference: String) =
        ProjectedPlanItem(
            projectionId = id,
            item = PlanItem(
                id = id,
                axis = PlanAxis.QURAN,
                title = title,
                quranTarget = QuranPlanTarget(kind, reference)
            ),
            placement = PlanPlacement.QURAN,
            origin = PlanRuleOrigin.SCHEDULED,
            sourceRuleId = "rule-$id"
        )

    @Test fun widgetRowsUseExactProjectionIdsAndOnlyQuranItems() {
        val items = listOf(
            quran("quran-a", "ورد الصفحات 10–12", QuranPlanTargetKind.PAGES, "10-12"),
            ProjectedPlanItem(
                "dhikr-a",
                PlanItem("dhikr-a", PlanAxis.ADHKAR, "ذكر"),
                PlanPlacement.MORNING,
                PlanRuleOrigin.SCHEDULED,
                "rule-dhikr"
            ),
            quran("quran-b", "ورد الجزء", QuranPlanTargetKind.JUZ, "2")
        )
        val progress = mapOf(
            "quran-a" to ProjectedQuranPageProgress("quran-a", "quran-a", 10, 12, setOf(10, 12)),
            "another-projection" to ProjectedQuranPageProgress("another-projection", "quran-x", 1, 10, (1..10).toSet())
        )

        val rows = quranWirdWidgetItems(items, progress)

        assertEquals(listOf("quran-a", "quran-b"), rows.map { it.taskId })
        assertEquals(2, rows.first().visitedPages)
        assertEquals(3, rows.first().totalPages)
        assertEquals(66, rows.first().percent)
        assertNull(rows.last().visitedPages)
        assertNull(rows.last().totalPages)
        assertNull(rows.last().percent)
    }

    @Test fun missingPageRangeIsNotGuessedFromTargetOrAnotherProjection() {
        val item = quran("quran-pages", "ورد الصفحات", QuranPlanTargetKind.PAGES, "50-55")
        val rows = quranWirdWidgetItems(
            listOf(item),
            mapOf("different-id" to ProjectedQuranPageProgress("different-id", "other", 1, 604, (1..604).toSet()))
        )

        assertNull(rows.single().visitedPages)
        assertNull(rows.single().totalPages)
        assertNull(rows.single().percent)
        assertEquals(false, rows.single().manuallyMarkedComplete)
    }

    @Test fun adhkarWidgetRowsKeepDistinctGroupContextsAndRejectUnmappedItems() {
        fun adhkar(id: String, canonical: String?, placement: String?, context: String?) =
            ProjectedPlanItem(
                "projection-$id",
                PlanItem(id, PlanAxis.ADHKAR, "ذكر $id", canonicalContentId = canonical,
                    sourcePlacementId = placement, adhkarProgressContextId = context, target = 33),
                PlanPlacement.MORNING, PlanRuleOrigin.SCHEDULED, "rule-$id"
            )
        val rows = adhkarWirdWidgetItems(listOf(
            adhkar("one", "canonical", "placement-one", "group-a"),
            adhkar("duplicate", "canonical", "placement-two", "group-a"),
            adhkar("other-context", "canonical", "placement-three", "group-b"),
            adhkar("missing-canonical", null, "placement-four", "group-a"),
            quran("quran", "ورد القرآن", QuranPlanTargetKind.PAGES, "1-2")
        ))
        assertEquals(listOf("canonical|group-a", "canonical|group-b"),
            rows.map { it.canonicalDhikrId + "|" + it.progressContextId })
        assertEquals(listOf("placement-one", "placement-three"), rows.map { it.placementId })
    }

    @Test fun manualCompletionDoesNotImplyQuranReadingCompletion() {
        val item = quran("quran-manual", "سورة", QuranPlanTargetKind.SURAH, "2")
        val row = quranWirdWidgetItems(listOf(item), emptyMap()).single()
        assertNull(row.visitedPages)
        assertNull(row.totalPages)
        assertEquals(false, row.manuallyMarkedComplete)
    }
}
