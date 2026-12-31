package ai.bfb.azkar.quran.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * The single semantic icon catalog for the standalone Quran UI.
 *
 * Token values are stable IDs, not artwork. Replace the vector renderer here
 * without changing screen call sites or introducing another icon source.
 */
object QuranIcons {
    const val Mushaf = "mushaf"
    const val Wird = "wird"
    const val Khatmah = "khatmah"
    const val Hifz = "hifz"
    const val Murajaah = "murajaah"
    const val Tasmee = "tasmee"
    const val Tafsir = "tafsir"
    const val Audio = "audio"
    const val Downloads = "downloads"
    const val Topics = "topics"
    const val Library = "library"
    const val Settings = "settings"
    const val Statistics = "statistics"
    const val Translations = "translations"
    const val WordMeanings = "word-meanings"
    const val Calendar = "calendar"
    const val Recitations = "recitations"
    const val Review = "review"
    const val Back = "back"
    const val Next = "next"
    const val MushafSeal = "mushaf-seal"
    const val Check = "check"
}

/** Draws the catalog's crisp, theme-tinted vector artwork. */
@Composable
fun QuranVectorIcon(
    token: String,
    modifier: Modifier = Modifier,
    tint: androidx.compose.ui.graphics.Color,
    size: Dp = 28.dp
) {
    Canvas(modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val sw = this.size.minDimension * 0.075f
        fun pt(x: Float, y: Float) = Offset(w * x, h * y)
        fun line(x1: Float, y1: Float, x2: Float, y2: Float) {
            drawLine(tint, pt(x1, y1), pt(x2, y2), sw, cap = androidx.compose.ui.graphics.StrokeCap.Round)
        }
        fun circle(x: Float, y: Float, r: Float, filled: Boolean = false) {
            drawCircle(tint, this.size.minDimension * r, pt(x, y),
                style = if (filled) androidx.compose.ui.graphics.drawscope.Fill else Stroke(sw))
        }
        fun rect(l: Float, t: Float, r: Float, b: Float) {
            drawRect(tint, topLeft = pt(l, t), size = Size(w * (r-l), h * (b-t)), style = Stroke(sw))
        }
        fun path(vararg coordinates: Float, close: Boolean = false) {
            val p = Path().apply {
                coordinates.toList().chunked(2).forEachIndexed { index, v ->
                    if (v.size == 2) {
                        if (index == 0) moveTo(w * v[0], h * v[1])
                        else lineTo(w * v[0], h * v[1])
                    }
                }
                if (close) this.close()
            }
            drawPath(p, tint, style = Stroke(sw, cap = androidx.compose.ui.graphics.StrokeCap.Round,
                join = androidx.compose.ui.graphics.StrokeJoin.Round))
        }
        when (token) {
            QuranIcons.Mushaf, QuranIcons.Wird, QuranIcons.Tafsir, QuranIcons.Hifz -> {
                path(.12f,.22f, .46f,.28f, .46f,.82f, .12f,.75f, close = true)
                path(.54f,.28f, .88f,.22f, .88f,.75f, .54f,.82f, close = true)
                line(.5f,.27f,.5f,.83f)
                if (token == QuranIcons.Hifz) path(.68f,.32f,.78f,.32f,.78f,.58f,.73f,.53f,.68f,.58f,close=true)
                else {
                    line(.2f,.39f,.38f,.42f); line(.2f,.51f,.38f,.54f)
                    line(.62f,.42f,.8f,.39f); line(.62f,.54f,.8f,.51f)
                }
            }
            QuranIcons.Khatmah, QuranIcons.Review, QuranIcons.Murajaah -> {
                circle(.5f,.5f,.34f)
                path(.5f,.12f,.68f,.13f,.61f,.29f)
                path(.5f,.88f,.32f,.87f,.39f,.71f)
                if (token == QuranIcons.Murajaah) { line(.18f,.5f,.36f,.5f); line(.64f,.5f,.82f,.5f) }
            }
            QuranIcons.Tasmee, QuranIcons.Audio, QuranIcons.Recitations -> {
                if (token == QuranIcons.Tasmee) {
                    rect(.38f,.12f,.62f,.62f); circle(.5f,.35f,.23f)
                    path(.28f,.48f,.28f,.58f,.34f,.7f,.5f,.76f,.66f,.7f,.72f,.58f,.72f,.48f)
                    line(.5f,.76f,.5f,.9f); line(.36f,.9f,.64f,.9f)
                } else {
                    val xs = listOf(.18f,.3f,.42f,.54f,.66f,.78f)
                    val hs = listOf(.25f,.48f,.72f,.58f,.34f,.62f)
                    xs.zip(hs).forEach { (x, v) -> line(x,.5f-v/2,x,.5f+v/2) }
                }
            }
            QuranIcons.Downloads -> {
                line(.5f,.12f,.5f,.65f); path(.28f,.45f,.5f,.68f,.72f,.45f)
                path(.18f,.72f,.18f,.86f,.82f,.86f,.82f,.72f)
            }
            QuranIcons.Topics -> {
                circle(.5f,.2f,.12f); circle(.2f,.72f,.12f); circle(.8f,.72f,.12f)
                line(.44f,.3f,.26f,.61f); line(.56f,.3f,.74f,.61f); line(.32f,.72f,.68f,.72f)
            }
            QuranIcons.Library -> {
                rect(.16f,.2f,.38f,.82f); rect(.42f,.14f,.64f,.82f); rect(.68f,.25f,.84f,.82f)
                line(.21f,.35f,.33f,.35f); line(.47f,.3f,.59f,.3f); line(.72f,.4f,.8f,.4f)
            }
            QuranIcons.Settings -> {
                circle(.5f,.5f,.2f); circle(.5f,.5f,.08f)
                for (i in 0 until 8) {
                    val a = i * Math.PI / 4.0
                    val x1 = .5f + kotlin.math.cos(a).toFloat()*.27f
                    val y1 = .5f + kotlin.math.sin(a).toFloat()*.27f
                    val x2 = .5f + kotlin.math.cos(a).toFloat()*.39f
                    val y2 = .5f + kotlin.math.sin(a).toFloat()*.39f
                    line(x1,y1,x2,y2)
                }
            }
            QuranIcons.Statistics -> {
                line(.16f,.84f,.84f,.84f)
                rect(.22f,.55f,.36f,.84f); rect(.44f,.34f,.58f,.84f); rect(.66f,.16f,.8f,.84f)
            }
            QuranIcons.Translations -> {
                circle(.5f,.5f,.36f); line(.14f,.5f,.86f,.5f)
                path(.5f,.14f,.35f,.3f,.3f,.5f,.35f,.7f,.5f,.86f)
                path(.5f,.14f,.65f,.3f,.7f,.5f,.65f,.7f,.5f,.86f)
            }
            QuranIcons.WordMeanings -> {
                circle(.22f,.28f,.055f,true); line(.38f,.28f,.82f,.28f)
                circle(.22f,.5f,.055f,true); line(.38f,.5f,.76f,.5f)
                circle(.22f,.72f,.055f,true); line(.38f,.72f,.68f,.72f)
            }
            QuranIcons.Calendar -> {
                rect(.15f,.2f,.85f,.86f); line(.15f,.38f,.85f,.38f)
                line(.34f,.12f,.34f,.28f); line(.66f,.12f,.66f,.28f)
                line(.38f,.52f,.38f,.7f); line(.62f,.52f,.62f,.7f)
            }
            QuranIcons.Back -> path(.68f,.18f,.34f,.5f,.68f,.82f)
            QuranIcons.Check -> path(.18f,.52f,.41f,.74f,.83f,.25f)
            QuranIcons.Next -> path(.32f,.18f,.66f,.5f,.32f,.82f)
            QuranIcons.MushafSeal -> {
                path(.5f,.1f,.61f,.38f,.9f,.4f,.68f,.59f,.75f,.88f,.5f,.72f,
                    .25f,.88f,.32f,.59f,.1f,.4f,.39f,.38f,.5f,.1f)
            }
            else -> { circle(.5f,.5f,.34f); line(.3f,.5f,.7f,.5f) }
        }
    }
}


/** Shared RTL-friendly back action for every standalone Quran destination. */
@Composable
fun QuranBackAction(
    onClick: () -> Unit,
    tint: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier,
    label: String = "رجوع"
) {
    androidx.compose.material3.TextButton(onClick = onClick, modifier = modifier) {
        androidx.compose.foundation.layout.Row(
            verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
            horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(4.dp)
        ) {
            QuranVectorIcon(QuranIcons.Back, tint = tint, size = 16.dp)
            androidx.compose.material3.Text(label, color = tint)
        }
    }
}
