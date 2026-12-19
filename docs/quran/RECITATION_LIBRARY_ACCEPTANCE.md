# Quran Recitation Library — Acceptance

## Current implementation snapshot
- Implemented: explicit single-surah download, explicit all-available-surahs sequential queue, and explicit multi-select surah queue in published catalogue order. Queue selection excludes already-downloaded and active surahs; queue progress and current item are displayed.
- Not yet implemented: MP3Quran v4 migration and standalone ayah/range clip download/offline playback. The current catalogue/timing adapter and worker still use v3; do not describe ayah download as available in the app yet.
- Not yet verified: exact-head CI/emulator tests for the latest implementation commit, and physical-device playback.
- Keep this feature open until all remaining implementation and verification gates below pass.


## User-facing behavior
- Reciter catalogue and available recordings are browsable without downloading audio.
- The app never pre-downloads audio, starts a background library download, or downloads all surahs automatically.
- Every audio download is initiated by an explicit user action. The user can choose one ayah/range, one surah, a manually selected group of surahs, or all surahs available for that recitation.
- Prefer a single-ayah clip. MP3Quran v4 exposes `GET /v4/recitations/{code}/surahs/{n}/clip?ayah={ayah}` (and ayah ranges); handle its asynchronous `202` response with `Retry-After`, then follow the final `302` location safely.
- If the provider does not support a clip for the selected recitation/ayah, clearly offer the whole-surah download as the fallback. Never silently replace an ayah request with a surah download.
- Multi-surah and all-surah downloads are opt-in actions and run strictly sequentially (one file at a time), never concurrently. Show queue position and per-item status; a failed item must not block later items.
- If the clip endpoint is unavailable for that recitation, the user may explicitly choose the surah fallback; do not guess ayah offsets or fabricate a clip locally.
- Show the selected reciter/riwayah, ayah or surah selection, estimated/known size when available, total queue progress, current item, per-item status, pause/cancel, retry, and delete controls.
- Cache catalogue metadata only as needed for browsing; audio bytes are stored only after the user chooses Download.

## Provider and integrity rules
- Migrate the recitation catalogue and timing adapter to MP3Quran API v4. Persist stable recitation codes, not v3 numeric IDs.
- Use the exact published coverage/available-surah data; never infer coverage from a count.
- Validate HTTPS and the final redirected host for API and audio/clip downloads.
- Handle v4 clip responses correctly: `302` redirects to the generated MP3; `202` means wait for `Retry-After` and retry; `503 queue_full` also requires a bounded retry; `404 audio_missing` makes the clip unavailable and enables the explicit surah fallback.
- A completed local clip/surah must pass file integrity checks and be atomically promoted from a partial file. Interrupted downloads must be safely resumable only when the server confirms the exact byte range.
- Store ayah timing metadata only where needed for seeking within a downloaded surah. A downloaded single-ayah clip plays from its beginning and must not rely on a guessed offset.
- Offline playback must use local files with no network request. Streaming remains available when no local copy exists.
- Pause/cancel, resume, retry, delete, and storage reporting must distinguish partial files from completed downloads.

## Automated evidence
- Unit tests cover v4 catalogue/recitation-code parsing, exact coverage, clip URL construction, 302/202/503/404 handling, trusted final hosts, timing parsing, and no-guess behavior.
- Instrumentation covers app launch, user-triggered download storage, local clip/surah playback, and deletion.
- Exact-head Android verification must pass Kotlin compilation, unit tests, Android test compilation, lint, signing-certificate verification, and emulator instrumentation.

## Device acceptance
- Confirm opening the reciter library causes no audio download and no background queue.
- Download one ayah clip, play it offline, then delete it.
- Test a recitation where clip generation is unavailable: verify that the app offers (but does not automatically start) the whole-surah fallback.
- Download one surah only after explicit selection; pause, resume, and confirm the final file is playable.
- Select a custom group of surahs and verify they download one at a time in the chosen order.
- Explicitly choose all available surahs and verify sequential processing, pause/resume, per-surah retry, and that no downloads start before confirmation.
- Open the catalogue offline after one successful fetch and confirm cached metadata remains browsable.
- Disable network and play a downloaded clip and a downloaded surah.
- Verify audio focus, interruption, stop/release on reader exit, and storage accounting on Huawei MatePad and an Android phone.

Do not mark device acceptance complete from CI alone.
