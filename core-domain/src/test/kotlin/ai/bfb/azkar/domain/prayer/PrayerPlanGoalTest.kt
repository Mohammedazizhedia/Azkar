package ai.bfb.azkar.domain.prayer

import ai.bfb.azkar.domain.dailyplan.PlanAxis
import ai.bfb.azkar.domain.dailyplan.PlanItem
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test
import java.time.LocalTime

class PrayerPlanGoalTest {
    @Test
    fun typedGoalPreservesRakaatPrayerQuranPassageAndTime() {
        val goal = PrayerPlanGoal(
            type = PrayerPlanGoalType.QIYAM,
            rakaatTarget = 8,
            associatedPrayer = FardPrayer.ISHA,
            quranPassage = PrayerPlanQuranPassage(
                surahNumber = 18,
                startAyah = 1,
                endAyah = 10
            ),
            executionTime = LocalTime.of(1, 30),
            notes = "ورد ليلة الجمعة"
        )

        assertEquals(8, goal.rakaatTarget)
        assertEquals(FardPrayer.ISHA, goal.associatedPrayer)
        assertEquals(PrayerPlanQuranPassage(18, 1, 10), goal.quranPassage)
        assertEquals(LocalTime.of(1, 30), goal.executionTime)
        assertEquals(
            goal,
            PlanItem(
                id = "night-goal",
                axis = PlanAxis.PRAYER,
                title = "قيام الليل",
                target = 8,
                prayerGoal = goal
            ).prayerGoal
        )
    }

    @Test
    fun rejectsInvalidRakaatAndAyahRanges() {
        assertThrows(IllegalArgumentException::class.java) {
            PrayerPlanGoal(PrayerPlanGoalType.NAFL, rakaatTarget = 0)
        }
        assertThrows(IllegalArgumentException::class.java) {
            PrayerPlanQuranPassage(surahNumber = 18, startAyah = 10, endAyah = 9)
        }
        assertThrows(IllegalArgumentException::class.java) {
            PrayerPlanQuranPassage(surahNumber = 115)
        }
    }

    @Test
    fun prayerGoalMetadataCannotBeAttachedToAnotherAxis() {
        val goal = PrayerPlanGoal(PrayerPlanGoalType.WITR, rakaatTarget = 3)
        assertThrows(IllegalArgumentException::class.java) {
            PlanItem(
                id = "wrong-axis",
                axis = PlanAxis.QURAN,
                title = "وتر",
                prayerGoal = goal
            )
        }
    }
}
