package ai.bfb.azkar.domain.groups

import org.json.JSONArray
import org.json.JSONObject

/** Strict, versioned JSON codec for the new user-owned group tree. */
object UserDhikrGroupJsonCodec {
    const val CURRENT_SCHEMA_VERSION = 4

    fun encode(tree: UserDhikrGroupTree): String {
        val groups = JSONArray()
        UserDhikrGroupTreeValidator.ordered(tree.groups).forEach { group ->
            groups.put(
                JSONObject()
                    .put("id", group.id)
                    .put("name", group.name)
                    .put("dhikrIds", JSONArray(group.dhikrIds))
                    .put("createdAt", group.createdAtEpochMillis)
                    .put("updatedAt", group.updatedAtEpochMillis)
                    .put("parentId", group.parentId ?: JSONObject.NULL)
                    .put("position", group.position)
                    .put("description", group.description)
                    .put("colorHex", group.colorHex)
                    .put("includedGroupIds", JSONArray(group.includedGroupIds))
                    .put("directDhikrIds", JSONArray(group.directDhikrIds))
                    .put("sourceSelections", JSONArray().apply {
                        group.sourceSelections.forEach { selection ->
                            put(
                                if (selection.subgroupId == null) {
                                    JSONObject()
                                        .put("type", "group")
                                        .put("group_id", selection.groupId)
                                } else {
                                    JSONObject()
                                        .put("type", "subgroup")
                                        .put("group_id", selection.groupId)
                                        .put("subgroup_id", selection.subgroupId)
                                }
                            )
                        }
                    })
            )
        }
        return JSONObject()
            .put("schemaVersion", CURRENT_SCHEMA_VERSION)
            .put("groups", groups)
            .toString()
    }

    fun decode(json: String): UserDhikrGroupTree {
        val root = JSONObject(json)
        require(root.keys().asSequence().toSet() == setOf("schemaVersion", "groups")) {
            "User group tree contains unsupported or missing root fields"
        }
        val schemaVersion = root.getInt("schemaVersion")
        require(schemaVersion in 2..CURRENT_SCHEMA_VERSION) {
            "Unsupported user group tree schema version"
        }
        val array = root.get("groups") as? JSONArray
            ?: throw IllegalArgumentException("groups must be an array")
        val groups = buildList<UserDhikrGroup> {
            for (index in 0 until array.length()) {
                val path = "$.groups[$index]"
                val item = array.getJSONObject(index)
                val expectedFields = when {
                    schemaVersion >= 4 -> GROUP_FIELDS_V4
                    schemaVersion >= 3 -> GROUP_FIELDS_V3
                    else -> GROUP_FIELDS_V2
                }
                require(item.keys().asSequence().toSet() == expectedFields) {
                    "$path contains unsupported or missing fields"
                }
                val includedIds: List<String> = if (schemaVersion >= 3) {
                    val included = item.get("includedGroupIds") as? JSONArray
                        ?: throw IllegalArgumentException("$path.includedGroupIds must be an array")
                    buildList<String> {
                        for (memberIndex in 0 until included.length()) {
                            add(included.get(memberIndex) as? String
                                ?: throw IllegalArgumentException("$path.includedGroupIds[$memberIndex] must be a string"))
                        }
                    }
                } else emptyList()
                val directDhikrIds: List<String>? = if (schemaVersion >= 4) {
                    val direct = item.get("directDhikrIds") as? JSONArray
                        ?: throw IllegalArgumentException("$path.directDhikrIds must be an array")
                    buildList<String> {
                        for (memberIndex in 0 until direct.length()) {
                            add(direct.get(memberIndex) as? String
                                ?: throw IllegalArgumentException("$path.directDhikrIds[$memberIndex] must be a string"))
                        }
                    }
                } else null
                val sourceSelections: List<UserDhikrSourceSelection> = if (schemaVersion >= 4) {
                    val source = item.get("sourceSelections") as? JSONArray
                        ?: throw IllegalArgumentException("$path.sourceSelections must be an array")
                    buildList<UserDhikrSourceSelection> {
                        for (selectionIndex in 0 until source.length()) {
                            val selectionPath = "$path.sourceSelections[$selectionIndex]"
                            val selection = source.getJSONObject(selectionIndex)
                            val type = selection.optString("type")
                            when (type) {
                                "group" -> {
                                    require(selection.keys().asSequence().toSet() == setOf("type", "group_id")) {
                                        "$selectionPath group source has unsupported or missing fields"
                                    }
                                    add(UserDhikrSourceSelection(groupId = selection.getString("group_id")))
                                }
                                "subgroup" -> {
                                    require(selection.keys().asSequence().toSet() == setOf("type", "group_id", "subgroup_id")) {
                                        "$selectionPath subgroup source has unsupported or missing fields"
                                    }
                                    add(UserDhikrSourceSelection(
                                        groupId = selection.getString("group_id"),
                                        subgroupId = selection.getString("subgroup_id")
                                    ))
                                }
                                else -> throw IllegalArgumentException("$selectionPath.type must be group or subgroup")
                            }
                        }
                    }
                } else emptyList()
                val ids = item.get("dhikrIds") as? JSONArray
                    ?: throw IllegalArgumentException("$path.dhikrIds must be an array")
                val dhikrIds = buildList<String> {
                    for (memberIndex in 0 until ids.length()) {
                        add(ids.get(memberIndex) as? String
                            ?: throw IllegalArgumentException("$path.dhikrIds[$memberIndex] must be a string"))
                    }
                }
                val parent = item.get("parentId")
                require(parent == JSONObject.NULL || parent is String) {
                    "$path.parentId must be a string or null"
                }
                val positionValue = item.get("position")
                require(positionValue is Int) { "$path.position must be an integer" }
                val createdValue = item.get("createdAt")
                val updatedValue = item.get("updatedAt")
                require(createdValue is Number && createdValue.toDouble() == createdValue.toLong().toDouble()) {
                    "$path.createdAt must be an integer"
                }
                require(updatedValue is Number && updatedValue.toDouble() == updatedValue.toLong().toDouble()) {
                    "$path.updatedAt must be an integer"
                }
                add(
                    UserDhikrGroup(
                        id = item.get("id") as? String
                            ?: throw IllegalArgumentException("$path.id must be a string"),
                        name = item.get("name") as? String
                            ?: throw IllegalArgumentException("$path.name must be a string"),
                        dhikrIds = dhikrIds,
                        createdAtEpochMillis = createdValue.toLong(),
                        updatedAtEpochMillis = updatedValue.toLong(),
                        parentId = if (parent == JSONObject.NULL) null else parent as String,
                        position = positionValue,
                        description = item.get("description") as? String
                            ?: throw IllegalArgumentException("$path.description must be a string"),
                        colorHex = item.get("colorHex") as? String
                            ?: throw IllegalArgumentException("$path.colorHex must be a string"),
                        includedGroupIds = includedIds,
                        directDhikrIds = directDhikrIds ?: dhikrIds,
                        sourceSelections = sourceSelections
                    )
                )
            }
        }
        return UserDhikrGroupTree(groups)
    }

    private val GROUP_FIELDS_V2 = setOf(
        "id", "name", "dhikrIds", "createdAt", "updatedAt",
        "parentId", "position", "description", "colorHex"
    )

    private val GROUP_FIELDS_V3 = GROUP_FIELDS_V2 + "includedGroupIds"

    private val GROUP_FIELDS_V4 = GROUP_FIELDS_V3 + setOf("directDhikrIds", "sourceSelections")
}
