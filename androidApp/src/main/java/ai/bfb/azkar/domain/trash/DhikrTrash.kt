package ai.bfb.azkar.domain.trash

data class TrashEntry(val dhikrId: String, val deletedAtEpochMillis: Long) {
    init {
        require(dhikrId.isNotBlank())
        require(deletedAtEpochMillis > 0)
    }
}

interface DhikrTrashRepository {
    fun loadAll(): List<TrashEntry>
    fun hiddenIds(): Set<String>
    fun moveToTrash(dhikrId: String, deletedAtEpochMillis: Long)
    fun restore(dhikrId: String)
    fun permanentlyDelete(dhikrId: String)
    fun pruneExpired(nowEpochMillis: Long): Int
}
