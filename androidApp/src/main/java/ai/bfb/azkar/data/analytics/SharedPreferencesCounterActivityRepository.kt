package ai.bfb.azkar.data.analytics

import android.content.Context
import android.content.SharedPreferences
import ai.bfb.azkar.domain.analytics.CounterActivityEvent
import org.json.JSONArray
import org.json.JSONObject

interface CounterActivityRepository {
    fun loadAll(): List<CounterActivityEvent>
    fun record(event: CounterActivityEvent)
    fun prune(beforeEpochMillis: Long)
}

class SharedPreferencesCounterActivityRepository(
    context: Context,
    private val preferences: SharedPreferences = context.applicationContext
        .getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE)
) : CounterActivityRepository {
    @Synchronized
    override fun loadAll(): List<CounterActivityEvent> {
        val raw = preferences.getString(KEY_EVENTS, null) ?: return emptyList()
        return runCatching {
            val array = JSONArray(raw)
            (0 until array.length()).map { index ->
                val item = array.getJSONObject(index)
                CounterActivityEvent(
                    id = item.getString("id"),
                    dhikrId = item.getString("dhikrId"),
                    delta = item.getInt("delta"),
                    resultingCount = item.getInt("resultingCount"),
                    target = item.getInt("target"),
                    occurredAtEpochMillis = item.getLong("occurredAt")
                )
            }
        }.getOrElse { error("Counter activity history is unreadable: ${it.message}") }
    }

    @Synchronized
    override fun record(event: CounterActivityEvent) {
        val events = (loadAll() + event).takeLast(MAX_EVENTS)
        persist(events)
    }

    @Synchronized
    override fun prune(beforeEpochMillis: Long) {
        persist(loadAll().filter { it.occurredAtEpochMillis >= beforeEpochMillis })
    }

    private fun persist(events: List<CounterActivityEvent>) {
        val array = JSONArray()
        events.forEach { event ->
            array.put(JSONObject()
                .put("id", event.id)
                .put("dhikrId", event.dhikrId)
                .put("delta", event.delta)
                .put("resultingCount", event.resultingCount)
                .put("target", event.target)
                .put("occurredAt", event.occurredAtEpochMillis))
        }
        check(preferences.edit().putString(KEY_EVENTS, array.toString()).commit()) {
            "Unable to persist counter activity history"
        }
    }

    companion object {
        const val PREFERENCES_NAME = "azkar_counter_activity"
        private const val KEY_EVENTS = "counter_events_v1"
        const val MAX_EVENTS = 20_000
    }
}
