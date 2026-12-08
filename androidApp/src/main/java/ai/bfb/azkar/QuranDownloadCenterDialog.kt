package ai.bfb.azkar

import ai.bfb.azkar.domain.quran.QuranOfflinePackage
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties

@Composable
internal fun QuranDownloadCenterDialog(
    surface: Color,
    text: Color,
    accent: Color,
    muted: Color,
    installedPackage: QuranOfflinePackage?,
    onDismiss: () -> Unit,
    onImport: () -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth().fillMaxHeight(0.92f).padding(12.dp),
            shape = RoundedCornerShape(24.dp),
            color = surface,
            tonalElevation = 4.dp
        ) {
            Column(Modifier.fillMaxSize().padding(18.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Book, contentDescription = null, tint = accent)
                    Column(Modifier.weight(1f).padding(horizontal = 10.dp)) {
                        Text("مركز تنزيلات المصحف", color = text, fontWeight = FontWeight.Bold, fontSize = 19.sp)
                        Text("إدارة المحتوى القرآني والحزم المثبتة", color = muted, fontSize = 11.sp)
                    }
                    OutlinedButton(onClick = onDismiss) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "إغلاق المركز")
                        Text("رجوع")
                    }
                }
                Spacer(Modifier.height(14.dp))
                TabRow(selectedTabIndex = selectedTab) {
                    Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }, text = { Text("المتاح للتنزيل") })
                    Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }, text = { Text("المثبتة") })
                    Tab(selected = selectedTab == 2, onClick = { selectedTab = 2 }, text = { Text("استيراد ملف") })
                }
                Spacer(Modifier.height(14.dp))
                when (selectedTab) {
                    0 -> Column(
                        Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Card(colors = CardDefaults.cardColors(containerColor = accent.copy(alpha = 0.10f))) {
                            Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Download, contentDescription = null, tint = accent)
                                    Text("الكتالوج الموثّق لم يُنشر بعد", color = text, fontWeight = FontWeight.Bold, modifier = Modifier.padding(start = 8.dp))
                                }
                                Text(
                                    "لن تظهر أزرار تنزيل حتى يتوفر كتالوج HTTPS موقّع وملفات منشورة بروابط ثابتة. حزمة القرآن الأساسية يجري تجهيزها والتحقق منها، لكنها ليست متاحة بعد كرابط تنزيل دائم داخل التطبيق.",
                                    color = muted,
                                    fontSize = 12.sp,
                                    lineHeight = 19.sp
                                )
                            }
                        }
                        Text("الحزم المستهدفة", color = text, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        listOf(
                            "النص القرآني العثماني — حفص عن عاصم",
                            "صفحات مصحف المدينة الأصلية (604 صفحة)",
                            "التفسير — كل طبعة مستقلة",
                            "الترجمات — حسب اللغة والمترجم",
                            "التجويد ومعاني الكلمات",
                            "التلاوات الصوتية — حسب القارئ والسور"
                        ).forEach { label ->
                            Card(colors = CardDefaults.cardColors(containerColor = surface)) {
                                Text(label, color = text, modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp), fontSize = 12.sp)
                            }
                        }
                    }
                    1 -> Column(
                        Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        if (installedPackage == null) {
                            Icon(Icons.Default.Inventory2, contentDescription = null, tint = muted, modifier = Modifier.align(Alignment.CenterHorizontally))
                            Text("لا توجد حزمة قرآن مثبتة حاليًا.", color = text, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
                            Text("يمكنك استيراد ملف ZIP موثّق من تبويب استيراد ملف.", color = muted, textAlign = TextAlign.Center, fontSize = 12.sp)
                        } else {
                            val manifest = installedPackage.manifest
                            Card(colors = CardDefaults.cardColors(containerColor = accent.copy(alpha = 0.08f))) {
                                Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text(manifest.displayName, color = text, fontWeight = FontWeight.Bold, fontSize = 16.sp)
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
                            Text("هذه الحزمة هي مصدر النص المستخدم في القارئ. لن تُستبدل بحزمة اختيارية مثل التفسير أو الترجمة.", color = muted, fontSize = 11.sp, lineHeight = 18.sp)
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
                            "اختر ملف ZIP يحتوي manifest.json و ayahs.json و surahs.json وإشعار الترخيص. سيتحقق التطبيق من البنية والبصمات والتغطية قبل تفعيل الحزمة.",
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
}
