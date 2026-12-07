# Adhkar encyclopedia integration — 2026-12-07

## Integrated in application DRAFT

- Source: user-provided `azkar_encyclopedia v3.json` (253 source records across eight sections).
- Comparison: its 253 records and the four source fields (text, count, benefit, source) match the repository's previous `source.v2.json` record-for-record; v3 is a versioned continuation, not a different 253-record dataset.
- App asset: `androidApp/src/main/assets/content/azkar-encyclopedia-source.v3.json`.
- Integrated records: 255 total; the original 253 are preserved, with two requested salawat appended under `أذكار الصلاة / الصلاة على النبي`.
  1. **صلاة المدد** — exact wording supplied by the user. Editorial status: `IJTIHAD` / اجتهاد. No count is imposed because the user did not specify one.
  2. **صلاة الإنعام** — wording used for the requested entry: «اللهم صل وسلم وبارك على سيدنا محمد وعلى آله عدد إنعام الله وإفضاله». Editorial status: `IJTIHAD` / اجتهاد. No special virtue or fixed repetition is claimed.
- Importer now preserves the `ijtihad` status and the `الصلاة على النبي` subgroup.
- All content remains a DRAFT; this is not a religious approval or verification.

## Not silently inserted

- **الصلاة المشيشية**: references were located, including a textual collation that explicitly describes itself as a working text rather than a critical edition and notes that no manuscript was read. It needs a chosen complete witness and human text collation before inclusion. See https://www.mashraba.org/read/mashishiyya/notes and https://damas.nur.nu/33551/shadhili-mashishiyya/.
- **أحزاب النصر والبحر والإخفاء وفتح الأقفال**: full exact text and dependable source have not yet been established for this integration. Keep pending; do not fabricate or truncate.
- Any other proposed wird remains pending until a complete source text and provenance are available.

## Qur'anic presentation

- Implemented a dedicated rendering split in the adhkar card: when a text contains the basmala, it is rendered as its own centered line above the surah text.
- The content-review screen now distinguishes IJTIHAD from generic unverified content.
- Visual verification on the MatePad/Samsung device is still pending.

## Build policy

The normal Debug workflow now has a 20-minute job cap and a 15-minute Gradle verification/build step. Emulator boot/run was removed from the normal APK path; JVM unit tests, Android-test compilation, lint, and Debug APK assembly remain in the same Gradle invocation. Instrumentation source tests are compiled but are not executed in this fast path. No build was triggered by this integration.
