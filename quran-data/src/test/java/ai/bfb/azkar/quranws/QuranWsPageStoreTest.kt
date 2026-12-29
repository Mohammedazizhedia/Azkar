package ai.bfb.azkar.quranws

import ai.bfb.azkar.data.quranws.QuranWsPageStore
import java.io.File
import java.nio.ByteBuffer
import java.nio.ByteOrder
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class QuranWsPageStoreTest {
    @get:Rule
    val temporaryFolder = TemporaryFolder()

    @Test
    fun readsOnlyTheRequestedPageWithMatchingQvpHeader() {
        val root = temporaryFolder.newFolder("installed-pages")
        val bytes = qvpHeader(pageNumber = 1)
        File(root, "001.qvp").writeBytes(bytes)

        assertArrayEquals(bytes, QuranWsPageStore(root, requireVerifiedManifest = false).readPageBytes(1))
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsPageOutside604PageEdition() {
        QuranWsPageStore(temporaryFolder.newFolder("empty")).readPageBytes(605)
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsFileWhoseEmbeddedPageNumberDoesNotMatchItsName() {
        val root = temporaryFolder.newFolder("mismatched-page")
        File(root, "001.qvp").writeBytes(qvpHeader(pageNumber = 2))
        QuranWsPageStore(root, requireVerifiedManifest = false).readPageBytes(1)
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsInvalidQvpMagic() {
        val root = temporaryFolder.newFolder("invalid-magic")
        File(root, "001.qvp").writeBytes(ByteArray(QuranWsPageStore.HEADER_SIZE))
        QuranWsPageStore(root, requireVerifiedManifest = false).readPageBytes(1)
    }

    @Test(expected = IllegalArgumentException::class)
    fun requiresInstalledManifestByDefault() {
        QuranWsPageStore(temporaryFolder.newFolder("missing-manifest"))
    }

    @Test
    fun qvpFormatVersionIsPinnedToOne() {
        assertEquals(1, QuranWsPageStore.QVP_FORMAT_VERSION)
    }

    private fun qvpHeader(pageNumber: Int): ByteArray =
        ByteBuffer.allocate(QuranWsPageStore.HEADER_SIZE)
            .order(ByteOrder.LITTLE_ENDIAN)
            .apply {
                put(byteArrayOf('Q'.code.toByte(), 'V'.code.toByte(), 'P'.code.toByte(), '1'.code.toByte()))
                putShort(4, 1.toShort())
                putShort(6, 100.toShort())
                putShort(8, pageNumber.toShort())
            }
            .array()
}
