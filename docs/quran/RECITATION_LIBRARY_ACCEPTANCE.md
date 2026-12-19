# Quran Recitation Library — Acceptance

## Scope
- The timed-read catalogue is cached and identifies the exact timing-read ID separately from any reciter catalogue ID.
- The exact timed-surah IDs are fetched from the provider's per-reciter surah endpoint and cached; never infer coverage as the first N surahs from `soar_count`.
- A selected reciter is validated against the exact published timed-surah set before enqueueing a download; if the provider list is unavailable, use a previously verified local cache or fail closed.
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
- Queue all published timed surahs for a recitation with 114-surah coverage and confirm sequential progress and retry behavior.
- Test a partial-coverage recitation whose available IDs are non-contiguous; verify only the exact published IDs appear and are queued.
- Open the library offline after one successful catalogue fetch and confirm the cached exact-surah list remains available.
- Disable network and play from multiple ayahs using local timing.
- Delete a downloaded surah and confirm the app returns to streaming/undownloaded state.
- Verify audio focus, interruption, stop/release on reader exit, and storage accounting on Huawei MatePad and an Android phone.

Do not mark device acceptance complete from CI alone.
