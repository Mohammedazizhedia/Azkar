package ai.bfb.azkar.data.user

import android.content.Context
import android.content.SharedPreferences
import ai.bfb.azkar.domain.content.DhikrCountOrigin
import ai.bfb.azkar.domain.content.IjtihadiCountRule
import ai.bfb.azkar.domain.content.IjtihadiCountRuleEngine
import ai.bfb.azkar.domain.content.ResolvedDhikrCount
import org.json.JSONArray
import org.json.JSONObject

/**
 * Persists user-authored ijtihadi rules and independent placement-level overrides.
 *
 * Corrupt payloads fail closed: reads throw and read-modify-write operations do not
 * replace the unreadable raw value with an empty collection.
 */
internal class SharedPreferencesIjtihadiCountRulesRepository(
    context: Context,
    private val prefs: SharedPreferences = context.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE)
) {
    fun loadRules(): List<IjtihadiCountRule> = synchronized(storageLock) {
        decodeRules(prefs.getString(KEY_RULES, null)).also(IjtihadiCountRuleEngine::validate)
    }

    fun saveRules(rules: List<IjtihadiCountRule>) = synchronized(storageLock) {
        val existing = decodeRules(prefs.getString(KEY_RULES, null))
        IjtihadiCountRuleEngine.validate(existing)
        IjtihadiCountRuleEngine.validate(rules)
        check(prefs.edit().putString(KEY_RULES, encodeRules(rules)).commit()) {
            "Failed to persist ijtihadi count rules."
        }
    }

    fun loadPlacementOverrides(): Map<String, Int> = synchronized(storageLock) {
        decodeOverrides(prefs.getString(KEY_PLACEMENT_OVERRIDES, null))
    }

    fun savePlacementOverride(placementId: String, count: Int?) = synchronized(storageLock) {
        require(placementId.isNotBlank())
        require(count == null || count > 0)
        val overrides = decodeOverrides(prefs.getString(KEY_PLACEMENT_OVERRIDES, null)).toMutableMap()
        if (count == null) overrides.remove(placementId) else overrides[placementId] = count
        check(prefs.edit().putString(KEY_PLACEMENT_OVERRIDES, encodeOverrides(overrides)).commit()) {
            "Failed to persist placement count override."
        }
    }

    /**
     * A copied placement starts with the source placement's current effective count,
     * then owns that value independently of future source edits or rule changes.
     */
    fun initializeCopiedPlacementOverride(destinationPlacementId: String, sourceActiveCount: Int) =
        synchronized(storageLock) {
            require(destinationPlacementId.isNotBlank())
            require(sourceActiveCount > 0)
            val overrides = decodeOverrides(prefs.getString(KEY_PLACEMENT_OVERRIDES, null)).toMutableMap()
            require(destinationPlacementId !in overrides) {
                "Destination placement already has an explicit count override."
            }
            overrides[destinationPlacementId] = sourceActiveCount
            check(prefs.edit().putString(KEY_PLACEMENT_OVERRIDES, encodeOverrides(overrides)).commit()) {
                "Failed to initialize copied placement count."
            }
        }

    fun resolve(
        sourceCount: Int?,
        placementGroupIds: Set<String>,
        placementId: String?,
        sourceFileIjtihadiCount: Int? = null,
        placementGroupDepths: Map<String, Int> = emptyMap()
    ): ResolvedDhikrCount = synchronized(storageLock) {
        val overrides = decodeOverrides(prefs.getString(KEY_PLACEMENT_OVERRIDES, null))
        val rules = decodeRules(prefs.getString(KEY_RULES, null)).also(IjtihadiCountRuleEngine::validate)
        val override = placementId?.let { overrides[it] }
        IjtihadiCountRuleEngine.resolve(
            sourceCount = sourceCount,
            groupId = null,
            rules = rules,
            placementOverride = override,
            sourceFileIjtihadiCount = sourceFileIjtihadiCount,
            placementGroupIds = placementGroupIds,
            placementGroupDepths = placementGroupDepths
        )
    }

    private fun decodeRules(raw: String?): List<IjtihadiCountRule> {
        if (raw.isNullOrBlank()) return emptyList()
        return runCatching {
            val array = JSONArray(raw)
            buildList {
                for (index in 0 until array.length()) {
                    val item = array.getJSONObject(index)
                    val groups = item.optJSONArray("groupIds") ?: JSONArray()
                    add(
                        IjtihadiCountRule(
                            id = item.getString("id"),
                            sourceCount = item.getInt("sourceCount"),
                            ijtihadiCount = item.getInt("ijtihadiCount"),
                            groupIds = buildSet {
                                for (groupIndex in 0 until groups.length()) add(groups.getString(groupIndex))
                            },
                            enabled = item.optBoolean("enabled", true)
                        )
                    )
                }
            }
        }.getOrElse { throw IllegalStateException("Stored ijtihadi rules are malformed; raw data was preserved.", it) }
    }

    private fun decodeOverrides(raw: String?): Map<String, Int> {
        if (raw.isNullOrBlank()) return emptyMap()
        return runCatching {
            val json = JSONObject(raw)
            buildMap {
                val keys = json.keys()
                while (keys.hasNext()) {
                    val key = keys.next()
                    require(key.isNotBlank())
                    val value = json.getInt(key)
                    require(value > 0)
                    put(key, value)
                }
            }
        }.getOrElse {
            throw IllegalStateException("Stored placement count overrides are malformed; raw data was preserved.", it)
        }
    }

    private fun encodeRules(rules: List<IjtihadiCountRule>): String =
        JSONArray().apply {
            rules.forEach { rule ->
                put(
                    JSONObject()
                        .put("id", rule.id)
                        .put("sourceCount", rule.sourceCount)
                        .put("ijtihadiCount", rule.ijtihadiCount)
                        .put("groupIds", JSONArray(rule.groupIds.sorted()))
                        .put("enabled", rule.enabled)
                )
            }
        }.toString()

    private fun encodeOverrides(overrides: Map<String, Int>): String =
        JSONObject().apply {
            overrides.toSortedMap().forEach { (placementId, count) -> put(placementId, count) }
        }.toString()

    companion object {
        const val PREFERENCES_NAME = "azkar_ijtihadi_count_rules"
        private const val KEY_RULES = "rules_v1"
        private const val KEY_PLACEMENT_OVERRIDES = "placement_overrides_v1"
        private val storageLock = Any()
    }
}
