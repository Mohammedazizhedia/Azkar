package ai.bfb.azkar.quran.standalone

import ai.bfb.azkar.domain.quran.QuranAyahReference
import ai.bfb.azkar.domain.quran.QuranTasmeeAttempt
import ai.bfb.azkar.domain.quran.TextComparisonStatus
import ai.bfb.azkar.quran.ui.QuranTasmeeCardState
import ai.bfb.azkar.quran.ui.QuranTasmeeCenterScreen
import ai.bfb.azkar.quran.ui.QuranTasmeeRecordDialog
import android.Manifest
import android.content.Context
import android.media.MediaPlayer
import android.media.MediaRecorder
import android.os.SystemClock
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.weight
import androidx.compose.material3.Button
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.time.Instant
import java.time.ZoneId
import java.util.UUID

private class QuranPrivateTasmeeRecorder(context: Context) {
    private val root = File(context.applicationContext.filesDir, "quran/tasmee")
    private var recorder: MediaRecorder? = null
    private var output: File? = null
    private var startedAt: Long = 0

    fun start(): File {
        check(recorder == null) { "يوجد تسجيل جارٍ بالفعل." }
        check(root.exists() || root.mkdirs()) { "تعذر إنشاء مجلد التسجيلات الخاصة." }
        val file = File(root, "tasmee-${UUID.randomUUID()}.m4a")
        val active = MediaRecorder()
        try {
            active.setAudioSource(MediaRecorder.AudioSource.MIC)
            active.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
            active.setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
            active.setAudioEncodingBitRate(96_000)
            active.setAudioSamplingRate(44_100)
            active.setOutputFile(file.absolutePath)
            active.prepare()
            active.start()
            recorder = active
            output = file
            startedAt = SystemClock.elapsedRealtime()
            return file
        } catch (failure: Exception) {
            runCatching { active.release() }
            file.delete()
            throw failure
        }
    }

    fun stop(): Pair<File, Long> {
        val active = recorder ?: error("لا يوجد تسجيل جارٍ.")
        val file = output ?: error("ملف التسجيل غير موجود.")
        val duration = (SystemClock.elapsedRealtime() - startedAt).coerceAtLeast(0)
        try {
            active.stop()
            active.release()
        } catch (failure: Exception) {
            file.delete()
            throw failure
        } finally {
            recorder = null
            output = null
            startedAt = 0
        }
        check(file.isFile && file.length() > 0L) { "التسجيل الناتج فارغ." }
        return file to duration
    }

    fun cancel() {
        val active = recorder
        val file = output
        recorder = null
        output = null
        startedAt = 0
        runCatching { active?.stop() }
        runCatching { active?.release() }
        file?.delete()
    }
}

@Composable
fun QuranStandaloneTasmeeScreen(host: QuranStandaloneHostServices, onBack: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val recorder = remember { QuranPrivateTasmeeRecorder(context) }
    var attempts by remember { mutableStateOf<List<QuranTasmeeAttempt>>(emptyList()) }
    var surahNames by remember { mutableStateOf<Map<Int, String>>(emptyMap()) }
    var recordDialogOpen by remember { mutableStateOf(false) }
    var pendingReference by remember { mutableStateOf<QuranAyahReference?>(null) }
    var isRecording by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var player by remember { mutableStateOf<MediaPlayer?>(null) }

    suspend fun refresh() {
        attempts = withContext(Dispatchers.IO) { host.studyRepository.tasmeeAttempts() }
    }

    LaunchedEffect(host) {
        refresh()
        surahNames = withContext(Dispatchers.IO) {
            host.offlineQuranPackageRepository.load()?.surahArabicNames.orEmpty()
        }
    }

    fun surahName(number: Int): String = surahNames[number] ?: "سورة $number"
    DisposableEffect(recorder) {
        onDispose {
            recorder.cancel()
            runCatching { player?.release() }
        }
    }

    fun beginRecording(reference: QuranAyahReference) {
        try {
            recorder.start()
            pendingReference = reference
            isRecording = true
            error = null
        } catch (failure: Exception) {
            error = failure.message ?: "تعذر بدء التسجيل الصوتي."
            pendingReference = null
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        val reference = pendingReference
        if (granted && reference != null) beginRecording(reference)
        else error = "يلزم السماح باستخدام الميكروفون لبدء التسميع."
    }

    Surface(Modifier.fillMaxSize(), color = Color(0xFF101512)) {
        Column(Modifier.fillMaxSize().padding(horizontal = 10.dp, vertical = 6.dp)) {
            TextButton(onClick = {
                recorder.cancel()
                isRecording = false
                onBack()
            }) { Text("رجوع", color = Color(0xFFC6A66A)) }
            error?.let { Text(it, color = Color(0xFFE6A09A), fontSize = 11.sp) }
            if (isRecording) {
                Text("التسجيل جارٍ • سورة ${surahName(requireNotNull(pendingReference).surah)} • آية ${pendingReference!!.ayah}",
                    color = Color(0xFFE7E0D1), fontSize = 14.sp)
                Button(onClick = {
                    val reference = pendingReference
                    try {
                        val (file, duration) = recorder.stop()
                        if (reference != null) {
                            val attempt = QuranTasmeeAttempt(
                                planId = null,
                                references = listOf(reference),
                                privateRecordingLocation = file.absolutePath,
                                durationMillis = duration,
                                mistakes = emptyList(),
                                textComparisonStatus = TextComparisonStatus.NOT_RUN,
                                createdAtEpochMillis = System.currentTimeMillis()
                            )
                            scope.launch {
                                try {
                                    withContext(Dispatchers.IO) { host.studyRepository.saveTasmeeAttempt(attempt) }
                                    refresh()
                                } catch (failure: Exception) {
                                    file.delete()
                                    error = failure.message ?: "تعذر حفظ سجل التسميع."
                                }
                            }
                        } else file.delete()
                        pendingReference = null
                        isRecording = false
                    } catch (failure: Exception) {
                        recorder.cancel()
                        pendingReference = null
                        isRecording = false
                        error = failure.message ?: "تعذر إيقاف التسجيل."
                    }
                }) { Text("إيقاف وحفظ التسجيل") }
            }
            QuranTasmeeCenterScreen(
                attempts = attempts.map { attempt ->
                    val reference = attempt.references.first()
                    QuranTasmeeCardState(
                        id = attempt.id,
                        title = "سورة ${surahName(reference.surah)} • آية ${reference.ayah}",
                        dateLabel = Instant.ofEpochMilli(attempt.createdAtEpochMillis).atZone(ZoneId.systemDefault()).toLocalDate().toString(),
                        durationLabel = "${(attempt.durationMillis / 1000L)} ثانية",
                        mistakeCount = attempt.mistakes.size,
                        hasPrivateRecording = attempt.privateRecordingLocation?.let { File(it).isFile } == true
                    )
                },
                onRecord = { recordDialogOpen = true },
                onReplay = { id ->
                    val file = attempts.firstOrNull { it.id == id }?.privateRecordingLocation?.let(::File)
                    if (file == null || !file.isFile) error = "ملف التسجيل غير موجود."
                    else {
                        runCatching {
                            player?.release()
                            MediaPlayer().also { media ->
                                player = media
                                media.setDataSource(file.absolutePath)
                                media.setOnPreparedListener { it.start() }
                                media.setOnCompletionListener { it.release(); if (player === it) player = null }
                                media.prepareAsync()
                            }
                        }.onFailure { error = it.message ?: "تعذر تشغيل التسجيل." }
                    }
                },
                onDelete = { id ->
                    scope.launch {
                        val attempt = attempts.firstOrNull { it.id == id }
                        attempt?.privateRecordingLocation?.let { File(it).delete() }
                        withContext(Dispatchers.IO) { host.studyRepository.deleteTasmeeRecording(id) }
                        refresh()
                    }
                },
                modifier = Modifier.weight(1f)
            )
        }
    }

    if (recordDialogOpen) {
        QuranTasmeeRecordDialog(
            surahAyahCount = ai.bfb.azkar.quranws.QuranWsHafsTextSource::surahAyahCount,
            onDismiss = { recordDialogOpen = false },
            onStart = { reference ->
                recordDialogOpen = false
                pendingReference = reference
                if (ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) ==
                    android.content.pm.PackageManager.PERMISSION_GRANTED
                ) beginRecording(reference)
                else permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
            }
        )
    }
}
