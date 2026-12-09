# Publishing the signed Quran content catalog

The manual publisher builds and signs one catalog containing:
- The standalone Tanzil Uthmani Hafs Quran-text package, hosted on the `quran-content` branch.
- The pinned Quran.ws/KFGQPC Madinah Hafs page archive (`data-v0.7.0`), served from its immutable upstream GitHub release URL after full archive verification.

The workflow never builds an Android APK or changes the app version/build number.

## Required repository secret

Create a GitHub Actions repository secret named:

- `AZKAR_QURAN_CATALOG_PRIVATE_KEY_BASE64`

Its value must be the Base64 encoding of the Ed25519 private key in PKCS#8 DER format. The derived public key must exactly match `QURAN_CATALOG_PUBLIC_KEY_X509` in `androidApp/build.gradle.kts`.

This is a **separate catalog-signing key**, not the Android application-signing keystore. Never reuse `AZKAR_KEYSTORE_BASE64`, never commit the private key, and never paste it into chat or source code. The publisher verifies the key pair before writing the catalog.

If the matching private key is unavailable, do not guess or substitute another key. The catalog key pair and Android-pinned public key must be deliberately rotated together, followed by verification.

## Publish

1. Ensure the dedicated catalog-signing secret is configured in GitHub repository settings.
2. Open GitHub Actions → **Publish signed Quran content catalog (no APK)**.
3. Run it on `main` and set `publish_catalog=true`.
4. The workflow rebuilds and validates the Tanzil package, downloads the pinned Quran.ws archive, and runs the full 604-page/internal-manifest/sidecar integrity verifier.
5. The catalog builder independently checks the Quran.ws archive's exact pinned size and SHA-256 before including its metadata.
6. It signs the exact catalog bytes with Ed25519, verifies the signature against the public key pinned in Android, and publishes the catalog and Tanzil ZIP to the dedicated `quran-content` branch.

Stable catalog URL after a successful publication:

`https://raw.githubusercontent.com/Mohammedazizhedia/Azkar/quran-content/catalog.json`

The Quran.ws archive is not copied or re-hosted by Azkar; the signed catalog points to the immutable upstream release URL:
`https://github.com/quran-ws/quran-engine/releases/download/data-v0.7.0/quran-engine-pages-hafs-kfgqpc.tar.gz`.

## In-app use

In Azkar, open the Quran reader → Download Center → paste the stable catalog URL into **رابط الكتالوج الموقّع HTTPS** → press **تحديث**. After the signature is verified, the catalog will list both the Quran text package and the separate Madinah pages package. Choose **تنزيل صفحات المصحف** for the page-faithful Mushaf.

## Safety

- The workflow is manual-only and explicitly gated by `publish_catalog=true`.
- The QVP archive is accepted only when its immutable version, exact byte size, SHA-256, page inventory and internal file hashes pass verification.
- No Quran Foundation Content Sync data, tafsir, translation or recitation is included.
- No Android APK is built or uploaded by this workflow.
- Android application-signing secrets are not read or changed.
