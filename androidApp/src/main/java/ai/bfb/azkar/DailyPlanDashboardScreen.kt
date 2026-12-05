package ai.bfb.azkar

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import java.util.UUID
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext

private enum class DailyTaskKind(val label: String) {
    MORNING("أذكار الصباح"), EVENING("أذكار المساء"), COLLECTION("مجموعة أذكار"),
    FREE_DHIKR("ذكر حر"), QURAN_SURAH("سورة"), QURAN_JUZ("جزء"), QURAN_HIZB("حزب"), QURAN_PAGES("نطاق صفحات")
}

private data class DailyPlanTask(
    val id: String,
    val kind: DailyTaskKind,
    val title: String,
    val detail: String,
    val target: Int,
    val completed: Boolean
)

private class DailyPlanStore(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences("azkar_daily_plans_v1", Context.MODE_PRIVATE)
    fun load(date: LocalDate): List<DailyPlanTask> {
        val raw = prefs.getString(date.toString(), null) ?: return emptyList()
        return runCatching {
            val a = JSONArray(raw)
            (0 until a.length()).map { i ->
                val o = a.getJSONObject(i)
                DailyPlanTask(o.getString("id"), DailyTaskKind.valueOf(o.getString("kind")),
                    o.getString("title"), o.optString("detail"), o.optInt("target", 1), o.optBoolean("completed"))
            }
        }.getOrDefault(emptyList())
    }
    fun save(date: LocalDate, tasks: List<DailyPlanTask>) {
        val a = JSONArray()
        tasks.forEach { t -> a.put(JSONObject().put("id", t.id).put("kind", t.kind.name)
            .put("title", t.title).put("detail", t.detail).put("target", t.target).put("completed", t.completed)) }
        check(prefs.edit().putString(date.toString(), a.toString()).commit()) { "تعذر حفظ خطة اليوم" }
    }
}

@Composable
internal fun DailyPlanDashboardScreen(
    palette: Palette,
    adhkarOptions: List<Dhikr>,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val store = remember(context) { DailyPlanStore(context) }
    val today = remember { LocalDate.now() }
    var selectedDate by remember { mutableStateOf(today) }
    var tasks by remember(selectedDate) { mutableStateOf(store.load(selectedDate)) }
    var showAdd by remember { mutableStateOf(false) }
    var notice by remember { mutableStateOf<String?>(null) }
    BackHandler(onBack = onBack)
    fun save(next: List<DailyPlanTask>) {
        runCatching { store.save(selectedDate, next) }
            .onSuccess { tasks = next; notice = "تم حفظ الخطة" }
            .onFailure { notice = it.message ?: "تعذر حفظ الخطة" }
    }
    val done = tasks.count { it.completed }
    val percent = if (tasks.isEmpty()) 0 else done * 100 / tasks.size
    val dateLabel = selectedDate.format(DateTimeFormatter.ofPattern("EEEE d MMMM", Locale("ar", "EG")))
    val weeklyPlans = remember(selectedDate) {
        (6 downTo 0).map { offset ->
            val date = selectedDate.minusDays(offset.toLong())
            val dayTasks = store.load(date)
            val ratio = if (dayTasks.isEmpty()) 0f else dayTasks.count { it.completed }.toFloat() / dayTasks.size
            Triple(date, dayTasks.size, ratio)
        }
    }
    Column(Modifier.fillMaxSize().background(palette.background).padding(horizontal = 14.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, contentDescription = "رجوع", tint = palette.text) }
            Column(Modifier.weight(1f)) {
                Text("لوحة الإنجاز والخطة اليومية", color = palette.text, fontSize = 19.sp, fontWeight = FontWeight.Bold)
                Text(dateLabel, color = palette.muted, fontSize = 11.sp)
            }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(selected = selectedDate == today, onClick = { selectedDate = today }, label = { Text("اليوم") })
            FilterChip(selected = selectedDate == today.plusDays(1), onClick = { selectedDate = today.plusDays(1) }, label = { Text("خطة الغد") })
            Spacer(Modifier.weight(1f))
            TextButton(onClick = {
                if (selectedDate == today.plusDays(1)) {
                    val copied = store.load(today).map { it.copy(id = UUID.randomUUID().toString(), completed = false) }
                    save(copied)
                } else notice = "اختر خطة الغد أولاً لنسخ خطة اليوم إليها"
            }) { Icon(Icons.Default.ContentCopy, contentDescription = null); Text("نسخ اليوم") }
        }
        AzkarGlassSurface(modifier = Modifier.fillMaxWidth(), tint = palette.surface.copy(alpha = 1f), accent = palette.accent, opacity = palette.surface.alpha, glow = palette.glassGlow, cornerRadius = (20.dp)) {
            Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("إنجاز الخطة", color = palette.muted, fontSize = 12.sp)
                        Text("$done من ${tasks.size} مهام", color = palette.text, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                    }
                    Text("$percent%", color = palette.accent, fontSize = 27.sp, fontWeight = FontWeight.Bold)
                }
                LinearProgressIndicator(progress = { percent / 100f }, modifier = Modifier.fillMaxWidth().height(9.dp).clip(CircleShape),
                    color = palette.accent, trackColor = palette.accent.copy(alpha = .15f))
                Text(if (tasks.isEmpty()) "ابدأ بإضافة وردك ومهامك لهذا اليوم." else "المتبقي: ${tasks.size - done} مهام", color = palette.muted, fontSize = 11.sp)
            }
        }
        Spacer(Modifier.height(10.dp))
        AzkarGlassSurface(modifier = Modifier.fillMaxWidth(), tint = palette.surface.copy(alpha = 1f), accent = palette.accent, opacity = palette.surface.alpha, glow = palette.glassGlow, cornerRadius = (16.dp)) {
            Column(Modifier.fillMaxWidth().padding(12.dp)) {
                Text("مخطط إنجاز آخر 7 أيام", color = palette.text, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                Spacer(Modifier.height(8.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.Bottom) {
                    weeklyPlans.forEach { (date, count, ratio) ->
                        Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(if (count == 0) "—" else "${(ratio * 100).toInt()}%", color = palette.muted, fontSize = 8.sp)
                            LinearProgressIndicator(progress = { ratio }, modifier = Modifier.fillMaxWidth().height(7.dp).clip(CircleShape),
                                color = palette.accent, trackColor = palette.accent.copy(alpha = .12f))
                            Text(date.dayOfWeek.getDisplayName(java.time.format.TextStyle.SHORT, Locale("ar", "EG")), color = palette.muted, fontSize = 8.sp)
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("مهام الخطة", color = palette.text, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
            FilledTonalButton(onClick = { showAdd = true }) { Icon(Icons.Default.Add, contentDescription = null); Text("إضافة مهمة") }
        }
        notice?.let { Text(it, color = palette.muted, fontSize = 10.sp) }
        if (tasks.isEmpty()) {
            Text("لا توجد مهام مخططة بعد. أضف أذكار الصباح والمساء أو ورد القرآن أو ذكرًا حرًا.", color = palette.muted, fontSize = 13.sp,
                modifier = Modifier.fillMaxWidth().padding(24.dp), textAlign = TextAlign.Center)
        } else {
            LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp), contentPadding = PaddingValues(bottom = 14.dp)) {
                items(tasks, key = { it.id }) { task ->
                    AzkarGlassSurface(modifier = Modifier.fillMaxWidth(), tint = palette.surface.copy(alpha = 1f), accent = palette.accent, opacity = palette.surface.alpha, glow = palette.glassGlow, cornerRadius = (16.dp)) {
                        Row(Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(checked = task.completed, onCheckedChange = { checked ->
                                save(tasks.map { if (it.id == task.id) it.copy(completed = checked) else it })
                            })
                            Column(Modifier.weight(1f)) {
                                Text(task.title, color = palette.text, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                                Text(task.kind.label + if (task.detail.isBlank()) "" else " • " + task.detail, color = palette.muted, fontSize = 10.sp)
                                Text("الهدف: ${task.target}", color = palette.muted, fontSize = 10.sp)
                            }
                            IconButton(onClick = { save(tasks.filterNot { it.id == task.id }) }) {
                                Icon(Icons.Default.DeleteOutline, contentDescription = "حذف المهمة", tint = palette.muted)
                            }
                        }
                    }
                }
            }
        }
        if (showAdd) AddDailyPlanTaskDialog(palette, adhkarOptions, onDismiss = { showAdd = false }, onAdd = { task ->
            save(tasks + task); showAdd = false
        })
    }
}

@Composable
private fun AddDailyPlanTaskDialog(
    palette: Palette,
    adhkarOptions: List<Dhikr>,
    onDismiss: () -> Unit,
    onAdd: (DailyPlanTask) -> Unit
) {
    var kind by remember { mutableStateOf(DailyTaskKind.MORNING) }
    var title by remember { mutableStateOf("") }
    var detail by remember { mutableStateOf("") }
    var target by remember { mutableStateOf("1") }
    var expanded by remember { mutableStateOf(false) }
    val categories = remember(adhkarOptions) { adhkarOptions.map { it.categoryId to it.categoryLabel }.distinctBy { it.first } }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("إضافة مهمة للخطة", color = palette.text) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Box {
                    OutlinedButton(onClick = { expanded = true }, modifier = Modifier.fillMaxWidth()) { Text(kind.label) }
                    DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                        DailyTaskKind.values().forEach { option ->
                            DropdownMenuItem(text = { Text(option.label) }, onClick = {
                                kind = option
                                title = when (option) {
                                    DailyTaskKind.MORNING -> "ورد أذكار الصباح"
                                    DailyTaskKind.EVENING -> "ورد أذكار المساء"
                                    DailyTaskKind.QURAN_PAGES -> "ورد صفحات من القرآن"
                                    else -> ""
                                }
                                expanded = false
                            })
                        }
                    }
                }
                if (kind == DailyTaskKind.COLLECTION && categories.isNotEmpty()) {
                    var categoryExpanded by remember { mutableStateOf(false) }
                    Box {
                        OutlinedButton(onClick = { categoryExpanded = true }, modifier = Modifier.fillMaxWidth()) { Text(if (detail.isBlank()) "اختر مجموعة أذكار" else detail) }
                        DropdownMenu(expanded = categoryExpanded, onDismissRequest = { categoryExpanded = false }) {
                            categories.forEach { (id, label) -> DropdownMenuItem(text = { Text(label) }, onClick = { title = label; detail = id; categoryExpanded = false }) }
                        }
                    }
                }
                OutlinedTextField(title, { title = it.take(100) }, label = { Text("اسم المهمة") }, singleLine = true)
                if (kind.name.startsWith("QURAN_")) OutlinedTextField(detail, { detail = it.take(100) }, label = { Text(when(kind) {
                    DailyTaskKind.QURAN_SURAH -> "اسم السورة"
                    DailyTaskKind.QURAN_JUZ -> "رقم الجزء"
                    DailyTaskKind.QURAN_HIZB -> "رقم الحزب"
                    else -> "من صفحة إلى صفحة"
                }) }, singleLine = true)
                OutlinedTextField(target, { target = it.filter(Char::isDigit).take(4) }, label = { Text("الهدف / عدد الوحدات") }, singleLine = true)
            }
        },
        confirmButton = { TextButton(onClick = {
            val safeTitle = title.trim()
            val safeTarget = target.toIntOrNull()?.coerceAtLeast(1) ?: 1
            if (safeTitle.isNotBlank()) onAdd(DailyPlanTask(UUID.randomUUID().toString(), kind, safeTitle, detail, safeTarget, false))
        }, enabled = title.isNotBlank()) { Text("إضافة") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("إلغاء") } },
        containerColor = palette.surface
    )
}
