package ai.bfb.azkar.domain.content

import java.nio.ByteBuffer
import java.nio.charset.CharacterCodingException
import java.nio.charset.CodingErrorAction
import java.nio.charset.StandardCharsets

/**
 * Decodes imported text files without silently replacing invalid byte sequences.
 * Replacement characters can corrupt Arabic text while making an import appear successful.
 */
object StrictUtf8 {
    fun decode(bytes: ByteArray): String {
        return try {
            StandardCharsets.UTF_8.newDecoder()
                .onMalformedInput(CodingErrorAction.REPORT)
                .onUnmappableCharacter(CodingErrorAction.REPORT)
                .decode(ByteBuffer.wrap(bytes))
                .toString()
        } catch (failure: CharacterCodingException) {
            throw IllegalArgumentException(
                "ملف النص ليس بترميز UTF-8 صالح؛ احفظه بترميز UTF-8 ثم أعد الاستيراد.",
                failure
            )
        }
    }
}
