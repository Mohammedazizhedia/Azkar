package ai.bfb.azkar.data.quran

import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL

/**
 * Resumable download for immutable, SHA-pinned package URLs.
 *
 * A .part file is retained on transient I/O failures. Every completed file must still pass
 * the caller's pinned SHA-256 check before it can be installed.
 */
internal object PinnedHttpFileDownload {
    suspend fun download(
        url: String,
        target: File,
        expectedBytes: Long,
        maxBytes: Long,
        connectTimeoutMs: Int,
        readTimeoutMs: Int,
        trustedHosts: Set<String>,
        isStopped: () -> Boolean,
        onProgress: suspend (Long) -> Unit,
        connectionFactory: (URL) -> HttpURLConnection = { it.openConnection() as HttpURLConnection }
    ) {
        require(expectedBytes in 1..maxBytes) { "Invalid pinned download size." }
        var existingBytes = target.takeIf { it.isFile }?.length() ?: 0L
        if (existingBytes > expectedBytes) {
            check(target.delete()) { "Unable to discard an oversized partial download." }
            existingBytes = 0L
        }
        if (existingBytes == expectedBytes) {
            onProgress(existingBytes)
            return
        }

        val connection = connectionFactory(URL(url)).apply {
            requestMethod = "GET"
            connectTimeout = connectTimeoutMs
            readTimeout = readTimeoutMs
            instanceFollowRedirects = true
            setRequestProperty("Accept", "application/zip, application/octet-stream")
            setRequestProperty("User-Agent", "Azkar-Android")
            if (existingBytes > 0L) setRequestProperty("Range", "bytes=$existingBytes-")
        }

        try {
            connection.connect()
            check(connection.url.protocol == "https" && connection.url.host in trustedHosts) {
                "Package download redirected to an untrusted host."
            }
            val status = connection.responseCode
            if (status == 429 || status in 500..599) {
                throw IOException("Temporary package server response: HTTP $status.")
            }
            if (status == 416) {
                if (existingBytes == expectedBytes) return
                check(target.delete() || !target.exists()) { "Unable to reset an invalid partial download." }
                throw IOException("Server rejected the partial range; retrying from the beginning.")
            }
            check(status == HttpURLConnection.HTTP_OK || status == HttpURLConnection.HTTP_PARTIAL) {
                "Package download failed: HTTP $status."
            }

            val append = status == HttpURLConnection.HTTP_PARTIAL
            if (append) {
                val range = connection.getHeaderField("Content-Range")
                    ?: error("Partial package response omitted Content-Range.")
                val match = CONTENT_RANGE.matchEntire(range)
                    ?: error("Partial package response has an invalid Content-Range.")
                val start = match.groupValues[1].toLong()
                val end = match.groupValues[2].toLong()
                val total = match.groupValues[3].toLong()
                require(start == existingBytes && total == expectedBytes && end >= start && end < total) {
                    "Partial package response does not match the requested byte range."
                }
                val expectedChunk = end - start + 1L
                if (connection.contentLengthLong >= 0L) {
                    require(connection.contentLengthLong == expectedChunk) {
                        "Partial package response length does not match Content-Range."
                    }
                }
            } else if (connection.contentLengthLong > maxBytes) {
                error("Package download exceeds the maximum supported size.")
            }

            val startingBytes = if (append) existingBytes else 0L
            var received = startingBytes
            connection.inputStream.use { input ->
                FileOutputStream(target, append).use { output ->
                    val buffer = ByteArray(DEFAULT_BUFFER_SIZE)
                    while (true) {
                        if (isStopped()) throw IOException("Package download was stopped.")
                        val count = input.read(buffer)
                        if (count < 0) break
                        received += count
                        require(received <= expectedBytes && received <= maxBytes) {
                            "Package download exceeds its pinned size."
                        }
                        output.write(buffer, 0, count)
                        onProgress(received)
                    }
                    output.fd.sync()
                }
            }
            if (target.length() != expectedBytes) {
                throw IOException("Package download is incomplete; preserving the partial file for retry.")
            }
        } finally {
            connection.disconnect()
        }
    }

    private val CONTENT_RANGE = Regex("^bytes ([0-9]+)-([0-9]+)/([0-9]+)$")
}
