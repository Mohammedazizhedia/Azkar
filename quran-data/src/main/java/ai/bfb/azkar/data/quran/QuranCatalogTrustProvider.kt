package ai.bfb.azkar.data.quran

/**
 * Supplies the publisher trust anchor from the application host.
 * The reusable data module never owns or reads an application's BuildConfig.
 */
fun interface QuranCatalogTrustProvider {
    fun publicKeyX509Base64(): String
}
