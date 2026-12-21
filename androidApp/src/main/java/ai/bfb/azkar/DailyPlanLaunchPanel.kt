package ai.bfb.azkar

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Insights
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.semantics.Role

/**
 * Daily Plan landing surface. Presentation only: all navigation, state and
 * progress continue to come from the existing dashboard/repositories.
 */
@Composable
internal fun DailyPlanLaunchPanel(
    dateLabel: String,
    percent: Int,
    completedItems: Int,
    totalItems: Int,
    palette: Palette,
    onSetup: () -> Unit,
    onView: () -> Unit,
    onProgress: () -> Unit,
    onCalendar: () -> Unit
) {
    val panelShape = RoundedCornerShape(AzkarVisualTokens.LARGE_CARD_RADIUS_DP.dp)
    val hasPlan = totalItems > 0
    val safePercent = percent.coerceIn(0, 100)
    val emeraldTheme = palette.name == "ملاذ الزمرد" || palette.name == "Emerald Sanctuary"
    val darkCanvas = palette.background.red < 0.25f
    val emeraldDarkHero = emeraldTheme && darkCanvas
    val heroSurface = if (emeraldDarkHero) Color(0xFF173C31) else palette.surface
    val heroText = if (emeraldDarkHero) Color(0xFFF5F2E9) else palette.text
    val heroMuted = if (emeraldDarkHero) Color(0xFFB9C8BE) else palette.muted
    val heroGold = if (emeraldDarkHero) Color(0xFFD7B878) else palette.accent

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp, bottom = 12.dp)
            .border(1.dp, palette.accent.copy(alpha = 0.24f), panelShape),
        shape = panelShape,
        color = heroSurface,
        tonalElevation = 0.dp
    ) {
        Column(
            modifier = Modifier.fillMaxWidth()
                .then(if (emeraldTheme) Modifier.emeraldSanctuaryBackground(heroSurface, heroGold) else Modifier.background(heroSurface))
                .padding(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        "الخطة اليومية",
                        color = heroText,
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(dateLabel, color = heroMuted, fontSize = 11.sp)
                }
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = Color(0xFF10251F).copy(alpha = if (darkCanvas) 0.92f else 0.08f)
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 13.dp, vertical = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(1.dp)
                    ) {
                        Text(
                            if (hasPlan) "$safePercent٪" else "ابدأ",
                            color = heroGold,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            if (hasPlan) "إنجاز اليوم" else "خطتك",
                            color = heroMuted,
                            fontSize = 9.sp
                        )
                    }
                }
            }

            if (hasPlan) {
                LinearProgressIndicator(
                    progress = { safePercent / 100f },
                    modifier = Modifier.fillMaxWidth().height(5.dp).clip(RoundedCornerShape(8.dp)),
                    color = heroGold,
                    trackColor = if (emeraldDarkHero) Color(0xFF30483D) else heroGold.copy(alpha = 0.12f)
                )
                Text(
                    "$completedItems من $totalItems مهمة مكتملة",
                    color = heroMuted,
                    fontSize = 10.sp,
                    textAlign = TextAlign.End,
                    modifier = Modifier.fillMaxWidth()
                )
            } else {
                Surface(
                    color = palette.background.copy(alpha = 0.72f),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(9.dp)
                    ) {
                        Icon(Icons.Default.Tune, contentDescription = null, tint = palette.accent, modifier = Modifier.size(19.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text("ابدأ ببناء خطتك", color = palette.text, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                            Text("اختر الأذكار والقرآن والصلاة. لن نعرض إنجازًا قبل تسجيل خطة فعلية.", color = palette.muted, fontSize = 10.sp)
                        }
                    }
                }
            }

            BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                // Keep each action card full-width on phones and compact tablet windows.
                // Two half-width cards forced Arabic subtitles into cramped stacked lines.
                val compact = maxWidth < 900.dp
                val cards = listOf(
                    Triple("إعداد الخطة", "أنشئ روتينًا أو أضف مهامًا مجدولة", Icons.Default.Tune),
                    Triple("عرض الخطة", "افتح مهام التاريخ المحدد وابدأ التنفيذ", Icons.Default.PlayArrow),
                    Triple("الإنجاز", "راجع التفاصيل والنتائج عبر الزمن", Icons.Default.Insights)
                )
                @Composable
                fun launchCard(index: Int) {
                    val item = cards[index]
                    PlanLaunchCard(
                        title = item.first,
                        subtitle = item.second,
                        icon = item.third,
                        palette = palette,
                        onClick = when (index) {
                            0 -> onSetup
                            1 -> onView
                            else -> onProgress
                        },
                        highlighted = index == 0 && !hasPlan,
                        percent = if (index == 2 && hasPlan) safePercent else null
                    )
                }
                if (compact) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        launchCard(0)
                        launchCard(1)
                        launchCard(2)
                    }
                } else {
                    Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                        repeat(3) { index ->
                            Column(Modifier.weight(1f)) { launchCard(index) }
                        }
                    }
                }
            }

            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .clickable(role = Role.Button, onClick = onCalendar)
                    .border(1.dp, palette.accent.copy(alpha = 0.16f), RoundedCornerShape(18.dp)),
                color = palette.background.copy(alpha = 0.62f),
                shape = RoundedCornerShape(18.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(shape = RoundedCornerShape(12.dp), color = palette.accent.copy(alpha = 0.12f)) {
                        Icon(
                            Icons.Default.CalendarMonth,
                            contentDescription = null,
                            tint = palette.accent,
                            modifier = Modifier.padding(9.dp).size(20.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f).padding(horizontal = 11.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text("تقويم الخطة", color = palette.text, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                        Text("استعرض الأيام والقواعد المتكررة والاستثناءات", color = palette.muted, fontSize = 10.sp)
                    }
                    Text("فتح", color = palette.accent, fontWeight = FontWeight.SemiBold, fontSize = 11.sp)
                }
            }
        }
    }
}

@Composable
private fun PlanLaunchCard(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    palette: Palette,
    onClick: () -> Unit,
    highlighted: Boolean = false,
    percent: Int? = null
) {
    val shape = RoundedCornerShape(18.dp)
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 104.dp)
            .border(
                1.dp,
                palette.accent.copy(alpha = if (highlighted) 0.42f else 0.16f),
                shape
            )
            .clip(shape)
            .clickable(role = Role.Button, onClick = onClick),
        color = if (highlighted) palette.accent.copy(alpha = 0.09f) else palette.background.copy(alpha = 0.46f),
        shape = shape,
        tonalElevation = if (highlighted) 1.dp else 0.dp
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(icon, contentDescription = null, tint = palette.accent, modifier = Modifier.size(21.dp))
            Text(title, color = palette.text, fontWeight = FontWeight.Bold, fontSize = 12.sp)
            Text(subtitle, color = palette.muted, fontSize = 9.sp, lineHeight = 13.sp)
            if (percent != null) {
                Spacer(Modifier.height(1.dp))
                LinearProgressIndicator(
                    progress = { (percent / 100f).coerceIn(0f, 1f) },
                    modifier = Modifier.fillMaxWidth().height(4.dp).clip(RoundedCornerShape(5.dp)),
                    color = palette.accent,
                    trackColor = palette.accent.copy(alpha = 0.12f)
                )
            }
        }
    }
}
