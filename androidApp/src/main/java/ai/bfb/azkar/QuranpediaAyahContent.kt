package ai.bfb.azkar

import android.graphics.Bitmap
import android.net.Uri
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Official Quranpedia ayah embed. Content is fetched live from the publisher so corrections,
 * book metadata and attribution remain controlled by the source rather than a stale app copy.
 */
@Composable
internal fun QuranpediaAyahContent(
    surahNumber: Int,
    ayahNumber: Int,
    section: String,
    bookId: Int? = null,
    height: Dp = 360.dp,
    modifier: Modifier = Modifier
) {
    require(surahNumber in 1..114)
    require(ayahNumber > 0)
    require(section == "meanings" || section == "tafsir")

    val url = buildString {
        append("https://quranpedia.net/embed?surah=")
        append(surahNumber)
        append("&ayah=")
        append(ayahNumber)
        append("&type=")
        append(section)
        if (section == "tafsir" && bookId != null) {
            append("&book=")
            append(bookId)
        }
        append("&lock=1&theme=light&primary=D5B36A&bg=FFFFFF&size=100")
    }

    AndroidView(
        modifier = modifier.fillMaxWidth().height(height),
        factory = { context ->
            WebView(context).apply {
                settings.javaScriptEnabled = true
                settings.domStorageEnabled = true
                settings.loadsImagesAutomatically = true
                settings.allowFileAccess = false
                settings.allowContentAccess = false
                settings.setSupportZoom(false)
                settings.builtInZoomControls = false
                settings.displayZoomControls = false
                settings.javaScriptCanOpenWindowsAutomatically = false
                settings.setSupportMultipleWindows(false)
                webChromeClient = WebChromeClient()
                webViewClient = object : WebViewClient() {
                    override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest): Boolean {
                        val host = request.url.host.orEmpty().lowercase()
                        return host != "quranpedia.net" && host != "www.quranpedia.net" &&
                            host != "api.quranpedia.net"
                    }

                    override fun onPageStarted(view: WebView, url: String?, favicon: Bitmap?) {
                        super.onPageStarted(view, url, favicon)
                    }
                }
                setBackgroundColor(android.graphics.Color.WHITE)
                loadUrl(url)
            }
        },
        update = { webView ->
            if (webView.url != url) webView.loadUrl(url)
        },
        onRelease = { webView ->
            webView.stopLoading()
            webView.loadUrl("about:blank")
            webView.removeAllViews()
            webView.destroy()
        }
    )
}
