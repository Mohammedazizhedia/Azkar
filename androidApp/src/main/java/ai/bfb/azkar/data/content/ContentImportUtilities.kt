package ai.bfb.azkar.data.content

import java.io.ByteArrayOutputStream
import java.io.InputStream
import java.security.MessageDigest

/**
 * Creates the existing content-addressed identifier used for encyclopedia import drafts.
 * Keep the prefix, SHA-256 algorithm, and eight-byte suffix stable for import compatibility.
 */
internal fun stableEncyclopediaBatchId(sourceJson: String): String {
    val digest = MessageDigest.getInstance("SHA-256").digest(sourceJson.toByteArray(Charsets.UTF_8))
    val suffix = digest.take(8).joinToString("") { byte -> "%02x".format(byte.toInt() and 0xff) }
    return "azkar-encyclopedia-$suffix"
}

/**
 * Reads an input stream while enforcing the caller-provided byte limit.
 * The Arabic error text is retained for the existing file-import experience.
 */
internal fun readBytesLimited(input: InputStream, maxBytes: Int): ByteArray {
    val output = ByteArrayOutputStream()
    val buffer = ByteArray(8 * 1024)
    var total = 0
    while (true) {
        val count = input.read(buffer)
        if (count < 0) break
        total += count
        require(total <= maxBytes) { "حجم الملف يتجاوز الحد المسموح (10 ميجابايت)." }
        output.write(buffer, 0, count)
    }
    return output.toByteArray()
}
