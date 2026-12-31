package ai.bfb.azkar.quran.standalone

import androidx.compose.material3.MaterialTheme
import ai.bfb.azkar.data.quran.QuranEncInstalledTranslation
import ai.bfb.azkar.data.quran.QuranEncTranslationCatalogClient
import ai.bfb.azkar.data.quran.QuranEncTranslationEdition
import ai.bfb.azkar.data.quran.QuranEncTranslationPackageStore
import ai.bfb.azkar.quranws.QuranWsHafsTextSource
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
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext
import androidx.work.WorkInfo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private val MaterialTheme.colorScheme.background = Color(0xFF101512)
private val MaterialTheme.colorScheme.secondary = Color(0xFFC6A66A)
private val MaterialTheme.colorScheme.surface = Color(0xFF1B241E)
private val MaterialTheme.colorScheme.onSurface = Color(0xFFE7E0D1)
private val MaterialTheme.colorScheme.onSurfaceVariant = Color(0xFF9A9B91)

@Composable
fun QuranEncTranslationsScreen(
    onBack: () -> Unit,
    onOpenDownloads: () -> Unit
) {
    val context = LocalContext.current.applicationContext
    val repository = remember { QuranStandaloneDownloadRepository(context) }
    val store = remember { QuranEncTranslationPackageStore(context) }
    val scope = rememberCoroutineScope()

    var catalog by remember { mutableStateOf<List<QuranEncTranslationEdition>>(emptyList()) }
    var installed by remember { mutableStateOf<List<QuranEncInstalledTranslation>>(emptyList()) }
    var workInfos by remember { mutableStateOf<Map<String, WorkInfo>>(emptyMap()) }
    var catalogLoading by remember { mutableStateOf(true) }
    var catalogError by remember { mutableStateOf<String?>(null) }
    var filter by remember { mutableStateOf("") }
    var selectedKey by remember { mutableStateOf("") }
    var editionMenuOpen by remember { mutableStateOf(false) }
    var surahInput by remember { mutableStateOf("1") }
    var ayahInput by remember { mutableStateOf("1") }
    var verseTranslation by remember { mutableStateOf<String?>(null) }
    var verseFootnotes by remember { mutableStateOf<String?>(null) }
    var lookupError by remember { mutableStateOf<String?>(null) }
    var pendingRemoval by remember { mutableStateOf<QuranEncInstalledTranslation?>(null) }

    suspend fun refreshCatalog() {
        catalogLoading = true
        try {
            catalog = withContext(Dispatchers.IO) { repository.loadTranslationCatalog() }
            catalogError = null
        } catch (failure: Exception) {
            catalogError = failure.message ?: "تعذر تحميل قائمة الترجمات من QuranEnc."
        } finally {
            catalogLoading = false
        }
    }

    LaunchedEffect(Unit) {
        installed = withContext(Dispatchers.IO) { repository.installedTranslations() }
        selectedKey = repository.selectedTranslationKey()
            .takeIf { key -> installed.any { it.key == key } }
            ?: installed.firstOrNull()?.key.orEmpty()
        if (selectedKey.isNotBlank()) repository.selectTranslation(selectedKey)
        refreshCatalog()
    }

    LaunchedEffect(Unit) {
        while (true) {
            val snapshot = withContext(Dispatchers.IO) {
                repository.translationWorkInfos() to repository.installedTranslations()
            }
            workInfos = snapshot.first
            installed = snapshot.second
            if (selectedKey.isBlank()) {
                val preferred = repository.selectedTranslationKey()
                val next = installed.firstOrNull { it.key == preferred } ?: installed.firstOrNull()
                if (next != null) {
                    selectedKey = next.key
                    repository.selectTranslation(next.key)
                }
            }
            delay(1_200L)
        }
    }

    val selectedEdition = installed.firstOrNull { it.key == selectedKey }
    val filteredCatalog = catalog.filter { edition ->
        filter.isBlank() ||
            edition.title.contains(filter.trim(), ignoreCase = true) ||
            edition.description.contains(filter.trim(), ignoreCase = true) ||
            edition.languageCode.contains(filter.trim(), ignoreCase = true) ||
            edition.key.contains(filter.trim(), ignoreCase = true)
    }

    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(horizontal = 14.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    TextButton(onClick = onBack) { Text("رجوع", color = MaterialTheme.colorScheme.secondary) }
                    Text("ترجمات معاني القرآن", color = MaterialTheme.colorScheme.secondary, fontSize = 23.sp, fontWeight = FontWeight.Bold)
                    Text(
                        "اختر طبعة مرخصة من QuranEnc.com. تُحفظ الترجمة داخل مساحة التطبيق الخاصة وتُعرض بنص المصدر وإصداره دون تعديل.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 11.sp
                    )
                    Text(
                        "شروط المصدر: حفظ النص كما نُشر، ذكر الناشر والإصدار، ومتابعة أحدث نسخة.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 10.sp
                    )
                }
            }

            item {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Column(
                        Modifier.fillMaxWidth().padding(13.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("الترجمة المثبتة", color = MaterialTheme.colorScheme.secondary, fontWeight = FontWeight.Bold)
                        if (installed.isEmpty()) {
                            Text("لا توجد ترجمة مثبتة بعد. اختر إصدارًا من القائمة أدناه.", color = MaterialTheme.colorScheme.onSurface, fontSize = 12.sp)
                        } else {
                            TextButton(onClick = { editionMenuOpen = true }) {
                                Text(
                                    selectedEdition?.let { "${it.title} • ${it.version}" } ?: "اختر ترجمة",
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            DropdownMenu(
                                expanded = editionMenuOpen,
                                onDismissRequest = { editionMenuOpen = false }
                            ) {
                                installed.forEach { edition ->
                                    DropdownMenuItem(
                                        text = { Text("${edition.title} • ${edition.version}") },
                                        onClick = {
                                            selectedKey = edition.key
                                            repository.selectTranslation(edition.key)
                                            verseTranslation = null
                                            verseFootnotes = null
                                            lookupError = null
                                            editionMenuOpen = false
                                        }
                                    )
                                }
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Column(Modifier.weight(1f)) {
                                    OutlinedTextField(
                                        value = surahInput,
                                        onValueChange = { surahInput = it.filter(Char::isDigit).take(3) },
                                        label = { Text("السورة") },
                                        singleLine = true,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                                Column(Modifier.weight(1f)) {
                                    OutlinedTextField(
                                        value = ayahInput,
                                        onValueChange = { ayahInput = it.filter(Char::isDigit).take(3) },
                                        label = { Text("الآية") },
                                        singleLine = true,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            }
                            Button(
                                onClick = {
                                    scope.launch {
                                        try {
                                            val surah = surahInput.toInt().also { require(it in 1..114) }
                                            val ayah = ayahInput.toInt().also {
                                                require(it in 1..QuranWsHafsTextSource.surahAyahCount(surah))
                                            }
                                            val verse = withContext(Dispatchers.IO) {
                                                store.translationFor(selectedKey, surah, ayah)
                                            } ?: error("لا توجد ترجمة مثبتة لهذا الموضع.")
                                            verseTranslation = verse.translation
                                            verseFootnotes = verse.footnotes.takeIf { it.isNotBlank() }
                                            lookupError = null
                                        } catch (failure: Exception) {
                                            verseTranslation = null
                                            verseFootnotes = null
                                            lookupError = failure.message ?: "تعذر عرض الترجمة."
                                        }
                                    }
                                },
                                enabled = selectedEdition != null
                            ) { Text("عرض الترجمة") }
                            lookupError?.let { Text(it, color = MaterialTheme.colorScheme.error, fontSize = 11.sp) }
                            verseTranslation?.let {
                                Text(it, color = MaterialTheme.colorScheme.onSurface, fontSize = 15.sp)
                            }
                            verseFootnotes?.let {
                                Text("الحواشي كما وردت في المصدر:", color = MaterialTheme.colorScheme.secondary, fontSize = 10.sp)
                                Text(it, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp)
                            }
                            selectedEdition?.let {
                                Text(
                                    "QuranEnc.com • ${it.title} • الإصدار ${it.version}",
                                    color = MaterialTheme.colorScheme.secondary,
                                    fontSize = 10.sp
                                )
                            }
                        }
                    }
                }
            }

            item {
                Text("الترجمات المتاحة للتنزيل", color = MaterialTheme.colorScheme.secondary, fontWeight = FontWeight.Bold)
                OutlinedTextField(
                    value = filter,
                    onValueChange = { filter = it },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    label = { Text("ابحث بالاسم أو اللغة") }
                )
                if (catalogLoading) {
                    Text("جارٍ تحديث كتالوج QuranEnc…", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp)
                }
                catalogError?.let {
                    Text(it, color = MaterialTheme.colorScheme.error, fontSize = 11.sp)
                    TextButton(onClick = { scope.launch { refreshCatalog() } }) {
                        Text("إعادة المحاولة", color = MaterialTheme.colorScheme.secondary)
                    }
                    TextButton(onClick = onOpenDownloads) {
                        Text("فتح مركز التنزيل العام", color = MaterialTheme.colorScheme.secondary)
                    }
                }
            }

            items(filteredCatalog, key = { it.key }) { edition ->
                val installedEdition = installed.firstOrNull { it.key == edition.key }
                val work = workInfos[edition.key]
                val downloading = work?.state == WorkInfo.State.ENQUEUED || work?.state == WorkInfo.State.RUNNING || work?.state == WorkInfo.State.BLOCKED
                val progress = work?.progress?.getInt("download_progress", -1)?.takeIf { it >= 0 }
                val upToDate = installedEdition?.version == edition.version
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Column(
                        Modifier.fillMaxWidth().padding(13.dp),
                        verticalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Text(edition.title, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Text("${edition.languageCode.uppercase()} • ${edition.version}", color = MaterialTheme.colorScheme.secondary, fontSize = 10.sp)
                        if (edition.description.isNotBlank()) {
                            Text(edition.description, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 10.sp)
                        }
                        when {
                            upToDate -> Text("مثبتة ومحدثة", color = MaterialTheme.colorScheme.tertiary, fontSize = 10.sp)
                            installedEdition != null -> Text(
                                "المثبتة: ${installedEdition.version} • توجد نسخة أحدث",
                                color = MaterialTheme.colorScheme.secondary,
                                fontSize = 10.sp
                            )
                            downloading -> Text("جارٍ تنزيل السور والتحقق منها • ${progress ?: 0}%", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 10.sp)
                            work?.state == WorkInfo.State.FAILED -> Text(
                                work.outputData.getString("error") ?: "فشل التنزيل؛ يمكنك المحاولة مجددًا.",
                                color = MaterialTheme.colorScheme.error,
                                fontSize = 10.sp
                            )
                        }
                        if (downloading && progress != null) {
                            LinearProgressIndicator(
                                progress = { progress / 100f },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                            if (downloading) {
                                OutlinedButton(onClick = {
                                    scope.launch(Dispatchers.IO) {
                                        repository.cancelTranslation(edition.key)
                                    }
                                }) { Text("إلغاء") }
                            } else if (!upToDate) {
                                Button(onClick = {
                                    scope.launch(Dispatchers.IO) {
                                        runCatching { repository.enqueueTranslation(edition.key) }
                                            .onFailure { catalogError = it.message ?: "تعذر بدء التنزيل." }
                                    }
                                }) { Text(if (installedEdition == null) "تنزيل" else "تحديث") }
                            }
                            if (installedEdition != null && !downloading) {
                                OutlinedButton(onClick = {
                                    selectedKey = edition.key
                                    repository.selectTranslation(edition.key)
                                    verseTranslation = null
                                    verseFootnotes = null
                                    lookupError = null
                                }) { Text("اختيار") }
                                TextButton(onClick = { pendingRemoval = installedEdition }) {
                                    Text("إزالة", color = MaterialTheme.colorScheme.error)
                                }
                            }
                        }
                    }
                }
            }

            if (!catalogLoading && filteredCatalog.isEmpty() && catalogError == null) {
                item { Text("لا توجد نتائج مطابقة.", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp) }
            }
            item {
                Text(
                    "المصدر: QuranEnc.com • شروط النشر: ${QuranEncTranslationCatalogClient.TERMS_URL}",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 9.sp
                )
            }
        }
    }

    pendingRemoval?.let { edition ->
        AlertDialog(
            onDismissRequest = { pendingRemoval = null },
            title = { Text("إزالة الترجمة") },
            text = { Text("سيتم حذف نسخة ${edition.title} من مساحة التطبيق الخاصة. يمكنك تنزيلها مرة أخرى لاحقًا.") },
            confirmButton = {
                TextButton(onClick = {
                    pendingRemoval = null
                    scope.launch(Dispatchers.IO) {
                        repository.removeTranslation(edition.key)
                        val remaining = repository.installedTranslations()
                        withContext(Dispatchers.Main) {
                            installed = remaining
                            if (selectedKey == edition.key) {
                                selectedKey = remaining.firstOrNull()?.key.orEmpty()
                                if (selectedKey.isNotBlank()) repository.selectTranslation(selectedKey)
                            }
                            verseTranslation = null
                            verseFootnotes = null
                        }
                    }
                }) { Text("إزالة") }
            },
            dismissButton = {
                TextButton(onClick = { pendingRemoval = null }) { Text("إلغاء") }
            }
        )
    }
}
