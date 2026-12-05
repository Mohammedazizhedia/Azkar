package ai.bfb.azkar

import android.content.Context
import android.graphics.Typeface
import android.util.Base64
import androidx.compose.ui.text.font.FontFamily
import java.io.File

/**
 * Offline font loader. The bundled Google Fonts files are stored as base64 assets
 * so the source remains text-safe in the repository; they are decoded once to app-private storage.
 */
internal object AzkarFonts {
    @Volatile private var readexFamily: FontFamily? = null
    @Volatile private var amiriFamily: FontFamily? = null

    fun readexPro(context: Context): FontFamily =
        readexFamily ?: synchronized(this) {
            readexFamily ?: load(context, "fonts/readex-pro.ttf.base64", "readex-pro.ttf")
                .let { FontFamily(Typeface.createFromFile(it)) }
                .also { readexFamily = it }
        }

    fun amiriQuran(context: Context): FontFamily =
        amiriFamily ?: synchronized(this) {
            amiriFamily ?: load(context, "fonts/amiri-quran.ttf.base64", "amiri-quran.ttf")
                .let { FontFamily(Typeface.createFromFile(it)) }
                .also { amiriFamily = it }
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
