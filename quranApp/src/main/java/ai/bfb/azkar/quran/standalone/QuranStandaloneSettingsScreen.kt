package ai.bfb.azkar.quran.standalone

import ai.bfb.azkar.quran.ui.LocalQuranThemeController
import ai.bfb.azkar.quran.ui.QuranThemeFamily
import ai.bfb.azkar.quran.ui.QuranThemeMode
import ai.bfb.azkar.quran.ui.QuranThemePalette
import ai.bfb.azkar.quran.ui.QuranReaderAppearance
import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat

@Composable
fun QuranStandaloneSettingsScreen(
    store: QuranStandaloneReaderSettingsStore,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val themeController = LocalQuranThemeController.current
    var appearance by remember { mutableStateOf(store.load()) }
    var notificationsAllowed by remember {
        mutableStateOf(
            Build.VERSION.SDK_INT < 33 ||
                ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
        )
    }
    val notificationPermission = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted -> notificationsAllowed = granted }

    fun update(next: QuranReaderAppearance) {
        appearance = next
        store.save(next)
    }

    LaunchedEffect(Unit) {
        notificationsAllowed = Build.VERSION.SDK_INT < 33 ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
    }

    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 18.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Column(Modifier.weight(1f)) {
                    Text("إعدادات المصحف", color = MaterialTheme.colorScheme.primary, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                    Text("تحكم منظم في القراءة والصفحة والمحتوى والتنبيهات", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)
                }
                ai.bfb.azkar.quran.ui.QuranBackAction(onClick = onBack, tint = MaterialTheme.colorScheme.secondary)
            }

            SettingsSection("المظهر العام للتطبيق", "اختَر عائلة تصميم واحدة ووضع العرض؛ الاختيار يطبّق على الرئيسية والمراكز والحوار والقارئ والإعدادات.") {
                SettingsChoiceRow(
                    labels = QuranThemeMode.entries.map { it.title },
                    selected = themeController.selection.mode.ordinal,
                    onSelect = { themeController.select(themeController.selection.copy(mode = QuranThemeMode.entries[it])) }
                )
                QuranThemeFamily.entries.chunked(2).forEach { pair ->
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        pair.forEach { family ->
                            val preview = QuranThemePalette.forFamily(family, themeController.isDark)
                            Card(
                                modifier = Modifier.weight(1f).clickable {
                                    themeController.select(themeController.selection.copy(family = family))
                                },
                                shape = RoundedCornerShape(13.dp),
                                colors = CardDefaults.cardColors(containerColor = preview.surface),
                                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                            ) {
                                Column(Modifier.fillMaxWidth().padding(10.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Surface(
                                            modifier = Modifier.size(12.dp),
                                            shape = androidx.compose.foundation.shape.CircleShape,
                                            color = preview.primary
                                        ) {}
                                        Surface(
                                            modifier = Modifier.size(12.dp),
                                            shape = androidx.compose.foundation.shape.CircleShape,
                                            color = preview.accent
                                        ) {}
                                        if (themeController.selection.family == family) {
                                            ai.bfb.azkar.quran.ui.QuranVectorIcon(
                                                ai.bfb.azkar.quran.ui.QuranIcons.Check,
                                                tint = preview.accent,
                                                size = 14.dp
                                            )
                                        } else {
                                            androidx.compose.foundation.layout.Spacer(Modifier.size(14.dp))
                                        }
                                    }
                                    Text(family.title, color = preview.onSurface, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                                    Text("لوحة متكاملة فاتحة وداكنة", color = preview.onSurfaceVariant, fontSize = 9.sp)
                                }
                            }
                        }
                        if (pair.size == 1) androidx.compose.foundation.layout.Spacer(Modifier.weight(1f))
                    }
                }
            }

            SettingsSection("١. تجربة القراءة", "اختَر مساحة العرض المناسبة، ويمكن تغييرها أثناء القراءة.") {
                SettingsChoiceRow(
                    labels = listOf("طبيعي", "توسيع", "تركيز"),
                    selected = appearance.presentationStage,
                    onSelect = { update(appearance.copy(presentationStage = it)) }
                )
                SettingsChoiceRow(
                    labels = listOf("حجم أصلي", "أكبر", "أكبر ٢", "أكبر ٣"),
                    selected = appearance.zoomStep,
                    onSelect = { update(appearance.copy(zoomStep = it)) }
                )
            }

            SettingsSection("٢. مظهر صفحة المصحف", "تغيير لون الورق لا يغيّر النص أو بيانات الصفحة.") {
                SettingsChoiceRow(
                    labels = listOf("أبيض", "عاجي", "داكن"),
                    selected = when (appearance.paperColorArgb) {
                        0xFFF8F1E2.toInt() -> 1
                        0xFF101512.toInt() -> 2
                        else -> 0
                    },
                    onSelect = { index ->
                        val color = when (index) {
                            1 -> 0xFFF8F1E2.toInt()
                            2 -> 0xFF101512.toInt()
                            else -> -1
                        }
                        update(appearance.copy(paperColorArgb = color))
                    }
                )
                Text(
                    "لون ورق المصحف مستقل عن الثيم العام؛ اختيار «افتراضي» يجعله يتبع لوحة التطبيق.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 11.sp
                )
            }

            SettingsSection("٣. علامات المصحف والزخارف", "كل خيار مستقل ويمكن إيقافه دون التأثير في نص الآيات.") {
                SettingsSwitch("ألوان التجويد", appearance.tajweedEnabled) {
                    update(appearance.copy(tajweedEnabled = it))
                }
                SettingsSwitch("زخارف مصحف المدينة", appearance.ornamentsEnabled) {
                    update(appearance.copy(ornamentsEnabled = it))
                }
                SettingsSwitch("إطار اسم السورة", appearance.surahFramesEnabled) {
                    update(appearance.copy(surahFramesEnabled = it))
                }
            }

            SettingsSection("٤. التنبيهات والصلاحيات", "إذن الإشعارات اختياري، ولا يؤدي رفضه إلى تعطيل الخطط أو حفظ التقدم.") {
                Text(
                    if (notificationsAllowed) "الإشعارات مسموح بها على الجهاز."
                    else "الإشعارات غير مفعّلة. يمكنك السماح بها لتلقي تذكيرات الأوراد والختمات.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 12.sp
                )
                if (!notificationsAllowed && Build.VERSION.SDK_INT >= 33) {
                    OutlinedButton(onClick = { notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS) }) {
                        Text("السماح بالإشعارات")
                    }
                }
            }

            Text(
                "إعدادات هذا التطبيق محفوظة في مساحة المصحف المستقل، ولا تستبدل إعدادات تطبيق الأذكار.",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 10.sp,
                modifier = Modifier.padding(bottom = 16.dp)
            )
        }
    }
}

@Composable
private fun SettingsSection(
    title: String,
    description: String,
    content: @Composable () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            Modifier.fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(11.dp)
        ) {
            Text(title, color = MaterialTheme.colorScheme.primary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
            Text(description, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp)
            content()
        }
    }
}

@Composable
private fun SettingsChoiceRow(
    labels: List<String>,
    selected: Int,
    onSelect: (Int) -> Unit
) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
        labels.forEachIndexed { index, label ->
            if (selected == index) {
                androidx.compose.material3.Button(
                    onClick = { onSelect(index) },
                    modifier = Modifier.weight(1f),
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 4.dp, vertical = 7.dp)
                ) { Text(label, fontSize = 10.sp, maxLines = 1) }
            } else {
                OutlinedButton(
                    onClick = { onSelect(index) },
                    modifier = Modifier.weight(1f),
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 4.dp, vertical = 7.dp)
                ) { Text(label, fontSize = 10.sp, maxLines = 1) }
            }
        }
    }
}

@Composable
private fun SettingsSwitch(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = MaterialTheme.colorScheme.onSurface, fontSize = 12.sp, modifier = Modifier.weight(1f).padding(end = 10.dp))
        Switch(checked = checked, onCheckedChange = onChange)
    }
}
