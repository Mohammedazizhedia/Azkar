package ai.bfb.azkar.domain.dailyplan

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class DailyPlanLegacyPresentationAdapterTest {
    @Test
    fun adaptsLegacyAdhkarMembershipAndSnapshotWithoutDuplicatingIds() {
        val item = PlanItem(
            id = "legacy-group",
            axis = PlanAxis.ADHKAR,
            title = "مجموعة الصباح",
            canonicalContentId = "dhikr-a",
            legacyPayload = LegacyDailyPlanTaskPayload(
                legacyKind = "COLLECTION",
                detail = "نص الذكر",
                dhikrId = "dhikr-a",
                dhikrIds = listOf("dhikr-a", "dhikr-b"),
                benefit = "فضل",
                source = "مرجع"
            )
        )

        val result = DailyPlanLegacyPresentationAdapter.from(item)

        assertEquals(listOf("dhikr-a", "dhikr-b"), result.adhkarMemberIds)
        assertEquals(
            LegacyAdhkarSnapshot("dhikr-a", "نص الذكر", "فضل", "مرجع"),
            result.adhkarSnapshot
        )
        assertNull(result.quranTarget)
    }

    @Test
    fun mapsLegacyQuranTargetIntoNativeTypedTarget() {
        val item = PlanItem(
            id = "legacy-pages",
            axis = PlanAxis.QURAN,
            title = "الصفحات",
            legacyPayload = LegacyDailyPlanTaskPayload(
                legacyKind = "QURAN_PAGES",
                detail = "صفحات الأصل",
                quranTargetKind = "PAGES",
                quranTargetReference = "10-15"
            )
        )

        val result = DailyPlanLegacyPresentationAdapter.from(item)

        assertEquals(QuranPlanTarget(QuranPlanTargetKind.PAGES, "10-15"), result.quranTarget)
        assertNull(result.adhkarSnapshot)
    }

    @Test
    fun nativeQuranTargetTakesPrecedenceOverHistoricalMetadata() {
        val native = QuranPlanTarget(QuranPlanTargetKind.SURAH, "2")
        val item = PlanItem(
            id = "mixed-target",
            axis = PlanAxis.QURAN,
            title = "البقرة",
            quranTarget = native,
            legacyPayload = LegacyDailyPlanTaskPayload(
                legacyKind = "QURAN_PAGES",
                detail = "قديم",
                quranTargetKind = "PAGES",
                quranTargetReference = "1-5"
            )
        )

        assertEquals(native, DailyPlanLegacyPresentationAdapter.from(item).quranTarget)
    }

    @Test
    fun unknownLegacyQuranTargetFailsClosed() {
        val item = PlanItem(
            id = "unknown-target",
            axis = PlanAxis.QURAN,
            title = "هدف قديم",
            legacyPayload = LegacyDailyPlanTaskPayload(
                legacyKind = "QURAN_UNKNOWN",
                detail = "غير معروف"
            )
        )

        assertNull(DailyPlanLegacyPresentationAdapter.from(item).quranTarget)
    }
}
