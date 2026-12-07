package ai.bfb.azkar.domain.content

import java.security.MessageDigest

/**
 * Combines independently imported source packages without changing canonical source text.
 * Exact body matches share one canonical record; every source placement remains distinct.
 * Existing primary IDs are retained so existing counter personalization keys remain stable.
 */
object ContentPackageMerger {
    fun mergeDrafts(
        primary: ContentPackage,
        secondary: ContentPackage,
        batchId: String,
        contentVersion: String = "encyclopedia-merged-draft-1.0.0",
        submittedAt: String = "2026-12-07"
    ): ContentPackage {
        require(batchId.matches(Regex("^[a-z0-9][a-z0-9._-]*$"))) { "معرّف دفعة الدمج غير صالح." }
        require(primary.batch.status != BatchStatus.APPROVED && secondary.batch.status != BatchStatus.APPROVED) {
            "لا يجوز دمج حزمة معتمدة تلقائيًا؛ أنشئ مراجعة مستقلة أولاً."
        }

        val canonical = linkedMapOf<String, DhikrContent>()
        val canonicalIdByBody = linkedMapOf<String, String>()
        val usedIds = mutableSetOf<String>()

        primary.dhikr.forEach { item ->
            canonical[item.id] = item
            canonicalIdByBody[item.bodyAr] = item.id
            usedIds += item.id
        }

        val secondaryIdMap = mutableMapOf<String, String>()
        secondary.dhikr.forEach { item ->
            val existingId = canonicalIdByBody[item.bodyAr]
            if (existingId != null) {
                secondaryIdMap[item.id] = existingId
                val existing = canonical.getValue(existingId)
                canonical[existingId] = existing.copy(
                    virtueAr = mergeText(existing.virtueAr, item.virtueAr),
                    referenceText = mergeText(existing.referenceText, item.referenceText),
                    narrator = mergeText(existing.narrator, item.narrator),
                    hadithGrade = mergeText(existing.hadithGrade, item.hadithGrade),
                    editorialStatus = conservativeStatus(existing.editorialStatus, item.editorialStatus),
                    provenance = existing.provenance.copy(
                        sourceLocator = mergeText(existing.provenance.sourceLocator, item.provenance.sourceLocator)
                    )
                )
            } else {
                val stableId = if (item.id !in usedIds) item.id else "${item.id}-${shortHash(item.bodyAr)}"
                require(stableId.matches(Regex("^[a-z0-9][a-z0-9._-]*$"))) {
                    "معرّف المحتوى غير صالح أثناء الدمج: $stableId"
                }
                val copied = item.copy(
                    id = stableId,
                    provenance = item.provenance.copy(batchId = batchId)
                )
                canonical[stableId] = copied
                canonicalIdByBody[item.bodyAr] = stableId
                secondaryIdMap[item.id] = stableId
                usedIds += stableId
            }
        }

        val placements = primary.placements.toMutableList()
        val usedPlacementIds = placements.mapTo(mutableSetOf()) { it.id }
        val maxPositionBySection = mutableMapOf<String, Int>()
        placements.forEach { placement ->
            val key = placement.sectionId ?: "collection:${placement.collection.name}"
            maxPositionBySection[key] = maxOf(maxPositionBySection[key] ?: 0, placement.position)
        }

        secondary.placements.forEach { placement ->
            val sectionKey = placement.sectionId ?: "collection:${placement.collection.name}"
            val nextId = "merged-${shortHash(secondary.batch.id)}-${placement.id}"
            require(nextId !in usedPlacementIds) { "معرّف موضع مكرر أثناء الدمج: $nextId" }
            val offset = maxPositionBySection[sectionKey] ?: 0
            placements += placement.copy(
                id = nextId,
                dhikrId = secondaryIdMap[placement.dhikrId]
                    ?: error("موضع يشير إلى ذكر غير موجود في الحزمة الثانية: ${placement.dhikrId}"),
                position = offset + placement.position
            )
            usedPlacementIds += nextId
            maxPositionBySection[sectionKey] = offset + placement.position
        }

        return ContentPackage(
            schemaVersion = ContentPackage.CURRENT_SCHEMA_VERSION,
            contentVersion = contentVersion,
            batch = ContentBatch(
                id = batchId,
                revision = 1,
                status = BatchStatus.DRAFT,
                sourceDescription = "دمج مسودتين مستوردتين مع حفظ النصوص الأصلية ومواضع الأقسام والمراجع؛ لم يتم اعتماد المحتوى دينيًا.",
                submittedAt = submittedAt,
                changeSummary = "دمج ${primary.dhikr.size} و${secondary.dhikr.size} سجلًا؛ ${canonical.size} نصًا قانونيًا بعد إزالة التطابق الحرفي، مع حفظ ${placements.size} موضعًا."
            ),
            dhikr = canonical.values.toList(),
            placements = placements
        )
    }

    private fun mergeText(first: String?, second: String?): String? {
        val values = listOfNotNull(first?.takeIf(String::isNotBlank), second?.takeIf(String::isNotBlank)).distinct()
        return values.takeIf { it.isNotEmpty() }?.joinToString("\n—\n")
    }

    private fun conservativeStatus(first: EditorialStatus, second: EditorialStatus): EditorialStatus {
        val priority = listOf(
            EditorialStatus.REJECTED,
            EditorialStatus.USER_SUBMITTED_UNVERIFIED,
            EditorialStatus.UNDER_REVIEW,
            EditorialStatus.IJTIHAD,
            EditorialStatus.VERIFIED
        )
        return priority.first { it == first || it == second }
    }

    private fun shortHash(value: String): String =
        MessageDigest.getInstance("SHA-256").digest(value.toByteArray(Charsets.UTF_8))
            .take(6).joinToString("") { "%02x".format(it) }
}
