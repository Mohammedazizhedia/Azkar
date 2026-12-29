package ai.bfb.azkar.data.quran

import android.content.Context
import ai.bfb.azkar.domain.quran.QuranBookmark
import org.json.JSONArray
import org.json.JSONObject

/**
 * Small private-device store for reading bookmarks and recent searches.
 * Quran content itself remains in the verified offline package repository.
 */
class QuranReaderLibraryStore(context: Context, preferencesName: String = PREFERENCES) {
    private val prefs = context.applicationContext.getSharedPreferences(preferencesName, Context.MODE_PRIVATE)

    @Synchronized
    fun bookmarks(): List<QuranBookmark> {
        val array = runCatching { JSONArray(prefs.getString(KEY_BOOKMARKS, "[]")) }.getOrNull()
            ?: return emptyList()
        return buildList {
            for (index in 0 until array.length()) {
                val item = array.optJSONObject(index) ?: continue
                runCatching {
                    QuranBookmark(
                        surahNumber = item.getInt("surahNumber"),
                        ayahNumber = item.getInt("ayahNumber"),
                        pageNumber = item.getInt("pageNumber"),
                        label = item.optString("label", ""),
                        createdAtEpochMillis = item.optLong("createdAtEpochMillis", 0L)
                    )
                }.getOrNull()?.let(::add)
            }
        }.distinctBy(QuranBookmark::key).sortedByDescending(QuranBookmark::createdAtEpochMillis)
    }

    /** Returns true when saved, false when an existing bookmark was removed. */
    @Synchronized
    fun toggleBookmark(bookmark: QuranBookmark): Boolean {
        val current = bookmarks().toMutableList()
        val existing = current.indexOfFirst { it.key == bookmark.key }
        val saved = existing < 0
        if (saved) current.add(bookmark) else current.removeAt(existing)
        val array = JSONArray()
        current.forEach { item ->
            array.put(JSONObject().apply {
                put("surahNumber", item.surahNumber)
                put("ayahNumber", item.ayahNumber)
                put("pageNumber", item.pageNumber)
                put("label", item.label)
                put("createdAtEpochMillis", item.createdAtEpochMillis)
            })
        }
        prefs.edit().putString(KEY_BOOKMARKS, array.toString()).apply()
        return saved
    }

    @Synchronized
    fun removeBookmark(surahNumber: Int, ayahNumber: Int) {
        val key = "$surahNumber:$ayahNumber"
        val array = JSONArray()
        bookmarks().filterNot { it.key == key }.forEach { item ->
            array.put(JSONObject().apply {
                put("surahNumber", item.surahNumber)
                put("ayahNumber", item.ayahNumber)
                put("pageNumber", item.pageNumber)
                put("label", item.label)
                put("createdAtEpochMillis", item.createdAtEpochMillis)
            })
        }
        prefs.edit().putString(KEY_BOOKMARKS, array.toString()).apply()
    }

    @Synchronized
    fun recordSearch(query: String) {
        val normalized = query.trim().replace(Regex("\\s+"), " ")
        if (normalized.isBlank()) return
        val history = (listOf(normalized) + searchHistory().filterNot { it.equals(normalized, true) })
            .take(MAX_SEARCH_HISTORY)
        prefs.edit().putString(KEY_SEARCH_HISTORY, JSONArray(history).toString()).apply()
    }

    fun searchHistory(): List<String> {
        val array = runCatching { JSONArray(prefs.getString(KEY_SEARCH_HISTORY, "[]")) }.getOrNull()
            ?: return emptyList()
        return buildList {
            for (index in 0 until array.length()) {
                array.optString(index).takeIf(String::isNotBlank)?.let(::add)
            }
        }.distinct().take(MAX_SEARCH_HISTORY)
    }

    fun clearSearchHistory() {
        prefs.edit().remove(KEY_SEARCH_HISTORY).apply()
    }

    private companion object {
        const val PREFERENCES = "azkar_quran_library"
        const val KEY_BOOKMARKS = "bookmarks"
        const val KEY_SEARCH_HISTORY = "search_history"
        const val MAX_SEARCH_HISTORY = 20
    }
}
