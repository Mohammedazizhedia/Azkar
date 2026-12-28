package ai.bfb.azkar.domain.content

import org.json.JSONObject

/**
 * Converts the user's original azkar_encyclopedia.json format into an immutable
 * application DRAFT package. Source text, benefits, references, and repetition
 * wording are copied verbatim; only stable IDs and taxonomy metadata are added.
 */
object AzkarEncyclopediaJsonImporter {
    private data class SectionDefinition(
        val id: String,
        val collection: DhikrCollection
    )

    private data class SubgroupDefinition(val id: String, val titleAr: String)

    private data class CountToken(val index: Int, val value: Int)

    private val sections = mapOf(
        "أذكار الصباح" to SectionDefinition("morning", DhikrCollection.MORNING),
        "أذكار المساء" to SectionDefinition("evening", DhikrCollection.EVENING),
        "أذكار الصلاة" to SectionDefinition("after_prayer", DhikrCollection.AFTER_PRAYER),
        "أذكار النوم" to SectionDefinition("sleep", DhikrCollection.GENERAL),
        "أذكار الأحوال والمناسبات" to SectionDefinition("occasions", DhikrCollection.GENERAL),
        "رقية العين والحسد والسحر" to SectionDefinition("ruqyah", DhikrCollection.GENERAL),
        "الأوراد اليومية" to SectionDefinition("daily_awrad", DhikrCollection.GENERAL),
        "أذكار وآيات الحجب" to SectionDefinition("hijab_verses", DhikrCollection.GENERAL)
    )

    private val ruqyahSubgroups = listOf(
        Triple(1, 9, SubgroupDefinition("ruqyah_quranic_passages", "سور وآيات الرقية")),
        Triple(10, 13, SubgroupDefinition("ruqyah_praise_and_reliance", "الحمد والاستغفار والتفويض")),
        Triple(14, 20, SubgroupDefinition("ruqyah_prophetic_duas", "الرقى النبوية والتعويذ والدعاء للمريض")),
        Triple(21, 24, SubgroupDefinition("ruqyah_magic_nullification", "آيات إبطال السحر")),
        Triple(25, 33, SubgroupDefinition("ruqyah_protection_and_healing", "التحصين والاستعاذة والشفاء"))
    )

    fun isSourceFormat(json: String): Boolean = runCatching {
        val root = JSONObject(json)
        (root.has("master_items") && root.has("total_unique_items") &&
            (root.has("group_catalog") || root.has("by_sheet") || root.has("source_sheet_projection"))) ||
            (root.has("sheets") && root.has("total") && !root.has("schemaVersion"))
    }.getOrDefault(false)

    fun importDraft(json: String, batchId: String): ContentPackage {
        require(batchId.matches(Regex("^[a-z0-9][a-z0-9._-]*$"))) { "معرّف دفعة الاستيراد غير صالح." }
        val root = JSONObject(json)
        if (root.has("master_items")) return importMatrixDraft(root, batchId)
        requireKeys(root, setOf("title", "total", "sheets"), "$")
        require(root.getString("title").isNotBlank()) { "$.title لا يجوز أن يكون فارغًا." }
        val declaredTotal = positiveInt(root.get("total"), "$.total")
        val sheetArray = root.getJSONArray("sheets")
        require(sheetArray.length() >= 1) {
            "يجب أن تحتوي الموسوعة على قسم واحد على الأقل."
        }

        val canonical = mutableListOf<DhikrContent>()
        val placements = mutableListOf<DhikrPlacement>()
        val seenSections = mutableSetOf<String>()

        for (sheetIndex in 0 until sheetArray.length()) {
            val sheet = sheetArray.getJSONObject(sheetIndex)
            val sheetPath = "$.sheets[$sheetIndex]"
            requireKeys(sheet, setOf("sheet", "total", "groups"), sheetPath)
            val title = sheet.getString("sheet")
            require(title.isNotBlank()) { "$sheetPath.sheet لا يجوز أن يكون فارغًا." }
            val section = sections[title] ?: SectionDefinition(dynamicSectionId(title), DhikrCollection.GENERAL)
            require(seenSections.add(section.id)) { "القسم مكرر أو متعارض في الملف: $title" }
            val declaredSectionTotal = positiveInt(sheet.get("total"), "$sheetPath.total")
            val groups = sheet.getJSONArray("groups")
            require(groups.length() >= 1) { "$sheetPath.groups لا يجوز أن تكون فارغة." }

            var position = 0
            val sectionItemIds = mutableSetOf<Int>()
            for (groupIndex in 0 until groups.length()) {
                val group = groups.getJSONObject(groupIndex)
                val groupPath = "$sheetPath.groups[$groupIndex]"
                requireKeys(group, setOf("group", "items"), groupPath)
                val groupTitle = if (group.isNull("group")) null else group.getString("group")
                require(groupTitle == null || groupTitle.isNotBlank()) {
                    "$groupPath.group لا يجوز أن يكون فارغًا."
                }
                val items = group.getJSONArray("items")
                for (itemIndex in 0 until items.length()) {
                    val item = items.getJSONObject(itemIndex)
                    val itemPath = "$groupPath.items[$itemIndex]"
                    requireKeys(item, setOf("id", "text", "count", "benefit", "source"), itemPath, setOf("editorialStatus", "ijtihadiCount", "sourceIjtihadiTextAr", "whenToSay", "when_to_say", "timingNoteAr", "occasion", "occasion_ar", "timing", "occasionTriggers", "occasion_triggers", "title", "titleAr", "name"))
                    val sourceItemId = positiveInt(item.get("id"), "$itemPath.id")
                    require(sectionItemIds.add(sourceItemId)) {
                        "رقم العنصر $sourceItemId مكرر داخل قسم $title."
                    }
                    val body = nonBlank(item.get("text"), "$itemPath.text")
                    val countText = nonBlank(item.get("count"), "$itemPath.count")
                    val benefit = item.optString("benefit", "").trim().takeIf { it.isNotBlank() }
                    val source = item.optString("source", "").trim().takeIf { it.isNotBlank() } ?: ""
                    val timingNote = sequenceOf("whenToSay", "when_to_say", "timingNoteAr", "occasion", "occasion_ar", "timing")
                        .map { item.optString(it, "").trim() }
                        .firstOrNull { it.isNotBlank() }
                    val occasionTriggers = HijriOccasionTrigger.fromJsonArray(
                        when {
                            item.has("occasionTriggers") -> item.getJSONArray("occasionTriggers")
                            item.has("occasion_triggers") -> item.getJSONArray("occasion_triggers")
                            else -> null
                        },
                        "$itemPath.occasionTriggers"
                    )
                    val stableId = "encyclopedia-${section.id}-${sourceItemId.toString().padStart(3, '0')}"
                    val subgroup = subgroupFor(section.id, groupTitle, groupIndex, sourceItemId)
                    val titleAr = body.substringBefore(':').substringBefore('：').trim()
                        .takeIf { it.isNotBlank() && it.length < 100 }
                        ?: "${title} — ${sourceItemId.toString().padStart(2, '0')}"

                    canonical += DhikrContent(
                        id = stableId,
                        titleAr = titleAr,
                        bodyAr = body,
                        virtueAr = benefit,
                        referenceText = source,
                        editorialStatus = when (item.optString("editorialStatus", "")) {
                            "verified", "موثوق", "موثّق" -> EditorialStatus.VERIFIED
                            "under_review", "قيد المراجعة" -> EditorialStatus.UNDER_REVIEW
                            "ijtihad", "اجتهاد", "اجتهادي" -> EditorialStatus.IJTIHAD
                            "rejected", "مرفوض" -> EditorialStatus.REJECTED
                            else -> EditorialStatus.USER_SUBMITTED_UNVERIFIED
                        },
                        provenance = ContentProvenance(
                            kind = ProvenanceKind.USER_FILE,
                            batchId = batchId,
                            sourceLocator = "$title / ${groupTitle ?: "القسم الرئيسي"} / $sourceItemId",
                            submittedAt = "2026-12-05"
                        )
                    )
                    placements += DhikrPlacement(
                        id = stableId,
                        dhikrId = stableId,
                        collection = section.collection,
                        position = ++position,
                        repetition = parseRepetition(
                            countText,
                            item.optInt("ijtihadiCount", -1).takeIf { it > 0 },
                            item.optString("sourceIjtihadiTextAr", "").takeIf { it.isNotBlank() }
                        ),
                        sectionId = section.id,
                        sectionTitleAr = title,
                        subgroupId = subgroup?.id,
                        subgroupTitleAr = subgroup?.titleAr,
                        timingNoteAr = timingNote,
                        occasionTriggers = occasionTriggers,
                        sourceItemId = sourceItemId
                    )
                }
            }
            require(position == declaredSectionTotal) {
                "عدد عناصر قسم $title هو $position بينما الملف يعلن $declaredSectionTotal."
            }
        }

        require(canonical.size == declaredTotal) {
            "إجمالي العناصر الفعلي ${canonical.size} لا يطابق العدد المعلن $declaredTotal."
        }

        return ContentPackage(
            schemaVersion = ContentPackage.CURRENT_SCHEMA_VERSION,
            contentVersion = if (declaredTotal > 235) "encyclopedia-draft-2.0.0" else "encyclopedia-draft-1.0.0",
            batch = ContentBatch(
                id = batchId,
                revision = 1,
                status = BatchStatus.DRAFT,
                sourceDescription = if (declaredTotal > 235) "الموسوعة المرسلة من المستخدم؛ محفوظة كما وردت، وغير معتمدة دينيًا." else "الموسوعة المرسلة من المستخدم عبر Dropbox؛ محفوظة كما وردت، وغير معتمدة دينيًا.",
                submittedAt = "2026-12-05",
                changeSummary = "تحويل ${canonical.size} عنصرًا إلى نموذج التطبيق مع حفظ الأقسام والتقسيمات الفرعية ونصوص التكرار الأصلية دون دمج المواضع المتشابهة."
            ),
            dhikr = canonical,
            placements = placements
        )
    }

    /**
     * Import the matrix-first source format. master_items.groups is the
     * authoritative membership matrix; the app-feature row is excluded.
     */
    private fun importMatrixDraft(root: JSONObject, batchId: String): ContentPackage {
        val sourceTitle = root.getString("title").trim()
        require(sourceTitle.isNotBlank()) { "$.title لا يجوز أن يكون فارغًا." }
        val declaredTotal = positiveInt(root.get("total_unique_items"), "$.total_unique_items")
        val declaredSourceTotal = positiveInt(root.opt("total_source_records") ?: root.get("total_unique_items"), "$.total_source_records")
        val declaredMasterTotal = positiveInt(root.opt("total_master_records") ?: root.opt("total_source_records") ?: root.get("total_unique_items"), "$.total_master_records")
        val master = root.getJSONArray("master_items")
        require(master.length() == declaredMasterTotal) { "عدد السجلات في master_items لا يطابق total_master_records." }
        require(declaredSourceTotal <= declaredMasterTotal) { "$.total_source_records لا يجوز أن يتجاوز total_master_records." }
        val sheets = root.getJSONArray("sheets")
        val bySheet = root.optJSONObject("by_sheet") ?: JSONObject()
        val technicalGroup = "مقترح - خصائص التطبيق"
        // V13 descends losslessly from V12. Keep the V12 lineage prefix for existing records
        // so counters, favorites, notes, and sessions remain attached to their stable IDs.
        val isV12Lineage = sourceTitle.contains("V12", ignoreCase = true) ||
            sourceTitle.contains("V13", ignoreCase = true)
        val sourceIdPrefix = if (isV12Lineage) "encyclopedia-v12" else "encyclopedia-v11"
        // V11 contains Surah Al-Mulk twice: ID 69 is the unclassified canonical row,
        // while ID 196 is its sleep-section projection (with the opening basmala omitted).
        // Keep both source rows untouched, but route the surah exclusively through the Mushaf.
        fun normalizeQuranComparisonText(value: String): String =
            java.text.Normalizer.normalize(value, java.text.Normalizer.Form.NFD)
                .replace(Regex("[\\u064B-\\u065F\\u0670\\u0640]"), "")
                .replace(Regex("\\s+"), "")
                // Source-only Quran wrappers may be either legacy braces or the
                // canonical ornamental pair; they must not affect the surah fingerprint.
                .replace("{", "")
                .replace("}", "")
                .replace("﴿", "")
                .replace("﴾", "")
                .removePrefix("بسماللهالرحمنالرحيم")

        val isV11Source = !isV12Lineage
        val alMulkSourceRecords = (0 until master.length())
            .map { master.getJSONObject(it) }
            .filter { isV11Source && it.optInt("id", -1) == 69 }
        require(alMulkSourceRecords.size <= 1) {
            "V11 source contains more than one canonical Surah Al-Mulk record (ID 69)."
        }
        val alMulkSourceRecord = alMulkSourceRecords.singleOrNull()
        val alMulkFingerprint = alMulkSourceRecord
            ?.let { normalizeQuranComparisonText(it.getString("text")) }
        if (alMulkFingerprint != null) {
            require(alMulkFingerprint.contains("تباركالذيبيدهالملك")) {
                "V11 source ID 69 no longer matches the expected Surah Al-Mulk text."
            }
        }
        // Generic matrix imports need not contain V11 IDs 69/196. Apply the
        // Quran-only routing guard only when the canonical V11 Al-Mulk row exists.
        val quranOnlyV11SourceItemIds = if (alMulkFingerprint == null) {
            emptySet()
        } else {
            (0 until master.length())
                .map { master.getJSONObject(it) }
                .filter { item ->
                    item.optInt("id", -1) == 69 ||
                        normalizeQuranComparisonText(item.optString("text")) == alMulkFingerprint
                }
                .map { it.getInt("id") }
                .toSet()
        }
        if (alMulkFingerprint != null) {
            require(196 in quranOnlyV11SourceItemIds) {
                "V11 Surah Al-Mulk duplicate (ID 196) was not detected for Quran-only routing."
            }
        }
        fun isProposedGroup(value: String): Boolean =
            value.startsWith("مقترح - ") || value.startsWith("مَقْتَرَحٌ — ") || value.startsWith("مَقْتَرَحٌ - ")

        fun cleanGroupTitle(value: String): String =
            value.removePrefix("مقترح - ").removePrefix("مَقْتَرَحٌ — ").removePrefix("مَقْتَرَحٌ - ").trim()

        fun displayGroupTitle(value: String): String =
            if (isProposedGroup(value)) "مقترح — ${cleanGroupTitle(value)}" else cleanGroupTitle(value)

        // The three legacy prayer collections are one user-facing collection.
        // Preserve the source matrix for audit, but normalize runtime memberships.
        val prayerCollectionTitle = "أذكار وأدعية الصلاة"
        val mergePrayerCollections = sourceTitle.contains("V13", ignoreCase = true)
        fun canonicalGroupTitle(value: String): String = if (mergePrayerCollections) {
            when (cleanGroupTitle(value)) {
                "أذكار الصلاة", "أدعية الصلاة" -> prayerCollectionTitle
                else -> cleanGroupTitle(value)
            }
        } else cleanGroupTitle(value)

        val matrixGroupIdByName = linkedMapOf<String, String>()
        val matrixGroupNameById = linkedMapOf<String, String>()
        root.optJSONArray("group_catalog")?.let { catalog ->
            for (index in 0 until catalog.length()) {
                val group = catalog.getJSONObject(index)
                val id = group.optString("id").trim()
                val name = group.optString("name").trim()
                if (id.isNotBlank() && name.isNotBlank()) {
                    require(matrixGroupIdByName.put(name, id) == null) { "اسم مجموعة المصدر المصفوفي مكرر: $name" }
                    matrixGroupNameById[id] = name
                }
            }
        }
        fun sectionId(title: String): String {
            val clean = cleanGroupTitle(title)
            val baseId = matrixGroupIdByName[clean] ?: sections[clean]?.id ?: dynamicSectionId(clean)
            return if (isProposedGroup(title)) "proposed-$baseId" else baseId
        }
        fun collectionFor(title: String): DhikrCollection = sections[cleanGroupTitle(title)]?.collection ?: DhikrCollection.GENERAL

        val canonicalBySourceId = linkedMapOf<Int, DhikrContent>()
        val sourceGroupById = linkedMapOf<Int, List<String>>()
        val sourceItemById = linkedMapOf<Int, JSONObject>()
        val subgroupByGroupAndSourceId =
            linkedMapOf<Pair<String, Int>, MutableList<SubgroupDefinition>>()
        val seenSourceIds = mutableSetOf<Int>()
        for (index in 0 until master.length()) {
            val item = master.getJSONObject(index)
            val sourceId = positiveInt(item.get("id"), "$.master_items[$index].id")
            require(seenSourceIds.add(sourceId)) { "معرّف master_items مكرر: $sourceId" }
            val groupsJson = item.optJSONArray("groups") ?: org.json.JSONArray()
            val rawGroups = buildList { for (groupIndex in 0 until groupsJson.length()) add(groupsJson.getString(groupIndex).trim()) }.filter { it.isNotBlank() }.distinct()
            val groups = rawGroups.filterNot { it == technicalGroup }
            // Exclude technical-only rows before validating their editorial fields.
            if (rawGroups.isNotEmpty() && groups.isEmpty()) continue
            // Quran-only source records remain preserved in V11 but are routed to the
            // Mushaf/Quran content pipeline, never to the Dhikr package fallback group.
            if (sourceId in quranOnlyV11SourceItemIds) continue
            val body = nonBlank(item.get("text"), "$.master_items[$index].text")
            val benefit = item.optString("benefit", "").trim().takeIf { it.isNotBlank() }
            val source = nonBlank(item.get("source"), "$.master_items[$index].source")
            val reliability = item.optString("reliability", "").trim().takeIf { it.isNotBlank() }
            sourceGroupById[sourceId] = groups
            sourceItemById[sourceId] = item
            val status = when (item.optString("editorialStatus", "").trim()) {
                "verified", "موثوق", "موثّق" -> EditorialStatus.VERIFIED
                "under_review", "قيد المراجعة" -> EditorialStatus.UNDER_REVIEW
                "ijtihad", "اجتهاد", "اجتهادي" -> EditorialStatus.IJTIHAD
                "rejected", "مرفوض", "ضعيف" -> EditorialStatus.REJECTED
                else -> if (reliability == "اجتهاد") EditorialStatus.IJTIHAD
                    else EditorialStatus.USER_SUBMITTED_UNVERIFIED
            }
            val stableId = "${sourceIdPrefix}-${sourceId.toString().padStart(3, '0')}"
            // A blank source name is intentional in V12/V13; preserve it exactly.
            val titleAr = item.optString("name", "").trim()
            canonicalBySourceId[sourceId] = DhikrContent(
                id = stableId, titleAr = titleAr, bodyAr = body, virtueAr = benefit,
                referenceText = source, hadithGrade = reliability, editorialStatus = status,
                provenance = ContentProvenance(
                    kind = ProvenanceKind.USER_FILE, batchId = batchId,
                    sourceLocator = "matrix-first / master_items / $sourceId",
                    submittedAt = root.optString("generated_at", "").takeIf { it.isNotBlank() }
                )
            )
        }

        fun resolveCanonicalSourceId(sourceId: Int, visiting: MutableSet<Int> = mutableSetOf()): Int {
            require(visiting.add(sourceId)) { "دائرة في روابط duplicateOf عند السجل $sourceId." }
            val sourceItem = sourceItemById[sourceId]
                ?: throw IllegalArgumentException("سجل duplicateOf غير موجود: $sourceId")
            val targetId = sourceItem.optInt("duplicateOf", -1).takeIf { it > 0 }
                ?: return sourceId
            require(targetId in sourceItemById) {
                "السجل $sourceId يشير إلى duplicateOf غير موجود: $targetId"
            }
            return resolveCanonicalSourceId(targetId, visiting)
        }
        val canonicalSourceIdBySourceId = sourceItemById.keys.associateWith { resolveCanonicalSourceId(it) }
        val canonicalSourceIds = canonicalSourceIdBySourceId.values.distinct()
        if (root.has("total_source_records")) {
            require(canonicalSourceIds.size == declaredTotal) {
                "عدد الأذكار الفريدة بعد حل duplicateOf هو ${canonicalSourceIds.size} بينما الملف يعلن $declaredTotal."
            }
        } else {
            require(master.length() == declaredTotal) {
                "عدد السجلات في master_items لا يطابق total_unique_items."
            }
        }
        val sourceIdsByCanonicalId = canonicalSourceIdBySourceId.entries.groupBy(
            keySelector = { it.value }, valueTransform = { it.key }
        )
        val mergedGroupsByCanonicalId = canonicalSourceIds.associateWith { canonicalId ->
            sourceIdsByCanonicalId[canonicalId].orEmpty()
                .flatMap { sourceGroupById[it].orEmpty() }
                .distinct()
        }

        // Validate matrix-source group_catalog against the master membership matrix before
        // exposing source groups to user-created composite groups.
        root.optJSONArray("group_catalog")?.let { catalog ->
            val seenIds = mutableSetOf<String>()
            val seenNames = mutableSetOf<String>()
            for (groupIndex in 0 until catalog.length()) {
                val group = catalog.getJSONObject(groupIndex)
                val groupId = group.optString("id").trim()
                val groupName = group.optString("name").trim()
                require(groupId.isNotBlank() && groupName.isNotBlank()) {
                    "$.group_catalog[$groupIndex] requires a stable ID and display name."
                }
                require(seenIds.add(groupId) && seenNames.add(groupName)) {
                    "Matrix source group IDs and names must be unique: $groupId / $groupName"
                }
                require(matrixGroupNameById[groupId] == groupName) {
                    "Matrix group catalog ID/name mapping conflicts with its source catalog: $groupId"
                }
                val itemIds = group.optJSONArray("item_ids")
                    ?: throw IllegalArgumentException("$.group_catalog[$groupIndex].item_ids must be an array")
                val catalogIds = (0 until itemIds.length()).map { itemIds.getInt(it) }
                require(catalogIds.distinct().size == catalogIds.size) {
                    "Duplicate canonical item IDs in source group $groupId"
                }
                val matrixIds = mergedGroupsByCanonicalId.filterValues { groupName in it }.keys
                require(catalogIds.toSet() == matrixIds) {
                    "Source group $groupId does not match the master membership matrix."
                }
            }
        }

        // Subgroup headings are optional metadata from by_sheet; group membership
        root.optJSONArray("subgroup_catalog")?.let { catalog ->
            val seenSubgroupIds = mutableSetOf<String>()
            for (groupIndex in 0 until catalog.length()) {
                val group = catalog.getJSONObject(groupIndex)
                val groupId = group.optString("group_id").trim()
                val groupName = matrixGroupNameById[groupId]
                    ?: throw IllegalArgumentException("Unknown matrix-source parent group in subgroup_catalog: $groupId")
                val parentItemIds = mergedGroupsByCanonicalId.filterValues { groupName in it }.keys
                val subgroups = group.optJSONArray("subgroups")
                    ?: throw IllegalArgumentException("$.subgroup_catalog[$groupIndex].subgroups must be an array")
                val coveredItemIds = mutableSetOf<Int>()
                for (subgroupIndex in 0 until subgroups.length()) {
                    val subgroup = subgroups.getJSONObject(subgroupIndex)
                    val subgroupId = subgroup.optString("id").trim()
                    val subgroupName = subgroup.optString("name").trim()
                    require(subgroupId.isNotBlank() && subgroupName.isNotBlank()) {
                        "Matrix-source subgroup requires a stable ID and display name."
                    }
                    require(seenSubgroupIds.add(subgroupId)) { "Duplicate matrix-source subgroup ID: $subgroupId" }
                    val itemIds = subgroup.optJSONArray("item_ids")
                        ?: throw IllegalArgumentException("Matrix-source subgroup $subgroupId is missing item_ids")
                    val subgroupItemIds = (0 until itemIds.length()).map { itemIds.getInt(it) }
                    require(subgroupItemIds.distinct().size == subgroupItemIds.size) {
                        "Duplicate canonical item IDs in Matrix-source subgroup $subgroupId"
                    }
                    require(subgroupItemIds.all { it in parentItemIds }) {
                        "Matrix-source subgroup $subgroupId contains an item outside its parent group."
                    }
                    coveredItemIds += subgroupItemIds
                    for (sourceItemId in subgroupItemIds) {
                        val runtimeGroupName = canonicalGroupTitle(groupName)
                        if (runtimeGroupName != prayerCollectionTitle) {
                            val key = runtimeGroupName to sourceItemId
                            subgroupByGroupAndSourceId.getOrPut(key) { mutableListOf() }
                                .add(SubgroupDefinition(subgroupId, subgroupName))
                        }
                    }
                }
                val unassigned = group.optJSONArray("unassigned_item_ids") ?: org.json.JSONArray()
                val unassignedIds = (0 until unassigned.length()).map { unassigned.getInt(it) }
                require(unassignedIds.distinct().size == unassignedIds.size) {
                    "Duplicate unassigned canonical item IDs in source group $groupId"
                }
                require(unassignedIds.all { it in parentItemIds }) {
                    "Matrix-source unassigned subgroup items must belong to their parent source group."
                }
                coveredItemIds += unassignedIds
                require(coveredItemIds == parentItemIds) {
                    "Matrix-source subgroup catalog does not cover every item in source group $groupId."
                }
            }
        }
        if (mergePrayerCollections) {
            // Replace the legacy prayer subgroup headings with one coherent hierarchy.
            // Every prayer item is assigned exactly once; shared records 212 and 214
            // therefore remain visible without duplicate entries in the merged collection.
            subgroupByGroupAndSourceId.keys.removeAll { it.first == prayerCollectionTitle }
            val prayerSubgroups = listOf(
                Triple("prayer_after_prayer", "أذكار ما بعد الصلاة", listOf(207, 208, 209, 280, 281, 282, 191, 212, 213, 216, 323, 355, 404)),
                Triple("prayer_supplication", "أدعية الاستعاذة والتضرع في الصلاة", listOf(211, 214, 215)),
                Triple("prayer_protection", "المعوذات المقروءة بعد الصلاة", listOf(177, 179, 181)),
                Triple("prayer_opening", "أدعية الاستفتاح", listOf(311, 315)),
                Triple("prayer_bowing_prostration", "أذكار الركوع والسجود", listOf(312, 313)),
                Triple("prayer_between_prostrations", "الدعاء بين السجدتين", listOf(314))
            )
            prayerSubgroups.forEach { (id, title, sourceIds) ->
                sourceIds.forEach { sourceId ->
                    subgroupByGroupAndSourceId.getOrPut(prayerCollectionTitle to sourceId) { mutableListOf() }
                        .add(SubgroupDefinition(id, title))
                }
            }
            val expectedPrayerIds = setOf(177, 179, 181, 191, 207, 208, 209, 211, 212, 213, 214, 215, 216, 280, 281, 282, 311, 312, 313, 314, 315, 323, 355, 404)
            require(prayerSubgroups.flatMap { it.third }.toSet() == expectedPrayerIds &&
                prayerSubgroups.sumOf { it.third.size } == expectedPrayerIds.size) {
                "Runtime prayer subgroups must cover every merged prayer item exactly once."
            }


        }

        // by_sheet rows identify content by text only. Never guess a subgroup when
        // identical source text belongs to multiple canonical IDs.
        val sourceIdsByBody = canonicalBySourceId.entries
            .filter { (sourceId, _) -> canonicalSourceIdBySourceId[sourceId] == sourceId }
            .groupBy { it.value.bodyAr }
        val bodyToSourceId = sourceIdsByBody
            .filterValues { it.size == 1 }
            .mapValues { (_, entries) -> entries.single().key }
        val projectedMemberships = mutableSetOf<Pair<String, Int>>()
        var ambiguousProjectionRows = 0
        var unmatchedProjectionRows = 0
        val sheetTitles = buildList {
            for (index in 0 until sheets.length()) {
                val title = sheets.optString(index).trim()
                if (title.isNotBlank() && title != "الشيت المجمع الشامل" && title != technicalGroup) add(title)
            }
        }
        sheetTitles.forEach { rawTitle ->
            val entries = bySheet.optJSONArray(rawTitle) ?: return@forEach
            var activeSubgroup: String? = null
            for (entryIndex in 0 until entries.length()) {
                val entry = entries.optJSONObject(entryIndex) ?: continue
                when (entry.optString("type")) {
                    "section" -> activeSubgroup = displayGroupTitle(entry.optString("title")).takeIf { it.isNotBlank() }
                    "item" -> {
                        val body = entry.optString("text")
                        val explicitCanonicalId = entry.optInt("canonical_id", -1)
                        val sourceId = explicitCanonicalId.takeIf { it in canonicalBySourceId } ?: bodyToSourceId[body]
                        if (sourceId == null) {
                            // The sleep-sheet projection also contains Surah Al-Mulk (ID 196).
                            // It is intentionally routed to the Mushaf, not an orphaned adhkar row.
                            if (normalizeQuranComparisonText(body) == alMulkFingerprint) continue
                            if (sourceIdsByBody[body].orEmpty().size > 1) ambiguousProjectionRows++
                            else unmatchedProjectionRows++
                            continue
                        }
                        projectedMemberships += rawTitle to sourceId
                        val runtimeGroupTitle = canonicalGroupTitle(rawTitle)
                        if (!activeSubgroup.isNullOrBlank() &&
                            (runtimeGroupTitle to sourceId) !in subgroupByGroupAndSourceId
                        ) {
                            // V12 subgroup_catalog owns stable subgroup IDs. The
                            // legacy sheet projection is only a fallback when no
                            // canonical subgroup reference exists for this item.
                            subgroupByGroupAndSourceId[runtimeGroupTitle to sourceId] = mutableListOf(
                                SubgroupDefinition(
                                    "subgroup-${java.lang.Integer.toUnsignedString(activeSubgroup.hashCode(), 16)}",
                                    activeSubgroup!!
                                )
                            )
                        }
                    }
                }
            }
        }

        val missingProjectionMemberships = sourceGroupById.flatMap { (sourceId, groups) ->
            groups.mapNotNull { group ->
                (group to sourceId).takeUnless { it in projectedMemberships }
            }
        }
        val projectionWarning = if (
            missingProjectionMemberships.isNotEmpty() || ambiguousProjectionRows > 0 || unmatchedProjectionRows > 0
        ) {
            "تنبيه بيانات المجموعات الفرعية: ${missingProjectionMemberships.size} موضعًا بلا صف مطابق في by_sheet، " +
                "${ambiguousProjectionRows} صفوفًا ملتبسة بسبب تكرار النص، و${unmatchedProjectionRows} صفوفًا غير مطابقة. " +
                "تم الاحتفاظ بعضويات master_items دون اختراع تصنيف فرعي."
        } else {
            "تمت مطابقة إسقاط by_sheet مع مصفوفة الانتماءات."
        }
        val runtimeSourceGroups = sourceGroupById.values.flatten().map(::canonicalGroupTitle).distinct()
        val orderedGroups = buildList {
            sheetTitles.map(::canonicalGroupTitle).forEach { title -> if (title in runtimeSourceGroups && title !in this) add(title) }
            runtimeSourceGroups.forEach { title -> if (title !in this) add(title) }
        }.distinct()
        val positions = mutableMapOf<String, Int>()
        val placements = mutableListOf<DhikrPlacement>()
        canonicalSourceIds.forEach { sourceId ->
            val record = canonicalBySourceId.getValue(sourceId)
            val sourceItem = sourceItemById.getValue(sourceId)
            val timingNote = sequenceOf("when_to_say", "whenToSay", "timingNoteAr", "occasion", "occasion_ar", "timing")
                .map { sourceItem.optString(it, "").trim() }
                .firstOrNull { it.isNotBlank() }
            val occasionTriggers = HijriOccasionTrigger.fromJsonArray(
                when {
                    sourceItem.has("occasionTriggers") -> sourceItem.getJSONArray("occasionTriggers")
                    sourceItem.has("occasion_triggers") -> sourceItem.getJSONArray("occasion_triggers")
                    else -> null
                },
                "$.master_items[$sourceId].occasionTriggers"
            )
            val repetition = parseMatrixRepetition(sourceItem, "$.master_items[$sourceId]")
            val aliasSourceIds = sourceIdsByCanonicalId[sourceId].orEmpty()
            val groups = mergedGroupsByCanonicalId[sourceId].orEmpty().map(::canonicalGroupTitle).distinct()
            groups.forEach { rawGroup ->
                val groupId = sectionId(rawGroup)
                val nextPosition = (positions[groupId] ?: 0) + 1
                val configuredPosition = sourceItem.optJSONObject("local_numbers")
                    ?.optInt(rawGroup, -1)?.takeIf { it > 0 }
                val position = configuredPosition ?: nextPosition
                positions[groupId] = maxOf(positions[groupId] ?: 0, position)
                val subgroups = aliasSourceIds.flatMap { aliasId ->
                    subgroupByGroupAndSourceId[rawGroup to aliasId].orEmpty()
                }.distinctBy { it.id }
                placements += DhikrPlacement(
                    id = "${record.id}--$groupId", dhikrId = record.id, collection = collectionFor(rawGroup),
                    position = position, repetition = repetition, sectionId = groupId,
                    sectionTitleAr = displayGroupTitle(rawGroup),
                    subgroupId = subgroups.firstOrNull()?.id,
                    subgroupTitleAr = subgroups.firstOrNull()?.titleAr,
                    subgroupIds = subgroups.map { it.id }.distinct(),
                    subgroupTitlesAr = subgroups.distinctBy { it.id }.map { it.titleAr },
                    timingNoteAr = timingNote,
                    occasionTriggers = occasionTriggers, sourceItemId = sourceId
                )
            }
            if (groups.isEmpty()) placements += DhikrPlacement(
                id = record.id, dhikrId = record.id, collection = DhikrCollection.GENERAL,
                position = 1, repetition = repetition, timingNoteAr = timingNote,
                occasionTriggers = occasionTriggers, sourceItemId = sourceId
            )
        }
        if (matrixGroupIdByName.isNotEmpty()) {
            val catalogMemberships = linkedSetOf<Pair<String, Int>>()
            val catalog = root.getJSONArray("group_catalog")
            for (groupIndex in 0 until catalog.length()) {
                val group = catalog.getJSONObject(groupIndex)
                val groupName = group.getString("name")
                val ids = group.getJSONArray("item_ids")
                for (itemIndex in 0 until ids.length()) {
                    catalogMemberships += groupName to ids.getInt(itemIndex)
                }
            }
            val matrixMemberships = mergedGroupsByCanonicalId.flatMap { (canonicalId, groups) ->
                groups.map { groupName -> groupName to canonicalId }
            }.toSet()
            require(catalogMemberships == matrixMemberships) {
                "عضويات group_catalog لا تطابق مصفوفة المجموعات في master_items."
            }
            val knownSourceIds = canonicalBySourceId.keys
            subgroupByGroupAndSourceId.forEach { (membership, subgroupEntries) ->
                require(membership.second in knownSourceIds &&
                    sourceGroupById[membership.second].orEmpty().any { canonicalGroupTitle(it) == membership.first }) {
                    "المجموعة الفرعية تشير إلى ذكر أو مجموعة غير موجودة: ${membership.first} / ${membership.second}"
                }
                require(subgroupEntries.map { it.id }.distinct().size == subgroupEntries.size) {
                    "معرف المجموعة الفرعية مكرر للذكر ${membership.second} داخل ${membership.first}."
                }
            }
        }
        val excludedTechnical = (0 until master.length()).count { index ->
            val groups = master.getJSONObject(index).optJSONArray("groups") ?: org.json.JSONArray()
            groups.length() > 0 && (0 until groups.length()).all { groups.getString(it) == technicalGroup }
        }
        val excludedQuran = quranOnlyV11SourceItemIds.count { it in seenSourceIds }
        val displayGroups = orderedGroups.map(::displayGroupTitle)
        return ContentPackage(
            schemaVersion = ContentPackage.CURRENT_SCHEMA_VERSION,
            contentVersion = when {
                sourceTitle.contains("V13", ignoreCase = true) -> "encyclopedia-v13"
                sourceTitle.contains("V12", ignoreCase = true) -> "encyclopedia-v12"
                sourceTitle.contains("V11", ignoreCase = true) -> "encyclopedia-v11"
                else -> "encyclopedia-matrix-draft"
            },
            batch = ContentBatch(
                id = batchId, revision = 1, status = BatchStatus.DRAFT,
                sourceDescription = "$sourceTitle؛ صيغة استيراد مصفوفية. استُبعدت $excludedTechnical مادة تقنية و$excludedQuran مادة قرآنية (سورة الملك، IDs ${quranOnlyV11SourceItemIds.sorted().joinToString(" و")}) من حزمة الأذكار مع بقائها محفوظة في ملف المصدر الأصلي لتُعرض عبر المصحف. النصوص والمصادر لم تخضع لتحقق شرعي مستقل. $projectionWarning",
                submittedAt = root.optString("generated_at", "").takeIf { it.isNotBlank() },
                changeSummary = "استيراد ${canonicalSourceIds.size} ذكرًا فريدًا من ${master.length()} سجل مصدر، و${placements.count { it.sectionId != null }} موضعًا ضمن ${displayGroups.size} مجموعة. $projectionWarning"
            ),
            dhikr = canonicalSourceIds.map { canonicalBySourceId.getValue(it) },
            placements = placements,
            groupOrder = orderedGroups.map(::sectionId)
        )
    }
    private fun dynamicSectionId(title: String): String =
        "section-${java.lang.Integer.toUnsignedString(title.hashCode(), 16)}"

    private fun subgroupFor(
        sectionId: String,
        sourceGroupTitle: String?,
        groupIndex: Int,
        sourceItemId: Int
    ): SubgroupDefinition? {
        if (sectionId == "ruqyah") {
            return ruqyahSubgroups.firstOrNull { sourceItemId in it.first..it.second }?.third
        }
        if (sourceGroupTitle == null) return null
        return when (sectionId) {
            "after_prayer" -> if (sourceGroupTitle == "الصلاة على النبي") {
                SubgroupDefinition("after_prayer_salat_alan_nabi", sourceGroupTitle)
            } else null
            "daily_awrad", "hijab_verses" ->
                SubgroupDefinition("${sectionId}_group_${groupIndex + 1}", sourceGroupTitle)
            else -> SubgroupDefinition(
                "${sectionId}-group-${java.lang.Integer.toUnsignedString(sourceGroupTitle.hashCode(), 16)}",
                sourceGroupTitle
            )
        }
    }

    private fun parseMatrixRepetition(sourceItem: JSONObject, path: String): RepetitionDefinition {
        val sourceText = sourceItem.optString("default_count", "").trim()
        val settings = sourceItem.optJSONObject("count_settings")
        val defaultSettings = settings?.optJSONObject("default")
        val ijtihadiSettings = settings?.optJSONObject("ijtihadi")
        val isIjtihadiFallback = ijtihadiSettings?.optBoolean("is_fallback", false) ?: false
        val explicitIjtihadi = if (isIjtihadiFallback) null else
            ijtihadiSettings?.optInt("value", -1)?.takeIf { it in 1..100_000 }
                ?: sourceItem.optInt("ijtihadi_count", -1).takeIf { it in 1..100_000 }
        val sourceIjtihadiText = sourceItem.optString("source_ijtihadi_text_ar", "")
            .trim().takeIf { it.isNotBlank() }
            ?: sourceItem.optString("custom_count", "").trim().takeIf { it.isNotBlank() }
        // V13 includes authentic adhkar whose source does not specify a repetition count.
        // Keep that absence explicit and use the app's established default of one; do not
        // fabricate source wording or discard the record.
        val parsed = if (sourceText.isNotBlank()) {
            parseRepetition(sourceText, explicitIjtihadi, sourceIjtihadiText)
        } else {
            RepetitionDefinition(
                defaultCount = 1,
                selectionPolicy = CountSelectionPolicy.FIXED,
                noteAr = "لم يحدد المصدر عدد التكرار؛ القيمة الافتراضية مرة واحدة.",
                ijtihadiCount = explicitIjtihadi,
                sourceIjtihadiTextAr = sourceIjtihadiText
            )
        }
        fun components(owner: JSONObject?): List<RepetitionComponent> {
            val array = owner?.optJSONArray("components") ?: return emptyList()
            return buildList {
                for (index in 0 until array.length()) {
                    val component = array.getJSONObject(index)
                    val key = component.optString("key").trim()
                    val label = component.optString("label").trim()
                    val value = component.optInt("value", -1)
                    if (key.isNotBlank() && label.isNotBlank() && value > 0) {
                        add(RepetitionComponent(
                            key = key,
                            labelAr = label,
                            value = value,
                            unit = component.optString("unit", "repetitions").ifBlank { "repetitions" }
                        ))
                    }
                }
            }
        }
        val optionsArray = defaultSettings?.optJSONArray("options")
        val sourceOptions = optionsArray?.let { array ->
            buildList { for (index in 0 until array.length()) {
                val value = array.optInt(index, -1)
                if (value in 1..100_000) add(value)
            } }.distinct()
        }.orEmpty()
        val defaultValue = defaultSettings?.optInt("value", -1)?.takeIf { it in 1..100_000 }
        val defaultComponents = components(defaultSettings)
        val ijtihadiComponents = components(ijtihadiSettings)
        val options = if (defaultSettings != null) sourceOptions.takeIf { it.size > 1 }.orEmpty()
            else parsed.options
        val flexible = defaultSettings?.optBoolean("flexible", false) == true
        val policy = if (defaultSettings != null && defaultValue != null) {
            if (options.size > 1 || flexible) CountSelectionPolicy.USER_SELECTABLE else CountSelectionPolicy.FIXED
        } else if (options.size > 1) CountSelectionPolicy.USER_SELECTABLE else parsed.selectionPolicy
        return parsed.copy(
            defaultCount = defaultValue ?: parsed.defaultCount,
            options = options,
            selectionPolicy = policy,
            ijtihadiCount = explicitIjtihadi,
            sourceIjtihadiTextAr = sourceIjtihadiText,
            defaultComponents = defaultComponents,
            ijtihadiComponents = ijtihadiComponents,
            requiresComponentCounts = defaultSettings?.optBoolean("requires_component_counts", false) == true ||
                defaultSettings?.optBoolean("requiresComponentCounts", false) == true,
            flexible = defaultSettings?.optBoolean("flexible", false) == true
        )
    }

    internal fun parseRepetition(
        sourceText: String,
        explicitIjtihadiCount: Int? = null,
        sourceIjtihadiTextAr: String? = null
    ): RepetitionDefinition {
        // Never synthesize an ijtihadi count from the normal source count.
        // Only an explicitly supplied, valid ijtihadi value is active; its source text remains auditable.
        val ijtihadi = explicitIjtihadiCount?.takeIf { it in 1..100_000 }
        val preservedIjtihadiText = sourceIjtihadiTextAr ?: explicitIjtihadiCount?.toString()
        val normalizedSource = normalizeCountText(sourceText)
        val numericSourceCount = normalizedSource
            .replace('٠', '0').replace('١', '1').replace('٢', '2').replace('٣', '3')
            .replace('٤', '4').replace('٥', '5').replace('٦', '6').replace('٧', '7')
            .replace('٨', '8').replace('٩', '9')
            .replace('۰', '0').replace('۱', '1').replace('۲', '2').replace('۳', '3')
            .replace('۴', '4').replace('۵', '5').replace('۶', '6').replace('۷', '7')
            .replace('۸', '8').replace('۹', '9')
            .toIntOrNull()?.takeIf { it in 1..100_000 }
        if (numericSourceCount != null) {
            return RepetitionDefinition(
                defaultCount = numericSourceCount,
                selectionPolicy = CountSelectionPolicy.FIXED,
                noteAr = sourceText,
                sourceTextAr = sourceText,
                ijtihadiCount = ijtihadi,
                sourceIjtihadiTextAr = preservedIjtihadiText
            )
        }
        // Open-ended wording takes precedence over any embedded example number:
        // "مائة مرة أو أكثر" must not become a fixed count of 100.
        if (Regex("عدد مفتوح|يكثر|حسب التيسر|يكررها|ما تيسر|او اكثر|او ما تيسر|اسبوعيا").containsMatchIn(normalizedSource)) {
            return unresolvedRepetition(sourceText, ijtihadi, preservedIjtihadiText)
        }

        val patterns = listOf(
            "مائة" to 100,
            "مئة" to 100,
            "عشر" to 10,
            "سبع" to 7,
            "اربع" to 4,
            "ثلاث" to 3,
            "مرة" to 1
        )
        val matches = patterns.flatMap { (token, value) ->
            Regex(Regex.escape(token)).findAll(normalizedSource).map { CountToken(it.range.first, value) }.toList()
        }.sortedBy { it.index }
            .filter { token ->
                !(token.value == 1 && matchesHundredBefore(normalizedSource, token.index))
            }
        val values = matches.map { it.value }.distinct()

        if (normalizedSource.contains("او") && values.size > 1) {
            val optionsFollowSourceOrder = matches.drop(1).indices.all { index ->
                val start = matches[index].index
                val end = matches[index + 1].index
                normalizedSource.substring(start, end).contains("او")
            }
            if (optionsFollowSourceOrder) {
                return RepetitionDefinition(
                    defaultCount = matches.first().value,
                    options = values,
                    selectionPolicy = CountSelectionPolicy.USER_SELECTABLE,
                    noteAr = sourceText,
                    sourceTextAr = sourceText,
                    ijtihadiCount = ijtihadi,
                    sourceIjtihadiTextAr = preservedIjtihadiText
                )
            }
        }
        if (values.size == 1) {
            return RepetitionDefinition(
                defaultCount = values.single(),
                selectionPolicy = CountSelectionPolicy.FIXED,
                noteAr = sourceText,
                sourceTextAr = sourceText,
                ijtihadiCount = ijtihadi,
                sourceIjtihadiTextAr = preservedIjtihadiText
            )
        }
        return unresolvedRepetition(sourceText, ijtihadi, preservedIjtihadiText)
    }

    private fun normalizeCountText(value: String): String =
        java.text.Normalizer.normalize(value, java.text.Normalizer.Form.NFC)
            .replace(Regex("[\\u064B-\\u065F\\u0670\\u0640]"), "")
            .replace('أ', 'ا').replace('إ', 'ا').replace('آ', 'ا')
            .replace('ى', 'ي')
            .lowercase()


    private fun extractSimpleCount(sourceText: String): Int? {
        val normalized = normalizeCountText(sourceText)
        if (Regex("عدد مفتوح|يكثر|حسب التيسر|يكررها|ما تيسر|او اكثر|او ما تيسر|اسبوعيا").containsMatchIn(normalized)) return null
        val tokens = listOf("مائة" to 100, "مئة" to 100, "عشر" to 10, "سبع" to 7, "اربع" to 4, "ثلاث" to 3, "مرة" to 1)
        val matches = tokens.flatMap { (token, value) ->
            Regex(Regex.escape(token)).findAll(normalized).map { it.range.first to value }.toList()
        }.sortedBy { it.first }
            .filter { (index, value) -> value != 1 || !matchesHundredBefore(normalized, index) }
        return matches.map { it.second }.distinct().singleOrNull()
    }

    private fun matchesHundredBefore(text: String, index: Int): Boolean {
        val prefix = text.substring(0, index)
        val hundredTokens = listOf("مائة", "مئة", "مائه", "مئه")
        val lastHundredStart = hundredTokens
            .map { prefix.lastIndexOf(it) }
            .maxOrNull()
            ?: -1
        if (lastHundredStart < 0) return false
        val lastHundredToken = hundredTokens.first { prefix.lastIndexOf(it) == lastHundredStart }
        val textBetweenHundredAndRepetition = prefix.substring(lastHundredStart + lastHundredToken.length)
        // A later "أو مرة" is a separate alternative, not the unit attached to "مائة".
        return !textBetweenHundredAndRepetition.contains("او")
    }

    private fun unresolvedRepetition(
        sourceText: String,
        ijtihadiCount: Int? = null,
        sourceIjtihadiTextAr: String? = null
    ) = RepetitionDefinition(
        defaultCount = null,
        selectionPolicy = CountSelectionPolicy.EDITORIAL_REVIEW_REQUIRED,
        noteAr = sourceText,
        sourceTextAr = sourceText,
        ijtihadiCount = ijtihadiCount,
        sourceIjtihadiTextAr = sourceIjtihadiTextAr
    )

    private fun requireKeys(
        obj: JSONObject,
        expected: Set<String>,
        path: String,
        optional: Set<String> = emptySet()
    ) {
        val actual = mutableSetOf<String>()
        val iterator = obj.keys()
        while (iterator.hasNext()) actual += iterator.next()
        require(actual.containsAll(expected) && actual.all { it in expected || it in optional }) {
            "$path يحتوي حقولًا غير متوقعة أو يفتقد حقولًا مطلوبة."
        }
    }

    private fun positiveInt(value: Any, path: String): Int {
        require(value is Int || value is Long) { "$path يجب أن يكون عددًا صحيحًا." }
        val number = (value as Number).toLong()
        require(number >= 1L && number <= Int.MAX_VALUE.toLong()) { "$path يجب أن يكون موجبًا." }
        return number.toInt()
    }

    private fun nonBlank(value: Any, path: String): String {
        require(value is String && value.isNotBlank()) { "$path يجب أن يكون نصًا غير فارغ." }
        return value
    }
}
