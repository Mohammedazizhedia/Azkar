package ai.bfb.azkar.data.quran

import java.util.Base64
import org.bouncycastle.asn1.x509.SubjectPublicKeyInfo
import org.bouncycastle.crypto.params.Ed25519PublicKeyParameters
import org.bouncycastle.crypto.signers.Ed25519Signer

/**
 * Verifies the detached Ed25519 signature over the exact catalog bytes.
 *
 * Uses Bouncy Castle's lightweight API because Android's built-in Ed25519
 * Signature provider is only available from API 33, while Azkar supports API 26.
 */
internal object QuranCatalogSignatureVerifier {
    fun verify(
        catalogBytes: ByteArray,
        signatureBase64: String,
        publicKeyX509Base64: String
    ): Boolean {
        val x509Bytes = Base64.getDecoder().decode(publicKeyX509Base64)
        val subjectPublicKeyInfo = SubjectPublicKeyInfo.getInstance(x509Bytes)
        require(subjectPublicKeyInfo.algorithm.algorithm.id == ED25519_OID) {
            "Pinned catalog key is not Ed25519"
        }
        val rawPublicKey = subjectPublicKeyInfo.publicKeyData.bytes
        require(rawPublicKey.size == Ed25519PublicKeyParameters.KEY_SIZE) {
            "Pinned Ed25519 public key has an invalid length"
        }

        val signature = Base64.getDecoder().decode(signatureBase64)
        require(signature.size == SIGNATURE_BYTES) { "Catalog signature has an invalid length" }

        val verifier = Ed25519Signer()
        verifier.init(false, Ed25519PublicKeyParameters(rawPublicKey, 0))
        verifier.update(catalogBytes, 0, catalogBytes.size)
        return verifier.verifySignature(signature)
    }

    private const val ED25519_OID = "1.3.101.112"
    private const val SIGNATURE_BYTES = 64
}
