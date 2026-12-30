package ai.bfb.azkar.domain.quran

/** Exact tensor contract of the pinned Tilawi FastConformer Quran ONNX graph. */
object QuranTasmeeModelContract {
    const val SAMPLE_RATE_HZ = 16_000
    const val VOCABULARY_SIZE = 1_025
    const val AUDIO_INPUT_NAME = "audio_signal"
    const val LENGTH_INPUT_NAME = "length"
    const val OUTPUT_NAME = "log_probs"

    data class OutputShape(val timeSteps: Int, val vocabularySize: Int)

    fun validateAudio(audio: FloatArray) {
        require(audio.isNotEmpty()) { "Tasmee audio must contain at least one PCM sample." }
        require(audio.all { it.isFinite() }) { "Tasmee audio contains non-finite PCM samples." }
    }

    fun validateOutputShape(shape: LongArray): OutputShape {
        require(shape.size == 3) { "Expected model output rank 3 [1, time, vocabulary]." }
        require(shape[0] == 1L) { "Expected a single audio batch." }
        require(shape[1] in 1..Int.MAX_VALUE.toLong()) { "Model output time dimension is invalid." }
        require(shape[2] == VOCABULARY_SIZE.toLong()) {
            "Model vocabulary dimension does not match the pinned 1,025-token vocabulary."
        }
        return OutputShape(shape[1].toInt(), shape[2].toInt())
    }
}
