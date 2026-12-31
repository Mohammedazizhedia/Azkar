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
