package ai.bfb.azkar

import ai.bfb.azkar.domain.settings.IconStyleOption
import ai.bfb.azkar.icons.AzkarIconTokens
import ai.bfb.azkar.icons.resolveAzkarIconDrawable
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp

internal enum class AzkarNavDestination { HOME, ADHKAR, PRAYER, QURAN, SETTINGS }

@Composable
internal fun AzkarBottomNavigation(
    selected: AzkarNavDestination,
    palette: Palette,
    iconStyle: IconStyleOption,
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
            Triple(AzkarNavDestination.HOME, "الرئيسية", AzkarIconTokens.HOME),
            Triple(AzkarNavDestination.ADHKAR, "الأذكار", AzkarIconTokens.ADHKAR_DAILY_AWRAAD),
            Triple(AzkarNavDestination.PRAYER, "الصلاة", AzkarIconTokens.PRAYER_TIMES),
            Triple(AzkarNavDestination.QURAN, "المصحف", AzkarIconTokens.QURAN_MUSHAF),
            Triple(AzkarNavDestination.SETTINGS, "الإعدادات", AzkarIconTokens.SETTINGS_GENERAL)
        )
        destinations.forEach { (destination, label, iconId) ->
            val callback = when (destination) {
                AzkarNavDestination.HOME -> onHome
                AzkarNavDestination.ADHKAR -> onAdhkar
                AzkarNavDestination.PRAYER -> onPrayer
                AzkarNavDestination.QURAN -> onQuran
                AzkarNavDestination.SETTINGS -> onSettings
            }
            val iconRes = resolveAzkarIconDrawable(iconId, iconStyle)
            NavigationBarItem(
                selected = selected == destination,
                onClick = callback,
                icon = { iconRes?.let { Icon(painterResource(it), contentDescription = label) } },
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
