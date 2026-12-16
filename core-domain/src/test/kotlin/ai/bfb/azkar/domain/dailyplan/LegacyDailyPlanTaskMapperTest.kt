package ai.bfb.azkar.domain.dailyplan

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Test

class LegacyDailyPlanTaskMapperTest {
    @Test fun mapsEveryPersistedV1KindToItsCorrectAxis() {
        val adhkar = listOf("MORNING", "EVENING", "COLLECTION", "FREE_DHIKR")
        val quran = listOf("QURAN_SURAH", "QURAN_JUZ", "QURAN_HIZB", "QURAN_PAGES")
        val prayer = listOf(
            "PRAYER_FARD", "PRAYER_ADHAN_RESPONSE", "PRAYER_WASILA_DUA",
            "PRAYER_FIRST_JAMAAH", "PRAYER_RAWATIB_BEFORE", "PRAYER_RAWATIB_AFTER",
            "PRAYER_POST_ADHKAR", "PRAYER_QIYAM", "PRAYER_SHAF_WITR"
        )
        adhkar.forEach { assertEquals(PlanAxis.ADHKAR, map(it).axis) }
        quran.forEach { assertEquals(PlanAxis.QURAN, map(it).axis) }
        prayer.forEach { assertEquals(PlanAxis.PRAYER, map(it).axis) }
    }

    @Test fun groupedDhikrAndTaskCompletionArePreservedWithoutInventingV2Progress() {
        val item = LegacyDailyPlanTaskMapper.toPlanItem(
            LegacyDailyPlanTaskRecord(
                id = "legacy-group", kind = "COLLECTION", title = "مجموعة", detail = "تفاصيل",
                target = 4, completed = true, dhikrIds = listOf("a", "b", "c", "d"),
                completedDhikrIds = setOf("a", "c"), scheduledTime = "06:00",
                reminderMinutes = 5, benefit = "فضل", source = "مرجع", priority = true,
                scheduleDayOffset = 1
            )
        )
        assertEquals(0, item.completed)
        assertEquals(4, item.target)
        val payload = item.legacyPayload!!
        assertEquals(LegacyDailyPlanTaskProgress(true, setOf("a", "c")), LegacyDailyPlanTaskMapper.toProgress(LegacyDailyPlanTaskRecord(id = "progress", kind = "COLLECTION", title = "مجموعة", detail = "", target = 4, completed = true, dhikrIds = listOf("a", "b", "c", "d"), completedDhikrIds = setOf("a", "c"))))
        assertEquals(listOf("a", "b", "c", "d"), payload.dhikrIds)
        assertEquals(5, payload.reminderMinutes)
        assertEquals("06:00", item.scheduledAt)
        assertEquals(true, payload.priority)
        assertEquals(1, payload.scheduleDayOffset)
    }

    @Test fun quranTargetTypeAndOriginalReferenceRemainTyped() {
        val item = map("QURAN_PAGES")
        assertEquals("PAGES", item.legacyPayload?.quranTargetKind)
        assertEquals("صفحات الأصل", item.legacyPayload?.quranTargetReference)
        assertEquals(QuranPlanTarget(QuranPlanTargetKind.PAGES, "صفحات الأصل"), item.quranTarget)
    }

    @Test fun prayerIdentityAndSubtaskRemainAvailable() {
        val item = LegacyDailyPlanTaskMapper.toPlanItem(
            LegacyDailyPlanTaskRecord(
                id = "fajr-rawatib", kind = "PRAYER_RAWATIB_BEFORE", title = "سنة الفجر",
                detail = "قبل الفرض", target = 2, completed = false,
                prayerName = "FAJR", prayerSubtask = "RAWATIB_BEFORE"
            )
        )
        assertEquals("FAJR", item.legacyPayload?.prayerName)
        assertEquals("RAWATIB_BEFORE", item.legacyPayload?.prayerSubtask)
    }

    @Test fun v1ToV2ProjectionToV1RoundTripPreservesMetadataAndDoesNotInventProgress() {
        val original = LegacyDailyPlanTaskRecord(
            id = "round-trip-group", kind = "COLLECTION", title = "مجموعة الصباح",
            detail = "تفاصيل المجموعة", target = 7, completed = true,
            dhikrId = "canonical-group", dhikrIds = listOf("a", "b", "c"),
            completedDhikrIds = setOf("a", "c"), scheduledTime = "06:15",
            reminderMinutes = 12, benefit = "فضل", source = "مصدر موثق",
            priority = true, scheduleDayOffset = 1
        )
        val v2 = LegacyDailyPlanTaskMapper.toPlanItem(original)
        val projected = ProjectedPlanItem(
            projectionId = "routine-1:${v2.id}",
            item = v2.copy(completed = 0),
            placement = PlanPlacement.MORNING,
            origin = PlanRuleOrigin.ROUTINE,
            sourceRuleId = "routine-1"
        )

        assertEquals(original.copy(completed = false, completedDhikrIds = emptySet()), LegacyDailyPlanTaskMapper.toLegacyRecord(projected))
        assertEquals(original, LegacyDailyPlanTaskMapper.toLegacyRecord(projected, LegacyDailyPlanTaskMapper.toProgress(original)))
    }

    @Test fun futureRoutineProjectionNeverInheritsPreviousDateCompletion() {
        val original = LegacyDailyPlanTaskRecord(id = "routine", kind = "COLLECTION", title = "مجموعة", detail = "", target = 2, completed = true, dhikrIds = listOf("a", "b"), completedDhikrIds = setOf("a", "b"))
        val item = LegacyDailyPlanTaskMapper.toPlanItem(original)
        val projection = DailyPlanProjectionEngine.project(java.time.LocalDate.of(2026, 12, 15), routines = listOf(RoutineTemplateRule("routine", 1, PlanPlacement.MORNING, listOf(item))))
        val projectedRecord = LegacyDailyPlanTaskMapper.toLegacyRecord(projection.items.single())
        assertEquals(false, projectedRecord.completed)
        assertEquals(emptySet<String>(), projectedRecord.completedDhikrIds)
        assertEquals(original, LegacyDailyPlanTaskMapper.toLegacyRecord(projection.items.single(), LegacyDailyPlanTaskMapper.toProgress(original)))
    }

    @Test fun reverseMappingRejectsMissingPayloadAndProgressLeakage() {
        val item = map("QURAN_PAGES")
        val projected = ProjectedPlanItem(
            projectionId = "rule:${item.id}", item = item.copy(legacyPayload = null),
            placement = PlanPlacement.QURAN, origin = PlanRuleOrigin.ROUTINE, sourceRuleId = "rule"
        )
        assertThrows(IllegalArgumentException::class.java) {
            LegacyDailyPlanTaskMapper.toLegacyRecord(projected)
        }

        val withProgress = projected.copy(item = item.copy(completed = 1))
        assertThrows(IllegalArgumentException::class.java) {
            LegacyDailyPlanTaskMapper.toLegacyRecord(withProgress)
        }
    }

    @Test fun reverseMappingRejectsProgressForDhikrOutsideProjectedMembership() {
        val item = LegacyDailyPlanTaskMapper.toPlanItem(
            LegacyDailyPlanTaskRecord(
                id = "group", kind = "COLLECTION", title = "مجموعة", detail = "",
                target = 2, completed = false, dhikrIds = listOf("a", "b")
            )
        )
        val projected = ProjectedPlanItem(
            projectionId = "rule:group", item = item,
            placement = PlanPlacement.MORNING, origin = PlanRuleOrigin.ROUTINE,
            sourceRuleId = "rule"
        )
        assertThrows(IllegalArgumentException::class.java) {
            LegacyDailyPlanTaskMapper.toLegacyRecord(
                projected,
                LegacyDailyPlanTaskProgress(taskCompleted = false, completedDhikrIds = setOf("outside"))
            )
        }
    }

    @Test fun reverseMappingRejectsAxisOrTargetDrift() {
        val item = map("QURAN_PAGES")
        val wrongAxis = ProjectedPlanItem(
            projectionId = "rule:${item.id}", item = item.copy(axis = PlanAxis.PRAYER),
            placement = PlanPlacement.QURAN, origin = PlanRuleOrigin.ROUTINE, sourceRuleId = "rule"
        )
        assertThrows(IllegalArgumentException::class.java) {
            LegacyDailyPlanTaskMapper.toLegacyRecord(wrongAxis)
        }
        val wrongTarget = ProjectedPlanItem(
            projectionId = "rule:${item.id}", item = item.copy(target = 2),
            placement = PlanPlacement.QURAN, origin = PlanRuleOrigin.ROUTINE, sourceRuleId = "rule"
        )
        assertThrows(IllegalArgumentException::class.java) {
            LegacyDailyPlanTaskMapper.toLegacyRecord(wrongTarget)
        }
    }

    @Test fun unknownLegacyKindFailsClosed() {
        assertThrows(IllegalStateException::class.java) { map("FUTURE_UNKNOWN_KIND") }
    }

    @Test fun invalidGroupedMembershipFailsClosed() {
        assertThrows(IllegalArgumentException::class.java) {
            LegacyDailyPlanTaskMapper.toPlanItem(
                LegacyDailyPlanTaskRecord(
                    id = "bad", kind = "COLLECTION", title = "مجموعة", detail = "",
                    target = 2, completed = false, dhikrIds = listOf("a"),
                    completedDhikrIds = setOf("missing")
                )
            )
        }
    }

    private fun map(kind: String): PlanItem = LegacyDailyPlanTaskMapper.toPlanItem(
        LegacyDailyPlanTaskRecord(
            id = "legacy-$kind", kind = kind, title = "مهمة", detail = "صفحات الأصل",
            target = 1, completed = false,
            dhikrId = if (kind in setOf("MORNING", "EVENING", "COLLECTION", "FREE_DHIKR")) "dhikr" else null,
            dhikrIds = if (kind in setOf("MORNING", "EVENING", "COLLECTION", "FREE_DHIKR")) listOf("member") else emptyList()
        )
    )
}
