package ai.bfb.azkar

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.ui.graphics.vector.ImageVector

/** Maps stable adhkar category IDs to their existing Material icons. */
internal fun adhkarCategoryIcon(id: String): ImageVector = when (id) {
    "morning" -> Icons.Default.WbSunny
    "evening" -> Icons.Default.Nightlight
    "after_prayer" -> Icons.Default.Mosque
    "sleep" -> Icons.Default.Bedtime
    "occasions" -> Icons.Default.Event
    "ruqyah" -> Icons.Default.Shield
    "daily_awrad" -> Icons.Default.AutoAwesome
    "hijab_verses" -> Icons.Default.Book
    "favorites" -> Icons.Default.Favorite
    else -> Icons.Default.LibraryBooks
}
