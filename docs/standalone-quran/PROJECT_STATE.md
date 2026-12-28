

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
