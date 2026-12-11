package ai.bfb.azkar

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
internal fun NavigationItem(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, p: Palette, onClick: () -> Unit = {}) {
    Column(Modifier.clickable(onClick = onClick).padding(horizontal = 8.dp, vertical = 3.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        AzkarGlassIconTile(
            modifier = Modifier.size(32.dp),
            accent = p.accent,
            glow = p.glassGlow,
            enabled = p.surface.alpha < 0.999f || p.glassGlow > 0f
        ) {
            Icon(icon, contentDescription = label, tint = p.accent, modifier = Modifier.size(18.dp))
        }
        Text(label, color = p.muted, fontSize = 10.sp)
    }
}
