package ai.bfb.azkar

import android.content.Context
import android.graphics.Typeface
import android.util.Base64
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontWeight
import ai.bfb.azkar.domain.settings.FontFamilyChoice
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
