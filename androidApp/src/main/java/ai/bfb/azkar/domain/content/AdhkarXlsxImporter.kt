package ai.bfb.azkar.domain.content

import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.util.zip.ZipInputStream
import javax.xml.XMLConstants
import javax.xml.parsers.DocumentBuilderFactory
import org.w3c.dom.Element
import org.w3c.dom.Node
import org.w3c.dom.NodeList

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
        val sheetPath = firstWorksheetPath(entries)
        val sharedStrings = entries["xl/sharedStrings.xml"]?.let(::parseSharedStrings).orEmpty()
        val rows = parseWorksheet(requireNotNull(entries[sheetPath]) { "Workbook has no readable first worksheet" }, sharedStrings)
        require(rows.size >= 2) { "Worksheet needs a header row and at least one data row" }
        val csv = buildString {
            rows.forEach { row ->
                appendLine(row.joinToString(",") { csvEscape(it) })
            }
        }
        return AdhkarCsvImporter.importDraft(csv, batchId, submittedAt)
    }

    private fun readEntries(bytes: ByteArray): Map<String, ByteArray> {
        val result = linkedMapOf<String, ByteArray>()
        var total = 0
        var count = 0
        ZipInputStream(ByteArrayInputStream(bytes)).use { zip ->
            while (true) {
                val entry = zip.nextEntry ?: break
                count++
                require(count <= MAX_ENTRIES) { "XLSX contains too many ZIP entries" }
                val name = entry.name.replace('\\', '/')
                require(!name.startsWith("/") && name.split('/').none { it == ".." }) { "Unsafe ZIP entry path" }
                require(!name.contains("vbaProject", ignoreCase = true)) { "Macro-enabled workbooks are not accepted" }
                val keep = !entry.isDirectory && (name == "xl/workbook.xml" ||
                    name == "xl/_rels/workbook.xml.rels" ||
                    name == "xl/sharedStrings.xml" ||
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
        return result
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
        val target = (0 until relation.length).mapNotNull { relation.item(it) as? Element }
            .firstOrNull { it.getAttribute("Id") == relationId }?.getAttribute("Target")
            ?: error("First worksheet target is missing")
        val normalized = if (target.startsWith("/")) target.removePrefix("/") else "xl/" + target.removePrefix("./")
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
            runCatching { setAttribute(XMLConstants.ACCESS_EXTERNAL_DTD, "") }
            runCatching { setAttribute(XMLConstants.ACCESS_EXTERNAL_SCHEMA, "") }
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
