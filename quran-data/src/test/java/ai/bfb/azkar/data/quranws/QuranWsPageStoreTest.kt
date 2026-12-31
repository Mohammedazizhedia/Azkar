package ai.bfb.azkar.data.quranws

import java.io.File
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.file.Files
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class QuranWsPageStoreTest {
    @Test
    fun readsPageWordSidecarAndLetterLayerTogether() {
        val root = Files.createTempDirectory("qvp-page-store").toFile()
        try {
            val page = qvpHeader("QVP1", QuranWsPageStore.HEADER_SIZE, 1)
            val letters = qvpHeader("QVL1", QuranWsPageStore.QVL_HEADER_SIZE, 1)
            val words = """{"1:1:1":{"rasm_uthmani":"بِسْمِ","qpc":"بِسْمِ"}}"""
                .toByteArray(Charsets.UTF_8)
            File(root, "001.qvp").writeBytes(page)
            File(root, "001.qvl").writeBytes(letters)
            File(root, "001.words.json").writeBytes(words)

            val assets = QuranWsPageStore(root, requireVerifiedManifest = false).readPageAssets(1)

            assertArrayEquals(page, assets.pageBytes)
            assertArrayEquals(words, assets.wordSidecarBytes)
            assertArrayEquals(letters, assets.letterLayerBytes)
        } finally {
            root.deleteRecursively()
        }
    }

    @Test
    fun refusesPageWhenItsWordSidecarIsMissing() {
        val root = Files.createTempDirectory("qvp-page-store-missing").toFile()
        try {
            File(root, "001.qvp").writeBytes(qvpHeader("QVP1", QuranWsPageStore.HEADER_SIZE, 1))
            File(root, "001.qvl").writeBytes(qvpHeader("QVL1", QuranWsPageStore.QVL_HEADER_SIZE, 1))

            val store = QuranWsPageStore(root, requireVerifiedManifest = false)

            assertThrows(IllegalArgumentException::class.java) { store.readPageAssets(1) }
        } finally {
            root.deleteRecursively()
        }
    }

    private fun qvpHeader(magic: String, size: Int, pageNumber: Int): ByteArray =
        ByteArray(size).apply {
            magic.toByteArray(Charsets.US_ASCII).copyInto(this)
            ByteBuffer.wrap(this).order(ByteOrder.LITTLE_ENDIAN).apply {
                putShort(4, 1.toShort())
                putShort(8, pageNumber.toShort())
            }
        }
}
