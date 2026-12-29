# Pass 47 — Quran centers implementation record

**Branch:** standalone-quran-app  
**Scope:** host-neutral domain and reusable Compose UI foundation  
**No APK, emulator, device session, or main merge.**

## Implemented contracts

- Concurrent independent study plans: wird, khatmah, hifz and muraja'ah.
- Target types: ayah ordinal range, page, surah, juz and hizb.
- Recurrence: once, daily, weekly, monthly, yearly and selected weekdays, with date bounds and optional preferred time.
- Verified reading events with stable event/session identity; duplicate event IDs and unverified events do not inflate progress.
- Date-scoped plan entries with planned/partial/completed/missed/rescheduled/rest states.
- Hifz mastery, lapse tracking, due-review scheduling and progressive masking session state.
- Tasmee' attempts with private local recording references, exact ayah references and typed mistake records. Text comparison is explicitly assistive-only or unavailable; no tajweed scoring claim.
- Quran topic records, exact ayah links, study collections and separate progress metrics.
- Host-owned repository and calendar/time contracts. The Azkar host must use its existing calendar/time and plan infrastructure; the standalone host supplies its own.

## Persistent local storage

- Added AndroidX DataStore storage with mandatory per-host namespace and a shared instance registry per file.
- Writes are atomic; reading events are idempotent by event ID; plan deletion removes its date entries and resumable memorization sessions in one transaction.
- Stored JSON uses explicit versioned preference keys, tolerates additive unknown fields, and refuses writes when existing content cannot be decoded.
- User recordings remain local; deleting attempt metadata is separate from deleting the actual private file, which the host must do explicitly.

## Implemented engines

- Deterministic recurrence projection.
- Unique verified reading range aggregation.
- Khatmah remaining-page allocation across the remaining schedule.
- Conservative review interval calculation with shorter intervals after a lapse.
- Separate reading, hifz, review and tasmee' statistics snapshot.

## Reusable UI added

- Arabic RTL center dashboard.
- Wird/khatmah plan list with progress and pause/resume callbacks.
- Hifz/revision due queue and mastery overview.
- Tasmee' attempt history with private recording replay/delete callbacks.
- Generic verified content package screen for tafsir, translations, meanings and other datasets.
- Quran topics index and recitation library index.
- Module is wired into androidApp. These are reusable surfaces and typed host callbacks; persistence, navigation wiring and real content/player adapters remain open.

## Verification

The next grouped exact-HEAD workflow is expected to run quran-domain tests, quran-data tests/lint and Android compilation/lint. It is a verification-only workflow: no APK and no emulator.


## Verification checkpoint

- Exact-HEAD verification requested after the persistent store and UI foundation were added.
- No APK build and no emulator/device workflow requested.

## Native Mushaf renderer extraction

- Moved the existing QVP Compose page surface and QTD1 Tajweed scheme adapter into :quran-reader-ui.
- Archived both original source files before removing the active Android host copies.
- Kept the exact pinned QVP 0.11.0 artifact SHA-256. The shared UI module compiles against the artifact, while the host supplies the runtime dependency to avoid embedding a local AAR inside a library AAR.
- The large QuranReaderScreen host shell, data repositories, navigation and reader settings still require staged extraction and host adapters.


## Exact-HEAD verification

The source-validation script now reads the trust-provider public key, and the QVP renderer extraction is included in the same grouped verification request. Verification only: no APK and no emulator.

## Plan execution and progress lifecycle

- Added a coordinator that materializes daily entries for fixed-range and sequential plans, with khatmat always sequential.
- Reading progress is updated only from verified events assigned to that exact plan. Duplicate event IDs are safe to replay; progress is recomputed from the persisted event ledger for the operational date.
- Completed entries cancel their host reminder. Pause/completion/archive and plan deletion cancel associated reminders. Resume materializes missing future entries without rewriting history.
- Missed/partial entries can be moved to a free date while retaining the original date as rescheduled history; collisions are rejected rather than merged into ambiguous ranges.
- Monthly/yearly recurrence handles month-end and leap-day boundaries deterministically.


## Verification request — current coding batch

Includes host-isolated DataStore persistence, coordinator lifecycle, reusable center UI, extracted QVP page surface/QTD1 adapter, and updated trust-provider catalog scripts. Verification only: no APK and no emulator.

## Additional shared reader/data extraction

- quran-data now owns the pinned Madinah package contract, verified TAR.GZ installer, QVP/QVL page store and source-verified Hafs text adapter; tests moved with the implementation.
- quran-reader-ui now owns the QVP page surface, QTD1 Tajweed rendering adapter, tafsir edition selector, offline tafsir panel, translation study card and audio control panel.
- QuranReaderScreen delegates these reusable panels to the shared UI module. Its navigation/state orchestration, app-specific settings, personal library and host stores still need staged extraction.
- Azkar-specific WorkManager scheduling and the Madinah download worker remain in the host while the worker trust-provider injection seam is designed; the worker no longer reads a BuildConfig key and uses the shared signed catalog client.

## Shared Mushaf reading surface

- Added a reusable Compose reader shell with page header/footer, 604-page navigation hooks, normal/expanded/focus presentation stages, pinch transitions and an appearance panel for tajweed, frame, ornaments and marker depth.
- Search, bookmarks, tafsir, recitations and downloads are host callbacks. The surface receives page/QVL/tajweed/ornament bytes from the host and never fabricates Quran content.
- Remaining: connect Azkar and standalone hosts to the page store, appearance persistence, bookmarks, search, tafsir and audio actions.


## Exact-HEAD verification request

Includes shared QVP page renderer, tafsir/translation/audio panels, Quran.ws package installer/page store/Hafs text adapter extraction, plan coordinator and host-isolated center storage. Build-script plugin block restored after the previous verification exposed its accidental removal. No APK or emulator.
