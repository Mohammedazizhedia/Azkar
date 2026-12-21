package ai.bfb.azkar

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Rule
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
internal fun AzkarManagementCenterScreen(
    onBack: () -> Unit,
    onOpenDailyManager: () -> Unit,
    onOpenEncyclopedia: () -> Unit,
    onOpenOccasions: () -> Unit,
    onOpenCountRules: () -> Unit,
    onOpenSettings: () -> Unit
) {
    BackHandler { onBack() }
    Column(
        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(Icons.Default.ArrowBack, contentDescription = "رجوع")
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text("مركز إدارة الأذكار", fontSize = 21.sp, fontWeight = FontWeight.Bold)
                Text(
                    "إدارة الأذكار اليومية والموسوعة والمجموعات والمناسبات من نقطة واحدة.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 12.sp
                )
            }
        }
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(AzkarVisualTokens.B_CARD_RADIUS_DP.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.10f)
            ),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.62f))
        ) {
            Column(
                Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Text(
                    "الموسوعة الشاملة V11",
                    color = MaterialTheme.colorScheme.onSurface,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    "٢٩١ ذكرًا • معرفات ثابتة • مصدر موثق",
                    color = MaterialTheme.colorScheme.primary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
        ManagementActionCard(
            title = "التخصيص الشخصي للأذكار",
            description = "تعديل النص والعرض ووقت القول على جهازك فقط؛ لا يغيّر موسوعة V11 ولا توزيع المجموعات المعتمد.",
            icon = { Icon(Icons.Default.EditNote, contentDescription = null) },
            onClick = onOpenDailyManager
        )
        ManagementActionCard(
            title = "إدارة موسوعة الأذكار وتوزيعها",
            description = "تعديل السجلات والمجموعات والأعداد في مراجعة محفوظة، ثم تطبيق توزيعها على هذا الجهاز مع إبقاء حالة التوثيق واضحة.",
            icon = { Icon(Icons.Default.FolderOpen, contentDescription = null) },
            onClick = onOpenEncyclopedia
        )
        ManagementActionCard(
            title = "المناسبات الهجرية",
            description = "استعراض المناسبات والأذكار المرتبطة بقواعد تقويمية صريحة مع ضبط التاريخ.",
            icon = { Icon(Icons.Default.CalendarMonth, contentDescription = null) },
            onClick = onOpenOccasions
        )
        ManagementActionCard(
            title = "قواعد الأعداد الاجتهادية",
            description = "إنشاء قواعد شرطية بحسب العدد الأصلي والمجموعة، مع حفظ مستقل وعدم المساس بالتقدم.",
            icon = { Icon(Icons.Default.Rule, contentDescription = null) },
            onClick = onOpenCountRules
        )
        ManagementActionCard(
            title = "المجموعات والعداد",
            description = "إدارة مجموعاتك الشخصية وإعدادات الأعداد والتكرار والإكمال.",
            icon = { Icon(Icons.Default.Groups, contentDescription = null) },
            onClick = onOpenSettings
        )
    }
}

@Composable
private fun ManagementActionCard(
    title: String,
    description: String,
    icon: @Composable () -> Unit,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.30f))
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            icon()
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(title, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Text(description, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp, lineHeight = 16.sp)
            }
            TextButton(onClick = onClick) { Text("فتح") }
        }
    }
}
