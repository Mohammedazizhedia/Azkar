# Offline Tasmee — candidate and integration gate

Date: 2026-12-29

## Candidate
- Model: Tilawi FastConformer Quran, ONNX, approximately 88 MB model weights.
- Model card: https://huggingface.co/muhdur/tilawi-fastconformer-quran
- Matching core: https://github.com/Tilawi/quran-asr
- Model license: CC BY 4.0, with attribution to Muhammed Durakovic and upstream NVIDIA FastConformer.
- Matching core license: MIT.
- Canonical Quran text asset: Tanzil Project, CC BY 3.0, verbatim redistribution and attribution.
- The published pipeline is designed for on-device recognition; audio remains on device. The matcher uses a conservative trust gate and returns no match when confidence is insufficient.

## Why it is not marked complete
- The published integration examples target Node/React Native ONNX Runtime, not this Kotlin/Compose application.
- The current app must add an Android ONNX Runtime adapter and port or wrap the CTC decoder, verse matcher and word-level attempt judge without changing the canonical Quran text.
- The optional model and vocabulary assets total roughly 110 MB. They must be downloaded on demand, checksum-verified, installed atomically and removable by the user.
- Performance and thermal behavior must be profiled on the target Huawei MatePad/HarmonyOS and a phone before enabling by default.
- Recognition must remain entirely on device; no microphone audio or transcript is uploaded. The user must explicitly start/stop recording and be able to delete local attempts.
- App UI must clearly show uncertainty and never invent or silently auto-correct a Quranic word.

## Recitation audio rights
- MP3Quran API documentation: https://docs.mp3quran.net/ — API documentation labels the API itself “UNLICENSED”. An API license is not proof that every underlying recording may be copied into an offline app.
- Existing recitation code validates source host, file size and published SHA-256, but those technical checks do not establish copyright permission.
- Keep offline redistribution disabled for a recording unless the source or rights holder explicitly permits downloading and offline redistribution for that recording/edition. Streaming/linking and local caching are distinct uses.

## Acceptance gates
1. Confirm exact model and asset licenses, preserve all notices and attribution.
2. Implement optional download, SHA-256 verification, atomic install, cancellation and deletion.
3. Integrate ONNX inference and CTC matching; test against the upstream regression suite and a held-out Arabic recitation set.
4. Add user-controlled local recording, transparent privacy notice, deletion and retention controls.
5. Profile CPU, memory, storage, thermal and battery use on supported devices.
6. Enable only after exact-head CI and device acceptance.


## Android runtime footprint gate — 2026-12-30
- The standard Microsoft `onnxruntime-android` AAR is not acceptable as a default/base-app dependency. Public Maven metadata reports the 1.28.0 AAR at approximately 43.5 MB before APK packaging; this is a material binary-footprint risk and is not an APK-size measurement.
- Do not add the full runtime to `:quranApp` or `:androidApp` while the base app must remain lean and the ASR model remains user-optional.
- Next technical investigation: determine the exact ONNX operator set used by the pinned FastConformer graph, then evaluate an ONNX Runtime Mobile/custom reduced-operator Android build (or an independently delivered optional runtime) against ABI coverage, licensing, reproducible build availability and actual packaged size.
- No dependency, Gradle module, APK, model download, or runtime integration was added in this pass. The current manual local recorder and private attempt storage remain unchanged.


## Android runtime delivery decision and model audit — Pass 81 (2026-12-30)
- Corrected the delivery approach: do **not** download and dynamically load an arbitrary native `.so` runtime from the network. Android security guidance discourages loading executable code from outside the APK because it expands code-injection and integrity risks. The target architecture is a pinned, model-specific reduced ONNX Runtime built into the app, while the large model and its text assets remain optional user downloads. This means the model package is downloadable; the minimal inference runtime is not treated as arbitrary downloaded code.
- Added `scripts/inspect_tilawi_asr_model.py` and `.github/workflows/audit-tasmee-asr-runtime.yml`. The workflow resolves an immutable Hugging Face revision, downloads the official model into an ephemeral CI directory, verifies it against the publisher's `SHA256SUMS`, checks the ONNX graph/signature, and emits an ORT reduced-operator config plus an audit report. It does not commit or package model files.
- Audit passed in workflow run `52688574322`; artifact `tasmee-asr-runtime-audit` (ID `18215580791`, retained through 2027-01-13).
- Verified model revision: `e9448a0e84f3adb64c28b7a8db501dd8e0e59a84`; file size **88,307,366 bytes**; SHA-256 `4767182cd92975869f81a7e32700b14ca2b04e8dc97a15ff220a8697f4639488`.
- The graph imports ONNX opset 17 and `com.microsoft` opset 1, with 40 distinct operators: 39 in `ai.onnx` and `com.microsoft::MatMulNBits`. Inputs are `audio_signal: FLOAT[batch,time]` and `length: INT64[batch]`; output is `log_probs: FLOAT[batch,frames,1025]`.
- Added a pure Kotlin Arabic comparison normalizer and greedy SentencePiece/CTC decoder in `quran-domain`, with unit tests for blank/repeat collapse, token normalization, word boundaries, tensor validation and non-finite frames. This is the text-side decoding foundation only; it does not yet perform ONNX inference or mark attempts as graded.
- Next gate: build a pinned Android custom ORT AAR from this exact operator config; explicitly verify `com.microsoft::MatMulNBits` kernel availability, ARM64/HarmonyOS compatibility, model loading, peak memory, thermal/battery behavior and actual AAR/APK size delta. Do not add the runtime dependency to the app until those checks pass.
- No model was added to the repository or user device; no APK or emulator was run.


## Conservative verse location and word-feedback core — Pass 82 (2026-12-30)
- Added `QuranTasmeeVerseMatcher`: searches caller-supplied canonical ayah text for a transcript fragment and returns a location only when the best candidate exceeds a similarity threshold and a distinct-candidate margin. Short or ambiguous fragments return no match; it does not guess a surah/ayah.
- Added `QuranTasmeeAttemptJudge`: aligns recognized words against a selected canonical passage. Exact normalized matches are correct; substitutions remain uncertain until acoustic confidence calibration; omissions are flagged only inside the portion the reciter demonstrably reached; trailing words remain unattempted. No automatic percentage is shown when uncertain substitutions remain.
- Added regression tests for unambiguous fragment location, short/ambiguous rejection, internal omissions, unattempted tails and uncertain substitutions.
- These are deterministic text-side foundations, not an ASR engine: they consume recognized text and are not yet connected to ONNX inference, audio preprocessing, or the existing recording UI. They must be evaluated against the upstream goldens and real recitations before production grading.
- Exact-head CI requested; no APK or emulator.


## Reduced Android runtime build — Pass 83 (2026-12-30)
- Added a pinned ONNX Runtime v1.28.0 Android custom-build job after the verified model audit.
- Build target is ARM64-only (`arm64-v8a`), Android API 26 minimum, `MinSizeRel`, extended minimal build, Java API + shared native runtime, and the exact reduced operator config generated from the SHA-verified FastConformer graph.
- The job explicitly checks that `com.microsoft::MatMulNBits` is present in the config, then validates the resulting AAR contains only the ARM64 native library and Java classes. It records exact AAR bytes and SHA-256 as a CI artifact.
- Runtime build job for run `52690063480` is currently in progress. No AAR size or successful build is claimed until the job completes and the artifact is verified.
- No runtime dependency has been added to the app; no APK or emulator is built/run by this ASR audit workflow.


### Pass 83 build attempt 1 — environment failure and correction
- First ARM64 AAR attempt reached the official ONNX Runtime build script but failed before CMake/native compilation: the upstream v1.28.0 custom-build Dockerfile uses Ubuntu 20.04 / Python 3.8, while its Python helper uses PEP 585 annotations such as `set[str]`, unsupported by Python 3.8.
- Corrected the CI-only build environment to Ubuntu 22.04 (Python 3.10) before invoking the pinned upstream builder. This is a build-environment compatibility fix; it does not modify the ONNX Runtime source or operator config.
- Retry workflow run: `52690499231`; pending at the time of this record.


## Audio gating, bounded windows and persisted feedback — Pass 84 (2026-12-30)
- Added a speech-presence gate based on the upstream Tilawi thresholds (16 kHz mono, 30 ms frames, RMS 0.003, at least 300 ms voiced audio) to reject silence before inference.
- Added a 20-second inference-window planner with 2-second overlap so long recordings can be processed in bounded-memory chunks.
- Added a conservative transcript stitcher that removes overlap only when at least 80% of aligned boundary words agree; otherwise it preserves both chunks rather than risk deleting recited words.
- Extended the persisted Tasmee attempt schema with backward-compatible defaulted fields for local transcript, confidence, passage/overall scores and per-word feedback. The DataStore already ignores unknown keys and defaults new fields, preserving existing attempt records.
- Added tests for silence gating, chunk coverage/overlap, stitching, legacy record decoding and feedback validation. Exact-head CI still required.
- Existing recordings are AAC/M4A at 44.1 kHz. The model requires 16 kHz mono float32 PCM; Android MediaExtractor/MediaCodec decode and resampling remain the next integration task.


## Pinned inference tensor contract — Pass 85 (2026-12-30)
- Added a single source of truth for the ONNX tensor contract: `audio_signal` FLOAT32 `[1,N]`, `length` INT64 `[1]`, `log_probs` FLOAT32 `[1,T,1025]`, 16 kHz mono PCM.
- Fixed the CTC blank ID to the model's documented value **1024**; it is no longer inferred from the largest vocabulary key.
- Added validation/tests for audio samples, batch dimension, time dimension and the 1,025-token output width.
- Exact-head CI verification is pending; this remains a contract layer only, not an inference runner.


## On-device audio preparation — Pass 86 (2026-12-30)
- Added a band-limited PCM converter: downmixes decoded interleaved audio to mono and resamples to the model's 16 kHz rate with a windowed-sinc low-pass filter to reduce aliasing.
- Added tests for pass-through, stereo downmix, 44.1 kHz → 16 kHz duration/tone preservation, out-of-band attenuation and malformed PCM.
- Added Android `MediaExtractor`/`MediaCodec` decoding for the existing private M4A/AAC files. It keeps audio on-device, enforces a three-minute/64 MiB safety bound, downmixes without a duplicate PCM byte copy, resamples, and rejects silence before inference.
- New recordings now request mono 16 kHz AAC at 64 kbps, matching the model input rate and reducing storage. Older 44.1 kHz recordings are decoded and resampled locally.
- The decoder is not yet called by the recording-save flow; inference and UI remain pending. No device test or APK.
- Recording now prefers mono 16 kHz AAC/64 kbps and falls back to mono 44.1 kHz AAC/96 kbps if the device encoder rejects 16 kHz; the decoder detects the actual stream rate and resamples locally.


## Mid-ayah start alignment — Pass 87 (2026-12-30)
- Verse location now returns the matched word offset inside the canonical ayah, not only the surah/ayah reference.
- Repeated phrase matches with multiple equally plausible start offsets are rejected rather than assigned an arbitrary word position.
- Word-level judging accepts the detected start offset: words before the actual start are marked unattempted, not omissions. This avoids falsely penalizing a reciter who begins midway through an ayah.
- Added regression tests for mid-ayah location, repeated-phrase ambiguity and pre-start word handling.


## Pass 97 — reduced ARM64 runtime and first package build (2026-12-30)
- The pinned ONNX Runtime v1.28.0 custom ARM64 AAR build completed successfully in workflow run 52730534234. AAR size: 2,014,268 bytes; SHA-256: e99887c9a1ce88eb5fbf78093044b3cc40075e60fa5b2ee1912fbeebd5999adc. The package assembler additionally verified that the AAR contains classes.jar, libonnxruntime.so and libonnxruntime4j_jni.so, and rejects non-ARM64 native entries.
- The verified optional package was assembled: 94,445,500 bytes; SHA-256: a0f609aa25ede9fad1636b723cd54468c505c5d71fbca4bfcd92c54952443c54. GitHub prerelease tag: tasmee-asr-package-v1.0.0. This is a build artifact, not yet an app-enabled download.
- Security boundary: do not pin/enable this package in the app while it contains executable native libraries and a Java runtime jar loaded from app-private downloaded files through DexClassLoader. Keep the current package contract disabled (size 0 / empty SHA) and do not claim install/inference acceptance.
- Preferred delivery decision: ship the reduced runtime through the signed application installation/build dependency; keep only the acoustic model and text-side assets as explicitly user-initiated optional downloads. Next work must migrate the runner to the packaged ONNX API, split runtime from model/data package, and verify no runtime code is extracted or dynamically loaded from downloaded content.
- No APK, emulator or device inference test. No merge to main.


## Pass 99 — current runtime and package delivery state (2026-12-31)

The earlier Pass 97 notes describe the rejected v1.0.0 combined archive and its dynamic-code loading risk. That archive remains historical only; the current app path has moved on:

- Current optional model/text package: release `tasmee-asr-package-v1.1.0`, 89,586,951 bytes, SHA-256 `bd414c1bf8b5be077d0852b10fa6da855fbe10b435a6af7cd480a12efd9964d8`. It contains model and text-side data only; no runtime JAR or native libraries.
- Current reduced ARM64 ONNX Runtime AAR: 2,014,268 bytes, SHA-256 `633b2d79bb7f55d06487bb46083057e23156078bd61d3d0bbe174bd7cb79ea99`. It is fetched and hash-checked as a build-time dependency, then packaged in the signed application. The runner imports `ai.onnxruntime.*` directly; it does not use DexClassLoader or load executable code from the optional model package.
- The app's package installer validates archive paths, exact manifest file inventory, model size/hash, all listed file hashes and the 6,236-ayah CTC-to-text round trip before atomic promotion. Download remains explicit and user-initiated.
- Current source now exposes readiness refresh on Tasmee-center entry, visible analysis errors and a retry action for already-saved private recordings. This improves observability/recovery but does not prove that ONNX inference has succeeded on the user's device.
- Not yet accepted: actual device recording and inference, held-out recitation quality, ARM64 device compatibility, memory/thermal/performance behavior, package remove/reinstall and interrupted-download recovery. Do not describe the Tasmee engine as device-verified until these checks pass.
- No audio or transcript upload is used. No APK/emulator/device acceptance is claimed by this source audit.
