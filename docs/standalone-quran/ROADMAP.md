

## Gate 0 — verified existing tafsir archives (2026-12-28)
- [x] Use the four existing archives from the pinned `quran-content` branch; no regenerated or parallel package.
- [x] Independently recompute outer SHA-256 and exact byte size for Al-Baghawi, Al-Sa'di, Al-Tabari and Ibn Kathir; all four match the source catalog.
- [x] Pass run #7255 on exact head `2fe5d1296acfa0581f379096e87415ff9b4e7c93`: JVM/unit tests, Kotlin compilation, Android-test compilation and debug/release lint.
- [ ] Verify archive inner manifest/content digests and source provenance using extracted archive bytes.
- [ ] Verify signed catalog with the production public key/verifier.
- [ ] Close publisher/edition redistribution and attribution rights before enabling distribution.
- [ ] Continue full source/resource/preference/worker/lifecycle closure and phone/MatePad geometry acceptance.
- No APK, emulator, device test or merge to `main`.
