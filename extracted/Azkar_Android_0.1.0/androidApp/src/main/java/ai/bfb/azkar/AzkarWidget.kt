package ai.bfb.azkar

import android.content.Context
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Column
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.padding
import androidx.glance.layout.height
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class AzkarWidget : GlanceAppWidget() {
    override suspend fun provideGlance(context: Context, id: GlanceId) {
        provideContent {
            Column(
                modifier = GlanceModifier.fillMaxSize()
                    .background(ColorProvider(Color(0xE612332C)))
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("ذِكْرُ الله", style = TextStyle(color = ColorProvider(Color(0xFFD6B779)), fontSize = 12.sp))
                Spacer(GlanceModifier.height(8.dp))
                Text(
                    "سُبْحَانَ اللَّهِ وَبِحَمْدِهِ",
                    style = TextStyle(color = ColorProvider(Color.White), fontSize = 17.sp)
                )
                Spacer(GlanceModifier.height(6.dp))
                Text("افتح تطبيق أذكار لمتابعة وردك", style = TextStyle(color = ColorProvider(Color(0xFFD7E2DC)), fontSize = 10.sp))
            }
        }
    }
}
