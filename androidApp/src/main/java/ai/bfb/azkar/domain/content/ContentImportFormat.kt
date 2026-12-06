package ai.bfb.azkar.domain.content

import java.nio.charset.Charset

/** Conservative file-type detection for Android document providers that return generic MIME types. */
enum class ContentImportFormat {
    XLSX, LEGACY_XLS, CSV, JSON, UNKNOWN;

    companion object {
        fun detect(displayName: String, mimeType: String, bytes: ByteArray): ContentImportFormat {
            val name = displayName.substringAfterLast('/').trim().lowercase()
            val mime = mimeType.trim().lowercase()

            if (name.endsWith(".xls") || bytes.startsWith(byteArrayOf(0xD0.toByte(), 0xCF.toByte(), 0x11, 0xE0.toByte()))) {
                return LEGACY_XLS
            }
            if (name.endsWith(".xlsx") || mime.contains("spreadsheetml") ||
                bytes.startsWith(byteArrayOf(0x50, 0x4B, 0x03, 0x04))) {
                return XLSX
            }
            if (name.endsWith(".json") || mime.contains("json")) return JSON
            if (name.endsWith(".csv") || mime.contains("csv")) return CSV

            val text = bytes.toString(Charset.forName("UTF-8")).removePrefix("\uFEFF").trimStart()
            if (text.startsWith("{") || text.startsWith("[")) return JSON

            val firstLine = text.lineSequence().firstOrNull().orEmpty()
            if (firstLine.contains(',') && firstLine.length <= 16_384) return CSV
            if (mime == "text/plain" && firstLine.contains(';') && firstLine.length <= 16_384) return CSV

            return UNKNOWN
        }

        private fun ByteArray.startsWith(prefix: ByteArray): Boolean =
            size >= prefix.size && prefix.indices.all { this[it] == prefix[it] }
    }
}
