# Quran.ws Madinah page package installer

**Date:** 2026-12-09  
**Implementation branch:** `fix/quran-ws-installer-pr68-clean-base-2026-12-09`  
**Pull request:** #69, targeting `main` after PR #67 was merged.

## Package identity

- Upstream: `quran-ws/quran-engine`
- Release: `data-v0.7.0`
- Archive: `quran-engine-pages-hafs-kfgqpc.tar.gz`
- Expected size: `51,834,293` bytes
- Expected SHA-256: `ea87660242ebdbffa9aad5014d3b055536df60f4472f9630dd196bc5cd9e0a04`
- Format: gzip-compressed TAR; root folder `quran-engine-pages-hafs-kfgqpc/`
- Page format: QVP1, format version 1, 604 numbered page files.

## Installer behavior in PR #69

`QuranWsMadinahPagesInstaller` is a separate installer. It does not call or modify the Tanzil `quran_text` ZIP installer.

1. Requires the signed catalog's expected byte count and SHA-256 as inputs; rejects the file before opening the TAR if either differs.
2. Streams TAR.GZ through Apache Commons Compress. It rejects absolute paths, parent traversal, backslashes, links, sparse entries, non-regular entries, duplicate paths, unexpected archive roots, and oversized members/expansion.
3. Extracts to a sibling staging directory, never directly to the active package directory.
4. Requires `VERSION.json` and `NOTICE.txt`; checks package identity, QVP format version, 604 pages, 114 surah-name assets, exact payload inventory, and every internal SHA-256 in the manifest.
5. Requires 604 page files, 604 word sidecars, 114 numbered surah-name QVP files, 114 numbered SVG files, and the required atlas/surah-name assets.
6. Checks the full 64-byte staged page header for QVP1 magic, version 1 and embedded page number, matching the page store's minimum header requirement.
7. Activates the verified directory through staged directory renames, keeping a rollback copy of the previous install until activation succeeds. The two-rename swap has a brief unavailable interval; it is rollback-safe, not a single filesystem-atomic exchange.

The installer keeps the source archive's `VERSION.json` and `NOTICE.txt` in the installed root. `QuranWsPageStore` reads the numbered `NNN.qvp` files from this root.

## Test coverage

A synthetic TAR.GZ test fixture exercises successful installation of the complete 604-page inventory and rejection when the publisher digest is wrong. The earlier stacked PR #68 exposed a missing method-closing brace and an undefined QVP header-size constant in the installer. Both are corrected in PR #69; its exact-head CI must pass before merge.

## Remaining integration gates

- Wire a dedicated `madinah_pages` catalog item and download worker. The current worker explicitly accepts only `quran_text`; do not loosen that restriction or pass this TAR.GZ to the ZIP installer.
- Restrict HTTP redirects to HTTPS and the expected GitHub release asset host(s); the catalog signature, package ID, version, size and SHA must all match the pinned page package.
- Parse each QVP `wordKey` as `surah:ayah:wordWithinAyah`; its final component is an ayah-local 1-based index, not a global word ID. Resolve it through `Mushaf.hafs().word(surah, ayah, index).number` to obtain quran-text's shared cross-riwayah word number. The adapter methods `sharedWordNumber` and `verifyPageWordSidecar` now map keys and require exact equality between a page sidecar's key set and the numbered word identities assigned to that page by `Mushaf.hafs()`; tests cover a generated page-1 sidecar and wrong-page rejection. The real 604 sidecars still need to be run through this verifier in CI/device integration before enabling tap navigation; mismatches must be rejected, never guessed.
- Connect verified page bytes to `QuranWsPageSurface` and the existing reader navigation state. Preserve bookmarks, page progress and Daily Plan deep links.
- Keep Tanzil text and Quran.ws page art as separate stores and provenance records.
- Add instrumentation/visual acceptance on a tablet and phone, including offline launch, page scaling, swipe, word taps, memory cleanup and reinstall/update behavior.
- Only then publish/enable the signed `madinah_pages` catalog entry and build Debug APK with the already verified stable key. Do not build Release or alter version/build/package identity without approval.

## Status boundary

PR #69 currently adds the archive installer and its unit tests only. It does not yet expose page downloads in the UI, does not install the archive automatically, does not validate word-ID alignment, and does not render a page in the application. No APK or device acceptance is claimed.


## Merge and exact-head verification — 2026-12-09

- PR #69 is merged to `main` as `3f6eed072a3b8d550313da894328013fe778315b`.
- Exact-head CI run [#48324057139](https://github.com/Mohammedazizhedia/Azkar/actions/runs/48324057139) passed archive validation, JVM unit tests, Kotlin compilation, Android test-source compilation and lint.
- The CI report artifact was downloaded and inspected. The real-archive test `reconcilesAll604RealReleaseWordSidecarsAgainstHafsPageIdentitiesWhenCiArchiveIsAvailable` passed; all 604 actual upstream sidecars matched the Quran.ws Hafs page word identity sets. Synthetic installer install and wrong-publisher-digest rejection tests also passed.
- This proves sidecar identity alignment for the pinned archive, but does not itself wire tap navigation or prove visual correctness on devices.

## Remaining integration gates

- Add a signed `madinah_pages` catalog item and a dedicated TAR.GZ download worker/UI. The existing worker is restricted to `quran_text`; keep that restriction and the Tanzil ZIP flow unchanged.
- Enforce HTTPS and allowed GitHub release asset redirects, verify the signed catalog entry and package identity/version/size/SHA, then invoke this installer with those authenticated values.
- Connect the installed directory to `QuranWsPageStore` and `QuranWsPageSurface` in the existing reader while preserving bookmarks, reading progress, ayah/word actions and Daily Plan deep links.
- Perform offline, RTL, scaling, swipe, word-tap, memory/lifecycle and update tests on Huawei MatePad 2023 and an Android phone.
- CI did not produce an APK and did not test a physical device. Do not describe the Mushaf as fully integrated until these gates pass.
