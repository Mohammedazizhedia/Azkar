package ai.bfb.azkar.domain.quran

import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class TafsirOfflinePackageDecoderTest {
    private fun manifest(entries: ByteArray): ByteArray = JSONObject()
        .put("packageId", "tafsir-saadi-ar-v1")
        .put("edition", "AS_SA_DI")
        .put("authorOrPublisher", "Abdurrahman al-Sa'di")
        .put("sourceName", "Verified publisher")
        .put("sourceUrl", "https://example.org/source")
        .put("licenseName", "Verified redistribution license")
        .put("licenseUrl", "https://example.org/license")
        .put("version", "1.0")
        .put("sha256", QuranPackageIntegrity.sha256(entries))
        .toString().toByteArray()

    @Test fun verifiesExactContentBytesBeforeDecoding() {
        val entries = JSONObject().put("entries", org.json.JSONArray().put(
            JSONObject().put("surahNumber", 1).put("ayahNumber", 1).put("commentary", "تفسير موثق")
        )).toString().toByteArray()
        val decoded = TafsirOfflinePackageDecoder.decode(manifest(entries), entries)
        assertEquals("تفسير موثق", decoded.commentaryFor(1, 1))
    }

    @Test fun rejectsTamperedContent() {
        val entries = """{"entries":[{"surahNumber":1,"ayahNumber":1,"commentary":"نص"}]}""".toByteArray()
        assertThrows(IllegalArgumentException::class.java) {
            TafsirOfflinePackageDecoder.decode(manifest(entries), (entries + 32).toByteArray())
        }
    }

    @Test fun rejectsMalformedOrOutOfRangeEntries() {
        val entries = """{"entries":[{"surahNumber":1,"ayahNumber":8,"commentary":"نص"}]}""".toByteArray()
        assertThrows(IllegalArgumentException::class.java) {
            TafsirOfflinePackageDecoder.decode(manifest(entries), entries)
        }
    }
}
