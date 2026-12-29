package ai.bfb.azkar.quran.standalone

import ai.bfb.azkar.quran.ui.QuranReaderAppearance
import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Slider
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat

@Composable
fun QuranStandaloneSettingsScreen(
    store: QuranStandaloneReaderSettingsStore,
    onBack: () -> Unit
) {
    val context = LocalContext.current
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

    Surface(Modifier.fillMaxSize(), color = Color(0xFF101512)) {
        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            TextButton(onClick = onBack) { Text("رجوع", color = Color(0xFFC6A66A)) }
            Text("الإعدادات", color = Color(0xFFC6A66A), fontSize = 23.sp)
            Text("إعدادات العرض محفوظة في مساحة التطبيق المستقل ولا تغيّر إعدادات Azkar.", color = Color(0xFFB8B7AB), fontSize = 11.sp)

            Text("مساحة صفحة المصحف", color = Color(0xFFE7E0D1), fontSize = 14.sp)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                listOf("طبيعي", "توسيع", "تركيز").forEachIndexed { index, label ->
                    TextButton(onClick = { update(appearance.copy(presentationStage = index)) }) {
                        Text(label, color = if (appearance.presentationStage == index) Color(0xFFE0C78F) else Color(0xFFB8B7AB))
                    }
                }
            }
            SettingSwitch("إظهار ألوان التجويد", appearance.tajweedEnabled) {
                update(appearance.copy(tajweedEnabled = it))
            }
            SettingSwitch("إظهار الزخارف", appearance.ornamentsEnabled) {
                update(appearance.copy(ornamentsEnabled = it))
            }
            SettingSwitch("إطار اسم السورة", appearance.surahFramesEnabled) {
                update(appearance.copy(surahFramesEnabled = it))
            }
            SettingSwitch("تأثير ثلاثي الأبعاد لعنوان السورة", appearance.surahHeader3dEnabled) {
                update(appearance.copy(surahHeader3dEnabled = it))
            }
            SettingSwitch("علامات ثلاثية الأبعاد", appearance.marker3dEnabled) {
                update(appearance.copy(marker3dEnabled = it))
            }
            Text("عمق التأثير: ${"%.1f".format(appearance.marker3dDepth)}", color = Color(0xFFE7E0D1), fontSize = 12.sp)
            Slider(
                value = appearance.marker3dDepth,
                onValueChange = { update(appearance.copy(marker3dDepth = it)) },
                valueRange = 0.5f..1.8f,
                steps = 12
            )
            Text("لون خلفية الصفحة", color = Color(0xFFE7E0D1), fontSize = 14.sp)
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf(
                    "أبيض" to Color.White.value.toLong().toInt(),
                    "عاجي" to 0xFFF8F1E2.toInt(),
                    "داكن" to 0xFF101512.toInt()
                ).forEach { (label, argb) ->
                    TextButton(onClick = { update(appearance.copy(paperColorArgb = argb)) }) {
                        Text(label, color = Color(0xFFE0C78F), fontSize = 11.sp)
                    }
                }
            }

            Text("التنبيهات", color = Color(0xFFE7E0D1), fontSize = 14.sp)
            Text(
                if (notificationsAllowed) "إشعارات التطبيق مسموح بها." else "اسمح بالإشعارات حتى تصلك تذكيرات الأوراد والختمات.",
                color = Color(0xFFB8B7AB), fontSize = 11.sp
            )
            if (!notificationsAllowed && Build.VERSION.SDK_INT >= 33) {
                Button(onClick = { notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS) }) {
                    Text("تفعيل الإشعارات")
                }
            }
        }
    }
}

@Composable
private fun SettingSwitch(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = Color(0xFFE7E0D1), fontSize = 12.sp, modifier = Modifier.weight(1f).padding(end = 10.dp))
        Switch(checked = checked, onCheckedChange = onChange)
    }
}
