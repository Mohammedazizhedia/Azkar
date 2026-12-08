package ai.bfb.azkar

import ai.bfb.azkar.domain.visibility.DhikrVisibilityOperation
import ai.bfb.azkar.domain.visibility.DhikrVisibilityOperationKind
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Undo
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
internal fun DhikrVisibilityHistoryDialog(
    history: List<DhikrVisibilityOperation>,
    titlesById: Map<String, String>,
    onUndoLatest: () -> Unit,
    onDismiss: () -> Unit
) {
    val latestUndoable = history.lastOrNull { it.undoneAtEpochMillis == null }
    val formatter = DateTimeFormatter.ofPattern("yyyy/MM/dd  hh:mm a", Locale.getDefault())
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { Icon(Icons.Default.History, contentDescription = null) },
        title = { Text("سجل إخفاء وإظهار الأذكار") },
        text = {
            Column(
                Modifier.fillMaxWidth().heightIn(max = 440.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (history.isEmpty()) {
                    Text("لا توجد عمليات مسجلة حتى الآن.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                } else {
                    history.asReversed().forEach { operation ->
                        Column(Modifier.fillMaxWidth().padding(vertical = 3.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    when (operation.kind) {
                                        DhikrVisibilityOperationKind.HIDE -> "إخفاء"
                                        DhikrVisibilityOperationKind.RESTORE -> "استعادة"
                                        DhikrVisibilityOperationKind.SHOW_ALL -> "إظهار الكل"
                                    },
                                    modifier = Modifier.weight(1f),
                                    style = MaterialTheme.typography.titleSmall
                                )
                                if (operation.undoneAtEpochMillis != null) {
                                    Text("تم التراجع", color = MaterialTheme.colorScheme.secondary, style = MaterialTheme.typography.labelSmall)
                                }
                            }
                            Text(
                                operation.placementIds.joinToString("، ") { titlesById[it] ?: it },
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                style = MaterialTheme.typography.bodySmall
                            )
                            Text(
                                Instant.ofEpochMilli(operation.occurredAtEpochMillis).atZone(ZoneId.systemDefault()).format(formatter),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                        HorizontalDivider()
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onUndoLatest, enabled = latestUndoable != null) {
                Icon(Icons.Default.Undo, contentDescription = null)
                Text(" تراجع عن آخر عملية")
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("إغلاق") } }
    )
}
