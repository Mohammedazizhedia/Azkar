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


## quran-ws Hafs reader component — 2026-12-09

- Runtime dependency: `ws.quran:quran-text:0.1.0`, from https://github.com/quran-ws/quran-text (upstream repository snapshot inspected at commit `c3b19838f0c46adc09be0b6a2c7db337052993a5`).
- The quran-ws project's code/data work is published under CC BY 4.0; its README explicitly says the underlying Quran text remains under KFGQPC terms. These licences must not be conflated.
- Hafs text provenance recorded by quran-ws: `UthmanicHafs-v-3.0.zip :: UthmanicHafs-v-3.0.docx`, SHA-256 `cdec7341b7c684e7b8dd469c4b68988914d2784e924c7e6cbb9cb4b57c24f013`.
- The bundled font is separately identified as KFGQPC HAFS Uthmanic Script v3.0, with per-font SHA-256 `5c47602425fb4190327ab9e1a2e8ed2f53dceaf595d8ccc29ac32b8b209ad398`. KFGQPC's published ZIP SHA-256 `DB6329E457B912E012160EC1EAA5CF15BD2116F47EA0F466A6C8951EA5F95C29` is a different artifact digest.
- The app verifies the font bytes against the per-font digest before loading it. The notice is shipped at `androidApp/src/main/assets/licenses/QURAN_WS_QURAN_TEXT_NOTICE.txt`.
- Page boundary data is from the v3.0 Hafs source; the quran-ws line layer is explicitly reconstructed from source document structure and checked against the 2022 KFGQPC layout CSV. Do not describe the line layer as raw printed-line offsets from v3.0.
- This is a text-based page reader, not official page scans/vector artwork. Visual equivalence to all printed pages remains unverified.
