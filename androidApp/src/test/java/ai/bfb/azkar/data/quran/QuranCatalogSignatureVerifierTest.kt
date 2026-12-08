package ai.bfb.azkar.data.quran

import java.util.Base64
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class QuranCatalogSignatureVerifierTest {
    @Test
    fun verifiesRfc8032Ed25519EmptyMessageVector() {
        val rawPublicKey = hex("d75a980182b10ab7d54bfed3c964073a0ee172f3daa62325af021a68f707511a")
        val x509PublicKey = hex("302a300506032b6570032100") + rawPublicKey
        val signature = hex(
            "e5564300c360ac729086e2cc806e828a84877f1eb8e5d974d873e06522490155" +
                "5fb8821590a33bacc61e39701cf9b46bd25bf5f0595bbe24655141438e7a100b"
        )

        assertTrue(
            QuranCatalogSignatureVerifier.verify(
                catalogBytes = byteArrayOf(),
                signatureBase64 = Base64.getEncoder().encodeToString(signature),
                publicKeyX509Base64 = Base64.getEncoder().encodeToString(x509PublicKey)
            )
        )
    }

    @Test
    fun rejectsSignatureForDifferentCatalogBytes() {
        val rawPublicKey = hex("d75a980182b10ab7d54bfed3c964073a0ee172f3daa62325af021a68f707511a")
        val x509PublicKey = hex("302a300506032b6570032100") + rawPublicKey
        val signature = hex(
            "e5564300c360ac729086e2cc806e828a84877f1eb8e5d974d873e06522490155" +
                "5fb8821590a33bacc61e39701cf9b46bd25bf5f0595bbe24655141438e7a100b"
        )

        assertFalse(
            QuranCatalogSignatureVerifier.verify(
                catalogBytes = "changed".toByteArray(),
                signatureBase64 = Base64.getEncoder().encodeToString(signature),
                publicKeyX509Base64 = Base64.getEncoder().encodeToString(x509PublicKey)
            )
        )
    }

    private fun hex(value: String): ByteArray =
        value.chunked(2).map { it.toInt(16).toByte() }.toByteArray()
}
