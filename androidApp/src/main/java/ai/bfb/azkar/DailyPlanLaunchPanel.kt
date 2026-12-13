package ai.bfb.azkar

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Launch
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.semantics.Role

/**
 * First integrated entry-point surface for the four Daily Plan areas.
 * It intentionally delegates all mutations/navigation to the existing dashboard
 * and repositories; this component owns presentation only.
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
    val panelShape = RoundedCornerShape(26.dp)
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp, bottom = 14.dp)
            .border(1.dp, palette.accent.copy(alpha = 0.22f), panelShape),
        shape = panelShape,
        color = palette.surface,
        tonalElevation = 2.dp
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        "مسارك اليومي",
                        color = palette.text,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        dateLabel,
                        color = palette.muted,
                        fontSize = 11.sp
                    )
                }
                Text(
                    if (totalItems == 0) "ابدأ من هنا" else "$percent%",
                    color = palette.accent,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                val compact = maxWidth < 520.dp
                val setup: @Composable () -> Unit = {
                    PlanLaunchCard(
                        title = "إعداد الخطة",
                        subtitle = "أنشئ روتينك وحدد ما تريد إدراجه",
                        icon = { Icon(Icons.Default.Add, contentDescription = null, tint = palette.accent, modifier = Modifier.size(22.dp)) },
                        palette = palette,
                        onClick = onSetup
                    )
                }
                val view: @Composable () -> Unit = {
                    PlanLaunchCard(
                        title = "عرض الخطة",
                        subtitle = "ابدأ مهام التاريخ المحدد",
                        icon = { Icon(Icons.Default.Launch, contentDescription = null, tint = palette.accent, modifier = Modifier.size(22.dp)) },
                        palette = palette,
                        onClick = onView
                    )
                }
                val progress: @Composable () -> Unit = {
                    PlanLaunchCard(
                        title = "الإنجاز",
                        subtitle = if (totalItems == 0) "لا توجد مهام مسجلة بعد" else "$completedItems من $totalItems مهمة مكتملة",
                        icon = { Icon(Icons.Default.Star, contentDescription = null, tint = palette.accent, modifier = Modifier.size(22.dp)) },
                        palette = palette,
                        onClick = onProgress,
                        percent = percent
                    )
                }
                if (compact) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        setup()
                        view()
                        progress()
                    }
                } else {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Column(Modifier.weight(1f)) { setup() }
                        Column(Modifier.weight(1f)) { view() }
                        Column(Modifier.weight(1f)) { progress() }
                    }
                }
            }

            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .clickable(role = Role.Button, onClick = onCalendar),
                color = palette.background.copy(alpha = 0.72f),
                shape = RoundedCornerShape(18.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 13.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.DateRange, contentDescription = null, tint = palette.accent)
                    Column(modifier = Modifier.weight(1f).padding(horizontal = 10.dp)) {
                        Text("تقويم الخطة", color = palette.text, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                        Text("روتين متكرر ومهام مرتبطة بتواريخها", color = palette.muted, fontSize = 10.sp)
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
    icon: @Composable () -> Unit,
    palette: Palette,
    onClick: () -> Unit,
    percent: Int? = null
) {
    val shape = RoundedCornerShape(18.dp)
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 112.dp)
            .border(1.dp, palette.accent.copy(alpha = 0.16f), shape)
            .clip(shape)
            .clickable(role = Role.Button, onClick = onClick),
        color = palette.background.copy(alpha = 0.48f),
        shape = shape
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 13.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            icon()
            Text(title, color = palette.text, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            Text(subtitle, color = palette.muted, fontSize = 10.sp, lineHeight = 14.sp)
            if (percent != null) {
                LinearProgressIndicator(
                    progress = { (percent / 100f).coerceIn(0f, 1f) },
                    modifier = Modifier.fillMaxWidth().height(4.dp).clip(RoundedCornerShape(4.dp)),
                    color = palette.accent,
                    trackColor = palette.accent.copy(alpha = 0.12f)
                )
            }
        }
    }
}
