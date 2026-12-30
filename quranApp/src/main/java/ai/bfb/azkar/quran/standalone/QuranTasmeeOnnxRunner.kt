package ai.bfb.azkar.quran.standalone

import ai.bfb.azkar.domain.quran.QuranTasmeeModelContract
import ai.onnxruntime.OnnxTensor
import ai.onnxruntime.OrtEnvironment
import ai.onnxruntime.OrtSession
import ai.onnxruntime.TensorInfo
import java.io.File
import java.nio.FloatBuffer
import java.nio.LongBuffer
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

/**
 * On-device ONNX runner. The ONNX Java API and ARM64 native libraries are
 * packaged in the signed application; only the model is user-downloaded.
 */
class QuranTasmeeOnnxRunner(
    private val modelFile: File
) {
    data class InferenceOutput(
        val logProbabilities: FloatArray,
        val timeSteps: Int,
        val vocabularySize: Int
    )

    private val mutex = Mutex()
    private val environment: OrtEnvironment by lazy(LazyThreadSafetyMode.SYNCHRONIZED) {
        OrtEnvironment.getEnvironment()
    }
    private var session: OrtSession? = null

    suspend fun infer(audio: FloatArray): InferenceOutput = withContext(Dispatchers.Default) {
        QuranTasmeeModelContract.validateAudio(audio)
        require(audio.size <= MAX_AUDIO_SAMPLES) {
            "قسّم التسجيل إلى مقاطع لا تتجاوز 20 ثانية قبل تشغيل محرك التسميع."
        }
        mutex.withLock {
            val active = session ?: createSession().also { session = it }
            runInference(active, audio)
        }
    }

    suspend fun close() = withContext(Dispatchers.IO) {
        mutex.withLock {
            session?.close()
            session = null
            // OrtEnvironment is process-global; do not close it here.
        }
    }

    private fun createSession(): OrtSession {
        require(modelFile.isFile && modelFile.length() > 0L) {
            "ملف نموذج التسميع غير مثبت أو تالف."
        }
        require(android.os.Build.SUPPORTED_ABIS.any { it == "arm64-v8a" }) {
            "محرك التسميع الحالي يدعم أجهزة ARM64 فقط."
        }
        return OrtSession.SessionOptions().use { options ->
            options.setIntraOpNumThreads(INTRA_OP_THREADS)
            options.setInterOpNumThreads(INTER_OP_THREADS)
            options.setMemoryPatternOptimization(false)
            environment.createSession(modelFile.absolutePath, options).also { created ->
                try {
                    val inputNames = created.inputNames
                    val outputNames = created.outputNames
                    require(inputNames.containsAll(setOf(
                        QuranTasmeeModelContract.AUDIO_INPUT_NAME,
                        QuranTasmeeModelContract.LENGTH_INPUT_NAME
                    ))) { "مدخلات نموذج التسميع لا تطابق العقد المعتمد." }
                    require(QuranTasmeeModelContract.OUTPUT_NAME in outputNames) {
                        "مخرج نموذج التسميع لا يطابق العقد المعتمد."
                    }
                } catch (error: Throwable) {
                    created.close()
                    throw error
                }
            }
        }
    }

    private fun runInference(active: OrtSession, audio: FloatArray): InferenceOutput {
        val audioTensor = OnnxTensor.createTensor(
            environment, FloatBuffer.wrap(audio), longArrayOf(1L, audio.size.toLong())
        )
        val lengthTensor = OnnxTensor.createTensor(
            environment, LongBuffer.wrap(longArrayOf(audio.size.toLong())), longArrayOf(1L)
        )
        try {
            val inputs = mapOf(
                QuranTasmeeModelContract.AUDIO_INPUT_NAME to audioTensor,
                QuranTasmeeModelContract.LENGTH_INPUT_NAME to lengthTensor
            )
            active.run(inputs).use { result ->
                val output = result.get(QuranTasmeeModelContract.OUTPUT_NAME).orElseThrow {
                    IllegalStateException("نموذج التسميع لم يُرجع مصفوفة log_probs.")
                } as? OnnxTensor ?: error("نوع خرج نموذج التسميع غير متوقع.")
                val shape = (output.info as TensorInfo).shape
                val validated = QuranTasmeeModelContract.validateOutputShape(shape)
                val buffer = output.floatBuffer
                val expectedSize = validated.timeSteps.toLong() * validated.vocabularySize
                require(expectedSize in 1..MAX_OUTPUT_FLOATS.toLong()) {
                    "خرج نموذج التسميع يتجاوز حد الذاكرة الآمن."
                }
                require(buffer.remaining().toLong() == expectedSize) {
                    "حجم خرج نموذج التسميع لا يطابق أبعاده المعلنة."
                }
                val values = FloatArray(expectedSize.toInt())
                buffer.get(values)
                require(values.all(Float::isFinite)) {
                    "نموذج التسميع أعاد قيمًا غير صالحة."
                }
                return InferenceOutput(values, validated.timeSteps, validated.vocabularySize)
            }
        } finally {
            audioTensor.close()
            lengthTensor.close()
        }
    }

    private companion object {
        const val INTRA_OP_THREADS = 2
        const val INTER_OP_THREADS = 1
        const val MAX_AUDIO_SAMPLES = 16_000 * 20
        const val MAX_OUTPUT_FLOATS = 12_000_000
    }
}
