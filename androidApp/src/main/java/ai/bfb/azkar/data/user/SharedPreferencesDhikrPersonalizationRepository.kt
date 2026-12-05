package ai.bfb.azkar.data.user

import android.content.Context
import ai.bfb.azkar.Dhikr

/**
 * Stores user-only edits and ordering. Canonical, sourced content packages remain untouched.
 */
internal class SharedPreferencesDhikrPersonalizationRepository(context: Context) {
    private val prefs = context.getSharedPreferences("azkar_dhikr_personalization", Context.MODE_PRIVATE)

    fun apply(item: Dhikr): Dhikr {
        val key = "edit_${item.id}"
        if (!prefs.contains(key)) return item
        return runCatching {
            val json = org.json.JSONObject(prefs.getString(key, "{}") ?: "{}")
            item.copy(
                title = json.optString("title", item.title),
                text = json.optString("text", item.text),
                virtue = json.optString("virtue", item.virtue),
                source = json.optString("source", item.source)
            )
        }.getOrDefault(item)
    }

    fun save(item: Dhikr) {
        val json = org.json.JSONObject()
            .put("title", item.title).put("text", item.text)
            .put("virtue", item.virtue).put("source", item.source)
        prefs.edit().putString("edit_${item.id}", json.toString()).apply()
    }

    fun ordered(categoryId: String, items: List<Dhikr>): List<Dhikr> {
        val saved = prefs.getString("order_$categoryId", null)
            ?.split("|")?.filter { it.isNotBlank() } ?: return items
        val rank = saved.withIndex().associate { it.value to it.index }
        return items.sortedWith(compareBy<Dhikr>({ rank[it.id] ?: Int.MAX_VALUE }, { items.indexOf(it) }))
    }

    fun saveOrder(categoryId: String, ids: List<String>) {
        prefs.edit().putString("order_$categoryId", ids.joinToString("|")).apply()
    }
}
