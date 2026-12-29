package ai.bfb.azkar

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import ai.bfb.azkar.ui.reorder.unifiedAdhkarDragHandle
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForwardIos
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.DragHandle
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.SubdirectoryArrowLeft
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.TextButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

internal data class AdhkarLandingCollection(
    val id: String,
    val title: String,
    val count: Int,
    val icon: String,
    val subgroups: List<AdhkarLandingSubgroup>,
    val hiddenCount: Int = 0
)

internal data class AdhkarLandingSubgroup(
    val id: String,
    val title: String,
    val count: Int,
    val icon: String,
    val hiddenCount: Int = 0
)

internal data class AdhkarLandingUserGroup(
    val id: String,
    val title: String,
    val count: Int,
    val hiddenCount: Int = 0
)

/** Navigation and persisted state stay in MainActivity; this is the single redesigned entry surface. */
@Composable
internal fun AdhkarLandingScreen(
    collections: List<AdhkarLandingCollection>,
    userGroups: List<AdhkarLandingUserGroup>,
    expandedIds: Set<String>,
    activeDropTargetId: String?,
    surfaceColor: Color,
    accentColor: Color,
    textColor: Color,
    mutedColor: Color,
    favoriteCount: Int,
    onOpenCollection: (String) -> Unit,
    onOpenFavorites: () -> Unit,
    onOpenUserGroup: (String) -> Unit,
    onToggleExpanded: (String) -> Unit,
    onOpenSubgroup: (String, String) -> Unit,
    onRestoreHidden: (String, String?) -> Unit,
    onResetCounters: (String, String?) -> Unit,
    onReorder: (String, String) -> Unit
) {
    val rowCenters = remember { mutableStateMapOf<String, Float>() }
    var activeDragTarget by remember { mutableStateOf<String?>(null) }
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(13.dp)) {
        Column(
            Modifier.fillMaxWidth()
                .background(surfaceColor, RoundedCornerShape(26.dp))
                .border(1.dp, accentColor.copy(alpha = .28f), RoundedCornerShape(26.dp))
                .padding(horizontal = 19.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            Text("وِرْدُكَ اليومي", color = accentColor, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            Text("الأذكار", color = textColor, fontSize = 27.sp, fontWeight = FontWeight.ExtraBold)
            Text("اختر الورد لفتح القارئ مباشرة، أو وسّع السهم لاستعراض أقسامه.", color = mutedColor, fontSize = 12.sp, lineHeight = 19.sp)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                Surface(shape = RoundedCornerShape(50), color = accentColor.copy(alpha = .12f), border = BorderStroke(1.dp, accentColor.copy(alpha = .25f))) {
                    Text("${collections.size} أوراد", Modifier.padding(horizontal = 11.dp, vertical = 6.dp), color = accentColor, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
                if (favoriteCount > 0) {
                    Surface(shape = RoundedCornerShape(50), color = surfaceColor, border = BorderStroke(1.dp, accentColor.copy(alpha = .22f))) {
                        Text("${favoriteCount} مفضلة", Modifier.padding(horizontal = 11.dp, vertical = 6.dp), color = mutedColor, fontSize = 10.sp)
                    }
                }
            }
        }

        if (favoriteCount > 0) {
            Surface(
                Modifier.fillMaxWidth().clickable(onClick = onOpenFavorites),
                shape = RoundedCornerShape(19.dp),
                color = surfaceColor,
                border = BorderStroke(1.dp, accentColor.copy(alpha = .25f)),
                shadowElevation = 0.dp
            ) {
                Row(Modifier.padding(horizontal = 16.dp, vertical = 14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Favorite, contentDescription = null, tint = accentColor, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.size(11.dp))
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text("الأذكار المفضلة", color = textColor, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        Text("${favoriteCount} ذكر محفوظ", color = mutedColor, fontSize = 10.sp)
                    }
                    Icon(Icons.Default.ArrowForwardIos, contentDescription = "فتح المفضلة", tint = accentColor, modifier = Modifier.size(14.dp))
                }
            }
        }

        if (collections.isNotEmpty()) {
            Text("الأوراد والمجموعات", color = textColor, fontSize = 15.sp, fontWeight = FontWeight.Bold)
            collections.forEach { collection ->
                val expanded = collection.id in expandedIds
                Column(Modifier.fillMaxWidth().animateContentSize(), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                    Surface(
                        modifier = Modifier.fillMaxWidth().onGloballyPositioned { coordinates ->
                            rowCenters[collection.id] = coordinates.positionInRoot().y + coordinates.size.height / 2f
                        },
                        shape = RoundedCornerShape(22.dp),
                        color = surfaceColor,
                        border = BorderStroke(
                            if (activeDragTarget == collection.id || activeDropTargetId == collection.id) 2.dp else 1.dp,
                            accentColor.copy(alpha = if (activeDragTarget == collection.id || activeDropTargetId == collection.id) .9f else .24f)
                        ),
                        shadowElevation = 0.dp
                    ) {
                        Column {
                        Row(
                            Modifier.fillMaxWidth().clickable { onOpenCollection(collection.id) }
                                .padding(start = 15.dp, end = 7.dp, top = 14.dp, bottom = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(11.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(15.dp),
                                color = accentColor.copy(alpha = .12f),
                                border = BorderStroke(1.dp, accentColor.copy(alpha = .20f))
                            ) {
                                Text(collection.icon, fontSize = 21.sp, modifier = Modifier.padding(9.dp))
                            }
                            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Text(collection.title, color = textColor, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                                Text("${collection.count} ذكر  •  ${collection.subgroups.size} أقسام فرعية", color = mutedColor, fontSize = 10.sp)
                            }
                            LandingDragHandle(collection.id, collections.map { it.id }, rowCenters, accentColor, { target -> onReorder(collection.id, target) }, { activeDragTarget = it })
                            Icon(Icons.Default.ArrowForwardIos, contentDescription = "فتح ${collection.title}", tint = accentColor, modifier = Modifier.size(14.dp))
                            GroupHeaderActions(
                                hiddenCount = collection.hiddenCount,
                                accentColor = accentColor,
                                onRestore = { onRestoreHidden(collection.id, null) },
                                onReset = { onResetCounters(collection.id, null) }
                            )
                            if (collection.subgroups.isNotEmpty()) {
                                IconButton(onClick = { onToggleExpanded(collection.id) }, modifier = Modifier.size(32.dp)) {
                                    Icon(
                                        if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                        contentDescription = if (expanded) "طي الأقسام الفرعية" else "عرض الأقسام الفرعية",
                                        tint = accentColor
                                    )
                                }
                            }
                        }
                        }
                    }
                    if (expanded && collection.subgroups.isNotEmpty()) {
                        Surface(
                            Modifier.fillMaxWidth().padding(start = 13.dp),
                            shape = RoundedCornerShape(18.dp),
                            color = surfaceColor,
                            border = BorderStroke(1.dp, accentColor.copy(alpha = .17f))
                        ) {
                            Column(Modifier.fillMaxWidth().padding(vertical = 5.dp)) {
                                collection.subgroups.forEach { subgroup ->
                                    Row(
                                        Modifier.fillMaxWidth().clickable { onOpenSubgroup(collection.id, subgroup.id) }
                                            .onGloballyPositioned { coordinates -> rowCenters["subgroup:${collection.id}:${subgroup.id}"] = coordinates.positionInRoot().y + coordinates.size.height / 2f }
                                            .background(
                                                if (activeDragTarget == "subgroup:${collection.id}:${subgroup.id}") accentColor.copy(alpha = .10f) else Color.Transparent,
                                                RoundedCornerShape(8.dp)
                                            )
                                            .padding(start = 17.dp, end = 15.dp, top = 11.dp, bottom = 11.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(subgroup.icon, fontSize = 16.sp, modifier = Modifier.size(20.dp))
                                        Spacer(Modifier.size(10.dp))
                                        Text(
                                            subgroup.title,
                                            color = textColor,
                                            modifier = Modifier.weight(1f),
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Medium,
                                            maxLines = 2,
                                            overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                                        )
                                        Text("${subgroup.count} ذكر", color = mutedColor, fontSize = 10.sp)
                                        LandingDragHandle("subgroup:${collection.id}:${subgroup.id}", collection.subgroups.map { "subgroup:${collection.id}:${it.id}" }, rowCenters, accentColor, { target -> onReorder("subgroup:${collection.id}:${subgroup.id}", target) }, { activeDragTarget = it })
                                        GroupHeaderActions(
                                            hiddenCount = subgroup.hiddenCount,
                                            accentColor = accentColor,
                                            onRestore = { onRestoreHidden(collection.id, subgroup.id) },
                                            onReset = { onResetCounters(collection.id, subgroup.id) }
                                        )
                                        Icon(Icons.Default.ArrowForwardIos, contentDescription = null, tint = mutedColor, modifier = Modifier.size(11.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        if (userGroups.isNotEmpty()) {
            Text("مجموعاتي", color = textColor, fontSize = 15.sp, fontWeight = FontWeight.Bold)
            userGroups.forEach { group ->
                Surface(
                    Modifier.fillMaxWidth()
                        .onGloballyPositioned { coordinates -> rowCenters["usergroup:${group.id}"] = coordinates.positionInRoot().y + coordinates.size.height / 2f },
                    shape = RoundedCornerShape(19.dp),
                    color = surfaceColor,
                    border = BorderStroke(if (activeDragTarget == "usergroup:${group.id}") 2.dp else 1.dp, accentColor.copy(alpha = if (activeDragTarget == "usergroup:${group.id}") .9f else .19f)),
                    shadowElevation = 0.dp
                ) {
                    Row(Modifier.padding(horizontal = 15.dp, vertical = 13.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.FolderOpen, contentDescription = null, tint = accentColor, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.size(10.dp))
                        Text(
                            group.title,
                            color = textColor,
                            modifier = Modifier.weight(1f).clickable { onOpenUserGroup(group.id) },
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 2,
                            overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                        )
                        Text("${group.count} ذكر", color = mutedColor, fontSize = 10.sp)
                        val siblings = userGroups.map { "usergroup:${it.id}" }
                        LandingDragHandle("usergroup:${group.id}", siblings, rowCenters, accentColor, { target -> onReorder("usergroup:${group.id}", target) }, { activeDragTarget = it })
                        Spacer(Modifier.size(8.dp))
                        GroupHeaderActions(
                            hiddenCount = group.hiddenCount,
                            accentColor = accentColor,
                            onRestore = { onRestoreHidden("usergroup:" + group.id, null) },
                            onReset = { onResetCounters("usergroup:" + group.id, null) }
                        )
                        Icon(Icons.Default.ArrowForwardIos, contentDescription = null, tint = accentColor, modifier = Modifier.size(12.dp).clickable { onOpenUserGroup(group.id) })
                    }
                }
            }
        }
    }

@Composable
private fun GroupHeaderActions(
    hiddenCount: Int,
    accentColor: Color,
    onRestore: () -> Unit,
    onReset: () -> Unit
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(1.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(
            onClick = onRestore,
            enabled = hiddenCount > 0,
            modifier = Modifier.size(30.dp)
        ) {
            Icon(
                Icons.Default.Visibility,
                contentDescription = if (hiddenCount > 0) "استعادة المخفي ($hiddenCount)" else "استعادة المخفي",
                modifier = Modifier.size(17.dp),
                tint = accentColor
            )
        }
        IconButton(
            onClick = onReset,
            modifier = Modifier.size(30.dp)
        ) {
            Icon(
                Icons.Default.Refresh,
                contentDescription = "تصفير العدادات",
                modifier = Modifier.size(17.dp),
                tint = accentColor
            )
        }
    }
}


@Composable
private fun LandingDragHandle(
    itemId: String,
    siblingIds: List<String>,
    rowCenters: Map<String, Float>,
    accent: Color,
    onDrop: (String) -> Unit,
    onTargetChanged: (String?) -> Unit
) {
    var handleCenterY by remember(itemId) { mutableStateOf(0f) }
    Icon(
        Icons.Default.DragHandle,
        contentDescription = "اضغط مطولًا واسحب لإعادة الترتيب",
        tint = accent,
        modifier = Modifier.size(28.dp)
            .onGloballyPositioned { coordinates ->
                handleCenterY = coordinates.positionInRoot().y + coordinates.size.height / 2f
            }
            .unifiedAdhkarDragHandle(
                itemId = itemId,
                handleCenter = handleCenterY,
                targetIds = siblingIds,
                resolveTarget = { draggedCenterY ->
                    siblingIds.asSequence()
                        .filter { rowCenters.containsKey(it) }
                        .minByOrNull { kotlin.math.abs((rowCenters[it] ?: Float.MAX_VALUE) - draggedCenterY) }
                },
                onDrop = onDrop,
                onTargetChanged = onTargetChanged
            )
    )
}
