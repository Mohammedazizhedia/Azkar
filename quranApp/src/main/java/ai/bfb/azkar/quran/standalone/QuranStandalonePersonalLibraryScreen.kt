package ai.bfb.azkar.quran.standalone

import ai.bfb.azkar.data.quran.QuranReaderLibraryStore
import ai.bfb.azkar.domain.quran.QuranBookmark
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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

    suspend fun refresh() {
        val snapshot = withContext(Dispatchers.IO) {
            store.bookmarks() to store.searchHistory()
        }
        bookmarks = snapshot.first
        history = snapshot.second
    }

    LaunchedEffect(store) { refresh() }

    Surface(Modifier.fillMaxSize(), color = Color(0xFF101512)) {
        Column(Modifier.fillMaxSize().padding(horizontal = 12.dp, vertical = 8.dp)) {
            TextButton(onClick = onBack) { Text("رجوع", color = Color(0xFFC6A66A)) }
            Text("مكتبتي القرآنية", color = Color(0xFFC6A66A), fontSize = 22.sp)
            Text("المواضع المحفوظة", color = Color(0xFFE7E0D1), fontSize = 14.sp, modifier = Modifier.padding(top = 12.dp))
            if (bookmarks.isEmpty()) {
                Text("لم تحفظ مواضع بعد. استخدم «حفظ موضع» من المصحف.", color = Color(0xFFB8B7AB), fontSize = 11.sp)
            } else {
                LazyColumn(Modifier.weight(1f)) {
                    items(bookmarks, key = { it.key }) { bookmark ->
                        Row(Modifier.fillMaxWidth().padding(vertical = 5.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                            TextButton(onClick = { onOpenPage(bookmark.pageNumber) }) {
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
            Text("عمليات البحث الأخيرة", color = Color(0xFFE7E0D1), fontSize = 14.sp, modifier = Modifier.padding(top = 10.dp))
            if (history.isEmpty()) {
                Text("لا يوجد سجل بحث.", color = Color(0xFFB8B7AB), fontSize = 11.sp)
            } else {
                LazyColumn(Modifier.weight(1f)) {
                    items(history, key = { it }) { query ->
                        TextButton(onClick = { onSearch(query) }) {
                            Text(query, color = Color(0xFFE0C78F), fontSize = 11.sp)
                        }
                    }
                }
                TextButton(onClick = {
                    scope.launch {
                        withContext(Dispatchers.IO) { store.clearSearchHistory() }
                        refresh()
                    }
                }) { Text("مسح سجل البحث", color = Color(0xFFE6A09A), fontSize = 10.sp) }
            }
        }
    }
}
