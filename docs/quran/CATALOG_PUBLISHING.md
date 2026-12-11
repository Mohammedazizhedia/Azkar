# Publishing the signed Quran content catalog

The manual publisher builds and signs one catalog containing:
- The standalone Tanzil Uthmani Hafs Quran-text package, hosted on the `quran-content` branch.
- The pinned Quran.ws/KFGQPC Madinah Hafs page archive (`data-v0.7.0`), served from its immutable upstream GitHub release URL after full archive verification.

The workflow never builds an Android APK or changes the app version/build number.

## Current publication record — 2026-12-11

- Latest successful signed publication: Actions run [#48434660875](https://github.com/Mohammedazizhedia/Azkar/actions/runs/48434660875).
- Published branch: `quran-content` (content-only branch; do not merge into Android source).
- Published files: `catalog.json`, `catalog.json.sig`, `catalog.json.sha256`, `tanzil-hafs-uthmani-v1_1.zip`.
- Stable URL: [signed Quran catalog](https://raw.githubusercontent.com/Mohammedazizhedia/Azkar/quran-content/catalog.json).
- Catalog version 1.2 lists Tanzil Hafs/Uthmani v1.1 and Quran.ws/KFGQPC `data-v0.7.0` Madinah pages (604 pages); the Madinah archive remains hosted at the immutable upstream release URL.
- Dedicated Ed25519 catalog key rotation is merged in PR #85. Its public key is pinned in Android; the private key remains only in the GitHub Actions secret.
- Publication success does not prove that a device has downloaded, installed or read either package offline. Those remain app/device acceptance gates.

---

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


## Catalog signing key rotation — 2026-12-10

The previous repository setup did not include `AZKAR_QURAN_CATALOG_PRIVATE_KEY_BASE64`. A new dedicated Ed25519 key pair was generated for catalog signing. The Android-pinned public key is now expected to be:

- X.509 DER Base64: `MCowBQYDK2VwAyEAQwz5zTEhGNYF17xskvsN+bKYJtlBOa+d5nTOfhq197Q=`
- Public-key DER SHA-256: `429911e81b661f049ae7058e6de90fe977f796d91e08c8b8be52afa20c5d2260`

Add the matching PKCS#8 DER Base64 private key as the GitHub Actions repository secret `AZKAR_QURAN_CATALOG_PRIVATE_KEY_BASE64`. Keep the private key out of the repository and chat. This key is independent of all `AZKAR_KEYSTORE_*` Android signing secrets. The new public key must be merged and CI-verified before running the publisher workflow.
