

## 2026-12-29 — Fix extracted Quran domain test compilation
- Fixed the tafsir tamper-test fixture to append a byte with explicit byte-array concatenation; the prior expression did not compile under the CI Kotlin compiler.
- CI #7357 had passed all pinned Quran source validations before reaching this single test-compilation error.
- Exact-head no-APK CI pending; no emulator/device test or main merge.
