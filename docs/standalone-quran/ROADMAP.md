

## Current authoritative status — 2026-12-29 (supersedes earlier pending checkboxes)

### Completed
- [x] `:quran-domain` extracted with its domain tests.
- [x] `:quran-data` Android library created and wired to Azkar host.
- [x] Catalog signature verifier, strict catalog parser/model, recitation parser/models, pinned resumable HTTP helper/policy and QVP/QVL integration contract extracted.
- [x] Host trust-anchor injection completed; no application BuildConfig dependency remains in the reusable module.
- [x] Signed catalog HTTP fetch + signature/schema validation extracted into `QuranSignedCatalogClient`; Azkar repository now delegates catalog loading to it.
- [x] Quran text download worker now uses the same signed catalog client/parser instead of maintaining a second JSON/signature validation implementation.
- [x] Added focused signed-client tests for valid signatures, invalid signatures and rejection of non-HTTPS catalog URLs.

### Current gate
- [ ] Run one grouped exact-HEAD no-APK CI for this coherent extraction batch, including `:quran-domain:test`, `:quran-data:testDebugUnitTest`, Android compilation and lint.
- No APK, emulator or device tests. `main` remains untouched.

### Next implementation slice
1. Extract package installation/storage contracts and implementations while preserving existing Azkar files, cache roots, preference keys and package IDs.
2. Move tafsir and word-meaning download workers behind host-neutral contracts; retain host-specific WorkManager scheduling through adapters.
3. Complete `:quran-data` ownership before beginning `:quran-reader-ui` extraction.


## Pass 47 — centers implementation foundation (2026-12-29)

### Completed in source
- [x] Added domain contracts/models for concurrent plans, recurrence, reading events, calendar entries, hifz mastery, memorization sessions, tasmee' attempts, topics, collections and progress snapshots.
- [x] Added pure engines for recurrence projection, unique verified reading progress, khatmah allocation, review intervals and statistics snapshots.
- [x] Added host-neutral repository and calendar/time contracts.
- [x] Added host-namespaced AndroidX DataStore persistence for plans, reading ledger, daily entries, memorization sessions, mastery, tasmee' attempts, topics, topic links and collections.
- [x] Added JSON round-trip coverage for date/time scheduling, tasmee' metadata and progressive word masks.
- [x] Created :quran-reader-ui and wired it into :androidApp.
- [x] Added reusable dashboard and center screens for reading/study, wird/khatmah, hifz/revision, tasmee', content packages, topics and recitations.
- [x] Added focused domain tests for the new scheduling/progress rules.

### Not complete yet
- [ ] Android persistence adapters and migration/backup for each center.
- [ ] Wire center screens to repositories and host navigation; dashboard currently provides reusable navigation callbacks, not a finished standalone route graph.
- [ ] Finish shared 604-page reader UI extraction and connect the existing QVP/QVL renderer.
- [ ] Complete tafsir/translation/word-meaning stores and verified source packages.
- [ ] Complete audio player/queue/download integration and recording-level rights review.
- [ ] Implement standalone :quranApp, its own calendar/time/notifications/settings and private library.
- [ ] Complete Azkar host adapter using existing calendar/time/daily-plan services.

### Next implementation sequence
1. Implement durable Quran center storage and event ledger, with separate host namespaces and idempotent writes.
2. Extract and connect the actual Mushaf reader surface plus navigation, settings and personal library.
3. Connect tafsir/meanings/download center and audio library to verified installed packages.
4. Complete hifz/tasmee/topic workflows and standalone navigation/host.
5. One grouped exact-HEAD CI after the next coherent coding batch; no APK or emulator unless explicitly requested.

- [x] Moved the Quran.ws native QVP page surface and QTD1 Tajweed adapter into :quran-reader-ui; preserved original source in the legacy-quran-reader archive. Host supplies the pinned QVP AAR at runtime.
- [x] Updated the signed Quran catalog/tafsir validation script to read the public key from the host trust provider.

- [x] Added QuranStudyCenterCoordinator for plan creation, schedule materialization, host reminders, verified/idempotent reading progress, controlled rescheduling, pause/resume and deletion.
- [x] Added canonical target-to-ayah-range resolution and sequential daily allocations; khatmah plans use sequential allocation.
- [x] Corrected month-end and leap-day recurrence behavior and added boundary tests.
- [x] Updated catalog signing/verification scripts and tests to consume QuranCatalogTrust.kt.

- [x] Moved Quran.ws page package contract, verified installer, QVP/QVL page store and Hafs text source into :quran-data with their tests; original source/tests are archived. The Azkar WorkManager scheduling/worker adapter remains host-owned pending the trust-provider worker seam.
- [x] Extracted reusable tafsir, translation and audio control panels into :quran-reader-ui and removed their duplicate implementations from QuranReaderScreen.

- [x] Added a shared Mushaf reading surface with page chrome, page navigation, 3-stage width/focus presentation, reader settings, and host callbacks for bookmarks, search, tafsir, recitations and downloads.
- [ ] Connect the shared reader surface to the host page store, settings persistence and real standalone navigation.


## Authoritative product implementation status — 2026-12-29 (supersedes earlier pending-stage notes)

### Implemented on `:standalone-quran-app`
- [x] Standalone Android host `:quranApp` with its own application ID, settings namespace, private storage, calendar/time and reminder WorkManager chain.
- [x] Shared reader surface integrated with the Madinah QVP/QVL pages, Tajweed scheme and ornament stores, appearance settings and persisted last-page position.
- [x] Offline full-text search over the installed verified Hafs corpus, search history, private bookmarks and direct return to saved pages.
- [x] Signed download center for Quran text, Madinah page/letter packages, supported tafsir packages and word-meaning packages; package-specific workers and install stores are host-isolated.
- [x] Tafsir study center backed by installed, verified editions; word-meaning lookup and translation display when a compatible translation payload is installed.
- [x] Reciter library with catalogue validation and streaming playback. Offline audio download remains disabled until the rights/redistribution status of each recording is cleared.
- [x] Wird and khatmah centers connected to `QuranStudyCenterCoordinator`: plan creation, recurrence materialization, calendar entries, pause/resume, progress, missed-item rescheduling and reminder scheduling.
- [x] Reader progress events: explicit page confirmation, plus automatic confirmation when leaving a page after the minimum reading dwell; events are intersected with active daily plan targets.
- [x] Hifz and murajaah center with progressive word masking, saved sessions, mastery tracking and spaced-review scheduling.
- [x] Tasmee center with private local audio recording, playback and deletion. Automatic speech-to-text/recitation comparison is not yet implemented; attempts remain explicitly marked as not compared.
- [x] Quran topics center with topic descriptions and linked ayah references.
- [x] Private personal library for bookmarks, ayah notes and recent searches.
- [x] Standalone statistics and settings centers, notification permission handling, persisted reader appearance and private ayah notes.

### Remaining product work
- [x] Global statistics and standalone reader settings centers are connected, including notification permission and persisted reader appearance.
- [ ] Add a licensed translation-package downloader/installer; translation display currently activates only when a compatible payload is present.
- [ ] Enable offline recitation downloads only after per-reciter/per-recording rights and redistribution permissions are verified.
- [x] Private ayah notes are saved with bookmarks and recent searches in the standalone personal library.
- [ ] Complete accessibility, tablet/phone layout and lifecycle review.
- [ ] Add automated tasmee comparison only after selecting an offline-capable, licensed recognition approach and defining its accuracy/consent requirements.

### Verification gate
- [ ] One grouped exact-HEAD CI run must compile and lint `:quranApp`, `:quran-reader-ui`, `:quran-data`, and the Azkar host, and run the relevant unit tests.
- CI is no-APK. No APK, emulator or device test has been started. `main` remains untouched.
- The workflow now includes `:quranApp:compileDebugKotlin` and `:quranApp:lintDebug`; run the grouped gate after this coherent coding batch.


## Download center completion update — 2026-12-29
- [x] Standalone download center connected to signed catalog and pinned tafsir/word-meaning libraries.
- [x] Package cards expose source/license/version/coverage/size, installed state, progress, cancel/retry and supported removal.
- [x] Check available storage before pinned package downloads.
- [x] Keep standalone recitation downloads in an app-private storage root, independent of Azkar's audio library.
- [ ] Licensed translation package and installer.
- [ ] Automated Tasmee recognition/comparison after privacy, accuracy and licensing review.
- [ ] Grouped exact-HEAD CI compile/test/lint gate remains pending; no APK or emulator.

- [x] Name saved reading positions and refresh install state when package workers finish.

- [x] Gate offline recitation downloads until recording-specific redistribution rights are verified, and remove idle WorkManager polling from the streaming-only screen.
- [x] Prevent unsupported translation/recitation catalog entries from exposing a download action before a compatible installer exists.


## Pass 48 — standalone host build-gate repair (2026-12-29)
- [x] Identify exact CI failure: eager lookup of `:quran-reader-ui:downloadQvpAar` from the Android host build scripts before the library task is registered.
- [x] Replace eager task-provider lookup with the explicit cross-project task path in both host AAR dependencies.
- [ ] Pass exact-head grouped no-APK CI: domain/data unit tests, reader UI lint, standalone app compile/lint, and Azkar host unit tests/compile/lint.
- [ ] Complete physical phone/tablet acceptance, accessibility and lifecycle review.
- [ ] Add licensed translation downloader/installer; keep unavailable packages non-downloadable until source/license and installer are approved.
- [ ] Keep offline recitation downloads disabled until per-recording redistribution rights are verified.
- [ ] Define and approve a privacy-preserving, licensed offline Tasmee comparison approach before implementing automatic recognition.
- No APK or emulator unless explicitly requested.


## Pass 49 — reader progress correctness
- [x] Preserve verified general reading events when no plan is active.
- [x] Assign automatic reading progress only to plans scheduled for the same operational date.
- [x] Avoid duplicate page events when a confirmed page is disposed.
- [ ] Pass exact-head grouped no-APK CI for domain/data/UI/standalone/Azkar host.
- [ ] Complete physical phone/tablet, lifecycle and accessibility acceptance.


## Pass 50 — domain compile repair
- [x] Correct nullable LocalDate/LocalTime serializer descriptor extension imports.
- [x] Correct suspend reminder cancellation calls in coordinator iteration.
- [ ] Re-run exact-HEAD no-APK CI for `5a78ff44b077b7e9cca5faac707087ddb4804495`; the commit has not yet appeared in Actions runs, so the fix is not yet CI-verified.
- [ ] Complete phone/tablet layout, lifecycle and accessibility acceptance.
- [ ] Licensed translation installer; keep unsupported packages unavailable until source, license and installer are approved.
- [ ] Offline audio download rights verification and privacy/licensing design for automatic Tasmee comparison.

- [ ] Verify Pass 50 fixes in grouped exact-HEAD no-APK CI. The `[verify]` gate is compile/test/lint only; APK and emulator remain excluded.


## Pass 51 — center visibility and library completion slice
- [x] Consolidate bookmarks, notes, collections and recent search history into one continuous scroll surface.
- [x] Surface the existing Quran study-collection persistence with collection creation and selection of saved ayah references.
- [x] Give Hifz and Murajaah distinct center labels and plan-navigation labels.
- [ ] Exact-HEAD CI compile, tests and lint for this slice.
- [ ] Translation package source/license/installer; until complete, translation content remains unavailable and must not be presented as downloadable.
- [ ] Per-recording redistribution clearance before enabling offline recitation downloads.
- [ ] Offline Tasmee comparison after an approved private/accurate/licensed recognition solution.
- [ ] Complete accessibility, phone/tablet, landscape and lifecycle acceptance.


## Pass 52 — center discoverability
- [x] Add reciter catalogue search by reciter name and riwayah.
- [x] Add Quran topic search by title, description and source edition.
- [ ] Verify all Pass 51–52 changes in exact-HEAD Kotlin compilation, tests and lint.
- [ ] Translation installer, recitation redistribution clearance, automatic Tasmee comparison and physical-device accessibility/responsive acceptance remain open.


## Pass 53 — dashboard search
- [x] Add dashboard search across all center titles/descriptions and display total center count.
- [ ] Exact-HEAD no-APK CI for Passes 51–53.
- [ ] Translation package installer; offline recitation rights; automated Tasmee comparison; physical-device accessibility and responsive acceptance remain open.


## Pass 54 — hifz action completeness
- [x] Disable random memorization test until a mastery record exists; no more visible no-op action.
- [ ] Exact-HEAD no-APK CI for Passes 51–54.
- [ ] Remaining translation, offline recitation rights, automated Tasmee and device acceptance gates remain open.


## Pass 55 — scheduling UI
- [x] Replace manual plan start/end date text with native calendar pickers.
- [x] Replace manually typed hour/minute and AM/PM toggle with native 12-hour time picker.
- [x] Keep end date optional and clearable; persist selected local date/time values.
- [ ] Verify all center visibility and scheduling changes in exact-HEAD CI.
- [ ] Physical phone/tablet layout and lifecycle acceptance remains open.


## Pass 56 — Tasmee workflow
- [x] Allow a Tasmee session to cover one ayah or a contiguous range within a surah.
- [x] Persist the full selected reference list with the local private recording.
- [ ] Verify multi-ayah recording and all center changes in exact-HEAD CI.
- [ ] Automatic recognition/comparison remains blocked on a licensed, offline-capable and privacy-reviewed approach.


## Pass 57 — picker API compatibility
- [x] Add Material 3 experimental API opt-in for the native date/time picker components.
- [ ] Verify native picker APIs and all Pass 51–56 work in exact-HEAD no-APK CI.


## Pass 58 — reschedule UX
- [x] Use a native date picker for daily-entry rescheduling instead of manual ISO date entry.
- [x] Ensure the picker is rendered above the reschedule confirmation dialog.
- [ ] Exact-HEAD no-APK CI for Passes 51–58.


## Pass 59 — dashboard visibility and responsive center discovery
- [x] Audit all 15 standalone destinations against dashboard entries and Activity routes.
- [x] Use one full-width center card per row on compact phones; use two columns on medium layouts and three on wide tablet layouts.
- [x] Adapt card proportions to reduce clipped center titles/descriptions and report filtered visible-center count.
- [ ] Exact-head no-APK CI for Passes 51–59.
- [ ] Finish licensed translation package installer, recording-specific offline redistribution clearance, approved private Tasmee comparison, and physical phone/tablet accessibility/lifecycle acceptance.


## Pass 60 — dedicated calendar center
- [x] Add a first-class calendar destination to the standalone center dashboard.
- [x] Render month navigation, week grid, today/selected-day states and per-day plan indicators.
- [x] Show scheduled Quran targets and completion progress for the selected day.
- [x] Reuse the standalone calendar/time host and shared plan repository; do not introduce a second time source.
- [x] Link each calendar item back to its corresponding plan center.
- [ ] Exact-head no-APK CI for Passes 51–60.
- [ ] Translation installer, offline recitation rights, approved automatic Tasmee comparison and physical phone/tablet acceptance remain open.


## Pass 61 — calendar state completeness
- [x] Display all six daily entry states, including partial completion and rest days.
- [ ] Exact-head no-APK CI for responsive dashboard and dedicated calendar center.
- [ ] Translation package installer, recording-specific offline rights, approved automatic Tasmee comparison and physical phone/tablet acceptance remain open.


## Pass 62 — coordinator compile gate
- [x] Replace the remaining suspend `cancelReminder` callable reference in `deletePlan` with an explicit call.
- [ ] Exact-head CI must pass domain/data/UI/standalone host compile, tests and lint, including Passes 59–61.
- [ ] Translation installer, offline recitation rights, automatic Tasmee comparison and physical-device acceptance remain open.


## Pass 63 — truthful center status and empty states
- [x] Display the saved Tasmee comparison status per attempt and explain the current manual-review workflow.
- [x] Distinguish recitation catalogue loading, search misses and an empty catalogue.
- [ ] Exact-head no-APK CI for responsive dashboard, calendar and center-state visibility changes.
- [ ] Translation installer, recording-specific offline rights, approved automatic Tasmee comparison and phone/tablet acceptance remain open.


## Pass 64 — historical calendar safety
- [x] Prevent calendar browsing in past months from creating historical plan entries or scheduling past reminders.
- [x] Continue materializing only current/future entries for active plans.
- [ ] Exact-head CI for all responsive dashboard/calendar/center-state changes.


## Pass 65 — package center visibility
- [x] Show download-catalog loading state separately from a genuinely empty catalogue.
- [x] Add an explicit catalogue retry action after load errors.
- [x] Show loading/error states while translation and word-meaning package data is checked.
- [ ] Exact-head no-APK CI for Passes 59–65.
- [ ] Translation package installer, offline audio redistribution rights, automatic Tasmee comparison and physical-device acceptance remain open.


## Pass 66 — accurate center descriptions
- [x] Make dashboard descriptions distinguish installed Tafsir editions, licensed translation packages, local/manual Tasmee and rights-gated offline recitation downloads.
- [ ] Exact-head no-APK CI for all dashboard/calendar/package-center updates.


## Pass 67 — visible blocked download capabilities
- [x] Show a disabled translation-package status entry when no approved source/license/installer is present.
- [x] Show a disabled offline-recitation status entry until recording-specific redistribution rights are verified.
- [ ] Exact-head no-APK CI for all center visibility and calendar changes.


## Pass 68 — recitation rights visibility
- [x] State offline-download restriction on the main recitation center screen, not only inside each reciter dialog.
- [ ] Exact-head no-APK CI for all center visibility, calendar and package loading changes.


## Pass 69 — calendar navigation continuity
- [x] Preserve the originating plan center when opening the calendar from a plan screen.
- [x] Keep dashboard-origin calendar navigation returning to the dashboard.
- [x] Calendar day actions continue to open the matching plan center.
- [ ] Exact-head no-APK CI for all center visibility and navigation changes.


## Pass 70 — CI compile corrections
- [x] Specify `readList<QuranStudyPlan>` for plan decoding to avoid ambiguous generic inference.
- [x] Remove invalid explicit Compose `layout.weight` imports; keep weight usage within RowScope/ColumnScope.
- [ ] Re-run exact-head no-APK CI for all standalone center changes.


## Pass 71 — recurrence test fixture
- [x] Align custom weekday test input with the asserted ISO weekdays (Monday=1, Wednesday=3, Friday=5); preserve production schedule semantics.
- [ ] Re-run exact-head no-APK CI after the compile and test-fixture corrections.


## Pass 72 — exact-head acceptance gate
- [x] Responsive dashboard and all 16 center destinations visible/searchable.
- [x] Dedicated calendar center and origin-preserving navigation.
- [x] Expose loading/empty/error/rights/comparison states for centers with incomplete content or blocked capabilities.
- [x] Correct compile and recurrence-test issues reported by the previous CI run.
- [ ] Pass exact-head unit tests, Android test compilation, Kotlin compilation and lint.
- [ ] Licensed translation installer, recording-specific offline audio redistribution clearance, automatic Tasmee comparison, and physical-device accessibility/lifecycle acceptance remain open.


## Pass 73 — recurrence test ordering
- [x] Assert the selected weekday set independently of chronological date ordering.
- [ ] Re-run exact-head no-APK CI after the recurrence fixture/assertion correction.


## Pass 74 — final verification gate
- [ ] Exact-head CI must pass domain/data/UI/standalone/Azkar tests, Android test compilation, Kotlin compilation and lint on the latest `standalone-quran-app` HEAD.
- [ ] Licensed translation installer, per-recording offline audio rights, approved automatic Tasmee comparison, and physical-device accessibility/lifecycle acceptance remain open.


## Pass 67 — CI repair gate
- [x] Repair `QuranStudyCenterDataStore.plans` type inference.
- [x] Import Compose `Modifier.weight` in `QuranReaderSurface`.
- [x] Make the selected-weekdays test assert exact scheduled dates.
- [ ] Re-run exact-head Kotlin, tests and lint; no APK/emulator.


## Pass 68 — dashboard discoverability
- [x] Add section quick-jump chips with visible per-section center counts, synchronized with search filtering.
- [ ] Verify latest exact-head CI after Pass 67–68; no APK/emulator.


## Pass 69 — quick-nav compile gate
- [x] Add explicit `TextButton` import for dashboard section chips.
- [ ] Confirm exact-head CI passes after dashboard discoverability and Pass 67 Kotlin/test repairs.


## Pass 70 — verification hold
- [ ] Wait for exact-head Kotlin compile, unit tests and lint on the current branch head.
- [ ] If green, resume remaining center capability work; if red, fix only the reported failures and rerun.
- [ ] Keep APK/emulator disabled unless explicitly requested.


## Pass 71 — final verification checkpoint
- [ ] Complete CI for the current commit (Kotlin compile, unit tests, lint).
- [ ] Continue any remaining center work only after resolving CI results; no APK/emulator.


## Pass 75 — reader staged Back consistency
- [x] Confirm exact-head CI success for `f1a6f4d` (run `52532921866`): unit tests, Android test compilation, Kotlin Debug/Release, lint and Quran package/source checks.
- [x] Fix Focus floating Back to unwind Focus → Expand → Normal before exiting, matching the existing header Back handler.
- [ ] Verify this fix with exact-head CI.
- [ ] Continue P0 reader audit: full 604 QVP/QVL inventory and per-page pairing, canonical text/word mapping, gesture boundaries, and crash paths.
- [ ] Physical phone/MatePad acceptance remains required for viewport, touch alignment, RTL, accessibility and lifecycle. No APK/emulator unless explicitly requested.

- [x] Route Android system Back through the same staged handler while the reader is in Expand/Focus.


## Pass 64 — staged reader back repair and gate status (2026-12-29)
- [x] Add `androidx.activity:activity-compose:1.10.0` to `:quran-reader-ui`, resolving the missing compile dependency for the shared system BackHandler.
- [ ] Re-run exact-head no-APK CI on the updated branch head; prior run `52540227224` failed because that dependency was absent.
- [ ] Complete the distinct width-first Stage 1 viewport behavior; current source uses the same MAGNIFY mode for stages 1 and 2 and does not enable QVP fillHeight.
- [ ] Validate 604-page QVP/QVL inventory, canonical word mapping, gestures, lifecycle/crash paths and phone/tablet physical acceptance.
- No APK, emulator or merge to `main`.


## Pass 65 — distinguish Stage 1 from Normal and Focus (2026-12-29)
- [x] Stage 1 uses QVP native `fillHeight` to use the available vertical viewport while preserving glyph proportions.
- [ ] Verify the exact current branch head with no-APK CI.
- [ ] Implement and measure any remaining width-first optimization without cropping, distorting glyphs or changing printed word order.
- [ ] Complete 604-page QVP/QVL + sidecar validation, gestures, lifecycle/crash review and physical phone/tablet acceptance.
- No APK, emulator or merge to `main`.



## Pass 66 — verify canonical word IDs
- [x] Require QVP sidecar `w` and validate against the shared Hafs word number derived from its word key.
- [x] Add a negative regression test for a mismatched shared word ID.
- [ ] Run exact-head tests and all-604 archive-backed sidecar reconciliation.
- [ ] Finish independent text-form/orthographic exception review and physical-device acceptance.
- No APK, emulator or merge to `main`.


## Pass 67 — verify QVL layer pairing
- [x] Validate QVL1 magic, header length, version and embedded page number in the real release archive verifier.
- [ ] Run exact-head CI including all 604 sidecars and the real QVP/QVL package checks.
- No APK/emulator or main merge.

## Pass 76 — QuranEnc translation installer (2026-12-29)
- [x] Adopt QuranEnc.com as the translation source: its developer API is public and requires no API key; its terms permit download and republication subject to preserving the text, publisher/source credit, version, transcript information, updating to new source versions, and appropriate presentation.
- [x] Add a strict HTTPS source client and validate translation keys, language, edition version and source-host URLs.
- [x] Download one complete translation as 114 original per-surah JSON responses; validate ordered ayah references, non-empty source text/translation and the canonical Hafs/Kufi total of 6,236 ayahs.
- [x] Preserve the original source response content, including footnotes; retain publisher, edition, version and terms in the installed manifest.
- [x] Stage downloads privately, resume completed surahs after transient failures, recheck the source version, and atomically replace an older installed edition only after complete validation.
- [x] Add translation selection, offline ayah lookup, update, cancellation and removal controls in the Translation Center; link to it from Downloads.
- [ ] Run exact-head CI for the new parser/coverage tests, app compilation and lint.
- [ ] Validate the first complete QuranEnc package download and offline lookup in the running app.
- Stage 3: tafsir package download, attribution and offline lookup are implemented; source archives are covered by the current successful CI.
- Stage 4: Tajweed source package is validated; automatic difficult-word highlighting from verified word IDs is still open.
- Stage 5: centers remain open for recording-specific audio rights, approved offline Tasmee recognition and final accessibility/device acceptance.
- No APK/emulator or main merge.

- [x] Wire difficult-word highlighting into every page load/navigation using verified package word IDs and exact source-word matching.
- [ ] Verify exact-head CI and runtime page-navigation/highlight behavior.

- Tasmee ASR candidate assessed: Tilawi FastConformer Quran model (CC BY 4.0, ~88 MB ONNX weights) with MIT-licensed on-device CTC/verse-matching core; source reports local inference and conservative no-match behavior. Integration still requires a Kotlin/ONNX runtime adapter, model/package integrity metadata, CPU/RAM/battery profiling on the target MatePad, and app-level attribution. No model shipped yet.
- Audio offline-rights gate remains open: MP3Quran API documentation identifies the API itself as UNLICENSED; that is not a recording-specific grant for offline redistribution. Keep the existing offline audio path gated pending explicit rights confirmation for the actual recordings.


## Pass 77 — translation center repair
- [x] Fix the invalid repository import and Compose weight import in the existing translation screen.
- [x] Complete the existing download-center callback/UI contract for opening optional translations.
- [ ] Exact-head Kotlin compilation, unit tests, Android test compilation and lint.
- [ ] Runtime download/install/offline lookup acceptance remains open. All large packages remain opt-in; none are bundled or automatically downloaded.
- No APK, emulator or merge to `main.


- [verify] Exact-head no-APK gate after Pass 77 translation screen/import/navigation fixes; run domain/data/reader-ui/standalone/Azkar Kotlin compilation, unit tests, Android test compilation and lint. Do not package APKs or run emulator/device tests.


## Pass 78 — optional data download policy
- [x] Reader page loading reads Tajweed/ornament data only from verified local cache; no implicit network fetch while opening/navigating pages.
- [x] Enabling an unavailable optional visual package requires a separate explicit confirmation before downloading; declining leaves the reader usable without it.
- [x] Added tests for missing and corrupt ornament cache behavior without network access.
- [ ] Exact-head Kotlin/tests/lint verification.
- [ ] Runtime acceptance of manual install and offline use remains open.
- **Packaging rule:** optional translation, tafsir, word meanings, Tajweed, ornaments, recitations and ASR model data are excluded from the base APK and must never download automatically. Keep each package user-initiated, integrity-checked and removable where supported.
- Stage 4 difficult-word highlighting is implemented from verified word IDs and exact source-word matching; Tajweed visual data remains an optional package, not bundled content.
- No APK, emulator or main merge.

- [verify] Exact-head no-APK gate for Pass 78: optional Tajweed/ornament assets are read from local verified cache only; explicit user confirmation is required before download. Verify Kotlin compilation, tests, Android test compilation and lint.


## Pass 81 — Tasmee ASR first implementation and runtime gate
- [x] Add an isolated CI audit that resolves an immutable official model revision, verifies the publisher SHA-256, validates model inputs/outputs and emits the reduced-operator config.
- [x] Confirm the exact model footprint and operator inventory: 88,307,366-byte ONNX model; 39 standard ONNX ops plus `com.microsoft::MatMulNBits`.
- [x] Add the first Kotlin domain layer: Arabic normalization and greedy CTC/SentencePiece decoder, with regression tests.
- [ ] Exact-head no-APK Kotlin compilation, unit tests, Android test compilation and lint for the new decoder.
- [ ] Build a pinned reduced-operator Android ORT AAR and verify `MatMulNBits`, ARM64/HarmonyOS support, reproducible build and measured size.
- [ ] Add optional verified model/tokenizer/Quran asset download, cancellation, atomic install, removal and attribution after runtime compatibility is proven.
- [ ] Port verse matching and word-level attempt judge; run upstream goldens and held-out live-recitation tests.
- [ ] Integrate local inference with existing private recording/attempt storage; do not upload audio or transcript.
- [ ] Profile RAM, CPU, thermal and battery use on target MatePad and phone before enabling.
- **Delivery rule:** do not dynamically load a network-downloaded native runtime. Only optional model/data assets may be downloaded; a reduced runtime may be bundled after measured size and compatibility acceptance.
- No APK, emulator, or merge to `main`.


## Pass 82 — Conservative transcript matching and feedback
- [x] Add canonical ayah-fragment locator with minimum-length, similarity and distinct-candidate margin gates.
- [x] Add word alignment and honest statuses for correct, uncertain, omitted, inserted and unattempted words.
- [x] Add focused regression tests for ambiguity, partial recitation and uncertain substitutions.
- [ ] Exact-head Kotlin tests/compilation/lint for Pass 82.
- [ ] Compare locator and judge against the upstream Tilawi golden suite; add regression corpus without modifying canonical Quran text.
- [ ] Connect verified model preprocessing and ONNX inference to the CTC decoder.
- [ ] Integrate results into existing private Tasmee attempt UI/storage with explicit uncertainty states.


## Pass 83 — Reduced Android runtime build
- [x] Pin ONNX Runtime source to v1.28.0 and add ARM64-only custom AAR build job.
- [x] Feed the verified model-specific reduced operator config and explicitly gate `com.microsoft::MatMulNBits`.
- [ ] Finish custom AAR build and verify native ABI contents, exact size and checksum.
- [ ] Add an Android-side model-load/inference smoke test before integrating the AAR into the app.
- [ ] Profile on supported Huawei/Android hardware before enabling the runtime.


## Pass 84 — audio preparation and persisted feedback
- [x] Add upstream-aligned silence/speech gate before inference.
- [x] Add bounded 20-second PCM windows with 2-second overlap.
- [x] Add conservative overlap stitching that prefers preserving words over uncertain deletion.
- [x] Add backward-compatible local transcript, score and per-word feedback fields to Tasmee attempt storage.
- [ ] Exact-head unit tests, Kotlin compilation, Android test compilation and lint.
- [ ] Decode existing AAC/M4A recordings (44.1 kHz) to 16 kHz mono float32 PCM using Android MediaCodec/MediaExtractor.
- [ ] Build ONNX Java runner and verify tensor input/output names, shape, memory and custom op.
- [ ] Download and validate the optional model/tokenizer/Quran assets in the existing download center.


## Pass 85 — ONNX tensor contract
- [x] Pin input names and shapes: audio FLOAT32 [1,N], length INT64 [1].
- [x] Pin output name and shape: log_probs FLOAT32 [1,T,1025].
- [x] Pin 16 kHz mono input and CTC blank ID 1024.
- [ ] Add ONNX Runtime Java session adapter and validate the custom AAR with a known model fixture.


## Pass 86 — local audio decode
- [x] Add band-limited downmix/resampling to 16 kHz mono PCM.
- [x] Add Android MediaExtractor/MediaCodec decoder for private AAC/M4A recordings.
- [x] Configure new recordings for mono 16 kHz AAC at 64 kbps; retain local resampling for legacy 44.1 kHz recordings.
- [ ] Connect decoder to the Tasmee attempt save/review flow with safe failure handling.
- [ ] Connect ONNX Runtime Java session and CTC inference to bounded audio windows.


## Pass 87 — mid-ayah recognition alignment
- [x] Return exact canonical word offset for a recognized ayah fragment.
- [x] Reject equal-scoring repeated phrase starts within an ayah.
- [x] Treat words before the detected start as unattempted rather than omissions.
- [x] Add partial-start regression tests.
- [ ] Exact-head tests/compilation/lint.
- [x] Add bounded canonical-text matching across up to six consecutive ayahs, returning exact start/end ayah and word offsets with ambiguity rejection.
- [ ] Add CTC reference-table-assisted candidate retrieval after optional ASR assets are installed; compare both paths against upstream goldens.



## Pass 88 — consecutive-ayah transcript matching
- [x] Add a bounded character n-gram shortlist and word-fragment matcher for consecutive ayahs within one surah (up to six ayahs).
- [x] Return the actual start/end ayah and word offsets for partial starts and cross-ayah recitation.
- [x] Reject ambiguous repeated starts and equal-scoring matches at different locations; do not infer cross-surah spans.
- [ ] Exact-head Kotlin tests/compilation/lint.
- [ ] Add CTC reference-table-assisted retrieval and run upstream golden/held-out recitation comparisons.
- No APK, emulator or main merge.


## Pass 89 — optional ASR runtime integration
- [x] Build a minimal ARM64 ONNX Runtime v1.28.0 AAR with the model-derived reduced operator set.
- [x] Inspect AAR contents, ABI exclusivity, and native library sizes.
- [x] Add a dynamically loaded runner so the base APK does not package ONNX native libraries.
- [ ] Add a signed, user-initiated ASR package to the existing Downloads center (model, tokenizer vocabulary, CTC reference data, Java API jar, and ARM64 native libraries).
- [ ] Connect inference, CTC decoding, multi-ayah matching, and word judging to the saved recording review flow.
- [ ] Verify model inference with held-out recitations and later device acceptance on supported ARM64 devices.
- No APK/emulator until explicitly requested.


## Pass 90 — ASR data bundle verification
- [x] Add runtime asset loader for pinned vocabulary, CTC token table and canonical verse data.
- [x] Verify model SHA-256/size, 6,236 ordered ayahs, 114 surahs, CTC sequence coverage and token ID ranges before use.
- [ ] Extend the build workflow to produce a signed, reproducible optional package containing model, data assets and the reduced ARM64 runtime.
- [ ] Add resumable user-initiated install, atomic promote, update and remove to the existing Downloads center.
- [ ] Connect the loader/runner to recording review and validate against upstream golden recitations.


## Pass 91 — optional ASR package and Downloads integration
- [x] Add safe package extraction, file-set/hash validation, atomic promotion and rollback.
- [x] Add resumable WorkManager download/cancel/remove lifecycle.
- [x] Add the optional ASR package card to the existing Downloads center.
- [x] Pin and audit all model/text-side assets; prepare reproducible ARM64 package assembly and versioned prerelease publishing.
- [ ] Complete the first package build/release and pin its exact byte size/SHA-256 in the app.
- [ ] Connect recording save/review to chunked ONNX inference, CTC decode, verse matching and word feedback.
- [ ] Run upstream golden tests and later device acceptance; no APK/emulator until explicitly requested.


## Pass 92 — recognition and saved attempt review
- [x] Orchestrate private audio decode, bounded overlapping ONNX inference, CTC decode, overlap stitching and multi-ayah matching.
- [x] Run optional recognition after recording save only when the user has installed the package; no network upload.
- [x] Map results to canonical Hafs word feedback only when the match is inside the selected contiguous passage; keep uncertain substitutions conservative.
- [ ] Complete reduced ARM64 runtime build, combined package assembly and versioned release.
- [ ] Pin the verified package size/SHA in the app and validate the full installation lifecycle.
- [ ] Run upstream golden-recitation suite and later device acceptance; no APK/emulator until explicitly requested.


## Pass 92 follow-up — install safety and verification
- [x] Require a verified size and SHA-256 before enabling package download.
- [x] Close active inference session before package removal.
- [ ] Finish ARM64 runtime/package build and publish the prerelease; pin exact size/SHA in the app.
- [ ] Complete exact-head no-APK CI, then validate the optional package install/remove/re-download flow.


## Pass 93 — visible Tasmee review
- [x] Show local transcript, scores when available, and canonical word feedback in the existing attempt review flow.
- [x] Preserve manual mistake entry alongside automated assistive feedback.
- [ ] Complete no-APK CI and resolve any compile/test issues.
- [ ] Complete and pin the optional package release; verify install/remove/re-download.


## Pass 94 — ASR span completeness
- [x] Support single-ayah spans in the shared matcher API.
- [x] Stitch overlapping audio-window matches into one same-surah contiguous passage; reject gaps and cross-surah matches.
- [x] Account for the model's Basmala prefix in surah-opening CTC references without altering canonical Quran display text.
- [ ] Complete exact-head no-APK CI and package release; then pin the final package checksum.
- [ ] Validate actual ONNX inference and held-out recitations before device acceptance.


## Pass 95 — memory and installation efficiency
- [x] Stream the CTC JSON table and retain only per-ayah entries.
- [x] Avoid duplicate full-model hashing after validated atomic promotion.
- [x] Allow only the required HTTPS GitHub release asset redirect hosts.
- [ ] Complete no-APK CI and the first optional package release; then pin exact package size/SHA.


## Pass 96 — CTC and runtime integrity
- [x] Validate all 6,236 CTC reference sequences against normalized pinned Quran text during package installation.
- [x] Stream CTC JSON and keep the in-memory reference map bounded to one entry per ayah.
- [x] Reuse one process-wide ONNX classloader/environment while opening and closing per-session inference sessions.
- [ ] Complete ARM64 AAR build, package assembly/release, and pin exact archive size/SHA-256.
- [ ] Complete latest no-APK CI; later verify runtime inference on held-out recitations and supported devices.


## Pass 97 — ASR build gate and safe delivery boundary (2026-12-30)
- [x] Build the reduced ONNX Runtime v1.28.0 ARM64 AAR and verify the assembled runtime contains its Java API, native core and JNI bridge.
- [x] Assemble and publish the first combined optional ASR package as a GitHub prerelease for engineering verification.
- [ ] Do not enable the combined package download: it contains executable native/Java runtime code loaded through DexClassLoader from downloaded files.
- [ ] Move the reduced runtime into the signed application installation/build dependency; split the model and text-side assets into a separate optional user-initiated package.
- [ ] Migrate the runner to the packaged ONNX Runtime API, verify package lifecycle and exact-head no-APK CI, then validate inference against held-out recitations and supported devices.
- No APK, emulator or main merge.


## Device acceptance follow-up — 2026-12-31
- [x] Make Focus use viewport-aware line leading like Expand; Focus now has additional usable height because it removes chrome and the outer frame.
- [x] Replace the generic reader border with the existing approved ornamental frame asset; keep the Quran page source and glyphs untouched.
- [x] Disable rejected 3D ayah/header effects and migrate persisted reader preferences to flat markers.
- [x] Add a direct Tasmee route from the reader; show whether the local recognition package is installed and link to its download center entry.
- [x] Surface missing Uthmani text-package state in the reader and expose text-package installation errors in download status.
- [ ] Run exact-head CI and fix any compile/test regressions.
- [ ] Confirm the Tanzil package is actually installed and its text/metadata can be read offline on the Huawei device.
- [ ] Recheck frame/header composition, all three page sizes and Tasmee recording-to-local-recognition on the Huawei device.
- No APK or emulator until the source gate is green and a new test build is explicitly requested.

- [x] Show local recognition progress while an installed ASR package analyzes a saved recording; prevent overlapping recording sessions during that analysis.

- [x] Add a direct, explicit download action for the optional QVO surah-header ornament package in reader settings; no automatic download is introduced.


## Pass 99 — audited next state (2026-12-31)

### Completed in existing paths
- [x] Confirmed the signed catalog already includes the Uthmani Tanzil/Hafs package and traced its existing download worker, integrity checks, installer and shared standalone storage path. No duplicate text package path was added.
- [x] Added a direct reader status action to the existing Downloads center when the Uthmani text package is missing.
- [x] Added specific WorkManager failure messages for invalid catalog metadata, download size and SHA-256 mismatches.
- [x] Refresh Tasmee package readiness and work state when opening the Tasmee center.
- [x] Show local recognition errors instead of silently swallowing them, and allow re-analysis of saved recordings after the model package is installed.
- [x] Reuse the existing reader/Tasmee UI and state; no new module, screen, workflow or storage namespace.

### Still open — do not mark complete from source alone
- [ ] Exact-head Kotlin tests, Android test compilation, Kotlin Debug/Release compilation and lint must pass after Pass 99.
- [ ] Verify signed Tanzil package download, installation and offline text/search/reading support on the Huawei MatePad.
- [ ] Verify microphone permission, AAC recording, local ONNX session creation, actual inference, result persistence and saved-recording retry on the Huawei MatePad.
- [ ] Run held-out recitation evaluation; validate match quality, false positives, memory use, processing time, thermal behavior and cancellation.
- [ ] Measure the three reader modes (Normal/Expand/Focus) on phone/tablet portrait/landscape. Focus must never render smaller than Expand; verify frame does not clip or cover Quran text.
- [ ] Verify approved outer frame and optional QVO surah headers on-device, including with QVO absent and after manual download.
- [ ] Complete offline translation/tafsir/word-meaning/tajweed acceptance, recitation-rights decision, study-plan end-to-end tests, share/export, TalkBack and accessibility.
- APK, emulator and merge to main remain disabled unless explicitly requested.


## Pass 100 — canonical page header metadata (2026-12-31)
- [x] Reuse the existing Madinah page-to-surah and page-to-juz tables by moving them into the existing shared `QuranWsHafsTextSource`; remove the old Azkar-local duplicate.
- [x] Populate standalone reader page models with actual surah name, juz and (when the text package is installed) hizb metadata.
- [x] Add a fallback surah/juz header when the optional Uthmani text package is not installed.
- [x] Add regression tests for canonical surah/juz names and start-page boundaries.
- [ ] Run exact-head CI for the metadata extraction and all preceding reader/Tasmee changes.
- [ ] Verify header labels, frame composition and all three reader sizes on the Huawei MatePad.


## Pass 101 — verification and remaining reader acceptance (2026-12-31)
- [x] Exact-head no-APK CI passed: run [52951223252](https://github.com/Mohammedazizhedia/Azkar/actions/runs/52951223252), including Quran source validation, unit tests, Android test compilation, Kotlin compilation and lint.
- [x] Correct the shared-page metadata regression test for multiple surahs beginning on one printed page.
- [x] Remove stale, nonfunctional 3D controls from standalone settings; keep flat marker/header rendering.
- [ ] Verify the current flat-settings follow-up on exact-head CI.
- [ ] Measure page bounds and monotonic zoom behavior for Normal/Expand/Focus on MatePad portrait/landscape. Expand and Focus currently share the same MAGNIFY zoom step; Focus only removes chrome/frame, and fill-height changes line leading rather than page width.
- [ ] Complete actual device acceptance for Uthmani download/install/offline text and Tasmee package/recording/local inference.
- No APK, emulator or main merge unless explicitly requested.

## Pass 102 — zoom behavior and verification (2026-12-31)
- [x] Switch the existing page surface to QVP STEPPED zoom and expose the printed/original level plus three additional levels.
- [x] Persist and validate the four-level selection in the existing standalone reader settings path.
- [x] Fix the final-step off-by-one by allowing step index zoomSteps.size because the printed level is separate from zoomSteps.
- [x] Exact-head no-APK CI passed on commit 3aeed58d72493bed78148e3693a55b4c01c62b25, run [52959184894](https://github.com/Mohammedazizhedia/Azkar/actions/runs/52959184894).
- [ ] Build and verify the requested standalone debug APK from the documented build workflow.
- [ ] Measure Normal/Expand/Focus page bounds, monotonic zoom, clipping and frame composition on Huawei MatePad in portrait and landscape.
- [ ] Verify Uthmani package download/install/offline reading and Tasmee package installation, recording and local ONNX inference on device.
- No emulator or merge to main.

## Pass 103 — APK delivery (2026-12-31)
- [x] Build standalone debug APK from verified branch head `03562c8911c0b427b8fb36dfda01b4c397f0faae`; workflow run [52963268222](https://github.com/Mohammedazizhedia/Azkar/actions/runs/52963268222) succeeded.
- [x] Confirm package identity, version/build metadata, v2 signature and artifact upload.
- [x] Record APK SHA-256 `415718493eddf02a1dd5c386f96e9af57ea08f3d2b948cf6fa40953ff1871a60`.
- [ ] User acceptance on Huawei MatePad: zoom levels, page bounds, portrait/landscape clipping, Uthmani download/install/offline use, and Tasmee local inference.
- No emulator or merge to `main`.

## Pass 104 — reader reliability closure gates

- [x] Keep QVP's native surah frames when optional QVO dressing does not succeed.
- [x] Use the approved static page frame as the only outer frame; disable the overlapping QVO page-frame ornament.
- [x] Preserve the approved ornamental frame's aspect ratio.
- [x] Match Tajweed QTD1 spans through canonical QVP word identity.
- [x] Respect QTD1 marks-only records by selecting only QVP mark paths whose QPC offsets fall inside each record.
- [x] Make Quranics V5 word-meaning package independently visible/downloadable beside the base Uthmani text entry.
- [x] Allow explicitly requested small Uthmani text and word-meaning downloads over any connected network; retain unmetered-only defaults for large page and ASR assets.
- [x] Normalize optional Arabic marks for difficult-word overlay matching while retaining canonical word identity.
- [x] Read and verify the QVP .words.json sidecar for each page; attach Uthmani/QPC word forms before the letter layer so Tajweed and word highlights can resolve character offsets.
- [ ] Complete the full ONNX-loader ARM64 runtime build and verify its exact AAR size/SHA.
- [ ] Update the app's pinned runtime AAR only after the new build artifact is verified.
- [ ] Run Kotlin unit tests, Android test compilation, Kotlin compilation and lint on this pass.
- [ ] Confirm whether a separate text-only Uthmani reading mode is required; the QVP page now attaches its verified Uthmani/QPC word sidecar.
- [ ] Device-check ornaments, Tajweed colors, difficult-word colors and ASR session creation on the Huawei MatePad after a new APK is explicitly requested.

No APK, emulator, or device acceptance is part of this pass.


## Pass 105 — reader reliability follow-up (2026-12-31)
- [x] Remove the viewport-sized bitmap border overlay and let the existing QVP/QVO ornament engine place the selected Madinah page frame in native page geometry.
- [x] Keep the page frame out of Focus mode and preserve native surah-frame fallback if QVO dressing is unavailable.
- [x] Show a precise reader status when the Quranics V5 difficult-word data is not installed; point to the exact optional package in Downloads.
- [x] Clarify the missing Tanzil Uthmani corpus state independently of the QVP page archive.
- [ ] Verify exact-head Kotlin unit tests, Android test compilation, Kotlin compilation and lint.
- [ ] Finish the full ONNX-loader ARM64 runtime AAR build; verify AAR contents, exact size and SHA-256.
- [ ] Update the pinned runtime dependency only after the new AAR is published and verified.
- [ ] Rebuild a standalone APK only when explicitly requested; then device-check the ornament alignment, Uthmani corpus, Tajweed and difficult-word colors on Huawei MatePad.
- No emulator, APK, or merge to main.


## Pass 106 — optional reader asset usability (2026-12-31)
- [x] Add a direct retry action for installed-but-unreadable Tajweed data, reusing the existing consent-confirmed installer.
- [x] Add a direct Downloads action for missing Quranics V5 difficult-word data and retain the existing missing-Uthmani download action.
- [x] Keep Tajweed and ornament downloads manual and confirmation-gated.
- [ ] Verify exact-head Kotlin tests, Android test compilation, Kotlin compilation and lint.
- [ ] Complete and verify the full ONNX-loader ARM64 AAR, then update the Gradle size/SHA pin.
- [ ] Build a new standalone APK only after explicit request; verify on Huawei MatePad.
- No emulator, no merge to main.


## Pass 107 — Tajweed mark rendering (2026-12-31)
- [x] Apply QTD1 marks-only records to QVP mark paths using exact QPC offsets, including word-level marks.
- [x] Keep ordinary QTD1 character spans on the existing inclusive QPC selector path.
- [ ] Verify exact-head Kotlin tests, Android test compilation, Kotlin compilation and lint.
- [ ] Finish and verify the full ONNX-loader ARM64 AAR; update the pinned Gradle dependency only after the artifact is verified.
- [ ] Build and device-test a new APK only after explicit request.


## Pass 108 — offline page archive resolution (2026-12-31)
- [x] Load the installed QVP page archive by its pinned contract version rather than requiring a successful live catalog fetch.
- [x] Attempt local reader loading without waiting for the catalog; keep the page download screen for missing/corrupt local assets.
- [x] Separate the optional Tanzil Uthmani corpus state from the QVP printed-page archive state.
- [ ] Verify exact-head Kotlin tests, Android test compilation, Kotlin compilation and lint.
- [ ] Complete and verify the full ONNX-loader ARM64 runtime AAR; update the app pin only after exact artifact verification.
- [ ] Build and device-test a new APK only after explicit request.


## Exact-head verification and next closed work slice — 2027-01-01
- [x] Exact-head CI run `53044324629` passed on `5ec09f11e8a7dc3f4e823b851518924bb11e41e9`: Kotlin, unit tests, Android-test compilation, lint, Quran package/content checks and stable Debug certificate verification.
- [ ] Physical-device functional acceptance remains open; CI did not run emulator instrumentation or produce an APK.
- [ ] Next P0 slice: verify Uthmani page/word data, Tajweed scheme application and Mushaf viewport/gesture geometry against existing package contracts; change existing implementation only where a reproducible source defect is found.
- [ ] Tasmee remains source-integrated but not device-accepted. Validate model/session compatibility and inference on supported ARM64 hardware before claiming the reported ONNX issue is fixed.
- [ ] Recover the original Quran Build 41 keystore or obtain explicit approval for one-time signing migration before APK packaging.
- No branch change, no merge to `main`, no APK and no emulator.


## Pass 109 — reader gesture and page lifecycle
- [x] Correct pinch direction: pinch-out expands the presentation; pinch-in returns.
- [x] Preserve QVP native pinch zoom when presentation-stage changes are already at their boundaries.
- [x] Prevent page-data reloads for presentation, zoom, paper and marker-only changes; retain reloads for Tajweed/ornament asset toggles.
- [ ] Run exact-head Kotlin tests, Android test compilation, Kotlin compilation, lint and Quran package/content checks.
- [ ] Validate presentation pinch and native zoom behavior on Huawei MatePad; source review is not device acceptance.
- [ ] Keep Tasmee ONNX inference/device compatibility and original signing-key recovery as separate open gates.
- No APK, emulator, or merge to `main`.


## Pass 110 — verification and ASR contract audit (2027-01-01)
- [x] Pass 109 exact-head CI: run `53095211263` succeeded on `8135b7c9d88a4f5de9fb73676acb9fc4ada9d0cd` (Kotlin, unit tests, Android-test compilation, lint, Quran package/content checks and stable Debug certificate verification).
- [x] Audit the pinned ONNX model's actual input/output contract and confirm the runner's tensor ranks/names and vocabulary dimension match.
- [x] Verify the published ARM64 ONNX Runtime AAR size, SHA-256, JNI/native library presence and Gradle pin.
- [ ] Reproduce session creation and one real recognition pass on supported ARM64 hardware; HarmonyOS acceptance remains open.
- [ ] Continue existing Mushaf viewport and optional Uthmani/Tajweed visual acceptance; source CI is not device rendering proof.
- [ ] Recover the original Quran Build 41 signing key before producing an update-compatible APK, unless the user explicitly authorizes a one-time migration.
- No APK, emulator, branch change or merge to `main`.

## Pass 111 — reader text-size presentation (2027-01-01)
- [x] Map Natural/Expanded/Focus to printed/first reflow/second reflow zoom floors in the existing QVP renderer.
- [x] Preserve any manual zoom step above the selected presentation floor.
- [x] Keep pinch transitions aligned with the current presentation baseline; retain native zoom when the user has zoomed beyond that baseline.
- [x] Add unit coverage for the presentation zoom policy.
- [ ] Verify exact-head Kotlin tests, Android test compilation, Kotlin compilation, lint and Quran package/content checks.
- [ ] Validate actual page size, text clarity, scrolling and pinch transitions on Huawei MatePad portrait/landscape.
- No APK, emulator, or merge to main.


## Pass 112 — word-level accessibility
- [x] Pin implementation to the existing QVP 0.11.0 API; use canonical wordLabel and hitAreasView rather than duplicating Quran text or geometry.
- [x] Add focusable/clickable virtual accessibility nodes for visible words and route activation through the existing word-tap action.
- [x] Invalidate virtual accessibility geometry when the reader viewport or zoom changes.
- [ ] Verify TalkBack Arabic labels, per-word traversal/focus order, activation, and long-page scrolling on the Huawei MatePad and a phone.
- [ ] Run exact-head Kotlin tests, Android-test compilation, Kotlin compilation, lint and Quran package/content validation.
- No APK, emulator or merge to main.


## Pass 113 — center coverage and closure plan (2027-01-01)

### Verified implemented foundations
- [x] 16 center destinations are routed in the standalone activity.
- [x] Wird/Khatmah: local plan persistence, recurrence materialization, sequential/fixed allocation, reminders, pause/resume, rescheduling and calendar.
- [x] Hifz/Murajaah: persisted sessions, progressive per-word reveal for a selected ayah, mastery and due-review scheduling.
- [x] Tasmee: private local recording, playback, deletion, optional on-device ASR package, transcript/word feedback review workflow.
- [x] Tafsir, translation and word-meaning package/catalog/install foundations and reader integration.
- [x] Topics: local topic create/edit/delete and ayah linking.
- [x] Recitations: searchable reciter catalog and streaming playback; offline downloads remain blocked until each recording's redistribution rights are verified.
- [x] Downloads, personal library, calendar, statistics and unified theme/settings screens have active routes and local persistence/services.

### Remaining center work — ordered
- [ ] P0: exact-head CI must pass after Pass 114 removed the invalid Compose `weight` import; then add targeted tests for virtual-word labels, hit-area mapping, focus invalidation and action routing.
- [ ] P1 Hifz/Murajaah: implement the domain's FULL_AYAH, SELECTED_WORDS, PROGRESSIVE, PAGE and SURAH mask modes in the UI; add session resume/next-ayah flow and explicit per-ayah mistake capture rather than only one-ayah reveal.
- [ ] P1 Topics: allow unlinking/editing an individual ayah relation; include tags in screen search; add duplicate-link and empty-topic acceptance tests.
- [ ] P1 Wird/Khatmah: acceptance-test progress for repeated schedules versus sequential allocations, plan edit, pause/resume reminders, missed-entry rescheduling and end-date behavior; expose per-plan completion and missed-day summaries clearly.
- [ ] P1 Tasmee: verify package/model session creation and inference on physical ARM64; test recording lifecycle, permission denial, app interruption, playback and delete; keep machine output assistive-only and never silently mark a memorization attempt correct.
- [ ] P2 Recitations: add persistent player controls/queue and clear current-playing state across app navigation; keep offline download disabled until recording-specific rights are documented.
- [ ] P2 Downloads/content: audit every package's provenance, license, edition, coverage, integrity, update/rollback and uninstall behavior; translations must not appear as installed until their payload is verified and selected.
- [ ] P2 Personal library: acceptance-test bookmark edit/delete, note edit/delete, collection CRUD, duplicate prevention, stable page/ayah navigation and backup/export policy.
- [ ] P2 Statistics: reconcile unique ayah counts, repeated plan occurrences, review outcomes and Tasmee attempts; add period filters and drill-down before calling the dashboard complete.
- [ ] P2 Calendar/settings: test time-zone/day-boundary and reminder rescheduling; verify theme and appearance changes on every standalone screen, dialog, page and widget surface.
- [ ] P3 Physical acceptance: TalkBack word traversal, phone/tablet portrait/landscape, process death, offline cold start, low-storage and interrupted downloads.

### Closed-scope rule
- Do not create parallel centers or duplicate repositories. Extend the existing standalone routes, shared domain models and host-owned services.
- No APK, emulator, branch change or merge to main until separately authorized.


- [x] Topics: include tags in center search and allow removing an individual ayah link while retaining the topic and its other links.

- [x] Topics: fix the Compose `Modifier.weight` import compile error found by Pass 113 exact-head CI; re-run CI before closing the slice.

- [x] Hifz single-ayah screen: wire progressive, full-ayah, and selected-word mask modes to the persisted session.
- [x] Hifz multi-ayah: implement PAGE and SURAH sessions with canonical reference resolution, per-ayah masks, navigation and session-wide result handling.
- [ ] Hifz UI acceptance: verify mode switching, reset/reveal, process-death restoration and TalkBack labels on physical devices.


## Verification gate — Pass 116
- The missing `QuranMaskMode` import in the single-ayah Hifz practice screen is repaired.
- Re-run exact-head Kotlin, unit-test, Android test-compilation and lint checks before marking Pass 116 verified.
- Multi-ayah PAGE/SURAH sessions remain open; this repair does not mark them complete.


- [x] Personal library: add note editing without replacing the note ID or original creation timestamp.
- [x] Personal library: add collection edit/delete; preserve collection identity, creation time and topic links on edit, and confirm deletion without deleting referenced content.
- [ ] Personal library: verify CRUD persistence across process death, duplicate handling, and page/ayah navigation on a physical device.


- [x] Hifz multi-ayah: persist the active ayah and restore it when a saved session resumes.
- [x] Hifz multi-ayah: add page/surah resolution and multi-reference serialization tests.
- [ ] Hifz UI acceptance: verify page/surah expansion, navigation, reset/reveal, session result semantics, process-death restoration and TalkBack labels on physical devices.


- [x] Pass 119: monthly multi-day and yearly multi-date recurrence, with reminder payload parity and backward-compatible defaults.
- [x] Plan editing/revision workflow and safe rescheduling — closed by Pass 120 and regression-tested in Pass 124.
- [x] Missed-entry reconciliation — closed in the plan and Calendar routes by Pass 120/126; exact-head CI and device acceptance remain separate gates.


- [x] Pass 120: edit existing plan settings without replacing identity or erasing partial/completed history; replace only unstarted future entries and reconcile existing overdue entries to MISSED.
- [ ] Acceptance: verify edit/reschedule/reminder lifecycle across process death and on physical device, including long historical plans and timezone/day-boundary changes.


## Pass 121 — plan lifecycle regression tests
- [x] Add coordinator tests for safe plan edits, preservation of partial/completed history, future planned-entry replacement, and reminder cancellation.
- [x] Add overdue-entry tests for MISSED reconciliation, preserved completed ayah ordinals, and reminder cancellation.
- [ ] Exact-head no-APK CI must pass before this test slice is closed.
- [ ] Continue with statistics period filters/drill-down, persistent recitation playback, content-package lifecycle audit, and remaining center acceptance.
- No APK or emulator.


## Pass 122 — statistics center
- [x] Add 7/30/90-day reading-period selection.
- [x] Separate unique ayahs from repeated reading occurrences and active reading days.
- [x] Add drill-down details for plan outcomes, current mastery/due reviews, Tasmee lifetime count and topic totals.
- [ ] Exact-head CI and source-level acceptance are pending.
- [ ] Further statistics work: validate time-boundary semantics and add dedicated aggregation tests before marking the center complete.


## Pass 123 — center wiring and archive cleanup
- [x] Hoist recitation player ownership to standalone Activity lifetime; keep playback alive while switching centers.
- [x] Add persistent mini-player pause/resume/stop controls to the existing Activity content layer.
- [x] Use the operational calendar timezone and day boundary for 7/30/90-day statistics windows.
- [x] Document all dashboard destinations with their UI route and domain/data execution path in the existing architecture document.
- [x] Confirm old extracted sources are already under the existing documentation archive; do not create another archive path.
- [ ] Exact-head Kotlin, tests, Android test compilation, lint and stable signing verification.
- [ ] Physical-device acceptance for playback interruption/navigation, process recreation, calendar boundaries and all center flows.
- [ ] Continue orphan-code/reference audit; delete only code proven unused by all hosts, otherwise retain in the existing archive.
- No APK, emulator, new implementation paths or merge to main.


## Pass 124 — no-new-path consolidation and route audit
- [x] Move plan lifecycle coordinator tests into the existing domain engine test file.
- [x] Remove the temporary standalone coordinator test file; no new test path remains from that slice.
- [x] Audit all 16 dashboard destinations against the Activity route branches.
- [ ] Exact-head CI must include the consolidated suspend tests, player hoisting and calendar-aligned statistics.
- [ ] Finish remaining integration and device acceptance only after CI passes.


## Pass 125 — suspend test execution
- [x] Add test-only coroutines core dependency to the existing domain module for suspend lifecycle tests.
- [ ] Confirm dependency resolution, test execution and full Kotlin/lint verification on exact HEAD.
- Production runtime dependency graph remains unchanged.


## Pass 126 — calendar and topics
- [x] Reconcile overdue entries to MISSED from Calendar as well as plan screens, using the same coordinator and persisted repository.
- [x] Keep future schedule materialization bounded to the visible month and operational day.
- [x] Bound topic relation notes to the model limit and correct the actionable empty-topic message.
- [x] Confirm same-reference topic links are replaced/deduplicated by existing Activity + DataStore behavior.
- [ ] Exact-head CI for Passes 123–126.
- [ ] Physical-device verification of month changes, operational midnight, and topic create/link/edit/remove/reopen flows.


## Pass 127 — content package installed-state gate
- [x] Require package identity, inclusion declaration and non-empty validated payload before showing word meanings as installed.
- [x] Keep embedded word meanings non-removable separately from their canonical Quran text package.
- [ ] Exact-head CI and package lifecycle acceptance.


## Pass 128 — CI efficiency without reducing code checks
- [x] Run the large pinned QVP archive verification only for manual dispatch or relevant Quran source/package changes.
- [x] Include standalone quran-data and quran-reader-ui QVP integration paths in change detection.
- [x] Keep Kotlin, tests, Android test compilation, lint and signing verification on normal `[verify]` commits.
- [ ] Verify the workflow change and latest application code on exact HEAD.


## Pass 129 — Hifz accessibility and Tasmee safety
- [x] Give hidden/revealed word controls explicit Arabic accessibility descriptions without exposing hidden Quran text.
- [x] Disable no-op reveal controls in progressive/page/surah practice while preserving selected-word toggles.
- [x] Distinguish selected hidden-word count from progressive reveal progress.
- [x] Keep Tasmee recognition assistive-only and preserve source recordings when ONNX execution fails.
- [ ] Physical-device TalkBack traversal, focus refresh and touch-target acceptance.
- [ ] ARM64 device inference acceptance for the pinned ONNX package; investigate actual runtime error before claiming model compatibility.
- [ ] Exact-head no-APK CI for Pass 129.


## Pass 130 — Tasmee retry-state consistency
- [x] Preserve a previously successful assistive transcript and score if a later retry fails.
- [x] Mark a first-time recognition failure as UNAVAILABLE while retaining the private recording.
- [x] Add regression tests for first failure and failed retry.
- [ ] Exact-head no-APK CI and physical ARM64 runtime acceptance.


## Pass 131 — APK quality gate and signing
- [x] Make the standalone APK workflow run unit tests, Android compilation and lint on the exact build commit before packaging.
- [x] Keep the original installed standalone Quran signing certificate mandatory; do not substitute the Azkar certificate.
- [ ] Add the original standalone Quran signing secrets to repository Actions, rerun the failed signing gate, then produce and verify the APK artifact.
- [ ] Exact-head no-APK CI must finish successfully.
- [ ] Physical MatePad/phone accessibility and ARM64 inference acceptance remain device-only checks.


## Pass 132 — approved signing-key change
- [x] Reuse the existing stable Azkar Debug keystore secrets for the standalone Quran APK, as explicitly directed by the user.
- [x] Verify the signing certificate against `docs/DEBUG_SIGNING_CERT_SHA256` before packaging.
- [ ] Run exact-head tests, compilation and lint, then package and verify the APK artifact.
- [ ] Preserve the installed Quran Build 41 app until the user decides how to handle the signing-certificate mismatch; do not claim this APK is an in-place update.
- [ ] Physical MatePad/phone TalkBack and ARM64 inference acceptance remain device-only checks.
