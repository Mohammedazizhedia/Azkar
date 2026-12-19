# Quran Recitation Library — Acceptance

## Scope
- The timed-read catalogue is cached and identifies the exact timing-read ID separately from any reciter catalogue ID.
- A selected reciter is validated against surah coverage before enqueueing a download.
- Full-library queueing is sequential per selected recitation; individual surahs remain independently retryable.
- Each surah audio file is stored in app-private storage and can resume only from a verified HTTP byte range.
- A resumed response must match the requested start, declared range length, and total file size before promotion.
- Audio and timing files are each written atomically with rollback. A surah is marked offline-ready only when both the MP3 integrity check and complete timing coverage pass; oversized files are rejected.
- Per-surah ayah timings are parsed and validated. Missing verse timing is never guessed.
- Offline playback reads local audio and local timing without network access; streaming remains available when no private copy is installed.
- Pause, resume, retry, delete, and library-size reporting must keep partial and installed state distinct.

## Automated evidence
- Unit tests cover timing-read parsing, exact verse lookup, no-guess behavior, URL/coverage rules, and library-store integrity.
- Instrumentation covers app launch and storage behavior.
- Exact-head Android verification must pass Kotlin compilation, unit tests, Android test compilation, lint, signing-certificate verification, and emulator instrumentation.

## Device acceptance
- Download one surah, pause midway, resume, and confirm the final file is playable.
- Queue the full 114-surah library for one recitation and confirm sequential progress and retry behavior.
- Disable network and play from multiple ayahs using local timing.
- Delete a downloaded surah and confirm the app returns to streaming/undownloaded state.
- Verify audio focus, interruption, stop/release on reader exit, and storage accounting on Huawei MatePad and an Android phone.

Do not mark device acceptance complete from CI alone.
