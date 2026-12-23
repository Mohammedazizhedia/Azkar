package ai.bfb.azkar

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Source facts shown independently from the user's personal counter target and progress.
 * Kept as a small presentation unit so the replacement reader can reuse it unchanged.
 */
@Composable
internal fun AdhkarSourceMetadata(
    sourceDefaultCount: Int?,
    ijtihadiTarget: Int?,
    repetitionDescription: String?,
    targetOptions: List<Int>,
    repetitionNeedsReview: Boolean,
    fontScale: Float,
    mutedColor: Color
) {
    Column(
        Modifier.fillMaxWidth(),
        horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(
            "العدد الافتراضي في المصدر: ${sourceDefaultCount?.toString() ?: "غير محدد"}",
            color = mutedColor,
            fontSize = (10 * fontScale).sp,
            fontWeight = androidx.compose.ui.text.font.FontWeight.Medium,
            textAlign = TextAlign.Center
        )
        ijtihadiTarget?.let { count ->
            Text(
                "العدد الاجتهادي المسجل: $count",
                color = mutedColor,
                fontSize = (10 * fontScale).sp,
                textAlign = TextAlign.Center
            )
        }
        repetitionDescription?.takeIf { it.isNotBlank() }?.let { description ->
            Text(
                "بيان التكرار في المصدر: $description",
                color = mutedColor,
                fontSize = (10 * fontScale).sp,
                lineHeight = (14 * fontScale).sp,
                textAlign = TextAlign.Center
            )
        }
        targetOptions.distinct().takeIf { it.isNotEmpty() }?.let { options ->
            Text(
                "خيارات التكرار في المصدر: ${options.joinToString("، ")}",
                color = mutedColor,
                fontSize = (10 * fontScale).sp,
                lineHeight = (14 * fontScale).sp,
                textAlign = TextAlign.Center
            )
        }
        if (repetitionNeedsReview) {
            Text(
                "تنبيه: العدد يحتاج مراجعة، والعدد الشخصي لا يُعد اعتمادًا للمصدر.",
                color = Color(0xFF9A6419),
                fontSize = (10 * fontScale).sp,
                lineHeight = (14 * fontScale).sp,
                textAlign = TextAlign.Center
            )
        }
    }
}
