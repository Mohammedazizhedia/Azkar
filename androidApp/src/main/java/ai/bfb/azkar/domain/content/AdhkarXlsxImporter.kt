package ai.bfb.azkar.domain.content

import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.security.MessageDigest
import java.util.zip.ZipInputStream
import javax.xml.parsers.DocumentBuilderFactory
import org.w3c.dom.Element

/**
 * Bounded, formula-rejecting XLSX reader for multi-sheet adhkar workbooks.
 * It reads cached cell values only and never evaluates workbook formulas or macros.
 */
object AdhkarXlsxImporter {
    private const val MAX_ARCHIVE_BYTES = 10 * 1024 * 1024
    private const val MAX_UNCOMPRESSED_BYTES = 30 * 1024 * 1024
    private const val MAX_ENTRIES = 2000
    private const val MAX_ROWS = 10000
    // XLSX's native worksheet column ceiling; section taxonomy is not capped at 26 or 64.
    private const val MAX_COLUMNS = 16_384
    private const val MAX_DENSE_CELLS = 500_000
    private const val MAX_CELL_LENGTH = 10000

    fun importDraft(bytes: ByteArray, batchId: String, submittedAt: String = java.time.Instant.now().toString()): ContentPackage {
        require(bytes.isNotEmpty() && bytes.size <= MAX_ARCHIVE_BYTES) { "XLSX file must be between 1 byte and 10 MiB" }
        val entries = readEntries(bytes)
        val sharedStrings = entries["xl/sharedStrings.xml"]?.let(::parseSharedStrings).orEmpty()
        val worksheets = workbookWorksheets(entries)
        val consolidatedSheet = worksheets.firstOrNull { normalizeHeader(it.name).contains("الشيت المجمع") || normalizeHeader(it.name).contains("مجمع شامل") }
        if (consolidatedSheet != null && hasConsolidatedMembershipColumns(entries, sharedStrings, consolidatedSheet)) {
            return importConsolidatedWorkbook(entries, sharedStrings, worksheets, consolidatedSheet, batchId, submittedAt)
        }
        val canonicalByBody = linkedMapOf<String, DhikrContent>()
        val placements = mutableListOf<DhikrPlacement>()
        val acceptedSheets = mutableListOf<String>()
        val excludedNonDhikrSheets = mutableListOf<String>()
        var totalRows = 0

        worksheets.forEachIndexed { sheetIndex, sheet ->
            // Index, consolidated and taxonomy sheets are intentionally excluded:
            // category sheets are the placement source; the consolidated sheet is not imported twice.
            val normalizedName = normalizeHeader(sheet.name)
            if (listOf("فهرس", "الشيت المجمع", "مجمع شامل", "خريطة تطوير").any(normalizedName::contains)) {
                return@forEachIndexed
            }
            if (normalizedName.contains("خصائص التطبيق")) {
                excludedNonDhikrSheets += sheet.name
                return@forEachIndexed
            }
            val xml = entries[sheet.path]
                ?: throw IllegalArgumentException("ورقة «${sheet.name}» غير موجودة داخل ملف XLSX")
            val rows = try {
                parseWorksheetWithNumbers(xml, sharedStrings)
            } catch (cause: Exception) {
                throw IllegalArgumentException(
                    "تعذرت قراءة ورقة «${sheet.name}»: ${cause.message ?: "بنية XML غير صالحة"}",
                    cause
                )
            }
            // V10-style workbooks place a title row above the actual header row.
            val headerIndex = rows.indexOfFirst { (_, row) ->
                row.map(::normalizeHeader).any { it in setOf("الذكر", "نص الذكر", "النص", "bodyar", "text", "dhikr", "arabic text") }
            }
            if (headerIndex < 0) {
                throw IllegalArgumentException(
                    "لم يتم العثور على صف عناوين واضح في ورقة «${sheet.name}». " +
                        "تأكد من وجود عمود الذكر وأعمدة العدد أو الفائدة أو المصدر."
                )
            }
            val headers = rows[headerIndex].second.map(::normalizeHeader)
            fun column(vararg aliases: String): Int? {
                val normalizedAliases = aliases.map(::normalizeHeader).toSet()
                return headers.indexOfFirst { it in normalizedAliases }.takeIf { it >= 0 }
            }
            val bodyIndex = column("الذكر", "نص الذكر", "النص", "bodyAr", "text", "dhikr", "arabic text")
                ?: return@forEachIndexed
            val titleIndex = column("اسم الذكر", "العنوان", "titleAr", "title", "name")
            val serialIndex = column("مسلسل", "م", "رقم", "id")
            val groupIndex = column("group", "collection", "category", "المجموعة", "القسم")
            val countIndex = column(
                "عدد المرات", "العدد", "التكرار", "count", "target", "defaultCount",
                "الأعداد الافتراضية", "العدد الافتراضي"
            )
            val ijtihadiIndex = column("الأعداد الاجتهادية", "العدد الاجتهادي", "ijtihadiCount")
            val benefitIndex = column("الفائدة", "الفضل", "benefit", "virtue", "virtueAr")
            val sourceIndex = column("السند", "المصدر", "المرجع", "source", "reference", "referenceText")
            val statusIndex = column("التوثيق", "حالة التوثيق", "درجة الحديث", "hadithGrade")
            val noteIndex = column("ملاحظة التوثيق", "ملاحظات", "ملاحظة", "editorial note")
            val timingIndex = column("متى يقال", "متى يقال الذكر", "وقت الذكر", "المناسبة", "مناسبة الذكر", "when to say", "timing", "occasion", "timingNoteAr")
            if (countIndex == null && benefitIndex == null && sourceIndex == null) {
                throw IllegalArgumentException(
                    "ورقة «${sheet.name}» لا تحتوي على أي عمود بيانات أساسي: العدد أو الفائدة أو المصدر."
                )
            }

            val inferredSectionLabel = rows.drop(headerIndex + 1).mapNotNull { (_, row) -> row.getOrNull(groupIndex ?: -1)?.takeIf { it.isNotBlank() } }.firstOrNull()
            val sectionLabel = sheet.name.takeUnless { normalizeHeader(it).startsWith("sheet") } ?: inferredSectionLabel ?: "قسم ${sheetIndex + 1}"
            val sectionId = "xlsx-section-${stableHash(sectionLabel)}"
            val sectionHash = stableHash(sectionLabel)
            val collection = when (normalizeHeader(sectionLabel)) {
                normalizeHeader("أذكار الصباح"), normalizeHeader("morning") -> DhikrCollection.MORNING
                normalizeHeader("أذكار المساء"), normalizeHeader("evening") -> DhikrCollection.EVENING
                normalizeHeader("أذكار الصلاة"), normalizeHeader("after prayer") -> DhikrCollection.AFTER_PRAYER
                else -> DhikrCollection.GENERAL
            }
            var subgroupTitle: String? = null
            var position = 0
            rows.drop(headerIndex + 1).forEach { (rowNumber, row) ->
                fun cell(index: Int?): String = index?.let { row.getOrNull(it).orEmpty() }.orEmpty().trim()
                val body = row.getOrNull(bodyIndex).orEmpty()
                if (body.isBlank()) {
                    // Section worksheets use standalone rows for subgroup headings (usually column B).
                    val heading = row.take(bodyIndex).asReversed()
                        .firstOrNull { value -> value.isNotBlank() && value.toIntOrNull() == null }
                        ?.trim()
                    if (!heading.isNullOrBlank() && !heading.equals(sectionLabel, ignoreCase = true) &&
                        !(normalizeHeader(sectionLabel).startsWith("مقترح") && normalizeHeader(heading).startsWith("مقترح"))) {
                        subgroupTitle = heading
                    }
                    return@forEach
                }

                val serial = cell(serialIndex).toIntOrNull()?.takeIf { it >= 1 } ?: rowNumber
                val rawCount = cell(countIndex)
                val rawIjtihadi = cell(ijtihadiIndex)
                val benefit = cell(benefitIndex).ifBlank { null }
                val source = cell(sourceIndex)
                val statusText = cell(statusIndex)
                val note = cell(noteIndex)
                val timingNote = cell(timingIndex).ifBlank { null }
                val reference = buildList {
                    if (source.isNotBlank()) add("السند/المصدر: $source")
                    if (statusText.isNotBlank()) add("حالة التوثيق كما وردت في الملف: $statusText")
                    if (note.isNotBlank()) add("ملاحظة التوثيق كما وردت في الملف: $note")
                    if (rawIjtihadi.isNotBlank()) add("العدد الاجتهادي الأصلي في الملف: $rawIjtihadi")
                }.joinToString("\n").ifBlank { null }
                val title = cell(titleIndex).ifBlank { "ذكر" }
                val editorialStatus = editorialStatusFromSource(statusText)
                val canonicalId = "xlsx-dhikr-${stableHash(body)}"
                val locator = "${sheet.name}!row $rowNumber"
                val existing = canonicalByBody[body]
                if (existing == null) {
                    canonicalByBody[body] = DhikrContent(
                        id = canonicalId,
                        titleAr = title,
                        bodyAr = body,
                        virtueAr = benefit,
                        referenceText = reference,
                        hadithGrade = statusText.ifBlank { null },
                        editorialStatus = editorialStatus,
                        provenance = ContentProvenance(
                            ProvenanceKind.USER_FILE,
                            safeBatchId(batchId),
                            locator,
                            submittedAt
                        )
                    )
                } else {
                    canonicalByBody[body] = existing.copy(
                        virtueAr = mergeSourceText(existing.virtueAr, benefit),
                        referenceText = mergeSourceText(existing.referenceText, reference),
                        hadithGrade = mergeSourceText(existing.hadithGrade, statusText.ifBlank { null }),
                        editorialStatus = if (existing.editorialStatus == editorialStatus) existing.editorialStatus
                            else EditorialStatus.USER_SUBMITTED_UNVERIFIED,
                        provenance = existing.provenance.copy(
                            sourceLocator = mergeSourceText(existing.provenance.sourceLocator, locator)
                        )
                    )
                }

                val placementId = "xlsx-placement-$sectionHash-$rowNumber"
                val subgroupId = subgroupTitle?.let { "xlsx-subgroup-${stableHash("$sectionId|$it")}" }
                placements += DhikrPlacement(
                    id = placementId,
                    dhikrId = canonicalId,
                    collection = collection,
                    position = ++position,
                    repetition = parseReviewedRepetition(
                        sourceText = rawCount.ifBlank { "عدد غير محدد في المصدر" },
                        sourceIjtihadiTextAr = rawIjtihadi.ifBlank { null },
                        editorialStatusText = statusText
                    ),
                    sectionId = sectionId,
                    sectionTitleAr = sectionLabel,
                    subgroupId = subgroupId,
                    subgroupTitleAr = subgroupTitle,
                    timingNoteAr = timingNote,
                    sourceItemId = serial
                )
                totalRows++
            }
            if (position == 0) {
                throw IllegalArgumentException(
                    "ورقة «${sheet.name}» تحتوي على عناوين دون أي أذكار قابلة للاستيراد."
                )
            }
            acceptedSheets += sectionLabel
        }

        require(placements.isNotEmpty()) {
            "لم يتم العثور على أوراق أذكار قابلة للاستيراد. يجب أن تحتوي الورقة على عمود الذكر مع العدد أو الفائدة أو المصدر."
        }
        return ContentPackage(
            schemaVersion = ContentPackage.CURRENT_SCHEMA_VERSION,
            contentVersion = "xlsx-workbook-v3",
            batch = ContentBatch(
                id = safeBatchId(batchId),
                revision = 1,
                status = BatchStatus.DRAFT,
                sourceDescription = "XLSX workbook import; worksheets: ${acceptedSheets.joinToString("، ")}; non-dhikr planning sheets excluded: ${excludedNonDhikrSheets.joinToString("، ")}; source status retained",
                submittedAt = submittedAt,
                changeSummary = "Imported $totalRows placements across ${acceptedSheets.size} sections; deduplicated to ${canonicalByBody.size} exact-text canonical records; excluded non-dhikr sheets: ${excludedNonDhikrSheets.size}"
            ),
            dhikr = canonicalByBody.values.toList(),
            placements = placements
        )
    }

    private fun hasConsolidatedMembershipColumns(
        entries: Map<String, ByteArray>,
        sharedStrings: List<String>,
        sheet: WorkbookSheet
    ): Boolean {
        val xml = entries[sheet.path] ?: return false
        val rows = parseWorksheetWithNumbers(xml, sharedStrings)
        val headerIndex = rows.indexOfFirst { (_, row) ->
            row.map(::normalizeHeader).any { it in setOf("الذكر", "نص الذكر", "النص", "bodyar", "text", "dhikr") }
        }
        if (headerIndex < 0) return false
        val headers = rows[headerIndex].second
        fun column(vararg aliases: String): Int? {
            val normalizedAliases = aliases.map(::normalizeHeader).toSet()
            return headers.map(::normalizeHeader).indexOfFirst { it in normalizedAliases }.takeIf { it >= 0 }
        }
        val metadataEnd = listOfNotNull(
            column("مسلسل", "م", "رقم", "id"),
            column("الذكر", "نص الذكر", "النص", "bodyAr", "text", "dhikr"),
            column("الأعداد الافتراضية", "العدد الافتراضي", "عدد المرات", "count", "defaultCount"),
            column("الأعداد الاجتهادية", "العدد الاجتهادي", "ijtihadiCount"),
            column("الفائدة", "الفضل", "benefit", "virtue"),
            column("السند", "المصدر", "المرجع", "source", "reference"),
            column("التوثيق", "حالة التوثيق", "hadithGrade"),
            column("ملاحظة التوثيق", "ملاحظات", "ملاحظة", "editorial note")
        ).maxOrNull() ?: return false
        return headers.mapIndexedNotNull { index, raw ->
            val normalized = normalizeHeader(raw)
            if (index > metadataEnd && raw.isNotBlank() &&
                !normalized.contains("الاقسام") && !normalized.contains("نص") && !normalized.contains("خصائص التطبيق")) raw else null
        }.isNotEmpty()
    }

    private data class SectionRowMetadata(
        val rowNumber: Int,
        val serial: Int?,
        val rawCount: String,
        val rawIjtihadi: String,
        val subgroupTitle: String?,
        val statusText: String
    )

    private data class ConsolidatedPlacementCandidate(
        val body: String,
        val canonicalId: String,
        val aggregateRowNumber: Int,
        val aggregateSerial: Int?,
        val aggregateCount: String,
        val aggregateIjtihadi: String,
        val aggregateStatusText: String
    )

    private fun importConsolidatedWorkbook(
        entries: Map<String, ByteArray>,
        sharedStrings: List<String>,
        worksheets: List<WorkbookSheet>,
        consolidatedSheet: WorkbookSheet,
        batchId: String,
        submittedAt: String
    ): ContentPackage {
        val xml = entries[consolidatedSheet.path] ?: error("ورقة المحتوى المجمّع غير موجودة داخل ملف XLSX")
        val rows = parseWorksheetWithNumbers(xml, sharedStrings)
        val headerIndex = rows.indexOfFirst { (_, row) ->
            row.map(::normalizeHeader).any { it in setOf("الذكر", "نص الذكر", "النص", "bodyar", "text", "dhikr") }
        }
        require(headerIndex >= 0) { "لم يتم العثور على صف عناوين واضح في الشيت المجمع." }
        val rawHeaders = rows[headerIndex].second
        val headers = rawHeaders.map(::normalizeHeader)
        fun column(vararg aliases: String): Int? {
            val normalizedAliases = aliases.map(::normalizeHeader).toSet()
            return headers.indexOfFirst { it in normalizedAliases }.takeIf { it >= 0 }
        }
        val serialIndex = column("مسلسل", "م", "رقم", "id")
        val bodyIndex = column("الذكر", "نص الذكر", "النص", "bodyAr", "text", "dhikr")
            ?: error("عمود نص الذكر غير موجود في الشيت المجمع.")
        val countIndex = column("الأعداد الافتراضية", "العدد الافتراضي", "عدد المرات", "count", "defaultCount")
        val ijtihadiIndex = column("الأعداد الاجتهادية", "العدد الاجتهادي", "ijtihadiCount")
        val benefitIndex = column("الفائدة", "الفضل", "benefit", "virtue")
        val sourceIndex = column("السند", "المصدر", "المرجع", "source", "reference")
        val statusIndex = column("التوثيق", "حالة التوثيق", "hadithGrade")
        val noteIndex = column("ملاحظة التوثيق", "ملاحظات", "ملاحظة", "editorial note")
        val lastMetadataColumn = listOfNotNull(
            serialIndex, bodyIndex, countIndex, ijtihadiIndex, benefitIndex, sourceIndex, statusIndex, noteIndex
        ).maxOrNull() ?: bodyIndex
        val sectionColumns = rawHeaders.mapIndexedNotNull { index, rawName ->
            val name = rawName.trim()
            val normalized = normalizeHeader(name)
            if (index > lastMetadataColumn && name.isNotBlank() && !normalized.contains("الاقسام") &&
                !normalized.contains("نص") && !normalized.contains("خصائص التطبيق") && !normalized.startsWith("مقترح")) index to name else null
        }
        require(sectionColumns.isNotEmpty()) { "لم يتم العثور على أعمدة الأقسام في الشيت المجمع." }

        val sectionMetadata = sectionColumns.associate { (_, sectionName) ->
            val sectionSheet = worksheets.firstOrNull { normalizeHeader(it.name) == normalizeHeader(sectionName) }
            sectionName to if (sectionSheet == null) emptyMap() else readSectionMetadata(
                entries, sharedStrings, sectionSheet, sectionName
            )
        }
        val canonicalByBody = linkedMapOf<String, DhikrContent>()
        val candidatesBySection = sectionColumns.associate { it.second to linkedMapOf<String, ConsolidatedPlacementCandidate>() }
        val excludedNonDhikrSections = rawHeaders.map { it.trim() }.filter {
            it.isNotBlank() && (normalizeHeader(it).contains("خصائص التطبيق") || normalizeHeader(it).startsWith("مقترح"))
        }.toMutableSet()
        var featureOnlyRows = 0

        rows.drop(headerIndex + 1).forEach { (rowNumber, row) ->
            fun cell(index: Int?): String = index?.let { row.getOrNull(it).orEmpty() }.orEmpty().trim()
            val body = row.getOrNull(bodyIndex).orEmpty()
            if (body.isBlank()) return@forEach
            val selectedSections = sectionColumns.filter { (index, _) -> isMembershipSelected(row.getOrNull(index).orEmpty()) }
                .map { it.second }
            if (selectedSections.isEmpty()) return@forEach
            val dhikrSections = selectedSections.filterNot { normalizeHeader(it).contains("خصائص التطبيق") || normalizeHeader(it).startsWith("مقترح") }
            if (dhikrSections.isEmpty()) {
                featureOnlyRows++
                return@forEach
            }

            val serial = cell(serialIndex).toIntOrNull()?.takeIf { it > 0 } ?: rowNumber
            val rawCount = cell(countIndex)
            val rawIjtihadi = cell(ijtihadiIndex)
            val benefit = cell(benefitIndex).ifBlank { null }
            val source = cell(sourceIndex)
            val statusText = cell(statusIndex)
            val note = cell(noteIndex)
            val editorialStatus = editorialStatusFromSource(statusText)
            val reference = buildList {
                if (source.isNotBlank()) add("السند/المصدر: $source")
                if (statusText.isNotBlank()) add("حالة التوثيق كما وردت في الملف: $statusText")
                if (note.isNotBlank()) add("ملاحظة التوثيق كما وردت في الملف: $note")
            }.joinToString("\n").ifBlank { null }
            val canonicalId = "xlsx-dhikr-${stableHash(body)}"
            val existing = canonicalByBody[body]
            if (existing == null) {
                canonicalByBody[body] = DhikrContent(
                    id = canonicalId,
                    titleAr = "ذكر $serial",
                    bodyAr = body,
                    virtueAr = benefit,
                    referenceText = reference,
                    hadithGrade = statusText.ifBlank { null },
                    editorialStatus = editorialStatus,
                    provenance = ContentProvenance(
                        ProvenanceKind.USER_FILE,
                        safeBatchId(batchId),
                        "${consolidatedSheet.name}!row $rowNumber",
                        submittedAt
                    )
                )
            } else {
                canonicalByBody[body] = existing.copy(
                    virtueAr = mergeSourceText(existing.virtueAr, benefit),
                    referenceText = mergeSourceText(existing.referenceText, reference),
                    hadithGrade = mergeSourceText(existing.hadithGrade, statusText.ifBlank { null }),
                    editorialStatus = if (existing.editorialStatus == editorialStatus) existing.editorialStatus
                        else EditorialStatus.USER_SUBMITTED_UNVERIFIED
                )
            }

            dhikrSections.forEach { sectionName ->
                val sectionCandidates = candidatesBySection.getValue(sectionName)
                if (!sectionCandidates.containsKey(body)) {
                    sectionCandidates[body] = ConsolidatedPlacementCandidate(
                        body, canonicalId, rowNumber, serial, rawCount, rawIjtihadi, statusText
                    )
                }
            }
        }

        val placements = mutableListOf<DhikrPlacement>()
        val acceptedSections = mutableListOf<String>()
        sectionColumns.forEach { (_, sectionName) ->
            if (normalizeHeader(sectionName).contains("خصائص التطبيق") || normalizeHeader(sectionName).startsWith("مقترح")) return@forEach
            val metadata = sectionMetadata[sectionName].orEmpty()
            val candidates = candidatesBySection.getValue(sectionName).values.sortedWith(
                compareBy<ConsolidatedPlacementCandidate> { metadata[it.body]?.rowNumber ?: it.aggregateRowNumber }
                    .thenBy { it.aggregateRowNumber }
            )
            if (candidates.isEmpty()) return@forEach
            val sectionId = "xlsx-section-${stableHash(sectionName)}"
            val sectionHash = stableHash(sectionName)
            val collection = collectionForSection(sectionName)
            candidates.forEachIndexed { index, candidate ->
                val rowMeta = metadata[candidate.body]
                val rawCount = rowMeta?.rawCount?.takeIf { it.isNotBlank() } ?: candidate.aggregateCount
                val rawIjtihadi = rowMeta?.rawIjtihadi?.takeIf { it.isNotBlank() } ?: candidate.aggregateIjtihadi
                val subgroupTitle = rowMeta?.subgroupTitle
                val subgroupId = subgroupTitle?.let { "xlsx-subgroup-${stableHash("$sectionId|$it")}" }
                placements += DhikrPlacement(
                    id = "xlsx-placement-$sectionHash-${stableHash(candidate.body)}",
                    dhikrId = candidate.canonicalId,
                    collection = collection,
                    position = index + 1,
                    repetition = parseReviewedRepetition(
                        sourceText = rawCount.ifBlank { "عدد غير محدد في المصدر" },
                        sourceIjtihadiTextAr = rawIjtihadi.ifBlank { null },
                        editorialStatusText = rowMeta?.statusText?.takeIf { it.isNotBlank() } ?: candidate.aggregateStatusText
                    ),
                    sectionId = sectionId,
                    sectionTitleAr = sectionName,
                    subgroupId = subgroupId,
                    subgroupTitleAr = subgroupTitle,
                    sourceItemId = rowMeta?.serial ?: candidate.aggregateSerial
                )
            }
            acceptedSections += sectionName
        }

        require(placements.isNotEmpty()) { "لم يتم العثور على علامات أقسام صالحة في الشيت المجمع." }
        val excludedLabelParts = excludedNonDhikrSections.toMutableList()
        if (featureOnlyRows > 0) excludedLabelParts += "مواد مقترحة غير أذكار: $featureOnlyRows"
        val excludedLabel = excludedLabelParts.distinct().joinToString("، ")
        return ContentPackage(
            schemaVersion = ContentPackage.CURRENT_SCHEMA_VERSION,
            contentVersion = "xlsx-consolidated-v1",
            batch = ContentBatch(
                id = safeBatchId(batchId),
                revision = 1,
                status = BatchStatus.DRAFT,
                sourceDescription = "XLSX consolidated import; sections: ${acceptedSections.joinToString("، ")}; excluded non-dhikr planning material: $excludedLabel",
                submittedAt = submittedAt,
                changeSummary = "Imported ${canonicalByBody.size} exact-text canonical dhikr records and ${placements.size} placements across ${acceptedSections.size} sections"
            ),
            dhikr = canonicalByBody.values.toList(),
            placements = placements
        )
    }

    private fun readSectionMetadata(
        entries: Map<String, ByteArray>,
        sharedStrings: List<String>,
        sheet: WorkbookSheet,
        sectionName: String
    ): Map<String, SectionRowMetadata> {
        val xml = entries[sheet.path] ?: return emptyMap()
        val rows = parseWorksheetWithNumbers(xml, sharedStrings)
        val headerIndex = rows.indexOfFirst { (_, row) ->
            row.map(::normalizeHeader).any { it in setOf("الذكر", "نص الذكر", "النص", "bodyar", "text", "dhikr") }
        }
        if (headerIndex < 0) return emptyMap()
        val headers = rows[headerIndex].second.map(::normalizeHeader)
        fun column(vararg aliases: String): Int? {
            val normalizedAliases = aliases.map(::normalizeHeader).toSet()
            return headers.indexOfFirst { it in normalizedAliases }.takeIf { it >= 0 }
        }
        val bodyIndex = column("الذكر", "نص الذكر", "النص", "bodyAr", "text", "dhikr") ?: return emptyMap()
        val serialIndex = column("مسلسل", "م", "رقم", "id")
        val countIndex = column("الأعداد الافتراضية", "العدد الافتراضي", "عدد المرات", "العدد", "count", "defaultCount")
        val ijtihadiIndex = column("الأعداد الاجتهادية", "العدد الاجتهادي", "ijtihadiCount")
        val statusIndex = column("التوثيق", "حالة التوثيق", "hadithGrade")
        val result = linkedMapOf<String, SectionRowMetadata>()
        var subgroupTitle: String? = null
        rows.drop(headerIndex + 1).forEach { (rowNumber, row) ->
            val body = row.getOrNull(bodyIndex).orEmpty()
            if (body.isBlank()) {
                val heading = row.take(bodyIndex).asReversed()
                    .firstOrNull { value -> value.isNotBlank() && value.toIntOrNull() == null }
                    ?.trim()
                if (!heading.isNullOrBlank() && !heading.equals(sectionName, ignoreCase = true) &&
                    !(normalizeHeader(sectionName).startsWith("مقترح") && normalizeHeader(heading).startsWith("مقترح"))) {
                    subgroupTitle = heading
                }
                return@forEach
            }
            fun cell(index: Int?): String = index?.let { row.getOrNull(it).orEmpty() }.orEmpty().trim()
            if (!result.containsKey(body)) {
                result[body] = SectionRowMetadata(
                    rowNumber = rowNumber,
                    serial = cell(serialIndex).toIntOrNull()?.takeIf { it > 0 },
                    rawCount = cell(countIndex),
                    rawIjtihadi = cell(ijtihadiIndex),
                    subgroupTitle = subgroupTitle,
                    statusText = cell(statusIndex)
                )
            }
        }
        return result
    }

    private fun isMembershipSelected(value: String): Boolean =
        value.trim().lowercase() in setOf("✓", "✔", "☑", "1", "true", "yes", "نعم")

    private fun collectionForSection(sectionName: String): DhikrCollection = when (normalizeHeader(sectionName)) {
        normalizeHeader("أذكار الصباح"), normalizeHeader("morning") -> DhikrCollection.MORNING
        normalizeHeader("أذكار المساء"), normalizeHeader("evening") -> DhikrCollection.EVENING
        normalizeHeader("أذكار الصلاة"), normalizeHeader("after prayer") -> DhikrCollection.AFTER_PRAYER
        else -> DhikrCollection.GENERAL
    }

    private fun editorialStatusFromSource(value: String): EditorialStatus = when (normalizeHeader(value)) {
        "موثوق", "موثق", "verified" -> EditorialStatus.VERIFIED
        "اجتهاد", "اجتهادي", "ijtihad" -> EditorialStatus.IJTIHAD
        "قيد المراجعة", "under review" -> EditorialStatus.UNDER_REVIEW
        "مرفوض", "rejected" -> EditorialStatus.REJECTED
        else -> EditorialStatus.USER_SUBMITTED_UNVERIFIED
    }

    private fun mergeSourceText(first: String?, second: String?): String? {
        val values = listOfNotNull(first?.takeIf { it.isNotBlank() }, second?.takeIf { it.isNotBlank() }).distinct()
        return values.takeIf { it.isNotEmpty() }?.joinToString("\n")
    }

    private fun stableHash(value: String): String =
        MessageDigest.getInstance("SHA-256").digest(value.toByteArray(Charsets.UTF_8))
            .take(8).joinToString("") { byte -> "%02x".format(byte) }

    private fun readEntries(bytes: ByteArray): Map<String, ByteArray> {
        val result = linkedMapOf<String, ByteArray>()
        val seenNames = mutableSetOf<String>()
        var total = 0
        var count = 0
        ZipInputStream(ByteArrayInputStream(bytes)).use { zip ->
            while (true) {
                val entry = zip.nextEntry ?: break
                count++
                require(count <= MAX_ENTRIES) { "XLSX contains too many ZIP entries" }
                val name = entry.name.replace('\\', '/')
                require(name.isNotBlank() && !name.startsWith("/") && name.split('/').none { it == ".." }) { "Unsafe ZIP entry path" }
                require(seenNames.add(name)) { "XLSX contains duplicate ZIP entry names" }
                require(!name.contains("vbaProject", ignoreCase = true)) { "Macro-enabled workbooks are not accepted" }
                val keep = !entry.isDirectory && (name == "xl/workbook.xml" ||
                    name == "xl/_rels/workbook.xml.rels" ||
                    name == "xl/sharedStrings.xml" ||
                    name == "[Content_Types].xml" ||
                    name.startsWith("xl/worksheets/") && name.endsWith(".xml"))
                val output = if (keep) ByteArrayOutputStream() else null
                val buffer = ByteArray(8192)
                while (true) {
                    val read = zip.read(buffer)
                    if (read < 0) break
                    total += read
                    require(total <= MAX_UNCOMPRESSED_BYTES) { "XLSX expands beyond 30 MiB" }
                    output?.write(buffer, 0, read)
                }
                if (output != null) result[name] = output.toByteArray()
                zip.closeEntry()
            }
        }
        require("xl/workbook.xml" in result && "xl/_rels/workbook.xml.rels" in result) {
            "File is not a supported XLSX workbook"
        }
        val contentTypes = result["[Content_Types].xml"]?.toString(Charsets.UTF_8).orEmpty()
        require(!contentTypes.contains("macroEnabled", ignoreCase = true)) {
            "Macro-enabled workbooks are not accepted"
        }
        return result
    }

    private data class WorkbookSheet(val name: String, val path: String)

    private fun workbookWorksheets(entries: Map<String, ByteArray>): List<WorkbookSheet> {
        require("xl/workbook.xml" in entries && "xl/_rels/workbook.xml.rels" in entries) {
            "File is not a supported XLSX workbook"
        }
        val workbook = parseXml(entries.getValue("xl/workbook.xml"))
        val sheetNodes = workbook.getElementsByTagName("sheet")
        require(sheetNodes.length in 1..MAX_ENTRIES) { "Workbook has no worksheets or too many worksheets" }
        val relationships = parseXml(entries.getValue("xl/_rels/workbook.xml.rels"))
        val relationNodes = relationships.getElementsByTagName("Relationship")
        val relationMap = (0 until relationNodes.length).mapNotNull { index ->
            val element = relationNodes.item(index) as? Element ?: return@mapNotNull null
            element.getAttribute("Id") to element
        }.toMap()
        return (0 until sheetNodes.length).map { index ->
            val sheet = sheetNodes.item(index) as Element
            val relationId = sheet.getAttributeNS(
                "http://schemas.openxmlformats.org/officeDocument/2006/relationships", "id"
            ).ifBlank { sheet.getAttribute("r:id") }
            val relation = relationMap[relationId] ?: error("Worksheet relationship is missing")
            require(!relation.getAttribute("TargetMode").equals("External", ignoreCase = true)) {
                "External worksheet relationships are not accepted"
            }
            val target = relation.getAttribute("Target").replace('\\', '/')
            require(target.isNotBlank()) { "Worksheet target is empty" }
            val rawSegments = (if (target.startsWith("/")) target.removePrefix("/") else "xl/$target").split('/')
            val normalizedSegments = mutableListOf<String>()
            rawSegments.forEach { segment ->
                when (segment) {
                    "", "." -> Unit
                    ".." -> {
                        require(normalizedSegments.isNotEmpty()) { "Worksheet relationship escapes the workbook" }
                        normalizedSegments.removeAt(normalizedSegments.lastIndex)
                    }
                    else -> normalizedSegments += segment
                }
            }
            val path = normalizedSegments.joinToString("/")
            require(path.startsWith("xl/worksheets/") && path.endsWith(".xml")) {
                "Unsupported worksheet target"
            }
            WorkbookSheet(sheet.getAttribute("name").ifBlank { "Sheet ${index + 1}" }, path)
        }
    }

    private fun parseWorksheetWithNumbers(bytes: ByteArray, sharedStrings: List<String>): List<Pair<Int, List<String>>> {
        val document = parseXml(bytes)
        val rowNodes = document.getElementsByTagName("row")
        require(rowNodes.length in 1..MAX_ROWS) { "Worksheet row count is empty or exceeds the limit" }
        val rows = mutableListOf<Pair<Int, List<String>>>()
        var denseCellBudget = 0
        for (rowIndex in 0 until rowNodes.length) {
            val rowNode = rowNodes.item(rowIndex) as Element
            val rowNumber = rowNode.getAttribute("r").toIntOrNull() ?: (rowIndex + 1)
            val cellNodes = rowNode.childNodes
            val values = sortedMapOf<Int, String>()
            for (nodeIndex in 0 until cellNodes.length) {
                val cell = cellNodes.item(nodeIndex) as? Element ?: continue
                if (cell.localName != "c" && cell.tagName != "c") continue
                val column = columnIndex(cell.getAttribute("r"))
                require(column in 0 until MAX_COLUMNS) { "Worksheet has a column outside the supported range" }
                require(cell.getElementsByTagName("f").length == 0) {
                    "Formula cells are not accepted; replace formulas with values before import"
                }
                val type = cell.getAttribute("t")
                val value = when (type) {
                    "s" -> {
                        val index = cell.getElementsByTagName("v").item(0)?.textContent?.toIntOrNull()
                            ?: error("Invalid shared-string reference")
                        sharedStrings.getOrNull(index) ?: error("Shared-string reference is out of range")
                    }
                    "inlineStr" -> {
                        val texts = cell.getElementsByTagName("t")
                        buildString { for (part in 0 until texts.length) append(texts.item(part).textContent) }
                    }
                    else -> cell.getElementsByTagName("v").item(0)?.textContent.orEmpty()
                }.checkedCell()
                values[column] = value
            }
            if (values.isNotEmpty()) {
                val lastColumn = values.lastKey()
                denseCellBudget += lastColumn + 1
                require(denseCellBudget <= MAX_DENSE_CELLS) { "Worksheet exceeds the supported total cell budget" }
                rows += rowNumber to (0..lastColumn).map { values[it].orEmpty() }
            }
        }
        return rows
    }

    private fun parseReviewedRepetition(
        sourceText: String,
        sourceIjtihadiTextAr: String?,
        editorialStatusText: String
    ): RepetitionDefinition {
        val parsed = AzkarEncyclopediaJsonImporter.parseRepetition(
            sourceText,
            sourceIjtihadiTextAr = sourceIjtihadiTextAr
        )
        val status = editorialStatusFromSource(editorialStatusText)
        // Only explicitly verified or ijtihadi source labels may activate an imported count.
        // Missing, unclear, under-review, or unverified labels keep the count pending review.
        val requiresEditorialReview = status != EditorialStatus.VERIFIED &&
            status != EditorialStatus.IJTIHAD
        if (!requiresEditorialReview) return parsed
        return parsed.copy(
            defaultCount = null,
            options = emptyList(),
            selectionPolicy = CountSelectionPolicy.EDITORIAL_REVIEW_REQUIRED,
            noteAr = sourceText,
            sourceTextAr = sourceText
        )
    }

    private fun normalizeHeader(value: String): String =
        java.text.Normalizer.normalize(value, java.text.Normalizer.Form.NFD)
            .replace(Regex("[\\u064B-\\u065F\\u0670\\u0640]"), "")
            .replace('أ', 'ا').replace('إ', 'ا').replace('آ', 'ا')
            .replace('ى', 'ي')
            .replace(Regex("[\\s\\u00A0]+"), " ")
            .trim()
            .lowercase()

    private fun parseUnambiguousCount(value: String): Int? {
        val normalized = value.trim()
            .replace('٠', '0').replace('١', '1').replace('٢', '2').replace('٣', '3')
            .replace('٤', '4').replace('٥', '5').replace('٦', '6').replace('٧', '7')
            .replace('٨', '8').replace('٩', '9')
            .replace('۰', '0').replace('۱', '1').replace('۲', '2').replace('۳', '3')
            .replace('۴', '4').replace('۵', '5').replace('۶', '6').replace('۷', '7')
            .replace('۸', '8').replace('۹', '9')
        return normalized.toIntOrNull()?.takeIf { it in 1..100_000 }
    }

    private fun safeBatchId(value: String): String {
        val safe = value.lowercase().replace(Regex("[^a-z0-9._-]+"), "-").trim('-').take(64)
        return safe.ifBlank { "xlsx-import" }
    }

    private fun firstWorksheetPath(entries: Map<String, ByteArray>): String {
        val workbook = parseXml(entries.getValue("xl/workbook.xml"))
        val firstSheet = workbook.getElementsByTagName("sheet").item(0) as? Element
            ?: error("Workbook has no worksheets")
        val relationId = firstSheet.getAttributeNS(
            "http://schemas.openxmlformats.org/officeDocument/2006/relationships", "id"
        ).ifBlank { firstSheet.getAttribute("r:id") }
        require(relationId.isNotBlank()) { "First worksheet relationship is missing" }
        val relationships = parseXml(entries.getValue("xl/_rels/workbook.xml.rels"))
        val relation = relationships.getElementsByTagName("Relationship")
        val worksheetRelation = (0 until relation.length).mapNotNull { relation.item(it) as? Element }
            .firstOrNull { it.getAttribute("Id") == relationId }
            ?: error("First worksheet target is missing")
        require(!worksheetRelation.getAttribute("TargetMode").equals("External", ignoreCase = true)) {
            "External worksheet relationships are not accepted"
        }
        val target = worksheetRelation.getAttribute("Target").replace('\\', '/')
        require(target.isNotBlank()) { "First worksheet target is empty" }
        val rawSegments = (if (target.startsWith("/")) target.removePrefix("/") else "xl/$target").split('/')
        val normalizedSegments = mutableListOf<String>()
        rawSegments.forEach { segment ->
            when (segment) {
                "", "." -> Unit
                ".." -> {
                    require(normalizedSegments.isNotEmpty()) { "Worksheet relationship escapes the workbook" }
                    normalizedSegments.removeAt(normalizedSegments.lastIndex)
                }
                else -> normalizedSegments += segment
            }
        }
        val normalized = normalizedSegments.joinToString("/")
        require(normalized.startsWith("xl/worksheets/") && normalized.endsWith(".xml")) {
            "Unsupported worksheet target"
        }
        return normalized
    }

    private fun parseSharedStrings(bytes: ByteArray): List<String> {
        val document = parseXml(bytes)
        val items = document.getElementsByTagName("si")
        return (0 until items.length).map { index ->
            val item = items.item(index) as Element
            val texts = item.getElementsByTagName("t")
            buildString {
                for (part in 0 until texts.length) append(texts.item(part).textContent)
            }.checkedCell()
        }
    }

    private fun parseWorksheet(bytes: ByteArray, sharedStrings: List<String>): List<List<String>> {
        val document = parseXml(bytes)
        val rowNodes = document.getElementsByTagName("row")
        require(rowNodes.length in 1..MAX_ROWS) { "Worksheet row count is empty or exceeds the limit" }
        val rows = mutableListOf<List<String>>()
        for (rowIndex in 0 until rowNodes.length) {
            val rowNode = rowNodes.item(rowIndex) as Element
            val cellNodes = rowNode.childNodes
            val values = sortedMapOf<Int, String>()
            for (nodeIndex in 0 until cellNodes.length) {
                val cell = cellNodes.item(nodeIndex) as? Element ?: continue
                if (cell.localName != "c" && cell.tagName != "c") continue
                val column = columnIndex(cell.getAttribute("r"))
                require(column in 0 until MAX_COLUMNS) { "Worksheet has a column outside the supported range" }
                require(cell.getElementsByTagName("f").length == 0) { "Formula cells are not accepted; replace formulas with values before import" }
                val type = cell.getAttribute("t")
                val value = when (type) {
                    "s" -> {
                        val index = cell.getElementsByTagName("v").item(0)?.textContent?.toIntOrNull()
                            ?: error("Invalid shared-string reference")
                        sharedStrings.getOrNull(index) ?: error("Shared-string reference is out of range")
                    }
                    "inlineStr" -> {
                        val texts = cell.getElementsByTagName("t")
                        buildString { for (part in 0 until texts.length) append(texts.item(part).textContent) }
                    }
                    else -> cell.getElementsByTagName("v").item(0)?.textContent.orEmpty()
                }.checkedCell()
                values[column] = value
            }
            if (values.isNotEmpty()) {
                val lastColumn = values.lastKey()
                rows += (0..lastColumn).map { values[it].orEmpty() }
            }
        }
        return rows
    }

    private fun parseXml(bytes: ByteArray): org.w3c.dom.Document {
        val factory = DocumentBuilderFactory.newInstance().apply {
            isNamespaceAware = true
            isXIncludeAware = false
            setExpandEntityReferences(false)
            setFeature("http://apache.org/xml/features/disallow-doctype-decl", true)
            setFeature("http://xml.org/sax/features/external-general-entities", false)
            setFeature("http://xml.org/sax/features/external-parameter-entities", false)
            runCatching { setAttribute("http://javax.xml.XMLConstants/property/accessExternalDTD", "") }
            runCatching { setAttribute("http://javax.xml.XMLConstants/property/accessExternalSchema", "") }
        }
        return factory.newDocumentBuilder().parse(ByteArrayInputStream(bytes))
    }

    private fun columnIndex(reference: String): Int {
        val letters = reference.takeWhile { it.isLetter() }.uppercase()
        require(letters.isNotBlank()) { "Cell reference is invalid" }
        var result = 0
        letters.forEach { char ->
            require(char in 'A'..'Z')
            result = result * 26 + (char - 'A' + 1)
        }
        return result - 1
    }

    private fun String.checkedCell(): String {
        require(length <= MAX_CELL_LENGTH) { "A worksheet cell exceeds 10,000 characters" }
        return this
    }

    private fun csvEscape(value: String): String = "\"" + value.replace("\"", "\"\"") + "\""
}
