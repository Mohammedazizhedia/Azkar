package ai.bfb.azkar.data.quran

import android.content.Context
import ai.bfb.azkar.domain.quran.QuranAyahReflection
import org.json.JSONArray
import org.json.JSONObject

/** Durable, device-local store for personal reflections; Quran source text is never copied or modified. */
class SharedPreferencesQuranAyahReflectionRepository(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE)

    @Synchronized
    fun all(): List<QuranAyahReflection> = decode(prefs.getString(KEY_REFLECTIONS, "[]"))

    @Synchronized
    fun forAyah(surahNumber: Int, ayahNumber: Int): List<QuranAyahReflection> {
        require(surahNumber in 1..114 && ayahNumber > 0)
        return all().filter { it.surahNumber == surahNumber && it.ayahNumber == ayahNumber }
            .sortedByDescending(QuranAyahReflection::updatedAtEpochMillis)
    }

    @Synchronized
    fun save(reflection: QuranAyahReflection) {
        val current = all().toMutableList()
        val index = current.indexOfFirst { it.id == reflection.id }
        if (index >= 0) current[index] = reflection else current.add(reflection)
        persist(current)
    }

    @Synchronized
    fun delete(id: String) {
        persist(all().filterNot { it.id == id })
    }

    private fun persist(items: List<QuranAyahReflection>) {
        val array = JSONArray()
        items.sortedByDescending(QuranAyahReflection::updatedAtEpochMillis).forEach { item ->
            array.put(JSONObject().apply {
                put("id", item.id)
                put("surahNumber", item.surahNumber)
                put("ayahNumber", item.ayahNumber)
                put("text", item.text)
                put("createdAtEpochMillis", item.createdAtEpochMillis)
                put("updatedAtEpochMillis", item.updatedAtEpochMillis)
            })
        }
        check(prefs.edit().putString(KEY_REFLECTIONS, array.toString()).commit()) {
            "تعذر حفظ الخواطر القرآنية على الجهاز"
        }
    }

    private fun decode(raw: String?): List<QuranAyahReflection> {
        val array = runCatching { JSONArray(raw ?: "[]") }.getOrNull() ?: return emptyList()
        return buildList {
            for (index in 0 until array.length()) {
                val item = array.optJSONObject(index) ?: continue
                runCatching {
                    QuranAyahReflection(
                        id = item.getString("id"),
                        surahNumber = item.getInt("surahNumber"),
                        ayahNumber = item.getInt("ayahNumber"),
                        text = item.getString("text"),
                        createdAtEpochMillis = item.getLong("createdAtEpochMillis"),
                        updatedAtEpochMillis = item.optLong("updatedAtEpochMillis", item.getLong("createdAtEpochMillis"))
                    )
                }.getOrNull()?.let(::add)
            }
        }.distinctBy(QuranAyahReflection::id)
    }

    private companion object {
        const val PREFERENCES = "azkar_quran_reflections"
        const val KEY_REFLECTIONS = "reflections_v1"
    }
}
