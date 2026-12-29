package ai.bfb.azkar.quran.standalone

import ai.bfb.azkar.domain.quran.QuranOfflinePackage
import ai.bfb.azkar.domain.quran.QuranSearchEngine
import ai.bfb.azkar.domain.quran.QuranSearchHit
import ai.bfb.azkar.quran.ui.QuranReaderAppearance
import ai.bfb.azkar.quran.ui.QuranReaderSurface
import ai.bfb.azkar.quran.ui.QuranReaderSurfacePage
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private data class StandaloneReaderResources(
    val textPackage: QuranOfflinePackage,
    val pageStore: ai.bfb.azkar.data.quranws.QuranWsPageStore
)

@Composable
fun QuranStandaloneReaderScreen(
    host: QuranStandaloneHostServices,
    onBack: () -> Unit,
    onOpenCenter: (ai.bfb.azkar.quran.ui.QuranCenterDestination) -> Unit
) {
    var resources by remember { mutableStateOf<StandaloneReaderResources?>(null) }
    var pageNumber by remember { mutableStateOf(host.readerPreferences.lastPage()) }
    var appearance by remember { mutableStateOf(host.readerPreferences.loadAppearance()) }
    var page by remember { mutableStateOf<QuranReaderSurfacePage?>(null) }
    var loadError by remember { mutableStateOf<String?>(null) }
    var pagePickerOpen by remember { mutableStateOf(false) }
    var pageInput by remember { mutableStateOf(pageNumber.toString()) }
    var searchOpen by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    var searchResults by remember { mutableStateOf<List<QuranSearchHit>>(emptyList()) }
    var resourcesLoading by remember { mutableStateOf(true) }

    LaunchedEffect(host) {
        resourcesLoading = true
        try {
            resources = withContext(Dispatchers.IO) {
                val text = host.offlineQuranPackageRepository.load()
                    ?: error("حزمة نص القرآن غير مثبتة. افتح مركز التنزيل أولًا.")
                val pages = host.pageStore()
                StandaloneReaderResources(text, pages)
            }
            loadError = null
        } catch (failure: Exception) {
            loadError = failure.message ?: "تعذر تجهيز ملفات المصحف المثبتة."
            resources = null
        } finally {
            resourcesLoading = false
        }
    }

    LaunchedEffect(pageNumber, resources) {
        val installed = resources ?: return@LaunchedEffect
        page = null
        loadError = null
        try {
            page = withContext(Dispatchers.IO) {
                val pageAyahs = installed.textPackage.page(pageNumber)
                val firstAyah = pageAyahs.firstOrNull()?.ayah
                    ?: error("لا توجد آيات مرتبطة بالصفحة $pageNumber في حزمة النص.")
                val pageBytes = installed.pageStore.readPageBytes(pageNumber)
                val letterBytes = installed.pageStore.readLetterLayerBytes(pageNumber)
                QuranReaderSurfacePage(
                    pageNumber = pageNumber,
                    surahName = installed.textPackage.surahArabicNames[firstAyah.surahNumber]
                        ?: error("اسم السورة غير موجود في بيانات المصحف."),
                    juzNumber = firstAyah.juzNumber,
                    hizbNumber = ((firstAyah.hizbQuarter - 1) / 4) + 1,
                    pageBytes = pageBytes,
                    letterLayerBytes = letterBytes
                )
            }
            host.readerPreferences.saveLastPage(pageNumber)
        } catch (failure: Exception) {
            loadError = failure.message ?: "تعذر تحميل صفحة المصحف والتحقق منها."
        }
    }

    Surface(Modifier.fillMaxSize(), color = Color(0xFF101512)) {
        when {
            resourcesLoading -> CenterReaderMessage("جارٍ التحقق من حزم المصحف…")
            page != null -> QuranReaderSurface(
                page = requireNotNull(page),
                appearance = appearance,
                onAppearanceChange = {
                    appearance = it
                    host.readerPreferences.saveAppearance(it)
                },
                onBack = onBack,
                onPageSwipe = { delta -> pageNumber = (pageNumber + delta).coerceIn(1, 604) },
                onOpenPagePicker = {
                    pageInput = pageNumber.toString()
                    pagePickerOpen = true
                },
                onOpenSearch = { searchOpen = true },
                onOpenBookmarkLibrary = { onOpenCenter(ai.bfb.azkar.quran.ui.QuranCenterDestination.PERSONAL_LIBRARY) },
                onOpenTafsir = { onOpenCenter(ai.bfb.azkar.quran.ui.QuranCenterDestination.TAFSIR) },
                onOpenRecitations = { onOpenCenter(ai.bfb.azkar.quran.ui.QuranCenterDestination.RECITATIONS) },
                onOpenDownloads = { onOpenCenter(ai.bfb.azkar.quran.ui.QuranCenterDestination.DOWNLOADS) },
                onVerticalSwipe = { delta -> pageNumber = (pageNumber + delta).coerceIn(1, 604) }
            )
            else -> ReaderUnavailable(
                message = loadError ?: "لم يتم تجهيز المصحف بعد.",
                onBack = onBack,
                onDownloads = { onOpenCenter(ai.bfb.azkar.quran.ui.QuranCenterDestination.DOWNLOADS) }
            )
        }
    }

    if (pagePickerOpen) {
        AlertDialog(
            onDismissRequest = { pagePickerOpen = false },
            title = { Text("الانتقال إلى صفحة") },
            text = {
                OutlinedTextField(
                    value = pageInput,
                    onValueChange = { pageInput = it.filter(Char::isDigit) },
                    label = { Text("رقم الصفحة من 1 إلى 604") },
                    singleLine = true
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    pageInput.toIntOrNull()?.takeIf { it in 1..604 }?.let { pageNumber = it }
                    pagePickerOpen = false
                }) { Text("انتقال") }
            },
            dismissButton = { TextButton(onClick = { pagePickerOpen = false }) { Text("إلغاء") } }
        )
    }

    if (searchOpen) {
        AlertDialog(
            onDismissRequest = { searchOpen = false },
            title = { Text("البحث في القرآن") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        label = { Text("اكتب كلمة أو عبارة قرآنية") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Button(
                        onClick = {
                            val corpus = resources?.textPackage?.ayahs.orEmpty()
                            searchResults = if (corpus.isEmpty()) emptyList()
                                else QuranSearchEngine.search(corpus, searchQuery, limit = 60)
                        },
                        enabled = searchQuery.isNotBlank()
                    ) { Text("بحث") }
                    LazyColumn {
                        items(searchResults, key = { "${it.surahNumber}:${it.ayahNumber}" }) { hit ->
                            Column(
                                Modifier.fillMaxWidth().clickable {
                                    pageNumber = hit.pageNumber
                                    searchOpen = false
                                }.padding(vertical = 7.dp)
                            ) {
                                Text(hit.exactArabicText, color = Color(0xFFE7E0D1), fontSize = 15.sp)
                                Text("سورة ${hit.surahNumber} • آية ${hit.ayahNumber} • صفحة ${hit.pageNumber}",
                                    color = Color(0xFFC6A66A), fontSize = 10.sp)
                            }
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { searchOpen = false }) { Text("إغلاق") } }
        )
    }
}

@Composable
private fun CenterReaderMessage(message: String) {
    Column(
        Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.Center
    ) {
        Text(message, color = Color(0xFFE7E0D1), fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun ReaderUnavailable(message: String, onBack: () -> Unit, onDownloads: () -> Unit) {
    Column(
        Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.Center
    ) {
        Text("المصحف غير جاهز للقراءة", color = Color(0xFFC6A66A), fontSize = 22.sp, fontWeight = FontWeight.Bold)
        Text(message, color = Color(0xFFE7E0D1), fontSize = 12.sp, modifier = Modifier.padding(top = 10.dp))
        Button(onClick = onDownloads, modifier = Modifier.fillMaxWidth().padding(top = 18.dp)) {
            Text("فتح مركز التنزيل")
        }
        TextButton(onClick = onBack) { Text("رجوع", color = Color(0xFFC6A66A)) }
    }
}
