package ai.bfb.azkar

import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Mosque
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

internal enum class AzkarNavDestination { HOME, ADHKAR, PRAYER, QURAN, SETTINGS }

@Composable
internal fun AzkarBottomNavigation(
    selected: AzkarNavDestination,
    palette: Palette,
    onHome: () -> Unit,
    onAdhkar: () -> Unit,
    onPrayer: () -> Unit,
    onQuran: () -> Unit,
    onSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    NavigationBar(
        modifier = modifier.fillMaxWidth().navigationBarsPadding(),
        containerColor = palette.surface,
        contentColor = palette.text,
        tonalElevation = 0.dp
    ) {
        val destinations = listOf(
            Triple(AzkarNavDestination.HOME, "الرئيسية", Icons.Default.Home),
            Triple(AzkarNavDestination.ADHKAR, "الأذكار", Icons.Default.AutoStories),
            Triple(AzkarNavDestination.PRAYER, "الصلاة", Icons.Default.Mosque),
            Triple(AzkarNavDestination.QURAN, "المصحف", Icons.Default.MenuBook),
            Triple(AzkarNavDestination.SETTINGS, "الإعدادات", Icons.Default.Settings)
        )
        destinations.forEach { (destination, label, icon) ->
            val callback = when (destination) {
                AzkarNavDestination.HOME -> onHome
                AzkarNavDestination.ADHKAR -> onAdhkar
                AzkarNavDestination.PRAYER -> onPrayer
                AzkarNavDestination.QURAN -> onQuran
                AzkarNavDestination.SETTINGS -> onSettings
            }
            NavigationBarItem(
                selected = selected == destination,
                onClick = callback,
                icon = { Icon(icon, contentDescription = label) },
                label = { Text(label) },
                alwaysShowLabel = true,
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = palette.onAccent,
                    selectedTextColor = palette.accent,
                    indicatorColor = palette.accent,
                    unselectedIconColor = palette.muted,
                    unselectedTextColor = palette.muted
                )
            )
        }
    }
}
