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
    private data class State(val trash: List<TrashEntry>, val purged: Set<String>)

    @Synchronized
    private fun readState(): State {
        val raw = preferences.getString(KEY_TRASH, null) ?: return State(emptyList(), emptySet())
        return runCatching {
            val root = JSONObject(raw)
            val array = root.optJSONArray("trash") ?: JSONArray()
            val trash = (0 until array.length()).map { index ->
                val item = array.getJSONObject(index)
                TrashEntry(item.getString("dhikrId"), item.getLong("deletedAt"))
            }
            val purgedArray = root.optJSONArray("purged") ?: JSONArray()
            val purged = (0 until purgedArray.length()).map { purgedArray.getString(it) }.toSet()
            State(trash, purged)
        }.getOrElse { error("Dhikr trash is unreadable: ${it.message}") }
    }

    @Synchronized
    override fun loadAll(): List<TrashEntry> = readState().trash.sortedByDescending { it.deletedAtEpochMillis }

    @Synchronized
    override fun hiddenIds(): Set<String> {
        val state = readState()
        return state.trash.map { it.dhikrId }.toSet() + state.purged
    }

    @Synchronized
    override fun moveToTrash(dhikrId: String, deletedAtEpochMillis: Long) {
        require(dhikrId.isNotBlank() && deletedAtEpochMillis > 0)
        val state = readState()
        val trash = (state.trash.filterNot { it.dhikrId == dhikrId } + TrashEntry(dhikrId, deletedAtEpochMillis))
            .sortedByDescending { it.deletedAtEpochMillis }.take(MAX_ENTRIES)
        persist(State(trash, state.purged - dhikrId))
    }

    @Synchronized
    override fun restore(dhikrId: String) {
        val state = readState()
        persist(State(state.trash.filterNot { it.dhikrId == dhikrId }, state.purged - dhikrId))
    }

    @Synchronized
    override fun permanentlyDelete(dhikrId: String) {
        val state = readState()
        persist(State(state.trash.filterNot { it.dhikrId == dhikrId }, state.purged + dhikrId))
    }

    @Synchronized
    override fun pruneExpired(nowEpochMillis: Long): Int {
        val state = readState()
        val retained = state.trash.filter { nowEpochMillis - it.deletedAtEpochMillis < RETENTION_MILLIS }
        val expired = state.trash.filterNot { it in retained }.map { it.dhikrId }.toSet()
        persist(State(retained, state.purged + expired))
        return expired.size
    }

    private fun persist(state: State) {
        val array = JSONArray()
        state.trash.forEach { array.put(JSONObject().put("dhikrId", it.dhikrId).put("deletedAt", it.deletedAtEpochMillis)) }
        val purged = JSONArray()
        state.purged.forEach(purged::put)
        val root = JSONObject().put("trash", array).put("purged", purged).put("version", 2)
        check(preferences.edit().putString(KEY_TRASH, root.toString()).commit()) { "Unable to persist dhikr trash" }
    }

    companion object {
        const val PREFERENCES_NAME = "azkar_dhikr_trash"
        private const val KEY_TRASH = "dhikr_trash_v1"
        const val RETENTION_MILLIS = 30L * 24 * 60 * 60 * 1000
        const val MAX_ENTRIES = 5000
    }
}
