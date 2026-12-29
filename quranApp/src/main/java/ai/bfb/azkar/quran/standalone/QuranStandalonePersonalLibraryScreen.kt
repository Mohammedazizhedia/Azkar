package ai.bfb.azkar.quran.standalone

import ai.bfb.azkar.data.quran.QuranReaderLibraryStore
import ai.bfb.azkar.domain.quran.QuranBookmark
import ai.bfb.azkar.domain.quran.QuranReaderNote
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
    onBack: () -> Unit,
    onOpenPage: (Int) -> Unit,
    onSearch: (String) -> Unit
) {
    val scope = rememberCoroutineScope()
    var bookmarks by remember { mutableStateOf<List<QuranBookmark>>(emptyList()) }
    var history by remember { mutableStateOf<List<String>>(emptyList()) }
    var notes by remember { mutableStateOf<List<QuranReaderNote>>(emptyList()) }

    suspend fun refresh() {
        val snapshot = withContext(Dispatchers.IO) {
            Triple(store.bookmarks(), store.notes(), store.searchHistory())
        }
        bookmarks = snapshot.first
        notes = snapshot.second
        history = snapshot.third
    }

    LaunchedEffect(store) { refresh() }

    Surface(Modifier.fillMaxSize(), color = Color(0xFF101512)) {
        LazyColumn(
            Modifier.fillMaxSize().padding(horizontal = 12.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            item(key = "library-header") {
                Column(Modifier.fillMaxWidth()) {
                    TextButton(onClick = onBack) { Text("رجوع", color = Color(0xFFC6A66A)) }
                    Text("مكتبتي القرآنية", color = Color(0xFFC6A66A), fontSize = 22.sp)
                    Text("كل محفوظاتك وملاحظاتك وسجل البحث في قائمة واحدة.", color = Color(0xFFB8B7AB), fontSize = 11.sp)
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
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF1B241E))
                    ) {
                        Row(
                            Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            TextButton(onClick = { onOpenPage(bookmark.pageNumber) }, modifier = Modifier.weight(1f)) {
                                Text(
                                    "${bookmark.label.ifBlank { "موضع محفوظ" }} • سورة ${bookmark.surahNumber} • آية ${bookmark.ayahNumber} • صفحة ${bookmark.pageNumber}",
                                    color = Color(0xFFE7E0D1), fontSize = 11.sp
                                )
                            }
                            TextButton(onClick = {
                                scope.launch {
                                    withContext(Dispatchers.IO) { store.removeBookmark(bookmark.surahNumber, bookmark.ayahNumber) }
                                    refresh()
                                }
                            }) { Text("حذف", color = Color(0xFFE6A09A), fontSize = 10.sp) }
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
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF1B241E))
                    ) {
                        Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("سورة ${note.surahNumber} • آية ${note.ayahNumber} • صفحة ${note.pageNumber}", color = Color(0xFFE0C78F), fontSize = 10.sp)
                            Text(note.content, color = Color(0xFFE7E0D1), fontSize = 12.sp)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                TextButton(onClick = { onOpenPage(note.pageNumber) }) { Text("فتح الموضع", color = Color(0xFFC6A66A), fontSize = 10.sp) }
                                TextButton(onClick = {
                                    scope.launch {
                                        withContext(Dispatchers.IO) { store.deleteNote(note.id) }
                                        refresh()
                                    }
                                }) { Text("حذف", color = Color(0xFFE6A09A), fontSize = 10.sp) }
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
                        }) { Text("مسح السجل", color = Color(0xFFE6A09A), fontSize = 10.sp) }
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
                        Text(query, color = Color(0xFFE0C78F), fontSize = 11.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun SectionHeading(title: String, count: Int) {
    Text("$title • $count", color = Color(0xFFE7E0D1), fontSize = 14.sp, modifier = Modifier.padding(top = 10.dp))
}

@Composable
private fun EmptyLibrarySection(message: String) {
    Text(message, color = Color(0xFFB8B7AB), fontSize = 11.sp, modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp))
}
