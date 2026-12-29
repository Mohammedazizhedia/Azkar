package ai.bfb.azkar.quran.standalone

import ai.bfb.azkar.data.quran.QuranDownloadCatalogContract
import ai.bfb.azkar.data.quran.QuranDownloadCatalogItem
import ai.bfb.azkar.data.quranws.QuranWsMadinahPackageContract
import ai.bfb.azkar.quran.ui.QuranContentCardState
import ai.bfb.azkar.quran.ui.QuranContentCenterScreen
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.weight
import androidx.compose.material3.Button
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.work.WorkInfo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private data class StandaloneCatalogEntry(
    val item: QuranDownloadCatalogItem,
    val card: QuranContentCardState
)

@Composable
fun QuranStandaloneDownloadScreen(
    repository: QuranStandaloneDownloadRepository,
    onBack: () -> Unit
) {
    val scope = rememberCoroutineScope()
    var entries by remember { mutableStateOf<List<StandaloneCatalogEntry>>(emptyList()) }
    var error by remember { mutableStateOf<String?>(null) }
    var refreshToken by remember { mutableStateOf(0) }
    var busyPackage by remember { mutableStateOf<String?>(null) }
    var storageLabel by remember { mutableStateOf("جارٍ حساب المساحة…") }

    LaunchedEffect(refreshToken) {
        try {
            val snapshot = withContext(Dispatchers.IO) {
                val catalog = repository.loadCatalog()
                val mapped = catalog.map { item ->
                    val installed = repository.isInstalled(item)
                    val work = repository.workInfo(item)
                    val supported = item.category == QuranDownloadCatalogContract.CATEGORY_QURAN_TEXT ||
                        item.category == QuranWsMadinahPackageContract.CATEGORY ||
                        item.category == "tafsir" ||
                        item.category == QuranDownloadCatalogContract.CATEGORY_TAJWEED_WORD_MEANINGS
                    val running = work?.state == WorkInfo.State.RUNNING
                    val waiting = work?.state == WorkInfo.State.ENQUEUED || work?.state == WorkInfo.State.BLOCKED
                    val progressValue = work?.progress?.getInt("download_progress", -1) ?: -1
                    val status = when {
                        installed -> "مثبتة • جاهزة دون إنترنت"
                        running -> if (progressValue >= 0) "جارٍ التنزيل • $progressValue٪" else "جارٍ التنزيل"
                        waiting -> "في قائمة التنزيل"
                        work?.state == WorkInfo.State.FAILED -> "فشل التنزيل • يمكن إعادة المحاولة"
                        work?.state == WorkInfo.State.CANCELLED -> "أُلغي التنزيل"
                        work?.state == WorkInfo.State.SUCCEEDED -> "اكتمل العمل؛ لم تُثبت الحزمة"
                        !supported -> "المصدر موجود • مسار التثبيت قيد الربط"
                        else -> "غير مثبتة"
                    }
                    val coverage = listOf(item.language, item.riwaya, item.description)
                        .filter(String::isNotBlank).joinToString(" • ").ifBlank { item.category }
                    val card = QuranContentCardState(
                        id = item.packageId,
                        title = item.title,
                        sourceEdition = listOf(item.sourceName, item.edition.ifBlank { item.version }, item.licenseName)
                            .filter(String::isNotBlank).joinToString(" • "),
                        coverageLabel = coverage,
                        sizeLabel = formatPackageSize(item.sizeBytes),
                        statusLabel = status,
                        progress = if (running && progressValue >= 0) progressValue / 100f else null,
                        canDownload = supported && !installed && !running && !waiting,
                        canRemove = installed && (item.category == QuranDownloadCatalogContract.CATEGORY_QURAN_TEXT || item.category == "tafsir")
                    )
                    StandaloneCatalogEntry(item, card)
                }
                val available = repository.availableStorageBytes()
                mapped to formatPackageSize(available)
            }
            entries = snapshot.first
            storageLabel = snapshot.second
            error = null
        } catch (failure: Exception) {
            error = failure.message ?: "تعذر تحميل كتالوج التنزيلات الموقّع."
        }
    }

    Surface(Modifier.fillMaxSize(), color = Color(0xFF101512)) {
        Column(Modifier.fillMaxSize().padding(horizontal = 12.dp, vertical = 8.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                TextButton(onClick = onBack) { Text("رجوع", color = Color(0xFFC6A66A)) }
                TextButton(onClick = { refreshToken++ }) { Text("تحديث", color = Color(0xFFC6A66A)) }
            }
            Text("المساحة المتاحة: $storageLabel", color = Color(0xFFB8B7AB), fontSize = 10.sp)
            error?.let { Text(it, color = Color(0xFFE6A09A), fontSize = 11.sp, modifier = Modifier.padding(vertical = 8.dp)) }
            if (busyPackage != null) {
                Text("جارٍ تنفيذ العملية…", color = Color(0xFFC6A66A), fontSize = 11.sp)
            }
            QuranContentCenterScreen(
                title = "مركز التنزيل المستقل",
                packages = entries.map { it.card },
                onDownload = { packageId ->
                    val entry = entries.firstOrNull { it.item.packageId == packageId } ?: return@QuranContentCenterScreen
                    busyPackage = packageId
                    scope.launch {
                        try {
                            withContext(Dispatchers.IO) { repository.enqueue(entry.item) }
                            error = null
                        } catch (failure: Exception) {
                            error = failure.message ?: "تعذر بدء التنزيل."
                        } finally {
                            busyPackage = null
                            refreshToken++
                        }
                    }
                },
                onRemove = { packageId ->
                    val entry = entries.firstOrNull { it.item.packageId == packageId } ?: return@QuranContentCenterScreen
                    busyPackage = packageId
                    scope.launch {
                        try {
                            withContext(Dispatchers.IO) { repository.remove(entry.item) }
                            error = null
                        } catch (failure: Exception) {
                            error = failure.message ?: "تعذر إزالة الحزمة."
                        } finally {
                            busyPackage = null
                            refreshToken++
                        }
                    }
                },
                modifier = Modifier.weight(1f)
            )
            Text(
                "التنزيلات لا تُفعّل إلا للحزم التي لها مصدر وتوقيع وترخيص ومثبت متاح. حزم التفسير ومعاني الكلمات تُثبت بعد التحقق من المصدر والتوقيع والترخيص. الاستماع متاح، أما تنزيل التسجيلات الصوتية دون اتصال فموقوف حتى توثيق حقوق كل تسجيل.",
                color = Color(0xFF9A9B91), fontSize = 9.sp, modifier = Modifier.padding(vertical = 5.dp)
            )
        }
    }
}

private fun formatPackageSize(bytes: Long): String {
    if (bytes < 1_024L) return "$bytes B"
    val units = listOf("KB", "MB", "GB")
    var value = bytes.toDouble()
    var index = -1
    while (value >= 1_024 && index < units.lastIndex) {
        value /= 1_024
        index++
    }
    return "%.1f %s".format(value, units[index])
}
