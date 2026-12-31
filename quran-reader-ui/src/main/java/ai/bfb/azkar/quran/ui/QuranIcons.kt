package ai.bfb.azkar.quran.ui

/**
 * Central icon catalog for the standalone Quran UI.
 *
 * Replace a glyph here to reskin every screen that references the same token.
 * Keep token names stable; screens must never own literal icon artwork.
 * These are text glyph assets for now, so this module adds no new image/font dependency.
 */
object QuranIcons {
    // Core navigation and reading
    const val Mushaf = "۞"
    const val Wird = "وِرْد"
    const val Khatmah = "خَتْم"
    const val Hifz = "حِفْظ"
    const val Murajaah = "مُرَاجَعَة"
    const val Tasmee = "تَسْمِيع"

    // Knowledge and content
    const val Tafsir = "تَفْسِير"
    const val Audio = "صَوْت"
    const val Downloads = "↓"
    const val Topics = "◈"
    const val Library = "▤"
    const val Settings = "⚙"
    const val Statistics = "▥"
    const val Translations = "文"
    const val WordMeanings = "ك"

    // Planning and tracking
    const val Calendar = "▦"
    const val Recitations = "♫"
    const val Review = "م"
    const val Back = "‹"
    const val Next = "›"

    // Shared decorative mark
    const val MushafSeal = "۞"
}
