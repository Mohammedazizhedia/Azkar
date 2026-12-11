package ai.bfb.azkar.domain.widget

/**
 * User-owned text that may be displayed by an independent home-screen widget.
 * The body is preserved exactly as entered; in particular, Quranic text is never
 * normalized, rewritten, or silently corrected by this model.
 */
enum class WidgetContentKind { QURAN_VERSE, DHIKR, FREE_TEXT }

data class WidgetContentItem(
    val id: String,
    val kind: WidgetContentKind,
    val title: String,
    val body: String,
    val sourceOrReference: String? = null,
    val createdAtEpochMillis: Long,
    val updatedAtEpochMillis: Long,
    val isPinned: Boolean = false,
    val sortOrder: Int = 0
) {
    init {
        require(id.isNotBlank()) { "id must not be blank" }
        require(title.length <= MAX_TITLE_LENGTH) { "title is too long" }
        require(body.isNotBlank()) { "body must not be blank" }
        require(body.length <= MAX_BODY_LENGTH) { "body is too long" }
        require(sourceOrReference == null || sourceOrReference.length <= MAX_REFERENCE_LENGTH) {
            "sourceOrReference is too long"
        }
        require(createdAtEpochMillis >= 0L) { "createdAtEpochMillis must not be negative" }
        require(sortOrder >= 0) { "sortOrder must not be negative" }
        require(updatedAtEpochMillis >= createdAtEpochMillis) {
            "updatedAtEpochMillis cannot be earlier than creation"
        }
    }

    companion object {
        const val MAX_TITLE_LENGTH = 120
        const val MAX_BODY_LENGTH = 10_000
        const val MAX_REFERENCE_LENGTH = 500
        const val MAX_LIBRARY_ITEMS = 500
    }
}

interface WidgetContentLibrary {
    fun loadAll(): List<WidgetContentItem>
    fun upsert(item: WidgetContentItem)
    fun delete(id: String)
}
