# Quran Recitation Library — Acceptance

## Current implementation snapshot
- Implemented in the current branch: MP3Quran API v4 reciter/recitation catalogue, stable recitation-code identity (no v3 numeric read IDs), published coverage-based surah availability, v4 ayah timing arrays, and per-surah v4 metadata lookup through `files.original.url`.
- Implemented: explicit single-surah download, explicit all-available-surahs sequential queue, and explicit multi-select surah queue in catalogue order. Queue selection excludes already-downloaded/active entries; queue progress and current item are displayed.
- Implemented: explicit ayah/range clip request through the v4 `/clip?ayah=` route. Handles 302 clip URL, 202 and 503/429 Retry-After waits, and validates the returned MP3 before atomic local promotion. A clip plays from local storage when present.
- Implemented: when clip endpoint returns 404, the worker separately checks the v4 whole-surah resource. It offers a full-surah download button only if that resource confirms a valid audio URL; no automatic fallback occurs.
- No automatic audio download or prefetch is started when opening the reader or library.
- Still required: exact-head Android CI/unit/instrumentation verification, static review of all compile/runtime paths, and physical-device testing on Huawei MatePad / Android phone. Do not merge or close this PR until these gates pass.
- Existing audio cached under legacy numeric v3 directories is not automatically migrated to code-keyed v4 storage; those old files remain untouched. Decide and test a safe migration before deleting or replacing any legacy files.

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
