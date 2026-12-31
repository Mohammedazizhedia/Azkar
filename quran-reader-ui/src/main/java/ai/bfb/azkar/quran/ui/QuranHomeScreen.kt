package ai.bfb.azkar.quran.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

enum class QuranCenter(
    val title: String,
    val subtitle: String,
    val symbol: String,
    val capabilities: List<String>
) {
    MUSHAF("المصحف", "قراءة وتدبر وتصفح القرآن", QuranIcons.Mushaf,
        listOf("مصحف المدينة 604 صفحة", "التنقل بالسورة والجزء والحزب والصفحة", "التفسير ومعاني الكلمات والتجويد", "العلامات والملاحظات والمشاركة")),
    WIRD("الأوراد", "خطط قراءة متعددة ومتوازية", QuranIcons.Wird,
        listOf("أهداف بالآيات والصفحات والأجزاء والأحزاب والسور", "تكرار يومي وأسبوعي وشهري وسنوي", "جلسات قراءة وإنجاز جزئي واستئناف", "تقويم وتعويض وتقارير وتنبيهات")),
    KHATMAH("الختمات", "إدارة أكثر من ختمة", QuranIcons.Khatmah,
        listOf("ختمات كاملة أو نطاقات مخصصة", "موعد بداية ونهاية ومعدل يومي", "إعادة توزيع المتبقي دون تغيير التاريخ السابق", "متابعة التقدم وسجل الجلسات")),
    HIFZ("الحفظ", "خطة الحفظ الجديد", QuranIcons.Hifz,
        listOf("تقسيم الحفظ إلى مقاطع", "إخفاء الآيات والكلمات تدريجيًا", "استدعاء واختبارات عشوائية", "قياس الإتقان لكل موضع")),
    MURAJAAH("المراجعة", "مراجعة ذكية حسب الإتقان", QuranIcons.Murajaah,
        listOf("جدولة المراجعة ومواعيد الاستحقاق", "أولوية للمواضع الضعيفة والمتأخرة", "تسجيل الأخطاء وتاريخ المحاولات", "جلسات مراجعة قابلة للاستئناف")),
    TASmee("التسميع", "تسجيل ومتابعة التسميع", QuranIcons.Tasmee,
        listOf("تسجيل صوتي محلي خاص", "ربط الأخطاء بمواضع الآيات", "مقارنة نصية مساعدة عند توافرها", "عدم ادعاء تقييم التجويد آليًا دون مصدر موثوق")),
    TAFSIR("التفسير وعلوم القرآن", "مكتبة معرفية متعددة المصادر", QuranIcons.Tafsir,
        listOf("اختيار طبعة التفسير ومقارنة التفاسير", "الترجمات ومعاني الكلمات والجذور", "أسباب النزول والإعراب والقراءات", "مصدر وطبعة وتغطية واضحة لكل مادة")),
    AUDIO("المكتبة الصوتية", "القراء والروايات والتلاوات", QuranIcons.Audio,
        listOf("استعراض القراء والروايات والسور المتاحة", "قوائم تشغيل وتكرار ومزامنة الآيات", "تنزيل السورة أو المقطع باختيار صريح", "تشغيل دون إنترنت بعد التحقق من الملف")),
    DOWNLOADS("مركز التنزيل", "إدارة المحتوى والحزم", QuranIcons.Downloads,
        listOf("المصحف والتفسير والترجمات والتجويد", "التنزيل والاستئناف والإيقاف والإلغاء", "التحقق من المصدر والترخيص والبصمة", "المساحة والتحديث والحذف والاستعادة")),
    TOPICS("موضوعات القرآن", "فهرسة الموضوعات والآيات", QuranIcons.Topics,
        listOf("تصفح الموضوعات وربطها بآياتها", "فتح الموضع مباشرة في المصحف", "مجموعات دراسة وملاحظات شخصية", "إظهار المصدر والطبعة والتغطية")),
    LIBRARY("مكتبتي", "علامات وملاحظات وسجل القراءة", QuranIcons.Library,
        listOf("العلامات وآخر موضع قراءة", "خواطر وملاحظات ومجموعات آيات", "استيراد وتصدير واستعادة البيانات", "تخزين مستقل وخصوصية محلية")),
    SETTINGS("الإعدادات", "المظهر والخط والتنبيهات", QuranIcons.Settings,
        listOf("المظهر الفاتح والداكن", "إعدادات الخط والصفحة", "التنبيهات ومواعيد التذكير", "الخصوصية والتخزين والتصدير")),
    REPORTS("الإحصائيات", "متابعة القراءة والحفظ والمراجعة", QuranIcons.Statistics,
        listOf("إحصائيات يومية وأسبوعية وشهرية وسنوية", "إنجاز الأوراد والختمات", "مستوى الحفظ والمواضع الضعيفة", "تقارير قابلة للتصدير"))
}

/** Single visual source for the standalone Quran experience. Keep surfaces flat and contrast readable. */
object QuranVisualTokens {
    val emerald = Color(0xFF144D3A)
    val emeraldDeep = Color(0xFF103B30)
    val emeraldSoft = Color(0xFF1B664D)
    val gold = Color(0xFFC2933B)
    val goldMuted = Color(0xFFD5B879)
    val paper = Color(0xFFF6F4EF)
    val surface = Color(0xFFFFFFFF)
    val ink = Color(0xFF202923)
    val muted = Color(0xFF6D756F)
    val darkBackground = Color(0xFF111714)
    val darkSurface = Color(0xFF1A241F)
    val darkElevated = Color(0xFF222E28)
    val darkText = Color(0xFFECE8DD)
}


@Composable
fun QuranAppTheme(content: @Composable () -> Unit) {
    val dark = isSystemInDarkTheme()
    MaterialTheme(
        colorScheme = if (dark) darkColorScheme(
            primary = QuranVisualTokens.goldMuted,
            onPrimary = QuranVisualTokens.darkBackground,
            secondary = QuranVisualTokens.goldMuted,
            background = QuranVisualTokens.darkBackground,
            surface = QuranVisualTokens.darkSurface,
            onSurface = QuranVisualTokens.darkText,
            onBackground = QuranVisualTokens.darkText,
            surfaceVariant = QuranVisualTokens.darkElevated,
            onSurfaceVariant = Color(0xFFB5BDB6)
        ) else lightColorScheme(
            primary = QuranVisualTokens.emerald,
            onPrimary = Color.White,
            secondary = QuranVisualTokens.gold,
            background = QuranVisualTokens.paper,
            surface = QuranVisualTokens.surface,
            onSurface = QuranVisualTokens.ink,
            onBackground = QuranVisualTokens.ink,
            surfaceVariant = Color(0xFFECE9E1),
            onSurfaceVariant = QuranVisualTokens.muted
        ),
        content = content
    )
}

@Composable
fun QuranHomeScreen(
    onOpenCenter: (QuranCenter) -> Unit,
    modifier: Modifier = Modifier
) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Surface(modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            Column(Modifier.fillMaxSize().padding(horizontal = 18.dp)) {
                Spacer(Modifier.height(24.dp))
                Text("القرآن الكريم", fontSize = 28.sp, fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary)
                Text("مصحف وموسوعة ومراكز متكاملة للقراءة والحفظ والدراسة",
                    fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(18.dp))
                Card(
                    modifier = Modifier.fillMaxWidth().clickable { onOpenCenter(QuranCenter.MUSHAF) },
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary)
                ) {
                    Row(Modifier.fillMaxWidth().padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("متابعة المصحف", color = Color.White, fontSize = 19.sp, fontWeight = FontWeight.Bold)
                            Text("افتح آخر موضع قراءة أو ابدأ التصفح", color = Color.White.copy(alpha = .82f), fontSize = 12.sp)
                        }
                        Text(QuranIcons.Mushaf, color = QuranVisualTokens.gold, fontSize = 42.sp)
                    }
                }
                Spacer(Modifier.height(18.dp))
                Text("مراكز التطبيق", fontSize = 17.sp, fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface)
                Spacer(Modifier.height(10.dp))
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 154.dp),
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(bottom = 22.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(QuranCenter.entries.toList(), key = { it.name }) { center ->
                        Card(
                            modifier = Modifier.fillMaxWidth().height(132.dp)
                                .clickable { onOpenCenter(center) },
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                        ) {
                            Column(Modifier.fillMaxSize().padding(13.dp), verticalArrangement = Arrangement.SpaceBetween) {
                                Text(center.symbol, color = MaterialTheme.colorScheme.secondary,
                                    fontSize = 19.sp, fontWeight = FontWeight.Bold)
                                Column {
                                    Text(center.title, color = MaterialTheme.colorScheme.onSurface,
                                        fontSize = 15.sp, fontWeight = FontWeight.Bold)
                                    Text(center.subtitle, color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        fontSize = 10.sp, maxLines = 2)
                                }
                            }
                        }
                    }
                }
                Spacer(Modifier.height(WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()))
            }
        }
    }
}

@Composable
fun QuranCenterOverviewScreen(
    center: QuranCenter,
    onBack: () -> Unit,
    statusSummary: String? = null,
    savedPlans: List<String> = emptyList(),
    onCreatePlan: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Surface(modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp)) {
                Text("‹  رجوع", modifier = Modifier.clickable(onClick = onBack).padding(vertical = 8.dp),
                    color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(12.dp))
                Text(center.title, fontSize = 26.sp, fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary)
                Text(center.subtitle, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                statusSummary?.takeIf { it.isNotBlank() }?.let {
                    Text(it, fontSize = 12.sp, color = MaterialTheme.colorScheme.secondary, modifier = Modifier.padding(top = 8.dp))
                }
                Spacer(Modifier.height(18.dp))
                onCreatePlan?.let { create ->
                    Button(onClick = create, modifier = Modifier.fillMaxWidth()) { Text("إنشاء خطة جديدة") }
                }
                if (savedPlans.isNotEmpty()) {
                    Text("الخطط المحفوظة", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    savedPlans.forEach { planTitle ->
                        Card(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(planTitle, modifier = Modifier.fillMaxWidth().padding(12.dp),
                                color = MaterialTheme.colorScheme.onSurface, fontSize = 13.sp)
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
                Text("نطاق المركز", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Spacer(Modifier.height(8.dp))
                center.capabilities.forEachIndexed { index, capability ->
                    Card(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text("${index + 1}", color = MaterialTheme.colorScheme.secondary,
                                fontWeight = FontWeight.Bold)
                            Text(capability, modifier = Modifier.weight(1f).padding(start = 12.dp),
                                color = MaterialTheme.colorScheme.onSurface, fontSize = 13.sp)
                        }
                    }
                }
                Spacer(Modifier.height(16.dp))
                Text("تُفعّل إجراءات المركز وربط التخزين ضمن دفعات التنفيذ؛ لا تُعرض بيانات تجريبية على أنها بيانات مستخدم.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp)
            }
        }
    }
}
