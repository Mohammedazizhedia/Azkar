package ai.bfb.azkar.domain.content

import org.json.JSONArray
import org.json.JSONObject

/**
 * JSON codec for content schema v1.
 *
 * Field names and enum tokens intentionally mirror
 * docs/content/CONTENT_SCHEMA_V1.schema.json.
 */
object ContentPackageJsonCodec {
    fun decode(json: String): ContentPackage {
        ContentPackageJsonValidator.validate(json)
        val root = JSONObject(json)
        require(root.getInt("schemaVersion") == ContentPackage.CURRENT_SCHEMA_VERSION) {
            "Unsupported content schema version"
        }

        val batchJson = root.getJSONObject("batch")
        val batch = ContentBatch(
            id = batchJson.getString("id"),
            revision = batchJson.getInt("revision"),
            status = batchStatusFromJson(batchJson.getString("status")),
            sourceDescription = batchJson.getString("sourceDescription"),
            submittedAt = batchJson.nullableString("submittedAt"),
            supersedesRevision = batchJson.nullableInt("supersedesRevision"),
            changeSummary = batchJson.nullableString("changeSummary")
        )

        val dhikrJson = root.getJSONArray("dhikr")
        val dhikr = buildList {
            for (index in 0 until dhikrJson.length()) {
                val item = dhikrJson.getJSONObject(index)
                val provenanceJson = item.getJSONObject("provenance")
                add(
                    DhikrContent(
                        id = item.getString("id"),
                        titleAr = item.getString("titleAr"),
                        bodyAr = item.getString("bodyAr"),
                        virtueAr = item.nullableString("virtueAr"),
                        referenceText = item.nullableString("referenceText"),
                        narrator = item.nullableString("narrator"),
                        hadithGrade = item.nullableString("hadithGrade"),
                        editorialStatus = editorialStatusFromJson(item.getString("editorialStatus")),
                        provenance = ContentProvenance(
                            kind = provenanceKindFromJson(provenanceJson.getString("kind")),
                            batchId = provenanceJson.getString("batchId"),
                            sourceLocator = provenanceJson.nullableString("sourceLocator"),
                            submittedAt = provenanceJson.nullableString("submittedAt")
                        ),
                        revision = item.optInt("revision", 1),
                        supersedesId = item.nullableString("supersedesId")
                    )
                )
            }
        }

        val placementsJson = root.getJSONArray("placements")
        val placements = buildList {
            for (index in 0 until placementsJson.length()) {
                val item = placementsJson.getJSONObject(index)
                val repetitionJson = item.getJSONObject("repetition")
                val optionsJson = repetitionJson.optJSONArray("options") ?: JSONArray()
                val options = buildList {
                    for (optionIndex in 0 until optionsJson.length()) {
                        add(optionsJson.getInt(optionIndex))
                    }
                }
                add(
                    DhikrPlacement(
                        id = item.getString("id"),
                        dhikrId = item.getString("dhikrId"),
                        collection = collectionFromJson(item.getString("collection")),
                        position = item.getInt("position"),
                        repetition = RepetitionDefinition(
                            defaultCount = repetitionJson.nullableInt("default"),
                            options = options,
                            selectionPolicy = repetitionJson.optString("selectionPolicy", "fixed")
                                .let(::countPolicyFromJson),
                            noteAr = repetitionJson.nullableString("noteAr"),
                            sourceTextAr = repetitionJson.nullableString("sourceTextAr"),
                            ijtihadiCount = repetitionJson.nullableInt("ijtihadiCount"),
                            sourceIjtihadiTextAr = repetitionJson.nullableString("sourceIjtihadiTextAr"),
                            defaultComponents = repetitionJson.optJSONArray("defaultComponents")?.let { array ->
                                buildList { for (componentIndex in 0 until array.length()) {
                                    val component = array.getJSONObject(componentIndex)
                                    add(RepetitionComponent(
                                        key = component.getString("key"),
                                        labelAr = component.getString("labelAr"),
                                        value = component.getInt("value"),
                                        unit = component.optString("unit", "repetitions")
                                    ))
                                } }
                            }.orEmpty(),
                            ijtihadiComponents = repetitionJson.optJSONArray("ijtihadiComponents")?.let { array ->
                                buildList { for (componentIndex in 0 until array.length()) {
                                    val component = array.getJSONObject(componentIndex)
                                    add(RepetitionComponent(
                                        key = component.getString("key"),
                                        labelAr = component.getString("labelAr"),
                                        value = component.getInt("value"),
                                        unit = component.optString("unit", "repetitions")
                                    ))
                                } }
                            }.orEmpty(),
                            requiresComponentCounts = repetitionJson.optBoolean("requiresComponentCounts", false),
                            flexible = repetitionJson.optBoolean("flexible", false)
                        ),
                        timingNoteAr = item.nullableString("timingNoteAr"),
                        occasionTriggers = HijriOccasionTrigger.fromJsonArray(
                            item.optJSONArray("occasionTriggers"), "$.placements[$index].occasionTriggers"
                        ),
                        sectionId = item.nullableString("sectionId"),
                        sectionTitleAr = item.nullableString("sectionTitleAr"),
                        subgroupId = item.nullableString("subgroupId"),
                        subgroupTitleAr = item.nullableString("subgroupTitleAr"),
                        sourceItemId = item.nullableInt("sourceItemId"),
                        subgroupIds = item.optJSONArray("subgroupIds")?.let { array ->
                            buildList { for (subgroupIndex in 0 until array.length()) add(array.getString(subgroupIndex)) }
                        } ?: item.nullableString("subgroupId")?.let(::listOf).orEmpty(),
                        subgroupTitlesAr = item.optJSONArray("subgroupTitlesAr")?.let { array ->
                            buildList { for (subgroupIndex in 0 until array.length()) add(array.getString(subgroupIndex)) }
                        } ?: item.nullableString("subgroupTitleAr")?.let(::listOf).orEmpty()
                    )
                )
            }
        }

        return ContentPackage(
            schemaVersion = root.getInt("schemaVersion"),
            contentVersion = root.getString("contentVersion"),
            batch = batch,
            dhikr = dhikr,
            placements = placements,
            groupOrder = root.optJSONArray("groupOrder")?.let { array ->
                buildList { for (index in 0 until array.length()) add(array.getString(index)) }
            }.orEmpty()
        )
    }

    fun encode(content: ContentPackage): String {
        val batch = JSONObject()
            .put("id", content.batch.id)
            .put("revision", content.batch.revision)
            .put("status", content.batch.status.toJson())
            .put("sourceDescription", content.batch.sourceDescription)
            .putNullable("submittedAt", content.batch.submittedAt)
            .putNullable("supersedesRevision", content.batch.supersedesRevision)
            .putNullable("changeSummary", content.batch.changeSummary)

        val dhikr = JSONArray()
        content.dhikr.forEach { item ->
            val provenance = JSONObject()
                .put("kind", item.provenance.kind.toJson())
                .put("batchId", item.provenance.batchId)
                .putNullable("sourceLocator", item.provenance.sourceLocator)
                .putNullable("submittedAt", item.provenance.submittedAt)
            dhikr.put(
                JSONObject()
                    .put("id", item.id)
                    .put("titleAr", item.titleAr)
                    .put("bodyAr", item.bodyAr)
                    .putNullable("virtueAr", item.virtueAr)
                    .putNullable("referenceText", item.referenceText)
                    .putNullable("narrator", item.narrator)
                    .putNullable("hadithGrade", item.hadithGrade)
                    .put("editorialStatus", item.editorialStatus.toJson())
                    .put("provenance", provenance)
                    .put("revision", item.revision)
                    .putNullable("supersedesId", item.supersedesId)
            )
        }

        val placements = JSONArray()
        content.placements.forEach { item ->
            val repetition = JSONObject()
                .put("default", item.repetition.defaultCount ?: JSONObject.NULL)
                .put("options", JSONArray(item.repetition.options))
                .put("selectionPolicy", item.repetition.selectionPolicy.toJson())
                .putNullable("noteAr", item.repetition.noteAr)
                .putNullable("sourceTextAr", item.repetition.sourceTextAr)
                .putNullable("ijtihadiCount", item.repetition.ijtihadiCount)
                .putNullable("sourceIjtihadiTextAr", item.repetition.sourceIjtihadiTextAr)
                .put("defaultComponents", JSONArray().apply { item.repetition.defaultComponents.forEach { component ->
                    put(JSONObject().put("key", component.key).put("labelAr", component.labelAr)
                        .put("value", component.value).put("unit", component.unit))
                } })
                .put("ijtihadiComponents", JSONArray().apply { item.repetition.ijtihadiComponents.forEach { component ->
                    put(JSONObject().put("key", component.key).put("labelAr", component.labelAr)
                        .put("value", component.value).put("unit", component.unit))
                } })
                .put("requiresComponentCounts", item.repetition.requiresComponentCounts)
                .put("flexible", item.repetition.flexible)
            placements.put(
                JSONObject()
                    .put("id", item.id)
                    .put("dhikrId", item.dhikrId)
                    .put("collection", item.collection.toJson())
                    .put("position", item.position)
                    .putNullable("timingNoteAr", item.timingNoteAr)
                    .put("occasionTriggers", HijriOccasionTrigger.toJsonArray(item.occasionTriggers))
                    .putNullable("sectionId", item.sectionId)
                    .putNullable("sectionTitleAr", item.sectionTitleAr)
                    .putNullable("subgroupId", item.subgroupId)
                    .putNullable("subgroupTitleAr", item.subgroupTitleAr)
                    .putNullable("sourceItemId", item.sourceItemId)
                    .put("subgroupIds", JSONArray(item.subgroupIds))
                    .put("subgroupTitlesAr", JSONArray(item.subgroupTitlesAr))
                    .put("repetition", repetition)
            )
        }

        return JSONObject()
            .put("schemaVersion", content.schemaVersion)
            .put("contentVersion", content.contentVersion)
            .put("batch", batch)
            .put("dhikr", dhikr)
            .put("placements", placements)
            .put("groupOrder", JSONArray(content.groupOrder))
            .toString(2)
    }

    private fun JSONObject.nullableString(key: String): String? =
        if (!has(key) || isNull(key)) null else getString(key)

    private fun JSONObject.nullableInt(key: String): Int? =
        if (!has(key) || isNull(key)) null else getInt(key)

    private fun JSONObject.putNullable(key: String, value: Any?): JSONObject =
        put(key, value ?: JSONObject.NULL)

    private fun BatchStatus.toJson() = when (this) {
        BatchStatus.DRAFT -> "draft"
        BatchStatus.REVIEW -> "review"
        BatchStatus.APPROVED -> "approved"
        BatchStatus.SUPERSEDED -> "superseded"
    }

    private fun batchStatusFromJson(value: String) = when (value) {
        "draft" -> BatchStatus.DRAFT
        "review" -> BatchStatus.REVIEW
        "approved" -> BatchStatus.APPROVED
        "superseded" -> BatchStatus.SUPERSEDED
        else -> error("Unknown batch status: $value")
    }

    private fun EditorialStatus.toJson() = when (this) {
        EditorialStatus.USER_SUBMITTED_UNVERIFIED -> "user_submitted_unverified"
        EditorialStatus.UNDER_REVIEW -> "under_review"
        EditorialStatus.VERIFIED -> "verified"
        EditorialStatus.IJTIHAD -> "ijtihad"
        EditorialStatus.REJECTED -> "rejected"
    }

    private fun editorialStatusFromJson(value: String) = when (value) {
        "user_submitted_unverified" -> EditorialStatus.USER_SUBMITTED_UNVERIFIED
        "under_review" -> EditorialStatus.UNDER_REVIEW
        "verified" -> EditorialStatus.VERIFIED
        "ijtihad" -> EditorialStatus.IJTIHAD
        "rejected" -> EditorialStatus.REJECTED
        else -> error("Unknown editorial status: $value")
    }

    private fun ProvenanceKind.toJson() = when (this) {
        ProvenanceKind.USER_MESSAGE -> "user_message"
        ProvenanceKind.USER_FILE -> "user_file"
        ProvenanceKind.EDITORIAL_SOURCE -> "editorial_source"
    }

    private fun provenanceKindFromJson(value: String) = when (value) {
        "user_message" -> ProvenanceKind.USER_MESSAGE
        "user_file" -> ProvenanceKind.USER_FILE
        "editorial_source" -> ProvenanceKind.EDITORIAL_SOURCE
        else -> error("Unknown provenance kind: $value")
    }

    private fun DhikrCollection.toJson() = when (this) {
        DhikrCollection.MORNING -> "morning"
        DhikrCollection.EVENING -> "evening"
        DhikrCollection.AFTER_PRAYER -> "after_prayer"
        DhikrCollection.GENERAL -> "general"
    }

    private fun collectionFromJson(value: String) = when (value) {
        "morning" -> DhikrCollection.MORNING
        "evening" -> DhikrCollection.EVENING
        "after_prayer" -> DhikrCollection.AFTER_PRAYER
        "general" -> DhikrCollection.GENERAL
        else -> error("Unknown collection: $value")
    }

    private fun CountSelectionPolicy.toJson() = when (this) {
        CountSelectionPolicy.FIXED -> "fixed"
        CountSelectionPolicy.USER_SELECTABLE -> "user_selectable"
        CountSelectionPolicy.EDITORIAL_REVIEW_REQUIRED -> "editorial_review_required"
    }

    private fun countPolicyFromJson(value: String) = when (value) {
        "fixed" -> CountSelectionPolicy.FIXED
        "user_selectable" -> CountSelectionPolicy.USER_SELECTABLE
        "editorial_review_required" -> CountSelectionPolicy.EDITORIAL_REVIEW_REQUIRED
        else -> error("Unknown count selection policy: $value")
    }
}
