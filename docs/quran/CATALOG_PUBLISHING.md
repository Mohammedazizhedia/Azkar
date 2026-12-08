# Publishing the signed Quran catalog

This workflow publishes only the standalone Tanzil Quran-text package and its signed catalog. It never builds an Android APK and does not change the app version/build number.

## Required repository secret

Create a GitHub Actions repository secret named:

- `AZKAR_QURAN_CATALOG_PRIVATE_KEY_BASE64`

Its value must be the Base64 encoding of the Ed25519 private key in PKCS#8 DER format. The derived public key must exactly match `QURAN_CATALOG_PUBLIC_KEY_X509` in `androidApp/build.gradle.kts`.

This is a **separate catalog-signing key**, not the Android application-signing keystore. Never reuse `AZKAR_KEYSTORE_BASE64`, never commit the private key, and never paste it into a chat or source file. The publishing script verifies the key pair before writing the catalog.

If the matching private key is unavailable, do not guess or substitute another key. A new catalog key pair must be deliberately generated, the app's pinned public key updated, and a new verification run completed before publishing.

## Publish

1. Ensure the catalog signing secret is configured.
2. Open GitHub Actions → **Publish signed Quran content catalog (no APK)**.
3. Run it on `main` and set `publish_catalog=true`.
4. The workflow rebuilds the official Tanzil package, validates its embedded manifest, builds the catalog, signs the exact catalog bytes, verifies the signature against the pinned public key, and publishes the files to the dedicated `quran-content` branch.
5. Stable catalog URL after successful publication:

   `https://raw.githubusercontent.com/Mohammedazizhedia/Azkar/quran-content/catalog.json`

The package is served from the same branch. The app's download worker uses direct HTTPS URLs without following redirects.

## Safety

- The workflow is manual-only and explicitly gated by `publish_catalog=true`.
- It publishes no tafsir, translation, recitation, or Quran Foundation content.
- Quran Foundation resources that require Content Sync must not be placed in this branch.
- No Android APK is built or uploaded by this workflow.
- The Android app signing secrets are not read or changed.
