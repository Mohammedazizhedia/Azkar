package ai.bfb.azkar.data.quranws

import org.json.JSONArray
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test
import java.nio.ByteBuffer
import java.nio.ByteOrder

class QuranWsTajweedSchemeTest {
    @Test
    fun parsesCanonicalOneBasedQvpWordIdentity() {
        assertEquals(Triple(1, 1, 7), parseQvpWordIdentity("1:1:7"))
        assertEquals(null, parseQvpWordIdentity("1:1:0"))
        assertEquals(null, parseQvpWordIdentity("1:1"))
        assertEquals(null, parseQvpWordIdentity("bad:1:2"))
    }

    @Test
    fun decodesOfficialRecordFieldsAndAyahOffsets() {
        val scheme = QuranWsTajweedScheme.parse(sampleQtd1())

        assertEquals("dar-al-maarifa", scheme.schemeId)
        assertEquals("hafs-an-asim", scheme.riwayah)
        assertEquals(1, scheme.classCount)
        assertEquals(1, scheme.legendCount)
        val draw = scheme.drawsForAyah(1, 1).single()
        assertEquals(1, draw.word)
        assertEquals(0, draw.first)
        assertEquals(1, draw.last)
        assertEquals(0x123456ff, draw.colorRgba)
        assertEquals(true, draw.marksOnly)
        assertEquals(0, scheme.drawsForAyah(1, 2).size)
    }

    @Test
    fun pinsTheCurrentVerifiedKfgqpcHafsEditionDigest() {
        assertEquals(
            "9e8f389fd43a2b5d159d080c2153cc1b67373663a560bc4fc294267b852d4d88",
            QuranWsTajweedScheme.EXPECTED_EDITION_SHA256
        )
    }

    @Test
    fun rejectsWrongEditionDigest() {
        assertThrows(IllegalArgumentException::class.java) {
            QuranWsTajweedScheme.parse(sampleQtd1(editionSha = "00"))
        }
    }

    @Test
    fun rejectsWrongEditionIdentity() {
        assertThrows(IllegalArgumentException::class.java) {
            QuranWsTajweedScheme.parse(sampleQtd1(editionId = "uthmani-hafs"))
        }
    }

    @Test
    fun rejectsInvalidMagic() {
        val bytes = sampleQtd1()
        bytes[0] = 'X'.code.toByte()
        assertThrows(IllegalArgumentException::class.java) {
            QuranWsTajweedScheme.parse(bytes)
        }
    }

    private fun sampleQtd1(
        editionSha: String = QuranWsTajweedScheme.EXPECTED_EDITION_SHA256,
        editionId: String = QuranWsTajweedScheme.EXPECTED_EDITION_ID
    ): ByteArray {
        val header = JSONObject()
            .put("format", "quran-tajweed-draws")
            .put("scheme", "dar-al-maarifa")
            .put("riwayah", "hafs-an-asim")
            .put("edition", JSONObject().put("id", editionId).put("sha256", editionSha))
            .put("classes", JSONArray().put(JSONObject().put("id", "sample").put("color", "#123456")))
            .put("legend", JSONArray().put(JSONObject().put("label", "sample").put("color", "#123456")))
            .toString()
            .toByteArray(Charsets.UTF_8)
        val paddedHeaderLength = (header.size + 3) and -4
        val surahCounts = IntArray(114) { 54 }.also { it[113] = 134 }
        val ayahOffsets = IntArray(6237) { 1 }.also { it[0] = 0 }
        val size = 16 + paddedHeaderLength + 4 + (114 * 2) + (6237 * 4) + 4
        val bytes = ByteArray(size)
        val output = ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN)
        output.put(byteArrayOf(81, 84, 68, 49)) // QTD1
        output.put(1) // format version
        output.put(1) // class count
        output.putShort(114.toShort())
        output.putInt(1) // one draw record
        output.putInt(header.size)
        output.position(16)
        output.put(header)
        while (output.position() < 16 + paddedHeaderLength) output.put(0)
        output.putInt(0x123456ff)
        surahCounts.forEach { output.putShort(it.toShort()) }
        ayahOffsets.forEach { output.putInt(it) }
        output.put(1) // word 1
        output.put(0) // first code point
        output.put(1) // last code point
        output.put(0x80.toByte()) // class 0, marks-only
        return bytes
    }
}
