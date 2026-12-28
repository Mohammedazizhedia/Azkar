package ai.bfb.azkar

import ai.bfb.azkar.data.quran.QuranDownloadCatalogItem
import ai.bfb.azkar.data.quran.QuranDownloadCenterRepository
import ai.bfb.azkar.data.quran.isDownloadWorkWaiting
import ai.bfb.azkar.data.quran.QuranPackageDownloadWorker
import ai.bfb.azkar.data.quran.QuranicsWordMeaningPackageDownloadWorker
import ai.bfb.azkar.data.quran.TafsirOfflinePackageDownloadWorker
import ai.bfb.azkar.data.quran.TafsirOfflinePackageStore
import ai.bfb.azkar.data.quran.QuranpediaTafsirPackageDownloadWorker
import ai.bfb.azkar.data.quranws.QuranWsTajweedSchemeStore
import ai.bfb.azkar.domain.quran.QuranOfflinePackage
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.Icon
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.work.WorkInfo
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.Constraints
import androidx.work.NetworkType
import androidx.work.WorkManager
import androidx.work.workDataOf
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Locale

@Composable
internal fun QuranDownloadCenterDialog(
    surface: Color,
    text: Color,
    accent: Color,
    muted: Color,
    initialContentCategory: String = "all",
    installedPackage: QuranOfflinePackage?,
    onDismiss: () -> Unit,
    onImport: () -> Unit,
    onPackageInstalled: () -> Unit,
    onRemoveInstalled: () -> Unit
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val uriHandler = LocalUriHandler.current
    val repository = remember(context) { QuranDownloadCenterRepository(context.applicationContext) }
    val preferences = remember(context) {
        context.getSharedPreferences("azkar_quran_download_center", Context.MODE_PRIVATE)
    }
    var selectedTab by remember { mutableIntStateOf(0) }
    var selectedContentCategory by remember(initialContentCategory) { mutableStateOf(initialContentCategory) }
    var catalogUrlInput by remember { mutableStateOf(repository.savedCatalogUrl()) }
    var activeCatalogUrl by remember { mutableStateOf(repository.savedCatalogUrl()) }
    var catalogItems by remember { mutableStateOf<List<QuranDownloadCatalogItem>>(emptyList()) }
    var catalogError by remember { mutableStateOf<String?>(null) }
    var isLoading by remember { mutableStateOf(false) }
    var refreshToken by remember { mutableIntStateOf(0) }
    var allowMetered by remember { mutableStateOf(preferences.getBoolean("allow_metered_downloads", false)) }
    var confirmRemove by remember { mutableStateOf(false) }
    var madinahPagesInstalled by remember { mutableStateOf(false) }
    val tajweedStore = remember(context) { QuranWsTajweedSchemeStore(context.applicationContext) }
    var tajweedSchemeInstalled by remember { mutableStateOf(false) }
    var tajweedSchemeBusy by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(selectedTab, refreshToken) {
        if (selectedTab == 1) {
            madinahPagesInstalled = withContext(Dispatchers.IO) {
                repository.isMadinahPagesInstalled()
            }
        }
        tajweedSchemeInstalled = withContext(Dispatchers.IO) { tajweedStore.isInstalled() }
    }

    LaunchedEffect(activeCatalogUrl, refreshToken) {
        if (activeCatalogUrl.isBlank()) {
            catalogItems = emptyList()
            catalogError = null
            isLoading = false
        } else {
            isLoading = true
            catalogError = null
            val result = withContext(Dispatchers.IO) {
                runCatching {
                    repository.saveCatalogUrl(activeCatalogUrl)
                    repository.loadCatalog(activeCatalogUrl)
                }
            }
            result.onSuccess { items ->
                catalogItems = items
                catalogError = null
            }.onFailure { error ->
                catalogItems = emptyList()
                catalogError = error.message ?: "تعذر تحميل الكتالوج الموثّق."
            }
            isLoading = false
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth().fillMaxHeight(0.94f).padding(10.dp),
            shape = RoundedCornerShape(24.dp),
            color = surface,
            tonalElevation = 0.dp
        ) {
            Column(Modifier.fillMaxSize().padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Image(painter = painterResource(R.drawable.ic_azkar_rosette), contentDescription = null, modifier = Modifier.size(28.dp))
                    Column(Modifier.weight(1f).padding(horizontal = 10.dp)) {
                        Text("مركز تنزيلات المصحف", color = text, fontWeight = FontWeight.Bold, fontSize = 19.sp)
                        Text("كتالوج موثّق • إدارة الحزم • العمل دون إنترنت", color = muted, fontSize = 11.sp)
                    }
                    OutlinedButton(onClick = onDismiss) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "إغلاق المركز")
                        Text("رجوع")
                    }
                }
                Image(painter = painterResource(R.drawable.ic_azkar_divider), contentDescription = null, modifier = Modifier.fillMaxWidth().height(10.dp))
                Spacer(Modifier.height(8.dp))
                TabRow(selectedTabIndex = selectedTab) {
                    Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }, text = { Text("المتاح") })
                    Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }, text = { Text("المثبتة") })
                    Tab(selected = selectedTab == 2, onClick = { selectedTab = 2 }, text = { Text("استيراد ملف") })
                }
                Spacer(Modifier.height(8.dp))
                if (selectedTab == 0 || selectedTab == 1) {
                    Row(
                        Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf(
                            "all" to "الكل",
                            "mushaf" to "المصاحف",
                            "tafsir" to "التفاسير",
                            "translation" to "الترجمات",
                            "tajweed" to "التجويد",
                            "word_meanings" to "معاني الكلمات",
                            "recitation" to "التلاوات"
                        ).forEach { (key, label) ->
                            FilterChip(
                                selected = selectedContentCategory == key,
                                onClick = { selectedContentCategory = key },
                                label = { Text(label, fontSize = 10.sp) }
                            )
                        }
                    }
                }
                Spacer(Modifier.height(6.dp))
                when (selectedTab) {
                    0 -> Column(
                        Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text("مصدر التنزيلات", color = text, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Text("رابط Azkar الرسمي مضاف افتراضيًا؛ يمكنك تغييره عند الحاجة. يتحقق التطبيق من توقيع الكتالوج قبل إظهار أي تنزيل.", color = muted, fontSize = 11.sp, lineHeight = 17.sp)
                        Text("المساحة المتاحة للتنزيل: ${formatBytes(repository.availableStorageBytes())}", color = muted, fontSize = 10.sp)
                        OutlinedTextField(
                            value = catalogUrlInput,
                            onValueChange = { catalogUrlInput = it },
                            modifier = Modifier.fillMaxWidth(),
                            label = { Text("رابط الكتالوج الموقّع HTTPS") },
                            placeholder = { Text(QuranDownloadCenterRepository.DEFAULT_SIGNED_CATALOG_URL) },
                            singleLine = true,
                            textStyle = MaterialTheme.typography.bodySmall
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(
                                checked = allowMetered,
                                onCheckedChange = {
                                    allowMetered = it
                                    preferences.edit().putBoolean("allow_metered_downloads", it).apply()
                                }
                            )
                            Column(Modifier.weight(1f)) {
                                Text("السماح بالتنزيل عبر بيانات الهاتف", color = text, fontSize = 12.sp)
                                Text("مغلق افتراضيًا؛ عند إغلاقه ينتظر التطبيق شبكة Wi-Fi غير محدودة.", color = muted, fontSize = 10.sp)
                            }
                            OutlinedButton(
                                onClick = {
                                    activeCatalogUrl = catalogUrlInput.trim()
                                    refreshToken++
                                },
                                enabled = catalogUrlInput.isNotBlank() && !isLoading
                            ) {
                                Icon(Icons.Default.Refresh, contentDescription = null)
                                Text("تحديث")
                            }
                        }
                        if (isLoading) {
                            LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                            Text("جارٍ التحقق من توقيع الكتالوج وبيانات الحزم…", color = muted, fontSize = 11.sp)
                        }
                        catalogError?.let {
                            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)) {
                                Text(it, color = MaterialTheme.colorScheme.onErrorContainer, modifier = Modifier.padding(12.dp), fontSize = 12.sp)
                            }
                        }
                        if (activeCatalogUrl.isBlank()) {
                            InfoCard(
                                title = "لم يُضف مصدر تنزيل بعد",
                                body = "رابط كتالوج Azkar الرسمي مضبوط افتراضيًا. إذا تعذر الوصول إليه حاليًا، فهذا يعني أن نشر الكتالوج الموقّع لم يكتمل بعد. لن نعرض محتوى أو أزرار تنزيل وهمية.",
                                text = text,
                                muted = muted,
                                accent = accent
                            )
                        } else if (!isLoading && catalogError == null && catalogItems.isEmpty()) {
                            InfoCard(
                                title = "الكتالوج الموقّع لا يحتوي حزمًا",
                                body = "تم الاتصال والتحقق من التوقيع، لكن لم تُعلن أي حزم متاحة.",
                                text = text,
                                muted = muted,
                                accent = accent
                            )
                        }
                        val visibleCatalogItems = catalogItems.filter { item ->
                            selectedContentCategory == "all" || when (selectedContentCategory) {
                                "mushaf" -> item.category == QuranDownloadCenterRepository.CATEGORY_QURAN_TEXT ||
                                    item.category == QuranDownloadCenterRepository.CATEGORY_MADINAH_PAGES
                                "word_meanings" -> item.category == QuranDownloadCenterRepository.CATEGORY_TAJWEED_WORD_MEANINGS
                                "tajweed" -> false
                                else -> item.category == selectedContentCategory
                            }
                        }
                        if (visibleCatalogItems.isNotEmpty()) {
                            Text("الحزم المنشورة (${visibleCatalogItems.size})", color = text, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            visibleCatalogItems.forEach { item ->
                                CatalogPackageCard(
                                    item = item,
                                    catalogUrl = activeCatalogUrl,
                                    repository = repository,
                                    allowMetered = allowMetered,
                                    installedPackageId = installedPackage?.manifest?.packageId,
                                    installedPackageVersion = installedPackage?.manifest?.sourceVersion,
                                    surface = surface,
                                    text = text,
                                    accent = accent,
                                    muted = muted,
                                    onPackageInstalled = onPackageInstalled
                                )
                            }
                        } else if (!isLoading && catalogError == null &&
                            selectedContentCategory != "tajweed" && selectedContentCategory != "word_meanings"
                        ) {
                            InfoCard(
                                title = "لا توجد حزم منشورة في هذا القسم",
                                body = "يمكنك مراجعة المصادر المعتمدة أو العودة إلى قسم آخر. لن نعرض حزمًا غير متاحة للتثبيت.",
                                text = text, muted = muted, accent = accent
                            )
                        }
                        HorizontalDivider(color = accent.copy(alpha = 0.2f))
                        Text("أنواع المحتوى ومصادره", color = text, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        listOf(
                            "النص القرآني العثماني — حفص عن عاصم",
                            "صفحات مصحف المدينة — حزمة مستقلة موثّقة متاحة في الكتالوج الموقّع الحالي.",
                            "الترجمات — حزم QuranEnc المصرّح بها أو مزامنة الناشر",
                            "التجويد ومعاني الكلمات — مصدر موثّق ومزامنة دورية",
                            "التلاوات الصوتية — يمكن تنزيل السورة المختارة مباشرة إلى Downloads من شريط القارئ."
                        ).forEach { label ->
                            Text("• $label", color = muted, fontSize = 11.sp)
                        }
                        if (selectedContentCategory == "all" || selectedContentCategory == "tafsir") {
                            HorizontalDivider(color = accent.copy(alpha = 0.2f))
                            Text("التفاسير", color = text, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            TafsirOfflineInstallCard(
                                surface = surface,
                                text = text,
                                accent = accent,
                                muted = muted,
                                allowMetered = allowMetered,
                                onPackageInstalled = onPackageInstalled
                            )
                            QuranpediaTafsirInstallCards(
                                surface = surface,
                                text = text,
                                accent = accent,
                                muted = muted,
                                allowMetered = allowMetered,
                                onPackageInstalled = onPackageInstalled
                            )
                            Text("مصادر إضافية من QUL: افتح صفحة الإصدار ثم اختر Download JSON أو Download SQLite.", color = muted, fontSize = 11.sp, lineHeight = 16.sp)
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                TextButton(onClick = { uriHandler.openUri("https://qul.tarteel.ai/resources/tafsir/38") }) { Text("التفسير الميسر") }
                                TextButton(onClick = { uriHandler.openUri("https://qul.tarteel.ai/resources/tafsir/24") }) { Text("تفسير السعدي") }
                            }
                        }
                        if (selectedContentCategory == "all" || selectedContentCategory == "tajweed") {
                            Text("التجويد", color = text, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            QuranTajweedSchemeCard(
                                installed = tajweedSchemeInstalled,
                                busy = tajweedSchemeBusy,
                                surface = surface,
                                text = text,
                                accent = accent,
                                muted = muted,
                                onInstall = {
                                    scope.launch {
                                        tajweedSchemeBusy = true
                                        runCatching { withContext(Dispatchers.IO) { tajweedStore.install() } }
                                            .onSuccess {
                                                tajweedSchemeInstalled = true
                                                Toast.makeText(context, "تم تثبيت ألوان التجويد لرواية حفص.", Toast.LENGTH_LONG).show()
                                            }
                                            .onFailure { failure ->
                                                Toast.makeText(context, failure.message ?: "تعذر تثبيت ألوان التجويد.", Toast.LENGTH_LONG).show()
                                            }
                                        tajweedSchemeBusy = false
                                    }
                                },
                                onRemove = {
                                    scope.launch {
                                        withContext(Dispatchers.IO) { tajweedStore.remove() }
                                        tajweedSchemeInstalled = false
                                    }
                                }
                            )
                            Text("يلزم أيضًا تثبيت صفحات مصحف المدينة ذات طبقة الحروف. عند توفر الاثنين، يعمل التلوين على الصفحة نفسها دون تغيير نص القرآن.", color = muted, fontSize = 10.sp, lineHeight = 15.sp)
                        }
                        if (selectedContentCategory == "all" || selectedContentCategory == "word_meanings") {
                            Text("معاني الكلمات", color = text, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            Text("حزمة قرآنيات لمعاني الكلمات والجذور والتحليل. بيانات المعاني CC BY 4.0؛ التحليل الصرفي GPL ويجب فصله عند إعادة الاستخدام.", color = muted, fontSize = 11.sp, lineHeight = 16.sp)
                            QuranicsWordMeaningsInstallCard(
                                installedPackage = installedPackage,
                                surface = surface,
                                text = text,
                                accent = accent,
                                muted = muted,
                                allowMetered = allowMetered,
                                onPackageInstalled = onPackageInstalled
                            )
                            TextButton(onClick = { uriHandler.openUri("https://quranics.net/ar/downloads.html") }) { Text("المصدر والترخيص") }
                        }
                        if (selectedContentCategory == "all" || selectedContentCategory == "recitation") {
                            Text("التلاوات الصوتية", color = text, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            Text("مكتبة QUL تعرض تسجيلات السور والآيات وبياناتها. التنزيل داخل التطبيق يظل مرتبطًا بالمصادر التي تسمح تراخيصها بذلك.", color = muted, fontSize = 11.sp, lineHeight = 16.sp)
                            TextButton(onClick = { uriHandler.openUri("https://qul.tarteel.ai/resources/recitation") }) { Text("فتح مكتبة القراء والتلاوات") }
                        }
                        Text("التفسير الميسر من QuranEnc يُنزَّل ويُثبَّت داخل Azkar دون إنترنت. روابط QUL الإضافية تفتح صفحات المصدر ولا تعني أن تلك الطبعات الأخرى قد ثُبّتت.", color = muted, fontSize = 10.sp, lineHeight = 15.sp)
                        Text(
                            "رابط الكتالوج الرسمي مضاف تلقائيًا، ويصبح قابلًا للاستخدام فور نشر النسخة الموقّعة. حزم النص المستقلة مقيدة بمصدر Tanzil المرخّص. بيانات Quran Foundation المتاحة عبر Content Sync لا تُعاد استضافتها كحزم مستقلة؛ تُزامن كل 7 أيام عند توفر الاتصال، والتلاوات المسموح بها تُحفظ في مساحة التطبيق الخاصة ولا تُصدّر. لن تستبدل أي حزمة اختيارية نص القرآن الأساسي.",
                            color = muted,
                            fontSize = 10.sp,
                            lineHeight = 16.sp
                        )
                    }
                    1 -> Column(
                        Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        if (selectedContentCategory == "all" || selectedContentCategory == "mushaf") {
                            if (installedPackage == null && !madinahPagesInstalled) {
                                Icon(Icons.Default.Inventory2, contentDescription = null, tint = muted, modifier = Modifier.align(Alignment.CenterHorizontally))
                                Text("لا توجد حزم مصحف مثبتة حاليًا.", color = text, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
                                Text("يمكنك تنزيل مصحف المدينة أو حزمة النص القرآني من قسم المصاحف.", color = muted, textAlign = TextAlign.Center, fontSize = 12.sp)
                            }
                            if (madinahPagesInstalled) {
                                Card(colors = CardDefaults.cardColors(containerColor = accent.copy(alpha = 0.08f))) {
                                    Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(Icons.Default.CheckCircle, contentDescription = null, tint = accent)
                                            Text("صفحات مصحف المدينة", color = text, fontWeight = FontWeight.Bold, fontSize = 16.sp, modifier = Modifier.padding(start = 8.dp))
                                            Spacer(Modifier.weight(1f))
                                            Text("مثبتة", color = accent, fontWeight = FontWeight.SemiBold, fontSize = 11.sp)
                                        }
                                        Text("المصدر: Quran.ws", color = muted, fontSize = 12.sp)
                                        Text("الإصدار: data-v0.7.0 • رواية حفص عن عاصم", color = muted, fontSize = 12.sp)
                                        Text("604 صفحة مصحف موثّقة مع ملفات بيانات الكلمات.", color = muted, fontSize = 12.sp)
                                    }
                                }
                            }
                            if (installedPackage != null) {
                                val manifest = installedPackage.manifest
                                Card(colors = CardDefaults.cardColors(containerColor = accent.copy(alpha = 0.08f))) {
                                    Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(Icons.Default.CheckCircle, contentDescription = null, tint = accent)
                                            Text(manifest.displayName, color = text, fontWeight = FontWeight.Bold, fontSize = 16.sp, modifier = Modifier.padding(start = 8.dp))
                                        }
                                        Text("المصدر: ${manifest.sourceName}", color = muted, fontSize = 12.sp)
                                        Text("الإصدار: ${manifest.sourceVersion}", color = muted, fontSize = 12.sp)
                                        Text("الرواية: ${manifest.riwaya} • الرسم: ${manifest.script}", color = muted, fontSize = 12.sp)
                                        Text("السور: ${manifest.surahCount} • الآيات: ${manifest.ayahCount}", color = muted, fontSize = 12.sp)
                                        Text("الترخيص: ${manifest.licenseName}", color = muted, fontSize = 12.sp)
                                        HorizontalDivider(color = accent.copy(alpha = 0.25f))
                                        Text("SHA-256", color = accent, fontWeight = FontWeight.SemiBold, fontSize = 11.sp)
                                        Text(manifest.sha256, color = muted, fontSize = 9.sp)
                                    }
                                }
                                Text("هذه هي حزمة النص الأساسية التي يستخدمها القارئ. حذفها يوقف عرض النص دون اتصال حتى تثبيت حزمة أخرى.", color = muted, fontSize = 11.sp, lineHeight = 17.sp)
                                OutlinedButton(onClick = { confirmRemove = true }, modifier = Modifier.fillMaxWidth()) {
                                    Text("حذف حزمة النص المثبتة")
                                }
                            }
                        }
                        if (selectedContentCategory == "all" || selectedContentCategory == "tafsir") {
                            Text("التفاسير", color = text, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            TafsirOfflineInstallCard(
                                surface = surface, text = text, accent = accent, muted = muted,
                                allowMetered = allowMetered,
                                onPackageInstalled = onPackageInstalled
                            )
                            QuranpediaTafsirInstallCards(
                                surface = surface, text = text, accent = accent, muted = muted,
                                allowMetered = allowMetered,
                                onPackageInstalled = onPackageInstalled
                            )
                            Text("التغطية: البغوي والسعدي والطبري وابن كثير — طبعة دار الكتب العلمية — 6,236 آية كاملة وفق الحزم المنشورة الموثقة.", color = muted, fontSize = 10.sp, lineHeight = 15.sp)
                        }
                        if (selectedContentCategory == "all" || selectedContentCategory == "tajweed") {
                            Text("التجويد", color = text, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            QuranTajweedSchemeCard(
                                installed = tajweedSchemeInstalled,
                                busy = tajweedSchemeBusy,
                                surface = surface, text = text, accent = accent, muted = muted,
                                onInstall = {
                                    scope.launch {
                                        tajweedSchemeBusy = true
                                        runCatching { withContext(Dispatchers.IO) { tajweedStore.install() } }
                                            .onSuccess { tajweedSchemeInstalled = true; Toast.makeText(context, "تم تثبيت ألوان التجويد.", Toast.LENGTH_SHORT).show() }
                                            .onFailure { Toast.makeText(context, it.message ?: "تعذر تثبيت ألوان التجويد.", Toast.LENGTH_LONG).show() }
                                        tajweedSchemeBusy = false
                                    }
                                },
                                onRemove = {
                                    scope.launch { withContext(Dispatchers.IO) { tajweedStore.remove() }; tajweedSchemeInstalled = false }
                                }
                            )
                        }
                        if (selectedContentCategory == "all" || selectedContentCategory == "word_meanings") {
                            Text("معاني الكلمات", color = text, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            QuranicsWordMeaningsInstallCard(
                                installedPackage = installedPackage,
                                surface = surface, text = text, accent = accent, muted = muted,
                                allowMetered = allowMetered,
                                onPackageInstalled = onPackageInstalled
                            )
                            Text("الحزمة الحالية توفر معاني الكلمات والمواضع الصعبة، ولا تتضمن ألوان التجويد.", color = muted, fontSize = 10.sp, lineHeight = 15.sp)
                        }
                        if (selectedContentCategory == "translation" || selectedContentCategory == "recitation") {
                            InfoCard(
                                title = "لا توجد حزمة مثبتة في هذا القسم",
                                body = "المصادر المتاحة تظهر في تبويب المتاح. لا نعرض أي ملف على أنه مثبت دون التحقق من وجوده داخل التطبيق.",
                                text = text, muted = muted, accent = accent
                            )
                        }
                    }
                    else -> Column(
                        Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(Icons.Default.FolderOpen, contentDescription = null, tint = accent)
                        Text("استيراد حزمة من الجهاز", color = text, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        Text(
                            "اختر ملف ZIP يحتوي manifest.json و ayahs.json و surahs.json وإشعار الترخيص. سيتحقق التطبيق من بنية الحزمة ومصادرها وبصماتها وتغطية السور والآيات والصفحات قبل استبدال النسخة الحالية.",
                            color = muted,
                            fontSize = 12.sp,
                            lineHeight = 19.sp,
                            textAlign = TextAlign.Center
                        )
                        Button(onClick = onImport, modifier = Modifier.fillMaxWidth()) {
                            Icon(Icons.Default.FolderOpen, contentDescription = null)
                            Text("اختيار ملف ZIP")
                        }
                    }
                }
            }
        }
    }

    if (confirmRemove) {
        AlertDialog(
            onDismissRequest = { confirmRemove = false },
            title = { Text("حذف حزمة القرآن؟") },
            text = { Text("سيُحذف ملف الحزمة المحلية. لن تُحذف العلامات المرجعية أو سجل القراءة، لكن لن يظهر نص القرآن دون اتصال حتى تثبيت حزمة أخرى.") },
            confirmButton = {
                TextButton(onClick = {
                    confirmRemove = false
                    onRemoveInstalled()
                }) { Text("حذف الحزمة") }
            },
            dismissButton = {
                TextButton(onClick = { confirmRemove = false }) { Text("إلغاء") }
            }
        )
    }
}

@Composable
private fun CatalogPackageCard(
    item: QuranDownloadCatalogItem,
    catalogUrl: String,
    repository: QuranDownloadCenterRepository,
    allowMetered: Boolean,
    installedPackageId: String?,
    installedPackageVersion: String?,
    surface: Color,
    text: Color,
    accent: Color,
    muted: Color,
    onPackageInstalled: () -> Unit
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val uriHandler = LocalUriHandler.current
    val workManager = remember(context) { WorkManager.getInstance(context.applicationContext) }
    val workInfos by remember(item.packageId) {
        workManager.getWorkInfosForUniqueWorkFlow(repository.workName(item.packageId))
    }.collectAsState(initial = emptyList())
    val workInfo = workInfos.firstOrNull()
    val state = workInfo?.state
    val progress = workInfo?.progress?.getInt(QuranPackageDownloadWorker.KEY_PROGRESS, -1) ?: -1
    val bytes = workInfo?.progress?.getLong(QuranPackageDownloadWorker.KEY_PROGRESS_BYTES, 0L) ?: 0L
    val total = workInfo?.progress?.getLong(QuranPackageDownloadWorker.KEY_PROGRESS_TOTAL, item.sizeBytes) ?: item.sizeBytes
    var actionError by remember(item.packageId) { mutableStateOf<String?>(null) }
    val isPrimaryText = item.category == QuranDownloadCenterRepository.CATEGORY_QURAN_TEXT
    val isMadinahPages = item.category == QuranDownloadCenterRepository.CATEGORY_MADINAH_PAGES
    val canDownload = isPrimaryText || isMadinahPages
    var madinahPagesInstalled by remember(item.packageId) { mutableStateOf(false) }
    LaunchedEffect(item.packageId, state) {
        madinahPagesInstalled = if (isMadinahPages) {
            withContext(Dispatchers.IO) { repository.isMadinahPagesInstalled() }
        } else false
    }
    val isRunning = state == WorkInfo.State.RUNNING
    val isWaiting = isDownloadWorkWaiting(state)
    val alreadyInstalled = if (isPrimaryText) {
        installedPackageId == item.packageId && installedPackageVersion == item.version && state != WorkInfo.State.RUNNING
    } else {
        madinahPagesInstalled && state != WorkInfo.State.RUNNING
    }

    LaunchedEffect(workInfo?.id, state, madinahPagesInstalled) {
        if (state == WorkInfo.State.SUCCEEDED &&
            (isPrimaryText || (isMadinahPages && madinahPagesInstalled))
        ) {
            onPackageInstalled()
        }
    }

    Card(colors = CardDefaults.cardColors(containerColor = surface), shape = RoundedCornerShape(16.dp)) {
        Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(item.title, color = text, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Text(categoryLabel(item.category), color = accent, fontSize = 10.sp)
                }
                Text(formatBytes(item.sizeBytes), color = muted, fontSize = 10.sp)
            }
            Text(
                listOfNotNull(
                    item.version.takeIf { it.isNotBlank() }?.let { "الإصدار $it" },
                    item.riwaya.takeIf { it.isNotBlank() }?.let { "الرواية $it" },
                    item.language.takeIf { it.isNotBlank() }?.let { "اللغة $it" },
                    item.edition.takeIf { it.isNotBlank() }?.let { "الطبعة $it" }
                ).joinToString(" • "),
                color = muted,
                fontSize = 10.sp
            )
            Text("المصدر: ${item.sourceName} • الترخيص: ${item.licenseName}", color = muted, fontSize = 10.sp)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TextButton(onClick = { uriHandler.openUri(item.sourceUrl) }) { Text("فتح المصدر", fontSize = 10.sp) }
                TextButton(onClick = { uriHandler.openUri(item.licenseUrl) }) { Text("قراءة الترخيص", fontSize = 10.sp) }
            }
            if (item.description.isNotBlank()) Text(item.description, color = muted, fontSize = 11.sp)
            if (item.updatedAt.isNotBlank()) Text("آخر تحديث: ${item.updatedAt}", color = muted, fontSize = 9.sp)
            when {
                !canDownload -> Text(
                    "غير مفعّل بعد: هذا النوع يحتاج مخزنًا ومثبتًا مستقلين ومراجعة ترخيص المحتوى قبل التنزيل.",
                    color = muted,
                    fontSize = 10.sp
                )
                isMadinahPages && alreadyInstalled -> Text(
                    "صفحات مصحف المدينة مثبتة محليًا: 604 صفحة، ويمكن فتحها مباشرة داخل قارئ المصحف.",
                    color = accent,
                    fontSize = 11.sp
                )
                alreadyInstalled -> Text("هذه الحزمة مثبتة حاليًا.", color = accent, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                isRunning -> {
                    if (progress >= 0) LinearProgressIndicator(progress = progress / 100f, modifier = Modifier.fillMaxWidth())
                    Text(
                        if (progress >= 0) "التنزيل: $progress% (${formatBytes(bytes)} / ${formatBytes(total)})" else "التنزيل يعمل الآن…",
                        color = muted,
                        fontSize = 10.sp
                    )
                }
                isWaiting -> Text(
                    "هناك طلب تنزيل محفوظ في الانتظار. إذا ظل معلقًا بعد تحديث التطبيق، يمكنك إعادة تشغيله الآن.",
                    color = muted,
                    fontSize = 10.sp
                )
                state == WorkInfo.State.FAILED -> Text("فشل التنزيل أو التحقق. يمكنك إعادة المحاولة.", color = MaterialTheme.colorScheme.error, fontSize = 10.sp)
                state == WorkInfo.State.CANCELLED -> Text("أُوقف التنزيل. يمكن استكماله إذا كان الخادم يدعم Range.", color = muted, fontSize = 10.sp)
            }
            actionError?.let { Text(it, color = MaterialTheme.colorScheme.error, fontSize = 10.sp) }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                when {
                    !canDownload -> OutlinedButton(onClick = {}, enabled = false, modifier = Modifier.weight(1f)) {
                        Text("غير متاح بعد")
                    }
                    alreadyInstalled -> OutlinedButton(onClick = {}, enabled = false, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Default.CheckCircle, contentDescription = null)
                        Text("مثبتة")
                    }
                    isRunning -> OutlinedButton(
                        onClick = {
                            repository.cancelDownload(item.packageId)
                            actionError = null
                        },
                        modifier = Modifier.weight(1f)
                    ) { Text("إيقاف مؤقت") }
                    else -> Button(
                        onClick = {
                            runCatching { repository.enqueueDownload(catalogUrl, item, allowMetered, restartWaitingWork = isWaiting) }
                                .onFailure { actionError = it.message ?: "تعذر بدء التنزيل." }
                                .onSuccess { actionError = null }
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.Download, contentDescription = null)
                        Text(if (isWaiting) "إعادة تشغيل التنزيل" else if (state == WorkInfo.State.CANCELLED || state == WorkInfo.State.FAILED) "استكمال / إعادة المحاولة" else if (isMadinahPages) "تنزيل صفحات المصحف" else "تنزيل")
                    }
                }
            }
        }
    }
}

@Composable
private fun InfoCard(
    title: String,
    body: String,
    text: Color,
    muted: Color,
    accent: Color
) {
    Card(colors = CardDefaults.cardColors(containerColor = accent.copy(alpha = 0.09f))) {
        Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(title, color = text, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            Text(body, color = muted, fontSize = 11.sp, lineHeight = 17.sp)
        }
    }
}

private fun categoryLabel(category: String): String = when (category) {
    "quran_text" -> "النص القرآني الأساسي"
    "madinah_pages" -> "صفحات مصحف المدينة"
    "tafsir" -> "التفسير"
    "translation" -> "الترجمة"
    "tajweed" -> "التجويد"
    "word_meanings" -> "معاني الكلمات"
    "tajweed_word_meanings" -> "معاني الكلمات"
    "recitation" -> "التلاوات الصوتية"
    else -> category
}

private fun formatBytes(bytes: Long): String = when {
    bytes >= 1024L * 1024L -> String.format(Locale.ROOT, "%.1f MB", bytes / (1024f * 1024f))
    bytes >= 1024L -> String.format(Locale.ROOT, "%.0f KB", bytes / 1024f)
    else -> "$bytes B"
}


@Composable
private fun QuranicsWordMeaningsInstallCard(
    installedPackage: QuranOfflinePackage?,
    surface: Color,
    text: Color,
    accent: Color,
    muted: Color,
    allowMetered: Boolean,
    onPackageInstalled: () -> Unit
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val workManager = remember(context) { WorkManager.getInstance(context.applicationContext) }
    val workInfos by remember {
        workManager.getWorkInfosForUniqueWorkFlow(QuranicsWordMeaningPackageDownloadWorker.UNIQUE_WORK_NAME)
    }.collectAsState(initial = emptyList())
    val workInfo = workInfos.firstOrNull()
    val state = workInfo?.state
    val isInstalled = installedPackage?.let { pkg ->
        pkg.manifest.sourceVersion == "1.1+quranics-v5-20261125" &&
            pkg.manifest.includesWordMeanings &&
            pkg.wordMeanings.isNotEmpty()
    } == true
    val isRunning = state == WorkInfo.State.RUNNING
    val isWaiting = state == WorkInfo.State.ENQUEUED || state == WorkInfo.State.BLOCKED
    val progress = workInfo?.progress?.getInt(QuranicsWordMeaningPackageDownloadWorker.KEY_PROGRESS, -1) ?: -1
    val stage = workInfo?.progress?.getString(QuranicsWordMeaningPackageDownloadWorker.KEY_STAGE)
    val isFinalizing = stage == QuranicsWordMeaningPackageDownloadWorker.STAGE_VERIFYING ||
        stage == QuranicsWordMeaningPackageDownloadWorker.STAGE_INSTALLING
    val progressLabel = when (stage) {
        QuranicsWordMeaningPackageDownloadWorker.STAGE_DOWNLOADING -> if (progress >= 0) "تنزيل الحزمة: $progress٪" else "جارٍ تنزيل الحزمة…"
        QuranicsWordMeaningPackageDownloadWorker.STAGE_VERIFYING -> "اكتمل التنزيل؛ جارٍ التحقق من سلامة الحزمة…"
        QuranicsWordMeaningPackageDownloadWorker.STAGE_INSTALLING -> "تم التحقق؛ جارٍ تثبيت المعاني داخل المصحف…"
        QuranicsWordMeaningPackageDownloadWorker.STAGE_COMPLETE -> "اكتمل التنزيل والتثبيت."
        else -> if (isWaiting) "بانتظار استكمال التنزيل…" else if (progress >= 0) "تنزيل الحزمة: $progress٪" else "جارٍ تنزيل الحزمة…"
    }
    val error = if (state == WorkInfo.State.FAILED) {
        workInfo?.outputData?.getString(QuranicsWordMeaningPackageDownloadWorker.KEY_ERROR)
    } else null
    val installedCount = installedPackage?.wordMeanings?.values?.sumOf { it.words.count { word -> word.isDifficultWord } } ?: 0

    LaunchedEffect(workInfo?.id, state) {
        if (state == WorkInfo.State.SUCCEEDED) onPackageInstalled()
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = surface),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
            Text("تفعيل معاني الكلمات الصعبة دون إنترنت", color = text, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            Text(
                "حزمة عربية موثّقة؛ يُلوَّن اللفظ قليل التكرار (مرتان أو أقل) فقط بعد مطابقة موضعه حرفيًا مع نص حفص. تُستثنى أربعة مواضع تختلف فيها تجزئة المصدر، ولفظان لا يتطابق رسمهما.",
                color = muted,
                fontSize = 10.sp,
                lineHeight = 15.sp
            )
            if (isRunning || isWaiting) {
                TextButton(onClick = { workManager.cancelUniqueWork(QuranicsWordMeaningPackageDownloadWorker.UNIQUE_WORK_NAME) }) {
                    Text("إلغاء التنزيل", color = MaterialTheme.colorScheme.error, fontSize = 10.sp)
                }
                if (isFinalizing || isWaiting || progress < 0) {
                    LinearProgressIndicator(
                        modifier = Modifier.fillMaxWidth(),
                        color = accent
                    )
                } else {
                    LinearProgressIndicator(
                        progress = { (progress / 100f).coerceIn(0f, 1f) },
                        modifier = Modifier.fillMaxWidth(),
                        color = accent
                    )
                }
                Text(progressLabel, color = muted, fontSize = 11.sp)
            }
            if (isInstalled) {
                Text("مفعّلة داخل القارئ — $installedCount موضعًا ملوّنًا", color = accent, fontWeight = FontWeight.SemiBold, fontSize = 11.sp)
            }
            if (error != null) {
                Text(error, color = MaterialTheme.colorScheme.error, fontSize = 10.sp)
            }
            Button(
                onClick = {
                    val constraints = Constraints.Builder()
                        .setRequiredNetworkType(if (allowMetered) NetworkType.CONNECTED else NetworkType.UNMETERED)
                        .build()
                    val request = OneTimeWorkRequestBuilder<QuranicsWordMeaningPackageDownloadWorker>()
                        .setConstraints(constraints)
                        .build()
                    workManager.enqueueUniqueWork(
                        QuranicsWordMeaningPackageDownloadWorker.UNIQUE_WORK_NAME,
                        ExistingWorkPolicy.KEEP,
                        request
                    )
                },
                enabled = !isInstalled && !isRunning && !isWaiting,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.Download, contentDescription = null)
                Text(if (isInstalled) "المعاني مفعّلة" else "تنزيل وتفعيل داخل المصحف")
            }
            Text("المصدر: Quranics • معاني الكلمات CC BY 4.0 • بيانات الصرف GPL مستبعدة من الحزمة.", color = muted, fontSize = 9.sp)
        }
    }
}


@Composable
private fun QuranpediaTafsirInstallCards(
    surface: Color,
    text: Color,
    accent: Color,
    muted: Color,
    allowMetered: Boolean,
    onPackageInstalled: () -> Unit
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val workManager = remember(context) { WorkManager.getInstance(context.applicationContext) }
    val store = remember(context) { TafsirOfflinePackageStore(context.applicationContext) }
    val scope = rememberCoroutineScope()
    val packages = listOf(
        Triple(TafsirOfflinePackageStore.QURANPEDIA_BAGHAWI_PACKAGE_ID, "تفسير البغوي", "6,236 آية كاملة"),
        Triple(TafsirOfflinePackageStore.QURANPEDIA_SAADI_PACKAGE_ID, "تفسير السعدي", "6,236 آية كاملة"),
        Triple(TafsirOfflinePackageStore.QURANPEDIA_TABARI_PACKAGE_ID, "تفسير الطبري", "6,236 آية كاملة"),
        Triple(TafsirOfflinePackageStore.QURANPEDIA_IBN_KATHIR_PACKAGE_ID, "ابن كثير — دار الكتب العلمية", "6,236 آية كاملة")
    )
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        packages.forEach { (packageId, label, coverageLabel) ->
            val uniqueWorkName = remember(packageId) { "quranpedia-tafsir-$packageId" }
            val workInfos by remember(uniqueWorkName) {
                workManager.getWorkInfosForUniqueWorkFlow(uniqueWorkName)
            }.collectAsState(initial = emptyList())
            val workInfo = workInfos.firstOrNull()
            val state = workInfo?.state
            val running = state == WorkInfo.State.RUNNING
            val waiting = state == WorkInfo.State.ENQUEUED || state == WorkInfo.State.BLOCKED
            val progress = workInfo?.progress?.getInt(QuranpediaTafsirPackageDownloadWorker.KEY_PROGRESS, -1) ?: -1
            val error = if (state == WorkInfo.State.FAILED) {
                workInfo.outputData.getString(QuranpediaTafsirPackageDownloadWorker.KEY_ERROR)
            } else null
            var installedAyahs by remember(packageId) { mutableIntStateOf(0) }
            var confirmRemove by remember(packageId) { mutableStateOf(false) }

            LaunchedEffect(packageId, state, workInfo?.id) {
                installedAyahs = withContext(Dispatchers.IO) { store.coverageCount(packageId) }
                if (state == WorkInfo.State.SUCCEEDED && installedAyahs > 0) onPackageInstalled()
            }

            Card(
                colors = CardDefaults.cardColors(containerColor = surface),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    Modifier.fillMaxWidth().padding(11.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(label, color = text, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    Text(coverageLabel, color = muted, fontSize = 10.sp)
                    if (running || waiting) {
                        TextButton(onClick = { workManager.cancelUniqueWork(uniqueWorkName) }) { Text("إلغاء التنزيل", color = MaterialTheme.colorScheme.error, fontSize = 10.sp) }
                        LinearProgressIndicator(
                            progress = { if (progress >= 0) progress / 100f else 0f },
                            modifier = Modifier.fillMaxWidth(),
                            color = accent
                        )
                        Text(
                            if (progress >= 0) "تنزيل وتثبيت: $progress٪" else "جارٍ التنزيل والتحقق والتثبيت…",
                            color = muted,
                            fontSize = 10.sp
                        )
                    }
                    if (installedAyahs > 0) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("مثبّت دون اتصال • $installedAyahs/6,236 آية", color = accent, fontSize = 10.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                            OutlinedButton(onClick = { confirmRemove = true }, enabled = !running && !waiting) { Text("إزالة", fontSize = 10.sp) }
                        }
                    }
                    if (!error.isNullOrBlank()) {
                        Text(error, color = MaterialTheme.colorScheme.error, fontSize = 10.sp)
                    }
                    if (confirmRemove) {
                        AlertDialog(
                            onDismissRequest = { confirmRemove = false },
                            title = { Text("حذف التفسير المثبت؟") },
                            text = { Text("سيُحذف الملف المحلي لهذا التفسير من الجهاز، ولن تتأثر بقية الطبعات.") },
                            confirmButton = {
                                TextButton(onClick = {
                                    confirmRemove = false
                                    scope.launch {
                                        val removed = withContext(Dispatchers.IO) { store.remove(packageId) }
                                        if (removed) {
                                            installedAyahs = 0
                                            onPackageInstalled()
                                        } else {
                                            Toast.makeText(context, "تعذر حذف حزمة التفسير.", Toast.LENGTH_LONG).show()
                                        }
                                    }
                                }) { Text("حذف") }
                            },
                            dismissButton = { TextButton(onClick = { confirmRemove = false }) { Text("إلغاء") } }
                        )
                    }
                    Button(
                        onClick = {
                            val constraints = Constraints.Builder()
                                .setRequiredNetworkType(if (allowMetered) NetworkType.CONNECTED else NetworkType.UNMETERED)
                                .build()
                            val request = OneTimeWorkRequestBuilder<QuranpediaTafsirPackageDownloadWorker>()
                                .setConstraints(constraints)
                                .setInputData(workDataOf(QuranpediaTafsirPackageDownloadWorker.KEY_PACKAGE_ID to packageId))
                                .build()
                            workManager.enqueueUniqueWork(uniqueWorkName, ExistingWorkPolicy.KEEP, request)
                        },
                        enabled = installedAyahs == 0 && !running && !waiting,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.Download, contentDescription = null)
                        Text(if (installedAyahs > 0) "مثبّت" else "تنزيل وتثبيت دون إنترنت")
                    }
                }
            }
        }
    }
}

@Composable
private fun TafsirOfflineInstallCard(
    surface: Color,
    text: Color,
    accent: Color,
    muted: Color,
    allowMetered: Boolean,
    onPackageInstalled: () -> Unit
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val uriHandler = LocalUriHandler.current
    val workManager = remember(context) { WorkManager.getInstance(context.applicationContext) }
    val store = remember(context) { TafsirOfflinePackageStore(context.applicationContext) }
    var isInstalled by remember { mutableStateOf(false) }
    var confirmRemove by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val workInfos by remember {
        workManager.getWorkInfosForUniqueWorkFlow(TafsirOfflinePackageDownloadWorker.UNIQUE_WORK_NAME)
    }.collectAsState(initial = emptyList())
    val workInfo = workInfos.firstOrNull()
    val state = workInfo?.state
    val isRunning = state == WorkInfo.State.RUNNING
    val isWaiting = state == WorkInfo.State.ENQUEUED || state == WorkInfo.State.BLOCKED
    val progress = workInfo?.progress?.getInt(TafsirOfflinePackageDownloadWorker.KEY_PROGRESS, -1) ?: -1
    val error = if (state == WorkInfo.State.FAILED) {
        workInfo?.outputData?.getString(TafsirOfflinePackageDownloadWorker.KEY_ERROR)
    } else null

    LaunchedEffect(Unit) {
        isInstalled = withContext(Dispatchers.IO) { store.load() != null }
    }
    LaunchedEffect(workInfo?.id, state) {
        if (state == WorkInfo.State.SUCCEEDED) {
            isInstalled = withContext(Dispatchers.IO) { store.load() != null }
            onPackageInstalled()
        }
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = surface),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
            Text("التفسير الميسر — كامل المصحف دون إنترنت", color = text, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            Text("6,236 آية • QuranEnc.com • الإصدار 1.0.1 • النص والهوامش محفوظة كما وردت من المصدر.", color = muted, fontSize = 10.sp, lineHeight = 15.sp)
            if (isRunning || isWaiting) {
                TextButton(onClick = { workManager.cancelUniqueWork(TafsirOfflinePackageDownloadWorker.UNIQUE_WORK_NAME) }) {
                    Text("إلغاء التنزيل", color = MaterialTheme.colorScheme.error, fontSize = 10.sp)
                }
                LinearProgressIndicator(
                    progress = { if (progress >= 0) progress / 100f else 0f },
                    modifier = Modifier.fillMaxWidth(),
                    color = accent
                )
                Text(if (progress >= 0) "تنزيل وتثبيت التفسير: $progress٪" else "جارٍ تنزيل التفسير والتحقق منه وتثبيته…", color = muted, fontSize = 11.sp)
            }
            if (isInstalled) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("مثبّت ويعمل دون اتصال", color = accent, fontWeight = FontWeight.SemiBold, fontSize = 11.sp, modifier = Modifier.weight(1f))
                    OutlinedButton(onClick = { confirmRemove = true }, enabled = !isRunning && !isWaiting) { Text("إزالة", fontSize = 10.sp) }
                }
            }
            if (confirmRemove) {
                AlertDialog(
                    onDismissRequest = { confirmRemove = false },
                    title = { Text("حذف التفسير الميسر؟") },
                    text = { Text("سيُحذف ملف التفسير المحلي من الجهاز.") },
                    confirmButton = {
                        TextButton(onClick = {
                            confirmRemove = false
                            scope.launch {
                                val removed = withContext(Dispatchers.IO) { store.remove(TafsirOfflinePackageStore.AL_MUYASSAR_PACKAGE_ID) }
                                if (removed) {
                                    isInstalled = false
                                    onPackageInstalled()
                                } else {
                                    Toast.makeText(context, "تعذر حذف التفسير الميسر.", Toast.LENGTH_LONG).show()
                                }
                            }
                        }) { Text("حذف") }
                    },
                    dismissButton = { TextButton(onClick = { confirmRemove = false }) { Text("إلغاء") } }
                )
            }
            if (error != null) {
                Text(error, color = MaterialTheme.colorScheme.error, fontSize = 10.sp)
            }
            Button(
                onClick = {
                    val constraints = Constraints.Builder()
                        .setRequiredNetworkType(if (allowMetered) NetworkType.CONNECTED else NetworkType.UNMETERED)
                        .build()
                    val request = OneTimeWorkRequestBuilder<TafsirOfflinePackageDownloadWorker>()
                        .setConstraints(constraints)
                        .build()
                    workManager.enqueueUniqueWork(
                        TafsirOfflinePackageDownloadWorker.UNIQUE_WORK_NAME,
                        ExistingWorkPolicy.KEEP,
                        request
                    )
                },
                enabled = !isInstalled && !isRunning && !isWaiting,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.Download, contentDescription = null)
                Text(if (isInstalled) "التفسير الميسر مفعّل" else "تنزيل وتثبيت التفسير الميسر")
            }
            Text("شروط المصدر: حفظ QuranEnc.com ورقم الإصدار وعدم تعديل النص أو حذف الهوامش.", color = muted, fontSize = 9.sp)
            TextButton(onClick = { uriHandler.openUri("https://quranenc.com/en/browse/arabic_moyassar") }) {
                Text("فتح المصدر الرسمي")
            }
        }
    }
}

@Composable
private fun QuranTajweedSchemeCard(
    installed: Boolean,
    busy: Boolean,
    surface: Color,
    text: Color,
    accent: Color,
    muted: Color,
    onInstall: () -> Unit,
    onRemove: () -> Unit
) {
    Card(colors = CardDefaults.cardColors(containerColor = surface), shape = RoundedCornerShape(14.dp)) {
        Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("مخطط دار المعرفة • حفص", color = text, fontWeight = FontWeight.SemiBold, fontSize = 12.sp, modifier = Modifier.weight(1f))
                Text(if (installed) "مثبت" else "غير مثبت", color = if (installed) accent else muted, fontSize = 10.sp)
            }
            Text("ألوان أحكام التجويد لكل حرف من Quran.ws، إصدار v0.3.0، بترخيص CC BY 4.0 مع إعفاء الإسناد داخل التطبيق. تُفحص البصمة قبل التثبيت.", color = muted, fontSize = 10.sp, lineHeight = 15.sp)
            if (busy) {
                LinearProgressIndicator(Modifier.fillMaxWidth(), color = accent)
            } else if (installed) {
                OutlinedButton(onClick = onRemove, modifier = Modifier.fillMaxWidth()) { Text("إزالة حزمة ألوان التجويد") }
            } else {
                Button(onClick = onInstall, modifier = Modifier.fillMaxWidth()) {
                    Icon(Icons.Default.Download, contentDescription = null)
                    Spacer(Modifier.size(6.dp))
                    Text("تنزيل ألوان التجويد")
                }
            }
        }
    }
}
