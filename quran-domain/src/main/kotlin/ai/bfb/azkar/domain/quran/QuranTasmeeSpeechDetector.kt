package ai.bfb.azkar.domain.quran

/** Reject silence before ASR so acoustic hallucinations cannot become verse matches. */
object QuranTasmeeSpeechDetector {
    const val DEFAULT_SAMPLE_RATE = 16_000
    const val DEFAULT_FRAME_MILLIS = 30
    const val DEFAULT_RMS_THRESHOLD = 0.003
    const val DEFAULT_MIN_VOICED_MILLIS = 300

    fun voicedMilliseconds(
        audio: FloatArray,
        sampleRate: Int = DEFAULT_SAMPLE_RATE,
        frameMillis: Int = DEFAULT_FRAME_MILLIS,
        rmsThreshold: Double = DEFAULT_RMS_THRESHOLD
    ): Int {
        require(sampleRate > 0 && frameMillis > 0)
        require(rmsThreshold >= 0.0 && rmsThreshold.isFinite())
        require(audio.all { it.isFinite() }) { "Audio contains non-finite PCM samples." }
        val frameSamples = ((sampleRate.toLong() * frameMillis) / 1_000L)
            .toInt().coerceAtLeast(1)
        val thresholdSquared = rmsThreshold * rmsThreshold
        var voicedFrames = 0
        var start = 0
        while (start + frameSamples <= audio.size) {
            var sumSquares = 0.0
            for (index in start until start + frameSamples) {
                val sample = audio[index].toDouble()
                sumSquares += sample * sample
            }
            if (sumSquares / frameSamples > thresholdSquared) voicedFrames++
            start += frameSamples
        }
        return voicedFrames * frameMillis
    }

    fun hasSpeech(
        audio: FloatArray,
        sampleRate: Int = DEFAULT_SAMPLE_RATE,
        minVoicedMillis: Int = DEFAULT_MIN_VOICED_MILLIS,
        frameMillis: Int = DEFAULT_FRAME_MILLIS,
        rmsThreshold: Double = DEFAULT_RMS_THRESHOLD
    ): Boolean {
        require(minVoicedMillis >= 0)
        return voicedMilliseconds(audio, sampleRate, frameMillis, rmsThreshold) >= minVoicedMillis
    }
}
