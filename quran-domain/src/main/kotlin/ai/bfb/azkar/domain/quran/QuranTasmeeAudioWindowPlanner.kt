package ai.bfb.azkar.domain.quran

/** Bounded overlapping PCM windows keep model memory predictable on phones/tablets. */
object QuranTasmeeAudioWindowPlanner {
    data class Window(val startInclusive: Int, val endExclusive: Int) {
        init { require(startInclusive >= 0 && endExclusive > startInclusive) }
        val length: Int get() = endExclusive - startInclusive
    }

    fun plan(
        totalSamples: Int,
        sampleRate: Int = 16_000,
        windowMillis: Int = 20_000,
        overlapMillis: Int = 2_000
    ): List<Window> {
        require(totalSamples >= 0 && sampleRate > 0)
        require(windowMillis > 0 && overlapMillis >= 0 && overlapMillis < windowMillis)
        if (totalSamples == 0) return emptyList()
        val windowSamples = samplesForMillis(sampleRate, windowMillis)
        val overlapSamples = samplesForMillis(sampleRate, overlapMillis)
        require(windowSamples > overlapSamples)
        val windows = ArrayList<Window>()
        var start = 0
        while (start < totalSamples) {
            val end = minOf(totalSamples.toLong(), start.toLong() + windowSamples).toInt()
            windows += Window(start, end)
            if (end == totalSamples) break
            start = end - overlapSamples
        }
        return windows
    }

    private fun samplesForMillis(sampleRate: Int, millis: Int): Int =
        ((sampleRate.toLong() * millis) / 1_000L).toInt().coerceAtLeast(1)
}
