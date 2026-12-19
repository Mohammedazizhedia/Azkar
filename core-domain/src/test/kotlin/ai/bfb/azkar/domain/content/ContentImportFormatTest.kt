package ai.bfb.azkar.domain.content

import org.junit.Assert.assertEquals
import org.junit.Test

class ContentImportFormatTest {
    @Test fun detectsXlsxFromZipSignatureWhenProviderReturnsGenericMimeAndName() {
        assertEquals(
            ContentImportFormat.XLSX,
            ContentImportFormat.detect("document", "application/octet-stream", byteArrayOf(0x50, 0x4B, 0x03, 0x04))
        )
    }

    @Test fun detectsJsonFromContentWhenNameAndMimeAreGeneric() {
        assertEquals(
            ContentImportFormat.JSON,
            ContentImportFormat.detect("download", "application/octet-stream", """{"items":[]}""".toByteArray())
        )
    }

    @Test fun detectsCsvFromHeaderWhenNameAndMimeAreGeneric() {
        assertEquals(
            ContentImportFormat.CSV,
            ContentImportFormat.detect("download", "application/octet-stream", "title,text\nذكر,نص".toByteArray())
        )
    }

    @Test fun rejectsLegacyBinaryExcel() {
        assertEquals(
            ContentImportFormat.LEGACY_XLS,
            ContentImportFormat.detect("sheet.xls", "application/octet-stream", byteArrayOf(0xD0.toByte(), 0xCF.toByte(), 0x11, 0xE0.toByte()))
        )
    }

    @Test fun filenameAndMimeRemainSupported() {
        assertEquals(ContentImportFormat.CSV, ContentImportFormat.detect("items.csv", "application/octet-stream", byteArrayOf(1)))
        assertEquals(ContentImportFormat.JSON, ContentImportFormat.detect("items", "application/json", byteArrayOf(1)))
    }

    @Test fun unknownBinaryDoesNotGetTreatedAsCsv() {
        assertEquals(ContentImportFormat.UNKNOWN, ContentImportFormat.detect("download", "application/octet-stream", byteArrayOf(0, 1, 2)))
    }

    @Test fun doesNotGuessUnsupportedSemicolonDelimitedTextAsCsv() {
        assertEquals(ContentImportFormat.UNKNOWN, ContentImportFormat.detect("download", "text/plain", "title;text".toByteArray()))
    }
}
