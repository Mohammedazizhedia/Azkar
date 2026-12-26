package ai.bfb.azkar.domain.content

import org.json.JSONArray
import org.json.JSONObject

/**
 * Strict, dependency-free structural validation for imported content schema v1.
 * Model constructors additionally enforce cross-record ID/reference invariants.
 */
internal object ContentPackageJsonValidator {
    private val idPattern = Regex("^[a-z0-9][a-z0-9._-]*$")

    fun validate(json: String) {
        val root = JSONObject(json)
        objectFields(root, setOf("schemaVersion", "contentVersion", "batch", "dhikr", "placements"), setOf("groupOrder"), "$")
        require(integer(root.get("schemaVersion"), "$.schemaVersion") == ContentPackage.CURRENT_SCHEMA_VERSION) { "$.schemaVersion must be integer 1" }
        nonBlank(root.get("contentVersion"), "$.contentVersion")
        validateBatch(root.getJSONObject("batch"))
        validateDhikr(root.getJSONArray("dhikr"))
        validatePlacements(root.getJSONArray("placements"))
        if (root.has("groupOrder") && !root.isNull("groupOrder")) {
            val order = root.getJSONArray("groupOrder")
            val keys = buildList { for (index in 0 until order.length()) add(string(order.get(index), "$.groupOrder[$index]")) }
            require(keys.all { it.isNotBlank() } && keys.distinct().size == keys.size) {
                "$.groupOrder must contain unique non-blank keys"
            }
        }
    }

    private fun validateBatch(obj: JSONObject) {
        val path = "$.batch"
        objectFields(obj, setOf("id", "revision", "status", "sourceDescription"),
            setOf("submittedAt", "supersedesRevision", "changeSummary"), path)
        identifier(obj.get("id"), "$path.id")
        positiveInt(obj.get("revision"), "$path.revision")
        enum(obj.get("status"), setOf("draft", "review", "approved", "superseded"), "$path.status")
        nonBlank(obj.get("sourceDescription"), "$path.sourceDescription")
        // The codec persists nullable model fields explicitly as JSON null.
        optionalNullableString(obj, "submittedAt", path)
        optionalNullableString(obj, "changeSummary", path)
        optionalNullablePositiveInt(obj, "supersedesRevision", path)
    }

    private fun validateDhikr(items: JSONArray) {
        for (i in 0 until items.length()) {
            val path = "$.dhikr[$i]"
            val item = items.getJSONObject(i)
            objectFields(item, setOf("id", "titleAr", "bodyAr", "editorialStatus", "provenance"),
                setOf("virtueAr", "referenceText", "narrator", "hadithGrade", "revision", "supersedesId"), path)
            identifier(item.get("id"), "$path.id")
            string(item.get("titleAr"), "$path.titleAr")
            string(item.get("bodyAr"), "$path.bodyAr")
            listOf("virtueAr", "referenceText", "narrator", "hadithGrade", "supersedesId").forEach {
                optionalNullableString(item, it, path)
            }
            enum(item.get("editorialStatus"),
                setOf("user_submitted_unverified", "under_review", "verified", "ijtihad", "rejected"), "$path.editorialStatus")
            if (item.has("revision")) positiveInt(item.get("revision"), "$path.revision")
            val provenance = item.getJSONObject("provenance")
            objectFields(provenance, setOf("kind", "batchId"), setOf("sourceLocator", "submittedAt"), "$path.provenance")
            enum(provenance.get("kind"), setOf("user_message", "user_file", "editorial_source"), "$path.provenance.kind")
            string(provenance.get("batchId"), "$path.provenance.batchId")
            optionalNullableString(provenance, "sourceLocator", "$path.provenance")
            optionalNullableString(provenance, "submittedAt", "$path.provenance")
        }
    }

    private fun validatePlacements(items: JSONArray) {
        for (i in 0 until items.length()) {
            val path = "$.placements[$i]"
            val item = items.getJSONObject(i)
            objectFields(item, setOf("id", "dhikrId", "collection", "position", "repetition"), setOf("timingNoteAr", "occasionTriggers", "sectionId", "sectionTitleAr", "subgroupId", "subgroupTitleAr", "sourceItemId", "subgroupIds", "subgroupTitlesAr"), path)
            identifier(item.get("id"), "$path.id")
            string(item.get("dhikrId"), "$path.dhikrId")
            enum(item.get("collection"), setOf("morning", "evening", "after_prayer", "general"), "$path.collection")
            positiveInt(item.get("position"), "$path.position")
            optionalNullableString(item, "timingNoteAr", path)
            if (item.has("occasionTriggers") && !item.isNull("occasionTriggers")) {
                require(item.get("occasionTriggers") is JSONArray) { "$path.occasionTriggers must be an array" }
            }
            HijriOccasionTrigger.fromJsonArray(item.optJSONArray("occasionTriggers"), "$path.occasionTriggers")
            optionalNullableIdentifier(item, "sectionId", path)
            optionalNullableString(item, "sectionTitleAr", path)
            optionalNullableIdentifier(item, "subgroupId", path)
            optionalNullableString(item, "subgroupTitleAr", path)
            optionalNullablePositiveInt(item, "sourceItemId", path)
            val subgroupIds = item.optJSONArray("subgroupIds")
            val subgroupTitles = item.optJSONArray("subgroupTitlesAr")
            if (subgroupIds != null || subgroupTitles != null) {
                require(subgroupIds != null && subgroupTitles != null && subgroupIds.length() == subgroupTitles.length()) {
                    "$path subgroup IDs and titles must be present together and have matching lengths"
                }
                val seenSubgroups = mutableSetOf<String>()
                for (subgroupIndex in 0 until subgroupIds.length()) {
                    val id = string(subgroupIds.get(subgroupIndex), "$path.subgroupIds[$subgroupIndex]")
                    val title = string(subgroupTitles.get(subgroupIndex), "$path.subgroupTitlesAr[$subgroupIndex]")
                    identifier(id, "$path.subgroupIds[$subgroupIndex]")
                    nonBlank(title, "$path.subgroupTitlesAr[$subgroupIndex]")
                    require(seenSubgroups.add(id)) { "$path.subgroupIds must be unique" }
                }
            }

            val repetition = item.getJSONObject("repetition")
            val repPath = "$path.repetition"
            objectFields(repetition, setOf("default", "options"), setOf(
                "selectionPolicy", "noteAr", "sourceTextAr", "ijtihadiCount", "sourceIjtihadiTextAr",
                "defaultComponents", "ijtihadiComponents", "requiresComponentCounts", "flexible"
            ), repPath)
            optionalNullablePositiveInt(repetition, "default", repPath)
            val options = repetition.getJSONArray("options")
            val seen = mutableSetOf<Int>()
            for (j in 0 until options.length()) {
                require(seen.add(positiveInt(options.get(j), "$repPath.options[$j]"))) {
                    "$repPath.options must contain unique values"
                }
            }
            if (repetition.has("selectionPolicy")) {
                enum(repetition.get("selectionPolicy"),
                    setOf("fixed", "user_selectable", "editorial_review_required"), "$repPath.selectionPolicy")
            }
            optionalNullableString(repetition, "noteAr", repPath)
            optionalNullableString(repetition, "sourceTextAr", repPath)
            optionalNullablePositiveInt(repetition, "ijtihadiCount", repPath)
            optionalNullableString(repetition, "sourceIjtihadiTextAr", repPath)
            fun validateComponents(key: String) {
                val components = repetition.optJSONArray(key) ?: return
                val componentKeys = mutableSetOf<String>()
                for (componentIndex in 0 until components.length()) {
                    val componentPath = "$repPath.$key[$componentIndex]"
                    val component = components.getJSONObject(componentIndex)
                    objectFields(component, setOf("key", "labelAr", "value"), setOf("unit"), componentPath)
                    val componentKey = string(component.get("key"), "$componentPath.key")
                    require(componentKey.isNotBlank() && componentKeys.add(componentKey)) {
                        "$componentPath.key must be non-blank and unique"
                    }
                    nonBlank(component.get("labelAr"), "$componentPath.labelAr")
                    positiveInt(component.get("value"), "$componentPath.value")
                    if (component.has("unit")) nonBlank(component.get("unit"), "$componentPath.unit")
                }
            }
            validateComponents("defaultComponents")
            validateComponents("ijtihadiComponents")
            if (repetition.has("requiresComponentCounts")) {
                require(repetition.get("requiresComponentCounts") is Boolean) {
                    "$repPath.requiresComponentCounts must be boolean"
                }
                if (repetition.getBoolean("requiresComponentCounts")) {
                    require(repetition.optJSONArray("defaultComponents")?.length()?.let { it > 0 } == true) {
                        "$repPath requires default component counts"
                    }
                }
            }
            if (repetition.has("flexible")) require(repetition.get("flexible") is Boolean) {
                "$repPath.flexible must be boolean"
            }
            val policy = repetition.optString("selectionPolicy", "fixed")
            val defaultCount = if (repetition.isNull("default")) null else positiveInt(repetition.get("default"), "$repPath.default")
            if (policy == "fixed") require(defaultCount != null && options.length() == 0) {
                "$repPath fixed policy requires a default and no options"
            }
            if (defaultCount != null && options.length() > 0) require(defaultCount in seen) {
                "$repPath.default must be included in options"
            }
        }
    }

    private fun objectFields(obj: JSONObject, required: Set<String>, optional: Set<String>, path: String) {
        required.forEach { require(obj.has(it)) { "$path.$it is required" } }
        val allowed = required + optional
        val keys = obj.keys()
        while (keys.hasNext()) {
            val key = keys.next()
            require(key in allowed) { "$path.$key is not allowed" }
        }
    }

    private fun identifier(value: Any, path: String) {
        require(idPattern.matches(string(value, path))) { "$path has an invalid identifier" }
    }
    private fun nonBlank(value: Any, path: String) {
        require(string(value, path).isNotBlank()) { "$path must not be blank" }
    }
    private fun string(value: Any, path: String): String {
        require(value is String) { "$path must be a string" }
        return value
    }
    private fun optionalNullableString(obj: JSONObject, key: String, path: String) {
        if (obj.has(key) && !obj.isNull(key)) string(obj.get(key), "$path.$key")
    }
    private fun integer(value: Any, path: String): Int {
        require(value is Int || value is Long) { "$path must be an integer" }
        val number = (value as Number).toLong()
        require(number in Int.MIN_VALUE.toLong()..Int.MAX_VALUE.toLong()) { "$path is outside the supported integer range" }
        return number.toInt()
    }
    private fun positiveInt(value: Any, path: String): Int {
        val number = integer(value, path)
        require(number >= 1) { "$path must be a positive integer" }
        return number
    }
    private fun optionalNullablePositiveInt(obj: JSONObject, key: String, path: String) {
        if (obj.has(key) && !obj.isNull(key)) positiveInt(obj.get(key), "$path.$key")
    }
    private fun optionalNullableIdentifier(obj: JSONObject, key: String, path: String) {
        if (obj.has(key) && !obj.isNull(key)) identifier(obj.get(key), "$path.$key")
    }
    private fun enum(value: Any, allowed: Set<String>, path: String) {
        val token = string(value, path)
        require(token in allowed) { "$path has an unsupported value: $token" }
    }
}
