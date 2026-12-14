package ai.bfb.azkar.data.dailyplan

import android.content.Context
import android.content.SharedPreferences
import ai.bfb.azkar.domain.dailyplan.LegacyQuranPageProgress
import org.json.JSONArray
import org.json.JSONObject
import java.time.LocalDate

/**
 * Additive date-scoped V2 progress storage for migration staging.
 * It never owns Quran reading progress and never rewrites V1 keys or closure snapshots.
 */
class DailyPlanDateProgressStore(
    context: Context,
    private val preferences: SharedPreferences = context.applicationContext
        .getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE),
    private val closureStore: DailyPlanClosureStore = DailyPlanClosureStore(context.applicationContext)
) {
    fun loadQuranPageProgress(date: LocalDate): List<LegacyQuranPageProgress> {
        DailyPlanMutationLock.withLock {
        val raw = preferences.getString(date.toString(), null) ?: return emptyList()
        return try {
            val root = JSONObject(raw)
            require(root.getInt("schemaVersion") == SCHEMA_VERSION) {
                "Unsupported daily-plan date progress schema"
            }
            val array = root.getJSONArray("quranPageProgress")
            val values = (0 until array.length()).map { index ->
                val item = array.getJSONObject(index)
                val visited = item.getJSONArray("visitedPages")
                LegacyQuranPageProgress(
                    taskId = item.getString("taskId"),
                    firstPage = item.getInt("firstPage"),
                    lastPage = item.getInt("lastPage"),
                    visitedPages = (0 until visited.length()).map { visited.getInt(it) }.toSet()
                )
            }
            require(values.map { it.taskId }.distinct().size == values.size) {
                "Duplicate Quran task IDs in date progress"
            }
            values
        } catch (failure: Exception) {
            throw IllegalStateException(
                "تعذر قراءة تقدم الخطة القرآني لتاريخ $date؛ لم نستبدل البيانات الأصلية.",
                failure
            )
        }
    
        }
    }

    /** Explicit staging write; refuses closed dates and preserves all other dates. */
    fun saveQuranPageProgress(date: LocalDate, values: List<LegacyQuranPageProgress>) {
        DailyPlanMutationLock.withLock {
        require(values.map { it.taskId }.distinct().size == values.size) {
            "Duplicate Quran task IDs in date progress"
        }
        closureStore.withOpenDate(date) {
            // Parse existing value first so malformed/newer data cannot be overwritten.
            loadQuranPageProgress(date)
            val array = JSONArray().apply {
                values.sortedBy { it.taskId }.forEach { progress ->
                    put(JSONObject()
                        .put("taskId", progress.taskId)
                        .put("firstPage", progress.firstPage)
                        .put("lastPage", progress.lastPage)
                        .put("visitedPages", JSONArray().apply {
                            progress.visitedPages.sorted().forEach { put(it) }
                        }))
                }
            }
            val encoded = JSONObject()
                .put("schemaVersion", SCHEMA_VERSION)
                .put("date", date.toString())
                .put("quranPageProgress", array)
                .toString()
            check(preferences.edit().putString(date.toString(), encoded).commit()) {
                "تعذر حفظ تقدم الخطة القرآني لتاريخ $date"
            }
        }
    
        }
    }

    fun rawDate(date: LocalDate): String? = DailyPlanMutationLock.withLock { preferences.getString(date.toString(), null) }

    private companion object {
        const val PREFERENCES_NAME = "azkar_daily_plan_date_progress_v1"
        const val SCHEMA_VERSION = 1
    }
}
