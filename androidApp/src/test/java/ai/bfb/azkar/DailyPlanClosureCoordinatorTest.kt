package ai.bfb.azkar

import ai.bfb.azkar.domain.dailyplan.PlanAxis
import ai.bfb.azkar.domain.dailyplan.PlanDayKind
import ai.bfb.azkar.domain.prayer.FardPrayer
import ai.bfb.azkar.domain.prayer.PrayerAccountabilityDay
import ai.bfb.azkar.domain.prayer.PrayerAccountabilityRecord
import ai.bfb.azkar.domain.prayer.PrayerOutcome
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate

class DailyPlanClosureCoordinatorTest {
    @Test fun closureUsesExistingDhikrCounterAndQuranPageProgress() {
        val date = LocalDate.of(2026, 12, 9)
        val tasks = listOf(
            DailyPlanTask("dhikr-1", DailyTaskKind.MORNING, "ذكر الصباح", "الصباح", 4, false, dhikrId = "canonical-dhikr-1"),
            DailyPlanTask("quran-1", DailyTaskKind.QURAN_PAGES, "ورد الصفحات", "10 - 12", 3, false)
        )
        val snapshot = DailyPlanClosureCoordinator.createSnapshot(
            date, date, tasks, """[{"id":"dhikr-1"},{"id":"quran-1"}]""",
            mapOf("canonical-dhikr-1" to 2), mapOf("canonical-dhikr-1" to 5),
            mapOf("quran-1" to QuranTaskPageProgress(10, 12, setOf(10, 11))),
            null, timezoneId = "Africa/Cairo", closedAtEpochMillis = 1_797_000_000_100,
            dailyDhikrProgress = mapOf("canonical-dhikr-1" to 2)
        )
        assertEquals(0.4, snapshot.axisScores.first { it.axis == PlanAxis.ADHKAR }.score, 0.0001)
        assertEquals(2.0 / 3.0, snapshot.axisScores.first { it.axis == PlanAxis.QURAN }.score, 0.0001)
        assertEquals(0.0, snapshot.axisScores.first { it.axis == PlanAxis.PRAYER }.score, 0.0001)
        assertEquals("""[{"id":"dhikr-1"},{"id":"quran-1"}]""", snapshot.planJson)
        val frozenProgress = JSONObject(snapshot.progressSnapshotJson)
        assertEquals(2, frozenProgress.getJSONArray("dhikrCounters").getJSONObject(0).getInt("count"))
        assertEquals(5, frozenProgress.getJSONArray("dhikrCounters").getJSONObject(0).getInt("target"))
        assertEquals(
            2,
            frozenProgress.getJSONArray("quranPageProgress").getJSONObject(0)
                .getJSONArray("visitedPages").length()
        )
    }


    @Test fun closureFreezesPrayerRecordsAndImplicitPrayerProgress() {
        val date = LocalDate.of(2026, 12, 9)
        val emptyDay = PrayerAccountabilityDay.empty(date)
        val prayerDay = emptyDay.replace(
            PrayerAccountabilityRecord(
                date = date,
                prayer = FardPrayer.FAJR,
                outcome = PrayerOutcome.IN_JAMAAH,
                adhanResponseCompleted = true,
                duaAfterAdhanCompleted = true
            )
        )
        val snapshot = DailyPlanClosureCoordinator.createSnapshot(
            date, date, emptyList(), "[]", emptyMap(), emptyMap(), emptyMap(),
            prayerDay, timezoneId = "Africa/Cairo", closedAtEpochMillis = 1_797_000_000_300
        )
        val frozen = JSONObject(snapshot.progressSnapshotJson)
        val storedPrayerDay = frozen.getJSONObject("prayerDay")
        assertEquals(5, storedPrayerDay.getJSONArray("prayers").length())
        assertEquals(
            "IN_JAMAAH",
            storedPrayerDay.getJSONArray("prayers").getJSONObject(0).getString("outcome")
        )
        assertEquals(2, frozen.getJSONArray("implicitPrayerProgress").length())
    }


    @Test fun EidOverrideIsPreservedInClosedSnapshot() {
        val date = LocalDate.of(2026, 12, 11)
        val snapshot = DailyPlanClosureCoordinator.createSnapshot(
            date, date, emptyList(), "[]", emptyMap(), emptyMap(), emptyMap(), null,
            eidDates = mapOf(date to PlanDayKind.EID_FITR),
            timezoneId = "Africa/Cairo",
            closedAtEpochMillis = 1_797_000_000_400
        )
        assertEquals(PlanDayKind.EID_FITR, snapshot.dayKind)
    }

    @Test fun historicalClosureUsesSavedCompletionNotTodaysDhikrCounter() {
        val today = LocalDate.of(2026, 12, 9)
        val historical = today.minusDays(1)
        val task = DailyPlanTask(
            "dhikr-historical", DailyTaskKind.EVENING, "ذكر المساء", "المساء",
            3, true, dhikrId = "canonical-dhikr-2"
        )
        val snapshot = DailyPlanClosureCoordinator.createSnapshot(
            historical, today, listOf(task), "[]",
            mapOf("canonical-dhikr-2" to 0), mapOf("canonical-dhikr-2" to 3),
            emptyMap(), null, timezoneId = "Africa/Cairo", closedAtEpochMillis = 1_797_000_000_200
        )
        assertEquals(1.0, snapshot.axisScores.first { it.axis == PlanAxis.ADHKAR }.score, 0.0001)
    }
    @Test fun historicalLedgerBackedClosureUsesItsOwnRepetitionCounts() {
        val today = LocalDate.of(2026, 12, 13)
        val historical = today.minusDays(1)
        val task = DailyPlanTask(
            "dhikr-historical-ledger", DailyTaskKind.EVENING, "ذكر المساء", "المساء",
            3, false, dhikrId = "evening-ledger"
        )
        val snapshot = DailyPlanClosureCoordinator.createSnapshot(
            historical, today, listOf(task), "[]",
            counterProgress = mapOf("evening-ledger" to 99),
            counterTargets = mapOf("evening-ledger" to 3),
            quranProgress = emptyMap(), prayerDay = null,
            timezoneId = "Africa/Cairo", closedAtEpochMillis = 1_797_000_000_250,
            dailyDhikrProgress = mapOf("evening-ledger" to 2),
            dailyDhikrProgressAvailable = true
        )
        assertEquals(2.0 / 3.0, snapshot.axisScores.first { it.axis == PlanAxis.ADHKAR }.score, 0.001)
        val frozen = JSONObject(snapshot.progressSnapshotJson)
        assertEquals(1, frozen.getInt("dhikrProgressSourceVersion"))
        assertEquals(2, frozen.getJSONArray("dhikrCounters").getJSONObject(0).getInt("count"))
        assertEquals(2, DailyPlanClosureCoordinator.closedDhikrCounterMap(snapshot.progressSnapshotJson)["evening-ledger"])
    }

    @Test fun inferredHijriEidClassificationIsFrozenIntoClosedSnapshot() {
        val date = LocalDate.ofEpochDay(
            java.time.chrono.HijrahChronology.INSTANCE.date(1448, 10, 1).toEpochDay()
        )
        val inferredDates = mergeDailyPlanEidDates(date, emptyMap(), hijriOffsetDays = 0)
        val snapshot = DailyPlanClosureCoordinator.createSnapshot(
            date, date, emptyList(), "[]", emptyMap(), emptyMap(), emptyMap(), null,
            eidDates = inferredDates,
            timezoneId = "Africa/Cairo",
            closedAtEpochMillis = 1_797_000_000_500
        )
        assertEquals(PlanDayKind.EID_FITR, snapshot.dayKind)
    }

    @Test fun closureFreezesEveryMemberOfAGroupedDhikrRoutine() {
        val date = LocalDate.of(2026, 12, 10)
        val task = DailyPlanTask(
            id = "default_${date}_MORNING",
            kind = DailyTaskKind.MORNING,
            title = "أذكار الصباح",
            detail = "أذكار الصباح ← الأوراد اليومية ← الأحزاب الكبرى",
            target = 2,
            completed = false,
            dhikrIds = listOf("m1", "a1"),
            completedDhikrIds = setOf("m1")
        )
        val snapshot = DailyPlanClosureCoordinator.createSnapshot(
            date, date, listOf(task), "[]",
            counterProgress = mapOf("m1" to 3, "a1" to 1),
            counterTargets = mapOf("m1" to 3, "a1" to 4),
            quranProgress = emptyMap(), prayerDay = null,
            timezoneId = "Africa/Cairo", closedAtEpochMillis = 1_797_000_000_600,
            dailyDhikrProgress = mapOf("m1" to 3, "a1" to 1)
        )
        assertEquals(4.0 / 7.0, snapshot.axisScores.first { it.axis == PlanAxis.ADHKAR }.score, 0.001)
        assertEquals(4, snapshot.axisScores.first { it.axis == PlanAxis.ADHKAR }.completedUnits)
        assertEquals(7, snapshot.axisScores.first { it.axis == PlanAxis.ADHKAR }.targetUnits)
        val counters = JSONObject(snapshot.progressSnapshotJson).getJSONArray("dhikrCounters")
        assertEquals(2, counters.length())
        assertEquals("m1", counters.getJSONObject(0).getString("contentId"))
        assertEquals("a1", counters.getJSONObject(1).getString("contentId"))
        assertEquals(0, DailyPlanClosureCoordinator.closedDhikrGroupCompletedCount(snapshot.progressSnapshotJson, listOf(task)))
    }


    @Test fun closedGroupedRoutineCountsCompleteOnlyWhenEveryMemberIsComplete() {
        val date = LocalDate.of(2026, 12, 10)
        val task = DailyPlanTask(
            id = "default_${date}_EVENING",
            kind = DailyTaskKind.EVENING,
            title = "أذكار المساء",
            detail = "أذكار المساء ← الأوراد اليومية ← الأحزاب الكبرى",
            target = 2,
            completed = true,
            dhikrIds = listOf("e1", "a1"),
            completedDhikrIds = setOf("e1", "a1")
        )
        val snapshot = DailyPlanClosureCoordinator.createSnapshot(
            date, date, listOf(task), "[]",
            counterProgress = mapOf("e1" to 2, "a1" to 4),
            counterTargets = mapOf("e1" to 2, "a1" to 4),
            quranProgress = emptyMap(), prayerDay = null,
            timezoneId = "Africa/Cairo", closedAtEpochMillis = 1_797_000_000_700,
            dailyDhikrProgress = mapOf("e1" to 2, "a1" to 4)
        )
        assertEquals(1, DailyPlanClosureCoordinator.closedDhikrGroupCompletedCount(snapshot.progressSnapshotJson, listOf(task)))
    }



    @Test fun groupedMemberMissingTargetFallsBackToOneAndCountsAreClampedForScoring() {
        val date = LocalDate.of(2026, 12, 15)
        val task = DailyPlanTask(
            id = "group-fallback",
            kind = DailyTaskKind.MORNING,
            title = "ورد الصباح",
            detail = "",
            target = 2,
            completed = false,
            dhikrIds = listOf("missing-target", "configured-target")
        )
        val snapshot = DailyPlanClosureCoordinator.createSnapshot(
            date, date, listOf(task), "[]",
            counterProgress = emptyMap(),
            counterTargets = mapOf("configured-target" to 2),
            quranProgress = emptyMap(),
            prayerDay = null,
            timezoneId = "Africa/Cairo",
            closedAtEpochMillis = 1_797_000_000_800,
            dailyDhikrProgress = mapOf("missing-target" to 7, "configured-target" to 9)
        )
        val score = snapshot.axisScores.single { it.axis == PlanAxis.ADHKAR }
        assertEquals(3, score.completedUnits)
        assertEquals(3, score.targetUnits)
        assertEquals(1.0, score.score, 0.0001)
        val counters = JSONObject(snapshot.progressSnapshotJson).getJSONArray("dhikrCounters")
        assertEquals(1, counters.getJSONObject(0).getInt("target"))
        assertEquals(2, counters.getJSONObject(1).getInt("target"))
    }

    @Test fun canonicalDhikrSharedAcrossGroupsContributesOnlyOnceToAxisScore() {
        val date = LocalDate.of(2026, 12, 15)
        val morning = DailyPlanTask(
            id = "morning-group",
            kind = DailyTaskKind.MORNING,
            title = "الصباح",
            detail = "",
            target = 2,
            completed = false,
            dhikrIds = listOf("shared", "morning-only")
        )
        val evening = DailyPlanTask(
            id = "evening-group",
            kind = DailyTaskKind.EVENING,
            title = "المساء",
            detail = "",
            target = 2,
            completed = false,
            dhikrIds = listOf("shared", "evening-only")
        )
        val snapshot = DailyPlanClosureCoordinator.createSnapshot(
            date, date, listOf(morning, evening), "[]",
            counterProgress = emptyMap(),
            counterTargets = mapOf("shared" to 2, "morning-only" to 1, "evening-only" to 3),
            quranProgress = emptyMap(),
            prayerDay = null,
            timezoneId = "Africa/Cairo",
            closedAtEpochMillis = 1_797_000_000_900,
            dailyDhikrProgress = mapOf("shared" to 2, "morning-only" to 1, "evening-only" to 0)
        )
        val score = snapshot.axisScores.single { it.axis == PlanAxis.ADHKAR }
        assertEquals(3, score.completedUnits)
        assertEquals(6, score.targetUnits)
        assertEquals(0.5, score.score, 0.0001)
        assertEquals(3, JSONObject(snapshot.progressSnapshotJson).getJSONArray("dhikrCounters").length())
    }

}
