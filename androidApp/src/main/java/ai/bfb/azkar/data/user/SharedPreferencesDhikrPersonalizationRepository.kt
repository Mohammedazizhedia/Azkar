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
                source = json.optString("source", item.source),
                timingNoteAr = json.optString("timingNoteAr", item.timingNoteAr.orEmpty()).takeIf { it.isNotBlank() }
            )
        }.getOrDefault(item)
    }

    fun save(item: Dhikr) {
        val json = org.json.JSONObject()
            .put("title", item.title).put("text", item.text)
            .put("virtue", item.virtue).put("source", item.source)
            .put("timingNoteAr", item.timingNoteAr.orEmpty())
        prefs.edit().putString("edit_${item.id}", json.toString()).apply()
    }

    fun ordered(categoryId: String, items: List<Dhikr>): List<Dhikr> {
        val saved = readOrder(categoryId) ?: legacyParentOrder(categoryId) ?: return items
        val rank = saved.withIndex().associate { it.value to it.index }
        // Keep the sort stable in O(n log n); calling items.indexOf from the comparator
        // made large adhkar groups degrade toward O(n²) during recomposition.
        return items.withIndex()
            .sortedWith(compareBy<IndexedValue<Dhikr>>({ rank[it.value.id] ?: Int.MAX_VALUE }, { it.index }))
            .map { it.value }
    }

    fun saveOrder(categoryId: String, ids: List<String>) {
        val existing = readOrder(categoryId) ?: legacyParentOrder(categoryId).orEmpty()
        val merged = mergeDhikrPlacementOrder(existing, ids)
        prefs.edit().putString("order_$categoryId", merged.joinToString("|")).apply()
    }

    private fun readOrder(categoryId: String): List<String>? =
        prefs.getString("order_$categoryId", null)?.split("|")?.filter { it.isNotBlank() }

    /** Subgroup scopes inherit the old category order once, then keep an independent order. */
    private fun legacyParentOrder(categoryId: String): List<String>? {
        val marker = "::subgroup::"
        if (!categoryId.contains(marker)) return null
        return readOrder(categoryId.substringBefore(marker))
    }
}

/**
 * Replace only the positions occupied by the reordered subset. Items outside that subset
 * (including hidden placements) retain their previous slots and relative order.
 */
internal fun mergeDhikrPlacementOrder(existingOrder: List<String>, reorderedIds: List<String>): List<String> {
    val existing = existingOrder.filter { it.isNotBlank() }.distinct()
    val reordered = reorderedIds.filter { it.isNotBlank() }.distinct()
    if (existing.isEmpty()) return reordered
    val moving = reordered.toSet()
    val iterator = reordered.iterator()
    val merged = existing.map { id -> if (id in moving && iterator.hasNext()) iterator.next() else id }.toMutableList()
    while (iterator.hasNext()) merged.add(iterator.next())
    return merged
}
