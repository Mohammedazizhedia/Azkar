

## 2026-12-29 — Fix extracted Quran domain test compilation
- Fixed the tafsir tamper-test fixture to append a byte with explicit byte-array concatenation; the prior expression did not compile under the CI Kotlin compiler.
- CI #7357 had passed all pinned Quran source validations before reaching this single test-compilation error.
- Exact-head no-APK CI pending; no emulator/device test or main merge.


## 2026-12-29 — Domain verification passed; data boundary audited
- CI #7366 passed on exact HEAD `2ddb15992a3f18202a5a17d43aa857df1c2e9640`, including Quran source/package validation, domain tests, Android compilation and lint.
- Confirmed APK, signing and emulator jobs were skipped; no device validation is claimed.
- Audited all 17 active Quran data files and recorded the Android/WorkManager/host dependencies that must be separated before extraction.


## 2026-12-29 — Scaffold reusable Quran data library
- Created `:quran-data` Android library and wired the existing Azkar host to depend on it; production implementations remain in place pending the first safe migration batch.
- Added explicit module unit-test and lint tasks to the no-APK verification workflow.
- Exact-head verification requested; no APK, emulator/device run or main merge.


## 2026-12-29 — Extract catalog signature verifier
- Moved the Ed25519 catalog signature verifier into `:quran-data` while preserving its package and caller API.
- Archived the original Android-host source and added isolated tests for valid signatures and modified payload rejection.
- Exact-head no-APK CI requested for this extraction; no APK or emulator run.

## 2026-12-29 — Extract strict Quran catalog parsing
- Moved the catalog parser and item model into `:quran-data`, with a module-owned contract for supported categories and verified Tanzil metadata.
- Archived the original host definitions and added parser validation tests for metadata, duplicate IDs, HTTPS policy and unsupported categories.
- Exact-head CI will verify the combined data-module extraction; no APK or emulator run.


## 2026-12-29 — Decouple catalog trust anchor from BuildConfig
- Added a reusable `QuranCatalogTrustProvider` contract in `:quran-data` and an Azkar host adapter with the unchanged Ed25519 public key.
- Repository injection and WorkManager worker now read the same provider; removed the key BuildConfig field.
- Verification is intentionally grouped after the next coherent coding slice. No APK, emulator/device run or main merge.


## 2026-12-29 — Extract recitation catalogue parsing
- Added reusable recitation option/audio metadata models and MP3Quran v4 parser to `:quran-data`.
- Kept network/cache and playback in the Android host, delegating validation to the extracted parser without changing existing worker/UI references.
- Verification deferred until the coherent coding batch is complete; no APK, emulator/device run or main merge.


## 2026-12-29 — Extract pinned HTTP download primitives
- Moved the resumable SHA-pinned HTTP downloader and transient HTTP retry policy into `:quran-data`.
- Archived the original Android-host files; existing download workers retain their call sites and package references.
- Verification deferred until the coding batch is complete; no APK, emulator/device run or main merge.


## 2026-12-29 — Isolate Quran.ws QVP/QVL integration
- Added a reusable Madinah-pages integration contract and moved Azkar-specific QVP/QVL validation, WorkManager scheduling and page-store readiness into a host adapter.
- Download-center repository no longer directly imports Quran.ws worker/store classes; persisted identifiers and storage behavior are preserved.
- Verification deferred until the coding batch is complete; no APK, emulator/device run or main merge.


## 2026-12-29 — Close Quran data-boundary coding batch
- Completed trust-provider, recitation parser/model, pinned HTTP helper/policy, and QVP/QVL host-integration code slices.
- Added focused unit coverage for the extracted recitation parser. Earlier Actions events without `[verify]` were skipped and are not treated as validation.
- Exact-head grouped no-APK verification is the next gate; no APK or emulator/device run.


## 2026-12-29 — Standalone centers follow-up
- Connected the standalone download center to signed and pinned offline package queues with progress, cancellation, retry and supported removal.
- Added storage-capacity checks for pinned libraries.
- Isolated standalone recitation downloads from Azkar's recitation storage while preserving existing host defaults.
- Made reader bookmark saving idempotent.
- Fixed QVP AAR subproject references in both host Gradle files.

- Added optional labels for saved Mushaf bookmarks and made the save action non-destructive.
- Kept download card installation status synchronized with worker completion.

- Gated offline recitation downloads pending recording-specific rights verification and removed idle polling from the streaming screen.
- Disabled download actions for catalog package types that do not yet have a verified installer.


## 2026-12-29 — Repair standalone Quran grouped CI configuration
- Fixed the exact CI blocker in both Android hosts: the QVP AAR file collection now declares its producing task by the explicit `:quran-reader-ui:downloadQvpAar` task path instead of eagerly resolving a task provider during cross-project configuration.
- The shared reader UI remains the owner of the pinned, SHA-256-verified QVP AAR; standalone and Azkar hosts consume the same artifact.
- This patch changes build wiring only. Exact-head grouped no-APK CI is the acceptance gate; no APK, emulator or device test.


## 2026-12-29 — Correct standalone automatic reading progress
- Automatic page-exit reading now records to the general reading history even without active plans.
- Only plans with a daily entry on the same operational date receive progress from the page event; unscheduled plans are excluded.
- Prevented a second event from being recorded during screen disposal after a page was already confirmed.
- Exact-head grouped no-APK CI pending; no APK or emulator.


## 2026-12-29 — Pass 50
- Fixed two `:quran-domain:compileKotlin` errors found by run `52505961687`: nullable serializer descriptor extension and suspend reminder cancellation callable references.
- Commit: `5a78ff44b077b7e9cca5faac707087ddb4804495`.
- No APK/emulator. CI for the fix commit is still pending visibility in Actions.

- Verification gate requested after Pass 50 compile repairs; no APK/emulator.


## 2026-12-29 — Pass 51
- Personal library changed to one continuous list and now exposes persisted study collections, including create/view flows based on saved ayah references.
- Hifz and Murajaah center identity/labels are now distinct.
- Source commits: `daf778c`, `00eed76`, `ff328d0`. CI not yet confirmed; no APK/emulator.


## 2026-12-29 — Pass 52
- Added searchable reciter and topic lists to make long center contents discoverable.
- Commits: `c1166f8`, `cc01ef9`. CI pending; no APK/emulator.


## 2026-12-29 — Pass 53
- Added a dashboard-wide search and visible center count so users can find centers without relying only on scrolling.
- Commit: `fc54978`; no APK/emulator. Exact-HEAD CI pending.


## 2026-12-29 — Pass 54
- Random Hifz test is now disabled until saved mastery data exists.
- Commit: `1071aaa`; no APK/emulator; exact-HEAD CI pending.


## 2026-12-29 — Pass 55
- Plan creation now uses native date and 12-hour time pickers instead of manual date/time text entry.
- Commit: `ad9aaf8`; no APK/emulator; CI pending.


## 2026-12-29 — Pass 56
- Tasmee recording supports a selected ayah range within one surah and stores all selected references with the private local recording.
- Commit: `ff241f5`; no APK/emulator; CI pending.


## 2026-12-29 — Pass 57
- Added required Material 3 opt-in for native plan date/time pickers. Commit: `2a55877`.


## 2026-12-29 — Pass 58
- Daily-entry rescheduling now uses a native calendar picker.
- Commits: `a138edf`, `1efd4b0`; no APK/emulator; CI pending.


## 2026-12-29 — Pass 59
- Improved standalone center discoverability: phone dashboard now uses full-width rows; larger layouts use two or three columns with adaptive card proportions.
- Search result count now reports visible centers against the total 15 destinations.
- No APK/emulator; exact-head CI pending.


## 2026-12-29 — Pass 60
- Added a dedicated standalone Quran calendar center with month navigation, scheduled-day indicators, daily plan progress and direct links to the relevant plan centers.
- Plan-center calendar actions now open the dedicated calendar instead of the limited upcoming-dates dialog.
- Reuses the app's existing operational calendar/time source. No APK/emulator; exact-head CI pending.


## 2026-12-29 — Pass 61
- Added display labels for all persisted calendar states, including partial completion and rest days.
- Requested exact-head Kotlin/test/lint CI for the responsive dashboard and dedicated calendar center. No APK/emulator.


## 2026-12-29 — Pass 62
- Fixed the remaining suspend reminder cancellation callable reference reported by `:quran-domain:compileKotlin` in run `52509540646`.
- Exact-head no-APK CI requested. No APK/emulator.


## 2026-12-29 — Pass 63
- Made Tasmee comparison availability visible on each saved recording and in the center subtitle.
- Improved recitation library loading/search/empty states to show why no cards are currently visible.
- No APK/emulator; exact-head CI pending.


## 2026-12-29 — Pass 64
- Prevented historical calendar browsing from materializing past plan entries or triggering past reminders; current/future scheduling remains intact.


## 2026-12-29 — Pass 65
- Added visible loading and retry states to the download center.
- Added explicit loading/error states to translation and word-meaning centers so package checks are not mistaken for missing content.
- No APK/emulator; exact-head CI pending.


## 2026-12-29 — Pass 66
- Corrected dashboard descriptions to reflect actual center capabilities and visible licensing/availability boundaries.


## 2026-12-29 — Pass 67
- Download center now visibly lists translation installation and offline recitation downloads as pending approval, with actions disabled rather than hiding the missing capabilities.
- No APK/emulator; exact-head CI pending.


## 2026-12-29 — Pass 68
- Made the recitation center's offline-download rights restriction visible before opening an individual reciter.


## 2026-12-29 — Pass 69
- Preserved the originating plan center when navigating to the dedicated calendar and returning; calendar day links still open the relevant plan center.


## 2026-12-29 — Pass 70
- Fixed two Kotlin compile errors reported by CI: explicit plan decoder type argument and invalid Compose weight imports in reader/plan/calendar screens.
- No APK/emulator; exact-head CI pending.


## 2026-12-29 — Pass 71
- Corrected the custom weekday test fixture: its selected weekdays now match its Monday/Wednesday/Friday expected dates.


## 2026-12-29 — Pass 72
- Requested a new exact-head no-APK CI run after the center visibility, calendar, package loading, rights-state and Kotlin/test fixes.
- No APK or emulator.


## 2026-12-29 — Pass 73
- Corrected the custom weekday test assertion to compare the ISO weekday set, not a sorted sequence that conflicts with chronological dates crossing the week boundary.


## 2026-12-29 — Pass 74
- Requested exact-head no-APK CI after the latest recurrence test assertion correction and all center visibility/navigation updates.
- No APK/emulator.


## 2026-12-29 — Pass 67
- Fixed two Kotlin compile errors and strengthened the custom schedule date test after CI failure `52511111875`.
- No APK/emulator; exact-head CI pending.


## 2026-12-29 — Pass 68
- Added section quick navigation and visible center counts to make all dashboard groups discoverable on phone and tablet.


## 2026-12-29 — Pass 69
- Added the missing explicit `TextButton` import used by dashboard quick navigation.


## 2026-12-29 — Pass 70
- Recorded the exact-head CI hold after the previous run was cancelled by a newer commit; no successful verification is claimed.


## 2026-12-29 — Pass 71
- Recorded final verification checkpoint after dashboard discoverability and compile/test repairs. No APK or emulator run.


## 2026-12-29 — Pass 75: exact-head verification and staged Back correction
- Exact-head CI run `52532921866` passed on `f1a6f4d`, including unit tests, Android test compilation, Kotlin Debug/Release compilation, lint, and Quran source/package validation. APK and emulator jobs were skipped.
- Static review found the Focus floating Back button called the host exit callback directly. It now calls the shared staged Back handler, preserving Focus → Expand → Normal → exit.
- Fix commit `0ffb3299218e16b1467ea6f5f16f510b22605c70`; exact-head CI pending. No APK/emulator.

- Exact-head verification trigger for Pass 75 staged Back correction; run Kotlin/tests/lint and Quran package checks only. No APK or emulator.

- Added a reader-scoped Android system BackHandler for Expand/Focus, preventing the Activity's generic center-exit handler from bypassing stage unwinding. Commit `c32a85ba865df02176fad698564d35a1e6267a3e`; exact-head CI pending.

- Exact-head verification trigger for visible and system Back stage-unwinding fixes; Kotlin/tests/lint and Quran package validation only. No APK/emulator.

- The earlier verification attempt for commit `f79ff2b` was cancelled when the branch advanced to include the system BackHandler. This commit requests a fresh exact-HEAD verification of both visible and system Back fixes.


- Stage 1 now enables QVP 0.11.0 native fill-height layout, distinct from the printed-fit default and chrome-free Focus stage. This opens line leading vertically without stretching glyphs; it does not widen the printed page. Width utilization and physical acceptance remain open. Source commit `9d92be772de2e0054a0b8688ed176f4c5c6952bd`; exact-head CI pending. No APK/emulator.



- Strengthened QVP/Hafs mapping: require and validate each sidecar's canonical shared word number `w` against the key-derived Hafs identity; added a mismatch regression test. Exact-head CI and the 604-sidecar archive-backed run pending. No APK/emulator.


- Hardened the real QVP release verifier: QVL layers now require a complete QVL1 header with matching format version and embedded page number; duplicate/incomplete page identities fail validation. Exact-head CI pending.

## 2026-12-29 — QuranEnc offline translations
- Added a QuranEnc.com translation catalog client and versioned offline installer.
- Translation downloads preserve each source surah response, including footnotes, and validate all 114 surahs / 6,236 Hafs ayahs before atomic installation.
- Added resumable WorkManager downloads, source-version recheck, offline ayah lookup, edition selection, update and removal.
- The translation center now exposes the source edition/version and publisher terms. Exact-head CI and first real download validation are pending.
- No APK or emulator.

## 2026-12-29 — Difficult-word reader integration
- Connected verified Quranics V5 word meanings to the QVP page renderer on each page load/navigation.
- Only difficult words with exact QVP identity and unchanged source-word match are highlighted; no Quran text rewriting or fuzzy matching.
- Added domain test for QVP key mapping and difficult-word filtering. Exact-head CI pending.

## 2026-12-29 — Tasmee and audio rights assessment
- Identified a viable optional offline ASR candidate: Tilawi FastConformer Quran (CC BY 4.0 model) and MIT-licensed matching core. No model has been integrated or downloaded; Android/Kotlin ONNX adaptation and target-device profiling remain.
- Kept offline recitation redistribution as a rights gate; an API endpoint or audio URL alone is not treated as a per-recording redistribution license.


## 2026-12-29 — Pass 77
- Fixed the existing standalone translation screen compile errors and connected its entry from the existing download center.
- Kept translation packages opt-in and separate from the base APK; no new app path or module was added.
- Exact-head no-APK CI pending. No APK/emulator.


## 2026-12-29 — Pass 78
- Removed automatic network fetches for Tajweed and Mushaf ornaments during reader page load. Optional data is read locally only.
- Added explicit confirmation before optional Tajweed/ornament downloads and tests for missing/corrupt local ornament data.
- Reaffirmed the lightweight base APK policy: no optional large content bundled or auto-downloaded.
- Exact-head no-APK CI pending. No APK/emulator.


## 2026-12-30 — Pass 81: Tasmee ASR model audit and Kotlin CTC foundation
- Added a no-APK CI workflow that verifies the official Tilawi FastConformer model at an immutable Hugging Face revision, checks its publisher SHA-256 and generates a reduced ONNX operator config.
- Audit passed: 88,307,366-byte model, 40 operators including `com.microsoft::MatMulNBits`; model I/O signature confirmed for raw audio and 1,025 CTC classes.
- Added pure Kotlin Arabic normalization and greedy SentencePiece/CTC decoding with unit tests; inference and automatic word-level grading are not yet connected.
- Selected the safer Android delivery architecture: reduced native runtime built into the app only after size/ABI validation; model and text assets remain optional downloads. No arbitrary downloaded native code.
- Exact-head app CI pending. No APK or emulator.


## 2026-12-30 — Passes 82–86: Tasmee recognition foundations
- Added conservative canonical ayah-fragment location, word alignment and separate reached-passage/full-passage scores; uncertain substitutions suppress scoring.
- Added silence gating, bounded 20s audio windows with 2s overlap, conservative transcript stitching, and backward-compatible local transcript/per-word feedback fields.
- Added the pinned ONNX tensor contract and fixed CTC blank token ID at 1024.
- Added band-limited 16 kHz mono PCM conversion, local AAC/M4A MediaCodec decoding, and mono 16 kHz recording preference with 44.1 kHz fallback.
- Added focused regression tests. Exact-head no-APK CI is pending; the custom ARM64 ORT AAR build is also pending after an initial Python 3.8 container compatibility failure and Ubuntu 22.04/Python 3.10 correction.
- No ASR inference is connected to the UI yet. No APK or emulator.
- Added mid-ayah word-offset location and safe partial-start feedback; ambiguous repeated starts are rejected rather than guessed.



## 2026-12-30 — Pass 88: consecutive-ayah Tasmee matching
- Added bounded multi-ayah transcript matching across up to six consecutive ayahs within a surah, with start/end ayah and word offsets.
- Added conservative ambiguity rejection and regression tests for cross-ayah matching and duplicate locations.
- Added passage-relative word offsets alongside ayah-local offsets for correct mid-ayah feedback alignment.
- Corrected nullable expected-word indexing in the judge after CI identified the compile failure.
- Fixed two nullable expected-word index compile errors found by the prior exact-head CI in the word judge. This does not yet perform ONNX inference or CTC-table-assisted acoustic candidate retrieval. Exact-head no-APK CI requested after the fix; no APK/emulator.


## 2026-12-30 — Pass 88 CI test corrections
- Adjusted the CTC decoder expectation to the documented Arabic comparison normalization (hamza folding), preserving first-index tie behavior.
- Corrected the expected passage-relative end offset for the five-word mid-ayah fragment (start 5, end 9 inclusive).
- The reduced ONNX Runtime v1.28.0 AAR build succeeded: ARM64-only archive, 2,014,268 bytes, with `libonnxruntime.so` (4,628,064 bytes) and `libonnxruntime4j_jni.so` (107,568 bytes). This is build/package validation only, not model inference or device validation.
- Exact-head no-APK CI requested after test corrections; no APK/emulator.


## 2026-12-30 — Pass 89: optional ONNX runner foundation
- Added an optional dynamically loaded ONNX runner using the pinned v1.28.0 API and ARM64 native runtime package. The runner checks the exact input/output contract and keeps the native runtime outside the base APK.
- Confirmed the custom AAR build and inspected its ARM64-only contents and exact sizes.
- Pending optional package installer, model/vocabulary asset validation, runtime inference, and recording-review integration. No device test or APK.
- Exact-head validation requested for Pass 89 runner and Pass 88 test corrections.


## 2026-12-30 — Pass 90: ASR asset verification loader
- Added runtime-side validation for pinned Tilawi vocabulary, CTC token reference table, Quran text and source notice. Model file is checked against its pinned SHA-256 and exact size.
- Added full ordered 6,236-ayah / 114-surah coverage checks and per-ayah token ID validation. Derived ASR text is isolated from the Quran reader display source.
- Package install, inference connection and golden/device validation remain pending. No APK/emulator.
- Exact-head no-APK verification requested for the runner and ASR asset loader.


## 2026-12-30 — Pass 91: optional ASR package lifecycle
- Added secure extraction, full manifest/file hash checks, atomic install/rollback and removal for the optional ASR package.
- Added resumable WorkManager download handling and surfaced the package in the existing Downloads center.
- Extended the pinned asset audit and added a reproducible ARM64 package builder with license notices and versioned prerelease publishing.
- Package build and release are pending; app-side expected size/SHA remain disabled until verified. Recording inference/review integration remains pending. No APK/emulator.
- Exact-head no-APK CI requested for the optional package worker, installer and Downloads center wiring.


## 2026-12-30 — Pass 92: recording-to-review recognition
- Added the on-device recognition orchestrator: 20-second windows/2-second overlap, optional ONNX inference, CTC decoding, transcript stitching and conservative verse-span matching.
- Connected recording save to optional local recognition when the package is installed. Persisted transcript and canonical Hafs word feedback without modifying displayed Quran text; ambiguous/out-of-selection matches do not receive a score.
- The full pinned model/text asset audit passes. Reduced ARM64 runtime build is queued/in progress; package release and download pin are pending. No APK/emulator.
- Exact-head no-APK verification requested for the ASR package lifecycle, runner and saved-attempt integration.


## 2026-12-30 — Pass 92 follow-up
- Hardened ASR download enablement so no download can start until the release size and SHA-256 are pinned.
- Close the active ONNX session before removing installed runtime files.
- Pinned model and text asset audit passed; reduced ARM64 runtime build is still in progress. No package release or download hash claimed yet.
- Exact-head no-APK verification requested; no APK/emulator.


## 2026-12-30 — Pass 93: Tasmee review UI
- Added a review dialog for saved attempts showing transcript, score fields and word-level feedback, with conservative Arabic labels for uncertain/omitted/inserted/unattempted words.
- Kept manual mistake entry available within the review flow.
- No-APK CI pending; optional package build/release still pending. No APK/emulator.


## 2026-12-30 — Pass 94: long recitation and Basmala alignment
- Enabled single-ayah matching and added same-surah stitching across overlapping audio windows for longer passages.
- Added conservative rejection for verse gaps/cross-surah spans and corrected model-side Basmala prefix handling for surah openings.
- Added regression tests for single-ayah matching, long-span stitching and gap rejection. No APK/emulator; runtime inference/device validation remains pending.


## 2026-12-30 — Pass 95: ASR package efficiency
- Switched CTC reference loading to streaming JSON parsing to limit memory use on tablets and phones.
- Removed redundant full-model rehashing after atomic package promotion and hardened the trusted release redirect allowlist.
- CI and the ARM64 package release remain pending. No APK/emulator.


## 2026-12-30 — Pass 96: CTC integrity and runtime lifecycle
- Added full 6,236-ayah CTC token-to-text round-trip validation and streaming table loading.
- Reused the process-wide ONNX runtime classloader/environment across sessions to avoid native library reload failures after activity recreation.
- ARM64 runtime AAR build is still running; package release/hash and no-APK CI remain pending. No APK/emulator.


## 2026-12-30 — Pass 97: reduced ASR runtime built; delivery gate retained
- Successfully built the custom ONNX Runtime v1.28.0 ARM64 AAR (2,014,268 bytes; SHA-256 e99887c9a1ce88eb5fbf78093044b3cc40075e60fa5b2ee1912fbeebd5999adc).
- Successfully assembled and published the combined Tasmee ASR v1.0.0 prerelease (94,445,500 bytes; SHA-256 a0f609aa25ede9fad1636b723cd54468c505c5d71fbca4bfcd92c54952443c54).
- Kept in-app download disabled: the current archive includes executable runtime code that is dynamically loaded from downloaded files. Next migration is to bundle the reduced runtime with the signed app and keep model/text assets as the optional download.
- No APK, emulator or device inference test; no main merge.


## 2026-12-31 — Pass 98: device feedback fixes
- Corrected Focus page sizing to use the viewport-aware layout used by Expand, while Focus removes the frame/chrome.
- Restored the approved Mushaf ornamental frame asset in the shared reader module; removed the rejected 3D ayah/header treatment and migrated saved settings to flat rendering.
- Added a direct Tasmee entry from the reader and explicit recognition-package readiness/download guidance in the Tasmee center.
- Added missing Uthmani text-package diagnostics and actionable WorkManager failure messages in the download center.
- Exact-head CI and physical-device verification are pending. No APK/emulator; no merge to main.

- Added visible local ASR processing feedback after recording save and disabled overlapping recording starts while analysis is running.

- Added a direct reader-settings action for manually downloading the optional surah ornament/header package.


## 2026-12-31 — Pass 99: audit and workflow recovery
- Audited the existing Quran text and Tasmee package paths before editing; no new module, screen, downloader, store or workflow was created.
- Added a direct route from the reader's missing-Uthmani-text notice to the existing Downloads center and surfaced precise package validation/hash/size failures.
- Tasmee readiness and download state now refresh on center entry; analysis failures are visible, and saved recordings can be analyzed again after package installation.
- Source/CI/device acceptance remain distinct. No APK, emulator or main merge.


## 2026-12-31 — Pass 100: shared reader header metadata
- Moved the existing Madinah surah-name/page-start/juz-start mapping into the existing shared Hafs text source and removed the duplicate from the Azkar reader.
- Populated standalone reader headers with the actual surah and juz, plus hizb when verified text metadata is installed; added a shared-map fallback when the optional text package is absent.
- Added regression tests for page metadata. CI and Huawei visual acceptance remain pending; no APK/emulator.

## 2026-12-31 — Verification follow-up
- Fixed the remaining Android compilation reference after centralizing Madinah surah names: the daily-plan Quran metadata fallback now calls the shared `QuranWsHafsTextSource` instead of the removed local map. Re-run Kotlin/tests/lint on the updated branch head; no APK or emulator requested.


## 2026-12-31 — Pass 101: CI recovery and flat reader controls
- Exact-head no-APK CI run 52951223252 passed Quran source validation, unit tests, Android test compilation, Kotlin compilation and lint.
- Corrected the surah-start-page round-trip test for short surahs sharing a printed page.
- Removed stale 3D toggles and depth slider from standalone settings because flat rendering is intentionally enforced; this avoids exposing controls that have no effect.
- Follow-up CI for the settings cleanup is required. Reader scale, frame/header composition, Uthmani package installation and Tasmee inference remain physical-device acceptance items. No APK/emulator.

- Exact-head no-APK verification requested for Pass 101 flat-settings cleanup; APK and emulator jobs remain intentionally disabled.

## 2026-12-31 — Pass 102: reader zoom correction and CI
- Changed the existing QVP page surface to STEPPED zoom and wired the four settings levels: printed/original, 1, 2 and 3.
- Fixed the last-step off-by-one caused by QVP exposing additional zoom steps separately from the printed step.
- Exact-head validation run 52959184894 passed source/package checks, unit tests, Android test compilation, Kotlin compilation and lint on commit 3aeed58d72493bed78148e3693a55b4c01c62b25.
- Requested standalone debug APK build next. No emulator, physical-device acceptance or merge to main is claimed.

## 2026-12-31 — Pass 103: standalone debug APK
- Built and uploaded `Quran_Standalone_v13.0.0_build41_debug.apk` from `standalone-quran-app` head `03562c8911c0b427b8fb36dfda01b4c397f0faae`.
- APK size 26,485,165 bytes; SHA-256 `415718493eddf02a1dd5c386f96e9af57ea08f3d2b948cf6fa40953ff1871a60`.
- GitHub Actions confirmed package `ai.bfb.azkar.quran.standalone`, version `13.0.0`, build 41, and valid v2 debug signature. APK build workflow did not run tests or emulator; exact-head tests/lint passed in run 52959184894.
- Physical-device acceptance remains open; no merge to main.

## 2026-12-31 — Pass 104: reader reliability

- Rebuilt the Tasmee runtime workflow to produce a full ONNX model loader with only the model-required ARM64 operators; runtime build is pending verification.
- Preserved native QVP surah frames when optional QVO ornament dressing fails and stopped stretching the approved frame image.
- Aligned Tajweed spans using canonical QVP word identities.
- Exposed the Quranics V5 word-meaning package as a separate download row despite its shared archive ID with the Uthmani text package.
- Normalized optional Arabic marks for difficult-word overlay matching without weakening canonical word identity checks.
- Loaded and attached the verified QVP word-form sidecar for every page before attaching its letter layer; the reader now has the Uthmani/QPC text forms required by word coloring and Tajweed character selectors.
- Disabled the QVO outer page frame while the approved static frame is active, preventing duplicate borders; QVO ayah markers and surah headers remain available.
- Allowed explicit small Uthmani text and word-meaning downloads on connected networks; large page and ASR downloads remain unmetered by default.
- Verified QVP word-sidecar hashes before JSON parsing and required successful sidecar attachment before applying Tajweed/word overlays.
- Applied QTD1 marks-only records to QVP mark paths at the exact QPC offsets, leaving the base letters unchanged.
- Ignored missing mark-path references safely before applying styles.
- Kept the long ONNX runtime build from being cancelled by later pushes and raised its build timeout to two hours.

- No APK or emulator run.


## 2026-12-31 — Reader presentation and data-state fixes
- Replaced the viewport-sized static border overlay with the existing QVP-native QVO page frame so the ornament engine aligns it to the printed page; Focus mode still removes the outer frame.
- Kept native surah frames visible whenever optional QVO dressing is absent or rejected.
- Added a clear reader status when Quranics V5 difficult-word data is missing, naming the exact optional package required for word colors.
- Clarified that the Tanzil Uthmani text corpus is a separate download from the QVP printed-page archive.
- Updated the ASR runtime audit trigger to rebuild when the app's ONNX runner, asset loader or Gradle dependency pin changes. The full ONNX-loader AAR is not yet verified; the app remains pinned to the old runtime until the replacement's size, digest and contents are confirmed.
- No APK or emulator run.


## 2026-12-31 — Optional reader asset retry and download guidance
- Added a retry action for Tajweed data when the feature is enabled but the scheme cannot be read; it reuses the existing explicit-consent installer.
- Added a direct Downloads action for missing Quranics V5 difficult-word data and retained the direct action for missing Tanzil Uthmani text.
- Updated the ornament settings fallback copy after switching the outer frame to QVP-native page geometry.
- Kept all optional content downloads manual and consent-gated. No APK or emulator run.


## 2026-12-31 — Tajweed marks-only correction
- QTD1 marks-only spans now style the exact QVP mark paths at their QPC offsets, including word-level marks, without recolouring the underlying letters.
- Non-marks-only spans retain the existing exact QPC character-range behavior.
- No APK or emulator run.


## 2026-12-31 — Offline Mushaf loading correction
- The reader now resolves the installed Quran.ws page archive using its pinned version and no longer waits for a live signed catalog to open local pages.
- Missing or damaged page data produces a specific recovery message and keeps the existing page-package download path available.
- Uthmani Tanzil text remains separately reported and downloadable from the QVP printed-page archive.
- No APK or emulator run.


## 2027-01-01 — resumed functional review
- Confirmed exact-head workflow run `53044324629` passed Kotlin compilation, unit tests, Android-test compilation, lint, Quran package/content validation and stable Debug certificate verification for `5ec09f11e8a7dc3f4e823b851518924bb11e41e9`.
- Reviewed the current Tasmee ONNX runner, ASR package contract/store and recognition service. The app packages a pinned ARM64 ONNX Runtime at build time and downloads only the model/text data; the current code does not dynamically load executable code from the optional package.
- Important evidence boundary: this source/CI review does not establish successful inference on Huawei HarmonyOS or any physical device. Keep the reported ONNX compatibility issue open until an actual model session and recognition pass are verified.
- Next bounded review: existing Uthmani/QVP word-sidecar and Tajweed rendering path, followed by reader viewport/gesture acceptance. No APK, emulator or merge to `main`.

[verify] ci(quran): verify functional review checkpoint and documentation on exact HEAD; no APK or emulator.


## 2027-01-01 — Pass 109: reader gesture and reload lifecycle
- Corrected pinch direction for presentation stages and returned boundary gestures to native QVP zoom.
- Limited reader page reloads to Tajweed/ornament data toggles; ordinary appearance changes now update the existing page view.
- Exact-head no-APK CI verification requested with the `[verify]` marker. No APK or emulator run.


## 2027-01-01 — Pass 110: exact-head CI and Tasmee contract audit
- Exact-head no-APK CI run `53095211263` passed on `8135b7c9d88a4f5de9fb73676acb9fc4ada9d0cd`, including Kotlin tests, Android-test compilation, lint and Quran source/package validation.
- Read the official ONNX audit artifact and confirmed the model expects raw float audio shaped `[batch,time]`, length `[batch]`, and emits 1,025-class log probabilities. The app's current tensor contract matches; do not change it as a speculative fix.
- Verified the published 4,422,521-byte ARM64 ONNX Runtime v1.28.0 AAR and its exact SHA-256 against the Gradle pin. A subsequent release update attempt was blocked by GitHub integration permissions; the existing published, pinned artifact is verified and unchanged.
- Physical ARM64/HarmonyOS session creation and inference remain the required acceptance test. No APK or emulator run.

## 2027-01-01 — Pass 111: readable presentation zoom
- Expanded and Focus now move to progressively larger QVP reflow steps instead of changing only line spacing; Natural keeps the printed-page size.
- Manual zoom remains authoritative when it is above the presentation stage's minimum.
- Pinch gestures now switch presentation stages at their current baseline and hand off to native QVP zoom when the page is already zoomed beyond it.
- Added unit tests for the stage-to-zoom policy. Exact-head CI pending; no APK or emulator run.


## 2027-01-01 — Pass 112: QVP word accessibility
- Added Android virtual accessibility descendants for visible QVP words using the pinned engine's Arabic word labels and live hit areas.
- Accessibility activation reuses the existing word-tap callback; no duplicate Quran text layer or alternate renderer was introduced.
- Added the AndroidX customview dependency and connected accessibility invalidation to reader layout and zoom changes.
- TalkBack behavior remains pending physical-device acceptance. No APK or emulator run.


## 2027-01-01 — Pass 113: center audit and accessibility compile repair
- Replaced all stale `invalidateWordAccessibility()` calls with the host-level virtual-word accessibility bridge refresh; these were the exact five Kotlin unresolved-reference errors reported by Pass 112 CI.
- Audited all 16 center routes and documented the implemented foundations and remaining closure tasks.
- No APK, emulator or merge to main.


- Topic search now includes tags; topic detail supports unlinking individual ayah references and scrolling long link lists.


## 2027-01-01 — Pass 114: Compose compile correction
- Removed the invalid explicit `androidx.compose.foundation.layout.weight` import from the topic detail dialog. The `Modifier.weight` call is valid inside the Row scope without that import.
- Pass 113 CI failed only at this Kotlin compilation point after the previous accessibility reference errors were repaired.
- Exact-head no-APK CI requested after this correction; no APK or emulator run.

[verify] ci(quran): verify pass 114 Compose compile correction and center audit on exact HEAD; no APK or emulator.
- Verification trigger is attached to the commit title so the no-APK workflow does not skip this exact-head check.


## 2027-01-01 — Pass 115: Hifz mask modes
- Added three working single-ayah practice modes to the existing Hifz screen: progressive reveal, full-ayah reveal, and selected-word hide/reveal.
- Kept all progress in the existing `QuranMemorizationSession` / `QuranWordMask` persistence path.
- Added a round-trip serialization test for every mask mode. PAGE and SURAH multi-ayah flows remain explicitly pending.

[verify] ci(quran): verify pass 115 Hifz modes and serialization coverage on exact HEAD; no APK or emulator.


## 2027-01-02 — Pass 116 Hifz compile repair
- Added the missing `QuranMaskMode` import identified by exact-head CI run `53181787055`.
- The earlier run passed all pinned Quran content/package checks and failed only in Kotlin compilation of the Hifz practice screen.
- Repair commit: `89542970c86bec1ee618da613acad09eb852bcd4`. Exact-head no-APK CI requested; no APK or emulator/device test.

[verify] ci(quran): verify Pass 116 Hifz mask-mode import repair on exact HEAD. No APK or emulator.


## 2027-01-02 — Pass 117: personal library management
- Added edit action and save dialog for existing Quran study notes, preserving their identity and creation timestamp.
- Added edit and confirmed delete actions for Quran study collections.
- Extended the shared repository contract and standalone DataStore with collection deletion; collection edits retain linked topic IDs and original creation time.
- Deleting a collection leaves source notes, bookmarks, topics and Quran references untouched.
- Exact-head no-APK verification required. No APK or emulator run.

[verify] ci(quran): verify Pass 117 personal-library editing and collection CRUD on exact HEAD. No APK or emulator.


## 2027-01-02 — Pass 118: PAGE/SURAH Hifz sessions
- Added canonical resolution from the selected ayah to its complete Madinah page or surah using the verified Quran index.
- Expanded each page/surah mask to the full word range while preserving any already revealed progress; added backward-compatible decoding for sessions created before the active-ayah field.
- Enabled multi-ayah practice with independent word masks and previous/next ayah navigation.
- Persisted the active ayah in the existing memorization session so resume restores the user's current position.
- Session-level mastery results now update all ayahs in the active scope; page/surah progress is shown in the practice screen.
- Added page/surah resolver tests and multi-reference serialization coverage. Physical-device and accessibility acceptance remain pending.
- No APK, emulator or merge to main.

[verify] ci(quran): verify Pass 118 multi-ayah Hifz sessions on exact HEAD; no APK or emulator.

[verify] ci(quran): verify Pass 118 multi-ayah Hifz plus legacy session compatibility and full-mask normalization on exact HEAD. No APK or emulator.


## Pass 119
- Added multiple selected days for monthly Quran plans and multiple annual dates.
- Synced reminder worker serialization/decoding with the schedule model.
- Added recurrence, leap-day, serialization, and legacy compatibility tests.


[verify] Pass 119 exact-head verification requested. No APK build or emulator.


## Pass 120
- Added a prefilled edit flow for existing Quran plans.
- Added repository support to remove only future unstarted planned entries, preserving partial/completed history.
- Added coordinator reconciliation of existing overdue entries to MISSED and exposed historical entries in plan details.

[verify] Pass 120 exact-head verification requested. No APK build or emulator.


## 2027-01-02 — Pass 121: plan lifecycle regression tests
- Added coordinator tests for plan edits, stable plan identity, future unstarted-entry replacement, and preservation of partial/completed history.
- Added missed-entry tests for retained completed ayah ordinals and reminder cancellation.
- Exact-head Kotlin/test/Android-test compilation/lint verification requested. No APK or emulator.


[verify] ci(quran): verify Pass 121 plan lifecycle coordinator regression tests on exact HEAD. No APK, emulator or device run.


## 2027-01-02 — Pass 122: statistics center
- Added 7/30/90-day reading periods and tap-through metric breakdowns.
- Separated unique ayah positions, repeated reading occurrences and distinct operational reading days.
- Exposed daily-plan completion states, mastery/due reviews, lifetime Tasmee attempts and topic totals.
- Exact-head no-APK CI pending; no APK or emulator.


[verify] ci(quran): verify Pass 121 plan lifecycle tests and Pass 122 statistics center on exact HEAD. No APK or emulator.


## 2027-01-02 — Pass 123: center wiring and legacy boundary
- Recitation playback is now owned by the standalone Activity, survives center navigation, and exposes persistent pause/resume/stop controls.
- Statistics periods now start at the operational calendar day's midnight in the configured host timezone.
- Added the complete dashboard-to-UI-to-domain/data route map to the existing architecture document.
- Confirmed historical extracted implementations remain in the existing archive paths; active Azkar-host code was not deleted.
- Exact-head no-APK CI pending. No APK or emulator.


[verify] ci(quran): verify Pass 121–123 lifecycle tests, operational statistics dates, persistent recitation player and all center route wiring. No APK, emulator or merge.


## 2027-01-02 — Pass 124: existing-path consolidation
- Moved plan lifecycle regression cases into the existing `QuranStudyCenterEngineTest.kt` and deleted the temporary standalone test file.
- Audited all 16 dashboard destination values against the standalone Activity route branches.
- No new implementation or test paths were retained.
- Exact-head no-APK CI pending.


[verify] ci(quran): exact-head Kotlin, domain/data tests, Android test compilation and lint for Pass 121–124. No APK, emulator or merge.


## 2027-01-02 — Pass 125: suspend lifecycle test runtime
- Added test-only `kotlinx-coroutines-core` to the existing `:quran-domain` test dependencies for coordinator suspend tests.
- No production dependency, source path or archive path was added.
- Exact-head no-APK CI pending.


[verify] ci(quran): exact-head verification of suspend lifecycle tests, 16 center routes, persistent recitation controls, and operational-calendar statistics. No APK, emulator or merge.


## 2027-01-02 — Pass 126: calendar and topics
- Calendar now reconciles overdue active-plan entries to MISSED before displaying the month, using the shared study coordinator and repository.
- Future materialization remains limited to the current/future portion of the displayed month.
- Topic relation notes now respect the 500-character model limit; the empty topics state invites the user to create the first topic.
- Existing same-reference replacement/deduplication is retained; no duplicate topic-link store was added.
- Exact-head no-APK CI pending.


## 2027-01-02 — Pass 127: word-meaning package integrity state
- Installed-state checks now require matching package identity, manifest inclusion and a non-empty validated word-meaning payload.
- The embedded word-meaning dataset remains non-removable separately from the Quran text archive to prevent accidental loss of the canonical text package.
- Exact-head no-APK CI pending.


## 2027-01-02 — Pass 128: source-scoped no-APK verification
- Large pinned Quran.ws QVP release validation now runs for manual dispatches and relevant Quran source/integration changes, not every unrelated UI/domain commit.
- Added standalone quran-data and quran-reader-ui QVP source paths to the change detector.
- Normal `[verify]` commits continue to run Kotlin, unit tests, Android test compilation, lint and signing verification. No APK or emulator.


[verify] ci(quran): verify Pass 121–128 on exact HEAD: suspend lifecycle tests, 16 routes, persistent recitations, operational calendar, topics and package-state integrity. No APK or emulator.


## 2027-01-02 — Pass 129: Hifz accessibility and Tasmee safety
- Added explicit Arabic accessibility semantics for hidden/revealed Hifz words and full-ayah visibility state.
- Prevented no-op taps on already-revealed progressive/page/surah words; selected-word mode remains toggleable.
- Clarified the session progress counter for selected-word mode.
- Confirmed the Tasmee failure path keeps the private recording and marks the comparison unavailable rather than changing mastery.
- Physical-device accessibility and ARM64 ONNX inference remain unverified. No APK or emulator.


## 2027-01-02 — Pass 130: Tasmee retry-state consistency
- Prevented a failed retry from downgrading a previously saved assistive transcript/score or producing an invalid model state.
- First-time recognition failures still become UNAVAILABLE; the private recording remains available for another attempt.
- Added domain tests for both failure paths. Device inference remains unverified.


## 2027-01-02 — Pass 131: standalone APK gate
- The existing APK workflow now runs tests, Android compilation and lint before building.
- Packaging correctly stopped because the original Quran signing secrets are not configured in GitHub Actions. No incompatible APK was generated.
- Physical-device TalkBack and ARM64 inference remain pending real-device acceptance.


## 2027-01-02 — Pass 132: Azkar signing-key reuse by user direction
- Reconfigured the standalone Quran APK workflow to consume the existing Azkar Debug signing secrets.
- The workflow checks the certificate against the pinned Azkar Debug SHA-256 fingerprint before packaging.
- The installed Quran Build 41 certificate is different, so Android will not accept this APK as an update over that installation. No uninstall or data deletion is performed by the workflow.
- Exact-head CI and APK artifact pending; physical-device acceptance remains open.
