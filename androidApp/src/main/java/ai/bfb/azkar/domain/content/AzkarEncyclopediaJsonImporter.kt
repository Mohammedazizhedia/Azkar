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
        root.has("sheets") && root.has("total") && !root.has("schemaVersion")
    }.getOrDefault(false)

    fun importDraft(json: String, batchId: String): ContentPackage {
        require(batchId.matches(Regex("^[a-z0-9][a-z0-9._-]*$"))) { "معرّف دفعة الاستيراد غير صالح." }
        val root = JSONObject(json)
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
                    requireKeys(item, setOf("id", "text", "count", "benefit", "source"), itemPath, setOf("editorialStatus", "ijtihadiCount", "sourceIjtihadiTextAr"))
                    val sourceItemId = positiveInt(item.get("id"), "$itemPath.id")
                    require(sectionItemIds.add(sourceItemId)) {
                        "رقم العنصر $sourceItemId مكرر داخل قسم $title."
                    }
                    val body = nonBlank(item.get("text"), "$itemPath.text")
                    val countText = nonBlank(item.get("count"), "$itemPath.count")
                    val benefit = nonBlank(item.get("benefit"), "$itemPath.benefit")
                    val source = nonBlank(item.get("source"), "$itemPath.source")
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

    internal fun parseRepetition(
        sourceText: String,
        explicitIjtihadiCount: Int? = null,
        sourceIjtihadiTextAr: String? = null
    ): RepetitionDefinition {
        // User policy: initialize from the source default only for 4, 7, or 100; otherwise 7.
        // Any workbook-supplied ijtihadi value is retained as audit text, not used as the active value.
        val ijtihadi = suggestedIjtihadiCount(extractSimpleCount(sourceText))
        val preservedIjtihadiText = sourceIjtihadiTextAr ?: explicitIjtihadiCount?.toString()
        val numericSourceCount = sourceText.trim()
            .replace('٠', '0').replace('١', '1').replace('٢', '2').replace('٣', '3')
            .replace('٤', '4').replace('٥', '5').replace('٦', '6').replace('٧', '7')
            .replace('٨', '8').replace('٩', '9')
            .toIntOrNull()?.takeIf { it in 1..100_000 }
        if (numericSourceCount != null) {
            return RepetitionDefinition(
                defaultCount = numericSourceCount,
                selectionPolicy = CountSelectionPolicy.FIXED,
                noteAr = sourceText,
                sourceTextAr = sourceText,
                ijtihadiCount = suggestedIjtihadiCount(numericSourceCount),
                sourceIjtihadiTextAr = preservedIjtihadiText
            )
        }
        if (Regex("عَدَدٌ مَفْتُوحٌ|يُكْثِرُ|حَسَبَ التَّيَسُّرِ|يُكَرِّرُهَا|مَا تَيَسَّرَ|أَوْ أَكْثَرَ|أَوْ مَا تَيَسَّرَ|أُسْبُوعِيًّا").containsMatchIn(sourceText)) {
            return unresolvedRepetition(sourceText, ijtihadi, preservedIjtihadiText)
        }

        val patterns = listOf(
            "مِائَة" to 100,
            "عَشْر" to 10,
            "سَبْع" to 7,
            "أَرْبَع" to 4,
            "ثَلَاث" to 3,
            "مَرَّة" to 1
        )
        val matches = patterns.flatMap { (token, value) ->
            Regex(Regex.escape(token)).findAll(sourceText).map { CountToken(it.range.first, value) }.toList()
        }.sortedBy { it.index }
            .filter { token ->
                !(token.value == 1 && matchesHundredBefore(sourceText, token.index))
            }
        val values = matches.map { it.value }.distinct()

        if (sourceText.contains("أَوْ") && values.size > 1) {
            val optionsFollowSourceOrder = matches.drop(1).indices.all { index ->
                val start = matches[index].index
                val end = matches[index + 1].index
                sourceText.substring(start, end).contains("أَوْ")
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

    private fun extractSimpleCount(sourceText: String): Int? {
        val tokens = listOf("مِائَة" to 100, "عَشْر" to 10, "سَبْع" to 7, "أَرْبَع" to 4, "ثَلَاث" to 3, "مَرَّة" to 1)
        val matches = tokens.flatMap { (token, value) -> Regex(Regex.escape(token)).findAll(sourceText).map { it.range.first to value }.toList() }.sortedBy { it.first }
            .filter { (index, value) -> value != 1 || !matchesHundredBefore(sourceText, index) }
        val values = matches.map { it.second }.distinct()
        return values.singleOrNull()
    }

    private fun matchesHundredBefore(text: String, index: Int): Boolean {
        val start = (index - 16).coerceAtLeast(0)
        return text.substring(start, index).contains("مِائَة")
    }

    private fun unresolvedRepetition(
        sourceText: String,
        ijtihadiCount: Int = suggestedIjtihadiCount(null),
        sourceIjtihadiTextAr: String? = null
    ) = RepetitionDefinition(
        defaultCount = null,
        selectionPolicy = CountSelectionPolicy.EDITORIAL_REVIEW_REQUIRED,
        noteAr = sourceText,
        sourceTextAr = sourceText,
        ijtihadiCount = ijtihadiCount,
        sourceIjtihadiTextAr = preservedIjtihadiText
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
