

## Pass 35 — repair extracted-domain test compilation (2026-12-29)
- CI run #7357 / `52413812350` completed all pinned Quran source/package validation steps successfully, including QVP/QVL, Tajweed/Hafs fingerprint, Tanzil, signed catalog and tafsir archives.
- The Gradle verification gate then failed only at `:quran-domain:compileTestKotlin`: `TafsirOfflinePackageDecoderTest.kt` attempted to call `.toByteArray()` on the result of adding an integer to a byte array.
- Replaced that malformed expression with explicit byte-array concatenation (`entries + byteArrayOf(32)`), preserving the tamper-test intent.
- Exact-head CI for this repair is pending. No APK, emulator or device test; `main` untouched.


## Exact-head verification request
- [verify] Re-run all no-APK CI after the extracted-domain test compilation repair. Do not begin `:quran-data` extraction until this gate passes.


[verify] ci(quran): rerun extracted domain and source integrity checks after test compilation repair.
