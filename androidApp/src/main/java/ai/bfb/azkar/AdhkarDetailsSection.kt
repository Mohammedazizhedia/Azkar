package ai.bfb.azkar

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.foundation.layout.PaddingValues

/** Expandable virtue/source details; independent from the card's counter and session state. */
@Composable
internal fun AdhkarDetailsSection(
    itemKey: String,
    virtue: String,
    source: String,
    editorialStatusLabel: String,
    repetitionDescription: String?,
    repetitionNeedsReview: Boolean,
    sourceDefaultCount: Int?,
    ijtihadiTarget: Int?,
    fontScale: Float,
    backgroundColor: Color,
    accentColor: Color,
    textColor: Color,
    mutedColor: Color,
    statusColor: Color
) {
    var expanded by remember(itemKey) { mutableStateOf(false) }
    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.Start) {
        TextButton(
            onClick = { expanded = !expanded },
            contentPadding = PaddingValues(horizontal = 4.dp, vertical = 0.dp),
            modifier = Modifier.heightIn(min = 32.dp)
        ) {
            Text(if (expanded) "إخفاء الفائدة والمصدر والعدد" else "عرض الفائدة والمصدر والعدد", fontSize = 11.sp)
            Icon(if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore, contentDescription = null)
        }
        if (expanded) {
            Column(
                Modifier.fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(backgroundColor.copy(alpha = .55f))
                    .padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Text("الفائدة والفضل", color = accentColor, fontSize = (12 * fontScale).sp, fontWeight = FontWeight.Bold)
                Text(virtue, color = textColor, fontSize = (12 * fontScale).sp, lineHeight = (19 * fontScale).sp)
                Text("المصدر: $source", color = mutedColor, fontSize = (10 * fontScale).sp, lineHeight = (15 * fontScale).sp)
                Text("العدد الافتراضي في المصدر: ${sourceDefaultCount?.toString() ?: "غير محدد"}", color = mutedColor, fontSize = (10 * fontScale).sp)
                ijtihadiTarget?.let { Text("العدد الاجتهادي المسجل: $it", color = mutedColor, fontSize = (10 * fontScale).sp) }
                Text("حالة التوثيق: $editorialStatusLabel", color = statusColor, fontSize = (10 * fontScale).sp, fontWeight = FontWeight.SemiBold)
                repetitionDescription?.takeIf { it.isNotBlank() }?.let {
                    Text("وصف التكرار في المصدر: $it", color = mutedColor, fontSize = (10 * fontScale).sp, lineHeight = (15 * fontScale).sp)
                }
                if (repetitionNeedsReview) {
                    Text(
                        "العدد يحتاج مراجعة؛ القيمة الحالية للعداد الشخصي وليست اعتمادًا للعدد.",
                        color = Color(0xFF9A6419),
                        fontSize = (10 * fontScale).sp,
                        lineHeight = (15 * fontScale).sp
                    )
                }
            }
        }
    }
}
