package ai.bfb.azkar.data.dailyplan

import ai.bfb.azkar.domain.dailyplan.LegacyDailyPlanTaskProgress
import ai.bfb.azkar.domain.dailyplan.LegacyQuranPageProgress
import ai.bfb.azkar.domain.dailyplan.PlanAxis
import ai.bfb.azkar.domain.dailyplan.PlanDateOverride
import ai.bfb.azkar.domain.dailyplan.PlanItem
import ai.bfb.azkar.domain.prayer.FardPrayer
import ai.bfb.azkar.domain.prayer.PrayerAccountabilityDay
import ai.bfb.azkar.domain.prayer.PrayerOutcome
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class DailyPlanStagedFingerprintTest {
    private val date = LocalDate.of(2026, 12, 15)

    private fun override(items: List<PlanItem> = listOf(
        PlanItem("adhkar-1", PlanAxis.ADHKAR, "أذكار الصباح", target = 3)
    )) = PlanDateOverride(date = date, additions = items)

    private fun progress(
        quran: List<LegacyQuranPageProgress> = listOf(
            LegacyQuranPageProgress("quran-1", 10, 12, setOf(10, 12))
        ),
        tasks: Map<String, LegacyDailyPlanTaskProgress> = mapOf(
            "adhkar-1" to LegacyDailyPlanTaskProgress(true, setOf("d1", "d2"))
        )
    ) = DailyPlanStagedProgressSnapshot(quran, tasks)

    @Test fun identicalPayloadProducesStableLowercaseSha256() {
        val first = DailyPlanStagedFingerprint.compute(date, override(), progress())
        val second = DailyPlanStagedFingerprint.compute(date, override(), progress())
        assertEquals(first, second)
        assertTrue(first.matches(Regex("[0-9a-f]{64}")))
    }

    @Test fun mapAndSetIterationOrderDoesNotChangeFingerprint() {
        val first = progress(
            quran = listOf(
                LegacyQuranPageProgress("q2", 20, 22, setOf(22, 20)),
                LegacyQuranPageProgress("q1", 1, 3, setOf(3, 1))
            ),
            tasks = linkedMapOf(
                "task-b" to LegacyDailyPlanTaskProgress(false, setOf("z", "a")),
                "task-a" to LegacyDailyPlanTaskProgress(true, setOf("m"))
            )
        )
        val reordered = progress(
            quran = listOf(
                LegacyQuranPageProgress("q1", 1, 3, setOf(1, 3)),
                LegacyQuranPageProgress("q2", 20, 22, setOf(20, 22))
            ),
            tasks = linkedMapOf(
                "task-a" to LegacyDailyPlanTaskProgress(true, setOf("m")),
                "task-b" to LegacyDailyPlanTaskProgress(false, setOf("a", "z"))
            )
        )
        assertEquals(
            DailyPlanStagedFingerprint.compute(date, override(), first),
            DailyPlanStagedFingerprint.compute(date, override(), reordered)
        )
    }

    @Test fun changingTaskCompletionOrDhikrProgressChangesFingerprint() {
        val baseline = DailyPlanStagedFingerprint.compute(date, override(), progress())
        assertNotEquals(
            baseline,
            DailyPlanStagedFingerprint.compute(
                date, override(),
                progress(tasks = mapOf("adhkar-1" to LegacyDailyPlanTaskProgress(false, setOf("d1", "d2"))))
            )
        )
        assertNotEquals(
            baseline,
            DailyPlanStagedFingerprint.compute(
                date, override(),
                progress(tasks = mapOf("adhkar-1" to LegacyDailyPlanTaskProgress(true, setOf("d1"))))
            )
        )
    }

    @Test fun changingQuranPagesOrRangeChangesFingerprint() {
        val baseline = DailyPlanStagedFingerprint.compute(date, override(), progress())
        assertNotEquals(
            baseline,
            DailyPlanStagedFingerprint.compute(
                date, override(),
                progress(quran = listOf(LegacyQuranPageProgress("quran-1", 10, 12, setOf(10))))
            )
        )
        assertNotEquals(
            baseline,
            DailyPlanStagedFingerprint.compute(
                date, override(),
                progress(quran = listOf(LegacyQuranPageProgress("quran-1", 9, 12, setOf(10, 12))))
            )
        )
    }

    @Test fun projectedQuranProgressChangesFingerprintAndIgnoresMapIterationOrder() {
        val first = DailyPlanStagedProgressSnapshot(
            quranPageProgress = emptyList(),
            taskProgress = emptyMap(),
            projectedQuranPageProgress = linkedMapOf(
                "routine:morning" to ProjectedQuranPageProgress("routine:morning", "quran-item", 1, 3, setOf(1, 2)),
                "routine:evening" to ProjectedQuranPageProgress("routine:evening", "quran-item", 10, 11, setOf(10))
            )
        )
        val reordered = first.copy(projectedQuranPageProgress = linkedMapOf(
            "routine:evening" to ProjectedQuranPageProgress("routine:evening", "quran-item", 10, 11, setOf(10)),
            "routine:morning" to ProjectedQuranPageProgress("routine:morning", "quran-item", 1, 3, setOf(2, 1))
        ))
        val baseline = DailyPlanStagedFingerprint.compute(date, override(), first)
        assertEquals(baseline, DailyPlanStagedFingerprint.compute(date, override(), reordered))

        val changed = first.copy(projectedQuranPageProgress = first.projectedQuranPageProgress +
            ("routine:morning" to ProjectedQuranPageProgress("routine:morning", "quran-item", 1, 3, setOf(1, 2, 3))))
        assertNotEquals(baseline, DailyPlanStagedFingerprint.compute(date, override(), changed))
    }

    @Test fun changingOverrideContentOrOrderChangesFingerprint() {
        val baseline = DailyPlanStagedFingerprint.compute(date, override(), progress())
        assertNotEquals(
            baseline,
            DailyPlanStagedFingerprint.compute(
                date,
                override(listOf(PlanItem("adhkar-1", PlanAxis.ADHKAR, "محتوى مختلف", target = 3))),
                progress()
            )
        )
        assertNotEquals(
            DailyPlanStagedFingerprint.compute(
                date,
                override(listOf(
                    PlanItem("first", PlanAxis.ADHKAR, "الأول"),
                    PlanItem("second", PlanAxis.ADHKAR, "الثاني")
                )),
                progress()
            ),
            DailyPlanStagedFingerprint.compute(
                date,
                override(listOf(
                    PlanItem("second", PlanAxis.ADHKAR, "الثاني"),
                    PlanItem("first", PlanAxis.ADHKAR, "الأول")
                )),
                progress()
            )
        )
    }

    @Test fun prayerAndNightFieldsContributeToStagedFingerprint() {
        val baseDay = PrayerAccountabilityDay.empty(date)
        val recordedDay = baseDay.copy(
            prayers = baseDay.prayers.map { record ->
                if (record.prayer == FardPrayer.FAJR) {
                    record.copy(
                        outcome = PrayerOutcome.ON_TIME,
                        adhanResponseCompleted = true,
                        duaAfterAdhanCompleted = true
                    )
                } else record
            }
        )
        val baseline = DailyPlanStagedFingerprint.compute(
            date, override(), progress().copy(prayerDay = recordedDay)
        )
        val changedPrayer = recordedDay.copy(
            prayers = recordedDay.prayers.map { record ->
                if (record.prayer == FardPrayer.FAJR) record.copy(duaAfterAdhanCompleted = false)
                else record
            }
        )
        assertNotEquals(
            baseline,
            DailyPlanStagedFingerprint.compute(
                date, override(), progress().copy(prayerDay = changedPrayer)
            )
        )
        val changedNight = recordedDay.copy(
            night = recordedDay.night.copy(qiyamRakaat = 1)
        )
        assertNotEquals(
            baseline,
            DailyPlanStagedFingerprint.compute(
                date, override(), progress().copy(prayerDay = changedNight)
            )
        )
    }

    @Test fun absentPrayerPayloadDoesNotChangeLegacyFingerprint() {
        val withoutPrayer = progress()
        assertEquals(
            DailyPlanStagedFingerprint.compute(date, override(), withoutPrayer),
            DailyPlanStagedFingerprint.compute(date, override(), withoutPrayer.copy(prayerDay = null))
        )
    }

}
