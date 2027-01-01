package ai.bfb.azkar.quran.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

data class QuranPlanCardState(
    val id: String,
    val title: String,
    val kindLabel: String,
    val targetLabel: String,
    val scheduleLabel: String,
    val progressPercent: Int,
    val completedLabel: String,
    val isPaused: Boolean
) {
    init { require(id.isNotBlank() && progressPercent in 0..100) }
}

data class QuranReviewCardState(
    val key: String,
    val referenceLabel: String,
    val masteryPercent: Int,
    val dueLabel: String
) {
    init { require(key.isNotBlank() && masteryPercent in 0..100) }
}

data class QuranTasmeeCardState(
    val id: String,
    val title: String,
    val dateLabel: String,
    val durationLabel: String,
    val mistakeCount: Int,
    val hasPrivateRecording: Boolean,
    val comparisonStatusLabel: String = "غير متاح"
) {
    init { require(id.isNotBlank() && mistakeCount >= 0) }
}

data class QuranContentCardState(
    val id: String,
    val title: String,
    val sourceEdition: String,
    val coverageLabel: String,
    val sizeLabel: String,
    val statusLabel: String,
    val progress: Float? = null,
    val canDownload: Boolean,
    val canRemove: Boolean
) {
    init { require(id.isNotBlank() && (progress == null || progress in 0f..1f)) }
}

data class QuranTopicCardState(
    val id: String,
    val title: String,
    val description: String,
    val ayahCount: Int,
    val sourceEdition: String,
    val tags: Set<String> = emptySet()
) {
    init { require(id.isNotBlank() && ayahCount >= 0) }
}

data class QuranRecitationCardState(
    val code: String,
    val reciter: String,
    val riwayah: String,
    val coverageLabel: String,
    val downloadedCount: Int,
    val totalAvailable: Int
) {
    init { require(code.isNotBlank() && downloadedCount >= 0 && totalAvailable >= 0) }
}

@Composable
fun QuranWirdCenterScreen(
    plans: List<QuranPlanCardState>,
    onCreate: () -> Unit,
    onOpenPlan: (String) -> Unit,
    onTogglePause: (String) -> Unit,
    onOpenCalendar: () -> Unit,
    modifier: Modifier = Modifier,
    createLabel: String = "إنشاء ورد",
    title: String = "مركز الأوراد والختمات",
    subtitle: String = "خطط مستقلة ومتوازية، وتقدم محسوب من القراءة الفعلية"
) {
    CenterScaffold(title, subtitle, modifier) {
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = onCreate) { Text(createLabel) }
                OutlinedButton(onClick = onOpenCalendar) { Text("التقويم") }
            }
        }
        items(plans, key = { it.id }) { plan ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(Modifier.padding(15.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(plan.title, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Text("${plan.kindLabel} • ${plan.targetLabel}", color = MaterialTheme.colorScheme.secondary, fontSize = 12.sp)
                    Text(plan.scheduleLabel, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp)
                    LinearProgressIndicator(progress = { plan.progressPercent / 100f }, modifier = Modifier.fillMaxWidth())
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("${plan.progressPercent}% • ${plan.completedLabel}", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 10.sp, modifier = Modifier.weight(1f))
                        OutlinedButton(onClick = { onTogglePause(plan.id) }) {
                            Text(if (plan.isPaused) "استئناف" else "إيقاف مؤقت")
                        }
                        Button(onClick = { onOpenPlan(plan.id) }) { Text("فتح") }
                    }
                }
            }
        }
        if (plans.isEmpty()) item { EmptyCenterState("لا توجد خطط بعد", "أنشئ وردًا أو ختمة لتبدأ المتابعة.") }
    }
}

@Composable
fun QuranHifzCenterScreen(
    dueReviews: List<QuranReviewCardState>,
    title: String = "الحفظ والمراجعة",
    subtitle: String = "حفظ جديد، تثبيت، ومراجعة مبنية على مواضع الضعف",
    plansButtonLabel: String = "خطط الحفظ",
    canStartRandomTest: Boolean = true,
    overallMasteryPercent: Int,
    onStartNewMemorization: () -> Unit,
    onStartReview: (String) -> Unit,
    onStartRandomTest: () -> Unit,
    modifier: Modifier = Modifier,
    onOpenPlans: (() -> Unit)? = null
) {
    CenterScaffold(title, subtitle, modifier) {
        item {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("متوسط الإتقان", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("$overallMasteryPercent٪", color = MaterialTheme.colorScheme.secondary, fontSize = 30.sp, fontWeight = FontWeight.Bold)
                    LinearProgressIndicator(progress = { overallMasteryPercent.coerceIn(0, 100) / 100f }, modifier = Modifier.fillMaxWidth())
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(onClick = onStartNewMemorization) { Text("حفظ جديد") }
                        OutlinedButton(onClick = onStartRandomTest, enabled = canStartRandomTest) { Text("اختبار عشوائي") }
                        if (onOpenPlans != null) OutlinedButton(onClick = onOpenPlans) { Text(plansButtonLabel) }
                    }
                }
            }
        }
        item { Text("المراجعات المستحقة", color = MaterialTheme.colorScheme.secondary, fontWeight = FontWeight.Bold) }
        items(dueReviews, key = { it.key }) { review ->
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Row(Modifier.fillMaxWidth().padding(13.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(review.referenceLabel, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.SemiBold)
                        Text("الإتقان ${review.masteryPercent}% • ${review.dueLabel}", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 10.sp)
                    }
                    Button(onClick = { onStartReview(review.key) }) { Text("راجع") }
                }
            }
        }
        if (dueReviews.isEmpty()) item { EmptyCenterState("لا توجد مراجعات مستحقة", "ستظهر هنا المواضع التي حان موعد تثبيتها.") }
    }
}

@Composable
fun QuranTasmeeCenterScreen(
    attempts: List<QuranTasmeeCardState>,
    onRecord: () -> Unit,
    onReplay: (String) -> Unit,
    onDelete: (String) -> Unit,
    modifier: Modifier = Modifier,
    onReview: ((String) -> Unit)? = null,
    recognitionPackageInstalled: Boolean = false,
    isRecognitionRunning: Boolean = false,
    statusMessage: String? = null,
    onOpenDownloads: (() -> Unit)? = null,
    onAnalyze: ((String) -> Unit)? = null
) {
    CenterScaffold("مركز التسميع", "تسجيل محلي خاص • تحليل صوتي على الجهاز بعد تثبيت حزمة المحرك", modifier) {
        item {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        if (recognitionPackageInstalled) "محرك التسميع مثبت وجاهز للتحليل المحلي بعد حفظ التسجيل."
                        else "التسجيل متاح، لكن التحليل الصوتي يحتاج تنزيل حزمة المحرك من مركز التنزيل.",
                        color = if (recognitionPackageInstalled) QuranVisualTokens.success else MaterialTheme.colorScheme.secondary,
                        fontSize = 12.sp
                    )
                    statusMessage?.let {
                        Text(it, color = if (it.startsWith("تعذر")) QuranVisualTokens.danger else QuranVisualTokens.warning, fontSize = 11.sp)
                    }
                    if (isRecognitionRunning) {
                        Text("جارٍ تحليل التسجيل محليًا ومطابقة الآيات…", color = QuranVisualTokens.success, fontSize = 12.sp)
                        LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(onClick = onRecord, enabled = !isRecognitionRunning) { Text("ابدأ التسميع") }
                        if (!recognitionPackageInstalled && onOpenDownloads != null) {
                            OutlinedButton(onClick = onOpenDownloads) { Text("تنزيل محرك التسميع") }
                        }
                    }
                }
            }
        }
        items(attempts, key = { it.id }) { attempt ->
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(attempt.title, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                    Text("${attempt.dateLabel} • ${attempt.durationLabel} • ${attempt.mistakeCount} أخطاء", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp)
                    Text("حالة المقارنة: ${attempt.comparisonStatusLabel}", color = MaterialTheme.colorScheme.secondary, fontSize = 10.sp)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (attempt.hasPrivateRecording) OutlinedButton(onClick = { onReplay(attempt.id) }) { Text("استماع") }
                        if (onReview != null) OutlinedButton(onClick = { onReview(attempt.id) }) { Text("مراجعة") }
                        if (recognitionPackageInstalled && attempt.hasPrivateRecording && onAnalyze != null) {
                            OutlinedButton(onClick = { onAnalyze(attempt.id) }, enabled = !isRecognitionRunning) {
                                Text(if (attempt.comparisonStatusLabel == "لم تُجرَ مقارنة") "تحليل التسجيل" else "إعادة التحليل")
                            }
                        }
                        OutlinedButton(onClick = { onDelete(attempt.id) }) { Text("حذف التسجيل") }
                    }
                }
            }
        }
        if (attempts.isEmpty()) item { EmptyCenterState("لا توجد جلسات تسميع", "التسجيل محلي وخاص، ولا يُرفع تلقائيًا.") }
    }
}

@Composable
fun QuranContentCenterScreen(
    title: String,
    packages: List<QuranContentCardState>,
    onDownload: (String) -> Unit,
    onRemove: (String) -> Unit,
    modifier: Modifier = Modifier,
    errorMessage: String? = null
) {
    CenterScaffold(title, "المصدر والإصدار والتغطية والحجم وحالة التثبيت", modifier) {
        errorMessage?.let { message -> item { Text(message, color = QuranVisualTokens.danger, fontSize = 11.sp) } }
        items(packages, key = { it.id }) { pack ->
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(pack.title, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                    Text(pack.sourceEdition, color = MaterialTheme.colorScheme.secondary, fontSize = 11.sp)
                    Text("${pack.coverageLabel} • ${pack.sizeLabel}", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 10.sp)
                    Text(pack.statusLabel, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp)
                    pack.progress?.let { LinearProgressIndicator(progress = { it }, modifier = Modifier.fillMaxWidth()) }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (pack.canDownload) Button(onClick = { onDownload(pack.id) }) { Text("تنزيل / تحديث") }
                        if (pack.canRemove) OutlinedButton(onClick = { onRemove(pack.id) }) { Text("إزالة") }
                    }
                }
            }
        }
        if (packages.isEmpty()) item { EmptyCenterState("لا توجد حزم معروضة", "لا تظهر حزمة للتنزيل قبل اكتمال مصدرها وترخيصها والتحقق منها.") }
    }
}

@Composable
fun QuranTopicsCenterScreen(
    topics: List<QuranTopicCardState>,
    onOpenTopic: (String) -> Unit,
    modifier: Modifier = Modifier,
    onCreateTopic: (() -> Unit)? = null
) {
    var searchQuery by remember { mutableStateOf("") }
    val visibleTopics = topics.filter { topic ->
        searchQuery.isBlank() ||
            topic.title.contains(searchQuery.trim(), ignoreCase = true) ||
            topic.description.contains(searchQuery.trim(), ignoreCase = true) ||
            topic.sourceEdition.contains(searchQuery.trim(), ignoreCase = true) ||
            topic.tags.any { it.contains(searchQuery.trim(), ignoreCase = true) }
    }
    CenterScaffold("موضوعات القرآن", "موضوعات موثقة مرتبطة بمواضع الآيات", modifier) {
        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                label = { Text("ابحث في الموضوعات") }
            )
        }
        if (onCreateTopic != null) item {
            Button(onClick = onCreateTopic) { Text("إضافة موضوع") }
        }
        items(visibleTopics, key = { it.id }) { topic ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                onClick = { onOpenTopic(topic.id) },
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Text(topic.title, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                    Text(topic.description, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp)
                    Text("${topic.ayahCount} موضع • ${topic.sourceEdition}", color = MaterialTheme.colorScheme.secondary, fontSize = 10.sp)
                }
            }
        }
        if (topics.isEmpty()) item { EmptyCenterState("الموضوعات غير متاحة بعد", "ستُعرض الموضوعات بعد تثبيت قاعدة بيانات موثقة.") }
        else if (visibleTopics.isEmpty()) item { EmptyCenterState("لا توجد نتائج", "جرّب كلمة بحث أخرى.") }
    }
}

@Composable
fun QuranRecitationCenterScreen(
    recitations: List<QuranRecitationCardState>,
    onOpenLibrary: (String) -> Unit,
    modifier: Modifier = Modifier,
    emptyTitle: String = "لا توجد تلاوات متاحة",
    emptyDescription: String = "تظهر التسجيلات بعد التحقق من المصدر وحقوق الاستخدام."
) {
    CenterScaffold("مكتبة القراء", "استماع التلاوات المتاحة • التنزيل دون اتصال متوقف حتى توثيق الحقوق", modifier) {
        items(recitations, key = { it.code }) { item ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                onClick = { onOpenLibrary(item.code) },
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Text(item.reciter, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                    Text(item.riwayah, color = MaterialTheme.colorScheme.secondary, fontSize = 11.sp)
                    Text(item.coverageLabel, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 10.sp)
                    Text("المحفوظ: ${item.downloadedCount} / ${item.totalAvailable}", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 10.sp)
                }
            }
        }
        if (recitations.isEmpty()) item { EmptyCenterState(emptyTitle, emptyDescription) }
    }
}

@Composable
private fun CenterScaffold(
    title: String,
    subtitle: String,
    modifier: Modifier,
    content: androidx.compose.foundation.lazy.LazyListScope.() -> Unit
) {
    Surface(modifier = modifier, color = MaterialTheme.colorScheme.background) {
        LazyColumn(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            content = {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(title, color = MaterialTheme.colorScheme.secondary, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                        Text(subtitle, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp)
                    }
                }
                content()
            }
        )
    }
}

@Composable
private fun EmptyCenterState(title: String, description: String) {
    Column(Modifier.fillMaxWidth().padding(vertical = 22.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(5.dp)) {
        Text(title, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.SemiBold)
        Text(description, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp)
    }
}
