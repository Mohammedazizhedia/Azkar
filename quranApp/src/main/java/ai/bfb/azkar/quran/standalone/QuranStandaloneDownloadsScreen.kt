package ai.bfb.azkar.quran.standalone

import androidx.compose.material3.MaterialTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

data class QuranStandaloneDownloadEntry(
    val id: String,
    val title: String,
    val source: String,
    val coverage: String,
    val sizeLabel: String,
    val status: String,
    val progress: Float?,
    val installed: Boolean,
    val downloading: Boolean,
    val canDownload: Boolean,
    val canRemove: Boolean,
    val pinned: Boolean,
    /** Actual repository package ID; id remains unique for the visible row. */
    val packageId: String = id
)

@Composable
fun QuranStandaloneDownloadsScreen(
    entries: List<QuranStandaloneDownloadEntry>,
    catalogError: String?,
    catalogLoading: Boolean = false,
    availableStorageLabel: String,
    onBack: () -> Unit,
    onOpenTranslations: () -> Unit,
    onRetry: () -> Unit = {},
    onDownload: (QuranStandaloneDownloadEntry) -> Unit,
    onCancel: (QuranStandaloneDownloadEntry) -> Unit,
    onRemove: (QuranStandaloneDownloadEntry) -> Unit
) {
    var pendingRemoval by remember { mutableStateOf<QuranStandaloneDownloadEntry?>(null) }
    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(Modifier.fillMaxSize().padding(horizontal = 12.dp, vertical = 8.dp)) {
            ai.bfb.azkar.quran.ui.QuranBackAction(onClick = onBack, tint = MaterialTheme.colorScheme.secondary)
            Text("مركز التنزيل والمكتبات", color = MaterialTheme.colorScheme.secondary, fontSize = 22.sp)
            Text("المساحة المتاحة: $availableStorageLabel", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp)
            Text("الحزم لا تُعتمد إلا بعد التحقق من المصدر والإصدار واكتمال المحتوى وشروط النشر.", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 10.sp)
            TextButton(onClick = onOpenTranslations) { Text("استعراض وتنزيل الترجمات الاختيارية", color = MaterialTheme.colorScheme.secondary) }
            catalogError?.let {
                Text(it, color = MaterialTheme.colorScheme.error, fontSize = 11.sp)
                TextButton(onClick = onRetry) { Text("إعادة تحميل الكتالوج", color = MaterialTheme.colorScheme.secondary) }
            }
            if (catalogLoading && entries.isEmpty()) {
                Text("جارٍ تحميل كتالوج الحزم والمكتبات…", color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.padding(16.dp))
            } else if (entries.isEmpty()) {
                Text("لا توجد حزم متاحة حاليًا. تعذر عرض أي حزمة غير موثقة.", color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.padding(16.dp))
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(entries, key = { it.id }) { entry ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Column(Modifier.fillMaxWidth().padding(13.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                Text(entry.title, color = MaterialTheme.colorScheme.onSurface, fontSize = 14.sp)
                                Text(entry.source, color = MaterialTheme.colorScheme.secondary, fontSize = 10.sp)
                                Text(entry.coverage, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 10.sp)
                                Text("${entry.sizeLabel} • ${entry.status}", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 10.sp)
                                entry.progress?.let { LinearProgressIndicator(progress = { it.coerceIn(0f, 1f) }, modifier = Modifier.fillMaxWidth()) }
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    if (entry.canDownload && !entry.installed && !entry.downloading) {
                                        Button(onClick = { onDownload(entry) }) { Text("تنزيل") }
                                    }
                                    if (entry.downloading) {
                                        OutlinedButton(onClick = { onCancel(entry) }) { Text("إلغاء التنزيل") }
                                    }
                                    if (entry.installed && entry.canRemove) {
                                        OutlinedButton(onClick = { pendingRemoval = entry }) { Text("إزالة") }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
    pendingRemoval?.let { entry ->
        AlertDialog(
            onDismissRequest = { pendingRemoval = null },
            title = { Text("تأكيد إزالة الحزمة") },
            text = {
                Text(if (entry.title.contains("النص القرآني"))
                    "قد يؤدي حذف حزمة النص إلى إزالة معاني الكلمات أو المحتوى المرتبط بها داخل الحزمة نفسها. هل تريد المتابعة؟"
                    else "سيتم حذف هذه المكتبة المثبتة من مساحة التطبيق الخاصة. هل تريد المتابعة؟")
            },
            confirmButton = {
                TextButton(onClick = { pendingRemoval = null; onRemove(entry) }) { Text("إزالة") }
            },
            dismissButton = { TextButton(onClick = { pendingRemoval = null }) { Text("إلغاء") } }
        )
    }
}
