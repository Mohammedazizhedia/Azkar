package ai.bfb.azkar

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
internal fun IntegrityMetric(label: String, value: String, palette: Palette) {
    Column(
        Modifier.width(88.dp).clip(RoundedCornerShape(10.dp))
            .background(palette.background.copy(alpha = .7f)).padding(8.dp)
    ) {
        Text(value, color = palette.text, fontWeight = FontWeight.Bold, fontSize = 15.sp)
        Text(label, color = palette.muted, fontSize = 9.sp)
    }
}
