# Quran content sources and licensing

**Last reviewed:** 2026-12-08

## Tanzil Quran text

- Source: https://tanzil.net
- License: Creative Commons Attribution 3.0 — https://creativecommons.org/licenses/by/3.0/
- Current app package: Tanzil Uthmani, Hafs an Asim, source version 1.1.
- Distribution rule: preserve the Quran text verbatim and include source attribution and license notice. Do not normalize, rewrite, or merge text.
- The standalone catalog parser and installer allowlist this exact source/license/riwaya and compare it with the embedded package manifest.

## Madinah Mushaf — King Fahd Glorious Quran Printing Complex

- Official source page: https://qurancomplex.gov.sa/mushaf-printing
- Official vector archive: https://qurancomplex.gov.sa/files/downloads/1441-mushaf-hafs-ai.zip
- Official page describes the archive as approximately 423.3 MB and states that the digital material may be used free of charge in software, websites, educational programs, and digital publishing.
- Official archive SHA-256 shown on the source page: C2FA8D93A7C4F689B58EB32756E1AE56CD1B7CE4826F63E09723BE8B092224FB.
- Status: software-use permission verified. The 604-page raster package, page order/dimensions QA, attribution file, package manifest, and reader integration are not yet complete.

## QuranEnc translations

- Rights page: https://quranenc.com/en/home/terms
- Translation content may be redistributed only under the conditions stated by QuranEnc and any edition-specific restrictions.
- Preserve translation text without modification; include source attribution, translator/edition, version, and required transcript/metadata; report corrections and keep the edition updated.
- Treat each translation edition independently. Do not assume these terms grant rights to tafsir content.

## Quran Foundation content

- Developer terms: https://api-docs.quran.foundation/docs/terms
- Content Sync documentation: https://api-docs.quran.foundation/docs/content-sync
- Do not distribute Content Sync resources as standalone ZIP packages or re-host them.
- For resources covered by Content Sync, use the authenticated Content Sync API and refresh at least every seven days when connectivity is available.
- Keep OAuth client secrets on a backend relay, never in the Android APK.
- Recitation audio allowed for offline use must remain in the app's private storage, must not be exported, must be credited to Quran Foundation and the reciter, and must be removed if the resource is removed or its URL changes.
- Use the current authenticated API. Legacy unauthenticated endpoints were scheduled for deprecation on 2026-12-01.
- Required before integration: active developer-console access, client credentials, and a deployed backend relay endpoint.

## Tafsir and tajweed

- No specific tafsir edition has been approved for standalone redistribution.
- Tajweed/word-by-word content from Quran Foundation must follow Content Sync rules when available.
- Keep these categories unavailable until exact source, edition, rights, metadata, and update behavior are verified.

## Current app behavior

- The signed catalog currently enables only the verified Tanzil Quran-text package.
- Optional categories remain gated; no placeholder or unlicensed download buttons are presented.
- A successful CI build does not mean a live catalog, production package host, or licensed optional content is available.
