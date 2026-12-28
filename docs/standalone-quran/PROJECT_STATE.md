

## Pass 22 — source archive byte verification and CI closure (2026-12-28)
- Retrieved the four existing ZIP files directly from the pinned `quran-content` source branch at `2b672955af9187e818331e2c0f3962a601bfc3b8`; no replacement or regenerated package was created.
- Independently decoded the repository file bytes, confirmed exact byte lengths, and computed SHA-256 over each complete archive. All four match the existing `tafsir-catalog.json` pins exactly:
  - Al-Baghawi: 4,432,901 bytes; `93a44ae788a9124e49190fa6cb056c3c762e37471e2ce1e6dd84da4cba8ee214`.
  - Al-Sa'di: 3,681,092 bytes; `147fdba757c6efaf1c28f5fc5a91e7a3a201b48cef68a80967f023f9e0e4e5da`.
  - Al-Tabari: 9,724,577 bytes; `38e29d2b8c38b23339c005c9c5c65ef7663afd3dc4f94230822463abd55c0971`.
  - Ibn Kathir (Dar al-Kutub): 11,238,810 bytes; `0f9bce38ecf0f08c127f60d78214caf7313a4c8975db58f58d52f7580015379a`.
- CI run #7255 / `52353109577` passed on exact head `2fe5d1296acfa0581f379096e87415ff9b4e7c93`: Kotlin/unit tests, Android test compilation, Kotlin compilation, and debug/release lint. Instrumentation fixtures compiled only; no emulator test was run.
- The package-pin correction and downloader failure-path JVM tests are now CI-verified. No APK was built, no emulator/device was run, and `main` remains untouched.
- Still open in Gate 0: verify ZIP inner manifests/content digests against the actual extracted payloads, verify the catalog signature with the production verifier, close publisher redistribution/attribution rights, verify the other active Quran package bytes/signatures, finish source/resource/preference/worker closure, and complete phone/MatePad geometry/device acceptance.


## Pass 23 — inner Quranpedia archive validator added (2026-12-28)
- Added `scripts/verify-quranpedia-tafsir-archives.py`, a read-only validator for the four original archives from the pinned `quran-content` branch. It checks the catalog's outer size/SHA, exact ZIP entry set, inner manifest identity/edition/source/license declarations, all 114 surah payload sizes and SHA-256 values, ayah keys/counts, complete 6,236-ayah coverage, Ibn Kathir's exact eight supplemental references/provenance, and aggregate content digest against both inner manifest and catalog.
- Updated Android verification workflow to checkout `quran-content` read-only and run this validator before Android checks. It does not rebuild or replace any source archive.
- CI trigger is pending for this exact script/workflow change. The previously passed #7255 remains evidence for the prior head only; it does not validate this new script.
- Gate 0 remains open pending CI result, catalog signature verification, publisher rights review, remaining package/source closure, and device acceptance. No APK/emulator/device run; `main` untouched.


## Pass 24 — validator bound correction (2026-12-28)
- First run #7258 executed the new archive validator and stopped on an overly restrictive 16 MiB total-uncompressed limit. The Android Quranpedia validator applies per-entry bounds and does not impose that global 16 MiB limit on this archive format.
- Corrected the read-only CI validator's aggregate expansion ceiling to 256 MiB while retaining strict 8 MiB per-surah, 256 KiB metadata, 24 MiB archive, exact 116-entry and full per-file digest checks. This is a validator correction only; source archives and application code are unchanged.
- Re-triggering verification on the corrected validator. Do not treat run #7258 as a package-integrity pass.


## Pass 25 — signed catalog verification added (2026-12-28)
- Extended the archive validator to verify the signed Quran text/Madinah catalog's sidecar SHA-256 and Ed25519 signature against the public key pinned in `androidApp/build.gradle.kts`.
- Pinned the read-only `quran-content` checkout to exact commit `2b672955af9187e818331e2c0f3962a601bfc3b8`, preventing a moving branch ref from silently changing the source under test.
- The workflow now installs the cryptography verifier before running the catalog and tafsir checks. CI for this exact signature-verification change is pending.
- Note: the signed `catalog.json` covers Quran text and Madinah pages; `tafsir-catalog.json` is a separate manifest, validated through the four archive outer/inner hashes and provenance checks, not covered by that signature.


## Pass 26 — Quranpedia official data-use terms reviewed (2026-12-28)
- Reviewed the official Quranpedia usage policy: app use is permitted, including commercial/open/closed-source projects; attribution is optional inside apps and required when republishing the data as a downloadable dataset. The policy directs users to official versioned data files instead of scraping.
- The four archives are embedded offline app content and retain their own source/license metadata; do not expose them as standalone downloadable datasets without Quranpedia attribution and version.
- Keep the audited source snapshot pinned; refresh only through an explicit versioned content update and integrity revalidation. This does not clear rights for unrelated QVP/QVL, audio or other third-party assets.


## Pass 27 — standalone verification safety defaults (2026-12-28)
- Changed manual workflow dispatch default `build_debug_apk` from true to false. APK generation now requires an explicit opt-in; emulator execution remains separately opt-in.
- Standalone branch verification now forces Quran source validation, so the pinned QVP/page package and Tanzil package checks are not skipped merely because a docs-only commit triggered the run.
- This workflow configuration change is documentation/CI safety hardening; a subsequent [verify] run is required to exercise the forced source-validation path. No APK/emulator/device test; `main` untouched.


## Pass 28 — signed catalog and tafsir archive CI passed (2026-12-28)
- CI run #7288 / `52356461140` completed successfully on code/workflow head `3f6cc429dbc317bb16893eb39f96e1ac118495cd`.
- Passed: signed catalog and four Quranpedia archive validation; Quran.ws Tajweed v0.3.0 payload/Hafs fingerprint; JVM unit tests; Android test-source compilation; Kotlin debug/release compilation; debug/release lint.
- The QVP page-package and Tanzil build steps were skipped in #7288 because its workflow revision predated the forced-validation safety change. The current branch workflow now forces both checks for every standalone-branch verification; a new `[verify]` run is the next gate.
- Instrumentation tests compiled only; no emulator/device test. No APK; `main` untouched.
- Gate 0 remains open pending QVP/Tanzil verification, remaining package/license/source closure, full call-site/resource/preference/worker audit, and phone/MatePad geometry/device acceptance.
