package ai.bfb.azkar.data.quranws

import java.io.IOException
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class QuranWsMadinahPagesDownloadWorkerTest {
    @Test
    fun retriesTransportFailures() {
        assertTrue(shouldRetryQuranCatalogFailure(IOException("connection reset")))
    }

    @Test
    fun doesNotRetryInvalidSignedCatalogOrMetadata() {
        assertFalse(shouldRetryQuranCatalogFailure(IllegalStateException("invalid signature")))
        assertFalse(shouldRetryQuranCatalogFailure(IllegalArgumentException("unsupported schema")))
    }
}
