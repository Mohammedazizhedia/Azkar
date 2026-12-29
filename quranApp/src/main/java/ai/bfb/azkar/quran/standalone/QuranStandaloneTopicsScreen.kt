package ai.bfb.azkar.quran.standalone

import ai.bfb.azkar.data.quranws.QuranWsHafsTextSource
import ai.bfb.azkar.domain.quran.QuranTopic
import ai.bfb.azkar.domain.quran.QuranTopicAyahLink
import ai.bfb.azkar.quran.ui.QuranTopicAyahDialog
import ai.bfb.azkar.quran.ui.QuranTopicCardState
import ai.bfb.azkar.quran.ui.QuranTopicDetailDialog
import ai.bfb.azkar.quran.ui.QuranTopicEditorDialog
import ai.bfb.azkar.quran.ui.QuranTopicsCenterScreen
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.weight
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
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun QuranStandaloneTopicsScreen(
    host: QuranStandaloneHostServices,
    onBack: () -> Unit
) {
    val scope = rememberCoroutineScope()
    var topics by remember { mutableStateOf<List<QuranTopic>>(emptyList()) }
    var linkCounts by remember { mutableStateOf<Map<String, Int>>(emptyMap()) }
    var selectedTopic by remember { mutableStateOf<QuranTopic?>(null) }
    var selectedLinks by remember { mutableStateOf<List<QuranTopicAyahLink>>(emptyList()) }
    var editingTopic by remember { mutableStateOf<QuranTopic?>(null) }
    var editorOpen by remember { mutableStateOf(false) }
    var linkOpen by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

    suspend fun refresh() {
        try {
            val loaded = withContext(Dispatchers.IO) { host.studyRepository.topics() }
            topics = loaded
            linkCounts = loaded.associate { topic ->
                topic.id to withContext(Dispatchers.IO) { host.studyRepository.topicLinks(topic.id).size }
            }
            error = null
        } catch (failure: Exception) {
            error = failure.message ?: "تعذر تحميل الموضوعات المحفوظة."
        }
    }

    LaunchedEffect(host) { refresh() }

    Surface(Modifier.fillMaxSize(), color = Color(0xFF101512)) {
        Column(Modifier.fillMaxSize().padding(horizontal = 10.dp, vertical = 6.dp)) {
            TextButton(onClick = onBack) { Text("رجوع", color = Color(0xFFC6A66A)) }
            error?.let { Text(it, color = Color(0xFFE6A09A), modifier = Modifier.padding(8.dp)) }
            QuranTopicsCenterScreen(
                topics = topics.map {
                    QuranTopicCardState(
                        id = it.id,
                        title = it.title,
                        description = it.description,
                        ayahCount = linkCounts[it.id] ?: 0,
                        sourceEdition = "${it.sourceName} • ${it.edition}"
                    )
                },
                onOpenTopic = { id ->
                    scope.launch {
                        val topic = topics.firstOrNull { it.id == id } ?: return@launch
                        selectedTopic = topic
                        selectedLinks = withContext(Dispatchers.IO) { host.studyRepository.topicLinks(id) }
                    }
                },
                onCreateTopic = {
                    editingTopic = null
                    editorOpen = true
                },
                modifier = Modifier.weight(1f)
            )
        }
    }

    if (editorOpen) {
        QuranTopicEditorDialog(
            existing = editingTopic,
            onDismiss = { editorOpen = false },
            onSave = { topic ->
                scope.launch {
                    try {
                        withContext(Dispatchers.IO) { host.studyRepository.saveTopic(topic) }
                        editorOpen = false
                        refresh()
                    } catch (failure: Exception) {
                        error = failure.message ?: "تعذر حفظ الموضوع."
                    }
                }
            }
        )
    }

    selectedTopic?.let { topic ->
        QuranTopicDetailDialog(
            topic = topic,
            links = selectedLinks,
            onDismiss = { selectedTopic = null },
            onAddAyah = { linkOpen = true },
            onEdit = {
                editingTopic = topic
                selectedTopic = null
                editorOpen = true
            }
        )
    }

    if (linkOpen && selectedTopic != null) {
        QuranTopicAyahDialog(
            surahAyahCount = QuranWsHafsTextSource::surahAyahCount,
            onDismiss = { linkOpen = false },
            onSave = { reference, relation ->
                val topic = selectedTopic ?: return@QuranTopicAyahDialog
                scope.launch {
                    try {
                        val updated = selectedLinks + QuranTopicAyahLink(topic.id, reference, relation)
                        withContext(Dispatchers.IO) { host.studyRepository.replaceTopicLinks(topic.id, updated) }
                        selectedLinks = withContext(Dispatchers.IO) { host.studyRepository.topicLinks(topic.id) }
                        linkOpen = false
                        refresh()
                    } catch (failure: Exception) {
                        error = failure.message ?: "تعذر ربط الآية بالموضوع."
                    }
                }
            }
        )
    }
}
