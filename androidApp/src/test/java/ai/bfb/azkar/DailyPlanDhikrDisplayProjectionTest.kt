package ai.bfb.azkar

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class DailyPlanDhikrDisplayProjectionTest {
    private val date = LocalDate.of(2026, 12, 19)

    @Test
    fun expandsEveryGroupMemberAndKeepsFirstCanonicalPlacementOnly() {
        val morning = Dhikr(
            id = "morning-a",
            title = "ذكر الصباح",
            text = "نص الصباح",
            virtue = "فضل الصباح",
            source = "مصدر",
            initialTarget = 3,
            categoryId = "morning",
            categoryLabel = "أذكار الصباح",
            canonicalDhikrId = "canonical-a"
        )
        val sharedMorning = Dhikr(
            id = "shared-morning",
            title = "الورد اليومي",
            text = "نص الورد",
            virtue = "فضل الورد",
            source = "مصدر",
            initialTarget = 7,
            categoryId = "daily",
            categoryLabel = "الأوراد اليومية",
            canonicalDhikrId = "canonical-shared"
        )
        val sharedEveningPlacement = sharedMorning.copy(
            id = "shared-evening",
            categoryId = "evening",
            categoryLabel = "أذكار المساء"
        )
        val evening = Dhikr(
            id = "evening-a",
            title = "ذكر المساء",
            text = "نص المساء",
            virtue = "فضل المساء",
            source = "مصدر",
            initialTarget = 1,
            categoryId = "evening",
            categoryLabel = "أذكار المساء",
            canonicalDhikrId = "canonical-evening"
        )
        val adhkar = listOf(morning, sharedMorning, sharedEveningPlacement, evening)
        val morningTask = DailyPlanTask(
            id = "default_${date}_MORNING",
            kind = DailyTaskKind.MORNING,
            title = "أذكار الصباح",
            detail = "تفاصيل الصباح",
            target = 2,
            completed = false,
            dhikrIds = listOf(morning.id, sharedMorning.id)
        )
        val eveningTask = DailyPlanTask(
            id = "default_${date}_EVENING",
            kind = DailyTaskKind.EVENING,
            title = "أذكار المساء",
            detail = "تفاصيل المساء",
            target = 2,
            completed = false,
            dhikrIds = listOf(sharedEveningPlacement.id, evening.id)
        )

        val result = expandDailyPlanDhikrDisplayTasks(listOf(morningTask, eveningTask), adhkar)

        assertEquals(listOf("morning-a", "shared-morning", "evening-a"), result.mapNotNull { it.dhikrId })
        assertEquals(listOf("أذكار الصباح", "أذكار الصباح", "أذكار المساء"), result.map { it.detail })
        assertTrue(result[0].id.contains("::plan_dhikr::"))
        assertEquals("ذكر الصباح", result[0].title)
        assertEquals("فضل الصباح", result[0].benefit)
        assertFalse(result.mapNotNull { it.dhikrId }.contains("shared-evening"))
    }

    @Test
    fun keepsNonDhikrTasksAndSingleDhikrTasksInTheirOriginalOrder() {
        val dhikr = Dhikr(
            id = "single",
            title = "ذكر منفرد",
            text = "النص",
            virtue = "الفضل",
            source = "المصدر",
            initialTarget = 1,
            categoryId = "general",
            categoryLabel = "أذكار عامة",
            canonicalDhikrId = "single-canonical"
        )
        val adhkarTask = DailyPlanTask(
            id = "adhkar-single",
            kind = DailyTaskKind.FREE_DHIKR,
            title = "ذكر خاص",
            detail = "مجموعة خاصة",
            target = 1,
            completed = false,
            dhikrId = dhikr.id
        )
        val quranTask = DailyPlanTask(
            id = "quran",
            kind = DailyTaskKind.QURAN_SURAH,
            title = "سورة",
            detail = "القرآن",
            target = 1,
            completed = false
        )

        val result = expandDailyPlanDhikrDisplayTasks(listOf(adhkarTask, quranTask), listOf(dhikr))

        assertEquals(listOf("single", null), result.map { it.dhikrId })
        assertEquals(listOf("adhkar-single", "quran"), result.map { it.id })
        assertEquals(quranTask, result.last())
    }
}
