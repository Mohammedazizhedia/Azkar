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
        assertEquals(true, payload.legacyTaskCompleted)
        assertEquals(setOf("a", "c"), payload.completedDhikrIds)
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
