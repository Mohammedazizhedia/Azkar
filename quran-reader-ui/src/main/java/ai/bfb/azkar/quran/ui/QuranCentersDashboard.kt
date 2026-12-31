package ai.bfb.azkar.quran.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch

enum class QuranCenterDestination {
    MUSHAF, WIRD, KHATMAH, HIFZ, MURAJAAH, TASMEE,
    TAFSIR, TRANSLATIONS, WORD_MEANINGS, TOPICS, RECITATIONS,
    DOWNLOADS, PERSONAL_LIBRARY, CALENDAR, STATISTICS, SETTINGS
}

private data class CenterItem(
    val destination: QuranCenterDestination,
    val title: String,
    val subtitle: String,
    val symbol: String
)

private val centerSections = listOf(
    "القراءة والدراسة" to listOf(
        CenterItem(QuranCenterDestination.MUSHAF, "المصحف", "قراءة وتصفح وتدبر", QuranIcons.Mushaf),
        CenterItem(QuranCenterDestination.TAFSIR, "التفسير", "تفاسير مثبتة مع المصدر والطبعة", QuranIcons.Tafsir),
        CenterItem(QuranCenterDestination.TRANSLATIONS, "الترجمات", "حزم مرخصة تُعرض بعد التثبيت", QuranIcons.Translations),
        CenterItem(QuranCenterDestination.WORD_MEANINGS, "معاني الكلمات", "المفردات والجذور", QuranIcons.WordMeanings),
        CenterItem(QuranCenterDestination.TOPICS, "موضوعات القرآن", "فهرسة موضوعية للآيات", QuranIcons.Topics)
    ),
    "الأوراد والختمات" to listOf(
        CenterItem(QuranCenterDestination.WIRD, "مركز الأوراد", "خطط متعددة ومواعيد وإنجاز", QuranIcons.Wird),
        CenterItem(QuranCenterDestination.KHATMAH, "إدارة الختمات", "ختمات متوازية وتوزيع تلقائي", QuranIcons.Khatmah)
    ),
    "الحفظ والتسميع" to listOf(
        CenterItem(QuranCenterDestination.HIFZ, "الحفظ الجديد", "إخفاء وكشف واختبارات", QuranIcons.Hifz),
        CenterItem(QuranCenterDestination.MURAJAAH, "المراجعة", "جدولة ذكية لمواضع الضعف", QuranIcons.Review),
        CenterItem(QuranCenterDestination.TASMEE, "التسميع", "تسجيل محلي ومراجعة يدوية", QuranIcons.Tasmee)
    ),
    "الصوت والمكتبة" to listOf(
        CenterItem(QuranCenterDestination.RECITATIONS, "مكتبة القراء", "التلاوات المتاحة • التنزيل حسب الحقوق", QuranIcons.Recitations),
        CenterItem(QuranCenterDestination.DOWNLOADS, "مركز التنزيل", "الحزم والتحديثات والمساحة", QuranIcons.Downloads),
        CenterItem(QuranCenterDestination.PERSONAL_LIBRARY, "مكتبتي", "العلامات والملاحظات والمحفوظات", QuranIcons.Library)
    ),
    "المتابعة والإدارة" to listOf(
        CenterItem(QuranCenterDestination.CALENDAR, "التقويم", "المواعيد والأهداف اليومية لكل الخطط", QuranIcons.Calendar),
        CenterItem(QuranCenterDestination.STATISTICS, "الإحصائيات", "الإنجاز والتقارير وسجل القراءة", QuranIcons.Statistics),
        CenterItem(QuranCenterDestination.SETTINGS, "الإعدادات", "المظهر والخط والتنبيهات", QuranIcons.Settings)
    )
)

/** Host-neutral entry point. Navigation, repositories and calendar/time are supplied by the host. */
@Composable
fun QuranCentersDashboard(
    onOpenCenter: (QuranCenterDestination) -> Unit,
    modifier: Modifier = Modifier,
    title: String = "الموسوعة القرآنية",
    subtitle: String = "المصحف • الأوراد • الحفظ • الدراسة",
    statusSummary: String? = null
) {
    var centerQuery by remember { mutableStateOf("") }
    val visibleSections = centerSections.mapNotNull { section ->
        val matches = section.second.filter { item ->
            centerQuery.isBlank() ||
                section.first.contains(centerQuery.trim(), ignoreCase = true) ||
                item.title.contains(centerQuery.trim(), ignoreCase = true) ||
                item.subtitle.contains(centerQuery.trim(), ignoreCase = true)
        }
        if (matches.isEmpty()) null else section.first to matches
    }
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    Surface(modifier = modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        BoxWithConstraints(Modifier.fillMaxSize()) {
            // One-column cards on phones prevent titles/subtitles from being clipped;
            // wider layouts progressively use two and three columns.
            val columns = when {
                maxWidth < 520.dp -> 1
                maxWidth >= 1000.dp -> 3
                else -> 2
            }
            val cardAspectRatio = when (columns) {
                1 -> 2.65f
                3 -> 1.75f
                else -> 1.55f
            }
            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize().padding(horizontal = 18.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
            item {
                Column(Modifier.fillMaxWidth().padding(top = 24.dp, bottom = 4.dp)) {
                    Text(title, color = MaterialTheme.colorScheme.secondary, fontSize = 25.sp, fontWeight = FontWeight.Bold)
                    Text(subtitle, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)
                    statusSummary?.takeIf { it.isNotBlank() }?.let {
                        Text(it, color = MaterialTheme.colorScheme.secondary, fontSize = 10.sp, modifier = Modifier.padding(top = 5.dp))
                    }
                    Text(
                        "المراكز المعروضة • ${visibleSections.sumOf { it.second.size }} من ${centerSections.sumOf { it.second.size }}",
                        color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 10.sp, modifier = Modifier.padding(top = 8.dp)
                    )
                    OutlinedTextField(
                        value = centerQuery,
                        onValueChange = { centerQuery = it },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        label = { Text("ابحث عن مركز أو وظيفة أو قسم") }
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        visibleSections.forEachIndexed { index, section ->
                            TextButton(onClick = {
                                scope.launch { listState.animateScrollToItem(index + 1) }
                            }) {
                                Text("${section.first} (${section.second.size})", color = MaterialTheme.colorScheme.secondary, fontSize = 10.sp)
                            }
                        }
                    }
                    Spacer(Modifier.size(14.dp))
                    Card(
                        modifier = Modifier.fillMaxWidth().clickable { onOpenCenter(QuranCenterDestination.MUSHAF) },
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Row(
                            Modifier.fillMaxWidth().padding(20.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            Box(
                                Modifier.size(64.dp).background(QuranVisualTokens.emeraldDeep, RoundedCornerShape(18.dp)),
                                contentAlignment = Alignment.Center
                            ) { QuranVectorIcon(QuranIcons.Mushaf, tint = MaterialTheme.colorScheme.secondary, size = 38.dp) }
                            Column(Modifier.weight(1f)) {
                                Text("متابعة القراءة", color = MaterialTheme.colorScheme.onSurface, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                                Text("افتح المصحف من آخر موضع وصلت إليه", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp)
                            }
                            QuranVectorIcon(QuranIcons.Next, tint = MaterialTheme.colorScheme.secondary, size = 24.dp)
                        }
                    }
                }
            }
            items(visibleSections, key = { it.first }) { section ->
                Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
                    Text(section.first, color = MaterialTheme.colorScheme.secondary, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                    val rows = section.second.chunked(columns)
                    rows.forEach { rowItems ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            rowItems.forEach { item ->
                                CenterCard(item, Modifier.weight(1f), cardAspectRatio) {
                                    onOpenCenter(item.destination)
                                }
                            }
                            repeat(columns - rowItems.size) { Spacer(Modifier.weight(1f)) }
                        }
                    }
                }
            }
            if (visibleSections.isEmpty()) {
                item { Text("لا توجد مراكز مطابقة لبحثك.", color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.fillMaxWidth().padding(24.dp), textAlign = TextAlign.Center) }
            }
            item {
                Text(
                    "المحتوى القرآني يُعرض وفق مصدره وإصداره وتغطيته، ولا تُستبدل طبعة أو رواية بأخرى دون اختيار.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 10.sp, lineHeight = 16.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp)
                )
            }
        }
        }
    }
}

@Composable
private fun CenterCard(
    item: CenterItem,
    modifier: Modifier = Modifier,
    aspectRatio: Float = 1.28f,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier.fillMaxWidth().aspectRatio(aspectRatio).clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            Modifier.fillMaxSize().padding(13.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            QuranVectorIcon(item.symbol, tint = MaterialTheme.colorScheme.secondary, size = 30.dp)
            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(item.title, color = MaterialTheme.colorScheme.onSurface, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                Text(item.subtitle, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 9.sp, lineHeight = 13.sp)
            }
        }
    }
}
