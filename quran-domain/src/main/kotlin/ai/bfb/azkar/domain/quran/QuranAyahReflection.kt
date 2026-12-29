package ai.bfb.azkar.domain.quran

import java.util.UUID

/** A private user-authored reflection attached to an exact Quran ayah reference. */
data class QuranAyahReflection(
    val id: String = UUID.randomUUID().toString(),
    val surahNumber: Int,
    val ayahNumber: Int,
    val text: String,
    val createdAtEpochMillis: Long,
    val updatedAtEpochMillis: Long = createdAtEpochMillis
) {
    init {
        require(id.isNotBlank())
        require(surahNumber in 1..114)
        require(ayahNumber > 0)
        require(text.isNotBlank() && text.length <= MAX_TEXT_LENGTH)
        require(createdAtEpochMillis > 0L)
        require(updatedAtEpochMillis >= createdAtEpochMillis)
    }

    companion object {
        const val MAX_TEXT_LENGTH = 8_000
    }
}
