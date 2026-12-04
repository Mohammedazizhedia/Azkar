package ai.bfb.azkar.data.trash

import android.content.Context
import android.content.SharedPreferences
import ai.bfb.azkar.domain.trash.DhikrTrashRepository
import ai.bfb.azkar.domain.trash.TrashEntry
import org.json.JSONArray
import org.json.JSONObject

class SharedPreferencesDhikrTrashRepository(
    context: Context,
    private val preferences: SharedPreferences = context.applicationContext
        .getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE)
) : DhikrTrashRepository {
    @Synchronized
    override fun loadAll(): List<TrashEntry> {
        val raw = preferences.getString(KEY_TRASH, null) ?: return emptyList()
        return runCatching {
            val array = JSONArray(raw)
            (0 until array.length()).map { index ->
                val item = array.getJSONObject(index)
                TrashEntry(item.getString("dhikrId"), item.getLong("deletedAt"))
            }.sortedByDescending { it.deletedAtEpochMillis }
        }.getOrElse { error("Dhikr trash is unreadable: ${it.message}") }
    }

    @Synchronized
    override fun moveToTrash(dhikrId: String, deletedAtEpochMillis: Long) {
        require(dhikrId.isNotBlank() && deletedAtEpochMillis > 0)
        persist((loadAll().filterNot { it.dhikrId == dhikrId } + TrashEntry(dhikrId, deletedAtEpochMillis))
            .takeLast(MAX_ENTRIES))
    }

    @Synchronized
    override fun restore(dhikrId: String) = persist(loadAll().filterNot { it.dhikrId == dhikrId })

    @Synchronized
    override fun permanentlyDelete(dhikrId: String) = persist(loadAll().filterNot { it.dhikrId == dhikrId })

    @Synchronized
    override fun pruneExpired(nowEpochMillis: Long): Int {
        val before = loadAll()
        val retained = before.filter { nowEpochMillis - it.deletedAtEpochMillis < RETENTION_MILLIS }
        persist(retained)
        return before.size - retained.size
    }

    private fun persist(entries: List<TrashEntry>) {
        val array = JSONArray()
        entries.forEach { array.put(JSONObject().put("dhikrId", it.dhikrId).put("deletedAt", it.deletedAtEpochMillis)) }
        check(preferences.edit().putString(KEY_TRASH, array.toString()).commit()) { "Unable to persist dhikr trash" }
    }

    companion object {
        const val PREFERENCES_NAME = "azkar_dhikr_trash"
        private const val KEY_TRASH = "dhikr_trash_v1"
        const val RETENTION_MILLIS = 30L * 24 * 60 * 60 * 1000
        const val MAX_ENTRIES = 5000
    }
}
