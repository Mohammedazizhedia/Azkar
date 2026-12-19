package ai.bfb.azkar

import ai.bfb.azkar.data.dailyplan.DailyPlanV2ClosureSnapshot
import ai.bfb.azkar.domain.dailyplan.PlanAxis
import org.json.JSONArray
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class DailyPlanV2ClosedArchiveDetailsTest {
    @Test
    fun decoderRestoresFrozenItemsAndAxisSpecificProgress() {
        val date = LocalDate.parse("2026-12-18")
        val projection = JSONArray()
            .put(projected(
                projectionId = "adhkar-projection",
                placement = "MORNING",
                origin = "ROUTINE",
                item = JSONObject()
                    .put("id", "adhkar-item")
                    .put("axis", "ADHKAR")
                    .put("title", "ذكر الصباح")
                    .put("canonicalContentId", "dhikr-canonical")
                    .put("target", 3)
            ))
            .put(projected(
                projectionId = "quran-projection",
                placement = "QURAN",
                origin = "SCHEDULED",
                item = JSONObject()
                    .put("id", "quran-item")
                    .put("axis", "QURAN")
                    .put("title", "ورد الصفحات")
                    .put("target", 1)
                    .put("quranTarget", JSONObject().put("kind", "PAGES").put("reference", "10-14"))
            ))
            .put(projected(
                projectionId = "quran-no-progress",
                placement = "QURAN",
                origin = "ROUTINE",
                item = JSONObject()
                    .put("id", "quran-unread")
                    .put("axis", "QURAN")
                    .put("title", "ورد لم يبدأ")
                    .put("target", 1)
                    .put("quranTarget", JSONObject().put("kind", "PAGES").put("reference", "20-22"))
            ))
            .put(projected(
                projectionId = "prayer-projection",
                placement = "PRAYER",
                origin = "ROUTINE",
                item = JSONObject()
                    .put("id", "prayer-goal")
                    .put("axis", "PRAYER")
                    .put("title", "الوتر")
                    .put("target", 4)
                    .put("prayerGoal", JSONObject()
                        .put("type", "WITR")
                        .put("rakaatTarget", 4)
                        .put("associatedPrayer", "ISHA")
                        .put("notes", "قبل النوم"))
            ))

        val taskProgress = JSONArray().put(
            JSONObject()
                .put("taskId", "prayer-projection")
                .put("taskCompleted", false)
                .put("completedUnits", 2)
                .put("completedDhikrIds", JSONArray())
        )
        val projectedQuran = JSONArray().put(
            JSONObject()
                .put("projectionId", "quran-projection")
                .put("sourceItemId", "quran-item")
                .put("firstPage", 10)
                .put("lastPage", 14)
                .put("visitedPages", JSONArray().put(10).put(12))
        )
        val dateProgress = JSONObject()
            .put("schemaVersion", 4)
            .put("date", date.toString())
            .put("quranPageProgress", JSONArray())
            .put("taskProgress", taskProgress)
            .put("projectedQuranPageProgress", projectedQuran)
        val progress = JSONObject()
            .put("schemaVersion", 1)
            .put("dateProgress", dateProgress)
            .put("dhikrCounts", JSONObject().put("dhikr-canonical", 2))
        val snapshot = DailyPlanV2ClosureSnapshot(
            date = date,
            timezoneId = "Africa/Cairo",
            closedAtEpochMillis = 1_797_000_000_000,
            projectionJson = projection.toString(),
            progressJson = progress.toString(),
            prayerAccountabilityJson = JSONObject()
                .put("schemaVersion", 1)
                .put("date", date.toString())
                .put("prayers", JSONArray())
                .put("night", JSONObject().put("qiyamRakaat", 0).put("shafAndWitrRakaat", 0))
                .toString(),
            axisScoresJson = JSONArray().toString(),
            overallScore = 0.5,
            recordedItemCount = 3,
            totalItemCount = 4,
            scoringAlgorithmVersion = 1
        )

        val items = decodeClosedArchiveItems(snapshot, mapOf(1 to "الفاتحة"))
        val adhkar = items.single { it.axis == PlanAxis.ADHKAR }
        val quran = items.single { it.id == "quran-item" }
        val prayer = items.single { it.axis == PlanAxis.PRAYER }

        assertEquals("ذكر الصباح", adhkar.title)
        assertEquals("الصباح", adhkar.placement)
        assertEquals("روتيني", adhkar.origin)
        assertEquals(2, adhkar.completed)
        assertEquals(3, adhkar.target)

        assertEquals("موضع المصحف: الصفحات 10–14", quran.targetDetail)
        assertEquals(2, quran.completed)
        assertEquals(5, quran.target)
        assertTrue(quran.extraDetails.any { it == "الصفحات المقروءة: 2 / 5" })
        val unreadQuran = items.single { it.id == "quran-unread" }
        assertEquals("ورد لم يبدأ", unreadQuran.title)
        assertEquals("روتيني", unreadQuran.origin)
        assertEquals(0, unreadQuran.completed)
        assertEquals(3, unreadQuran.target)

        assertEquals(2, prayer.completed)
        assertEquals(4, prayer.target)
        assertTrue(prayer.extraDetails.any { it == "نوع الهدف: الوتر" })
        assertTrue(prayer.extraDetails.any { it == "مرتبط بصلاة: العشاء" })
        assertTrue(prayer.extraDetails.any { it == "ملاحظات: قبل النوم" })
    }

    private fun projected(
        projectionId: String,
        placement: String,
        origin: String,
        item: JSONObject
    ) = JSONObject()
        .put("projectionId", projectionId)
        .put("placement", placement)
        .put("origin", origin)
        .put("item", item)
}
