package ai.bfb.azkar

import org.junit.Assert.assertEquals
import org.junit.Test

class DailyPlanV1CalendarProvidersTest {
    @Test fun futureCountsDhikrMembersAndDeduplicatesAcrossTasksWithoutInventingPrayerItems() {
        val tasks = listOf(
            DailyPlanTask(
                id = "group-a", kind = DailyTaskKind.COLLECTION, title = "مجموعة",
                detail = "", target = 1, completed = false,
                dhikrIds = listOf("d1", "d2", "d3")
            ),
            DailyPlanTask(
                id = "group-b", kind = DailyTaskKind.COLLECTION, title = "مجموعة أخرى",
                detail = "", target = 1, completed = false,
                dhikrIds = listOf("d2", "d4")
            ),
            DailyPlanTask(
                id = "quran", kind = DailyTaskKind.QURAN_PAGES, title = "القرآن",
                detail = "", target = 1, completed = false
            )
        )

        assertEquals(5, DailyPlanV1CalendarProviders.countFuturePlannedItems(tasks))
    }

    @Test fun futureCountsExplicitPrayerTasksButDoesNotAddImplicitOnes() {
        val tasks = listOf(
            DailyPlanTask(
                id = "fajr", kind = DailyTaskKind.PRAYER_FARD, title = "الفجر",
                detail = "", target = 1, completed = false, prayerName = "FAJR"
            )
        )

        assertEquals(1, DailyPlanV1CalendarProviders.countFuturePlannedItems(tasks))
    }
}
