package ai.bfb.azkar.quran.standalone

import ai.bfb.azkar.domain.quran.QuranTasmeeArabicNormalizer
import ai.bfb.azkar.domain.quran.QuranTasmeeCtcDecoder
import ai.bfb.azkar.domain.quran.QuranTasmeeModelContract
import ai.bfb.azkar.domain.quran.QuranTasmeeVerseMatcher
import java.io.File
import java.io.FileInputStream
import java.io.InputStreamReader
import android.util.JsonReader
import java.security.MessageDigest
import org.json.JSONArray
import org.json.JSONObject

/**
 * Loads the manually installed, version-pinned Tilawi text-side ASR assets.
 * Quran display text remains sourced from the reader's canonical Hafs package;
 * these derived strings are used only for ASR matching.
 */
class QuranTasmeeAsrAssetLoader {
    data class LoadedAssets(
        val decoder: QuranTasmeeCtcDecoder,
        val verses: List<QuranTasmeeVerseMatcher.VerseText>,
        val roundTripMismatchCount: Int
    )

    fun load(packageDirectory: File): LoadedAssets {
        val dataDirectory = File(packageDirectory, DATA_DIRECTORY)
        val model = File(packageDirectory, MODEL_RELATIVE_PATH)
        val vocabFile = File(dataDirectory, VOCAB_FILE)
        val ctcFile = File(dataDirectory, CTC_TOKENS_FILE)
        val quranFile = File(dataDirectory, QURAN_FILE)
        val noticeFile = File(dataDirectory, NOTICE_FILE)
        verifyPackageManifest(packageDirectory)
        require(model.isFile && model.length() == MODEL_SIZE_BYTES) {
            "ملف نموذج التسميع لا يطابق الحجم المثبت في الإصدار المعتمد."
        }
        require(vocabFile.isFile && ctcFile.isFile && quranFile.isFile && noticeFile.isFile) {
            "ملفات بيانات التسميع غير مكتملة."
        }

        val vocabJson = JSONObject(vocabFile.readText(Charsets.UTF_8))
        val vocabulary = buildMap {
            val keys = vocabJson.keys()
            while (keys.hasNext()) {
                val key = keys.next()
                val id = key.toIntOrNull() ?: error("معرّف مفردة غير صالح في قاموس التسميع.")
                put(id, vocabJson.getString(key))
            }
        }
        require(vocabulary.size in 1024..QuranTasmeeModelContract.VOCABULARY_SIZE) {
            "حجم قاموس التسميع لا يطابق النموذج المثبت."
        }
        require(vocabulary.keys.all { it in 0 until QuranTasmeeModelContract.VOCABULARY_SIZE }) {
            "قاموس التسميع يحتوي على معرّفات خارج نطاق النموذج."
        }
        val decoder = QuranTasmeeCtcDecoder(vocabulary, blankId = QuranTasmeeModelContract.VOCABULARY_SIZE - 1)

        val tokenTable = HashMap<String, List<Int>>(EXPECTED_AYAH_COUNT)
        JsonReader(InputStreamReader(FileInputStream(ctcFile), Charsets.UTF_8)).use { reader ->
            reader.beginObject()
            while (reader.hasNext()) {
                val key = reader.nextName()
                val parts = key.split(":")
                if (parts.size != 3 || parts[1] != parts[2]) {
                    reader.skipValue()
                    continue
                }
                val ids = ArrayList<Int>()
                reader.beginArray()
                while (reader.hasNext()) ids += reader.nextInt()
                reader.endArray()
                require(ids.isNotEmpty() && ids.all { it in 0 until QuranTasmeeModelContract.VOCABULARY_SIZE }) {
                    "جدول CTC يحتوي على تسلسل رموز غير صالح: $key"
                }
                tokenTable[key] = ids
            }
            reader.endObject()
        }
        require(tokenTable.size == EXPECTED_AYAH_COUNT) {
            "جدول CTC لا يغطي جميع الآيات الـ 6,236."
        }

        val quran = JSONArray(quranFile.readText(Charsets.UTF_8))
        require(quran.length() == EXPECTED_AYAH_COUNT) {
            "ملف مرجع التسميع لا يحتوي على 6,236 آية كاملة."
        }
        val seen = HashSet<String>(EXPECTED_AYAH_COUNT)
        val verses = ArrayList<QuranTasmeeVerseMatcher.VerseText>(EXPECTED_AYAH_COUNT)
        var roundTripMismatchCount = 0
        var previousSurah = 0
        var previousAyah = 0
        for (index in 0 until quran.length()) {
            val item = quran.getJSONObject(index)
            val surah = item.getInt("surah")
            val ayah = item.getInt("ayah")
            require(surah in 1..114 && ayah > 0)
            require(
                if (surah == previousSurah) ayah == previousAyah + 1
                else surah == previousSurah + 1 && ayah == 1
            ) { "تسلسل آيات مرجع التسميع غير مكتمل أو غير مرتب." }
            previousSurah = surah
            previousAyah = ayah
            val reference = "$surah:$ayah:$ayah"
            require(seen.add(reference)) { "مرجع آية مكرر في حزمة التسميع: $reference" }
            val tokenIds = tokenTable[reference]
                ?: error("تسلسل CTC مفقود للآية $surah:$ayah.")
            val canonical = item.optString("text_clean").ifBlank { item.getString("text_uthmani") }
            val decoded = decoder.tokenIdsToText(tokenIds)
            val matchingText = decoded.ifBlank { QuranTasmeeArabicNormalizer.normalize(canonical) }
            require(matchingText.isNotBlank()) { "تعذر تجهيز نص المطابقة للآية $surah:$ayah." }
            if (index % ROUND_TRIP_SAMPLE_STEP == 0 &&
                decoded.isNotBlank() &&
                decoded != QuranTasmeeArabicNormalizer.normalize(canonical)
            ) {
                roundTripMismatchCount++
            }
            verses += QuranTasmeeVerseMatcher.VerseText(surah, ayah, matchingText)
        }
        require(seen.size == EXPECTED_AYAH_COUNT)
        require(verses.map { it.surah }.distinct().size == 114)
        require(verses == verses.sortedWith(compareBy<QuranTasmeeVerseMatcher.VerseText> { it.surah }.thenBy { it.ayah })) {
            "ترتيب آيات مرجع التسميع غير مطابق لترتيب المصحف."
        }
        require(noticeFile.readText(Charsets.UTF_8).contains("Tanzil", ignoreCase = true)) {
            "إشعار مصدر نص القرآن غير موجود أو غير مطابق."
        }
        return LoadedAssets(decoder, verses, roundTripMismatchCount)
    }

    private fun verifyPackageManifest(packageDirectory: File) {
        val manifestFile = File(packageDirectory, MANIFEST_FILE)
        require(manifestFile.isFile) { "بيان حزمة التسميع غير موجود." }
        val manifest = JSONObject(manifestFile.readText(Charsets.UTF_8))
        require(manifest.optString("package_id") == PACKAGE_ID &&
            manifest.optString("package_version") == PACKAGE_VERSION &&
            manifest.optString("model_revision") == MODEL_REVISION &&
            manifest.optString("onnx_runtime_version") == ORT_VERSION &&
            manifest.optString("abi") == "arm64-v8a" &&
            manifest.optInt("quran_ayah_count") == EXPECTED_AYAH_COUNT &&
            manifest.optInt("quran_surah_count") == 114 &&
            manifest.optInt("vocabulary_size") == QuranTasmeeModelContract.VOCABULARY_SIZE &&
            manifest.optInt("blank_id") == QuranTasmeeModelContract.VOCABULARY_SIZE - 1
        ) { "بيان الحزمة لا يطابق إصدار محرك التسميع المعتمد." }

        val root = packageDirectory.canonicalFile
        val files = manifest.getJSONObject("files")
        val modelRecord = files.getJSONObject(MODEL_RELATIVE_PATH)
        require(modelRecord.optLong("size_bytes") == MODEL_SIZE_BYTES &&
            modelRecord.optString("sha256").equals(MODEL_SHA256, ignoreCase = true)
        ) { "بصمة نموذج التسميع في بيان الحزمة غير مطابقة للإصدار المثبت." }
        val required = setOf(
            "model/fastconformer_full_mixed.onnx",
            "data/vocab.json",
            "data/quran_ctc_tokens.json",
            "data/quran.json",
            "data/TANZIL-NOTICE.txt",
            "runtime/classes.jar",
            "runtime/jni/arm64-v8a/libonnxruntime.so",
            "runtime/jni/arm64-v8a/libonnxruntime4j_jni.so"
        )
        require(required.all { files.has(it) }) { "بيان الحزمة لا يسجل جميع الملفات الأساسية." }
        val keys = files.keys()
        while (keys.hasNext()) {
            val relative = keys.next()
            require(!relative.startsWith("/") && relative.split('/').none { it == ".." || it.isBlank() }) {
                "مسار ملف غير آمن داخل بيان الحزمة."
            }
            val file = File(packageDirectory, relative)
            require(file.canonicalFile.path.startsWith(root.path + File.separator) && file.isFile) {
                "ملف مفقود أو خارج مجلد حزمة التسميع: $relative"
            }
            val record = files.getJSONObject(relative)
            require(file.length() == record.getLong("size_bytes") &&
                sha256(file).equals(record.getString("sha256"), ignoreCase = true)
            ) { "فشل التحقق من سلامة ملف حزمة التسميع: $relative" }
        }
    }

    private fun sha256(file: File): String {
        val digest = MessageDigest.getInstance("SHA-256")
        FileInputStream(file).use { input ->
            val buffer = ByteArray(1024 * 1024)
            while (true) {
                val count = input.read(buffer)
                if (count < 0) break
                digest.update(buffer, 0, count)
            }
        }
        return digest.digest().joinToString("") { "%02x".format(it.toInt() and 0xff) }
    }

    private companion object {
        const val MANIFEST_FILE = "manifest.json"
        const val PACKAGE_ID = "tilawi-fastconformer-quran-asr-arm64"
        const val PACKAGE_VERSION = "1.0.0"
        const val MODEL_REVISION = "e9448a0e84f3adb64c28b7a8db501dd8e0e59a84"
        const val ORT_VERSION = "1.28.0"
        const val DATA_DIRECTORY = "data"
        const val MODEL_RELATIVE_PATH = "model/fastconformer_full_mixed.onnx"
        const val VOCAB_FILE = "vocab.json"
        const val CTC_TOKENS_FILE = "quran_ctc_tokens.json"
        const val QURAN_FILE = "quran.json"
        const val NOTICE_FILE = "TANZIL-NOTICE.txt"
        const val EXPECTED_AYAH_COUNT = 6_236
        const val ROUND_TRIP_SAMPLE_STEP = 259
        const val MODEL_SIZE_BYTES = 88_307_366L
        const val MODEL_SHA256 = "4767182cd92975869f81a7e32700b14ca2b04e8dc97a15ff220a8697f4639488"
    }
}
