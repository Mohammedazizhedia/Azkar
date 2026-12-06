package ai.bfb.azkar.domain.content

import java.text.Normalizer
import java.time.Instant

/** Safe, bounded CSV intake for the Arabic adhkar schema and Azkar's own CSV export. */
object AdhkarCsvImporter {
    fun importDraft(csv: String, batchId: String, submittedAt: String = Instant.now().toString()): ContentPackage {
        require(csv.toByteArray(Charsets.UTF_8).size <= 5 * 1024 * 1024) { "CSV file exceeds 5 MiB" }
        val rows = parseCsv(csv)
        require(rows.size >= 2) { "CSV must include a header and at least one dhikr row" }
        val headers = rows.first().map { it.removePrefix("\uFEFF").trim().lowercase() }
        fun column(vararg names: String): Int? = headers.indexOfFirst { it in names }.takeIf { it >= 0 }
        val titleIndex = column("titlear", "title", "name", "arabic name", "اسم الذكر", "الذكر")
        val textIndex = column("bodyar", "text", "dhikr", "arabic text", "نص الذكر", "النص")
        require(titleIndex != null && textIndex != null) { "CSV needs title/name and text/bodyAr columns" }
        val idIndex = column("id")
        val virtueIndex = column("virtuear", "virtue", "فضل", "الفضل")
        val referenceIndex = column("referencetext", "reference", "source", "المصدر", "المرجع")
        val groupIndex = column("group", "groupname", "collection", "category", "المجموعة", "القسم", "مجموعة الأذكار", "قسم الأذكار")
        val targetIndex = column("target", "defaultcount", "repetition", "count", "التكرار", "العدد")
        val optionsIndex = column("options", "خيارات التكرار")
        val timingIndex = column("timingnotear", "timing", "التوقيت")
        val canonical = mutableListOf<DhikrContent>()
        val placements = mutableListOf<DhikrPlacement>()
        val usedIds = mutableSetOf<String>()
        val positions = mutableMapOf<DhikrCollection, Int>()
        rows.drop(1).forEachIndexed { rowIndex, row ->
            fun rawCell(index: Int?): String = index?.let { row.getOrNull(it).orEmpty() }.orEmpty()
            fun cell(index: Int?): String = rawCell(index).trim()
            val title = cell(titleIndex)
            val body = rawCell(textIndex)
            if (title.isBlank() && body.isBlank()) return@forEachIndexed
            require(title.isNotBlank() && body.isNotBlank()) { "CSV row ${rowIndex + 2}: title and text are required" }
            val proposedId = slug(cell(idIndex).ifBlank { "imported-dhikr-${rowIndex + 1}" })
            var id = proposedId
            var suffix = 2
            while (!usedIds.add(id)) {
                id = "${proposedId.take(48)}-$suffix"
                suffix++
            }
            val group = collection(cell(groupIndex))
            val rawTarget = cell(targetIndex)
            val parsedTarget = parsePositiveCount(rawTarget)
            val options = cell(optionsIndex).split(';', '|').mapNotNull { parsePositiveCount(it.trim()) }.distinct()
            // An ambiguous source count must not become an invented numeric default.
            // Keep null until editorial review; selectable alternatives may still supply a valid default.
            val target = parsedTarget
            val default = if (options.isNotEmpty()) target?.takeIf { it in options } ?: options.first() else target
            canonical += DhikrContent(
                id = id,
                titleAr = title,
                bodyAr = body,
                virtueAr = cell(virtueIndex).ifBlank { null },
                referenceText = cell(referenceIndex).ifBlank { null },
                editorialStatus = EditorialStatus.USER_SUBMITTED_UNVERIFIED,
                provenance = ContentProvenance(ProvenanceKind.USER_FILE, batchId, "CSV row ${rowIndex + 2}", submittedAt)
            )
            val position = (positions[group] ?: 0) + 1
            positions[group] = position
            placements += DhikrPlacement(
                id = id,
                dhikrId = id,
                collection = group,
                position = position,
                repetition = if (options.isEmpty()) {
                    val needsReview = rawTarget.isNotBlank() && parsedTarget == null
                    RepetitionDefinition(
                        defaultCount = default,
                        selectionPolicy = if (needsReview) CountSelectionPolicy.EDITORIAL_REVIEW_REQUIRED else CountSelectionPolicy.FIXED,
                        noteAr = rawTarget.ifBlank { null },
                        sourceTextAr = rawTarget.ifBlank { null }
                    )
                } else {
                    val validOptions = (options + default).distinct()
                    RepetitionDefinition(default, validOptions, CountSelectionPolicy.USER_SELECTABLE, noteAr = rawTarget.ifBlank { null }, sourceTextAr = rawTarget.ifBlank { null })
                },
                timingNoteAr = cell(timingIndex).ifBlank { null }
            )
        }
        require(canonical.isNotEmpty()) { "CSV contains no usable dhikr records" }
        return ContentPackage(
            schemaVersion = ContentPackage.CURRENT_SCHEMA_VERSION,
            contentVersion = "csv-import-v1",
            batch = ContentBatch(
                id = slug(batchId),
                revision = 1,
                status = BatchStatus.DRAFT,
                sourceDescription = "Imported from user CSV; content is unverified",
                submittedAt = submittedAt,
                changeSummary = "Imported ${canonical.size} dhikr records from CSV"
            ),
            dhikr = canonical,
            placements = placements
        )
    }

    private fun parsePositiveCount(value: String): Int? {
        val normalized = value.trim()
            .replace('٠', '0').replace('١', '1').replace('٢', '2').replace('٣', '3')
            .replace('٤', '4').replace('٥', '5').replace('٦', '6').replace('٧', '7')
            .replace('٨', '8').replace('٩', '9')
            .replace('۰', '0').replace('۱', '1').replace('۲', '2').replace('۳', '3')
            .replace('۴', '4').replace('۵', '5').replace('۶', '6').replace('۷', '7')
            .replace('۸', '8').replace('۹', '9')
        return normalized.toIntOrNull()?.takeIf { it > 0 }
    }

    private fun collection(value: String): DhikrCollection = when (value.trim().lowercase()) {
        "morning", "أذكار الصباح", "الصباح" -> DhikrCollection.MORNING
        "evening", "أذكار المساء", "المساء" -> DhikrCollection.EVENING
        "after_prayer", "after prayer", "أذكار بعد الصلاة", "بعد الصلاة" -> DhikrCollection.AFTER_PRAYER
        else -> DhikrCollection.GENERAL
    }

    private fun slug(value: String): String {
        val ascii = Normalizer.normalize(value.lowercase(), Normalizer.Form.NFD)
            .replace(Regex("[^a-z0-9._-]"), "-")
            .replace(Regex("-+"), "-").trim('-')
        return (ascii.ifBlank { "imported-item" }).take(64).let {
            if (it.firstOrNull()?.isLetterOrDigit() == true) it else "item-$it"
        }
    }

    private fun parseCsv(source: String): List<List<String>> {
        val rows = mutableListOf<List<String>>()
        var row = mutableListOf<String>()
        val field = StringBuilder()
        var quoted = false
        var closedQuote = false
        var index = 0

        fun finishField() {
            row += field.toString()
            field.setLength(0)
            closedQuote = false
        }

        fun finishRow() {
            finishField()
            if (row.any { it.isNotBlank() }) rows += row
            row = mutableListOf()
        }

        while (index < source.length) {
            val ch = source[index]
            when {
                quoted && ch == '"' && source.getOrNull(index + 1) == '"' -> {
                    field.append('"')
                    index++
                }
                quoted && ch == '"' -> {
                    quoted = false
                    closedQuote = true
                }
                quoted -> field.append(ch)
                closedQuote && ch == ',' -> finishField()
                closedQuote && (ch == '\\n' || ch == '\\r') -> {
                    finishRow()
                    if (ch == '\\r' && source.getOrNull(index + 1) == '\\n') index++
                }
                closedQuote && ch.isWhitespace() -> Unit
                closedQuote -> throw IllegalArgumentException("CSV contains characters after a closing quote")
                ch == ',' -> finishField()
                ch == '\\n' || ch == '\\r' -> {
                    finishRow()
                    if (ch == '\\r' && source.getOrNull(index + 1) == '\\n') index++
                }
                ch == '"' && field.isEmpty() -> quoted = true
                ch == '"' -> throw IllegalArgumentException("CSV contains a quote inside an unquoted field")
                else -> field.append(ch)
            }
            index++
        }
        require(!quoted) { "CSV contains an unclosed quoted field" }
        finishField()
        if (row.any { it.isNotBlank() }) rows += row
        return rows
    }
}
