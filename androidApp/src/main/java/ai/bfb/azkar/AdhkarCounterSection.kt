package ai.bfb.azkar

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.RemoveCircleOutline
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Counter presentation and its dialogs; all mutations remain delegated to the owning session callbacks. */
@Composable
internal fun AdhkarCounterSection(
    itemKey: String,
    target: Int,
    count: Int,
    totalCount: Int = 0,
    targetOptions: List<Int>,
    sourceDefaultCount: Int?,
    ijtihadiTarget: Int?,
    focusMode: Boolean,
    showManagementActions: Boolean,
    allowTargetChange: Boolean,
    fontScale: Float,
    palette: Palette,
    onIncrement: () -> Unit,
    onDecrement: () -> Unit,
    onResetCounter: () -> Unit,
    onSetTarget: (Int) -> Unit,
    targetFirst: Boolean = false,
    stopAtTarget: Boolean = false,
    showTasbeehButton: Boolean = true,
    compactCounterWidth: Boolean = false,
    quickCompleteAction: (@Composable () -> Unit)? = null
) {
    var confirmCounterReset by remember(itemKey) { mutableStateOf(false) }
    var showCountOptions by remember(itemKey) { mutableStateOf(false) }
    var customTargetText by remember(itemKey) { mutableStateOf("") }
    val fraction = if (target > 0) (count.toFloat() / target).coerceIn(0f, 1f) else 0f

    if (focusMode) {
        Column(
            (if (compactCounterWidth) Modifier.widthIn(max = 190.dp) else Modifier.fillMaxWidth()).padding(vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            val counterInteractionSource = remember(itemKey) { MutableInteractionSource() }
            Box(
                modifier = Modifier.size(190.dp).clickable(
                    enabled = !stopAtTarget || count < target,
                    interactionSource = counterInteractionSource,
                    indication = null,
                    role = Role.Button,
                    onClick = onIncrement
                ),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(
                    progress = { fraction },
                    modifier = Modifier.fillMaxSize(),
                    strokeWidth = 11.dp,
                    color = palette.accent,
                    trackColor = palette.accent.copy(alpha = .18f)
                )
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text("$count", color = ensureContrast(palette.accent, listOf(palette.surface), minimum = 4.5), fontSize = 36.sp, fontWeight = FontWeight.Bold)
                    Text("من $target", color = palette.text, fontSize = 13.sp, fontWeight = FontWeight.Medium, modifier = Modifier.then(if (allowTargetChange) Modifier.clickable { showCountOptions = true } else Modifier))
                    Text("اضغط للتسبيح", color = palette.accent, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                IconButton(onClick = onDecrement, modifier = Modifier.size(48.dp)) {
                    Icon(Icons.Default.Replay, contentDescription = "تراجع عن العدّ", tint = palette.muted)
                }
                Text("العداد الشخصي", color = palette.muted, fontSize = 12.sp)
                quickCompleteAction?.invoke()
                IconButton(onClick = { confirmCounterReset = true }, modifier = Modifier.size(42.dp)) {
                    Icon(Icons.Default.RestartAlt, contentDescription = "تصفير العداد", tint = palette.muted)
                }
            }
            Text("إجمالي تكرارات هذا الذكر: $totalCount", color = palette.accent, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
        }
    } else {
        Column(
            modifier = (if (compactCounterWidth) Modifier.widthIn(max = 210.dp) else Modifier.fillMaxWidth()).padding(top = 7.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                Row(
                    modifier = Modifier.weight(1f)
                        .clip(RoundedCornerShape(14.dp))
                        .background(palette.accent.copy(alpha = .14f))
                        .border(1.dp, palette.accent.copy(alpha = .28f), RoundedCornerShape(14.dp))
                        .padding(horizontal = 4.dp, vertical = 1.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                androidx.compose.runtime.CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    IconButton(onClick = onDecrement, modifier = Modifier.size(36.dp)) {
                        Icon(Icons.Default.RemoveCircleOutline, contentDescription = "إنقاص", tint = palette.accent)
                    }
                    Text(
                        text = if (targetFirst) "$target / $count" else "$count / $target",
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { if (allowTargetChange) showCountOptions = true }
                            .padding(horizontal = 6.dp, vertical = 4.dp)
                            .widthIn(min = 54.dp),
                        color = ensureContrast(palette.accent, listOf(palette.surface), minimum = 4.5),
                        fontSize = (15 * fontScale).sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                        maxLines = 1
                    )
                    IconButton(onClick = onIncrement, enabled = !stopAtTarget || count < target, modifier = Modifier.size(36.dp)) {
                        Icon(Icons.Default.AddCircle, contentDescription = "زيادة", tint = palette.accent)
                    }
                    IconButton(onClick = { confirmCounterReset = true }, modifier = Modifier.size(36.dp)) {
                        Icon(Icons.Default.RestartAlt, contentDescription = "تصفير العداد", tint = palette.muted)
                    }
                }
                quickCompleteAction?.invoke()
                }
            }
            LinearProgressIndicator(
                progress = { fraction },
                modifier = Modifier.fillMaxWidth().height(6.dp).clip(CircleShape),
                color = palette.accent,
                trackColor = palette.accent.copy(alpha = .18f)
            )
            Text("إجمالي تكرارات هذا الذكر: $totalCount", color = palette.accent, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
            if (showTasbeehButton) {
                Button(
                    onClick = onIncrement,
                    enabled = !stopAtTarget || count < target,
                    modifier = Modifier.fillMaxWidth().height(44.dp),
                    shape = RoundedCornerShape(AzkarVisualTokens.BUTTON_RADIUS_DP.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = palette.accent.copy(alpha = .20f),
                        contentColor = ensureContrast(palette.text, listOf(palette.surface), minimum = 4.5)
                    )
                ) {
                    Text(if (count >= target) { if (stopAtTarget) "اكتمل" else "اكتمل الورد" } else "اضغط للتسبيح", fontSize = (13 * fontScale).sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }


    if (showCountOptions && allowTargetChange) {
        AlertDialog(
            onDismissRequest = { showCountOptions = false },
            title = { Text("اختيار عدد التكرار", color = palette.text) },
            text = {
                Column {
                    val choices = buildList {
                        sourceDefaultCount?.takeIf { it > 0 }?.let { add("عدد المصدر" to it) }
                        ijtihadiTarget?.takeIf { it > 0 }?.let { add("عدد اجتهادي مسجل" to it) }
                        targetOptions.distinct().filter { it > 0 }.forEach { value ->
                            if (none { it.second == value }) add("اختيار وارد في المصدر" to value)
                        }
                        if (none { it.second == target }) add("الهدف الحالي" to target)
                    }
                    choices.forEach { (label, option) ->
                        TextButton(
                            onClick = {
                                onSetTarget(option)
                                showCountOptions = false
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("$label: $option${if (option == target) " • الحالي" else ""}", color = palette.text)
                        }
                    }
                    OutlinedTextField(
                        value = customTargetText,
                        onValueChange = { customTargetText = it.filter(Char::isDigit).take(6) },
                        label = { Text("هدف مخصص") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    TextButton(onClick = { showCountOptions = false; confirmCounterReset = true }, modifier = Modifier.fillMaxWidth()) {
                        Text("تصفير العداد", color = palette.muted)
                    }
                    TextButton(
                        onClick = {
                            customTargetText.toIntOrNull()?.takeIf { it > 0 }?.let(onSetTarget)
                            if (customTargetText.toIntOrNull()?.let { it > 0 } == true) {
                                customTargetText = ""
                                showCountOptions = false
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("اعتماد الهدف المخصص", color = palette.accent) }
                }
            },
            confirmButton = { TextButton(onClick = { showCountOptions = false }) { Text("إغلاق") } },
            containerColor = palette.surface
        )
    }
    if (confirmCounterReset) {
        AlertDialog(
            onDismissRequest = { confirmCounterReset = false },
            title = { Text("تصفير عدّاد الذكر؟", color = palette.text) },
            text = { Text("سيُعاد عدّاد الجلسة من $count إلى صفر، مع الاحتفاظ بالهدف ($target مرة) وإجمالي التكرارات التراكمي.", color = palette.muted) },
            confirmButton = {
                TextButton(onClick = { onResetCounter(); confirmCounterReset = false }) { Text("تصفير العداد") }
            },
            dismissButton = { TextButton(onClick = { confirmCounterReset = false }) { Text("إلغاء") } },
            containerColor = palette.surface
        )
    }
}
