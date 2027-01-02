package ai.bfb.azkar.quran.standalone

import androidx.compose.material3.MaterialTheme
import ai.bfb.azkar.QuranRecitationCatalog
import ai.bfb.azkar.QuranRecitationOption
import ai.bfb.azkar.data.quran.QuranRecitationLibraryStore
import ai.bfb.azkar.quran.ui.QuranRecitationCardState
import ai.bfb.azkar.quran.ui.QuranRecitationCenterScreen
import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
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
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun QuranStandaloneRecitationsScreen(
    player: ai.bfb.azkar.QuranAyahAudioPlayer,
    onPlaybackChanged: (label: String?, playing: Boolean) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current.applicationContext
    val scope = rememberCoroutineScope()
    val library = remember { QuranRecitationLibraryStore(context, java.io.File(context.filesDir, "quran-standalone/recitations")) }
    var recitations by remember { mutableStateOf<List<QuranRecitationOption>>(emptyList()) }
    var selected by remember { mutableStateOf<QuranRecitationOption?>(null) }
    var playingSurah by remember { mutableStateOf<Int?>(null) }
    var isPlaying by remember { mutableStateOf(false) }
    var loading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }
    var searchQuery by remember { mutableStateOf("") }
    var downloadedSurahSets by remember { mutableStateOf<Map<String, Set<Int>>>(emptyMap()) }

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


    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(Modifier.fillMaxSize().padding(horizontal = 10.dp, vertical = 6.dp)) {
            ai.bfb.azkar.quran.ui.QuranBackAction(onClick = onBack, tint = MaterialTheme.colorScheme.secondary)
            error?.let { Text(it, color = MaterialTheme.colorScheme.error, fontSize = 11.sp) }
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                label = { Text("ابحث باسم القارئ أو الرواية") }
            )
            val visibleRecitations = recitations.filter { item ->
                searchQuery.isBlank() ||
                    item.reciterName.contains(searchQuery.trim(), ignoreCase = true) ||
                    item.recitationName.contains(searchQuery.trim(), ignoreCase = true)
            }
            QuranRecitationCenterScreen(
                recitations = visibleRecitations.map { item ->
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
                modifier = Modifier.weight(1f),
                emptyTitle = when {
                    loading -> "جارٍ تحميل فهرس القراء…"
                    searchQuery.isNotBlank() -> "لا توجد نتائج مطابقة"
                    else -> "لا توجد تلاوات متاحة"
                },
                emptyDescription = when {
                    loading -> "يتم قراءة فهرس القراء والروايات."
                    searchQuery.isNotBlank() -> "غيّر اسم القارئ أو الرواية وحاول مجددًا."
                    else -> "لا توجد تلاوات في الفهرس الحالي."
                }
            )
        }
    }

    selected?.let { recitation ->
        AlertDialog(
            onDismissRequest = { selected = null },
            title = { Text(recitation.reciterName) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(recitation.recitationName, color = MaterialTheme.colorScheme.secondary, fontSize = 11.sp)
                    Text("التسجيلات المتاحة: ${recitation.surahCount}", fontSize = 11.sp)
                    Text(
                        "يمكن الاستماع مباشرة، أو تشغيل السور المحفوظة محليًا. التنزيل الجديد متوقف حتى توثيق حقوق إعادة التوزيع.",
                        fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    LazyColumn(modifier = Modifier.heightIn(max = 360.dp)) {
                        items(recitation.availableSurahs, key = { it }) { surah ->
                            val downloaded = surah in downloadedSurahSets[recitation.code].orEmpty()
                            Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                                TextButton(
                                    onClick = {
                                        if (playingSurah == surah && isPlaying) {
                                            player.stop()
                                            isPlaying = false
                                            onPlaybackChanged(null, false)
                                        } else {
                                            scope.launch {
                                                try {
                                                    val audioUri = withContext(Dispatchers.IO) {
                                                        if (downloaded) Uri.fromFile(library.fileFor(recitation.code, surah)).toString()
                                                        else QuranRecitationCatalog.surahAudioUrl(recitation.code, surah)
                                                    }
                                                    playingSurah = surah
                                                    player.play(audioUri, 0, { playing ->
                                                        isPlaying = playing
                                                        onPlaybackChanged(
                                                            if (playing) "${recitation.reciterName} • سورة $surah" else null,
                                                            playing
                                                        )
                                                    }, { failure ->
                                                        error = failure
                                                        onPlaybackChanged(null, false)
                                                    })
                                                } catch (failure: Exception) {
                                                    error = failure.message ?: "تعذر تشغيل التلاوة."
                                                }
                                            }
                                        }
                                    }
                                ) {
                                    Text(
                                        "${if (playingSurah == surah && isPlaying) "إيقاف" else "استماع"} • سورة $surah${if (downloaded) " • محفوظة محليًا" else ""}",
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                                if (!downloaded) {
                                    Text(
                                        "التنزيل دون اتصال متوقف مؤقتًا حتى توثيق حقوق إعادة توزيع هذا التسجيل.",
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        fontSize = 10.sp
                                    )
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = {
                player.stop()
                isPlaying = false
                onPlaybackChanged(null, false)
                selected = null
            }) { Text("إغلاق") } }
        )
    }
}
