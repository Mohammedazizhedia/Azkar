package ai.bfb.azkar.quran.standalone

import dalvik.system.DexClassLoader
import ai.bfb.azkar.domain.quran.QuranTasmeeModelContract
import java.io.File
import java.lang.reflect.InvocationTargetException
import java.nio.FloatBuffer
import java.nio.LongBuffer
import java.util.Optional
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

/**
 * Optional, on-device ONNX runner.
 *
 * The Java API jar and ARM64 native libraries are loaded from the manually
 * installed Tasmee package. Nothing from ONNX Runtime is bundled in the base
 * APK, and this class performs no network access.
 */
class QuranTasmeeOnnxRunner(
    private val modelFile: File,
    private val runtimeDirectory: File,
    private val optimizedDirectory: File
) {
    data class InferenceOutput(
        val logProbabilities: FloatArray,
        val timeSteps: Int,
        val vocabularySize: Int
    )

    private data class SharedRuntime(
        val classLoader: DexClassLoader,
        val environment: Any,
        val environmentClass: Class<*>,
        val apiJarPath: String,
        val nativeDirectoryPath: String
    )

    private data class RuntimeHandle(
        val classLoader: DexClassLoader,
        val environment: Any,
        val session: Any,
        val tensorClass: Class<*>,
        val environmentClass: Class<*>
    )

    private val mutex = Mutex()
    private var runtime: RuntimeHandle? = null

    suspend fun infer(audio: FloatArray): InferenceOutput = withContext(Dispatchers.Default) {
        QuranTasmeeModelContract.validateAudio(audio)
        require(audio.size <= MAX_AUDIO_SAMPLES) {
            "قسّم التسجيل إلى مقاطع لا تتجاوز 20 ثانية قبل تشغيل محرك التسميع."
        }
        mutex.withLock {
            val handle = runtime ?: loadRuntime().also { runtime = it }
            runInference(handle, audio)
        }
    }

    suspend fun close() = withContext(Dispatchers.IO) {
        mutex.withLock {
            val handle = runtime
            runtime = null
            handle?.session?.let { closeQuietly(it) }
            // OrtEnvironment is process-global in ORT; do not close it while
            // another optional Tasmee component may still hold a session.
        }
    }

    private fun loadRuntime(): RuntimeHandle {
        require(modelFile.isFile && modelFile.length() > 0L) {
            "ملف نموذج التسميع غير مثبت أو تالف."
        }
        val apiJar = File(runtimeDirectory, API_JAR)
        val nativeDirectory = File(runtimeDirectory, NATIVE_DIRECTORY)
        val coreLibrary = File(nativeDirectory, CORE_LIBRARY)
        val jniLibrary = File(nativeDirectory, JNI_LIBRARY)
        require(apiJar.isFile && coreLibrary.isFile && jniLibrary.isFile) {
            "حزمة محرك التسميع غير مكتملة. أعد تنزيل مكونات التشغيل الاختيارية."
        }
        require(android.os.Build.SUPPORTED_ABIS.any { it == "arm64-v8a" }) {
            "محرك التسميع الحالي يدعم أجهزة ARM64 فقط."
        }
        optimizedDirectory.mkdirs()
        require(optimizedDirectory.isDirectory && optimizedDirectory.canWrite()) {
            "تعذر تجهيز مساحة تشغيل محرك التسميع."
        }

        val shared = getSharedRuntime(apiJar, nativeDirectory, optimizedDirectory)
        val optionsClass = Class.forName(ORT_SESSION_OPTIONS, true, shared.classLoader)
        val options = optionsClass.getConstructor().newInstance()
        try {
            optionsClass.getMethod("setIntraOpNumThreads", Int::class.javaPrimitiveType!!)
                .invoke(options, INTRA_OP_THREADS)
            optionsClass.getMethod("setInterOpNumThreads", Int::class.javaPrimitiveType!!)
                .invoke(options, INTER_OP_THREADS)
            optionsClass.getMethod("setMemoryPatternOptimization", Boolean::class.javaPrimitiveType!!)
                .invoke(options, false)
            val session = shared.environmentClass.getMethod(
                "createSession", String::class.java, optionsClass
            ).invoke(shared.environment, modelFile.absolutePath, options)
            try {
                val inputNames = session.javaClass.getMethod("getInputNames").invoke(session) as Set<*>
                val outputNames = session.javaClass.getMethod("getOutputNames").invoke(session) as Set<*>
                require(inputNames.containsAll(setOf(
                    QuranTasmeeModelContract.AUDIO_INPUT_NAME,
                    QuranTasmeeModelContract.LENGTH_INPUT_NAME
                ))) { "مدخلات نموذج التسميع لا تطابق العقد المعتمد." }
                require(QuranTasmeeModelContract.OUTPUT_NAME in outputNames) {
                    "مخرج نموذج التسميع لا يطابق العقد المعتمد."
                }
                return RuntimeHandle(
                    classLoader = shared.classLoader,
                    environment = shared.environment,
                    session = session,
                    tensorClass = Class.forName(ORT_TENSOR, true, shared.classLoader),
                    environmentClass = shared.environmentClass
                )
            } catch (error: Throwable) {
                closeQuietly(session)
                throw error
            }
        } finally {
            closeQuietly(options)
        }
    }

    private fun getSharedRuntime(
        apiJar: File,
        nativeDirectory: File,
        optimizedDirectory: File
    ): SharedRuntime = synchronized(SHARED_RUNTIME_LOCK) {
        sharedRuntime?.let { existing ->
            require(
                existing.apiJarPath == apiJar.absolutePath &&
                    existing.nativeDirectoryPath == nativeDirectory.absolutePath
            ) {
                "تم تغيير حزمة محرك التسميع أثناء عمل التطبيق. أعد تشغيل التطبيق لتفعيل الإصدار الجديد."
            }
            return@synchronized existing
        }
        val loader = DexClassLoader(
            apiJar.absolutePath,
            optimizedDirectory.absolutePath,
            nativeDirectory.absolutePath,
            javaClass.classLoader
        )
        val environmentClass = Class.forName(ORT_ENVIRONMENT, true, loader)
        val environment = environmentClass.getMethod("getEnvironment").invoke(null)
        SharedRuntime(
            classLoader = loader,
            environment = environment,
            environmentClass = environmentClass,
            apiJarPath = apiJar.absolutePath,
            nativeDirectoryPath = nativeDirectory.absolutePath
        ).also { sharedRuntime = it }
    }

    private fun runInference(handle: RuntimeHandle, audio: FloatArray): InferenceOutput {
        val audioTensor = createTensor(
            handle, FloatBuffer.wrap(audio), longArrayOf(1L, audio.size.toLong())
        )
        val lengthTensor = createTensor(
            handle, LongBuffer.wrap(longArrayOf(audio.size.toLong())), longArrayOf(1L)
        )
        try {
            val inputs = hashMapOf(
                QuranTasmeeModelContract.AUDIO_INPUT_NAME to audioTensor,
                QuranTasmeeModelContract.LENGTH_INPUT_NAME to lengthTensor
            )
            val result = handle.session.javaClass.getMethod("run", Map::class.java)
                .invoke(handle.session, inputs)
            try {
                val optional = result.javaClass.getMethod("get", String::class.java)
                    .invoke(result, QuranTasmeeModelContract.OUTPUT_NAME) as Optional<*>
                val output = optional.orElseThrow {
                    IllegalStateException("نموذج التسميع لم يُرجع مصفوفة log_probs.")
                }
                val info = output.javaClass.getMethod("getInfo").invoke(output)
                val shape = info.javaClass.getMethod("getShape").invoke(info) as LongArray
                val validated = QuranTasmeeModelContract.validateOutputShape(shape)
                val buffer = output.javaClass.getMethod("getFloatBuffer").invoke(output) as FloatBuffer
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
            } finally {
                closeQuietly(result)
            }
        } finally {
            closeQuietly(audioTensor)
            closeQuietly(lengthTensor)
        }
    }

    private fun createTensor(handle: RuntimeHandle, buffer: java.nio.Buffer, shape: LongArray): Any {
        val bufferType = when (buffer) {
            is FloatBuffer -> FloatBuffer::class.java
            is LongBuffer -> LongBuffer::class.java
            else -> error("Unsupported model input buffer.")
        }
        return handle.tensorClass.getMethod(
            "createTensor", handle.environmentClass, bufferType, LongArray::class.java
        ).invoke(null, handle.environment, buffer, shape)
    }

    private fun closeQuietly(value: Any) {
        runCatching { value.javaClass.getMethod("close").invoke(value) }
            .onFailure { error ->
                val cause = (error as? InvocationTargetException)?.targetException ?: error
                if (cause !is NoSuchMethodException) throw cause
            }
    }

    private companion object {
        const val API_JAR = "classes.jar"
        const val NATIVE_DIRECTORY = "jni/arm64-v8a"
        const val CORE_LIBRARY = "libonnxruntime.so"
        const val JNI_LIBRARY = "libonnxruntime4j_jni.so"
        const val ORT_ENVIRONMENT = "ai.onnxruntime.OrtEnvironment"
        const val ORT_SESSION_OPTIONS = "ai.onnxruntime.OrtSession\$SessionOptions"
        const val ORT_TENSOR = "ai.onnxruntime.OnnxTensor"
        const val INTRA_OP_THREADS = 2
        const val INTER_OP_THREADS = 1
        const val MAX_AUDIO_SAMPLES = 16_000 * 20
        const val MAX_OUTPUT_FLOATS = 12_000_000
        val SHARED_RUNTIME_LOCK = Any()
        @Volatile private var sharedRuntime: SharedRuntime? = null
    }
}
