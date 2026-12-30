package ai.bfb.azkar

import android.content.Context
import android.graphics.Typeface
import android.util.Base64
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontWeight
import ai.bfb.azkar.domain.settings.FontFamilyChoice
import ai.bfb.azkar.domain.widget.WidgetFontPreset
import java.io.File

/**
 * Offline font loader. The bundled Google Fonts files are stored as base64 assets
 * so the source remains text-safe in the repository; they are decoded once to app-private storage.
 */
internal object AzkarFonts {
    @Volatile private var readexFamily: FontFamily? = null
    @Volatile private var amiriFamily: FontFamily? = null
    @Volatile private var readexTypeface: Typeface? = null
    @Volatile private var amiriTypeface: Typeface? = null
    @Volatile private var ibmPlexFamily: FontFamily? = null
    @Volatile private var notoNaskhFamily: FontFamily? = null
    @Volatile private var notoKufiFamily: FontFamily? = null
    @Volatile private var readexTypefaceCache: Typeface? = null
    @Volatile private var ibmPlexTypefaceCache: Typeface? = null
    @Volatile private var notoNaskhTypefaceCache: Typeface? = null
    @Volatile private var notoKufiTypefaceCache: Typeface? = null

    fun readexPro(context: Context): FontFamily =
        readexFamily ?: synchronized(this) {
            readexFamily ?: FontFamily(readexTypeface(context)).also { readexFamily = it }
        }

    fun amiriQuran(context: Context): FontFamily =
        amiriFamily ?: synchronized(this) {
            amiriFamily ?: FontFamily(amiriQuranTypeface(context)).also { amiriFamily = it }
        }

    fun readexTypeface(context: Context): Typeface =
        readexTypeface ?: synchronized(this) {
            readexTypeface ?: Typeface.createFromFile(load(context, "fonts/readex-pro.ttf.base64", "readex-pro.ttf"))
                .also { readexTypeface = it }
        }

    fun amiriQuranTypeface(context: Context): Typeface =
        amiriTypeface ?: synchronized(this) {
            amiriTypeface ?: Typeface.createFromFile(load(context, "fonts/amiri-quran.ttf.base64", "amiri-quran.ttf"))
                .also { amiriTypeface = it }
        }

    fun ibmPlexTypeface(context: Context): Typeface =
        ibmPlexTypefaceCache ?: synchronized(this) {
            ibmPlexTypefaceCache ?: Typeface.createFromFile(load(context, "fonts/ibm-plex-arabic-regular.ttf.base64", "ibm-plex-arabic-regular.ttf"))
                .also { ibmPlexTypefaceCache = it }
        }

    fun readexTypefaceBundled(context: Context): Typeface =
        readexTypefaceCache ?: synchronized(this) {
            readexTypefaceCache ?: Typeface.createFromFile(load(context, "fonts/readex-pro.ttf.base64", "readex-pro.ttf"))
                .also { readexTypefaceCache = it }
        }

    fun notoNaskhTypeface(context: Context): Typeface =
        notoNaskhTypefaceCache ?: synchronized(this) {
            notoNaskhTypefaceCache ?: Typeface.createFromFile(load(context, "fonts/noto-naskh-arabic.ttf.base64", "noto-naskh-arabic.ttf"))
                .also { notoNaskhTypefaceCache = it }
        }

    fun notoKufiTypeface(context: Context): Typeface =
        notoKufiTypefaceCache ?: synchronized(this) {
            notoKufiTypefaceCache ?: Typeface.createFromFile(load(context, "fonts/noto-kufi-arabic.ttf.base64", "noto-kufi-arabic.ttf"))
                .also { notoKufiTypefaceCache = it }
        }

    fun widgetTypeface(context: Context, preset: String?): Typeface? = when (preset) {
        WidgetFontPreset.ARABIC_AMIRI_QURAN -> amiriQuranTypeface(context)
        WidgetFontPreset.ARABIC_IBM_PLEX, WidgetFontPreset.LATIN_IBM_PLEX -> ibmPlexTypeface(context)
        WidgetFontPreset.ARABIC_NOTO_NASKH -> notoNaskhTypeface(context)
        WidgetFontPreset.ARABIC_NOTO_KUFI -> notoKufiTypeface(context)
        WidgetFontPreset.ARABIC_READEX, WidgetFontPreset.LATIN_READEX -> readexTypefaceBundled(context)
        else -> null
    }

    fun widgetComposeFamily(context: Context, preset: String?): FontFamily? = when (preset) {
        WidgetFontPreset.ARABIC_AMIRI_QURAN -> amiriQuran(context)
        WidgetFontPreset.ARABIC_IBM_PLEX, WidgetFontPreset.LATIN_IBM_PLEX -> ibmPlexSansArabic(context)
        WidgetFontPreset.ARABIC_NOTO_NASKH -> notoNaskhArabic(context)
        WidgetFontPreset.ARABIC_NOTO_KUFI -> notoKufiArabic(context)
        WidgetFontPreset.ARABIC_READEX, WidgetFontPreset.LATIN_READEX -> readexPro(context)
        else -> null
    }

    fun ibmPlexSansArabic(context: Context): FontFamily =
        ibmPlexFamily ?: synchronized(this) {
            ibmPlexFamily ?: FontFamily(
                Font(load(context, "fonts/ibm-plex-arabic-regular.ttf.base64", "ibm-plex-arabic-regular.ttf"), FontWeight.Normal),
                Font(load(context, "fonts/ibm-plex-arabic-medium.ttf.base64", "ibm-plex-arabic-medium.ttf"), FontWeight.Medium),
                Font(load(context, "fonts/ibm-plex-arabic-semibold.ttf.base64", "ibm-plex-arabic-semibold.ttf"), FontWeight.SemiBold),
                Font(load(context, "fonts/ibm-plex-arabic-bold.ttf.base64", "ibm-plex-arabic-bold.ttf"), FontWeight.Bold)
            ).also { ibmPlexFamily = it }
        }

    fun notoNaskhArabic(context: Context): FontFamily =
        notoNaskhFamily ?: synchronized(this) {
            notoNaskhFamily ?: FontFamily(Typeface.createFromFile(load(context, "fonts/noto-naskh-arabic.ttf.base64", "noto-naskh-arabic.ttf")))
                .also { notoNaskhFamily = it }
        }

    fun notoKufiArabic(context: Context): FontFamily =
        notoKufiFamily ?: synchronized(this) {
            notoKufiFamily ?: FontFamily(Typeface.createFromFile(load(context, "fonts/noto-kufi-arabic.ttf.base64", "noto-kufi-arabic.ttf")))
                .also { notoKufiFamily = it }
        }

    fun forChoice(context: Context, choice: FontFamilyChoice): FontFamily = when (choice) {
        FontFamilyChoice.SYSTEM -> ibmPlexSansArabic(context)
        FontFamilyChoice.SANS -> readexPro(context)
        FontFamilyChoice.SERIF -> FontFamily.Serif
        FontFamilyChoice.MONOSPACE -> FontFamily.Monospace
        FontFamilyChoice.AMIRI_QURAN -> amiriQuran(context)
        FontFamilyChoice.IBM_PLEX_ARABIC -> ibmPlexSansArabic(context)
        FontFamilyChoice.NOTO_NASKH_ARABIC -> notoNaskhArabic(context)
        FontFamilyChoice.NOTO_KUFI_ARABIC -> notoKufiArabic(context)
    }

    private fun load(context: Context, assetName: String, fileName: String): File {
        val target = File(context.filesDir, fileName)
        if (target.isFile && target.length() > 0L) return target
        val encoded = context.assets.open(assetName).bufferedReader(Charsets.US_ASCII).use { it.readText() }
        val bytes = Base64.decode(encoded, Base64.DEFAULT)
        val temporary = File(context.filesDir, "$fileName.tmp")
        temporary.writeBytes(bytes)
        check(temporary.renameTo(target)) { "Unable to install offline font $fileName" }
        return target
    }
}
