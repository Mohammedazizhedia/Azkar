package ai.bfb.azkar.data.quran

import java.security.SecureRandom
import java.util.Base64
import org.bouncycastle.crypto.params.Ed25519PrivateKeyParameters
import org.bouncycastle.crypto.signers.Ed25519Signer
import org.bouncycastle.crypto.util.SubjectPublicKeyInfoFactory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class QuranSignedCatalogClientTest {
    @Test
    fun parsesCatalogOnlyAfterValidPublisherSignature() {
        val payload = """{"schemaVersion":1,"packages":[]}""".toByteArray()
        val (publicKey, signature) = signed(payload)
        val client = QuranSignedCatalogClient(QuranCatalogTrustProvider { publicKey })

        assertEquals(emptyList<QuranDownloadCatalogItem>(), client.parse(payload, signature))
    }

    @Test
    fun rejectsCatalogWithInvalidSignatureBeforeParsing() {
        val payload = """{"schemaVersion":1,"packages":[]}""".toByteArray()
        val (publicKey, _) = signed(payload)
        val client = QuranSignedCatalogClient(QuranCatalogTrustProvider { publicKey })

        assertThrows(IllegalStateException::class.java) {
            client.parse(payload, Base64.getEncoder().encodeToString(ByteArray(64)))
        }
    }

    @Test
    fun rejectsInvalidCatalogUrlBeforeOpeningConnection() {
        val client = QuranSignedCatalogClient(QuranCatalogTrustProvider { "unused" }) {
            throw AssertionError("Connection must not be opened for an untrusted URL.")
        }

        assertThrows(IllegalArgumentException::class.java) {
            client.load("http://example.org/catalog.json")
        }
    }

    private fun signed(payload: ByteArray): Pair<String, String> {
        val privateKey = Ed25519PrivateKeyParameters(SecureRandom())
        val publicKeyInfo = SubjectPublicKeyInfoFactory.createSubjectPublicKeyInfo(
            privateKey.generatePublicKey()
        )
        val signer = Ed25519Signer().apply {
            init(true, privateKey)
            update(payload, 0, payload.size)
        }
        return Base64.getEncoder().encodeToString(publicKeyInfo.encoded) to
            Base64.getEncoder().encodeToString(signer.generateSignature())
    }
}
