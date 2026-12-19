package ai.bfb.azkar.data.quranws

import java.io.IOException

/** Only transport failures are retried; invalid signatures, schemas and package metadata fail closed. */
internal fun shouldRetryQuranCatalogFailure(failure: Throwable): Boolean =
    failure is IOException
