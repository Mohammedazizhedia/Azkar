package ai.bfb.azkar.domain.content

import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.util.zip.ZipInputStream
import javax.xml.parsers.DocumentBuilderFactory
import org.w3c.dom.Element

/**
 * Bounded, formula-rejecting XLSX reader for simple first-sheet adhkar workbooks.
 * It reads cached cell values only and never evaluates workbook formulas or macros.
 */
object AdhkarXlsxImporter {
    private const val MAX_ARCHIVE_BYTES = 10 * 1024 * 1024
    private const val MAX_UNCOMPRESSED_BYTES = 30 * 1024 * 1024
    private const val MAX_ENTRIES = 2000
    private const val MAX_ROWS = 10000
    private const val MAX_COLUMNS = 64
    private const val MAX_CELL_LENGTH = 10000

    fun importDraft(bytes: ByteArray, batchId: String, submittedAt: String = java.time.Instant.now().toString()): ContentPackage {
        require(bytes.isNotEmpty() && bytes.size <= MAX_ARCHIVE_BYTES) { "XLSX file must be between 1 byte and 10 MiB" }
        val entries = readEntries(bytes)
        val sharedStrings = entries["xl/sharedStrings.xml"]?.let(::parseSharedStrings).orEmpty()
        val worksheets = workbookWorksheets(entries)
        val imported = mutableListOf<DhikrContent>()
        val placements = mutableListOf<DhikrPlacement>()
        val usedIds = mutableSetOf<String>()
        val acceptedSheets = mutableListOf<String>()
        var totalRows = 0

        worksheets.forEachIndexed { sheetIndex, sheet ->
            // Index, consolidated and taxonomy sheets are intentionally excluded:
            // importing the consolidated sheet together with category sheets duplicates records.
            val normalizedName = normalizeHeader(sheet.name)
            if (listOf("فهرس", "الشيت المجمع", "مجمع شامل", "خريطة تطوير").any(normalizedName::contains)) {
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
            if (rows.size < 2) return@forEachIndexed
            val headers = rows.first().second.map(::normalizeHeader)
            fun column(vararg aliases: String): Int? =
                headers.indexOfFirst { it in aliases.map(::normalizeHeader) }.takeIf { it >= 0 }
            val bodyIndex = column("الذكر", "نص الذكر", "النص", "bodyAr", "text", "dhikr", "arabic text")
                ?: return@forEachIndexed
            val titleIndex = column("اسم الذكر", "العنوان", "titleAr", "title", "name")
            val serialIndex = column("مسلسل", "م", "رقم", "id")
            val countIndex = column("عدد المرات", "العدد", "التكرار", "count", "target", "defaultCount")
            val benefitIndex = column("الفائدة", "الفضل", "benefit", "virtue", "virtueAr")
            val sourceIndex = column("السند", "المصدر", "المرجع", "source", "reference", "referenceText")
            val statusIndex = column("التوثيق", "حالة التوثيق", "درجة الحديث", "hadithGrade")
            val noteIndex = column("ملاحظة التوثيق", "ملاحظات", "ملاحظة", "editorial note")
            val groupIndex = column("group", "collection", "category", "المجموعة", "القسم")
            if (countIndex == null && benefitIndex == null && sourceIndex == null) return@forEachIndexed

            val sectionId = "xlsx-section-${sheetIndex + 1}"
            var position = 0
            rows.drop(1).forEach { (rowNumber, row) ->
                fun cell(index: Int?): String = index?.let { row.getOrNull(it).orEmpty() }.orEmpty().trim()
                // Preserve the exact sacred-text cell, including intentional spacing and diacritics.
                val body = row.getOrNull(bodyIndex).orEmpty()
                if (body.isBlank()) return@forEach
                val sectionLabel = sheet.name.takeUnless { normalizeHeader(it).startsWith("sheet") }
                    ?: cell(groupIndex).ifBlank { sheet.name }
                val collection = when (normalizeHeader(sectionLabel)) {
                    normalizeHeader("أذكار الصباح"), normalizeHeader("morning") -> DhikrCollection.MORNING
                    normalizeHeader("أذكار المساء"), normalizeHeader("evening") -> DhikrCollection.EVENING
                    normalizeHeader("أذكار الصلاة"), normalizeHeader("after prayer") -> DhikrCollection.AFTER_PRAYER
                    else -> DhikrCollection.GENERAL
                }
                val serial = cell(serialIndex).toIntOrNull()?.takeIf { it >= 1 } ?: rowNumber
                val proposedId = "${sectionId}-item-${serial}-row-${rowNumber}"
                var id = proposedId
                var suffix = 2
                while (!usedIds.add(id)) {
                    id = "${proposedId.take(52)}-${suffix++}"
                }
                val rawCount = cell(countIndex)
                val numericCount = parseUnambiguousCount(rawCount)
                val source = cell(sourceIndex)
                val status = cell(statusIndex)
                val note = cell(noteIndex)
                val reference = buildList {
                    if (source.isNotBlank()) add("السند/المصدر: $source")
                    if (status.isNotBlank()) add("حالة التوثيق كما وردت في الملف: $status")
                    if (note.isNotBlank()) add("ملاحظة التوثيق كما وردت في الملف: $note")
                }.joinToString("\n").ifBlank { null }
                val title = cell(titleIndex).ifBlank { "${sheet.name} — ${serial}" }
                imported += DhikrContent(
                    id = id,
                    titleAr = title,
                    bodyAr = body,
                    virtueAr = cell(benefitIndex).ifBlank { null },
                    referenceText = reference,
                    hadithGrade = status.ifBlank { null },
                    editorialStatus = EditorialStatus.USER_SUBMITTED_UNVERIFIED,
                    provenance = ContentProvenance(
                        ProvenanceKind.USER_FILE,
                        batchId,
                        "${sheet.name}!row ${rowNumber}",
                        submittedAt
                    )
                )
                position++
                placements += DhikrPlacement(
                    id = id,
                    dhikrId = id,
                    collection = collection,
                    position = position,
                    repetition = RepetitionDefinition(
                        defaultCount = numericCount,
                        selectionPolicy = if (numericCount == null) {
                            CountSelectionPolicy.EDITORIAL_REVIEW_REQUIRED
                        } else {
                            CountSelectionPolicy.FIXED
                        },
                        noteAr = rawCount.ifBlank { null },
                        sourceTextAr = rawCount.ifBlank { null }
                    ),
                    sectionId = sectionId,
                    sectionTitleAr = sectionLabel,
                    sourceItemId = serial
                )
                totalRows++
            }
            if (position > 0) acceptedSheets += sheet.name
        }

        require(imported.isNotEmpty()) {
            "لم يتم العثور على أوراق أذكار قابلة للاستيراد. يجب أن تحتوي الورقة على عمود الذكر مع العدد أو الفائدة أو المصدر."
        }
        return ContentPackage(
            schemaVersion = ContentPackage.CURRENT_SCHEMA_VERSION,
            contentVersion = "xlsx-workbook-v2",
            batch = ContentBatch(
                id = safeBatchId(batchId),
                revision = 1,
                status = BatchStatus.DRAFT,
                sourceDescription = "XLSX workbook import; worksheets: ${acceptedSheets.joinToString("، ")}; all records remain unverified",
                submittedAt = submittedAt,
                changeSummary = "Imported $totalRows dhikr records from ${acceptedSheets.size} category worksheets"
            ),
            dhikr = imported,
            placements = placements
        )
    }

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
                rows += rowNumber to (0..lastColumn).map { values[it].orEmpty() }
            }
        }
        return rows
    }

    private fun normalizeHeader(value: String): String =
        java.text.Normalizer.normalize(value, java.text.Normalizer.Form.NFD)
            .replace(Regex("[\\u064B-\\u065F\\u0670\\u0640]"), "")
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
