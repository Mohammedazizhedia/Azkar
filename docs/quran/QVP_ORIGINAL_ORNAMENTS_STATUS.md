## Follow-up — QVP page lifecycle after appearance changes

- Fixed page cleanup so disposal of an old QVP page only clears the shared page-view and marker-overlay references when that exact page is still attached.
- This prevents an old effect cleanup from clearing the live view reference after the replacement page has already been attached. The old page is still closed normally.
- This targets the reported crash on Mushaf open/page turns after changing page and frame settings. Device reproduction and stack-trace confirmation remain pending.

## Follow-up — word-meanings download stages

- The Quranics word-meanings worker now publishes explicit verification and installation stages after byte download reaches 99%.
- The download center displays the active stage instead of appearing frozen at 99% while checksum validation and package installation run.

# Quran.ws original Mushaf ornaments — merge and APK handoff

- PR: [#245](https://github.com/Mohammedazizhedia/Azkar/pull/245) — merged into `main`.
- Merge commit: `d1d9f24a71ba7f52020981e23afcaed94d9516bd`.
- Source: official Quran.ws `data-v0.7.0/ornaments.qvo`; exact size and SHA-256 are pinned in the implementation and documented in [QVP_ORIGINAL_ORNAMENTS.md](QVP_ORIGINAL_ORNAMENTS.md).
- Existing 3D Surah-title and footer cards are preserved. Original ornaments have independent settings; the QVP Surah band defaults off to avoid duplicating the accepted 3D title card.
- Build requested by the user for visual review: Build 20, version `0.3.0-dev`, package `ai.bfb.azkar.debug`, stable existing signing identity.
- Build mode: APK assembly only. No tests and no emulator are requested or implied.
- Device visual acceptance is pending user installation and review. Any reported issue should be handled as a focused follow-up without reopening completed work.


## Build 20 compile fix

- Initial Build 20 attempt failed at Kotlin compilation because `QuranReaderScreen.kt` referenced `QuranWsOrnamentsRepository` without importing `ai.bfb.azkar.data.quranws.QuranWsOrnamentsRepository`.
- The reported `loadBytes` and `exceptionOrNull` unresolved references were cascading errors from that missing type/import.
- Added the missing import only; no runtime behavior or signing configuration changed.
- A new APK-only build attempt is being run. Device review remains pending.


## Build 20 device crash report — safe isolation

- User reported that opening the Mushaf in Build 20 closes the app.
- Reviewed the QVP Android 0.11.0 source: its page retains the dressed ornament data, so closing the temporary `QvpOrnaments` wrapper after `dress()` is documented as supported; that is not treated as the confirmed cause.
- Changed the newly introduced Quran.ws ornament master switch default to OFF. This restores the previously working plain QVP page path on installs without a saved preference; the user can still opt in from the ornament settings after the reader is stable.
- Root cause remains unconfirmed until a device stack trace or successful opt-in reproduction is available. No tests or emulator are run.


## Mushaf page 3D card alignment

- The 3D card directly wrapping the rendered QVP Mushaf page uses a larger inset while the official native page frame is active, bringing the visible card edge inward so it no longer protrudes beyond the frame.
- When the native page frame is disabled (or ornaments are inactive/not loaded), the card returns to its normal 8dp inset and natural size.
- Footer cards and in-page Surah heading cards are unchanged. No tests/emulator/device visual validation performed.
