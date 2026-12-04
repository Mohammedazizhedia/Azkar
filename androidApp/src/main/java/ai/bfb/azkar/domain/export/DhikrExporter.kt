package ai.bfb.azkar.domain.export

import ai.bfb.azkar.domain.content.AdhkarCsvImporter
import ai.bfb.azkar.domain.content.ContentPackageJsonCodec

enum class DhikrExportFormat(val extension: String, val mimeType: String, val labelAr: String) {
    PLAIN_TEXT("txt", "text/plain", "نص عادي"),
    MARKDOWN("md", "text/markdown", "Markdown"),
    JSON("json", "application/json", "JSON"),
    CSV("csv", "text/csv", "CSV"),
    HTML("html", "text/html", "HTML")
}

data class DhikrExportRecord(
    val id: String,
    val groupName: String,
    val title: String,
    val text: String,
    val reference: String,
    val virtue: String,
    val target: Int,
    val note: String = ""
)

object DhikrExporter {
    fun export(records: List<DhikrExportRecord>, format: DhikrExportFormat): String {
        require(records.isNotEmpty()) { "اختر ذكرًا واحدًا على الأقل للتصدير" }
        return when (format) {
            DhikrExportFormat.PLAIN_TEXT -> records.joinToString("\n\n--------------------\n\n") {
                buildString {
                    append(it.title).append('\n')
                    append(it.text).append('\n')
                    append("المجموعة: ").append(it.groupName).append('\n')
                    if (it.reference.isNotBlank()) append("المصدر: ").append(it.reference).append('\n')
                    if (it.virtue.isNotBlank()) append("الفضل: ").append(it.virtue).append('\n')
                    append("التكرار: ").append(it.target)
                    if (it.note.isNotBlank()) append("\nملاحظتي: ").append(it.note)
                }
            }
            DhikrExportFormat.MARKDOWN -> records.joinToString("\n\n---\n\n") {
                buildString {
                    append("## ").append(it.title).append("\n\n")
                    append(it.text).append("\n\n")
                    append("- المجموعة: ").append(it.groupName).append('\n')
                    append("- التكرار: ").append(it.target).append('\n')
                    if (it.reference.isNotBlank()) append("- المصدر: ").append(it.reference).append('\n')
                    if (it.virtue.isNotBlank()) append("- الفضل: ").append(it.virtue).append('\n')
                    if (it.note.isNotBlank()) append("- ملاحظتي: ").append(it.note)
                }
            }
            DhikrExportFormat.JSON -> {
                val csv = buildString {
                    appendLine("id,group,title,text,reference,virtue,target,options")
                    records.forEach { record ->
                        appendLine(listOf(
                            record.id, record.groupName, record.title, record.text,
                            record.reference, record.virtue, record.target.toString(), ""
                        ).joinToString(",") { it.jsonCsvEscape() })
                    }
                }
                val draft = AdhkarCsvImporter.importDraft(
                    csv,
                    batchId = "exported-adhkar-${System.currentTimeMillis()}"
                )
                ContentPackageJsonCodec.encode(draft)
            }
            DhikrExportFormat.CSV -> buildString {
                append("\uFEFF")
                appendLine(listOf("id", "group", "title", "text", "reference", "virtue", "target", "note").joinToString(","))
                records.forEach { r ->
                    appendLine(listOf(r.id, r.groupName, r.title, r.text, r.reference, r.virtue, r.target.toString(), r.note)
                        .joinToString(",") { it.csvEscape() })
                }
            }.trimEnd()
            DhikrExportFormat.HTML -> buildString {
                appendLine("<!doctype html>")
                appendLine("<html lang=\"ar\" dir=\"rtl\"><head><meta charset=\"utf-8\"><meta name=\"viewport\" content=\"width=device-width,initial-scale=1\"><title>أذكاري</title></head><body>")
                records.forEach { r ->
                    append("<article><h2>").append(r.title.htmlEscape()).append("</h2><p>").append(r.text.htmlEscape()).append("</p>")
                    append("<p>المجموعة: ").append(r.groupName.htmlEscape()).append("</p>")
                    if (r.reference.isNotBlank()) append("<p>المصدر: ").append(r.reference.htmlEscape()).append("</p>")
                    if (r.virtue.isNotBlank()) append("<p>الفضل: ").append(r.virtue.htmlEscape()).append("</p>")
                    append("<p>التكرار: ").append(r.target).append("</p>")
                    if (r.note.isNotBlank()) append("<p>ملاحظتي: ").append(r.note.htmlEscape()).append("</p>")
                    appendLine("</article>")
                }
                appendLine("</body></html>")
            }
        }
    }

    private fun String.jsonEscape(): String = buildString {
        for (ch in this@jsonEscape) when (ch) {
            '\\' -> append("\\\\")
            '"' -> append("\\\"")
            '\n' -> append("\\n")
            '\r' -> append("\\r")
            '\t' -> append("\\t")
            else -> if (ch.code < 0x20) append("\\u%04x".format(ch.code)) else append(ch)
        }
    }

    private fun String.jsonCsvEscape(): String = "\"" + replace("\"", "\"\"") + "\""

    private fun String.csvEscape(): String {
        val safe = if (trimStart().firstOrNull() in listOf('=', '+', '-', '@')) "'$this" else this
        return "\"" + safe.replace("\"", "\"\"") + "\""
    }
    private fun String.htmlEscape(): String = replace("&", "&amp;").replace("<", "&lt;")
        .replace(">", "&gt;").replace("\"", "&quot;").replace("'", "&#39;")
}
