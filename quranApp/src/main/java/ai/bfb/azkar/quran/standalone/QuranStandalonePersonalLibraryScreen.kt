package ai.bfb.azkar.quran.standalone

import androidx.compose.material3.MaterialTheme
import ai.bfb.azkar.data.quran.QuranReaderLibraryStore
import ai.bfb.azkar.domain.quran.QuranBookmark
import ai.bfb.azkar.domain.quran.QuranReaderNote
import ai.bfb.azkar.domain.quran.QuranAyahReference
import ai.bfb.azkar.domain.quran.QuranStudyCollection
import ai.bfb.azkar.domain.quran.QuranStudyCenterRepository
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun QuranStandalonePersonalLibraryScreen(
    store: QuranReaderLibraryStore,
    studyRepository: QuranStudyCenterRepository,
    onBack: () -> Unit,
    onOpenPage: (Int) -> Unit,
    onSearch: (String) -> Unit
) {
    val scope = rememberCoroutineScope()
    var bookmarks by remember { mutableStateOf<List<QuranBookmark>>(emptyList()) }
    var history by remember { mutableStateOf<List<String>>(emptyList()) }
    var notes by remember { mutableStateOf<List<QuranReaderNote>>(emptyList()) }
    var collections by remember { mutableStateOf<List<QuranStudyCollection>>(emptyList()) }
    var createCollection by remember { mutableStateOf(false) }
    var collectionTitle by remember { mutableStateOf("") }
    var selectedReferences by remember { mutableStateOf<Set<QuranAyahReference>>(emptySet()) }
    var openedCollection by remember { mutableStateOf<QuranStudyCollection?>(null) }
    var editingNote by remember { mutableStateOf<QuranReaderNote?>(null) }
    var noteDraft by remember { mutableStateOf("") }
    var editingCollection by remember { mutableStateOf<QuranStudyCollection?>(null) }
    var deleteCollectionCandidate by remember { mutableStateOf<QuranStudyCollection?>(null) }

    suspend fun refresh() {
        val snapshot = withContext(Dispatchers.IO) {
            Triple(store.bookmarks(), store.notes(), store.searchHistory())
        }
        bookmarks = snapshot.first
        notes = snapshot.second
        history = snapshot.third
        collections = withContext(Dispatchers.IO) { studyRepository.collections() }
    }

    LaunchedEffect(store) { refresh() }

    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        LazyColumn(
            Modifier.fillMaxSize().padding(horizontal = 12.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            item(key = "library-header") {
                Column(Modifier.fillMaxWidth()) {
                    ai.bfb.azkar.quran.ui.QuranBackAction(onClick = onBack, tint = MaterialTheme.colorScheme.secondary)
                    Text("مكتبتي القرآنية", color = MaterialTheme.colorScheme.secondary, fontSize = 22.sp)
                    Text("كل محفوظاتك وملاحظاتك وسجل البحث في قائمة واحدة.", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp)
                }
            }

            item(key = "bookmarks-heading") {
                SectionHeading("المواضع المحفوظة", bookmarks.size)
            }
            if (bookmarks.isEmpty()) {
                item(key = "bookmarks-empty") {
                    EmptyLibrarySection("لم تحفظ مواضع بعد. استخدم «حفظ موضع» من المصحف.")
                }
            } else {
                items(bookmarks, key = { "bookmark-${it.key}" }) { bookmark ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Row(
                            Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            TextButton(onClick = { onOpenPage(bookmark.pageNumber) }, modifier = Modifier.weight(1f)) {
                                Text(
                                    "${bookmark.label.ifBlank { "موضع محفوظ" }} • سورة ${bookmark.surahNumber} • آية ${bookmark.ayahNumber} • صفحة ${bookmark.pageNumber}",
                                    color = MaterialTheme.colorScheme.onSurface, fontSize = 11.sp
                                )
                            }
                            TextButton(onClick = {
                                scope.launch {
                                    withContext(Dispatchers.IO) { store.removeBookmark(bookmark.surahNumber, bookmark.ayahNumber) }
                                    refresh()
                                }
                            }) { Text("حذف", color = MaterialTheme.colorScheme.error, fontSize = 10.sp) }
                        }
                    }
                }
            }

            item(key = "notes-heading") {
                SectionHeading("ملاحظات الدراسة", notes.size)
            }
            if (notes.isEmpty()) {
                item(key = "notes-empty") {
                    EmptyLibrarySection("لا توجد ملاحظات محفوظة. أضف ملاحظة من شريط المصحف.")
                }
            } else {
                items(notes, key = { "note-${it.id}" }) { note ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("سورة ${note.surahNumber} • آية ${note.ayahNumber} • صفحة ${note.pageNumber}", color = MaterialTheme.colorScheme.secondary, fontSize = 10.sp)
                            Text(note.content, color = MaterialTheme.colorScheme.onSurface, fontSize = 12.sp)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                TextButton(onClick = { onOpenPage(note.pageNumber) }) { Text("فتح الموضع", color = MaterialTheme.colorScheme.secondary, fontSize = 10.sp) }
                                TextButton(onClick = { editingNote = note; noteDraft = note.content }) { Text("تعديل", color = MaterialTheme.colorScheme.secondary, fontSize = 10.sp) }
                                TextButton(onClick = {
                                    scope.launch {
                                        withContext(Dispatchers.IO) { store.deleteNote(note.id) }
                                        refresh()
                                    }
                                }) { Text("حذف", color = MaterialTheme.colorScheme.error, fontSize = 10.sp) }
                            }
                        }
                    }
                }
            }


            item(key = "collections-heading") {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    SectionHeading("مجموعاتي القرآنية", collections.size)
                    TextButton(onClick = {
                        editingCollection = null
                        collectionTitle = ""
                        selectedReferences = (bookmarks.map { QuranAyahReference(it.surahNumber, it.ayahNumber) } +
                            notes.map { QuranAyahReference(it.surahNumber, it.ayahNumber) }).toSet()
                        createCollection = true
                    }) { Text("إنشاء مجموعة", color = MaterialTheme.colorScheme.secondary, fontSize = 10.sp) }
                }
            }
            if (collections.isEmpty()) {
                item(key = "collections-empty") {
                    EmptyLibrarySection("أنشئ مجموعة لتجميع مواضع الآيات التي تتابعها.")
                }
            } else {
                items(collections, key = { "collection-${it.id}" }) { collection ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        TextButton(onClick = { openedCollection = collection }, modifier = Modifier.fillMaxWidth()) {
                            Column(Modifier.fillMaxWidth()) {
                                Text(collection.title, color = MaterialTheme.colorScheme.onSurface, fontSize = 13.sp)
                                Text("${collection.ayahs.size} موضع آية • ${collection.topicIds.size} موضوع مرتبط",
                                    color = MaterialTheme.colorScheme.secondary, fontSize = 10.sp)
                            }
                        }
                    }
                }
            }

            item(key = "history-heading") {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    SectionHeading("عمليات البحث الأخيرة", history.size)
                    if (history.isNotEmpty()) {
                        TextButton(onClick = {
                            scope.launch {
                                withContext(Dispatchers.IO) { store.clearSearchHistory() }
                                refresh()
                            }
                        }) { Text("مسح السجل", color = MaterialTheme.colorScheme.error, fontSize = 10.sp) }
                    }
                }
            }
            if (history.isEmpty()) {
                item(key = "history-empty") {
                    EmptyLibrarySection("لا يوجد سجل بحث.")
                }
            } else {
                items(history, key = { "search-${it}" }) { query ->
                    TextButton(onClick = { onSearch(query) }, modifier = Modifier.fillMaxWidth()) {
                        Text(query, color = MaterialTheme.colorScheme.secondary, fontSize = 11.sp)
                    }
                }
            }
        }
    }

    if (createCollection) {
        val candidates = (bookmarks.map { QuranAyahReference(it.surahNumber, it.ayahNumber) } +
            notes.map { QuranAyahReference(it.surahNumber, it.ayahNumber) } +
            editingCollection?.ayahs.orEmpty()).distinct()
        AlertDialog(
            onDismissRequest = { createCollection = false; editingCollection = null },
            title = { Text(if (editingCollection == null) "إنشاء مجموعة قرآنية" else "تعديل المجموعة القرآنية") },
            text = {
                Column {
                    OutlinedTextField(
                        value = collectionTitle,
                        onValueChange = { collectionTitle = it.take(80) },
                        label = { Text("اسم المجموعة") },
                        singleLine = true
                    )
                    Text("اختر مواضع الآيات المحفوظة لإضافتها:", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp)
                    LazyColumn(Modifier.heightIn(max = 260.dp)) {
                        items(candidates, key = { "candidate-${it.surah}-${it.ayah}" }) { reference ->
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("سورة ${reference.surah} • آية ${reference.ayah}", color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.weight(1f))
                                Checkbox(
                                    checked = reference in selectedReferences,
                                    onCheckedChange = { checked ->
                                        selectedReferences = if (checked) selectedReferences + reference else selectedReferences - reference
                                    }
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val title = collectionTitle.trim()
                    if (title.isNotEmpty()) {
                        scope.launch {
                            withContext(Dispatchers.IO) {
                                val existing = editingCollection
                                studyRepository.saveCollection(
                                    existing?.copy(title = title, ayahs = selectedReferences)
                                        ?: QuranStudyCollection(title = title, ayahs = selectedReferences, createdAtEpochMillis = System.currentTimeMillis())
                                )
                            }
                            createCollection = false
                            editingCollection = null
                            refresh()
                        }
                    }
                }) { Text("حفظ المجموعة") }
            },
            dismissButton = { TextButton(onClick = { createCollection = false; editingCollection = null }) { Text("إلغاء") } }
        )
    }
    editingNote?.let { note ->
        AlertDialog(
            onDismissRequest = { editingNote = null },
            title = { Text("تعديل الملاحظة") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("سورة ${note.surahNumber} • آية ${note.ayahNumber} • صفحة ${note.pageNumber}", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp)
                    OutlinedTextField(
                        value = noteDraft,
                        onValueChange = { noteDraft = it.take(4_000) },
                        label = { Text("نص الملاحظة") },
                        minLines = 3
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val content = noteDraft.trim()
                    if (content.isNotEmpty()) {
                        scope.launch {
                            withContext(Dispatchers.IO) {
                                store.saveNote(note.copy(content = content, updatedAtEpochMillis = System.currentTimeMillis()))
                            }
                            editingNote = null
                            refresh()
                        }
                    }
                }, enabled = noteDraft.isNotBlank()) { Text("حفظ التعديل") }
            },
            dismissButton = { TextButton(onClick = { editingNote = null }) { Text("إلغاء") } }
        )
    }

    deleteCollectionCandidate?.let { collection ->
        AlertDialog(
            onDismissRequest = { deleteCollectionCandidate = null },
            title = { Text("حذف المجموعة؟") },
            text = { Text("سيتم حذف «${collection.title}» من مكتبتك. لن تُحذف الآيات أو الملاحظات أو الموضوعات الأصلية.") },
            confirmButton = {
                TextButton(onClick = {
                    scope.launch {
                        withContext(Dispatchers.IO) { studyRepository.deleteCollection(collection.id) }
                        deleteCollectionCandidate = null
                        refresh()
                    }
                }) { Text("حذف المجموعة", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = { TextButton(onClick = { deleteCollectionCandidate = null }) { Text("إلغاء") } }
        )
    }

    openedCollection?.let { collection ->
        AlertDialog(
            onDismissRequest = { openedCollection = null },
            title = { Text(collection.title) },
            text = {
                LazyColumn(Modifier.heightIn(max = 320.dp)) {
                    items(collection.ayahs.sortedWith(compareBy<QuranAyahReference> { it.surah }.thenBy { it.ayah }),
                        key = { "collection-ayah-${it.surah}-${it.ayah}" }) { reference ->
                        val page = bookmarks.firstOrNull { it.surahNumber == reference.surah && it.ayahNumber == reference.ayah }?.pageNumber
                            ?: notes.firstOrNull { it.surahNumber == reference.surah && it.ayahNumber == reference.ayah }?.pageNumber
                        TextButton(
                            onClick = { if (page != null) { openedCollection = null; onOpenPage(page) } },
                            enabled = page != null
                        ) {
                            Text("سورة ${reference.surah} • آية ${reference.ayah}${page?.let { " • صفحة $it" } ?: ""}",
                                color = if (page != null) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            },
            confirmButton = {
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    TextButton(onClick = {
                        editingCollection = collection
                        collectionTitle = collection.title
                        selectedReferences = collection.ayahs
                        openedCollection = null
                        createCollection = true
                    }) { Text("تعديل") }
                    TextButton(onClick = { deleteCollectionCandidate = collection; openedCollection = null }) {
                        Text("حذف", color = MaterialTheme.colorScheme.error)
                    }
                    TextButton(onClick = { openedCollection = null }) { Text("إغلاق") }
                }
            }
        )
    }

}

@Composable
private fun SectionHeading(title: String, count: Int) {
    Text("$title • $count", color = MaterialTheme.colorScheme.onSurface, fontSize = 14.sp, modifier = Modifier.padding(top = 10.dp))
}

@Composable
private fun EmptyLibrarySection(message: String) {
    Text(message, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp, modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp))
}

