package ai.bfb.azkar.quranws

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import ws.quran.qvp.QvpPage
import ws.quran.qvp.QvpPageView

/**
 * Hosts the Quran.ws native vector page renderer inside Compose.
 *
 * The caller owns page-byte loading, integrity verification and package lifecycle. This view
 * only owns the decoded native page handle and releases it when the input page changes or leaves
 * composition. Do not pass unverified network bytes to this composable.
 */
@Composable
fun QuranWsPageSurface(
    pageBytes: ByteArray,
    modifier: Modifier = Modifier,
    onWordTap: ((wordKey: String) -> Unit)? = null,
    onPageSwipe: ((delta: Int) -> Unit)? = null
) {
    val page = remember(pageBytes) { QvpPage(pageBytes) }
    val viewRef = remember { mutableStateOf<QvpPageView?>(null) }
    val latestOnWordTap = rememberUpdatedState(onWordTap)
    val latestOnPageSwipe = rememberUpdatedState(onPageSwipe)

    AndroidView(
        modifier = modifier,
        factory = { context ->
            QvpPageView(context).also { view ->
                viewRef.value = view
                view.page = page
                view.onWordTap = { word, _ -> latestOnWordTap.value?.invoke(word.wordKey) }
            view.onSwipe = { delta -> latestOnPageSwipe.value?.invoke(delta) }
                view.onSwipe = { delta -> latestOnPageSwipe.value?.invoke(delta) }
            }
        },
        update = { view ->
            if (view.page !== page) view.page = page
            view.onWordTap = { word, _ -> latestOnWordTap.value?.invoke(word.text) }
        }
    )

    DisposableEffect(page) {
        onDispose {
            viewRef.value?.let { view ->
                if (view.page === page) view.page = null
            }
            if (viewRef.value?.page !== page) page.close()
            viewRef.value = null
        }
    }
}
