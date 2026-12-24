package ai.bfb.azkar

import ai.bfb.azkar.data.quran.QuranRecitationDownloadWorker
import ai.bfb.azkar.data.quran.QuranRecitationClipDownloadWorker
import ai.bfb.azkar.data.quran.QuranRecitationLibraryStore
import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.work.ExistingWorkPolicy
import androidx.work.Constraints
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkInfo
import androidx.work.WorkManager
import androidx.work.workDataOf
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Locale

private val recitationSurahNames = listOf(
    "الفاتحة","البقرة","آل عمران","النساء","المائدة","الأنعام","الأعراف","الأنفال","التوبة","يونس",
    "هود","يوسف","الرعد","إبراهيم","الحجر","النحل","الإسراء","الكهف","مريم","طه","الأنبياء","الحج",
    "المؤمنون","النور","الفرقان","الشعراء","النمل","القصص","العنكبوت","الروم","لقمان","السجدة",
    "الأحزاب","سبأ","فاطر","يس","الصافات","ص","الزمر","غافر","فصلت","الشورى","الزخرف","الدخان",
    "الجاثية","الأحقاف","محمد","الفتح","الحجرات","ق","الذاريات","الطور","النجم","القمر","الرحمن",
    "الواقعة","الحديد","المجادلة","الحشر","الممتحنة","الصف","الجمعة","المنافقون","التغابن","الطلاق",
    "التحريم","الملك","القلم","الحاقة","المعارج","نوح","الجن","المزمل","المدثر","القيامة","الإنسان",
    "المرسلات","النبأ","النازعات","عبس","التكوير","الانفطار","المطففين","الانشقاق","البروج","الطارق",
    "الأعلى","الغاشية","الفجر","البلد","الشمس","الليل","الضحى","الشرح","التين","العلق","القدر",
    "البينة","الزلزلة","العاديات","القارعة","التكاثر","العصر","الهمزة","الفيل","قريش","الماعون",
    "الكوثر","الكافرون","النصر","المسد","الإخلاص","الفلق","الناس"
)

@Composable
internal fun QuranRecitationLibraryDialog(
    recitationCode: String,
    reciterName: String,
    recitationName: String,
    surahCount: Int,
    publishedSurahs: List<Int>,
    surface: Color,
    text: Color,
    accent: Color,
    muted: Color,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var availableSurahs by remember(recitationCode) { mutableStateOf(publishedSurahs.distinct().sorted()) }
    var catalogLoading by remember(recitationCode) { mutableStateOf(true) }
    var catalogError by remember(recitationCode) { mutableStateOf<String?>(null) }
    var catalogReloadToken by remember { mutableStateOf(0) }
    val availableSurahCount = availableSurahs.size
    val store = remember(context) { QuranRecitationLibraryStore(context.applicationContext) }
    val workManager = remember(context) { WorkManager.getInstance(context.applicationContext) }
    val libraryUniqueWorkName = remember(recitationCode) { "quran-recitation-library-$recitationCode" }
    val libraryWorkInfos by remember(libraryUniqueWorkName) {
        workManager.getWorkInfosForUniqueWorkFlow(libraryUniqueWorkName)
    }.collectAsState(initial = emptyList())
    val bulkDownloadActive = libraryWorkInfos.any {
        it.state == WorkInfo.State.RUNNING || it.state == WorkInfo.State.ENQUEUED || it.state == WorkInfo.State.BLOCKED
    }
    val queueTotal = libraryWorkInfos.size
    val queueFinished = libraryWorkInfos.count {
        it.state == WorkInfo.State.SUCCEEDED || it.state == WorkInfo.State.FAILED || it.state == WorkInfo.State.CANCELLED
    }
    val queueCurrent = libraryWorkInfos.firstOrNull { it.state == WorkInfo.State.RUNNING }
    val clipWorkInfos by remember(recitationCode) {
        workManager.getWorkInfosByTagFlow(QuranRecitationClipDownloadWorker.TAG)
    }.collectAsState(initial = emptyList())
    val clipFailures = clipWorkInfos.filter {
        it.state == WorkInfo.State.FAILED &&
            it.outputData.getString(QuranRecitationClipDownloadWorker.KEY_CODE) == recitationCode
    }
    val clipFallbacks = clipFailures.filter {
        it.outputData.getBoolean(QuranRecitationClipDownloadWorker.KEY_FALLBACK_SURAH, false)
    }
    val workInfos by remember(recitationCode) {
        workManager.getWorkInfosByTagFlow(QuranRecitationDownloadWorker.TAG)
    }.collectAsState(initial = emptyList())
    var downloaded by remember(recitationCode) { mutableStateOf<Set<Int>>(emptySet()) }
    var selectedForQueue by remember(recitationCode) { mutableStateOf<Set<Int>>(emptySet()) }
    var surahSearchQuery by remember(recitationCode) { mutableStateOf("") }
    val filteredSurahs = remember(availableSurahs, surahSearchQuery) {
        val query = surahSearchQuery.trim()
        if (query.isBlank()) availableSurahs else availableSurahs.filter { surah ->
            recitationSurahNames[surah - 1].contains(query, ignoreCase = true) || surah.toString().contains(query)
        }
    }
    var storageBytes by remember(recitationCode) { mutableStateOf(0L) }
    var clipSurah by remember(recitationCode) { mutableStateOf<Int?>(null) }
    var clipFirstAyah by remember(recitationCode) { mutableStateOf("1") }
    var clipLastAyah by remember(recitationCode) { mutableStateOf("1") }
    var clipError by remember(recitationCode) { mutableStateOf<String?>(null) }
    var storageReloadToken by remember { mutableStateOf(0) }
    val readTagPrefix = QuranRecitationDownloadWorker.TAG + "-" + recitationCode + "-"
    val activeForRead = bulkDownloadActive || workInfos.any { info ->
        (info.state == WorkInfo.State.RUNNING || info.state == WorkInfo.State.ENQUEUED || info.state == WorkInfo.State.BLOCKED) &&
            info.tags.any { it.startsWith(readTagPrefix) }
    }

    val terminalWorkSignature = workInfos
        .filter { it.state == WorkInfo.State.SUCCEEDED || it.state == WorkInfo.State.FAILED || it.state == WorkInfo.State.CANCELLED }
        .joinToString("|") { "${it.id}:${it.state}" }

    LaunchedEffect(recitationCode, activeForRead, storageReloadToken, terminalWorkSignature) {
        if (!activeForRead) {
            val snapshot = withContext(Dispatchers.IO) {
                store.downloadedSurahs(recitationCode) to store.totalBytes(recitationCode)
            }
            downloaded = snapshot.first
            storageBytes = snapshot.second
        }
    }
    LaunchedEffect(recitationCode, catalogReloadToken) {
        catalogLoading = true
        catalogError = null
        runCatching {
            withContext(Dispatchers.IO) {
                QuranRecitationCatalog.availableSurahs(context, recitationCode)
            }
        }.onSuccess { surahs ->
            availableSurahs = surahs.ifEmpty { publishedSurahs.distinct().sorted() }
        }.onFailure { error ->
            if (availableSurahs.isEmpty()) {
                catalogError = error.message ?: "تعذر تحميل قائمة السور المتاحة."
            } else {
                catalogError = null
            }
        }
        catalogLoading = false
    }


    val activeBySurah = workInfos
        .filter { it.state == WorkInfo.State.RUNNING || it.state == WorkInfo.State.ENQUEUED || it.state == WorkInfo.State.BLOCKED }
        .mapNotNull { info ->
            val surah = info.tags.firstNotNullOfOrNull { tag ->
                if (tag.startsWith(readTagPrefix)) tag.removePrefix(readTagPrefix).toIntOrNull() else null
            }
            surah?.let { it to info }
        }.toMap()

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth().fillMaxSize(.94f).padding(12.dp),
            color = surface,
            shape = RoundedCornerShape(24.dp),
            tonalElevation = 0.dp
        ) {
            Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("مكتبة التلاوات دون إنترنت", color = text, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                        Text("$reciterName • $recitationName", color = muted, fontSize = 11.sp)
                    }
                    TextButton(onClick = onDismiss) { Text("إغلاق") }
                }
                Card(colors = CardDefaults.cardColors(containerColor = accent.copy(alpha = .08f))) {
                    Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            val completedCount = downloaded.count { it in availableSurahs }
                            Text("$completedCount من $availableSurahCount سورة ذات توقيت موثق", color = text, fontWeight = FontWeight.SemiBold)
                            Text("المعلن في الفهرس: ${surahCount.coerceIn(0, 114)} • المساحة المستخدمة: ${formatRecitationBytes(storageBytes)}", color = muted, fontSize = 10.sp)
                        }
                        val completedCount = downloaded.count { it in availableSurahs }
                        Text(if (availableSurahCount > 0) "${(completedCount * 100) / availableSurahCount}٪" else "—", color = accent, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    }
                }
                Text("اختر السور للتنزيل. الإيقاف يحتفظ بالجزء المكتمل ويتيح الاستئناف، والتشغيل يستخدم الملف المحلي والتوقيت المحلي.", color = muted, fontSize = 11.sp)
                clipFailures.lastOrNull()?.let { failedClip ->
                    Text(failedClip.outputData.getString(QuranRecitationClipDownloadWorker.KEY_ERROR).orEmpty(), color = MaterialTheme.colorScheme.error, fontSize = 10.sp)
                }
                clipFallbacks.lastOrNull()?.let { failedClip ->
                    val fallbackSurah = failedClip.outputData.getInt(QuranRecitationClipDownloadWorker.KEY_SURAH, -1)
                    if (fallbackSurah in 1..114) {
                        OutlinedButton(onClick = {
                            val request = OneTimeWorkRequestBuilder<QuranRecitationDownloadWorker>()
                                .setConstraints(Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build())
                                .setInputData(workDataOf(
                                    QuranRecitationDownloadWorker.KEY_READ_CODE to recitationCode,
                                    QuranRecitationDownloadWorker.KEY_SURAH to fallbackSurah,
                                ))
                                .addTag(QuranRecitationDownloadWorker.TAG)
                                .addTag(QuranRecitationDownloadWorker.tagName(recitationCode, fallbackSurah))
                                .build()
                            workManager.enqueueUniqueWork(
                                QuranRecitationDownloadWorker.uniqueWorkName(recitationCode, fallbackSurah),
                                ExistingWorkPolicy.KEEP,
                                request
                            )
                        }, modifier = Modifier.fillMaxWidth()) {
                            Text("تنزيل السورة كاملة بدل المقطع — تأكيد")
                        }
                    }
                }
                if (queueTotal > 0) {
                    val currentSurah = queueCurrent?.tags?.firstNotNullOfOrNull { tag ->
                        if (tag.startsWith(readTagPrefix)) tag.removePrefix(readTagPrefix).toIntOrNull() else null
                    }
                    Text(
                        if (bulkDownloadActive) {
                            "تقدم القائمة: $queueFinished من $queueTotal • الآن: ${currentSurah?.let { recitationSurahNames[it - 1] } ?: "جارٍ التجهيز"}"
                        } else {
                            "آخر قائمة: $queueFinished من $queueTotal عنصرًا مكتملًا أو منتهيًا"
                        },
                        color = accent,
                        fontSize = 10.sp
                    )
                }
                if (catalogLoading) Text("جارٍ تحميل قائمة السور ذات التوقيت الموثق…", color = muted, fontSize = 11.sp)
                catalogError?.let { Text(it, color = MaterialTheme.colorScheme.error, fontSize = 11.sp) }
                OutlinedTextField(
                    value = surahSearchQuery,
                    onValueChange = { surahSearchQuery = it },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    label = { Text("ابحث باسم السورة أو رقمها") },
                    placeholder = { Text("مثال: البقرة أو 2") }
                )
                LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(filteredSurahs, key = { it }) { surah ->
                        val info = activeBySurah[surah]
                        val isDownloaded = surah in downloaded
                        val running = info?.state == WorkInfo.State.RUNNING
                        val waiting = info?.state == WorkInfo.State.ENQUEUED || info?.state == WorkInfo.State.BLOCKED
                        val progress = info?.progress?.getInt(QuranRecitationDownloadWorker.KEY_PROGRESS, -1) ?: -1
                        val warning = workInfos.firstOrNull {
                            QuranRecitationDownloadWorker.tagName(recitationCode, surah) in it.tags &&
                                it.state == WorkInfo.State.SUCCEEDED &&
                                it.outputData.getBoolean(QuranRecitationDownloadWorker.KEY_UNAVAILABLE, false)
                        }?.outputData?.getString(QuranRecitationDownloadWorker.KEY_ERROR)
                        val partial = store.partialBytes(recitationCode, surah)
                        Card(colors = CardDefaults.cardColors(containerColor = surface.copy(alpha = .9f))) {
                            Column(Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Checkbox(
                                        checked = surah in selectedForQueue,
                                        onCheckedChange = { checked ->
                                            selectedForQueue = if (checked) selectedForQueue + surah else selectedForQueue - surah
                                        }
                                    )
                                    Column(Modifier.weight(1f)) {
                                        Text("${surah.toString().padStart(3, '0')} • ${recitationSurahNames[surah - 1]}", color = text, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                                        Text(
                                            when {
                                                isDownloaded -> "متاحة دون إنترنت"
                                                running -> if (progress >= 0) "جارٍ التنزيل • $progress٪" else "جارٍ التنزيل"
                                                waiting -> "في قائمة التنزيل"
                                                warning != null -> "تعذر تنزيل هذه السورة: $warning"
                                                partial > 0 -> "تنزيل متوقف • ${formatRecitationBytes(partial)} — قابل للاستئناف"
                                                else -> "غير منزلة"
                                            },
                                            color = when {
                                                isDownloaded -> accent
                                                warning != null -> Color(0xFFCA7668)
                                                else -> muted
                                            },
                                            fontSize = 10.sp
                                        )
                                    }
                                    when {
                                        isDownloaded -> OutlinedButton(onClick = {
                                            workManager.cancelUniqueWork(QuranRecitationDownloadWorker.uniqueWorkName(recitationCode, surah))
                                            val ok = store.delete(recitationCode, surah)
                                            Toast.makeText(
                                                context,
                                                if (ok) "تم حذف التلاوة وملفات توقيتها." else "تعذر حذف بعض ملفات التلاوة؛ تحقق من المساحة وأعد المحاولة.",
                                                if (ok) Toast.LENGTH_SHORT else Toast.LENGTH_LONG
                                            ).show()
                                            storageReloadToken += 1
                                        }) {
                                            Icon(Icons.Default.Delete, contentDescription = null, modifier = Modifier.size(16.dp))
                                        }
                                        running || waiting -> OutlinedButton(
                                            enabled = !bulkDownloadActive,
                                            onClick = {
                                                workManager.cancelUniqueWork(QuranRecitationDownloadWorker.uniqueWorkName(recitationCode, surah))
                                                workManager.cancelAllWorkByTag(QuranRecitationDownloadWorker.tagName(recitationCode, surah))
                                            }
                                        ) {
                                            Icon(Icons.Default.Pause, contentDescription = "إيقاف مؤقت", modifier = Modifier.size(16.dp))
                                        }
                                        else -> Button(onClick = {
                                            val request = OneTimeWorkRequestBuilder<QuranRecitationDownloadWorker>()
                                                .setConstraints(Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build())
                                                .setInputData(workDataOf(
                                                    QuranRecitationDownloadWorker.KEY_READ_CODE to recitationCode,
                                                    QuranRecitationDownloadWorker.KEY_SURAH to surah,
                                                ))
                                                .addTag(QuranRecitationDownloadWorker.TAG)
                                                .addTag(QuranRecitationDownloadWorker.tagName(recitationCode, surah))
                                                .build()
                                            workManager.enqueueUniqueWork(
                                                QuranRecitationDownloadWorker.uniqueWorkName(recitationCode, surah),
                                                ExistingWorkPolicy.REPLACE,
                                                request
                                            )
                                        }) {
                                            Icon(if (partial > 0) Icons.Default.PlayArrow else Icons.Default.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Text(if (partial > 0) "استئناف" else "تنزيل")
                                        }
                                    }
                                }
                                OutlinedButton(
                                    onClick = {
                                        clipSurah = surah
                                        clipFirstAyah = "1"
                                        clipLastAyah = "1"
                                        clipError = null
                                    },
                                    modifier = Modifier.fillMaxWidth()
                                ) { Text("تنزيل آية أو نطاق آيات من السورة") }
                                if (running || waiting) {
                                    LinearProgressIndicator(
                                        progress = { if (progress >= 0) progress / 100f else 0f },
                                        modifier = Modifier.fillMaxWidth(),
                                        color = accent
                                    )
                                }
                            }
                        }
                    }
                }
                Text("التنزيل الكامل يعمل بالتتابع لتقليل ضغط الشبكة والذاكرة. استخدم «إيقاف الكل» لإيقاف السلسلة، أو أوقف سورة منفردة خارج التنزيل الكامل؛ الأجزاء المكتملة قابلة للاستئناف.", color = muted, fontSize = 10.sp)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = {
                            val chosen = QuranRecitationQueue.selectedInCatalogueOrder(availableSurahs, selectedForQueue, downloaded, activeBySurah.keys)
                            if (chosen.isEmpty()) {
                                Toast.makeText(context, "حدد سورة واحدة على الأقل غير منزلة.", Toast.LENGTH_SHORT).show()
                            } else if (bulkDownloadActive) {
                                Toast.makeText(context, "أوقف قائمة التنزيل الحالية أولًا.", Toast.LENGTH_SHORT).show()
                            } else {
                                val requests = chosen.map { surah ->
                                    OneTimeWorkRequestBuilder<QuranRecitationDownloadWorker>()
                                        .setConstraints(Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build())
                                        .setInputData(workDataOf(
                                            QuranRecitationDownloadWorker.KEY_READ_CODE to recitationCode,
                                            QuranRecitationDownloadWorker.KEY_SURAH to surah,
                                        ))
                                        .addTag(QuranRecitationDownloadWorker.TAG)
                                        .addTag(QuranRecitationDownloadWorker.tagName(recitationCode, surah))
                                        .build()
                                }
                                var continuation = workManager.beginUniqueWork(
                                    libraryUniqueWorkName,
                                    ExistingWorkPolicy.REPLACE,
                                    requests.first()
                                )
                                requests.drop(1).forEach { request -> continuation = continuation.then(request) }
                                continuation.enqueue()
                                selectedForQueue = emptySet()
                            }
                        },
                        enabled = !catalogLoading && catalogError == null && selectedForQueue.any { it in availableSurahs && it !in downloaded } && !bulkDownloadActive,
                        modifier = Modifier.weight(1f)
                    ) { Text("تنزيل المحدد بالتوالي") }
                    Button(
                        onClick = {
                            val remaining = availableSurahs.filter {
                                it !in downloaded && it !in activeBySurah
                            }
                            if (remaining.isEmpty()) {
                                Toast.makeText(context, "كل السور المتاحة مثبتة أو قيد التنزيل.", Toast.LENGTH_SHORT).show()
                            } else {
                                val requests = remaining.map { surah ->
                                    OneTimeWorkRequestBuilder<QuranRecitationDownloadWorker>()
                                        .setConstraints(Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build())
                                        .setInputData(workDataOf(
                                            QuranRecitationDownloadWorker.KEY_READ_CODE to recitationCode,
                                            QuranRecitationDownloadWorker.KEY_SURAH to surah,
                                        ))
                                        .addTag(QuranRecitationDownloadWorker.TAG)
                                        .addTag(QuranRecitationDownloadWorker.tagName(recitationCode, surah))
                                        .build()
                                }
                                var continuation = workManager.beginUniqueWork(
                                    libraryUniqueWorkName,
                                    ExistingWorkPolicy.KEEP,
                                    requests.first()
                                )
                                requests.drop(1).forEach { request -> continuation = continuation.then(request) }
                                continuation.enqueue()
                            }
                        },
                        enabled = !catalogLoading && catalogError == null && availableSurahs.isNotEmpty() &&
                            !bulkDownloadActive && downloaded.count { it in availableSurahs } < availableSurahCount,
                        modifier = Modifier.weight(1.2f)
                    ) { Text(if (bulkDownloadActive) "جارٍ تنزيل المكتبة" else "تنزيل كل السور المتاحة") }
                    OutlinedButton(
                        onClick = {
                            workManager.cancelUniqueWork(libraryUniqueWorkName)
                            activeBySurah.keys.forEach { surah ->
                                workManager.cancelUniqueWork(QuranRecitationDownloadWorker.uniqueWorkName(recitationCode, surah))
                                workManager.cancelAllWorkByTag(QuranRecitationDownloadWorker.tagName(recitationCode, surah))
                            }
                        },
                        enabled = bulkDownloadActive || activeBySurah.isNotEmpty(),
                        modifier = Modifier.weight(1f)
                    ) { Text("إيقاف الكل") }
                }
                OutlinedButton(onClick = { storageReloadToken += 1; catalogReloadToken += 1 }, modifier = Modifier.fillMaxWidth()) { Text("تحديث المكتبة") }
            }
        }
    }
    if (clipSurah != null) {
        AlertDialog(
            onDismissRequest = { clipSurah = null },
            title = { Text("تنزيل مقطع آيات") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("سيُطلب المقطع من المصدر الرسمي. لن يتم تنزيل السورة كاملة إلا إذا اخترت ذلك صراحةً.", fontSize = 12.sp)
                    OutlinedTextField(value = clipFirstAyah, onValueChange = { clipFirstAyah = it.filter(Char::isDigit).take(3) }, label = { Text("من الآية") }, singleLine = true)
                    OutlinedTextField(value = clipLastAyah, onValueChange = { clipLastAyah = it.filter(Char::isDigit).take(3) }, label = { Text("إلى الآية") }, singleLine = true)
                    clipError?.let { Text(it, color = MaterialTheme.colorScheme.error, fontSize = 11.sp) }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val first = clipFirstAyah.toIntOrNull()
                    val last = clipLastAyah.toIntOrNull()
                    val surah = clipSurah
                    if (surah == null || first == null || last == null || first <= 0 || last < first) {
                        clipError = "أدخل نطاق آيات صحيحًا."
                    } else {
                        val request = androidx.work.OneTimeWorkRequestBuilder<QuranRecitationClipDownloadWorker>()
                            .setConstraints(Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build())
                            .setInputData(workDataOf(
                                QuranRecitationClipDownloadWorker.KEY_CODE to recitationCode,
                                QuranRecitationClipDownloadWorker.KEY_SURAH to surah,
                                QuranRecitationClipDownloadWorker.KEY_FIRST_AYAH to first,
                                QuranRecitationClipDownloadWorker.KEY_LAST_AYAH to last
                            ))
                            .addTag(QuranRecitationClipDownloadWorker.TAG)
                            .addTag(QuranRecitationClipDownloadWorker.tagName(recitationCode, surah, first, last))
                            .build()
                        workManager.enqueueUniqueWork(
                            QuranRecitationClipDownloadWorker.uniqueWorkName(recitationCode, surah, first, last),
                            ExistingWorkPolicy.KEEP,
                            request
                        )
                        clipSurah = null
                    }
                }) { Text("بدء تنزيل المقطع") }
            },
            dismissButton = { TextButton(onClick = { clipSurah = null }) { Text("إلغاء") } }
        )
    }
}

private fun formatRecitationBytes(bytes: Long): String = when {
    bytes >= 1024L * 1024L -> String.format(Locale.US, "%.1f MB", bytes / (1024.0 * 1024.0))
    bytes >= 1024L -> String.format(Locale.US, "%.0f KB", bytes / 1024.0)
    else -> "$bytes B"
}
