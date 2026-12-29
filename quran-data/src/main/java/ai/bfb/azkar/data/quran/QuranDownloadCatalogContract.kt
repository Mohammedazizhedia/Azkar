package ai.bfb.azkar.data.quran

/** Host-neutral catalog categories and approved primary Quran text source metadata. */
object QuranDownloadCatalogContract {
    const val CATEGORY_QURAN_TEXT = "quran_text"
    const val CATEGORY_MADINAH_PAGES = "madinah_pages"
    const val CATEGORY_TAJWEED_WORD_MEANINGS = "tajweed_word_meanings"
    const val TANZIL_SOURCE_NAME = "Tanzil Project"
    const val TANZIL_SOURCE_URL = "https://tanzil.net"
    const val TANZIL_LICENSE_NAME = "Creative Commons Attribution 3.0"
    const val TANZIL_LICENSE_URL = "https://creativecommons.org/licenses/by/3.0/"

    val SUPPORTED_CATEGORIES = setOf(
        CATEGORY_QURAN_TEXT, CATEGORY_MADINAH_PAGES, "tafsir",
        "translation", CATEGORY_TAJWEED_WORD_MEANINGS, "recitation"
    )
}
