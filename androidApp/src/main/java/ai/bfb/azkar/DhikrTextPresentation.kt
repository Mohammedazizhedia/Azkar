package ai.bfb.azkar

internal data class DhikrTextPresentation(
    val leadingText: String,
    val contentText: String,
    val basmala: String?,
    val isQuranic: Boolean,
    val surahName: String?,
    val ayahReference: String?
) {
    val displayContent: String
        get() = contentText
    val referenceLabel: String?
        get() = when {
            surahName != null && ayahReference != null -> "السورة: $surahName • الآية/الآيات: $ayahReference"
            surahName != null -> "السورة: $surahName"
            else -> null
        }
}

/**
 * Normalizes only presentation boundaries. It never changes the stored Quran
 * text, source wording, or punctuation.
 */
internal fun presentDhikrText(rawText: String): DhikrTextPresentation {
    val raw = rawText.trim()
    val referenceMatch = Regex("""\s*\[([^\]]+)]\s*$""").find(raw)
    val reference = referenceMatch?.groupValues?.get(1)?.trim()
    var body = if (referenceMatch != null) raw.substring(0, referenceMatch.range.first).trim() else raw
    val hasOuterBraces = body.startsWith("{") && body.endsWith("}")
    if (hasOuterBraces) body = body.substring(1, body.length - 1).trim()

    val surahAndAyah = reference?.let {
        Regex("""^(.+?)\s*[:：]\s*(.+)$""").matchEntire(it)
    }
    val basmala = listOf(
        "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ",
        "بِسْمِ اللَّهِ الرَّحْمَنِ الرَّحِيمِ",
        "بسم الله الرحمن الرحيم"
    ).firstOrNull { body.contains(it) }
    val basmalaIndex = basmala?.let { body.indexOf(it) } ?: -1
    val leading = if (basmalaIndex > 0) body.substring(0, basmalaIndex).trim() else ""
    val content = (if (basmalaIndex >= 0) {
        body.substring(basmalaIndex + requireNotNull(basmala).length).trim().removePrefix("*").trim()
    } else body).let { value ->
        // A brace pair after the basmala is source markup only when the record
        // carries an explicit Quranic reference. Do not strip literal braces
        // from ordinary text merely because it also contains the basmala.
        if (surahAndAyah != null && value.startsWith("{") && value.endsWith("}")) {
            value.substring(1, value.length - 1).trim()
        } else {
            value
        }
    }

    return DhikrTextPresentation(
        leadingText = leading,
        contentText = content,
        basmala = basmala,
        isQuranic = hasOuterBraces || reference != null || basmala != null,
        surahName = surahAndAyah?.groupValues?.get(1)?.trim(),
        ayahReference = surahAndAyah?.groupValues?.get(2)?.trim()
    )
}
