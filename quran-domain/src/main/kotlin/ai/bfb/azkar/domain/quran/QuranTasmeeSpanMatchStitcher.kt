package ai.bfb.azkar.domain.quran

/** Joins independently matched overlapping audio windows into one contiguous Quran span. */
object QuranTasmeeSpanMatchStitcher {
    fun stitch(
        matches: List<QuranTasmeeVerseMatcher.SpanMatch>,
        verses: List<QuranTasmeeVerseMatcher.VerseText>
    ): QuranTasmeeVerseMatcher.SpanMatch? {
        if (matches.isEmpty()) return null
        val first = matches.first()
        if (matches.any {
                it.startSurah != first.startSurah || it.endSurah != first.startSurah
            }
        ) return null

        var previous = first
        for (next in matches.drop(1)) {
            if (next.startAyah < first.startAyah ||
                next.startAyah > previous.endAyah + 1 ||
                next.endAyah < previous.endAyah
            ) return null
            previous = next
        }

        val end = previous
        val spanVerses = verses.filter {
            it.surah == first.startSurah && it.ayah in first.startAyah..end.endAyah
        }.sortedBy(QuranTasmeeVerseMatcher.VerseText::ayah)
        if (spanVerses.size != end.endAyah - first.startAyah + 1) return null
        val wordsBeforeEnd = spanVerses.dropLast(1).sumOf { verse ->
            QuranTasmeeArabicNormalizer.normalize(verse.canonicalText)
                .split(WHITESPACE).count(String::isNotBlank)
        }
        return QuranTasmeeVerseMatcher.SpanMatch(
            startSurah = first.startSurah,
            startAyah = first.startAyah,
            endSurah = end.endSurah,
            endAyah = end.endAyah,
            canonicalText = spanVerses.joinToString(" ") { it.canonicalText },
            similarity = matches.map(QuranTasmeeVerseMatcher.SpanMatch::similarity).average(),
            margin = matches.minOf(QuranTasmeeVerseMatcher.SpanMatch::margin),
            wordStartIndex = first.wordStartIndex,
            wordEndIndex = end.wordEndIndex,
            passageWordStartIndex = first.passageWordStartIndex,
            passageWordEndIndex = wordsBeforeEnd + end.wordEndIndex
        )
    }

    private val WHITESPACE = Regex("\\s+")
}
