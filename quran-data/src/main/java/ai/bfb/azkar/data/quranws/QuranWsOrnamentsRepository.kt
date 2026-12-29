package ai.bfb.azkar.data.quranws

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest

/**
 * Downloads the Quran.ws QVO ornament set once, verifies the pinned upstream release bytes,
 * and keeps it outside the strict page-package inventory so page verification remains unchanged.
 */
class QuranWsOrnamentsRepository(private val storageRoot: File) {
    /** Read only an already-installed, checksum-verified ornament package; never access the network. */
    fun readInstalledBytes(): ByteArray? {
        val directory = File(storageRoot, "ornaments-data-v0.7.0")
        val target = File(directory, "ornaments.qvo")
        if (!target.isFile) return null
        if (target.length() != ASSET_SIZE_BYTES.toLong()) {
            target.delete()
            return null
        }
        val bytes = runCatching { target.readBytes() }.getOrNull() ?: run {
            target.delete()
            return null
        }
        if (isVerified(bytes)) return bytes
        target.delete()
        return null
    }

    fun isInstalled(): Boolean = readInstalledBytes() != null

    suspend fun loadBytes(): ByteArray? = withContext(Dispatchers.IO) {
        synchronized(LOCK) {
            val directory = File(storageRoot, "ornaments-data-v0.7.0")
            val target = File(directory, "ornaments.qvo").canonicalFile
            require(target.path.startsWith(directory.canonicalFile.path + File.separator)) {
                "Ornament cache path escaped its storage directory."
            }
            if (target.isFile) {
                val cached = runCatching { target.readBytes() }.getOrNull()
                if (cached != null && isVerified(cached)) return@synchronized cached
                target.delete()
            }
            check(directory.exists() || directory.mkdirs()) { "Cannot create Quran ornament cache." }
            val temporary = File(directory, "ornaments.qvo.part")
            temporary.delete()
            val connection = (URL(ASSET_URL).openConnection() as HttpURLConnection).apply {
                connectTimeout = 15_000
                readTimeout = 45_000
                requestMethod = "GET"
                setRequestProperty("User-Agent", "Azkar-Android")
                setRequestProperty("Accept", "application/octet-stream")
            }
            try {
                connection.inputStream.use { input ->
                    temporary.outputStream().use { output ->
                        val buffer = ByteArray(16 * 1024)
                        var total = 0
                        while (true) {
                            val count = input.read(buffer)
                            if (count < 0) break
                            total += count
                            require(total <= ASSET_SIZE_BYTES) { "Quran ornament asset exceeds its pinned size." }
                            output.write(buffer, 0, count)
                        }
                    }
                }
            } catch (failure: Throwable) {
                temporary.delete()
                throw failure
            } finally {
                connection.disconnect()
            }
            val bytes = temporary.readBytes()
            if (!isVerified(bytes)) {
                temporary.delete()
                error("Quran ornament asset checksum or size mismatch.")
            }
            if (target.exists()) check(target.delete()) { "Cannot replace the old Quran ornament cache." }
            check(temporary.renameTo(target)) { "Cannot activate the verified Quran ornament asset." }
            bytes
        }
    }

    private fun isVerified(bytes: ByteArray): Boolean =
        bytes.size == ASSET_SIZE_BYTES && MessageDigest.getInstance("SHA-256")
            .digest(bytes).joinToString("") { "%02x".format(it) } == ASSET_SHA256

    private companion object {
        val LOCK = Any()
        const val ASSET_URL = "https://github.com/quran-ws/quran-engine/releases/download/data-v0.7.0/ornaments.qvo"
        const val ASSET_SIZE_BYTES = 1_242_834
        const val ASSET_SHA256 = "ce509302fb1d2da595e7fcb4ff3174c589b28d303c83a6a2a5d3ad173d9635c9"
    }
}
