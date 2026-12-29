package ai.bfb.azkar.data.quran

/** Transient HTTP responses should be retried; other 4xx responses are permanent. */
internal fun shouldRetryQuranDownloadHttpStatus(statusCode: Int): Boolean =
    statusCode == 408 || statusCode == 425 || statusCode == 429 || statusCode in 500..599
