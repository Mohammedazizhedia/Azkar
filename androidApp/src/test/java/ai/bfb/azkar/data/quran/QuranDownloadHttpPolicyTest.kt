package ai.bfb.azkar.data.quran

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class QuranDownloadHttpPolicyTest {
    @Test
    fun retriesTransientHttpResponses() {
        listOf(408, 425, 429, 500, 502, 503, 599).forEach { status ->
            assertTrue("Expected HTTP $status to be retried", shouldRetryQuranDownloadHttpStatus(status))
        }
    }

    @Test
    fun doesNotRetryPermanentOrInvalidHttpStatuses() {
        listOf(200, 206, 301, 400, 401, 403, 404, 422, 499, 600).forEach { status ->
            assertFalse("Expected HTTP $status not to be retried", shouldRetryQuranDownloadHttpStatus(status))
        }
    }
}
