package ai.bfb.azkar.data.quran

import java.util.Base64
import java.security.SecureRandom
import org.bouncycastle.crypto.params.Ed25519PrivateKeyParameters
import org.bouncycastle.crypto.signers.Ed25519Signer
import org.bouncycastle.crypto.util.SubjectPublicKeyInfoFactory
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class QuranCatalogSignatureVerifierTest {
    @Test
    fun verifiesExactCatalogBytesWithEd25519() {
        val payload = """{"schemaVersion":1,"packages":[]}""".toByteArray()
        val (publicKey, signature) = signed(payload)

        assertTrue(
            QuranCatalogSignatureVerifier.verify(
                catalogBytes = payload,
                signatureBase64 = signature,
                publicKeyX509Base64 = publicKey
            )
        )
    }

    @Test
    fun rejectsPayloadChangedAfterSigning() {
        val payload = """{"schemaVersion":1,"packages":[]}""".toByteArray()
        val (publicKey, signature) = signed(payload)

        assertFalse(
            QuranCatalogSignatureVerifier.verify(
                catalogBytes = """{"schemaVersion":1,"packages":[{}]}""".toByteArray(),
                signatureBase64 = signature,
                publicKeyX509Base64 = publicKey
            )
        )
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
