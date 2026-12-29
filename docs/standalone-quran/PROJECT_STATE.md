

## Pass 46 — signed catalog client and shared worker validation (2026-12-29)
- Added `:quran-data`'s `QuranSignedCatalogClient` to own trusted HTTPS fetching, response-size limits, Ed25519 signature verification and strict catalog parsing.
- `QuranDownloadCenterRepository.loadCatalog` now delegates to the reusable client. Azkar preferences, URL editing, storage checks, WorkManager scheduling and QVP/QVL adapter remain host-owned.
- Updated `QuranPackageDownloadWorker` to validate the downloaded signed catalog through the same client/parser, removing its duplicate JSON schema/signature implementation while retaining the Tanzil source/license/Hafs gates and expected-size check.
- Added client unit tests for successful signed parsing, invalid signature rejection and HTTP URL rejection before opening a connection.
- No preference key, catalog URL, public key, package ID, worker name, cache path, download range behavior or install path was intentionally changed.
- This is a coding-only pass. Grouped exact-HEAD no-APK CI is pending; no APK, emulator/device test or merge to `main`.

### Next bounded data extraction slice
- Extract the Quran package install/store seam and its host-specific storage root adapter without changing installed package layout.
- Then extract tafsir and word-meaning workers behind host-neutral validation/install contracts while leaving WorkManager orchestration host-owned until explicitly abstracted.


[verify] ci(quran): verify signed catalog client, shared worker validation and extracted data modules on exact HEAD. No APK or emulator.


## Pass 47 — Quran centers domain and reusable UI foundation (2026-12-29)
- Added host-neutral models for concurrent wird/khatmah/hifz/muraja'ah plans, recurrence rules, date-scoped daily entries, verified reading events, mastery/review state, memorization sessions, private tasmee' attempts, topic indexing and progress snapshots.
- Added deterministic domain operations for schedule projection, de-duplicated verified reading progress, khatmah page allocation, conservative spaced review and separate reading/hifz/tasmee' reporting.
- Added QuranStudyCenterRepository and QuranCalendarTimeHost contracts. The Azkar adapter must delegate to the existing Azkar calendar/time/daily-plan services; standalone will provide its own implementation.
- Added a durable AndroidX DataStore repository for plans, atomic/idempotent reading events, daily entries, resumable progressive memorization masks, mastery, private tasmee' attempt metadata, topics, topic/ayah links and study collections. The repository uses a mandatory host namespace and refuses to overwrite unreadable JSON; plan cleanup is atomic.
- Added kotlinx.serialization support and round-trip tests for plan date/time, tasmee' attempt and progressive memorization state. Reading events carry explicit plan assignments to prevent one plan's progress leaking into another.
- Created :quran-reader-ui, wired it into the current Android host, and added reusable Arabic RTL dashboard and center surfaces for wird/khatmah, hifz/revision, tasmee', content packages, Quran topics and recitation library.
- Added focused domain tests for recurrence, verified-event de-duplication, khatmah allocation, review scheduling and separated progress metrics. Test fixture correction was applied before the grouped CI gate.
- Important boundary: this is a domain/UI foundation, not completion of the interactive centers. Persistent Android repository adapters, reader rendering/navigation, actual source-backed topic datasets, audio rights clearance and the standalone quranApp host remain open. No APK/emulator/device run or main merge.

- Extracted the actual Quran.ws QVP native page surface and QTD1 Tajweed rendering adapter into :quran-reader-ui. The original source files were archived before removal. The reusable UI compiles against the pinned QVP AAR; the application host supplies the runtime AAR so the library does not embed a local AAR inside its own artifact.
- Updated the Quranpedia source-verification script to read the pinned Ed25519 key from QuranCatalogTrust.kt, matching the earlier trust-provider extraction rather than the removed BuildConfig field.

- Added the plan lifecycle coordinator: resolves fixed or sequential targets against the verified 6,236-ayah index, materializes scheduled daily portions, schedules reminders through the host, records only verified assigned reading events, recomputes progress idempotently, supports missed-item rescheduling, and cancels reminders on completion/pause/deletion.
- Added explicit per-plan event assignment to prevent one plan's reading progress from leaking into another; added tests for canonical target resolution, sequential allocation and month-end recurrence.
- Updated both catalog trust-validation and catalog publishing scripts/tests to read the Ed25519 key from QuranCatalogTrust.kt after the key was moved out of BuildConfig.

- Extracted Quran.ws Madinah package contract, atomic TAR.GZ installer, verified QVP/QVL page store and Hafs text source into :quran-data; moved their focused tests with them and archived the former host copies. Azkar WorkManager worker/scheduling adapter remains host-owned for now; its signed catalog validation now uses QuranSignedCatalogClient + QuranCatalogTrust.
- Extracted reusable tafsir edition selector, offline commentary panel, translation study card and audio player controls into :quran-reader-ui; QuranReaderScreen now consumes these shared panels instead of owning duplicate implementations.

- Added a shared reader surface around the verified QVP renderer: page header/footer, 3-stage normal/expanded/focus presentation, pinch-stage transitions, page navigation callbacks, search/bookmark/tafsir/recitation/download entry points and a focused appearance panel. Hosts supply page bytes and all persistence/content/player actions.
- The standalone reader is now a reusable surface, but the standalone navigation host and data wiring are still pending; no placeholder reader data is presented as Quran text.
