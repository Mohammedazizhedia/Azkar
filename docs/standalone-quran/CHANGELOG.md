# Quran Replacement — Changelog

## 2026-12-28 — Project initialized
- Created isolated workstream on `standalone-quran-app`, based on Azkar `main` commit `773aa85`.
- Initial charter described a permanently separate application; this was corrected on 2026-12-28 per user clarification.
- No application source code copied or changed yet.
- No APK or emulator run.

## 2026-12-28 — Audit pass 1
- Recorded source-backed inventory of current Mushaf features, stores, workers, data packages, tests and external providers.
- Identified Quranpedia study resources and MP3Quran word/letter/phoneme timing APIs for evaluation.
- Recorded stale documentation conflicts, audio-rights questions, Content Sync obligations, and Azkar-only coupling to resolve.
- Gate 0 remains open; no source code copied, no APK, no emulator, no changes to `main`.

## 2026-12-28 — Product direction corrected and confirmed
- New Mushaf is intended to replace the current Mushaf inside Azkar after completion, quality gates and explicit user approval.
- Full parity with all existing Mushaf features is mandatory; approved new capabilities are added on top.
- Quran reading routines, targets, progress and completion must integrate with the existing Azkar daily plan.
- Architecture changed to one canonical reusable Quran implementation with two hosts: Azkar-integrated and independently buildable standalone APK.
- Standalone APK is an on-demand build/test option, not a permanently disconnected product.
- Current Mushaf remains intact as rollback until replacement is accepted and stable.
- No merge to `main`, APK build, or emulator run has occurred.
