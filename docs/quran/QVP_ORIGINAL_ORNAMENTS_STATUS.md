# Quran.ws original Mushaf ornaments — merge and APK handoff

- PR: [#245](https://github.com/Mohammedazizhedia/Azkar/pull/245) — merged into `main`.
- Merge commit: `d1d9f24a71ba7f52020981e23afcaed94d9516bd`.
- Source: official Quran.ws `data-v0.7.0/ornaments.qvo`; exact size and SHA-256 are pinned in the implementation and documented in [QVP_ORIGINAL_ORNAMENTS.md](QVP_ORIGINAL_ORNAMENTS.md).
- Existing 3D Surah-title and footer cards are preserved. Original ornaments have independent settings; the QVP Surah band defaults off to avoid duplicating the accepted 3D title card.
- Build requested by the user for visual review: Build 20, version `0.3.0-dev`, package `ai.bfb.azkar.debug`, stable existing signing identity.
- Build mode: APK assembly only. No tests and no emulator are requested or implied.
- Device visual acceptance is pending user installation and review. Any reported issue should be handled as a focused follow-up without reopening completed work.
