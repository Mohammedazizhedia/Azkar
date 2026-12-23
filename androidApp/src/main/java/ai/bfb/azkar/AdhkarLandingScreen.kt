package ai.bfb.azkar

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.SubdirectoryArrowLeft
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

internal data class AdhkarLandingCollection(
    val id: String,
    val title: String,
    val count: Int,
    val subgroups: List<AdhkarLandingSubgroup>
)

internal data class AdhkarLandingSubgroup(
    val id: String,
    val title: String,
    val count: Int
)

internal data class AdhkarLandingUserGroup(
    val id: String,
    val title: String,
    val count: Int,
    val depth: Int
)


/** UI-only landing renderer. Navigation, ordering and persisted state stay in MainActivity. */
@Composable
internal fun AdhkarLandingScreen(
    collections: List<AdhkarLandingCollection>,
    userGroups: List<AdhkarLandingUserGroup>,
    expandedIds: Set<String>,
    activeDropTargetId: String?,
    backgroundColor: Color,
    surfaceColor: Color,
    accentColor: Color,
    textColor: Color,
    mutedColor: Color,
    favoriteCount: Int,
    onOpenCollection: (String) -> Unit,
    onOpenFavorites: () -> Unit,
    onOpenUserGroup: (String) -> Unit,
    onOpenAll: (String) -> Unit,
    onToggleExpanded: (String) -> Unit,
    onOpenSubgroup: (String, String) -> Unit,
    dragHandle: @Composable (String, List<String>) -> Unit
) {
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(13.dp)) {
        Column(
            Modifier.fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            surfaceColor,
                            surfaceColor.copy(alpha = .98f),
                            backgroundColor.copy(alpha = .96f)
                        )
                    ),
                    RoundedCornerShape(24.dp)
                )
                .border(1.dp, accentColor.copy(alpha = .18f), RoundedCornerShape(24.dp))
                .padding(horizontal = 18.dp, vertical = 19.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text("السَّلَامُ عَلَيْكُمْ", color = accentColor, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            Text("مساحة الأذكار", color = textColor, fontSize = 23.sp, fontWeight = FontWeight.Bold)
            Text("اختر الورد أو المجموعة، ثم انتقل مباشرة إلى الأذكار.", color = mutedColor, fontSize = 12.sp, lineHeight = 19.sp)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Surface(shape = RoundedCornerShape(50), color = accentColor.copy(alpha = .10f), border = BorderStroke(1.dp, accentColor.copy(alpha = .20f))) {
                    Text("${collections.size} مجموعات", Modifier.padding(horizontal = 11.dp, vertical = 6.dp), color = accentColor, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
                }
                if (favoriteCount > 0) {
                    Surface(shape = RoundedCornerShape(50), color = surfaceColor, border = BorderStroke(1.dp, accentColor.copy(alpha = .18f))) {
                        Text("$favoriteCount مفضلة", Modifier.padding(horizontal = 11.dp, vertical = 6.dp), color = mutedColor, fontSize = 10.sp)
                    }
                }
            }
        }
        if (favoriteCount > 0) {
            Surface(
                Modifier.fillMaxWidth().clickable(onClick = onOpenFavorites),
                shape = RoundedCornerShape(17.dp),
                color = accentColor.copy(alpha = .08f),
                border = BorderStroke(1.dp, accentColor.copy(alpha = .20f))
            ) {
                Row(Modifier.padding(horizontal = 15.dp, vertical = 13.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.AutoStories, contentDescription = null, tint = accentColor)
                    Spacer(Modifier.size(10.dp))
                    Text("الأذكار المفضلة", color = textColor, modifier = Modifier.weight(1f), fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    Text("$favoriteCount", color = mutedColor, fontSize = 11.sp)
                }
            }
        }
        if (userGroups.isNotEmpty()) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("مجموعاتي", color = textColor, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                userGroups.forEach { group ->
                    Surface(
                        Modifier.fillMaxWidth().padding(start = if (group.depth == 1) 18.dp else 0.dp)
                            .clickable { onOpenUserGroup(group.id) },
                        shape = RoundedCornerShape(16.dp),
                        color = surfaceColor,
                        border = BorderStroke(1.dp, accentColor.copy(alpha = .18f)),
                        shadowElevation = 2.dp
                    ) {
                        Row(Modifier.padding(horizontal = 14.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.FolderOpen, contentDescription = null, tint = accentColor, modifier = Modifier.size(19.dp))
                            Spacer(Modifier.size(9.dp))
                            Text(group.title, color = textColor, modifier = Modifier.weight(1f), fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                            Text("${group.count} ذكر", color = mutedColor, fontSize = 10.sp)
                        }
                    }
                }
            }
        }
        collections.forEach { collection ->
            val expanded = collection.id in expandedIds
            Column(Modifier.fillMaxWidth().animateContentSize(), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        modifier = Modifier.weight(2.2f).clickable { onOpenCollection(collection.id) },
                        shape = RoundedCornerShape(19.dp),
                        color = surfaceColor,
                        border = BorderStroke(if (activeDropTargetId == collection.id) 2.5.dp else 1.dp, accentColor.copy(alpha = if (activeDropTargetId == collection.id) .95f else if (expanded) .42f else .20f)),
                        shadowElevation = 3.dp
                    ) {
                        Row(Modifier.fillMaxWidth().padding(start = 13.dp, end = 5.dp, top = 13.dp, bottom = 13.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.FolderOpen, contentDescription = null, tint = accentColor, modifier = Modifier.size(22.dp))
                            Spacer(Modifier.size(9.dp))
                            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(collection.title, color = textColor, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                Text("${collection.count} ذكر", color = mutedColor, fontSize = 11.sp)
                            }
                            dragHandle(collection.id, collections.map { it.id })
                            if (collection.subgroups.isNotEmpty()) {
                                IconButton(onClick = { onToggleExpanded(collection.id) }) {
                                    Icon(if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore, contentDescription = if (expanded) "طي المجموعات الفرعية" else "فتح المجموعات الفرعية", tint = accentColor)
                                }
                            }
                        }
                    }
                    Surface(
                        modifier = Modifier.weight(1f).clickable { onOpenAll(collection.id) },
                        shape = RoundedCornerShape(19.dp),
                        color = surfaceColor,
                        border = BorderStroke(1.dp, accentColor.copy(alpha = .20f)),
                        shadowElevation = 5.dp
                    ) {
                        Column(Modifier.fillMaxWidth().padding(horizontal = 5.dp, vertical = 11.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(5.dp)) {
                            Icon(Icons.Default.AutoStories, contentDescription = null, tint = accentColor, modifier = Modifier.size(22.dp))
                            Text("عرض المجموعة", color = textColor, fontSize = 10.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                        }
                    }
                }
                if (expanded) {
                    Surface(Modifier.fillMaxWidth(), shape = RoundedCornerShape(17.dp), color = surfaceColor.copy(alpha = .76f), border = BorderStroke(1.dp, accentColor.copy(alpha = .13f))) {
                        Column(Modifier.fillMaxWidth().padding(vertical = 5.dp)) {
                            collection.subgroups.forEach { subgroup ->
                                Row(
                                    Modifier.fillMaxWidth().clickable { onOpenSubgroup(collection.id, subgroup.id) }.padding(start = 22.dp, end = 14.dp, top = 10.dp, bottom = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Default.SubdirectoryArrowLeft, contentDescription = null, tint = accentColor.copy(alpha = .8f), modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.size(9.dp))
                                    Text(subgroup.title, color = textColor, modifier = Modifier.weight(1f), fontSize = 12.sp, fontWeight = FontWeight.Medium)
                                    Text("${subgroup.count} ذكر", color = mutedColor, fontSize = 10.sp)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
