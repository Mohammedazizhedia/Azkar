package ai.bfb.azkar.data.quran

import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Test
import java.io.ByteArrayInputStream
import java.io.File
import java.net.HttpURLConnection
import java.net.URL

class PinnedHttpFileDownloadTest {
    private val url = "https://trusted.example/package.zip"
    private val complete = "0123456789".toByteArray()

    @Test
    fun appendsOnlyAValidatedPartialContentRange() = runBlocking {
        val target = tempFile()
        try {
            target.writeBytes(complete.copyOfRange(0, 4))
            val connection = FakeConnection(
                status = HttpURLConnection.HTTP_PARTIAL,
                body = complete.copyOfRange(4, complete.size),
                headers = mapOf("Content-Range" to "bytes 4-9/10")
            )

            PinnedHttpFileDownload.download(
                url = url,
                target = target,
                expectedBytes = 10,
                maxBytes = 10,
                connectTimeoutMs = 1_000,
                readTimeoutMs = 1_000,
                trustedHosts = setOf("trusted.example"),
                isStopped = { false },
                onProgress = {},
                connectionFactory = { connection }
            )

            assertEquals("bytes=4-", connection.requestHeaders["Range"])
            assertArrayEquals(complete, target.readBytes())
        } finally {
            target.delete()
        }
    }

    @Test
    fun restartsFromZeroWhenServerIgnoresRange() = runBlocking {
        val target = tempFile()
        try {
            target.writeBytes("stale".toByteArray())
            val connection = FakeConnection(
                status = HttpURLConnection.HTTP_OK,
                body = complete
            )

            PinnedHttpFileDownload.download(
                url = url,
                target = target,
                expectedBytes = 10,
                maxBytes = 10,
                connectTimeoutMs = 1_000,
                readTimeoutMs = 1_000,
                trustedHosts = setOf("trusted.example"),
                isStopped = { false },
                onProgress = {},
                connectionFactory = { connection }
            )

            assertEquals("bytes=5-", connection.requestHeaders["Range"])
            assertArrayEquals(complete, target.readBytes())
        } finally {
            target.delete()
        }
    }

    private fun tempFile(): File = File.createTempFile("pinned-download-", ".part")

    private class FakeConnection(
        private val status: Int,
        private val body: ByteArray,
        private val headers: Map<String, String> = emptyMap()
    ) : HttpURLConnection(URL("https://trusted.example/package.zip")) {
        val requestHeaders = mutableMapOf<String, String>()

        override fun connect() {
            connected = true
        }

        override fun disconnect() {
            connected = false
        }

        override fun usingProxy(): Boolean = false

        override fun getResponseCode(): Int = status

        override fun getHeaderField(name: String): String? = headers[name]

        override fun getContentLengthLong(): Long = body.size.toLong()

        override fun getInputStream() = ByteArrayInputStream(body)

        override fun setRequestProperty(key: String, value: String) {
            requestHeaders[key] = value
        }
    }
}
