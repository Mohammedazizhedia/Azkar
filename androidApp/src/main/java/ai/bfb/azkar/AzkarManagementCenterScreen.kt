package ai.bfb.azkar

import ai.bfb.azkar.domain.settings.IconStyleOption
import ai.bfb.azkar.icons.AzkarIconTokens
import ai.bfb.azkar.icons.AzkarSemanticIcon

import ai.bfb.azkar.domain.content.ContentPackage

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
    activeContent: ContentPackage?,
    iconStyle: IconStyleOption,
    onBack: () -> Unit,
    onOpenDailyManager: () -> Unit,
    onOpenEncyclopedia: () -> Unit,
    onOpenOccasions: () -> Unit,
    onOpenCountRules: () -> Unit,
    onOpenSettings: () -> Unit
) {
    BackHandler { onBack() }
    val activeVersion = when {
        activeContent?.contentVersion?.contains("v13", ignoreCase = true) == true -> "V13"
        activeContent?.contentVersion?.contains("v12", ignoreCase = true) == true -> "V12 (نسخة سابقة)"
        activeContent?.contentVersion?.contains("v11", ignoreCase = true) == true -> "V11 (نسخة سابقة)"
        activeContent == null -> "لا توجد موسوعة محمّلة"
        else -> activeContent.contentVersion
    }
    val activeCount = activeContent?.dhikr?.size ?: 0
    Column(
        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(Icons.Default.ArrowBack, contentDescription = "رجوع")
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text("إدارة الأذكار", fontSize = 21.sp, fontWeight = FontWeight.Bold)
                Text(
                    "الموسوعة • المجموعات • قواعد العدد • مراجعة المحتوى",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 12.sp
                )
            }
        }
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(AzkarVisualTokens.LARGE_CARD_RADIUS_DP.dp),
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
                    "الموسوعة النشطة $activeVersion",
                    color = MaterialTheme.colorScheme.onSurface,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    "$activeCount ذكرًا • بيانات الحزمة المحمّلة على الجهاز",
                    color = MaterialTheme.colorScheme.primary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
        ManagementActionCard(
            title = "إدارة المجموعات",
            description = "إضافة المجموعات وتعديلها وترتيبها بالسحب مع بقاء العناصر داخل مجموعاتها.",
            icon = { AzkarSemanticIcon(AzkarIconTokens.ADHKAR_DAILY_AWRAAD, iconStyle, "المجموعات") },
            onClick = onOpenSettings
        )
        ManagementActionCard(
            title = "مصفوفة توزيع الأذكار",
            description = "إدارة عضوية كل ذكر داخل المجموعات مع الحفاظ على المعرفات والترتيب والعدد الخاص بكل موضع.",
            icon = { Icon(Icons.Default.FolderOpen, contentDescription = null) },
            onClick = onOpenEncyclopedia
        )
        ManagementActionCard(
            title = "الأعداد الاجتهادية",
            description = "المفتاح العام • قواعد الأعداد • أعداد المجموعات • التخصيص الفردي لكل ذكر.",
            icon = { AzkarSemanticIcon(AzkarIconTokens.SETTINGS_ACCESSIBILITY, iconStyle, "قواعد العدد") },
            onClick = onOpenCountRules
        )
        ManagementActionCard(
            title = "التخصيص الشخصي للأذكار",
            description = "تعديل النص والعرض ووقت القول على جهازك فقط؛ دون تغيير الموسوعة النشطة أو توزيع المجموعات المعتمد.",
            icon = { Icon(Icons.Default.EditNote, contentDescription = null) },
            onClick = onOpenDailyManager
        )
        ManagementActionCard(
            title = "المناسبات الهجرية",
            description = "استعراض المناسبات والأذكار المرتبطة بقواعد تقويمية صريحة مع ضبط التاريخ.",
            icon = { AzkarSemanticIcon(AzkarIconTokens.DAILY_PLAN, iconStyle, "المناسبات والتقويم") },
            onClick = onOpenOccasions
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
        shape = RoundedCornerShape(AzkarVisualTokens.CARD_RADIUS_DP.dp),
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
