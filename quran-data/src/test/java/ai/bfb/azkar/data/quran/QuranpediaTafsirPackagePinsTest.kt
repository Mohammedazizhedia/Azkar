package ai.bfb.azkar.data.quran

import org.junit.Assert.assertEquals
import org.junit.Test

class QuranpediaTafsirPackagePinsTest {
    @Test
    fun packagePinsMatchTheReviewedQuranpediaCatalog() {
        val expected = mapOf(
            TafsirOfflinePackageStore.QURANPEDIA_BAGHAWI_PACKAGE_ID to
                (4_432_901L to "93a44ae788a9124e49190fa6cb056c3c762e37471e2ce1e6dd84da4cba8ee214"),
            TafsirOfflinePackageStore.QURANPEDIA_SAADI_PACKAGE_ID to
                (3_681_092L to "147fdba757c6efaf1c28f5fc5a91e7a3a201b48cef68a80967f023f9e0e4e5da"),
            TafsirOfflinePackageStore.QURANPEDIA_TABARI_PACKAGE_ID to
                (9_724_577L to "38e29d2b8c38b23339c005c9c5c65ef7663afd3dc4f94230822463abd55c0971"),
            TafsirOfflinePackageStore.QURANPEDIA_IBN_KATHIR_PACKAGE_ID to
                (11_238_810L to "0f9bce38ecf0f08c127f60d78214caf7313a4c8975db58f58d52f7580015379a")
        )

        assertEquals(expected.keys, QuranpediaTafsirPackageDownloadWorker.PACKAGES.keys)
        expected.forEach { (packageId, pin) ->
            val actual = requireNotNull(QuranpediaTafsirPackageDownloadWorker.PACKAGES[packageId])
            assertEquals(pin.first, actual.sizeBytes)
            assertEquals(pin.second, actual.sha256)
            assertEquals(QuranpediaTafsirPackageDownloadWorker.TOTAL_AYAHS, actual.expectedAyahs)
        }
    }
}
