package ai.bfb.azkar.data.quran

/**
 * Azkar host adapter for the pinned Quran catalog publisher key.
 * Keep the matching private signing key outside this repository.
 */
object QuranCatalogTrust : QuranCatalogTrustProvider {
    private const val PUBLIC_KEY_X509_BASE64 =
        "MCowBQYDK2VwAyEAQwz5zTEhGNYF17xskvsN+bKYJtlBOa+d5nTOfhq197Q="

    override fun publicKeyX509Base64(): String = PUBLIC_KEY_X509_BASE64
}
