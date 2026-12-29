package ai.bfb.azkar.quran.standalone

import ai.bfb.azkar.QuranAyahAudioPlayer
import ai.bfb.azkar.QuranRecitationCatalog
import ai.bfb.azkar.QuranRecitationOption
import ai.bfb.azkar.data.quran.QuranRecitationDownloadWorker
import ai.bfb.azkar.data.quran.QuranRecitationLibraryStore
import ai.bfb.azkar.quran.ui.QuranRecitationCardState
import ai.bfb.azkar.quran.ui.QuranRecitationCenterScreen
import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.work.Constraints
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkInfo
import androidx.work.WorkManager
import androidx.work.workDataOf
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun QuranStandaloneRecitationsScreen(onBack: () -> Unit) {
    val context = LocalContext.current.applicationContext
    val scope = rememberCoroutineScope()
    val player = remember { QuranAyahAudioPlayer(context) }
    val library = remember { QuranRecitationLibraryStore(context, java.io.File(context.filesDir, "quran-standalone/recitations")) }
    var recitations by remember { mutableStateOf<List<QuranRecitationOption>>(emptyList()) }
    var selected by remember { mutableStateOf<QuranRecitationOption?>(null) }
    var playingSurah by remember { mutableStateOf<Int?>(null) }
    var isPlaying by remember { mutableStateOf(false) }
    var loading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }
    var downloadStates by remember { mutableStateOf<Map<Int, WorkInfo?>>(emptyMap()) }
    var downloadedSurahSets by remember { mutableStateOf<Map<String, Set<Int>>>(emptyMap()) }

    DisposableEffect(player) {
        onDispose { player.stop() }
    }

    LaunchedEffect(Unit) {
        loading = true
        try {
            val loadedRecitations = withContext(Dispatchers.IO) { QuranRecitationCatalog.load(context) }
            recitations = loadedRecitations
            downloadedSurahSets = withContext(Dispatchers.IO) {
                loadedRecitations.associate { it.code to library.downloadedSurahs(it.code) }
            }
            error = null
        } catch (failure: Exception) {
            error = failure.message ?: "تعذر تحميل فهرس القراء."
        } finally {
            loading = false
        }
    }

    LaunchedEffect(selected?.code) {
        val code = selected?.code ?: return@LaunchedEffect
        while (true) {
            val surahs = selected?.availableSurahs.orEmpty()
            val states = withContext(Dispatchers.IO) {
                surahs.associateWith { surah ->
                    runCatching {
                        WorkManager.getInstance(context)
                            .getWorkInfosForUniqueWork(QuranRecitationDownloadWorker.uniqueWorkName(code, surah))
                            .get().firstOrNull()
                    }.getOrNull()
                }
            }
            downloadStates = states
            val knownDownloaded = downloadedSurahSets[code].orEmpty()
            val newlyVerified = withContext(Dispatchers.IO) {
                states.filter { (surah, work) ->
                    surah !in knownDownloaded && work?.state == WorkInfo.State.SUCCEEDED &&
                        library.isDownloaded(code, surah)
                }.keys
            }
            if (newlyVerified.isNotEmpty()) {
                downloadedSurahSets = downloadedSurahSets + (code to (knownDownloaded + newlyVerified))
            }
            delay(1_500)
        }
    }

    Surface(Modifier.fillMaxSize(), color = Color(0xFF101512)) {
        Column(Modifier.fillMaxSize().padding(horizontal = 10.dp, vertical = 6.dp)) {
            TextButton(onClick = onBack) { Text("رجوع", color = Color(0xFFC6A66A)) }
            if (loading) Text("جارٍ تحميل فهرس القراء…", color = Color(0xFFE7E0D1))
            error?.let { Text(it, color = Color(0xFFE6A09A), fontSize = 11.sp) }
            QuranRecitationCenterScreen(
                recitations = recitations.map { item ->
                    QuranRecitationCardState(
                        code = item.code,
                        reciter = item.reciterName,
                        riwayah = item.recitationName,
                        coverageLabel = "السور المتاحة: ${item.surahCount}",
                        downloadedCount = downloadedSurahSets[item.code].orEmpty().size,
                        totalAvailable = item.surahCount
                    )
                },
                onOpenLibrary = { code -> selected = recitations.firstOrNull { it.code == code } },
                modifier = Modifier.weight(1f)
            )
        }
    }

    selected?.let { recitation ->
        AlertDialog(
            onDismissRequest = { selected = null },
            title = { Text(recitation.reciterName) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(recitation.recitationName, color = Color(0xFF9B7B42), fontSize = 11.sp)
                    Text("التسجيلات المتاحة: ${recitation.surahCount}", fontSize = 11.sp)
                    Text(
                        "التنزيل يحفظ ملف السورة وتوقيتات الآيات محليًا مع التحقق من الحجم والبصمة. التنزيل عبر Wi‑Fi افتراضيًا.",
                        fontSize = 10.sp, color = Color(0xFF777777)
                    )
                    LazyColumn(modifier = Modifier.heightIn(max = 360.dp)) {
                        items(recitation.availableSurahs, key = { it }) { surah ->
                            val downloaded = surah in downloadedSurahSets[recitation.code].orEmpty()
                            val workName = QuranRecitationDownloadWorker.uniqueWorkName(recitation.code, surah)
                            val work = downloadStates[surah]
                            val progress = work?.progress?.getInt(QuranRecitationDownloadWorker.KEY_PROGRESS, 0) ?: 0
                            Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                                TextButton(
                                    onClick = {
                                        if (playingSurah == surah && isPlaying) {
                                            player.stop()
                                            isPlaying = false
                                        } else {
                                            scope.launch {
                                                try {
                                                    val audioUri = withContext(Dispatchers.IO) {
                                                        if (downloaded) Uri.fromFile(library.fileFor(recitation.code, surah)).toString()
                                                        else QuranRecitationCatalog.surahAudioUrl(recitation.code, surah)
                                                    }
                                                    playingSurah = surah
                                                    player.play(audioUri, 0, { isPlaying = it }, { error = it })
                                                } catch (failure: Exception) {
                                                    error = failure.message ?: "تعذر تشغيل التلاوة."
                                                }
                                            }
                                        }
                                    }
                                ) {
                                    Text(
                                        "${if (playingSurah == surah && isPlaying) "إيقاف" else "استماع"} • سورة $surah${if (downloaded) " • محفوظة محليًا" else ""}",
                                        color = Color(0xFF17483D)
                                    )
                                }
                                if (!downloaded) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        TextButton(onClick = {
                                            val request = OneTimeWorkRequestBuilder<QuranRecitationDownloadWorker>()
                                                .setConstraints(Constraints.Builder().setRequiredNetworkType(NetworkType.UNMETERED).build())
                                                .setInputData(workDataOf(
                                                    QuranRecitationDownloadWorker.KEY_READ_CODE to recitation.code,
                                                    QuranRecitationDownloadWorker.KEY_SURAH to surah,
                                                    QuranRecitationDownloadWorker.KEY_STORAGE_DIRECTORY to "quran-standalone/recitations"
                                                ))
                                                .addTag(QuranRecitationDownloadWorker.tagName(recitation.code, surah))
                                                .build()
                                            val policy = if (work?.state in setOf(WorkInfo.State.FAILED, WorkInfo.State.CANCELLED, WorkInfo.State.SUCCEEDED)) ExistingWorkPolicy.REPLACE else ExistingWorkPolicy.KEEP
                                            WorkManager.getInstance(context).enqueueUniqueWork(workName, policy, request)
                                        }) {
                                            Text(
                                                when (work?.state) {
                                                    WorkInfo.State.RUNNING, WorkInfo.State.ENQUEUED, WorkInfo.State.BLOCKED -> "جارٍ التنزيل $progress%"
                                                    WorkInfo.State.FAILED -> "إعادة التنزيل"
                                                    else -> "تنزيل دون اتصال"
                                                },
                                                color = Color(0xFF9B7B42), fontSize = 10.sp
                                            )
                                        }
                                        if (work?.state == WorkInfo.State.RUNNING || work?.state == WorkInfo.State.ENQUEUED) {
                                            TextButton(onClick = { WorkManager.getInstance(context).cancelUniqueWork(workName) }) {
                                                Text("إيقاف", color = Color(0xFF9B7B42), fontSize = 10.sp)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { player.stop(); isPlaying = false; selected = null }) { Text("إغلاق") } }
        )
    }
}
