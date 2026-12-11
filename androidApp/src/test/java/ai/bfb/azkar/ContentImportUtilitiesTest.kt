package ai.bfb.azkar

import ai.bfb.azkar.data.content.readBytesLimited
import ai.bfb.azkar.data.content.stableEncyclopediaBatchId
import java.io.ByteArrayInputStream
import java.io.InputStream
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test

class ContentImportUtilitiesTest {
    @Test
    fun encyclopediaBatchIdIsStableAndChangesWithSource() {
        val source = """{"items":[{"id":"one"}]}"""

        val first = stableEncyclopediaBatchId(source)
        val second = stableEncyclopediaBatchId(source)

        assertEquals(first, second)
        assertTrue(first.matches(Regex("azkar-encyclopedia-[0-9a-f]{16}")))
        assertNotEquals(first, stableEncyclopediaBatchId("""{"items":[{"id":"two"}]}"""))
    }

    @Test
    fun readsEmptyStreamAndExactByteLimit() {
        assertArrayEquals(byteArrayOf(), readBytesLimited(ByteArrayInputStream(byteArrayOf()), 0))

        val bytes = ByteArray(10) { it.toByte() }
        assertArrayEquals(bytes, readBytesLimited(ByteArrayInputStream(bytes), bytes.size))
    }

    @Test
    fun rejectsFirstByteBeyondLimitWithExistingArabicMessage() {
        try {
            readBytesLimited(ByteArrayInputStream(byteArrayOf(1, 2, 3)), 2)
            fail("Expected the import size limit to be enforced")
        } catch (error: IllegalArgumentException) {
            assertEquals("حجم الملف يتجاوز الحد المسموح (10 ميجابايت).", error.message)
        }
    }

    @Test
    fun readsStreamsThatReturnShortChunks() {
        val bytes = ByteArray(19_000) { (it % 251).toByte() }
        val actual = readBytesLimited(ChunkedInputStream(bytes, 317), bytes.size)

        assertArrayEquals(bytes, actual)
    }

    private class ChunkedInputStream(
        private val content: ByteArray,
        private val chunkSize: Int
    ) : InputStream() {
        private var position = 0

        override fun read(): Int {
            if (position >= content.size) return -1
            return content[position++].toInt() and 0xff
        }

        override fun read(buffer: ByteArray, offset: Int, length: Int): Int {
            if (position >= content.size) return -1
            val count = minOf(length, chunkSize, content.size - position)
            System.arraycopy(content, position, buffer, offset, count)
            position += count
            return count
        }
    }
}
