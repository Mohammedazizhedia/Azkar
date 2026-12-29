package ai.bfb.azkar.domain.groups

import org.json.JSONArray
import org.json.JSONObject

/** Schema v5 stores only flat user groups and V13/library references. */
object UserDhikrGroupJsonCodec {
    const val CURRENT_SCHEMA_VERSION = 5

    fun encode(tree: UserDhikrGroupTree): String {
        val groups = JSONArray()
        UserDhikrGroupTreeValidator.ordered(tree.groups).forEach { group ->
            groups.put(JSONObject()
                .put("id", group.id)
                .put("name", group.name)
                .put("dhikrIds", JSONArray(group.dhikrIds))
                .put("createdAt", group.createdAtEpochMillis)
                .put("updatedAt", group.updatedAtEpochMillis)
                .put("position", group.position)
                .put("description", group.description)
                .put("colorHex", group.colorHex)
                .put("directDhikrIds", JSONArray(group.directDhikrIds))
                .put("sourceSelections", JSONArray().apply {
                    group.sourceSelections.forEach { selection ->
                        put(JSONObject()
                            .put("groupId", selection.groupId)
                            .put("subgroupId", selection.subgroupId ?: JSONObject.NULL))
                    }
                }))
        }
        return JSONObject().put("schemaVersion", CURRENT_SCHEMA_VERSION).put("groups", groups).toString()
    }

    fun decode(json: String): UserDhikrGroupTree {
        val root = JSONObject(json)
        require(root.keys().asSequence().toSet() == setOf("schemaVersion", "groups")) {
            "User group data contains unsupported or missing root fields"
        }
        val version = root.getInt("schemaVersion")
        require(version in 2..CURRENT_SCHEMA_VERSION) { "Unsupported user group schema version" }
        val array = root.get("groups") as? JSONArray ?: throw IllegalArgumentException("groups must be an array")
        if (version == CURRENT_SCHEMA_VERSION) return decodeV5(array)
        return migrateLegacyTree(array, version)
    }

    /** Converts the former V1 array storage directly; no legacy model/repository remains. */
    fun decodeLegacyV1(json: String): UserDhikrGroupTree {
        val array = JSONArray(json)
        val raw = JSONArray()
        for (i in 0 until array.length()) {
            val item = array.getJSONObject(i)
            raw.put(JSONObject()
                .put("id", item.getString("id"))
                .put("name", item.getString("name"))
                .put("dhikrIds", item.getJSONArray("dhikrIds"))
                .put("createdAt", item.getLong("createdAt"))
                .put("updatedAt", item.getLong("updatedAt"))
                .put("parentId", JSONObject.NULL)
                .put("position", i)
                .put("description", item.optString("description", ""))
                .put("colorHex", item.optString("colorHex", "#2F8F78"))
                .put("includedGroupIds", JSONArray()))
        }
        return migrateLegacyTree(raw, 3)
    }

    private fun decodeV5(array: JSONArray): UserDhikrGroupTree {
        val groups = buildList<UserDhikrGroup> {
            for (i in 0 until array.length()) {
                val item = array.getJSONObject(i)
                require(item.keys().asSequence().toSet() == V5_FIELDS) {
                    "$.groups[$i] contains unsupported or missing fields"
                }
                add(UserDhikrGroup(
                    id = item.getString("id"),
                    name = item.getString("name"),
                    dhikrIds = stringArray(item.getJSONArray("dhikrIds"), "$.groups[$i].dhikrIds"),
                    createdAtEpochMillis = item.getLong("createdAt"),
                    updatedAtEpochMillis = item.getLong("updatedAt"),
                    position = item.getInt("position"),
                    description = item.getString("description"),
                    colorHex = item.getString("colorHex"),
                    directDhikrIds = stringArray(item.getJSONArray("directDhikrIds"), "$.groups[$i].directDhikrIds"),
                    sourceSelections = readSourceSelections(item.getJSONArray("sourceSelections"), "$.groups[$i].sourceSelections")
                ))
            }
        }
        // Older saves could contain duplicate display positions after repeated
        // reorders. Preserve every group and its stored order, but normalize the
        // positions on read so the management screen remains usable.
        val ordered = groups.sortedWith(compareBy<UserDhikrGroup> { it.position }.thenBy { groups.indexOf(it) })
            .mapIndexed { index, group -> group.copy(position = index) }
        return UserDhikrGroupTree(ordered)
    }

    private data class LegacyGroup(
        val id: String,
        val name: String,
        val ownIds: List<String>,
        val createdAt: Long,
        val updatedAt: Long,
        val parentId: String?,
        val position: Int,
        val description: String,
        val colorHex: String,
        val includedIds: List<String>,
        val directIds: List<String>,
        val sources: List<UserDhikrSourceSelection>
    )

    private fun migrateLegacyTree(array: JSONArray, version: Int): UserDhikrGroupTree {
        val raw = buildList<LegacyGroup> {
            for (i in 0 until array.length()) {
                val item = array.getJSONObject(i)
                val parentValue = item.opt("parentId")
                val parent = if (parentValue == null || parentValue == JSONObject.NULL) null else parentValue as? String
                    ?: throw IllegalArgumentException("$.groups[$i].parentId must be a string or null")
                val own = stringArray(item.getJSONArray("dhikrIds"), "$.groups[$i].dhikrIds")
                val direct = if (version >= 4 && item.has("directDhikrIds")) {
                    stringArray(item.getJSONArray("directDhikrIds"), "$.groups[$i].directDhikrIds")
                } else own
                val included = if (version >= 3 && item.has("includedGroupIds")) {
                    stringArray(item.getJSONArray("includedGroupIds"), "$.groups[$i].includedGroupIds")
                } else emptyList()
                val sources = if (version >= 4 && item.has("sourceSelections")) {
                    readSourceSelections(item.getJSONArray("sourceSelections"), "$.groups[$i].sourceSelections")
                } else emptyList()
                add(LegacyGroup(
                    id = item.getString("id"), name = item.getString("name"), ownIds = own,
                    createdAt = item.getLong("createdAt"), updatedAt = item.getLong("updatedAt"),
                    parentId = parent, position = item.optInt("position", i),
                    description = item.optString("description", ""),
                    colorHex = item.optString("colorHex", "#2F8F78"),
                    includedIds = included, directIds = direct, sources = sources
                ))
            }
        }
        require(raw.map { it.id }.distinct().size == raw.size) { "Legacy user group IDs must be unique" }
        val byId = raw.associateBy { it.id }
        val flattened = raw.mapIndexed { index, group ->
            val resolved = linkedSetOf<String>()
            val visiting = mutableSetOf<String>()
            val visited = mutableSetOf<String>()
            fun visit(id: String) {
                if (id in visited) return
                require(visiting.add(id)) { "Legacy group cycle detected at $id" }
                val current = byId[id] ?: throw IllegalArgumentException("Legacy group reference missing: $id")
                resolved.addAll(current.ownIds)
                resolved.addAll(current.directIds)
                raw.filter { it.parentId == id }.sortedBy { it.position }.forEach { visit(it.id) }
                current.includedIds.forEach(::visit)
                visiting.remove(id)
                visited.add(id)
            }
            visit(group.id)
            val nestedIds = resolved.toList()
            val direct = (group.directIds + nestedIds.filter { it !in group.ownIds }).distinct()
            UserDhikrGroup(
                id = group.id, name = group.name, dhikrIds = nestedIds,
                createdAtEpochMillis = group.createdAt, updatedAtEpochMillis = group.updatedAt,
                position = index, description = group.description, colorHex = group.colorHex,
                directDhikrIds = direct, sourceSelections = group.sources
            )
        }
        return UserDhikrGroupTree(flattened)
    }

    private fun stringArray(array: JSONArray, path: String): List<String> =
        buildList { for (i in 0 until array.length()) add(array.get(i) as? String
            ?: throw IllegalArgumentException("$path[$i] must be a string")) }

    private fun readSourceSelections(array: JSONArray, path: String): List<UserDhikrSourceSelection> =
        buildList {
            for (i in 0 until array.length()) {
                val item = array.getJSONObject(i)
                require(item.keys().asSequence().toSet() == setOf("groupId", "subgroupId")) {
                    "$path[$i] contains unsupported or missing fields"
                }
                val subgroup = item.get("subgroupId")
                require(subgroup == JSONObject.NULL || subgroup is String) {
                    "$path[$i].subgroupId must be a string or null"
                }
                add(UserDhikrSourceSelection(item.getString("groupId"),
                    if (subgroup == JSONObject.NULL) null else subgroup as String))
            }
        }

    private val V5_FIELDS = setOf(
        "id", "name", "dhikrIds", "createdAt", "updatedAt", "position",
        "description", "colorHex", "directDhikrIds", "sourceSelections"
    )
}
