package ai.bfb.azkar.icons

import ai.bfb.azkar.domain.settings.IconStyleOption

/**
 * The catalog is the only ID-to-artwork mapping. Replacing the final icon pack
 * requires changing drawable resources (or this catalog mapping), never screen IDs.
 */
fun resolveAzkarIconDrawable(iconId: String, style: IconStyleOption): Int? {
    val spec = AzkarIconCatalog.findById(iconId) ?: return null
    return when (style) {
        IconStyleOption.REFINED_LINE -> spec.lineRes
        IconStyleOption.FILLED -> spec.filledRes
        IconStyleOption.SUBTLE_3D -> spec.subtle3dRes
    }
}


/** Shared UI renderer: all supported semantic icons use the same persisted style resolver. */
@androidx.compose.runtime.Composable
fun AzkarSemanticIcon(
    iconId: String,
    style: IconStyleOption,
    contentDescription: String?,
    tint: androidx.compose.ui.graphics.Color = androidx.compose.ui.graphics.Color.Unspecified,
    modifier: androidx.compose.ui.Modifier = androidx.compose.ui.Modifier
) {
    val resource = resolveAzkarIconDrawable(iconId, style) ?: return
    val effectiveTint = when {
        style == IconStyleOption.SUBTLE_3D -> androidx.compose.ui.graphics.Color.Unspecified
        tint != androidx.compose.ui.graphics.Color.Unspecified -> tint
        else -> androidx.compose.material3.LocalContentColor.current
    }
    androidx.compose.material3.Icon(
        painter = androidx.compose.ui.res.painterResource(resource),
        contentDescription = contentDescription,
        tint = effectiveTint,
        modifier = modifier
    )
}
