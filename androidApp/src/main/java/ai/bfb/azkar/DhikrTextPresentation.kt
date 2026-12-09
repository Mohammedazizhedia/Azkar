package ai.bfb.azkar

internal data class DhikrTextPresentation(
    val leadingText: String,
    val contentText: String,
    val basmala: String?,
    val isQuranic: Boolean,
    val surahName: String?,
    val ayahReference: String?
) {
    /** Every Quranic passage uses one canonical wrapper, regardless of source markup. */
    val displayContent: String
        get() = if (isQuranic) "﴿$contentText﴾" else contentText

    val referenceLabel: String?
        get() = when {
            surahName != null && ayahReference != null -> "السورة: $surahName • الآية/الآيات: $ayahReference"
            surahName != null -> "السورة: $surahName"
            else -> null
        }
}

/**
 * Normalizes presentation boundaries only.
 * Legacy curly braces are Quran wrappers only when paired with a Quranic
 * surah/ayah reference. Canonical Quranic ornaments are self-identifying.
 */
internal fun presentDhikrText(rawText: String): DhikrTextPresentation {
    val raw = rawText.trim()
    val referenceMatch = Regex("""\s*\[([^\]]+)]\s*$""").find(raw)
    val reference = referenceMatch?.groupValues?.get(1)?.trim()
    var body = if (referenceMatch != null) raw.substring(0, referenceMatch.range.first).trim() else raw

    val hasOuterCurly = body.startsWith("{") && body.endsWith("}")
    val hasOuterQuranicOrnaments = body.startsWith("﴿") && body.endsWith("﴾")
    val surahAndAyah = reference?.let {
        Regex("""^(.+?)\s*[:：]\s*(.+)$""").matchEntire(it)
    }

    // Do not interpret ordinary adhkar braces as Quran markup. A legacy
    // curly wrapper is removed only when a surah/ayah reference identifies it.
    if ((hasOuterCurly && surahAndAyah != null) || hasOuterQuranicOrnaments) {
        body = body.substring(1, body.length - 1).trim()
    }

    val basmala = listOf(
        "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ",
        "بِسْمِ اللَّهِ الرَّحْمَنِ الرَّحِيمِ",
        "بسم الله الرحمن الرحيم"
    ).firstOrNull { body.contains(it) }
    val basmalaIndex = basmala?.let { body.indexOf(it) } ?: -1
    val leading = if (basmalaIndex > 0) body.substring(0, basmalaIndex).trim() else ""
    var content = (if (basmalaIndex >= 0) {
        body.substring(basmalaIndex + requireNotNull(basmala).length).trim().removePrefix("*").trim()
    } else body)

    // Normalize a source wrapper around the verse body, including wrappers
    // that follow a separate basmala line. Keep unreferenced literal braces.
    val hasCurlyVerseWrapper = surahAndAyah != null && content.startsWith("{") && content.endsWith("}")
    val hasOrnamentalVerseWrapper = content.startsWith("﴿") && content.endsWith("﴾")
    if (hasCurlyVerseWrapper || hasOrnamentalVerseWrapper) {
        content = content.substring(1, content.length - 1).trim()
    }

    val isQuranic = surahAndAyah != null || hasOuterQuranicOrnaments ||
        hasCurlyVerseWrapper || hasOrnamentalVerseWrapper

    return DhikrTextPresentation(
        leadingText = leading,
        contentText = content,
        basmala = basmala,
        isQuranic = isQuranic,
        surahName = surahAndAyah?.groupValues?.get(1)?.trim(),
        ayahReference = surahAndAyah?.groupValues?.get(2)?.trim()
    )
}
