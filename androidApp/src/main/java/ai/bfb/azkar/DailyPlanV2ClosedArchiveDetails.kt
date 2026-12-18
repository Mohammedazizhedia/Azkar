package ai.bfb.azkar

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ai.bfb.azkar.data.dailyplan.DailyPlanV2ClosureSnapshot
import ai.bfb.azkar.domain.dailyplan.PlanAxis
import org.json.JSONArray
import org.json.JSONObject
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

internal data class ClosedArchiveItem(
    val id: String,
    val title: String,
    val axis: PlanAxis,
    val placement: String,
    val origin: String,
    val completed: Int,
    val target: Int,
    val targetDetail: String?,
    val extraDetails: List<String>
)

@Composable
internal fun DailyPlanV2ClosedArchiveDetails(
    snapshot: DailyPlanV2ClosureSnapshot,
    palette: Palette,
    surahNames: Map<Int, String>
) {
    val items = remember(snapshot.sha256, surahNames) {
        decodeClosedArchiveItems(snapshot, surahNames)
    }
    var selectedAxis by remember(snapshot.sha256) { mutableStateOf<PlanAxis?>(null) }
    val visible = items.filter { selectedAxis == null || it.axis == selectedAxis }
    val closedAt = remember(snapshot.sha256) {
        runCatching {
            Instant.ofEpochMilli(snapshot.closedAtEpochMillis)
                .atZone(ZoneId.of(snapshot.timezoneId))
                .format(DateTimeFormatter.ofPattern("yyyy/MM/dd HH:mm", Locale("ar", "EG")))
        }.getOrDefault(snapshot.date.toString())
    }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            "تفاصيل الأرشيف • أُغلق في $closedAt",
            color = palette.text,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold
        )
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
            listOf(
                null to "الكل",
                PlanAxis.ADHKAR to "الأذكار",
                PlanAxis.QURAN to "القرآن",
                PlanAxis.PRAYER to "الصلاة"
            ).forEach { (axis, label) ->
                TextButton(onClick = { selectedAxis = axis }) {
                    Text(
                        label,
                        color = if (selectedAxis == axis) palette.accent else palette.muted,
                        fontSize = 10.sp,
                        fontWeight = if (selectedAxis == axis) FontWeight.Bold else FontWeight.Normal
                    )
                }
            }
        }
        if (visible.isEmpty()) {
            Text("لا توجد عناصر محفوظة في هذا المحور داخل سجل هذا اليوم.", color = palette.muted, fontSize = 10.sp)
        } else {
            visible.forEach { item ->
                val fraction = if (item.target <= 0) 0f else
                    (item.completed.toFloat() / item.target.toFloat()).coerceIn(0f, 1f)
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    color = palette.background.copy(alpha = 0.38f)
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 11.dp, vertical = 9.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(item.title, color = palette.text, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                        Text(
                            "${archiveAxisLabel(item.axis)} • ${item.placement} • ${item.origin}",
                            color = palette.muted,
                            fontSize = 9.sp
                        )
                        item.targetDetail?.let {
                            Text(it, color = palette.accent, fontSize = 9.sp)
                        }
                        item.extraDetails.forEach { detail ->
                            Text(detail, color = palette.muted, fontSize = 9.sp)
                        }
                        Text(
                            "التقدم المحفوظ: ${item.completed} / ${item.target}",
                            color = palette.text,
                            fontSize = 9.sp
                        )
                        LinearProgressIndicator(
                            progress = { fraction },
                            modifier = Modifier.fillMaxWidth(),
                            color = palette.accent
                        )
                    }
                }
            }
        }
        Text(
            "هذا عرض للقراءة فقط من نسخة الإغلاق المحفوظة؛ لا تُعدّل هذه البيانات عند تغيير الخطة الحالية.",
            color = palette.muted,
            fontSize = 9.sp
        )
    }
}

internal fun decodeClosedArchiveItems(
    snapshot: DailyPlanV2ClosureSnapshot,
    surahNames: Map<Int, String>
): List<ClosedArchiveItem> {
    val progressRoot = JSONObject(snapshot.progressJson)
    val dateProgress = progressRoot.optJSONObject("dateProgress") ?: JSONObject()
    val taskProgress = linkedMapOf<String, JSONObject>()
    val taskArray = dateProgress.optJSONArray("taskProgress") ?: JSONArray()
    for (index in 0 until taskArray.length()) {
        val task = taskArray.optJSONObject(index) ?: continue
        task.optString("taskId").takeIf(String::isNotBlank)?.let { taskProgress[it] = task }
    }
    val dhikrCounts = progressRoot.optJSONObject("dhikrCounts") ?: JSONObject()
    val quranProgress = linkedMapOf<String, JSONObject>()
    val quranArray = dateProgress.optJSONArray("projectedQuranPageProgress") ?: JSONArray()
    for (index in 0 until quranArray.length()) {
        val item = quranArray.optJSONObject(index) ?: continue
        item.optString("projectionId").takeIf(String::isNotBlank)?.let { quranProgress[it] = item }
    }
    val prayerRoot = JSONObject(snapshot.prayerAccountabilityJson)
    val prayerRecords = linkedMapOf<String, JSONObject>()
    val prayers = prayerRoot.optJSONArray("prayers") ?: JSONArray()
    for (index in 0 until prayers.length()) {
        val item = prayers.optJSONObject(index) ?: continue
        item.optString("prayer").takeIf(String::isNotBlank)?.let { prayerRecords[it] = item }
    }
    val night = prayerRoot.optJSONObject("night") ?: JSONObject()
    val projection = JSONArray(snapshot.projectionJson)

    return (0 until projection.length()).mapNotNull { index ->
        val projected = projection.optJSONObject(index) ?: return@mapNotNull null
        val item = projected.optJSONObject("item") ?: return@mapNotNull null
        val id = item.optString("id")
        val projectionId = projected.optString("projectionId")
        val axis = runCatching { PlanAxis.valueOf(item.optString("axis")) }.getOrNull()
            ?: return@mapNotNull null
        val target = item.optInt("target", 1).coerceAtLeast(1)
        var displayTarget = target
        val task = taskProgress[projectionId]
        val completedFromTask = maxOf(
            task?.optInt("completedUnits", 0) ?: 0,
            if (task?.optBoolean("taskCompleted", false) == true) target else 0,
            task?.optJSONArray("completedDhikrIds")?.length() ?: 0
        )
        val targetDetail: String?
        val extra = mutableListOf<String>()
        val completed = when (axis) {
            PlanAxis.ADHKAR -> {
                val canonicalId = item.optNullableString("canonicalContentId") ?: id
                targetDetail = null
                maxOf(dhikrCounts.optInt(canonicalId, 0), completedFromTask).coerceIn(0, target)
            }
            PlanAxis.QURAN -> {
                val targetJson = item.optJSONObject("quranTarget")
                val legacy = item.optJSONObject("legacyPayload")
                val kind = targetJson?.optNullableString("kind")
                    ?: legacy?.optNullableString("quranTargetKind")
                val reference = targetJson?.optNullableString("reference")
                    ?: legacy?.optNullableString("quranTargetReference")
                targetDetail = when (kind) {
                    "SURAH" -> {
                        val number = reference?.toIntOrNull()
                        val name = number?.let(surahNames::get)
                        if (name != null) "موضع المصحف: سورة $name" else "موضع المصحف: السورة ${reference.orEmpty()}"
                    }
                    "JUZ" -> "موضع المصحف: الجزء ${reference.orEmpty()}"
                    "HIZB" -> "موضع المصحف: الحزب ${reference.orEmpty()}"
                    "PAGES" -> "موضع المصحف: الصفحات ${reference.orEmpty().replace("-", "–")}"
                    else -> null
                }
                if (kind == "PAGES") {
                    val range = reference?.split("-", limit = 2)?.mapNotNull { it.toIntOrNull() }
                    if (range?.size == 2 && range[0] in 1..604 && range[1] in range[0]..604) {
                        displayTarget = range[1] - range[0] + 1
                    }
                }
                val pages = quranProgress[projectionId]
                if (pages != null) {
                    val visited = pages.optJSONArray("visitedPages")?.length() ?: 0
                    val pageTarget = (pages.optInt("lastPage") - pages.optInt("firstPage") + 1).coerceAtLeast(1)
                    displayTarget = pageTarget
                    extra += "الصفحات المقروءة: $visited / $pageTarget"
                    visited.coerceAtMost(pageTarget)
                } else {
                    val completedUnits = task?.optInt("completedUnits", 0) ?: 0
                    if (task?.optBoolean("taskCompleted", false) == true) displayTarget
                    else completedUnits.coerceIn(0, displayTarget)
                }
            }
            PlanAxis.PRAYER -> {
                val goal = item.optJSONObject("prayerGoal")
                val goalType = goal?.optNullableString("type")
                val associatedPrayer = goal?.optNullableString("associatedPrayer")
                val passage = goal?.optJSONObject("quranPassage")
                val notes = goal?.optNullableString("notes")
                if (goalType != null) extra += "نوع الهدف: ${archivePrayerGoalLabel(goalType)}"
                if (associatedPrayer != null) extra += "مرتبط بصلاة: ${archivePrayerLabel(associatedPrayer)}"
                if (passage != null) {
                    val number = passage.optInt("surahNumber", 0)
                    val surah = surahNames[number] ?: "السورة $number"
                    val start = passage.optInt("startAyah", 0).takeIf { it > 0 }
                    val end = passage.optInt("endAyah", 0).takeIf { it > 0 }
                    val range = when {
                        start != null && end != null -> " • الآيات $start–$end"
                        start != null -> " • من الآية $start"
                        end != null -> " • حتى الآية $end"
                        else -> ""
                    }
                    extra += "موضع القرآن: $surah$range"
                }
                if (notes != null) extra += "ملاحظات: $notes"
                targetDetail = if (goal != null) "الهدف: ${goal.optInt("rakaatTarget", target)} ركعة" else null
                val prayerProgress = archivePrayerItemProgress(id, task, prayerRecords, night, target)
                prayerProgress.coerceIn(0, target)
            }
        }
        ClosedArchiveItem(
            id = id,
            title = item.optString("title").ifBlank { id },
            axis = axis,
            placement = archivePlacementLabel(projected.optString("placement")),
            origin = archiveOriginLabel(projected.optString("origin")),
            completed = completed,
            target = displayTarget,
            targetDetail = targetDetail,
            extraDetails = extra
        )
    }
}

private fun JSONObject.optNullableString(name: String): String? =
    if (isNull(name)) null else optString(name).takeIf(String::isNotBlank)

private fun archivePrayerItemProgress(
    id: String,
    task: JSONObject?,
    prayerRecords: Map<String, JSONObject>,
    night: JSONObject,
    target: Int
): Int {
    val taskUnits = maxOf(
        task?.optInt("completedUnits", 0) ?: 0,
        if (task?.optBoolean("taskCompleted", false) == true) target else 0
    )
    val prayerName = when {
        id.startsWith("prayer-default-fard-") -> id.removePrefix("prayer-default-fard-")
        id.startsWith("prayer-default-rawatib-before-") -> id.removePrefix("prayer-default-rawatib-before-")
        id.startsWith("prayer-default-rawatib-after-") -> id.removePrefix("prayer-default-rawatib-after-")
        id.startsWith("prayer-default-adhan-response-") -> id.removePrefix("prayer-default-adhan-response-")
        id.startsWith("prayer-default-adhan-dua-") -> id.removePrefix("prayer-default-adhan-dua-")
        id.startsWith("prayer-default-post-adhkar-") -> id.removePrefix("prayer-default-post-adhkar-")
        else -> null
    }
    if (prayerName != null) {
        val record = prayerRecords[prayerName.uppercase()] ?: return taskUnits.coerceAtMost(target)
        val typed = when {
            id.startsWith("prayer-default-fard-") ->
                if (record.optString("outcome") in setOf("ON_TIME", "IN_JAMAAH")) 1 else 0
            id.startsWith("prayer-default-rawatib-before-") -> record.optInt("rawatibBeforeCompleted")
            id.startsWith("prayer-default-rawatib-after-") -> record.optInt("rawatibAfterCompleted")
            id.startsWith("prayer-default-adhan-response-") -> if (record.optBoolean("adhanResponseCompleted")) 1 else 0
            id.startsWith("prayer-default-adhan-dua-") -> if (record.optBoolean("duaAfterAdhanCompleted")) 1 else 0
            else -> if (record.optBoolean("postPrayerAdhkarCompleted")) 1 else 0
        }
        return if (id.startsWith("prayer-default-fard-")) typed else maxOf(typed, taskUnits).coerceAtMost(target)
    }
    val typedNight = when (id) {
        "prayer-default-qiyam" -> night.optInt("qiyamRakaat")
        "prayer-default-shaf-witr" -> night.optInt("shafAndWitrRakaat")
        else -> null
    }
    return (typedNight?.let { maxOf(it, taskUnits) } ?: taskUnits).coerceAtMost(target)
}

private fun archiveAxisLabel(axis: PlanAxis) = when (axis) {
    PlanAxis.ADHKAR -> "الأذكار"
    PlanAxis.QURAN -> "القرآن"
    PlanAxis.PRAYER -> "الصلاة"
}

private fun archivePlacementLabel(value: String) = when (value) {
    "MORNING" -> "الصباح"
    "EVENING" -> "المساء"
    "THROUGHOUT_DAY" -> "على مدار اليوم"
    "QURAN" -> "القرآن"
    "PRAYER" -> "الصلاة"
    else -> "فترة مرنة"
}

private fun archiveOriginLabel(value: String) = when (value) {
    "ROUTINE" -> "روتيني"
    "SCHEDULED" -> "غير روتيني"
    "DATE_OVERRIDE" -> "تعديل خاص بالتاريخ"
    else -> "غير محدد"
}

private fun archivePrayerGoalLabel(value: String) = when (value) {
    "NAFL" -> "نافلة"
    "QIYAM" -> "قيام الليل"
    "WITR" -> "الوتر"
    else -> "هدف مخصص"
}

private fun archivePrayerLabel(value: String) = when (value) {
    "FAJR" -> "الفجر"
    "DHUHR" -> "الظهر"
    "ASR" -> "العصر"
    "MAGHRIB" -> "المغرب"
    "ISHA" -> "العشاء"
    else -> value
}
