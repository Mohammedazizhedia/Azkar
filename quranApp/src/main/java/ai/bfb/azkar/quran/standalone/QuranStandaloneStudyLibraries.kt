package ai.bfb.azkar.quran.standalone

import ai.bfb.azkar.data.quran.TafsirOfflinePackageStore
import ai.bfb.azkar.quranws.QuranWsHafsTextSource
import ai.bfb.azkar.domain.quran.QuranTafsirAttribution
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private data class InstalledTafsirEdition(
    val packageId: String,
    val title: String,
    val version: String
)

@Composable
fun QuranStandaloneTafsirScreen(onBack: () -> Unit, onOpenDownloads: () -> Unit) {
    val context = LocalContext.current.applicationContext
    val scope = rememberCoroutineScope()
    val store = remember { TafsirOfflinePackageStore(context) }
    var editions by remember { mutableStateOf<List<InstalledTafsirEdition>>(emptyList()) }
    var selectedPackageId by remember { mutableStateOf("") }
    var editionMenu by remember { mutableStateOf(false) }
    var surahInput by remember { mutableStateOf("1") }
    var ayahInput by remember { mutableStateOf("1") }
    var commentary by remember { mutableStateOf<String?>(null) }
    var attribution by remember { mutableStateOf<QuranTafsirAttribution?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    var loading by remember { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        loading = true
        editions = withContext(Dispatchers.IO) {
            listOf(
                TafsirOfflinePackageStore.AL_MUYASSAR_PACKAGE_ID to "التفسير الميسر",
                TafsirOfflinePackageStore.QURANPEDIA_BAGHAWI_PACKAGE_ID to "تفسير البغوي",
                TafsirOfflinePackageStore.QURANPEDIA_SAADI_PACKAGE_ID to "تفسير السعدي",
                TafsirOfflinePackageStore.QURANPEDIA_TABARI_PACKAGE_ID to "تفسير الطبري",
                TafsirOfflinePackageStore.QURANPEDIA_IBN_KATHIR_PACKAGE_ID to "تفسير ابن كثير"
            ).mapNotNull { (id, title) ->
                store.installedManifest(id)?.let { InstalledTafsirEdition(id, title, it.version) }
            }
        }
        selectedPackageId = editions.firstOrNull()?.packageId.orEmpty()
        loading = false
    }

    Surface(Modifier.fillMaxSize(), color = Color(0xFF101512)) {
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)) {
            TextButton(onClick = onBack) { Text("رجوع", color = Color(0xFFC6A66A)) }
            Text("مكتبة التفسير", color = Color(0xFFC6A66A), fontSize = 23.sp, fontWeight = FontWeight.Bold)
            Text("كل تفسير يُعرض من نسخته المثبتة مع مصدره وطبعتها وترخيصها.", color = Color(0xFFB8B7AB), fontSize = 11.sp)
            if (loading) Text("جارٍ فحص التفاسير المثبتة…", color = Color(0xFFE7E0D1))
            if (editions.isEmpty() && !loading) {
                Text("لا توجد حزم تفسير مثبتة بعد.", color = Color(0xFFE7E0D1))
                Button(onClick = onOpenDownloads) { Text("فتح مركز التنزيل") }
            } else if (editions.isNotEmpty()) {
                val selected = editions.firstOrNull { it.packageId == selectedPackageId }
                TextButton(onClick = { editionMenu = true }) {
                    Text(selected?.let { "${it.title} • ${it.version}" } ?: "اختر التفسير", color = Color(0xFFE7E0D1))
                }
                DropdownMenu(expanded = editionMenu, onDismissRequest = { editionMenu = false }) {
                    editions.forEach { edition ->
                        DropdownMenuItem(
                            text = { Text("${edition.title} • ${edition.version}") },
                            onClick = { selectedPackageId = edition.packageId; commentary = null; attribution = null; editionMenu = false }
                        )
                    }
                }
                OutlinedTextField(surahInput, { surahInput = it.filter(Char::isDigit) }, label = { Text("رقم السورة") }, singleLine = true)
                OutlinedTextField(ayahInput, { ayahInput = it.filter(Char::isDigit) }, label = { Text("رقم الآية") }, singleLine = true)
                Button(onClick = {
                    scope.launch {
                        try {
                            val surah = surahInput.toInt().also { require(it in 1..114) }
                            val ayah = ayahInput.toInt().also { require(it in 1..QuranWsHafsTextSource.surahAyahCount(surah)) }
                            val result = withContext(Dispatchers.IO) {
                                val manifest = requireNotNull(store.installedManifest(selectedPackageId))
                                val text = requireNotNull(store.commentaryFor(selectedPackageId, surah, ayah)) {
                                    "لا توجد مادة تفسيرية لهذه الآية في النسخة المختارة."
                                }
                                text to QuranTafsirAttribution.fromVerifiedManifest(text, manifest, surah, ayah)
                            }
                            commentary = result.first
                            attribution = result.second
                            error = null
                        } catch (failure: Exception) {
                            error = failure.message ?: "تعذر تحميل التفسير."
                            commentary = null
                            attribution = null
                        }
                    }
                }, enabled = selectedPackageId.isNotBlank()) { Text("عرض التفسير") }
                error?.let { Text(it, color = Color(0xFFE6A09A), fontSize = 11.sp) }
                commentary?.let {
                    Text(it, color = Color(0xFFE7E0D1), fontSize = 14.sp)
                    attribution?.let { source ->
                        Text("${source.authorOrPublisher} • ${source.edition}", color = Color(0xFFC6A66A), fontSize = 10.sp)
                        Text("${source.licenseName} • ${source.sourceUrl}", color = Color(0xFF9A9B91), fontSize = 9.sp)
                    }
                }
            }
        }
    }
}

@Composable
fun QuranStandaloneWordMeaningsScreen(onBack: () -> Unit, onOpenDownloads: () -> Unit) {
    val context = LocalContext.current.applicationContext
    val scope = rememberCoroutineScope()
    var packageData by remember { mutableStateOf<ai.bfb.azkar.domain.quran.QuranOfflinePackage?>(null) }
    var surahInput by remember { mutableStateOf("1") }
    var ayahInput by remember { mutableStateOf("1") }
    var error by remember { mutableStateOf<String?>(null) }
    var selectedAyahText by remember { mutableStateOf<String?>(null) }
    var meanings by remember { mutableStateOf<List<ai.bfb.azkar.domain.quran.QuranWordMeaning>>(emptyList()) }

    var loading by remember { mutableStateOf(true) }
    LaunchedEffect(Unit) {
        loading = true
        try {
            packageData = withContext(Dispatchers.IO) { ai.bfb.azkar.data.quran.QuranOfflinePackageRepository(context).load() }
            error = null
        } catch (failure: Exception) {
            error = failure.message ?: "تعذر فحص حزمة النص ومعاني الكلمات."
        } finally {
            loading = false
        }
    }

    Surface(Modifier.fillMaxSize(), color = Color(0xFF101512)) {
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)) {
            TextButton(onClick = onBack) { Text("رجوع", color = Color(0xFFC6A66A)) }
            Text("معاني الكلمات", color = Color(0xFFC6A66A), fontSize = 23.sp, fontWeight = FontWeight.Bold)
            Text("معاني مرتبطة بمواضع الكلمات في نص حفص المثبت، دون تعديل النص القرآني.", color = Color(0xFFB8B7AB), fontSize = 11.sp)
            if (loading) {
                Text("جارٍ فحص حزمة النص ومعاني الكلمات…", color = Color(0xFFE7E0D1))
            } else if (packageData == null) {
                Text(error ?: "حزمة نص القرآن ومعاني الكلمات غير مثبتة.", color = Color(0xFFE7E0D1))
                Button(onClick = onOpenDownloads) { Text("فتح مركز التنزيل") }
            } else {
                OutlinedTextField(surahInput, { surahInput = it.filter(Char::isDigit) }, label = { Text("رقم السورة") }, singleLine = true)
                OutlinedTextField(ayahInput, { ayahInput = it.filter(Char::isDigit) }, label = { Text("رقم الآية") }, singleLine = true)
                Button(onClick = {
                    scope.launch {
                        try {
                            val surah = surahInput.toInt().also { require(it in 1..114) }
                            val ayah = ayahInput.toInt().also { require(it in 1..QuranWsHafsTextSource.surahAyahCount(surah)) }
                            val loaded = packageData ?: error("حزمة النص غير متاحة.")
                            val sourceAyah = loaded.ayahs.first { it.surahNumber == surah && it.ayahNumber == ayah }
                            selectedAyahText = sourceAyah.text
                            meanings = loaded.wordMeanings[surah to ayah]?.words.orEmpty()
                            error = if (meanings.isEmpty()) "لا توجد معانٍ موثقة لهذه الآية في الحزمة المثبتة." else null
                        } catch (failure: Exception) {
                            error = failure.message ?: "تعذر تحميل معاني الكلمات."
                            selectedAyahText = null
                            meanings = emptyList()
                        }
                    }
                }) { Text("عرض المعاني") }
                error?.let { Text(it, color = Color(0xFFE6A09A), fontSize = 11.sp) }
                selectedAyahText?.let { Text(it, color = Color(0xFFE7E0D1), fontSize = 18.sp) }
                meanings.forEach { word ->
                    Column(Modifier.fillMaxWidth().padding(vertical = 5.dp)) {
                        Text(word.exactWord, color = if (word.isDifficultWord) Color(0xFFE1BD72) else Color(0xFFE7E0D1), fontWeight = FontWeight.Bold)
                        Text(word.meaningArabic, color = Color(0xFFE7E0D1), fontSize = 13.sp)
                        Text("${word.sourceName} • ${word.edition} • ${word.licenseName}",
                            color = Color(0xFF9A9B91), fontSize = 9.sp)
                    }
                }
            }
        }
    }
}

@Composable
fun QuranStandaloneTranslationsScreen(onBack: () -> Unit, onOpenDownloads: () -> Unit) {
    val context = LocalContext.current.applicationContext
    val scope = rememberCoroutineScope()
    var packageData by remember { mutableStateOf<ai.bfb.azkar.domain.quran.QuranOfflinePackage?>(null) }
    var surahInput by remember { mutableStateOf("1") }
    var ayahInput by remember { mutableStateOf("1") }
    var translation by remember { mutableStateOf<ai.bfb.azkar.domain.quran.QuranTranslationAttribution?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    var loading by remember { mutableStateOf(true) }
    LaunchedEffect(Unit) {
        loading = true
        try {
            packageData = withContext(Dispatchers.IO) { ai.bfb.azkar.data.quran.QuranOfflinePackageRepository(context).load() }
            error = null
        } catch (failure: Exception) {
            error = failure.message ?: "تعذر فحص حزمة الترجمة."
        } finally {
            loading = false
        }
    }
    Surface(Modifier.fillMaxSize(), color = Color(0xFF101512)) {
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)) {
            TextButton(onClick = onBack) { Text("رجوع", color = Color(0xFFC6A66A)) }
            Text("ترجمات معاني القرآن", color = Color(0xFFC6A66A), fontSize = 23.sp, fontWeight = FontWeight.Bold)
            val packageTranslation = packageData?.translation
            if (loading) {
                Text("جارٍ فحص حزم الترجمة…", color = Color(0xFFE7E0D1))
            } else if (packageTranslation == null) {
                Text(error ?: "لا توجد حزمة ترجمة مثبتة حاليًا.", color = Color(0xFFE7E0D1))
                Button(onClick = onOpenDownloads) { Text("فتح مركز التنزيل") }
            } else {
                OutlinedTextField(surahInput, { surahInput = it.filter(Char::isDigit) }, label = { Text("رقم السورة") }, singleLine = true)
                OutlinedTextField(ayahInput, { ayahInput = it.filter(Char::isDigit) }, label = { Text("رقم الآية") }, singleLine = true)
                Button(onClick = {
                    scope.launch {
                        try {
                            val surah = surahInput.toInt().also { require(it in 1..114) }
                            val ayah = ayahInput.toInt().also { require(it in 1..QuranWsHafsTextSource.surahAyahCount(surah)) }
                            translation = packageTranslation.attributionFor(surah to ayah)
                            error = if (translation == null) "لا توجد ترجمة لهذا الموضع." else null
                        } catch (failure: Exception) {
                            error = failure.message ?: "تعذر تحميل الترجمة."
                            translation = null
                        }
                    }
                }) { Text("عرض الترجمة") }
                error?.let { Text(it, color = Color(0xFFE6A09A), fontSize = 11.sp) }
                translation?.let {
                    Text(it.text, color = Color(0xFFE7E0D1), fontSize = 16.sp)
                    Text("${it.translatorOrPublisher} • ${it.edition}", color = Color(0xFFC6A66A), fontSize = 10.sp)
                    Text("${it.licenseName} • ${it.sourceUrl}", color = Color(0xFF9A9B91), fontSize = 9.sp)
                }
            }
        }
    }
}
