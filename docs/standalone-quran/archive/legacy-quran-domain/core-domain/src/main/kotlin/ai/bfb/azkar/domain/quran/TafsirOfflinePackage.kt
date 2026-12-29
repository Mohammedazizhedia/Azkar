package ai.bfb.azkar.domain.quran

/**
 * A source-preserved tafsir entry associated with one Quran ayah.
 * Commentary text is never merged into or substituted for Quran text.
 */
data class TafsirAyahEntry(
    val surahNumber: Int,
    val ayahNumber: Int,
    val commentary: String
) {
    init {
        require(surahNumber in 1..114)
        require(ayahNumber in 1..TAFSIR_AYAH_COUNTS[surahNumber - 1])
        require(commentary.isNotBlank())
    }
}

/**
 * Immutable, independently downloadable tafsir edition.
 * Partial editions are allowed, but duplicate ayah keys and invalid references are not.
 */
data class TafsirOfflinePackage(
    val manifest: TafsirPackageManifest,
    val entries: List<TafsirAyahEntry>
) {
    private val entriesByAyah: Map<Pair<Int, Int>, String>

    init {
        require(entries.isNotEmpty()) { "A tafsir package cannot be empty." }
        val keys = entries.map { it.surahNumber to it.ayahNumber }
        require(keys.distinct().size == keys.size) { "A tafsir package cannot repeat an ayah key." }
        entriesByAyah = entries.associate { (it.surahNumber to it.ayahNumber) to it.commentary }
    }

    fun commentaryFor(surahNumber: Int, ayahNumber: Int): String? {
        if (surahNumber !in 1..114) return null
        if (ayahNumber !in 1..TAFSIR_AYAH_COUNTS[surahNumber - 1]) return null
        return entriesByAyah[surahNumber to ayahNumber]
    }

    fun availableAyahCount(): Int = entriesByAyah.size
}

private val TAFSIR_AYAH_COUNTS = intArrayOf(
    7,286,200,176,120,165,206,75,129,109,123,111,43,52,99,128,111,110,98,135,
    112,78,118,64,77,227,93,88,69,60,34,30,73,54,45,83,182,88,75,85,54,53,89,
    59,37,35,38,29,18,45,60,49,62,55,78,96,29,22,24,13,14,11,11,18,12,12,30,
    52,52,44,28,28,20,56,40,31,50,40,46,42,29,19,36,25,22,17,19,26,30,20,15,
    21,11,8,8,19,5,8,8,11,11,8,3,9,5,4,7,3,6,3,5,4,5,6
)
