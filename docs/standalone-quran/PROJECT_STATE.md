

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


## Standalone product implementation batch — 2026-12-29

### Host and reader
- Added the standalone `:quranApp` launcher host with an independent application ID, private settings/storage, its own calendar/time provider and reminder worker chain. No Google services are required.
- Connected the shared reader surface to the Madinah QVP/QVL page and letter-layer stores, Tajweed scheme and ornaments repositories, persisted reader appearance and last-page position.
- Added offline full-text search against the verified installed Hafs corpus. Search results open the corresponding Mushaf page.
- Added explicit bookmark saving from the reader and a private personal library for saved positions and recent searches. The extracted `QuranReaderLibraryStore` accepts a host-specific preferences namespace; the Azkar default key remains unchanged.

### Study centers
- Wird/khatmah routes now use `QuranStudyCenterCoordinator` for schedule materialization, daily entries, progress, pause/resume, reminder scheduling and rescheduling missed work.
- Reader page progress is recorded as a `QuranReadingEvent`: the reader offers explicit confirmation and automatically confirms when the user leaves a page after the minimum dwell period. The event is mapped to canonical ayah ordinals and intersected with active daily plan targets.
- Hifz/murajaah remains in the standalone Activity flow, with progressive masking, persisted memorization sessions, mastery updates and due-review selection.
- Tasmee records audio privately in app storage, saves attempt metadata, supports replay and deletes the associated recording with the attempt. Automated voice recognition and ayah-by-ayah comparison are not implemented; the attempt status remains un-compared.
- Topics center supports topic creation/editing and ayah links.
- Added direct word-meaning lookup and translation display screens when their respective payloads are installed; translation payload installation remains pending.

### Content, downloads and audio
- Standalone download repository now supports signed Quran text and QVP/QVL page packages, pinned tafsir packages and the verified word-meaning package, each using its own unique WorkManager identity.
- Tafsir study center reads only installed verified packages and shows attribution/license details.
- Reciter library loads the validated recitation catalogue and streams available surahs. Offline audio downloads remain disabled pending a per-recording rights check.
- The app manifest declares Internet/network access, notification permission and runtime microphone permission for Tasmee.

### Cleanup and compatibility
- Moved `QuranReaderLibraryStore` into `:quran-data` with an injectable preferences namespace; archived the previous source first and preserved the Azkar default preference name.
- Removed duplicate active recitation and tafsir worker/store source copies after their shared-module versions were established; archived original sources as recorded in the earlier extraction passes.
- Superseded draft standalone screens were archived and removed after routing the app through the existing integrated Activity and shared UI components.
- No changes to `main`; no APK, emulator or device tests.

### Current remaining work
- Translation-package installation and richer offline audio support remain gated by licensing; automatic Tasmee comparison remains unimplemented.
- Licensed translation-package installation.
- Offline recitation download only after rights/redistribution verification.
- Automated Tasmee comparison only after choosing a licensed, offline-capable recognition solution.
- Grouped exact-HEAD no-APK CI for `:quranApp`, `:quran-reader-ui`, `:quran-data` and `:androidApp` is pending.


## Verification request — 2026-12-29
- Grouped exact-HEAD CI requested for the standalone centers and shared modules. No APK, emulator or device tests requested or started.


## Follow-up implementation — download center and standalone audio isolation (2026-12-29)
- Added the standalone package download screen and connected it to the signed catalog plus pinned tafsir/word-meaning packages.
- Download cards now show source/license, edition, coverage, package size, install state, live progress, cancel/retry and safe removal where the store supports it.
- Added a free-space reserve check before pinned offline library downloads.
- Isolated standalone recitation MP3/timing files under `files/quran-standalone/recitations`; the shared worker accepts an optional app-private relative storage root and validates it stays inside the app files directory. Existing Azkar callers retain their previous default storage path.
- Reader bookmark action is now idempotent (save does not unexpectedly toggle/delete an existing bookmark).
- Corrected Gradle subproject AAR references in both Android hosts to resolve through `rootProject.project(...)`.
- The previous grouped CI run failed during Gradle configuration on the old `project(...).layout` reference. Quran source/package validation steps succeeded; a new exact-HEAD compile/lint run is pending.


## Exact-HEAD verification request — 2026-12-29
- Run grouped no-APK verification for shared Quran modules, standalone host and Azkar host after download-center integration and Gradle dependency correction.
- Do not run APK packaging, emulator or device instrumentation.

- Added optional user-defined names when saving reader bookmarks; explicit save is idempotent and does not toggle-delete an existing bookmark.
- Download progress polling now refreshes installed package state on completion, so cards transition from downloading to installed without refetching the signed catalog.


## Final exact-HEAD verification request — 2026-12-29
- Validate the final bookmark-label and download-completion updates together with the standalone host, shared Quran modules and Azkar host. No APK, emulator or device tests.

- Hardened the download-center state mapping for nullable WorkManager states; final compile gate follows.

## Final compile gate — 2026-12-29
- Run grouped exact-HEAD compile/tests/lint after the download-center, named-bookmark and standalone-audio isolation changes. APK and emulator/device work remain excluded.

- Recitation center remains streaming-first. Offline recording downloads are gated in the standalone UI until recording-specific redistribution rights are verified; the shared worker retains a validated host-private storage-root seam for a future permitted release.
- Catalog entries for translations/recitations without a compatible verified installer are shown as unavailable and cannot be queued accidentally.


## Final validation request — 2026-12-29
- Verify the standalone download-center UI, package install guards, bookmark labels, notes, audio rights gate, both host Gradle references, shared modules and Azkar compatibility in one grouped no-APK CI run.
- Do not build APKs or run emulator/device tests.

- Added an explicit removal confirmation in the standalone download center, with a warning that removing the Quran text package may also remove bundled meanings/content.

## Final verification — 2026-12-29
- Verify the removal confirmation and unsupported-installer guards with all standalone centers and shared/host modules. No APK, emulator or device tests.


## Pass 48 — standalone host QVP task dependency fix (2026-12-29)
- Exact-head verification run 52496710979 reached Gradle configuration and failed before unit tests/compilation because `:androidApp` eagerly queried `:quran-reader-ui:downloadQvpAar` before the library project had registered that task.
- Replaced eager cross-project `tasks.named(...)` lookups in both `:androidApp` and standalone `:quranApp` with the explicit Gradle task path in the AAR file collection's `builtBy` dependency. This keeps the pinned QVP AAR download/verification owned by `:quran-reader-ui` and makes both hosts consume the same task without eager project evaluation.
- This is a build-configuration correction only; no center behavior, package identity, storage namespace, Quran content, signing, or app version was changed.
- Next gate: exact-head grouped no-APK CI for `:quran-domain`, `:quran-data`, `:quran-reader-ui`, `:quranApp`, and `:androidApp`. No APK or emulator.


## Pass 49 — standalone reader progress assignment integrity (2026-12-29)
- Corrected automatic page-exit recording to preserve general reading history even when no study plans are active.
- Automatic reading events now update only active plans with a daily entry on the event's operational date, matching the explicit “mark page read” path. Unscheduled active plans no longer receive progress for unrelated reading.
- Added a guard against recording the same page again on disposal after the user already confirmed it explicitly or through the dwell-based exit action.
- This keeps parallel plans independent and makes reading statistics include verified reading outside an active plan. Exact-head no-APK CI is required; no APK or emulator.


## Pass 50 — domain compile repair after exact-HEAD CI (2026-12-29)
- Exact-HEAD run `52505961687` passed Quran source, signed catalog, QVP and Tajweed package validation, then failed at `:quran-domain:compileKotlin`.
- Fixed nullable date/time serializer descriptors to use the `SerialDescriptor.nullable` extension from the descriptors package (rather than the `KSerializer.nullable` extension).
- Replaced suspend reminder cancellation callable references in coordinator iteration with explicit suspend calls inside inline loops.
- Fix commit: `5a78ff44b077b7e9cca5faac707087ddb4804495`.
- The GitHub Actions run for this fix commit has not appeared in the repository's Actions run list yet; compile/test/lint therefore remains unverified. No APK or emulator.

- Follow-up verification trigger: commit `951bc1a532e76ec651fd17d3afefffc74daecb0a` requests the grouped no-APK gate after Pass 50; this does not authorize APK packaging or emulator execution.


## Pass 51 — visible center workflows (2026-12-29)
- Reworked the standalone personal library into one continuous scroll list. Bookmarks, notes, personal collections and search history no longer occupy separate nested weighted lists that can make lower sections difficult to discover.
- Surfaced persisted Quran study collections in the personal library: create a named collection, select saved ayah references from bookmarks/notes, view its ayah list and return to a known saved page.
- Distinguished the Hifz and Murajaah center headings, descriptions and plan-list labels; both still share the underlying mastery ledger by design.
- These are source changes only. Exact-HEAD compile/tests/lint are pending; no APK, emulator or device acceptance.
- Commits: `daf778c85e424de127368aa80dc47ed38c157f73`, `00eed76447a265ed167f1d20b4d504f1dd4c2768`, `ff328d0cf3b5419550d023ea951886b20221d1f0`.


## Pass 52 — discoverability follow-up (2026-12-29)
- Added in-center search for reciters (name/riwayah) and Quran topics (title/description/source edition), so long catalogues are filterable rather than requiring manual scrolling.
- Pass 51 personal-library and Hifz/Murajaah visibility changes remain in this same acceptance slice.
- Exact-HEAD no-APK CI is requested after these source changes; no APK/emulator/device acceptance.
- Latest source commits include `c1166f8` and `cc01ef9`.


## Pass 53 — dashboard discoverability (2026-12-29)
- Added a dashboard search across every center title and description, plus a visible total center count. This makes centers discoverable without manually scrolling all category groups.
- Combined with Pass 51–52: one-scroll personal library, saved-ayah collections, distinct Hifz/Murajaah identity, and searchable topics/reciters.
- Source commit: `fc549788b27870e21c3342c8b2ba981f8e6c967e`. Exact-HEAD no-APK CI is being requested; no APK/emulator.


## Pass 54 — hifz action safety (2026-12-29)
- Disabled the random-test action until at least one mastery record exists; it previously appeared enabled while having no possible target and silently did nothing.
- Source commit: `1071aaa59767123a21becd90565172ec943295a0`. Exact-HEAD no-APK CI requested after this update.


## Pass 55 — plan scheduling controls (2026-12-29)
- Replaced manual YYYY-MM-DD and hour/minute text entry in the standalone plan editor with native calendar date pickers and a native 12-hour time picker.
- Optional end date can be cleared; reminder time is stored as canonical LocalTime.
- Source commit: `ad9aaf8c2c0061bd81b9a8f4b5cd6cabdf9463c4`. Exact-HEAD no-APK CI requested next.


## Pass 56 — multi-ayah Tasmee sessions (2026-12-29)
- Tasmee recording now accepts a contiguous ayah range within one surah instead of forcing a single ayah.
- The exact selected ayah references are shown during recording and persisted together with the local private audio file; manual mistake annotation remains per exact ayah reference.
- Source commit: `ff241f52ddd419cffe9b6d9abca87c983faff322`. No speech recognition/comparison was introduced; it remains explicitly unavailable.


## Pass 57 — picker API compatibility (2026-12-29)
- Added the required Material 3 experimental API opt-in for native DatePicker and TimePicker usage.
- Source commit: `2a55877c7a8af78abb1133cf631cf184263fbcb8`.


## Pass 58 — reschedule calendar control (2026-12-29)
- Replaced the plan-detail manual date text entry with a native calendar picker and kept the picker layered above its confirmation dialog.
- Source commits: `a138edf812fca40106758f880e7ab190bb4a97bf`, `1efd4b00a4b6cec1cd08aefb2ed1e5c6ebfbd581`.


## Pass 59 — adaptive center visibility
- Audited the standalone dashboard against all 15 registered destinations; every destination has a dashboard entry and Activity route.
- Fixed the dashboard layout that forced two narrow cards per row on phones: compact screens now use one full-width card per row, medium screens two columns, and wide tablets three columns. Card height adapts per layout so center titles and descriptions remain readable.
- The visible-center count now reflects the active search filter rather than always showing the total catalog count.
- This is a visibility/layout correction only; it does not mark translation installation, offline audio redistribution, automatic Tasmee comparison, or device acceptance as complete.
- Source commit pending exact-head no-APK CI. No APK or emulator.


## Pass 60 — standalone Quran calendar center
- Added a dedicated dashboard destination for the independent Quran calendar, separating it from the plans-only upcoming-dates dialog.
- Calendar shows a navigable month grid, highlights today/selected day, marks dates with scheduled entries, and lists each day's plan targets, completion state and progress.
- Calendar reads the standalone operational date/time host and shared study repository; it materializes active plan schedules for the viewed month when the verified offline Quran text is installed.
- Added direct navigation from calendar entries to the matching Wird, Khatmah, Hifz or Murajaah center.
- No translation/audio/Tasmee capability is claimed by this change. No APK or emulator.


## Pass 61 — calendar state completeness
- Added localized labels for every persisted daily-plan state: planned, partial, completed, missed, rescheduled and rest day.
- This keeps the calendar center aligned with the domain state model rather than silently omitting partial/rest entries.
- Exact-head CI requested after responsive dashboard and dedicated calendar work. No APK or emulator.


## Pass 62 — final suspend reminder call-site repair
- The latest grouped CI run (`52509540646`) reached `:quran-domain:compileKotlin` and identified one remaining suspend callable reference in `QuranStudyCenterCoordinator.deletePlan` at the reminder-cancellation loop.
- Replaced that final callable reference with an explicit suspend invocation inside the inline loop. This is the exact compile failure reported by CI; the new exact-head verification must confirm it and compile the added calendar/dashboard screens.
- Responsive dashboard and dedicated calendar center are included in this verification. No APK or emulator.


## Pass 63 — expose unavailable center capabilities
- Tasmee attempt cards now show the persisted comparison state (not run, assistive-only, or unavailable); the center heading clarifies that current use is local recording and manual mistake review, not automatic recognition.
- Recitation library distinguishes catalogue loading, empty search results and a genuinely empty catalogue, avoiding a misleading identical empty-state message.
- These changes expose current capability boundaries rather than implying unavailable features are complete. No APK/emulator.


## Pass 64 — calendar history safety
- Calendar schedule materialization now starts no earlier than the standalone operational date. Browsing historical months reads saved daily entries only and cannot create past reminders or mutate plan history.
- Current/future months still materialize missing entries for active plans when the verified offline Quran package is installed.


## Pass 65 — package-center loading and retry visibility
- Download center now distinguishes an empty verified catalogue from an initial catalogue load, and exposes a retry action when catalogue loading fails.
- Translation and word-meaning centers now show an explicit loading state while checking installed offline content instead of briefly claiming no package is installed during the read.
- Package/content availability remains governed by verified catalog entries and installed payloads; no unlicensed content was added.


## Pass 66 — dashboard capability labels
- Updated dashboard subtitles so Tafsir does not imply side-by-side comparison, and translation, recitation-download and Tasmee availability boundaries are visible before entering each center.


## Pass 67 — expose blocked package capabilities in downloads
- Download center now explicitly lists translation packages as pending source/license/installer approval when no compatible catalog package exists.
- It also lists offline recitation downloads as rights-gated when no recording-specific downloadable package is present. Both entries are informational and have no download/remove action; no unsupported payload is fabricated.


## Pass 68 — recitation rights visibility
- The recitation center heading now states directly that available recordings can be streamed while offline downloads remain disabled pending rights verification for each recording.


## Pass 69 — preserve calendar return navigation
- Opening the dedicated calendar from Wird, Khatmah, Hifz or Murajaah now returns to the originating plan center when Back is pressed. Opening it from the dashboard still returns to the dashboard; opening a plan from a calendar day switches to that plan center.


## Pass 70 — exact CI compile fixes
- The grouped CI run `52511111875` passed Quran source/catalog/QVP/Tajweed validation and then found two Kotlin compilation issues: missing generic type inference for the plans list decoder and an invalid explicit Compose `weight` import.
- Added the explicit `QuranStudyPlan` type argument and removed explicit `layout.weight` imports from the reader and standalone plan/calendar screens; RowScope/ColumnScope provide the modifier extension in those layout scopes.
- A new exact-head no-APK CI run is required to verify these fixes plus the latest package/visibility changes.


## Pass 71 — correct custom weekday test fixture
- CI showed the test fixture supplied Tuesday/Wednesday/Friday (`2,3,5`) while asserting Monday/Wednesday/Friday (`1,3,5`). Updated the fixture to match its asserted Java LocalDate weekday values; the production recurrence logic correctly uses ISO weekday numbering Monday=1 through Sunday=7.


## Pass 72 — grouped verification after center completion slice
- Latest source head includes responsive 16-destination dashboard, dedicated standalone monthly calendar with plan-center return navigation, visible Tasmee comparison state, recitation search/loading and rights states, package-center loading/retry, and explicit pending translation/audio package status cards.
- Compile corrections: explicit plan-list decoder generic; removed invalid explicit Compose `layout.weight` imports; corrected the custom weekday test fixture to Monday/Wednesday/Friday ISO values.
- Requesting exact-head Kotlin tests, Android test compilation, compile and lint. No APK, emulator or device run.


## Pass 73 — chronological weekday assertion
- Tightened the custom weekday test correction: the plan selects ISO weekdays Monday/Wednesday/Friday, while the date range is chronological (Wednesday, Friday, then Monday). The assertion now compares the selected weekday set rather than incorrectly assuming the weekday numbers are sorted by date.


## Pass 74 — latest exact-head verification
- Latest code includes the full Passes 59–73 center visibility, calendar, package status, navigation, Kotlin compile and recurrence-test fixes.
- Requesting one grouped no-APK CI run on this exact head. No APK, emulator or device test.


## Pass 67 — repair exact-head CI failures
- Fixed the DataStore plan-list type inference by materializing the typed list before filtering with an explicitly typed lambda.
- Added the Compose layout `weight` extension import required by the reader surface.
- Strengthened the custom weekday schedule test to assert the exact expected ISO dates (2026-12-02, 2026-12-04 and 2026-12-07), not merely weekday numbers.
- CI run `52511111875` had failed at these compile/test gates; exact-head verification is required before treating the centers as validated.


## Pass 68 — visible center navigation
- Added a horizontally scrollable section navigator below the dashboard search. Each chip shows the number of centers in that section and jumps directly to it, so lower sections are discoverable without relying on manual long scrolling.
- The dashboard still lists all 16 destinations and retains search filtering; the quick navigator follows the filtered section list.


## Pass 69 — dashboard quick-nav compile review
- Added the explicit Material 3 `TextButton` import required by the new section jump chips. This was caught during source-level review before accepting the pending CI run.


## Pass 70 — exact-head verification hold
- Source changes for Passes 67–69 are committed on this branch. The workflow for the preceding head was cancelled when the branch advanced; no successful CI result exists yet for the current head.
- Do not advance this branch again until the new exact-head verification run completes, so its result cannot be invalidated by another push.
- No APK build and no emulator run.


## Pass 71 — final verification checkpoint
- Source tree now includes the calendar safety fix, visible package-center loading/retry states, truthful capability labels, Tasmee comparison-state visibility, and dashboard section quick-jump navigation.
- Kotlin compile and test fixes from Pass 67 are included. This checkpoint is the final push before CI; do not advance the branch until its run finishes.


## Pass 75 — exact-head CI and focus Back correction (2026-12-29)
- Exact-head verification run `52532921866` passed on commit `f1a6f4d98092ac975246673f94b2d6367bb9dba4`: unit tests, Android test compilation, Kotlin Debug/Release compilation, lint, and Quran source/package validation all succeeded. APK and emulator jobs were skipped.
- Static reader review found the Focus floating Back button bypassed the staged Back handler and exited the reader immediately. Updated it to use the same staged handler as Normal/Expand, so Focus → Expand → Normal → exit is consistent.
- Fix commit: `0ffb3299218e16b1467ea6f5f16f510b22605c70`. Exact-head verification is pending. No APK/emulator/device test.

- Follow-up: added a reader-scoped system BackHandler while presentation stage is expanded/focus, so Android system Back now unwinds stages before the host's generic center-exit handler. Commit `c32a85ba865df02176fad698564d35a1e6267a3e`; exact-head verification pending.


## Pass 64 — staged BackHandler dependency repair (2026-12-29)
- Exact-head CI `52540227224` exposed a missing module dependency: `BackHandler` requires `androidx.activity:activity-compose` in `:quran-reader-ui`, even though the host app already declared it.
- Added the matching pinned `1.10.0` dependency to the reusable reader UI module (commit `9465716d1e87f8ae6d99ece6af793d3457f6bdf0`).
- Recorded the failure and repair in `CURRENT_MUSHAF_COMPLETION_AUDIT.md`. New-head CI has not yet run; do not mark the BackHandler fix verified.
- Viewport audit confirms stages 1 and 2 still request the same QVP MAGNIFY mode and `fillHeight = false`; stage 1's width-first expansion remains an open P0 item pending measured implementation. No APK, emulator or device test.


## Pass 65 — distinct Stage 1 page layout (2026-12-29)
- Stage 1 now enables QVP 0.11.0 native `fillHeight`; Stage 0 remains printed-fit and Stage 2 remains focus with no frame/chrome. QVP re-layouts and resets the view when the flag changes.
- Important boundary: QVP `fillHeight` opens line leading to fill vertical space without stretching glyphs; it does not widen the printed page. Width-first viewport optimization and measured phone/tablet bounds remain open. No device acceptance.
- Source commit: `9d92be772de2e0054a0b8688ed176f4c5c6952bd`. Exact-head CI pending; no APK or emulator.



## Pass 66 — canonical sidecar shared-ID check (2026-12-29)
- QVP's published data format includes `w`, the quran-text shared word number. The adapter now requires it and validates it against the Hafs mapping for every sidecar key; a mismatch regression test was added.
- The all-604 real-sidecar archive-backed test will verify the pinned release when CI downloads it. Exact-head CI pending; no APK/emulator.


## Pass 67 — QVL page-pair integrity gate (2026-12-29)
- Release verifier now validates QVL1 header length, format version, embedded page number and full page identity set for all letter layers present. Exact-head CI pending.


## 2026-12-29 — Stage 1 provisional acceptance / Stage 2 translation installer
- Exact-head verification for 36fdb0589d0a60b29484f2e90130458d38d45ffa completed successfully in GitHub Actions run 52567320173 (Kotlin compile, unit tests, Android test compilation and lint; Quran source/package verification passed).
- The user approved provisional closure of Stage 1 on CI alone. Physical phone/MatePad acceptance is deferred to final acceptance; no APK or emulator was created.
- Stage 2 now has a QuranEnc.com translation catalog and offline package path: source catalog retrieval, per-surah JSON snapshots, exact source response retention, Hafs/Kufi 114-surah / 6,236-ayah coverage validation, source-version recheck before install, resumable staging, atomic update, offline lookup, edition selection and removal.
- QuranEnc content is not modified. Publisher, edition title, version, source URL, footnotes and source terms are retained with each installed package. The new installer is awaiting exact-head CI and a first real download validation.
- Stage 3 tafsir editions and offline lookup are already implemented: Al-Muyassar, Al-Baghawi, Al-Saadi, Al-Tabari and Ibn Kathir. Current CI verified the pinned tafsir archives and package sources.
- Stage 4 remains open: Tajweed scheme is available, but automatic difficult-word highlighting still needs to be wired to verified word IDs during page load/navigation.
- Stage 5 remains open for recording-specific offline redistribution rights, approved private/offline Tasmee recognition, and final accessibility/device acceptance.
- No APK, emulator, branch change or merge to main.

- Stage 4 wiring: each reader page now derives difficult-word highlights from the installed, integrity-verified word-meaning package. Only exact QVP word keys whose source word matches the unchanged word text are highlighted; non-difficult and mismatched words are excluded. Added domain test coverage. Exact-head CI pending.

- Tasmee ASR candidate assessed: Tilawi FastConformer Quran model (CC BY 4.0, ~88 MB ONNX weights) with MIT-licensed on-device CTC/verse-matching core; source reports local inference and conservative no-match behavior. Integration still requires a Kotlin/ONNX runtime adapter, model/package integrity metadata, CPU/RAM/battery profiling on the target MatePad, and app-level attribution. No model shipped yet.
- Audio offline-rights gate remains open: MP3Quran API documentation identifies the API itself as UNLICENSED; that is not a recording-specific grant for offline redistribution. Keep the existing offline audio path gated pending explicit rights confirmation for the actual recordings.


## Pass 77 — translation center compile repair and opt-in entry (2026-12-29)
- Corrected the translation screen's repository reference to use the existing same-package `QuranStandaloneDownloadRepository`; removed the invalid Compose `weight` import while retaining RowScope usage.
- Added the missing `onOpenTranslations` contract and visible opt-in navigation from the existing download center to the translation center.
- No new module, screen route, storage root or download manager was introduced. No content package is bundled or auto-downloaded; the user explicitly chooses each optional package.
- Exact-head no-APK CI is required. No APK, emulator/device test or merge to `main`.


## Pass 78 — explicit opt-in for optional reader assets (2026-12-29)
- Removed the hidden network-install fallback from page loading for Tajweed scheme data and Quran ornaments. Reader page navigation now reads only already-installed, verified files.
- Enabling either optional setting opens a confirmation dialog. The user must press “تنزيل وتفعيل” before the existing downloader runs; “ليس الآن” leaves the asset disabled and the Mushaf remains readable.
- Added a local-only verified ornament cache read and tests proving missing/corrupt optional assets are rejected without fetching.
- Base APK remains free of optional translation, tafsir, word-meaning, Tajweed, ornament, recitation and ASR packages. No background or first-launch package downloads; optional downloads require an explicit user action.
- CI pending. No APK, emulator/device test or main merge.


### Pass 79 — تنظيف ذاكرة الزخارف التالفة
- فشل تحقق 899faa4 في اختبار `invalidCachedOrnamentsAreRejectedAndRemoved`: الملف ذو الحجم غير الصحيح كان يُرفض دون حذفه.
- عُدّل `QuranWsOrnamentsRepository.readInstalledBytes()` لحذف الملفات غير المطابقة للحجم، وكذلك الملفات التي يتعذر قراءتها، قبل إرجاع عدم التثبيت.
- الإصلاح محفوظ في `a7f83b1076eb3bdaf69e6fa3afcc0e0e6f0ad727`؛ إعادة تحقق `[verify]` مطلوبة على هذا الرأس.
- لا APK ولا محاكي، ولا تنزيل تلقائي.


## Pass 80 — بوابة حجم محرك ASR على Android (2026-12-30)
- اجتاز الرأس `938548f253133742ba4e676c2431e4d26c289056` تحقق CI الكامل بنجاح: اختبارات الوحدة، تجميع Android tests، Kotlin compilation وLint، مع تحقق حزم ومصادر القرآن.
- فحص تكامل التسميع أكد أن التسجيل المحلي والخصوصي موجودان بالفعل، لكن حالة المقارنة النصية ما زالت `UNAVAILABLE` ولا يوجد محرك تعرف فعلي.
- رُفض إدخال حزمة ONNX Runtime Android القياسية في التطبيق الأساسي مبدئيًا: بيانات Maven العامة تعرض AAR بحجم يقارب 43.5 MB للإصدار 1.28.0؛ هذا حجم ملف AAR المنشور وليس قياسًا لزيادة APK النهائية.
- الخطوة الفنية التالية المحددة: استخراج قائمة العمليات المطلوبة فعليًا من نموذج FastConformer ثم تقييم ONNX Runtime Mobile ببناء مخفّض العمليات أو تسليم محرك مستقل اختياريًا، مع قياس الحجم النهائي ودعم ARM64/HarmonyOS قبل أي اعتماد.
- لم تُضف أي dependency أو module، ولم يُنزّل النموذج، ولم يُنشأ APK أو يُشغّل محاكي. لا تغيير في التسجيل المحلي الحالي.


## Pass 81 — ASR model operator audit and first Kotlin decoding core (2026-12-30)
- Added an isolated no-APK GitHub Actions audit. It resolves and verifies the official Tilawi model at immutable revision `e9448a0e84f3adb64c28b7a8db501dd8e0e59a84`, SHA-256 `4767182cd92975869f81a7e32700b14ca2b04e8dc97a15ff220a8697f4639488`, size 88,307,366 bytes. Audit workflow run `52688574322` passed and uploaded artifact `tasmee-asr-runtime-audit`.
- Exact model graph uses 40 operators across `ai.onnx:17` and `com.microsoft:1`; critical custom-domain op: `MatMulNBits`. Model I/O: 16 kHz mono raw waveform contract `audio_signal FLOAT[batch,time]`, `length INT64[batch]`, output `log_probs FLOAT[batch,frames,1025]`.
- Added pure Kotlin `QuranTasmeeArabicNormalizer` and `QuranTasmeeCtcDecoder`, plus unit tests. These provide normalization and greedy CTC token decoding only; no neural inference or automatic attempt grading is connected yet.
- Delivery architecture corrected for Android security: no arbitrary network-downloaded native libraries. Build a pinned, reduced-operator runtime into the app only after footprint/ABI proof; keep the 88 MB model and tokenizer/Quran assets optional, checksum-verified user downloads.
- Exact-head Android no-APK CI for the new Kotlin decoder tests is pending. Next: custom Android ORT build using the generated operator config, with special verification of `com.microsoft::MatMulNBits`; then wire local inference and word-level judge.
- No APK, emulator, user-device model download or main merge.
- Verification request: run exact-head Kotlin compilation, unit tests, Android test compilation and lint for Pass 81; no APK or emulator.


## Pass 82 — Quran location and word-level feedback foundations (2026-12-30)
- Added `QuranTasmeeVerseMatcher` to locate transcript fragments against supplied canonical ayah text with similarity and ambiguity-margin gates. Short/ambiguous inputs produce no match.
- Added `QuranTasmeeAttemptJudge` for word alignment: exact matches, uncertain substitutions, internal omissions, insertions and unattempted tail. It withholds score when substitutions remain uncertain.
- Added regression tests for matching and feedback edge cases. These classes are not wired to audio inference or UI yet.
- Exact-head no-APK CI is required before treating this pass as verified. No APK/emulator/device tests.
- Verification requested for Pass 82 exact branch head: unit tests, Kotlin compilation, Android test compilation and lint only; no APK.


## Pass 83 — Pinned reduced Android runtime build
- Added an automated custom ONNX Runtime v1.28.0 build job, ARM64-only, MinSizeRel, extended minimal, driven by the exact SHA-verified FastConformer operator config.
- Explicit pre-build gate confirms `com.microsoft::MatMulNBits` is included. Post-build gate checks AAR contents and records size/SHA-256.
- Workflow run `52690063480`: model audit passed; custom Android AAR build is still in progress. No output size or success claimed yet.
- Runtime remains separate from the app dependency graph until the AAR is verified. No APK/emulator/device test.
- Exact-head validation requested for Pass 82: unit tests, Kotlin compilation, Android test compilation and lint only; no APK or emulator.


### Pass 83 — first build attempt diagnosis
- First custom AAR build failed before native compilation due to upstream ORT v1.28.0 Android Dockerfile selecting Ubuntu 20.04/Python 3.8; ORT helper code uses `set[str]` syntax requiring Python 3.9+.
- CI now patches only the ephemeral build container base to Ubuntu 22.04/Python 3.10; pinned ORT source, model, and reduced operator config remain unchanged.
- Retry run `52690499231` is pending. No runtime AAR produced yet.


## Pass 84 — bounded audio preparation and feedback persistence (2026-12-30)
- Added domain speech detector, bounded 20s/2s-overlap window planner and conservative transcript stitcher.
- Added separate passage score and whole-passage score to the word judge; uncertain substitutions suppress both scores.
- Extended `QuranTasmeeAttempt` with backward-compatible local transcript, score and per-word feedback fields; added legacy JSON decoding tests.
- Added unit tests for audio gating, chunk planning/stitching, model compatibility and score semantics. Exact-head verification pending.
- The current recorder stores AAC/M4A at 44.1 kHz; model input is raw mono 16 kHz float32 PCM. MediaCodec decoding/downsampling and ONNX session adapter are not implemented yet.
- Exact-head verification requested for Pass 84: quran-domain tests, Kotlin compilation, Android test compilation and lint only. No APK or emulator.
- Pass 84 exact-head CI run `52690973842` is queued for quran-domain tests, Kotlin compilation, Android test compilation and lint; APK and emulator jobs are not requested.


## Pass 85 — pinned ONNX input/output contract
- Added `QuranTasmeeModelContract` with exact input/output tensor names, 16 kHz sample rate and 1,025 CTC classes.
- CTC blank token is explicitly pinned to ID 1024 rather than inferred from vocabulary contents.
- Added unit tests for tensor shape and PCM validation. No ONNX session is connected yet.
- Exact-head CI requested for Pass 85: domain tests, Kotlin compilation, Android test compilation and lint only. No APK or emulator.


## Pass 86 — local audio decoding and resampling
- Added band-limited mono 16 kHz PCM resampling with anti-alias filtering and unit tests.
- Added Android MediaExtractor/MediaCodec decoder for private M4A/AAC recordings, with 3-minute and 64 MiB bounds, local downmix/resampling and silence rejection.
- New recordings are configured for mono 16 kHz AAC/64 kbps; older 44.1 kHz recordings are supported by the resampler.
- Audio decoder is not yet connected to attempt save/review; ONNX runner and device acceptance remain pending. No APK/emulator.
- Exact-head Pass 86 verification requested: Kotlin tests/compilation, Android test compilation and lint only. No APK or emulator.
- Recording compatibility fallback added after Pass 86: prefer 16 kHz mono AAC, fall back to 44.1 kHz mono AAC if unsupported; request exact-head no-APK verification.
- Calibrated the resampler passband regression threshold against the 1 kHz reference tone; exact-head no-APK verification requested again.
- Audio safety: recordings beyond the 3-minute processing limit are rejected with a clear message; the decoder never silently truncates a recitation.
- Exact-head Pass 86 verification requested after adding explicit duration rejection; tests/compilation/lint only, no APK.


## Pass 87 — mid-ayah start alignment
- Extended the canonical ayah matcher to return a word-start offset and reject repeated phrase ambiguity inside the same ayah.
- Extended word judge to treat words before the detected start as unattempted, while preserving omission detection only after the reciter begins.
- Added regression tests for the detected offset, ambiguous repeated phrases and partial-start scoring.
- Exact-head no-APK CI pending.
- Exact-head Pass 87 verification requested: domain tests, Kotlin compilation, Android test compilation and lint only; no APK/emulator.
- Latest exact-head verification: run `52692230354` (Pass 87), queued/in progress; unit tests, Kotlin compilation, Android test compilation and lint only. No APK/emulator.
- Reduced ARM64 ONNX Runtime retry: run `52690499231`; model audit passed, custom AAR compilation is still in progress. No size or AAR success claimed yet.



## Pass 88 — consecutive-ayah Tasmee matching (2026-12-30)
- Added a bounded multi-ayah transcript locator for up to six consecutive ayahs within one surah. Character n-gram overlap narrows candidates before word-level fragment alignment.
- The result reports the actual starting and ending ayah plus exact word offsets, including when the recognized fragment starts midway through an ayah.
- Ambiguous repeated starts and equally plausible matches at different locations are rejected; cross-surah spans are intentionally not guessed.
- Added tests for a phrase spanning ayahs 2:2–2:3 and duplicate candidate rejection across surahs.
- This is text-level matching only. CTC reference-table-assisted acoustic candidate retrieval and upstream golden-suite parity remain pending.
- Exact-head no-APK CI required. No APK/emulator/device test; no main merge.


### Pass 88 follow-up — CI compile correction and offset precision
- The prior exact-head CI run 52692230354 exposed two Kotlin nullable-index compile errors in QuranTasmeeAttemptJudge; both were corrected by explicit non-null indexing after the operation-specific guards.
- The multi-ayah result now exposes both ayah-local offsets and passage-relative start/end word offsets, so a mid-ayah start can be aligned against the full concatenated canonical passage without offset ambiguity.
- Added a regression test for a fragment beginning inside ayah 2 and continuing into ayah 3.
- Latest exact-head no-APK verification requested after these changes; no success claimed until CI completes. No APK/emulator.


### Pass 89 — optional dynamic ONNX runner (2026-12-30)
- Built and inspected the reduced ONNX Runtime v1.28.0 AAR. The archive is 2,014,268 bytes and contains ARM64 only; the native core library is 4,628,064 bytes and JNI bridge is 107,568 bytes. The reduced operator config includes `com.microsoft::MatMulNBits`.
- Added `QuranTasmeeOnnxRunner`, which loads the Java API jar and native libraries from the installed optional package through `DexClassLoader`. No ONNX classes or native libraries are bundled in the base APK by this implementation.
- The runner validates ARM64 availability, model input/output names, tensor dimensions, PCM values, and finite output values; it uses a conservative 2-thread CPU session and serializes inference calls.
- The runner is not yet connected to the recording/review flow because the user-initiated ASR package installer and verified model/vocabulary bundle are still pending. No inference/device result is claimed.
- Exact-head no-APK CI required. No APK/emulator; no main merge.


### Pass 90 — verified ASR asset loader (2026-12-30)
- Added a package-side loader for the pinned Tilawi assets: model, SentencePiece vocabulary, CTC verse-token table, canonical verse reference, and Tanzil notice.
- Loader verifies the exact model byte size and SHA-256, 6,236 unique ordered ayahs across 114 surahs, per-ayah CTC token presence/ranges, vocabulary bounds, and sampled token-to-text round trips.
- Matching text derived from CTC token references is used only for recognition; the Quran reader's canonical display text remains unchanged.
- Package installer/atomic promotion is still pending; no automatic or first-launch downloads. Runner/loader not yet connected to the recording UI. No inference or device validation claimed.
- Exact-head no-APK CI required; no APK/emulator, no main merge.


### Pass 91 — optional ASR package lifecycle (2026-12-30)
- Added safe ZIP extraction with path traversal/duplicate/size guards, manifest file-set equality, per-file SHA-256 validation, staging directory, atomic promotion, rollback, and removal.
- Added a resumable WorkManager downloader using the existing pinned HTTPS downloader and trusted GitHub release hosts. The expected package size/SHA remain intentionally unset until the first complete package build succeeds.
- Added the optional ARM64 ASR entry to the existing Downloads center, including download/cancel/remove state and storage checks. No new download center or background/first-launch download.
- Extended the pinned model audit to verify all five Hugging Face assets, 6,236 verse references, 114-surah ordering, vocabulary IDs and CTC table coverage; added a package assembler and release workflow. The package build/release has not completed yet.
- No recording/review inference integration, APK, emulator or device validation yet.


### Pass 92 — recording-to-review ASR pipeline (2026-12-30)
- Added a service that decodes the private AAC/M4A recording to 16 kHz mono PCM, processes bounded 20-second windows with 2-second overlap, runs the optional ONNX model, CTC-decodes each window, stitches overlap text, then performs conservative consecutive-ayah matching.
- Connected the saved recording flow: when the optional ASR package is installed, recognition runs locally after save. No audio/transcript is sent to a server. Without the package, the attempt remains NOT_RUN.
- Added a mapper that scores only when the recognized span is fully inside the selected contiguous ayahs. Word feedback is mapped against the reader's canonical Hafs text; substitutions remain uncertain, and the original Quran display text is not modified.
- The pinned model/text asset audit now passes. The custom ARM64 runtime AAR build is queued/in progress; package release and the app's pinned download size/SHA remain pending.
- Exact-head no-APK CI required. No APK/emulator/device test; no main merge.


### Pass 92 follow-up — package lifecycle hardening
- The Downloads center only enables ASR download when both the package byte size and a valid 64-character SHA-256 are pinned. They remain disabled until the first package release is built and inspected.
- Removing the package closes the active ONNX session before deleting installed files.
- Package audit passed for the pinned Hugging Face model and all text assets; the ARM64 custom runtime build is still in progress. No package release/hash has been claimed.
- Exact-head no-APK CI is pending for the recognition pipeline, package store/worker, and UI wiring. No APK/emulator/device test.


### Pass 93 — Tasmee review presentation (2026-12-30)
- Replaced the review action's manual-mistake-only dialog with a session review view showing the locally recognized transcript, attempted/full-passage scores when defensible, and word-by-word statuses.
- Word statuses are deliberately cautious: apparent omission/insertion, uncertain, unattempted, and exact match; no automatic “wrong” judgment for an uncertain acoustic substitution.
- Manual mistake entry remains available from the same review dialog.
- Exact-head no-APK CI pending. Optional ASR package build/release remains in progress; download stays disabled until the exact package size and SHA-256 are pinned. No APK/emulator/device test.


### Pass 94 — long-recitation and Basmala alignment
- The span locator now accepts a single-ayah recording as well as multi-ayah passages.
- Added a conservative stitcher for matched overlapping 20-second windows. It combines only same-surah contiguous spans and rejects gaps or cross-surah jumps; this supports recordings longer than one six-ayah window without an unbounded quadratic search.
- Corrected the model/reference alignment for the four-word Basmala prefix included by the Tilawi CTC reference on surah openings (except Al-Fatiha and At-Tawbah). Scoring strips only the model-side prefix when it is present; displayed Quran text remains unchanged.
- Added tests for single-ayah matching, contiguous long-window stitching, and gap rejection.
- Package build/release and exact-head no-APK CI remain pending. No APK/emulator/device validation.


### Pass 95 — package verification and memory bounds
- Changed CTC reference loading to a streaming JSON reader; only the 6,236 single-ayah references are retained instead of materializing all 35,717 span entries in memory.
- Package integrity is checked once in staging, including the pinned model digest from the manifest; atomic rename is then verified without hashing the 88 MB model a second time.
- Added the alternate GitHub release-asset redirect host to the downloader allowlist.
- Exact-head no-APK CI pending. Optional ARM64 runtime build/package release still in progress; package size/SHA remain unset. No APK/emulator/device test.


### Pass 96 — CTC integrity and process-safe runtime reuse
- The ASR asset loader now streams the 35,717-entry CTC table and retains only the 6,236 single-ayah references. It validates every reference by decoding its token sequence and requiring an exact normalized round-trip to the pinned Quran text.
- The process-wide ONNX classloader/environment is reused across recording sessions; closing a session no longer attempts to reload the same native libraries through a new classloader.
- The model-only Basmala prefix is removed from scoring only when present, and canonical Hafs word display tokens remain aligned after pause/ornament mark filtering.
- ARM64 runtime AAR build remains in progress after model audit/config verification passed. Combined package/release and exact package download pin remain pending. Exact-head no-APK CI pending; no APK/emulator/device test.


## Pass 97 — ASR runtime build and delivery gate (2026-12-30)
- Successful workflow run: 52730534234. Jobs for model/operator audit, reduced ARM64 AAR build, package assembly, artifact upload and prerelease publishing all completed successfully.
- Reduced ONNX Runtime v1.28.0 AAR: 2,014,268 bytes; SHA-256 e99887c9a1ce88eb5fbf78093044b3cc40075e60fa5b2ee1912fbeebd5999adc. Required JNI bridge presence is verified by the package assembler.
- Optional combined package v1.0.0: 94,445,500 bytes; SHA-256 a0f609aa25ede9fad1636b723cd54468c505c5d71fbca4bfcd92c54952443c54; prerelease published at tasmee-asr-package-v1.0.0.
- Important: release is not enabled in the app. Package contract remains deliberately unpinned (0 bytes / empty SHA) because it contains executable runtime files loaded dynamically from downloaded app-private storage. This delivery method is not accepted.
- Next: bundle the reduced runtime as part of the signed app installation/build dependency, keep only model/text assets optional, migrate runner to the packaged ONNX API, then run exact-head no-APK verification. Device inference and held-out recitation acceptance remain open.
- No APK, emulator or device test; no merge to main.


## Pass 98 — device feedback: reader, text package and Tasmee access (2026-12-31)
- Captured the MatePad acceptance findings: Uthmani text package was not present/visible as installed; Focus rendered smaller than Expand; 3D ayah/header treatment was rejected; approved outer frame/header styling was absent; Tasmee entry was not discoverable from the reader.
- Reader: both Expand and Focus now use QVP viewport-aware fill-height layout. Focus removes the frame and chrome, so it receives the larger usable viewport. Replaced the generic border with the already-approved Mushaf frame artwork, sourced from the existing Azkar resource rather than duplicating artwork.
- Reader visual treatment: disabled raised 3D markers/header effects and removed their controls; old persisted 3D preferences are migrated to flat rendering. Added a direct reader-toolbar route to the Tasmee center.
- Text package diagnostics: the reader now explicitly reports when the Tanzil Uthmani package is not installed. Quran text download/install failures are returned through WorkManager output data and shown in the download center instead of a generic silent failure.
- Tasmee: the center now distinguishes recording availability from local recognition-engine installation, provides a direct download action when needed, and explains that recognition runs locally after a recording is saved.
- Verification boundary: source changes only at this point. Exact-head CI and compile checks are pending; no APK, emulator or device acceptance has been run. No merge to main.

- Verification request: run exact-head no-APK CI for Pass 98 on this branch; do not build an APK or start an emulator.

- Tasmee follow-up: the center now shows an in-progress state during on-device recognition and prevents starting a second recording until analysis finishes. This is UI feedback only; actual recognition still requires a valid installed package and device microphone/audio acceptance.

- Added a direct reader-settings action to download the optional QVO ornament set, making the decorative surah headers available without toggling the ornament setting off and on. The approved outer frame is bundled from the existing approved artwork; QVO remains a user-initiated optional download.

- Final verification request after the Pass 98 reader/Tasmee follow-ups: exact-head Kotlin tests, Android compilation and lint only. APK and emulator remain disabled.


## Pass 99 — repository audit and recovery of reader/Tasmee workflows (2026-12-31)

- Audited the existing implementation before editing. No new source, module, screen, package, or workflow path was created. The active implementation remains in `:quran-domain`, `:quran-data`, `:quran-reader-ui`, and `:quranApp`; archived legacy copies remain under `docs/standalone-quran/archive` and were not reactivated.
- Uthmani text package audit: the signed catalog already contains `tanzil-hafs-uthmani-v1_1` (Tanzil, Hafs, 308,299 bytes). Existing `QuranStandaloneDownloadRepository`, `QuranPackageDownloadWorker`, and `QuranOfflinePackageRepository` already provide the download/install path into the same `filesDir/quran/offline-hafs-package.zip` store used by the standalone host. The reader was already checking this store, but the missing-package message did not offer a direct action. Added a direct link to the existing Downloads center and made all validation/hash/size failures actionable in WorkManager output. No second text store or downloader was added.
- Tasmee audit: the model/data package v1.1.0 and build-time ARM64 ONNX Runtime AAR v1.1.0 are already published and pinned. The app uses direct `ai.onnxruntime` imports; downloaded content contains model/text assets only. The Tasmee center previously refreshed installed-package state only while the Downloads/translation/tafsir centers were open, and analysis failures were silently reduced to `UNAVAILABLE`. It now refreshes readiness and work status on entry, reports analysis errors, and exposes retry analysis for saved private recordings after the package is installed. The automatic post-recording path uses the same retryable analysis function.
- Reader feedback follow-up: Focus and Expand both use QVP fill-height; Focus removes the outer frame/chrome. The approved Azkar frame asset is reused by the existing reader module, 3D effects remain disabled, and the optional QVO surah-header package has a direct manual download action. These are source-level fixes, not visual device acceptance.
- Exact-head CI: run `52919671413` passed signed catalog, Quranpedia archive, Quranics V5, QVP 604-page release, Tajweed payload and Tanzil source-package validation before the Kotlin/test/compile/Lint stage. The run was superseded by subsequent source commits; a fresh exact-head run is required. No APK, emulator or device test was run.
- Remaining acceptance: confirm Tanzil package download/install/offline lookup on the Huawei device; test microphone permission, recording, local ONNX session creation, inference and retry on saved recordings; measure Normal/Expand/Focus page bounds and verify frame/QVO composition in portrait/landscape; complete held-out recitation evaluation and device memory/performance checks. Translations, tafsir, recitation downloads (rights), study-center end-to-end and accessibility acceptance remain separate product gates.
- No merge to `main`; no new path; no APK or emulator.


## Pass 100 — restore canonical reader header metadata (2026-12-31)

- Found a concrete unfinished reader detail during source audit: `QuranReaderSurfacePage` defaulted to the generic name `مصحف المدينة`, and `:quranApp` did not populate the surah, juz or hizb fields even when the verified Tanzil text package was installed. The header therefore could not show the actual surah and location.
- Moved the already-existing 604-page Madinah surah-name, surah-start-page and juz-start-page tables from the Azkar reader into the existing shared `QuranWsHafsTextSource`. Updated the Azkar reader to consume that same shared source and removed its duplicate tables; no new file or parallel mapping was created.
- The standalone reader now derives the current page's surah name, juz and hizb from the installed verified text package. If the optional text package is absent, it falls back to the same shared Madinah page map for surah and juz, so the header is still meaningful.
- Added unit coverage for known surah/juz page boundaries and invalid metadata lookups. Exact-head CI is pending.
- This fixes metadata plumbing only; final frame, header typography, page scale and portrait/landscape composition still require visual acceptance on the Huawei MatePad. No APK/emulator/device test or main merge.


## Pass 101 — exact-head CI and flat-reader controls (2026-12-31)
- Exact-head no-APK CI passed on commit `cbaa9857c4426d908c7f0f8f8e35f7ad08ad4157`, run [52951223252](https://github.com/Mohammedazizhedia/Azkar/actions/runs/52951223252): Quran source/catalog/package validation, unit tests, Android test compilation, Kotlin compilation and lint all succeeded.
- The all-surah round-trip test now correctly accounts for multiple short surahs beginning on the same printed Madinah page; it does not alter the shared page map.
- Static audit found stale 3D controls in the standalone settings screen even though the reader intentionally forces flat markers and headers. Removed those inert controls; the flat reader preference remains enforced by the existing settings store and reader surface. This small follow-up is awaiting exact-head CI.
- QVP stage audit: Expand and Focus currently request the same MAGNIFY zoom step; Focus gains viewport by removing chrome/frame, while fill-height changes line leading and does not independently widen glyphs. The reported zoom-level ordering and actual page bounds therefore remain unaccepted until measured on the MatePad.
- Still open: verify the Tanzil Uthmani package download/install and offline reading; test Tasmee package installation, microphone recording and local ONNX inference; measure Normal/Expand/Focus and frame/header composition in portrait/landscape on the Huawei MatePad.
- No APK, emulator, device test or merge to `main`.

## Pass 102 — zoom correction and exact-head verification (2026-12-31)
- Exact-head no-APK CI run [52959184894](https://github.com/Mohammedazizhedia/Azkar/actions/runs/52959184894) passed on commit 3aeed58d72493bed78148e3693a55b4c01c62b25: Quran source/catalog/package validation, unit tests, Android test compilation, Kotlin compilation and lint all succeeded.
- Reader zoom now uses the existing QVP STEPPED mode and exposes four levels: printed/original plus three additional zoom steps. Expand and Focus no longer hard-code the same magnification step; the selected level is passed through the existing reader settings.
- Corrected the QVP step upper bound: zoomSteps excludes printed step zero, so the valid selectable range is zero through zoomSteps.size. This restores access to the final zoom level.
- This is source and CI verification only. Visual page-width/height, text clipping, frame fit and mode ordering still require Huawei MatePad portrait/landscape acceptance. Uthmani package installation and Tasmee local inference also remain device acceptance items.
- User requested an APK after the successful code gate. Build the standalone debug APK from this branch; do not run an emulator or merge to main.

## Pass 103 — standalone APK artifact verified (2026-12-31)
- Build workflow run [52963268222](https://github.com/Mohammedazizhedia/Azkar/actions/runs/52963268222) completed successfully on branch `standalone-quran-app`, exact head `03562c8911c0b427b8fb36dfda01b4c397f0faae`.
- Artifact: `quran-standalone-debug-apk-2` (artifact ID `18329116571`); contained `Quran_Standalone_v13.0.0_build41_debug.apk`, 26,485,165 bytes.
- APK SHA-256: `415718493eddf02a1dd5c386f96e9af57ea08f3d2b948cf6fa40953ff1871a60`. Artifact ZIP SHA-256: `3145392f2a4156e8ac2b826e6c82a25ca71d5739001a2e7b207a0506dddb2517`.
- Build report identifies applicationId `ai.bfb.azkar.quran.standalone`, version `13.0.0`, build `41`, debug variant. Workflow signature verification succeeded: APK Signature Scheme v2, one Android Debug signer.
- APK workflow did not execute tests or emulator. Tests/lint are covered by preceding exact-head verification run `52959184894`; no physical-device acceptance is claimed. Huawei MatePad visual zoom/layout, Uthmani package install/offline reading, and local Tasmee inference remain to be checked by the user.
- No merge to `main`; current working branch remains `standalone-quran-app`.

## Pass 104 — standalone reader feature reliability (2026-12-31)

- ASR diagnosis: the app's pinned ONNX model is a raw .onnx file, while the previous Android runtime was built with --minimal_build extended. The runtime audit workflow now builds the ARM64 runtime with the full ONNX model loader and a model-derived reduced operator set. Runtime build run 52966725795 is in progress. Do not change the app's pinned AAR size/SHA until the new artifact report is available and verified.
- Ornament rendering: QVP native surah frames are suppressed only after the optional QVO ornament dress succeeds. If QVO parsing/dressing fails, the original frames remain visible. The approved overlay frame now preserves its aspect ratio rather than stretching to the viewport.
- Ornament composition: the approved static frame is the single page frame; QVO page-frame dressing is explicitly disabled to prevent a second, misaligned frame. QVO ayah markers and surah headers remain enabled.
- Tajweed alignment: QTD1 spans now match the canonical QVP surah:ayah:word identity instead of relying on the renderer's display-word index. Unit coverage was added for canonical one-based identity parsing. QTD1 marks-only records now use QVP letter metadata to select only mark paths at the verified QPC offsets; ordinary spans use the word-character selector.
- QVP text integration: the page archive already contains all 604 verified .words.json sidecars, but the reader previously loaded only .qvp and .qvl files and never called QvpPage.attachWords. QuranWsPageStore now reads and hash-verifies page, word sidecar and letter layer together; the reader attaches the words sidecar before the letter layer and uses QVP's rasm_uthmani word form for difficult-word alignment. This supplies the page's Uthmani/qpc text forms and enables the letter selectors used by Tajweed.
- Difficult-word colors: Uthmani and QVP word strings are compared after removing optional combining marks/tatweel and normalizing alif-wasla; the canonical word identity remains mandatory. The Quranics V5 package is now listed separately from the base Uthmani text entry even though both use the same underlying package ID. Download state uses a unique visible-row key, and removal is disabled for the word-meaning row to avoid removing the shared Uthmani archive.
- Download network policy: the small user-requested Tanzil text archive (308 KB) and Quranics word-meaning archive (under 1 MB) now use any connected network, avoiding an unmetered-only queue. Large Mushaf page and ASR downloads remain unmetered by default; no download is automatic.
- Uthmani text integration: each QVP page's verified .words.json sidecar now attaches before its letter layer, exposing rasm_uthmani and qpc forms to the reader. The separate Tanzil archive supplies the offline ayah corpus, metadata and Quranics word meanings. A text-only reader mode is not currently present; confirm whether that is what the user expects.
- Verification state: source changes are committed to standalone-quran-app; Kotlin/tests/lint CI is pending. No APK was built, no emulator was run, and no device acceptance is claimed.


## Pass 105 — reader presentation and optional-data diagnostics (2026-12-31)
- Replaced the viewport-sized approved bitmap frame overlay with the existing QVP-native QVO page frame. The page border, surah header and ayah ornaments now share the engine's printed-page geometry; Focus mode still suppresses the outer page frame.
- Preserved the approved source page artwork and QVP-native surah-frame fallback when the optional ornament set is absent or rejected.
- Made the missing Quranics V5 dependency explicit in the reader status when the active Tanzil package has no difficult-word records, with the exact download package name so the user can install it from Downloads.
- Clarified the missing Uthmani corpus message when the page archive is present but the Tanzil text package is not installed.
- ASR: the old 2,014,268-byte minimal AAR remains the app's current pin and is not accepted as the fixed runtime. The audit workflow now triggers on ASR app integration changes and is being rerun to build the full ONNX loader with model-reduced ARM64 kernels. Do not update the app pin until the new AAR artifact's exact size, SHA-256 and contents are verified.
- CI for the reader/UI changes is requested on exact HEAD. No APK, emulator, or device acceptance is claimed.


## Pass 106 — optional reader asset activation and retry UX (2026-12-31)
- Reader settings now expose a direct retry action for Tajweed data when Tajweed is enabled but the installed scheme cannot be read; the action reuses the existing consent-confirmed install path.
- The reader status row now offers direct navigation to Downloads for missing Quranics V5 difficult-word data as well as missing Tanzil Uthmani text.
- The optional asset states remain explicit: Tajweed and QVO ornaments are never downloaded automatically, and their existing confirmation dialog remains the only install entry point.
- The QVP-native page frame is used instead of a viewport-scaled bitmap overlay; the settings copy now accurately explains the fallback when the ornament package is absent.
- ASR full-loader AAR rebuild is being retried after a cancelled build step. The app pin is intentionally unchanged until the replacement artifact is published and independently verified.
- Exact-head verification is pending; no APK, emulator, or device acceptance is claimed.


## Pass 107 — exact QTD1 marks-only rendering (2026-12-31)
- QTD1 marks-only records now target QVP mark paths by their exact QPC offsets, including word-level marks, without recolouring the base glyphs.
- Ordinary QTD1 records continue to use inclusive QPC character-range selectors.
- This closes the previously incomplete mark-only path in the existing Tajweed renderer; exact-head CI is required before calling the code change verified.
- No APK, emulator, or device acceptance is claimed.


## Pass 108 — offline Mushaf page loading (2026-12-31)
- Removed the live signed-catalog dependency from loading an already-installed QVP page archive. The reader resolves its directory from the existing pinned Quran.ws page version, so a temporary catalog/network failure no longer blocks local reading.
- The reader-page effect no longer waits for a non-empty catalog; returning from Downloads reloads from local storage.
- Missing/corrupt QVP page data now reports a specific recovery message and retains the existing page-package download screen.
- Tanzil Uthmani text remains a separate optional corpus from the QVP printed-page archive; the reader surfaces a direct download action when that corpus is absent.
- Exact-head CI is pending; no APK, emulator, or device acceptance is claimed.


## Exact-head verification — 2027-01-01
- Verified branch head `5ec09f11e8a7dc3f4e823b851518924bb11e41e9` with workflow run `53044324629`.
- Kotlin compilation, unit tests, Android test compilation, lint, Quran package/content validation, and stable Debug signing-certificate verification all passed.
- Emulator instrumentation and APK packaging were skipped. This confirms source/build health only; it does not prove ONNX inference, Mushaf viewport fit, gestures, or content rendering on a physical device.
- Functional review resumed from the existing Tasmee ONNX runner and package contract; no duplicate runtime or model path was introduced.
- Signing gate remains open: the original Quran Build 41 private keystore is not configured/recovered. Do not build an update-compatible APK until it is recovered or the user explicitly approves a one-time signing-key migration.


## Pass 109 — reader gesture and reload-path correction (2027-01-01)
- Corrected pinch direction at the fitted QVP page: pinch-out advances the existing presentation stage and pinch-in returns one stage.
- At either presentation boundary, the gesture is handed back to QVP native zoom instead of being consumed as a no-op.
- Narrowed the reader-page reload effect to the two optional data layers that actually require bytes to be re-read: Tajweed scheme and QVO ornaments. Presentation stage, zoom, paper and marker changes update the existing QVP view without discarding the loaded page.
- Corrected the adjacent settings comment to reflect the new effect keys.
- The first push was skipped by CI because its commit message did not include the repository's required `[verify]` marker; this pass explicitly requests exact-head no-APK verification.
- No APK, emulator, merge to `main`, or physical-device acceptance is claimed.


## Pass 110 — exact-head verification and Tasmee model contract audit (2027-01-01)
- Exact-head no-APK workflow run [53095211263](https://github.com/Mohammedazizhedia/Azkar/actions/runs/53095211263) passed on commit `8135b7c9d88a4f5de9fb73676acb9fc4ada9d0cd`: Kotlin compilation, unit tests, Android test compilation, lint, Quran package/content validation and stable Debug signing-certificate verification.
- Emulator instrumentation and APK packaging were skipped by design. No device acceptance is claimed.
- Inspected the official pinned Tilawi model audit artifact: ONNX IR v8; opsets ai.onnx 17 and com.microsoft 1; inputs are `audio_signal: FLOAT[batch,time]` and `length: INT64[batch]`; output is `log_probs: FLOAT[batch,frames,1025]`. The app's current input tensor ranks, names and output vocabulary size match this audited contract. Input tensor shape is not the cause of the reported ONNX issue.
- Independently inspected the released ARM64 ONNX Runtime AAR: v1.28.0, full ONNX loader with model-derived reduced operator kernels, ARM64 native libraries and JNI classes. Its 4,422,521-byte size and SHA-256 `959ead804315e79c63bd2fe85a832013dff0a858278c85e9bb0991f14c15edad` match the app's Gradle pin.
- A later rebuild produced a different deterministic-package digest and could not update the existing release because the GitHub integration lacked release-update permission; the already published AAR remains the exact verified AAR pinned by the app. No dependency pin was changed.
- Remaining Tasmee gate: actual session creation and inference on a supported ARM64 device, especially Huawei HarmonyOS. Do not claim the reported issue fixed until that test passes.
- No APK, emulator, merge to `main`, or signing-key migration.

## Pass 111 — presentation zoom stages (2027-01-01)
- Expanded and Focus now raise the minimum QVP stepped zoom to stage 1 and stage 2 respectively; Natural remains at the printed-page step.
- A manually selected zoom step above the presentation floor is preserved rather than reduced.
- Pinch stage switching now recognizes the active presentation baseline, so pinch-in returns Focus → Expanded → Natural and pinch-out advances in the opposite direction; pinches above the selected baseline remain native QVP zoom.
- Added focused unit tests for stage floors, manual-zoom precedence and invalid values.
- Exact-head no-APK CI is pending. No APK, emulator, merge to main or device acceptance is claimed.


## Pass 112 — QVP word accessibility bridge (2027-01-01)
- Confirmed the app pins Quran.ws QVP Android 0.11.0; that exact API exposes QvpPage.wordLabel(index) and viewport-space hitAreasView(), so accessibility can reuse canonical word identities, spoken labels and hit geometry.
- Added a host-level AndroidX ExploreByTouchHelper bridge to expose each visible QVP word as a focusable/clickable virtual descendant. The native QVP view remains the only Quran renderer and is hidden as a separate accessibility stop to avoid duplicate focus; virtual-word activation forwards to the existing QVP word-tap callback.
- Replaced the reader's native view instance with the accessible subclass and invalidated the virtual tree on reader layout/touch/zoom updates. Added the AndroidX customview dependency.
- This is source integration only. TalkBack traversal, Arabic pronunciation quality, focus order and activation still require physical-device acceptance; CI cannot prove spoken behavior. No APK, emulator, or merge to main.
- Exact-head no-APK verification requested after these changes.


## Pass 113 — center coverage audit and accessibility compile repair (2027-01-01)
- Repaired the Pass 112 compile failure by routing every page-layout and zoom invalidation through the host-owned `QuranWsWordAccessibility.refresh()` bridge. The previous source still contained five stale calls to the removed QVP subclass method; CI identified those exact unresolved references.
- Audited the 16 standalone center destinations against their Compose routes, repositories and current workflows.
- Confirmed local foundations exist for plans/calendar/reminders, Hifz mastery and word reveal, private Tasmee recording/review, Tafsir and translation packages, word meanings, topic CRUD and ayah links, recitation streaming, downloads, personal library, statistics and global theme settings.
- Remaining functional gaps are tracked in ROADMAP Pass 113. In particular: Hifz currently exposes a single-ayah progressive word reveal despite richer mask modes in the domain model; topic detail cannot remove an individual ayah link; recitation UI is streaming-first with offline downloads blocked pending recording-specific redistribution rights; Tasmee model inference and Arabic recognition accuracy remain unaccepted on a supported physical ARM64 device; and centre-to-centre progress/analytics need broader acceptance.
- No APK, emulator or merge to main. Exact-head no-APK CI is required after the compile repair.


- Pass 113 follow-up: topic search now includes saved tags; topic details now allow unlinking an individual ayah without deleting the topic, and the linked-ayah list scrolls within a bounded dialog.

- Final Pass 113 source checkpoint: accessibility bridge invalidations now use the host helper; topic-tag search and per-ayah unlink are integrated. Verify this exact head before advancing to Hifz multi-mode work.


## Pass 114 — Compose import correction (2027-01-01)
- Pass 113 exact-head CI exposed one remaining compile error in `QuranTopicDialogs.kt`: an invalid explicit import of the internal `RowColumnParentData.weight` property. Removed that import; `Modifier.weight` resolves through the Compose layout scope receiver.
- No functional behavior or storage schema changed. Topic tag search and per-ayah unlink remain intact.
- Exact-head no-APK CI is required again. No APK, emulator, device test or merge to `main`.


## Pass 115 — Hifz single-ayah mask modes
- Activated three modes in the existing Hifz practice screen: progressive word reveal, full-ayah hide/reveal, and selected-word hide/reveal.
- Mode changes initialize a safe mask for the active ayah and persist the selected mode plus word-mask state through the existing session callback. No new storage or alternate screen was introduced.
- Added serialization coverage across all `QuranMaskMode` enum values.
- PAGE and SURAH enum values remain reserved for multi-ayah sessions; this pass does not claim those flows are implemented.
- Exact-head CI required. No APK, emulator or merge to `main`.


## Pass 116 — repair Hifz mask-mode compilation
- Fixed the exact-head CI blocker from run `53181787055`: `QuranHifzPracticeScreen` referenced `QuranMaskMode` without importing the domain enum.
- No Hifz behavior, persisted schema, storage key or navigation was changed; this is a compile-only import repair.
- Commit: `89542970c86bec1ee618da613acad09eb852bcd4`.
- Exact-head no-APK CI is pending. No APK, emulator/device test or merge to `main`.


## Pass 117 — personal library editing and collection management (2027-01-02)
- Added in-place Quran note editing in the existing Personal Library screen. The note ID, ayah/page reference and original creation timestamp remain unchanged; only content and update timestamp change.
- Added collection editing and confirmed deletion through the existing study repository. Editing preserves collection ID, creation timestamp and linked topic IDs while updating title and selected ayah references.
- Added an atomic local DataStore delete operation for collections. Deleting a collection does not delete its referenced ayahs, notes, bookmarks or topics.
- No alternate store, route, migration or duplicate collection implementation was introduced.
- Exact-head no-APK CI is required. No APK, emulator, device acceptance or merge to `main`.


## Pass 118 — multi-ayah Hifz sessions (2027-01-02)
- Added canonical target-to-ayah resolution for PAGE/SURAH scopes using the verified 6,236-ayah Quran index.
- Hifz practice can expand the current ayah into its full Madinah page or full surah, preserving revealed progress for overlapping references, expanding masks to the full word range, and initializing masks for newly included ayahs.
- Added previous/next ayah navigation inside a multi-ayah session. Each ayah retains its own word mask; changing ayah persists the current position in the existing session record for process-death resume.
- Session result actions now apply to every reference in the active page/surah session. The UI labels these as session-level outcomes.
- Added engine tests for page/surah resolution and serialization coverage for multiple masks plus the active ayah.
- Exact-head no-APK CI required. Physical-device, process-death and TalkBack acceptance remain open. No APK, emulator or merge to `main`.


## Pass 119 — Multiple recurrence dates
- Monthly plans can select multiple day numbers; yearly plans can select multiple calendar dates (MM-DD).
- Reminder WorkManager payload and decoder carry the same recurrence selections as the domain rule.
- Legacy plans with no new fields retain the previous single-date recurrence behavior.
- Automated tests cover multi-date matching, date bounds, leap day, serialization, and legacy compatibility. Exact-head CI is pending.


## Pass 120 — Plan editing and missed-entry reconciliation
- Existing plans open in a prefilled editor and retain their stable ID, creation timestamp, kind, status, shared-reading policy, and notes.
- Updating a plan removes only unstarted future PLANNED entries and cancels their reminders; PARTIAL/COMPLETED/RESCHEDULED history is retained. The new recurrence is materialized forward.
- Existing PLANNED/PARTIAL entries before the operational day become MISSED while retaining completed ayah ordinals; their reminders are cancelled.
- Plan details now include historical entries so missed state remains visible. Exact-head CI pending.


## Pass 121 — plan lifecycle regression coverage (2027-01-02)
- Added coordinator-level tests for editing a plan while retaining its ID and creation timestamp.
- Verified that only future PLANNED entries are replaced; PARTIAL and COMPLETED entries remain unchanged, and removed-entry reminders are cancelled.
- Verified that overdue PLANNED/PARTIAL entries become MISSED, completed ayah ordinals remain intact, and their reminders are cancelled.
- This is automated domain-test coverage only. Exact-head CI is pending; no emulator, APK or device acceptance.


## Pass 122 — statistics center period filters and drill-down (2027-01-02)
- Added selectable 7/30/90-day periods for reading activity and daily plan occurrences.
- Separated unique ayah positions from repeated reading occurrences and distinct operational reading days.
- Added tap-through breakdowns for completed/partial/missed plan occurrences, current plan states, mastery/due reviews, lifetime Tasmee attempts, and topic totals.
- Kept the source repository and operational-date provider as the only data/time sources; no parallel statistics store was added.
- Exact-head no-APK CI pending. No emulator or APK.


## Pass 123 — center execution wiring and legacy boundary (2027-01-02)
- Kept all work inside existing source paths; no new implementation directories or alternate route trees were created.
- Moved standalone recitation player ownership to the Activity lifetime. Playback now survives leaving the Recitations center, with a persistent mini-player offering pause/resume/stop while navigating other centers.
- Aligned statistics period start with the selected operational calendar date and the same timezone provider used by plans/reminders, rather than a rolling 24-hour subtraction.
- Updated the existing architecture document with a dashboard destination → UI route → domain/data execution map for all 16 center destinations.
- Confirmed historical extraction code is already isolated under the existing `docs/standalone-quran/archive/legacy-*` paths. Main Azkar-host sources remain untouched because they are still active in the main app.
- Exact-head no-APK CI is required. Physical-device acceptance and full center acceptance remain open.


## Pass 124 — existing-path consolidation and route audit (2027-01-02)
- Consolidated the plan-edit and missed-entry coordinator tests into the existing `QuranStudyCenterEngineTest.kt`; removed the temporary standalone coordinator-test file so the test suite stays on an existing path.
- Ran a source-level route audit: all 16 `QuranCenterDestination` values have a branch in `QuranStandaloneActivity.kt`.
- Kept the current domain/data/UI/host ownership boundaries; no new source directories, replacement implementations or parallel stores.
- Pass 123 UI/player/date changes and Pass 124 consolidated tests require a fresh exact-head CI run. No APK, emulator or device run.


## Pass 125 — lifecycle test runtime wiring (2027-01-02)
- Added the coroutine core dependency as a test-only dependency in the existing `:quran-domain` Gradle file so suspend coordinator lifecycle tests execute through `runBlocking`.
- No production/runtime dependency or new path was added.
- Exact-head CI must verify the test dependency resolution and all Pass 121–124 source changes.


## Pass 126 — calendar/topic center integration (2027-01-02)
- Calendar now runs the same idempotent overdue PLANNED/PARTIAL → MISSED reconciliation as the plan center before rendering monthly entries, then materializes only future dates.
- Opening Calendar or a plan center therefore reads the same persisted daily-entry states; neither screen owns a separate calendar/progress store.
- Topic ayah-relation input is capped at the domain model's 500-character limit to prevent invalid link construction, and empty topic lists now explain that the user can add the first topic.
- Existing DataStore behavior already replaces an existing link for the same ayah and deduplicates links by reference; empty topics remain valid and display a clear detail state.
- Exact-head no-APK CI is required. Device acceptance remains open.


## Pass 127 — download installed-state integrity (2027-01-02)
- Word-meaning package installed state now requires the expected package ID, the manifest inclusion flag and a non-empty validated word-meaning payload, both for pinned-library rows and signed-catalog rows.
- This prevents a different Quran text package or an empty/partial word-meaning payload from appearing installed in the center.
- Word meanings remain non-removable independently because they are embedded in the verified Quran text archive; the UI does not expose a destructive action that would delete the base text.
- Exact-head no-APK CI pending.


## Pass 128 — no-APK CI source-validation scope (2027-01-02)
- The 52 MB pinned Quran.ws QVP release archive is now downloaded/verified only for manual dispatches or commits that change Quran content, QVP package tooling, or active quran-data/quran-reader-ui QVP integration paths.
- Ordinary UI/domain/center commits still run Kotlin, unit tests, Android test compilation, lint and signing verification without repeatedly downloading unchanged external content.
- Added standalone quran-data and quran-reader-ui QVP paths to the source-change detector so package integration changes still trigger the full source gate.
- No APK or emulator steps are enabled by this change.


## Pass 129 — Hifz accessibility and truthful progress labels (2027-01-02)
- Hifz practice now exposes meaningful TalkBack descriptions for hidden/revealed words without announcing concealed Quran text.
- Progressive/page/surah modes disable already-revealed word controls; selected-word mode keeps its intentional hide/reveal toggle.
- Full-ayah mode announces whether the ayah is fully hidden or revealed, without reading the placeholder as content.
- The session counter now distinguishes selected hidden words from progressive reveal progress.
- Tasmee remains assistive-only: failed or unsupported ONNX execution records UNAVAILABLE, preserves the private recording for retry, and never auto-marks Hifz mastery.
- CI for Pass 128 remains pending on its exact HEAD; Pass 129 requires a new exact-head no-APK run. Physical-device TalkBack and ARM64 inference acceptance remain open.


## Pass 130 — Tasmee retry-state consistency (2027-01-02)
- Recognition failure now marks an unprocessed attempt UNAVAILABLE, but preserves an earlier ASSISTIVE_ONLY transcript/score when a later retry fails.
- This avoids constructing an invalid attempt state (recognition data paired with UNAVAILABLE) and prevents a transient retry failure from downgrading a previously saved assistive result.
- Added domain regression coverage for both first-failure and failed-retry paths.
- Exact-head no-APK CI pending. Physical ARM64 ONNX inference remains unverified.


## Pass 131 — APK gate and signing-key blocker (2027-01-02)
- Updated the existing standalone Quran APK workflow so the exact APK commit must first pass domain/data/UI/standalone/Azkar unit tests, Android compilation and lint; APK assembly runs only after that gate and original Quran Debug signing identity verification.
- The first packaging attempt on commit `67b75fc3c8d936b73ad0719071fce5e01699e258` stopped before compilation because all four original standalone Quran signing secrets are absent from GitHub Actions. No APK was produced; no alternate Azkar key was substituted.
- Required repository Actions secrets: `QURAN_DEBUG_KEYSTORE_BASE64`, `QURAN_DEBUG_KEYSTORE_PASSWORD`, `QURAN_DEBUG_KEY_ALIAS`, `QURAN_DEBUG_KEY_PASSWORD`.
- Exact-head no-APK CI for commit `a15f5f0af4e4364d4af804768d357e2e2e58b95f` remains in progress at time of this update. Do not mark tests as passed until the run completes.
- Physical MatePad/phone TalkBack and ARM64 device inference acceptance still require real hardware; GitHub CI cannot truthfully certify those tests.


## Pass 132 — approved Azkar signing-key reuse (2027-01-02)
- Per user direction, standalone Quran Debug APK signing now reuses the repository's existing stable Azkar Debug keystore secrets; no new key is generated and no secret values are exposed.
- The APK workflow verifies the supplied certificate against the pinned Azkar Debug fingerprint, then signs the standalone Quran application ID with that certificate.
- Important install consequence: the currently installed Quran Build 41 certificate is different. Android will reject this APK as an in-place update. The old app and its data remain untouched until the user explicitly chooses how to install the differently signed build.
- Exact-head CI/build is pending. Device-only TalkBack and ARM64 ONNX inference acceptance remain open.
