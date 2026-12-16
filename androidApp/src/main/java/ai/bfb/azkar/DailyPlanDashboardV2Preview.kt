package ai.bfb.azkar

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.weight
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ai.bfb.azkar.data.dailyplan.DailyPlanDashboardSource
import ai.bfb.azkar.data.dailyplan.DailyPlanDashboardV2Presentation
import ai.bfb.azkar.domain.dailyplan.PlanAxis
import ai.bfb.azkar.domain.dailyplan.PlanPlacement
import ai.bfb.azkar.domain.dailyplan.PlanRuleOrigin
import java.time.format.DateTimeFormatter
import java.util.Locale

/**
 * Explicitly gated, read-only V2 preview. It never writes V1 or V2 progress
 * and never converts projected items into legacy DailyPlanTask instances.
 */
@Composable
internal fun DailyPlanDashboardV2PreviewCard(
    source: DailyPlanDashboardSource?,
    palette: Palette,
    loading: Boolean
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = palette.surface
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                "معاينة خطة اليوم V2",
                color = palette.text,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                "عرض تجريبي للقراءة فقط؛ التعديل والجلسات والحفظ ما زالت على المسار المستقر.",
                color = palette.muted,
                fontSize = 10.sp
            )
            when {
                loading -> Text("جارٍ التحقق من بيانات التاريخ المحدد…", color = palette.muted, fontSize = 11.sp)
                source == null -> Text("لم تكتمل قراءة مصدر الخطة بعد.", color = palette.muted, fontSize = 11.sp)
                else -> when (val presentation = DailyPlanDashboardV2Presentation.from(source)) {
                    is DailyPlanDashboardV2Presentation.Open -> {
                        val itemCount = presentation.sections.sumOf { it.items.size }
                        Text(
                            "${presentation.date.format(DateTimeFormatter.ofPattern("EEEE d MMMM", Locale("ar", "EG")))} • $itemCount عنصر • ${presentation.routineRuleIds.size} قاعدة متكررة • ${presentation.scheduledRuleIds.size} قاعدة مجدولة",
                            color = palette.accent,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        if (presentation.sections.isEmpty()) {
                            Text("لا توجد قواعد V2 تنطبق على هذا التاريخ.", color = palette.muted, fontSize = 11.sp)
                        } else {
                            presentation.sections.forEach { section ->
                                Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                    Text(
                                        placementLabel(section.placement),
                                        color = palette.accent,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    section.items.forEach { projected ->
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                                Text(projected.item.title, color = palette.text, fontSize = 11.sp, fontWeight = FontWeight.Medium)
                                                Text(
                                                    "${axisLabel(projected.item.axis)} • ${originLabel(projected.origin)}",
                                                    color = palette.muted,
                                                    fontSize = 9.sp
                                                )
                                            }
                                            Text("الهدف ${projected.item.target}", color = palette.accent, fontSize = 10.sp)
                                        }
                                    }
                                }
                            }
                        }
                    }
                    is DailyPlanDashboardV2Presentation.Closed -> {
                        Text("اليوم مغلق — سجل ثابت لا يُعاد احتسابه.", color = palette.accent, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                        Text(
                            "${presentation.snapshot.recordedItemCount} من ${presentation.snapshot.totalItemCount} عنصر مسجل • ${(presentation.snapshot.overallScore * 100).toInt()}% إنجاز",
                            color = palette.text,
                            fontSize = 11.sp
                        )
                        LinearProgressIndicator(
                            progress = { presentation.snapshot.overallScore.toFloat().coerceIn(0f, 1f) },
                            modifier = Modifier.fillMaxWidth(),
                            color = palette.accent
                        )
                    }
                    is DailyPlanDashboardV2Presentation.LegacyFallback -> {
                        Text("لم يتم اجتياز بوابة التحقق لهذا التاريخ؛ أبقينا V1 كما هو.", color = palette.accent, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                        Text(presentation.reason, color = palette.muted, fontSize = 10.sp)
                    }
                }
            }
        }
    }
}

private fun placementLabel(value: PlanPlacement): String = when (value) {
    PlanPlacement.MORNING -> "أذكار الصباح"
    PlanPlacement.EVENING -> "أذكار المساء"
    PlanPlacement.THROUGHOUT_DAY -> "على مدار اليوم"
    PlanPlacement.QURAN -> "القرآن الكريم"
    PlanPlacement.PRAYER -> "الصلاة"
    PlanPlacement.UNSPECIFIED -> "عناصر أخرى"
}

private fun axisLabel(value: PlanAxis): String = when (value) {
    PlanAxis.PRAYER -> "الصلاة"
    PlanAxis.ADHKAR -> "الأذكار"
    PlanAxis.QURAN -> "القرآن"
}

private fun originLabel(value: PlanRuleOrigin): String = when (value) {
    PlanRuleOrigin.ROUTINE -> "روتين"
    PlanRuleOrigin.SCHEDULED -> "مجدول"
    PlanRuleOrigin.DATE_OVERRIDE -> "خاص بهذا اليوم"
}
