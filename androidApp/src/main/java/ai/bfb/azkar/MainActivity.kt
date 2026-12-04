package ai.bfb.azkar

import ai.bfb.azkar.domain.CounterProgress

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.launch

private data class Dhikr(
    val id: String,
    val title: String,
    val text: String,
    val virtue: String,
    val source: String,
    val initialTarget: Int,
    val categoryId: String = "sample"
)

private val sampleAdhkar = listOf(
    Dhikr(
        "tasbeeh", "التسبيح", "سُبْحَانَ اللَّهِ وَبِحَمْدِهِ",
        "من الأذكار العظيمة التي ورد فضلها في السنة النبوية.",
        "صحيح البخاري وصحيح مسلم — يُراجع توثيق النص قبل اعتماد قاعدة المحتوى النهائية.", 100
    ),
    Dhikr(
        "istighfar", "الاستغفار", "أَسْتَغْفِرُ اللَّهَ وَأَتُوبُ إِلَيْهِ",
        "ذكر يتضمن طلب المغفرة والتوبة إلى الله.",
        "ورد في السنة النبوية؛ يُستكمل التخريج التفصيلي في قاعدة المحتوى.", 100
    ),
    Dhikr(
        "hawqala", "الحوقلة", "لَا حَوْلَ وَلَا قُوَّةَ إِلَّا بِاللَّهِ",
        "كنز من كنوز الجنة كما ورد في الحديث الصحيح.",
        "صحيح البخاري وصحيح مسلم.", 10
    )
)

private data class Palette(
    val name: String,
    val background: Color,
    val surface: Color,
    val accent: Color,
    val text: Color,
    val muted: Color
)

private val palettes = listOf(
    Palette("زمردي", Color(0xFF071E1A), Color(0xFF12332C), Color(0xFFD6B779), Color(0xFFF4F0E7), Color(0xFFB8C8BF)),
    Palette("ليلي", Color(0xFF101827), Color(0xFF202D42), Color(0xFF9CC7D8), Color(0xFFF3F5FA), Color(0xFFB8C3D2)),
    Palette("عاجي", Color(0xFFF3EFE5), Color(0xFFFFFCF5), Color(0xFF9A7843), Color(0xFF29291F), Color(0xFF777568)),
    Palette("بنفسجي", Color(0xFF21192B), Color(0xFF35283F), Color(0xFFD5B6E8), Color(0xFFF7F0FA), Color(0xFFC9B8D0))
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { AzkarApp() }
    }
}

@Composable
private fun AzkarApp() {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("azkar_preferences", Context.MODE_PRIVATE) }
    var paletteIndex by remember { mutableIntStateOf(prefs.getInt("palette", 0).coerceIn(palettes.indices)) }
    var fontScale by remember { mutableFloatStateOf(prefs.getFloat("font_scale", 1f).coerceIn(.85f, 1.6f)) }
    var showAppearance by remember { mutableStateOf(false) }
    var showSettings by remember { mutableStateOf(false) }
    var selectedTab by remember { mutableIntStateOf(0) }
    var globalTarget by remember { mutableIntStateOf(prefs.getInt("global_target", 33).coerceAtLeast(1)) }
    var categoryTargets by remember {
        mutableStateOf(
            sampleAdhkar.map { it.categoryId }.distinct().mapNotNull { categoryId ->
                if (prefs.contains("category_target_$categoryId")) {
                    categoryId to prefs.getInt("category_target_$categoryId", globalTarget).coerceAtLeast(1)
                } else null
            }.toMap()
        )
    }
    var customTargets by remember {
        mutableStateOf(sampleAdhkar.associate { it.id to prefs.getBoolean("custom_${it.id}", false) })
    }
    var targets by remember {
        mutableStateOf(sampleAdhkar.associate { item ->
            item.id to if (customTargets[item.id] == true) {
                prefs.getInt("target_${item.id}", item.initialTarget).coerceAtLeast(1)
            } else {
                (categoryTargets[item.categoryId] ?: globalTarget).coerceAtLeast(1)
            }
        })
    }
    var progress by remember {
        mutableStateOf(sampleAdhkar.associate { it.id to prefs.getInt("progress_${it.id}", 0).coerceAtLeast(0) })
    }
    val palette = palettes[paletteIndex]
    val scope = rememberCoroutineScope()

    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = palette.accent,
            background = palette.background,
            surface = palette.surface,
            onSurface = palette.text,
            onBackground = palette.text
        )
    ) {
        Box(
            Modifier.fillMaxSize().background(
                Brush.linearGradient(listOf(palette.background, palette.surface, palette.background))
            )
        ) {
            Column(Modifier.fillMaxSize().padding(horizontal = 18.dp)) {
                Spacer(Modifier.height(18.dp))
                Header(palette, onAppearance = { showAppearance = true }, onSettings = { showSettings = true })
                Spacer(Modifier.height(18.dp))
                GreetingPanel(palette, fontScale)
                Spacer(Modifier.height(18.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("أذكار اليوم", "المجموعات", "المفضلة").forEachIndexed { index, label ->
                        FilterChip(
                            selected = selectedTab == index,
                            onClick = { selectedTab = index },
                            label = { Text(label, fontSize = (12 * fontScale).sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = palette.accent.copy(alpha = .22f),
                                selectedLabelColor = palette.text,
                                labelColor = palette.muted
                            )
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    contentPadding = PaddingValues(bottom = 18.dp)
                ) {
                    items(sampleAdhkar, key = { it.id }) { dhikr ->
                        val target = targets[dhikr.id] ?: dhikr.initialTarget
                        val count = progress[dhikr.id] ?: 0
                        DhikrCard(
                            dhikr = dhikr,
                            target = target,
                            count = count,
                            fontScale = fontScale,
                            palette = palette,
                            onIncrement = {
                                val next = CounterProgress(count.coerceAtLeast(0), target.coerceAtLeast(1))
                                    .increment().completed
                                progress = progress + (dhikr.id to next)
                                prefs.edit().putInt("progress_${dhikr.id}", next).apply()
                            },
                            onDecrement = {
                                val next = CounterProgress(count.coerceAtLeast(0), target.coerceAtLeast(1))
                                    .decrement().completed
                                progress = progress + (dhikr.id to next)
                                prefs.edit().putInt("progress_${dhikr.id}", next).apply()
                            },
                            onSetTarget = { newTarget ->
                                val updated = CounterProgress(count.coerceAtLeast(0), target.coerceAtLeast(1))
                                    .changeTarget(newTarget.coerceAtLeast(1))
                                val safeTarget = updated.target
                                targets = targets + (dhikr.id to safeTarget)
                                // Preserve current completed count when target changes.
                                progress = progress + (dhikr.id to count)
                                customTargets = customTargets + (dhikr.id to true)
                                prefs.edit()
                                    .putInt("target_${dhikr.id}", safeTarget)
                                    .putInt("progress_${dhikr.id}", count)
                                    .putBoolean("custom_${dhikr.id}", true)
                                    .apply()
                            }
                        )
                    }
                }
                BottomBar(palette, onAppearance = { showAppearance = true }, onSettings = { showSettings = true })
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "الإصدار ${BuildConfig.APP_VERSION}  •  البناء ${BuildConfig.APP_BUILD_NUMBER}",
                    modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp),
                    color = palette.muted,
                    fontSize = 10.sp,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(8.dp))
            }
        }

        if (showAppearance) {
            AppearanceSheet(
                palette = palette,
                selected = paletteIndex,
                fontScale = fontScale,
                onPalette = {
                    paletteIndex = it
                    prefs.edit().putInt("palette", it).apply()
                },
                onFont = {
                    fontScale = it
                    prefs.edit().putFloat("font_scale", it).apply()
                },
                onDismiss = { showAppearance = false }
            )
        }

        if (showSettings) {
            SettingsDialog(
                palette = palette,
                fontScale = fontScale,
                targets = targets,
                customTargets = customTargets,
                globalTarget = globalTarget,
                categoryTargets = categoryTargets,
                onSetGlobal = { newValue ->
                    globalTarget = newValue
                    prefs.edit().putInt("global_target", newValue).apply()
                    sampleAdhkar.forEach { item ->
                        if (customTargets[item.id] != true && categoryTargets[item.categoryId] == null) {
                            targets = targets + (item.id to newValue)
                        }
                    }
                },
                onSetCategory = { categoryId, value ->
                    val updated = categoryTargets.toMutableMap()
                    if (value == null) {
                        updated.remove(categoryId)
                        prefs.edit().remove("category_target_$categoryId").apply()
                    } else {
                        updated[categoryId] = value
                        prefs.edit().putInt("category_target_$categoryId", value).apply()
                    }
                    categoryTargets = updated
                    sampleAdhkar.filter { it.categoryId == categoryId && customTargets[it.id] != true }.forEach { item ->
                        targets = targets + (item.id to (value ?: globalTarget))
                    }
                },
                onSetItem = { id, value ->
                    targets = targets + (id to value)
                    customTargets = customTargets + (id to true)
                    prefs.edit().putInt("target_${id}", value).putBoolean("custom_${id}", true).apply()
                },
                onResetItem = { id ->
                    val item = sampleAdhkar.first { it.id == id }
                    val inherited = categoryTargets[item.categoryId] ?: globalTarget
                    targets = targets + (id to inherited)
                    customTargets = customTargets + (id to false)
                    prefs.edit().remove("target_${id}").putBoolean("custom_${id}", false).apply()
                },
                onDismiss = { showSettings = false }
            )
        }
    }
}

@Composable
private fun Header(p: Palette, onAppearance: () -> Unit, onSettings: () -> Unit) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text("أذكار", color = p.text, fontSize = 27.sp, fontWeight = FontWeight.Bold)
            Text("رفيقك اليومي للطمأنينة", color = p.muted, fontSize = 12.sp)
        }
        IconButton(onClick = onAppearance) {
            Icon(Icons.Default.Palette, contentDescription = "المظهر", tint = p.accent)
        }
        IconButton(onClick = onSettings) {
            Icon(Icons.Default.Settings, contentDescription = "الإعدادات", tint = p.text)
        }
    }
}

@Composable
private fun GreetingPanel(p: Palette, scale: Float) {
    Column(
        Modifier.fillMaxWidth()
            .clip(RoundedCornerShape(26.dp))
            .background(Brush.linearGradient(listOf(p.surface.copy(alpha = .92f), p.surface.copy(alpha = .58f))))
            .border(1.dp, p.accent.copy(alpha = .28f), RoundedCornerShape(26.dp))
            .padding(20.dp)
    ) {
        Text("السَّلَامُ عَلَيْكُمْ", color = p.accent, fontSize = (13 * scale).sp, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(7.dp))
        Text("واجعل لسانك رطبًا بذكر الله", color = p.text, fontSize = (21 * scale).sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp))
        Text("ابدأ وردك بهدوء، وتابع تقدمك ذكرًا بعد ذكر.", color = p.muted, fontSize = (13 * scale).sp)
    }
}

@Composable
private fun DhikrCard(
    dhikr: Dhikr, target: Int, count: Int, fontScale: Float, palette: Palette,
    onIncrement: () -> Unit, onDecrement: () -> Unit, onSetTarget: (Int) -> Unit
) {
    var editTarget by remember(dhikr.id) { mutableStateOf(false) }
    var targetText by remember(target) { mutableStateOf(target.toString()) }
    val fraction = if (target > 0) (count.toFloat() / target).coerceIn(0f, 1f) else 0f

    Column(
        Modifier.fillMaxWidth().animateContentSize()
            .clip(RoundedCornerShape(24.dp))
            .background(palette.surface.copy(alpha = .78f))
            .border(1.dp, palette.accent.copy(alpha = .22f), RoundedCornerShape(24.dp))
            .padding(17.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(dhikr.title, color = palette.accent, fontSize = (13 * fontScale).sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
            Icon(Icons.Default.BookmarkBorder, contentDescription = "حفظ", tint = palette.muted)
            Icon(Icons.Default.MoreHoriz, contentDescription = "المزيد", tint = palette.muted)
        }
        Spacer(Modifier.height(13.dp))
        Text(
            dhikr.text, color = palette.text, fontSize = (23 * fontScale).sp,
            lineHeight = (39 * fontScale).sp, fontWeight = FontWeight.Medium, textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
        )
        Spacer(Modifier.height(13.dp))
        HorizontalDivider(color = palette.accent.copy(alpha = .18f))
        Spacer(Modifier.height(12.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("الفائدة والفضل", color = palette.accent, fontSize = (12 * fontScale).sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(4.dp))
                Text(dhikr.virtue, color = palette.text, fontSize = (12 * fontScale).sp, lineHeight = (20 * fontScale).sp)
                Spacer(Modifier.height(5.dp))
                Text("المصدر: ${dhikr.source}", color = palette.muted, fontSize = (10 * fontScale).sp, lineHeight = (16 * fontScale).sp)
            }
        }
        Spacer(Modifier.height(14.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("التكرار", color = palette.muted, fontSize = (12 * fontScale).sp, modifier = Modifier.weight(1f))
            IconButton(onClick = onDecrement, modifier = Modifier.size(34.dp)) {
                Icon(Icons.Default.RemoveCircleOutline, contentDescription = "إنقاص", tint = palette.accent)
            }
            Text("$count / $target", color = palette.text, fontSize = (17 * fontScale).sp, fontWeight = FontWeight.Bold)
            IconButton(onClick = onIncrement, modifier = Modifier.size(34.dp)) {
                Icon(Icons.Default.AddCircle, contentDescription = "زيادة", tint = palette.accent)
            }
            IconButton(onClick = { editTarget = true }, modifier = Modifier.size(34.dp)) {
                Icon(Icons.Default.Edit, contentDescription = "تعديل العدد", tint = palette.muted)
            }
        }
        LinearProgressIndicator(
            progress = { fraction },
            modifier = Modifier.fillMaxWidth().height(6.dp).clip(CircleShape),
            color = palette.accent,
            trackColor = palette.accent.copy(alpha = .16f)
        )
        Spacer(Modifier.height(10.dp))
        Button(
            onClick = onIncrement,
            modifier = Modifier.fillMaxWidth().height(46.dp),
            shape = RoundedCornerShape(15.dp),
            colors = ButtonDefaults.buttonColors(containerColor = palette.accent.copy(alpha = .18f), contentColor = palette.text)
        ) {
            Text(if (count >= target) "اكتمل الورد" else "اضغط للتسبيح", fontSize = (13 * fontScale).sp)
        }
    }

    if (editTarget) {
        AlertDialog(
            onDismissRequest = { editTarget = false },
            title = { Text("تعديل عدد التكرار") },
            text = {
                OutlinedTextField(
                    value = targetText, onValueChange = { targetText = it.filter(Char::isDigit).take(5) },
                    label = { Text("العدد المستهدف") }, singleLine = true
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    targetText.toIntOrNull()?.takeIf { it > 0 }?.let(onSetTarget)
                    editTarget = false
                }) { Text("حفظ") }
            },
            dismissButton = { TextButton(onClick = { editTarget = false }) { Text("إلغاء") } }
        )
    }
}

@Composable
private fun BottomBar(p: Palette, onAppearance: () -> Unit, onSettings: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp))
            .background(p.surface.copy(alpha = .85f))
            .border(1.dp, p.accent.copy(alpha = .2f), RoundedCornerShape(20.dp))
            .padding(vertical = 7.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        NavigationItem(Icons.Default.Home, "الرئيسية", p)
        NavigationItem(Icons.Default.Widgets, "الويدجت", p)
        NavigationItem(Icons.Default.Palette, "المظهر", p, onAppearance)
        NavigationItem(Icons.Default.Settings, "الإعدادات", p, onSettings)
    }
}

@Composable
private fun NavigationItem(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, p: Palette, onClick: () -> Unit = {}) {
    Column(Modifier.clickable(onClick = onClick).padding(horizontal = 8.dp, vertical = 3.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(icon, contentDescription = label, tint = p.accent, modifier = Modifier.size(21.dp))
        Text(label, color = p.muted, fontSize = 10.sp)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AppearanceSheet(
    palette: Palette, selected: Int, fontScale: Float,
    onPalette: (Int) -> Unit, onFont: (Float) -> Unit, onDismiss: () -> Unit
) {
    ModalBottomSheet(onDismissRequest = onDismiss, containerColor = palette.surface) {
        Column(Modifier.fillMaxWidth().padding(horizontal = 22.dp).padding(bottom = 30.dp)) {
            Text("استوديو المظهر", color = palette.text, fontSize = 22.sp, fontWeight = FontWeight.Bold)
            Text("غيّر الألوان وحجم الخط فورياً من أي شاشة.", color = palette.muted, fontSize = 13.sp)
            Spacer(Modifier.height(20.dp))
            Text("الثيمات", color = palette.text, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                palettes.forEachIndexed { index, item ->
                    Column(
                        Modifier.weight(1f).clip(RoundedCornerShape(15.dp))
                            .background(item.background).border(
                                if (selected == index) 2.dp else 1.dp,
                                if (selected == index) item.accent else item.accent.copy(alpha = .25f),
                                RoundedCornerShape(15.dp)
                            ).clickable { onPalette(index) }.padding(9.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(Modifier.size(25.dp).clip(CircleShape).background(item.accent))
                        Spacer(Modifier.height(5.dp))
                        Text(item.name, color = item.text, fontSize = 11.sp)
                    }
                }
            }
            Spacer(Modifier.height(22.dp))
            Text("حجم الخط", color = palette.text, fontWeight = FontWeight.Bold)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("أ", color = palette.text, fontSize = 14.sp)
                Slider(value = fontScale, onValueChange = onFont, valueRange = .85f..1.6f, modifier = Modifier.weight(1f))
                Text("أ", color = palette.text, fontSize = 24.sp, fontWeight = FontWeight.Bold)
            }
            Text("معاينة فورية لحجم النص", color = palette.muted, fontSize = (14 * fontScale).sp)
        }
    }
}

@Composable
private fun SettingsDialog(
    palette: Palette, fontScale: Float, targets: Map<String, Int>, customTargets: Map<String, Boolean>,
    globalTarget: Int, categoryTargets: Map<String, Int>,
    onSetGlobal: (Int) -> Unit,
    onSetCategory: (String, Int?) -> Unit,
    onSetItem: (String, Int) -> Unit,
    onResetItem: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var globalText by remember(globalTarget) { mutableStateOf(globalTarget.toString()) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("الإعدادات العامة", color = palette.text) },
        text = {
            Column {
                Text("العدد الافتراضي للأذكار التي لا تملك عدداً مخصصاً.", color = palette.muted, fontSize = 12.sp)
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(globalText, { globalText = it.filter(Char::isDigit).take(5) }, label = { Text("العدد الافتراضي") }, singleLine = true)
                Spacer(Modifier.height(16.dp))
                Text("تخصيص المجموعات", color = palette.text, fontWeight = FontWeight.Bold)
                sampleAdhkar.map { it.categoryId }.distinct().forEach { categoryId ->
                    var categoryText by remember(categoryId, categoryTargets[categoryId]) {
                        mutableStateOf((categoryTargets[categoryId] ?: globalTarget).toString())
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("أذكار تجريبية", color = palette.text, fontSize = 13.sp)
                            Text(if (categoryTargets[categoryId] == null) "تتبع العدد العام" else "عدد مخصص للمجموعة", color = palette.muted, fontSize = 10.sp)
                        }
                        OutlinedTextField(categoryText, { categoryText = it.filter(Char::isDigit).take(5) }, modifier = Modifier.width(86.dp), singleLine = true)
                        IconButton(onClick = { categoryText.toIntOrNull()?.takeIf { it > 0 }?.let { onSetCategory(categoryId, it) } }) {
                            Icon(Icons.Default.Check, contentDescription = "حفظ عدد المجموعة", tint = palette.accent)
                        }
                        IconButton(onClick = { onSetCategory(categoryId, null) }, enabled = categoryTargets[categoryId] != null) {
                            Icon(Icons.Default.Refresh, contentDescription = "إعادة للعدد العام", tint = palette.muted)
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
                Text("تخصيص كل ذكر", color = palette.text, fontWeight = FontWeight.Bold)
                sampleAdhkar.forEach { item ->
                    var value by remember(item.id, targets[item.id]) { mutableStateOf((targets[item.id] ?: item.initialTarget).toString()) }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(item.title, color = palette.text, fontSize = 13.sp)
                            Text(
                                when {
                                    customTargets[item.id] == true -> "عدد مخصص"
                                    categoryTargets[item.categoryId] != null -> "يتبع المجموعة"
                                    else -> "يتبع العدد العام"
                                },
                                color = palette.muted, fontSize = 10.sp
                            )
                        }
                        OutlinedTextField(value, { value = it.filter(Char::isDigit).take(5) }, modifier = Modifier.width(86.dp), singleLine = true)
                        IconButton(onClick = { value.toIntOrNull()?.takeIf { it > 0 }?.let { onSetItem(item.id, it) } }) {
                            Icon(Icons.Default.Check, contentDescription = "حفظ العدد", tint = palette.accent)
                        }
                        IconButton(onClick = { onResetItem(item.id) }, enabled = customTargets[item.id] == true) {
                            Icon(Icons.Default.Refresh, contentDescription = "إلغاء تخصيص الذكر", tint = palette.muted)
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                globalText.toIntOrNull()?.takeIf { it > 0 }?.let(onSetGlobal)
                onDismiss()
            }) { Text("تطبيق العدد العام") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("إغلاق") } },
        containerColor = palette.surface
    )
}
